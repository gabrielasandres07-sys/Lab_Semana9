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
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class MedidorOcupacion extends JComponent {

    private int ocupados = 0;
    private int cupo = 1;

    public MedidorOcupacion() {
        setPreferredSize(new Dimension(60, 7));
    }

    public void mostrar(int ocupados, int cupo) {
        this.ocupados = ocupados;
        this.cupo = cupo;
        repaint();
    }

    private Color colorSegunOcupacion() {
        double porcentaje = ocupados * 100.0 / cupo;
        if (porcentaje >= 100) {
            return TemaVisual.VINO;
        } else if (porcentaje >= 75) {
            return TemaVisual.LILA;
        } else {
            return TemaVisual.ROSA_FUERTE;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D pincel = TemaVisual.pincelSuave(g);
        int alto = getHeight();
        pincel.setColor(TemaVisual.ROSA_PALIDO);
        pincel.fillRoundRect(0, 0, getWidth(), alto, alto, alto);
        if (ocupados > 0) {
            int anchoLleno = getWidth() * ocupados / cupo;
            pincel.setColor(colorSegunOcupacion());
            pincel.fillRoundRect(0, 0, anchoLleno, alto, alto, alto);
        }
        pincel.dispose();
    }
}
