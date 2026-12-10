package Mensajeria;

import DTOS.AvisoIngreso;
import DTOS.RespuestaUnirse;
import DTOS.SolicitudUnirse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Codifica y decodifica los mensajes binarios de CU2 anteponiendo su TipoMensajeUnirse. */
public class ProtocoloUnirse {

    public byte[] codificarSolicitud(SolicitudUnirse solicitud) {
        return codificar(TipoMensajeUnirse.SOLICITUD, solicitud);
    }

    public byte[] codificarRespuesta(RespuestaUnirse respuesta) {
        return codificar(TipoMensajeUnirse.RESPUESTA, respuesta);
    }

    public byte[] codificarAviso(AvisoIngreso aviso) {
        return codificar(TipoMensajeUnirse.AVISO_INGRESO, aviso);
    }

    public boolean esMensajeUnirse(byte[] datos) {
        if (datos == null || datos.length < 3) {
            return false;
        }
        int ordinal = datos[0] & 0xFF;
        return ordinal < TipoMensajeUnirse.values().length
                && datos[1] == (byte) 0xAC
                && datos[2] == (byte) 0xED;
    }

    public TipoMensajeUnirse leerTipo(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Datos de mensaje vacíos.");
        }
        int ordinal = datos[0] & 0xFF;
        TipoMensajeUnirse[] valores = TipoMensajeUnirse.values();
        if (ordinal >= valores.length) {
            throw new IllegalArgumentException("Tipo de mensaje desconocido: " + ordinal);
        }
        return valores[ordinal];
    }

    public SolicitudUnirse leerSolicitud(byte[] datos) {
        return (SolicitudUnirse) decodificar(datos);
    }

    public RespuestaUnirse leerRespuesta(byte[] datos) {
        return (RespuestaUnirse) decodificar(datos);
    }

    public AvisoIngreso leerAviso(byte[] datos) {
        return (AvisoIngreso) decodificar(datos);
    }

    private byte[] codificar(TipoMensajeUnirse tipo, Object carga) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            baos.write(tipo.ordinal());
            try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                oos.writeObject(carga);
                oos.flush();
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo codificar el mensaje " + tipo + ".", e);
        }
    }

    private Object decodificar(byte[] datos) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(datos, 1, datos.length - 1);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException("No se pudo decodificar el mensaje de red.", e);
        }
    }
}
