package com.mas.tikdown

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import androidx.compose.ui.viewinterop.AndroidView
import com.mas.tikdown.ads.AdIds
import com.mas.tikdown.ads.AdManager
import com.mas.tikdown.ads.AdsConfig
import com.mas.tikdown.ui.MainViewModel
import com.mas.tikdown.util.getTikTokLinkFromClipboard
import com.mas.tikdown.util.isValidTikTokUrl

class MainActivity : ComponentActivity() {
    lateinit var adManager: AdManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 13+ butuh izin runtime untuk notifikasi "unduhan selesai"
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        adManager = AdManager(this)
        // GMS Ads bisa throw di device tanpa Play Services / di Robolectric.
        // Startup tidak boleh crash hanya karena iklan gagal preload.
        try {
            adManager.preloadInterstitial()
            adManager.preloadAppOpen()
            adManager.preloadRewarded()
        } catch (t: Throwable) {
            android.util.Log.w("TikDown", "Ad preload gagal (tanpa GMS?): ${t.message}")
        }
        setContent { TikDownAppContent(adManager) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TikDownAppContent(adManager: AdManager) {
    val ctx = LocalContext.current
    val act = ctx as? MainActivity
    val vm: MainViewModel = viewModel()
    LaunchedEffect(Unit) { vm.attach(ctx); vm.observeHistory() }
    LaunchedEffect(Unit) {
        val link = ctx.getTikTokLinkFromClipboard()
        if (link != null) vm.setInput(link)
    }
    val state by vm.state.collectAsState()
    val history by vm.history.collectAsState()
    var tab by remember { mutableStateOf(0) } // 0 Beranda, 1 Riwayat, 2 Premium
    // refresh premium after billing callback delay; buka tab Premium = retry koneksi billing
    LaunchedEffect(tab) { vm.refreshEntitlement(); if (tab == 2) vm.premiumMgr()?.start() }

    val isPremium = state.isPremium

    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("TikDown — No Watermark") },
                    actions = {
                        if (isPremium) AssistChip(onClick = { tab = 2 }, label = { Text("★ Premium") })
                        else AssistChip(onClick = { tab = 2 }, label = { Text("Go Premium") })
                    }
                )
            },
            bottomBar = {
                Column {
                    if (!isPremium) BannerAd(onHouseClick = { tab = 2 })
                    NavigationBar {
                        NavigationBarItem(selected = tab==0, onClick = { tab=0 }, label = { Text("Beranda") }, icon = { Text("⬇") })
                        NavigationBarItem(selected = tab==1, onClick = { tab=1 }, label = { Text("Riwayat") }, icon = { Text("≡") })
                        NavigationBarItem(selected = tab==2, onClick = { tab=2 }, label = { Text("Premium") }, icon = { Text("★") })
                    }
                }
            }
        ) { pad ->
            val scroll = rememberScrollState()
            Column(
                Modifier.padding(pad).padding(16.dp).fillMaxSize()
                    .then(if (tab != 1) Modifier.verticalScroll(scroll) else Modifier),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(ctx.getString(com.mas.tikdown.R.string.disclaimer), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)

                when (tab) {
                    0 -> {
                        // info kualitas (bukan kuota) + banner iklan
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if(isPremium) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if(isPremium) "★ Premium — Unlimited + 4K, tanpa iklan" else "Gratis unlimited (SD 576p). HD/4K: Premium atau 1 token iklan.", style = MaterialTheme.typography.labelMedium)
                                    if (!isPremium && state.hdTokens > 0) Text("HD tokens: ${state.hdTokens}", style = MaterialTheme.typography.labelSmall)
                                }
                                if (!isPremium) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BannerAd(onHouseClick = { tab = 2 })
                                    }
                                }
                            }
                        }
                        OutlinedTextField(value = state.inputUrl, onValueChange = { vm.setInput(it) },
                            label = { Text(ctx.getString(com.mas.tikdown.R.string.paste_hint)) },
                            modifier = Modifier.fillMaxWidth(), singleLine = true)
                        if (state.inputUrl.isNotBlank() && !isValidTikTokUrl(state.inputUrl)) {
                            Text("URL tidak terlihat seperti link TikTok", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(onClick = { vm.fetchInfo() }, enabled = !state.loading && state.inputUrl.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                            Text(if (state.loading) ctx.getString(com.mas.tikdown.R.string.processing) else "Proses Link")
                        }
                        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        state.success?.let {
                            Text("✓ $it", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                        }

                        state.info?.let { info ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val thumb = info.resolvedThumbnail ?: info.thumbnail
                                    thumb?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxWidth().height(180.dp)) }
                                    Text(info.title ?: "Video TikTok", style = MaterialTheme.typography.titleMedium)
                                    info.author?.let { Text("@$it", style = MaterialTheme.typography.labelMedium) }

                                    // SD 576p — selalu boleh, gratis unlimited
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                // SD 576p: 2x pertama per hari langsung tanpa ads, ke-3 dst. tampilkan interstitial setelah download
                                                val freeNoAd = vm.consumeSdNoAdQuota()
                                                vm.download(false, preferHd = false) { res ->
                                                    if (!freeNoAd && res.isSuccess && act != null && !isPremium) {
                                                        adManager.showInterstitialIfAllowed(act) {}
                                                    }
                                                }
                                            },
                                            enabled = !state.loading
                                        ) { Text("SD 576p") }

                                        // HD/4K — premium or rewarded token
                                        val hdEnabled = isPremium || vm.canUseHd()
                                        Button(
                                            onClick = {
                                                if (isPremium || vm.canUseHd()) {
                                                    vm.download(false, preferHd = true) { res ->
                                                        if (res.isSuccess && act != null && !isPremium) {
                                                            adManager.showInterstitialIfAllowed(act) {}
                                                        }
                                                    }
                                                }
                                            },
                                            enabled = hdEnabled && !state.loading
                                        ) { Text("HD/4K") }

                                        // Watch ad for HD if locked
                                        if (!isPremium && !vm.canUseHd()) {
                                            OutlinedButton(onClick = {
                                                if (act != null) {
                                                    adManager.showRewarded(
                                                        activity = act,
                                                        onReward = {
                                                            vm.grantHdToken()
                                                            android.widget.Toast.makeText(ctx, "Token HD +1 didapatkan!", android.widget.Toast.LENGTH_SHORT).show()
                                                            vm.download(false, preferHd = true) {}
                                                        },
                                                        onFail = { errorMsg ->
                                                            android.widget.Toast.makeText(
                                                                ctx,
                                                                "Iklan belum tersedia ($errorMsg). Coba lagi nanti.",
                                                                android.widget.Toast.LENGTH_LONG
                                                            ).show()
                                                        }
                                                    )
                                                }
                                            }) { Text(ctx.getString(com.mas.tikdown.R.string.watch_ad_for_hd)) }
                                        }
                                    }
                                    if (!isPremium && !vm.canUseHd()) {
                                        Text(ctx.getString(com.mas.tikdown.R.string.hd_locked), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    }

                                    OutlinedButton(onClick = {
                                        vm.download(true, preferHd = false) { res ->
                                            if (res.isSuccess && act != null && !isPremium) {
                                                adManager.showInterstitialIfAllowed(act) {}
                                            }
                                        }
                                    }) { Text(ctx.getString(com.mas.tikdown.R.string.download_mp3)) }
                                }
                            }
                        }
                        state.lastFile?.let { f ->
                            AssistChip(onClick = {
                                val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".provider", f)
                                val share = Intent(Intent.ACTION_SEND).apply { type = if(f.extension=="mp3") "audio/*" else "video/*"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                ctx.startActivity(Intent.createChooser(share, "Bagikan"))
                            }, label = { Text("Bagikan ${f.name}") })
                        }
                    }
                    1 -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(history) { idx, item ->
                                Card(Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        item.thumbnail?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.size(64.dp)) }
                                        Column(Modifier.weight(1f)) {
                                            Text(item.title ?: item.filePath.substringAfterLast("/"), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                            Text(item.type + " • " + java.text.SimpleDateFormat("dd MMM yyyy").format(java.util.Date(item.createdAt)), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                if (!isPremium && (idx+1) % 4 == 0) {
                                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                        Text("Native Ad — ${AdIds.NATIVE}", Modifier.padding(12.dp), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            if (history.isEmpty()) { item { Text("Belum ada unduhan", style = MaterialTheme.typography.bodySmall) } }
                        }
                    }
                    2 -> {
                        // Premium screen
                        val pmMgr = vm.premiumMgr()
                        val fallbackNotice = remember { kotlinx.coroutines.flow.MutableStateFlow<String?>(null) }
                        val billingNotice by (pmMgr?.notice ?: fallbackNotice).collectAsState()
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if(isPremium) "★ Kamu Premium" else "Upgrade ke Premium", style = MaterialTheme.typography.titleLarge)
                                Text(if(isPremium) "Unlimited download + 4K + tanpa iklan aktif." else "Free: unduhan unlimited, max 576p + iklan. Premium: 4K, tanpa iklan. Atau nonton iklan untuk 1x HD.", style = MaterialTheme.typography.bodySmall)
                                if (isPremium) {
                                    val pm = vm.premiumMgr()
                                    val s = pm?.state?.collectAsState()?.value
                                    Text("Status: ${if(s?.isLifetime == true) "Lifetime" else if(s?.subActive == true) "Langganan aktif" else "Premium"}", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (!isPremium) {
                            Button(onClick = {
                                val err = act?.let { pmMgr?.buyLifetime(it) }
                                if (err != null) android.widget.Toast.makeText(ctx, err, android.widget.Toast.LENGTH_LONG).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(ctx.getString(com.mas.tikdown.R.string.buy_lifetime)) }
                            OutlinedButton(onClick = {
                                val err = act?.let { pmMgr?.buyMonthly(it) }
                                if (err != null) android.widget.Toast.makeText(ctx, err, android.widget.Toast.LENGTH_LONG).show()
                            }, modifier = Modifier.fillMaxWidth()) { Text(ctx.getString(com.mas.tikdown.R.string.buy_monthly)) }
                            billingNotice?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("1x beli = selamanya. Langganan = auto-renew/batal kapan saja. Butuh Play Console > Products: ${com.mas.tikdown.billing.PremiumIds.LIFETIME} & ${com.mas.tikdown.billing.PremiumIds.MONTHLY}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        } else {
                            OutlinedButton(onClick = { vm.refreshEntitlement() }, modifier = Modifier.fillMaxWidth()) { Text("Refresh status") }
                            TextButton(onClick = { vm.premiumMgr()?.debugReset(); vm.refreshEntitlement() }) { Text("Debug: reset premium") }
                        }
                        // Rewarded teaser
                        if (!isPremium) {
                            var isWatchingAd by remember { mutableStateOf(false) }
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Mau HD gratis tanpa bayar?", style = MaterialTheme.typography.titleSmall)
                                    Text("Tonton 1 iklan 15-30 detik → dapat 1 token HD/4K.", style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        onClick = {
                                            if (act != null && !isWatchingAd) {
                                                isWatchingAd = true
                                                adManager.showRewarded(
                                                    activity = act,
                                                    onReward = {
                                                        isWatchingAd = false
                                                        vm.grantHdToken()
                                                        android.widget.Toast.makeText(ctx, "Selamat! Token HD +1 berhasil ditambahkan.", android.widget.Toast.LENGTH_SHORT).show()
                                                    },
                                                    onFail = { errorMsg ->
                                                        isWatchingAd = false
                                                        android.widget.Toast.makeText(
                                                            ctx,
                                                            "Iklan belum tersedia ($errorMsg). Coba lagi nanti.",
                                                            android.widget.Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                )
                                            }
                                        },
                                        enabled = !isWatchingAd,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (isWatchingAd) "Menghubungkan Iklan..." else "Nonton Iklan → +1 HD token (${state.hdTokens})")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Banner: AdMob -> kalau no-fill/gagal load, ganti House Ads (promo Premium sendiri tanpa area kosong)
@Composable
fun BannerAd(modifier: Modifier = Modifier, onHouseClick: () -> Unit = {}) {
    var showHouse by remember { mutableStateOf(false) }

    if (showHouse) {
        // House Ads — iklan promo sendiri, selalu punya isi walau AdMob kosong / offline
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(AdsConfig.House.TITLE, style = MaterialTheme.typography.labelLarge)
                    Text(AdsConfig.House.BODY, style = MaterialTheme.typography.labelSmall, maxLines = 2)
                }
                TextButton(onClick = onHouseClick) { Text(AdsConfig.House.CTA) }
            }
        }
    } else {
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = AdIds.BANNER
                    adListener = object : com.google.android.gms.ads.AdListener() {
                        override fun onAdLoaded() {
                            android.util.Log.d("TikDownAds", "Banner ad loaded successfully (unit: ${AdIds.BANNER})")
                            showHouse = false
                        }

                        override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                            android.util.Log.w("TikDownAds", "Banner failed (code: ${error.code}, msg: ${error.message}) -> fallback to House Ad")
                            showHouse = true
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            },
            modifier = modifier.fillMaxWidth().wrapContentHeight()
        )
    }
}
