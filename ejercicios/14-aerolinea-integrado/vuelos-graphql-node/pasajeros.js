const API = 'http://127.0.0.1:8000/api';
const USUARIO = { email: 'sistema@aeropuerto.bo', password: 'password' };

let token = '';

async function login() {
  const r = await fetch(API + '/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(USUARIO)
  });
  if (!r.ok) throw new Error('No pude iniciar sesion en la API de pasajeros');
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
    if (!r.ok) throw new Error('Error ' + r.status + ' en la API de pasajeros');
    return r.json();
  } catch (e) {
    if (e.message.startsWith('Error ')) throw e;
    throw new Error('La API de pasajeros (Laravel) no responde');
  }
}

async function pasajerosDe(vuelo, estados) {
  return pedir('/pasajeros?vuelo=' + encodeURIComponent(vuelo) + '&estado=' + estados);
}

async function ocupados(vuelo) {
  const lista = await pasajerosDe(vuelo, 'pendiente,confirmado,abordado');
  return lista.reduce((suma, p) => suma + p.asientos, 0);
}

module.exports = { pasajerosDe, ocupados };
