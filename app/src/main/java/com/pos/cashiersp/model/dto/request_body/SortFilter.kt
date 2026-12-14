package com.pos.cashiersp.model.dto.request_body

import com.google.gson.annotations.SerializedName

/**
 * Sortable columns, matching the "column" values the backend request expects
 */
enum class SortColumn(val apiName: String, val displayName: String) {
    @SerializedName("created_at")
    DATE("created_at", "Date"),

    @SerializedName("total_amount")
    TOTAL_AMOUNT("total_amount", "Total Amount"),

    @SerializedName("quantity")
    QUANTITY("quantity", "Quantity")
}

data class Filter(
    @SerializedName("column")
    val column: SortColumn,
    @SerializedName("ascending")
    val ascending: Boolean = true
)
