/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */

public enum FaseEnvio {
    RECIBIDO, ALMACENADO, CLASIFICANDO, CLASIFICADO, EMPAQUETANDO, EMPAQUETADO,
    EN_EXPEDICION, EN_REPARTO, NUEVO_INTENTO, ENTREGADO, DEVUELTO;

    public boolean puedePasarA(FaseEnvio nuevo) {
        return switch (this) {
            case RECIBIDO -> nuevo == ALMACENADO;
            case ALMACENADO -> nuevo == CLASIFICANDO;
            case CLASIFICANDO -> nuevo == CLASIFICADO;
            case CLASIFICADO -> nuevo == EMPAQUETANDO;
            case EMPAQUETANDO -> nuevo == EMPAQUETADO;
            case EMPAQUETADO -> nuevo == EN_EXPEDICION;
            case EN_EXPEDICION -> nuevo == EN_REPARTO;
            case EN_REPARTO -> nuevo == ENTREGADO || nuevo == NUEVO_INTENTO || nuevo == DEVUELTO;
            case NUEVO_INTENTO -> nuevo == EN_REPARTO;
            case ENTREGADO, DEVUELTO -> false;
        };
    }
}