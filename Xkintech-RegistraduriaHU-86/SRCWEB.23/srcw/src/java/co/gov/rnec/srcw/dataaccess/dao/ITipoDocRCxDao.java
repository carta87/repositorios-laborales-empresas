package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.TipoDocRCx;

public interface ITipoDocRCxDao {
	
	public List<TipoDocRCx> buscarTipoDocumentoPadreRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	public List<TipoDocRCx> buscarTipoDocumentoInscritoRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	public List<TipoDocRCx> buscarTipoDocumentoDeclaranteRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
	public List<TipoDocRCx> buscarTipoDocumentoTestigosRCN(String tipoRC,  String codImplicados, String codTipoEventoRCx, boolean aplica);
        
        /**
         * Metodo que realiza la consulta del listado de tipos de documento, filtrando por su tipo, el tipo de evento
         * y si aplica. 
         * <p>
         * Carlos D. Escobar
         * <p>
         * 23/08/2019
         * @param tipoRC Tipo de RCx que se desea consultar
         * @param codTipoEventoRCx Codigo del tipo de evento a consultar
         * @param aplica booleano para consultar si aplica o no
         * @return Listado de {@code TipoDocRCx}
         */
        public List<TipoDocRCx> buscarTipoDocumentoRCN(String tipoRC, String codTipoEventoRCx, boolean aplica);
}
