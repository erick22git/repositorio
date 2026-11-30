<?php

use App\Http\Controllers\LoginController;
use App\Http\Controllers\PasajeroController;
use App\Http\Middleware\JwtMiddleware;
use App\Http\Middleware\RolMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::get('/pasajeros', [PasajeroController::class, 'index']);
    Route::get('/pasajeros/{id}', [PasajeroController::class, 'show']);

    Route::middleware(RolMiddleware::class . ':sistema,admin')->group(function () {
        Route::post('/pasajeros', [PasajeroController::class, 'store']);
        Route::put('/pasajeros/{id}/confirmar', [PasajeroController::class, 'confirmar']);
        Route::delete('/pasajeros/{id}', [PasajeroController::class, 'destroy']);
    });

    Route::put('/pasajeros/{id}/abordar', [PasajeroController::class, 'abordar'])
        ->middleware(RolMiddleware::class . ':operador,admin');
});
