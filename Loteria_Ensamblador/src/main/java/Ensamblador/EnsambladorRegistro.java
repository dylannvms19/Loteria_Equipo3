package Ensamblador;

import Dominio.IDominio;
import MVCRegistrarJugador.*;
import DTOS.EstadoRegistro;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class EnsambladorRegistro {

    public static void abrir(EnsambladorRed red) {
        try {
            var dominio = IDominio.paraRegistro(red.getIdLocal());
            var registro = new ModeloRegistro(dominio, red.getMensajeria());
            var puente = new PuenteDemo(red, dominio, registro);
            var control = new ControlRegistro(registro);
            IVistaRegistro prepararSala = new IVistaRegistro() {
                @Override
                public void update(IModeloRegistro consulta) {
                    if (consulta.getEstado() == EstadoRegistro.DISPONIBLE
                            || consulta.getEstado() == EstadoRegistro.PUBLICADA) {
                        control.conectarUnirse(EnsambladorUnirse.prepararDesdeRegistro(red, dominio, registro));
                        registro.detach(this);
                    }
                }
            };
            registro.attach(prepararSala);
            var vista = new VistaRegistro(control);
            vista.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    puente.cerrar();
                    registro.detach(prepararSala);
                    registro.cerrar();
                    red.getMensajeria().detach(registro);
                    if (!control.estaContinuando()) {
                        new Thread(red::close, "cierre-registro").start();
                    }
                }
            });
            registro.attach(vista);
            red.getMensajeria().attach(registro);
            control.iniciar(vista);
        } catch (RuntimeException e) {
            red.close();
            throw e;
        }
    }
}
