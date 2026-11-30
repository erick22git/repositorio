<?php

use App\Http\Controllers\EquipajeController;
use App\Http\Controllers\LoginController;
use App\Http\Middleware\JwtMiddleware;
use App\Http\Middleware\RolMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);
Route::get('/equipajes/{codigo}/rastreo', [EquipajeController::class, 'rastreo']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::get('/equipajes', [EquipajeController::class, 'index']);
    Route::get('/equipajes/{codigo}', [EquipajeController::class, 'show']);

    Route::middleware(RolMiddleware::class . ':operador,admin')->group(function () {
        Route::post('/equipajes', [EquipajeController::class, 'store']);
        Route::put('/equipajes/{codigo}/estado', [EquipajeController::class, 'cambiarEstado']);
    });

    Route::delete('/equipajes/{codigo}', [EquipajeController::class, 'destroy'])
        ->middleware(RolMiddleware::class . ':admin');
});
