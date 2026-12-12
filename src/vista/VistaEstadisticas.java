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
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import logica.MonitorLogistico;

public class VistaEstadisticas extends JPanel {

    private final JPanel columnaTotales = new JPanel(new GridLayout(6, 1));
    private final JPanel columnaRepartidores = new JPanel(new GridLayout(6, 1));
    private final JLabel generados = agregarRenglon(columnaTotales, "Generados");
    private final JLabel entregados = agregarRenglon(columnaTotales, "Entregados");
    private final JLabel devueltos = agregarRenglon(columnaTotales, "Devueltos");
    private final JLabel enProceso = agregarRenglon(columnaTotales, "En proceso");
    private final JLabel pendientes = agregarRenglon(columnaTotales, "Pendientes");
    private final JLabel promedio = agregarRenglon(columnaTotales, "T. promedio");
    private final JLabel[] entregasPorRepartidor;

    public VistaEstadisticas(int cantidadRepartidores) {
        setLayout(new GridLayout(1, 2, 20, 0));
        setOpaque(false);
        columnaTotales.setOpaque(false);
        columnaRepartidores.setOpaque(false);

        entregasPorRepartidor = new JLabel[cantidadRepartidores];
        for (int i = 0; i < cantidadRepartidores; i++) {
            entregasPorRepartidor[i] = agregarRenglon(columnaRepartidores, "Repartidor " + (i + 1));
        }
        add(columnaTotales);
        add(columnaRepartidores);
    }

    private static JLabel agregarRenglon(JPanel columna, String nombre) {
        JLabel etiquetaNombre = new JLabel(nombre);
        etiquetaNombre.setFont(TemaVisual.FUENTE_NORMAL);
        etiquetaNombre.setForeground(TemaVisual.LETRA_SUAVE);
        JLabel etiquetaNumero = new JLabel("0");
        etiquetaNumero.setFont(TemaVisual.FUENTE_NEGRITA);
        etiquetaNumero.setForeground(TemaVisual.CIRUELA);

        JPanel renglon = new JPanel(new BorderLayout());
        renglon.setOpaque(false);
        renglon.add(etiquetaNombre, BorderLayout.WEST);
        renglon.add(etiquetaNumero, BorderLayout.EAST);
        columna.add(renglon);
        return etiquetaNumero;
    }

    public void actualizar(MonitorLogistico monitor, HiloRepartidor[] repartidores) {
        generados.setText("" + monitor.getTotalRecibidos());
        entregados.setText("" + monitor.getZonaEntregados().cantidadActual());
        devueltos.setText("" + monitor.getZonaDevueltos().cantidadActual());
        enProceso.setText("" + monitor.contarEnProceso());
        pendientes.setText("" + monitor.contarPendientes());
        promedio.setText(String.format("%.1f s", monitor.promedioEntrega()));
        for (int i = 0; i < entregasPorRepartidor.length; i++) {
            entregasPorRepartidor[i].setText("" + repartidores[i].getEntregasLogradas());
        }
    }
}