/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import logica.ZonaLogistica;

public class TarjetaZona extends JPanel {

    private final JLabel datoDerecha = new JLabel(" ");
    private final MedidorOcupacion medidor = new MedidorOcupacion();

    public TarjetaZona(String titulo, Component contenido, boolean llevaMedidor) {
        setLayout(new BorderLayout(0, 6));
        setBackground(TemaVisual.FONDO_TARJETA);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(TemaVisual.ROSA_BORDE),BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(TemaVisual.FUENTE_NEGRITA);
        etiquetaTitulo.setForeground(TemaVisual.CIRUELA);
        datoDerecha.setFont(TemaVisual.FUENTE_NORMAL);
        datoDerecha.setForeground(TemaVisual.LETRA_SUAVE);

        JPanel encabezado = new JPanel(new BorderLayout(8, 3));
        encabezado.setOpaque(false);
        encabezado.add(etiquetaTitulo, BorderLayout.WEST);
        encabezado.add(datoDerecha, BorderLayout.EAST);
        if (llevaMedidor) {
            encabezado.add(medidor, BorderLayout.SOUTH);
        }

        add(encabezado, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    public void escribirDato(String texto) {
        datoDerecha.setText(texto);
    }

    public void mostrarOcupacion(ZonaLogistica zona) {
        String texto = zona.cantidadActual() + " / " + zona.getCupoMaximo() + " paquetes";
        if (zona.estaLlena()) {
            datoDerecha.setText("LLENA  " + texto);
            datoDerecha.setForeground(TemaVisual.VINO);
        } else {
            datoDerecha.setText(texto);
            datoDerecha.setForeground(TemaVisual.LETRA_SUAVE);
        }
        medidor.mostrar(zona.cantidadActual(), zona.getCupoMaximo());
    }
}