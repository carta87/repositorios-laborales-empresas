/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.OficinaCertificacion;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * Interface que define los m´¿etodos de acceso a la tabla oficinaCertificacion.
 * 
 * <p>Fecha de creación: 2019-04-25.</p>
 * 
 * @author Leonardo Reyes
 */
public class OficinaCertificacionDao extends JpaGenericController<OficinaCertificacion> implements IOficinaCertificacionDao {
    
    /** Constructor vacio. */
    public OficinaCertificacionDao() {
        super(OficinaCertificacion.class);
    }

    @Override
    public List<String> buscarOficinasUsuario(String usuario) {
        EntityManager em = this.getEntityManager();
        Query q;
        
        try {
            q = em.createQuery("SELECT u.codOficina.codOficina  FROM OficinaCertificacion u WHERE u.login = :login");
            q.setParameter("login", usuario);
            return q.getResultList();
        } finally {
            q = null;
            em = null;
        }
    }
}
