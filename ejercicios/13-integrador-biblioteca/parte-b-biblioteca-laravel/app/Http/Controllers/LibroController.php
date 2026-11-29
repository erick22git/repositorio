<?php

namespace App\Http\Controllers;

use App\Models\Libro;
use App\Services\BibliotecaNacional;
use Illuminate\Http\Request;

class LibroController extends Controller
{
    public function index()
    {
        $libros = Libro::orderBy('titulo')->get()->map(function ($l) {
            $l->disponibles = $l->ejemplares - $l->prestados();
            return $l;
        });
        return response()->json($libros, 200);
    }

    public function store(Request $request)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $datos = $request->validate([
            'codigo' => 'required|string|max:20|unique:libros,codigo',
            'isbn' => 'required|string|unique:libros,isbn',
            'ejemplares' => 'required|integer|min:1',
        ]);

        $ficha = BibliotecaNacional::consultar($datos['isbn']);
        if ($ficha['estado'] == 'caido') {
            return response()->json(['message' => $ficha['mensaje']], 503);
        }
        if ($ficha['estado'] != 'ok') {
            return response()->json(['message' => $ficha['mensaje']], 422);
        }

        $libro = Libro::create([
            'codigo' => $datos['codigo'],
            'isbn' => $datos['isbn'],
            'ejemplares' => $datos['ejemplares'],
            'titulo' => $ficha['titulo'],
            'autor' => $ficha['autor'],
            'editorial' => $ficha['editorial'],
            'anio' => $ficha['anio'],
        ]);
        return response()->json($libro, 201);
    }

    public function show($codigo)
    {
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        $libro->disponibles = $libro->ejemplares - $libro->prestados();
        return response()->json($libro, 200);
    }

    public function update(Request $request, $codigo)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        $datos = $request->validate(['ejemplares' => 'required|integer|min:1']);
        if ($datos['ejemplares'] < $libro->prestados()) {
            return response()->json(['message' => 'Hay ' . $libro->prestados() . ' ejemplares prestados'], 422);
        }
        $libro->update($datos);
        return response()->json($libro, 200);
    }

    public function destroy(Request $request, $codigo)
    {
        if ($request->attributes->get('user')->role !== 'admin') {
            return response()->json(['message' => 'Acceso denegado'], 403);
        }
        $libro = Libro::where('codigo', $codigo)->first();
        if (!$libro) {
            return response()->json(['message' => 'No existe el libro ' . $codigo], 404);
        }
        if ($libro->prestamos()->exists()) {
            return response()->json(['message' => 'El libro tiene prestamos registrados'], 409);
        }
        $libro->delete();
        return response()->json(['message' => 'Libro eliminado'], 200);
    }
}
