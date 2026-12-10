package com.mycompany.loteria_equipo3;
import Comunicacion.ComunicacionPartida;
import Dominio.IDominio;
import Griton.Griton;
import MVC_JugarPartida.ControlPartida;
import MVC_JugarPartida.ModeloPartida;
import MVC_JugarPartida.VistaPartida;
import java.awt.*;
import java.util.List;
import javax.swing.SwingUtilities;

/** Demostración local. Para jugar por TCP, ejecutar Ensamblador.Main. */
public class Loteria_Equipo3 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                iniciar();
            }
        });
    }

    private static void iniciar() {
        List<IDominio.Participante> participantes = List.of(new IDominio.Participante(1, "Ana"),
                new IDominio.Participante(2, "Beto"));
        ModeloPartida[] modelos = new ModeloPartida[2];
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        for (int i = 0; i < participantes.size(); i++) {
            int otro = 1 - i;
            ComunicacionPartida enlace = new ComunicacionPartida() {
                @Override
                public void publicar(DTOS.PartidaDTO estado) {
                    modelos[otro].actualizar(estado);
                }
            };
            var participante = participantes.get(i);
            boolean esAnfitrion = i == 0;
            IDominio dominio = IDominio.crear(participantes, esAnfitrion);
            ModeloPartida modelo = new ModeloPartida(dominio, enlace, participante.id());
            modelos[i] = modelo;
            if (esAnfitrion) {
                enlace.conectarGriton(new Griton(dominio, modelo));
            }
            VistaPartida vista = new VistaPartida(new ControlPartida(modelo), participante.nombre(), esAnfitrion);
            modelo.attach(vista);
            modelo.notificar();
            int x = pantalla.width >= 1380 ? i * 680 + 10 : 30 + i * 55;
            vista.setLocation(x, 20 + (pantalla.width >= 1380 ? 0 : i * 25));
            vista.setVisible(true);
        }
        modelos[0].prepararEnRed();
        modelos[0].iniciarGriton();
    }
}
