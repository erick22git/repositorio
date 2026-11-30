<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class Aduana
{
    public static function verificar($ci, $pesoKg, $contenido)
    {
        $url = env('SOAP_ADUANA', 'http://localhost:51305/Aduana.asmx');
        $sobre = '<?xml version="1.0" encoding="utf-8"?>'
            . '<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>'
            . '<VerificarEquipaje xmlns="http://tempuri.org/">'
            . '<ci>' . htmlspecialchars($ci) . '</ci>'
            . '<pesoKg>' . $pesoKg . '</pesoKg>'
            . '<contenido>' . htmlspecialchars($contenido) . '</contenido>'
            . '</VerificarEquipaje></soap:Body></soap:Envelope>';

        try {
            $r = Http::timeout(5)
                ->withHeaders(['SOAPAction' => '"http://tempuri.org/VerificarEquipaje"'])
                ->withBody($sobre, 'text/xml; charset=utf-8')
                ->post($url);
        } catch (\Exception $e) {
            return ['estado' => 'caido'];
        }

        $xml = @simplexml_load_string($r->body());
        if ($xml === false) {
            return ['estado' => 'caido'];
        }
        $body = $xml->children('http://schemas.xmlsoap.org/soap/envelope/')->Body;
        $fault = $body->children('http://schemas.xmlsoap.org/soap/envelope/')->Fault;
        if ($fault->count() > 0) {
            return ['estado' => 'rechazado', 'observacion' => (string) $fault->children()->faultstring];
        }
        $res = $body->children('http://tempuri.org/')->VerificarEquipajeResponse->VerificarEquipajeResult;
        if ((string) $res->Permitido !== 'true') {
            return ['estado' => 'rechazado', 'observacion' => (string) $res->Observacion];
        }
        return ['estado' => 'permitido', 'impuesto' => (float) $res->Impuesto, 'observacion' => (string) $res->Observacion];
    }
}
