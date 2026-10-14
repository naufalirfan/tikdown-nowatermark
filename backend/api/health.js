export default function handler(req,res){
  res.setHeader('Access-Control-Allow-Origin','*');
  res.json({ ok: true, service: 'tikdown-api', time: new Date().toISOString() });
}
