package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;

/**
 * Interfaz con los metodos generales de reconocimiento para modernizacion.
 *
 * @author Carlos Tafur
 */
public interface IDevolverReconocimientoAsignado {

  /**
   * Metodo que contine la logica para realizar la devolucion del reconocimiento.
   *
   * @param idSolicitud identificador de la solicitud.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT devolverReconocimientoAsignado(Long idSolicitud);
}
