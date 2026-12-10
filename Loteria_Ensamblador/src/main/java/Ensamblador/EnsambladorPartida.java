package Ensamblador;

import Comunicacion.*;
import Dominio.IDominio;
import Griton.Griton;
import Griton.IGriton;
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
        IDominio dominio = IDominio.crear(List.of(new IDominio.Participante(1, "Ana"),
                new IDominio.Participante(2, "Beto")), id == 1);
        abrir(dominio, 1, new ComunicacionPartida(red.getMensajeria()));
    }

    void abrir(IDominio dominio, int idAnfitrion, ComunicacionPartida enlace) {
        abrir(dominio, idAnfitrion, enlace, null, null);
    }

    /**
     * Integración CU4 → CU5: abre Jugar usando el gritón que ya creó el CU4.
     * El modelo de Iniciar partida es quien lo inicia; Jugar solo lo recibe ya conectado.
     */
    void abrir(IDominio dominio, int idAnfitrion, ComunicacionPartida enlace,
            IGriton gritonCU4, ReceptorCartaDiferido receptorCU4) {
        int id = red.getIdLocal();
        ModeloPartida modelo = gritonCU4 == null
                ? conectarModelo(dominio, enlace, id, idAnfitrion)
                : conectarModelo(dominio, enlace, id, idAnfitrion, gritonCU4, receptorCU4);

        ControlPartida control = new ControlPartida(modelo);
        VistaPartida vista = new VistaPartida(control, modelo.getNombreLocal(), id == idAnfitrion, true, modelo.getAvatarLocal());

        try {
            modelo.attach(vista);
            vista.setLocationByPlatform(true);
            modelo.notificar();
            enlace.preparar(id, idAnfitrion);
            vista.setVisible(true);
        } catch (RuntimeException e) {
            enlace.cerrar();
            modelo.detach(vista);
            vista.dispose();
            throw e;
        }
        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                enlace.cerrar();
                new Thread(red::close, "cierre-red").start();
            }
        });
    }

    static ModeloPartida conectarModelo(IDominio dominio, ComunicacionPartida enlace, int id) {
        return conectarModelo(dominio, enlace, id, 1);
    }

    static ModeloPartida conectarModelo(IDominio dominio, ComunicacionPartida enlace, int id, int idAnfitrion,
            IGriton griton, ReceptorCartaDiferido receptor) {
        ModeloPartida modelo = new ModeloPartida(dominio, enlace, id);
        modelo.prepararEnRed();
        if (id == idAnfitrion) {
            receptor.conectar(modelo);
            griton.cambiarIntervalo(modelo.getIntervalo());
            enlace.conectarGriton(griton);
        }
        return modelo;
    }

    static ModeloPartida conectarModelo(IDominio dominio, ComunicacionPartida enlace, int id, int idAnfitrion) {
        ModeloPartida modelo = new ModeloPartida(dominio, enlace, id);
        modelo.prepararEnRed();
        if (id == idAnfitrion) {
            Griton griton = new Griton(dominio, modelo);
            griton.cambiarIntervalo(modelo.getIntervalo());
            enlace.conectarGriton(griton);
        }
        return modelo;
    }
}
