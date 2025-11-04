package co.gov.runt.rna.carga.validador.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO DatosPersona donde se definen los atributos a usar en la aplicacion */
@Data
@NoArgsConstructor
public class DatosPersonaDTO {
  private String tipoDocumento;
  private String numDocumento;
}
