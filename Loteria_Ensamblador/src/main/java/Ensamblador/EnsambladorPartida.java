package Ensamblador;

import Comunicacion.*;
import Dominio.IDominio;
import Griton.Griton;
import MVC_JugarPartida.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Cada proceso tiene su dominio, modelo, control y la vista de SU jugador.
 */
public class EnsambladorPartida {

    private final EnsambladorRed red;

    public EnsambladorPartida(EnsambladorRed red) {
        this.red = red;
    }

    public void abrir() {
        final int id = red.getIdLocal();
        // En esta demo el par representa al jugador con el mismo id.
        IDominio dominio = IDominio.crear(List.of(new IDominio.Participante(1, "Jugador 1"),
                new IDominio.Participante(2, "Jugador 2")), id == 1);
        ComunicacionPartida enlace = new ComunicacionPartida(red.getMensajeria());
        ModeloPartida modelo = conectarModelo(dominio, enlace, id);

        ControlPartida control = new ControlPartida(modelo);
        VistaPartida vista = new VistaPartida(control, "Jugador " + id, id == 1, true);

        modelo.attach(vista);
        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                enlace.cerrar();
                new Thread(red::close, "cierre-red").start();
            }
        });
        vista.setLocation(20 + (id - 1) * 680, 20);
        modelo.notificar();
        vista.setVisible(true);
        enlace.preparar(id);
    }

    static ModeloPartida conectarModelo(IDominio dominio, ComunicacionPartida enlace, int id) {
        ModeloPartida modelo = new ModeloPartida(dominio, enlace, id);
        modelo.prepararEnRed();
        if (id == 1) {
            enlace.conectarGriton(new Griton(dominio, modelo));
        }
        return modelo;
    }
}
