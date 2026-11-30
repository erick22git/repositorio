<?php

namespace Database\Seeders;

use App\Models\Receta;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Dra. Carla Paredes', 'email' => 'cparedes@salud.bo', 'matricula' => 'MED-100', 'password' => '123456']);
        User::factory()->create(['name' => 'Dr. Raul Mendez', 'email' => 'rmendez@salud.bo', 'matricula' => 'MED-200', 'password' => '123456']);

        Receta::create([
            'codigo' => 'REC-0001', 'ci_paciente' => '1001', 'nombre_paciente' => 'ANA FLORES', 'matricula_medico' => 'MED-100',
            'diagnostico' => 'Faringitis', 'medicamentos' => [['nombre' => 'Amoxicilina 500 mg', 'cantidad' => 21]],
            'fecha_emision' => '2026-01-05', 'fecha_vencimiento' => '2026-02-04',
        ]);
    }
}
