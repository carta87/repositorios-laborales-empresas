/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.File;
import java.io.Serializable;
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
import javax.faces.model.SelectItem;
import org.primefaces.context.RequestContext;
import co.gov.rnec.srcw.utilities.RcdParser;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import javax.faces.bean.ManagedProperty;
import org.primefaces.event.FlowEvent;
import org.primefaces.model.StreamedContent;
import co.gov.rnec.srcw.view.logistica.VCClaseDoc;
import co.gov.rnec.srcw.model.DatosFormularioNota;
import co.gov.rnec.srcw.model.FormularioBloquesPresentados;
import java.util.Objects;
import co.gov.rnec.srcw.model.FormularioEvento;
import java.text.DateFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.function.Predicate;

/**
 *
 * Controlador Faces para Reemplazo de Registro Civil de Defunción.
 *
 * <p>
 * Clase controladora que prepara datos, genera consultas, gestiona y ejecuta
 * procesos relacionados con el módulo de Reemplazo para los Registros Civiles
 * de Defunción.
 * </p>
 * <p>
 * Creado por la HU 85 </p>
 *
 * @author Maria Camila Herrera - Nitolo - 2023/10/30.
 *
 */
@ViewScoped
@ManagedBean
public class ReemplazoRCDController extends RCDAbstractController implements Serializable {

    /**
     * Bandera para indicar una nueva búsqueda o no del registro.
     */
    private static final Logger LOG = Logger.getLogger(ReemplazoRCDController.class.getName());

    /**
     * String para indicar el item.
     * Modificado para la HU-86.
     */
    protected String itemString;

	/**
     * String para indicar el tipo de Registro.
     */
    String TipoRegistro = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * String para indicar el tipo de Evento.
     */
    String TipoEvento = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");

    /**
     * String para indicar la fecha de Defunción.
     */
    private String fechaDefuncion;

    /**
     * String para indicar la fecha de Formateada.
     */
    public String FechaFormateada;

    /**
     * Execute Remote Command.
     */
    private boolean executeRemoteCommand;

    /**
     * String para indicar la instancia.
     */
    public String instancia;

    /**
     * Bandera para indicar cuando el registro es nuevo.
     */
    public boolean registroNuevo;

    /**
     * Bandera para indicar cuando el campo contiene números y letras.
     */
    public boolean numerosLetras;

    /**
     * Bandera para indicar si el registro fue grabado.
     */
    public boolean grabado = false;

    /**
     * Formato de Fecha.
     */
    protected SimpleDateFormat formatterDate = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Constructor de la clase.
     */
    public ReemplazoRCDController() {
    }

    /**
     * Bandera para indicar una nueva búsqueda o no del registro.
     */
    private boolean volverBuscarRegistro;

    /**
     * Instancia de Fachada de negocio para Rcd.
     */
    private JpaGenericController<Rcd> daoRcdNuevo;

    /**
     * Instancia de Fachada de negocio para Ani.
     */
    private JpaGenericController<Ani> aniFacade;

    /**
     * Instancia de Fachada de negocio para Estados.
     */
    private JpaGenericController<Estados> estadosFacade;

    /**
     * Instancia de Fachada de negocio para Estados válidos del documento del
     * denunciante.
     */
    private Map<Integer, String> estadosValidosDocumentoDenunciante;

    /**
     * Utilizado para mostrar pestañas al existir registro.
     */
    private boolean mostrarPestanias;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Descripción del documento antecedente.
     */
    private String descripcionAntecedente;

    /**
     * Permite activar los mensajes de pestaña busqueda cuando existe un
     * registro para reemplazo.
     */
    private boolean validacionMensajesBusqueda;

    /**
     * Formateador de la fecha.
     */
    private DateTimeFormatter formatter;

    /**
     * Lista que almacena los tipos de documento Antecedente.
     */
    private List<TipoDocAntecedente> tipoDocAntecedente;

    /**
     * Lista que almacena los motivos de Reemplazo.
     */
    private List<TipoAntecedenteNotaRCx> motivosReemplazo;

    /**
     * Lista que almacena los motivos de Reemplazo Aplicables.
     */
    private JpaGenericController<TipoAntecedenteNotaRCx> motivosReemplazoDAO;

    /**
     * Propiedad de la longitud Serial Sirc.
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

    /**
     * String que contiene la fecha de Inscripción Original.
     */
    private String fechaInscripcionOri;

    /**
     * String que almacena el Serial a Reemplazar.
     */
    private String serialAReemplazarRCD;

    /**
     * Date que almacena fecha a Reemplazar.
     */
    private Date fechaInscripcionReemplazo;

    /**
     * Lista que almacena los motivos seleccionados.
     */
    private List<Integer> motivosReemplazoSelected;

    /**
     * VCRCGeneral que almacena el control general.
     */
    private VCRCGeneral controlGeneral;

    /**
     * Bandera que identifica cuando la información proviene del objeto Sircweb.
     */
    private boolean sircwebRegistro;

    /**
     * Bandera que identifica cuando la información proviene del objeto Sirc.
     */
    private boolean sircRegistro;

    /**
     * Objeto que identifica la información proviente de Rcd.
     */
    private Rcd registroRCD = null;
    
    /**
     * String que representa al usuario.
     */
    private String usuario;

    /**
     * String que representa la oficina del usuario.
     */
    public Oficina oficinaUsuario;

    /**
     * ObjetoRRCD.
     */
    private Object objetoRRCD;
    
    /**
     * Variable que identifica cuando el registro es válido o no.
     */
    boolean valido;

    /**
     * Bandera que representa la visualización o no del panel de documento
     * antecedente y motivos.
     */
    private boolean verificacionPanelDocumentoAntecedente;
    
    /**
     * Pestaña Actual.
     */
    private String pestaniaActual;
       
    /**
     * Bandera para indicar grabación del registro.
     */
    private boolean grabarRegistro;
    
    /**
     * Pestaña Temporal.
     */
    protected String pestaniaTemporal;
    
    /**
     * Pestaña Proxima.
     */
    private String pestaniaProxima;
    
    /**
     * DaoRcd.
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * Map para los datos Formulario de las notas.
     */
    private Map<String, DatosFormularioNota> editMap;

    /**
     * ManagedBeanProperty que almacena una instancia a la clase
     * BorradorRcnBean, usada para mostrar el PDF del registro.
     */
    @ManagedProperty("#{borradorRcdBean}")
    private BorradorRcdBean borradorRcdBean;

    /**
     * Permite activar el campo de otroComentario de "otros motivos de
     * correción" cuando se selecciona el motivo específico.
     */
    private boolean otroComentario;

    /**
     * Permite activar el campo de otroMotivo de "otros motivos de correción"
     * cuando se selecciona el motivo especifico.
     */
    private boolean otroMotivo;

    /**
     * Permite activar el campo de correccionClaseDefuncion de "otros motivos de
     * correción" cuando se selecciona el motivo específico.
     */
    private boolean correccionClaseDefuncion;

    /**
     * Permite activar el campo de correccionNacionalidad de "otros motivos de
     * correción" cuando se selecciona el motivo especifico.
     */
    private boolean correccionNacionalidad;

    /**
     * Permite mostrar el bloque de orden judicial o sentencia judicial cuando
     * alguno de estos es seleccionado como documento antecedente.
     */
    private boolean mostrarBloqueJudicial;

    /**
     * Muestra un label u otro en la pestaña de datos de registro dependiendo el
     * documento de antecedente seleccionado.
     */
    private boolean sentenciaJudicialSelected;

    /**
     * Muestra un label u otro en la pestaña de datos de registro dependiendo el
     * documento de antecedente seleccionado.
     */
    private boolean ordenJudicialSelected;

    /**
     * Variable que almacena el contenido del campo de otras notas.
     */
    private String descripcionOtroComentario;

    /**
     * Variable que almacena el contenido del campo de otras notas.
     */
    private String descripcionOtroMotivo;

    /**
     * Variable que almacena el contenido del campo de otras notas.
     */
    private String descripcionCorreccionClaseDefuncion;

    /**
     * Variable que almacena el contenido del campo de otras notas.
     */
    private String descripcionCorreccionNacionalidad;

    /**
     * Objeto de presentación que representa las notas actuales en el rcd.
     */
    private List<Notas> notasActualesList;

    /**
     * Instancia de Fachada de negocio para DatosFormularioNota.
     */
    private JpaGenericController<DatosFormularioNota> datosFormularioNota;

    /**
     * Indica la habilitación de campos de pestaña de búsqueda.
     */
    private boolean bloquearSerialfechaBusqueda;

    /**
     * Bandera para indicar los campos requeridos para orden Judicial y/o
     * Sentencia Judicial.
     */
    public boolean requeridosCamposJudicial;

    /**
     * Identifica el listado de Notas.
     */
    public List<Notas> listadoNotas;

    /**
     * Bandera para controlar cuando se conservan datos del formulario y cuando
     * no.
     */
    private boolean conservarDatos;
    
    /**
     * Bandera para controlar los datos requeridos del declarante.
     */
    private boolean requeridoCamposImplicado;
    
    /**
     * Bandera para controlar los datos requeridos del declarante.
     */
    private boolean requeridoCamposDeclarante;
    
    /**
     * Bandera para controlar los datos requeridos de los testigos.
     */
    private boolean requeridoCamposTestigos;
    
    /**
     * Bandera para controlar el serial en el módulo de búsqueda.
     */
    private boolean requeridoSerialBusqueda;

    /**
     * Bandera para indicar si existe libro de varios en reemplazo RCD.
     * Creada para la HU-86.
     */
    public boolean libroVariosEdicionReemplazo;

    /**
     * Instancia los atributos necesarios para que el requerimiento de Reemplazo
     * RCD funcione correctamente.
     */
    @PostConstruct
    private void buildCtrl() {
        try {
            super.buildController();
            oficinaUsuario = (Oficina) this.getFromSession("oficina");
            usuario = super.getUserLogin();
            this.deshabilitaCamposTestigoUno = false;
            this.deshabilitaNumeroTestigoUno = true;
            this.deshabilitaCamposTestigoDos = false;
            this.deshabilitaNumeroTestigoDos = true;
            this.deshabilitaCamposRequeridosUno = true;
            this.deshabilitaCamposRequeridosDos = true;
            // HU-86 Comienzo
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            // HU-86 Fin
            this.tiposDocumentoRCD = new JpaGenericController<>(TipoDocRCx.class);
            this.daoRcdNuevo = new JpaGenericController<>(Rcd.class);
            this.estadosFacade = new JpaGenericController<>(Estados.class);
            this.aniFacade = new JpaGenericController<>(Ani.class);
            this.particulaFacade = new JpaGenericController<>(Particula.class);
            this.datosFormularioNota = new JpaGenericController<>(DatosFormularioNota.class);
            tipoDenunciantes = null;
            denuncianteJuridico = false;
            denuncianteNatural = false;
            setConservarDatos(false);
            this.setRequeridoCamposDeclarante(false);
            this.setRequeridoCamposTestigos(false);
            tipoDenunciantes = new ArrayList<>();
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_JURIDICO,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.juridico")));
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_NATURAL,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.natural")));
            this.motivosReemplazoDAO = new JpaGenericController<>(TipoAntecedenteNotaRCx.class);
            Map<String, Object> tipoDocumentosParam = new HashMap<>();
            this.editMap = new HashMap<>();
            tipoDocumentosParam.put("tipoEventoRCx", TIPO_EVENTO_REEMPLAZO_SERIAL);
            tipoDocumentosParam.put("tipoRC", TIPO_REGISTRO_DEFUNCION);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            tipoDocumentosParam.remove("implicado");
            this.antecedentesDocs = this.antecedenteRegistroCivil.findEntity("TipoAntecedenteRCx.findByEventoForString", tipoDocumentosParam);
            tipoDocumentosParam.remove("aplica");
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_IMPLICADO);
            super.claseDocumentosInscrito = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_DENUNCIANTE);
            super.claseDocumentosDenunciante = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_TESTIGO);
            super.claseDocumentosTestigoUno = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_TESTIGO2);
            super.claseDocumentosTestigoDos = super.tiposDocumentoRCD.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            super.listaParticulas = this.particulaFacade.findEntities();
            this.estadosValidosDocumentoDenunciante = new HashMap<>();
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    getConfigProperty("VIGENCIA_VIGENTE")),
                    "VIGENCIA_VIGENTE");
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            String lc = (String) super.getFromSession("language");
            impresionExitosa = null;
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            usuarioSes = (SgrUsuario) sessionMap.get("usuario");
            JpaGenericController<FormularioEvento> daoFrmEvento = new JpaGenericController<>(FormularioEvento.class);
            // HU-86 Comienzo: Consulta del item de acuerdo al tipo de RC y tipo de evento.
            FormularioEvento frmEvento = daoFrmEvento.find("FormularioEvento.findTipoRCEnvento",
                    new String[]{"tipoRC", "codTipoEventoRCx"},
                    TipoRegistro,
                    TipoEvento);
            itemString = frmEvento.getIdItem().toString();
            // HU-86 Fin
            iniciarVariables();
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
            if (lc != null && !lc.isEmpty()) {
                this.locale = new Locale(lc);
            } else {
                this.locale = new Locale("ES");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Inicializa variables necesarias para el formulario.
     */
    private void iniciarVariables() {
        numeroActual = 1;
        verificacionPanelDocumentoAntecedente = false;
        numeroPestanias = 9;
        validacionMensajesBusqueda = false;
        this.textoBotonSiguiente = SIGUIENTE_TEXTO;
        this.setTeclaAccesoBotonSiguiente("S");
        volverBuscarRegistro = true;
        this.setPosponerLibroVarios(false);
        this.libroVariosDTO = new LibroVariosDTO();
        setValidaDeclarante(false);
        //Configuración de variables asociadas al libro de varios.
        this.libroVariosService = new LibroVariosService();
        this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
        this.libroVariosDTO.setTienePerfilRcx(true);
        this.libroVariosDTO.setProcesoFinalizado(false);
        this.libroVariosDTO.setTipoRegistro(TIPO_REGISTRO_RCD);
        cancelarMensaje = rb.getString("alert.salida");
        this.motivosReemplazoSelected = new ArrayList<>();
        this.bloquearSerialfechaBusqueda = false;
        setListadoNotasDTO(null);
        //Carga los datos de la oficina.
        cargarOficina();
        setRequeridosCamposJudicial(false);
        // HU-86 Comienzo
        setLibroVariosEdicionReemplazo(false);
        // HU-86 Fin
    }

    /**
     * Carga los datos relacionados con la Oficina.
     */
    private void cargarOficina() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            Mpio municipio = (Mpio) sessionMap.get("mpioOficina");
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

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Método que realiza la búsqueda de información en SircWeb y Sirc.
     *
     * @return boolean bandera del resultado de las consultas de los registro.
     */
    public boolean cargarBusqueda() {
        SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm");
        RequestContext c = RequestContext.getCurrentInstance();
        boolean alerta = false;
        boolean continuar = true;
        deshabilitadoFecha = true;
        deshabilitadoLugar = true;
        fechaInscripcionOri = formatterDate.format(getFechaInscripcionReemplazo());
        rcdNuevo.setFechaInscripcion(DateOperations.getFecha(getFechaFormateada(), "dd/MM/yyyy"));
        if (this.serialAReemplazarRCD == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rrcn.alert.serial", FacesMessage.SEVERITY_ERROR, "");
            c.execute("goToTop();");
        }
        if (this.fechaInscripcionReemplazo == null) {

            alerta = true;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rrcn.alert.fchinscripcion", FacesMessage.SEVERITY_ERROR, "");
            c.execute("goToTop();");
        }
        if (alerta == false) {
            this.controlGeneral = new VCRCGeneral();
            tipoDocAntecedente = controlGeneral.getListadoDocAntecedentesRCx(itemString);
            daoRcd = new JpaGenericController<>(Rcd.class);
            sircwebRegistro = false;
            sircRegistro = false;
            boolean existeSerial = false;
            boolean estadovalido = false;
            String estado = "";

            try {
                String estadoProceso = "";
                String serial = String.valueOf(serialAReemplazarRCD);
                registroRCD = daoRcd.find("Rcd.findBySerialFecha", new String[]{"serial", "fechaInscripcion"}, serial, fechaInscripcionReemplazo);

                if (registroRCD != null) {
                    estadoProceso = registroRCD.getEstadoProceso().getDescripcion().trim();
                    sircwebRegistro = true;
                    if (registroRCD.getFechaInscripcion().equals(fechaInscripcionReemplazo)) {
                        existeSerial = true;
                        estadovalido = true;
                        estado = registroRCD.getEstadoProceso().getDescripcion().trim();
                        rcdOld = registroRCD;
                        rcdNuevo = registroRCD;
                    }
                }

                SircRCD sircrcd = null;
                ReemplazoRCD registro = new ReemplazoRCD(locale, oficinaUsuario, usuario);
                sircrcd = registro.buscarSerialSIRCRCD(serial, fechaInscripcionReemplazo);
                if (sircrcd != null) {
                    if (sircrcd.getEstado() == null) {
                        existeSerial = false;
                    } else {
                        String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                        String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                        String estadoReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

                        if (!(sircrcd.getEstado().equals(estadoValido) || sircrcd.getEstado().equals(estadoAnomaloValido)
                                || sircrcd.getEstado().equals(estadoReemplazadoValido) || sircrcd.getEstado().equals(estadoAnomaloReemplazadoValido))) {
                            estadovalido = false;
                            estado = sircrcd.getEstado();
                        } else {
                            sircRegistro = true;
                            existeSerial = true;
                            estado = sircrcd.getEstado();
                        }
                    }
                }

                if (sircRegistro && !sircwebRegistro) {
                    if (!estadovalido) {
                        this.setRcdNuevo(RcdParser.sircRcdToRcd(sircrcd));
                        this.setRcdOld(RcdParser.sircRcdToRcd(sircrcd));
                    }

                } else {
                    this.setRcdNuevo(registroRCD);
                    this.setRcdOld(registroRCD);
                }
                if(rcdNuevo != null){
                    if (rcdNuevo.getFechaDefuncion() != null) {
                        fechaDefuncion = formatterDate.format(rcdNuevo.getFechaDefuncion());
                    } else {
                        deshabilitadoFecha = false;
                    }
                    if (rcdNuevo.getHoraDefuncion() != null) {
                        horaDefuncion = hourFormatter.format(rcdNuevo.getHoraDefuncion());
                    }
                    if(rcdNuevo.getPaisDefuncion() == null){
                        rcdNuevo.setDeptoDefuncion(null);
                        rcdNuevo.setMpioDefuncion(null);
                        deshabilitadoLugar = false;
                    }
                    if(rcdNuevo.getDeptoDefuncion() == null){
                        rcdNuevo.setMpioDefuncion(null);
                        deshabilitadoLugar = false;
                    }
                    rcdNuevo.setNombresFuncionarioAutoriza(oficinaUsuario.getFuncionarioResponsable());
                    
                    if (sircwebRegistro == true && sircRegistro == false) {
                        String nuevoEstado = "";
                        boolean entrar = true;

                        for (int i = 0; i < estadoProceso.length(); i++) {
                            entrar = true;
                            if ((estadoProceso.charAt(i)) == 'á' && entrar) {
                                nuevoEstado = nuevoEstado + "\\u00E1";
                                entrar = false;
                            }
                            if ((estadoProceso.charAt(i)) == 'é' && entrar) {
                                nuevoEstado = nuevoEstado + "\\u00E9";
                                entrar = false;
                            }
                            if ((estadoProceso.charAt(i)) == 'í' && entrar) {
                                nuevoEstado = nuevoEstado + "\\u00ED";
                                entrar = false;
                            }
                            if ((estadoProceso.charAt(i)) == 'ó' && entrar) {
                                nuevoEstado = nuevoEstado + "\\u00F3";
                                entrar = false;
                            }
                            if ((estadoProceso.charAt(i)) == 'ú' && entrar) {
                                nuevoEstado = nuevoEstado + "\\u00FA";
                                entrar = false;
                            }
                            if (entrar) {
                                nuevoEstado = nuevoEstado + estadoProceso.charAt(i);
                            }
                        }
                        
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "prercdR.error.estadoNoII", nuevoEstado.trim());
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidaciones();");
                        
                        continuar = false;
                    }

                if (continuar == true) {
                    this.objetoRRCD = sircRegistro;
                }
                //Declarantes Juridicos
                JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                        = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);

                List<TipoDeclaranteJuridicoRCx> lista = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                        new String[]{"tipoRC", "tipoEventoRCx"},
                        TIPO_REGISTRO_DEFUNCION,
                        TIPO_EVENTO_REEMPLAZO_SERIAL);

                List<TipoDeclaranteJuridico> declarantesJuridicos = new ArrayList<>();

                lista.forEach((t) -> {
                    declarantesJuridicos.add(t.getTipoDeclaranteJuridico());
                });

//                TipoDeclaranteJuridico tipoDeclaranteJuridico;
//
//                if (sircrcd != null && sircrcd.getTipoDeclaranteJuridico() != null && !sircrcd.getTipoDeclaranteJuridico().equals("")) {
//                    tipoDeclaranteJuridico = rcdNuevo.getTipoDeclaranteJuridico();
//                } else if (registroRCD != null && registroRCD.getTipoDeclaranteJuridico() != null) {
//                    tipoDeclaranteJuridico = rcdNuevo.getTipoDeclaranteJuridico();
//                }

                if (getRcdNuevo() != null) {
                    if (getRcdNuevo().getNotas() != null) {
                        this.notasActualesList = NotaParser.stringToNotas(getRcdNuevo().getNotas());
                    }
                }

                //Se limpian los datos del declarante.
                if (rcdNuevo.getTipoDeclaranteJuridico() == null) {
                    rcdNuevo.setTipoDeclarante(null);
                }
                rcdNuevo.setClaseDocIdentidadDenunciante(null);
                rcdNuevo.setNumDocIdentidadDenunciante("");
                rcdNuevo.setApellido1Denunciante("");
                rcdNuevo.setApellido2Denunciante("");
                rcdNuevo.setNombre1Denunciante("");
                rcdNuevo.setNombre2Denunciante("");

                //Se limpian los datos del documento antecedente del registro original.
                rcdNuevo.setNombresInspector("");
                rcdNuevo.setCargoInspector("");
                rcdNuevo.setJuzgado("");
                rcdNuevo.setNumCertificadoDefuncion("");
                rcdNuevo.setFechaSentencia(null);
                rcdNuevo.setNombresFuncionario("");
                rcdNuevo.setCargoFuncionario("");

                //Se limpian los datos de las inconsistencias.
                rcdNuevo.setInconsistenciaNombresInscrito(false);
                rcdNuevo.setInconsistenciaNombresDenunciante(false);
                rcdNuevo.setInconsistenciaNombresTestigo1(false);
                rcdNuevo.setInconsistenciaNombresTestigo2(false);
                rcdNuevo.setInconsistenciaSexo(false);

                if (sircrcd != null) {
                    instancia = "sircrcd";
                }
                if (registroRCD != null) {
                    instancia = "rcd";
                }
                }
                if (!(sircRegistro || sircwebRegistro) && continuar) {  
                    SimpleDateFormat ddmmyyyy = new SimpleDateFormat("dd/MM/yyyy");
                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "rercd.error.noexisteserial", serial, ddmmyyyy.format(fechaInscripcionReemplazo));
                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajeSerialNoEncontrado");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionSerialNoEncontrado();");
                            continuar = false;
                            buildCtrl();
                }
                this.rcdNuevo.setTipoDeclarante(null);
                this.setRequeridoCamposDeclarante(false);
                this.setRequeridoCamposTestigos(false);
            } catch (Exception e) {
                LOG.log(Level.SEVERE, null, e);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "rercd.error.validarformulario", FacesMessage.SEVERITY_ERROR, e.getMessage());
                continuar = false;
            }
        }
        return continuar;
    }

    /**
     * Listener cuando cambia el valor para documento Antecedente.
     *
     * @param e Evento de cambio de valor
     */
    public void docAntecedenteValueChange(ValueChangeEvent e) {
        try {
            TipoDocAntecedente newTipoDocAntecedente = (TipoDocAntecedente) e.getNewValue();
            List<String> tipoEventosParam = new ArrayList<>();
            tipoEventosParam.add(TIPO_EVENTO_INSCRIPCION);

            Map<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("tipoEventosRCx", tipoEventosParam);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            List<String> codTipoDocAntecedenteParam = new ArrayList<>();
            codTipoDocAntecedenteParam.add(newTipoDocAntecedente.getCodTipoDocAntecedente());
            tipoDocumentosParam.put("codTipoDocAntecedente", codTipoDocAntecedenteParam);
            if (super.notasNuevasList != null) {
                super.notasNuevasList.clear();
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza las validaciones relacionadas con el denunciante.
     *
     * @return Boolean bandera del resultado de la validación.
     */
    protected Boolean validateElDenunciante() {
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);
            if (rcdNuevo.getNumDocIdentidadDenunciante() != null && !rcdNuevo.getNumDocIdentidadDenunciante().isEmpty()) {
                if (TIPO_DECLARANTE_NATURAL.equals(rcdNuevo.getTipoDeclarante().toString())) {
                    if (TIPO_DOCUMENTO_CEDULA.equals(getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc())) {
                        if (super.rcdNuevo.getNombre1Denunciante() != null && !super.rcdNuevo.getNumDocIdentidadDenunciante().matches("\\d+")) {
                            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "alert.rcd.denuncianteNumerico");
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionesDenunciante();");
                                    super.rcdNuevo.setNumDocIdentidadDenunciante(null);
                                    ret = Boolean.FALSE;
                        } else if (!n.validarNumDocClase(super.rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc(), super.rcdNuevo.getNumDocIdentidadDenunciante())) {
                            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "error.validar.numdoc.digitos", super.rcdNuevo.getNumDocIdentidadDenunciante(),
                                    super.getRcdNuevo().getClaseDocIdentidadDenunciante().getDescripcion());
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionesDenunciante();");
                                    super.rcdNuevo.setNumDocIdentidadDenunciante(null); 
                                    ret = Boolean.FALSE;
                        } else {
                            Map<String, Object> map = new HashMap<>();
                            map.put("aNINuip", Long.parseLong(super.rcdNuevo.getNumDocIdentidadDenunciante()));
                            Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                            if (ani != null) {
                                if (estadosValidosDocumentoDenunciante.containsKey(ani.getVIGId())) {
                                    super.rcdNuevo.setNumDocIdentidadDenunciante(String.valueOf(ani.getANINuip()));
                                    super.rcdNuevo.setApellido1Denunciante(ani.getANIApellido1());
                                    super.rcdNuevo.setApellido2Denunciante(ani.getANIApellido2());
                                    if (ani.getPARId() != null) {
                                        if (ani.getPARId() != 0) {
                                            ANIGenericController<Particula> daoPart = new ANIGenericController<>(Particula.class);
                                            Particula p = daoPart.find("Particula.findByPARId",
                                                    new String[]{"pARId"},
                                                    ani.getPARId());
                                            super.rcdNuevo.setParticulaDenunciante(p.getPARId().toString());
                                        } else {
                                            super.rcdNuevo.setParticulaDenunciante("0");
                                        }
                                    }
                                    super.rcdNuevo.setNombre1Denunciante(ani.getANINombre1());
                                    super.rcdNuevo.setNombre2Denunciante(ani.getANINombre2());
                                } else {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "documentoDenuncianteEstadoInvalido", super.rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc(),
                                            super.rcdNuevo.getNumDocIdentidadDenunciante(),
                                            vigencia.getVIGDescr());
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionesDenunciante();");
                                    super.rcdNuevo.setNumDocIdentidadDenunciante(null);
                                    ret = Boolean.FALSE;
                                }
                            } else {
                                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "documentoDenuncianteNoEncontrado", super.rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc(),
                                        super.rcdNuevo.getNumDocIdentidadDenunciante());
                                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionesDenunciante();");
                                    super.rcdNuevo.setNumDocIdentidadDenunciante(null);
                                    ret = Boolean.FALSE;
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return ret;
    }

    /**
     * Realiza las validaciones relacionadas con el Testigo Uno.
     *
     * @return Boolean bandera del resultado de la validación.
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
     * Se encarga de realizar validaciones según la pestaña para habilitar la
     * actual y procesos que deberá ejecutar en cada una y realizar su
     * actualización.
     *
     * @param event Evento de cambio de valor
     * @return String identificador de la próxima pestaña
     */
    public String handleFlow(final FlowEvent event) {

        pestaniaActual = event.getOldStep();
        pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        super.setBotonSiguienteAjax(false);
        
        if (pestaniaProxima.equals("busqueda")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("entidadActual")) {
            numeroActual = 2;
        } else if (pestaniaProxima.equals("datosRegistroRCD")) {
            numeroActual = 3;
        } else if (pestaniaProxima.equals("datosInscrito")) {
            numeroActual = 4;
        } else if (pestaniaProxima.equals("datosDenunciante")) {
            numeroActual = 5;
        } else if (pestaniaProxima.equals("datosTestigos")) {
            numeroActual = 6;
        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 7;
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ReemplazoRCD - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "busqueda":
            this.setRequeridoSerialBusqueda(false);
                if (Utilidades.isEmptyOrNullable(tipoDocSeleccionado) && validacionMensajesBusqueda) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                }

                if (!Utilidades.isEmptyOrNullable(tipoDocSeleccionado) && motivosReemplazoSelected != null
                        && motivosReemplazoSelected.isEmpty() && validacionMensajesBusqueda) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                }

                if (!conservarDatos) {
                    if (cargarBusqueda()) {
                        numeroPestanias = 9;
                        mostrarPestanias = true;
                        volverBuscarRegistro = false;
                        validacionMensajesBusqueda = true;
                        verificacionPanelDocumentoAntecedente = true;
                    }
                    else{
                        mostrarPestanias = false;
                        volverBuscarRegistro = true;
                        validacionMensajesBusqueda = false;
                        verificacionPanelDocumentoAntecedente = false;
                    }
                }

                if (motivosReemplazoSelected != null && !motivosReemplazoSelected.isEmpty()) {
                    validarFormularioPresentar();// Carga la información del RCD luego de seleccionar los motivos de reemplazo
                    pestaniaProxima = "entidadActual";
                } else {
                    pestaniaProxima = pestaniaActual;
                    numeroActual = 1;
                }
                if (serialAReemplazarRCD == null || serialAReemplazarRCD.isEmpty()) {
                this.setRequeridoSerialBusqueda(true);
                pestaniaProxima = pestaniaActual;
                }
                actualizarVistaSerial(serialAReemplazarRCD);
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                break;
            case "entidadActual":
                rcdNuevo.setFechaInscripcion(new Date());
                setConservarDatos(true);
                break;
            case "datosInscrito":
                if ("datosDenunciante".equals(pestaniaProxima)) {
                    this.setRequeridoCamposImplicado(false);
                    if((rcdNuevo.getApellido1Fallecido() == null || rcdNuevo.getApellido1Fallecido().isEmpty())
                            || (rcdNuevo.getNombre1Fallecido() == null || rcdNuevo.getNombre1Fallecido().isEmpty())
                            || (rcdNuevo.getNumDocIdentidadFallecido() == null || rcdNuevo.getNumDocIdentidadFallecido().isEmpty())) {
                        this.setRequeridoCamposImplicado(true);
                        pestaniaProxima = pestaniaActual;
                    }
                    actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                                rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO);
                }
                break;
            case "datosDenunciante":
                this.setRequeridoCamposDeclarante(false);
                if ("datosTestigos".equals(pestaniaProxima)) {
                    if (!denuncianteJuridico && !denuncianteNatural){
                        setValidaDeclarante(true);
                        pestaniaProxima = "datosDenunciante";
                        RequestContext.getCurrentInstance().update(Arrays.asList(
                        "formularioRCX:datosDenunciantePanelGrid"));
                    }
                    if (rcdNuevo.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL.charAt(0))) {
                        if (rcdNuevo.getNumDocIdentidadDenunciante().equals("")
                                || rcdNuevo.getNumDocIdentidadDenunciante() == null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.numdoc", FacesMessage.SEVERITY_ERROR);
                        }
                        if (rcdNuevo.getApellido1Denunciante().equals("")
                                || rcdNuevo.getApellido1Denunciante() == null) {
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 5;
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.apellido1", FacesMessage.SEVERITY_ERROR);
                        }
                        if (rcdNuevo.getNombre1Denunciante().equals("")
                                || rcdNuevo.getNombre1Denunciante() == null) {
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 5;
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.nombre1", FacesMessage.SEVERITY_ERROR);
                        }
                    }
                    if (denuncianteJuridico == false) {
                        if ((rcdNuevo.getApellido1Denunciante() == null || rcdNuevo.getApellido1Denunciante().isEmpty())
                                || (rcdNuevo.getNombre1Denunciante() == null || rcdNuevo.getNombre1Denunciante().isEmpty())
                                || (rcdNuevo.getNumDocIdentidadDenunciante() == null || rcdNuevo.getNumDocIdentidadDenunciante().isEmpty())) {
                            this.setRequeridoCamposDeclarante(true);
                            pestaniaProxima = pestaniaActual;
                        }
                    }else{
                        setDeshabilitaCamposTestigoUno(true);
                        setDeshabilitaCamposTestigoDos(true);
                    }
                }
                RequestContext.getCurrentInstance().update("formularioRCX:datosDenuncianteNatural");
            break;
            
            case "datosTestigos":
                if (pestaniaProxima.equals("notas")) {
                    if (rcdNuevo.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL.charAt(0))) {
                        if (!rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                            if (rcdNuevo.getNumDocIdentidadTestigo1().equals("")
                                    || rcdNuevo.getNumDocIdentidadTestigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            if (rcdNuevo.getApellido1Testigo1().equals("")
                                    || rcdNuevo.getApellido1Testigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            if (rcdNuevo.getNombre1Testigo1().equals("")
                                    || rcdNuevo.getNombre1Testigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            this.setRequeridoCamposTestigos(true);
                        }
                        if(!rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)){
                           if (rcdNuevo.getNumDocIdentidadTestigo2().equals("")
                                    || rcdNuevo.getNumDocIdentidadTestigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            if (rcdNuevo.getApellido1Testigo2().equals("")
                                    || rcdNuevo.getApellido1Testigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            if (rcdNuevo.getNombre1Testigo2().equals("")
                                    || rcdNuevo.getNombre1Testigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 6;
                            }
                            this.setRequeridoCamposTestigos(true);
                        }
                    }
                    if (denuncianteJuridico == false) {
                        if (!rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                            if ((rcdNuevo.getApellido1Testigo1() == null || rcdNuevo.getApellido1Testigo1().isEmpty())
                                    || (rcdNuevo.getNombre1Testigo1() == null || rcdNuevo.getNombre1Testigo1().isEmpty())
                                    || (rcdNuevo.getNumDocIdentidadTestigo1() == null || rcdNuevo.getNumDocIdentidadTestigo1().isEmpty())) {
                                this.setRequeridoCamposTestigos(true);
                                pestaniaProxima = pestaniaActual;
                            }
                        }

                        if (!rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                            if ((rcdNuevo.getApellido1Testigo2() == null || rcdNuevo.getApellido1Testigo2().isEmpty())
                                    || (rcdNuevo.getNombre1Testigo2() == null || rcdNuevo.getNombre1Testigo2().isEmpty())
                                    || (rcdNuevo.getNumDocIdentidadTestigo2() == null || rcdNuevo.getNumDocIdentidadTestigo2().isEmpty())) {
                                this.setRequeridoCamposTestigos(true);
                                pestaniaProxima = pestaniaActual;
                            }
                        }
                    }
                    RequestContext.getCurrentInstance().update("formularioRCX:panelDatosDeTestigos");
                }
            break;    
            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    this.cancelarMensaje = rb.getString("alert.salida2");
                    numeroActual = this.activaLibroVarios ? 10 : 9;
                    actualizarRegistro(estadosFacade.find(ESTADO_GRABADO));
                    confirmacionImpresion();

                }
                break;
            case "notas":
                grabarRegistro = false;
                correccionClaseDefuncion = true;
                if (pestaniaProxima.equals("verBorrador")) {
                    if (!validaNotasTabla()) {
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 7;
                    } else {
                        generarReporteRCD(false);
                    }
                }
                if ("datosTestigos".equals(pestaniaProxima)) {
                    numeroActual = 6;
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                if ("verBorrador".equals(pestaniaProxima)) {
                    numeroActual = 8;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                }
                break;

            case "verBorrador":
                if (!"notas".equals(pestaniaProxima)) {
                    if(activaLibroVarios){
                    pestaniaTemporal = "libroVarios";
                    }else{
                    pestaniaTemporal = "imprimirBorrador";
                    }
                    //Dependiendo de la cantidad de notas va permitir continuar
                    if (validaNotasTabla()) {
                        if ("imprimirBorrador".equals(pestaniaProxima) || "libroVarios".equals(pestaniaProxima)) {
                            if (!grabarRegistro) {
                                boolean alertaGrabar = grabarActualizar();
                                if (alertaGrabar) {
                                    System.out.println("PESTAÑLAS "+ numeroPestanias);
                                    System.out.println("PESTAÑLAS "+ numeroActual);
                                    pestaniaProxima = pestaniaActual;
                                    String primerNombre = rcdNuevo.getNombre1Fallecido() != null ? rcdNuevo.getNombre1Fallecido() : "";
                                    String segundoNombre = rcdNuevo.getNombre2Fallecido() != null ? rcdNuevo.getNombre2Fallecido() : "";
                                    String primerApellido = rcdNuevo.getApellido1Fallecido() != null ? rcdNuevo.getApellido1Fallecido() : "";
                                    String segundoApellido = rcdNuevo.getApellido2Fallecido() != null ? rcdNuevo.getApellido2Fallecido() : "";
                                    String particula = rcdNuevo.getParticulaFallecido() != null ? rcdNuevo.getParticulaFallecido() : "0";
                                    String nombreCompleto = "";
                                    if ("0".equals(particula)) {
                                        nombreCompleto = primerNombre + " " + segundoNombre + " " + primerApellido + " " + segundoApellido;
                                    } else {
                                        nombreCompleto = primerNombre + " " + segundoNombre + " " + primerApellido + " " + particula + " " + segundoApellido;
                                    }
                                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "rercd.val.reconfirmar", nombreCompleto, rcdNuevo.getClaseDocIdentidadFallecido().getDescripcion(), rcdNuevo.getNumDocIdentidadFallecido());
                                    RequestContext.getCurrentInstance().update("formularioRCX:idAlertaGrabacion");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("modalValidacionAlertaGrabar();");
                                    break;
                                } else {
                                    actualizar();
                                }
                            }
                        }
                    } else {
                        pestaniaProxima = pestaniaActual;
                    }
                }

                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    numeroActual = 8;
                }

                if (!"verBorrador".equals(pestaniaProxima)) {
                    textoBotonSiguiente = "S - Siguiente";
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                break;

            case "imprimirBorrador":
                if (this.impresionExitosa == null) {
                }

                if (pestaniaProxima.equals("libroVarios")) {
                    numeroActual = 9;
                    Rcd registroActualizado = daoRcdNuevo.find(rcdNuevo.getIdRCD());
                    configurarDatosLibroVarios(registroActualizado, libroVariosDTO);
                }
                if ("verBorrador".equals(pestaniaProxima)) {
                    numeroActual = 8;
                }

                //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "formularioRCX:dlgConfirmacionBorrador"));
                break;
        }
        LOG.log(Level.INFO, "ReemplazoRCD - pestaña proxima: {0} ", pestaniaProxima);
    
        if (pestaniaProxima.equals("libroVarios")) {
            numeroActual = 9;
            Rcd registroActualizado = daoRcdNuevo.find(rcdNuevo.getIdRCD());
            configurarDatosLibroVarios(registroActualizado, libroVariosDTO);

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCX:dlgConfirmacionBorrador"));
        }
        if ("entidadActual".equals(pestaniaProxima)) {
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
                "formularioRCX:datosDenuncianteNatural",
                "formularioRCX:panelDatosDeTestigos"));
        return pestaniaProxima;
    }
 
    /**
     * Método para reiniciar la búsqueda cuando el serial y/o fecha de
     * inscripción cambien en la vista de Búsqueda.
     */
    public void serialBusquedaChanged() throws ParseException {
        verificarFechaBusqueda();
        if (!volverBuscarRegistro) {
            setConservarDatos(false);
            mostrarPestanias = false;
            tipoDocAntecedente = null;
            validacionMensajesBusqueda = false;
            verificacionPanelDocumentoAntecedente = false;
            RequestContext.getCurrentInstance().update("wrapperPanelDocAntecedenteMotivo");
            RequestContext.getCurrentInstance().update("wizard");
            motivosReemplazoSelected = new ArrayList<>();
            this.numeroPestanias = 1;
            tipoDocSeleccionado = null;
            setDescripcionAntecedente(null);
        }
    }

    /**
     * Listener cuando cambia el valor para tipo declarante.
     *
     * @param e Evento de cambio de valor
     */
    public void mostrarNaturalJuridico(ValueChangeEvent e) {
        if (e.getNewValue() == null) {
            this.denuncianteJuridico = false;
            this.denuncianteNatural = false;
            this.rcdNuevo.setTipoDeclaranteJuridico(null);
            this.resetDeclaranteNatural();

            //Muestra Campos Normal corresponde llenado Tipo de Documento Seleccione
            this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
        } else if (e.getNewValue().toString().equals(TIPO_DECLARANTE_NATURAL)) {
            denuncianteJuridico = false;
            denuncianteNatural = true;
            this.tipoDeclaranteValueChange(e);
            //Muestra Campos Normal corresponde llenado Tipo de Documento Seleccione
            this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
        } else {
            this.denuncianteJuridico = true;
            this.denuncianteNatural = false;
            this.tipoDeclaranteValueChange(e);
            this.resetDeclaranteNatural();//Inicializa los campos al cambiar la Pestaña.
            //Define los campos SIN Testigo
            resetTestigoUno();
            resetTestigoDos();
            inicializaListaSinTestigo();
            this.habilitaDeshabilitaListaClaseDocumentoTestigos = true;
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:datosDenunciantePanelGrid",
                "formularioRCX:datosDenuncianteJuridico",
                "formularioRCX:datosDenuncianteNatural"));
    }

    /**
     * Listener cuando cambia el valor para número documento del denunciante.
     *
     * @param e Evento de cambio de valor
     */
    public void numeroElDenuncianteValueChange(ValueChangeEvent e) {
        this.rcdNuevo.setNumDocIdentidadDenunciante((String) e.getNewValue());
        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_DENUNCIANTE)) {
                if(!validateElDenunciante()){
                    return;
                }
            }
        }
        actualizarVista(rcdNuevo.getNumDocIdentidadDenunciante(), rcdNuevo.getNombre1Denunciante(), rcdNuevo.getNombre2Denunciante(), rcdNuevo.getApellido1Denunciante(),
                rcdNuevo.getApellido2Denunciante(), rcdNuevo.getParticulaDenunciante(), "", IMPLICADO_DENUNCIANTE);
    }

    /**
     * Carga los motivos de reemplazo dado el tipo antecedente.
     */
    public void changeDocAntecedente() {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("tipoEventoRCx", TIPO_EVENTO_REEMPLAZO_SERIAL);
            map.put("tipoRC", TIPO_REGISTRO_DEFUNCION);
            map.put("codTipoDocAntecedente", tipoDocSeleccionado);
            map.put("aplica", true);
            this.motivosReemplazo = this.motivosReemplazoDAO.
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map);
            RequestContext.getCurrentInstance().update("formularioRCX:panelDocAntecedenteMotivo");
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Busca información del Inscrito a partir de sus datos de identidad.
     *
     * @return bandera del resultado de la validación.
     */
    public Boolean validarInformacionCiudadano() {
        boolean existeDoc = false;
        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        try {
            if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null && rcdNuevo.getNumDocIdentidadFallecido() != null) {
                if (!rcdNuevo.getNumDocIdentidadFallecido().isEmpty()) {
                    if (TIPO_DOCUMENTO_TARJETA_IDENTIDAD.equals(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc())
                            || TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc())) {
                        if (!rcdNuevo.getNumDocIdentidadFallecido().matches("^[0-9]+$") && rcdNuevo.getNumDocIdentidadFallecido() != null) {
                            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "error.validar.numdoc.numerico");
                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontrado");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionNoEncontrado();");
                            rcdNuevo.setNumDocIdentidadFallecido(null);
                            numDocAuxiliar = true;
                            actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                                        rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO); 
                            numerosLetras = true;
                            return existeDoc = false;
                        } else {
                            valido = valNumDoc.validarNumDocClase(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(), rcdNuevo.getNumDocIdentidadFallecido());
                            if (!valido) {
                                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "error.validar.numdoc.digitos", rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());
                                RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontrado");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidacionNoEncontrado();");
                                rcdNuevo.setNumDocIdentidadFallecido(null);
                                numDocAuxiliar = true;
                                actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                                        rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO); 
                                return existeDoc = false;
                            }
                        }
                    }
                FormularioValidaciones validacion = null;
                JpaGenericController<FormularioValidaciones> daoValidaciones
                        = new JpaGenericController<>(FormularioValidaciones.class);

                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "campo", "dato"},
                        Integer.parseInt(itemString), "informacionCiudadano", rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());

                if (validacion != null) {
                    String primerNombre = "";
                    String segundoNombre = "";
                    String primerApellido = "";
                    String segundoApellido = "";
                    Integer particula = 0;
                    Integer estado = 0;
                    Sexo sexo;
                    existeDoc = false;

                    String metodo = validacion.getMetodo();
                    Method method = null;
                    Object object = null;
                    String[] metodos = metodo.split(",");
                    Class[] types = new Class[]{String.class};

                    for (String str : metodos) {
                        method = this.getClass().getMethod(str, types);
                        object = method.invoke(this, rcdNuevo.getNumDocIdentidadFallecido());
                        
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
                        rcdNuevo.setNombre1Fallecido(primerNombre);
                        segundoNombre = ani.getANINombre2() != null ? ani.getANINombre2() : "";
                        rcdNuevo.setNombre2Fallecido(segundoNombre);
                        primerApellido = ani.getANIApellido1() != null ? ani.getANIApellido1() : "";
                        rcdNuevo.setApellido1Fallecido(primerApellido);
                        segundoApellido = ani.getANIApellido2() != null ? ani.getANIApellido2() : "";
                        rcdNuevo.setApellido2Fallecido(segundoApellido);
                        particula = ani.getPARId() != null ? ani.getPARId() : 0;
                        rcdNuevo.setParticulaFallecido(particula.toString());
                        estado = ani.getVIGId();
                        if (ani.getANISexo() != null) {
                            JpaGenericController<Sexo> sexoDao = new JpaGenericController<>(Sexo.class);
                            sexo = sexoDao.find("Sexo.findByCodSexo", new String[]{"codSexo"}, ani.getANISexo());
                            rcdNuevo.setSexo(sexo);
                        } else {
                            rcdNuevo.setSexo(null);
                        }
                        List<String> estadosInscrito = Arrays.asList((ESTADO_CERO + "," + ESTADO_DOCE
                                + "," + ESTADO_CATORCE + "," + ESTADO_VEINTIUNO
                                + "," + ESTADO_CINCUENTA_Y_UNO).split(","));
                        List<String> estadosOtros = Arrays.asList((ESTADO_CERO + "," + ESTADO_DOCE).split(","));

                        if (IMPLICADO_EL_IMPLICADO != null
                                && ani.getVIGId() != null
                                && ((IMPLICADO_EL_IMPLICADO.equalsIgnoreCase(IMPLICADO_EL_IMPLICADO) && !estadosInscrito.contains(String.valueOf(ani.getVIGId())))
                                || (!IMPLICADO_EL_IMPLICADO.equalsIgnoreCase(IMPLICADO_EL_IMPLICADO) && !estadosOtros.contains(String.valueOf(ani.getVIGId()))))) {
                            object = null;

                            String estados;

                            if (!IMPLICADO_EL_IMPLICADO.equalsIgnoreCase(IMPLICADO_EL_IMPLICADO)) {
                                estados = ESTADO_CERO + ", " + ESTADO_DOCE;
                            } else {
                                estados = ESTADO_CERO + "," + ESTADO_DOCE
                                        + "," + ESTADO_CATORCE + "," + ESTADO_VEINTIUNO
                                        + "," + ESTADO_CINCUENTA_Y_UNO;
                            }

                            JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<>(ClaseDoc.class);
                            ClaseDoc c = daoClase.find(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());
                            JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<>(Vigencia.class);
                            Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "rrcd.val.error.inscrito.estinvalido", FacesMessage.SEVERITY_ERROR,
                                    new Object[]{2, c.getDescripcion().trim(), rcdNuevo.getNumDocIdentidadFallecido(), vigencia.getVIGDescr(), " uno válido para el proceso"});
                       
                            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "rrcd.val.error.inscrito.estinvalido", new Object[]{2, c.getDescripcion().trim(), rcdNuevo.getNumDocIdentidadFallecido(), vigencia.getVIGDescr(), " uno válido para el proceso"});
                            RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontrado");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalValidacionNoEncontrado();");
                            rcdNuevo.setNumDocIdentidadFallecido(null);
                            numDocAuxiliar = true;
                            actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                                    rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO); 
                        }
                    }

                    if (object instanceof SircTI) {
                        existeDoc = true;
                        SircTI sircTI = (SircTI) object;
                        rcdNuevo.setNombre1Fallecido(sircTI.getNombre1() != null ? sircTI.getNombre1() : "");
                        rcdNuevo.setNombre2Fallecido(sircTI.getNombre2() != null ? sircTI.getNombre2() : "");
                        rcdNuevo.setApellido1Fallecido(sircTI.getApellido1() != null ? sircTI.getApellido1() : "");
                        rcdNuevo.setApellido2Fallecido(sircTI.getApellido2() != null ? sircTI.getApellido2() : "");
                        rcdNuevo.setParticulaFallecido("");
                        rcdNuevo.setEstadoProceso(null);
                        rcdNuevo.setSexo(sircTI.getSexo() != null ? new Sexo (sircTI.getSexo()) : null);
                    }

                    if (object instanceof SircRCNNuip) {
                        existeDoc = true;
                        SircRCNNuip sircRCN = (SircRCNNuip) object;
                        rcdNuevo.setNombre1Fallecido(sircRCN.getNombre1() != null ? sircRCN.getNombre1() : "");
                        rcdNuevo.setNombre2Fallecido(sircRCN.getNombre2() != null ? sircRCN.getNombre2() : "");
                        rcdNuevo.setApellido1Fallecido(sircRCN.getApellido1() != null ? sircRCN.getApellido1() : "");
                        rcdNuevo.setApellido2Fallecido(sircRCN.getApellido2() != null ? sircRCN.getApellido2() : "");
                        rcdNuevo.setParticulaFallecido("");
                        rcdNuevo.setEstadoProceso(null);
                        rcdNuevo.setSexo(sircRCN.getSexo() != null ? new Sexo (sircRCN.getSexo()) : null);
                        
                    }

                    if (object instanceof SircRCNNip) {
                        existeDoc = true;
                        SircRCNNip sircRCN = (SircRCNNip) object;
                        rcdNuevo.setNombre1Fallecido(sircRCN.getNombre1() != null ? sircRCN.getNombre1() : "");
                        rcdNuevo.setNombre2Fallecido(sircRCN.getNombre2() != null ? sircRCN.getNombre2() : "");
                        rcdNuevo.setApellido1Fallecido(sircRCN.getApellido1() != null ? sircRCN.getApellido1() : "");
                        rcdNuevo.setApellido2Fallecido(sircRCN.getApellido2() != null ? sircRCN.getApellido2() : "");
                        rcdNuevo.setParticulaFallecido("");
                        rcdNuevo.setEstadoProceso(null);
                        rcdNuevo.setSexo(sircRCN.getSexo() != null ? new Sexo (sircRCN.getSexo()) : null);
                    }

                    if (object != null) {
                    }
                }
            }
        }
            return existeDoc;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "rercd.error.noexistefallecido", rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(), rcdNuevo.getNumDocIdentidadFallecido());
            RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontrado");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalValidacionNoEncontrado();");   
            rcdNuevo.setNumDocIdentidadFallecido("");
            numDocAuxiliar = true;
            return existeDoc = false;
        }
    }
    
    /**
     * Listener cuando cambia el valor para número Documento del Fallecido.
     *
     * @param e Evento de cambio de valor
     */
    public void numeroDocFallecidoValueChange(ValueChangeEvent e) {
        numDocAuxiliar = false;
        NumDocValidations numDocValidations = new NumDocValidations();
        rcdNuevo.setNumDocIdentidadFallecido((String) e.getNewValue());
        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_EL_IMPLICADO)) {
                if (!validarInformacionCiudadano() && valido && !rcdNuevo.getNumDocIdentidadFallecido().isEmpty()) {
                    if (TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc())
                            || TIPO_DOCUMENTO_TARJETA_IDENTIDAD.equals(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc())) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.noexistefallecido", rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(), rcdNuevo.getNumDocIdentidadFallecido());
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajeRCDNoEncontrado");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionNoEncontrado();");
                        super.rcdNuevo.setNumDocIdentidadFallecido(null);
                        numDocAuxiliar = true;
                    }
                }
            }
            actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                    rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO); 
        }
    }

     /** Valida si existe la persona en la tabla ANI del documento de identidad.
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
            LOG.log(Level.SEVERE, null, nfe);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, nfe.getMessage());
            return ani;
        }

        JpaGenericController<Ani> aniDao = new JpaGenericController<>(Ani.class);

        ani = aniDao.find(Long.parseLong(numDocIdentitadFallecido));

        return ani;
    }

    /**
     * Listener cuando cambia el valor para documento del contratante.
     *
     * @param e Evento de cambio de valor.
     */
    public void docInscritoValueChange(ValueChangeEvent e) {
        super.soloNumeroDocumentoIdentidad = Boolean.FALSE;
        continuarPestanaDatosDefuncion = false;
        if (e.getNewValue() instanceof ClaseDoc) {
            ClaseDoc c = (ClaseDoc) e.getNewValue();
            rcdNuevo.setClaseDocIdentidadFallecido(c);
            rcdNuevo.setNumDocIdentidadFallecido("");
            rcdNuevo.setNombre1Fallecido("");
            rcdNuevo.setNombre2Fallecido("");
            rcdNuevo.setApellido1Fallecido("");
            rcdNuevo.setApellido2Fallecido("");
            rcdNuevo.setParticulaFallecido("0");
            if(rcdNuevo.getSexo() == null){
                rcdNuevo.setSexo(new Sexo(""));
            }
            rcdNuevo.getSexo().setCodSexo("");
            if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)
                    || c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
                super.soloNumeroDocumentoIdentidad = Boolean.TRUE;
            } else {
                super.soloNumeroDocumentoIdentidad = Boolean.FALSE;
            }
            actualizarVista(rcdNuevo.getNumDocIdentidadFallecido(), rcdNuevo.getNombre1Fallecido(), rcdNuevo.getNombre2Fallecido(), rcdNuevo.getApellido1Fallecido(),
                    rcdNuevo.getApellido2Fallecido(), rcdNuevo.getParticulaFallecido(), rcdNuevo.getSexo().getCodSexo(), IMPLICADO_EL_IMPLICADO);
        }
    }
    
    /**
     * Listener cuando cambia el valor el sexo del Fallecido
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void SexoInscritoValueChange(ValueChangeEvent e) {
        continuarPestanaDatosDefuncion = false;

        if (e.getNewValue() != null) {
            this.rcdNuevo.setSexo((Sexo) e.getNewValue());
        }
    }

    /**
     * Metodo para cargar el tipo de documento del daclarante y buscarlo en ANI.
     *
     * @param e Evento de cambio del combobox.
     */
    public void cargarTipoDocumentoDeclarante(ValueChangeEvent e) {
        this.rcdNuevo.setClaseDocIdentidadDenunciante((ClaseDoc) e.getNewValue());
        ClaseDoc c = (ClaseDoc) e.getNewValue();
        rcdNuevo.setNumDocIdentidadDenunciante("");
        rcdNuevo.setNombre1Denunciante("");
        rcdNuevo.setNombre2Denunciante("");
        rcdNuevo.setApellido1Denunciante("");
        rcdNuevo.setApellido2Denunciante("");
        rcdNuevo.setParticulaDenunciante("0");

        if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)
                || c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
            super.soloNumeroDocumentoIdentidad = Boolean.TRUE;
        } else {
            super.soloNumeroDocumentoIdentidad = Boolean.FALSE;
        }
        actualizarVista(rcdNuevo.getNumDocIdentidadDenunciante(), rcdNuevo.getNombre1Denunciante(), rcdNuevo.getNombre2Denunciante(), rcdNuevo.getApellido1Denunciante(),
                rcdNuevo.getApellido2Denunciante(), rcdNuevo.getParticulaDenunciante(), "", IMPLICADO_DENUNCIANTE); 
    }

    /**
     * Listener cuando cambia el valor para número Documento del TestigoUno.
     *
     * @param e Evento de cambio de valor.
     */
    public void numeroTestigoUnoValueChange(ValueChangeEvent e) {
        this.rcdNuevo.setNumDocIdentidadTestigo1((String) e.getNewValue());
        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_EL_TESTIGO)) {
                if (!validateTestigoUno() && TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc())) {
                    deshabilitaNumeroTestigoUno = true;
                }
            } else {
                this.rcdNuevo.setNumDocIdentidadTestigo1(null);
            }
            actualizarVista(rcdNuevo.getNumDocIdentidadTestigo1(), rcdNuevo.getNombre1Testigo1(), rcdNuevo.getNombre2Testigo1(), rcdNuevo.getApellido1Testigo1(),
                    rcdNuevo.getApellido2Testigo1(), rcdNuevo.getParticulaTestigo1(), "", IMPLICADO_EL_TESTIGO);
        }
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoUno");
    }

    /**
     * Listener cuando cambia el valor para número Documento del TestigoDos.
     *
     * @param e Evento de cambio de valor.
     */
    public void numeroTestigoDosValueChange(ValueChangeEvent e) {
        this.rcdNuevo.setNumDocIdentidadTestigo2((String) e.getNewValue());
        if (this.getRcdNuevo() != null) {
            if (validacionesExpedirReemplazoRCD(IMPLICADO_EL_TESTIGO2)) {
                if (!validateTestigoDos() && TIPO_DOCUMENTO_CEDULA.equals(rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc())) {
                    deshabilitaNumeroTestigoDos = true;
                }
            } else {
                this.rcdNuevo.setNumDocIdentidadTestigo2(null);
            }
            actualizarVista(rcdNuevo.getNumDocIdentidadTestigo2(), rcdNuevo.getNombre1Testigo2(), rcdNuevo.getNombre2Testigo2(), rcdNuevo.getApellido1Testigo2(),
                    rcdNuevo.getApellido2Testigo2(), rcdNuevo.getParticulaTestigo2(), "", IMPLICADO_EL_TESTIGO2);
        }
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoDos");
    }

    /**
     * Listener de la particula del Denunciante cuando su valor es modificado.
     *
     * @param e Evento de cambio de valor.
     */
    public void particulaElDenuncianteValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaDenunciante((String) e.getNewValue());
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
     * Listener de la particula del Testigo Uno cuando su valor es modificado.
     *
     * @param e Evento de cambio de valor.
     */
    public void particulaTestigoUnoValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaTestigo1((String) e.getNewValue());
        }
    }

    /**
     * Listener de la particula del Testigo Dos cuando su valor es modificado.
     *
     * @param e Evento de cambio de valor.
     */
    public void particulaTestigoDosValueChange(ValueChangeEvent e) {
        if (this.getRcdNuevo() != null) {
            rcdNuevo.setParticulaTestigo2((String) e.getNewValue());
        }
    }

    /**
     * Se llena la lista listadoNotasDTO con las notas cargadas para el
     * registro, que se utlizaran en la pestaña de notas y se validan los campos
     * en la pestaña búsqueda.
     */
    public void validarFormularioPresentar() {
        try {
            setOrdenJudicialSelected(false);
            setSentenciaJudicialSelected(false);
            setMostrarBloqueJudicial(false);
            editMap = new HashMap<>();
            Map<String, List> tempParam = new HashMap<>();
            tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
            List<TipoAntecedenteNotaRCx> toFind = this.motivosReemplazoDAO.findByAttributeByOrValues(tempParam, null);
            tempParam.clear();
            List toQuery = new ArrayList();
            toQuery.add(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"));
            toQuery.add(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_VALIDACION"));
            tempParam.put("tipo", toQuery);
            toQuery = new ArrayList();
            toQuery.add(TIPO_REGISTRO_DEFUNCION);
            tempParam.put("tipoRC", toQuery);
            Boolean tipoEventoRc = Boolean.TRUE;
            List<Notas> notasToQuery = new ArrayList<Notas>();
            for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                if (tipoEventoRc) {
                    toQuery = new ArrayList();
                    toQuery.add(tipoAntecedenteNotaRCx.getTipoEventoRCx());
                    tempParam.put("tipoEventoRCx", toQuery);
                    tipoEventoRc = Boolean.FALSE;
                }
                notasToQuery.add(tipoAntecedenteNotaRCx.getCodNota());
            }
            tempParam.put("nota", notasToQuery);
            List<DatosFormularioNota> temp = this.datosFormularioNota.findByAttributeByOrValues(tempParam, null);
            for (DatosFormularioNota datosFormularioNota1 : temp) {
                this.editMap.put(datosFormularioNota1.getCampo(), datosFormularioNota1);
            }
            List<FormularioBloquesPresentados> bloques = null;
            JpaGenericController<FormularioBloquesPresentados> dao
                    = new JpaGenericController<>(FormularioBloquesPresentados.class, JpaGenericController.SRCW);
            boolean mostrarBloque = false;
            for (Notas nota : notasToQuery) {
                if (nota.getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_DOCUMENTO_ANTECEDENTE")))) {
                    mostrarBloque = true;
                }
            }
            int item;
            if (itemString != null) {
                item = Integer.parseInt(itemString);
            } else {
                item = 0;
            }
            bloques = dao.findQuery("FormularioBloquesPresentados.findByFormulario",
                    new String[]{"idItem", "formulario"},
                    item,
                    Integer.parseInt("1")); 

            for (FormularioBloquesPresentados bloque : bloques) {
                if (bloque.getFormularioBloquesPresentadosPK().getDato().equals(tipoDocSeleccionado) && mostrarBloque) {
                    String[] campos = bloque.getCamposEditables().split(",");
                    for (int i = 0; i < campos.length; i++) {
                        DatosFormularioNota test1 = new DatosFormularioNota();
                        test1.setCampo(campos[i]);
                        this.editMap.put(campos[i], test1);
                    }
                }
            }
            List<TipoEventoRCx> tipoEventosRCx = new ArrayList<>();
            tipoEventosRCx.add(new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL));
            tipoEventosRCx.add(new TipoEventoRCx(TIPO_EVENTO_INSCRIPCION));
            List<String> docAntecedentes = new ArrayList<>();
            docAntecedentes.add(tipoDocSeleccionado);
            JpaGenericController<Notas> daoNotas = new JpaGenericController<>(Notas.class);
            notasForCorreccion = daoNotas.findQuery("Notas.findByIdDocAntecedentesRCEventos",
                    new String[]{"tipoRC", "tipoEventosRCx", "codTipoDocAntecedente", "aplica"},
                    "RCD",
                    tipoEventosRCx,
                    docAntecedentes,
                    Boolean.TRUE);
            if (super.notasNuevasList != null) {
                super.notasNuevasList.clear();
            }
            if (super.listadoNotasDTO != null) {
                super.listadoNotasDTO.clear();
            }
            NotasDTO a = new NotasDTO();
            if (listadoNotasDTO == null || listadoNotasDTO.size() == 0) {
                listadoNotasDTO = a.getListNotasDTO(notasForCorreccion);
            }
            if (tipoDocSeleccionado.equals(TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL)) {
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
                setMostrarBloqueJudicial(true);
                setOrdenJudicialSelected(true);
            } else if (tipoDocSeleccionado.equals(TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL)) {
                setMostrarBloqueJudicial(true);
                setSentenciaJudicialSelected(true);
            }

            if (mostrarBloqueJudicial && !this.editMap.containsKey("fechaSetencia")) {
                setRequeridosCamposJudicial(true);
                // HU-86 Comienzo: Se agrega validación con la variable mostrarConfirmacionImprimirBorradorEdicion 
                if (this.getMostrarConfirmacionImprimirBorradorEdicion() && this.editMap.containsKey("numCertificadoDefuncion")) {
                    // HU-86 Fin
                    rcdNuevo.setNumCertificadoDefuncion("");
                }
            }
            String serial = "";
            if(getSerialAReemplazarRCD() != null){
            serial = Utilidades.lpad(getSerialAReemplazarRCD().trim(), LONGITUD_SERIAL_SIRC, "0");
            }
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZA_A"));
            Notas nota74 = notaFacade.find("Notas.findByDescripcionNota", map);
            SimpleDateFormat ddmmyyyy = new SimpleDateFormat("ddMMyyyy");
            nota74.setDescripcionUsuario(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "nota74", serial.replaceAll("\\.", ""), ddmmyyyy.format(fechaInscripcionReemplazo)));
            nota74.setEditable(Boolean.FALSE);
            nota74.setNotForDelete(Boolean.TRUE);
            this.notasNuevasList = new ArrayList<Notas>();
            nota74.setTieneFirma(true);
            notasNuevasList.add(nota74);

            if (this.editMap.containsKey("firmaARuego")) {
                if (this.notasNuevasList == null) {
                    this.notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = this.editMap.get("firmaARuego").getNota();
                this.notasForCorreccionContains(newNota);
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setNotForDelete(Boolean.TRUE);
                newNota.setDescripcionUsuarioMandatory(Boolean.FALSE);
                newNota.setTieneFirma(true);
                this.notasNuevasList.add(newNota);
            }
            if (this.editMap.containsKey("otroComentario")) {
                if (this.notasNuevasList == null) {
                    this.notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = this.editMap.get("otroComentario").getNota();
                this.notasForCorreccionContains(newNota);
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setNotForDelete(Boolean.TRUE);
                newNota.setDescripcionUsuarioMandatory(Boolean.TRUE);
                newNota.setTieneFirma(true);
                this.notasNuevasList.add(newNota);
            }
            if (this.editMap.containsKey("otroMotivoReemplazo")) {
                if (this.notasNuevasList == null) {
                    this.notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = this.editMap.get("otroMotivoReemplazo").getNota();
                this.notasForCorreccionContains(newNota);
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setNotForDelete(Boolean.TRUE);
                newNota.setDescripcionUsuarioMandatory(Boolean.TRUE);
                newNota.setTieneFirma(true);
                this.notasNuevasList.add(newNota);
            }
            if (this.editMap.containsKey("libroDeVarios")) {
                if (this.notasNuevasList == null) {
                    this.notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = this.editMap.get("libroDeVarios").getNota();
                this.notasForCorreccionContains(newNota);
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setNotForDelete(Boolean.TRUE);
                newNota.setDescripcionUsuarioMandatory(Boolean.TRUE);
                newNota.setTieneFirma(true);
                newNota.setDescripcionUsuario(getConfigProperty("NOTA_LIBRO_VARIOS"));
                this.notasNuevasList.add(newNota);
            }
            for (Integer idAntecedenteNota : this.motivosReemplazoSelected) {
                TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx = this.motivosReemplazoDAO.find(idAntecedenteNota);
                Notas notaToAdd = tipoAntecedenteNotaRCx.getCodNota();
                notaToAdd.setNotForDelete(Boolean.TRUE);
                notaToAdd.setEditable(Boolean.FALSE);
                notaToAdd.setTieneFirma(true);
                if (this.notasNuevasList == null) {
                    this.notasNuevasList = new ArrayList<Notas>();
                    this.notasNuevasList.add(notaToAdd);
                } else {
                    Boolean alreadyOnList = Boolean.FALSE;
                    for (Notas notaToCheck : this.notasNuevasList) {
                        if (notaToCheck.getCodNota().equals(notaToAdd.getCodNota())) {
                            alreadyOnList = Boolean.TRUE;
                        }
                    }
                    if (!alreadyOnList) {
                        this.notasNuevasList.add(notaToAdd);
                    }
                }
            }

            JpaGenericController<TipoDocAntecedente> tipoDocAntecedenteFacade
                    = new JpaGenericController<>(TipoDocAntecedente.class);
            TipoDocAntecedente tipoAntecedente = tipoDocAntecedenteFacade.find(tipoDocSeleccionado);
            super.rcdNuevo.setDocAntecedente(tipoAntecedente);

            StringBuilder mensajes = new StringBuilder();
            mensajes.append("test");
            StringBuilder camposInconsistencia = new StringBuilder();
            this.editMap.containsKey("");
            String mensajeError = "";
            if (this.rcdNuevo.getSexo() == null) {

                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.inscrito.sexo");
                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_GENERO);
            } else {
                Predicate<Sexo> validarSexo = (sexo) -> sexo.getCodSexo().equals(this.rcdNuevo.getSexo().getCodSexo());
                if (!validarSelect(this.sexoList, validarSexo)) {
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.inscrito.nosexo");
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_GENERO);
                }
            }

            if (this.rcdNuevo.getTipoDeclarante() == null
                    || !(Objects.equals(this.rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_NATURAL_CHAR) || Objects.equals(this.rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_JURIDICO_CHAR))) {

                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += (getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.denunciante.notipo"));
                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_TIPDECLARANTE);
            } else {
                Predicate<SelectItem> validarDoc = (tipodoc) -> tipodoc.getValue().equals("" + this.rcdNuevo.getTipoDeclarante());
                if (!validarSelect(this.tipoDenunciantes, validarDoc)) {
                    mensajes.append(mensajes.toString().isEmpty() ? "" : ",");
                    mensajes.append("exprcd.error.denunciante.notipo");
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.denunciante.notipo");
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_TIPDECLARANTE);
                }
            }
            if ((Objects.equals(this.rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_NATURAL_CHAR) || Objects.equals(this.rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_JURIDICO_CHAR))
                    && this.rcdNuevo.getTipoDeclaranteJuridico() == null) {
                mensajes.append(mensajes.toString().isEmpty() ? "" : ",");
                mensajes.append("exprcd.val.error.denunciante.nojuridico");
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.val.error.denunciante.nojuridico");
                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_DECLARANTEJ);
            }
            List<TipoDeclaranteJuridicoRCx> pru = this.claseDocumentoDenuncianteJuridico;
            VCClaseDoc claseDoc = new VCClaseDoc();

            if (this.rcdNuevo.getClaseDocIdentidadFallecido() == null) {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.clasedocinscrito");

                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_CLASEDOCI);
            } else if (!this.rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals("")) {

                Predicate<TipoDocRCx> validarDocFallecido = (tipodoc) -> tipodoc.getTipoDoc().getClaseDoc().equals(this.rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc());
                if (!validarSelect(this.claseDocumentosInscrito, validarDocFallecido)) {
                    mensajes.append(mensajes.toString().isEmpty() ? "" : ",");
                    mensajes.append("exprcd.error.errordocinscrito"); 
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.errordocinscrito");

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_CLASEDOCI);
                }
                if (!claseDoc.validarNumDocClaseMax(this.rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(), this.rcdNuevo.getNumDocIdentidadFallecido()).equals("")) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.errordocinscrito");

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_NUMDOCI);
                }
            } else {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.errordocinscrito");

                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_NUMDOCI);
            }

            if (this.rcdNuevo.getClaseDocIdentidadDenunciante() != null) {

                if (!this.rcdNuevo.getClaseDocIdentidadDenunciante().getDescripcion().equals("")) {
                    Predicate<TipoDocRCx> validarDecJuridico = (tipodoc) -> tipodoc.getTipoDoc().getClaseDoc().equals(this.rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc());
                    if (!validarSelect(this.claseDocumentosInscrito, validarDecJuridico)) {
                        mensajes.append(mensajes.toString().isEmpty() ? "" : ",");
                        mensajes.append("exprcd.error.denunciante.clasedoc");
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.error.denunciante.clasedoc");

                        if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCD) >= 0)) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(CI_RCD_CLASEDOCD);
                        }
                    }

                    if (!claseDoc.validarNumDocClaseMax(this.rcdNuevo.getClaseDocIdentidadDenunciante().getDescripcion(), this.rcdNuevo.getNumDocIdentidadDenunciante()).equals("")) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.error.errordocdenunciante");

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_NUMDOCD);
                    }

                }
            }

            List<Pais> p = this.paisList;

            boolean error = false;
            if (this.rcdNuevo.getPaisDefuncion() == null) {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.val.error.nopaisdefuncion");
                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_PAISDEFUNCION);
            } else {
                Predicate<Pais> validaPais = (pais) -> pais.getDescripcion().equals(this.rcdNuevo.getPaisDefuncion().getDescripcion());
                if (!validarSelect(this.paisList, validaPais)) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.val.error.nohaylugardefuncion");

                    if (!(camposInconsistencia.indexOf(CI_RCD_PAISDEFUNCION) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_PAISDEFUNCION);
                    }
                    error = true;
                }
            }
            if (this.rcdNuevo.getDeptoDefuncion() != null) {
                Predicate<Depto> validaDepto = (depto) -> depto.getDescripcion().equals(this.rcdNuevo.getDeptoDefuncion().getDescripcion());
                if (!validarSelect(this.departamentoList, validaDepto)) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.val.error.nodeptodefuncion");
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_DPTODEFUNCION);

                    if (!(camposInconsistencia.indexOf(CI_RCD_DPTODEFUNCION) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_DPTODEFUNCION);
                    }
                    error = true;
                }
            } else {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.val.error.nodeptodefuncion");
                if (!(camposInconsistencia.indexOf(CI_RCD_DPTODEFUNCION) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_DPTODEFUNCION);
                }
            }
            if (this.rcdNuevo.getMpioDefuncion() != null) {
                Predicate<Mpio> validaMpio = (mpio) -> mpio.getDescripcion().equals(this.rcdNuevo.getMpioDefuncion().getDescripcion());
                if (!validarSelect(this.municipioList, validaMpio)) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.val.error.nompiodefuncion");
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_MPIODFUNCION);

                    if (!(camposInconsistencia.indexOf(CI_RCD_MPIODFUNCION) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_MPIODFUNCION);
                    }
                    error = true;
                }

            } else {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.val.error.nompiodefuncion");
                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                camposInconsistencia.append(CI_RCD_MPIODFUNCION);

                if (!(camposInconsistencia.indexOf(CI_RCD_MPIODFUNCION) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_MPIODFUNCION);
                }
            }
            if (error) {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.val.error.nohaylugardefuncion");
            }
            if (rcdNuevo.getFechaDefuncion() == null) {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.inscrito.fchdefuncion");

                if (!(camposInconsistencia.indexOf(CI_RCD_FCHDEFUNCION) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_FCHDEFUNCION);
                }
            } else if (rcdNuevo.getFechaDefuncion().toString().equals("")) {

                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.inscrito.fchdefuncion");
                if (!(camposInconsistencia.indexOf(CI_RCD_FCHDEFUNCION) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_FCHDEFUNCION);
                }
            }

            if (rcdNuevo.getClaseDocIdentidadFallecido() == null) {
                if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCI) >= 0)) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.clasedocinscrito");
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_CLASEDOCI);
                }
            } else if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals("")) {

                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.clasedocinscrito");
                if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCI) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_CLASEDOCI);
                }
            }

            if (rcdNuevo.getClaseDocIdentidadFallecido() != null) {
                if (rcdNuevo.getNumDocIdentidadFallecido() != null) {
                    if (!rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                            && (rcdNuevo.getNumDocIdentidadFallecido().equals(""))) {

                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.error.numdocinscrito");
                        if (!(camposInconsistencia.indexOf(CI_RCD_NUMDOCI) >= 0)) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(CI_RCD_NUMDOCI);
                        }
                    }

                } else {
                    if (rcdNuevo.getNumDocIdentidadFallecido() == null) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.error.numdocinscrito");
                        if (!(camposInconsistencia.indexOf(CI_RCD_NUMDOCI) >= 0)) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(CI_RCD_NUMDOCI);
                        }
                    }

                }
            } else if (rcdNuevo.getNumDocIdentidadFallecido() == null) {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.numdocinscrito");
                if (!(camposInconsistencia.indexOf(CI_RCD_NUMDOCI) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_NUMDOCI);
                }
            }

            if (rcdNuevo.getClaseDocIdentidadFallecido() != null) {
                if (rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                        && !(rcdNuevo.getNumDocIdentidadFallecido().equals(""))) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.errorclasedocinscrito");
                    if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCI) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_CLASEDOCI);
                    }
                }

            }

            if (rcdNuevo.getClaseDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadFallecido() != null) {
                if (!rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                        && (rcdNuevo.getNumDocIdentidadFallecido().equals(""))) {
                    if (!(camposInconsistencia.indexOf(CI_RCD_NUMDOCI) >= 0)) {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.error.numdocinscrito");
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_NUMDOCI);
                    }
                }

            }

            if (rcdNuevo.getApellido1Fallecido() != null) {
                if (rcdNuevo.getApellido1Fallecido().equals("")) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.inscrito.apellido1");
                    if (!(camposInconsistencia.indexOf(CI_RCD_APELLIDO1I) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_APELLIDO1I);
                    }
                }
            } else {

                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.inscrito.apellido1");
                if (!(camposInconsistencia.indexOf(CI_RCD_APELLIDO1I) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_APELLIDO1I);
                }
            }

            if (rcdNuevo.getNombre1Fallecido() != null) {
                if (rcdNuevo.getNombre1Fallecido().equals("")) {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.inscrito.nombre1");
                    if (!(camposInconsistencia.indexOf(CI_RCD_NOMBRE1I) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_NOMBRE1I);
                    }
                }
            } else {
                mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "exprcd.error.inscrito.nombre1");
                if (!(camposInconsistencia.indexOf(CI_RCD_NOMBRE1I) >= 0)) {
                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(CI_RCD_NOMBRE1I);
                }
            }

            if (rcdNuevo.getTipoDeclarante() != null) {
                if (rcdNuevo.getTipoDeclarante().equals("")) {

                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.error.denunciante.tipo");
                    if (!(camposInconsistencia.indexOf(CI_RCD_TIPDECLARANTE) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_TIPDECLARANTE);
                    }
                }
            }

            if (Objects.equals(rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_NATURAL_CHAR)
                    || Objects.equals(rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_JURIDICO_CHAR)) {
                if (rcdNuevo.getTipoDeclaranteJuridico() != null) {
                    if (rcdNuevo.getTipoDeclaranteJuridico().getDescripcion() != null) {
                        if ((rcdNuevo.getTipoDeclarante() + "").equals(TIPO_DECLARANTE_JURIDICO)
                                && (rcdNuevo.getTipoDeclaranteJuridico().getDescripcion().equals(""))) {

                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.val.error.denunciante.juridico");
                            if (!(camposInconsistencia.indexOf(CI_RCD_DECLARANTEJ) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_DECLARANTEJ);
                            }
                        }
                    } else {
                        mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                        mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.denunciante.juridico");
                        if (!(camposInconsistencia.indexOf(CI_RCD_DECLARANTEJ) >= 0)) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(CI_RCD_DECLARANTEJ);
                        }
                    }

                } else {
                    mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                    mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcd.val.error.denunciante.juridico");
                    if (!(camposInconsistencia.indexOf(CI_RCD_DECLARANTEJ) >= 0)) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(CI_RCD_DECLARANTEJ);
                    }
                }

            }

            if (Objects.equals(rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_NATURAL_CHAR)
                    || Objects.equals(rcdNuevo.getTipoDeclarante(), TIPO_DECLARANTE_JURIDICO_CHAR)) {
                if ((rcdNuevo.getTipoDeclarante() + "").equals(TIPO_DECLARANTE_NATURAL)) {

                    if (rcdNuevo.getClaseDocIdentidadDenunciante() != null) {
                        if (rcdNuevo.getClaseDocIdentidadDenunciante().getDescripcion().equals("")) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.error.denunciante.clasedoc");
                            if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCD) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_CLASEDOCD);
                            }
                        }
                    }

                    if (rcdNuevo.getApellido1Denunciante() != null) {
                        if (rcdNuevo.getApellido1Denunciante().equals("")) {

                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.val.error.denunciante.apellido1");
                            if (!(camposInconsistencia.indexOf(CI_RCD_APELLIDO1D) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_APELLIDO1D);
                            }
                        }
                    }

                    if (rcdNuevo.getNombre1Denunciante() != null) {
                        if (rcdNuevo.getNombre1Denunciante().equals("")) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.val.error.denunciante.nombre1");
                            if (!(camposInconsistencia.indexOf(CI_RCD_NOMBRE1D) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_NOMBRE1D);
                            }
                        }
                    }

                    if (rcdNuevo.getClaseDocIdentidadDenunciante() != null) {
                        if (rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                                && (rcdNuevo.getNumDocIdentidadDenunciante().equals(""))) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.error.denunciante.numdoc");
                            if (!(camposInconsistencia.indexOf(CI_RCD_NUMDOCD) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_NUMDOCD);
                            }
                        }
                    }

                    if (rcdNuevo.getClaseDocIdentidadDenunciante() != null) {
                        if (rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                                && !(rcdNuevo.getNumDocIdentidadDenunciante().equals(""))) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");

                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.error.denunciante.errorclasedoc");
                            if (!(camposInconsistencia.indexOf(CI_RCD_CLASEDOCD) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(CI_RCD_CLASEDOCD);
                            }
                        }
                    }
                }
            }

            if (rcdNuevo.getTipoDeclaranteJuridico() != null) {
                //añadir condicional
                if (rcdNuevo.getTipoDeclaranteJuridico().getDescripcion() != null) {
                    if (rcdNuevo.getTipoDeclaranteJuridico().getDescripcion().equals(TIPO_DECLARANTE_NATURAL)) {
                        if (rcdNuevo.getClaseDocIdentidadTestigo2().getDescripcion().equals("")) {
                            mensajeError += (mensajeError.length() > 0 ? "<br/>" : "");
                            mensajeError += getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.error.testigo2.clasedoc");
                            if (!(camposInconsistencia.indexOf(PropertyGetter.getConfigProperty("CI_RCD_CLASEDOCT2")) >= 0)) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCD_CLASEDOCT2"));
                            }
                        }
                    }
                }
            }

            if (!camposInconsistencia.toString().equals("")) {
                mensajesConfirmacion = mensajeError;
                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesInconsistencias");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidacionesNotas();");
            }

            this.rcdNuevo.setCamposInconsistencia(camposInconsistencia.toString());
            LOG.log(Level.INFO, "INCONSISTENCIAS:: {0} ", camposInconsistencia.toString());

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Valida si entre los valores de una lista determinada se ha seleccionado
     * el un objeto que exista en dicha lista.
     *
     * @param condicion a validar.
     * @param lista a validar.
     * @return boolean bandera del resultado de la validación.
     */
    public <T> boolean validarSelect(List<T> lista, Predicate<T> condicion) {
        boolean existe = false;

        for (T objecto : lista) {
            if (condicion.test(objecto)) {
                existe = true;
                break;
            }
        }
        return existe;
    }

    /**
     * Método para corrección de notas.
     *
     * @param nota a agregar.
     */
    private void notasForCorreccionContains(Notas nota) {
        if (this.getNotasForCorreccion() != null) {
            if (!notasForCorreccion.contains(nota)) {
                this.getNotasForCorreccion().add(nota);
            }
        } else {
            this.notasForCorreccion = new ArrayList<Notas>();
        }
    }

    /**
     * Valida si entre los tipos de notas seleccionadas se ha seleccionado el
     * libro de varios en cuyo caso cambia el estado de las variables.
     */
    public void validarVistaLibroVarios() {
        try {
            if (tipoDocSeleccionado.equals(TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL)) {
                Map<String, List> tempParam = new HashMap<>();
                tempParam.clear();
                //Quitar la nota de libro de varios
                if (listadoNotasDTO != null) {
                    for (NotasDTO n : listadoNotasDTO) {
                        if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)
                                && n.isSeleccionado()) {
                            activaLibroVarios = true;
                            break;
                        }
                    }
                }
            }
            this.numeroPestanias = activaLibroVarios ? 10 : 9;

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }

    }
    
    /**
     * Prepara y actualiza los datos para la grabación de reemplazo RCD.
     * @return 
     */
    public boolean grabarActualizar() {
        List<Notas> notas = notasNuevasList;
        int num = notasNuevasList.size();
        for (int i = 0; i < num; i++) {
            if (notas != null && !notas.isEmpty()) {
                String tempNotasConfirmar = PropertyGetter.getConfigProperty("NOTAS_REEMPLAZO_D_CONFIRMAR");
                List<String> notasConfirmar = Arrays.asList(tempNotasConfirmar.split(","));
                for (Notas n : notas) {
                    if (notasConfirmar.contains(n.getCodNota().toString())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Prepara y actualiza los datos para la grabación de reemplazo RCD.
     */
    public void actualizar() {
        grabarRegistro = true;
        if("libroVarios".equals(pestaniaTemporal)){
            numeroActual = 10;
        }
        if("imprimirBorrador".equals(pestaniaTemporal)){
            numeroActual = 9;
        }
        pestaniaProxima = pestaniaTemporal;
        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        boolean registroGrabado = false;
        ReemplazoRCD procesos = new ReemplazoRCD(locale, oficinaUsuario, usuario);
        String tipoDeclaranteJuridico = "";
        List<TipoDeclaranteJuridico> declarantesJuridicos = new ArrayList<>();
        String ipAddress = super.getIpClient();
        fechaDefuncion = formatterDate.format(rcdNuevo.getFechaDefuncion());
        //instancia para el nuevo registro
        Rcd rcd = new Rcd();

        try {
            //verificar el origen del serial a reemplazar
            if (instancia.equals("rcd")) {
                //actualizar el registro existente 
                Date fechaInscripciond = fechaInscripcionOri != null && !fechaInscripcionOri.isEmpty()
                        ? DateOperations.getFecha(fechaInscripcionOri, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                        : null;
                Rcd registro = procesos.buscarSerialRCD(serialAReemplazarRCD, fechaInscripciond);
                Estados estado = new Estados(TIPO_EVENTO_INSCRIPCION);
                registro.setEstadoProceso(estado);
                registro.setFechaYHoraGrabacion(new Date());
                registro.setUsuario(usuario);
                registro.setFechaAnulacion(new Date());
                registro.setUsuarioAnulacion(usuario);
                procesos.grabarRcd(registro, false);
            } else {
                SircRCD registro = procesos.buscarSerialSIRCRCD(serialAReemplazarRCD, DateOperations.getFecha(fechaInscripcionOri, DateOperations.DATE_FORMAT_DD_MM_YYYY));
                if (registro != null && registro.getCodOficina() != null) {
                    rcd.setCodOficinaRCD(new Oficina(registro.getCodOficina()));
                }
                //verificar si el serial se encuentra en la tabla actualizacionesSIRC
                ActualizacionesSirc actSirc = new ActualizacionesSirc();
                Date fechaInscripcionDate = DateOperations.getFecha(fechaInscripcionOri, DateOperations.DATE_FORMAT_DD_MM_YYYY);
                actSirc = procesos.buscarSerialActualizacionesSirc(serialAReemplazarRCD, fechaInscripcionDate);
                //si no existe el registro lo crea
                if (actSirc != null) {
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(TIPO_EVENTO_INSCRIPCION));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL);
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(usuario);
                    procesos.grabarActualizacionesSirc(actSirc, false);
                    setRegistroNuevo(false);
                } else {
                    actSirc = new ActualizacionesSirc();
                    actSirc.setCodOficina(oficinaUsuario.getCodOficina());
                    actSirc.setTipoRC(TIPO_REGISTRO_DEFUNCION);
                    actSirc.setSerial(serialAReemplazarRCD);
                    actSirc.setFechaInscripcion(fechaInscripcionDate);
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(TIPO_EVENTO_INSCRIPCION));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL);
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(usuario);
                    procesos.grabarActualizacionesSirc(actSirc, true);
                    setRegistroNuevo(true);
                }

            }

            //actualizar datos y grabar el nuevo registro
            rcd.setSerial(null);
            rcd.setTipoEventoRCx(new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL));
            rcd.setEstadoProceso(estadosFacade.find(ESTADO_GRABADO));
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            rcd.setFechaInscripcion(sdf.parse(getFechaFormateada()));

            if (rcdOld != null && rcdNuevo != null) {
                if (rcdNuevo.getClaseDocIdentidadFallecido() != null && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null
                        && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadFallecido(rcdNuevo.getClaseDocIdentidadFallecido());
                }
                if (rcdNuevo.getClaseDocIdentidadFallecido() != null && rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc() != null) {
                    rcd.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc(), rcdNuevo.getNumDocIdentidadFallecido()));
                } else {
                    rcd.setNumDocIdentidadFallecido(rcdNuevo.getNumDocIdentidadFallecido());
                }
                rcd.setApellido1Fallecido(rcdNuevo.getApellido1Fallecido());
                rcd.setApellido2Fallecido(rcdNuevo.getApellido2Fallecido());
                rcd.setNombre1Fallecido(rcdNuevo.getNombre1Fallecido());
                rcd.setNombre2Fallecido(rcdNuevo.getNombre2Fallecido());

                if (rcdNuevo.getParticulaFallecido() != null && !rcdNuevo.getParticulaFallecido().isEmpty()) {
                    rcd.setParticulaFallecido(rcdNuevo.getParticulaFallecido());
                }
                if (rcd.getParticulaFallecido() == null) {
                    rcd.setParticulaFallecido("0");
                }
                
                if (rcdNuevo.getSexo() != null && rcdNuevo.getSexo().getCodSexo()!= null && !rcdNuevo.getSexo().getCodSexo().isEmpty()) {
                    rcd.setSexo(new Sexo(rcdNuevo.getSexo().getCodSexo()));
                }
                if (rcdNuevo.getTipoDeclarante() != null) {
                    rcd.setTipoDeclarante(rcdNuevo.getTipoDeclarante());
                }
                if (rcdNuevo.getTipoDeclaranteJuridico() == null) {
                    if (rcdNuevo.getClaseDocIdentidadDenunciante() != null && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
                        rcd.setClaseDocIdentidadDenunciante(rcdNuevo.getClaseDocIdentidadDenunciante());
                    }
                    if (rcdNuevo.getNumDocIdentidadDenunciante() != null && !rcdNuevo.getNumDocIdentidadDenunciante().isEmpty()) {
                        if (rcdNuevo.getClaseDocIdentidadDenunciante() != null) {
                            rcd.setNumDocIdentidadDenunciante(valNumDoc.completarNumDoc(rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc(), rcdNuevo.getNumDocIdentidadDenunciante()));
                        } else {
                            rcd.setNumDocIdentidadDenunciante(rcdNuevo.getNumDocIdentidadDenunciante());
                        }
                    }
                    if (rcdNuevo.getApellido1Denunciante() != null && !rcdNuevo.getApellido1Denunciante().isEmpty()) {
                        rcd.setApellido1Denunciante(rcdNuevo.getApellido1Denunciante());
                    }
                    if (rcdNuevo.getApellido2Denunciante() != null && !rcdNuevo.getApellido2Denunciante().isEmpty()) {
                        rcd.setApellido2Denunciante(rcdNuevo.getApellido2Denunciante());
                    }
                    if (rcdNuevo.getNombre1Denunciante() != null && !rcdNuevo.getNombre1Denunciante().isEmpty()) {
                        rcd.setNombre1Denunciante(rcdNuevo.getNombre1Denunciante());
                    }
                    if (rcdNuevo.getNombre2Denunciante() != null && !rcdNuevo.getNombre2Denunciante().isEmpty()) {
                        rcd.setNombre2Denunciante(rcdNuevo.getNombre2Denunciante());
                    }
                    if (rcdNuevo.getParticulaDenunciante() != null && !rcdNuevo.getParticulaDenunciante().isEmpty()) {
                        rcd.setParticulaDenunciante(rcdNuevo.getParticulaDenunciante());
                    }
                    if (rcd.getParticulaDenunciante() == null) {
                        rcd.setParticulaDenunciante("0");
                    }
                }

                if (rcd.getParticulaDenunciante() == null) {
                    rcd.setParticulaDenunciante("0");
                }
                if (rcdNuevo.getClaseDocIdentidadTestigo1() != null && rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadTestigo1(rcdNuevo.getClaseDocIdentidadTestigo1());
                }
                if (rcdNuevo.getClaseDocIdentidadTestigo1() != null) {
                    rcd.setNumDocIdentidadTestigo1(valNumDoc.completarNumDoc(rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo1()));
                } else {
                    rcd.setNumDocIdentidadTestigo1(rcdNuevo.getNumDocIdentidadTestigo1());
                }
                if (rcdNuevo.getClaseDocIdentidadTestigo2()!= null && rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadTestigo2(rcdNuevo.getClaseDocIdentidadTestigo2());
                }
                if (rcdNuevo.getClaseDocIdentidadTestigo2() != null) {
                    rcd.setNumDocIdentidadTestigo2(valNumDoc.completarNumDoc(rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc(), rcdNuevo.getNumDocIdentidadTestigo2()));
                } else {
                    rcd.setNumDocIdentidadTestigo2(rcdNuevo.getNumDocIdentidadTestigo2());
                }

                if (rcdOld.getSexo() != null) {
                    if (!rcdOld.getSexo().equals(rcdNuevo.getSexo())) {
                        rcd.setInconsistenciaSexo(true);
                    }
                }

                if (rcdNuevo.getClaseDocIdentidadTestigo1() != null && rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadTestigo1(new ClaseDoc(rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc()));
                }
                if (rcd.getClaseDocIdentidadTestigo1() != null && rcd.getClaseDocIdentidadTestigo1().getClaseDoc()!= null) {
                    if (rcd.getNumDocIdentidadTestigo1() == null) {
                        rcd.setNumDocIdentidadTestigo1("");
                        rcdNuevo.setApellido1Testigo1("");
                        rcdNuevo.setApellido2Testigo1("");
                        rcdNuevo.setNombre1Testigo1("");
                        rcdNuevo.setNombre2Testigo1("");
                        rcdNuevo.setParticulaTestigo1("");
                    }
                    rcd.setNumDocIdentidadTestigo1(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1()));
                } else {
                    rcd.setNumDocIdentidadTestigo1(rcdNuevo.getNumDocIdentidadTestigo1());
                }
                rcd.setApellido1Testigo1(rcdNuevo.getApellido1Testigo1());
                rcd.setApellido2Testigo1(rcdNuevo.getApellido2Testigo1());
                rcd.setNombre1Testigo1(rcdNuevo.getNombre1Testigo1());
                rcd.setNombre2Testigo1(rcdNuevo.getNombre2Testigo1());

                if (rcdNuevo.getParticulaTestigo1() != null && !rcdNuevo.getParticulaTestigo1().isEmpty()) {
                    rcd.setParticulaTestigo1(rcdNuevo.getParticulaTestigo1());
                }
                if (rcd.getParticulaTestigo1() == null) {
                    rcd.setParticulaTestigo1("0");
                }
                if (rcdNuevo.getClaseDocIdentidadTestigo2() != null && rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc() != null && !rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadTestigo2(new ClaseDoc(rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc()));
                }
                if (rcd.getClaseDocIdentidadTestigo2() != null && rcd.getClaseDocIdentidadTestigo2().getClaseDoc() != null) {
                    if (rcd.getNumDocIdentidadTestigo2() == null) {
                        rcd.setNumDocIdentidadTestigo2("");
                        rcdNuevo.setApellido1Testigo2("");
                        rcdNuevo.setApellido2Testigo2("");
                        rcdNuevo.setNombre1Testigo2("");
                        rcdNuevo.setNombre2Testigo2("");
                        rcdNuevo.setParticulaTestigo2("");
                    }
                    rcd.setNumDocIdentidadTestigo2(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2()));
                } else {
                    rcd.setNumDocIdentidadTestigo2(rcdNuevo.getNumDocIdentidadTestigo2());
                }
                rcd.setApellido1Testigo2(rcdNuevo.getApellido1Testigo2());
                rcd.setApellido2Testigo2(rcdNuevo.getApellido2Testigo2());
                rcd.setNombre1Testigo2(rcdNuevo.getNombre1Testigo2());
                rcd.setNombre2Testigo2(rcdNuevo.getNombre2Testigo2());

                if (rcdNuevo.getParticulaTestigo2() != null && !rcdNuevo.getParticulaTestigo2().isEmpty()) {
                    rcd.setParticulaTestigo2(rcdNuevo.getParticulaTestigo2());
                }
                if (rcd.getParticulaTestigo2() == null) {
                    rcd.setParticulaTestigo2("0");
                }

                //lugar de defunción
                if (rcdNuevo.getPaisDefuncion() != null && rcdNuevo.getPaisDefuncion().getCodPais() != null) {
                    rcd.setPaisDefuncion(new Pais(rcdNuevo.getPaisDefuncion().getCodPais()));
                }
                if (rcdNuevo.getDeptoDefuncion() != null && rcdNuevo.getDeptoDefuncion().getCodDepto() != null) {
                    rcd.setDeptoDefuncion(new Depto(rcdNuevo.getDeptoDefuncion().getCodDepto()));
                }
                if (rcdNuevo.getMpioDefuncion() != null && rcdNuevo.getMpioDefuncion().getCodMpio() != null) {
                    rcd.setMpioDefuncion(new Mpio(rcdNuevo.getMpioDefuncion().getCodMpio()));
                }
                if (rcdNuevo.getCorregDefuncion() != null) {
                    rcd.setCorregDefuncion(new Correg(rcdNuevo.getCorregDefuncion().getCodCorreg()));
                }

                if (rcdNuevo.getPaisDefuncion() != null) {
                    if (rcdNuevo.getDeptoDefuncion() == null) {
                        rcd.setDeptoDefuncion(new Depto(Short.parseShort("0")));
                    }
                }
                if(fechaDefuncion!= null){
                rcd.setFechaDefuncion(DateOperations.getFecha(fechaDefuncion, "dd/MM/yyyy"));
                }

                if (rcdNuevo.getHoraDefuncion() != null) {
                    rcd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + horaDefuncion + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
                }

                if (rcdNuevo.getNombresInspector() != null) {
                    rcd.setNombresInspector(rcdNuevo.getNombresInspector());
                } else {
                    rcd.setNombresInspector("");
                }
                if (rcdNuevo.getNombresFuncionario() != null){
                    rcd.setNombresFuncionario(rcdNuevo.getNombresFuncionario());
                }else{
                    rcd.setNombresFuncionario("");
                }
                if (rcdNuevo.getCargoInspector() != null) {
                    rcd.setCargoInspector(rcdNuevo.getCargoInspector());
                } else {
                    rcd.setCargoInspector("");
                }
                if (rcdNuevo.getJuzgado() != null) {
                    rcd.setJuzgado(rcdNuevo.getJuzgado());
                } else {
                    rcd.setJuzgado("");
                }
                if (rcdNuevo.getFechaSentencia() != null) {
                    rcd.setFechaSentencia(DateOperations.getFecha(formatterDate.format(rcdNuevo.getFechaSentencia()), "dd/MM/yyyy"));
                } else {
                    rcd.setFechaSentencia(null);
                }
                if (rcdNuevo.getNumCertificadoDefuncion() != null) {
                    rcd.setNumCertificadoDefuncion(rcdNuevo.getNumCertificadoDefuncion());
                } else {
                    rcd.setNumCertificadoDefuncion("");
                }
                if (rcdNuevo.getNombresFuncionario() != null) {
                    rcd.setNombresFuncionario(rcdNuevo.getNombresFuncionario());
                } else {
                    rcd.setNombresFuncionario("");
                }

                if (rcdNuevo.getCargoFuncionario() != null) {
                    rcd.setCargoFuncionario(rcdNuevo.getCargoFuncionario());
                } else {
                    rcd.setCargoFuncionario("");
                }

                rcd.setCodOficinaRCD(oficinaUsuario);
                rcd.setCodOficinaAutorizaRCD(rcdNuevo.getCodOficinaAutorizaRCD());
                rcd.setNombresFuncionarioAutoriza(rcdNuevo.getNombresFuncionarioAutoriza());

                rcdNuevo.setNotas("");
                validaNotasTabla();
                rcd.setNotas(rcdNuevo.getNotas());
                rcd.setNotasIRG(rcdNuevo.getNotasIRG());

                //Declarantes Jurídicos
                JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                        = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);

                List<TipoDeclaranteJuridicoRCx> lista = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                        new String[]{"tipoRC", "tipoEventoRCx"},
                        TIPO_REGISTRO_DEFUNCION,
                        TIPO_EVENTO_REEMPLAZO_SERIAL);

                for (TipoDeclaranteJuridicoRCx t : lista) {
                    declarantesJuridicos.add(t.getTipoDeclaranteJuridico());
                }

                if (rcdNuevo.getTipoDeclaranteJuridico() != null) {
                    tipoDeclaranteJuridico = rcdNuevo.getTipoDeclaranteJuridico().toString();
                    rcd.setTipoDeclaranteJuridico(rcdNuevo.getTipoDeclaranteJuridico());
                }

                List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());

                if (notas != null && !notas.isEmpty()) {
                    String tempNotasConfirmar = PropertyGetter.getConfigProperty("NOTAS_REEMPLAZO_D_CONFIRMAR");
                    List<String> notasConfirmar = Arrays.asList(tempNotasConfirmar.split(","));
                    String notaCorreccionDeclarante = PropertyGetter.getConfigProperty("NOTA_CORRECCION_DECLARANTE");
                    boolean tieneNotaDeclarante = false;
                    for (Notas n : notas) {
                        if (notasConfirmar.contains(n.getCodNota().toString())) {
                            break;
                        }

                        if (String.valueOf(n.getCodNota()).equalsIgnoreCase(notaCorreccionDeclarante.trim())) {
                            tieneNotaDeclarante = true;
                        }
                    }

                    if (!tieneNotaDeclarante && rcd.getTipoDeclaranteJuridico() != null) {
                        boolean esta = false;

                        for (TipoDeclaranteJuridico t : declarantesJuridicos) {
                            if (t.getCodTipoDeclaranteJuridico().trim().equalsIgnoreCase(tipoDeclaranteJuridico.trim())) {
                                esta = true;
                                break;
                            }
                        }

                        if (!esta) {
                            JpaGenericController<TipoDeclaranteJuridico> daoD
                                    = new JpaGenericController<>(TipoDeclaranteJuridico.class);

                            TipoDeclaranteJuridico tDJ = daoD.find(tipoDeclaranteJuridico.toUpperCase());

                            if (tDJ != null) {
                                declarantesJuridicos.add(tDJ);
                            }
                        }
                    }
                }

                rcd.setDocAntecedente(rcdNuevo.getDocAntecedente());

                rcd.setInconsistenciaNombresInscrito(rcdNuevo.getInconsistenciaNombresInscrito());
                if (rcd.getInconsistenciaNombresInscrito() == null) {
                    rcd.setInconsistenciaNombresInscrito(false);
                }
                rcd.setInconsistenciaNombresDenunciante(rcdNuevo.getInconsistenciaNombresDenunciante());
                if (rcd.getInconsistenciaNombresDenunciante() == null) {
                    rcd.setInconsistenciaNombresDenunciante(false);
                }
                rcd.setInconsistenciaNombresTestigo1(rcdNuevo.getInconsistenciaNombresTestigo1());
                if (rcd.getInconsistenciaNombresTestigo1() == null) {
                    rcd.setInconsistenciaNombresTestigo1(false);
                }
                rcd.setInconsistenciaNombresTestigo2(rcdNuevo.getInconsistenciaNombresTestigo2());
                if (rcd.getInconsistenciaNombresTestigo2() == null) {
                    rcd.setInconsistenciaNombresTestigo2(false);
                }
                rcd.setCamposInconsistencia(rcdNuevo.getCamposInconsistencia());

                rcd.setInconsistenciaSexo(rcdNuevo.getInconsistenciaSexo());
                if (rcd.getInconsistenciaSexo() == null) {
                    rcd.setInconsistenciaSexo(false);
                }
            }
            rcd.setIpUsuario(ipAddress);
            rcd.setUsuario(usuario);
            rcd.setFechaYHoraGrabacion(new Date());
            registroGrabado = procesos.grabarRcd(rcd, true);

            if (registroGrabado) {
                rcdNuevo = rcd;
                if (!iniciarLibroVarios()) {
                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "rercd.grabacion.ok");
                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidaciones();");
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rercd.error.validarformulario", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Prepara e inicializa la funcionalidad de libro de varios.
     *
     * @return Boolean bandera del resultado de la validación.
     */
    public Boolean iniciarLibroVarios() {

        if (!activaLibroVarios) {
            //verificar si el registro tiene libro de varios
            List<Notas> notas = new ArrayList<>(NotaParser.stringToNotas(rcdNuevo.getNotas()));

            //Quitar la nota de libro de varios
            for (Notas nota : notas) {
                if (nota.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                    activaLibroVarios = true;
                    break;
                }
            }
        }

        if (!activaLibroVarios) {
            return false;
        }else{
        //cambiar el estado del registro
        actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));
        return true;
        }
    }

    /**
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo
     * @param digitos
     * @return String con el código con la longitud ajustada
     */
    public String ajustarLongitud(String codigo, String digitos) {

        Integer longitud = Integer.valueOf(digitos) - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }

    /**
     * Realiza la asiganacion de paramétros del Jasper y lo muestra.
     *
     * @param descargar si es para ver borrador falso y para imprimir true.
     * @return Map<String, Object> Con información relacionada al reporte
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

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                        String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                        String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                DateOperations.DATE_FORMAT_DDMMYYYY,
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);

                        n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                    }
                }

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
            LOG.log(Level.INFO, "ReemplazoRCD - NOTAS: {0} ", notasString);
            LOG.log(Level.INFO, "ReemplazoRCD - Notas length: {0} ", notasString.length());
            this.setSizeNota(notasString.length());
        } else {
            parameters.put("NOTAS_STRING", "");
        }
        parameters.put("notas", rcdNuevo.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcdNuevo.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcdNuevo.getNotas()).size()));

        //Oficina 
        Oficina oficina = (Oficina) super.getFromSession("oficina");
        this.getRcdNuevo().setCodOficinaRCD(oficina);
        parameters.put("idRC", (rcdNuevo.getIdRCD() != null) ? rcdNuevo.getIdRCD() : "");
        parameters.put("codOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getCodOficina() != null) ? rcdNuevo.getCodOficinaRCD().getCodOficina() : "");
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
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);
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
            parameters.put("minutosDefuncion", minuto);
        }
        //Datos de la Defunción
        parameters.put("paisDefuncion", rcdNuevo.getPaisDefuncion() != null ? rcdNuevo.getPaisDefuncion().getDescripcion() : "");
        parameters.put("codDptoDefuncion", rcdNuevo.getDeptoDefuncion() != null ? rcdNuevo.getDeptoDefuncion().getCodDepto().intValue() : 0);
        parameters.put("deptoDefuncion", rcdNuevo.getDeptoDefuncion() != null ? rcdNuevo.getDeptoDefuncion().getDescripcion() : "");
        parameters.put("mpioDefuncion", rcdNuevo.getMpioDefuncion() != null ? rcdNuevo.getMpioDefuncion().getDescripcion() : "");
        parameters.put("codCorreg", rcdNuevo.getCorregDefuncion() != null ? rcdNuevo.getCorregDefuncion().getCodCorreg() : 0);
        parameters.put("corregDefuncion", rcdNuevo.getCorregDefuncion() != null ? rcdNuevo.getCorregDefuncion().getDescripcion() : "");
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
        //Tipo de Evento ;
        parameters.put("tipoEventoRCx", TIPO_EVENTO_REEMPLAZO_SERIAL != null ? TIPO_EVENTO_REEMPLAZO_SERIAL : "");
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
        LOG.log(Level.INFO, "ReemplazoRCD - {0} - Generacionn Borrador - Generar - Inicia.", super.getUserLogin());
        GenericPrinterManger.generatePDF(parameters, requestContextPath, outPathPdf, reportName, outNameFile, false);
        LOG.log(Level.INFO, "ReemplazoRCD - {0} - Generacion Borrador - Generar - Fin.", super.getUserLogin());
        this.linkReportePDF = "rpt/preview/".concat(outNameFile).concat(".pdf");
        setLinkReportePDF(linkReportePDF);
        return parameters;
    }

    /**
     * Valida la cantidad de caracteres permitido en el espacio de notas.
     *
     * @param NotaSize
     * @return boolean valor de la validacion.
     */
    public boolean validarMaxCaracteresNotas(int NotaSize) {
        boolean continuaGrabacion = true;
        if (!NotasUtilities.isLogitudPermitidaNota("rcd", NotaSize)) {
            continuaGrabacion = false;
            mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "comunes.superar.caractreres", NotasUtilities.numCaracteresExcedente("rcd", NotaSize));
            RequestContext.getCurrentInstance().update("formularioRCX:idNotasConfirmacion");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("modalNotasCaracteres();");
            
        }
        return continuaGrabacion;
    }

    /**
     * Valida las notas a presentar en el borrador y prepara el string notas
     *
     * @return boolean valor de la validacion(true si la tabla de notas es
     * valida).
     */
    public boolean validaNotasTabla() {
        try {
            rcdNuevo.setNotas("");
            this.controlGeneral = new VCRCGeneral();
            int notasSel = 0;
            String serial = Utilidades.lpad((getSerialAReemplazarRCD() + "").trim(), LONGITUD_SERIAL_SIRC, "0");
            SimpleDateFormat ddmmyyyy = new SimpleDateFormat(DateOperations.DATE_FORMAT_DDMMYYYY);
            Map<String, Object> map = new HashMap<>();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZA_A"));
            Notas nota74 = new Notas();
            nota74 = notaFacade.find("Notas.findByDescripcionNota", map);
            nota74.setDescripcionUsuario(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "nota74", serial.replaceAll("\\.", ""), ddmmyyyy.format(fechaInscripcionReemplazo)));
            nota74.setEditable(Boolean.FALSE);
            nota74.setTieneFirma(true);
            nota74.setNotForDelete(Boolean.TRUE);
            this.notasNuevasList = new ArrayList<>();
            nota74.setTieneFirma(true);
            notasNuevasList.add(nota74);
            List<Notas> notasOrganizadas = controlGeneral.getListadoNotasFormularioDocAntecedente(itemString, tipoDocSeleccionado);

            Map<String, List> tempParam = new HashMap<>();
            tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
            List<TipoAntecedenteNotaRCx> toFind = this.motivosReemplazoDAO.findByAttributeByOrValues(tempParam, null);
            List<TipoAntecedenteNotaRCx> toFindOrdenado = new ArrayList<>();
            ddmmyyyy = new SimpleDateFormat(DateOperations.DATE_FORMAT_DDMMYYYY);

            for (int i = 0; i < notasOrganizadas.size(); i++) {
                for (int j = 0; j < toFind.size(); j++) {
                    if (notasOrganizadas.get(i).getCodNota().equals(toFind.get(j).getCodNota().getCodNota())) {
                        toFindOrdenado.add(toFind.get(j));
                    }
                }
            }

            boolean primeraNota = true;
            boolean primeraNotaMotivo = false;
            for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFindOrdenado) {
                if ((!Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), OTRO_COMENTARIO)
                        && !Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), CORRECCION_CLASE_DE_DEFUNCION)
                        && !Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), OTRO_MOTIVO_DE_REEMPLAZO)
                        && !Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), CORRECCION_NACIONALIDAD))
                        && primeraNota == true) {
                    Notas nota = new Notas();
                    nota.setCodNota(tipoAntecedenteNotaRCx.getCodNota().getCodNota());
                    nota.setDescripcionNota(null);
                    nota.setDescripcionUsuario(null);
                    nota.setTieneFirma(true);
                    nota.setFechaDeRegistro(ddmmyyyy.format(fechaInscripcionReemplazo));

                    nota.setEditable(true);
                    nota.setDescripcionUsuarioMandatory(true);
                    notasNuevasList.add(nota);
                    String lo = NotaParser.notaToString(notasNuevasList);
                } else if (Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), OTRO_COMENTARIO)  
                        || Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), CORRECCION_CLASE_DE_DEFUNCION)
                        || Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), OTRO_MOTIVO_DE_REEMPLAZO)
                        || Objects.equals(tipoAntecedenteNotaRCx.getCodNota().getCodNota(), CORRECCION_NACIONALIDAD)) {
                    if (primeraNota == true) {
                        primeraNotaMotivo = true;
                    }
                } else {
                    Notas nota = new Notas();
                    nota.setCodNota(tipoAntecedenteNotaRCx.getCodNota().getCodNota());
                    nota.setDescripcionNota(null);
                    nota.setDescripcionUsuario(null);

                    nota.setNotForDelete(true);
                    nota.setTieneFirma(true);

                    nota.setEditable(true);
                    nota.setDescripcionUsuarioMandatory(true);
                    notasNuevasList.add(nota);
                    String lo = NotaParser.notaToString(notasNuevasList);
                }
                primeraNota = false;
            }

            if (editMap.containsKey("notasCorreccion")) {
                if (listadoNotasDTO != null) {
                    for (NotasDTO n : listadoNotasDTO) {
                        //validar que las notas esten chequeadas
                        if (n.isSeleccionado()) {
                            notasSel++;
                            //validar que las notas seleccionadas esten llenadas
                            if (n.getNota().getDescripcionUsuario().equals("") || n.getNota().getDescripcionUsuario().isEmpty()) {
                                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                        "alert.nota.sin.datos");
                                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("modalValidaciones();");
                                return false;
                            } else {
                                Notas nota = new Notas();
                                nota.setCodNota(n.getNota().getCodNota());
                                nota.setDescripcionNota(n.getNota().getDescripcionNota());
                                nota.setDescripcionUsuario(n.getNota().getDescripcionUsuario());
                                nota.setNotForDelete(n.getNota().getNotForDelete());
                                nota.setEditable(n.getNota().getEditable());
                                nota.setTieneFirma(true);
                                notasNuevasList.add(nota);
                            }
                        } else {
                            if (!n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                                n.getNota().setDescripcionUsuario("");
                            }
                        }
                    }
                }
                if (notasSel == 0) {
                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.error.selecion.nota");
                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidaciones();");
                    return false;
                }
            }

            if (editMap.containsKey("otroComentario")) {
                if (this.descripcionOtroComentario != null) {
                    if (!this.descripcionOtroComentario.equals("") && primeraNotaMotivo == true) {
                        Notas nota = new Notas();
                        nota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                        nota.setDescripcionNota(rb.getString("rercd.label.otrocom"));
                        nota.setDescripcionUsuario(descripcionOtroComentario);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        nota.setFechaDeRegistro(ddmmyyyy.format(fechaInscripcionReemplazo));
                        notasNuevasList.add(nota);
                        primeraNotaMotivo = false;
                    } else if (!this.descripcionOtroComentario.equals("") && primeraNotaMotivo == false) {
                        Notas nota = new Notas();
                        nota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                        nota.setDescripcionNota(rb.getString("rercd.label.otrocom"));
                        nota.setDescripcionUsuario(descripcionOtroComentario);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        notasNuevasList.add(nota);
                    } else {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.faltaotrasnotas");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidaciones();");
                        return false;
                    }
                }
            }

            if (editMap.containsKey("otroMotivoReemplazo")) {
                if (this.descripcionOtroMotivo != null) {
                    if (!this.descripcionOtroMotivo.equals("") && primeraNotaMotivo == true) {
                        Notas nota = new Notas();
                        nota.setCodNota(OTRO_MOTIVO_DE_REEMPLAZO);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionOtroMotivo);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        nota.setFechaDeRegistro(ddmmyyyy.format(fechaInscripcionReemplazo));
                        notasNuevasList.add(nota);
                        primeraNotaMotivo = false;
                    } else if (!this.descripcionOtroMotivo.equals("") && primeraNotaMotivo == false) {
                        Notas nota = new Notas();
                        nota.setCodNota(OTRO_MOTIVO_DE_REEMPLAZO);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionOtroMotivo);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        notasNuevasList.add(nota);
                    } else {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.faltaotrasnotas");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidaciones();");
                        return false;
                    }
                }
            }

            if (editMap.containsKey("correccionClaseDefuncion")) {
                if (this.descripcionCorreccionClaseDefuncion != null) {
                    if (!this.descripcionCorreccionClaseDefuncion.equals("") && primeraNotaMotivo == true) {
                        Notas nota = new Notas();
                        nota.setCodNota(CORRECCION_CLASE_DE_DEFUNCION);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionCorreccionClaseDefuncion);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        nota.setFechaDeRegistro(ddmmyyyy.format(fechaInscripcionReemplazo));
                        notasNuevasList.add(nota);
                        primeraNotaMotivo = false;
                    } else if (!this.descripcionCorreccionClaseDefuncion.equals("") && primeraNotaMotivo == false) {
                        Notas nota = new Notas();
                        nota.setCodNota(CORRECCION_CLASE_DE_DEFUNCION);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionCorreccionClaseDefuncion);
                        nota.setNotForDelete(false);
                        nota.setEditable(Boolean.FALSE);
                        nota.setTieneFirma(true);
                        notasNuevasList.add(nota);
                    } else {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.faltaotrasnotas");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidaciones();");
                        return false;
                    }
                }
            }

            if (editMap.containsKey("correcionNacionalidad")) {
                if (this.descripcionCorreccionNacionalidad != null) {
                    if (!this.descripcionCorreccionNacionalidad.equals("") && primeraNotaMotivo == true) {
                        Notas nota = new Notas();
                        nota.setCodNota(CORRECCION_NACIONALIDAD);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionCorreccionNacionalidad);
                        nota.setNotForDelete(false);
                        nota.setTieneFirma(true);
                        nota.setFechaDeRegistro(ddmmyyyy.format(fechaInscripcionReemplazo));
                        nota.setEditable(Boolean.FALSE);
                        notasNuevasList.add(nota);
                    } else if (!this.descripcionCorreccionNacionalidad.equals("") && primeraNotaMotivo == false) {
                        Notas nota = new Notas();
                        nota.setCodNota(CORRECCION_NACIONALIDAD);
                        nota.setDescripcionNota(rb.getString("rercd.label.otrmotre"));
                        nota.setDescripcionUsuario(descripcionCorreccionNacionalidad);
                        nota.setNotForDelete(false);
                        nota.setTieneFirma(true);
                        nota.setEditable(Boolean.FALSE);
                        notasNuevasList.add(nota);
                    } else {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.faltaotrasnotas");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidaciones();");
                        return false;
                    }
                }
            }

            if (this.descripcionAntecedente != null && !this.descripcionAntecedente.equals("") && rcdNuevo.getDocAntecedente() != null) {
                Notas nota = new Notas();
                nota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                nota.setDescripcionNota(rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente());
                nota.setDescripcionUsuario(rcdNuevo.getDocAntecedente().getCodTipoDocAntecedente() + " - " + this.descripcionAntecedente);
                nota.setNotForDelete(false);
                nota.setEditable(Boolean.FALSE);
                nota.setTieneFirma(true);
                notasNuevasList.add(nota);
            }

            if (this.descripcionDeclarante != null && !this.descripcionDeclarante.equals("") && rcdNuevo.getTipoDeclaranteJuridico() != null) {
                Notas nota = new Notas();
                nota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                nota.setDescripcionNota(rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                nota.setDescripcionUsuario(rcdNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + this.descripcionDeclarante);
                nota.setNotForDelete(false);
                nota.setEditable(Boolean.FALSE);
                nota.setTieneFirma(true);
                notasNuevasList.add(nota);
            }

            String notasTemporal = NotaParser.notaToString(notasNuevasList);
            notasTemporal = notasTemporal.replaceFirst(ddmmyyyy.format(fechaInscripcionReemplazo) + "=S;", "");

            String sep = Character.toString((char) 124);
            String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);

            String notasTemporalIRG = NotaParser.notaToStringIRG(notasNuevasList);
            notasTemporalIRG = notasTemporalIRG.replaceFirst("=74=S", "");
            notasTemporalIRG = notasTemporalIRG.replaceFirst("\\|", "");
            rcdNuevo.setNotasIRG(notasTemporalIRG + sep + fechaNota + "=74=S");

            notasTemporal = notasTemporal.replaceFirst("\\|", "");
            rcdNuevo.setNotas(notasTemporal + sep + fechaNota);
            notasNuevasSize = new ArrayList<>();
            notasNuevasSize = notasNuevasList;

            if (this.descripcionDeclarante != null && !this.descripcionDeclarante.equals("") && rcdNuevo.getTipoDeclaranteJuridico() != null) {
                notasNuevasSize.get(notasNuevasSize.size() - 1).setDescripcionNota(rb.getString("rercd.label.otrocom"));
            }

            String cadenaNotas = "";
            cadenaNotas += "SERIAL REEMPLAZA A:SERIAL;xxxxxxxxxx;FECHA DE INSCRIPCION;xx/yy/zzzz;";

            for (int i = 1; i < notasNuevasSize.size(); i++) {
                Notas nota = notasNuevasSize.get(i);
                if (nota.getDescripcionUsuario() != null) {
                    cadenaNotas += nota.getDescripcionNota()
                            + ":" + nota.getDescripcionUsuario() + "; ";
                }
            }

            cadenaNotas = cadenaNotas.replaceAll("OTRO\\s\\(COMENTARIO\\)", "OTRO");
            cadenaNotas = cadenaNotas.replaceAll("OTRO\\s\\(MOTIVO DE REEMPLAZO\\)", "OTRO MR");
            if(validarMaxCaracteresNotas(cadenaNotas.length())){
                return true;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return false;
    }

    /**
     * Genera el PDF del RCD con los datos configurados en el registro.
     *
     * @param descargar booleano si debe descargar el PDF.
     * @return StreamedContent del PDF del borrador RCD.
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        try {
            LOG.log(Level.INFO, "ReemplazoRCD - imprimir borrador inicio  {0}", super.getUserLogin());
            JpaGenericController<TipoEventoRCx> daoTipoEvento = new JpaGenericController<>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoRCx = daoTipoEvento.find(TIPO_EVENTO_INSCRIPCION);
            List<NotaRCTemp> notasRC = new ArrayList<>();
            List<Notas> notas = null; 
            NotaRCTemp notaRC;
            String notasString;

            rcdNuevo.setTipoEventoRCx(tipoEventoRCx);
            rcdNuevo.setEstadoProceso(estadosFacade.find(ESTADO_GRABADO));

            Map<String, Object> parameters;
            LOG.log(Level.INFO, "ReemplazoRCD  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
            parameters = generarReporteRCD(true);
            parameters.put("MpioOficina", (rcdNuevo.getCodOficinaRCD() != null && rcdNuevo.getCodOficinaRCD().getMpioDescripcion() != null)
                    ? rcdNuevo.getCodOficinaRCD().getMpioDescripcion() : "");
            parameters.put("tipoEventoRCx", INSCRIPCION_TEXTO);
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
            aReemplazar.put(rb.getString("rercd.label.otrocom"), OTRO_TEXTO );
            aReemplazar.put(rb.getString("rercd.label.otrmotre"), OTRO_TEXTO_MR );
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
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return null;
    }

    /**
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.
     */
    public void validacionImpresion() {
        try {
            LOG.log(Level.INFO, "ReemplazoRCD  - actualizar registro incio 2  {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();

            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {

                //actualiza estado y su auditoria.
                actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));

                actualizado = this.daoRcdNuevo != null;
                contexto.addCallbackParam("actualizado", actualizado);
                // HU-86 Comienzo: Se genera condicional para controlar la lógica en la vista de imprimir borrador.
                if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                }

            } else {
                if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    RequestContext.getCurrentInstance().execute("mostrarBtnEdicion()");
                    contexto.addCallbackParam("actualizado", true);
                } else {
                    contexto.addCallbackParam("actualizado", true);
                }
		// HU-86 Fin
            }
            LOG.log(Level.INFO, "ReemplazoRCD - actualizar registro fin 2  {0}", super.getUserLogin());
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
     * @param estado a grabar.
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "ReemplazoRCD  - actualizar registro incio 1 {0}", super.getUserLogin());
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
            LOG.log(Level.INFO, "ReemplazoRCD - actualizar registro fin 1 {0}", super.getUserLogin());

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
        }
    }
    
    /**
     * Método para comparar las fecha de defunción e inscripción
     */
    public void verificarFechaDefuncion() throws ParseException {
        Date fechaDefuncion = (Date) rcdNuevo.getFechaDefuncion();
        DateFormat formatoHora = new SimpleDateFormat("HH:mm:ss");
        Date fecha = new Date();
        boolean alerta = false;
        if (rcdNuevo.getFechaDefuncion() != null) {
            LocalDate fechaDefuncionDate = fechaDefuncion.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String fechaActual = formatoHora.format(fecha);
            Date horaActual = formatoHora.parse(fechaActual);

            if (fechaDefuncionDate.equals(fechaDate)) {
                if (rcdNuevo.getHoraDefuncion() != null) {
                    if (rcdNuevo.getHoraDefuncion().after(DateOperations.getFechaFormateada("HH:mm", horaActual))) {
                        alerta = true;
                    }
                }
            }

            if (fechaDefuncionDate.isAfter(fechaDate)) {
                alerta = true;
            }

            if (alerta) {
                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "modrd.error.fecdef");
                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidaciones();");
                rcdNuevo.setFechaDefuncion(null);
                RequestContext.getCurrentInstance().update(
                        "formularioRCX:lugarDefuncionPanelGrid");
            }
        } 
    }
    
    /**
     * Método para comparar las fecha en el módulo de búsqueda.
     */
    public void verificarFechaBusqueda(){
        Date fechaBusqueda = (Date) fechaInscripcionReemplazo;
        Date fecha = new Date();
        if (fechaInscripcionReemplazo!= null) {
            LocalDate fechaBusquedaDate = fechaBusqueda.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (fechaBusquedaDate.isAfter(fechaDate)) {
                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "fecha.mayoractual");
                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidaciones();");
                fechaInscripcionReemplazo = null;
                RequestContext.getCurrentInstance().update(
                        "formularioRCX:campoFechaInscripcion");
            }
        } 
    }
    
    /**
     * Método para comparar las fecha de Orden o Sentencia Judicial e inscripción
     */
    public void verificarFechaJudicial(){
        Date fechaJudicial = (Date) rcdNuevo.getFechaSentencia();
        Date fecha = new Date();
        if (rcdNuevo.getFechaSentencia()!= null) {
            LocalDate fechaJudicialDate = fechaJudicial.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (fechaJudicialDate.isAfter(fechaDate)) {
                mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "fecha.mayoractual");
                RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("modalValidaciones();");
                rcdNuevo.setFechaSentencia(null);
                RequestContext.getCurrentInstance().update(
                        "formularioRCX:lugarDefuncionPanelGrid");
            }
        } 
    }
    
    /**
     * Método para gestionar el proceso de cancelar del Testigo Uno.
     */
    public void cancelarTestigo() {
        deshabilitaCamposTestigoUno = false;
        rcdNuevo.setClaseDocIdentidadTestigo1((ClaseDoc) getClaseDocumentoTestigo());
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoUno");
    }

    /**
     * Método para gestionar el proceso de cancelar del Testigo Uno.
     */
    public void cancelarTestigoDos() {
        deshabilitaCamposTestigoDos = false;
        rcdNuevo.setClaseDocIdentidadTestigo2((ClaseDoc) getClaseDocumentoTestigo());
        RequestContext.getCurrentInstance().update("formularioRCX:datosTestigoDos");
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
     * Método que retorna la fecha actual en el formato estandar para SRCW.
     *
     * @return String con la fecha
     */
    public String getFechaFormateada() {
        if (!tipoFecha) {
            formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return formatter.format(LocalDateTime.now());
        } else {
            fechaInscripcion = formatterDate.format(getFechaInscripcionReemplazo());
            return fechaInscripcion;
        }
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
     * Resetea Clase del documento de identificación del Testigo Dos.
     */
    public void redirigirPagina() throws IOException {
        setFechaInscripcionReemplazo(null);
        setSerialAReemplazarRCD(null);
    }
        
    /**
     * Método que retorna la fecha actual en el formato estandar para SRCW.
     *
     * @param FechaFormateada
     */
    public void setFechaFormateada(String FechaFormateada) {
        this.FechaFormateada = FechaFormateada;
    }

    /**
     * @return fechaInscripcionReemplazo con la fecha de inscripción de
     * Reemplazo
     */
    public Date getFechaInscripcionReemplazo() {
        return fechaInscripcionReemplazo;
    }

    /**
     * @return tipoDocAntecedente con el tipo de documento antecedente
     */
    public List<TipoDocAntecedente> getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    /**
     * @param tipoDocAntecedente con el tipo de documento antecedente
     */
    public void setTipoDocAntecedente(List<TipoDocAntecedente> tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    /**
     * @param fechaInscripcionReemplazo con la fecha de inscripción de Reemplazo
     */
    public void setFechaInscripcionReemplazo(Date fechaInscripcionReemplazo) {
        this.fechaInscripcionReemplazo = fechaInscripcionReemplazo;
    }

    /**
     * @return serialAReemplazarRCD con serial a reemplazar
     */
    public String getSerialAReemplazarRCD() {
        return serialAReemplazarRCD;
    }

    /**
     * @param serialAReemplazarRCD con serial a reemplazar
     */
    public void setSerialAReemplazarRCD(String serialAReemplazarRCD) {
        this.serialAReemplazarRCD = serialAReemplazarRCD;
    }

    /**
     * @return motivosReemplazo con el motivo de reemplazo
     */
    public List<TipoAntecedenteNotaRCx> getMotivosReemplazo() {
        return motivosReemplazo;
    }

    /**
     * @param motivosReemplazo con el motivo de reemplazo
     */
    public void setMotivosReemplazo(List<TipoAntecedenteNotaRCx> motivosReemplazo) {
        this.motivosReemplazo = motivosReemplazo;
    }

    /**
     * @return verificacionPanelDocumentoAntecedente bandera de verificación
     * para ocultar o habilitar el panel del documento antecedente.
     */
    public boolean isVerificacionPanelDocumentoAntecedente() {
        return verificacionPanelDocumentoAntecedente;
    }

    /**
     * @param verificacionPanelDocumentoAntecedente bandera de verificación para
     * ocultar o habilitar el panel del documento antecedente.
     */
    public void setVerificacionPanelDocumentoAntecedente(boolean verificacionPanelDocumentoAntecedente) {
        this.verificacionPanelDocumentoAntecedente = verificacionPanelDocumentoAntecedente;
    }

    /**
     * @return descripcionAntecedente con la descripción del documento
     * antecedente.
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }

    /**
     * @param descripcionAntecedente con la descripción del documento
     * antecedente.
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }

    /**
     * @return fechaDefuncion con la fecha de defunción.
     */
    public String getFechaDefuncion() {
        return fechaDefuncion;
    }

    /**
     * @param fechaDefuncion con la fecha de defunción.
     */
    public void setFechaDefuncion(String fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    /**
     * @return motivosReemplazoSelected con los motivos de reemplazo
     * seleccionados.
     */
    public List<Integer> getMotivosReemplazoSelected() {
        return motivosReemplazoSelected;
    }

    /**
     * @param motivosReemplazoSelected con los motivos de reemplazo
     * seleccionados.
     */
    public void setMotivosReemplazoSelected(List<Integer> motivosReemplazoSelected) {
        this.motivosReemplazoSelected = motivosReemplazoSelected;
    }

    /**
     * @return fechaInscripcionOri con la fecha de Inscripción Original.
     */
    public String getFechaInscripcionOri() {
        return fechaInscripcionOri;
    }

    /**
     * @return mostrarPestanias bandera para mostrar/ocultar pestañas.
     */
    public boolean isMostrarPestanias() {
        return mostrarPestanias;
    }

    /**
     * @param mostrarPestanias bandera para mostrar/ocultar pestañas.
     */
    public void setMostrarPestanias(boolean mostrarPestanias) {
        this.mostrarPestanias = mostrarPestanias;
    }

    /**
     * @return executeRemoteCommand
     */
    public boolean isExecuteRemoteCommand() {
        return executeRemoteCommand;
    }

    /**
     * @param executeRemoteCommand
     */
    public void setExecuteRemoteCommand(boolean executeRemoteCommand) {
        this.executeRemoteCommand = executeRemoteCommand;
    }

    /**
     * @return borradorRcdBean con el borrador de RCD.
     */
    public BorradorRcdBean getBorradorRcdBean() {
        return borradorRcdBean;
    }

    /**
     * @param borradorRcdBean con el borrador de RCD.
     */
    public void setBorradorRcdBean(BorradorRcdBean borradorRcdBean) {
        this.borradorRcdBean = borradorRcdBean;
    }

    /**
     * @return instancia con la instancia.
     */
    public String getInstancia() {
        return instancia;
    }

    /**
     * @param instancia con la instancia.
     */
    public void setInstancia(String instancia) {
        this.instancia = instancia;
    }

    /**
     * @return registroNuevo bandera para identificar un registro nuevo.
     */
    public boolean getRegistroNuevo() {
        return registroNuevo;
    }

    /**
     * @param registroNuevo bandera para identificar un registro nuevo.
     */
    public void setRegistroNuevo(boolean registroNuevo) {
        this.registroNuevo = registroNuevo;
    }

    /**
     * @return otroComentario con otro comentario relacionado a las notas.
     */
    public boolean isOtroComentario() {
        return otroComentario;
    }

    /**
     * @param otroComentario con otro comentario relacionado a las notas.
     */
    public void setOtroComentario(boolean otroComentario) {
        this.otroComentario = otroComentario;
    }

    /**
     * @return otroMotivo con otro motivo relacionado a las notas.
     */
    public boolean isOtroMotivo() {
        return otroMotivo;
    }

    /**
     * @param otroMotivo con otro motivo relacionado a las notas.
     */
    public void setOtroMotivo(boolean otroMotivo) {
        this.otroMotivo = otroMotivo;
    }

    /**
     * @return correccionClaseDefuncion bandera de corrección de Clase de
     * defunción.
     */
    public boolean isCorreccionClaseDefuncion() {
        return correccionClaseDefuncion;
    }

    /**
     * @param correccionClaseDefuncion bandera de corrección de Clase de
     * defunción.
     */
    public void setCorreccionClaseDefuncion(boolean correccionClaseDefuncion) {
        this.correccionClaseDefuncion = correccionClaseDefuncion;
    }

    /**
     * @return correccionNacionalidad bandera de corrección de Nacionalidad.
     */
    public boolean isCorreccionNacionalidad() {
        return correccionNacionalidad;
    }

    /**
     * @param correccionNacionalidad bandera de corrección de Nacionalidad.
     */
    public void setCorreccionNacionalidad(boolean correccionNacionalidad) {
        this.correccionNacionalidad = correccionNacionalidad;
    }

    /**
     * @return descripcionOtroComentario con la descripción de otro comentario
     * relacionado a las notas.
     */
    public String getDescripcionOtroComentario() {
        return descripcionOtroComentario;
    }

    /**
     * @param descripcionOtroComentario con la descripción de otro comentario
     * relacionado a las notas.
     */
    public void setDescripcionOtroComentario(String descripcionOtroComentario) {
        this.descripcionOtroComentario = descripcionOtroComentario;
    }

    /**
     * @return descripcionOtroMotivo con la descripción de otro motivo
     * relacionado a las notas.
     */
    public String getDescripcionOtroMotivo() {
        return descripcionOtroMotivo;
    }

    /**
     * @param descripcionOtroMotivo con la descripción de otro motivo
     * relacionado a las notas.
     */
    public void setDescripcionOtroMotivo(String descripcionOtroMotivo) {
        this.descripcionOtroMotivo = descripcionOtroMotivo;
    }

    /**
     * @return descripcionCorreccionClaseDefuncion con la descripción de la
     * correción de la clase de defunción relacionado a las notas.
     */
    public String getDescripcionCorreccionClaseDefuncion() {
        return descripcionCorreccionClaseDefuncion;
    }

    /**
     * @param descripcionCorreccionClaseDefuncion con la descripción de la
     * correción de la clase de defunción relacionado a las notas.
     */
    public void setDescripcionCorreccionClaseDefuncion(String descripcionCorreccionClaseDefuncion) {
        this.descripcionCorreccionClaseDefuncion = descripcionCorreccionClaseDefuncion;
    }

    /**
     * @return descripcionCorreccionNacionalidad con la descripción de la
     * correción de la nacionalidad relacionada a las notas.
     */
    public String getDescripcionCorreccionNacionalidad() {
        return descripcionCorreccionNacionalidad;
    }

    /**
     * @param descripcionCorreccionNacionalidad con la descripción de la
     * correción de la nacionalidad relacionada a las notas.
     */
    public void setDescripcionCorreccionNacionalidad(String descripcionCorreccionNacionalidad) {
        this.descripcionCorreccionNacionalidad = descripcionCorreccionNacionalidad;
    }

    /**
     * @return notasActualesList con las notas actuales.
     */
    public List<Notas> getNotasActualesList() {
        return notasActualesList;
    }

    /**
     * @param notasActualesList con las notas actuales.
     */
    public void setNotasActualesList(List<Notas> notasActualesList) {
        this.notasActualesList = notasActualesList;
    }

    /**
     * @return editMap motivos de reemplazo.
     */
    public Map<String, DatosFormularioNota> getEditMap() {
        return editMap;
    }

    /**
     * @param editMap motivos de reemplazo.
     */
    public void setEditMap(Map<String, DatosFormularioNota> editMap) {
        this.editMap = editMap;
    }

    /**
     * @return mostrarBloqueJudicial bandera para mostrar/ocultar el bloque
     * judicial.
     */
    public boolean isMostrarBloqueJudicial() {
        return mostrarBloqueJudicial;
    }

    /**
     * @param mostrarBloqueJudicial bandera para mostrar/ocultar el bloque
     * judicial.
     */
    public void setMostrarBloqueJudicial(boolean mostrarBloqueJudicial) {
        this.mostrarBloqueJudicial = mostrarBloqueJudicial;
    }

    /**
     * @return sentenciaJudicialSelected bandera para identificar si es
     * sentencia judicial.
     */
    public boolean isSentenciaJudicialSelected() {
        return sentenciaJudicialSelected;
    }

    /**
     * @param sentenciaJudicialSelected bandera para identificar si es sentencia
     * judicial.
     */
    public void setSentenciaJudicialSelected(boolean sentenciaJudicialSelected) {
        this.sentenciaJudicialSelected = sentenciaJudicialSelected;
    }

    /**
     * @return ordenJudicialSelected bandera para identificar si es orden
     * judicial.
     */
    public boolean isOrdenJudicialSelected() {
        return ordenJudicialSelected;
    }

    /**
     * @param ordenJudicialSelected bandera para identificar si es orden
     * judicial.
     */
    public void setOrdenJudicialSelected(boolean ordenJudicialSelected) {
        this.ordenJudicialSelected = ordenJudicialSelected;
    }

    /**
     * @return validacionMensajesBusqueda bandera para validación de Mensaje de
     * Búsqueda.
     */
    public boolean getValidacionMensajesBusqueda() {
        return validacionMensajesBusqueda;
    }

    /**
     * @param validacionMensajesBusqueda bandera para validación de Mensaje de
     * Búsqueda.
     */
    public void setValidacionMensajesBusqueda(boolean validacionMensajesBusqueda) {
        this.validacionMensajesBusqueda = validacionMensajesBusqueda;
    }

    /**
     * @return volverBuscarRegistro bandera para buscar nuevamente un registro.
     */
    public boolean isVolverBuscarRegistro() {
        return volverBuscarRegistro;
    }

    /**
     * @param volverBuscarRegistro bandera para buscar nuevamente un registro.
     */
    public void setVolverBuscarRegistro(boolean volverBuscarRegistro) {
        this.volverBuscarRegistro = volverBuscarRegistro;
    }

    /**
     * @return bloquearSerialfechaBusqueda.
     */
    public boolean isBloquearSerialfechaBusqueda() {
        return bloquearSerialfechaBusqueda;
    }

    /**
     * @param bloquearSerialfechaBusqueda.
     */
    public void setBloquearSerialfechaBusqueda(boolean bloquearSerialfechaBusqueda) {
        this.bloquearSerialfechaBusqueda = bloquearSerialfechaBusqueda;
    }

    /**
     * @return requeridosCamposJudicial.
     */
    public boolean isRequeridosCamposJudicial() {
        return requeridosCamposJudicial;
    }

    /**
     * @param requeridosCamposJudicial.
     */
    public void setRequeridosCamposJudicial(boolean requeridosCamposJudicial) {
        this.requeridosCamposJudicial = requeridosCamposJudicial;
    }

    /**
     * @return listadoNotas.
     */
    public List<Notas> getListadoNotas() {
        return listadoNotas;
    }

    /**
     * @param listadoNotas.
     */
    public void setListadoNotas(List<Notas> listadoNotas) {
        this.listadoNotas = listadoNotas;
    }

    /**
     * @return conservarDatos.
     */
    public boolean isConservarDatos() {
        return conservarDatos;
    }

    /**
     * @param conservarDatos.
     */
    public void setConservarDatos(boolean conservarDatos) {
        this.conservarDatos = conservarDatos;
    }

    /**
     * @return requeridoCamposImplicado.
     */
    public boolean isRequeridoCamposImplicado() {
        return requeridoCamposImplicado;
    }
    
    /**
     * @param requeridoCamposImplicado.
     */
    public void setRequeridoCamposImplicado(boolean requeridoCamposImplicado) {
        this.requeridoCamposImplicado = requeridoCamposImplicado;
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
     * @return requeridoCamposTestigos.
     */
    public boolean isRequeridoCamposTestigos() {
        return requeridoCamposTestigos;
    }
    
    /**
     * @param requeridoCamposTestigos.
     */
    public void setRequeridoCamposTestigos(boolean requeridoCamposTestigos) {
        this.requeridoCamposTestigos = requeridoCamposTestigos;
    }
    
     /**
     * @return requeridoSerialBusqueda.
     */
    public boolean isRequeridoSerialBusqueda() {
        return requeridoSerialBusqueda;
    }
    
    /**
     * @param requeridoSerialBusqueda.
     */
    public void setRequeridoSerialBusqueda(boolean requeridoSerialBusqueda) {
        this.requeridoSerialBusqueda = requeridoSerialBusqueda;
    }

	// HU-86 Comienzo
    /**
     * @param libroVariosEdicionReemplazo.
     */
    public void setLibroVariosEdicionReemplazo(boolean libroVariosEdicionReemplazo) {
        this.libroVariosEdicionReemplazo = libroVariosEdicionReemplazo;
    }

    /**
     * @return libroVariosEdicionReemplazo.
     */
    public boolean isLibroVariosEdicionReemplazo() {
        return libroVariosEdicionReemplazo;
    }

    /**
     * @return getItemString.
     */
    public String getItemString() {
        return itemString;
    }

    /**
     * @return TipoRegistro.
     */
    public String getTipoRegistro() {
        return TipoRegistro;
    }

    /**
     * @param TipoRegistro.
     */
    public void setTipoRegistro(String TipoRegistro) {
        this.TipoRegistro = TipoRegistro;
    }

    /**
     * @return getTipoEvento.
     */
    public String getTipoEvento() {
        return TipoEvento;
    }

    /**
     * @param TipoEvento.
     */
    public void setTipoEvento(String TipoEvento) {
        this.TipoEvento = TipoEvento;
    }

    public JpaGenericController<TipoAntecedenteNotaRCx> getMotivosReemplazoDAO() {
        return motivosReemplazoDAO;
    }

    public void setMotivosReemplazoDAO(JpaGenericController<TipoAntecedenteNotaRCx> motivosReemplazoDAO) {
        this.motivosReemplazoDAO = motivosReemplazoDAO;
    }
    // HU-86 Fin
}
