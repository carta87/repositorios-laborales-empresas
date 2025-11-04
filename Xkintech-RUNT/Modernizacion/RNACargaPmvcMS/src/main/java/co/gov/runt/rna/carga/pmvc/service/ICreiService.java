package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;

/**
 * Interfaz con los metodos generales de iva crei.
 *
 * @author Carlos Tafur
 */
public interface ICreiService {

    /**
     * Metodo de validacion de la fecha de inicio de vigencia de IVA CREI.
     *
     * @return resultado de la validacion.
     */
    boolean validarFechaActivacionCrei();

    /**
     * Metodo que permite continuar con el proceso de Solicitud de Modernizacion
     * cuando el usuario no puede acceder al beneficio IVA CREI
     *
     * @return resultado de la validacion.
     */
    ValidacionModernizacionOut rtaIvaCrei(Long idSolicitudCiudadano, boolean marcaCREI, String tipoModernCodigo);

    /**
     * Metodo que permite desistir de una solicitud con beneficio de IVA CREI
     *
     * @param idSolicitudCiudadano id solicitud
     * @return resultado de la validacion.
     */
    ValidacionModernizacionOut cancelarIvaCreiError(Long idSolicitudCiudadano);

}
