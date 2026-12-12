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
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class BotonControl extends JButton {

    private static final Color FONDO_APAGADO = new Color(252, 228, 237);
    private static final Color LETRA_APAGADA = new Color(176, 128, 150);

    private final Color colorBoton;

    public BotonControl(String texto, Color colorBoton, Runnable alPresionar) {
        super(texto);
        this.colorBoton = colorBoton;
        setFont(TemaVisual.FUENTE_NEGRITA);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addActionListener(evento -> alPresionar.run());
    }

    private Color fondoActual() {
        if (!isEnabled()) {
            return FONDO_APAGADO;
        }
        if (getModel().isRollover() || getModel().isPressed()) {
            return colorBoton.darker();
        }
        return colorBoton;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D pincel = TemaVisual.pincelSuave(g);
        pincel.setColor(fondoActual());
        pincel.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        if (isFocusOwner()) {
            pincel.setColor(TemaVisual.CIRUELA);
            pincel.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 7, 7);
        }

        pincel.setFont(getFont());
        pincel.setColor(isEnabled() ? Color.WHITE : LETRA_APAGADA);
        FontMetrics medidas = pincel.getFontMetrics();
        int x = (getWidth() - medidas.stringWidth(getText())) / 2;
        int y = (getHeight() - medidas.getHeight()) / 2 + medidas.getAscent();
        pincel.drawString(getText(), x, y);
        pincel.dispose();
    }
}