/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.DatosFormularioNota;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioCampoImplicado;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.HttpSession;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * <p>
 * Clase control encargada de realizar el proceso de reemplazo de serial de
 * RCN.</p>
 * <p>
 * Fecha de Creación: 13/06/2013</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlReemplazoRCN {

    private static final Logger LOG = Logger.getLogger(CtrlReemplazoRCN.class.getName());
    /**
     * Objeto de localización. Usado en la internacionalización de la
     * aplicación.
     */
    private Locale locale;

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Mensaje para informar al usuario sobre el nuip que se asigno.
     */
    private String nuipAsignado;

    /**
     * Nombre del campo del formulario correspondiente a la clase de documento
     * del padre.
     */
    private final String CAMPO_CLASE_DOC_PADRE = "claseDocPadre";

    /**
     * Nombre del campo del formulario correspondiente a la clase de documento
     * de la madre.
     */
    private final String CAMPO_CLASE_DOC_MADRE = "claseDocMadre";

    /**
     * Nombre del campo del formulario correspondiente a la clase de documento
     * del declarante.
     */
    private final String CAMPO_CLASE_DOC_DECLARANTE = "claseDocDeclarante";

    /**
     * Nombre del campo del formulario correspondiente a la clase de documento
     * del testigo 1.
     */
    private final String CAMPO_CLASE_DOC_TESTIGO1 = "claseDocTestigo1";

    /**
     * Nombre del campo del formulario correspondiente a la clase de documento
     * del testigo 2.
     */
    private final String CAMPO_CLASE_DOC_TESTIGO2 = "claseDocTestigo2";

    /**
     * Corresponde al código de la partícula base del sistema.
     */
    private String particulaBase;

    /**
     * Oficina que realiza el reemplazo.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el reemplazo.
     */
    private String usuario;
    
     /**
     * Codigo que identifica a Colombia
     */
    public final static int CODIGO_PAIS_COLOMBIA = Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA"));

    /**
     * <p>
     * Inicializa un objeto {@code CtrlReemplazoRCN} con el objeto de
     * localización a usar.</p>
     *
     * @param locale objeto de localización.
     *
     * @param particulaBase código de la partícula base del sistema.
     *
     * @param oficina oficina donde se realiza el reemplazo.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public CtrlReemplazoRCN(Locale locale, String particulaBase, Oficina oficina, String usuario) {
        this.locale = locale;
        this.msgResultado = "";
        this.particulaBase = particulaBase;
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
     * <p>
     * Retorna el mensaje a mostrar al usuario cuando se asigna un NUIP.</p>
     *
     * @return {@link #nuipAsignado}.
     */
    public String getNuipAsignadoMsg() {
        return this.nuipAsignado;
    }

    /**
     * <p>
     * Realiza el proceso de validación de datos sobre los cuales se realizara
     * el reemplazo de serial.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @param serial número de serial a reemplazar.
     *
     * @param fechaInscripcion fecha de inscripción del serial a reemplazar.
     *
     * @param item
     *
     * @return si existe un RCN en la base de datos retorna un objeto de la
     * clase {@link java.lang.Object Object}, que será una instancia de las
     * clases null null null null null null null null null null null null null null     {@link co.gov.rnec.srcw.model.SircRCNNuip SircRCNNuip}, 
     *         {@link co.gov.rnec.srcw.model.SircRCNNip SircRCNNip} o
     * {@link co.gov.rnec.srcw.model.Rcn Rcn}, dependiendo en que tabla se
     * encuentra el RCN (sircRCNNuip, sircRCNNip o RCN). En caso de que no
     * exista un registro civil se retorna null.
     */
    public Object validarDatosReemplazoRCN(String serial, Date fechaInscripcion, Integer item) {
        boolean valido = true;
        boolean estadoValido;

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            //Se obtienen los estado validos para las tablas sircRCNNuip y sircRCNNip.
            JpaGenericController<FormularioValidaciones> daoFormularioValidaciones
                    = new JpaGenericController<>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoFormularioValidaciones.find(
                    "FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "RRCN-EST", "SIRCRCN");

            int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
            String serialS = serial;

            if (serialS != null && serialS.length() < cantDigitos) {
                String str = "";

                for (int i = 1; i <= (cantDigitos - serialS.length()); i++) {
                    str += "0";
                }

                serialS = str + serialS;
            }

            //se busca el registro en la tabla sircRCNNuip
            SircRCNNuip sircRCNNuip = null;

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNuip> daoSircRCNNuip
                        = new SircGenericController<>(SircRCNNuip.class, this.oficina, this.usuario);
                sircRCNNuip = daoSircRCNNuip.find("SircRCNNuip.findBySerialFchInscripcion",
                        new String[]{"serial", "fechaInscripcion"},
                        serialS, fechaInscripcion);
            } else {
                try {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion);

                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        if (sircRCNNuipList.size() > 1) {
                            Object[] messageArguments = {"CtrlReemplazoRCN.validarDatosReemplazoRCN", serial + " " + fechaInscripcion};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        sircRCNNuip = sircRCNNuipList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (sircRCNNuip != null) {
                if (sircRCNNuip.getEstado() == null || sircRCNNuip.getEstado().isEmpty()) {
                    //No existe un registro civil de nacimiento.
                    Object[] argumentosMensaje = {
                        serial,
                        fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""
                    };

                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.noexiste"));
                    msgResultado = formatter.format(argumentosMensaje);

                    return null;
                }

                estadoValido = false;

                if (validacion != null && validacion.getContenido() != null && sircRCNNuip.getEstado() != null) {
                    List<String> estados = Arrays.asList(validacion.getContenido().toUpperCase().split(","));

                    if (estados.contains(sircRCNNuip.getEstado().toUpperCase())) {
                        estadoValido = true;
                    }
                }

                if (!estadoValido) {
                    valido = false;
                    Object[] argumentosMensaje = {
                        serial,
                        fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        sircRCNNuip.getEstado() != null ? sircRCNNuip.getEstado() : "nulo"
                    };

                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.estado.invalido"));
                    msgResultado = formatter.format(argumentosMensaje);
                }

                return valido ? sircRCNNuip : null;
            }

            SircRCNNip sircRCNNip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                // Se busca en la tabla sircRCNNip
                SircGenericController<SircRCNNip> daoSircRCNNip
                        = new SircGenericController<>(SircRCNNip.class, this.oficina, this.usuario);
                sircRCNNip = daoSircRCNNip.find("SircRCNNip.findBySerialFchInscripcion",
                        new String[]{"serial", "fechaInscripcion"},
                        serialS, fechaInscripcion);
            } else {
                try {
                    List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion);
                    if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                        if (sircRCNNipList.size() > 1) {
                            Object[] messageArguments = {"CtrlReemplazoRCN.validarDatosReemplazoRCN", serial + " " + fechaInscripcion};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        sircRCNNip = sircRCNNipList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }

            if (sircRCNNip != null) {
                if (sircRCNNip.getEstado() == null || sircRCNNip.getEstado().isEmpty()) {
                    //No existe un registro civil de nacimiento.
                    Object[] argumentosMensaje = {
                        serial,
                        fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""
                    };

                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.noexiste"));
                    msgResultado = formatter.format(argumentosMensaje);

                    return null;
                }

                estadoValido = false;

                if (validacion != null && validacion.getContenido() != null && sircRCNNip.getEstado() != null) {
                    List<String> estados = Arrays.asList(validacion.getContenido().toUpperCase().split(","));

                    if (estados.contains(sircRCNNip.getEstado().trim().toUpperCase())) {
                        estadoValido = true;
                    }
                }

                if (!estadoValido) {
                    valido = false;
                    Object[] argumentosMensaje = {
                        serial,
                        fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        sircRCNNip.getEstado() != null ? sircRCNNip.getEstado() : "nulo"
                    };

                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.estado.invalido"));
                    msgResultado = formatter.format(argumentosMensaje);
                }

                return valido ? sircRCNNip : null;
            }

            //Se optienen los estado validos para la tabla RCN.
            validacion = daoFormularioValidaciones.find(
                    "FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "RRCN-EST", "RCN");

            // Se busca en la tabla RCN
            /*JpaGenericController<Rcn> daoRcn = new JpaGenericController<>(Rcn.class);
            Rcn rcn = daoRcn.find("Rcn.findBySerialAndFechaInscripcion",
                    new String[]{"serial", "fechaInscripcion"},
                    serial, fechaInscripcion);

            if (rcn != null) {
                estadoValido = false;

                if (validacion != null && validacion.getContenido() != null && rcn.getEstadoProceso() != null) {
                    List<String> estados = Arrays.asList(validacion.getContenido().toUpperCase().split(","));

                    if (estados.contains(rcn.getEstadoProceso().getCodEstados().trim().toUpperCase())) {
                        estadoValido = true;
                    }
                }

                if (!estadoValido) {
                    valido = false;
                    Object[] argumentosMensaje = {
                        serial,
                        fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        rcn.getEstadoProceso() != null ? rcn.getEstadoProceso().getDescripcion().trim() : "nulo"
                    };

                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.estado.invalido"));
                    msgResultado = formatter.format(argumentosMensaje);
                }

                return valido ? rcn : null;
            }*/

            //No existe un registro civil de nacimiento.
            Object[] argumentosMensaje = {
                serial,
                fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""
            };

            formatter.applyPattern(mensajesError.getString("rrcn.val.serial.noexiste"));
            msgResultado = formatter.format(argumentosMensaje);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "validarDatosReemplazoRCN", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            msgResultado = "{\"e\":1,\"msg\":\"" + mensajesError.getString("error.validar.datos.reemplazo");
            msgResultado += "\":" + e.getMessage() + "\",\"data\":\"\"}";
        }

        return null;
    }

    /**
     * <p>
     * Valida que elementos del formulario debe ser habilitados para que el
     * usuario pueda modificar la información presentada.</p>
     *
     * <p>Modificado:</p>
     * <ul>
     * <li>Se cambia la forma de validación para que se validen todos los campos
     * que requieren validación y se retorne el mensaje de todas las
     * inconsistencias.</li>
     * <li>Se agrega la orden de permitir editar los campos con
     * inconsistencias.</li>
     * </ul>
     * <p>Leonardo Reyes - 28-05-2015</p>
     * 
     * <p>Modificado:</p>
     * <ul>
     * <li>habilitar el campo del numero de identidad cuando el numero sea un
     * nip y el motivo sea cambio de sexo y corrección de facha de nacimiento
     * </li>
     * </ul>
     * <p>Leonardo Herrera Rojas - 29-10-2019</p>
     *
     * @param sesion objeto con la información de la sesión del usuario.
     *
     * @param notas listado de las notas seleccionadas por el usuario como
     * motivos de reemplazo.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @param docAntAReemplazar código del documento antecedente del RCN
     * reemplazado.
     *
     * @param docAntOriginal código del documento antecedente del RCN que se
     * reemplazara.
     *
     * @param r registro RCN a reemplazar
     *
     * @throws Exception si ocurre un error en el proceso de validación de los
     * campos a presentar como editables.
     */
    public void validarFormularioPresentar(HttpSession sesion, List<Notas> notas,
            int item, String docAntAReemplazar, String docAntOriginal,
            Rcn r) throws Exception {
        List<DatosFormularioNota> campos;
        List<Notas> notasMotivos;
        List<Notas> notasObligatoriasRRCN;

        sesion.removeAttribute("hIdInscritoRRCN");
        sesion.removeAttribute("hFiliacionRRCN");
        sesion.removeAttribute("hFchNacRRCN");
        sesion.removeAttribute("hHoraNacRRCN");
        sesion.removeAttribute("hLugNacRRCN");
        sesion.removeAttribute("hIdPadresRRCN");
        sesion.removeAttribute("hNombresInscritoRRCN");
        sesion.removeAttribute("hApellidosInscritoRRCN");
        sesion.removeAttribute("hDeclaranteRRCN");
        sesion.removeAttribute("hReconocimientoRRCN");
        sesion.removeAttribute("hFchInsripcionRRCN");
        sesion.removeAttribute("hGrupoSangRRCN");
        sesion.removeAttribute("hTestigosRRCN");
        sesion.removeAttribute("hNotasRRCN");
        sesion.removeAttribute("hNacionalidadInsRRCN");
        sesion.removeAttribute("hNacionalidadMadreRRCN");
        sesion.removeAttribute("hNacionalidadPadreRRCN");
        sesion.removeAttribute("hSexoRRCN");
        sesion.removeAttribute("hCertificadoVivoRRCN");
        sesion.removeAttribute("notasMotivosRRCN");
        sesion.removeAttribute("reconfirmarRRCN");
        sesion.removeAttribute("INCON_RRCN_NUMDOCINSCRITO");
        sesion.removeAttribute("INCON_RRCN_GR");
        sesion.removeAttribute("INCON_RRCN_SEXO");
        sesion.removeAttribute("INCON_RRCN_DECLARANTE");
        sesion.removeAttribute("INCON_RRCN_PADRES");
        sesion.removeAttribute("INCON_RRCN_TESTIGOS");
        sesion.removeAttribute("validarNAFS");
        sesion.removeAttribute("limpiarNumCertificadoNacidoRRCN");
        sesion.removeAttribute("limpiarTestigosRRCN");
        sesion.removeAttribute("notasObligatoriasRRCN");
        sesion.removeAttribute("txtNotasObligatoriasRRCN");
        sesion.removeAttribute("docAntecedenteRRCN");
        sesion.removeAttribute("clasesDocRRCN");
        sesion.removeAttribute("legitimacionRRCN");
        sesion.removeAttribute("excluirFiliacionRRCN");
        sesion.removeAttribute("descDeclaranteRS");

        sesion.setAttribute("claseSinInformacionRRCN", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"));
        sesion.setAttribute("claseSinTestigoRRCN", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"));

        sesion.setAttribute("rRCNGrabar", true);

        ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
        MessageFormat formatter = new MessageFormat("", locale);

        JpaGenericController<FormularioEvento> daoFrmEvento = new JpaGenericController<FormularioEvento>(FormularioEvento.class);
        FormularioEvento frmEvento = daoFrmEvento.find("FormularioEvento.findTipoRCEnvento",
                new String[]{"tipoRC", "codTipoEventoRCx"},
                PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));

        if (frmEvento != null) {
            JpaGenericController<FormularioValidaciones> daoFrmVal
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones frmVal;
            List<FormularioValidaciones> validaciones;

            JpaGenericController<DatosFormularioNota> daoCampos
                    = new JpaGenericController<DatosFormularioNota>(DatosFormularioNota.class);

            campos = daoCampos.findQuery("DatosFormularioNota.findByEventoNota",
                    new String[]{"tipoRC", "tipoEventoRCx", "notas"},
                    frmEvento.getTipoRC(), frmEvento.getTipoEventoRCx(), notas);

            if (campos != null && !campos.isEmpty()) {
                notasMotivos = new ArrayList<Notas>();
                notasObligatoriasRRCN = new ArrayList<Notas>();

                for (DatosFormularioNota d : campos) {
                    if (d.getTipo().equals(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"))) {
                        //Edición.
                        if (d.getCampo() != null) {
                            sesion.setAttribute(d.getCampo(), true);

                            if (d.getCampo().equals("hNotasRRCN")) {
                                //notas opcionales
                                List<TipoEventoRCx> tipoEventosRCx = new ArrayList<TipoEventoRCx>();
                                tipoEventosRCx.add(new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")));
                                tipoEventosRCx.add(new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));

                                List<String> docAntecedentes = new ArrayList<String>();
                                docAntecedentes.add(docAntOriginal);
                                docAntecedentes.add(docAntAReemplazar);

                                JpaGenericController<Notas> daoNotas = new JpaGenericController<Notas>(Notas.class);

                                List<Notas> notasOpcionales = daoNotas.findQuery("Notas.findByIdDocAntecedentesRCEventos",
                                        new String[]{"tipoRC", "tipoEventosRCx", "codTipoDocAntecedente", "aplica"},
                                        PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                                        tipoEventosRCx,
                                        docAntecedentes,
                                        Boolean.TRUE);

                                if (notasOpcionales != null && !notasOpcionales.isEmpty()) {
                                    sesion.setAttribute("notasOpcionalesRRCN", notasOpcionales);
                                }
                            }
                        }
                    } else if (d.getTipo().equals(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_VALIDACION"))) {
                        //Validación
                        if (d.getCampo() != null) {
                            if (d.getCampo().equals("docAnt")) {
                                frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "dato", "campo"},
                                        item, d.getCampo(), docAntAReemplazar);

                                if (frmVal != null && frmVal.getContenido() != null) {
                                    for (String campo : frmVal.getContenido().split(",")) {
                                        sesion.setAttribute(campo, true);
                                    }
                                } else {
                                    frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                                            new String[]{"idItem", "dato", "campo"},
                                            item, "NOTA", "OTRO");

                                    if (frmVal != null && frmVal.getContenido() != null) {
                                        JpaGenericController<Notas> daoNotas = new JpaGenericController<Notas>(Notas.class);
                                        Notas n = null;

                                        for (String nota : frmVal.getContenido().split(",")) {
                                            n = daoNotas.find(Integer.parseInt(nota));

                                            if (n != null) {
                                                notasObligatoriasRRCN.add(n);
                                            }
                                        }

                                        if (n != null) {
                                            Object[] argumentosMensaje = {
                                                d.getNota().getDescripcionNota()
                                            };

                                            formatter.applyPattern(mensajes.getString("notas.subtitulo.descripcion.obligatorias"));
                                            sesion.setAttribute("txtNotasObligatoriasRRCN", formatter.format(argumentosMensaje));
                                        }
                                    }
                                }

                                validaciones = daoFrmVal.findQuery("FormularioValidaciones.findByFormularioDato",
                                        new String[]{"idItem", "dato"},
                                        item, "M_" + String.valueOf(d.getNota().getCodNota()));

                                if (validaciones != null && !validaciones.isEmpty()) {
                                    String[] camposLimpiar;

                                    for (FormularioValidaciones f : validaciones) {
                                        if (f.getContenido() != null) {
                                            camposLimpiar = f.getContenido().split(",");
                                            for (String s : camposLimpiar) {
                                                sesion.setAttribute(s, true);
                                            }
                                        }
                                    }
                                }
                            } else if (d.getCampo().equals("notaObligatoria")) {
                                notasMotivos.add(d.getNota());
                            }
                        }
                    }
                }

                if (!notasMotivos.isEmpty()) {
                    Notas n;

                    if (notasMotivos.size() > 1) {
                        for (int i = 0; i < notasMotivos.size() - 1; i++) {
                            for (int j = i + 1; j < notasMotivos.size(); j++) {
                                if (notasMotivos.get(i).getDescripcionNota().compareTo(notasMotivos.get(j).getDescripcionNota()) > 0) {
                                    n = notasMotivos.get(i);
                                    notasMotivos.set(i, notasMotivos.get(j));
                                    notasMotivos.set(j, n);
                                }
                            }
                        }
                    }

                    sesion.setAttribute("notasMotivosRRCN", notasMotivos);
                }

                if (!notasObligatoriasRRCN.isEmpty()) {
                    Notas n;

                    if (notasObligatoriasRRCN.size() > 1) {
                        for (int i = 0; i < notasObligatoriasRRCN.size() - 1; i++) {
                            for (int j = i + 1; j < notasObligatoriasRRCN.size(); j++) {
                                if (notasObligatoriasRRCN.get(i).getDescripcionNota().compareTo(notasObligatoriasRRCN.get(j).getDescripcionNota()) > 0) {
                                    n = notasObligatoriasRRCN.get(i);
                                    notasObligatoriasRRCN.set(i, notasObligatoriasRRCN.get(j));
                                    notasObligatoriasRRCN.set(j, n);
                                }
                            }
                        }
                    }

                    sesion.setAttribute("notasObligatoriasRRCN", notasObligatoriasRRCN);
                }
            }

            NumDocValidations nD = new NumDocValidations(this.locale);
            
            //Si la identificacion no es nui para cambio de sexo o correccion de feca de nacimiento no editar nuip
            if (notas.indexOf(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CAMBIO_SEXO")))) >= 0
                    || notas.indexOf(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORR_FECHA_HORA_NAC")))) >= 0) {
                if (r.getNumeroDocIdentidadInscrito() != null && r.getNumeroDocIdentidadInscrito().length() != 11) {
                    sesion.removeAttribute("hIdInscritoRRCN");
                } else {
                    r.setNumeroDocIdentidadInscrito("");
                }
            }

            StringBuilder mensaje = new StringBuilder();
            StringBuilder camposInconsistencia = new StringBuilder();
            String campo;
            boolean error;

            if (r.getCamposInconsistencia() != null) {
                camposInconsistencia.append(r.getCamposInconsistencia());
            }

            //Se validan los campos obligatorios.
            //Inscrito
            if (r.getClaseDocIdentidadInscrito() == null) {
                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                mensaje.append(formatter.format(new Object[]{mensajes.getString("label.clasedoc")}));

                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"));
            } else if (sesion.getAttribute("hIdInscritoRRCN") == null
                    && (r.getNumeroDocIdentidadInscrito() == null || r.getNumeroDocIdentidadInscrito().trim().isEmpty())) {
                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                mensaje.append(formatter.format(new Object[]{mensajes.getString("label.numdoc")}));
            }
            if (sesion.getAttribute("hNombresInscritoRRCN") == null) {
                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                if (r.getPrimerApellidoInscrito() == null || r.getPrimerApellidoInscrito().isEmpty()) {
                    campo = "label.apellido1";
                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOI"));
                } else if (r.getPrimerNombreInscrito() == null || r.getPrimerNombreInscrito().isEmpty()) {
                    campo = "label.nombre1";
                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREI"));
                }
            }
            if (sesion.getAttribute("hFchNacRRCN") == null
                    && r.getFechaNacimientoInscrito() == null) {
                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                mensaje.append(formatter.format(new Object[]{mensajes.getString("label.fecha.nacimiento")}));

                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_FCHNACI"));
            }

            //Se validan los campos con referencias
            //Inscrito
            if (r.getClaseDocIdentidadInscrito() != null && r.getClaseDocIdentidadInscrito().getClaseDoc() != null
                    && (r.getClaseDocIdentidadInscrito().getDescripcion() == null || r.getClaseDocIdentidadInscrito().getDescripcion().isEmpty())) {
                formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadInscrito().getClaseDoc().trim()}));

                if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"))) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"));
                }

                r.setClaseDocIdentidadInscrito(new ClaseDoc(PropertyGetter.getConfigProperty("OTRO")));
            }
            if (r.getClaseDocIdentidadInscrito() != null) {
                if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadInscrito().getClaseDoc(), r.getNumeroDocIdentidadInscrito())
                        || !nD.validarNumDocClase(r.getClaseDocIdentidadInscrito().getClaseDoc(), r.getNumeroDocIdentidadInscrito())
                        || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadInscrito().getClaseDoc(), r.getNumeroDocIdentidadInscrito())) {
                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(nD.getMsgResultado());
                }
            }
            //Grupo Sanguíneo
            if (sesion.getAttribute("hGrupoSangRRCN") == null) {
                if (r.getGrupoSang() != null && r.getGrupoSang().getEquivalenciaSirc() != null && !r.getGrupoSang().getEquivalenciaSirc().isEmpty()
                        && (r.getGrupoSang().getGrupoSangPK() == null
                        || ((r.getGrupoSang().getGrupoSangPK().getGrupoSang() == null || r.getGrupoSang().getGrupoSangPK().getGrupoSang().isEmpty())
                        && (r.getGrupoSang().getGrupoSangPK().getFactorRh() == null || r.getGrupoSang().getGrupoSangPK().getFactorRh().isEmpty())))) {
                    formatter.applyPattern(mensajes.getString("error.validar.gruposang.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(formatter.format(new Object[]{r.getGrupoSang().getEquivalenciaSirc()}));

                    sesion.setAttribute("hGrupoSangRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GS"));
                } else if (r.getGrupoSang().getEquivalenciaSirc().isEmpty()) {
                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString("label.gruposanguineo")}));

                    sesion.setAttribute("hGrupoSangRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GS"));
                }
            }
            //Sexo
            if (sesion.getAttribute("hSexoRRCN") == null) {
                if (r.getSexo() != null && r.getSexo().getCodSexo() != null
                        && r.getSexo().getDescripcion() == null) {
                    formatter.applyPattern(mensajes.getString("error.validar.sexo.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(formatter.format(new Object[]{r.getSexo().getCodSexo()}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GENEROI"));
                } else if (r.getSexo() == null) {
                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString("label.sexo")}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GENEROI"));
                }
            }
            //Lugar Nacimiento
            if (sesion.getAttribute("hLugNacRRCN") == null) {
                Pais p = r.getPaisNacimientoInscrito();
                Depto d = r.getDeptoNacimientoInscrito();
                Mpio m = r.getMpioNacimientoInscrito();

                error = true;
                campo = "";

                if (p == null) {
                    campo = "label.lugar.pais";
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAISNI"));
                } else if (p.getTieneDpto() != null && p.getTieneDpto() && (d == null || d.getCodDepto() <= 0)) {
                    campo = "label.lugar.departamento";
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_DPTONI"));
                } else if (m == null) {
                    campo = "label.lugar.municipio";
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_MPIONI"));
                } else {
                    error = false;
                }

                if (error) {
                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    sesion.setAttribute("hLugNacRRCN", true);
                }

                if (r.getCorregNacimientoInscrito() != null && r.getCorregNacimientoInscrito().getCodCorreg() != 0
                        && (r.getCorregNacimientoInscrito().getDescripcion() == null || r.getCorregNacimientoInscrito().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.correg.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getCorregNacimientoInscrito().getCodCorreg())}));

                    sesion.setAttribute("hLugNacRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CORREGNI"));
                }
                if (m != null && m.getCodMpio() != 0
                        && (m.getDescripcion() == null || m.getDescripcion().isEmpty())) {
                    if (d != null && d.getDescripcion() != null && !d.getDescripcion().isEmpty()) {
                        if (p != null && p.getTieneDpto() != null
                                && ((p.getTieneDpto() && d.getCodDepto() == 0)
                                || (!p.getTieneDpto() && d.getCodDepto() != 0))) {
                            d.setDescripcion(null);
                        }
                    }

                    formatter.applyPattern(mensajes.getString("error.validar.lugar.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{
                        p != null ? (p.getDescripcion() != null ? p.getDescripcion() : String.valueOf(p.getCodPais())) : "null",
                        d != null ? d.getCodDepto() == 0 ? d.getCodDepto() : (d.getDescripcion() != null ? d.getDescripcion() : String.valueOf(d.getCodDepto())) : "null",
                        String.valueOf(m.getCodMpio())
                    }));

                    sesion.setAttribute("hLugNacRRCN", true);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_MPIONI"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_MPIONI"));
                    }
                } else if (d != null
                        && (d.getDescripcion() == null || d.getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.dpto.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(d.getCodDepto())}));

                    sesion.setAttribute("hLugNacRRCN", true);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_DPTONI"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_DPTONI"));
                    }
                } else if (p != null && p.getCodPais() != 0
                        && (p.getDescripcion() == null || p.getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.pais.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(p.getCodPais())}));

                    sesion.setAttribute("hLugNacRRCN", true);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAISNI"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAISNI"));
                    }
                }
            }
            //Inscrito: nacionalidades
            if (sesion.getAttribute("hNacionalidadInsRRCN") == null) {
                if (r.getPrimeraNacionalidadInscrito() != null
                        && (r.getPrimeraNacionalidadInscrito().getDescripcion() == null || r.getPrimeraNacionalidadInscrito().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad1.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getPrimeraNacionalidadInscrito().getCodPais())}));

                    sesion.setAttribute("hNacionalidadInsRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADI"));
                } else if (r.getPrimeraNacionalidadInscrito() == null) {
                    /*formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString("label.nacionalidad.primera")}));*/

                    sesion.setAttribute("hNacionalidadInsRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADI"));
                }
                if (r.getSegundaNacionalidadInscrito() != null
                        && (r.getSegundaNacionalidadInscrito().getDescripcion() == null || r.getSegundaNacionalidadInscrito().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad2.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.inscrito")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getSegundaNacionalidadInscrito().getCodPais())}));

                    sesion.setAttribute("hNacionalidadInsRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADI"));
                }
            }
            //Filiación
            if (sesion.getAttribute("hFiliacionRRCN") == null) {
                if (r.getTipoFiliacion() != null
                        && (r.getTipoFiliacion().getDescripcion() == null || r.getTipoFiliacion().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.filiacion.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(formatter.format(new Object[]{r.getTipoFiliacion().getCodTipoFiliacion()}));

                    sesion.setAttribute("hFiliacionRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TIPOFILIACION"));
                } else if (r.getTipoFiliacion() == null) {
                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString("label.tipo.filiacion")}));

                    sesion.setAttribute("hFiliacionRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TIPOFILIACION"));
                }
            } 
            
            //Padres
            if (sesion.getAttribute("hIdPadresRRCN") == null) {
                //Madre
                if (r.getClaseDocIdentidadMadre() != null && r.getClaseDocIdentidadMadre().getClaseDoc() != null
                        && (r.getClaseDocIdentidadMadre().getDescripcion() == null || r.getClaseDocIdentidadMadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.madre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadMadre().getClaseDoc().trim()}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"));
                }

                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                if (r.getClaseDocIdentidadMadre() == null) {
                    campo = "label.clasedoc";
                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.madre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"));
                    }
                } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())) {
                    error = false;

                    if (r.getNumDocIdentidadMadre() == null || r.getNumDocIdentidadMadre().trim().isEmpty()) {
                        campo = "label.numdoc";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                    }

                    if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadMadre().getClaseDoc(), r.getNumDocIdentidadMadre())
                            || !nD.validarNumDocClase(r.getClaseDocIdentidadMadre().getClaseDoc(), r.getNumDocIdentidadMadre())
                            || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadMadre().getClaseDoc(), r.getNumDocIdentidadMadre())) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(nD.getMsgResultado());
                        error = false;

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                        }
                    }

                    if (r.getPrimerApellidoMadre() == null || r.getPrimerApellidoMadre().isEmpty()) {
                        error = true;
                        campo = "label.apellido1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"));
                    }

                    if (r.getPrimerNombreMadre() == null || r.getPrimerNombreMadre().isEmpty()) {
                        error = true;
                        campo = "label.nombre1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"));
                    }

                    if (!error && PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())) {
                        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                        Ani a = daoAni.find(Long.parseLong(r.getNumDocIdentidadMadre()));

                        if (a != null && a.getANISexo() != null) {
                            sesion.setAttribute("sexoMadre", a.getANISexo());
                        }
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())
                        && r.getNumDocIdentidadMadre() != null && !r.getNumDocIdentidadMadre().trim().isEmpty()) {
                    formatter.applyPattern(mensajes.getString("error.validar.numdoc.clasedoc"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.madre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())
                        && ((r.getPrimerApellidoMadre() != null && !r.getPrimerApellidoMadre().isEmpty())
                        || (r.getPrimerNombreMadre() != null && !r.getPrimerNombreMadre().isEmpty())
                        || r.getPrimeraNacionalidadMadre() != null)) {
                    if (r.getPrimerApellidoMadre() == null || r.getPrimerApellidoMadre().isEmpty()) {
                        campo = "label.apellido1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"));
                        }
                    }

                    if (r.getPrimerNombreMadre() == null || r.getPrimerNombreMadre().isEmpty()) {
                        campo = "label.nombre1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"));
                        }
                    }
                }

                //Padre
                if (r.getClaseDocIdentidadPadre() != null && r.getClaseDocIdentidadPadre().getClaseDoc() != null
                        && (r.getClaseDocIdentidadPadre().getDescripcion() == null || r.getClaseDocIdentidadPadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.padre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadPadre().getClaseDoc().trim()}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"));
                }

                formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                if (r.getClaseDocIdentidadPadre() == null) {
                    campo = "label.clasedoc";
                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.padre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"));
                    }
                } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())) {
                    error = false;

                    if (r.getNumeroDocIdentidadPadre() == null || r.getNumeroDocIdentidadPadre().trim().isEmpty()) {
                        error = true;
                        campo = "label.numdoc";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                    }

                    if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadPadre().getClaseDoc(), r.getNumeroDocIdentidadPadre())
                            || !nD.validarNumDocClase(r.getClaseDocIdentidadPadre().getClaseDoc(), r.getNumeroDocIdentidadPadre())
                            || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadPadre().getClaseDoc(), r.getNumeroDocIdentidadPadre())) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(nD.getMsgResultado());
                        error = false;

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                        }
                    }
                    if (r.getPrimerApellidoPadre() == null || r.getPrimerApellidoPadre().isEmpty()) {
                        error = true;
                        campo = "label.apellido1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"));
                        }
                    }
                    if (r.getPrimerNombrePadre() == null || r.getPrimerNombrePadre().isEmpty()) {
                        error = true;
                        campo = "label.nombre1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"));
                        }
                    }

                    if (!error && PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())) {
                        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                        Ani a = daoAni.find(Long.parseLong(r.getNumeroDocIdentidadPadre()));

                        if (a != null && a.getANISexo() != null) {
                            sesion.setAttribute("sexoPadre", a.getANISexo());
                        }
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())
                        && r.getNumeroDocIdentidadPadre() != null && !r.getNumeroDocIdentidadPadre().trim().isEmpty()) {
                    formatter.applyPattern(mensajes.getString("error.validar.numdoc.clasedoc"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.padre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())
                        && ((r.getPrimerApellidoPadre() != null && !r.getPrimerApellidoPadre().isEmpty())
                        || (r.getPrimerNombrePadre() != null && !r.getPrimerNombrePadre().isEmpty())
                        || r.getPrimeraNacionalidadPadre() != null)) {
                    if (r.getPrimerApellidoPadre() == null || r.getPrimerApellidoPadre().isEmpty()) {
                        campo = "label.apellido1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"));
                        }
                    }

                    if (r.getPrimerNombrePadre() == null || r.getPrimerNombrePadre().isEmpty()) {
                        campo = "label.nombre1";
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                        }
                    }
                }
            } else {
                if (r.getClaseDocIdentidadMadre() != null
                        && PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())) {
                    JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                    Ani a = daoAni.find(Long.parseLong(r.getNumDocIdentidadMadre()));

                    if (a != null && a.getANISexo() != null) {
                        sesion.setAttribute("sexoMadre", a.getANISexo());
                    }
                }

                if (r.getClaseDocIdentidadPadre() != null
                        && PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())) {
                    JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                    Ani a = daoAni.find(Long.parseLong(r.getNumeroDocIdentidadPadre()));

                    if (a != null && a.getANISexo() != null) {
                        sesion.setAttribute("sexoPadre", a.getANISexo());
                    }
                }
            }

            //Nacionalidad Madre
            if (sesion.getAttribute("hNacionalidadMadreRRCN") == null) {
                //Madre
                if (r.getPrimeraNacionalidadMadre() != null
                        && (r.getPrimeraNacionalidadMadre().getDescripcion() == null || r.getPrimeraNacionalidadMadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad1.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.madre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getPrimeraNacionalidadMadre().getCodPais())}));
                    sesion.setAttribute("hNacionalidadMadreRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                }

                if (r.getSegundaNacionalidadMadre() != null
                        && (r.getSegundaNacionalidadMadre().getDescripcion() == null || r.getSegundaNacionalidadMadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad2.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.madre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getSegundaNacionalidadMadre().getCodPais())}));
                    sesion.setAttribute("hNacionalidadMadreRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADM"));
                }

                if (r.getClaseDocIdentidadMadre() != null) {
                    if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())
                            && r.getPrimeraNacionalidadMadre() == null) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(mensajes.getString("exprcn.val.error.primeraNacionalidad"));
                        sesion.setAttribute("hNacionalidadMadreRRCN", true);

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadMadre().getClaseDoc())
                            && ((r.getPrimerApellidoMadre() != null && !r.getPrimerApellidoMadre().isEmpty())
                            || (r.getPrimerNombreMadre() != null && !r.getPrimerNombreMadre().isEmpty()))
                            && r.getPrimeraNacionalidadMadre() == null) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.madre")).append(": ");
                        mensaje.append(mensajes.getString("exprcn.val.error.primeraNacionalidad"));
                        sesion.setAttribute("hNacionalidadMadreRRCN", true);

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                        }
                    }
                }
            }

            //Nacionalidad Padre
            if (sesion.getAttribute("hNacionalidadPadreRRCN") == null) {
                if (r.getPrimeraNacionalidadPadre() != null
                        && (r.getPrimeraNacionalidadPadre().getDescripcion() == null || r.getPrimeraNacionalidadPadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad1.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.padre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getPrimeraNacionalidadPadre().getCodPais())}));
                    sesion.setAttribute("hNacionalidadPadreRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADP"));
                }

                if (r.getSegundaNacionalidadPadre() != null
                        && (r.getSegundaNacionalidadPadre().getDescripcion() == null || r.getSegundaNacionalidadPadre().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.nacionalidad2.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.padre")).append(": ");
                    mensaje.append(formatter.format(new Object[]{String.valueOf(r.getSegundaNacionalidadPadre().getCodPais())}));
                    sesion.setAttribute("hNacionalidadPadreRRCN", true);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADP"));
                }

                if (r.getClaseDocIdentidadPadre() != null) {
                    if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())
                            && r.getPrimeraNacionalidadPadre() == null) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(mensajes.getString("exprcn.val.error.primeraNacionalidad"));
                        sesion.setAttribute("hNacionalidadPadreRRCN", true);

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadPadre().getClaseDoc())
                            && ((r.getPrimerApellidoPadre() != null && !r.getPrimerApellidoPadre().isEmpty())
                            || (r.getPrimerNombrePadre() != null && !r.getPrimerNombrePadre().isEmpty()))
                            && r.getPrimeraNacionalidadPadre() == null) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.padre")).append(": ");
                        mensaje.append(mensajes.getString("exprcn.val.error.primeraNacionalidad"));
                        sesion.setAttribute("hNacionalidadPadreRRCN", true);

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"));
                        }
                    }
                }
            }

            //Declarante
            if (sesion.getAttribute("hDeclaranteRRCN") == null) {
                //Tipo de declarante
                if (r.getTipoDeclarante() != null && !r.getTipoDeclarante().toString().isEmpty()
                        && !r.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))
                        && !r.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    formatter.applyPattern(mensajes.getString("error.validar.declarante.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(formatter.format(new Object[]{r.getTipoDeclarante()}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTE"));
                } else if (r.getTipoDeclarante() == null || r.getTipoDeclarante().toString().trim().isEmpty()) {
                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.declarante")).append(": ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString("label.tipo.denunciante")}));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTE"));
                }

                if (r.getTipoDeclarante() != null && !r.getTipoDeclarante().toString().isEmpty()) {
                    if (r.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))
                            && r.getTipoDeclaranteJuridico() == null) {
                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.declarante")).append(": ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString("label.tipo.denunciante.juridico")}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTEJURIDICO"));
                    } else if (r.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        if (r.getClaseDocIdentidadDeclarante() == null) {
                            campo = "label.clasedoc";
                            mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                            mensaje.append(mensajes.getString("label.declarante")).append(": ");
                            mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"));
                        } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadDeclarante().getClaseDoc())
                                && (r.getNumDocIdentidadDeclarante() == null || r.getNumDocIdentidadDeclarante().isEmpty())) {
                            campo = "label.numdoc";
                            mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                            mensaje.append(mensajes.getString("label.declarante")).append(": ");
                            mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                        }

                        if (r.getClaseDocIdentidadDeclarante() != null) {
                            if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadDeclarante().getClaseDoc(), r.getNumDocIdentidadDeclarante())
                                    || !nD.validarNumDocClase(r.getClaseDocIdentidadDeclarante().getClaseDoc(), r.getNumDocIdentidadDeclarante())
                                    || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadDeclarante().getClaseDoc(), r.getNumDocIdentidadDeclarante())) {
                                mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                                mensaje.append(mensajes.getString("label.declarante")).append(": ");
                                mensaje.append(nD.getMsgResultado());
                                error = false;

                                if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"))) {
                                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                                }
                            }

                            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadDeclarante().getClaseDoc())
                                    && r.getNumDocIdentidadDeclarante() != null && !r.getNumDocIdentidadDeclarante().isEmpty()) {
                                formatter.applyPattern(mensajes.getString("error.validar.numdoc.clasedoc"));

                                mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                                mensaje.append(mensajes.getString("label.declarante")).append(": ");
                                mensaje.append(formatter.format(new Object[]{PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")}));

                                if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"))) {
                                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                                }
                            }
                        }
                        if (r.getPrimerApellidoDeclarante() == null || r.getPrimerApellidoDeclarante().isEmpty()) {
                            campo = "label.apellido1";
                            mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                            mensaje.append(mensajes.getString("label.declarante")).append(": ");
                            mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOD"));
                        }

                        if (r.getPrimerNombreDeclarante() == null || r.getPrimerNombreDeclarante().isEmpty()) {
                            campo = "label.nombre1";
                            mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                            mensaje.append(mensajes.getString("label.declarante")).append(": ");
                            mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRED"));
                        }
                    }
                }

                if (r.getClaseDocIdentidadDeclarante() != null && r.getClaseDocIdentidadDeclarante().getClaseDoc() != null
                        && (r.getClaseDocIdentidadDeclarante().getDescripcion() == null || r.getClaseDocIdentidadDeclarante().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.declarante")).append(": ");
                    mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadDeclarante().getClaseDoc().trim()}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"));
                    }
                }

                //Declarante juridico
                if (r.getTipoDeclaranteJuridico() != null) {
                    JpaGenericController<TipoDeclaranteJuridico> daoDclJ = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
                    TipoDeclaranteJuridico t = daoDclJ.find(r.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

                    if (t == null) {
                        formatter.applyPattern(mensajes.getString("error.validar.declarante.juridico.indefinido"));
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(formatter.format(new Object[]{r.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTEJURIDICO"));
                    }
                }
            }

            //Testigos
            if (sesion.getAttribute("hTestigosRRCN") == null) {
                if (r.getClaseDocIdentidadTestigo1() != null && r.getClaseDocIdentidadTestigo2() != null) {
                    if ((PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc()))
                            && !(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                        campo = "2";

                        formatter.applyPattern(mensajes.getString("error.testigo.claseinvalida"));
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(formatter.format(new Object[]{campo}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                    } else if (!(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc()))
                            && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                        campo = "1";

                        formatter.applyPattern(mensajes.getString("error.testigo.claseinvalida"));
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(formatter.format(new Object[]{campo}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                    }
                }

                if (r.getClaseDocIdentidadTestigo1() != null && r.getClaseDocIdentidadTestigo1().getClaseDoc() != null
                        && (r.getClaseDocIdentidadTestigo1().getDescripcion() == null || r.getClaseDocIdentidadTestigo1().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                    mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadTestigo1().getClaseDoc().trim()}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                    }
                }

                if (r.getClaseDocIdentidadTestigo2() != null && r.getClaseDocIdentidadTestigo2().getClaseDoc() != null
                        && (r.getClaseDocIdentidadTestigo2().getDescripcion() == null || r.getClaseDocIdentidadTestigo2().getDescripcion().isEmpty())) {
                    formatter.applyPattern(mensajes.getString("error.validar.clasedoc.indefinido"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                    mensaje.append(formatter.format(new Object[]{r.getClaseDocIdentidadTestigo2().getClaseDoc().trim()}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                    }
                }

                if (r.getClaseDocIdentidadTestigo1() == null) {
                    campo = "label.clasedoc";

                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                    }
                } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc())
                        && !PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc())) {
                    if (r.getNumDocIdentidadTestigo1() == null || r.getNumDocIdentidadTestigo1().trim().isEmpty()) {
                        campo = "label.numdoc";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                        }
                    }

                    if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadTestigo1().getClaseDoc(), r.getNumDocIdentidadTestigo1())
                            || !nD.validarNumDocClase(r.getClaseDocIdentidadTestigo1().getClaseDoc(), r.getNumDocIdentidadTestigo1())
                            || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadTestigo1().getClaseDoc(), r.getNumDocIdentidadTestigo1())) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                        mensaje.append(nD.getMsgResultado());

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT1"));
                    }

                    if (r.getPrimerApellidoTestigo1() == null || r.getPrimerApellidoTestigo1().isEmpty()) {
                        campo = "label.apellido1";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOT1"));
                    }

                    if (r.getPrimerNombreTestigo1() == null || r.getPrimerNombreTestigo1().isEmpty()) {
                        campo = "label.nombre1";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 1: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRET1"));
                    }
                }

                if (r.getClaseDocIdentidadTestigo1() != null
                        && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc())
                        || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo1().getClaseDoc()))) {
                    if ((r.getNumDocIdentidadTestigo1() != null && !r.getNumDocIdentidadTestigo1().trim().isEmpty())
                            || (r.getPrimerApellidoTestigo1() != null && !r.getPrimerApellidoTestigo1().trim().isEmpty())
                            || (r.getSegundoApellidoTestigo1() != null && !r.getSegundoApellidoTestigo1().trim().isEmpty())
                            || (r.getPrimerNombreTestigo1() != null && !r.getPrimerNombreTestigo1().trim().isEmpty())
                            || (r.getSegundoNombreTestigo1() != null && !r.getSegundoNombreTestigo1().trim().isEmpty())) {
                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio.requerido"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString("label.testigo") + " 1"}));
                    }
                }

                if (r.getClaseDocIdentidadTestigo2() == null) {
                    campo = "label.clasedoc";

                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                    mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                    mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                    mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                    }
                } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc())
                        && !PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc())) {
                    if (r.getNumDocIdentidadTestigo2() == null || r.getNumDocIdentidadTestigo2().trim().isEmpty()) {
                        campo = "label.numdoc";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"));
                    }

                    if (!nD.validarNumDocClaseTipoDato(r.getClaseDocIdentidadTestigo2().getClaseDoc(), r.getNumDocIdentidadTestigo2())
                            || !nD.validarNumDocClase(r.getClaseDocIdentidadTestigo2().getClaseDoc(), r.getNumDocIdentidadTestigo2())
                            || !nD.validarNumDocClaseMax(r.getClaseDocIdentidadTestigo2().getClaseDoc(), r.getNumDocIdentidadTestigo2())) {
                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                        mensaje.append(nD.getMsgResultado());

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"));
                        }
                    }

                    if (r.getPrimerApellidoTestigo2() == null || r.getPrimerApellidoTestigo2().isEmpty()) {
                        campo = "label.apellido1";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOT2"));
                    }

                    if (r.getPrimerNombreTestigo2() == null || r.getPrimerNombreTestigo2().isEmpty()) {
                        campo = "label.nombre1";

                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(mensajes.getString("label.testigo")).append(" 2: ");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString(campo)}));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRET2"));
                    }
                }

                if (r.getClaseDocIdentidadTestigo2() != null
                        && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc())
                        || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(r.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                    if ((r.getNumDocIdentidadTestigo2() != null && !r.getNumDocIdentidadTestigo2().trim().isEmpty())
                            || (r.getPrimerApellidoTestigo2() != null && !r.getPrimerApellidoTestigo2().trim().isEmpty())
                            || (r.getSegundoApellidoTestigo2() != null && !r.getSegundoApellidoTestigo2().trim().isEmpty())
                            || (r.getPrimerNombreTestigo2() != null && !r.getPrimerNombreTestigo2().trim().isEmpty())
                            || (r.getSegundoNombreTestigo2() != null && !r.getSegundoNombreTestigo2().trim().isEmpty())) {
                        formatter.applyPattern(mensajes.getString("error.validar.campo.vacio.requerido"));

                        mensaje.append(mensaje.length() > 0 ? "@@@@" : "");
                        mensaje.append(formatter.format(new Object[]{mensajes.getString("label.testigo") + " 2"}));
                    }
                }
            }

            if (!mensaje.toString().isEmpty()) {
                sesion.setAttribute("mensajeRRcn", mensaje.toString());
                //sesion.setAttribute("rRCNGrabar", false);
            }

          

            validaciones = daoFrmVal.findQuery("FormularioValidaciones.findByFormularioDato",
                    new String[]{"idItem", "dato"},
                    item, "INCON");

            if (validaciones != null && !validaciones.isEmpty()) {
                List<String> listaReconfirmar;

                for (FormularioValidaciones f : validaciones) {
                    if (f.getContenido() != null) {
                        listaReconfirmar = Arrays.asList(f.getContenido().split(","));
                        for (Notas n : notas) {
                            if (listaReconfirmar.contains(n.getCodNota().toString())) {
                                sesion.setAttribute(f.getCampo(), Boolean.TRUE);
                                break;
                            }
                        }
                    }
                }
            }

            frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL", "NAFS");

            if (frmVal != null && frmVal.getContenido() != null) {
                List<String> listaReconfirmar = Arrays.asList(frmVal.getContenido().split(","));

                for (Notas n : notas) {
                    if (listaReconfirmar.contains(n.getCodNota().toString())) {
                        sesion.setAttribute("validarNAFS", Boolean.TRUE);
                        break;
                    }
                }
            }

            frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDato",
                    new String[]{"idItem", "dato"},
                    item, "MOTIVO");

            if (frmVal != null && frmVal.getContenido() != null) {
                List<String> listaMotivos = Arrays.asList(frmVal.getCampo().split(","));

                for (Notas n : notas) {
                    if (listaMotivos.contains(n.getCodNota().toString())) {
                        sesion.setAttribute("Antecedente", frmVal.getContenido());
                        break;
                    }
                }
            }

            for (Notas n : notas) {
                if (n.getCodNota().toString().equals(PropertyGetter.getConfigProperty("LEGITIMACION"))
                        || n.getCodNota().toString().equals(PropertyGetter.getConfigProperty("RECONOCIMIENTO_PATERNO_O_MATERNO"))
                        || n.getCodNota().toString().equals(PropertyGetter.getConfigProperty("IMPUGNACION"))) {
                    sesion.setAttribute("legitimacionRRCN", Boolean.TRUE);
                    sesion.setAttribute("excluirFiliacionRRCN", PropertyGetter.getConfigProperty("FILIACION_LEGITIMO"));

                    break;
                }
            }

            r.setCamposInconsistencia(camposInconsistencia.toString());

            if (r.getClaseDocIdentidadInscrito() == null) {
                r.setClaseDocIdentidadInscrito(new ClaseDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")));
            }
        } else {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            throw new Exception(mensajesError.getString("error.validar.reemplazo.campos.editables"));
        }
    }

    /**
     * <p>
     * Realiza las validaciones respectivas sobre el número del documento
     * ingresado para el inscrito.</p>
     * <p>
     * Retorna un objeto {@code String} con estructura JSON con el resultado de
     * la validación, y pueden ser:</p>
     * <p>
     * La estructura a usar es:
     * <i>{"e":codigoError,"msg":mensaje,"part":tieneParticula,"data":datos}</i>;
     * donde:</p>
     * <ul>
     * <li>codigoError: puede ser 0 (no se presento ningún error de validación),
     * 1 (se solicita la modificación del número de identificación o que se
     * cancele la operación), 2 (se cancela el proceso de reemplazo), 3 (no se
     * tiene en número de documento de identidad del inscrito), 4 (el número de
     * identidad no es numérico) o 5 (no se tiene la fecha de nacimiento del
     * inscrito).</li>
     * <li>mensaje: es el mensaje a mostrar al usuario, es vacio si no se
     * presento un error al validar el número de identificación.</li>
     * <li>tieneParticula: indica si el inscrito maneja las partículas DE o VDA
     * (1), o no (0).</li>
     * <li>datos: es vacio si se produjo un error en la validación, en caso
     * contrario presenta la siguiente estructura:<br>
     * {"c":"nombre1Nacimiento", "v":"nombre1"},<br>
     * {"c":"nombre2Nacimiento", "v":"nombre2"},<br>
     * {"c":"apellido1Nacimiento", "v":"apellido1"},<br>
     * {"c":"apellido2Nacimiento", "v":"apellido2"},<br>
     * {"c":"particulaNacimiento", "v":"particula"},<br>
     * {"c":"sexo", "v":"sexo"},<br>
     * {"c":"fechaNacimiento", "v":"fechaNacimiento"},<br>
     * {"c":"horaNacimiento", "v":"horaNacimiento"},<br>
     * {"c":"grupoSanguineo", "v":"grupoSanguineo"},<br>
     * {"c":"factorRH", "v":"factorRH"},<br>
     * {"c":"paisNacimiento", "v":"paisNacimiento"},<br>
     * {"c":"departamentoNacimiento", "v":"deptoNacimiento"},<br>
     * {"c":"municipioNacimiento", "v":"mpioNacimiento"},<br>
     * {"c":"corregimientoNacimiento", "v":"corregNacimiento"}
     * </li>
     * </ul>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @param sesion objeto <code>HttpSession</code> con la información de
     * sesión del usuario.
     *
     * @param numDoc número de identificación del inscrito.
     *
     * @param fchNac fecha de nacimiento del inscrito.
     *
     * @param oficina objeto de la clase
     * {@link co.gov.rnec.srcw.model.Oficina Oficina} con la información de la
     * oficina del usuario.
     *
     * @return objeto {@code String} con el resultado de la validación en una
     * estructura JSON.
     *
     *      *
     * Modificado: incluir en la búsqueda de la información del inscrito, la
     * primera nacionalidad cuando el registro se encuentre en Ani Fecha:
     * 09-04-2015 Autor: Leonardo Herrera Rojas
     *
     */
    public String validarDocumentoInscrito(HttpSession sesion, String numDoc, Date fchNac, Oficina oficina, Boolean cambioSexo) throws Exception {
        StringBuilder resultado = new StringBuilder();

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("", locale);

        String mensaje = "";
        
        try {
            
            if (!cambioSexo) {
                if (numDoc == null || numDoc.isEmpty()) {
                    //No se tiene un número de documento de identidad.
                    resultado.append("{\"e\":3,\"part\":0,\"msg\":\"");
                    resultado.append(mensajesError.getString("exprcn.error.numdocinscrito"));
                    resultado.append("\",\"data\":\"\"}");
                } else if (!numDoc.matches("\\d+")) {
                    //El número de identidad debe ser numerico.
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                    mensaje = mensajesError.getString("error.validar.numdoc");
                    mensaje += ": " + mensajesError.getString("error.validar.numero");

                    resultado.append("{\"e\":4,\"part\":0,\"msg\":\"");
                    resultado.append(mensaje);
                    resultado.append("\",\"data\":\"\"}");
                } else if (fchNac == null) {
                    //No se tiene un número de documento de identidad.
                    resultado.append("{\"e\":5,\"part\":0,\"msg\":\"");
                    resultado.append(mensajesError.getString("exprcn.error.inscrito.fchnacimiento"));
                    resultado.append("\",\"data\":\"\"}");
                } else {
                    String nombre1 = "";
                    String nombre2 = "";
                    String apellido1 = "";
                    String apellido2 = "";
                    String particula = this.particulaBase;
                    String sexo = "";
                    String fechaNacimiento = "";
                    String horaNacimiento = "";
                    String grupoSanguineo = "";
                    String factorRH = "";
                    String paisNacimiento = "";
                    String deptoNacimiento = "";
                    String mpioNacimiento = "";
                    String corregNacimiento = "";
                    String primeraNacionalidad = "";

                    boolean hayError = false;
                    boolean esNuip = false;
                    boolean esTI = false;
                    boolean esRCN = false;
                    boolean esNIP = false;

                    int error = 0;

                    JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
                    FormularioValidaciones frm;

                    if (numDoc.length() < 10) {
                        esNuip = true;
                    } else if (numDoc.length() == 10) {
                        frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                new String[]{"idItem", "dato", "campo"},
                                new Integer(0), "V-EDAD", "RCN");

                        Date fechaActual = new Date();

                        Calendar c = Calendar.getInstance();
                        c.setTime(fchNac);
                        c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                        if (c.getTime().after(fechaActual)) {
                            esRCN = true;
                        } else {
                            frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                    new String[]{"idItem", "dato", "campo"},
                                    new Integer(0), "V-EDAD", "MAYOR");

                            //Se suman los años a la fecha de nacimiento para verificar si el inscrito tiene menos de 18 años.
                            c.setTime(fchNac);
                            c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                            if (c.getTime().after(fechaActual)) {
                                esTI = true;
                            } else {
                                esNuip = true;
                            }
                        }
                    } else if (numDoc.length() == 11) {
                        esNIP = true;
                    } else {
                        mensaje = mensajesError.getString("rrcm.val.error.documento.identidad.longitud");
                        hayError = true;
                        error = 6;
                    }

                    if (esNIP) {
                        String fecha = numDoc.substring(0, 6);
                        String anio = numDoc.substring(0, 2);
                        String mes = numDoc.substring(2, 4);
                        String dia = numDoc.substring(4, 6);

                        Calendar c = Calendar.getInstance();
                        c.set(Integer.parseInt(anio), Integer.parseInt(mes) - 1, Integer.parseInt(dia));

                        String fechaStr = DateOperations.getFechaFormateada(c.getTime(), DateOperations.DATE_FORMAT_AAMMDD);

                        if (anio.equals("00")) {
                            fecha = "01" + fecha.substring(2, 6);
                        }

                        if (!fecha.equals(fechaStr)) {
                            hayError = true;
                            error = 1;

                            mensaje = mensajesError.getString("rrcn.val.serial.doc.invalido");
                        } else {
                            String nombres;
                            String apellidos;
                            String serial;
                            String fechaIns;
                            boolean existeRegistro = false;

                            SircRCNNip s = null;
                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircRCNNip> daoSircRCNNip
                                        = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                                s = daoSircRCNNip.find("SircRCNNip.findByNip", new String[]{"nip"}, numDoc);
                            } else {
                                try {
                                    List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDoc);
                                    if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                                        if (sircRCNNipList.size() > 1) {
                                            Object[] messageArguments = {"CtrlReemplazoRCN.validarDocumentoInscrito", numDoc};
                                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                        }
                                        s = sircRCNNipList.get(0);
                                    }
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                }
                            }
                            if (s != null) {
                                if (s.getEstado() != null
                                        && (s.getEstado().equals(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"))
                                        || s.getEstado().toUpperCase().equals(PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO").toUpperCase()))) {
                                    nombres = s.getNombre1();
                                    nombres += s.getNombre2() != null ? " " + s.getNombre2() : "";
                                    apellidos = s.getApellido1();
                                    apellidos += s.getApellido2() != null ? " " + s.getApellido2() : "";
                                    serial = s.getSerial() != null ? s.getSerial() : "";
                                    fechaIns = s.getFechaInscripcion() != null
                                            ? DateOperations.getFechaFormateada(s.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                            : "";

                                    JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                                    Oficina o = daoOficina.find(s.getCodOficina());

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.existercn"));

                                    Object[] argumentosMensaje = {
                                        numDoc,
                                        nombres.trim(),
                                        apellidos.trim(),
                                        serial.trim(),
                                        fechaIns.trim(),
                                        o != null && o.getDescripcion() != null ? o.getDescripcion().trim() : (s.getCodOficina() != null ? s.getCodOficina() : "")
                                    };

                                    mensaje = formatter.format(argumentosMensaje).replace("\\n\\", "\\n");
                                    hayError = true;
                                    error = 6;
                                    existeRegistro = true;
                                }
                            }

                            if (!existeRegistro) {
                                JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
                                List<Rcn> rcns = daoRcn.findQuery("Rcn.findByNumeroDocIdentidadInscrito",
                                        new String[]{"numeroDocIdentidadInscrito"}, numDoc);

                                if (rcns != null && !rcns.isEmpty()) {
                                    for (Rcn r : rcns) {
                                        if (r.getEstadoProceso() != null
                                                && (r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim())
                                                || r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO").trim()))) {
                                            existeRegistro = true;
                                        }

                                        if (existeRegistro) {
                                            nombres = r.getPrimerNombreInscrito();
                                            nombres += r.getSegundoNombreInscrito() != null ? " " + r.getSegundoNombreInscrito() : "";
                                            apellidos = r.getPrimerApellidoInscrito();
                                            apellidos += r.getSegundoApellidoInscrito() != null ? " " + r.getSegundoApellidoInscrito() : "";
                                            serial = r.getSerial() != null ? r.getSerial() : "";
                                            fechaIns = r.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(r.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                                    : "";

                                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.existercn"));

                                            Object[] argumentosMensaje = {
                                                numDoc,
                                                nombres.trim(),
                                                apellidos.trim(),
                                                serial.trim(),
                                                fechaIns.trim(),
                                                r.getCodOficina() != null && r.getCodOficina().getDescripcion() != null ? r.getCodOficina().getDescripcion().trim() : ""
                                            };

                                            mensaje = formatter.format(argumentosMensaje).replace("\\n\\", "\\n");
                                            hayError = true;
                                            error = 6;

                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (esNuip) {
                            JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                            Ani a = daoAni.find(Long.parseLong(numDoc));

                            if (a == null) {
                                formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.noexiste"));
                                Object[] argumentosMensaje = {
                                    numDoc
                                };
                                mensaje = formatter.format(argumentosMensaje);
                                hayError = true;
                                error = 1;
                            } else {
                                boolean existe = false;
                                boolean docCancelado = false;

                                FormularioValidaciones frmValValidos = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "dato", "campo"},
                                        new Integer(0), "ESTADOS", "VALIDOS");

                                if (frmValValidos != null && frmValValidos.getContenido() != null) {
                                    List<String> estados = Arrays.asList(frmValValidos.getContenido().split(","));

                                    if (estados.contains(a.getVIGId().toString())) {
                                        existe = true;

                                        FormularioValidaciones frmValCancelados = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                                new String[]{"idItem", "dato", "campo"},
                                                new Integer(0), "ESTADOS", "CANCELADOS");

                                        if (frmValCancelados != null && frmValCancelados.getCampo() != null) {
                                            estados = Arrays.asList(frmValCancelados.getContenido().split(","));

                                            if (estados.contains(a.getVIGId().toString())) {
                                                docCancelado = true;
                                            }
                                        }
                                    }
                                }

                                if (!existe) {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(a.getVIGId());

                                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.cancelado"));
                                    Object[] argumentosMensaje = {
                                        numDoc,
                                        vigencia.getVIGDescr()
                                    };
                                    mensaje = formatter.format(argumentosMensaje);
                                    hayError = true;
                                    error = 1;
                                } else if (docCancelado) {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(a.getVIGId());

                                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.cancelado.muerte"));
                                    Object[] argumentosMensaje = {
                                        numDoc,
                                        vigencia.getVIGDescr()
                                    };
                                    mensaje = formatter.format(argumentosMensaje);
                                    hayError = true;
                                    error = 2;

                                    this.cancelarReemplazo(sesion);
                                } else {
                                    nombre1 = a.getANINombre1();
                                    nombre2 = a.getANINombre2() != null ? a.getANINombre2() : "";
                                    apellido1 = a.getANIApellido1();
                                    apellido2 = a.getANIApellido2() != null ? a.getANIApellido2() : "";
                                    particula = a.getPARId() != null && !a.getPARId().toString().isEmpty() ? a.getPARId().toString() : this.particulaBase;
                                    sexo = a.getANISexo() != null ? a.getANISexo() : "";
                                    fechaNacimiento = a.getANIFchNacimiento() != null
                                            ? DateOperations.getFechaFormateada(a.getANIFchNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                            : "";

                                    grupoSanguineo = a.getGrupoSang() != null ? a.getGrupoSang() : "";
                                    factorRH = a.getFactorRh() != null ? a.getFactorRh() : "-1";
                                    if (a.getPais() != null) {
                                        Pais pais = buscarPaisAni(Integer.valueOf(a.getPais().toString()));
                                        primeraNacionalidad = pais != null ? pais.getCodPais().toString() : "";
                                    }
                                    Pais pais = null;

                                    if (a.getPais() != null) {
                                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                                        pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, a.getPais().intValue());
                                    }

                                    paisNacimiento = pais != null ? pais.getCodPais().toString() : "0";
                                    deptoNacimiento = a.getDepto() != null ? a.getDepto().toString() : "";

                                    if (pais != null && a.getDepto() != null && a.getMpio() != null) {
                                        String str = String.valueOf(a.getMpio());
                                        String codMpio;

                                        while (str.length() < 3) {
                                            str = "0" + str;
                                        }

                                        if (a.getDepto() == 0) {
                                            codMpio = a.getPais().toString() + str;
                                        } else {
                                            codMpio = a.getDepto().toString() + str;
                                        }

                                        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                        Mpio m = daoMpio.find("Mpio.findByCodLugar",
                                                new String[]{"pais", "depto", "codMpio"},
                                                pais.getCodPais(),
                                                a.getDepto(),
                                                Integer.parseInt(codMpio));

                                        mpioNacimiento = m != null ? m.getCodMpio().toString() : "";
                                    }

                                    if (a.getPais() != null && a.getPais().intValue() >= 0
                                            && a.getDepto() != null && a.getDepto().intValue() >= 0
                                            && a.getMpio() != null && a.getMpio().intValue() >= 0
                                            && a.getCorreg() != null && a.getCorreg().shortValue() >= 0) {
                                        String codCorreg = String.valueOf(a.getCorreg());

                                        while (codCorreg.length() < 3) {
                                            codCorreg = "0" + codCorreg;
                                        }

                                        JpaGenericController<Correg> daoCorreg
                                                = new JpaGenericController<Correg>(Correg.class);

                                        Correg correg = daoCorreg.find("Correg.findByIdDeptoMpioAni",
                                                new String[]{"depto", "mpio", "codCorregAni"},
                                                a.getDepto(),
                                                a.getMpio().intValue(),
                                                codCorreg);

                                        corregNacimiento = correg != null ? correg.getIdCorreg().toString() : "";
                                    }
                                }
                            }
                        } else if (esTI) {
                            SircTI s = null;
                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircTI> daoSircTI
                                        = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
                                s = daoSircTI.find("SircTI.findByNumDocIdentidad",
                                        new String[]{"numDocIdentidad"}, numDoc);
                            } else {
                                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDoc);
                                if (sircTIList != null && !sircTIList.isEmpty()) {
                                    if (sircTIList.size() > 1) {
                                        Object[] messageArguments = {"CtrlReemplazoRCN.validarDocumentoInscrito", numDoc};
                                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                    }
                                    s = sircTIList.get(0);
                                }
                            }
                            if (s == null) {
                                formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.noexiste"));
                                Object[] argumentosMensaje = {
                                    numDoc
                                };
                                mensaje = formatter.format(argumentosMensaje);
                                hayError = true;
                                error = 1;
                            } else {
                                nombre1 = s.getNombre1();
                                nombre2 = s.getNombre2() != null ? s.getNombre2() : "";
                                apellido1 = s.getApellido1();
                                apellido2 = s.getApellido2() != null ? s.getApellido2() : "";
                                sexo = s.getSexo() != null ? s.getSexo() : "";
                                fechaNacimiento = s.getFechaNacimiento() != null
                                        ? DateOperations.getFechaFormateada(s.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                        : "";

                                JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class);
                                GrupoSang g = dao.find("GrupoSang.findByEquivalencia",
                                        new String[]{"equivalenciaSirc"},
                                        String.valueOf(s.getCodGrupoSang()));

                                if (g != null) {
                                    grupoSanguineo = g.getGrupoSangPK().getGrupoSang();
                                    factorRH = g.getGrupoSangPK().getFactorRh();
                                } else {
                                    grupoSanguineo = "";
                                    factorRH = "-1";
                                }

                                paisNacimiento = s.getPaisNacimiento() != null ? s.getPaisNacimiento().toString() : "";
                                deptoNacimiento = s.getDeptoNacimiento() != null ? s.getDeptoNacimiento().toString() : "";
                                mpioNacimiento = s.getMpioNacimiento() != null ? s.getMpioNacimiento().toString() : "";
                                corregNacimiento = s.getCorregNacimiento() != null ? s.getCorregNacimiento().toString() : "";

                                if (paisNacimiento != null && deptoNacimiento != null
                                        && mpioNacimiento != null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                    Mpio m;

                                    if (mpioNacimiento.length() <= 3) {
                                        m = daoMpio.find("Mpio.findByLugar",
                                                new String[]{"pais", "depto", "mpio"},
                                                new Pais(s.getPaisNacimiento()),
                                                new Depto(s.getDeptoNacimiento()),
                                                s.getMpioNacimiento());
                                    } else {
                                        m = daoMpio.find(s.getMpioNacimiento());
                                    }

                                    if (m != null) {
                                        mpioNacimiento = String.valueOf(m.getCodMpio());
                                    }
                                }

                                if (s.getDeptoNacimiento() != null && s.getMpioNacimiento() != null
                                        && s.getCorregNacimiento() != null && s.getCorregNacimiento().intValue() >= 0) {
                                    JpaGenericController<Correg> daoCorreg
                                            = new JpaGenericController<Correg>(Correg.class);

                                    Correg correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg",
                                            new String[]{"depto", "mpio", "codCorreg"},
                                            s.getDeptoNacimiento(),
                                            s.getMpioNacimiento(),
                                            s.getCorregNacimiento());

                                    corregNacimiento = correg != null ? correg.getIdCorreg().toString() : "";
                                }
                            }
                        }

                        if (error != 1) {
                            boolean existeRegistro = false;

                            String nombres = "";
                            String apellidos = "";
                            String serial = "";
                            String fechaIns = "";
                            String oficinaReg = "";

                            List<SircRCNNuip> sircRCN = null;
                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                                SircGenericController<SircRCNNuip> daoSircRCNNuip
                                        = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
                                sircRCN = daoSircRCNNuip.findQuery("SircRCNNuip.findByNUIPNumerico",
                                        new String[]{"nUIPNumerico"}, numDoc);
                            } else {
                                try {
                                    sircRCN = ConsultarWebServiceRCN.buscarNuipSircRCN(numDoc);
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                }
                            }

                            if (sircRCN != null && !sircRCN.isEmpty()) {
                                for (SircRCNNuip s : sircRCN) {
                                    if (s.getEstado() != null
                                            && (s.getEstado().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"))
                                            || s.getEstado().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")))) {
                                        existeRegistro = true;
                                    }

                                    if (existeRegistro) {
                                        nombres = s.getNombre1();
                                        nombres += s.getNombre2() != null ? " " + s.getNombre2() : "";
                                        apellidos = s.getApellido1();
                                        apellidos += s.getApellido2() != null ? " " + s.getApellido2() : "";
                                        serial = s.getSerial() != null ? s.getSerial() : "";
                                        fechaIns = s.getFechaInscripcion() != null
                                                ? DateOperations.getFechaFormateada(s.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                                : "";

                                        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                                        Oficina o = daoOficina.find(s.getCodOficina());

                                        oficinaReg = o != null ? o.getDescripcion().trim() : s.getCodOficina() != null ? s.getCodOficina() : "";

                                        break;
                                    }
                                }
                            }

                            if (!existeRegistro) {
                                List<SircRCNNip> sircRCNNip = null;
                                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                    SircGenericController<SircRCNNip> daoSircRCNNip
                                            = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                                    sircRCNNip = daoSircRCNNip.findQuery("SircRCNNip.findByNip",
                                            new String[]{"nip"}, numDoc);
                                } else {
                                    try {
                                        sircRCNNip = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDoc);
                                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                        LOG.log(Level.SEVERE, null, ex);
                                    }
                                }
                                if (sircRCNNip != null && !sircRCNNip.isEmpty()) {
                                    for (SircRCNNip s : sircRCNNip) {
                                        if (s.getEstado() != null
                                                && (s.getEstado().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"))
                                                || s.getEstado().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")))) {
                                            existeRegistro = true;
                                        }

                                        if (existeRegistro) {
                                            nombres = s.getNombre1();
                                            nombres += s.getNombre2() != null ? " " + s.getNombre2() : "";
                                            apellidos = s.getApellido1();
                                            apellidos += s.getApellido2() != null ? " " + s.getApellido2() : "";
                                            serial = s.getSerial() != null ? s.getSerial() : "";
                                            fechaIns = s.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(s.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                                    : "";

                                            JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                                            Oficina o = daoOficina.find(s.getCodOficina());

                                            oficinaReg = o != null ? o.getDescripcion().trim() : s.getCodOficina() != null ? s.getCodOficina() : "";
                                            break;
                                        }
                                    }
                                }
                            }

                            if (!existeRegistro) {
                                JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class);
                                NumDocValidations val = new NumDocValidations();
                                String num = val.completarNumDoc(esNuip ? PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") : "", numDoc);

                                List<Rcn> rcns = daoRCN.findQuery("Rcn.findByNumeroDocIdentidadInscrito",
                                        new String[]{"numeroDocIdentidadInscrito"}, num);

                                if (rcns != null && !rcns.isEmpty()) {
                                    for (Rcn r : rcns) {
                                        if (r.getEstadoProceso() != null
                                                && (r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim())
                                                || r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO").trim()))) {
                                            existeRegistro = true;

                                            nombres = r.getPrimerNombreInscrito() != null ? r.getPrimerNombreInscrito() : "";
                                            nombres += r.getSegundoNombreInscrito() != null ? " " + r.getSegundoNombreInscrito() : "";
                                            apellidos = r.getPrimerApellidoInscrito();
                                            apellidos += r.getSegundoApellidoInscrito() != null ? " " + r.getSegundoApellidoInscrito() : "";
                                            serial = r.getSerial() != null ? r.getSerial() : "";
                                            fechaIns = r.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(r.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                                    : "";

                                            oficinaReg = r.getCodOficina() != null ? r.getCodOficina().getDescripcion().trim() : "";
                                            break;
                                        }
                                    }
                                }
                            }

                            if (existeRegistro) {
                                formatter.applyPattern(mensajesError.getString("exprcn.val.error.existercn"));
                                Object[] argumentosMensaje = {
                                    numDoc,
                                    nombres.trim(),
                                    apellidos.trim(),
                                    serial.trim(),
                                    fechaIns.trim(),
                                    oficinaReg != null ? oficinaReg.trim() : ""
                                };

                                mensaje = formatter.format(argumentosMensaje).replace("\\n\\", "\\n");
                                hayError = true;
                                error = 6;
                            }
                        }
                    }

                    if (hayError) {
                        if (error == 1) {
                            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                            mensaje = mensaje.replace("\\n\\", "\\n");
                            mensaje += "\\n" + mensajesError.getString("asignacion.nuip.msg");
                        }

                        resultado.append("{\"e\":").append(error).append(",\"part\":0,\"msg\":\"").append(mensaje).append("\"}");
                    } else if (esRCN || esNIP) {
                        resultado.append("{\"e\":0,\"part\":0,\"msg\":\"\",\"data\":\"\"}");

                        sesion.setAttribute("INCON_RRCN_NUMDOCINSCRITO", Boolean.FALSE);
                    } else if (esNuip || esTI) {
                        StringBuilder json = new StringBuilder();

                        json.append("{\"c\":\"nombre1Nacimiento\",\"v\":\"").append(nombre1 != null ? nombre1 : "").append("\"},");
                        json.append("{\"c\":\"nombre2Nacimiento\",\"v\":\"").append(nombre2 != null ? nombre2 : "").append("\"},");
                        json.append("{\"c\":\"apellido1Nacimiento\",\"v\":\"").append(apellido1 != null ? apellido1 : "").append("\"},");
                        json.append("{\"c\":\"apellido2Nacimiento\",\"v\":\"").append(apellido2 != null ? apellido2 : "").append("\"},");
                        json.append("{\"c\":\"particulaNacimiento\",\"v\":\"").append(particula).append("\"},");
                        json.append("{\"c\":\"sexo\",\"v\":\"").append(sexo).append("\"},");
                        json.append("{\"c\":\"fechaNacimiento\",\"v\":\"").append(fechaNacimiento).append("\"},");
                        json.append("{\"c\":\"horaNacimiento\",\"v\":\"").append(horaNacimiento).append("\"},");
                        json.append("{\"c\":\"grupoSanguineo\",\"v\":\"").append(grupoSanguineo).append("\"},");
                        json.append("{\"c\":\"factorRH\",\"v\":\"").append(factorRH).append("\"},");
                        json.append("{\"c\":\"paisNacimiento\",\"v\":\"").append(paisNacimiento).append("\"},");
                        json.append("{\"c\":\"departamentoNacimiento\",\"v\":\"").append(deptoNacimiento).append("\"},");
                        json.append("{\"c\":\"municipioNacimiento\",\"v\":\"").append(mpioNacimiento).append("\"},");
                        json.append("{\"c\":\"corregimientoNacimiento\",\"v\":\"").append(corregNacimiento).append("\"},");
                        json.append("{\"c\":\"paisPrimeraNacionalidad\",\"v\":\"").append(primeraNacionalidad).append("\"}");

                        resultado.append("{\"e\":0,\"part\":");

                        if (!particula.isEmpty() && this.particulaBase != null && !particula.equals(this.particulaBase)) {
                            ParticulaDAO daoParticula = new ParticulaDAO();
                            Particula p = daoParticula.buscarParticula(Integer.parseInt(particula));

                            formatter.applyPattern(mensajesError.getString("rrcn.val.inscrito.particula"));

                            Object[] argumentosMensaje = {
                                numDoc,
                                p.getPARDescr()
                            };

                            resultado.append("1,\"msg\":\"").append(formatter.format(argumentosMensaje)).append("\"");
                        } else {
                            resultado.append("0,\"msg\":\"\"");
                        }

                        resultado.append(",\"data\":[");
                        resultado.append(json);
                        resultado.append("]}");

                        //Se crea objeto para validar inconsistencias del inscrito
                        Rcn rcn = new Rcn();
                        rcn.setNumeroDocIdentidadInscrito(numDoc);
                        rcn.setPrimerApellidoInscrito(apellido1);
                        rcn.setParticulaInscrito(particula);
                        rcn.setSegundoApellidoInscrito(apellido2);
                        rcn.setPrimerNombreInscrito(nombre1);
                        rcn.setSegundoNombreInscrito(nombre2);
                        rcn.setSexo(!sexo.isEmpty() ? new Sexo(sexo) : null);
                        rcn.setGrupoSang(grupoSanguineo != null && factorRH != null
                                ? new GrupoSang(grupoSanguineo, factorRH) : null);
                        rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                                ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                : fchNac);
                        rcn.setPaisNacimientoInscrito(!paisNacimiento.isEmpty() ? new Pais(new Integer(paisNacimiento)) : null);
                        rcn.setDeptoNacimientoInscrito(!deptoNacimiento.isEmpty() ? new Depto(new Short(deptoNacimiento)) : null);
                        rcn.setMpioNacimientoInscrito(!mpioNacimiento.isEmpty() ? new Mpio(new Integer(mpioNacimiento)) : null);
                        rcn.setCorregNacimientoInscrito(!corregNacimiento.isEmpty() ? new Correg(new Integer(corregNacimiento)) : null);

                        sesion.setAttribute("reemplazoRCN", rcn);
                    }
                }
            } else {
                if (numDoc == null || numDoc.isEmpty()) {
                    //No se tiene un número de documento de identidad.
                    resultado.append("{\"e\":1,\"msg\":\"");
                    resultado.append(mensajesError.getString("exprcn.error.numdocinscrito"));
                    resultado.append("\"}");
                } else if (!numDoc.matches("\\d+")) {
                    //El número de identidad debe ser numerico.
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                    mensaje = mensajesError.getString("error.validar.numdoc");
                    mensaje += ": " + mensajesError.getString("error.validar.numero");

                    resultado.append("{\"e\":2,\"msg\":\"");
                    resultado.append(mensaje);
                    resultado.append("\"}");
                } else {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                    Ani a = daoAni.find(Long.parseLong(numDoc));
                    
                    if (a != null) {
                        
                        String nombre1 = a.getANINombre1();
                        String nombre2 = a.getANINombre2() != null ? a.getANINombre2() : "";
                        String apellido1 = a.getANIApellido1();
                        String apellido2 = a.getANIApellido2() != null ? a.getANIApellido2() : "";
                                    
                        formatter.applyPattern(mensajesError.getString("rrcn.val.numdoc.inscrito.ani"));
                        Object[] argumentosMensaje = {
                            numDoc,
                            nombre1,
                            nombre2,
                            apellido1,
                            apellido2
                        };
                        mensaje = formatter.format(argumentosMensaje);
                        
                        resultado.append("{\"e\":3,\"msg\":\"");
                        resultado.append(mensaje);
                        resultado.append("\"");
                        resultado.append(",\"msg2\":\"").append(mensajesError.getString("rrcn.val.numdoc.inscrito.difani")).append("\"");
                        resultado.append(",\"nom1\":\"").append(nombre1).append("\"");
                        resultado.append(",\"nom2\":\"").append(nombre2).append("\"");
                        resultado.append(",\"ape1\":\"").append(apellido1).append("\"");
                        resultado.append(",\"ape2\":\"").append(apellido2).append("\"");
                        resultado.append(",\"fecnac\":\"").append(DateOperations.getFechaFormateada(a.getANIFchNacimiento(), "dd/MM/yyyy")).append("\"}");
                    } else {
                        formatter.applyPattern(mensajesError.getString("rrcn.val.numdoc.inscrito.noani"));
                        Object[] argumentosMensaje = {
                            numDoc
                        };
                        mensaje = formatter.format(argumentosMensaje);
                        
                        resultado.append("{\"e\":4,\"msg\":\"");
                        resultado.append(mensaje);
                        resultado.append("\"}");
                    }
                            
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoInscrito", ex);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            resultado.append("{\"e\":1,\"part\":0,\"msg\":\"").append(mensajesError.getString("error.validar.numdoc"));
            resultado.append(": ").append(ex.getMessage()).append("\",\"data\":\"\"}");
        }

        return resultado.toString();
    }

    /**
     * <p>
     * Realiza las validaciones respectivas sobre el número del documento
     * ingresado para el denunciante.</p>
     * <p>
     * Retorna un objeto {@code String} con estructura JSON con el resultado de
     * la validación, y pueden ser:</p>
     * <p>
     * La estructura a usar es:
     * <i>{"e":codigoError,"msg":mensaje,"data":datos}</i>; donde:</p>
     * <ul>
     * <li>codigoError: puede ser 0 (no se presento ningún error de validación),
     * 1 (se solicita la modificación del número de identificación o que se
     * cancele la operación) o 2 (se cancela el proceso de reemplazo).</li>
     * <li>mensaje: es el mensaje a mostrar al usuario, es vacio si no se
     * presento un error al validar el número de identificación.</li>
     * <li>datos: es vacio si se produjo un error en la validación, en caso
     * contrario presenta la siguiente estructura:<br>
     * {"c":"nombre1Declarante", "v":"nombre1"},<br>
     * {"c":"nombre2Declarante", "v":"nombre2"},<br>
     * {"c":"apellido1Declarante", "v":"apellido1"},<br>
     * {"c":"apellido2Declarante", "v":"apellido2"},<br>
     * {"c":"particulaDeclarante", "v":"particula"}
     * </li>
     * </ul>
     *
     * @param numDoc número de identificación del declarante.
     *
     * @param claseDoc código de la clase de documento del declarante.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code String} con el resultado de la validación en una
     * estructura JSON.
     */
    public String validarDocumentoDeclarante(String numDoc, String claseDoc, int item) {
        StringBuilder resultado = new StringBuilder();

        String mensaje = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        NumDocValidations n = new NumDocValidations(this.locale);

        try {
            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDoc)
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(claseDoc)) {
                if (!numDoc.matches("\\d+")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                    Object[] argumentosMensaje = {
                        mensajesError.getString("label.declarante")
                    };

                    resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                    resultado.append("\",\"data\":\"\"}");
                } else if (!n.validarNumDocClase(claseDoc, numDoc)) {
                    this.msgResultado = n.getMsgResultado();

                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                    resultado.append("{\"e\":1,\"msg\":\"");
                    resultado.append(mensajesError.getString("label.declarante")).append(": ");
                    resultado.append(this.msgResultado);
                    resultado.append("\",\"data\":\"\"}");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
                    FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "VAL-DOC", claseDoc);

                    if (validacion != null) {
                        String nombre1 = "";
                        String nombre2 = "";
                        String apellido1 = "";
                        String apellido2 = "";
                        String particula = this.particulaBase;

                        boolean hayError = false;
                        boolean existeDoc = false;

                        String estadoActual;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, numDoc);

                        if (object != null) {
                            if (object instanceof Ani) {
                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existeDoc = true;
                                    estadoActual = ani.getVIGId().toString();

                                    if (validacion.getContenido() != null && !validacion.getContenido().isEmpty()) {
                                        if (validacion.getContenido().contains(",")) {
                                            String[] listaEstados = validacion.getContenido().split(",");

                                            for (String str : listaEstados) {
                                                if (str.trim().equals(estadoActual)) {
                                                    tieneEstado = true;
                                                }
                                            }
                                        } else if (validacion.getContenido().equals(estadoActual)) {
                                            tieneEstado = true;
                                        }
                                    } else {
                                        tieneEstado = true;
                                    }

                                    if (tieneEstado) {
                                        nombre1 = ani.getANINombre1();
                                        nombre2 = ani.getANINombre2();
                                        apellido1 = ani.getANIApellido1();
                                        apellido2 = ani.getANIApellido2();
                                        particula = ani.getPARId() != null && !ani.getPARId().toString().isEmpty() ? ani.getPARId().toString() : this.particulaBase;
                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc c = daoClase.find(claseDoc);

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.estinvalido"));
                                        
                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    
                                        Object[] argumentosMensaje = {
                                            c.getDescripcion().trim(),
                                            numDoc,
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso"
                                        };

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            } else if (object instanceof SircTI) {
                                SircTI sircTI = (SircTI) object;
                                boolean edadCorrecta = false;

                                if (sircTI.getNumDocIdentidad() != null) {
                                    existeDoc = true;

                                    if (sircTI.getFechaNacimiento() != null) {
                                        Calendar c = Calendar.getInstance();
                                        c.setTime(sircTI.getFechaNacimiento());

                                        if (validacion.getContenido().matches("\\d+")) {
                                            c.add(Calendar.YEAR, Integer.parseInt(validacion.getContenido()));

                                            if (c.getTime().before(new Date())) {
                                                edadCorrecta = true;
                                            }
                                        }
                                    }

                                    if (edadCorrecta) {
                                        nombre1 = sircTI.getNombre1();
                                        nombre2 = sircTI.getNombre2();
                                        apellido1 = sircTI.getApellido1();
                                        apellido2 = sircTI.getApellido2();
                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc c = daoClase.find(claseDoc);

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.edadinvalida"));

                                        Object[] argumentosMensaje = {
                                            c.getDescripcion().trim(),
                                            numDoc,
                                            validacion.getContenido().trim()
                                        };

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc c = daoClase.find(claseDoc);

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.noexiste"));

                            Object[] argumentosMensaje = {
                                c.getDescripcion().trim(),
                                numDoc
                            };

                            mensaje = formatter.format(argumentosMensaje);
                        }

                        if (hayError) {
                            resultado.append("{\"e\":1,\"msg\":\"").append(mensaje).append("\"}");
                        } else {
                            StringBuilder json = new StringBuilder();

                            json.append("{\"c\":\"nombre1Declarante\",\"v\":\"").append(nombre1 != null ? nombre1 : "").append("\"},");
                            json.append("{\"c\":\"nombre2Declarante\",\"v\":\"").append(nombre2 != null ? nombre2 : "").append("\"},");
                            json.append("{\"c\":\"apellido1Declarante\",\"v\":\"").append(apellido1 != null ? apellido1 : "").append("\"},");
                            json.append("{\"c\":\"apellido2Declarante\",\"v\":\"").append(apellido2 != null ? apellido2 : "").append("\"},");
                            json.append("{\"c\":\"particulaDeclarante\",\"v\":\"").append(particula).append("\"}");

                            resultado.append("{\"e\":0,\"data\":[");
                            resultado.append(json);
                            resultado.append("],\"msg\":\"\"}");
                        }
                    } else {
                        mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                        resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.clasedoc"));
                        resultado.append("\",\"data\":\"\"}");
                    }
                }
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equals(claseDoc)) {
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = dao.find(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").toUpperCase());

                formatter.applyPattern(mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase"));

                Object[] argumentosMensaje = {
                    mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase.denunciante"),
                    c != null && c.getDescripcion() != null ? c.getDescripcion() : ""
                };

                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje)).append("\",\"data\":\"\"}");
            } else if (!numDoc.matches("^[A-Za-z0-9]*$")) {
                mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.invalido.implicado"));

                Object[] argumentosMensaje = {
                    mensajesError.getString("label.declarante")
                };

                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                resultado.append("\",\"data\":\"\"}");
            } else {
                resultado.append("{\"e\":0,\"msg\":\"\",\"data\":\"\"}");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoDeclarante", ex);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.numdoc"));
            resultado.append(": ").append(ex.getMessage()).append("\",\"data\":\"\"}");
        }

        return resultado.toString();
    }

    /**
     * <p>
     * Realiza las validaciones respectivas sobre el número del documento
     * ingresado para el padre o la madre.</p>
     * <p>
     * Retorna un objeto {@code String} con estructura JSON con el resultado de
     * la validación, y pueden ser:</p>
     * <p>
     * La estructura a usar es:
     * <i>{"e":codigoError,"msg":mensaje,"data":datos}</i>; donde:</p>
     * <ul>
     * <li>codigoError: puede ser 0 (no se presento ningún error de validación),
     * 1 (se solicita la modificación del número de identificación o que se
     * cancele la operación) o 2 (se cancela el proceso de reemplazo).</li>
     * <li>mensaje: es el mensaje a mostrar al usuario, es vacio si no se
     * presento un error al validar el número de identificación.</li>
     * <li>datos: es vacio si se produjo un error en la validación, en caso
     * contrario presenta la siguiente estructura:<br>
     * Padre:<br>
     * {"c":"nombre1Padre", "v":"nombre1"},<br>
     * {"c":"nombre2Padre", "v":"nombre2"},<br>
     * {"c":"apellido1Padre", "v":"apellido1"},<br>
     * {"c":"apellido2Padre", "v":"apellido2"},<br>
     * Madre<br>
     * {"c":"nombre1Madre", "v":"nombre1"},<br>
     * {"c":"nombre2Madre", "v":"nombre2"},<br>
     * {"c":"apellido1Madre", "v":"apellido1"},<br>
     * {"c":"apellido2Madre", "v":"apellido2"},<br>
     * {"c":"particulaMadre", "v":"particula"}
     * </li>
     * </ul>
     *
     * @param identificadorPadre código que indica si se realiza la validación
     * para el padre (P) o la madre (M).
     *
     * @param numDoc número de identificación del padre o la madre.
     *
     * @param claseDoc código de la clase de documento del padre o la madre.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code String} con el resultado de la validación en una
     * estructura JSON.
     *
     * Modificado: incluir en la búsqueda de la información de los padres, la
     * primera nacionalidad cuando el registro se encuentre en Ani Fecha:
     * 09-04-2015 Autor: Leonardo Herrera Rojas
     *
     * Modificado: incluir dentro de los datos retornados el sexo de padre y
     * madre y validar su consistencia frente al tipo de implicado Fecha:
     * 04-10-2014 Autor; Leonardo Herrera Rojas
     *
     * Modificado: obtener la fecha de los padres de los padres en registro 
     * de nacimiento 
     * 26-09-2019 Autor; Leonardo Herrera Rojas

     */
    public String validarDocumentoPadres(Character identificadorPadre, String numDoc, String claseDoc, int item, HttpSession sesion) {
        StringBuilder resultado = new StringBuilder();

        String mensaje = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("", locale);
        NumDocValidations n = new NumDocValidations(this.locale);

        try {
            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDoc)
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(claseDoc)) {
                if (!numDoc.matches("\\d+")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                    Object[] argumentosMensaje = {
                        identificadorPadre == 'M' ? mensajesError.getString("label.madre") : mensajesError.getString("label.padre")
                    };

                    resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                    resultado.append("\",\"data\":\"\"}");
                } else if (!n.validarNumDocClase(claseDoc, numDoc)) {
                    this.msgResultado = n.getMsgResultado();

                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                    resultado.append("{\"e\":1,\"msg\":\"");
                    resultado.append(identificadorPadre == 'M' ? mensajesError.getString("label.madre") : mensajesError.getString("label.padre"));
                    resultado.append(": ").append(this.msgResultado);
                    resultado.append("\",\"data\":\"\"}");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    FormularioValidaciones validacion;

                    daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "VAL-DOC", claseDoc);

                    if (validacion != null) {
                        String nombre1 = "";
                        String nombre2 = "";
                        String apellido1 = "";
                        String apellido2 = "";
                        String fechaNac = "";
                        String particula = this.particulaBase;
                        String primeraNacionalidad = "";
                        String sexo = "";

                        boolean hayError = false;
                        boolean existeDoc = false;

                        String estadoActual;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);
                        Object object = method.invoke(this, numDoc);

                        if (object != null) {
                            if (object instanceof Ani) {
                                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "dato", "campo"},
                                        0, "ESTADOS", "VALIDOS");

                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existeDoc = true;
                                    estadoActual = ani.getVIGId().toString();

                                    if (validacion.getContenido() != null && !validacion.getContenido().isEmpty()) {
                                        if (validacion.getContenido().contains(",")) {
                                            String[] listaEstados = validacion.getContenido().split(",");

                                            for (String str : listaEstados) {
                                                if (str.trim().equals(estadoActual)) {
                                                    tieneEstado = true;
                                                }
                                            }
                                        } else if (validacion.getContenido().equals(estadoActual)) {
                                            tieneEstado = true;
                                        }
                                    } else {
                                        tieneEstado = true;
                                    }

                                    if (tieneEstado) {
                                        //validar el sexo 
                                        boolean sexoValidado = false;

                                        if (ani.getANISexo() != null) {
                                            if ((identificadorPadre == 'M' && ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO")))
                                                    || (identificadorPadre == 'P' && ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO")))) {
                                                sexoValidado = true;
                                            }
                                        }

                                        if (sexoValidado == false) {
                                            ResourceBundle msg = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                                            formatter.applyPattern(msg.getString("padres.sexo.invalido"));

                                            Object[] argumentosMensaje = {
                                                identificadorPadre == 'M' ? msg.getString("label.madre") : msg.getString("label.padre")
                                            };

                                            mensaje = formatter.format(argumentosMensaje);
                                        }

                                        nombre1 = ani.getANINombre1();
                                        nombre2 = ani.getANINombre2();
                                        apellido1 = ani.getANIApellido1();
                                        apellido2 = ani.getANIApellido2();
                                        particula = ani.getPARId() != null && !ani.getPARId().toString().isEmpty() ? ani.getPARId().toString() : this.particulaBase;
                                        if (ani.getANIFchNacimiento() != null) {
                                            fechaNac = DateOperations.getFechaFormateada(ani.getANIFchNacimiento(), "dd/MM/yyyy");
                                        }
                                        sexo = ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? ani.getANISexo() : "";

                                        if (ani.getPais() != null && ani.getPais() > 0) {
                                            Pais pais = buscarPaisAni(Integer.valueOf(ani.getPais().toString()));
                                            primeraNacionalidad = pais != null ? pais.getCodPais().toString() : "";
                                        } else {
                                            primeraNacionalidad = "AC";
                                        }
                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc c = daoClase.find(claseDoc);

                                        if (identificadorPadre == 'M') {
                                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.madre.estinvalido"));
                                        } else {
                                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.padre.estinvalido"));
                                        }
                                        
                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            c.getDescripcion().trim(),
                                            numDoc,
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            } else if (object instanceof SircTI) {
                                SircTI sircTI = (SircTI) object;

                                if (sircTI.getNumDocIdentidad() != null) {
                                    existeDoc = true;
                                    nombre1 = sircTI.getNombre1();
                                    nombre2 = sircTI.getNombre2();
                                    apellido1 = sircTI.getApellido1();
                                    apellido2 = sircTI.getApellido2();
                                    if (sircTI.getFechaNacimiento() != null) {
                                        fechaNac = DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy");
                                    }
                                    primeraNacionalidad = buscarPaisAni(CODIGO_PAIS_COLOMBIA).getCodPais().toString() ;
                                    /*if (sircTI.getPaisNacimiento() != null) {
                                        Pais pais = buscarPais(Integer.valueOf(sircTI.getPaisNacimiento().toString()));
                                        primeraNacionalidad = pais != null ? pais.getCodPais().toString() : "";
                                    }*/
                                }
                            }

                            if (!existeDoc) {
                                hayError = true;

                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc c = daoClase.find(claseDoc);

                                if (identificadorPadre == 'M') {
                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.madre.noexiste"));
                                } else {
                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.padre.noexiste"));
                                }

                                Object[] argumentosMensaje = {
                                    c.getDescripcion().trim(),
                                    numDoc
                                };

                                mensaje = formatter.format(argumentosMensaje);
                            }
                        }

                        if (hayError) {
                            resultado.append("{\"e\":1,\"msg\":\"").append(mensaje).append("\"}");
                        } else {
                            StringBuilder jsonData = new StringBuilder();

                            String str = identificadorPadre == 'M' ? "Madre" : "Padre";

                            jsonData.append("{\"c\":\"nombre1").append(str).append("\",\"v\":\"").append(nombre1 != null ? nombre1 : "").append("\"},");
                            jsonData.append("{\"c\":\"nombre2").append(str).append("\",\"v\":\"").append(nombre2 != null ? nombre2 : "").append("\"},");
                            jsonData.append("{\"c\":\"apellido1").append(str).append("\",\"v\":\"").append(apellido1 != null ? apellido1 : "").append("\"},");
                            jsonData.append("{\"c\":\"apellido2").append(str).append("\",\"v\":\"").append(apellido2 != null ? apellido2 : "").append("\"},");
                            jsonData.append("{\"c\":\"paisPrimeraNacionalidad").append(str).append("\",\"v\":\"").append(primeraNacionalidad != null ? primeraNacionalidad : "").append("\"},");
                            jsonData.append("{\"c\":\"paisPrimeraNacionalidad").append(str).append("H\",\"v\":\"").append(primeraNacionalidad != null && !primeraNacionalidad.equals("AC") ? primeraNacionalidad : "").append("\"},");
                            jsonData.append("{\"c\":\"fechaNac").append(str).append("\",\"v\":\"").append(fechaNac != null ? fechaNac : "").append("\"},");
                            jsonData.append("{\"c\":\"sexo").append(str).append("\",\"v\":\"").append(sexo != null ? sexo : "").append("\"}");

                            sesion.setAttribute("sexo"+ str, sexo != null ? sexo : "");
                            
                            if (identificadorPadre == 'M') {
                                jsonData.append(",{\"c\":\"particula").append(str).append("\",\"v\":\"").append(particula).append("\"}");
                            }

                            resultado.append("{\"e\":0,\"data\":[");
                            resultado.append(jsonData);
                            resultado.append("],\"msg\":\"");
                            resultado.append(mensaje != null ? mensaje : "");
                            resultado.append("\"}");
                        }
                    } else {
                        mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                        resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.clasedoc"));
                        resultado.append("\",\"data\":\"\"}");
                    }
                }
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equals(claseDoc)) {
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = dao.find(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").toUpperCase());

                formatter.applyPattern(mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase"));

                String str = identificadorPadre == 'M'
                        ? mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase.madre")
                        : mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase.padre");

                Object[] argumentosMensaje = {
                    str,
                    c != null && c.getDescripcion() != null ? c.getDescripcion() : ""
                };

                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje)).append("\",\"data\":\"\"}");
            } else if (!numDoc.matches("^[A-Za-z0-9]*$")) {
                mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.invalido.implicado"));

                Object[] argumentosMensaje = {
                    identificadorPadre == 'M' ? mensajesError.getString("label.madre") : mensajesError.getString("label.padre")
                };

                
                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                resultado.append("\",\"data\":\"\"}");
            } 
 else {
                resultado.append("{\"e\":0,\"msg\":\"\",\"data\":\"\"}");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoPadres", ex);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.numdoc"));
            resultado.append(": ").append(ex.getMessage()).append("\",\"data\":\"\"}");
        }

        return resultado.toString();
    }

    /**
     * <p>
     * Método encargado de buscar el país a partir de su código en la tabla
     * ANI.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return pais correspondiente al código de la tabla Ani
     * @author Leonardo Herrera Rojas 09-04-2015
     */
    public Pais buscarPaisAni(Integer codPais) {
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        return pais;
    }

    /**
     * <p>
     * Realiza las validaciones respectivas sobre el número del documento
     * ingresado para un testigo.</p>
     * <p>
     * Retorna un objeto {@code String} con estructura JSON con el resultado de
     * la validación, y pueden ser:</p>
     * <p>
     * La estructura a usar es:
     * <i>{"e":codigoError,"msg":mensaje,"data":datos}</i>; donde:</p>
     * <ul>
     * <li>codigoError: puede ser 0 (no se presento ningún error de validación),
     * 1 (se solicita la modificación del número de identificación o que se
     * cancele la operación) o 2 (se cancela el proceso de reemplazo).</li>
     * <li>mensaje: es el mensaje a mostrar al usuario, es vacio si no se
     * presento un error al validar el número de identificación.</li>
     * <li>datos: es vacio si se produjo un error en la validación, en caso
     * contrario presenta la siguiente estructura:<br>
     * Testigo 1:<br>
     * {"c":"nombre1Testigo1", "v":"nombre1"},<br>
     * {"c":"nombre2Testigo1", "v":"nombre2"},<br>
     * {"c":"apellido1Testigo1", "v":"apellido1"},<br>
     * {"c":"apellido2Testigo1", "v":"apellido2"},<br>
     * {"c":"particulaTestigo1", "v":"particula"}<br>
     * Testigo 2:<br>
     * {"c":"nombre1Testigo2", "v":"nombre1"},<br>
     * {"c":"nombre2Testigo2", "v":"nombre2"},<br>
     * {"c":"apellido1Testigo2", "v":"apellido1"},<br>
     * {"c":"apellido2Testigo2", "v":"apellido2"},<br>
     * {"c":"particulaTestigo2", "v":"particula"}
     * </li>
     * </ul>
     *
     * @param identificadorTestigo código que indica si se realiza la validación
     * para el testigo 1 (T1) o el testigo 2 (T2)
     *
     * @param numDoc número de identificación del testigo 1 o el testigo 2.
     *
     * @param claseDoc código de la clase de documento del testigo 1 o el
     * testigo 2.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code String} con el resultado de la validación en una
     * estructura JSON.
     */
    public String validarDocumentoTestigos(String identificadorTestigo, String numDoc, String claseDoc, int item) {
        StringBuilder resultado = new StringBuilder();

        String mensaje = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("", locale);
        NumDocValidations n = new NumDocValidations(this.locale);

        try {
            boolean error = false;

            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(claseDoc)
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDoc)) {
                if (!numDoc.matches("\\d+")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                    Object[] argumentosMensaje = {
                        mensajesError.getString("label.testigo").concat(identificadorTestigo.equalsIgnoreCase("T1") ? "1" : "2")
                    };

                    resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                    resultado.append("\",\"data\":\"\"}");

                    error = true;
                } else if (!n.validarNumDocClase(claseDoc, numDoc)) {
                    this.msgResultado = n.getMsgResultado();

                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

                    resultado.append("{\"e\":1,\"msg\":\"");
                    resultado.append(mensajesError.getString("label.testigo")).append(identificadorTestigo.equalsIgnoreCase("T1") ? "1" : "2");
                    resultado.append(": ").append(this.msgResultado);
                    resultado.append("\",\"data\":\"\"}");

                    error = true;
                }
            }

            if (error) {
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDoc)) {
                JpaGenericController<FormularioValidaciones> daoValidaciones;
                FormularioValidaciones validacion;

                daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        item, "VAL-DOC", claseDoc);

                if (validacion != null) {
                    String nombre1 = "";
                    String nombre2 = "";
                    String apellido1 = "";
                    String apellido2 = "";
                    String particula = this.particulaBase;

                    boolean hayError = false;
                    boolean existeDoc = false;

                    String estadoActual;
                    boolean tieneEstado = false;
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);
                    Object object = method.invoke(this, numDoc);

                    if (object != null) {
                        if (object instanceof Ani) {
                            Ani ani = (Ani) object;

                            if (ani.getANINuip() != null) {
                                existeDoc = true;
                                estadoActual = ani.getVIGId().toString();

                                if (validacion.getContenido() != null && !validacion.getContenido().isEmpty()) {
                                    if (validacion.getContenido().contains(",")) {
                                        String[] listaEstados = validacion.getContenido().split(",");

                                        for (String str : listaEstados) {
                                            if (str.trim().equals(estadoActual)) {
                                                tieneEstado = true;
                                            }
                                        }
                                    } else if (validacion.getContenido().equals(estadoActual)) {
                                        tieneEstado = true;
                                    }
                                } else {
                                    tieneEstado = true;
                                }

                                if (tieneEstado) {
                                    nombre1 = ani.getANINombre1();
                                    nombre2 = ani.getANINombre2();
                                    apellido1 = ani.getANIApellido1();
                                    apellido2 = ani.getANIApellido2();
                                    particula = ani.getPARId() != null && !ani.getPARId().toString().isEmpty() ? ani.getPARId().toString() : this.particulaBase;
                                } else {
                                    hayError = true;

                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc c = daoClase.find(claseDoc);

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.estinvalido"));
                                    
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    
                                    Object[] argumentosMensaje = {
                                        identificadorTestigo.equals("T1") ? 1 : 2,
                                        c.getDescripcion().trim(),
                                        numDoc,
                                        vigencia.getVIGDescr(),
                                        " uno valido para el proceso",};

                                    mensaje = formatter.format(argumentosMensaje);
                                }
                            }
                        } else if (object instanceof SircTI) {
                            SircTI sircTI = (SircTI) object;

                            if (sircTI.getNumDocIdentidad() != null) {
                                existeDoc = true;
                                nombre1 = sircTI.getNombre1();
                                nombre2 = sircTI.getNombre2();
                                apellido1 = sircTI.getApellido1();
                                apellido2 = sircTI.getApellido2();
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;

                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc c = daoClase.find(claseDoc);

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                            Object[] argumentosMensaje = {
                                identificadorTestigo.equals("T1") ? 1 : 2,
                                c.getDescripcion().trim(),
                                numDoc
                            };

                            mensaje = formatter.format(argumentosMensaje);
                        }
                    }

                    if (hayError) {
                        resultado.append("{\"e\":1,\"msg\":\"").append(mensaje).append("\"}");
                    } else {
                        StringBuilder json = new StringBuilder();

                        String str = identificadorTestigo.equals("T1") ? "1" : "2";

                        json.append("{\"c\":\"nombre1Testigo").append(str).append("\",\"v\":\"").append(nombre1 != null ? nombre1 : "").append("\"},");
                        json.append("{\"c\":\"nombre2Testigo").append(str).append("\",\"v\":\"").append(nombre2 != null ? nombre2 : "").append("\"},");
                        json.append("{\"c\":\"apellido1Testigo").append(str).append("\",\"v\":\"").append(apellido1 != null ? apellido1 : "").append("\"},");
                        json.append("{\"c\":\"apellido2Testigo").append(str).append("\",\"v\":\"").append(apellido2 != null ? apellido2 : "").append("\"},");
                        json.append("{\"c\":\"particulaTestigo").append(str).append("\",\"v\":\"").append(particula).append("\"}");

                        resultado.append("{\"e\":0,\"data\":[");
                        resultado.append(json);
                        resultado.append("],\"msg\":\"\"}");
                    }
                } else {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.clasedoc"));
                    resultado.append("\",\"data\":\"\"}");
                }
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equals(claseDoc)) {
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = dao.find(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").toUpperCase());

                formatter.applyPattern(mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase"));

                String str = identificadorTestigo.equals("T1")
                        ? mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase.testigo1")
                        : mensajesError.getString("rrcm.val.error.clasedoc.cambiarclase.testigo2");

                Object[] argumentosMensaje = {
                    str,
                    c != null && c.getDescripcion() != null ? c.getDescripcion() : ""
                };

                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje)).append("\",\"data\":\"\"}");
            } else if (!numDoc.matches("^[A-Za-z0-9]*$")) {
                mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.invalido.implicado"));

                Object[] argumentosMensaje = {
                    mensajesError.getString("label.testigo").concat(identificadorTestigo.equalsIgnoreCase("T1") ? "1" : "2")
                };

                
                resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                resultado.append("\",\"data\":\"\"}");
            } else {
                resultado.append("{\"e\":0,\"msg\":\"\",\"data\":\"\"}");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoTestigos", ex);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.numdoc"));
            resultado.append(": ").append(ex.getMessage()).append("\",\"data\":\"\"}");
        }

        return resultado.toString();
    }

    /**
     * <p>
     * Valida si el declarante presenta inconsistencias en los nombres o no.</p>
     *
     * @param rcn objeto de la clase {@link co.gov.rnec.srcw.model.Rcn Rcn} con
     * la información a validar.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code Boolean} con los valores: true (si se encontró
     * inconsistencias), false (si no se encontró inconsistencias) o null (si
     * ocurrió un error al realizar la validación.
     *
     * @throws Exception si ocurre un error en el proceso de validación se lanza
     * una Exception.
     */
    private Boolean verificarInconsistenciasDeclarante(Rcn rcn, int item) throws Exception {
        Boolean hayInconsistencia = null;

        msgResultado = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL-DOC", rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class};
                Method method = this.getClass().getMethod(metodo, types);

                Object object = method.invoke(this, rcn.getNumDocIdentidadDeclarante());

                if (object != null) {
                    if (object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            existeDoc = true;

                            nombre1 = ani.getANINombre1();
                            nombre2 = ani.getANINombre2();
                            apellido1 = ani.getANIApellido1();
                            apellido2 = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId().toString() : null;
                        }
                    } else if (object instanceof SircTI) {
                        SircTI sircTI = (SircTI) object;

                        if (sircTI.getNumDocIdentidad() != null) {
                            existeDoc = true;

                            nombre1 = sircTI.getNombre1();
                            nombre2 = sircTI.getNombre2();
                            apellido1 = sircTI.getApellido1();
                            apellido2 = sircTI.getApellido2();
                        }
                    }
                }

                if (existeDoc) {

                    if ((nombre1 == null && rcn.getPrimerNombreDeclarante() != null)
                            || !nombre1.equals(rcn.getPrimerNombreDeclarante())
                            || (nombre2 == null && rcn.getSegundoNombreDeclarante() != null)
                            || !nombre2.equals(rcn.getSegundoNombreDeclarante())
                            || (apellido1 == null && rcn.getPrimerApellidoDeclarante() != null)
                            || !apellido1.equals(rcn.getPrimerApellidoDeclarante())
                            || (apellido2 == null && rcn.getSegundoApellidoDeclarante() != null)
                            || !apellido2.equals(rcn.getSegundoApellidoDeclarante())
                            || ((particula == null && rcn.getParticulaDeclarante() != null
                            && particulaBase != null && !particulaBase.isEmpty() && !rcn.getParticulaDeclarante().equals(particulaBase))
                            || (particula != null && !particula.equals(rcn.getParticulaDeclarante())))) {
                        hayInconsistencia = Boolean.TRUE;
                    } else {
                        hayInconsistencia = Boolean.FALSE;
                    }
                } else {
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.noexiste"));

                    Object[] argumentosMensaje = {
                        rcn.getClaseDocIdentidadDeclarante().getDescripcion().trim(),
                        rcn.getNumDocIdentidadDeclarante()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasDeclarante", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            msgResultado = mensajesError.getString("error.validar.inconsistencias.declarante") + ": " + e.getMessage();

            throw new Exception(msgResultado, e);
        }

        return hayInconsistencia;
    }

    /**
     * <p>
     * Valida si el padre presenta inconsistencias en los nombres o no.</p>
     *
     * @param rcn objeto de la clase {@link co.gov.rnec.srcw.model.Rcn Rcn} con
     * la información a validar.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code Boolean} con los valores: true (si se encontró
     * inconsistencias), false (si no se encontró inconsistencias) o null (si
     * ocurrió un error al realizar la validación.
     *
     * @throws Exception si ocurre un error en el proceso de validación se lanza
     * una Exception.
     */
    private Boolean verificarInconsistenciasPadre(Rcn rcn, int item) throws Exception {
        Boolean hayInconsistencia = null;

        msgResultado = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL-DOC", rcn.getClaseDocIdentidadPadre().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class};
                Method method = this.getClass().getMethod(metodo, types);

                Object object = method.invoke(this, rcn.getNumeroDocIdentidadPadre());

                if (object != null) {
                    if (object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            existeDoc = true;

                            nombre1 = ani.getANINombre1();
                            nombre2 = ani.getANINombre2();
                            apellido1 = ani.getANIApellido1();
                            apellido2 = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId().toString() : null;
                        }
                    } else if (object instanceof SircTI) {
                        SircTI sircTI = (SircTI) object;

                        if (sircTI.getNumDocIdentidad() != null) {
                            existeDoc = true;

                            nombre1 = sircTI.getNombre1();
                            nombre2 = sircTI.getNombre2();
                            apellido1 = sircTI.getApellido1();
                            apellido2 = sircTI.getApellido2();
                        }
                    }
                }

                if (existeDoc) {

                    if ((nombre1 == null && rcn.getPrimerNombrePadre() != null)
                            || !nombre1.equals(rcn.getPrimerNombrePadre())
                            || (nombre2 == null && rcn.getSegundoNombrePadre() != null)
                            || !nombre2.equals(rcn.getSegundoNombrePadre())
                            || (apellido1 == null && rcn.getPrimerApellidoPadre() != null)
                            || !apellido1.equals(rcn.getPrimerApellidoPadre())
                            || (apellido2 == null && rcn.getSegundoApellidoPadre() != null)
                            || !apellido2.equals(rcn.getSegundoApellidoPadre())) {
                        hayInconsistencia = Boolean.TRUE;
                    } else {
                        hayInconsistencia = Boolean.FALSE;
                    }
                } else {
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.padre.noexiste"));

                    Object[] argumentosMensaje = {
                        rcn.getClaseDocIdentidadPadre().getDescripcion().trim(),
                        rcn.getNumeroDocIdentidadPadre()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasPadre", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            msgResultado = mensajesError.getString("error.validar.inconsistencias.padre") + ": " + e.getMessage();

            throw new Exception(msgResultado, e);
        }

        return hayInconsistencia;
    }

    /**
     * <p>
     * Valida si la madre presenta inconsistencias en los nombres o no.</p>
     *
     * @param rcn objeto de la clase {@link co.gov.rnec.srcw.model.Rcn Rcn} con
     * la información a validar.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code Boolean} con los valores: true (si se encontró
     * inconsistencias), false (si no se encontró inconsistencias) o null (si
     * ocurrió un error al realizar la validación.
     *
     * @throws Exception si ocurre un error en el proceso de validación se lanza
     * una Exception.
     */
    private Boolean verificarInconsistenciasMadre(Rcn rcn, int item) throws Exception {
        Boolean hayInconsistencia = null;

        msgResultado = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL-DOC", rcn.getClaseDocIdentidadMadre().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class};
                Method method = this.getClass().getMethod(metodo, types);

                Object object = method.invoke(this, rcn.getNumDocIdentidadMadre());

                if (object != null) {
                    if (object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            existeDoc = true;

                            nombre1 = ani.getANINombre1();
                            nombre2 = ani.getANINombre2();
                            apellido1 = ani.getANIApellido1();
                            apellido2 = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId().toString() : null;
                        }
                    } else if (object instanceof SircTI) {
                        SircTI sircTI = (SircTI) object;

                        if (sircTI.getNumDocIdentidad() != null) {
                            existeDoc = true;

                            nombre1 = sircTI.getNombre1();
                            nombre2 = sircTI.getNombre2();
                            apellido1 = sircTI.getApellido1();
                            apellido2 = sircTI.getApellido2();
                        }
                    }
                }

                if (existeDoc) {

                    if ((nombre1 == null && rcn.getPrimerNombreMadre() != null)
                            || !nombre1.equals(rcn.getPrimerNombreMadre())
                            || (nombre2 == null && rcn.getSegundoNombreMadre() != null)
                            || !nombre2.equals(rcn.getSegundoNombreMadre())
                            || (apellido1 == null && rcn.getPrimerApellidoMadre() != null)
                            || !apellido1.equals(rcn.getPrimerApellidoMadre())
                            || (apellido2 == null && rcn.getSegundoApellidoMadre() != null)
                            || !apellido2.equals(rcn.getSegundoApellidoMadre())
                            || ((particula == null && rcn.getParticulaMadre() != null
                            && particulaBase != null && !particulaBase.isEmpty() && !rcn.getParticulaMadre().equals(particulaBase))
                            || (particula != null && !particula.equals(rcn.getParticulaMadre())))) {
                        hayInconsistencia = Boolean.TRUE;
                    } else {
                        hayInconsistencia = Boolean.FALSE;
                    }
                } else {
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.madre.noexiste"));

                    Object[] argumentosMensaje = {
                        rcn.getClaseDocIdentidadMadre().getDescripcion().trim(),
                        rcn.getNumDocIdentidadMadre()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasMadre", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            msgResultado = mensajesError.getString("error.validar.inconsistencias.madre") + ": " + e.getMessage();

            throw new Exception(msgResultado, e);
        }

        return hayInconsistencia;
    }

    /**
     * <p>
     * Valida si el primer testigo presenta inconsistencias en los nombres o
     * no.</p>
     *
     * @param rcn objeto de la clase {@link co.gov.rnec.srcw.model.Rcn Rcn} con
     * la información a validar.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code Boolean} con los valores: true (si se encontró
     * inconsistencias), false (si no se encontró inconsistencias) o null (si
     * ocurrió un error al realizar la validación.
     *
     * @throws Exception si ocurre un error en el proceso de validación se lanza
     * una Exception.
     */
    private Boolean verificarInconsistenciasTestigo1(Rcn rcn, int item) throws Exception {
        Boolean hayInconsistencia = null;

        msgResultado = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL-DOC", rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class};
                Method method = this.getClass().getMethod(metodo, types);

                Object object = method.invoke(this, rcn.getNumDocIdentidadTestigo1());

                if (object != null) {
                    if (object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            existeDoc = true;

                            nombre1 = ani.getANINombre1();
                            nombre2 = ani.getANINombre2();
                            apellido1 = ani.getANIApellido1();
                            apellido2 = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId().toString() : null;
                        }
                    } else if (object instanceof SircTI) {
                        SircTI sircTI = (SircTI) object;

                        if (sircTI.getNumDocIdentidad() != null) {
                            existeDoc = true;

                            nombre1 = sircTI.getNombre1();
                            nombre2 = sircTI.getNombre2();
                            apellido1 = sircTI.getApellido1();
                            apellido2 = sircTI.getApellido2();
                        }
                    }
                }

                if (existeDoc) {

                    if ((nombre1 == null && rcn.getPrimerNombreTestigo1() != null)
                            || !nombre1.equals(rcn.getPrimerNombreTestigo1())
                            || (nombre2 == null && rcn.getSegundoNombreTestigo1() != null)
                            || !nombre2.equals(rcn.getSegundoNombreTestigo1())
                            || (apellido1 == null && rcn.getPrimerApellidoTestigo1() != null)
                            || !apellido1.equals(rcn.getPrimerApellidoTestigo1())
                            || (apellido2 == null && rcn.getSegundoApellidoTestigo1() != null)
                            || !apellido2.equals(rcn.getSegundoApellidoTestigo1())
                            || ((particula == null && rcn.getParticulaTestigo1() != null
                            && particulaBase != null && !particulaBase.isEmpty() && !rcn.getParticulaTestigo1().equals(particulaBase))
                            || (particula != null && !particula.equals(rcn.getParticulaTestigo1())))) {
                        hayInconsistencia = Boolean.TRUE;
                    } else {
                        hayInconsistencia = Boolean.FALSE;
                    }
                } else {
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                    Object[] argumentosMensaje = {
                        1,
                        rcn.getClaseDocIdentidadTestigo1().getDescripcion().trim(),
                        rcn.getNumDocIdentidadTestigo1()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasTestigo1", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            formatter.applyPattern(mensajesError.getString("error.validar.inconsistencias.testigo"));

            Object[] argumentosMensaje = {
                1,
                rcn.getClaseDocIdentidadTestigo1().getDescripcion().trim(),
                rcn.getNumDocIdentidadTestigo1()
            };

            msgResultado = formatter.format(argumentosMensaje) + ": " + e.getMessage();

            throw new Exception(msgResultado, e);
        }

        return hayInconsistencia;
    }

    /**
     * <p>
     * Valida si el segundo testigo presenta inconsistencias en los nombres o
     * no.</p>
     *
     * @param rcn objeto de la clase {@link co.gov.rnec.srcw.model.Rcn Rcn} con
     * la información a validar.
     *
     * @param item identificador del formulario donde se realiza la validación.
     *
     * @return objeto {@code Boolean} con los valores: true (si se encontró
     * inconsistencias), false (si no se encontró inconsistencias) o null (si
     * ocurrió un error al realizar la validación.
     *
     * @throws Exception si ocurre un error en el proceso de validación se lanza
     * una Exception.
     */
    private Boolean verificarInconsistenciasTestigo2(Rcn rcn, int item) throws Exception {
        Boolean hayInconsistencia = null;

        msgResultado = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VAL-DOC", rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class};
                Method method = this.getClass().getMethod(metodo, types);

                Object object = method.invoke(this, rcn.getNumDocIdentidadTestigo2());

                if (object != null) {
                    if (object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            existeDoc = true;

                            nombre1 = ani.getANINombre1();
                            nombre2 = ani.getANINombre2();
                            apellido1 = ani.getANIApellido1();
                            apellido2 = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId().toString() : null;
                        }
                    } else if (object instanceof SircTI) {
                        SircTI sircTI = (SircTI) object;

                        if (sircTI.getNumDocIdentidad() != null) {
                            existeDoc = true;

                            nombre1 = sircTI.getNombre1();
                            nombre2 = sircTI.getNombre2();
                            apellido1 = sircTI.getApellido1();
                            apellido2 = sircTI.getApellido2();
                        }
                    }
                }

                if (existeDoc) {

                    if ((nombre1 == null && rcn.getPrimerNombreTestigo2() != null)
                            || !nombre1.equals(rcn.getPrimerNombreTestigo2())
                            || (nombre2 == null && rcn.getSegundoNombreTestigo2() != null)
                            || !nombre2.equals(rcn.getSegundoNombreTestigo2())
                            || (apellido1 == null && rcn.getPrimerApellidoTestigo2() != null)
                            || !apellido1.equals(rcn.getPrimerApellidoTestigo2())
                            || (apellido2 == null && rcn.getSegundoApellidoTestigo2() != null)
                            || !apellido2.equals(rcn.getSegundoApellidoTestigo2())
                            || ((particula == null && rcn.getParticulaTestigo2() != null
                            && particulaBase != null && !particulaBase.isEmpty() && !rcn.getParticulaTestigo2().equals(particulaBase))
                            || (particula != null && !particula.equals(rcn.getParticulaTestigo2())))) {
                        hayInconsistencia = Boolean.TRUE;
                    } else {
                        hayInconsistencia = Boolean.FALSE;
                    }
                } else {
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                    Object[] argumentosMensaje = {
                        2,
                        rcn.getClaseDocIdentidadTestigo2().getDescripcion().trim(),
                        rcn.getNumDocIdentidadTestigo2()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasTestigo2", e);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            formatter.applyPattern(mensajesError.getString("error.validar.inconsistencias.testigo"));

            Object[] argumentosMensaje = {
                2,
                rcn.getClaseDocIdentidadTestigo2().getDescripcion().trim(),
                rcn.getNumDocIdentidadTestigo2()
            };

            msgResultado = formatter.format(argumentosMensaje) + ": " + e.getMessage();

            throw new Exception(msgResultado, e);
        }

        return hayInconsistencia;
    }

    /**
     * <p>
     * Realiza el proceso de grabación del reemplazo de serial.</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     *
     * @param item identificador del formulario en el menú.
     *
     * @param asignarNuip indica si el nuip es asignado automáticamente por el
     * sistema o no.
     *
     * @param sesion objeto con la información de la sesión del usuario.
     *
     * @param validarNAFS indica si se realiza la validación de NAFS al RCN a
     * reemplazar.
     *
     * @return {@code true} si el registro se grabo de forma exitosa, en caso
     * contrario {@code false}.
     *
     * Modificado: No modificar el evento del registro que se reemplaza Autor:
     * Leonardo Herrera Rojas Fecha: 12-04-2015
     *
     */
    public boolean grabarRegistroReemplazoRCN(Rcn rcn, int item, Boolean asignarNuip,
            HttpSession sesion, Boolean validarNAFS) {
        boolean grabado = false;
        CtrlAsignarNUIP ctrlAsignarNUIP = null;
        JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        NumDocValidations n = new NumDocValidations(this.locale);

        this.msgResultado = "";

        try {

            //if (sesion.getAttribute("validarNAFS") != null && !(sesion.getAttribute("NAFSExiteRCN") != null && validarNAFS)) {
            Rcn oldRcn = (Rcn) sesion.getAttribute("originaRCNAR");

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Se obtienen las clases de documentos.
             */
            JpaGenericController<ClaseDoc> daoClaseDoc
                    = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            ClaseDoc claseDoc;

            if (rcn.getClaseDocIdentidadInscrito() != null
                    && rcn.getClaseDocIdentidadInscrito().getClaseDoc() != null && !rcn.getClaseDocIdentidadInscrito().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
                rcn.setClaseDocIdentidadInscrito(claseDoc);
            }

            if (rcn.getClaseDocIdentidadPadre() != null
                    && rcn.getClaseDocIdentidadPadre().getClaseDoc() != null && !rcn.getClaseDocIdentidadPadre().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadPadre().getClaseDoc());
                rcn.setClaseDocIdentidadPadre(claseDoc);
            } else {
                rcn.setClaseDocIdentidadPadre(null);
            }

            if (rcn.getClaseDocIdentidadMadre() != null
                    && rcn.getClaseDocIdentidadMadre().getClaseDoc() != null && !rcn.getClaseDocIdentidadMadre().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadMadre().getClaseDoc());
                rcn.setClaseDocIdentidadMadre(claseDoc);
            } else {
                rcn.setClaseDocIdentidadMadre(null);
            }

            if (rcn.getClaseDocIdentidadDeclarante() != null
                    && rcn.getClaseDocIdentidadDeclarante().getClaseDoc() != null && !rcn.getClaseDocIdentidadDeclarante().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());
                rcn.setClaseDocIdentidadDeclarante(claseDoc);
            } else {
                rcn.setClaseDocIdentidadDeclarante(null);
            }

            if (rcn.getClaseDocIdentidadTestigo1() != null
                    && rcn.getClaseDocIdentidadTestigo1().getClaseDoc() != null && !rcn.getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());
                rcn.setClaseDocIdentidadTestigo1(claseDoc);
            } else {
                rcn.setClaseDocIdentidadTestigo1(null);
            }

            if (rcn.getClaseDocIdentidadTestigo2() != null
                    && rcn.getClaseDocIdentidadTestigo2().getClaseDoc() != null && !rcn.getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
                claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());
                rcn.setClaseDocIdentidadTestigo2(claseDoc);
            } else {
                rcn.setClaseDocIdentidadTestigo2(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Se obtiene la oficina.
             */
            if (rcn.getCodOficina() != null && rcn.getCodOficina().getTipoOficina() == null) {
                JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                Oficina oficina = dao.find(rcn.getCodOficina().getCodOficina());
                rcn.setCodOficina(oficina);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Sexo
             */
            if (rcn.getSexo() != null
                    && rcn.getSexo().getCodSexo() != null && !rcn.getSexo().getCodSexo().toString().isEmpty()) {
                JpaGenericController<Sexo> dao = new JpaGenericController<Sexo>(Sexo.class);
                Sexo sexo = dao.find(rcn.getSexo().getCodSexo());
                rcn.setSexo(sexo);
            } else {
                rcn.setSexo(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Grupo Sanguineo
             */
            if (rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null) {
                JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class);
                GrupoSang grupoSang = dao.find(rcn.getGrupoSang().getGrupoSangPK());

                if (grupoSang == null) {
                    ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    msgResultado = mensajesError.getString("error.validar.gruposanguineo.invalido");
                    return false;
                }

                rcn.setGrupoSang(grupoSang);
            } else {
                rcn.setGrupoSang(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * País
             */
            if (rcn.getPaisNacimientoInscrito() != null
                    && rcn.getPaisNacimientoInscrito().getCodPais() != null && rcn.getPaisNacimientoInscrito().getCodPais().intValue() > 0) {
                JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
                Pais pais = dao.find(rcn.getPaisNacimientoInscrito().getCodPais());
                rcn.setPaisNacimientoInscrito(pais);
            } else {
                rcn.setPaisNacimientoInscrito(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Departamento
             */
            if (rcn.getDeptoNacimientoInscrito() != null
                    && rcn.getDeptoNacimientoInscrito().getCodDepto() != null && rcn.getDeptoNacimientoInscrito().getCodDepto().shortValue() > -1) {
                JpaGenericController<Depto> dao = new JpaGenericController<Depto>(Depto.class);
                Depto oficina = dao.find(rcn.getDeptoNacimientoInscrito().getCodDepto());
                rcn.setDeptoNacimientoInscrito(oficina);
            } else {
                rcn.setDeptoNacimientoInscrito(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Municpio
             */
            if (rcn.getMpioNacimientoInscrito() != null
                    && rcn.getMpioNacimientoInscrito().getCodMpio() != null && rcn.getMpioNacimientoInscrito().getCodMpio().intValue() > 0) {
                JpaGenericController<Mpio> dao = new JpaGenericController<Mpio>(Mpio.class);
                Mpio mpio = dao.find(rcn.getMpioNacimientoInscrito().getCodMpio());
                rcn.setMpioNacimientoInscrito(mpio);
            } else {
                rcn.setMpioNacimientoInscrito(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Corregimiento
             */
            if (rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getIdCorreg().longValue() > 0) {
                JpaGenericController<Correg> dao = new JpaGenericController<Correg>(Correg.class);
                Correg correg = dao.find(rcn.getCorregNacimientoInscrito().getIdCorreg());
                rcn.setCorregNacimientoInscrito(correg);
            } else {
                rcn.setCorregNacimientoInscrito(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * TipoDeclaranteJuridico
             */
            if (rcn.getTipoFiliacion() != null && rcn.getTipoFiliacion().getCodTipoFiliacion() != null) {
                JpaGenericController<TipoFiliacion> dao
                        = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);
                TipoFiliacion tipoFiliacion = dao.find(rcn.getTipoFiliacion().getCodTipoFiliacion());
                rcn.setTipoFiliacion(tipoFiliacion);
            } else {
                rcn.setTipoFiliacion(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * TipoDeclaranteJuridico
             */
            if (rcn.getTipoDeclaranteJuridico() != null
                    && rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null && !rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao
                        = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
                TipoDeclaranteJuridico tipoDeclaranteJuridico = dao.find(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                rcn.setTipoDeclaranteJuridico(tipoDeclaranteJuridico);
            } else {
                rcn.setTipoDeclaranteJuridico(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * TipoDocAntecedente
             */
            if (rcn.getTipoDocAntecedente() != null
                    && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().toString().isEmpty()) {
                JpaGenericController<TipoDocAntecedente> dao = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
                TipoDocAntecedente docAntecedente = dao.find(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente());
                rcn.setTipoDocAntecedente(docAntecedente);
            } else {
                rcn.setTipoDocAntecedente(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Estado
             */
            if (rcn.getEstadoProceso() != null
                    && rcn.getEstadoProceso().getCodEstados() != null && !rcn.getEstadoProceso().getCodEstados().isEmpty()) {
                JpaGenericController<Estados> dao = new JpaGenericController<Estados>(Estados.class);
                Estados estados = dao.find(rcn.getEstadoProceso().getCodEstados());
                rcn.setEstadoProceso(estados);
            } else {
                rcn.setEstadoProceso(null);
            }
            /**
             * ****************************************************************************************************************************************
             */

            /**
             * ****************************************************************************************************************************************
             */
            /**
             * Inconsistencias *
             */
            rcn.setInconsistenciaNombresInscrito(Boolean.FALSE);
            rcn.setInconsistenciaSexo(Boolean.FALSE);
            rcn.setInconsistenciaGrupoSang(Boolean.FALSE);
            rcn.setInconsistenciaFactorRh(Boolean.FALSE);
            rcn.setInconsistenciaFechaNacimiento(Boolean.FALSE);
            rcn.setInconsistenciaLugarNacimiento(Boolean.FALSE);
            rcn.setInconsistenciaNombresMadre(Boolean.FALSE);
            rcn.setInconsistenciaNombresPadre(Boolean.FALSE);
            rcn.setInconsistenciaNombresDenunciante(Boolean.FALSE);
            rcn.setInconsistenciaNombresTestigo1(Boolean.FALSE);
            rcn.setInconsistenciaNombresTestigo2(Boolean.FALSE);

            Boolean validarInconsistencia;

            /**
             * Inscrito
             */
            //Nombres
            if (!asignarNuip && sesion.getAttribute("INCON_RRCN_NUMDOCINSCRITO") != null
                    && sesion.getAttribute("INCON_RRCN_NUMDOCINSCRITO") instanceof Boolean) {
                validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_NUMDOCINSCRITO");
                Rcn rRCNInscritoOrg = (Rcn) sesion.getAttribute("reemplazoRCN");

                if (validarInconsistencia && rRCNInscritoOrg != null) {
                    //Nombres inscrito
                    if ((rcn.getPrimerNombreInscrito() == null && rRCNInscritoOrg.getPrimerNombreInscrito() != null)
                            || !rcn.getPrimerNombreInscrito().equals(rRCNInscritoOrg.getPrimerNombreInscrito())
                            || (rcn.getSegundoNombreInscrito() == null && rRCNInscritoOrg.getSegundoNombreInscrito() != null)
                            || !rcn.getSegundoNombreInscrito().equals(rRCNInscritoOrg.getSegundoNombreInscrito())
                            || (rcn.getPrimerApellidoInscrito() == null && rRCNInscritoOrg.getPrimerApellidoInscrito() != null)
                            || !rcn.getPrimerApellidoInscrito().equals(rRCNInscritoOrg.getPrimerApellidoInscrito())
                            || (rcn.getSegundoApellidoInscrito() == null && rRCNInscritoOrg.getSegundoApellidoInscrito() != null)
                            || !rcn.getSegundoApellidoInscrito().equals(rRCNInscritoOrg.getSegundoApellidoInscrito())
                            || ((rcn.getParticulaInscrito() == null && rRCNInscritoOrg.getParticulaInscrito() != null
                            && this.particulaBase != null && !this.particulaBase.isEmpty() && !rRCNInscritoOrg.getParticulaInscrito().equals(this.particulaBase))
                            || (rcn.getParticulaInscrito() != null && !rcn.getParticulaInscrito().equals(rRCNInscritoOrg.getParticulaInscrito())))) {
                        rcn.setInconsistenciaNombresInscrito(Boolean.TRUE);
                    }

                    //Sexo
                    if (rcn.getSexo() != null && rRCNInscritoOrg.getSexo() != null
                            && !rcn.getSexo().equals(rRCNInscritoOrg.getSexo())) {
                        rcn.setInconsistenciaSexo(Boolean.TRUE);
                    } else if (rcn.getSexo() == null && rRCNInscritoOrg.getSexo() != null) {
                        rcn.setInconsistenciaSexo(Boolean.TRUE);
                    } else if (rcn.getSexo() != null && rRCNInscritoOrg.getSexo() == null) {
                        rcn.setInconsistenciaSexo(Boolean.TRUE);
                    }

                    //Grupo sanguineo
                    if (rcn.getGrupoSang() != null && rRCNInscritoOrg.getGrupoSang() != null) {
                        GrupoSangPK a = rcn.getGrupoSang().getGrupoSangPK();
                        GrupoSangPK b = rRCNInscritoOrg.getGrupoSang().getGrupoSangPK();

                        if ((a.getGrupoSang() == null && b.getGrupoSang() != null)
                                || (a.getGrupoSang() != null && !a.getGrupoSang().equals(b.getGrupoSang()))) {
                            rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                        }

                        if ((a.getFactorRh() == null && b.getFactorRh() != null)
                                || (a.getFactorRh() != null && !a.getFactorRh().equals(b.getFactorRh()))) {
                            rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                        }
                    } else if ((rcn.getGrupoSang() == null && rRCNInscritoOrg.getGrupoSang() != null)
                            || (rcn.getGrupoSang() != null && rRCNInscritoOrg.getGrupoSang() == null)) {
                        rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                        rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                    }

                    //Fecha de nacimiento
                    if (rcn.getFechaNacimientoInscrito() != null && rRCNInscritoOrg.getFechaNacimientoInscrito() != null
                            && !rcn.getFechaNacimientoInscrito().equals(rRCNInscritoOrg.getFechaNacimientoInscrito())) {
                        rcn.setInconsistenciaFechaNacimiento(true);
                    } else if ((rcn.getFechaNacimientoInscrito() != null && rRCNInscritoOrg.getFechaNacimientoInscrito() == null)
                            || (rcn.getFechaNacimientoInscrito() == null && rRCNInscritoOrg.getFechaNacimientoInscrito() != null)) {
                        rcn.setInconsistenciaFechaNacimiento(true);
                    }

                    //Lugar Nacimiento
                    //pais
                    if (rcn.getPaisNacimientoInscrito() != null && rRCNInscritoOrg.getPaisNacimientoInscrito() != null
                            && !rcn.getPaisNacimientoInscrito().equals(rRCNInscritoOrg.getPaisNacimientoInscrito())) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getPaisNacimientoInscrito() == null && rRCNInscritoOrg.getPaisNacimientoInscrito() != null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getPaisNacimientoInscrito() != null && rRCNInscritoOrg.getPaisNacimientoInscrito() == null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //departamento
                    if (rcn.getDeptoNacimientoInscrito() != null && rRCNInscritoOrg.getDeptoNacimientoInscrito() != null
                            && !rcn.getDeptoNacimientoInscrito().equals(rRCNInscritoOrg.getDeptoNacimientoInscrito())) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getDeptoNacimientoInscrito() == null && rRCNInscritoOrg.getDeptoNacimientoInscrito() != null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getDeptoNacimientoInscrito() != null && rRCNInscritoOrg.getDeptoNacimientoInscrito() == null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //municipio
                    if (rcn.getMpioNacimientoInscrito() != null && rRCNInscritoOrg.getMpioNacimientoInscrito() != null
                            && !rcn.getMpioNacimientoInscrito().equals(rRCNInscritoOrg.getMpioNacimientoInscrito())) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getMpioNacimientoInscrito() == null && rRCNInscritoOrg.getMpioNacimientoInscrito() != null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getMpioNacimientoInscrito() != null && rRCNInscritoOrg.getMpioNacimientoInscrito() == null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //corregimiento
                    if (rcn.getCorregNacimientoInscrito() != null && rRCNInscritoOrg.getCorregNacimientoInscrito() != null
                            && !rcn.getCorregNacimientoInscrito().equals(rRCNInscritoOrg.getCorregNacimientoInscrito())) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getCorregNacimientoInscrito() == null && rRCNInscritoOrg.getCorregNacimientoInscrito() != null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (rcn.getCorregNacimientoInscrito() != null && rRCNInscritoOrg.getCorregNacimientoInscrito() == null) {
                        rcn.setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }
                }
            }

            if (!asignarNuip && (Rcn.class.getSimpleName().equals(sesion.getAttribute("tipoDatoRRCN"))
                    || SircRCNNuip.class.getSimpleName().equals(sesion.getAttribute("tipoDatoRRCN")))
                    && ((sesion.getAttribute("INCON_RRCN_SEXO") != null && sesion.getAttribute("INCON_RRCN_SEXO") instanceof Boolean)
                    || (sesion.getAttribute("INCON_RRCN_GR") != null && sesion.getAttribute("INCON_RRCN_GR") instanceof Boolean)
                    || (sesion.getAttribute("INCON_RRCN_FN") != null && sesion.getAttribute("INCON_RRCN_FN") instanceof Boolean))) {
                boolean validarInscrito = false;
                this.msgResultado = "";

                String grupoSang = "";
                String factorRH = "";
                String sexo = "";
                Date fchNac = null;
                boolean existe = false;

                Object inscrito = this.getInscrito(rcn.getNumeroDocIdentidadInscrito(), rcn.getFechaNacimientoInscrito());

                if (inscrito != null) {
                    if (inscrito instanceof Ani || inscrito instanceof SircTI) {
                        existe = true;
                        validarInscrito = true;

                        if (inscrito instanceof Ani) {
                            Ani a = (Ani) inscrito;
                            grupoSang = a.getGrupoSang();
                            factorRH = a.getFactorRh() == null ? "" : a.getFactorRh();
                            sexo = a.getANISexo();
                            fchNac = a.getANIFchNacimiento();
                        } else if (inscrito instanceof SircTI) {
                            SircTI s = (SircTI) inscrito;

                            JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class);
                            GrupoSang g = dao.find("GrupoSang.findByEquivalencia",
                                    new String[]{"equivalenciaSirc"},
                                    s.getCodGrupoSang().toString());

                            if (g != null) {
                                grupoSang = g.getGrupoSangPK().getGrupoSang();
                                factorRH = g.getGrupoSangPK().getFactorRh();
                            } else {
                                grupoSang = "";
                                factorRH = "-1";
                            }

                            sexo = s.getSexo() == null ? "" : s.getSexo();
                            fchNac = s.getFechaNacimiento();
                        }
                    } else if (inscrito instanceof Rcn) {
                        existe = true;
                    }
                }

                if (!existe) {
                    if (this.msgResultado == null || this.msgResultado.isEmpty()) {
                        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
                        MessageFormat formatter = new MessageFormat("", locale);

                        Object[] argumentosMensaje = {
                            rcn.getNumeroDocIdentidadInscrito()
                        };

                        formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.noexiste"));
                        this.msgResultado = formatter.format(argumentosMensaje);
                    }

                    throw new Exception(this.msgResultado);
                }

                //Sexo
                if (sesion.getAttribute("INCON_RRCN_SEXO") != null
                        && sesion.getAttribute("INCON_RRCN_SEXO") instanceof Boolean
                        && validarInscrito) {
                    validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_SEXO");
                    Sexo s = sexo != null && !sexo.isEmpty() ? new Sexo(sexo) : null;

                    if (validarInconsistencia) {
                        if (rcn.getSexo() != null && sexo != null
                                && !rcn.getSexo().equals(s)) {
                            rcn.setInconsistenciaSexo(Boolean.TRUE);
                        } else if (rcn.getSexo() == null && sexo != null) {
                            rcn.setInconsistenciaSexo(Boolean.TRUE);
                        } else if (rcn.getSexo() != null && sexo == null) {
                            rcn.setInconsistenciaSexo(Boolean.TRUE);
                        }
                    }
                }

                //grupo sanguineo y factor RH
                if (sesion.getAttribute("INCON_RRCN_GR") != null
                        && sesion.getAttribute("INCON_RRCN_GR") instanceof Boolean
                        && validarInscrito) {
                    validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_GR");

                    if (validarInconsistencia) {
                        if (rcn.getGrupoSang() != null && grupoSang != null && factorRH != null) {
                            GrupoSangPK a = rcn.getGrupoSang().getGrupoSangPK();

                            if (a.getGrupoSang() == null
                                    || !a.getGrupoSang().equals(grupoSang)) {
                                rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                            }

                            if (a.getFactorRh() == null
                                    || !a.getFactorRh().equals(factorRH)) {
                                rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                            }
                        } else if (rcn.getGrupoSang() == null) {
                            rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                            rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                        } else if (rcn.getGrupoSang() != null) {
                            if (grupoSang == null) {
                                rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                            } else if (!rcn.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(grupoSang)) {
                                rcn.setInconsistenciaGrupoSang(Boolean.TRUE);
                            }

                            if (factorRH == null) {
                                rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                            } else if (!rcn.getGrupoSang().getGrupoSangPK().getFactorRh().equals(factorRH)) {
                                rcn.setInconsistenciaFactorRh(Boolean.TRUE);
                            }
                        }
                    }
                }

                //Fecha de nacimiento
                if (sesion.getAttribute("INCON_RRCN_FN") != null
                        && sesion.getAttribute("INCON_RRCN_FN") instanceof Boolean
                        && validarInscrito) {
                    validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_FN");

                    if (validarInconsistencia) {
                        if (rcn.getFechaNacimientoInscrito() != null && fchNac != null
                                && !rcn.getFechaNacimientoInscrito().equals(fchNac)) {
                            rcn.setInconsistenciaFechaNacimiento(true);
                        } else if ((rcn.getFechaNacimientoInscrito() != null && fchNac == null)
                                || (rcn.getFechaNacimientoInscrito() == null && fchNac != null)) {
                            rcn.setInconsistenciaFechaNacimiento(true);
                        }
                    }
                }
            }

            /**
             * Padres
             */
            if (sesion.getAttribute("INCON_RRCN_PADRES") != null
                    && sesion.getAttribute("INCON_RRCN_PADRES") instanceof Boolean) {
                validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_PADRES");

                /**
                 * Madre
                 */
                if (validarInconsistencia && rcn.getClaseDocIdentidadMadre() != null && rcn.getNumDocIdentidadMadre() != null
                        && rcn.getPrimerApellidoMadre() != null && !rcn.getPrimerApellidoMadre().isEmpty()
                        && rcn.getPrimerNombreMadre() != null && !rcn.getPrimerNombreMadre().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasMadre(rcn, item);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresMadre(hayInconsistencia);
                    } else {
                        throw new Exception(msgResultado);
                    }
                }

                /**
                 * Padre
                 */
                if (validarInconsistencia && rcn.getClaseDocIdentidadPadre() != null && rcn.getNumeroDocIdentidadPadre() != null
                        && rcn.getPrimerApellidoPadre() != null && !rcn.getPrimerApellidoPadre().isEmpty()
                        && rcn.getPrimerNombrePadre() != null && !rcn.getPrimerNombrePadre().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasPadre(rcn, item);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresPadre(hayInconsistencia);
                    } else {
                        throw new Exception(msgResultado);
                    }
                }
            }

            //Declarante
            if (sesion.getAttribute("INCON_RRCN_DECLARANTE") != null
                    && sesion.getAttribute("INCON_RRCN_DECLARANTE") instanceof Boolean) {
                if (rcn.getTipoDeclarante() != null) {
                    if (rcn.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                        rcn.setTipoDeclaranteJuridico(null);
                    } else if (rcn.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                        rcn.setClaseDocIdentidadDeclarante(null);
                        rcn.setNumDocIdentidadDeclarante(null);
                        rcn.setPrimerApellidoDeclarante(null);
                        rcn.setSegundoApellidoDeclarante(null);
                        rcn.setPrimerNombreDeclarante(null);
                        rcn.setSegundoNombreDeclarante(null);
                        rcn.setParticulaDeclarante(particulaBase);
                    }
                }

                validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_DECLARANTE");

                if (validarInconsistencia && rcn.getClaseDocIdentidadDeclarante() != null && rcn.getNumDocIdentidadDeclarante() != null
                        && rcn.getPrimerApellidoDeclarante() != null && !rcn.getPrimerApellidoDeclarante().isEmpty()
                        && rcn.getPrimerNombreDeclarante() != null && !rcn.getPrimerNombreDeclarante().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasDeclarante(rcn, item);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresDenunciante(hayInconsistencia);
                    } else {
                        throw new Exception(msgResultado);
                    }
                }
            }

            /**
             * Testigos
             */
            if (sesion.getAttribute("INCON_RRCN_TESTIGOS") != null
                    && sesion.getAttribute("INCON_RRCN_TESTIGOS") instanceof Boolean) {
                validarInconsistencia = (Boolean) sesion.getAttribute("INCON_RRCN_TESTIGOS");

                if (validarInconsistencia && rcn.getClaseDocIdentidadTestigo1() != null && rcn.getNumDocIdentidadTestigo1() != null
                        && rcn.getPrimerApellidoTestigo1() != null && !rcn.getPrimerApellidoTestigo1().isEmpty()
                        && rcn.getPrimerNombreTestigo1() != null && !rcn.getPrimerNombreTestigo1().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasTestigo1(rcn, item);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresTestigo1(hayInconsistencia);
                    } else {
                        throw new Exception(msgResultado);
                    }
                }

                if (validarInconsistencia && rcn.getClaseDocIdentidadTestigo2() != null && rcn.getNumDocIdentidadTestigo2() != null
                        && rcn.getPrimerApellidoTestigo2() != null && !rcn.getPrimerApellidoTestigo2().isEmpty()
                        && rcn.getPrimerNombreTestigo2() != null && !rcn.getPrimerNombreTestigo2().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasTestigo2(rcn, item);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresTestigo2(hayInconsistencia);
                    } else {
                        throw new Exception(msgResultado);
                    }
                }
            }
            /**
             * ****************************************************************************************************************************************
             */

            JpaGenericController<Estados> daoEstados = new JpaGenericController<Estados>(Estados.class);
            rcn.setEstadoProceso(daoEstados.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));

            //Se obtiene el tipo de evento rcx.
            JpaGenericController<FormularioEvento> daoFormulario
                    = new JpaGenericController<FormularioEvento>(FormularioEvento.class);
            FormularioEvento frm
                    = daoFormulario.find("FormularioEvento.findByIdItem",
                            new String[]{"idItem"}, item);
            rcn.setTipoEventoRCx(frm.getTipoEventoRCx());
            rcn.setFechaYHoraGrabacion(new Date());

            // Se obtiene el RCN original
            oldRcn = (Rcn) sesion.getAttribute("originaRCNAR");

            //
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            MessageFormat formatter = new MessageFormat("", locale);

            Object[] argumentosMensaje = {
                ajustarLongitud(oldRcn.getSerial(), 10),
                oldRcn.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(oldRcn.getFechaInscripcion(), DateOperations.DATE_FORMAT_DDMMYYYY) : "",};

            formatter.applyPattern(mensajesError.getString("notas.reemplazo.descripcion"));

            JpaGenericController<FormularioValidaciones> daoFrmVal
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "NOTA", "REEMPLAZO");

            Notas notaReemplazo = new Notas();
            notaReemplazo.setCodNota(Integer.parseInt(frmVal.getContenido()));
            notaReemplazo.setDescripcionUsuario(formatter.format(argumentosMensaje));
            notaReemplazo.setTieneFirma(true);
            List<Notas> notas = new ArrayList<Notas>();
            notas.add(notaReemplazo);

            String notasStr = NotaParser.notaToString(notas);
            String notasIRGStr = NotaParser.notaToStringIRG(notas);

            if (rcn.getNotas() != null && !rcn.getNotas().isEmpty()) {
                notasStr += Character.toString((char) 124) + rcn.getNotas();
            }

            if (rcn.getNotasIRG() != null && !rcn.getNotasIRG().isEmpty()) {
                notasIRGStr += Character.toString((char) 124) + rcn.getNotasIRG();
            }

            //Se cargan las notas
            rcn.setNotas(notasStr);
            rcn.setNotasIRG(notasIRGStr);

            BigInteger nuip = null;

                if (asignarNuip) {
                    LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip inicio. {0} con rcn {1}.", new Object[]{rcn.getUsuario(), rcn.getIdRCN()});
                    
                    ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
                    List<BigInteger> listaNuipSirc = new ArrayList<>();
                    nuip = ctrlAsignarNUIP.asignarNuip(rcn.getCodOficina(), locale, listaNuipSirc, rcn.getUsuario());
                    LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip fin. {0} con rcn {1} y nuip {2}.", new Object[]{rcn.getUsuario(), rcn.getIdRCN(), nuip != null ? nuip : ""});
                if (nuip == null) {
                    throw new Exception(ctrlAsignarNUIP.getMsgResultado());
                } else {
                    rcn.setNumeroDocIdentidadInscrito(String.valueOf(nuip));
                }
            }

            //Inscrito
            if (rcn.getClaseDocIdentidadInscrito() != null && rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumeroDocIdentidadInscrito(n.completarNumDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito()));
            }

            //Padres
            if (rcn.getClaseDocIdentidadMadre() != null && rcn.getClaseDocIdentidadMadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadMadre(n.completarNumDoc(rcn.getClaseDocIdentidadMadre().getClaseDoc(), rcn.getNumDocIdentidadMadre()));
            }
            if (rcn.getClaseDocIdentidadPadre() != null && rcn.getClaseDocIdentidadPadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumeroDocIdentidadPadre(n.completarNumDoc(rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre()));
            }

            //Denunciante
            if (rcn.getClaseDocIdentidadDeclarante() != null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadDeclarante(n.completarNumDoc(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante()));
            }

            //Testigos
            if (rcn.getClaseDocIdentidadTestigo1() != null && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadTestigo1(n.completarNumDoc(rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1()));
            }
            if (rcn.getClaseDocIdentidadTestigo2() != null && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadTestigo2(n.completarNumDoc(rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2()));
            }

            if (daoRcn.create(rcn)) {
                grabado = true;

                this.nuipAsignado = "";

                if (asignarNuip) {
                    argumentosMensaje = new Object[]{
                        nuip
                    };

                    formatter.applyPattern(mensajesError.getString("asignacion.nuip"));
                    this.nuipAsignado = formatter.format(argumentosMensaje);
                }

                Estados invalido = daoEstados.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO"));

                //Se verifica si el origen del serial a reeplazar se encontro en la tabla RCN o en las tablas sircRCNNuip o sircRCNNip
                if (Rcn.class.getSimpleName().equals(sesion.getAttribute("tipoDatoRRCN"))) {
                    oldRcn.setEstadoProceso(invalido);
                    //oldRcn.setTipoEventoRCx(rcn.getTipoEventoRCx());
                    oldRcn.setFechaYHoraGrabacion(rcn.getFechaYHoraGrabacion());
                    oldRcn.setUsuario(rcn.getUsuario());
                    oldRcn.setIpUsuario(rcn.getIpUsuario());
                        oldRcn.setUsuarioAnulacion(rcn.getUsuario());
                        oldRcn.setFechaAnulacion(new Date());
                    daoRcn.edit(oldRcn, oldRcn.getIdRCN());
                } else {
                    JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc
                            = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);

                    boolean existeActualizacionesSirc = true;
                    ActualizacionesSirc actualizacionesSirc = daoActualizacionesSirc.find("ActualizacionesSirc.findBySerialFchInscripcion",
                            new String[]{"serial", "fechaInscripcion"},
                            oldRcn.getSerial(), oldRcn.getFechaInscripcion());

                    if (actualizacionesSirc == null) {
                        existeActualizacionesSirc = false;

                        actualizacionesSirc = new ActualizacionesSirc();
                        actualizacionesSirc.setSerial(oldRcn.getSerial());
                        actualizacionesSirc.setFechaInscripcion(oldRcn.getFechaInscripcion());
                        actualizacionesSirc.setCodOficina(oldRcn.getCodOficina().getCodOficina());
                        actualizacionesSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                    }

                    actualizacionesSirc.setFechaYHoraGrabacion(rcn.getFechaYHoraGrabacion());
                    actualizacionesSirc.setEstadoProceso(invalido);
                    actualizacionesSirc.setTipoEventoRCx(rcn.getTipoEventoRCx());
                    actualizacionesSirc.setUsuario(rcn.getUsuario());
                    actualizacionesSirc.setIpUsuario(rcn.getIpUsuario());

                    if (!existeActualizacionesSirc) {
                        daoActualizacionesSirc.create(actualizacionesSirc);
                    } else {
                        daoActualizacionesSirc.edit(actualizacionesSirc, actualizacionesSirc.getIdactualizacionesSirc());
                    }
                }
            }

            msgResultado = daoRcn.getMsgString();
        } catch (Exception ex) {
            grabado = false;

            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);

            msgResultado = mensajesError.getString("grabar.reemplazo.error")
                    + ex.getMessage() != null ? " " + ex.getMessage() : "";
            LOG.log(Level.SEVERE, "grabarRegistroReemplazoRCN", ex);
        } finally {
            if (asignarNuip && ctrlAsignarNUIP != null) {
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip actualizar rango inicio. {0} con rcn {1} y nuip {2}.", 
                        new Object[]{rcn.getUsuario(), rcn.getIdRCN(), rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : ""}
                );
                ctrlAsignarNUIP.terminar(grabado);
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip actualizar rango fin. {0} con rcn {1} y nuip {2}.", 
                        new Object[]{rcn.getUsuario(), rcn.getIdRCN(), rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : ""}
                );
            }

            //Inscrito
            rcn.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : null,
                    rcn.getNumeroDocIdentidadInscrito()));

            //Padres
            rcn.setNumDocIdentidadMadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadMadre() != null ? rcn.getClaseDocIdentidadMadre().getClaseDoc() : null,
                    rcn.getNumDocIdentidadMadre()));
            rcn.setNumeroDocIdentidadPadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : null,
                    rcn.getNumeroDocIdentidadPadre()));

            //Denunciante
            rcn.setNumDocIdentidadDeclarante(n.restaurarNumDoc(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : null,
                    rcn.getNumDocIdentidadDeclarante()));

            //Testigos
            rcn.setNumDocIdentidadTestigo1(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc() : null,
                    rcn.getNumDocIdentidadTestigo1()));
            rcn.setNumDocIdentidadTestigo2(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc() : null,
                    rcn.getNumDocIdentidadTestigo2()));
        }

        return grabado;
    }

    /**
     * <p>
     * Limpia la sesión del usuario de la información del reemplazo cancelado o
     * terminado.</p>
     *
     * @param sesion objeto con la información de la sesión del usuario.
     */
    public void cancelarReemplazo(HttpSession sesion) {
        sesion.removeAttribute("serialAreemplazarRCN");
        sesion.removeAttribute("fechaInscripcionRCN");

        sesion.removeAttribute("docAntRCN");
        sesion.removeAttribute("objetoRcnAReemplazar");
        sesion.removeAttribute("objetoRRCN");
        sesion.removeAttribute("originaRCNAR");
        sesion.removeAttribute("operacionRRCNV");
        sesion.removeAttribute("reemplazoRCN");
        sesion.removeAttribute("fechaNacimientoRRCN");
        sesion.removeAttribute("horaNacimientoRRCN");
        sesion.removeAttribute("listaSexosRRCN");
        sesion.removeAttribute("particulasRRCN");
        sesion.removeAttribute("filiacionRRCN");
        sesion.removeAttribute("gsRRCN");
        sesion.removeAttribute("horaActualRRCN");
        sesion.removeAttribute("pedirParticula");
        sesion.removeAttribute("grabarParticula");
        sesion.removeAttribute("reconfirmarRRCN");
        sesion.removeAttribute("motivosRRCN");
        sesion.removeAttribute("tipoDatoRRCN");

        sesion.removeAttribute("notasReemplazoRCN");
        sesion.removeAttribute("rRcnDocAntecedentes");
        sesion.removeAttribute("NAFSExiteRCN");
        sesion.removeAttribute("docAntecedenteRRCN");

        sesion.removeAttribute("hIdInscritoRRCN");
        sesion.removeAttribute("hFiliacionRRCN");
        sesion.removeAttribute("hFchNacRRCN");
        sesion.removeAttribute("hHoraNacRRCN");
        sesion.removeAttribute("hLugNacRRCN");
        sesion.removeAttribute("hIdPadresRRCN");
        sesion.removeAttribute("hNombresInscritoRRCN");
        sesion.removeAttribute("hApellidosInscritoRRCN");
        sesion.removeAttribute("hDeclaranteRRCN");
        sesion.removeAttribute("hReconocimientoRRCN");
        sesion.removeAttribute("hFchInsripcionRRCN");
        sesion.removeAttribute("hGrupoSangRRCN");
        sesion.removeAttribute("hTestigosRRCN");
        sesion.removeAttribute("hNotasRRCN");
        sesion.removeAttribute("hNacionalidadInsRRCN");
        sesion.removeAttribute("hNacionalidadMadreRRCN");
        sesion.removeAttribute("hNacionalidadPadreRRCN");
        sesion.removeAttribute("hSexoRRCN");
        sesion.removeAttribute("hCertificadoVivoRRCN");
        sesion.removeAttribute("notasMotivosRRCN");
        sesion.removeAttribute("notasObligatoriasRRCN");
        sesion.removeAttribute("notasOpcionalesRRCN");
        sesion.removeAttribute("notasRRCN");
        sesion.removeAttribute("INCON_RRCN_NUMDOCINSCRITO");
        sesion.removeAttribute("INCON_RRCN_GR");
        sesion.removeAttribute("INCON_RRCN_SEXO");
        sesion.removeAttribute("INCON_RRCN_DECLARANTE");
        sesion.removeAttribute("INCON_RRCN_PADRES");
        sesion.removeAttribute("INCON_RRCN_TESTIGOS");
        sesion.removeAttribute("validarNAFS");
        sesion.removeAttribute("limpiarNumCertificadoNacidoRRCN");
        sesion.removeAttribute("limpiarTestigosRRCN");
        sesion.removeAttribute("claseSinInformacionRRCN");
        sesion.removeAttribute("claseSinTestigoRRCN");
        sesion.removeAttribute("reconocimientoPaternoRRCN");
        sesion.removeAttribute("clasesDocRRCN");
        sesion.removeAttribute("descDeclaranteRS");
        sesion.removeAttribute("operacionRRCNV");
        sesion.removeAttribute("rRCNImprimirBorrador");
        sesion.removeAttribute("r_RCN_IB");
    }

    /**
     * <p>
     * Busca la información del inscrito a partir del documento de identidad en
     * las tablas ani y sircTI.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * 2017-11-07<br>
     * José Polo.
     * </p>
     *
     * @param numDoc número de identificación del inscrito.
     *
     * @param fchNac fecha de nacimiento del inscrito.
     *
     * @return objeto {@code String} con el resultado de la validación en una
     * estructura JSON.
     */
    private Object getInscrito(String numDoc, Date fchNac) {
        Object resultado = null;

        boolean esNuip = false;
        boolean esTI = false;

        JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
        FormularioValidaciones frm;

        try {
            if (numDoc.length() < 10) {
                esNuip = true;
            } else if (numDoc.length() == 10) {
                frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        new Integer(0), "V-EDAD", "RCN");

                Date fechaActual = new Date();

                Calendar c = Calendar.getInstance();
                c.setTime(fchNac);
                c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                if (c.getTime().before(fechaActual)) {
                    frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            new Integer(0), "V-EDAD", "MAYOR");

                    //Se suman los años a la fecha de nacimiento para verificar si el inscrito tiene menos de 18 años.
                    c.setTime(fchNac);
                    c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                    if (!c.getTime().before(fechaActual)) {
                        esTI = true;
                    } else {
                        esNuip = true;
                    }
                }
            }

            if (esNuip) {
                JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                resultado = daoAni.find(Long.parseLong(numDoc));

                if (resultado != null) {
                    Ani a = (Ani) resultado;
                    boolean docCancelado = false;

                    FormularioValidaciones frmValValidos = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            new Integer(0), "ESTADOS", "VALIDOS");

                    if (frmValValidos != null && frmValValidos.getContenido() != null) {
                        List<String> estados = Arrays.asList(frmValValidos.getContenido().split(","));

                        if (!estados.contains(String.valueOf(a.getVIGId()))) {
                            docCancelado = true;
                        }
                    }

                    if (docCancelado) {
                        resultado = null;

                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                        Vigencia vigencia = jpaVigencia.find(a.getVIGId());
                                    
                        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
                        MessageFormat formatter = new MessageFormat("", locale);

                        Object[] argumentosMensaje = {
                            numDoc,
                            vigencia.getVIGDescr()
                        };

                        formatter.applyPattern(mensajesError.getString("rrcn.val.serial.doc.cancelado"));
                        this.msgResultado = formatter.format(argumentosMensaje);
                    }
                }
            } else if (esTI) {
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircTI> daoSircTI = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
                    resultado = daoSircTI.find("SircTI.findByNumDocIdentidad",
                            new String[]{"numDocIdentidad"}, numDoc);
                } else {
                    try {
                        List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDoc);
                        if (sircTIList != null && !sircTIList.isEmpty()) {
                            if (sircTIList.size() > 1) {
                                Object[] messageArguments = {"CtrlReemplazoRCN.buscarDocumentoSircTI", numDoc};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            resultado = sircTIList.get(0);
                        }
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
            } else {
                resultado = new Rcn();
            }
        } catch (Exception e) {
            this.msgResultado = e.getMessage();
        }

        return resultado;
    }

    /**
     * <p>
     * Valida los NAFS del inscrito para verificar si ya existe o no un registro
     * en la base de datos con los NAFS.</p>
     * * <p>
     * Si ya existe un RCN, construye el mensaje a mostrar al usuario</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * 2017-09-25<br>
     * José Polo.
     * </p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * 2017-11-08<br>
     * José Polo.
     * </p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     *
     * @param oldRcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información del registro original.
     *
     * @return {@code Boolean.TRUE} si ya existe un RCN en la base de datos, en
     * caso contrario {@code Boolean.FAlSE}.
     */
    private boolean existeInscritoNAFS(Rcn rcn, Rcn oldRcn) {
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        boolean existeRcn = false;

        List<SircRCNNuip> sircRcnNuips = null;

        /*if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> daoSircRCNNuip
                    = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            System.out.println("1R-fechaNacimiento: " + rcn.getFechaNacimientoInscrito());

            sircRcnNuips = daoSircRCNNuip.findQuery("SircRCNNuip.findByNAFS",
                    new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "sexo"},
                    rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                    rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                    rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo().toString());

            if ((sircRcnNuips == null || sircRcnNuips.isEmpty())
                    && (rcn.getSegundoNombreInscrito().isEmpty() || rcn.getSegundoApellidoInscrito().isEmpty())) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("nombre1", rcn.getPrimerNombreInscrito());
                map.put("nombre2", rcn.getSegundoNombreInscrito());
                map.put("apellido1", rcn.getPrimerApellidoInscrito());
                map.put("apellido2", rcn.getSegundoApellidoInscrito());
                map.put("fechaNacimiento", rcn.getFechaNacimientoInscrito());
                map.put("sexo", rcn.getSexo().getCodSexo().toString());

                String query;

                if (rcn.getSegundoNombreInscrito().isEmpty() && rcn.getSegundoApellidoInscrito().isEmpty()) {
                    //Segundo nombre y segundo apellido vacios
                    query = "SircRCNNuip.findByNAFSA2N2Nulo";
                    map.remove("nombre2");
                    map.remove("apellido2");
                } else if (!rcn.getSegundoNombreInscrito().isEmpty()) {
                    //Segundo apellido vacio
                    query = "SircRCNNuip.findByNAFSA2Nulo";
                    map.remove("apellido2");
                } else {
                    //Segundo nombre vacio
                    query = "SircRCNNuip.findByNAFSN2Nulo";
                    map.remove("nombre2");
                }

                try {
                    sircRcnNuips = daoSircRCNNuip.findEntity(query, map);
                } catch (Exception e) {
                    sircRcnNuips = null;
                    LOG.log(Level.SEVERE, "existeInscritoNAFS", e);
                }
            }
        } else {
            try {
                sircRcnNuips = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                        rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                        rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo().toString());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }*/
        SircRCNNuip sircRcnNuip = null;

        if (sircRcnNuips != null && !sircRcnNuips.isEmpty()) {
            for (SircRCNNuip s : sircRcnNuips) {
                if (!oldRcn.getSerial().trim().equalsIgnoreCase(s.getSerial().trim())
                        && !oldRcn.getFechaInscripcion().equals(s.getFechaInscripcion())
                        && s.getEstado() != null
                        && (s.getEstado().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO").trim())
                        || s.getEstado().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO").trim()))) {
                    sircRcnNuip = s;
                    break;
                }
            }
        }

        if (sircRcnNuip != null) {
            existeRcn = true;
            ClaseDoc claseDoc = null;
            Pais pais = null;
            Depto depto = null;
            Mpio mpio = null;
            Correg correg = null;
            Sexo sexo = null;

            if (sircRcnNuip.getClaseDocMadre() != null) {
                JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                claseDoc = daoClaseDoc.find(sircRcnNuip.getClaseDocMadre());
            }

            if (sircRcnNuip.getPaisNacimiento() != null) {
                JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                pais = daoPais.find(sircRcnNuip.getPaisNacimiento());
            }

            if (sircRcnNuip.getDeptoNacimiento() != null) {
                JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                depto = daoDepto.find(sircRcnNuip.getDeptoNacimiento());
            }

            if (sircRcnNuip.getMpioNacimiento() != null) {
                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);

                if (String.valueOf(sircRcnNuip.getMpioNacimiento()).length() > 3) {
                    mpio = daoMpio.find(sircRcnNuip.getMpioNacimiento());
                } else {
                    mpio = daoMpio.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            new Pais(sircRcnNuip.getPaisNacimiento()),
                            new Depto(sircRcnNuip.getDeptoNacimiento()),
                            sircRcnNuip.getMpioNacimiento());
                }
            }

            if (sircRcnNuip.getCorregNacimiento() != null) {
                JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class);
                correg = daoCorreg.find("Correg.findByCodCorreg",
                        new String[]{"codCorreg"},
                        sircRcnNuip.getCorregNacimiento());
            }

            if (sircRcnNuip.getSexo() != null && !sircRcnNuip.getSexo().isEmpty()) {
                JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                sexo = daoSexo.find(sircRcnNuip.getSexo());
            }

            String nombreMadre = sircRcnNuip.getPrimerNombreMadre() != null ? sircRcnNuip.getPrimerNombreMadre().trim() : "";
            nombreMadre += sircRcnNuip.getSegundoNombreMadre() != null ? " " + sircRcnNuip.getSegundoNombreMadre().trim() : "";

            if (sircRcnNuip.getPrimerApellidoMadre() != null) {
                nombreMadre += " " + sircRcnNuip.getPrimerApellidoMadre().trim();
            }

            nombreMadre += (sircRcnNuip.getSegundoApellidoMadre() != null ? " " + sircRcnNuip.getSegundoApellidoMadre().trim() : "");

            String localidad = "";

            if (pais != null) {
                localidad += pais.getDescripcion().trim();
            } else if (sircRcnNuip.getPaisNacimiento() != null) {
                localidad += sircRcnNuip.getPaisNacimiento();
            }

            if (depto != null) {
                localidad += " - " + depto.getDescripcion().trim();
            } else if (sircRcnNuip.getDeptoNacimiento() != null) {
                localidad += " - " + sircRcnNuip.getDeptoNacimiento();
            }

            if (mpio != null) {
                localidad += " - " + mpio.getDescripcion().trim();
            } else if (sircRcnNuip.getMpioNacimiento() != null) {
                localidad += " - " + sircRcnNuip.getMpioNacimiento();
            }

            if (correg != null) {
                localidad += " - " + correg.getDescripcion().trim();
            } else if (sircRcnNuip.getCorregNacimiento() != null && sircRcnNuip.getCorregNacimiento().intValue() > 0) {
                localidad += " - " + sircRcnNuip.getCorregNacimiento();
            }

            formatter.applyPattern(mensajesError.getString("exprcn.val.error.existenafs"));

            Object[] argumentosMensaje = {
                sircRcnNuip.getNombre1().trim() + (sircRcnNuip.getNombre2() != null ? " " + sircRcnNuip.getNombre2().trim() : ""),
                sircRcnNuip.getApellido1().trim() + (sircRcnNuip.getApellido2() != null ? " " + sircRcnNuip.getApellido2().trim() : ""),
                DateOperations.getFechaFormateada(sircRcnNuip.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY),
                localidad,
                sexo != null ? sexo.getDescripcion().trim() : sircRcnNuip.getSexo() != null ? sircRcnNuip.getSexo().trim() : "",
                claseDoc != null ? claseDoc.getDescripcion().trim() : sircRcnNuip.getClaseDocMadre() != null ? sircRcnNuip.getClaseDocMadre() : "",
                sircRcnNuip.getNumDocMadre() != null ? sircRcnNuip.getNumDocMadre().trim() : "",
                nombreMadre != null ? nombreMadre : ""
            };

            msgResultado = formatter.format(argumentosMensaje);
        }

        if (!existeRcn) {
            // buscarNAFSSIRCRCNNip
            List<SircRCNNip> sircRcnNips = null;
            /*if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> daoSircRCNNip
                        = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);

                sircRcnNips = daoSircRCNNip.findQuery("SircRCNNip.findByNAFS",
                        new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "sexo"},
                        rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                        rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                        rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo().toString());

                if ((sircRcnNips == null || sircRcnNips.isEmpty())
                        && (rcn.getSegundoNombreInscrito().isEmpty() || rcn.getSegundoApellidoInscrito().isEmpty())) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("nombre1", rcn.getPrimerNombreInscrito());
                    map.put("nombre2", rcn.getSegundoNombreInscrito());
                    map.put("apellido1", rcn.getPrimerApellidoInscrito());
                    map.put("apellido2", rcn.getSegundoApellidoInscrito());
                    map.put("fechaNacimiento", rcn.getFechaNacimientoInscrito());
                    map.put("sexo", rcn.getSexo().getCodSexo().toString());

                    String query;

                    if (rcn.getSegundoNombreInscrito().isEmpty() && rcn.getSegundoApellidoInscrito().isEmpty()) {
                        //Segundo nombre y segundo apellido vacios
                        query = "SircRCNNip.findByNAFSA2N2Nulo";
                        map.remove("nombre2");
                        map.remove("apellido2");
                    } else if (!rcn.getSegundoNombreInscrito().isEmpty()) {
                        //Segundo apellido vacio
                        query = "SircRCNNip.findByNAFSA2Nulo";
                        map.remove("apellido2");
                    } else {
                        //Segundo nombre vacio
                        query = "SircRCNNip.findByNAFSN2Nulo";
                        map.remove("nombre2");
                    }

                    try {
                        sircRcnNips = daoSircRCNNip.findEntity(query, map);
                    } catch (Exception e) {
                        sircRcnNips = null;
                        LOG.log(Level.SEVERE, "existeInscritoNAFS", e);
                    }
                }
            } else {
                try {
                    sircRcnNips = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                            rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(), rcn.getFechaNacimientoInscrito(),
                            rcn.getSexo().getCodSexo().toString());
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }*/
            SircRCNNip sircRcnNip = null;

            if (sircRcnNips != null && !sircRcnNips.isEmpty()) {
                for (SircRCNNip s : sircRcnNips) {
                    if (!oldRcn.getSerial().trim().equalsIgnoreCase(s.getSerial().trim())
                            && !oldRcn.getFechaInscripcion().equals(s.getFechaInscripcion())
                            && s.getEstado() != null
                            && (s.getEstado().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO").trim())
                            || s.getEstado().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO").trim()))) {
                        sircRcnNip = s;
                        break;
                    }
                }
            }

            if (sircRcnNip != null) {
                existeRcn = true;

                ClaseDoc claseDoc = null;
                Pais pais = null;
                Depto depto = null;
                Mpio mpio = null;
                Correg correg = null;
                Sexo sexo = null;

                if (sircRcnNip.getClaseDocMadre() != null) {
                    JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    claseDoc = daoClaseDoc.find(sircRcnNip.getClaseDocMadre());
                }

                if (sircRcnNip.getPaisNacimiento() != null) {
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    pais = daoPais.find(sircRcnNip.getPaisNacimiento());
                }

                if (sircRcnNip.getDeptoNacimiento() != null) {
                    JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                    depto = daoDepto.find(sircRcnNip.getDeptoNacimiento());
                }

                if (sircRcnNip.getMpioNacimiento() != null) {
                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);

                    if (String.valueOf(sircRcnNip.getMpioNacimiento()).length() > 3) {
                        mpio = daoMpio.find(sircRcnNip.getMpioNacimiento());
                    } else {
                        mpio = daoMpio.find("Mpio.findByLugar",
                                new String[]{"pais", "depto", "mpio"},
                                new Pais(sircRcnNip.getPaisNacimiento()),
                                new Depto(sircRcnNip.getDeptoNacimiento()),
                                sircRcnNip.getMpioNacimiento());
                    }
                }

                if (sircRcnNip.getCorregNacimiento() != null) {
                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class);
                    correg = daoCorreg.find("Correg.findByCodCorreg",
                            new String[]{"codCorreg"},
                            sircRcnNip.getCorregNacimiento());
                }

                if (sircRcnNip.getSexo() != null && !sircRcnNip.getSexo().isEmpty()) {
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
                    sexo = daoSexo.find(sircRcnNip.getSexo());
                }

                String nombreMadre = sircRcnNip.getPrimerNombreMadre() != null ? sircRcnNip.getPrimerNombreMadre().trim() : "";
                nombreMadre += sircRcnNip.getSegundoNombreMadre() != null ? " " + sircRcnNip.getSegundoNombreMadre().trim() : "";

                if (sircRcnNip.getPrimerApellidoMadre() != null) {
                    nombreMadre += " " + sircRcnNip.getPrimerApellidoMadre().trim();
                }

                nombreMadre += (sircRcnNip.getSegundoApellidoMadre() != null ? " " + sircRcnNip.getSegundoApellidoMadre().trim() : "");

                String localidad = "";

                if (pais != null) {
                    localidad += pais.getDescripcion().trim();
                } else if (sircRcnNip.getPaisNacimiento() != null) {
                    localidad += sircRcnNip.getPaisNacimiento();
                }

                if (depto != null) {
                    localidad += " - " + depto.getDescripcion().trim();
                } else if (sircRcnNip.getDeptoNacimiento() != null) {
                    localidad += " - " + sircRcnNip.getDeptoNacimiento();
                }

                if (mpio != null) {
                    localidad += " - " + mpio.getDescripcion().trim();
                } else if (sircRcnNip.getMpioNacimiento() != null) {
                    localidad += " - " + sircRcnNip.getMpioNacimiento();
                }

                if (correg != null) {
                    localidad += " - " + correg.getDescripcion().trim();
                } else if (sircRcnNip.getCorregNacimiento() != null && sircRcnNip.getCorregNacimiento().intValue() > 0) {
                    localidad += " - " + sircRcnNip.getCorregNacimiento();
                }

                formatter.applyPattern(mensajesError.getString("exprcn.val.error.existenafs"));

                Object[] argumentosMensaje = {
                    sircRcnNip.getNombre1().trim() + (sircRcnNip.getNombre2() != null ? " " + sircRcnNip.getNombre2().trim() : ""),
                    sircRcnNip.getApellido1().trim() + (sircRcnNip.getApellido2() != null ? " " + sircRcnNip.getApellido2().trim() : ""),
                    DateOperations.getFechaFormateada(sircRcnNip.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY),
                    localidad,
                    sexo != null ? sexo.getDescripcion().trim() : sircRcnNip.getSexo() != null ? sircRcnNip.getSexo().trim() : "",
                    claseDoc != null ? claseDoc.getDescripcion().trim() : sircRcnNip.getClaseDocMadre() != null ? sircRcnNip.getClaseDocMadre() : "",
                    sircRcnNip.getNumDocMadre() != null ? sircRcnNip.getNumDocMadre().trim() : "",
                    nombreMadre != null ? nombreMadre : ""
                };

                msgResultado = formatter.format(argumentosMensaje);
            }
        }

        // Si no existe un registro para el inscrito en sircRCN, se valida si existe en RCN
        if (!existeRcn) {
            JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

            Rcn registro = null;
            List<Rcn> registros = dao.findQuery("Rcn.findByNAFS",
                    new String[]{"primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "particulaInscrito", "segundoApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                    rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                    rcn.getPrimerApellidoInscrito(), rcn.getParticulaInscrito(), rcn.getSegundoApellidoInscrito(),
                    rcn.getSexo().getCodSexo(), rcn.getFechaNacimientoInscrito()
            );

            if (registros != null && !registros.isEmpty()) {
                for (Rcn r : registros) {
                    if (!oldRcn.getSerial().equalsIgnoreCase(r.getSerial())
                            && !oldRcn.getFechaInscripcion().equals(r.getFechaInscripcion())
                            && r.getEstadoProceso() != null
                            && (r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim())
                            || r.getEstadoProceso().getCodEstados().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO").trim()))) {
                        registro = r;
                        break;
                    }
                }
            }

            if (registro != null) {
                existeRcn = true;

                Particula pInscrito = null;
                Particula pMadre = null;

                if (registro.getParticulaInscrito() != null
                        && !registro.getParticulaInscrito().isEmpty()
                        && registro.getParticulaInscrito().matches("\\d+")) {
                    ParticulaDAO daoPart = new ParticulaDAO();
                    pInscrito = daoPart.buscarParticula(Integer.parseInt(registro.getParticulaInscrito()));
                }

                if (registro.getParticulaMadre() != null
                        && !registro.getParticulaMadre().isEmpty()
                        && registro.getParticulaInscrito().matches("\\d+")) {
                    ParticulaDAO daoPart = new ParticulaDAO();
                    pMadre = daoPart.buscarParticula(Integer.parseInt(registro.getParticulaMadre()));
                }

                String nombreMadre = registro.getPrimerNombreMadre() != null ? registro.getPrimerNombreMadre().trim() : "";
                nombreMadre += registro.getSegundoNombreMadre() != null ? " " + registro.getSegundoNombreMadre().trim() : "";

                if (registro.getPrimerApellidoMadre() != null) {
                    nombreMadre += " " + registro.getPrimerApellidoMadre().trim();
                }

                nombreMadre += pMadre != null ? " " + pMadre.getPARDescr().trim() : "";
                nombreMadre += (registro.getSegundoApellidoMadre() != null ? " " + registro.getSegundoApellidoMadre().trim() : "");

                formatter.applyPattern(mensajesError.getString("exprcn.val.error.existenafs"));

                Object[] argumentosMensaje = {
                    registro.getPrimerNombreInscrito().trim()
                    + (registro.getSegundoNombreInscrito() != null ? " " + registro.getSegundoNombreInscrito().trim() : ""),
                    registro.getPrimerApellidoInscrito().trim()
                    + (pInscrito != null ? " " + pInscrito.getPARDescr().trim() : "")
                    + (registro.getSegundoApellidoInscrito() != null ? " " + registro.getSegundoApellidoInscrito().trim() : ""),
                    registro.getFechaNacimientoInscrito() != null ? DateOperations.getFechaFormateada(registro.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                    (registro.getPaisNacimientoInscrito() != null ? registro.getPaisNacimientoInscrito().getDescripcion().trim() + " - " : "")
                    + (registro.getDeptoNacimientoInscrito() != null ? registro.getDeptoNacimientoInscrito().getDescripcion().trim() + " - " : "")
                    + (registro.getMpioNacimientoInscrito() != null ? registro.getMpioNacimientoInscrito().getDescripcion().trim() : "")
                    + (registro.getCorregNacimientoInscrito() != null ? " - " + registro.getCorregNacimientoInscrito().getDescripcion().trim() : ""),
                    registro.getSexo() != null ? registro.getSexo().getDescripcion().trim() : "",
                    registro.getClaseDocIdentidadMadre() != null ? registro.getClaseDocIdentidadMadre().getDescripcion().trim() : "",
                    registro.getNumDocIdentidadMadre() != null ? registro.getNumDocIdentidadMadre().trim() : "",
                    nombreMadre
                };

                msgResultado = formatter.format(argumentosMensaje);
            }
        }

        return existeRcn;
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla ANI.</p>
     *
     * @param nuip número de identificación de un ciudadano.
     *
     * @return objeto de la clase {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * información del registro encontrado, si no encuentra datos en la tabla
     * retorna un objeto con aninuip null.
     */
    public Ani buscarDocumentoAni(String nuip) {
        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        Ani ani = daoAni.find(Long.parseLong(nuip));

        if (ani != null) {
            return ani;
        }

        return new Ani(null);
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla ANI.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentidad número de identificación de un ciudadano.
     *
     * @return objeto de la clase {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * información del registro encontrado, si no encuentra datos en la tabla
     * retorna un objeto con aninuip null.
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentidad) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> daoSircTI = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
            sircTI = daoSircTI.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentidad);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"CtrlReemplazoRCN.buscarDocumentoSircTI", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircTI != null) {
            return sircTI;
        }

        return new SircTI(null);
    }

    /**
     * <p>
     * Retorna una String con estructura JSON con las clases de documentos a
     * usar en el reemplazo.</p>
     *
     * @param r objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la información
     * del registro a reemplazar.
     *
     * @param sesion objeto con la información de la sesión del usuario.
     *
     * @return String con estructura JSON.
     */
    public String getClasesDocImplicados(Rcn r, HttpSession sesion) {
        StringBuilder json = new StringBuilder("");

        try {
            List<FormularioCampoImplicado> frmCampoImp;
            List<TipoDocRCx> documentos;

            JpaGenericController<FormularioCampoImplicado> daoCampoImplicado = new JpaGenericController<FormularioCampoImplicado>(FormularioCampoImplicado.class);
            JpaGenericController<TipoDocRCx> daoTipoDocRCx = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);

            TipoDocRCx tipoDoc;

            frmCampoImp = daoCampoImplicado.findQuery("FormularioCampoImplicado.findByEvento",
                    new String[]{"tipoRC", "tipoEventoRCx"},
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));

            if (frmCampoImp != null && !frmCampoImp.isEmpty()) {
                documentos = daoTipoDocRCx.findQuery("TipoDocRCx.findByEvento",
                        new String[]{"tipoRC", "tipoEventoRCx"},
                        PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                        new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));

                if (documentos != null && !documentos.isEmpty()) {
                    StringBuilder jsonMadre = new StringBuilder("{\"c\":\"");
                    StringBuilder jsonPadre = new StringBuilder("{\"c\":\"");
                    StringBuilder jsonDeclarante = new StringBuilder("{\"c\":\"");
                    StringBuilder jsonTestigo1 = new StringBuilder("{\"c\":\"");
                    StringBuilder jsonTestigo2 = new StringBuilder("{\"c\":\"");

                    boolean tieneClaseDoc;

                    String declarante = "";
                    String padre = "";
                    String madre = "";
                    String testigo1 = "";
                    String testigo2 = "";

                    for (FormularioCampoImplicado f : frmCampoImp) {
                        if (f.getFormularioCampoImplicadoPK().getCampo().equalsIgnoreCase(this.CAMPO_CLASE_DOC_MADRE)
                                && madre.isEmpty()) {
                            madre = f.getImplicado();
                        } else if (f.getFormularioCampoImplicadoPK().getCampo().equalsIgnoreCase(this.CAMPO_CLASE_DOC_PADRE)
                                && padre.isEmpty()) {
                            padre = f.getImplicado();
                        } else if (f.getFormularioCampoImplicadoPK().getCampo().equalsIgnoreCase(this.CAMPO_CLASE_DOC_DECLARANTE)
                                && declarante.isEmpty()) {
                            declarante = f.getImplicado();
                        } else if (f.getFormularioCampoImplicadoPK().getCampo().equalsIgnoreCase(this.CAMPO_CLASE_DOC_TESTIGO1)
                                && testigo1.isEmpty()) {
                            testigo1 = f.getImplicado();
                        } else if (f.getFormularioCampoImplicadoPK().getCampo().equalsIgnoreCase(this.CAMPO_CLASE_DOC_TESTIGO2)
                                && testigo2.isEmpty()) {
                            testigo2 = f.getImplicado();
                        }
                    }

                    //Declarante
                    jsonDeclarante.append(this.CAMPO_CLASE_DOC_DECLARANTE).append("\",\"dt\":[");
                    tieneClaseDoc = false;

                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadDeclarante())) {
                            tieneClaseDoc = true;
                        }

                        if (tipoDoc.getImplicado().getCodImplicados().trim().equals(declarante)) {
                            if (tipoDoc.getAplica()) {
                                jsonDeclarante.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonDeclarante.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            } else if ((sesion.getAttribute("hDeclaranteRRCN") == null || sesion.getAttribute("hDeclaranteRRCN").toString().isEmpty())
                                    && tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadDeclarante())) {
                                jsonDeclarante.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonDeclarante.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            }
                        }
                    }

                    if (!tieneClaseDoc && r.getClaseDocIdentidadDeclarante() != null
                            && r.getClaseDocIdentidadDeclarante().getDescripcion() != null && !r.getClaseDocIdentidadDeclarante().getDescripcion().isEmpty()) {
                        jsonDeclarante.append("{\"v\":\"").append(r.getClaseDocIdentidadDeclarante().getClaseDoc().trim()).append("\",");
                        jsonDeclarante.append("\"t\":\"").append(r.getClaseDocIdentidadDeclarante().getDescripcion() != null ? r.getClaseDocIdentidadDeclarante().getDescripcion().trim() : "").append("\"}");
                    }

                    if (jsonDeclarante.substring(jsonDeclarante.length() - 1).equals(",")) {
                        jsonDeclarante = new StringBuilder(jsonDeclarante.substring(0, jsonDeclarante.length() - 1));
                    }

                    jsonDeclarante.append("]}");

                    //Padre
                    jsonPadre.append(this.CAMPO_CLASE_DOC_PADRE).append("\",\"dt\":[");
                    tieneClaseDoc = false;

                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadPadre())) {
                            tieneClaseDoc = true;
                        }

                        if (tipoDoc.getImplicado().getCodImplicados().trim().equals(padre)) {
                            if (tipoDoc.getAplica()) {
                                jsonPadre.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonPadre.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            } else if ((sesion.getAttribute("hIdPadresRRCN") == null || sesion.getAttribute("hIdPadresRRCN").toString().isEmpty())
                                    && tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadPadre())) {
                                jsonPadre.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonPadre.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            }
                        }
                    }

                    if (!tieneClaseDoc && r.getClaseDocIdentidadPadre() != null
                            && r.getClaseDocIdentidadPadre().getDescripcion() != null && !r.getClaseDocIdentidadPadre().getDescripcion().isEmpty()) {
                        jsonPadre.append("{\"v\":\"").append(r.getClaseDocIdentidadPadre().getClaseDoc().trim()).append("\",");
                        jsonPadre.append("\"t\":\"").append(r.getClaseDocIdentidadPadre().getDescripcion().trim()).append("\"}");
                    }

                    if (jsonPadre.substring(jsonPadre.length() - 1).equals(",")) {
                        jsonPadre = new StringBuilder(jsonPadre.substring(0, jsonPadre.length() - 1));
                    }

                    jsonPadre.append("]}");

                    //Madre
                    jsonMadre.append(this.CAMPO_CLASE_DOC_MADRE).append("\",\"dt\":[");
                    tieneClaseDoc = false;

                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadMadre())) {
                            tieneClaseDoc = true;
                        }

                        if (tipoDoc.getImplicado().getCodImplicados().trim().equals(madre)) {
                            if (tipoDoc.getAplica()) {
                                jsonMadre.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonMadre.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            } else if ((sesion.getAttribute("hIdPadresRRCN") == null || sesion.getAttribute("hIdPadresRRCN").toString().isEmpty())
                                    && tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadMadre())) {
                                jsonMadre.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonMadre.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            }
                        }
                    }

                    if (!tieneClaseDoc && r.getClaseDocIdentidadMadre() != null
                            && r.getClaseDocIdentidadMadre().getDescripcion() != null && !r.getClaseDocIdentidadMadre().getDescripcion().isEmpty()) {
                        jsonMadre.append("{\"v\":\"").append(r.getClaseDocIdentidadMadre().getClaseDoc().trim()).append("\",");
                        jsonMadre.append("\"t\":\"").append(r.getClaseDocIdentidadMadre().getDescripcion().trim()).append("\"}");
                    }

                    if (jsonMadre.substring(jsonMadre.length() - 1).equals(",")) {
                        jsonMadre = new StringBuilder(jsonMadre.substring(0, jsonMadre.length() - 1));
                    }

                    jsonMadre.append("]}");

                    //Testigo 1
                    jsonTestigo1.append(this.CAMPO_CLASE_DOC_TESTIGO1).append("\",\"dt\":[");
                    tieneClaseDoc = false;

                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadTestigo1())) {
                            tieneClaseDoc = true;
                        }

                        if (tipoDoc.getImplicado().getCodImplicados().trim().equals(testigo1)) {
                            if (tipoDoc.getAplica()) {
                                jsonTestigo1.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonTestigo1.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            } else if ((sesion.getAttribute("hTestigosRRCN") == null || sesion.getAttribute("hTestigosRRCN").toString().isEmpty())
                                    && tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadTestigo1())) {
                                jsonTestigo1.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonTestigo1.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            }
                        }
                    }

                    if (!tieneClaseDoc && r.getClaseDocIdentidadTestigo1() != null
                            && r.getClaseDocIdentidadTestigo1().getDescripcion() != null && !r.getClaseDocIdentidadTestigo1().getDescripcion().isEmpty()) {
                        jsonTestigo1.append("{\"v\":\"").append(r.getClaseDocIdentidadTestigo1().getClaseDoc().trim()).append("\",");
                        jsonTestigo1.append("\"t\":\"").append(r.getClaseDocIdentidadTestigo1().getDescripcion().trim()).append("\"}");
                    }

                    if (jsonTestigo1.substring(jsonTestigo1.length() - 1).equals(",")) {
                        jsonTestigo1 = new StringBuilder(jsonTestigo1.substring(0, jsonTestigo1.length() - 1));
                    }

                    jsonTestigo1.append("]}");

                    //Testigo 2
                    jsonTestigo2.append(this.CAMPO_CLASE_DOC_TESTIGO2).append("\",\"dt\":[");
                    tieneClaseDoc = false;

                    for (int i = 0; i < documentos.size(); i++) {
                        tipoDoc = documentos.get(i);

                        if (tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadTestigo2())) {
                            tieneClaseDoc = true;
                        }

                        if (tipoDoc.getImplicado().getCodImplicados().trim().equals(testigo2)) {
                            if (tipoDoc.getAplica()) {
                                jsonTestigo2.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonTestigo2.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            } else if ((sesion.getAttribute("hTestigosRRCN") == null || sesion.getAttribute("hTestigosRRCN").toString().isEmpty())
                                    && tipoDoc.getTipoDoc().equals(r.getClaseDocIdentidadTestigo2())) {
                                jsonTestigo2.append("{\"v\":\"").append(tipoDoc.getTipoDoc().getClaseDoc().trim()).append("\",");
                                jsonTestigo2.append("\"t\":\"").append(tipoDoc.getTipoDoc().getDescripcion().trim()).append("\"},");
                            }
                        }
                    }

                    if (!tieneClaseDoc && r.getClaseDocIdentidadTestigo2() != null
                            && r.getClaseDocIdentidadTestigo2().getDescripcion() != null && !r.getClaseDocIdentidadTestigo2().getDescripcion().isEmpty()) {
                        jsonTestigo2.append("{\"v\":\"").append(r.getClaseDocIdentidadTestigo2().getClaseDoc().trim()).append("\",");
                        jsonTestigo2.append("\"t\":\"").append(r.getClaseDocIdentidadTestigo2().getDescripcion().trim()).append("\"}");
                    }

                    if (jsonTestigo2.substring(jsonTestigo2.length() - 1).equals(",")) {
                        jsonTestigo2 = new StringBuilder(jsonTestigo2.substring(0, jsonTestigo2.length() - 1));
                    }

                    jsonTestigo2.append("]}");

                    json.append("{\"clasedoc\":[");
                    json.append(jsonDeclarante).append(",");
                    json.append(jsonPadre).append(",");
                    json.append(jsonMadre).append(",");
                    json.append(jsonTestigo1).append(",");
                    json.append(jsonTestigo2);
                    json.append("]}");
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "getClasesDocImplicados", e);
        }

        return json.toString();
    }

    /**
     * <p>
     * Método encargado de buscar el país a partir de su código en la tabla
     * ANI.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return pais correspondiente al código de la tabla Ani
     * @author Leonardo Herrera Rojas 09-04-2015
     */
    public Pais buscarPais(Integer codPais) {
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, codPais);
        return pais;
    }

    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @return Cadena ajustada con ceros a la izquierda
     *
     * Fecha Creación: 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }
    
    /**
     * <p>
     * HU-41 - INICIO
	 * Método encargado de validar la mayoria de edad de una persona</p>
     *
     * @param Date Fecha de nacimiento de la persona a consultar.
     * @return Entero: 1 para mayor de edad y 0 para menor de edad
     * @author Luis Ocampo 14-02-2023
     */
    public Integer ValidarInscritoMayorEdad(Date fchNac) {
        JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
        FormularioValidaciones frm;

        int mayor = 1;

        Date fechaActual = new Date();

        Calendar c = Calendar.getInstance();

        frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                new String[]{"idItem", "dato", "campo"},
                new Integer(0), "V-EDAD", "MAYOR");

        //Se suman los años a la fecha de nacimiento para verificar si el inscrito tiene menos de 18 años.
        c.setTime(fchNac);
        c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

        if (c.getTime().after(fechaActual)) {
            mayor = 0; // Menor de edad
        } else {
            mayor = 1; // Mayor de edad
        }
        return mayor;
    }

    /**
     * <p>
	 * HU-41 - INICIO
     * Método encargado de validar la vigencia (existencia en ANI) de un numero
     * de documento.</p>
     *
     * @param numDoc Numero de documento de la persona a consultar.
     * @param fchNac Fecha de nacimiento de la persona a consultar.
     * @param item Item obtenido para validaciones en la tabla de FormularioValidaciones.
     * @return String cadena de texto con el contenido que va a tener el JSON retornado a reemplazorcn.js
     * @author Luis Ocampo 14-02-2023
     */
    public String validarVigencia(String numDoc, Date fchNac, int item) {
        StringBuilder resultado = new StringBuilder();

        String mensaje = "";

        System.out.println(fchNac);
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);

        NumDocValidations n = new NumDocValidations(this.locale);
        
        try {
            if (fchNac != null) {
                int mayorEdad = ValidarInscritoMayorEdad(fchNac);
				
                if (!numDoc.matches("\\d+")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.implicado"));

                    Object[] argumentosMensaje = {
                        mensajesError.getString("label.declarante")
                    };

                    resultado.append("{\"e\":1,\"msg\":\"").append(formatter.format(argumentosMensaje));
                    resultado.append("\",\"data\":\"\"}");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
                    FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "VAL-DOC", "CC");

                    if (validacion != null) {
                        String nombre1 = "";
                        String nombre2 = "";
                        String apellido1 = "";
                        String apellido2 = "";
                        String particula = this.particulaBase;
                        String vigenciaStr = "";

                        boolean hayError = false;
                        boolean existeDoc = false;

                        String estadoActual;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, numDoc);

                        if (object != null) {
                            if (object instanceof Ani) {
                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existeDoc = true;
                                    vigenciaStr = "1";
                                    estadoActual = ani.getVIGId().toString();

                                    if (validacion.getContenido() != null && !validacion.getContenido().isEmpty()) {
                                        if (validacion.getContenido().contains(",")) {
                                            String[] listaEstados = validacion.getContenido().split(",");

                                            for (String str : listaEstados) {
                                                if (str.trim().equals(estadoActual)) {
                                                    tieneEstado = true;
                                                }
                                            }
                                        } else if (validacion.getContenido().equals(estadoActual)) {
                                            tieneEstado = true;
                                        }
                                    } else {
                                        tieneEstado = true;
                                    }

                                    if (tieneEstado) {
                                        nombre1 = ani.getANINombre1();
                                        nombre2 = ani.getANINombre2();
                                        apellido1 = ani.getANIApellido1();
                                        apellido2 = ani.getANIApellido2();
                                        particula = ani.getPARId() != null && !ani.getPARId().toString().isEmpty() ? ani.getPARId().toString() : this.particulaBase;

                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        //ClaseDoc c = daoClase.find(claseDoc);

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.estinvalido"));

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            numDoc,
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso"
                                        };

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            } else if (object instanceof SircTI) {
                                SircTI sircTI = (SircTI) object;
                                boolean edadCorrecta = false;

                                if (sircTI.getNumDocIdentidad() != null) {
                                    existeDoc = true;

                                    if (sircTI.getFechaNacimiento() != null) {
                                        Calendar c = Calendar.getInstance();
                                        c.setTime(sircTI.getFechaNacimiento());

                                        if (validacion.getContenido().matches("\\d+")) {
                                            c.add(Calendar.YEAR, Integer.parseInt(validacion.getContenido()));

                                            if (c.getTime().before(new Date())) {
                                                edadCorrecta = true;
                                            }
                                        }
                                    }

                                    if (edadCorrecta) {
                                        nombre1 = sircTI.getNombre1();
                                        nombre2 = sircTI.getNombre2();
                                        apellido1 = sircTI.getApellido1();
                                        apellido2 = sircTI.getApellido2();
                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        //ClaseDoc c = daoClase.find(claseDoc);

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.edadinvalida"));

                                        Object[] argumentosMensaje = {
                                            numDoc,
                                            validacion.getContenido().trim()
                                        };

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            //ClaseDoc c = daoClase.find(claseDoc);

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.noexiste"));

                            Object[] argumentosMensaje = {
                                //c.getDescripcion().trim(),
                                numDoc
                            };

                            mensaje = formatter.format(argumentosMensaje);
                        }

                        if (hayError) {
                            StringBuilder json = new StringBuilder();
                            json.append("{\"c\":\"mayorEdad\",\"v\":\"").append(mayorEdad).append("\"}");

                            resultado.append("{\"e\":0,\"data\":[");
                            resultado.append(json);
                            resultado.append("],\"msg\":\"\"}");
                        } else {
                            StringBuilder json = new StringBuilder();

                            json.append("{\"c\":\"nombre1Declarante\",\"v\":\"").append(nombre1 != null ? nombre1 : "").append("\"},");
                            json.append("{\"c\":\"nombre2Declarante\",\"v\":\"").append(nombre2 != null ? nombre2 : "").append("\"},");
                            json.append("{\"c\":\"apellido1Declarante\",\"v\":\"").append(apellido1 != null ? apellido1 : "").append("\"},");
                            json.append("{\"c\":\"apellido2Declarante\",\"v\":\"").append(apellido2 != null ? apellido2 : "").append("\"},");
                            json.append("{\"c\":\"particulaDeclarante\",\"v\":\"").append(particula).append("\"},");
                            json.append("{\"c\":\"vigencia\",\"v\":\"").append(vigenciaStr).append("\"},");
                            json.append("{\"c\":\"mayorEdad\",\"v\":\"").append(mayorEdad).append("\"}");

                            resultado.append("{\"e\":0,\"data\":[");
                            resultado.append(json);
                            resultado.append("],\"msg\":\"\"}");
                        }
                    } else {
                        mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
                        resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.clasedoc"));
                        resultado.append("\",\"data\":\"\"}");
                    }
                }

            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoDeclarante", ex);

            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            resultado.append("{\"e\":1,\"msg\":\"").append(mensajesError.getString("error.validar.numdoc"));
            resultado.append(": ").append(ex.getMessage()).append("\",\"data\":\"\"}");
        }

        return resultado.toString();
    }
}
// HU-41 - FIN