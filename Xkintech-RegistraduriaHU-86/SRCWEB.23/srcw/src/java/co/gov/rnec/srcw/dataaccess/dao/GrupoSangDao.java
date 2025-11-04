/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.GrupoSang;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

public class GrupoSangDao extends JpaGenericController<GrupoSang> implements IGrupoSangDao {

    EntityManager em = this.getEntityManager();

    public GrupoSangDao() {
        super(GrupoSang.class);
    }

    @Override
    public List<GrupoSang> consultarGrupoSanguineo() {
        String consulta = "SELECT DISTINCT new co.gov.rnec.srcw.model.GrupoSang(g.grupoSangPK.grupoSang,'','') FROM GrupoSang g ORDER BY g.grupoSangPK.grupoSang ASC";
        Query query = em.createQuery(consulta);
        if (!query.getResultList().isEmpty()) {
            return query.getResultList();
        }
        return null;
    }

    @Override
    public List<GrupoSang> consultarFactorRh() { 
        String consulta = "SELECT DISTINCT new co.gov.rnec.srcw.model.GrupoSang('',g.grupoSangPK.factorRh,'') FROM GrupoSang g ORDER BY g.grupoSangPK.factorRh ASC";
        Query query = em.createQuery(consulta);
        if (!query.getResultList().isEmpty()) {
            return query.getResultList();
        }
        return null;
    }

}
