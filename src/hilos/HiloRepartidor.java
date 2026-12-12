/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import estructuras.ListaEnlazada;
import logica.MonitorLogistico;
import modelo.PaqueteEnvio;
import modelo.SituacionRepartidor;

public class HiloRepartidor extends OperarioBase {

    private static final int ESPERA_CARGA = 5000;
    private static final int PROBABILIDAD_AUSENTE = 45;
    private static final int PROBABILIDAD_AVERIA = 8;

    private final int numeroRepartidor;
    private final String nombreRepartidor;
    private final int cupoVehiculo;
    private final int rutaFija;
    private final ListaEnlazada<PaqueteEnvio> cargaVehiculo = new ListaEnlazada<>();
    private SituacionRepartidor situacion = SituacionRepartidor.DISPONIBLE;
    private int entregasLogradas = 0;

    public HiloRepartidor(int numeroRepartidor, String nombreRepartidor, int cupoVehiculo,
            int rutaFija, MonitorLogistico monitor) {
        super("Repartidor-" + numeroRepartidor, monitor);
        this.numeroRepartidor = numeroRepartidor;
        this.nombreRepartidor = nombreRepartidor;
        this.cupoVehiculo = cupoVehiculo;
        this.rutaFija = rutaFija;
    }

    @Override
    protected void hacerTurno() throws InterruptedException {
        monitor.cambiarSituacion(this, SituacionRepartidor.DISPONIBLE);
        monitor.esperarCargaDeRuta(this);
        cargarVehiculo();

        monitor.cambiarSituacion(this, SituacionRepartidor.EN_RUTA);
        monitor.ocuparTiempo(2000);
        repartirCarga();

        monitor.cambiarSituacion(this, SituacionRepartidor.REGRESANDO);
        monitor.ocuparTiempo(2000);

        if (numeroEntre(1, 100) <= PROBABILIDAD_AVERIA) {
            monitor.cambiarSituacion(this, SituacionRepartidor.FUERA_DE_SERVICIO);
            monitor.ocuparTiempo(5000);
        }
    }

    private void cargarVehiculo() throws InterruptedException {
        monitor.cambiarSituacion(this, SituacionRepartidor.CARGANDO);
        while (!vehiculoLleno() && monitor.subirPaquete(this, ESPERA_CARGA)) {
            monitor.ocuparTiempo(400);
        }
    }

    private void repartirCarga() throws InterruptedException {
        monitor.cambiarSituacion(this, SituacionRepartidor.ENTREGANDO);
        PaqueteEnvio paquete = monitor.proximaEntrega(this);
        while (paquete != null) {
            monitor.ocuparTiempo(numeroEntre(700, 1300));
            if (numeroEntre(1, 100) <= PROBABILIDAD_AUSENTE) {
                monitor.anotarAusencia(this, paquete);
            } else {
                monitor.confirmarEntrega(this, paquete);
            }
            paquete = monitor.proximaEntrega(this);
        }
    }

    @Override
    protected void alCerrar() {
        monitor.cambiarSituacion(this, SituacionRepartidor.FUERA_DE_SERVICIO);
    }

    public void subirAlVehiculo(PaqueteEnvio paquete) {
        if (vehiculoLleno()) {
            throw new IllegalStateException("El vehículo de " + nombreRepartidor + " ya está lleno");
        }
        cargaVehiculo.agregar(paquete);
    }

    public void bajarDelVehiculo(PaqueteEnvio paquete) {
        cargaVehiculo.eliminar(paquete);
    }

    public void sumarEntrega() {
        entregasLogradas++;
    }

    public boolean vehiculoLleno() {
        return cargaVehiculo.tamanio() >= cupoVehiculo;
    }

    public int getNumeroRepartidor() {
        return numeroRepartidor;
    }

    public String getNombreRepartidor() {
        return nombreRepartidor;
    }

    public int getCupoVehiculo() {
        return cupoVehiculo;
    }

    public int getRutaFija() {
        return rutaFija;
    }

    public ListaEnlazada<PaqueteEnvio> getCargaVehiculo() {
        return cargaVehiculo;
    }

    public SituacionRepartidor getSituacion() {
        return situacion;
    }

    public void setSituacion(SituacionRepartidor situacion) {
        this.situacion = situacion;
    }

    public int getEntregasLogradas() {
        return entregasLogradas;
    }
}