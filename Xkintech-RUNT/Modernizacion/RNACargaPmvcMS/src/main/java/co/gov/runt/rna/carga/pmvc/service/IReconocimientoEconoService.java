package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import java.util.List;

/**
 * Interfaz con los metodos generales de Reconocimiento economico
 *
 * @author David Pinillos
 */
public interface IReconocimientoEconoService {

  /**
   * Metodo que permite registrar la solicitud de reconocimiento economico
   *
   * @param datosSolicitudReconoEconoOutDTO datos de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT registrarReconomientoEcono(
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoOutDTO);

  /**
   * Metodo para consultar adjuntos de una solicitud.
   *
   * @param solicitud identificador de la solicitud.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT consultarAdjuntosSolicitud(Long solicitud);

  /**
   * Metodo para consultar reconocimientos económicos.
   *
   * @param idSolicitud identificador de solicitud.
   * @return lista de informacion bancaria.
   */
  List<InformacionBancariaDTO> consultarReconoEcono(Long idSolicitud);

  /**
   * Metodo para consulta para consultar tipo de cancelacion.
   *
   * @param solicitud identificador de solicitud.
   * @return  Objecto de validacion.
   */
  MensajeCargaOUT validarTipoCancelacion(Long solicitud);

  /**
   * Metodo para consulta para actualizar reconocimiento economico.
   *
   * @param datosSolicitudReconoEconoDTO datos de reconocimiento.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT actualizarReconomientoEcono(DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO);
}
