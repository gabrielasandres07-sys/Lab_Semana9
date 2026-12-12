/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */

public enum NivelPrioridad {
    URGENTE, ALTA, NORMAL, BAJA;

    public boolean esMayorQue(NivelPrioridad otra) {
        return ordinal() < otra.ordinal();
    }
}
