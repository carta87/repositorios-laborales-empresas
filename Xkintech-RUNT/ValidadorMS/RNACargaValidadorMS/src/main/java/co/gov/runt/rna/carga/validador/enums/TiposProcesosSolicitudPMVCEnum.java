package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Enumeradores para modernizacion vehiculos de carga */
@Getter
@AllArgsConstructor
public enum TiposProcesosSolicitudPMVCEnum {

  /** Enumerador MODERNIZACIÓN VEHÍCULOS DE CARGA* */
  MODERNIZACION_VEHICULOS_DE_CARGA("10", "MODERNIZACIÓN VEHÍCULOS DE CARGA");

  private final String codigo;
  private final String nombre;
}
