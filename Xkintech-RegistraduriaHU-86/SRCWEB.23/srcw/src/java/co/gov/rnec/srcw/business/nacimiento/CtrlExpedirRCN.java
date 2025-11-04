/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.dto.TiposDocRCxDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.ANIRCNVinculacionDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.AniVinculacionDTO;
import co.gov.rnec.srcw.clientesrcw.Adaptador;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceVinculacion;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import co.gov.rnec.srcw.utilities.DateOperations;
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
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.GrupoSangDao;
import co.gov.rnec.srcw.dataaccess.dao.IVniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IVrcnDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoDocRCxDao;
import co.gov.rnec.srcw.dataaccess.dao.VniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcnDao;
import co.gov.rnec.srcw.firmacertificadodigital.CtrlFirmaDigitalRcx;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import co.gov.rnec.srcw.web.rcn.ManagedBeanRcnListas;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Iterator;
import java.util.Objects;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedProperty;
import org.primefaces.context.RequestContext;

/**
 * <p>
 * </p>
 * <p>
 * Fecha de Creación: 13/05/2013 Fecha Modificacion: 18/01/2016 Sergio Andres
 * Reyes Lopez
 * </p>
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se añadio el atributo
 * {@link #CODIGO_PAIS_COLOMBIA CODIGO_PAIS_COLOMBIA}</li>
 * </ul>
 * 2018-03-07<br>
 * José Polo.
 * </p>
 *
 * <p>
 * Modificacion</p>
 *
 * <p>
 * Se añaden los atributos {@link #TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES},
 * {@link #MENSAJES}, {@link #ERROR_GRUPO_SANGUINEO_INVALIDO}, {@link #ERROR_SIN_OFICINA_AUTORIZA}</p>
 *
 * <p>
 * Jose Polo - 2019-02-18</p>
 *
 * <p>
 * Modificacion</p>
 * <ul>
 * <li>Se agrega el metodo
 * {@link #obtenerNombreFuncionarioAutoriza(co.gov.rnec.srcw.model.Oficina)}</li>
 * <li>Se agrega el metodo
 * {@link #validarEdadPadres(java.util.Date, java.util.Date, java.util.Date)}</li>
 * <li>Se agrega el atributo {@link #sexoPadre} con su metodos get y set.</li>
 * <li>Se agrega el atributo {@link #sexoMadre} con su metodos get y set.</li>
 * <li>Se agrega el atributo {@link #fechaNacimientoMadre} con su metodos get y
 * set.</li>
 * <li>Se agrega el atributo {@link #fechaNacimientoPadre} con su metodos get y
 * set.</li>
 * <li>Se agrega la constante
 * {@link #PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO}</li>
 * <li>Se agrega la constante
 * {@link #PARAM_MOSTRAR_BOTON_INTERCAMBIO_APELLIDOS}</li>
 * <li>Se agrega la constante
 * {@link #BOTON_INTERCAMBIO_APELLIDOS_INHABILITADO}</li>
 * <li>Se agrega el metodo {@link #mostrarBotonIntercambiarApellidos()}</li>
 * </ul>
 * <p>
 * Jose Polo - 2019-10-31</p>
 *
 * <p>
 * Modificacion: Cesar David Cañas Gamboa, 2019-10-31</p>
 * <ul>
 * <li>Se agrega la constante {@link #DOCUMENTO_EXTRANJERO}</li>
 * <li>Se agrega la constante {@link #CEDULA_EXTRANJERA}</li>
 * <li>Se agrega la constante {@link #PASAPORTE}</li>
 * </ul>
 * 
 * <p>
 * HU-88
 * Modificacion: Maria Camila Herrera Ramos - 2023/12/20
 * <ul>
 * <li>Se agrega la constante {@link #VIGENCIA_VIGENTE}</li>
 * <li>Se agrega la constante {@link #VIGENCIA_VIGENTE1}</li>
 * <li>Se agrega la constante {@link #VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS}</li>
 * <li>Se agrega la constante {@link #VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA}</li>
 * <li>Se agrega la constante {@link #SIRC_ESTADO_VALIDO}</li>
 * <li>Se agrega la constante {@link #SIRC_ESTADO_ANOMALO_VALIDO}</li>
 * <li>Se agrega la constante {@link #SIRC_ESTADO_REEMPLAZADO_VALIDO}</li>
 * <li>Se agrega la constante {@link #SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO}</li>
 * </ul>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlExpedirRCN {

    /**
     * @return the managedBeanRcnListas
     */
    public ManagedBeanRcnListas getManagedBeanRcnListas() {
        return managedBeanRcnListas;
    }

    /**
     * @param managedBeanRcnListas the managedBeanRcnListas to set
     */
    public void setManagedBeanRcnListas(ManagedBeanRcnListas managedBeanRcnListas) {
        this.managedBeanRcnListas = managedBeanRcnListas;
    }

    @ManagedProperty("#{ManagedBeanRcnListas}")
    private ManagedBeanRcnListas managedBeanRcnListas;
    
    
    public static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    public static final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    public static final String DOCUMENTO_EXTRANJERO = PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO");
    public static final String CEDULA_EXTRANJERA = PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA");
    public static final String PASAPORTE = PropertyGetter.getConfigProperty("PASAPORTE");
    //INICIO HU-88
    public static final Integer VIGENCIA_VIGENTE = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE"));
    public static final Integer VIGENCIA_VIGENTE1 = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE1"));
    public static final Integer VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS"));
    public static final Integer VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA"));
    //FIN HU-88
    private static final Logger LOG = Logger.getLogger(CtrlExpedirRCN.class.getName());
    private static final ResourceBundle MENSAJES = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");

    /**
     * Tipo de registro de nacimiento (RCN)
     */
    public static final String TIPO_RCN = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Archivo de idioma.
     */
    private Locale locale;
    
    //INICIO HU-88
    /**
     * Variable que indica si existe un registro Nafs
     * asociado a los datos del inscrito.
     */
    private Boolean nafsExiste;

    /**
     * Variable que indica si existe un registro Rcn
     * asociado a los datos del inscrito.
     */
    private Boolean rcnExiste;
    
    /**
     * Variable que indica si el registro consultado
     * se encuentra NO vigente.
     */
    private Boolean rcnNoVigente;
    //FIN HU-88
    
    /**
     * Oficina que realiza la expedición.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza la expedición.
     */
    private String usuario;

    /**
     * Listado de documentos antecedentes a usar en un RCN.
     */
    private List<TipoDocAntecedente> docAntecedentes;

    /**
     * Codigo que identifica a Colombia
     */
    public final static int CODIGO_PAIS_COLOMBIA = Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA"));
    /**
     * Id del perfil Funcionarios clínicas y hospitales en la tabla
     * {@code SGR_PERFIL}
     */
    public static final String TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    /**
     * Mensaje de error que se mostrara si no existe una oficina que autoriza la
     * creacion del registro civil.
     */
    public static final String ERROR_SIN_OFICINA_AUTORIZA = MENSAJES.getString("error.validar.ofician.autriza");
    /**
     * Mensaje de error que se mostrara si eñ grupo sanguineo llega nulo.
     */
    public static final String ERROR_GRUPO_SANGUINEO_INVALIDO = MENSAJES.getString("error.validar.gruposanguineo.invalido");

    //////////////////CONSTANTES REFACTOR//////////////////////////////////////
    /**
     * Codigo del tipo de documento cedula "CC" tabla {@code tipoDocRCx}
     */
    public static final String COD_TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    /**
     * Codigo del tipo de evento inscripcion "IN" tabla {@code tipoEventowRCx}
     */
    public static final String COD_TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    /**
     * Codigo del tipo de registo civil de nacimiento "RCN" tabla
     * {@code tipoDocRCx}
     */
    public static final String COD_TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    /**
     * Codigo del tipo de implicado de tipo de documento tabla
     * {@code implicados} "EI"
     */
    public static final String COD_IMPLICADO_EL_IMPLICADO = PropertyGetter.getConfigProperty("IMPLICADO_EL_IMPLICADO");
    /**
     * Codigo del tipo de documento sin informacion tabla {@code tipoDocRCx}
     * "SI"
     */
    public static final String COD_TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    /**
     * Codigo de tipo de documento sin testico de la tabla {@code tipoDocRCx}
     * "ST"
     */
    public static final String COD_TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    /**
     * Codigo de tipo de documento tarjeta de identidad de la tabla
     * {@code tipoDocRCx} "TI"
     */
    public static final String COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    /**
     * Idioma base "ES"
     */
    public static final String IDIOMA_BASE = PropertyGetter.getConfigProperty("IDIOMA_BASE");
    /**
     * Codigo del implicado padre de la tabla {@code implicados} "EP"
     */
    public static final String COD_IMPLICADO_EL_PADRE = PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE");
    /**
     * Codigo del implicado madre de la tabla {@code implicados} "LM"
     */
    public static final String COD_IMPLICADO_LA_MADRE = PropertyGetter.getConfigProperty("IMPLICADO_LA_MADRE");
    /**
     * Codigo del implicado denunciante de la tabla {@code implicados} "DE"
     */
    public static final String COD_IMPLICADO_EL_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE");
    /**
     * Codigo del implicado testigo 1 de la tabla {@code implicados} "T1"
     */
    public static final String COD_IMPLICADO_TESTIGO1 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO1");
    /**
     * Codigo del implicado testigo 1 de la tabla {@code implicados} "T2"
     */
    public static final String COD_IMPLICADO_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO2");
    /**
     * Codigo del item de RCN "49"
     */
    public static final int ITEM_RCN = Integer.parseInt(PropertyGetter.getConfigProperty("ITEM_RCN"));
    /**
     * Expresion regular utilizada para validar unicamente caracteres
     */
    public static final String EXPRESION_REGULAR_SIN_NUMEROS = PropertyGetter.getConfigProperty("EXPRESION_REGULAR_SIN_NUMEROS");
    /**
     * id del parametro que contiene la diferencia de edad mínima, en años, que
     * debe haber entre los padres y la persona inscrita en un registro civil de
     * nacimiento.
     */
    private static final int PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO = PropertyGetter.getIntegerProperty("PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO");
    /**
     * id del parametro que indica si debe mostrarse o no el boton de
     * intercambio de apellidos.
     */
    private static final int PARAM_MOSTRAR_BOTON_INTERCAMBIO_APELLIDOS = PropertyGetter.getIntegerProperty("PARAM_MOSTRAR_BOTON_INTERCAMBIO_APELLIDOS");
   
    /** HU-88
      * Longitud de los seriales el sistema SIRC.
      */
     private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
    
    /**
     * Valor que indica que el boton de intercambio de apellidos debe mostrarse
     * siempre (0-inhabilitado)
     */
    private static final String BOTON_INTERCAMBIO_APELLIDOS_INHABILITADO = PropertyGetter.getConfigProperty("BOTON_INTERCAMBIO_APELLIDOS_INHABILITADO");
    /**
     * Contiene la fecha de nacimiento de la madre.
     */
    private Date fechaNacimientoMadre;
    /**
     * Contiene la fecha de nacimiento del padre.
     */
    private Date fechaNacimientoPadre;
    /**
     * Contiene el sexo de la madre.
     */
    private String sexoMadre;
    /**
     * Contiene el sexo del padre.
     */
    private String sexoPadre;
    /**
     * Codigo para el estado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    /**
     * Codigo para el estado Invalido en SRCWEB
     */
    private static final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    /**
     * Codigo para el estado Invalido en SRCWEB
     */
    private static final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");

    //////////////////CONSTANTES REFACTOR//////////////////////////////////////
    /**
     * <p>
     * Inicializa un objeto con un archivo de idioma.</p>
     *
     * @param locale indica el idioma a usar en los mensajes.
     *
     * @param oficina oficina donde se realiza la expedición.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public CtrlExpedirRCN(Locale locale, Oficina oficina, String usuario) {
        this.msgResultado = "";
        this.locale = locale;
        this.docAntecedentes = null;
        this.oficina = oficina;
        this.usuario = usuario;
    }

    public CtrlExpedirRCN() {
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
     * Retorna la lista de documentos antecedentes a usar en un RCN.</p>
     *
     * @return {@link #docAntecedentes};
     */
    public List<TipoDocAntecedente> getDocAntecedentes() {
        return docAntecedentes;
    }

    /**
     * <p>
     * Establece el archivo de idioma a usar.</p>
     *
     * @param locale objeto con el lenguaje a usar en el sistema.
     */
    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    /**
     * <p>
     * Valida la información ingresada del inscrito para verificar si ya existe
     * o no un registro en la base de datos con dicha información.</p>
     *
     * <p>
     * Si ya existe un RCN, construye el mensaje a mostrar al usuario y retorna
     * null.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * 2017-09-21<br>
     * José Polo.
     *
     * </p>
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el if para que solo valide tipo de documento cedula de
     * ciudadania</li>
     * </ul>
     * 2019-10-22<br>
     * Nicolas Rodriguez
     * </p>
     * <p>
     * Modificación:
     * <ul>
     * <li>Se modifica GrupoSangPK en la linea 792, para que el valor por
     * defecto no sea null
     * </ul>
     * 2019-11-18<br>
     * Nicolas Rodriguez
     * </p>
     * <li>Se modifica el departamento para guardar el objeto departamento 
     * ya que antes solo guardaba el id del departamento
     * </ul>
     * 2019-12-12<br>
     * Nicolas Rodriguez
     * </p>
     * 
     * <p>
     * Modificacion: Maria Camila Herrera Ramos - 2023/12/20
     * <ul>
     * <li>Se generan condicionales para que el sistema valide el número de 
     * documento de identidad del inscrito cuando se trata de cédula de 
     * ciudadanía y se unifiquen los mensajes de respuesta en la validación 
     * cuando existe un RCN válido.</li>
     * <li>Se comenta la validación relacionada con el número de dígitos (Que no
     * sea mayor a 1000000000) en la clase de documento de cédula de ciudadanía.</li>
     * </ul>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     * @param item identificador del formulario en el menú.
     * @param reconfirmar indica si la validación es para reconfirmar o no los
     * datos del inscrito.
     * @return si ya existe un RCN en la base de datos retorna null, en caso
     * contrario un objeto Rcn con los datos de identificación del inscrito.
     */
    public boolean existeInscrito(Rcn rcn, int item, Boolean reconfirmar) {
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);
        List<FormularioValidaciones> validaciones;
        JpaGenericController<FormularioValidaciones> daoValidaciones;

        boolean existeRcn = false;
        boolean porClaseDoc = false;

        if (rcn.getClaseDocIdentidadInscrito() != null
                && rcn.getClaseDocIdentidadInscrito().getClaseDoc() != null && !rcn.getClaseDocIdentidadInscrito().getClaseDoc().isEmpty()
                && rcn.getNumeroDocIdentidadInscrito() != null && !rcn.getNumeroDocIdentidadInscrito().isEmpty() && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals("CC")
                && (rcn.getPrimerNombreInscrito() == null || rcn.getPrimerNombreInscrito().isEmpty())) {
            porClaseDoc = true;
            NumDocValidations n = new NumDocValidations(this.locale);

            String idDoc = rcn.getNumeroDocIdentidadInscrito();

            if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                if (!n.validarNumDocClase(rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(), rcn.getNumeroDocIdentidadInscrito())) {
                    this.setMsgResultado(n.getMsgResultado());
                    return true;
                }

                rcn.setNumeroDocIdentidadInscrito(new BigInteger(rcn.getNumeroDocIdentidadInscrito()).toString());

                idDoc = n.completarNumDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(), rcn.getNumeroDocIdentidadInscrito());
            }

            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            validaciones = daoValidaciones.findQuery("FormularioValidaciones.findByFormularioDato",
                    new String[]{"idItem", "dato"},
                    item, "VL-I");

            String strEstados = "";

            if (validaciones != null && !validaciones.isEmpty()) {
                for (FormularioValidaciones fE : validaciones) {
                    if (fE.getCampo().toUpperCase().equals("SIRCRCN") && fE.getContenido() != null) {
                        strEstados += (!strEstados.isEmpty() ? "," : "") + fE.getContenido();
                    }
                }
            }
            
            // INICIO HU-88         
            // Se valida si existen datos en ANI para el inscrito, de acuerdo a su numero de documento
            JpaGenericController<Ani> daoDatosAni = new JpaGenericController<Ani>(Ani.class);
            //consulta
            Ani datosAni = daoDatosAni.find(Long.parseLong(rcn.getNumeroDocIdentidadInscrito()));
            AniVinculacionDTO dto = null;
            dto = new AniVinculacionDTO();
            rcnNoVigente = false;
            rcnExiste = false;
            nafsExiste = false;
                   
            if (datosAni!=null){
                
                JpaGenericController<Vigencia> daoVigencia = new JpaGenericController<>(Vigencia.class);
                        Vigencia datosVigencia = daoVigencia.find("Vigencia.findByVIGId",
                        new String[]{"vIGId"},
                        datosAni.getVIGId());
                        
                //Se valida que el documento del inscrito se encuentre vigente en ANI (0,1,12,14)
                if(datosAni.getVIGId()== VIGENCIA_VIGENTE
                    || datosAni.getVIGId()==VIGENCIA_VIGENTE1
                    || datosAni.getVIGId()==VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS
                    || datosAni.getVIGId()==VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA){
                    
                    JpaGenericController<Ani> daoAni;
                    Ani ani;
                    daoAni = new JpaGenericController<>(Ani.class);
                    ani = daoAni.findKey(datosAni.getANINuip());
                    dto.setAni(ani);

                    try{
                    // Se llama el método que contiene la implementación de las validaciones
                    usuario = rcn.getUsuario();
                    oficina = rcn.getCodOficina();
                    String resultadoConsulta = validarVinculacionRcn(dto);
                    
                    if(resultadoConsulta!= null){
                        //return true;
                    }
                        
                    } catch (WebServiceInvocationException ex) {
                        Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }else{
                    //Mensaje de alerta(HU88-C1)
                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.nuipnovigente"));
                        Object[] argumentosMensaje = {
                          rcn.getClaseDocIdentidadInscrito().getDescripcion() != null && !rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty()
                          ? rcn.getClaseDocIdentidadInscrito().getDescripcion().trim() : rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(),
                          rcn.getNumeroDocIdentidadInscrito().trim(),
                          datosVigencia.getVIGDescr()};
                        setMsgResultado(formatter.format(argumentosMensaje));
                        rcnNoVigente = true;
                        return true;
                }
            }
            //FIN HU-88
            
            // Se valida si existe un registro para el inscrito en sircRCN
            SircRCNNuip sircRcnNuip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                SircGenericController<SircRCNNuip> dao
                        = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

                Map<String, Object> map = new HashMap<String, Object>();
                map.put("clase", rcn.getClaseDocIdentidadInscrito().getClaseDoc());
                map.put("docId", idDoc);
                map.put("estado", Arrays.asList(strEstados.split(",")));

                try {
                    sircRcnNuip = dao.find("SircRCNNuip.findByClaseNuipNumericoEstado", map);
                } catch (Exception ex) {
                    sircRcnNuip = null;
                }

            } else {
                List<String> estados = Adaptador.adaptaListaEstadosSrcw(Arrays.asList(strEstados.split(",")));
                try {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(rcn.getClaseDocIdentidadInscrito().getClaseDoc(),
                            idDoc, estados);

                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        sircRcnNuip = sircRCNNuipList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            //INICIO HU-88
            if (sircRcnNuip != null && datosAni!= null) {
                String nombre = datosAni.getANINombre1()!= null ? datosAni.getANINombre1().trim():"";
                String nombre2 = datosAni.getANINombre2()!= null ? datosAni.getANINombre2().trim():"";
                String apellido = datosAni.getANIApellido1()!= null ? datosAni.getANIApellido1().trim():"";
                String apellido2 = datosAni.getANIApellido2()!= null ? datosAni.getANIApellido2().trim():"";
                
                if(sircRcnNuip.getNombre1().trim().equalsIgnoreCase(nombre)
                    && sircRcnNuip.getNombre2().trim().equalsIgnoreCase(nombre2)
                    && sircRcnNuip.getApellido1().trim().equalsIgnoreCase(apellido)
                    && sircRcnNuip.getApellido2().trim().equalsIgnoreCase(apellido2)){
                existeRcn = true;
                }
            }
            
//                if (existeRcn) {
//                    Oficina oficina = null;
//
//                    if (sircRcnNuip.getCodOficina() != null) {
//                        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
//                        oficina = daoOficina.find(sircRcnNuip.getCodOficina());
//                    }
//
////                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.existercn"));
//                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
//
//                    Object[] argumentosMensaje = {
//                        sircRcnNuip.getNUIPNumerico().trim(),
//                        sircRcnNuip.getNombre1().trim() + (sircRcnNuip.getNombre2() != null ? " " + sircRcnNuip.getNombre2().trim() : ""),
//                        sircRcnNuip.getApellido1().trim() + (sircRcnNuip.getApellido2() != null ? " " + sircRcnNuip.getApellido2().trim() : ""),
//                        sircRcnNuip.getSerial() != null ? sircRcnNuip.getSerial().trim() : "",
//                        sircRcnNuip.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(sircRcnNuip.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
//                        oficina != null ? oficina.getDescripcion() : sircRcnNuip.getCodOficina().trim()
//                    };
//
//                    setMsgResultado(formatter.format(argumentosMensaje));
//                    return true;
//                }
//            }

            // Si no existe un registro para el inscrito en sircRCN, se valida si existe en RCN
//            if (!existeRcn) {
//                strEstados = "";
//
//                if (validaciones != null && !validaciones.isEmpty()) {
//                    for (FormularioValidaciones fE : validaciones) {
//                        if (fE.getCampo().toUpperCase().equals("RCN") && fE.getContenido() != null) {
//                            strEstados += (!strEstados.isEmpty() ? "," : "") + fE.getContenido();
//                        }
//                    }
//                }

//                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
//                ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
//
//                JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
//
//                Rcn registro = daoRcn.find("Rcn.findByClaseDocIdEstado",
//                        new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "estadoProceso"},
//                        claseDoc, idDoc, Arrays.asList(strEstados.split(",")));
//
//                if (registro != null) {
////                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.existercn"));
//                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
//
//                    String numDoc = registro.getNumeroDocIdentidadInscrito();
//
//                    if (registro.getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
//                        numDoc = new BigInteger(numDoc).toString();
//                    }
//
//                    Object[] argumentosMensaje = {
//                        numDoc != null ? numDoc.trim() : "",
//                        registro.getPrimerNombreInscrito().trim() + (registro.getSegundoNombreInscrito() != null ? " " + registro.getSegundoNombreInscrito().trim() : ""),
//                        registro.getPrimerApellidoInscrito().trim() + (registro.getSegundoApellidoInscrito() != null ? " " + registro.getSegundoApellidoInscrito().trim() : ""),
//                        registro.getSerial() != null ? registro.getSerial().trim() : "",
//                        registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
//                        registro.getCodOficina() != null ? registro.getCodOficina().getDescripcion().trim() : ""
//                    };
//
//                    setMsgResultado(formatter.format(argumentosMensaje));
//                    return true;
//                }
//            }

            // Se valida que el número de documento no sea mayor a 1000000000.
//            if (validaciones != null && !validaciones.isEmpty()) {
//                for (FormularioValidaciones fE : validaciones) {
//                    if (fE.getCampo().toUpperCase().equals("DOCID")) {
//                        if (rcn.getNumeroDocIdentidadInscrito().matches("\\d+")
//                                && fE != null && fE.getContenido() != null
//                                && !fE.getContenido().isEmpty() && fE.getContenido().matches("\\d+")) {
//                            if (Long.parseLong(rcn.getNumeroDocIdentidadInscrito()) > Long.parseLong(fE.getContenido())) {
//                                setMsgResultado(mensajesError.getString("exprcn.val.error.idmayormilm"));
//                                return true;
//                            }
//                        }
//
//                        break;
//                    }
//                }
//            }
            //FIN HU-88

            if (!n.validarNumDocClase(rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(), rcn.getNumeroDocIdentidadInscrito())) {
                this.setMsgResultado(n.getMsgResultado());
                return true;
            }

            // Se buscan los datos en ani del inscrito.
            JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
            Ani ani = daoAni.find(Long.parseLong(rcn.getNumeroDocIdentidadInscrito()));

            //Se obtiene la clase del documento.
            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            ClaseDoc claseDoc = daoClaseDoc.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
            
            if (claseDoc != null) {
                rcn.setClaseDocIdentidadInscrito(claseDoc);
            }
                        
            if (ani == null) {
                formatter.applyPattern(mensajesError.getString("exprcn.val.error.inscritonoexiste"));

                Object[] argumentosMensaje = {
                    rcn.getClaseDocIdentidadInscrito().getDescripcion() != null && !rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty()
                    ? rcn.getClaseDocIdentidadInscrito().getDescripcion().trim() : rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(),
                    rcn.getNumeroDocIdentidadInscrito().trim()
                };

                setMsgResultado(formatter.format(argumentosMensaje));

                return true;
            } else {
                boolean noExiste;

                if (validaciones != null && !validaciones.isEmpty()) {
                    for (FormularioValidaciones fE : validaciones) {
                        if (fE.getCampo().toLowerCase().equals("estados")) {
                            noExiste = true;

                            if (fE.getContenido().contains(",")) {
                                for (String str : fE.getContenido().split(",")) {
                                    if (str.equals(ani.getVIGId().toString())) {
                                        noExiste = false;
                                        break;
                                    }
                                }
                            } else if (fE.getContenido().equals(ani.getVIGId().toString())) {
                                noExiste = false;
                            }

                            if (noExiste) {
                                formatter.applyPattern(mensajesError.getString("exprcn.val.error.inscritoestinvalido"));

                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                Object[] argumentosMensaje = {
                                    rcn.getClaseDocIdentidadInscrito().getDescripcion() != null && !rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty()
                                    ? rcn.getClaseDocIdentidadInscrito().getDescripcion().trim() : rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(),
                                    rcn.getNumeroDocIdentidadInscrito().trim(),
                                    ani.getVIGId() != null ? vigencia.getVIGDescr() : "",
                                    fE.getContenido() != null ? " uno valido para el proceso" : ""
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return true;
                            }
                        } else if ((reconfirmar == null
                                || (reconfirmar != null && reconfirmar.booleanValue()))
                                && fE.getCampo().toLowerCase().equals("estados-val")) {
                            noExiste = false;

                            if (fE.getContenido().contains(",")) {
                                for (String str : fE.getContenido().split(",")) {
                                    if (str.equals(ani.getVIGId().toString())) {
                                        noExiste = true;
                                        break;
                                    }
                                }
                            } else if (fE.getContenido().equals(ani.getVIGId().toString())) {
                                noExiste = true;
                            }

                            if (noExiste) {
                                //sesion.setAttribute("reconfirmar", "false");

                                formatter.applyPattern(mensajesError.getString("exprcn.val.error.doccancelado"));

                                Object[] argumentosMensaje = {
                                    rcn.getClaseDocIdentidadInscrito().getDescripcion() != null && !rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty()
                                    ? rcn.getClaseDocIdentidadInscrito().getDescripcion().trim() : rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(),
                                    rcn.getNumeroDocIdentidadInscrito().trim()
                                };
                                if(registroRCNForm){
                                    llenarDatosAni(rcn, ani);
                                    registroRCNForm = false;
                                }

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return true;
                            } else {
                                llenarDatosAni(rcn, ani);

                                porClaseDoc = false;
                            }

                            break;
                        } else if (reconfirmar != null && !reconfirmar.booleanValue()
                                && fE.getCampo().toLowerCase().equals("estados-val")) {
                            rcn.setPrimerNombreInscrito(ani.getANINombre1());
                            rcn.setSegundoNombreInscrito(ani.getANINombre2());
                            rcn.setPrimerApellidoInscrito(ani.getANIApellido1());
                            rcn.setParticulaInscrito(ani.getPARId().toString());
                            rcn.setSegundoApellidoInscrito(ani.getANIApellido2());
                            rcn.setSexo(ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? new Sexo(ani.getANISexo()) : null);
                            rcn.setFechaNacimientoInscrito(ani.getANIFchNacimiento());

                            //lugar nacimiento
                            Pais pais = null;

                            if (ani.getPais() != null) {
                                JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                                pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, ani.getPais().intValue());
                            }

                            rcn.setPaisNacimientoInscrito(pais);
                            Depto depto = null;
                            if (ani.getDepto() != null) {
                                JpaGenericController<Depto> daoDepto = new JpaGenericController<>(Depto.class);
                                depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, ani.getDepto());
                            }
                            rcn.setDeptoNacimientoInscrito(depto);
//                            rcn.setDeptoNacimientoInscrito(ani.getDepto() != null ? new Depto(ani.getDepto()) : null);

                            Mpio mpio = null;

                            if (pais != null && ani.getDepto() != null && ani.getMpio() != null) {
                                String str = String.valueOf(ani.getMpio());
                                String codMpio;

                                while (str.length() < 3) {
                                    str = "0" + str;
                                }

                                if (ani.getDepto() == 0) {
                                    codMpio = ani.getPais().toString() + str;
                                } else {
                                    codMpio = ani.getDepto().toString() + str;
                                }

                                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                                mpio = daoMpio.find("Mpio.findByCodLugar",
                                        new String[]{"pais", "depto", "codMpio"},
                                        rcn.getPaisNacimientoInscrito().getCodPais(),
                                        rcn.getDeptoNacimientoInscrito().getCodDepto(),
                                        Integer.parseInt(codMpio));
                            }

                            rcn.setMpioNacimientoInscrito(mpio);

                            Correg correg = null;

                            if (ani.getPais() != null && ani.getPais().intValue() >= 0
                                    && ani.getDepto() != null && ani.getDepto().intValue() >= 0
                                    && ani.getMpio() != null && ani.getMpio().intValue() >= 0
                                    && ani.getCorreg() != null && ani.getCorreg().shortValue() >= 0) {
                                String codCorreg = String.valueOf(ani.getCorreg());

                                while (codCorreg.length() < 3) {
                                    codCorreg = "0" + codCorreg;
                                }

                                JpaGenericController<Correg> daoCorreg
                                        = new JpaGenericController<Correg>(Correg.class);

                                correg = daoCorreg.find("Correg.findByIdDeptoMpioAni",
                                        new String[]{"depto", "mpio", "codCorregAni"},
                                        rcn.getDeptoNacimientoInscrito().getCodDepto(),
                                        rcn.getMpioNacimientoInscrito().getMpio(),
                                        codCorreg);
                            }

                            rcn.setCorregNacimientoInscrito(correg);

                            //grupo sanguineo
                            GrupoSangPK grupoSangPK = null;

                            if (ani.getGrupoSang() != null || ani.getFactorRh() != null) {
                                grupoSangPK = new GrupoSangPK();
                                grupoSangPK.setGrupoSang(ani.getGrupoSang());
                                grupoSangPK.setFactorRh(ani.getFactorRh() != null ? ani.getFactorRh() : "-1");
                            } else {
                                grupoSangPK = new GrupoSangPK();
                                grupoSangPK.setFactorRh(null);
                                grupoSangPK.setGrupoSang(null);
                            }

                            rcn.setGrupoSang(new GrupoSang(grupoSangPK));

                            porClaseDoc = false;
                        }
                    }
                }
            }

            if (rcn.getParticulaInscrito() != null && !rcn.getParticulaInscrito().isEmpty()) {
                boolean tieneParticula = true;

                if (validaciones == null || validaciones.isEmpty()) {
                    validaciones = daoValidaciones.findQuery("FormularioValidaciones.findByFormularioDato",
                            new String[]{"idItem", "dato"},
                            item, "VL-I");
                }

                if (validaciones != null && !validaciones.isEmpty()) {
                    for (FormularioValidaciones fE : validaciones) {
                        if (fE.getCampo().toUpperCase().equals("particula-sn".toUpperCase())) {
                            if (fE.getContenido().contains(",")) {
                                for (String str : fE.getContenido().split(",")) {
                                    if (str.toUpperCase().equals(rcn.getParticulaInscrito().toUpperCase())) {
                                        tieneParticula = false;
                                        break;
                                    }
                                }
                            } else if (fE.getContenido().toUpperCase().equals(rcn.getParticulaInscrito().toUpperCase())) {
                                tieneParticula = false;
                                break;
                            }
                        }
                    }
                }

                if (tieneParticula) {
                    ParticulaDAO daoParticula = new ParticulaDAO();
                    Particula p = daoParticula.buscarParticula(Integer.parseInt(rcn.getParticulaInscrito()));

                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.particula"));

                    Object[] argumentosMensaje = {
                        rcn.getClaseDocIdentidadInscrito().getDescripcion() != null && !rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty()
                        ? rcn.getClaseDocIdentidadInscrito().getDescripcion().trim() : rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim(),
                        rcn.getNumeroDocIdentidadInscrito().trim(),
                        p.getPARDescr()
                    };

//                    sesion.setAttribute("particulaInscrito", formatter.format(argumentosMensaje));
//                    sesion.setAttribute("pedirParticula", "S");
                } else {
//                    sesion.removeAttribute("particulaInscrito");
//                    sesion.removeAttribute("pedirParticula");
                }
            } else {
//                sesion.removeAttribute("particulaInscrito");
//                sesion.removeAttribute("pedirParticula");
            }

        }

        /**
         * Búsqueda por NAFS
         */
        if (!porClaseDoc) {
            List<String> estadosValidos = null;

            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            validaciones = daoValidaciones.findQuery("FormularioValidaciones.findByFormularioDato",
                    new String[]{"idItem", "dato"},
                    item, "VL-I");

            if (validaciones != null && !validaciones.isEmpty()) {
                for (FormularioValidaciones fE : validaciones) {
                    if (fE.getCampo().toUpperCase().equals("SIRCRCN")) {
                        estadosValidos = Arrays.asList(fE.getContenido().toUpperCase().split(","));
                        break;
                    }
                }
            }

            existeRcn = false;

            // Se valida si existe un registro para el inscrito en sircRCN
            SircRCNNuip sircRcnNuip = null;
            List<SircRCNNuip> rSircRCNNuip = buscarNAFSSIRCRCNNuip(rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                    rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                    rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo()
            );

            if (rSircRCNNuip != null && !rSircRCNNuip.isEmpty() && estadosValidos != null && !estadosValidos.isEmpty()) {
                //INICIO HU-88
                String nombre = rcn.getPrimerNombreInscrito()!= null ? rcn.getPrimerNombreInscrito().trim():"";
                String nombre2 = rcn.getSegundoNombreInscrito()!= null ? rcn.getSegundoNombreInscrito().trim():"";
                String apellido = rcn.getPrimerApellidoInscrito()!= null ? rcn.getPrimerApellidoInscrito().trim():"";
                String apellido2 = rcn.getSegundoApellidoInscrito()!= null ? rcn.getSegundoApellidoInscrito().trim():"";
                
                if(rSircRCNNuip.get(0).getNombre1().trim().equalsIgnoreCase(nombre)
                        && rSircRCNNuip.get(0).getNombre2().trim().equalsIgnoreCase(nombre2)
                        && rSircRCNNuip.get(0).getApellido1().trim().equalsIgnoreCase(apellido)
                        && rSircRCNNuip.get(0).getApellido2().trim().equalsIgnoreCase(apellido2)){
                //FIN HU-88
                for (SircRCNNuip s : rSircRCNNuip) {
                    if (estadosValidos.contains(s.getEstado().toUpperCase())) {
                        existeRcn = true;
                        nafsExiste = true;
                        sircRcnNuip = s;
                        break;
                    }
                }
            }
            }

            if (existeRcn && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
//                sesion.setAttribute("reconfirmar", "false");

                ClaseDoc claseDoc = null;

                if (sircRcnNuip.getClaseDocMadre() != null) {
                    JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    claseDoc = daoClaseDoc.find(sircRcnNuip.getClaseDocMadre());
                }

                Pais pais = null;
                Depto depto = null;
                Mpio mpio = null;
                Correg correg = null;

                Sexo sexo = null;

                if (sircRcnNuip.getPaisNacimiento() != null) {
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    pais = daoPais.find(sircRcnNuip.getPaisNacimiento());

                    if (pais != null && !pais.getTieneDpto()) {
                        sircRcnNuip.setDeptoNacimiento((short) 0);
                    }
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
                                pais,
                                depto,
                                sircRcnNuip.getMpioNacimiento());
                    }
                }

                if (sircRcnNuip.getCorregNacimiento() != null) {
                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);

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
                //INICIO HU-88
                if(nafsExiste){
                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                                 Object[] argumentosMensaje = {
                                   sircRcnNuip.getEstado(),
                                   PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                                   sircRcnNuip.getNombre1().trim()+(sircRcnNuip.getNombre2() != null ? " " + sircRcnNuip.getNombre2().trim() : ""),
                                   sircRcnNuip.getApellido1().trim()+(sircRcnNuip.getApellido2() != null ? " " + sircRcnNuip.getApellido2().trim() : ""),
                                   getSexoDescripcion(sircRcnNuip.getSexo()),
                                   sircRcnNuip.getFechaNacimiento(),
                                   getPais(sircRcnNuip.getPaisNacimiento()).getDescripcion(), 
                                   sircRcnNuip.getClaseDocMadre(), 
                                   sircRcnNuip.getNumDocMadre(),
                                   sircRcnNuip.getPrimerNombreMadre().trim()+(sircRcnNuip.getSegundoNombreMadre()!= null ? " " + sircRcnNuip.getSegundoNombreMadre().trim() : "") + "" +
                                   sircRcnNuip.getPrimerApellidoMadre().trim()+(sircRcnNuip.getSegundoApellidoMadre()!= null ? " " + sircRcnNuip.getSegundoApellidoMadre().trim() : ""),
                                   sircRcnNuip.getClaseDocPadre(),
                                   sircRcnNuip.getNumDocPadre(),
                                   sircRcnNuip.getPrimerNombrePadre().trim()+(sircRcnNuip.getSegundoNombrePadre()!= null ? " " + sircRcnNuip.getSegundoNombrePadre().trim() : "") + "" +
                                   sircRcnNuip.getPrimerApellidoPadre().trim()+(sircRcnNuip.getSegundoApellidoPadre()!= null ? " " + sircRcnNuip.getSegundoApellidoPadre().trim() : "")};
                                   setMsgResultado(formatter.format(argumentosMensaje));
                                   return true;
                    }else{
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

                setMsgResultado(formatter.format(argumentosMensaje));
                return true;
                    }
                //FIN HU-88
            } else {
                // buscarNAFSSIRCRCNNip
                SircRCNNip sircRcnNip = null;
                List<SircRCNNip> rSircRcnNip = buscarNAFSSIRCRCNNip(rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                        rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                        rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo()
                );

                if (rSircRcnNip != null && !rSircRcnNip.isEmpty() && estadosValidos != null && !estadosValidos.isEmpty()) {
                    
                //INICIO HU-88
                    String nombre = rcn.getPrimerNombreInscrito()!= null ? rcn.getPrimerNombreInscrito().trim():"";
                    String nombre2 = rcn.getSegundoNombreInscrito()!= null ? rcn.getSegundoNombreInscrito().trim():"";
                    String apellido = rcn.getPrimerApellidoInscrito()!= null ? rcn.getPrimerApellidoInscrito().trim():"";
                    String apellido2 = rcn.getSegundoApellidoInscrito()!= null ? rcn.getSegundoApellidoInscrito().trim():"";

                    if(rSircRcnNip.get(0).getNombre1().trim().equalsIgnoreCase(nombre)
                            && rSircRcnNip.get(0).getNombre2().trim().equalsIgnoreCase(nombre2)
                            && rSircRcnNip.get(0).getApellido1().trim().equalsIgnoreCase(apellido)
                            && rSircRcnNip.get(0).getApellido2().trim().equalsIgnoreCase(apellido2)){
                    //FIN HU-88
                    
                        for (SircRCNNip s : rSircRcnNip) {
                            if (estadosValidos.contains(s.getEstado().toUpperCase())) {
                                existeRcn = true;
                                nafsExiste = true;
                                sircRcnNip = s;
                                break;
                            }
                        }
                    }
                }
                
                if (existeRcn && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
//                    sesion.setAttribute("reconfirmar", "false");

                    ClaseDoc claseDoc = null;

                    if (sircRcnNip.getClaseDocMadre() != null) {
                        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        claseDoc = daoClaseDoc.find(sircRcnNip.getClaseDocMadre());
                    }

                    Pais pais = null;
                    Depto depto = null;
                    Mpio mpio = null;
                    Correg correg = null;

                    Sexo sexo = null;

                    if (sircRcnNip.getPaisNacimiento() != null) {
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        pais = daoPais.find(sircRcnNip.getPaisNacimiento());

                        if (pais != null && !pais.getTieneDpto()) {
                            sircRcnNip.setDeptoNacimiento((short) 0);
                        }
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
                                    pais,
                                    depto,
                                    sircRcnNip.getMpioNacimiento());
                        }
                    }

                    if (sircRcnNip.getCorregNacimiento() != null) {
                        JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);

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
                    //INICIO HU-88
                    if(nafsExiste){
                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                                 Object[] argumentosMensaje = {
                                   sircRcnNip.getEstado(),
                                   PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                                   sircRcnNip.getNombre1().trim()+(sircRcnNip.getNombre2() != null ? " " + sircRcnNip.getNombre2().trim() : ""),
                                   sircRcnNip.getApellido1().trim()+(sircRcnNip.getApellido2() != null ? " " + sircRcnNip.getApellido2().trim() : ""),
                                   getSexoDescripcion(sircRcnNip.getSexo()),
                                   sircRcnNip.getFechaNacimiento(),
                                   getPais(sircRcnNip.getPaisNacimiento()).getDescripcion(), 
                                   sircRcnNip.getClaseDocMadre(), 
                                   sircRcnNip.getNumDocMadre(),
                                   sircRcnNip.getPrimerNombreMadre().trim()+(sircRcnNip.getSegundoNombreMadre()!= null ? " " + sircRcnNip.getSegundoNombreMadre().trim() : "") + "" +
                                   sircRcnNip.getPrimerApellidoMadre().trim()+(sircRcnNip.getSegundoApellidoMadre()!= null ? " " + sircRcnNip.getSegundoApellidoMadre().trim() : ""),
                                   sircRcnNip.getClaseDocPadre(),
                                   sircRcnNip.getNumDocPadre(),
                                   sircRcnNip.getPrimerNombrePadre().trim()+(sircRcnNip.getSegundoNombrePadre()!= null ? " " + sircRcnNip.getSegundoNombrePadre().trim() : "") + "" +
                                   sircRcnNip.getPrimerApellidoPadre().trim()+(sircRcnNip.getSegundoApellidoPadre()!= null ? " " + sircRcnNip.getSegundoApellidoPadre().trim() : "")};
                                   setMsgResultado(formatter.format(argumentosMensaje));
                                   return true;
                    }else{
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

                    setMsgResultado(formatter.format(argumentosMensaje));
                    return true;
                    }
                    //FIN HU-88
                }
            }

            // Si no existe un registro para el inscrito en sircRCN, se valida si existe en RCN
            if (!existeRcn) {
                existeRcn = false;

                JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

                List<Rcn> registros;
                Rcn registro = null;
                //INICIO HU-78: Observación reportada en la HU-86 como HU-88
                if(rcn.getClaseDocIdentidadInscrito() != null && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                        || rcn.getClaseDocIdentidadInscrito() != null && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))){
                //FIN HU-78
                    try {
                    
                    registros = dao.findQuery("Rcn.findByNAFS",
                            new String[]{"primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "particulaInscrito", "segundoApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                            rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                            rcn.getPrimerApellidoInscrito(), rcn.getParticulaInscrito(), rcn.getSegundoApellidoInscrito(),
                            rcn.getSexo().getCodSexo(), rcn.getFechaNacimientoInscrito());
                } catch (Exception e) {
                    registros = null;
                }
                //INICIO HU-78: Observación reportada en la HU-86 como HU-88
                    if (registros != null && !registros.isEmpty()) {
                        //Validar si el estado del registro es diferente a Interface IRG
                        for (Rcn r : registros) {
                            if ((!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO)) && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                                formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                                Object[] argumentosMensaje = {
                                    r.getEstadoProceso().getDescripcion(),
                                    PropertyGetter.getConfigProperty("nombre.sistema.srcw"),
                                    r.getPrimerNombreInscrito().trim() + (r.getSegundoNombreInscrito() != null ? " " + r.getSegundoNombreInscrito().trim() : ""),
                                    r.getPrimerApellidoInscrito().trim() + (r.getSegundoApellidoInscrito() != null ? " " + r.getSegundoApellidoInscrito().trim() : ""),
                                    r.getSexo().getDescripcion(),
                                    r.getFechaNacimientoInscrito(),
                                    getPais(r.getPaisNacimientoInscrito().getCodPais()).getDescripcion(),
                                    r.getClaseDocIdentidadMadre().getDescripcion(),
                                    r.getNumDocIdentidadMadre(),
                                    r.getPrimerNombreMadre().trim() + (r.getSegundoNombreMadre() != null ? " " + r.getSegundoNombreMadre().trim() : "") + " "
                                    + r.getPrimerApellidoMadre().trim() + (r.getSegundoApellidoMadre() != null ? " " + r.getSegundoApellidoMadre().trim() : ""),
                                    r.getClaseDocIdentidadPadre().getDescripcion(),
                                    r.getNumeroDocIdentidadPadre(),
                                    r.getPrimerNombrePadre().trim() + (r.getSegundoNombrePadre() != null ? " " + r.getSegundoNombrePadre().trim() : "") + " "
                                    + r.getPrimerApellidoPadre().trim() + (r.getSegundoApellidoPadre() != null ? " " + r.getSegundoApellidoPadre().trim() : "")};
                                setMsgResultado(formatter.format(argumentosMensaje));
                                return true;
                            }
                        }
                    }
                }
                //FIN HU-78
                if (existeRcn && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
//                    sesion.setAttribute("reconfirmar", "false");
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

                    setMsgResultado(formatter.format(argumentosMensaje));
                    return true;
                }
            }
        }

        return false;
    }
    
    /**Validacion para el metodo existeInscrito si se esta validando desde registro RCN */
    public boolean registroRCNForm = false;
    
    /**
     * Metodo que rellena los datos del inscrito.
     * 
     * 
     * <p><b>Sergio Portilla</b> - 2020/01/24</p>
     * 
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     * @param ani objeto {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * informacion a rellenar del inscrito.
     */
    private void llenarDatosAni(Rcn rcn, Ani ani){
        rcn.setNumeroDocIdentidadInscrito(String.valueOf(ani.getANINuip()));
        rcn.setPrimerNombreInscrito(ani.getANINombre1());
        rcn.setSegundoNombreInscrito(ani.getANINombre2());
        rcn.setPrimerApellidoInscrito(ani.getANIApellido1());
        rcn.setParticulaInscrito(ani.getPARId() != null ? ani.getPARId().toString() : null);
        rcn.setSegundoApellidoInscrito(ani.getANIApellido2());
        rcn.setSexo(ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? new Sexo(ani.getANISexo()) : null);
        rcn.setFechaNacimientoInscrito(ani.getANIFchNacimiento());

        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
        //lugar nacimiento
        Pais pais = null;

        if (ani.getPais() != null) {
            pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, ani.getPais().intValue());
        }

        rcn.setPaisNacimientoInscrito(pais);
        //rcn.setPrimeraNacionalidadInscrito(pais != null && pais.getTieneDpto() ? pais : daoPais.find("Pais.findByTieneDpto", new String[] {"tieneDpto"}, Boolean.TRUE));
        rcn.setPrimeraNacionalidadInscrito(pais);
        Depto depto = null;
        if (ani.getDepto() != null) {

            depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, ani.getDepto());
        }
        rcn.setDeptoNacimientoInscrito(depto);
//                                rcn.setDeptoNacimientoInscrito(ani.getDepto() != null ? new Depto(ani.getDepto()) : null);

        Mpio mpio = null;

        if (pais != null && ani.getDepto() != null && ani.getMpio() != null) {
            String str = String.valueOf(ani.getMpio());
            String codMpio;

            while (str.length() < 3) {
                str = "0" + str;
            }

            if (ani.getDepto() == 0) {
                codMpio = ani.getPais().toString() + str;
            } else {
                codMpio = ani.getDepto().toString() + str;
            }

            JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
            mpio = daoMpio.find("Mpio.findByCodLugar",
                    new String[]{"pais", "depto", "codMpio"},
                    rcn.getPaisNacimientoInscrito().getCodPais(),
                    rcn.getDeptoNacimientoInscrito().getCodDepto(),
                    Integer.parseInt(codMpio));
        }

        rcn.setMpioNacimientoInscrito(mpio);

        Correg correg = null;

        if (pais != null
                && ani.getDepto() != null && ani.getDepto().intValue() >= 0
                && mpio != null
                && ani.getCorreg() != null && ani.getCorreg().shortValue() >= 0) {
            String codCorreg = String.valueOf(ani.getCorreg());

            while (codCorreg.length() < 3) {
                codCorreg = "0" + codCorreg;
            }

            JpaGenericController<Correg> daoCorreg
                    = new JpaGenericController<Correg>(Correg.class);

            correg = daoCorreg.find("Correg.findByIdDeptoMpioAni",
                    new String[]{"depto", "mpio", "codCorregAni"},
                    rcn.getDeptoNacimientoInscrito().getCodDepto(),
                    rcn.getMpioNacimientoInscrito().getMpio(),
                    codCorreg);
        }

        rcn.setCorregNacimientoInscrito(correg);

        //grupo sanguineo
        GrupoSangPK grupoSangPK = null;

        if (ani.getGrupoSang() != null || ani.getFactorRh() != null) {
            grupoSangPK = new GrupoSangPK();
            grupoSangPK.setGrupoSang(ani.getGrupoSang());
            grupoSangPK.setFactorRh(ani.getFactorRh() != null ? ani.getFactorRh() : "-1");
        }

        rcn.setGrupoSang(new GrupoSang(grupoSangPK));
    }

    /**
     * <p>
     * Valida si la información ingresada del denunciante (solo para persona
     * natural) existe o no en la base de datos.</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del denunciante.
     * @param item identificador del formulario en el menú.
     * @return si los datos del denunciante no existen, se construye el mensaje
     * a mostrar al usuario y se retorna null. Si el denunciante existe se
     * retorna un objeto Rcn con la información encontrada del declarante.
     *
     * Modificado: Incluir la validación por la cal solo se aceptan menores de
     * edad como declarante si es la madre del inscrito
     * @authot: Leonardo Herrera Rojas
     * @fecha: 08-04/2015
     */
    public Rcn existeDenunciante(Rcn rcn, int item) {
        if (rcn.getClaseDocIdentidadDeclarante() != null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc() != null
                && !rcn.getClaseDocIdentidadDeclarante().getClaseDoc().isEmpty()) {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (!n.validarNumDocClase(rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim(), rcn.getNumDocIdentidadDeclarante())) {
                this.setMsgResultado(n.getMsgResultado());
                return null;
            }

            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(locale);
            JpaGenericController<FormularioValidaciones> daoValidaciones;

            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VL-D", rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

            if (validacion != null) {
                try {
                    String estadoActual;
                    boolean existeDoc = false;
                    boolean tieneEstado = false;
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcn.getNumDocIdentidadDeclarante());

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
                                    rcn.setNumDocIdentidadDeclarante(String.valueOf(ani.getANINuip()));
                                    rcn.setPrimerNombreDeclarante(ani.getANINombre1());
                                    rcn.setSegundoNombreDeclarante(ani.getANINombre2());
                                    rcn.setPrimerApellidoDeclarante(ani.getANIApellido1());
                                    rcn.setSegundoApellidoDeclarante(ani.getANIApellido2());
                                    rcn.setParticulaDeclarante(ani.getPARId() != null ? ani.getPARId().toString() : null);
                                } else {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.estinvalido"));

                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcn.getNumDocIdentidadDeclarante().trim(),
                                        vigencia.getVIGDescr(),
                                        " uno valido para el proceso"
                                    };

                                    setMsgResultado(formatter.format(argumentosMensaje));
                                    return null;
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
                                    if ((rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumDocIdentidadMadre())
                                            && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals(rcn.getClaseDocIdentidadMadre().getClaseDoc()))
                                            || (rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumeroDocIdentidadPadre())
                                            && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals(rcn.getClaseDocIdentidadPadre().getClaseDoc()))) {
                                        rcn.setPrimerNombreDeclarante(sircTI.getNombre1());
                                        rcn.setSegundoNombreDeclarante(sircTI.getNombre2());
                                        rcn.setPrimerApellidoDeclarante(sircTI.getApellido1());
                                        rcn.setSegundoApellidoDeclarante(sircTI.getApellido2());
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.menoredad"));

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcn.getNumDocIdentidadDeclarante().trim(),
                                            validacion.getContenido().trim()
                                        };

                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        return null;
                                    }

                                } else {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.edadinvalida"));

                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcn.getNumDocIdentidadDeclarante().trim(),
                                        validacion.getContenido().trim()
                                    };

                                    setMsgResultado(formatter.format(argumentosMensaje));
                                    return null;
                                }
                            }
                        }

                        if (!existeDoc) {
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.noexiste"));

                            Object[] argumentosMensaje = {
                                claseDoc.getDescripcion().trim(),
                                rcn.getNumDocIdentidadDeclarante().trim()
                            };

                            setMsgResultado(formatter.format(argumentosMensaje));
                            return null;
                        }
                    }
                } catch (Exception ex) {
                    Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "existeDenunciante", ex);
                    return null;
                }
            } else {
                return null;
            }
        }

        return rcn;
    }

    /**
     * <p>
     * Valida si la información ingresada de los padres existe o no en la base
     * de datos.</p>
     *
     * Modificado: asignar al registro la primera nacionalidad del padre y la
     * madre cuando la información de éstos se encuentre en la tabla Ani Autor:
     * Leonardo Herrera Rojas Fecha: 09-04-2015
     *
     * <p>
     * Modificación:</p>
     * <p>
     * Se llena el campo segunda nacionalidad de los padres con Colombia cuando
     * la primera nacionalidad es extranjera y los padres existen en ani.</p>
     * <p>
     * Jose Polo - 2018-03-07</p>
     *
     *
     * <p>
     * Modificación:</p>
     * <p>
     * Se añade la captura del sexo y la fecha de nacimiento de los padres.</p>
     * <p>
     * Es enecesario convertir la fecha de nacimiento a java.util.Date que llega
     * en ani ya que jpa almacena un objeto de tipo java.sql.Date.
     * <p>
     * Jose Polo - 2019-10-28</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar de los padres.
     * @param item identificador del formulario en el menú.
     * @param padres
     * @return si los datos de los padres no existen, se construye el mensaje a
     * mostrar al usuario y se retorna null. Si los padres existen se retorna un
     * objeto Rcn con la información encontrada de estos.
     */
    public Rcn existePadres(Rcn rcn, int item, String padres) {
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);
        JpaGenericController<FormularioValidaciones> daoValidaciones;
        FormularioValidaciones validacion;
        NumDocValidations n = new NumDocValidations(this.locale);

        //La madre:
        if ("M".equals(padres)) {
            if (rcn.getNumDocIdentidadMadre() != null && !rcn.getNumDocIdentidadMadre().isEmpty()) {
                String claseDocInterna = "";
                if (rcn.getClaseDocIdentidadMadre() != null) {
                    claseDocInterna = rcn.getClaseDocIdentidadMadre().getClaseDoc().trim();
                }
                if (!n.validarNumDocClase(claseDocInterna, rcn.getNumDocIdentidadMadre())) {
                    this.setMsgResultado(n.getMsgResultado());
                    return null;
                }

                daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        item, "VL-M", rcn.getClaseDocIdentidadMadre().getClaseDoc());

                if (validacion != null) {
                    try {
                        String estadoActual;
                        boolean existeDoc = false;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, rcn.getNumDocIdentidadMadre());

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

                                    //validar el sexo 
                                    boolean sexoValidado = false;
                                    if (ani.getANISexo() != null) {
                                        if (ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO"))) {
                                            sexoValidado = true;
                                        }
                                    }

                                    if (sexoValidado == false) {
                                        setMsgResultado(mensajesError.getString("exprcn.val.error.madre.sexoinvalido"));
                                    }

                                    if (tieneEstado) {
                                        rcn.setNumDocIdentidadMadre(String.valueOf(ani.getANINuip()));
                                        rcn.setPrimerNombreMadre(ani.getANINombre1());
                                        rcn.setSegundoNombreMadre(ani.getANINombre2());
                                        rcn.setPrimerApellidoMadre(ani.getANIApellido1());
                                        rcn.setSegundoApellidoMadre(ani.getANIApellido2());
                                        rcn.setParticulaMadre(ani.getPARId() != null ? ani.getPARId().toString() : null);
                                        sexoMadre = ani.getANISexo();
                                        if (ani.getANIFchNacimiento() != null) {
                                            fechaNacimientoMadre = new Date(ani.getANIFchNacimiento().getTime());
                                        } else {
                                            fechaNacimientoMadre = null;
                                        }

                                        if (ani.getPais() != null) {
                                            Pais pais = buscarPaisAni(Integer.valueOf(ani.getPais().toString()));
                                            rcn.setPrimeraNacionalidadMadre(buscarPaisAni(CODIGO_PAIS_COLOMBIA));
                                            if (ani.getPais() != CODIGO_PAIS_COLOMBIA) {
                                                rcn.setSegundaNacionalidadMadre(pais != null ? pais : null);
                                            } else {
                                                rcn.setSegundaNacionalidadMadre(null);
                                            }
                                        }
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadMadre().getClaseDoc());

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.madre.estinvalido"));

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcn.getNumDocIdentidadMadre().trim(),
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        return null;
                                    }
                                }
                            } else if (object instanceof SircTI) {
                                SircTI sircTI = (SircTI) object;

                                if (sircTI.getNumDocIdentidad() != null) {
                                    existeDoc = true;
                                    rcn.setPrimerNombreMadre(sircTI.getNombre1());
                                    rcn.setSegundoNombreMadre(sircTI.getNombre2());
                                    rcn.setPrimerApellidoMadre(sircTI.getApellido1());
                                    rcn.setSegundoApellidoMadre(sircTI.getApellido2());
                                    sexoMadre = sircTI.getSexo();
                                    fechaNacimientoMadre = new Date(sircTI.getFechaNacimiento().getTime());
                                    if (sircTI.getPaisNacimiento() != null) {
                                        Pais pais = buscarPais(Integer.valueOf(sircTI.getPaisNacimiento().toString()));
                                        rcn.setPrimeraNacionalidadMadre(buscarPaisAni(CODIGO_PAIS_COLOMBIA));
                                        if (sircTI.getPaisNacimiento() != CODIGO_PAIS_COLOMBIA) {
                                            rcn.setSegundaNacionalidadMadre(pais != null ? pais : null);
                                        } else {
                                            rcn.setSegundaNacionalidadMadre(null);
                                        }
                                    }
                                }
                            }

                            if (!existeDoc) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadMadre().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcn.val.error.madre.noexiste"));

                                Object[] argumentosMensaje = {
                                    claseDoc.getDescripcion().trim(),
                                    rcn.getNumDocIdentidadMadre().trim()
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return null;
                            }
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "existePadres - m", ex);
                        return null;
                    }
                }
            }
        } else {
            //El padre:
            if (rcn.getNumeroDocIdentidadPadre() != null && !rcn.getNumeroDocIdentidadPadre().isEmpty()) {
                String claseDocInterna = "";
                if (rcn.getClaseDocIdentidadPadre() != null) {
                    claseDocInterna = rcn.getClaseDocIdentidadPadre().getClaseDoc().trim();
                }
                if (!n.validarNumDocClase(claseDocInterna, rcn.getNumeroDocIdentidadPadre())) {
                    this.setMsgResultado(n.getMsgResultado());
                    return null;
                }

                daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        item, "VL-P", rcn.getClaseDocIdentidadPadre().getClaseDoc());

                if (validacion != null) {
                    try {
                        String estadoActual;
                        boolean existeDoc = false;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, rcn.getNumeroDocIdentidadPadre());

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

                                    //validar el sexo 
                                    boolean sexoValidado = false;
                                    if (ani.getANISexo() != null) {
                                        if (ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO"))) {
                                            sexoValidado = true;
                                        }
                                    }
                                    if (sexoValidado == false) {
                                        setMsgResultado(mensajesError.getString("exprcn.val.error.padre.sexoinvalido"));
                                    }

//                                if (sexoValidado == false) {
//                                    msgResultado = (!msgResultado.isEmpty() ? msgResultado + "\\n" : "")
//                                            + mensajesError.getString("exprcn.val.error.padre.sexoinvalido");
//                                }
                                    if (tieneEstado) {
                                        rcn.setNumeroDocIdentidadPadre(String.valueOf(ani.getANINuip()));
                                        rcn.setPrimerNombrePadre(ani.getANINombre1());
                                        rcn.setSegundoNombrePadre(ani.getANINombre2());
                                        rcn.setPrimerApellidoPadre(ani.getANIApellido1());
                                        rcn.setSegundoApellidoPadre(ani.getANIApellido2());
                                        sexoPadre = ani.getANISexo();
                                        if (ani.getANIFchNacimiento() != null) {
                                            fechaNacimientoPadre = new Date(ani.getANIFchNacimiento().getTime());
                                        } else {
                                            fechaNacimientoPadre = null;
                                        }

                                        if (ani.getPais() != null) {
                                            Pais pais = buscarPaisAni(Integer.valueOf(ani.getPais().toString()));
                                            rcn.setPrimeraNacionalidadPadre(buscarPaisAni(CODIGO_PAIS_COLOMBIA));
                                            if (ani.getPais() != CODIGO_PAIS_COLOMBIA) {
                                                rcn.setSegundaNacionalidadPadre(pais != null ? pais : null);
                                            } else {
                                                rcn.setSegundaNacionalidadPadre(null);
                                            }
                                        }
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadPadre().getClaseDoc());

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.padre.estinvalido"));

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcn.getNumeroDocIdentidadPadre().trim(),
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        return null;
                                    }
                                }
                            } else if (object instanceof SircTI) {
                                SircTI sircTI = (SircTI) object;

                                if (sircTI.getNumDocIdentidad() != null) {
                                    existeDoc = true;
                                    rcn.setPrimerNombrePadre(sircTI.getNombre1());
                                    rcn.setSegundoNombrePadre(sircTI.getNombre2());
                                    rcn.setPrimerApellidoPadre(sircTI.getApellido1());
                                    rcn.setSegundoApellidoPadre(sircTI.getApellido2());
                                    sexoPadre = sircTI.getSexo();
                                    fechaNacimientoPadre = new Date(sircTI.getFechaNacimiento().getTime());
                                    if (sircTI.getPaisNacimiento() != null) {
                                        Pais pais = buscarPais(Integer.valueOf(sircTI.getPaisNacimiento().toString()));
                                        rcn.setPrimeraNacionalidadPadre(buscarPaisAni(CODIGO_PAIS_COLOMBIA));
                                        if (sircTI.getPaisNacimiento() != CODIGO_PAIS_COLOMBIA) {
                                            rcn.setSegundaNacionalidadPadre(pais != null ? pais : null);
                                        } else {
                                            rcn.setSegundaNacionalidadPadre(null);
                                        }
                                    }
                                }
                            }

                            if (!existeDoc) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadPadre().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcn.val.error.padre.noexiste"));

                                Object[] argumentosMensaje = {
                                    claseDoc.getDescripcion().trim(),
                                    rcn.getNumeroDocIdentidadPadre().trim()
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return null;
                            }
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "existePadres - p", ex);
                        return null;
                    }
                }
            }
        }
        return rcn;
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
     * <p>
     * Valida si la información ingresada de los testigos existe o no en la base
     * de datos.</p>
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
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se modifica para validar que los documentos de testigo 1 y testigo 2
     * se validen por separado cuando sean nulos</li>
     * </ul>
     * 28/08/2019<br>
     * Carlos D. Escobar
     * </p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar de los testigos.
     * @param item identificador del formulario en el menú.
     * @return si los datos de los testigos no existen, se construye el mensaje
     * a mostrar al usuario y se retorna null. Si los testigos existen se
     * retorna un objeto Rcn con la información encontrada de estos.
     */
    public Rcn existeTestigos(Rcn rcn, int item) {
        JpaGenericController<FormularioValidaciones> daoValidaciones;
        FormularioValidaciones validacion;
        NumDocValidations n = new NumDocValidations(this.locale);

        if ((rcn.getNumDocIdentidadTestigo1() != null && !rcn.getNumDocIdentidadTestigo1().isEmpty())
                || (rcn.getNumDocIdentidadTestigo2() != null && !rcn.getNumDocIdentidadTestigo2().isEmpty())) {
            boolean existe;
            boolean tieneEstado;
            boolean esMadre;

            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(locale);

            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            //testigo 1
            if (rcn.getClaseDocIdentidadTestigo1() != null && rcn.getNumDocIdentidadTestigo1() != null) {
                if (!n.validarNumDocClase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim(), rcn.getNumDocIdentidadTestigo1())) {
                    this.setMsgResultado(n.getMsgResultado());
                    return null;
                }

                esMadre = false;

                if (rcn.getNumDocIdentidadTestigo1().equals(rcn.getNumDocIdentidadDeclarante())
                        && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(rcn.getClaseDocIdentidadDeclarante().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo1(rcn.getPrimerNombreDeclarante());
                    rcn.setSegundoNombreTestigo1(rcn.getSegundoNombreDeclarante());
                    rcn.setPrimerApellidoTestigo1(rcn.getPrimerApellidoDeclarante());
                    rcn.setSegundoApellidoTestigo1(rcn.getSegundoApellidoDeclarante());
                    rcn.setParticulaTestigo1(rcn.getParticulaDeclarante());
                } else if (rcn.getNumDocIdentidadTestigo1().equals(rcn.getNumDocIdentidadMadre())
                        && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo1(rcn.getPrimerNombreMadre());
                    rcn.setSegundoNombreTestigo1(rcn.getSegundoNombreMadre());
                    rcn.setPrimerApellidoTestigo1(rcn.getPrimerApellidoMadre());
                    rcn.setSegundoApellidoTestigo1(rcn.getSegundoApellidoMadre());
                    rcn.setParticulaTestigo1(rcn.getParticulaMadre());

                    esMadre = true;
                } else if (rcn.getNumDocIdentidadTestigo1().equals(rcn.getNumeroDocIdentidadPadre())
                        && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo1(rcn.getPrimerNombrePadre());
                    rcn.setSegundoNombreTestigo1(rcn.getSegundoNombrePadre());
                    rcn.setPrimerApellidoTestigo1(rcn.getPrimerApellidoPadre());
                    rcn.setSegundoApellidoTestigo1(rcn.getSegundoApellidoPadre());
                } else {
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "VL-T", rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                    if (validacion != null) {
                        try {
                            String metodo = validacion.getMetodo();
                            Class[] types = new Class[]{String.class};
                            Method method = this.getClass().getMethod(metodo, types);

                            Object object = method.invoke(this, rcn.getNumDocIdentidadTestigo1());
                            existe = false;

                            if (object != null && object instanceof Ani) {
                                tieneEstado = false;
                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existe = true;
                                    String[] listaEstados = validacion.getContenido().split(",");

                                    for (String str : listaEstados) {
                                        if (str.trim().equals(ani.getVIGId().toString())) {
                                            tieneEstado = true;
                                        }
                                    }

                                    if (tieneEstado) {
                                        rcn.setNumDocIdentidadTestigo1(String.valueOf(ani.getANINuip()));
                                        rcn.setPrimerNombreTestigo1(ani.getANINombre1());
                                        rcn.setSegundoNombreTestigo1(ani.getANINombre2());
                                        rcn.setPrimerApellidoTestigo1(ani.getANIApellido1());
                                        rcn.setSegundoApellidoTestigo1(ani.getANIApellido2());
                                        rcn.setParticulaTestigo1(ani.getPARId() != null ? ani.getPARId().toString() : null);
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.estinvalido"));

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            1,
                                            claseDoc.getDescripcion().trim(),
                                            rcn.getNumDocIdentidadTestigo1().trim(),
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        return null;
                                    }
                                }

                                if (ani.getANINuip() == null || !existe) {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                                    Object[] argumentosMensaje = {"1",
                                        claseDoc.getDescripcion().trim(),
                                        rcn.getNumDocIdentidadTestigo1().trim()
                                    };

                                    setMsgResultado(formatter.format(argumentosMensaje));
                                    return null;
                                }
                            }
                        } catch (Exception ex) {
                            Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "existeTestigos - t1", ex);
                            return null;
                        }
                    }
                }

                if (!esMadre) {
                    String claseDocTarjeta = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");

                    if (rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(claseDocTarjeta)) {
                        SircTI s = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            SircGenericController<SircTI> dao
                                    = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
                            s = dao.find("SircTI.findByNumDocIdentidad",
                                    new String[]{"numDocIdentidad"}, rcn.getNumDocIdentidadTestigo1());
                        } else {
                            try {
                                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(rcn.getNumDocIdentidadTestigo1());

                                if (sircTIList != null && !sircTIList.isEmpty()) {
                                    if (sircTIList.size() > 1) {
                                        Object[] messageArguments = {"CtrlExpedirRCN.existeTesttigos", rcn.getNumDocIdentidadTestigo1()};
                                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                    }
                                    s = sircTIList.get(0);
                                }
                            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                LOG.log(Level.SEVERE, null, ex);
                            }
                        }

                        if (s == null) {
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                            Object[] argumentosMensaje = {"1",
                                claseDoc.getDescripcion().trim(),
                                rcn.getNumDocIdentidadTestigo1().trim()
                            };

                            setMsgResultado(formatter.format(argumentosMensaje));
                            return null;
                        } else {
                            boolean menorEdad = true;

                            Date fechaN = s.getFechaNacimiento();

                            if (fechaN != null) {
                                Calendar c = Calendar.getInstance();
                                c.setTime(fechaN);
                                c.add(Calendar.YEAR, 18);

                                Date fechaA = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_DD_MM_YYYY, new Date());

                                if (c.getTime().equals(fechaA) || c.getTime().before(fechaA)) {
                                    menorEdad = false;
                                }
                            }

                            if (menorEdad) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcn.error.testigo.mayoredad"));

                                Object[] argumentosMensaje = {"1",
                                    claseDoc.getDescripcion().trim(),
                                    rcn.getNumDocIdentidadTestigo1().trim()
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return null;
                            }
                        }
                    }
                }
            }
            if (rcn.getClaseDocIdentidadTestigo2() != null && rcn.getNumDocIdentidadTestigo2() != null) {
                //testigo 2
                esMadre = false;
                if (!n.validarNumDocClase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim(), rcn.getNumDocIdentidadTestigo2())) {
                    this.setMsgResultado(n.getMsgResultado());
                    return null;
                }

                if (rcn.getNumDocIdentidadTestigo2().equals(rcn.getNumDocIdentidadDeclarante())
                        && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(rcn.getClaseDocIdentidadDeclarante().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo2(rcn.getPrimerNombreDeclarante());
                    rcn.setSegundoNombreTestigo2(rcn.getSegundoNombreDeclarante());
                    rcn.setPrimerApellidoTestigo2(rcn.getPrimerApellidoDeclarante());
                    rcn.setSegundoApellidoTestigo2(rcn.getSegundoApellidoDeclarante());
                    rcn.setParticulaTestigo2(rcn.getParticulaDeclarante());
                } else if (rcn.getNumDocIdentidadTestigo2().equals(rcn.getNumDocIdentidadMadre())
                        && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo2(rcn.getPrimerNombreMadre());
                    rcn.setSegundoNombreTestigo2(rcn.getSegundoNombreMadre());
                    rcn.setPrimerApellidoTestigo2(rcn.getPrimerApellidoMadre());
                    rcn.setSegundoApellidoTestigo2(rcn.getSegundoApellidoMadre());
                    rcn.setParticulaTestigo2(rcn.getParticulaMadre());

                    esMadre = true;
                } else if (rcn.getNumDocIdentidadTestigo2().equals(rcn.getNumeroDocIdentidadPadre())
                        && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                    rcn.setPrimerNombreTestigo2(rcn.getPrimerNombrePadre());
                    rcn.setSegundoNombreTestigo2(rcn.getSegundoNombrePadre());
                    rcn.setPrimerApellidoTestigo2(rcn.getPrimerApellidoPadre());
                    rcn.setSegundoApellidoTestigo2(rcn.getSegundoApellidoPadre());
                } else {
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "VL-T", rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                    if (validacion != null) {
                        try {
                            String metodo = validacion.getMetodo();
                            Class[] types = new Class[]{String.class};
                            Method method = this.getClass().getMethod(metodo, types);

                            Object object = method.invoke(this, rcn.getNumDocIdentidadTestigo2());
                            existe = false;

                            if (object != null && object instanceof Ani) {
                                tieneEstado = false;
                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existe = true;
                                    String[] listaEstados = validacion.getContenido().split(",");

                                    for (String str : listaEstados) {
                                        if (str.trim().equals(ani.getVIGId().toString())) {
                                            tieneEstado = true;
                                        }
                                    }

                                    if (tieneEstado) {
                                        rcn.setNumDocIdentidadTestigo2(String.valueOf(ani.getANINuip()));
                                        rcn.setPrimerNombreTestigo2(ani.getANINombre1());
                                        rcn.setSegundoNombreTestigo2(ani.getANINombre2());
                                        rcn.setPrimerApellidoTestigo2(ani.getANIApellido1());
                                        rcn.setSegundoApellidoTestigo2(ani.getANIApellido2());
                                        rcn.setParticulaTestigo2(ani.getPARId() != null ? ani.getPARId().toString() : null);
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.estinvalido"));

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            2,
                                            claseDoc.getDescripcion().trim(),
                                            rcn.getNumDocIdentidadTestigo2().trim(),
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        return null;
                                    }
                                }

                                if (ani.getANINuip() == null || !existe) {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                                    Object[] argumentosMensaje = {"2",
                                        claseDoc.getDescripcion().trim(),
                                        rcn.getNumDocIdentidadTestigo2().trim()
                                    };

                                    setMsgResultado(formatter.format(argumentosMensaje));
                                    return null;
                                }
                            }
                        } catch (Exception ex) {
                            Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "existeTestigos - t2", ex);
                            return null;
                        }
                    }
                }

                if (!esMadre) {
                    String claseDocTarjeta = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");

                    if (rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(claseDocTarjeta)) {
                        SircTI s = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            SircGenericController<SircTI> dao
                                    = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
                            s = dao.find("SircTI.findByNumDocIdentidad",
                                    new String[]{"numDocIdentidad"}, rcn.getNumDocIdentidadTestigo2());
                        } else {
                            try {
                                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(rcn.getNumDocIdentidadTestigo2());

                                if (sircTIList != null && !sircTIList.isEmpty()) {
                                    if (sircTIList.size() > 1) {
                                        Object[] messageArguments = {"CtrlExpedirRCN.existeTesttigos", rcn.getNumDocIdentidadTestigo2()};
                                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                    }
                                    s = sircTIList.get(0);
                                }
                            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                LOG.log(Level.SEVERE, null, ex);
                            }
                        }
                        if (s == null) {
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.testigo.noexiste"));

                            Object[] argumentosMensaje = {"2",
                                claseDoc.getDescripcion().trim(),
                                rcn.getNumDocIdentidadTestigo2().trim()
                            };

                            setMsgResultado(formatter.format(argumentosMensaje));
                            return null;
                        } else {
                            boolean menorEdad = true;

                            Date fechaN = s.getFechaNacimiento();

                            if (fechaN != null) {
                                Calendar c = Calendar.getInstance();
                                c.setTime(fechaN);
                                c.add(Calendar.YEAR, 18);

                                Date fechaA = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_DD_MM_YYYY, new Date());

                                if (c.getTime().equals(fechaA) || c.getTime().before(fechaA)) {
                                    menorEdad = false;
                                }
                            }

                            if (menorEdad) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcn.error.testigo.mayoredad"));

                                Object[] argumentosMensaje = {"2",
                                    claseDoc.getDescripcion().trim(),
                                    rcn.getNumDocIdentidadTestigo2().trim()
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return null;
                            }
                        }
                    }
                }
            }

            //Se buscan los documentos antecendentes para los testigos.
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "validarDocAntecendente", "SNT");

            if (validacion != null && validacion.getContenido() != null) {
                JpaGenericController<TipoDocAntecedente> daoDocAnt
                        = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);

                docAntecedentes = daoDocAnt.findQuery("TipoDocAntecedente.findByCodigos", new String[]{"codigos"},
                        Arrays.asList(validacion.getContenido().split(",")));

                if (validacion.getContenido().contains(",")) {
                    String[] str = validacion.getContenido().split(",");
                    rcn.setTipoDocAntecedente(new TipoDocAntecedente(str[0]));
                } else {
                    rcn.setTipoDocAntecedente(new TipoDocAntecedente(validacion.getContenido()));
                }
            }
        } else {
            //Se buscan los documentos antecendentes.
            daoValidaciones = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "validarDocAntecendente", "SNT");

            String snt = validacion.getContenido() != null ? validacion.getContenido() : "";

            docAntecedentes = new ArrayList<TipoDocAntecedente>();

            JpaGenericController<TipoAntecedenteRCx> dao = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);

            String[] params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};
            List<TipoAntecedenteRCx> antencedentes = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                    new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")),
                    Boolean.TRUE);

            for (TipoAntecedenteRCx t : antencedentes) {
                if (!t.getTipoDocumentoAntecedente().getCodTipoDocAntecedente().trim().equalsIgnoreCase(snt)) {
                    docAntecedentes.add(t.getTipoDocumentoAntecedente());
                }
            }
        }

        if (rcn.getClaseDocIdentidadInscrito() != null && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
            for (TipoDocAntecedente t : docAntecedentes) {
                if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equalsIgnoreCase(t.getCodTipoDocAntecedente())) {
                    docAntecedentes.remove(t);
                    break;
                }
            }
        }

        return rcn;
    }

    /**
     * <p>
     * Realiza el proceso de validación de los implicados en una expedición de
     * un registro civil de nacimiento.</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     * @param item identificador del formulario en el menú.
     * @param sesion objeto con la información de la sesión del usuario.
     * @param reconfirmar indica si la validación es para reconfirmar o no los
     * datos del inscrito.
     * @return
     */
    public boolean validarImplicadosRCN(Rcn rcn, int item, HttpSession sesion, Boolean reconfirmar) {
        boolean valido = false;

        try {
            //Inscrito
            Rcn registro = null;

//            if (this.existeInscrito(rcn, item, sesion, reconfirmar)) {
            if (this.existeInscrito(rcn, item, reconfirmar)) {

                return valido;
            }
            /*
             rcn.setPrimerApellidoInscrito(registro.getPrimerApellidoInscrito());
             rcn.setSegundoApellidoInscrito(registro.getSegundoApellidoInscrito());
             rcn.setPrimerNombreInscrito(registro.getPrimerNombreInscrito());
             rcn.setSegundoNombreInscrito(registro.getSegundoNombreInscrito());
             rcn.setParticulaInscrito(registro.getParticulaInscrito());
             rcn.setSexo(registro.getSexo());
             rcn.setGrupoSang(registro.getGrupoSang());
             rcn.setPaisNacimientoInscrito(registro.getPaisNacimientoInscrito());
             rcn.setDeptoNacimientoInscrito(registro.getDeptoNacimientoInscrito());
             rcn.setMpioNacimientoInscrito(registro.getMpioNacimientoInscrito());
             rcn.setCorregNacimientoInscrito(registro.getCorregNacimientoInscrito());
             */

            //Padres
            registro = existePadres(rcn, item, "");

            if (registro == null) {
                return false;
            }

            rcn.setPrimerNombreMadre(registro.getPrimerNombreMadre());
            rcn.setSegundoNombreMadre(registro.getSegundoNombreMadre());
            rcn.setPrimerApellidoMadre(registro.getPrimerApellidoMadre());
            rcn.setSegundoApellidoMadre(registro.getSegundoApellidoMadre());
            rcn.setParticulaMadre(registro.getParticulaMadre());

            rcn.setPrimerNombrePadre(registro.getPrimerNombrePadre());
            rcn.setSegundoNombrePadre(registro.getSegundoNombrePadre());
            rcn.setPrimerApellidoPadre(registro.getPrimerApellidoPadre());
            rcn.setSegundoApellidoPadre(registro.getSegundoApellidoPadre());

            // Declarante.
            registro = existeDenunciante(rcn, item);

            if (registro == null) {
                return valido;
            }

            rcn.setPrimerNombreDeclarante(registro.getPrimerNombreDeclarante());
            rcn.setSegundoNombreDeclarante(registro.getSegundoNombreDeclarante());
            rcn.setPrimerApellidoDeclarante(registro.getPrimerApellidoDeclarante());
            rcn.setSegundoApellidoDeclarante(registro.getSegundoApellidoDeclarante());
            rcn.setParticulaDeclarante(registro.getParticulaDeclarante());

            //Testigos
            registro = existeTestigos(rcn, item);

            if (registro == null) {
                return valido;
            }

            rcn.setPrimerNombreTestigo1(registro.getPrimerNombreTestigo1());
            rcn.setSegundoNombreTestigo1(registro.getSegundoNombreTestigo1());
            rcn.setPrimerApellidoTestigo1(registro.getPrimerApellidoTestigo1());
            rcn.setSegundoApellidoTestigo1(registro.getSegundoApellidoTestigo1());
            rcn.setParticulaTestigo1(registro.getParticulaTestigo1());

            rcn.setPrimerNombreTestigo2(registro.getPrimerNombreTestigo2());
            rcn.setSegundoNombreTestigo2(registro.getSegundoNombreTestigo2());
            rcn.setPrimerApellidoTestigo2(registro.getPrimerApellidoTestigo2());
            rcn.setSegundoApellidoTestigo2(registro.getSegundoApellidoTestigo2());
            rcn.setParticulaTestigo2(registro.getParticulaTestigo2());

            JpaGenericController<FormularioValidaciones> dao = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones formVal = dao.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, "VL-NOT", "NOTARIA");

            if (formVal != null && formVal.getContenido() != null && !formVal.getContenido().isEmpty()) {
                Oficina o = (Oficina) sesion.getAttribute("oficina");

                if (o != null && o.getTipoOficina() != null) {
                    if (formVal.getContenido().contains(",")) {
                        for (String str : formVal.getContenido().split(",")) {
                            if (str.toUpperCase().equals(o.getTipoOficina().getTipoOficina())) {
                                rcn.setFuncionarioReconocimiento(o.getFuncionarioResponsable());
                                break;
                            }
                        }
                    } else if (formVal.getContenido().toUpperCase().equals(o.getTipoOficina().getTipoOficina())) {
                        rcn.setFuncionarioReconocimiento(o.getFuncionarioResponsable());
                    }
                }
            }

            valido = true;
        } catch (Exception e) {
            valido = false;
            Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "validarImplicadosRCN", e);
        }

        if (valido) {
            sesion.removeAttribute("reconfirmar");
        }

        return valido;
    }

    /**
     * <p>
     * Realiza el proceso de expedir un registro civil de nacimiento.</p>
     *
     * <p>
     * Realiza la grabación de un registro civil de defunción.</p>
     *
     * <p>
     * Modificacion</p>
     *
     * <p>
     * Se modifica la forma en que se valida el perfil del usuario</p>
     *
     * <p>
     * Jose Polo - 2019-02-18</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con la
     * información a validar del inscrito.
     * @param item identificador del formulario en el menú.
     * @param sesion objeto con la información de la sesión del usuario.
     * @return true si el registro se grabo de forma exitosa, en caso contrario
     * false.
     */
    public boolean grabarRegistroRCN(Rcn rcn, int item, SgrUsuario sgrUsuario) {
        boolean grabado;

        NumDocValidations n = new NumDocValidations(this.locale);
        
        try {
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
                    && rcn.getSexo().getCodSexo() != null && !rcn.getSexo().getCodSexo().isEmpty()) {
                JpaGenericController<Sexo> dao = new JpaGenericController<>(Sexo.class);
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
                    setMsgResultado(ERROR_GRUPO_SANGUINEO_INVALIDO);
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
             * Oficina que Autoriza
             */
            String tipoPerfil;
            //SgrUsuario sgrUsuario = (SgrUsuario) sesion.getAttribute("usuario");
            tipoPerfil = Utilidades.getPerfil(sgrUsuario, String.valueOf(item));

            if (tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
                if (rcn.getCodOficinaAutoriza() == null) {
                    setMsgResultado(ERROR_SIN_OFICINA_AUTORIZA);
                    return false;
                }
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
             * Municipio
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
             * Inconsistencias en nombres. *
             */
            rcn.setInconsistenciaNombresMadre(Boolean.FALSE);
            rcn.setInconsistenciaNombresPadre(Boolean.FALSE);
            rcn.setInconsistenciaNombresDenunciante(Boolean.FALSE);
            rcn.setInconsistenciaNombresTestigo1(Boolean.FALSE);
            rcn.setInconsistenciaNombresTestigo2(Boolean.FALSE);

            Rcn rcnInicial = null;//(Rcn) sesion.getAttribute("expRcnValidado");

            if (rcnInicial != null) {

                /**
                 * Madre
                 */
                if (rcnInicial.getPrimerApellidoMadre() != null && !rcnInicial.getPrimerApellidoMadre().isEmpty()
                        && rcnInicial.getPrimerNombreMadre() != null && !rcnInicial.getPrimerNombreMadre().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoMadre().trim().equals(rcn.getPrimerApellidoMadre())) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() != null && rcn.getSegundoApellidoMadre() == null && !rcnInicial.getSegundoApellidoMadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() == null && rcn.getSegundoApellidoMadre() != null && !rcn.getSegundoApellidoMadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() != null && rcn.getSegundoApellidoMadre() != null
                            && !rcnInicial.getSegundoApellidoMadre().trim().equals(rcn.getSegundoApellidoMadre())) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreMadre().trim().equals(rcn.getPrimerNombreMadre())) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() != null && rcn.getSegundoNombreMadre() == null && !rcnInicial.getSegundoNombreMadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() == null && rcn.getSegundoNombreMadre() != null && !rcn.getSegundoNombreMadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() != null && rcn.getSegundoNombreMadre() != null
                            && !rcnInicial.getSegundoNombreMadre().trim().equals(rcn.getSegundoNombreMadre())) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaMadre() == null && rcn.getParticulaMadre() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaMadre().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaMadre() != null && rcn.getParticulaMadre() == null)
                            || (rcnInicial.getParticulaMadre() != null && rcn.getParticulaMadre() != null && !rcnInicial.getParticulaMadre().equals(rcn.getParticulaMadre()))) {
                        rcn.setInconsistenciaNombresMadre(Boolean.TRUE);
                    }
                }

                /**
                 * Padre
                 */
                if (rcnInicial.getPrimerApellidoPadre() != null && !rcnInicial.getPrimerApellidoPadre().isEmpty()
                        && rcnInicial.getPrimerNombrePadre() != null && !rcnInicial.getPrimerNombrePadre().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoPadre().trim().equals(rcn.getPrimerApellidoPadre())) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() != null && rcn.getSegundoApellidoPadre() == null && !rcnInicial.getSegundoApellidoPadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() == null && rcn.getSegundoApellidoPadre() != null && !rcn.getSegundoApellidoPadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() != null && rcn.getSegundoApellidoPadre() != null
                            && !rcnInicial.getSegundoApellidoPadre().trim().equals(rcn.getSegundoApellidoPadre())) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombrePadre().trim().equals(rcn.getPrimerNombrePadre())) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() != null && rcn.getSegundoNombrePadre() == null && !rcnInicial.getSegundoNombrePadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() == null && rcn.getSegundoNombrePadre() != null && !rcn.getSegundoNombrePadre().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() != null && rcn.getSegundoNombrePadre() != null
                            && !rcnInicial.getSegundoNombrePadre().trim().equals(rcn.getSegundoNombrePadre())) {
                        rcn.setInconsistenciaNombresPadre(Boolean.TRUE);
                    }
                }

                //Declarante
                if (rcnInicial.getPrimerApellidoDeclarante() != null && !rcnInicial.getPrimerApellidoDeclarante().isEmpty()
                        && rcnInicial.getPrimerNombreDeclarante() != null && !rcnInicial.getPrimerNombreDeclarante().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoDeclarante().trim().equals(rcn.getPrimerApellidoDeclarante())) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() != null && rcn.getSegundoApellidoDeclarante() == null && !rcnInicial.getSegundoApellidoDeclarante().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() == null && rcn.getSegundoApellidoDeclarante() != null && !rcn.getSegundoApellidoDeclarante().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() != null && rcn.getSegundoApellidoDeclarante() != null
                            && !rcnInicial.getSegundoApellidoDeclarante().trim().equals(rcn.getSegundoApellidoDeclarante())) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreDeclarante().trim().equals(rcn.getPrimerNombreDeclarante())) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() != null && rcn.getSegundoNombreDeclarante() == null && !rcnInicial.getSegundoNombreDeclarante().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() == null && rcn.getSegundoNombreDeclarante() != null && !rcn.getSegundoNombreDeclarante().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() != null && rcn.getSegundoNombreDeclarante() != null
                            && !rcnInicial.getSegundoNombreDeclarante().trim().equals(rcn.getSegundoNombreDeclarante())) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaDeclarante() == null && rcn.getParticulaDeclarante() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaDeclarante().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaDeclarante() != null && rcn.getParticulaDeclarante() == null)
                            || (rcnInicial.getParticulaDeclarante() != null && rcn.getParticulaDeclarante() != null && !rcnInicial.getParticulaDeclarante().equals(rcn.getParticulaDeclarante()))) {
                        rcn.setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    }
                }

                if (rcnInicial.getPrimerApellidoTestigo1() != null && !rcnInicial.getPrimerApellidoTestigo1().isEmpty()
                        && rcnInicial.getPrimerNombreTestigo1() != null && !rcnInicial.getPrimerNombreTestigo1().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoTestigo1().trim().equals(rcn.getPrimerApellidoTestigo1())) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() != null && rcn.getSegundoApellidoTestigo1() == null && !rcnInicial.getSegundoApellidoTestigo1().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() == null && rcn.getSegundoApellidoTestigo1() != null && !rcn.getSegundoApellidoTestigo1().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() != null && rcn.getSegundoApellidoTestigo1() != null
                            && !rcnInicial.getSegundoApellidoTestigo1().trim().equals(rcn.getSegundoApellidoTestigo1())) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreTestigo1().trim().equals(rcn.getPrimerNombreTestigo1())) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() != null && rcn.getSegundoNombreTestigo1() == null && !rcnInicial.getSegundoNombreTestigo1().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() == null && rcn.getSegundoNombreTestigo1() != null && !rcn.getSegundoNombreTestigo1().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() != null && rcn.getSegundoNombreTestigo1() != null
                            && !rcnInicial.getSegundoNombreTestigo1().trim().equals(rcn.getSegundoNombreTestigo1())) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaTestigo1() == null && rcn.getParticulaTestigo1() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaTestigo1().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaTestigo1() != null && rcn.getParticulaTestigo1() == null)
                            || (rcnInicial.getParticulaTestigo1() != null && rcn.getParticulaTestigo1() != null && !rcnInicial.getParticulaTestigo1().equals(rcn.getParticulaTestigo1()))) {
                        rcn.setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    }
                }

                if (rcnInicial.getPrimerApellidoTestigo2() != null && !rcnInicial.getPrimerApellidoTestigo2().isEmpty()
                        && rcnInicial.getPrimerNombreTestigo2() != null && !rcnInicial.getPrimerNombreTestigo2().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoTestigo2().trim().equals(rcn.getPrimerApellidoTestigo2())) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() != null && rcn.getSegundoApellidoTestigo2() == null && !rcnInicial.getSegundoApellidoTestigo2().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() == null && rcn.getSegundoApellidoTestigo2() != null && !rcn.getSegundoApellidoTestigo2().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() != null && rcn.getSegundoApellidoTestigo2() != null
                            && !rcnInicial.getSegundoApellidoTestigo2().trim().equals(rcn.getSegundoApellidoTestigo2())) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreTestigo2().trim().equals(rcn.getPrimerNombreTestigo2())) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() != null && rcn.getSegundoNombreTestigo2() == null && !rcnInicial.getSegundoNombreTestigo2().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() == null && rcn.getSegundoNombreTestigo2() != null && !rcn.getSegundoNombreTestigo2().trim().isEmpty()) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() != null && rcn.getSegundoNombreTestigo2() != null
                            && !rcnInicial.getSegundoNombreTestigo2().trim().equals(rcn.getSegundoNombreTestigo2())) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaTestigo2() == null && rcn.getParticulaTestigo2() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaTestigo2().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaTestigo2() != null && rcn.getParticulaTestigo2() == null)
                            || (rcnInicial.getParticulaTestigo2() != null && rcn.getParticulaTestigo2() != null && !rcnInicial.getParticulaTestigo2().equals(rcn.getParticulaTestigo2()))) {
                        rcn.setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    }
                }
            }
            /**
             * ****************************************************************************************************************************************
             */

            //Inscrito
            if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumeroDocIdentidadInscrito(n.completarNumDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito()));
            }

            //Padres
            if (rcn.getClaseDocIdentidadMadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadMadre(n.completarNumDoc(rcn.getClaseDocIdentidadMadre().getClaseDoc(), rcn.getNumDocIdentidadMadre()));
            }
            if (rcn.getClaseDocIdentidadPadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumeroDocIdentidadPadre(n.completarNumDoc(rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre()));
            }

            //Denunciante
            if (rcn.getClaseDocIdentidadDeclarante() != null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadDeclarante(n.completarNumDoc(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante()));
            }

            //Testigos
            if (rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadTestigo1(n.completarNumDoc(rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1()));
            }
            if (rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcn.setNumDocIdentidadTestigo2(n.completarNumDoc(rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2()));
            }

            rcn.setFechaYHoraGrabacion(new Date());

            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            if (rcn.getIdRCN() != null) {
                grabado = jpaRcn.edit(rcn, rcn.getIdRCN());
            } else {
                grabado = jpaRcn.create(rcn);
            }

            if (!grabado) {
                setMsgResultado(jpaRcn.getMsgString());
            }
        } catch (Exception e) {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", this.locale);
            setMsgResultado(mensajesError.getString("msg.error.grabacion") + " " + e.getMessage());
            Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "grabarRegistroRCN - " + msgResultado, e);

            grabado = false;
        }
//
//        //Inscrito
//        rcn.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : null,
//                rcn.getNumeroDocIdentidadInscrito()));
//
//        //Padres
//        rcn.setNumDocIdentidadMadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadMadre() != null ? rcn.getClaseDocIdentidadMadre().getClaseDoc() : null,
//                rcn.getNumDocIdentidadMadre()));
//        rcn.setNumeroDocIdentidadPadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : null,
//                rcn.getNumeroDocIdentidadPadre()));
//
//        //Denunciante
//        rcn.setNumDocIdentidadDeclarante(n.restaurarNumDoc(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : null,
//                rcn.getNumDocIdentidadDeclarante()));
//
//        //Testigos
//        rcn.setNumDocIdentidadTestigo1(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc() : null,
//                rcn.getNumDocIdentidadTestigo1()));
//        rcn.setNumDocIdentidadTestigo2(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc() : null,
//                rcn.getNumDocIdentidadTestigo2()));

        return grabado;
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla sircRCNNuip.
     * </p>
     *
     * <p>
     * Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>
     * José Polo - 2017-09-21.</p>
     *
     * @param clase código de la clase del documento de identidad.
     * @param nuip número de registro civil de nacimiento de un ciudadano.
     * @return objeto de la clase
     * {@link co.gov.rnec.srcw.model.SircRCNNuip SircRCNNuip} con la información
     * del registro encontrado, si no encuentra datos en la tabla retorna null.
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String clase, String nuip) {
        SircRCNNuip sircRCNNuip = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> dao
                    = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            Map<String, Object> map = new HashMap<String, Object>();
            map.put("clase", clase);
            map.put("docId", nuip);

            try {
                sircRCNNuip = dao.find("SircRCNNuip.findByClaseNuipNumerico", map);
            } catch (Exception ex) {
                sircRCNNuip = null;
            }

        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(clase, nuip);

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"ReporteDefuncion.buscarDocumentoSircRCNNuip", nuip};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNuip = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNuip == null) {
            sircRCNNuip = new SircRCNNuip();
            sircRCNNuip.setClaseDoc(null);
            sircRCNNuip.setNUIPNumerico(null);
            sircRCNNuip.setNUIPAlfanumerico(null);
        }

        return sircRCNNuip;
    }

    /**
     * <p>
     * Busca en la tabla RCN un registro con la clase de documento y el número
     * de documento indicados.</p>
     *
     * @param clase clase del documento de identidad a buscar.
     * @param numDocIdentidad número del documento de identidad.
     */
    private Rcn buscarDocumentoRCN(ClaseDoc claseDocNacimiento, String numDocNacimiento) {
        JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

        Rcn rcn;

        try {
            rcn = dao.find("Rcn.findByClaseDocId",
                    new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito"},
                    claseDocNacimiento, numDocNacimiento);
        } catch (Exception e) {
            rcn = null;
        }

        return rcn;
    }

    /**
     * <p>
     * Busca un registro en la tabla sircRCNNuip con los nombres de un
     * ciudadano.</p>
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * 2017-09-22<br>
     * José Polo.
     * </p>
     *
     *
     * @param nombre1 primer nombre del inscrito.
     * @param nombre2 segundo nombre del inscrito.
     * @param apellido1 primer apellido del inscrito.
     * @param apellido2 segundo apellido del inscrito.
     * @param fechaNacimiento fecha de nacimiento del inscrito.
     * @param sexo código del sexo del inscrito.
     * @return el registro encontrado.
     */
    private List<SircRCNNuip> buscarNAFSSIRCRCNNuip(String nombre1, String nombre2,
            String apellido1, String apellido2, Date fechaNacimiento,
            String sexo) {
        List<SircRCNNuip> sircRcnNuip = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCNNuip> dao
                    = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            //List<SircRCNNuip> sircRcnNuip = new ArrayList<SircRCNNuip>();
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("nombre1", nombre1);
            map.put("nombre2", nombre2);
            map.put("apellido1", apellido1);
            map.put("apellido2", apellido2);
            map.put("fechaNacimiento", fechaNacimiento);
            map.put("sexo", sexo);

            try {
                sircRcnNuip = dao.findEntity("SircRCNNuip.findByNAFS", map);

                if ((sircRcnNuip == null || sircRcnNuip.isEmpty())
                        && (nombre2.isEmpty() || apellido2.isEmpty())) {
                    String query;

                    if (!nombre2.isEmpty() && !apellido2.isEmpty()) {
                        //Segundo nombre y segundo apellido no estan vacios
                        query = "SircRCNNuip.findByNAFS";
                    } else if (nombre2.isEmpty() && apellido2.isEmpty()) {
                        //Segundo nombre y segundo apellido vacios
                        query = "SircRCNNuip.findByNAFSA2N2Nulo";
                        map.remove("nombre2");
                        map.remove("apellido2");
                    } else if (!nombre2.isEmpty()) {
                        //Segundo apellido vacio
                        query = "SircRCNNuip.findByNAFSA2Nulo";
                        map.remove("apellido2");
                    } else {
                        //Segundo nombre vacio
                        query = "SircRCNNuip.findByNAFSN2Nulo";
                        map.remove("nombre2");
                    }

                    sircRcnNuip = dao.findEntity(query, map);
                }
            } catch (Exception e) {
                sircRcnNuip = null;
                Logger.getLogger(CtrlExpedirRCN.class.getName()).log(Level.SEVERE, "buscarNAFSSIRCRCNNuip", e);
            }

        } else {

            try {
                sircRcnNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(nombre1, nombre2,
                        apellido1, apellido2, fechaNacimiento, sexo);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        return sircRcnNuip;
    }

    /**
     * <p>
     * Busca un registro en la tabla sircRCNNip con los nombres de un
     * ciudadano.</p>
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
     * @param nombre1 primer nombre del inscrito.
     * @param nombre2 segundo nombre del inscrito.
     * @param apellido1 primer apellido del inscrito.
     * @param apellido2 segundo apellido del inscrito.
     * @param fechaNacimiento fecha de nacimiento del inscrito.
     * @param sexo código del sexo del inscrito.
     * @return el registro encontrado.
     */
    private List<SircRCNNip> buscarNAFSSIRCRCNNip(String nombre1, String nombre2,
            String apellido1, String apellido2, Date fechaNacimiento,
            String sexo) {

        List<SircRCNNip> sircRcnNip = new ArrayList<SircRCNNip>();
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> dao
                        = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("nombre1", nombre1);
                map.put("nombre2", nombre2);
                map.put("apellido1", apellido1);
                map.put("apellido2", apellido2);
                map.put("fechaNacimiento", fechaNacimiento);
                map.put("sexo", sexo);

                sircRcnNip = dao.findEntity("SircRCNNip.findByNAFS", map);

                if ((sircRcnNip == null || sircRcnNip.isEmpty())
                        && (nombre2.isEmpty() || apellido2.isEmpty())) {
                    String query;

                    if (!nombre2.isEmpty() && !apellido2.isEmpty()) {
                        //Segundo nombre y segundo apellido no estan vacios
                        query = "SircRCNNip.findByNAFS";
                    } else if (nombre2.isEmpty() && apellido2.isEmpty()) {
                        //Segundo nombre y segundo apellido vacios
                        query = "SircRCNNip.findByNAFSA2N2Nulo";
                        map.remove("nombre2");
                        map.remove("apellido2");
                    } else if (!nombre2.isEmpty()) {
                        //Segundo apellido vacio
                        query = "SircRCNNip.findByNAFSA2Nulo";
                        map.remove("apellido2");
                    } else {
                        //Segundo nombre vacio
                        query = "SircRCNNip.findByNAFSN2Nulo";
                        map.remove("nombre2");
                    }

                    sircRcnNip = dao.findEntity(query, map);
                }
            } else {
                sircRcnNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(nombre1, nombre2,
                        apellido1, apellido2, fechaNacimiento, sexo);
            }
        } catch (Exception e) {
            sircRcnNip = null;
            LOG.log(Level.SEVERE, "buscarNAFSSIRCRCNNip", e);
        }

        return sircRcnNip;
    }

    /**
     * <p>
     * Busca un registro en la tabla RCN con los nombres de un ciudadano y el
     * estado indicado.</p>
     *
     * @param nombre1 primer nombre del inscrito.
     * @param nombre2 segundo nombre del inscrito.
     * @param apellido1 primer apellido del inscrito.
     * @param apellido2 segundo apellido del inscrito.
     * @param fechaNacimiento fecha de nacimiento del inscrito.
     * @param sexo código del sexo del inscrito.
     * @return el registro encontrado.
     */
    private Rcn buscarNAFSRCN(String nombre1, String nombre2,
            String apellido1, String particula, String apellido2, Date fechaNacimiento,
            String sexo) {
        JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

        Rcn rcn;

        try {
            rcn = dao.find("Rcn.findByNAFS",
                    new String[]{"primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "particulaInscrito", "segundoApellidoInscrito", "codSexo", "fechaNacimientoInscrito"},
                    nombre1, nombre2, apellido1, particula, apellido2, sexo, fechaNacimiento);
        } catch (Exception e) {
            rcn = null;
        }

        return rcn;
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla ANI.
     * </p>
     *
     * @param nuip número de identificación de un ciudadano.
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
     * Busca si existe un registro en ani con el nuip en la tabla ANI.
     * </p>
     *
     * <p>
     * Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>
     * José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentidad número de identificación de un ciudadano.
     * @return objeto de la clase {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * información del registro encontrado, si no encuentra datos en la tabla
     * retorna un objeto con aninuip null.
     */
    public SircTI buscaDocumentoSIRCTI(String numDocIdentidad) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> daoSircTI
                    = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
            sircTI = daoSircTI.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentidad);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);

                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"CtrlExpedirRCN.buscaDocumentoSIRCTI", numDocIdentidad};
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

    //------------------------------------------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------
    //----------------------------------REFACTOR------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------
    /**
     *
     * Metodo para consultar el objeto oficina apartir de su codigo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @param codOficina codigo de la oficina a consultar
     * @return {@code Oficina} que conicide con el codigo enviado
     * @throws java.lang.Exception
     */
    public Oficina consultarOficina(String codOficina) throws Exception {
        try {
            JpaGenericController<Oficina> dao = new JpaGenericController<>(Oficina.class);
            Oficina datoOficina = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codOficina);

            if (datoOficina.getTipoOficina() == null) {
                Oficina oficina = dao.find(datoOficina.getCodOficina());

                return oficina;
            }
            return datoOficina;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que realiza la consulta de los tipos de documento de un Insctito
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @return Listado de {@code TipoDocRCx}
     * @throws java.lang.Exception
     */
    public List<TipoDocRCx> consultarTipoDocumentoInscrito() throws Exception {
        try {
            TipoDocRCxDao tipoDocDao = new TipoDocRCxDao();
            return tipoDocDao.buscarTipoDocumentoInscritoRCN(COD_TIPO_REGISTRO_NACIMIENTO, COD_IMPLICADO_EL_IMPLICADO, COD_TIPO_EVENTO_INSCRIPCION, true);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que realiza las consultas de las particulas
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @return Listado de {@code Particula}
     * @throws java.lang.Exception
     */
    public List<Particula> consultarParticulas() throws Exception {
        try {
            ParticulaDAO particulaDAO = new ParticulaDAO();
            return particulaDAO.buscarParticulas();
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de Sexos
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @return Listado de {@code Sexo}
     * @throws java.lang.Exception
     */
    public List<Sexo> consultarGenero() throws Exception {
        List<Sexo> lista = null;
        JpaGenericController<Sexo> dao;
        Iterator itr;
        Sexo s;
        
        try {
            dao = new JpaGenericController<>(Sexo.class, JpaGenericController.SRCW);
            lista = dao.findEntities();
            
            itr = lista.iterator();
            while (itr.hasNext()){
                s = (Sexo)itr.next();
                
                if (!s.getEstado()) {
                    itr.remove();
                }
            }
            
            return lista;
        } catch (Exception ex) {
            throw new Exception(ex);
        } finally {
            dao = null;
            itr = null;
            s = null;
        }
    }

    /**
     * Metodo que consulta todos los paises
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @return
     * @throws java.lang.Exception
     */
    public List<Pais> consultarPaises() throws Exception {
        try {
            JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
            return dao.findQuery("Pais.findAll", null);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de departamentos de un Pais
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @param pais Objeto {@code Pais} a consultarle los departamentos
     * @return Listado de {@code Depto}
     * @throws java.lang.Exception
     */
    public List<Depto> consultarDepartamento(Pais pais) throws Exception {
        try {
            JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
            List<Depto> dptos = null;

            if (pais != null) {
                if (pais.getTieneDpto()) {
                    dptos = dao.findQuery("Depto.findByColombia", null);
                } else {
                    dptos = dao.findQuery("Depto.findByExterior", null);
                }
            }
            return dptos;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo para consultar un departamento por su codigo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param codDepto Codigo del departamento a consultar
     * @return {@code Depto} asociado al codigo enviado
     * @throws Exception
     */
    public Depto consultarDeptoPorCodigo(Short codDepto) throws Exception {
        try {
            JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
            HashMap<String, Object> mapCodigoDepto = new HashMap<>();
            mapCodigoDepto.put("codDepto", codDepto);
            return dao.find("Depto.findByCodDepto", mapCodigoDepto);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de municipios de un departamento
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @param pais Objeto {@code Pais} al que pertenezcan los municipios
     * @param depto Objeto {@code Depto} al que perteneces los departamentos
     * @return Listado de {@code Mpio}
     * @throws java.lang.Exception
     */
    public List<Mpio> consultarListaMunicipios(Pais pais, Depto depto) throws Exception {
        try {
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);

            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("pais", pais);
            tipoDocumentosParam.put("depto", depto);

            return daoMpio.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta un municipio por su codigo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param codMunicipio Codigo del municipio a consultar
     * @return {@code Mpio} asociado al codigo enviado
     * @throws Exception
     */
    public Mpio consultarMunicipiosPorCodigo(Integer codMunicipio) throws Exception {
        try {
            JpaGenericController<Mpio> dao = new JpaGenericController<>(Mpio.class);
            HashMap<String, Object> mapCodigoMunicipio = new HashMap<>();
            mapCodigoMunicipio.put("codMpio", codMunicipio);
            return dao.find("Mpio.findByCodMpio", mapCodigoMunicipio);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de corregimientos de un municipio
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @param depto Objeto {@code Depto} que contiene los corregimientos
     * @param mpio Objeto {@code Mpio} que contiene los corregimientos
     * @return listado de {@code Correg}
     * @throws java.lang.Exception
     */
    public List<Correg> consultarListaCorregimientos(Depto depto, Mpio mpio) throws Exception {
        try {
            JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class);

            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("depto", depto.getCodDepto());
            tipoDocumentosParam.put("mpio", mpio.getMpio());

            return daoCorreg.findEntity("Correg.findByIdDeptoMpio", tipoDocumentosParam);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de factores sanguineos
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return Listado de {@code GrupoSang}
     * @throws java.lang.Exception
     */
    public List<GrupoSang> consultarFactorSanguineo() throws Exception {
        try {
            GrupoSangDao grupoSangDao = new GrupoSangDao();
            return grupoSangDao.consultarFactorRh();
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que consulta el listado de grupos sanguineos
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return Listado de {@code GrupoSang}
     * @throws java.lang.Exception
     */
    public List<GrupoSang> consultarGrupoSanguineo() throws Exception {
        try {
            GrupoSangDao grupoSangDao = new GrupoSangDao();
            return grupoSangDao.consultarGrupoSanguineo();
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo para consultar el listado de tipos de filacion
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return Listado de {@code TipoFiliacion}
     * @throws java.lang.Exception
     */
    public List<TipoFiliacion> consultarTipoFilacion() throws Exception {
        try {
            JpaGenericController<TipoFiliacion> jpaTipoFiliacion = new JpaGenericController<>(TipoFiliacion.class);
            return jpaTipoFiliacion.findQuery("TipoFiliacion.findAll", null);
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo para falidar que el grupo sanguineo enviado tenga una combinacion
     * valida entre grupo y factor sanguineo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 20/08/2019
     *
     * @param valor {@code GrupoSang} con valores de factor y grupo sanguineo
     * @return {@code True} si la combinacion de sangre es valida,{@code False}
     * en caso contrario
     * @throws java.lang.Exception
     */
    public boolean validarSangre(GrupoSang valor) throws Exception {
        try {
            JpaGenericController<GrupoSang> jpaTipoFiliacion = new JpaGenericController<>(GrupoSang.class);
            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("grupoSang", valor.getGrupoSangPK().getGrupoSang());
            List<GrupoSang> a = jpaTipoFiliacion.findEntity("GrupoSang.findByGrupoSang", tipoDocumentosParam);
            for (GrupoSang grupoSang : a) {
                if (Objects.equals(grupoSang.getGrupoSangPK().getFactorRh(), valor.getGrupoSangPK().getFactorRh())) {
                    return true;
                }
            }
            return false;

        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo que realiza la consulta de tipos de documento para cada implicado,
     * ademas de validar permisos para clinicas y hospitales
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param item item de menu
     * @param usuario objeto usuario logueado
     * @return Listado de tipos de documentos en DTO {@code TiposDocRCxDTO}
     * @throws java.lang.Exception
     */
    public List<TiposDocRCxDTO> consultarClaseDocFormulario(String item, SgrUsuario usuario) throws Exception, NumberFormatException {
        List<TipoDocRCx> documentosConsulta;
        List<TiposDocRCxDTO> documentosRetorno;
        TiposDocRCxDTO tipo;
        List<TipoDocRCx> tiposDocumento = new ArrayList<>();

        try {
            String implicado = "";
            documentosRetorno = new ArrayList<>();
            String tipoPerfil;
            tipoPerfil = Utilidades.getPerfil(usuario, item);

            TipoDocRCxDao tipoDocRCxDao = new TipoDocRCxDao();
            if(getManagedBeanRcnListas().getDocumentosConsulta() == null){
                documentosConsulta = tipoDocRCxDao.buscarTipoDocumentoRCN(COD_TIPO_REGISTRO_NACIMIENTO, COD_TIPO_EVENTO_INSCRIPCION, true);
                getManagedBeanRcnListas().setDocumentosConsulta(documentosConsulta);
            }else{
                documentosConsulta = getManagedBeanRcnListas().getDocumentosConsulta();
            }
            
            if (documentosConsulta != null && !documentosConsulta.isEmpty()) {
                implicado = documentosConsulta.get(0).getImplicado().getCodImplicados();

                for (TipoDocRCx tipoDocRCx : documentosConsulta) {

                    if (!implicado.equals(tipoDocRCx.getImplicado().getCodImplicados())) {
                        tipo = new TiposDocRCxDTO();
                        tipo.setListadoTiposDoc(tiposDocumento);
                        tipo.setCodImplicado(implicado);
                        documentosRetorno.add(tipo);
                        tiposDocumento = new ArrayList<>();
                        implicado = tipoDocRCx.getImplicado().getCodImplicados();
                    }
                    if (tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
                        if (implicado.equals(COD_IMPLICADO_EL_IMPLICADO) && tipoDocRCx.getTipoDoc().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                            tiposDocumento.add(tipoDocRCx);
                        } else if (!implicado.equals(COD_IMPLICADO_EL_IMPLICADO)) {
                            tiposDocumento.add(tipoDocRCx);
                        }
                    } else {
                        tiposDocumento.add(tipoDocRCx);
                    }
                }

            }
            tipo = new TiposDocRCxDTO();
            tipo.setListadoTiposDoc(tiposDocumento);
            tipo.setCodImplicado(implicado);
            documentosRetorno.add(tipo);

            return documentosRetorno;
        } catch (NumberFormatException e) {
            throw new NumberFormatException(e.getMessage());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Metodo para consultar el listado de declarantes juridicos
     * <p>
     * 27/08/2019
     * <p>
     * Carlos D. Escobar
     *
     * @return listado de tipos declatantes
     * @throws java.lang.Exception
     */
    public List<TipoDeclaranteJuridicoRCx> consultarDeclarantesJuridicos() throws Exception {
        try {
            JpaGenericController<TipoDeclaranteJuridicoRCx> daoDeclarantes;
            daoDeclarantes = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class, JpaGenericController.SRCW);

            List<TipoDeclaranteJuridicoRCx> declarantes;
            declarantes = daoDeclarantes.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", new String[]{"tipoRC", "tipoEventoRCx"},
                    COD_TIPO_REGISTRO_NACIMIENTO, COD_TIPO_EVENTO_INSCRIPCION);
            return declarantes;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Metodo para consultar documentos antecedentes
     * <p>
     * 29/08/2019
     * <p>
     * Carlos D. Escobar
     * <p>
     * Modificacion</p>
     * <p>
     * Se modifica el metodo para que ingrese el tTipo de Documento Antecedente testigo.
     * </p>
     * <p>
     * Nicolas Rodriguez - 15-01-2020</p>
     *
     * @return Listado de tipos de documentos antecedentes
     */
    public List<TipoDocAntecedente> consultarDocumentosAntecedente(String tipoAnteDoc) throws Exception {
        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            FormularioValidaciones validacion;
            daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);

            docAntecedentes = new ArrayList<>();

            JpaGenericController<TipoAntecedenteRCx> dao = new JpaGenericController<>(TipoAntecedenteRCx.class);

            String[] params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};
            List<TipoAntecedenteRCx> antencedentes = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    COD_TIPO_REGISTRO_NACIMIENTO,
                    new TipoEventoRCx(COD_TIPO_EVENTO_INSCRIPCION),
                    Boolean.TRUE);

            if (tipoAnteDoc.equals("clinicas")) {
                for (TipoAntecedenteRCx t : antencedentes) {
                        if (!COD_TIPO_DOCUMENTO_CEDULA.equalsIgnoreCase(t.getTipoDocumentoAntecedente().getCodTipoDocAntecedente())
                                && "CN".equals(t.getTipoDocumentoAntecedente().getCodTipoDocAntecedente())) {
                            docAntecedentes.add(t.getTipoDocumentoAntecedente());
                        }
                }
            } else {
                for (TipoAntecedenteRCx t : antencedentes) {
                        if (!COD_TIPO_DOCUMENTO_CEDULA.equalsIgnoreCase(t.getTipoDocumentoAntecedente().getCodTipoDocAntecedente())) {
                            docAntecedentes.add(t.getTipoDocumentoAntecedente());
                        }
                    }
            }
            return docAntecedentes;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    public List<TipoAntecedenteNotaRCx> consultarNotas(String codigoAntecedente) throws Exception {
        try {
            JpaGenericController<TipoAntecedenteNotaRCx> daoDeclarantes;
            daoDeclarantes = new JpaGenericController<>(TipoAntecedenteNotaRCx.class, JpaGenericController.SRCW);

            List<TipoAntecedenteNotaRCx> notas;
            notas = daoDeclarantes.findQuery("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", new String[]{"tipoRC", "tipoEventoRCx", "codTipoDocAntecedente", "aplica"},
                    COD_TIPO_REGISTRO_NACIMIENTO, COD_TIPO_EVENTO_INSCRIPCION, codigoAntecedente, true);
            return notas;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Obtiene el nombre del funcionario que autoriza.
     *
     * <p>
     * Jose Polo 28-10-2019</p>
     *
     * @param oficinaUsuario La oficina a la que pertenece el usuario.
     * @return El nombre del funcionario que autoriza el registro civil de
     * nacimiento.
     */
    public String obtenerNombreFuncionarioAutoriza(Oficina oficinaUsuario) {
        String nombreFuncionarioAutoriza;
        String codOficina = oficinaUsuario.getCodOficinaAutoriza() != null ? oficinaUsuario.getCodOficinaAutoriza() : oficinaUsuario.getCodOficina();
        CtrlFirmaDigitalRcx ctrlFirmaDigitalRcx = new CtrlFirmaDigitalRcx();
        nombreFuncionarioAutoriza = ctrlFirmaDigitalRcx.obtenerNombreFuncionario(codOficina);
        if(nombreFuncionarioAutoriza == null) nombreFuncionarioAutoriza = oficinaUsuario.getFuncionarioResponsable();
    
        return nombreFuncionarioAutoriza != null ? nombreFuncionarioAutoriza : "";
    }

    /**
     * validad que la diferencia de edad entre los padres y el inscrito sea
     * igual o mayor en el valor contenido en la tabla {@code SIRCANI_PARAMETRO}
     *
     * <p>
     * Jose Polo 30-10-2019</p>
     *
     * @param fechaNacimientoMadre La fecha de nacimiento de la madre.
     * @param fechaNacimientoPadre La fecha de nacimiento del padre.
     * @param fechaNacimientoInscrito la fecha de nacimiento del inscrito.
     * @return Un booleano que indica si la diferencia de edad entre lso padres
     * y el inscrito es valida.
     *
     *
     * <p>
     * Nicolas Rodriguez 11-12-2019</p>
     * Se pone +1 en el mes dado que en el caso que el mes sea 1 osea enero,
     * c.get(Calendar.MONTH) toma enero como 0 y no 1
     *
     */
    public boolean validarEdadPadres(Date fechaNacimientoMadre, Date fechaNacimientoPadre, Date fechaNacimientoInscrito) {

        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
        Parametro paramDiferenciaEdadMinima = jpaParametro.find(PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO);

        boolean edadesValidas = true;

        int diferenciaEdadMinima = Integer.valueOf(paramDiferenciaEdadMinima.getValor());

//        System.out.println(fechaNacimientoInscrito.compareTo(fechaNacimientoMadre));
        //LocalDate fchNacimientoInscrito = fechaNacimientoInscrito.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(fechaNacimientoInscrito.getTime());
        int anno = c.get(Calendar.YEAR);
        int mes = c.get(Calendar.MONTH) + 1;
        int dia = c.get(Calendar.DAY_OF_MONTH);
        LocalDate fchNacimientoInscrito = LocalDate.of(anno, mes, dia);

        if (fechaNacimientoMadre != null) {
            LocalDate fchNacimientoMadre = fechaNacimientoMadre.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Period diferencia = Period.between(fchNacimientoMadre, fchNacimientoInscrito);
            int diffDays = diferencia.getYears();
            edadesValidas = diffDays >= diferenciaEdadMinima;
        }

        if (fechaNacimientoPadre != null && edadesValidas) {
            LocalDate fchNacimientoPadre = fechaNacimientoPadre.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Period diferencia = Period.between(fchNacimientoPadre, fchNacimientoInscrito);
            int diffDays = diferencia.getYears();
            edadesValidas = diffDays >= diferenciaEdadMinima;
        }
        return edadesValidas;
    }
    
    /** INICIO HU-88
     * Método implementado para la HU-88:Nuip con RCN en estado inválido
     * Se realizan las siguientes validaciones:
     * <ul>
     * <li>Valida si la cédula presenta vinculación con un RCN.</li>
     * <li>Si la cédula presenta vinculación, y estado diferente a "ESTADO_INVALIDO",
     * se muestra alerta.</li>
     * <li>Si la cédula presenta vinculación, y estado igual a "ESTADO_INVALIDO",
     * se continua normalmente con las validaciones.</li>
     * <li>Si la cédula no está vinculada con un RCN, busca un RCN con los NASF
     * de la cédula.</li>
     * <li>Si no se encuentran registros se continuan con las validaciones.</li>
     * <li>Si se encuentran registros pero ninguno tiene estado
     * valido/anomalo valido/reemplazado valido/anomalo reemplazado valido, 
     * se prepara y retorna mensaje informando de la causa.</li>
     * </ul>
     * <p> Maria Camila Herrera Ramos - 2023/08/20
     * @param dto información de la cédula que se quiere validar.
     * @return String.
     */
    public String validarVinculacionRcn(AniVinculacionDTO dto) throws WebServiceInvocationException {
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        IVniprcnDao vniprcnDao;
        IVrcnDao vrcnDao;
        List<SircRCNNip> listaSircRCNNip = null;
        List<SircRCNNuip> listaSircRCNNuip = null;
        List<SircRCNNip> listaSircNafsRCNNip = null;
        List<SircRCNNuip> listaSircNafsRCNNuip = null;
        ANIRCNVinculacionDTO dtoVinculado;
        nafsExiste = false;
        rcnExiste = false;
        try {
            vniprcnDao = new VniprcnDao(oficina, usuario);
            vrcnDao = new VrcnDao(oficina, usuario);

            dtoVinculado = ConsultarWebServiceVinculacion.consultarVinculacionNuip(dto.getAni().getANINuip());

            // Se valida si existe un RCN vinculado a la Cédula de ciudadanía del inscrito.
            //Debe tener datos de serial y fecha de inscripción al consultar la cédula.
            if (dtoVinculado != null
                    && dtoVinculado.getSerial() != null && !dtoVinculado.getSerial().trim().isEmpty()
                    && dtoVinculado.getFechaInscripcion() != null) {

                //Consulta web service CONSULTA_VNIPRCN
                listaSircRCNNip = vniprcnDao.validarRegistroExpedidoPorConsultaSeriales(
                        Utilidades.lpad(dtoVinculado.getSerial(), LONGITUD_SERIAL_SIRC, "0"), dtoVinculado.getFechaInscripcion(), null
                );
                //Consulta web service CONSULTA_VRCN
                listaSircRCNNuip = vrcnDao.validarRegistroExpedidoPorConsultaSeriales(
                        Utilidades.lpad(dtoVinculado.getSerial(), LONGITUD_SERIAL_SIRC, "0"), dtoVinculado.getFechaInscripcion(), null
                );
                if (listaSircRCNNip != null || listaSircRCNNuip != null) {
                    if (listaSircRCNNip != null && dto.getAni() != null) {
                        String nombre = dto.getAni().getANINombre1() != null ? dto.getAni().getANINombre1().trim() : "";
                        String nombre2 = dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().trim() : "";
                        String apellido = dto.getAni().getANIApellido1() != null ? dto.getAni().getANIApellido1().trim() : "";
                        String apellido2 = dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().trim() : "";
                        if (listaSircRCNNip.get(0).getNombre1().trim().equalsIgnoreCase(nombre)
                                && listaSircRCNNip.get(0).getNombre2().trim().equalsIgnoreCase(nombre2)
                                && listaSircRCNNip.get(0).getApellido1().trim().equalsIgnoreCase(apellido)
                                && listaSircRCNNip.get(0).getApellido2().trim().equalsIgnoreCase(apellido2)) {
                            if ((listaSircRCNNip.get(0).getEstado() != null) || (!listaSircRCNNip.get(0).getEstado().isEmpty())) {
                                if (listaSircRCNNip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_VALIDO)
                                        || listaSircRCNNip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_VALIDO)
                                        || listaSircRCNNip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                                        || listaSircRCNNip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)) {
                                    //Mensaje de alerta(HU88-C2)
                                    formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                                    Object[] argumentosMensaje = {
                                        listaSircRCNNip.get(0).getEstado(),
                                        PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                                        listaSircRCNNip.get(0).getNombre1().trim() + (listaSircRCNNip.get(0).getNombre2() != null ? " " + listaSircRCNNip.get(0).getNombre2().trim() : ""),
                                        listaSircRCNNip.get(0).getApellido1().trim() + (listaSircRCNNip.get(0).getApellido2() != null ? " " + listaSircRCNNip.get(0).getApellido2().trim() : ""),
                                        getSexoDescripcion(listaSircRCNNip.get(0).getSexo()),
                                        listaSircRCNNip.get(0).getFechaNacimiento(),
                                        getPais(listaSircRCNNip.get(0).getPaisNacimiento()).getDescripcion(),
                                        listaSircRCNNip.get(0).getClaseDocMadre(),
                                        listaSircRCNNip.get(0).getNumDocMadre(),
                                        listaSircRCNNip.get(0).getPrimerNombreMadre().trim() + (listaSircRCNNip.get(0).getSegundoNombreMadre() != null ? " " + listaSircRCNNip.get(0).getSegundoNombreMadre().trim() : "") + ""
                                        + listaSircRCNNip.get(0).getPrimerApellidoMadre().trim() + (listaSircRCNNip.get(0).getSegundoApellidoMadre() != null ? " " + listaSircRCNNip.get(0).getSegundoApellidoMadre().trim() : ""),
                                        listaSircRCNNip.get(0).getClaseDocPadre(),
                                        listaSircRCNNip.get(0).getNumDocPadre(),
                                        listaSircRCNNip.get(0).getPrimerNombrePadre().trim() + (listaSircRCNNip.get(0).getSegundoNombrePadre() != null ? " " + listaSircRCNNip.get(0).getSegundoNombrePadre().trim() : "") + ""
                                        + listaSircRCNNip.get(0).getPrimerApellidoPadre().trim() + (listaSircRCNNip.get(0).getSegundoApellidoPadre() != null ? " " + listaSircRCNNip.get(0).getSegundoApellidoPadre().trim() : "")};
                                    setMsgResultado(formatter.format(argumentosMensaje));
                                    rcnExiste = true;
//                                   return msgResultado;
                                }
                            }
                        }
                    } if (listaSircRCNNuip != null) {
                        if (!listaSircRCNNuip.isEmpty()) {
                            if (listaSircRCNNuip.get(0).getEstado() != null && !listaSircRCNNuip.get(0).getEstado().isEmpty() && dto.getAni() != null) {
                                String nombre = dto.getAni().getANINombre1() != null ? dto.getAni().getANINombre1().trim() : "";
                                String nombre2 = dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().trim() : "";
                                String apellido = dto.getAni().getANIApellido1() != null ? dto.getAni().getANIApellido1().trim() : "";
                                String apellido2 = dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().trim() : "";
                                if (listaSircRCNNuip.get(0).getNombre1().trim().equalsIgnoreCase(nombre)
                                        && listaSircRCNNuip.get(0).getNombre2().trim().equalsIgnoreCase(nombre2)
                                        && listaSircRCNNuip.get(0).getApellido1().trim().equalsIgnoreCase(apellido)
                                        && listaSircRCNNuip.get(0).getApellido2().trim().equalsIgnoreCase(apellido2)) {
                                    if (listaSircRCNNuip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_VALIDO)
                                            || listaSircRCNNuip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_VALIDO)
                                            || listaSircRCNNuip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                                            || listaSircRCNNuip.get(0).getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)) {
                                        //Mensaje de alerta(HU88-C2)
                                        formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                                        Object[] argumentosMensaje = {
                                            listaSircRCNNuip.get(0).getEstado(),
                                            PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                                            listaSircRCNNuip.get(0).getNombre1().trim() + (listaSircRCNNuip.get(0).getNombre2() != null ? " " + listaSircRCNNuip.get(0).getNombre2().trim() : ""),
                                            listaSircRCNNuip.get(0).getApellido1().trim() + (listaSircRCNNuip.get(0).getApellido2() != null ? " " + listaSircRCNNuip.get(0).getApellido2().trim() : ""),
                                            getSexoDescripcion(listaSircRCNNuip.get(0).getSexo()),
                                            listaSircRCNNuip.get(0).getFechaNacimiento(),
                                            getPais(listaSircRCNNuip.get(0).getPaisNacimiento()).getDescripcion(),
                                            listaSircRCNNuip.get(0).getClaseDocMadre(),
                                            listaSircRCNNuip.get(0).getNumDocMadre(),
                                            listaSircRCNNuip.get(0).getPrimerNombreMadre().trim() + (listaSircRCNNuip.get(0).getSegundoNombreMadre() != null ? " " + listaSircRCNNuip.get(0).getSegundoNombreMadre().trim() : "") + ""
                                            + listaSircRCNNuip.get(0).getPrimerApellidoMadre().trim() + (listaSircRCNNuip.get(0).getSegundoApellidoMadre() != null ? " " + listaSircRCNNuip.get(0).getSegundoApellidoMadre().trim() : ""),
                                            listaSircRCNNuip.get(0).getClaseDocPadre(),
                                            listaSircRCNNuip.get(0).getNumDocPadre(),
                                            listaSircRCNNuip.get(0).getPrimerNombrePadre().trim() + (listaSircRCNNuip.get(0).getSegundoNombrePadre() != null ? " " + listaSircRCNNuip.get(0).getSegundoNombrePadre().trim() : "") + ""
                                            + listaSircRCNNuip.get(0).getPrimerApellidoPadre().trim() + (listaSircRCNNuip.get(0).getSegundoApellidoPadre() != null ? " " + listaSircRCNNuip.get(0).getSegundoApellidoPadre().trim() : "")};
                                        setMsgResultado(formatter.format(argumentosMensaje));
                                        rcnExiste = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            //Se valida si existe un RCN con la misma información de NAFS para el inscrito en sircRCN
            //Consulta web service CONSULTA_VNIPRCN
            listaSircNafsRCNNip = vniprcnDao.buscarPorNAFSConsultaSeriales(
                    dto.getAni().getANIApellido1().toUpperCase(),
                    dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().toUpperCase() : null,
                    dto.getAni().getANINombre1().toUpperCase(),
                    dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().toUpperCase() : null,
                    dto.getAni().getANIFchNacimiento(),
                    dto.getAni().getANISexo(),
                    oficina.getCodOficina()
            );

            int totalRegistros = 0;

            if (listaSircNafsRCNNip != null && !listaSircNafsRCNNip.isEmpty() && dto.getAni() != null) {
                String nombre = dto.getAni().getANINombre1() != null ? dto.getAni().getANINombre1().trim() : "";
                String nombre2 = dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().trim() : "";
                String apellido = dto.getAni().getANIApellido1() != null ? dto.getAni().getANIApellido1().trim() : "";
                String apellido2 = dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().trim() : "";
                if (listaSircNafsRCNNip.get(0).getNombre1().trim().equals(nombre)
                        && listaSircNafsRCNNip.get(0).getNombre2().trim().equals(nombre2)
                        && listaSircNafsRCNNip.get(0).getApellido1().trim().equals(apellido)
                        && listaSircNafsRCNNip.get(0).getApellido2().trim().equals(apellido2)) {
                    for (SircRCNNip s : listaSircNafsRCNNip) {
                        if (s.getEstado() == null) {
                            s.setEstado("");
                        }
                        if (s.getEstado().equalsIgnoreCase(SIRC_ESTADO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)) {
                            ++totalRegistros;
                            if (totalRegistros > 1) {
                                break;
                            }
                        }
                    }
                }
            }

            if (totalRegistros >= 1) {
                //Mensaje de alerta(HU88-C2)
                formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                Object[] argumentosMensaje = {
                    listaSircNafsRCNNip.get(0).getEstado(),
                    PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                    listaSircNafsRCNNip.get(0).getNombre1().trim() + (listaSircNafsRCNNip.get(0).getNombre2() != null ? " " + listaSircNafsRCNNip.get(0).getNombre2().trim() : ""),
                    listaSircNafsRCNNip.get(0).getApellido1().trim() + (listaSircNafsRCNNip.get(0).getApellido2() != null ? " " + listaSircNafsRCNNip.get(0).getApellido2().trim() : ""),
                    getSexoDescripcion(listaSircNafsRCNNip.get(0).getSexo()),
                    listaSircNafsRCNNip.get(0).getFechaNacimiento(),
                    getPais(listaSircNafsRCNNip.get(0).getPaisNacimiento()).getDescripcion(),
                    listaSircNafsRCNNip.get(0).getClaseDocMadre(),
                    listaSircNafsRCNNip.get(0).getNumDocMadre(),
                    listaSircNafsRCNNip.get(0).getPrimerNombreMadre().trim() + (listaSircNafsRCNNip.get(0).getSegundoNombreMadre() != null ? " " + listaSircNafsRCNNip.get(0).getSegundoNombreMadre().trim() : "") + ""
                    + listaSircNafsRCNNip.get(0).getPrimerApellidoMadre().trim() + (listaSircNafsRCNNip.get(0).getSegundoApellidoMadre() != null ? " " + listaSircNafsRCNNip.get(0).getSegundoApellidoMadre().trim() : ""),
                    listaSircNafsRCNNip.get(0).getClaseDocPadre(),
                    listaSircNafsRCNNip.get(0).getNumDocPadre(),
                    listaSircNafsRCNNip.get(0).getPrimerNombrePadre().trim() + (listaSircNafsRCNNip.get(0).getSegundoNombrePadre() != null ? " " + listaSircNafsRCNNip.get(0).getSegundoNombrePadre().trim() : "") + ""
                    + listaSircNafsRCNNip.get(0).getPrimerApellidoPadre().trim() + (listaSircNafsRCNNip.get(0).getSegundoApellidoPadre() != null ? " " + listaSircNafsRCNNip.get(0).getSegundoApellidoPadre().trim() : "")};
                setMsgResultado(formatter.format(argumentosMensaje));
            }
            //Se valida si existe un RCN con la misma información de NAFS para el inscrito en sircRCN
            //Consulta web service CONSULTA_VRCN
            listaSircNafsRCNNuip = vrcnDao.buscarPorNAFSConsultaSeriales(
                    dto.getAni().getANIApellido1().toUpperCase(),
                    dto.getAni().getANIApellido2() != null ? dto.getAni().getANIApellido2().toUpperCase() : null,
                    dto.getAni().getANINombre1().toUpperCase(),
                    dto.getAni().getANINombre2() != null ? dto.getAni().getANINombre2().toUpperCase() : null,
                    dto.getAni().getANIFchNacimiento(),
                    dto.getAni().getANISexo(),
                    oficina.getCodOficina()
            );
            totalRegistros = 0;
            if (listaSircNafsRCNNuip != null && !listaSircNafsRCNNuip.isEmpty()) {
                if (listaSircNafsRCNNuip.get(0).getNombre1().equals(dto.getAni().getANINombre1())) {
                    for (SircRCNNuip s : listaSircNafsRCNNuip) {
                        if (s.getEstado() == null) {
                            s.setEstado("");
                        }
                        if (s.getEstado().equalsIgnoreCase(SIRC_ESTADO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                                || s.getEstado().equalsIgnoreCase(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)) {
                            ++totalRegistros;
                            if (totalRegistros > 1) {
                                break;
                            }
                        }
                    }
                }
            }
            if (totalRegistros >= 1) {
                //Mensaje de alerta(HU88-C2)
                formatter.applyPattern(mensajesError.getString("exprcn.val.inscrito.nuipestadoinvalido"));
                Object[] argumentosMensaje = {
                    listaSircNafsRCNNuip.get(0).getEstado(),
                    PropertyGetter.getConfigProperty("nombre.sistema.sirc"),
                    listaSircNafsRCNNuip.get(0).getNombre1().trim() + (listaSircNafsRCNNuip.get(0).getNombre2() != null ? " " + listaSircNafsRCNNuip.get(0).getNombre2().trim() : ""),
                    listaSircNafsRCNNuip.get(0).getApellido1().trim() + (listaSircNafsRCNNuip.get(0).getApellido2() != null ? " " + listaSircNafsRCNNuip.get(0).getApellido2().trim() : ""),
                    getSexoDescripcion(listaSircNafsRCNNuip.get(0).getSexo()),
                    listaSircNafsRCNNuip.get(0).getFechaNacimiento(),
                    getPais(listaSircNafsRCNNuip.get(0).getPaisNacimiento()).getDescripcion(),
                    listaSircNafsRCNNuip.get(0).getClaseDocMadre(),
                    listaSircNafsRCNNuip.get(0).getNumDocMadre(),
                    listaSircNafsRCNNuip.get(0).getPrimerNombreMadre().trim() + (listaSircNafsRCNNuip.get(0).getSegundoNombreMadre() != null ? " " + listaSircNafsRCNNuip.get(0).getSegundoNombreMadre().trim() : "") + ""
                    + listaSircNafsRCNNuip.get(0).getPrimerApellidoMadre().trim() + (listaSircNafsRCNNuip.get(0).getSegundoApellidoMadre() != null ? " " + listaSircNafsRCNNuip.get(0).getSegundoApellidoMadre().trim() : ""),
                    listaSircNafsRCNNuip.get(0).getClaseDocPadre(),
                    listaSircNafsRCNNuip.get(0).getNumDocPadre(),
                    listaSircNafsRCNNuip.get(0).getPrimerNombrePadre().trim() + (listaSircNafsRCNNuip.get(0).getSegundoNombrePadre() != null ? " " + listaSircNafsRCNNuip.get(0).getSegundoNombrePadre().trim() : "") + ""
                    + listaSircNafsRCNNuip.get(0).getPrimerApellidoPadre().trim() + (listaSircNafsRCNNuip.get(0).getSegundoApellidoPadre() != null ? " " + listaSircNafsRCNNuip.get(0).getSegundoApellidoPadre().trim() : "")};
                setMsgResultado(formatter.format(argumentosMensaje));
                nafsExiste = true;
            }
            return msgResultado;
        } finally {
        }
    }
    
    /**
     * Busca la descripción del sexo a partir del código suministrado.
     *
     * @param sexo código del sexo a consultar.
     *
     * @return descripción del sexo encontrado, vacio en caso de no existir el
     * código en la tabla de referencia.
     */
    private String getSexoDescripcion(String sexo) {
        if (sexo != null && !sexo.trim().isEmpty()) {
            JpaGenericController<Sexo> daoSexo;
            Sexo s;

            try {
                daoSexo = new JpaGenericController<>(Sexo.class);
                //INICIO HU-88
                s = daoSexo.find(sexo);
                //FIN HU-88
                return s != null ? s.getDescripcion().trim() : "";
            } finally {
                daoSexo = null;
            }
        }

        return "";
    }
    
    /**
     * Busca la información del país asociado al código suministrado.
     *
     * @param pais código del páis a consultar.
     * 
     * @return ojbeto {@code Pais} con la información encontrada.
     */
    //INICIO HU-88
    private Pais getPais(Integer pais) {
        if (pais != null & pais > 0) {
            JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
            return dao.find("Pais.findByCodPais", new String[]{"codPais"}, pais);
        }
        return null;
    }
    //FIN HU-88

    /**
     * Verifica el valor del parametro que indica como debe mostrarse el boton
     * de intercambio de apellidos.
     *
     * <p>
     * Jose Polo - 30-10-2019</p>
     *
     * @return <ul>
     * <li>true: si el valor del parametro es 0. Inhabilitado mostrar siempre el
     * boton</li>
     * <li>false: si el valor del parametro es 1. Habilitado mostrar el boton
     * solo cuando el sexo de los padres es el mismo</li>
     * </ul>
     */
    public boolean mostrarBotonIntercambiarApellidos() {
        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
        Parametro paramMostrarBotonIntercambio = jpaParametro.find(PARAM_MOSTRAR_BOTON_INTERCAMBIO_APELLIDOS);
        return paramMostrarBotonIntercambio.getValor().equalsIgnoreCase(BOTON_INTERCAMBIO_APELLIDOS_INHABILITADO);
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y valida un RCN para una posible doble inscripción.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con los datos 
     * del registro a validar.
     * 
     * @return True sí existe una doble inscripción.
     */
    public boolean validarDobleInscripcionNAFRcn(Rcn rcn){
               
        List<String> listaEstadosValidos = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
        
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(locale);
        
        /*INICIO HU-78 : Solución de error reportado en la  HU-88
        Se generan operadores ternarios para transformar los valores nulos en vacíos
        y así evitar inconvenientes con las validaciones.*/
        if (rcn.getPrimerApellidoInscrito() == null) {
            rcn.setPrimerApellidoInscrito("");
        }
        if (rcn.getSegundoApellidoInscrito() == null) {
            rcn.setSegundoApellidoInscrito("");
        }
        if (rcn.getPrimerNombreInscrito() == null) {
            rcn.setPrimerNombreInscrito("");
        }
        if (rcn.getSegundoNombreInscrito() == null) {
            rcn.setSegundoNombreInscrito("");
        }
        //FIN HU-78/:Solución de error reportado en la  HU-88
        
        //limpia los espacios de mas y consulta el web servicee de SIRCNip
        VniprcnDao vniprcnDao = new VniprcnDao(this.oficina,this.usuario);
        List<SircRCNNip> listaConsultaNAFSNip = vniprcnDao.buscarPorNAFSRCNNip(validarEspacios(rcn.getPrimerApellidoInscrito()),
                validarEspacios(rcn.getSegundoApellidoInscrito()), validarEspacios(rcn.getPrimerNombreInscrito()),
                validarEspacios(rcn.getSegundoNombreInscrito()), rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo());
        
        //limpia los espacios de mas y consulta el web service de SIRCNuip
        VrcnDao vrcnDao = new VrcnDao(this.oficina,this.usuario);
        List<SircRCNNuip> listaConsultaNAFSNuip = vrcnDao.buscarPorNAFSRCNNuip(validarEspacios(rcn.getPrimerApellidoInscrito()),
                validarEspacios(rcn.getSegundoApellidoInscrito()), validarEspacios(rcn.getPrimerNombreInscrito()),
                validarEspacios(rcn.getSegundoNombreInscrito()), rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo());
        
        boolean estadosInvalidos = false;
        
        if (listaConsultaNAFSNip != null && !listaConsultaNAFSNip.isEmpty()){
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCNNip r : listaConsultaNAFSNip) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado())) {
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;
                    IOficinaDao oficinaDAO = new OficinaDao();
                    Oficina o = oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                    formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                    Object[] argumentosMensaje = {
                        r.getEstado() != null ? r.getEstado().trim() : "",
                        "SIRC",
                        (r.getNombre1() != null ? r.getNombre1().trim() : "")
                        + (r.getNombre2() != null ? " " + r.getNombre2() : ""),
                        (r.getApellido1() != null ? r.getApellido1().trim() : "")
                        + (r.getApellido2() != null ? " " + r.getApellido2() : ""),
                        (s != null ? s.getDescripcion().trim() : ""),
                        r.getFechaNacimiento() != null ? DateOperations.getFechaFormateada(r.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        (o != null ? o.getDescripcion().trim() : "")
                    };

                    setMsgResultado(formatter.format(argumentosMensaje));
                    return true;
                } else {
                    estadosInvalidos = true;
                }
            }
        }
                      
        if(listaConsultaNAFSNuip != null && !listaConsultaNAFSNuip.isEmpty()){
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCNNuip r : listaConsultaNAFSNuip) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado().trim())) {                
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;
                    IOficinaDao oficinaDAO = new OficinaDao();
                    Oficina o = oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                    formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                    Object[] argumentosMensaje = {
                        r.getEstado() != null ? r.getEstado().trim() : "",
                        "SIRC",
                        (r.getNombre1() != null ? r.getNombre1().trim() : "")
                        + (r.getNombre2() != null ? " " + r.getNombre2() : ""),
                        (r.getApellido1() != null ? r.getApellido1().trim() : "")
                        + (r.getApellido2() != null ? " " + r.getApellido2() : ""),
                        (s != null ? s.getDescripcion().trim() : ""),
                        r.getFechaNacimiento() != null ? DateOperations.getFechaFormateada(r.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        (o != null ? o.getDescripcion().trim() : "")
                    };

                    setMsgResultado(formatter.format(argumentosMensaje));
                    return true;    
                }else{
                    estadosInvalidos = true;
                }
            }          
        }
        //Si no existen resultados en SIRC o esxisten constados invalidos   
        if((listaConsultaNAFSNuip.isEmpty() && listaConsultaNAFSNip.isEmpty())|| (estadosInvalidos == true)) {
            //limpia los campos de espacios de mas y consulta en SrcWeb
            RcnDao rcnDao = new RcnDao();
            try {

                List<Rcn> listaConsultaSrweb = rcnDao.buscarPorNAFSSrcweb(validarEspacios(rcn.getPrimerApellidoInscrito()),
                        validarEspacios(rcn.getSegundoApellidoInscrito()),
                        validarEspacios(rcn.getPrimerNombreInscrito()),
                        validarEspacios(rcn.getSegundoNombreInscrito()),
                        rcn.getFechaNacimientoInscrito(),
                        rcn.getSexo());

                if (listaConsultaSrweb != null && !listaConsultaSrweb.isEmpty()) {
                    for (Rcn r : listaConsultaSrweb) {
                        //Valida si el estado es diferente a Invalido u Otorgado
                        if (r.getEstadoProceso() != null) {
                            if ((!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO)) && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                                formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                                Object[] argumentosMensaje = {
                                    r.getEstadoProceso() != null ? r.getEstadoProceso().getDescripcion().trim() : "",
                                    "SrcWeb",
                                    (r.getPrimerNombreInscrito() != null ? r.getPrimerNombreInscrito().trim() : "")
                                    + (r.getSegundoNombreInscrito() != null ? " " + r.getSegundoNombreInscrito() : ""),
                                    (r.getPrimerApellidoInscrito() != null ? r.getPrimerApellidoInscrito().trim() : "")
                                    + (r.getSegundoApellidoInscrito() != null ? " " + r.getSegundoApellidoInscrito() : ""),
                                    r.getSexo().getDescripcion().trim(),
                                    r.getFechaNacimientoInscrito() != null ? DateOperations.getFechaFormateada(r.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                    r.getCodOficina().getDescripcion().trim()
                                };

                                setMsgResultado(formatter.format(argumentosMensaje));
                                return true;
                            }
                        }
                    }
                }

            } catch (Exception e) {
                setMsgResultado(mensajesError.getString("msg.error.consulta"));
            }
        }
        return false;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que limpia los espacios seguidos de un texto de tipo String.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param cadena objeto String para ser validado.
     * 
     * @return cadenaValida objeto String sin espacios dobles.
     */
    public String validarEspacios(String cadena) {
        String cadenaValida = cadena.replaceAll("\\s{2,}"," ").trim();
        return cadenaValida;
    }

    public Date getFechaNacimientoMadre() {
        return fechaNacimientoMadre;
    }

    public void setFechaNacimientoMadre(Date fechaNacimientoMadre) {
        this.fechaNacimientoMadre = fechaNacimientoMadre;
    }

    public Date getFechaNacimientoPadre() {
        return fechaNacimientoPadre;
    }

    public void setFechaNacimientoPadre(Date fechaNacimientoPadre) {
        this.fechaNacimientoPadre = fechaNacimientoPadre;
    }

    public String getSexoMadre() {
        return sexoMadre;
    }

    public void setSexoMadre(String sexoMadre) {
        this.sexoMadre = sexoMadre;
    }

    public String getSexoPadre() {
        return sexoPadre;
    }

    public void setSexoPadre(String sexoPadre) {
        this.sexoPadre = sexoPadre;
    }
    // INICIO HU-88
    public Boolean getRcnExiste() {
        return rcnExiste;
    }

    public void setRcnExiste(Boolean rcnExiste) {
        this.rcnExiste = rcnExiste;
    }
    
    public Boolean getRcnNoVigente() {
        return rcnNoVigente;
    }

    public void setRcnNoVigente(Boolean rcnNoVigente) {
        this.rcnNoVigente = rcnNoVigente;
    }
    
    public Boolean getNafsExiste() {
        return nafsExiste;
    }

    public void setNafsExiste(Boolean nafsExiste) {
        this.nafsExiste = nafsExiste;
    }
    // FIN HU-88

    /**
     * @param msgResultado the msgResultado to set
     */
    public void setMsgResultado(String msgResultado) {
        this.msgResultado = msgResultado;
    }
}