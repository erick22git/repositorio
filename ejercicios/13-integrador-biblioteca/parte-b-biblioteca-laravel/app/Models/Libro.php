<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Libro extends Model
{
    protected $fillable = ['codigo', 'isbn', 'titulo', 'autor', 'editorial', 'anio', 'ejemplares'];

    protected function casts(): array
    {
        return ['ejemplares' => 'integer', 'anio' => 'integer'];
    }

    public function prestamos()
    {
        return $this->hasMany(Prestamo::class);
    }

    public function prestados()
    {
        return $this->prestamos()->whereNull('fecha_devolucion')->count();
    }
}
