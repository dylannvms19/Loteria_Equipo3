/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import Comunicacion.ComunicacionIniciarPartida;
import DTOS.ConfiguracionPartida;
import Dominio.IDominio;
import java.util.List;
import MVC_JugarPartida.ControlPartida;
import Mensajeria.IMensajeria;

/**
 * Control coordina lo que pasa en la vista y se lo manda al modelo 
 * @author josma
 */
public class ControlIniciarPartida {
    private final ModeloIniciarPartida modelo;

    public ControlIniciarPartida(ModeloIniciarPartida modelo) {
        this.modelo = modelo;
    }

    private VistaIniciarPartida vista;
    private IMensajeria mensajeria;
    private ComunicacionIniciarPartida comunicacion;
    private ControlPartida controlPartida;
    private IDominio dominio;
    private List<IDominio.Participante> participantes;
    private int idAnfitrion;
    private ConfiguracionPartida ajustes;

    public void conectarParticipantes(IDominio dominio, List<IDominio.Participante> participantes,
            int idAnfitrion, ConfiguracionPartida ajustes) {
        this.dominio = dominio;
        this.participantes = participantes;
        this.idAnfitrion = idAnfitrion;
        this.ajustes = ajustes;
    }

    public void conectarJuego(ControlPartida controlPartida) {
        this.controlPartida = controlPartida;
    }

    private boolean jugando;

    public void conectarSeleccion(VistaIniciarPartida vista, IMensajeria mensajeria,
            ComunicacionIniciarPartida comunicacion) {
        this.vista = vista;
        this.mensajeria = mensajeria;
        this.comunicacion = comunicacion;
        modelo.attach(consulta -> revisarSeleccion());
    }

    public VistaIniciarPartida iniciar() {
        if (participantes != null) dominio.prepararJugadores(participantes, idAnfitrion, ajustes);
        vista.setLocationByPlatform(true);
        vista.setVisible(true);
        mensajeria.enviar();
        return vista;
    }

    public void cerrar() {
        modelo.detach(vista);
        mensajeria.detach(comunicacion);
        vista.dispose();
    }

    public boolean estaJugando() {
        return jugando;
    }

    private void revisarSeleccion() {
        if (!jugando && controlPartida != null && modelo.isListoParaIniciar()) {
            jugando = true;
            cerrar();
            controlPartida.iniciar();
        }
    }

    public void apartarTarjeta(int idTarjeta) {
        modelo.apartarTarjeta(idTarjeta);
    }

    public void cerrarVista(IVistaIniciarPartida vista) {
        modelo.detach(vista);
    }
}
