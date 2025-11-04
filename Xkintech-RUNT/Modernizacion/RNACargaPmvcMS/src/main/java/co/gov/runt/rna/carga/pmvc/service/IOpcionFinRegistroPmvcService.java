package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/**
 * Interfaz con el metodo para gestionar fin de proceso de registro modernizacion.
 *
 * @author Carlos Tafur.
 */
public interface IOpcionFinRegistroPmvcService {

    /**
     * Metodo fin de proceso de registro modernizacion.
     *
     * @param solicitudProcesoCiudadano solicitud proceso cuidadano.
     * @param codDesEstadoSolModernizacion codigo estado modernizacion.
     * @param solicitudModernizacion solicitud modernizacion.
     * @throws ErrorGeneralException error.
     */
    void opcionFinRegistroModern(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            String codDesEstadoSolModernizacion,
            SolicitudModernizacionEntity solicitudModernizacion)
            throws ErrorGeneralException;
}
