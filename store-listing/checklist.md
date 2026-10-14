# Checklist tayang Play Store
1. keystore.properties isi (BUILD.md langkah 2) — JANGAN commit/upload jks ke publik
2. Play Console > Monetize > Products: tikdown_premium_lifetime (Rp60.000) + tikdown_premium_monthly base plan (Rp5.000/bln) — Active
3. Hapus fakeGrant*ForDebug() di billing/PremiumManager.kt sebelum bundleRelease
4. ads/AdsConfig.kt: tempel PROD_* setelah AdMob aktif, USE_TEST_ADS=false (AdMob butuh app published dulu — rilis pertama tetap Test ID + House Ads, legal)
5. Upload app-release.aab ke Production/Internal testing
6. Isi: store listing (file txt di folder ini), graphics (icon 512 + feature 1024x500), content rating, data safety, privacy policy URL, app category Tools, contact email
7. Privacy policy URL: https://tikdown-api-beta.vercel.app/privacy.html (live setelah deploy backend)
8. Screenshot: 2-8 buah 1080x1920 (Beranda, hasil proses, Premium, Riwayat) — ambil dari emulator Run
