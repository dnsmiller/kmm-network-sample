# Ktor and Ktorfit in Kotlin Multiplatform — From HTTP Request to Pokémon Details

Open the Pokédex, choose **Ktor** and tap Bulbasaur. Go back to the menu and do the same with **Ktorfit**. The client name in the toolbar changes. The details stay the same. Bulbasaur is still #001, stands 0.7 m tall and weighs 6.9 kg. So where do the two implementations differ?

We'll follow a tap on a Pokémon all the way to the HTTP request and back. Along the way, we'll see why the sample needs a two-method adapter, how it keeps details visible when a refresh fails and how you can tell whether the two menu buttons really use different implementations.

| Choose a client on Android | Browse the catalog on Android | View details on iOS |
| --- | --- | --- |
| <img src="screenshots/android-menu.png" width="210" alt="Menu offering Ktor and Ktorfit"> | <img src="screenshots/android-catalog.png" width="210" alt="Pokémon grid with names and numbers"> | <img src="screenshots/swiftui-details.png" width="210" alt="Bulbasaur’s height and weight on the details screen"> |

## What are we comparing?

Both options use Ktor. Choose **Ktor** and the app calls handwritten Kotlin functions that build requests and read response bodies. Choose **Ktorfit** and the app calls methods on an annotated interface. At build time, Ktorfit uses Kotlin Symbol Processing (KSP) to generate an implementation that calls the same Ktor `HttpClient`.

This setup lets us compare how much code each approach takes and where to look when a URL is wrong. It tells us little about relative performance. The sample runs no controlled benchmarks, and the artwork loads separately from the JSON.

Both screens depend on the [PokemonApi interface][api] in `shared/src/commonMain`.

```kotlin
interface PokemonApi {
    suspend fun getPokemonList(limit: Int = 100): PokemonListResponse

    suspend fun getPokemonById(id: String): DetailedPokemonResponse
}
```

The default catalog size lives in one place. The list component calls `getPokemonList()` and the selected implementation receives `100`. Changing that default takes one edit across both clients and both platforms.

## Where does the Pokémon ID come from?

Opening the catalog sends `GET /api/v2/pokemon?limit=100`. PokéAPI returns a name and a URL for each entry. Here's one from the [API tests][api-test].

```json
{
  "name": "pikachu",
  "url": "https://pokeapi.co/api/v2/pokemon/25/"
}
```

Pikachu is first in the test list, but its ID is 25. Using the position in the list would open the wrong Pokémon. The shared [parseId function][mapping] strips the query string, fragment and trailing slash, checks for the `pokemon` path segment and extracts a positive integer. The list model stores the ID as the string `"25"`. Tapping Pikachu passes that string to the details route.

Let's see how each implementation turns that ID into the same request.

### Building the path in a Ktor function

```kotlin
override suspend fun getPokemonById(id: String): DetailedPokemonResponse =
    client.get("api/v2/pokemon") {
        url {
            appendPathSegments(id)
        }
    }.body()
```

[PokemonKtorApi][ktor] makes each step explicit. The function selects the HTTP method, appends a path segment and reads the result with `.body()`. The catalog function uses `parameters.append("limit", limit.toString())` in place of `appendPathSegments(id)`. If several conditions affect the URL, you can step through them in the debugger here.

### Declaring the path in a Ktorfit interface

```kotlin
interface PokemonKtorfitApi {
    @GET("api/v2/pokemon")
    suspend fun getPokemonList(@Query("limit") limit: Int): PokemonListResponse

    @GET("api/v2/pokemon/{pokemonId}")
    suspend fun getPokemonById(@Path("pokemonId") id: String): DetailedPokemonResponse
}
```

In [PokemonKtorfitApi][ktorfit], `@Query` adds a query parameter and `@Path` fills a placeholder in the path. The catalog request ends in `?limit=100` and the details request ends in `/25`. As the API grows, this interface doubles as a list of available operations.

After a build, look for `_PokemonKtorfitApiImpl.kt` under `shared/build/generated/ksp/metadata/commonMain/kotlin`. Here's part of the `HttpRequestBuilder` configuration that Ktorfit 2.7.5 generates inside `getPokemonById`.

```kotlin
this.method = HttpMethod.parse("GET")
url {
    takeFrom(_baseUrl + "api/v2/pokemon/${"$id".encodeURLPath()}")
}
```

You can trace `@GET` to the method assignment and `@Path` to the encoded ID in the URL. If the path is wrong, fix the interface. The next build can overwrite the generated implementation.

The [build script][build] and [Koin module][koin] show the extra setup. The project applies the KSP and Ktorfit plugins, calls the generated `createPokemonKtorfitApi()` factory and wraps the service in a small `KtorfitPokemonAdapter`. The adapter implements `PokemonApi` and forwards both calls to the generated service.

Why not have the annotated interface extend `PokemonApi` directly? During the [project upgrade][revival], the generator tried to create a delegate for the unannotated parent interface too. The generated code referenced a missing `_PokemonApiImpl`. The adapter keeps that workaround inside the network layer.

## What happens when you choose a client?

When you enter the catalog, the [component factory][factory] uses `LoadingType` to resolve either `PokemonKtorApi` or `KtorfitPokemonAdapter` from Koin. The [parent component][section] passes the same API instance to the list and details screens. Return to the menu to switch clients.

Both implementations share one [HttpClient configuration][http]. Ktor uses OkHttp on Android and Darwin on iOS. The base URL is `https://pokeapi.co/`. The connection timeout is 10 seconds, the socket timeout is 15 seconds and the whole request has a 30-second timeout. The JSON decoder uses `ignoreUnknownKeys` to skip fields the app doesn't need.

For example, the Pikachu test response includes an `abilities` field. The decoder skips it, and the [mapping function][details] converts the height and weight from decimetres and hectograms to metres and kilograms.

```kotlin
heightMeters = height / 10.0,
weightKilograms = weight / 10.0,
```

With `height = 4` and `weight = 60`, the screen shows 0.4 m and 6.0 kg. Dividing by `10.0` preserves the fractional part. Integer division would make Pikachu zero metres tall.

## Why a failed refresh looks different from a failed first load

Try opening the catalog while offline. Then reconnect, open a Pokémon, disconnect and tap refresh. The network failure is the same in both cases. On the second attempt, the screen already has useful data to show.

The shared [ScreenLoader][loader] remembers the previous state and uses it to decide what the user sees during and after a request.

| Event | State | What the user sees |
| --- | --- | --- |
| First load starts | `Loading` | A progress indicator |
| First load fails | `Failed(message)` | An error message and **Try again** |
| The server returns an empty list | `Empty` | **No Pokémon found** |
| Data arrives | `Data(value)` | The catalog or Pokémon details |
| A refresh starts | `Data(value, refreshing = true)` | Existing data and a progress indicator |
| A refresh fails | `Data(value, refreshError = message)` | Existing data and an option to retry |

The loader ignores repeated taps on refresh while a request is in progress. When you close the details screen, Decompose destroys its component and cancels the associated [coroutine scope][scope]. The loader propagates cancellation, so going back to the catalog won't trigger a network error message.

Artwork can fail independently. The app builds the image URL from the Pokémon ID. Coil fetches the image on Android and SwiftUI's `AsyncImage` handles it on iOS. Tapping **Retry image** on the details screen retries just the artwork. An [Android test][android-test] counts PokéAPI requests before and after the tap and checks that the count stays the same.

## How Compose and SwiftUI observe shared state

[MainActivity][activity] creates the root Decompose component. Compose observes component state, and [RefreshBox][refresh] decides whether to display a progress indicator, a message or the screen content.

SwiftUI uses an extra layer. [IosRoot][ios-root] follows the active screen across two navigation stacks and passes Swift an `IosScreen` containing the list, selected client, Pokémon details and loading flags. [AppModel][swift] publishes changes through `@Published`. [ContentView][view] keeps the grid in the view hierarchy underneath the details screen so you can return to the same scroll position.

Going back and restoring a session have different costs. When you go back, the list component is still alive. When the app restores a session, Decompose recreates the route with the selected client and Pokémon ID, and the components fetch their data again. On iOS, `SceneStorage` holds the serialized route. Opening the catalog after a restart still requires a network connection.

## How do we know the comparison is fair?

There's another reason two screens might look identical. Both buttons could accidentally call Ktor. The tests answer three separate questions.

1. **What request did the client send?** [PokemonApiTest][api-test] runs the same scenario against both implementations with Ktor's `MockEngine`. It checks the HTTP method and exact URLs, decoding, empty lists, malformed JSON, HTTP 404 and 500 responses, timeouts and cancellation.
2. **Which implementation handled it?** [PokemonNavigationTest][nav-test] overrides the other client's Koin registration with a function that throws immediately. If opening or restoring a screen resolves the wrong client, the test fails even when the JSON responses are identical.
3. **What did the user see?** The [Compose tests][android-test] run on Robolectric at API levels 26 and 37. The [IosRoot tests][ios-test] check state delivery and route restoration on Kotlin/Native. [XCUITest][xcui] drives the app itself in an iPhone simulator.

### Try breaking a query parameter

In [PokemonKtorfitApi][ktorfit], temporarily change `@Query("limit")` to `@Query("count")`. The Kotlin signature is still valid, but the URL changes. Run the API tests from the repository root.

```sh
./gradlew :shared:testAndroidHostTest --tests '*PokemonApiTest*'
```

Compare the results of `ktor()` and `ktorfit()`. The mock engine returns its JSON responses in a fixed order, so both clients can still decode the data. The request history check catches the mistake. Ktorfit sends `?count=100` where the test expects `?limit=100`. Restore `@Query("limit")` and run the tests again. This is why it's worth checking the URL even when the model looks right.

## Run the project checks

This walkthrough uses Kotlin 2.5.0, Ktor 3.6.3, Ktorfit 2.7.5 and KSP 2.3.16. Check the [Gradle version catalog](../gradle/libs.versions.toml) for the versions in your checkout.

For Android, install JDK 21 and Android SDK Platform 37.1. The iOS commands below assume an Apple Silicon Mac with Xcode and an iPhone simulator running iOS 17 or later. The [README](../README.md#run-the-app) explains how to run the app.

```sh
# Android and shared code
./gradlew detekt :app:assembleDebug :app:assembleRelease :app:lintDebug \
  :app:testDebugUnitTest :shared:testAndroidHostTest

# Build both iOS frameworks and run Kotlin/Native tests
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 \
  :shared:linkDebugFrameworkIosArm64 :shared:iosSimulatorArm64Test

# Run the full SwiftUI test suite
./iosApp/test-simulator.sh
```

The [CI workflow](../.github/workflows/build.yml) runs only the menu test from the XCUITest suite. The other two tests contact PokéAPI. One opens the catalog and details with both clients. The other uses the `-OfflineOnce` launch argument to simulate a failed first request, then taps **Try again** to load the live catalog.

### Local results on December 24, 2026

| Suite | Environment | Passed |
| --- | --- | ---: |
| Shared and Android-specific tests | JVM, JDK 21 | 11/11 |
| Compose UI | Robolectric, API 26 and 37 | 10/10 |
| Shared and iOS-specific tests | iOS Simulator, ARM64 | 13/13 |
| SwiftUI | iPhone 18 Pro simulator, iOS 27.3 | 3/3 |

All 37 test runs passed, counting shared scenarios once per platform. The Android debug and release APKs and both iOS debug frameworks built successfully. Both modules passed detekt. Android Lint reported one warning about an available Gradle update and zero errors.

## Which approach would I choose?

This Pokédex has only two API methods. I'd start with **Ktor** at this scale. Both functions fit on one screen, it's easy to set a breakpoint where the URL takes shape, and these methods need no code generation.

I'd choose **Ktorfit** when the API has many similar calls and reviewers want to see each HTTP method, path and parameter together. Budget for code generation on every target and for maintaining an adapter if the project needs a separate shared interface.

Two improvements would make this sample more useful. First, local catalog and details responses would let the SwiftUI tests cover the full flow in CI even when PokéAPI is unavailable. Second, the [network error mapping][errors] currently classifies many kinds of `IOException` as `NoInternetException`. Telling users to check their connection can be misleading when the server closed the connection.

To try a third approach, implement `PokemonApi` and run the same URL, error and cancellation checks against it. Once you wire that implementation into the client selection menu, the existing catalog and details screens can use it with the same loading and retry behaviour.

[api]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonApi.kt
[api-test]: ../shared/src/commonTest/kotlin/com/kmm/network_sample/pokemons/data/PokemonApiTest.kt
[mapping]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/core/Mapping.kt
[ktor]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonKtorApi.kt
[ktorfit]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonKtorfitApi.kt
[build]: ../shared/build.gradle.kts
[koin]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/core/DI.kt
[revival]: ../REVIVAL_PLAN.md
[factory]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/DI.kt
[section]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/ui/RealPokemonsComponent.kt
[http]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/core/network/PokemonClient.kt
[details]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/DetailedPokemonResponse.kt
[loader]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/ui/LoadState.kt
[scope]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/core/utils/DecomposeUtils.kt
[android-test]: ../app/src/test/java/com/kmm/network_sample/android/MainActivityTest.kt
[activity]: ../app/src/main/java/com/kmm/network_sample/android/MainActivity.kt
[refresh]: ../app/src/main/java/com/kmm/network_sample/android/widgets/RefreshBox.kt
[ios-root]: ../shared/src/iosMain/kotlin/com/kmm/network_sample/IosRoot.kt
[swift]: ../iosApp/iosApp/iOSApp.swift
[view]: ../iosApp/iosApp/ContentView.swift
[nav-test]: ../shared/src/commonTest/kotlin/com/kmm/network_sample/pokemons/data/PokemonNavigationTest.kt
[ios-test]: ../shared/src/iosTest/kotlin/com/kmm/network_sample/IosRootTest.kt
[xcui]: ../iosApp/iosAppUITests/PokedexTests.swift
[errors]: ../shared/src/commonMain/kotlin/com/kmm/network_sample/core/network/ErrorConverter.kt
