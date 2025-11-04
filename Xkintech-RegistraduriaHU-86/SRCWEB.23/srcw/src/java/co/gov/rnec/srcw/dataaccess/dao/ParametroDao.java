package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Parametro;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * @author Harold Andrés Alzate Betancur
 * <p>Fecha de Creación: 15/12/2022</p>
 */
public class ParametroDao extends JpaGenericController<Parametro> implements IParametroDao {
    
    private static final Logger LOG = Logger.getLogger(ParametroDao.class.getName());
    
    Query q;

    /**
     *
     * @param idParametro atributo para filtro en la búsqueda
     * @return parametro encontrado
     */
    @Override
    public Parametro obtenerParametroPorId(Integer idParametro) {
        EntityManager em = this.getEntityManager();
        List result;
        try {
            q = em.createQuery("SELECT p FROM Parametro p WHERE id = :idParametro AND editable = 1");
            q.setParameter("idParametro", idParametro);
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Parametro) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    /**
     * Consulta todos los registros existentes en la tabla
     * @return
     */
    @Override
    public List<Parametro> buscarTodos() {
        List<Parametro> parametros = null;
        EntityManager em = this.getEntityManager();
        try {
            q = em.createQuery("SELECT p FROM Parametro p WHERE p.editable = 1");
            parametros = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return parametros;
    }

    /**
     *
     * @param valor, atributo para filtrar por el campo valor
     * @param descripcion, atributo para filtrar por el campo descripcion
     * @return, lista de parametros encontrados
     */
    @Override
    public List<Parametro> buscarParametrosFiltro(String valor, String descripcion) {
        List<Parametro> parametrosEncontrados = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        try {
            StringBuilder sql = new StringBuilder("SELECT p FROM Parametro p WHERE editable = 1 ");
            if (valor != null && !valor.isEmpty()) {
                sql.append("AND valor LIKE :valor");
            }
            if (descripcion != null && !descripcion.isEmpty()) {
                sql.append("AND descripcion LIKE :descripcion");
            }
            Query query = em.createQuery(sql.toString());
            if (valor != null && !valor.isEmpty()) {
                query.setParameter("valor", "%" + valor + "%");
            }
            if (descripcion != null && !descripcion.isEmpty()) {
                query.setParameter("descripcion", "%" + descripcion + "%");
            }
            parametrosEncontrados = query.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return parametrosEncontrados;
    }
}