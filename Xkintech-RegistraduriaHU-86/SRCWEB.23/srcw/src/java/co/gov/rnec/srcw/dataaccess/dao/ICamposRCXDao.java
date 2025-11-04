package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;

/**
*
* @author Mauricio Tascon
*/

public interface ICamposRCXDao {
	
	public List<CamposRCX> buscarCamposPorId(Integer idCampo);
	public CamposRCX obtenerCampoPorId(Integer idCampo);
	
}
