package Mensajeria;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class SerializadorMensajes {

    /**
     * convierte un objeto Mensaje en byte para entregarlo al dispatcher primero
     * se guarda en el buffer donde se van acumulando los bytes pasando por el
     * buffer todos los bytes al extraer
     *
     * @param mensaje
     * @return
     * @throws IOException
     */
    public byte[] serializar(Mensaje mensaje) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(mensaje);
            salida.flush();
        }
        return bytes.toByteArray();
    }

    /**
     * Reconstruye un objeto Mensaje a partir de los bytes crudos que recibe la red
     * envolviendo los bytes para armarlo a la instancia original del mensaje en memoria.
     * @param datos
     * @return
     * @throws IOException 
     */
    public Mensaje deserializar(byte[] datos) throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            return (Mensaje) entrada.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("No se pudo reconstruir el mensaje recibido.", e);
        }
    }
}
