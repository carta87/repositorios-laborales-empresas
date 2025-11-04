package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Tramites
 *
 * @author David Pinillos
 */
@Getter
@AllArgsConstructor
public enum TramitesEnum {
  /** CAMBIO_BLINDAJE */
  CAMBIO_BLINDAJE((short) 1),
  /** TRANSFORMACION */
  TRANSFORMACION((short) 14);

  private final Short id;
}
