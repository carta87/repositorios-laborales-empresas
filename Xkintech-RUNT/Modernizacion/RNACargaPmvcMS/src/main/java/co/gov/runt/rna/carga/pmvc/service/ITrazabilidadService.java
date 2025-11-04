package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;

/**
 * Interfaz con los metodos generales de trazabilidad para modernizacion.
 *
 * @author Carlos Tafur
 */
public interface ITrazabilidadService {

  /**
   * Método encargado de insertar la trazabilidad de usuario.
   *
   * @param funcionalidad funcionalidad
   * @param accion accion
   * @param descripcion descripcion
   * @param codigoRespuesta codigo de respuesta
   */
  void insertarTrazaUsuario(String funcionalidad, String accion, String descripcion, CodigoRespuestaEnum codigoRespuesta);

  /**
   * Método encargado de insertar la trazabilidad de negocio.
   *
   * @param idAsociado funcionalidad
   * @param tipoRegistro accion
   * @param estado estado
   * @param descripcion descripcion
   * @param idAutoTransito idAutoTransito
   */
  void insertarTrazaNegocio(
      String idAsociado, String tipoRegistro, String estado, String descripcion, String idAutoTransito);
}
