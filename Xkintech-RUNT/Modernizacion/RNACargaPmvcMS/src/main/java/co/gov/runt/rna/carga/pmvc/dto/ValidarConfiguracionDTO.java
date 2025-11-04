package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.automotor.dto.api.EquivalenciaConfiguracion;
import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO con datos de validacion de configuracion de automotor
 *
 * @author Samuel giraldo
 */
@Getter
@Setter
public class ValidarConfiguracionDTO {
    private InformacionAutomotorDTO informacionAutomotor;
    private String placa;
    private EquivalenciaConfiguracion equivalenciaConfiguracion;
}
