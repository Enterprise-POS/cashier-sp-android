package com.pos.cashiersp.repository

import com.pos.cashiersp.common.HTTPStatus
import com.pos.cashiersp.model.dto.request_body.CreateTransactionParams
import com.pos.cashiersp.model.dto.FindTransactionsByIdDto
import com.pos.cashiersp.model.dto.SearchTransactionsDto
import com.pos.cashiersp.model.dto.response_body.TransactionResponse
import com.pos.cashiersp.model.dto.response_body.PaymentStatusResponse
import com.pos.cashiersp.model.dto.request_body.SearchTransactionsRequestBody
import retrofit2.Response

interface OrderItemRepository {
    suspend fun transactions(
        createTransactionParams: CreateTransactionParams,
        tenantId: Int
    ): Response<HTTPStatus.SuccessResponse<TransactionResponse>>

    suspend fun searchTransactions(
        searchTransactionsRequestBody: SearchTransactionsRequestBody
    ): Response<HTTPStatus.SuccessResponse<SearchTransactionsDto>>

    suspend fun findTransactionsById(
        id: Int,
        tenantId: Int
    ): Response<HTTPStatus.SuccessResponse<FindTransactionsByIdDto>>

    suspend fun checkTransactionStatus(
        tenantId: Int,
        orderItemId: Int,
        transactionId: String,
    ): Response<HTTPStatus.SuccessResponse<PaymentStatusResponse>>

    suspend fun cancelTransaction(
        tenantId: Int,
        orderItemId: Int,
        transactionId: String,
    ): Response<HTTPStatus.SuccessResponse<PaymentStatusResponse>>
}