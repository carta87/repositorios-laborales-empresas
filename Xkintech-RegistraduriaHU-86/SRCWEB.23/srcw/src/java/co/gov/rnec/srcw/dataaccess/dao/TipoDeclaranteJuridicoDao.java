package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.Implicados;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class TipoDeclaranteJuridicoDao extends JpaGenericController<TipoDeclaranteJuridico> implements ITipoDeclaranteJuridicoDao {

    private static final Logger LOG = Logger.getLogger(TipoDeclaranteJuridicoDao.class.getName());
    private static final long serialVersionUID = 1L;
    Query q;
    List<TipoDeclaranteJuridico> listTipoDocRCx = null;

    public TipoDeclaranteJuridicoDao() {
        super(TipoDeclaranteJuridico.class);
    }

    /**
     * Consulto la tabla TipoDeclaranteJuridico y realizo un join con la tabla
     * TipoDeclaranteJuridicoRCx para obtener la lista de la clase de documento
     * para el declarante juridico
     */
    @Override
    public List<TipoDeclaranteJuridico> buscarTipoDocumentoDeclaranteJuridicoRCN(
            String tipoRC, String codTipoEventoRCx, boolean aplica) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        listTipoDocRCx = new ArrayList<TipoDeclaranteJuridico>();
        Implicados implicados = new Implicados();
        TipoEventoRCx tipoEvento = new TipoEventoRCx();
        try {
            Hql.append(" select t from TipoDeclaranteJuridico t inner join t.tipoDeclaranteJuridicoRCxList tj where  ");
            Hql.append(" tj.tipoDeclaranteJuridico.codTipoDeclaranteJuridico=t.codTipoDeclaranteJuridico and ");
            Hql.append(" tj.tipoEventoRCx.codTipoEventoRCx=:codTipoEventoRCx  and tj.tipoRC=:tipoRC ");
            Hql.append(" and tj.aplica=:aplica ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoRC", tipoRC);
            q.setParameter("codTipoEventoRCx", codTipoEventoRCx);
            q.setParameter("aplica", aplica);
            listTipoDocRCx = q.getResultList();
        }  catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listTipoDocRCx;
    }

}
