package Directorio;

import java.util.Collection;
import java.util.List;

/** Direcciones que necesita Mensajería, sin conocer cómo se almacenan. */
public interface IDirectorioPares {
    DireccionPar buscar(int idPar);
    List<DireccionPar> listarOtros(int idLocal);
    DireccionPar getServidor();
    void setServidor(DireccionPar servidor);
    void reemplazar(Collection<DireccionPar> pares);
}
