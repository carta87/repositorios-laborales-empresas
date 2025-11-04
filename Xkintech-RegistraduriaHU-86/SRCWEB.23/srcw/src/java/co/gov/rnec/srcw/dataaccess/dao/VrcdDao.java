package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.LogSirc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.text.ParseException;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el metodo {@link #validarExistenciaDeUnFallecidoNuip(java.lang.String, java.lang.String, boolean) validarExistenciaDeUnFallecidoNuip}
 * para eliminar código repetido en {@link #validarExistenciaDeUnFallecido(java.lang.String, java.lang.String) validarExistenciaDeUnFallecido}
 * y en {@link #validarExistenciaDeUnFallecidoAlfaNumerico(java.lang.String, java.lang.String) validarExistenciaDeUnFallecidoAlfaNumerico}
 * </li>
 * </ul>
 * <p>José Polo - 2017-10-02.</p>
 *
 */
public class VrcdDao extends SircGenericController<SircRCD> implements IVrcdDao {

    private static final Logger LOG = Logger.getLogger(VrcdDao.class.getName());
    private static final long serialVersionUID = 1L;
    //Query query;

    public VrcdDao(Oficina oficina, String usuario) {
        super(SircRCD.class, oficina, usuario);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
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
    public List<SircRCD> buscarPorNAFS(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<SircRCD> listVrcd = new ArrayList<SircRCD>();

        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        boolean hayRegistros = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("buscarPorNAFS");
        log.setParametros(apellido1 + ";" + apellido2 + ";" + nombre1 + ";" + nombre2 + ";" + fechaN + "; " + codSexo + ";  " + codiOficina + "");
        log.setUsuario(this.usuario);
        LOG.log(Level.INFO, "Nombre 1 = {0} , apellido es = {1} , sexo={2}", new Object[]{nombre1, apellido1, codSexo});
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append("SELECT v FROM SircRCD v WHERE v.apellido1Fallecido=:apellido1 AND v.nombre1Fallecido=:nombre1 AND v.fechaDefuncion=:fechaDefuncion AND v.sexo=:codSexo ");
                if (apellido2 != null && !apellido2.isEmpty()) {
                    sql.append("AND v.apellido2Fallecido=:apellido2 ");
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    sql.append("AND v.nombre2Fallecido=:nombre2 ");
                }
                if (codiOficina != null) {
                    sql.append("AND v.codOficina=:codOficina ");
                }
                Query query = em.createQuery(sql.toString());
                query.setParameter("fechaDefuncion", fechaN);
                query.setParameter("codSexo", codSexo);
                query.setParameter("nombre1", nombre1);
                query.setParameter("apellido1", apellido1);
                if (apellido2 != null && !apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
                if (nombre2 != null && !nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }
                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcd = query.getResultList();

            } else {
                listVrcd = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2,
                        codSexo.toString(), fechaN, codiOficina);
            }
            LOG.log(Level.INFO, "Realizó la consulta");
            hayRegistros = listVrcd != null && !listVrcd.isEmpty();
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(hayRegistros);
            LOG.log(Level.INFO, "antes de crear el log");
            this.crearRegistroLogSirc(log);
            LOG.log(Level.INFO, "despues de crear el log cerrar em");
            if (em != null) {
                em.close();
            }
            LOG.log(Level.INFO, "cerro em");
        }
        return listVrcd;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @return
     */
    @Override
    public List<SircRCD> validarRegistroExpedido(String serial, Date fechaInscripcion) {
        List<SircRCD> listVrcd = new ArrayList<SircRCD>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("validarRegistroExpedido");
        log.setParametros(serial + ";" + fechaInscripcion + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select s from SircRCD s where s.serial=:serial and s.fechaInscripcion=:fechaInscripcion  and ");
                sql.append(" s.estado  LIKE '%VALIDO'  ");
                Query query = em.createQuery(sql.toString());
                query.setParameter("serial", serial);
                query.setParameter("fechaInscripcion", fechaInscripcion);
                listVrcd = query.getResultList();
            } else {
                listVrcd = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosValidosWS());
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcd != null && !listVrcd.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcd;
    }

    /**
     *
     * @param serial
     * @param fechaDefuncion
     * @param codiOficina
     * @return
     */
    @Override
    public List<SircRCD> validarRegistroExpedido(String serial, Date fechaDefuncion, String codiOficina) {
        List<SircRCD> listVrcd = new ArrayList<SircRCD>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        Boolean ponerAnd = false;
        String condicionString = "";
        boolean ejecutada = false;
        LogSirc log = new LogSirc();
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        log.setNombreConsulta("");
        log.setParametros(serial + ";" + fechaDefuncion + "; " + codiOficina + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select v from SircRCD v ");

                if (serial != null && serial.length() > 0) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.serial=:serial ");
                    ponerAnd = true;
                }

                if (fechaDefuncion != null) {
                    condicionString = (ponerAnd) ? " AND " : " WHERE ";
                    sql.append(condicionString + " v.fechaDefuncion=:fechaDefuncion ");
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

                if (fechaDefuncion != null) {
                    query.setParameter("fechaDefuncion", fechaDefuncion);
                }

                if (codiOficina != null) {
                    query.setParameter("codOficina", codiOficina);
                }
                listVrcd = query.getResultList();
            } else {
                listVrcd = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaDefuncion, codiOficina);
            }
            ejecutada = true;

        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcd != null && !listVrcd.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcd;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del método para que reciba la clase de documento</li>
     * <li>Se edita el metodo para que llame a
     * {@link #validarExistenciaDeUnFallecidoNuip(java.lang.String, java.lang.String, boolean) validarExistenciaDeUnFallecidoNuip}</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     *
     * @param nuip
     * @param claseDoc
     * @return
     */
    @Override
    public List<SircRCD> validarExistenciaDeUnFallecido(String nuip, String claseDoc) {
        return validarExistenciaDeUnFallecidoNuip(nuip, claseDoc, true);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del método para que reciba la clase de documento</li>
     * <li>Se edita el metodo para que llame a
     * {@link #validarExistenciaDeUnFallecidoNuip(java.lang.String, java.lang.String, boolean) validarExistenciaDeUnFallecidoNuip}</li>
     * <li>Se marca el metodo como deprecated</li>
     * </ul>
     * <p>José Polo - 2017-10-30.</p>
     *
     * @param nuip
     * @param claseDoc
     * @return
     * 
     */
    @Override
    public List<SircRCD> validarExistenciaDeUnFallecidoAlfaNumerico(String nuip, String claseDoc) {
        return validarExistenciaDeUnFallecidoNuip(nuip, claseDoc, false);
    }

    /**
     * Valida la existencia de un fallecido usando el nuip. Se crea este metodo
     * para eliminar código repetido en
     * {@link #validarExistenciaDeUnFallecido(java.lang.String, java.lang.String) validarExistenciaDeUnFallecido}
     * y
     * {@link #validarExistenciaDeUnFallecidoAlfaNumerico(java.lang.String, java.lang.String) validarExistenciaDeUnFallecidoAlfaNumerico}
     *
     * @param nuip
     * @param claseDoc
     * @param isNumerico indica si el nuip enviado es numerico o alfanumerico
     * @return
     * @author José Polo
     */
    private List<SircRCD> validarExistenciaDeUnFallecidoNuip(String nuip, String claseDoc, boolean isNumerico) {
        List<SircRCD> listVrcd = new ArrayList<SircRCD>();

        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder();
        LogSirc log = new LogSirc();
        boolean ejecutada = false;
        log.setOficina(super.oficina != null && super.oficina.getCodOficina() != null ? super.oficina.getCodOficina() : null);
        log.setFechaConsulta(new Date());
        if (isNumerico) {
            log.setNombreConsulta("validarExistenciaDeUnFallecido");
            
        } else {
            log.setNombreConsulta("validarExistenciaDeUnFallecidoAlfaNumerico");
        }
        log.setParametros(nuip + "");
        log.setUsuario(this.usuario);
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                sql.append(" select s from SircRCD s where s.numDocIdentidadFallecido=:numDocIdentidadFallecido  ");
                if(!isNumerico){
                    sql.append(" and s.estado like  '%VALIDO'  ");
                }
                Query query = em.createQuery(sql.toString());
                query.setParameter("numDocIdentidadFallecido", nuip);
                listVrcd = query.getResultList();
            } else {
                if(isNumerico){
                    listVrcd = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(claseDoc, nuip);
                }else{
                    listVrcd = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(claseDoc, nuip, ClienteWSUtilities.getListaEstadosValidosWS());
                }
            }
            ejecutada = true;
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            log.setEjecutada(ejecutada);
            log.setHayDatos(listVrcd != null && !listVrcd.isEmpty());
            this.crearRegistroLogSirc(log);
            if (em != null) {
                em.close();
            }
        }
        return listVrcd;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y obtiene el Inscrito, esta consulta se
     * realiza en Sirc, en el webservice de rcd.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion
     * @param codSexo
     * 
     * @return La lista SircRCD con los datos encontrados.
     */
    @Override
    public List<SircRCD> buscarPorNAF(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaDefuncion, String codSexo) {
 
        List<SircRCD> listRcd = new ArrayList<>();
        try {
            listRcd = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2,
                    codSexo,fechaDefuncion);
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listRcd;
    }
}
