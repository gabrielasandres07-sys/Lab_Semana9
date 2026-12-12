/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import estructuras.ListaEnlazada;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.JComponent;
import modelo.PaqueteEnvio;

public class VistaFichas extends JComponent {

    private static final int ANCHO_FICHA = 54;
    private static final int ALTO_FICHA = 22;
    private static final int ESPACIO = 4;

    private ListaEnlazada<PaqueteEnvio> fichas = new ListaEnlazada<>();

    public VistaFichas(int filas, Consumer<PaqueteEnvio> alElegir) {
        setPreferredSize(new Dimension(ANCHO_FICHA, filas * (ALTO_FICHA + ESPACIO) - ESPACIO));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evento) {
                PaqueteEnvio tocado = fichaEn(evento.getX(), evento.getY());
                if (tocado != null) {
                    alElegir.accept(tocado);
                }
            }

            @Override
            public void mouseMoved(MouseEvent evento) {
                if (fichaEn(evento.getX(), evento.getY()) != null) {
                    setCursor(new Cursor(Cursor.HAND_CURSOR));
                } else {
                    setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void mostrar(ListaEnlazada<PaqueteEnvio> lista) {
        mostrar(lista, paquete -> true);
    }

    public void mostrar(ListaEnlazada<PaqueteEnvio> lista, Predicate<PaqueteEnvio> filtro) {
        ListaEnlazada<PaqueteEnvio> copia = new ListaEnlazada<>();
        for (PaqueteEnvio paquete : lista) {
            if (filtro.test(paquete)) {
                copia.agregar(paquete);
            }
        }
        fichas = copia;
        repaint();
    }

    public void mostrarAlReves(ListaEnlazada<PaqueteEnvio> lista) {
        ListaEnlazada<PaqueteEnvio> copia = new ListaEnlazada<>();
        for (PaqueteEnvio paquete : lista) {
            copia.agregarAlInicio(paquete);
        }
        fichas = copia;
        repaint();
    }

    private int fichasPorFila() {
        return Math.max(1, (getWidth() + ESPACIO) / (ANCHO_FICHA + ESPACIO));
    }

    private int cuantasCaben() {
        int filas = Math.max(1, (getHeight() + ESPACIO) / (ALTO_FICHA + ESPACIO));
        int lugares = fichasPorFila() * filas;
        if (fichas.tamanio() <= lugares) {
            return fichas.tamanio();
        }
        return lugares - 1;
    }

    private PaqueteEnvio fichaEn(int x, int y) {
        int columna = x / (ANCHO_FICHA + ESPACIO);
        int fila = y / (ALTO_FICHA + ESPACIO);
        int posicion = fila * fichasPorFila() + columna;
        if (columna >= fichasPorFila() || posicion >= cuantasCaben()) {
            return null;
        }
        return fichas.obtener(posicion);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D pincel = TemaVisual.pincelSuave(g);
        pincel.setFont(TemaVisual.FUENTE_NORMAL);
        int limite = cuantasCaben();
        int posicion = 0;
        for (PaqueteEnvio paquete : fichas) {
            int x = (posicion % fichasPorFila()) * (ANCHO_FICHA + ESPACIO);
            int y = (posicion / fichasPorFila()) * (ALTO_FICHA + ESPACIO);
            if (posicion == limite) {
                pincel.setColor(TemaVisual.LETRA_SUAVE);
                pincel.drawString("+" + (fichas.tamanio() - limite), x + 6, y + 16);
                break;
            }
            dibujarFicha(pincel, paquete, x, y);
            posicion++;
        }
        pincel.dispose();
    }

    private void dibujarFicha(Graphics2D pincel, PaqueteEnvio paquete, int x, int y) {
        pincel.setColor(TemaVisual.ROSA_PALIDO);
        pincel.fillRoundRect(x, y, ANCHO_FICHA, ALTO_FICHA, 8, 8);
        pincel.setColor(TemaVisual.colorPrioridad(paquete.getUrgencia()));
        pincel.fillOval(x + 6, y + 6, 10, 10);
        pincel.setColor(TemaVisual.CIRUELA);
        pincel.drawString(paquete.getCodigoCorto(), x + 19, y + 16);
    }
}
