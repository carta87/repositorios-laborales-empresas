package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.ViewOficina;

/**
*
* @author Mauricio Tascon
*/

public interface IViewOficinaDao {
	
	public List<ViewOficina>buscarTodos();
	public ViewOficina buscarPorId(String codOficina);
	public ViewOficina buscarPorDes(String desc);
}
