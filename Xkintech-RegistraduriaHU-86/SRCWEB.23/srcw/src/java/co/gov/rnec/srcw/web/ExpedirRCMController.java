/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.business.sirc.RcmJpaFacade;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceNotasRCX;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.Audit;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getClienteWSproperty;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.modelos.notasRcx.WSNotaRCx2;
import co.gov.rnec.srcw.modelos.notasRcx.WSRcx;
import co.gov.rnec.srcw.modelos.notasRcx.WSResultadoConsultaNotasRCX;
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
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import org.primefaces.context.RequestContext;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_ANOMALO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import java.io.IOException;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import javax.faces.bean.ManagedProperty;
import org.primefaces.event.FlowEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.StreamedContent;

/**
 * Controlador Faces para Expedición Registro Civil de Matrimonio
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se agregan los atributos {@link #LIBRO_VARIOS LIBRO_VARIOS} y {@link #NOTA_LIBRO_VARIOS NOTA_LIBRO_VARIOS}</li>
 * </ul>
 * 2018-03-02<br>
 * José Polo.
 * </p>
 * <p> Modificación:</p>
 * <ul>
 * <li>HU-85 Se reemplaza método enviarAuditoria por actualizarRegistro
 * y se retira método  createBorrador ya que no se realizará redirección.</li>
 * <ul>
 * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
 * @author Angel Andres Rojas
 * 
 * @author Angel Andres Rojas
 */
@ViewScoped
@ManagedBean
public class ExpedirRCMController extends RCMAbstractController implements Serializable {

    private static final Logger LOG = Logger.getLogger(ExpedirRCMController.class.getName());

    private String linkReportePDF;

    /**
     * Contructor de la clase
     */
    public ExpedirRCMController() {
    }

    /**
     * Objeto que retorna el link del reporte en expedición RCM
     */
    public String getLinkReportePDF() {
        return linkReportePDF;
    }
    /**
     * Objeto de presentación que representa el estado después de validación
     */
    private Boolean afterValidation;
    /**
     * Instancia de Fachada de negocio para SircRCM.
     */
    private SircGenericController<SircRCM> daoRcmViejo;
    /**
     * Instancia de Fachada de negocio para Rcm.
     */
    private JpaGenericController<Rcm> daoRcmNuevo;
    /**
     * Instancia de Fachada de negocio para Ani.
     */
    private JpaGenericController<Ani> aniFacade;
    /**
     * Instancia de Fachada de negocio para SircTI.
     */
    private SircGenericController<SircTI> sircTIFacade;
    /**
     * Instancia de Fachada de negocio para SircRCNNuip.
     */
    private SircGenericController<SircRCNNuip> sircRCNNuipFacade;
    /**
     * Instancia de Fachada de negocio para ClaseDoc.
     */
    private JpaGenericController<ClaseDoc> claseDocFacade;
    /**
     * Instancia de Fachada de negocio para SircRCNNip.
     */
    private SircGenericController<SircRCNNip> sircRCNNipFacade;
    /**
     * Instancia de Fachada de negocio para Rcn.
     */
    private JpaGenericController<Rcn> rcnFacade;
    /**
     * Instancia de Fachada de negocio para Estados.
     */
    private JpaGenericController<Estados> estadosFacade;
    /**
     * Objeto de presentación que representa si se van o no a incluir hijos
     * legitimados
     */
    private Boolean incluirHijosLegitimados;
    /**
     * Objeto de presentación que representa el hijo Legitimado seleccionado en
     * pantalla
     */
    private HijoLegitimo hijoLegitimadoSelected;
    /**
     * Objeto de presentación que representa el mensaje de confirmación de
     * divorcio
     */
    private String mensajeConfirmacionDivorcio;
    /**
     * Objeto de presentación que indica si reviso nota de divorcio para
     * contrayente
     */
    private Boolean notaDivorcioContrayente;
    /**
     * Objeto de presentación que indica si reviso nota de divorcio para la
     * contrayente
     */
    private Boolean notaDivorcioLaContrayente;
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
     * Objeto ayudante para dar formato a las fechas así "dd/MM/yyyy".
     */
    private SimpleDateFormat simpleDateFormat;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Descripción del documento antecedente *
     */
    private String descripcionAntecedente;

	/**
     * Objeto almacena valor de aceptarGuardar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private boolean _aceptarGuardar;
    /**
     * Almacena el valor de si guardar o no.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean guardar;
    /**
     * Almacena la particula del contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
	public Boolean particulaElContrayente;
	
	 /**
     * Almacena la particula de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    public Boolean particulaLaContrayente;
	
	/**
     * Almacena la oficina entidadAcreditada.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private Oficina entidadAcredita;
	
	/**     
	 * Almacena el tamaño de las notas.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private int sizeNota;
	
	/**
     * ManagedBeanProperty que almacena una instancia a la clase 
     * BorradorRcnBean, usada para mostrar el PDF del registro.
     * <p> Creado por la HU-85 </p>
     * <p> Author: Carlos Tafur - Nitolo 2023/10/30 </p>
     */
    @ManagedProperty("#{borradorRcmBean}")
    private BorradorRcmBean borradorRcmBean;

    /**
     * Descripción del tipo de declarante jurídico *
     */
    private String descripcionDeclarante;
     /**
     * HU-52
     * Motivo: Objeto de presentación que indica si reviso nota de complementacion para
     * contrayentes
     * Autor: Carlos Tafur
     */
    private Boolean notaComplentariaContrayentes;
    
    /**
     * HU-52
     * Motivo: Objeto de presentación que representa el mensaje de confirmación de
     * nota complementaria	 
     * Autor: Carlos Tafur
     */
    private String mensajeNotaComplentaria;

    /**
     * ID del libro varios en la tabla SIRCANI.notas
     */
    private final static int LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));

    /**
     * Texto de la nota cuando es tipo Libro de varios.
     */
    private final static String NOTA_LIBRO_VARIOS = PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS");
    
    private AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    private SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
    
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
        
    /**
     * HU-52
     * Motivo: Tipo de registro civil para   matrimonio.
     * Autor: Carlos Tafur
     */
    private final static String TIPO_REGISTRO_RCM = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    
        /**
     * HU-52
     * Motivo: Longitud de los seriales el sistema SIRC.
     * Autor: Carlos Tafur
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
       
    public int getSizeNota() {
        return sizeNota;
    }

    public void setSizeNota(int sizeNota) {
        this.sizeNota = sizeNota;
    }

    public Boolean getGuardar() {
        return guardar;
    }

    public Boolean getparticulaElContrayente() {
        return ValidateParticulaElContrayente();
    }

    public Boolean getparticulaLaContrayente() {
        return ValidateParticulaLaContrayente();
    }

    public void setGuardar(Boolean guardar) {
        this.guardar = guardar;
    }

    public boolean isAceptarGuardar() {
        return _aceptarGuardar;
    }

    private boolean editarFormulario;

    public boolean getEditarFormulario() {
        return editarFormulario;
    }

    public Oficina getEntidadAcredita() {
        return entidadAcredita;
    }

    public void setEntidadAcredita(Oficina entidadAcredita) {
        this.entidadAcredita = entidadAcredita;
    }

    /**
     * Instancia los atributos necesarios para que el requerimiento Expedir RCM
     * funcione
	 * <p> Modificación </p>
     * <p> HU-85 Se realiza el llamado al método  iniciarVariables y se inicializa la variable usuarioSes.</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    @PostConstruct
    private void buildCtrl() {
        try {
            super.buildController();

            Oficina  oficinaUsuario = (Oficina) this.getFromSession("oficina");
            guardar = Boolean.FALSE;
            this.tiposDocumentoRCM = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
            //this.daoRcmViejo = new SircGenericController<SircRCM>(SircRCM.class, o, usuario);
            this.daoRcmNuevo = new JpaGenericController<Rcm>(Rcm.class);
            this.estadosFacade = new JpaGenericController<Estados>(Estados.class);
            this.aniFacade = new JpaGenericController<Ani>(Ani.class);
            //this.sircTIFacade = new SircGenericController<SircTI>(SircTI.class, o, usuario);
            //this.sircRCNNuipFacade = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, o, usuario);
            this.claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            //this.sircRCNNipFacade = new SircGenericController<SircRCNNip>(SircRCNNip.class, o, usuario);
            this.rcnFacade = new JpaGenericController<Rcn>(Rcn.class);

            tipoDenunciantes = new ArrayList<SelectItem>();
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_JURIDICO,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.juridico")));
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_NATURAL,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.natural")));
            this.hijoLegitimadoSelected = new HijoLegitimo();
            this.notaDivorcioContrayente = null;
            this.notaDivorcioLaContrayente = null;
            this.notaComplentariaContrayentes = null;

            this.estadosValidosDocumentoContrayente = new HashMap<Integer, String>();
            this.estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    VIGENCIA_VIGENTE),
                    "VIGENCIA_VIGENTE");
            this.estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            this.estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA),
                    "VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA");
            this.estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    VIGENCIA_CANCELADA_POR_MUERTE),
                    "VIGENCIA_CANCELADA_POR_MUERTE");
            this.estadosValidosDocumentoContrayente.put(Integer.parseInt(
                    VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009),
                    "VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009");

            this.estadosValidosDocumentoDenunciante = new HashMap<Integer, String>();
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    VIGENCIA_VIGENTE),
                    "VIGENCIA_VIGENTE");
            this.estadosValidosDocumentoDenunciante.put(Integer.parseInt(
                    VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS),
                    "VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
            this.simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
            this.afterValidation = Boolean.FALSE;

            Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("tipoEventoRCx", TIPO_EVENTO_INSCRIPCION);
            tipoDocumentosParam.put("tipoRC", TIPO_REGISTRO_RCM);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            this.antecedentesDocs = this.antecedenteRegistroCivil.findEntity("TipoAntecedenteRCx.findByEventoForString", tipoDocumentosParam);

            tipoDocumentosParam.remove("aplica");
            tipoDocumentosParam.put("implicado", IMPLICADO_EL_CONTRAYENTE);
            super.claseDocumentosElContrayente = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            tipoDocumentosParam.put("implicado", IMPLICADO_LA_CONTRAYENTE);
            super.claseDocumentosLaContrayente = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            tipoDocumentosParam.put("implicado", IMPLICADO_DENUNCIANTE);
            super.claseDocumentosDenunciante = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
            tipoDocumentosParam.remove("implicado");
            super.claseDocumentoDenuncianteJuridico = this.tipoDeclaranteJuridicoFacade.
                    findEntity("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", tipoDocumentosParam);

            super.numDocContrayenteEditable = Boolean.TRUE;
            super.numDocLaContrayenteEditable = Boolean.TRUE;
            
            //HU-85 Inicio
            usuarioSes = (SgrUsuario) super.getFromSession("usuario");
            iniciarVariables(oficinaUsuario); 
            //HU-85 Fin
            
            //HU-86 Comienzo
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            this.setMostrarConfirmacionImprimirBorrador(false);
            //HU-86 Fin

            this.setTipoInputNumeroDocContrayente(getTIPO_CAMPO_TEXTO());
            this.setTipoInputNumeroDocLaContrayente(getTIPO_CAMPO_TEXTO());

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
     * <p> Creado por la HU-85</p>
     * <p> Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */       
     private void iniciarVariables(Oficina oficinaUsuario) {
         notasNuevasList = new ArrayList<>();
         numeroActual = 1;
         numeroPestanias = 9;
         cancelarMensaje  = rb.getString("alert.salida");
         this.textoBotonSiguiente = SIGUIENTE_TEXTO;
         this.setTeclaAccesoBotonSiguiente("S");
         super.numDocLaContrayenteEditable = Boolean.TRUE;
         super.numDocContrayenteEditable = Boolean.TRUE;
         setMostrarDialogosGrabacion(true);
         bloquearNombresContrayente = true;
         bloquearNombresLaContrayente = true;
         bloquearApellidoLaContrayente = true;
         bloquearApellidoContrayente = true;
         cargarOficina(oficinaUsuario);
         setContinuarGrabar((Boolean) false);
         this.setPosponerLibroVarios(false);
         this.libroVariosDTO = new LibroVariosDTO();
         //Configuración de variables asociadas al libro de varios.
         this.libroVariosService = new LibroVariosService();
         this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
         this.libroVariosDTO.setTienePerfilRcx(true);
         this.libroVariosDTO.setProcesoFinalizado(false);
         this.libroVariosDTO.setTipoRegistro(TIPO_REGISTRO_RCM);
         this.activaLibroVarios = false;
         impresionExitosa = null;
         this.setRequeridosCamposContrayente(false);
         this.setRequeridosCamposLaContrayente(false);
         this.setRequeridosCamposDenunciante(false);
    }
     
    /**
     * Método  para consultar el objeto oficina a partir de su código.
     * <p> Creador por la HU-85 </p>
     * <p> Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param Valor de oficina actual.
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
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }
    
     /**
     * Acción JSF que agrega un hijo legitimado al RCM en caso de que se
     * encuentre en base de datos, si no se encuentra no permite continuar
     * <p>Modificación</p>
     * <p>HU-85 Se retira el parámetro definido en la firma del método y se realiza validación de campos obligatorios.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    public void addHijoLegitimoOnStart() {
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - Inicia.", super.getUserLogin());
        //HU-85 Inicio
        if (Utilidades.isEmptyOrNullable(hijoLegitimadoSelected.getSerial())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.serial.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        } else if (hijoLegitimadoSelected.getFechaInscripcion() == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.fechaInscripcion.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        //HU-85 Fin
        } else {
            if (super.rcmNuevo.getHijosLegitimos() == null) {
                super.rcmNuevo.setHijosLegitimos(new ArrayList<>());
            }
            if (this.findHijo(hijoLegitimadoSelected)) {
                super.rcmNuevo.getHijosLegitimos().add(hijoLegitimadoSelected);
                this.hijoLegitimadoSelected = new HijoLegitimo();
                 //HU-85 Inicio
                RequestContext context = RequestContext.getCurrentInstance();
                context.execute("PF('idHijosDlg').hide();");
                 //HU-85 Fin
            } else {
                RequestContext context = RequestContext.getCurrentInstance();
                context.addCallbackParam("invalidSon", true);
            }
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - Finaliza.", super.getUserLogin());
        }
    }

    /**
     * Valida que se hayan ingresado hijos legitimados
     *
     * @return Nulo para permanecer en la misma página
     */
    public String validateSons() {
        if (super.rcmNuevo.getHijosLegitimos() == null || super.rcmNuevo.getHijosLegitimos().isEmpty()) {
            this.incluirHijosLegitimados = null;
        }
        return null;
    }

    /**
     * Valida si la contrayente tiene o no particula Autor: Alejandra Rada
     * Fecha: 11-11-2016
     * <p>Modificación</p>
     * <p>HU-85 Se controla el valor del campo al cargar formulario wizard.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return boolean resultado de validación.
     */
    public boolean ValidateParticulaLaContrayente() {
        try {
            //HU-85 Inicio
            if (super.rcmNuevo.getNumDocDeLaContrayente() != null) {
                //HU-85 Fin
                Map<String, Object> map = new HashMap<String, Object>();
                super.rcmNuevo.setNumDocDeLaContrayente(super.rcmNuevo.getNumDocDeLaContrayente().trim());
                map.put("aNINuip", Long.parseLong(super.rcmNuevo.getNumDocDeLaContrayente()));
                Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                if (ani != null) {
                    if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                        if (ani.getANISexo() == null) {
                            return false;
                        }
                        if (ani.getPARId() == null
                                || !ani.getPARId().equals(Integer.parseInt(PARTICULA_DE))) {
                            return false;
                        } else {
                            return true;
                        }

                    }
                }
          //HU-85 Inicio
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
            //HU-85 Fin
        }
        return false;
    }

    /**
     * Valida si la contrayente tiene o no particula Autor: Alejandra Rada
     * Fecha: 11-11-2016
     * <p>Modificación</p>
     * <p>HU-85 Modificación: Se controla el valor del campo al cargar formulario wizard.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return Boolean resultado de validación.
     */
    public Boolean ValidateParticulaElContrayente() {
        try {
            //HU-85 Inicio
            if (super.rcmNuevo.getNumDocContrayente() != null) {
                //HU-85 Fin
                Map<String, Object> map = new HashMap<String, Object>();
                super.rcmNuevo.setNumDocContrayente(super.rcmNuevo.getNumDocContrayente().trim());
                map.put("aNINuip", Long.parseLong(super.rcmNuevo.getNumDocContrayente()));
                Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                if (ani != null) {
                    if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                        if (ani.getANISexo() == null) {
                            return false;
                        }
                        if (ani.getPARId() == null
                                || !ani.getPARId().equals(Integer.parseInt(PARTICULA_DE))) {
                            return false;
                        } else {
                            return true;
                        }
                    }
                }
            //HU-85 Inicio    
            }
            //HU-85 Fin
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        return false;
    }

    /**
     * Listener cuando cambia el valor para clase Documento Contrayente
     *
     * @param e Evento de cambio de valor JSF
     */
    public void claseDocContrayenteValueChange(ValueChangeEvent e) {
        ClaseDoc newClaseDoc = (ClaseDoc) e.getNewValue();
        this.getRcmNuevo().setClaseDocContrayente(newClaseDoc);
        this.validateElContrayenteDocument();
    }

    /**
     * Listener cuando cambia el valor para clase Documento La Contrayente
     *
     * @param e Evento de cambio de valor JSF
     */
    public void claseDocLaContrayenteValueChange(ValueChangeEvent e) {
        ClaseDoc newClaseDoc = (ClaseDoc) e.getNewValue();
        this.getRcmNuevo().setClaseDocDeLaContrayente(newClaseDoc);
        this.validateLaContrayenteDocument();
    }

    /**
     * Listener cuando cambia el valor para número Documento La Contrayente
     * <p>Modificación</p>
     * <p>HU-85 Se agrega método de limpiarCampos y booleano continuarPestanaDatosMatrimonio.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param e Evento de cambio de valor JSF
     */
    public void numeroDocLaContrayenteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocDeLaContrayente((String) e.getNewValue());
            //HU-85 Comienzo
            continuarPestanaDatosMatrimonio = false;
            limpiarCampos();
            //HU-85 Fin
        }
        if (this.rcmNuevo.getClaseDocDeLaContrayente() != null) {
            this.validateLaContrayenteDocument();
        }
        //Actualiza los datos de la contrayente.
        if (this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) || this.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
            this.actualizarVistaLaContrayente(rcmNuevo.getPrimerNombreDeLaContrayente(), rcmNuevo.getSegundoNombreDeLaContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(),
                    rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getFechaNacLaContrayente());
        }
    }

    /**
     * Listener cuando cambia el valor para número Documento Contrayente
     * <p>Modificación</p>
     * <p>HU-85 Se agrega método de limpiarCampos y booleano continuarPestanaDatosMatrimonio.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param e Evento de cambio de valor JSF
     */
    public void numeroDocContrayenteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocContrayente((String) e.getNewValue());
            //HU-85 Comienzo
            continuarPestanaDatosMatrimonio =false;
            limpiarCampos();
            //HU-85 Fin
        }
        if(this.rcmNuevo.getClaseDocContrayente() != null){
            this.validateElContrayenteDocument();
        }
        //Actualiza los datos de el contrayente.
        if (this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA) || this.rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TARJETA_IDENTIDAD)) {
            this.actualizarVistaContrayente(rcmNuevo.getPrimerNombreContrayente(), rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoContrayente(),
                    rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getFechaNacElContrayente());
        }
    }
    
    /**
     * Listener cuando cambia el valor para número Documento denunciante.
     * <p> Creado por la HU-85 </p>
     * <p> Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param e valor de evento de la vista.
     */
    public void numeroElDenuncianteValueChange(ValueChangeEvent e) {
        if (this.rcmNuevo != null) {
            this.rcmNuevo.setNumDocDeclarante((String) e.getNewValue());
        }
        if (this.rcmNuevo.getClaseDocDeclarante() != null && this.rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA)) {
                this.validateElDenunciante();
            }
        //Metodo actualiza datos de el denunciante.
        this.actualizarVistaDenunciante(rcmNuevo.getPrimerNombreDenunciante(), rcmNuevo.getSegundoNombreDenunciante(), rcmNuevo.getPrimerApellidoDenunciante(),
                rcmNuevo.getSegundoApellidoDenunciante());
    }
    
    /**
     * Método para gestionar la actualización en la vista los datos del declarante.
     * <p> Creado por la HU-85 </p>
     * <p> Author: Kenne Arenas - Nitolo - 2024/05/16.</p>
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
     * Instancia el hijo legitimado seleccionado de nuevo para que su valor sea
     * reiniciado
     *
     * @param actionEvent Evento de acción JSF
     */
    public void addNewHijoLegitimo(ActionEvent actionEvent) {
        this.hijoLegitimadoSelected = new HijoLegitimo();
    }

    /**
     * Validar la existencia de registros anteriores
     *
     * Modificado: en la búsqueda de registros existentes se incluyan los
     * correspondientes a post grabación Autor: Leonardo Herrera Rojas Fecha:
     * 24-04-2015
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * SircRCM</li>
     * </ul>
     * 2017-09-19<br>
     * José Polo.
     * </p>
     * <p>
     * Modificación HU-52:
     * <ul>
     * <li>Se utilizan los cuatro estados validos SircRCM  y se llama método  
     * validarEstadoRegistroSirc para validar que no existan registros inválidos.</li>
     * </ul>
     * </p>
     * <p>Autor: Carlos Tafur - 2023/04/14.</p>
     * 
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se reemplaza la forma de actualizar la vista al mostrar un mensaje.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return Boolean valor de validación.
     */
    private Boolean validarNotaDivorcioContrayente() {
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);
            //HU-85 Comienzo
            if (super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(SIN_INFORMACION)) {
			//HU-85 Fin
            } else if (this.notaDivorcioContrayente == null) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("claseDocContrayente", super.rcmNuevo.getClaseDocContrayente().getClaseDoc());
                map.put("numDocContrayente", n.completarNumDoc(super.rcmNuevo.getClaseDocContrayente().getClaseDoc(), super.rcmNuevo.getNumDocContrayente()));
				//HU-85 Comienzo
                String estados = SIRC_ESTADO_VALIDO
                        + "," + SIRC_ESTADO_REEMPLAZADO_VALIDO;
				//HU-85 Fin
                map.put("estadoProceso", Arrays.asList(estados.split(",")));

                List<SircRCM> rcmViejosDelContrayente;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    rcmViejosDelContrayente = this.daoRcmViejo.
                            findEntity("SircRCM.findByClaseDocAndNumContrayente", map);

                } else {
                    rcmViejosDelContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(
                            super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),super.rcmNuevo.getNumDocContrayente(), Arrays.asList(WS_SIRC_ESTADO_VALIDO, 
                            WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                }
                //HU-85 Comienzo
                map.put("estadoProceso", Arrays.asList(new Estados(ESTADO_AUTORIZADO),
                        new Estados(ESTADO_CONFIRMACION_GRABADO)));
               	//HU-85 Fin
                List<Rcm> rcmNuevosDelContrayente = this.daoRcmNuevo.findEntity("Rcm.findByClaseDocAndNumDocContrayenteEstados", map);
                
                boolean estadoValidoRegistroEl = validarEstadoRegistroSirc(rcmViejosDelContrayente);
                  
                if ((rcmViejosDelContrayente != null && !rcmViejosDelContrayente.isEmpty() && estadoValidoRegistroEl)
                        || (rcmNuevosDelContrayente != null && !rcmNuevosDelContrayente.isEmpty())) {
                    mensajeConfirmacionDivorcio = super.
                            getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "expedir.rcm.contrayenteConRCMValido",
                                    super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocContrayente());
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.contrayenteConRCMValido", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocContrayente());
                    
                    //HU-85 Inicio
                    RequestContext.getCurrentInstance().update("mainForm:iddlgConfirmacionDivorcioEl");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalNotaDivorcioContrayente();");
                    //HU-85 Fin

                    ret = Boolean.FALSE;
                }
            } else if (!this.notaDivorcioContrayente) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("claseDocContrayente", super.rcmNuevo.getClaseDocContrayente().getClaseDoc());
                map.put("numDocContrayente", n.completarNumDoc(super.rcmNuevo.getClaseDocContrayente().getClaseDoc(), super.rcmNuevo.getNumDocContrayente()));
				// HU-85 Comienzo
                String estados = SIRC_ESTADO_VALIDO
                        + "," + SIRC_ESTADO_REEMPLAZADO_VALIDO;
				// HU-85 Fin
                map.put("estadoProceso", Arrays.asList(estados.split(",")));

                List<SircRCM> rcmViejosDelContrayente;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    rcmViejosDelContrayente = this.daoRcmViejo.
                            findEntity("SircRCM.findByClaseDocAndNumContrayente", map);
                } else {
                    rcmViejosDelContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(
                           super.rcmNuevo.getClaseDocContrayente().getClaseDoc(), super.rcmNuevo.getNumDocContrayente(),Arrays.asList(WS_SIRC_ESTADO_VALIDO, 
                           WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                }
                // HU-85 Comienzo
                map.put("estadoProceso", this.estadosFacade.find(ESTADO_AUTORIZADO));
                // HU-85 Fin
                List<Rcm> rcmNuevosDelContrayente = this.daoRcmNuevo.findEntity("Rcm.findByClaseDocAndNumDocContrayente", map);
                
                  boolean estadoValidoRegistroEl = validarEstadoRegistroSirc(rcmViejosDelContrayente);

                if (rcmViejosDelContrayente != null && !rcmViejosDelContrayente.isEmpty() && estadoValidoRegistroEl) {
                    SircRCM rcm1 = rcmViejosDelContrayente.get(0);

                    Oficina o = null;

                    if (rcm1.getCodOficina() != null) {
                        o = this.oficinaFacade.find(rcm1.getCodOficina());
                    }

                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.notaDivorcioNoConfirmada", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocContrayente(),
                            rcm1.getPrimerNombreContrayente() != null ? rcm1.getPrimerNombreContrayente() : "",
                            rcm1.getSegundoNombreContrayente() != null ? rcm1.getSegundoNombreContrayente() : "",
                            rcm1.getPrimerApellidoContrayente() != null ? rcm1.getPrimerApellidoContrayente() : "",
                            rcm1.getSegundoApellidoContrayente() != null ? rcm1.getSegundoApellidoContrayente() : "",
                            rcm1.getPrimerNombreDeLaContrayente() != null ? rcm1.getPrimerNombreDeLaContrayente() : "",
                            rcm1.getSegundoNombreDeLaContrayente() != null ? rcm1.getSegundoNombreDeLaContrayente() : "",
                            rcm1.getPrimerApellidoDeLaContrayente() != null ? rcm1.getPrimerApellidoDeLaContrayente() : "",
                            rcm1.getSegundoApellidoDeLaContrayente() != null ? rcm1.getSegundoApellidoDeLaContrayente() : "",
                            rcm1.getSerial(),
                            simpleDateFormat.format(rcm1.getFechaInscripcion()),
                            o != null ? o.getDescripcion() : rcm1.getCodOficina()
                    );
                    RequestContext context = RequestContext.getCurrentInstance();
                    context.addCallbackParam("confirmarNotaDelContrayente", true);
                    ret = Boolean.FALSE;
                } else if (rcmNuevosDelContrayente != null && !rcmNuevosDelContrayente.isEmpty()) {
                    Rcm rcm1 = rcmNuevosDelContrayente.get(0);
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.notaDivorcioNoConfirmada", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocContrayente(),
                            rcm1.getPrimerNombreContrayente() != null ? rcm1.getPrimerNombreContrayente() : "",
                            rcm1.getSegundoNombreContrayente() != null ? rcm1.getSegundoNombreContrayente() : "",
                            rcm1.getPrimerApellidoContrayente() != null ? rcm1.getPrimerApellidoContrayente() : "",
                            rcm1.getSegundoApellidoContrayente() != null ? rcm1.getSegundoApellidoContrayente() : "",
                            rcm1.getPrimerNombreDeLaContrayente() != null ? rcm1.getPrimerNombreDeLaContrayente() : "",
                            rcm1.getSegundoNombreDeLaContrayente() != null ? rcm1.getSegundoNombreDeLaContrayente() : "",
                            rcm1.getPrimerApellidoDeLaContrayente() != null ? rcm1.getPrimerApellidoDeLaContrayente() : "",
                            rcm1.getSegundoApellidoDeLaContrayente() != null ? rcm1.getSegundoApellidoDeLaContrayente() : "",
                            rcm1.getSerial(),
                            simpleDateFormat.format(rcm1.getFechaInscripcion()),
                            rcm1.getCodOficinaRCM().getDescripcion());
                    RequestContext context = RequestContext.getCurrentInstance();
                    context.addCallbackParam("confirmarNotaDelContrayente", true);
                    ret = Boolean.FALSE;
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
            ret = Boolean.FALSE;
        }
        return ret;
    }
    
   /**
     * HU-52
     * Validar la existencia de registros anteriores con los mismos contrayentes y con nota
     * de complementación  para realizar su redirección  correspondiente.
     * 
     * <p>Author: Carlos Tafur - 2023/04/14.</p>
     * <p> Modificación: </p>
     * <ul>
     * <li>HU-85 Se reemplaza la forma de actualizar la vista al mostrar un mensaje.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>  
     * 
     * @return Boolean resultado de validación.
     */
    private Boolean validarEstadoCivilContrayentes () {
        Boolean ret = Boolean.TRUE;
        try {
        	// HU-85 Comienzo
            if (super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(SIN_INFORMACION) || super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim().equalsIgnoreCase(SIN_INFORMACION)) {
            // HU-85 Fin
            } else  {
                notaComplentariaContrayentes = null;
                List<SircRCM> rcmViejosDelContrayente;
                List<SircRCM> rcmViejosDeLaContrayente = null;
                String numeroEl = Utilidades.lpad(rcmNuevo.getNumDocContrayente().trim(), LONGITUD_SERIAL_SIRC, "0");
                String numeroElla = Utilidades.lpad(rcmNuevo.getNumDocDeLaContrayente().trim(),LONGITUD_SERIAL_SIRC, "0");
                String claseDocEl = rcmNuevo.getClaseDocContrayente().getClaseDoc();
                String claseDocElla = rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc();

                rcmViejosDelContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(claseDocEl,  numeroEl,  Arrays.asList(WS_SIRC_ESTADO_VALIDO, 
                        WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                
                rcmViejosDeLaContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(claseDocElla , numeroElla, Arrays.asList(WS_SIRC_ESTADO_VALIDO, 
                        WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                
                String tipoRegistroUnico, tipoRegistroAdicional = "";
                mensajeNotaComplentaria = "" ;
                
                boolean estadoValidoRegistroEl = validarEstadoRegistroSirc(rcmViejosDelContrayente);
                boolean estadoValidoRegistroElla = validarEstadoRegistroSirc(rcmViejosDeLaContrayente);
                
                if ((rcmViejosDelContrayente != null && !rcmViejosDelContrayente.isEmpty() && estadoValidoRegistroEl)
                        && (rcmViejosDeLaContrayente != null && !rcmViejosDeLaContrayente.isEmpty()) && estadoValidoRegistroElla) {
                    boolean estadoCivilParejaNum, estadoCivilParejaDoc, validacionPareja; 
                    String claseMatrimonioCivil = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.tipo.civil");
                    String claseMatrimonioReligioso = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.tipo.religioso");
                    
                    SircRCM rcmEl = rcmViejosDelContrayente.get(0);
                    SircRCM rcmElla = rcmViejosDeLaContrayente.get(0);
                    //valida que en las dos busquedas por cada contrayente sean los mismos 
                    estadoCivilParejaDoc = claseDocEl.equals(rcmElla.getClaseDocContrayente()) &&  claseDocElla.equals(rcmEl.getClaseDocDeLaContrayente());
                    estadoCivilParejaNum = numeroEl.equals(rcmElla.getNumDocContrayente()) && numeroElla.equals(rcmEl.getNumDocDeLaContrayente());
                    validacionPareja = estadoCivilParejaDoc &&  estadoCivilParejaNum;
                                     
                    //escenario donde los contrayentes tengan un solo registro de matrimonio
                    if (rcmViejosDelContrayente.size() == 1 && rcmViejosDeLaContrayente.size() == 1) {
                        // HU-85 Comienzo
                        tipoRegistroUnico = CLASE_MATRIMONIO_RELIGIOSO.equalsIgnoreCase(rcmEl.getClaseMatrimonio()) ? 
                                                               claseMatrimonioReligioso: claseMatrimonioCivil;                   
                        // HU-85 Fin           
                        WSResultadoConsultaNotasRCX consultaDatos = ConsultarWebServiceNotasRCX.consultarNotasRCX(rcmEl.getFechaInscripcion(), 
                                                                                 rcmEl.getSerial(), getClienteWSproperty("SIRC_PARAMETRO_RCM"));
                        boolean buscarNotas = false;
                        String tipoMatrimonioNota = "";
                        
                           //Busqueda de nota complementaria 
                         if (validacionPareja && consultaDatos != null) {
                            if (consultaDatos.getRcx() != null && !consultaDatos.getRcx().isEmpty()) {
                                for (WSRcx notas : consultaDatos.getRcx()) {
                                    for (WSNotaRCx2 nota : notas.getNotas().getNota()) {
                                        //El codigo de nota a buscar 19 = DIVORCIO O CESACION DE EFECTOS CIVILES
                                        // HU-85 Comienzo
                                        BigInteger valorEsperado = new BigInteger(NOTA_DIVORCIO);
                                        // HU-85 Fin
                                        BigInteger valorObtenido = nota.getIdComentario();

                                        if (valorEsperado.equals(valorObtenido)) {
                                            tipoMatrimonioNota =  tipoRegistroUnico. equals(claseMatrimonioReligioso) ? claseMatrimonioCivil: claseMatrimonioReligioso;
                                            buscarNotas = true;
                                        }
                                    }
                                }
                            }
                        }
                        
                        if (buscarNotas && validacionPareja){
                            mensajeNotaComplentaria = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                                                    "expedir.rcm.notaMatrimonioAdicional", tipoRegistroUnico, tipoMatrimonioNota);
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.contrayentesConRCMValido", FacesMessage.SEVERITY_INFO, tipoRegistroUnico);
                            
                            //HU-85 Inicio
                            RequestContext.getCurrentInstance().update("mainForm:idInformativoNotaComplementara");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalInformacionContrayentes();");
                            //HU-85 Fin
                             
                            this.notaComplentariaContrayentes = Boolean.FALSE;
                            ret = Boolean.FALSE;
                        } else{
                            this.notaComplentariaContrayentes = Boolean.TRUE;
                        }
                                             
                        if (validacionPareja  && this.notaComplentariaContrayentes) {
                            
                            mensajeNotaComplentaria = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "expedir.rcm.registroNotaMatrimonio", tipoRegistroUnico);
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "expedir.rcm.contrayentesConRCMValido", FacesMessage.SEVERITY_INFO);
                            
                            //HU-85 Inicio
                            RequestContext.getCurrentInstance().update("mainForm:idEstadoContrayentes");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalEstadoCivilDiferente();");
                            //HU-85 Fin
                            ret = Boolean.FALSE;
                            
                            //TODO  pendiente cargue de esta información en complementación de notas.
                            super.setObjectInSession("datosContrayente", rcmEl);
                            super.setObjectInSession("datosDeLaContrayente", rcmElla);
                        }                 
                        
                    } else  if (rcmViejosDelContrayente.size() == 2 && rcmViejosDeLaContrayente.size() == 2) {
                        
                        boolean validacionPareja2;
                        SircRCM rcmElAdicional = rcmViejosDelContrayente.get(1);
                        SircRCM rcmEllaAdicional = rcmViejosDeLaContrayente.get(1);

                        //realizar validaciones entre los datos ingresados para la busqueda y los obtenidos 
              
                        estadoCivilParejaDoc =   estadoCivilParejaDoc &&  claseDocEl.equals(rcmEllaAdicional.getClaseDocContrayente()) &&  
                                                                                                   claseDocElla.equals(rcmElAdicional.getClaseDocDeLaContrayente());
                        estadoCivilParejaNum =   estadoCivilParejaNum && numeroEl.equals(rcmEllaAdicional.getNumDocContrayente()) && 
                                                                                                   numeroElla.equals(rcmElAdicional.getNumDocDeLaContrayente());
                        validacionPareja2 = estadoCivilParejaDoc && estadoCivilParejaNum;
                        // HU-85 Comienzo                                      
                        tipoRegistroUnico = CLASE_MATRIMONIO_RELIGIOSO.equalsIgnoreCase(rcmEl.getClaseMatrimonio()) ? 
                                             claseMatrimonioCivil : claseMatrimonioReligioso;
                        tipoRegistroAdicional = CLASE_MATRIMONIO_RELIGIOSO.equalsIgnoreCase(rcmEllaAdicional.getClaseMatrimonio()) ? 
                                             claseMatrimonioCivil : claseMatrimonioReligioso;                  
                        if ( validacionPareja2) {
                           mensajeNotaComplentaria = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                                     "expedir.rcm.registroDosTiposCR", tipoRegistroUnico, tipoRegistroAdicional);
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "expedir.rcm.registroDosTiposCR", FacesMessage.SEVERITY_ERROR, tipoRegistroUnico, tipoRegistroAdicional);
                            RequestContext.getCurrentInstance().update("mainForm:idInformativoNotaComplementara");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("modalInformacionContrayentes();");
                        //HU-85 Fin
                            ret = Boolean.FALSE;         
                        }                 
                    }
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
            ret = Boolean.FALSE;
        }
        return ret;
    }
    
     /**
     * HU-52
     * Método para validar los resultados obtenidos de SIRC no se han inválidos.
     * <p>
     * Autor: Carlos Tafur - 2023/04/14.
     * @param listaRegistroRCM a verificar.
     * @return boolean resultado de validación.
     */
    public boolean validarEstadoRegistroSirc (List<SircRCM> listaRegistroRCM) {
         boolean estadoValido = true;
         List<String> listadoEstadosInvalidos = new ArrayList<>();
         //HU-85 Comienzo
         listadoEstadosInvalidos.add(SIRC_ESTADO_INVALIDO);
         listadoEstadosInvalidos.add(SIRC_ESTADO_INVALIDO_TILDE);
         listadoEstadosInvalidos.add(SIRC_ESTADO_ANOMALO_INVALIDO);
         listadoEstadosInvalidos.add(SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO);
         //HU-85 Fin
        
        if (listaRegistroRCM != null) {
            for (SircRCM sircRcm : listaRegistroRCM) {
                  LOG.log(Level.INFO, 
                  "El serial del regstro RCM es {0} y su estado en SIRC es {1}", new Object[]{sircRcm.getSerial(), sircRcm.getEstado()});
                  if (listadoEstadosInvalidos.contains(sircRcm.getEstado())) estadoValido = false;
            }
        }
        return estadoValido;
    }
    
    /**
     * HU-52
     * Permite la redición cuando el usuario decida agregar  nota 
     * complementaria de otro tipo de matrimonio.
     * <p>Author: Carlos Tafur - 2022/04/14.</p>
     * <p>
     * HU-52
     * Modificación: se cambia la redición a mostrar mensaje informativo al usuario.
     * </p>
     * <p>Author: Carlos Tafur - 2023/06/20.</p>
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se reemplaza la forma de actualizar la vista al mostrar un mensaje.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void agregarNotaComplementaria() {

        mensajeNotaComplentaria = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                "expedir.rcm.info.notaComplementaria");
         super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                "expedir.rcm.contrayentesConRCMValido", FacesMessage.SEVERITY_INFO);
         //HU-85 Inicio
        RequestContext.getCurrentInstance().update("mainForm:idInformativoNotaComplementara");
        contexto = RequestContext.getCurrentInstance();
        contexto.execute("modalInformacionContrayentes();");
         //HU-85 Fin
    }
    /**
     * Validar la existencia de registros anteriores
     *
     * Modificado: en la búsqueda de registros existentes se incluyan los
     * correspondientes a post grabación Autor: Leonardo Herrera Rojas Fecha:
     * 24-04-2015
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * SircRCM</li>
     * </ul>
     * 2017-09-19<br>
     * José Polo.
     * </p>
     *  <p>
     * Modificación HU-52:
     * <ul>
     * <li>Se utilizan los cuatro estados validos y se llama metodo 
     * validarEstadoRegistroSirc para validar que no existan registros invalidos.</li>
     * </ul>
     * </p>
     * <p>Autor: Carlos Tafur - 2023/04/14.</p>
     * <p> Modificación </p>
     * <ul>
     * <li>HU-85 Se reemplaza la forma de actualizar la vista al mostrar un mensaje.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    private Boolean validarNotaDivorcioLaContrayente() {
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim().equalsIgnoreCase(SIN_INFORMACION) || super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(SIN_INFORMACION)) {

            } else if (this.notaDivorcioLaContrayente == null) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("claseDocDeLaContrayente", super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());
                map.put("numDocDeLaContrayente", n.completarNumDoc(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), super.rcmNuevo.getNumDocDeLaContrayente()));
				//HU-85 Inicio
                String estados = SIRC_ESTADO_VALIDO
                        + "," + SIRC_ESTADO_REEMPLAZADO_VALIDO;
				//HU-85 Fin
                map.put("estadoProceso", Arrays.asList(estados.split(",")));

                List<SircRCM> rcmViejosDeLaContrayente = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                    rcmViejosDeLaContrayente = this.daoRcmViejo.
                            findEntity("SircRCM.findByClaseDocAndNumLaContrayente", map);

                } else {
                    rcmViejosDeLaContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(
                           super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), super.rcmNuevo.getNumDocDeLaContrayente(), Arrays.asList(WS_SIRC_ESTADO_VALIDO,  
                            WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                }
				//HU-85 Inicio
                map.put("estadoProceso", Arrays.asList(new Estados(ESTADO_AUTORIZADO),
                        new Estados(ESTADO_CONFIRMACION_GRABADO)));
                //HU-85 Inicio
                List<Rcm> rcmNuevosDeLaContrayente = this.daoRcmNuevo.findEntity("Rcm.findByClaseDocAndNumDocLaContrayenteEstados", map);
                
                boolean estadoValidoRegistroElla = validarEstadoRegistroSirc(rcmViejosDeLaContrayente);
                
                if ((rcmViejosDeLaContrayente != null && !rcmViejosDeLaContrayente.isEmpty() && estadoValidoRegistroElla)
                        || (rcmNuevosDeLaContrayente != null && !rcmNuevosDeLaContrayente.isEmpty())) {
                    mensajeConfirmacionDivorcio = super.
                            getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "expedir.rcm.contrayenteConRCMValido",
                                    super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocDeLaContrayente());
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.contrayenteConRCMValido", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocDeLaContrayente());
                    //HU-85 Inicio
                     RequestContext.getCurrentInstance().update("mainForm:iddlgConfirmacionDivorcioElla");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalNotaDivorcioLaContrayente();");
                    //HU-85 Fin
                    ret = Boolean.FALSE;
                }
            } else if (!this.notaDivorcioLaContrayente) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("claseDocDeLaContrayente", super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());
                map.put("numDocDeLaContrayente", n.completarNumDoc(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), super.rcmNuevo.getNumDocDeLaContrayente()));
				//HU-85 Inicio
                String estados = SIRC_ESTADO_VALIDO
                        + "," + SIRC_ESTADO_REEMPLAZADO_VALIDO;
				//HU-85 Fin	
                map.put("estadoProceso", Arrays.asList(estados.split(",")));

                List<SircRCM> rcmViejosDeLaContrayente = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

                    rcmViejosDeLaContrayente = this.daoRcmViejo.
                            findEntity("SircRCM.findByClaseDocAndNumLaContrayente", map);
                } else {
                    rcmViejosDeLaContrayente = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(
                           super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),  super.rcmNuevo.getNumDocDeLaContrayente(), Arrays.asList(WS_SIRC_ESTADO_VALIDO, 
                           WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                }
                map.put("estadoProceso", this.estadosFacade.find(ESTADO_AUTORIZADO));
                List<Rcm> rcmNuevosDeLaContrayente = this.daoRcmNuevo.findEntity("Rcm.findByClaseDocAndNumDocLaContrayente", map);
                
                boolean estadoValidoRegistroElla = validarEstadoRegistroSirc(rcmViejosDeLaContrayente);

                if (rcmViejosDeLaContrayente != null && !rcmViejosDeLaContrayente.isEmpty() && estadoValidoRegistroElla) {
                    SircRCM rcm1 = rcmViejosDeLaContrayente.get(0);

                    Oficina o = null;

                    if (rcm1.getCodOficina() != null) {
                        o = this.oficinaFacade.find(rcm1.getCodOficina());
                    }

                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.notaDivorcioNoConfirmada", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocDeLaContrayente(),
                            rcm1.getPrimerNombreContrayente() != null ? rcm1.getPrimerNombreContrayente() : "",
                            rcm1.getSegundoNombreContrayente() != null ? rcm1.getSegundoNombreContrayente() : "",
                            rcm1.getPrimerApellidoContrayente() != null ? rcm1.getPrimerApellidoContrayente() : "",
                            rcm1.getSegundoApellidoContrayente() != null ? rcm1.getSegundoApellidoContrayente() : "",
                            rcm1.getPrimerNombreDeLaContrayente() != null ? rcm1.getPrimerNombreDeLaContrayente() : "",
                            rcm1.getSegundoNombreDeLaContrayente() != null ? rcm1.getSegundoNombreDeLaContrayente() : "",
                            rcm1.getPrimerApellidoDeLaContrayente() != null ? rcm1.getPrimerApellidoDeLaContrayente() : "",
                            rcm1.getSegundoApellidoDeLaContrayente() != null ? rcm1.getSegundoApellidoDeLaContrayente() : "",
                            rcm1.getSerial(),
                            simpleDateFormat.format(rcm1.getFechaInscripcion()),
                            o != null ? o.getDescripcion() : rcm1.getCodOficina()
                    );
                    RequestContext context = RequestContext.getCurrentInstance();
                    context.addCallbackParam("confirmarNotaDelContrayente", true);
                    ret = Boolean.FALSE;
                } else if (rcmNuevosDeLaContrayente != null && !rcmNuevosDeLaContrayente.isEmpty()) {
                    Rcm rcm1 = rcmNuevosDeLaContrayente.get(0);
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.notaDivorcioNoConfirmada", FacesMessage.SEVERITY_ERROR,
                            super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                            super.rcmNuevo.getNumDocDeLaContrayente(),
                            rcm1.getPrimerNombreContrayente() != null ? rcm1.getPrimerNombreContrayente() : "",
                            rcm1.getSegundoNombreContrayente() != null ? rcm1.getSegundoNombreContrayente() : "",
                            rcm1.getPrimerApellidoContrayente() != null ? rcm1.getPrimerApellidoContrayente() : "",
                            rcm1.getSegundoApellidoContrayente() != null ? rcm1.getSegundoApellidoContrayente() : "",
                            rcm1.getPrimerNombreDeLaContrayente() != null ? rcm1.getPrimerNombreDeLaContrayente() : "",
                            rcm1.getSegundoNombreDeLaContrayente() != null ? rcm1.getSegundoNombreDeLaContrayente() : "",
                            rcm1.getPrimerApellidoDeLaContrayente() != null ? rcm1.getPrimerApellidoDeLaContrayente() : "",
                            rcm1.getSegundoApellidoDeLaContrayente() != null ? rcm1.getSegundoApellidoDeLaContrayente() : "",
                            rcm1.getSerial(),
                            simpleDateFormat.format(rcm1.getFechaInscripcion()),
                            rcm1.getCodOficinaRCM().getDescripcion());
                    RequestContext context = RequestContext.getCurrentInstance();
                    context.addCallbackParam("confirmarNotaDelContrayente", true);
                    ret = Boolean.FALSE;
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
            ret = Boolean.FALSE;
        }
        return ret;
    }

    /**
     * Valida primera fase, ósea nota divorcio contrayente, nota divorcio la
     * contrayente, documento el contrayente, documento la contrayente y el
     * denunciante
     * <p> Modificación </p>
     * <ul>
     * <li>HU-85  Se retira validación del declarante y cambia valor de retorno.</li> 
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return boolean para determinar si avanza a proxima pestaña.
     */
    public boolean validation() {
        //HU-85 Inicio
        boolean ok = true;
        try {
            ok = this.validarEstadoCivilContrayentes() && ok ? Boolean.TRUE : Boolean.FALSE;
            if(!ok)return ok;    
                if (ok) {
                 ok = this.validateElContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
                 if(!ok)return ok;
             }     
            if (ok) {
                    ok = this.validarNotaDivorcioContrayente() && ok ? Boolean.TRUE : Boolean.FALSE;
                    if(!ok)return ok;
                }
                ok = this.validateLaContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
                if(!ok)return ok;
                if (ok) {
                    ok = this.validarNotaDivorcioLaContrayente() && ok ? Boolean.TRUE : Boolean.FALSE;
                    if(!ok)return ok;
                }
            if (ok) {
                if (this.getMostrarConfirmacionImprimirBorradorEdicion()) {
                    this.rcmNuevo.setEntidadCapitulaciones(null);
                }
                continuarPestanaDatosMatrimonio = true;
            }      
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        return ok;
        //HU-85 Fin
    }
    
/**
 * Cuando se presenta mensaje de nota de divorcio se volverá  a validar 
 * el estado civil para determinar si continua a la siguiente pestaña.
 * <p> Creado por la HU-85 </p>
 * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
 * 
 */
    public void validarNotaDivorcioContrayentes() {
        if (validation()) {
            RequestContext.getCurrentInstance().execute("controlSiguiente.siguiente()");
        }
    }

    /**
     * Valida la fecha de capitulaciones
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo  de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateFechaCapitulaciones() {
        Boolean ret = Boolean.TRUE;
        if (super.rcmNuevo.getFechaInscripcion() != null && super.rcmNuevo.getFechaOtorgamientoEscritura() != null) {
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
     * Listener cuando cambia el valor para documento del contratante
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta según  el documento la habilitación de campos.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo -2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF.
     */
    public void docContratanteValueChange(ValueChangeEvent e) {
        //HU-85 Inicio
        continuarPestanaDatosMatrimonio = false;
        this.notaDivorcioContrayente = null;
        limpiarCampos();

        if (e.getNewValue() instanceof ClaseDoc) {
            this.rcmNuevo.setNumDocContrayente(null);
            this.resetContrayente();

            ClaseDoc c = (ClaseDoc) e.getNewValue();

            if (c != null
                    && c.getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                super.numDocContrayenteEditable = Boolean.TRUE;
                this.rcmNuevo.setNumDocContrayente(null);
            } else {
                super.numDocContrayenteEditable = Boolean.FALSE;
            }
             if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA) ||
                    c.getClaseDoc().equalsIgnoreCase(TARJETA_DE_IDENTIDAD)) {
                bloquearNombresContrayente=  true;
                bloquearApellidoContrayente = true;
                this.setTipoInputNumeroDocContrayente(this.getTIPO_CAMPO_NUMERICO());
            }else {
                 bloquearApellidoContrayente = false;
                 bloquearNombresContrayente = false;
                 this.setTipoInputNumeroDocContrayente(this.getTIPO_CAMPO_TEXTO());
            }
        }
        //HU-85 Fin
    }

    /**
     * Listener cuando cambia el valor para documento de la contratante
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se ajusta según  el documento la habilitación de campos.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF
     */
    public void docLaContratanteValueChange(ValueChangeEvent e) {
        //HU-85 Inicio
        this.notaDivorcioLaContrayente = null;
        continuarPestanaDatosMatrimonio = false;
        limpiarCampos();

        if (e.getNewValue() instanceof ClaseDoc) {
            this.rcmNuevo.setNumDocDeLaContrayente(null);
            this.resetLaContrayente();

            ClaseDoc c = (ClaseDoc) e.getNewValue();

            if (c != null && c.getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                super.numDocLaContrayenteEditable = Boolean.TRUE;
                this.rcmNuevo.setNumDocDeLaContrayente(null);
            } else {
                super.numDocLaContrayenteEditable = Boolean.FALSE;
            }
            
            if (c.getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA) ||
                    c.getClaseDoc().equalsIgnoreCase(TARJETA_DE_IDENTIDAD)) {
                bloquearNombresLaContrayente = true;
                bloquearApellidoLaContrayente =true;
                this.setTipoInputNumeroDocLaContrayente(this.getTIPO_CAMPO_NUMERICO());
            }else {
                bloquearNombresLaContrayente = false;
                bloquearApellidoLaContrayente = false;
                this.setTipoInputNumeroDocLaContrayente(this.getTIPO_CAMPO_TEXTO());
            }
        }
        //HU-85 Fin
    }

    /**
     * Listener cuando cambia el valor para documento del declarante
     *
     * @param e Evento de cambio de valor JSF
     */
    public void docDeclaranteValueChange(ValueChangeEvent e) {
        this.rcmNuevo.setNumDocDeclarante(null);
    }

    /**
     * Listener cuando cambia el valor para documento Antecedente
     * <p> Modificación</p>
     * <ul>
     * <li>HU-85 Se llena la lista listadoNotasDTO con las notas cargadas para el registro, que 
     * se utilizaran en la pestaña de notas y cuando se selecciona un documento se limpia listadoNotasDTO.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF.
     */
    public void docAntecedenteValueChange(ValueChangeEvent e) {
        try {
            TipoDocAntecedente newTipoDocAntecedente = (TipoDocAntecedente) e.getNewValue();
            //HU-85 Inicio
            List<String> tipoEventosParam = new ArrayList<>();
            tipoEventosParam.add(TIPO_EVENTO_INSCRIPCION);

            Map<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("tipoEventosRCx", tipoEventosParam);
            tipoDocumentosParam.put("aplica", Boolean.TRUE);
            tipoDocumentosParam.put("tipoRC", TIPO_REGISTRO_RCM);
            List<String> codTipoDocAntecedenteParam = new ArrayList<>();
            codTipoDocAntecedenteParam.add(newTipoDocAntecedente.getCodTipoDocAntecedente());
            tipoDocumentosParam.put("codTipoDocAntecedente", codTipoDocAntecedenteParam);
            super.notasForCorreccion = this.notaFacade.findEntity("Notas.findByIdDocAntecedentesRCEvento", tipoDocumentosParam);
            if (super.notasNuevasList != null) {
                super.notasNuevasList.clear();
            }
            //HU-85 Inicio
            if (super.listadoNotasDTO != null) {
                super.listadoNotasDTO.clear();
            }
            NotasDTO a = new NotasDTO();
            if (listadoNotasDTO == null || listadoNotasDTO.isEmpty()){
                listadoNotasDTO = a.getListNotasDTO(notasForCorreccion);
            } 
            if (newTipoDocAntecedente.getCodTipoDocAntecedente().equals("AL")
                    || newTipoDocAntecedente.getCodTipoDocAntecedente().equals("EC")) {
                for (NotasDTO n : listadoNotasDTO) {
                    if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                        n.getNota().setDescripcionUsuario("FOLIO");
                        n.setHabilitadoText(true);
                        if (!n.isSeleccionado())  n.setSeleccionado(false); 
                        break;
                        
            //HU-85 Fin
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
     * Valida Documento del contrayente
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     *
     * Modificado: validar que el sexo de los contrayentes sea consistente
     * frente a los datos registrados en ANI Autor: Leonardo Herrera Rojas
     * Fecha: 23-04-2015 Modificado: Valida si el contrayente tiene o no
     * particula y permite seguir con el registro en caso de tenerla Autor:
     * Alejandra Rada Fecha: 11-11-2016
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
     * <li> HU-85 Se agrega el llamado de mensaje cuando no existe en ANI.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    private Boolean validateElContrayenteDocument() {
        Boolean ret = Boolean.TRUE;
        try {
            if (getRcmNuevo() != null) {
                NumDocValidations n = new NumDocValidations(this.locale);
				
				//HU-85 Inicio
                if (TIPO_DOCUMENTO_CEDULA.equals(getRcmNuevo().getClaseDocContrayente().getClaseDoc())) {
            	//HU-85 Fin   
                    if (super.rcmNuevo.getNumDocContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocContrayente().matches("\\d+")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.contrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocContrayente(),
                                this.getRcmNuevo().getClaseDocContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        super.getRcmNuevo().setNumDocContrayente(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        super.rcmNuevo.setNumDocContrayente(super.rcmNuevo.getNumDocContrayente().trim());
                        map.put("aNINuip", Long.parseLong(super.rcmNuevo.getNumDocContrayente()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                                if (ani.getANISexo() == null || !ani.getANISexo().equals(getConfigProperty("SEXO_MASCULINO"))) {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "expedir.rcm.error.sexoelcont", FacesMessage.SEVERITY_WARN);
                                }
                                if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                                    if (ani.getANISexo() == null) {
                                        ret = Boolean.FALSE;
                                    }
                                    if (ani.getPARId() == null
                                            || !ani.getPARId().equals(Integer.parseInt(getConfigProperty("PARTICULA_DE")))) {
                                        if (ani.getANIFchNacimiento() != null) {
                                            super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                            super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                            this.rcmNuevo.getSegundoApellidoDeLaContrayente();
                                            if (this.rcmNuevo.getSegundoApellidoContrayente() == null || this.rcmNuevo.getSegundoApellidoContrayente() != null
                                                    || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                                super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                            }
                                            super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                            super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                            super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                            super.rcmNuevo.setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        } else {
//                                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                                "expedir.rcm.error.sinFN", FacesMessage.SEVERITY_ERROR,
//                                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la"),
//                                                super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());
                                            super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                            super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                            this.rcmNuevo.getSegundoApellidoDeLaContrayente();
                                            if (this.rcmNuevo.getSegundoApellidoContrayente() == null || this.rcmNuevo.getSegundoApellidoContrayente() != null 
                                                    || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                                super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                            }
                                            super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                            super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                            super.rcmNuevo.setFechaNacElContrayente(ani.getANIFchNacimiento());
                                            ret = Boolean.TRUE;
                                        }//Inicio HU-86
                                        if(bloquearNombresContrayente){
                                        this.bloquearApellidoContrayente = true;
                                        }//Fin HU-86
                                    } else {
                                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                                "documentoElContrayenteTieneParticula", FacesMessage.SEVERITY_INFO,
                                                super.rcmNuevo.getClaseDocContrayente().getDescripcion(),
                                                super.rcmNuevo.getNumDocContrayente());
//                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                            "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                        super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                        //Inicio HU-86
                                        if (bloquearNombresContrayente) {
                                            this.bloquearApellidoContrayente = false;
                                        }//Fin HU-86
                                        if (this.rcmNuevo.getSegundoApellidoContrayente() == null || this.rcmNuevo.getSegundoApellidoContrayente() != null 
                                                || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                            super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                        }
                                        super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        ret = Boolean.TRUE;
                                    }
                                    if (ani.getANIFchNacimiento() != null) {
                                        super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                        super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                        if (this.rcmNuevo.getSegundoApellidoContrayente() == null || this.rcmNuevo.getSegundoApellidoContrayente() != null 
                                                || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                            super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                        }
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setFechaNacElContrayente(ani.getANIFchNacimiento());
                                    } else {

                                        super.rcmNuevo.setNumDocContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setPrimerApellidoContrayente(ani.getANIApellido1());
                                        if (this.rcmNuevo.getSegundoApellidoContrayente() == null || this.rcmNuevo.getSegundoApellidoContrayente() != null 
                                                || this.rcmNuevo.getSegundoApellidoContrayente() == ani.getANIApellido2()) {
                                            super.rcmNuevo.setSegundoApellidoContrayente(ani.getANIApellido2());
                                        }
                                        super.rcmNuevo.setPrimerNombreContrayente(ani.getANINombre1());
                                        super.rcmNuevo.setSegundoNombreContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setFechaNacElContrayente(ani.getANIFchNacimiento());
                                        ret = Boolean.TRUE;
                                    }
                                } else {
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "documentoElContrayentoEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                            super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                            super.rcmNuevo.getNumDocContrayente(),
                                            vigencia.getVIGDescr());
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                    ret = Boolean.FALSE;
                                }
                            } //HU-85 Inicio
                             else {
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoElContrayentoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                        super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                        super.rcmNuevo.getNumDocContrayente());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            } 
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoElContrayentoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocContrayente());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                            //HU-85 Fin
                        }
                    }
                } else if (getConfigProperty("TARJETA_DE_IDENTIDAD").equals(getRcmNuevo().getClaseDocContrayente().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocContrayente().matches("\\d+")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.contrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                this.rcmNuevo.getNumDocContrayente(),
                                this.getRcmNuevo().getClaseDocContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        super.getRcmNuevo().setNumDocContrayente(null);
                    } else {
                        SircTI sircTI = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("numDocIdentidad", super.rcmNuevo.getNumDocContrayente());
                            sircTI = this.sircTIFacade.find("SircTI.findByNumDocIdentidad", map);
                        } else {
                            List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(super.rcmNuevo.getNumDocContrayente());
                            if (sircTIList != null && !sircTIList.isEmpty()) {
                                if (sircTIList.size() > 1) {
                                    Object[] messageArguments = {"ExpedirRCMController.validateElContrayenteDocument", super.rcmNuevo.getNumDocContrayente()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircTI = sircTIList.get(0);
                            }
                        }
                        if (sircTI != null) {
                            if (sircTI.getFechaNacimiento() != null && DateOperations.calcularEdad(sircTI.getFechaNacimiento()) < 14) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoElContrayentoMenorDeEdad", FacesMessage.SEVERITY_ERROR,
                                        super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                        super.rcmNuevo.getNumDocContrayente());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            } else if (sircTI.getFechaNacimiento() != null) {
                                super.rcmNuevo.setPrimerApellidoContrayente(sircTI.getApellido1());
                                super.rcmNuevo.setSegundoApellidoContrayente(sircTI.getApellido2());
                                super.rcmNuevo.setPrimerNombreContrayente(sircTI.getNombre1());
                                super.rcmNuevo.setSegundoNombreContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setFechaNacElContrayente(sircTI.getFechaNacimiento());
                            } else {
//                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                        "expedir.rcm.error.sinFN", FacesMessage.SEVERITY_ERROR,
//                                        super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el"),
//                                        super.rcmNuevo.getClaseDocContrayente().getClaseDoc());
                                super.rcmNuevo.setPrimerApellidoContrayente(sircTI.getApellido1());
                                super.rcmNuevo.setSegundoApellidoContrayente(sircTI.getApellido2());
                                super.rcmNuevo.setPrimerNombreContrayente(sircTI.getNombre1());
                                super.rcmNuevo.setSegundoNombreContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setSegundoNombreContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setFechaNacElContrayente(sircTI.getFechaNacimiento());
                                ret = Boolean.TRUE;
                            }
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoElContrayentoNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    super.rcmNuevo.getClaseDocContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocContrayente());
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
     * Valida Documento de la Contrayente
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     *
     * Modificado: validar que el sexo de los contrayentes sea consistente
     * frente a los datos registrados en ANI Autor: Leonardo Herrera Rojas
     * Fecha: 23-04-2015 Modificado: Valida si la contrayente tiene o no
     * particula y permite seguir con el registro en caso de tenerla Autor:
     * Alejandra Rada Fecha: 11-11-2016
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
            if (getRcmNuevo() != null) {
                NumDocValidations n = new NumDocValidations(this.locale);

                if (getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocDeLaContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocDeLaContrayente().matches("\\d+")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.laContrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocDeLaContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                super.rcmNuevo.getNumDocDeLaContrayente(),
                                super.getRcmNuevo().getClaseDocDeLaContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        super.getRcmNuevo().setNumDocDeLaContrayente(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        super.rcmNuevo.setNumDocDeLaContrayente(super.rcmNuevo.getNumDocDeLaContrayente().trim());
                        map.put("aNINuip", Long.parseLong(super.rcmNuevo.getNumDocDeLaContrayente()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoContrayente.containsKey(ani.getVIGId())) {
                                if (ani.getANISexo() == null || !ani.getANISexo().equals(getConfigProperty("SEXO_FEMENINO"))) {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                            "expedir.rcm.error.sexolacont", FacesMessage.SEVERITY_WARN);
                                }

                                if (ani.getPARId() == null
                                        || !ani.getPARId().equals(Integer.parseInt(getConfigProperty("PARTICULA_DE")))) {
                                    if (ani.getANIFchNacimiento() != null) {
                                        super.rcmNuevo.setNumDocDeLaContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        if (this.rcmNuevo.getSegundoApellidoDeLaContrayente() == null || this.rcmNuevo.getSegundoApellidoDeLaContrayente() != null
                                                || this.rcmNuevo.getSegundoApellidoDeLaContrayente() == ani.getANIApellido2()) {
                                            super.rcmNuevo.setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        }
                                        super.rcmNuevo.setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        super.rcmNuevo.setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                    } else {
//                                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                                "expedir.rcm.error.sinFN", FacesMessage.SEVERITY_ERROR,
//                                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la"),
//                                                super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());
                                        super.rcmNuevo.setNumDocDeLaContrayente(String.valueOf(ani.getANINuip()));
                                        super.rcmNuevo.setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                        if (this.rcmNuevo.getSegundoApellidoDeLaContrayente() == null || this.rcmNuevo.getSegundoApellidoDeLaContrayente() != null 
                                                || this.rcmNuevo.getSegundoApellidoDeLaContrayente() == ani.getANIApellido2()) {
                                            super.rcmNuevo.setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                        }
                                        super.rcmNuevo.setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                        super.rcmNuevo.setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                        super.rcmNuevo.setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                        ret = Boolean.TRUE;
                                    }//Inicio HU-86
                                    if (bloquearNombresLaContrayente) {
                                        this.bloquearApellidoLaContrayente = true;
                                    }//Fin HU-86
                                } else {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                            "documentoLaContrayenteTieneParticula", FacesMessage.SEVERITY_INFO,
                                            super.rcmNuevo.getClaseDocDeLaContrayente().getDescripcion(),
                                            super.rcmNuevo.getNumDocDeLaContrayente());
//                                    super.rcmNuevo.setNumDocDeLaContrayente(String.valueOf(ani.getANINuip()));
//                                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
//                                            "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                    super.rcmNuevo.setNumDocDeLaContrayente(String.valueOf(ani.getANINuip()));
                                    super.rcmNuevo.setPrimerApellidoDeLaContrayente(ani.getANIApellido1());
                                    //Inicio HU-86
                                    if (bloquearNombresLaContrayente) {
                                        this.bloquearApellidoLaContrayente = false;
                                    }//Fin HU-86
                                    if (this.rcmNuevo.getSegundoApellidoDeLaContrayente() == null || this.rcmNuevo.getSegundoApellidoDeLaContrayente() != null
                                            || this.rcmNuevo.getSegundoApellidoDeLaContrayente() == ani.getANIApellido2()) {
                                        super.rcmNuevo.setSegundoApellidoDeLaContrayente(ani.getANIApellido2());
                                    }
                                    super.rcmNuevo.setPrimerNombreDeLaContrayente(ani.getANINombre1());
                                    super.rcmNuevo.setSegundoNombreDeLaContrayente(ani.getANINombre2());
                                    super.rcmNuevo.setFechaNacLaContrayente(ani.getANIFchNacimiento());
                                    ret = Boolean.TRUE;
                                }

                            } else {
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoLaContrayenteEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                        super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                                        super.rcmNuevo.getNumDocDeLaContrayente(),
                                        vigencia.getVIGDescr());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            }
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoLaContrayenteNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocDeLaContrayente());
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                            ret = Boolean.FALSE;
                        }
                    }
                } else if (getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocDeLaContrayente() == null) {
                    } else if (!super.rcmNuevo.getNumDocDeLaContrayente().matches("\\d+")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.laContrayente.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().trim(), super.rcmNuevo.getNumDocDeLaContrayente())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                super.rcmNuevo.getNumDocDeLaContrayente(),
                                super.getRcmNuevo().getClaseDocDeLaContrayente().getDescripcion());
                        ret = Boolean.FALSE;
                        super.getRcmNuevo().setNumDocDeLaContrayente(null);
                    } else {
                        SircTI sircTI = null;
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("numDocIdentidad", super.rcmNuevo.getNumDocDeLaContrayente());
                            sircTI = this.sircTIFacade.find("SircTI.findByNumDocIdentidad", map);
                        } else {
                            List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(rcmNuevo.getNumDocDeLaContrayente());
                            if (sircTIList != null && !sircTIList.isEmpty()) {
                                if (sircTIList.size() > 1) {
                                    Object[] messageArguments = {"ExpedirRCMController.validateLaContrayenteDocument", rcmNuevo.getNumDocDeLaContrayente()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircTI = sircTIList.get(0);
                            }
                        }
                        if (sircTI != null) {
                            if (sircTI.getFechaNacimiento() != null && DateOperations.calcularEdad(sircTI.getFechaNacimiento()) < 14) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoLaContrayentoMenorDeEdad", FacesMessage.SEVERITY_ERROR,
                                        super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                                        super.rcmNuevo.getNumDocDeLaContrayente());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            } else if (sircTI.getFechaNacimiento() != null) {
                                super.rcmNuevo.setPrimerApellidoDeLaContrayente(sircTI.getApellido1());
                                super.rcmNuevo.setSegundoApellidoDeLaContrayente(sircTI.getApellido2());
                                super.rcmNuevo.setPrimerNombreDeLaContrayente(sircTI.getNombre1());
                                super.rcmNuevo.setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setFechaNacLaContrayente(sircTI.getFechaNacimiento());
                            } else {
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "expedir.rcm.error.sinFN", FacesMessage.SEVERITY_ERROR,
                                        super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la"),
                                        super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc());
                                super.rcmNuevo.setPrimerApellidoDeLaContrayente(sircTI.getApellido1());
                                super.rcmNuevo.setSegundoApellidoDeLaContrayente(sircTI.getApellido2());
                                super.rcmNuevo.setPrimerNombreDeLaContrayente(sircTI.getNombre1());
                                super.rcmNuevo.setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setSegundoNombreDeLaContrayente(sircTI.getNombre2());
                                super.rcmNuevo.setFechaNacLaContrayente(sircTI.getFechaNacimiento());
                                ret = Boolean.TRUE;
                            }
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoLaContrayenteNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    super.rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(),
                                    super.rcmNuevo.getNumDocDeLaContrayente());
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
     * Valida el denunciante
     *
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateElDenunciante() {
        Boolean ret = Boolean.TRUE;
        try {
            NumDocValidations n = new NumDocValidations(this.locale);

            if (getConfigProperty("TIPO_DECLARANTE_NATURAL").equals(super.rcmNuevo.getTipoDeclarante())) {
                if (getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(getRcmNuevo().getClaseDocDeclarante().getClaseDoc())) {
                    if (super.rcmNuevo.getNumDocDeclarante() != null && !super.rcmNuevo.getNumDocDeclarante().matches("\\d+")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                "expedir.rcm.numeroDoc.declarante.numerico", FacesMessage.SEVERITY_ERROR);
                        ret = Boolean.FALSE;
                    } else if (!n.validarNumDocClase(super.rcmNuevo.getClaseDocDeclarante().getClaseDoc(), super.rcmNuevo.getNumDocDeclarante())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "error.validar.numdoc.digitos", FacesMessage.SEVERITY_ERROR,
                                super.rcmNuevo.getNumDocDeclarante(),
                                super.getRcmNuevo().getClaseDocDeclarante().getDescripcion());
                        ret = Boolean.FALSE;
                        super.getRcmNuevo().setNumDocDeclarante(null);
                    } else {
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("aNINuip", Long.parseLong(super.rcmNuevo.getNumDocDeclarante()));
                        Ani ani = this.aniFacade.find("Ani.findByANINuip", map);
                        if (ani != null) {
                            if (estadosValidosDocumentoDenunciante.containsKey(ani.getVIGId())) {
                                super.rcmNuevo.setNumDocDeclarante(String.valueOf(ani.getANINuip()));
                                super.rcmNuevo.setPrimerApellidoDenunciante(ani.getANIApellido1());
                                if (ani.getPARId() != null) {
                                    if (ani.getPARId() != 0) {
                                        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                                        Particula p = daoPart.find("Particula.findByPARId",
                                                new String[]{"pARId"},
                                                ani.getPARId());
                                        super.rcmNuevo.setSegundoApellidoDenunciante(p.getPARDescr() + " " + ani.getANIApellido2());
                                    } else {
                                        super.rcmNuevo.setSegundoApellidoDenunciante(ani.getANIApellido2());
                                    }   
                                } else {
                                    super.rcmNuevo.setSegundoApellidoDenunciante(ani.getANIApellido2());
                                }
                                super.rcmNuevo.setPrimerNombreDenunciante(ani.getANINombre1());
                                super.rcmNuevo.setSegundoNombreDenunciante(ani.getANINombre2());
                                super.rcmNuevo.setSegundoNombreDenunciante(ani.getANINombre2());
                            } else {
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "documentoDenuncianteEstadoInvalido", FacesMessage.SEVERITY_ERROR,
                                        super.rcmNuevo.getClaseDocDeclarante().getClaseDoc(),
                                        super.rcmNuevo.getNumDocDeclarante(),
                                        vigencia.getVIGDescr());
                                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                        "verifiqueClaseYNumeroDocumento", FacesMessage.SEVERITY_INFO);
                                ret = Boolean.FALSE;
                            }
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                                    "documentoDenuncianteNoEncontrado", FacesMessage.SEVERITY_ERROR,
                                    super.rcmNuevo.getClaseDocDeclarante().getClaseDoc(),
                                    super.rcmNuevo.getNumDocDeclarante());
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
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * 2017-11-09<br>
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
                    LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - SircRCNNuip - Inicia.", super.getUserLogin());
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, target.getFechaInscripcion());
                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        if (sircRCNNuipList.size() > 1) {
                            Object[] messageArguments = {"ExpedirRCMController.findHijo", serial + " " + target.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        sircRCNNuip = sircRCNNuipList.get(0);
                    }
                    LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - SircRCNuip - Finaliza.", super.getUserLogin());
                }
                if (sircRCNNuip != null) {
                    if (sircRCNNuip.getClaseDoc() != null && !sircRCNNuip.getClaseDoc().isEmpty()) {
                        ClaseDoc c = this.claseDocFacade.find(sircRCNNuip.getClaseDoc());

                        if (c == null) {
                            c = this.claseDocFacade.find(getConfigProperty("OTRO"));
                        }

                        target.setClaseDocIdentidadInscrito(c);
                    } else {
                        target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(getConfigProperty("SIN_INFORMACION")));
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
                        LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - SircRCNNip - Inicia.", super.getUserLogin());
                        List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, target.getFechaInscripcion());
                        if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                            if (sircRCNNipList.size() > 1) {
                                Object[] messageArguments = {"ExpedirRCMController.findHijo", serial + " " + target.getFechaInscripcion()};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            sircRCNNip = sircRCNNipList.get(0);
                        }
                        LOG.log(Level.INFO, "ExpedirRCm - {0} - Agregar Hijo Legitimimo - SircRCNNip - Finaliza.", super.getUserLogin());
                    }

                    if (sircRCNNip != null) {
                        if (sircRCNNip.getClaseDoc() != null && !sircRCNNip.getClaseDoc().isEmpty()) {
                            ClaseDoc c = this.claseDocFacade.find(sircRCNNip.getClaseDoc());

                            if (c == null) {
                                c = this.claseDocFacade.find(getConfigProperty("OTRO"));
                            }

                            target.setClaseDocIdentidadInscrito(c);
                        } else {
                            target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(getConfigProperty("SIN_INFORMACION")));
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
                                    c = this.claseDocFacade.find(getConfigProperty("OTRO"));
                                }

                                target.setClaseDocIdentidadInscrito(c);
                            } else {
                                target.setClaseDocIdentidadInscrito(this.claseDocFacade.find(getConfigProperty("SIN_INFORMACION")));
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
     * Muestra la vista previa.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return retorna impresionVistaPrevia.
     */
     
    public String createVistaPrevia() {
        //
        if (rcmNuevo == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion.rcx",
                    FacesMessage.SEVERITY_ERROR, rb.getString("impresion.error.impresion.sindatos"));
        } else {                     
            super.setObjectInSession("impresionBorradorTipoRC", Rcm.class.getSimpleName().toUpperCase());
            super.setObjectInSession("impresionBorradorRC", rcmNuevo.getIdRCM());
        }

        return "impresionVistaPrevia";
    }
    
    public String createBorrador() {
        //
        LOG.log(Level.INFO, "ExpedirRCM - {0} - ImpresionBorrador - Inicia redirecci\u00f3n.", super.getUserLogin());
        
        if (rcmNuevo == null) {
            Locale currentLocale;

            if (super.getFromSession("language") != null && !super.getFromSession("language").toString().isEmpty()) {
                currentLocale = new Locale(super.getFromSession("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }

            ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion.rcx",
                    FacesMessage.SEVERITY_ERROR, mensajes.getString("impresion.error.impresion.sindatos"));
        } else {
            super.setObjectInSession("impresionBorradorTipoRC", Rcm.class.getSimpleName().toUpperCase());
            super.setObjectInSession("impresionBorradorRC", rcmNuevo.getIdRCM());
        }
        
        LOG.log(Level.INFO, "ExpedirRCM - {0} - ImpresionBorrador - Finaliza redirecci\u00f3n.", super.getUserLogin());

        return "impresionBorradorER";
    }

    /**
     * Regla de navegación que reinicia el caso de uso
     *
     * @return Ruta a navegar
     */
    public String resetPage() {
        String ret = "expedirRCM.jsf";
        Map parameters = super.getRequestParameterMap();
        if (parameters != null) {
            if (parameters.containsKey("modulo") && parameters.containsKey("item")) {
                ret = ret + "?modulo=" + parameters.get("modulo") + "&item=" + parameters.get("item");
            }
        }
        return ret;
    }

    /**
     * Guarda el reemplazo serial de registro civil de matrimonio
     *
     * <p>Modificado:</p>
     * <p>Incluir en el nuevo registro la descripción del documento
     * antecedente.</p>
     * <p>Autor: Leonardo Herrera Rojas</p>
     * <p>Fecha: 22-04-2015</p>
     *
     * <p>Modificado:</p>
     * <p>incluir en el nuevo registro la descripción del declarante
     * cuando el tipo de declarante es jurídico</p>
     * <p>Autor: Leonardo Herrera Rojas</p>
     * <p>Fecha: 22-04-2015</p>
     * 
     * <p>Modificacion</p>
     * <p>Se corrige la redirección al libro de varios</p>
     * <p>Jose Polo - 30/10/2018</p>
     * 
     * @return null para que la navegación continúe en la misma página
     * 
     */
//    public String saveOk1() {
//   this.guardar = Boolean.TRUE;
//    return  null;
//    }
    /**
     * 
     * <p> Modificación </p>
     * <ul>
     * <li>HU-85 Se retira validación booleana  redireccionLibrosVarios,
     * porque se encargara la pestaña libro de varios.</li> 
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return String valor de validación.
     */
    public String saveOk() {
        
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Inicia.", super.getUserLogin());
        try {
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;

//            ok = this.validateElContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
//            ok = this.validateLaContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Validaciones - Inicia.", super.getUserLogin());
            ok = this.validateAllChild() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Validaciones - 2.", super.getUserLogin());
            ok = this.validateElDenunciante() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Validaciones - 3.", super.getUserLogin());
            ok = this.validateFechaCapitulaciones() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Validaciones - 4.", super.getUserLogin());
            ok = this.validateFechaCelebracion() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Validaciones - Finaliza.", super.getUserLogin());

            if (!ok) {
                return null;
            }
            
            //validar si la declarante es denunciante
            if (rcmNuevo.getTipoDeclarante().equals(getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(rcmNuevo.getClaseDocDeclarante().getClaseDoc()) && rcmNuevo.getNumDocDeLaContrayente().equals(rcmNuevo.getNumDocDeclarante())) {
                   rcmNuevo.setSegundoApellidoDenunciante(rcmNuevo.getSegundoApellidoDeLaContrayente());
                }
            }

 			//HU-85 Se lleva validación de capitulaciones al handleFlow para validar antes de paso de pestaña
            /*if (this.rcmNuevo.getEntidadCapitulaciones() == null
                    && ((this.rcmNuevo.getNumEscritura() != null && !this.rcmNuevo.getNumEscritura().trim().isEmpty())
                    || (this.rcmNuevo.getNumNotaria() != null && !this.rcmNuevo.getNumNotaria().trim().isEmpty())
                    || this.rcmNuevo.getFechaOtorgamientoEscritura() != null)) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "expedir.rcm.error.capitulacion", FacesMessage.SEVERITY_FATAL);

                return null;
            }*/

            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.getRcmNuevo().setCodOficinaRCM(oficina);

            JpaGenericController<TipoEventoRCx> tipoEventoRCxFacade = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoInscripcionSerial = tipoEventoRCxFacade.find(getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
            Map<String, Object> map = new HashMap<String, Object>();
            this.getRcmNuevo().setTipoEventoRCx(tipoEventoInscripcionSerial);
            this.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            Estados estadoGrabado = estadosFacade.find(getConfigProperty("ESTADO_GRABADO"));
            this.getRcmNuevo().setEstadoProceso(estadoGrabado);
            this.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            if (!this.descripcionAntecedente.equals("")) {
                if (notasNuevasList == null) {
                    notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = new Notas();
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                newNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
                newNota.setTieneFirma(true);
                notasNuevasList.add(newNota);
            }

            if (this.descripcionDeclarante != null) {
                if (!this.descripcionDeclarante.equals("")
                        && this.getRcmNuevo().getTipoDeclarante().equals(getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    if (notasNuevasList == null) {
                        notasNuevasList = new ArrayList<Notas>();
                    }
                    Notas newNota = new Notas();
                    newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                    newNota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                    newNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
                    newNota.setTieneFirma(true);
                    notasNuevasList.add(newNota);
                }
            }
            //HU-85 Inicio
             //Boolean redireccionLibrosVarios = Boolean.FALSE;
            //HU-85 Fin
            if (this.notasNuevasList != null) {
                ArrayList<Notas> notasAEliminar = new ArrayList<>();
                for (Notas n : notasNuevasList){
                    n.setFechaDeRegistro(null);
                      //HU-85 Inicio
                     /*if (n.getCodNota() == LIBRO_VARIOS) {
                     redireccionLibrosVarios = Boolean.TRUE;
                      }*/
                     //HU-85 Fin
                    if(n.getDescripcionUsuario() == null 
                            || n.getDescripcionUsuario().isEmpty()){
                        notasAEliminar.add(n);
                    }    
                }
                notasNuevasList.removeAll(notasAEliminar);
            }

            this.getRcmNuevo().setNotas(NotaParser.notaToString(this.notasNuevasList));
            this.getRcmNuevo().setNotasIRG(NotaParser.notaToStringIRG(this.notasNuevasList));
            this.getRcmNuevo().setFechaInscripcion(new Date());
            this.getRcmNuevo().setIpUsuario(super.getIpClient());
            this.rcmNuevo.setFechaInscripcion(super.getToday());
            this.rcmNuevo.setInconsistenciaNombresDenunciante(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresElContrayente(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresLaContrayente(Boolean.FALSE);
            rcmJpaFacade.create(super.rcmNuevo);

            if (iniciarLibroVarios(super.rcmNuevo)) {
                return null;
            }
            RequestContext c = RequestContext.getCurrentInstance();
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "grabadoSatisfactorioExpedicion", FacesMessage.SEVERITY_INFO);
            c.execute("goToTop();");
            super.saveOk = Boolean.TRUE;
            super.continuarGrabarImprimir = Boolean.TRUE;
            this.guardar = Boolean.TRUE;
            //HU-85 Inicio
            //Se retira la redirección al libroVariosEmision.xhtml cuando
            //estaba en true redireccionLibrosVarios
            //HU-85 Fin
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Grabaci\u00f3n - Fin.", super.getUserLogin());
        return null;
    }

    public String save() {
        try {
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;

            ok = this.validateElContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateLaContrayenteDocument() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateAllChild() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateElDenunciante() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateFechaCapitulaciones() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = this.validateFechaCelebracion() && ok ? Boolean.TRUE : Boolean.FALSE;

            if (!ok) {
                return null;
            }

            if (this.rcmNuevo.getEntidadCapitulaciones() == null
                    && ((this.rcmNuevo.getNumEscritura() != null && !this.rcmNuevo.getNumEscritura().trim().isEmpty())
                    || (this.rcmNuevo.getNumNotaria() != null && !this.rcmNuevo.getNumNotaria().trim().isEmpty())
                    || this.rcmNuevo.getFechaOtorgamientoEscritura() != null)) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "expedir.rcm.error.capitulacion", FacesMessage.SEVERITY_FATAL);

                return null;
            }

            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.getRcmNuevo().setCodOficinaRCM(oficina);

            JpaGenericController<TipoEventoRCx> tipoEventoRCxFacade = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoInscripcionSerial = tipoEventoRCxFacade.find(getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
            Map<String, Object> map = new HashMap<String, Object>();
            this.getRcmNuevo().setTipoEventoRCx(tipoEventoInscripcionSerial);
            this.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            Estados estadoGrabado = estadosFacade.find(getConfigProperty("ESTADO_GRABADO"));
            this.getRcmNuevo().setEstadoProceso(estadoGrabado);
            this.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            if (!this.descripcionAntecedente.equals("")) {
                if (notasNuevasList == null) {
                    notasNuevasList = new ArrayList<Notas>();
                }
                Notas newNota = new Notas();
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                newNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
                newNota.setTieneFirma(true);
                notasNuevasList.add(newNota);
            }

            if (this.descripcionDeclarante != null) {
                if (!this.descripcionDeclarante.equals("")
                        && this.getRcmNuevo().getTipoDeclarante().equals(getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    if (notasNuevasList == null) {
                        notasNuevasList = new ArrayList<Notas>();
                    }
                    Notas newNota = new Notas();
                    newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                    newNota.setCodNota(Integer.parseInt(getConfigProperty("OTRO_COMENTARIO")));
                    newNota.setDescripcionUsuario(this.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
                    newNota.setTieneFirma(true);
                    notasNuevasList.add(newNota);
                }
            }

            if (this.notasNuevasList != null) {
                for (Notas n : this.notasNuevasList) {
                    n.setFechaDeRegistro(null);
                }
            }

            this.getRcmNuevo().setNotas(NotaParser.notaToString(this.notasNuevasList));
            this.getRcmNuevo().setNotasIRG(NotaParser.notaToStringIRG(this.notasNuevasList));
            this.getRcmNuevo().setFechaInscripcion(new Date());
            this.getRcmNuevo().setIpUsuario(super.getIpClient());
            this.rcmNuevo.setFechaInscripcion(super.getToday());
            this.rcmNuevo.setInconsistenciaNombresDenunciante(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresElContrayente(Boolean.FALSE);
            this.rcmNuevo.setIncosistenciaNombresLaContrayente(Boolean.FALSE);
            rcmJpaFacade.create(super.rcmNuevo);

            if (iniciarLibroVarios(super.rcmNuevo)) {
                return null;
            }
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "grabadoSatisfactorioExpedicion", FacesMessage.SEVERITY_INFO);
            super.saveOk = Boolean.TRUE;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return null;
    }
    //

    /**
     * Valida los campos en RCM
     * <p>Autor: Alejandra Rada- - 2016/11/10.</p>
     * <p> Modificación</p>
     * <ul>
     * <li>HU-85 Se extrae validación  de las capitulaciones al método handleFlow.</li> 
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return String valor de validación.
     */
    public String continuar() {

        try {
//               
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;

            this.rcmNuevo.setEntidadQueAcredita(this.entidadAcredita != null
                    ? this.entidadAcredita.getCodOficina() : "");

            ok = this.validateElContrayenteDocument() && ok ? Boolean.TRUE : Boolean.TRUE;
            ok = this.validateLaContrayenteDocument() && ok ? Boolean.TRUE : Boolean.TRUE;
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

            //HU-85 Inicio
            //Se traslada   validación  de  capitulaciones de validacion al handleFlow
            //para que la se muestre el mensaje antes de avanzar a pestaña siguiente.
            //HU-85 Fin

            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.getRcmNuevo().setCodOficinaRCM(oficina);
            JpaGenericController<TipoEventoRCx> tipoEventoRCxFacade = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            TipoEventoRCx tipoEventoInscripcionSerial = tipoEventoRCxFacade.find(getConfigProperty("TIPO_EVENTO_INSCRIPCION"));
            Map<String, Object> map = new HashMap<String, Object>();
            this.getRcmNuevo().setTipoEventoRCx(tipoEventoInscripcionSerial);
            this.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            Estados estadoGrabado = estadosFacade.find(getConfigProperty("ESTADO_GRABADO"));
            this.getRcmNuevo().setEstadoProceso(estadoGrabado);
            this.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            if (!this.descripcionAntecedente.equals("")) {
                if (notasNuevasList == null) {
                    notasNuevasList = new ArrayList<Notas>();
                }
            }

            if (this.descripcionDeclarante != null) {
                if (!this.descripcionDeclarante.equals("")
                        && this.getRcmNuevo().getTipoDeclarante().equals(getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                    if (notasNuevasList == null) {
                        notasNuevasList = new ArrayList<Notas>();
                    }

                }
            }

            if (this.notasNuevasList != null) {
                ArrayList<Notas> notasAEliminar = new ArrayList<>();
                for (Notas n : notasNuevasList){
                    n.setFechaDeRegistro(null);
                    if(n.getDescripcionUsuario() == null 
                            || n.getDescripcionUsuario().isEmpty()){
                        notasAEliminar.add(n);
                    }    
                }
                notasNuevasList.removeAll(notasAEliminar);
            }
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Inicia.", super.getUserLogin());
            generarReporteRCM(false);
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Finaliza.", super.getUserLogin());
            super.saveOk = Boolean.TRUE;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return null;
    }

    /**
     * Genera el reporte en la expedición de RCM
     * <p>Autor: Alejandra Rada - 2016/10/15.</p>
     * <p>Modificación </p>
     * <ul>
     * <li>HU-85 Se cambia valor de retorno para reutilizar los parámetros utilizados en Jasper para ver borrador 
     * e imprimir borrador, porque son plantillas diferentes. Además, se controla las notas para las diferentes plantillas.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param descargar si es para ver borrador falso y para imprimir true.
     * @return parametos utizados jasper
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
        parameters.put("annoInscripcion", DateOperations.getFechaFormateada(new Date(), "yyyy"));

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

        parameters.put("mpioCap", (mpio != null) ? mpio.getDescripcion() : "");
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
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Revisi\u00f3n Oficina - Inicia.", super.getUserLogin());
            for (Oficina ofic : this.getOficinasMatrimonioList()) {
                if (ofic.getCodOficina().equals(entidadQueAcredita)) {
                    if (ofic.getCodOficina().equals(entidadQueAcredita)) {
                        parameters.put("entidadQueAcredita", ofic.getDescripcion());
                        break;
                    }
                }
            }
            LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Revisi\u00f3n Oficina - Finaliza.", super.getUserLogin());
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

        parameters.put("funcionarioQueAutoriza", rcmNuevo.getFuncionarioQueAutoriza());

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
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Hijos legitimos - Inicia.", super.getUserLogin());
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
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Hijos legitimos - 1.", super.getUserLogin());
        String otroserial = "";
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo s : this.getRcmNuevo().getHijosLegitimos()) {
                otroserial += (s.getSerial() + "\n");
            }
        }
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Hijos legitimos - 2.", super.getUserLogin());
        String otroid = "";
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo i : this.getRcmNuevo().getHijosLegitimos()) {
                otroid += ("No. " + i.getNumeroDocIdentidadInscrito() + "\n");
            }
        }
        
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Hijos legitimos - Finaliza.", super.getUserLogin());
        
        parameters.put("otroSerial", otroserial);
        parameters.put("otrosHijos", otroshijos);
        parameters.put("otroId", otroid);
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String stringDate = sdf.format(date);
        String otrasNotas = "";
        if (this.notasNuevasList != null) {
            for (Notas n : this.notasNuevasList) {
                if (null != n.getCodNota()) {
                    switch (n.getCodNota()) {
                        case 18:
                            otrasNotas += getConfigProperty("NOTA_CAPITULACIONES_MATRIMONIALES") + ": " + n.getDescripcionUsuario() + ";";
                            break;
                        case 29:
                            otrasNotas += getConfigProperty("NOTA_FIRMA_A_RUEGO") + ": " + n.getDescripcionUsuario() + ";";
                            break;
                        case 232:
                            otrasNotas += getConfigProperty("NOTA_LIBRO_DE_VARIOS") + ": ";
                            break;
                        case 34:
                            otrasNotas += " " + n.getDescripcionUsuario() + ";";
                            break;
                        case 74:
                            otrasNotas += getConfigProperty("NOTA_SERIAL_REEMPLAZA_A") + ": " + n.getDescripcionUsuario() + ";";
                            break;
                        default:
                            break;
                    }
                }
            }
            if (!descargar) {
                if (!this.descripcionAntecedente.equals("") && this.descripcionAntecedente != null) {
                    otrasNotas += " " + rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente() + " " + "-" + " " + this.descripcionAntecedente + ";";
                }

                if (this.descripcionDeclarante != null && !this.descripcionDeclarante.equals("")) {
                    otrasNotas += " " + rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " " + "-" + " " + this.descripcionDeclarante + ";";
                }
            }
            if(!otrasNotas.isEmpty()){
                otrasNotas += stringDate;
            }
            //HU-85 Inicio
            if (descargar) {
                parameters.put("NOTAS_STRING", otrasNotas.toUpperCase() != null ? otrasNotas.toUpperCase() : "");
                setSizeNota(otrasNotas.length());
             } //HU-85 Fin
            else {
                parameters.put("otrasNotas", otrasNotas.toUpperCase() != null ? otrasNotas.toUpperCase() : "");
                setSizeNota(otrasNotas.length());
            }
            LOG.log(Level.INFO, "ExpedirRCM - NOTAS: {0} ", otrasNotas);
            LOG.log(Level.INFO, "ExpedirRCM - Notas length: {0} ", otrasNotas.length());
        }

        parameters.put("notas", rcmNuevo.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcmNuevo.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcmNuevo.getNotas()).size()));
        parameters.put("fechaInscripcionINV", "");
        parameters.put("fechaCelebracionMatrimonioINV", "");
        parameters.put("fechaOtorgamientoEscrituraINV", "");

        //HU-85 Inicio
        if(descargar){
            return parameters; 
        }
        //HU-85 Fin
        File folder = new File(requestContextPath, "preview");
        
        String outPathPdf = folder.getAbsolutePath();

        //Creando ruta para los pdf de previsualizacion
        if (folder.exists() == false) {
            folder.mkdir();
        }

        String reportName = "VistaPreviaRCM.jasper";
        String outNameFile = "VistaPreviaRCM" + String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000));
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Generar - Inicia.", super.getUserLogin());
        GenericPrinterManger.generatePDF(parameters, requestContextPath, outPathPdf, reportName, outNameFile, false);
        LOG.log(Level.INFO, "ExpedirRCm - {0} - Generaci\u00f3n Borrador - Generar - Fin.", super.getUserLogin());
        this.linkReportePDF = "rpt/preview/".concat(outNameFile).concat(".pdf");
        return null;
    }
    
    /**
     * Convierte en TRUE la función y permite seguir con la funcionalidad
     *
     * @author Alejandra Rada- 10/11/2016
     * @return
     */
    public String continuarGrabar() {
        super.continuarGrabar = Boolean.TRUE;
        return null;
    }

    /**
     * Valida la cantidad de caracteres permitido en el espacio de notas
     * <p> Modificación </p>
     * <ul>
     * <li>HU-85 Se ajusta validación y se extrae generación de mensaje al handleFlow.</li> 
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>    
     * 
     * @return boolean valor de la validación.
     */
    public boolean validarContinuarGrabacion() {
        //HU-85 Inicio
        boolean continuaGrabacion = true;
        if (!NotasUtilities.isLogitudPermitidaNota("rcm", getSizeNota())) {
            continuaGrabacion = false;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "comunes.exceso.notas", FacesMessage.SEVERITY_ERROR,
                    NotasUtilities.numCaracteresExcedente("rcm", getSizeNota()));
        }
        return  continuaGrabacion;
        //HU-85 Fin
    }

    /**
     * Modificar el estado del registro a PD e iniciar el proceso de 
     * expedición del libro de varios
     * 
     * <p>Modificaciones:</p>
     * <ul>
     * <li>Se corrige la obtencion de los parametros modulo e item. Jose Polo - 30/10/2018</li>
     * <li>Se llama al método enviarAuditoria al momento de realizar la actualización del estado. Stiven Cubides - 2019-10-20</li>
     * </ul>
     * 
     * Leonardo Herrera Rojas  -  04-20-2016
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se retira redirección  al libro de varios, se reemplaza implementación 
     * de cambio de estado, auditoria a método reutilizable y se cambia de método acceso.</li> 
     * </ul>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param registro a validar.
     * @return Boolean resultado de validación.
     */
    public Boolean iniciarLibroVarios(Rcm registro) {
        Boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas = new ArrayList<>(NotaParser.stringToNotas(registro.getNotas()));

        //Quitar la nota de libro de varios
        for (Notas nota : listadoNotas) {
            if (nota.getCodNota() == Integer.parseInt(getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                generarLibro = true;
                break;
            }
        }

        if (!generarLibro) {
            return false;
        }
        //HU-85 Inicio
        //cambiar el estado del registro
         actualizarRegistro(estadosFacade.find(ESTADO_PENDIENTE));
        //HU-85 Fin
          return true;
         
    }

    /**
     * Valida hijos legitimados
     * <p>Modificación</p>
     * <ul>
     * <li>HU-85 Se cambia metodo  de acceso.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return Boolean Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public Boolean validateAllChild() {
        Boolean ret = Boolean.TRUE;
        if (this.getRcmNuevo().getHijosLegitimos() != null) {
            for (HijoLegitimo iterator : this.getRcmNuevo().getHijosLegitimos()) {
                ret = this.findHijo(iterator) && ret ? Boolean.TRUE : Boolean.FALSE;
            }
        }
        return ret;
    }

    /**
     * Valida fecha de Celebración
     *
     * @return Booleano Verdadero si la validación es correcta y falso en caso
     * contrario
     */
    public  Boolean validateFechaCelebracion() {
        Boolean ret = Boolean.TRUE;
        super.rcmNuevo.setFechaInscripcion(super.getToday());
        if (super.rcmNuevo.getFechaCelebracionMatrimonio().after(super.rcmNuevo.getFechaInscripcion())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "fechaCelebracionMayorFechaInscripcion", FacesMessage.SEVERITY_ERROR);
            ret = Boolean.FALSE;
        }
        return ret;
    }

    /**
     * Se encarga de limpiar datos de pestañas hasta el borrador
     * cuando se cambia alguno de los contrayentes validados inicialmente.
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * <p>Modificación</p>
     * <ul>
     * <li>HU-86 Se agrega bandera para controlar este método desde edición de seriales,
     *  no permitirá limpiar campos.</li>
     * </ul>
     * <p>Author: Carlos Tafur - Nitolo - 2023/12/12.<p>
     */
    private void limpiarCampos(){
        //Volverá a validar los documentos de los contrayentes en SIRC.
        continuarPestanaDatosMatrimonio = false;
        if (!estaEdicionSeriales) {
            notasNuevasList = new ArrayList<>();
            listadoNotasDTO = new ArrayList<>();
            oficinasMatrimonioList = new ArrayList<>();
            rcmNuevo.setPaisCelebracion(null);
            rcmNuevo.setDeptoCelebracion(null);
            rcmNuevo.setMpioCelebracion(null);
            rcmNuevo.setFechaCelebracionMatrimonio(null);
            rcmNuevo.setClaseMatrimonio(null);
            rcmNuevo.setTipoDocAntecedente(null);
            rcmNuevo.setNumeDocAntecedente(null);
            rcmNuevo.setClaseEntidadQueAcreditaMatrimonio(null);
            rcmNuevo.setOtra(null);
            rcmNuevo.setTipoDeclarante(null);
            rcmNuevo.setTipoDeclaranteJuridico(null);
            rcmNuevo.setClaseDocDeclarante(null);
            rcmNuevo.setEntidadCapitulaciones(null);
            rcmNuevo.setNumNotaria(null);
            rcmNuevo.setNumEscritura(null);
            rcmNuevo.setFechaOtorgamientoEscritura(null);
            rcmNuevo.setHijosLegitimos(null);
            descripcionDeclarante = null;
            descripcionAntecedente = null;
            this.rcmNuevo.setClaseDocDeclarante(null);
            this.rcmNuevo.setNumDocDeclarante(null);
            resetDeclaranteNatural();
         }
    }
    
    /**
     * Se encarga de realizar validaciones según la pestaña para habilitar
     * actual y procesos que deberá ejecutar en cada una y realizar su actualización.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param event  recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */ 
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        this.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("oficinaRegistro")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("datosContrayentes")) {
            numeroActual = 2;
        } else if (pestaniaProxima.equals("datosMatrimonio")) {
            numeroActual = 3;
        } else if (pestaniaProxima.equals("datosDeclarante")) {
            numeroActual = 4;
        } else if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
            numeroActual = 5;
        } else if (pestaniaProxima.equals("hijosLegitimados")) {
            numeroActual = 6;
        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 7;
        } else if (pestaniaProxima.equals("borrador")) {       
            numeroActual = 8;
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ExpedirRCM - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "datosContrayentes":
                if ("datosMatrimonio".equals(pestaniaProxima) && !continuarPestanaDatosMatrimonio) {
                    
                    this.setRequeridosCamposLaContrayente(false);
                    this.setRequeridosCamposContrayente(false);
                    if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        if ((rcmNuevo.getPrimerApellidoDeLaContrayente() == null || rcmNuevo.getSegundoApellidoDeLaContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreDeLaContrayente() == null || rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty())
                                || (rcmNuevo.getNumDocDeLaContrayente() == null || rcmNuevo.getNumDocDeLaContrayente().isEmpty())) {
                            this.setRequeridosCamposNumLaContrayente(true);
                            this.setRequeridosCamposLaContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosLaContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 2;
                        }
                    }else{
                        if ((rcmNuevo.getPrimerApellidoDeLaContrayente() == null || rcmNuevo.getSegundoApellidoDeLaContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreDeLaContrayente() == null || rcmNuevo.getPrimerNombreDeLaContrayente().isEmpty())) {
                            this.setRequeridosCamposNumLaContrayente(false);
                            this.setRequeridosCamposLaContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosLaContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 2;
                        }
                    }
                    if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        if ((rcmNuevo.getPrimerApellidoContrayente() == null || rcmNuevo.getPrimerApellidoContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreContrayente() == null || rcmNuevo.getPrimerNombreContrayente().isEmpty())
                                || (rcmNuevo.getNumDocContrayente() == null || rcmNuevo.getNumDocContrayente().isEmpty())) {
                            this.setRequeridosCamposNumContrayente(true);
                            this.setRequeridosCamposContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 2;
                        }
                    } else {
                        if ((rcmNuevo.getPrimerApellidoContrayente() == null || rcmNuevo.getPrimerApellidoContrayente().isEmpty())
                                || (rcmNuevo.getPrimerNombreContrayente() == null || rcmNuevo.getPrimerNombreContrayente().isEmpty())) {
                            this.setRequeridosCamposNumContrayente(false);
                            this.setRequeridosCamposContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 2;
                        }
                    }
                    notaDivorcioContrayente = null;
                    notaDivorcioLaContrayente = null;
                    if (!validation()) {
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 2;
                    }
                }
                if(!verificarFechaNaContrayente()){
                    pestaniaProxima = pestaniaActual;
                        numeroActual = 2;
                }
                if(!verificarFechaNaLaContrayente()){
                    pestaniaProxima = pestaniaActual;
                        numeroActual = 2;
                }
                break;
            case "datosMatrimonio":
                if (pestaniaProxima.equals("datosDeclarante")) {
                    if (!validacionFechaCelebración()) {
                        pestaniaProxima = pestaniaActual;
                        numeroActual = 3;
                    }
                }
                break;
            case "datosDeclarante":
                if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
                    if (rcmNuevo.getTipoDeclarante() != null) {
                        this.setRequeridosCamposDenunciante(false);
                        if (rcmNuevo.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                            if ((rcmNuevo.getPrimerApellidoDenunciante() == null || rcmNuevo.getPrimerApellidoDenunciante().isEmpty())
                                    || (rcmNuevo.getPrimerNombreDenunciante() == null || rcmNuevo.getPrimerNombreDenunciante().isEmpty())
                                    || (rcmNuevo.getNumDocDeclarante() == null || rcmNuevo.getNumDocDeclarante().isEmpty())) {
                                validateElDenunciante();
                                this.setRequeridosCamposDenunciante(true);
                                RequestContext.getCurrentInstance().update("mainForm:datosDeclaranteNatural");
                                pestaniaProxima = pestaniaActual;
                                numeroActual = 4;
                            }
                        } else {
                            this.setRequeridosCamposDenunciante(false);
                            RequestContext.getCurrentInstance().update("mainForm:datosDeclaranteNatural");
                        }
                    }
                }
                break;
            case "capitulacionesMatrimoniales":
                if (pestaniaProxima.equals("hijosLegitimados") &&  this.rcmNuevo.getEntidadCapitulaciones() == null 
                        && ((this.rcmNuevo.getNumEscritura() != null && !this.rcmNuevo.getNumEscritura().trim().isEmpty())
                        || (this.rcmNuevo.getNumNotaria() != null && !this.rcmNuevo.getNumNotaria().trim().isEmpty())
                        || this.rcmNuevo.getFechaOtorgamientoEscritura() != null)) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.error.capitulacion", FacesMessage.SEVERITY_FATAL);
                    pestaniaProxima = pestaniaActual;
                }                 
                break;
            case "notas":
                if (pestaniaProxima.equals("borrador")) {
                    validarNotasBorrador();
                    continuar();
                }
                
                if (!validarContinuarGrabacion()) {
                    numeroActual = 7;
                    if (pestaniaProxima.equals("borrador")) {
                        pestaniaProxima = pestaniaActual;
                    }
                }           

                if ("hijosLegitimados".equals(pestaniaProxima)) {
                    numeroActual = 6;
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima)) {
                    numeroActual = 8;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                }
                break;
            case "borrador":
                if (!"notas".equals(pestaniaProxima)) {
                    validarNotasBorrador();
                    continuar();
                }

                //Dependiendo de la cantidad de notas va permitir continuar
                if (validarContinuarGrabacion()) {
                    if (getContiuarGrabar()) {
                        this.saveOk();
                    }

                    //mantenga en pestaña de borrador para mostrar mensajes de confirmación grabacion
                    if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && mostrarDialogosGrabacion) {
                        setMostrarDialogosGrabacion(false);
                        pestaniaProxima = pestaniaActual;
                        RequestContext context = RequestContext.getCurrentInstance();
                        context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                    }

                    if ("imprimirBorrador".equals(pestaniaProxima)) {
                        cancelarMensaje = rb.getString("alert.salida2");
                        numeroActual = 9;
                    }
                } else {
                    numeroActual = 8;
                    pestaniaProxima = pestaniaActual;
                }
                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    numeroActual = 7;
                }

                if (!"borrador".equals(pestaniaProxima)) {
                    textoBotonSiguiente = SIGUIENTE_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("S");
                }
                break;
            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = rb.getString("alert.salida2");
                    numeroActual = this.activaLibroVarios ? 10 : 9;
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
            numeroActual = 9;
            Rcm registroActualizado = daoRcmNuevo.find(rcmNuevo.getIdRCM());
            configurarDatosLibroVarios(registroActualizado, libroVariosDTO);

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update("mainForm:dlgConfirmacionBorrador");

        }
        LOG.log(Level.INFO, "ExpedirRCM - pestaña proxima: {0} ", pestaniaProxima);

        if ("oficinaRegistro".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        pestania = pestaniaProxima;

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
     * Valida que la fecha de celebracion no se mayor a la actual.
     * <p>Creado por la HU-85</p>
     * <p>Author: Kenne Arenas - Nitolo - 2023/10/30.</p>
     * @return  validacion retorna la el resultado.
     */
    public boolean validacionFechaCelebración() {
        boolean validacion = true;
        if (rcmNuevo.getFechaCelebracionMatrimonio().after(getToday())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.fechaCelebracion.mayoractual", FacesMessage.SEVERITY_FATAL);
            rcmNuevo.setFechaCelebracionMatrimonio(null);
            validacion = false;
        }
        return validacion;
    }
    /**
     * Actualiza el registro civil impreso cuando este se imprimió de forma exitosa.
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void validacionImpresion() {
        try {
            LOG.log(Level.INFO, "Expedir RCM  - actualizar registro incio 2  {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();

            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {          
                //actualiza estado y su auditoria.
                actualizarRegistro(estadosFacade.find(ESTADO_BORRADOR_IMPRESO));
                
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
            LOG.log(Level.INFO, "Expedir RCM  - actualizar registro fin 2  {0}", super.getUserLogin());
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
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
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
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener encargado de revisar las notas seleccionadas en la tabla de notas.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void validarNotasBorrador() {
        notasNuevasList.clear();
        if (listadoNotasDTO != null && !listadoNotasDTO.isEmpty()) {
            for (NotasDTO notaDTO : listadoNotasDTO) {
                if (notaDTO.isSeleccionado()) {
                    notasNuevasList.add(notaDTO.getNota());
                }
            }
        }
    }
        
    
    /**
     * Método para cargar el tipo de documento del declarante  y buscarlo en ANI.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio del combobox.
     */
    public void cargarTipoDocumentoDeclarante(ValueChangeEvent e) {
        ClaseDoc c = (ClaseDoc) e.getNewValue(); 
        this.rcmNuevo.setClaseDocDeclarante(c);
        this.rcmNuevo.setNumDocDeclarante(null);
        this.resetDeclaranteNatural();
    }
    
    /**
     * Listener cuando cambia el valor para tipo declarante.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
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

        } else if (e.getNewValue().toString().equals(TIPO_DECLARANTE_NATURAL)) {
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
     * Valida si entre los tipos de notas seleccionadas está el libro de varios y
     * cambia el valor de la variable numeroPestanias.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void validarVistaLibroVarios() {
        activaLibroVarios = false;
	// HU-85 Comienzo
        //Quitar la nota de libro de varios
        for (NotasDTO n : listadoNotasDTO) {
            if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)
                    && n.isSeleccionado()) {
                activaLibroVarios = true;                           
                break;
            }
        }  
         this.numeroPestanias = activaLibroVarios ? 10 : 9;
         RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
    }
    // HU-85 Fin
    
    /**
     * Genera el PDF del RCM con los datos configurados en el registro.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param descargar booleano si debe descargar el PDF.
     * @return StreamedContent del PDF del borrador RCM.
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        LOG.log(Level.INFO, "Expedir RCM  - imprimir borrador inicio  {0}", super.getUserLogin());
        TipoEventoRCx tipoEventoRCx = tipoEventoRcx.find(TIPO_EVENTO_INSCRIPCION);

        rcmNuevo.setTipoEventoRCx(tipoEventoRCx);
        rcmNuevo.setEstadoProceso(estadosFacade.find(ESTADO_GRABADO));
        
        Map<String, Object> parameters;
        LOG.log(Level.INFO, "Expedir RCM  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
        parameters = generarReporteRCM(true);
        parameters.put("MpioOficina", rcmNuevo.getCodOficinaRCM().getMpioDescripcion());
        parameters.put("tipoEventoRCx", INSCRIPCION_TEXTO);
        String str = (String)parameters.get("NOTAS_STRING");
        parameters.put("NOTAS_STRING", str);
        LOG.log(Level.INFO, "Expedir RCM  - imprimir borrador fin cargar parametros  {0}", super.getUserLogin());

        try {
            return this.getBorradorRcmBean().mostrarBorrador(rcmNuevo, parameters);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName() + "Archivo no existe", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return null;
    }
  
    /**
     * Actualiza el registro civil validando según  el tipo de estado
     * y realiza su auditoria.
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param estado Estado del registro.
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "Expedir RCM  - actualizar registro incio 1 {0}", super.getUserLogin());
            contexto = RequestContext.getCurrentInstance();
            boolean actualizado = false;
            String valorAnterior = rcmNuevo.getEstadoProceso().getCodEstados();
            this.rcmNuevo.setEstadoProceso(estado);
            
            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

            long idTabla = ID_TABLA_RCM;
            long idColumna = ID_COLUMNA_ESTADO_RCM;
            long idRCx = rcmNuevo.getIdRCM();

            daoRcmNuevo.update(rcmNuevo, new String[]{"estadoProceso"},
                    rcmNuevo.getEstadoProceso());
            auditoriaCtrl.crearAuditoria(
                    usuarioSes,
                    valorAnterior,
                    estado.getCodEstados(),
                    idTabla,
                    idColumna,
                    idRCx
            );
            contexto.addCallbackParam("actualizado", actualizado);
            LOG.log(Level.INFO, "Expedir RCm  - actualizar registro fin 1 {0}", super.getUserLogin());

        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }
     
    /**
     * Reinicia los datos ingresados al consultar nuevamente
     * un hijo legítimo y realiza llamado de dialogo.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @return String 
     */
    public String addEmptySon() {
        this.hijoLegitimadoSelected = new HijoLegitimo();
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('idHijosDlg').show();");
        return null;
    }
    
     /**
     * Listener cuando cambia el valor para serial de hijo legitimado.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF.
     */
    public void sonSerialValueChange(ValueChangeEvent e) {
        this.hijoLegitimadoSelected.setSerial((String) e.getNewValue());
        this.findHijo(this.hijoLegitimadoSelected);
    }
    
    /**
     * Listener cuando cambia el valor para fecha de inscripción de hijo legitimado.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF.
     */
    public void sonFechaValueChange(ValueChangeEvent e) {
        this.hijoLegitimadoSelected.setFechaInscripcion((Date) e.getNewValue());
        this.findHijo(this.hijoLegitimadoSelected);
    }
    
    /**
     * Usado para buscar un registro civil de nacimiento desde el botón de consultar y valida campos obligatorios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void buscarHijo() {
        if (Utilidades.isEmptyOrNullable(hijoLegitimadoSelected.getSerial()) ) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.serial.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        } else if (hijoLegitimadoSelected.getFechaInscripcion() == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "expedir.rcm.fechaInscripcion.hijosLegitimados.requerido", FacesMessage.SEVERITY_ERROR);
        } else {
            this.findHijo(this.hijoLegitimadoSelected);
        }
    }
    
    /**
     * Listener para cuando se selecciona la fecha de inscripción de hijo legitimado.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param event Evento de selección de fecha JSF.
     */
    public void handleDateSelect(SelectEvent event) {
        this.hijoLegitimadoSelected.setFechaInscripcion((Date) event.getObject());
        this.findHijo(this.hijoLegitimadoSelected);
    }

    /**
     * Retorna Objeto de presentación que representa si se van o no a incluir
     * hijos legitimados
     *
     * @return incluirHijosLegitimados, Objeto de presentación que representa si
     * se van o no a incluir hijos legitimados
     */
    public Boolean getIncluirHijosLegitimados() {
        return incluirHijosLegitimados;
    }

    /**
     * Coloca Objeto de presentación que representa si se van o no a incluir
     * hijos legitimados
     *
     * @param incluirHijosLegitimados, incluirHijosLegitimados a colocar
     */
    public void setIncluirHijosLegitimados(Boolean incluirHijosLegitimados) {
        this.incluirHijosLegitimados = incluirHijosLegitimados;
    }

    /**
     * Retorna Objeto de presentación que representa el mensaje de confirmación
     * de divorcio
     *
     * @return mensajeConfirmacionDivorcio, Objeto de presentación que
     * representa el mensaje de confirmación de divorcio
     */
    public String getMensajeConfirmacionDivorcio() {
        return mensajeConfirmacionDivorcio;
    }
    
    /**
     * HU-52
     * Motivo: Retorna Objeto de presentación que representa el mensaje de nota complementaria
     *
     * @return mensajeNotaComplentaria, Objeto de presentación que
     * representa el mensaje de nota complementaria
     * Autor: Carlos Tafur
     */
    public String getMensajeNotaComplentaria() {
        return mensajeNotaComplentaria;
    }
    
     /**
     * HU-52
     * Motivo: Modificacion de Objeto de presentación que representa el mensaje de nota complementaria
     *
     * @param mensajeNotaComplentaria
     * Autor: Carlos Tafur
     */
    public void setMensajeNotaComplentaria(String mensajeNotaComplentaria) {
        this.mensajeNotaComplentaria = mensajeNotaComplentaria;
    }  
    
     /**
     * HU-52
     * Motivo: Retorna Objeto de presentación que indica si reviso nota de complementaria para
     * contrayentes
     *
     * @return notaDivorcioContrayente, Objeto de presentación que indica si
     * reviso nota de complementaria para contrayentes
     * Autor: Carlos Tafur
     */
    public Boolean getNotaComplentariaContrayentes() {
        return notaComplentariaContrayentes;
    }
   
      /**
     * HU-52
     * Motivo: Coloca Objeto de presentación que indica si reviso nota de complematia para
     * contrayentes
     *
     * @param notaComplentariaContrayentes, notaComplentariaContrayentes a colocar
     * Autor: Carlos Tafur
     */
    public void setNotaComplentariaContrayentes(Boolean notaComplentariaContrayentes) {
        this.notaComplentariaContrayentes = notaComplentariaContrayentes;
    }
    
    /**
     * Retorna Objeto de presentación que indica si reviso nota de divorcio para
     * contrayente
     *
     * @return notaDivorcioContrayente, Objeto de presentación que indica si
     * reviso nota de divorcio para contrayente
     */
    public Boolean getNotaDivorcioContrayente() {
        return notaDivorcioContrayente;
    }

    /**
     * Coloca Objeto de presentación que indica si reviso nota de divorcio para
     * contrayente
     *
     * @param notaDivorcioContrayente, notaDivorcioContrayente a colocar
     */
    public void setNotaDivorcioContrayente(Boolean notaDivorcioContrayente) {
        this.notaDivorcioContrayente = notaDivorcioContrayente;
    }

    /**
     * Retorna Objeto de presentación que indica si reviso nota de divorcio para
     * la contrayente
     *
     * @return notaDivorcioLaContrayente, Objeto de presentación que indica si
     * reviso nota de divorcio para contrayente
     */
    public Boolean getNotaDivorcioLaContrayente() {
        return notaDivorcioLaContrayente;
    }

    /**
     * Coloca Objeto de presentación que indica si reviso nota de divorcio para
     * la contrayente
     *
     * @param notaDivorcioLaContrayente, notaDivorcioLaContrayente a colocar
     */
    public void setNotaDivorcioLaContrayente(Boolean notaDivorcioLaContrayente) {
        this.notaDivorcioLaContrayente = notaDivorcioLaContrayente;
    }

    /**
     * Retorna Objeto de presentación que representa el hijo Legitimado
     * seleccionado en pantalla
     *
     * @return hijoLegitimadoSelected, Objeto de presentación que representa el
     * hijo Legitimado seleccionado en pantalla
     */
    public HijoLegitimo getHijoLegitimadoSelected() {
        return hijoLegitimadoSelected;
    }

    /**
     * Coloca el Objeto de presentación que representa el hijo Legitimado
     * seleccionado en pantalla
     *
     * @param hijoLegitimadoSelected, hijoLegitimadoSelected a ser colocado
     */
    public void setHijoLegitimadoSelected(HijoLegitimo hijoLegitimadoSelected) {
        this.hijoLegitimadoSelected = hijoLegitimadoSelected;
    }

    /**
     * Descripción de documento antecedente
     *
     * @return descripcionAntecedente
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }

    /**
     * Descripción de documento antecedente
     *
     * @param descripcionAntecedente
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }

    /**
     * Objeto que almacena si o no aceptarGuardar.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    public void aceptarGuardar() {
        this._aceptarGuardar = true;
    }
    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }
	/**
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param borradorRcmBean, Objeto para acceder a propiedades del borrador.
     */
    public void setBorradorRcmBean(BorradorRcmBean borradorRcmBean) {
        this.borradorRcmBean = borradorRcmBean;
    } 
    /**
     * Descripción declarante jurídico
     *
     * @param descripcionDeclarante
     */
    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }
    /**
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return borradorRcmBean, Objeto para acceder a propiedades del borrador.
     */
    public BorradorRcmBean getBorradorRcmBean() {
        return borradorRcmBean;
    }

    private int tabViewIndex;

    public int getTabViewIndex() {
        return tabViewIndex;
    }

    public void setTabViewIndex(int index) {
        tabViewIndex = index;
    }
    
    /**
     * crea el registro de auditoria para la creacion de un RCM
     * @param rcm objeto al cual se realizará la auditoria
     */

    public void enviarAuditoria(Rcm rcm) {
        SgrUsuario u = usuarioDao.buscarUsuario(rcm.getUsuario());
        
        Auditoria a = new Auditoria();
        a.setFechaCambio(new Date());
        a.setIdUsuario(u);
        a.setIdTabla(new AudTabla(ID_TABLA_RCM));
        a.setIdColumna(new AudColumna(ID_COLUMNA_ESTADO_RCM));
        a.setValorAnterior(rcm.getEstadoProceso().getCodEstados());
        a.setValorNuevo(new Estados(getConfigProperty("ESTADO_PENDIENTE")).getCodEstados());
        a.setIdRegistroModificado(rcm.getIdRCM().longValue());

        try {
            auditoriaDao.create(a);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
