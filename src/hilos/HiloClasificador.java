/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import logica.MonitorLogistico;
import modelo.MapaRutas;
import modelo.PaqueteEnvio;

public class HiloClasificador extends OperarioEstacion {

    public HiloClasificador(int numeroClasificador, MonitorLogistico monitor) {
        super("Clasificador-" + numeroClasificador, monitor);
    }

    @Override
    protected void hacerTurno() throws InterruptedException {
        PaqueteEnvio paquete = monitor.tomarParaClasificar(this);
        monitor.ocuparTiempo(numeroEntre(1000, 2000));
        int ruta = MapaRutas.rutaDelSector(paquete.getCiudadDestino());
        monitor.terminarClasificacion(this, paquete, ruta);
    }
}