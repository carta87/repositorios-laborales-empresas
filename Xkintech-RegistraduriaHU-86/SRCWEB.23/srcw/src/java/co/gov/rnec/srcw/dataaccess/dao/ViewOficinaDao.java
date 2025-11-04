package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.ViewOficina;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class ViewOficinaDao extends JpaGenericController<ViewOficina> implements IViewOficinaDao {

    private static final Logger LOG = Logger.getLogger(ViewOficinaDao.class.getName());
    private static final long serialVersionUID = 1L;
    Query q;

    List<ViewOficina> oficina = null;

    public ViewOficinaDao() {
        super(ViewOficina.class);
    }

    @Override
    public List<ViewOficina> buscarTodos() {
        EntityManager em = this.getEntityManager();
        oficina = new ArrayList<ViewOficina>();
        try {
            em.getTransaction().begin();
            q = em.createQuery(" select o from ViewOficina o ");
            oficina = q.getResultList();
            em.getTransaction().commit();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return oficina;

    }

    @Override
    public ViewOficina buscarPorId(String codOficina) {
        EntityManager em = this.getEntityManager();
        List result;
        q = em.createQuery(" select o from ViewOficina o where o.codOficina=:codOficina ");
        q.setParameter("codOficina", codOficina);
        try {
            result = q.getResultList();
            if (result.size() == 0) {
                return null;
            } else {
                return (ViewOficina) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    @Override
    public ViewOficina buscarPorDes(String descripcion) {
        EntityManager em = this.getEntityManager();
        List result;
        q = em.createQuery(" select o from ViewOficina o where o.descripcion=:descripcion ");
        q.setParameter("descripcion", descripcion);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (ViewOficina) result.get(0);
            }
        } finally {
            em.close();
        }

    }

}
