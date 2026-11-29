<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Prestamo extends Model
{
    protected $fillable = ['libro_id', 'ru', 'estudiante', 'fecha_prestamo', 'fecha_limite',
                           'fecha_devolucion', 'dias_retraso', 'multa', 'registrado_por'];

    protected function casts(): array
    {
        return [
            'fecha_prestamo' => 'date:Y-m-d',
            'fecha_limite' => 'date:Y-m-d',
            'fecha_devolucion' => 'date:Y-m-d',
            'dias_retraso' => 'integer',
            'multa' => 'float',
        ];
    }

    public function libro()
    {
        return $this->belongsTo(Libro::class);
    }
}
