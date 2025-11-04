package co.gov.runt.rna.carga.validador.api.utilities;

/**
 * Clase donde se definen las constantes que se van a utilizar en la lógica y peticiones
 *
 * @since 1.0.0
 */
public final class ConstantesValidadorApiClient {

  /** Constante de validadar vigencia RTM para modernizacion* */
  public static final String PMVC_VALIDAR_VIGENCIA_RTM = "VALIDAR_VIGENCIA_RTM";
  /** Constante de validadar vigencia amparo vehiculo* */
  public static final String PMVC_VALIDAR_VIG_AMPARO_VEHICULO = "VALIDAR_VIG_AMPARO_VEHICULO";
  /** Constante de validadar postulacion activa* */
  public static final String PMVC_VALIDAR_POSTULACION_ACTIVA = "VALIDAR_VIGENCIA_RTM";

  /** Constante de VALIDACION_RUT_DIAN */
  public static final String VALIDACION_RUT_DIAN = "VALIDACION_RUT_DIAN";

  /** Constantes de la aplicación */
  private ConstantesValidadorApiClient() {
    throw new IllegalStateException("Clase de constantes");
  }
}
