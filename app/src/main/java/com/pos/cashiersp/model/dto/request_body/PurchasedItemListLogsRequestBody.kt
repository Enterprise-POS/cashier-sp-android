package com.pos.cashiersp.model.dto.request_body

import com.google.gson.annotations.SerializedName

data class PurchasedItemListLogsRequestBody(
    @SerializedName("item_ids")
    val itemIds: List<Int>,
    @SerializedName("store_id")
    val storeId: Int,
    @SerializedName("limit")
    val limit: Int,
    @SerializedName("page")
    val page: Int,
    @SerializedName("filters")
    val filters: List<Filter>?,
    @SerializedName("date_filter")
    val dateFilter: DateFilter?,
)
