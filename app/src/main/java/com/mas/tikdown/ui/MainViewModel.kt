package com.mas.tikdown.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mas.tikdown.data.api.TikInfoResponse
import com.mas.tikdown.data.repository.DownloadRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

data class UiState(
    val inputUrl: String = "",
    val info: TikInfoResponse? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val lastFile: File? = null,
    val isPremium: Boolean = false,
    val hdTokens: Int = 0
)

class MainViewModel : ViewModel() {
    private var repo: DownloadRepository? = null
    private var quota: com.mas.tikdown.premium.QuotaManager? = null
    private var premium: com.mas.tikdown.billing.PremiumManager? = null
    private var appCtx: Context? = null
    fun attach(ctx: Context) {
        appCtx = ctx.applicationContext
        if (repo == null) repo = DownloadRepository(ctx.applicationContext)
        if (quota == null) quota = com.mas.tikdown.premium.QuotaManager(ctx.applicationContext)
        if (premium == null) {
            premium = com.mas.tikdown.billing.PremiumManager(ctx.applicationContext).also { it.start() }
        }
        refreshEntitlement()
    }
    fun premiumMgr(): com.mas.tikdown.billing.PremiumManager? = premium
    fun quotaMgr(): com.mas.tikdown.premium.QuotaManager? = quota
    fun refreshEntitlement() {
        val p = premium?.isPremium() ?: false
        _state.update { it.copy(isPremium = p, hdTokens = quota?.hdTokens() ?: 0) }
    }
    fun grantHdToken() { quota?.grantHdToken(); refreshEntitlement() }
    fun canUseHd(): Boolean = _state.value.isPremium || (quota?.hasHdToken() == true)
    fun consumeSdNoAdQuota(): Boolean = _state.value.isPremium || (quota?.consumeSdNoAdQuota() == true)
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    val history = MutableStateFlow<List<com.mas.tikdown.data.db.DownloadEntity>>(emptyList())

    fun setInput(s: String) { _state.update { it.copy(inputUrl = s, error = null, success = null) } }

    fun fetchInfo() {
        val url = _state.value.inputUrl.trim()
        if (url.isBlank()) { _state.update { it.copy(error = "Tempel link TikTok dulu") }; return }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, info = null) }
            val r = repo!!.fetchInfo(url)
            r.onSuccess { _state.update { s -> s.copy(loading = false, info = it) } }
             .onFailure { _state.update { s -> s.copy(loading = false, error = it.message ?: "Gagal memproses link") } }
        }
    }

    // Kualitas yang dibatasi, bukan jumlah: gratis = SD 576p, HD/4K = premium atau 1 token iklan
    fun download(asAudio: Boolean, preferHd: Boolean, onDone: (Result<File>) -> Unit) {
        val info = _state.value.info ?: return
        val prem = premium?.isPremium() == true
        val wantHd = preferHd && !asAudio
        if (wantHd && !prem) {
            // konsumsi 1 token rewarded bila ada
            if (quota?.consumeHdToken() != true) {
                _state.update { it.copy(error = "HD/4K khusus Premium — tonton iklan untuk 1x HD gratis") }
                onDone(Result.failure(Exception("hd-locked"))); return
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, success = null) }
            val r = repo!!.downloadToGallery(info, asAudio, preferHd = wantHd || prem && !asAudio)
            r.getOrNull()?.let { f -> appCtx?.let { com.mas.tikdown.util.DownloadNotifier.success(it, f, asAudio) } }
            _state.update {
                it.copy(
                    loading = false,
                    lastFile = r.getOrNull(),
                    success = r.getOrNull()?.let { f -> "Berhasil diunduh: ${f.name}" },
                    error = r.exceptionOrNull()?.message
                )
            }
            refreshEntitlement()
            onDone(r)
        }
    }
    // backward-compat lama
    fun download(asAudio: Boolean, onDone: (Result<File>) -> Unit) = download(asAudio, preferHd = false, onDone = onDone)

    fun observeHistory() {
        viewModelScope.launch {
            repo?.historyFlow()?.collect { history.value = it }
        }
    }
}
