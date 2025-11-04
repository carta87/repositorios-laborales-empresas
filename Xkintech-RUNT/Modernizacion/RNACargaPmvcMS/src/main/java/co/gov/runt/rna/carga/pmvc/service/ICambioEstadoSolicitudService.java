package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/**
 * Interfaz para establecer metodos de ICambiarEstadoSolicitudModernizacion.
 *
 * @author Carlos Tafur
 */
public interface ICambioEstadoSolicitudService {

    /**
     * Metodo para cambiar el estado de la solicitud.
     *
     * @param idSolicitud identificador de la solicitud.
     * @param codigoEstado codigo del estado.
     * @param mensaje menaje de la solicitud.
     */
    MensajeCargaOUT cambiarEstadoSolicitud(
            Long idSolicitud, String codigoEstado, String mensaje)
            throws ErrorGeneralException;
}
