package Mensajeria;

import Directorio.DireccionPar;

import java.io.IOException;
import java.util.List;

/**
 * Solicitudes del juego a Mensajería, sin direcciones ni serialización en MVC.
 */
public interface IMensajeria {

    void enviar(Mensaje mensaje, DestinoLogico destino);

    void attach(IReceptorMensaje receptor);

    void detach(IReceptorMensaje receptor);

    void enviarMensaje(TipoMensaje tipo, String... argumentos);

    List<DireccionPar> registrarEnServidor() throws IOException;

    List<DireccionPar> consultarPares() throws IOException;

    void enviarAJugador(int id, TipoMensaje tipo, String... argumentos);

    int getIdNodo();
}
