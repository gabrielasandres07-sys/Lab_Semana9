/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import modelo.NivelPrioridad;
import modelo.SituacionRepartidor;

public class TemaVisual {

    public static final Color ROSA_PALIDO = new Color(253, 238, 244);
    public static final Color ROSA_ENCABEZADO = new Color(249, 205, 222);
    public static final Color ROSA_BORDE = new Color(243, 198, 216);
    public static final Color ROSA_FUERTE = new Color(204, 62, 122);
    public static final Color LILA = new Color(142, 92, 176);
    public static final Color VINO = new Color(160, 28, 66);
    public static final Color MENTA = new Color(45, 135, 100);
    public static final Color CIRUELA = new Color(92, 26, 60);
    public static final Color LETRA_SUAVE = new Color(128, 84, 104);
    public static final Color FONDO_TARJETA = Color.WHITE;

    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FUENTE_BITACORA = new Font("Consolas", Font.PLAIN, 13);

    public static Color colorPrioridad(NivelPrioridad urgencia) {
        switch (urgencia) {
            case URGENTE:
                return new Color(217, 54, 54);
            case ALTA:
                return new Color(238, 131, 34);
            case NORMAL:
                return new Color(232, 194, 26);
            default:
                return new Color(59, 165, 93);
        }
    }

    public static Color colorSituacion(SituacionRepartidor situacion) {
        switch (situacion) {
            case DISPONIBLE:
                return MENTA;
            case CARGANDO:
                return LILA;
            case FUERA_DE_SERVICIO:
                return VINO;
            default:
                return ROSA_FUERTE;
        }
    }

    public static Graphics2D pincelSuave(Graphics g) {
        Graphics2D pincel = (Graphics2D) g.create();
        pincel.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pincel.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        return pincel;
    }

    public static void pintarControles() {
        MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
            @Override
            protected ColorUIResource getPrimary1() {
                return new ColorUIResource(ROSA_FUERTE);
            }

            @Override
            protected ColorUIResource getPrimary2() {
                return new ColorUIResource(ROSA_BORDE);
            }

            @Override
            protected ColorUIResource getPrimary3() {
                return new ColorUIResource(ROSA_ENCABEZADO);
            }

            @Override
            protected ColorUIResource getSecondary1() {
                return new ColorUIResource(LETRA_SUAVE);
            }

            @Override
            protected ColorUIResource getSecondary2() {
                return new ColorUIResource(ROSA_BORDE);
            }

            @Override
            protected ColorUIResource getSecondary3() {
                return new ColorUIResource(ROSA_PALIDO);
            }
        });
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            System.out.println("No se pudo aplicar el tema: " + e.getMessage());
        }
    }
}
