/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */

import java.util.Random;

public class FabricaEnvios {

    private static final String[] NOMBRES = {"Daniela", "Julio", "Valeria", "Valeia", "Natalia", "Josué", "Stephany", "Mario", "Paola", "Emilio"};
    private static final String[] APELLIDOS = {"Mejía", "Gomez", "Zelaya", "Flores", "Toledo", "Rivera", "Mayes", "Molina", "Bonilla"};
    private static final String[] CALLES = {"Rue de Rivoli", "Rue Lafayette", "Rue Mouffetard", "Rue Cler","Boulevard Saint-Germain", "Avenue Montaigne", "Rue des Martyrs"};
    private final Random sorteo = new Random();
    private int ultimaGuia = 0;

    public PaqueteEnvio armarEnvio() {
        ultimaGuia++;
        String destinatario = alAzar(NOMBRES) + " " + alAzar(APELLIDOS);
        String domicilio = alAzar(CALLES) + " " + (sorteo.nextInt(200) + 1);
        String sector = alAzar(MapaRutas.getSectores());
        double pesoKg = (sorteo.nextInt(89) + 2) / 10.0; 
        return new PaqueteEnvio(ultimaGuia, destinatario, domicilio, sector, pesoKg, sortearUrgencia());
    }

    private NivelPrioridad sortearUrgencia() {
        int numero = sorteo.nextInt(100);
        if (numero < 15) {
            return NivelPrioridad.URGENTE;
        } else if (numero < 40) {
            return NivelPrioridad.ALTA;
        } else if (numero < 80) {
            return NivelPrioridad.NORMAL;
        } else {
            return NivelPrioridad.BAJA;
        }
    }

    private String alAzar(String[] opciones) {
        return opciones[sorteo.nextInt(opciones.length)];
    }
}