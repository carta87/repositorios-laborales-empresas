package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.LogSirc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>Se deprecan los métodos {@link #validarExistenciaDeUnInscrito(java.lang.String) validarExistenciaDeUnInscrito}
 * y {@link #validarRegistroExpedido(java.lang.String, java.util.Date, java.lang.String) validarRegistroExpedido}
 * ya que la clase que los usa PostGrabacionRCNBeans esta deprecada.</li>
 * <li>Se crea el método {@link #buscarPorImplicado(java.lang.String, java.lang.String, boolean) buscarPorImplicado}</li>
 * </ul>
 * <p>José Polo - 2017-11-09.</p>
 * 
 * @author user
 */
public class VniprcnDao extends SircGenericController<SircRCNNip> implements IVniprcnDao {

    private static final Logger LOG = Logger.getLogger(VniprcnDao.class.getName());
    Query q;

    public VniprcnDao(Oficina oficina, String usuario) {
        super(SircRCNNip.class, oficina, usuario);
    }

    @Override
    public List<SircRCNNip> buscarTodosVNIPRCN() {
        EntityManager em = this.getEntityManager();
        List<SircRCNNip> listVniprcn = null;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarTodosVNIPRCN");
        log.setParametros("");
        log.setUsuario(this.usuario);

        q = em.createQuery(" select s from SircRCNNip s ");
        listVniprcn = q.getResultList();
        return listVniprcn;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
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
    public List<SircRCNNip> buscarPorNAFS(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        EntityManager em = null;
        List<SircRCNNip> listVniprcn = new ArrayList<SircRCNNip>();
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFS");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaN + ";" + codSexo + "; " + codiOficina + "");
        log.setUsuario(this.usuario);

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                em = this.getEntityManager();
                StringBuffer Hql = new StringBuffer();
                Boolean ponerAnd = false;
                String condicionString = "";
                Hql.append(" select v from SircRCNNip v ");

                if (apellido1 != null && apellido1.length() > 0) {
                    Hql.append(" where v.apellido1=:apellido1 ");
                    ponerAnd = true;
                }

                if (apellido2 != null && apellido2.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.apellido2=:apellido2 ");
                    ponerAnd = true;
                }

                if (nombre1 != null && nombre1.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.nombre1=:nombre1 ");
                    ponerAnd = true;
                }

                if (nombre2 != null && nombre2.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.nombre2=:nombre2 ");
                    ponerAnd = true;
                }

                if (fechaN != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.fechaNacimiento=:fechaN ");
                    ponerAnd = true;
                }

                if (codSexo != null && !codSexo.equals('-')) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.sexo=:codSexo ");
                    ponerAnd = true;
                }

                if (codiOficina != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.codOficina=:codOficina ");
                    ponerAnd = true;
                }

                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " v.estado like  '%" + PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO") + "' ");

                q = em.createQuery(Hql.toString());

                if (apellido1 != null && apellido1.length() > 0) {
                    q.setParameter("apellido1", apellido1);
                }
                if (apellido2 != null && apellido2.length() > 0) {
                    q.setParameter("apellido2", apellido2);
                }
                if (nombre1 != null && nombre1.length() > 0) {
                    q.setParameter("nombre1", nombre1);
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    q.setParameter("nombre2", nombre2);
                }
                if (fechaN != null) {
                    q.setParameter("fechaN", fechaN);
                }
                if (codSexo != null && !codSexo.equals('-')) {
                    q.setParameter("codSexo", codSexo.toString());
                }

                if (codiOficina != null) {
                    //oficina.setCodOficina(codiOficina);  
                    q.setParameter("codOficina", codiOficina);
                }

                listVniprcn = q.getResultList();
            } else {
                listVniprcn = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(codiOficina, nombre1, nombre2, apellido1, apellido2,
                        fechaN, codSexo.toString(), ClienteWSUtilities.getListaEstadosValidosWS());
            }
            hayRegistros = listVniprcn != null && !listVniprcn.isEmpty();
            ejecutada = true;

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }

        return listVniprcn;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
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
    public List<SircRCNNip> buscarPorNAFSConsultaSeriales(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        EntityManager em = null;
        List<SircRCNNip> listVniprcn = new ArrayList<SircRCNNip>();

        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFS");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaN + ";" + codSexo + "; " + codiOficina + "");
        log.setUsuario(this.usuario);

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                em = this.getEntityManager();
                StringBuilder Hql = new StringBuilder();
                Boolean ponerAnd = false;
                String condicionString = "";
                Hql.append(" select v from SircRCNNip v ");

                if (apellido1 != null && apellido1.length() > 0) {
                    Hql.append(" where v.apellido1=:apellido1 ");
                    ponerAnd = true;
                }

                if (apellido2 != null && apellido2.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.apellido2=:apellido2 ");
                    ponerAnd = true;
                }

                if (nombre1 != null && nombre1.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.nombre1=:nombre1 ");
                    ponerAnd = true;
                }

                if (nombre2 != null && nombre2.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.nombre2=:nombre2 ");
                    ponerAnd = true;
                }

                if (fechaN != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.fechaNacimiento=:fechaN ");
                    ponerAnd = true;
                }

                if (codSexo != null && !codSexo.equals('-')) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.sexo=:codSexo ");
                    ponerAnd = true;
                }

                if (codiOficina != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.codOficina=:codOficina ");
                    ponerAnd = true;
                }

                q = em.createQuery(Hql.toString());

                if (apellido1 != null && apellido1.length() > 0) {
                    q.setParameter("apellido1", apellido1);
                }
                if (apellido2 != null && apellido2.length() > 0) {
                    q.setParameter("apellido2", apellido2);
                }
                if (nombre1 != null && nombre1.length() > 0) {
                    q.setParameter("nombre1", nombre1);
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    q.setParameter("nombre2", nombre2);
                }
                if (fechaN != null) {
                    q.setParameter("fechaN", fechaN);
                }
                if (codSexo != null && !codSexo.equals('-')) {
                    q.setParameter("codSexo", codSexo.toString());
                }

                if (codiOficina != null) {
                    //oficina.setCodOficina(codiOficina);  
                    q.setParameter("codOficina", codiOficina);
                }

                listVniprcn = q.getResultList();
            } else {
                listVniprcn = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(codiOficina, nombre1, nombre2,
                        apellido1, apellido2, fechaN, codSexo.toString());
            }
            hayRegistros = listVniprcn != null && !listVniprcn.isEmpty();
            ejecutada = true;

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }

        return listVniprcn;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se marca el metodo como deprecated ya que la clase
     * PostGrabacionRCNBeans que es la que lo usa esta deprecada</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param numDoc
     * @return
     * @deprecated
     */
    @Deprecated
    @Override
    public List<SircRCNNip> validarExistenciaDeUnInscrito(String numDoc) {
        EntityManager em = this.getEntityManager();
        List<SircRCNNip> result = null;
        result = new ArrayList<SircRCNNip>();
        StringBuffer Hql = new StringBuffer();
        boolean ejecutada = true;
        boolean hayRegistros = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarExistenciaDeUnInscrito");
        log.setParametros(numDoc + "");
        log.setUsuario(this.usuario);
        try {
            Hql.append(" select s from SircRCNNip s where s.numDoc=:numDoc  ");

            q = em.createQuery(Hql.toString());
            q.setParameter("numDoc", numDoc);
            result = q.getResultList();
            hayRegistros = result != null && !result.isEmpty();
            ejecutada = true;

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            em.close();
        }

        return result;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se depreca el método ya que la clase que lo usa:
     * PostGrabacionRCNBeans esta deprecada</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     * 
     * @param serial
     * @param fechaInscripcion
     * @param numeroDocIdentidadInscrito
     * @return
     * @deprecated
     */
    @Deprecated
    @Override
    public List<SircRCNNip> validarRegistroExpedido(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito) {
        EntityManager em = this.getEntityManager();
        List<SircRCNNip> listVniprcn = null;
        listVniprcn = new ArrayList<SircRCNNip>();
        StringBuffer Hql = new StringBuffer();
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarRegistroExpedido");
        log.setParametros(serial + "; " + fechaInscripcion + "; " + numeroDocIdentidadInscrito + "");
        log.setUsuario(this.usuario);

        try {
            Hql.append(" select v from SircRCNNip v where v.serial=:serial and v.fechaInscripcion=:fechaInscripcion  and ");
            Hql.append(" v.numDoc=:numDoc ");
            q = em.createQuery(Hql.toString());
            q.setParameter("serial", serial);
            q.setParameter("fechaInscripcion", fechaInscripcion);
            q.setParameter("numDoc", numeroDocIdentidadInscrito);
            listVniprcn = q.getResultList();
            hayRegistros = listVniprcn != null && !listVniprcn.isEmpty();
            ejecutada = true;

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            em.close();
        }

        return listVniprcn;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCNNip> validarRegistroExpedidoPorConsultaSeriales(String serial, Date fechaInscripcion, String codiOficina) {
        EntityManager em = null;

        List<SircRCNNip> listVniprcn = null;
        boolean ejecutada = true;
        boolean hayRegistros = false;

        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("");
        log.setParametros(serial + ";" + fechaInscripcion + "");
        log.setUsuario(this.usuario);

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                em = this.getEntityManager();
                StringBuilder Hql = new StringBuilder();
                Boolean ponerAnd = false;
                String condicionString = "";
                Hql.append(" select v from SircRCNNip v ");

                if (serial != null && serial.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.serial=:serial ");
                    ponerAnd = true;
                }

                if (fechaInscripcion != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.fechaInscripcion=:fechaInscripcion ");
                    ponerAnd = true;
                }

                if (codiOficina != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    Hql.append(condicionString + " v.codOficina=:codOficina ");
                    ponerAnd = true;
                }

                q = em.createQuery(Hql.toString());

                if (serial != null && serial.length() > 0) {
                    q.setParameter("serial", serial);
                }

                if (fechaInscripcion != null) {
                    q.setParameter("fechaInscripcion", fechaInscripcion);
                }

                if (codiOficina != null) {
                    q.setParameter("codOficina", codiOficina);
                }

                listVniprcn = q.getResultList();
            } else {

                listVniprcn = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion, codiOficina);

            }

            hayRegistros = listVniprcn != null && !listVniprcn.isEmpty();
            ejecutada = true;

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVniprcn;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el método para que llame a
     * {@link #buscarPorImplicado(java.lang.String, java.lang.String, boolean) buscarPorImplicado}</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNip> buscarPorImplicadoInscrito(String nuip) {
        return buscarPorImplicado(nuip, "buscarPorImplicadoInscrito", true);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el método para que llame a
     * {@link #buscarPorImplicado(java.lang.String, java.lang.String, boolean) buscarPorImplicado}</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNip> buscarPorImplicadoInscritos(String nuip) {
        return buscarPorImplicado(nuip, "buscarPorImplicadoInscrito", false);

    }

    @Override
    public List<SircRCNNip> validarExistenciaDeUnInscritoPorMadre(String nuip) {
        EntityManager em = this.getEntityManager();
        List<SircRCNNip> result = null;
        result = new ArrayList<SircRCNNip>();
        StringBuffer Hql = new StringBuffer();
        boolean ejecutada = true;
        boolean hayRegistros = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarExistenciaDeUnInscritoPorMadre");
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);

        try {
            Hql.append(" select s from SircRCNNip s where s.numDocMadre=:numDocMadre ");
            q = em.createQuery(Hql.toString());
            q.setParameter("numDocMadre", nuip);
            result = q.getResultList();
            hayRegistros = result != null && !result.isEmpty();
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            em.close();
        }
        return result;
    }

    @Override
    public List<SircRCNNip> validarExistenciaDeUnInscritoPorPadre(String nuip) {
        EntityManager em = this.getEntityManager();

        List<SircRCNNip> result = null;
        result = new ArrayList<SircRCNNip>();
        StringBuffer Hql = new StringBuffer();
        boolean ejecutada = true;
        boolean hayRegistros = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarExistenciaDeUnInscritoPorPadre");
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);

        try {
            Hql.append(" select s from SircRCNNip s where s.numDocPadre=:numDocPadre ");
            q = em.createQuery(Hql.toString());
            q.setParameter("numDocPadre", nuip);
            result = q.getResultList();
            hayRegistros = result != null && !result.isEmpty();
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            em.close();
        }
        return result;

    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el método para que llame a
     * {@link #buscarPorImplicado(java.lang.String, java.lang.String, boolean) buscarPorImplicado}</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNip> buscarPorImplicadoMadre(String nuip) {
        return buscarPorImplicado(nuip, "buscarPorImplicadoMadre", true);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el método para que llame a
     * {@link #buscarPorImplicado(java.lang.String, java.lang.String, boolean) buscarPorImplicado}</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param nuip
     * @return
     */
    @Override
    public List<SircRCNNip> buscarPorImplicadoPadre(String nuip) {
        return buscarPorImplicado(nuip, "buscarPorImplicadoPadre", true);
    }

    /**
     * Busca implicados por nip
     *
     * @param nip el nip a consultar
     * @param nombreConsulta de donde proviene la consulta, este dato se usa en
     * el log
     * @param estadoValido si es true busca solo los registros cuyo estado sean
     * validos
     * @return lista de registros SircRCNNip encontrados.
     * @author José Polo
     */
    private List<SircRCNNip> buscarPorImplicado(String nip, String nombreConsulta, boolean estadoValido) {

        List<SircRCNNip> result = new ArrayList<SircRCNNip>();
        EntityManager em = null;
        boolean ejecutada = true;
        boolean hayRegistros = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta(nombreConsulta);
        log.setParametros(nip + "");
        log.setUsuario(this.usuario);

        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                em = this.getEntityManager();
                StringBuilder Hql = new StringBuilder();
                Hql.append(" select s from SircRCNNip s where s.nip=:nip ");
                if (estadoValido) {
                    Hql.append("and s.estado like '%" + PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO") + "'  ");
                }
                q = em.createQuery(Hql.toString());
                q.setParameter("nip", nip);
                result = q.getResultList();
            } else {
                if (estadoValido) {
                    result = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(nip, ClienteWSUtilities.getListaEstadosValidosWS());
                } else {
                    result = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(nip);
                }
            }
            hayRegistros = result != null && !result.isEmpty();
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return result;
    }
    
   /**
    * <p>
     * Hu-78
     * Metodo que consulta por NAFS y obtiene el Inscrito, Esta consulta se
     * realiza en Sirc, en el webservice de Vrcnip.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaNacimiento
     * @param codSexo
     * 
     * @return La lista SircRCNNip con los datos encontrados.
     */
    @Override
    public List<SircRCNNip> buscarPorNAFSRCNNip(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaNacimiento, String codSexo) {

        List<SircRCNNip> listVniprcn = new ArrayList<SircRCNNip>();
        try {
            listVniprcn = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(nombre1, nombre2,
                    apellido1, apellido2,fechaNacimiento, codSexo);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listVniprcn;
    }
}
