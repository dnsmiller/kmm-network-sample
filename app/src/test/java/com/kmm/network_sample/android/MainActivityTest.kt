package com.kmm.network_sample.android

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import coil3.EventListener
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.decode.DataSource
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 37], qualifiers = "en-rUS-w390dp-h800dp-port")
@OptIn(DelicateCoilApi::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Volatile private var offline = false
    @Volatile private var empty = false
    @Volatile private var missingArtwork = false
    private val requests = AtomicInteger()

    private val engine = MockEngine { request ->
        requests.incrementAndGet()
        if (offline) throw IOException("offline")
        val body = when (request.url.encodedPath) {
            "/api/v2/pokemon" -> if (empty) """{"results":[]}""" else
                """{"results":[{"name":"pikachu","url":"https://pokeapi.co/api/v2/pokemon/25/"}]}"""
            "/api/v2/pokemon/25" -> """{"id":25,"name":"pikachu","height":4,"weight":60}"""
            else -> error("Unexpected URL ${request.url}")
        }
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    @Volatile
    private var imageUrl: String? = null

    @Before
    fun setUp() {
        val app = compose.activity.application
        app.koin.declare<HttpClientEngine>(engine)
        // Keep the real Coil fetcher and decoder, but never connect to the image host.
        val png = ByteArrayOutputStream().apply {
            Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, this)
        }.toByteArray()
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(if (missingArtwork) 404 else 200)
                .message("OK")
                .body(png.toResponseBody("image/png".toMediaType()))
                .build()
        }.build()
        val loader = ImageLoader.Builder(app)
            .diskCachePolicy(CachePolicy.DISABLED)
            .components { add(OkHttpNetworkFetcherFactory(http)) }
            .eventListener(object : EventListener() {
                override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                    if (result.dataSource == DataSource.NETWORK) imageUrl = request.data.toString()
                }
            })
            .build()
        SingletonImageLoader.setUnsafe(loader)
    }

    @After
    fun tearDown() {
        SingletonImageLoader.get(compose.activity.application).shutdown()
        SingletonImageLoader.reset()
        engine.close()
        stopKoin()
    }

    @Test
    fun ktor() = checkFlow("Ktor")

    @Test
    fun ktorfit() = checkFlow("Ktorfit")

    @Test
    @Config(qualifiers = "en-rUS-w800dp-h390dp-land-night")
    fun landscapeNightMode() {
        compose.onNodeWithText("Ktorfit").assertIsDisplayed().performClick()
        awaitText("Pikachu")
        compose.onNodeWithText("Pikachu").performClick()
        awaitText("0.4 m")
        awaitText("6.0 kg")
    }

    @Test
    fun offlineEmptyAndPullToRefresh() {
        offline = true
        compose.onNodeWithText("Ktor").performClick()
        awaitText("No internet connection.")
        offline = false
        empty = true
        compose.onNodeWithText("Try again").performClick()
        awaitText("No Pokémon found")
        empty = false
        compose.onNodeWithText("Try again").performClick()
        awaitText("Pikachu")
        offline = true
        compose.onRoot().performTouchInput { swipeDown(startY = height * .25f, endY = height * .85f) }
        awaitText("No internet connection.")
        compose.onNodeWithText("Pikachu").assertIsDisplayed()
        offline = false
        compose.onNodeWithText("Try again").performClick()
        compose.waitUntil(timeoutMillis = 10_000) { requests.get() == 5 }
        awaitText("Pikachu")
    }

    @Test
    fun retryDetailsAndImageIndependently() {
        missingArtwork = true
        compose.onNodeWithText("Ktorfit").performClick()
        awaitText("Pikachu")
        offline = true
        compose.onNodeWithText("Pikachu").performClick()
        awaitText("No internet connection.")
        offline = false
        compose.onNodeWithText("Try again").performClick()
        awaitText("Retry image")
        awaitText("0.4 m")
        val beforeRetry = requests.get()
        missingArtwork = false
        compose.onNodeWithText("Retry image").performClick()
        compose.waitUntil(timeoutMillis = 10_000) { imageUrl != null }
        assertEquals(beforeRetry, requests.get())
        offline = true
        compose.onNodeWithContentDescription("Refresh").performClick()
        awaitText("No internet connection.")
        awaitText("6.0 kg")
    }

    private fun checkFlow(client: String) {
        compose.onNodeWithText(client).performClick()
        awaitText("Pikachu")
        compose.onNodeWithText("Pikachu").performClick()
        awaitText("0.4 m")
        compose.waitUntil(timeoutMillis = 10_000) { imageUrl != null }
        assertEquals(
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png",
            imageUrl
        )
        compose.activityRule.scenario.recreate()
        awaitText("6.0 kg")
        awaitText(client)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        awaitText("Pikachu")
        compose.onNodeWithContentDescription("Back").performClick()
        awaitText("Choose a client")
    }

    private fun awaitText(text: String) {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(text).assertIsDisplayed()
    }
}
