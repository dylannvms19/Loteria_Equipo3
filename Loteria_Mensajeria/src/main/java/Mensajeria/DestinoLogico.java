package Mensajeria;

/** Indica a quién enviar, sin exponer IP ni puerto al juego. */
public final class DestinoLogico {
    private final String alcance;
    private final int idPar;

    private DestinoLogico(String alcance, int idPar) {
        this.alcance = alcance;
        this.idPar = idPar;
    }

    public static DestinoLogico servidor() {
        return new DestinoLogico("SERVIDOR", 0);
    }

    public static DestinoLogico otrosPares() {
        return new DestinoLogico("OTROS_PARES", 0);
    }

    public static DestinoLogico jugador(int idPar) {
        return new DestinoLogico("JUGADOR", idPar);
    }

    public String getAlcance() { return alcance; }
    public int getIdPar() { return idPar; }
}
