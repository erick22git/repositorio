<?php

namespace Database\Seeders;

use App\Models\Libro;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::factory()->create(['name' => 'Administrador', 'email' => 'admin@usfx.bo', 'role' => 'admin']);
        User::factory()->create(['name' => 'Bibliotecario', 'email' => 'bibliotecario@usfx.bo', 'role' => 'bibliotecario']);

        Libro::create(['codigo' => 'L001', 'isbn' => '9786070000001', 'titulo' => 'Sistemas Distribuidos', 'autor' => 'Andrew Tanenbaum', 'editorial' => 'Pearson', 'anio' => 2008, 'ejemplares' => 2]);
        Libro::create(['codigo' => 'L002', 'isbn' => '9786070000002', 'titulo' => 'Redes de Computadoras', 'autor' => 'Andrew Tanenbaum', 'editorial' => 'Pearson', 'anio' => 2012, 'ejemplares' => 3]);
        Libro::create(['codigo' => 'L003', 'isbn' => '9786070000003', 'titulo' => 'Ingenieria de Software', 'autor' => 'Ian Sommerville', 'editorial' => 'Addison Wesley', 'anio' => 2011, 'ejemplares' => 1]);
    }
}
