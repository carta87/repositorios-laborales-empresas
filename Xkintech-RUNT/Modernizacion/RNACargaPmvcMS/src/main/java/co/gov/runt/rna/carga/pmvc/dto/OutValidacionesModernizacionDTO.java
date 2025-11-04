package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO con los datos de validaciónes modernizacion
 *
 * @author Samuel giraldo
 */
@Getter
@Setter
public class OutValidacionesModernizacionDTO {
    private List<RespuestaValidacion> respuestaValidacion;
    private boolean requierePago;
}
