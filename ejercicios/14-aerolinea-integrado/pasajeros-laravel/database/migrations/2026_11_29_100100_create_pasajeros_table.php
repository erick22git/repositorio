<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pasajeros', function (Blueprint $table) {
            $table->id();
            $table->string('ci', 15);
            $table->string('nombre');
            $table->string('vuelo', 10);
            $table->unsignedInteger('asientos');
            $table->decimal('monto', 10, 2);
            $table->string('estado')->default('pendiente');
            $table->string('codigo_reserva')->nullable();
            $table->string('autorizacion')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pasajeros');
    }
};
