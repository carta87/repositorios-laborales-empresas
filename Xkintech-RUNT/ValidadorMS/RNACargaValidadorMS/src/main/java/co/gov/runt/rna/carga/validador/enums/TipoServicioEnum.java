package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Tipos de persona.
 *
 * @author Jefferson Roa
 */
@Getter
@AllArgsConstructor
public enum TipoServicioEnum {
  /** PARTICULAR */
  PARTICULAR("PARTICULAR"),
  /** PARTICULAR_VALIDADOR */
  PARTICULAR_VALIDADOR("Particular"),
  /** PUBLICO */
  PUBLICO("PUBLICO"),

  /** PUBLICO_VALIDADOR */
  PUBLICO_VALIDADOR("Público");
  private String valor;
}
