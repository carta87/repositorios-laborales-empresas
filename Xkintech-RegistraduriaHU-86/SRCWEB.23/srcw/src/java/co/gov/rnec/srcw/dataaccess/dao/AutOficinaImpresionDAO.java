/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.AutOficinaImpresion;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * <p>Clase DAO para realizar modificaciones sobre la tabla autOficinaImpresion.</p>
 * <p>Fecha de creación: 2016-05-06.</p>
 * @author Leonardo Reyes.
 */
public class AutOficinaImpresionDAO extends JpaGenericController<AutOficinaImpresion> {
    /**
     * Constructor vacío.
     */
    public AutOficinaImpresionDAO() {
        super(AutOficinaImpresion.class);
    }
    
    /**
     * <p>Usado para retirar la autorización de uno o mas registros en la tabla.</p>
     * 
     * @param registros
     *        listado de identificadores del registro a actualizar.
     * 
     * @param usuario
     *        nombre de usuario del sistema quien realiza la operación.
     * 
     * @param motivo
     *        motivo de desautorización.
     * 
     * @return {@code true} si la actualización fue realizada de forma exitosa.
     */
    public boolean retirarAutorizacion(List<Long> registros, String usuario, String motivo) {
        boolean actualizado = false;
        
        EntityManager em = this.getEntityManager();
        
        try {
            em.getTransaction().begin();
            
            Query q;
            
            q = em.createNativeQuery("UPDATE autOficinaImpresion a "
                    + "SET a.modalidad = :modalidad, a.login = :login, a.fechaHora = :fecha, a.motivo = :motivo "
                    + "WHERE a.idAutoriza IN (:registros) ");
            
            q.setParameter("modalidad", PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_NO_AUTORIZADO"));
            q.setParameter("login", usuario);
            q.setParameter("fecha", new Date());
            q.setParameter("motivo", motivo);
            q.setParameter("registros", registros);
            q.executeUpdate();
            
            em.getTransaction().commit();
            
            actualizado = true;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return actualizado;
    }
}
