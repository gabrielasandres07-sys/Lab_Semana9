/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import hilos.HiloEmpaquetador;
import hilos.HiloRepartidor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import logica.ControlSimulacion;
import logica.ControlSimulacion.Momento;
import logica.FrecuenciaArribo;
import logica.MonitorLogistico;
import modelo.FaseEnvio;
import modelo.MapaRutas;
import modelo.NivelPrioridad;
import modelo.PaqueteEnvio;

public class VentanaPrincipal extends JFrame {

    private final ControlSimulacion control;

    private BotonControl botonIniciar;
    private BotonControl botonPausar;
    private BotonControl botonReanudar;
    private BotonControl botonDetener;
    private BotonControl botonReiniciar;
    private final JTextField campoBuscar = new JTextField(7);
    private final JTextArea areaBitacora = new JTextArea();

    private final VistaFichas fichasRecepcion = new VistaFichas(4, this::verPaquete);
    private final VistaFichas fichasAlmacen = new VistaFichas(4, this::verPaquete);
    private final VistaFichas fichasClasificadas = new VistaFichas(3, this::verPaquete);
    private final VistaFichas fichasEmpaquetadas = new VistaFichas(3, this::verPaquete);
    private final VistaFichas fichasEntregadas = new VistaFichas(3, this::verPaquete);
    private final VistaFichas fichasDevueltas = new VistaFichas(3, this::verPaquete);
    private final VistaFichas[] fichasPorRuta = new VistaFichas[MapaRutas.CANTIDAD_RUTAS];

    private final VistaEstaciones vistaClasificadores;
    private final VistaEstaciones vistaEmpaquetadores;
    private final VistaVehiculo[] vistaVehiculos;
    private final VistaEstadisticas vistaEstadisticas;

    private final TarjetaZona tarjetaRecepcion;
    private final TarjetaZona tarjetaAlmacen;
    private final TarjetaZona tarjetaClasificacion;
    private final TarjetaZona tarjetaEmpaquetado;
    private final TarjetaZona tarjetaExpedicion;
    private final TarjetaZona tarjetaReparto;
    private final TarjetaZona tarjetaBitacora;
    private final TarjetaZona tarjetaEntregados;
    private final TarjetaZona tarjetaDevueltos;
    private final TarjetaZona tarjetaEstadisticas;

    public VentanaPrincipal(ControlSimulacion control) {
        super("Centro logístico");
        this.control = control;

        vistaClasificadores = new VistaEstaciones(control.getClasificadores().length,
                this::textoClasificador);
        vistaEmpaquetadores = new VistaEstaciones(control.getEmpaquetadores().length,
                this::textoEmpaquetador);
        vistaEstadisticas = new VistaEstadisticas(control.getRepartidores().length);

        JPanel[] columnasRuta = new JPanel[fichasPorRuta.length];
        for (int i = 0; i < fichasPorRuta.length; i++) {
            fichasPorRuta[i] = new VistaFichas(2, this::verPaquete);
            columnasRuta[i] = unoSobreOtro(crearEtiqueta("Ruta " + (i + 1), TemaVisual.LETRA_SUAVE),
                    fichasPorRuta[i]);
        }

        vistaVehiculos = new VistaVehiculo[control.getRepartidores().length];
        for (int i = 0; i < vistaVehiculos.length; i++) {
            vistaVehiculos[i] = new VistaVehiculo(this::verPaquete);
        }

        tarjetaRecepcion = new TarjetaZona("RECEPCIÓN", fichasRecepcion, true);
        tarjetaAlmacen = new TarjetaZona("ALMACÉN", fichasAlmacen, true);
        tarjetaClasificacion = new TarjetaZona("CLASIFICACIÓN",
                unoSobreOtro(vistaClasificadores, fichasClasificadas), true);
        tarjetaEmpaquetado = new TarjetaZona("EMPAQUETADO",
                unoSobreOtro(vistaEmpaquetadores, fichasEmpaquetadas), true);
        tarjetaExpedicion = new TarjetaZona("EXPEDICIÓN", enColumnas(columnasRuta), true);
        tarjetaReparto = new TarjetaZona("REPARTO", enColumnas(vistaVehiculos), false);
        tarjetaBitacora = new TarjetaZona("REGISTRO DEL SISTEMA", crearBitacora(), false);
        tarjetaEntregados = new TarjetaZona("ENTREGADOS", fichasEntregadas, false);
        tarjetaDevueltos = new TarjetaZona("DEVUELTOS", fichasDevueltas, false);
        tarjetaEstadisticas = new TarjetaZona("ESTADÍSTICAS", vistaEstadisticas, false);

        crearBotones();
        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);
        acomodarEnPantalla();
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        refrescar();
        new Timer(150, evento -> refrescar()).start();
    }

    private void crearBotones() {
        botonIniciar = new BotonControl("INICIAR", TemaVisual.ROSA_FUERTE, () -> {
            control.iniciar();
            refrescar();
        });
        botonPausar = new BotonControl("PAUSAR", TemaVisual.LILA, () -> {
            control.pausar();
            refrescar();
        });
        botonReanudar = new BotonControl("REANUDAR", TemaVisual.ROSA_FUERTE, () -> {
            control.reanudar();
            refrescar();
        });
        botonDetener = new BotonControl("DETENER", TemaVisual.VINO, () -> {
            control.detener();
            refrescar();
        });
        botonReiniciar = new BotonControl("REINICIAR", TemaVisual.ROSA_FUERTE, () -> {
            control.reiniciar();
            areaBitacora.setText("");
            refrescar();
        });
    }

    private JPanel crearEncabezado() {
        JLabel titulo = crearEtiqueta("CENTRO LOGÍSTICO", TemaVisual.CIRUELA);
        titulo.setFont(TemaVisual.FUENTE_TITULO);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 3));
        leyenda.setOpaque(false);
        for (NivelPrioridad nivel : NivelPrioridad.values()) {
            JPanel muestra = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            muestra.setOpaque(false);
            muestra.add(crearEtiqueta("●", TemaVisual.colorPrioridad(nivel)));
            muestra.add(crearEtiqueta(nivel.toString(), TemaVisual.CIRUELA));
            leyenda.add(muestra);
        }

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(titulo, BorderLayout.WEST);
        arriba.add(leyenda, BorderLayout.EAST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botones.setOpaque(false);
        botones.add(botonIniciar);
        botones.add(botonPausar);
        botones.add(botonReanudar);
        botones.add(botonDetener);
        botones.add(botonReiniciar);
        botones.add(new BotonControl("ESTADÍSTICAS", TemaVisual.ROSA_FUERTE, () -> {
            tarjetaEstadisticas.setVisible(!tarjetaEstadisticas.isVisible());
            revalidate();
        }));

        JComboBox<FrecuenciaArribo> listaFrecuencia = new JComboBox<>(FrecuenciaArribo.values());
        listaFrecuencia.setFont(TemaVisual.FUENTE_NORMAL);
        listaFrecuencia.setSelectedItem(control.getFrecuencia());
        listaFrecuencia.addActionListener(evento
                -> control.setFrecuencia((FrecuenciaArribo) listaFrecuencia.getSelectedItem()));

        campoBuscar.setFont(TemaVisual.FUENTE_NORMAL);
        campoBuscar.setToolTipText("Escribe un código como PKG-012 y presiona Enter");
        campoBuscar.addActionListener(evento -> buscarPaquete());

        JPanel opciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        opciones.setOpaque(false);
        opciones.add(crearEtiqueta("Llegada:", TemaVisual.CIRUELA));
        opciones.add(listaFrecuencia);
        opciones.add(crearEtiqueta("Buscar:", TemaVisual.CIRUELA));
        opciones.add(campoBuscar);

        JPanel encabezado = new JPanel(new BorderLayout(10, 3));
        encabezado.setBackground(TemaVisual.ROSA_ENCABEZADO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(4, 12, 7, 8));
        encabezado.add(arriba, BorderLayout.NORTH);
        encabezado.add(botones, BorderLayout.WEST);
        encabezado.add(opciones, BorderLayout.EAST);
        return encabezado;
    }

    private JScrollPane crearBitacora() {
        areaBitacora.setEditable(false);
        areaBitacora.setLineWrap(true);
        areaBitacora.setWrapStyleWord(true);
        areaBitacora.setFont(TemaVisual.FUENTE_BITACORA);
        areaBitacora.setForeground(TemaVisual.CIRUELA);
        JScrollPane deslizable = new JScrollPane(areaBitacora);
        deslizable.setBorder(BorderFactory.createEmptyBorder());
        deslizable.setPreferredSize(new Dimension(100, 60));
        return deslizable;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setBackground(TemaVisual.ROSA_PALIDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JPanel filaZonas = crearFila();
        ponerTarjeta(filaZonas, tarjetaRecepcion, 0.9);
        ponerTarjeta(filaZonas, tarjetaAlmacen, 1.1);
        ponerTarjeta(filaZonas, tarjetaClasificacion, 1.2);
        ponerTarjeta(filaZonas, tarjetaEmpaquetado, 1.4);

        JPanel filaExpedicion = crearFila();
        ponerTarjeta(filaExpedicion, tarjetaExpedicion, 1);

        JPanel filaReparto = crearFila();
        ponerTarjeta(filaReparto, tarjetaReparto, 1);

        JPanel filaResumen = crearFila();
        ponerTarjeta(filaResumen, tarjetaBitacora, 1.7);
        ponerTarjeta(filaResumen, tarjetaEntregados, 0.8);
        ponerTarjeta(filaResumen, tarjetaDevueltos, 0.6);
        ponerTarjeta(filaResumen, tarjetaEstadisticas, 1.3);

        ponerFila(contenido, filaZonas, 0, 1);
        ponerFila(contenido, filaExpedicion, 1, 0.6);
        ponerFila(contenido, filaReparto, 2, 0.6);
        ponerFila(contenido, filaResumen, 3, 1.4);
        return contenido;
    }

    private JPanel crearFila() {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        return fila;
    }

    private void ponerTarjeta(JPanel fila, TarjetaZona tarjeta, double ancho) {
        Dimension medida = new Dimension(100, tarjeta.getPreferredSize().height);
        tarjeta.setPreferredSize(medida);
        tarjeta.setMinimumSize(medida);
        GridBagConstraints reglas = new GridBagConstraints();
        reglas.fill = GridBagConstraints.BOTH;
        reglas.insets = new Insets(4, 4, 4, 4);
        reglas.weightx = ancho;
        reglas.weighty = 1;
        fila.add(tarjeta, reglas);
    }

    private void ponerFila(JPanel contenido, JPanel fila, int posicion, double alto) {
        GridBagConstraints reglas = new GridBagConstraints();
        reglas.fill = GridBagConstraints.BOTH;
        reglas.gridy = posicion;
        reglas.weightx = 1;
        reglas.weighty = alto;
        contenido.add(fila, reglas);
    }

    private JPanel unoSobreOtro(Component arriba, Component abajo) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setOpaque(false);
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(abajo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel enColumnas(JPanel[] columnas) {
        JPanel panel = new JPanel(new GridLayout(1, columnas.length, 16, 0));
        panel.setOpaque(false);
        for (JPanel columna : columnas) {
            panel.add(columna);
        }
        return panel;
    }

    private JLabel crearEtiqueta(String texto, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TemaVisual.FUENTE_NORMAL);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    private void acomodarEnPantalla() {
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1320, pantalla.width), Math.min(900, pantalla.height));
        setMinimumSize(new Dimension(Math.min(1200, pantalla.width), Math.min(720, pantalla.height)));
        setLocationRelativeTo(null);
    }

    private String textoClasificador(PaqueteEnvio paquete) {
        return paquete.getCodigoCorto() + " (" + paquete.getCiudadDestino() + ")";
    }

    private String textoEmpaquetador(PaqueteEnvio paquete) {
        return String.format("%s %s (%.1f kg, %d s)", paquete.getCodigoCorto(), paquete.getFaseActual(),
                paquete.getPesoKg(), HiloEmpaquetador.segundosSegunPeso(paquete.getPesoKg()));
    }

    private void buscarPaquete() {
        String numeros = campoBuscar.getText().replaceAll("[^0-9]", "");
        PaqueteEnvio hallado = null;
        if (!numeros.isEmpty() && numeros.length() < 9) {
            hallado = control.getMonitor().localizarPaquete(Integer.parseInt(numeros));
        }
        if (hallado != null) {
            verPaquete(hallado);
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró ese paquete. Escribe un código como PKG-012.",
                    "Buscar paquete", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void verPaquete(PaqueteEnvio paquete) {
        JTextArea datos = new JTextArea(fichaCompleta(paquete));
        datos.setFont(TemaVisual.FUENTE_BITACORA);
        datos.setEditable(false);
        datos.setOpaque(false);
        JOptionPane.showMessageDialog(this, datos, "Paquete " + paquete.getCodigoGuia(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private String fichaCompleta(PaqueteEnvio paquete) {
        synchronized (control.getMonitor()) {
            String ruta = "Sin asignar";
            if (paquete.getRutaAsignada() > 0) {
                ruta = "R0" + paquete.getRutaAsignada();
            }
            return "Código:     " + paquete.getCodigoGuia()
                    + "\nCliente:    " + paquete.getDestinatario()
                    + "\nDirección:  " + paquete.getDomicilio()
                    + "\nCiudad:     " + paquete.getCiudadDestino()
                    + "\nPeso:       " + paquete.getPesoKg() + " kg"
                    + "\nPrioridad:  " + paquete.getUrgencia()
                    + "\nEstado:     " + paquete.getFaseActual()
                    + "\nRuta:       " + ruta
                    + "\nIntentos:   " + paquete.getVisitasFallidas();
        }
    }

    private void refrescar() {
        MonitorLogistico monitor = control.getMonitor();
        synchronized (monitor) {
            refrescarZonas(monitor);
            refrescarPersonal(monitor);
        }
        refrescarBitacora(monitor);
        refrescarBotones();
    }

    private void refrescarZonas(MonitorLogistico monitor) {
        tarjetaRecepcion.mostrarOcupacion(monitor.getZonaRecepcion());
        tarjetaAlmacen.mostrarOcupacion(monitor.getZonaAlmacen());
        tarjetaClasificacion.mostrarOcupacion(monitor.getZonaClasificacion());
        tarjetaEmpaquetado.mostrarOcupacion(monitor.getZonaEmpaquetado());
        tarjetaExpedicion.mostrarOcupacion(monitor.getZonaExpedicion());
        tarjetaReparto.escribirDato(monitor.getZonaReparto().cantidadActual() + " paquetes en reparto");
        tarjetaEntregados.escribirDato("" + monitor.getZonaEntregados().cantidadActual());
        tarjetaDevueltos.escribirDato("" + monitor.getZonaDevueltos().cantidadActual());

        fichasRecepcion.mostrar(monitor.getZonaRecepcion().getPaquetesEnZona());
        fichasAlmacen.mostrar(monitor.getZonaAlmacen().getPaquetesEnZona());
        fichasClasificadas.mostrar(monitor.getZonaClasificacion().getPaquetesEnZona(),
                paquete -> paquete.getFaseActual() == FaseEnvio.CLASIFICADO);
        fichasEmpaquetadas.mostrar(monitor.getZonaEmpaquetado().getPaquetesEnZona(),
                paquete -> paquete.getFaseActual() == FaseEnvio.EMPAQUETADO);
        for (int i = 0; i < fichasPorRuta.length; i++) {
            int ruta = i + 1;
            fichasPorRuta[i].mostrar(monitor.getZonaExpedicion().getPaquetesEnZona(),
                    paquete -> paquete.getRutaAsignada() == ruta);
        }
        fichasEntregadas.mostrarAlReves(monitor.getZonaEntregados().getPaquetesEnZona());
        fichasDevueltas.mostrarAlReves(monitor.getZonaDevueltos().getPaquetesEnZona());
    }

    private void refrescarPersonal(MonitorLogistico monitor) {
        HiloRepartidor[] repartidores = control.getRepartidores();
        vistaClasificadores.actualizar(control.getClasificadores());
        vistaEmpaquetadores.actualizar(control.getEmpaquetadores());
        for (int i = 0; i < vistaVehiculos.length; i++) {
            vistaVehiculos[i].actualizar(repartidores[i]);
        }
        vistaEstadisticas.actualizar(monitor, repartidores);
    }

    private void refrescarBitacora(MonitorLogistico monitor) {
        String lineasNuevas = monitor.getBitacora().sacarLineasNuevas();
        if (!lineasNuevas.isEmpty()) {
            areaBitacora.append(lineasNuevas);
            areaBitacora.setCaretPosition(areaBitacora.getDocument().getLength());
        }
    }

    private void refrescarBotones() {
        Momento momento = control.getMomentoActual();
        botonIniciar.setEnabled(momento == Momento.SIN_INICIAR);
        botonPausar.setEnabled(momento == Momento.ACTIVA);
        botonReanudar.setEnabled(momento == Momento.PAUSADA);
        botonDetener.setEnabled(momento == Momento.ACTIVA || momento == Momento.PAUSADA);
        botonReiniciar.setEnabled(momento != Momento.SIN_INICIAR);
    }
}