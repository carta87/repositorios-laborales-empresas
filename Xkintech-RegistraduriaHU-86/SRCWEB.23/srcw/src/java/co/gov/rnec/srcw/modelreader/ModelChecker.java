package co.gov.rnec.srcw.modelreader;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * <p>Anotación que permite incluir las validaciones de
 * negocio. Se usan sobre los atributos de entidades
 * de negocio.</p>
 * @author ejfdelgado
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ModelChecker {
	
	/**
	 * Define si se debe forzar guardar el valor como texto en mayúscula.
	 * <ul>
	 * <li>Si es verdadero forza a qque el atributo sea en mayúsculas.</li>
	 * <li>Si es falso, no se modificará el atributo.</li>
	 * </ul>
	 * @return Verdadero si se desea obligar mayúsculas, falso de lo contrario.
	 */
	boolean forceUpperCase() default false;
	
	/**
	 * Define si se deben eliminar los acentos de un texto
	 * <ul>
	 * <li>Si es verdadero, se buscarán todas las letras con tilde y se quitará la tilde</li>
	 * <li>Si es falso, no modificará el atributo</li>
	 * </ul>
	 * @return Verdadero si se desea quitar los acentos, falso de lo contrario.
	 */
	boolean removeAccents() default false;
	
	/**
	 * Define el número máximo de dígitos que debe tener un número dado
	 * @return El número máximo de dígitos.
	 */
	int numberLenght() default 0;
	
	/**
	 * Define el formato de las fechas. e.g. yyyy-MM-dd (nota: Se requiere en inglés)
	 * @return El formato de fecha deseado
	 */
	String format() default "";
	
	/**
	 * Verifica que el valor del campo sea uno de entre (VALIDO, ANOMALO VALIDO o INVALIDO)
	 * <ul>
	 * <li>Si es verdadero, verifica que el atributo contenga los valores mencionados.</li>
	 * <li>Si es falso, no realiza ninguna verificaión</li>
	 * </ul>
	 * @return Verdadero si se desea validar el estado, falso de lo contrario.
	 */
	boolean validarEstado() default false;
	
	/**
	 * Define cuando una relación es opcional
	 * <ul>
	 * <li>Si es verdadero, quiere decir que la entidad relacionada puede ser nula</li>
	 * <li>Si es falso, el sistema botará una exepción al no encontrar la entidad</li>
	 * </ul>
	 * @return Verdadero si el campo es opcional, falso de lo contrario.
	 */
	boolean optional() default true;
} 
