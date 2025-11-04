package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.Implicados;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class TipoDocRCxDao extends JpaGenericController<TipoDocRCx> implements ITipoDocRCxDao {

    private static final Logger LOG = Logger.getLogger(TipoDocRCxDao.class.getName());
    Query q;
    List<TipoDocRCx> listTipoDocRCx = null;

    public TipoDocRCxDao() {
        super(TipoDocRCx.class);
    }

    @Override
    public List<TipoDocRCx> buscarTipoDocumentoPadreRCN(String tipoRegistro, String idImplicados, String idTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoDocRCx = new ArrayList<TipoDocRCx>();
        Implicados implicados = new Implicados();
        TipoEventoRCx tipoEvento = new TipoEventoRCx();

        try {
            Hql.append(" select t from TipoDocRCx t where t.implicado=:idImplicados and ");
            Hql.append(" t.tipoEventoRCx=:idTipoEventoRCx  and t.tipoRC=:tipoRegistro ");
            Hql.append("  and t.aplica=:aplica ");

            q = em.createQuery(Hql.toString());
            q.setParameter("tipoRegistro", tipoRegistro);

            implicados.setCodImplicados(idImplicados);
            q.setParameter("idImplicados", implicados);

            tipoEvento.setCodTipoEventoRCx(idTipoEventoRCx);
            q.setParameter("idTipoEventoRCx", tipoEvento);

            q.setParameter("aplica", aplica);

            listTipoDocRCx = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listTipoDocRCx;
    }

    @Override
    public List<TipoDocRCx> buscarTipoDocumentoInscritoRCN(String tipoRegistro, String idImplicados, String idTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoDocRCx = new ArrayList<TipoDocRCx>();
        Implicados implicados = new Implicados();
        TipoEventoRCx tipoEvento = new TipoEventoRCx();

        try {
            Hql.append(" select t from TipoDocRCx t where t.implicado=:idImplicados and ");
            Hql.append(" t.tipoEventoRCx=:idTipoEventoRCx  and t.tipoRC=:tipoRegistro ");
            Hql.append("  and t.aplica=:aplica ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoRegistro", tipoRegistro);
            implicados.setCodImplicados(idImplicados);
            q.setParameter("idImplicados", implicados);
            tipoEvento.setCodTipoEventoRCx(idTipoEventoRCx);
            q.setParameter("idTipoEventoRCx", tipoEvento);
            q.setParameter("aplica", aplica);
            listTipoDocRCx = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listTipoDocRCx;
    }

    /**
     * Consulto el tipo de declarante para la persona Natural Se consulta la
     * tabla TipoDocRCx con los parametro
     *
     * @param tipoRegistro(RCN)
     * @param idImplicados
     * @param idTipoEventoRCx(PI)
     * @param aplica true
     * @return
     */
    @Override
    public List<TipoDocRCx> buscarTipoDocumentoDeclaranteRCN(String tipoRegistro, String idImplicados, String idTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoDocRCx = new ArrayList<TipoDocRCx>();
        Implicados implicados = new Implicados();
        TipoEventoRCx tipoEvento = new TipoEventoRCx();

        try {
            Hql.append(" select t from TipoDocRCx t where t.implicado=:idImplicados and ");
            Hql.append(" t.tipoEventoRCx=:idTipoEventoRCx  and t.tipoRC=:tipoRegistro ");
            Hql.append(" and t.aplica=:aplica ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoRegistro", tipoRegistro);
            implicados.setCodImplicados(idImplicados);
            q.setParameter("idImplicados", implicados);
            tipoEvento.setCodTipoEventoRCx(idTipoEventoRCx);
            q.setParameter("idTipoEventoRCx", tipoEvento);
            q.setParameter("aplica", aplica);
            listTipoDocRCx = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listTipoDocRCx;
    }

    @Override
    public List<TipoDocRCx> buscarTipoDocumentoTestigosRCN(String tipoRegistro, String idImplicados, String idTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoDocRCx = new ArrayList<TipoDocRCx>();
        Implicados implicados = new Implicados();
        TipoEventoRCx tipoEvento = new TipoEventoRCx();

        try {
            Hql.append(" select t from TipoDocRCx t where t.implicado=:idImplicados and ");
            Hql.append(" t.tipoEventoRCx=:idTipoEventoRCx  and t.tipoRC=:tipoRegistro ");
            Hql.append("  and t.aplica=:aplica ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoRegistro", tipoRegistro);
            implicados.setCodImplicados(idImplicados);
            q.setParameter("idImplicados", implicados);
            tipoEvento.setCodTipoEventoRCx(idTipoEventoRCx);
            q.setParameter("idTipoEventoRCx", tipoEvento);
            q.setParameter("aplica", aplica);
            listTipoDocRCx = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listTipoDocRCx;
    }

    @Override
    public List<TipoDocRCx> buscarTipoDocumentoRCN(String tipoRC, String codTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        String consulta = "SELECT "
                + "new co.gov.rnec.srcw.model.TipoDocRCx("
                + "td.tipoRC,td.aplica,td.idTipoDocRCx,td.tipoDoc,td.implicado,td.tipoEventoRCx"
                + ") " 
                + "FROM TipoDocRCx td "
                + "WHERE td.tipoRC='" + tipoRC+ "' "
                + "AND td.tipoEventoRCx.codTipoEventoRCx = '" +codTipoEventoRCx + "' "
                + "AND td.aplica=" + aplica + " " 
                + "ORDER BY td.implicado,td.tipoDoc ASC ";
        Query query = em.createQuery(consulta);
        if (!query.getResultList().isEmpty()) {
            return query.getResultList();
        }
        return null;
    }
}
