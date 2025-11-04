package co.gov.runt.rna.carga.entidades.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Codigos de respuesta
 *
 * @since 1.0.0
 * @author mmontoya
 */
@Getter
@AllArgsConstructor
public enum CodigoRespuestaEnum {
  /** FALLIDO */
  FALLIDO,

  /** EXITOSO */
  EXITOSO,

  /** INFO_FALTA */
  INFO_FALTA,

  /** SUSPENDIDA */
  SUSPENDIDA,

  /** PENDIENTE */
  PENDIENTE,

  /** ERRADA */
  ERRADA,

  /** VERIFICACION_MINISTERIO */
  VERIFICACION_MINISTERIO,
}
