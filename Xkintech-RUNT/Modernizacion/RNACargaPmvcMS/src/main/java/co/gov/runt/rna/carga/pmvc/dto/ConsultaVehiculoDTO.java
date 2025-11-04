package co.gov.runt.rna.carga.pmvc.dto;


import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO para obtener la informacion del automotor al consultar
 *
 * @author samuel giraldo
 */
@Getter
@Setter
public class ConsultaVehiculoDTO {
    InformacionAutomotorDTO informacionAutomotorDTO;
}
