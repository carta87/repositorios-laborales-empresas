package co.gov.rnec.srcw.business.enumeracion;


/**
 * Enum que sirve para la asociación de valores necesarios para la lógica de la aplicación
 * que se deben consultar en ValorTabla y Tabla
 * @author Andrés Aristizábal
 * @since 16-Sep-2014
 */
public enum CodigosTabla {

	TIPO_Estado_Rcn("AU");
	

	private String codigo;

	private CodigosTabla(String codigoValorTabla) {
		this.codigo = codigoValorTabla;
	}

	public String getCodigo() {
		return codigo;
	}

//	public static boolean isTipoDocumentoCarnetExtranjeria(long tipoDocumento) {
//		return tipoDocumento == Long.parseLong(TIPO_DOCUMENTO_CARNET_EXTRANJERIA.getCodigo());
//	}
}
