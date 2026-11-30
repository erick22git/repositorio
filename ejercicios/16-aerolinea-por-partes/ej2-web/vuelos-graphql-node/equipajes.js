const API = 'http://127.0.0.1:8000/api';
const USUARIO = { email: 'operador@aeropuerto.bo', password: 'password' };

let token = '';

async function login() {
  const r = await fetch(API + '/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(USUARIO)
  });
  if (!r.ok) throw new Error('No pude iniciar sesion en la API de equipajes');
  token = (await r.json()).token;
}

async function pedir(ruta) {
  try {
    if (!token) await login();
    let r = await fetch(API + ruta, { headers: { Accept: 'application/json', Authorization: 'Bearer ' + token } });
    if (r.status === 401) {
      await login();
      r = await fetch(API + ruta, { headers: { Accept: 'application/json', Authorization: 'Bearer ' + token } });
    }
    if (!r.ok) throw new Error('Error ' + r.status + ' en la API de equipajes');
    return r.json();
  } catch (e) {
    if (e.message.startsWith('Error ') || e.message.startsWith('No pude')) throw e;
    throw new Error('La API de equipajes (Laravel) no responde');
  }
}

async function equipajesDe(vuelo, estado) {
  let ruta = '/equipajes?vuelo=' + encodeURIComponent(vuelo);
  if (estado) ruta += '&estado=' + estado;
  return pedir(ruta);
}

module.exports = { equipajesDe };
