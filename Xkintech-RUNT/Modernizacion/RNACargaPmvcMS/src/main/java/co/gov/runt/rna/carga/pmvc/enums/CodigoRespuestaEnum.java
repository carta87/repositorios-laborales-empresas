package co.gov.runt.rna.carga.pmvc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador Codigos Respuesta
 *
 * @author David Pinillos
 */
@Getter
@AllArgsConstructor
public enum CodigoRespuestaEnum {
  /** FALLIDO */
  FALLIDO("FALLIDO"),

  /** EXITOSO */
  EXITOSO("EXITOSO"),

  /** Información faltante */
  INFOFALTA("InfoFalta"),

  /** Suspendida */
  SUSPENDIDA("Suspendida"),

  /** Pendiente */
  PENDIENTE("Pendiente"),

  /** Exitosa */
  EXITOSA("Exitosa"),

  /** Fallida */
  FALLIDA("Fallida"),

  /** Errada */
  ERRADA("Errada"),

  /** Verificación del ministerio */
  VERIFICACIONMINISTERIO("VerificacionMinisterio");

  private final String valor;
}
