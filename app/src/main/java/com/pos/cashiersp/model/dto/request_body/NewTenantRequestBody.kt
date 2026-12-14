package com.pos.cashiersp.model.dto.request_body

import com.google.gson.annotations.SerializedName

data class NewTenantRequestBody(
    val name: String,
    @SerializedName("owner_user_id")
    val ownerUserId: Int
)
