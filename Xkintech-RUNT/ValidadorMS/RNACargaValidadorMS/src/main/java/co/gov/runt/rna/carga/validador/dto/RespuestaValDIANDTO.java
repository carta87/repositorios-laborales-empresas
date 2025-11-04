package co.gov.runt.rna.carga.validador.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO RespuestaValDIANDTO
 *
 * @author David Pinillos
 */
@Data
@NoArgsConstructor
public class RespuestaValDIANDTO {
  private boolean valido;
  private String mensaje;
  private boolean errorWs;
}
