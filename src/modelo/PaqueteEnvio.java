/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */

public class PaqueteEnvio {

    public static final int LIMITE_VISITAS = 3;

    private final int numeroGuia;
    private final String destinatario;
    private final String domicilio;
    private final String ciudadDestino;
    private final double pesoKg;
    private final NivelPrioridad urgencia;
    private FaseEnvio faseActual = FaseEnvio.RECIBIDO;
    private int rutaAsignada;
    private int visitasFallidas;
    private long horaIngreso;

    public PaqueteEnvio(int numeroGuia, String destinatario, String domicilio,
            String ciudadDestino, double pesoKg, NivelPrioridad urgencia) {
        this.numeroGuia = numeroGuia;
        this.destinatario = destinatario;
        this.domicilio = domicilio;
        this.ciudadDestino = ciudadDestino;
        this.pesoKg = pesoKg;
        this.urgencia = urgencia;
    }
    public void avanzarA(FaseEnvio faseSiguiente) {
        if (!faseActual.puedePasarA(faseSiguiente)) {
            throw new IllegalStateException(getCodigoGuia() + " no puede pasar de "+ faseActual + " a " + faseSiguiente);
        }
        if (faseSiguiente == FaseEnvio.DEVUELTO && !sinMasVisitas()) {
            throw new IllegalStateException(getCodigoGuia() + " todavía tiene visitas disponibles");
        }
        if (faseSiguiente == FaseEnvio.NUEVO_INTENTO && sinMasVisitas()) {
            throw new IllegalStateException(getCodigoGuia() + " ya no tiene visitas disponibles");
        }
        faseActual = faseSiguiente;
    }

    public void anotarVisitaFallida() {
        visitasFallidas++;
    }

    public boolean sinMasVisitas() {
        return visitasFallidas >= LIMITE_VISITAS;
    }

    public String getCodigoGuia() {
        return String.format("PKG-%03d", numeroGuia);
    }

    public String getCodigoCorto() {
        return String.format("P%03d", numeroGuia);
    }

    public int getNumeroGuia() {
        return numeroGuia;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public NivelPrioridad getUrgencia() {
        return urgencia;
    }

    public FaseEnvio getFaseActual() {
        return faseActual;
    }

    public int getRutaAsignada() {
        return rutaAsignada;
    }

    public void setRutaAsignada(int rutaAsignada) {
        this.rutaAsignada = rutaAsignada;
    }

    public int getVisitasFallidas() {
        return visitasFallidas;
    }

    public long getHoraIngreso() {
        return horaIngreso;
    }

    public void setHoraIngreso(long horaIngreso) {
        this.horaIngreso = horaIngreso;
    }
}
