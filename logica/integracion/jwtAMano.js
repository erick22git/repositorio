const crypto = require('crypto');

const SECRETO = 'clave_secreta_del_examen';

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

function conToken(rolesPermitidos) {
  return (req, res, next) => {
    const payload = verificarToken((req.headers.authorization || '').replace('Bearer ', ''));
    if (!payload) return res.status(401).json({ mensaje: 'Token invalido o ausente' });
    if (rolesPermitidos && !rolesPermitidos.includes(payload.rol)) {
      return res.status(403).json({ mensaje: 'Acceso denegado para el rol ' + payload.rol });
    }
    req.usuario = payload;
    next();
  };
}

module.exports = { crearToken, verificarToken, conToken };
