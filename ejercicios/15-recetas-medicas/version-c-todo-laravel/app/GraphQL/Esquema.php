<?php

namespace App\GraphQL;

use App\Models\Receta;
use GraphQL\Error\UserError;
use GraphQL\Type\Definition\ObjectType;
use GraphQL\Type\Definition\Type;
use GraphQL\Type\Schema;

class Esquema
{
    public static function validar($codigo, $ci)
    {
        $r = Receta::where('codigo', $codigo)->first();
        if (!$r) return ['habilitada' => false, 'motivo' => "La receta $codigo no existe", 'receta' => null];
        if ($r->ci_paciente !== $ci) return ['habilitada' => false, 'motivo' => "La receta no fue emitida para el CI $ci", 'receta' => null];
        if ($r->estado === 'vendida') return ['habilitada' => false, 'motivo' => 'La receta ya fue utilizada en ' . $r->farmacia, 'receta' => $r];
        if ($r->estado === 'anulada') return ['habilitada' => false, 'motivo' => 'La receta fue anulada por el medico', 'receta' => $r];
        if ($r->fecha_vencimiento->lt(now()->startOfDay())) {
            return ['habilitada' => false, 'motivo' => 'La receta vencio el ' . $r->fecha_vencimiento->toDateString(), 'receta' => $r];
        }
        return ['habilitada' => true, 'motivo' => 'Receta habilitada para la venta', 'receta' => $r];
    }

    public static function crear(): Schema
    {
        $medicamento = new ObjectType([
            'name' => 'Medicamento',
            'fields' => [
                'nombre' => Type::string(),
                'cantidad' => Type::int(),
                'indicaciones' => Type::string(),
            ],
        ]);

        $receta = new ObjectType([
            'name' => 'Receta',
            'fields' => [
                'codigo' => Type::string(),
                'ci_paciente' => Type::string(),
                'nombre_paciente' => Type::string(),
                'matricula_medico' => Type::string(),
                'diagnostico' => Type::string(),
                'estado' => Type::string(),
                'farmacia' => Type::string(),
                'fecha_emision' => ['type' => Type::string(), 'resolve' => fn ($r) => $r->fecha_emision->toDateString()],
                'fecha_vencimiento' => ['type' => Type::string(), 'resolve' => fn ($r) => $r->fecha_vencimiento->toDateString()],
                'medicamentos' => ['type' => Type::listOf($medicamento), 'resolve' => fn ($r) => $r->medicamentos],
            ],
        ]);

        $validacion = new ObjectType([
            'name' => 'Validacion',
            'fields' => [
                'habilitada' => Type::boolean(),
                'motivo' => Type::string(),
                'receta' => $receta,
            ],
        ]);

        $query = new ObjectType([
            'name' => 'RootQueryType',
            'fields' => [
                'validarReceta' => [
                    'type' => $validacion,
                    'args' => ['codigo' => Type::nonNull(Type::string()), 'ci' => Type::nonNull(Type::string())],
                    'resolve' => fn ($root, $args) => self::validar($args['codigo'], $args['ci']),
                ],
                'receta' => [
                    'type' => $receta,
                    'args' => ['codigo' => Type::nonNull(Type::string()), 'ci' => Type::nonNull(Type::string())],
                    'resolve' => function ($root, $args) {
                        $r = Receta::where('codigo', $args['codigo'])->first();
                        if (!$r) throw new UserError('La receta ' . $args['codigo'] . ' no existe');
                        if ($r->ci_paciente !== $args['ci']) throw new UserError('La receta no fue emitida para el CI ' . $args['ci']);
                        return $r;
                    },
                ],
                'recetasDe' => [
                    'type' => Type::listOf($receta),
                    'args' => ['ci' => Type::nonNull(Type::string()), 'estado' => Type::string()],
                    'resolve' => function ($root, $args) {
                        $q = Receta::where('ci_paciente', $args['ci'])->orderByDesc('id');
                        if (!empty($args['estado'])) $q->where('estado', $args['estado']);
                        return $q->get();
                    },
                ],
            ],
        ]);

        return new Schema(['query' => $query]);
    }
}
