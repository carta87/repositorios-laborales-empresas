package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;

import java.util.List;

/**
 * Interfaz con los metodos generales de Reconocimiento economico
 *
 * @author Carlos Tafur
 */
public interface IInformacionBancariaService {

    /**
     * Metodo que obtiene la información de las cuentas bancarias
     * de los propietarios de vehículos asociados a una solicitud.
     *
     * @param idSolicitud identificador de la solicitud.
     * @return lista informacion bancaria.
     */
    List<InformacionBancariaDTO> obtenerInformacionCuentasPropietarios(Long idSolicitud);
}
