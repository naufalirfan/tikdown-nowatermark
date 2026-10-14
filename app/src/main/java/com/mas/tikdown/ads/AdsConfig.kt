package com.mas.tikdown.ads

// Satu tempat switch iklan: Test (dev) -> Production (setelah akun AdMob aktif & app tayang di Play Store)
// Flow AdMob: daftar AdMob (butuh app published di Play Store) -> buat unit iklan -> tempel ID di sini -> set false
object AdsConfig {
    // true = Google Test IDs (fill 100%, tidak bisa di-banned, aman untuk review & demo)
    // false = pakai ID produksi di bawah
    const val USE_TEST_ADS = true

    // ==== isi setelah akun AdMob aktif ====
    const val PROD_BANNER       = "ca-app-pub-XXXXXXXXXXXXXXXX/AAAAAAAAAA"
    const val PROD_INTERSTITIAL = "ca-app-pub-XXXXXXXXXXXXXXXX/BBBBBBBBBB"
    const val PROD_NATIVE       = "ca-app-pub-XXXXXXXXXXXXXXXX/CCCCCCCCCC"
    const val PROD_APP_OPEN     = "ca-app-pub-XXXXXXXXXXXXXXXX/DDDDDDDDDD"
    const val PROD_REWARDED     = "ca-app-pub-XXXXXXXXXXXXXXXX/EEEEEEEEEE"

    // House ads: iklan sendiri, tampil saat AdMob no-fill / belum ada AdMob
    object House {
        const val TITLE = "★ TikDown Premium"
        const val BODY = "Unlimited + 4K tanpa iklan — Rp60.000 sekali bayar / Rp5.000 per bulan"
        const val CTA = "Lihat Paket"
    }
}
