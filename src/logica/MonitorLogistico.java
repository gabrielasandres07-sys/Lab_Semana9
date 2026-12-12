/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

/**
 *
 * @author USER
 */

import hilos.HiloRepartidor;
import hilos.OperarioEstacion;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import modelo.FaseEnvio;
import modelo.PaqueteEnvio;
import modelo.SituacionRepartidor;


public class MonitorLogistico {

    private final ZonaLogistica zonaRecepcion = new ZonaLogistica("Recepción", 10);
    private final ZonaLogistica zonaAlmacen = new ZonaLogistica("Almacén", 20);
    private final ZonaLogistica zonaClasificacion = new ZonaLogistica("Clasificación", 10);
    private final ZonaLogistica zonaEmpaquetado = new ZonaLogistica("Empaquetado", 8);
    private final ZonaLogistica zonaExpedicion = new ZonaLogistica("Expedición", 15);
    private final ZonaLogistica zonaReparto = new ZonaLogistica("Reparto", ZonaLogistica.SIN_LIMITE);
    private final ZonaLogistica zonaEntregados = new ZonaLogistica("Entregados", ZonaLogistica.SIN_LIMITE);
    private final ZonaLogistica zonaDevueltos = new ZonaLogistica("Devueltos", ZonaLogistica.SIN_LIMITE);
    private final ZonaLogistica[] todasLasZonas = {
        zonaRecepcion, zonaAlmacen, zonaClasificacion, zonaEmpaquetado,
        zonaExpedicion, zonaReparto, zonaEntregados, zonaDevueltos
    };
    private final BitacoraCentro bitacora = new BitacoraCentro();
    private boolean relojCorriendo = false;
    private long tiempoPrevio = 0;
    private long inicioConteo = 0;
    private int totalRecibidos = 0;
    private long sumaTiemposEntrega = 0;

    public synchronized void ponerEnMarcha() {
        if (!relojCorriendo) {
            relojCorriendo = true;
            inicioConteo = System.nanoTime();
            notifyAll();
        }
    }

    public synchronized void congelar() {
        if (relojCorriendo) {
            tiempoPrevio = leerReloj();
            relojCorriendo = false;
            notifyAll();
        }
    }

    private long leerReloj() {
        if (relojCorriendo) {
            return tiempoPrevio + (System.nanoTime() - inicioConteo);
        }
        return tiempoPrevio;
    }


    private void esperarHasta(BooleanSupplier condicion) throws InterruptedException {
        while (!relojCorriendo || !condicion.getAsBoolean()) {
            wait();
        }
    }

    private boolean esperarComoMaximo(long milisegundos, BooleanSupplier condicion)
            throws InterruptedException {
        long horaLimite = leerReloj() + milisegundos * 1_000_000;
        while (!relojCorriendo || !condicion.getAsBoolean()) {
            if (!relojCorriendo) {
                wait();
            } else {
                long restante = horaLimite - leerReloj();
                if (restante <= 0) {
                    return false;
                }
                wait(restante / 1_000_000 + 1);
            }
        }
        return true;
    }

    public synchronized void ocuparTiempo(long milisegundos) throws InterruptedException {
        esperarComoMaximo(milisegundos, () -> false);
    }


    private void trasladar(PaqueteEnvio paquete, ZonaLogistica salida, ZonaLogistica llegada,FaseEnvio faseNueva) {
        paquete.avanzarA(faseNueva);
        salida.retirar(paquete);
        llegada.ingresar(paquete);
        notifyAll();
    }

    private PaqueteEnvio tomarSiguiente(ZonaLogistica salida, FaseEnvio faseBuscada,ZonaLogistica llegada, FaseEnvio faseNueva) throws InterruptedException {
        Predicate<PaqueteEnvio> listo = paquete -> paquete.getFaseActual() == faseBuscada;
        esperarHasta(() -> !llegada.estaLlena() && salida.buscarMasUrgente(listo) != null);
        PaqueteEnvio elegido = salida.buscarMasUrgente(listo);
        trasladar(elegido, salida, llegada, faseNueva);
        return elegido;
    }


    public synchronized void recibirPaquete(PaqueteEnvio paquete) throws InterruptedException {
        esperarHasta(() -> !zonaRecepcion.estaLlena());
        paquete.setHoraIngreso(leerReloj());
        zonaRecepcion.ingresar(paquete);
        totalRecibidos++;
        bitacora.anotar(paquete.getCodigoGuia() + " recibido (" + paquete.getUrgencia() + ")");
        notifyAll();
    }

    public synchronized void pasarAlAlmacen() throws InterruptedException {
        PaqueteEnvio paquete = tomarSiguiente(zonaRecepcion, FaseEnvio.RECIBIDO,
                zonaAlmacen, FaseEnvio.ALMACENADO);
        bitacora.anotar(paquete.getCodigoGuia() + " almacenado");
    }


    public synchronized PaqueteEnvio tomarParaClasificar(OperarioEstacion clasificador) throws InterruptedException {
        PaqueteEnvio paquete = tomarSiguiente(zonaAlmacen, FaseEnvio.ALMACENADO,zonaClasificacion, FaseEnvio.CLASIFICANDO);
        clasificador.setPaqueteEnMano(paquete);
        bitacora.anotar(paquete.getCodigoGuia() + " tomado por " + clasificador.getName());
        return paquete;
    }

    public synchronized void terminarClasificacion(OperarioEstacion clasificador,PaqueteEnvio paquete, int ruta) {
        paquete.setRutaAsignada(ruta);
        paquete.avanzarA(FaseEnvio.CLASIFICADO);
        clasificador.setPaqueteEnMano(null);
        bitacora.anotar(paquete.getCodigoGuia() + " clasificado → Ruta " + ruta);
        notifyAll();
    }

    public synchronized PaqueteEnvio tomarParaEmpaquetar(OperarioEstacion empaquetador)
            throws InterruptedException {
        PaqueteEnvio paquete = tomarSiguiente(zonaClasificacion, FaseEnvio.CLASIFICADO,
                zonaEmpaquetado, FaseEnvio.EMPAQUETANDO);
        empaquetador.setPaqueteEnMano(paquete);
        bitacora.anotar(paquete.getCodigoGuia() + " tomado por " + empaquetador.getName());
        return paquete;
    }

    public synchronized void terminarEmpaquetado(OperarioEstacion empaquetador, PaqueteEnvio paquete) {
        paquete.avanzarA(FaseEnvio.EMPAQUETADO);
        empaquetador.setPaqueteEnMano(null);
        bitacora.anotar(paquete.getCodigoGuia() + " empaquetado");
        notifyAll();
    }

    public synchronized void pasarAExpedicion() throws InterruptedException {
        PaqueteEnvio paquete = tomarSiguiente(zonaEmpaquetado, FaseEnvio.EMPAQUETADO,
                zonaExpedicion, FaseEnvio.EN_EXPEDICION);
        bitacora.anotar(paquete.getCodigoGuia() + " en expedición, Ruta " + paquete.getRutaAsignada());
    }


    private PaqueteEnvio buscarParaRuta(HiloRepartidor repartidor) {
        return zonaExpedicion.buscarMasUrgente(
                paquete -> paquete.getRutaAsignada() == repartidor.getRutaFija());
    }

    public synchronized void esperarCargaDeRuta(HiloRepartidor repartidor) throws InterruptedException {
        esperarHasta(() -> buscarParaRuta(repartidor) != null);
    }

    public synchronized boolean subirPaquete(HiloRepartidor repartidor, long esperaMaxima)throws InterruptedException {
        if (!esperarComoMaximo(esperaMaxima, () -> buscarParaRuta(repartidor) != null)) {
            return false;
        }
        PaqueteEnvio paquete = buscarParaRuta(repartidor);
        repartidor.subirAlVehiculo(paquete);
        trasladar(paquete, zonaExpedicion, zonaReparto, FaseEnvio.EN_REPARTO);
        bitacora.anotar(paquete.getCodigoGuia() + " asignado a " + repartidor.getName());
        return true;
    }

    public synchronized PaqueteEnvio proximaEntrega(HiloRepartidor repartidor) {
        Predicate<PaqueteEnvio> sinVisitar = paquete -> paquete.getFaseActual() == FaseEnvio.EN_REPARTO;
        PaqueteEnvio proximo = ZonaLogistica.buscarMasUrgente(repartidor.getCargaVehiculo(), sinVisitar);
        if (proximo == null) {
            for (PaqueteEnvio pendiente : repartidor.getCargaVehiculo()) {
                pendiente.avanzarA(FaseEnvio.EN_REPARTO);
                bitacora.anotar(pendiente.getCodigoGuia() + " nuevo intento de entrega");
            }
            proximo = ZonaLogistica.buscarMasUrgente(repartidor.getCargaVehiculo(), sinVisitar);
        }
        return proximo;
    }

    public synchronized void confirmarEntrega(HiloRepartidor repartidor, PaqueteEnvio paquete) {
        trasladar(paquete, zonaReparto, zonaEntregados, FaseEnvio.ENTREGADO);
        repartidor.bajarDelVehiculo(paquete);
        repartidor.sumarEntrega();
        sumaTiemposEntrega += leerReloj() - paquete.getHoraIngreso();
        bitacora.anotar(paquete.getCodigoGuia() + " entregado por " + repartidor.getName());
    }

    public synchronized void anotarAusencia(HiloRepartidor repartidor, PaqueteEnvio paquete) {
        paquete.anotarVisitaFallida();
        bitacora.anotar(paquete.getCodigoGuia() + " intento " + paquete.getVisitasFallidas()+ " → Cliente ausente");
        if (paquete.sinMasVisitas()) {
            trasladar(paquete, zonaReparto, zonaDevueltos, FaseEnvio.DEVUELTO);
            repartidor.bajarDelVehiculo(paquete);
            bitacora.anotar(paquete.getCodigoGuia() + " → DEVUELTO");
        } else {
            paquete.avanzarA(FaseEnvio.NUEVO_INTENTO);
        }
    }

    public synchronized void cambiarSituacion(HiloRepartidor repartidor, SituacionRepartidor situacion) {
        repartidor.setSituacion(situacion);
        if (situacion == SituacionRepartidor.EN_RUTA) {
            bitacora.anotar(repartidor.getName() + " sale a la Ruta " + repartidor.getRutaFija()+ " con " + repartidor.getCargaVehiculo().tamanio() + "/"
                    + repartidor.getCupoVehiculo() + " paquetes");
        } else if (situacion == SituacionRepartidor.FUERA_DE_SERVICIO) {
            bitacora.anotar(repartidor.getName() + " fuera de servicio");
        }
    }

    public synchronized PaqueteEnvio localizarPaquete(int numeroGuia) {
        for (ZonaLogistica zona : todasLasZonas) {
            PaqueteEnvio hallado = zona.getPaquetesEnZona()
                    .buscar(paquete -> paquete.getNumeroGuia() == numeroGuia);
            if (hallado != null) {
                return hallado;
            }
        }
        return null;
    }

    public synchronized int getTotalRecibidos() {
        return totalRecibidos;
    }

    public synchronized int contarPendientes() {
        return zonaRecepcion.cantidadActual() + zonaAlmacen.cantidadActual();
    }

    public synchronized int contarEnProceso() {
        return zonaClasificacion.cantidadActual() + zonaEmpaquetado.cantidadActual()
                + zonaExpedicion.cantidadActual() + zonaReparto.cantidadActual();
    }

    public synchronized double promedioEntrega() {
        if (zonaEntregados.cantidadActual() == 0) {
            return 0;
        }
        return sumaTiemposEntrega / 1_000_000_000.0 / zonaEntregados.cantidadActual();
    }

    public BitacoraCentro getBitacora() {
        return bitacora;
    }

    public ZonaLogistica getZonaRecepcion() {
        return zonaRecepcion;
    }

    public ZonaLogistica getZonaAlmacen() {
        return zonaAlmacen;
    }

    public ZonaLogistica getZonaClasificacion() {
        return zonaClasificacion;
    }

    public ZonaLogistica getZonaEmpaquetado() {
        return zonaEmpaquetado;
    }

    public ZonaLogistica getZonaExpedicion() {
        return zonaExpedicion;
    }

    public ZonaLogistica getZonaReparto() {
        return zonaReparto;
    }

    public ZonaLogistica getZonaEntregados() {
        return zonaEntregados;
    }

    public ZonaLogistica getZonaDevueltos() {
        return zonaDevueltos;
    }
}
