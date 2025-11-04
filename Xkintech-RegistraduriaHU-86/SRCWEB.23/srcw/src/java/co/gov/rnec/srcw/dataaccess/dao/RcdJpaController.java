/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Rcd;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

/**
 * <p>Clase genérica para la manipulación de la base de datos sobre la tabla RCD.</p>
 * <p>Fecha de Creación: 15/01/2013</p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class RcdJpaController implements Serializable {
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
            if (RcdJpaController.emf == null) {
                RcdJpaController.emf = Persistence.createEntityManagerFactory("srcwPU");
            }
            
            return emf.createEntityManager();
        } catch (Exception e) {
            System.out.println(new Date() + " - RcdJpaController - Error al crear el entitymanager: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            /*if (emf != null && emf.isOpen()) {
                emf.close();
            }*/
        }
    }

    /**
     * <p>
     * Busca un registro sobre la tabla RCD con el serial, la clase y el número 
     * del documento del fallecido y una fecha de inscripción dadas.
     * </p>
     * @param serial serial del registro civil de defunción registrado.
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param fechaInscripcion fecha de inscripción del registro civil de defunción.
     * @param registrosMostrar cantidad de registros a mostrar
     * @return objeto Rcd con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public Rcd buscarRcd(String serial, String claseDocIdentidadFallecido, 
            String numDocIdentidadFallecido, String fechaInscripcion, int registrosMostrar) {
        Rcd rcd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT r FROM Rcd r WHERE r.serial = :serial AND " + 
                    "r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND " + 
                    "r.numDocIdentidadfallecido = :numDocIdentidadfallecido AND " + 
                    "r.fechaInscripcion = :fechaInscripcion");
            q.setParameter("serial", serial);
            q.setParameter("claseDocIdentidadFallecido", claseDocIdentidadFallecido);
            q.setParameter("numDocIdentidadfallecido", numDocIdentidadFallecido);
            q.setParameter("fechaInscripcion", fechaInscripcion);
            
            q.setMaxResults(registrosMostrar);
            q.setFirstResult(1);
            
            List<Rcd> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                rcd = registros.get(0);
            }
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return rcd;
    }

    /**
     * <p>
     * Busca un registro sobre la tabla RCD con el serial dado.
     * </p>
     * @param serial serial del registro civil de defunción registrado.
     * @return objeto Rcd con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public Rcd buscarRcd(String serial) {
        Rcd rcd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT r FROM Rcd r WHERE r.serial = :serial");
            q.setParameter("serial", serial);
            
            q.setMaxResults(1);
            
            List<Rcd> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                rcd = registros.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return rcd;
    }

    /**
     * <p>
     * Busca un registro sobre la tabla RCD con la clase y el número 
     * del documento del fallecido.
     * </p>
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param registrosMostrar cantidad de registros a mostrar
     * @return objeto Rcd con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public Rcd buscarRcd(String claseDocIdentidadFallecido, String numDocIdentidadFallecido, 
            int registrosMostrar) {
        Rcd rcd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido "
                    + "AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido");
            q.setParameter("claseDocIdentidadFallecido", new ClaseDoc(claseDocIdentidadFallecido));
            q.setParameter("numDocIdentidadFallecido", numDocIdentidadFallecido);
            
            q.setMaxResults(registrosMostrar);
            q.setFirstResult(1);
            
            List<Rcd> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                rcd = registros.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return rcd;
    }
}
