<?php

namespace App\Http\Controllers;

use App\Models\Libro;
use App\Models\Prestamo;
use App\Services\Carnet;
use Carbon\Carbon;
use Illuminate\Http\Request;

class PrestamoController extends Controller
{
    const DIAS_PRESTAMO = 7;
    const MAXIMO_LIBROS = 3;
    const MULTA_POR_DIA = 2;

    public function index(Request $request)
    {
        $consulta = Prestamo::with('libro')->orderBy('id');
        if ($request->filled('ru')) {
            $consulta->where('ru', $request->ru);
        }
        if ($request->query('activos') == '1') {
            $consulta->whereNull('fecha_devolucion');
        }
        return response()->json($consulta->get(), 200);
    }

    public function store(Request $request)
    {
        $datos = $request->validate([
            'ru' => 'required|string|max:10',
            'codigo' => 'required|string',
            'fecha' => 'nullable|date',
        ]);

        $libro = Libro::where('codigo', $datos['codigo'])->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $datos['codigo']], 404);
        }

        $carnet = Carnet::validar($datos['ru']);
        if ($carnet['estado'] == 'caido') {
            return response()->json(['message' => $carnet['mensaje']], 503);
        }
        if ($carnet['estado'] != 'valido') {
            return response()->json(['message' => $carnet['mensaje']], 422);
        }

        $activos = Prestamo::where('ru', $datos['ru'])->whereNull('fecha_devolucion');
        if ((clone $activos)->where('libro_id', $libro->id)->exists()) {
            return response()->json(['message' => 'El estudiante ya tiene prestado ' . $libro->titulo], 409);
        }
        if ($activos->count() >= self::MAXIMO_LIBROS) {
            return response()->json(['message' => 'No puede tener mas de ' . self::MAXIMO_LIBROS . ' libros prestados'], 422);
        }
        if ($libro->prestados() >= $libro->ejemplares) {
            return response()->json(['message' => 'No hay ejemplares disponibles de ' . $libro->titulo], 409);
        }

        $hoy = isset($datos['fecha']) ? Carbon::parse($datos['fecha']) : Carbon::today();
        $prestamo = Prestamo::create([
            'libro_id' => $libro->id,
            'ru' => $datos['ru'],
            'estudiante' => $carnet['nombre'],
            'fecha_prestamo' => $hoy->toDateString(),
            'fecha_limite' => $hoy->copy()->addDays(self::DIAS_PRESTAMO)->toDateString(),
            'registrado_por' => $request->attributes->get('user')->email,
        ]);
        return response()->json($prestamo->load('libro'), 201);
    }

    public function show($id)
    {
        $prestamo = Prestamo::with('libro')->find($id);
        if (!$prestamo) {
            return response()->json(['message' => 'No existe el prestamo ' . $id], 404);
        }
        return response()->json($prestamo, 200);
    }

    public function devolver(Request $request, $id)
    {
        $prestamo = Prestamo::find($id);
        if (!$prestamo) {
            return response()->json(['message' => 'No existe el prestamo ' . $id], 404);
        }
        if ($prestamo->fecha_devolucion) {
            return response()->json(['message' => 'El prestamo ya fue devuelto'], 409);
        }
        $request->validate(['fecha' => 'nullable|date']);

        $devolucion = $request->filled('fecha') ? Carbon::parse($request->fecha) : Carbon::today();
        if ($devolucion->lt($prestamo->fecha_prestamo)) {
            return response()->json(['message' => 'La fecha de devolucion es anterior al prestamo'], 422);
        }
        $dias = $devolucion->gt($prestamo->fecha_limite) ? (int) $prestamo->fecha_limite->diffInDays($devolucion) : 0;

        $prestamo->update([
            'fecha_devolucion' => $devolucion->toDateString(),
            'dias_retraso' => $dias,
            'multa' => $dias * self::MULTA_POR_DIA,
        ]);
        return response()->json($prestamo->fresh(), 200);
    }
}
