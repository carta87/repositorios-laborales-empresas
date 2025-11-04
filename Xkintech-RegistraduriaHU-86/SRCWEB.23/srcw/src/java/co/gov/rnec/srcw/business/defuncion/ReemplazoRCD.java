/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Vigencia;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.text.ParseException;
import java.util.Arrays;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;

/**
 * <p>
 *
 * <br>
 * Métodos y funciones para lógica de negocio de reemplazo de registro civil de
 * defunción Creación: 23/04/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ReemplazoRCD {

    private static final Logger LOG = Logger.getLogger(ReemplazoRCD.class.getName());

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Oficina que realiza el reemplazo.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el reemplazo.
     */
    private String usuario;

    /**
     * <p>
     * Inicializa un objeto con un archivo de idioma.</p>
     *
     * @param locale indica el idioma a usar en los mensajes.
     *
     * @param oficina oficina donde se realiza el reemplazo.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public ReemplazoRCD(Locale locale, Oficina oficina, String usuario) {
        this.locale = locale;
        this.oficina = oficina;
        this.usuario = usuario;
    }

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación.</p>
     *
     * @return {@link #msgResultado}.
     */
    public String getMsgResultado() {
        return msgResultado;
    }

    /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcd buscarSerialRCD(String serial,Date fechaInscripcion) {
        Rcd rcd = null;
        JpaGenericController<Rcd> rcdDao = new JpaGenericController<Rcd>(Rcd.class);
        String[] params = {"serial","fechaInscripcion"};
        rcd = rcdDao.find("Rcd.findBySerialFecha", params, serial,fechaInscripcion);
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla SIRCRCD
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     *
     * @param serial Número del serial a buscar.
     * @param fechaInscripcion fecha de inscripcion del registro a buscar.
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCD buscarSerialSIRCRCD(String serial, Date fechaInscripcion) {
        SircRCD sircRcd = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion"};
            List<SircRCD> res = rcdDao.findQuery("SircRCD.findBySerialAndFechaInscripcion",
                    params,
                    getSerialSIRC(serial), fechaInscripcion);

            if (res != null && !res.isEmpty()) {
                sircRcd = res.get(0);
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(getSerialSIRC(serial), fechaInscripcion);
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"ReemplazoRCD.buscarSerialSIRCRCD", serial + " fechaInscrip " + fechaInscripcion};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRcd = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        return sircRcd;
    }

    /**
     * Valida si existe el serial en la tabla actualizacionesSirc
     *
     * @param serial Número del serial a buscar
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public ActualizacionesSirc buscarSerialActualizacionesSirc(String serial, Date fechaInscripcion) {
        ActualizacionesSirc actSirc = null;
        JpaGenericController<ActualizacionesSirc> actSircDao = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        String[] params = {"serial", "fechaInscripcion"};
        actSirc = actSircDao.find("ActualizacionesSirc.findBySerialFchInscripcion", params, serial, fechaInscripcion);
        return actSirc;
    }

    /**
     * <p>
     * Buscar información de persona a partir de sus datos de identidad.</p>
     *
     * @param item Item de la opción
     * @param claseDocIdentidad Clase de identificación
     * @param numDocIdentidad Número de documento de identificación
     * @param implicado indica si es para el inscrito (I), el denunciante (D) o
     * los testigos (T).
     *
     * @return Un objeto String con la información del ciudadano organizados en
     * una estructura json.
     */
    public String getInformacionCiudadano(String item, String claseDocIdentidad, String numDocIdentidad, String implicado) {
        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        try {
            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(claseDocIdentidad)
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDocIdentidad)) {
                if (!numDocIdentidad.matches("\\d+")) {
                    ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
                    MessageFormat formatter = new MessageFormat("");
                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                    StringBuilder json = new StringBuilder("error@@@@{\"val\":[");
                    json.append("{\"ins\":\"").append(formatter.format(new Object[]{mensajesError.getString("label.inscrito")})).append("\",");
                    json.append("\"dec\":\"").append(formatter.format(new Object[]{mensajesError.getString("label.declarante")})).append("\",");
                    json.append("\"ts1\":\"").append(formatter.format(new Object[]{mensajesError.getString("label.testigo").concat("1")})).append("\",");
                    json.append("\"ts2\":\"").append(formatter.format(new Object[]{mensajesError.getString("label.testigo").concat("2")})).append("\"}");
                    json.append("]}");

                    return json.toString();
                } else if (!valNumDoc.validarNumDocClase(claseDocIdentidad, numDocIdentidad)) {
                    StringBuilder json = new StringBuilder("error@@@@{\"val\":[");
                    json.append("{\"ins\":\"").append(valNumDoc.getMsgResultado()).append("\",");
                    json.append("\"dec\":\"").append(valNumDoc.getMsgResultado()).append("\",");
                    json.append("\"ts1\":\"").append(valNumDoc.getMsgResultado()).append("\",");
                    json.append("\"ts2\":\"").append(valNumDoc.getMsgResultado()).append("\"}");
                    json.append("]}");

                    return json.toString();
                }
            }

            FormularioValidaciones validacion = null;

            StringBuilder json = new StringBuilder("");
            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    Integer.parseInt(item), "informacionCiudadano", claseDocIdentidad);

            if (validacion != null) {
                String primerNombre = "";
                String segundoNombre = "";
                String primerApellido = "";
                String segundoApellido = "";
                Integer particula = 0;
                Integer estado = 0;
                String sexo = "";
                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Method method = null;
                Object object = null;
                String[] metodos = metodo.split(",");
                Class[] types = new Class[]{String.class};

                for (String str : metodos) {
                    method = this.getClass().getMethod(str, types);
                    object = method.invoke(this, numDocIdentidad);

                    if (object != null) {
                        if (object instanceof SircRCNNuip && ((SircRCNNuip) object).getSerial() != null) {
                            break;
                        } else if (object instanceof SircRCNNip && ((SircRCNNip) object).getSerial() != null) {
                            break;
                        }
                    }
                }

                if (object == null) {
                    existeDoc = false;
                }

                if (object instanceof Ani) {
                    existeDoc = true;
                    Ani ani = (Ani) object;
                    primerNombre = ani.getANINombre1() != null ? ani.getANINombre1() : "";
                    segundoNombre = ani.getANINombre2() != null ? ani.getANINombre2() : "";
                    primerApellido = ani.getANIApellido1() != null ? ani.getANIApellido1() : "";
                    segundoApellido = ani.getANIApellido2() != null ? ani.getANIApellido2() : "";
                    particula = ani.getPARId() != null ? ani.getPARId() : 0;
                    estado = ani.getVIGId();
                    sexo = ani.getANISexo() != null ? ani.getANISexo() : "";

                    List<String> estadosInscrito = Arrays.asList((PropertyGetter.getConfigProperty("ESTADO_CERO") + "," + PropertyGetter.getConfigProperty("ESTADO_DOCE")
                            + "," + PropertyGetter.getConfigProperty("ESTADO_CATORCE") + "," + PropertyGetter.getConfigProperty("ESTADO_VEINTIUNO")
                            + "," + PropertyGetter.getConfigProperty("ESTADO_CINCUENTA_Y_UNO")).split(","));
                    List<String> estadosOtros = Arrays.asList((PropertyGetter.getConfigProperty("ESTADO_CERO") + "," + PropertyGetter.getConfigProperty("ESTADO_DOCE")).split(","));

                    if (implicado != null
                            && ani.getVIGId() != null
                            && ((implicado.equalsIgnoreCase("I") && !estadosInscrito.contains(String.valueOf(ani.getVIGId())))
                            || (!implicado.equalsIgnoreCase("I") && !estadosOtros.contains(String.valueOf(ani.getVIGId()))))) {
                        object = null;

                        String estados;

                        if (!implicado.equalsIgnoreCase("I")) {
                            estados = PropertyGetter.getConfigProperty("ESTADO_CERO") + ", " + PropertyGetter.getConfigProperty("ESTADO_DOCE");
                        } else {
                            estados = PropertyGetter.getConfigProperty("ESTADO_CERO") + "," + PropertyGetter.getConfigProperty("ESTADO_DOCE")
                                    + "," + PropertyGetter.getConfigProperty("ESTADO_CATORCE") + "," + PropertyGetter.getConfigProperty("ESTADO_VEINTIUNO")
                                    + "," + PropertyGetter.getConfigProperty("ESTADO_CINCUENTA_Y_UNO");
                        }

                        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                        MessageFormat formatter = new MessageFormat("", locale);

                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc c = daoClase.find(claseDocIdentidad);

                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.estinvalido"));
                        
                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    
                        String mensajeT1 = formatter.format(new Object[]{1, c.getDescripcion().trim(), numDocIdentidad, vigencia.getVIGDescr(), " uno valido para el proceso"});
                        String mensajeT2 = formatter.format(new Object[]{2, c.getDescripcion().trim(), numDocIdentidad, vigencia.getVIGDescr(), " uno valido para el proceso"});

                        formatter.applyPattern(mensajesError.getString("rrcd.val.error.denunciate.estinvalido"));
                        String mensajeD = formatter.format(new Object[]{2, c.getDescripcion().trim(), numDocIdentidad, vigencia.getVIGDescr(), " uno valido para el proceso"});

                        formatter.applyPattern(mensajesError.getString("rrcd.val.error.inscrito.estinvalido"));
                        String mensajeI = formatter.format(new Object[]{2, c.getDescripcion().trim(), numDocIdentidad, vigencia.getVIGDescr(), " uno valido para el proceso"});

                        json = new StringBuilder("error@@@@{\"val\":[");
                        json.append("{\"ins\":\"").append(mensajeI).append("\",");
                        json.append("\"dec\":\"").append(mensajeD).append("\",");
                        json.append("\"ts1\":\"").append(mensajeT1).append("\",");
                        json.append("\"ts2\":\"").append(mensajeT2).append("\"}");
                        json.append("]}");
                    }
                }

                if (object instanceof SircTI) {
                    existeDoc = true;
                    SircTI sircTI = (SircTI) object;
                    primerNombre = sircTI.getNombre1() != null ? sircTI.getNombre1() : "";
                    segundoNombre = sircTI.getNombre2() != null ? sircTI.getNombre2() : "";
                    primerApellido = sircTI.getApellido1() != null ? sircTI.getApellido1() : "";
                    segundoApellido = sircTI.getApellido2() != null ? sircTI.getApellido2() : "";
                    particula = 0;
                    estado = 0;
                    sexo = sircTI.getSexo() != null ? sircTI.getSexo() : "";
                }

                if (object instanceof SircRCNNuip) {
                    existeDoc = true;
                    SircRCNNuip sircRCN = (SircRCNNuip) object;
                    primerNombre = sircRCN.getNombre1() != null ? sircRCN.getNombre1() : "";
                    segundoNombre = sircRCN.getNombre2() != null ? sircRCN.getNombre2() : "";
                    primerApellido = sircRCN.getApellido1() != null ? sircRCN.getApellido1() : "";
                    segundoApellido = sircRCN.getApellido2() != null ? sircRCN.getApellido2() : "";
                    particula = 0;
                    estado = 0;
                    sexo = sircRCN.getSexo() != null ? sircRCN.getSexo() : "";
                }

                if (object instanceof SircRCNNip) {
                    existeDoc = true;
                    SircRCNNip sircRCN = (SircRCNNip) object;
                    primerNombre = sircRCN.getNombre1() != null ? sircRCN.getNombre1() : "";
                    segundoNombre = sircRCN.getNombre2() != null ? sircRCN.getNombre2() : "";
                    primerApellido = sircRCN.getApellido1() != null ? sircRCN.getApellido1() : "";
                    segundoApellido = sircRCN.getApellido2() != null ? sircRCN.getApellido2() : "";
                    particula = 0;
                    estado = 0;
                    sexo = sircRCN.getSexo() != null ? sircRCN.getSexo() : "";
                }

                if (object != null) {
                    json = new StringBuilder("{\"val\":[");
                    json.append("{\"n1\":\"").append(primerNombre).append("\",");
                    json.append("\"n2\":\"").append(segundoNombre != null ? segundoNombre : "").append("\",");
                    json.append("\"a1\":\"").append(primerApellido).append("\",");
                    json.append("\"a2\":\"").append(segundoApellido != null ? segundoApellido : "").append("\",");
                    json.append("\"p\":\"").append(particula).append("\",");
                    json.append("\"e\":\"").append(estado).append("\",");
                    json.append("\"s\":\"").append(sexo).append("\"}");
                    json.append("]}");
                }
            }
            return json.toString();
        } catch (Exception ex) {
            Logger.getLogger(ReemplazoRCD.class.getName()).log(Level.SEVERE, "getInformacionCiudadano", ex);
            return "";
        }
    }

    /**
     * Lista las notas actuales con la fecha, número, tipo y descripción de la
     * nota
     *
     * @param notas Cadena con estructura de nota de la tabla
     * @return json con los datos encontrados
     * @author Leonardo Herrera Rojas 06/25/2013
     */
    public String listasNotas(String notas) {
        StringBuilder json;
        Notas nota;
        String[] simpleNota;

        String[] grupoNotas = notas.split("\\|");
        json = new StringBuilder("{\"lisnot\":[");

        for (int i = 0; i < grupoNotas.length; i++) {
            simpleNota = grupoNotas[i].split("=");
            JpaGenericController<Notas> daoNotas
                    = new JpaGenericController<Notas>(Notas.class);

            nota = daoNotas.find("Notas.findByCodNota",
                    new String[]{"codNota"},
                    Integer.parseInt(simpleNota[1]));
            json.append("{\"c\":\"").append(nota.getCodNota()).append("\"");
            json.append(",\"n\":\"").append(nota.getDescripcionNota()).append("\"");
            if (simpleNota.length > 2) {
                json.append(",\"d\":\"").append(simpleNota[2]).append("\"");
            } else {
                json.append(",\"d\":\"").append("\"");
            }
            json.append("}");
            json.append(i < grupoNotas.length - 1 ? "," : "");
        }
        json.append("]}");
        return json.toString();
    }

    /**
     * Valida si existe la persona en la tabla ANI del documento de identidad.
     *
     * @param numDocIdentitadFallecido Número del documento de identidad.
     * @return El objeto Ani con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Ani buscarDocumentoAni(String numDocIdentitadFallecido) {
        Ani ani = null;

        try {
            Long.parseLong(numDocIdentitadFallecido);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> aniDao = new JpaGenericController<Ani>(Ani.class);

        ani = aniDao.find(Long.parseLong(numDocIdentitadFallecido));

        return ani;
    }

    /**
     * Valida si existe la persona en la tabla SircTI del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentitadFallecido Número del documento de identidad.
     * @return El objeto SircTI con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentitadFallecido) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentitadFallecido);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentitadFallecido);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"ReemplazoRCD.buscarDocumentoSircTI", numDocIdentitadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircTI;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     * 
     * @param numDocIdentitadFallecido Número del documento de identidad.
     * @return El objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentitadFallecido) {
        SircRCNNip sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            sircRCN = sircRCNDao.find("SircRCNNip.findByNip", new String[]{"nip"}, numDocIdentitadFallecido);
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocIdentitadFallecido);
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"ReemplazoRCD.buscarDocumentoSircRCNNip", numDocIdentitadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * @param numDocIdentitadFallecido
     * @return El objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String numDocIdentitadFallecido) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
            SircRCNNuip sircRCN = null;

            if (numDocIdentitadFallecido.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumerico",
                        new String[]{"nUIPNumerico"}, numDocIdentitadFallecido);
            }

            if (sircRCN == null) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumerico",
                        new String[]{"nUIPAlfanumerico"}, numDocIdentitadFallecido);
            }

            return sircRCN;

        } else {
            SircRCNNuip sircRCNNuip = null;
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentitadFallecido);

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"ReemplazoRCD.buscarDocumentoSircRCNNuip", numDocIdentitadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNuip = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCNNuip;
        }
    }

    /**
     * Grabar o actualizar registro en la tabla actualizacionesSirc .
     *
     * @param actSirc Instancia de la actualizacionesSirc con el registro a
     * actualizar.
     * @param nuevo Indica se es un nuevo registro o se está editando
     * @return Boolean con el resultado del proceso
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public boolean grabarActualizacionesSirc(ActualizacionesSirc actSirc, boolean nuevo) {
        boolean grabado = false;
        String msgString = "";

        if (actSirc == null) {
            msgString = "No hay un datos a guardar.";
            return grabado;
        }

        try {
            JpaGenericController jpaActualizacionesSirc = new JpaGenericController(ActualizacionesSirc.class);
            if (nuevo == true) {
                grabado = jpaActualizacionesSirc.create(actSirc);
            } else {
                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                grabado = true;
            }

            if (!grabado) {
                msgString = jpaActualizacionesSirc.getMsgString();
            }
        } catch (Exception ex) {
            msgString = "Error al grabar el reporte: " + ex.getMessage();

            Logger.getLogger(ReemplazoRCD.class.getName()).log(Level.SEVERE, "grabarActualizacionesSirc - " + msgString, ex);
        }

        return grabado;
    }

    /**
     * Grabar o actualizar registro en la tabla Rcd .
     *
     * @param rcd Instancia de la Rcd con el registro a actualizar.
     * @param nuevo Indica se es un nuevo registro o se está editando
     * @return Boolean con el resultado del proceso
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public boolean grabarRcd(Rcd rcd, boolean nuevo) {
        boolean grabado = false;
        msgResultado = "";

        if (rcd == null) {
            msgResultado = "No hay un datos a guardar.";
            return grabado;
        }

        try {
            JpaGenericController jpaRcd = new JpaGenericController(Rcd.class);
            if (nuevo == true) {
                grabado = jpaRcd.create(rcd);
            } else {
                grabado = jpaRcd.edit(rcd, rcd.getIdRCD());
            }

            if (!grabado) {
                msgResultado = jpaRcd.getMsgString();
            }
        } catch (Exception ex) {
            msgResultado = ex.getMessage();

            Logger.getLogger(ReemplazoRCD.class.getName()).log(Level.SEVERE, "grabarRcd - Error al grabar el reporte", ex);
        }

        return grabado;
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
