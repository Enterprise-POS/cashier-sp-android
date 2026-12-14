package com.pos.cashiersp.di

import com.pos.cashiersp.presentation.util.UnauthorizedNotifier
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject

/**
 * Shows the app-wide sign-in prompt for protected requests returning 401.
 *
 * Sign-in and sign-up responses are left unchanged so credential errors remain visible.
 * Other 401 bodies are replaced with a user-facing message before Retrofit parses them.
 */
class UnauthorizedInterceptor @Inject constructor(
    private val unauthorizedNotifier: UnauthorizedNotifier
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val path = response.request.url.encodedPath
        if (response.code != 401 ||
            path.endsWith("/users/sign_in") ||
            path.endsWith("/users/sign_up")
        ) {
            return response
        }

        unauthorizedNotifier.notifyUnauthorized()
        val sanitizedResponse = response.newBuilder()
            .body(
                """{"code":401,"status":"error","message":"Your session has expired or is no longer authorized. Please sign in again."}"""
                    .toResponseBody("application/json; charset=utf-8".toMediaType())
            )
            .build()
        response.close()
        return sanitizedResponse
    }
}
