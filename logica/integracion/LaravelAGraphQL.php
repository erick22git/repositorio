<?php

use Illuminate\Support\Facades\Http;

function graphql($query, $variables = [])
{
    try {
        $r = Http::timeout(5)->post('http://127.0.0.1:4000/graphql', [
            'query' => $query,
            'variables' => (object) $variables,
        ]);
    } catch (\Exception $e) {
        return ['error' => 'El servicio GraphQL no responde', 'codigo' => 503];
    }
    $json = $r->json();
    if (isset($json['errors'])) {
        return ['error' => $json['errors'][0]['message'], 'codigo' => 422];
    }
    return ['data' => $json['data']];
}

$r = graphql('query($c:String!){ vuelo(codigo:$c){ precio disponibles estado } }', ['c' => 'OB-101']);
if (isset($r['error'])) {
    return response()->json(['message' => $r['error']], $r['codigo']);
}
$vuelo = $r['data']['vuelo'];
