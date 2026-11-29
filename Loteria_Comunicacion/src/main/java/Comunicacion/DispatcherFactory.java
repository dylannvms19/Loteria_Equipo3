package Comunicacion;

/** Construye el emisor y permite al ensamblador cerrar su trabajador. */
public final class DispatcherFactory {
    private DispatcherFactory() { }

    public static Dispatcher crear() {
        return new Dispatcher(new ClienteTCP());
    }
}
