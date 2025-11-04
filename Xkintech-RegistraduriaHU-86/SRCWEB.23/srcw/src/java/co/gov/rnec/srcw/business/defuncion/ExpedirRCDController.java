/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import static co.gov.rnec.srcw.business.defuncion.RegistroCivilDefuncion.ERROR_SIN_DATOS;
import static co.gov.rnec.srcw.business.defuncion.RegistroCivilDefuncion.ERROR_SIN_OFICINA_AUTORIZA;
import static co.gov.rnec.srcw.business.defuncion.RegistroCivilDefuncion.TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES;
import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.clientesrcw.Adaptador;
import static co.gov.rnec.srcw.clientesrcw.Adaptador.adaptaListaEstadosSrcw;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.VrcdDao;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.File;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import org.primefaces.context.RequestContext;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import javax.faces.bean.ManagedProperty;
import javax.faces.component.UIComponent;
import javax.faces.event.ActionEvent;
import javax.faces.validator.ValidatorException;
import org.primefaces.event.FlowEvent;
import org.primefaces.model.StreamedContent;

/**
 *
 * Controlador Faces para Expedición de Registro Civil de Defunción.
 *
 * <p>
 * Clase controladora que prepara datos, genera consultas, gestiona y ejecuta
 * procesos relacionados con el módulo de Expedición para los Registros Civiles
 * de Defunción.
 * </p>
 * <p> Creado por la HU-85 </p>
 *
 * @author Daniel Salguero - Nitolo - 2023/10/30.
 *
 */
@ViewScoped
@ManagedBean
public class ExpedirRCDController extends RCDAbstractController implements Serializable {

    private static final Logger LOG = Logger.getLogger(ExpedirRCDController.class.getName());

    /**
     * Contructor de la clase.
     */
    public ExpedirRCDController() {
    }

    /**
     * Instancia de Fachada de negocio para Rcd.
     */
    private JpaGenericController<Rcd> daoRcdNuevo;

    /**
     * Bandera para guardar registro.
     */
    protected Boolean guardar;

    /**
     * Indica si se debe grabar la particula.
     */
    private boolean grabarParticula;

    /**
     * Booleano para los campos de la vista de oficina.
     */
    private boolean renderCamposOficina;

    /**
     * Instancia de Fachada de negocio para Estados válidos del documento.
     */
    private Map<Integer, String> estadosValidosDocumentoDenunciante;
    
    /**
     * String para indicar la fecha de Formateada.
     */
    public String FechaFormateada;
    
    /**
     * Formateador de la fecha del denunciante.
     */
    private DateTimeFormatter formatterOficina;

    /**
     * Lista de parícula.
     */
    private List<Particula> consultarParticulas;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Descripción documento antecedente.
     */
    private String descripcionAntecedente;

    /**
     * Instancia de Fachada de negocio para Ani.
     */
    private JpaGenericController<Ani> aniFacade;

    /**
     * Indica si el tipo documento presentado es testigos o no.
     */
    private Boolean documentoTestigos;

    /**
     * parametro de properties.
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    /**
     * Código para el estado valido usado en el sistema SIRC.
     */
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");

    /**
     * Código para el estado reemplazado valido usado en el sistema SIRC.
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
    
    /**
     * Propiedad para tipo de documento antecedente autorizacion judicial
     */
    private static final String AUTORIZACION_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL");    

    /**
     * Propiedad para tipo de documento antecedente orden judicial
     */
    private static final String ORDEN_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL");   

    /**
     * Propiedad para tipo de documento antecedente certificado médico
     */
    private static final String CERTIFICADO_MEDICO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_CERTIFICADO_MEDICO");  
    
    /**
     * Propiedad para tipo de documento antecedente sentencia judicial
     */
    private static final String SENTENCIA_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL");    
    
    /**
     * Propiedad para tipo de documento antecedente testigos
     */
    private static final String TESTIGOS = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_TESTIGOS");   
    
    /**
     * Propiedad para tipo de denunciante natural
     */
    private static final String DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");    
    
    /**
     * Propiedad para tipo de denunciante jurídico
     */
    private static final String DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");  
    
    /**
     * Propiedad del tipo de Documento extranjero.
     */
    protected final String DOCUMENTO_EXTRANJERO = PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO");        

    /**
     * Propiedad del tipo de CEDULA_EXTRANJERA.
     */
    protected final String CEDULA_EXTRANJERA = PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA");   
    
    /**
     * Propiedad del tipo de PASAPORTE.
     */
    protected final String PASAPORTE = PropertyGetter.getConfigProperty("PASAPORTE");         
    
    /**
     * Instancia de Fachada de negocio para Estados.
     */
    private JpaGenericController<Estados> estadosFacade;

    /**
     * Item para expedir RCD en string.
     */
    private String itemString;
    
    /**
     * String para indicar el tipo de Registro.
     */
    String TipoRegistro = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * String para indicar el tipo de Evento.
     */
    String TipoEvento = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /**
     * Item para expedir RCD en entero.
     */
    private int item;

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Parámetro de idioma.
     */
    private String idioma;

    /**
     * Variable idioma tipo Locale.
     */
    private Locale currentLocale;
    
    /**
     * Variable auxiliar para el número de documento antiguo del inscrito.
     */
    protected String numeroAntiguo;

    /**
     * ManagedBeanProperty que almacena una instancia a la clase
     * BorradorRcnBean, usada para mostrar el PDF del registro.
     */
    @ManagedProperty("#{borradorRcdBean}")

    /**
     * Parámetro para el borradaro RCD.
     */
    private BorradorRcdBean borradorRcdBean;
    /**
     * Bandera para controlar los datos requeridos del testigo uno.
     */
    private boolean requeridoCamposTestigoUno;
    /**
     * Bandera para controlar los datos requeridos del testigo dos.
     */
    private boolean requeridoCamposTestigoDos;
    /**
     * Valida el documento presentado.
     */
    private boolean banderaDocPres;
    /**
     * Bandera para controlar los datos requeridos del declarante.
     */
    private boolean requeridoCamposDeclarante;
    /**
     * Bandera para controlar los datos requeridos del declarante.
     */
    private boolean requeridoCamposInscrito;    
    /**
     * Instancia los atributos necesarios para que el requerimiento de Expedir
     * RCD.
     */
    @PostConstruct
    private void buildCtrl() {
        try {
            super.buildController();
            Oficina oficina = (Oficina) this.getFromSession("oficina");
            String usuario = super.getUserLogin();
            guardar = Boolean.FALSE;
            idioma = ((String) super.getFromSession("language") == null) || ((String) super.getFromSession("language")).isEmpty()
                    ? PropertyGetter.getConfigProperty("IDIOMA_BASE") : (String) super.getFromSession("language");
            currentLocale = new Locale(idioma);
            grabarParticula = true;
            //HU-86 Comienzo
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            //HU-86 Fin                      
            JpaGenericController<FormularioEvento> daoFrmEvento = new JpaGenericController<>(FormularioEvento.class);
            FormularioEvento frmEvento = daoFrmEvento.find("FormularioEvento.findTipoRCEnvento",
                    new String[]{"tipoRC", "codTipoEventoRCx"},
                    TipoRegistro,
                    TipoEvento);
            itemString = frmEvento.getIdItem().toString();            
            this.item = Integer.parseInt(itemString);
            this.tiposDocumentoRCD = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
            this.tipoDocumentoAntecedenteFacade = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);
            this.daoRcdNuevo = new JpaGenericController<Rcd>(Rcd.class);
            this.estadosFacade = new JpaGenericController<Estados>(Estados.class);
            this.rcdFacade = new JpaGenericController<Rcd>(Rcd.class);
            this.aniFacade = new JpaGenericController<Ani>(Ani.class);
            Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("tipoEventoRCx", TIPO_EVENTO_INSCRIPCION);
            tipoDocumentosParam.put("tipoRC", TIPO_REGISTRO_RCD);
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_IMPLICADO);
            super.claseDocumentosInscrito = this.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_DENUNCIANTE);
            super.claseDocumentosDenunciante = this.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_TESTIGO);
            super.claseDocumentosTestigoUno = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_TESTIGO2);
            super.claseDocumentosTestigoDos = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            this.antecedentesDocs = this.tipoDocumentoAntecedenteFacade.findEntity("TipoAntecedenteRCx.findByEventoForString", tipoDocumentosParam);
            super.listaParticulas = this.particulaFacade.findEntities();
            String lc = (String) super.getFromSession("language");
            this.estadosValidosDocumentoDenunciante = new HashMap<Integer, String>();
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    getConfigProperty("VIGENCIA_VIGENTE")),
                    "VIGENCIA_VIGENTE");
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            usuarioSes = (SgrUsuario) sessionMap.get("usuario");
            this.deshabilitaCamposTestigoUno = false;
            this.deshabilitaNumeroTestigoUno = true;
            this.deshabilitaCamposTestigoDos = false;
            this.deshabilitaNumeroTestigoDos = true;
            this.deshabilitaCamposRequeridosUno = true;
            this.deshabilitaCamposRequeridosDos = true;
            this.setRequeridoCamposTestigoUno(false);
            this.setRequeridoCamposTestigoDos(false);
            this.iniciarVariables();
            this.setRequeridoCamposIscrito(false);
            this.setRequeridoCamposDeclarante(false);
            //Inicio HU-74
            this.sexoListAux = getListadoSexo(TipoEvento, TipoRegistro);
            //Fin HU-74
            this.sexoListAux.get(0).setCodSexo("");
            this.sexoListAux.get(0).setDescripcion("Seleccione..");
            this.sexoList = getListadoSexo(TipoEvento, TipoRegistro);
            int i;
            for(i=0;i<sexoList.size()-1; i++){
            sexoListAux.set(i+1, sexoList.get(i));
            }
            sexoListAux.add(sexoList.size(), sexoList.get(sexoList.size()-1));
            sexoList = sexoListAux;            
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Se encaga de limpiar datos de pestañias hasta el borrador cuando se
     * cambia el inscrito validado inicialmente.
     * <p>Modificación</p>
     * <ul>
     * <li>HU-86 Se agrega bandera para controlar este método desde edición de seriales,
     *  no permitirá limpiar campos.</li>
     * </ul>
     */
    private void limpiarCampos() {
        if (!estaEdicionSeriales) {      
        notasNuevasList = new ArrayList<>();
        listadoNotasDTO = new ArrayList<>();
        rcdNuevo.setJuzgado(null);
        rcdNuevo.setFechaSentencia(null);
        rcdNuevo.setNumCertificadoDefuncion(null);
        rcdNuevo.setNombresFuncionario(null);
        rcdNuevo.setCargoFuncionario(null);
        rcdNuevo.setDocAntecedente(null);
        rcdNuevo.setTipoDeclaranteJuridico(null);
        rcdNuevo.setTipoDeclarante(null);
        rcdNuevo.setClaseDocIdentidadDenunciante(null);
        rcdNuevo.setNumDocIdentidadDenunciante(null);
        rcdNuevo.setApellido1Denunciante(null);
        rcdNuevo.setApellido2Denunciante(null);
        rcdNuevo.setNombre1Denunciante(null);
        rcdNuevo.setNombre2Denunciante(null);
        rcdNuevo.setParticulaDenunciante(null);
        rcdNuevo.setApellido1Testigo1(null);
        rcdNuevo.setApellido2Testigo1(null);
        rcdNuevo.setNombre1Testigo1(null);
        rcdNuevo.setNombre2Testigo1(null);
        rcdNuevo.setApellido1Testigo2(null);
        rcdNuevo.setApellido2Testigo2(null);
        rcdNuevo.setNombre1Testigo2(null);
        rcdNuevo.setNombre2Testigo2(null);
        rcdNuevo.setNumDocIdentidadTestigo1(null);
        rcdNuevo.setNumDocIdentidadTestigo2(null);
        rcdNuevo.setClaseDocIdentidadTestigo1(null);
        rcdNuevo.setClaseDocIdentidadTestigo2(null);
        rcdNuevo.setParticulaTestigo1(null);
        rcdNuevo.setParticulaTestigo2(null);
        rcdNuevo.setFechaDefuncion(null);
        descripcionAntecedente = null;
        descripcionDeclarante = null;
        this.denuncianteJuridico = false;
        this.denuncianteNatural = false;
        }
        validarVistaLibroVarios();
        FacesContext.getCurrentInstance().getPartialViewContext().getRenderIds().add("formularioRCX");
    }

    /**
     * Iniciliza variables necesarias para el formulario.
     */
    private void iniciarVariables() {

        numeroActual = 1;
        numeroPestanias = 7;
        this.textoBotonSiguiente = "S - Siguiente";
        this.setTeclaAccesoBotonSiguiente("S");
        renderCamposOficina = true;
        super.numDocInscritoEditable = Boolean.TRUE;
        this.activaLibroVarios = false;
        this.activaSentenciaJudicial = false;
        this.activaAutorizacionJudicial = false;
        this.activaCertificadoMedico = false;
        this.activaOrdenJudicial = false;
        this.setPosponerLibroVarios(false);
        this.libroVariosDTO = new LibroVariosDTO();
        //Configuración de variables asociadas al libro de varios.
        this.libroVariosService = new LibroVariosService();
        this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
        this.libroVariosDTO.setTienePerfilRcx(true);
        this.libroVariosDTO.setProcesoFinalizado(false);
        this.libroVariosDTO.setTipoRegistro(TIPO_REGISTRO_RCD);
        this.cancelarMensaje = rb.getString("alert.salida");
        continuarGrabar = false;
        mostrarDialogosGrabacion = true;
        this.descripcionDeclarante = "";
        cargarOficina();
        cargarUbicacionDefuncion();
    }

    /**
     * Metodo que obtiene el objeto oficina de la sesion y consulta su oficina.
     */
    private void cargarOficina() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();

            Oficina oficinaUsuario = (Oficina) sessionMap.get("oficina");
            Mpio municipio = (Mpio) sessionMap.get("mpioOficina");
            this.rcdNuevo.setMpioDefuncion(municipio);
            Oficina oficinaAutoriza;
            if (oficinaUsuario.getCodOficinaAutoriza() == null) {
                oficinaAutoriza = consultarOficina(oficinaUsuario.getCodOficina());
            } else {
                oficinaAutoriza = consultarOficina(oficinaUsuario.getCodOficinaAutoriza());
            }
            OficinaCompletoDTO oficina = new OficinaCompletoDTO(oficinaUsuario, oficinaAutoriza);
            oficina.setCodMunicipio(municipio.getCodMpio());
            oficina.setDescMunicipio(municipio.getDescripcion());
            setDatosOficina(oficina);

            oficinaUsuario.setMpioDescripcion(oficina.getDescMunicipio());

            rcdNuevo.setCodOficinaRCD(oficinaUsuario);
            rcdNuevo.setCodOficinaAutorizaRCD(oficinaAutoriza);

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Continua con la grabación del registro.
     *
     * @return String valor de validación.
     */
    public String continuarGrabar() {
        super.continuarGrabar = Boolean.TRUE;
        return null;
    }

    /**
     * Se encarga de realizar validaciones segun la pestaña para habilitar
     * actual y procesos que debera ejecutar en cada una y realizar su
     * actualizacion.
     *
     * @param event recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();
        banderaDocPres = activaAutorizacionJudicial || activaCertificadoMedico || activaOrdenJudicial || activaSentenciaJudicial;

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        this.setBotonSiguienteAjax(false);
        if(numeroActual<=4){
            this.setRequeridoCamposTestigoUno(false);
            this.setRequeridoCamposTestigoDos(false);
        }
        if (pestaniaProxima.equals("oficinaRegistro")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("datosDefuncion")) {
            numeroActual = 2;
        } else if (pestaniaProxima.equals("documentoPresentado") || pestaniaProxima.equals("datosDenunciante")) {
            numeroActual = 3;
        } else if (pestaniaProxima.equals("datosTestigos")) {
            numeroActual = 4;
        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 5;
        } else if (pestaniaProxima.equals("borrador")) {
            numeroActual = 6;
        } else if (pestaniaProxima.equals("imprimirBorrador")) {
            numeroActual = 7;
        }
        //Validación para que cuando aparezca la pestaña de documento presentado actualice el número de pestaña actual. 
        if ((pestaniaProxima.equals("datosDenunciante") || pestaniaProxima.equals("datosTestigos") || pestaniaProxima.equals("notas") || pestaniaProxima.equals("borrador"))
                && banderaDocPres) {
            numeroActual++;
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ExpedirRCD - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            
            case "datosDefuncion":
                if(pestaniaProxima.equals("documentoPresentado") || pestaniaProxima.equals("datosDenunciante")){
                    if(validarDobleInscripcionNAFRcd(rcdNuevo)){
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 2;
                    }
                }
                break;
            case "datosTestigos":
                if (pestaniaProxima.equals("notas")) {
                    if (rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(TESTIGOS)) {
                        if (!rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                            if (rcdNuevo.getNumDocIdentidadTestigo1().equals("")
                                    || rcdNuevo.getNumDocIdentidadTestigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }
                            if (rcdNuevo.getApellido1Testigo1() == null
                                    || rcdNuevo.getApellido1Testigo1().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }
                            if (rcdNuevo.getNombre1Testigo1() == null
                                    || rcdNuevo.getNombre1Testigo1().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }

                            this.setRequeridoCamposTestigoUno(true);
                        }
                        if (!rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {

                            if (rcdNuevo.getNumDocIdentidadTestigo2().equals("")
                                    || rcdNuevo.getNumDocIdentidadTestigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }
                            if (rcdNuevo.getApellido1Testigo2() == null
                                    || rcdNuevo.getApellido1Testigo2().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }
                            if (rcdNuevo.getNombre1Testigo2() == null
                                    || rcdNuevo.getNombre1Testigo2().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    numeroActual = 5;
                                } else {
                                    numeroActual = 4;
                                }
                            }
                            this.setRequeridoCamposTestigoDos(true);
                        }
                        RequestContext.getCurrentInstance().update("formularioRCX:panelDatosDeTestigos");
                    }
                }
                break;  
            case "notas":
                if (pestaniaProxima.equals("borrador")) {
                    validaNotasTabla();
                    generarReporteRCD(false);
                }
                if (!validarContinuarGrabacion()) {
                    if (banderaDocPres) {
                        numeroActual = 6;
                    } else {
                        numeroActual = 5;
                    }
                    if (pestaniaProxima.equals("borrador")) {
                        pestaniaProxima = pestaniaActual;
                    }
                }    
                if ("documentoPresentado".equals(pestaniaProxima)) {
                    numeroActual = 3;
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima) && banderaDocPres) {
                    numeroActual = 7;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                }
                if ("datosTestigos".equals(pestaniaProxima) && !banderaDocPres) {
                    numeroActual = 4;
                }
                if ("borrador".equals(pestaniaProxima) && !banderaDocPres) {
                    numeroActual = 6;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                }
                break;
            case "borrador":
                //Dependiendo de la cantidad de notas va permitir continuar
                if (validarContinuarGrabacion()) {
                    if (getContinuarGrabar()) {
                        prepararDatos();
                    }

                    if ("libroVarios".equals(pestaniaProxima) && !mostrarDialogosGrabacion) {
                        textoBotonSiguiente = SIGUIENTE_TEXTO;
                        this.setTeclaAccesoBotonSiguiente("S");
                    }

                    //mantenga en pestaña de borrador para mostrar mensajes de confirmación grabacion
                    if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && mostrarDialogosGrabacion) {
                        setMostrarDialogosGrabacion(false);
                        pestaniaProxima = pestaniaActual;
                        RequestContext context = RequestContext.getCurrentInstance();
                        context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                    }

                    if ("imprimirBorrador".equals(pestaniaProxima) && banderaDocPres) {
                        cancelarMensaje = rb.getString("alert.salida2");
                        numeroActual = 8;
                    } else if ("imprimirBorrador".equals(pestaniaProxima)) {
                        cancelarMensaje = rb.getString("alert.salida2");
                        numeroActual = 7;
                    } else if (!"imprimirBorrador".equals(pestaniaProxima) && !mostrarDialogosGrabacion && !banderaDocPres) {
                        cancelarMensaje = rb.getString("alert.salida2");
                        numeroActual = 6;
                    }
                }

                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    numeroActual = 5;
                }

                if ("documentoPresentado".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 3;
                }

                if ("datosTestigos".equals(pestaniaProxima) && banderaDocPres) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 5;
                } else if ("datosTestigos".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 4;
                }

                if ("datosDenunciante".equals(pestaniaProxima) && banderaDocPres) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 4;
                } else if ("datosDenunciante".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 3;
                }

                if ("datosDefuncion".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 2;
                }

                if ("oficinaRegistro".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 1;
                }

                if ("notas".equals(pestaniaProxima) && banderaDocPres) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 6;
                } else if ("notas".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                    numeroActual = 5;
                }
                break;

            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = rb.getString("alert.salida2");
                    numeroActual = this.activaLibroVarios ? 9 : 8;
                    actualizarRegistro(estadosFacade.find(ESTADO_GRABADO));
                    confirmacionImpresion();
                }
                break;

            case "imprimirBorrador":
                if (this.impresionExitosa == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;

        }
        if (pestaniaProxima.equals("libroVarios")) {
            numeroActual = 8;
            Rcd registroActualizado = daoRcdNuevo.find(rcdNuevo.getIdRCD());
            configurarDatosLibroVarios(registroActualizado, libroVariosDTO);

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCX:dlgConfirmacionBorrador"));

        }
        LOG.log(Level.INFO, "ExpedirRCD - pestaña proxima: {0} ", pestaniaProxima);

        if ("oficinaRegistro".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }

        pestania = pestaniaProxima;

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:pasos1",
                "formularioRCX:pasos2",
                "formularioRCX:siguienteButtonGroupArriba",
                "formularioRCX:siguienteButtonGroupAbajo",
                "formularioRCX:header",
                "formularioRCX:anteriorButtonArriba",
                "formularioRCX:anteriorButtonAbajo",
                "formularioRCX:idMensajesConfirmacion",
                "formularioRCX:datosDenuncianteNatural",
                "formularioRCX:panelDatosDeTestigos"));

        return pestaniaProxima;
    }

    /**
     * Se encarga de la validación de la grabación.
     *
     * @return String continuaGrabacion.
     */
    public boolean validarContinuarGrabacion() {
        boolean continuaGrabacion = true;
        if (!NotasUtilities.isLogitudPermitidaNota("rcd", getSizeNota())) {
            continuaGrabacion = false;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "comunes.exceso.notas", FacesMessage.SEVERITY_ERROR,
                    NotasUtilities.numCaracteresExcedente("rcd", getSizeNota()));
        }
        return continuaGrabacion;
    }

    /**
     * Método que inicia el libro de varios.
     *
     * @return Verdadero si se logra iniciar el libro de varios.
     */
    private boolean iniciarLibroVarios() {
        boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas = new ArrayList<>(NotaParser.stringToNotas(rcdNuevo.getNotas()));

        //Quitar la nota de libro de varios
        for (Notas nota : listadoNotas) {
            if (nota.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                generarLibro = true;
                break;
            }
        }

        if (!generarLibro) {
            return false;
        }

        //cambiar el estado del registro
        actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));

        return true;
    }

    /**
     * Método que valida la pestaña de notas.
     */
    public void validaNotasTabla() {
        validarNotasBorrador();
        rcdNuevo.setNotas("");
        String cadenaNotas = "";

        if (this.descripcionDeclarante != null && !this.descripcionDeclarante.equals("")) {
            Notas nota = new Notas();
            nota.setCodNota(OTRO_COMENTARIO);
            nota.setDescripcionNota(rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
            nota.setDescripcionUsuario(rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + this.descripcionDeclarante);
            nota.setNotForDelete(false);
            nota.setEditable(Boolean.FALSE);
            nota.setTieneFirma(true);
            notasNuevasList.add(nota);
            cadenaNotas += " " + rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " " + "-" + " " + this.descripcionDeclarante + ";";
        }

        if (!this.descripcionAntecedente.equals("") && this.descripcionAntecedente != null) {
            Notas nota = new Notas();
            nota.setCodNota(OTRO_COMENTARIO);
            nota.setDescripcionNota(rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente());
            nota.setDescripcionUsuario(rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() + " - " + this.descripcionAntecedente);
            nota.setNotForDelete(false);
            nota.setEditable(Boolean.FALSE);
            nota.setTieneFirma(true);
            notasNuevasList.add(nota);
            cadenaNotas += " " + rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() + " " + "-" + " " + this.descripcionAntecedente + ";";
        }

        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String stringDate = sdf.format(date);
        if (!cadenaNotas.isEmpty()) {
            cadenaNotas += stringDate;
        }

        rcdNuevo.setNotas(NotaParser.notaToString(notasNuevasList));
    }

    /**
     * listener encargado de revisar las notas seleccionadas en la tabla de
     * notas.
     */
    private void validarNotasBorrador() {
        if (super.notasNuevasList != null) {
            super.notasNuevasList.clear();
        } else {
            this.notasNuevasList = new ArrayList<Notas>();
        }

        if (listadoNotasDTO != null && !listadoNotasDTO.isEmpty()) {
            for (NotasDTO notaDTO : listadoNotasDTO) {
                if (notaDTO.isSeleccionado()) {
                    this.notasNuevasList.add(notaDTO.getNota());
                    notaDTO.getNota().setTieneFirma(true);
                }
            }
        }
    }

    /**
     * Realiza el proceso de validación inicial sobre la expedición de un
     * registro civil de defunción.
     *
     * @param implicado tipo de implicado.
     * @return objeto RcdNuevo.
     */
    public Rcd validarImplicadosRCD(String implicado) {
        try {
            Boolean reconfirmar = false;
            Locale currentLocale;
            currentLocale = new Locale("ES");
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(currentLocale);
            FormularioValidaciones validacion = null;       

            NumDocValidations n = new NumDocValidations(currentLocale);

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            boolean existeDoc;
            boolean tieneEstado;
            boolean claseDocInscrito = false;
            boolean claseDocDenunciante = false;

            //Inscrito
            if (IMPLICADO_EL_INSCRITO.equals(implicado)) {
                if (rcdNuevo.getClaseDocIdentidadFallecido() != null
                        && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()
                        && rcdNuevo.getNumDocIdentidadFallecido() != null && !rcdNuevo.getNumDocIdentidadFallecido().isEmpty()) {

                    if (!n.validarNumDocClaseTipoDato(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadFallecido())) {
                        this.mensajesConfirmacion = rb.getString("label.inscrito") + ": " + n.getMsgResultado();
                        return null;
                    } else if (!n.validarNumDocClase(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadFallecido())) {
                        String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.numdoc.digitos");

                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesExpedir();limpiarCampoNumeroDocInscrito();");
                        Object[] argumentosMensaje = {
                            rcdNuevo.getNumDocIdentidadFallecido().trim(),
                            rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim()
                        };
                        mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                        return null;
                    }

                    String idDoc = n.completarNumDoc(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadFallecido());

                    claseDocInscrito = true;

                    SircRCD sircRCD = buscarDocumentoSircRCD(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(),
                            idDoc, Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));

                    if (sircRCD != null) {
                        String numDoc = idDoc;

                        if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                            numDoc = new BigInteger(numDoc).toString();
                        }

                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                        Oficina oficina = sircRCD.getCodOficina() != null ? daoOficina.find(sircRCD.getCodOficina()) : null;

                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "alert.error.existe.rcd",claseDoc.getDescripcion().trim(),
                                    numDoc,
                                    sircRCD.getNombre1Fallecido() + (sircRCD.getNombre2Fallecido() != null ? " " + sircRCD.getNombre2Fallecido() : ""),
                                    sircRCD.getApellido1Fallecido() + (sircRCD.getApellido2Fallecido() != null ? " " + sircRCD.getApellido2Fallecido() : ""),
                                    sircRCD.getSerial(),
                                    sircRCD.getFechaInscripcion() != null
                                    ? DateOperations.getFechaFormateada(sircRCD.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                    oficina != null ? oficina.getDescripcion() : sircRCD.getCodOficina());
                        RequestContext.getCurrentInstance().update("formularioRCX:dlgmensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesExpedir();");
                        return null;
                    } else {
                        validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                new String[]{"idItem", "dato", "campo"},
                                item, "ESTADO", "RCD");

                        Rcd registro = this.buscarDocumentoRCD(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(),
                                idDoc, Arrays.asList(validacion.getContenido().split(",")));

                        if (registro != null) {
                            String numDoc = idDoc;

                            if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                                numDoc = new BigInteger(numDoc).toString();
                            }

                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                            String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "alert.error.existe.rcd");

                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionesExpedir();limpiarCampoNumeroDocInscrito();");

                            Object[] argumentosMensaje = {
                                claseDoc.getDescripcion().trim(),
                                numDoc,
                                (registro.getNombre1Fallecido() != null ? registro.getNombre1Fallecido() : "")
                                + (registro.getNombre2Fallecido() != null ? " " + registro.getNombre2Fallecido() : ""),
                                (registro.getApellido1Fallecido() != null ? registro.getApellido1Fallecido() : "")
                                + (registro.getApellido2Fallecido() != null ? " " + registro.getApellido2Fallecido() : ""),
                                registro.getSerial() != null ? registro.getSerial() : "",
                                registro.getFechaInscripcion() != null
                                ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                registro.getCodOficinaRCD() != null ? registro.getCodOficinaRCD().getDescripcion() : ""
                            };

                            mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                            return null;
                        } else {
                            if (!n.validarNumDocClase(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadFallecido())) {
                                return null;
                            }

                            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                    new String[]{"idItem", "campo", "dato"},
                                    item, "verificarClaseDoc", rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                            if (validacion != null) {
                                try {
                                    existeDoc = false;
                                    tieneEstado = true;
                                    String estadoActual = "";

                                    String metodo = validacion.getMetodo();
                                    Class[] types = new Class[]{String.class};
                                    Method method = null;
                                    Object objResultado = null;

                                    if (metodo != null) {
                                        if (metodo.contains(",")) {
                                            String[] metodos = metodo.split(",");

                                            for (String str : metodos) {
                                                method = this.getClass().getMethod(str, types);
                                                objResultado = method.invoke(this, rcdNuevo.getNumDocIdentidadFallecido());

                                                if (objResultado != null) {
                                                    if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                                        break;
                                                    } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                                        break;
                                                    }
                                                }
                                            }
                                        } else {
                                            method = this.getClass().getMethod(metodo, types);
                                            objResultado = method.invoke(this, rcdNuevo.getNumDocIdentidadFallecido());
                                        }
                                    }

                                    if (objResultado != null) {
                                        if (objResultado instanceof Ani) {
                                            Ani ani = (Ani) objResultado;

                                            if (ani.getANINuip() != null) {
                                                existeDoc = true;
                                                tieneEstado = false;

                                                String[] listaEstados = validacion.getContenido().split(",");

                                                for (String str : listaEstados) {
                                                    if (str.trim().equals(ani.getVIGId().toString())) {
                                                        tieneEstado = true;
                                                    }
                                                }

                                                if (tieneEstado) {
                                                    rcdNuevo.setNumDocIdentidadFallecido(String.valueOf(ani.getANINuip()));
                                                    rcdNuevo.setNombre1Fallecido(ani.getANINombre1());
                                                    rcdNuevo.setNombre2Fallecido(ani.getANINombre2());
                                                    rcdNuevo.setApellido1Fallecido(ani.getANIApellido1());
                                                    rcdNuevo.setApellido2Fallecido(ani.getANIApellido2());
                                                    rcdNuevo.setParticulaFallecido(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                                    rcdNuevo.setSexo(ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? new Sexo(ani.getANISexo()) : null);
                                                } else {
                                                    estadoActual = ani.getVIGId().toString();
                                                }
                                            }
                                        } else if (objResultado instanceof SircTI) {
                                            SircTI sircTI = (SircTI) objResultado;

                                            if (sircTI.getNumDocIdentidad() != null) {
                                                existeDoc = true;
                                                rcdNuevo.setNombre1Fallecido(sircTI.getNombre1());
                                                rcdNuevo.setNombre2Fallecido(sircTI.getNombre2());
                                                rcdNuevo.setApellido1Fallecido(sircTI.getApellido1());
                                                rcdNuevo.setApellido2Fallecido(sircTI.getApellido2());
                                                rcdNuevo.setSexo(sircTI.getSexo() != null && !sircTI.getSexo().isEmpty()
                                                        ? new Sexo(sircTI.getSexo()) : null);
                                            }
                                        } else if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                            existeDoc = true;
                                            SircRCNNuip sircRCNNuip = (SircRCNNuip) objResultado;
                                            rcdNuevo.setNombre1Fallecido(sircRCNNuip.getNombre1());
                                            rcdNuevo.setNombre2Fallecido(sircRCNNuip.getNombre2());
                                            rcdNuevo.setApellido1Fallecido(sircRCNNuip.getApellido1());
                                            rcdNuevo.setApellido2Fallecido(sircRCNNuip.getApellido2());
                                            rcdNuevo.setSexo(sircRCNNuip.getSexo() != null && !sircRCNNuip.getSexo().isEmpty()
                                                    ? new Sexo(sircRCNNuip.getSexo()) : null);
                                        } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                            existeDoc = true;
                                            SircRCNNip sircRCNNip = (SircRCNNip) objResultado;
                                            rcdNuevo.setNombre1Fallecido(sircRCNNip.getNombre1());
                                            rcdNuevo.setNombre2Fallecido(sircRCNNip.getNombre2());
                                            rcdNuevo.setApellido1Fallecido(sircRCNNip.getApellido1());
                                            rcdNuevo.setApellido2Fallecido(sircRCNNip.getApellido2());
                                            rcdNuevo.setSexo(sircRCNNip.getSexo() != null && !sircRCNNip.getSexo().isEmpty()
                                                    ? new Sexo(sircRCNNip.getSexo()) : null);
                                        }
                                    }

                                    if (existeDoc && !tieneEstado) {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                                        String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "exprcn.val.error.inscritoestinvalido");

                                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                        contexto = RequestContext.getCurrentInstance();
                                        contexto.execute("modalValidacionesExpedir();limpiarCampoNumeroDocInscrito();");

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(Integer.parseInt(estadoActual));

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcdNuevo.getNumDocIdentidadFallecido().trim(),
                                            vigencia.getVIGDescr(),
                                            "uno válido para el proceso"
                                        };

                                        mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);

                                        return null;
                                    } else if (!existeDoc) {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                                        String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.error.noexistefallecido");

                                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                        contexto = RequestContext.getCurrentInstance();
                                        contexto.execute("modalValidacionesExpedir();limpiarCampoNumeroDocInscrito();");

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcdNuevo.getNumDocIdentidadFallecido().trim()
                                        };

                                        mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                                        return null;
                                    }
                                } catch (Exception ex) {
                                    LOG.log(Level.SEVERE, "validarImplicadosRCD", ex);
                                    return null;
                                }
                            }
                        }
                    }
                } else {

                    List<String> estados = Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO);
                    SircRCD sircRCD = this.buscarNAFSSircRCD(rcdNuevo, estados);

                    if (sircRCD != null && reconfirmar) {

                        String numDoc = n.restaurarNumDoc(sircRCD.getClaseDocIdentidadFallecido(), sircRCD.getNumDocIdentidadFallecido());

                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClase.find(sircRCD.getClaseDocIdentidadFallecido());

                        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                        Oficina oficina = sircRCD.getCodOficina() != null ? daoOficina.find(sircRCD.getCodOficina()) : null;

                        formatter.applyPattern(rb.getString("exprcd.val.error.existercd"));

                        Object[] argumentosMensaje = {
                            claseDoc.getDescripcion().trim(),
                            numDoc != null ? numDoc : "",
                            sircRCD.getNombre1Fallecido() + (sircRCD.getNombre2Fallecido() != null ? " " + sircRCD.getNombre2Fallecido() : ""),
                            sircRCD.getApellido1Fallecido() + (sircRCD.getApellido2Fallecido() != null ? " " + sircRCD.getApellido2Fallecido() : ""),
                            sircRCD.getSerial(),
                            sircRCD.getFechaInscripcion() != null
                            ? DateOperations.getFechaFormateada(sircRCD.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            oficina != null ? oficina.getDescripcion() : sircRCD.getCodOficina()
                        };

                        mensajesConfirmacion = formatter.format(argumentosMensaje);
                        return null;
                    } else {
                        validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                new String[]{"idItem", "campo", "dato"},
                                item, "rcd", "NAFS");

                        Rcd reg = this.buscarNAFSRCD(rcdNuevo, validacion.getContenido());

                        if (reg != null
                                && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
                            String numDoc = n.restaurarNumDoc(reg.getClaseDocIdentidadFallecido() != null ? reg.getClaseDocIdentidadFallecido().getClaseDoc() : null,
                                    reg.getNumDocIdentidadFallecido());

                            if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                                numDoc = new BigInteger(numDoc).toString();
                            }

                            Particula part = null;

                            if (rcdNuevo.getParticulaFallecido() != null
                                    && !rcdNuevo.getParticulaFallecido().isEmpty()
                                    && rcdNuevo.getParticulaFallecido().matches("\\d+")) {
                                ParticulaDAO daoPart = new ParticulaDAO();
                                part = daoPart.buscarParticula(Integer.parseInt(rcdNuevo.getParticulaFallecido()));
                            }

                            formatter.applyPattern(rb.getString("exprcd.val.error.existercd"));

                            Object[] argumentosMensaje = {
                                reg.getClaseDocIdentidadFallecido() != null ? reg.getClaseDocIdentidadFallecido().getDescripcion().trim() : "",
                                numDoc != null ? numDoc.trim() : "",
                                (reg.getNombre1Fallecido() != null ? reg.getNombre1Fallecido().trim() : "")
                                + (reg.getNombre2Fallecido() != null ? " " + reg.getNombre2Fallecido() : ""),
                                (reg.getApellido1Fallecido() != null ? reg.getApellido1Fallecido().trim() : "")
                                + (reg.getApellido2Fallecido() != null
                                ? " " + (part != null ? part.getPARDescr() + " " : "")
                                + reg.getApellido2Fallecido() : ""),
                                reg.getSerial() != null ? reg.getSerial() : "",
                                reg.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(reg.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                reg.getCodOficinaRCD() != null ? reg.getCodOficinaRCD().getDescripcion() : ""
                            };

                            mensajesConfirmacion = formatter.format(argumentosMensaje);

                            return null;
                        }
                    }
                }
            }
            //Denunciante
            if (IMPLICADO_EL_DENUNCIANTE.equals(implicado)) {
                if (rcdNuevo.getClaseDocIdentidadDenunciante() != null && rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc() != null
                        && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
                    if (!n.validarNumDocClase(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadDenunciante())) {
                        String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.numdoc.digitos");

                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionDenunciante");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesExpedirDenunciante();limpiarCampoNumeroDoc();");
                        Object[] argumentosMensaje = {
                            rcdNuevo.getNumDocIdentidadDenunciante().trim(),
                            rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().trim()
                        };
                        mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                        return null;
                    }

                    claseDocDenunciante = true;
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "campo", "dato"},
                            item, "verificarClaseDocO", rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc());

                    if (validacion != null) {
                        try {
                            String estadoActual = "";
                            existeDoc = false;
                            tieneEstado = false;
                            String metodo = validacion.getMetodo();
                            Class[] types = new Class[]{String.class};
                            Method method = this.getClass().getMethod(metodo, types);

                            Object object = method.invoke(this, rcdNuevo.getNumDocIdentidadDenunciante());

                            if (object != null && object instanceof Ani) {
                                Ani ani = (Ani) object;

                                if (ani.getANINuip() != null) {
                                    existeDoc = true;
                                    estadoActual = ani.getVIGId().toString();
                                    String[] listaEstados = validacion.getContenido().split(",");

                                    for (String str : listaEstados) {
                                        if (str.trim().equals(ani.getVIGId().toString())) {
                                            tieneEstado = true;
                                        }
                                    }

                                    if (tieneEstado) {
                                        rcdNuevo.setNumDocIdentidadDenunciante(String.valueOf(ani.getANINuip()));
                                        rcdNuevo.setNombre1Denunciante(ani.getANINombre1());
                                        rcdNuevo.setNombre2Denunciante(ani.getANINombre2());
                                        rcdNuevo.setApellido1Denunciante(ani.getANIApellido1());
                                        rcdNuevo.setApellido2Denunciante(ani.getANIApellido2());
                                        rcdNuevo.setParticulaDenunciante(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                    } else {
                                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                        ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc());

                                        String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "exprcn.val.error.declarante.estinvalido");

                                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionDenunciante");
                                        contexto = RequestContext.getCurrentInstance();
                                        contexto.execute("modalValidacionesExpedirDenunciante();limpiarCampoNumeroDoc();");

                                        JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                        Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                        Object[] argumentosMensaje = {
                                            claseDoc.getDescripcion().trim(),
                                            rcdNuevo.getNumDocIdentidadDenunciante().trim(),
                                            vigencia.getVIGDescr(),
                                            " uno valido para el proceso",};

                                        mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                                        return null;
                                    }
                                }

                                if (!existeDoc) {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc());

                                    String mensajeBase = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.error.noexistedenunciante");

                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionDenunciante");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionesExpedirDenunciante();limpiarCampoNumeroDoc();");

                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcdNuevo.getNumDocIdentidadDenunciante().trim()
                                    };

                                    mensajesConfirmacion = MessageFormat.format(mensajeBase, argumentosMensaje);
                                    return null;
                                }
                            }
                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, "validarImplicadosRCD", ex);
                            return null;
                        }
                    }
                }
            }
            // Se verifican los documentos del denunciante y del inscrito.
            if (claseDocDenunciante && claseDocInscrito) {
                if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc())
                        && rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadDenunciante())) {
                    mensajesConfirmacion = rb.getString("exprcd.val.error.inscdenunciante");
                    return null;
                }
            }

            documentoTestigos = Boolean.FALSE;

            JpaGenericController<TipoAntecedenteRCx> dao
                    = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);

            String[] params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};

            List<TipoAntecedenteRCx> docs = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    TIPO_REGISTRO_RCD,
                    new TipoEventoRCx(TIPO_EVENTO_INSCRIPCION),
                    Boolean.TRUE);

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }

        return rcdNuevo;
    }

    /**
     * Procesa la petición de expedir un registro civil de defunción.
     */
    public void prepararDatos() {
        String redireccion = "";
        String mensaje = "";
        boolean error = false;
        String modulo = (String) super.getRequestParameterMap().get("modulo");

        Locale currentLocale;

        String login = usuarioSes.getLogin();

        LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - Inicia Validaciones", login);

        //Fecha y Hora de Defunción.
        String fechaDefuncion = rcdNuevo.getFechaDefuncion() != null
                && !rcdNuevo.getFechaDefuncion().toString().isEmpty() ? rcdNuevo.getFechaDefuncion().toString() : "";
        String horaDefuncion = rcdNuevo.getHoraDefuncion() != null
                && !rcdNuevo.getHoraDefuncion().toString().isEmpty() ? rcdNuevo.getHoraDefuncion().toString() : "";

        if (fechaDefuncion.equals(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY)) && horaDefuncion != null && !horaDefuncion.isEmpty()) {

            String horaActual = DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM);

            if (horaDefuncion.compareTo(horaActual) > 0) {
                error = true;
                ResourceBundle mensajesDefuncion = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", this.currentLocale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(this.currentLocale);
                formatter.applyPattern(mensajesDefuncion.getString("exprcd.val.error.horadefuncioninvalida"));
                Object[] argumentosMensaje = {horaActual};
                mensaje = formatter.format(argumentosMensaje);
            }
        }

        //Oficina que reporta
        String codigoEntidad = rcdNuevo.getCodOficinaRCD().getCodOficina();
        //Inscrito
        String claseDocIFallecido = rcdNuevo.getClaseDocIdentidadFallecido() != null ? rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() : rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc();
        String numDocFallecido = rcdNuevo.getNumDocIdentidadFallecido();
        String apellido1Fallecido = rcdNuevo.getApellido1Fallecido();
        String particulaFallecido = rcdNuevo.getParticulaFallecido() != null
                ? !rcdNuevo.getParticulaFallecido().isEmpty() ? rcdNuevo.getParticulaFallecido() : "0"
                : rcdNuevo.getParticulaFallecido() != null
                && !rcdNuevo.getParticulaFallecido().isEmpty() ? rcdNuevo.getParticulaFallecido() : "0";
        String apellido2Fallecido = rcdNuevo.getApellido2Fallecido();
        String nombre1Fallecido = rcdNuevo.getNombre1Fallecido();
        String nombre2Fallecido = rcdNuevo.getNombre2Fallecido();
        String sexoFallecido = rcdNuevo.getSexo() != null
                ? !rcdNuevo.getSexo().getCodSexo().isEmpty() ? rcdNuevo.getSexo().getCodSexo() : ""
                : rcdNuevo.getSexo() != null && !rcdNuevo.getSexo().getCodSexo().isEmpty() ? rcdNuevo.getSexo().getCodSexo() : "";
        
        //Lugar de defunción.
        String paisDefuncion = rcdNuevo.getPaisDefuncion().getCodPais().toString() != null
                ? !rcdNuevo.getPaisDefuncion().getCodPais().toString().isEmpty() ? rcdNuevo.getPaisDefuncion().getCodPais().toString() : "0"
                : rcdNuevo.getPaisDefuncion() != null && !rcdNuevo.getPaisDefuncion().toString().isEmpty() ? rcdNuevo.getPaisDefuncion().toString() : "0";
        String departamentoDefuncion = rcdNuevo.getDeptoDefuncion().getCodDepto().toString() != null
                ? !rcdNuevo.getDeptoDefuncion().getCodDepto().toString().isEmpty() ? rcdNuevo.getDeptoDefuncion().getCodDepto().toString() : "0"
                : rcdNuevo.getDeptoDefuncion() != null && !rcdNuevo.getDeptoDefuncion().toString().isEmpty() ? rcdNuevo.getDeptoDefuncion().toString() : "0";

        String municipioDefuncion = rcdNuevo.getMpioDefuncion().getCodMpio().toString() != null
                ? !rcdNuevo.getMpioDefuncion().getCodMpio().toString().isEmpty() ? rcdNuevo.getMpioDefuncion().getCodMpio().toString() : "0"
                : rcdNuevo.getMpioDefuncion() != null && !rcdNuevo.getMpioDefuncion().toString().isEmpty() ? rcdNuevo.getMpioDefuncion().toString() : "0";

        String corregimientoDefuncion = rcdNuevo.getCorregDefuncion() != null
                ? !rcdNuevo.getCorregDefuncion().getIdCorreg().toString().isEmpty() ? rcdNuevo.getCorregDefuncion().getIdCorreg().toString() : ""
                : rcdNuevo.getCorregDefuncion() != null && !rcdNuevo.getCorregDefuncion().toString().isEmpty() ? rcdNuevo.getCorregDefuncion().toString() : "";

        String documentoPresentado = rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() != null
                ? !rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().isEmpty() ? rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() : null
                : rcdNuevo.getDocAntecedente() != null && !rcdNuevo.getDocAntecedente().toString().isEmpty() ? rcdNuevo.getDocAntecedente().toString() : null;

        //Denunciante
        String tipoDenunciante = rcdNuevo.getTipoDeclarante().toString();

        String tipoDenuncianteJuridico = rcdNuevo.getTipoDeclaranteJuridico() != null
                ? !rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty() ? rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() : ""
                : rcdNuevo.getTipoDeclaranteJuridico() != null && !rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty() ? rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() : "";

        String claseDocDenunciante = rcdNuevo.getClaseDocIdentidadDenunciante() != null
                ? rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc() : "";

        String numDocDenunciante = rcdNuevo.getNumDocIdentidadDenunciante() != null ? rcdNuevo.getNumDocIdentidadDenunciante() : "";
        String apellido1Denunciante = rcdNuevo.getApellido1Denunciante();
        String particulaDenunciante = rcdNuevo.getParticulaDenunciante() != null
                ? !rcdNuevo.getParticulaDenunciante().isEmpty() ? rcdNuevo.getParticulaDenunciante() : "0"
                : rcdNuevo.getParticulaDenunciante() != null
                && !rcdNuevo.getParticulaDenunciante().isEmpty() ? rcdNuevo.getParticulaDenunciante() : "0";
        String apellido2Denunciante = rcdNuevo.getApellido2Denunciante();
        String nombre1Denunciante = rcdNuevo.getNombre1Denunciante();
        String nombre2Denunciante = rcdNuevo.getNombre2Denunciante();

        //Testigos
        String claseDocTestigo1 = rcdNuevo.getClaseDocIdentidadTestigo1() != null
                ? rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc() : rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc();
        String numDocTestigo1 = rcdNuevo.getNumDocIdentidadTestigo1() != null ? rcdNuevo.getNumDocIdentidadTestigo1() : "";
        String apellido1Testigo1 = rcdNuevo.getApellido1Testigo1();
        String particulaTestigo1 = rcdNuevo.getParticulaTestigo1() != null
                ? !rcdNuevo.getParticulaTestigo1().isEmpty() ? rcdNuevo.getParticulaTestigo1() : "0"
                : rcdNuevo.getParticulaTestigo1() != null
                && !rcdNuevo.getParticulaTestigo1().isEmpty() ? rcdNuevo.getParticulaTestigo1() : "0";
        String apellido2Testigo1 = rcdNuevo.getApellido2Testigo1();
        String nombre1Testigo1 = rcdNuevo.getNombre1Testigo1();
        String nombre2Testigo1 = rcdNuevo.getNombre2Testigo1();

        String claseDocTestigo2 = rcdNuevo.getClaseDocIdentidadTestigo2() != null
                ? rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc() : rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc();
        String numDocTestigo2 = rcdNuevo.getNumDocIdentidadTestigo2() != null ? rcdNuevo.getNumDocIdentidadTestigo2() : "";
        String apellido1Testigo2 = rcdNuevo.getApellido1Testigo2();
        String particulaTestigo2 = rcdNuevo.getParticulaTestigo2() != null
                ? !rcdNuevo.getParticulaTestigo2().isEmpty() ? rcdNuevo.getParticulaTestigo2() : "0"
                : rcdNuevo.getParticulaTestigo2() != null
                && !rcdNuevo.getParticulaTestigo2().isEmpty() ? rcdNuevo.getParticulaTestigo2() : "0";
        String apellido2Testigo2 = rcdNuevo.getApellido2Testigo2();
        String nombre1Testigo2 = rcdNuevo.getNombre1Testigo2();
        String nombre2Testigo2 = rcdNuevo.getNombre2Testigo2();

        String nombreInspector = rcdNuevo.getNombresInspector();
        String cargoInspector = rcdNuevo.getCargoInspector();

        String juzgado = rcdNuevo.getJuzgado();
        String fechaSentencia = rcdNuevo.getFechaSentencia() != null
                && !rcdNuevo.getFechaSentencia().toString().isEmpty() ? rcdNuevo.getFechaSentencia().toString() : "";

        String numCertificadoDefuncion = rcdNuevo.getNumCertificadoDefuncion();

        String nombreFuncionario = rcdNuevo.getNombresFuncionario();
        String cargoFuncionario = rcdNuevo.getCargoFuncionario();

        String numNotas = rcdNuevo.getNotas();
        StringBuilder notas = null;
        StringBuilder notasIRG = null;

        String fechaInscripcion = rcdNuevo.getFechaInscripcion() != null
                && !rcdNuevo.getFechaInscripcion().toString().isEmpty() ? rcdNuevo.getFechaInscripcion().toString() : "";
        String funcionarioAutoriza = rcdNuevo.getNombresFuncionarioAutoriza();

        String oficinaAutoriza = rcdNuevo.getCodOficinaAutorizaRCD().getDescripcion();

        Boolean generarLibVarios = false;
        try {
            rcdNuevo.setNombresFuncionarioAutoriza(funcionarioAutoriza);

            //Datos Oficina reportante
            Oficina oficina = (Oficina) this.getFromSession("oficina");
            rcdNuevo.setCodOficinaRCD(oficina != null ? oficina : new Oficina(codigoEntidad));

            //Datos Fallecido
            rcdNuevo.setNombre1Fallecido(nombre1Fallecido != null ? nombre1Fallecido.toUpperCase().trim() : nombre1Fallecido);
            rcdNuevo.setNombre2Fallecido(nombre2Fallecido != null ? nombre2Fallecido.toUpperCase().trim() : nombre2Fallecido);
            rcdNuevo.setApellido1Fallecido(apellido1Fallecido != null ? apellido1Fallecido.toUpperCase().trim() : apellido1Fallecido);
            rcdNuevo.setApellido2Fallecido(apellido2Fallecido != null ? apellido2Fallecido.toUpperCase().trim() : apellido2Fallecido);
            rcdNuevo.setParticulaFallecido(particulaFallecido != null ? particulaFallecido.toUpperCase().trim() : particulaFallecido);
            rcdNuevo.setSexo(new Sexo(sexoFallecido.isEmpty() ? null : sexoFallecido));
            rcdNuevo.setNumDocIdentidadFallecido(numDocFallecido);
            rcdNuevo.setClaseDocIdentidadFallecido(claseDocIFallecido != null && !claseDocIFallecido.isEmpty() ? new ClaseDoc(claseDocIFallecido) : null);

            //Defuncion
            //Lugar Defunción
            rcdNuevo.setPaisDefuncion(new Pais(Integer.parseInt(paisDefuncion)));
            rcdNuevo.setDeptoDefuncion(new Depto(Short.parseShort(departamentoDefuncion)));

            rcdNuevo.setMpioDefuncion(new Mpio(Integer.parseInt(municipioDefuncion)));
            if (corregimientoDefuncion != "") {
                rcdNuevo.setCorregDefuncion(corregimientoDefuncion == null ? null : new Correg(Integer.parseInt(corregimientoDefuncion)));
            }
            
            /**
             * verificar el manejo del tiempo.
             */
            //Denunciante
            rcdNuevo.setTipoDeclarante(tipoDenunciante != null && !tipoDenunciante.isEmpty() ? tipoDenunciante.charAt(0) : null);

            //Juridico
            rcdNuevo.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(tipoDenuncianteJuridico));

            //Natural
            rcdNuevo.setClaseDocIdentidadDenunciante(claseDocDenunciante != null && !claseDocDenunciante.isEmpty() ? new ClaseDoc(claseDocDenunciante) : null);
            rcdNuevo.setNumDocIdentidadDenunciante(numDocDenunciante);
            rcdNuevo.setApellido1Denunciante(apellido1Denunciante != null ? apellido1Denunciante.toUpperCase().trim() : apellido1Denunciante);
            rcdNuevo.setApellido2Denunciante(apellido2Denunciante != null ? apellido2Denunciante.toUpperCase().trim() : apellido2Denunciante);
            rcdNuevo.setNombre1Denunciante(nombre1Denunciante != null ? nombre1Denunciante.toUpperCase().trim() : nombre1Denunciante);
            rcdNuevo.setNombre2Denunciante(nombre2Denunciante != null ? nombre2Denunciante.toUpperCase().trim() : nombre2Denunciante);
            rcdNuevo.setParticulaDenunciante(particulaDenunciante != null ? particulaDenunciante.toUpperCase().trim() : particulaDenunciante);

            //Testigo 1
            rcdNuevo.setClaseDocIdentidadTestigo1(claseDocTestigo1 != null && !claseDocTestigo1.isEmpty() ? new ClaseDoc(claseDocTestigo1) : null);
            rcdNuevo.setNumDocIdentidadTestigo1(numDocTestigo1);
            rcdNuevo.setApellido1Testigo1(apellido1Testigo1 != null ? apellido1Testigo1.toUpperCase().trim() : apellido1Testigo1);
            rcdNuevo.setApellido2Testigo1(apellido2Testigo1 != null ? apellido2Testigo1.toUpperCase().trim() : apellido2Testigo1);
            rcdNuevo.setNombre1Testigo1(nombre1Testigo1 != null ? nombre1Testigo1.toUpperCase().trim() : nombre1Testigo1);
            rcdNuevo.setNombre2Testigo1(nombre2Testigo1 != null ? nombre2Testigo1.toUpperCase().trim() : nombre2Testigo1);
            rcdNuevo.setParticulaTestigo1(particulaTestigo1 != null ? particulaTestigo1.toUpperCase().trim() : particulaTestigo1);

            //Tesgigo 2
            rcdNuevo.setClaseDocIdentidadTestigo2(claseDocTestigo2 != null && !claseDocTestigo2.isEmpty() ? new ClaseDoc(claseDocTestigo2) : null);
            rcdNuevo.setNumDocIdentidadTestigo2(numDocTestigo2);
            rcdNuevo.setApellido1Testigo2(apellido1Testigo2 != null ? apellido1Testigo2.toUpperCase().trim() : apellido1Testigo2);
            rcdNuevo.setApellido2Testigo2(apellido2Testigo2 != null ? apellido2Testigo2.toUpperCase().trim() : apellido2Testigo2);
            rcdNuevo.setNombre1Testigo2(nombre1Testigo2 != null ? nombre1Testigo2.toUpperCase().trim() : nombre1Testigo2);
            rcdNuevo.setNombre2Testigo2(nombre2Testigo2 != null ? nombre2Testigo2.toUpperCase().trim() : nombre2Testigo2);
            rcdNuevo.setParticulaTestigo2(particulaTestigo2 != null ? particulaTestigo2.toUpperCase().trim() : particulaTestigo2);

            //Registrada
            rcdNuevo.setDocAntecedente(new TipoDocAntecedente(documentoPresentado));
            rcdNuevo.setNombresFuncionario(nombreFuncionario);
            rcdNuevo.setCargoFuncionario(cargoFuncionario);

            //certificado medico
            rcdNuevo.setNumCertificadoDefuncion(numCertificadoDefuncion);

            //sentencia judicial
            rcdNuevo.setJuzgado(juzgado);

            //
            rcdNuevo.setNombresInspector(nombreInspector);
            rcdNuevo.setCargoInspector(cargoInspector);

            // Oficina que Autporiza
            if (oficinaAutoriza != null && !oficinaAutoriza.equals("")) {
                Oficina OfAturiza = null;
                JpaGenericController<Oficina> daoOficinaAu = new JpaGenericController<Oficina>(Oficina.class);
                OfAturiza = daoOficinaAu.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficinaAutoriza);
                rcdNuevo.setCodOficinaAutorizaRCD(oficina != null ? oficina : new Oficina(codigoEntidad));
            } else {
                rcdNuevo.setCodOficinaAutorizaRCD(null);
            }

            rcdNuevo.setNotasIRG(NotaParser.notaToStringIRG(this.notasNuevasList));

            this.getRcdNuevo().setIpUsuario(super.getIpClient());
            String ipAddress = super.getIpClient();
            rcdNuevo.setIpUsuario(ipAddress);
            rcdNuevo.setUsuario(usuarioSes.getLogin());

            //Se obtiene el tipo de evento rcx.
            JpaGenericController<FormularioValidaciones> daoFormulario
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);
            FormularioValidaciones frm
                    = daoFormulario.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item,
                            "VL-2", "grabar");

            rcdNuevo.setEstadoProceso(new Estados(frm.getContenido()));
            rcdNuevo.setTipoEventoRCx(frm.getIdFormularioEvento().getTipoEventoRCx());

            String var = rcdNuevo.getDocAntecedente().getDescripcion() != null
                    && !rcdNuevo.getDocAntecedente().getDescripcion().isEmpty() ? rcdNuevo.getDocAntecedente().getDescripcion() : "";
            if (var.equals(CERTIFICADO_MEDICO)) {
                DateOperations dateOperation = new DateOperations();
                boolean dato = dateOperation.validarRangoDiasHabiles(fechaInscripcion, fechaDefuncion);
                if (!dato) {
                    JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                    Oficina o = dao.find(rcdNuevo.getCodOficinaRCD().getCodOficina());
                    String usuario = usuarioSes.getLogin();
                    RegistroCivilDefuncion expedirRcd = new RegistroCivilDefuncion(this.currentLocale, o, usuario);

                    LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 1 - A grabar.", login);

                    grabarRCD();
                    LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 1 - Finaliza llamado a grabaci\u00f3n.", login);

                    if (grabarRCD() != null) {
                        
                    } else {
                        error = true;
                        mensaje = expedirRcd.getMsgResultado();
                    }
                } else {
                    super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.val.error.certificadomedico.fechamayor");

                    RequestContext.getCurrentInstance().update("formularioRCX:dlgmensajesConfirmacionDocPres");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionesExpedirDocPresentado();");
                }
            } else if (!error) {
                JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                Oficina o = dao.find(rcdNuevo.getCodOficinaRCD().getCodOficina());
                String usuario = usuarioSes.getLogin();

                RegistroCivilDefuncion expedirRcd = new RegistroCivilDefuncion(this.currentLocale, o, usuario);

                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 2 - Llamado a grabaci\u00f3n.", login);
                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 2 - Finaliza llamado a grabaci\u00f3n.", login);

                if (generarLibVarios) {
                    return;
                }

                if (grabarRCD() != null) {
                    if (!activaLibroVarios) {
                            super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "rercd.grabacion.ok");
                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionesExpedir();");
                        }
                } else {
                    error = true;
                    mensaje = expedirRcd.getMsgResultado();
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());

        } finally {
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Finaliza proceso de grabaci\u00f3n.", login);
            iniciarLibroVarios();
            if (!generarLibVarios) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - B - ServletRCD - Inicia busqueda de informaci\u00f3n y redirecci\u00f3n.", login);

            }
        }
    }

    /**
     * Realiza la grabación de un registro civil de defunción.
     *
     * @return éxito o no en grabación de objeto RcdNuevo.
     */
    public Rcd grabarRCD() {
        boolean grabado;
        msgResultado = "";
        Rcd rcd = new Rcd();

        if (rcdNuevo == null) {
            msgResultado = ERROR_SIN_DATOS;
            return null;
        }

        String tipoPerfil;
        tipoPerfil = Utilidades.getPerfil(usuarioSes, String.valueOf(item));

        if (tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            if (rcdNuevo.getCodOficinaAutorizaRCD() == null) {
                msgResultado = ERROR_SIN_OFICINA_AUTORIZA;
                return null;
            }
        }

        if (rcdNuevo.getClaseDocIdentidadFallecido() != null
                && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()) {
              rcd.setClaseDocIdentidadFallecido(rcdNuevo.getClaseDocIdentidadFallecido());
        }

        if (rcdNuevo.getClaseDocIdentidadDenunciante() != null
                && rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadDenunciante(rcdNuevo.getClaseDocIdentidadDenunciante());
        } else {
            rcdNuevo.setClaseDocIdentidadDenunciante(null);
        }

        if (rcdNuevo.getClaseDocIdentidadTestigo1() != null
                && rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadTestigo1(rcdNuevo.getClaseDocIdentidadTestigo1());
        } else {
            rcdNuevo.setClaseDocIdentidadTestigo1(null);
        }

        if (rcdNuevo.getClaseDocIdentidadTestigo2() != null
                && rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadTestigo2(rcdNuevo.getClaseDocIdentidadTestigo2());
        } else {
            rcdNuevo.setClaseDocIdentidadTestigo2(null);
        }

        //Se obtiene la oficina.
        if (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getTipoOficina() == null) {
            rcd.setCodOficinaRCD(rcdNuevo.getCodOficinaRCD());
        }
        
        //Sexo
        if (rcdNuevo.getSexo() != null
                && rcdNuevo.getSexo().getCodSexo() != null && !rcdNuevo.getSexo().getCodSexo().toString().isEmpty()) {
            rcd.setSexo(rcdNuevo.getSexo());
        } else {
            rcdNuevo.setSexo(null);
        }
        
        // País
        
        if (rcdNuevo.getPaisDefuncion() != null
                && rcdNuevo.getPaisDefuncion().getCodPais() != null && rcdNuevo.getPaisDefuncion().getCodPais().intValue() > 0) {
            rcd.setPaisDefuncion(rcdNuevo.getPaisDefuncion());
        } else {
            rcdNuevo.setPaisDefuncion(null);
        }
        
        //Departamento
        if (rcdNuevo.getDeptoDefuncion() != null
                && rcdNuevo.getDeptoDefuncion().getCodDepto() != null && rcdNuevo.getDeptoDefuncion().getCodDepto().shortValue() > -1) {
            rcd.setDeptoDefuncion(rcdNuevo.getDeptoDefuncion());
        } else {
            rcdNuevo.setDeptoDefuncion(null);
        }
        
        //Municipio
        if (rcdNuevo.getMpioDefuncion() != null
                && rcdNuevo.getMpioDefuncion().getCodMpio() != null && rcdNuevo.getMpioDefuncion().getCodMpio().intValue() > 0) {
            rcd.setMpioDefuncion(rcdNuevo.getMpioDefuncion());
        } else {
            rcdNuevo.setMpioDefuncion(null);
        }
        
        //Corregimiento
        if (rcdNuevo.getCorregDefuncion() != null && rcdNuevo.getCorregDefuncion().getIdCorreg().longValue() > 0) {
            rcd.setCorregDefuncion(rcdNuevo.getCorregDefuncion());
        } else {
            rcdNuevo.setCorregDefuncion(null);
        }
        
        // TipoDeclaranteJuridico
        if (rcdNuevo.getTipoDeclaranteJuridico() != null
                && rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null && !rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty()) {
              rcd.setTipoDeclaranteJuridico(rcdNuevo.getTipoDeclaranteJuridico());
        }else {
            rcdNuevo.setTipoDeclaranteJuridico(null);
        }
        
        // TipoDocAntecedente
        if (rcdNuevo.getDocAntecedente() != null
                && rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() != null && !rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().toString().isEmpty()) {
            rcd.setDocAntecedente(rcdNuevo.getDocAntecedente());
        } else {
            rcdNuevo.setDocAntecedente(null);
        }
        
        // Estado
        if (rcdNuevo.getEstadoProceso() != null
                && rcdNuevo.getEstadoProceso().getCodEstados() != null && !rcdNuevo.getEstadoProceso().getCodEstados().isEmpty()) {
            rcd.setEstadoProceso(rcdNuevo.getEstadoProceso());
        } else {
            rcdNuevo.setEstadoProceso(null);
        }
        //Inconsistencias en nombres.
        FormularioValidaciones validacion;

        rcdNuevo.setInconsistenciaNombresInscrito(false);
        rcdNuevo.setInconsistenciaSexo(false);
        rcdNuevo.setInconsistenciaNombresDenunciante(false);
        rcdNuevo.setInconsistenciaNombresTestigo1(false);
        rcdNuevo.setInconsistenciaNombresTestigo2(false);

        if (rcdNuevo.getClaseDocIdentidadFallecido() != null
                && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()
                && rcdNuevo.getNumDocIdentidadFallecido() != null && !rcdNuevo.getNumDocIdentidadFallecido().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 1 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = null;
                    Object objResultado = null;

                    if (metodo != null) {
                        if (metodo.contains(",")) {
                            String[] metodos = metodo.split(",");

                            for (String str : metodos) {
                                method = this.getClass().getMethod(str, types);
                                objResultado = method.invoke(this, rcdNuevo.getNumDocIdentidadFallecido());

                                if (objResultado != null) {
                                    if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                        break;
                                    } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                        break;
                                    }
                                }
                            }
                        } else {
                            method = this.getClass().getMethod(metodo, types);
                            objResultado = method.invoke(this, rcdNuevo.getNumDocIdentidadFallecido());
                        }
                    }

                    if (objResultado != null) {
                        if (objResultado instanceof Ani && ((Ani) objResultado).getANINuip() != null) {
                            Ani ani = (Ani) objResultado;

                            if (!ani.getANIApellido1().trim().equals(rcdNuevo.getApellido1Fallecido())
                                    || (ani.getANIApellido2() != null && !ani.getANIApellido2().trim().equals(rcdNuevo.getApellido2Fallecido()))
                                    || !ani.getANINombre1().trim().equals(rcdNuevo.getNombre1Fallecido())
                                    || (ani.getANINombre2() != null && !ani.getANINombre2().trim().equals(rcdNuevo.getNombre2Fallecido()))
                                    || (ani.getPARId() != null && !ani.getPARId().toString().equals(rcdNuevo.getParticulaFallecido()))) {
                                rcdNuevo.setInconsistenciaNombresInscrito(true);
                            }

                            if (!ani.getANISexo().equals(rcdNuevo.getSexo().getCodSexo())) {
                                rcdNuevo.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircTI && ((SircTI) objResultado).getNumDocIdentidad() != null) {
                            SircTI sircTI = (SircTI) objResultado;

                            if (!sircTI.getApellido1().trim().equals(rcdNuevo.getApellido1Fallecido())
                                    || (sircTI.getApellido2() != null && !sircTI.getApellido2().trim().equals(rcdNuevo.getApellido2Fallecido()))
                                    || !sircTI.getNombre1().trim().equals(rcdNuevo.getNombre1Fallecido())
                                    || (sircTI.getNombre2() != null && !sircTI.getNombre2().trim().equals(rcdNuevo.getNombre2Fallecido()))) {
                                rcdNuevo.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircTI.getSexo().equals(rcdNuevo.getSexo().getCodSexo())) {
                                rcdNuevo.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                            SircRCNNuip sircRCNNuip = (SircRCNNuip) objResultado;

                            if (!sircRCNNuip.getApellido1().trim().equals(rcdNuevo.getApellido1Fallecido())
                                    || !sircRCNNuip.getApellido2().trim().equals(rcdNuevo.getApellido2Fallecido())
                                    || !sircRCNNuip.getNombre1().trim().equals(rcdNuevo.getNombre1Fallecido())
                                    || !sircRCNNuip.getNombre2().trim().equals(rcdNuevo.getNombre2Fallecido())) {
                                rcdNuevo.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNuip.getSexo().equals(rcdNuevo.getSexo().getCodSexo())) {
                                rcdNuevo.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                            SircRCNNip sircRCNNip = (SircRCNNip) objResultado;

                            if (!sircRCNNip.getApellido1().trim().equals(rcdNuevo.getApellido1Fallecido())
                                    || !sircRCNNip.getApellido2().trim().equals(rcdNuevo.getApellido2Fallecido())
                                    || !sircRCNNip.getNombre1().trim().equals(rcdNuevo.getNombre1Fallecido())
                                    || !sircRCNNip.getNombre2().trim().equals(rcdNuevo.getNombre2Fallecido())) {
                                rcdNuevo.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNip.getSexo().equals(rcdNuevo.getSexo().getCodSexo())) {
                                rcdNuevo.setInconsistenciaSexo(true);
                            }
                        }

                    }
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, null, ex);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorSistema", FacesMessage.SEVERITY_ERROR,
                            ex.getLocalizedMessage());
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 1 con reflection.", usuarioSes.getLogin());
            }
        }

        //Denunciante
        if (rcdNuevo.getClaseDocIdentidadDenunciante() != null && rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc() != null
                && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 2 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcdNuevo.getNumDocIdentidadDenunciante());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (ani.getANINombre2() == null) {
                                ani.setANINombre2("");
                            }
                            if (ani.getANIApellido2() == null) {
                                ani.setANIApellido2("");
                            }
                            if (!ani.getANIApellido1().trim().equals(rcdNuevo.getApellido1Denunciante())
                                    || !ani.getANIApellido2().trim().equals(rcdNuevo.getApellido2Denunciante())
                                    || !ani.getANINombre1().trim().equals(rcdNuevo.getNombre1Denunciante())
                                    || !ani.getANINombre2().trim().equals(rcdNuevo.getNombre2Denunciante())
                                    || !ani.getPARId().toString().equals(rcdNuevo.getParticulaDenunciante())) {
                                rcdNuevo.setInconsistenciaNombresDenunciante(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, null, ex);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 2 con reflection.", usuarioSes.getLogin());
            }
        }

        //Testigos
        if (rcdNuevo.getNumDocIdentidadTestigo1() != null && !rcdNuevo.getNumDocIdentidadTestigo1().isEmpty()
                && rcdNuevo.getNumDocIdentidadTestigo2() != null && !rcdNuevo.getNumDocIdentidadTestigo2().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            //testigo 1
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 3 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcdNuevo.getNumDocIdentidadTestigo1());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(rcdNuevo.getApellido1Testigo1())
                                    || !ani.getANIApellido2().trim().equals(rcdNuevo.getApellido2Testigo1())
                                    || !ani.getANINombre1().trim().equals(rcdNuevo.getNombre1Testigo1())
                                    || !ani.getANINombre2().trim().equals(rcdNuevo.getNombre2Testigo1())
                                    || !ani.getPARId().toString().equals(rcdNuevo.getParticulaTestigo1())) {
                                rcdNuevo.setInconsistenciaNombresTestigo1(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, null, ex);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 3 con reflection.", usuarioSes.getLogin());
            }

            //testigo 2
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 4 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcdNuevo.getNumDocIdentidadTestigo2());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(rcdNuevo.getApellido1Testigo2())
                                    || !ani.getANIApellido2().trim().equals(rcdNuevo.getApellido2Testigo2())
                                    || !ani.getANINombre1().trim().equals(rcdNuevo.getNombre1Testigo2())
                                    || !ani.getANINombre2().trim().equals(rcdNuevo.getNombre2Testigo2())
                                    || !ani.getPARId().toString().equals(rcdNuevo.getParticulaTestigo2())) {
                                rcdNuevo.setInconsistenciaNombresTestigo2(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, null, ex);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 4 con reflection.", usuarioSes.getLogin());
            }
        }

        NumDocValidations n = new NumDocValidations(this.locale);

        // Inscrito
        if (rcdNuevo.getClaseDocIdentidadFallecido() != null
                && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadFallecido(n.completarNumDoc(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadFallecido()));
        }
        // Denunciante
        if (rcdNuevo.getClaseDocIdentidadDenunciante() != null
                && rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadDenunciante(n.completarNumDoc(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadDenunciante()));
        }
        // Testigos
        if (rcdNuevo.getClaseDocIdentidadTestigo1() != null
                && rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadTestigo1(n.completarNumDoc(rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadTestigo1()));
        }
        if (rcdNuevo.getClaseDocIdentidadTestigo2() != null
                && rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadTestigo2(n.completarNumDoc(rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().trim(), rcdNuevo.getNumDocIdentidadTestigo2()));
        }

        boolean error = false;
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inicia.", usuarioSes.getLogin());
        // Grabación
        try {
            rcdNuevo.setFechaYHoraGrabacion(new Date());

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            grabado = jpaRcd.create(rcdNuevo);

            if (!grabado) {
                msgResultado = jpaRcd.getMsgString();
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza.", usuarioSes.getLogin());
        
        // Inscrito
        if (rcdNuevo.getClaseDocIdentidadFallecido() != null
                && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadFallecido(new BigInteger(rcdNuevo.getNumDocIdentidadFallecido()).toString());
        }
        // Denunciante
        if (rcdNuevo.getClaseDocIdentidadDenunciante() != null
                && rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadDenunciante(new BigInteger(rcdNuevo.getNumDocIdentidadDenunciante()).toString());
        }
        // Testigos
        if (rcdNuevo.getClaseDocIdentidadTestigo1() != null
                && rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadTestigo1(new BigInteger(rcdNuevo.getNumDocIdentidadTestigo1()).toString());
        }
        if (rcdNuevo.getClaseDocIdentidadTestigo2() != null
                && rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
            rcdNuevo.setNumDocIdentidadTestigo2(new BigInteger(rcdNuevo.getNumDocIdentidadTestigo2()).toString());
        }

        return !error ? rcdNuevo : null;
    }

    /**
     * Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD.
     *
     * @param claseDocIdentidadFallecido tipo de documento del fallecido.
     * @param numDocIdentidadFallecido número de identidad del fallecido.
     * @param estados estado del documento del fallecido.
     * @return sircRcd lista en sirc.
     */
    public SircRCD buscarDocumentoSircRCD(String claseDocIdentidadFallecido,
            String numDocIdentidadFallecido, List<String> estados) {
        Oficina oficina = (Oficina) super.getFromSession("oficina");
        String usuario = super.getUserLogin();

        SircRCD sircRcd = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> jpaRcd
                    = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario);

            List<SircRCD> sircRcdlist = jpaRcd.findQuery("SircRCD.findByDocumentoValido",
                    new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "estadoList"},
                    claseDocIdentidadFallecido, numDocIdentidadFallecido, estados);

            if (sircRcdlist != null && !sircRcdlist.isEmpty()) {
                sircRcd = sircRcdlist.get(0);
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(claseDocIdentidadFallecido,
                        numDocIdentidadFallecido, adaptaListaEstadosSrcw(estados));
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarDocumentoSircRCD", claseDocIdentidadFallecido
                            + " " + numDocIdentidadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRcd = sircRCDList.get(0);
                }
            } catch (ParseException | NumberFormatException | WebServiceInvocationException ex) {
                LOG.log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
            }
        }
        return sircRcd;
    }

    /**
     * Busca un registro en la tabla SIRC-RCD con la clase y el número del
     * documento de identidad.
     *
     * @param claseDocIdentidadFallecido tipo de documento del fallecido.
     * @param numDocIdentidadFallecido número de identidad del fallecido.
     * @param estados estado del documento del fallecido.
     * @return lista rcd.
     */
    public Rcd buscarDocumentoRCD(String claseDocIdentidadFallecido,
            String numDocIdentidadFallecido, List<String> estados) {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);

        List<Rcd> rcd = jpaRcd.findQuery("Rcd.findByDocumentoValido",
                new String[]{"claseDoc", "numDocIdentidadFallecido", "estadoList"},
                claseDocIdentidadFallecido, numDocIdentidadFallecido, estados);

        if (rcd != null && !rcd.isEmpty()) {
            return rcd.get(0);
        }

        return null;
    }

    /**
     * Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD.
     *
     * @param rcd objeto registro civil de defunción.
     * @param estados estado del documento del fallecido.
     * @return objeto sircRCD.
     */
    public SircRCD buscarNAFSSircRCD(Rcd rcd, List<String> estados) {
        Oficina oficina = (Oficina) super.getFromSession("oficina");
        String usuario = (String) super.getFromSession("usuario");
        SircRCD sircRCD = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> dao = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario);
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("apellido1Fallecido", rcd.getApellido1Fallecido());
            map.put("apellido2Fallecido", rcd.getApellido2Fallecido());
            map.put("nombre1Fallecido", rcd.getNombre1Fallecido());
            map.put("nombre2Fallecido", rcd.getNombre2Fallecido());
            map.put("sexo", rcd.getSexo().getCodSexo());
            map.put("fechaDefuncion", rcd.getFechaDefuncion());

            try {
                sircRCD = dao.find("SircRCD.findByNAFS", map);

                if (sircRCD == null
                        && (rcd.getApellido2Fallecido().isEmpty() || rcd.getNombre2Fallecido().isEmpty())) {
                    String query;

                    if (rcd.getApellido2Fallecido().isEmpty() && rcd.getNombre2Fallecido().isEmpty()) {
                        //Segundo nombre y segundo apellido vacios
                        query = "SircRCD.findByNAFSA2N2Nulo";
                        map.remove("nombre2Fallecido");
                        map.remove("apellido2Fallecido");
                    } else if (!rcd.getNombre2Fallecido().isEmpty()) {
                        //Segundo apellido vacio
                        query = "SircRCD.findByNAFSA2Nulo";
                        map.remove("apellido2Fallecido");
                    } else {
                        //Segundo nombre vacio
                        query = "SircRCD.findByNAFSN2Nulo";
                        map.remove("nombre2Fallecido");
                    }

                    sircRCD = dao.find(query, map);
                }

                if (sircRCD != null && !estados.contains(sircRCD.getEstado())) {
                    sircRCD = null;
                }
            } catch (Exception ex) {
                sircRCD = null;
                LOG.log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSircRCDNAF(rcd.getApellido1Fallecido(), rcd.getApellido2Fallecido(),
                        rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(), rcd.getSexo().getCodSexo(), rcd.getFechaDefuncion(),
                        Adaptador.adaptaListaEstadosSrcw(estados));
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarNAFSSircRCD", rcd.getApellido1Fallecido() + " " + rcd.getApellido2Fallecido()
                            + " " + rcd.getNombre1Fallecido() + " " + rcd.getNombre2Fallecido() + " " + rcd.getFechaDefuncion()};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCD = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            }
        }
        return sircRCD;
    }

    /**
     * Busca un registro en la tabla RCD con los nombres de un ciudadano y el
     * estado indicado.
     *
     * @param rcd objeto registro civil de defunción.
     * @param estados estado del documento del fallecido.
     * @return registro.
     */
    public Rcd buscarNAFSRCD(Rcd rcd, String estados) {
        Rcd registro = null;
        List<String> listaEstados = Arrays.asList(estados.toUpperCase().split(","));

        JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);

        List<Rcd> registros = dao.findQuery("Rcd.findByNAFS",
                new String[]{"apellido1Fallecido", "particulaFallecido", "apellido2Fallecido", "nombre1Fallecido", "nombre2Fallecido", "codSexo", "fechaDefuncion"},
                rcd.getApellido1Fallecido(), rcd.getParticulaFallecido(), rcd.getApellido2Fallecido(),
                rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(),
                rcd.getSexo().getCodSexo(), rcd.getFechaDefuncion());

        if (registros != null && !registros.isEmpty()) {
            for (Rcd r : registros) {
                if (r.getEstadoProceso() != null && listaEstados.contains(r.getEstadoProceso().getCodEstados().trim().toUpperCase())) {
                    registro = r;
                    break;
                }
            }
        }

        return registro;
    }

    /**
     * Busca si existe un registro en ani con el nuip en la tabla ANI.
     *
     * @param nuip número de identificación personal.
     * @return Ani.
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
     * Valida el número de documento del denunciante
     *
     * @return Boolean ret.
     */
    public Boolean validarNumDocDen() {
        Boolean ret = Boolean.TRUE;

        if (rcdNuevo.getNumDocIdentidadDenunciante() != null && rcdNuevo.getNumDocIdentidadFallecido() != null) {
            if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadDenunciante())) {
                super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "rercd.error.igualinscritodenunciante");

                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionDenunciante");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionesExpedirDenunciante();limpiarCampoNumeroDoc();");
                ret = Boolean.FALSE;
            }
        }

        return ret;
    }

    /**
     * Valida el número de documento del denunciante
     *
     * @param descargar verdadero o falso para descargar el documento.
     * @return StreamedContent del PDF del borrador RCD.
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        try {
            LOG.log(Level.INFO, "Expedir RCD  - imprimir borrador inicio  {0}", super.getUserLogin());
            JpaGenericController<TipoEventoRCx> daoTipoEvento = new JpaGenericController<>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoRCx = daoTipoEvento.find("IN");
            List<NotaRCTemp> notasRC = new ArrayList<>();
            List<Notas> notas = null;
            NotaRCTemp notaRC;
            String notasString;

            rcdNuevo.setTipoEventoRCx(tipoEventoRCx);
            rcdNuevo.setEstadoProceso(estadosFacade.find(ESTADO_GRABADO));

            Map<String, Object> parameters;
            LOG.log(Level.INFO, "Expedir RCD  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
            parameters = generarReporteRCD(true);
            parameters.put("MpioOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getMpioDescripcion() != null)
                    ? rcdNuevo.getCodOficinaRCD().getMpioDescripcion() : "");
            parameters.put("tipoEventoRCx", "Inscripción");
            if (rcdNuevo.getNotas() != null) {
                notas = NotaParser.stringToNotas(rcdNuevo.getNotas());
                for (Notas n : notas) {
                    notaRC = new NotaRCTemp();
                    notaRC.setIdRC(rcdNuevo.getIdRCD());
                    notaRC.setTipoRC(Rcd.class.getSimpleName().toUpperCase());
                    notaRC.setCodNota(n);
                    notaRC.setFechaRegistro(DateOperations.getFecha(n.getFechaDeRegistro(), DateOperations.DATE_FORMAT_DD_MM_YYYY));

                    if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                        String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                        String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                DateOperations.DATE_FORMAT_DDMMYYYY,
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);

                        n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                    }

                    notaRC.setDescripcionUsuario(n.getDescripcionUsuario());
                    notasRC.add(notaRC);
                }
            }

            if (notas != null) {

                Iterator<Notas> recorrer = notas.iterator();

                boolean notaRemovida = false;
                boolean notaRemovida2 = false;
                boolean notaRemovida3 = false;

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + n.getCodNota() + ",")) {
                        recorrer.remove();
                        notaRemovida = true;
                    }
                }

                recorrer = notas.iterator();
                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (notaRemovida && (EXCLUIR_NOTA_ADICIONAL.equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (EXCLUIR_NOTA_ADICIONAL.equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (EXCLUIR_NOTAS_CERTIFICADOS_2.contains("," + n.getCodNota() + ","))) {
                            recorrer.remove();
                        }
                    }

                }
            }
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);

            Map<String, String> aReemplazar = new HashMap<>();
            aReemplazar.put(rb.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(rb.getString("rercd.label.otrmotre"), "OTRO MR");
            notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);

            JpaGenericController<NotaRCTemp> daoNotaRCTemp = new JpaGenericController<>(NotaRCTemp.class);

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<>();
                params.put("tipoRC", Rcd.class.getSimpleName() != null ? Rcd.class.getSimpleName() : "");
                params.put("idRC", (rcdNuevo != null && rcdNuevo.getIdRCD() != null) ? rcdNuevo.getIdRCD() : "");
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            daoNotaRCTemp.create(notasRC);

            notasString = notasString.replace(";", "");
            parameters.put("NOTAS_STRING", notasString);
            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<>();
                params.put("tipoRC", Rcd.class.getSimpleName() != null ? Rcd.class.getSimpleName() : "");
                params.put("idRC", (rcdNuevo != null && rcdNuevo.getIdRCD() != null) ? rcdNuevo.getIdRCD() : "");
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }
            LOG.log(Level.INFO, "Reemplazo RCD  - imprimir borrador fin cargar parametros  {0}", super.getUserLogin());
            return this.getBorradorRcdBean().mostrarBorrador(rcdNuevo, parameters);
        } catch (NonexistentEntityException ex) {
            LOG.log(Level.SEVERE, "Archivo no existe", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return null;
    }

    /**
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.
     */
    public void validacionImpresion() {
        try {
            LOG.log(Level.INFO, "Expedir RCD  - actualizar registro incio 2  {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();

            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals(DECLARANTE_NATURAL) && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {

                //actualiza estado y su auditoria.
                actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));

                actualizado = this.daoRcdNuevo != null;
                contexto.addCallbackParam("actualizado", actualizado);
                //HU-86 Comienzo
                if(!getMostrarConfirmacionImprimirBorradorEdicion()){
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");                   
                }                                              
            } else {
                if(!getMostrarConfirmacionImprimirBorradorEdicion()){
                    RequestContext.getCurrentInstance().execute("mostrarBtnEdicion()");
                    contexto.addCallbackParam("actualizado", true);                    
                }else{
                contexto.addCallbackParam("actualizado", true);    
                }
                //HU-86 Fin
            }
            LOG.log(Level.INFO, "Expedir RCD  - actualizar registro fin 2  {0}", super.getUserLogin());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Actualiza el registro civil validando según el tipo de estado y realiza
     * su auditoria.
     *
     * @param estado Estado del registro
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "Expedir RCD  - actualizar registro incio 1 {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();
            boolean actualizado = false;
            String valorAnterior = rcdNuevo.getEstadoProceso().getCodEstados();
            this.rcdNuevo.setEstadoProceso(estado);

            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

            long idTabla = ID_TABLA_RCD;
            long idColumna = ID_COLUMNA_ESTADO_RCD;
            long idRCx = rcdNuevo.getIdRCD();

            daoRcdNuevo.update(rcdNuevo, new String[]{"estadoProceso"},
                    rcdNuevo.getEstadoProceso());
            auditoriaCtrl.crearAuditoria(
                    usuarioSes,
                    valorAnterior,
                    estado.getCodEstados(),
                    idTabla,
                    idColumna,
                    idRCx
            );
            contexto.addCallbackParam("actualizado", actualizado);
            LOG.log(Level.INFO, "Expedir RCD  - actualizar registro fin 1 {0}", super.getUserLogin());

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Si la opción seleccionada es NO, entonces sale al menú principal si la
     * opción es SI, entonces muestra un mensaje.
     */
    public void funcionFirmaDigital() {
        try {
            if (opcionSelecionadaFirmaDigital != null) {
                if (opcionSelecionadaFirmaDigital.equals("S")) {
                    RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();"
                            + "let modal4 = PF('dlgFirma');"
                            + "componentUtils.controlTabkey();"
                            + "modal4.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior([\"dlgFirmaAceptarButton\", \"dlgFirmaCancelarButton\"]);"
                            + "modal4.cfg.onHide = componentUtils.controlTabkey;");
                    opcionSelecionadaFirmaDigital = null;
                } else {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                    opcionSelecionadaFirmaDigital = null;
                }
            }
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Cancelar operación", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Realiza la asiganacion de paramatros del Jasper y lo muestra
     *
     * @param descargar verdadero o falso para descargar el documento.
     * @return parameters.
     */
    public Map<String, Object> generarReporteRCD(boolean descargar) {
        final String requestContextPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/");
        Map<String, Object> parameters = new HashMap<>();
        final String quienAutoriza;
        quienAutoriza = (rcdNuevo.getNombresFuncionarioAutoriza() != null) ? rcdNuevo.getNombresFuncionarioAutoriza() : "";

        //Asignación de Notas Obtenidas
        if (rcdNuevo.getNotas() != null && !rcdNuevo.getNotas().isEmpty()) {
            List<Notas> notas = NotaParser.stringToNotas(rcdNuevo.getNotas());
            Map<String, String> aReemplazar = new HashMap<>();

            if (notas != null) {

                Iterator<Notas> recorrer = notas.iterator();

                boolean notaRemovida = false;
                boolean notaRemovida2 = false;
                boolean notaRemovida3 = false;

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + n.getCodNota() + ",")) {
                        recorrer.remove();
                        notaRemovida = true;
                    }
                }

                recorrer = notas.iterator();
                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (notaRemovida && (EXCLUIR_NOTA_ADICIONAL.equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (EXCLUIR_NOTA_ADICIONAL.equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (EXCLUIR_NOTAS_CERTIFICADOS_2.contains("," + n.getCodNota() + ","))) {
                            recorrer.remove();
                        }
                    }

                }
            }

            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            aReemplazar.put(rb.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(rb.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            parameters.put("NOTAS_STRING", notasString);
            LOG.log(Level.INFO, "ExpedirRCD - NOTAS: {0} ", notasString);
            LOG.log(Level.INFO, "ExpedirRCD - Notas length: {0} ", notasString.length());
            this.setSizeNota(notasString.length());
        } else {
            parameters.put("NOTAS_STRING", "");
        }
        parameters.put("notas", rcdNuevo.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcdNuevo.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcdNuevo.getNotas()).size()));

        //Oficina 
        Oficina oficina = (Oficina) super.getFromSession("oficina");
        this.getRcdNuevo().setCodOficinaRCD(oficina);
        parameters.put("idRC", rcdNuevo.getIdRCD());
        parameters.put("codOficina", rcdNuevo.getCodOficinaRCD().getCodOficina());
        parameters.put("codOficinaP1", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getCodOficina() != null && rcdNuevo.getCodOficinaRCD().getCodOficina().length() >= 1) 
                                ? rcdNuevo.getCodOficinaRCD().getCodOficina().substring(0, 1): "");
        parameters.put("codOficinaP2", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getCodOficina() != null && rcdNuevo.getCodOficinaRCD().getCodOficina().length() >= 2) 
                                ? rcdNuevo.getCodOficinaRCD().getCodOficina().substring(1, 2): "");
        parameters.put("codOficinaP3", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getCodOficina() != null && rcdNuevo.getCodOficinaRCD().getCodOficina().length() >= 3) 
                                ? rcdNuevo.getCodOficinaRCD().getCodOficina().substring(2, 3): "");
        //Muestra País, Departamento, Ciudad y Nombre de la Oficina.
        parameters.put("NombreOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getDescripcion() != null)
                ? rcdNuevo.getCodOficinaRCD().getDescripcion(): "");
        parameters.put("tipoOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getTipoOficina() != null && rcdNuevo.getCodOficinaRCD().getTipoOficina().getTipoOficina() != null)
                ? rcdNuevo.getCodOficinaRCD().getTipoOficina().getTipoOficina(): "");
        parameters.put("PaisOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getPais() != null && rcdNuevo.getCodOficinaRCD().getPais().getDescripcion() != null)
                ? rcdNuevo.getCodOficinaRCD().getPais().getDescripcion(): "");
        parameters.put("codDptoOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getDepto() != null && rcdNuevo.getCodOficinaRCD().getDepto().getCodDepto() != null)
                ? rcdNuevo.getCodOficinaRCD().getDepto().getCodDepto().intValue(): 1);
        parameters.put("DptoOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getDepto() != null && rcdNuevo.getCodOficinaRCD().getDepto().getDescripcion() != null)
                ? rcdNuevo.getCodOficinaRCD().getDepto().getDescripcion(): "");        
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = null;
        if (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getPais() != null
                && rcdNuevo.getCodOficinaRCD().getDepto() != null && rcdNuevo.getCodOficinaRCD().getMpio() != null) {
            m = daoMpio.find("Mpio.findByLugar",
                    new String[]{"pais", "depto", "mpio"},
                    rcdNuevo.getCodOficinaRCD().getPais(),
                    rcdNuevo.getCodOficinaRCD().getDepto(),
                    rcdNuevo.getCodOficinaRCD().getMpio());
        }        
        String descmpio = m != null ? m.getDescripcion() : "";
        parameters.put("MpioOficina", descmpio);
        //Serial inscripción RCD
        parameters.put("SERIAL", rcdNuevo.getSerial() != null ? rcdNuevo.getSerial() : "");
        //Fecha de Inscripción
        parameters.put("fechaInscripcion", rcdNuevo.getFechaInscripcion() != null ? rcdNuevo.getFechaInscripcion() : new Date());
        parameters.put("annoInscripcion", DateOperations.getFechaFormateada(rcdNuevo.getFechaInscripcion(), "yyyy"));
        if (rcdNuevo.getFechaInscripcion() != null) {
            long mesInsc = Long.parseLong(DateOperations.getFechaFormateada(rcdNuevo.getFechaInscripcion(), "MM"));
            mesInsc = (mesInsc > 9) ? mesInsc : mesInsc % 10;
            parameters.put("mesInscripcion", mesInsc);
            int diaInsc = Integer.parseInt(DateOperations.getFechaFormateada(rcdNuevo.getFechaInscripcion(), "dd"));
            diaInsc = (diaInsc > 9) ? diaInsc : diaInsc % 10;
            parameters.put("diaInscripcion", String.valueOf(diaInsc));
        }
        //Datos Inscrito
        parameters.put("claseDocIdentidadFallecido",
                (rcdNuevo.getClaseDocIdentidadFallecido() != null && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null)
                ? rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() : "");
        parameters.put("numDocIdentidadFallecido", rcdNuevo.getNumDocIdentidadFallecido()!= null ?rcdNuevo.getNumDocIdentidadFallecido(): "");
        parameters.put("apellido1Fallecido", rcdNuevo.getApellido1Fallecido() != null ? rcdNuevo.getApellido1Fallecido() : "");
        //Particula Inscrito.
        Particula particula = new Particula();
        JpaGenericController<Particula> particulaDao = new JpaGenericController<>(Particula.class);
        if (rcdNuevo.getParticulaFallecido() != null && !rcdNuevo.getParticulaFallecido().equals("")) {
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcdNuevo.getParticulaFallecido()));
            parameters.put("particulaFallecido", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaFallecido", "");
        }
        parameters.put("apellido2Fallecido", rcdNuevo.getApellido2Fallecido() != null ? rcdNuevo.getApellido2Fallecido() : "");
        //Sexo Inscrito
        parameters.put("sexo",(rcdNuevo.getSexo() != null && rcdNuevo.getSexo().getDescripcion() != null) ? rcdNuevo.getSexo().getDescripcion(): "");
        parameters.put("nombre1Fallecido", rcdNuevo.getNombre1Fallecido() != null ? rcdNuevo.getNombre1Fallecido() : "");
        parameters.put("nombre2Fallecido", rcdNuevo.getNombre2Fallecido() != null ? rcdNuevo.getNombre2Fallecido() : "");
        //Fecha de Defunción
        parameters.put("fechaDefuncion", rcdNuevo.getFechaDefuncion() != null ? rcdNuevo.getFechaDefuncion() : new Date());
        parameters.put("annoDefuncion", DateOperations.getFechaFormateada(rcdNuevo.getFechaDefuncion(), "yyyy"));

        if (rcdNuevo.getFechaDefuncion() != null) {
            long mesDefunc = Long.parseLong(DateOperations.getFechaFormateada(rcdNuevo.getFechaDefuncion(), "MM"));
            mesDefunc = (mesDefunc > 9) ? mesDefunc : mesDefunc % 10;
            parameters.put("mesDefuncion", mesDefunc);
            int diaDefunc = Integer.parseInt(DateOperations.getFechaFormateada(rcdNuevo.getFechaDefuncion(), "dd"));
            diaDefunc = (diaDefunc > 9) ? diaDefunc : diaDefunc % 10;
            parameters.put("diaDefuncion", String.valueOf(diaDefunc));
        }
        if (rcdNuevo.getHoraDefuncion() != null) {
            long minuto = new Long(rcdNuevo.getHoraDefuncion().getMinutes());
            long hora = new Long(rcdNuevo.getHoraDefuncion().getHours());
            parameters.put("horaDefuncion", hora);
            parameters.put("minutosDefuncion", minuto); //PASAR MINUTOS
        }

        //Datos de la Defunción
        parameters.put("paisDefuncion", rcdNuevo.getPaisDefuncion() != null ? rcdNuevo.getPaisDefuncion().getDescripcion() : "");
        parameters.put("codDptoDefuncion", rcdNuevo.getDeptoDefuncion() != null ? rcdNuevo.getDeptoDefuncion().getCodDepto().intValue() : 0);
        parameters.put("deptoDefuncion", rcdNuevo.getDeptoDefuncion() != null ? rcdNuevo.getDeptoDefuncion().getDescripcion() : "");
        parameters.put("mpioDefuncion", rcdNuevo.getMpioDefuncion() != null ? rcdNuevo.getMpioDefuncion().getDescripcion() : "");
        parameters.put("codCorreg", rcdNuevo.getCorregDefuncion() != null ? rcdNuevo.getCorregDefuncion().getCodCorreg() : 0);
        parameters.put("corregDefuncion", rcdNuevo.getCorregDefuncion() != null ? rcdNuevo.getCorregDefuncion().getDescripcion() : "");
        parameters.put("docAntecedente", rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() != null ? rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() : "");
        parameters.put("docAntecedente",(rcdNuevo.getDocAntecedente() != null && rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() != null) 
        ? rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente(): "");    
        parameters.put("nombresInspector", rcdNuevo.getNombresInspector() != null ? rcdNuevo.getNombresInspector() : "");
        parameters.put("numCertificadoDefuncion", rcdNuevo.getNumCertificadoDefuncion() != null ? rcdNuevo.getNumCertificadoDefuncion() : "");
        parameters.put("juzgado", rcdNuevo.getJuzgado() != null ? rcdNuevo.getJuzgado() : "");
        parameters.put("fechaSentencia", rcdNuevo.getFechaSentencia() != null ? rcdNuevo.getFechaSentencia() : new Date());
        parameters.put("annoSentencia", rcdNuevo.getFechaSentencia() != null ? DateOperations.getFechaFormateada(rcdNuevo.getFechaSentencia(), "yyyy") : "");
        if (rcdNuevo.getFechaSentencia() != null) {
            long mesSent = Long.parseLong(DateOperations.getFechaFormateada(rcdNuevo.getFechaSentencia(), "MM"));
            mesSent = (mesSent > 9) ? mesSent : mesSent % 10;
            parameters.put("mesSentencia", mesSent);
            int diaSent = Integer.parseInt(DateOperations.getFechaFormateada(rcdNuevo.getFechaSentencia(), "dd"));
            diaSent = (diaSent > 9) ? diaSent : diaSent % 10;
            parameters.put("diaSentencia", String.valueOf(diaSent));
        }
        //Funcionario 
        parameters.put("nombresFuncionario", rcdNuevo.getNombresFuncionario() != null ? rcdNuevo.getNombresFuncionario() : "");
        parameters.put("cargoFuncionario", rcdNuevo.getCargoFuncionario() != null ? rcdNuevo.getCargoFuncionario() : "");
        parameters.put("cargoInspector", rcdNuevo.getCargoInspector() != null ? rcdNuevo.getCargoInspector() : "");
        parameters.put("tipoDeclarante", rcdNuevo.getTipoDeclarante() != null ? rcdNuevo.getTipoDeclarante() : "");
        parameters.put("tipoDeclaranteJuridico", rcdNuevo.getTipoDeclaranteJuridico() != null ? rcdNuevo.getTipoDeclaranteJuridico().getDescripcion() : null);
        //Denunciante 
        parameters.put("claseDocIdentidadDenunciante", rcdNuevo.getClaseDocIdentidadDenunciante() != null ? rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc() : null);
        parameters.put("numDocIdentidadDenunciante", rcdNuevo.getNumDocIdentidadDenunciante() != null ? rcdNuevo.getNumDocIdentidadDenunciante() : "");
        parameters.put("apellido1Denunciante", rcdNuevo.getApellido1Denunciante() != null ? rcdNuevo.getApellido1Denunciante() : "");
        //Particula Denunciante 
        if (rcdNuevo.getParticulaDenunciante() != null && !rcdNuevo.getParticulaDenunciante().equals("")) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcdNuevo.getParticulaDenunciante()));
            parameters.put("particulaDenunciante", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaDenunciante", "");
        }
        parameters.put("apellido2Denunciante", rcdNuevo.getApellido2Denunciante() != null ? rcdNuevo.getApellido2Denunciante() : "");
        parameters.put("nombre1Denunciante", rcdNuevo.getNombre1Denunciante() != null ? rcdNuevo.getNombre1Denunciante() : "");
        parameters.put("nombre2Denunciante", rcdNuevo.getNombre2Denunciante() != null ? rcdNuevo.getNombre2Denunciante() : "");
        //Testigo Uno
        parameters.put("numDocIdentidadTestigo1", rcdNuevo.getNumDocIdentidadTestigo1() != null ? rcdNuevo.getNumDocIdentidadTestigo1() : "");
        parameters.put("claseDocIdentidadTestigo1", rcdNuevo.getClaseDocIdentidadTestigo1() != null ? rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
        parameters.put("apellido1Testigo1", rcdNuevo.getApellido1Testigo1() != null ? rcdNuevo.getApellido1Testigo1() : "");
        //Particula Testigo 1
        if (rcdNuevo.getParticulaTestigo1() != null) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcdNuevo.getParticulaTestigo1()));
            parameters.put("particulaTestigo1", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo1", "");
        }
        parameters.put("apellido2Testigo1", rcdNuevo.getApellido2Testigo1() != null ? rcdNuevo.getApellido2Testigo1() : "");
        parameters.put("nombre1Testigo1", rcdNuevo.getNombre1Testigo1() != null ? rcdNuevo.getNombre1Testigo1() : "");
        parameters.put("nombre2Testigo1", rcdNuevo.getNombre2Testigo1() != null ? rcdNuevo.getNombre2Testigo1() : "");
        //Testigo Dos
        parameters.put("numDocIdentidadTestigo2", rcdNuevo.getNumDocIdentidadTestigo2() != null ? rcdNuevo.getNumDocIdentidadTestigo2() : "");
        parameters.put("claseDocIdentidadTestigo2", rcdNuevo.getClaseDocIdentidadTestigo2() != null ? rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
        parameters.put("apellido1Testigo2", rcdNuevo.getApellido1Testigo2() != null ? rcdNuevo.getApellido1Testigo2() : "");
        //Particula Testigo 2
        if (rcdNuevo.getParticulaTestigo2() != null) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcdNuevo.getParticulaTestigo2()));
            parameters.put("particulaTestigo2", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo2", "");
        }
        parameters.put("apellido2Testigo2", rcdNuevo.getApellido2Testigo2() != null ? rcdNuevo.getApellido2Testigo2() : "");
        parameters.put("nombre1Testigo2", rcdNuevo.getNombre1Testigo2() != null ? rcdNuevo.getNombre1Testigo2() : "");
        parameters.put("nombre2Testigo2", rcdNuevo.getNombre2Testigo2() != null ? rcdNuevo.getNombre2Testigo2() : "");
        //Funcionario que Autoriza
        parameters.put("QUIEN_AUTORIZA", quienAutoriza);
        parameters.put("nombresFuncionarioAutoriza", rcdNuevo.getNombresFuncionarioAutoriza() != null ? rcdNuevo.getNombresFuncionarioAutoriza() : "");
        //Tipo de Evento 
        String tipoEvento = TIPO_EVENTO_INSCRIPCION;
        parameters.put("tipoEventoRCx", tipoEvento != null ? tipoEvento : "");
        parameters.put("estadoProceso", rcdNuevo.getEstadoProceso() != null ? rcdNuevo.getEstadoProceso().getDescripcion() : "");
        parameters.put("fechaDefuncionINV", rcdNuevo.getFechaDefuncionINV() != null ? rcdNuevo.getFechaDefuncionINV() : "");
        parameters.put("fechaInscripcionINV", rcdNuevo.getFechaInscripcionINV() != null ? rcdNuevo.getFechaInscripcionINV() : "");
        parameters.put("fechaSentenciaINV", rcdNuevo.getFechaSentenciaINV() != null ? rcdNuevo.getFechaSentenciaINV() : "");
        //Crea carpeta si no existe donde se almacenara el archivo Preview. 
        File folder = new File(requestContextPath, "preview");
        String outPathPdf = folder.getAbsolutePath();
        //Valida cuando es descarga o solo carga de parametros
        if (descargar) {
            return parameters;
        }
        //Creando ruta para los pdf de previsualizacion
        if (folder.exists() == false) {
            folder.mkdir();
        }
        String reportName = "BorradorRCD_Preview.jasper";
        String outNameFile = "BorradorRCD_Preview" + String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000));
        LOG.log(Level.INFO, "ExpedirRCd - {0} - Generaci\u00f3n Borrador - Generar - Inicia.", super.getUserLogin());
        GenericPrinterManger.generatePDF(parameters, requestContextPath, outPathPdf, reportName, outNameFile, false);
        LOG.log(Level.INFO, "ExpedirRCd - {0} - Generaci\u00f3n Borrador - Generar - Fin.", super.getUserLogin());
        this.linkReportePDF = "rpt/preview/".concat(outNameFile).concat(".pdf");
        setLinkReportePDF(linkReportePDF);
        return parameters;
    }

    /**
     * Listener cuando cambia el valor para número Documento del inscrito.
     *
     * @param e Evento de cambio de valor del documento.
     */
    public void numeroDocFallecidoValueChange(ValueChangeEvent e) {
        numeroAntiguo = (String) e.getOldValue();
        if (this.getRcdNuevo() != null) {
            this.getRcdNuevo().setNumDocIdentidadFallecido((String) e.getNewValue());
            continuarPestanaDatosDefuncion = false;
            limpiarCampos();
        }
        this.validarImplicadosRCD(IMPLICADO_EL_INSCRITO);

        if (rcdNuevo.getApellido1Fallecido() != null && rcdNuevo.getNombre1Fallecido() != null) {
            actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                    rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_INSCRITO);
            RequestContext.getCurrentInstance().update("formularioRCX:datosInscritoPanelGrid");
        }

    }

    /**
     * Listener que valida el tipo de documento del denunciante.
     *
     * @param e Evento de cambio de valor del documento.
     */
    public void numeroDocDenuncianteValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            this.getRcdNuevo().setNumDocIdentidadDenunciante((String) e.getNewValue());
            continuarPestanaDatosDefuncion = false;
        }

        if (this.validarNumDocDen() == true) {
            this.validarImplicadosRCD(IMPLICADO_EL_DENUNCIANTE);
        }
        if (rcdNuevo.getApellido1Denunciante() != null && rcdNuevo.getNombre1Denunciante() != null) {
            actualizarVista(rcdNuevo.getNumDocIdentidadDenunciante(), rcdNuevo.getNombre1Denunciante(), rcdNuevo.getNombre2Denunciante(), rcdNuevo.getApellido1Denunciante(),
                    rcdNuevo.getApellido2Denunciante(), rcdNuevo.getParticulaDenunciante(), "", IMPLICADO_EL_DENUNCIANTE);
        }
    }
    
     /**
     * Listener de la particula del Inscrito cuando su valor es modificado.
     *
     * @param e Evento de cambio de valor.
     */
    public void particulaElInscritoValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaFallecido((String) e.getNewValue());
        }
    }   

    /**
     * Listener que valida el tipo de documento del denunciante.
     *
     * @param context.
     * @param component.
     * @param value.
     */
    public void validateNumeroDocDenunciante(FacesContext context, UIComponent component, Object value) {
        String numeroDocumento = (String) value;
        if (numeroDocumento != null && numeroDocumento.equals(rcdNuevo.getNumDocIdentidadFallecido())) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.archivo.no.leido"), null));
        }
    }

    /**
     * Método que retorna la fecha actual en el formato estandar para SRCW.
     *
     * @return String con información del inscrito.
     */
    public String getFechaFormateada() {
        if(!this.getMostrarConfirmacionImprimirBorradorEdicion()){
           String fechaString = null;
           String fechaAntigua = getRcdNuevo().getFechaInscripcion().toString(); 
            if (fechaAntigua != null) {
                if (fechaAntigua.length() == 10) {
                    String dia = fechaAntigua.substring(8, 10);
                    String mes = fechaAntigua.substring(5, 7);
                    String año = fechaAntigua.substring(0, 4);
                    fechaString = dia + "/" + mes + "/" + año;
                }
            } else {
                fechaString = null;
            }
            RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:panelOficinaExpedir"));
            return fechaString;
        }else{
        formatterOficina = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return formatterOficina.format(LocalDateTime.now());
        }
    }   

    /**
     * Método que realiza las consultas de las particulas.
     *
     * @return lista Particula.
     * @throws Exception
     */
    public List<Particula> consultarParticulas() throws Exception {
        try {
            ParticulaDAO particulaDAO = new ParticulaDAO();
            return particulaDAO.buscarParticulas();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            throw new Exception(ex);
        }
    }

    /**
     * Método que obtiene el listado de particulas.
     *
     * @return lista Particula.
     */
    public List<Particula> getListadoParticulasDef() {
        try {
            if (getConsultarParticulas() == null) {
                setConsultarParticulas(consultarParticulas());
            }

            return getConsultarParticulas();

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
            return null;
        }
    }

    /**
     * Listener cuando cambia el valor para documento del contratante
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void docInscritoValueChange(ValueChangeEvent e) {
        continuarPestanaDatosDefuncion = false;

        if (e.getNewValue() instanceof ClaseDoc) {
            this.rcdNuevo.setNumDocIdentidadFallecido(null);
            this.rcdNuevo.setApellido1Fallecido(null);
            this.rcdNuevo.setApellido2Fallecido(null);
            this.rcdNuevo.setNombre1Fallecido(null);
            this.rcdNuevo.setNombre2Fallecido(null);
            this.rcdNuevo.setSexo(null);
            this.rcdNuevo.setParticulaFallecido("0");
            RequestContext.getCurrentInstance().update("formularioRCX:datosInscritoPanelGrid");

            ClaseDoc c = (ClaseDoc) e.getNewValue();

            if (c != null
                    && c.getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                super.numDocInscritoEditable = Boolean.TRUE;
            } else {
                super.numDocInscritoEditable = Boolean.FALSE;
            }

            if (c != null
                    && c.getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                soloNumeroDocumentoIdentidad = Boolean.TRUE;
            }

            if (c != null
                    && (c.getClaseDoc().trim().equalsIgnoreCase(DOCUMENTO_EXTRANJERO)
                    || c.getClaseDoc().trim().equalsIgnoreCase(CEDULA_EXTRANJERA)
                    || c.getClaseDoc().trim().equalsIgnoreCase(PASAPORTE))) {
                soloNumeroDocumentoIdentidad = Boolean.FALSE;
            } else {
                soloNumeroDocumentoIdentidad = Boolean.TRUE;
            }    
        }
    }  

    /**
     * Listener cuando cambia el valor para tipo declarante.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void mostrarNaturalJuridico(ValueChangeEvent e) {
            if (e.getNewValue() == null) {
                this.denuncianteJuridico = false;
                this.denuncianteNatural = false;
                this.rcdNuevo.setTipoDeclaranteJuridico(null);
                this.resetDeclaranteNatural();
                
                //Muestra Campos Normal corresponde llenado Tipo de Documento Seleccione
                this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
            }else if(e.getNewValue().toString().equals(DECLARANTE_NATURAL) && rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(TESTIGOS)){
                this.denuncianteJuridico = false;
                this.denuncianteNatural = true;
                this.tipoDeclaranteValueChange(e);
                this.resetDeclaranteNatural();
                this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;                
            }else if (e.getNewValue().toString().equals(DECLARANTE_NATURAL)) {
                denuncianteJuridico = false;
                denuncianteNatural = true;
                this.tipoDeclaranteValueChange(e);

            } else {
                this.denuncianteJuridico = true;
                this.denuncianteNatural = false;
                this.tipoDeclaranteValueChange(e);
                this.resetDeclaranteNatural();
                this.habilitaDeshabilitaListaClaseDocumentoTestigos = true;
                deshabilitaCamposTestigoUno = true;
                deshabilitaCamposTestigoDos = true;
            }
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCX:datosDenunciantePanelGrid",
                    "formularioRCX:datosDenuncianteJuridico",
                    "formularioRCX:datosDenuncianteNatural"));
            
        if (rcdNuevo.getDocAntecedente() != null && e.getNewValue() != null) {
            if (!rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(TESTIGOS) || e.getNewValue().toString().equals(DECLARANTE_JURIDICO)) {

                inicializaListaSinTestigo();
                this.habilitaDeshabilitaListaClaseDocumentoTestigos = true;
                deshabilitaCamposTestigoUno = true;
                deshabilitaCamposTestigoDos = true;
            } else {
                this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
                deshabilitaCamposTestigoUno = false;
                deshabilitaCamposTestigoDos = false;
            }
        }
    }
    
    /**
     * Método para cargar el tipo de documento del testigo uno y buscarlo en
     * ANI.
     *
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoTestigoUno(ValueChangeEvent e) {
        setClaseDocumentoTestigo((ClaseDoc) e.getNewValue());
        this.rcdNuevo.setClaseDocIdentidadTestigo1((ClaseDoc) e.getNewValue());
        ClaseDoc c = (ClaseDoc) e.getNewValue();
        if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                deshabilitaCamposTestigoUno = true;
                setClaseDocumentoTestigo((ClaseDoc) e.getOldValue());
                RequestContext.getCurrentInstance().update("formularioRCX:idMensajeTestigosUno");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionesTestigoUno();");
        } else {
        deshabilitaCamposTestigoUno = false;
        resetTestigoUno();
        }
        if (this.rcdNuevo.getClaseDocIdentidadTestigo1() != null) {
            if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                soloNumeroDocumentoIdentidad = Boolean.TRUE;
                RequestContext.getCurrentInstance().update("formularioRCX:numeroDocTestigoUnoRCDNuevo");
            } else {
                soloNumeroDocumentoIdentidad = Boolean.FALSE;
            }
        }
    }

    /**
     * Método para cargar el tipo de documento del testigo dos y buscarlo en
     * ANI.
     *
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoTestigoDos(ValueChangeEvent e) {
        setClaseDocumentoTestigo((ClaseDoc) e.getNewValue());
        this.rcdNuevo.setClaseDocIdentidadTestigo2((ClaseDoc) e.getNewValue());
        ClaseDoc c = (ClaseDoc) e.getNewValue();
        if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_TESTIGO)) {
            deshabilitaCamposTestigoDos = true;
            setClaseDocumentoTestigo((ClaseDoc) e.getOldValue());
            RequestContext.getCurrentInstance().update("formularioRCX:idMensajeTestigosDos");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionesTestigoDos();");
        } else {
            deshabilitaCamposTestigoDos = false;
            resetTestigoDos();
        }
        if (this.rcdNuevo.getClaseDocIdentidadTestigo2() != null) {
            if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                soloNumeroDocumentoIdentidad = Boolean.TRUE;
                RequestContext.getCurrentInstance().update("formularioRCX:numeroDocTestigoDosRCDNuevo");
            } else {
                soloNumeroDocumentoIdentidad = Boolean.FALSE;
            }
        }
    }

    /**
     * Listener para cargar el tipo de documento del daclarante y buscarlo en
     * ANI.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void cargarTipoDocumentoDeclarante(ValueChangeEvent e) {
        this.rcdNuevo.setClaseDocIdentidadDenunciante((ClaseDoc) e.getNewValue());
        ClaseDoc c = (ClaseDoc) e.getNewValue();
            this.rcdNuevo.setNumDocIdentidadDenunciante(null);
            this.rcdNuevo.setApellido1Denunciante(null);
            this.rcdNuevo.setApellido2Denunciante(null);
            this.rcdNuevo.setNombre1Denunciante(null);
            this.rcdNuevo.setNombre2Denunciante(null);
            this.rcdNuevo.setParticulaDenunciante("0");           
        if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {         
            super.soloNumeroDocumentoIdentidad = Boolean.TRUE;
        } else {
            this.rcdNuevo.setNumDocIdentidadDenunciante(null);
            super.soloNumeroDocumentoIdentidad = Boolean.FALSE;
        }
    }

    /**
     * Valida si entre los tipos de notas seleccionadas se ha seleccionado el
     * libro de varios en cuyo caso cambia el estado de las variables.
     */
    public void validarVistaLibroVarios() {
        activaLibroVarios = false;

        //Quitar la nota de libro de varios
        for (NotasDTO n : listadoNotasDTO) {
            if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)
                    && n.isSeleccionado()) {
                activaLibroVarios = true;
                break;
            }
        }
        if (estaEdicionSeriales) {
            this.numeroPestanias = activaLibroVarios ? 9 : 8;
        } else {
            if (banderaDocPres) {
                this.numeroPestanias = activaLibroVarios ? 9 : 8;
            } else {
                this.numeroPestanias = activaLibroVarios ? 8 : 7;
            }
        }
        
        RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
    }

    /**
     * Listener cuando cambia el valor para documento Antecedente.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void docAntecedenteValueChange(ValueChangeEvent e) {
        try {
            TipoDocAntecedente newTipoDocAntecedente = (TipoDocAntecedente) e.getNewValue();
            List<String> tipoEventosParam = new ArrayList<>();
            tipoEventosParam.add(TIPO_EVENTO_INSCRIPCION);

            Map<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("tipoEventosRCx", tipoEventosParam);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            tipoDocumentosParam.put("tipoRC", "RCD");
            List<String> codTipoDocAntecedenteParam = new ArrayList<>();
            codTipoDocAntecedenteParam.add(newTipoDocAntecedente.getCodTipoDocAntecedente());
            tipoDocumentosParam.put("codTipoDocAntecedente", codTipoDocAntecedenteParam);
            super.notasForCorreccion = this.notaFacade.findEntity("Notas.findByIdDocAntecedentesRCEvento", tipoDocumentosParam);
            if (super.notasNuevasList != null) {
                super.notasNuevasList.clear();
            }
            if (super.listadoNotasDTO != null) {
                super.listadoNotasDTO.clear();
            }
            NotasDTO a = new NotasDTO();
            if (listadoNotasDTO == null || listadoNotasDTO.size() == 0) {
                listadoNotasDTO = a.getListNotasDTO(getNotasForCorreccion());
            }
            if (newTipoDocAntecedente.getCodTipoDocAntecedente().equals(ORDEN_JUDICIAL)) {
                for (NotasDTO n : listadoNotasDTO) {
                    if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                        n.getNota().setDescripcionUsuario("FOLIO");
                        n.setHabilitadoText(true);
                        if (!n.isSeleccionado()) {
                            n.setSeleccionado(false);
                        }

                        break;
                    }
                }
            }
            
            if (newTipoDocAntecedente.getCodTipoDocAntecedente() != null && rcdNuevo.getTipoDeclarante() != null) {
                if (!newTipoDocAntecedente.getCodTipoDocAntecedente().toString().equals(TESTIGOS) || rcdNuevo.getTipoDeclarante().toString().equals(DECLARANTE_JURIDICO)) {

                    inicializaListaSinTestigo();
                    this.habilitaDeshabilitaListaClaseDocumentoTestigos = true;
                    deshabilitaCamposTestigoUno = true;
                    deshabilitaCamposTestigoDos = true;
                } else {
                    this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
                    deshabilitaCamposTestigoUno = false;
                    deshabilitaCamposTestigoDos = false;
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener para validar que la fecha de defunción no se mayor a la fecha
     * del documento.
     */
    public void fechaDocAntValueChange() {
        Date fecha = new Date();
        if (rcdNuevo.getFechaSentencia().after(fecha)) {
            super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "fecha.mayoractual");

            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionDocPesentado");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionesExpedirDocPresentado();limpiarCampoFechaSentencia();");
        }
    }

    /**
     * Listener para cargar el tipo de documento del testigo1 y buscarlo en ANI.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void cargarTipoDocumentoTestigo1(ValueChangeEvent e) {
        this.rcdNuevo.setClaseDocIdentidadTestigo1((ClaseDoc) e.getNewValue());
    }

    /**
     * Listener cuando cambia el valor para número Documento del Testigo1.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void numeroTestigoUnoValueChange(ValueChangeEvent e) {
        this.getRcdNuevo().setNumDocIdentidadTestigo1((String) e.getNewValue());
        String numDoc = String.valueOf(rcdNuevo.getNumDocIdentidadTestigo1());

        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_EL_TESTIGO)) {
                if (!validateTestigoUno() && TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc())) {
                    deshabilitaNumeroTestigoUno = true;
                }
            }
        }
        if (!numDoc.matches("\\d+")) {
            deshabilitaNumeroTestigoUno = true;
        }
        actualizarVista(rcdNuevo.getNumDocIdentidadTestigo1(), rcdNuevo.getNombre1Testigo1(), rcdNuevo.getNombre2Testigo1(), rcdNuevo.getApellido1Testigo1(), 
                rcdNuevo.getApellido2Testigo1(), rcdNuevo.getParticulaTestigo1(), "", IMPLICADO_EL_TESTIGO);
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoUno");
    }

    /**
     * Listener cuando cambia el valor para número Documento del Testigo2.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void numeroTestigoDosValueChange(ValueChangeEvent e) {
        this.getRcdNuevo().setNumDocIdentidadTestigo2((String) e.getNewValue());
        String numDoc = String.valueOf(rcdNuevo.getNumDocIdentidadTestigo2());
        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_EL_TESTIGO2)) {
                if (!validateTestigoDos() && TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc())) {
                    deshabilitaNumeroTestigoDos = true;
                }
            }
        }
        if (!numDoc.matches("\\d+")) {
            deshabilitaNumeroTestigoDos = true;
        }
        if (rcdNuevo.getApellido1Testigo1() != null && rcdNuevo.getNombre1Testigo1() != null) {
            actualizarVista(rcdNuevo.getNumDocIdentidadTestigo2(), rcdNuevo.getNombre1Testigo2(), rcdNuevo.getNombre2Testigo2(), rcdNuevo.getApellido1Testigo2(),
                    rcdNuevo.getApellido2Testigo2(), rcdNuevo.getParticulaTestigo2(), "", IMPLICADO_EL_TESTIGO2);
            RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoDos");
        }
    }

    /**
     * Método que valida el testigo1.
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario.
     */
    private Boolean validateTestigoUno() {
        String implicado = PropertyGetter.getConfigProperty("TESTIGO_1");
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (super.rcdNuevo != null && super.rcdNuevo.getClaseDocIdentidadTestigo1() != null
                    && super.rcdNuevo.getNumDocIdentidadTestigo1() != null) {
                if (TIPO_DOCUMENTO_CEDULA.equals(getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc())) {
                    if (super.rcdNuevo.getNombre1Testigo1() != null
                            && !super.rcdNuevo.getNumDocIdentidadTestigo1().matches("\\d+")
                            && (!super.rcdNuevo.getNumDocIdentidadTestigo1().equals(""))) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "alert.rcd.numeroDoc.numerico", implicado);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoUno");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionNoEncontradoTestigoUno();");
                        rcdNuevo.setNumDocIdentidadTestigo1(null);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc(), super.rcdNuevo.getNumDocIdentidadTestigo1())) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", super.rcdNuevo.getNumDocIdentidadTestigo1(),
                                super.getRcdNuevo().getClaseDocIdentidadTestigo1().getDescripcion());
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoUno");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionNoEncontradoTestigoUno();");
                        rcdNuevo.setNumDocIdentidadTestigo1(null);
                        ret = Boolean.FALSE;
                    } else {
                        if (!rcdNuevo.getNumDocIdentidadTestigo1().equals("")) {
                            Map<String, Object> map = new HashMap<>();
                            map.put("aNINuip", Long.parseLong(super.rcdNuevo.getNumDocIdentidadTestigo1()));
                            Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                            if (ani != null) {
                                if (estadosValidosDocumentoDenunciante.containsKey(ani.getVIGId())) {
                                    super.rcdNuevo.setNumDocIdentidadTestigo1(String.valueOf(ani.getANINuip()));
                                    super.rcdNuevo.setApellido1Testigo1(ani.getANIApellido1());
                                    super.rcdNuevo.setApellido2Testigo1(ani.getANIApellido2());
                                    if (ani.getPARId() != null) {
                                        if (ani.getPARId() != 0) {
                                            ANIGenericController<Particula> daoPart = new ANIGenericController<>(Particula.class);
                                            Particula p = daoPart.find("Particula.findByPARId",
                                                    new String[]{"pARId"},
                                                    ani.getPARId());
                                            super.rcdNuevo.setParticulaTestigo1(p.getPARId().toString());
                                        } else {
                                            super.rcdNuevo.setParticulaTestigo1("0");
                                        }
                                    }
                                    super.rcdNuevo.setNombre1Testigo1(ani.getANINombre1());
                                    super.rcdNuevo.setNombre2Testigo1(ani.getANINombre2());
                                    super.rcdNuevo.setNombre2Testigo1(ani.getANINombre2());
                                } else {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "exprcn.val.error.testigo.estinvalido", 1, rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo1(), vigencia.getVIGDescr(), " uno válido para el proceso");
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoUno");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionNoEncontradoTestigoUno();");
                                    rcdNuevo.setNumDocIdentidadTestigo1(null);
                                    ret = Boolean.FALSE;
                                }
                            } else {
                                deshabilitaNumeroTestigoUno = false;
                                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "rercd.error.noexistet1", rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo1());
                                RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoUno");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionNoEncontradoTestigoUno();");
                                rcdNuevo.setNumDocIdentidadTestigo1(null);
                                ret = Boolean.FALSE;
                            }
                        }
                    }
                }
            } else {
                ret = Boolean.FALSE;
                actualizarVista(rcdNuevo.getNumDocIdentidadTestigo1(), rcdNuevo.getNombre1Testigo1(), rcdNuevo.getNombre2Testigo1(), rcdNuevo.getApellido1Testigo1(),
                    rcdNuevo.getApellido2Testigo1(), rcdNuevo.getParticulaTestigo1(), "", IMPLICADO_EL_TESTIGO);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return ret;
    }

    /**
     * Realiza las validaciones relacionadas con el Testigo Dos.
     *
     * @return Boolean bandera del resultado de la validación.
     */
   private Boolean validateTestigoDos() {
        String implicado = PropertyGetter.getConfigProperty("TESTIGO_2");
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (super.rcdNuevo != null && super.rcdNuevo.getClaseDocIdentidadTestigo2() != null
                    && super.rcdNuevo.getNumDocIdentidadTestigo2() != null) {
                if (TIPO_DOCUMENTO_CEDULA.equals(getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc())) {
                    if (super.rcdNuevo.getNombre1Testigo2() != null
                            && !super.rcdNuevo.getNumDocIdentidadTestigo2().matches("\\d+")
                            && (!super.rcdNuevo.getNumDocIdentidadTestigo2().equals(""))) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "alert.rcd.numeroDoc.numerico", implicado);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoDos");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionNoEncontradoTestigoDos();");
                        super.getRcdNuevo().setNumDocIdentidadTestigo2(null);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc(), super.rcdNuevo.getNumDocIdentidadTestigo2())) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", super.rcdNuevo.getNumDocIdentidadTestigo2(),
                                super.getRcdNuevo().getClaseDocIdentidadTestigo2().getDescripcion());
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoDos");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionNoEncontradoTestigoDos();");
                        super.getRcdNuevo().setNumDocIdentidadTestigo2(null);
                        ret = Boolean.FALSE; 
                    } else {
                        if (!rcdNuevo.getNumDocIdentidadTestigo2().equals("")) {
                            Map<String, Object> map = new HashMap<>();
                            map.put("aNINuip", Long.parseLong(super.rcdNuevo.getNumDocIdentidadTestigo2()));
                            Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                            if (ani != null) {
                                if (estadosValidosDocumentoDenunciante.containsKey(ani.getVIGId())) {
                                    super.rcdNuevo.setNumDocIdentidadTestigo2(String.valueOf(ani.getANINuip()));
                                    super.rcdNuevo.setApellido1Testigo2(ani.getANIApellido1());
                                    super.rcdNuevo.setApellido2Testigo2(ani.getANIApellido2());
                                    if (ani.getPARId() != null) {
                                        if (ani.getPARId() != 0) {
                                            ANIGenericController<Particula> daoPart = new ANIGenericController<>(Particula.class);
                                            Particula p = daoPart.find("Particula.findByPARId",
                                                    new String[]{"pARId"},
                                                    ani.getPARId());
                                            super.rcdNuevo.setParticulaTestigo2(p.getPARId().toString());
                                        } else {
                                            super.rcdNuevo.setParticulaTestigo2(null);
                                        }
                                    }
                                    super.rcdNuevo.setNombre1Testigo2(ani.getANINombre1());
                                    super.rcdNuevo.setNombre2Testigo2(ani.getANINombre2());
                                    super.rcdNuevo.setNombre2Testigo2(ani.getANINombre2());
                                } else {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "exprcn.val.error.testigo.estinvalido", 2, rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo2(), vigencia.getVIGDescr(), " uno válido para el proceso");
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoDos");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionNoEncontradoTestigoDos();");
                                    super.getRcdNuevo().setNumDocIdentidadTestigo2(null);
                                    ret = Boolean.FALSE;
                                }
                            } else {
                                deshabilitaNumeroTestigoDos = false;
                                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "rercd.error.noexistet2", rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo2());
                                RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontradoTestigoDos");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionNoEncontradoTestigoDos();");
                                super.getRcdNuevo().setNumDocIdentidadTestigo2(null);
                                ret = Boolean.FALSE;
                            }
                        }
                    }
                }
            } else {
                ret = Boolean.FALSE;
                actualizarVista(rcdNuevo.getNumDocIdentidadTestigo2(), rcdNuevo.getNombre1Testigo2(), rcdNuevo.getNombre2Testigo2(), rcdNuevo.getApellido1Testigo2(),
                    rcdNuevo.getApellido2Testigo2(), rcdNuevo.getParticulaTestigo2(), "", IMPLICADO_EL_TESTIGO2);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return ret;
    }
    
   /**
     * Método para validar la fecha de defunción.
     * @throws java.text.ParseException
     */ 
   public void fechaDefValueChange() throws ParseException {
        Date fechaDefuncion = (Date) rcdNuevo.getFechaDefuncion();
        DateFormat formatoHora = new SimpleDateFormat("HH:mm:ss");
        Date fecha = new Date();

        boolean  alerta = false;
        if (rcdNuevo.getFechaDefuncion() != null) {
            LocalDate fechaDefuncionDate = fechaDefuncion.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String fechaActual = formatoHora.format(fecha);
            Date horaActual = formatoHora.parse(fechaActual);

            if (fechaDefuncionDate.equals(fechaDate)) {
                if (rcdNuevo.getHoraDefuncion() != null) {
                    if (rcdNuevo.getHoraDefuncion().after(DateOperations.getFechaFormateada("HH:mm", horaActual))) {
                        alerta = true;
                        rcdNuevo.setHoraDefuncion(null);
                    }
                }
            }
            if (fechaDefuncionDate.isAfter(fechaDate)) {
                alerta = true;
                rcdNuevo.setFechaDefuncion(null);
            }
        }
        if (alerta) {
            super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "exprcn.error.horadefuncioninvalida");
            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionFechaDef");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionesExpedirFechaDef()");
        }
    }
  
    /**
     * Hu-78
     * Metodo que consulta por NAF y valida un RCD para una posible doble inscripción.
     * 
     * @author Cristhian Pinillos Torres - 17/11/2023
     * 
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con los datos 
     * del registro a validar.
     * 
     * @param sesion objeto HttpSession.
     * 
     * @return True sí existe una doble inscripción.
     */
    public boolean validarDobleInscripcionNAFRcd(Rcd rcd) {
        
        contexto = RequestContext.getCurrentInstance();
        List<String> listaEstadosValidos = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO,
                SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);

        Oficina oficina = (Oficina) this.getFromSession("oficina");
        VrcdDao vrcdDao = new VrcdDao(oficina, usuarioSes.getLogin());

        /*INICIO HU-78 : Solución de error reportado en la  HU-74
        Se generan operadores ternarios para transformar los valores nulos en vacíos
        y así evitar inconvenientes con las validaciones.*/
        if (rcd.getApellido1Fallecido() == null) {
            rcd.setApellido1Fallecido("");
        }
        if (rcd.getApellido2Fallecido() == null) {
            rcd.setApellido2Fallecido("");
        }
        if (rcd.getNombre1Fallecido() == null) {
            rcd.setNombre1Fallecido("");
        }
        if (rcd.getNombre2Fallecido() == null) {
            rcd.setNombre2Fallecido("");
        }
        //FIN HU-78/:Solución de error reportado en la  HU-74
        
        //limpiar espacios antes de consultar el web service de SIRCNip  
        List<SircRCD> listaConsultaSirc = vrcdDao.buscarPorNAF(validarEspacios(rcd.getApellido1Fallecido()),
                validarEspacios(rcd.getApellido2Fallecido()), validarEspacios(rcd.getNombre1Fallecido()),
                validarEspacios(rcd.getNombre2Fallecido()), rcd.getFechaDefuncion(), rcd.getSexo().getCodSexo());

        boolean estadosInvalidos = false;

        if (listaConsultaSirc != null && !listaConsultaSirc.isEmpty()) {
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCD r : listaConsultaSirc) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado())) {
                    
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);

                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;

                    super.mensajesConfirmacion = super.getMessageFormat(
                            AbstractCtrl.MENSAJES_DEFUNCION, "val.rcd.doblenafs",
                            r.getEstado() != null ? r.getEstado().trim() : "",
                            "SIRC",
                            (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                            + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                            (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                            + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                            (s != null ? s.getDescripcion().trim() : ""),
                            r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            (oficina != null ? oficina.getDescripcion() : ""));

                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionAlertaInscrito");
                    contexto = (RequestContext.getCurrentInstance());
                    contexto.execute("modalValidacionesExpedirAlertaInscrito();");
                    return true;
                } else {
                    estadosInvalidos = true;
                }
            }
        }
        //Si no existen resultados en SIRC consulta en SrcWebo esxisten constados invalidos  
        if ((listaConsultaSirc == null || listaConsultaSirc.isEmpty()) || (estadosInvalidos == true)) {
            try {
                RcdDao rcdDao = new RcdDao();
                List<Rcd> listaConsultaSrweb = rcdDao.buscarPorNAFSrcweb(validarEspacios(rcd.getApellido1Fallecido()),
                        validarEspacios(rcd.getApellido2Fallecido()), validarEspacios(rcd.getNombre1Fallecido()),
                        validarEspacios(rcd.getNombre2Fallecido()), rcd.getFechaDefuncion(), rcd.getSexo());

                if (listaConsultaSrweb != null && !listaConsultaSrweb.isEmpty()) {
                    //Validar si el estado del registro es diferente a Interface IRG
                    for (Rcd r : listaConsultaSrweb) {
                        if ((!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO)) && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                            
                            super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_DEFUNCION, "val.rcd.doblenafs",
                                    r.getEstadoProceso() != null ? r.getEstadoProceso().getDescripcion().trim() : "",
                                    "SrcWeb",
                                    (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                                    + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                                    (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                                    + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                                    r.getSexo().getDescripcion().trim(),
                                    r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                    r.getCodOficinaRCD().getDescripcion());
                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionAlertaInscrito");
                            contexto = (RequestContext.getCurrentInstance());
                            contexto.execute("modalValidacionesExpedirAlertaInscrito();");
                            return true;
                        }
                    }
                } else {
                    estadosInvalidos = true;
                }
            } catch (Exception e) {
                super.addMessage(null, AbstractCtrl.MENSAJES_DEFUNCION,
                    "msg.error.consulta", FacesMessage.SEVERITY_ERROR, e.getMessage());
                LOG.log(Level.SEVERE, null, e);
            }
          
        }
        return false;
    }
    
    /**
     * Resetea el número de identificación del Fallecido.
     */
    public void resetNumImplicado() {
        rcdNuevo.setNumDocIdentidadFallecido(null);
    }

    /**
     * Resetea el número de identificación del Denunciante.
     */
    public void resetNumDenunciante() {
        rcdNuevo.setNumDocIdentidadDenunciante(null);
    }

    /**
     * Resetea el número de identificación del Testigo Uno.
     */
    public void resetNumTestigoUno() {
        rcdNuevo.setNumDocIdentidadTestigo1(null);
    }

    /**
     * Resetea el número de identificación del Testigo Dos.
     */
    public void resetNumTestigoDos() {
        rcdNuevo.setNumDocIdentidadTestigo2(null);
    }
    
    /**
     * Hu-78
     * Metodo que limpia los espacios seguidos de un texto de tipo String.
     * 
     * @author Cristhian Pinillos Torres - 17/11/2023
     * 
     * @param cadena objeto String para ser validado.
     * 
     * @return cadenaValida objeto String sin espacios dobles.
     */
    public String validarEspacios(String cadena) {
        String cadenaValida = cadena.replaceAll("\\s{2,}"," ").trim();
        return cadenaValida;
    }

    /**
     * Listener que valida Particula Testigo uno.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void particulaTestigo1ValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaTestigo1((String) e.getNewValue());
        }
    }

    /**
     * Listener que valida Particula Testigo dos.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void particulaTestigo2ValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaTestigo2((String) e.getNewValue());
        }
    }

    /**
     * Inicializa lista de tipo de documento del testigo en "CEDULA".
     */
    public void inicializarTestigo() {
        deshabilitaCamposTestigoUno = false;
        rcdNuevo.setClaseDocIdentidadTestigo1((ClaseDoc) getClaseDocumentoTestigo());
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoUno");
    }

    /**
     * Inicializa lista de tipo de documento del testigo en "CEDULA".
     */
    public void inicializarTestigo2() {
        deshabilitaCamposTestigoDos = false;
        rcdNuevo.setClaseDocIdentidadTestigo2((ClaseDoc) getClaseDocumentoTestigo());
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoDos");
    }

    /**
     * Listener de la particula cuando su valor es modificado
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void particulaElDenuncianteValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaDenunciante((String) e.getNewValue());
        }
    }

    /**
     * Listener para cargar el tipo de documento del testigo1 y buscarlo en ANI.
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void cargarTipoDocumentoTestigo2(ValueChangeEvent e) {
        this.rcdNuevo.setClaseDocIdentidadTestigo2((ClaseDoc) e.getNewValue());
    }

    /**
     * Valida si el tipo de documento presentado es sentecia judicial, orden
     * judicial, certificado médico o autorización judicial para activar la
     * pestaña "DOCUMENTO PRESENTADO".
     */
    public void validarVistaDocumentoPresentado() {
        activaSentenciaJudicial = false;
        activaAutorizacionJudicial = false;
        activaCertificadoMedico = false;
        activaOrdenJudicial = false;

        if (rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(SENTENCIA_JUDICIAL)) {
            activaSentenciaJudicial = true;
        } else if (rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(AUTORIZACION_JUDICIAL)) {
            activaAutorizacionJudicial = true;
        } else if (rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(CERTIFICADO_MEDICO)) {
            activaCertificadoMedico = true;
        } else if (rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(ORDEN_JUDICIAL)) {
            activaOrdenJudicial = true;
        }

        if (activaSentenciaJudicial || activaAutorizacionJudicial || activaCertificadoMedico || activaOrdenJudicial) {
            this.numeroPestanias = 8;
        } else {
            this.numeroPestanias = 7;
        }
        RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");

        // Validación para Fecha
        Calendar fechaActual = Calendar.getInstance();
        Calendar fechaDefuncion = Calendar.getInstance();
        fechaDefuncion.setTime(rcdNuevo.getFechaDefuncion());

        // Calcular la diferencia en días hábiles
        int diasHabiles = 0;
        while (fechaDefuncion.before(fechaActual)) {
            if (fechaDefuncion.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY
                    && fechaDefuncion.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                diasHabiles++;
            }
            fechaDefuncion.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Verificar si la diferencia es mayor a dos días hábiles
        if (diasHabiles > 2 && rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente().equals(CERTIFICADO_MEDICO)) {
            super.mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "exprcd.val.error.certificadomedico.fechamayor");

            RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionCertMedico");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionesExpedirCertMedico();"); 
        }
    }
    
    /**
     * Resetea la fecha del documento presentado.
     */
    public void resetFechaDocPresentado() {
        rcdNuevo.setFechaSentencia(null);
    } 
    
    /**
     * Resetea la fecha del documento presentado.
     */
    public void resetDocumentoPresentado() {
        rcdNuevo.setDocAntecedente(null);
    }  
    
    /**
     * Resetea la hora de defunción.
     */
    public void resetHoraDefuncion() {
        rcdNuevo.setHoraDefuncion(null);
    }  
    
    /**
     * Resetea la fecha de defunción.
     */
    public void resetFechaDefuncion() {
        rcdNuevo.setFechaDefuncion(null);
    }      

    /**
     * Obtiene el estado de renderización de los campos de la oficina.
     * @return renderCamposOficina retorna valor false o true.
     */
    public boolean getRenderCamposOficina() {
        return renderCamposOficina;
    }

    /**
     * Establece el estado de renderización de los campos de la oficina.
     * @param renderCamposOficina valor false o true.
     */
    public void setRenderCamposOficina(boolean renderCamposOficina) {
        this.renderCamposOficina = renderCamposOficina;
    }

    /**
     * Obtiene la descripción del antecedente.
     * @return descripcionAntecedente descripción de antecedente.
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }

    /**
     * Establece la descripción del antecedente.
     * @param descripcionAntecedente la nueva descripción del antecedente.
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }

    /** 
     * Obtiene grabar particula.
     * @return grabarParticula retorna true o false.
     */
    public boolean isGrabarParticula() {
        return grabarParticula;
    }

    /**
     * Establece si grabar particula.
     * @param grabarParticula la nueva grabación de la particula.
     */
    public void setGrabarParticula(boolean grabarParticula) {
        this.grabarParticula = grabarParticula;
    }

    /**
     * Obtiene lista de particilas.
     * @return consultarParticulas lista de particulas.
     */
    public List<Particula> getConsultarParticulas() {
        return consultarParticulas;
    }

    /**
     * Establece lista de particulas.
     * @param consultarParticulas Nueva lista de particulas.
     */
    public void setConsultarParticulas(List<Particula> consultarParticulas) {
        this.consultarParticulas = consultarParticulas;
    }

    /**
     * Objeto RCD.
     * @return daoRcdNuevo retorna objeto RCD.
     */
    public JpaGenericController<Rcd> getDaoRcdNuevo() {
        return daoRcdNuevo;
    }

    /**
     * Establece nuevo objeto RCd.
     * @param daoRcdNuevo Nuevo objeto RCD.
     */
    public void setDaoRcdNuevo(JpaGenericController<Rcd> daoRcdNuevo) {
        this.daoRcdNuevo = daoRcdNuevo;
    }

    /**
     * Obtiene documento de testigos
     * @return documentoTestigos retorna true o false.
     */
    public Boolean getDocumentoTestigos() {
        return documentoTestigos;
    }

    /**
     * Obtiene el objeto BorradorRcdBean
     * @return borradorRcdBean retorna objeto.
     */
    public BorradorRcdBean getBorradorRcdBean() {
        return borradorRcdBean;
    }

    /**
     * Estable nuevo objeto borradorRcdBean.
     * @param borradorRcdBean nuevo objeto.
     */
    public void setBorradorRcdBean(BorradorRcdBean borradorRcdBean) {
        this.borradorRcdBean = borradorRcdBean;
    }
    
     /**
     * @return requeridoCamposTestigoUno.
     */
    public boolean isRequeridoCamposTestigoUno() {
        return requeridoCamposTestigoUno;
    }
    
    /**
     * @param requeridoCamposTestigoUno.
     */
    public void setRequeridoCamposTestigoUno(boolean requeridoCamposTestigoUno) {
        this.requeridoCamposTestigoUno = requeridoCamposTestigoUno;
    }
    
     /**
     * @return requeridoCamposTestigoDos.
     */
    public boolean isRequeridoCamposTestigoDos() {
        return requeridoCamposTestigoDos;
    }
    
    /**
     * @param requeridoCamposTestigoDos.
     */
    public void setRequeridoCamposTestigoDos(boolean requeridoCamposTestigoDos) {
        this.requeridoCamposTestigoDos = requeridoCamposTestigoDos;
    }

    public static String getTESTIGOS() {
        return TESTIGOS;
    }

    public boolean isBanderaDocPres() {
        return banderaDocPres;
    }

    public void setBanderaDocPres(boolean banderaDocPres) {
        this.banderaDocPres = banderaDocPres;
    }

     /**
     * @return requeridoCamposDeclarante.
     */
    public boolean isRequeridoCamposDeclarante() {
        return requeridoCamposDeclarante;
    }
    
    /** 
     * @param requeridoCamposDeclarante.
     */
    public void setRequeridoCamposDeclarante(boolean requeridoCamposDeclarante) {
        this.requeridoCamposDeclarante = requeridoCamposDeclarante;
    }  

     /**
     * @return requeridoCamposDeclarante.
     */
    public boolean isRequeridoCamposInscrito() {
        return requeridoCamposInscrito;
    }
    
    /**
     * @param requeridoCamposDeclarante.
     */
    public void setRequeridoCamposIscrito(boolean requeridoCamposInscrito) {
        this.requeridoCamposInscrito = requeridoCamposInscrito;
    }      

    /**
     * @return numeroAntiguo.
     */
    public String getNumeroAntiguo() {
        return numeroAntiguo;
    }
}
