<?php

namespace App\Services;

class Carnet
{
    public static function validar($ru)
    {
        $socket = @fsockopen('127.0.0.1', 5002, $errno, $errstr, 3);
        if (!$socket) {
            return ['estado' => 'caido', 'mensaje' => 'El servidor de carnets (TCP) no responde'];
        }
        fwrite($socket, "validar:" . $ru . "\n");
        $respuesta = trim(fgets($socket));
        fclose($socket);

        $partes = explode(':', $respuesta);
        if ($partes[0] == 'valido') {
            return ['estado' => 'valido', 'nombre' => $partes[1], 'carrera' => $partes[2]];
        }
        if ($partes[0] == 'bloqueado') {
            return ['estado' => 'bloqueado', 'mensaje' => 'El estudiante esta ' . $partes[1]];
        }
        return ['estado' => 'invalido', 'mensaje' => 'El RU ' . $ru . ' no esta registrado'];
    }
}
