<?php

namespace App\Http\Controllers;

use App\Models\Equipaje;
use App\Models\Vuelo;
use App\Services\Aduana;
use Illuminate\Http\Request;

class EquipajeController extends Controller
{
    const MAX_PIEZAS = 2;
    const PESO_LIBRE = 46;
    const BS_POR_KG = 20;
    const SIGUIENTE = ['registrado' => 'embarcado', 'embarcado' => 'entregado'];

    public function index(Request $request)
    {
        $consulta = Equipaje::orderBy('id');
        if ($request->filled('vuelo')) {
            $consulta->where('vuelo', $request->vuelo);
        }
        if ($request->filled('estado')) {
            $consulta->where('estado', $request->estado);
        }
        return response()->json($consulta->get(), 200);
    }

    public function show($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        return response()->json($equipaje, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'vuelo' => 'required|string|max:10',
            'peso_kg' => 'required|numeric',
            'contenido' => 'nullable|string',
        ]);
        $contenido = trim($datos['contenido'] ?? '');

        if (!Vuelo::where('codigo', $datos['vuelo'])->exists()) {
            return response()->json(['message' => 'No existe el vuelo ' . $datos['vuelo']], 404);
        }

        $piezas = Equipaje::where('ci', $datos['ci'])->where('vuelo', $datos['vuelo'])->get();
        if ($piezas->count() >= self::MAX_PIEZAS) {
            return response()->json(['message' => 'El pasajero ya registro ' . self::MAX_PIEZAS . ' piezas en el vuelo ' . $datos['vuelo']], 409);
        }

        $aduana = Aduana::verificar($datos['ci'], $datos['peso_kg'], $contenido);
        if ($aduana['estado'] == 'caido') {
            return response()->json(['message' => 'El servicio de la ADUANA no responde'], 503);
        }
        if ($aduana['estado'] == 'rechazado') {
            return response()->json(['message' => $aduana['observacion']], 422);
        }

        $pesoAnterior = $piezas->sum('peso_kg');
        $pesoTotal = $pesoAnterior + $datos['peso_kg'];
        $kgDeMas = max(0, $pesoTotal - self::PESO_LIBRE) - max(0, $pesoAnterior - self::PESO_LIBRE);

        $equipaje = Equipaje::create([
            'codigo_etiqueta' => 'TEMP-' . uniqid(),
            'ci' => $datos['ci'],
            'vuelo' => $datos['vuelo'],
            'peso_kg' => $datos['peso_kg'],
            'contenido' => $contenido,
            'impuesto' => $aduana['impuesto'],
            'excedente' => $kgDeMas * self::BS_POR_KG,
            'estado' => 'registrado',
        ]);
        $equipaje->update(['codigo_etiqueta' => sprintf('EQ-%04d', $equipaje->id)]);

        return response()->json(array_merge($equipaje->toArray(), ['observacion_aduana' => $aduana['observacion']]), 201);
    }

    public function cambiarEstado(Request $request, $codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        $nuevo = $request->input('estado');
        if (!isset(self::SIGUIENTE[$equipaje->estado]) || self::SIGUIENTE[$equipaje->estado] !== $nuevo) {
            return response()->json(['message' => 'No se puede pasar de ' . $equipaje->estado . ' a ' . ($nuevo ?? '(vacio)')], 422);
        }
        $equipaje->update(['estado' => $nuevo]);
        return response()->json($equipaje, 200);
    }

    public function destroy($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        if ($equipaje->estado !== 'registrado') {
            return response()->json(['message' => 'Solo se elimina un equipaje registrado (esta ' . $equipaje->estado . ')'], 409);
        }
        $equipaje->delete();
        return response()->json(['message' => 'Equipaje ' . $codigo . ' eliminado'], 200);
    }

    public function rastreo($codigo)
    {
        $equipaje = Equipaje::where('codigo_etiqueta', $codigo)->first();
        if (!$equipaje) {
            return response()->json(['message' => 'No existe el equipaje ' . $codigo], 404);
        }
        return response()->json(['vuelo' => $equipaje->vuelo, 'estado' => $equipaje->estado], 200);
    }
}
