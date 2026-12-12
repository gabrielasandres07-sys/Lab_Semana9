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

public class HiloAlmacen extends OperarioBase {

    private static final int TIEMPO_TRASLADO = 600;

    public HiloAlmacen(MonitorLogistico monitor) {
        super("Almacenista", monitor);
    }

    @Override
    protected void hacerTurno() throws InterruptedException {
        monitor.ocuparTiempo(TIEMPO_TRASLADO);
        monitor.pasarAlAlmacen();
    }
}