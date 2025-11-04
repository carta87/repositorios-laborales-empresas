package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import java.util.Map;
import org.primefaces.model.SortOrder;

public interface IOficinaDao {

    public List<Oficina> buscarTodos();

    public List<Oficina> buscarOficinaPorId(String codOficina);

    public Oficina obtenerOficinaporId(String codOficina);

    public List<Oficina> traerOficinasLazyDataModel(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters, String[] tiposOficina);

    public int count(Map<String, String> filters);
    
}
