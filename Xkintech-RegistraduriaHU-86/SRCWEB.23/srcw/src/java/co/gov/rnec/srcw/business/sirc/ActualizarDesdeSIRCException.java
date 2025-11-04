package co.gov.rnec.srcw.business.sirc;

/**
 * <p>Representa las excepciones causadas por errores de mala configuración
 * de los parámetros del caso de uso Actualizar desde SIRC o debidas a bugs.<p>
 * @author ejfdelgado
 */
public class ActualizarDesdeSIRCException extends Exception {
	
	/**
	 * Atributo que define la version de la clase {@link Exception}
	 */
	private static final long serialVersionUID = 1L;
	
	/**
	 * Construye una nueva excepción con un mensaje dado
	 * @param string El mensaje de error
	 */
	public ActualizarDesdeSIRCException(String string) {
		super(string);
	}
}
