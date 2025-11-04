package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.dto.FiltroTramitesDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import java.util.List;

/**
 * Interfaz con los metodos generales de un tramite para modernizacion.
 *
 * @author David Pinillos
 */
public interface ITramiteCiudadanoService {

  /**
   * Metodo que permite consultar las solicitudes de modernizacion.
   *
   * @param idPersona id de la persona
   * @param filtroTramites Objeto con los filtros de los tramites
   * @return lista TramiteCiudadanoDTO
   */
  List<TramiteCiudadanoPmvcDTO> obtenerSolicitudesModernizacion(
      final Long idPersona, final FiltroTramitesDTO filtroTramites);
}
