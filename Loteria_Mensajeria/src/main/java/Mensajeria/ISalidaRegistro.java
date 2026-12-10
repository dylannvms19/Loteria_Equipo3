package Mensajeria;

import DTOS.ConfiguracionPartida;
import DTOS.JugadorDTO.Avatar;

public interface ISalidaRegistro {
    void solicitarRegistro(String nombre, Avatar avatar);
    boolean esSolicitudPendiente(int id);
    default void confirmarIdRegistro(int id) { }
    void publicarPartida(ConfiguracionPartida ajustes);
}
