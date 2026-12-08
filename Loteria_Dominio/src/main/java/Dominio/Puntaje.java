package Dominio;

import DTOS.JugadorDTO.Premio;

final class Puntaje {
    static int porMetodo(Premio metodo) {
        return switch (metodo) {
            case CHORRO -> 10;
            case CUATRO_ESQUINAS -> 20;
            case CENTRO -> 30;
            case BUENAS -> 100;
        };
    }
}
