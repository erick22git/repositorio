<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Administrador', 'email' => 'admin@aeropuerto.bo', 'role' => 'admin']);
        User::factory()->create(['name' => 'Servidor Aerolinea', 'email' => 'sistema@aeropuerto.bo', 'role' => 'sistema']);
        User::factory()->create(['name' => fake()->name(), 'email' => 'operador@aeropuerto.bo', 'role' => 'operador']);
    }
}
