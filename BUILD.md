# TikDown — Build AAB untuk Play Store

## 1) Buka di Android Studio
Open folder `tikdown-nowatermark/` → Sync Gradle (Hedgehog+).

## 2) Generate upload key (sekali saja)
```bash
keytool -genkeypair -v -keystore ../tikdown-upload.jks -storetype JKS \
  -keyalg RSA -keysize 2048 -validity 9125 -alias tikdown \
  -dname "CN=TikDown, OU=MAS, O=MAS, L=ID, S=ID, C=ID"
# masukkan password 2x (storePassword & keyPassword), isi keystore.properties
cp keystore.properties.example keystore.properties
# edit keystore.properties isi password & path
```

Atau di Android Studio: Build > Generate Signed Bundle/APK > Android App Bundle > Create new keystore.

## 3) Produk Premium (sebelum release)
Play Console > Monetize > Products:
- In-app product `tikdown_premium_lifetime` — Managed product — Rp60.000 — Active
- Subscription `tikdown_premium_monthly` — Base plan monthly Rp5.000 — Active
Hapus `fakeGrant*ForDebug()` di `billing/PremiumManager.kt` sebelum upload.

## 4) AdMob (setelah app published)
Daftar AdMob (butuh APK di Play Store) > Apps > Add app > buat 5 units >
tempel ke `ads/AdsConfig.kt` > `USE_TEST_ADS = false` > rebuild.

## 5) Build AAB
```bash
./gradlew bundleRelease          # hasil: app/build/outputs/bundle/release/app-release.aab
# atau Android Studio: Build > Generate Signed Bundle > release
```
Untuk test cepat tanpa sign: `Build > Build APK` menghasilkan debug APK.

## 6) Upload ke Play Console
Play Console > Your app > Production > Create new release > upload `app-release.aab` > isi listing (ikon sudah adaptive), content rating, privacy policy URL.

## 7) Backend (sudah live)
https://tikdown-api-beta.vercel.app — tidak perlu apa-apa. Fix scraper edit `backend/api/info.js` lalu `vercel --prod`.
