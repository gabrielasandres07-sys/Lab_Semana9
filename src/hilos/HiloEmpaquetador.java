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
import modelo.PaqueteEnvio;

public class HiloEmpaquetador extends OperarioEstacion {

    public HiloEmpaquetador(int numeroEmpaquetador, MonitorLogistico monitor) {
        super("Empaquetador-" + numeroEmpaquetador, monitor);
    }

    @Override
    protected void hacerTurno() throws InterruptedException {
        PaqueteEnvio paquete = monitor.tomarParaEmpaquetar(this);
        monitor.ocuparTiempo(segundosSegunPeso(paquete.getPesoKg()) * 1000);
        monitor.terminarEmpaquetado(this, paquete);
    }

    public static int segundosSegunPeso(double pesoKg) {
        if (pesoKg <= 2) {
            return 1;
        } else if (pesoKg <= 5) {
            return 2;
        } else {
            return 3;
        }
    }
}