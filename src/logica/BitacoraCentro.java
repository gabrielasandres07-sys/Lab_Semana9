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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BitacoraCentro {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ListaEnlazada<String> lineasSinMostrar = new ListaEnlazada<>();

    public synchronized void anotar(String suceso) {
        String hora = LocalTime.now().format(FORMATO_HORA);
        lineasSinMostrar.agregar(hora + " | " + suceso);
    }

    public synchronized String sacarLineasNuevas() {
        StringBuilder texto = new StringBuilder();
        for (String linea : lineasSinMostrar) {
            texto.append(linea).append("\n");
        }
        lineasSinMostrar.limpiar();
        return texto.toString();
    }
}