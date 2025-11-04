package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Resultados validación LogValida */
@Getter
@AllArgsConstructor
public enum ResultadoLogValidaEnum {

  /** Exitosa */
  EXITOSA("Exitosa"),

  /** Fallida */
  FALLIDA("Fallida"),

  /** Exitoso */
  EXITOSO("Exitoso");

  private String valor;
}
