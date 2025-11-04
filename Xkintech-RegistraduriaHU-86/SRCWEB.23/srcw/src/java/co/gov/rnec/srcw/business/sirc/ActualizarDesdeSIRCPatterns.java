package co.gov.rnec.srcw.business.sirc;

import java.text.ParseException;
import java.util.regex.Pattern;

import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCFileDescriptor.ActualizarDesdeSIRCFileType;
import co.gov.rnec.srcw.utilities.DateOperations;

/**
 * <p>Clase encargada de validar los textos que tiene un formato dado.<br>
 * Nota: Esta clase no tiene constructor porque se sus métodos se usan de forma estática.
 * <br>
 * Esta clase delega a {@link DateOperations} las validaciones que tiene
 * que ver con fechas. 
 * </p>
 * @author ejfdelgado
 *
 */
public class ActualizarDesdeSIRCPatterns {

	/**
	 * Define el patrón que se usará para validar un número
	 */
	static Pattern numericDataPattern = Pattern.compile("(\\d+)");
	/**
	 * Campo que se usa para almacenar el sufijo de un archivo no procesado
	 */
	public static String notProcessedSuffix = "";
	/**
	 * Campo que se usa para almacenar el sufijo de un archivo procesado correctamente
	 */
	public static String processedSuffix = "";
	
	/**
	 * Valida e interpreta el nombre del archivo que proviene de MORPHO así:
	 * <ul>
	 * <li>Valida que tenga el formato de fecha ddMMyyyy. (Nota: se requiere en inglés)</li>
	 * <li>Valida que esté asociado a una tabla por medio del método {@link #guessFileType(String)}</li>
	 * <li>Valida que el archivo no esté ya procesado</li> 
	 * </ul>
	 * 
	 * @param fileName Path del archivo que se va a cargar.
	 * @return Descriptor del archivo.
	 * @throws ParseException Cuando el archivo no cumple el formato.
	 */
	public static ActualizarDesdeSIRCFileDescriptor computeFileDescriptor(String fileName) throws ParseException {
		ActualizarDesdeSIRCFileDescriptor desc;
		desc = new ActualizarDesdeSIRCFileDescriptor();
		DateOperations.parseDate(fileName.split("\\.")[0].split("_")[1], "ddMMyyyy");
		desc.fileType = guessFileType(fileName);
		desc.isProcessed =  (fileName.contains(processedSuffix) || fileName.contains(notProcessedSuffix));
		desc.processSuccessful = fileName.contains(processedSuffix);
		//Edgar Delgado agregO esto el 15 de noviembre del 2013
		if (!fileName.toLowerCase().endsWith(".txt"))
			throw new ParseException("El archivo no termina con la extensiOn .txt", 0);
		return desc;
	}
	
	/**
	 * Retorna el nombre que se le debe asignar al archivo después de que se proceso exitosamente.
	 * 
	 * @param in Nombre antiguo del archivo.
	 * @return Nombre que debe tener el archivo.
	 */
	public static String getProcessedName(String in) {
		System.out.println("in="+in);
		String[] tokens = in.split("\\.");
		String ans;
		ans = tokens[0]+processedSuffix;
		for (int i=1; i<tokens.length; i++) {
			ans+="."+tokens[i];
		}
		return ans;
	}
	
	/**
	 * Retorna el nombre que se le debe asignar al archivo después de que se proceso pero falló.
	 * 
	 * @param in Nombre antiguo del archivo.
	 * @return Nombre que debe tener el archivo.
	 */
	public static String getNotProcessedName(String in) {
		String[] tokens = in.split("\\.");
		String ans;
		ans = tokens[0]+notProcessedSuffix;
		for (int i=1; i<tokens.length; i++) {
			ans+="."+tokens[i];
		}
		return ans;
	}
	
	/**
	 * Encuentra la enumeración {@link ActualizarDesdeSIRCFileType} asociada al nombre del archivo
	 * dependiendo de si el archivo comienza con rcnnuip, rcnnip, rcm, rcd o ti.
	 * Si no encuentra ninguna coincidencia lanza una exepción.
	 * 
	 * @param fileName Nombre del archivo.
	 * @return Valor de la enumeración {@link ActualizarDesdeSIRCFileType}.
	 * @throws ParseException Cuando no se puede deducir la enumeración.
	 */
	private static ActualizarDesdeSIRCFileType guessFileType(String fileName) throws ParseException {
		fileName = fileName.toLowerCase();
		if (fileName.startsWith("rcnnuip_"))
			return ActualizarDesdeSIRCFileType.RCNNUIP_TYPE;
		if (fileName.startsWith("rcnnip_"))
			return ActualizarDesdeSIRCFileType.RCNNIP_TYPE;
		if (fileName.startsWith("rcm_"))
			return ActualizarDesdeSIRCFileType.RCM_TYPE;
		if (fileName.startsWith("rcd_"))
			return ActualizarDesdeSIRCFileType.RCD_TYPE;
		if (fileName.startsWith("ti_"))
			return ActualizarDesdeSIRCFileType.TI_TYPE;
		throw new ParseException("No se pudo deducir el tipo de archivo. Debe ser uno de (rcnnuip, rcnnip, rcm, rcd, ti)", 0);
	}
	
	/**
	 * Se encarga de remover los acentos de un texto.
	 * 
	 * @param value Texto al que se le desea quitar los acentos.
	 * @return Texto sin acentos.
	 */
	public static String removeAccents(String value) {
		
		value = value.replaceAll("á", "a");
		value = value.replaceAll("é", "e");
		value = value.replaceAll("í", "i");
		value = value.replaceAll("ó", "o");
		value = value.replaceAll("ú", "u");
		
		value = value.replaceAll("Á", "A");
		value = value.replaceAll("É", "E");
		value = value.replaceAll("Í", "I");
		value = value.replaceAll("Ó", "O");
		value = value.replaceAll("Ú", "U");
		
		return value;
	}
	
	/**
	 * Verifica que el texto se pueda interpretar como número y que tenga
	 * una longitud máxima.
	 * 
	 * @param text Texto que representa un número.
	 * @param sqlLenght Tamaño máximo que puede tener ese número.
	 * @return Valor numérico del texto.
	 * @throws ParseException Si el texto no representa un número o si no cumple el tamaño máximo.
	 */
	public static Long parseLong(String text, int sqlLenght) throws ParseException {
		if (!text.matches("\\d{1,"+(sqlLenght)+"}"))
			throw new ParseException(text+" no cumple la longitud sqlLenght="+sqlLenght, 0);
		return Long.parseLong(text);
	}
	
	/**
	 * Verifica que el texto cumpla con el tamaño máximo de caracteres.
	 * 
	 * @param text Texto que se desea validar.
	 * @param lenght Tamaño máximo permitido.
	 * @return El mismo texto de entrada.
	 * @throws ParseException Si no se cumple el tamaño.
	 */
	public static String parseString(String text, int lenght) throws ParseException {
		if (text.length() > lenght)
			throw new ParseException(text+" debe tener tamanio menor a "+lenght, 0);
		return text;
	}
}
