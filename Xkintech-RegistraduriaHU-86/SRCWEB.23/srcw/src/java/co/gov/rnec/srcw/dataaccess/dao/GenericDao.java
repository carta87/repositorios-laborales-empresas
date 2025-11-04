/**
 *
 */
package co.gov.rnec.srcw.dataaccess.dao;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.data.jpa.repository.query.QueryUtils;

/**
 * <p>Dao Generico
 * <br>Fecha de creación: 27/05/2014</p>
 * 
 * @author Softmanagement
 * @version 1.0
 * @param <K>
 * @param <E>
 */
@Deprecated
public abstract class GenericDao<K, E>  implements IGenericDao<K, E>{

    @PersistenceContext(unitName="srcwPU")
    protected EntityManager em;

    protected Class<E> entityClass;

    protected final Log logger = LogFactory.getLog(getClass());
    protected final boolean debug = logger.isDebugEnabled();

    /**
     *
     */
    @SuppressWarnings("unchecked")
    public GenericDao() {
        ParameterizedType genericSuperclass = (ParameterizedType) getClass().getGenericSuperclass();
        this.entityClass = (Class<E>) genericSuperclass.getActualTypeArguments()[1];
    }

    @Override
    public void persist(E entity) {
        em.persist(entity);
    }

    @Override
    public void remove(E entity) {
        em.remove(entity);
    }

    @Override
    public void merge(E entity) {
            em.merge(entity);
    }
    
    @Override
    public void persistAll(List<E> listEntity) {
        for(E entity : listEntity){
            em.persist(entity);
            em.flush();
        }
    }
    
    @Override
    public void mergeAll(List<E> listEntity) {
        for(E entity : listEntity){
            em.merge(entity);
            em.flush();
        }
    }

    @Override
    public void removeAll(List<E> listEntity) {
            for(E entity : listEntity){
                    em.remove(entity);
                    em.flush();
            }
    }


    /*
     * Retorna el fragmento de código JPQL para el ordenamiento según un {@code Pageable}
     * @param p
     * @return
     */
//	protected String getJpqlOrderBy(Pageable p) {
//		if (debug) logger.debug("getJpqlSort. Sort: " + p.getSort());
//		StringBuilder jpql = new StringBuilder();
//		if (p.getSort() != null) {
//			jpql.append(" ORDER BY ");
//			Iterator<Sort.Order> sort = p.getSort().iterator(); 
//			while (sort.hasNext()) {
//				Sort.Order order = sort.next();
//				jpql.append(order.getProperty()).append(" ").append(order.getDirection());
//			}
//		}
//		return jpql.toString();
//	}

    @Override
    public void flush(){
        em.flush();
    }
    
    @Override
    public E findById(K id) {
        return em.find(entityClass, id);
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<E> findAll() {
        Query q = em.createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e");
        ArrayList<E> result = new ArrayList<E>((List<E>) q.getResultList());
        return result;
    }

    /*
     * Ejecuta el COUNT de una consulta JPA. 
     * Utilizado para calcular el total de registros de los paginadores 
     * @param jpql
     * @param parameters Parámetros named de la consulta
     * @return
     */
//	protected long executeJpqlCountQuery(String jpql, HashMap<String, Object> parameters) {
//		if (debug) logger.debug("executeJpqlCountQuery: " + jpql);
//		String countQuery = QueryUtils.createCountQueryFor(jpql);
//		if (debug) logger.debug("CountQuery: " + countQuery);
//		TypedQuery<Long> query = em.createQuery(countQuery, Long.class);
//		setQueryParameters(query, parameters);
//		return query.getSingleResult();
//	}

    @SuppressWarnings("unchecked")
    @Override
    public List<E> executeNamedQuery(String namedQuery, HashMap<String, Object> parameters){
        Query query = em.createNamedQuery(namedQuery);
        setQueryParameters(query, parameters);
        ArrayList<E> result = new ArrayList<E>((List<E>) query.getResultList());
        return result;
    }

//	@SuppressWarnings("unchecked")
//	public <T> Page<T> executeJpqlPager(StringBuilder jpql, Pageable p, HashMap<String, Object> parameters) {
//		if (debug) logger.debug("executeJpqlPager. Jpql: " + jpql);
//
//		long total = executeJpqlCountQuery(jpql.toString(), parameters);
//		
//		//Adiciono el ORDER BY a la consulta
//		jpql.append(getJpqlOrderBy(p));
//		if (debug) logger.debug("Jpql final: " + jpql.toString());
//		
//		Query query = em.createQuery(jpql.toString());
//		setQueryParameters(query, parameters);
// 		query.setFirstResult(p.getOffset());
// 		query.setMaxResults(p.getPageSize());
// 		
//		List<T> result = query.getResultList();
//		
//		return new PageImpl<T>(result, p, total);
//	}

    @Override
    public Long count(){
        Query q = em.createQuery("SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e");
        return (Long) q.getSingleResult();
    }

    public EntityManager getEntityManager(){
        return em;
    }

    private Query setQueryParameters(Query query, HashMap<String, Object> parameters) {
        if (parameters != null && parameters.size() > 0) {
            for(String parameter : parameters.keySet()) {
                query.setParameter(parameter, parameters.get(parameter));
            }
        }
        return query;
    }
}
