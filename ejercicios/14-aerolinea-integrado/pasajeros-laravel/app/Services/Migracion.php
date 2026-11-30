<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class Migracion
{
    public static function verificar($ci)
    {
        $url = env('SOAP_MIGRACION', 'http://localhost:51305/Migracion.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<VerificarArraigo xmlns="http://tempuri.org/"><ci>' . htmlspecialchars($ci) . '</ci></VerificarArraigo>'
            . '</soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/VerificarArraigo"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido'];
        }

        $xml = simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'error', 'mensaje' => (string) $fault->children()->faultstring];
        }
        $res = $body->children('http://tempuri.org/')->VerificarArraigoResponse->VerificarArraigoResult;
        if ((string) $res->Arraigo === 'true') {
            return ['estado' => 'arraigo', 'mensaje' => (string) $res->Motivo];
        }
        return ['estado' => 'libre'];
    }
}
