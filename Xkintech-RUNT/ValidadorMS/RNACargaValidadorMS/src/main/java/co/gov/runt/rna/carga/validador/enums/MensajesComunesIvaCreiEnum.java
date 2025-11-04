package co.gov.runt.rna.carga.validador.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Clase con el enumeroador MensajesComunesIvaCrei */
@Getter
@AllArgsConstructor
public enum MensajesComunesIvaCreiEnum {

  /** Constante PLACA_SIN_SOLICITUD_MODERNIZA */
  PLACA_SIN_SOLICITUD_MODERNIZA(
      "La placa ingresada no posee una solicitud de modernización en estado aprobada."),
  /** Constante PLACA_CON_SOLICITUD_MODERNIZA */
  PLACA_CON_SOLICITUD_MODERNIZA(
      "La placa ingresada posee una solicitud de modernización en estado aprobada."),
  /** Constante SOLICITUD_NO_TIENE_PRECREI */
  SOLICITUD_NO_TIENE_PRECREI("La solicitud ingresada no posee un registro de precrei asociado."),
  /** Constante SOLICITUD_TIENE_PRECREI */
  SOLICITUD_TIENE_PRECREI("La solicitud ingresada posee un registro de precrei asociado."),
  /** Constante SOLICITUD_NO_TIENE_CREI */
  SOLICITUD_NO_TIENE_CREI("La solicitud ingresada no posee un registro de crei asociado."),
  /** Constante SOLICITUD_TIENE_CREI */
  SOLICITUD_TIENE_CREI("La solicitud ingresada posee un registro de crei asociado."),
  /** Constante PLACA_CON_SOLICITUD */
  PLACA_CON_SOLICITUD("La placa ingresada posee una solicitud de modernización."),
  /** Constante VALIDACION_DIAN_OK */
  VALIDACION_DIAN_OK("Validacion DIAN ok"),
  /** Constante WS_DIAN_NO_DISPONIBLE */
  WS_DIAN_NO_DISPONIBLE(
      "Los servicios de validación contra la DIAN estan presentando inconvenientes, intente"
          + " nuevamente");

  private final String descripcion;
}
