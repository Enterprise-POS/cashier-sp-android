package com.pos.cashiersp.presentation.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Holds the app-wide unauthorized prompt state shared by networking and the UI. */
@Singleton
class UnauthorizedNotifier @Inject constructor() {
    private val _isUnauthorized = MutableStateFlow(false)
    val isUnauthorized: StateFlow<Boolean> = _isUnauthorized.asStateFlow()

    /** Marks that a protected request requires the user to sign in again. */
    fun notifyUnauthorized() {
        _isUnauthorized.value = true
    }

    /** Dismisses the prompt after the user closes it or begins signing in. */
    fun dismiss() {
        _isUnauthorized.value = false
    }
}
