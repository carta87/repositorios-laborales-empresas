package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Estados de solicitud.
 *
 * @author Carlos Tafur
 */
@Getter
@AllArgsConstructor
public enum EstadosSolicitudPmvcEnum {

  /** REGISTRADA* */
  REGISTRADA("REGIS", "REGISTRADA"),
  /** - ACEPTADA * */
  ACEPTADA("A", "ACEPTADA"),
  /** INCENTIVO_RECONOCIDO* */
  INCENTIVO_RECONOCIDO("IR", "INCENTIVO RECONOCIDO"),
  /** - INCENTIVO_PAGADO* */
  INCENTIVO_PAGADO("IP", "INCENTIVO PAGADO"),
  /** DISPONIBILIDAD_EXISTENTE* */
  DISPONIBILIDAD_EXISTENTE("DE", "DISPONIBILIDAD EXISTENTE"),
  /** DISPONIBILIDAD_PENDIENTE* */
  DISPONIBILIDAD_PENDIENTE("DP", "DISPONIBILIDAD PENDIENTE"),
  /** REGISTRO_INICIAL* */
  REGISTRO_INICIAL("RI", "REGISTRO INICIAL"),
  /** RECHAZADA* */
  RECHAZADA("REC", "RECHAZADA"),
  /** APROBADA* */
  APROBADA("AP", "APROBADA"),
  /** DEVUELTA* */
  DEVUELTA("D", "DEVUELTA"),
  /** VENCIDA* */
  VENCIDA("V", "VENCIDA"),
  /** REGISTRADA* */
  PENTIENTE_HURTO("PU", "PENDIENTE HURTO"),
  /** REGISTRADA* */
  DESISTIDA("DES", "DESISTIDA"),
  /** REGISTRADA* */
  PENDIENTE_AUTORIZACION("PA", "PENDIENTE AUTORIZACION"),
  /** REGISTRADA* */
  ASOCIADO("AS", "ASOCIADO");

  private final String codigo;
  private final String nombre;
}
