package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.Notas;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class NotasDao extends JpaGenericController<Notas> implements INotasDao {

    private static final Logger LOG = Logger.getLogger(NotasDao.class.getName());
    Query q;
    List<Notas> listNotas;

    public NotasDao() {
        super(Notas.class);
    }

    @Override
    public List<Notas> obtenerNotasPorTipoDocAntecedente(String tipoDocAntecedente, String tipoRC, String tipoEventoRCx) {
        listNotas = new ArrayList<Notas>();
        StringBuilder Hql = new StringBuilder();
        EntityManager em = this.getEntityManager();
        try {
            Hql.append(" Select n from Notas n inner join n.tipoAntecedenteNotaRCxList tn  ");
            Hql.append(" where tn.codNota.codNota=n.codNota");
            Hql.append(" and tn.tipoDocAntecedente.codTipoDocAntecedente=:tipoDocAntecedente  ");
            Hql.append(" and tn.tipoRC=:tipoRC and tn.tipoEventoRCx.codTipoEventoRCx=:tipoEventoRCx ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoDocAntecedente", tipoDocAntecedente);
            q.setParameter("tipoEventoRCx", tipoEventoRCx);
            q.setParameter("tipoRC", tipoRC);
            listNotas = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listNotas;
    }

}
