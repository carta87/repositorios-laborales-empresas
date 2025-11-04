package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.Estados;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class CamposRCXDao extends JpaGenericController<CamposRCX> implements ICamposRCXDao {

    private static final Logger LOG = Logger.getLogger(CamposRCXDao.class.getName());
    private static final long serialVersionUID = -5236927879959403438L;
    Query q;

    EntityManager em = this.getEntityManager();
    List<CamposRCX> listCamposRCX = null;

    public CamposRCXDao() {
        super(CamposRCX.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<CamposRCX> buscarCamposPorId(Integer idCampo) {
        StringBuffer Hql = new StringBuffer();
        listCamposRCX = new ArrayList<CamposRCX>();
        try {
            Hql.append(" select c from CamposRCX c where c.idCampo=:idCampo ");
            q = em.createQuery(Hql.toString());
            q.setParameter("idCampo", idCampo);

            listCamposRCX = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listCamposRCX;
    }

    @Override
    public CamposRCX obtenerCampoPorId(Integer idCampo) {
        // TODO Auto-generated method stub
        List<CamposRCX> result = null;
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select c from CamposRCX c where c.idCampo=:idCampo ");
            q.setParameter("idCampo", idCampo);
            result = q.getResultList();
            if (result.size() == 0) {
                return null;
            } else {
                return (CamposRCX) result.get(0);
            }
        } finally {
            em.close();
        }
    }

}
