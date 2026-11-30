<?php

namespace App\Http\Controllers;

use App\Models\Receta;
use Illuminate\Http\Request;

class RecetaController extends Controller
{
    private function avisar($texto)
    {
        $socket = @fsockopen('127.0.0.1', 5005, $errno, $errstr, 2);
        if ($socket) {
            fwrite($socket, 'avisar:' . $texto . "\n");
            fgets($socket);
            fclose($socket);
        }
    }

    public function index(Request $request)
    {
        if (!$request->filled('ci')) {
            return response()->json(['mensaje' => 'Indique el CI: /api/recetas?ci=1001'], 400);
        }
        return response()->json(Receta::where('ci_paciente', $request->ci)->orderByDesc('id')->get(), 200);
    }

    public function show($codigo)
    {
        $receta = Receta::where('codigo', $codigo)->first();
        if (!$receta) {
            return response()->json(['mensaje' => 'No existe la receta ' . $codigo], 404);
        }
        return response()->json($receta, 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ci' => 'required|string|max:15',
            'nombre' => 'required|string|max:120',
            'diagnostico' => 'required|string|max:255',
            'medicamentos' => 'required|array|min:1',
            'medicamentos.*.nombre' => 'required|string',
            'medicamentos.*.cantidad' => 'required|integer|min:1',
            'dias' => 'nullable|integer|min:1',
        ]);

        $codigo = 'REC-' . str_pad(Receta::count() + 1, 4, '0', STR_PAD_LEFT);
        $receta = Receta::create([
            'codigo' => $codigo,
            'ci_paciente' => $datos['ci'],
            'nombre_paciente' => $datos['nombre'],
            'matricula_medico' => $request->attributes->get('medico')->matricula,
            'diagnostico' => $datos['diagnostico'],
            'medicamentos' => $datos['medicamentos'],
            'fecha_emision' => now()->toDateString(),
            'fecha_vencimiento' => now()->addDays($datos['dias'] ?? 30)->toDateString(),
        ]);
        $this->avisar('emitida:' . $codigo . ':' . $datos['ci']);
        return response()->json($receta, 201);
    }

    public function anular(Request $request, $codigo)
    {
        $receta = Receta::where('codigo', $codigo)->first();
        if (!$receta) {
            return response()->json(['mensaje' => 'No existe la receta ' . $codigo], 404);
        }
        if ($receta->matricula_medico !== $request->attributes->get('medico')->matricula) {
            return response()->json(['mensaje' => 'Solo el medico que la emitio puede anularla'], 403);
        }
        if ($receta->estado !== 'emitida') {
            return response()->json(['mensaje' => 'La receta ya esta ' . $receta->estado], 409);
        }
        $receta->update(['estado' => 'anulada']);
        $this->avisar('anulada:' . $codigo);
        return response()->json($receta, 200);
    }
}
