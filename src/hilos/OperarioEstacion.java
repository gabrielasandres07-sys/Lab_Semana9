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
public abstract class OperarioEstacion extends OperarioBase {

    private PaqueteEnvio paqueteEnMano;

    public OperarioEstacion(String nombreHilo, MonitorLogistico monitor) {
        super(nombreHilo, monitor);
    }

    public PaqueteEnvio getPaqueteEnMano() {
        return paqueteEnMano;
    }

    public void setPaqueteEnMano(PaqueteEnvio paqueteEnMano) {
        this.paqueteEnMano = paqueteEnMano;
    }
}