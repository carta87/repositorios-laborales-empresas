package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;

/**
*
* @author Mauricio Tascon
*/

public interface ITipoDocAntecedenteDao {

	public List<TipoDocAntecedente>obtenerAntecedentesParaRCN(String tipoRC, String tipoEventoRCx );

}
