/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

/**
 *
 * @author USER
 */

public enum FrecuenciaArribo {
    LENTO("Lento", 2500, 4000),
    NORMAL("Normal", 1000, 2500),
    RAPIDO("Rápido", 200, 500);

    private final String etiqueta;
    private final int esperaMinima;
    private final int esperaMaxima;

    FrecuenciaArribo(String etiqueta, int esperaMinima, int esperaMaxima) {
        this.etiqueta = etiqueta;
        this.esperaMinima = esperaMinima;
        this.esperaMaxima = esperaMaxima;
    }

    public int getEsperaMinima() {
        return esperaMinima;
    }

    public int getEsperaMaxima() {
        return esperaMaxima;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}