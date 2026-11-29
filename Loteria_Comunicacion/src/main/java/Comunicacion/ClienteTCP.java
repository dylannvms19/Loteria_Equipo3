package Comunicacion;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Solo abre la conexión y escribe bytes. La cola pertenece a Dispatcher. */
public class ClienteTCP implements IObservadorSalida {
    private Socket socket;

    public ClienteTCP() { }

    @Override
    public void update(Envio envio) {
        byte[] datos = envio.getDatos();
        try (Socket conexion = new Socket()) {
            socket = conexion;
            conexion.connect(new InetSocketAddress(envio.getIp(), envio.getPuerto()), 2000);
            DataOutputStream salida = new DataOutputStream(conexion.getOutputStream());
            // TCP es un flujo: primero se indica cuántos bytes tiene este mensaje.
            salida.writeInt(datos.length);
            salida.write(datos);
            salida.flush();
        } catch (IOException e) {
            System.err.println("No se pudo enviar a " + envio.getIp() + ":" + envio.getPuerto()
                    + ": " + e.getMessage());
        } finally {
            socket = null;
        }
    }
}
