package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import javax.persistence.EntityManager;

import javax.persistence.Query;

import co.gov.rnec.srcw.model.Sexo;

public class SexoDao extends JpaGenericController<Sexo> implements ISexoDao {

    Query q;

    public SexoDao() {
        super(Sexo.class);
    }

    @Override
    public List<Sexo> buscarTodos() {
        EntityManager em = this.getEntityManager();
        List<Sexo> sexo = null;
        try {
            q = em.createQuery(" select s from Sexo s WHERE s.estado IS TRUE ");
            sexo = q.getResultList();
            return sexo;
        } finally {
            em.close();
        }

    }

}
