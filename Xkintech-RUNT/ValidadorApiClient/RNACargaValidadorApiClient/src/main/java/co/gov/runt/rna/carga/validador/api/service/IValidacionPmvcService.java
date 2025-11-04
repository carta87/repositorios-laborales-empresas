package co.gov.runt.rna.carga.validador.api.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;

/**
 * Interface con metodos para validaciones para modernizacion
 *
 * @author Carlos Tafur
 */
public interface IValidacionPmvcService {

  /**
   * Metodo para consultar el número de solicitudes de postulación. por placa y códigos estado
   *
   * @param consultaSolicitudPMVCIn datos para la postulacion
   * @return SolicitudPMVCOut
   */
  SolicitudPMVCOut validarPostulacionActiva(ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn);

  /**
   * Validar vigencia RTM para PMVC.
   *
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT validarVigenciaRTM(String tipoModernizacionCodigo, String nroPlaca);

  /**
   * Validar vigencia SOAT para PMVC.
   *
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT validarVigenciaSOAT(String tipoModernizacionCodigo, String nroPlaca);

  /**
   * Validar vigencia SOAT para PMVC.
   *
   * @param idSolicitud id solicitud
   * @return Objecto de validacion.
   */
  MensajeCargaOUT validarRutDian(Long idSolicitud);
}
