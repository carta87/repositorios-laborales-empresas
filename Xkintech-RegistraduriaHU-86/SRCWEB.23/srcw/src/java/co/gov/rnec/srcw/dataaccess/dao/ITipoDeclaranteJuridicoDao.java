package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;

public interface ITipoDeclaranteJuridicoDao {
	
	
public List<TipoDeclaranteJuridico> buscarTipoDocumentoDeclaranteJuridicoRCN(String tipoRC, String codTipoEventoRCx, boolean aplica); 
		
}	