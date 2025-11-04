package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.validador.dto.RespuestaValDIANDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/**
 *
 * @author David Pinillos
 */
public interface IValidarPersonaDianService {

    /**
     * Metodo para validar persona ante la dian
     *
     * @param tipoDocum tipo de documento
     * @param numeroDocum numero de documento
     * @return respuesta de la validacion
     */
    RespuestaValDIANDTO validarPersonaAnteDian(String tipoDocum, String numeroDocum) throws ElementoNoEncontradoException, ErrorGeneralException;
}
