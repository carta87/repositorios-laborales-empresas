package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import javax.persistence.EntityManager;

import javax.persistence.Query;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import java.math.BigInteger;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.primefaces.model.SortOrder;

/**
 *
 * @author Mauricio Tascon
 */
public class OficinaAntiguaDao extends JpaGenericController<Oficinaantiguo> implements IOficinaAntiguaDao {

    private static final Logger LOG = Logger.getLogger(OficinaAntiguaDao.class.getName());
    private static final long serialVersionUID = 11000011L;
    Query q;

    public OficinaAntiguaDao() {
        super(Oficinaantiguo.class);
    }

    @Override
    public List<Oficinaantiguo> buscarTodos() {
        EntityManager em = this.getEntityManager();
        List<Oficinaantiguo> listOficinaAntigua = null;
        try {
            em.getTransaction().begin();
            q = em.createQuery(" select o from Oficinaantiguo o ");
            listOficinaAntigua = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            em.getTransaction().rollback();
            em.clear();
        } finally {
            em.close();
        }

        return listOficinaAntigua;

    }

    @Override
    public List<Oficinaantiguo> buscarOficinaAntiguaPorId(String codOficina) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        List<Oficinaantiguo> listOficinaAntigua = null;
        try {
            em.getTransaction().begin();
            Hql.append(" select o from Oficinaantiguo o where o.codOficina LIKE:codOficina ");
            q = em.createQuery(Hql.toString());
            q.setParameter("codOficina", "%" + codOficina + "%");
            listOficinaAntigua = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            em.getTransaction().rollback();
            em.clear();
        } finally {
            em.close();
        }
        return listOficinaAntigua;
    }

    @Override
    public Oficinaantiguo buscarOficinaAntiguaPorIds(String codOficina) {
        List result;
        EntityManager em = this.getEntityManager();
        q = em.createQuery(" select o from Oficinaantiguo o where o.codOficina=:codOficina ");
        q.setParameter("codOficina", codOficina);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Oficinaantiguo) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    /**
     * Busca y devuelve la oficina antigua equivalente a una oficina actual
     *
     * @param oficinaActual La oficina actual a comparar
     * @return La oficina antigua equivalente encontrada
     */
    public Oficinaantiguo obtenerOficinaAntiguaEquivalente(Oficina oficinaActual) {
        String codigoOficinaActual = oficinaActual.getCodOficina();
        String namedQuery = "Oficinaantiguo.findByCodOficinaE";
        String[] parametros = {"codOficinaE"};
        Object[] valores = {codigoOficinaActual};
        List<Oficinaantiguo> oficinasAntiguasEncontradas = findQuery(namedQuery, parametros, valores);
        if (oficinasAntiguasEncontradas != null && !oficinasAntiguasEncontradas.isEmpty()) {
            Oficinaantiguo oficinaAntiguaEncontrada = oficinasAntiguasEncontradas.get(0);
            return oficinaAntiguaEncontrada;
        }
        return null;
    }

    /**
     * Traer oficinas con el modelo de filtros y cargue paginado
     *
     * @param first
     * @param pageSize
     * @param sortField
     * @param sortOrder
     * @param filters
     * @return El listado que retorna la consulta con los filtros
     */
    @Override
    public List<Oficinaantiguo> traerOficinasLazyDataModel(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters) {
        try {
            StringBuilder sbQuery = new StringBuilder("SELECT * FROM oficinaAntiguo");
            if (filters != null && !filters.isEmpty()) {
                sbQuery.append(" WHERE ");
                Set<String> keys = filters.keySet();
                for (String s : keys) {
                    if (filters.get(s) != null && filters.get(s).length() <= 2) {
                        return null;
                    }
                    if (!s.contains(".")) {
                        sbQuery.append(s).append(" = '");
                        sbQuery.append(filters.get(s)).append("' AND ");
                    }
                }
            } else {
                return null;
            }
            if (sbQuery.toString().endsWith("WHERE ")) {
                sbQuery.delete(sbQuery.lastIndexOf("WHERE "), sbQuery.length());
            }
            if (sortOrder != null && sortField != null) {
                if (sbQuery.toString().endsWith("AND ")) {
                    sbQuery.delete(sbQuery.lastIndexOf("AND "), sbQuery.length());
                }
                sbQuery.append(" ORDER BY ").append(sortField);
                switch (sortOrder.ordinal()) {
                    case 0:
                        sbQuery.append(" ASC ");
                        break;
                    case 1:
                        sbQuery.append(" DESC ");
                        break;
                }
            }
            if (sbQuery.toString().endsWith("AND ")) {
                sbQuery.delete(sbQuery.lastIndexOf("AND "), sbQuery.length());
            }
            sbQuery.append(" LIMIT ").append(first).append(",").append(pageSize);
            List<Oficinaantiguo> ofList = executeNativeQuery(sbQuery.toString(), true, null);
            return ofList;
        } catch (Exception ex) {
            Logger.getLogger(OficinaDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    public int count(Map<String, String> filters) {
        try {
            StringBuilder sbQuery = new StringBuilder("SELECT COUNT(*) FROM oficinaAntiguo");
            if (filters != null && !filters.isEmpty()) {
                sbQuery.append(" WHERE ");
                Set<String> keys = filters.keySet();
                for (String s : keys) {
                    if (filters.get(s) != null && filters.get(s).length() <= 2) {
                        return 0;
                    }
                    if (!s.contains(".")) {
                        sbQuery.append(s).append(" = '");
                        sbQuery.append(filters.get(s)).append("' AND ");
                    }
                }
            } else {
                return 0;
            }
            if (sbQuery.toString().endsWith("WHERE ")) {
                sbQuery.delete(sbQuery.lastIndexOf("WHERE "), sbQuery.length());
            }
            if (sbQuery.toString().endsWith("AND ")) {
                sbQuery.delete(sbQuery.lastIndexOf("AND "), sbQuery.length());
            }
            List conteo = executeNativeQuery(sbQuery.toString(), false, null);
            BigInteger biConteo = (BigInteger) conteo.get(0);
            return biConteo.intValue();
        } catch (Exception ex) {
            Logger.getLogger(OficinaDao.class.getName()).log(Level.SEVERE, null, ex);
            return 0;
        }
    }

}
