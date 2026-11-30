<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('recetas', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 20)->unique();
            $table->string('ci_paciente', 15);
            $table->string('nombre_paciente', 120);
            $table->string('matricula_medico', 20);
            $table->string('diagnostico');
            $table->text('medicamentos');
            $table->date('fecha_emision');
            $table->date('fecha_vencimiento');
            $table->string('estado', 15)->default('emitida');
            $table->string('farmacia', 80)->nullable();
            $table->dateTime('fecha_venta')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('recetas');
    }
};
