package com.pos.cashiersp.model.dto.request_body

data class QueryFilter(
    val column: String,
    val ascending: Boolean,
)
