/**
 * IGenericDao.java
 */
package co.gov.rnec.srcw.dataaccess.dao;

import java.util.HashMap;
import java.util.List;

/**
 * <p>Fecha de creación: 7/10/2013</p>
 * 
 * @author Softmanagement
 * @param <K>
 * @param <E>
 */
@Deprecated
public interface IGenericDao<K, E>  {
    /**
     * @param entity
     */
    public void persist(E entity);

    /**
     * @param entity
     */
    public void remove(E entity);

    /**
     * @param entity
     */
    public void merge(E entity);

    /**
     * @param listEntity
     */
    public void persistAll(List<E> listEntity);

    /**
     * @param listEntity
     */
    public void mergeAll(List<E> listEntity);

    /**
     * @param listEntity
     */
    public void removeAll(List<E> listEntity);

    /**
     * 
     */
    public void flush();

    /**
     * @param id
     * @return
     */
    public E findById(K id);
    /**
     * @return
     */
    public List<E> findAll();	
    /**
     * @return
     */
    public Long count();

    /**
     * @param namedQuery
     * @param parameters
     * @return
     */
    public List<E> executeNamedQuery(String namedQuery, HashMap<String, Object> parameters);
}
