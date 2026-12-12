/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import logica.ControlSimulacion;
import logica.FrecuenciaArribo;
import logica.MonitorLogistico;
import modelo.FabricaEnvios;

public class HiloRecepcion extends OperarioBase {

    private final ControlSimulacion control;
    private final FabricaEnvios fabrica = new FabricaEnvios();

    public HiloRecepcion(MonitorLogistico monitor, ControlSimulacion control) {
        super("Recepcionista", monitor);
        this.control = control;
    }

    @Override
    protected void hacerTurno() throws InterruptedException {
        monitor.recibirPaquete(fabrica.armarEnvio());
        FrecuenciaArribo frecuencia = control.getFrecuencia();
        monitor.ocuparTiempo(numeroEntre(frecuencia.getEsperaMinima(), frecuencia.getEsperaMaxima()));
    }
}
