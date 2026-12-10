/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ensamblador;

import Comunicacion.ComunicacionIniciarPartida;
import Comunicacion.ComunicacionPartida;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import DTOS.CartaDTO;
import Dominio.IDominio;
import Griton.Griton;
import Griton.IGriton;
import MVC_IniciarPartida.ControlIniciarPartida;
import MVC_IniciarPartida.ModeloIniciarPartida;
import MVC_IniciarPartida.VistaIniciarPartida;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author josma
 */
public class EnsambladorIniciarPartida {
    private final EnsambladorRed red;
    private final int totalJugadores;
    private IGriton griton;

    public EnsambladorIniciarPartida(EnsambladorRed red, int totalJugadores) {
        if (totalJugadores < 2 || totalJugadores > 4) {
            throw new IllegalArgumentException("La partida es de 2 a 4 jugadores.");
        }
        this.red = red;
        this.totalJugadores = totalJugadores;
    }

    public VistaIniciarPartida abrir() {
        final int id = red.getIdLocal();
        final boolean anfitrion = id == 1;

        List<IDominio.Participante> participantes = new ArrayList<>();
        for (int i = 1; i <= totalJugadores; i++) {
            participantes.add(new IDominio.Participante(i, "Jugador " + i));
        }
        IDominio dominio = IDominio.crearParaSeleccion(participantes, anfitrion);

        if (anfitrion) {
            // La conexión del gritón con la pantalla de Jugar  la hace ese caso de uso
            // aquí solo dejamos constancia de cada carta en la consola
            griton = new Griton(dominio, () -> {
                CartaDTO carta = dominio.getEstado().getCartaActual();
                System.out.println("Gritón: " + (carta == null ? "sin carta" : carta.getId() + " " + carta.getNombre()));
            });
        }

        ComunicacionIniciarPartida comunicacion = new ComunicacionIniciarPartida(red.getMensajeria());
        ModeloIniciarPartida modelo = new ModeloIniciarPartida(dominio, comunicacion, id, anfitrion, griton);
        ControlIniciarPartida control = new ControlIniciarPartida(modelo);
        VistaIniciarPartida vista = new VistaIniciarPartida(control, "Jugador " + id + (anfitrion ? " (anfitrión)" : ""));
        modelo.attach(vista);

        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                // Deja de escuchar a Mensajería (detach está en IMensajeria)
                red.getMensajeria().detach(comunicacion);
                if (griton != null) {
                    griton.detener();
                }
                new Thread(red::close, "cierre-red").start();
            }
        });
        vista.setLocation(20 + (id - 1) * 60, 20 + (id - 1) * 60);
        vista.setVisible(true);
        return vista;
    }

    //Lo que hace el caso de uso anterior para arrancar el CU4 en todos los pares
    public void iniciarSeleccion() {
        red.getMensajeria().enviar();
    }

    // -------------------------------------------------------------------------
    // Integración CU1 → CU2 → CU3 → CU4 → CU5
    // -------------------------------------------------------------------------

    /**
     * Abre el CU4 con el dominio de la partida real (el que viene del registro, unirse y
     * sala de espera). Cuando todos tienen tarjeta, cierra esta pantalla y abre Jugar con el
     * mismo dominio y el mismo gritón; después el modelo del CU4 baraja e inicia al gritón,
     * como indica su diagrama de secuencia.
     *
     * Quien llama (el CU3) debe enviar después el found message con {@code mensajeria.enviar()}.
     */
    public static VistaIniciarPartida abrirEnPartida(EnsambladorRed red, IDominio dominio, int idAnfitrion) {
        final int id = red.getIdLocal();
        final boolean anfitrion = id == idAnfitrion;

        // Un solo gritón para toda la partida: lo inicia el CU4 y lo usa Jugar.
        ReceptorCartaDiferido receptor = new ReceptorCartaDiferido();
        IGriton griton = anfitrion ? new Griton(dominio, receptor) : null;

        ComunicacionIniciarPartida comunicacion = new ComunicacionIniciarPartida(red.getMensajeria());
        ModeloIniciarPartida modelo = new ModeloIniciarPartida(dominio, comunicacion, id, anfitrion, griton);
        ControlIniciarPartida control = new ControlIniciarPartida(modelo);
        String nombre = nombreLocal(dominio, id);
        VistaIniciarPartida vista = new VistaIniciarPartida(control, nombre + (anfitrion ? " (anfitrión)" : ""));
        modelo.attach(vista);

        final boolean[] jugando = {false};
        // Observa al modelo: cuando todos tienen tarjeta pasa a Jugar. Se notifica antes de que el
        // modelo inicie al gritón, así las cartas ya encuentran abierta la pantalla de Jugar.
        modelo.attach(consulta -> {
            if (jugando[0] || !modelo.isListoParaIniciar()) {
                return;
            }
            jugando[0] = true;
            modelo.detach(vista);
            red.getMensajeria().detach(comunicacion);
            vista.dispose();
            new EnsambladorPartida(red).abrir(dominio, idAnfitrion, enlaceJugar(red), griton, receptor);
        });

        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (jugando[0]) {
                    return;
                }
                // El jugador cerró la ventana sin terminar la selección.
                red.getMensajeria().detach(comunicacion);
                if (griton != null) {
                    griton.detener();
                }
                new Thread(red::close, "cierre-red").start();
            }
        });
        vista.setLocationByPlatform(true);
        vista.setVisible(true);
        return vista;
    }

    /** Igual que en Unirse: si un jugador abandona, deja de recibir mensajes. */
    private static ComunicacionPartida enlaceJugar(EnsambladorRed red) {
        return new ComunicacionPartida(red.getMensajeria()) {
            @Override
            public void publicar(PartidaDTO estado) {
                for (JugadorDTO jugador : estado.getJugadores()) {
                    if (!jugador.isActivo() && jugador.getId() != red.getIdLocal()) {
                        red.getDirectorio().quitar(jugador.getId());
                    }
                }
                super.publicar(estado);
            }
        };
    }

    private static String nombreLocal(IDominio dominio, int id) {
        return dominio.getEstado().getJugadores().stream().filter(j -> j.getId() == id)
                .map(JugadorDTO::getNombre).findFirst().orElse("Jugador " + id);
    }
}
