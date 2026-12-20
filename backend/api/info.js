// Vercel Serverless â GET /api/info?url={tiktokUrl}
// Proxy ke tikwm.com (public) + fallback. CORS enabled.
// Deploy: vercel --prod (dari folder backend/)
export default async function handler(req, res) {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET,OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') return res.status(204).end();

  const tiktokUrl = (req.query.url || '').toString().trim();
  if (!tiktokUrl) return res.status(400).json({ code: 400, msg: 'query ?url= required' });
  if (!/tiktok\.com|vt\.tiktok|vm\.tiktok/i.test(tiktokUrl)) {
    return res.status(400).json({ code: 400, msg: 'bukan link TikTok' });
  }

  const abs = u => !u ? null : (u.startsWith("/") ? "https://www.tikwm.com"+u : u);
  // 1) coba tikwm.com â paling stabil untuk no-watermark HD
  try {
    const body = new URLSearchParams({ url: tiktokUrl, count: '12', cursor: '0', web: '1', hd: '1' });
    const r = await fetch('https://www.tikwm.com/api/', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'User-Agent': 'TikDown/1.0',
        'Referer': 'https://www.tikwm.com/'
      },
      body,
      signal: AbortSignal.timeout(10000)
    });
    const j = await r.json();
    if (j && j.code === 0 && j.data) {
      const d = j.data;
      return res.json({
        code: 0,
        author: d.author?.nickname || d.author?.unique_id || null,
        title: d.title || d.desc || null,
        thumbnail: d.cover || d.origin_cover || d.ai_dynamic_cover || null,
        play: abs(d.play || d.wmplay || null),
        hdplay: abs(d.hdplay || d.play || null),
        wmplay: d.wmplay || null,
        videoUrl: abs(d.hdplay || d.play || null), // compat
        musicUrl: abs(d.music || d.music_info?.play || null),
        music: abs(d.music || d.music_info?.play || null),
        duration: d.duration || null,
        _source: 'tikwm'
      });
    }
    // jika tikwm gagal, lanjut fallback ke provider kedua di bawah
    console.warn('tikwm fail, try provider2', JSON.stringify(j).slice(0,500));
  } catch (e) {
    console.warn('tikwm error', e.message);
  }

  // 2) fallback: ambil dari provider alternatif (bisa ditambah nanti)
  // ponytail: provider kedua akan diimplementasikan jika tikwm rate-limit
  return res.status(502).json({ code: 502, msg: 'gagal fetch TikTok (coba lagi / ganti provider)', tiktokUrl });
}
