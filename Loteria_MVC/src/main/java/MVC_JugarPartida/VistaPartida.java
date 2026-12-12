/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_JugarPartida;

import DTOS.JugadorDTO.Premio;
import MVC_JugarPartida.ControlPartida;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Muestra la partida de un jugador y delega sus acciones en el control.
 * @author ori
 */
public class VistaPartida extends JFrame implements IVista {

    private ControlPartida control;
    private PanelTablero panelTablero;
    private PanelCartaActual panelCartaActual = new PanelCartaActual();
    private PanelBonche panelBonche = new PanelBonche();
    private PanelJugadores panelJugadores = new PanelJugadores();
    private PanelMarcador panelMarcador = new PanelMarcador();
    private JButton btnChorro = new JButton("Chorro");
    private JButton btnCuatroEsquinas = new JButton("<html><center>Cuatro<br>esquinas</center></html>");
    private JButton btnCentro = new JButton("Centro");
    private JButton btnBuenas = new JButton("¡Buenas!");
    private JButton btnAbandonar = new JButton("Abandonar");
    private boolean enRed;
    private boolean puedeCerrar;

    public VistaPartida(ControlPartida control, String nombre, boolean anfitrion) {
        this(control, nombre, anfitrion, false);
    }

    public VistaPartida(ControlPartida control, String nombre, boolean anfitrion, boolean enRed) {
        this(control, nombre, anfitrion, enRed, null);
    }

    public VistaPartida(ControlPartida control, String nombre, boolean anfitrion, boolean enRed, String avatar) {
        this.enRed = enRed;
        this.control = control;
        panelTablero = new PanelTablero(this);
        setTitle("La Lotería — " + nombre);
        setDefaultCloseOperation(enRed ? JFrame.DO_NOTHING_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.setBackground(new Color(245, 230, 197));
        JLabel titulo = new JLabel("LA LOTERÍA  |  " + nombre);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(158, 48, 48));
        JPanel encabezado = new JPanel(new FlowLayout(FlowLayout.LEFT));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(presentacion.AvatarVista.etiqueta(avatar));
        contenido.add(encabezado, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(panelTablero, BorderLayout.CENTER);
        JPanel derecha = new JPanel(new BorderLayout(4, 4));
        derecha.add(panelCartaActual, BorderLayout.NORTH);
        derecha.add(panelBonche, BorderLayout.CENTER);
        centro.add(derecha, BorderLayout.EAST);
        JPanel acciones = new JPanel(new GridLayout(1, 5, 4, 4));
        acciones.add(btnChorro);
        acciones.add(btnCuatroEsquinas);
        acciones.add(btnCentro);
        acciones.add(btnBuenas);
        acciones.add(btnAbandonar);
        centro.add(acciones, BorderLayout.SOUTH);
        contenido.add(centro, BorderLayout.CENTER);
        JPanel inferior = new JPanel(new BorderLayout());
        inferior.add(panelMarcador, BorderLayout.NORTH);
        inferior.add(panelJugadores, BorderLayout.CENTER);
        contenido.add(inferior, BorderLayout.SOUTH);
        setContentPane(contenido);
        conectarAcciones();
        pack();
        setMinimumSize(new Dimension(660, 690));
    }

    private void conectarAcciones() {
        btnChorro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reclamarPremio(Premio.CHORRO);
            }
        });
        btnCuatroEsquinas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reclamarPremio(Premio.CUATRO_ESQUINAS);
            }
        });
        btnCentro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reclamarPremio(Premio.CENTRO);
            }
        });
        btnBuenas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reclamarPremio(Premio.BUENAS);
            }
        });
        btnAbandonar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abandonarPartida();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                abandonarPartida();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                control.cerrarVista(VistaPartida.this);
            }
        });
    }

    public void jalarCarta() {
        control.jalarCarta();
    }

    public void marcarCasilla(int posicion) {
        control.marcarCasilla(posicion);
    }

    public void reclamarPremio(Premio metodo) {
        control.reclamarPremio(metodo);
    }

    public void abandonarPartida() {
        control.abandonarPartida();
        if (!enRed || puedeCerrar) {
            dispose();
        }
    }

    @Override
    public void update(IModelo modelo) {
        panelTablero.mostrarTablero(modelo.getCartasTabla(), modelo.getCasillasMarcadas());
        panelCartaActual.mostrarCarta(modelo.getCartaActual());
        panelBonche.mostrarCartas(modelo.getCartasGritadas());
        if (modelo.isFinalizada()) {
            panelJugadores.mostrarPosiciones(modelo.getPosiciones());
        } else {
            panelJugadores.mostrarJugadores(modelo.getJugadores());
        }
        panelMarcador.mostrarPuntaje(modelo.getPuntaje());
        panelMarcador.mostrarAviso(modelo.getAviso());
        puedeCerrar = modelo.isFinalizada() || !modelo.isIniciada();
        ajustarControles(modelo);
        if (enRed && !modelo.isJugadorActivo()) {
            dispose();
        }
    }

    private void ajustarControles(IModelo modelo) {
        boolean finalizada = modelo.isFinalizada() || !modelo.isIniciada();
        var ajustes = modelo.getConfiguracion();
        panelTablero.habilitar(!finalizada);
        btnChorro.setEnabled(!finalizada && ajustes.permite(Premio.CHORRO));
        btnCuatroEsquinas.setEnabled(!finalizada && ajustes.permite(Premio.CUATRO_ESQUINAS));
        btnCentro.setEnabled(!finalizada && ajustes.permite(Premio.CENTRO));
        btnBuenas.setEnabled(!finalizada && ajustes.permite(Premio.BUENAS));
    }
}
