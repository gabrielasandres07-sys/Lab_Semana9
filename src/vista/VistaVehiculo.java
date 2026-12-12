/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import hilos.HiloRepartidor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import modelo.PaqueteEnvio;

public class VistaVehiculo extends JPanel {

    private final DibujoCamion camion = new DibujoCamion();
    private final JLabel textoNombre = new JLabel(" ");
    private final JLabel textoSituacion = new JLabel(" ");
    private final JLabel textoCupo = new JLabel(" ");
    private final MedidorOcupacion medidor = new MedidorOcupacion();
    private final VistaFichas fichasCarga;

    public VistaVehiculo(Consumer<PaqueteEnvio> alElegir) {
        setLayout(new BorderLayout(0, 5));
        setOpaque(false);
        fichasCarga = new VistaFichas(1, alElegir);

        textoNombre.setFont(TemaVisual.FUENTE_NEGRITA);
        textoNombre.setForeground(TemaVisual.CIRUELA);
        textoSituacion.setFont(TemaVisual.FUENTE_NEGRITA);
        textoCupo.setFont(TemaVisual.FUENTE_NORMAL);
        textoCupo.setVerticalAlignment(SwingConstants.BOTTOM);

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(textoNombre);
        textos.add(textoSituacion);

        JPanel encabezado = new JPanel(new BorderLayout(8, 4));
        encabezado.setOpaque(false);
        encabezado.add(camion, BorderLayout.WEST);
        encabezado.add(textos, BorderLayout.CENTER);
        encabezado.add(textoCupo, BorderLayout.EAST);
        encabezado.add(medidor, BorderLayout.SOUTH);

        add(encabezado, BorderLayout.NORTH);
        add(fichasCarga, BorderLayout.CENTER);
    }

    public void actualizar(HiloRepartidor repartidor) {
        int cargados = repartidor.getCargaVehiculo().tamanio();
        int cupo = repartidor.getCupoVehiculo();
        Color color = TemaVisual.colorSituacion(repartidor.getSituacion());

        textoNombre.setText("R" + repartidor.getNumeroRepartidor() + " "
                + repartidor.getNombreRepartidor() + " · Ruta " + repartidor.getRutaFija());
        textoSituacion.setText(repartidor.getSituacion().toString().replace('_', ' '));
        textoSituacion.setForeground(color);
        camion.pintarDe(color);

        if (repartidor.vehiculoLleno()) {
            textoCupo.setText("[LLENO] " + cargados + "/" + cupo);
            textoCupo.setForeground(TemaVisual.VINO);
        } else {
            textoCupo.setText(cargados + "/" + cupo);
            textoCupo.setForeground(TemaVisual.LETRA_SUAVE);
        }
        medidor.mostrar(cargados, cupo);
        fichasCarga.mostrar(repartidor.getCargaVehiculo());
    }

    private static class DibujoCamion extends JComponent {

        private Color color = TemaVisual.MENTA;

        DibujoCamion() {
            setPreferredSize(new Dimension(44, 32));
        }

        void pintarDe(Color color) {
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D pincel = TemaVisual.pincelSuave(g);
            pincel.setColor(color);
            pincel.fillRoundRect(0, 5, 26, 19, 4, 4);
            pincel.fillRoundRect(28, 11, 14, 13, 5, 5);
            pincel.setColor(Color.WHITE);
            pincel.fillRect(33, 13, 6, 5);
            pincel.setColor(TemaVisual.CIRUELA);
            pincel.fillOval(5, 20, 9, 9);
            pincel.fillOval(29, 20, 9, 9);
            pincel.dispose();
        }
    }
}
