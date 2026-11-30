# Aportes de compañeros (aparte)

[← Índice](../README.md)

Aquí van archivos que **pasaron compañeros** (por ejemplo un `.zip` con un ejercicio ya resuelto). Están **aparte a propósito**: no forman parte de la guía, **no fueron revisados ni probados** y la guía no depende de ellos. Si algo de aquí contradice a la guía, manda la guía.

## Cómo agregar un aporte

1. Copia el archivo **tal cual, comprimido** (`.zip`) dentro de esta carpeta `zz-aportes`. **No lo descomprimas aquí**: un proyecto descomprimido trae miles de archivos (`vendor`, `node_modules`) y el `git add` y el `push` tardan muchísimo.
2. Revisa el tamaño (en la terminal, dentro del repo):
   ```bat
   dir zz-aportes
   ```
   | Tamaño | Qué pasa |
   |---|---|
   | menos de 50 MB | Sube normal |
   | entre 50 y 100 MB | Sube, pero GitHub muestra un aviso (*warning*). No pasa nada |
   | **más de 100 MB** | **GitHub lo rechaza** y el `push` falla. No lo subas: compártelo por Drive o pide una versión sin `vendor` ni `node_modules` |
3. Súbelo como siempre:
   ```bat
   git add zz-aportes
   git commit -m "Aporte: ejercicio resuelto de <nombre del compañero>"
   git push
   ```
4. Agrega una fila a la tabla de abajo.

## ¿Y el `.gitignore`?

Un `.gitignore` **no hace más rápido** subir un archivo: lo que hace es que Git **ignore** (no suba) lo que coincide con sus reglas. Si pusieras el `.zip` en el `.gitignore`, **no se subiría nunca**.

Por eso esta carpeta trae su propio [`.gitignore`](.gitignore) que solo ignora lo pesado que se regenera solo (`node_modules`, `vendor`, `.env`, `out`, `build`). Así, si alguien descomprime un aporte aquí por error, Git no intenta subir esos miles de archivos. El `.zip` sí se sube.

Además, el [`.gitattributes`](../.gitattributes) de la raíz ya marca los `.zip` como binarios, así Git no los "convierte" (los dañaría) en Windows.

## Aportes

| Archivo | Qué es (según quien lo pasó) | De quién |
|---|---|---|
| `PRACTICA EXAMEN.zip` (80 MB) | Ejercicio de práctica ya resuelto (no revisado) | *(completar el nombre)* |
