package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.EventosProgramados;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * @author Harold Andrés Alzate Betancur
 * <p>Fecha de Creación: 19/12/2022</p>
 */
public class EventoProgramadoDao extends JpaGenericController<EventosProgramados> implements IEventoProgramadoDao {
    
    private static final Logger LOG = Logger.getLogger(EventoProgramadoDao.class.getName());
    
    Query q;

    /**
     *
     * @param codigo atributo para filtro en la búsqueda
     * @return parametro encontrado
     */
    @Override
    public EventosProgramados obtenerEventoProgramadoPorCodigo(String codigo) {
        EntityManager em = this.getEntityManager();
        List result;
        try {
            q = em.createQuery("SELECT ep FROM EventosProgramados ep WHERE codigo = :codigo");
            q.setParameter("codigo", codigo);
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (EventosProgramados) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    /**
     * Consulta todos los registros existentes en la tabla EventosProgramados
     * @return
     */
    @Override
    public List<EventosProgramados> buscarTodos() {
        List<EventosProgramados> ep = null;
        EntityManager em = this.getEntityManager();
        try {
            q = em.createQuery("SELECT ep FROM EventosProgramados ep");
            ep = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return ep;
    }

    /**
     *
     * @param nombreEvento, atributo para filtrar por el campo nombreEvento
     * @param expresion, atributo para filtrar por el campo expresión
     * @return, lista de parametros encontrados
     */
    @Override
    public List<EventosProgramados> buscarEventosProgramadosFiltro(String nombreEvento, String expresion) {
        List<EventosProgramados> eventsProgramados = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        try {
            StringBuilder sql = new StringBuilder("SELECT ep FROM EventosProgramados ep ");
            if (nombreEvento != null && !nombreEvento.isEmpty()) {
                sql.append("AND nombreEvento LIKE :nombreEvento");
            }
            if (expresion != null && !expresion.isEmpty()) {
                sql.append("AND expresion LIKE :expresion");
            }
            String newString = sql.toString();
            if(newString.contains("AND") && !newString.contains("WHERE")){
                newString = newString.replaceFirst("AND", "WHERE");
            }
            Query query = em.createQuery(newString);
            if (nombreEvento != null && !nombreEvento.isEmpty()) {
                query.setParameter("nombreEvento", "%" + nombreEvento + "%");
            }
            if (expresion != null && !expresion.isEmpty()) {
                query.setParameter("expresion", "%" + expresion + "%");
            }
            eventsProgramados = query.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return eventsProgramados;
    }
}