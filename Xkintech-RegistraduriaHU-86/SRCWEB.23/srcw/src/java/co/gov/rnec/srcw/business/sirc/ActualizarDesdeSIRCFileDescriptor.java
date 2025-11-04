package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;

/** 
 * <p>Describe un archivo; define el tipo (RCNNUIP, RCNNIP, RCM, RCD, TI) asociado al archivo,
 * adicionalmente lo asocia a la clase de entidad que se encarga de mapearlo
 * a la base de datos.<br>
 * Finalmente, también guarda su estado, es decir si ya fue procesado y si se proceso exitosamente o no. 
 * </p>
 * @author ejfdelgado
 */
public class ActualizarDesdeSIRCFileDescriptor {

	/**
	 * Esta enumeración clasifica los archivos dependiendo la tabla
	 * al que están asociados.
	 * Ademas permiten saber cual es la clase entidad que representa la tabla.
	 * 
	 * @author ejfdelgado
	 *
	 */
	public enum ActualizarDesdeSIRCFileType {
		
		/**
		 * Tipo que asocia la tabla SircRCNNuip
		 */
		RCNNUIP_TYPE(SircRCNNuip.class),
		/**
		 * Tipo que asocia la tabla Vniprcn
		 */
		RCNNIP_TYPE(SircRCNNip.class),
		/**
		 * Tipo que asocia la tabla SircRCM
		 */
		RCM_TYPE(SircRCM.class),
		/**
		 * Tipo que asocia la tabla SircRCD
		 */
		RCD_TYPE(SircRCD.class),
		/**
		 * Tipo que asocia la tabla SircTi
		 */
		TI_TYPE(SircTI.class);
		
		/**
		 * Clase de la entidad asociada a la tabla
		 */
		Class<?> classType;
		
		/**
		 * Constructor sin parámetros
		 */
		ActualizarDesdeSIRCFileType(){
			classType = null;
		}
		
		/**
		 * Constructor que recibe la clase asociada al tipo de archivo
		 * @param o Clase que es la entidad a guardar.
		 */
		ActualizarDesdeSIRCFileType(Class<?> o) {
			classType = o;
		}
		
		/**
		 * Entrega la clase entidad dado el tipo de archivo
		 * @return
		 */
		Class<?> getClassType() {
			return classType;
		}
	};
	
	/**
	 * Define el tipo de archivo y la clase de la entidad que mapea la tabla
	 */
	public ActualizarDesdeSIRCFileType fileType;
	/**
	 * Define si el archivo ya fue procesado o no por el sistema
	 */
	public boolean isProcessed;
	
	/**
	 * Define si después de haberse procesado el archivo fue exitoso o no
	 */
	public boolean processSuccessful;
	
	/**
	 * Convierte a texto los datos relevantes de la clase
	 */
	public String toString() {
		return "ActualizarDesdeSIRCFileDescriptor("+fileType+", processed="+isProcessed+", succed="+processSuccessful+", class="+fileType.getClassType().getName()+")";
	}
}
