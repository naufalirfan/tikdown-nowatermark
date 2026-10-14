# TikDown — TikTok Downloader No Watermark (Android)

MVP sesuai PRD Gemini. Test AdMob IDs default (ganti di `AdIds` / `local.properties` untuk produksi).

## Quick start
1. Buka di Android Studio Hedgehog+ (AGP 8.4.1, Kotlin 1.9.22, compileSdk 34)
2. Sync Gradle → Run
3. Copy link TikTok → buka app → auto-paste → Proses Link → pilih Video No WM / MP3

## Konfigurasi backend
`DownloadRepository.baseUrl = https://tikdown-api.example.com/` — ganti ke server kamu.
Endpoint yang diharapkan:
```
GET /api/info?url={tiktokUrl}
→ { code, author, title, thumbnail, videoUrl, musicUrl }
```
Tanpa backend, fetch akan error tertangani (pesan "cek BASE_URL").

## AdMob
- Test App ID: `ca-app-pub-3940256099942544~3347511713` (AndroidManifest)
- Banner/Interstitial/Native/AppOpen/Rewarded pakai test IDs di `ads/AdManager.kt`
- Frequency cap Interstitial: 3/jam, preload, gagal load → download tetap jalan
- UMP consent dipanggil di `TikDownApp`
- Banner Adaptive di Home & History (sticky bottom), Interstitial setelah Download, Native tiap 4 item History, App Open di onResume (preload)

## Struktur
- `data/api` Retrofit, `data/db` Room (downloads), `data/repository` glue
- `ads/AdManager` caps & preload
- `service/DownloadService` foreground notification + progress
- `util/ClipboardHelper` auto-paste
- `MainActivity` Compose single-activity, 2 tab (Beranda/Riwayat)

## Kepatuhan
- Disclaimer non-afiliasi di UI
- Tidak minta login TikTok
- Jarak tombol Download vs Banner ≥16dp (Column spacing), tidak ada accidental click
- Backend cloud → scraper fix tanpa update APK

## Next (Fase 2)
- Native Advanced loader real (AdLoader)
- Rewarded untuk 4K/Batch
- BackgroundDownload dengan WorkManager + progress notification binding ke DownloadService

## Iklan — AdMob belum ada? Pakai ini
- `ads/AdsConfig.kt` → `USE_TEST_ADS = true` = Google Test IDs (fill 100%, anti-banned, aman untuk review/demo/dogfood).
- JANGAN pakai jaringan iklan lain (Unity/AppLovin/dll) sebelum AdMob — butuh akun + SDK masing-masing, malah nambah kerja tanpa revenue. Satu-satunya yang jalan tanpa akun adalah **House Ads** (sudah built-in): kalau AdMob no-fill, banner otomatis jadi promo Premium sendiri (CTA → tab Premium).
- Setelah akun AdMob aktif (butuh APK tayang di Play Store dulu): daftar AdMob → buat 5 unit (Banner/Interstitial/Native/AppOpen/Rewarded) → tempel ke `PROD_*` di `AdsConfig` → set `USE_TEST_ADS = false` → rebuild.
