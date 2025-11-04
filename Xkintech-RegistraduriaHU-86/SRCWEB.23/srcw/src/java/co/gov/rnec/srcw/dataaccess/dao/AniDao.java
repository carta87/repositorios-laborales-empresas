package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Ani;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dao que se encarga de las operaciones con la tabla ani
 * @author Mauricio Tascon
 */
public class AniDao extends JpaGenericController<Ani> implements IAniDao {

    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(AniDao.class.getName());
    /**
     * Objeto query
     */
    Query q;
    /**
     * EntityManager que genera las transacciones con la base de datos
     */
    EntityManager em = this.getEntityManager();

    /**
     * Constructor
     */
    public AniDao() {
        super(Ani.class);
    }

    /**
     * Busca por inscrito a partir de un nuip
     * @param aNINuip
     * @return 
     */
    @Override
    public Ani buscarporNuipInscrito(Long aNINuip) {
        List result;
        StringBuffer Hql = new StringBuffer();

        Hql.append(" SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip and  ");
        Hql.append(" and vIGId ");
        Hql.append(" in( ");
        Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CERO") + "', ");
        Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_DOCE") + "', ");
        Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CATORCE") + "',  ");
        Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_VEINTIUNO") + "', ");
        Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CINCUENTA_Y_UNO") + "'  ");
        Hql.append(" ) ");
        try {
            q = em.createQuery(Hql.toString());
            q.setParameter("aNINuip", aNINuip);
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Ani) result.get(0);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Busca por nuip
     * @param aNINuip
     * @return 
     */
    @Override
    public Ani buscarporNuip(Long aNINuip) {
        List result;
        StringBuffer Hql = new StringBuffer();

        Hql.append(" SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip ");
        q = em.createQuery(Hql.toString());
        q.setParameter("aNINuip", aNINuip);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Ani) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    /**
     * Busca implicados por nuip
     * @param aNINuip
     * @return 
     */
    @Override
    public List<Ani> buscarporNuipImplicados(Long aNINuip) {
        List<Ani> result = null;
        result = new ArrayList<Ani>();
        StringBuffer Hql = new StringBuffer();

        try {
            Hql.append(" SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip ");
            Hql.append(" and vIGId ");
            Hql.append(" in( ");
            Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CERO") + "', ");
            Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_DOCE") + "', ");
            Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CATORCE") + "',  ");
            Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_VEINTIUNO") + "', ");
            Hql.append(" '" + PropertyGetter.getIntegerProperty("ESTADO_CINCUENTA_Y_UNO") + "'  ");
            Hql.append(" ) ");

            q = em.createQuery(Hql.toString());
            q.setParameter("aNINuip", aNINuip);
            result = q.getResultList();
        } catch (Exception e) {
           LOG.log(Level.SEVERE, null,e);
        }finally{
            em.close();
        }
        return result;
    }

    /**
     * Busca en ani por nuip
     * @param nuip
     * @return 
     */
    @Override
    public Ani buscarAniPorNUIP(Long nuip) {
        long tiempoIni=System.currentTimeMillis();
        String namedQuery = "Ani.findByANINuip";
        String[] parameterNames = {"aNINuip"};
        Object[] parameterValues = {nuip};
        long tiempoIni2=System.currentTimeMillis()-tiempoIni;
        List<Ani> found = findQuery(namedQuery, parameterNames, parameterValues);
        long tiempoIni3=System.currentTimeMillis()-tiempoIni2;
        if (found != null && !found.isEmpty()) {
            return found.get(0);
        } else {
            return null;
        }
    }

}