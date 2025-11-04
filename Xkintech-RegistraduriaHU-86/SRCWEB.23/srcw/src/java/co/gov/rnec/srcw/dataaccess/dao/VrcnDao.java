package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.LogSirc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * Dao que controla las transacciones con la vista rcn
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el metodo
 * {@link #buscarPorImplicadoValido(String nuip, String nombreConsulta)} para
 * eliminar codigo repetido en {@link #buscarPorImplicadoMadre} y
 * {@link #buscarPorImplicadoPadre}</li>
 * </ul>
 * <p>José Polo - 2017-09-25.</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el método {@link #validarExistenciaDeUnInscritoPorNuip(java.lang.String, boolean) validarExistenciaDeUnInscritoPorNuip}
 * </li>
 * </ul>
 * <p>José Polo - 2017-09-26.</p> 
 * 
 * @author Mauricio
 */
public class VrcnDao extends SircGenericController<SircRCNNuip> implements IVrcnDao {

    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(VrcnDao.class.getName());
    /**
     * Serial
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructor
     *
     * @param oficina
     * @param usuario
     */
    public VrcnDao(Oficina oficina, String usuario) {
        super(SircRCNNuip.class, oficina, usuario);
    }

    /**
     * buscarTodosVRCN
     *
     * @return
     */
    @Override
    public List<SircRCNNuip> buscarTodosVRCN() {
        EntityManager em = this.getEntityManager();
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarTodosVRCN");
        log.setParametros("");
        log.setUsuario(this.usuario);
        Query query = em.createQuery(" select s from SircRCNNuip s ");
        List<SircRCNNuip> listVrcn = query.getResultList();
        return listVrcn;
    }

    /**
     * buscarPorNAFS
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCNNuip> buscarPorNAFS(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        List<SircRCNNuip> listVrcn = new ArrayList<SircRCNNuip>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFS");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaN + "; " + codSexo + ";  " + codiOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select v from SircRCNNuip v where v.apellido1=:apellido1 and v.nombre1=:nombre1 and v.fechaNacimiento=:fechaN and v.sexo=:codSexo ");
                if (apellido2 != null && apellido2.length() > 0) {
                    sql.append("and v.apellido2=:apellido2 ");
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    sql.append("and v.nombre2=:nombre2 ");
                }
                if (codiOficina != null) {
                    sql.append("and  v.codOficina=:codOficina ");
                }
                sql.append("and v.estado like  '%" + PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO") + "' ");
                Query query = em.createQuery(sql.toString());
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaN", fechaN);
                if (apellido2 != null && !apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }
                if (codSexo != null && !codSexo.equals('-')) {
                    query.setParameter("codSexo", codSexo.toString());
                }
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcn = query.getResultList();
            } else {
                listVrcn = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(codiOficina, nombre1, nombre2, apellido1, apellido2,
                        fechaN, codSexo.toString(), ClienteWSUtilities.getListaEstadosValidosWS());
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcn != null && !listVrcn.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcn;
    }

    /**
     * buscarPorNAFSConsultaSeriales
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codiOficina
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SircRCNNuip> buscarPorNAFSConsultaSeriales(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        List<SircRCNNuip> listVrcn = new ArrayList<SircRCNNuip>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        Boolean ponerAnd = false;
        String condicionString;
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFS");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaN + "; " + codSexo + ";  " + codiOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select v from SircRCNNuip v ");
                if (apellido1 != null && !apellido1.isEmpty()) {
                    sql.append(" where v.apellido1=:apellido1 ");
                    ponerAnd = true;
                }
                if (apellido2 != null && !apellido2.isEmpty()) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.apellido2=:apellido2 ");
                    ponerAnd = true;
                }
                if (nombre1 != null && !nombre1.isEmpty()) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.nombre1=:nombre1 ");
                    ponerAnd = true;
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.nombre2=:nombre2 ");
                    ponerAnd = true;
                }
                if (fechaN != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.fechaNacimiento=:fechaN ");
                    ponerAnd = true;
                }
                if (codSexo != null && !codSexo.equals('-')) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.sexo=:codSexo ");
                    ponerAnd = true;
                }
                if (codiOficina != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.codOficina=:codOficina ");
                    ponerAnd = true;
                }
                Query query = em.createQuery(sql.toString());
                if (apellido1 != null && !apellido1.isEmpty()) {
                    query.setParameter("apellido1", apellido1);
                }
                if (apellido2 != null && !apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
                if (nombre1 != null && !nombre1.isEmpty()) {
                    query.setParameter("nombre1", nombre1);
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }
                if (fechaN != null) {
                    query.setParameter("fechaN", fechaN);
                }
                if (codSexo != null && !codSexo.equals('-')) {
                    query.setParameter("codSexo", codSexo.toString());
                }
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcn = query.getResultList();
            } else {
                listVrcn = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(codiOficina, nombre1, nombre2,
                        apellido1, apellido2, fechaN, codSexo.toString());
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcn != null && !listVrcn.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }

        return listVrcn;
    }

    /**
     * validarExistenciaDeUnInscrito
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se cambia el metodo para que invoque a {@link #validarExistenciaDeUnInscritoPorNuip(java.lang.String, boolean)}
     * y eliminar asi codigo repetido</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param nuip
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SircRCNNuip> validarExistenciaDeUnInscrito(String nuip) {
        return validarExistenciaDeUnInscritoPorNuip(nuip, true);
    }

    /**
     * validarExistenciaDeUnInscritoAlfaNumerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se cambia el metodo para que invoque a {@link #validarExistenciaDeUnInscritoPorNuip(java.lang.String, boolean)}
     * y eliminar asi codigo repetido</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param nuip
     * @return
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<SircRCNNuip> validarExistenciaDeUnInscritoAlfaNumerico(String nuip) {

        return validarExistenciaDeUnInscritoPorNuip(nuip, false);
    }

    /**
     * validarRegistroExpedidoNuipNumerico
     *
     * @param serial
     * @param fechaInscripcion
     * @param numeroDocIdentidadInscrito
     * @return
     */
    @Override
    public List<SircRCNNuip> validarRegistroExpedidoNuipNumerico(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito) {
        return validarRegistroExpedidoNuip(serial, fechaInscripcion, numeroDocIdentidadInscrito, true);
    }

    /**
     * validarRegistroExpedidoNuipAlfaNumerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se modifica el metodo para que llame a
     * {@link #validarRegistroExpedidoNuip(java.lang.String, java.util.Date, java.lang.String, boolean) validarRegistroExpedidoNuip}
     * y asi eliminar el código repetido</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param numeroDocIdentidadInscrito
     * @return
     */
    @Override
    public List<SircRCNNuip> validarRegistroExpedidoNuipAlfaNumerico(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito) {
        return validarRegistroExpedidoNuip(serial, fechaInscripcion, numeroDocIdentidadInscrito, false);
    }

    /**
     * validarRegistroExpedidoPorConsultaSeriales
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCNNuip> validarRegistroExpedidoPorConsultaSeriales(String serial, Date fechaInscripcion, String codiOficina) {
        List<SircRCNNuip> listVrcn = new ArrayList<SircRCNNuip>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        Boolean ponerAnd = false;
        String condicionString = "";
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("");
        log.setParametros(serial + ";" + fechaInscripcion + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select v from SircRCNNuip v ");
                if (serial != null && serial.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.serial=:serial ");
                    ponerAnd = true;
                }
                if (fechaInscripcion != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.fechaInscripcion=:fechaInscripcion ");
                    ponerAnd = true;
                }
                if (codiOficina != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.codOficina=:codOficina ");
                    ponerAnd = true;
                }
                Query query = em.createQuery(sql.toString());
                if (serial != null && serial.length() > 0) {
                    query.setParameter("serial", serial);
                }
                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcn = query.getResultList();

            } else {
                listVrcn = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, codiOficina, fechaInscripcion);
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcn != null && !listVrcn.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcn;
    }

    /**
     * validarExistenciaDeUnInscritoPorMadre
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNuip> validarExistenciaDeUnInscritoPorMadre(String nuip) {
        EntityManager em = this.getEntityManager();
        List<SircRCNNuip> result = new ArrayList<SircRCNNuip>();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarExistenciaDeUnInscritoPorMadre");
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);
        try {
            sql.append(" select s from SircRCNNuip s where s.numDocMadre=:numDocMadre ");
            Query query = em.createQuery(sql.toString());
            query.setParameter("numDocMadre", nuip);
            result = query.getResultList();
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(result != null && !result.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return result;
    }

    /**
     * validarExistenciaDeUnInscritoPorPadre
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNuip> validarExistenciaDeUnInscritoPorPadre(String nuip) {
        EntityManager em = this.getEntityManager();
        List<SircRCNNuip> result = new ArrayList<SircRCNNuip>();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarExistenciaDeUnInscritoPorPadre");
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);
        try {
            sql.append(" select s from SircRCNNuip s where s.numDocPadre=:numDocPadre");
            Query query = em.createQuery(sql.toString());
            query.setParameter("numDocPadre", nuip);
            result = query.getResultList();
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(result != null && !result.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return result;
    }

    /**
     * buscarPorImplicadoMadre
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se elimina código duplicado y se reemplaza por una llamada al metodo
     * {@link #buscarPorImplicadoValido}</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNuip> buscarPorImplicadoMadre(String nuip) {
        return buscarPorImplicadoValido(nuip, "buscarPorImplicadoMadre");
    }

    /**
     * buscarPorImplicadoPadre
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se elimina código duplicado y se reemplaza por una llamada al metodo
     * {@link #buscarPorImplicadoValido}</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNuip> buscarPorImplicadoPadre(String nuip) {
        return buscarPorImplicadoValido(nuip, "buscarPorImplicadoPadre");
    }

    /**
     * Busca un implicado por nuip
     *
     * @param nuip
     * @param nombreConsulta
     * @return lista de registros SircRCNNuip
     * @Author José Polo
     */
    private List<SircRCNNuip> buscarPorImplicadoValido(String nuip, String nombreConsulta) {
        List<SircRCNNuip> result = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(nombreConsulta);
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select s from SircRCNNuip s where s.nUIPNumerico=:nUIPNumerico and ");
                sql.append(" s.estado LIKE  '%VALIDO' ");
                Query query = em.createQuery(sql.toString());
                query.setParameter("nUIPNumerico", nuip);
                result = query.getResultList();
            } else {
                result = ConsultarWebServiceRCN.buscarNuipSircRCN(nuip, ClienteWSUtilities.getListaEstadosValidosWS());
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(result != null && !result.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return result;
    }

    /**
     *
     * Metodo creado para eliminar codigo repetido en los metodos
     * {@link #validarExistenciaDeUnInscrito(java.lang.String)} y
     * {@link #validarExistenciaDeUnInscritoAlfaNumerico(java.lang.String)}
     *
     * @param nuip
     * @return
     * @Author José Polo
     */
    private List<SircRCNNuip> validarExistenciaDeUnInscritoPorNuip(String nuip, boolean num) {
        List<SircRCNNuip> result = new ArrayList<>();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());

        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                Query query;
                if (num) {
                    log.setNombreConsulta("validarExistenciaDeUnInscrito");
                    sql.append(" select s from SircRCNNuip s where s.nUIPNumerico=:nUIPNumerico  ");
                    query = em.createQuery(sql.toString());
                    query.setParameter("nUIPNumerico", nuip);
                } else {
                    log.setNombreConsulta("validarExistenciaDeUnInscritoAlfaNumerico");
                    sql.append(" select s from SircRCNNuip s where s.nUIPAlfanumerico=:nUIPAlfanumerico  ");
                    query = em.createQuery(sql.toString());
                    query.setParameter("nUIPAlfanumerico", nuip);
                }
                result = query.getResultList();
            } else {
                log.setNombreConsulta("validarExistenciaDeUnInscritoPorNuip");
                result = ConsultarWebServiceRCN.buscarNuipSircRCN(nuip);
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(result != null && !result.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return result;
    }

    /**
     * Metodo creado para eliminar codigo repetido en los metodos {@link #validarRegistroExpedidoNuipAlfaNumerico(java.lang.String, java.util.Date, java.lang.String)}
     * {@link #validarRegistroExpedidoNuipNumerico(java.lang.String, java.util.Date, java.lang.String)}
     *
     * @param serial
     * @param fechaInscripcion
     * @param numeroDocIdentidadInscrito
     * @return
     * @Author José Polo
     */
    private List<SircRCNNuip> validarRegistroExpedidoNuip(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito, boolean num) {
        List<SircRCNNuip> listVrcn = new ArrayList<SircRCNNuip>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setParametros(serial + "; " + fechaInscripcion + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                Query query;
                String tipoNuip;
                if (num) {
                    log.setNombreConsulta("validarRegistroExpedidoNuipNumerico");
                    sql.append(" select v from SircRCNNuip v where v.serial=:serial and v.fechaInscripcion=:fechaInscripcion  and ");
                    sql.append(" v.nUIPNumerico=:nUIPNumerico");
                    tipoNuip = "nUIPNumerico";
                } else {
                    log.setNombreConsulta("validarRegistroExpedidoNuipAlfaNumerico");
                    sql.append(" select v from SircRCNNuip v where v.serial=:serial and v.fechaInscripcion=:fechaInscripcion  and ");
                    sql.append(" v.nUIPAlfanumerico=:nUIPAlfanumerico");
                    tipoNuip = "nUIPAlfanumerico";
                }
                query = em.createQuery(sql.toString());
                query.setParameter("serial", serial);
                query.setParameter("fechaInscripcion", fechaInscripcion);
                query.setParameter(tipoNuip, numeroDocIdentidadInscrito);
                listVrcn = query.getResultList();
            } else {
                listVrcn = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion, numeroDocIdentidadInscrito);
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcn != null && !listVrcn.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcn;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAFS y obtiene el Inscrito, Esta consulta se
     * realiza en Sirc, en el webservice de rcnuip.</p>
     * <p>
     * Autor Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaNacimiento
     * @param codSexo
     * 
     * @return La lista SircRCNNuip con los datos encontrados.
     */
    @Override
    public List<SircRCNNuip> buscarPorNAFSRCNNuip(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaNacimiento, String codSexo) {

        List<SircRCNNuip> listVrcn = new ArrayList<>();
        try {
            listVrcn = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(nombre1, nombre2,
                    apellido1, apellido2, fechaNacimiento, codSexo);
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listVrcn;
    }

}
