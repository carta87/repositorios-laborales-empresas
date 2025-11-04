/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.business.sirc.EnterpriseManagerFactorySRCWSingleton;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * <p>
 * Clase genérica para la manipulación de la base de datos de SRCW.</p>
 * <p>
 * Realiza consultas, inserciones, modificaciones y eliminaciones sobre la base
 * de datos.</p>
 * <p>
 * Fecha de Creación: 14/01/2013</p>
 *
 * @param <T>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class JpaGenericController<T> implements Serializable {
       
    /**
     * Objeto con la referencia a la clase a entidad con la cual se realizara
     * una o más operaciones sobre la base de datos.
     */
    private Class<T> entityClass;
    /**
     * Fábrica de manejadores de entidad.
     */
    private static EntityManagerFactory emf = null;
    /**
     * Nombre de la unidad de persistencia a usar al realizar las operaciones
     * sobre la base de datos.
     */
    private String unidadPersistencia;
    /**
     * Constante que indica el nombre de la unidad de persistencia para la base
     * de datos SIRCANI.
     */
    public static final String SRCW = "srcwPU";
    /**
     * Mensaje generado al realizar una operación sobre la base de datos.
     */
    private String msgString;

    /**
     * <p>
     * Inicializa un objeto de la clase para realizar operaciones sobre la tabla
     * mapeada por la clase c y sobre la unidad de persistencia de SIRCANI.</p>
     * <p>
     * Leonardo Reyes - 2013-05-14.</p>
     *
     * @param c objeto que representa la clase sobre la cual se realizarán
     * operaciones.
     */
    public JpaGenericController(Class<T> c) {
        this.entityClass = c;
        this.unidadPersistencia = SRCW;
    }

    /**
     * <p>
     * Inicializa un objeto de la clase para realizar operaciones sobre la tabla
     * mapeada por la clase c.</p>
     *
     * @param c objeto que representa la clase sobre la cual se realizarán
     * operaciones.
     * @param unidadPersistencia nombre de la unidad de persistencia a usar para
     * realizar la conexión a la base de datos.
     */
    public JpaGenericController(Class<T> c, String unidadPersistencia) {
        this.entityClass = c;
        this.unidadPersistencia = unidadPersistencia;
    }

    /**
     * <p>
     * Inicializa un objeto de la clase para realizar operaciones consoncultas
     * nativas.</p>
     * <p>
     * Leonardo Herrera Rojas - 2017-08-01.</p>
     *
     */
    public JpaGenericController() {
        this.unidadPersistencia = SRCW;
    }

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación sobre la base de
     * datos.</p>
     *
     * @return {@link #msgString}.
     */
    public String getMsgString() {
        return msgString;
    }

    /**
     * <p>
     * Usado para inicializar el objeto EntityManagerFactory a usar para
     * realizar las operaciones sobre la base de datos.
     * </p>
     * <p>
     * Leonardo Reyes - 2013-05-14</p>
     */
    public static void initEntityManagerFactorySRCW() {
        try {
            if (JpaGenericController.emf == null || !emf.isOpen()) {
                JpaGenericController.emf = EnterpriseManagerFactorySRCWSingleton.getInstance().getEntityManagerFactory();
            }
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - initEntityManagerFactorySRCW - Error al inicializar el entitymanagerfactory:", e);
        }
    }

    /**
     * Cierra el objeto EntityManagerFactory usado en las operaciones sobre la
     * base de datos.
     * <p>
     * Leonardo Reyes - 2013-05-14</p>
     */
    public static void closeEntityManagerFactorySRCW() {
        try {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - closeEntityManagerFactorySRCW - Error al cerrar el entitymanagerfactory:", e);
        }
    }

    /**
     * <p>
     * Crear el manejador de entidades usados en la manipulación de la base de
     * datos.</p>
     *
     * @return Objeto EntityManager para realizar operaciones sobre la base de
     * datos.
     */
    public EntityManager getEntityManager() {
        try {
            if (JpaGenericController.emf == null || !emf.isOpen() || !this.unidadPersistencia.equals(SRCW)) {
                JpaGenericController.emf = Persistence.createEntityManagerFactory(unidadPersistencia);
            }

            return emf.createEntityManager();
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - getEntityManager - Error al crear el entitymanager:", e);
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
     * @return Valor true si el registro se creó exitosamente, false en caso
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
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, "create", e);
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        return creado;
    }

    /**
     * Crea un registro en la tabla indicada por la clase mapeada que representa
     * el atributo {@link #entityClass}.
     * 
     * <p>Recibe un {@code EntityManager} con la conexión a la base de datos.</p>
     * 
     * @param em conexión a la base de datos.
     * @param t objeto con los datos del registro a crear.
     */
    public void create(EntityManager em, T t)  {
        em.getTransaction().begin();
        em.persist(t);
        em.getTransaction().commit();
    }

    /**
     * <p>
     * Crea un registro en la tabla indicada por la clase mapeada que representa
     * el atributo {@link #entityClass} por cada elemento de la lista recibida.
     * </p>
     *
     * @param tList listado de objetos a insertar en la base de datos.
     *
     * @return Valor {@code true} si se realizo la inserción de forma exitosa,
     * {@code false} en caso contrario.
     */
    public boolean create(List<T> tList) {
        boolean creado = false;
        EntityManager em = null;
        msgString = "";

        try {
            T t;
            em = getEntityManager();
            em.getTransaction().begin();

            for (int i = 1; i <= tList.size(); i++) {
                t = tList.get(i - 1);
                em.persist(t);

                if (i % 10000 == 0) {
                    em.getTransaction().commit();
                    em.clear();
                    em.getTransaction().begin();
                }
            }

            em.getTransaction().commit();
            creado = true;
        } catch (Exception e) {
            creado = false;
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, "create", e);
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }

            return creado;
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
     * @return Valor true si el registro se edito exitosamente, false en caso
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
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, "edit", ex);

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
     *
     * @param entity Objeto a modificar en la base de datos.
     *
     * @return El objeto modificado.
     *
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
     * @param id llave primaria del objeto a eliminar.
     *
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
     * Elimina un registro de la tabla indicada por la clase mapeada
     *
     * @param <tipoId> Tipo del objeto ID
     * @param id La llave primaria del objeto a eliminar
     * @throws NonexistentEntityException
     */
    public <tipoId> void destroy(tipoId id) throws NonexistentEntityException {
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
     * Elimina un registro de la tabla indicada por la clase mapeada
     *
     * @param id La llave primaria del objeto a eliminar
     * @throws NonexistentEntityException
     */
    public void destroy(Integer id) throws NonexistentEntityException {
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
     * Elimina uno o más registros en la tabla indicada por la clase mapeada que
     * es representada por el atributo {@link #entityClass}.
     * </p>
     *
     * @param namedQuery nombre del query de eliminación a ejecutar.
     *
     * @param params objeto {@code Map} con la lista de parametros (nombre y
     * valor) a pasar al query.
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

    /**
     * <p>
     * Encargado de consultar todos los registros de una tabla.</p>
     *
     * @return Un listado con los registros encontrados.
     */
    public List<T> findEntities() {
        return findEntities(true, -1, -1);
    }

    /**
     * <p>
     * Consulta los registros de una tabla indicando un límite máximo de
     * registros a consultar.</p>
     *
     * @param maxResults número máximo de registros a mostrar.
     *
     * @param firstResult indica la posición del primer resultado.
     *
     * @return Un listado con los registros encontrados.
     */
    public List<T> findEntities(int maxResults, int firstResult) {
        return findEntities(false, maxResults, firstResult);
    }

    /**
     * <p>
     * Consulta los registros de una tabla, indicando si se traen todos los
     * registros o no.</p>
     *
     * @param all indica si se consultan todos los registros de la tabla o no.
     *
     * @param maxResults número máximo de registros a mostrar.
     *
     * @param firstResult indica la posición del primer resultado.
     *
     * @return Un listado con los registros encontrados.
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
     * <p>
     * Realiza una consulta sobre la tabla indicada con la llave primaria de
     * esta.</p>
     *
     * @param o llave primaria de la tabla.
     *
     * @return El registro encontrado.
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
     * <p>
     * Realiza una consulta sobre la tabla indicada con la llave primaria de
     * esta.</p>
     *
     * @param o llave primaria de la tabla.
     *
     * @return El registro encontrado.
     */
    public T findKey(Object o) {
        EntityManager em = null;

        try {
            em = getEntityManager();
            return em.find(entityClass, o);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Realiza una consulta sobre la tabla indicada con la llave primaria de
     * esta.
     * 
     * <p>Recibe un {@code EntityManager} con la conexión a la base de datos.</p>
     * 
     * @param em conexión a la base de datos.
     * @param o llave primaria de la tabla.
     * 
     * @return El registro encontrado.
     */
    public T find(EntityManager em, Object o) {
        em = getEntityManager();
        return em.find(entityClass, o);
    }
    
    /**
     * <p>
     * Obtiene el número total de registros en la tabla.</p>
     *
     * @return Número de registros en la tabla.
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
     * <p>
     * Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>
     * Retorna el listado de objetos encontrados.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     * @param paramsName arreglo con el nombre de cada parámetro.
     * @param params arreglo de parámetros.
     * @return Listado de registros encontrados.
     */
    public List<T> findQuery(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        try {
            Query query = em.createNamedQuery(namedQuery);
            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }
            
            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - findQuery - Error al ejecutar NamedQuery '" + namedQuery,
                    e);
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
     * @param maxResults la cantidad maxima de registros a devolver
     * @param firstResult el indice del primer registro a devolver
     * @param paramsName arreglo con el nombre de cada parámetro.
     * @param params arreglo de parámetros.
     * @return Listado de registros encontrados.
     */
    public List<T> findQueryLazy(String namedQuery, int maxResults, int firstResult, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        try {
            Query query = em.createNamedQuery(namedQuery);
            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }
            query.setMaxResults(maxResults);
            query.setFirstResult(firstResult);
            
            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - findQuery - Error al ejecutar NamedQuery '" + namedQuery,
                    e);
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
     * Retorna un objeto del registro encontrado.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param paramsName arreglo con el nombre de cada parámetro.
     *
     * @param params arreglo de parámetros.
     *
     * @return Objeto con el registro encontrado.
     */
    public T find(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();

        try {
            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
                
            List<T> results = query.getResultList();

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception ex) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - find - Exception - Error al ejecutar NamedQuery '" + namedQuery + "'", ex);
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
     * Retorna un objeto del registro encontrado.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param paramsName arreglo con el nombre de cada parámetro.
     *
     * @param params arreglo de parámetros.
     *
     * @return Objeto con el registro encontrado.
     */
    public T findEntity(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();

        try {
            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
                
            List<T> results = query.getResultList();

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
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
     * Retorna un objeto del registro encontrado.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param paramsName arreglo con el nombre de cada parámetro.
     *
     * @param params arreglo de parámetros.
     *
     * @return Objeto con el registro encontrado.
     */
    public List<T> findEntities(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();

        try {
            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
                
            List<T> results = query.getResultList();
            
            return results == null || results.isEmpty() ? null : results;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * <p>
     * Método encargado de ejecutar un query nativo de SQL.</p>
     * <p>
     * Retorna el listado de objetos encontrados.</p>
     *
     * @param nameNativequery Sentencia SQL a ejecutar.
     *
     * @param clazz Se especifica en {@code true} para asignarle la entidad a la
     * que pertenece si se crea un JpaGeneric sin ningún tipo de clase (Ej:
     * JpaGenericController jpa = new JpaGenericController(Entidad.class) ) y
     * además de ello si se quiere castear cada elemento de la lista que retorne
     * a la clase especificada. Si el query a ejecutar no responde a una clase
     * directamente sino a algunos de sus campos este se debe dejar en False.
     *
     * Si el parámetro es {@code false}, retornará una lista de arreglos de
     * objetos. El tamaño de el arreglo de objetos será la cantidad de elementos
     * especificados en el query Ej: SELECT e.campo1, e.campo2, from Entidad e.
     * En este caso retorna una lista así:
     * List{@literal <}Object[2]{@literal >}.
     *
     * @param params Mapa con los parámetros y valores a consultar.
     *
     * @return Listado de registros encontrados.
     * @throws Exception
     */
    public List<T> executeNativeQuery(String nameNativequery, boolean clazz, Map<String, Object> params) throws Exception {
        EntityManager em = getEntityManager();
        Query query = null;

        if (clazz) {
            query = em.createNativeQuery(nameNativequery, this.entityClass);
        } else {
            query = em.createNativeQuery(nameNativequery);
        }

        try {
            if (params != null && params.size() > 0) {
                for (Map.Entry<String, Object> param : params.entrySet()) {
                    query.setParameter(param.getKey(), param.getValue());
                }
            }

            return query.getResultList();
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    " - executeNativeQuery - Error al ejecutar NamedNativeQuery '" + nameNativequery, e);
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * <p>
     * Método encargado de ejecutar un query nativo de SQL.</p>
     *
     * @param nameNativequery Sentencia SQL a ejecutar.
     *
     * @param usarClase Indica si se usará la clase indicada por el atributo
     * {@link #entityClass} para retornar elementos de dicha clase
     * ({@code true}) o de tipo {@code object} ({@code false}).
     *
     * @param params Mapa con los parametros y valores a consultar.
     *
     * @return El valor encontrado.
     *
     * @throws Exception
     */
    public T executeNativeQuerySingleResult(String nameNativequery,
            boolean usarClase, Map<String, Object> params) throws Exception {
        try {
            List<T> results = this.executeNativeQuery(nameNativequery, usarClase, params);

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    " - executeNativeQuery - Error al ejecutar NamedNativeQuery '" + nameNativequery, e);
            throw e;
        }
    }

    public T getSerial(String tabla, String columna) throws Exception {
        String nameNativequery = "SELECT IFNULL(MAX(" + columna + "), 0) + 1 FROM " + tabla;
        try {
            List<T> results = this.executeNativeQuery(nameNativequery, false, null);

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    " - executeNativeQuery - Error al ejecutar NamedNativeQuery '" + nameNativequery, e);
            throw e;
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
            
            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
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
     * Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>
     * Retorna un objeto del registro encontrado.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param duplaParamValor Map con los parametros y valores a consultar.
     *
     * @return Objeto con el registro encontrado.
     *
     * @throws Exception
     */
    public T find(String namedQuery, Map<String, Object> duplaParamValor) throws Exception {
        EntityManager em = getEntityManager();

        try {
            List<T> results = this.findEntity(namedQuery, duplaParamValor);

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception ex) {
            Logger.getLogger(JpaGenericController.class.getName()).
                    log(Level.SEVERE, " - find - Exception - Error al ejecutar NamedQuery '" + namedQuery, ex);
            throw ex;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * <p>
     * Realiza un query para el entity T haciendo and para cada campo en el
     * parametro duplaAttributeParams, donde para cada elemento de un list, hace
     * un or.</p>
     *
     * <p>
     * Por ejemplo para un campo del mapa debe ir: nombre del atributo del
     * entity, y en la lista sus posibles valores a hacer or y así para cada uno
     * de los campos del mapa</p>
     *
     * @param duplaAttributeParams objeto con la dupla nombre parámetro - valor
     * parámetro.
     *
     * @param orderBy indica por que columnas se debe ordenar el resultado.
     *
     * @return Listado de registros encontrados.
     *
     * @throws Exception
     */
    public List<T> findByAttributeByOrValues(Map<String, List> duplaAttributeParams, String orderBy) throws Exception {
        EntityManager em = getEntityManager();
        try {
            List<T> ret;
            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append("select o from ").append(this.entityClass.getSimpleName()).append(" o");
            Boolean where = Boolean.FALSE;
            Boolean and = Boolean.FALSE;
            if (duplaAttributeParams != null) {
                for (Map.Entry<String, List> entry : duplaAttributeParams.entrySet()) {
                    String attribute = entry.getKey();
                    List params = entry.getValue();
                    if (params != null && !params.isEmpty()) {
                        if (!where) {
                            queryBuilder.append(" where");
                            where = Boolean.TRUE;
                        }
                        if (and) {
                            queryBuilder.append(" and");
                        }
                        Boolean or = Boolean.FALSE;
                        queryBuilder.append(" (");
                        Integer helper = new Integer(0);
                        for (Object object : params) {
                            if (or) {
                                queryBuilder.append(" or");
                            }
                            queryBuilder.append(" o.").
                                    append(attribute).
                                    append(" = :").
                                    append(attribute).
                                    append(helper);
                            or = Boolean.TRUE;
                            helper++;
                        }
                        queryBuilder.append(" )");
                        and = Boolean.TRUE;
                    }
                }
            }
            if (orderBy != null && !orderBy.isEmpty()) {
                queryBuilder.append(" order by o.").append(orderBy);
            }
            String queryToExecute = queryBuilder.toString();
            javax.persistence.Query query = em.createQuery(queryToExecute);
            if (duplaAttributeParams != null) {
                for (Map.Entry<String, List> entry : duplaAttributeParams.entrySet()) {
                    String attribute = entry.getKey();
                    List params = entry.getValue();
                    if (params != null && !params.isEmpty()) {
                        Integer helper = new Integer(0);
                        for (Object object : params) {
                            query.setParameter(attribute + helper, object);
                            helper++;
                        }
                    }
                }
            }
            ret = query.getResultList();
            return ret;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, null, e);
            throw e;
        } finally {
            if (getEntityManager() != null && em.isOpen()) {
                em.close();
            }
        }

    }

    /**
     * <p>
     * Realiza un query con distinct para el entity T haciendo and para cada
     * campo en el parametro duplaAttributeParams, donde para cada elemento de
     * un list, hace un or.</p>
     *
     * <p>
     * Por ejemplo para un campo del mapa debe ir: nombre del atributo del
     * entity, y en la lista sus posibles valores a hacer or y así para cada uno
     * de los campos del mapa</p>
     *
     * @param duplaAttributeParams objeto con la dupla nombre parámetro - valor
     * parámetro.
     *
     * @return Listado de registros encontrados.
     *
     * @throws Exception
     */
    public List<T> findDistinctByAttributeByOrValues(Map<String, List> duplaAttributeParams) throws Exception {
        EntityManager em = getEntityManager();
        try {
            List<T> ret;
            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append("select distinct o from ").append(this.entityClass.getSimpleName()).append(" o");
            Boolean where = Boolean.FALSE;
            Boolean and = Boolean.FALSE;
            if (duplaAttributeParams != null) {
                for (Map.Entry<String, List> entry : duplaAttributeParams.entrySet()) {
                    String attribute = entry.getKey();
                    List params = entry.getValue();
                    if (params != null && !params.isEmpty()) {
                        if (!where) {
                            queryBuilder.append(" where");
                            where = Boolean.TRUE;
                        }
                        if (and) {
                            queryBuilder.append(" and");
                        }
                        Boolean or = Boolean.FALSE;
                        queryBuilder.append(" (");
                        Integer helper = new Integer(0);
                        for (Object object : params) {
                            if (or) {
                                queryBuilder.append(" or");
                            }
                            queryBuilder.append(" o.").
                                    append(attribute).
                                    append(" = :").
                                    append(attribute).
                                    append(helper);
                            or = Boolean.TRUE;
                            helper++;
                        }
                        queryBuilder.append(" )");
                        and = Boolean.TRUE;
                    }
                }
            }
            String queryToExecute = queryBuilder.toString();
            javax.persistence.Query query = em.createQuery(queryToExecute);
            if (duplaAttributeParams != null) {
                for (Map.Entry<String, List> entry : duplaAttributeParams.entrySet()) {
                    String attribute = entry.getKey();
                    List params = entry.getValue();
                    if (params != null && !params.isEmpty()) {
                        Integer helper = new Integer(0);
                        for (Object object : params) {
                            query.setParameter(attribute + helper, object);
                            helper++;
                        }
                    }
                }
            }
            ret = query.getResultList();
            return ret;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE, null, e);
            throw e;
        } finally {
            if (getEntityManager() != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * <p>
     * Método encargado de ejecutar un namedquery de una entidad.</p>
     * <p>
     * Retorna un objeto del Atributo encontrado.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param paramsName arreglo con el nombre de cada parámetro.
     *
     * @param params arreglo de parámetros.
     *
     * @return Objeto con el Atributo encontrado.
     */
    public Object findAttribute(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        Object object = null;
        try {
            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
            object = query.getSingleResult();
            return object;

        } catch (Exception ex) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - find - Exception - Error al ejecutar NamedQuery '" + namedQuery + "'", ex);
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * <p>
     * Método encargado de ejecutar un namedquery de una entidad para consultar
     * una o más columnas especificas.</p>
     *
     * <p>
     * Retorna un listado de registros encontrados donde cada elemento es un
     * arreglo de la clase {@code Object} que contiene las columnas
     * consultadas.</p>
     *
     * @param namedQuery nombre del namedQuery a ejecutar.
     *
     * @param duplaParamValor objeto {@code Map} con los parametros y valores a
     * consultar.
     *
     * @return Listado de registros encontrados.
     *
     * @throws Exception
     */
    public List<Object[]> findColumns(String namedQuery, Map<String, Object> duplaParamValor) throws Exception {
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

            if(JpaGenericController.queryIsCached(namedQuery)) query.setHint("org.hibernate.cacheable", true);
            return query.getResultList();
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            Logger.getLogger(JpaGenericController.class.getName()).log(Level.SEVERE,
                    " - findColumns - Error al ejecutar NamedQuery '" + namedQuery, e);
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * Valida si el namedQuery hecho debe ser cacheado o no en función de una lista
     * de entidades
     * @param namedQuery nombre del query NamedQuery
     * @return verdadero si el namedQuery pertenece a una entidad cacheada
     * @since 2020-03-20 Cesar David Cañas Gamboa
     */
    private static Boolean queryIsCached(String namedQuery){
        final String entityName = namedQuery.substring(0, namedQuery.indexOf('.'));
        return Stream.<String>of("ClaseDoc", "Depto",
                "Estados", "ClaseMatrimonio",  "particula",
                "TipoFiliacion", "validarCertificados", "MotivoAnulacionSerial",
                "Diligencia", "Implicados", "TipoEventoRCx", "TipoDocRD", "TipoOficina",
                "TipoDocAntecedente", "TipoDeclaranteJuridico", "ActoLibroVarios", "Observaciones",
                "SgrOpcionMenu")
                .anyMatch(new Predicate<String>() {
                    @Override
                    public boolean test(String entity) {
                        return entity.equals(entityName);
                    }
                });
    }
    
    /**
     * Ejecuta una actualización de la clase dada por el parámetro {@code entity}.
     * 
     * <p>Recibe como parámetros un arreglo cons columnas modificadas 
     *    (parámetro {@code paramsName}) y un arreglo con los valores modificados 
     *    (parámetro {@code params}). Se identifica la columna y su valor con el 
     *     mismo indice del arreglo.</p>
     * 
     * @param entity
     *        entidad modificada.
     * 
     * @param paramsName
     *        listado de nombres de las columnas modificadas.
     * 
     * @param params 
     *        listado de valores modificados.
     */
    public void update(T entity, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        Query query;
        em.getTransaction().begin();
        String sentencia = "UPDATE " + entity.getClass().getSimpleName() + " SET ";
        if (paramsName != null && paramsName.length > 0
                && params != null && params.length > 0) {
            for (int i = 0; i < paramsName.length; i++) {
                sentencia += i > 0 ? ", " : " ";
                sentencia += paramsName[i] + " = :" + paramsName[i];
            }
        }

        String idRCX = "id" + entity.getClass().getSimpleName().toUpperCase();
        sentencia += " WHERE " + idRCX + " = :" + idRCX;

        query = em.createQuery(sentencia);

        if (paramsName != null && paramsName.length > 0
                && params != null && params.length > 0) {
            for (int i = 0; i < paramsName.length; i++) {
                query.setParameter(paramsName[i], params[i]);
            }
        }

        if (entity instanceof Rcd) {
            query.setParameter("idRCD", ((Rcd) entity).getIdRCD());
        } else if (entity instanceof Rcm) {
            query.setParameter("idRCM", ((Rcm) entity).getIdRCM());
        } else if (entity instanceof Rcn) {
            query.setParameter("idRCN", ((Rcn) entity).getIdRCN());
        }

        query.executeUpdate();
        em.getTransaction().commit();

    }
}
