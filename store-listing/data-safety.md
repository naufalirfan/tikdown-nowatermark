# Data Safety (isi di Play Console > Policy > Data safety)

## Data yang dikumpulkan (via SDK, bukan server kami)
- Advertising ID / Device ID — oleh Google AdMob (iklan) — tujuan: Advertising, Analytics. Dibagikan ke pengiklan. Wajib.
- Purchase history — oleh Google Play Billing (verifikasi Premium). Tidak dibagikan.
- Tidak ada: nama, email, lokasi presisi, kontak, foto di luar file yang diunduh user sendiri.

## Izin (permissions) yang dideklarasikan
- INTERNET: ambil info video via backend tikdown-api-beta.vercel.app
- POST_NOTIFICATIONS: notifikasi progres unduhan
- FOREGROUND_SERVICE + FOREGROUND_SERVICE_DATA_SYNC: unduhan background
- com.android.vending.BILLING: pembelian Premium
- Media (foto/video/audio, API 33+): simpan hasil ke Movies/TikDown & Music/TikDown; file hanya ditulis, tidak dibaca/diunggah.
- Tidak ada READ_CONTACTS / LOCATION / RECORD_AUDIO / CAMERA.

## Jawaban Data Safety
- Apakah app mengumpulkan/membagikan data? YA (Advertising ID via AdMob; purchase via Play Billing).
- Data dienkripsi saat transit? YA (HTTPS).
- User bisa minta hapus data? YA — hapus via hapus data aplikasi / email [ISI EMAIL].
- Ditujukan untuk anak? TIDAK (target 13+, konten user-generated TikTok).
