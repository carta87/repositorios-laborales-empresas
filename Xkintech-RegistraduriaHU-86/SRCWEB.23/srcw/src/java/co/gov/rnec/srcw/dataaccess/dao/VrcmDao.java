package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.LogSirc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircRCM;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>
 * Se crea el metodo {@link #validarExistenciaDeUnInscritoPorRcm(java.lang.String, java.lang.String, boolean)
 * validarExistenciaDeUnInscritoPorRcm} para eliminar código repetido
 * </li>
 * <li>
 * Se editan los metodos {@link #validarExistenciaDeUnInscritoPorRcmContrayente(java.lang.String, java.lang.String)
 * validarExistenciaDeUnInscritoPorRcmContrayente} y {@link #validarExistenciaDeUnInscritoPorRcmDeLaContrayente(java.lang.String, java.lang.String)
 * validarExistenciaDeUnInscritoPorRcmDeLaContrayente} para que llamen al metodo
 * {@link #validarExistenciaDeUnInscritoPorRcm(java.lang.String, java.lang.String, boolean) validarExistenciaDeUnInscritoPorRcm}
 * </li>
 * </ul>
 * <p>José Polo - 2017-10-30.</p>
 *
 */
public class VrcmDao extends SircGenericController<SircRCM> implements IVrcmDao {

    private static final Logger LOG = Logger.getLogger(VrcmDao.class.getName());
    private static final long serialVersionUID = 1L;

    public VrcmDao(Oficina oficina, String usuario) {
        super(SircRCM.class, oficina, usuario);
    }

    /**
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * 2017-09-19<br>
     * José Polo.
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCM> buscarPorNAFSDelContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<SircRCM> listVrcm = new ArrayList<SircRCM>();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFSDelContrayente");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaC + "; " + codiOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append("select v from SircRCM v where v.primerApellidoContrayente=:apellido1 and v.primerNombreContrayente=:nombre1 and v.fechaCelebracionMatrimonio=:fechaCelebracionMatrimonio ");
                if (apellido2 != null && apellido2.length() > 0) {
                    sql.append("and v.segundoApellidoContrayente=:apellido2 ");
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    sql.append("and v.segundoNombreContrayente=:nombre2 ");
                }
                if (codiOficina != null) {
                    sql.append("and v.codOficina=:codOficina ");
                }
                Query query = em.createQuery(sql.toString());
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaCelebracionMatrimonio", fechaC);
                if (apellido2 != null && !apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }
//			if (codSexo != null && !codSexo.equals('-')) {
//				query.setParameter("codSexo", codSexo);
//			}
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcm = query.getResultList();

            } else {
                listVrcm = ConsultarWebServiceRCM.buscarNAFSircRCM(apellido1, apellido2, nombre1, nombre2, fechaC);
            }
            ejecutada = true;
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcm != null && !listVrcm.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcm;
    }

    /**
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * 2017-09-19<br>
     * José Polo.
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaC
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCM> buscarPorNAFSDeLaContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<SircRCM> listVrcm = new ArrayList<SircRCM>();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = true;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFSDeLaContrayente");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaC + "; " + codiOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                em = this.getEntityManager();
                sql.append(" select v from SircRCM v where v.primerApellidoDeLaContrayente=:apellido1 and v.primerNombreDeLaContrayente=:nombre1 and v.fechaCelebracionMatrimonio=:fechaCelebracionMatrimonio ");
                if (apellido2 != null && apellido2.length() > 0) {
                    sql.append("and v.segundoApellidoDeLaContrayente=:apellido2 ");
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    sql.append("and v.segundoNombreDeLaContrayente=:nombre2 ");
                }
                if (codiOficina != null) {
                    sql.append("and v.codOficina=:codOficina ");
                }
                Query query = em.createQuery(sql.toString());
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaCelebracionMatrimonio", fechaC);
                if (apellido2 != null && apellido2.length() > 0) {
                    query.setParameter("apellido2", apellido2);
                }
                if (nombre2 != null && nombre2.length() > 0) {
                    query.setParameter("nombre2", nombre2);
                }
//			if (codSexo != null && !codSexo.equals('-')) {
//				query.setParameter("codSexo", codSexo);
//			}
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcm = query.getResultList();
            } else {
                listVrcm = ConsultarWebServiceRCM.buscarNAFSircRCM(apellido1, apellido2, nombre1, nombre2, fechaC);
            }
            ejecutada = true;
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcm != null && !listVrcm.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcm;
    }

    /**
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * del contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCM</li>
     * <li>
     * Se edita el metodo para que llame al metodo {@link #validarExistenciaDeUnInscritoPorRcm(java.lang.String, java.lang.String, boolean)
     * validarExistenciaDeUnInscritoPorRcm}
     * </li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     *
     * @param numeroContrayente
     * @param claseDocContrayente
     * @return
     */
    @Override
    public List<SircRCM> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente, String claseDocContrayente) {
        return validarExistenciaDeUnInscritoPorRcm(numeroContrayente, claseDocContrayente, true);
    }

    /**
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del metodo para que reciba el tipo de documento
     * de la contrayente</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCM</li>
     * <li>
     * Se edita el metodo para que llame al metodo {@link #validarExistenciaDeUnInscritoPorRcm(java.lang.String, java.lang.String, boolean)
     * validarExistenciaDeUnInscritoPorRcm}
     * </li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     *
     * @param numeroDeLaContrayente
     * @param claseDocLaContrayente
     * @return
     */
    @Override
    public List<SircRCM> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente, String claseDocLaContrayente) {
        return validarExistenciaDeUnInscritoPorRcm(numeroDeLaContrayente, claseDocLaContrayente, false);
    }

    /**
     * Busca los datos de un contrayente usando el los datos del documento de
     * identidad.
     *
     * @param numeroDocumento
     * @param claseDocContrayente
     * @param isEl
     * @return
     */
    private List<SircRCM> validarExistenciaDeUnInscritoPorRcm(String numeroDocumento, String claseDocContrayente, boolean isEl) {
        EntityManager em = this.getEntityManager();
        List<SircRCM> listVrcm = new ArrayList<SircRCM>();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        Query query;
        if (isEl) {
            log.setNombreConsulta("validarExistenciaDeUnInscritoPorRcmContrayente");
        } else {
            log.setNombreConsulta("validarExistenciaDeUnInscritoPorRcmLaContrayente");
        }
        log.setParametros(numeroDocumento + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select s from SircRCM s where s.numDocContrayente=:numDoc  ");
                query = em.createQuery(sql.toString());
                query.setParameter("numDoc", numeroDocumento);
                listVrcm = query.getResultList();
            } else {
                if (isEl) {
                    listVrcm = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(claseDocContrayente, numeroDocumento, null, null);
                } else {
                    listVrcm = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(null, null, claseDocContrayente, numeroDocumento);
                }
            }
            ejecutada = true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcm != null && !listVrcm.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcm;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-19.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @return
     */
    @Override
    public List<SircRCM> validarRegistroExpedidoPorEdcionSerialesRCM(String serial,
            Date fechaInscripcion, String codOficina) {
        EntityManager em = this.getEntityManager();
        List<SircRCM> listVrcm = new ArrayList<SircRCM>();
        StringBuilder sql = new StringBuilder();
        Boolean ponerAnd = false;
        String condicionString = "";
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("");
        log.setParametros(serial + ";" + fechaInscripcion + "; " + codOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select v from SircRCM v ");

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
                if (codOficina != null) {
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
                if (codOficina != null) {
                    query.setParameter("codOficina", codOficina);
                }
                listVrcm = query.getResultList();

            } else {
                listVrcm = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, codOficina, fechaInscripcion);
            }
            ejecutada = true;
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcm != null && !listVrcm.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcm;
    }

}
