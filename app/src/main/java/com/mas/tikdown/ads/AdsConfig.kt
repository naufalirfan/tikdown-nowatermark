package com.mas.tikdown.ads

// Satu tempat switch iklan: Test (dev) -> Production (setelah akun AdMob aktif & app tayang di Play Store)
// Flow AdMob: daftar AdMob (butuh app published di Play Store) -> buat unit iklan -> tempel ID di sini -> set false
object AdsConfig {
    // true = Google Test IDs (fill 100%, tidak bisa di-banned, aman untuk review & demo)
    // false = pakai ID produksi di bawah
    const val USE_TEST_ADS = false

    // ==== AdMob Production IDs ====
    const val PROD_BANNER       = "ca-app-pub-3711769019430264/6734494268"
    const val PROD_INTERSTITIAL = "ca-app-pub-3711769019430264/4108330929"
    const val PROD_NATIVE       = "ca-app-pub-XXXXXXXXXXXXXXXX/CCCCCCCCCC"
    const val PROD_APP_OPEN     = "ca-app-pub-XXXXXXXXXXXXXXXX/DDDDDDDDDD"
    const val PROD_REWARDED     = "ca-app-pub-3711769019430264/1270414591"

    // House ads: iklan sendiri, tampil saat AdMob no-fill / belum ada AdMob
    object House {
        const val TITLE = "★ TikDown Premium"
        const val BODY = "Unlimited + 4K tanpa iklan — Rp60.000 sekali bayar / Rp5.000 per bulan"
        const val CTA = "Lihat Paket"
    }
}
