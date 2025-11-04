package co.gov.runt.rna.carga.validador.api.service;

import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import java.util.List;
import java.util.Map;

/**
 * Interface con metodos para coordinacion de validaciones
 *
 * @author Deisy Diaz.
 */
public interface IValidadorGeneralService {

  /**
   * Metodo que procesa todas las validaciones automaticas y regresa el estado de cada una
   *
   * @param parametros parametros necesarios en la url
   * @param coordinar codigo de la tabla SC_COORVALIDA
   * @return Información en caso de error
   */
  List<RespuestaValidacion> procesarValidacionesGenerales(
      Map<String, Object> parametros, Integer coordinar);

  /**
   * Metodo que procesa todas las validaciones automaticas POST y regresa el estado de cada una
   *
   * @param parametros parametros necesarios en la url
   * @param coordinar codigo de la tabla SC_COORVALIDA
   * @return Información en caso de error
   */
  List<RespuestaValidacion> procesarValidacionesGeneralesPost(
      Map<String, Object> parametros, Integer coordinar);
}
