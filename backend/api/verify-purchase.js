// Vercel Serverless — POST /api/verify-purchase (zero-dep, pakai fetch + JWT RS256 stdlib)
// Body: { purchaseToken, productId, isSubscription }
// Vercel env: GOOGLE_SERVICE_ACCOUNT_JSON = base64 dari file service account JSON
//   base64 -w0 service-account.json  (service account butuh role "Service Account User" / access ke Play API,
//   aktifkan Google Play Android Developer API di Cloud Console)
import crypto from 'node:crypto';

const PACKAGE_NAME = 'com.mas.tikdown';
const LIFETIME_PRODUCT_ID = 'tikdown_premium_lifetime';
const SCOPES = 'https://www.googleapis.com/auth/androidpublisher';

const b64url = (buf) => Buffer.from(buf).toString('base64url');

let cachedToken = null, cachedExp = 0;

async function getAccessToken() {
  if (cachedToken && Date.now() < cachedExp - 60_000) return cachedToken;
  const saB64 = process.env.GOOGLE_SERVICE_ACCOUNT_JSON;
  if (!saB64) throw new Error('GOOGLE_SERVICE_ACCOUNT_JSON not set');
  const sa = JSON.parse(Buffer.from(saB64, 'base64').toString('utf8'));

  const header = b64url(JSON.stringify({ alg: 'RS256', typ: 'JWT' }));
  const now = Math.floor(Date.now() / 1000);
  const claims = b64url(JSON.stringify({
    iss: sa.client_email, scope: SCOPES,
    aud: 'https://oauth2.googleapis.com/token', iat: now, exp: now + 3600,
  }));
  const sig = crypto.createSign('RSA-SHA256').update(`${header}.${claims}`).sign(sa.private_key);
  const jwt = `${header}.${claims}.${b64url(sig)}`;

  const r = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({ grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer', assertion: jwt }),
  });
  const j = await r.json();
  if (!j.access_token) throw new Error('oauth token error: ' + JSON.stringify(j).slice(0, 300));
  cachedToken = j.access_token;
  cachedExp = Date.now() + (j.expires_in || 3600) * 1000;
  return cachedToken;
}

async function playGet(path) {
  const token = await getAccessToken();
  const url = `https://androidpublisher.googleapis.com/androidpublisher/v3/applications/${encodeURIComponent(PACKAGE_NAME)}/${path}`;
  const r = await fetch(url, { headers: { Authorization: `Bearer ${token}` } });
  if (!r.ok) throw new Error(`Play API ${r.status}: ${(await r.text()).slice(0, 300)}`);
  return r.json();
}

export default async function handler(req, res) {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'POST,OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') return res.status(204).end();
  if (req.method !== 'POST') return res.status(405).json({ code: 405, msg: 'POST only' });

  const { purchaseToken, productId, isSubscription } = req.body ?? {};
  if (!purchaseToken || !productId) {
    return res.status(400).json({ code: 400, msg: 'purchaseToken & productId required' });
  }

  try {
    if (isSubscription === true) {
      const sub = await playGet(`purchases/subscriptionsv2/tokens/${encodeURIComponent(purchaseToken)}`);
      const active = sub?.subscriptionState === 'ACTIVE' || sub?.subscriptionState === 'IN_GRACE_PERIOD';
      if (!active) return res.status(403).json({ code: 403, verified: false, msg: `subscription ${sub?.subscriptionState || 'unknown'}` });
      const expiryMs = sub?.lineItems?.[0]?.expiryTime ? Date.parse(sub.lineItems[0].expiryTime) : Date.now() + 30 * 24 * 3600 * 1000;
      return res.json({ code: 0, verified: true, isPremium: true, isLifetime: false, expiryMs, subState: sub.subscriptionState });
    }

    const prod = await playGet(`purchases/products/${encodeURIComponent(productId)}/tokens/${encodeURIComponent(purchaseToken)}`);
    if (prod?.purchaseState !== 0) return res.status(403).json({ code: 403, verified: false, msg: `purchaseState=${prod?.purchaseState}` });
    return res.json({ code: 0, verified: true, isPremium: true, isLifetime: productId === LIFETIME_PRODUCT_ID, expiryMs: 0, acknowledged: prod?.acknowledged === true });
  } catch (e) {
    console.error('verify-purchase error', e?.message || e);
    return res.status(502).json({ code: 502, verified: false, msg: 'verify failed', detail: String(e?.message || e).slice(0, 300) });
  }
}
