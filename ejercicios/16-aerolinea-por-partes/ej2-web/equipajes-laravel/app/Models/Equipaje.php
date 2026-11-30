<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Equipaje extends Model
{
    protected $fillable = ['codigo_etiqueta', 'ci', 'vuelo', 'peso_kg', 'contenido', 'impuesto', 'excedente', 'estado'];

    protected function casts(): array
    {
        return ['peso_kg' => 'float', 'impuesto' => 'float', 'excedente' => 'float'];
    }
}
