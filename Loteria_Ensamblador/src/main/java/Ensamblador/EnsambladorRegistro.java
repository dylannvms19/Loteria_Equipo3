package Ensamblador;

import Dominio.IDominio;
import MVCRegistrarJugador.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class EnsambladorRegistro {
    public static void abrir(EnsambladorRed red) {
        try {
            var dominio = IDominio.paraRegistro(red.getIdLocal());
            var registro = new ModeloRegistro(dominio, red.getMensajeria());
            var puente = new PuenteDemo(red, dominio, registro);
            class Sesion extends WindowAdapter {
                VistaRegistro vista;
                boolean jugando;

                void continuar() {
                    if (jugando) return;
                    jugando = true;
                    EnsambladorUnirse.abrirDesdeRegistro(red, dominio, registro);
                    vista.dispose();
                }

                @Override public void windowClosed(WindowEvent e) {
                    puente.cerrar();
                    registro.cerrar();
                    red.getMensajeria().detach(registro);
                    if (!jugando) new Thread(red::close, "cierre-registro").start();
                }
            }
            var sesion = new Sesion();
            sesion.vista = new VistaRegistro(new ControlRegistro(registro, sesion::continuar));
            sesion.vista.addWindowListener(sesion);
            registro.attach(sesion.vista);
            red.getMensajeria().attach(registro);
            sesion.vista.update(registro);
            sesion.vista.setVisible(true);
        } catch (RuntimeException e) {
            red.close();
            throw e;
        }
    }
}
