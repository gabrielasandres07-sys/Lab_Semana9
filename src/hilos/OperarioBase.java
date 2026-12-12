/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import java.util.concurrent.ThreadLocalRandom;
import logica.MonitorLogistico;

public abstract class OperarioBase extends Thread {

    protected final MonitorLogistico monitor;

    public OperarioBase(String nombreHilo, MonitorLogistico monitor) {
        super(nombreHilo);
        this.monitor = monitor;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                hacerTurno();
            }
        } catch (InterruptedException e) {
        }
        alCerrar();
    }

    protected abstract void hacerTurno() throws InterruptedException;

    protected void alCerrar() {
    }

    protected int numeroEntre(int menor, int mayor) {
        return ThreadLocalRandom.current().nextInt(menor, mayor + 1);
    }
}