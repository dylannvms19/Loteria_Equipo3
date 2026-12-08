package pruebas;

import Comunicacion.ComunicacionPartida;
import Dominio.IDominio;
import MVC_JugarPartida.IModelo;
import MVC_JugarPartida.ModeloPartida;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaConsulta {
    public static void main(String[] args) throws Exception {
        var real = IDominio.crear(List.of(new IDominio.Participante(93, "Ana"), new IDominio.Participante(7, "Beto")));
        var lecturas = new AtomicInteger();
        var llamadas = new AtomicInteger();
        var dominio = (IDominio) Proxy.newProxyInstance(IDominio.class.getClassLoader(), new Class<?>[]{IDominio.class},
                (proxy, metodo, argumentos) -> {
                    llamadas.incrementAndGet();
                    if (metodo.getName().equals("getEstado")) {
                        lecturas.incrementAndGet();
                    }
                    return metodo.invoke(real, argumentos);
                });
        var modelo = new ModeloPartida(dominio, new ComunicacionPartida(), 7);
        modelo.attach(consulta -> {
            int antes = llamadas.get();
            for (var getter : IModelo.class.getDeclaredMethods()) {
                try {
                    getter.invoke(consulta);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(e);
                }
            }
            if (antes != llamadas.get()) {
                throw new AssertionError("Un getter volvió a entrar a Dominio");
            }
        });
        modelo.notificar();
        modelo.marcarCasilla(-1);
        modelo.actualizar(real.getEstado());
        modelo.notificar();
        if (lecturas.get() != 3 || modelo.getJugadores().getFirst().getId() != 93) {
            throw new AssertionError("La vista debe leer la foto del modelo");
        }
        System.out.println("Una lectura inicial y una por cambio. Repintar no consulta Dominio.");
    }
}
