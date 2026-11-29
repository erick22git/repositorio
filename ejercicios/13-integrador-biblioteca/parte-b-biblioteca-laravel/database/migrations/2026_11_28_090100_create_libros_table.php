<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('libros', function (Blueprint $table) {
            $table->id();
            $table->string('codigo', 20)->unique();
            $table->string('isbn', 13)->unique();
            $table->string('titulo');
            $table->string('autor');
            $table->string('editorial')->nullable();
            $table->unsignedInteger('anio')->nullable();
            $table->unsignedInteger('ejemplares');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('libros');
    }
};
