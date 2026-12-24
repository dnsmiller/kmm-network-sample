# Ktor and Ktorfit in Kotlin Multiplatform

How much code changes when you switch from handwritten HTTP requests to a generated API client? This small **Pokédex** lets you try both approaches in the same Android and iOS app.

Choose **Ktor** to build requests in Kotlin, or **Ktorfit** to generate them from an annotated interface. Both call [PokéAPI](https://pokeapi.co/) through the same Ktor `HttpClient`. The screens, data models and error handling stay the same, so you can compare the code for each approach one endpoint at a time.

**In-depth guide** · [Ktor and Ktorfit in Kotlin Multiplatform — From HTTP Request to Pokémon Details](docs/ktor-vs-ktorfit.md)

| | Choose a client | Browse 100 Pokémon | Open a Pokémon |
| --- | --- | --- | --- |
| **Android**<br>Compose Material 3 | <img src="docs/screenshots/android-menu.png" alt="Android client selection" width="215"> | <img src="docs/screenshots/android-catalog.png" alt="Android Pokémon grid" width="215"> | <img src="docs/screenshots/android-details.png" alt="Bulbasaur on Android" width="215"> |
| **iOS**<br>SwiftUI | <img src="docs/screenshots/swiftui-menu.png" alt="iPhone client selection" width="215"> | <img src="docs/screenshots/swiftui-catalog.png" alt="iPhone Pokémon grid" width="215"> | <img src="docs/screenshots/swiftui-details.png" alt="Bulbasaur on iPhone" width="215"> |

## Follow one request

1. Choose **Ktor**. The catalog requests `GET /api/v2/pokemon?limit=100`.
2. Open **Bulbasaur**. The app extracts ID `1` from the list entry and requests `GET /api/v2/pokemon/1`.
3. Go back twice and choose **Ktorfit**. Open the same card. The client name changes in the toolbar. The card still shows **#001**, **0.7 m** and **6.9 kg**.

Here is how the two implementations of [`PokemonApi`](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonApi.kt) describe that second request.

**[Ktor](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonKtorApi.kt)** builds the URL and reads the response explicitly.

```kotlin
override suspend fun getPokemonById(id: String): DetailedPokemonResponse = client.get("api/v2/pokemon") {
    url {
        appendPathSegments(id)
    }
}.body()
```

**[Ktorfit](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/PokemonKtorfitApi.kt)** declares the route and its path parameter. KSP generates the implementation at build time.

```kotlin
@GET("api/v2/pokemon/{pokemonId}")
suspend fun getPokemonById(@Path("pokemonId") id: String): DetailedPokemonResponse
```

The [Koin module](shared/src/commonMain/kotlin/com/kmm/network_sample/core/DI.kt) creates the generated service and wraps it in a small adapter. The [component factory](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/DI.kt) selects the client once and passes it to both screens.

**Try a small change.** Change the default list limit in `PokemonApi` from `100` to `10`. Run `./gradlew :shared:testAndroidHostTest` and find the failing URL checks in [PokemonApiTest](shared/src/commonTest/kotlin/com/kmm/network_sample/pokemons/data/PokemonApiTest.kt). Trace the new value through Ktor’s `parameters.append` and Ktorfit’s `@Query`. Restore the default to `100` and run the tests again.

## Run the app

Use **JDK 21** and run commands from the repository root. The demo needs internet access for PokéAPI and artwork. No API key is required. The [version catalog](gradle/libs.versions.toml) lists the Kotlin, Ktor, Ktorfit and plugin versions.

### Android

Install Android SDK Platform **37.1**. Set the `ANDROID_HOME` environment variable or add `sdk.dir` to `local.properties`. Select **app** in Android Studio and run it on an emulator or device with Android 8.0 (API 26) or newer. With a connected device, you can also launch the app from a terminal.

```sh
./gradlew :app:installDebug
adb shell am start -n com.kmm.network_sample.android/.MainActivity
```

To build the APK without a device, use `./gradlew :app:assembleDebug`. The output is `app/build/outputs/apk/debug/app-debug.apk`.

### iOS

On macOS, install Xcode and an iOS Simulator runtime. Open [iosApp.xcodeproj](iosApp/iosApp.xcodeproj), select the **iosApp** scheme and an iPhone simulator, then press **Run**. The app targets iOS 15 and newer. For a physical iPhone, select your team in **Signing & Capabilities** and use a unique bundle identifier.

The [Xcode build phase](iosApp/build-shared.sh) finds JDK 21 and runs `:shared:embedAndSignAppleFrameworkForXcode` before compiling Swift. On Apple Silicon, you can also build the simulator and device frameworks from the command line.

```sh
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 :shared:linkDebugFrameworkIosArm64
```

Gradle selects the simulator architecture of the host Mac by default and respects `ARCHS` when Xcode requests specific architectures. With Kotlin 2.5.0 and Xcode 27.3, the [debug build](shared/build.gradle.kts) creates a local cache for the Kotlin standard library. The first link for each architecture takes longer. Subsequent builds reuse the cache, and Xcode can read the debug symbols.

## What the platforms share

| Question | Where to look |
| --- | --- |
| How do both clients use the same HTTP settings? | [PokemonClient.kt](shared/src/commonMain/kotlin/com/kmm/network_sample/core/network/PokemonClient.kt) configures JSON, HTTP validation and timeouts. Ktor uses OkHttp on Android and Darwin on iOS. |
| Where do height and weight become readable? | [DetailedPokemonResponse.kt](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/data/DetailedPokemonResponse.kt) converts decimetres and hectograms to metres and kilograms. |
| What happens when a refresh fails? | [ScreenLoader](shared/src/commonMain/kotlin/com/kmm/network_sample/pokemons/ui/LoadState.kt) keeps the previous data visible. Both apps use the same [English error messages](shared/src/commonMain/kotlin/com/kmm/network_sample/core/error_handling/ErrorMessageFactory.kt). **Retry image** reloads only the artwork. |
| How do native screens use shared navigation? | [MainActivity](app/src/main/java/com/kmm/network_sample/android/MainActivity.kt) hosts Compose. [IosRoot](shared/src/iosMain/kotlin/com/kmm/network_sample/IosRoot.kt) exposes Decompose state to [SwiftUI](iosApp/iosApp/iOSApp.swift), which saves the route in `SceneStorage`. |

Both apps follow the system theme and adapt to the window width. See the [landscape layout](docs/screenshots/swiftui-landscape.png) and the [offline state](docs/screenshots/swiftui-offline.png).

## Test the sample

Run `./gradlew detekt` to check Kotlin code in the Android app and the shared Android and common source sets, including tests. The Android CI job runs the same check. The [project rules](config/detekt/detekt.yml) extend detekt’s defaults for Compose functions and package names. Open `app/build/reports/detekt/detekt.html` or `shared/build/reports/detekt/detekt.html` for the results.

The shared tests use Ktor MockEngine. They cover request paths, JSON decoding, HTTP and transport errors, cancellation, retry and route restoration. The [Android UI tests](app/src/test/java/com/kmm/network_sample/android/MainActivityTest.kt) use Robolectric on API 26 and 37. These checks run without live PokéAPI requests.

```sh
./gradlew :shared:testAndroidHostTest :app:testDebugUnitTest :app:lintDebug
# On an Apple Silicon Mac with an iOS Simulator runtime
./gradlew :shared:iosSimulatorArm64Test
```

The [SwiftUI tests](iosApp/iosAppUITests/PokedexTests.swift) need an iPhone simulator with iOS 17 or newer. [CI](.github/workflows/build.yml) runs the menu test offline. The full suite also loads live data with both clients, rotates the device, navigates back and retries a failed request.

```sh
./iosApp/test-simulator.sh -only-testing:iosAppUITests/PokedexTests/testMenu
./iosApp/test-simulator.sh
```

The script chooses an iPhone on the newest installed runtime. To pick a specific device, run `xcrun simctl list devices available` and set `IOS_SIMULATOR_UDID`. The retry test uses `-OfflineOnce` to fail the first request inside the debug app. **Try again** then calls PokéAPI with the Mac’s network settings unchanged.
