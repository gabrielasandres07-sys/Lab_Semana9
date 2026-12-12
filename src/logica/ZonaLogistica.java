/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

/**
 *
 * @author USER
 */

import estructuras.ListaEnlazada;
import java.util.function.Predicate;
import modelo.PaqueteEnvio;

public class ZonaLogistica {

    public static final int SIN_LIMITE = Integer.MAX_VALUE;

    private final String nombreZona;
    private final int cupoMaximo;
    private final ListaEnlazada<PaqueteEnvio> paquetesEnZona = new ListaEnlazada<>();

    public ZonaLogistica(String nombreZona, int cupoMaximo) {
        this.nombreZona = nombreZona;
        this.cupoMaximo = cupoMaximo;
    }

    public void ingresar(PaqueteEnvio paquete) {
        if (estaLlena()) {
            throw new IllegalStateException(nombreZona + " ya no tiene cupo");
        }
        paquetesEnZona.agregar(paquete);
    }

    public void retirar(PaqueteEnvio paquete) {
        if (!paquetesEnZona.eliminar(paquete)) {
            throw new IllegalStateException(paquete.getCodigoGuia() + " no está en " + nombreZona);
        }
    }

    public PaqueteEnvio buscarMasUrgente(Predicate<PaqueteEnvio> filtro) {
        return buscarMasUrgente(paquetesEnZona, filtro);
    }

    public static PaqueteEnvio buscarMasUrgente(ListaEnlazada<PaqueteEnvio> lista,Predicate<PaqueteEnvio> filtro) {
        PaqueteEnvio elegido = null;
        for (PaqueteEnvio candidato : lista) {
            if (filtro.test(candidato)) {
                if (elegido == null || candidato.getUrgencia().esMayorQue(elegido.getUrgencia())) {
                    elegido = candidato;
                }
            }
        }
        return elegido;
    }

    public boolean estaLlena() {
        return paquetesEnZona.tamanio() >= cupoMaximo;
    }

    public int cantidadActual() {
        return paquetesEnZona.tamanio();
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public ListaEnlazada<PaqueteEnvio> getPaquetesEnZona() {
        return paquetesEnZona;
    }
}