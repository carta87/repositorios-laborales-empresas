package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.defuncion.ReemplazoRCD;
import co.gov.rnec.srcw.business.defuncion.ReemplazoRCDController;
import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getClienteWSproperty;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.RcdParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;

/**
 * Clase control usada para realizar la edición de Reemplazo RCD.
 * <p>
 * Diseñado para manejar la lógica de negocio asociada con la edición de
 * registros de Reemplazo RCD, en un contexto de gestión de registros
 * civiles.</p>
 * <p>
 * Creado para la HU-86 </p>
 *
 * @author Maria Camila Herrera Ramos - Nitolo - 2023/12/12
 */
@ViewScoped
@ManagedBean
public class EdicionBeanReemplazoRCD extends AbstractCtrl implements Serializable {

    /**
     * String de configuración del idioma.
     */
    private final String idioma = ((String) super.getFromSession("language") == null) || ((String) super.getFromSession("language")).isEmpty()
            ? PropertyGetter.getConfigProperty("IDIOMA_BASE") : (String) super.getFromSession("language");
    /**
     * Locale Current.
     */
    private final Locale currentLocale = new Locale(idioma);

    /**
     * Instancia de Fachada de negocio para Estados.
     */
    private JpaGenericController<Estados> estadosFacade;

    /**
     * Identificador de estado grabado.
     */
    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");

    /**
     * Identificador del mensaje Logger.
     */
    private static final Logger LOG = Logger.getLogger(EdicionBeanReemplazoRCD.class.getName());

    /**
     * Longitud de los seriales el sistema SIRC.
     *
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

    /**
     * Identificador del tipo de evento para reemplazo serial.
     */
    private static final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");

    /**
     * Identificador de la nota de reemplazo.
     */
    private static final String NOTA_REEMPLAZO = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");

    /**
     * Propiedad del tipo de evento correspondiente a Reemplazo Serial.
     */
    protected final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /**
     * Identificador del tipo declarante natural.
     */
    private static final String CODIGO_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");

    /**
     * Identificador del tipo de registro.
     */
    public static final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Propiedad del tipo de Documento correspondiente a Orden Judicial.
     */
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL");

    /**
     * Propiedad del tipo de Documento correspondiente a Sentencia Judicial.
     */
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL");

    /**
     * Propiedad correspondiente a tipo de documento sin testigo.
     */
    protected final String TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");

    /**
     * Tipo de denunciante natural.
     */
    protected Character TIPO_DECLARANTE_NATURAL_CHAR = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").charAt(0);

    /**
     * Tipo de declarante jurídico.
     */
    protected final Character TIPO_DECLARANTE_JURIDICO_CHAR = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0);

    /**
     * Dao de RCD.
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * Dao Estados.
     */
    protected JpaGenericController<Estados> daoEstados;

    /**
     * Dao TipoDocRCx.
     */
    protected JpaGenericController<TipoEventoRCx> daoTipoEventoRcx;

    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;

    /**
     * Objeto usado para la construcción de los mensajes mostrados al usuario.
     */
    private MessageFormat formatter;

    /**
     * Objeto con la información de la oficinal a la cual pertenece el usuario.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el proceso de edición.
     */
    private SgrUsuario usuario;

    /**
     * Indica la fecha de la funcionalidad.
     */
    private String fechaString;

    /**
     * Indica la carga o no de los datos en el formulario.
     */
    private boolean cargarDatosFormulario;

    /**
     * Código de estado valido usado por el web service.
     */
    public static final String WS_SIRC_ESTADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_VALIDO");

    /**
     * Código de estado reemplazado valido usado por el web service.
     */
    public static final String WS_SIRC_ESTADO_REEMPLAZADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");

    /**
     * Código de estado anomalo valido usado por el web service.
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_VALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_VALIDO");

    /**
     * Código de estado anomalo reemplazado valido usado por el web service.
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

    /**
     * Identifica la fecha Antigua en formato String.
     */
    public String fechaAntigua;

    /**
     * Identifica la fecha de inscripción en formato String.
     */
    public Date fechaInscripciond;

    /**
     * Identifica la fuente del registro.
     */
    private boolean onSircRcd;

    /**
     * Objeto de libro de varios para edicion.
     */
    private LibroVarios libroVariosEdicion;

    /**
     * Objeto para almacenar el serial antiguo
     */
    private String serialAntiguo;
    
    /**
     * Bandera para indicar grabación del registro.
     */
    private boolean grabarRegistro;
    
    /**
     * Pestaña Temporal.
     */
    protected String pestaniaTemporal;
    
    /**
     * Contexto del Mangebean para abrir modal.
     */
    protected RequestContext contexto;
    
    /**
     * Pestaña Proxima.
     */
    private String pestaniaProxima;
    
    /**
     * Bean permite acceder a funcionalidades necesarias para la edición.
     */
    @ManagedProperty("#{reemplazoRCDController}")
    private ReemplazoRCDController reemplazoRCDController;

    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición del módulo de Edición de Seriales de Reemplazo RCD.
     */
    @PostConstruct
    private void buildCtrl() {
        //incializacion de DAO
        reemplazoRCDController.setMostrarConfirmacionImprimirBorradorEdicion(false);
        daoRcd = new JpaGenericController<>(Rcd.class);
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);
        reemplazoRCDController.setBuscarRegistro(true);
        reemplazoRCDController.setDenuncianteNatural(false);
        reemplazoRCDController.setDenuncianteJuridico(false);
        reemplazoRCDController.setBloquearSerialfechaBusqueda(true);
        this.estadosFacade = new JpaGenericController<>(Estados.class);
        fechaString = "";
        String language = (String) super.getFromSession("language");
        if (language == null || language.isEmpty()) {
            language = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        Locale locale = new Locale(language);
        mensajes = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
        formatter = new MessageFormat("", locale);

        oficina = (Oficina) this.getFromSession("oficina");
        usuario = (SgrUsuario) super.getFromSession("usuario");
        reemplazoRCDController.setVerificacionPanelDocumentoAntecedente(true);
        reemplazoRCDController.setLibroVariosEdicionReemplazo(true);
    }

    public String handleFlow(final FlowEvent event) throws ParseException, WebServiceInvocationException {
        String pestaniaActual = event.getOldStep();
        pestaniaProxima = event.getNewStep();
        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        reemplazoRCDController.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("busqueda")) {
            reemplazoRCDController.setNumeroActual(1);
        } else if (pestaniaProxima.equals("entidadActual")) {
            reemplazoRCDController.setNumeroActual(2);
        } else if (pestaniaProxima.equals("datosRegistroRCD")) {
            reemplazoRCDController.setNumeroActual(3);
        } else if (pestaniaProxima.equals("datosInscrito")) {
            reemplazoRCDController.setNumeroActual(4);
        } else if (pestaniaProxima.equals("datosDenunciante")) {
            reemplazoRCDController.setNumeroActual(5);
        } else if (pestaniaProxima.equals("datosTestigos")) {
            reemplazoRCDController.setNumeroActual(6);
        } else if (pestaniaProxima.equals("notas")) {
            reemplazoRCDController.setNumeroActual(7);
        }
        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ReemplazoRCD - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "busqueda":
                if (!cargarDatosFormulario) {
                    prepararDatos();
                }
                if (Utilidades.isEmptyOrNullable(reemplazoRCDController.getTipoDocSeleccionado()) && reemplazoRCDController.getValidacionMensajesBusqueda()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                }

                if (!Utilidades.isEmptyOrNullable(reemplazoRCDController.getTipoDocSeleccionado()) && reemplazoRCDController.getMotivosReemplazoSelected() != null
                        && reemplazoRCDController.getMotivosReemplazoSelected().isEmpty() && reemplazoRCDController.getValidacionMensajesBusqueda()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                }

                if (reemplazoRCDController.getTipoDocSeleccionado().equalsIgnoreCase(TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL) || reemplazoRCDController.getTipoDocSeleccionado().equalsIgnoreCase(TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL)) {
                    reemplazoRCDController.setMostrarBloqueJudicial(true);
                }
                reemplazoRCDController.setMostrarPestanias(true);
                reemplazoRCDController.setVolverBuscarRegistro(false);
                reemplazoRCDController.setValidacionMensajesBusqueda(true);
                reemplazoRCDController.setVerificacionPanelDocumentoAntecedente(true);
                if (reemplazoRCDController.getMotivosReemplazoSelected() != null && !reemplazoRCDController.getMotivosReemplazoSelected().isEmpty()) {
                    reemplazoRCDController.validarFormularioPresentar();
                    pestaniaProxima = "entidadActual";
                } else {
                    pestaniaProxima = pestaniaActual;
                    reemplazoRCDController.setNumeroActual(1);
                }
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                pestaniaProxima = "entidadActual";
                break;
            case "datosDenunciante":
                if ("datosTestigos".equals(pestaniaProxima)) {
                    if (reemplazoRCDController.getRcdNuevo().getTipoDeclarante().equals(reemplazoRCDController.getTIPO_DECLARANTE_NATURAL_CHAR())) {
                        if (reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante().equals("")
                                || reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante() == null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.numdoc", FacesMessage.SEVERITY_ERROR);
                        }
                        if (reemplazoRCDController.getRcdNuevo().getApellido1Denunciante().equals("")
                                || reemplazoRCDController.getRcdNuevo().getApellido1Denunciante() == null) {
                            pestaniaProxima = pestaniaActual;
                            reemplazoRCDController.setNumeroActual(5);
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.apellido1", FacesMessage.SEVERITY_ERROR);
                        }
                        if (reemplazoRCDController.getRcdNuevo().getNombre1Denunciante().equals("")
                                || reemplazoRCDController.getRcdNuevo().getNombre1Denunciante() == null) {
                            pestaniaProxima = pestaniaActual;
                            reemplazoRCDController.setNumeroActual(5);
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.error.declarante.nombre1", FacesMessage.SEVERITY_ERROR);
                        }
                    }else{
                    reemplazoRCDController.setHabilitaDeshabilitaListaClaseDocumentoTestigos(true);
                    }
                }
                RequestContext.getCurrentInstance().update("formularioRCX:datosDenuncianteNatural");
            break;
            case "datosTestigos":
                recuperarNotasGrabadas();
                reemplazoRCDController.validarVistaLibroVarios();
                reemplazoRCDController.setNumeroPestanias(reemplazoRCDController.activaLibroVarios ? 10 : 9);
                RequestContext.getCurrentInstance().update("formularioRCX:libroVarios:libroVariosPanel");
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                if (pestaniaProxima.equals("notas")) {
                    if (reemplazoRCDController.getRcdNuevo().getTipoDeclarante().equals(reemplazoRCDController.getTIPO_DECLARANTE_NATURAL_CHAR())) {
                        if (!reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                            if (reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo1().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                            if (reemplazoRCDController.getRcdNuevo().getApellido1Testigo1().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getApellido1Testigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                            if (reemplazoRCDController.getRcdNuevo().getNombre1Testigo1().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getNombre1Testigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                        }
                        if(!reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_TESTIGO)){
                           if (reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo2().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                            if (reemplazoRCDController.getRcdNuevo().getApellido1Testigo2().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getApellido1Testigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                            if (reemplazoRCDController.getRcdNuevo().getNombre1Testigo2().equals("")
                                    || reemplazoRCDController.getRcdNuevo().getNombre1Testigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                reemplazoRCDController.setNumeroActual(6);
                            }
                        }
                        RequestContext.getCurrentInstance().update("formularioRCX:panelDatosDeTestigos");
                    }
                }
                break;
            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    reemplazoRCDController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    reemplazoRCDController.setNumeroActual(reemplazoRCDController.isActivaLibroVarios() ? 10 : 9);
                    reemplazoRCDController.actualizarRegistro(daoEstados.find(ESTADO_GRABADO));
                    if (reemplazoRCDController.getLibroVariosDTO().getLibroVarios() != null
                            && reemplazoRCDController.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    } else {
                        //Crea el libro de varios
                        reemplazoRCDController.confirmacionImpresion();
                    }
                }
                break;
            case "notas":
                if (pestaniaProxima.equals("verBorrador")) {
                    reemplazoRCDController.setSerialAReemplazarRCD(serialAntiguo);
                    if (!reemplazoRCDController.validaNotasTabla()) {
                        pestaniaProxima = pestaniaActual;
                        reemplazoRCDController.setNumeroActual(7);
                    } else {
                        reemplazoRCDController.generarReporteRCD(false);
                    }
                }
                if ("datosTestigos".equals(pestaniaProxima)) {
                    reemplazoRCDController.setNumeroActual(6);
                    reemplazoRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    reemplazoRCDController.setTeclaAccesoBotonSiguiente("S");
                }
                if ("verBorrador".equals(pestaniaProxima)) {
                    reemplazoRCDController.setNumeroActual(8);
                    reemplazoRCDController.setTextoBotonSiguiente(mensajes.getString("label.boton.continuar.grabar"));
                    reemplazoRCDController.setTeclaAccesoBotonSiguiente("G");
                }
                break;

            case "verBorrador":
                if (!"notas".equals(pestaniaProxima)) {
                    if(reemplazoRCDController.activaLibroVarios){
                    pestaniaTemporal = "libroVarios";
                    }else{
                    pestaniaTemporal = "imprimirBorrador";
                    }
                    //Dependiendo de la cantidad de notas va permitir continuar
                    if (reemplazoRCDController.validaNotasTabla()) {
                        if ("imprimirBorrador".equals(pestaniaProxima) || "libroVarios".equals(pestaniaProxima)) {
                            if (!grabarRegistro) {
                                boolean alertaGrabar = reemplazoRCDController.grabarActualizar();
                                if (alertaGrabar) {
                                    pestaniaProxima = pestaniaActual;
                                    String primerNombre = reemplazoRCDController.rcdNuevo.getNombre1Fallecido() != null ? reemplazoRCDController.rcdNuevo.getNombre1Fallecido() : "";
                                    String segundoNombre = reemplazoRCDController.rcdNuevo.getNombre2Fallecido() != null ? reemplazoRCDController.rcdNuevo.getNombre2Fallecido() : "";
                                    String primerApellido = reemplazoRCDController.rcdNuevo.getApellido1Fallecido() != null ? reemplazoRCDController.rcdNuevo.getApellido1Fallecido() : "";
                                    String segundoApellido = reemplazoRCDController.rcdNuevo.getApellido2Fallecido() != null ? reemplazoRCDController.rcdNuevo.getApellido2Fallecido() : "";
                                    String particula = reemplazoRCDController.rcdNuevo.getParticulaFallecido() != null ? reemplazoRCDController.rcdNuevo.getParticulaFallecido() : "0";
                                    String nombreCompleto = "";
                                    if ("0".equals(particula)) {
                                        nombreCompleto = primerNombre + " " + segundoNombre + " " + primerApellido + " " + segundoApellido;
                                    } else {
                                        nombreCompleto = primerNombre + " " + segundoNombre + " " + primerApellido + " " + particula + " " + segundoApellido;
                                    }
                                    reemplazoRCDController.setMensajesConfirmacion(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                            "rercd.val.reconfirmar", nombreCompleto, reemplazoRCDController.rcdNuevo.getClaseDocIdentidadFallecido().getDescripcion(), reemplazoRCDController.rcdNuevo.getNumDocIdentidadFallecido()));
                                    RequestContext.getCurrentInstance().update("mainForm:idAlertaGrabacion");
                                    reemplazoRCDController.setContexto(RequestContext.getCurrentInstance());
                                    reemplazoRCDController.getContexto().execute("modalValidacionAlertaGrabarEdicion();");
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
                    reemplazoRCDController.setNumeroActual(8);
                }

                if (!"verBorrador".equals(pestaniaProxima)) {
                    reemplazoRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    reemplazoRCDController.setTeclaAccesoBotonSiguiente("S");
                }
                break;

            case "imprimirBorrador":
                if (reemplazoRCDController.getImpresionExitosa() == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;
        }
        if("entidadActual".equals(pestaniaProxima) || "datosRegistroRCD".equals(pestaniaProxima)){
            reemplazoRCDController.setFechaInscripcionReemplazo(reemplazoRCDController.getRcdNuevo().getFechaInscripcion());
            reemplazoRCDController.setFechaFormateada(reemplazoRCDController.getRcdNuevo().getFechaInscripcion().toString());
             RequestContext.getCurrentInstance().update("formularioRCX:EntidadActual");
            RequestContext.getCurrentInstance().update("formularioRCX:datosDelRegistroPanelGrid");
        }
        
        if("busqueda".equals(pestaniaProxima)){
        reemplazoRCDController.setFechaInscripcionReemplazo(fechaString != null && !fechaString.isEmpty()
                    ? DateOperations.getFecha(fechaString, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                    : null);
        RequestContext.getCurrentInstance().update("formularioRCX:datosBusquedaPanelGrid");
        }
        
        if ("datosRegistroRCD".equals(pestaniaProxima)) {
            if (reemplazoRCDController.getRcdNuevo() != null) {
                reemplazoRCDController.setSerialAReemplazarRCD(reemplazoRCDController.getRcdNuevo().getSerial());
                RequestContext.getCurrentInstance().update("formularioRCX:datosDelRegistroPanelGrid");
            }
        }
        if (!"datosRegistroRCD".equals(pestaniaProxima)) {
            reemplazoRCDController.setSerialAReemplazarRCD(serialAntiguo);
            RequestContext.getCurrentInstance().update("formularioRCX:datosBusquedaPanelGrid");
        }
        if ("verBorrador".equals(pestaniaProxima)) {
            reemplazoRCDController.setNumeroActual(8);
        }
        if ("datosTestigos".equals(pestaniaProxima)) {
            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                reemplazoRCDController.setDeshabilitaCamposTestigoUno(true);
                RequestContext.getCurrentInstance().update("formularioRCX:numeroDocTestigoUnoRCDNuevo");
            }
            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().equalsIgnoreCase(TIPO_DOCUMENTO_SIN_TESTIGO)) {
                reemplazoRCDController.setDeshabilitaCamposTestigoDos(true);
                RequestContext.getCurrentInstance().update("formularioRCX:numeroDocTestigoDosRCDNuevo");
            }
        }
        if ("libroVarios".equals(pestaniaProxima)) {
            reemplazoRCDController.setActivaBotonPosponer(true);
            reemplazoRCDController.setNumeroActual(9);
            Rcd registroActualizado = daoRcd.find(reemplazoRCDController.getRcdNuevo().getIdRCD());
            reemplazoRCDController.configurarDatosLibroVarios(registroActualizado, reemplazoRCDController.getLibroVariosDTO());
            recuperarLibroVarios();

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCX:dlgConfirmacionBorrador"));
        }
        if ("verificacion".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        reemplazoRCDController.setPestania(pestaniaProxima);

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:pasos1",
                "formularioRCX:pasos2",
                "formularioRCX:siguienteButtonGroupArriba",
                "formularioRCX:siguienteButtonGroupAbajo",
                "formularioRCX:header",
                "formularioRCX:cancelarButton",
                "formularioRCX:anteriorButtonArriba",
                "formularioRCX:anteriorButtonAbajo",
                "formularioRCX:datosDenuncianteNatural",
                "formularioRCX:panelDatosDeTestigos"));
        return pestaniaProxima;
    }

    /**
     * Se encarga de alistar la informacion del formulario para edición.
     * @throws java.text.ParseException
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public void prepararDatos() throws ParseException, WebServiceInvocationException {
        reemplazoRCDController.setRcdOld(reemplazoRCDController.getRcdNuevo());
        SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm");
        Rcd rcdEdicionSeriales = (Rcd) super.getFromSession("EdicionSerialRC");
        if (!cargarDatosFormulario && rcdEdicionSeriales != null) {
            reemplazoRCDController.setRcdNuevo(rcdEdicionSeriales);
            if (rcdEdicionSeriales.getSerial() != null) {
                reemplazoRCDController.setSerialAReemplazarRCD(rcdEdicionSeriales.getSerial());
            }
            if (rcdEdicionSeriales.getFechaInscripcion() != null) {
                reemplazoRCDController.setFechaInscripcion(rcdEdicionSeriales.getFechaInscripcion().toString());
            }
            if (rcdEdicionSeriales.getDocAntecedente() != null) {
                reemplazoRCDController.setTipoDocSeleccionado(rcdEdicionSeriales.getDocAntecedente().getCodTipoDocAntecedente());
            }
            reemplazoRCDController.setRcdNuevo(rcdEdicionSeriales);
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("EdicionSerialRC");

            //Alista los motivos de reemplazo
            reemplazoRCDController.changeDocAntecedente();

            //Alista Hora de defunción
            if (rcdEdicionSeriales.getHoraDefuncion() != null) {
                reemplazoRCDController.setHoraDefuncion(hourFormatter.format(rcdEdicionSeriales.getHoraDefuncion()));
            }

            //Alista Fecha de Inscripción
            if (rcdEdicionSeriales.getFechaInscripcion() != null) {
                reemplazoRCDController.setTipoFecha(true);
                setFechaInscripciond(rcdEdicionSeriales.getFechaInscripcion());
            }
            reemplazoRCDController.getRcdNuevo().setFechaInscripcion(rcdEdicionSeriales.getFechaInscripcion());

            //Alista Los datos del denunciante
            if (rcdEdicionSeriales.getTipoDeclarante() != null) {
                if (Objects.equals(rcdEdicionSeriales.getTipoDeclarante(), TIPO_DECLARANTE_NATURAL_CHAR)) {
                    reemplazoRCDController.setDenuncianteNatural(true);
                } else if (Objects.equals(rcdEdicionSeriales.getTipoDeclarante(), TIPO_DECLARANTE_JURIDICO_CHAR)) {
                    reemplazoRCDController.setDenuncianteJuridico(true);
                }
            }

            //Alista los campos de descripción de documento antecedente y descripción declarante jurídico. 
            NotasDTO listaNotasRecuperadas = new NotasDTO();
            List<NotasDTO> notas = listaNotasRecuperadas.getListNotasDTO(NotaParser.stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()));
            if (notas != null) {
                notas.forEach(nota -> {
                    if (rcdEdicionSeriales.getSerial() == null
                            && NOTA_REEMPLAZO.equals(String.valueOf(nota.getNota().getCodNota()))) {
                        String[] descr = nota.getNota().getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));
                        serialAntiguo = descr[1];
                        fechaAntigua = descr[3];
                    }
                    reemplazoRCDController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                        String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                        if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                            reemplazoRCDController.setDescripcionAntecedente(nota.getNota().getDescripcionUsuario().substring(5));
                        }
                    });

                    reemplazoRCDController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                        String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                        if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                            reemplazoRCDController.setDescripcionDeclarante(nota.getNota().getDescripcionUsuario().substring(6));
                        }
                    });
                });
            }
            if (fechaAntigua != null) {
                if (fechaAntigua.length() == 8) {
                    String dia = fechaAntigua.substring(0, 2);
                    String mes = fechaAntigua.substring(2, 4);
                    String año = fechaAntigua.substring(4);
                    fechaString = dia + "/" + mes + "/" + año;
                }
            } else {
                fechaString = null;
            }
            reemplazoRCDController.setFechaInscripcionReemplazo(fechaString != null && !fechaString.isEmpty()
                    ? DateOperations.getFecha(fechaString, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                    : null);
            
            reemplazoRCDController.setSerialAReemplazarRCD(serialAntiguo);
            String serialBuscar = Utilidades.lpad(reemplazoRCDController.getSerialAReemplazarRCD() + "", LONGITUD_SERIAL_SIRC, "0");
            List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(serialBuscar, reemplazoRCDController.getFechaInscripcionReemplazo(), Arrays.asList(WS_SIRC_ESTADO_VALIDO,
                    WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));

            if (sircRCDList != null && !sircRCDList.isEmpty()) {
                onSircRcd = true;
                Rcd rcdViejo = RcdParser.sircRcdToRcd(sircRCDList.get(0));
                reemplazoRCDController.setNotasActualesList(NotaParser.stringToNotas(rcdViejo.getNotas()));
            }
            //en caso de reemplazo no volvera ejecutarse metodo
            cargarDatosFormulario = true;
            //Activa panel
            reemplazoRCDController.setMostrarPestanias(true);
            reemplazoRCDController.setNumeroPestanias(10);
            reemplazoRCDController.setValidacionMensajesBusqueda(true);
            recuperarMotivosReemplazo();
        }
    }

    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     *
     */
    private void recuperarMotivosReemplazo() {
        List<Notas> listaTemporal = new ArrayList<>(stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()));
        if (!listaTemporal.isEmpty() && reemplazoRCDController.getListadoNotasDTO() == null) {

            //Se excluye nota de descripción documento antecedente.
            NotaParser.stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()).forEach(nota -> {
                reemplazoRCDController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                reemplazoRCDController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de reemplazo
                if (NOTA_REEMPLAZO.equals(String.valueOf(nota.getCodNota()))) {
                    listaTemporal.remove(nota);
                }
            });

            reemplazoRCDController.getMotivosReemplazoSelected();
            //Se asigna valor a las notas recuperadas a la tabla de notas.
            List<Integer> listaMotivosSelecionados = new ArrayList<>();
            listaTemporal.forEach(nota -> {
                reemplazoRCDController.getMotivosReemplazo().forEach(motivos -> {
                    if (nota.getCodNota().equals(motivos.getCodNota().getCodNota())) {
                        listaMotivosSelecionados.add(motivos.getIdAntecedenteNota());
                    }
                });
            });
            reemplazoRCDController.getMotivosReemplazoSelected().addAll(listaMotivosSelecionados);
            reemplazoRCDController.validarVistaLibroVarios();
        }
    }

    /**
     * <p>
     * Convierte una cadena {@code String} a un listado de notas.</p>
     *
     * @param notas objeto {@code String} con la cadena de notas parseada.
     *
     * @return listado de objetos {@link co.gov.rnec.srcw.model.Notas Notas} con
     * las notas.
     */
    public static List<Notas> stringToNotas(String notas) {
        List<Notas> notasList = new ArrayList<>();

        if (notas != null && !notas.isEmpty()) {
            JpaGenericController<Notas> notasFacade = new JpaGenericController<>(Notas.class);
            String[] splited = notas.split("=S=");
            Notas nota = null;
            String fechaNota;

            String[] innerSplited = splited[0].split("=");
            if (innerSplited.length > 1) {
                nota = notasFacade.find(Integer.parseInt(innerSplited[1]));
                if (null != nota) {
                    nota.setFechaDeRegistro(DateOperations.getConvertFechaYYYYMMDD(innerSplited[0],
                            DateOperations.DATE_FORMAT_YYYYMMDD,
                            DateOperations.DATE_FORMAT_DD_MM_YYYY));
                }
            }
            if (innerSplited.length > 2) {
                if (nota != null) {
                    nota.setDescripcionUsuario(innerSplited[2]);
                }
            }
            if (null != nota) {
                notasList.add(nota);
            }
            fechaNota = innerSplited[0];
            innerSplited = splited[1].split("\\|");
            String[] innerSplot = innerSplited[0].split("=");
            if (innerSplot.length > 0) {
                nota = notasFacade.find(Integer.parseInt(innerSplot[0]));
                if (null != nota) {
                    nota.setFechaDeRegistro(DateOperations.getConvertFechaYYYYMMDD(fechaNota,
                            DateOperations.DATE_FORMAT_YYYYMMDD,
                            DateOperations.DATE_FORMAT_DD_MM_YYYY));
                }
            }
            if (innerSplot.length > 1 && nota != null) {
                nota.setDescripcionUsuario(innerSplot[1]);
            }
            if (innerSplot.length > 2 && nota != null) {
                if (innerSplot[2].equals("S")) {
                    nota.setTieneFirma(Boolean.TRUE);
                } else {
                    nota.setTieneFirma(Boolean.FALSE);
                }
            }
            if (null != nota) {
                notasList.add(nota);
            }

            for (int i = 1; i <= innerSplited.length - 1; i++) {
                innerSplot = innerSplited[i].split("=");
                if (innerSplot.length != 1) {
                    if (innerSplot.length > 1) {
                        nota = notasFacade.find(Integer.parseInt(innerSplot[1]));
                        if (null != nota) {
                            nota.setFechaDeRegistro(DateOperations.getConvertFechaYYYYMMDD(innerSplot[0],
                                    DateOperations.DATE_FORMAT_YYYYMMDD,
                                    DateOperations.DATE_FORMAT_DD_MM_YYYY));
                        }
                    }
                    if (innerSplot.length > 2 && nota != null) {
                        nota.setDescripcionUsuario(innerSplot[2]);
                    }
                    if (innerSplot.length > 3 && nota != null) {
                        if (innerSplot[3].equals("S")) {
                            nota.setTieneFirma(Boolean.TRUE);
                        } else {
                            nota.setTieneFirma(Boolean.FALSE);
                        }
                    }
                    if (null != nota) {
                        notasList.add(nota);
                    }
                }
            }
        }
        return notasList;
    }

    /**
     * Se encarga de recuperar la información del libro de varios.
     */
    private void recuperarLibroVarios() {
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios = daolibroVarios.findQuery("LibroVarios.findByIdRcx",
                new String[]{"idRcx"}, reemplazoRCDController.getRcdNuevo().getIdRCD());
        if (listaLibroVarios.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() == 1) {
            libroVariosEdicion = listaLibroVarios.get(0);
            reemplazoRCDController.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            reemplazoRCDController.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            reemplazoRCDController.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg() != null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            reemplazoRCDController.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() != null ? listaLibroVarios.get(0).getNumDocReg() : null);
            reemplazoRCDController.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg() != null ? listaLibroVarios.get(0).getFecDocReg() : null);
            reemplazoRCDController.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() != null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            reemplazoRCDController.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            reemplazoRCDController.getLibroVariosDTO().setInfoObservaciones(
                    listaLibroVarios.get(0).getObservaciones() != null ? listaLibroVarios.get(0).getObservaciones() : null);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() > 2) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "alert.libroVarios.grabados", FacesMessage.SEVERITY_INFO, listaLibroVarios.size());
        }
    }

    /**
     * Método para validar la edición del libro de varios.
     */
    private void confirmacionLibroVariosEdicion() {
        //Edicion de libro de varios
        Boolean libroActualizado = false;
        Boolean registroActualizado = false;
        String fecha = Optional.ofNullable(reemplazoRCDController.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(Date::toString)
                .orElse(null);
        reemplazoRCDController.getLibroVariosDTO().setErroresValidacion(
                reemplazoRCDController.getLibroVariosService().validarDocumentoRegistrado(
                        reemplazoRCDController.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        reemplazoRCDController.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        reemplazoRCDController.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (reemplazoRCDController.isActivaLibroVarios() && !reemplazoRCDController.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(reemplazoRCDController.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = reemplazoRCDController.getLibroVariosService().actualizarRcd(reemplazoRCDController.getLibroVariosDTO());
                if (registroActualizado) {
                    reemplazoRCDController.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
                }
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL);
            }
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:libroVarios_procesoFinalizado"));
    }

    /**
     * Método para actualizar libro de varios cuando exista previamente.
     */
    private boolean actualizarLibroVarios(final LibroVariosDTO libroVariosDTO) {
        boolean actualizacion = false;
        try {
            JpaGenericController<LibroVarios> daoLibroVarios = new JpaGenericController<>(LibroVarios.class);
            libroVariosEdicion.setDescBeneficiarios(truncarTexto(libroVariosDTO.getInfoPersonasBeneficiadas()));
            libroVariosEdicion.setFechaGrabacion(new Date());
            libroVariosEdicion.setIdActo(libroVariosDTO.getActoSeleccionado());
            libroVariosEdicion.setObservaciones(truncarTexto(libroVariosDTO.getInfoObservaciones()));
            libroVariosEdicion.setOficinaExpide(libroVariosDTO.getUsuario().getIdOficina());
            libroVariosEdicion.setUsuario(libroVariosDTO.getUsuario().getLogin());
            libroVariosEdicion.setClaseDocReg(libroVariosDTO.getClaseDocumentoRegistrado());
            libroVariosEdicion.setNumDocReg(libroVariosDTO.getNumeroDocumentoRegistrado());
            libroVariosEdicion.setFecDocReg(libroVariosDTO.getFechaDocumentoRegistrado());
            libroVariosEdicion.setOfiDocReg(libroVariosDTO.getOficinaDocumentoRegistrado());
            libroVariosEdicion.setClaseDocDeclarante(libroVariosDTO.getRegistroRcd().getClaseDocIdentidadDenunciante());
            libroVariosEdicion.setNumDocDeclarante(libroVariosDTO.getRegistroRcd().getNumDocIdentidadDenunciante());
            libroVariosEdicion.setNombre1Declarante(libroVariosDTO.getRegistroRcd().getNombre1Denunciante());
            libroVariosEdicion.setNombre2Declarante(libroVariosDTO.getRegistroRcd().getNombre2Denunciante());
            libroVariosEdicion.setApellido1Declarante(libroVariosDTO.getRegistroRcd().getApellido1Denunciante());
            libroVariosEdicion.setApellido2Declarante(libroVariosDTO.getRegistroRcd().getApellido2Denunciante());

            LibroVarios libroVarios = daoLibroVarios.edit(libroVariosEdicion);
            if (libroVarios != null) {
                libroVariosDTO.setLibroVarios(libroVariosEdicion);
                actualizacion = true;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return actualizacion;
    }

    /**
     * Método para truncar el texto del campo textArea con longitud de 500
     * caracteres
     *
     * @param texto texto a modificar
     * @return texto modificado
     */
    private String truncarTexto(String texto) {
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }

    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     */
    private void recuperarNotasGrabadas() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()));

        if (!listaTemporal.isEmpty() && reemplazoRCDController.getListadoNotasDTO() != null) {
            NotaParser.stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()).forEach(nota -> {
                //Se excluye nota de descripción documento antecedente.
                reemplazoRCDController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                reemplazoRCDController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de reemplazo
                if (NOTA_REEMPLAZO.equals(String.valueOf(nota.getCodNota()))) {
                    listaTemporal.remove(nota);
                }
            });

            reemplazoRCDController.setListadoNotas(reemplazoRCDController.getNotasNuevasList());
            reemplazoRCDController.validarVistaLibroVarios();
            List<Notas> listaNotas = new ArrayList<>(NotaParser.stringToNotas(reemplazoRCDController.getRcdNuevo().getNotas()));
            NotasDTO a = new NotasDTO();
            if (reemplazoRCDController.getListadoNotasDTO() == null || reemplazoRCDController.getListadoNotasDTO().isEmpty()) {
                reemplazoRCDController.setListadoNotasDTO(a.getListNotasDTO(listaNotas));
            }

            if (!listaTemporal.isEmpty()) {
                //Se asigna valor a las notas recuperadas a la tabla de notas.
                listaTemporal.forEach(nota -> {
                    reemplazoRCDController.getListadoNotasDTO().forEach(notaList -> {
                        if (nota.getCodNota().equals(notaList.getNota().getCodNota())
                                && !Utilidades.isEmptyOrNullable(nota.getDescripcionUsuario())) {
                            notaList.getNota().setNotForDelete(Boolean.FALSE);
                            notaList.getNota().setEditable(Boolean.TRUE);
                            notaList.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                            notaList.setSeleccionado(Boolean.TRUE);
                            RequestContext.getCurrentInstance().update(
                                    "formularioRCX:newNotasDescripcion");
                        }
                    });
                });
                reemplazoRCDController.validarVistaLibroVarios();
            }
        }
        if (reemplazoRCDController.isActivaLibroVarios()) {
            for (int i = 0; i < reemplazoRCDController.getListadoNotasDTO().size(); i++) {
                if (reemplazoRCDController.getListadoNotasDTO().get(i).getNota().getCodNota()
                        == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    reemplazoRCDController.getListadoNotasDTO().get(i).setHabilitadoCheck(true);
                }
            }
        }
    }

    /**
     * Prepara y actualiza los datos para la grabación de reemplazo RCD.
     */
    public void actualizar() {
        grabarRegistro = true;
        if("libroVarios".equals(pestaniaTemporal)){
            reemplazoRCDController.setNumeroActual(10);
        }
        if("imprimirBorrador".equals(pestaniaTemporal)){
            reemplazoRCDController.setNumeroActual(9);
        }
        pestaniaProxima = pestaniaTemporal;
        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        boolean grabado = false;
        ReemplazoRCD procesos = new ReemplazoRCD(currentLocale, oficina, usuario.toString());
        String declaranteJuridico = "";
        List<TipoDeclaranteJuridico> declarantesJuridicos = new ArrayList<>();
        String ipAddress = super.getIpClient();
        //instancia para el nuevo registro
        Rcd rcd = new Rcd();
        try {
            //verificar el origen del serial a reemplazar
            if (!onSircRcd) {
                //actualizar el registro existente 
                Rcd registro = procesos.buscarSerialRCD(serialAntiguo, fechaInscripciond);
                Estados estado = new Estados(ESTADO_GRABADO);
                rcd.setEstadoProceso(estado);
                rcd.setFechaYHoraGrabacion(new Date());
                rcd.setUsuario(usuario.getLogin());
                rcd.setFechaAnulacion(new Date());
                rcd.setUsuarioAnulacion(usuario.getLogin());
                procesos.grabarRcd(registro, false);
            } else {
                SircRCD registro = procesos.buscarSerialSIRCRCD(serialAntiguo, DateOperations.getFecha(fechaString, DateOperations.DATE_FORMAT_DD_MM_YYYY));
                rcd.setCodOficinaRCD(new Oficina(registro.getCodOficina()));
                //verificar si el serial se encuentra en la tabla actualizacionesSIRC
                ActualizacionesSirc actSirc = new ActualizacionesSirc();
                Date fechaInscripcionDate = DateOperations.getFecha(fechaString, DateOperations.DATE_FORMAT_DD_MM_YYYY);
                actSirc = procesos.buscarSerialActualizacionesSirc(serialAntiguo, fechaInscripcionDate);
                //si no existe el registrop crearlo
                if (actSirc != null) {
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(TIPO_EVENTO_INSCRIPCION));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL);
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(usuario.getLogin());
                    procesos.grabarActualizacionesSirc(actSirc, false);
                    reemplazoRCDController.setRegistroNuevo(false);
                } else {
                    actSirc = new ActualizacionesSirc();
                    actSirc.setCodOficina(oficina.getCodOficina());
                    actSirc.setTipoRC(TIPO_REGISTRO_DEFUNCION);
                    actSirc.setSerial(serialAntiguo);
                    actSirc.setFechaInscripcion(fechaInscripcionDate);
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(TIPO_EVENTO_INSCRIPCION));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL);
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(usuario.getLogin());
                    procesos.grabarActualizacionesSirc(actSirc, true);
                    reemplazoRCDController.setRegistroNuevo(true);
                }

            }

            //actualizar datos y grabar el nuevo registro
            rcd.setSerial(null);
            rcd.setTipoEventoRCx(new TipoEventoRCx(TIPO_EVENTO_REEMPLAZO_SERIAL));
            rcd.setEstadoProceso(estadosFacade.find(ESTADO_GRABADO));
            rcd.setFechaInscripcion(reemplazoRCDController.getRcdNuevo().getFechaInscripcion());

            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc() != null && !reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()) {
                rcd.setClaseDocIdentidadFallecido(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadFallecido());
            }
            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadFallecido() != null) {
                rcd.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc(), reemplazoRCDController.getRcdNuevo().getNumDocIdentidadFallecido()));
            } else {
                rcd.setNumDocIdentidadFallecido(reemplazoRCDController.getRcdNuevo().getNumDocIdentidadFallecido());
            }
            rcd.setApellido1Fallecido(reemplazoRCDController.getRcdNuevo().getApellido1Fallecido());
            rcd.setApellido2Fallecido(reemplazoRCDController.getRcdNuevo().getApellido2Fallecido());
            rcd.setNombre1Fallecido(reemplazoRCDController.getRcdNuevo().getNombre1Fallecido());
            rcd.setNombre2Fallecido(reemplazoRCDController.getRcdNuevo().getNombre2Fallecido());
            if (reemplazoRCDController.getRcdOld().getParticulaFallecido() != null && !reemplazoRCDController.getRcdOld().getParticulaFallecido().isEmpty()) {
                rcd.setParticulaFallecido(reemplazoRCDController.getRcdOld().getParticulaFallecido());
            }
            if (reemplazoRCDController.getRcdNuevo().getParticulaFallecido() != null && !reemplazoRCDController.getRcdNuevo().getParticulaFallecido().isEmpty()) {
                rcd.setParticulaFallecido(reemplazoRCDController.getRcdNuevo().getParticulaFallecido());
            }
            if (reemplazoRCDController.getRcdOld().getSexo() != null && !reemplazoRCDController.getRcdOld().getSexo().getCodSexo().isEmpty()) {
                rcd.setSexo(new Sexo(reemplazoRCDController.getRcdOld().getSexo().getCodSexo()));
            }
            if (reemplazoRCDController.getRcdNuevo().getSexo().getCodSexo() != null && !reemplazoRCDController.getRcdNuevo().getSexo().getCodSexo().isEmpty()) {
                rcd.setSexo(new Sexo(reemplazoRCDController.getRcdNuevo().getSexo().getCodSexo()));
            }
            if (reemplazoRCDController.getRcdOld().getTipoDeclarante() != null) {
                rcd.setTipoDeclarante(reemplazoRCDController.getRcdOld().getTipoDeclarante());
            }
            if (reemplazoRCDController.getRcdNuevo().getTipoDeclarante() != null) {
                rcd.setTipoDeclarante(reemplazoRCDController.getRcdNuevo().getTipoDeclarante());
            }
            if (reemplazoRCDController.getRcdNuevo().getTipoDeclaranteJuridico() == null) {
                if (reemplazoRCDController.getRcdOld().getClaseDocIdentidadDenunciante() != null && !reemplazoRCDController.getRcdOld().getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadDenunciante(new ClaseDoc(reemplazoRCDController.getRcdOld().getClaseDocIdentidadDenunciante().getClaseDoc()));
                }
                if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null && !reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
                    rcd.setClaseDocIdentidadDenunciante(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante());
                }
                if (reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante() != null && !reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante().isEmpty()) {
                    if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null) {
                        rcd.setNumDocIdentidadDenunciante(valNumDoc.completarNumDoc(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().toString(), reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante()));
                    } else {
                        rcd.setNumDocIdentidadDenunciante(reemplazoRCDController.getRcdNuevo().getNumDocIdentidadDenunciante());
                    }
                }
                if (reemplazoRCDController.getRcdNuevo().getApellido1Denunciante() != null && !reemplazoRCDController.getRcdNuevo().getApellido1Denunciante().isEmpty()) {
                    rcd.setApellido1Denunciante(reemplazoRCDController.getRcdNuevo().getApellido1Denunciante());
                }
                if (reemplazoRCDController.getRcdNuevo().getApellido2Denunciante() != null && !reemplazoRCDController.getRcdNuevo().getApellido2Denunciante().isEmpty()) {
                    rcd.setApellido2Denunciante(reemplazoRCDController.getRcdNuevo().getApellido2Denunciante());
                }
                if (reemplazoRCDController.getRcdNuevo().getNombre1Denunciante() != null && !reemplazoRCDController.getRcdNuevo().getNombre1Denunciante().isEmpty()) {
                    rcd.setNombre1Denunciante(reemplazoRCDController.getRcdNuevo().getNombre1Denunciante());
                }
                if (reemplazoRCDController.getRcdNuevo().getNombre2Denunciante() != null && !reemplazoRCDController.getRcdNuevo().getNombre2Denunciante().isEmpty()) {
                    rcd.setNombre2Denunciante(reemplazoRCDController.getRcdNuevo().getNombre2Denunciante());
                }
                if (reemplazoRCDController.getRcdOld().getParticulaDenunciante() != null && !reemplazoRCDController.getRcdOld().getParticulaDenunciante().isEmpty()) {
                    rcd.setParticulaDenunciante(reemplazoRCDController.getRcdOld().getParticulaDenunciante());
                }
                if (reemplazoRCDController.getRcdNuevo().getParticulaDenunciante() != null && !reemplazoRCDController.getRcdNuevo().getParticulaDenunciante().isEmpty()) {
                    rcd.setParticulaDenunciante(reemplazoRCDController.getRcdNuevo().getParticulaDenunciante());
                }
            }

            rcd.setInconsistenciaNombresInscrito(false);
            rcd.setInconsistenciaNombresDenunciante(false);
            rcd.setInconsistenciaNombresTestigo1(false);
            rcd.setInconsistenciaNombresTestigo2(false);
            rcd.setInconsistenciaSexo(false);

            if (reemplazoRCDController.getRcdOld().getApellido1Fallecido() != null && reemplazoRCDController.getRcdNuevo().getApellido1Fallecido() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido1Fallecido().equals(reemplazoRCDController.getRcdNuevo().getApellido1Fallecido())) {
                    rcd.setInconsistenciaNombresInscrito(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getParticulaFallecido() != null && reemplazoRCDController.getRcdNuevo().getParticulaFallecido() != null) {
                if (!reemplazoRCDController.getRcdOld().getParticulaFallecido().equals(reemplazoRCDController.getRcdNuevo().getParticulaFallecido())) {
                    rcd.setInconsistenciaNombresInscrito(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getApellido2Fallecido() != null && reemplazoRCDController.getRcdNuevo().getApellido2Fallecido() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido2Fallecido().equals(reemplazoRCDController.getRcdNuevo().getApellido2Fallecido())) {
                    rcd.setInconsistenciaNombresInscrito(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre1Fallecido() != null && reemplazoRCDController.getRcdNuevo().getNombre1Fallecido() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre1Fallecido().equals(reemplazoRCDController.getRcdNuevo().getNombre1Fallecido())) {
                    rcd.setInconsistenciaNombresInscrito(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre2Fallecido() != null && reemplazoRCDController.getRcdNuevo().getNombre2Fallecido() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre2Fallecido().equals(reemplazoRCDController.getRcdNuevo().getNombre2Fallecido())) {
                    rcd.setInconsistenciaNombresInscrito(true);
                }
            }

            if (reemplazoRCDController.getRcdOld().getApellido1Denunciante() != null && reemplazoRCDController.getRcdNuevo().getApellido1Denunciante() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido1Denunciante().equals(reemplazoRCDController.getRcdNuevo().getApellido1Denunciante())) {
                    rcd.setInconsistenciaNombresDenunciante(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getParticulaDenunciante() != null && reemplazoRCDController.getRcdNuevo().getParticulaDenunciante() != null) {
                if (!reemplazoRCDController.getRcdOld().getParticulaDenunciante().equals(reemplazoRCDController.getRcdNuevo().getParticulaDenunciante())) {
                    rcd.setInconsistenciaNombresDenunciante(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getApellido2Denunciante() != null && reemplazoRCDController.getRcdNuevo().getApellido2Denunciante() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido2Denunciante().equals(reemplazoRCDController.getRcdNuevo().getApellido2Denunciante())) {
                    rcd.setInconsistenciaNombresDenunciante(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre1Denunciante() != null && reemplazoRCDController.getRcdNuevo().getNombre1Denunciante() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre1Denunciante().equals(reemplazoRCDController.getRcdNuevo().getNombre1Denunciante())) {
                    rcd.setInconsistenciaNombresDenunciante(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre2Denunciante() != null && reemplazoRCDController.getRcdNuevo().getNombre2Denunciante() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre2Denunciante().equals(reemplazoRCDController.getRcdNuevo().getNombre2Denunciante())) {
                    rcd.setInconsistenciaNombresDenunciante(true);
                }
            }

            if (reemplazoRCDController.getRcdOld().getApellido1Testigo1() != null && reemplazoRCDController.getRcdNuevo().getApellido1Testigo1() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido1Testigo1().equals(reemplazoRCDController.getRcdNuevo().getApellido1Testigo1())) {
                    rcd.setInconsistenciaNombresTestigo1(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getParticulaTestigo1() != null && reemplazoRCDController.getRcdNuevo().getParticulaTestigo1() != null) {
                if (!reemplazoRCDController.getRcdOld().getParticulaTestigo1().equals(reemplazoRCDController.getRcdNuevo().getParticulaTestigo1())) {
                    rcd.setInconsistenciaNombresTestigo1(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getApellido2Testigo1() != null && reemplazoRCDController.getRcdNuevo().getApellido2Testigo1() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido2Testigo1().equals(reemplazoRCDController.getRcdNuevo().getApellido2Testigo1())) {
                    rcd.setInconsistenciaNombresTestigo1(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre1Testigo1() != null && reemplazoRCDController.getRcdNuevo().getNombre1Testigo1() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre1Testigo1().equals(reemplazoRCDController.getRcdNuevo().getNombre1Testigo1())) {
                    rcd.setInconsistenciaNombresTestigo1(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre2Testigo1() != null && reemplazoRCDController.getRcdNuevo().getNombre2Testigo1() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre2Testigo1().equals(reemplazoRCDController.getRcdNuevo().getNombre2Testigo1())) {
                    rcd.setInconsistenciaNombresTestigo1(true);
                }
            }

            if (reemplazoRCDController.getRcdOld().getApellido1Testigo2() != null && reemplazoRCDController.getRcdNuevo().getApellido1Testigo2() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido1Testigo2().equals(reemplazoRCDController.getRcdNuevo().getApellido1Testigo2())) {
                    rcd.setInconsistenciaNombresTestigo2(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getParticulaTestigo2() != null && reemplazoRCDController.getRcdNuevo().getParticulaTestigo2() != null) {
                if (!reemplazoRCDController.getRcdOld().getParticulaTestigo2().equals(reemplazoRCDController.getRcdNuevo().getParticulaTestigo2())) {
                    rcd.setInconsistenciaNombresTestigo2(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getApellido2Testigo2() != null && reemplazoRCDController.getRcdNuevo().getApellido2Testigo2() != null) {
                if (!reemplazoRCDController.getRcdOld().getApellido2Testigo2().equals(reemplazoRCDController.getRcdNuevo().getApellido2Testigo2())) {
                    rcd.setInconsistenciaNombresTestigo2(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre1Testigo2() != null && reemplazoRCDController.getRcdNuevo().getNombre1Testigo2() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre1Testigo2().equals(reemplazoRCDController.getRcdNuevo().getNombre1Testigo2())) {
                    rcd.setInconsistenciaNombresTestigo2(true);
                }
            }
            if (reemplazoRCDController.getRcdOld().getNombre2Testigo2() != null && reemplazoRCDController.getRcdNuevo().getNombre2Testigo2() != null) {
                if (!reemplazoRCDController.getRcdOld().getNombre2Testigo2().equals(reemplazoRCDController.getRcdNuevo().getNombre2Testigo2())) {
                    rcd.setInconsistenciaNombresTestigo2(true);
                }
            }

            if (!reemplazoRCDController.getRcdOld().getSexo().equals(reemplazoRCDController.getRcdNuevo().getSexo())) {
                rcd.setInconsistenciaSexo(true);
            }

            if (reemplazoRCDController.getRcdNuevo().getTipoDeclaranteJuridico() != null) {
                rcd.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(reemplazoRCDController.getRcdNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()));
            }
            if (reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo1() != null && !reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
                rcd.setClaseDocIdentidadTestigo1(new ClaseDoc(reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo1().getClaseDoc()));
            }
            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc() != null && !reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
                rcd.setClaseDocIdentidadTestigo1(new ClaseDoc(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc()));
            }
            if (rcd.getClaseDocIdentidadTestigo1() != null) {
                if (rcd.getNumDocIdentidadTestigo1() == null) {
                    rcd.setNumDocIdentidadTestigo1("");
                    reemplazoRCDController.getRcdNuevo().setApellido1Testigo1("");
                    reemplazoRCDController.getRcdNuevo().setApellido2Testigo1("");
                    reemplazoRCDController.getRcdNuevo().setNombre1Testigo1("");
                    reemplazoRCDController.getRcdNuevo().setNombre2Testigo1("");
                    reemplazoRCDController.getRcdNuevo().setParticulaTestigo1("");
                }
                rcd.setNumDocIdentidadTestigo1(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1()));
            } else {
                rcd.setNumDocIdentidadTestigo1(reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo1());
            }
            rcd.setApellido1Testigo1(reemplazoRCDController.getRcdNuevo().getApellido1Testigo1());
            rcd.setApellido2Testigo1(reemplazoRCDController.getRcdNuevo().getApellido2Testigo1());
            rcd.setNombre1Testigo1(reemplazoRCDController.getRcdNuevo().getNombre1Testigo1());
            rcd.setNombre2Testigo1(reemplazoRCDController.getRcdNuevo().getNombre2Testigo1());

            if (reemplazoRCDController.getRcdOld().getParticulaTestigo1() != null && !reemplazoRCDController.getRcdOld().getParticulaTestigo1().isEmpty()) {
                rcd.setParticulaTestigo1(reemplazoRCDController.getRcdOld().getParticulaTestigo1());
            }
            if (reemplazoRCDController.getRcdNuevo().getParticulaTestigo1() != null && !reemplazoRCDController.getRcdNuevo().getParticulaTestigo1().isEmpty()) {
                rcd.setParticulaTestigo1(reemplazoRCDController.getRcdNuevo().getParticulaTestigo1());
            }
            if (reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo2() != null && !reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
                rcd.setClaseDocIdentidadTestigo2(new ClaseDoc(reemplazoRCDController.getRcdOld().getClaseDocIdentidadTestigo2().getClaseDoc()));
            }
            if (reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc() != null && !reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
                rcd.setClaseDocIdentidadTestigo2(new ClaseDoc(reemplazoRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc()));
            }
            if (rcd.getClaseDocIdentidadTestigo2() != null) {
                if (rcd.getNumDocIdentidadTestigo2() == null) {
                    rcd.setNumDocIdentidadTestigo2("");
                    reemplazoRCDController.getRcdNuevo().setApellido1Testigo2("");
                    reemplazoRCDController.getRcdNuevo().setApellido2Testigo2("");
                    reemplazoRCDController.getRcdNuevo().setNombre1Testigo2("");
                    reemplazoRCDController.getRcdNuevo().setNombre2Testigo2("");
                    reemplazoRCDController.getRcdNuevo().setParticulaTestigo2("");
                }
                rcd.setNumDocIdentidadTestigo2(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2()));
            } else {
                rcd.setNumDocIdentidadTestigo2(reemplazoRCDController.getRcdNuevo().getNumDocIdentidadTestigo2());
            }
            rcd.setApellido1Testigo2(reemplazoRCDController.getRcdNuevo().getApellido1Testigo2());
            rcd.setApellido2Testigo2(reemplazoRCDController.getRcdNuevo().getApellido2Testigo2());
            rcd.setNombre1Testigo2(reemplazoRCDController.getRcdNuevo().getNombre1Testigo2());
            rcd.setNombre2Testigo2(reemplazoRCDController.getRcdNuevo().getNombre2Testigo2());

            if (reemplazoRCDController.getRcdOld().getParticulaTestigo2() != null && !reemplazoRCDController.getRcdOld().getParticulaTestigo2().isEmpty()) {
                rcd.setParticulaTestigo2(reemplazoRCDController.getRcdOld().getParticulaTestigo2());
            }
            if (reemplazoRCDController.getRcdNuevo().getParticulaTestigo2() != null && !reemplazoRCDController.getRcdNuevo().getParticulaTestigo2().isEmpty()) {
                rcd.setParticulaTestigo2(reemplazoRCDController.getRcdNuevo().getParticulaTestigo2());
            }

            //lugar de defuncion
            if (reemplazoRCDController.getRcdOld().getPaisDefuncion().getCodPais() != null && !reemplazoRCDController.getRcdOld().getPaisDefuncion().getCodPais().equals(0)) {
                rcd.setPaisDefuncion(new Pais(reemplazoRCDController.getRcdOld().getPaisDefuncion().getCodPais()));
            }
            if (reemplazoRCDController.getRcdOld().getDeptoDefuncion() != null && !reemplazoRCDController.getRcdOld().getDeptoDefuncion().getCodDepto().equals(0)) {
                rcd.setDeptoDefuncion(new Depto(reemplazoRCDController.getRcdOld().getDeptoDefuncion().getCodDepto()));
            }
            if (reemplazoRCDController.getRcdOld().getMpioDefuncion() != null && reemplazoRCDController.getRcdOld().getMpioDefuncion().getCodMpio().equals(0)) {
                rcd.setMpioDefuncion(new Mpio(reemplazoRCDController.getRcdOld().getMpioDefuncion().getCodMpio()));
            }
            if (reemplazoRCDController.getRcdOld().getCorregDefuncion() != null) {
                rcd.setCorregDefuncion(new Correg(reemplazoRCDController.getRcdOld().getCorregDefuncion().getCodCorreg()));
            }
            //reemplazar lugar si los campos estan habilitados 
            if (reemplazoRCDController.getRcdNuevo().getPaisDefuncion() != null) {
                rcd.setPaisDefuncion(new Pais(reemplazoRCDController.getRcdNuevo().getPaisDefuncion().getCodPais()));
            }
            if (reemplazoRCDController.getRcdNuevo().getDeptoDefuncion() != null) {
                rcd.setDeptoDefuncion(new Depto(reemplazoRCDController.getRcdNuevo().getDeptoDefuncion().getCodDepto()));
            }
            if (reemplazoRCDController.getRcdNuevo().getMpioDefuncion() != null) {
                rcd.setMpioDefuncion(new Mpio(reemplazoRCDController.getRcdNuevo().getMpioDefuncion().getCodMpio()));
            }
            if (reemplazoRCDController.getRcdNuevo().getCorregDefuncion() != null) {
                rcd.setCorregDefuncion(new Correg(reemplazoRCDController.getRcdNuevo().getCorregDefuncion().getCodCorreg()));
            }

            if (reemplazoRCDController.getRcdNuevo().getPaisDefuncion() != null) {
                if (reemplazoRCDController.getRcdNuevo().getDeptoDefuncion() == null) {
                    rcd.setDeptoDefuncion(new Depto(Short.parseShort("0")));
                }
            }
            if (reemplazoRCDController.getRcdNuevo().getFechaDefuncion() != null) {
                rcd.setFechaDefuncion(reemplazoRCDController.getRcdNuevo().getFechaDefuncion());
            } else {
                rcd.setFechaDefuncion(null);
            }

            if (reemplazoRCDController.getRcdNuevo().getHoraDefuncion() != null) {
                rcd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + reemplazoRCDController.getHoraDefuncion() + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            }

            if (reemplazoRCDController.getRcdNuevo().getNombresInspector() != null) {
                rcd.setNombresFuncionario(reemplazoRCDController.getRcdNuevo().getNombresInspector());
            } else {
                rcd.setNombresInspector("");
            }
            if (reemplazoRCDController.getRcdNuevo().getCargoInspector() != null) {
                rcd.setCargoInspector(reemplazoRCDController.getRcdNuevo().getCargoInspector());
            } else {
                rcd.setCargoInspector("");
            }
            if (reemplazoRCDController.getRcdNuevo().getJuzgado() != null) {
                rcd.setJuzgado(reemplazoRCDController.getRcdNuevo().getJuzgado());
            } else {
                rcd.setJuzgado("");
            }
            if (reemplazoRCDController.getRcdNuevo().getFechaSentencia() != null) {
                rcd.setFechaSentencia(DateOperations.getFecha(reemplazoRCDController.getRcdNuevo().getFechaSentencia().toString(), "dd/MM/yyyy"));
            } else {
                rcd.setFechaSentencia(null);
            }
            if (reemplazoRCDController.getRcdNuevo().getNumCertificadoDefuncion() != null) {
                rcd.setNumCertificadoDefuncion(reemplazoRCDController.getRcdNuevo().getNumCertificadoDefuncion());
            } else {
                rcd.setNumCertificadoDefuncion("");
            }
            if (reemplazoRCDController.getRcdNuevo().getNombresFuncionario() != null) {
                rcd.setNombresFuncionario(reemplazoRCDController.getRcdNuevo().getNombresFuncionario());
            } else {
                rcd.setNombresFuncionario("");
            }

            if (reemplazoRCDController.getRcdNuevo().getCargoFuncionario() != null) {
                rcd.setCargoFuncionario(reemplazoRCDController.getRcdNuevo().getCargoFuncionario());
            } else {
                rcd.setCargoFuncionario("");
            }
            reemplazoRCDController.getRcdNuevo().setNotas("");

            rcd.setCodOficinaRCD(reemplazoRCDController.oficinaUsuario);
            rcd.setNombresFuncionarioAutoriza(reemplazoRCDController.getRcdNuevo().getNombresFuncionarioAutoriza());

            reemplazoRCDController.validaNotasTabla();
            rcd.setNotas(reemplazoRCDController.getRcdNuevo().getNotas());
            rcd.setNotasIRG(reemplazoRCDController.getRcdNuevo().getNotasIRG());

            //Declarantes Juridicos
            JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                    = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);

            List<TipoDeclaranteJuridicoRCx> lista = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                    new String[]{"tipoRC", "tipoEventoRCx"},
                    TIPO_REGISTRO_DEFUNCION,
                    TIPO_EVENTO_REEMPLAZO_SERIAL);

            lista.forEach((t) -> {
                declarantesJuridicos.add(t.getTipoDeclaranteJuridico());
            });

            if (rcd.getTipoDeclaranteJuridico() != null) {
                declaranteJuridico = rcd.getTipoDeclaranteJuridico().toString();
            }

            List<Notas> listadoNotas = NotaParser.stringToNotas(rcd.getNotas());

            if (listadoNotas != null && !listadoNotas.isEmpty()) {
                String tempNotasConfirmar = PropertyGetter.getConfigProperty("NOTAS_REEMPLAZO_D_CONFIRMAR");
                List<String> notasConfirmar = Arrays.asList(tempNotasConfirmar.split(","));
                String notaCorreccionDeclarante = PropertyGetter.getConfigProperty("NOTA_CORRECCION_DECLARANTE");
                boolean tieneNotaDeclarante = false;

                for (Notas n : listadoNotas) {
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
                        if (t.getCodTipoDeclaranteJuridico().trim().equalsIgnoreCase(declaranteJuridico.trim())) {
                            esta = true;
                            break;
                        }
                    }

                    if (!esta) {
                        JpaGenericController<TipoDeclaranteJuridico> daoD
                                = new JpaGenericController<>(TipoDeclaranteJuridico.class);

                        TipoDeclaranteJuridico tDJ = daoD.find(declaranteJuridico.toUpperCase());

                        if (tDJ != null) {
                            declarantesJuridicos.add(tDJ);
                        }
                    }
                }
            }

            rcd.setDocAntecedente(reemplazoRCDController.getRcdNuevo().getDocAntecedente());
            rcd.setIdRCD(reemplazoRCDController.getRcdNuevo().getIdRCD());
            rcd.setInconsistenciaNombresInscrito(reemplazoRCDController.getRcdNuevo().getInconsistenciaNombresInscrito());
            rcd.setInconsistenciaNombresDenunciante(reemplazoRCDController.getRcdNuevo().getInconsistenciaNombresDenunciante());
            rcd.setInconsistenciaNombresTestigo1(reemplazoRCDController.getRcdNuevo().getInconsistenciaNombresTestigo1());
            rcd.setInconsistenciaNombresTestigo2(reemplazoRCDController.getRcdNuevo().getInconsistenciaNombresTestigo2());
            rcd.setCamposInconsistencia(reemplazoRCDController.getRcdNuevo().getCamposInconsistencia());
            rcd.setInconsistenciaSexo(reemplazoRCDController.getRcdNuevo().getInconsistenciaSexo());
            rcd.setIpUsuario(ipAddress);
            rcd.setUsuario(usuario.getLogin());
            rcd.setFechaYHoraGrabacion(new Date());
            grabado = procesos.grabarRcd(rcd, false);

            if (grabado) {
                reemplazoRCDController.setRcdNuevo(rcd);
                if (!reemplazoRCDController.iniciarLibroVarios()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "grabadoSatisfactorio", FacesMessage.SEVERITY_INFO);
                }
                JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<>(ClaseDoc.class);
                List<ClaseDoc> claseDoc = jpaClaseDoc.findEntities();
                String cadenaClaseDoc = "";
                String cadenaDescClaseDoc = "";

                for (int i = 0; i < claseDoc.size(); i++) {
                    cadenaClaseDoc = cadenaClaseDoc + "-" + claseDoc.get(i).getClaseDoc();
                    cadenaDescClaseDoc = cadenaDescClaseDoc + "-" + claseDoc.get(i).getDescripcion().replace("\n", "").replace("\r", "");
                }
            }
        } catch (NumberFormatException e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rercd.error.validarformulario", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Carga los motivos de reemplazo dado el tipo antecedente.
     */
    public void changeDocAntecedente() {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("tipoEventoRCx", reemplazoRCDController.getTipoEvento());
            map.put("tipoRC", reemplazoRCDController.getTipoRegistro());
            map.put("codTipoDocAntecedente", reemplazoRCDController.getTipoDocSeleccionado());
            map.put("aplica", true);
            reemplazoRCDController.setMotivosReemplazo(reemplazoRCDController.getMotivosReemplazoDAO().
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map));
            RequestContext.getCurrentInstance().update("formularioRCX:panelDocAntecedenteMotivo");
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        reemplazoRCDController.setListadoNotasDTO(null);
        recuperarMotivosReemplazo();
    }

    /**
     * @return reemplazoRCDController
     */
    public ReemplazoRCDController getReemplazoRCDController() {
        return reemplazoRCDController;
    }

    /**
     * @param reemplazoRCDController
     */
    public void setReemplazoRCDController(ReemplazoRCDController reemplazoRCDController) {
        this.reemplazoRCDController = reemplazoRCDController;
    }

    /**
     * @return fechaInscripciond
     */
    public Date getFechaInscripciond() {
        return fechaInscripciond;
    }

    /**
     * @param fechaInscripciond
     */
    public void setFechaInscripciond(Date fechaInscripciond) {
        this.fechaInscripciond = fechaInscripciond;
    }
}
