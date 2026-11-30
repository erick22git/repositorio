<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (Schema::hasTable('vuelos')) {
            return;
        }
        Schema::create('vuelos', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 10)->unique();
            $table->string('origen');
            $table->string('destino');
            $table->date('fecha');
            $table->string('hora', 5);
            $table->string('estado')->default('programado');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('vuelos');
    }
};
