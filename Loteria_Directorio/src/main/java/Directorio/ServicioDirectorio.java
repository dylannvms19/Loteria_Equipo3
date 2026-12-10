package Directorio;

import Comunicacion.IDispatcher;
import Comunicacion.IReceptorExterno;
import DTOS.PeticionRegistroDTO;
import Mensajeria.Mensaje;
import Mensajeria.SerializadorMensajes;
import java.io.IOException;

public final class ServicioDirectorio implements IReceptorExterno {
    private final IDirectorioPares directorio;
    private final IDispatcher salida;
    private final SerializadorMensajes serializador;

    public ServicioDirectorio(IDirectorioPares directorio, IDispatcher salida, SerializadorMensajes serializador) {
        this.directorio = directorio;
        this.salida = salida;
        this.serializador = serializador;
    }

    @Override public void recibir(byte[] datos) {
        try {
            Mensaje sobre = serializador.deserializar(datos);
            if (!(sobre.getContenido() instanceof PeticionRegistroDTO p) || p.operacion() == null
                    || p.origen() == null || p.origen().idPar() <= 0 || p.origen().idPar() != sobre.getIdRemitente()) {
                return;
            }
            var respuesta = switch (p.operacion()) {
                case SALIR -> {
                    directorio.salir(p.origen());
                    yield null;
                }
                case RESERVAR -> directorio.reservarAnfitrion(p.origen(), p.nombre(), p.avatar());
                case PREPARAR_DEMO -> directorio.prepararDemo(p.origen());
                case PUBLICAR -> directorio.confirmarPublicacion(p.origen(), p.ajustes());
            };
            if (respuesta == null) return;
            salida.enviar(serializador.serializar(new Mensaje(sobre.getId(), 0, respuesta)),
                    p.origen().ip(), p.origen().puerto());
        } catch (IOException e) {
            System.err.println("Petición de directorio inválida: " + e.getMessage());
        }
    }
}
