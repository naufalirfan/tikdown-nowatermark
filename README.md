# TikDown — TikTok Downloader No Watermark (Android)

Aplikasi Android (Kotlin + Jetpack Compose) untuk download video TikTok tanpa watermark (SD/HD) dan audio MP3 lewat backend cloud. Single-activity, 3 tab: **Beranda / Riwayat / Premium**.

> **Disclaimer:** Tidak berafiliasi dengan TikTok. Pengguna bertanggung jawab atas hak cipta konten yang diunduh. Jangan pakai untuk konten berhak cipta tanpa izin.

- **Package:** `com.mas.tikdown` · **version:** `1.0.0 (code 1)`
- **minSdk 26 / targetSdk 34** · Kotlin `1.9.22` · AGP `8.4.1` · Java 17
- **Repo:** https://github.com/naufalirfan/tikdown-nowatermark

## Download (build jadi)

Release [`v1.0.0`](https://github.com/naufalirfan/tikdown-nowatermark/releases/tag/v1.0.0):

- **APK Debug (instal langsung, ~14 MB):**
  https://github.com/naufalirfan/tikdown-nowatermark/releases/download/v1.0.0/TikDown-v1.0.0-debug.apk
- **AAB Release (untuk Play Console testing, ~9.7 MB):**
  https://github.com/naufalirfan/tikdown-nowatermark/releases/download/v1.0.0/TikDown-v1.0.0-release.aab

> AAB `v1.0.0` di-sign keystore lokal (bukan production). Sebelum rilis Play Store: generate keystore baru, simpan password di tempat aman, jangan commit `*.jks` / `keystore.properties` ke git.

## Fitur

- Paste link TikTok → auto-paste dari clipboard → **Proses Link** → preview (author, judul, thumbnail)
- Download **Video No WM (SD 576p gratis)**, **HD/4K (Premium atau token iklan)**, **MP3**
- Simpan ke `Movies/TikDown` (mp4) / `Music/TikDown` (mp3) via `DownloadService` (foreground + notifikasi progres)
- **Riwayat** unduhan (Room `tikdown.db`), banner tiap load, native tiap 4 item
- **Kuota gratis 3x/hari** (`QuotaManager`, reset harian via SharedPreferences)
- **Premium** via Play Billing: lifetime `tikdown_premium_lifetime` (Rp60.000) + langganan `tikdown_premium_monthly` (Rp5.000/bulan)
- Iklan AdMob: Banner Adaptive (Home & History), Interstitial (setelah Download, cap 3/jam), Native, App Open, Rewarded (1x HD gratis). Gagal load → download tetap jalan
- **House Ads built-in:** kalau AdMob no-fill, banner otomatis jadi promo Premium sendiri
- Consent UMP (GDPR) dipanggil dari `MainActivity` (Activity context, bukan Application)

## Cara pakai

1. Instal APK → buka app
2. Copy link TikTok (Share → Copy Link)
3. Balik ke app → link otomatis terisi → **Proses Link**
4. Pilih kualitas → file tersimpan di galeri (folder TikDown)

## Struktur proyek

```
app/src/main/java/com/mas/tikdown/
├── MainActivity.kt            # Compose single-activity, 3 tab + iklan
├── TikDownApp.kt              # Application (init MobileAds saja)
├── ui/MainViewModel.kt        # state fetch/download/kuota/premium
├── data/api/                  # Retrofit TikTokApiService
├── data/db/                   # Room (AppDatabase, HistoryDao, DownloadEntity)
├── data/repository/           # DownloadRepository (API + download + simpan)
├── ads/                       # AdsConfig (switch test/prod), AdIds, AdManager
├── billing/PremiumManager.kt  # Play Billing (lifetime + subs)
├── premium/QuotaManager.kt    # kuota 3/hari + token HD
├── service/DownloadService.kt # foreground download + progres
└── util/ClipboardHelper.kt    # auto-paste link TikTok
```

Backend: `backend/api/info.js` (Vercel, live di `https://tikdown-api-beta.vercel.app`). Fix scraper tanpa update APK — edit file itu lalu `vercel --prod`.

API yang diharapkan backend:

```
GET /api/info?url={tiktokUrl}
→ { code, author, title, thumbnail, videoUrl, musicUrl }
```

## Konfigurasi penting

| Yang diganti | File | Keterangan |
|---|---|---|
| Backend URL | `data/repository/DownloadRepository.kt` → `baseUrl` | Default live `https://tikdown-api-beta.vercel.app/` |
| Switch iklan test/prod | `ads/AdsConfig.kt` → `USE_TEST_ADS` | `true` = Google Test IDs (aman review/demo) |
| ID AdMob produksi | `ads/AdsConfig.kt` → `PROD_*` | Isi setelah akun AdMob aktif + app tayang |
| Product ID Premium | `billing/PremiumManager.kt` → `PremiumIds` | Harus sama dengan di Play Console |

## Build sendiri

**Syarat:** Android Studio Hedgehog+ dan JDK 17.

```bash
# Clone + buka folder ini di Android Studio → Sync Gradle → Run
# atau via CLI:
chmod +x gradlew
./gradlew assembleDebug        # → app/build/outputs/apk/debug/app-debug.apk
./gradlew bundleRelease        # → app/build/outputs/bundle/release/app-release.aab
```

**AAB signed (Play Store):**

```bash
# 1. Generate upload key SEKALI saja (jangan commit hasilnya):
keytool -genkeypair -v -keystore ../tikdown-upload.jks -storetype JKS \
  -keyalg RSA -keysize 2048 -validity 9125 -alias tikdown

# 2. Isi kredensial (jangan tulis password asli di chat/log):
cp keystore.properties.example keystore.properties
# edit keystore.properties: storeFile, storePassword=[REDACTED], keyAlias, keyPassword=[REDACTED]

# 3. Atau pakai env (untuk CI):
# TIKDOWN_STORE_FILE, TIKDOWN_STORE_PASSWORD, TIKDOWN_KEY_ALIAS, TIKDOWN_KEY_PASSWORD

./gradlew bundleRelease
```

Tanpa `keystore.properties` atau file keystore tidak ketemu, `bundleRelease` otomatis fallback ke debug-sign (bisa instal, tidak bisa naik Play Console production).

**GitHub Actions:** tiap push ke `main`/`master` otomatis build debug APK (artifact `TikDown-Debug-APK`, retensi 7 hari). Lihat tab Actions. Detail rilis production ada di `BUILD.md`.

## Sebelum naik Play Console

1. Play Console → Monetize → Products: buat `tikdown_premium_lifetime` (managed, Rp60.000) dan `tikdown_premium_monthly` (subscription Rp5.000/bulan) → Active
2. Hapus `fakeGrant*ForDebug()` di `billing/PremiumManager.kt` bila masih ada
3. AdMob butuh app published dulu: daftar AdMob → Add app → buat 5 unit → tempel ke `PROD_*` → `USE_TEST_ADS = false` → rebuild
4. Upload AAB → isi listing, content rating, URL privacy policy

## Kepatuhan

- Disclaimer non-afiliasi tampil di UI
- Tidak minta login TikTok
- Jarak tombol Download vs Banner ≥16dp (anti accidental click)
- Scraper jalan di backend cloud (bukan di app)

## Roadmap (Fase 2)

- Native Advanced loader real (`AdLoader`)
- Rewarded untuk 4K/Batch
- Background download WorkManager + binding progres ke `DownloadService`

## Troubleshoot

- `fetch gagal / cek BASE_URL` → backend mati atau URL salah — cek `baseUrl` dan endpoint `/api/info`
- `storeFile = file("")` saat build → isi `storeFile` di `keystore.properties` dengan path valid, atau hapus file-nya biar fallback debug-sign
- `kspReleaseKotlin` lama di emulator ARM (qemu) → wajar (KSP Room berat di emulasi); pakai GitHub Actions / mesin x86_64
- Iklan tidak muncul → masih `USE_TEST_ADS`/no-fill → House Ads yang tampil itu normal