package co.gov.runt.rna.carga.pmvc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador TecnologiasLimpias
 *
 * @author David Pinillos
 */
@Getter
@AllArgsConstructor
public enum TecnologiasLimpiasEnum {
  /** Constante TIENE_TECNOLOGIAS_LIMPIAS */
  TIENE_TECNOLOGIAS_LIMPIAS("S"),
  /** Constante NO_TIENE_TECNOLOGIAS_LIMPIAS */
  NO_TIENE_TECNOLOGIAS_LIMPIAS("N"),
  /** Constante BOOLEANO_TIENE_TECNOLOGIAS_LIMPIAS */
  BOOLEANO_TIENE_TECNOLOGIAS_LIMPIAS("true");

  private final String valor;
}
