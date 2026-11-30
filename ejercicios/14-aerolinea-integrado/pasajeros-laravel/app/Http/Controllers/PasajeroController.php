<?php

namespace App\Http\Controllers;

use App\Models\Pasajero;
use App\Services\Migracion;
use Illuminate\Http\Request;

class PasajeroController extends Controller
{
    public function index(Request $request)
    {
        $consulta = Pasajero::orderBy('id');
        if ($request->filled('vuelo')) {
            $consulta->where('vuelo', $request->vuelo);
        }
        if ($request->filled('estado')) {
            $consulta->whereIn('estado', explode(',', $request->estado));
        }
        return response()->json($consulta->get(), 200);
    }

    public function show($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        return response()->json($pasajero, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'nombre' => 'required|string',
            'vuelo' => 'required|string|max:10',
            'asientos' => 'required|integer|min:1',
            'monto' => 'required|numeric|min:0',
        ]);

        $repetido = Pasajero::where('ci', $datos['ci'])->where('vuelo', $datos['vuelo'])
            ->whereIn('estado', ['pendiente', 'confirmado', 'abordado'])->exists();
        if ($repetido) {
            return response()->json(['message' => 'El pasajero ya esta registrado en el vuelo ' . $datos['vuelo']], 409);
        }

        $migracion = Migracion::verificar($datos['ci']);
        if ($migracion['estado'] == 'caido') {
            return response()->json(['message' => 'El servicio de MIGRACION no responde'], 503);
        }
        if ($migracion['estado'] == 'error') {
            return response()->json(['message' => $migracion['mensaje']], 422);
        }
        if ($migracion['estado'] == 'arraigo') {
            return response()->json(['message' => 'Pasajero con arraigo: ' . $migracion['mensaje']], 422);
        }

        $pasajero = Pasajero::create($datos + ['estado' => 'pendiente']);
        return response()->json($pasajero, 201);
    }

    public function confirmar(Request $request, $id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'pendiente') {
            return response()->json(['message' => 'Solo se confirma un pasajero pendiente (esta ' . $pasajero->estado . ')'], 409);
        }
        $datos = $request->validate(['codigo_reserva' => 'required|string', 'autorizacion' => 'nullable|string']);
        $pasajero->update($datos + ['estado' => 'confirmado']);
        return response()->json($pasajero, 200);
    }

    public function destroy($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'pendiente') {
            return response()->json(['message' => 'Solo se anula un pasajero pendiente (esta ' . $pasajero->estado . ')'], 409);
        }
        $pasajero->update(['estado' => 'anulado']);
        return response()->json(['message' => 'Pasajero anulado'], 200);
    }

    public function abordar($id)
    {
        $pasajero = Pasajero::find($id);
        if (!$pasajero) {
            return response()->json(['message' => 'No existe el pasajero ' . $id], 404);
        }
        if ($pasajero->estado !== 'confirmado') {
            return response()->json(['message' => 'Solo aborda un pasajero confirmado (esta ' . $pasajero->estado . ')'], 422);
        }
        $pasajero->update(['estado' => 'abordado']);
        return response()->json($pasajero, 200);
    }
}
