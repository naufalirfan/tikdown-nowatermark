package com.mas.tikdown.ads

// Satu tempat konfigurasi iklan: Test (dev) -> Production (setelah akun AdMob aktif & app tayang di Play Store)
object AdsConfig {
    // true = Paksa gunakan Google Test IDs (fill 100%, aman untuk review & demo)
    // false = Gunakan ID produksi AdMob di bawah
    const val USE_TEST_ADS = false

    // Jika ID produksi No-Fill (akun baru/app review/limit AdMob/perangkat belum terdaftar sebagai test device),
    // otomatis beralih sementara ke Google Test Ad agar banner dan video rewarded tetap muncul 100%.
    const val FALLBACK_TO_TEST_ADS_ON_NO_FILL = true

    // ==== AdMob Production IDs (Publisher ca-app-pub-3711769019430264) ====
    const val PROD_BANNER       = "ca-app-pub-3711769019430264/6734494268"
    const val PROD_INTERSTITIAL = "ca-app-pub-3711769019430264/4108330929"
    const val PROD_NATIVE       = "ca-app-pub-XXXXXXXXXXXXXXXX/CCCCCCCCCC"
    const val PROD_APP_OPEN     = "ca-app-pub-XXXXXXXXXXXXXXXX/DDDDDDDDDD"
    const val PROD_REWARDED     = "ca-app-pub-3711769019430264/1270414591"

    // House ads: iklan sendiri, tampil saat AdMob offline / gagal total
    object House {
        const val TITLE = "★ TikDown Premium"
        const val BODY = "Unlimited + 4K tanpa iklan — Rp60.000 sekali bayar / Rp5.000 per bulan"
        const val CTA = "Lihat Paket"
    }
}
