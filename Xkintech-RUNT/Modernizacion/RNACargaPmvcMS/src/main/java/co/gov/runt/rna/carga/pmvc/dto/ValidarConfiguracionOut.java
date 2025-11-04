package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO de salida con los datos de la validacion de configuracion
 *
 * @author Samuel giraldo
 */
@Getter
@Setter
public class ValidarConfiguracionOut {
    private InformacionAutomotorDTO infoAutomotor;
    private List<PropietarioDTO> listaPropietarios;
}
