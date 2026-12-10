package Ensamblador;

import Griton.ReceptorCarta;

/**
 * Integración CU4 → CU5. El gritón se crea en el CU4 (el modelo de Iniciar partida lo inicia),
 * pero quien muestra las cartas es el modelo de Jugar, que todavía no existe en ese momento.
 * Este receptor recibe los avisos del gritón y se los pasa al modelo de Jugar en cuanto se conecta.
 */
final class ReceptorCartaDiferido implements ReceptorCarta {

    private ReceptorCarta destino;

    void conectar(ReceptorCarta destino) {
        this.destino = destino;
    }

    @Override
    public void cartaGritada() {
        if (destino != null) {
            destino.cartaGritada();
        }
    }
}
