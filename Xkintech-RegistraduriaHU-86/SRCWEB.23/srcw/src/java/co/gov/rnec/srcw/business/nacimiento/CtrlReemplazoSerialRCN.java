package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import static co.gov.rnec.srcw.business.nacimiento.CtrlReemplazoRCN.CODIGO_PAIS_COLOMBIA;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.GrupoSangDao;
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
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import org.primefaces.context.RequestContext;

/**
 * Controlador Faces para Reemplazo de Registro Civil de Nacimiento.
 * 
 * <p> Diseñado para manejar la lógica de negocio asociada con el reemplazo de serial RCN,
 *  en un contexto de gestión de registros civiles.</p>
 * <p> Creado por la HU 85 </p>
 * 
 * @author David Santana - Nitolo - 2023/10/30.
 */
public class CtrlReemplazoSerialRCN extends AbstractCtrl {
    
    /**
     * Particula base.
     */
    private String particulaBase;
    
    /**
     * Oficina del usuario.
     */
    private Oficina oficina;
    
    /**
     * Datos del usuario.
     */
    private String usuario;
    
    /**
     * Logger captura de errores.
     */
    private static final Logger LOG = Logger.getLogger(CtrlReemplazoSerialRCN.class.getName());
    /**
     * Variable de comunicacion con la visual.
     */
    private RequestContext contexto;

    /**
     * Variable que almacena los errores que se presenten en el registro.
     */
    private String mensajeError;

    /**
     * Codigo del item de reemplazo serial RCN.
     */
    private int itemReemplazoRcn;

    /**
     * Codigo del tipo de registo civil de nacimiento "RCN".
     */
    private static final String COD_TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * Codigo de tipo de documento cedula de cuidadania "CC".
     */
    private static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");

    /**
     * Contiene tipo de evento de inscripcion "IN".
     */
    private static final String COD_TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    
    /**
     * Contiene propiedad para validar edad.
     */
    private static final String V_EDAD = PropertyGetter.getConfigProperty("VALIDAR_EDAD");
    
    /**
     * Contiene propiedad para validar si es mayor de edad.
     */
    private static final String MAYOR_TEXTO = PropertyGetter.getConfigProperty("MAYOR_TEXTO");
    
    /**
     * Contiene propiedad para validar el documento.
     */
    private static final String VALIDO_DOCUMENTO_TEXTO = PropertyGetter.getConfigProperty("VALIDO_DOCUMENTO_TEXTO");
    
    /**
     * Contiene propiedad para validar estados.
     */
    private static final String ESTADOS_TEXTO = PropertyGetter.getConfigProperty("ESTADOS_TEXTO");
    
    /**
     * Contiene propiedad para validar estados válidos. 
     */
    private static final String VALIDOS_TEXTO = PropertyGetter.getConfigProperty("VALIDOS_TEXTO");
    
    /**
     * Contiene propiedad para validar tipo de registro.
     */
    private static final String RCN_TEXTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    
    /**
     * variable que almacena el tipo de dato del registro
     */
    private String tipoDatoRRCN;

    /**
     * variable que almacena el sexo de la madre de inscrito
     */
    private String sexoMadre;

    /**
     * variable que almacena el sexo del padre de inscrito
     */
    private String sexoPadre;

    /**
     * Variable que contiene lista de variables de los motivos de remplazo se
     * utiliza para verificar los motivos seleccionados y los campos del
     * formulario.
     */
    private Map<String, DatosFormularioNota> editMap;

    /**
     * Variable que nos permite el acceso al lenguaje que se utilizara en el
     * formulario.
     */
    private final String idioma = ((String) super.getFromSession("language") == null) 
            || ((String) super.getFromSession("language")).isEmpty()
            ? PropertyGetter.getConfigProperty("IDIOMA_BASE") : (String) super.getFromSession("language");

    /**
     * Variable que almacena el nuip asignado.
     */
    private String nuipAsignado;

    /**
     * Id del parametro que contiene la diferencia de edad mínima, en años, que
     * debe haber entre los padres la persona inscrita en un registro civil de
     * nacimiento.
     */
    private static final int PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO = PropertyGetter.getIntegerProperty("PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO");

    /**
     * Variable que almacena el idioma local
     */
    private final Locale currentLocale = new Locale(idioma);

    /**
     * Instancia de Fachada de negocio para TipoAntecedenteNotaRCx.
     */
    private JpaGenericController<TipoAntecedenteNotaRCx> daoTipoAntecedenteNotaRCx;

    /**
     * Instancia de Fachada de negocio para DatosFormularioNota.
     */
    private JpaGenericController<DatosFormularioNota> daoDatosFormularioNota;

    /**
     * Variable que almacena lista de notas de correccion del registro.
     */
    private List<Notas> notasForCorreccion;

    /**
     * Variable que almacena lista de notas nuevas del registro.
     */
    private List<Notas> notasNuevasList;

    /**
     * Variable que almacena codigo del libro de varios.
     */
    private final int CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));

    /**
     * Variable que almacena la fecha de nacimiento de la madre de inscrito.
     */
    private Date fechaNacimientoMadre;

    /**
     * Variable que almacena la fecha de nacimiento del padre de inscrito.
     */
    private Date fechaNacimientoPadre;

    /**
     * Variable que almacena lista de notas DTO del registro.
     */
    private List<NotasDTO> listadoNotasDTO;

    /**
     * Variable que almacena las inconsistencias del inscrito.
     */
    private boolean inconRrcnNumdocinscrito;

    /**
     * Variable que almacena las inconsistencias del sexo del inscrito.
     */
    private boolean inconRrcnSexo;

    /**
     * Variable que almacena las inconsistencias del grupo y factor sanguineo.
     */
    private boolean inconRrcnGr;

    /**
     * Variable que almacena las inconsistencias de la fecha de nacimiento.
     */
    private boolean inconRrcnFn;

    /**
     * Variable que almacena las inconsistencias de los padres del inscrito.
     */
    private boolean inconRrcnPadres;

    /**
     * Variable que almacena las inconsistencias del declarante.
     */
    private boolean inconRrcnDeclarante;

    /**
     * Variable que almacena las inconsistencias de los testigos.
     */
    private boolean inconRrcnTestigos;

    /**
     * Objeto rcn auxiliar para realizar validaciones.
     */
    private Rcn reemplazoRCN;

    /**
     * Objeto rcn auxiliar para realizar validaciones indica si se realiza la
     * validación de NAFS al RCN a reemplazar.
     */
    private boolean validarNAFS;

    /**
     * Instancia de Fachada de negocio para Notas.
     */
    private JpaGenericController<Notas> notaFacade;

    /**
     * variable que almacena lista de notas de motivos de reemplazo del registro.
     */
    private List<Notas> notasMotivos;

    /**
     * variable que almacena lista de notas obligatorias del registro.
     */
    private List<Notas> notasObligatoriasRRCN;

    /**
     * variable que almacena el codigo de error en los metodos de validaciones.
     */
    private int codigoError;

    /**
     * Permite activar el campo de grupo sanguíneo.
     */
    private boolean habilitaCampoGrupoSanguineo;

    /**
     * Permite activar el campo de gtipo de filiacion.
     */
    private boolean habilitaCampoTipoFiliacion;

    /**
     * Permite activar los campos de nacionalidad del inscrito.
     */
    private boolean habilitaCampoNacionalidadInscrito;

    /**
     * Permite activar los campos de lugar de nacimiento del inscrito.
     */
    private boolean habilitaCampoLugarNacimiento;

    /**
     * Permite activar campo primera nacionalidad de la madre del inscrito
     */
    private boolean habilitaCampoPrimeraNacionalidadMadre;

    /**
     * Permite activar campo segunda nacionalidad de la madre del inscrito.
     */
    private boolean habilitaCampoSegundaNacionalidadMadre;

    /**
     * Permite activar campo primera nacionalidad del Padre del inscrito.
     */
    private boolean habilitaCampoPrimeraNacionalidadPadre;

    /**
     * Permite activar campo segunda nacionalidad del Padre del inscrito.
     */
    private boolean habilitaCampoSegundaNacionalidadPadre;

    /**
     * Permite activar el requerido del campo factor rh.
     */
    private boolean requeridoFactorRh;
    
    /**
     * Bandera que verifica si hay errores en la información de inscrito y padres.
     */
    private boolean errorInscritoPadres;
    
    /**
     * Instancia de Fachada de negocio para Pais.
     */
    private JpaGenericController<Pais> daoPais;

    /**
     * Instancia de Fachada de negocio para Depto.
     */
    private JpaGenericController<Depto> daoDepto;

    /**
     * Instancia de Fachada de negocio para Mpio.
     */
    private JpaGenericController<Mpio> daoMpio;

    /**
     * Instancia de Fachada de negocio para Correg.
     */
    private JpaGenericController<Correg> daoCorreg;

    /**
     * Método que valida los datos de búsqueda del registro.
     * @param serial serial del registro.
     * @param fechaInscripcion fecha de inscripcion del registro.
     * @param item item del modulo.
     * @return Object objeto cargado con la información del registro.
     */
    public Object validarDatosReemplazoRCN(String serial, Date fechaInscripcion, Integer item) {
        boolean valido = true;
        boolean estadoValido;
        try {
            //Se obtienen los estado validos para las tablas sircRCNNuip y sircRCNNip.
            JpaGenericController<FormularioValidaciones> daoFormularioValidaciones
                    = new JpaGenericController<>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoFormularioValidaciones.find(
                    "FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, PropertyGetter.getConfigProperty("RCN_ESTADO_TEXTO"), PropertyGetter.getConfigProperty("SIRCRCN_TEXTO"));

            String serialS = Utilidades.lpad(serial, Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC")), "0");        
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
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
                }
            }
            if (sircRCNNuip != null) {
                if (sircRCNNuip.getEstado() == null || sircRCNNuip.getEstado().isEmpty()) {
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "rrcn.val.serial.noexiste",
                            serial,
                            fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""));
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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "rrcn.val.serial.estado.invalido",
                            serial,
                            fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            sircRCNNuip.getEstado() != null ? sircRCNNuip.getEstado() : "nulo"));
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
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
                }
            }

            if (sircRCNNip != null) {
                if (sircRCNNip.getEstado() == null || sircRCNNip.getEstado().isEmpty()) {
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "rrcn.val.serial.noexiste",
                            serial,
                            fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""
                    ));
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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "rrcn.val.serial.estado.invalido",
                            serial,
                            fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            sircRCNNip.getEstado() != null ? sircRCNNip.getEstado() : "nulo"
                    ));
                }

                return valido ? sircRCNNip : null;
            }

            //Se optienen los estado validos para la tabla RCN.
            validacion = daoFormularioValidaciones.find(
                    "FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    item, PropertyGetter.getConfigProperty("RCN_ESTADO_TEXTO"), RCN_TEXTO);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                    "rrcn.val.serial.noexiste",
                    serial,
                    fechaInscripcion != null ? DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : ""
            ));
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "validarDatosReemplazoRCN", e);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.datos.reemplazo"
            ));
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }

        return null;
    }

    /**
     * Método que inicializa las variables necesarias para el registro.
     * @param particulaBase particula base.
     * @param oficina oficina.
     * @param usuario usuario.
     */
    public CtrlReemplazoSerialRCN(String particulaBase, Oficina oficina, String usuario) {
        this.particulaBase = particulaBase;
        this.oficina = oficina;
        this.usuario = usuario;
        this.daoTipoAntecedenteNotaRCx = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);
        this.daoDatosFormularioNota = new JpaGenericController<DatosFormularioNota>(DatosFormularioNota.class);
        this.daoPais = new JpaGenericController<Pais>(Pais.class);
        this.daoDepto = new JpaGenericController<Depto>(Depto.class);
        this.daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        this.daoCorreg = new JpaGenericController<Correg>(Correg.class);
        this.notaFacade = new JpaGenericController<Notas>(Notas.class);
        this.validarNAFS = true;
        this.habilitaCampoGrupoSanguineo = false;
        this.habilitaCampoTipoFiliacion = false;
        this.habilitaCampoNacionalidadInscrito = false;
        this.habilitaCampoLugarNacimiento = false;
        this.habilitaCampoPrimeraNacionalidadMadre = false;
        this.habilitaCampoPrimeraNacionalidadPadre = false;
        this.habilitaCampoSegundaNacionalidadMadre = false;
        this.habilitaCampoSegundaNacionalidadPadre = false;
        this.errorInscritoPadres = false;
    }

    /**
     * Método que realiza búsqueda de los tipos de filiación.
     * @return Lista TipoFiliacion.
     */
    public List<TipoFiliacion> consultarTipoFilacion() {
        JpaGenericController<TipoFiliacion> jpaTipoFiliacion = new JpaGenericController<>(TipoFiliacion.class
        );
        return jpaTipoFiliacion.findQuery("TipoFiliacion.findAll", null);
    }

    /**
     * Método que realiza búsqueda de tipos de corregimientos
     * @param depto departamento.
     * @param mpio municipio.
     * @return Lista Correg.
     * @throws java.lang.Exception
     */
    public List<Correg> consultarListaCorregimientos(Depto depto, Mpio mpio) throws Exception {
        JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class
        );
        HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
        tipoDocumentosParam.put("depto", depto.getCodDepto());
        tipoDocumentosParam.put("mpio", mpio.getMpio());
        return daoCorreg.findEntity("Correg.findByIdDeptoMpio", tipoDocumentosParam);
        }

    /**
     * Método que realiza búsqueda de país y retorna un objeto tipo país
     * @param codPais codigo del país.
     * @return Objeto Pais.
     */
    public Pais buscarPais(Integer codPais) {
        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, codPais);
        return pais;
    }

    /**
     * Método que realiza búsqueda de departamento y retorna un objeto tipo
     * departamento
     * @param depto departamento del inscrito.
     * @return Objeto Depto.
     */
    public Depto buscarDepartamento(Depto depto) {
        Depto departamento = daoDepto.find(depto.getCodDepto());
        return departamento;
    }

    /**
     * Método que realiza búsqueda de municipio y retorna un objeto tipo
     * municipio
     * @param mpio municipio del inscrito.
     * @return Objeto Mpio.
     */
    public Mpio buscarMunicipio(Mpio mpio) {
        Mpio municipio = daoMpio.find("Mpio.findByCodMpio",
                new String[]{"codMpio"},
                mpio.getCodMpio());
        return municipio;
    }

    /**
     * Método que realiza búsqueda de municipio de acuerdo con los parámetros
     * ingresados de país y departamento y retorna un objeto tipo municipio.
     * @param pais país del inscrito.
     * @param depto departamento del inscrito.
     * @param mpio municipio del inscrito
     * @return Objeto Mpio.
     */
    public Mpio buscarMunicipio(Pais pais, Depto depto, Mpio mpio) {
        Mpio municipio = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                pais,
                depto,
                mpio.getCodMpio());
        return municipio;
    }

    /**
     * Método que realiza búsqueda de una lista de países.
     * @return Lista países.
     */
    public List<Pais> consultarPaises() {
        JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class
        );
        return dao.findQuery("Pais.findAll", null);
    }

    /**
     * Método que realiza búsqueda de una lista de departamentos de acuerdo con
     * un país ingresado.
     * @param pais país seleccionado .
     * @return Lista departamentos.
     */
    public List<Depto> consultarDepartamento(Pais pais) {
        JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class
        );
        List<Depto> dptos = null;

        if (pais != null) {
            if (pais.getTieneDpto()) {
                dptos = dao.findQuery("Depto.findByColombia", null);
            } else {
                dptos = dao.findQuery("Depto.findByExterior", null);
            }
        }
        return dptos;
    }

    /**
     * Método que realiza búsqueda de una lista de municipios de acuerdo con un
     * país y un departamento ingresado.
     * @param pais pais seleccionado.
     * @param depto departamento seleccionado.
     * @return Lista municipios.
     * @throws java.lang.Exception
     */
    public List<Mpio> consultarListaMunicipios(Pais pais, Depto depto) throws Exception {
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);

        HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
        tipoDocumentosParam.put("pais", pais);
        tipoDocumentosParam.put("depto", depto);

        return daoMpio.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
    }

    /**
     * Método que realiza búsqueda los tipos de factores sanguíneos.
     * @return List GrupoSang.
     */
    public List<GrupoSang> consultarFactorSanguineo(){
        GrupoSangDao grupoSangDao = new GrupoSangDao();
        return grupoSangDao.consultarFactorRh();
    }

    /**
     * Método que realiza búsqueda los tipos de grupos sanguíneos
     * @return List GrupoSang
     */
    public List<GrupoSang> consultarGrupoSanguineo() {
        GrupoSangDao grupoSangDao = new GrupoSangDao();
        return grupoSangDao.consultarGrupoSanguineo();
    }

    /**
     * Método que realiza búsqueda los tipos de particulas.
     * @return List Particula.
     */
    public List<Particula> consultarParticulas() {
        ParticulaDAO particulaDAO = new ParticulaDAO();
        return particulaDAO.buscarParticulas();
    }

    /**
     * Método que realiza búsqueda los tipos de géneros.
     * @return List Particula.
     * @throws java.lang.Exception
     */
    public List<Sexo> consultarGenero() throws Exception {
        List<Sexo> lista = null;
        JpaGenericController<Sexo> dao;
        Iterator itr;
        Sexo s;
        try {
            dao = new JpaGenericController<>(Sexo.class,
                    JpaGenericController.SRCW);
            lista = dao.findEntities();

            itr = lista.iterator();
            while (itr.hasNext()) {
                s = (Sexo) itr.next();

                if (!s.getEstado()) {
                    itr.remove();
                }
            }
        return lista;
        } catch (Exception ex) {
            throw ex;
        } finally {
            dao = null;
            itr = null;
            s = null;
    }
    }

    /**
     * Método que realiza validación del grupo sanguíneo ingresado y búsqueda de
     * los factores RH a elegir.
     * @param valor grupo sanguineo.
     * @return booleano.
     * @throws java.lang.Exception
     */
    public boolean validarSangre(GrupoSang valor) throws Exception {
            JpaGenericController<GrupoSang> jpaTipoFiliacion = new JpaGenericController<>(GrupoSang.class
            );
            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("grupoSang", valor.getGrupoSangPK().getGrupoSang());
            List<GrupoSang> a = jpaTipoFiliacion.findEntity("GrupoSang.findByGrupoSang", tipoDocumentosParam);
            for (GrupoSang grupoSang : a) {
                if (Objects.equals(grupoSang.getGrupoSangPK().getFactorRh(), valor.getGrupoSangPK().getFactorRh())) {
                    return true;
                }
            }
            return false;
    }

    /**
     * Método que realiza búsqueda de tipos de declarante jurídico.
     * @return Lista TipoDeclaranteJuridicoRCx.
     */
    public List<TipoDeclaranteJuridicoRCx> consultarDeclarantesJuridicos() {
        JpaGenericController<TipoDeclaranteJuridicoRCx> daoDeclarantes;
        daoDeclarantes
                = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class,
                        JpaGenericController.SRCW);

        List<TipoDeclaranteJuridicoRCx> declarantes;
        declarantes = daoDeclarantes.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", new String[]{"tipoRC", "tipoEventoRCx"},
                COD_TIPO_REGISTRO_NACIMIENTO, COD_TIPO_EVENTO_INSCRIPCION);
        return declarantes;
    }

    /**
     * Método que realiza búsqueda y validación del inscrito ingresado en el
     * registro.
     * @param rcn objeto rcn actual.
     * @param fechaNacimientoInscrito fecha nacimiento del inscrito.
     * @param cambioSexo cambio de sexo del inscrito.
     * @param oficina oficina.
     * @return Objeto Rcn.
     * @param validacionNuip bandera que indica si la consulta del número del inscrito
     * se puede asignar nuip
     */
    public Rcn validarDocumentoInscrito(Rcn rcn, Date fechaNacimientoInscrito, Boolean cambioSexo, Oficina oficina, Boolean validacionNuip) {
        rcn.setFechaNacimientoInscrito(fechaNacimientoInscrito);
        errorInscritoPadres = false;
        mensajeError = "";
        try {
            if (!cambioSexo) {
                if (rcn.getNumeroDocIdentidadInscrito() == null || rcn.getNumeroDocIdentidadInscrito().isEmpty()) {
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.error.numdocinscrito"
                    ));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");

                } else if (!rcn.getNumeroDocIdentidadInscrito().matches("\\d+")) {
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc"
                    ));
                    mensajeError += ": ";
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numero"
                    ));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else if (rcn.getFechaNacimientoInscrito() == null) {
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcn.error.inscrito.fchnacimiento"
                    ));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else {
                    String nombre1 = "";
                    String nombre2 = "";
                    String apellido1 = "";
                    String apellido2 = "";
                    String particula = this.particulaBase;
                    Sexo sexo = null;
                    Date fechaNacimiento = null;
                    Date horaNacimiento = null;
                    String grupoSanguineo = "";
                    String factorRH = "";
                    Pais paisNacimiento = null;
                    Depto deptoNacimiento = null;
                    Mpio mpioNacimiento = null;
                    Correg corregNacimiento = null;
                    Pais primeraNacionalidad = null;

                    boolean hayError = false;
                    boolean esNuip = false;
                    boolean esTI = false;
                    boolean esRCN = false;
                    boolean esNIP = false;

                    codigoError = 0;

                    JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                    );
                    FormularioValidaciones frm;

                    if (rcn.getNumeroDocIdentidadInscrito().length() < 10) {
                        esNuip = true;
                    } else if (rcn.getNumeroDocIdentidadInscrito().length() == 10) {
                        frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                new String[]{"idItem", "dato", "campo"},
                                new Integer(0), V_EDAD, RCN_TEXTO);

                        Date fechaActual = new Date();

                        Calendar c = Calendar.getInstance();
                        c.setTime(rcn.getFechaNacimientoInscrito());
                        c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                        if (c.getTime().after(fechaActual)) {
                            esRCN = true;
                        } else {
                            frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                    new String[]{"idItem", "dato", "campo"},
                                    new Integer(0), V_EDAD, MAYOR_TEXTO);

                            //Se suman los años a la fecha de nacimiento para verificar si el inscrito tiene menos de 18 años.
                            c.setTime(rcn.getFechaNacimientoInscrito());
                            c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                            if (c.getTime().after(fechaActual)) {
                                esTI = true;
                            } else {
                                esNuip = true;
                            }
                        }
                    } else if (rcn.getNumeroDocIdentidadInscrito().length() == 11) {
                        esNIP = true;
                    } else {
                        mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                "rrcm.val.error.documento.identidad.longitud"
                        ));
                        hayError = true;
                        codigoError = 6;
                    }

                    if (esNIP) {
                        String fecha = rcn.getNumeroDocIdentidadInscrito().substring(0, 6);
                        String anio = rcn.getNumeroDocIdentidadInscrito().substring(0, 2);
                        String mes = rcn.getNumeroDocIdentidadInscrito().substring(2, 4);
                        String dia = rcn.getNumeroDocIdentidadInscrito().substring(4, 6);

                        Calendar c = Calendar.getInstance();
                        c.set(Integer.parseInt(anio), Integer.parseInt(mes) - 1, Integer.parseInt(dia));

                        String fechaStr = DateOperations.getFechaFormateada(c.getTime(), DateOperations.DATE_FORMAT_AAMMDD);

                        if (anio.equals("00")) {
                            fecha = "01" + fecha.substring(2, 6);
                        }

                        if (!fecha.equals(fechaStr)) {
                            hayError = true;
                            codigoError = 1;
                            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                    "rrcn.val.serial.doc.invalido"
                            ));
                        } else {
                            String nombres;
                            String apellidos;
                            String serial;
                            String fechaIns;
                            boolean existeRegistro = false;

                            SircRCNNip s = null;

                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircRCNNip> daoSircRCNNip
                                        = new SircGenericController<SircRCNNip>(SircRCNNip.class,
                                                this.oficina, this.usuario);
                                s = daoSircRCNNip.find("SircRCNNip.findByNip", new String[]{"nip"}, rcn.getNumeroDocIdentidadInscrito());
                            } else {
                                try {
                                    List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(rcn.getNumeroDocIdentidadInscrito());
                                    if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                                        if (sircRCNNipList.size() > 1) {
                                            Object[] messageArguments = {"CtrlReemplazoRCN.validarDocumentoInscrito", rcn.getNumeroDocIdentidadInscrito()};
                                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                        }
                                        s = sircRCNNipList.get(0);
                                    }
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                            "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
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

                                    JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class
                                    );
                                    Oficina o = daoOficina.find(s.getCodOficina());
                                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                            "exprcn.val.error.existercn",
                                            rcn.getNumeroDocIdentidadInscrito(),
                                            nombres.trim(),
                                            apellidos.trim(),
                                            serial.trim(),
                                            fechaIns.trim(),
                                            o != null && o.getDescripcion() != null ? o.getDescripcion().trim() : (s.getCodOficina() != null ? s.getCodOficina() : "")
                                    ));
                                    mensajeError = mensajeError.replace("\\n\\", "<br/>");
                                    hayError = true;
                                    codigoError = 6;
                                    existeRegistro = true;

                                }
                            }

                            if (!existeRegistro) {
                                JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class
                                );
                                List<Rcn> rcns = daoRcn.findQuery("Rcn.findByNumeroDocIdentidadInscrito",
                                        new String[]{"numeroDocIdentidadInscrito"}, rcn.getNumeroDocIdentidadInscrito());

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

                                            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                                    "exprcn.val.error.existercn",
                                                    rcn.getNumeroDocIdentidadInscrito(),
                                                    nombres.trim(),
                                                    apellidos.trim(),
                                                    serial.trim(),
                                                    fechaIns.trim(),
                                                    r.getCodOficina() != null && r.getCodOficina().getDescripcion() != null ? r.getCodOficina().getDescripcion().trim() : ""
                                            ));
                                            mensajeError = mensajeError.replace("\\n\\", "<br/>");
                                            hayError = true;
                                            codigoError = 6;

                                            break;

                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (esNuip) {
                            JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                            );
                            Ani a = daoAni.find(Long.parseLong(rcn.getNumeroDocIdentidadInscrito()));
                            if (a == null) {
                                mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "rrcn.val.serial.doc.noexiste",
                                        rcn.getNumeroDocIdentidadInscrito()
                                ));
                                hayError = true;
                                codigoError = 1;
                            } else {
                                boolean existe = false;
                                boolean docCancelado = false;

                                FormularioValidaciones frmValValidos = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "dato", "campo"},
                                        new Integer(0), ESTADOS_TEXTO, VALIDOS_TEXTO);

                                if (frmValValidos != null && frmValValidos.getContenido() != null) {
                                    List<String> estados = Arrays.asList(frmValValidos.getContenido().split(","));

                                    if (estados.contains(a.getVIGId().toString())) {
                                        existe = true;

                                        FormularioValidaciones frmValCancelados = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                                                new String[]{"idItem", "dato", "campo"},
                                                new Integer(0), ESTADOS_TEXTO, PropertyGetter.getConfigProperty("CANCELADOS_TEXTO"));

                                        if (frmValCancelados != null && frmValCancelados.getCampo() != null) {
                                            estados = Arrays.asList(frmValCancelados.getContenido().split(","));

                                            if (estados.contains(a.getVIGId().toString())) {
                                                docCancelado = true;

                                            }
                                        }
                                    }
                                }

                                if (!existe) {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class
                                    );
                                    Vigencia vigencia = jpaVigencia.find(a.getVIGId());
                                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                            "rrcn.val.serial.doc.cancelado",
                                            rcn.getNumeroDocIdentidadInscrito(),
                                            vigencia.getVIGDescr()
                                    ));
                                    hayError = true;
                                    codigoError = 1;

                                } else if (docCancelado) {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class
                                    );
                                    Vigencia vigencia = jpaVigencia.find(a.getVIGId());
                                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                            "rrcn.val.serial.doc.cancelado.muerte",
                                            rcn.getNumeroDocIdentidadInscrito(),
                                            vigencia.getVIGDescr()
                                    ));
                                    hayError = true;
                                    codigoError = 2;
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("limpiarNumDocInscrito();");

                                } else {
                                    nombre1 = a.getANINombre1();
                                    nombre2 = a.getANINombre2() != null ? a.getANINombre2() : "";
                                    apellido1 = a.getANIApellido1();
                                    apellido2 = a.getANIApellido2() != null ? a.getANIApellido2() : "";
                                    particula = a.getPARId() != null && !a.getPARId().toString().isEmpty() ? a.getPARId().toString() : this.particulaBase;
                                    sexo = (a.getANISexo() != null && !a.getANISexo().isEmpty() ? new Sexo(a.getANISexo()) : null);
                                    fechaNacimiento = a.getANIFchNacimiento() != null
                                            ? a.getANIFchNacimiento()
                                            : null;
                                    grupoSanguineo = (a.getGrupoSang() != null ? a.getGrupoSang() : "");
                                    factorRH = (a.getFactorRh() != null ? a.getFactorRh() : "-1");
                                    if (a.getPais() != null) {
                                        Pais pais = buscarPaisAni(Integer.valueOf(a.getPais().toString()));
                                        primeraNacionalidad = (pais != null ? pais : null);
                                    }
                                    Pais pais = null;

                                    if (a.getPais() != null) {
                                        daoPais = new JpaGenericController<Pais>(Pais.class
                                        );
                                        pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, a.getPais().intValue());
                                    }

                                    paisNacimiento = (pais != null ? pais : null);
                                    deptoNacimiento = (a.getDepto() != null ? new Depto(a.getDepto()) : null);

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

                                        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class
                                        );
                                        Mpio m = daoMpio.find("Mpio.findByCodLugar",
                                                new String[]{"pais", "depto", "codMpio"},
                                                pais.getCodPais(),
                                                a.getDepto(),
                                                Integer.parseInt(codMpio));

                                        mpioNacimiento = (m != null ? new Mpio(m.getCodMpio()) : null);
                                    }

                                    if (a.getPais() != null && a.getPais().intValue() >= 0
                                            && a.getDepto() != null && a.getDepto().intValue() >= 0
                                            && a.getMpio() != null && a.getMpio().intValue() >= 0
                                            && a.getCorreg() != null && a.getCorreg().shortValue() >= 0) {
                                        String codCorreg = String.valueOf(a.getCorreg());

                                        while (codCorreg.length() < 3) {
                                            codCorreg = "0" + codCorreg;

                                        }

                                        JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class);

                                        Correg correg = daoCorreg.find("Correg.findByIdDeptoMpioAni",
                                                new String[]{"depto", "mpio", "codCorregAni"},
                                                a.getDepto(),
                                                a.getMpio().intValue(),
                                                codCorreg);

                                        corregNacimiento = correg != null ? new Correg(correg.getIdCorreg()) : null;
                                    }
                                }
                            }
                        } else if (esTI) {
                            SircTI s = null;

                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircTI> daoSircTI
                                        = new SircGenericController<SircTI>(SircTI.class,
                                                this.oficina, this.usuario);
                                s = daoSircTI.find("SircTI.findByNumDocIdentidad",
                                        new String[]{"numDocIdentidad"}, rcn.getNumeroDocIdentidadInscrito());
                            } else {
                                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(rcn.getNumeroDocIdentidadInscrito());
                                if (sircTIList != null && !sircTIList.isEmpty()) {
                                    if (sircTIList.size() > 1) {
                                        Object[] messageArguments = {"CtrlReemplazoRCN.validarDocumentoInscrito", rcn.getNumeroDocIdentidadInscrito()};
                                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                    }
                                    s = sircTIList.get(0);
                                }
                            }
                            if (s == null) {
                                mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "rrcn.val.serial.doc.noexiste",
                                        rcn.getNumeroDocIdentidadInscrito()
                                ));
                                hayError = true;
                                codigoError = 1;
                            } else {
                                nombre1 = s.getNombre1();
                                nombre2 = s.getNombre2() != null ? s.getNombre2() : "";
                                apellido1 = s.getApellido1();
                                apellido2 = s.getApellido2() != null ? s.getApellido2() : "";
                                sexo = (s.getSexo() != null && !s.getSexo().isEmpty() ? new Sexo(s.getSexo()) : null);
                                fechaNacimiento = s.getFechaNacimiento() != null
                                        ? s.getFechaNacimiento()
                                        : null;

                                JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class
                                );
                                GrupoSang g = dao.find("GrupoSang.findByEquivalencia",
                                        new String[]{"equivalenciaSirc"},
                                        String.valueOf(s.getCodGrupoSang()));

                                if (g != null) {
                                    grupoSanguineo = (g.getGrupoSangPK().getGrupoSang() != null
                                            ? g.getGrupoSangPK().getGrupoSang() : "");
                                    factorRH = (g.getGrupoSangPK().getFactorRh() != null ? g.getGrupoSangPK().getFactorRh() : "-1");
                                } else {
                                    rcn.setGrupoSang(null);
                                    factorRH = null;
                                }
                                paisNacimiento = (s.getPaisNacimiento() != null ? new Pais(s.getPaisNacimiento()) : null);
                                deptoNacimiento = (s.getDeptoNacimiento() != null ? new Depto(s.getDeptoNacimiento()) : null);
                                mpioNacimiento = (s.getMpioNacimiento() != null ? new Mpio(s.getMpioNacimiento()) : null);
                                corregNacimiento = (s.getCorregNacimiento() != null ? new Correg(s.getCorregNacimiento()) : null);

                                if (rcn.getPaisNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito() != null
                                        && rcn.getMpioNacimientoInscrito() != null) {
                                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class
                                    );
                                    Mpio m;

                                    if (rcn.getMpioNacimientoInscrito().getCodMpio().longValue() <= 3) {
                                        m = daoMpio.find("Mpio.findByLugar",
                                                new String[]{"pais", "depto", "mpio"},
                                                new Pais(s.getPaisNacimiento()),
                                                new Depto(s.getDeptoNacimiento()),
                                                s.getMpioNacimiento());
                                    } else {
                                        m = daoMpio.find(s.getMpioNacimiento());
                                    }

                                    if (m != null) {
                                        mpioNacimiento = (new Mpio(m.getCodMpio()));

                                    }
                                }

                                if (s.getDeptoNacimiento() != null && s.getMpioNacimiento() != null
                                        && s.getCorregNacimiento() != null && s.getCorregNacimiento().intValue() >= 0) {
                                    JpaGenericController<Correg> daoCorreg
                                            = new JpaGenericController<Correg>(Correg.class
                                            );

                                    Correg correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg",
                                            new String[]{"depto", "mpio", "codCorreg"},
                                            s.getDeptoNacimiento(),
                                            s.getMpioNacimiento(),
                                            s.getCorregNacimiento());

                                    corregNacimiento = correg != null ? new Correg(s.getCorregNacimiento()) : null;
                                }
                            }
                        }

                        if (codigoError != 1) {
                            boolean existeRegistro = false;

                            String nombres = "";
                            String apellidos = "";
                            String serial = "";
                            String fechaIns = "";
                            String oficinaReg = "";

                            List<SircRCNNuip> sircRCN = null;

                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                                SircGenericController<SircRCNNuip> daoSircRCNNuip
                                        = new SircGenericController<SircRCNNuip>(SircRCNNuip.class,
                                                this.oficina, this.usuario);
                                sircRCN = daoSircRCNNuip.findQuery("SircRCNNuip.findByNUIPNumerico",
                                        new String[]{"nUIPNumerico"}, rcn.getNumeroDocIdentidadInscrito());
                            } else {
                                try {
                                    sircRCN = ConsultarWebServiceRCN.buscarNuipSircRCN(rcn.getNumeroDocIdentidadInscrito());
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                            "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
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

                                        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class
                                        );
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
                                            = new SircGenericController<SircRCNNip>(SircRCNNip.class,
                                                    this.oficina, this.usuario);
                                    sircRCNNip = daoSircRCNNip.findQuery("SircRCNNip.findByNip",
                                            new String[]{"nip"}, rcn.getNumeroDocIdentidadInscrito());
                                } else {
                                    try {
                                        sircRCNNip = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(rcn.getNumeroDocIdentidadInscrito());
                                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                        LOG.log(Level.SEVERE, null, ex);
                                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                                "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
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

                                            JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class
                                            );
                                            Oficina o = daoOficina.find(s.getCodOficina());

                                            oficinaReg = o != null ? o.getDescripcion().trim() : s.getCodOficina() != null ? s.getCodOficina() : "";
                                            break;

                                        }
                                    }
                                }
                            }

                            if (!existeRegistro) {
                                JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class
                                );
                                NumDocValidations val = new NumDocValidations();
                                String num = val.completarNumDoc(esNuip ? PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") : "", rcn.getNumeroDocIdentidadInscrito());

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

                                mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "exprcn.val.error.existercn",
                                        rcn.getNumeroDocIdentidadInscrito(),
                                        nombres.trim(),
                                        apellidos.trim(),
                                        serial.trim(),
                                        fechaIns.trim(),
                                        (oficinaReg != null ? oficinaReg.trim() : ""));

                                mensajeError = mensajeError.replace("\\n\\", "<br/>");
                                hayError = true;
                                codigoError = 6;
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("limpiarNumDocInscrito();");
                            }
                        }
                    }

                    if (hayError) {
                        if (codigoError == 1) {
                            mensajeError = mensajeError.replace("\\n\\", "<br/>");
                            if (validacionNuip) {
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "asignacion.nuip.msg",
                                        rcn.getNumeroDocIdentidadInscrito()
                                ));
                                RequestContext.getCurrentInstance().update("mainForm:idMensajeRCNNoEncontradoInscrito");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionNoEncontradoInscrito();");
                            }else{
                                RequestContext.getCurrentInstance().update("mainForm:idNoEncontradoInscritoConsulta");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionInscritoConsulta();");
                            }
                            if (validacionNuip)rcn.setNumeroDocIdentidadInscrito(null);
                            errorInscritoPadres = true;
                        } else {
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionInscrito();");
                        }

                    } else if (esRCN || esNIP) {
                        if (!Utilidades.isEmptyOrNullable(mensajeError)) {
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionInscrito();");
                            codigoError = 0;
                            inconRrcnNumdocinscrito = false;
                        }
                        
                    } else if (esNuip || esTI) {
                        rcn.setPrimerNombreInscrito(nombre1 != null ? nombre1 : "");
                        rcn.setSegundoNombreInscrito(nombre2 != null ? nombre2 : "");
                        rcn.setPrimerApellidoInscrito(apellido1 != null ? apellido1 : "");
                        rcn.setSegundoApellidoInscrito(apellido2 != null ? apellido2 : "");
                        rcn.setParticulaInscrito(particula);
                        rcn.setFechaNacimientoInscrito(fechaNacimiento);
                        rcn.setHoraNacimientoInscrito(horaNacimiento);
                        rcn.setSexo(sexo);
                        GrupoSang sangreInscrito = null;
                        GrupoSang grp = new GrupoSang(null, null);
                        rcn.setGrupoSang(grp);
                        sangreInscrito = new GrupoSang(new GrupoSangPK());
                        sangreInscrito.getGrupoSangPK().setGrupoSang(grupoSanguineo);
                        rcn = validarGrupoSangre(rcn, sangreInscrito);
                        rcn.getGrupoSang().getGrupoSangPK().setGrupoSang(grupoSanguineo);
                        rcn.getGrupoSang().getGrupoSangPK().setFactorRh(factorRH);
                        sangreInscrito.getGrupoSangPK().setFactorRh(factorRH);
                        rcn = validarFactorSangre(rcn, sangreInscrito);
                        rcn.setPaisNacimientoInscrito(paisNacimiento);
                        rcn.setDeptoNacimientoInscrito(deptoNacimiento);
                        rcn.setMpioNacimientoInscrito(mpioNacimiento);
                        rcn.setCorregNacimientoInscrito(corregNacimiento);
                        rcn.setPrimeraNacionalidadInscrito(primeraNacionalidad);
                        if (!particula.isEmpty() && this.particulaBase != null && !particula.equals(this.particulaBase)) {
                            ParticulaDAO daoParticula = new ParticulaDAO();
                            Particula p = daoParticula.buscarParticula(Integer.parseInt(particula));
                            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "rrcn.val.inscrito.particula",
                                    rcn.getNumeroDocIdentidadInscrito(),
                                    p.getPARDescr()
                            );
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionInscrito();");
                        }
                        Rcn rcn2 = new Rcn();
                        rcn2.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                        rcn2.setPrimerApellidoInscrito(apellido1);
                        rcn2.setParticulaInscrito(particula);
                        rcn2.setSegundoApellidoInscrito(apellido2);
                        rcn2.setPrimerNombreInscrito(nombre1);
                        rcn2.setSegundoNombreInscrito(nombre2);
                        rcn2.setSexo(rcn.getSexo() != null ? rcn.getSexo() : null);
                        rcn2.setGrupoSang(rcn.getGrupoSang() != null && factorRH != null
                                ? new GrupoSang(String.valueOf(rcn.getGrupoSang()), factorRH) : null);
                        rcn2.setFechaNacimientoInscrito(fechaNacimiento != null
                                ? fechaNacimiento
                                : rcn.getFechaNacimientoInscrito());
                        rcn2.setPaisNacimientoInscrito(rcn.getPaisNacimientoInscrito() != null ? rcn.getPaisNacimientoInscrito() : null);
                        rcn2.setDeptoNacimientoInscrito(rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito() : null);
                        rcn2.setMpioNacimientoInscrito(rcn.getMpioNacimientoInscrito() != null ? rcn.getMpioNacimientoInscrito() : null);
                        rcn2.setCorregNacimientoInscrito(rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito() : null);

                        reemplazoRCN = rcn2;
                    }
                }
            } else {
                if (rcn.getNumeroDocIdentidadInscrito() == null || rcn.getNumeroDocIdentidadInscrito().isEmpty()) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcn.error.numdocinscrito"
                    );
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else if (!rcn.getNumeroDocIdentidadInscrito().matches("\\d+")) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc"
                    );
                    mensajeError += ": ";
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numero"
                    );
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");

                } else {
                    JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                    );
                    Ani a = daoAni.find(Long.parseLong(rcn.getNumeroDocIdentidadInscrito()));

                    if (a != null) {

                        String nombre1 = a.getANINombre1();
                        String nombre2 = a.getANINombre2() != null ? a.getANINombre2() : "";
                        String apellido1 = a.getANIApellido1();
                        String apellido2 = a.getANIApellido2() != null ? a.getANIApellido2() : "";
                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rrcn.val.numdoc.inscrito.ani",
                                rcn.getNumeroDocIdentidadInscrito(),
                                nombre1,
                                nombre2,
                                apellido1,
                                apellido2
                        );
                        mensajeError = mensajeError.replace("\\n", "<br/>");
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionInscrito();");
                    } else {
                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rrcn.val.numdoc.inscrito.ani",
                                rcn.getNumeroDocIdentidadInscrito()
                        );
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionInscrito();");
                    }

                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoInscrito", ex);
            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.numdoc",
                    rcn.getNumeroDocIdentidadInscrito()
            );
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }

        return rcn;
    }

    /**
     * Método que realiza búsqueda y validación del declarante ingresado en el registro.
     * @param rcn objeto rcn.
     * @param item item reemplazo rcn.
     * @return Objeto Rcn.
     */
    public Rcn validarDocumentoDeclarante(Rcn rcn, int item) {
        String mensaje = "";
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);
        NumDocValidations n = new NumDocValidations(this.currentLocale);

        try {
            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()))
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()))) {
                if (!rcn.getNumDocIdentidadDeclarante().matches("\\d+")) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc.numerico.implicado", getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.declarante")
                    );
                } else if (!n.validarNumDocClase(String.valueOf(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc())), String.valueOf(rcn.getNumDocIdentidadDeclarante()))) {
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("limpiarNumDocDeclarante();");
                    RequestContext.getCurrentInstance().update("mainForm:denuncNat_docIdentidad");
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "label.declarante");
                    mensajeError += ": " + n.getMsgResultado();
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    daoValidaciones
                            = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                            );
                    FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, VALIDO_DOCUMENTO_TEXTO, String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()));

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
                        Class[] types = new Class[]{String.class
                        };
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, String.valueOf(rcn.getNumDocIdentidadDeclarante()));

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

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                        );
                                        ClaseDoc c = daoClase.find(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()));

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.estinvalido"));

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class
                                        );
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            c.getDescripcion().trim(),
                                            String.valueOf(rcn.getNumDocIdentidadDeclarante()),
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

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                        );
                                        ClaseDoc c = daoClase.find(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()));

                                        formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.edadinvalida"));

                                        Object[] argumentosMensaje = {
                                            c.getDescripcion().trim(),
                                            String.valueOf(rcn.getNumDocIdentidadDeclarante()),
                                            validacion.getContenido().trim()
                                        };

                                        mensaje = formatter.format(argumentosMensaje);
                                    }
                                }
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;
                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                            );
                            ClaseDoc c = daoClase.find(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()));

                            formatter.applyPattern(mensajesError.getString("exprcn.val.error.declarante.noexiste"));

                            Object[] argumentosMensaje = {
                                c.getDescripcion().trim(),
                                rcn.getNumDocIdentidadDeclarante()
                            };

                            mensaje = formatter.format(argumentosMensaje);
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("limpiarNumDocDeclarante();");
                            RequestContext.getCurrentInstance().update("mainForm:denuncNat_docIdentidad");
                        }

                        if (hayError) {
                            mensajeError = mensaje;
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionInscrito();");
                        } else {
                            rcn.setPrimerNombreDeclarante(nombre1 != null ? nombre1 : "");
                            rcn.setSegundoNombreDeclarante(nombre2 != null ? nombre2 : "");
                            rcn.setPrimerApellidoDeclarante(apellido1 != null ? apellido1 : "");
                            rcn.setSegundoApellidoDeclarante(apellido2 != null ? apellido2 : "");
                            rcn.setParticulaDeclarante(particula);

                        }
                    } else {
                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc"
                        );
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionInscrito();");

                    }
                }
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equals(String.valueOf(rcn.getClaseDocIdentidadDeclarante().getClaseDoc()))) {
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                );
                ClaseDoc c = dao.find(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").toUpperCase());
                mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "rrcm.val.error.clasedoc.cambiarclase",
                        getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rrcm.val.error.clasedoc.cambiarclase.denunciante"),
                        c != null && c.getDescripcion() != null ? c.getDescripcion() : ""
                );
                RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionInscrito();");
            } else if (!rcn.getNumDocIdentidadDeclarante().matches("^[A-Za-z0-9]*$")) {
                mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "rerror.validar.numdoc.invalido.implicado",
                        getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante")
                );
                RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionInscrito();");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoDeclarante", ex);

            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.numdoc"
            );
            mensajeError += ": ";
            mensajeError += ex.getMessage();
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }

        return rcn;
    }

    /**
     * Método que realiza búsqueda y validación de la información ingresada en
     * la pestaña de padres.
     * @param rcn objeto rcn actual.
     * @param identificadorPadre caracter que identifica al padre o madre del inscrito.
     * @param item item reemplazo rcn.
     * @return Objeto Rcn.
     */
    public Rcn validarDocumentoPadres(Rcn rcn, Character identificadorPadre, int item) {
        String claseDoc = "";
        String numDoc = "";
        String mensaje = "";
        errorInscritoPadres = false;
        if(sexoPadre == null)sexoPadre="";
        if(sexoMadre == null)sexoMadre="";
        char identificadorMadreAux = PropertyGetter.getConfigProperty("IDENTIFICADOR_MADRE").charAt(0);
        char identificadorPadreAux = PropertyGetter.getConfigProperty("IDENTIFICADOR_PADRE").charAt(0);
        if (identificadorPadre.equals(identificadorMadreAux)) {
            if (rcn.getClaseDocIdentidadMadre() != null && !rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("")) {
                claseDoc = rcn.getClaseDocIdentidadMadre().getClaseDoc();
            }
            numDoc = String.valueOf(rcn.getNumDocIdentidadMadre());
        } else if (identificadorPadre.equals(identificadorPadreAux)) {
            if (rcn.getClaseDocIdentidadPadre() != null && !rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")) {
                claseDoc = rcn.getClaseDocIdentidadPadre().getClaseDoc();
            }
            numDoc = String.valueOf(rcn.getNumeroDocIdentidadPadre());
        }

        NumDocValidations n = new NumDocValidations(this.currentLocale);
        try {
            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(claseDoc)
                    || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(claseDoc)) {
                if (!numDoc.matches("\\d+")) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc.numerico.implicado",
                            identificadorPadre.equals(identificadorMadreAux) ? getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.madre") : getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.padre")
                    );
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else if (!n.validarNumDocClase(claseDoc, numDoc)) {
                    contexto = RequestContext.getCurrentInstance();
                    if(identificadorPadre.equals(identificadorPadreAux)){
                        contexto.execute("limpiarNumDocPadre();");
                        RequestContext.getCurrentInstance().update("mainForm:datosPadre_numeroDocumento");
                    }
                    if(identificadorPadre.equals(identificadorMadreAux)){
                        contexto.execute("limpiarNumDocMadre();");
                        RequestContext.getCurrentInstance().update("mainForm:datosMadre_numeroDocumento");
                    }
                    mensajeError = identificadorPadre.equals(identificadorMadreAux) ? getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.madre") : getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.padre");
                    mensajeError += ": ";
                    mensajeError += n.getMsgResultado();
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    FormularioValidaciones validacion;

                    daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, VALIDO_DOCUMENTO_TEXTO, claseDoc);

                    if (validacion != null) {
                        String nombre1 = "";
                        String nombre2 = "";
                        String apellido1 = "";
                        String apellido2 = "";
                        Date fechaNac = null;
                        String particula = this.particulaBase;
                        Pais primeraNacionalidad = null;
                        String sexo = "";

                        boolean hayError = false;
                        boolean existeDoc = false;

                        String estadoActual;
                        boolean tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class
                        };
                        Method method = this.getClass().getMethod(metodo, types);
                        Object object = method.invoke(this, numDoc);

                        if (object != null) {
                            if (object instanceof Ani) {
                                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "dato", "campo"},
                                        0, ESTADOS_TEXTO, VALIDOS_TEXTO);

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
                                            if ((identificadorPadre.equals(identificadorMadreAux) && ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO")))
                                                    || (identificadorPadre.equals(identificadorPadreAux) && ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO")))) {
                                                sexoValidado = true;
                                            }
                                        }

                                        if (sexoValidado == false) {
                                            ResourceBundle msg = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                                            mensaje = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                    "padres.sexo.invalido",
                                                    identificadorPadre.equals(identificadorMadreAux) ? getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.madre") : getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.padre"));
                                        }

                                        nombre1 = ani.getANINombre1();
                                        nombre2 = ani.getANINombre2();
                                        apellido1 = ani.getANIApellido1();
                                        apellido2 = ani.getANIApellido2();
                                        particula = ani.getPARId() != null && !ani.getPARId().toString().isEmpty() ? ani.getPARId().toString() : this.particulaBase;
                                        if (ani.getANIFchNacimiento() != null) {
                                            fechaNac = ani.getANIFchNacimiento();
                                        }
                                        sexo = ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? ani.getANISexo() : "";

                                        if (ani.getPais() != null && ani.getPais() > 0) {
                                            Pais pais = buscarPaisAni(Integer.parseInt(ani.getPais().toString()));
                                            primeraNacionalidad = pais != null ? pais : null;
                                        } else {
                                            primeraNacionalidad = null;
                                        }
                                    } else {
                                        hayError = true;

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                        );
                                        ClaseDoc c = daoClase.find(claseDoc);
                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class
                                        );
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                        mensaje = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                identificadorPadre.equals(identificadorMadreAux) ? "exprcn.val.error.madre.estinvalido" : "exprcn.val.error.padre.estinvalido",
                                                c.getDescripcion().trim(),
                                                numDoc,
                                                vigencia.getVIGDescr(),
                                                " "+getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "alerta.complemento.vigencia")
                                        );
                                        contexto = RequestContext.getCurrentInstance();
                                        if (identificadorPadre.equals(identificadorMadreAux)) {
                                            contexto.execute("limpiarNumDocMadre();");
                                        } else if (identificadorPadre.equals(identificadorPadreAux)) {
                                            contexto.execute("limpiarNumDocPadre();");
                                        }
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
                                    sexo = sircTI.getSexo();
                                    if (sircTI.getFechaNacimiento() != null) {
                                        fechaNac = sircTI.getFechaNacimiento();
                                    }
                                    primeraNacionalidad = buscarPaisAni(CODIGO_PAIS_COLOMBIA);
                                }
                            }

                            if (!existeDoc) {
                                hayError = true;

                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                );
                                ClaseDoc c = daoClase.find(claseDoc);
                                mensaje = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        identificadorPadre.equals(identificadorMadreAux) ? "exprcn.val.error.madre.noexiste" : "exprcn.val.error.padre.noexiste",
                                        c.getDescripcion().trim(),
                                        numDoc
                                );
                                errorInscritoPadres = true;
                                if (identificadorPadre.equals(identificadorMadreAux)) {
                                    mensajeError = mensaje;
                                    RequestContext.getCurrentInstance().update("mainForm:idMensajeRCNNoEncontradoMadre");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("limpiarNumDocMadre();");
                                    contexto.execute("modalValidacionNoEncontradoMadre();");
                                    RequestContext.getCurrentInstance().update("modalValidacionNoEncontradoMadre();");
                                    rcn.setNumDocIdentidadMadre(null);
                                    return rcn;
                                }else if(identificadorPadre.equals(identificadorPadreAux)){
                                    mensajeError = mensaje;
                                    RequestContext.getCurrentInstance().update("mainForm:idMensajeRCNNoEncontradoPadre");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("limpiarNumDocPadre();");
                                    contexto.execute("modalValidacionNoEncontradoPadre();");
                                    RequestContext.getCurrentInstance().update("modalValidacionNoEncontradoPadre();");
                                    rcn.setNumeroDocIdentidadPadre(null);
                                    return rcn;
                                }
                            }
                        }

                        if (hayError) {
                            mensajeError = mensaje;
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionInscrito();");
                        } else {
                            if (identificadorPadre.equals(identificadorMadreAux)) {
                                rcn.setPrimerNombreMadre(nombre1 != null ? nombre1 : "");
                                rcn.setSegundoNombreMadre(nombre2 != null ? nombre2 : "");
                                rcn.setPrimerApellidoMadre(apellido1 != null ? apellido1 : "");
                                rcn.setSegundoApellidoMadre(apellido2 != null ? apellido2 : "");
                                rcn.setParticulaMadre(particula);
                                rcn.setPrimeraNacionalidadMadre(primeraNacionalidad != null ? primeraNacionalidad : null);
                                sexoMadre = sexo;
                                fechaNacimientoMadre = fechaNac;
                            } else if (identificadorPadre.equals(identificadorPadreAux)) {
                                rcn.setPrimerNombrePadre(nombre1 != null ? nombre1 : "");
                                rcn.setSegundoNombrePadre(nombre2 != null ? nombre2 : "");
                                rcn.setPrimerApellidoPadre(apellido1 != null ? apellido1 : "");
                                rcn.setSegundoApellidoPadre(apellido2 != null ? apellido2 : "");
                                rcn.setPrimeraNacionalidadPadre(primeraNacionalidad != null ? primeraNacionalidad : null);
                                sexoPadre = sexo;
                                fechaNacimientoPadre = fechaNac;
                            }
                        }
                    } else {
                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc"
                        );
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionInscrito();");

                    }
                }
            } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equals(claseDoc) && !Utilidades.isEmptyOrNullable(numDoc)) {
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                );
                ClaseDoc c = dao.find(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").toUpperCase());

                mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "rrcm.val.error.clasedoc.cambiarclase",
                        getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                (identificadorPadre.equals(identificadorMadreAux)
                                        ? "rrcm.val.error.clasedoc.cambiarclase.madre"
                                        : "rrcm.val.error.clasedoc.cambiarclase.padre")),
                        c != null && c.getDescripcion() != null ? c.getDescripcion() : ""
                );
                RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionInscrito();");
                if (identificadorPadre.equals(identificadorMadreAux)) {
                    contexto.execute("limpiarNumDocMadre();");
                } else if (identificadorPadre.equals(identificadorPadreAux)) {
                    contexto.execute("limpiarNumDocPadre();");
                }
            } else if (!numDoc.matches("^[A-Za-z0-9]*$")) {
                mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "error.validar.numdoc.invalido.implicado",
                        getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                (identificadorPadre.equals(identificadorMadreAux)
                                        ? "label.madre"
                                        : "label.padre"))
                );
                RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionInscrito();");
            } else {
//                resultado.append("{\"e\":0,\"msg\":\"\",\"data\":\"\"}");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoPadres", ex);
            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.numdoc");
            mensajeError += ": ";
            mensajeError += ex.getMessage();
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }

        return rcn;
    }

    /**
     * Método que realiza búsqueda en ANI de la información ingresada en el
     * formulario.
     * @param nuip nuip a buscar.
     * @return Objeto Ani.
     */
    public Ani buscarDocumentoAni(String nuip) {
        JpaGenericController<Ani> daoAni = new JpaGenericController<>(Ani.class
        );
        Ani ani = daoAni.find(Long.parseLong(nuip));

        if (ani != null) {
            return ani;
        }

        return new Ani(null);
    }

    /**
     * Método que realiza búsqueda de país con el Código del país de ANI.
     * @param codPais codigo del pais.
     * @return Objeto Pais.
     */
    public Pais buscarPaisAni(Integer codPais) {
        daoPais = new JpaGenericController<>(Pais.class
        );
        Pais pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        return pais;
    }

    /**
     * Método que realiza búsqueda de los datos de la oficina.
     * @param codOficina codigo de la oficina.
     * @return Objeto Oficina.
     */
    public Oficina consultarOficina(String codOficina) {
        JpaGenericController<Oficina> dao = new JpaGenericController<>(Oficina.class
        );
        Oficina datoOficina = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codOficina);

        if (datoOficina.getTipoOficina() == null) {
            Oficina oficina = dao.find(datoOficina.getCodOficina());

            return oficina;
        }
        return datoOficina;
    }

    /**
     * Método que realiza búsqueda de los datos de la oficina.
     * @param rcn objeto rcn actual.
     * @param sangreInscrito objeto grupo sanguíneo y factor RH.
     * @return Objeto Oficina.
     */
    public Rcn validarGrupoSangre(Rcn rcn, GrupoSang sangreInscrito) {
        try {
            if (rcn.getGrupoSang().getGrupoSangPK().getFactorRh() != null) {
                if (!validarSangre(rcn.getGrupoSang())) {
                    rcn.getGrupoSang().getGrupoSangPK().setFactorRh(null);
                    requeridoFactorRh = true;
                }
            }
             
            if (sangreInscrito.getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NA")) 
                    || sangreInscrito.getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NI"))) {
                rcn.getGrupoSang().getGrupoSangPK().setFactorRh("");
                requeridoFactorRh = false;
            } else if (sangreInscrito.getGrupoSangPK().getGrupoSang() != null) {
                requeridoFactorRh = true;
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return rcn;
    }

    /**
     * Método que realiza validacion si el tipo de grupo sanguíneo y factor RH
     * ingresados son validos.
     * @param rcn objeto rcn actual.
     * @param sangreInscrito objeto grupo sanguíneo y factor RH.
     * @return Objeto Rcn.
     */
    public Rcn validarFactorSangre(Rcn rcn, GrupoSang sangreInscrito) {
        try {
            if (sangreInscrito.getGrupoSangPK().getGrupoSang() != null) {
                if (!validarSangre(sangreInscrito)) {
                    rcn.getGrupoSang().getGrupoSangPK().setGrupoSang(null);
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return rcn;
    }

    /**
     * Método que realiza la búsqueda del nombre del funcionario que autoriza.
     * @param oficina datos de oficina.
     * @return String.
     */
    public String obtenerNombreFuncionarioAutoriza(Oficina oficina) {
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
        String CodOficina;
        if (oficina.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().isEmpty()) {
            CodOficina = oficina.getCodOficinaAutoriza();
        } else {
            CodOficina = oficina.getCodOficina();
        }

        Firmahuelladigital firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, PropertyGetter.getConfigProperty("OPCION_SI"));     
        if (firmaFuncionario == null) {
            if (oficina.getFuncionarioResponsable() == null) {
                return "";
            } else {
                return oficina.getFuncionarioResponsable();
            }
        }

        String nombre = firmaFuncionario.getPrimerNombre() != null ? firmaFuncionario.getPrimerNombre() + " " : "";
        nombre += firmaFuncionario.getSegundoNombre() != null ? firmaFuncionario.getSegundoNombre() + " " : "";
        nombre += firmaFuncionario.getPrimerApellido() != null ? firmaFuncionario.getPrimerApellido() + " " : "";
        nombre += firmaFuncionario.getSegundoApellido() != null ? firmaFuncionario.getSegundoApellido() + " " : "";

        return nombre;
    }

    /**
     * Consultar el tipo de evnto RCX.
     * @param codigoTipoEventoRCx código del tipo de evento RCX.
     * @return Tipo de evento consultado.
     */
    public TipoEventoRCx consultarTipoEventoRCx(String codigoTipoEventoRCx) {
        JpaGenericController<TipoEventoRCx> dao = new JpaGenericController<>(TipoEventoRCx.class
        );
        TipoEventoRCx tipoEventoRCx = dao.find(codigoTipoEventoRCx);
        return tipoEventoRCx;
    }

    /**
     * Consultar el estado del registro por código.
     * @param codigoEstado Codigo del estado a buscar.
     * @return Objeto tipo Estados.
     */
    public Estados consultarEstados(String codigoEstado) {
        JpaGenericController<Estados> dao = new JpaGenericController<>(Estados.class
        );
        Estados estados = dao.find(codigoEstado);
        return estados;
    }

    /**
     * Método que valida la vigencia del inscrito.
     * @param rcn Objeto Rcn.
     * @param item item rcn.
     * @return Objeto Rcn.
     */
    public Rcn validarVigencia(Rcn rcn, int item) {
        StringBuilder resultado = new StringBuilder();

        String mensaje = "";
        String numDoc = "";
        Date fchNac = null;
        numDoc = rcn.getNumeroDocIdentidadInscrito();
        fchNac = rcn.getFechaNacimientoInscrito();
        NumDocValidations n = new NumDocValidations(this.currentLocale);

        try {
            if (!Utilidades.isEmptyOrNullable(numDoc) && fchNac != null) {
                int mayorEdad = ValidarInscritoMayorEdad(fchNac);

                if (!numDoc.matches("\\d+")) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc.numerico.implicado",
                            (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.declarante")));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    daoValidaciones
                            = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                            );
                    FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, VALIDO_DOCUMENTO_TEXTO, CEDULA_DE_CIUDADANIA);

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
                        Class[] types = new Class[]{String.class
                        };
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

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                        );

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class
                                        );
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.estinvalido",
                                                numDoc,
                                                vigencia.getVIGDescr(),
                                                " uno valido para el proceso");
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

                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class
                                        );
                                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.edadinvalida",
                                                numDoc,
                                                validacion.getContenido().trim());
                                    }
                                }
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;
                            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.noexiste",
                                                numDoc);
                        }
                    }
                }
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoDeclarante", ex);
            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.numdoc");
            mensajeError += ": " + ex.getMessage();
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }
        return rcn;
    }

    /**
     * Método que valida si el inscrito es mayor de edad
     * @param fchNac fecha de nacimiento. 
     * @return Integer
     */
    public Integer ValidarInscritoMayorEdad(Date fchNac) {
        JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<>(FormularioValidaciones.class);
        FormularioValidaciones frm;

        int mayor = 1;
        Date fechaActual = new Date();
        Calendar c = Calendar.getInstance();

        frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                new String[]{"idItem", "dato", "campo"},
                new Integer(0), V_EDAD, MAYOR_TEXTO);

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
     * Método que valida la información del registro y muestra las
     * inconsistencias del registro.
     * @param docAntAReemplazar documento autentico a reemplazar.
     * @param docAntOriginal documento original.
     * @param rcn objeto rcn actual.
     * @param motivosReemplazoSelected motivos de reemplazo seleccionados.
     * @return Objeto Rcn.
     */
    public Rcn validarFormularioPresentar(String docAntAReemplazar, String docAntOriginal,
            Rcn rcn, List<Integer> motivosReemplazoSelected) {
        try {
            mensajeError = "";
            errorInscritoPadres = false;
            NumDocValidations n = new NumDocValidations(this.currentLocale);
            editMap = new HashMap<>();
            Map<String, List> tempParam = new HashMap<>();
            tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
            List<TipoAntecedenteNotaRCx> toFind = this.daoTipoAntecedenteNotaRCx.findByAttributeByOrValues(tempParam, null);
            tempParam.clear();
            List toQuery = new ArrayList();
            toQuery.add(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"));
            tempParam.put("tipo", toQuery);
            toQuery = new ArrayList();
            toQuery.add(COD_TIPO_REGISTRO_NACIMIENTO);
            tempParam.put("tipoRC", toQuery);
            Boolean tipoEventoRc = Boolean.TRUE;
            List<Notas> notas = new ArrayList<>();
            for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                if (tipoEventoRc) {
                    toQuery = new ArrayList();
                    toQuery.add(tipoAntecedenteNotaRCx.getTipoEventoRCx());
                    tempParam.put("tipoEventoRCx", toQuery);
                    tipoEventoRc = Boolean.FALSE;
                }
                notas.add(tipoAntecedenteNotaRCx.getCodNota());
            }
            tempParam.put("nota", notas);
            List<DatosFormularioNota> temp = this.daoDatosFormularioNota.findByAttributeByOrValues(tempParam, null);
            for (DatosFormularioNota daoDatosFormularioNota1 : temp) {
                this.editMap.put(daoDatosFormularioNota1.getCampo(), daoDatosFormularioNota1);
            }

            List<DatosFormularioNota> campos;

            JpaGenericController<FormularioEvento> daoFrmEvento = new JpaGenericController<>(FormularioEvento.class);
            FormularioEvento frmEvento = daoFrmEvento.find("FormularioEvento.findTipoRCEnvento",
                    new String[]{"tipoRC", "codTipoEventoRCx"},
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));

            if (frmEvento != null) {
                JpaGenericController<FormularioValidaciones> daoFrmVal                
                        = new JpaGenericController<>(FormularioValidaciones.class);
                FormularioValidaciones frmVal;
                List<FormularioValidaciones> validaciones;

                JpaGenericController<DatosFormularioNota> daoCampos
                        = new JpaGenericController<>(DatosFormularioNota.class);

                campos = daoCampos.findQuery("DatosFormularioNota.findByEventoNota",
                        new String[]{"tipoRC", "tipoEventoRCx", "notas"},
                        frmEvento.getTipoRC(), frmEvento.getTipoEventoRCx(), notas);

                if (campos != null && !campos.isEmpty()) {
                    notasMotivos = new ArrayList<>();
                    notasObligatoriasRRCN = new ArrayList<>();

                    for (DatosFormularioNota d : campos) {
                        if (d.getTipo().equals(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"))) {
                            //Edición.
                            if (d.getCampo() != null) {
//                                sesion.setAttribute(d.getCampo(), true);

                                if (d.getCampo().equals("hNotasRRCN")) {
                                    //notas opcionales
                                    List<TipoEventoRCx> tipoEventosRCx = new ArrayList<>();
                                    tipoEventosRCx.add(new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")));
                                    tipoEventosRCx.add(new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));

                                    List<String> docAntecedentes = new ArrayList<>();
                                    docAntecedentes.add(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente());//docAntecedentes.add(docAntOriginal);
                                    docAntecedentes.add(docAntAReemplazar);

                                    JpaGenericController<Notas> daoNotas = new JpaGenericController<>(Notas.class
                                    );

                                    notasForCorreccion = daoNotas.findQuery("Notas.findByIdDocAntecedentesRCEventos",
                                            new String[]{"tipoRC", "tipoEventosRCx", "codTipoDocAntecedente", "aplica"},
                                            PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                                            tipoEventosRCx,
                                            docAntecedentes,
                                            Boolean.TRUE);

                                    if (notasNuevasList != null) {
                                        notasNuevasList.clear();
                                    }
                                    if (listadoNotasDTO != null) {
                                        listadoNotasDTO.clear();
                                    }
                                    NotasDTO a = new NotasDTO();
                                    if (listadoNotasDTO == null || listadoNotasDTO.size() == 0) {
                                        listadoNotasDTO = a.getListNotasDTO(getNotasForCorreccion());
                                    }
                                    if (!listadoNotasDTO.isEmpty() || listadoNotasDTO != null) {
                                        for (NotasDTO notasDTO : listadoNotasDTO) {
                                            if (notasDTO.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                                                notasDTO.getNota().setDescripcionUsuario(PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS"));
                                                notasDTO.setHabilitadoText(true);
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (d.getTipo().equals(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_VALIDACION"))) {
                            // Validación
                            if (d.getCampo() != null) {
                                if (d.getCampo().equals("docAnt")) {
                                    frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                                            new String[]{"idItem", "dato", "campo"},
                                            itemReemplazoRcn, d.getCampo(), docAntAReemplazar);

                                    if (frmVal != null && frmVal.getContenido() != null) {
                                        for (String campo : frmVal.getContenido().split(",")) {
//                                            sesion.setAttribute(campo, true);
                                        }
                                    } else {
                                        frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                                                new String[]{"idItem", "dato", "campo"},
                                                itemReemplazoRcn, PropertyGetter.getConfigProperty("NOTA_TEXTO"),PropertyGetter.getConfigProperty("OTRO_TEXTO"));

                                        if (frmVal != null && frmVal.getContenido() != null) {
                                            JpaGenericController<Notas> daoNotas = new JpaGenericController<>(Notas.class
                                            );
                                            Notas notaBusqueda = null;

                                            for (String nota : frmVal.getContenido().split(",")) {
                                                notaBusqueda = daoNotas.find(Integer.parseInt(nota));

                                                if (n != null) {
                                                    notasObligatoriasRRCN.add(notaBusqueda);
                                                }
                                            }

                                            if (n != null) {
                                                Object[] argumentosMensaje = {
                                                    d.getNota().getDescripcionNota()
                                                };
                                            }
                                        }
                                    }

                                    validaciones = daoFrmVal.findQuery("FormularioValidaciones.findByFormularioDato",
                                            new String[]{"idItem", "dato"},
                                            itemReemplazoRcn, "M_" + String.valueOf(d.getNota().getCodNota()));

                                    if (validaciones != null && !validaciones.isEmpty()) {
                                        String[] camposLimpiar;

                                        for (FormularioValidaciones f : validaciones) {
                                            if (f.getContenido() != null) {
                                                camposLimpiar = f.getContenido().split(",");
                                                for (String s : camposLimpiar) {
//                                                    sesion.setAttribute(s, true);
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
                        Notas nota;

                        if (notasMotivos.size() > 1) {
                            for (int i = 0; i < notasMotivos.size() - 1; i++) {
                                for (int j = i + 1; j < notasMotivos.size(); j++) {
                                    if (notasMotivos.get(i).getDescripcionNota().compareTo(notasMotivos.get(j).getDescripcionNota()) > 0) {
                                        nota = notasMotivos.get(i);
                                        notasMotivos.set(i, notasMotivos.get(j));
                                        notasMotivos.set(j, nota);
                                    }
                                }
                            }
                        }
                        notasMotivos.forEach(e -> {
                            if (e.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                                e.setDescripcionUsuario(PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS"));
                                e.setEditable(false);
                            }
                        });
                    }

                    if (!notasObligatoriasRRCN.isEmpty()) {
                        Notas nota;

                        if (notasObligatoriasRRCN.size() > 1) {
                            for (int i = 0; i < notasObligatoriasRRCN.size() - 1; i++) {
                                for (int j = i + 1; j < notasObligatoriasRRCN.size(); j++) {
                                    if (notasObligatoriasRRCN.get(i).getDescripcionNota().compareTo(notasObligatoriasRRCN.get(j).getDescripcionNota()) > 0) {
                                        nota = notasObligatoriasRRCN.get(i);
                                        notasObligatoriasRRCN.set(i, notasObligatoriasRRCN.get(j));
                                        notasObligatoriasRRCN.set(j, nota);
                                    }
                                }
                            }
                        }
                    }
                }
                NumDocValidations nD = new NumDocValidations(this.currentLocale);
//                
                //Si la identificacion no es nui para cambio de sexo o correccion de feca de nacimiento no editar nuip
                if (notas.indexOf(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CAMBIO_SEXO")))) >= 0
                        || notas.indexOf(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORR_FECHA_HORA_NAC")))) >= 0) {
                    if (rcn.getNumeroDocIdentidadInscrito() != null && rcn.getNumeroDocIdentidadInscrito().length() != 11) {
//                        sesion.removeAttribute("hIdInscritoRRCN");
                    } 
                }
                StringBuilder camposInconsistencia = new StringBuilder();
                String campo;
                boolean error;

                if (rcn.getCamposInconsistencia() != null) {
                    camposInconsistencia.append(rcn.getCamposInconsistencia());
                }

                //Se validan los campos obligatorios.
                //Inscrito
                if (rcn.getClaseDocIdentidadInscrito() == null) {
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "label.inscrito");
                    mensajeError += ": ";
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.clasedoc")));
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"));
                } //sesion.getAttribute("hIdInscritoRRCN")
                else if (!this.editMap.containsKey("hIdInscritoRRCN")
                        && (rcn.getNumeroDocIdentidadInscrito() == null || rcn.getNumeroDocIdentidadInscrito().trim().isEmpty())) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "label.inscrito"));
                    mensajeError += (": ");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.numdoc"))));
                }
                if (!this.editMap.containsKey("hNombresInscritoRRCN")) {

                    if (rcn.getPrimerApellidoInscrito() == null || rcn.getPrimerApellidoInscrito().isEmpty()) {
                        campo = "label.apellido1";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOI"));
                    } else if (rcn.getPrimerNombreInscrito() == null || rcn.getPrimerNombreInscrito().isEmpty()) {
                        campo = "label.nombre1";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREI"));
                    }
                }
                if (!this.editMap.containsKey("hFchNacRRCN")
                        && rcn.getFechaNacimientoInscrito() == null) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "label.inscrito"));
                    mensajeError += (": ");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.fecha.nacimiento"))));
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_FCHNACI"));
                }

                //Se validan los campos con referencias
                //Inscrito
                if (rcn.getClaseDocIdentidadInscrito() != null && rcn.getClaseDocIdentidadInscrito().getClaseDoc() != null
                        && (rcn.getClaseDocIdentidadInscrito().getDescripcion() == null || rcn.getClaseDocIdentidadInscrito().getDescripcion().isEmpty())) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "label.inscrito"));
                    mensajeError += (": ");
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim()));
                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCI"));
                    }

                    rcn.setClaseDocIdentidadInscrito(new ClaseDoc(PropertyGetter.getConfigProperty("OTRO")));
                }
                if (rcn.getClaseDocIdentidadInscrito() != null) {
                    if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito())
                            || !nD.validarNumDocClase(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito())
                            || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (nD.getMsgResultado());
                        errorInscritoPadres = true;
                    }
                }
                //Grupo Sanguíneo
                if (!this.editMap.containsKey("hGrupoSangRRCN")) {
                    if (rcn.getGrupoSang() != null && rcn.getGrupoSang().getEquivalenciaSirc() != null && !rcn.getGrupoSang().getEquivalenciaSirc().isEmpty()
                            && (rcn.getGrupoSang().getGrupoSangPK() == null
                            || ((rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() == null || rcn.getGrupoSang().getGrupoSangPK().getGrupoSang().isEmpty())
                            && (rcn.getGrupoSang().getGrupoSangPK().getFactorRh() == null || rcn.getGrupoSang().getGrupoSangPK().getFactorRh().isEmpty())))) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.gruposang.indefinido", rcn.getGrupoSang().getEquivalenciaSirc()));
                        habilitaCampoGrupoSanguineo = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GS"));
                    } else if (rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.gruposanguineo"))));
                        habilitaCampoGrupoSanguineo = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GS"));
                    }
                }
                //Sexo
                if (!this.editMap.containsKey("hSexoRRCN")) {
                    if (rcn.getSexo() != null && rcn.getSexo().getCodSexo() != null
                            && rcn.getSexo().getDescripcion() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.sexo.indefinido", rcn.getSexo().getCodSexo()));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GENEROI"));
                    } else if (rcn.getSexo() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.sexo"))));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_GENEROI"));
                    }
                }
                //Lugar Nacimiento
                if (!this.editMap.containsKey("hLugNacRRCN")) {
                    Pais p = rcn.getPaisNacimientoInscrito();
                    Depto d = rcn.getDeptoNacimientoInscrito();
                    Mpio m = rcn.getMpioNacimientoInscrito();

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
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        habilitaCampoLugarNacimiento = true;
                    }

                    if (rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getCodCorreg() != 0
                            && (rcn.getCorregNacimientoInscrito().getDescripcion() == null || rcn.getCorregNacimientoInscrito().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.correg.indefinido", rcn.getCorregNacimientoInscrito().getCodCorreg()));
                        habilitaCampoLugarNacimiento = true;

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
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.lugar.indefinido", p != null ? (p.getDescripcion() != null ? p.getDescripcion() : String.valueOf(p.getCodPais())) : "null",
                                d != null ? d.getCodDepto() == 0 ? d.getCodDepto() : (d.getDescripcion() != null ? d.getDescripcion() : String.valueOf(d.getCodDepto())) : "null",
                                String.valueOf(m.getCodMpio())));
                        habilitaCampoLugarNacimiento = true;
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_MPIONI"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_MPIONI"));
                        }
                    } else if (d != null
                            && (d.getDescripcion() == null || d.getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.dpto.indefinido", String.valueOf(d.getCodDepto())));
                        habilitaCampoLugarNacimiento = true;

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_DPTONI"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_DPTONI"));
                        }
                    } else if (p != null && p.getCodPais() != 0
                            && (p.getDescripcion() == null || p.getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.pais.indefinido", String.valueOf(p.getCodPais())));
                        habilitaCampoLugarNacimiento = true;

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAISNI"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAISNI"));
                        }
                    }
                }
                //Inscrito: nacionalidades
                if (!this.editMap.containsKey("hNacionalidadInsRRCN")) {
                    if (rcn.getPrimeraNacionalidadInscrito() != null
                            && (rcn.getPrimeraNacionalidadInscrito().getDescripcion() == null || rcn.getPrimeraNacionalidadInscrito().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad1.indefinido", String.valueOf(rcn.getPrimeraNacionalidadInscrito().getCodPais())));
                        habilitaCampoNacionalidadInscrito = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADI"));
                    } else if (rcn.getPrimeraNacionalidadInscrito() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.nacionalidad.primera"))));
                        habilitaCampoNacionalidadInscrito = true;
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADI"));
                    }
                    if (rcn.getSegundaNacionalidadInscrito() != null
                            && (rcn.getSegundaNacionalidadInscrito().getDescripcion() == null || rcn.getSegundaNacionalidadInscrito().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.inscrito"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad2.indefinido", String.valueOf(rcn.getSegundaNacionalidadInscrito().getCodPais())));
                        habilitaCampoNacionalidadInscrito = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADI"));
                    }
                }
                //Filiación
                if (!this.editMap.containsKey("hFiliacionRRCN")) {
                    if (rcn.getTipoFiliacion() != null
                            && (rcn.getTipoFiliacion().getDescripcion() == null || rcn.getTipoFiliacion().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.filiacion.indefinido", rcn.getTipoFiliacion().getCodTipoFiliacion()));
                        habilitaCampoTipoFiliacion = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TIPOFILIACION"));
                    } else if (rcn.getTipoFiliacion() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.tipo.filiacion"))));
                        habilitaCampoTipoFiliacion = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TIPOFILIACION"));
                    }
                }

                //Padres
                if (!this.editMap.containsKey("hIdPadresRRCN")) {
                    //Madre
                    if (rcn.getClaseDocIdentidadMadre() != null && rcn.getClaseDocIdentidadMadre().getClaseDoc() != null
                            && (rcn.getClaseDocIdentidadMadre().getDescripcion() == null || rcn.getClaseDocIdentidadMadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.madre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadMadre().getClaseDoc().trim()));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"));
                    }

//                    formatter.applyPattern(mensajes.getString("error.validar.campo.vacio"));
                    if (rcn.getClaseDocIdentidadMadre() == null) {
                        campo = "label.clasedoc";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.madre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCM"));
                        }
                    } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                        error = false;

                        if (rcn.getNumDocIdentidadMadre() == null || rcn.getNumDocIdentidadMadre().trim().isEmpty()) {
                            campo = "label.numdoc";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                        }

                        if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadMadre().getClaseDoc(), rcn.getNumDocIdentidadMadre())
                                || !nD.validarNumDocClase(rcn.getClaseDocIdentidadMadre().getClaseDoc(), rcn.getNumDocIdentidadMadre())
                                || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadMadre().getClaseDoc(), rcn.getNumDocIdentidadMadre())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (nD.getMsgResultado());
                            error = false;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                            }
                        }

                        if (rcn.getPrimerApellidoMadre() == null || rcn.getPrimerApellidoMadre().isEmpty()) {
                            error = true;
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"));
                        }

                        if (rcn.getPrimerNombreMadre() == null || rcn.getPrimerNombreMadre().isEmpty()) {
                            error = true;
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"));

                        }

                        if (!error && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                            JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                            );
                            Ani a = daoAni.find(Long.parseLong(rcn.getNumDocIdentidadMadre()));

                            if (a != null && a.getANISexo() != null) {
                                setSexoMadre(a.getANISexo());
                            }
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())
                            && rcn.getNumDocIdentidadMadre() != null && !rcn.getNumDocIdentidadMadre().trim().isEmpty()) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.madre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.clasedoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCM"));
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())
                            && ((rcn.getPrimerApellidoMadre() != null && !rcn.getPrimerApellidoMadre().isEmpty())
                            || (rcn.getPrimerNombreMadre() != null && !rcn.getPrimerNombreMadre().isEmpty())
                            || rcn.getPrimeraNacionalidadMadre() != null)) {
                        if (rcn.getPrimerApellidoMadre() == null || rcn.getPrimerApellidoMadre().isEmpty()) {
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOM"));
                            }
                        }

                        if (rcn.getPrimerNombreMadre() == null || rcn.getPrimerNombreMadre().isEmpty()) {
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREM"));
                            }
                        }
                    }

                    //Padre
                    if (rcn.getClaseDocIdentidadPadre() != null && rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                            && (rcn.getClaseDocIdentidadPadre().getDescripcion() == null || rcn.getClaseDocIdentidadPadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.padre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadPadre().getClaseDoc().trim()));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"));
                    }

                    if (rcn.getClaseDocIdentidadPadre() == null) {
                        campo = "label.clasedoc";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.padre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCP"));
                        }
                    } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                        error = false;

                        if (rcn.getNumeroDocIdentidadPadre() == null || rcn.getNumeroDocIdentidadPadre().trim().isEmpty()) {
                            error = true;
                            campo = "label.numdoc";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                        }

                        if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre())
                                || !nD.validarNumDocClase(rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre())
                                || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (nD.getMsgResultado());
                            error = false;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                            }
                        }
                        if (rcn.getPrimerApellidoPadre() == null || rcn.getPrimerApellidoPadre().isEmpty()) {
                            error = true;
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"));
                            }
                        }
                        if (rcn.getPrimerNombrePadre() == null || rcn.getPrimerNombrePadre().isEmpty()) {
                            error = true;
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"));

                            }
                        }

                        if (!error && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                            JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                            );
                            Ani a = daoAni.find(Long.parseLong(rcn.getNumeroDocIdentidadPadre()));

                            if (a != null && a.getANISexo() != null) {
                                setSexoPadre(a.getANISexo());
                            }
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())
                            && rcn.getNumeroDocIdentidadPadre() != null && !rcn.getNumeroDocIdentidadPadre().trim().isEmpty()) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.padre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.clasedoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCP"));
                        }
                    } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())
                            && ((rcn.getPrimerApellidoPadre() != null && !rcn.getPrimerApellidoPadre().isEmpty())
                            || (rcn.getPrimerNombrePadre() != null && !rcn.getPrimerNombrePadre().isEmpty())
                            || rcn.getPrimeraNacionalidadPadre() != null)) {
                        if (rcn.getPrimerApellidoPadre() == null || rcn.getPrimerApellidoPadre().isEmpty()) {
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOP"));
                            }
                        }

                        if (rcn.getPrimerNombrePadre() == null || rcn.getPrimerNombrePadre().isEmpty()) {
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));

                            }
                        }
                    }
                } else {
                    if (rcn.getClaseDocIdentidadMadre() != null
                            && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                        );
                        Ani a = daoAni.find(Long.parseLong(rcn.getNumDocIdentidadMadre()));

                        if (a != null && a.getANISexo() != null) {
                            setSexoMadre(a.getANISexo());

                        }
                    }

                    if (rcn.getClaseDocIdentidadPadre() != null
                            && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                        );
                        Ani a = daoAni.find(Long.parseLong(rcn.getNumeroDocIdentidadPadre()));

                        if (a != null && a.getANISexo() != null) {
                            setSexoPadre(a.getANISexo());
                        }
                    }
                }

                //Nacionalidad Madre
                if (!this.editMap.containsKey("hNacionalidadMadreRRCN")) {
                    //Madre
                    if (rcn.getPrimeraNacionalidadMadre() != null
                            && (rcn.getPrimeraNacionalidadMadre().getDescripcion() == null || rcn.getPrimeraNacionalidadMadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.madre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad1.indefinido", String.valueOf(rcn.getPrimeraNacionalidadMadre().getCodPais())));
                        habilitaCampoPrimeraNacionalidadMadre = true;
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                    }

                    if (rcn.getSegundaNacionalidadMadre() != null
                            && (rcn.getSegundaNacionalidadMadre().getDescripcion() == null || rcn.getSegundaNacionalidadMadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.madre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad2.indefinido", String.valueOf(rcn.getSegundaNacionalidadMadre().getCodPais())));
                        habilitaCampoSegundaNacionalidadMadre = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADM"));
                    }

                    if (rcn.getClaseDocIdentidadMadre() != null) {
                        if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())
                                && rcn.getPrimeraNacionalidadMadre() == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            habilitaCampoPrimeraNacionalidadMadre = true;
                            habilitaCampoSegundaNacionalidadMadre = true;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                            }
                        } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc())
                                && ((rcn.getPrimerApellidoMadre() != null && !rcn.getPrimerApellidoMadre().isEmpty())
                                || (rcn.getPrimerNombreMadre() != null && !rcn.getPrimerNombreMadre().isEmpty()))
                                && rcn.getPrimeraNacionalidadMadre() == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.madre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            habilitaCampoPrimeraNacionalidadMadre = true;
                            habilitaCampoSegundaNacionalidadMadre = true;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                            }
                        }
                    }
                }

                //Nacionalidad Padre
                if (!this.editMap.containsKey("hNacionalidadPadreRRCN")) {
                    if (rcn.getPrimeraNacionalidadPadre() != null
                            && (rcn.getPrimeraNacionalidadPadre().getDescripcion() == null || rcn.getPrimeraNacionalidadPadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.padre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad1.indefinido", String.valueOf(rcn.getPrimeraNacionalidadPadre().getCodPais())));
                        habilitaCampoPrimeraNacionalidadPadre = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADP"));
                    }

                    if (rcn.getSegundaNacionalidadPadre() != null
                            && (rcn.getSegundaNacionalidadPadre().getDescripcion() == null || rcn.getSegundaNacionalidadPadre().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.padre"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.nacionalidad2.indefinido", String.valueOf(rcn.getSegundaNacionalidadPadre().getCodPais())));
                        habilitaCampoSegundaNacionalidadPadre = true;

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_SNACIONALIDADP"));
                    }

                    if (rcn.getClaseDocIdentidadPadre() != null) {
                        if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())
                                && rcn.getPrimeraNacionalidadPadre() == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            habilitaCampoPrimeraNacionalidadPadre = true;
                            habilitaCampoSegundaNacionalidadPadre = true;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNACIONALIDADM"));
                            }
                        } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc())
                                && ((rcn.getPrimerApellidoPadre() != null && !rcn.getPrimerApellidoPadre().isEmpty())
                                || (rcn.getPrimerNombrePadre() != null && !rcn.getPrimerNombrePadre().isEmpty()))
                                && rcn.getPrimeraNacionalidadPadre() == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.padre"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            habilitaCampoPrimeraNacionalidadPadre = true;
                            habilitaCampoSegundaNacionalidadPadre = true;

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBREP"));
                            }
                        }
                    }
                }

                //Declarante
                if (!this.editMap.containsKey("hDeclaranteRRCN")) {
                    //Tipo de declarante
                    if (rcn.getTipoDeclarante() != null && !rcn.getTipoDeclarante().toString().isEmpty()
                            && !rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))
                            && !rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.declarante.indefinido", rcn.getTipoDeclarante()));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTE"));
                    } else if (rcn.getTipoDeclarante() == null || rcn.getTipoDeclarante().toString().trim().isEmpty()) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.declarante"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.tipo.denunciante"))));
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTE"));
                    }

                    if (rcn.getTipoDeclarante() != null && !rcn.getTipoDeclarante().toString().isEmpty()) {
                        if (rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))
                                && rcn.getTipoDeclaranteJuridico() == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.declarante"));
                            mensajeError += (": ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "label.tipo.denunciante.juridico"))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTEJURIDICO"));
                        } else if (rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                            if (rcn.getClaseDocIdentidadDeclarante() == null) {
                                campo = "label.clasedoc";
                                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.declarante"));
                                mensajeError += (": ");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                campo))));
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"));
                            } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadDeclarante().getClaseDoc())
                                    && (rcn.getNumDocIdentidadDeclarante() == null || rcn.getNumDocIdentidadDeclarante().isEmpty())) {
                                campo = "label.numdoc";
                                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.declarante"));
                                mensajeError += (": ");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                campo))));
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                            }

                            if (rcn.getClaseDocIdentidadDeclarante() != null) {
                                if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante())
                                        || !nD.validarNumDocClase(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante())
                                        || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante())) {
                                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "label.declarante"));
                                    mensajeError += (": ");
                                    mensajeError += (nD.getMsgResultado());
                                    error = false;

                                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"))) {
                                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                                    }
                                }

                                if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadDeclarante().getClaseDoc())
                                        && rcn.getNumDocIdentidadDeclarante() != null && !rcn.getNumDocIdentidadDeclarante().isEmpty()) {
                                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "label.declarante"));
                                    mensajeError += (": ");
                                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "error.validar.numdoc.clasedoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")));
                                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"))) {
                                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCD"));
                                    }
                                }
                            }
                            if (rcn.getPrimerApellidoDeclarante() == null || rcn.getPrimerApellidoDeclarante().isEmpty()) {
                                campo = "label.apellido1";
                                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.declarante"));
                                mensajeError += (": ");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                campo))));
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOD"));
                            }

                            if (rcn.getPrimerNombreDeclarante() == null || rcn.getPrimerNombreDeclarante().isEmpty()) {
                                campo = "label.nombre1";
                                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "label.declarante"));
                                mensajeError += (": ");
                                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                campo))));
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRED"));
                            }
                        }
                    }

                    if (rcn.getClaseDocIdentidadDeclarante() != null && rcn.getClaseDocIdentidadDeclarante().getClaseDoc() != null
                            && (rcn.getClaseDocIdentidadDeclarante().getDescripcion() == null || rcn.getClaseDocIdentidadDeclarante().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.declarante"));
                        mensajeError += (": ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim()));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCD"));

                        }
                    }

                    //Declarante juridico
                    if (rcn.getTipoDeclaranteJuridico() != null) {
                        JpaGenericController<TipoDeclaranteJuridico> daoDclJ = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class
                        );
                        TipoDeclaranteJuridico t = daoDclJ.find(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

                        if (t == null) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.declarante.juridico.indefinido", rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_TDECLARANTEJURIDICO"));
                        }
                    }
                }
                // TO DO Se deja este código comentado con el propósito si en el futuro vuelven a integrar la información de testigos.
                //Testigos
                if (!this.editMap.containsKey("hTestigosRRCN")) {
                    if (rcn.getClaseDocIdentidadTestigo1() != null && rcn.getClaseDocIdentidadTestigo2() != null) {
                        if ((PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc())
                                || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc()))
                                && !(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc())
                                || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                            campo = "2";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.testigo.claseinvalida", campo));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                        } else if (!(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc())
                                || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc()))
                                && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc())
                                || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                            campo = "1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.testigo.claseinvalida", campo));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo1() != null && rcn.getClaseDocIdentidadTestigo1().getClaseDoc() != null
                            && (rcn.getClaseDocIdentidadTestigo1().getDescripcion() == null || rcn.getClaseDocIdentidadTestigo1().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.testigo"));
                        mensajeError += (" 1: ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim()));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo2() != null && rcn.getClaseDocIdentidadTestigo2().getClaseDoc() != null
                            && (rcn.getClaseDocIdentidadTestigo2().getDescripcion() == null || rcn.getClaseDocIdentidadTestigo2().getDescripcion().isEmpty())) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.testigo"));
                        mensajeError += (" 2: ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.clasedoc.indefinido", rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim()));

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo1() == null) {
                        campo = "label.clasedoc";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.testigo"));
                        mensajeError += (" 1: ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                        }
                    } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc())
                            && !PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc())) {
                        if (rcn.getNumDocIdentidadTestigo1() == null || rcn.getNumDocIdentidadTestigo1().trim().isEmpty()) {
                            campo = "label.numdoc";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 1: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT1"));
                            }
                        }

                        if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1())
                                || !nD.validarNumDocClase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1())
                                || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 1: ");
                            mensajeError += (nD.getMsgResultado());
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT1"));
                        }

                        if (rcn.getPrimerApellidoTestigo1() == null || rcn.getPrimerApellidoTestigo1().isEmpty()) {
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 1: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOT1"));
                        }

                        if (rcn.getPrimerNombreTestigo1() == null || rcn.getPrimerNombreTestigo1().isEmpty()) {
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 1: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRET1"));
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo1() != null
                            && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo1().getClaseDoc()))) {
                        if ((rcn.getNumDocIdentidadTestigo1() != null && !rcn.getNumDocIdentidadTestigo1().trim().isEmpty())
                                || (rcn.getPrimerApellidoTestigo1() != null && !rcn.getPrimerApellidoTestigo1().trim().isEmpty())
                                || (rcn.getSegundoApellidoTestigo1() != null && !rcn.getSegundoApellidoTestigo1().trim().isEmpty())
                                || (rcn.getPrimerNombreTestigo1() != null && !rcn.getPrimerNombreTestigo1().trim().isEmpty())
                                || (rcn.getSegundoNombreTestigo1() != null && !rcn.getSegundoNombreTestigo1().trim().isEmpty())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio.requerido", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "label.testigo"))));
                            mensajeError += (" 1 ");
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo2() == null) {
                        campo = "label.clasedoc";
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "label.testigo"));
                        mensajeError += (" 2: ");
                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        campo))));
                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_CLASEDOCT2"));
                        }
                    } else if (!PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc())
                            && !PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc())) {
                        if (rcn.getNumDocIdentidadTestigo2() == null || rcn.getNumDocIdentidadTestigo2().trim().isEmpty()) {
                            campo = "label.numdoc";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 2: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"));
                        }

                        if (!nD.validarNumDocClaseTipoDato(rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2())
                                || !nD.validarNumDocClase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2())
                                || !nD.validarNumDocClaseMax(rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 2: ");
                            mensajeError += (nD.getMsgResultado());
                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_NUMDOCT2"));
                            }
                        }

                        if (rcn.getPrimerApellidoTestigo2() == null || rcn.getPrimerApellidoTestigo2().isEmpty()) {
                            campo = "label.apellido1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 2: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PAPELLIDOT2"));
                        }

                        if (rcn.getPrimerNombreTestigo2() == null || rcn.getPrimerNombreTestigo2().isEmpty()) {
                            campo = "label.nombre1";
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 2: ");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.campo.vacio", (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            campo))));
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCN_PNOMBRET2"));
                        }
                    }

                    if (rcn.getClaseDocIdentidadTestigo2() != null
                            && (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc())
                            || PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(rcn.getClaseDocIdentidadTestigo2().getClaseDoc()))) {
                        if ((rcn.getNumDocIdentidadTestigo2() != null && !rcn.getNumDocIdentidadTestigo2().trim().isEmpty())
                                || (rcn.getPrimerApellidoTestigo2() != null && !rcn.getPrimerApellidoTestigo2().trim().isEmpty())
                                || (rcn.getSegundoApellidoTestigo2() != null && !rcn.getSegundoApellidoTestigo2().trim().isEmpty())
                                || (rcn.getPrimerNombreTestigo2() != null && !rcn.getPrimerNombreTestigo2().trim().isEmpty())
                                || (rcn.getSegundoNombreTestigo2() != null && !rcn.getSegundoNombreTestigo2().trim().isEmpty())) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.testigo"));
                            mensajeError += (" 2");
                        }
                    }
                }
                validaciones = daoFrmVal.findQuery("FormularioValidaciones.findByFormularioDato",
                        new String[]{"idItem", "dato"},
                        itemReemplazoRcn, PropertyGetter.getConfigProperty("INCON_TEXTO"));

                if (validaciones != null && !validaciones.isEmpty()) {
                    List<String> listaReconfirmar;

                    for (FormularioValidaciones f : validaciones) {
                        if (f.getContenido() != null) {
                            listaReconfirmar = Arrays.asList(f.getContenido().split(","));
                            for (Notas no : notas) {
                                if (listaReconfirmar.contains(no.getCodNota().toString())) {
                                    break;
                                }
                            }
                        }
                    }
                }

                frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        itemReemplazoRcn, PropertyGetter.getConfigProperty("VALIDO_TEXTO"), PropertyGetter.getConfigProperty("NAFS_TEXTO"));

                
                if (frmVal != null && frmVal.getContenido() != null) {
                    List<String> listaReconfirmar = Arrays.asList(frmVal.getContenido().split(","));

                    for (Notas no : notas) {
                        if (listaReconfirmar.contains(no.getCodNota().toString())) {
                            validarNAFS = false;
                            break;
                        }
                    }
                }

                frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDato",
                        new String[]{"idItem", "dato"},
                        itemReemplazoRcn, PropertyGetter.getConfigProperty("MOTIVO_TEXTO"));
                
                if (frmVal != null && frmVal.getContenido() != null) {
                    List<String> listaMotivos = Arrays.asList(frmVal.getCampo().split(","));

                    for (Notas no : notas) {
                        if (listaMotivos.contains(no.getCodNota().toString())) {
//                            sesion.setAttribute("Antecedente", frmVal.getContenido());
                            break;
                        }
                    }
                }

                for (Notas no : notas) {
                    if (no.getCodNota().toString().equals(PropertyGetter.getConfigProperty("LEGITIMACION"))
                            || no.getCodNota().toString().equals(PropertyGetter.getConfigProperty("RECONOCIMIENTO_PATERNO_O_MATERNO"))
                            || no.getCodNota().toString().equals(PropertyGetter.getConfigProperty("IMPUGNACION"))) {
//                        sesion.setAttribute("legitimacionRRCN", Boolean.TRUE);
//                        sesion.setAttribute("excluirFiliacionRRCN", PropertyGetter.getConfigProperty("FILIACION_LEGITIMO"));

                        break;
                    }
                }

                rcn.setCamposInconsistencia(camposInconsistencia.toString());

                if (rcn.getClaseDocIdentidadInscrito() == null) {
                    rcn.setClaseDocIdentidadInscrito(new ClaseDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION")));
                }
            } else {
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                throw new Exception(mensajesError.getString("error.validar.reemplazo.campos.editables"));
            }
            if (!mensajeError.equals("") || !mensajeError.isEmpty()) {
                RequestContext.getCurrentInstance().update("mainForm:idMensajesInconsistencias");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalMensajesInconsistencias();");

            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return rcn;
    }

    /**
     * Método que realiza la grabación del registro.
     * @param rcn objeto rcn actual.
     * @param oldrcn objeto rcn antiguo.
     * @param asignarNuip asignación de NUIP.
     * @return Objeto Rcn.
     */
    public boolean grabarRegistroReemplazoRCN(Rcn rcn, Rcn oldrcn, Boolean asignarNuip) {
        boolean grabado = false;
        CtrlAsignarNUIP ctrlAsignarNUIP = null;
        JpaGenericController<Rcn> daoRcn = new JpaGenericController<>(Rcn.class);
        NumDocValidations n = new NumDocValidations(this.currentLocale);

        this.mensajeError = "";

        try {
            /**
             * Se obtienen las clases de documentos.
             */
            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<>(ClaseDoc.class);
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
             * Se obtiene la oficina.
             */
            if (rcn.getCodOficina() != null && rcn.getCodOficina().getTipoOficina() == null) {
                JpaGenericController<Oficina> dao = new JpaGenericController<>(Oficina.class
                );
                Oficina oficina = dao.find(rcn.getCodOficina().getCodOficina());
                rcn.setCodOficina(oficina);

            }
            /**
             * Sexo
             */
            if (rcn.getSexo() != null
                    && rcn.getSexo().getCodSexo() != null && !rcn.getSexo().getCodSexo().toString().isEmpty()) {
                JpaGenericController<Sexo> dao = new JpaGenericController<>(Sexo.class
                );
                Sexo sexo = dao.find(rcn.getSexo().getCodSexo());
                rcn.setSexo(sexo);
            } else {
                rcn.setSexo(null);

            }
            /**
             * Grupo Sanguineo
             */
            if (rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null) {
                JpaGenericController<GrupoSang> dao = new JpaGenericController<>(GrupoSang.class);
                GrupoSang grupoSang = dao.find(rcn.getGrupoSang().getGrupoSangPK());

                if (grupoSang == null) {
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.gruposanguineo.invalido"));
                    return false;
                }

                rcn.setGrupoSang(grupoSang);
            } else {
                rcn.setGrupoSang(null);

            }
            /**
             * País
             */
            if (rcn.getPaisNacimientoInscrito() != null
                    && rcn.getPaisNacimientoInscrito().getCodPais() != null && rcn.getPaisNacimientoInscrito().getCodPais().intValue() > 0) {
                JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
                Pais pais = dao.find(rcn.getPaisNacimientoInscrito().getCodPais());
                rcn.setPaisNacimientoInscrito(pais);
            } else {
                rcn.setPaisNacimientoInscrito(null);

            }
            /**
             * Departamento
             */
            if (rcn.getDeptoNacimientoInscrito() != null
                    && rcn.getDeptoNacimientoInscrito().getCodDepto() != null && rcn.getDeptoNacimientoInscrito().getCodDepto().shortValue() > -1) {
                JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
                Depto oficina = dao.find(rcn.getDeptoNacimientoInscrito().getCodDepto());
                rcn.setDeptoNacimientoInscrito(oficina);
            } else {
                rcn.setDeptoNacimientoInscrito(null);

            }
            /**
             * Municpio
             */
            if (rcn.getMpioNacimientoInscrito() != null
                    && rcn.getMpioNacimientoInscrito().getCodMpio() != null && rcn.getMpioNacimientoInscrito().getCodMpio().intValue() > 0) {
                JpaGenericController<Mpio> dao = new JpaGenericController<>(Mpio.class);
                Mpio mpio = dao.find(rcn.getMpioNacimientoInscrito().getCodMpio());
                rcn.setMpioNacimientoInscrito(mpio);
            } else {
                rcn.setMpioNacimientoInscrito(null);

            }
            /**
             * Corregimiento
             */
            if (rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getIdCorreg().longValue() > 0) {
                JpaGenericController<Correg> dao = new JpaGenericController<>(Correg.class);
                Correg correg = dao.find(rcn.getCorregNacimientoInscrito().getIdCorreg());
                rcn.setCorregNacimientoInscrito(correg);
            } else {
                rcn.setCorregNacimientoInscrito(null);

            }
            /**
             * TipoDeclaranteJuridico
             */
            if (rcn.getTipoFiliacion() != null && rcn.getTipoFiliacion().getCodTipoFiliacion() != null) {
                JpaGenericController<TipoFiliacion> dao = new JpaGenericController<>(TipoFiliacion.class);
                TipoFiliacion tipoFiliacion = dao.find(rcn.getTipoFiliacion().getCodTipoFiliacion());
                rcn.setTipoFiliacion(tipoFiliacion);
            } else {
                rcn.setTipoFiliacion(null);
            
            }
            /**
             * TipoDeclaranteJuridico
             */
            if (rcn.getTipoDeclaranteJuridico() != null
                    && rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null && !rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<>(TipoDeclaranteJuridico.class);
                TipoDeclaranteJuridico tipoDeclaranteJuridico = dao.find(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                rcn.setTipoDeclaranteJuridico(tipoDeclaranteJuridico);
            } else {
                rcn.setTipoDeclaranteJuridico(null);

            }
            /**
             * TipoDocAntecedente
             */
            if (rcn.getTipoDocAntecedente() != null
                    && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().toString().isEmpty()) {
                JpaGenericController<TipoDocAntecedente> dao = new JpaGenericController<>(TipoDocAntecedente.class);
                TipoDocAntecedente docAntecedente = dao.find(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente());
                rcn.setTipoDocAntecedente(docAntecedente);
            } else {
                rcn.setTipoDocAntecedente(null);

            }
            /**
             * Estado
             */
            if (rcn.getEstadoProceso() != null
                    && rcn.getEstadoProceso().getCodEstados() != null && !rcn.getEstadoProceso().getCodEstados().isEmpty()) {
                JpaGenericController<Estados> dao = new JpaGenericController<>(Estados.class);
                Estados estados = dao.find(rcn.getEstadoProceso().getCodEstados());
                rcn.setEstadoProceso(estados);
            } else {
                rcn.setEstadoProceso(null);
            }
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
            if (!asignarNuip && inconRrcnNumdocinscrito) {
                validarInconsistencia = (Boolean) inconRrcnNumdocinscrito;
                Rcn rRCNInscritoOrg = reemplazoRCN;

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

            if (!asignarNuip && (Rcn.class
                    .getSimpleName().equals(tipoDatoRRCN)
                    || SircRCNNuip.class
                            .getSimpleName().equals(tipoDatoRRCN))
                    && (inconRrcnSexo)
                    || (inconRrcnGr)
                    || (inconRrcnFn)) {
                boolean validarInscrito = false;
                this.mensajeError = "";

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

                            JpaGenericController<GrupoSang> dao = new JpaGenericController<>(GrupoSang.class );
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
                    if (this.mensajeError == null || this.mensajeError.isEmpty()) {

                        mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                "rrcn.val.serial.doc.noexiste",
                        rcn.getNumeroDocIdentidadInscrito()));
                    }

                    throw new Exception(this.mensajeError);
                }

                //Sexo
                if (inconRrcnSexo && validarInscrito) {
                    validarInconsistencia = inconRrcnSexo;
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
                if (inconRrcnGr == false
                        && validarInscrito) {
                    validarInconsistencia = inconRrcnGr;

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
                if (inconRrcnFn
                        && validarInscrito) {
                    validarInconsistencia = inconRrcnFn;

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
            if (inconRrcnPadres) {
                validarInconsistencia = inconRrcnPadres;

                /**
                 * Madre
                 */
                if (validarInconsistencia && rcn.getClaseDocIdentidadMadre() != null && rcn.getNumDocIdentidadMadre() != null
                        && rcn.getPrimerApellidoMadre() != null && !rcn.getPrimerApellidoMadre().isEmpty()
                        && rcn.getPrimerNombreMadre() != null && !rcn.getPrimerNombreMadre().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasMadre(rcn);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresMadre(hayInconsistencia);
                    } else {
                        throw new Exception(mensajeError);
                    }
                }

                /**
                 * Padre
                 */
                if (validarInconsistencia && rcn.getClaseDocIdentidadPadre() != null && rcn.getNumeroDocIdentidadPadre() != null
                        && rcn.getPrimerApellidoPadre() != null && !rcn.getPrimerApellidoPadre().isEmpty()
                        && rcn.getPrimerNombrePadre() != null && !rcn.getPrimerNombrePadre().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasPadre(rcn);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresPadre(hayInconsistencia);
                    } else {
                        throw new Exception(mensajeError);
                    }
                }
            }

            //Declarante
            if (inconRrcnDeclarante) {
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

                validarInconsistencia = inconRrcnDeclarante;

                if (validarInconsistencia && rcn.getClaseDocIdentidadDeclarante() != null && rcn.getNumDocIdentidadDeclarante() != null
                        && rcn.getPrimerApellidoDeclarante() != null && !rcn.getPrimerApellidoDeclarante().isEmpty()
                        && rcn.getPrimerNombreDeclarante() != null && !rcn.getPrimerNombreDeclarante().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasDeclarante(rcn);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresDenunciante(hayInconsistencia);
                    } else {
                        throw new Exception(mensajeError);
                    }
                }
            }

            /**
             * Testigos
             */
            if (inconRrcnTestigos) {
                validarInconsistencia = inconRrcnTestigos;

                if (validarInconsistencia && rcn.getClaseDocIdentidadTestigo1() != null && rcn.getNumDocIdentidadTestigo1() != null
                        && rcn.getPrimerApellidoTestigo1() != null && !rcn.getPrimerApellidoTestigo1().isEmpty()
                        && rcn.getPrimerNombreTestigo1() != null && !rcn.getPrimerNombreTestigo1().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasTestigo1(rcn);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresTestigo1(hayInconsistencia);
                    } else {
                        throw new Exception(mensajeError);
                    }
                }

                if (validarInconsistencia && rcn.getClaseDocIdentidadTestigo2() != null && rcn.getNumDocIdentidadTestigo2() != null
                        && rcn.getPrimerApellidoTestigo2() != null && !rcn.getPrimerApellidoTestigo2().isEmpty()
                        && rcn.getPrimerNombreTestigo2() != null && !rcn.getPrimerNombreTestigo2().isEmpty()) {
                    Boolean hayInconsistencia = this.verificarInconsistenciasTestigo2(rcn);

                    if (hayInconsistencia != null) {
                        rcn.setInconsistenciaNombresTestigo2(hayInconsistencia);
                    } else {
                        throw new Exception(mensajeError);

                    }
                }
            }
            /**
             * ****************************************************************************************************************************************
             */

            JpaGenericController<Estados> daoEstados = new JpaGenericController<Estados>(Estados.class
            );
            rcn.setEstadoProceso(daoEstados.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));

            //Se obtiene el tipo de evento rcx.
            JpaGenericController<FormularioEvento> daoFormulario
                    = new JpaGenericController<FormularioEvento>(FormularioEvento.class
                    );
            FormularioEvento frm
                    = daoFormulario.find("FormularioEvento.findByIdItem",
                            new String[]{"idItem"}, itemReemplazoRcn);
            rcn.setTipoEventoRCx(frm.getTipoEventoRCx());
            rcn.setFechaYHoraGrabacion(new Date());

            //
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            MessageFormat formatter = new MessageFormat("", currentLocale);
          
            Object[] argumentosMensaje = {
                Utilidades.lpad(oldrcn.getSerial(), Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC")), "0"),
                oldrcn.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(oldrcn.getFechaInscripcion(), DateOperations.DATE_FORMAT_DDMMYYYY) : "",};

            BigInteger nuip = null;

            if (asignarNuip) {
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip inicio. {0} con rcn {1}.", new Object[]{rcn.getUsuario(), rcn.getIdRCN()});

                ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
                List<BigInteger> listaNuipSirc = new ArrayList<>();
                nuip = ctrlAsignarNUIP.asignarNuip(rcn.getCodOficina(), currentLocale, listaNuipSirc, rcn.getUsuario());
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
                if (Rcn.class
                        .getSimpleName().equals(tipoDatoRRCN)) {
                    oldrcn.setEstadoProceso(invalido);
                    oldrcn.setFechaYHoraGrabacion(rcn.getFechaYHoraGrabacion());
                    oldrcn.setUsuario(rcn.getUsuario());
                    oldrcn.setIpUsuario(rcn.getIpUsuario());
                    oldrcn.setUsuarioAnulacion(rcn.getUsuario());
                    oldrcn.setFechaAnulacion(new Date());
                    daoRcn.edit(oldrcn, oldrcn.getIdRCN());

                } else {
                    JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc
                            = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class
                            );

                    boolean existeActualizacionesSirc = true;
                    ActualizacionesSirc actualizacionesSirc = daoActualizacionesSirc.find("ActualizacionesSirc.findBySerialFchInscripcion",
                            new String[]{"serial", "fechaInscripcion"},
                            oldrcn.getSerial(), oldrcn.getFechaInscripcion());

                    if (actualizacionesSirc == null) {
                        existeActualizacionesSirc = false;

                        actualizacionesSirc = new ActualizacionesSirc();
                        actualizacionesSirc.setSerial(oldrcn.getSerial());
                        actualizacionesSirc.setFechaInscripcion(oldrcn.getFechaInscripcion());
                        actualizacionesSirc.setCodOficina(oldrcn.getCodOficina().getCodOficina());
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

            mensajeError = daoRcn.getMsgString();
        } catch (Exception ex) {
            grabado = false;
            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "grabar.reemplazo.error"));
            mensajeError += ex.getMessage() != null ? " " + ex.getMessage() : "";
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
     * Método que verifica inconsistencias con la información del testigo uno.
     * @param rcn objeto rcn actual.
     * @return Boolean.
     */
    public Boolean verificarInconsistenciasTestigo1(Rcn rcn) throws Exception {
        Boolean hayInconsistencia = null;
        mensajeError = "";

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones  = new JpaGenericController<>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    itemReemplazoRcn, VALIDO_DOCUMENTO_TEXTO, rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class
                };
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
                    mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "grabar.reemplazo.error",
                            1,
                            rcn.getClaseDocIdentidadTestigo1().getDescripcion().trim(),
                            rcn.getNumDocIdentidadTestigo1()));
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasTestigo1", e);
            mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.inconsistencias.testigo",
                    1,
                    rcn.getClaseDocIdentidadTestigo1().getDescripcion().trim(),
                    rcn.getNumDocIdentidadTestigo1()));

            throw  e;
        }
        return hayInconsistencia;
    }

    /**
     * Método que verifica inconsistencias con la información del testigo dos.
     * @param rcn objeto rcn actual.
     * @return Boolean.
     */
    public Boolean verificarInconsistenciasTestigo2(Rcn rcn) throws Exception {
        Boolean hayInconsistencia = null;

        mensajeError = "";

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                    );
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    itemReemplazoRcn, VALIDO_DOCUMENTO_TEXTO, rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class
                };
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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                            "exprcn.val.error.testigo.noexiste",
                            2,
                            rcn.getClaseDocIdentidadTestigo2().getDescripcion().trim(),
                            rcn.getNumDocIdentidadTestigo2()));
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasTestigo2", e);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.inconsistencias.testigo",
                    2,
                    rcn.getClaseDocIdentidadTestigo2().getDescripcion().trim(),
                    rcn.getNumDocIdentidadTestigo2()));

            throw e;
        }
        return hayInconsistencia;
    }

    /**
     * Método que verifica inconsistencias con la información del testigo dos.
     * @param rcn objeto rcn.
     * @return Boolean.
     */
    public Boolean verificarInconsistenciasDeclarante(Rcn rcn) throws Exception {
        Boolean hayInconsistencia = null;

        mensajeError = "";
        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                    );
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    itemReemplazoRcn, VALIDO_DOCUMENTO_TEXTO, rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class
                };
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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.val.error.declarante.noexiste",
                            rcn.getClaseDocIdentidadDeclarante().getDescripcion().trim(),
                            rcn.getNumDocIdentidadDeclarante()));
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasDeclarante", e);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.inconsistencias.declarante"));
            mensajeError += ": " + e.getMessage();
            throw  e;
        }
        return hayInconsistencia;
    }

    /**
     * Método que verifica inconsistencias con la información de la madre.
     * @param rcn objeto rcn actual.
     * @return Boolean.
     */
    public Boolean verificarInconsistenciasMadre(Rcn rcn) throws Exception {
        Boolean hayInconsistencia = null;

        mensajeError = "";

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    itemReemplazoRcn, VALIDO_DOCUMENTO_TEXTO, rcn.getClaseDocIdentidadMadre().getClaseDoc());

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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.val.error.madre.noexiste",
                            rcn.getClaseDocIdentidadMadre().getDescripcion().trim(),
                            rcn.getNumDocIdentidadMadre()));
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasMadre", e);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.inconsistencias.madre"));
            mensajeError += ": " + e.getMessage();
            throw e;
        }
        return hayInconsistencia;
    }

    /**
     * Método que verifica inconsistencias con la información del padre.
     * @param rcn objeto rcn actual.
     * @return Boolean.
     */
    public Boolean verificarInconsistenciasPadre(Rcn rcn) throws Exception {
        Boolean hayInconsistencia = null;

        mensajeError = "";

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);

        try {
            JpaGenericController<FormularioValidaciones> daoValidaciones;
            daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
            FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    itemReemplazoRcn, VALIDO_DOCUMENTO_TEXTO, rcn.getClaseDocIdentidadPadre().getClaseDoc());

            if (validacion != null) {
                String nombre1 = "";
                String nombre2 = "";
                String apellido1 = "";
                String apellido2 = "";
                String particula = "";

                boolean existeDoc = false;

                String metodo = validacion.getMetodo();
                Class[] types = new Class[]{String.class
                };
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
                    mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.val.error.padre.noexiste",
                            rcn.getClaseDocIdentidadPadre().getDescripcion().trim(),
                            rcn.getNumeroDocIdentidadPadre()));
                }
            } else {
                hayInconsistencia = Boolean.FALSE;
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "verificarInconsistenciasPadre", e);
            mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.inconsistencias.padre"));
            mensajeError += ": " + e.getMessage();
            throw e;
        }
        return hayInconsistencia;
    }

    /**
     * Método que consulta la información del inscrito.
     * @param numDoc.
     * @param fchNac.
     * @return Object.
     */
    public Object getInscrito(String numDoc, Date fchNac) {
        Object resultado = null;

        boolean esNuip = false;
        boolean esTI = false;
        mensajeError = "";

        JpaGenericController<FormularioValidaciones> daoFV = new JpaGenericController<>(FormularioValidaciones.class);
        FormularioValidaciones frm;

        try {
            if (numDoc.length() < 10) {
                esNuip = true;
            } else if (numDoc.length() == 10) {
                frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        new Integer(0), V_EDAD, RCN_TEXTO);

                Date fechaActual = new Date();

                Calendar c = Calendar.getInstance();
                c.setTime(fchNac);
                c.add(Calendar.YEAR, Integer.parseInt(frm.getContenido()));

                if (c.getTime().before(fechaActual)) {
                    frm = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            new Integer(0), V_EDAD, MAYOR_TEXTO);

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
                JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class
                );
                resultado = daoAni.find(Long.parseLong(numDoc));

                if (resultado != null) {
                    Ani a = (Ani) resultado;
                    boolean docCancelado = false;

                    FormularioValidaciones frmValValidos = daoFV.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            new Integer(0), ESTADOS_TEXTO, VALIDOS_TEXTO);

                    if (frmValValidos != null && frmValValidos.getContenido() != null) {
                        List<String> estados = Arrays.asList(frmValValidos.getContenido().split(","));

                        if (!estados.contains(String.valueOf(a.getVIGId()))) {
                            docCancelado = true;
                        }
                    }

                    if (docCancelado) {
                        resultado = null;

                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                        Vigencia vigencia = jpaVigencia.find(a.getVIGId());
                        mensajeError = (getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                "rrcn.val.serial.doc.cancelado",
                                numDoc,
                                vigencia.getVIGDescr()));
                    }
                }
            } else if (esTI) {
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircTI> daoSircTI = new SircGenericController<SircTI>(SircTI.class,
                            this.oficina, this.usuario);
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
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
                    }
                }
            } else {
                resultado = new Rcn();
            }
        } catch (Exception e) {
            this.mensajeError = e.getMessage();
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
        }

        return resultado;
    }

    /**
     * Método que valida las notas seleccionadas contengan información
     * @retunr boolean descripción de las notas
     */
    public boolean validaNotasTabla() {
        boolean cumpleValidacion = true;
        int notasSel = 0;
        if (notasMotivos != null && !notasMotivos.isEmpty()) {
            for (Notas notasMotivo : notasMotivos) {
                if (notasMotivo.getDescripcionUsuario() == null
                        || notasMotivo.getDescripcionUsuario().equals("")) {
                    mensajeError = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "notas.alert.descripcion", notasMotivo.getDescripcionNota());
                    cumpleValidacion = false;
                    return cumpleValidacion;
                }
            }
        }

        if (notasObligatoriasRRCN != null && !notasObligatoriasRRCN.isEmpty()) {
            for (Notas notasMotivo : notasObligatoriasRRCN) {
                if (notasMotivo.getDescripcionUsuario() == null || notasMotivo.getDescripcionUsuario().equals("")) {
                    mensajeError = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "notas.alert.descripcion", notasMotivo.getDescripcionNota());
                    cumpleValidacion = false;
                    return cumpleValidacion;
                }
            }
        }

        if (listadoNotasDTO != null && !listadoNotasDTO.isEmpty()) {
            for (NotasDTO n : listadoNotasDTO) {
                if (n.isSeleccionado()) {
                    notasSel++;
                    //validar que las notas seleccionadas esten llenadas
                    if (n.getNota().getDescripcionUsuario().equals("")
                            || n.getNota().getDescripcionUsuario().isEmpty()) {
                        mensajeError = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "notas.alert.descripcion", n.getNota().getDescripcionNota());
                        cumpleValidacion = false;
                        return cumpleValidacion;
                    } else {
                    }
                }
            }

            if (notasSel == 0 && editMap.containsKey("hNotasRRCN")) {
                mensajeError = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "notas.alert.seleccionar");
                cumpleValidacion = false;
                return cumpleValidacion;
            }
        }
        return cumpleValidacion;
    }

    /**
     * Método que validad la diferencia de edad entre los padres y el inscrito
     * sea igual o mayor en el valor contenido en la tabla SIRCANI_PARAMETRO.
     * @param fechaNacimientoMadre La fecha de nacimiento de la madre.
     * @param fechaNacimientoPadre La fecha de nacimiento del padre.
     * @param fechaNacimientoInscrito la fecha de nacimiento del inscrito.
     * @return Un booleano que indica si la diferencia de edad entre lso padres
     * y el inscrito es valida.
     */
    public boolean validarEdadPadres(Date fechaNacimientoMadre, Date fechaNacimientoPadre, Date fechaNacimientoInscrito) {

        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class
        );
        Parametro paramDiferenciaEdadMinima = jpaParametro.find(PARAM_DIFERENCIA_MINIMA_EDAD_PADRES_INSCRITO);

        boolean edadesValidas = true;

        int diferenciaEdadMinima = Integer.valueOf(paramDiferenciaEdadMinima.getValor());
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

    /**
     * Método que consulta datos de la tabla SircTI con el número de documento
     * ingresado en el formulario.
     * @param numDocIdentidad Numero de documento del inscrito.
     * @return Objeto SircTI.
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
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            }
        }
        if (sircTI != null) {
            return sircTI;
        }

        return new SircTI(null);
    }
    
    /**
     * Método que valida la vigencia del inscrito para validar la mayoría de 
     * edad y la existencia del documento en la base de datos.
     * <p> Creado por la HU-41. </p>
     * <p>Author: Maria Camila Herrera - Nitolo - 2023/05/29</p>
     * @param rcn Objeto Rcn.
     * @param item item rcn.
     * @return Objeto Rcn.
     */
    public Rcn validarVigenciaInscritoDeclarante(Rcn rcn, int item) {
        String numDoc = "";
        Date fchNac = null;
        numDoc = rcn.getNumeroDocIdentidadInscrito();
        fchNac = rcn.getFechaNacimientoInscrito();

        try {
            if (fchNac != null) {
                int mayorEdad = ValidarInscritoMayorEdad(fchNac);
                if (!numDoc.matches("\\d+")) {
                    mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.numdoc.numerico.implicado",
                            (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "label.inscrito")));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionInscrito();");
                } else {
                    JpaGenericController<FormularioValidaciones> daoValidaciones;
                    daoValidaciones
                            = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class
                            );
                    FormularioValidaciones validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, VALIDO_DOCUMENTO_TEXTO, CEDULA_DE_CIUDADANIA);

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
                        Class[] types = new Class[]{String.class
                        };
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
                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class
                                        );
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.estinvalido",
                                                numDoc,
                                                vigencia.getVIGDescr(),
                                                " uno valido para el proceso");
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
                                        mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.edadinvalida",
                                                numDoc,
                                                validacion.getContenido().trim());
                                    }
                                }
                            }
                        }

                        if (!existeDoc) {
                            hayError = true;
                            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                                "exprcn.val.error.declarante.noexiste",
                                                numDoc);
                        }
 
                        if (mayorEdad == 1 && hayError && !tieneEstado) {
                            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                    "exprcn.error.inscrito.noVigente");
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionInscrito();");
                            }
                        }
                    }
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "validarDocumentoInscrito", ex);
            mensajeError = getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "error.validar.numdoc");
            mensajeError += ": " + ex.getMessage();
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionInscrito();");
        }
        return rcn;
    }

    /**
     * @return editMap contiene los nombres de los campos a modificar.
     */
    public Map<String, DatosFormularioNota> getEditMap() {
        return editMap;
    }

    /**
     * @return currentLocale idioma.
     */
    public Locale getCurrentLocale() {
        return currentLocale;
    }

    /**
     * @return daoTipoAntecedenteNotaRCx consulta los motivos de reemplazo aplicables.
     */
    public JpaGenericController<TipoAntecedenteNotaRCx> getDaoTipoAntecedenteNotaRCx() {
        return daoTipoAntecedenteNotaRCx;
    }

    /**
     * @return daoDatosFormularioNota consulta los datos del formulario de las notas seleccionadas.
     */
    public JpaGenericController<DatosFormularioNota> getDaoDatosFormularioNota() {
        return daoDatosFormularioNota;
    }

    /**
     * @param daoDatosFormularioNota consulta los datos del formulario de las notas seleccionadas.
     */
    public void setDaoDatosFormularioNota(JpaGenericController<DatosFormularioNota> daoDatosFormularioNota) {
        this.daoDatosFormularioNota = daoDatosFormularioNota;
    }

    /**
     * @param notasNuevasList notas nuevas.
     */
    public void setNotasNuevasList(List<Notas> notasNuevasList) {
        this.notasNuevasList = notasNuevasList;
    }

    /**
     * @return notasForCorreccion notas por corrección.
     */
    public List<Notas> getNotasForCorreccion() {
        return notasForCorreccion;
    }

    /**
     * @return sexoMadre sexo de la madre del inscrito.
     */
    public String getSexoMadre() {
        return sexoMadre;
    }

    /**
     * @param sexoMadre sexo de la madre del inscrito.
     */
    public void setSexoMadre(String sexoMadre) {
        this.sexoMadre = sexoMadre;
    }

    /**
     * @return sexoPadre sexo del padre del inscrito.
     */
    public String getSexoPadre() {
        return sexoPadre;
    }

    /**
     * @param sexoPadre sexo del padre del inscrito.
     */
    public void setSexoPadre(String sexoPadre) {
        this.sexoPadre = sexoPadre;
    }

    /**
     * @return listadoNotasDTO Lista notas DTO.
     */
    public List<NotasDTO> getListadoNotasDTO() {
        return listadoNotasDTO;
    }

    /**
     * @param listadoNotasDTO Lista notas DTO.
     */
    public void setListadoNotasDTO(List<NotasDTO> listadoNotasDTO) {
        this.listadoNotasDTO = listadoNotasDTO;
    }

    /**
     * @return mensajeError mensajes de error.
     */
    public String getMensajeError() {
        return mensajeError;
    }

    /**
     * @param mensajeError mensajes de error.
     */
    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }

    /**
     * @return tipoDatoRRCN tipo dato reemplazo RCN.
     */
    public String getTipoDatoRRCN() {
        return tipoDatoRRCN;
    }

    /**
     * @param tipoDatoRRCN tipo dato reemplazo RCN.
     */
    public void setTipoDatoRRCN(String tipoDatoRRCN) {
        this.tipoDatoRRCN = tipoDatoRRCN;
    }

    /**
     * @return nuipAsignado NUIP asignado.
     */
    public String getNuipAsignadoMsg() {
        return this.nuipAsignado;
    }

    /**
     * @return validarNAFS validación de NAFS.
     */
    public boolean isValidarNAFS() {
        return validarNAFS;
    }

    /**
     * @param validarNAFS validación de NAFS.
     */
    public void setValidarNAFS(boolean validarNAFS) {
        this.validarNAFS = validarNAFS;
    }

    /**
     * @return fechaNacimientoMadre fecha nacimiento de la madre del inscrito.
     */
    public Date getFechaNacimientoMadre() {
        return fechaNacimientoMadre;
    }

    /**
     * @param fechaNacimientoMadre fecha nacimiento de la madre del inscrito.
     */
    public void setFechaNacimientoMadre(Date fechaNacimientoMadre) {
        this.fechaNacimientoMadre = fechaNacimientoMadre;
    }

    /**
     * @return fechaNacimientoPadre fecha nacimiento del padre del inscrito.
     */
    public Date getFechaNacimientoPadre() {
        return fechaNacimientoPadre;
    }

    /**
     * @param fechaNacimientoPadre fecha nacimiento del padre del inscrito.
     */
    public void setFechaNacimientoPadre(Date fechaNacimientoPadre) {
        this.fechaNacimientoPadre = fechaNacimientoPadre;
    }

    /**
     * @return notasMotivos notas actuales.
     */
    public List<Notas> getNotasMotivos() {
        return notasMotivos;
    }

    /**
     * @param notasMotivos notas actuales.
     */
    public void setNotasMotivos(List<Notas> notasMotivos) {
        this.notasMotivos = notasMotivos;
    }

    /**
     * @return notasObligatoriasRRCN notas obligatorias.
     */
    public List<Notas> getNotasObligatoriasRRCN() {
        return notasObligatoriasRRCN;
    }

    /**
     * @param notasObligatoriasRRCN notas obligatorias.
     */
    public void setNotasObligatoriasRRCN(List<Notas> notasObligatoriasRRCN) {
        this.notasObligatoriasRRCN = notasObligatoriasRRCN;
    }

    /**
     * @return notaFacade obtiene las notas desde DB.
     */
    public JpaGenericController<Notas> getNotaFacade() {
        return notaFacade;
    }

    /**
     * @param notaFacade obtiene las notas desde DB.
     */
    public void setNotaFacade(JpaGenericController<Notas> notaFacade) {
        this.notaFacade = notaFacade;
    }

    /**
     * @return codigoError Código de error.
     */
    public int getCodigoError() {
        return codigoError;
    }

    /**
     * @param codigoError Código de error. 
     */
    public void setCodigoError(int codigoError) {
        this.codigoError = codigoError;
    }

    /**
     * @return habilitaCampoGrupoSanguineo habilita campo grupo sanguíneo.
     */
    public boolean isHabilitaCampoGrupoSanguineo() {
        return habilitaCampoGrupoSanguineo;
    }

    /**
     * @param habilitaCampoGrupoSanguineo habilita campo grupo sanguíneo.
     */
    public void setHabilitaCampoGrupoSanguineo(boolean habilitaCampoGrupoSanguineo) {
        this.habilitaCampoGrupoSanguineo = habilitaCampoGrupoSanguineo;
    }

    /**
     * @return habilitaCampoTipoFiliacion habilita campo tipo filiación. 
     */
    public boolean isHabilitaCampoTipoFiliacion() {
        return habilitaCampoTipoFiliacion;
    }

    /**
     * @param habilitaCampoTipoFiliacion habilita campo tipo filiación.
     */
    public void setHabilitaCampoTipoFiliacion(boolean habilitaCampoTipoFiliacion) {
        this.habilitaCampoTipoFiliacion = habilitaCampoTipoFiliacion;
    }

    /**
     * @return habilitaCampoNacionalidadInscrito habilita campo nacionalidad inscrito.
     */
    public boolean isHabilitaCampoNacionalidadInscrito() {
        return habilitaCampoNacionalidadInscrito;
    }

    /**
     * @param habilitaCampoNacionalidadInscrito habilita campo nacionalidad inscrito.
     */
    public void setHabilitaCampoNacionalidadInscrito(boolean habilitaCampoNacionalidadInscrito) {
        this.habilitaCampoNacionalidadInscrito = habilitaCampoNacionalidadInscrito;
    }

    /**
     * @return habilitaCampoLugarNacimiento habilita campos lugar de nacimiento. 
     */
    public boolean isHabilitaCampoLugarNacimiento() {
        return habilitaCampoLugarNacimiento;
    }

    /**
     * @param habilitaCampoLugarNacimiento habilita campos lugar de nacimiento.
     */
    public void setHabilitaCampoLugarNacimiento(boolean habilitaCampoLugarNacimiento) {
        this.habilitaCampoLugarNacimiento = habilitaCampoLugarNacimiento;
    }

    /**
     * @return habilitaCampoPrimeraNacionalidadMadre habilita campo nacionalidad de la madre del inscrito.
     */
    public boolean isHabilitaCampoPrimeraNacionalidadMadre() {
        return habilitaCampoPrimeraNacionalidadMadre;
    }

    /**
     * @param habilitaCampoPrimeraNacionalidadMadre habilita campo nacionalidad de la madre del inscrito.
     */
    public void setHabilitaCampoPrimeraNacionalidadMadre(boolean habilitaCampoPrimeraNacionalidadMadre) {
        this.habilitaCampoPrimeraNacionalidadMadre = habilitaCampoPrimeraNacionalidadMadre;
    }

    /**
     * @return habilitaCampoSegundaNacionalidadMadre habilita campo nacionalidad de la madre del inscrito.
     */
    public boolean isHabilitaCampoSegundaNacionalidadMadre() {
        return habilitaCampoSegundaNacionalidadMadre;
    }

    /**
     * @param habilitaCampoSegundaNacionalidadMadre habilita campo nacionalidad de la madre del inscrito.
     */
    public void setHabilitaCampoSegundaNacionalidadMadre(boolean habilitaCampoSegundaNacionalidadMadre) {
        this.habilitaCampoSegundaNacionalidadMadre = habilitaCampoSegundaNacionalidadMadre;
    }

    /**
     * @return habilitaCampoPrimeraNacionalidadPadre habilita campo nacionalidad del padre del inscrito.
     */
    public boolean isHabilitaCampoPrimeraNacionalidadPadre() {
        return habilitaCampoPrimeraNacionalidadPadre;
    }

    /**
     * @param habilitaCampoPrimeraNacionalidadPadre habilita campo nacionalidad del padre del inscrito.
     */
    public void setHabilitaCampoPrimeraNacionalidadPadre(boolean habilitaCampoPrimeraNacionalidadPadre) {
        this.habilitaCampoPrimeraNacionalidadPadre = habilitaCampoPrimeraNacionalidadPadre;
    }

    /**
     * @return habilitaCampoSegundaNacionalidadPadre habilita campo nacionalidad del padre del inscrito.
     */
    public boolean isHabilitaCampoSegundaNacionalidadPadre() {
        return habilitaCampoSegundaNacionalidadPadre;
    }

    /**
     * @param habilitaCampoSegundaNacionalidadPadre habilita campo nacionalidad del padre del inscrito.
     */
    public void setHabilitaCampoSegundaNacionalidadPadre(boolean habilitaCampoSegundaNacionalidadPadre) {
        this.habilitaCampoSegundaNacionalidadPadre = habilitaCampoSegundaNacionalidadPadre;
    }

    /**
     * @return requeridoFactorRh vuelve requerido el factor RH. 
     */
    public boolean isRequeridoFactorRh() {
        return requeridoFactorRh;
    }

    /**
     * @param requeridoFactorRh vuelve requerido el factor RH. 
     */
    public void setRequeridoFactorRh(boolean requeridoFactorRh) {
        this.requeridoFactorRh = requeridoFactorRh;
    }

    /**
     * @return contexto de la aplicación.
     */
    public RequestContext getContexto() {
        return contexto;
    }

    /**
     * @param contexto contexto de la aplicación.
     */
    public void setContexto(RequestContext contexto) {
        this.contexto = contexto;
    }
    
    /**
     * @return itemReemplazoRcn ítem reemplazo rcn.
     */
    public int getItemReemplazoRcn() {
        return itemReemplazoRcn;
    }
    
    /**
     * @param itemReemplazoRcn ítem reemplazo rcn.
     */
    public void setItemReemplazoRcn(int itemReemplazoRcn) {
        this.itemReemplazoRcn = itemReemplazoRcn;
    }
    
    /**
     * @return inconRrcnNumdocinscrito.
     */
    public boolean isInconRrcnNumdocinscrito() {
        return inconRrcnNumdocinscrito;
    }
    
    /**
     * @param inconRrcnNumdocinscrito.
     */
    public void setInconRrcnNumdocinscrito(boolean inconRrcnNumdocinscrito) {
        this.inconRrcnNumdocinscrito = inconRrcnNumdocinscrito;
    }
    
    /**
     * @return inconRrcnSexo.
     */
    public boolean isInconRrcnSexo() {
        return inconRrcnSexo;
    }
    
    /**
     * @param inconRrcnSexo.
     */
    public void setInconRrcnSexo(boolean inconRrcnSexo) {
        this.inconRrcnSexo = inconRrcnSexo;
    }
    
    /**
     * @return inconRrcnGr.
     */
    public boolean isInconRrcnGr() {
        return inconRrcnGr;
    }
    
    /**
     * @param inconRrcnGr.
     */
    public void setInconRrcnGr(boolean inconRrcnGr) {
        this.inconRrcnGr = inconRrcnGr;
    }
    
    /**
     * @return inconRrcnFn.
     */
    public boolean isInconRrcnFn() {
        return inconRrcnFn;
    }
    
    /**
     * @param inconRrcnFn.
     */
    public void setInconRrcnFn(boolean inconRrcnFn) {
        this.inconRrcnFn = inconRrcnFn;
    }
    
    /**
     * @return inconRrcnPadres.
     */
    public boolean isInconRrcnPadres() {
        return inconRrcnPadres;
    }
    
    /**
     * @param inconRrcnPadres.
     */
    public void setInconRrcnPadres(boolean inconRrcnPadres) {
        this.inconRrcnPadres = inconRrcnPadres;
    }
    
    /**
     * @return inconRrcnDeclarante.
     */
    public boolean isInconRrcnDeclarante() {
        return inconRrcnDeclarante;
    }   
    
    /**
     * @param inconRrcnDeclarante.
     */
    public void setInconRrcnDeclarante(boolean inconRrcnDeclarante) {
        this.inconRrcnDeclarante = inconRrcnDeclarante;
    }
    
    /**
     * @return inconRrcnTestigos.
     */
    public boolean isInconRrcnTestigos() {
        return inconRrcnTestigos;
    }
    
    /**
     * @param inconRrcnTestigos.
     */
    public void setInconRrcnTestigos(boolean inconRrcnTestigos) {
        this.inconRrcnTestigos = inconRrcnTestigos;
    }
    
    /**
     * @return reemplazoRCN.
     */
    public Rcn getReemplazoRCN() {
        return reemplazoRCN;
    }
    
    /**
     * @param reemplazoRCN.
     */
    public void setReemplazoRCN(Rcn reemplazoRCN) {
        this.reemplazoRCN = reemplazoRCN;
    }
    
    /**
     * @return particulaBase.
     */
    public String getParticulaBase() {
        return particulaBase;
    }
    
    /**
     * @param particulaBase.
     */
    public void setParticulaBase(String particulaBase) {
        this.particulaBase = particulaBase;
    }
    
    /**
     * @return nuipAsignado.
     */
    public String getNuipAsignado() {
        return nuipAsignado;
    }
    
    /**
     * @param nuipAsignado.
     */
    public void setNuipAsignado(String nuipAsignado) {
        this.nuipAsignado = nuipAsignado;
    }
    
    /**
     * @return errorInscritoPadres.
     */
    public boolean isErrorInscritoPadres() {
        return errorInscritoPadres;
    }

    /**
     * @param errorInscritoPadres.
     */
    public void setErrorInscritoPadres(boolean errorInscritoPadres) {
        this.errorInscritoPadres = errorInscritoPadres;
    }
}
