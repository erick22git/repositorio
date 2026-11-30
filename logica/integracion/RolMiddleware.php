<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;

class RolMiddleware
{
    public function handle(Request $request, Closure $next, ...$roles)
    {
        $usuario = $request->attributes->get('user');
        if (!$usuario || !in_array($usuario->role, $roles)) {
            return response()->json(['message' => 'Acceso denegado para el rol ' . ($usuario->role ?? 'desconocido')], 403);
        }
        return $next($request);
    }
}
