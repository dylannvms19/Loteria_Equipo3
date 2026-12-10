package Directorio;

import java.util.Collection;
import java.util.List;

/** Direcciones que necesita Mensajería, sin conocer cómo se almacenan. */
public interface IDirectorioPares {
    DTOS.RespuestaRegistroDTO reservarAnfitrion(DireccionPar origen, String nombre, DTOS.JugadorDTO.Avatar avatar);
    DTOS.RespuestaRegistroDTO confirmarPublicacion(DireccionPar origen, DTOS.ConfiguracionPartida ajustes);
    DTOS.SesionDemoDTO prepararDemo(DireccionPar origen);
    void salir(DireccionPar origen);
    DireccionPar buscar(int idPar);
    List<DireccionPar> listarOtros(int idLocal);
    DireccionPar getServidor();
    void setServidor(DireccionPar servidor);
    boolean agregar(DireccionPar par);
    void reemplazar(Collection<DireccionPar> pares);
}
