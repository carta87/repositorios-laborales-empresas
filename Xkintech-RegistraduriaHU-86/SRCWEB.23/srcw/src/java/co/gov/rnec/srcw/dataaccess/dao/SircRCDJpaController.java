/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.SircRCD;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

/**
 * <p>Clase genérica para la manipulación de la base de datos sobre la tabla SircRCD.</p>
 * <p>Fecha de Creación: 22/01/2013</p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class SircRCDJpaController implements Serializable {
    /** Fabrica de manejadores de entidad. */
    private static EntityManagerFactory emf = null;
    
    /**
     * <p>
     * Usado para crear el manejador de entidades usados en la manipulación de la 
     * base de datos.
     * </p>
     * @return objeto EntityManager para realizar operaciones sobre la base de datos.
     */
    public EntityManager getEntityManager() {
        try {
            if (SircRCDJpaController.emf == null) {
                SircRCDJpaController.emf = Persistence.createEntityManagerFactory("srcwPU");
            }
            
            return emf.createEntityManager();
        } catch (Exception e) {
            System.out.println(new Date() + " - SircRCDJpaController - Error al crear el entitymanager: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            /*if (emf != null && emf.isOpen()) {
                emf.close();
            }*/
        }
    }

    /**
     * <p>Busca un registro sobre la tabla SircRCD el serial dado.</p>
     * 
     * @param serial
     * @return objeto SircRCD con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public SircRCD buscarSircRcd(String serial) {
        SircRCD sircRcd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT s FROM SircRCD s WHERE s.serial = :serial");
            q.setParameter("serial", serial);
            
            q.setMaxResults(1);
            
            List<SircRCD> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                sircRcd = registros.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return sircRcd;
    }

    /**
     * <p>
     * Busca un registro sobre la tabla SircRCD con la clase y el número 
     * del documento del fallecido.
     * </p>
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @return objeto SircRCD con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public SircRCD buscarSircRcd(String claseDocIdentidadFallecido, String numDocIdentidadFallecido) {
        SircRCD sircRcd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND " + 
                    "s.numDocIdentidadFallecido = :numDocIdentidadFallecido");
            q.setParameter("claseDocIdentidadFallecido", claseDocIdentidadFallecido);
            q.setParameter("numDocIdentidadFallecido", numDocIdentidadFallecido);
            
            q.setMaxResults(1);
            
            List<SircRCD> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                sircRcd = registros.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return sircRcd;
    }
}
