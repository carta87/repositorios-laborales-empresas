/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.business.sirc.RcmJpaFacade;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.Audit;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.utilities.RcmParser;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.DatosFormularioNota;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import static co.gov.rnec.srcw.web.RCMAbstractController.rb;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.StreamedContent;

/**
 * Controlador Faces para Reemplazo Serial de Registro Civil de Matrimonio
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se agrega el atributo {@link #NOTA_LIBRO_VARIOS NOTA_LIBRO_VARIOS}</li>
 * </ul>
 * 2018-03-02<br>
 * José Polo.
 * </p>
 * <p>Modificación </p>
 * <ul>
 * <li>HU-85 Se reemplaza método enviarAuditoria por actualizarRegistro y se retira
 * método createBorrador ya que no se realizará redirección.</li>
 * </ul>
 * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
 *
 * @author Angel Andres Rojas
 */
@ViewScoped
@ManagedBean
public class ReemplazoSerialRCMCtrl extends RCMAbstractController implements Serializable {

    private static final Logger LOG = Logger.getLogger(ReemplazoSerialRCMCtrl.class.getName());
    /**
     * Instancia de Fachada de negocio para SircRCM.
     */
    private SircGenericController<SircRCM> daoRcmViejo;
    /**
     * Instancia de Fachada de negocio para Rcm.
     */
    private JpaGenericController<Rcm> daoRcmNuevo;
    /**
     * Instancia de Fachada de negocio para TipoAntecedenteNotaRCx.
     */
    protected JpaGenericController<TipoAntecedenteNotaRCx> daoTipoDocumentoAntecedenteRCM;

    /**
     * Instancia de Fachada de negocio para DatosFormularioNota.
     */
    private JpaGenericController<DatosFormularioNota> datosFormularioNota;
    /**
     * Instancia de Fachada de negocio para Ani.
     */
    private JpaGenericController<Ani> aniFacade;
    /**
     * Instancia de Fachada de negocio para SircTI.
     */
    private SircGenericController<SircTI> sircTIFacade;
    /**
     * Instancia de Fachada de negocio para ClaseDoc.
     */
    private JpaGenericController<ClaseDoc> claseDocFacade;
    /**
     * Instancia de Fachada de negocio para SircRCNNuip.
     */
    private SircGenericController<SircRCNNuip> sircRCNNuipFacade;
    /**
     * Instancia de Fachada de negocio para SircRCNNip.
     */
    private SircGenericController<SircRCNNip> sircRCNNipFacade;
    /**
     * Instancia de Fachada de negocio para Rcn para RCN.
     */
    private JpaGenericController<Rcn> rcnFacade;
    /**
     * Instancia de Fachada de negocio para Rcn para los estados.
     */
    private JpaGenericController<Estados> estadosFacade;
    /**
     * Objeto de presentación que representa el número de Serial.
     */
    private Long noSerial;
    /**
     * Objeto de presentación que representa la Fecha de Inscripción.
     */
    private Date fechaInscripcion;
    /**
     * Objeto ayudante para dar formato a las fechas así "dd/MM/yyyy".
     */
    private SimpleDateFormat simpleDateFormat;
    /**
     * Objeto de presentación que representa el estado fase 2 del proceso (El
     * rcm fue encontrado dado el número de serial y la fecha de inscripción)
     */
    private Boolean fase2;
    /**
     * Objeto de presentación que representa el estado fase 3 del proceso (Los
     * motivos de reemplazo fueron seleccionados y se dio clic en continuar)
     */
    private Boolean fase3;
    /**
     * Objeto de presentación que representa los motivos de reemplazo
     */
    private List<TipoAntecedenteNotaRCx> motivosReemplazo;
    /**
     * Objeto de presentación que representa los motivos de reemplazo
     * seleccionados
     */
    private List<Integer> motivosReemplazoSelected;
    /**
     * Objeto de presentación que representa los campos a mostrar como editables
     * en pantalla
     */
    private Map<String, DatosFormularioNota> editMap;
    /**
     * Objeto de presentación que representa el municipio de capitulación
     */
    private String municipioCapitulaciones;
    /**
     * Objeto de presentación que representa las notas actuales en el rcm
     */
    private List<Notas> notasActualesList;
    /**
     * Objeto de presentación que representa notas que involucran una validación
     */
    private Map<String, Notas> notasMap;
    /**
     * Objeto de presentación que representa los estados validos del documento
     * del contrayente
     */
    private Map<Integer, String> estadosValidosDocumentoContrayente;
    /**
     * Objeto de presentación que representa los estados validos del documento
     * del denunciante
     */
    private Map<Integer, String> estadosValidosDocumentoDenunciante;
    /**
     * Objeto de presentación que representa el hijo legitimo objetivo - Clonado
     */
    private HijoLegitimo hijoLegitimoTarget;
    /**
     * Objeto de presentación que representa el hijo legitimo objetivo -
     * Apuntado
     */
    private HijoLegitimo hijoLegitimoClone;
    /**
     * Objeto de presentación que representa las clases de documento
     */
    private List<ClaseDoc> claseDocList;
    /**
     * Objeto ayudante para saber a lo largo del caso de uso si el Rcm fue
     * encontrado en SircRCM.
     */
    private Boolean onSircRcm;
    /**
     * Objeto para saber si es editable o no.
     */
    private Boolean sonEditable;

    /**
     * Indica si los nombres y apellidos del declarante son editables o no.
     */
    private Boolean naDeclaranteEditables;

    /**
     * Indica si se permite grabar o no el reemplazo de RCM.
     */
    private Boolean permitirGrabar;

    /**
     * Descripción documento antecedente
     */
    private String descripcionAntecedente;

    /**
     * Descripción declarante jurídico *
     */
    private String descripcionDeclarante;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Variable para modificar el documento antecedente
     */
    private boolean modAntecedente = false;

    /**
     * Indica el el número de identificación del contrayente esta deshabilitado.
     */
    private boolean numDocContrayenteDeshabilitado;

    /**
     * Indica el el número de identificación de la contrayente esta
     * deshabilitado.
     */
    private boolean numDocdeLaContrayenteDeshabilitado;
    /**
     * Tamanio de la nota.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * 
     */
    private int sizeNota;

    /**
     * Utilizado para inicializar variables al cambio de serial y fecha de
     * inscripción ingresados en la primera consulta.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private boolean volverBuscarRegistro;

    /**
     * Utilizado para mostrar pestañas al existir registro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private boolean mostrarPestanias;

    /**
     * Permite activar los mensajes de pestaña búsqueda cuando existe un
     * registro para reemplazo.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private boolean validacionMensajesBusqueda;

    /**
     * Almacena la entidad seleccionada.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private Oficina entidadAcredita;

    /**
     * Guarda la ruta para ver borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private String linkReportePDF;
    
     /**
     * Indica la habilitación de campos de pestaña de búsqueda.
     */
    private boolean bloquearSerialfechaBusqueda;
    
    /**
     * Bandera para controlar cuando se conservan datos del formulario y cuando
     * no.
     */
    private boolean conservarDatos;
    
    /**
     * Validar datos Hijos lejitinos.
     */
    private boolean validarHijosLejitimos;

    /**
     * Texto de la nota cuando es tipo Libro de varios.
	
	/**
     * ManagedBeanProperty que almacena una instancia a la clase
     * BorradorRcnBean, usada para mostrar el PDF del registro.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    @ManagedProperty("#{borradorRcmBean}")
    private BorradorRcmBean borradorRcmBean;
    private final static String NOTA_LIBRO_VARIOS = PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS");
    
    private AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    private SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
    
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));


    /**
     * Instancia los atributos necesarios para que el requerimiento Reemplazo
     * serial RCM funcione
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se realiza el llamado al método iniciarVariables y se inicializa la variable usuarioSes.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    @PostConstruct
    private void buildCtrl() {
        try {
            super.buildController();

            Oficina o = (Oficina) this.getFromSession("oficina");
            String usuario = super.getUserLogin();

            Map<String, Object> map = new HashMap<String, Object>();
            map.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            map.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            map.put("aplica", Boolean.TRUE);
            this.antecedentesDocs = this.antecedenteRegistroCivil.findEntity("TipoAntecedenteRCx.findByEventoForString", map);

            this.daoRcmViejo = new SircGenericController<SircRCM>(SircRCM.class, o, usuario);
            this.daoRcmNuevo = new JpaGenericController<Rcm>(Rcm.class);
            this.daoTipoDocumentoAntecedenteRCM = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);

            this.datosFormularioNota = new JpaGenericController<DatosFormularioNota>(DatosFormularioNota.class);

            this.aniFacade = new JpaGenericController<Ani>(Ani.class);
            this.sircTIFacade = new SircGenericController<SircTI>(SircTI.class, o, usuario);
            this.claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            this.sircRCNNuipFacade = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, o, usuario);
            this.sircRCNNipFacade = new SircGenericController<SircRCNNip>(SircRCNNip.class, o, usuario);
            this.rcnFacade = new JpaGenericController<Rcn>(Rcn.class);

            this.estadosFacade = new JpaGenericController<Estados>(Estados.class);
            this.simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
            editMap = new HashMap<String, DatosFormularioNota>();
            estadosValidosDocumentoContrayente = new HashMap<Integer, String>();
            estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE")),
                    "VIGENCIA_VIGENTE");
            estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA")),
                    "VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA");
            estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE")),
                    "VIGENCIA_CANCELADA_POR_MUERTE");
            estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009")),
                    "VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009");
            estadosValidosDocumentoDenunciante = new HashMap<Integer, String>();
            estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE")),
                    "VIGENCIA_VIGENTE");
            estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            onSircRcm = Boolean.FALSE;

            this.sonEditable = Boolean.FALSE;

            Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            tipoDocumentosParam.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_EL_CONTRAYENTE"));
            super.claseDocumentosElContrayente = super.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_LA_CONTRAYENTE"));
            this.claseDocumentosLaContrayente = super.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE"));
            this.claseDocumentosDenunciante = super.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            super.claseDocumentoDenuncianteJuridico = this.tipoDeclaranteJuridicoFacade.
                    findEntity("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            super.rcmNuevo = null;

            //HU-85 Inicio
            usuarioSes = (SgrUsuario) super.getFromSession("usuario");
            iniciarVariables(o);
            //HU-85 Fin
            
            //HU-86 Inicio
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            this.setMostrarConfirmacionImprimirBorrador(false);
            //HU-86 Fin
            String lc = (String) super.getFromSession("language");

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
     * Inicializar variables necesarias para el formulario.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    private void iniciarVariables(Oficina oficinaUsuario) {
        volverBuscarRegistro = true;
        notasNuevasList = new ArrayList<>();
        numeroActual = 1;
        numeroPestanias = 1;
        validacionMensajesBusqueda = false;
        cancelarMensaje = rb.getString("alert.salida");
        this.textoBotonSiguiente = SIGUIENTE_TEXTO;
        this.setTeclaAccesoBotonSiguiente("S");
        super.numDocLaContrayenteEditable = Boolean.TRUE;
        super.numDocContrayenteEditable = Boolean.TRUE;
        mostrarDialogosGrabacion = true;
        cargarOficina(oficinaUsuario);
        setContinuarGrabar((Boolean) false);
        this.setPosponerLibroVarios(false);
        this.hijoLegitimoTarget = new HijoLegitimo();
        this.libroVariosDTO = new LibroVariosDTO();
        //Configuración de variables asociadas al libro de varios
        this.libroVariosService = new LibroVariosService();
        this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
        this.libroVariosDTO.setTienePerfilRcx(true);
        this.libroVariosDTO.setProcesoFinalizado(false);
        this.libroVariosDTO.setTipoRegistro(TIPO_REGISTRO_RCM);
        this.activaLibroVarios = false;
        this.bloquearSerialfechaBusqueda = false;
        impresionExitosa = null;
        this.setRequeridosCamposContrayente(false);
        this.setRequeridosCamposLaContrayente(false);
        this.setRequeridosCamposDenunciante(false);
    }

    /**
     * Método para consultar el objeto oficina a partir de su código.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    private void cargarOficina(Oficina oficinaUsuario) {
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
     * Busca el rcm dado el serial y la fecha de inscripción
     *
     * @return null para que la navegación continúe en la misma página
     *
     * Modificado: Incluir en la búsqueda de los registros los correspondientes
     * a post grabación Autor: Leonardo Herrera Rojas Fecha: 24-04-2015
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * SircRCM</li>
     * </ul>
     * <p>José Polo - 2017-09-19.</p>
     *
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia valor de retorno para obtener el valor de la validación y
     * utilizarlo como determinante para avanzar a la siguiente pestaña.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return null para que la navegación continúe en la misma página
     */
    public boolean findRCM() {
        //HU-85 Inicio
        boolean permitirContinuar = false;
        //HU-85 Fin
        try {
            boolean sircwebRegistro=false;
            boolean sircRegistro=false;
            String serial = this.noSerial.toString();
            JpaGenericController<Rcm> daoRcm = new JpaGenericController<Rcm>(Rcm.class);
            Rcm consultaSRCWeb=daoRcm.find("Rcm.findBySerialFecha", new String[]{"serial","fechaInscripcion"},serial,fechaInscripcion);
            if (serial != null && serial.length() < 10) {
                String str = "";

                for (int i = 1; i <= (10 - serial.length()); i++) {
                    str += "0";
                }

                serial = str + serial;
            }
            boolean existe=false;
            String estadoProceso="";
            try{
                estadoProceso=consultaSRCWeb.getEstadoProceso().getCodEstados();
                existe=true;
            }catch(Exception err){
                existe=false;
            }
            
            if(existe==true){
                estadoProceso=consultaSRCWeb.getEstadoProceso().getDescripcion();
                sircwebRegistro=true;
            }{ 

                Map<String, Object> map = new HashMap<String, Object>();

                SircRCM rcmViejo = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    map.put("serial", serial);
                    map.put("fechaInscripcion", simpleDateFormat.parse(simpleDateFormat.format(fechaInscripcion)));

                    rcmViejo = this.daoRcmViejo.find("SircRCM.findBySerialAndFecha", map);
                } else {

                    List<SircRCM> sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion);
                    if (sircRCMList != null && !sircRCMList.isEmpty()) {
                        if (sircRCMList.size() > 1) {
                            Object[] messageArguments = {"ReemplazoSerialRCMCtrl.FindRCM", serial};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        rcmViejo = sircRCMList.get(0);
                    }
                }
                if (rcmViejo == null) {
                    map = new HashMap<String, Object>();
                    map.put("serial", this.noSerial.toString());
                    map.put("fechaInscripcion", simpleDateFormat.parse(simpleDateFormat.format(fechaInscripcion)));

                    this.setRcmNuevo(this.daoRcmNuevo.find("Rcm.findBySerialAndFecha", map));
                    if (this.rcmNuevo != null) {
                        this.rcmNuevo = this.daoRcmNuevo.find(this.rcmNuevo.getIdRCM());

                        if (this.rcmNuevo.getHijosLegitimos() != null && !this.rcmNuevo.getHijosLegitimos().isEmpty()) {
                            List<HijoLegitimo> hijos = new ArrayList<HijoLegitimo>();
                            HijoLegitimo hijo;
                            ClaseDoc c = null;

                            for (HijoLegitimo h : this.rcmNuevo.getHijosLegitimos()) {
                                if (h.getClaseDocIdentidadInscrito() != null) {
                                    c = new ClaseDoc(h.getClaseDocIdentidadInscrito().getClaseDoc());
                                    c.setDescripcion(h.getClaseDocIdentidadInscrito().getDescripcion());
                                } else {
                                    c = null;
                                }

                                hijo = new HijoLegitimo();
                                hijo.setRcm(this.rcmNuevo);
                                if (h.getSerial().length() > 10) {
                                    throw new Exception("El serial " + h.getSerial() + " del registro del hijo no puede ser mayoor a 10 dígitoa");
                                }
                                hijo.setSerial(h.getSerial());
                                hijo.setFechaInscripcion(h.getFechaInscripcion());
                                hijo.setClaseDocIdentidadInscrito(c);
                                hijo.setNumeroDocIdentidadInscrito(h.getNumeroDocIdentidadInscrito());
                                hijo.setPrimerApellido(h.getPrimerApellido());
                                hijo.setSegundoApellido(h.getSegundoApellido());
                                hijo.setPrimerNombre(h.getPrimerNombre());
                                hijo.setSegundoNombre(h.getSegundoNombre());
                                hijos.add(hijo);
                            }

                            this.rcmNuevo.setHijosLegitimos(hijos);
                        }
                    }
                }
                if (rcmViejo == null && this.getRcmNuevo() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "reemplazo.serial.rcn.noExisteSerial", FacesMessage.SEVERITY_ERROR,
                            this.noSerial.toString(), simpleDateFormat.format(this.fechaInscripcion));
                    //HU-85 Inicio
                    permitirContinuar = false;
                    return permitirContinuar;
                    //HU-85 Fin
                }
                Boolean rightState = Boolean.TRUE;
                String wrongState = null;
                if (rcmViejo != null) {
                    if (rcmViejo.getEstado() == null || rcmViejo.getEstado().isEmpty()) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "reemplazo.serial.rcn.noExisteSerial", FacesMessage.SEVERITY_ERROR,
                                this.noSerial.toString(), simpleDateFormat.format(this.fechaInscripcion), wrongState);
                        //HU-85 Inicio
                        permitirContinuar = false;
                        return permitirContinuar;
                        //HU-85 Fin
                    } else {
                        String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                        String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                        String estadoReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

                        Boolean unoTest = estadoValido.equals(rcmViejo.getEstado());
                        Boolean dosTest = estadoAnomaloValido.equals(rcmViejo.getEstado());
                        Boolean tresTest = estadoReemplazadoValido.equals(rcmViejo.getEstado());
                        Boolean cuatroTest = estadoAnomaloReemplazadoValido.equals(rcmViejo.getEstado());

                        if (unoTest || dosTest || tresTest || cuatroTest) {
                            sircRegistro = true;
                        } else {
                            rightState = Boolean.FALSE;
                        }

                        wrongState = rcmViejo.getEstado();
                    }
                } else if (getRcmNuevo() != null) {
                    if (getRcmNuevo().getEstadoProceso() == null) {
                        rightState = Boolean.FALSE;
                        wrongState = "NULO";
                    } else if (!PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").equals(rcmNuevo.getEstadoProceso().getCodEstados())) {
                        rightState = Boolean.TRUE;
                        wrongState = getRcmNuevo().getEstadoProceso().getDescripcion();
                    }
                }
                if (!rightState) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "reemplazo.serial.rcn.estadoNoValido", FacesMessage.SEVERITY_ERROR);
                    //String mensajeSirc=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoValido");
                    //lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", mensajeSirc);
                    continuar = false;
                    //HU-85 Inicio
                    permitirContinuar = false;
                    return permitirContinuar;
                    //HU-85 Fin
                }
                if (sircRegistro) {

                } else {
                    if (sircwebRegistro) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "reemplazo.serial.rcn.estadoNoII", FacesMessage.SEVERITY_ERROR, estadoProceso);
                        continuar = false;
                        //HU-85 Inicio
                        permitirContinuar = false;
                        return permitirContinuar;
                        //HU-85 Fin
                    } else {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "reemplazo.serial.rcn.noExisteSerial", FacesMessage.SEVERITY_ERROR,
                                this.noSerial.toString(), simpleDateFormat.format(this.fechaInscripcion));
                        continuar = false;
                        //HU-85 Inicio
                        permitirContinuar = false;
                        return permitirContinuar;
                        //HU-85 Fin
                    }
                }
                if (rcmViejo != null) {
                    this.setRcmNuevo(RcmParser.sircRcmToRcm(rcmViejo));
                    onSircRcm = Boolean.TRUE;
                    //HU-85 Inicio
                    permitirContinuar = true;
                    //HU-85 Fin
                }

                Oficina o = this.getRcmNuevo().getEntidadCapitulaciones();

                if (o != null && o.getPais() != null && o.getDepto() != null && o.getMpio() != null) {
                    super.mpioCapitulaciones = this.municipioFacade.find("Mpio.findByPaisMpioDepto",
                            new String[]{"pais", "depto", "mpio"},
                            o.getPais().getCodPais(),
                            o.getDepto().getCodDepto(),
                            o.getMpio());
                }

                this.notasActualesList = NotaParser.stringToNotas(getRcmNuevo().getNotas());
                this.fase2 = Boolean.TRUE;
                //cargar el funcionario por defecto de la oficina
                Oficina oficina = (Oficina) super.getFromSession("oficina");
                super.rcmNuevo.setFuncionarioQueAutoriza(oficina.getFuncionarioResponsable());
                this.naDeclaranteEditables = Boolean.FALSE;

                //
                super.saveOk = Boolean.FALSE;
                this.permitirGrabar = Boolean.TRUE;
            }
        } catch (ParseException ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        //HU-85 Inicio
        return permitirContinuar;
        //HU-85 Fin
    }

    /**
     * Carga los motivos de reemplazo dado el tipo antecedente
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Actualiza la vista.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void changeDocAntecedente() {
        try {
            conservarDatos = false;
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            map.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            map.put("codTipoDocAntecedente", super.tipoAntedenteSelected);
            map.put("aplica", Boolean.TRUE);
            this.motivosReemplazo = this.daoTipoDocumentoAntecedenteRCM.
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map);
            //HU-85 Inicio
            RequestContext.getCurrentInstance().update("mainForm:panelDocAntecedenteMotivo");
            //HU-85 Fin
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Carga la información del RCM luego de seleccionar los motivos de
     * reemplazo
     *
     * @return null para que la navegación continúe en la misma página
     *
     * Modificado: Incluir en el nuevo registro la descripción del documento
     * antecedente. Autor: Leonardo Herrera Rojas Fecha: 22-04-2015
     * 
     * <p>
     * Modificación:
     * <ul>
     * <li>Se añade el valor {@link #NOTA_LIBRO_VARIOS NOTA_LIBRO_VARIOS} a la
     * descripcion de la nota cuando se trata de un libro de varios.</li>
     * </ul>
     * 2018-03-01<br>
     * José Polo.
     * </p>
     *
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se traslada el limpiar los campos de denunciante y información
     * del documento antecedente al handleFlow.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return null para que la navegación continúe en la misma página
     */
    public String goToFase3() {
        try {
            this.fase3 = Boolean.TRUE;

//            this.rcmNuevo.setEntidadQueAcredita(this.entidadAcredita != null 
//                    ? this.entidadAcredita.toString() : "");
//            String oficina = (String) super.getFromSession("oficina");
//            this.getRcmNuevo().setEntidadQueAcredita(oficina);
            NumDocValidations n = new NumDocValidations(this.locale);
            editMap = new HashMap<String, DatosFormularioNota>();
            Map<String, List> tempParam = new HashMap<String, List>();
            tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
            List<TipoAntecedenteNotaRCx> toFind = this.daoTipoDocumentoAntecedenteRCM.findByAttributeByOrValues(tempParam, null);
            tempParam.clear();
            List toQuery = new ArrayList();
            toQuery.add(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"));
            tempParam.put("tipo", toQuery);
            toQuery = new ArrayList();
            toQuery.add(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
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

            this.guessMunicipioCapitulaciones();
            this.notasMap = new HashMap<String, Notas>();
            for (Notas nota : notasToQuery) {
                notasMap.put(nota.getDescripcionNota(), nota);
            }

            // duplaAttributeParams.clear();
            //duplaAttributeParams.put("tipoOficina", tiposOficinaDatosMatrimonio);
            //this.tipoOficinas = this.tipoOficinaFacade.findByAttributeByOrValues(duplaAttributeParams, "descripcion");
            //this.tipoOficinas = this.tipoOficinaFacade.findEntities();
            this.claseDocList = this.claseDocFacade.findEntities();

            Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            if (super.rcmNuevo.getClaseEntidadQueAcreditaMatrimonio() != null) {
                tipoDocumentosParam.put("tipoOficina", this.getRcmNuevo().getClaseEntidadQueAcreditaMatrimonio().getTipoOficina());
                this.oficinasMatrimonioList = oficinaFacade.findEntity("Oficina.findByTipoOficina", tipoDocumentosParam);
            }
            tipoDocumentosParam.clear();
            List<String> tipoEventosParam = new ArrayList<String>();
            tipoEventosParam.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            tipoEventosParam.add(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
            tipoDocumentosParam.put("tipoEventosRCx", tipoEventosParam);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            tipoDocumentosParam.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            List<String> codTipoDocAntecedenteParam = new ArrayList<String>();
            codTipoDocAntecedenteParam.add(this.tipoAntedenteSelected);
            if (this.getRcmNuevo().getTipoDocAntecedente() != null
                    && this.getRcmNuevo().getTipoDocAntecedente().getCodTipoDocAntecedente() != null) {
                codTipoDocAntecedenteParam.add(this.getRcmNuevo().getTipoDocAntecedente().getCodTipoDocAntecedente());
                tipoDocumentosParam.put("codTipoDocAntecedente", codTipoDocAntecedenteParam);
                super.notasForCorreccion = this.notaFacade.findEntity("Notas.findByIdDocAntecedentesRCEvento", tipoDocumentosParam);
            } else {
                tipoDocumentosParam.put("codTipoDocAntecedente", codTipoDocAntecedenteParam);
                super.notasForCorreccion = this.notaFacade.findEntity("Notas.findByIdDocAntecedentesRCEvento", tipoDocumentosParam);
            }

            if (this.getRcmNuevo().getPaisCelebracion() != null
                    && this.getRcmNuevo().getPaisCelebracion().getDescripcion() != null
                    && !this.getRcmNuevo().getPaisCelebracion().getDescripcion().isEmpty()) {
                if (this.getRcmNuevo().getPaisCelebracion().getTieneDpto()) {
                    this.departamentoList = this.departamentoFacade.findEntity("Depto.findByColombia", null);
                } else {
                    this.departamentoList = this.departamentoFacade.findEntity("Depto.findByExterior", null);
                }
                if (this.getRcmNuevo().getDeptoCelebracion() != null) {
                    tipoDocumentosParam = new HashMap<String, Object>();
                    tipoDocumentosParam.put("pais", this.getRcmNuevo().getPaisCelebracion());
                    tipoDocumentosParam.put("depto", this.getRcmNuevo().getDeptoCelebracion());
                    this.municipioList = municipioFacade.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
                }
            }

            String serial = this.noSerial.toString();

            if (serial != null && serial.length() < 10) {
                String str = "";

                for (int i = 1; i <= (10 - serial.length()); i++) {
                    str += "0";
                }

                serial = str + serial;
            }

            Map<String, Object> map = new HashMap<String, Object>();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZA_A"));
            Notas nota74 = notaFacade.find("Notas.findByDescripcionNota", map);
            SimpleDateFormat ddmmyyyy = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = ddmmyyyy.format(fechaInscripcion);
            nota74.setDescripcionUsuario(super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                    "nota74", serial.replaceAll("\\\\.", ""), fechaFormateada));
            nota74.setEditable(Boolean.FALSE);
            nota74.setNotForDelete(Boolean.TRUE);
            //if (this.notasNuevasList == null) {
            this.notasNuevasList = new ArrayList<Notas>();
            //}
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
                newNota.setDescripcionUsuario(NOTA_LIBRO_VARIOS);
                this.notasNuevasList.add(newNota);
            }
            for (Integer idAntecedenteNota : this.motivosReemplazoSelected) {
                TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx = this.daoTipoDocumentoAntecedenteRCM.find(idAntecedenteNota);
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
                    = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);

            TipoDocAntecedente tipoAntecedente = tipoDocAntecedenteFacade.find(this.tipoAntedenteSelected);
            super.rcmNuevo.setTipoDocAntecedente(tipoAntecedente);

            if (!this.descripcionAntecedente.equals("")) {
                Notas newNota = new Notas();
                newNota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                newNota.setDescripcionUsuario(tipoAntecedente.getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
                newNota.setTieneFirma(true);
                this.notasNuevasList.add(newNota);
            }

            if (!this.editMap.containsKey("capitulacionesMatrimoniales")) {
                this.numNotariaNoEditable = Boolean.TRUE;
            } else {
                this.numNotariaNoEditable = Boolean.FALSE;
            }

            StringBuilder camposInconsistencia = new StringBuilder();

            if (!this.editMap.containsKey("lugarCelebracion")) {
                Pais p = this.rcmNuevo.getPaisCelebracion();
                Depto d = this.rcmNuevo.getDeptoCelebracion();
                Mpio m = this.rcmNuevo.getMpioCelebracion();

                String campo;

                if (p == null) {
                    campo = "label.lugar.pais";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PaisCelebracion"));

                    this.editMap.put("lugarCelebracion", new DatosFormularioNota());
                }

                if (p != null && p.getTieneDpto() != null && p.getTieneDpto() && (d == null || d.getCodDepto() <= 0)) {
                    campo = "label.lugar.departamento";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_DptoCelebracion"));

                    this.editMap.put("lugarCelebracion", new DatosFormularioNota());
                }

                if (m == null) {
                    campo = "label.lugar.municipio";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_MpioClebracion"));

                    this.editMap.put("lugarCelebracion", new DatosFormularioNota());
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

                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.lugar.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            p != null ? (p.getDescripcion() != null ? p.getDescripcion() : String.valueOf(p.getCodPais())) : "null",
                            d != null ? d.getCodDepto() == 0 ? d.getCodDepto() : (d.getDescripcion() != null ? d.getDescripcion() : String.valueOf(d.getCodDepto())) : "null",
                            String.valueOf(m.getCodMpio()));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_MpioClebracion"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_MpioClebracion"));

                        this.editMap.put("lugarCelebracion", new DatosFormularioNota());
                    }
                }

                if (d != null
                        && (d.getDescripcion() == null || d.getDescripcion().isEmpty())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.dpto.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            String.valueOf(d.getCodDepto()));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_DptoCelebracion"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_DptoCelebracion"));

                        this.editMap.put("lugarCelebracion", new DatosFormularioNota());
                    }
                }

                if (p != null
                        && (p.getDescripcion() == null || p.getDescripcion().isEmpty())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.pais.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            String.valueOf(p.getCodPais()));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_PaisCelebracion"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PaisCelebracion"));

                        this.editMap.put("lugarCelebracion", new DatosFormularioNota());
                    }
                }
            }

            if (!this.editMap.containsKey("fechaCelebracion")) {
                if (this.rcmNuevo.getFechaCelebracionMatrimonio() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.fecha.celebracion"));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_FchCelebracion"));

                    this.editMap.put("fechaCelebracion", new DatosFormularioNota());
                }
            }

            if (!this.editMap.containsKey("claseMatrimonio")) {
                if (this.rcmNuevo.getClaseMatrimonio() != null
                        && this.rcmNuevo.getClaseMatrimonio().getCodClaseMatrimonio() != null
                        && !this.rcmNuevo.getClaseMatrimonio().getCodClaseMatrimonio().isEmpty()
                        && (this.rcmNuevo.getClaseMatrimonio().getDescripcion() == null || this.rcmNuevo.getClaseMatrimonio().getDescripcion().isEmpty())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.clasematrimonio.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            this.rcmNuevo.getClaseMatrimonio().getCodClaseMatrimonio());

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseMatrimonio"));

                    this.editMap.put("claseMatrimonio", new DatosFormularioNota());
                }

                if (this.rcmNuevo.getClaseMatrimonio() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "claseMatrimonio"));

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_ClaseMatrimonio"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseMatrimonio"));
                    }

                    this.editMap.put("claseMatrimonio", new DatosFormularioNota());
                }
            }

            if (!this.editMap.containsKey("claseDocumentoContrayente")) {
                if (this.rcmNuevo.getClaseDocContrayente() != null
                        && this.rcmNuevo.getClaseDocContrayente().getClaseDoc() != null
                        && !this.rcmNuevo.getClaseDocContrayente().getClaseDoc().isEmpty()
                        && (this.rcmNuevo.getClaseDocContrayente().getDescripcion() == null || this.rcmNuevo.getClaseDocContrayente().getDescripcion().isEmpty())) {
                    String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.clasedoc.indefinido",
                                    this.rcmNuevo.getClaseDocContrayente().getClaseDoc());

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocC"));
                }

                if (this.rcmNuevo.getClaseDocContrayente() != null
                        && (!n.validarNumDocClaseTipoDato(this.rcmNuevo.getClaseDocContrayente().getClaseDoc(), this.rcmNuevo.getNumDocContrayente())
                        || !n.validarNumDocClase(this.rcmNuevo.getClaseDocContrayente().getClaseDoc(), this.rcmNuevo.getNumDocContrayente())
                        || !n.validarNumDocClaseMax(this.rcmNuevo.getClaseDocContrayente().getClaseDoc(), this.rcmNuevo.getNumDocContrayente()))) {
                    String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + n.getMsgResultado();

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocC"));
                }
            }

            if (!this.editMap.containsKey("claseDocumentoLaContrayente")) {
                if (this.rcmNuevo.getClaseDocDeLaContrayente() != null
                        && this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc() != null
                        && !this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().isEmpty()
                        && (this.rcmNuevo.getClaseDocDeLaContrayente().getDescripcion() == null || this.rcmNuevo.getClaseDocDeLaContrayente().getDescripcion().isEmpty())) {
                    String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.clasedoc.indefinido",
                                    this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocLC"));
                }

                if (this.rcmNuevo.getClaseDocDeLaContrayente() != null
                        && (!n.validarNumDocClaseTipoDato(this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), this.rcmNuevo.getNumDocDeLaContrayente())
                        || !n.validarNumDocClase(this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), this.rcmNuevo.getNumDocDeLaContrayente())
                        || !n.validarNumDocClaseMax(this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), this.rcmNuevo.getNumDocDeLaContrayente()))) {
                    String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + n.getMsgResultado();

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocLC"));
                }
            }

            if (!this.editMap.containsKey("datosDeclarante")) {
                if (this.rcmNuevo.getTipoDeclarante() != null
                        && !this.rcmNuevo.getTipoDeclarante().isEmpty()
                        && !this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))
                        && !this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.declarante.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            this.rcmNuevo.getTipoDeclarante());

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclarante"));
                } else if (this.rcmNuevo.getTipoDeclarante() == null || this.rcmNuevo.getTipoDeclarante().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio",
                            FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.tipo.denunciante"));

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclarante"));
                }

                if (this.rcmNuevo.getTipoDeclarante() != null && !this.rcmNuevo.getTipoDeclarante().isEmpty()) {
                    if (this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))
                            && this.rcmNuevo.getTipoDeclaranteJuridico() == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.campo.vacio",
                                FacesMessage.SEVERITY_ERROR,
                                super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "reemplazo.serial.rcm.tipoDeclaranteJuridico"));

                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclaranteJ"));
                    } else if (this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                        String campo;

                        if (this.rcmNuevo.getClaseDocDeclarante() == null) {
                            campo = "label.clasedoc";

                            String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocD"));
                        }

                        if (this.rcmNuevo.getClaseDocDeclarante() != null
                                && !PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(this.rcmNuevo.getClaseDocDeclarante().getClaseDoc())
                                && (this.rcmNuevo.getNumDocDeclarante() == null || this.rcmNuevo.getNumDocDeclarante().isEmpty())) {
                            campo = "label.numdoc";

                            String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocD"));
                        }

                        if (this.rcmNuevo.getClaseDocDeclarante() != null
                                && (!n.validarNumDocClaseTipoDato(this.rcmNuevo.getClaseDocDeclarante().getClaseDoc(), this.rcmNuevo.getNumDocDeclarante())
                                || !n.validarNumDocClase(this.rcmNuevo.getClaseDocDeclarante().getClaseDoc(), this.rcmNuevo.getNumDocDeclarante())
                                || !n.validarNumDocClaseMax(this.rcmNuevo.getClaseDocDeclarante().getClaseDoc(), this.rcmNuevo.getNumDocDeclarante()))) {
                            String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + n.getMsgResultado();

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_NumDocD"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocD"));
                            }
                        }

                        if (this.rcmNuevo.getClaseDocDeclarante() != null
                                && PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION").equalsIgnoreCase(this.rcmNuevo.getClaseDocDeclarante().getClaseDoc())
                                && this.rcmNuevo.getNumDocDeclarante() != null && !this.rcmNuevo.getNumDocDeclarante().isEmpty()) {
                            String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.numdoc.clasedoc",
                                            PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"));

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_NumDocD"))) {
                                camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                                camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocD"));
                            }
                        }

                        if (this.rcmNuevo.getPrimerApellidoDenunciante() == null || this.rcmNuevo.getPrimerApellidoDenunciante().isEmpty()) {
                            campo = "label.apellido1";

                            String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PApellidoD"));
                        }

                        if (this.rcmNuevo.getPrimerNombreDenunciante() == null || this.rcmNuevo.getPrimerNombreDenunciante().isEmpty()) {
                            campo = "label.nombre1";

                            String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                                    + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PNombreD"));
                        }
                    }
                }

                if (this.rcmNuevo.getClaseDocDeclarante() != null
                        && this.rcmNuevo.getClaseDocDeclarante().getClaseDoc() != null
                        && !this.rcmNuevo.getClaseDocDeclarante().getClaseDoc().isEmpty()
                        && (this.rcmNuevo.getClaseDocDeclarante().getDescripcion() == null || this.rcmNuevo.getClaseDocDeclarante().getDescripcion().isEmpty())) {
                    String str = this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.declarante") + ": "
                            + this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.clasedoc.indefinido",
                                    this.rcmNuevo.getClaseDocDeclarante().getClaseDoc());

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, str, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocD"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocD"));
                    }
                }

                /* 
                 * Si el tipo de declarante es jurídico y el tipo de declarante jurídico no aplica en 
                 * reemplazo de matrimonio, debe ser mostrado de todas formas.
                 */
                if (this.rcmNuevo.getTipoDeclarante() != null
                        && this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))
                        && this.claseDocumentoDenuncianteJuridico != null
                        && !this.claseDocumentoDenuncianteJuridico.isEmpty()) {
                    boolean existe = false;

                    if (this.rcmNuevo.getTipoDeclaranteJuridico() != null
                            && this.rcmNuevo.getTipoDeclaranteJuridico().getDescripcion() == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.declarante.juridico.indefinido",
                                FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

                        if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclaranteJ"))) {
                            camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                            camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclaranteJ"));
                        }

                        this.rcmNuevo.getTipoDeclaranteJuridico().setDescripcion(this.rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                    }

                    /*
                     * Por FAE 50 no se muestra el tipo de declarante jurídico que no aplica.
                    for (TipoDeclaranteJuridicoRCx t: this.claseDocumentoDenuncianteJuridico) {
                        if (t.getTipoDeclaranteJuridico().equals(this.rcmNuevo.getTipoDeclaranteJuridico())) {
                            existe = true;
                            break;
                        }
                    }
                    
                    if (!existe) {
                        TipoDeclaranteJuridicoRCx t = new TipoDeclaranteJuridicoRCx();
                        t.setAplica(Boolean.TRUE);
                        t.setTipoRC(Rcm.class.getSimpleName().toUpperCase());
                        t.setTipoDeclaranteJuridico(this.rcmNuevo.getTipoDeclaranteJuridico());
                        
                        this.claseDocumentoDenuncianteJuridico.add(t);
                    }*/
                } else if (this.rcmNuevo.getTipoDeclaranteJuridico() != null
                        && (this.rcmNuevo.getTipoDeclaranteJuridico().getDescripcion() == null
                        || this.rcmNuevo.getTipoDeclaranteJuridico().getDescripcion().isEmpty())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.declarante.juridico.indefinido",
                            FacesMessage.SEVERITY_ERROR,
                            this.rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclaranteJ"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_TipoDeclaranteJ"));
                    }

                    this.rcmNuevo.getTipoDeclaranteJuridico().setDescripcion(this.rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                }

                /* 
                 * Si la clase de documento de la contrayente no aplica en 
                 * reemplazo de matrimonio, debe ser mostrado de todas formas.
                 * Por FAE 50 - 2015 no se debe mostrar.
                 */
 /*if (this.rcmNuevo.getClaseDocDeclarante()!= null 
                        && this.rcmNuevo.getClaseDocDeclarante().getDescripcion() != null 
                        && !this.rcmNuevo.getClaseDocDeclarante().getDescripcion().isEmpty()
                        && this.claseDocumentosLaContrayente != null
                        && !this.claseDocumentosLaContrayente.isEmpty()) {
                    boolean existe = false;
                    
                    for (TipoDocRCx t: this.claseDocumentosDenunciante) {
                        if (t.getTipoDoc().equals(this.rcmNuevo.getClaseDocDeclarante())) {
                            existe = true;
                            break;
                        }
                    }
                    
                    if (!existe) {
                        TipoDocRCx t = new TipoDocRCx();
                        t.setAplica(Boolean.TRUE);
                        t.setTipoRC(Rcm.class.getSimpleName().toUpperCase());
                        t.setTipoDoc(this.rcmNuevo.getClaseDocDeclarante());
                        
                        this.claseDocumentosDenunciante.add(t);
                    }
                }*/
            } else if (this.rcmNuevo.getClaseDocDeclarante() != null
                    && !this.rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                this.naDeclaranteEditables = Boolean.TRUE;
            }

            if (!this.editMap.containsKey("claseDocumentoContrayente")) {
                String campo;

                //La Contreayente
                if (this.rcmNuevo.getClaseDocDeLaContrayente() == null) {
                    campo = "label.clasedoc";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocLC"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocLC"));
                    }

                    this.rcmNuevo.setClaseDocDeLaContrayente(new ClaseDoc());
                } else if (!this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))
                        && (this.rcmNuevo.getNumDocDeLaContrayente() == null || this.rcmNuevo.getNumDocDeLaContrayente().isEmpty())) {
                    campo = "label.numdoc";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_NumDocLC"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocLC"));
                    }
                }

                if (this.rcmNuevo.getPrimerApellidoDeLaContrayente() == null || this.rcmNuevo.getPrimerApellidoDeLaContrayente().isEmpty()) {
                    campo = "label.apellido1";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PApellidoLC"));
                }

                if (this.rcmNuevo.getPrimerNombreDeLaContrayente() == null || this.rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty()) {
                    campo = "label.nombre1";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PNombreLC"));
                }

//                if (this.rcmNuevo.getFechaNacLaContrayente() == null) {
//                    campo = "label.fecha.nacimiento";
//                    
//                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") + ": "
//                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio", 
//                                                     super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));
//                    
//                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
//                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//                    
//                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
//                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_FchNacLC"));
//                }
                //El Contreayente
                if (this.rcmNuevo.getClaseDocContrayente() == null) {
                    campo = "label.clasedoc";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocC"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_ClaseDocC"));
                    }

                    this.rcmNuevo.setClaseDocContrayente(new ClaseDoc());
                } else if (!this.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))
                        && (this.rcmNuevo.getNumDocContrayente() == null || this.rcmNuevo.getNumDocContrayente().isEmpty())) {
                    campo = "label.numdoc";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    if (!Arrays.asList(camposInconsistencia.toString().split(",")).contains(PropertyGetter.getConfigProperty("CI_RCM_NumDocC"))) {
                        camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                        camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_NumDocC"));
                    }
                }

                if (this.rcmNuevo.getPrimerApellidoContrayente() == null || this.rcmNuevo.getPrimerApellidoContrayente().isEmpty()) {
                    campo = "label.apellido1";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PApellidoC"));
                }

                if (this.rcmNuevo.getPrimerNombreContrayente() == null || this.rcmNuevo.getPrimerNombreContrayente().isEmpty()) {
                    campo = "label.nombre1";

                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                    super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);

                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_PNombreC"));
                }

//                if (this.rcmNuevo.getFechaNacElContrayente() == null) {
////                    campo = "label.fecha.nacimiento";
//                    
////                    String msg = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") + ": "
////                            + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio", 
////                                                     super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));
//                    
////                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null);
////                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//                    
//                    camposInconsistencia.append(camposInconsistencia.toString().isEmpty() ? "" : ",");
//                    camposInconsistencia.append(PropertyGetter.getConfigProperty("CI_RCM_FchNacC"));
//                }
                /* 
                 * Si la clase de documento de la contrayente no aplica en 
                 * reemplazo de matrimonio, debe ser mostrado de todas formas.
                 * Por FAE 50 - 2015 no se debe mostrar.
                 */
 /*if (this.rcmNuevo.getClaseDocDeLaContrayente() != null 
                        && this.rcmNuevo.getClaseDocDeLaContrayente().getDescripcion() != null 
                        && !this.rcmNuevo.getClaseDocDeLaContrayente().getDescripcion().isEmpty()
                        && this.claseDocumentosLaContrayente != null
                        && !this.claseDocumentosLaContrayente.isEmpty()) {
                    boolean existe = false;
                    
                    for (TipoDocRCx t: this.claseDocumentosLaContrayente) {
                        if (t.getTipoDoc().equals(this.rcmNuevo.getClaseDocDeLaContrayente())) {
                            existe = true;
                            break;
                        }
                    }
                    
                    if (!existe) {
                        TipoDocRCx t = new TipoDocRCx();
                        t.setAplica(Boolean.TRUE);
                        t.setTipoRC(Rcm.class.getSimpleName().toUpperCase());
                        t.setTipoDoc(this.rcmNuevo.getClaseDocDeLaContrayente());
                        
                        this.claseDocumentosLaContrayente.add(t);
                    }
                }*/
 /* 
                 * Si la clase de documento del contrayente no aplica en 
                 * reemplazo de matrimonio, debe ser mostrado de todas formas.
                 * Por FAE 50 - 2015 no se debe mostrar.
                 */
 /*if (this.rcmNuevo.getClaseDocContrayente() != null 
                        && this.rcmNuevo.getClaseDocContrayente().getDescripcion() != null 
                        && !this.rcmNuevo.getClaseDocContrayente().getDescripcion().isEmpty()
                        && this.claseDocumentosElContrayente != null
                        && !this.claseDocumentosElContrayente.isEmpty()) {
                    boolean existe = false;
                    
                    for (TipoDocRCx t: this.claseDocumentosElContrayente) {
                        if (t.getTipoDoc().equals(this.rcmNuevo.getClaseDocContrayente())) {
                            existe = true;
                            break;
                        }
                    }
                    
                    if (!existe) {
                        TipoDocRCx t = new TipoDocRCx();
                        t.setAplica(Boolean.TRUE);
                        t.setTipoRC(Rcm.class.getSimpleName().toUpperCase());
                        t.setTipoDoc(this.rcmNuevo.getClaseDocContrayente());
                        
                        this.claseDocumentosElContrayente.add(t);
                    }
                }*/
            }

            if (!this.editMap.containsKey("hijosLegitimados")
                    && this.rcmNuevo.getErrorHijoLegitimado() != null && !this.rcmNuevo.getErrorHijoLegitimado().isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "error.validar.hijolegitimo.estructura",
                        FacesMessage.SEVERITY_ERROR);

                this.permitirGrabar = Boolean.FALSE;
            }

            if (this.editMap.containsKey("numeroDocumentoContrayente")) {
                if (this.rcmNuevo.getClaseDocContrayente() == null) {
                    this.rcmNuevo.setClaseDocContrayente(new ClaseDoc(""));
                }

                String claseSinInformacion = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");

                if (this.rcmNuevo.getClaseDocContrayente() != null
                        && this.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(claseSinInformacion.trim())) {
                    this.editMap.remove("numeroDocumentoContrayente");
                }
            }

            if (this.editMap.containsKey("numeroDocumentoLaContrayente")) {
                if (this.rcmNuevo.getClaseDocDeLaContrayente() == null) {
                    this.rcmNuevo.setClaseDocDeLaContrayente(new ClaseDoc(""));
                }

                String claseSinInformacion = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");

                if (this.rcmNuevo.getClaseDocDeLaContrayente() != null
                        && this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim().equalsIgnoreCase(claseSinInformacion.trim())) {
                    this.editMap.remove("numeroDocumentoLaContrayente");
                }
            }

            this.rcmNuevo.setNumDocContrayente(n.restaurarNumDoc(this.rcmNuevo.getClaseDocContrayente() != null && this.rcmNuevo.getClaseDocContrayente().getClaseDoc() != null ? this.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim() : null,
                    this.rcmNuevo.getNumDocContrayente()));
            this.rcmNuevo.setNumDocDeLaContrayente(n.restaurarNumDoc(this.rcmNuevo.getClaseDocDeLaContrayente() != null && this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc() != null ? this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim() : null,
                    this.rcmNuevo.getNumDocDeLaContrayente()));
            this.rcmNuevo.setNumDocDeclarante(n.restaurarNumDoc(this.rcmNuevo.getClaseDocDeclarante() != null && this.rcmNuevo.getClaseDocDeclarante().getClaseDoc() != null ? this.rcmNuevo.getClaseDocDeclarante().getClaseDoc().trim() : null,
                    this.rcmNuevo.getNumDocDeclarante()));

            //HU- 85 Se traslada el limpiar los datos de denunciante y 
            //información del documento antecedente al handleFlow
            this.rcmNuevo.setCamposInconsistencia(camposInconsistencia.toString());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return null;
    }

    /**
     * Permite modificar el documento antecedente y las notas de reemplazo
     */
    public void modificarAntecedente(boolean abrirDialogo) {
        if (abrirDialogo) {
            this.modAntecedente = true;
        } else {
            this.modAntecedente = false;
            this.goToFase3();
        }
    }

    /**
     * Carga las notas que deben corregidas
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
     * Obtiene el municipio de Capitulaciones
     */
    public void guessMunicipioCapitulaciones() {
        try {
            if (this.getRcmNuevo() != null) {
                if (super.rcmNuevo.getEntidadCapitulaciones() != null) {
                    if (this.getRcmNuevo().getEntidadCapitulaciones().getMpio() != null
                            && this.getRcmNuevo().getEntidadCapitulaciones().getMpio() != 0) {
                        Map<String, Object> duplaParams = new HashMap<String, Object>();
                        duplaParams.put("pais", this.getRcmNuevo().getEntidadCapitulaciones().getPais());
                        duplaParams.put("depto", this.getRcmNuevo().getEntidadCapitulaciones().getDepto());
                        duplaParams.put("mpio", this.getRcmNuevo().getEntidadCapitulaciones().getMpio());
                        Mpio municipioTemp = this.municipioFacade.find("Mpio.findByLugar", duplaParams);
                        if (municipioTemp != null) {
                            this.municipioCapitulaciones = municipioTemp.getDescripcion();
                        }
                    }
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Valida el denunciante
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * 2017-11-08<br>
     * José Polo.
     * </p>
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateElDenunciante() {
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (/*notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_DATOS_DECLARANTE"))
                    && */PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").equals(getRcmNuevo().getTipoDeclarante())) {
                if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(getRcmNuevo().getClaseDocDeclarante().getClaseDoc())) {
                    int cantMaximaDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_CC"));

                    if (this.rcmNuevo.getNumDocDeclarante() == null) {
                    } else if (!super.rcmNuevo.getNumDocDeclarante().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocDeclarante(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.declarante.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeclarante().getClaseDoc(), super.rcmNuevo.getNumDocDeclarante())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocDeclarante(),
                                this.getRcmNuevo().getClaseDocDeclarante().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocDeclarante(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("aNINuip", Long.parseLong(this.getRcmNuevo().getNumDocDeclarante()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoDenunciante.containsKey(ani.getVIGId())) {
                                this.getRcmNuevo().setPrimerApellidoDenunciante(ani.getANIApellido1());
                                if (ani.getPARId() != null) {
                                    if (ani.getPARId() != 0) {
                                        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                                        Particula p = daoPart.find("Particula.findByPARId",
                                                new String[]{"pARId"},
                                                ani.getPARId());
                                        super.getRcmNuevo().setSegundoApellidoDenunciante(p.getPARDescr() + " " + ani.getANIApellido2());
                                    } else {
                                        super.getRcmNuevo().setSegundoApellidoDenunciante(ani.getANIApellido2());
                                    }   
                                } else {
                                    super.getRcmNuevo().setSegundoApellidoDenunciante(ani.getANIApellido2());
                                }
                                this.getRcmNuevo().setPrimerNombreDenunciante(ani.getANINombre1());
                                this.getRcmNuevo().setSegundoNombreDenunciante(ani.getANINombre2());
                                this.getRcmNuevo().setSegundoNombreDenunciante(ani.getANINombre2());
                            } else {
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoDenuncianteEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                        this.getRcmNuevo().getClaseDocDeclarante().getClaseDoc(),
                                        this.getRcmNuevo().getNumDocDeclarante(),
                                        vigencia.getVIGDescr());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            }
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoDenuncianteNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    this.getRcmNuevo().getClaseDocDeclarante().getClaseDoc(),
                                    this.getRcmNuevo().getNumDocDeclarante());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                        }
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(getRcmNuevo().getClaseDocDeclarante().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocDeclarante() == null) {
                    } else if (super.rcmNuevo.getNumDocDeclarante() != null
                            && !super.rcmNuevo.getNumDocDeclarante().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocDeclarante(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.declarante.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeclarante().getClaseDoc().trim(), super.rcmNuevo.getNumDocDeclarante())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocDeclarante(),
                                this.getRcmNuevo().getClaseDocDeclarante().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocContrayente(null);
                    } else {
                        SircTI sircTI = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("numDocIdentidad", this.getRcmNuevo().getNumDocDeclarante());
                            sircTI = this.sircTIFacade.find("SircTI.findByNumDocIdentidad", map);
                        } else {
                            List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(this.getRcmNuevo().getNumDocDeclarante());
                            if (sircTIList != null && !sircTIList.isEmpty()) {
                                if (sircTIList.size() > 1) {
                                    Object[] messageArguments = {"ReemplazoSerialRCMCtrl.validateElDenunciante", this.getRcmNuevo().getNumDocDeclarante()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircTI = sircTIList.get(0);
                            }
                        }
                        if (sircTI != null) {
                            this.getRcmNuevo().setPrimerApellidoDenunciante(sircTI.getApellido1());
                            this.getRcmNuevo().setSegundoApellidoDenunciante(sircTI.getApellido2());
                            this.getRcmNuevo().setPrimerNombreDenunciante(sircTI.getNombre1());
                            this.getRcmNuevo().setSegundoNombreDenunciante(sircTI.getNombre2());
                            this.getRcmNuevo().setSegundoNombreDenunciante(sircTI.getNombre2());
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoElContrayentoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    this.getRcmNuevo().getClaseDocDeclarante().getClaseDoc(),
                                    this.getRcmNuevo().getNumDocDeclarante());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return ret;
    }

    /**
     * Valida Documento del contrayente
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     *
     * Modificado: validar que el sexo de los contrayentes sea consistente
     * frente a los datos registrados en ANI Autor: Leonardo Herrera Rojas
     * Fecha: 23-04-2015
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * 2017-11-08<br>
     * José Polo.
     * </p>
     *
     */
    private Boolean validateElContrayenteDocument() {
        Boolean ret = Boolean.TRUE;
        try {
            //if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_NUMERO_DE_IDENTIFICACION_DE_LOS_CONTRAYENTES"))) {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (getRcmNuevo() != null) {
                if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(getRcmNuevo().getClaseDocContrayente().getClaseDoc())) {
                    if (this.rcmNuevo.getNumDocContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocContrayente().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocContrayente(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.contrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocContrayente(),
                                this.getRcmNuevo().getClaseDocContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocContrayente(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("aNINuip", Long.parseLong(this.getRcmNuevo().getNumDocContrayente()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                                if (ani.getANISexo() == null || !ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO"))) {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "expedir.rcm.error.sexoelcont", FacesMessage.SEVERITY_WARN);
                                    //ret = Boolean.FALSE;
                                }
                                if (ani.getPARId() == null
                                        || !ani.getPARId().equals(Integer.parseInt(PropertyGetter.getConfigProperty("PARTICULA_DE")))) {

                                    if (this.rcmNuevo.getSegundoApellidoContrayente() == null
                                            || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                        super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerApellidoContrayente() == null
                                            || this.rcmNuevo.getPrimerApellidoContrayente() == ani.getANIApellido1()) {
                                        super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerNombreContrayente() == null
                                            || this.rcmNuevo.getPrimerNombreContrayente() == ani.getANINombre1()) {
                                        super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getSegundoNombreContrayente() == null
                                            || this.rcmNuevo.getSegundoNombreContrayente() == ani.getANINombre2()) {
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                    }

                                } else {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                            "documentoElContrayenteTieneParticula", FacesMessage.SEVERITY_INFO,
                                            this.getRcmNuevo().getClaseDocContrayente().getDescripcion(),
                                            this.getRcmNuevo().getNumDocContrayente());

                                    if (this.rcmNuevo.getSegundoApellidoContrayente() == null
                                            || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                        super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerApellidoContrayente() == null
                                            || this.rcmNuevo.getPrimerApellidoContrayente() == ani.getANIApellido1()) {
                                        super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerNombreContrayente() == null
                                            || this.rcmNuevo.getPrimerNombreContrayente() == ani.getANINombre1()) {
                                        super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoNombreContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getSegundoNombreContrayente() == null
                                            || this.rcmNuevo.getSegundoNombreContrayente() == ani.getANINombre2()) {
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        this.getRcmNuevo().setSegundoApellidoContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreContrayente(ani.getANINombre1());
                                    }

                                    ret = Boolean.TRUE;
                                }
                            } else {
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoElContrayentoEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                        this.getRcmNuevo().getClaseDocContrayente().getClaseDoc(),
                                        this.getRcmNuevo().getNumDocContrayente(),
                                        vigencia.getVIGDescr());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            }
                        }
//                            else {
//                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                        "documentoLaContrayenteNoEncontrado", FacesMessage.SEVERITY_ERROR,
//                                        this.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc(),
//                                        this.getRcmNuevo().getNumDocDeLaContrayente());
//                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
//                                ret = Boolean.FALSE;
//                            }
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(getRcmNuevo().getClaseDocContrayente().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocContrayente() == null) {
                    } else if (super.rcmNuevo.getNumDocContrayente() != null
                            && !super.rcmNuevo.getNumDocContrayente().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocContrayente(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.contrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocContrayente(),
                                this.getRcmNuevo().getClaseDocContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocContrayente(null);
                    } else {
                        SircTI sircTI = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("numDocIdentidad", this.getRcmNuevo().getNumDocContrayente());
                            sircTI = this.sircTIFacade.find("SircTI.findByNumDocIdentidad", map);
                        } else {
                            List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(this.getRcmNuevo().getNumDocContrayente());
                            if (sircTIList != null && !sircTIList.isEmpty()) {
                                if (sircTIList.size() > 1) {
                                    Object[] messageArguments = {"ReemplazoSerialRCMCtrl.validateElContrayenteDocument", this.getRcmNuevo().getNumDocContrayente()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircTI = sircTIList.get(0);
                            }
                        }
                        if (sircTI != null) {
                            this.getRcmNuevo().setPrimerApellidoContrayente(sircTI.getApellido1());
                            this.getRcmNuevo().setSegundoApellidoContrayente(sircTI.getApellido2());
                            this.getRcmNuevo().setPrimerNombreContrayente(sircTI.getNombre1());
                            this.getRcmNuevo().setSegundoNombreContrayente(sircTI.getNombre2());
                            this.getRcmNuevo().setSegundoNombreContrayente(sircTI.getNombre2());
                            this.getRcmNuevo().setFechaNacElContrayente(sircTI.getFechaNacimiento());
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoElContrayentoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    this.getRcmNuevo().getClaseDocContrayente().getClaseDoc(),
                                    this.getRcmNuevo().getNumDocContrayente());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                        }
                    }
                }
            }
            //}
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return ret;
    }

    /**
     * Guarda el reemplazo serial de registro civil de matrimonio
     * <p>
     * Modificado: incluir en el nuevo registro la descripción del declarante
     * cuando el tipo de declarante es jurídico Autor: Leonardo Herrera Rojas
     * Fecha: 22-04-2015
     * </p>
     * <p>
     * Modificado: en la expedición del nuevo registro no se modifique el tipo
     * de evento del registro reemplazado Autor: Leonardo Herrera Rojas Fecha:
     * 24-04-2015
     * </p>
     * <p>Modificado </p>
     * <ul>
     * <li>HU-85 Se ajusta la nota de descripción declarante se almacene en base de datos.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return null para que la navegación continúe en la misma página
     */
    public String save() {
        try {
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;
//            ok = this.validateElContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
//            ok = this.validateLaContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateAllChild() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateElDenunciante() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateFechaCapitulaciones() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateFechaCelebracion() && ok ? Boolean.TRUE : Boolean.FALSE;

            if (!ok) {
                return null;
            }
            
            //validar si la declarante es denunciante
            if (rcmNuevo.getTipoDeclarante().equals(getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(rcmNuevo.getClaseDocDeclarante().getClaseDoc()) && rcmNuevo.getNumDocDeLaContrayente().equals(rcmNuevo.getNumDocDeclarante())) {
                   rcmNuevo.setSegundoApellidoDenunciante(rcmNuevo.getSegundoApellidoDeLaContrayente());
                }
            }

            String str;

            ok = Boolean.TRUE;

            //El Contrayente
            if (this.rcmNuevo.getPrimerApellidoContrayente() == null || this.rcmNuevo.getPrimerApellidoContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.apellido1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            } else if (this.rcmNuevo.getPrimerNombreContrayente() == null || this.rcmNuevo.getPrimerNombreContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.nombre1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            }
//            else if (this.rcmNuevo.getFechaNacElContrayente() == null) {
//                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
//                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el") 
//                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio", 
//                                                         super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.fecha.nacimiento"));
//                
//                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
//                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//                ok = Boolean.TRUE;
//            }

            //La Contrayente
            if (this.rcmNuevo.getPrimerApellidoDeLaContrayente() == null || this.rcmNuevo.getPrimerApellidoDeLaContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.apellido1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            } else if (this.rcmNuevo.getPrimerNombreDeLaContrayente() == null || this.rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.nombre1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            }
//            else if (this.rcmNuevo.getFechaNacLaContrayente() == null) {
//                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
//                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la") 
//                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio", 
//                                                         super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.fecha.nacimiento"));
//                
//                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
//                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//                ok = Boolean.TRUE;
//            }

            if (!ok) {
                return null;
            }

            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.getRcmNuevo().setCodOficinaRCM(oficina);
            Rcm rcmOld = null;

            Estados estadoInvalido = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO"));
            JpaGenericController<TipoEventoRCx> tipoEventoRCxFacade = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoReemplazoSerial = tipoEventoRCxFacade.find(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            Map<String, Object> map = new HashMap<String, Object>();
            map.clear();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZADO_POR"));
            Notas notaSerialReemplazoPor = notaFacade.find("Notas.findByDescripcionNota", map);

            if (this.onSircRcm) {
                JpaGenericController<ActualizacionesSirc> actualizacionesSircFacade = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
                map.clear();
                map.put("serial", this.noSerial.toString());
                map.put("fechaInscripcion", simpleDateFormat.parse(simpleDateFormat.format(fechaInscripcion)));
                ActualizacionesSirc actualizacionesSirc = actualizacionesSircFacade.find("ActualizacionesSirc.findBySerialFchInscripcion", map);
                if (actualizacionesSirc == null) {
                    actualizacionesSirc = new ActualizacionesSirc();
                    actualizacionesSirc.setCodOficina(oficina.getCodOficina());
                    actualizacionesSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
                    actualizacionesSirc.setSerial(this.noSerial.toString());
                    actualizacionesSirc.setFechaInscripcion(this.fechaInscripcion);
                }
                actualizacionesSirc.setFechaYHoraGrabacion(new Date());

                actualizacionesSirc.setEstadoProceso(estadoInvalido);

                actualizacionesSirc.setTipoEventoRCx(tipoEventoReemplazoSerial);

                actualizacionesSirc.setNota(notaSerialReemplazoPor);
                actualizacionesSirc.setDescripcionNota(super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                        "notaActualizacionSirc", String.valueOf(this.noSerial), simpleDateFormat.format(fechaInscripcion)));
                actualizacionesSirc.setUsuario(super.getUserLogin());
                actualizacionesSirc.setIpUsuario(super.getIpClient());
                actualizacionesSircFacade.edit(actualizacionesSirc);
            } else {
                map.clear();
                map.put("serial", this.noSerial.toString());
                map.put("fechaInscripcion", simpleDateFormat.parse(simpleDateFormat.format(fechaInscripcion)));
                map.put("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")));
                rcmOld = this.daoRcmNuevo.find("Rcm.findBySerialAndFechaInEstado", map);
                rcmOld.setEstadoProceso(estadoInvalido);
                //rcmOld.setTipoEventoRCx(tipoEventoReemplazoSerial);
                List<Notas> oldNotas = NotaParser.stringToNotas(rcmOld.getNotas());
//                notaSerialReemplazoPor.setDescripcionUsuario(super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
//                        "notaActualizacionSirc", this.noSerial, simpleDateFormat.format(fechaInscripcion)));
//                oldNotas.add(notaSerialReemplazoPor);
                rcmOld.setNotas(NotaParser.notaToString(oldNotas));
                rcmOld.setFechaYHoraGrabacion(new Date());
                rcmOld.setUsuario(super.getUserLogin());
                rcmOld.setFechaAnulacion(new Date());
                rcmOld.setUsuarioAnulacion(super.getUserLogin());
                rcmOld.setIpUsuario(super.getIpClient());
                //this.daoRcmNuevo.edit(rcmOld);
            }

            this.getRcmNuevo().setIdRCM(null);
            super.rcmNuevo.setSerial(null);
            this.getRcmNuevo().setTipoEventoRCx(tipoEventoReemplazoSerial);
            this.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            Estados estadoGrabado = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));
            this.getRcmNuevo().setEstadoProceso(estadoGrabado);
            this.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            //Capitulaciones
            if (this.getRcmNuevo().getEntidadCapitulacionesDescripcion() != null
                    && !this.getRcmNuevo().getEntidadCapitulacionesDescripcion().isEmpty()) {
                if (this.getRcmNuevo().getEntidadCapitulaciones() != null) {
                    this.getRcmNuevo().setEntidadCapitulacionesDescripcion(null);
                }
            }

            // Agregando notas que se escogieron en la validacion - mal intepretado se corrige adicionadolas en fase 3
//            for (Integer notaSelected : this.motivosReemplazoSelected) {
//                TipoAntecedenteNotaRCx notaToAdd = this.motivosReemplazoAplicables.find(notaSelected);
//                this.notasNuevasList.add(notaToAdd.getCodNota());
//            }
            //HU-85 Inicio.
            if (this.descripcionDeclarante != null) {
                if (!this.descripcionDeclarante.equals("")
                        && this.getRcmNuevo().getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    Notas newNota = new Notas();
                    newNota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                    newNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
                    newNota.setTieneFirma(true);
                    this.notasNuevasList.add(newNota);
                }
            }
            //HU-85 Fin.

            if (this.notasNuevasList != null) {
                for (Notas n : this.notasNuevasList) {
                    n.setFechaDeRegistro(null);
                }
            }

            this.getRcmNuevo().setNotas(NotaParser.notaToString(notasNuevasList));
            this.getRcmNuevo().setNotasIRG(NotaParser.notaToStringIRG(notasNuevasList));

            //Calculo Notas a Mostrar
            List<Notas> stringToNotas = NotaParser.stringToNotas(this.getRcmNuevo().getNotas());
            String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

            Map<String, String> aReemplazar = new HashMap<>();

            aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrocom"), "OTRO");

            aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
         
            this.setSizeNota(notasString.length());

            if (!validarMaxCaracteresNotas()) {
                return null;
            }

            if (!this.editMap.containsKey("fechaInscripcion")) {
                this.getRcmNuevo().setFechaInscripcion(new Date());
            }

            if (this.editMap.containsKey("datosDeclarante")
                    && this.rcmNuevo.getTipoDeclarante() != null && !this.rcmNuevo.getTipoDeclarante().isEmpty()) {
                if (this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                    this.rcmNuevo.setTipoDeclaranteJuridico(null);
                } else if (this.rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    this.rcmNuevo.setClaseDocDeclarante(null);
                    this.rcmNuevo.setNumDocDeclarante(null);
                    this.rcmNuevo.setPrimerApellidoDenunciante(null);
                    this.rcmNuevo.setSegundoApellidoDenunciante(null);
                    this.rcmNuevo.setPrimerNombreDenunciante(null);
                    this.rcmNuevo.setSegundoNombreDenunciante(null);
                }
            }

            this.getRcmNuevo().setIpUsuario(super.getIpClient());
            this.rcmNuevo.setInconsistenciaNombresDenunciante(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresElContrayente(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresLaContrayente(Boolean.FALSE);
            rcmJpaFacade.create(getRcmNuevo());

            if (rcmOld != null) {
                this.daoRcmNuevo.edit(rcmOld);
            }

            if (iniciarLibroVarios(getRcmNuevo())) {
                return null;
            }
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "grabadoSatisfactorio", FacesMessage.SEVERITY_INFO);
            super.saveOk = Boolean.TRUE;
            this.permitirGrabar = Boolean.FALSE;
        } catch (ParseException ex) {
            LOG.setLevel(Level.ALL);
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }

        return null;
    }

    /** 
     * Modificar el estado del registro a PD e iniciar el proceso de 
     * expedición del libro de varios
     * <p>Leonardo Herrera Rojas  -  04-20-2016</p>
     * <p>Modificacion</p>
     * <p>Se corrige la obtencion de los parametros modulo e item</p>
     * <p>Jose Polo - 30/10/2018</p>
     * <p>
     * Leonardo Herrera Rojas - 04-20-2016</p>
     * <p>
     * Modificacion</p>
     * <p>
     * Se corrige la obtencion de los parametros modulo e item</p>
     * <p>
     * Jose Polo - 30/10/2018</p>
     * 
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se reemplaza implementación de cambio de estado, auditoria a
     * método reutilizable y se cambia metodo de acceso.</li>
     * </ul>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param registro
     * @return Boolean resultado de validación.
     */
    public Boolean iniciarLibroVarios(Rcm registro) {
        Boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas = new ArrayList<>(NotaParser.stringToNotas(registro.getNotas()));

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

        //HU-85 Inicio.
        //cambiar el estado del registro
        actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));
        //HU-85 Fin

        return true;
    }

    /**
     * Valida Documento de la Contrayente
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     *
     * Modificado: validar que el sexo de los contrayentes sea consistente
     * frente a los datos registrados en ANI Autor: Leonardo Herrera Rojas
     * Fecha: 23-04-2015
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * 2017-11-08<br>
     * José Polo.
     * </p>
     *
     */
    private Boolean validateLaContrayenteDocument() {
        Boolean ret = Boolean.TRUE;
        try {
            //if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_NUMERO_DE_IDENTIFICACION_DE_LOS_CONTRAYENTES"))) {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (getRcmNuevo() != null) {
                if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc())) {
                    if (this.rcmNuevo.getNumDocDeLaContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocDeLaContrayente().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocDeLaContrayente(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.laContrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocDeLaContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocDeLaContrayente(),
                                this.getRcmNuevo().getClaseDocDeLaContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocDeLaContrayente(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("aNINuip", Long.parseLong(this.getRcmNuevo().getNumDocDeLaContrayente()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                                if (ani.getANISexo() == null || !ani.getANISexo().equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO"))) {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "expedir.rcm.error.sexolacont", FacesMessage.SEVERITY_WARN);
                                    //ret = Boolean.FALSE;
                                }
                                if (ani.getPARId() == null
                                        || !ani.getPARId().equals(Integer.parseInt(PropertyGetter.getConfigProperty("PARTICULA_DE")))) {

                                    if (this.rcmNuevo.getSegundoApellidoDeLaContrayente() == null
                                            || this.rcmNuevo.getSegundoApellidoDeLaContrayente() == ani.getANIApellido2()) {
                                        super.rcmNuevo.setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerApellidoDeLaContrayente() == null
                                            || this.rcmNuevo.getPrimerApellidoDeLaContrayente() == ani.getANIApellido1()) {
                                        super.rcmNuevo.setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerNombreDeLaContrayente() == null
                                            || this.rcmNuevo.getPrimerNombreDeLaContrayente() == ani.getANINombre1()) {
                                        super.rcmNuevo.setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getSegundoNombreDeLaContrayente() == null
                                            || this.rcmNuevo.getSegundoNombreDeLaContrayente() == ani.getANINombre2()) {
                                        super.rcmNuevo.setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                    }

                                } else {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                            "documentoLaContrayenteTieneParticula", FacesMessage.SEVERITY_INFO,
                                            this.getRcmNuevo().getClaseDocDeLaContrayente().getDescripcion(),
                                            this.getRcmNuevo().getNumDocDeLaContrayente());

                                    if (this.rcmNuevo.getSegundoApellidoDeLaContrayente() == null
                                            || this.rcmNuevo.getSegundoApellidoDeLaContrayente() == ani.getANIApellido2()) {
                                        super.rcmNuevo.setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerApellidoDeLaContrayente() == null
                                            || this.rcmNuevo.getPrimerApellidoDeLaContrayente() == ani.getANIApellido1()) {
                                        super.rcmNuevo.setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getPrimerNombreDeLaContrayente() == null
                                            || this.rcmNuevo.getPrimerNombreDeLaContrayente() == ani.getANINombre1()) {
                                        super.rcmNuevo.setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    } else if (this.rcmNuevo.getSegundoNombreDeLaContrayente() == null
                                            || this.rcmNuevo.getSegundoNombreDeLaContrayente() == ani.getANINombre2()) {
                                        super.rcmNuevo.setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                        this.getRcmNuevo().setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        this.getRcmNuevo().setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        this.getRcmNuevo().setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        this.getRcmNuevo().setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                    }

                                    ret = Boolean.TRUE;
                                }
                            } else {
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoLaContrayenteEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                        this.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc(),
                                        this.getRcmNuevo().getNumDocDeLaContrayente(),
                                        vigencia.getVIGDescr());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            }
                        }
//                            else {
//                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                        "documentoLaContrayenteNoEncontrado", FacesMessage.SEVERITY_ERROR,
//                                        this.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc(),
//                                        this.getRcmNuevo().getNumDocDeLaContrayente());
//                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
//                                ret = Boolean.FALSE;
//                            }
                    }
                } else if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc())) {
                    if (this.rcmNuevo.getNumDocDeLaContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocDeLaContrayente().matches("\\d+")) {
                        this.getRcmNuevo().setNumDocDeLaContrayente(null);
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.laContrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocDeLaContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocDeLaContrayente(),
                                this.getRcmNuevo().getClaseDocDeLaContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        this.getRcmNuevo().setNumDocDeLaContrayente(null);
                    } else {
                        SircTI sircTI = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("numDocIdentidad", this.getRcmNuevo().getNumDocDeLaContrayente());
                            sircTI = this.sircTIFacade.find("SircTI.findByNumDocIdentidad", map);
                        } else {
                            List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(this.getRcmNuevo().getNumDocDeLaContrayente());
                            if (sircTIList != null && !sircTIList.isEmpty()) {
                                if (sircTIList.size() > 1) {
                                    Object[] messageArguments = {"ReemplazoSerialRCMCtrl.validateLaContrayenteDocument", this.getRcmNuevo().getNumDocDeLaContrayente()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircTI = sircTIList.get(0);
                            }
                        }

                        if (sircTI != null) {
                            this.getRcmNuevo().setPrimerApellidoDeLaContrayente(sircTI.getApellido1());
                            this.getRcmNuevo().setSegundoApellidoDeLaContrayente(sircTI.getApellido2());
                            this.getRcmNuevo().setPrimerNombreDeLaContrayente(sircTI.getNombre1());
                            this.getRcmNuevo().setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                            this.getRcmNuevo().setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                            this.getRcmNuevo().setFechaNacLaContrayente(sircTI.getFechaNacimiento());
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoLaContrayenteNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    this.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc(),
                                    this.getRcmNuevo().getNumDocDeLaContrayente());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                        }
                    }
                }
            }
            //}
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return ret;
    }

    /**
     * Listener cuando cambia el valor para clase Documento Contrayente
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta la forma de actualizar propiedad del objecto RCM.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void claseDocContrayenteValueChange(ValueChangeEvent e) {
        //HU-85 Inicio
        if (e.getNewValue() instanceof ClaseDoc) {
            ClaseDoc newClaseDoc = (ClaseDoc) e.getNewValue();
            this.getRcmNuevo().setClaseDocContrayente(newClaseDoc);
            this.getRcmNuevo().setNumDocContrayente(null);
            super.resetContrayente();
            this.numDocContrayenteDeshabilitado = false;
            ClaseDoc c = this.getRcmNuevo().getClaseDocContrayente();

            if (c != null
                    && c.getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                this.editMap.remove("numeroDocumentoContrayente");
                this.getRcmNuevo().setNumDocContrayente(null);
                this.numDocContrayenteDeshabilitado = true;
            } else {
                this.editMap.put("numeroDocumentoContrayente", new DatosFormularioNota());
                this.validateElContrayenteDocument();
            }  
        }
        //HU-85 Fin
    }

    /**
     * Listener cuando cambia el valor para número Documento Contrayente
     *
     * @param e Evento de cambio de valor JSF
     */
    public void numeroDocContrayenteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocContrayente((String) e.getNewValue());
        }
        if (this.rcmNuevo.getClaseDocContrayente() != null && (this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) 
                || this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD))) {
            this.resetContrayente();
            this.validateElContrayenteDocument();
        }
        //Actualiza la vista el contrayente.
        if (this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) || this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
            this.actualizarVistaContrayente(rcmNuevo.getPrimerNombreContrayente(), rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoContrayente(),
                    rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getFechaNacElContrayente());
        }
    }

    /**
     * Listener cuando cambia el valor para clase Documento Denunciante
     *
     * @param e Evento de cambio de valor JSF
     */
    public void claseDocDenuncianteValueChange(ValueChangeEvent e) {
        ClaseDoc c = (ClaseDoc) e.getNewValue();

        if (this.getRcmNuevo().getNumDocDeclarante() != null) {
            this.getRcmNuevo().setClaseDocDeclarante(c);
            this.validateElDenunciante();
        }
        this.resetNumDenunciante();
        this.resetDeclaranteNatural();
        if (c == null
                || !c.getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            this.naDeclaranteEditables = Boolean.TRUE;
        } else {
            this.naDeclaranteEditables = Boolean.FALSE;
        }
    }
    
    /**
     * Método para gestionar la actualización en las vistas del denunciante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     * @param nombre1 Nombre uno del denunciante.
     * @param nombre2 Nombre dos del denunciante.
     * @param apellido1 Apellido uno del denunciante.
     * @param apellido2 Apellido dos del denunciante.
     */
    public void actualizarVistaDenunciante(String nombre1, String nombre2, String apellido1, String apellido2) {
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);

        String script = "actualizarCampoDocumento('" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para gestionar la actualización en las vista de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     * @param nombre1 Obtiene nombre uno de el contrayente.
     * @param nombre2 Obtiene nombre dos de el contrayente.
     * @param apellido1 Obtiene apellido uno de el contrayente.
     * @param apellido2 Obtiene apellido dos de el contrayente.
     * @param fecha Obtiene la fecha de nacimiento de el contrayente.
     */
    public void actualizarVistaContrayente(String nombre1, String nombre2, String apellido1, String apellido2, Date fecha) {
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String fechaContrayente = (fecha == null) ? "" : escapeJavaScript(dateFormat.format(fecha));
        
        String script = "actualizarCampoDocumentoContrayente('" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "','" + fechaContrayente + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para gestionar la actualización en las vista de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     * @param nombre1 Obtiene nombre uno de la contrayente.
     * @param nombre2 Obtiene nombre dos de la contrayente.
     * @param apellido1 Obtiene apellido uno de la contrayente.
     * @param apellido2 Obtiene apellido dos de la contrayente.
     * @param fecha Obtiene la fecha de nacimiento de la contrayente.
     */
    public void actualizarVistaLaContrayente(String nombre1, String nombre2, String apellido1, String apellido2, Date fecha) {
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String fechaLaContrayente = (fecha == null) ? "" : escapeJavaScript(dateFormat.format(fecha));
        
        String script = "actualizarCampoDocumentoLaContrayente('" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "','" + fechaLaContrayente + "');";
        RequestContext.getCurrentInstance().execute(script);
    }

    /**
     * Método para procesar los datos para generar script.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     * @param input id del campo.
     * @return retorna el valor en String.
     */
    private String escapeJavaScript(String input) {
        return input.replace("'", "\\'");
    }
    
    /**
     * Listener cuando cambia el valor para número Documento Denunciante
     *
     * @param e Evento de cambio de valor JSF
     */
    public void numeroDocDenuncianteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocDeclarante((String) e.getNewValue());
        }
        if(this.rcmNuevo.getClaseDocDeclarante() != null){
            this.validateElDenunciante();
        //Metodo actualiza datos de el denunciante.
        this.actualizarVistaDenunciante(rcmNuevo.getPrimerNombreDenunciante(), rcmNuevo.getSegundoNombreDenunciante(), rcmNuevo.getPrimerApellidoDenunciante(), 
                rcmNuevo.getSegundoApellidoDenunciante());
        }
    }

    /**
     * Listener cuando cambia el valor para clase Documento La Contrayente
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta la forma de actualizar propiedad del objecto RCM.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void claseDocLaContrayenteValueChange(ValueChangeEvent e) {
        //HU-85 Inicio.
        if (e.getNewValue() instanceof ClaseDoc) {
            ClaseDoc newClaseDoc = (ClaseDoc) e.getNewValue();
            this.getRcmNuevo().setClaseDocDeLaContrayente(newClaseDoc);
            this.getRcmNuevo().setNumDocDeLaContrayente(null);
            super.resetLaContrayente();
            ClaseDoc c = this.getRcmNuevo().getClaseDocDeLaContrayente();
            this.numDocdeLaContrayenteDeshabilitado = false;

            if (c != null
                    && c.getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                this.editMap.remove("numeroDocumentoLaContrayente");
                this.getRcmNuevo().setNumDocDeLaContrayente(null);
                this.numDocdeLaContrayenteDeshabilitado = true;
            } else {
                this.editMap.put("numeroDocumentoLaContrayente", new DatosFormularioNota());
                this.validateLaContrayenteDocument();
            }
        }
        //HU-85 Fin
    }

    /**
     * Listener cuando cambia el valor para número Documento La Contrayente
     *
     * @param e Evento de cambio de valor JSF
     */
    public void numeroDocLaContrayenteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocDeLaContrayente((String) e.getNewValue());
        }
        if (this.rcmNuevo.getClaseDocDeLaContrayente() != null && (this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) 
                || this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD))) {
            this.resetLaContrayente();
            this.validateLaContrayenteDocument();  
        }
        //Actualiza los datos de el contrayente.
        if (this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) || this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
            this.actualizarVistaLaContrayente(rcmNuevo.getPrimerNombreDeLaContrayente(), rcmNuevo.getSegundoNombreDeLaContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(),
                    rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getFechaNacLaContrayente());
        }
    }

    /**
     * Listener cuando cambia los valores de pestaña de búsqueda en los campos
     * serial y fecha de inscripción para volver a consultar.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void verificacionSerialFechaValueChange() {
        if (!volverBuscarRegistro) {
            fase2 = null;
            fase3 = false;
            setConservarDatos(false);
            mostrarPestanias = false;
            tipoAntedenteSelected = null;
            activaLibroVarios = false;
            validacionMensajesBusqueda = false;
            motivosReemplazoSelected = new ArrayList<>();
            this.numeroPestanias = 1;
            declaranteJuridico = false;
            declaranteNatural = false;
            entidadAcredita = null;
            
        }
        this.verificarFechaBusqueda();
    }
    /**
     * Método para validar la fecha de inscripción del registro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     */
    public void verificarFechaBusqueda(){
        Date fechaBusqueda = (Date) fechaInscripcion;
        Date fecha = new Date();
        if (fechaInscripcion != null) {
            LocalDate fechaBusquedaDate = fechaBusqueda.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (fechaBusquedaDate.isAfter(fechaDate)) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "fechaMayorActualMatrimonio", FacesMessage.SEVERITY_FATAL);
                fechaInscripcion = null;
                RequestContext.getCurrentInstance().update(
                        "mainForm:fechainscripcion");
            }
        }
    }

    /**
     * Revisa si esta la nota
     * NOTA_CORRECCION_NUMERO_DE_IDENTIFICACION_DE_LOS_CONTRAYENTES
     *
     * @return
     */
    public Boolean getNotaCorreccionDocsContrayentes() {
        if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_NUMERO_DE_IDENTIFICACION_DE_LOS_CONTRAYENTES"))) {
            return Boolean.TRUE;
        } else {
            return Boolean.FALSE;
        }
    }

    /**
     * Método para agregar un hijo legitimado.
     * <p>
     * Modificación</p>
     * <ul>
     * <li>HU-85 Se realizan validaciones de campos obligatorios.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param actionEvent Evento que ejecuta la acción
     */
    public void showAddSon(ActionEvent actionEvent) {
        //HU-85 Inicio
        if (Utilidades.isEmptyOrNullable(hijoLegitimoTarget.getSerial())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.serial.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        } else if (hijoLegitimoTarget.getFechaInscripcion() == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.fechaInscripcion.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        } //HU-85 Fin
        else {
            if (this.getRcmNuevo().getHijosLegitimos() == null) {
                this.getRcmNuevo().setHijosLegitimos(new ArrayList<HijoLegitimo>());
            }
            if (!this.findHijo(hijoLegitimoTarget)) {
                RequestContext context = RequestContext.getCurrentInstance();
                context.addCallbackParam("invalidSon", true);
                return;
            }
            if (!this.sonEditable) {
                this.getRcmNuevo().getHijosLegitimos().add(this.hijoLegitimoTarget);
            } else {
                this.hijoLegitimoClone.setClaseDocIdentidadInscrito(this.hijoLegitimoTarget.getClaseDocIdentidadInscrito());
                this.hijoLegitimoClone.setFechaInscripcion(this.hijoLegitimoTarget.getFechaInscripcion());
                this.hijoLegitimoClone.setId(this.hijoLegitimoTarget.getId());
                this.hijoLegitimoClone.setNumeroDocIdentidadInscrito(this.hijoLegitimoTarget.getNumeroDocIdentidadInscrito());
                this.hijoLegitimoClone.setPrimerApellido(this.hijoLegitimoTarget.getPrimerApellido());
                this.hijoLegitimoClone.setPrimerNombre(this.hijoLegitimoTarget.getPrimerNombre());
                this.hijoLegitimoClone.setRcm(this.hijoLegitimoTarget.getRcm());
                this.hijoLegitimoClone.setSegundoApellido(this.hijoLegitimoTarget.getSegundoApellido());
                this.hijoLegitimoClone.setSegundoNombre(this.hijoLegitimoTarget.getSegundoNombre());
                this.hijoLegitimoClone.setSerial(this.hijoLegitimoTarget.getSerial());

            }
            for (HijoLegitimo hijo : this.getRcmNuevo().getHijosLegitimos()) {
                hijo.setSelected(Boolean.FALSE);
            }
            //HU-85 Inicio
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('idHijosDlg').hide();");
            //HU-85 Fin
        }
    }
    /**
     * Intenta clonar un objeto HijoLegitimo y establece una bandera para indicar que el hijo está en modo editable.
     * 
     * @param actionEvent El evento de acción que desencadena la llamada a este método.
     */
    public void sonToEdit(ActionEvent actionEvent) {
        try {
            this.hijoLegitimoClone = (HijoLegitimo) this.hijoLegitimoTarget.clone();
            this.sonEditable = Boolean.TRUE;
        } catch (CloneNotSupportedException ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    /**
     * Este método se utiliza para iniciar la edición de un hijo legítimo.
     * 
     * @param son El objeto HijoLegitimo que se va a editar.
     * @return Siempre retorna null.
     */
    public String editSon(HijoLegitimo son) {
        try {
            this.hijoLegitimoClone = son;
            this.hijoLegitimoTarget = (HijoLegitimo) son.clone();
            this.sonEditable = Boolean.TRUE;
        } catch (CloneNotSupportedException ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return null;
    }

    /**
     * Reinicia los datos ingresados al consultar nuevamente un hijo legitimo
     * para agregarlo a tabla de hijos legítimos..
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se realiza llamado del dialogo.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return String resultado.
     */
    public String addEmptySon() {
        this.hijoLegitimoTarget = new HijoLegitimo();
        this.sonEditable = Boolean.FALSE;
        //HU-85 Inicio
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('idHijosDlg').show();");
        //HU-85 Fin
        return null;
    }

    /**
     * Listener cuando cambia el valor para serial de hijo legitimado
     *
     * @param e Evento de cambio de valor JSF
     */
    public void sonSerialValueChange(ValueChangeEvent e) {
        this.hijoLegitimoTarget.setSerial((String) e.getNewValue());
        this.findHijo(this.hijoLegitimoTarget);
    }

    /**
     * Listener cuando cambia el valor para fecha de inscripción de hijo
     * legitimado
     *
     * @param e Evento de cambio de valor JSF
     */
    public void sonFechaValueChange(ValueChangeEvent e) {
        this.hijoLegitimoTarget.setFechaInscripcion((Date) e.getNewValue());
        this.findHijo(this.hijoLegitimoTarget);
    }

    /**
     * Listener cuando cambia el valor para fecha de inscripción de hijo
     * legitimado
     *
     * @param e Evento de cambio de valor JSF
     */
    public void sonFechaValueChange(AjaxBehaviorEvent e) {
        //this.hijoLegitimoTarget.setFechaInscripcion((Date) e.getNewValue());
        this.findHijo(this.hijoLegitimoTarget);
    }

    /**
     * Listener para cuando se selecciona la fecha de inscripción de hijo
     * legitimado
     *
     * @param event Evento de selección de fecha JSF
     */
    public void handleDateSelect(SelectEvent event) {
        this.hijoLegitimoTarget.setFechaInscripcion((Date) event.getObject());
        this.findHijo(this.hijoLegitimoTarget);
    }

    /**
     * Usado para buscar un registro civil de nacimiento desde el botón de
     * consultar.
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se realizan validaciones de campos obligatorios.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void buscarHijo() {
        if (validarHijosLejitimos && this.editMap.containsKey("hijosLegitimados")){
            //HU-85 Inicio.
            if (Utilidades.isEmptyOrNullable(hijoLegitimoTarget.getSerial())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "expedir.rcm.serial.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
            } //HU-85 Fin
            else if (hijoLegitimoTarget.getFechaInscripcion() == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "expedir.rcm.fechaInscripcion.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
            } else {
                this.findHijo(this.hijoLegitimoTarget);
            }
        }
    }

    /**
     * Busca un hijo en la base de datos
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * 2017-09-26<br>
     * José Polo.
     * </p>
     *
     * @param hijoLegitimo Hijo que será buscado
     * @return Verdadero si encuentra el hijo y falso en caso contrario
     */
    private Boolean findHijo(HijoLegitimo target) {
        Boolean ret = Boolean.TRUE;

        if (target.getSerial() != null
                && target.getFechaInscripcion() != null) {
            try {
                String serial = target.getSerial();

                if (serial != null && serial.length() < 10) {
                    String str = "";

                    for (int i = 1; i <= (10 - serial.length()); i++) {
                        str += "0";
                    }

                    serial = str + serial;
                }

                boolean errorDatos = false;
                String campo = "";

                Map<String, Object> map = new HashMap<String, Object>();
                map.put("serial", serial);
                map.put("fechaInscripcion", simpleDateFormat.parse(
                        simpleDateFormat.format(target.getFechaInscripcion())));
                SircRCNNuip sircRCNNuip = null;

                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    sircRCNNuip = this.sircRCNNuipFacade.find("SircRCNNuip.findBySerialAndFechaInscripcion", map);
                } else {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, target.getFechaInscripcion());
                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        if (sircRCNNuipList.size() > 1) {
                            Object[] messageArguments = {"ReemplazoSerialRCMCtrl.findHijo", serial + " " + target.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        sircRCNNuip = sircRCNNuipList.get(0);
                    }
                }

                if (sircRCNNuip != null) {
                    if (sircRCNNuip.getClaseDoc() != null && !sircRCNNuip.getClaseDoc().isEmpty()) {
                        ClaseDoc c = this.claseDocFacade.find(sircRCNNuip.getClaseDoc());

                        if (c == null) {
                            c = this.claseDocFacade.find(PropertyGetter.getConfigProperty("OTRO"));
                        }

                        target.setClaseDocIdentidadInscrito(c);
                    } else {
                        target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                    }

                    target.setNumeroDocIdentidadInscrito(sircRCNNuip.getNUIPNumerico() != null ? sircRCNNuip.getNUIPNumerico() : "");
                    target.setPrimerApellido(sircRCNNuip.getApellido1());
                    target.setPrimerNombre(sircRCNNuip.getNombre1());
                    target.setSegundoApellido(sircRCNNuip.getApellido2());
                    target.setSegundoNombre(sircRCNNuip.getNombre2());
                } else {
                    SircRCNNip sircRCNNip = null;
                    if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                        sircRCNNip = this.sircRCNNipFacade.find("SircRCNNip.findBySerialAndFechaInscripcion", map);
                    } else {
                        List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, target.getFechaInscripcion());
                        if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                            if (sircRCNNipList.size() > 1) {
                                Object[] messageArguments = {"ReemplazoSerialRCMCtrl.findHijo", serial + " " + target.getFechaInscripcion()};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            sircRCNNip = sircRCNNipList.get(0);
                        }
                    }
                    if (sircRCNNip != null) {
                        if (sircRCNNip.getClaseDoc() != null && !sircRCNNip.getClaseDoc().isEmpty()) {
                            ClaseDoc c = this.claseDocFacade.find(sircRCNNip.getClaseDoc());

                            if (c == null) {
                                c = this.claseDocFacade.find(PropertyGetter.getConfigProperty("OTRO"));
                            }

                            target.setClaseDocIdentidadInscrito(c);
                        } else {
                            target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                        }

                        target.setNumeroDocIdentidadInscrito(sircRCNNip.getNip() != null ? sircRCNNip.getNip() : "");
                        target.setPrimerApellido(sircRCNNip.getApellido1());
                        target.setPrimerNombre(sircRCNNip.getNombre1());
                        target.setSegundoApellido(sircRCNNip.getApellido2());
                        target.setSegundoNombre(sircRCNNip.getNombre2());
                    } else {
                        map.put("serial", target.getSerial());
                        Rcn rcn = this.rcnFacade.find("Rcn.findBySerialAndFechaInscripcion", map);

                        if (rcn != null) {
                            if (rcn.getClaseDocIdentidadInscrito() != null) {
                                ClaseDoc c = this.claseDocFacade.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());

                                if (c == null) {
                                    c = this.claseDocFacade.find(PropertyGetter.getConfigProperty("OTRO"));
                                }

                                target.setClaseDocIdentidadInscrito(c);
                            } else {
                                target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                            }

                            target.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            target.setPrimerApellido(rcn.getPrimerApellidoInscrito());
                            target.setPrimerNombre(rcn.getPrimerNombreInscrito());
                            target.setSegundoApellido(rcn.getSegundoApellidoInscrito());
                            target.setSegundoNombre(rcn.getSegundoNombreInscrito());
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "hijoLegitimoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    target.getSerial(), simpleDateFormat.format(
                                    target.getFechaInscripcion()));
                            ret = Boolean.FALSE;
                        }
                    }
                }

                if (!errorDatos) {
                    NumDocValidations n = new NumDocValidations(this.locale);

                    if (target.getNumeroDocIdentidadInscrito() == null || target.getNumeroDocIdentidadInscrito().trim().isEmpty()) {
                        errorDatos = true;
                        campo = "label.numdoc";
                    }
                    /*
                    else if (!n.validarNumDocClaseTipoDato(target.getClaseDocIdentidadInscrito().getClaseDoc(), target.getNumeroDocIdentidadInscrito())
                            || !n.validarNumDocClase(target.getClaseDocIdentidadInscrito().getClaseDoc(), target.getNumeroDocIdentidadInscrito())
                            || !n.validarNumDocClaseMax(target.getClaseDocIdentidadInscrito().getClaseDoc(), target.getNumeroDocIdentidadInscrito())) {
                        FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, n.getMsgResultado(), null);
                        FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                        
                        ret = Boolean.FALSE;
                    }
                     */
                }

                if (ret && errorDatos) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "error.validar.campo.vacio", FacesMessage.SEVERITY_ERROR,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, campo));

                    ret = Boolean.FALSE;
                }
            } catch (ParseException ex) {
                LOG.log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            }
        }
        return ret;
    }

    /**
     * Valida hijos legitimados
     * 
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateAllChild() {
        Boolean ret = Boolean.TRUE;
        if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_O_ADICION_DE_HIJOS_LEGITIMADOS"))) {
            if (this.getRcmNuevo().getHijosLegitimos() != null) {
                for (HijoLegitimo iterator : this.getRcmNuevo().getHijosLegitimos()) {
                    ret = this.findHijo(iterator) && ret ? Boolean.TRUE : Boolean.FALSE;
                }
            }
        }
        return ret;
    }

    /**
     * Listener cuando cambia el valor para entidad Capitulaciones
     *
     * @param e Evento de cambio de valor JSF
     */
    public void entidadCapitulacionesValueChange(ValueChangeEvent e) {
        Oficina oficinaSelected = (Oficina) e.getNewValue();

        if (oficinaSelected != null) {
            this.mpioCapitulaciones = this.municipioFacade.find("Mpio.findByPaisMpioDepto",
                    new String[]{"pais", "depto", "mpio"},
                    oficinaSelected.getPais().getCodPais(),
                    oficinaSelected.getDepto().getCodDepto(),
                    oficinaSelected.getMpio());

            if (PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA").equalsIgnoreCase(oficinaSelected.getTipoOficina().getTipoOficina().trim())) {
                this.numNotariaNoEditable = Boolean.FALSE;
            } else {
                this.numNotariaNoEditable = Boolean.TRUE;
                this.rcmNuevo.setNumNotaria(null);
            }
        } else {
            this.rcmNuevo.setEntidadCapitulaciones(null);
            this.mpioCapitulaciones = null;
        }
    }

    /**
     * Valida la fecha de capitulaciones
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateFechaCapitulaciones() {
        Boolean ret = Boolean.TRUE;
        if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CAPITULACIONES_MATRIMONIALES"))
                || notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_DATOS_CAPITULACIONES"))) {
            if (this.getRcmNuevo().getFechaOtorgamientoEscritura().after(this.getRcmNuevo().getFechaInscripcion())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "fechaCapitulacionesMayorIgualFechaInscripcion", FacesMessage.SEVERITY_ERROR);
                ret = Boolean.FALSE;
            }
        }
        return ret;
    }

    /**
     * Listener cuando cambia el valor para fecha capitulaciones
     *
     * @param e Evento de cambio de valor JSF
     */
    public void capitulacionesFechaValueChange(ValueChangeEvent e) {
        this.getRcmNuevo().setFechaOtorgamientoEscritura((Date) e.getNewValue());
        this.validateFechaCapitulaciones();
    }

    /**
     * Valida fecha de Celebración
     * 
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateFechaCelebracion() {
        Boolean ret = Boolean.TRUE;
        if (notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_FECHA_CELEBRACION"))
                || notasMap.containsKey(PropertyGetter.getConfigProperty("NOTA_CORRECCION_FECHA_INSCRIPCION"))) {
            if (this.getRcmNuevo().getFechaCelebracionMatrimonio().after(this.getRcmNuevo().getFechaInscripcion())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "fechaCelebracionMayorFechaInscripcion", FacesMessage.SEVERITY_ERROR);
                ret = Boolean.FALSE;
            }
        }
        return ret;
    }

    /**
     * Valida la cantidad de caracteres permitido en el espacion de notas
     *
     * @return
     */
    public boolean validarMaxCaracteresNotas() {
        boolean valido = true;
        if (!NotasUtilities.isLogitudPermitidaNota("rcm", getSizeNota())) {
            valido = false;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "comunes.exceso.notas", FacesMessage.SEVERITY_ERROR,
                    NotasUtilities.numCaracteresExcedente("rcm", getSizeNota()));
        }
        return valido;
    }

    /**
     * Valida los campos en RCM.
     *
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return String valor de validación.
     */
    public String continuar() {
        this.rcmNuevo.setEntidadQueAcredita(this.entidadAcredita != null
                ? this.entidadAcredita.getCodOficina() : "");
        return null;
    }

    /**
     * Convierte en TRUE la función y permite seguir con la funcionalidad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return String resultado de validación.
     */
    public String continuarGrabar() {
        super.continuarGrabar = Boolean.TRUE;
        return null;
    }

    /**
     * Se encarga de realizar validaciones según la pestaña para habilitar
     * actual y procesos que deberá ejecutar en cada una y realizar su
     * actualización.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param event recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        this.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("busqueda")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("oficinaRegistro")) {
            numeroActual = 2;
        } else if (pestaniaProxima.equals("datosContrayentes")) {
            numeroActual = 3;
        } else if (pestaniaProxima.equals("datosMatrimonio")) {
            numeroActual = 4;
        } else if (pestaniaProxima.equals("datosDeclarante")) {
            numeroActual = 5;
        } else if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
            numeroActual = 6;
        } else if (pestaniaProxima.equals("hijosLegitimados")) {
            numeroActual = 7;
        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 8;
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ReemplazoRCM - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "busqueda":
                if (Utilidades.isEmptyOrNullable(tipoAntedenteSelected) && validacionMensajesBusqueda) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                }

                if (!Utilidades.isEmptyOrNullable(tipoAntedenteSelected) && motivosReemplazoSelected != null
                        && motivosReemplazoSelected.isEmpty() && validacionMensajesBusqueda) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                }

                if (fase2 == null) {
                    if (findRCM()) {
                        mostrarPestanias = true;
                        numeroPestanias = 10;
                        volverBuscarRegistro = false;                       
                        validacionMensajesBusqueda = true;
                        //se limpian campos que antes se hacían en goToFase3() por principio de responsabilidad única.
                        rcmNuevo.setNumeDocAntecedente(null);
                        rcmNuevo.setTipoDeclarante(null);
                        rcmNuevo.setTipoDeclaranteJuridico(null);
                        descripcionDeclarante = null;
                        this.rcmNuevo.setNumDocDeclarante(null);
                        resetDeclaranteNatural();
                    }
                }
                if (motivosReemplazoSelected != null && !motivosReemplazoSelected.isEmpty()) {
                    if( !conservarDatos) super.rcmNuevo.setFechaInscripcion(new Date());
                    goToFase3();// Carga la información del RCM luego de seleccionar los motivos de reemplazo.
                    conservarDatos = true;
                } else {
                    pestaniaProxima = pestaniaActual;
                    numeroActual = 1;
                }
                //Utilizado para mostrar los campos superiores del formulario: serial.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                break;
            case "oficinaRegistro":
                fase2 = true;
                fase3 = false;
                break;
            case "datosContrayentes":
                if ("datosMatrimonio".equals(pestaniaProxima)) {

                    this.setRequeridosCamposLaContrayente(false);
                    this.setRequeridosCamposContrayente(false);
                    if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        if ((rcmNuevo.getPrimerApellidoDeLaContrayente() == null || rcmNuevo.getSegundoApellidoDeLaContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreDeLaContrayente() == null || rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty())
                                || (rcmNuevo.getNumDocDeLaContrayente() == null || rcmNuevo.getNumDocDeLaContrayente().isEmpty())) {
                            this.setRequeridosCamposNumLaContrayente(true);
                            this.setRequeridosCamposLaContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 3;
                        }
                    } else {
                        if ((rcmNuevo.getPrimerApellidoDeLaContrayente() == null || rcmNuevo.getSegundoApellidoDeLaContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreDeLaContrayente() == null || rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty())) {
                            this.setRequeridosCamposNumLaContrayente(false);
                            this.setRequeridosCamposLaContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 3;
                        }
                    }
                    if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        if ((rcmNuevo.getPrimerApellidoContrayente() == null || rcmNuevo.getPrimerApellidoContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreContrayente() == null || rcmNuevo.getPrimerNombreContrayente().isEmpty())
                                || (rcmNuevo.getNumDocContrayente() == null || rcmNuevo.getNumDocContrayente().isEmpty())) {
                            this.setRequeridosCamposNumContrayente(true);
                            this.setRequeridosCamposContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 3;
                        }
                    } else {
                        if ((rcmNuevo.getPrimerApellidoContrayente() == null || rcmNuevo.getPrimerApellidoContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreContrayente() == null || rcmNuevo.getPrimerNombreContrayente().isEmpty())) {
                            this.setRequeridosCamposNumContrayente(false);
                            this.setRequeridosCamposContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 3;
                        }
                    }
                    if (!verificarFechaNaContrayente()) {
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 3;
                    }
                    if (!verificarFechaNaLaContrayente()) {
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 3;
                    }
                }
                break;
            case "datosMatrimonio":
                
                break;
            case "datosDeclarante":
                if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
                    if (rcmNuevo.getTipoDeclarante() != null) {
                        this.setRequeridosCamposDenunciante(false);
                        if (rcmNuevo.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                            if ((rcmNuevo.getPrimerApellidoDenunciante() == null || rcmNuevo.getPrimerApellidoDenunciante().isEmpty())
                                    || (rcmNuevo.getPrimerNombreDenunciante() == null || rcmNuevo.getPrimerNombreDenunciante().isEmpty())
                                    || (rcmNuevo.getNumDocDeclarante() == null || rcmNuevo.getNumDocDeclarante().isEmpty())) {
                                this.setRequeridosCamposDenunciante(true);
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 5;
                            }
                        } else {
                            this.setRequeridosCamposDenunciante(false);
                        }
                    }
                }
                break;
            case "notas":
                continuar();
                if ("hijosLegitimados".equals(pestaniaProxima)) {
                    numeroActual = 7;
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima)) {
                    generarReporteRCM(false);
                    numeroActual = 9;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                }
                break;
             case "hijosLegitimados":
                 validarHijosLejitimos = true;
                 break;
            case "borrador":
                if (!"notas".equals(pestaniaProxima)) {
                    //Dependiendo de la cantidad de notas va permitir continuar
                    if (validarMaxCaracteresNotas()) {
                        if (getContiuarGrabar()) {
                            save();
                        }
                        //mantenga en pestania de borrador para mostrar mensajes de confirmacion grabacion
                        if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && mostrarDialogosGrabacion) {
                            setMostrarDialogosGrabacion(false);
                            pestaniaProxima = pestaniaActual;
                            RequestContext context = RequestContext.getCurrentInstance();
                            context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                        }

                        if ("imprimirBorrador".equals(pestaniaProxima)) {
                            cancelarMensaje = rb.getString("alert.salida2");
                            numeroActual = 10;
                        }
                    } else {
                        numeroActual = 9;
                        pestaniaProxima = pestaniaActual;
                    }
                }

                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    numeroActual = 8;
                }

                if (!"borrador".equals(pestaniaProxima)) {
                    textoBotonSiguiente = "S - Siguiente";
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                //Utilizado para ocultar los campos superiores del formulario: serial.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                break;
            case "libroVarios":

                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = rb.getString("alert.salida2");
                    numeroActual = this.activaLibroVarios ? 11 : 10;
                    actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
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
            numeroActual = 10;
            Rcm registroActualizado = daoRcmNuevo.find(rcmNuevo.getIdRCM());
            configurarDatosLibroVarios(registroActualizado, libroVariosDTO);

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update("mainForm:dlgConfirmacionBorrador");

        }
        LOG.log(Level.INFO, "ReemplazoRCM - pestaña proxima: {0} ", pestaniaProxima);

        if ("busqueda".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        pestania = pestaniaProxima;
        
        if(!"hijosLegitimados".equals(pestaniaProxima))validarHijosLejitimos = false;

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:pasos1",
                "mainForm:pasos2",
                "mainForm:siguienteButtonGroupArriba",
                "mainForm:siguienteButtonGroupAbajo",
                "mainForm:header",
                "mainForm:cancelarButton",
                "mainForm:anteriorButtonArriba",
                "mainForm:anteriorButtonAbajo"));
        return pestaniaProxima;
    }
    
    /**
     * Listener cuando cambia el valor para tipo declarante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param e Evento de cambio de valor JSF.
     */
    public void mostrarNaturalJuridico(ValueChangeEvent e) {
        if (e.getNewValue() == null) {
            this.declaranteJuridico = false;
            this.declaranteNatural = false;
            this.rcmNuevo.setTipoDeclaranteJuridico(null);
            this.rcmNuevo.setClaseDocDeclarante(null);
            this.rcmNuevo.setNumDocDeclarante(null);
            this.resetDeclaranteNatural();

        } else if (e.getNewValue().toString().equals("N")) {
            declaranteJuridico = false;
            declaranteNatural = true;
            this.tipoDeclaranteValueChange(e);

        } else {
            this.declaranteJuridico = true;
            this.declaranteNatural = false;
            this.tipoDeclaranteValueChange(e);
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosDeclarantePanelGrid",
                "mainForm:datosDeclaranteJuridico",
                "mainForm:datosDeclaranteNatural"));
    }

    /**
     * Genera el reporte en el reemplazo de RCM y utilizado en plantillas Jasper
     * diferentes.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param descargar si es para ver borrador falso y para imprimir true
     * @return parámetros utilizados Jasper
     */
    public Map<String, Object> generarReporteRCM(boolean descargar) {
        final String requestContextPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("idRCM", rcmNuevo.getIdRCM());
        parameters.put("codOficina", rcmNuevo.getCodOficinaRCM().getCodOficina());
        parameters.put("codOficinaP1", rcmNuevo.getCodOficinaRCM().getCodOficina() != null ? rcmNuevo.getCodOficinaRCM().getCodOficina().substring(0, 1) : "");
        parameters.put("codOficinaP2", rcmNuevo.getCodOficinaRCM().getCodOficina() != null ? rcmNuevo.getCodOficinaRCM().getCodOficina().substring(1, 2) : "");
        parameters.put("codOficinaP3", rcmNuevo.getCodOficinaRCM().getCodOficina() != null ? rcmNuevo.getCodOficinaRCM().getCodOficina().substring(2, 3) : "");
        parameters.put("NombreOficina", rcmNuevo.getCodOficinaRCM().getDescripcion());

        String claseOficina = rcmNuevo.getCodOficinaRCM().getTipoOficinaRCM();
        parameters.put("tipoOficina", claseOficina);

        if (getConfigProperty("TIPO_OFICINA_REGISTRADURIA").equals(claseOficina)) {
            parameters.put("tipoOficinaREG", "X");
        } else if (getConfigProperty("TIPO_OFICINA_CONSULADO").equals(claseOficina)) {
            parameters.put("tipoOficinaCON", "X");
        } else if (getConfigProperty("TIPO_OFICINA_NOTARIA").equals(claseOficina)) {
            parameters.put("tipoOficinaNOT", "X");
        } else if (getConfigProperty("TIPO_OFICINA_CORREGIMIENTO").equals(claseOficina)) {
            parameters.put("tipoOficinaCOR", "X");
        } else if (getConfigProperty("TIPO_OFICINA_INSPECCION").equals(claseOficina)) {
            parameters.put("tipoOficinaINS", "X");
        }

        parameters.put("PaisOficina", rcmNuevo.getCodOficinaRCM().getPais().getDescripcion());
        parameters.put("codDptoOficina", rcmNuevo.getCodOficinaRCM().getDescripcion());
        parameters.put("DptoOficina", rcmNuevo.getCodOficinaRCM().getDepto().getDescripcion());

        Oficina oficina = (Oficina) this.getFromSession("oficina");

        JpaGenericController<Mpio> mpioDao
                = new JpaGenericController<>(Mpio.class, JpaGenericController.SRCW);

        String[] params = {"pais", "depto", "mpio"};

        Mpio mpioOficina = mpioDao.find("Mpio.findByLugar", params,
                oficina.getPais(),
                oficina.getDepto(),
                oficina.getMpio());

//        session.setAttribute("MpioOficina", mpioOficina);       
        parameters.put("MpioOficina", mpioOficina.getDescripcion());
//        parameters.put("MpioOficina", rcm.getCodOficinaRCM().getMpioDescripcion());
        parameters.put("fechaInscripcion", rcmNuevo.getFechaInscripcion());
        parameters.put("annoInscripcion", DateOperations.getFechaFormateada(rcmNuevo.getFechaInscripcion(), "yyyy"));

        if (rcmNuevo.getFechaInscripcion() != null) {
            int mesIns = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaInscripcion(), "MM"));
            String[] arrayMeses = {"ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC"};
            String mesReporte = arrayMeses[mesIns - 1];
            parameters.put("mesInscripcion", mesReporte);
        } else {
            parameters.put("mesInscripcion", new Long(1));
        }

        int diaIns = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaInscripcion(), "dd"));
        diaIns = (diaIns > 9) ? diaIns : diaIns % 10;
        parameters.put("diaInscripcion", String.valueOf(diaIns));

        parameters.put("claseDocContrayente",
                rcmNuevo.getClaseDocContrayente() != null && rcmNuevo.getClaseDocContrayente().getClaseDoc() != null
                ? rcmNuevo.getClaseDocContrayente().getClaseDoc() : "");

        parameters.put("numDocContrayente",
                rcmNuevo.getNumDocContrayente() != null ? rcmNuevo.getNumDocContrayente() : "");

        parameters.put("primerApellidoContrayente",
                rcmNuevo.getPrimerApellidoContrayente() != null ? rcmNuevo.getPrimerApellidoContrayente() : "");

        parameters.put("segundoApellidoContrayente",
                rcmNuevo.getSegundoApellidoContrayente() != null ? rcmNuevo.getSegundoApellidoContrayente() : "");

        parameters.put("primerNombreContrayente",
                rcmNuevo.getPrimerNombreContrayente() != null ? rcmNuevo.getPrimerNombreContrayente() : "");

        parameters.put("segundoNombreContrayente",
                rcmNuevo.getSegundoNombreContrayente() != null ? rcmNuevo.getSegundoNombreContrayente() : "");

        parameters.put("claseDocDeLaContrayente",
                rcmNuevo.getClaseDocDeLaContrayente() != null && rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc() != null
                ? rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc() : "");

        parameters.put("numDocDeLaContrayente",
                rcmNuevo.getNumDocDeLaContrayente() != null ? rcmNuevo.getNumDocDeLaContrayente() : "");

        parameters.put("primerApellidoDeLaContrayente",
                rcmNuevo.getPrimerApellidoDeLaContrayente() != null ? rcmNuevo.getPrimerApellidoDeLaContrayente() : "");

        parameters.put("segundoApellidoDeLaContrayente",
                rcmNuevo.getSegundoApellidoDeLaContrayente() != null ? rcmNuevo.getSegundoApellidoDeLaContrayente() : "");

        parameters.put("primerNombreDeLaContrayente",
                rcmNuevo.getPrimerNombreDeLaContrayente() != null ? rcmNuevo.getPrimerNombreDeLaContrayente() : "");

        parameters.put("segundoNombreDeLaContrayente",
                rcmNuevo.getSegundoNombreDeLaContrayente() != null ? rcmNuevo.getSegundoNombreDeLaContrayente() : "");

        parameters.put("fechaOtorgamientoEscritura",
                rcmNuevo.getFechaOtorgamientoEscritura() != null ? rcmNuevo.getFechaOtorgamientoEscritura() : "");

        parameters.put("annoOtorgamiento",
                rcmNuevo.getFechaOtorgamientoEscritura() != null
                ? DateOperations.getFechaFormateada(rcmNuevo.getFechaOtorgamientoEscritura(), "yyyy") : "");

        if (rcmNuevo.getFechaOtorgamientoEscritura() != null) {
            int mesOtor = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaOtorgamientoEscritura(), "MM"));
            String[] arrayMeses = {"ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC"};
            String mesOtorgamiento = arrayMeses[mesOtor - 1];
            parameters.put("mesOtorgamiento", mesOtorgamiento);
        } else {
            parameters.put("mesOtorgamiento", "   ");
        }

        if (rcmNuevo.getFechaOtorgamientoEscritura() != null) {
            int diaOtor = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaOtorgamientoEscritura(), "dd"));
            diaOtor = (diaOtor > 9) ? diaOtor : diaOtor % 10;
            parameters.put("diaOtorgamiento", String.valueOf(diaOtor));
        } else {
            parameters.put("diaOtorgamiento", null);
        }

        parameters.put("fechaCelebracionMatrimonio", rcmNuevo.getFechaCelebracionMatrimonio());
        parameters.put("annoCelebracion", DateOperations.getFechaFormateada(rcmNuevo.getFechaCelebracionMatrimonio(), "yyyy"));

        if (rcmNuevo.getFechaCelebracionMatrimonio() != null) {
            int mesCele = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaCelebracionMatrimonio(), "MM"));
            String[] arrayMeses = {"ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC"};
            String mesCelebracion = arrayMeses[mesCele - 1];
            parameters.put("mesCelebracion", mesCelebracion);
        } else {
            parameters.put("mesCelebracion", new Long(1));
        }

        int diaCel = Integer.parseInt(DateOperations.getFechaFormateada(rcmNuevo.getFechaCelebracionMatrimonio(), "dd"));
        diaCel = (diaCel > 9) ? diaCel : diaCel % 10;
        parameters.put("diaCelebracion", String.valueOf(diaCel));

        parameters.put("paisCap", (rcmNuevo.getEntidadCapitulaciones() != null) ? rcmNuevo.getEntidadCapitulaciones().getPais().getDescripcion() : "");
        parameters.put("deptoCap", (rcmNuevo.getEntidadCapitulaciones() != null) ? rcmNuevo.getEntidadCapitulaciones().getDepto().getDescripcion() : "");

        Mpio mpio = this.rcmNuevo.getEntidadCapitulaciones() != null
                ? mpioDao.find("Mpio.findByPaisMpioDepto",
                        new String[]{"pais", "mpio", "depto"},
                        this.rcmNuevo.getEntidadCapitulaciones().getPais().getCodPais(),
                        this.rcmNuevo.getEntidadCapitulaciones().getMpio(),
                        this.rcmNuevo.getEntidadCapitulaciones().getDepto().getCodDepto())
                : null;

        parameters.put("mpioCap",
                (mpio != null && mpio.getDescripcion() != null) ? mpio.getDescripcion() : "");
        parameters.put("paisCelebracion", (rcmNuevo.getPaisCelebracion() != null) ? rcmNuevo.getPaisCelebracion().getDescripcion() : "");
        parameters.put("deptoCelebracion",
                rcmNuevo.getDeptoCelebracion() != null && rcmNuevo.getDeptoCelebracion().getDescripcion() != null
                ? rcmNuevo.getDeptoCelebracion().getDescripcion() : "");
        parameters.put("mpioCelebracion",
                rcmNuevo.getMpioCelebracion() != null && rcmNuevo.getMpioCelebracion().getDescripcion() != null
                ? rcmNuevo.getMpioCelebracion().getDescripcion() : "");
//        parameters.put("PaisOficina", rcmNuevo.getCodOficinaRCM().getDescripcion());

        String entidadQueAcredita = rcmNuevo.getEntidadQueAcredita();

        if (!Utilidades.isEmptyOrNullable(entidadQueAcredita)) {
            LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Revisi\u00f3n Oficina - Inicia.", super.getUserLogin());
            for (Oficina ofic : this.getOficinasMatrimonioList()) {
                if (ofic.getCodOficina().equals(entidadQueAcredita)) {
                    if (ofic.getCodOficina().equals(entidadQueAcredita)) {
                        parameters.put("entidadQueAcredita", ofic.getDescripcion());
                        break;
                    }
                }
            }
            LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Revisi\u00f3n Oficina - Finaliza.", super.getUserLogin());
        } else {
            parameters.put("entidadQueAcredita", (rcmNuevo.getEntidadQueAcredita() != null) ? rcmNuevo.getEntidadQueAcredita() : "");
        }

        parameters.put("tipoDeclaranteJuridico", (rcmNuevo.getTipoDeclaranteJuridico() != null) ? rcmNuevo.getTipoDeclaranteJuridico().getDescripcion() : null);
        parameters.put("tipoDeclarante", rcmNuevo.getTipoDeclarante() != null ? rcmNuevo.getTipoDeclarante() : null);

        parameters.put("numDocDeclarante",
                rcmNuevo.getNumDocDeclarante() != null ? rcmNuevo.getNumDocDeclarante() : "");
        parameters.put("claseDocDeclarante", (rcmNuevo.getClaseDocDeclarante() != null) ? rcmNuevo.getClaseDocDeclarante().getClaseDoc() : "");
        parameters.put("primerApellidoDenunciante",
                rcmNuevo.getPrimerApellidoDenunciante() != null ? rcmNuevo.getPrimerApellidoDenunciante() : "");

        parameters.put("segundoApellidoDenunciante",
                rcmNuevo.getSegundoApellidoDenunciante() != null ? rcmNuevo.getSegundoApellidoDenunciante() : "");

        parameters.put("primerNombreDenunciante",
                rcmNuevo.getPrimerNombreDenunciante() != null ? rcmNuevo.getPrimerNombreDenunciante() : "");

        parameters.put("segundoNombreDenunciante",
                rcmNuevo.getSegundoNombreDenunciante() != null ? rcmNuevo.getSegundoNombreDenunciante() : "");

        String claseMatrimonio = rcmNuevo.getClaseMatrimonio().getCodClaseMatrimonio();
        parameters.put("claseMatrimonio", claseMatrimonio);

        if (getConfigProperty("CLASE_MATRIMONIO_CIVIL").equals(claseMatrimonio)) {
            parameters.put("claseMatrimonioC", "X");
        } else {
            parameters.put("claseMatrimonioR", "X");
        }

        if (descargar) {
            parameters.put("QUIEN_AUTORIZA", rcmNuevo.getFuncionarioQueAutoriza());
        } else if (!descargar) {
            parameters.put("funcionarioQueAutoriza", rcmNuevo.getFuncionarioQueAutoriza());
        }

        String tipoDocAntecedente = rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente();
        parameters.put("tipoDocAntecedente", tipoDocAntecedente);

        if (getConfigProperty("TIPO_DOC_ANTECEDENTE_ACTA_RELIGIOSA").equals(tipoDocAntecedente)) {
            parameters.put("tipoDocActecedenteAL", "X");
        } else {
            parameters.put("tipoDocAntecedenteEC", "X");
        }

        parameters.put("numeDocAntecedente",
                rcmNuevo.getNumeDocAntecedente() != null ? rcmNuevo.getNumeDocAntecedente() : "");
        parameters.put("entidadCapitulaciones", (rcmNuevo.getEntidadCapitulaciones() != null) ? "asdas" : "");
        parameters.put("descripcionEntidadCapitulaciones",
                rcmNuevo.getEntidadCapitulacionesDescripcion() != null ? rcmNuevo.getEntidadCapitulacionesDescripcion() : "");

        parameters.put("tipoEventoRCx",
                rcmNuevo.getTipoEventoRCx() != null ? rcmNuevo.getTipoEventoRCx() : "");

        parameters.put("estadoProceso",
                rcmNuevo.getEstadoProceso() != null ? rcmNuevo.getEstadoProceso() : "");

        parameters.put("fechaYHoraGrabacion",
                rcmNuevo.getFechaYHoraGrabacion() != null ? rcmNuevo.getFechaYHoraGrabacion() : "");

        parameters.put("usuario",
                rcmNuevo.getUsuario() != null ? rcmNuevo.getUsuario() : "");

        parameters.put("otra",
                rcmNuevo.getOtra() != null ? rcmNuevo.getOtra() : "");

        parameters.put("numNotaria",
                rcmNuevo.getNumNotaria() != null ? rcmNuevo.getNumNotaria() : "");

        parameters.put("numEscritura",
                rcmNuevo.getNumEscritura() != null ? rcmNuevo.getNumEscritura() : "");

        parameters.put("cantHijos",
                rcmNuevo.getHijosLegitimos() != null ? rcmNuevo.getHijosLegitimos() : "");
        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Hijos legitimos - Inicia.", super.getUserLogin());
        String otroshijos = "";
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo h : this.getRcmNuevo().getHijosLegitimos()) {
                otroshijos += (h.getPrimerApellido() + " "
                        + (h.getSegundoApellido() != null ? h.getSegundoApellido() : "")
                        + " " + h.getPrimerNombre() + " "
                        + (h.getSegundoNombre() != null ? h.getSegundoNombre() : "")
                        + "\n");
            }
        }
        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Hijos legitimos - 1.", super.getUserLogin());
        String otroserial = "";
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo s : this.getRcmNuevo().getHijosLegitimos()) {
                otroserial += (s.getSerial() + "\n");
            }
        }
        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Hijos legitimos - 2.", super.getUserLogin());
        String otroid = "";
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo i : this.getRcmNuevo().getHijosLegitimos()) {
                otroid += ("No. " + i.getNumeroDocIdentidadInscrito() + "\n");
            }
        }

        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Hijos legitimos - Finaliza.", super.getUserLogin());

        parameters.put("otroSerial", otroserial);
        parameters.put("otrosHijos", otroshijos);
        parameters.put("otroId", otroid);
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String stringDate = sdf.format(date);
        String otrasNotas = "";
        if (this.notasNuevasList != null) {

//            if (!this.descripcionAntecedente.equals("") && this.descripcionAntecedente != null) {Z1000
//                otrasNotas += " " + rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente() + " " + "-" + " " + this.descripcionAntecedente + ";";
//            }
//
//            if (this.descripcionDeclarante != null && !this.descripcionDeclarante.equals("")) {
//                otrasNotas += " " + rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " " + "-" + " " + this.descripcionDeclarante + ";";
//            }
            if (descargar) {
                parameters.put("NOTAS_STRING", otrasNotas.toUpperCase() != null ? otrasNotas.toUpperCase() : "");
                setSizeNota(otrasNotas.length());
            } else {
                String notasActuales = guardarNotas();
                parameters.put("otrasNotas", notasActuales.toUpperCase() != null ? notasActuales.toUpperCase() : "");
                setSizeNota(notasActuales.length());
            }
        }

        parameters.put("notas", rcmNuevo.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcmNuevo.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcmNuevo.getNotas()).size()));
        parameters.put("fechaInscripcionINV",  getFechaInscripcion());
        parameters.put("fechaCelebracionMatrimonioINV", "");
        parameters.put("fechaOtorgamientoEscrituraINV", "");

        if(descargar){
            return parameters;
        }

        File folder = new File(requestContextPath, "preview");
        String outPathPdf = folder.getAbsolutePath();

        //Creando ruta para los pdf de previsualizacion
        if (folder.exists() == false) {
            folder.mkdir();
        }

        String reportName = "VistaPreviaRCM.jasper";
        String outNameFile = "VistaPreviaRCM" + String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000));
        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Generar - Inicia.", super.getUserLogin());
        GenericPrinterManger.generatePDF(parameters, requestContextPath, outPathPdf, reportName, outNameFile, false);
        LOG.log(Level.INFO, "ReemplazoRCM - {0} - Generaci\u00f3n Borrador - Generar - Fin.", super.getUserLogin());
        this.linkReportePDF = "rpt/preview/".concat(outNameFile).concat(".pdf");
        return null;
    }

    /**
     * Valida si entre las de notas seleccionadas está el libro de varios según
     * el documento antecedente seleccionado para activar pestaña.
     * 
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void validarVistaLibroVarios() {
        try {
            if (tipoAntedenteSelected.equals("EP") || tipoAntedenteSelected.equals("OJ")) {
                activaLibroVarios = false;
                Map<String, List> tempParam = new HashMap<>();
                tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
                List<TipoAntecedenteNotaRCx> toFind = this.daoTipoDocumentoAntecedenteRCM.findByAttributeByOrValues(tempParam, null);
                tempParam.clear();
                for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                    if (tipoAntecedenteNotaRCx.getCodNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                        activaLibroVarios = true;                   
                    }
                    this.numeroPestanias = activaLibroVarios ? 11 : 10;
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Actualiza el registro civil validando según el tipo de estado y realiza
     * su auditoria.
     * 
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param estado Estado del registro.
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "Reemplazo RCM  - actualizar registro incio 1 {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();
            boolean actualizado = false;
            String valorAnterior = rcmNuevo.getEstadoProceso().getCodEstados();
            this.rcmNuevo.setEstadoProceso(estado);

            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

            long idTabla = ID_TABLA_RCM;
            long idColumna = ID_COLUMNA_ESTADO_RCM;

            daoRcmNuevo.update(rcmNuevo, new String[]{"estadoProceso"},
                    rcmNuevo.getEstadoProceso());    long idRCx = rcmNuevo.getIdRCM();

            auditoriaCtrl.crearAuditoria(
                    usuarioSes,
                    valorAnterior,
                    estado.getCodEstados(),
                    idTabla,
                    idColumna,
                    idRCx
            );
            contexto.addCallbackParam("actualizado", actualizado);
            LOG.log(Level.INFO, "Reemplazo RCm  - actualizar registro fin 1 {0}", super.getUserLogin());

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Genera el PDF del RCM con los datos configurados en el registro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param descargar booleano si debe descargar el PDF.
     * @return StreamedContent del PDF del borrador RCM.
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        try {
            LOG.log(Level.INFO, "Reemplazo RCM  - imprimir borrador inicio  {0}", super.getUserLogin());
            TipoEventoRCx tipoEventoRCx = tipoEventoRcx.find(getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            List<NotaRCTemp> notasRC = new ArrayList<>();
            List<Notas> notas = null;
            NotaRCTemp notaRC;
            String notasString;

            rcmNuevo.setTipoEventoRCx(tipoEventoRCx);
            rcmNuevo.setEstadoProceso(estadosFacade.find(getConfigProperty("ESTADO_GRABADO")));

            Map<String, Object> parameters;
            LOG.log(Level.INFO, "Reemplazo RCM  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
            parameters = generarReporteRCM(true);
            parameters.put("MpioOficina", rcmNuevo.getCodOficinaRCM().getMpioDescripcion());
//            String notasRecupedas = (String) parameters.get("NOTAS_STRING");
            if (rcmNuevo.getNotas() != null) {
                notas = NotaParser.stringToNotas(rcmNuevo.getNotas());
                for (Notas n : notas) {
                    notaRC = new NotaRCTemp();
                    notaRC.setIdRC(rcmNuevo.getIdRCM());
                    notaRC.setTipoRC(Rcm.class.getSimpleName().toUpperCase());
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
                    if (notaRemovida && (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS_2").contains("," + n.getCodNota() + ","))) {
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
                params.put("tipoRC", Rcm.class.getSimpleName());
                params.put("idRC", rcmNuevo.getIdRCM());
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            daoNotaRCTemp.create(notasRC);

            parameters.put("NOTAS_STRING", notasString);
            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<>();
                params.put("tipoRC", Rcm.class.getSimpleName());
                params.put("idRC", rcmNuevo.getIdRCM());
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            LOG.log(Level.INFO, "Reemplazo RCM  - imprimir borrador fin cargar parametros  {0}", super.getUserLogin());
            return this.getBorradorRcmBean().mostrarBorrador(rcmNuevo, parameters);
        } catch (NonexistentEntityException ex) {
            LOG.log(Level.SEVERE, "Archivo no existe", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
        return null;
    }

    /**
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void validacionImpresion() {
        try {
            LOG.log(Level.INFO, "Reemplazo RCM  - actualizar registro incio 2  {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();

            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {

                //actualiza estado y su auditoria.
                actualizarRegistro(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));

                actualizado = this.daoRcmNuevo != null;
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
            LOG.log(Level.INFO, "Reemplazo RCM  - actualizar registro fin 2  {0}", super.getUserLogin());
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
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void funcionFirmaDigital() {
        try {
            if (opcionSelecionadaFirmaDigital != null) {
                if (opcionSelecionadaFirmaDigital.equals("S")) {
                    RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();"
                            + "let modal4 = PF('dlgFirma');" +
                            "componentUtils.controlTabkey();" +
                            "modal4.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior([\"dlgFirmaAceptarButton\", \"dlgFirmaCancelarButton\"]);" +
                            "modal4.cfg.onHide = componentUtils.controlTabkey;");
                    opcionSelecionadaFirmaDigital = null;
                } else {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                    opcionSelecionadaFirmaDigital = null;
                }
            }
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Cancelar operación", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /**
     * Método que obtiene la notas para jasper de visualizar borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
     * @return retorna motivos seleccionados para notas.
     */
    public String guardarNotas() {
        // Obtener las notas actuales de rcmNuevo.getNotas()
        List<Notas> notasActuales = null;
        notasActuales = NotaParser.stringToNotas(rcmNuevo.getNotas());
        String notasExisten = NotaParser.notaToString(notasNuevasList);

        if (notasExisten.equals(rcmNuevo.getNotas())) {
            
        } else {
            notasActuales.clear();

            // Agregar las notas nuevas a la lista de notas actuales
            if (notasNuevasList != null) {
                for (Notas nota : notasNuevasList) {
                    if (!notasActuales.contains(nota)) {
                        notasActuales.add(nota);
                    }
                }
            }

            // Agregar una nueva nota específica
            if (this.descripcionDeclarante != null && !this.descripcionDeclarante.isEmpty()
                    && this.getRcmNuevo().getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                Notas nuevaNota = new Notas();
                nuevaNota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                nuevaNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
                nuevaNota.setTieneFirma(true);
                if (!notasActuales.contains(nuevaNota)) {
                    notasActuales.add(nuevaNota);
                }
            }

            // Establecer la fecha de registro como nula para las nuevas notas
            for (Notas nota : notasActuales) {
                nota.setFechaDeRegistro(null);
            }
        }
        // Actualizar rcmNuevo.getNotas() con la lista de notas actualizada
        rcmNuevo.setNotas(NotaParser.notaToString(notasActuales));
        rcmNuevo.setNotasIRG(NotaParser.notaToStringIRG(notasActuales));

        // Calcular y establecer el tamaño de las notas
        List<Notas> stringToNotas = NotaParser.stringToNotas(rcmNuevo.getNotas());
        String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);
        Map<String, String> aReemplazar = new HashMap<>();
        aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrocom"), "OTRO");
        aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrmotre"), "OTRO MR");
        String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
        this.setSizeNota(notasString.length());
        return notasString;
    }

    /**
     * Retorna el objeto de presentación que representa el número de Serial
     *
     * @return número serial
     */
    public Long getNoSerial() {
        return noSerial;
    }

    /**
     * Coloca el objeto de presentación que representa el número de Serial
     *
     * @param noSerial número serial a colocar
     */
    public void setNoSerial(Long noSerial) {
        this.noSerial = noSerial;
    }

    /**
     * Retorna el objeto de presentación que representa la Fecha de Inscripción
     *
     * @return the fechaInscripcion
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Coloca el objeto de presentación que representa la Fecha de Inscripción
     *
     * @param fechaInscripcion the fechaInscripcion to set
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * Retorna el objeto de presentación que representa el estado fase 2 del
     * proceso (El rcm fue encontrado dado el número de serial y la fecha de
     * inscripción)
     *
     * @return Boolean fase2
     */
    public Boolean getFase2() {
        return fase2;
    }

    /**
     * @param fase2 the fase2 to set
     */
    public void setFase2(Boolean fase2) {
        this.fase2 = fase2;
    }

    /**
     * Retorna objeto de presentación que representa los motivos de reemplazo
     *
     * @return los motivos de reemplazo
     */
    public List<TipoAntecedenteNotaRCx> getMotivosReemplazo() {
        return motivosReemplazo;
    }

    /**
     * Coloca el objeto de presentación que representa los motivos de reemplazo
     *
     * @param motivosReemplazo the motivosReemplazo to set
     */
    public void setMotivosReemplazo(List<TipoAntecedenteNotaRCx> motivosReemplazo) {
        this.motivosReemplazo = motivosReemplazo;
    }

    /**
     * Retorna objeto de presentación que representa los motivos de reemplazo
     * seleccionados
     *
     * @return los motivos de reemplazo seleccionados
     */
    public List<Integer> getMotivosReemplazoSelected() {
        return motivosReemplazoSelected;
    }

    /**
     * Coloca el objeto de presentación que representa los motivos de reemplazo
     * seleccionados
     *
     * @param motivosReemplazoSelected the motivosReemplazoSelected to set
     */
    public void setMotivosReemplazoSelected(List<Integer> motivosReemplazoSelected) {
        this.motivosReemplazoSelected = motivosReemplazoSelected;
    }

    /**
     * Retorna el objeto de presentación que representa el estado fase 3 del
     * proceso (Los motivos de reemplazo fueron seleccionados y se dio clic en
     * continuar)
     *
     * @return Boolean fase3
     */
    public Boolean getFase3() {
        return fase3;
    }

    /**
     * @param fase3 the fase3 to set
     */
    public void setFase3(Boolean fase3) {
        this.fase3 = fase3;
    }

    /**
     * Retornar el objeto de presentación que representa los campos a mostrar
     * como editables en pantalla
     *
     * @return El mapa con los campos a mostrar como editables
     */
    public Map<String, DatosFormularioNota> getEditMap() {
        return editMap;
    }

    /**
     * Retorna el objeto de presentación que representa los municipios de
     * capitulación
     *
     * @return los municipios de Capitulaciones
     */
    public String getMunicipioCapitulaciones() {
        return municipioCapitulaciones;
    }

    /**
     * Retorna el objeto de presentación que representa las notas actuales en el
     * rcm
     *
     * @return la lista de notas Actuales
     */
    public List<Notas> getNotasActualesList() {
        return notasActualesList;
    }

    public void setNotasActualesList(List<Notas> notasActualesList) {
        this.notasActualesList = notasActualesList;
    }

    /**
     * Retorna el objeto de presentación que representa el hijo legitimo
     * objetivo
     *
     * @return el hijo Legitimo Seleccionado
     */
    public HijoLegitimo getHijoLegitimoTarget() {
        return hijoLegitimoTarget;
    }

    /**
     * Coloca el objeto de presentación que representa el hijo legitimo objetivo
     *
     * @param hijoLegitimoTarget hijo Legitimo a colocar
     */
    public void setHijoLegitimoTarget(HijoLegitimo hijoLegitimoTarget) {
        this.hijoLegitimoTarget = hijoLegitimoTarget;
    }

    /**
     * Retorna el objeto de presentación que representa las clases de documento
     *
     * @return la lista de clases de Documento
     */
    public List<ClaseDoc> getClaseDocList() {
        return claseDocList;
    }

    /**
     * @return the sonEditable
     */
    public Boolean getSonEditable() {
        return sonEditable;
    }

    /**
     * @param sonEditable the sonEditable to set
     */
    public void setSonEditable(Boolean sonEditable) {
        this.sonEditable = sonEditable;
    }

    /**
     * Obtiene Objeto de presentación que representa el hijo legitimo objetivo -
     * Apuntado
     *
     * @return hijoLegitimoClone - Objeto de presentación que representa el hijo
     * legitimo objetivo - Apuntado
     */
    public HijoLegitimo getHijoLegitimoClone() {
        return hijoLegitimoClone;
    }

    /**
     * Coloca Objeto de presentación que representa el hijo legitimo objetivo -
     * Apuntado
     *
     * @param hijoLegitimoClone - hijoLegitimoClone a colocar
     */
    public void setHijoLegitimoClone(HijoLegitimo hijoLegitimoClone) {
        this.hijoLegitimoClone = hijoLegitimoClone;
    }

    /**
     * <p>
     * Retorna si los nombres y apellidos del declarante son editables o no.</p>
     *
     * @return {@link #naDeclaranteEditables}.
     */
    public Boolean getNaDeclaranteEditables() {
        return naDeclaranteEditables;
    }

    /**
     * <p>
     * Indica si se permite o no grabar un registro.</p>
     *
     * @return {@link #permitirGrabar}.
     */
    public Boolean getPermitirGrabar() {
        return permitirGrabar;
    }

    /**
     * Obtene desde el formulario la descripción del documento antecedente
     *
     * @return descripcionAntecedente
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }

    /**
     * Establece la descripción del documento antecedente
     *
     * @param descripcionAntecedente
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }
    /**
     * Variable para modificar el documento antecedente.
     * @return modAntecedente.
     */
    public boolean isModAntecedente() {
        return modAntecedente;
    }
    /**
     * Variable para modificar el documento antecedente.
     * @param modAntecedente.
     */
    public void setModAntecedente(boolean modAntecedente) {
        this.modAntecedente = modAntecedente;
    }
    /**
     * Indica el el número de identificación del contrayente esta deshabilitado.
     * @return numDocContrayenteDeshabilitado.
     */
    public boolean isNumDocContrayenteDeshabilitado() {
        return numDocContrayenteDeshabilitado;
    }
    /**
     * Indica el el número de identificación del contrayente esta deshabilitado.
     * @param numDocContrayenteDeshabilitado. 
     */
    public void setNumDocContrayenteDeshabilitado(boolean numDocContrayenteDeshabilitado) {
        this.numDocContrayenteDeshabilitado = numDocContrayenteDeshabilitado;
    }
    /**
     * Indica el el número de identificación de la contrayente esta
     * deshabilitado.
     * @return numDocdeLaContrayenteDeshabilitado.
     */
    public boolean isNumDocdeLaContrayenteDeshabilitado() {
        return numDocdeLaContrayenteDeshabilitado;
    }
    /**
     * Indica el el número de identificación de la contrayente esta
     * deshabilitado.
     * @param numDocdeLaContrayenteDeshabilitado. 
     */
    public void setNumDocdeLaContrayenteDeshabilitado(boolean numDocdeLaContrayenteDeshabilitado) {
        this.numDocdeLaContrayenteDeshabilitado = numDocdeLaContrayenteDeshabilitado;
    }
    /**
     * Obtiene el tamanio de la nota.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * @return sizeNota.
     */
    public int getSizeNota() {
        return sizeNota;
    }
    /**
     * Obtiene el tamanio de la nota.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30</p>
     * @param sizeNota. 
     */
    public void setSizeNota(int sizeNota) {
        this.sizeNota = sizeNota;
    }

    /**
     * Obtiene la oficina que acredita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return entidadAcredita seleccionada.
     */
    public Oficina getEntidadAcredita() {
        return entidadAcredita;
    }

    /**
     * Obtiene la oficina que acredita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param entidadAcredita entidadAcredita seleccionada.
     */
    public void setEntidadAcredita(Oficina entidadAcredita) {
        this.entidadAcredita = entidadAcredita;
    }

    /**
     * Obtiene el reporte.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return linkReportePDF generado.
     */
    public String getLinkReportePDF() {
        return linkReportePDF;
    }

    /**
     * Obtiene el valor de mostrar la pestania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return mostrarPestanias.
     */
    public boolean getMostrarPestanias() {
        return mostrarPestanias;
    }

    /**
     * Obtiene el valor de mostrar la pestania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param mostrarPestanias.
     */
    public void setMostrarPestanias(boolean mostrarPestanias) {
        this.mostrarPestanias = mostrarPestanias;
    }

    /**
     * Borrador rcm.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return borradorRcmBean objecto para borrador.
     */
    public BorradorRcmBean getBorradorRcmBean() {
        return borradorRcmBean;
    }

    /**
     * Borrador rcm.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param borradorRcmBean objecto para borrador.
     */
    public void setBorradorRcmBean(BorradorRcmBean borradorRcmBean) {
        this.borradorRcmBean = borradorRcmBean;
    }

    /**
     * Objeto volver a buscar registro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return volverBuscarRegistro.
     */
    public boolean getVolverBuscarRegistro() {
        return volverBuscarRegistro;
    }

    /**
     * Objeto volver a buscar registro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param volverBuscarRegistro.
     */
    public void setVolverBuscarRegistro(boolean volverBuscarRegistro) {
        this.volverBuscarRegistro = volverBuscarRegistro;
    }

    /**
     * Objeto que obtiene valida mensaje de busqueda.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return validacionMensajesBusqueda.
     */
    public boolean getValidacionMensajesBusqueda() {
        return validacionMensajesBusqueda;
    }

    /**
     * Objeto que obtiene valida mensaje de busqueda.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param validacionMensajesBusqueda.
     */
    public void setValidacionMensajesBusqueda(boolean validacionMensajesBusqueda) {
        this.validacionMensajesBusqueda = validacionMensajesBusqueda;
    }

    /**
     * Objeto que bloquea serial y fecha de busqueda.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return bloquearSerialfechaBusqueda.
     */
    public boolean isBloquearSerialfechaBusqueda() {
        return bloquearSerialfechaBusqueda;
    }

    /**
     * Objeto que bloquea serial y fecha de busqueda.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param bloquearSerialfechaBusqueda.
     */
    public void setBloquearSerialfechaBusqueda(boolean bloquearSerialfechaBusqueda) {
        this.bloquearSerialfechaBusqueda = bloquearSerialfechaBusqueda;
    }
    /**
     * @return daoTipoDocumentoAntecedenteRCM.
     * Creado por la HU-86
     */
    public JpaGenericController<TipoAntecedenteNotaRCx> getDaoTipoDocumentoAntecedenteRCM() {
        return daoTipoDocumentoAntecedenteRCM;
    }
    /**
     * @param daoTipoDocumentoAntecedenteRCM.
     * Creado por la HU-86
     */
    public void setDaoTipoDocumentoAntecedenteRCM(JpaGenericController<TipoAntecedenteNotaRCx> daoTipoDocumentoAntecedenteRCM) {
        this.daoTipoDocumentoAntecedenteRCM = daoTipoDocumentoAntecedenteRCM;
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
     * @return the validarHijosLejitimos
     */
    public boolean isValidarHijosLejitimos() {
        return validarHijosLejitimos;
    }

    /**
     * @param validarHijosLejitimos the validarHijosLejitimos to set
     */
    public void setValidarHijosLejitimos(boolean validarHijosLejitimos) {
        this.validarHijosLejitimos = validarHijosLejitimos;
    }
}