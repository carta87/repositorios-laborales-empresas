/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 *
 * @author Mauricio Tascon
 */
public class TipoDocAntecedentesDao extends JpaGenericController<TipoDocAntecedente> implements ITipoDocAntecedenteDao {

    private static final Logger LOG = Logger.getLogger(TipoDocAntecedentesDao.class.getName());
    private static final long serialVersionUID = 1L;
    private Query q;
    private List<TipoDocAntecedente> list = null;

    public TipoDocAntecedentesDao() {
        super(TipoDocAntecedente.class);
    }

    @Override
    public List<TipoDocAntecedente> obtenerAntecedentesParaRCN(String tipoRC, String tipoEventoRCx) {
        //String tipoEventoRCx="PI";
        EntityManager em = this.getEntityManager();
        list = new ArrayList<TipoDocAntecedente>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" select t.codTipoDocAntecedente, t.descripcion from TipoDocAntecedente t left join  t.tipoAntecedenteRCxList ta   ");
            Hql.append(" where ta.tipoDocumentoAntecedente.codTipoDocAntecedente=t.codTipoDocAntecedente  ");
            Hql.append(" and ta.tipoRC=:tipoRC and ta.tipoEventoRCx.codTipoEventoRCx =:tipoEventoRCx ");
            q = em.createQuery(Hql.toString());
            q.setParameter("tipoEventoRCx", tipoEventoRCx);
            q.setParameter("tipoRC", tipoRC);
            list = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return list;

    }

}
