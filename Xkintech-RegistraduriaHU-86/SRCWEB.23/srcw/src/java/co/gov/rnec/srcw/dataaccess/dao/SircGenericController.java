/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.LogSirc;
import co.gov.rnec.srcw.model.Oficina;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.Query;

/**
 * <p>
 * Clase genérica para la manipulación de la base de datos de Sirc.</p>
 * <p>
 * Realiza consultas sobre la base de datos.</p>
 * <p>
 * Fecha de Creación: 21/08/2014</p>
 *
 * @param <T>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated 
 */
public class SircGenericController<T> implements Serializable {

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
     * Oficina que realiza la consulta.
     */
    protected Oficina oficina;

    /**
     * Nombre del usuario que realiza la solicitud.
     */
    protected String usuario;

    /**
     * Nombre de la unidad de persistencia a usar al realizar las operaciones
     * sobre la base de datos.
     */
    private String unidadPersistencia;

    /**
     * Constante que indica el nombre de la unidad de persistencia para la base
     * de datos SIRCANI.
     */
    public static final String SIRC = "sircPU";

    /**
     * Mensaje generado al realizar una operación sobre la base de datos.
     */
    private String msgString;

    /**
     * <p>
     * Inicializa un objeto de la clase para realizar operaciones sobre la tabla
     * mapeada por la clase c.</p>
     *
     * @param c objeto que representa la clase sobre la cual se realizarán
     * operaciones.
     *
     * @param oficina oficina que realiza la consulta.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public SircGenericController(Class<T> c, Oficina oficina, String usuario) {
        this.entityClass = c;
        this.unidadPersistencia = SIRC;
        this.oficina = oficina;
        this.usuario = usuario;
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
     */
    public static void initEntityManagerFactorySirc() {
        /*
        try {
            if (SircGenericController.emf == null || !emf.isOpen()) {
                SircGenericController.emf = Persistence.createEntityManagerFactory(SircGenericController.SIRC);
            }
        } catch (Exception e) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - initEntityManagerFactorySirc - Error al inicializar el entitymanagerfactory:", e);
        }
        */
    }

    /**
     * Cierra el objeto EntityManagerFactory usado en las operaciones sobre la
     * base de datos.
     */
    public static void closeEntityManagerFactorySirc() {
        /*
        try {
            if (SircGenericController.emf != null && SircGenericController.emf.isOpen()) {
                SircGenericController.emf.close();
            }
        } catch (Exception e) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - closeEntityManagerFactorySirc - Error al cerrar el entitymanagerfactory:", e);
        }
        * */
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
        return null;
        /*try {
            if (SircGenericController.emf == null || !SircGenericController.emf.isOpen() || !this.unidadPersistencia.equals(SIRC)) {
                SircGenericController.emf = Persistence.createEntityManagerFactory(unidadPersistencia);
            }

            return SircGenericController.emf.createEntityManager();
        } catch (Exception e) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - getEntityManager - Error al crear el entitymanager:", e);
            return null;
        } finally {
            //if (emf != null && emf.isOpen()) {
            // emf.close();
            // }
        }
        */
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
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("");
        log.setParametros(o.toString());
        log.setUsuario(this.usuario);

        try {
            em = getEntityManager();

            T t = em.find(entityClass, o);

            hayRegistros = t != null;

            return t;
        } catch (Exception e) {
            ejecutada = false;

            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE, new Date() + "find", e);
            return null;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
     * @param paramsName arreglo con el nombre de cada parámetro.
     *
     * @param params arreglo de parámetros.
     *
     * @return Listado de registros encontrados.
     */
    public List<T> findQuery(String namedQuery, String[] paramsName, Object... params) {
        EntityManager em = getEntityManager();
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(namedQuery);
        log.setUsuario(this.usuario);

        try {
            StringBuilder duplaParamValor = new StringBuilder("{");

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    duplaParamValor.append(i > 0 ? ", " : "");
                    duplaParamValor.append(paramsName[i]).append("=").append(params[i]);
                }
            }

            duplaParamValor.append("}");

            log.setParametros(duplaParamValor.toString());

            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            List<T> res = query.getResultList();

            hayRegistros = res != null && !res.isEmpty();

            return res;
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            ejecutada = false;

            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - findQuery - Error al ejecutar NamedQuery '" + namedQuery,
                    e);
            return null;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
        boolean ejecutada = false;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(namedQuery);
        log.setUsuario(this.usuario);

        try {
            StringBuilder duplaParamValor = new StringBuilder("");

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    duplaParamValor.append(i > 0 ? ", " : "");
                    duplaParamValor.append(paramsName[i]).append("=").append(params[i]);
                }
            }

            duplaParamValor.append("}");

            log.setParametros(duplaParamValor.toString());

            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            List<T> results = query.getResultList();

            ejecutada = true;
            hayRegistros = results != null && !results.isEmpty();

            if (results == null || results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception ex) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - find - Exception - Error al ejecutar NamedQuery '" + namedQuery + "'", ex);
            return null;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
     * En este caso retorna una lista así: List{@literal <}Object[2]{@literal >}.
     *
     * @param params Mapa con los parámetros y valores a consultar.
     *
     * @return Listado de registros encontrados.
     * @throws Exception
     */
    public List<T> executeNativeQuery(String nameNativequery, boolean clazz, Map<String, Object> params) throws Exception {
        EntityManager em = getEntityManager();
        Query query;
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(nameNativequery);
        if (params != null) {
            log.setParametros(params.toString());
        }
        log.setUsuario(this.usuario);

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

            List<T> res = query.getResultList();

            hayRegistros = res != null && !res.isEmpty();

            return res;
        } catch (Exception e) {
            ejecutada = false;
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    " - executeNativeQuery - Error al ejecutar NamedNativeQuery '" + nameNativequery, e);
            throw e;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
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
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(namedQuery);
        log.setUsuario(this.usuario);

        try {
            Query query = em.createNamedQuery(namedQuery);

            if (duplaParamValor != null) {
                for (Map.Entry<String, Object> entry : duplaParamValor.entrySet()) {
                    String nombreParametro = entry.getKey();
                    Object parametro = entry.getValue();
                    query.setParameter(nombreParametro, parametro);
                }
            }

            log.setParametros(duplaParamValor != null ? duplaParamValor.toString() : null);

            List<T> res = query.getResultList();

            hayRegistros = res != null && !res.isEmpty();

            return res;
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            ejecutada = false;
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    " - findQuery - Error al ejecutar NamedQuery '" + namedQuery, e);
            throw e;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
            Logger.getLogger(SircGenericController.class.getName()).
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
        boolean ejecutada = false;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(namedQuery);
        log.setUsuario(this.usuario);

        try {
            StringBuilder duplaParamValor = new StringBuilder("");

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    duplaParamValor.append(i > 0 ? ", " : "");
                    duplaParamValor.append(paramsName[i]).append("=").append(params[i]);
                }
            }

            duplaParamValor.append("}");

            log.setParametros(duplaParamValor.toString());

            Query query = em.createNamedQuery(namedQuery);

            if (paramsName != null && paramsName.length > 0
                    && params != null && params.length > 0) {
                for (int i = 0; i < paramsName.length; i++) {
                    query.setParameter(paramsName[i], params[i]);
                }
            }

            object = query.getSingleResult();
            ejecutada = true;

            hayRegistros = object != null;

            return object;
        } catch (Exception ex) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    new Date() + " - find - Exception - Error al ejecutar NamedQuery '" + namedQuery + "'", ex);
            return null;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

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
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(this.oficina != null ? this.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(namedQuery);
        log.setParametros(duplaParamValor.toString());
        log.setUsuario(this.usuario);

        try {
            Query query = em.createNamedQuery(namedQuery);

            if (duplaParamValor != null) {
                for (Map.Entry<String, Object> entry : duplaParamValor.entrySet()) {
                    String nombreParametro = entry.getKey();
                    Object parametro = entry.getValue();
                    query.setParameter(nombreParametro, parametro);
                }
            }

            List<Object[]> res = query.getResultList();

            hayRegistros = res != null && !res.isEmpty();

            return res;
        } catch (NoResultException nre) {
            return null;
        } catch (Exception e) {
            ejecutada = false;
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE,
                    " - findColumns - Error al ejecutar NamedQuery '" + namedQuery, e);
            throw e;
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Registra la consulta realizada sobre las tablas del sistema sirc
     */
    public void crearRegistroLogSirc(LogSirc log) {
        try {
            JpaGenericController<LogSirc> dao = new JpaGenericController<LogSirc>(LogSirc.class);
            dao.create(log);
        } catch (Exception ex) {
            Logger.getLogger(SircGenericController.class.getName()).log(Level.SEVERE, "crearRegistroLogSirc", ex);
        }
    }
}
