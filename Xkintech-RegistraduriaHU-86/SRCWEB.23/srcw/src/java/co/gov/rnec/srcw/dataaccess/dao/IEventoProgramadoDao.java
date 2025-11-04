package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.EventosProgramados;
import java.util.List;

/**
 * @author Harold Andrés Alzate Betancur
 * <p>Fecha de Creación: 19/12/2022</p>
 */
public interface IEventoProgramadoDao {
    
    public EventosProgramados obtenerEventoProgramadoPorCodigo(String codigo);
    
    public List<EventosProgramados> buscarTodos();

    public List<EventosProgramados> buscarEventosProgramadosFiltro(String nombreEvento, String expresion);
}
