/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */

public class MapaRutas {

    public static final int CANTIDAD_RUTAS = 4;

    private static final String[] SECTORES = {"Louvre", "Le Marais", "Montmartre", "Barrio Latino", "Belleville"};

    public static String[] getSectores() {
        return SECTORES;
    }

    public static int rutaDelSector(String sector) {
        switch (sector) {
            case "Louvre":
            case "Le Marais":
                return 1;
            case "Montmartre":
                return 2;
            case "Barrio Latino":
                return 3;
            case "Belleville":
                return 4;
            default:
                throw new IllegalArgumentException("No hay ruta para " + sector);
        }
    }
}