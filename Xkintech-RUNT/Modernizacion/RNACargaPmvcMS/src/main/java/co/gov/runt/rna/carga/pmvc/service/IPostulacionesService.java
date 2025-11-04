package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;

/**
 * Interfaz con los metodos generales del postulaciones para modernizacion.
 *
 * @author Carlos Tafur
 */
public interface IPostulacionesService {

  /**
   * Metodo para consultar el número de solicitudes de postulación.
   *
   * @param consultaSolicitudPMVCIn datos para la postulacion
   * @return SolicitudPMVCOut
   */
  SolicitudPMVCOut validarPostulacionActiva(ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn);
}
