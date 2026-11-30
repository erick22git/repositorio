const API = 'http://127.0.0.1:8000/api';
const USUARIO = { email: 'sistema@aeropuerto.bo', password: 'password' };

let token = '';

async function login() {
  const r = await fetch(API + '/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(USUARIO)
  });
  if (!r.ok) throw new Error('No pude iniciar sesion en la API');
  token = (await r.json()).token;
}

async function pedir(metodo, ruta, cuerpo) {
  const opciones = () => ({
    method: metodo,
    headers: { 'Content-Type': 'application/json', Accept: 'application/json', Authorization: 'Bearer ' + token },
    body: cuerpo ? JSON.stringify(cuerpo) : undefined
  });
  let r;
  try {
    if (!token) await login();
    r = await fetch(API + ruta, opciones());
    if (r.status === 401) {
      await login();
      r = await fetch(API + ruta, opciones());
    }
  } catch (e) {
    throw new Error('La API REST no responde');
  }
  const datos = await r.json().catch(() => ({}));
  if (!r.ok) throw new Error(datos.message || datos.mensaje || ('Error ' + r.status));
  return datos;
}

module.exports = { pedir };
