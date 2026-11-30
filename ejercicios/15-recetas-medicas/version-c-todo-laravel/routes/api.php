<?php

use App\Http\Controllers\GraphQLController;
use App\Http\Controllers\LoginController;
use App\Http\Controllers\RecetaController;
use App\Http\Middleware\JwtMiddleware;
use Illuminate\Support\Facades\Route;

Route::post('/login', [LoginController::class, 'login']);
Route::post('/graphql', GraphQLController::class);

Route::get('/recetas', [RecetaController::class, 'index']);
Route::get('/recetas/{codigo}', [RecetaController::class, 'show']);

Route::middleware(JwtMiddleware::class)->group(function () {
    Route::post('/recetas', [RecetaController::class, 'store']);
    Route::put('/recetas/{codigo}/anular', [RecetaController::class, 'anular']);
});
