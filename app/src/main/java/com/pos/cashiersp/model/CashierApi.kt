package com.pos.cashiersp.model

import com.pos.cashiersp.common.HTTPStatus
import com.pos.cashiersp.model.dto.CashierDataDto
import com.pos.cashiersp.model.dto.CreatedExpenseCategoryDto
import com.pos.cashiersp.model.dto.CreatedExpenseDto
import com.pos.cashiersp.model.dto.EditedExpenseCategoryDto
import com.pos.cashiersp.model.dto.EditedExpenseDto
import com.pos.cashiersp.model.dto.ExpenseCategoriesDto
import com.pos.cashiersp.model.dto.FindTransactionsByIdDto
import com.pos.cashiersp.model.dto.GetAllStoreDto
import com.pos.cashiersp.model.dto.GetTenantWithUserDto
import com.pos.cashiersp.model.dto.LoginResponseDto
import com.pos.cashiersp.model.dto.SearchTransactionsDto
import com.pos.cashiersp.model.dto.SearchExpensesDto
import com.pos.cashiersp.model.dto.SignUpResponseDto
import com.pos.cashiersp.model.dto.StoreStockGetV2Dto
import com.pos.cashiersp.model.dto.TenantGetMembersDto
import com.pos.cashiersp.model.dto.request_body.CancelTransactionBody
import com.pos.cashiersp.model.dto.request_body.CreateTransactionParams
import com.pos.cashiersp.model.dto.request_body.ExpenseCategoryRequestBody
import com.pos.cashiersp.model.dto.request_body.ExpenseIdBody
import com.pos.cashiersp.model.dto.request_body.ExpenseRequestBody
import com.pos.cashiersp.model.dto.request_body.LoginRequestBody
import com.pos.cashiersp.model.dto.request_body.NewTenantRequestBody
import com.pos.cashiersp.model.dto.request_body.PurchasedItemListLogsRequestBody
import com.pos.cashiersp.model.dto.request_body.SearchExpensesRequestBody
import com.pos.cashiersp.model.dto.request_body.SearchTransactionsRequestBody
import com.pos.cashiersp.model.dto.request_body.SignUpWithEmailAndPasswordRequestBody
import com.pos.cashiersp.model.dto.response_body.PaymentStatusResponse
import com.pos.cashiersp.model.dto.response_body.PurchasedItemListLogsResponse
import com.pos.cashiersp.model.dto.response_body.TransactionResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CashierApi {
    // Tenant
    @GET("tenants/members/{tenantId}")
    suspend fun getTenantMembers(@Path("tenantId") tenantId: String)
            : Response<HTTPStatus.SuccessResponse<TenantGetMembersDto>>

    @GET("tenants/{tenantId}")
    suspend fun getTenantWithUser(@Path("tenantId") tenantId: String):
            Response<HTTPStatus.SuccessResponse<GetTenantWithUserDto>>

    @POST("tenants/new")
    suspend fun newTenant(@Body newTenantRequest: NewTenantRequestBody)
            : Response<ResponseBody>

    // User
    @POST("users/sign_in")
    suspend fun loginRequest(@Body loginRequest: LoginRequestBody)
            : Response<HTTPStatus.SuccessResponse<LoginResponseDto>>

    @POST("users/sign_up")
    suspend fun signUpWithEmailAndPassword(@Body signUpWithEmailAndPassword: SignUpWithEmailAndPasswordRequestBody)
            : Response<HTTPStatus.SuccessResponse<SignUpResponseDto>>

    // Store
    @GET("stores/{tenantId}")
    suspend fun storeGetAll(
        @Path("tenantId") tenantId: Int,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("include_non_active") includeNonActive: Boolean
    ): Response<HTTPStatus.SuccessResponse<GetAllStoreDto>>

    // Store Stock
    @GET("store_stocks/v2/{tenantId}")
    suspend fun storeStockGetV2(
        @Path("tenantId") tenantId: Int,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("store_id") storeId: Int,
        @Query("name_query") nameQuery: String,
    ): Response<HTTPStatus.SuccessResponse<StoreStockGetV2Dto>>

    @GET("store_stocks/load_cashier_data/{tenantId}")
    suspend fun loadCashierData(
        @Path("tenantId") tenantId: Int,
        @Query("store_id") storeId: Int,
    ): Response<HTTPStatus.SuccessResponse<CashierDataDto>>

    // Order Items
    @POST("order_items/transactions/{tenantId}")
    suspend fun transactions(
        @Body createTransactionParams: CreateTransactionParams,
        @Path("tenantId") tenantId: Int,
    ): Response<HTTPStatus.SuccessResponse<TransactionResponse>>

    @POST("order_items/search/{tenantId}")
    suspend fun searchTransactions(
        @Path("tenantId") tenantId: Int,
        @Body searchTransactionsRequestBody: SearchTransactionsRequestBody
    ): Response<HTTPStatus.SuccessResponse<SearchTransactionsDto>>

    @GET("order_items/details/{tenantId}")
    suspend fun findTransactionsById(
        @Path("tenantId") tenantId: Int,
        @Query("order_item_id") id: Int
    ): Response<HTTPStatus.SuccessResponse<FindTransactionsByIdDto>>

    @GET("order_items/transactions/{tenantId}")
    suspend fun checkTransactionStatus(
        @Path("tenantId") tenantId: Int,
        @Query("order_item_id") orderItemId: Int,
        @Query("transaction_id") transactionId: String,
    ): Response<HTTPStatus.SuccessResponse<PaymentStatusResponse>>

    @PATCH("order_items/transactions/{tenantId}")
    suspend fun cancelTransaction(
        @Path("tenantId") tenantId: Int,
        @Body cancelTransactionBody: CancelTransactionBody,
    ): Response<HTTPStatus.SuccessResponse<PaymentStatusResponse>>

    @POST("purchased_item_list/logs/{tenantId}")
    suspend fun purchasedItemListLogs(
        @Body purchasedItemListLogsRequestBody: PurchasedItemListLogsRequestBody,
        @Path("tenantId") tenantId: Int,
    ): Response<HTTPStatus.SuccessResponse<PurchasedItemListLogsResponse>>

    // Expenses
    @POST("expenses/search/{tenantId}")
    suspend fun searchExpenses(
        @Path("tenantId") tenantId: Int,
        @Body body: SearchExpensesRequestBody,
    ): Response<HTTPStatus.SuccessResponse<SearchExpensesDto>>

    @POST("expenses/{tenantId}")
    suspend fun createExpense(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseRequestBody,
    ): Response<HTTPStatus.SuccessResponse<CreatedExpenseDto>>

    @PUT("expenses/{tenantId}")
    suspend fun editExpense(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseRequestBody,
    ): Response<HTTPStatus.SuccessResponse<EditedExpenseDto>>

    // DELETE with a JSON body (same as the web), returns 204
    @HTTP(method = "DELETE", path = "expenses/{tenantId}", hasBody = true)
    suspend fun deleteExpense(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseIdBody,
    ): Response<Unit>

    @GET("expense_categories/{tenantId}")
    suspend fun getExpenseCategories(
        @Path("tenantId") tenantId: Int,
    ): Response<HTTPStatus.SuccessResponse<ExpenseCategoriesDto>>

    @POST("expense_categories/{tenantId}")
    suspend fun createExpenseCategory(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseCategoryRequestBody,
    ): Response<HTTPStatus.SuccessResponse<CreatedExpenseCategoryDto>>

    @PUT("expense_categories/{tenantId}")
    suspend fun editExpenseCategory(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseCategoryRequestBody,
    ): Response<HTTPStatus.SuccessResponse<EditedExpenseCategoryDto>>

    @HTTP(method = "DELETE", path = "expense_categories/{tenantId}", hasBody = true)
    suspend fun deleteExpenseCategory(
        @Path("tenantId") tenantId: Int,
        @Body body: ExpenseCategoryRequestBody,
    ): Response<Unit>
}