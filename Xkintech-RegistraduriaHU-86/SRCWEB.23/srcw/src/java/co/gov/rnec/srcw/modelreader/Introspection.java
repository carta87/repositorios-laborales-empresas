package co.gov.rnec.srcw.modelreader;

import java.io.UnsupportedEncodingException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCException;
import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCPatterns;
import co.gov.rnec.srcw.utilities.DateOperations;

/**
 * <p>Esta clase permite leer y escribir valores
 * sobre los atributos de un objeto.
 * <br>
 * Nota: Esta clase no necesita el método constructor porque todos sus métodos son estáticos.
 * Permite asignar valores a partir de un texto,
 * validando que cumpla con el tipo de dato
 * esperado.</p>
 * @author ejfdelgado
 */
public class Introspection {

	
	/**
	 * Define el número predeterminado de caracteres que se validará en caso de que no
	 * se haya especificado.
	 * Este valor se definió dado que la anotación {@link Column} tiene como valor
	 * predeterminado para el atributo {@link Column#length()} el valor de 255.
	 */
	static final int defaultMaxStringLenght = 255;
	
	/**
	 * Permite tomar el campo asociado a un nombre dada una clase.
	 * La búsqueda se hace tanto en la clase actual como en las super-clases. 
	 * 
	 * @param theClass La clase
	 * @param attribute El nombre del atributo
	 * @return El campo
	 * @throws NoSuchFieldException Si no existe el campo.
	 */
	public static Field getFieldOfClass(Class<?> theClass, String attribute) throws NoSuchFieldException {
		Field field = null;
		Class<?> parent;
		
		//It looks for the field in  this class and all subclasses
		parent = theClass;
		while (parent != null) {
			try {
				field = parent.getDeclaredField(attribute);
				field.setAccessible(true);
				break;
			} catch (NoSuchFieldException e1) {
				parent = parent.getSuperclass();
			}
		}
		
		if (field == null)
			throw new NoSuchFieldException();
		return field;
	}
	
	/**
	 * Busca el atributo en la clase y superclases de un objeto y retorna el valor.
	 * 
	 * @param attribute Nombre del atributo a buscar.
	 * @param o Objeto donde se realizará la búsqueda.
	 * @return Valor del objeto.
	 * @throws NoSuchFieldException El objeto o sus superclases no tienen ese atributo.
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	public static Object getRawAttribute(String attribute, Object o) throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
		Field field = null;
		
		field = getFieldOfClass(o.getClass(), attribute);  
		
		return field.get(o);
	}
	
	/**
	 * Asigna el atributo de un objeto dado el nombre.
	 * 
	 * @param attribute Nombre del atributo a asignar.
	 * @param value Valor que se desea asignar.
	 * @param o Objeto al que se le desea hacer la modificación.
	 * @throws NoSuchFieldException El objeto no tiene ese atributo.
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	public static void setRawAttribute(String attribute, Object value, Object o) throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
		Field field = null;
		
		field = getFieldOfClass(o.getClass(), attribute);
		
		field.set(o, value);
	}
	
    /**
     * Este método se encarga de abstraer la asignación de un atributo a un objeto.
     * Se encarga de hacer las validaciones y transformaciones necesarias para
     * que el objeto contenga el valor correcto dado un texto.
     * 
     * Las validaciones se basan en las anotaciones {@link ModelChecker} y {@link Column}
     * 
     * @param attribute Nombre del atributo.
     * @param value Texto que representa un valor.
     * @param o Objeto al que se le desea hacer la modificación.
     * @throws ParseException El texto no cumple con el formato esperado.
     * @throws IllegalArgumentException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException El objeto no tiene el atributo.
     * @throws ActualizarDesdeSIRCException El objeto no contiene todas las anotaciones esperadas.
     * @throws UnsupportedEncodingException
     */
    public static void setAttribute(String attribute, String value, Object o, EntityManager em) throws ParseException, IllegalArgumentException, IllegalAccessException, NoSuchFieldException, ActualizarDesdeSIRCException, UnsupportedEncodingException {
        
        Field field = null;
        Field field2 = null;
        
        field = getFieldOfClass(o.getClass(), attribute);			
        
        Class<?> type;
        type = field.getType();
        if (
                type.equals(String.class) || type.equals(Character.class) || type.equals(Long.class) ||
                type.equals(BigInteger.class) || type.equals(Integer.class) || type.equals(Short.class) ||
                type.equals(GregorianCalendar.class) || type.equals(Date.class)
            ) {
            //Manejar tipos basicos
            field.set(o, parseValue(type, field, value));
        } else {
            //Manejar entidades
            String columnName;
            Annotation a;
            JoinColumn joinA;
            ModelChecker check;
            check = field.getAnnotation(ModelChecker.class);
            if (field.getAnnotation(ManyToOne.class) != null && (a = field.getAnnotation(JoinColumn.class)) != null) {
                joinA = (JoinColumn) a;
                columnName = joinA.referencedColumnName();
                if (columnName != null) {
                    field2 = getFieldOfClass(field.getType(), columnName);//TODO use correct search by column name
                    if (field2 != null) {
                        Object pkValue;
                        pkValue = parseValue(field2.getType(), field2, value);
                        Object relacionado = em.find(field.getType(), pkValue);
                        if (relacionado == null && (check != null && !check.optional()))
                            throw new ActualizarDesdeSIRCException("No se encontro un "+field.getType().getSimpleName()+" con llave primaria "+value);
                        field.set(o, relacionado);
                    } else {
                        throw new ActualizarDesdeSIRCException("La entidad relacionada no tiene dicho campo");
                    }
                } else {
                    throw new ActualizarDesdeSIRCException("La anotaciOn JoinColumn debe tener el campo referencedColumnName.");
                }
            } else {
                throw new ActualizarDesdeSIRCException("El campo debe tener la anotaciOn ManyToOne y JoinColumn.");
            }
        }
    }
	
	/**
	 * Este método se encarga de transformar y validar tipos básicos.
	 * 
	 * Actualmente, este método soporta la asignación a los siguientes tipos de atributos:
	 * <ul>
	 * <li>{@link String} valida el tamaño del texto, la longitud predeterminada es {@link #defaultMaxStringLenght}. Adicionalmente quita los acentos y forza a mayúsculas cuando se especifica en la anotacion {@link ModelChecker}.</li>
	 * <li>{@link Character} valida que el texto tenga longitud de 1</li>
	 * <li>{@link Long} Valida el tamaño máximo de dígitos</li>
	 * <li>{@link BigInteger} Valida el tamaño máximo de dígitos</li>
	 * <li>{@link Integer} Valida el tamaño máximo de dígitos</li>
	 * <li>{@link Short} Valida el tamaño máximo de dígitos</li>
	 * <li>{@link GregorianCalendar} Valida que el formato se cumpla</li>
	 * <li>{@link Date}  Valida que el formato se cumpla</li>
	 * </ul>
	 * 
	 * @param type Clase de tipo básico
	 * @param field1 Campo al que se le extraerán las validaciones
	 * @param value Texto que contiene el valor
	 * @return Objeto concreto
	 * @throws ActualizarDesdeSIRCException
	 * @throws ParseException
	 */
	public static Object parseValue(Class<?> type, Field field1, String value) throws ActualizarDesdeSIRCException, ParseException {		
		
		//It looks for specification annotations
		if (type.equals(String.class) || type.equals(Character.class)) {
			int lenght;
			Annotation a;
			if (type.equals(Character.class)) {
				lenght = 1;
			} else {
				a = field1.getAnnotation(Column.class);
				if (a != null) {
					Column c = (Column) a;
					lenght = c.length();
				} else {
					lenght = defaultMaxStringLenght;
				}
			}
			a = field1.getAnnotation(ModelChecker.class);
			if (a != null) {
				ModelChecker ec = (ModelChecker)a;
				if (ec.removeAccents()) {
					value = ActualizarDesdeSIRCPatterns.removeAccents(value);
				}
				if (ec.forceUpperCase()) {
					value = value.toUpperCase();
				}
				if (ec.validarEstado()) {
					value = forzarValorDeEstado(value);
				}
			}
			String rval = ActualizarDesdeSIRCPatterns.parseString(value, lenght);
			if (type.equals(Character.class)) {
				return new Character(rval.charAt(0));
			} else {
				return rval;
			}
		} else if (
				type.equals(Long.class) || 
				type.equals(BigInteger.class) ||
				type.equals(Integer.class) ||
				type.equals(Short.class)) {
			
			int sqlLenght;
			Annotation a = field1.getAnnotation(ModelChecker.class);
			if (a != null) {
				ModelChecker c = (ModelChecker) a;
				sqlLenght = c.numberLenght();
				if (sqlLenght == 0)
					throw new ActualizarDesdeSIRCException("Todos los tipos numEricos deben tener la anitaciOn @EJFChecker(numberLenght=x) definiendo en x el nUmero mAximo de dIgitos");
			} else {
				throw new ActualizarDesdeSIRCException("Todos los tipos numEricos deben tener la anotaciOn @EJFChecker(numberLenght=x) definiendo en x el nUmero mAximo de dIgitos");
			}
			Long rval = ActualizarDesdeSIRCPatterns.parseLong(value, sqlLenght);
			if (type.equals(Long.class)) {
				return rval;
			} else if (type.equals(BigInteger.class)) {
				return new BigInteger(value);
			} else if (type.equals(Integer.class)) {
				return new Integer(value);
			} else if (type.equals(Short.class)) {
				return new Short(value);
			}
		} else if (type.equals(GregorianCalendar.class) || type.equals(Date.class)) {
			Annotation a = field1.getAnnotation(ModelChecker.class);
			if (a != null) {
				ModelChecker t = (ModelChecker)a;
				
				if (t.format().length() == 0)
					throw new ActualizarDesdeSIRCException("Todos los tipos GregorianCalendar o Date deben tener la anotaciOn @EJFChecker(format=x) donde x es el formato esperado, por ejemplo HH:mm:ss");
				
				if (type.equals(GregorianCalendar.class)) {
					return DateOperations.parseDate(value, t.format());
				} else {
					return DateOperations.parseDate(value, t.format()).getTime();
				}
			} else {
				throw new ActualizarDesdeSIRCException("Todos los tipos GregorianCalendar o Date deben tener la anotaciOn @EJFChecker");
			}
		} else {
			return null;
		}
		return null;
	}

	/**
	 * <p>Agrega algo de inteligencia para convertir el texto de entrada a uno de:
	 * <ul>
	 * <li>VALIDO</li>
	 * <li>ANOMALO VALIDO</li>
	 * <li>INVALIDO
	 * </ul>
	 * </p>
	 * @param value Texto en mayúsculas y sin acentos
	 * @return texto estandarizado
	 */
	private static String forzarValorDeEstado(String value) {
		if (value.contains("INVALIDO") || value.contains("IVALIDO"))
			return "INVALIDO";
		if (value.contains("ANOMALO") || value.contains("ANMALO") || value.contains("AOMALO"))
			return "ANOMALO VALIDO";
		if (value.contains("VALIDO") || value.contains("VAIDO") || value.contains("VALID"))
			return "VALIDO";
		return "NO IDENTIFICADO";
	}
}
