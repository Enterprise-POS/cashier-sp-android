package com.pos.cashiersp.di

import com.google.common.truth.Truth.assertThat
import com.pos.cashiersp.presentation.util.UnauthorizedNotifier
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Test

class UnauthorizedInterceptorTest {
    @Test
    fun `protected 401 notifies and replaces backend message`() {
        val server = MockWebServer()
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"code":401,"status":"error","message":"JWT malformed"}""")
        )
        server.start()
        try {
            val notifier = UnauthorizedNotifier()
            val client = OkHttpClient.Builder()
                .addInterceptor(UnauthorizedInterceptor(notifier))
                .build()
            val response = client.newCall(
                Request.Builder().url(server.url("tenants/1")).build()
            ).execute()

            assertThat(notifier.isUnauthorized.value).isTrue()
            assertThat(response.body!!.string()).contains("Please sign in again")
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `sign in 401 does not trigger unauthorized prompt`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401).setBody("invalid credentials"))
        server.start()
        try {
            val notifier = UnauthorizedNotifier()
            val client = OkHttpClient.Builder()
                .addInterceptor(UnauthorizedInterceptor(notifier))
                .build()
            val response = client.newCall(
                Request.Builder().url(server.url("users/sign_in")).build()
            ).execute()

            assertThat(notifier.isUnauthorized.value).isFalse()
            assertThat(response.body!!.string()).isEqualTo("invalid credentials")
        } finally {
            server.shutdown()
        }
    }
}
