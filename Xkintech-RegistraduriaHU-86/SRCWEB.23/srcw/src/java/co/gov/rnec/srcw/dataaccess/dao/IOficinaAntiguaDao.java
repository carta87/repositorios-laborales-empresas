package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import java.util.Map;
import org.primefaces.model.SortOrder;

public interface IOficinaAntiguaDao {
	
	public List<Oficinaantiguo>buscarTodos();
	public List<Oficinaantiguo> buscarOficinaAntiguaPorId(String codOficina);
	public Oficinaantiguo buscarOficinaAntiguaPorIds(String codOficina);
        public List<Oficinaantiguo> traerOficinasLazyDataModel(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters);
	
}
