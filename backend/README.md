# TikDown API — Vercel

Endpoint: `GET /api/info?url={tiktokUrl}` → `{code, author, title, thumbnail, videoUrl, musicUrl}`

## Deploy 30 detik
```bash
cd backend
npx vercel --prod
# set domain, copy URL e.g. https://tikdown-api.vercel.app
```

Isi URL itu ke Android:
`app/src/main/java/com/mas/tikdown/data/repository/DownloadRepository.kt` → `baseUrl = "https://YOUR_VERCEL_URL/"`

Test:
```
curl "https://YOUR_VERCEL_URL/api/info?url=https://www.tiktok.com/@.../video/..."
curl "https://YOUR_VERCEL_URL/api/health"
```

Tanpa deploy, app tetap jalan — hanya pesan "Backend belum diset".
