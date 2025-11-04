package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Estado de solicitud de Normalización tomado de CSWPROC.SN_PA_ESTADO
 *
 * @since 1.0.0
 * @author Kevin Hernandez
 */
@Getter
@AllArgsConstructor
public enum EstadosNormalizacionEnum {

  /** REGISTRADA */
  REGISTRADA(1, "REG", "REGISTRADA"),

  /** RECHAZADA */
  RECHAZADA(2, "REC", "RECHAZADA"),

  /** ACEPTADA */
  ACEPTADA(3, "ACEP", "ACEPTADA"),

  /** APROBADA */
  APROBADA(5, "APRO", "APROBADA"),

  /** VENCIDA */
  VENCIDA(8, "VENC", "VENCIDA"),

  /** FINALIZADA */
  FINALIZADA(7, "FINA", "FINALIZADA"),

  /** DEVUELTA */
  DEVUELTA(6, "DEVU", "DEVUELTA"),

  /** PENDIENTE DE PAGO */
  PENDIENTE_PAGO(4, "PPAGO", "PENDIENTE PAGO TARIFA"),

  /** DESISTIDA */
  DESISTIDA(10, "DESIST", "DESISTIDA"),

  /** SUSPENDIDA */
  SUSPENDIDA(9, "SUSP", "SUSPENDIDA"),

  /** DESISTIDA VENCIMIENTO */
  DESISTIDA_VENCIMIENTO(11, "DESISTV", "DESISTIDA POR VENCIMIENTO"),

  /** VERIFICACION DEL MINISTERIO */
  VERIFICACION_MINISTERIO(15, "VERIFMT", "EN VERIFICACION DEL MINISTERIO");

  private final Integer codigo;
  private final String codDes;
  private final String descripcion;
}
