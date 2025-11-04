package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Enumeradores para invc vehiculos de carga */
@Getter
@AllArgsConstructor
public enum TipoCertificadoReposicionEnum {

  /** APROBACION_CAUCION */
  APROBACION_CAUCION("APROBACION CAUCION"),
  /** POLIZA_CAUCION */
  POLIZA_CAUCION("POLIZA CAUCION"),
  /** AUTORIZACION_REMATRICULA */
  AUTORIZACION_REMATRICULA("AUTORIZACION_REMATRICULA"),
  /** GENERAL_REP */
  GENERAL_REP("GENERAL");
  private final String codigo;

  public String getCodigo() {
    return codigo;
  }
}
