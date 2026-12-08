package Pruebas;

import Comunicacion.IDispatcher;
import DTOS.PartidaDTO;
import Directorio.DireccionPar;
import Directorio.DirectorioPares;
import Mensajeria.Mensaje;
import Mensajeria.Mensajeria;
import Mensajeria.SerializadorMensajes;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PruebaPublicacionCU5 {
    private static class SerializadorContado extends SerializadorMensajes {
        int llamadas;

        @Override
        public byte[] serializar(Mensaje mensaje) throws IOException {
            llamadas++;
            return super.serializar(mensaje);
        }
    }

    public static void main(String[] args) throws Exception {
        var directorio = new DirectorioPares();
        for (int id : List.of(81, 4, 29)) {
            directorio.agregar(new DireccionPar(id, "127.0.0.1", 6000 + id));
        }
        var destinos = new ArrayList<Integer>();
        var tramas = new ArrayList<byte[]>();
        IDispatcher salida = new IDispatcher() {
            public void enviar(byte[] datos, String ip, int puerto) {
                destinos.add(puerto);
                tramas.add(datos);
            }
            public void cerrar() { }
        };
        var serializador = new SerializadorContado();
        var mensajeria = new Mensajeria(4, salida, directorio, serializador);
        mensajeria.enviar(new PartidaDTO());
        if (serializador.llamadas != 1 || destinos.size() != 2
                || !Set.copyOf(destinos).equals(Set.of(6081, 6029))
                || tramas.get(0) != tramas.get(1)
                || serializador.deserializar(tramas.getFirst()).getIdRemitente() != 4) {
            throw new AssertionError("Se esperaba un sobre serializado compartido por los otros dos pares");
        }
        System.out.println("Una serialización y un envío por cada idPar de destino.");
    }
}
