<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Vuelo;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => fake()->name(), 'email' => 'admin@aeropuerto.bo', 'role' => 'admin']);
        User::factory()->create(['name' => fake()->name(), 'email' => 'operador@aeropuerto.bo', 'role' => 'operador']);

        if (Vuelo::count() > 0) {
            return;
        }
        $ciudades = ['Sucre', 'La Paz', 'Santa Cruz', 'Cochabamba', 'Tarija', 'Cobija', 'Trinidad', 'Potosi'];
        $codigos = ['OB-101', 'OB-202', 'OB-303', 'OB-404', 'OB-505'];
        foreach ($codigos as $i => $codigo) {
            $origen = fake()->randomElement($ciudades);
            Vuelo::create([
                'codigo' => $codigo,
                'origen' => $origen,
                'destino' => fake()->randomElement(array_values(array_diff($ciudades, [$origen]))),
                'fecha' => now()->toDateString(),
                'hora' => sprintf('%02d:%02d', 7 + $i * 3, fake()->randomElement([0, 15, 30, 45])),
                'estado' => $codigo == 'OB-404' ? 'cancelado' : 'programado',
            ]);
        }
    }
}
