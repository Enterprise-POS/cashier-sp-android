package com.pos.cashiersp.model.dto.request_body

data class LoginRequestBody(
    val email: String,
    val password: String,
)

data class SignUpWithEmailAndPasswordRequestBody(
    val email: String,
    val password: String,
    val name: String,
)
