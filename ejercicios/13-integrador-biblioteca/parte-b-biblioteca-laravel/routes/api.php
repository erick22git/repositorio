<?php

use App\Http\Controllers\LibroController;
use App\Http\Controllers\LoginController;
use App\Http\Controllers\PrestamoController;
use App\Http\Middleware\JwtMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::apiResource('libros', LibroController::class)->parameters(['libros' => 'codigo']);
    Route::apiResource('prestamos', PrestamoController::class)->only(['index', 'store', 'show']);
    Route::put('/prestamos/{id}/devolver', [PrestamoController::class, 'devolver']);
});
