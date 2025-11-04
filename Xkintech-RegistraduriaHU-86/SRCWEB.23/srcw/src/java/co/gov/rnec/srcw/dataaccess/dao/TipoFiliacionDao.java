package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.TipoFiliacion;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class TipoFiliacionDao extends JpaGenericController<TipoFiliacion> implements ITipoFiliacionDao {

    private static final Logger LOG = Logger.getLogger(TipoFiliacionDao.class.getName());
    Query q;
    List<TipoFiliacion> listTipoFiliacion = null;

    public TipoFiliacionDao() {
        super(TipoFiliacion.class);
    }

    @Override
    public List<TipoFiliacion> ObtenerTodos() {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoFiliacion = new ArrayList<TipoFiliacion>();
        try {
            q = em.createQuery(" from TipoFiliacion ");
            listTipoFiliacion = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listTipoFiliacion;
    }

}
