<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Pasajero extends Model
{
    protected $fillable = ['ci', 'nombre', 'vuelo', 'asientos', 'monto', 'estado', 'codigo_reserva', 'autorizacion'];

    protected function casts(): array
    {
        return ['asientos' => 'integer', 'monto' => 'float'];
    }
}
