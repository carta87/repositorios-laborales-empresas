package co.gov.runt.rna.carga.validador.enums;

import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Estado de Vehiculos tomado de RUNTPROD.PA_ESTAVEHIC
 *
 * @since 1.0.0
 * @author Cindy Hernandez
 */
@Getter
@AllArgsConstructor
public enum EstadoVehiculoEnum {

  /** ACTIVO */
  ACTIVO(ConstantesValidador.MSJ_ESTADO_ACTIVO, ConstantesValidador.MSJ_ESTADO_ACTIVO),

  /** CANCELADO */
  CANCELADO(ConstantesValidador.MSJ_ESTADO_CANCELADO, "VEHICULO CANCELADO"),

  /** ELIMINADO */
  ELIMINADO("ELIMINADO", "ELIMINADO"),

  /** INACTIVO */
  INACTIVO(ConstantesValidador.MSJ_ESTADO_INACTIVO, ConstantesValidador.MSJ_ESTADO_INACTIVO),

  /** INCONSISTENTE */
  INCONSISTENTE(
      ConstantesValidador.MSJ_ESTADO_INCONSISTENTE, ConstantesValidador.MSJ_ESTADO_INCONSISTENTE),

  /** REGISTRADO */
  REGISTRADO(ConstantesValidador.MSJ_ESTADO_REGISTRADO, "VEHICULO REGISTRADO");

  private final String nombre;
  private final String descripcion;
}
