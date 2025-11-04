package co.gov.runt.rna.carga.entidades.utilities;

/**
 * Clase donde se definen las constantes que se van a utilizar en la lógica y peticiones del
 * aplicativo web.
 *
 * @since 1.0.0
 */
public final class ConstantesEntidades {

  /** Constantes de la aplicación */
  private ConstantesEntidades() {
    throw new IllegalStateException("Clase de constantes");
  }

  /** Id autoridad RUNT 10000000L */
  public static final Long ID_AUTORIDAD_RUNT = 10000000L;
  /** Mensaje de respuesta exitosa */
  public static final String MENSAJE_OK = "Consulta o transacción exitosa";
}
