package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
/**
 * Interfaz para establecer metodos de IvalidacionCoordinarGeneralService.
 *
 * @author Carlos Tafur
 */
public interface IvalidacionCoordinarGeneralService {

    /**
     * CURO1131 Metodo para continuar la solicitud de modernizacion.
     *
     * @param idSolicitudCiudadano identificador de solicitud
     * @param esModificacion       indicador si es modificacion
     * @return onbjecto de la validacion.
     */
    ValidacionModernizacionOut validacionesRegistroSolicitud(Long idSolicitudCiudadano, boolean esModificacion) throws ElementoNoEncontradoException, ErrorGeneralException;
}
