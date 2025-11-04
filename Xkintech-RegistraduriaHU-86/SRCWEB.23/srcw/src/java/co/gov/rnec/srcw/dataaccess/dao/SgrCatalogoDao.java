/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.NoResultException;
import javax.persistence.Query;

/**
 * Dao del modelo {@see co.gov.rnec.srcw.model.sgr.SgrCatalogo SgrCatalogo}
 * 
 * @author José Polo - 17/10/2018
 */
public class SgrCatalogoDao extends JpaGenericController<SgrCatalogo> {

    public SgrCatalogoDao() {
        super(SgrCatalogo.class);
    }

    /**
     * Busca un registro en la tabla {@code SGR_CATALAGO} a traves del codigo.
     * @param codigo String que indica el codigo mediante el cual se encuentra 
     * registrado el tipo de documento
     * 
     * @return el catalogo correspondiente al codigo enviado.
     */
    public SgrCatalogo buscarPorCodigo(String codigo) {
        try {
            Query query = this.getEntityManager().createQuery("SELECT c FROM "
                    + "SgrCatalogo c "
                    + "WHERE c.codigo = :codigo",
                    SgrCatalogo.class);
            query.setParameter("codigo", codigo);
            return (SgrCatalogo) query.getSingleResult();
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

    /**
     * Metodo que genera lista de todos los estados de SgrCatalogo para filtro 
     * para Consultar Usuarios con diferentes estados
     * 
     * <p>sergio.portilla - Fecha de Creación: 23/11/2018</p>
     * 
     * @return Lista con todos los estados de SgrCatalogo
     */
    public List<SgrCatalogo> buscarTodos() {
        List<SgrCatalogo> estados = new ArrayList<SgrCatalogo>();
        try {
            Query q = this.getEntityManager().createQuery(" SELECT b FROM SgrCatalogo b ");
            estados.addAll(q.getResultList());
            return estados;
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

}
