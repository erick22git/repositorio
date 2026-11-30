<?php

namespace App\Http\Controllers;

use App\Models\User;
use Firebase\JWT\JWT;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;

class LoginController extends Controller
{
    public function login(Request $request)
    {
        $request->validate(['matricula' => 'required', 'password' => 'required']);
        $medico = User::where('matricula', $request->matricula)->first();
        if (!$medico || !Hash::check($request->password, $medico->password)) {
            return response()->json(['mensaje' => 'Matricula o password incorrectos'], 401);
        }
        $time = time();
        $payload = [
            'iat' => $time,
            'exp' => $time + 3600,
            'data' => ['matricula' => $medico->matricula, 'nombre' => $medico->name, 'role' => $medico->role],
        ];
        return response()->json([
            'token' => JWT::encode($payload, env('JWT_SECRET'), env('JWT_ALGORITHM', 'HS256')),
            'type' => 'bearer',
            'medico' => ['matricula' => $medico->matricula, 'nombre' => $medico->name],
        ], 200);
    }
}
