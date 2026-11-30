<?php

namespace App\Http\Middleware;

use Closure;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;
use Illuminate\Http\Request;

class JwtMiddleware
{
    public function handle(Request $request, Closure $next)
    {
        try {
            $datos = JWT::decode((string) $request->bearerToken(), new Key(env('JWT_SECRET'), env('JWT_ALGORITHM', 'HS256')));
        } catch (\Exception $e) {
            return response()->json(['mensaje' => 'Token invalido o ausente'], 401);
        }
        if ($datos->data->role !== 'medico') {
            return response()->json(['mensaje' => 'Solo medicos autorizados'], 403);
        }
        $request->attributes->add(['medico' => $datos->data]);
        return $next($request);
    }
}
