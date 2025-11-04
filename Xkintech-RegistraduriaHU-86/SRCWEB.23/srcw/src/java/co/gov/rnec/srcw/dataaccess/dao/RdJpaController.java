/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Rd;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

/**
 * <p>Clase genérica para la manipulación de la base de datos sobre la tabla RD.</p>
 * <p>Fecha de Creación: 22/01/2013</p>
 * 
 * @deprecated reemplazada por la case {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Deprecated
public class RdJpaController implements Serializable {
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
            if (RdJpaController.emf == null) {
                RdJpaController.emf = Persistence.createEntityManagerFactory("srcwPU");
            }
            
            return emf.createEntityManager();
        } catch (Exception e) {
            System.out.println(new Date() + " - RdJpaController - Error al crear el entitymanager: " + e.getMessage());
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
     * Busca un registro sobre la tabla RD con la clase y el número 
     * del documento del fallecido y el código de la oficina donde se registró 
     * el reporte.
     * </p>
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param codEntidad código de la entidad que reporta.
     * @param registrosMostrar cantidad de registros a mostrar
     * @return objeto Rd con la información del registro encontrado, 
     *         en caso de no encontrar un registro se retorna null.
     */
    public Rd buscarRd(String claseDocIdentidadFallecido, String numDocIdentidadFallecido, 
            String codEntidad, int registrosMostrar) {
        Rd rd = null;
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido "
                    + "AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido "
                    + "AND r.codOficina = :codOficina");
            q.setParameter("claseDocIdentidadFallecido", claseDocIdentidadFallecido);
            q.setParameter("numDocIdentidadFallecido", numDocIdentidadFallecido);
            q.setParameter("codOficina", codEntidad);
            
            q.setMaxResults(1);
            
            List<Rd> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                rd = registros.get(0);
            }
        } catch (Exception e) {
            System.out.println(new Date() + " - RdJpaController - Error al consultar el reporte de defunción: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return rd;
    }
}
