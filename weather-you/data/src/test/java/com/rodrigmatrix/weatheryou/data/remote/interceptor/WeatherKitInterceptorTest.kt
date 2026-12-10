package com.rodrigmatrix.weatheryou.data.remote.interceptor

import com.rodrigmatrix.weatheryou.data.remote.weatherkit.jwt.WeatherKitTokenGenerator
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class WeatherKitInterceptorTest {

    @Test
    fun `wraps invalid key or null config exceptions into IOException instead of crashing dispatcher`() {
        val tokenGenerator = mockk<WeatherKitTokenGenerator>()
        every { tokenGenerator.generateToken() } throws IllegalArgumentException("Invalid Base64 key 'null'")
        val chain = mockk<Interceptor.Chain>(relaxed = true)
        val interceptor = WeatherKitInterceptor(tokenGenerator)

        try {
            interceptor.intercept(chain)
            fail("Expected IOException")
        } catch (expected: IOException) {
            assertTrue(expected.message.orEmpty().contains("Unable to authorize WeatherKit request"))
            assertTrue(expected.cause is IllegalArgumentException)
        }
    }

    @Test
    fun `attaches Bearer Authorization header when token generation succeeds`() {
        val tokenGenerator = mockk<WeatherKitTokenGenerator>()
        every { tokenGenerator.generateToken() } returns "signed.jwt.token"

        val request = Request.Builder().url("https://weatherkit.apple.com/api/v1/weather/en-US/0/0").build()
        val capturedRequest = slot<Request>()
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns request
        every { chain.proceed(capture(capturedRequest)) } answers {
            Response.Builder()
                .request(capturedRequest.captured)
                .protocol(Protocol.HTTP_2)
                .code(200)
                .message("OK")
                .body("{}".toResponseBody())
                .build()
        }

        val response = WeatherKitInterceptor(tokenGenerator).intercept(chain)

        assertEquals(200, response.code)
        assertEquals("Bearer signed.jwt.token", capturedRequest.captured.header("Authorization"))
    }
}
