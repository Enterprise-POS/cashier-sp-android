package com.pos.cashiersp.model.dto


import com.google.gson.annotations.SerializedName
import com.pos.cashiersp.controller.ReceiptLineItem
import com.pos.cashiersp.model.domain.CartItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// This class is used by CreateTransactionParams
@Serializable
data class Item(
    @SerializedName("item_id")
    val itemId: Int,
    @SerializedName("quantity")
    val quantity: Int,
    // @SerializedName("purchased_price")
    // val purchasedPrice: Int,
    @SerializedName("store_price_snapshot")
    val storePriceSnapshot: Int,

    @SerializedName("discount_amount")
    val discountAmount: Int,
    @SerializedName("total_amount")
    val totalAmount: Int,
    @SerializedName("item_name_snapshot")
    val itemNameSnapshot: String,
    @SerializedName("base_price_snapshot")
    val basePriceSnapshot: Int
)

fun CartItem.toTransactionItem(): Item {
    val unitPrice = storeStock.price
    return Item(
        itemId = item.itemId,
        quantity = quantity,
        storePriceSnapshot = unitPrice,
        discountAmount = 0,
        totalAmount = unitPrice * quantity,
        itemNameSnapshot = item.itemName,
        basePriceSnapshot = item.basePrice
    )
}

fun Item.toReceiptLine(): ReceiptLineItem {
    return ReceiptLineItem(
        name = this.itemNameSnapshot,
        qty = this.quantity,
        unitPrice = this.storePriceSnapshot.toDouble(),
    )
}