/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

/**
 *
 * @author USER
 */


import hilos.HiloAlmacen;
import hilos.HiloClasificador;
import hilos.HiloEmpaquetador;
import hilos.HiloExpedicion;
import hilos.HiloRecepcion;
import hilos.HiloRepartidor;
import hilos.OperarioBase;

public class ControlSimulacion {

    public enum Momento {
        SIN_INICIAR, ACTIVA, PAUSADA, DETENIDA
    }

    private Momento momentoActual;
    private volatile FrecuenciaArribo frecuencia = FrecuenciaArribo.NORMAL;
    private MonitorLogistico monitor;
    private HiloClasificador[] clasificadores;
    private HiloEmpaquetador[] empaquetadores;
    private HiloRepartidor[] repartidores;
    private OperarioBase[] todosLosHilos;

    public ControlSimulacion() {
        armarTodo();
    }

    private void armarTodo() {
        monitor = new MonitorLogistico();

        clasificadores = new HiloClasificador[3];
        for (int i = 0; i < clasificadores.length; i++) {
            clasificadores[i] = new HiloClasificador(i + 1, monitor);
        }

        empaquetadores = new HiloEmpaquetador[2];
        for (int i = 0; i < empaquetadores.length; i++) {
            empaquetadores[i] = new HiloEmpaquetador(i + 1, monitor);
        }

        repartidores = new HiloRepartidor[]{
            new HiloRepartidor(1, "Emiliano", 5, 1, monitor),
            new HiloRepartidor(2, "Ariana", 4, 2, monitor),
            new HiloRepartidor(3, "Andrés", 6, 3, monitor),
            new HiloRepartidor(4, "Rubi", 5, 4, monitor)
        };

        todosLosHilos = new OperarioBase[]{
            new HiloRecepcion(monitor, this),
            new HiloAlmacen(monitor),
            clasificadores[0], clasificadores[1], clasificadores[2],
            empaquetadores[0], empaquetadores[1],
            new HiloExpedicion(monitor),
            repartidores[0], repartidores[1], repartidores[2], repartidores[3]
        };
        momentoActual = Momento.SIN_INICIAR;
    }

    public void iniciar() {
        if (momentoActual == Momento.SIN_INICIAR) {
            monitor.getBitacora().anotar("Simulación iniciada");
            monitor.ponerEnMarcha();
            for (OperarioBase hilo : todosLosHilos) {
                hilo.start();
            }
            momentoActual = Momento.ACTIVA;
        }
    }

    public void pausar() {
        if (momentoActual == Momento.ACTIVA) {
            monitor.congelar();
            monitor.getBitacora().anotar("Simulación en pausa");
            momentoActual = Momento.PAUSADA;
        }
    }

    public void reanudar() {
        if (momentoActual == Momento.PAUSADA) {
            monitor.getBitacora().anotar("Simulación reanudada");
            monitor.ponerEnMarcha();
            momentoActual = Momento.ACTIVA;
        }
    }

    public void detener() {
        if (momentoActual != Momento.ACTIVA && momentoActual != Momento.PAUSADA) {
            return;
        }
        monitor.congelar();
        for (OperarioBase hilo : todosLosHilos) {
            hilo.interrupt();
        }
        try {
            for (OperarioBase hilo : todosLosHilos) {
                hilo.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        monitor.getBitacora().anotar("Simulación detenida");
        momentoActual = Momento.DETENIDA;
    }

    public void reiniciar() {
        detener();
        armarTodo();
        iniciar();
    }

    public Momento getMomentoActual() {
        return momentoActual;
    }

    public FrecuenciaArribo getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(FrecuenciaArribo frecuencia) {
        this.frecuencia = frecuencia;
    }

    public MonitorLogistico getMonitor() {
        return monitor;
    }

    public HiloClasificador[] getClasificadores() {
        return clasificadores;
    }

    public HiloEmpaquetador[] getEmpaquetadores() {
        return empaquetadores;
    }

    public HiloRepartidor[] getRepartidores() {
        return repartidores;
    }
}