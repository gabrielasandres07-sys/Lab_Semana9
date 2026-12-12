/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import hilos.OperarioEstacion;
import java.awt.GridLayout;
import java.util.function.Function;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.PaqueteEnvio;

public class VistaEstaciones extends JPanel {

    private final JLabel[] renglones;
    private final Function<PaqueteEnvio, String> textoDelPaquete;

    public VistaEstaciones(int cantidadOperarios, Function<PaqueteEnvio, String> textoDelPaquete) {
        this.textoDelPaquete = textoDelPaquete;
        setLayout(new GridLayout(cantidadOperarios, 1));
        setOpaque(false);
        renglones = new JLabel[cantidadOperarios];
        for (int i = 0; i < renglones.length; i++) {
            renglones[i] = new JLabel(" ");
            renglones[i].setFont(TemaVisual.FUENTE_NORMAL);
            add(renglones[i]);
        }
    }

    public void actualizar(OperarioEstacion[] operarios) {
        for (int i = 0; i < renglones.length; i++) {
            String nombre = operarios[i].getName().replace('-', ' ');
            PaqueteEnvio paquete = operarios[i].getPaqueteEnMano();
            if (paquete == null) {
                renglones[i].setText(nombre + " → en espera");
                renglones[i].setForeground(TemaVisual.LETRA_SUAVE);
            } else {
                renglones[i].setText(nombre + " → " + textoDelPaquete.apply(paquete));
                renglones[i].setForeground(TemaVisual.CIRUELA);
            }
        }
    }
}
