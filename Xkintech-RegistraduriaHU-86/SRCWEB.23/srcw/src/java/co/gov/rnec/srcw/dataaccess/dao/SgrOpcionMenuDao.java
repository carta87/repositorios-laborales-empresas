/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 *
 * @author José Polo - 18/10/2018
 */
public class SgrOpcionMenuDao extends JpaGenericController<SgrOpcionMenu> {
    
    public SgrOpcionMenuDao(){
        super(SgrOpcionMenu.class);
    }

    public List<SgrOpcionMenu> buscarCabeceras() throws Exception{
        
        EntityManager em = this.getEntityManager();
        try {
            Query q = em.createQuery("SELECT DISTINCT m FROM SgrOpcionMenu m "
                    + "JOIN FETCH m.sgrOpcionMenuList o "
                    + "JOIN FETCH o.sgrOpcionMenuList s "
                    + "WHERE m.idPadre IS NULL ORDER By m.orden, o.orden, s.orden", SgrOpcionMenu.class);

            return q.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }

    }
    
    public List<SgrOpcionMenu> elementosHijos(long idPadre) throws Exception{
        EntityManager em = this.getEntityManager();
        try {
            Query q = em.createQuery("SELECT m FROM SgrOpcionMenu m "
                    + "WHERE m.idPadre = :idPadre ORDER By m.orden", SgrOpcionMenu.class);
            q.setParameter(":idPadre", idPadre);
            return q.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }

    }

}
