/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package labsemana9;

/**
 *
 * @author USER
 */
import javax.swing.SwingUtilities;
import logica.ControlSimulacion;
import vista.TemaVisual;
import vista.VentanaPrincipal;
public class LabSemana9 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        SwingUtilities.invokeLater(() -> {
            TemaVisual.pintarControles();
            VentanaPrincipal ventana = new VentanaPrincipal(new ControlSimulacion());
            ventana.setVisible(true);
        });
    }
    
}
