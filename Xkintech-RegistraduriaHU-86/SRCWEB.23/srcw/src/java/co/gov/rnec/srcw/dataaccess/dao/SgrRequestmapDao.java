/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrRequestmap;
import java.util.HashMap;
import java.util.List;
import javax.persistence.Query;

/**
 * Dao de la entidad {@see co.gov.rnec.srcw.model.sgr.SgrRequestmap SgrRequestmap}
 * 
 * @author José Polo - 22/10/2018
 */
public class SgrRequestmapDao extends JpaGenericController<SgrRequestmap>{

    public SgrRequestmapDao() {
        super(SgrRequestmap.class);
    }
   
    /**
     * Trae todos los registros de la tabla {@code SGR_REQUESTMAP} junto con el 
     * estado del rol asociado.
     * 
     * <p>Jose Polo - 22/10/2018</p>
     * @return Una lista de objetos {@see co.gov.rnec.srcw.model.sgr.SgrRequestmap SgrRequestmap}
     * @throws Exception 
     */
    public List<SgrRequestmap> buscarMapaCompleto() throws Exception{
        try {
            Query query = this.getEntityManager().createQuery("SELECT m FROM "
                    + "SgrRequestmap m "
                    + "JOIN FETCH m.idRol r",
                    SgrRequestmap.class);
            return query.getResultList();
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
        
    }
    
    /**
     * Trae las urls junto con los roles que pueden acceder a ellas.
     * 
     * @return Un mapa con las urls y un array con los id de los roles que pueden acceder a ellas.
     * @throws java.lang.Exception
     */
    public HashMap<String, String[]> buscarMapaConRoles() throws Exception{
        try {
            HashMap<String, String[]> mapa = new HashMap<>();
            Query query = this.getEntityManager().createNativeQuery(
                    "SELECT URL, GROUP_CONCAT(IdRol) "
                    + "FROM SGR_REQUESTMAP "
                    + "GROUP BY URL ");
            List<Object[]> respuesta = query.getResultList();
            
            for(Object[] o: respuesta){
                mapa.put((String)o[0], ((String)o[1]).split(","));
            }
            return mapa;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

}
