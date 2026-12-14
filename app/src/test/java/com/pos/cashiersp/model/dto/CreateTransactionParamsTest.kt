package com.pos.cashiersp.model.dto

import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.pos.cashiersp.model.domain.CartItem
import com.pos.cashiersp.model.domain.Category
import com.pos.cashiersp.model.domain.Item as DomainItem
import com.pos.cashiersp.model.domain.StoreStock
import com.pos.cashiersp.model.dto.request_body.CreateTransactionParams
import com.pos.cashiersp.presentation.util.PaymentMethod
import org.junit.Test
import java.util.Date

class CreateTransactionParamsTest {
    @Test
    fun `cart quantity becomes one transaction item with combined total`() {
        val cartItem = CartItem(
            category = Category(1, "Drinks", 1, Date()),
            storeStock = StoreStock(
                id = 1,
                itemId = 42,
                itemName = "Water",
                price = 1_500,
                stocks = 10,
                createdAt = "",
                lastUpdate = "",
                storeId = 1,
                stockType = StockType.TRACKED
            ),
            item = DomainItem(
                itemId = 42,
                tenantId = 1,
                itemName = "Water",
                stocks = 10,
                isActive = true,
                stockType = StockType.TRACKED,
                basePrice = 1_000
            ),
            quantity = 2
        )

        val transactionItems = listOf(cartItem).map(CartItem::toTransactionItem)

        assertThat(transactionItems).hasSize(1)
        assertThat(transactionItems.single().quantity).isEqualTo(2)
        assertThat(transactionItems.single().totalAmount).isEqualTo(3_000)
    }

    @Test
    fun `applied voucher codes serialize in transaction request`() {
        val params = CreateTransactionParams(
            items = emptyList(),
            purchasedPrice = 20_000,
            totalQuantity = 1,
            totalAmount = 19_000,
            discountAmount = 1_000,
            subTotal = 20_000,
            userId = 167,
            tenantId = 333,
            storeId = 141,
            paymentMethod = PaymentMethod.CASH,
            applyVouchers = listOf("FZ10"),
        )

        val requestBody = JsonParser.parseString(Gson().toJson(params)).asJsonObject

        assertThat(requestBody.getAsJsonArray("apply_vouchers").map { it.asString })
            .containsExactly("FZ10")
    }
}
