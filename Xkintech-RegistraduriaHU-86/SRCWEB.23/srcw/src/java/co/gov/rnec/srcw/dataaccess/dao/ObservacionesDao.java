package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Observacionrc;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class ObservacionesDao extends JpaGenericController<Observaciones> implements IObservacionesDao {

    private static final Logger LOG = Logger.getLogger(ObservacionesDao.class.getName());
    Query q;
    private ObservacionesRCN temp = null;

    public ObservacionesDao() {
        super(Observaciones.class);
    }

    /**
     * Se persisten las observaciones seleccionadas tanto por el usuario como
     * por el sistema
     */
    @Override
    public boolean insertarObservacionesRCN(ObservacionesRCN observacionesRCN) {
        temp = null;
        EntityManager em = this.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(observacionesRCN);
            em.getTransaction().commit();
            return true;
        } catch (Exception io) {
            LOG.log(Level.SEVERE, null, io);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Observaciones> obtenerTodos() {
        List listObservaciones = null;
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        Hql.append("select o from Observaciones o ");
        try {
            q = em.createQuery(Hql.toString());
            listObservaciones = q.getResultList();
        } finally {
            em.close();
        }
        return listObservaciones;
    }

    /**
     * Se obtiene la lista de observaciones para cada campo que requiere
     * asignarle una observacion
     */
    @Override
    public List<Observaciones> obtenerObservaciones() {
        List listObservaciones = null;
        StringBuffer Hql = new StringBuffer();
        EntityManager em = this.getEntityManager();
        Hql.append(" select o from Observaciones o where o.codObservacion ");
        Hql.append(" in( ");
        Hql.append(" '" + PropertyGetter.getConfigProperty("OBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD") + "', ");
        Hql.append(" '" + PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO)") + "', ");
        Hql.append(" '" + PropertyGetter.getConfigProperty("OBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES") + "',  ");
        Hql.append(" '" + PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO_SIN_ANOMALIA)") + "', ");
        Hql.append(" '" + PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)") + "'  ");
        Hql.append(" ) ");
        try {
            q = em.createQuery(Hql.toString());
            listObservaciones = q.getResultList();
        } finally {
            em.close();
        }
        return listObservaciones;
    }

    @Override
    public boolean insertar(Observacionrc observacionrc
    ) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public Observaciones obtenerObservacionesPorId(Integer codigoObservacion) {
        List<Observaciones> result = null;
        EntityManager em = this.getEntityManager();
        q = em.createQuery(" select o from Observaciones o where o.codObservacion=:codObservacion ");
        q.setParameter("codObservacion", codigoObservacion);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Observaciones) result.get(0);
            }
        } finally {
            em.close();
        }

    }

    @Override
    public List<ObservacionesRCD> obtenerObservacionesPorIdRCD(Integer idRCD) {
        List<ObservacionesRCD> result = null;
        EntityManager em = this.getEntityManager();
        q = em.createQuery(" select o from ObservacionesRCD o where o.idRCD=:idRCD ");
        q.setParameter("idRCD", idRCD);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return result;
            }
        } finally {
            em.close();
        }
    }

    @Override
    public List<ObservacionesRCM> obtenerObservacionesPorIdRCM(Integer idRCM) {
        List<ObservacionesRCM> result;
        EntityManager em = this.getEntityManager();
        q = em.createQuery(" select o from ObservacionesRCM o where o.idRCM=:idRCM ");
        q.setParameter("idRCM", idRCM);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return result;
            }
        } finally {
            em.close();
        }
    }

    @Override
    public List<ObservacionesRCN> obtenerObservacionesPorIdRCN(Integer idRCN) {
        List<ObservacionesRCN> result;
        EntityManager em = this.getEntityManager();
        q = em.createQuery(" select o from ObservacionesRCN o where o.idRCN=:idRCN ");
        q.setParameter("idRCN", idRCN);
        try {
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return result;
            }
        } finally {
            em.close();
        }
    }

}
