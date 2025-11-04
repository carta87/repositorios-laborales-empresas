/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.RangoSerialesAnulados;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircSerial;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.Query;
import javax.persistence.TransactionRequiredException;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.lang.reflect.InvocationTargetException;

/**
 * <p>
 * Se encarga de realizar el proceso de asignación de serial.</p>
 * <p>
 * Fecha de Creación: 7/06/2013</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlAsignarSerial {

    private static final Logger LOG = Logger.getLogger(CtrlAsignarSerial.class.getName());
    /**
     * Mensaje generado al realizar el proceso de asignación de serial.
     */
    private String msgResultado;

    /**
     * Estado inicial del un nuevo rango a usar.
     */
    private String estadoInicial;

    /**
     * Rango de seriales de la oficina que ejecuta el proceso.
     */
    private SircSerial rango;

    /**
     * Manejador de entidades a usar para realizar la asignación automática de
     * un serial.
     */
    private EntityManager em;

    /**
     * Indica si una oficina tiene rangos disponibles, pero el valor inicial de
     * estos no concuerda con el serial indicado por el usuario.
     */
    private boolean tieneDisponible;

    /**
     * Instancia de la clase.
     */
    private static CtrlAsignarSerial asignarSerial;

    /**
     * Oficina que ejecuto la asignación automática.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que ejecuto la asignación automática.
     */
    private String usuario;

    /**
     * Inicializa un objeto.
     */
    private CtrlAsignarSerial(Oficina oficina) {
        this.estadoInicial = "";
        this.oficina = oficina;
    }

    /**
     * Retorna el mensaje generado al realizar el proceso de asignación de
     * serial.
     *
     * @return {@link #msgResultado}.
     */
    public String getMsgResultado() {
        return this.msgResultado;
    }

    /**
     * <p>
     * Retorna un objeto de la clase {@link CtrlAsignarSerial} con el cual se
     * realiza la asignación de seriales automática.</p>
     * <p>
     * Si el objeto {@link #asignarSerial} es nulo, crea uno nuevo.</p>
     *
     * @return objeto de la clase {@link CtrlAsignarSerial}.
     */
    public static synchronized CtrlAsignarSerial getAsignacionSerial(Oficina oficina) {
        if (asignarSerial == null) {
            asignarSerial = new CtrlAsignarSerial(oficina);
        }

        return asignarSerial;
    }

    /**
     * <p>
     * Realiza el proceso de asignación automático de un serial.Si no se
 encuentra un rango de seriales disponible para una oficina, se retorna
 null.</p>
     *
     * @param oficina objeto de la clase
     * {@link co.gov.rnec.srcw.model.Oficina Oficina} con los datos de la
     * oficina a la cual pertenece el usuario.
     * @param tipoRegistro indica el tipo de registro civil (Defunción,
     * Matrimonio o Nacimiento) donde se asignará el serial.
     * @param serial serial ingresado por el usuario.
     * @param locale archivo de internacionalización del lenguaje.
     * @param usr Usuario que inica el proceso 
     * @return serial asignado.
     */
    public synchronized BigInteger asignarSerial(Oficina oficina, String tipoRegistro, BigInteger serial, Locale locale,  String usr) {
        LOG.log(Level.INFO, "Asignar serial - Consultar serial inicio  {0}", usr);
        LOG.log(Level.INFO, "Asignar serial - Esperar a que otro proceso termine inicio {0}", usr);
        while (rango != null) {
            try {
                wait();
            } catch (InterruptedException e) {
            }
        }
        LOG.log(Level.INFO, "Asignar serial - Esperar a que otro proceso termine fin {0}", usr);
        usuario = usr;
        
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        msgResultado = "";

        if (oficina == null || oficina.getCodOficina() == null) {
            formatter.applyPattern(mensajesError.getString("asignacion.serial.sinoficina"));
            msgResultado = formatter.format(new String[]{oficina == null || oficina.getCodOficina() == null ? "null" : oficina.getCodOficina()});
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 1 {0}", usuario);
            return null;
        } else if (tipoRegistro == null || tipoRegistro.isEmpty()) {
            formatter.applyPattern(mensajesError.getString("asignacion.serial.sintiporegistro"));
            msgResultado = formatter.format(new String[]{tipoRegistro == null || tipoRegistro.isEmpty() ? "null" : tipoRegistro});
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 2 {0}", usuario);
            return null;
        } else if (serial == null) {
            formatter.applyPattern(mensajesError.getString("asignacion.serial.sinserial"));
            msgResultado = formatter.format(new String[]{serial == null ? "null" : serial.toString()});
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 3 {0}", usuario);

            return null;
        }

        tieneDisponible = false;
        LOG.log(Level.INFO, "Asignar serial - buscar rango inicio  {0}", usuario);
        this.buscarRango(oficina, tipoRegistro, serial);
        LOG.log(Level.INFO, "Asignar serial - buscar rango fin  {0}", usuario);
        if (rango != null) {
            if (estadoInicial != null && rango.getEstadoRango() != null
                    && estadoInicial.toUpperCase().equals(rango.getEstadoRango().toUpperCase())
                    && (serial.longValue() < rango.getValorInicial().longValue()
                    || serial.longValue() > rango.getValorFinal().longValue())) {
                formatter.applyPattern(mensajesError.getString("asignacion.serial.fuerarango.enuso"));

                Object params = new Object[]{
                    serial.toString(),
                    String.valueOf(rango.getValorInicial().longValue()),
                    String.valueOf(rango.getValorFinal().longValue()),
                    oficina.getDescripcion() != null && !oficina.getDescripcion().isEmpty() ? oficina.getDescripcion() : oficina.getCodOficina(),
                    tipoRegistro
                };

                msgResultado = formatter.format(params);
                LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 4 {0}", usuario);
                return null;
            } else if (estadoInicial != null && rango.getEstadoRango() != null
                    && !estadoInicial.toUpperCase().equals(rango.getEstadoRango().toUpperCase())) {
                rango.setEstadoRango(estadoInicial);
            }

            //se valida que el serial no este en uso.
            if (buscarCoincidenciaSerial(tipoRegistro, serial.toString(), oficina)) {
                formatter.applyPattern(mensajesError.getString("asignacion.serial.usado"));

                Object params = new Object[]{
                    serial.toString(),
                    oficina.getDescripcion() != null && !oficina.getDescripcion().isEmpty() ? oficina.getDescripcion() : oficina.getCodOficina(),
                    tipoRegistro
                };

                msgResultado = formatter.format(params);
                LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 5 {0}", usuario);
                return null;
            }

            //se verifica si el serial esta anulado
            if (verificarSerialAsignar(oficina, tipoRegistro, serial)) {
                formatter.applyPattern(mensajesError.getString("asignacion.serial.anulado"));

                Object params = new Object[]{
                    serial.toString(),
                    oficina.getDescripcion() != null && !oficina.getDescripcion().isEmpty() ? oficina.getDescripcion() : oficina.getCodOficina(),
                    tipoRegistro
                };

                msgResultado = formatter.format(params);
                LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 6 {0}", usuario);
                return null;
            }

            if (rango.getCantSerialesUtilizados() == null || rango.getCantSerialesUtilizados().longValue() <= 0) {
                rango.setCantSerialesUtilizados(new BigInteger("1"));
            } else {
                rango.setCantSerialesUtilizados(rango.getCantSerialesUtilizados().add(new BigInteger("1")));
            }

            if (rango.getCantSerialesUtilizados().longValue() > (rango.getValorFinal().longValue() - rango.getValorInicial().longValue())) {
                JpaGenericController<FormularioValidaciones> validacionesDao
                        = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

                FormularioValidaciones validacion = validacionesDao.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        0, "SircSerial", "EST-C");

                rango.setEstadoRango(validacion != null ? validacion.getContenido() : "CERRADO");
            }
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 7 {0}", usuario);
            return serial;
        } else if (tieneDisponible) {
            formatter.applyPattern(mensajesError.getString("asignacion.serial.fuerarango.disponible"));

            Object params = new Object[]{
                serial.toString(),
                oficina.getDescripcion() != null && !oficina.getDescripcion().isEmpty() ? oficina.getDescripcion() : oficina.getCodOficina(),
                tipoRegistro
            };

            msgResultado = formatter.format(params);
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 8 {0}", usuario);
            return null;
        } else {
            formatter.applyPattern(mensajesError.getString("asignacion.serial.sinrango"));

            Object params = new Object[]{
                oficina.getDescripcion() != null && !oficina.getDescripcion().isEmpty() ? oficina.getDescripcion() : oficina.getCodOficina(),
                tipoRegistro
            };

            msgResultado = formatter.format(params);
            LOG.log(Level.INFO, "Asignar serial - Consultar serial fin 9 {0}", usuario);
            return null;
        }
    }

    /**
     * <p>
     * Busca el rango de serial a usar por una oficina en la asignación
     * automática de un serial.</p>
     * <p>
     * El rango seleccionado es bloqueado para evitar realizar operaciones sobre
     * él.</p>
     *
     * @param oficina objeto de la clase
     * {@link co.gov.rnec.srcw.model.Oficina Oficina} con los datos de la
     * oficina a la cual pertenece el usuario.
     * @param tipoRegistro indica el tipo de registro civil (Defunción,
     * Matrimonio o Nacimiento) donde se asignará el serial.
     * @param serial serial ingresado por el usuario.
     */
    private void buscarRango(Oficina oficina, String tipoRegistro, BigInteger serial) {
        FormularioValidaciones validacion;
        rango = null;

        JpaGenericController<FormularioValidaciones> validacionesDao
                = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

        validacion = validacionesDao.find("FormularioValidaciones.findByFormularioDatos",
                new String[]{"idItem", "dato", "campo"},
                0, "SircSerial", "EST-U");

        if (validacion != null && validacion.getContenido() != null) {
            estadoInicial = validacion.getContenido();

            JpaGenericController<SircSerial> rangoDao = new JpaGenericController<SircSerial>(SircSerial.class);
            em = rangoDao.getEntityManager();

            Query query = em.createNamedQuery("SircSerial.findByOficinaRegistroEstado");
            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("estadoRango", validacion.getContenido());
            query.setParameter("tipoRegistro", tipoRegistro);

            List<SircSerial> results = query.getResultList();

            //se bloquea el rango
            if (results != null && !results.isEmpty()) {
                rango = results.get(0);

                try {
                    em.lock(rango, LockModeType.PESSIMISTIC_READ);
                    em.lock(rango, LockModeType.PESSIMISTIC_WRITE);
                } catch (TransactionRequiredException e) {
                }
            }

            if (rango == null) {
                validacion = validacionesDao.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        0, "SircSerial", "EST-D");

                if (validacion != null && validacion.getContenido() != null) {
                    query = em.createNamedQuery("SircSerial.findByOficinaRegistroEstado");
                    query.setParameter("codOficina", oficina.getCodOficina());
                    query.setParameter("estadoRango", validacion.getContenido());
                    query.setParameter("tipoRegistro", tipoRegistro);

                    results = query.getResultList();

                    //se bloquea el rango
                    if (results != null && !results.isEmpty()) {
                        tieneDisponible = true;

                        for (SircSerial s : results) {
                            if (serial.equals(s.getValorInicial())) {
                                tieneDisponible = false;
                                rango = s;

                                try {
                                    em.lock(rango, LockModeType.PESSIMISTIC_READ);
                                    em.lock(rango, LockModeType.PESSIMISTIC_WRITE);
                                } catch (TransactionRequiredException e) {
                                }

                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * <p>
     * Finaliza y libera para otros hilos el proceso de asignación de
     * serial.</p>
     *
     * <p>
     * Si el parámetro <i>procesoExitoso</i> es <b>true</b> se aplican los
     * cambios en el rango, en caso contrario se deshace los cambios efectuados
     * en el rango.<p>
     *
     * @param procesoExitoso indica si el proceso de asignación se realizó de
     * forma exitosa (true) o no (false).
     */
    public synchronized void terminar(boolean procesoExitoso) {
        if (rango != null && procesoExitoso) {
            JpaGenericController<SircSerial> dao = new JpaGenericController<SircSerial>(SircSerial.class);

            try {
                dao.edit(rango, rango.getIdSIRCSerial());
            } catch (NonexistentEntityException ex) {
                Logger.getLogger(CtrlAsignarSerial.class.getName()).log(Level.SEVERE, "Terminar - NonexistentEntityException", ex);
            } catch (Exception ex) {
                Logger.getLogger(CtrlAsignarSerial.class.getName()).log(Level.SEVERE, "Terminar - Exception", ex);
            }
        }

        if (em != null && em.isOpen()) {
            em.close();
        }

        rango = null;
        this.notify();
    }

    /**
     * <p>
     * Valida si el serial esta en uso o no en el sistema.</p>
     *
     * @param tipoRegistro indica el tipo de registro civil (Defunción,
     * Matrimonio o Nacimiento) donde se asignará el serial.
     *
     * @param serial serial ingresado por el usuario.
     *
     * @param oficina oficina que ejecuta la asignación de serial.
     *
     * @return true si el serial ya está en uso, false en caso contrario.
     */
    private boolean buscarCoincidenciaSerial(String tipoRegistro, String serial, Oficina oficina) {
        if (tipoRegistro.toUpperCase().equals(Rcd.class.getSimpleName().toUpperCase())) {
            return existeRCD(serial, oficina);
        } else if (tipoRegistro.equals(Rcm.class.getSimpleName().toUpperCase())) {
            return existeRCM(serial, oficina);
        } else if (tipoRegistro.equals(Rcn.class.getSimpleName().toUpperCase())) {
            return existeRCN(serial, oficina);
        }
        
        return false;
    }

    /**
     * <p>
     * Verifica si el serial es usado en las tablas sircRCD y RCD.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * 2018-04-19<br>
     * José Polo.
     * </p>
     *
     * @param serial serial ingresado por el usuario.
     *
     * @param oficina información de la oficina donde se buscara el serial.
     *
     * @return true si el serial ya está en uso, false en caso contrario.
     */
    private boolean existeRCD(String serial, Oficina oficina) {
        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCD inicio {0}", usuario);
        boolean existe = false;

        List<SircRCD> sircRCD = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> daoSircRcd = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);
            sircRCD = daoSircRcd.findQuery("SircRCD.findBySerial",
                    new String[]{"serial"}, getSerialSIRC(serial));
        } else {
            try {
                LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCD SIRC {0}", usuario);
                sircRCD = ConsultarWebServiceRCD.buscarSerialSircRCD(serial);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCD == null || sircRCD.isEmpty()) {
            existe = false;
        } else {
            for (SircRCD s : sircRCD) {
                if (s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCD SIRCWEB {0}", usuario);
            JpaGenericController<Rcd> daoRcd = new JpaGenericController<Rcd>(Rcd.class);
            List<Rcd> rcd = daoRcd.findQuery("Rcd.findBySerial",
                    new String[]{"serial"}, serial);

            if (rcd == null || rcd.isEmpty()) {
                existe = false;
            } else {
                for (Rcd r : rcd) {
                    if (r.getCodOficinaRCD().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && r.getCodOficinaRCD().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                        existe = true;
                        break;
                    }
                }
            }
        }
        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCD fin {0}", usuario);
        return existe;
    }

    /**
     * <p>
     * Verifica si el serial es usado en las tablas sircRCM y RCM.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * sircRCM</li>
     * </ul>
     * 2017-09-19<br>
     * José Polo.
     * </p>
     *
     * @param serial serial ingresado por el usuario.
     *
     * @param oficina información de la oficina donde se buscara el serial.
     *
     * @return true si el serial ya está en uso, false en caso contrario.
     */
    private boolean existeRCM(String serial, Oficina oficina) {
        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCM inicio {0}", usuario);
        boolean existe = false;
        List<SircRCM> sircRCMList = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCM> daoSircRcm = new SircGenericController<SircRCM>(SircRCM.class, this.oficina, this.usuario);
            sircRCMList = daoSircRcm.findQuery("SircRCM.findBySerial",
                    new String[]{"serial"}, getSerialSIRC(serial));
        } else {
            try {
                LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCM SIRC {0}", usuario);
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        if (sircRCMList == null || sircRCMList.isEmpty()) {
            existe = false;
        } else {
            for (SircRCM s : sircRCMList) {
                if (s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCM SIRCWEB {0}", usuario);
            JpaGenericController<Rcm> daoRcm = new JpaGenericController<Rcm>(Rcm.class);
            List<Rcm> rcm = daoRcm.findQuery("Rcm.findBySerial",
                    new String[]{"serial"}, serial);

            if (rcm == null || rcm.isEmpty()) {
                existe = false;
            } else {
                for (Rcm r : rcm) {
                    if (r.getCodOficinaRCM().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && r.getCodOficinaRCM().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                        existe = true;
                        break;
                    }
                }
            }
        }

        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCM fin {0}", usuario);
        return existe;
    }

    /**
     * <p>
     * Verifica si el serial es usado en las tablas sircRCNNuip, sircRCNNip y
     * RCN.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * sircRCNuip y sircRCNip</li>oficina</ul>
     * 2018-04-19<br>
     * José Polo.
     * </p>
     *
     * @param serial serial ingresado por el usuario.
     *
     * @param codOficina codOficina de la oficina donde se buscara el serial.
     *
     * @return true si el serial ya está en uso, false en caso contrario.
     */
    private boolean existeRCN(String serial, Oficina oficina) {
        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCN inicio {0}", usuario);
        boolean existe = false;

        List<SircRCNNuip> sircRCNNuip = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> daoSircRcd = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
            sircRCNNuip = daoSircRcd.findQuery("SircRCNNuip.findBySerial",
                    new String[]{"serial"}, getSerialSIRC(serial));
        } else {
            try {
                LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCN nuip| {0}", usuario);
                sircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(serial);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNuip == null || sircRCNNuip.isEmpty()) {
            existe = false;
        } else {
            for (SircRCNNuip s : sircRCNNuip) {
                if (s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            List<SircRCNNip> sircRCNNip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> daoSircRcnNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                sircRCNNip = daoSircRcnNip.findQuery("SircRCNNip.findBySerial",
                        new String[]{"serial"}, getSerialSIRC(serial));
            } else {
                try {
                    LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCN nip {0}", usuario);
                    sircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial);
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (sircRCNNip == null || sircRCNNip.isEmpty()) {
                existe = false;
            } else {
                for (SircRCNNip s : sircRCNNip) {
                    if (s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                        || (oficina.isEsMovil() && s.getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                        existe = true;
                        break;
                    }
                }
            }

            if (!existe) {
                LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCN SIRCWEB {0} ", usuario);
                JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
                List<Rcn> rcn = daoRcn.findQuery("Rcn.findBySerial",
                        new String[]{"serial"}, serial);

                if (rcn == null || rcn.isEmpty()) {
                    existe = false;
                } else {
                    for (Rcn r : rcn) {
                        if (r.getCodOficina().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficina())
                                || (oficina.isEsMovil() && r.getCodOficina().getCodOficina().trim().equalsIgnoreCase(oficina.getCodOficinaAutoriza()))) {
                            existe = true;
                            break;
                        }
                    }
                }
            }
        }

        LOG.log(Level.INFO, "Asignar serial - Consultar Existe RCN fin {0}  ", usuario);
        return existe;
    }

    /**
     * <p>
     * Verifica si el serial esta anulado o no.</p>
     *
     * @param oficina objeto de la clase
     * {@link co.gov.rnec.srcw.model.Oficina Oficina} con los datos de la
     * oficina a la cual pertenece el usuario.
     * @param tipoRegistro indica el tipo de registro civil (Defunción,
     * Matrimonio o Nacimiento) donde se asignará el serial.
     * @param serial serial ingresado por el usuario.
     * @return true si el serial se encuentra anulado, false en caso contrario.
     */
    private boolean verificarSerialAsignar(Oficina oficina, String tipoRegistro, BigInteger serial) {
        JpaGenericController<RangoSerialesAnulados> dao = new JpaGenericController<RangoSerialesAnulados>(RangoSerialesAnulados.class);
        RangoSerialesAnulados serialAnulado = dao.find("RangoSerialesAnulados.findByOficinaRegistroRango",
                new String[]{"codOficina", "tipoRegistro", "serial"},
                oficina.getCodOficina(), tipoRegistro, serial);

        if (serialAnulado != null) {
            return true;
        }

        return false;
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
    }
}
