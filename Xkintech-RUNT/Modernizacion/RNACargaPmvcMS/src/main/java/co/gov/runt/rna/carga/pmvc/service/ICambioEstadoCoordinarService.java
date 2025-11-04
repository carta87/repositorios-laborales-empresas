package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.utilidades.enums.EstadosCodigoDescripcionPmvcEnum;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;

/**
 * Interfaz para establecer metodos de ICambiarEstadoCoordinarService.
 *
 * @author Carlos Tafur
 */
public interface ICambioEstadoCoordinarService {

    /**
     * Metodo que cambia estado desde coordinar.
     *
     * @param solicitudProcesoCiudadano solicitud proceso cuidadano.
     * @param estadoNuevo estado nuevo.
     * @param idSolicitudCiudadano identificador cuidadano
     * @param solicitudModernizacion identificadorsolicitud modernizacion
     * @param mensajeOut datos de mensaje de salida
     * @param esModificacion es modficacion
     * @return ValidacionModernizacionOut
     */
    ValidacionModernizacionOut cambiarEstadoCoordinar(SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano, EstadosCodigoDescripcionPmvcEnum estadoNuevo, Long idSolicitudCiudadano,
            SolicitudModernizacionEntity solicitudModernizacion, ValidacionModernizacionOut mensajeOut, boolean esModificacion) throws ElementoNoEncontradoException;
}
