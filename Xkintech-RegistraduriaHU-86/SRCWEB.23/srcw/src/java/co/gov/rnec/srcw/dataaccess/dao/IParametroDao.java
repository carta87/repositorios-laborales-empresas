package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Parametro;
import java.util.List;

/**
 * @author Harold Andrés Alzate Betancur
 * <p>Fecha de Creación: 15/12/2022</p>
 */
public interface IParametroDao {
    
    public Parametro obtenerParametroPorId(Integer idParametro);
    
    public List<Parametro> buscarTodos();

    public List<Parametro> buscarParametrosFiltro(String valor, String descripcion);
}
