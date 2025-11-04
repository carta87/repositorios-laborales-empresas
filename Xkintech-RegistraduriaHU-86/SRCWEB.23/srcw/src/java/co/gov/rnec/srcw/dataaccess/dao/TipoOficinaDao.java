package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import javax.persistence.EntityManager;

import javax.persistence.Query;

import co.gov.rnec.srcw.model.TipoOficina;

public class TipoOficinaDao extends JpaGenericController<TipoOficina> implements ITipoOficinaDao {

    Query query;

    public TipoOficinaDao() {
        super(TipoOficina.class);
    }

    @Override
    public List<TipoOficina> buscarTodos() {
        EntityManager em = this.getEntityManager();
        List<TipoOficina> Tipooficina = null;
        try {
            query = em.createQuery(" select o from TipoOficina o ");
            Tipooficina = query.getResultList();
        } finally {
            em.close();
        }
        return Tipooficina;
    }

    @Override
    public List<TipoOficina> buscarTiposOficinaPorMultiplesTipos(String[] tiposOficina) {
        String namedQuery = "TipoOficina.findByMultipleTipoOficina";
        String[] parameterNames = {"tiposOficina"};
        Object[] parameterValues = {tiposOficina};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }

}
