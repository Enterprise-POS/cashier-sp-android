package com.pos.cashiersp.model.dto.request_body


import com.google.gson.annotations.SerializedName
import com.pos.cashiersp.model.domain.OrderItem
import com.pos.cashiersp.model.dto.Item
import com.pos.cashiersp.presentation.util.PaymentMethod
import com.pos.cashiersp.presentation.util.PaymentStatus
import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
data class CreateTransactionParams(
    @SerializedName("items")
    val items: List<Item>,

    @SerializedName("purchased_price")
    val purchasedPrice: Int,
    @SerializedName("total_quantity")
    val totalQuantity: Int,
    @SerializedName("total_amount")
    val totalAmount: Int,
    @SerializedName("discount_amount")
    val discountAmount: Int,
    @SerializedName("sub_total")
    val subTotal: Int,

    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("tenant_id")
    val tenantId: Int,
    @SerializedName("store_id")
    val storeId: Int,

    @SerializedName("payment_type")
    val paymentMethod: PaymentMethod,
    @SerializedName("apply_vouchers")
    val applyVouchers: List<String>,
    @SerializedName("transaction_id")
    val transactionId: String = ""
)

// Because CreateTransactionParams is for requesting. createdAt,transactionId must be assigned manually
fun CreateTransactionParams.toOrderItemDomain(
    transactionId: Int,
    createdAt: Calendar,
    storeName: String = ""
): OrderItem {
    return OrderItem(
        id = transactionId,
        createdAt = createdAt,
        discountAmount = this.discountAmount,
        storeId = this.storeId,
        tenantId = this.tenantId,
        totalAmount = this.totalAmount,
        subtotal = this.subTotal,
        totalQuantity = this.totalQuantity,
        purchasedPrice = this.purchasedPrice,
        paymentMethod = this.paymentMethod,
        storeName = storeName,
        transactionId = this.transactionId,

        // Because this data class is use for printing value, we don't really care the payment status
        // Or just reference the value after transaction began
        paymentStatus = PaymentStatus.PENDING,
        paymentURL = "",
        paymentToken = "",
    )
}