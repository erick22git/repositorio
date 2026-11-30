<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Receta extends Model
{
    protected $fillable = ['codigo', 'ci_paciente', 'nombre_paciente', 'matricula_medico', 'diagnostico',
                           'medicamentos', 'fecha_emision', 'fecha_vencimiento', 'estado', 'farmacia', 'fecha_venta'];

    protected function casts(): array
    {
        return ['medicamentos' => 'array', 'fecha_emision' => 'date:Y-m-d', 'fecha_vencimiento' => 'date:Y-m-d'];
    }
}
