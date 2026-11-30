<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('equipajes', function (Blueprint $table) {
            $table->id();
            $table->string('codigo_etiqueta', 10)->unique();
            $table->string('ci', 15);
            $table->string('vuelo', 10);
            $table->decimal('peso_kg', 6, 2);
            $table->string('contenido');
            $table->decimal('impuesto', 8, 2)->default(0);
            $table->decimal('excedente', 8, 2)->default(0);
            $table->string('estado')->default('registrado');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('equipajes');
    }
};
