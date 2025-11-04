package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Motivos de rechazos utilizados por IVACREI
 *
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum MotivoRechazoInvcEnum {

  /** INVC_MOTIVO_RECHAZO44 */
  INVC_MOTIVO_RECHAZO44(59),

  /** INVC_MOTIVO_RECHAZO45 */
  INVC_MOTIVO_RECHAZO45(45),

  /** INVC_MOTIVO_RECHAZO46 */
  INVC_MOTIVO_RECHAZO46(46),

  /** INVC_MOTIVO_RECHAZO47 */
  INVC_MOTIVO_RECHAZO47(47),

  /** INVC_MOTIVO_RECHAZO48 */
  INVC_MOTIVO_RECHAZO48(48);

  private final Integer codigo;
}
