<?php

namespace App\Console\Commands;

use App\Models\Receta;
use Illuminate\Console\Command;

class ServidorTcp extends Command
{
    protected $signature = 'tcp:recetas {--puerto=5005}';
    protected $description = 'Servidor socket TCP para vender recetas (cambia el estado a vendida)';

    private function procesar($linea)
    {
        $p = explode(':', trim($linea));
        if ($p[0] === 'estado' && count($p) === 2) {
            $r = Receta::where('codigo', $p[1])->first();
            return $r ? "estado:{$r->codigo}:{$r->estado}" : "error:no existe la receta {$p[1]}";
        }
        if ($p[0] === 'vender' && count($p) === 4) {
            [, $codigo, $ci, $farmacia] = $p;
            $r = Receta::where('codigo', $codigo)->first();
            if (!$r) return "error:La receta $codigo no existe";
            if ($r->ci_paciente !== $ci) return "error:La receta no fue emitida para el CI $ci";
            if ($r->estado === 'vendida') return "error:La receta ya fue utilizada en {$r->farmacia}";
            if ($r->estado === 'anulada') return 'error:La receta fue anulada por el medico';
            if ($r->fecha_vencimiento->lt(now()->startOfDay())) {
                return 'error:La receta vencio el ' . $r->fecha_vencimiento->toDateString();
            }
            $r->update(['estado' => 'vendida', 'farmacia' => $farmacia, 'fecha_venta' => now()]);
            return "ok:$codigo:vendida";
        }
        return 'error:comando desconocido. Use vender:CODIGO:CI:FARMACIA o estado:CODIGO';
    }

    public function handle()
    {
        $puerto = $this->option('puerto');
        $servidor = stream_socket_server("tcp://0.0.0.0:$puerto", $errno, $errstr);
        if (!$servidor) {
            $this->error("No se pudo abrir el puerto $puerto: $errstr");
            return 1;
        }
        $this->info("Socket TCP de recetas (PHP) en el puerto $puerto");
        while (true) {
            $cliente = @stream_socket_accept($servidor, -1);
            if (!$cliente) continue;
            $linea = fgets($cliente);
            if ($linea !== false && trim($linea) !== '') {
                $respuesta = $this->procesar($linea);
                $this->line(trim($linea) . '  ->  ' . $respuesta);
                fwrite($cliente, $respuesta . "\n");
            }
            fclose($cliente);
        }
    }
}
