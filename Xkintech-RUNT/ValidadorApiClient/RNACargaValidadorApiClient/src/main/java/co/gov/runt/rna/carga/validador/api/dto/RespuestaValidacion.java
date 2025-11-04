package co.gov.runt.rna.carga.validador.api.dto;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import lombok.Getter;
import lombok.Setter;

/**
 * Objeto DTO con información de respuesta validaciones
 *
 * @author Deisy Diaz
 */
@Getter
@Setter
public class RespuestaValidacion {

  private Integer idValidacion;
  private MensajeCargaOUT respuestaValidacionApiCLient;
}
