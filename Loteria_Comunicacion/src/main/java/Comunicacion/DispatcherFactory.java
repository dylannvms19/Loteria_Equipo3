package Comunicacion;

/** Conecta el emisor con el cliente TCP. */
public final class DispatcherFactory {
    private DispatcherFactory() { }

    public static IDispatcher crear() {
        return new Dispatcher(new ClienteTCP());
    }
}
