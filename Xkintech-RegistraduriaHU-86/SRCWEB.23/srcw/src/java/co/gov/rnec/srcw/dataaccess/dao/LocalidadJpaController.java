/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

/**
 * <p>Clase genérica para la manipulación de la base de datos sobre las tablas de localidad.</p>
 * <p>Fecha de Creación: 15/01/2013</p>
 * 
 * @deprecated reemplazada por la case {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Deprecated
public class LocalidadJpaController implements Serializable {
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
            if (LocalidadJpaController.emf == null) {
                LocalidadJpaController.emf = Persistence.createEntityManagerFactory("srcwPU");
            }
            
            return LocalidadJpaController.emf.createEntityManager();
        } catch (Exception e) {
            System.out.println(new Date() + " - LocalidadJpaController - Error al crear el entitymanager: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            /*if (emf != null && emf.isOpen()) {
                emf.close();
            }*/
        }
    }
    
    /**
     * <p>Busca todos los países en la base de datos ordenados en forma ascendente.</p>
     * 
     * @deprecated Este método es reemplazado por el uso del NamedQuery findAll 
     * de la entidad {@link co.gov.rnec.srcw.model.Pais Pais} con la clase 
     * {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
     * 
     * @return El listado de países.
     */
    @Deprecated
    public List<Pais> buscarPaises() {
        List<Pais> registros = new ArrayList<Pais>();
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT p FROM Pais p ORDER BY p.descripcion ASC");
            
            registros = q.getResultList();
        } catch (Exception e) {
            System.out.println(new Date() + " - Error al buscar el listado de paises: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return registros;
    }
    
    /**
     * <p>Busca el listado de departamentos en la base de datos.</p>
     * 
     * @deprecated Este método es reemplazado por el uso de los NamedQuery findByColombia 
     * y findByExterior de la entidad {@link co.gov.rnec.srcw.model.Depto Depto} con la clase 
     * {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
     * 
     * @param paisDepto indica si se muestran los departamentos de Colombia o 
     *        el departamento asignado a los demás países.
     * @return listado de departamentos encontrados.
     */
    @Deprecated
    public List<Depto> buscarDeptos(boolean paisDepto) {
        List<Depto> registros = new ArrayList<Depto>();
        EntityManager em = null;
        
        try {
            String query;
            
            if (!paisDepto) {
                query = "SELECT d FROM Depto d WHERE d.codDepto = 0  ORDER BY d.descripcion ASC";
            } else {
                query = "SELECT d FROM Depto d WHERE d.codDepto > 0  ORDER BY d.descripcion ASC";
            }
            
            em = this.getEntityManager();
            Query q = em.createQuery(query);
            
            registros = q.getResultList();
        } catch (Exception e) {
            System.out.println(new Date() + " - Error al consultar el listado de departamentos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return registros;
    }
    
    /**
     * <p>Busca los municipios asociados a un departamento y un país.</p>
     * 
     * @deprecated Este método es reemplazado por el uso del NamedQuery findByPaisDepto 
     * de la entidad {@link co.gov.rnec.srcw.model.Mpio Mpio} con la clase 
     * {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
     * 
     * @param pais código del país asociado al municipio.
     * @param depto código del departamento asociado al municipio.
     * @return listado de municipios encontrados.
     */
    @Deprecated
    public List<Mpio> buscarMpio(int pais, short depto) {
        List<Mpio> registros = new ArrayList<Mpio>();
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT m FROM Mpio m WHERE m.pais = :pais AND m.depto = :depto ORDER BY m.descripcion ASC");
            q.setParameter("pais", new Pais(pais));
            q.setParameter("depto", new Depto(depto));
            
            registros = q.getResultList();
        } catch (Exception e) {
            System.out.println(new Date() + " - Error al consultar el listado de municipios: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return registros;
    }
    
    /**
     * <p>Busca los corregimientos asociados a un departamento y un municipio.</p>
     * 
     * @deprecated Este método es reemplazado por el uso del NamedQuery findByIdDeptoMpio 
     * de la entidad {@link co.gov.rnec.srcw.model.Correg Correg} con la clase 
     * {@link co.gov.rnec.srcw.dataaccess.dao.JpaGenericController JpaGenericController}.
     * 
     * @param depto código del departamento asociado al corregimiento.
     * @param mpio código del municipio asociado al corregimiento.
     * @return 
     */
    @Deprecated
    public List<Correg> buscarCorreg(short depto, int mpio) {
        List<Correg> registros = new ArrayList<Correg>();
        EntityManager em = null;
        
        try {
            em = this.getEntityManager();
            Query q = em.createQuery("SELECT c FROM Correg c WHERE c.depto = :depto AND c.mpio = :mpio ORDER BY c.descripcion ASC");
            q.setParameter("depto", depto);
            q.setParameter("mpio", mpio);
            
            registros = q.getResultList();
        } catch (Exception e) {
            System.out.println(new Date() + " - Error al consultar el listado de corregimientos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return registros;
    }
}
