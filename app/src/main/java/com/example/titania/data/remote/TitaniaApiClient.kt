package com.example.titania.data.remote

import com.example.titania.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiException(message: String, val code: Int? = null) : IOException(message)

class TitaniaApiClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS) // AI deep audit can take longer
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val quickClient: OkHttpClient = client.newBuilder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun checkHealth(baseUrl: String): Pair<RootRes, Long> = withContext(Dispatchers.IO) {
        val url = "${normalizeBaseUrl(baseUrl)}/"
        val req = Request.Builder().url(url).get().build()
        val start = System.currentTimeMillis()
        quickClient.newCall(req).execute().use { res ->
            val latency = System.currentTimeMillis() - start
            val body = res.body.string()
            if (!res.isSuccessful) {
                throw ApiException(parseErrorDetail(body, res.code), res.code)
            }
            val parsed = json.decodeFromString<RootRes>(body)
            parsed to latency
        }
    }

    private suspend inline fun <reified T> get(
        baseUrl: String,
        path: String,
        query: Map<String, String?> = emptyMap()
    ): T = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(baseUrl, path, query)
        val req = Request.Builder().url(fullUrl).get().build()
        client.newCall(req).execute().use { res ->
            val body = res.body.string()
            if (!res.isSuccessful) throw ApiException(parseErrorDetail(body, res.code), res.code)
            json.decodeFromString<T>(body)
        }
    }

    private suspend inline fun <reified Req, reified Res> post(
        baseUrl: String,
        path: String,
        payload: Req
    ): Res = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(baseUrl, path)
        val encoded = json.encodeToString(payload)
        val req = Request.Builder()
            .url(fullUrl)
            .post(encoded.toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body.string()
            if (!res.isSuccessful) throw ApiException(parseErrorDetail(body, res.code), res.code)
            json.decodeFromString<Res>(body)
        }
    }

    private suspend inline fun <reified Req, reified Res> patch(
        baseUrl: String,
        path: String,
        payload: Req
    ): Res = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(baseUrl, path)
        val encoded = json.encodeToString(payload)
        val req = Request.Builder()
            .url(fullUrl)
            .patch(encoded.toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body.string()
            if (!res.isSuccessful) throw ApiException(parseErrorDetail(body, res.code), res.code)
            json.decodeFromString<Res>(body)
        }
    }

    private suspend fun delete(baseUrl: String, path: String) = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(baseUrl, path)
        val req = Request.Builder().url(fullUrl).delete().build()
        client.newCall(req).execute().use { res ->
            val body = res.body.string()
            if (!res.isSuccessful) throw ApiException(parseErrorDetail(body, res.code), res.code)
        }
    }

    private fun buildUrl(baseUrl: String, path: String, query: Map<String, String?> = emptyMap()): String {
        val cleanBase = normalizeBaseUrl(baseUrl)
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        val parsed = (cleanBase + cleanPath).toHttpUrlOrNull()
            ?: throw ApiException("URL server tidak valid: $cleanBase$cleanPath")
        val builder = parsed.newBuilder()
        query.forEach { (k, v) ->
            if (!v.isNullOrBlank()) builder.addQueryParameter(k, v)
        }
        return builder.build().toString()
    }

    private fun parseErrorDetail(body: String, code: Int): String {
        if (body.isBlank()) return "HTTP $code"
        return runCatching {
            val obj = json.parseToJsonElement(body).jsonObject
            val detail: JsonElement = obj["detail"] ?: return "HTTP $code"
            when (detail) {
                is JsonArray -> detail.joinToString("; ") { item ->
                    if (item is JsonObject) {
                        item["msg"]?.jsonPrimitive?.content ?: item.toString()
                    } else item.toString()
                }
                else -> detail.jsonPrimitive.content
            }
        }.getOrElse { "HTTP $code" }
    }

    // Wallets & Balance
    suspend fun getBalance(baseUrl: String): BalanceRes = get(baseUrl, "/balance")
    suspend fun getWallets(baseUrl: String): List<WalletRes> = get(baseUrl, "/wallets")
    suspend fun createWallet(baseUrl: String, req: WalletCreate): WalletRes = post(baseUrl, "/wallets", req)
    suspend fun updateWallet(baseUrl: String, id: Int, req: WalletUpdate): WalletRes = patch(baseUrl, "/wallets/$id", req)
    suspend fun deleteWallet(baseUrl: String, id: Int) = delete(baseUrl, "/wallets/$id")

    // Savings
    suspend fun getSavings(baseUrl: String): List<SavingRes> = get(baseUrl, "/savings")
    suspend fun createSaving(baseUrl: String, req: SavingCreate): SavingRes = post(baseUrl, "/savings", req)
    suspend fun updateSaving(baseUrl: String, id: Int, req: SavingUpdate): SavingRes = patch(baseUrl, "/savings/$id", req)
    suspend fun deleteSaving(baseUrl: String, id: Int) = delete(baseUrl, "/savings/$id")
    suspend fun allocateSaving(baseUrl: String, id: Int, req: SavingAllocate): SavingRes = post(baseUrl, "/savings/$id/allocate", req)

    // Categories
    suspend fun getCategories(baseUrl: String, type: String? = null, parentId: Int? = null): List<CategoryRes> =
        get(baseUrl, "/categories", mapOf("type" to type, "parent_id" to parentId?.toString()))
    suspend fun createCategory(baseUrl: String, req: CategoryCreate): CategoryRes = post(baseUrl, "/categories", req)
    suspend fun updateCategory(baseUrl: String, id: Int, req: CategoryUpdate): CategoryRes = patch(baseUrl, "/categories/$id", req)
    suspend fun deleteCategory(baseUrl: String, id: Int) = delete(baseUrl, "/categories/$id")

    // Transactions & Transfer
    suspend fun addTransaction(baseUrl: String, req: TransactionCreate): TransactionRes = post(baseUrl, "/add", req)
    suspend fun updateTransaction(baseUrl: String, id: Int, req: TransactionUpdate): TransactionRes = patch(baseUrl, "/transactions/$id", req)
    suspend fun deleteTransaction(baseUrl: String, id: Int) = delete(baseUrl, "/transactions/$id")
    suspend fun transfer(baseUrl: String, req: TransferCreate): List<TransactionRes> = post(baseUrl, "/transfer", req)
    suspend fun getHistory(
        baseUrl: String,
        walletId: Int? = null,
        categoryId: Int? = null,
        type: String? = null,
        limit: Int = 100,
        offset: Int = 0
    ): List<TransactionRes> = get(
        baseUrl,
        "/history",
        mapOf(
            "wallet_id" to walletId?.toString(),
            "category_id" to categoryId?.toString(),
            "type" to type,
            "limit" to limit.toString(),
            "offset" to offset.toString()
        )
    )

    // Contacts
    suspend fun getContacts(baseUrl: String): List<ContactRes> = get(baseUrl, "/contacts")
    suspend fun createContact(baseUrl: String, req: ContactCreate): ContactRes = post(baseUrl, "/contacts", req)
    suspend fun updateContact(baseUrl: String, id: Int, req: ContactUpdate): ContactRes = patch(baseUrl, "/contacts/$id", req)
    suspend fun deleteContact(baseUrl: String, id: Int) = delete(baseUrl, "/contacts/$id")

    // Debts
    suspend fun getDebts(
        baseUrl: String,
        type: String? = null,
        status: String? = null,
        contactId: Int? = null,
        categoryId: Int? = null
    ): List<DebtRes> = get(
        baseUrl,
        "/debts",
        mapOf(
            "type" to type,
            "status" to status,
            "contact_id" to contactId?.toString(),
            "category_id" to categoryId?.toString()
        )
    )
    suspend fun createDebt(baseUrl: String, req: DebtCreate): DebtRes = post(baseUrl, "/debts", req)
    suspend fun updateDebt(baseUrl: String, id: Int, req: DebtUpdate): DebtRes = patch(baseUrl, "/debts/$id", req)
    suspend fun deleteDebt(baseUrl: String, id: Int) = delete(baseUrl, "/debts/$id")
    suspend fun settleDebt(baseUrl: String, id: Int, req: DebtSettle): DebtRes = post(baseUrl, "/debts/$id/settle", req)

    // Summary & AI
    suspend fun getSummary(baseUrl: String, days: Int = 30): SummaryRes =
        get(baseUrl, "/summary", mapOf("days" to days.toString()))
    suspend fun runAiAudit(baseUrl: String, req: AiAuditReq): AiAuditRes = post(baseUrl, "/ai/audit", req)
    suspend fun getAiLogs(baseUrl: String, limit: Int = 20): List<AiAuditRes> =
        get(baseUrl, "/ai/logs", mapOf("limit" to limit.toString()))
}
