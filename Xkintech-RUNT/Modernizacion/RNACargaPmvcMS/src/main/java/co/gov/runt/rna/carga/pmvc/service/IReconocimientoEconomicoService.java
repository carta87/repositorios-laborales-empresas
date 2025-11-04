package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;

/**
 * Interfaz con los metodos para gestioanr las operaciones en BD de Reconocimiento economico
 *
 * @author David Pinillos
 */
public interface IReconocimientoEconomicoService {

  /**
   * Método que registra la solicitud de reconocimiento económico
   *
   * @param datosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO
   * @return objecto de validacion
   */
  MensajeCargaOUT registrarSolicitudReconocimiento(
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO);

  /**
   * Método para actualizar la solicitud de reconocimiento económico registrada previamente.
   *
   * @param datosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO
   * @return objecto de validacion
   */
  MensajeCargaOUT actualizarSolicitudReconocimiento(DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO);
}
