<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class BibliotecaNacional
{
    public static function consultar($isbn)
    {
        $url = env('SOAP_BIBLIOTECA', 'http://localhost:51305/BibliotecaNacional.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<ConsultarIsbn xmlns="http://tempuri.org/"><isbn>' . htmlspecialchars($isbn) . '</isbn></ConsultarIsbn>'
            . '</soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/ConsultarIsbn"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido', 'mensaje' => 'El servicio SOAP de la Biblioteca Nacional no responde'];
        }

        $xml = simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido', 'mensaje' => 'Respuesta SOAP invalida'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'error', 'mensaje' => (string) $fault->children()->faultstring];
        }
        $f = $body->children('http://tempuri.org/')->ConsultarIsbnResponse->ConsultarIsbnResult;
        if ((string) $f->Existe !== 'true') {
            return ['estado' => 'no_existe', 'mensaje' => 'El ISBN ' . $isbn . ' no existe en la Biblioteca Nacional'];
        }
        return [
            'estado' => 'ok',
            'titulo' => (string) $f->Titulo,
            'autor' => (string) $f->Autor,
            'editorial' => (string) $f->Editorial,
            'anio' => (int) $f->Anio,
        ];
    }
}
