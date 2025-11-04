//<editor-fold defaultstate="collapsed" desc="Incluir">
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.postgrabacionrcm;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBeanMatrimonio;
import co.gov.rnec.srcw.business.cucomunes.NotasBean;
import co.gov.rnec.srcw.business.cucomunes.ObservacionesBean;
import co.gov.rnec.srcw.business.cucomunes.ValidacionDocumentoPorTipo;
import co.gov.rnec.srcw.business.cucomunes.ValidacionDocumentosBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.datamodel.RcmDataModel;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import co.gov.rnec.srcw.utilities.MensajesBean;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NotasUtilities.NotaConInfoAdicional;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import co.gov.rnec.srcw.utilities.RcmParser;
import co.gov.rnec.srcw.web.RCMAbstractController;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;

//</editor-fold>
/**
 * Controlador JSF para postgrabación de expedición de registro civil de
 * matrimonio
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añade la opción de ingresar la fecha de matrimonio en las consultas por 
 * registro de tomo y folio cuando el web service del sistema SIRC está activo</li>
 * <li>Se añade la variable renderFechaCelebracion</li>
 * <li>Se crea el metodo
 * {@link #validarRangoFechaCelebracionMatrimonio() validarRangoFechaCelebracionMatrimonio}
 * para validar que la fecha de celebración del matrimonio este en un rango de
 * fechas valido. Este metodo se derivo del metodo
 * {@link #validarFechaCelebracionMatrimonio() validarFechaCelebracionMatrimonio}
 * el cual fue editado para que invoque al nuevo metodo.</li>
 * </ul>
 * <p>José Polo - 2017-10-25.</p>
 *
 * @author Sergio
 */
@ManagedBean
@ViewScoped
public class PostGrabarExpedirRCMBean extends RCMAbstractController implements Serializable {

    //<editor-fold defaultstate="collapsed" desc="Variables">
    /**
     * Varibale que trae el numero de la nota de reemplazo
     */
    private final String NOTA_REEMPLAZADO = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");
    /**
     * Variable que trae el tipo de documeto sin informacion
     */
    private final String DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    /**
     * Varibale que trae el numero de lanota de reemplazo
     */
    private final String NOTA_REEMPLAZO = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");
    /**
     * Variable que trae e indica que es un tipo rcm
     */
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    /**
     * Variable que trae el tipo de evento post grabacion inscripcion
     */
    private final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    /**
     * Variable que trae el tipo de evento post grabacion reemplazo.
     */
    private final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");
    //Codigos Notas    
    private final String NOTA_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    /**
     * Bean para especificar la oficina de registro
     */
    @ManagedProperty(value = "#{especificarOficinaBean}")
    private EspecificarOficinaBean especificarOficinaBean;

    /**
     * Bean para especificar la oficina de registro en datos del matrimonio
     */
    @ManagedProperty(value = "#{especificarOficinaBeanMatrimonio}")
    private EspecificarOficinaBeanMatrimonio especificarOficinaBeanMatrimonio;
    /**
     * Bean que contiene la navegacion de el sistema
     */
    @ManagedProperty(value = "#{navegacionReemplazoRCMBean}")
    private NavegacionReemplazoRCMBean navegacionReemplazoRCMBean;
    /**
     * Bena que contiene las observacions, listas, variables,metodos y
     * persistencia
     */
    @ManagedProperty(value = "#{observacionesBean}")
    private ObservacionesBean observacionesBean;
    /**
     * Bean que contiene lo smensajes globales de el sistema
     */
    @ManagedProperty(value = "#{mensajesBean}")
    private MensajesBean mensajesBean;
    /**
     * Bean que contiene lo relacionado a notas, metodos variables.
     */
    @ManagedProperty(value = "#{notasBean}")
    private NotasBean notasBean;
    /**
     * Bean que valida los tipos de documentos de los contrayentes
     */
    @ManagedProperty(value = "#{validacionDocumentosBean}")
    private ValidacionDocumentosBean validacionDocumentosBean;
    /**
     * Bean de consultas y persistencia de el sistema RCM
     */
    @ManagedProperty(value = "#{postgrabacionRCMConsultasBean}")
    private PostgrabacionRCMConsultasBean postgrabacionRCMConsultasBean;
    /**
     * Bean de asignacion de edicion seriales
     */
    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;
    /**
     * Bean que valida las fimas de las notas
     */
    @ManagedProperty(value = "#{firmasRCMBean}")
    private FirmasRCMBean firmasRCMBean;
    /**
     * Bean que asigna el serial interno cuando es un registro de tomo y folio
     */
    @ManagedProperty(value = "#{serialInternoBean}")
    private SerialInternoBean serialInternoBean;
    /**
     * Se desabilita el boton aceptar de el formulario elegir opcion
     */
    private boolean deshabilitarBotonAceptar;
    /**
     * Muestra el formulario donde se selecciona el tipo de registro, de tomo y
     * folio o serial
     */
    private boolean renderSeleccionOpcion;
    /**
     *
     */
    private boolean renderSeleccionOpcionReemplazo;
    private boolean renderFormularioTomoFolioYContrayentes;
    private boolean renderFormularioTomaSerialYContrayentes;
    private boolean renderSeleccionOficina;
    private boolean deshabilitarCamposSerial;
    private boolean deshabilitarCamposTomoFolio;
    private boolean numeroDocumentoElContrayenteObligatorio;
    private boolean numeroDocumentoLaContrayenteObligatorio;
    private boolean numeroDocumentoDenuncianteObligatorio;
    private boolean renderFormularioPrincipal;
    private boolean renderNumeroDocumentoTomoFolioElContrayente;
    private boolean renderNumeroDocumentoTomoFolioLaContrayente;
    private boolean renderNumeroDocumentoTomoFolioDenunciante;
    private boolean renderUbicacionEntidadCapitulaciones;
    private boolean renderNotaDivorcioElContrayente;
    private boolean renderNotaDivorcioLaContrayente;
    private boolean renderTipoDocumentoDeclaranteJuridico;
    private boolean elContrayenteTieneNotasDivorcio;
    private boolean laContrayenteTieneNotasDivorcio;
    private boolean renderExpedicion;
    private boolean isReemplazarOtro;
    private boolean renderReemplazo;
    private boolean renderContrayentesReemplazo;
    private boolean renderContrayentesReemplazo2;
    private boolean renderContrayentesReemplazo3;
    private boolean renderDataTable;
    private boolean renderCamposOficina;
    private boolean renderTableSirc;
    private boolean renderDialogo;
    private boolean renderNumDocAntecedente;
    private boolean renderHijoRequerido;
    private boolean renderIndexSerial;
    private boolean renderTextoReemplazo;
    private boolean claseDocContrayenteValido;
    private boolean claseDocLaContrayenteValido;
    private boolean renderBotonAceptarTomaSerial;
    private boolean edicionSeriales;
    private boolean renderTituloSerial;
    private boolean renderFechaCelebracion;
    private String numeroDocElEncontrado;
    private String numeroDocEllaEncontrado;
    private List<Rcm> registrosEncontrados;
    private List<SircRCM> registrosEncontradosSirc;
    private Rcm guardarParaReemplazo;
    private SircRCM guardarParaReemplazoSirc;
    private boolean registroSeleccionado;
    private FechaInvalidaDataModel fechaInscripcion;
    private FechaInvalidaDataModel fechaCelebracionMatrimonio;
    private FechaInvalidaDataModel fechaNacimientoElContrayente;
    private FechaInvalidaDataModel fechaNacimientoLaContrayente;
    private FechaInvalidaDataModel fechaCapitulaciones;
    private FechaInvalidaDataModel fechaParaReemplazo;
    private List<ObservacionesRCM> observacionesAsignadas;
    private int pestanaActiva, pestanaEnClic, opcionSeleccionada;
    private String numeroTomoDocumentoElContrayente;
    private String numeroFolioDocumentoElContrayente;
    private String numeroTomoDocumentoLaContrayente;
    private String numeroFolioDocumentoLaContrayente;
    private String numeroTomoDocumentoDenunciante;
    private String numeroFolioDocumentoDenunciante;
    private String codigoOficinaElContrayente;
    private String tipoRegistroElContrayente;
    private String codigoOficinaLaContrayente;
    private String tipoRegistroLaContrayente;
    private String codigoOficinaElDenunciante;
    private String tipoRegistroElDenunciante;
    private String descripcionAdicionalDeclarante;
    private String notaOtroDocAntecedente;
    private String origen;
    private Rcm rcmEncontrado;
    private String descEntidadQueAcredita;
    private HijoLegitimo hijoLegitimoSeleccionado;
    private String codTipoDocAntecedente;
    private Rcm rcmSeleccionadoReemplazo;
    private RcXDataModel rcxDataModel;
    private Rcm rcmAntiguo;
    private List<RcXDataModel> rcxDataModelList;
    private List<RcXDataModel> filtereRrcxDataModelList;
    private List<String> verificacionFirmasSeleccionadasList;
    private List<String> notasAgregadasDocumentoAcredita;
    private List<String> notasAgregadasDenuncianteJuridico;
    private List<RcmDataModel> rcmEncontrados;
    private List<HijoLegitimo> listaHijos;
    private String numDocEl;
    private String numDocElla;
    private ClaseDoc tipoDocEl;
    private ClaseDoc tipoDocElla;
    private String serial;
    private String nombreEl1;
    private String nombreEl2;
    private String nombreLa1;
    private String nombreLa2;
    private String apellidoEl1;
    private String apellidoEl2;
    private String apellidoLa1;
    private String apellidoLa2;
    private String nacimientoEl;
    private String nacimientoElla;
    private String nombreD1;
    private String nombreD2;
    private String apellidoD1;
    private String apellidoD2;
    private String numDocD;
    private String claseDocD;
    private Date fechaActual;
    private String claseDocElEncontrado;
    private String claseDocEllaEncontrado;
    private String fechaEncontrado;
    private boolean renderOficina;
    private List<Oficina> listaOficinas;
    private List<Oficina> listaOficinasFiltradas;
    private OficinaDao daoOficina;
    private Oficina oficinaSeleccionada;
    private OficinaAntiguaDao oficinaAntiguaDao;

    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

    private static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private static final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    private static final String REGISTRO_CIVIL = PropertyGetter.getConfigProperty("REGISTRO_CIVIL");

    private static final String TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");
    private static final String TIPO_DOCUMENTO_TOMO_FOLIO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TOMO_FOLIO");

    private static final String SEXO_FEMENINO = PropertyGetter.getConfigProperty("SEXO_FEMENINO");
    private static final String SEXO_MASCULINO = PropertyGetter.getConfigProperty("SEXO_MASCULINO");

    private static final Logger LOG = Logger.getLogger(PostGrabarExpedirRCMBean.class.getName());
    boolean sircwebRegistro=false;
    boolean sircRegistro=false;
    String estadoProcesoString="";
    /**
     *
     *
     */
    /**
     * Crea una nueva instancia de PostGrabarExpedirRCM
     */
    public PostGrabarExpedirRCMBean() {
    }

    /**
     * Se ejecuta al invocar el controlador, instancia las variables necesarias
     * para la lógica de negocio
     */
    @PostConstruct
    public void buildCtrl() {
        try {
            daoOficina = new OficinaDao();
            oficinaAntiguaDao = new OficinaAntiguaDao();
            listaOficinas = daoOficina.buscarTodos();
            super.buildController();
            reiniciarCampos();
            alimentarObservacionesBean();
            inicializarListaObservaciones();
//            cargarDatosAElFormulario(210);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Hijo legitimo">
    /**
     * Metodo que hace requerido o no aun hijo lejitimo
     *
     */
    public void hijoRequerido() {
        renderHijoRequerido = false;
    }

    /**
     * Metodo que elimina una fila de la tabla hijo
     */
    public void btEliminarHijoListener() {
        if (hijoLegitimoSeleccionado != null) {
            listaHijos.remove(hijoLegitimoSeleccionado);
        }
    }

    /**
     * Método que se ejecuta al digitar el número de documento de cada hijo
     *
     * @param hijo El hijo del cual se está digitando el número de documento
     */
    public void itNumeroDocumentoHijoListener(HijoLegitimo hijo) {
        if (hijo.getClaseDocIdentidadInscrito() != null && hijo.getClaseDocIdentidadInscrito().getClaseDoc() != null) {
            if (hijo.getNumeroDocIdentidadInscrito() == null) {
                hijo.setNumeroDocIdentidadInscrito("");
            }
            Object found = validacionDocumentosBean.validarDocumento(hijo.getClaseDocIdentidadInscrito().getClaseDoc(), hijo.getNumeroDocIdentidadInscrito());
            System.out.println("Documento hijo--" + hijo.getClaseDocIdentidadInscrito().getClaseDoc() + "Numero---" + hijo.getNumeroDocIdentidadInscrito());
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo.setHijosLegitimos(null);
            }
            if (found != null) {
                if (found instanceof Ani) {
                    Ani ani = (Ani) found;
                    System.out.println("Ani hijo-" + ani);
                    hijo.setPrimerApellido(ani.getANIApellido1());
                    hijo.setSegundoApellido(ani.getANIApellido2());
                    hijo.setPrimerNombre(ani.getANINombre1());
                    hijo.setSegundoNombre(ani.getANINombre2());
                }
                if (found instanceof SircTI) {
                    SircTI sircTiDemandante = (SircTI) found;
                    System.out.println("SircTI hijo-" + sircTiDemandante);
                    hijo.setPrimerApellido(sircTiDemandante.getApellido1());
                    hijo.setSegundoApellido(sircTiDemandante.getApellido2());
                    hijo.setPrimerNombre(sircTiDemandante.getNombre1());
                    hijo.setSegundoNombre(sircTiDemandante.getNombre2());
                }
                if (found instanceof Rcn) {
                    Rcn rcnDemandante = (Rcn) found;
                    System.out.println("Rcn hijo-" + rcnDemandante);
                    hijo.setPrimerApellido(rcnDemandante.getPrimerApellidoInscrito());
                    hijo.setSegundoApellido(rcnDemandante.getSegundoApellidoInscrito());
                    hijo.setPrimerNombre(rcnDemandante.getPrimerNombreInscrito());
                    hijo.setSegundoNombre(rcnDemandante.getSegundoNombreInscrito());
                }
                if (found instanceof SircRCNNuip) {
                    SircRCNNuip sircRcnNuipDemandante = (SircRCNNuip) found;
                    System.out.println("SircRCNNuip hijo-" + sircRcnNuipDemandante);
                    hijo.setPrimerApellido(sircRcnNuipDemandante.getApellido1());
                    hijo.setSegundoApellido(sircRcnNuipDemandante.getApellido2());
                    hijo.setPrimerNombre(sircRcnNuipDemandante.getNombre1());
                    hijo.setSegundoNombre(sircRcnNuipDemandante.getNombre2());
                }
                if (found instanceof SircRCNNip) {
                    SircRCNNip sircNipDemandante = (SircRCNNip) found;
                    System.out.println("SircRCNNip hijo-" + sircNipDemandante);
                    hijo.setPrimerApellido(sircNipDemandante.getApellido1());
                    hijo.setSegundoApellido(sircNipDemandante.getApellido2());
                    hijo.setPrimerNombre(sircNipDemandante.getNombre1());
                    hijo.setSegundoNombre(sircNipDemandante.getNombre2());
                }
            }
        }
    }

    /**
     * Método que se ejecuta al accionar el botón de agregar hijo
     */
    public void agregarHijoLegitimo() {
        renderHijoRequerido = true;
        if (listaHijos == null) {
            setListaHijos(new ArrayList<HijoLegitimo>());
        }
        listaHijos.add(new HijoLegitimo((long) (listaHijos.size() + 1)));
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Boton radio de seleccion">
    /**
     * Método que se ejecuta al seleccionar en la datatable uno de los registros
     * encontrados
     *
     * @param radio
     */
    public void dtRegistrosEncontradosSeleccionListener(SelectEvent radio) {
        if (rcmSeleccionadoReemplazo != null) {
            System.out.println("rcmSeleccionadoReemplazo serial " + rcmSeleccionadoReemplazo.getSerial());
            System.out.println("rcmSeleccionadoReemplazo fechaInsc " + rcmSeleccionadoReemplazo.getFechaInscripcion());
        }

        if (renderContrayentesReemplazo) {
            selecionarBtnRadioReemplazoTerceraVez();
        } else if (renderReemplazo) {
            if ((registrosEncontrados != null && !registrosEncontrados.isEmpty()) || (registrosEncontradosSirc != null && !registrosEncontradosSirc.isEmpty())) {
                if (radio.getObject() != null) {
                    System.out.println("el radio no viene nulo");
                    try {
                        guardarParaReemplazo = (Rcm) radio.getObject();
                    } catch (ClassCastException ex) {
                        guardarParaReemplazoSirc = (SircRCM) radio.getObject();
                    }
                }
            }
            renderContrayentesReemplazo = true;
            deshabilitarCamposSerial = false;
            renderDataTable = false;
            //Si NO esta editanto...
            if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo = new Rcm();
                fechaInscripcion = new FechaInvalidaDataModel();
                especificarOficinaBean.setOficinaDeRegistro(null);
            } else { //Si esta editando...
                //Obtener el registro que se esta editando
                if (edicionSerialesSessionBean.getRcxSeleccionado() != null) {
                    Rcm rcmAEditar = edicionSerialesSessionBean.getRcxSeleccionado().getRcm();
                    if (rcmAEditar != null) {
                        //Setear el serial y la fecha de inscripcion del registro que se esta editando
                        rcmNuevo = rcmAEditar;
                        //rcmNuevo.setSerial(rcmAEditar.getSerial());
                        fechaInscripcion = new FechaInvalidaDataModel();
                        fechaInscripcion.setFechaDate(rcmAEditar.getFechaInscripcion());
                        fechaInscripcion.setFechaString(rcmAEditar.getFechaInscripcionINV());
                    }
                    //Llamar a los listeners de los documentos
                    somTipoDocumentoElContrayenteSerialListener();
                    somtipoDocumentoLaContrayenteSerialListener();
                    //Llamar al listener del tipo de declarante
                    somTipoDeclaranteListener();
                    edicionSerialesSessionBean.setRcxSeleccionado(null);
                }
            }
            renderTextoReemplazo = false;
            renderReemplazo = false;
            opcionSeleccionada = 1;
            registrosEncontrados.clear();
            registrosEncontradosSirc.clear();
            renderTableSirc = false;
            renderFormularioTomoFolioYContrayentes = false;
            renderFormularioTomaSerialYContrayentes = true;
            registroSeleccionado = false;
            navegacionReemplazoRCMBean.asignarOpcionserial();
        }
    }

    /**
     * Metodo que hace validaciones al seleccionar el radio buton por tercera
     * vez para reemplazo de RCM
     */
    public void selecionarBtnRadioReemplazoTerceraVez() {
        validarExistenciasSerial();
        validarExistenciasSerialSircRCM();
        validarExistenciasNumerosDocumentoAni();
        if ((registrosEncontrados != null && !registrosEncontrados.isEmpty()) || (registrosEncontradosSirc != null && !registrosEncontradosSirc.isEmpty())) {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACION", "El registro no se puede reemplazar");
            navegacionReemplazoRCMBean.setOrigen(null);
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("postgrabarReemplazoRCM.xhtml");
            } catch (IOException ex) {
            }
        } else {
            validarExistenciaDeRcmPorContrayente();
            if (renderNotaDivorcioElContrayente || renderNotaDivorcioLaContrayente) {
                renderSeleccionOficina = false;
                renderFormularioPrincipal = false;
            } else {
                irAFormularioPrincipal(false);
            }
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="validar documentos">
    /**
     * Metodo que valida si es se requiere el campo numero documento de el
     * contrayenteen el formulario serial
     */
    public void somTipoDocumentoElContrayenteSerialListener() {
        if (rcmNuevo.getClaseDocContrayente() != null) {
            if (rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                numeroDocumentoElContrayenteObligatorio = false;
            } else {
                numeroDocumentoElContrayenteObligatorio = true;
            }
            renderNumeroDocumentoTomoFolioElContrayente = rcmNuevo.getClaseDocContrayente().
                    getClaseDoc().equals(TIPO_DOCUMENTO_TOMO_FOLIO);
        }
        if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
            numeroTomoDocumentoElContrayente = null;
            numeroFolioDocumentoElContrayente = null;
        }
    }

    /**
     * Metodo que valida si es se requiere el campo numero documento de la
     * contrayente en el formulario serial
     */
    public void somtipoDocumentoLaContrayenteSerialListener() {
        if (rcmNuevo.getClaseDocDeLaContrayente() != null) {
            if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                numeroDocumentoLaContrayenteObligatorio = false;
            } else {
                numeroDocumentoLaContrayenteObligatorio = true;
            }
            renderNumeroDocumentoTomoFolioLaContrayente = rcmNuevo.getClaseDocDeLaContrayente().
                    getClaseDoc().equals(TIPO_DOCUMENTO_TOMO_FOLIO);
        }
        if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
            numeroTomoDocumentoLaContrayente = null;
            numeroFolioDocumentoLaContrayente = null;
        }
    }

    /**
     * Valida los formatos de número de documento de acuerdo al tipo
     * seleccionado
     *
     */
    public void validarNumerosDocumentos() {
        claseDocContrayenteValido = ValidacionDocumentoPorTipo.validarNumeroDocumentoInscrito(rcmNuevo.getClaseDocContrayente().getClaseDoc(), rcmNuevo.getNumDocContrayente());
        if (!claseDocContrayenteValido) {
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_CONTRAYENTE()),
                    "Número de documento del contrayente no válido", true, false);
        } else {
            observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_CONTRAYENTE()));
        }
        claseDocLaContrayenteValido = ValidacionDocumentoPorTipo.validarNumeroDocumentoInscrito(rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), rcmNuevo.getNumDocDeLaContrayente());
        if (!claseDocLaContrayenteValido) {
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE()),
                    "Número de documento del contrayente no válido", true, false);
        } else {
            observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE()));
        }
    }

    /**
     * Alimenta los listados de tipos de documento
     *
     * @throws Exception
     */
    public void alimentarTiposDocumento() throws Exception {
        Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
        tipoDocumentosParam.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"));
        tipoDocumentosParam.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
        tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_EL_CONTRAYENTE"));
        super.claseDocumentosElContrayente = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
        tipoDocumentosParam.remove("implicado");
        tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_LA_CONTRAYENTE"));
        super.claseDocumentosLaContrayente = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
        tipoDocumentosParam.remove("implicado");
        tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE"));
        super.claseDocumentosDenunciante = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
        tipoDocumentosParam.remove("implicado");
        super.claseDocumentoDenuncianteJuridico = this.tipoDeclaranteJuridicoFacade.findEntity("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", tipoDocumentosParam);
        tipoDocumentosParam.remove("implicado");
        tipoDocumentosParam.put("implicado", PropertyGetter.getConfigProperty("IMPLICADO_HIJO_LEJITIMO"));
        super.claseDocumentosHijos = this.tiposDocumentoRCM.findEntity("TipoDocRCx.findByIdImplicadoRCx", tipoDocumentosParam);
    }

    /**
     * Valida la existencia de números de documento para los contrayentes en la
     * tabla ani y asigna los datos en caso de encontrar registros
     */
    public void validarExistenciasNumerosDocumentoAni() {
        boolean noSeguirEl = false;
        boolean noSeguirElla = false;
        String numeroEl = "";
        String numeroElla = "";
        if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
            numeroEl = getSerialSIRC(rcmNuevo.getNumDocContrayente());
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
            numeroElla = getSerialSIRC(rcmNuevo.getNumDocDeLaContrayente());
        }
        if (!isReemplazarOtro) {
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                    if (rcmEncontrado != null) {
                        if (claseDocElEncontrado != null && numeroDocElEncontrado != null) {
                            if (claseDocElEncontrado.equals(rcmNuevo.getClaseDocContrayente().getClaseDoc())) {
                                if (numeroDocElEncontrado.equals(numeroEl)) {
                                    noSeguirEl = true;
                                }
                            }
                        }
                    }
                }
            }
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                if (rcmEncontrado != null) {
                    if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                        if (claseDocEllaEncontrado != null && numeroDocEllaEncontrado != null) {
                            if (claseDocEllaEncontrado.equals(rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc())) {
                                if (numeroDocEllaEncontrado.equals(numeroElla)) {
                                    noSeguirElla = true;
                                }

                            }
                        }
                    }
                }
            }
            Object elContrayenteEncontrado = null;
            Object laContrayenteEncontrada = null;
            Integer observacion212 = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
            Integer campoEL = Integer.parseInt(observacionesBean.getCAMPO_RCM_CLASE_DOC_CONTRAYENTE());
            Integer campoLa = Integer.parseInt(observacionesBean.getCAMPO_RCM_CLASE_DOC_DE_LA_CONTRAYENTE());
            Integer noEncontradoEl = Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_CONTRAYENTE());
            Integer noEncontradoLa = Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE());
            String sexoEl = "El documento no  corresponde con el sexo de el contrayente";
            String sexoLa = "El documento no  corresponde con el sexo de la contrayente";
            String comentarioNoEncontrado = "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado  ANI, SRCW o SIRC";
            if (!noSeguirEl) {
                if (rcmNuevo.getClaseDocContrayente() != null) {
                    elContrayenteEncontrado = validacionDocumentosBean.validarDocumento(rcmNuevo.getClaseDocContrayente().getClaseDoc(), rcmNuevo.getNumDocContrayente());
                    System.out.println("Clase documento el conrayente--" + rcmNuevo.getClaseDocContrayente().getClaseDoc() + " " + "numero" + rcmNuevo.getNumDocContrayente());
                    observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                }
            }
            if (!noSeguirElla) {
                if (rcmNuevo.getClaseDocDeLaContrayente() != null) {
                    laContrayenteEncontrada = validacionDocumentosBean.validarDocumento(rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), rcmNuevo.getNumDocDeLaContrayente());
                    System.out.println("Clase docuemnto la contrayente---" + rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc() + "  numero" + rcmNuevo.getNumDocDeLaContrayente());
                    observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                }
            }
            Ani aniElContrayente = null;
            Ani aniLaContrayente = null;
            SircTI sircTiElContrayente = null;
            SircTI sircTiLaContrayente = null;
            Rcn rcnElContrayente = null;
            Rcn rcnLaContrayente = null;
            SircRCNNuip sircRcnNuipElContrayente = null;
            SircRCNNuip sircRcnNuipLaContrayente = null;
            SircRCNNip sircNipElContrayente = null;
            SircRCNNip sircNipLaContrayente = null;
            if (elContrayenteEncontrado != null) {
                if (elContrayenteEncontrado instanceof Ani) {
                    aniElContrayente = (Ani) elContrayenteEncontrado;
                    System.out.println("El contrayente encontrado--" + aniElContrayente.getANIApellido1());
                    if (aniElContrayente != null) {
                        if (aniElContrayente.getANISexo() != null) {
                            if (!aniElContrayente.getANISexo().equals(SEXO_MASCULINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoEL, sexoEl, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                if (elContrayenteEncontrado instanceof SircTI) {
                    sircTiElContrayente = (SircTI) elContrayenteEncontrado;
                    System.out.println("El contrayente encontrado--" + sircTiElContrayente.getApellido1());
                    if (sircTiElContrayente != null) {
                        if (sircTiElContrayente.getSexo() != null) {
                            if (!sircTiElContrayente.getSexo().equals(SEXO_MASCULINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoEL, sexoEl, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!");
                        }
                    }
                }
                if (elContrayenteEncontrado instanceof Rcn) {
                    rcnElContrayente = (Rcn) elContrayenteEncontrado;
                    System.out.println("El contrayente encontrado--" + rcnElContrayente.getNombreCompletoInscrito());
                    if (rcnElContrayente != null) {
                        if (rcnElContrayente.getSexo() != null) {
                            if (!rcnElContrayente.getSexo().getDescripcion().equals(SEXO_MASCULINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoEL, sexoEl, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                if (elContrayenteEncontrado instanceof SircRCNNuip) {
                    sircRcnNuipElContrayente = (SircRCNNuip) elContrayenteEncontrado;
                    System.out.println("El contrayente encontrado--" + sircRcnNuipElContrayente.getApellido1());
                    if (sircRcnNuipElContrayente != null) {
                        if (sircRcnNuipElContrayente.getSexo() != null) {
                            if (!sircRcnNuipElContrayente.getSexo().equals(SEXO_MASCULINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoEL, sexoEl, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!");
                        }
                    }
                }
                if (elContrayenteEncontrado instanceof SircRCNNip) {
                    sircNipElContrayente = (SircRCNNip) elContrayenteEncontrado;
                    System.out.println("El contrayente encontrado--" + sircNipElContrayente.getApellido1());
                    if (sircNipElContrayente != null) {
                        if (sircNipElContrayente.getSexo() != null) {
                            if (!sircNipElContrayente.getSexo().equals(SEXO_MASCULINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoEL, sexoEl, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoEL);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                observacionesBean.eliminarObservacionRCM(observacion212, noEncontradoEl);
            } else {
                if (!noSeguirEl) {
                    if (rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                            || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                            || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(REGISTRO_CIVIL)) {
                        observacionesBean.agregarObservacionRCM(observacion212, noEncontradoEl, comentarioNoEncontrado, true, false);
                    } else {
                        observacionesBean.eliminarObservacionRCM(observacion212, noEncontradoEl);
                    }
                }
            }

            if (laContrayenteEncontrada != null) {
                if (laContrayenteEncontrada instanceof Ani) {
                    aniLaContrayente = (Ani) laContrayenteEncontrada;
                    System.out.println("La contrayente enconrada---" + aniLaContrayente.getANIApellido1());
                    if (aniLaContrayente != null) {
                        if (aniLaContrayente.getANISexo() != null) {
                            if (!aniLaContrayente.getANISexo().equals(SEXO_FEMENINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoLa, sexoLa, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoLa);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                if (laContrayenteEncontrada instanceof SircTI) {
                    sircTiLaContrayente = (SircTI) laContrayenteEncontrada;
                    System.out.println("La contrayente enconrada---" + sircTiLaContrayente.getApellido1());
                    if (sircTiLaContrayente != null) {
                        if (sircTiLaContrayente.getSexo() != null) {
                            if (!sircTiLaContrayente.getSexo().equals(SEXO_FEMENINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoLa, sexoLa, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoLa);
                            }
                        } else {
                            System.out.println("El sexo en NULO!!!");
                        }
                    }
                }
                if (laContrayenteEncontrada instanceof Rcn) {
                    rcnLaContrayente = (Rcn) laContrayenteEncontrada;
                    System.out.println("La contrayente enconrada---" + rcnLaContrayente.getNombreCompletoInscrito());
                    if (rcnLaContrayente != null) {
                        if (rcnLaContrayente.getSexo() != null) {
                            if (!rcnLaContrayente.getSexo().getDescripcion().equals(SEXO_FEMENINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoLa, sexoLa, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoLa);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                if (laContrayenteEncontrada instanceof SircRCNNuip) {
                    sircRcnNuipLaContrayente = (SircRCNNuip) laContrayenteEncontrada;
                    System.out.println("La contrayente enconrada---" + sircRcnNuipLaContrayente.getApellido1());
                    if (sircRcnNuipLaContrayente != null) {
                        if (sircRcnNuipLaContrayente.getSexo() != null) {
                            if (!sircRcnNuipLaContrayente.getSexo().equals(SEXO_FEMENINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoLa, sexoLa, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoLa);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                if (laContrayenteEncontrada instanceof SircRCNNip) {
                    sircNipLaContrayente = (SircRCNNip) laContrayenteEncontrada;
                    System.out.println("La contrayente enconrada---" + sircNipLaContrayente.getApellido1());
                    if (sircNipLaContrayente != null) {
                        if (sircNipLaContrayente.getSexo() != null) {
                            if (!sircNipLaContrayente.getSexo().equals(SEXO_FEMENINO)) {
                                observacionesBean.agregarObservacionRCM(observacion212, campoLa, sexoLa, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(observacion212, campoLa);
                            }
                        } else {
                            System.out.println("El sexo es NULO!!!");
                        }
                    }
                }
                observacionesBean.eliminarObservacionRCM(observacion212, noEncontradoLa);
            } else {
                if (!noSeguirElla) {
                    if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                            || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                            || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(REGISTRO_CIVIL)) {
                        observacionesBean.agregarObservacionRCM(observacion212, noEncontradoLa, comentarioNoEncontrado, true, false);
                    } else {
                        observacionesBean.eliminarObservacionRCM(observacion212, noEncontradoLa);
                    }
                }
            }
            String[] datosElContrayente = new String[4];
            String[] datosLaContrayente = new String[4];
            Date[] fechasNacimiento = new Date[2];
            if (aniElContrayente != null) {
                datosElContrayente[0] = aniElContrayente.getANIApellido1();
                datosElContrayente[1] = aniElContrayente.getANIApellido2();
                datosElContrayente[2] = aniElContrayente.getANINombre1();
                datosElContrayente[3] = aniElContrayente.getANINombre2();
                fechasNacimiento[0] = aniElContrayente.getANIFchNacimiento();
            }
            if (aniLaContrayente != null) {
                datosLaContrayente[0] = aniLaContrayente.getANIApellido1();
                datosLaContrayente[1] = aniLaContrayente.getANIApellido2();
                datosLaContrayente[2] = aniLaContrayente.getANINombre1();
                datosLaContrayente[3] = aniLaContrayente.getANINombre2();
                fechasNacimiento[1] = aniLaContrayente.getANIFchNacimiento();
            }
            if (sircTiElContrayente != null) {
                datosElContrayente[0] = sircTiElContrayente.getApellido1();
                datosElContrayente[1] = sircTiElContrayente.getApellido2();
                datosElContrayente[2] = sircTiElContrayente.getNombre1();
                datosElContrayente[3] = sircTiElContrayente.getNombre2();
                fechasNacimiento[0] = sircTiElContrayente.getFechaNacimiento();
            }
            if (sircTiLaContrayente != null) {
                datosLaContrayente[0] = sircTiLaContrayente.getApellido1();
                datosLaContrayente[1] = sircTiLaContrayente.getApellido2();
                datosLaContrayente[2] = sircTiLaContrayente.getNombre1();
                datosLaContrayente[3] = sircTiLaContrayente.getNombre2();
                fechasNacimiento[1] = sircTiLaContrayente.getFechaNacimiento();
            }
            if (rcnElContrayente != null) {
                datosElContrayente[0] = rcnElContrayente.getPrimerApellidoInscrito();
                datosElContrayente[1] = rcnElContrayente.getSegundoApellidoInscrito();
                datosElContrayente[2] = rcnElContrayente.getPrimerNombreInscrito();
                datosElContrayente[3] = rcnElContrayente.getSegundoNombreInscrito();
                fechasNacimiento[0] = rcnElContrayente.getFechaNacimientoInscrito();
            }
            if (rcnLaContrayente != null) {
                datosLaContrayente[0] = rcnLaContrayente.getPrimerApellidoInscrito();
                datosLaContrayente[1] = rcnLaContrayente.getSegundoApellidoInscrito();
                datosLaContrayente[2] = rcnLaContrayente.getPrimerNombreInscrito();
                datosLaContrayente[3] = rcnLaContrayente.getSegundoNombreInscrito();
                fechasNacimiento[1] = rcnLaContrayente.getFechaNacimientoInscrito();
            }
            if (sircRcnNuipElContrayente != null) {
                datosElContrayente[0] = sircRcnNuipElContrayente.getApellido1();
                datosElContrayente[1] = sircRcnNuipElContrayente.getApellido2();
                datosElContrayente[2] = sircRcnNuipElContrayente.getNombre1();
                datosElContrayente[3] = sircRcnNuipElContrayente.getNombre2();
                fechasNacimiento[0] = sircRcnNuipElContrayente.getFechaNacimiento();
            }
            if (sircRcnNuipLaContrayente != null) {
                datosLaContrayente[0] = sircRcnNuipLaContrayente.getApellido1();
                datosLaContrayente[1] = sircRcnNuipLaContrayente.getApellido2();
                datosLaContrayente[2] = sircRcnNuipLaContrayente.getNombre1();
                datosLaContrayente[3] = sircRcnNuipLaContrayente.getNombre2();
                fechasNacimiento[1] = sircRcnNuipLaContrayente.getFechaNacimiento();
            }
            if (sircNipElContrayente != null) {
                datosElContrayente[0] = sircNipElContrayente.getApellido1();
                datosElContrayente[1] = sircNipElContrayente.getApellido2();
                datosElContrayente[2] = sircNipElContrayente.getNombre1();
                datosElContrayente[3] = sircNipElContrayente.getNombre2();
                fechasNacimiento[0] = sircNipElContrayente.getFechaNacimiento();
            }
            if (sircNipLaContrayente != null) {
                datosLaContrayente[0] = sircNipLaContrayente.getApellido1();
                datosLaContrayente[1] = sircNipLaContrayente.getApellido2();
                datosLaContrayente[2] = sircNipLaContrayente.getNombre1();
                datosLaContrayente[3] = sircNipLaContrayente.getNombre2();
                fechasNacimiento[1] = sircNipLaContrayente.getFechaNacimiento();
            }
            try {
                if (elContrayenteEncontrado != null || laContrayenteEncontrada != null) {
                    alimentarDatosContrayentes(datosElContrayente, datosLaContrayente, fechasNacimiento);
                } else {
                    if (!noSeguirEl) {
                        rcmNuevo.setPrimerApellidoContrayente(null);
                        rcmNuevo.setSegundoApellidoContrayente(null);
                        rcmNuevo.setPrimerNombreContrayente(null);
                        rcmNuevo.setSegundoNombreContrayente(null);
                        rcmNuevo.setFechaNacElContrayente(null);
                        setFechaNacimientoElContrayente(null);
                    }
                    if (!noSeguirElla) {
                        rcmNuevo.setPrimerApellidoDeLaContrayente(null);
                        rcmNuevo.setSegundoApellidoDeLaContrayente(null);
                        rcmNuevo.setPrimerNombreDeLaContrayente(null);
                        rcmNuevo.setSegundoNombreDeLaContrayente(null);
                        rcmNuevo.setFechaNacLaContrayente(null);
                        setFechaNacimientoLaContrayente(null);
                    }
                }
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
    }

    //</editor-fold>
    //<editor-fold desc="Traer tipo documento" defaultstate="collapsed">
    /**
     * Metodo que trae el tipo de documento sin informacion y lo asigna a el
     * tipo de documento de los contrayentes
     */
    public void obtenerClaseDocYAsignarAContrayentes() {
        //Establecer la clase de documento como "Sin Informacion"
        ClaseDoc claseDocSI = postgrabacionRCMConsultasBean.obtenerClaseDocPorCodigo(DOCUMENTO_SIN_INFORMACION);
        rcmNuevo.setClaseDocContrayente(claseDocSI);
        rcmNuevo.setClaseDocDeLaContrayente(claseDocSI);
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="reiniciar campos">
    /**
     * Reinicia los campos de este controlador
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se valida si el webs service del sistema SIRC esta activo y en caso
     * afirmativo muestra el campo Fecha de Celebración.</li>
     * </ul>
     * <p>José Polo - 2017-11-25.</p>
     */
    public void reiniciarCampos() {
        try {
            if (IS_WEB_SERVICE_ON_OFF.equals(ClienteWSUtilities.WS_ON)) {
                renderFechaCelebracion = true;
            }
            rcmNuevo = new Rcm();
            pestanaActiva = 0;
            deshabilitarBotonAceptar = true;
            renderSeleccionOpcion = navegacionReemplazoRCMBean == null || navegacionReemplazoRCMBean.getOrigen() == null;
            renderSeleccionOpcionReemplazo = navegacionReemplazoRCMBean == null || navegacionReemplazoRCMBean.getOrigen() == null;
            renderFormularioTomoFolioYContrayentes = (navegacionReemplazoRCMBean != null && navegacionReemplazoRCMBean.getOpcionSeleccionada() == 2);
            renderSeleccionOficina = false;
            deshabilitarCamposSerial = false;
            deshabilitarCamposTomoFolio = false;
            renderFormularioPrincipal = false;
            registroSeleccionado = false;
            isReemplazarOtro = false;
            renderFormularioTomaSerialYContrayentes = (navegacionReemplazoRCMBean != null && navegacionReemplazoRCMBean.getOpcionSeleccionada() == 1);
            numeroDocumentoElContrayenteObligatorio = true;
            numeroDocumentoLaContrayenteObligatorio = true;
            numeroDocumentoDenuncianteObligatorio = true;
            observacionesAsignadas = new ArrayList<ObservacionesRCM>();
            renderNumeroDocumentoTomoFolioDenunciante = false;
            renderNumeroDocumentoTomoFolioElContrayente = false;
            renderNumeroDocumentoTomoFolioLaContrayente = false;
            renderUbicacionEntidadCapitulaciones = false;
            renderTipoDocumentoDeclaranteJuridico = false;
            renderNotaDivorcioElContrayente = false;
            renderNotaDivorcioLaContrayente = false;
            renderDataTable = false;
            renderContrayentesReemplazo = false;
            renderContrayentesReemplazo2 = false;
            renderContrayentesReemplazo3 = false;
            renderCamposOficina = false;
            renderTableSirc = false;
            renderDialogo = true;
            renderNumDocAntecedente = false;
            renderTituloSerial = true;
            renderHijoRequerido = true;
            renderIndexSerial = false;
            registrosEncontrados = null;
            registrosEncontradosSirc = null;
            guardarParaReemplazo = null;
            guardarParaReemplazoSirc = null;
            claseDocContrayenteValido = false;
            claseDocLaContrayenteValido = false;
            renderBotonAceptarTomaSerial = false;
            renderTextoReemplazo = false;
            fechaParaReemplazo = null;
            renderExpedicion = navegacionReemplazoRCMBean != null && navegacionReemplazoRCMBean.getOrigen() != null && navegacionReemplazoRCMBean.getOrigen().equals("EXPEDICION");
            renderReemplazo = navegacionReemplazoRCMBean != null && navegacionReemplazoRCMBean.getOrigen() != null && navegacionReemplazoRCMBean.getOrigen().equals("REEMPLAZO");
            rcmNuevo.setHijosLegitimos(new ArrayList<HijoLegitimo>());
            verificacionFirmasSeleccionadasList = new ArrayList<String>();
            notasAgregadasDocumentoAcredita = new ArrayList<String>();
            notasAgregadasDenuncianteJuridico = new ArrayList<String>();
            Oficina oficinaCapitulaciones = new Oficina();
            oficinaCapitulaciones.setPais(new Pais());
            oficinaCapitulaciones.setDepto(new Depto());
            rcmNuevo.setEntidadCapitulaciones(oficinaCapitulaciones);
            rcxDataModelList = new ArrayList<RcXDataModel>();
            origen = navegacionReemplazoRCMBean.getOrigen();
            opcionSeleccionada = navegacionReemplazoRCMBean.getOpcionSeleccionada();
            navegacionReemplazoRCMBean.reiniciarCampos();
            listaHijos = new ArrayList<HijoLegitimo>();

            alimentarTiposDocumento();
            inicializarEdicionSeriales();

        } catch (Exception ex) {
            Logger.getLogger(PostGrabarExpedirRCMBean.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    //</editor-fold>
    //<editor-fold desc="inicializarEdicionSeriales" defaultstate="collapsed">
    /**
     * Metodo que inicia el sistema edicion de seriales en rcm, carga los datos
     * de el rcm a editar o reemplazar
     */
    public void inicializarEdicionSeriales() {
        if (edicionSerialesSessionBean.getRcxSeleccionado() != null
                && edicionSerialesSessionBean.getRcxSeleccionado().getRcm() != null) {
            Rcm rcmAEditar = edicionSerialesSessionBean.getRcxSeleccionado().getRcm();
            if (rcmAEditar != null) {

                //Cargar las observaciones del registro a editar 
                List<ObservacionesRCM> observacionesEncontradas = edicionSerialesSessionBean.getObservacionesRCM();
                observacionesBean.setObservacionesRCMList(observacionesEncontradas);

                if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                    System.out.println("######################### Esta en Edicion");

                    verificarOrigenRegistroPost(rcmAEditar.getOrigenRegistroPost());

                    //Si es "Solo Editar"...
                    if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                        //Si el registro a editar es de PostGrabacion Inscripcion...
                        if (edicionSerialesSessionBean.esPostGrabacionnInscripcion()) {
                            //Si el registro a editar fue almacenado por Serial...
                            if (navegacionReemplazoRCMBean.getOpcionSeleccionada() == 1) {
                                mostrarExpedicionPorSerial();
                            }
                            //Si el registro a editar fue almacenado por Tomo y Folio...
                            if (navegacionReemplazoRCMBean.getOpcionSeleccionada() == 2) {
                                mostrarExpedicionPorTomoYFolio();
                            }
                        }
                        //Si el registro a editar es de PostGrabacion Reemplazo...
                        if (edicionSerialesSessionBean.esPostGrabacionnReemplazo()) {
                            mostrarReemplazoPorSerial();
                        }
                        //Cargar los datos en la interfaz
                        cargarDatosAElFormulario(rcmAEditar.getIdRCM());
                        edicionSerialesSessionBean.setRcxSeleccionado(null);
                    } else { //Si se elige "Cambiar el Registro A Reemplazar"
                        isReemplazarOtro = true;
                        mostrarCambiarRegisrtroAReemplazar();
                        //Cargar los datos en la interfaz
                        cargarDatosAElFormulario(rcmAEditar.getIdRCM());
                        //Limipiar el serial y la fecha de inscripcion
                        rcmNuevo.setSerial(null);
                        fechaInscripcion = null;
                    }
                }
            }
        } else {
            edicionSerialesSessionBean.setEstaEnEdicion(false);
            edicionSerialesSessionBean.setReemplazarOtroRegistro(false);
        }

    }

    //</editor-fold>
    // <editor-fold desc="Verificar Origen Registro Post" defaultstate="collapsed">
    /**
     * Verifica el origen del registro a editar, selecciona la opcion de
     * postgrabacion adecuada y la inhabilita para que no pueda ser modificada
     *
     * @param origenRegistroPost Codigo del origen del registro
     */
    public void verificarOrigenRegistroPost(String origenRegistroPost) {
        if (origenRegistroPost != null) {
            if (origenRegistroPost.equals(PropertyGetter.getConfigProperty("ORIGEN_TOMO_Y_FOLIO"))) {
                navegacionReemplazoRCMBean.setOpcionSeleccionada(2);
            } else {
                navegacionReemplazoRCMBean.setOpcionSeleccionada(1);
            }
        } else {
            navegacionReemplazoRCMBean.setOpcionSeleccionada(1);
        }
    }
    // </editor-fold>

    //<editor-fold desc="expedicion por serial" defaultstate="collapsed">
    /**
     * Muestra la pantalla de Expedicion por Serial
     *
     */
    public void mostrarExpedicionPorSerial() {
        renderSeleccionOpcion = false;
        navegacionReemplazoRCMBean.setOpcionSeleccionada(1);
        sorSeleccionOpcionListener();
        renderFormularioTomoFolioYContrayentes = false;
        renderFormularioTomaSerialYContrayentes = true;
        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcionReemplazo = false;
        navegacionReemplazoRCMBean.setOrigen("EXPEDICION");
        renderExpedicion = true;
    }

    //</editor-fold>
    //<editor-fold desc="expedicion por tomo y folio" defaultstate="collapsed">
    /**
     * Muestra la pantalla de Expedicion por Serial
     *
     */
    public void mostrarExpedicionPorTomoYFolio() {
        renderSeleccionOpcion = false;
        navegacionReemplazoRCMBean.setOpcionSeleccionada(2);
        sorSeleccionOpcionListener();
        renderFormularioTomoFolioYContrayentes = true;
        renderFormularioTomaSerialYContrayentes = false;
        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcionReemplazo = false;
        navegacionReemplazoRCMBean.setOrigen("EXPEDICION");
        renderExpedicion = true;
    }

    //</editor-fold>
    //<editor-fold desc="reemplazo por serial" defaultstate="collapsed">
    /**
     * Muestra la pantalla de Reemplazo por Serial
     *
     */
    public void mostrarReemplazoPorSerial() {
        renderSeleccionOpcion = false;
        navegacionReemplazoRCMBean.setOpcionSeleccionada(1);
        sorSeleccionOpcionListener();
        renderFormularioTomoFolioYContrayentes = false;
        renderFormularioTomaSerialYContrayentes = true;
        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcionReemplazo = false;
        navegacionReemplazoRCMBean.setOrigen("REEMPLAZO");
        renderReemplazo = false;
        renderExpedicion = false;
        renderContrayentesReemplazo = true;
    }
    //</editor-fold>

    //<editor-fold desc="Cambiar el registro a reemplazar" defaultstate="collapsed">
    /**
     * Muestra la pantalla de Reemplazo por Serial
     *
     */
    public void mostrarCambiarRegisrtroAReemplazar() {
        renderSeleccionOpcion = false;
        navegacionReemplazoRCMBean.setOpcionSeleccionada(1);
        sorSeleccionOpcionListener();
        renderFormularioTomoFolioYContrayentes = false;
        renderFormularioTomaSerialYContrayentes = true;
        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcionReemplazo = false;
        navegacionReemplazoRCMBean.setOrigen("REEMPLAZO");
        renderExpedicion = false;
        renderContrayentesReemplazo = false;
        renderReemplazo = true;

    }
    //</editor-fold>

    //<editor-fold desc="Cambiar valores en campos" defaultstate="collapsed">
    /**
     * Metodo que valida los cambios en el tipo de declarante natural.
     */
    public void cambiosEnDenunciante() {
        Integer idObservacion = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
        if (rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(REGISTRO_CIVIL)) {
            if (rcmNuevo.getPrimerApellidoDenunciante() == null) {
                rcmNuevo.setPrimerApellidoDenunciante(" ");
            }
            if (rcmNuevo.getSegundoApellidoDenunciante() == null) {
                rcmNuevo.setSegundoApellidoDenunciante(" ");
            }
            if (rcmNuevo.getPrimerNombreDenunciante() == null) {
                rcmNuevo.setPrimerNombreDenunciante(" ");
            }
            if (rcmNuevo.getSegundoNombreDenunciante() == null) {
                rcmNuevo.setSegundoNombreDenunciante(" ");
            }
            if (nombreD1 != null && nombreD1.length() > 0) {
                if (!rcmNuevo.getPrimerNombreDenunciante().equals(nombreD1)) {
                    StringBuilder comentario = new StringBuilder();
                    comentario.append(nombreD1);
                    comentario.append(" cambiado por ");
                    comentario.append(rcmNuevo.getPrimerNombreDenunciante());
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE()));
                    observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE()), comentario.toString(), true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE()));
                }
            }
            if (nombreD2 != null && nombreD2.length() > 0) {
                if (!rcmNuevo.getSegundoNombreDenunciante().equals(nombreD2)) {
                    StringBuilder comentario = new StringBuilder();
                    comentario.append(nombreD2);
                    comentario.append(" cambiado por ");
                    comentario.append(rcmNuevo.getSegundoNombreDenunciante());
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE()));
                    observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE()), comentario.toString(), true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE()));
                }
            }
            if (apellidoD1 != null && apellidoD1.length() > 0) {
                if (!rcmNuevo.getPrimerApellidoDenunciante().equals(apellidoD1)) {
                    StringBuilder comentario = new StringBuilder();
                    comentario.append(apellidoD1);
                    comentario.append(" cambiado por ");
                    comentario.append(rcmNuevo.getPrimerApellidoDenunciante());
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE()));
                    observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE()), comentario.toString(), true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE()));
                }
            }
            if (apellidoD2 != null && apellidoD2.length() > 0) {
                if (!rcmNuevo.getSegundoApellidoDenunciante().equals(apellidoD2)) {
                    StringBuilder comentario = new StringBuilder();
                    comentario.append(apellidoD2);
                    comentario.append(" cambiado por ");
                    comentario.append(rcmNuevo.getSegundoApellidoDenunciante());
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE()));
                    observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE()), comentario.toString(), true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE()));
                }
            }
        } else {
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE()));
        }
    }

    /**
     * Metodo que agrega observacion cuando se cambia el valor en cualquier
     * campo traido en el rcm antiguo de post grabacion reemplazo rcm.
     */
    public void cambioDeValorEnCampoListener() {
//        System.out.println("ENTRA EN cambioDeValorEnCampoListener; valorAntiguo: " + valorAntiguo + ", valorNuevo: " + valorNuevo + ", idCampo:" + idCampo);
//        if (valorAntiguo != null && valorAntiguo.length() > 0) {
        Integer idObservacion = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
        if (rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(REGISTRO_CIVIL)) {

            if (rcmNuevo.getPrimerNombreContrayente() == null) {
                rcmNuevo.setPrimerNombreContrayente(" ");
            }
            if (rcmNuevo.getSegundoNombreContrayente() == null) {
                rcmNuevo.setSegundoNombreContrayente(" ");
            }
            if (rcmNuevo.getPrimerApellidoContrayente() == null) {
                rcmNuevo.setPrimerApellidoContrayente(" ");
            }
            if (rcmNuevo.getSegundoApellidoContrayente() == null) {
                rcmNuevo.setSegundoApellidoContrayente(" ");
            }

            if (!rcmNuevo.getPrimerNombreContrayente().equals(nombreEl1)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(nombreEl1);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getPrimerNombreContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE()));
            }
//        if ( > 0) {
            if (!rcmNuevo.getSegundoNombreContrayente().equals(nombreEl2)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(nombreEl2);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getSegundoNombreContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE()));
            }
//        }
//        if (apellidoEl1 != null && apellidoEl1.length() > 0) {
            if (!rcmNuevo.getPrimerApellidoContrayente().equals(apellidoEl1)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(apellidoEl1);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getPrimerApellidoContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE()));
            }
//        }
//        if (apellidoEl2 != null && apellidoEl2.length() > 0) {
            if (!rcmNuevo.getSegundoApellidoContrayente().equals(apellidoEl2)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(apellidoEl2);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getSegundoApellidoContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE()));
            }
            if (nacimientoEl != null) {
                if (fechaNacimientoElContrayente != null) {
                    String nacimiento1 = obtenerFechaFormateadaParaConsulta(fechaNacimientoElContrayente.getFechaDate());
                    if (nacimiento1 != null) {
                        if (!nacimiento1.equals(nacimientoEl)) {
                            StringBuilder comentario = new StringBuilder();
                            comentario.append(nacimientoEl);
                            comentario.append(" cambiado por ");
                            comentario.append(nacimiento1);
                            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE()));
                            observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE()), comentario.toString(), true, false);
                        } else {
                            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE()));
                        }
                    }
                }
            }
        }
//        }
//        if (nombreLa1 != null && nombreLa1.length() > 0) {
        if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(REGISTRO_CIVIL)) {
            if (rcmNuevo.getPrimerNombreDeLaContrayente() == null) {
                rcmNuevo.setPrimerNombreDeLaContrayente(" ");
            }
            if (rcmNuevo.getSegundoNombreDeLaContrayente() == null) {
                rcmNuevo.setSegundoNombreDeLaContrayente(" ");
            }
            if (rcmNuevo.getPrimerApellidoDeLaContrayente() == null) {
                rcmNuevo.setPrimerApellidoDeLaContrayente(" ");
            }
            if (rcmNuevo.getSegundoApellidoDeLaContrayente() == null) {
                rcmNuevo.setSegundoApellidoDeLaContrayente(" ");
            }
            if (!rcmNuevo.getPrimerNombreDeLaContrayente().equals(nombreLa1)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(nombreLa1);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getPrimerNombreDeLaContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE()));
            }
//        }
//        if (nombreLa2 != null && nombreLa2.length() > 0) {
            if (!rcmNuevo.getSegundoNombreDeLaContrayente().equals(nombreLa2)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(nombreLa2);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getSegundoNombreDeLaContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE()));
            }
//        }
//        if (apellidoLa1 != null && apellidoLa1.length() > 0) {
            if (!rcmNuevo.getPrimerApellidoDeLaContrayente().equals(apellidoLa1)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(apellidoLa1);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getPrimerApellidoDeLaContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE()));
            }
//        }
//        if (apellidoLa2 != null && apellidoLa2.length() > 0) {
            if (!rcmNuevo.getSegundoApellidoDeLaContrayente().equals(apellidoLa2)) {
                StringBuilder comentario = new StringBuilder();
                comentario.append(apellidoLa2);
                comentario.append(" cambiado por ");
                comentario.append(rcmNuevo.getSegundoApellidoDeLaContrayente());
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE()));
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE()), comentario.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE()));
            }
//        }

            if (nacimientoElla != null) {
                if (fechaNacimientoLaContrayente != null) {
                    String nacimiento = obtenerFechaFormateadaParaConsulta(fechaNacimientoLaContrayente.getFechaDate());
                    if (nacimiento != null) {
                        if (!nacimiento.equals(nacimientoElla)) {
                            StringBuilder comentario = new StringBuilder();
                            comentario.append(nacimientoElla);
                            comentario.append(" cambiado por ");
                            comentario.append(nacimiento);
                            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE()));
                            observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE()), comentario.toString(), true, false);
                        } else {
                            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE()));
                        }
                    }
                }
            }
        }
    }

    /**
     * Metodo que agrega observacion cuando se cambia la fecha en los campos con
     * fechas traido en el rcm antiguo de post grabacion reemplazo rcm.
     */
    public void cambioDeFechaEnCampoListener(FechaInvalidaDataModel valorAntiguo, FechaInvalidaDataModel valorNuevo, String idCampo) {
        if (!renderExpedicion) {
            Integer idObservacion = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
            String comentarioObservacion = PropertyGetter.getLanguegeProperty("comunes.cambioencamporcm");
            if (!valorAntiguo.equals(valorNuevo)) {
                observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(idCampo), comentarioObservacion, true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(idCampo));
            }
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Observaciones y notas">
    //<editor-fold desc="alimentar observaciones generales" defaultstate="collapsed">
    /**
     * Metodo que laimenta las observaciones generales de el sistema
     */
    public void alimentarObservacionesBean() {
        List<Integer> observacionesCod = new ArrayList<Integer>();
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FECHA_INSCRIPCION")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DECLARANTE")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FIRMA_DEL_FUNCIONARIO_NO_AUTORIZADO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO)")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_CAMPO(S)_DEL_REGISTRO_ILEGIBLE(S)")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO_SIN_ANOMALIA)")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO")));
        observacionesCod.add(Integer.parseInt(PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA")));
        observacionesBean.setObservacionesList(observacionesBean.obtenerObservaciones(observacionesCod));
    }
    //</editor-fold>

    // <editor-fold desc="Alimentar Observaciones Bean" defaultstate="collapsed">
    /**
     * Metodo que alimenta las observaciones generales que aparecen en el
     * dialogo de observaciones
     */
    public void inicializarListaObservaciones() {
        List<Integer> observacionesCod = new ArrayList<Integer>();
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_SIN_ANOMALIA()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()));
        observacionesBean.setObservacionesList(observacionesBean.obtenerObservaciones(observacionesCod));
    }
    // </editor-fold>

    /**
     * Metodo que adjunta las observaciones a la lista desplegable
     */
    public void adjuntarObservaciones() {
        UIComponent component = UIComponent.getCurrentComponent(FacesContext.getCurrentInstance());
        System.out.println(component.getId());
    }

    /**
     * Metodo que asigna la observacion a el tipo de antecedente
     *
     */
    public void metodoCuandoSeleccionoTipoAntecedenteListener() {
        codTipoDocAntecedente = rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente();
        notasBean.inicializarNotasRCM(TIPO_REGISTRO_MATRIMONIO, TIPO_EVENTO_POSTGRABACION_INSCRIPCION, codTipoDocAntecedente);
        renderNumDocAntecedente();
        agregarObservacionDocumentoAntecedenteListener();
    }

    /**
     * Metodo que asigna observacion a tipo de documento antecedente en caso de
     * ser "sin informacion u otro"
     */
    public void agregarObservacionDocumentoAntecedenteListener() {
        if ((PropertyGetter.getConfigProperty("SIN_INFORMACION").equals(rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente()))
                || (PropertyGetter.getConfigProperty("OTRO").equals(rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente()))) {
            System.out.println("Otro o si  :" + rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente());
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_TIPO_DOC_ANTEDENTE()), "Tipo de documento no idoneo", true, true);
        } else {
            observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_TIPO_DOC_ANTEDENTE()), true);
        }

    }

    /**
     * Metodo que asigna las notas a reemplazo
     *
     */
    public void metodoCuandoSeleccionoTipoAntecedenteReemplazoListener() {
        codTipoDocAntecedente = rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente();
        notasBean.inicializarNotasRCMReemplazo(TIPO_REGISTRO_MATRIMONIO, TIPO_EVENTO_POSTGRABACION_REEMPLAZO, codTipoDocAntecedente);
        renderNumDocAntecedente();
        agregarObservacionDocumentoAntecedenteListener();

    }

    /**
     * Método ejecutado al accionar el botón "Acpetar" del diálogo de selección
     * de opción te tipo de registro
     *
     * @return
     */
    public String btAceptarSeleccionListener() {
        renderFormularioTomoFolioYContrayentes = opcionSeleccionada == 2;
        renderFormularioTomaSerialYContrayentes = opcionSeleccionada == 1;
        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcion = false;
        navegacionReemplazoRCMBean.setOrigen("EXPEDICION");
        return "postgrabarExpedicionRCM?faces-redirect=true";
    }

    /**
     * Elimina las notas que ya se han asignado a un campo
     *
     * @param notasAgregadas El arreglo con las notas agregadas
     */
    public void eliminarNotasDuplicadasEnCampo(List<String> notasAgregadas) {
        if (rcmNuevo.getNotas() != null) {
            if (notasAgregadas != null && !notasAgregadas.isEmpty()) {
                for (String n : notasAgregadas) {
                    if (rcmNuevo.getNotas().contains(n)) {
                        rcmNuevo.setNotas(rcmNuevo.getNotas().replace(n, ""));
                    }
                    if (rcmNuevo.getNotasIRG().contains(n)) {
                        rcmNuevo.setNotasIRG(rcmNuevo.getNotasIRG().substring(0, rcmNuevo.getNotasIRG().lastIndexOf(n)));
                    }
                }
            }
        }
        if (notasAgregadas != null) {
            notasAgregadas.clear();
        }
    }

    /**
     * Metodo que asigna el la observacion cuando el registro es de tipo tomo y
     * folio.
     */
    public void agregarNotaTomoYFolio() {
        if (rcmNuevo.getTomo() != null && rcmNuevo.getFolio() != null) {
            String tomo = rcmNuevo.getTomo().toString();
            String folio = rcmNuevo.getFolio().toString();
            if (tomo != null && folio != null) {
                StringBuilder notaTomoYFolio = new StringBuilder();
                notaTomoYFolio.append("T:");
                notaTomoYFolio.append(tomo);
                notaTomoYFolio.append(",");
                notaTomoYFolio.append("F:");
                notaTomoYFolio.append(folio);
                observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCM_TOMO()), notaTomoYFolio.toString(), true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCM_TOMO()));
            }
        }
    }

    /**
     * Metodo que valida si la nota tiene firma
     */
    public void notaSinFirmaRCM() {
        if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasList() != null) {
            for (NotaConInfoAdicional notaSeleccionada : notasBean.getNotasConInfoAdicionalRCMSeleccionadasList()) {
                if (!notaSeleccionada.isTieneFirma()) {
                    observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_NOTAS()), "Falta firma del funcionario en Nota", true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_NOTAS()));
                }
            }
        }

    }

    /**
     * Metodo que valida si la nota de reemplazo tiene firma
     */
    public void notaSinFirmaRCMReemplazo() {
        if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo() != null) {
            for (NotaConInfoAdicional notaSeleccionada : notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo()) {
                if (!notaSeleccionada.isTieneFirma()) {
                    observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_NOTAS_IRG()), "Falta firma del funcionario en Nota", true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_NOTAS_IRG()));
                }
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Agregar ceros a documentos">
    /**
     *
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.
     *
     * @param serial Serial a evaluar.
     * @return serial con ceros a la izquierda.
     */
    public String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }
        return str + serial;
    }

    /**
     * Metodo que asigana los ceros a la izquierda a el numero de documento del
     * y la contrayente.
     */
    public void agregarCerosADocumentos() {
        if (rcmNuevo.getNumDocContrayente() != null) {
            String documentoElConCeros = getSerialSIRC(rcmNuevo.getNumDocContrayente());
            rcmNuevo.setNumDocContrayente(documentoElConCeros);
            System.out.println("Numero de documento contrayente" + rcmNuevo.getNumDocContrayente());
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null) {
            String documentoEllaConCeros = getSerialSIRC(rcmNuevo.getNumDocDeLaContrayente());
            rcmNuevo.setNumDocDeLaContrayente(documentoEllaConCeros);
            System.out.println("Numero la contrayente" + rcmNuevo.getNumDocDeLaContrayente());
        }
        if (rcmNuevo.getNumDocDeclarante() != null) {
            String documunetoDeclaranteConCeros = getSerialSIRC(rcmNuevo.getNumDocDeclarante());
            rcmNuevo.setNumDocDeclarante(documunetoDeclaranteConCeros);
            System.out.println("Numero del declarante" + rcmNuevo.getNumDocDeclarante());
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Botones guardar Expedicion y reemplazo">
    /**
     * Método que se ejecuta al accionar el botón de guardar de RCM
     */
    public void btGuardarRcmListener() {
        System.out.println("CONFIRMAR GUARDAR!!!!!!!");
        actualizarNotasRCM();
        agregarCerosADocumentos();
        notaSinFirmaRCM();
        try {
            guardarRcm();

        } catch (Exception ex) {
            Logger.getLogger(PostGrabarExpedirRCMBean.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que ejecuta la accion d eel boton reemplazo rcm
     */
    public void btGuardarRcmReemplazoListener() {
        System.out.println("CONFIRMAR GUARDAR REEMPLAZO!!!!!!!");
        actualizarNotasRCM();
        notaSinFirmaRCMReemplazo();
        if (rcmNuevo.getSerial() != null) {
            //Si esta en reemplazo

            //Si esta editando
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                //Si se va a reemplazar otro registro
                if (edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                    //Reactivar el registro reemplazado originalmente
                    edicionSerialesSessionBean.reactivarRcXReemplazadoErroneamente();
                    //Realizar el reemplazo
                    realizarReemplazo();
                }
            } else {
                //Realizar el reemplazo
                realizarReemplazo();
            }

            //Si esta editando
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                //Si NO se va a reemplazar otro registro (solo editar)
                if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                    try {
//                     Actualizar la nota "Reemplazado Por" en el registro reemplazado
                        actualizarNotaReemplazadoPor(rcmNuevo);
                        actualizarNotasRCM();
                        postgrabacionRCMConsultasBean.actualizarRCM(rcmNuevo);
                        try {
                            if (observacionesBean.getObservacionesRCMList() != null && !observacionesBean.getObservacionesRCMList().isEmpty()) {
                                for (ObservacionesRCM o : observacionesBean.getObservacionesRCMList()) {
                                    if (fechaInscripcion != null) {
                                        o.setFechaInscripcion(fechaInscripcion.getFechaDate());
                                    } else if (fechaCelebracionMatrimonio != null) {
                                        o.setFechaInscripcion(fechaCelebracionMatrimonio.getFechaDate());
                                    }
                                    o.setSerial(rcmNuevo.getSerial());
                                }
                                editarObservaciones(rcmNuevo);

                            }
                            persistirHijoLegitimo();
                        } catch (Exception ex) {
                            Logger.getLogger(PostGrabarExpedirRCMBean.class
                                    .getName()).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
                        }
                        mensajesBean.mostrarMensajeInformacion("Se han guardado los datos exitosamente");
                        abrirDialogoImprimirBorrador();
                    } catch (Exception ex) {
                        System.out.println("ERROR: No se pudo actualizar la nota del registro reemplazado");
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Registro No Almacenado", "EL registro RCM no tiene asignado un serial");
        }

    }

    /**
     * Metodo donde se reemplaza otro registro existente
     */
    public void realizarReemplazo() {
        try {
            agregarCerosADocumentos();
            guardarReemplazoRcm();
            actualizarRcmReemplazo();
            guardarEnActualizacionesSIRC();
            mensajesBean.mostrarMensajeInformacion("Se han guardado los datos exitosamente");
            abrirDialogoImprimirBorrador();
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo realizar el reemplazo");
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Navegacion">
    /**
     * Metod qu enos lleva al formulario principal de rcm, donde se llenana o
     * modifican los datos de el registro
     *
     * @param edicionSeriales, valida si esta en edicion de seriales
     */
    public void irAFormularioPrincipal(boolean edicionSeriales) {
        renderSeleccionOficina = false;
        renderFormularioTomaSerialYContrayentes = false;
        renderFormularioTomoFolioYContrayentes = false;
        renderDialogo = false;
        renderSeleccionOpcion = false;
        renderFormularioPrincipal = true;
        especificarOficinaBean.setOficinasFiltradas(null);
        if (!edicionSeriales) {
            rcmNuevo.setCodOficinaRCM(especificarOficinaBean.getOficinaDeRegistro());
        }
        especificarOficinaBean.setOficinaDeRegistro(null);
    }

    /**
     * Metod que nos regresa a la seleccion de tomo y folio o serial
     */
    public void volverASeleccionOpcion() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            try {
                FacesContext contex = FacesContext.getCurrentInstance();
                contex.getExternalContext().redirect("edicionRegistroCivil.xhtml");
            } catch (Exception e) {
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "INFORMACI&Oacute;N", "No se pudo direccionar a edicion de seriales");
            }
        } else if (renderExpedicion) {
            renderFormularioPrincipal = false;
            renderFormularioTomaSerialYContrayentes = false;
            renderFormularioTomoFolioYContrayentes = false;
            navegacionReemplazoRCMBean.setOpcionSeleccionada(0);
            opcionSeleccionada = 0;
            renderSeleccionOpcion = true;
        } else if (renderReemplazo || renderContrayentesReemplazo) {
            try {
                FacesContext contex = FacesContext.getCurrentInstance();
                contex.getExternalContext().redirect("postgrabarReemplazoRCM.xhtml");
            } catch (Exception e) {
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "INFORMACI&Oacute;N", "No se pudo direccionar a post reemplazo RCM");
            }
            renderFormularioPrincipal = false;
            renderFormularioTomaSerialYContrayentes = false;
            renderFormularioTomoFolioYContrayentes = false;
            navegacionReemplazoRCMBean.setOpcionSeleccionada(0);
            renderExpedicion = false;
            renderContrayentesReemplazo = false;
            opcionSeleccionada = 0;
            renderSeleccionOpcion = true;
        }
    }

    /**
     * Metod para regresar de la oficina a el formulario de serial o de tomo y
     * folio
     */
    public void volverDeOficinaListener() {
        if (opcionSeleccionada == 2) {
            volverDeOficinaAFormularioTomoYFolioLisener();
        } else if (opcionSeleccionada == 1) {
            renderIndexSerial = false;
            volverDeOficinaATomaSerialYCOntrayentesLisener();
        }

    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de tomo y folio
     */
    public void volverDeOficinaAFormularioTomoYFolio() {
        renderFormularioPrincipal = false;
        renderSeleccionOficina = false;
        renderFormularioTomoFolioYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de tomo y folio
     */
    public void volverDeOficinaAFormularioTomoYFolioReemplazo() {
        renderFormularioPrincipal = false;
        renderSeleccionOficina = false;
        renderExpedicion = false;
        renderContrayentesReemplazo = false;
        renderReemplazo = true;
        renderFormularioTomoFolioYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de tomo y folio
     */
    public void volverDeOficinaAFormularioTomoYFolioLisener() {
        renderFormularioPrincipal = false;
        renderSeleccionOficina = false;
        deshabilitarCamposTomoFolio = false;
        deshabilitarCamposSerial = false;
        renderTextoReemplazo = false;
        renderFormularioTomoFolioYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de tomo y folio
     */
    public void volverDeOficinaAFormularioTomoYFolioReemplazoLisener() {
        renderFormularioPrincipal = false;
        renderSeleccionOficina = false;
        deshabilitarCamposTomoFolio = false;
        deshabilitarCamposSerial = false;
        renderExpedicion = false;
        renderContrayentesReemplazo = false;
        renderFormularioTomoFolioYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de serial y contrayente
     */
    public void volverDeOficinaATomaSerialYCOntrayentes() {
        renderSeleccionOficina = false;
        renderFormularioPrincipal = false;
        renderFormularioTomaSerialYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de serial y contrayente
     */
    public void volverDeOficinaATomaSerialYCOntrayentesReemplazo() {
        renderSeleccionOficina = false;
        renderFormularioPrincipal = false;
        renderExpedicion = false;
        renderContrayentesReemplazo = false;
        renderReemplazo = false;
        renderFormularioTomaSerialYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de serial y contrayente
     */
    public void volverDeOficinaATomaSerialYCOntrayentesLisener() {
        renderSeleccionOficina = false;
        renderFormularioPrincipal = false;
        deshabilitarCamposSerial = false;
        renderFormularioTomaSerialYContrayentes = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de serial y contrayente
     */
    public void volverDeOficinaATomaSerialYCOntrayentesReemplazoLisener() {
        renderSeleccionOficina = false;
        renderFormularioPrincipal = false;
        deshabilitarCamposSerial = false;
        renderFormularioTomaSerialYContrayentes = true;
        renderExpedicion = false;
        renderContrayentesReemplazo = false;
        renderReemplazo = true;
    }

    /**
     * Método mediante el cual se oculta el formulario de selección de oficina y
     * se muestra el de serial y contrayente
     */
    public void volverDePrincipalAOficina() {
        renderFormularioPrincipal = false;
        renderSeleccionOficina = true;
    }

    /**
     * Metod quie cancela todo el sisitema y regresa al index de la aplicaicon
     */
    public void btnCancelarSerialYTomo() {
        volverAIndex();
    }

    /**
     * Método para volver al index de la aplicación
     */
    public void volverAIndex() {
        renderFormularioTomoFolioYContrayentes = false;
        renderFormularioTomaSerialYContrayentes = false;
        navegacionReemplazoRCMBean.buildCtrl();
        buildCtrl();
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");

        } catch (IOException ex) {
            Logger.getLogger(PostGrabarExpedirRCMBean.class
                    .getName()).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
        }
        renderSeleccionOpcion = true;
    }

    /**
     * Metodo de el boton volver a seleccion de expedicion
     */
    public void btVolverASeleccionListener() {
        switch (opcionSeleccionada) {
            case 1:
                deshabilitarCamposSerial = false;
                renderIndexSerial = false;
                volverDePrincipalAOficina();
                break;
            case 2:
                deshabilitarCamposTomoFolio = false;
                volverDePrincipalAOficina();
                break;
        }
    }

    //</editor-fold>
    // <editor-fold desc="Actualizar Nota Reemplazado Por" defaultstate="collapsed">
    /**
     * Actualiza la nota "Reemplazado Por" del regitro reemplazado, ya sea de
     * RCD o de SircRCD
     *
     * @param rcdNuevo El registro nuevo (el que reemplazo)
     * @throws Exception
     */
    private void actualizarNotaReemplazadoPor(Rcm rcmNuevo) throws Exception {
        Rcm rcmReemplazadoOriginalmente = edicionSerialesSessionBean.getRcmReemplazadoOriginalmente();
        if (rcmReemplazadoOriginalmente != null) {
            //Actualizar la nota "Reemplazado Por" del registro RCD reemplazado
            notasBean.actualizarNotaRCMReemplazadoPor(rcmReemplazadoOriginalmente, rcmNuevo);
            //Editar el registro reemplazado en base de datos
            postgrabacionRCMConsultasBean.actualizarRCM(rcmReemplazadoOriginalmente);
        } else {
            SircRCM sircRCMReemplazadoOriginalmente = edicionSerialesSessionBean.getSircRCMReemplazadoOriginalmente();
            if (sircRCMReemplazadoOriginalmente != null) {
                //Obtener el registro actualizacionesSirc asociado al sircRcd
                ActualizacionesSirc actualizacionesSirc = postgrabacionRCMConsultasBean.obtenerActualizacionesSirc(sircRCMReemplazadoOriginalmente);
                //Si existe, actualiza el registro actualizacionesSirc
                if (actualizacionesSirc != null) {
                    //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                    //asociado al registro SircRCD reemplazado
                    notasBean.actualizarNotaRCMReemplazadoPor(actualizacionesSirc, rcmNuevo);
                    postgrabacionRCMConsultasBean.editarActualizacionesSirc(actualizacionesSirc);
                }
            }
        }
    }
    // </editor-fold>

    //<editor-fold defaultstate="collapsed" desc="renderizaciones">
    /**
     * Metodo que hace requerido o no el tipo de documento antecedente
     *
     * @return un booleano con tru o false para el numero de documento
     */
    public boolean renderNumDocAntecedente() {
        if (PropertyGetter.getConfigProperty("SIN_INFORMACION").equals(rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente())) {
            renderNumDocAntecedente = true;
        } else {
            renderNumDocAntecedente = false;
        }
        return renderNumDocAntecedente;
    }

    /**
     * Metodo que asigna la fecha de celebracion a la fecha de inscripcion
     */
    public void metodoFechaAGrabar() {
        fechaInscripcionVacia();
        asignarFechasARCM();
        if (rcmNuevo.getClaseDocDeclarante() != null) {
            somtipoDocumentoDenuncianteSerialListener();
        }
        String a = rcmNuevo.getSerial();
        System.out.println("este es el serial " + a);
        System.out.println("Origen post " + rcmNuevo.getOrigenRegistroPost());
        if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() == 2) {
            renderTituloSerial = false;
        }
        if (fechaInscripcion != null) {
        } else if (fechaCelebracionMatrimonio != null) {
            fechaInscripcion = fechaCelebracionMatrimonio;
        }
    }

    /**
     * Valida que los campos de pais, departamento y municipio queden
     * deshabilitados despues de una seleccion de pais
     */
    public void validarCamposUbicacionCapitulaciones() {
        renderUbicacionEntidadCapitulaciones = true;
    }

    /**
     * Oculta el formulario de confirmación de notas de divorcio
     */
    public void ocultarNotasDivorcio() {
        renderNotaDivorcioElContrayente = false;
        renderNotaDivorcioLaContrayente = false;
    }

    /**
     * Método que se ejecuta cuando se selecciona el tipo de declarante
     */
    public void somTipoDeclaranteListener() {
        System.out.println("ENTRA A somTipoDeclaranteListener");
        renderTipoDocumentoDeclaranteJuridico = rcmNuevo.getTipoDeclarante() != null && rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"));
        System.out.println("renderTipoDocumentoDeclaranteJuridico: " + renderTipoDocumentoDeclaranteJuridico);
        if (rcmNuevo.getIdRCM() == null) {
            limpiarDeclarante();
        } else {
            Rcm rcmPersistido = postgrabacionRCMConsultasBean.consultaPorIdRCM(rcmNuevo.getIdRCM());
            if (rcmPersistido != null && rcmPersistido.getTipoDeclarante() != null
                    && rcmNuevo.getTipoDeclarante() != null
                    && rcmNuevo.getTipoDeclarante().equals(rcmPersistido.getTipoDeclarante())) {
                System.out.println("rcmPersistido no es null");
                rcmNuevo.setClaseDocDeclarante(rcmPersistido.getClaseDocDeclarante());
                rcmNuevo.setTipoDeclaranteJuridico(rcmPersistido.getTipoDeclaranteJuridico());
                rcmNuevo.setNumDocDeclarante(rcmPersistido.getNumDocDeclarante());
                rcmNuevo.setPrimerApellidoDenunciante(rcmPersistido.getPrimerApellidoDenunciante());
                rcmNuevo.setSegundoApellidoDenunciante(rcmPersistido.getSegundoApellidoDenunciante());
                rcmNuevo.setPrimerNombreDenunciante(rcmPersistido.getPrimerNombreDenunciante());
                rcmNuevo.setSegundoNombreDenunciante(rcmPersistido.getSegundoNombreDenunciante());
            } else {
                System.out.println("rcmPersistido es null");
                limpiarDeclarante();
            }
        }
    }

    /**
     * Limpia los datos del denunciante
     */
    public void limpiarDeclarante() {
        System.out.println("limpiarDeclarante");
        rcmNuevo.setClaseDocDeclarante(null);
        rcmNuevo.setTipoDeclaranteJuridico(null);
        rcmNuevo.setNumDocDeclarante(null);
        rcmNuevo.setPrimerApellidoDenunciante(null);
        rcmNuevo.setSegundoApellidoDenunciante(null);
        rcmNuevo.setPrimerNombreDenunciante(null);
        rcmNuevo.setSegundoNombreDenunciante(null);
    }

    /**
     * Metodo que valida si es se requiere el campo numero documento de el
     * denunciante en el formulario serial
     */
    public void somtipoDocumentoDenuncianteSerialListener() {
        if (rcmNuevo.getClaseDocDeclarante().getClaseDoc() != null) {
            if (rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(
                    TIPO_DOCUMENTO_SIN_INFORMACION)) {
                numeroDocumentoDenuncianteObligatorio = false;
                String msg = "Identificación del Declarante No Idónea";
                observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCM_CLASE_DOC_DECLARANTE()), msg, true, true);
            } else {
                numeroDocumentoDenuncianteObligatorio = true;
                observacionesBean.eliminarObservacionRCM(
                        Integer.parseInt(observacionesBean.getOBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA()),
                        Integer.parseInt(observacionesBean.getCAMPO_RCM_CLASE_DOC_DECLARANTE()));

            }
            renderNumeroDocumentoTomoFolioDenunciante = rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(
                    TIPO_DOCUMENTO_TOMO_FOLIO);
        }
        if (!rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(
                TIPO_DOCUMENTO_TOMO_FOLIO)) {
            numeroTomoDocumentoDenunciante = null;
            numeroFolioDocumentoDenunciante = null;
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Numero documento declarante">
    /**
     * Método que se ejecuta al digitar el número de documento del denunciante,
     * busca el denunciante si el tipo de documento es CC,TI,RC y lo carga al
     * formulario
     */
    public void itNumeroDocumentoDeclaranteListener() {
        if (rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(REGISTRO_CIVIL)
                || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
            Integer idObservacion = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
            rcmNuevo.setPrimerApellidoDenunciante(null);
            rcmNuevo.setSegundoApellidoDenunciante(null);
            rcmNuevo.setPrimerNombreDenunciante(null);
            rcmNuevo.setSegundoNombreDenunciante(null);
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE()));
            observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE()));
            if (rcmNuevo.getClaseDocDeclarante() != null && rcmNuevo.getClaseDocDeclarante().getClaseDoc() != null) {
                if (rcmNuevo.getNumDocDeclarante() == null) {
                    rcmNuevo.setNumDocDeclarante("");
                } else if (rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                        || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(REGISTRO_CIVIL)
                        || rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
                    Object found = validacionDocumentosBean.validarDocumento(rcmNuevo.getClaseDocDeclarante().getClaseDoc(), rcmNuevo.getNumDocDeclarante());
                    System.out.println("Consulta a declarante----" + rcmNuevo.getClaseDocDeclarante().getClaseDoc() + " Numero---" + rcmNuevo.getNumDocDeclarante());
                    if (found != null) {
                        if (found instanceof Ani) {
                            Ani ani = (Ani) found;
                            System.out.println("Ani denunciante--" + ani);
                            if (ani == null) {
                                System.out.println("No se encontro el registro en ani");
                            }
                            rcmNuevo.setPrimerApellidoDenunciante(ani.getANIApellido1());
                            rcmNuevo.setSegundoApellidoDenunciante(ani.getANIApellido2());
                            rcmNuevo.setPrimerNombreDenunciante(ani.getANINombre1());
                            rcmNuevo.setSegundoNombreDenunciante(ani.getANINombre2());
                        }
                        if (found instanceof SircTI) {
                            SircTI sircTiDemandante = (SircTI) found;
                            System.out.println("SircTI denunciante--" + sircTiDemandante);
                            rcmNuevo.setPrimerApellidoDenunciante(sircTiDemandante.getApellido1());
                            rcmNuevo.setSegundoApellidoDenunciante(sircTiDemandante.getApellido2());
                            rcmNuevo.setPrimerNombreDenunciante(sircTiDemandante.getNombre1());
                            rcmNuevo.setSegundoNombreDenunciante(sircTiDemandante.getNombre2());
                        }
                        if (found instanceof Rcn) {
                            Rcn rcnDemandante = (Rcn) found;
                            System.out.println("RCN denunciante--" + rcnDemandante);
                            rcmNuevo.setPrimerApellidoDenunciante(rcnDemandante.getPrimerApellidoInscrito());
                            rcmNuevo.setSegundoApellidoDenunciante(rcnDemandante.getSegundoApellidoInscrito());
                            rcmNuevo.setPrimerNombreDenunciante(rcnDemandante.getPrimerNombreInscrito());
                            rcmNuevo.setSegundoNombreDenunciante(rcnDemandante.getSegundoNombreInscrito());
                        }
                        if (found instanceof SircRCNNuip) {
                            SircRCNNuip sircRcnNuipDemandante = (SircRCNNuip) found;
                            System.out.println("SircRCNNuip denunciante--" + sircRcnNuipDemandante);
                            rcmNuevo.setPrimerApellidoDenunciante(sircRcnNuipDemandante.getApellido1());
                            rcmNuevo.setSegundoApellidoDenunciante(sircRcnNuipDemandante.getApellido2());
                            rcmNuevo.setPrimerNombreDenunciante(sircRcnNuipDemandante.getNombre1());
                            rcmNuevo.setSegundoNombreDenunciante(sircRcnNuipDemandante.getNombre2());
                        }
                        if (found instanceof SircRCNNip) {
                            SircRCNNip sircNipDemandante = (SircRCNNip) found;
                            System.out.println("SircRCNNip denunciante--" + sircNipDemandante);
                            rcmNuevo.setPrimerApellidoDenunciante(sircNipDemandante.getApellido1());
                            rcmNuevo.setSegundoApellidoDenunciante(sircNipDemandante.getApellido2());
                            rcmNuevo.setPrimerNombreDenunciante(sircNipDemandante.getNombre1());
                            rcmNuevo.setSegundoNombreDenunciante(sircNipDemandante.getNombre2());
                        }
                        guardarNombresYApellidosDenunciante();
                        observacionesBean.eliminarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_DECLARANTE()));
                    } else {
                        observacionesBean.agregarObservacionRCM(idObservacion, Integer.parseInt(observacionesBean.getCAMPO_RCM_NUM_DOC_DECLARANTE()),
                                "el documento no fue encontrado en las bases de datos o no cumple las condiciones de estado  ANI, SRCW o SIRC", true, false);
                        rcmNuevo.setPrimerApellidoDenunciante(" ");
                        rcmNuevo.setSegundoApellidoDenunciante(" ");
                        rcmNuevo.setPrimerNombreDenunciante(" ");
                        rcmNuevo.setSegundoNombreDenunciante(" ");
                    }
                } else {
                    rcmNuevo.setPrimerApellidoDenunciante(" ");
                    rcmNuevo.setSegundoApellidoDenunciante(" ");
                    rcmNuevo.setPrimerNombreDenunciante(" ");
                    rcmNuevo.setSegundoNombreDenunciante(" ");
                }
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Boton aceptar oficina reemplazo">
    /**
     * Método ejecutado al accionar el botón "Continuar" del formulario de
     * selección de oficina
     */
    public void btAceptarSeleccionOficinaListenerReemplazo() {
        RequestContext rc = RequestContext.getCurrentInstance();
        rc.execute("PF('wvDtOficina').clearFilters()");
        renderCamposOficina = true;
        if (especificarOficinaBean.getOficinaDeRegistro() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Debe seleccionar una oficina"));
            return;
        }
        if (opcionSeleccionada == 2) {
            deshabilitarCamposTomoFolio = true;
            validarExistenciasTomoYFolio();
            validarExistenciasTomoYFolioSirc();
            if (registrosEncontrados != null && !registrosEncontrados.isEmpty() || registrosEncontradosSirc != null && !registrosEncontradosSirc.isEmpty()) {
                volverDeOficinaAFormularioTomoYFolio();
                deshabilitarCamposTomoFolio = true;
                deshabilitarCamposSerial = false;
                especificarOficinaBean.setOficinaDeRegistro(null);
            } else {
                renderTextoReemplazo = true;
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "INFORMACION", "El registro a reemplazar no existe en la base de datos. Debe efectuar la Post Grabación del registro, para proceder con el reemplazo");
            }
        } else if (opcionSeleccionada == 1) {
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                if (rcmNuevo.getClaseDocDeclarante() != null) {
                    somtipoDocumentoDenuncianteSerialListener();
                }
            }
            if (renderReemplazo || renderContrayentesReemplazo) {
                registrosEncontrados = new ArrayList<Rcm>();
            }
            deshabilitarCamposSerial = true;
            deshabilitarCamposTomoFolio = false;
            renderFormularioTomaSerialYContrayentes = false;
            renderSeleccionOficina = true;
            if (claseDocContrayenteValido || claseDocLaContrayenteValido) {
                validarExistenciasNumerosDocumentoAni();
                validarExistenciaDeRcmPorContrayente();
                guardarNombresYApellidosRCM();
                guardarNombresYApellidosDenunciante();
                if (renderNotaDivorcioElContrayente || renderNotaDivorcioLaContrayente) {
                    renderSeleccionOficina = false;
                    renderFormularioPrincipal = false;
                } else if (!renderNotaDivorcioElContrayente && !renderNotaDivorcioLaContrayente) {
                    observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()));
                    irAFormularioPrincipal(false);
                }
                //irAFormularioPrincipal(false);

            } else {
                irAFormularioPrincipal(false);
            }
            System.out.println("renderes:::Oficina" + renderSeleccionOficina + "  Principal  " + renderFormularioPrincipal + " serial" + renderFormularioTomaSerialYContrayentes);
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Boton aceptar oficina">
    /**
     * Método ejecutado al accionar el botón "Continuar" del formulario de
     * selección de oficina
     *
     * @throws java.io.IOException
     */
    public void btAceptarSeleccionOficinaListener() throws IOException {
        RequestContext rc = RequestContext.getCurrentInstance();
        rc.execute("PF('wvDtOficina').clearFilters()");
        renderCamposOficina = true;
        renderIndexSerial = true;
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (rcmNuevo.getClaseDocDeclarante() != null) {
                somtipoDocumentoDenuncianteSerialListener();
            }
        }
        if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() == 2) {
            if (!renderReemplazo && renderContrayentesReemplazo) {
                renderTituloSerial = false;
            }
        }
        //Si no selecciono una oficina...
        if (especificarOficinaBean.getOficinaDeRegistro() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Debe seleccionar una oficina"));
            return;
        } else { //Si selecciono una oficina...
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                if (opcionSeleccionada == 1) {
                    deshabilitarCamposSerial = true;
                    renderSeleccionOficina = false;
                    guardarNombresYApellidosRCM();
                    validarExistenciasNumerosDocumentoAni();
                    validarExistenciaDeRcmPorContrayente();
                    if (!renderNotaDivorcioElContrayente && !renderNotaDivorcioLaContrayente) {
                        observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                                Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()));
                        irAFormularioPrincipal(false);
                    }
                }
                if (opcionSeleccionada == 2) {
                    deshabilitarCamposTomoFolio = true;
                    guardarNombresYApellidosRCM();
                    irAFormularioPrincipal(false);
                }
            } else {
                mostrarTomoYFolioContrayentes();
            }
        }
    }

    /**
     * Metodo que se ejecuta en post edicion de registro civil para el caso de
     * tgomo y folio, realizando la svalidaciones y cargando datos al formulario
     * principal
     */
    public void mostrarTomoYFolioContrayentes() {
        if (renderContrayentesReemplazo) {
            volverDeOficinaATomaSerialYCOntrayentes();
        } else {
            registrosEncontrados = new ArrayList<Rcm>();
            registrosEncontradosSirc = new ArrayList<SircRCM>();
            /**
             * Si la opcion es igula a 2 hace proceso para tomoy folio el boton
             * de aceptar oficina
             */
            if (opcionSeleccionada == 2) {
                obtenerClaseDocYAsignarAContrayentes();
                validarExistenciasTomoYFolio();
                validarExistenciasTomoYFolioSirc();
                guardarNombresYApellidosRCM();
                if (registrosEncontrados != null && !registrosEncontrados.isEmpty() || registrosEncontradosSirc != null && !registrosEncontradosSirc.isEmpty()) {
                    volverDeOficinaAFormularioTomoYFolio();
                    deshabilitarCamposTomoFolio = true;
                    deshabilitarCamposSerial = false;
                } else {
                    irAFormularioPrincipal(false);
                }
                /**
                 * Si la opcion es igula a 1 hace proceso para toma serial y
                 * contrayentes el boton de aceptar oficina
                 */
            } else if (opcionSeleccionada == 1) {
                validarExistenciasNumerosDocumentoAni();
                validarExistenciaDeRcmPorContrayente();
                guardarNombresYApellidosRCM();
                if (renderNotaDivorcioElContrayente || renderNotaDivorcioLaContrayente) {
                    renderSeleccionOficina = false;
                    renderFormularioPrincipal = false;
                } else {
                    irAFormularioPrincipal(false);
                }
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Botones aceptar serial">
    /**
     * Método ejecutado al accionar el botón "Aceptar" del formulario de datos
     * de registro por serial realizando las validaciones internas y cargando el
     * formulario oficina de registro
     */
    public void btnAceptarFormularioTomaSerialListener() {
        validarFechaInscripcion();
        guardarNumerosYNombres();
        if (rcmNuevo.getOrigenRegistroPost() != null) {
        } else {
            validarOrigenTomoOSerial();
        }
        if (renderIndexSerial) {
            irAFormularioPrincipal(false);
        } else {
            deshabilitarCamposSerial = true;
            validarNumerosDocumentos();
            if ((registrosEncontrados == null || registrosEncontrados.isEmpty()) && (registrosEncontradosSirc == null || registrosEncontradosSirc.isEmpty())) {
                validarExistenciasSerial();
                validarExistenciasSerialSircRCM();
                if ((registrosEncontrados == null || registrosEncontrados.isEmpty()) && (registrosEncontradosSirc == null || registrosEncontradosSirc.isEmpty())) {
                    renderFormularioTomaSerialYContrayentes = false;
                    renderSeleccionOficina = true;
                    //Si NO esta editando...
                    if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                        if (renderReemplazo || renderContrayentesReemplazo) {
                            if (guardarParaReemplazo != null) {
                                //Setear los datos del registro a reemplazar al rcmNuevo
                                cargarDatosAElFormulario(guardarParaReemplazo.getIdRCM());
                            }
                            if (guardarParaReemplazoSirc != null) {
                                cargarDatosAElFormulario(null);
                            }
                        }
                    }

                } else {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "El registro fue encontrado, oprima cancelar o volver para buscar otro");
                    volverDeOficinaATomaSerialYCOntrayentes();
                    renderBotonAceptarTomaSerial = true;
                }
            } else {
                renderFormularioTomaSerialYContrayentes = false;
                renderSeleccionOficina = true;
                //Si NO esta editando...
                if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                    if (renderReemplazo || renderContrayentesReemplazo) {
                        if (guardarParaReemplazo != null) {
                            cargarDatosAElFormulario(guardarParaReemplazo.getIdRCM());
                        }
                        if (guardarParaReemplazoSirc != null) {
                            cargarDatosAElFormulario(RcmParser.sircRcmToRcm(guardarParaReemplazoSirc).getIdRCM());
                        }
                    }
                }

            }
            renderFormularioTomoFolioYContrayentes = false;
            rcmSeleccionadoReemplazo = null;
        }
    }

    /**
     * Método ejecutado al accionar el botón "Aceptar" del formulario de datos
     * de registro por serial
     */
    public void btnAceptarFormularioTomaSerialReemplazoListener() {
        deshabilitarCamposSerial = false;
        if (rcmNuevo.getOrigenRegistroPost() == null) {
            validarOrigenTomoOSerial();
        }
        validarExistenciasSerialReemplazo();
        validarExistenciasSerialSircRCMReemplazo();
        if (registrosEncontrados != null && !registrosEncontrados.isEmpty() || registrosEncontradosSirc != null && !registrosEncontradosSirc.isEmpty()) {
            if(sircRegistro){
                renderDataTable = false;
                registrosEncontrados=null;
                renderTableSirc = true;
            }else{
                if(sircwebRegistro){
                    String mensajeSircWeb=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoII");
                    mensajeSircWeb=mensajeSircWeb.replace("{0}", estadoProcesoString);
                    lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", mensajeSircWeb);
                }else{
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACION", "El registro a reemplazar no existe en la base de datos. Debe efectuar la Post Grabación del registro, para proceder con el reemplazo");
                }
                renderDataTable = false;
                renderTableSirc = false;
                registrosEncontrados=null;
                registrosEncontradosSirc=null;
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACION", "El registro a reemplazar no existe en la base de datos. Debe efectuar la Post Grabación del registro, para proceder con el reemplazo");
        }
    }

    /**
     * Método ejecutado al accionar el botón "Aceptar" del formulario de datos
     * de registro por serial una vez se ha realizado la consulta
     */
    public void btnAceptarFormularioTomaSerialConsultaRealizadaListener() {
        irAFormularioPrincipal(false);
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Boton aceptar tomo y folio">
    /**
     * Método ejecutado al accionar el botón "Aceptar" del formulario de datos
     * de registro por tomo y folio
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Añade la fecha de celebración del matrimonio al objeto rcmNuevo cuando
     * el web service del sistema SIRC esta activo.</li>
     * </ul>
     * <p>José Polo - 2017-11-25.</p>
     */
    public void btAceptarFormularioTomoYFolioListener() {

        if (IS_WEB_SERVICE_ON_OFF.equals(ClienteWSUtilities.WS_ON) && fechaCelebracionMatrimonio != null) {
            rcmNuevo.setFechaCelebracionMatrimonio(fechaCelebracionMatrimonio.getFechaDate());
        }
        deshabilitarCamposTomoFolio = true;
        if (rcmNuevo.getOrigenRegistroPost() != null) {
        } else {
            validarOrigenTomoOSerial();
        }
        if (!renderReemplazo) {
            agregarNotaTomoYFolio();
        }
        //Si no esta editando...
        if (renderContrayentesReemplazo) {
            renderFormularioTomaSerialYContrayentes = true;
        } else if ((registrosEncontrados == null || registrosEncontrados.isEmpty())
                && (registrosEncontradosSirc == null || registrosEncontradosSirc.isEmpty())) {
            renderFormularioTomoFolioYContrayentes = false;
            renderFormularioTomaSerialYContrayentes = false;
            renderSeleccionOficina = true;
        } else {
            irAFormularioPrincipal(false);
        }

    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Botones aceptar seleccion">
    /**
     * Método que se ejecuta al seleccionar una opción de post grabación
     */
    public void sorSeleccionOpcionListener() {
        if (navegacionReemplazoRCMBean.getOpcionSeleccionada() == 1 || navegacionReemplazoRCMBean.getOpcionSeleccionada() == 2) {
            deshabilitarBotonAceptar = false;
            opcionSeleccionada = navegacionReemplazoRCMBean.getOpcionSeleccionada();
        }
    }

    /**
     * Método ejecutado al accionar el botón "Aceptar" del diálogo de selección
     * de opción te tipo de registro
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Muestra el campo fecha de celebración del matrimonio cuando el web
     * service SIRC esta activo.</li>
     * </ul>
     * <p>José Polo - 2017-11-25.</p>
     * 
     * @return
     */
    public String btAceptarSeleccionReemplazoListener() {
        renderFormularioTomoFolioYContrayentes = opcionSeleccionada == 2;
        renderFormularioTomaSerialYContrayentes = opcionSeleccionada == 1;
        if (IS_WEB_SERVICE_ON_OFF.equals(ClienteWSUtilities.WS_ON)) {
            renderFechaCelebracion = true;
        }

        navegacionReemplazoRCMBean.setGuardarOpcionSeleccionada(opcionSeleccionada);
        renderSeleccionOpcionReemplazo = false;
        navegacionReemplazoRCMBean.setOrigen("REEMPLAZO");

        return "postgrabarExpedicionRCM?faces-redirect=true";
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Botones varios">
    /**
     * Metodo que contiene el boton de mensaje
     */
    public void botonMensaje() {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Summaryyyyy", "DEATIIIILLLL"));
    }

    /**
     * Metodo lanzado para seleccionar la entidad que acredita el matrimonio
     */
    public void btAceptarSeleccionEntidadMatrimonioListener() {
        if (especificarOficinaBeanMatrimonio.getOficinaDeRegistro() != null) {
            rcmNuevo.setClaseEntidadQueAcreditaMatrimonio(especificarOficinaBeanMatrimonio.getOficinaDeRegistro().getTipoOficina());
            rcmNuevo.setEntidadQueAcredita(especificarOficinaBeanMatrimonio.getOficinaDeRegistro().getCodOficina());
            descEntidadQueAcredita = (especificarOficinaBeanMatrimonio.getOficinaDeRegistro().getDescripcion());
            especificarOficinaBeanMatrimonio.setOficinaDeRegistro(null);
        }
        renderOficina = false;
    }

    /**
     * Obtinene el nombre de la entidad que acredita el matrimonio
     *
     * @return Nombre entidad que acredita
     */
    public String obtenerDescripcionEntidadQueAcredita() {
        if (rcmNuevo.getCodOficinaRCM() != null) {
            String descOficina = rcmNuevo.getCodOficinaRCM().getDescripcion();
            return descOficina;
        }
        return null;
    }

    /**
     * Boton que lanza la selecion de entidad que acredita
     */
    public void btAceptarSeleccionEntidadCapitulacionesListener() {
        if (especificarOficinaBean.getOficinaDeRegistro() != null) {
            rcmNuevo.setEntidadCapitulaciones(especificarOficinaBean.getOficinaDeRegistro());
            especificarOficinaBean.setOficinaDeRegistro(null);
        }
    }

    /**
     * Método ejecutado al accionar el botón "Cancelar" del formulario de
     * selección de oficina
     */
    public void btCancelarSeleccioOficinaListener() {
        if (opcionSeleccionada == 2) {
            if (renderExpedicion) {
                volverAIndex();
            } else if (renderReemplazo || renderContrayentesReemplazo) {
                try {
                    FacesContext contex = FacesContext.getCurrentInstance();
                    contex.getExternalContext().redirect("postgrabarReemplazoRCM.xhtml");
                } catch (Exception e) {
                }
                especificarOficinaBean.setOficinaDeRegistro(null);
                volverDeOficinaAFormularioTomoYFolioReemplazo();

            }
        } else if (opcionSeleccionada == 1) {
            if (renderExpedicion) {
                volverAIndex();
            } else if (renderReemplazo || renderContrayentesReemplazo) {
                try {
                    FacesContext contex = FacesContext.getCurrentInstance();
                    contex.getExternalContext().redirect("postgrabarReemplazoRCM.xhtml");
                } catch (Exception e) {
                }
                especificarOficinaBean.setOficinaDeRegistro(null);
                volverDeOficinaATomaSerialYCOntrayentesReemplazo();
            }
        }
    }

    /**
     * Metodo que valida las notas del divorcio
     */
    public void btAceptarValidacionNotasDivorcioListener() {
        System.out.println("Entro a validar posible doble Inscripcion RCM----------------");
        if ((renderNotaDivorcioElContrayente && !elContrayenteTieneNotasDivorcio) || (renderNotaDivorcioLaContrayente && !laContrayenteTieneNotasDivorcio)) {
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()), "Posible doble inscripcion", true, false);
            System.out.println("Agrego la dobre inscripcion en el procesooo---");
            irAFormularioPrincipal(false);
            ocultarNotasDivorcio();
        } else {
            observacionesBean.eliminarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()));
            System.out.println("No hubo doble inscripcionene el proceso----");
            ocultarNotasDivorcio();
            irAFormularioPrincipal(false);
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Asignar serial interno">
    /**
     * Si es tomo y folio, agregarle el serial auto-generado
     *
     */
    public void asignarSerialInternoRCM() {
        if (opcionSeleccionada == 2) {
            BigInteger serialAutoGenerado = serialInternoBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_MATRIMONIO);
            if (serialAutoGenerado != null) {
                String serialAutoGeneradoSt = serialAutoGenerado + "";
                System.out.println("serialAutoGeneradoSt " + serialAutoGeneradoSt);
                rcmNuevo.setSerial(serialAutoGeneradoSt);
            }
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Metodo guardar">
    /**
     * Asigna los valores que no se capturan en la interfaz y guarda el RCM con
     * todo lo relacionado en edicion
     *
     * @throws Exception Cuando se produce un error en la persistencia
     */
    public void guardarRcm() throws Exception {
        if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Si esta por tomo y folio
            if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() == 2) {
                asignarSerialInternoRCM();
            }
        }
        //Si tiene un serial, guardar...
        if (rcmNuevo.getSerial() != null) {
            asignarFechasARCM();
            validarDeclarante();
            rcmNuevo.getHijosLegitimos();

            //Actualizar las notas del registro RCM
            actualizarNotasRCM();
            asignarNumerosDocumentoTipoTomoYFolio();
            firmasRCMBean.validarFirmasSeleccionadas(verificacionFirmasSeleccionadasList);
            validarClaseDocSinInformacionYNumeroVacio();

            if (rcmNuevo.getEntidadCapitulaciones() != null && rcmNuevo.getEntidadCapitulaciones().getCodOficina() == null) {
                rcmNuevo.setEntidadCapitulaciones(null);
            }

            rcmNuevo.setTipoEventoRCx(tipoEventoRcx.find(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")));
            rcmNuevo.setIpUsuario(super.getIpClient());
            rcmNuevo.setUsuario(super.getUserLogin());
            Estados estadoGrabado = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));
            if (estadoGrabado != null) {
                rcmNuevo.setEstadoProceso(estadoGrabado);
            }
            System.out.println("ANTES DE GUARDAR " + rcmNuevo.getIdRCM());
            System.out.println("ANTES DE GUARADAR ESTADO  " + rcmNuevo.getEstadoProceso());
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo = postgrabacionRCMConsultasBean.actualizarRCM(rcmNuevo);
                try {
                    if (observacionesBean.getObservacionesRCMList() != null && !observacionesBean.getObservacionesRCMList().isEmpty()) {
                        for (ObservacionesRCM o : observacionesBean.getObservacionesRCMList()) {
                            if (fechaInscripcion != null) {
                                o.setFechaInscripcion(fechaInscripcion.getFechaDate());
                            } else if (fechaCelebracionMatrimonio != null) {
                                o.setFechaInscripcion(fechaCelebracionMatrimonio.getFechaDate());
                            }
                            o.setSerial(rcmNuevo.getSerial());
                        }
                        editarObservaciones(rcmNuevo);

                    }
                    persistirHijoLegitimo();

                } catch (Exception ex) {
                    Logger.getLogger(PostGrabarExpedirRCMBean.class
                            .getName()).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
                }
            } else {
                rcmNuevo = postgrabacionRCMConsultasBean.guardarRcm(rcmNuevo);
                System.out.println("DESPUES DE GUARDAR " + rcmNuevo.getIdRCM());
                try {
                    if (observacionesBean.getObservacionesRCMList() != null && !observacionesBean.getObservacionesRCMList().isEmpty()) {
                        for (ObservacionesRCM o : observacionesBean.getObservacionesRCMList()) {
                            if (fechaInscripcion != null) {
                                o.setFechaInscripcion(fechaInscripcion.getFechaDate());
                            } else if (fechaCelebracionMatrimonio != null) {
                                o.setFechaInscripcion(fechaCelebracionMatrimonio.getFechaDate());
                            }
                            o.setSerial(rcmNuevo.getSerial());
                        }
                        observacionesBean.persistirObservacionesRcm(rcmNuevo.getIdRCM());
                        persistirHijoLegitimo();

                    }
                } catch (Exception ex) {
                    Logger.getLogger(PostGrabarExpedirRCMBean.class
                            .getName()).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
                }
            }

            mensajesBean.mostrarMensajeInformacion("Se han guardado los datos exitosamente");
            abrirDialogoImprimirBorrador();

        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia.", "Falta el serial para el registro");
        }

    }

    /**
     * Metodo que actualiza las notas de los registros editados
     */
    public void actualizarNotasRCM() {
        //Obtener la nota "Reemplazado Por"
        String notaReemplazadoPor = NotasUtilities.obtenerNotaReemplazadoPor(new RcXDataModel(rcmNuevo), false);

        //Obtener la nota "Reemplaza A"
        String notaReemplazaA = NotasUtilities.obtenerNotaReemplazaA(new RcXDataModel(rcmNuevo), false);

        //Obtener la nota IRG "Reemplazado Por"
        String notaReemplazadoPorIRG = NotasUtilities.obtenerNotaReemplazadoPor(new RcXDataModel(rcmNuevo), true);

        //Obtener la nota IRG "Reemplaza A"
        String notaReemplazaAIRG = NotasUtilities.obtenerNotaReemplazaA(new RcXDataModel(rcmNuevo), true);

        //Limpiar las notas
        rcmNuevo.setNotas(null);

        //Limpiar las notas IRG
        rcmNuevo.setNotasIRG(null);

        //Si encontro la nota "Reemplazado Por", agregarla nuevamente
        if (notaReemplazadoPor != null) {
            rcmNuevo.setNotas(notaReemplazadoPor);
        }

        //Si encontro la nota "Reemplaza A", agregarla nuevamente
        if (notaReemplazaA != null) {
            rcmNuevo.setNotas(notaReemplazaA);
        }

        //Si encontro la nota IRG "Reemplazado Por", agregarla nuevamente
        if (notaReemplazadoPorIRG != null) {
            rcmNuevo.setNotasIRG(notaReemplazadoPorIRG);
        }

        //Si encontro la nota IRG "Reemplaza A", agregarla nuevamente
        if (notaReemplazaAIRG != null) {
            rcmNuevo.setNotasIRG(notaReemplazaAIRG);
        }

        //Agregar de nuevo la nota de tipo documento antecedente
        notaTipoDocumentoDatos();

        //Agregar de nuevo la nota de tipo declarante juridico
        notaTipoDenuncianteJuridico();

        //Agregar notas seleccionadas (pestaña notas) al registro RCD         
        notasBean.agregarNotasSeleccionadasARCM(rcmNuevo);
    }

    /**
     * Agrega nota otra si el documento de acreditacion es diferente de sin
     * informacion
     */
    public void notaTipoDocumentoDatos() {
        if (notaOtroDocAntecedente != null && notaOtroDocAntecedente.length() > 0) {
            if (rcmNuevo.getFechaInscripcion() != null || fechaInscripcion != null || rcmNuevo.getFechaCelebracionMatrimonio() != null
                    || fechaCelebracionMatrimonio != null) {
                String fecha = "";
                if (fechaInscripcion != null) {
                    fecha = fechaInscripcion.getFechaString();
                } else if (fechaCelebracionMatrimonio != null) {
                    fecha = fechaCelebracionMatrimonio.getFechaString();
                }
                StringBuilder descripcionNota = new StringBuilder();
                eliminarNotasDuplicadasEnCampo(notasAgregadasDocumentoAcredita);
                if (rcmNuevo.getTipoDocAntecedente() != null) {
                    if (!rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        Integer codigoNota = 34;
                        descripcionNota.append(rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente());
                        descripcionNota.append(" - ");
                        descripcionNota.append(notaOtroDocAntecedente);
                        notasBean.agregarNotaARCM(rcmNuevo, fecha, codigoNota, descripcionNota.toString(), true);
                        notasAgregadasDocumentoAcredita.addAll(NotasUtilities.agregarNotaARCXDataModel(new RcXDataModel(new Rcm()), fecha, codigoNota, descripcionNota.toString(), true));
                    }
                }
            } else {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Debe digitar la fecha de matrimonio o de inscripcion para asiganar la nota");
                setNotaOtroDocAntecedente(null);
            }
        }

    }

    public void notaTipoDenuncianteJuridico() {
        if (descripcionAdicionalDeclarante != null && descripcionAdicionalDeclarante.length() > 0) {
            if (rcmNuevo.getFechaInscripcion() != null || fechaInscripcion != null || rcmNuevo.getFechaCelebracionMatrimonio() != null
                    || fechaCelebracionMatrimonio != null) {
                String fecha = "";
                StringBuilder descripcionNotaDeclarante = new StringBuilder();
                eliminarNotasDuplicadasEnCampo(notasAgregadasDenuncianteJuridico);
                if (rcmNuevo.getTipoDeclaranteJuridico() != null && (descripcionAdicionalDeclarante != null && !descripcionAdicionalDeclarante.equals(""))) {
                    descripcionNotaDeclarante.append(rcmNuevo.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                    descripcionNotaDeclarante.append(" - ");
                    descripcionNotaDeclarante.append(descripcionAdicionalDeclarante);
                    Integer codigoNota = 34;
                    if (fechaInscripcion != null) {
                        fecha = fechaInscripcion.getFechaString();
                    } else if (fechaCelebracionMatrimonio != null) {
                        fecha = fechaCelebracionMatrimonio.getFechaString();
                    }
                    notasBean.agregarNotaARCM(rcmNuevo, fecha, codigoNota, descripcionNotaDeclarante.toString(), true);
                    notasAgregadasDenuncianteJuridico.addAll(NotasUtilities.agregarNotaARCXDataModel(new RcXDataModel(new Rcm()), fecha, codigoNota, descripcionNotaDeclarante.toString(), true));
                }
            } else {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Debe digitar la fecha de inscripcion o la fecha de celebracion para la nota");
                setDescripcionAdicionalDeclarante(null);
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Metodo guardar reemplazo">
    /**
     * Asigna los valores que no se capturan en la interfaz y guarda el RCM con
     * todo lo relacionado
     *
     * @throws Exception Cuando se produce un error en la persistencia
     */
    public void guardarReemplazoRcm() throws Exception {
        validarDeclarante();
        asignarFechasARCM();
        fechaInscripcionVacia();
        asignarNumerosDocumentoTipoTomoYFolio();
        validarClaseDocSinInformacionYNumeroVacio();
        firmasRCMBean.validarFirmasSeleccionadas(verificacionFirmasSeleccionadasList);
        if (rcmNuevo.getEntidadCapitulaciones() != null && rcmNuevo.getEntidadCapitulaciones().getCodOficina() == null) {
            rcmNuevo.setEntidadCapitulaciones(null);
        }
        rcmNuevo.setTipoEventoRCx(tipoEventoRcx.find(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")));
        rcmNuevo.setIpUsuario(super.getIpClient());
        rcmNuevo.setUsuario(super.getUserLogin());

        System.out.println("ANTES DE GUARDAR " + rcmNuevo.getIdRCM());

        //Si esta editando...
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {

            //Si va a reemplazar otro registro...
            if (edicionSerialesSessionBean.isReemplazarOtroRegistro()) {

                //Agregar la nota "Reemplaza A"
                agregarNotaReemplazaA();
            }

            //Asignar el estado Grabado "GR"
            Estados estadoGrabado = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));
            System.out.println("ANTES DE actualizar ESTADO asignar  " + estadoGrabado);
            if (estadoGrabado != null) {
                rcmNuevo.setEstadoProceso(estadoGrabado);
            }

            //Actualizar las notas del registro RCM
            actualizarNotasRCM();

            //Actualizar el RCM
            rcmNuevo = postgrabacionRCMConsultasBean.actualizarRCM(rcmNuevo);
        } else {

            //Agregar la nota "Reemplaza A"
            agregarNotaReemplazaA();

            //Asignar el estado Grabado "GR"
            Estados estadoGrabado = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));
            System.out.println("ANTES DE guardar  ESTADO asignar  " + estadoGrabado);
            if (estadoGrabado != null) {
                rcmNuevo.setEstadoProceso(estadoGrabado);
            }
            if (rcmNuevo.getIdRCM() != null) {
                rcmNuevo.setIdRCM(null);
            }

            //Actualizar las notas del registro RCM
            actualizarNotasRCM();

            //Guardar el RCM            
            rcmNuevo = postgrabacionRCMConsultasBean.guardarRcm(rcmNuevo);

            System.out.println("DESPUES DE GUARDAR " + rcmNuevo.getIdRCM());

            try {
                if (observacionesBean.getObservacionesRCMList() != null && !observacionesBean.getObservacionesRCMList().isEmpty()) {
                    for (ObservacionesRCM o : observacionesBean.getObservacionesRCMList()) {
                        if (fechaInscripcion != null) {
                            o.setFechaInscripcion(fechaInscripcion.getFechaDate());
                        } else if (fechaCelebracionMatrimonio != null) {
                            o.setFechaInscripcion(fechaCelebracionMatrimonio.getFechaDate());
                        }
                        o.setSerial(rcmNuevo.getSerial());
                    }
                    observacionesBean.persistirObservacionesRcm(rcmNuevo.getIdRCM());
                }
                persistirHijoLegitimo();

            } catch (Exception ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
            }
        }
    }

    /**
     * Metodo que agrega l anota reemplaza a un registro que esta reemplazando a
     * otro en rcm
     *
     * @throws Exception
     */
    public void agregarNotaReemplazaA() throws Exception {
        if (guardarParaReemplazo != null) {
            notasBean.actualizarNotaRCMReemplazaA(guardarParaReemplazo, rcmNuevo);
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo = postgrabacionRCMConsultasBean.actualizarRCM(rcmNuevo);
            }
        } else if (guardarParaReemplazoSirc != null) {
            notasBean.actualizarNotaRCMReemplazaA(guardarParaReemplazoSirc, rcmNuevo);
            if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo = postgrabacionRCMConsultasBean.actualizarRCM(rcmNuevo);
            }
        }
    }

    /**
     * Asigna los valores que no se capturan en la interfaz y guarda el RCM con
     * todo lo relacionado
     *
     * @throws Exception Cuando se produce un error en la persistencia
     */
    public void actualizarRcmReemplazo() throws Exception {
        if (guardarParaReemplazo != null) {
            notasBean.actualizarNotaRCMReemplazadoPor(guardarParaReemplazo, rcmNuevo);
            //Establecer  estado invalido
            Estados e = estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO"));
            guardarParaReemplazo.setEstadoProceso(e);
            //Actualizar en BD el reemplazado
            postgrabacionRCMConsultasBean.actualizarRCM(guardarParaReemplazo);
        } else if (guardarParaReemplazoSirc != null) {
            if (guardarParaReemplazoSirc != null) {
                //Obtener el registro actualizacionesSirc asociado al sircRcd
                ActualizacionesSirc actualizacionesSirc = postgrabacionRCMConsultasBean.obtenerActualizacionesSirc(guardarParaReemplazoSirc);
                //Si existe, actualiza el registro actualizacionesSirc
                if (actualizacionesSirc != null) {
                    //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                    //asociado al registro SircRCD reemplazado
                    notasBean.actualizarNotaRCMReemplazadoPor(actualizacionesSirc, rcmNuevo);
                    postgrabacionRCMConsultasBean.editarActualizacionesSirc(actualizacionesSirc);
                }
            }
        }
    }

    /**
     * Metodo que guarda en actualizaciones sirc los cambios realizados cuando
     * se ejecuta un reemplazo de un registro en als vistas(VRCM)
     */
    public void guardarEnActualizacionesSIRC() {
        if (guardarParaReemplazoSirc != null) {
            if (rcmNuevo.getSerial() != null && rcmNuevo.getFechaInscripcion() != null) {
                List<ActualizacionesSirc> actualizacionesSirc = postgrabacionRCMConsultasBean.consultarActualizacionesSircPorSerialYFechaInscripcion(validacionDocumentosBean.agregarCerosAIzquierda(guardarParaReemplazoSirc.getSerial(), 10), guardarParaReemplazoSirc.getFechaInscripcion());
                if (actualizacionesSirc != null && !actualizacionesSirc.isEmpty()) {
                    ActualizacionesSirc actSirc = actualizacionesSirc.get(0);
                    alimentarCamposComunesActualizacionesSirc(actSirc);
                    postgrabacionRCMConsultasBean.acutalizarActualizacionesSirc(actSirc);
                } else {
                    ActualizacionesSirc actSirc = new ActualizacionesSirc();
                    actSirc.setCodOficina(rcmNuevo.getCodOficinaRCM().getCodOficina());
                    actSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
                    //COLOCAR SERIAL Y FECHAS ANTIGUOS
                    alimentarCamposComunesActualizacionesSirc(actSirc);
                    postgrabacionRCMConsultasBean.crearActualizacionesSirc(actSirc);
                }
            }
        }
    }

    /**
     * Alimenta los valores de ActualizacionesSirc que son comunes tanto para
     * creación como para edición
     *
     * @param actSirc El objeto <code>ActualizacionesSirc</code> al cual se le
     * desean alimentar los valores
     */
    public void alimentarCamposComunesActualizacionesSirc(ActualizacionesSirc actSirc) {
        actSirc.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
        actSirc.setSerial(guardarParaReemplazoSirc.getSerial());
        actSirc.setFechaInscripcion(guardarParaReemplazoSirc.getFechaInscripcion());
        actSirc.setEstadoProceso(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
        actSirc.setTipoEventoRCx(tipoEventoRcx.find(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")));
        Integer codigoNota = Integer.parseInt(NOTA_REEMPLAZADO);
        actSirc.setNota(notaFacade.find(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO"))));
        actSirc.setDescripcionNota("Serial;" + ajustarLongitud(rcmNuevo.getSerial(), 10) + ";Fecha de inscripción;" + obtenerFechaFormateadaParaNota(rcmNuevo.getFechaInscripcion()));
        actSirc.setUsuario(getUserLogin());
        actSirc.setIpUsuario(getIpClient());
    }

    //</editor-fold>
    //<editor-fold desc="Persistir hijo legitimo" defaultstate="collpased">
    /**
     * Metodo que crea o edita los hijos de el reguistro de un rcm
     *
     * @throws Exception
     */
    public void persistirHijoLegitimo() throws Exception {
        rcmNuevo.setHijosLegitimos(listaHijos);
        if (rcmNuevo.getHijosLegitimos() != null && !rcmNuevo.getHijosLegitimos().isEmpty()) {
            for (HijoLegitimo hl : rcmNuevo.getHijosLegitimos()) {
                HijoLegitimo nuevoHijo = new HijoLegitimo();
                nuevoHijo.setClaseDocIdentidadInscrito(hl.getClaseDocIdentidadInscrito());
                nuevoHijo.setFechaInscripcion(fechaInscripcion.getFechaDate());
                if (nuevoHijo.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)) {
                    nuevoHijo.setNumeroDocIdentidadInscrito(validacionDocumentosBean.agregarCerosAIzquierda(hl.getNumeroDocIdentidadInscrito(), 10));
                } else {
                    nuevoHijo.setNumeroDocIdentidadInscrito(hl.getNumeroDocIdentidadInscrito());
                }
                nuevoHijo.setPrimerApellido(hl.getPrimerApellido());
                nuevoHijo.setPrimerNombre(hl.getPrimerNombre());
                nuevoHijo.setRcm(rcmNuevo);
                nuevoHijo.setSegundoApellido(hl.getSegundoApellido());
                nuevoHijo.setSegundoNombre(hl.getSegundoNombre());
                nuevoHijo.setSerial(hl.getSerial());
                if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                    hijoFacade.create(nuevoHijo);
                } else {
                    nuevoHijo.setId(hl.getId());
                    hijoFacade.edit(nuevoHijo);
                }
            }
        }
    }

    //</editor-fold>
    //<editor-fold desc="Validar origen del registro" defaultstate="collapsed">
    /**
     * Metodo wque valida si el registro es de tipo tomo y folio o serial, y
     * asigna el tipo de registro a la variable OrigenRegistroPost de la tabla
     * RCM
     */
    public void validarOrigenTomoOSerial() {
        if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() != 0) {
            if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() == 1) {
                rcmNuevo.setOrigenRegistroPost(PropertyGetter.getConfigProperty("ORIGEN_SERIAL"));
                System.out.println("Origen post " + rcmNuevo.getOrigenRegistroPost());
            } else if (navegacionReemplazoRCMBean.getGuardarOpcionSeleccionada() == 2) {
                rcmNuevo.setOrigenRegistroPost(PropertyGetter.getConfigProperty("ORIGEN_TOMO_Y_FOLIO"));
                System.out.println("Origen post " + rcmNuevo.getOrigenRegistroPost());
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="consultas">
    /**
     * Realiza la validación de existencia de registros cuando el actor
     * selecciona la opción de tomo y folio
     */
    public void validarExistenciasTomoYFolio() {
        List<String> estadosList = new ArrayList<String>();
        estadosList.add(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"));
        if (renderReemplazo || renderContrayentesReemplazo) {
            estadosList.add(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"));
        }
        if (renderExpedicion) {
            estadosList.add(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));
        }
        if (registrosEncontrados != null) {
            registrosEncontrados.addAll(postgrabacionRCMConsultasBean.traerRcmsParaTomoYFolio(rcmNuevo.getPrimerApellidoContrayente(), rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getPrimerNombreContrayente(), rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(), rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getPrimerNombreDeLaContrayente(), rcmNuevo.getSegundoNombreDeLaContrayente(), especificarOficinaBean.getOficinaDeRegistro().getCodOficina(), estadosList));
        } else {
            registrosEncontrados = postgrabacionRCMConsultasBean.traerRcmsParaTomoYFolio(rcmNuevo.getPrimerApellidoContrayente(), rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getPrimerNombreContrayente(), rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(), rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getPrimerNombreDeLaContrayente(), rcmNuevo.getSegundoNombreDeLaContrayente(), especificarOficinaBean.getOficinaDeRegistro().getCodOficina(), estadosList);
        }
        if (!renderExpedicion) {
            if (registrosEncontrados != null && registrosEncontrados.size() > 0) {
                renderDataTable = true;
            }
        }
    }

    /**
     * Realiza la validación de existencia de registros cuando el actor
     * selecciona la opción de tomo y folio
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se añade la fecha de celebración del matrimonio al llamado del método
     * postgrabacionRCMConsultasBean.traerSircRcmsParaTomoYFolioReemplazo</li>
     * </ul>
     * <p>José Polo - 2017-11-25.</p>
     */
    public void validarExistenciasTomoYFolioSirc() {
        List<String> estadosList = new ArrayList<String>();
        estadosList.add(SIRC_ESTADO_VALIDO);
        estadosList.add(SIRC_ESTADO_ANOMALO_VALIDO);
        estadosList.add(SIRC_ESTADO_REEMPLAZADO_VALIDO);
        estadosList.add(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
        if (registrosEncontradosSirc == null) {
            registrosEncontradosSirc = postgrabacionRCMConsultasBean.traerSircRcmsParaTomoYFolioReemplazo(
                    rcmNuevo.getFechaCelebracionMatrimonio(), rcmNuevo.getPrimerApellidoContrayente(),
                    rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getPrimerNombreContrayente(),
                    rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(),
                    rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getPrimerNombreDeLaContrayente(),
                    rcmNuevo.getSegundoNombreDeLaContrayente(), especificarOficinaBean.getOficinaDeRegistro().getCodOficina(),
                    estadosList);
        } else {
            registrosEncontradosSirc.addAll(postgrabacionRCMConsultasBean.traerSircRcmsParaTomoYFolioReemplazo(
                    rcmNuevo.getFechaCelebracionMatrimonio(), rcmNuevo.getPrimerApellidoContrayente(),
                    rcmNuevo.getSegundoApellidoContrayente(), rcmNuevo.getPrimerNombreContrayente(),
                    rcmNuevo.getSegundoNombreContrayente(), rcmNuevo.getPrimerApellidoDeLaContrayente(),
                    rcmNuevo.getSegundoApellidoDeLaContrayente(), rcmNuevo.getPrimerNombreDeLaContrayente(),
                    rcmNuevo.getSegundoNombreDeLaContrayente(), especificarOficinaBean.getOficinaDeRegistro().getCodOficina(),
                    estadosList));
        }
        if (!renderExpedicion) {
            if (registrosEncontradosSirc != null && registrosEncontradosSirc.size() > 0) {
                renderTableSirc = true;
            }
        }
    }

    /**
     * Realiza la validación de existencia de registros cuando el actor
     * selecciona la opción de serial
     */
    public void validarExistenciasSerial() {
        String numDocELConCeros = null;
        String numDocLaConCeros = null;
        Integer idRcm = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        Date fechaInscripcionRCM = null;
        if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
            numDocELConCeros = getSerialSIRC(rcmNuevo.getNumDocContrayente());
        } else {
            numDocELConCeros = null;
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
            numDocLaConCeros = getSerialSIRC(rcmNuevo.getNumDocDeLaContrayente());
        } else {
            numDocLaConCeros = null;
        }
        try {
            if (fechaInscripcion != null) {
                fechaInscripcionRCM = sdf.parse(fechaInscripcion.toString());
            }
        } catch (ParseException e) {
            fechaInscripcionRCM = null;
        }
        if (rcmNuevo.getIdRCM() != null) {
            idRcm = rcmNuevo.getIdRCM();
        } else {
            idRcm = null;
        }
        // Si no esta en edicion ingrese a el proceso de consultas de expedicion RCM
        if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
            if ((numDocELConCeros != null && numDocELConCeros.length() > 0) || (numDocLaConCeros != null && numDocLaConCeros.length() > 0)) {
                if (fechaInscripcionRCM != null) {
                    registrosEncontrados = postgrabacionRCMConsultasBean.traerRcmsParaSerial(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros, rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros);

                    if (registrosEncontrados.isEmpty()) {
                        if (numDocELConCeros != null && numDocELConCeros.length() > 0) {
                            registrosEncontrados.addAll(postgrabacionRCMConsultasBean.traerRcmsParaSerialContrayente(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros));
                        }
                        if (numDocLaConCeros != null && numDocLaConCeros.length() > 0) {
                            registrosEncontrados.addAll(postgrabacionRCMConsultasBean.traerRcmsParaSerialaContrayente(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros));
                        }
                    }
                }
            }
            // Si esta en edicion ingresa al proceso de consultas de edicion de seriales.
        } else {
            if (rcmNuevo.getIdRCM() != null) {
                if ((numDocELConCeros != null && numDocELConCeros.length() > 0) || (numDocLaConCeros != null && numDocLaConCeros.length() > 0)) {
                    if (fechaInscripcionRCM != null) {
                        registrosEncontrados = postgrabacionRCMConsultasBean.traerRcmsParaEdicionSeriales(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros, rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros, idRcm);

                        if (registrosEncontrados.isEmpty()) {
                            if (numDocELConCeros != null && numDocELConCeros.length() > 0) {
                                registrosEncontrados.addAll(postgrabacionRCMConsultasBean.traerRcmsParaSerialContrayenteEdicionSeriales(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros, idRcm));
                            }
                            if (numDocLaConCeros != null && numDocLaConCeros.length() > 0) {
                                registrosEncontrados.addAll(postgrabacionRCMConsultasBean.traerRcmsParaSerialaContrayenteEdicionSeriales(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCM), rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros, idRcm));
                            }
                        }
                    }
                }
            }
        }
        if (!renderExpedicion) {
            if (registrosEncontradosSirc != null && registrosEncontradosSirc.size() > 0) {
                renderDataTable = true;
            }
        }

    }

    /**
     * Realiza la validación de existencia de registros cuando el actor
     * selecciona la opción de serial
     */
    public void validarExistenciasSerialReemplazo() {
        Date fechaInscripcionRCMR = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            if (fechaInscripcion != null) {
                fechaInscripcionRCMR = sdf.parse(fechaInscripcion.toString());
            }
        } catch (ParseException e) {
            fechaInscripcionRCMR = null;
        }
        String fechaInvalidaMsg = PropertyGetter.getLanguegeProperty("comunes.mensajefaltafechainscripcionofechainvalida");
        String faltaFecha = PropertyGetter.getLanguegeProperty("comunes.comentariofaltafecha");
        if (fechaInscripcion != null) {
            registrosEncontrados = postgrabacionRCMConsultasBean.traerPorSerialYFechaInscripcionReemplazo(rcmNuevo.getSerial(), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCMR), obtenerFechaFormateadaParaConsulta(fechaInscripcionRCMR));
            if (!renderExpedicion) {
                if (registrosEncontrados != null && registrosEncontrados.size() > 0) {
                    estadoProcesoString=registrosEncontrados.get(0).getEstadoProceso().getDescripcion();
                    sircwebRegistro=true;
                }
            }else{
                
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FECHA_INSCRIPCION()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()), faltaFecha, true, false);
        }

    }

    public void validarExistenciasSerialSircRCM() {
        String numDocELConCeros;
        String numDocLaConCeros;
        Date fechaInscripcionSirc = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
            numDocELConCeros = getSerialSIRC(rcmNuevo.getNumDocContrayente());
        } else {
            numDocELConCeros = null;
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
            numDocLaConCeros = getSerialSIRC(rcmNuevo.getNumDocDeLaContrayente());
        } else {
            numDocLaConCeros = null;
        }
        try {
            if (fechaInscripcion != null) {
                fechaInscripcionSirc = sdf.parse(fechaInscripcion.toString());
            }
        } catch (ParseException e) {
            fechaInscripcionSirc = null;
        }
        //        Object[] paramtervalues = {validacionDocumentosBean.agregarCerosAIzquierda(rcmNuevo.getSerial(), 10), FechaParaQuery, rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros, rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros};
        if ((numDocELConCeros != null && numDocELConCeros.length() > 0) || (numDocLaConCeros != null && numDocLaConCeros.length() > 0)) {
            if (fechaInscripcionSirc != null) {
                registrosEncontradosSirc = postgrabacionRCMConsultasBean.traerSircRcmsParaSerial(validacionDocumentosBean.agregarCerosAIzquierda(rcmNuevo.getSerial(), 10), obtenerFechaFormateadaParaConsulta(fechaInscripcionSirc), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros, rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros);

                if (registrosEncontradosSirc.isEmpty()) {
                    if (numDocELConCeros != null && numDocELConCeros.length() > 0) {
                        registrosEncontradosSirc.addAll(postgrabacionRCMConsultasBean.traerSircRcmsParaSerialContrayente(validacionDocumentosBean.agregarCerosAIzquierda(rcmNuevo.getSerial(), 10), obtenerFechaFormateadaParaConsulta(fechaInscripcionSirc), rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocELConCeros));
                    }
                    if (numDocLaConCeros != null && numDocLaConCeros.length() > 0) {
                        registrosEncontradosSirc.addAll(postgrabacionRCMConsultasBean.traerSircRcmsParaSerialLaContrayente(validacionDocumentosBean.agregarCerosAIzquierda(rcmNuevo.getSerial(), 10), obtenerFechaFormateadaParaConsulta(fechaInscripcionSirc), rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros));
                    }
                }
            }
        }
        if (!renderExpedicion) {
            if (registrosEncontrados != null && registrosEncontrados.size() > 0) {
                renderTableSirc = true;
            }
        }
    }

    public void validarExistenciasSerialSircRCMReemplazo() {
        String fechaInvalidaMsg = PropertyGetter.getLanguegeProperty("comunes.mensajefaltafechainscripcionofechainvalida");
        String faltaFecha = PropertyGetter.getLanguegeProperty("comunes.comentariofaltafecha");
        if (fechaInscripcion != null) {
            List<String> estadosValidoSerial = new ArrayList<String>();
            estadosValidoSerial.add(SIRC_ESTADO_VALIDO);
            estadosValidoSerial.add(SIRC_ESTADO_ANOMALO_VALIDO);
            estadosValidoSerial.add(SIRC_ESTADO_REEMPLAZADO_VALIDO);
            estadosValidoSerial.add(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
            Object[] paramtervalues = {validacionDocumentosBean.agregarCerosAIzquierda(rcmNuevo.getSerial(), 10), fechaInscripcion.getFechaDate(), estadosValidoSerial};
            
            registrosEncontradosSirc = postgrabacionRCMConsultasBean.traerSircRcmsParaSerialReemplazo(paramtervalues);
            
            if (!renderExpedicion) {
                if (registrosEncontradosSirc != null && registrosEncontradosSirc.size() > 0) {
                    String estado=registrosEncontradosSirc.get(0).getEstado();
                    String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                    String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                    String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
                        if(!(estado.equals(estadoValido) || estado.equals(estadoAnomaloValido)
                        || estado.equals(estadoReemplazadoValido) || estado.equals(estadoAnomaloReemplazadoValido))){
                        String mensajeSirc=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoValido");
                        lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", mensajeSirc);
                        registrosEncontradosSirc=null;
                        sircRegistro=false;
                    }else{
                        sircRegistro=true;
                    }
                }
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
            observacionesBean.agregarObservacionRCM(Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FECHA_INSCRIPCION()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()), faltaFecha, true, false);
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="dialogos"> 
    /**
     * Muestra el diálogo de selección de opciones en la interfaz
     */
    public void mostrarDialogoOpciones() {
        RequestContext rc = RequestContext.getCurrentInstance();
        rc.execute("PF('dlgSeleccionOpcion').show()");
    }

    /**
     * Muestra el diálogo de selección de opciones en la interfaz
     */
    public void mostrarDialogoOpcionesReemplazo() {
        RequestContext rc = RequestContext.getCurrentInstance();
        rc.execute("PF('dlgReemplazoSeleccionOpcion').show()");
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Validar existencias rcm por contrayente">
    /**
     * Valida la existencia de un Rcm por las condiciones establecidas para cada
     * uno de los contrayentes en el caso de uso
     */
    public void validarExistenciaDeRcmPorContrayente() {
        String numDocElConCeros = null;
        String numDocLaConCeros = null;
        List<Rcm> encontradosElContrayente = null;
        List<Rcm> encontradosLaContrayente = null;
        List<SircRCM> encontradosElContrayenteSIRC = null;
        List<SircRCM> encontradosLaContrayenteSIRC = null;
        boolean elContrayenteEncontradoEnRcm = false;
        boolean elContrayenteEncontradoEnSIRC = false;
        boolean laContrayenteEncontradaEnRcm = false;
        boolean laContrayenteEncontradaEnSIRC = false;
        /**
         * Asigna los estados validos para la busqueda de el contrayente y al
         * contrayente en vistas y en rcm
         */
        List<Estados> estadoProceso = new ArrayList<Estados>();
        estadoProceso.add(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
        estadoProceso.add(estadosFacade.find(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        List<String> estadosValido = new ArrayList<String>();
        estadosValido.add(SIRC_ESTADO_VALIDO);
        estadosValido.add(SIRC_ESTADO_ANOMALO_VALIDO);
        estadosValido.add(SIRC_ESTADO_REEMPLAZADO_VALIDO);
        estadosValido.add(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
        /**
         * Asigan los ceros a la izquierda de los numeros de los contrtayentes
         */
        if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
            numDocElConCeros = getSerialSIRC(rcmNuevo.getNumDocContrayente());
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
            numDocLaConCeros = getSerialSIRC(rcmNuevo.getNumDocDeLaContrayente());
        }
        /**
         * Asigna la lista d eparametros a enviar a las consultas
         */
        Object[] parameterValuesElContrayente = {rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocElConCeros};
        Object[] parameterValuesLaContrayente = {rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros};
        Object[] parameterValuesElContrayenteSirc = {rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocElConCeros};
        Object[] parameterValuesLaContrayenteSirc = {rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros};

        /**
         * Asigna la lista d eparametros a enviar a las consultas de reemplazo
         */
        Object[] parameterValuesElContrayenteId = {rcmNuevo.getClaseDocContrayente().getClaseDoc(), numDocElConCeros, rcmNuevo.getIdRCM()};
        Object[] parameterValuesLaContrayenteId = {rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc(), numDocLaConCeros, rcmNuevo.getIdRCM()};

        /**
         * Crea las listas para traer los resultados d elas consultas
         */
        if (rcmNuevo.getIdRCM() == null) {
            if (renderExpedicion) {
                if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    System.out.println("Entro a consultar documento el");
                    encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                    encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                }
                if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    System.out.println("Entro a consultar documento la");
                    encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                    encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                }
            }
        } else if (renderExpedicion) {
            if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                System.out.println("Entro a consultar documento el");
                encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteId(parameterValuesElContrayenteId);
                encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
            }
            if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                System.out.println("Entro a consultar documento la");
                encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteId(parameterValuesLaContrayenteId);
                encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);

            }
        }

        if (renderContrayentesReemplazo || renderReemplazo) {
            //if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (guardarParaReemplazoSirc != null) {
                if (guardarParaReemplazoSirc.getClaseDocContrayente() != null && guardarParaReemplazoSirc.getNumDocContrayente() != null) {
                    if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        if (guardarParaReemplazoSirc.getClaseDocContrayente().equals(rcmNuevo.getClaseDocContrayente().getClaseDoc())) {
                            if (guardarParaReemplazoSirc.getNumDocContrayente().equals(numDocElConCeros)) {
                                encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                                encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                                if (encontradosElContrayente != null && encontradosElContrayente.size() > 1) {
                                    elContrayenteEncontradoEnRcm = true;
                                }
                                if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 1) {
                                    elContrayenteEncontradoEnSIRC = true;
                                }
                            } else {
                                encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                                encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                                if (encontradosElContrayente != null && encontradosElContrayente.size() > 0) {
                                    elContrayenteEncontradoEnRcm = true;
                                }
                                if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 0) {
                                    elContrayenteEncontradoEnSIRC = true;
                                }
                            }
                        } else {
                            encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                            encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                            if (encontradosElContrayente != null && encontradosElContrayente.size() > 0) {
                                elContrayenteEncontradoEnRcm = true;
                            }
                            if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 0) {
                                elContrayenteEncontradoEnSIRC = true;
                            }
                        }
                    }
                } else {
                    if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                        encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                        if (encontradosElContrayente != null && encontradosElContrayente.size() > 0) {
                            elContrayenteEncontradoEnRcm = true;
                        }
                        if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 0) {
                            elContrayenteEncontradoEnSIRC = true;
                        }
                    }
                }
                if (guardarParaReemplazoSirc.getClaseDocDeLaContrayente() != null && guardarParaReemplazoSirc.getNumDocDeLaContrayente() != null) {
                    if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        if (guardarParaReemplazoSirc.getClaseDocDeLaContrayente().equals(rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc())) {
                            if (guardarParaReemplazoSirc.getNumDocDeLaContrayente().equals(numDocLaConCeros)) {
                                encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                                encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                                if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 1) {
                                    laContrayenteEncontradaEnRcm = true;
                                }
                                if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 1) {
                                    laContrayenteEncontradaEnSIRC = true;
                                }
                            } else {
                                encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                                encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                                if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 0) {
                                    laContrayenteEncontradaEnRcm = true;
                                }
                                if (encontradosLaContrayenteSIRC != null && encontradosLaContrayenteSIRC.size() > 0) {
                                    laContrayenteEncontradaEnSIRC = true;
                                }
                            }
                        } else {
                            encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                            encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                            if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 0) {
                                laContrayenteEncontradaEnRcm = true;
                            }
                            if (encontradosLaContrayenteSIRC != null && encontradosLaContrayenteSIRC.size() > 0) {
                                laContrayenteEncontradaEnSIRC = true;
                            }
                        }
                    }
                } else {
                    if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                        encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                        if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 0) {
                            laContrayenteEncontradaEnRcm = true;
                        }
                        if (encontradosLaContrayenteSIRC != null && encontradosLaContrayenteSIRC.size() > 0) {
                            laContrayenteEncontradaEnSIRC = true;
                        }
                    }
                }
            } else if (guardarParaReemplazo != null) {
                if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    if (guardarParaReemplazo.getClaseDocContrayente().getClaseDoc().equals(rcmNuevo.getClaseDocContrayente().getClaseDoc())) {
                        if (guardarParaReemplazo.getNumDocContrayente().equals(numDocElConCeros)) {
                            encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                            encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                            if (encontradosElContrayente != null && encontradosElContrayente.size() > 1) {
                                elContrayenteEncontradoEnRcm = true;
                            }
                            if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 1) {
                                elContrayenteEncontradoEnSIRC = true;
                            }
                        } else {
                            encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                            encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                            if (encontradosElContrayente != null && encontradosElContrayente.size() > 0) {
                                elContrayenteEncontradoEnRcm = true;
                            }
                            if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 0) {
                                elContrayenteEncontradoEnSIRC = true;
                            }
                        }
                    } else {
                        if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                            encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(parameterValuesElContrayente);
                            encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                            if (encontradosElContrayente != null && encontradosElContrayente.size() > 0) {
                                elContrayenteEncontradoEnRcm = true;
                            }
                            if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 0) {
                                elContrayenteEncontradoEnSIRC = true;
                            }
                        }
                    }
                }
                if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    if (guardarParaReemplazo.getClaseDocDeLaContrayente().getClaseDoc().equals(rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc())) {
                        if (guardarParaReemplazo.getNumDocContrayente().equals(numDocLaConCeros)) {
                            encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                            encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                            if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 1) {
                                laContrayenteEncontradaEnRcm = true;
                            }
                            if (encontradosElContrayenteSIRC != null && encontradosElContrayenteSIRC.size() > 1) {
                                laContrayenteEncontradaEnSIRC = true;
                            }
                        } else {
                            encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                            encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                            if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 0) {
                                laContrayenteEncontradaEnRcm = true;
                            }
                            if (encontradosLaContrayenteSIRC != null && encontradosLaContrayenteSIRC.size() > 0) {
                                laContrayenteEncontradaEnSIRC = true;
                            }
                        }
                    } else {
                        if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                            encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);
                            encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(parameterValuesLaContrayente);
                            if (encontradosLaContrayente != null && encontradosLaContrayente.size() > 0) {
                                laContrayenteEncontradaEnRcm = true;
                            }
                            if (encontradosLaContrayenteSIRC != null && encontradosLaContrayenteSIRC.size() > 0) {
                                laContrayenteEncontradaEnSIRC = true;
                            }
                        }
                    }
                }

                // }
            }
        }
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (rcmNuevo.getIdRCM() != null) {
                if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    System.out.println("Entro a consultar documento el");
                    encontradosElContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoElContrayenteId(parameterValuesElContrayenteId);
                    encontradosElContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(parameterValuesElContrayenteSirc);
                }
                if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    System.out.println("Entro a consultar documento la");
                    encontradosLaContrayente = postgrabacionRCMConsultasBean.traerRcmsPorTipoYNumeroDocumentoLaContrayenteId(parameterValuesLaContrayenteId);
                    encontradosLaContrayenteSIRC = postgrabacionRCMConsultasBean.traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(parameterValuesLaContrayenteSirc);

                }
            }
        }
//        }
        /**
         * Variables booleanas para llamar los mensajes de nota de divorcio
         */
        if (renderExpedicion || edicionSerialesSessionBean.isEstaEnEdicion()) {
            elContrayenteEncontradoEnRcm = encontradosElContrayente != null && !encontradosElContrayente.isEmpty();
            elContrayenteEncontradoEnSIRC = encontradosElContrayenteSIRC != null && !encontradosElContrayenteSIRC.isEmpty();
            laContrayenteEncontradaEnRcm = encontradosLaContrayente != null && !encontradosLaContrayente.isEmpty();
            laContrayenteEncontradaEnSIRC = encontradosLaContrayenteSIRC != null && !encontradosLaContrayenteSIRC.isEmpty();
        }
        /**
         * Llamado ala nota de divorcio
         */
        renderNotaDivorcioElContrayente = elContrayenteEncontradoEnRcm || elContrayenteEncontradoEnSIRC;
        renderNotaDivorcioLaContrayente = laContrayenteEncontradaEnRcm || laContrayenteEncontradaEnSIRC;
        renderFormularioPrincipal = false;
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Fechas">
    /**
     * Asigna las fechas al RCM a partir de los datos ingresados en la interfaz,
     * que son de tipo <code>FechaInvalidaDataModel</code>
     */
    public void asignarFechasARCM() {
        if (fechaInscripcion != null) {
            rcmNuevo.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (fechaInscripcion.getFechaString().length() <= 10) {
                rcmNuevo.setFechaInscripcionINV(fechaInscripcion.getFechaString());
            }
        } else {
            rcmNuevo.setFechaInscripcion(fechaCelebracionMatrimonio.getFechaDate());
            rcmNuevo.setFechaInscripcionINV(fechaCelebracionMatrimonio.getFechaString());
        }
        if (fechaCelebracionMatrimonio != null) {
            rcmNuevo.setFechaCelebracionMatrimonio(fechaCelebracionMatrimonio.getFechaDate());
            if (fechaCelebracionMatrimonio.getFechaString().length() <= 10) {
                rcmNuevo.setFechaCelebracionMatrimonioINV(fechaCelebracionMatrimonio.getFechaString());
            }
        }
        if (fechaNacimientoElContrayente != null && fechaNacimientoElContrayente.getFechaString() != null) {
            rcmNuevo.setFechaNacElContrayente(fechaNacimientoElContrayente.getFechaDate());
            if (fechaNacimientoElContrayente.getFechaString().length() <= 10) {
                rcmNuevo.setFechaNacElContrayenteINV(fechaNacimientoElContrayente.getFechaString());
            }
        }
        if (fechaNacimientoLaContrayente != null && fechaNacimientoLaContrayente.getFechaString() != null) {
            rcmNuevo.setFechaNacLaContrayente(fechaNacimientoLaContrayente.getFechaDate());
            if (fechaNacimientoLaContrayente.getFechaString().length() <= 10) {
                rcmNuevo.setFechaNacLaContrayenteINV(fechaNacimientoLaContrayente.getFechaString());
            }
        }
        if (fechaCapitulaciones != null && fechaCapitulaciones.getFechaString() != null) {
            rcmNuevo.setFechaOtorgamientoEscritura(fechaCapitulaciones.getFechaDate());
            if (fechaCapitulaciones.getFechaString().length() <= 10) {
                rcmNuevo.setFechaOtorgamientoEscrituraINV(fechaCapitulaciones.getFechaString());
            }
        }
        rcmNuevo.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
    }

    /**
     * Alimenta las fechas de nacimiento de los contrayentes
     *
     * @param fechaNacElContrayente Fecha de nacimiento del contrayente
     * @param fechaNacLaContrayente Fecha de nacimiento de la contrayente
     */
    public void alimentarDataModelFechasContrayentes(Date fechaNacElContrayente, Date fechaNacLaContrayente) {
        fechaNacimientoElContrayente = new FechaInvalidaDataModel();
        fechaNacimientoLaContrayente = new FechaInvalidaDataModel();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        if (rcmNuevo.getFechaNacElContrayente() != null) {
            fechaNacimientoElContrayente.setFechaString(sdf.format(rcmNuevo.getFechaNacElContrayente()));
        }
        if (rcmNuevo.getFechaNacLaContrayente() != null) {
            fechaNacimientoLaContrayente.setFechaString(sdf.format(rcmNuevo.getFechaNacLaContrayente()));
        }
    }

    /**
     * Alimenta los modelos de fecha inválida cuando se selecciona un Rcm
     * encontrado
     */
    public void alimentarFechasRegistroEncontrado() {
        fechaCelebracionMatrimonio = new FechaInvalidaDataModel();
        fechaCapitulaciones = new FechaInvalidaDataModel();
        fechaNacimientoElContrayente = new FechaInvalidaDataModel();
        fechaNacimientoLaContrayente = new FechaInvalidaDataModel();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        if (rcmNuevo != null) {
            if (rcmNuevo.getFechaCelebracionMatrimonio() != null) {
                fechaCelebracionMatrimonio.setFechaString(sdf.format(rcmNuevo.getFechaCelebracionMatrimonio()));
            }
            if (rcmNuevo.getFechaOtorgamientoEscritura() != null) {
                fechaCapitulaciones.setFechaString(sdf.format(rcmNuevo.getFechaOtorgamientoEscritura()));
            }
            if (rcmNuevo.getFechaNacElContrayente() != null) {
                fechaNacimientoElContrayente.setFechaString(sdf.format(rcmNuevo.getFechaNacElContrayente()));
            }
            if (rcmNuevo.getFechaNacLaContrayente() != null) {
                fechaNacimientoLaContrayente.setFechaString(sdf.format(rcmNuevo.getFechaNacLaContrayente()));
            }
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Asignar numeros de documento a tipo tomo y folio">
    /**
     * Asigna el número de documento cuando se selecciona Registro Civil de tomo
     * y folio como tipo de documento
     */
    public void asignarNumerosDocumentoTipoTomoYFolio() {
        rcxDataModel = new RcXDataModel(rcmNuevo);
        if ((numeroTomoDocumentoElContrayente != null && !numeroTomoDocumentoElContrayente.equals(""))
                && (numeroFolioDocumentoElContrayente != null && !numeroFolioDocumentoElContrayente.equals(""))) {
            rcxDataModel.setNumeroDocumentoTipoTomoYFolioElContrayente(numeroTomoDocumentoElContrayente, numeroFolioDocumentoElContrayente, codigoOficinaElContrayente + tipoRegistroElContrayente);
        }
        if ((numeroTomoDocumentoLaContrayente != null && !numeroTomoDocumentoLaContrayente.equals(""))
                && (numeroFolioDocumentoLaContrayente != null && !numeroFolioDocumentoLaContrayente.equals(""))) {
            rcxDataModel.setNumeroDocumentoTipoTomoYFolioLaContrayente(numeroTomoDocumentoLaContrayente, numeroFolioDocumentoLaContrayente, codigoOficinaLaContrayente + tipoRegistroLaContrayente);
        }
        if ((numeroTomoDocumentoDenunciante != null && !numeroTomoDocumentoDenunciante.equals(""))
                && (numeroFolioDocumentoDenunciante != null && !numeroFolioDocumentoDenunciante.equals(""))) {
            rcxDataModel.setNumeroDocumentoTipoTomoYFolioElDenunciante(numeroTomoDocumentoDenunciante, numeroFolioDocumentoDenunciante, codigoOficinaElDenunciante + tipoRegistroElDenunciante);
        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Alimentar datos contrayentes">
    /**
     * Alimenta los datos de los contrayentes cuando se encuentran en alguna
     * validación
     *
     * @param elContrayente Un <code>String[]</code> con los elementos así:
     * <p>
     * elContrayente[0]: primerApellidoContrayente</p>
     * <p>
     * elContrayente[1]: segundoApellidoContrayente</p>
     * <p>
     * elContrayente[2]: primerNombreContrayente</p>
     * <p>
     * elContrayente[3]: segundoNombreContrayente</p>
     * @param laContrayente Un <code>String[]</code> con los elementos así:
     * <p>
     * laContrayente[0]: primerApellidoLaContrayente</p>
     * <p>
     * laContrayente[1]: segundoApellidoLaContrayente</p>
     * <p>
     * laContrayente[2]: primerNombreLaContrayente</p>
     * <p>
     * laContrayente[3]: segundoNombreLaContrayente</p>
     * @param fechasNacimiento Un<code>Date</code> con los elementos así:
     * <p>
     * fechasNacimiento[0]: fechaNacElContrayente</p>
     * <p>
     * fechasNacimiento[1]: fechaNacLaContrayente</p>
     * @throws Exception Cuando los vectores enviados no cumplen las longitudes
     * requeridas o cuando alguno es <i>null</i>
     */
    public void alimentarDatosContrayentes(String[] elContrayente, String[] laContrayente, Date[] fechasNacimiento) throws Exception {
        if (elContrayente == null || elContrayente.length != 4
                || laContrayente == null || laContrayente.length != 4
                || fechasNacimiento == null || fechasNacimiento.length != 2) {
            throw new Exception("Error en configuración de arreglos enviados al método");
        }
        if (elContrayente[0] != null) {
            rcmNuevo.setPrimerApellidoContrayente(elContrayente[0]);
        }
        if (elContrayente[1] != null) {
            rcmNuevo.setSegundoApellidoContrayente(elContrayente[1]);
        }
        if (elContrayente[2] != null) {
            rcmNuevo.setPrimerNombreContrayente(elContrayente[2]);
        }
        if (elContrayente[3] != null) {
            rcmNuevo.setSegundoNombreContrayente(elContrayente[3]);
        }
        if (fechasNacimiento[0] != null) {
            rcmNuevo.setFechaNacElContrayente(fechasNacimiento[0]);
        }
        if (laContrayente[0] != null) {
            rcmNuevo.setPrimerApellidoDeLaContrayente(laContrayente[0]);
        }
        if (laContrayente[1] != null) {
            rcmNuevo.setSegundoApellidoDeLaContrayente(laContrayente[1]);
        }
        if (laContrayente[2] != null) {
            rcmNuevo.setPrimerNombreDeLaContrayente(laContrayente[2]);
        }
        if (laContrayente[3] != null) {
            rcmNuevo.setSegundoNombreDeLaContrayente(laContrayente[3]);
        }
        if (fechasNacimiento[1] != null) {
            rcmNuevo.setFechaNacLaContrayente(fechasNacimiento[1]);
        }
        alimentarDataModelFechasContrayentes(fechasNacimiento[0], fechasNacimiento[1]);
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Fecha formateada">
    /**
     * Obtiene la fecha formateada para agragarlo a una nota
     *
     * @param fecha La fecha a formatear
     * @return La fecha formateada
     */
    public String obtenerFechaFormateadaParaNota(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="lanzar mensaje">
    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    //</editor-fold>
    
    //<editor-fold desc="validar fechas invalidas" defaultstate="collapsed">
    //<editor-fold desc="Validar fecha de inscripcion" defaultstate="collapsed">
    /**
     * Metodo que valida la fecha de inscripcion de el registro RCM
     */
    public void validarFechaInscripcion() {
        FechaInvalidaDataModel fecha = fechaInscripcion;
        Integer idCampo = Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION());
        Integer idFaltaFecha = Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FECHA_INSCRIPCION());
        Integer idFechaInvalida = Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA());
        String fechaInvalidaMsg = PropertyGetter.getLanguegeProperty("comunes.mensajefaltafechainscripcionofechainvalida");
        String fechaInscripcionInvalida = PropertyGetter.getLanguegeProperty("comunes.comentariofechainscripcioninvalida");
        String faltaFecha = PropertyGetter.getLanguegeProperty("comunes.comentariofaltafecha");
        String fechaSuperiorActual = PropertyGetter.getLanguegeProperty("comunes.comentarioFechaSuperiorActual");
        String fechaSuperiosActualMsg = PropertyGetter.getLanguegeProperty("comunes.comentarioFechaSuperiorActualmsg");
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                if (fechaEncontrado != null && fechaInscripcion != null) {
                    String fechaI = obtenerFechaFormateadaParaConsulta(fechaInscripcion.getFechaDate());
                    if (fechaEncontrado.equals(fechaI)) {
                        System.out.println("Las fechas son iguales asi que la observacion persiste");
                    } else if (fechaInscripcion == null) {
                        lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
                        observacionesBean.agregarObservacionRCM(idFaltaFecha, idCampo, faltaFecha, true, false);
                    } else {
                        observacionesBean.eliminarObservacionRCM(idFaltaFecha, idCampo, false);
                    }
                    if (fechaInscripcion != null) {
                        observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo);
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                        sdf.setLenient(false);
                        try {
                            if (fecha != null) {
                                Date d = sdf.parse(fecha.getFechaString());
                                if (d.after(Calendar.getInstance().getTime())) {
                                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaSuperiosActualMsg);
                                    observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaSuperiorActual, true, false);
                                } else {
                                    observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo, false);
                                }
                            }
                        } catch (ParseException ex) {
                            lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaInvalidaMsg);
                            observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaInscripcionInvalida, true, false);
                        }
                    }
                } else if (fechaInscripcion == null) {
                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
                    observacionesBean.agregarObservacionRCM(idFaltaFecha, idCampo, faltaFecha, true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idFaltaFecha, idCampo, false);
                }
                if (fechaInscripcion != null) {
                    observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    sdf.setLenient(false);
                    try {
                        if (fecha != null) {
                            Date d = sdf.parse(fecha.getFechaString());
                            if (d.after(Calendar.getInstance().getTime())) {
                                lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaSuperiosActualMsg);
                                observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaSuperiorActual, true, false);
                            } else {
                                observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo, false);
                            }
                        }
                    } catch (ParseException ex) {
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaInvalidaMsg);
                        observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaInscripcionInvalida, true, false);
                    }
                }
            } else if (fechaInscripcion == null) {
                lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
                observacionesBean.agregarObservacionRCM(idFaltaFecha, idCampo, faltaFecha, true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idFaltaFecha, idCampo, false);
            }
            if (fechaInscripcion != null) {
                observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                try {
                    if (fecha != null) {
                        Date d = sdf.parse(fecha.getFechaString());
                        if (d.after(Calendar.getInstance().getTime())) {
                            lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaSuperiosActualMsg);
                            observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaSuperiorActual, true, false);
                        } else {
                            observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo, false);
                        }
                    }
                } catch (ParseException ex) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaInvalidaMsg);
                    observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaInscripcionInvalida, true, false);
                }
            }
        } else if (fechaInscripcion == null) {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "INFORMACIÓN", fechaInvalidaMsg);
            observacionesBean.agregarObservacionRCM(idFaltaFecha, idCampo, faltaFecha, true, false);
        } else {
            observacionesBean.eliminarObservacionRCM(idFaltaFecha, idCampo, false);
        }
        if (fechaInscripcion != null) {
            observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            try {
                if (fecha != null) {
                    Date d = sdf.parse(fecha.getFechaString());
                    if (d.after(Calendar.getInstance().getTime())) {
                        lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaSuperiosActualMsg);
                        observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaSuperiorActual, true, false);
                    } else {
                        observacionesBean.eliminarObservacionRCM(idFechaInvalida, idCampo, false);
                    }
                }
            } catch (ParseException ex) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaInvalidaMsg);
                observacionesBean.agregarObservacionRCM(idFechaInvalida, idCampo, fechaInscripcionInvalida, true, false);
            }
        }
    }

    //</editor-fold>
    //<editor-fold desc="Validar fecha matrimonio" defaultstate="collapsed">
    /**
     * Metodo que valida la fecha de celebracion de matrimonio ingresada sea
     * valida y no sea mayor que la fecha de inscripción
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que llame al metodo {@link #validarRangoFechaCelebracionMatrimonio()
     * validarRangoFechaCelebracionMatrimonio}</li>
     * </ul>
     * <p>José Polo - 2017-09-28.</p>
     */
    public void validarFechaCelebracionMatrimonio() {
        validarRangoFechaCelebracionMatrimonio();
        fechaCelebracionMenorFechaInscripcion();
    }

    /**
     * Metodo que valida la fecha de celebracion de matrimonio ingresada este
     * dentro de un rango de fechas valido.
     */
    public void validarRangoFechaCelebracionMatrimonio() {
        Integer idCampo = Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO());
        FechaInvalidaDataModel fecha = fechaCelebracionMatrimonio;
        Integer idFechaInvalidaMatrimonio = Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA());
        Integer idFechaOtro = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
        String fechaSuperiosActualMsg = PropertyGetter.getLanguegeProperty("comunes.comentarioFechaSuperiorActualmsg");
        String fechaMatrimonioSuperior = PropertyGetter.getLanguegeProperty("comunes.comentarioFechaMatrimonioSuperior");
        String fechaMatrimonioInvalidaMsg = PropertyGetter.getLanguegeProperty("comunes.comentarioFechaMatrimonioMsg");
        observacionesBean.eliminarObservacionRCM(idFechaOtro, idCampo, false);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            if (fecha != null) {
                Date d = sdf.parse(fecha.getFechaString());
                if (d.after(Calendar.getInstance().getTime())) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaSuperiosActualMsg);
                    observacionesBean.agregarObservacionRCM(idFechaOtro, idCampo, fechaMatrimonioSuperior, true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idFechaOtro, idCampo, false);
                }
                observacionesBean.eliminarObservacionRCM(idFechaInvalidaMatrimonio, idCampo);
            }
        } catch (ParseException ex) {
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "INFORMACIÓN", fechaMatrimonioInvalidaMsg);
            observacionesBean.agregarObservacionRCM(idFechaInvalidaMatrimonio, idCampo, "Fecha de Acto o Hecho Inválida", true, false);
        }
    }
    //</editor-fold>

    //<editor-fold desc="Validar fecha de matrimonio menor fecha inscripcion" defaultstate="collapsed">
    /**
     * Metodo que valida si la fecha de inscripcion es mayor a la fecha d
     * ecelebracion de matrimonio, y si es asi asigna observacion
     */
    public void fechaCelebracionMenorFechaInscripcion() {
        Integer idFechaIncripcionPosterior = Integer.parseInt(observacionesBean.getOBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO());
        String fechaInscripcionMayorMatrimonio = PropertyGetter.getLanguegeProperty("comunes.comentarioFechasInscripcionYMatrimonio");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            Date fechaInscripcionM = sdf.parse(fechaInscripcion.getFechaString());
            Date fechaMatrimonio = sdf.parse(fechaCelebracionMatrimonio.getFechaString());
            if (fechaMatrimonio.after(fechaInscripcionM)) {
                observacionesBean.agregarObservacionRCM(idFechaIncripcionPosterior, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()),
                        fechaInscripcionMayorMatrimonio, true, false);
            } else {
                observacionesBean.eliminarObservacionRCM(idFechaIncripcionPosterior, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()), false);
            }
        } catch (ParseException e) {
            observacionesBean.eliminarObservacionRCM(idFechaIncripcionPosterior, Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()), false);
        }
    }

    //</editor-fold>
    //<editor-fold desc="Validad fecha de capitulaciones menor fecha inscripcion" defaultstate="collapsed">
    /**
     * Metodo que valida si la fecha de capitulacuiones es mayor a la fecha d
     * einscrcipcion, y si es asi asigna observacion
     */
    public void fechaInscripcionMenosFechaCapitulaciones() {
        Integer idFechaOtro = Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA());
        String fechaIndcripcionMayorCapitulaciones = PropertyGetter.getLanguegeProperty("comunes.comentariofechaescritura");
        if (fechaInscripcion != null && fechaCapitulaciones != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            try {
                Date inscripcion = sdf.parse(fechaInscripcion.getFechaString());
                Date capitulacion = sdf.parse(fechaCapitulaciones.getFechaString());
                if (capitulacion.after(inscripcion)) {
                    observacionesBean.agregarObservacionRCM(idFechaOtro,
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA()),
                            fechaIndcripcionMayorCapitulaciones, true, false);
                } else {
                    observacionesBean.eliminarObservacionRCM(idFechaOtro,
                            Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA()),
                            false);
                }
            } catch (ParseException e) {
                LOG.log(Level.SEVERE, fechaIndcripcionMayorCapitulaciones, e);

            }
        }
    }

    //</editor-fold>
    //<editor-fold desc="Validar fecha de insccripcion vacia" defaultstate="collapsed">
    /**
     * Metodo que valida si la fecha de inscripcion esta vacia, y si es asi
     * asigna la fecha d ecelebracion de matrimonio
     */
    public void fechaInscripcionVacia() {
        FechaInvalidaDataModel fecha = fechaCelebracionMatrimonio;
        if (fechaInscripcion == null && fechaCelebracionMatrimonio != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            try {
                Date fechaMatrimonio = sdf.parse(fechaCelebracionMatrimonio.getFechaString());
                rcmNuevo.setFechaInscripcion(fechaMatrimonio);
                fechaInscripcion = fechaCelebracionMatrimonio;
            } catch (ParseException e) {
                rcmNuevo.setFechaInscripcion(fecha.getFechaDate());
            }
        }
    }
    //</editor-fold>

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Borrador">
    /**
     * Metodo que abre el dialogo para imprimir el borrador, redirigirse a
     * edicion de un registro, o terminar la aplicacion
     */
    public void abrirDialogoImprimirBorrador() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').show();");
    }

    /**
     * Metodo que llama a la impresion del borrador, donde se muestra el fisico
     * de el registro guardado
     *
     * @return
     */
    public String imprimirBorrador() {
        if (rcmNuevo.getIdRCM() != null) {
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.setAttribute("impresionBorradorTipoRC", Rcm.class.getSimpleName().toUpperCase());
            sesion.setAttribute("impresionBorradorRC", rcmNuevo.getIdRCM());
        }
        return "imprimirBorradorRCM.xhtml";
    }

    /**
     * Metodo que oculta el dialogo de impresion de borrador, y finaliza el
     * proceso.
     */
    public void ocultarDialogoImprimirBorrardor() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').hide();");
        buildCtrl();
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            redirigirAEdicionDeSeriales();
        }
    }

    // <editor-fold desc="Redirigir A Edicion Seriales" defaultstate="collapsed">
    /**
     * Realiza un redireccionamiento a la interfaz de "Edicion de Seriales"
     */
    public void redirigirAEdicionDeSeriales() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        try {
            String modulo = super.getRequestParameterMap().get("modulo").toString();
            String item = super.getRequestParameterMap().get("item").toString();
            ec.redirect("/srcw/edicionRegistroCivil.xhtml?modulo="+modulo+"&item="+item);
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, null, ex);
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                    "No fue posible volver a la Edicion de Seriales");
        }
    }
    // </editor-fold>

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Obtener oficina">
    /**
     * Metodo para obtener el tipo de oficina y cargarla al formulario principal
     *
     * @return , la descripcion de la oficina
     */
    public String obtenerTipoOficina() {
        if (rcmNuevo.getCodOficinaRCM() != null) {
            TipoOficina tipoOficina = rcmNuevo.getCodOficinaRCM().getTipoOficina();
            if (tipoOficina != null) {
                String descripcionOficina = tipoOficina.getDescripcion();
                return descripcionOficina;
            }
        }
        return null;
    }

    /**
     * Metodo que obtiene el codigo de la oficina de registro para luego
     * cargarla a el formulario principal
     *
     * @return, el codigo de la oficina de registro
     */
    public String obtenerCodigoOficina() {
        if (rcmNuevo.getCodOficinaRCM() != null) {
            String codOficina = rcmNuevo.getCodOficinaRCM().getCodOficina();
            return codOficina;
        }
        return null;
    }

    /**
     * Obtiene la descripcion de la oficina de registro
     *
     * @return, la descripcion d ela oficina de registro
     */
    public String obtenerDescripcionOficina() {
        if (rcmNuevo.getCodOficinaRCM() != null) {
            String descOficina = rcmNuevo.getCodOficinaRCM().getDescripcion();
            return descOficina;
        }
        return null;
    }
    //</editor-fold>   

    //<editor-fold defaultstate="collapsed" desc="Metodo cargarDatosAElFormulario">
    /**
     * Metodo que carga los datos al formulario principal, si se trata de un
     * reemplazo, carga los datos al formulario principal para ser reemplazados,
     * si se trata de una edicion cargar los datos a todo el rcm, para ser
     * editados
     *
     * @param id, recibe el id de el RCM a editar o reemplazar.
     */
    public void cargarDatosAElFormulario(Integer id) {
        System.out.println("Entro a CARGAR DATOS AL FORMULARIO");

        if (id != null) {
            rcmEncontrado = postgrabacionRCMConsultasBean.consultaPorIdRCM(id);;
            System.out.println("ENCONTRO RCM POR ID");
        } else {
            rcmEncontrado = RcmParser.sircRcmToRcm(guardarParaReemplazoSirc);
            System.out.println("SIRC RCM TO RCM OK");
        }
        this.setRcmNuevo(rcmEncontrado);
        try {
            cargarHijoLegitimo(rcmEncontrado.getIdRCM());

        } catch (Exception ex) {
            Logger.getLogger(PostGrabarExpedirRCMBean.class
                    .getName()).
                    log(Level.SEVERE, origen, ex);
        }
        if (rcmEncontrado.getNumDocContrayente() != null) {
            numeroDocElEncontrado = rcmEncontrado.getNumDocContrayente();
        } else {
            numeroDocElEncontrado = "";
        }
        if (rcmEncontrado.getNumDocDeLaContrayente() != null) {
            numeroDocEllaEncontrado = rcmEncontrado.getNumDocDeLaContrayente();
        } else {
            numeroDocEllaEncontrado = "";
        }
        if (rcmEncontrado.getClaseDocContrayente() != null) {
            claseDocElEncontrado = rcmEncontrado.getClaseDocContrayente().getClaseDoc();
        }
        if (rcmEncontrado.getClaseDocDeLaContrayente() != null) {
            claseDocEllaEncontrado = rcmEncontrado.getClaseDocDeLaContrayente().getClaseDoc();
        }
        if (rcmEncontrado.getFechaInscripcion() != null) {
            fechaEncontrado = rcmEncontrado.getFechaInscripcion().toString();
        } else if (rcmEncontrado.getFechaInscripcionINV() != null) {
            fechaEncontrado = rcmEncontrado.getFechaInscripcionINV();
        }
        if (rcmNuevo.getOrigenRegistroPost() == null) {
            validarOrigenTomoOSerial();
        }
        if (rcmEncontrado.getClaseDocDeclarante() != null) {
            somtipoDocumentoDenuncianteSerialListener();
            if (rcmEncontrado.getClaseDocDeclarante() != null) {
                if (rcmEncontrado.getClaseDocDeclarante().getClaseDoc().
                        equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                    List<String> numeroDocD = tipoDocTomoYfolioCargar(rcmEncontrado.getNumDocDeclarante());
                    if (numeroDocD.size() == 3) {
                        if (numeroDocD.get(0) != null) {
                            setNumeroTomoDocumentoDenunciante(numeroDocD.get(0));
                        }
                        if (numeroDocD.get(1) != null) {
                            setNumeroFolioDocumentoDenunciante(numeroDocD.get(1));
                        }
                        if (numeroDocD.get(2) != null) {
                            String oficina = numeroDocD.get(2);
                            setCodigoOficinaElDenunciante(oficina.substring(0, 3));
                            setTipoRegistroElDenunciante(oficina.substring(3, oficina.length()));
                        }
                    }
                }
            }
        }
        renderTipoDocumentoDeclaranteJuridico = (rcmNuevo.getTipoDeclarante() != null) && (rcmNuevo.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")));
        if (opcionSeleccionada != 2) {
            if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                rcmNuevo.setClaseDocContrayente(tipoDocEl);
                rcmNuevo.setNumDocContrayente(numDocEl);
                rcmNuevo.setClaseDocDeLaContrayente(tipoDocElla);
                rcmNuevo.setNumDocDeLaContrayente(numDocElla);
                rcmNuevo.setFuncionarioQueAutoriza(null);
                rcmNuevo.setTipoDocAntecedente(null);
                rcmNuevo.setNumeDocAntecedente(null);
                especificarOficinaBean.setOficinaDeRegistro(null);
                cargarNombresYApellidosAlFormulario();
                setNotaOtroDocAntecedente(null);
                setDescripcionAdicionalDeclarante(null);
                if (fechaParaReemplazo != null) {
                    try {
                        DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
                        df.setLenient(false);
                        Date fechaFormateada = df.parse(fechaParaReemplazo.getFechaString());
                        rcmNuevo.setFechaInscripcion(fechaFormateada);
                    } catch (ParseException e) {
                        setFechaInscripcion(fechaParaReemplazo);
                    }
                } else {
                    rcmNuevo.setFechaInscripcion(null);
                }
                rcmNuevo.setNotas(null);
                rcmNuevo.setNotasIRG(null);
                rcmNuevo.setSerial(serial);
                System.out.println("ACA CARGO OK 1");
            }
        }
        try {
            rcmAntiguo = (Rcm) rcmEncontrado.clone();
            System.out.println("ACA CARGO OK 2");

        } catch (CloneNotSupportedException ex) {
            Logger.getLogger(PostGrabarExpedirRCMBean.class
                    .getName()).log(Level.SEVERE, null, ex);
            System.out.println(
                    "ACA SE REVENTO");

            this.setRcmAntiguo(rcmEncontrado);
        }
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (rcmNuevo.getTipoDocAntecedente().getCodTipoDocAntecedente() != null) {
                metodoCuandoSeleccionoTipoAntecedenteReemplazoListener();
                metodoCuandoSeleccionoTipoAntecedenteListener();
                somTipoDocumentoElContrayenteSerialListener();
                somtipoDocumentoLaContrayenteSerialListener();
                if (rcmEncontrado.getClaseDocContrayente() != null) {
                    if (rcmEncontrado.getClaseDocContrayente().getClaseDoc().
                            equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                        List<String> numeroDocEL = tipoDocTomoYfolioCargar(rcmEncontrado.getNumDocContrayente());
                        if (numeroDocEL.size() == 3) {
                            if (numeroDocEL.get(0) != null) {
                                setNumeroTomoDocumentoElContrayente(numeroDocEL.get(0));
                            }
                            if (numeroDocEL.get(1) != null) {
                                setNumeroFolioDocumentoElContrayente(numeroDocEL.get(1));
                            }
                            if (numeroDocEL.get(2) != null) {
                                String oficina = numeroDocEL.get(2);
                                setCodigoOficinaElContrayente(oficina.substring(0, 3));
                                setTipoRegistroElContrayente(oficina.substring(3, oficina.length()));
                            }
                        }
                    }
                }
                if (rcmEncontrado.getClaseDocDeLaContrayente() != null) {
                    if (rcmEncontrado.getClaseDocDeLaContrayente().getClaseDoc().
                            equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                        List<String> numeroDocLa = tipoDocTomoYfolioCargar(rcmEncontrado.getNumDocDeLaContrayente());
                        if (numeroDocLa.size() == 3) {
                            if (numeroDocLa.get(0) != null) {
                                setNumeroTomoDocumentoLaContrayente(numeroDocLa.get(0));
                            }
                            if (numeroDocLa.get(1) != null) {
                                setNumeroFolioDocumentoLaContrayente(numeroDocLa.get(1));
                            }
                            if (numeroDocLa.get(2) != null) {
                                String oficina = numeroDocLa.get(2);
                                setCodigoOficinaLaContrayente(oficina.substring(0, 3));
                                setTipoRegistroLaContrayente(oficina.substring(3, oficina.length()));
                            }
                        }
                    }
                }
                if (rcmEncontrado.getClaseDocDeclarante() != null) {
                    if (rcmEncontrado.getClaseDocDeclarante().getClaseDoc().
                            equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                        List<String> numeroDocD = tipoDocTomoYfolioCargar(rcmEncontrado.getNumDocDeclarante());
                        if (numeroDocD.size() == 3) {
                            if (numeroDocD.get(0) != null) {
                                setNumeroTomoDocumentoDenunciante(numeroDocD.get(0));
                            }
                            if (numeroDocD.get(1) != null) {
                                setNumeroFolioDocumentoDenunciante(numeroDocD.get(1));
                            }
                            if (numeroDocD.get(2) != null) {
                                String oficina = numeroDocD.get(2);
                                setCodigoOficinaElDenunciante(oficina.substring(0, 3));
                                setTipoRegistroElDenunciante(oficina.substring(3, oficina.length()));
                            }
                        }
                    }
                }
            }

            fechaNacimientoElContrayente = cargarFechaNacimientoElContrayente(rcmEncontrado);
            fechaNacimientoLaContrayente = cargarFechaNacimientoLaContrayente(rcmEncontrado);
        }
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            fechaInscripcion = cargarFechaInscripcion(rcmEncontrado);
        }
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            if (rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                    || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(REGISTRO_CIVIL)
                    || rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
                fechaNacimientoElContrayente = cargarFechaNacimientoElContrayente(rcmEncontrado);
            }
            if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                    || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(REGISTRO_CIVIL)
                    || rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
                fechaNacimientoLaContrayente = cargarFechaNacimientoLaContrayente(rcmEncontrado);
            }
        }
        setDescEntidadQueAcredita(obtenerDescripcionEntidadQueAcreditaCargar(rcmEncontrado));
        fechaCelebracionMatrimonio = cargarFechaCeleMatrimonio(rcmEncontrado);
        fechaCapitulaciones = cargarFechaEscritura(rcmEncontrado);
        if (rcmNuevo.getPaisCelebracion() != null) {
            cargarDepartamentos(rcmNuevo.getPaisCelebracion());
            if (rcmNuevo.getDeptoCelebracion() != null) {
                cargarMunicipio(rcmNuevo.getPaisCelebracion(), rcmNuevo.getDeptoCelebracion());
            }
        }
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            /**
             * Carga las observaciones al RCM
             */
            List<ObservacionesRCM> observacionesEncontradas = edicionSerialesSessionBean.getObservacionesRCM();
            observacionesBean.setObservacionesRCMList(observacionesEncontradas);
//        //Cargar las notas del registro a editar
            List<NotaConInfoAdicional> notasAgregadasRCM = edicionSerialesSessionBean.getNotasRCM();
            cargarNotas(notasAgregadasRCM);
            //Cargar las firmas seleccionadas
//            notasBean.setNotasConInfoAdicionalRCMSeleccionadasListReemplazo(                      
//                    NotasUtilities.obtenerNotasConInfoAdicional(rcmEncontrado.getNotas()));
            cargarFirmas();
            Oficina oficinaEncontrada = rcmEncontrado.getCodOficinaRCM();
            if (oficinaEncontrada != null) {
                System.out.println("encontro oficina " + oficinaEncontrada.getCodOficina());
                cargarOficinaEnDataTable(oficinaEncontrada);
                this.rcmNuevo.setCodOficinaRCM(especificarOficinaBean.getOficinaDeRegistro());
            } else {
                System.out.println("No encontro oficina");
            }
        }

        System.out.println("ACA CARGO OK 3");
    }

    public FechaInvalidaDataModel cargarFechaInscripcion(Rcm rcmEncontrado) {
        FechaInvalidaDataModel fechaInscripcionL = new FechaInvalidaDataModel();
        if (rcmEncontrado.getFechaInscripcion() != null) {
            fechaInscripcionL.setFechaDate(rcmEncontrado.getFechaInscripcion());
            fechaInscripcionL.setFechaString(obtenerFechaFormateada(rcmEncontrado.getFechaInscripcion()));
            return fechaInscripcionL;
        } else if (rcmEncontrado.getFechaInscripcionINV() != null) {
            fechaInscripcionL.setFechaString(rcmEncontrado.getFechaInscripcionINV());
            return fechaInscripcionL;
        }
        return null;
    }

    public FechaInvalidaDataModel cargarFechaNacimientoElContrayente(Rcm rcmEncontrado) {
        FechaInvalidaDataModel fechaInscripcionL = new FechaInvalidaDataModel();
        if (rcmEncontrado.getFechaNacElContrayente() != null) {
            fechaInscripcionL.setFechaDate(rcmEncontrado.getFechaNacElContrayente());
            fechaInscripcionL.setFechaString(obtenerFechaFormateada(rcmEncontrado.getFechaNacElContrayente()));
            return fechaInscripcionL;
        } else if (rcmEncontrado.getFechaNacElContrayenteINV() != null) {
            fechaInscripcionL.setFechaString(rcmEncontrado.getFechaNacElContrayenteINV());
            return fechaInscripcionL;
        }
        return null;
    }

    public FechaInvalidaDataModel cargarFechaNacimientoLaContrayente(Rcm rcmEncontrado) {
        FechaInvalidaDataModel fechaInscripcionL = new FechaInvalidaDataModel();
        if (rcmEncontrado.getFechaNacLaContrayente() != null) {
            fechaInscripcionL.setFechaDate(rcmEncontrado.getFechaNacLaContrayente());
            fechaInscripcionL.setFechaString(obtenerFechaFormateada(rcmEncontrado.getFechaNacLaContrayente()));
            return fechaInscripcionL;
        } else if (rcmEncontrado.getFechaNacLaContrayenteINV() != null) {
            fechaInscripcionL.setFechaString(rcmEncontrado.getFechaNacLaContrayenteINV());
            return fechaInscripcionL;
        }
        return null;
    }

    public FechaInvalidaDataModel cargarFechaCeleMatrimonio(Rcm rcmEncontrado) {
        FechaInvalidaDataModel fechaInscripcionL = new FechaInvalidaDataModel();
        if (rcmEncontrado.getFechaCelebracionMatrimonio() != null) {
            fechaInscripcionL.setFechaDate(rcmEncontrado.getFechaCelebracionMatrimonio());
            fechaInscripcionL.setFechaString(obtenerFechaFormateada(rcmEncontrado.getFechaCelebracionMatrimonio()));
            return fechaInscripcionL;
        } else if (rcmEncontrado.getFechaCelebracionMatrimonioINV() != null) {
            fechaInscripcionL.setFechaString(rcmEncontrado.getFechaCelebracionMatrimonioINV());
            return fechaInscripcionL;
        }
        return null;
    }

    public FechaInvalidaDataModel cargarFechaEscritura(Rcm rcmEncontrado) {
        FechaInvalidaDataModel fechaInscripcionL = new FechaInvalidaDataModel();
        if (rcmEncontrado.getFechaOtorgamientoEscritura() != null) {
            fechaInscripcionL.setFechaDate(rcmEncontrado.getFechaOtorgamientoEscritura());
            fechaInscripcionL.setFechaString(obtenerFechaFormateada(rcmEncontrado.getFechaOtorgamientoEscritura()));
            return fechaInscripcionL;
        }
        return null;
    }

    public void cargarHijoLegitimo(Integer idRcm) throws Exception {
        listaHijos = postgrabacionRCMConsultasBean.traerHijoLegitimo(idRcm);
    }

    /**
     * Obtinene el nombre de la entidad que acredita el matrimonio
     *
     * @param rcmEncontrado
     * @return Nombre entidad que acredita
     */
    public String obtenerDescripcionEntidadQueAcredita(Rcm rcmEncontrado) {
        if (rcmEncontrado.getCodOficinaRCM() != null) {
            String descOficina = rcmEncontrado.getCodOficinaRCM().getDescripcion();
            return descOficina;
        }
        return null;
    }

    /**
     * Obtinene el nombre de la entidad que acredita el matrimonio
     *
     * @param rcmEncontrado
     * @return Nombre entidad que acredita
     */
    public String obtenerDescripcionEntidadQueAcreditaCargar(Rcm rcmEncontrado) {
        if (rcmEncontrado.getEntidadQueAcredita() != null) {
            try {
                Oficina oficinaEntidad = new Oficina();
                oficinaEntidad = postgrabacionRCMConsultasBean.consultarEntidad(rcmEncontrado.getEntidadQueAcredita());
                String descOficina = oficinaEntidad.getDescripcion();
                return descOficina;

            } catch (Exception ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).
                        log(Level.SEVERE, origen, ex);
            }
        }
        return null;
    }

    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    /**
     * Metodo que redirige a la interfaz principal de edicion de seriales
     */
    public void volverAEdicionDeSeriales() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
            try {
                ec.redirect("/srcw/edicionRegistroCivil.xhtml");

            } catch (IOException ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, null, ex);
                lanzarMensaje(FacesMessage.SEVERITY_WARN,
                        "Advertencia",
                        "No fue posible volver a la Edicion de Seriales");
            }
        }
    }

    public void cargarNombresYApellidosAlFormulario() {
        if (!rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                && !rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(REGISTRO_CIVIL)
                && !rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
            rcmNuevo.setPrimerApellidoContrayente(null);
            rcmNuevo.setSegundoApellidoContrayente(null);
            rcmNuevo.setPrimerNombreContrayente(null);
            rcmNuevo.setSegundoNombreContrayente(null);
            rcmNuevo.setFechaNacElContrayente(null);
        } else {
            rcmNuevo.setPrimerApellidoContrayente(null);
            rcmNuevo.setSegundoApellidoContrayente(null);
            rcmNuevo.setPrimerNombreContrayente(null);
            rcmNuevo.setSegundoNombreContrayente(null);
            rcmNuevo.setFechaNacElContrayente(null);
            fechaNacimientoElContrayente = null;
        }
        if (!rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                && !rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(REGISTRO_CIVIL)
                && !rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
            rcmNuevo.setPrimerApellidoDeLaContrayente(null);
            rcmNuevo.setSegundoApellidoDeLaContrayente(null);
            rcmNuevo.setPrimerNombreDeLaContrayente(null);
            rcmNuevo.setSegundoNombreDeLaContrayente(null);
            rcmNuevo.setFechaNacLaContrayente(null);
        } else {
            rcmNuevo.setPrimerApellidoDeLaContrayente(null);
            rcmNuevo.setSegundoApellidoDeLaContrayente(null);
            rcmNuevo.setPrimerNombreDeLaContrayente(null);
            rcmNuevo.setSegundoNombreDeLaContrayente(null);
            rcmNuevo.setFechaNacLaContrayente(null);
            fechaNacimientoLaContrayente = null;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Rcm de tomo y folio" defaultstate="collapsed">
    /**
     * Metodo que toma el numero de documento de tipo tomo y folio, y lo divide
     * para ser cargado a los distintos formularios
     *
     * @param numeroDocumetoTipoTomoYFolio, numero de documento de tipo tomo y
     * folio
     * @return, una lista con el documento dividido para ser asignado a los
     * campos de el formulario
     */
    public List<String> tipoDocTomoYfolioCargar(String numeroDocumetoTipoTomoYFolio) {
        List<String> regresar = new ArrayList<String>();
        String[] dato = numeroDocumetoTipoTomoYFolio.split(",");
        regresar.addAll(Arrays.asList(dato));
        String quitarT = regresar.get(0);
        String quitarF = regresar.get(1);
        String[] sinT = quitarT.split(":");
        String[] sinF = quitarF.split(":");
        regresar.set(0, sinT[1]);
        regresar.set(1, sinF[1]);
        return regresar;
    }

    //</editor-fold>
    //<editor-fold desc="cargar oficina a tabla" defaultstate="collapsed">
    /**
     * Carga la oficina en la datatable, filtrando los registros para que
     * apareca solamente dicha oficina ya seleccionada
     *
     * @param oficinaACargar La oficina a cargar en la datatable
     */
    private void cargarOficinaEnDataTable(Oficina oficinaACargar) {
        if (oficinaACargar != null) {
            List<Oficina> oficinasFiltradas = new ArrayList<Oficina>();
            oficinasFiltradas.add(oficinaACargar);
            especificarOficinaBean.setOficinasFiltradas(oficinasFiltradas);
            especificarOficinaBean.setOficinaDeRegistro(oficinaACargar);
        }

    }
    //</editor-fold>

    // <editor-fold desc="Cargar Notas" defaultstate="collapsed">
    /**
     * Carga las notas del registro a editar en la interfaz
     *
     * @param rcdAEditar El registro a editar (elegido en edicion de seriales)
     */
    private void cargarNotas(List<NotaConInfoAdicional> notasAgregadasRCM) {
        for (NotaConInfoAdicional notaAgregada : notasAgregadasRCM) {
            //Si la nota agregada es NOTA_OTRO_COMENTARIO y aun falta por cargar
            //la descripcion del declarante o la descripcion del documento presentado...
            if (notaAgregada.getCodigo().equals(Integer.parseInt(NOTA_OTRO_COMENTARIO))
                    && (descripcionAdicionalDeclarante == null || notaOtroDocAntecedente == null)) {
                //Verificar si la descripcion de la nota contiene la descripcion de un tipo de declarante juridico
                boolean agregoDescDeclarante = false;
                for (TipoDeclaranteJuridicoRCx tipoDeclaranteJuridicoRCx : claseDocumentoDenuncianteJuridico) {
                    String descripcionTipoDeclaranteJuridico = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico();
                    if (notaAgregada.getDescripcionAdicional().contains(descripcionTipoDeclaranteJuridico + " - ")) {
                        String descAdicional = notaAgregada.getDescripcionAdicional();
                        descAdicional = descAdicional.replaceAll(descripcionTipoDeclaranteJuridico + " - ", "");
                        //Cargar la descripcion del declarante en la interfaz
                        if (descripcionAdicionalDeclarante == null) {
                            descripcionAdicionalDeclarante = descAdicional;
                        }
                        agregoDescDeclarante = true;
                        break;
                    }
                }
                if (agregoDescDeclarante) {
                    continue;
                }
                //Verificar si la descripcion de la nota contiene el codigo de un tipo de documento antecedente
                boolean agregoDescDocPresentado = false;
                for (TipoAntecedenteRCx tipoAntecedenteRCx : antecedentesDocs) {
                    String codigoTipoDocumentoAntecedente = tipoAntecedenteRCx.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();
                    if (notaAgregada.getDescripcionAdicional().contains(codigoTipoDocumentoAntecedente + " - ")) {
                        String descAdicional = notaAgregada.getDescripcionAdicional();
                        descAdicional = descAdicional.replaceAll(codigoTipoDocumentoAntecedente + " - ", "");
                        //Cargar la descripcion del declarante en la interfaz
                        if (notaOtroDocAntecedente == null) {
                            notaOtroDocAntecedente = descAdicional;
                        }
                        agregoDescDocPresentado = true;
                        break;
                    }
                }
                if (agregoDescDocPresentado) {
                    continue;
                }
                boolean agregoDescDocPresentadoReemplazo = false;
                for (TipoAntecedenteRCx tipoAntecedenteRCx : antecedentesDocsReemplazo) {
                    String codigoTipoDocumentoAntecedente = tipoAntecedenteRCx.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();
                    if (notaAgregada.getDescripcionAdicional().contains(codigoTipoDocumentoAntecedente + " - ")) {
                        String descAdicional = notaAgregada.getDescripcionAdicional();
                        descAdicional = descAdicional.replaceAll(codigoTipoDocumentoAntecedente + " - ", "");
                        //Cargar la descripcion del declarante en la interfaz
                        if (notaOtroDocAntecedente == null) {
                            notaOtroDocAntecedente = descAdicional;
                        }
                        agregoDescDocPresentadoReemplazo = true;
                        break;
                    }
                }
                if (agregoDescDocPresentadoReemplazo) {
                    continue;
                }
            }

            //Si la nota NOTA_OTRO_COMENTARIO no pertenecia ni a la descripcion del declarante
            //ni a la descripcion del documento presentado, entonces agregarla a la lista
            //de notas seleccionadas por el usuario (datatable pestaña notas)
            if (renderExpedicion) {
                if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasList() != null) {
                    notasBean.getNotasConInfoAdicionalRCMSeleccionadasList().add(notaAgregada);
                }
            }
            if (renderReemplazo || renderContrayentesReemplazo) {
                if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo() != null) {
                    notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo().add(notaAgregada);
                }
            }
        }

        //Cargar informacion en la datatable de notas
        if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasList() != null) {
            for (NotaConInfoAdicional notaConInfoAdic : notasBean.getNotasConInfoAdicionalRCMList()) {
                for (NotaConInfoAdicional notaConInfoAdicSeleccionada : notasBean.getNotasConInfoAdicionalRCMSeleccionadasList()) {
                    if (notaConInfoAdic.getCodigo().equals(notaConInfoAdicSeleccionada.getCodigo())) {
                        notaConInfoAdic.setDescripcionAdicional(notaConInfoAdicSeleccionada.getDescripcionAdicional());
                        notaConInfoAdic.setFechaInscripcion(notaConInfoAdicSeleccionada.getFechaInscripcion());
                        notaConInfoAdic.setTieneFirma(notaConInfoAdicSeleccionada.isTieneFirma());
                        break;
                    }
                }
            }
        }
        if (notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo() != null) {
            for (NotaConInfoAdicional notaConInfoAdic : notasBean.getNotasConInfoAdicionalRCMListReemplazo()) {
                for (NotaConInfoAdicional notaConInfoAdicSeleccionada : notasBean.getNotasConInfoAdicionalRCMSeleccionadasListReemplazo()) {
                    if (notaConInfoAdic.getCodigo().equals(notaConInfoAdicSeleccionada.getCodigo())) {
                        notaConInfoAdic.setDescripcionAdicional(notaConInfoAdicSeleccionada.getDescripcionAdicional());
                        notaConInfoAdic.setFechaInscripcion(notaConInfoAdicSeleccionada.getFechaInscripcion());
                        notaConInfoAdic.setTieneFirma(notaConInfoAdicSeleccionada.isTieneFirma());
                        break;
                    }
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Firmas" defaultstate="collapsed">
    /**
     * Carga las firmas seleccionadas en la interfaz
     */
    private void cargarFirmas() {
        for (ObservacionesRCM observacionRCM : observacionesBean.getObservacionesRCMList()) {
            boolean faltaFirmaDeclarante = observacionRCM.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()));
            boolean faltaFirmaFuncionarioAutoriza = observacionRCM.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()));

            if (faltaFirmaDeclarante) {
                verificacionFirmasSeleccionadasList.add("FD");
            }
            if (faltaFirmaFuncionarioAutoriza) {
                verificacionFirmasSeleccionadasList.add("FF");
            }
        }
    }

    // </editor-fold>
    //<editor-fold desc="Documento sin informacion y numero de documento vacio" defaultstate="collapsed">
    /**
     * Metodo que valida los documento sin informacion y asigna un valor a sus
     * respectivas variables,
     *
     */
    public void validarClaseDocSinInformacionYNumeroVacio() {
        if (rcmNuevo.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
            if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
                if (rcmNuevo.getNumDocContrayente().equals("0000000000")) {
                    rcmNuevo.setNumDocContrayente(null);
                }
            }
        }
        if (rcmNuevo.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
            if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
                if (rcmNuevo.getNumDocDeLaContrayente().equals("0000000000")) {
                    rcmNuevo.setNumDocDeLaContrayente(null);
                }
            }
        }
        if (rcmNuevo.getClaseDocDeclarante() != null) {
            if (rcmNuevo.getClaseDocDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (rcmNuevo.getNumDocDeclarante() != null && rcmNuevo.getNumDocDeclarante().length() > 0) {
                    if (rcmNuevo.getNumDocDeclarante().equals("0000000000")) {
                        rcmNuevo.setNumDocDeclarante(null);
                    }
                }
            }
        }
    }
    //</editor-fold>

    //<editor-fold desc="Guardar para adjudicar al rcm" defaultstate="collapsed">
    /**
     * Metodo que guarda las variables de el contrayente, la contrayente y el
     * denunciante, para ser usadas y comparadas en el formulario principal
     */
    public void guardarNumerosYNombres() {
        if (rcmNuevo.getNumDocContrayente() != null && rcmNuevo.getNumDocContrayente().length() > 0) {
            numDocEl = rcmNuevo.getNumDocContrayente();
        } else {
            numDocEl = "";
        }
        if (rcmNuevo.getNumDocDeLaContrayente() != null && rcmNuevo.getNumDocDeLaContrayente().length() > 0) {
            numDocElla = rcmNuevo.getNumDocDeLaContrayente();
        } else {
            numDocElla = "";
        }

        if (rcmNuevo.getClaseDocContrayente() != null) {
            tipoDocEl = rcmNuevo.getClaseDocContrayente();
        }
        if (rcmNuevo.getClaseDocDeLaContrayente() != null) {
            tipoDocElla = rcmNuevo.getClaseDocDeLaContrayente();
        }
        if (rcmNuevo.getSerial() != null && rcmNuevo.getSerial().length() > 0) {
            serial = rcmNuevo.getSerial();
        }
        if (fechaInscripcion != null) {
            fechaParaReemplazo = fechaInscripcion;
        }
    }

    /**
     * Metodo que guarda las variables de el contrayente, la contrayente y el
     * denunciante, para ser usadas y comparadas en el formulario principal
     */
    public void guardarNombresYApellidosRCM() {
        if (rcmNuevo.getPrimerNombreContrayente() != null && rcmNuevo.getPrimerNombreContrayente().length() > 0) {
            nombreEl1 = rcmNuevo.getPrimerNombreContrayente();
        } else {
            nombreEl1 = " ";
        }
        if (rcmNuevo.getSegundoNombreContrayente() != null && rcmNuevo.getSegundoNombreContrayente().length() > 0) {
            nombreEl2 = rcmNuevo.getSegundoNombreContrayente();
        } else {
            nombreEl2 = " ";
        }
        if (rcmNuevo.getPrimerApellidoContrayente() != null && rcmNuevo.getPrimerApellidoContrayente().length() > 0) {
            apellidoEl1 = rcmNuevo.getPrimerApellidoContrayente();
        } else {
            apellidoEl1 = " ";
        }
        if (rcmNuevo.getSegundoApellidoContrayente() != null && rcmNuevo.getSegundoApellidoContrayente().length() > 0) {
            apellidoEl2 = rcmNuevo.getSegundoApellidoContrayente();
        } else {
            apellidoEl2 = " ";
        }
        if (rcmNuevo.getSegundoApellidoContrayente() != null && rcmNuevo.getSegundoApellidoContrayente().length() > 0) {
            apellidoEl2 = rcmNuevo.getSegundoApellidoContrayente();
        }
        if (rcmNuevo.getPrimerNombreDeLaContrayente() != null && rcmNuevo.getPrimerNombreDeLaContrayente().length() > 0) {
            nombreLa1 = rcmNuevo.getPrimerNombreDeLaContrayente();
        } else {
            nombreLa1 = " ";
        }
        if (rcmNuevo.getSegundoNombreDeLaContrayente() != null && rcmNuevo.getSegundoNombreDeLaContrayente().length() > 0) {
            nombreLa2 = rcmNuevo.getSegundoNombreDeLaContrayente();
        } else {
            nombreLa2 = " ";
        }
        if (rcmNuevo.getPrimerApellidoDeLaContrayente() != null && rcmNuevo.getPrimerApellidoDeLaContrayente().length() > 0) {
            apellidoLa1 = rcmNuevo.getPrimerApellidoDeLaContrayente();
        } else {
            apellidoLa1 = " ";
        }
        if (rcmNuevo.getSegundoApellidoDeLaContrayente() != null && rcmNuevo.getSegundoApellidoDeLaContrayente().length() > 0) {
            apellidoLa2 = rcmNuevo.getSegundoApellidoDeLaContrayente();
        } else {
            apellidoLa2 = " ";
        }

        if (rcmNuevo.getFechaNacElContrayente() != null) {
            try {
                nacimientoEl = obtenerFechaFormateadaParaConsulta(rcmNuevo.getFechaNacElContrayente());

            } catch (Exception ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            nacimientoEl = " ";
        }

        if (rcmNuevo.getFechaNacLaContrayente() != null) {
            try {
                nacimientoElla = obtenerFechaFormateadaParaConsulta(rcmNuevo.getFechaNacLaContrayente());

            } catch (Exception ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            nacimientoElla = " ";
        }
    }

    /**
     * Metodo que guarda las variables de el contrayente, la contrayente y el
     * denunciante, para ser usadas y comparadas en el formulario principal
     */
    public void guardarNombresYApellidosDenunciante() {
        if (rcmNuevo.getClaseDocDeclarante() != null) {
            claseDocD = rcmNuevo.getClaseDocDeclarante().getClaseDoc();
        }

        if (rcmNuevo.getNumDocDeclarante() != null) {
            numDocD = rcmNuevo.getNumDocDeclarante();
        }
        if (rcmNuevo.getPrimerNombreDenunciante() != null) {
            nombreD1 = rcmNuevo.getPrimerNombreDenunciante();
        } else {
            nombreD1 = " ";
        }
        if (rcmNuevo.getSegundoNombreDenunciante() != null) {
            nombreD2 = rcmNuevo.getSegundoNombreDenunciante();
        } else {
            nombreD2 = " ";
        }
        if (rcmNuevo.getPrimerApellidoDenunciante() != null) {
            apellidoD1 = rcmNuevo.getPrimerApellidoDenunciante();
        } else {
            apellidoD1 = " ";
        }
        if (rcmNuevo.getSegundoApellidoDenunciante() != null) {
            apellidoD2 = rcmNuevo.getSegundoApellidoDenunciante();
        } else {
            apellidoD2 = " ";
        }
    }

    //</editor-fold>
    //<editor-fold desc="metodo que valida el declarate juridico" defaultstate="collpased">
    /**
     * Metodo que valida si el declarante es de tipo natural y si viene nulo
     */
    public void validarDeclarante() {
        if (renderTipoDocumentoDeclaranteJuridico) {
            rcmNuevo.setClaseDocDeclarante(null);
            rcmNuevo.setNumDocDeclarante(null);
            rcmNuevo.setPrimerApellidoDenunciante(null);
            rcmNuevo.setSegundoApellidoDenunciante(null);
            rcmNuevo.setPrimerApellidoDenunciante(null);
            rcmNuevo.setSegundoApellidoDenunciante(null);
        } else if (rcmNuevo.getTipoDeclarante() != null) {
            rcmNuevo.setTipoDeclaranteJuridico(null);
            descripcionAdicionalDeclarante = null;
        }
    }

    //</editor-fold>
    // <editor-fold desc="Obtener Fecha Formateada Para Consulta" defaultstate="collapsed">
    /**
     * Obtiene la fecha formateada para agragarlo a una nota
     *
     * @param fecha La fecha a formatear
     * @return La fecha formateada
     */
    public String obtenerFechaFormateadaParaConsulta(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Fecha Formateada Para Notas" defaultstate="collapsed">
    /**
     * Obtiene la fecha formateada para agragarlo a una nota
     *
     * @param fecha La fecha a formatear
     * @return La fecha formateada
     */
    public Date obtenerFechaFormateadaParaNotas(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("yyyyMMdd");
            String fechaFormateadaString = df.format(fecha);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            try {
                Date fechaFormateada = sdf.parse(fechaFormateadaString);
                return fechaFormateada;

            } catch (ParseException ex) {
                Logger.getLogger(PostGrabarExpedirRCMBean.class
                        .getName()).log(Level.SEVERE, null, ex);
            }
        }
        return null;

    }

    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateadaNotaSirc(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("ddMMyyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Editar Observaciones" defaultstate="collapsed">
    /**
     * Elimina todas las observaciones del registro RCM y guarda las nuevas
     *
     * @param rcmNuevo El registro RCM a Guardar
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void editarObservaciones(Rcm rcmNuevo) throws Exception {
        eliminarObservacionesExistentes(rcmNuevo);
        guardarNuevasObservaciones(rcmNuevo);
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Nuevas Observaciones expedicion" defaultstate="collapsed">
    /**
     * Guarda las nuevas observaciones al registro RCM
     *
     * @param rcm El registro RCM al cual asignarle las observaciones
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void guardarNuevasObservaciones(Rcm rcm) throws Exception {
        if (rcm.getIdRCM() != null) {
            //Guardar las observaciones agregadas
            for (ObservacionesRCM observacionRCM : observacionesBean.getObservacionesRCMList()) {
                //Asignarle el serial a cada observacion
                observacionRCM.setSerial(rcm.getSerial());
                //Asignarle la fecha de inscripcion a cada observacion
                if (rcm.getFechaInscripcion() != null) {
                    observacionRCM.setFechaInscripcion(rcm.getFechaInscripcion());
                }
                //Asignarle el id del registro RCM guardado
                observacionRCM.setIdRCM(rcm.getIdRCM());
                //Guardar la observacion
                observacionRCM.setId(null);
                observacionesBean.guardarObservacionRCM(observacionRCM);
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR,
                    "Observaciones no Almacenadas",
                    "EL registro RCM no tiene asignado un ID");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observaciones Existentes" defaultstate="collapsed">
    /**
     * Elimina las observaciones del registro RCM
     *
     * @param rcm El registro RCM al cual eliminarle las observaciones
     * @throws Exception La excepcion lanzada en caso de que falle la
     * persistencia
     */
    public void eliminarObservacionesExistentes(Rcm rcm) throws Exception {
        if (rcm.getIdRCM() != null) {
            //Obtener observaciones existentes
            List<ObservacionesRCM> observacionesExistentes = observacionesBean.obtenerObservacionesRCMporIdRCM(rcm.getIdRCM());
            //Eliminar las observaciones existentes
            for (ObservacionesRCM observacionRCM : observacionesExistentes) {
                observacionesBean.eliminarObservacionRCM(observacionRCM);
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Observaciones Existentes No Eliminadas", "No fue posible eliminar las observaciones existentes");
        }
    }
    // </editor-fold>

    //<editor-fold desc="Validad oficina por filtro" defaultstate="collapsed">
    /**
     * Metodo que filtra las oficinas por el selector
     */
    public void listenerSomOficina() {
        //Buscar si la oficina seleccionada tiene una oficina antigua equivalente
        Oficinaantiguo oficinaAntigua = oficinaAntiguaDao.obtenerOficinaAntiguaEquivalente(oficinaSeleccionada);
        //Si tiene oficina antigua equivalente
        if (oficinaAntigua != null) {
            //Mostrar en pantalla la descripción de la oficina equivalente
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Oficina Antigua Equivalente", oficinaAntigua.getDescripcion());

        }
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="Accesores y mutadores">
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
     * Muestra u oculta los componentes correspondientes a expedición
     *
     * @return Si muestra u oculta los componentes
     */
    public boolean isRenderExpedicion() {
        return renderExpedicion;
    }

    /**
     * * Muestra u oculta los componentes correspondientes a expedición
     *
     * @param renderExpedicion Variable para mostrar u ocultar los componentes
     */
    public void setRenderExpedicion(boolean renderExpedicion) {
        this.renderExpedicion = renderExpedicion;
    }

    public List<Oficina> getListaOficinasFiltradas() {
        return listaOficinasFiltradas;
    }

    public void setListaOficinasFiltradas(List<Oficina> listaOficinasFiltradas) {
        this.listaOficinasFiltradas = listaOficinasFiltradas;
    }

    public void metodoReiniciar() {
        buildCtrl();
        navegacionReemplazoRCMBean.buildCtrl();
    }

    public boolean isIsReemplazarOtro() {
        return isReemplazarOtro;
    }

    public void setIsReemplazarOtro(boolean isReemplazarOtro) {
        this.isReemplazarOtro = isReemplazarOtro;
    }

    public void renderOficinaAction() {
        if (renderOficina) {
            renderOficina = false;
        } else {
            renderOficina = true;
        }
    }

    public boolean isRenderOficina() {
        return renderOficina;
    }

    public void setRenderOficina(boolean renderOficina) {
        this.renderOficina = renderOficina;
    }

    public List<Oficina> getListaOficinas() {
        return listaOficinas;
    }

    public void setListaOficinas(List<Oficina> listaOficinas) {
        this.listaOficinas = listaOficinas;
    }

    public Oficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }

    public void setOficinaSeleccionada(Oficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
    }

    public Rcm getRcmEncontrado() {
        return rcmEncontrado;
    }

    public void setRcmEncontrado(Rcm rcmEncontrado) {
        this.rcmEncontrado = rcmEncontrado;
    }

    public List<HijoLegitimo> getListaHijos() {
        return listaHijos;
    }

    public void setListaHijos(List<HijoLegitimo> listaHijos) {
        this.listaHijos = listaHijos;
    }

    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public boolean isRenderTituloSerial() {
        return renderTituloSerial;
    }

    public void setRenderTituloSerial(boolean renderTituloSerial) {
        this.renderTituloSerial = renderTituloSerial;
    }

    /**
     * Guarda el rcm con los datos de la base
     *
     * @return rcm antiguo
     */
    public Rcm getRcmAntiguo() {
        return rcmAntiguo;
    }

    /**
     * Guarda el rcm con los datos de la base
     *
     * @param rcmAntiguo
     */
    public void setRcmAntiguo(Rcm rcmAntiguo) {
        this.rcmAntiguo = rcmAntiguo;
    }

    /**
     * Variable usada paar enviar un mensajed al usuario atravez de un output
     *
     * @return Si se muestra el mensaje
     */
    public boolean isRenderTextoReemplazo() {
        return renderTextoReemplazo;
    }

    /**
     * Variable usada paar enviar un mensajed al usuario atravez de un output
     *
     * @param renderTextoReemplazo Si se muestra el mensaje
     */
    public void setRenderTextoReemplazo(boolean renderTextoReemplazo) {
        this.renderTextoReemplazo = renderTextoReemplazo;
    }

    /**
     * Bean para consultas simples, se usa para validar los documentos de los
     * scontrayentes
     *
     * @return Los datos de la consulta
     */
    public PostgrabacionRCMConsultasBean getPostgrabacionRCMConsultasBean() {
        return postgrabacionRCMConsultasBean;
    }

    /**
     * Bean para consultas simples, se usa para validar los documentos de los
     * scontrayentes
     *
     * @param postgrabacionRCMConsultasBean Los datos de la consulta
     */
    public void setPostgrabacionRCMConsultasBean(PostgrabacionRCMConsultasBean postgrabacionRCMConsultasBean) {
        this.postgrabacionRCMConsultasBean = postgrabacionRCMConsultasBean;
    }

    /**
     * Muestra u oculta el panel de selección de opción de serial o tomo y folio
     *
     * @return Si muestra u oculta el panel
     */
    public boolean getRenderSeleccionOpcion() {
        return renderSeleccionOpcion;
    }

    /**
     * Habilita o desabilita el requerido de los hijos legitimos
     *
     * @return Si es o no requerido
     */
    public boolean isRenderHijoRequerido() {
        return renderHijoRequerido;
    }

    public boolean isRenderSeleccionOpcionReemplazo() {
        return renderSeleccionOpcionReemplazo;
    }

    public void setRenderSeleccionOpcionReemplazo(boolean renderSeleccionOpcionReemplazo) {
        this.renderSeleccionOpcionReemplazo = renderSeleccionOpcionReemplazo;
    }

    /**
     * Almacena la nota otra en documento antecedente diferente a sin
     * informacion
     *
     * @return una cadena con la nota otro
     */
    public String getNotaOtroDocAntecedente() {
        return notaOtroDocAntecedente;
    }

    /**
     * Variable que renderiza el boton aceptar del formulario serial
     *
     * @return Si se muestra o no el boton aceptar del formulario serial
     */
    public boolean isRenderBotonAceptarTomaSerial() {
        return renderBotonAceptarTomaSerial;
    }

    /**
     * Variable que renderiza el boton aceptar del formulario serial
     *
     * @param renderBotonAceptarTomaSerial Si se muestra o no el boton aceptar
     */
    public void setRenderBotonAceptarTomaSerial(boolean renderBotonAceptarTomaSerial) {
        this.renderBotonAceptarTomaSerial = renderBotonAceptarTomaSerial;
    }

    /**
     * Variable resultado de la validacion del documento del contrayente
     *
     * @return Si el documento es valido o no
     */
    public boolean isClaseDocContrayenteValido() {
        return claseDocContrayenteValido;
    }

    /**
     * Variable resultado de la validacion del documento del contrayente
     *
     * @param claseDocContrayenteValido Variable resultado de la validacion del
     * documento de la contrayente
     */
    public void setClaseDocContrayenteValido(boolean claseDocContrayenteValido) {
        this.claseDocContrayenteValido = claseDocContrayenteValido;
    }

    /**
     * Variable resultado de la validacion del documento de la contrayente
     *
     * @return Si el documento es valido o no
     */
    public boolean isClaseDocLaContrayenteValido() {
        return claseDocLaContrayenteValido;
    }

    /**
     * Variable resultado de la validacion del documento de la contrayente
     *
     * @param claseDocLaContrayenteValido Variable resultado de la validacion
     * del documento de la contrayente
     */
    public void setClaseDocLaContrayenteValido(boolean claseDocLaContrayenteValido) {
        this.claseDocLaContrayenteValido = claseDocLaContrayenteValido;
    }

    /**
     * Lista usada para guaradar las firmas seleccionadas
     *
     * @return Firmas seleccionadas
     */
    public List<String> getVerificacionFirmasSeleccionadasList() {
        return verificacionFirmasSeleccionadasList;
    }

    /**
     * Lista usada para guaradar las firmas seleccionadas
     *
     * @param verificacionFirmasSeleccionadasList Firmas seleccionadas
     */
    public void setVerificacionFirmasSeleccionadasList(List<String> verificacionFirmasSeleccionadasList) {
        this.verificacionFirmasSeleccionadasList = verificacionFirmasSeleccionadasList;
    }

    public List<RcmDataModel> getRcmEncontrados() {
        return rcmEncontrados;
    }

    public void setRcmEncontrados(List<RcmDataModel> rcmEncontrados) {
        this.rcmEncontrados = rcmEncontrados;
    }

    /**
     * Trea el Bean donde se asigna el serial interno a los registros de tomo y
     * folio
     *
     * @return EL serial interno del registro de tomo y folio
     */
    public SerialInternoBean getSerialInternoBean() {
        return serialInternoBean;
    }

    /**
     * Trea el Bean donde se asigna el serial interno a los registros de tomo y
     * folio
     *
     * @param serialInternoBean EL serial interno del registro de tomo y folio
     */
    public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
        this.serialInternoBean = serialInternoBean;
    }

    /**
     * variable de tipo String que se llena con el nombre de la entidad que
     * acredita el matrimonio
     *
     * @return Nombre d ela netidad que acredita el matrimonio
     */
    public String getDescEntidadQueAcredita() {
        return descEntidadQueAcredita;
    }

    /**
     * variable de tipo String que se llena con el nombre de la entidad que
     * acredita el matrimonio
     *
     * @param descEntidadQueAcredita
     */
    public void setDescEntidadQueAcredita(String descEntidadQueAcredita) {
        this.descEntidadQueAcredita = descEntidadQueAcredita;
    }

    /**
     * variable que guarda momentaneamente el objeto sircRCM para el reemplazo
     *
     * @return
     */
    public SircRCM getGuardarParaReemplazoSirc() {
        return guardarParaReemplazoSirc;
    }

    /**
     * variable que guarda momentaneamente el objeto sircRCM para el reemplazo
     *
     * @param guardarParaReemplazoSirc
     */
    public void setGuardarParaReemplazoSirc(SircRCM guardarParaReemplazoSirc) {
        this.guardarParaReemplazoSirc = guardarParaReemplazoSirc;
    }

    /**
     * Variable que sirve para continuar a index desde toma serial y
     * contrayentes
     *
     * @return True si se retorna
     */
    public boolean isRenderIndexSerial() {
        return renderIndexSerial;
    }

    /**
     * Variable que sirve para continuar a index desde toma serial y
     * contrayentes
     *
     * @param renderIndexSerial
     */
    public void setRenderIndexSerial(boolean renderIndexSerial) {
        this.renderIndexSerial = renderIndexSerial;
    }

    /**
     * Almacena la nota otra en documento antecedente diferente a sin
     * informacion
     *
     * @param notaOtroDocAntecedente variable para la nota
     */
    public void setNotaOtroDocAntecedente(String notaOtroDocAntecedente) {
        this.notaOtroDocAntecedente = notaOtroDocAntecedente;
    }

    /**
     * Habilita o desabilita el requerido de los hijos legitimos
     *
     * @param renderHijoRequerido
     */
    public void setRenderHijoRequerido(boolean renderHijoRequerido) {
        this.renderHijoRequerido = renderHijoRequerido;
    }

    /**
     * Muestra u oculta el panel de selección de opción de serial o tomo y folio
     *
     * @param renderSeleccionOpcion Variable para mostrar u ocultar el panel
     */
    public void setRenderSeleccionOpcion(boolean renderSeleccionOpcion) {
        this.renderSeleccionOpcion = renderSeleccionOpcion;
    }

    /**
     * Muestra u oculta los componentes correspondientes a reemplazo
     *
     * @return Si muestra u oculta los componentes
     */
    public boolean isRenderReemplazo() {
        return renderReemplazo;
    }

    /**
     * Muestra u oculta los componentes correspondientes a reemplazo
     *
     * @param renderReemplazo Variable para mostrar u ocultar los componentes
     */
    public void setRenderReemplazo(boolean renderReemplazo) {
        this.renderReemplazo = renderReemplazo;
    }

    /**
     * Llamado al managedBean de Observaciones
     *
     * @return El ManagedBean
     */
    public ObservacionesBean getObservacionesBean() {
        return observacionesBean;
    }

    /**
     * Llamado al managedBean de Observaciones
     *
     * @param observacionesBean El ManagedBean
     */
    public void setObservacionesBean(ObservacionesBean observacionesBean) {
        this.observacionesBean = observacionesBean;
    }

    public String getCodTipoDocAntecedente() {
        return codTipoDocAntecedente;
    }

    public void setCodTipoDocAntecedente(String codTipoDocAntecedente) {
        this.codTipoDocAntecedente = codTipoDocAntecedente;
    }

    public RcXDataModel getRcxDataModel() {
        return rcxDataModel;
    }

    public void setRcxDataModel(RcXDataModel rcxDataModel) {
        this.rcxDataModel = rcxDataModel;
    }

    public List<RcXDataModel> getRcxDataModelList() {
        return rcxDataModelList;
    }

    public void setRcxDataModelList(List<RcXDataModel> rcxDataModelList) {
        this.rcxDataModelList = rcxDataModelList;
    }

    public List<RcXDataModel> getFiltereRrcxDataModelList() {
        return filtereRrcxDataModelList;
    }

    public void setFiltereRrcxDataModelList(List<RcXDataModel> filtereRrcxDataModelList) {
        this.filtereRrcxDataModelList = filtereRrcxDataModelList;
    }

    /**
     * Se maneja esta variable para obtener el <code>HijoLegitimo</code> que se
     * selecciona para ser sacado de la lista
     *
     * @return El <code>HijoLegitimo</code> seleccionado
     */
    public HijoLegitimo getHijoLegitimoSeleccionado() {
        return hijoLegitimoSeleccionado;
    }

    /**
     * Se maneja esta variable para obtener el <code>HijoLegitimo</code> que se
     * selecciona para ser sacado de la lista
     *
     * @param hijoLegitimoSeleccionado El <code>HijoLegitimo</code> seleccionado
     */
    public void setHijoLegitimoSeleccionado(HijoLegitimo hijoLegitimoSeleccionado) {
        this.hijoLegitimoSeleccionado = hijoLegitimoSeleccionado;
    }

    public NavegacionReemplazoRCMBean getNavegacionReemplazoRCMBean() {
        return navegacionReemplazoRCMBean;
    }

    public void setNavegacionReemplazoRCMBean(NavegacionReemplazoRCMBean navegacionReemplazoRCMBean) {
        this.navegacionReemplazoRCMBean = navegacionReemplazoRCMBean;
    }

    public boolean isRenderTipoDocumentoDeclaranteJuridico() {
        return renderTipoDocumentoDeclaranteJuridico;
    }

    public void setRenderTipoDocumentoDeclaranteJuridico(boolean renderTipoDocumentoDeclaranteJuridico) {
        this.renderTipoDocumentoDeclaranteJuridico = renderTipoDocumentoDeclaranteJuridico;
    }

    public FechaInvalidaDataModel getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }

    public void setFechaCelebracionMatrimonio(FechaInvalidaDataModel fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }

    public FechaInvalidaDataModel getFechaNacimientoElContrayente() {
        return fechaNacimientoElContrayente;
    }

    public void setFechaNacimientoElContrayente(FechaInvalidaDataModel fechaNacimientoElContrayente) {
        this.fechaNacimientoElContrayente = fechaNacimientoElContrayente;
    }

    public FechaInvalidaDataModel getFechaNacimientoLaContrayente() {
        return fechaNacimientoLaContrayente;
    }

    public void setFechaNacimientoLaContrayente(FechaInvalidaDataModel fechaNacimientoLaContrayente) {
        this.fechaNacimientoLaContrayente = fechaNacimientoLaContrayente;
    }

    public FechaInvalidaDataModel getFechaCapitulaciones() {
        return fechaCapitulaciones;
    }

    public void setFechaCapitulaciones(FechaInvalidaDataModel fechaCapitulaciones) {
        this.fechaCapitulaciones = fechaCapitulaciones;
    }

    public boolean isElContrayenteTieneNotasDivorcio() {
        return elContrayenteTieneNotasDivorcio;
    }

    public void setElContrayenteTieneNotasDivorcio(boolean elContrayenteTieneNotasDivorcio) {
        this.elContrayenteTieneNotasDivorcio = elContrayenteTieneNotasDivorcio;
    }

    public boolean isLaContrayenteTieneNotasDivorcio() {
        return laContrayenteTieneNotasDivorcio;
    }

    public void setLaContrayenteTieneNotasDivorcio(boolean laContrayenteTieneNotasDivorcio) {
        this.laContrayenteTieneNotasDivorcio = laContrayenteTieneNotasDivorcio;
    }

    public boolean isRenderContrayentesReemplazo() {
        return renderContrayentesReemplazo;
    }

    public void setRenderContrayentesReemplazo(boolean renderContrayentesReemplazo) {
        this.renderContrayentesReemplazo = renderContrayentesReemplazo;
    }

    public boolean isRenderCamposOficina() {
        return renderCamposOficina;
    }

    public void setRenderCamposOficina(boolean renderCamposOficina) {
        this.renderCamposOficina = renderCamposOficina;
    }

    public boolean isRenderDataTable() {
        return renderDataTable;
    }

    public void setRenderDataTable(boolean renderDataTable) {
        this.renderDataTable = renderDataTable;
    }

    public boolean isRenderTableSirc() {
        return renderTableSirc;
    }

    public boolean isRenderDialogo() {
        return renderDialogo;
    }

    public void setRenderDialogo(boolean renderDialogo) {
        this.renderDialogo = renderDialogo;
    }

    public void setRenderTableSirc(boolean renderTableSirc) {
        this.renderTableSirc = renderTableSirc;
    }

    public NotasBean getNotasBean() {
        return notasBean;
    }

    public void setNotasBean(NotasBean notasBean) {
        this.notasBean = notasBean;
    }

    public boolean isRenderContrayentesReemplazo2() {
        return renderContrayentesReemplazo2;
    }

    public void setRenderContrayentesReemplazo2(boolean renderContrayentesReemplazo2) {
        this.renderContrayentesReemplazo2 = renderContrayentesReemplazo2;
    }

    public boolean isRenderContrayentesReemplazo3() {
        return renderContrayentesReemplazo3;
    }

    public void setRenderContrayentesReemplazo3(boolean renderContrayentesReemplazo3) {
        this.renderContrayentesReemplazo3 = renderContrayentesReemplazo3;
    }

    public Rcm getRcmSeleccionadoReemplazo() {
        return rcmSeleccionadoReemplazo;
    }

    public void setRcmSeleccionadoReemplazo(Rcm rcmSeleccionadoReemplazo) {
        this.rcmSeleccionadoReemplazo = rcmSeleccionadoReemplazo;
    }

    public Rcm getGuardarParaReemplazo() {
        return guardarParaReemplazo;
    }

    public void setGuardarParaReemplazo(Rcm guardarParaReemplazo) {
        this.guardarParaReemplazo = guardarParaReemplazo;
    }

    public boolean isRenderNumDocAntecedente() {
        return renderNumDocAntecedente;
    }

    public void setRenderNumDocAntecedente(boolean renderNumDocAntecedente) {
        this.renderNumDocAntecedente = renderNumDocAntecedente;
    }

    /**
     * Muestra u oculta el panel para asignar nota de divorcio al contrayente
     *
     * @return Si muestra u oculta el panel
     */
    public boolean isRenderNotaDivorcioElContrayente() {
        return renderNotaDivorcioElContrayente;
    }

    /**
     * Muestra u oculta el panel para asignar nota de divorcio al contrayente
     *
     * @param renderNotaDivorcioElContrayente Si muestra u oculta el panel
     */
    public void setRenderNotaDivorcioElContrayente(boolean renderNotaDivorcioElContrayente) {
        this.renderNotaDivorcioElContrayente = renderNotaDivorcioElContrayente;
    }

    /**
     * Muestra u oculta el panel para asignar nota de divorcio a la contrayente
     *
     * @return Si muestra u oculta el panel
     */
    public boolean isRenderNotaDivorcioLaContrayente() {
        return renderNotaDivorcioLaContrayente;
    }

    /**
     * Define si se muestra el campo de selección de fecha de celebración del
     * matrimonio
     *
     * @return
     */
    public boolean isRenderFechaCelebracion() {
        return renderFechaCelebracion;
    }

    /**
     * Muestra u oculta el panel para asignar nota de divorcio a la contrayente
     *
     * @param renderNotaDivorcioLaContrayente Si muestra u oculta el panel
     */
    public void setRenderNotaDivorcioLaContrayente(boolean renderNotaDivorcioLaContrayente) {
        this.renderNotaDivorcioLaContrayente = renderNotaDivorcioLaContrayente;
    }

    public MensajesBean getMensajesBean() {
        return mensajesBean;
    }

    public void setMensajesBean(MensajesBean mensajesBean) {
        this.mensajesBean = mensajesBean;
    }

    /**
     * Este atributo sirve para definir si se ha seleccionado o no un registro
     * de la tabla de registros encontrados
     *
     * @return si se ha seleccionado o no un registro
     */
    public boolean isRegistroSeleccionado() {
        return registroSeleccionado;
    }

    /**
     * Este atributo sirve para definir si se ha seleccionado o no un registro
     * de la tabla de registros encontrados
     *
     * @param registroSeleccionado si se ha seleccionado o no un registro
     */
    public void setRegistroSeleccionado(boolean registroSeleccionado) {
        this.registroSeleccionado = registroSeleccionado;
    }

    public String getDescripcionAdicionalDeclarante() {
        return descripcionAdicionalDeclarante;
    }

    public void setDescripcionAdicionalDeclarante(String descripcionAdicionalDeclarante) {
        this.descripcionAdicionalDeclarante = descripcionAdicionalDeclarante;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento del contrayente
     *
     * @return El número de tomo
     */
    public String getNumeroTomoDocumentoElContrayente() {
        return numeroTomoDocumentoElContrayente;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento del contrayente
     *
     * @param numeroTomoDocumentoElContrayente El número de tomo
     */
    public void setNumeroTomoDocumentoElContrayente(String numeroTomoDocumentoElContrayente) {
        this.numeroTomoDocumentoElContrayente = numeroTomoDocumentoElContrayente;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    public FirmasRCMBean getFirmasRCMBean() {
        return firmasRCMBean;
    }

    public void setFirmasRCMBean(FirmasRCMBean firmasRCMBean) {
        this.firmasRCMBean = firmasRCMBean;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento del contrayente
     *
     * @return El número de folio
     */
    public String getNumeroFolioDocumentoElContrayente() {
        return numeroFolioDocumentoElContrayente;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento del contrayente
     *
     * @param numeroFolioDocumentoElContrayente El número de folio
     */
    public void setNumeroFolioDocumentoElContrayente(String numeroFolioDocumentoElContrayente) {
        this.numeroFolioDocumentoElContrayente = numeroFolioDocumentoElContrayente;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento de la contrayente
     *
     * @return El número de tomo
     */
    public String getNumeroTomoDocumentoLaContrayente() {
        return numeroTomoDocumentoLaContrayente;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento de la contrayente
     *
     * @param numeroTomoDocumentoLaContrayente El número de tomo
     */
    public void setNumeroTomoDocumentoLaContrayente(String numeroTomoDocumentoLaContrayente) {
        this.numeroTomoDocumentoLaContrayente = numeroTomoDocumentoLaContrayente;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento de la contrayente
     *
     * @return El número de folio
     */
    public String getNumeroFolioDocumentoLaContrayente() {
        return numeroFolioDocumentoLaContrayente;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento de la contrayente
     *
     * @param numeroFolioDocumentoLaContrayente El número de folio
     */
    public void setNumeroFolioDocumentoLaContrayente(String numeroFolioDocumentoLaContrayente) {
        this.numeroFolioDocumentoLaContrayente = numeroFolioDocumentoLaContrayente;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento del denunciante
     *
     * @return El número de tomo
     */
    public String getNumeroTomoDocumentoDenunciante() {
        return numeroTomoDocumentoDenunciante;
    }

    /**
     * Número de tomo cuando se ha seleccionado tomo y folio como tipo de
     * documento del denunciante
     *
     * @param numeroTomoDocumentoDenunciante El número de tomo
     */
    public void setNumeroTomoDocumentoDenunciante(String numeroTomoDocumentoDenunciante) {
        this.numeroTomoDocumentoDenunciante = numeroTomoDocumentoDenunciante;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento del denunciante
     *
     * @return El número de folio
     */
    public String getNumeroFolioDocumentoDenunciante() {
        return numeroFolioDocumentoDenunciante;
    }

    /**
     * Número de folio cuando se ha seleccionado tomo y folio como tipo de
     * documento del denunciante
     *
     * @param numeroFolioDocumentoDenunciante El número de folio
     */
    public void setNumeroFolioDocumentoDenunciante(String numeroFolioDocumentoDenunciante) {
        this.numeroFolioDocumentoDenunciante = numeroFolioDocumentoDenunciante;
    }

    /**
     * Código de oficina digitado cuando el tipo de documento es RC de Tomo y
     * Folio para el contrayente
     *
     * @return El código de oficina
     */
    public String getCodigoOficinaElContrayente() {
        return codigoOficinaElContrayente;
    }

    /**
     * Código de oficina digitado cuando el tipo de documento es RC de Tomo y
     * Folio para el contrayente
     *
     * @param codigoOficinaElContrayente El código de oficina
     */
    public void setCodigoOficinaElContrayente(String codigoOficinaElContrayente) {
        this.codigoOficinaElContrayente = codigoOficinaElContrayente;
    }

    /**
     * Tipo de registro cuando el tipo de documento es RC de Tomo y Folio para
     * el contrayente
     *
     * @return El tipo de registro
     */
    public String getTipoRegistroElContrayente() {
        return tipoRegistroElContrayente;
    }

    public void setTipoRegistroElContrayente(String tipoRegistroElContrayente) {
        this.tipoRegistroElContrayente = tipoRegistroElContrayente;
    }

    public String getCodigoOficinaLaContrayente() {
        return codigoOficinaLaContrayente;
    }

    public void setCodigoOficinaLaContrayente(String codigoOficinaLaContrayente) {
        this.codigoOficinaLaContrayente = codigoOficinaLaContrayente;
    }

    public String getTipoRegistroLaContrayente() {
        return tipoRegistroLaContrayente;
    }

    public void setTipoRegistroLaContrayente(String tipoRegistroLaContrayente) {
        this.tipoRegistroLaContrayente = tipoRegistroLaContrayente;
    }

    public String getCodigoOficinaElDenunciante() {
        return codigoOficinaElDenunciante;
    }

    public void setCodigoOficinaElDenunciante(String codigoOficinaElDenunciante) {
        this.codigoOficinaElDenunciante = codigoOficinaElDenunciante;
    }

    public String getTipoRegistroElDenunciante() {
        return tipoRegistroElDenunciante;
    }

    public void setTipoRegistroElDenunciante(String tipoRegistroElDenunciante) {
        this.tipoRegistroElDenunciante = tipoRegistroElDenunciante;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento del
     * contrayente cuando el tipo seleccionado es tomo y folio
     *
     * @return Si se muestran u ocultan los campos
     */
    public boolean isRenderNumeroDocumentoTomoFolioElContrayente() {
        return renderNumeroDocumentoTomoFolioElContrayente;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento del
     * contrayente cuando el tipo seleccionado es tomo y folio
     *
     * @param renderNumeroDocumentoTomoFolioElContrayente Si se muestran u
     * ocultan los campos
     */
    public void setRenderNumeroDocumentoTomoFolioElContrayente(boolean renderNumeroDocumentoTomoFolioElContrayente) {
        this.renderNumeroDocumentoTomoFolioElContrayente = renderNumeroDocumentoTomoFolioElContrayente;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento de la
     * contrayente cuando el tipo seleccionado es tomo y folio
     *
     * @return Si se muestran u ocultan los campos
     */
    public boolean isRenderNumeroDocumentoTomoFolioLaContrayente() {
        return renderNumeroDocumentoTomoFolioLaContrayente;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento de la
     * contrayente cuando el tipo seleccionado es tomo y folio
     *
     * @param renderNumeroDocumentoTomoFolioLaContrayente Si se muestran u
     * ocultan los campos
     */
    public void setRenderNumeroDocumentoTomoFolioLaContrayente(boolean renderNumeroDocumentoTomoFolioLaContrayente) {
        this.renderNumeroDocumentoTomoFolioLaContrayente = renderNumeroDocumentoTomoFolioLaContrayente;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento del
     * denunciante cuando el tipo seleccionado es tomo y folio
     *
     * @return Si se muestran u ocultan los campos
     */
    public boolean isRenderNumeroDocumentoTomoFolioDenunciante() {
        return renderNumeroDocumentoTomoFolioDenunciante;
    }

    /**
     * Muestra u oculta los campos correspondientes a número de documento del
     * denunciante cuando el tipo seleccionado es tomo y folio
     *
     * @param renderNumeroDocumentoTomoFolioDenunciante Si se muestran u ocultan
     * los campos
     */
    public void setRenderNumeroDocumentoTomoFolioDenunciante(boolean renderNumeroDocumentoTomoFolioDenunciante) {
        this.renderNumeroDocumentoTomoFolioDenunciante = renderNumeroDocumentoTomoFolioDenunciante;
    }

    /**
     * Índice de la pestana activa
     *
     * @return Índice de la pestana activa
     */
    public int getPestanaActiva() {
        return pestanaActiva;
    }

    /**
     * Índice de la pestana activa
     *
     * @param pestanaActiva Índice de la pestana activa
     */
    public void setPestanaActiva(int pestanaActiva) {
        this.pestanaActiva = pestanaActiva;
    }

    /**
     * Índice de la pestana en la cual el usuario hace clic
     *
     * @return Índice de la pestana en la cual el usuario hace clic
     */
    public int getPestanaEnClic() {
        return pestanaEnClic;
    }

    /**
     * Índice de la pestana en la cual el usuario hace clic
     *
     * @param pestanaEnClic Índice de la pestana en la cual el usuario hace clic
     */
    public void setPestanaEnClic(int pestanaEnClic) {
        this.pestanaEnClic = pestanaEnClic;
    }

    /**
     * Listado donde se guardan todas las observaciones que se asignan a los
     * campos
     *
     * @return El listado de observaciones
     */
    public List<ObservacionesRCM> getObservacionesAsignadas() {
        return observacionesAsignadas;
    }

    /**
     * Listado donde se guardan todas las observaciones que se asignan a los
     * campos
     *
     * @param observacionesAsignadas El listado de observaciones
     */
    public void setObservacionesAsignadas(List<ObservacionesRCM> observacionesAsignadas) {
        this.observacionesAsignadas = observacionesAsignadas;
    }

    /**
     * Determina si el número de documento del contrayente es obligatorio de
     * acuerdo a la selección de tipo de documento
     *
     * @return Si el número de documento es o no obligatorio
     */
    public boolean isNumeroDocumentoElContrayenteObligatorio() {
        return numeroDocumentoElContrayenteObligatorio;
    }

    /**
     * Determina si el número de documento del contrayente es obligatorio de
     * acuerdo a la selección de tipo de documento
     *
     * @param numeroDocumentoElContrayenteObligatorio Si el número de documento
     * es o no obligatorio
     */
    public void setNumeroDocumentoElContrayenteObligatorio(boolean numeroDocumentoElContrayenteObligatorio) {
        this.numeroDocumentoElContrayenteObligatorio = numeroDocumentoElContrayenteObligatorio;
    }

    /**
     * Determina si el número de documento de la contrayente es obligatorio de
     * acuerdo a la selección de tipo de documento
     *
     * @return Si el número de documento es o no obligatorio
     */
    public boolean isNumeroDocumentoLaContrayenteObligatorio() {
        return numeroDocumentoLaContrayenteObligatorio;
    }

    /**
     * Determina si el número de documento de la contrayente es obligatorio de
     * acuerdo a la selección de tipo de documento
     *
     * @param numeroDocumentoLaContrayenteObligatorio Si el número de documento
     * es o no obligatorio
     */
    public void setNumeroDocumentoLaContrayenteObligatorio(boolean numeroDocumentoLaContrayenteObligatorio) {
        this.numeroDocumentoLaContrayenteObligatorio = numeroDocumentoLaContrayenteObligatorio;
    }

    /**
     * Atributo creado para validar si eldocumento de el declarante es requerido
     *
     * @return si eldocumento es requerido o no
     */
    public boolean isNumeroDocumentoDenuncianteObligatorio() {
        return numeroDocumentoDenuncianteObligatorio;
    }

    /**
     * Atributo creado para validar si eldocumento de el declarante es requerido
     *
     * @param numeroDocumentoDenuncianteObligatorio si eldocumento es requerido
     * o no
     */
    public void setNumeroDocumentoDenuncianteObligatorio(boolean numeroDocumentoDenuncianteObligatorio) {
        this.numeroDocumentoDenuncianteObligatorio = numeroDocumentoDenuncianteObligatorio;
    }

    public ValidacionDocumentosBean getValidacionDocumentosBean() {
        return validacionDocumentosBean;
    }

    public void setValidacionDocumentosBean(ValidacionDocumentosBean validacionDocumentosBean) {
        this.validacionDocumentosBean = validacionDocumentosBean;
    }

    /**
     * Atributo para asignar el objeto <code>FechaInvalidaDataModel</code>
     * correspondiente a la fecha de inscripción
     *
     * @return El <code>FechaInvalidaDataModel</code> con la fecha de
     * inscripción
     */
    public FechaInvalidaDataModel getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * Variable empleada para habilitar o deshabilitar los campos de entrada del
     * formulario de selección de serial
     *
     * @return Si se habilitan o no los campos de entrada del formulario
     */
    public boolean getDeshabilitarCamposSerial() {
        return deshabilitarCamposSerial;
    }

    /**
     * Variable empleada para habilitar o deshabilitar los campos de entrada del
     * formulario de selección de serial
     *
     * @param deshabilitarCamposSerial Si se habilitan o no los campos de
     * entrada del formulario
     */
    public void setDeshabilitarCamposSerial(boolean deshabilitarCamposSerial) {
        this.deshabilitarCamposSerial = deshabilitarCamposSerial;
    }

    /**
     * Variable empleada para habilitar o deshabilitar los campos de entrada del
     * formulario de selección de tomo y folio
     *
     * @return Si se habilitan o no los campos de entrada del formulario
     */
    public boolean isDeshabilitarCamposTomoFolio() {
        return deshabilitarCamposTomoFolio;
    }

    /**
     * Variable empleada para habilitar o deshabilitar los campos de entrada del
     * formulario de selección de tomo y folio
     *
     * @param deshabilitarCamposTomoFolio Si se habilitan o no los campos de
     * entrada del formulario
     */
    public void setDeshabilitarCamposTomoFolio(boolean deshabilitarCamposTomoFolio) {
        this.deshabilitarCamposTomoFolio = deshabilitarCamposTomoFolio;
    }

    /**
     * En este listado se guardan los registros encontrados según los criterios
     * de búsqueda estipulados en el caso de uso con el fin de mostrarlos en la
     * interfaz para ser seleccionados por el usuario
     *
     * @return El listado de registros <code>Rcm</code> encontrados
     */
    public List<Rcm> getRegistrosEncontrados() {
        return registrosEncontrados;
    }

    /**
     * En este listado se guardan los registros encontrados según los criterios
     * de búsqueda estipulados en el caso de uso con el fin de mostrarlos en la
     * interfaz para ser seleccionados por el usuario
     *
     * @param registrosEncontrados El listado de registros <code>Rcm</code>
     * encontrados
     */
    public void setRegistrosEncontrados(List<Rcm> registrosEncontrados) {
        this.registrosEncontrados = registrosEncontrados;
    }

    /**
     * En este listado se guardan los registros encontrados según los criterios
     * de búsqueda estipulados en el caso de uso con el fin de mostrarlos en la
     * interfaz para ser seleccionados por el usuario
     *
     * @return El listado de registros <code>SircRcm</code> encontrados
     */
    public List<SircRCM> getRegistrosEncontradosSirc() {
        return registrosEncontradosSirc;
    }

    /**
     * En este listado se guardan los registros encontrados según los criterios
     * de búsqueda estipulados en el caso de uso con el fin de mostrarlos en la
     * interfaz para ser seleccionados por el usuario
     *
     * @param registrosEncontradosSirc El listado de registros
     * <code>SircRcm</code> encontrados
     */
    public void setRegistrosEncontradosSirc(List<SircRCM> registrosEncontradosSirc) {
        this.registrosEncontradosSirc = registrosEncontradosSirc;
    }

    public EspecificarOficinaBeanMatrimonio getEspecificarOficinaBeanMatrimonio() {
        return especificarOficinaBeanMatrimonio;
    }

    public void setEspecificarOficinaBeanMatrimonio(EspecificarOficinaBeanMatrimonio especificarOficinaBeanMatrimonio) {
        this.especificarOficinaBeanMatrimonio = especificarOficinaBeanMatrimonio;
    }

    /**
     * Invocación del controlador <code>EspecificarOficinaBean</code> para
     * emplearlo en la selección de oficina.
     *
     * @return El controlador <code>EspecificarOficinaBean</code>
     */
    public EspecificarOficinaBean getEspecificarOficinaBean() {
        return especificarOficinaBean;
    }

    /**
     * Invocación del controlador <code>EspecificarOficinaBean</code> para
     * emplearlo en la selección de oficina.
     *
     * @param especificarOficinaBean El controlador
     * <code>EspecificarOficinaBean</code>
     */
    public void setEspecificarOficinaBean(EspecificarOficinaBean especificarOficinaBean) {
        this.especificarOficinaBean = especificarOficinaBean;
    }

    /**
     * Muestra el formulario de toma serial y contrayentes
     *
     * @return Si muestra o no le formulario
     */
    public boolean isRenderFormularioTomaSerialYContrayentes() {
        return renderFormularioTomaSerialYContrayentes;
    }

    public void setRenderFormularioTomaSerialYContrayentes(boolean renderFormularioTomaSerialYContrayentes) {
        this.renderFormularioTomaSerialYContrayentes = renderFormularioTomaSerialYContrayentes;
    }

    /**
     * Muestra el formulario de selección de oficina
     *
     * @return Si muestra o no el formulario de selección de oficina
     */
    public boolean isRenderSeleccionOficina() {
        return renderSeleccionOficina;
    }

    /**
     * Muestra el formulario de selección de oficina
     *
     * @param renderSeleccionOficina Si muestra o no el formulario de selección
     * de oficina
     */
    public void setRenderSeleccionOficina(boolean renderSeleccionOficina) {
        this.renderSeleccionOficina = renderSeleccionOficina;
    }

    /**
     * Muestra u oculta el formulario principal RCM
     *
     * @return Si muestra u oculta el formualrio.
     */
    public boolean isRenderFormularioPrincipal() {
        return renderFormularioPrincipal;
    }

    /**
     * Muestra u oculta el formulario principal RCM
     *
     * @param renderFormularioPrincipal Si muestra u oculta el formualrio.
     */
    public void setRenderFormularioPrincipal(boolean renderFormularioPrincipal) {
        this.renderFormularioPrincipal = renderFormularioPrincipal;
    }

    /**
     * Muestra el formulario de tomo, folio y contrayentes
     *
     * @return Si muestra o no el formulario
     */
    public boolean isRenderFormularioTomoFolioYContrayentes() {
        return renderFormularioTomoFolioYContrayentes;
    }

    /**
     * Muestra el formulario de tomo, folio y contrayentes
     *
     * @param renderFormularioTomoFolioYContrayentes Si muestra o no el
     * formulario
     */
    public void setRenderFormularioTomoFolioYContrayentes(boolean renderFormularioTomoFolioYContrayentes) {
        this.renderFormularioTomoFolioYContrayentes = renderFormularioTomoFolioYContrayentes;
    }

    /**
     * Atributo creado para deshabilitar los campos de ubicacion de entidad en
     * el formulario de capitulaciones matrimoniales
     *
     * @return Si se deshabilitan o no los campos de el formulario
     */
    public boolean isRenderUbicacionEntidadCapitulaciones() {
        return renderUbicacionEntidadCapitulaciones;
    }

    /**
     * Atributo creado para deshabilitar los campos de ubicacion de entidad en
     * el formulario de capitulaciones matrimoniales
     *
     * @param renderUbicacionEntidadCapitulaciones Si se deshabilitan o no los
     * campos de el formulario
     */
    public void setRenderUbicacionEntidadCapitulaciones(boolean renderUbicacionEntidadCapitulaciones) {
        this.renderUbicacionEntidadCapitulaciones = renderUbicacionEntidadCapitulaciones;
    }

    /**
     * Atributo creado para habilitar o deshabilitar el botón de "aceptar" en la
     * selección de opción de post grabación
     *
     * @return Si el botón está o no deshabilitado
     */
    public boolean getDeshabilitarBotonAceptar() {
        return deshabilitarBotonAceptar;
    }

    /**
     * Atributo creado para habilitar o deshabilitar el botón de "aceptar" en la
     * selección de opción de post grabación
     *
     * @param deshabilitarBotonAceptar Si el botón está o no deshabilitado
     */
    public void setDeshabilitarBotonAceptar(boolean deshabilitarBotonAceptar) {
        this.deshabilitarBotonAceptar = deshabilitarBotonAceptar;
    }

    //<editor-fold desc="variables para guardar el rcm y asiganar observacion si se modifica" defaultstate="collapsed">
    public int getOpcionSeleccionada() {
        return opcionSeleccionada;
    }

    public void setOpcionSeleccionada(int opcionSeleccionada) {
        this.opcionSeleccionada = opcionSeleccionada;
    }

    public String getOrigen() {
        return origen;
    }

    public String getNombreD1() {
        return nombreD1;
    }

    public void setNombreD1(String nombreD1) {
        this.nombreD1 = nombreD1;
    }

    public String getNombreD2() {
        return nombreD2;
    }

    public void setNombreD2(String nombreD2) {
        this.nombreD2 = nombreD2;
    }

    public String getApellidoD1() {
        return apellidoD1;
    }

    public void setApellidoD1(String apellidoD1) {
        this.apellidoD1 = apellidoD1;
    }

    public String getApellidoD2() {
        return apellidoD2;
    }

    public void setApellidoD2(String apellidoD2) {
        this.apellidoD2 = apellidoD2;
    }

    public String getNumDocD() {
        return numDocD;
    }

    public void setNumDocD(String numDocD) {
        this.numDocD = numDocD;
    }

    public String getClaseDocD() {
        return claseDocD;
    }

    public void setClaseDocD(String claseDocD) {
        this.claseDocD = claseDocD;
    }

    public String getSerial() {
        return serial;
    }

    public boolean isEdicionSeriales() {
        return edicionSeriales;
    }

    public void setEdicionSeriales(boolean edicionSeriales) {
        this.edicionSeriales = edicionSeriales;
    }

    public List<String> getNotasAgregadasDocumentoAcredita() {
        return notasAgregadasDocumentoAcredita;
    }

    public void setNotasAgregadasDocumentoAcredita(List<String> notasAgregadasDocumentoAcredita) {
        this.notasAgregadasDocumentoAcredita = notasAgregadasDocumentoAcredita;
    }

    public List<String> getNotasAgregadasDenuncianteJuridico() {
        return notasAgregadasDenuncianteJuridico;
    }

    public void setNotasAgregadasDenuncianteJuridico(List<String> notasAgregadasDenuncianteJuridico) {
        this.notasAgregadasDenuncianteJuridico = notasAgregadasDenuncianteJuridico;
    }

    public String getNombreEl1() {
        return nombreEl1;
    }

    public void setNombreEl1(String nombreEl1) {
        this.nombreEl1 = nombreEl1;
    }

    public String getNombreEl2() {
        return nombreEl2;
    }

    public void setNombreEl2(String nombreEl2) {
        this.nombreEl2 = nombreEl2;
    }

    public String getNombreLa1() {
        return nombreLa1;
    }

    public void setNombreLa1(String nombreLa1) {
        this.nombreLa1 = nombreLa1;
    }

    public String getNombreLa2() {
        return nombreLa2;
    }

    public void setNombreLa2(String nombreLa2) {
        this.nombreLa2 = nombreLa2;
    }

    public String getApellidoEl1() {
        return apellidoEl1;
    }

    public void setApellidoEl1(String apellidoEl1) {
        this.apellidoEl1 = apellidoEl1;
    }

    public String getApellidoEl2() {
        return apellidoEl2;
    }

    public void setApellidoEl2(String apellidoEl2) {
        this.apellidoEl2 = apellidoEl2;
    }

    public String getApellidoLa1() {
        return apellidoLa1;
    }

    public void setApellidoLa1(String apellidoLa1) {
        this.apellidoLa1 = apellidoLa1;
    }

    public String getApellidoLa2() {
        return apellidoLa2;
    }

    public void setApellidoLa2(String apellidoLa2) {
        this.apellidoLa2 = apellidoLa2;
    }

    public String getNacimientoEl() {
        return nacimientoEl;
    }

    public void setNacimientoEl(String nacimientoEl) {
        this.nacimientoEl = nacimientoEl;
    }

    public String getNacimientoElla() {
        return nacimientoElla;
    }

    public void setNacimientoElla(String nacimientoElla) {
        this.nacimientoElla = nacimientoElla;
    }

    public FechaInvalidaDataModel getFechaParaReemplazo() {
        return fechaParaReemplazo;
    }

    public void setFechaParaReemplazo(FechaInvalidaDataModel fechaParaReemplazo) {
        this.fechaParaReemplazo = fechaParaReemplazo;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getNumDocEl() {
        return numDocEl;
    }

    public void setNumDocEl(String numDocEl) {
        this.numDocEl = numDocEl;
    }

    public String getNumDocElla() {
        return numDocElla;
    }

    public void setNumDocElla(String numDocElla) {
        this.numDocElla = numDocElla;
    }

    public ClaseDoc getTipoDocEl() {
        return tipoDocEl;
    }

    public void setTipoDocEl(ClaseDoc tipoDocEl) {
        this.tipoDocEl = tipoDocEl;
    }

    public ClaseDoc getTipoDocElla() {
        return tipoDocElla;
    }

    public void setTipoDocElla(ClaseDoc tipoDocElla) {
        this.tipoDocElla = tipoDocElla;
    }

    //</editor-fold>
    //</editor-fold>
}
