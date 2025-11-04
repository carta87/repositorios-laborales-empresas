/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * <p>Clase genérica para la manipulación de la base de datos de ANI.</p>
 * <p>Realiza consultas, inserciones, modificaciones y eliminaciones sobre la base de datos.</p>
 * <p>Fecha de Creación: 22/07/2013</p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ANIGenericController<T> implements Serializable {
    /** Objeto con la referencia a la clase a entidad al realizar una operación sobre la base de datos. */
    protected Class<T> entityClass;
    
    /** Fábrica de manejadores de entidad. */
    protected static EntityManagerFactory emf = null;
    
    /** Nombre de la unidad de persistencia a usar al realizar las operaciones sobre la base de datos. */
    protected String unidadPersistencia;
    
    /** Constante que indica el nombre de la unidad de persistencia para la base de datos SIRCANI. */
    public static final String ANI = "aniPU";
    
    /** Mensaje generado al realizar una operación sobre la base de datos. */
    protected String msgString;
    
    /**
     * <p>Inicializa un objeto de la clase para realizar operaciones sobre 
     * la tabla mapeada por la clase c y sobre la unidad de persistencia de SIRCANI.</p>
     * <p>Leonardo Reyes - 2013-05-14.</p>
     * @param c objeto que representa la clase sobre la cual se realizarán operaciones.
     */
    public ANIGenericController(Class<T> c) {
         this.entityClass = c;
         this.unidadPersistencia = ANI;
    }
    
    /**
     * <p>Inicializa un objeto de la clase para realizar operaciones sobre 
     * la tabla mapeada por la clase c.</p>
     * @param c objeto que representa la clase sobre la cual se realizarán operaciones.
     * @param unidadPersistencia nombre de la unidad de persistencia a usar para 
     *        realizar la conexión a la base de datos.
     */
    public ANIGenericController(Class<T> c, String unidadPersistencia) {
         this.entityClass = c;
         this.unidadPersistencia = unidadPersistencia;
    }
    
    /**
     * <p>Retorna el mensaje generado al realizar una operación sobre la base de datos.</p>
     * @return {@link #msgString}.
     */
    public String getMsgString() {
        return msgString;
    }
    
    /**
     * <p>
     * Usado para inicializar el objeto EntityManagerFactory a usar para realizar 
     * las operaciones sobre la base de datos.
     * </p>
     * <p>Leonardo Reyes - 2013-05-14</p>
     */
    public static void initEntityManagerFactoryANI() {
        try {
            if (ANIGenericController.emf == null || !emf.isOpen()) {
                ANIGenericController.emf = Persistence.createEntityManagerFactory(ANI);
            }
        } catch (Exception e) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - initEntityManagerFactorySRCW - Error al inicializar el entitymanagerfactory: ", e);
        }
    }
    
    /**
     * Usado para cerrar el objeto EntityManagerFactory usado en las operaciones 
     * sobre la base de datos.
     * <p>Leonardo Reyes - 2013-05-14</p>
     */
    public static void closeEntityManagerFactoryANI() {
        try {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        } catch (Exception e) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - closeEntityManagerFactorySRCW - Error al cerrar el entitymanagerfactory: ", e);
        }
    }
    
    /**
     * <p>
     * Usado para crear el manejador de entidades usados en la manipulación de la 
     * base de datos.
     * </p>
     * @return objeto EntityManager para realizar operaciones sobre la base de datos.
     */
    public EntityManager getEntityManager() {
        try {
            if (ANIGenericController.emf == null || !emf.isOpen() || !this.unidadPersistencia.equals(ANI)) {
                ANIGenericController.emf = Persistence.createEntityManagerFactory(unidadPersistencia);
            }
            
            return emf.createEntityManager();
        } catch (Exception e) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - getEntityManager - Error al crear el entitymanager: ", e);
            return null;
        } finally {
            /*if (emf != null && emf.isOpen()) {
                emf.close();
            }*/
        }
    }
    
    /**
     * <p>
     * Crea un registro en la tabla indicada por la clase mapeada que representa
     * el atributo {@link #entityClass}.
     * </p>
     *
     * @param t objeto con los datos del registro a crear.
     * @return true si el registro se creó exitosamente, false en caso
     * contrario.
     */
    public boolean create(T t) throws Exception {
        boolean creado = false;
        EntityManager em = null;
        msgString = "";

        try {
            em = getEntityManager();
            em.getTransaction().begin();
            em.persist(t);
            em.getTransaction().commit();
            creado = true;
        } catch (Exception e) {
            msgString = e.getMessage();
            creado = false;            
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, "create", e);     
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }            
        }
        return creado;
    }
    
    /**
     * <p>Encargado de consultar todos los registros de una tabla.</p>
     * @return un listado con los registros encontrados.
     */
    public List<T> findEntities() {
        return findEntities(true, -1, -1);
    }
    
    /**
     * <p>Consulta los registros de una tabla indicando un límite máximo de registros a consultar.</p>
     * @param maxResults número máximo de registros a mostrar.
     * @param firstResult indica la posición del primer resultado.
     * @return un listado con los registros encontrados.
     */
    public List<T> findEntities(int maxResults, int firstResult) {
        return findEntities(false, maxResults, firstResult);
    }
    
    /**
     * <p>Consulta los registros de una tabla, indicando si se traen todos los registros o no.</p>
     * @param all indica si se consultan todos los registros de la tabla o no.
     * @param maxResults número máximo de registros a mostrar.
     * @param firstResult indica la posición del primer resultado.
     * @return un listado con los registros encontrados.
     */
    private List<T> findEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        
        try {
            Query q = em.createQuery("SELECT c FROM " + entityClass.getSimpleName() + " c");
            
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            
            return q.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>Realiza una consulta sobre la tabla indicada con la llave primaria de esta.</p>
     * @param o llave primaria de la tabla.
     * @return el registro encontrado.
     */
    public T find(Object o) {
        EntityManager em = null;
        
        try {
            em = getEntityManager();
            
            return em.find(entityClass, o);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>Obtiene el número total de registros en la tabla.</p>
     * @return número de registros en la tabla.
     */
    public int getCount() {
        EntityManager em = getEntityManager();
        
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<T> rt = cq.from(entityClass);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>Retorna el listado de objetos encontrados.</p>
     * @param queryStr query a ejecutar.
     * @param paramsName arreglo con el nombre de cada parámetro.
     * @param params arreglo de parámetros
     * @return listado de registros encontrados.
     */
    public List<T> findEntitiesFromQuery(String queryStr, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        
        try {
            Query query = em.createQuery(queryStr);
            
            if (paramsName != null && paramsName.length > 0 
                    && params != null&& params.length > 0) {
                for(int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }
            
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - findEntities - Error al ejecutar NamedQuery ", e);
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>Retorna el listado de objetos encontrados.</p>
     * @param namedQuery nombre del namedQuery a ejecutar.
     * @param paramsName arreglo con el nombre de cada parámetro.
     * @param params arreglo de parámetros
     * @return listado de registros encontrados.
     */
    public List<T> findEntities(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        
        try {
            Query query = em.createNamedQuery(namedQuery);
            
            if (paramsName != null && paramsName.length > 0 
                    && params != null&& params.length > 0) {
                for(int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }
            
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - findEntities - Error al ejecutar NamedQuery ", e);
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>Retorna un objeto del registro encontrado.</p>
     * @param namedQuery nombre del namedQuery a ejecutar.
     * @param paramsName arreglo con el nombre de cada parámetro.
     * @param params arreglo de parámetros
     * @return objeto con el registro encontrado.
     */
    public T find(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        
        try {
            Query query = em.createNamedQuery(namedQuery);
            
            if (paramsName != null && paramsName.length > 0 
                    && params != null&& params.length > 0) {
                for(int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }
            
            List<T> results = query.getResultList();
            
            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception  ex) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - find - Error al ejecutar NamedQuery ", ex);
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>
     * Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>
     * Retorna el listado de objetos encontrados.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param duplaParamValor objeto {@code Map} con los parámetros y valores a
     * consultar.
     *
     * @return Listado de registros encontrados.
     *
     * @throws Exception
     */
    public List<T> findEntity(String namedQuery, Map<String, Object> duplaParamValor) throws Exception {
        EntityManager em = getEntityManager();
        try {
            Query query = em.createNamedQuery(namedQuery);
            if (duplaParamValor != null) {
                for (Map.Entry<String, Object> entry : duplaParamValor.entrySet()) {
                    String nombreParametro = entry.getKey();
                    Object parametro = entry.getValue();
                    query.setParameter(nombreParametro, parametro);
                }
            }
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    " - findQuery - Error al ejecutar NamedQuery '" + namedQuery, e);
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
       /**
     * <p>
     * Edita un registro en la tabla indicada por una clase mapeada que es
     * representada por el atributo {@link #entityClass}.
     * </p>
     *
     * @param t objeto con los datos del registro a editar.
     * @param id 
     * @return true si el registro se edito exitosamente, false en caso
     * contrario.
     * @throws NonexistentEntityException 
     * @throws Exception  
     */
    public boolean edit(T t, Object id) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        boolean editado = false;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            em.merge(t);
            em.getTransaction().commit();
            editado = true;
        } catch (Exception ex) {
            Logger.getLogger(ANIGenericController.class.getName()).log(Level.SEVERE, "edit", ex);
            
            String msg = ex.getLocalizedMessage();

            if (msg == null || msg.length() == 0) {
                if (find(id) == null) {
                    throw new NonexistentEntityException("The " + this.entityClass.getName() + " with id " + id + " no longer exists.");
                }
            }
            editado = false;
            throw ex;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
            return editado;
        }
    }

    /**
     * <p>
     * Edita un registro en la tabla indicada por una clase mapeada que es
     * representada por el atributo {@link #entityClass}.
     * </p>
     * @param entity
     * @return
     * @throws Exception
     */
    public T edit(T entity) throws Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            entity = em.merge(entity);
            em.getTransaction().commit();            
        } catch (Exception ex) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, null, ex);
            throw ex;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        return entity;
    }

       /**
     * <p>
     * Elimina un registro en la tabla indicada por la clase mapeada que es
     * representada por el atributo {@link #entityClass}.
     * </p>
     *
     * @param id 
     * @throws NonexistentEntityException  
     */
    public void destroy(Long id) throws NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            T t;
            
            try {
                t = em.getReference(entityClass, id);
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("El registro no existe.", enfe);
            }
            
            em.remove(t);
            em.getTransaction().commit();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * <p>
     * Elimina uno o mas registros en la tabla indicada por la clase mapeada que es
     * representada por el atributo {@link #entityClass}.
     * </p>
     *
     * @param namedQuery
     *        nombre del query de eliminación a ejecutar.
     * 
     * @param params
     *        objeto {@code Map} con la lista de parametros (nombre y valor) a pasar al query.
     * 
     * @throws NonexistentEntityException  
     */
    public void destroyElements(String namedQuery, Map<String, Object> params) throws NonexistentEntityException {
        EntityManager em = null;
        
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            
            Query q = em.createNamedQuery(namedQuery);
            
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                q.setParameter(entry.getKey(), entry.getValue());
            }
            
            int result = q.executeUpdate();
            em.getTransaction().commit();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
 
}
