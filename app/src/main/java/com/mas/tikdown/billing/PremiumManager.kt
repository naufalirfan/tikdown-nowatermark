package com.mas.tikdown.billing

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// Product IDs — buat di Google Play Console > Monetize > Products
// Lifetime: managed product, Sub: subscription
object PremiumIds {
    const val LIFETIME = "tikdown_premium_lifetime" // 60.000 sekali bayar
    const val MONTHLY = "tikdown_premium_monthly"   // 5.000/bulan
}

data class PremiumState(
    val isPremium: Boolean = false,
    val isLifetime: Boolean = false,
    val subActive: Boolean = false,
    val expiryMs: Long = 0L
)

class PremiumManager(private val ctx: Context) : PurchasesUpdatedListener, BillingClientStateListener {
    private val prefs: SharedPreferences = ctx.getSharedPreferences("tikdown_prefs", Context.MODE_PRIVATE)
    private var billing: BillingClient = BillingClient.newBuilder(ctx)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    private val _state = MutableStateFlow(loadCached())
    val state: StateFlow<PremiumState> = _state

    // Pesan terakhir dari Play Billing — dipakai UI supaya tombol tidak gagal diam-diam
    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice

    // Singleton OkHttpClient (ponytail: gunakan Application scope di production untuk connection pool)
    private val httpClient = OkHttpClient()

    // ponytail: Play Billing real; sebelum produk dibuat di Console, billing tetap jalan (query kosong) — app tidak crash, isPremium pakai cache prefs.
    fun start() { if (!billing.isReady) billing.startConnection(this) }

    private fun loadCached(): PremiumState {
        val lifetime = prefs.getBoolean("premium_lifetime", false)
        val expiry = prefs.getLong("premium_sub_expiry", 0L)
        val subActive = expiry > System.currentTimeMillis()
        return PremiumState(isPremium = lifetime || subActive, isLifetime = lifetime, subActive = subActive, expiryMs = expiry)
    }
    private fun saveLifetime() { prefs.edit().putBoolean("premium_lifetime", true).apply(); _state.value = loadCached() }
    private fun saveSub(expiry: Long) { prefs.edit().putLong("premium_sub_expiry", expiry).apply(); _state.value = loadCached() }

    fun isPremium(): Boolean = _state.value.isPremium

    // === Server-side verification (anti-bajak): backend cek purchaseToken ke Google Play Developer API
    // ponytail: fallback grace kalau backend offline — entitlement cache client-side tetap dipakai
    private val VERIFY_URL = "https://tikdown-api-beta.vercel.app/api/verify-purchase"
    private fun verifyServer(purchaseToken: String, productId: String, isSub: Boolean) {
        Thread {
            try {
                val body = JSONObject()
                    .put("purchaseToken", purchaseToken)
                    .put("productId", productId)
                    .put("isSubscription", isSub)
                    .toString()
                val req = Request.Builder().url(VERIFY_URL)
                    .post(body.toRequestBody("application/json".toMediaType())).build()
                httpClient.newCall(req).execute().use { r ->
                    val j = JSONObject(r.body?.string() ?: "{}")
                    if (r.isSuccessful && j.optBoolean("verified", false) && j.optBoolean("isPremium", false)) {
                        if (isSub) saveSub(j.optLong("expiryMs", System.currentTimeMillis() + 30L * 24 * 3600 * 1000))
                        else saveLifetime()
                    } else if (r.code == 403) {
                        // server bilang purchase tidak valid / tidak aktif → cabut entitlement lokal
                        if (isSub) prefs.edit().remove("premium_sub_expiry").apply()
                        else prefs.edit().remove("premium_lifetime").apply()
                        _state.value = loadCached()
                    }
                }
            } catch (_: Exception) {
                // offline / backend mati → biarkan hasil query client-side (grace)
            }
        }.start()
    }

    // === Billing connection ===
    override fun onBillingSetupFinished(r: BillingResult) {
        if (r.responseCode == BillingClient.BillingResponseCode.OK) {
            _notice.value = null
            queryPurchases()
            queryProductDetails()
        } else {
            _notice.value = "Play Billing tidak tersedia (${code(r.responseCode)}). ${r.debugMessage}"
        }
    }
    override fun onBillingServiceDisconnected() {
        _notice.value = "Koneksi Play Billing terputus — coba lagi"
    }

    private fun code(c: Int): String = when (c) {
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "BILLING_UNAVAILABLE"
        BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> "SERVICE_DISCONNECTED"
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> "SERVICE_UNAVAILABLE"
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "ITEM_UNAVAILABLE"
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> "ITEM_ALREADY_OWNED"
        BillingClient.BillingResponseCode.USER_CANCELED -> "USER_CANCELED"
        BillingClient.BillingResponseCode.DEVELOPER_ERROR -> "DEVELOPER_ERROR"
        else -> "code $c"
    }

    private var detailsLifetime: ProductDetails? = null
    private var detailsMonthly: ProductDetails? = null

    private fun queryProductDetails() {
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(
                QueryProductDetailsParams.Product.newBuilder().setProductId(PremiumIds.LIFETIME).setProductType(BillingClient.ProductType.INAPP).build()
            )).build()
        billing.queryProductDetailsAsync(inAppParams) { res, result ->
            if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsLifetime = result.productDetailsList?.find { it.productId == PremiumIds.LIFETIME }
            }
            updateProductNotice()
        }

        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(
                QueryProductDetailsParams.Product.newBuilder().setProductId(PremiumIds.MONTHLY).setProductType(BillingClient.ProductType.SUBS).build()
            )).build()
        billing.queryProductDetailsAsync(subsParams) { res, result ->
            if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsMonthly = result.productDetailsList?.find { it.productId == PremiumIds.MONTHLY }
            }
            updateProductNotice()
        }
    }

    private fun updateProductNotice() {
        _notice.value = if (detailsLifetime == null && detailsMonthly == null)
            "Produk belum tersedia di Play Console (${PremiumIds.LIFETIME}, ${PremiumIds.MONTHLY})."
        else null
    }

    fun queryPurchases() {
        // INAPP
        billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { _, list ->
            if (list.any { it.products.contains(PremiumIds.LIFETIME) && it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
                // client-side cache (offline), lalu double-check server
                saveLifetime()
                list.filter { it.products.contains(PremiumIds.LIFETIME) && it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    .forEach { ack(it); verifyServer(it.purchaseToken, PremiumIds.LIFETIME, false) }
            }
        }
        // SUBS
        billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()) { _, list ->
            val sub = list.find { it.products.contains(PremiumIds.MONTHLY) && it.purchaseState == Purchase.PurchaseState.PURCHASED }
            if (sub != null) {
                // ponytail: expiry simpel +30 hari dari purchaseTime; production pakai Real-time Developer Notifications / server verify
                val expiry = sub.purchaseTime + 30L*24*3600*1000
                if (expiry > System.currentTimeMillis()) saveSub(expiry)
                ack(sub); verifyServer(sub.purchaseToken, PremiumIds.MONTHLY, true)
            }
        }
    }

    private fun ack(p: Purchase) {
        if (!p.isAcknowledged) {
            billing.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
        }
    }

    override fun onPurchasesUpdated(r: BillingResult, list: MutableList<Purchase>?) {
        if (r.responseCode == BillingClient.BillingResponseCode.OK && list != null) {
            _notice.value = null
            list.forEach { p ->
                when {
                    p.purchaseState == Purchase.PurchaseState.PENDING ->
                        _notice.value = "Pembayaran pending — premium aktif setelah pembayaran selesai"
                    p.products.contains(PremiumIds.LIFETIME) -> { saveLifetime(); ack(p); verifyServer(p.purchaseToken, PremiumIds.LIFETIME, false) }
                    p.products.contains(PremiumIds.MONTHLY) -> { saveSub(p.purchaseTime + 30L*24*3600*1000); ack(p); verifyServer(p.purchaseToken, PremiumIds.MONTHLY, true) }
                }
            }
        } else if (r.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryPurchases()
        } else if (r.responseCode != BillingClient.BillingResponseCode.USER_CANCELED) {
            _notice.value = "Pembelian gagal (${code(r.responseCode)}). ${r.debugMessage}"
        }
    }

    /** @return null kalau billing flow terbuka, atau pesan error untuk ditampilkan ke user */
    fun buyLifetime(activity: Activity): String? {
        if (!billing.isReady) { start(); return "Play Billing belum siap — tunggu sebentar lalu coba lagi" }
        val d = detailsLifetime ?: return "Produk ${PremiumIds.LIFETIME} belum tersedia di Play Console"
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build())).build()
        val r = billing.launchBillingFlow(activity, params)
        return if (r.responseCode == BillingClient.BillingResponseCode.OK) null
        else "Tidak bisa membuka pembayaran (${code(r.responseCode)}). ${r.debugMessage}"
    }
    fun buyMonthly(activity: Activity): String? {
        if (!billing.isReady) { start(); return "Play Billing belum siap — tunggu sebentar lalu coba lagi" }
        val d = detailsMonthly ?: return "Langganan ${PremiumIds.MONTHLY} belum tersedia di Play Console"
        val offer = d.subscriptionOfferDetails?.firstOrNull()
            ?: return "Paket langganan belum punya harga/offer aktif di Play Console"
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).setOfferToken(offer.offerToken).build())).build()
        val r = billing.launchBillingFlow(activity, params)
        return if (r.responseCode == BillingClient.BillingResponseCode.OK) null
        else "Tidak bisa membuka langganan (${code(r.responseCode)}). ${r.debugMessage}"
    }

    // Debug helper saat produk belum ada di Play Console — hapus sebelum release!
    // (fakeGrantLifetimeForDebug/fakeGrantSubForDebug sudah dihapus — grant hanya dari billing asli)

    // Untuk testing: reset
    fun debugReset() { prefs.edit().remove("premium_lifetime").remove("premium_sub_expiry").apply(); _state.value = loadCached() }
}
