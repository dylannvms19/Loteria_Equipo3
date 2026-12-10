/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Armamos las mismas tablas en ambos pares para que las marcas coincidan al jugar por red
 * @author Ori
 */
class CatalogoTarjetas {
   private final List<Tarjeta> tarjetas= new ArrayList<>();
    
    public CatalogoTarjetas (List<Carta> catalogo){
        for (int i = 0; i < 16; i++) {
            //Tablas de prueba diferentes y repetibles por el momento
            List<Carta> cartas= new ArrayList<Carta>();
            for (int j = 0; j < 16; j++) {
                cartas.add(catalogo.get((i*8+j)%54));
                
            }
            Collections.shuffle(cartas, new Random(100+i));
            tarjetas.add(new Tarjeta(i+1,cartas));
            
        }
    }
    //--------------------------------------------------------------------------
    //CASO DE USO DE JOS
    //--------------------------------------------------------------------------
    //las 16 tarjetas que se pueden escoger
    public List<Tarjeta> getTarjetas() {
        return List.copyOf(tarjetas);
    }

    //busca una tarjeta por su número; regresa null si no existe
    public Tarjeta buscar(int numeroTabla) {
        for (Tarjeta tarjeta : tarjetas) {
            if (tarjeta.getNumeroTabla() == numeroTabla) {
                return tarjeta;
            }
        }
        return null;
    }
    //--------------------------------------------------------------------------
    //FIN CASO DE USO JOS
    //--------------------------------------------------------------------------

    public List<Tarjeta> paraJugadores(int cantidad){
        return List.copyOf(tarjetas.subList(0, cantidad));
    }
}