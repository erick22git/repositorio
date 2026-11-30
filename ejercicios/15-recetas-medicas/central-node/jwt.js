const crypto = require('crypto');

const SECRETO = 'clave_secreta_recetas_2026';

function base64url(texto) {
  return Buffer.from(texto).toString('base64').replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
}

function firmar(datos) {
  return crypto.createHmac('sha256', SECRETO).update(datos).digest('base64')
    .replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
}

function crearToken(payload, segundos) {
  const h = base64url(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const ahora = Math.floor(Date.now() / 1000);
  const p = base64url(JSON.stringify({ ...payload, iat: ahora, exp: ahora + (segundos || 3600) }));
  return h + '.' + p + '.' + firmar(h + '.' + p);
}

function verificarToken(token) {
  const partes = String(token || '').split('.');
  if (partes.length !== 3) return null;
  if (firmar(partes[0] + '.' + partes[1]) !== partes[2]) return null;
  const payload = JSON.parse(Buffer.from(partes[1].replace(/-/g, '+').replace(/_/g, '/'), 'base64').toString());
  if (payload.exp < Math.floor(Date.now() / 1000)) return null;
  return payload;
}

function cifrar(password) {
  return crypto.createHash('sha256').update(password).digest('hex');
}

function soloMedicos(req, res, next) {
  const auth = req.headers.authorization || '';
  const payload = verificarToken(auth.replace('Bearer ', ''));
  if (!payload) return res.status(401).json({ mensaje: 'Token invalido o ausente' });
  req.medico = payload;
  next();
}

module.exports = { crearToken, verificarToken, cifrar, soloMedicos };
