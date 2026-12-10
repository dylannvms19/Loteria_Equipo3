/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import DTOS.JugadorDTO;
import DTOS.TarjetaDTO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.*;

/**
 *
 * @author josma
 */
public class VistaIniciarPartida extends JFrame implements IVistaIniciarPartida {

    private final ControlIniciarPartida control;
    private final PanelTarjeta panelTarjeta = new PanelTarjeta();
    private final PanelJugadoresIniciar panelJugadores = new PanelJugadoresIniciar();
    private final BotonFlecha btnAnterior = new BotonFlecha(false, "Tarjeta anterior");
    private final BotonFlecha btnSiguiente = new BotonFlecha(true, "Tarjeta siguiente");
    private final BotonListo btnListo = new BotonListo();
    private final JLabel lblTitulo = new JLabel("Seleccione una tarjeta", SwingConstants.CENTER);
    private final JLabel lblNumero = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblAviso = new JLabel(" ", SwingConstants.CENTER);

    // que tarjeta se esta viendo 
    private List<TarjetaDTO> tarjetas = new ArrayList<>();
    private int indice;
    private TarjetaDTO seleccionada;
    private boolean habilitada;
    private int listos;
    private int total = 1;

    public VistaIniciarPartida(ControlIniciarPartida control, String nombreJugador) {
        this.control = control;
        setTitle("La Lotería — Seleccionar tarjeta — " + nombreJugador);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        construir();
        conectarAcciones();
        pack();
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
    }

    private void construir() {
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Estilo.FONDO);
        contenido.add(new PanelEncabezado(), BorderLayout.NORTH);

        // ---- Izquierda: selección de tarjeta ----
        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        lblTitulo.setFont(Estilo.TITULO);
        lblTitulo.setForeground(Estilo.TEXTO);
        lblNumero.setFont(Estilo.NORMAL);
        lblNumero.setForeground(Estilo.TEXTO_SUAVE);
        lblAviso.setFont(Estilo.PEQUENA);
        lblAviso.setForeground(Estilo.TEXTO_SUAVE);

        JPanel carrusel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        carrusel.setOpaque(false);
        carrusel.add(btnAnterior);
        carrusel.add(panelTarjeta);
        carrusel.add(btnSiguiente);

        JPanel boton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boton.setOpaque(false);
        boton.add(btnListo);

        izquierda.add(centrado(lblTitulo));
        izquierda.add(Box.createVerticalStrut(6));
        izquierda.add(carrusel);
        izquierda.add(Box.createVerticalStrut(4));
        izquierda.add(centrado(lblNumero));
        izquierda.add(Box.createVerticalStrut(8));
        izquierda.add(boton);
        izquierda.add(Box.createVerticalStrut(4));
        izquierda.add(centrado(lblAviso));

        // ---- Derecha: jugadores ----
        JPanel derecha = new JPanel(new BorderLayout(0, 14));
        derecha.setOpaque(false);
        derecha.setBorder(BorderFactory.createEmptyBorder(6, 24, 0, 10));
        JLabel lblJugadores = new JLabel("Jugadores", SwingConstants.CENTER);
        lblJugadores.setFont(Estilo.TITULO);
        lblJugadores.setForeground(Estilo.TEXTO);
        derecha.add(lblJugadores, BorderLayout.NORTH);
        derecha.add(panelJugadores, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(6, 20, 16, 20));
        cuerpo.add(izquierda, BorderLayout.CENTER);
        JPanel divisor = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Estilo.DORADO);
                g.fillRoundRect(getWidth() / 2 - 2, 10, 4, getHeight() - 20, 4, 4);
            }
        };
        divisor.setOpaque(false);
        divisor.setPreferredSize(new Dimension(30, 10));
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setOpaque(false);
        lateral.add(divisor, BorderLayout.WEST);
        lateral.add(derecha, BorderLayout.CENTER);
        cuerpo.add(lateral, BorderLayout.EAST);

        contenido.add(cuerpo, BorderLayout.CENTER);
        setContentPane(contenido);
    }

    private static JComponent centrado(JComponent componente) {
        componente.setAlignmentX(Component.CENTER_ALIGNMENT);
        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height));
        return componente;
    }

    private void conectarAcciones() {
        btnAnterior.addActionListener(e -> mover(-1));
        btnSiguiente.addActionListener(e -> mover(1));
        btnListo.addActionListener(e -> {
            if (!tarjetas.isEmpty()) {
                seleccionarTarjeta(tarjetas.get(indice).getId());
            }
        });
        //Estos son atajos de teclado para poder usar las flechitas 
        //y ya no estar picando los botones
        JComponent raiz = getRootPane();
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "anterior");
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "siguiente");
        raiz.getActionMap().put("anterior", accion(() -> mover(-1)));
        raiz.getActionMap().put("siguiente", accion(() -> mover(1)));
        getRootPane().setDefaultButton(btnListo);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                control.cerrarVista(VistaIniciarPartida.this);
            }
        });
    }

    private static javax.swing.Action accion(Runnable r) {
        return new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    private void mover(int paso) {
        if (seleccionada != null || tarjetas.isEmpty()) {
            return;
        }
        indice = (indice + paso + tarjetas.size()) % tarjetas.size();
        refrescarTarjeta();
    }

    //El jugador escogió la tarjeta que está viendo
    public void seleccionarTarjeta(int idTarjeta) {
        control.apartarTarjeta(idTarjeta);
    }

    @Override
    public void update(IModeloIniciarPartida modelo) {
        seleccionada = modelo.getTarjetaSeleccionada();
        List<JugadorDTO> otros = modelo.getJugadores();
        total = otros.size() + 1;
        listos = (seleccionada != null ? 1 : 0)
                + (int) otros.stream().filter(PanelJugadoresIniciar::listo).count();
        panelJugadores.mostrar(otros);
        lblAviso.setText(modelo.getAviso());
        mostrarTarjetas(modelo.getTarjetas());
        habilitarSeleccion(modelo.isSeleccionHabilitada());
        if (!isVisible()) {
            setVisible(true);
        }
    }

    private void mostrarTarjetas(List<TarjetaDTO> tarjetas) {
        int idActual = this.tarjetas.isEmpty() ? -1 : this.tarjetas.get(indice).getId();
        this.tarjetas = new ArrayList<>(tarjetas);
        indice = 0;
        int buscado = seleccionada != null ? seleccionada.getId() : idActual;
        for (int i = 0; i < this.tarjetas.size(); i++) {
            if (this.tarjetas.get(i).getId() == buscado) {
                indice = i;
            }
        }
        refrescarTarjeta();
    }

    private void habilitarSeleccion(boolean habilitada) {
        this.habilitada = habilitada;
        refrescarTarjeta();
    }

    private void refrescarTarjeta() {
        if (tarjetas.isEmpty()) {
            panelTarjeta.mostrar(null, false);
            lblNumero.setText("Esperando las tarjetas...");
            btnListo.setEnabled(false);
            btnListo.mostrar("Listo", contador());
            btnAnterior.setEnabled(false);
            btnSiguiente.setEnabled(false);
            return;
        }
        TarjetaDTO actual = tarjetas.get(indice);
        boolean propia = seleccionada != null && seleccionada.getId() == actual.getId();
        panelTarjeta.mostrar(actual, propia);
        lblNumero.setText("Tarjeta " + actual.getId() + "  ·  " + (indice + 1) + " de " + tarjetas.size());
        boolean navegable = seleccionada == null;
        btnAnterior.setEnabled(navegable);
        btnSiguiente.setEnabled(navegable);
        if (seleccionada != null) {
            btnListo.setEnabled(false);
            btnListo.mostrar(listos == total ? "¡Todos listos!" : "Esperando...", contador());
        } else if (actual.isOcupada()) {
            btnListo.setEnabled(false);
            btnListo.mostrar("Tarjeta ocupada", contador());
        } else {
            btnListo.setEnabled(habilitada);
            btnListo.mostrar("Listo", contador());
        }
    }

    private String contador() {
        return listos + "/" + total + " jugadores listos";
    }
    
}
