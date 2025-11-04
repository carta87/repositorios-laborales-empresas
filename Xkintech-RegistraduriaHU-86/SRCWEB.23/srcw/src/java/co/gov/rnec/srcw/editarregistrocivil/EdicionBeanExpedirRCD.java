package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.defuncion.ExpedirRCDController;
import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UISelectItems;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;

/**
 * Clase control usada para realizar la edición de expedir RCD
 * 
 * <p>
 *  Clase controladora para gestionar el flujo de trabajo 
 *  relacionado con la edición de registro civil de defunción en estado grabado.
 * </p>
 * <p>Creado por la HU-86</p>
 * @author Daniel Salguero - Nitolo - 2023/10/30.
 */
@ViewScoped
@ManagedBean
public class EdicionBeanExpedirRCD extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1002L;

    private static final Logger LOG = Logger.getLogger(EdicionBeanExpedirRCD.class.getName());
    
    /**
     * Búsqueda de literales desde languages.Mensajes
     */
    protected static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);    

    /**
     * Identificador del tipo de evento para inscripción.
     */
    private static final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /**
     * Identificador del tipo declarante juridico.
     */
    private static final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
    
    /**
     * Identificador del tipo declarante natural.
     */
    private static final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");
    
    /**
     * Identificador del tipo declarante natural.
     */
    private static final String CODIGO_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    
    /**
     * Valor del texto que se muestra en el botón siguiente cuando se está en la
     * pestania de imprimir borrador
     */
    final protected String SIGUIENTE_TEXTO = rb.getString("boton.siguiente");    
    
    /**
     * Identificador de estado grabado.
     */
    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
  
    /**
     * Dao de RCD.
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * Dao Estados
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
     * Indica el módulo de la funcionalidad.
     */
    private String modulo;

    /**
     * Indica el ítem de la funcionalidad.
     */
    private boolean  cargarDatosFormulario;

    /**
     * Bandera para que se ejecute el método prepararDatos una vez.
     */
    private boolean datosPreparados = false;
    
    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;  
    
    /**
     * Parámetro de idioma.
     */     
    private Locale locale;
    
    /**
     * Parámetro de idioma.
     */     
    private String idioma;

     /**
     * Variable idioma tipo Locale.
     */     
    private Locale currentLocale; 
    
    /**
     * parametro de properties.
     */ 
    private static final ResourceBundle MENSAJES = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");    
    
    /**
     * Mensaje de error que se mostrara si se trata de guardar un registro civil sin datos.
     */
    public static final String ERROR_SIN_DATOS = MENSAJES.getString("error.validar.sin.datos"); 
    
    /**
     * Id del perfil Funcionarios clínicas y hospitales en la tabla {@code SGR_PERFIL}
     */
    public static final String TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");   
    
    /**
     * Mensaje de error que se mostrara si no existe una oficina que autoriza la creación del registro civil
     */
    public static final String ERROR_SIN_OFICINA_AUTORIZA = MENSAJES.getString("error.validar.ofician.autriza");    
    
     /**
     * usuario de la sesión.
     */
    protected SgrUsuario usuarioSes;  
    
    /**
     * Indica el ítem de la funcionalidad.
     */
    private String itemString;
    
    /**
     * Item para expedir RCD en entero.
     */        
    private int item; 
    
    /**
     * Objeto de libro de varios para edición.
     */
    private LibroVarios libroVariosEdicion;
    
    /**
     * Bean encargado de la edicion de seriales, el cual permite editar registros.
     */  
    @ManagedProperty("#{expedirRCDController}")
    private ExpedirRCDController expedirRCDController;


    /**
    * Instancia los atributos necesarios para que el requerimiento de Expedir RCD en edición de seriales.
    */ 
    @PostConstruct
    private void buildCtrl() {

        //incializacion de DAO
        expedirRCDController.setMostrarConfirmacionImprimirBorradorEdicion(false);
        daoRcd = new JpaGenericController<>(Rcd.class);
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);

        idioma = ((String) super.getFromSession("language") == null) || ((String) super.getFromSession("language")).isEmpty()
                ? PropertyGetter.getConfigProperty("IDIOMA_BASE") : (String) super.getFromSession("language");
        currentLocale = new Locale(idioma);

        Locale locale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
        formatter = new MessageFormat("", locale);

        oficina = (Oficina) this.getFromSession("oficina");
        usuario = (SgrUsuario) super.getFromSession("usuario");
        modulo = (String) super.getRequestParameterMap().get("modulo");
        this.itemString = (String) super.getRequestParameterMap().get("item");
        if (this.itemString == null) {
            return;
        }
        this.item = Integer.parseInt(itemString);
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        usuarioSes = (SgrUsuario) sessionMap.get("usuario");

    }
 
    /**
     * Se encarga de realizar validaciones segun la pestaña para habilitar
     * actual y procesos que debera ejecutar en cada una y realizar su actualización.
     * @param event  recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */   
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();
        boolean banderaDocPres = expedirRCDController.isActivaAutorizacionJudicial()|| expedirRCDController.isActivaCertificadoMedico() 
                                 || expedirRCDController.isActivaOrdenJudicial() || expedirRCDController.isActivaSentenciaJudicial();
        expedirRCDController.setBanderaDocPres(banderaDocPres);
        if (expedirRCDController.getNumeroActual() <= 4) {
            expedirRCDController.setRequeridoCamposTestigoUno(false);
            expedirRCDController.setRequeridoCamposTestigoDos(false);
        }
        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que sera¡ usado para navegación
        expedirRCDController.setBotonSiguienteAjax(false);

        if (pestaniaProxima.equals("oficinaRegistro")) {
            expedirRCDController.setNumeroActual(1);
        } else if (pestaniaProxima.equals("datosDefuncion")) {
            expedirRCDController.setNumeroActual(2);
        } else if (pestaniaProxima.equals("documentoPresentado") || pestaniaProxima.equals("datosDenunciante")) {
            expedirRCDController.setNumeroActual(3);
        } else if (pestaniaProxima.equals("datosTestigos")) {
            expedirRCDController.setNumeroActual(4);
        } else if (pestaniaProxima.equals("notas")) {
            expedirRCDController.setNumeroActual(5);
        } else if (pestaniaProxima.equals("borrador")) {
            expedirRCDController.setNumeroActual(6);
        } else if (pestaniaProxima.equals("imprimirBorrador")) {
            expedirRCDController.setNumeroActual(7);
        }
        //Validación para que cuando aparezca la pestaña de documento presentado actualice el número de pestaña actual. 
        if ((pestaniaProxima.equals("datosDenunciante") || pestaniaProxima.equals("datosTestigos") || pestaniaProxima.equals("notas") || pestaniaProxima.equals("borrador"))
                && banderaDocPres) {
            expedirRCDController.setNumeroActual(expedirRCDController.getNumeroActual() + 1);
        }
        
         //Lógica en pestaña Actual
        LOG.log(Level.INFO, "ExpedirRCD - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            
            case "oficinaRegistro":
                break;
                
            case "datosDefuncion":
                if (pestaniaProxima.equals("documentoPresentado") || pestaniaProxima.equals("datosDenunciante")) {
                    if (expedirRCDController.getNumeroAntiguo()!= null){
                        if (expedirRCDController.validarDobleInscripcionNAFRcd(expedirRCDController.getRcdNuevo())) {
                            pestaniaProxima = pestaniaActual;
                            expedirRCDController.setNumeroActual(2);
                        }
                    }
                }
                break;
        
            case "datosTestigos":
                recuperarNotasGrabadas();
                if (pestaniaProxima.equals("notas")) {
                    if (expedirRCDController.getRcdNuevo().getDocAntecedente().getCodTipoDocAntecedente().equals(expedirRCDController.getTESTIGOS())) {
                        if (!expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().equals(expedirRCDController.getTIPO_DOCUMENTO_SIN_TESTIGO())) {
                            if (expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1().equals("")
                                    || expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1() == null) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }
                            if (expedirRCDController.getRcdNuevo().getApellido1Testigo1() == null
                                    || expedirRCDController.getRcdNuevo().getApellido1Testigo1().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }
                            if (expedirRCDController.getRcdNuevo().getNombre1Testigo1() == null
                                    || expedirRCDController.getRcdNuevo().getNombre1Testigo1().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }

                            expedirRCDController.setRequeridoCamposTestigoUno(true);
                        }
                        if (!expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().equals(expedirRCDController.getTIPO_DOCUMENTO_SIN_TESTIGO())) {

                            if (expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2().equals("")
                                    || expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2() == null) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }
                            if (expedirRCDController.getRcdNuevo().getApellido1Testigo2() == null
                                    || expedirRCDController.getRcdNuevo().getApellido1Testigo2().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }
                            if (expedirRCDController.getRcdNuevo().getNombre1Testigo2() == null
                                    || expedirRCDController.getRcdNuevo().getNombre1Testigo2().equals("")) {
                                pestaniaProxima = pestaniaActual;
                                if (banderaDocPres) {
                                    expedirRCDController.setNumeroActual(5);
                                } else {
                                    expedirRCDController.setNumeroActual(4);
                                }
                            }
                            expedirRCDController.setRequeridoCamposTestigoDos(true);
                        }
                        RequestContext.getCurrentInstance().update("formularioRCX:panelDatosDeTestigos");
                    }
                }
                break;
            case "notas":
                if (pestaniaProxima.equals("borrador")) {
                    expedirRCDController.validaNotasTabla();
                    expedirRCDController.generarReporteRCD(false);
                }
                if (!expedirRCDController.validarContinuarGrabacion()) {
                    if (banderaDocPres) {
                        expedirRCDController.setNumeroActual(6);
                    } else {
                        expedirRCDController.setNumeroActual(5);
                    }
                    if (pestaniaProxima.equals("borrador")) {
                        pestaniaProxima = pestaniaActual;
                    }
                }                  
                if ("documentoPresentado".equals(pestaniaProxima)) {
                    expedirRCDController.setNumeroActual(3);
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima) && banderaDocPres) {
                    expedirRCDController.setNumeroActual(7);
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("label.boton.continuar.grabar"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("G");
                }
                if ("datosTestigos".equals(pestaniaProxima) && !banderaDocPres) {
                    expedirRCDController.setNumeroActual(4);
                }
                if ("borrador".equals(pestaniaProxima) && !banderaDocPres) {
                    expedirRCDController.setNumeroActual(6);
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("label.boton.continuar.grabar"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("G");
                }
                break;
            case "borrador":
                //Dependiendo de la cantidad de notas va permitir continuar
                if (expedirRCDController.validarContinuarGrabacion()) {
                    if (expedirRCDController.getContinuarGrabar()) {
                          actualizar();
                    }
                    
                    if ("libroVarios".equals(pestaniaProxima) && !expedirRCDController.isMostrarDialogosGrabacion()) {
                       expedirRCDController.setTextoBotonSiguiente(SIGUIENTE_TEXTO);
                        expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    }                       

                    //mantenga en pestaña de borrador para mostrar mensajes de confirmación grabación
                    if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && expedirRCDController.isMostrarDialogosGrabacion()) {
                        expedirRCDController.setMostrarDialogosGrabacion(false);
                        pestaniaProxima = pestaniaActual;
                        RequestContext context = RequestContext.getCurrentInstance();
                        context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                    }

                    if ("imprimirBorrador".equals(pestaniaProxima) && banderaDocPres) {
                        expedirRCDController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                        expedirRCDController.setNumeroActual(8);
                    } else if ("imprimirBorrador".equals(pestaniaProxima)) {
                        expedirRCDController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                        expedirRCDController.setNumeroActual(7);
                    } else if (!"imprimirBorrador".equals(pestaniaProxima) && !expedirRCDController.isMostrarDialogosGrabacion() && !banderaDocPres) {
                        expedirRCDController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                        expedirRCDController.setNumeroActual(6);
                    }
                } 
                
                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    expedirRCDController.setNumeroActual(5);
                }
                
                if ("documentoPresentado".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(3);
                    }                

                if ("datosTestigos".equals(pestaniaProxima) && banderaDocPres) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(5);
                } else if ("datosTestigos".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(4);
                }
                
                if ("datosDenunciante".equals(pestaniaProxima) && banderaDocPres) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(4);
                } else if ("datosDenunciante".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(3);
                } 
                
                if ("datosDefuncion".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(2);
                    }

                if ("oficinaRegistro".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(1);
                    }
                                  
                if ("notas".equals(pestaniaProxima) && banderaDocPres) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(6);
                } else if ("notas".equals(pestaniaProxima)) {
                    expedirRCDController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCDController.setTeclaAccesoBotonSiguiente("S");
                    expedirRCDController.setNumeroActual(5);
                }
                break;

            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    expedirRCDController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    expedirRCDController.setNumeroActual(expedirRCDController.isActivaLibroVarios() ? 9 : 8);
                    expedirRCDController.actualizarRegistro(daoEstados.find(ESTADO_GRABADO));
                    if (expedirRCDController.getLibroVariosDTO().getLibroVarios() != null &&
                         expedirRCDController.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    }else {
                        //Crea el libro de varios
                        expedirRCDController.confirmacionImpresion();
                    }                    
                }
                break;

            case "imprimirBorrador":
                if (expedirRCDController.getImpresionExitosa() == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;

        }
        if (pestaniaProxima.equals("libroVarios")) {
            expedirRCDController.setNumeroActual(8);
            Rcd registroActualizado = daoRcd.find(expedirRCDController.getRcdNuevo().getIdRCD());
            expedirRCDController.configurarDatosLibroVarios(registroActualizado, expedirRCDController.getLibroVariosDTO());
            recuperarLibroVarios();//Nuevo edición Seriales            

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCX:dlgConfirmacionBorrador"));

        }
        LOG.log(Level.INFO, "ExpedirRCD - pestaña proxima: {0} ", pestaniaProxima);

        expedirRCDController.setPestania(pestaniaProxima);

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
     * Se encarga de alistar campos que no se visualizaban al setear el objeto.
     */
    public void prepararDatos() {
        try {
            if (!datosPreparados) {
                //Se recupera datos para formulario de edición.
                Rcd rcdEdicionSeriales = (Rcd) super.getFromSession("EdicionSerialRC");
                if (rcdEdicionSeriales != null) {
                    expedirRCDController.setRcdNuevo(rcdEdicionSeriales);
                    HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
                    sesion.removeAttribute("EdicionSerialRC"); 
                    expedirRCDController.validarVistaDocumentoPresentado();
                }
                
                 //Usada para recuperar datos en solo una ocasión.
                cargarDatosFormulario = true;
            //Usada para no activar la consultas en SIRC ya que cumple los requisitos para edición.
            
            expedirRCDController.setNumDocInscritoEditable(Boolean.FALSE);
            
            //Alista los campos de departamento y municipio del lugar de defunción.
            if (expedirRCDController.getRcdNuevo().getPaisDefuncion()!= null
                    && !Utilidades.isEmptyOrNullable(expedirRCDController.getRcdNuevo().getPaisDefuncion().getDescripcion())) {
                if (expedirRCDController.getRcdNuevo().getPaisDefuncion().getTieneDpto()) {
                    expedirRCDController.setDepartamentoList(expedirRCDController.getDepartamentoFacade().findEntity("Depto.findByColombia", null));
                } else {
                    expedirRCDController.setDepartamentoList(expedirRCDController.getDepartamentoFacade().findEntity("Depto.findByExterior", null));
                }
                if (expedirRCDController.getRcdNuevo().getDeptoDefuncion()!= null) {
                    Map<String, Object> tipoDocumentosParam = new HashMap<>();
                    tipoDocumentosParam.put("pais", expedirRCDController.getRcdNuevo().getPaisDefuncion());
                    tipoDocumentosParam.put("depto", expedirRCDController.getRcdNuevo().getDeptoDefuncion());
                    expedirRCDController.setMunicipioList(expedirRCDController.getMunicipioFacade().findEntity("Mpio.findByPaisDepto", tipoDocumentosParam));
                }
                
                if (expedirRCDController.getRcdNuevo().getMpioDefuncion()!= null) {
                    Map<String, Object> tipoDocumentosParam = new HashMap<>();                    
                    tipoDocumentosParam.put("depto", expedirRCDController.getRcdNuevo().getDeptoDefuncion().getCodDepto());
                    tipoDocumentosParam.put("mpio", expedirRCDController.getRcdNuevo().getMpioDefuncion().getMpio());
                    expedirRCDController.setCorregimientoList(expedirRCDController.getCorregimientoFacade().findEntity("Correg.findByIdDeptoMpio", tipoDocumentosParam));
                } 
            }
            
            //Alista los campos de descripción de documento antecedente y descripción declarante jurídico. 
            NotasDTO listaNotasRecuperadas = new NotasDTO();
            listaNotasRecuperadas.getListNotasDTO(NotaParser.stringToNotas(expedirRCDController.getRcdNuevo().getNotas()))
                    .forEach(nota -> {
                        expedirRCDController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                            String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                expedirRCDController.setDescripcionAntecedente(nota.getNota().getDescripcionUsuario().substring(5));
                            }
                        });

                        expedirRCDController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                            String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                expedirRCDController.setDescripcionDeclarante(nota.getNota().getDescripcionUsuario().substring(6));
                            }
                        });
                    });            
            
            //Activa el panel según  declarante.
            if(expedirRCDController.getRcdNuevo().getTipoDeclarante() != null){
            expedirRCDController.setDenuncianteNatural(expedirRCDController.getRcdNuevo().getTipoDeclarante().toString().equals(TIPO_DECLARANTE_NATURAL));
            expedirRCDController.setDenuncianteJuridico(expedirRCDController.getRcdNuevo().getTipoDeclarante().toString().equals(TIPO_DECLARANTE_JURIDICO));    
            }
            //Activa o desactiva campos de testigos dependiendo del tipo de denunciante.
                ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null,
                        expedirRCDController.getRcdNuevo().getTipoDeclarante());
                expedirRCDController.mostrarNaturalJuridico(changeEvent);
                     
            //Usada para que no vuelva a diligenciar este método.
            cargarDatosFormulario = false;
            
                datosPreparados = true;
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * Se encarga de recuperar las notas almacenadas en base de datos,
     * siempre y cuando el usuario no cambie el documento antecedente
     * antes de llegar a la pestaña de notas.
    */
    private void recuperarNotasGrabadas() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(expedirRCDController.getRcdNuevo().getNotas()));

        if (!listaTemporal.isEmpty() && expedirRCDController.getListadoNotasDTO() == null) {
            //Se excluye nota de descripción documento antecedente.
            NotaParser.stringToNotas(expedirRCDController.getRcdNuevo().getNotas()).forEach(nota -> {
                expedirRCDController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });
            });

            //Se excluye nota de descripción declarante jurídico.
            NotaParser.stringToNotas(expedirRCDController.getRcdNuevo().getNotas()).forEach(nota -> {
                expedirRCDController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });
            });

            //Se realiza cargue de table de notas según tipo de documento antecedente.
            ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null,
                    expedirRCDController.getRcdNuevo().getDocAntecedente());
            expedirRCDController.docAntecedenteValueChange(changeEvent);

            if (expedirRCDController.getListadoNotasDTO() != null) {
                NotasDTO listaNotasMostrar = new NotasDTO();
                listaNotasMostrar.getListNotasDTO(listaTemporal);
                //Se asigna valor a las notas recuperadas a la tabla de notas.
                listaTemporal.forEach(nota -> {
                    expedirRCDController.getListadoNotasDTO().forEach(notaDTO -> {
                        if (nota.getCodNota().equals(notaDTO.getNota().getCodNota())) {
                            notaDTO.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                            notaDTO.setSeleccionado(true);
                        }
                    });
                });
                expedirRCDController.validarVistaLibroVarios();
            }
        }
 
        if (expedirRCDController.isActivaLibroVarios()) {
            for (int i = 0; i < expedirRCDController.getListadoNotasDTO().size(); i++) {
                if (expedirRCDController.getListadoNotasDTO().get(i).getNota().getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    expedirRCDController.getListadoNotasDTO().get(i).setHabilitadoCheck(true);
                }
            }
        }
    }
    
    /**
     * Método que actualiza la información en la base de datos
     */      
    private boolean actualizar(){
        boolean grabado = false;
        msgResultado = "";
        Rcd rcd = new Rcd();

        if (expedirRCDController.getRcdNuevo() == null) {
            msgResultado = ERROR_SIN_DATOS;
        }

        String tipoPerfil;
        tipoPerfil = Utilidades.getPerfil(usuarioSes, String.valueOf(item));
        
        if (tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            if (expedirRCDController.getRcdNuevo().getCodOficinaAutorizaRCD() == null) {
                msgResultado = ERROR_SIN_OFICINA_AUTORIZA;
            }
        }

        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc() != null && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadFallecido(expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido());
        }

        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc() != null && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadDenunciante(expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante());
        } else {
            expedirRCDController.getRcdNuevo().setClaseDocIdentidadDenunciante(null);
        }

        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc() != null && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadTestigo1(expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1());
        } else {
            expedirRCDController.getRcdNuevo().setClaseDocIdentidadTestigo1(null);
        }

        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc() != null && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
            rcd.setClaseDocIdentidadTestigo2(expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2());
        } else {
            expedirRCDController.getRcdNuevo().setClaseDocIdentidadTestigo2(null);
        }
        /**
         * Se obtiene la oficina.
         */
        if (expedirRCDController.getRcdNuevo().getCodOficinaRCD() != null && expedirRCDController.getRcdNuevo().getCodOficinaRCD().getTipoOficina() == null) {
            rcd.setCodOficinaRCD(expedirRCDController.getRcdNuevo().getCodOficinaRCD());
        }
        /**
         * Sexo
         */
        if (expedirRCDController.getRcdNuevo().getSexo() != null
                && expedirRCDController.getRcdNuevo().getSexo().getCodSexo() != null && !expedirRCDController.getRcdNuevo().getSexo().getCodSexo().toString().isEmpty()) {
            rcd.setSexo(expedirRCDController.getRcdNuevo().getSexo());
        } else {
            expedirRCDController.getRcdNuevo().setSexo(null);
        }
        /**
         * País
         */
        if (expedirRCDController.getRcdNuevo().getPaisDefuncion() != null
                && expedirRCDController.getRcdNuevo().getPaisDefuncion().getCodPais() != null && expedirRCDController.getRcdNuevo().getPaisDefuncion().getCodPais().intValue() > 0) {
            rcd.setPaisDefuncion(expedirRCDController.getRcdNuevo().getPaisDefuncion());
        } else {
            expedirRCDController.getRcdNuevo().setPaisDefuncion(null);
        }
        /**
         * Departamento
         */
        if (expedirRCDController.getRcdNuevo().getDeptoDefuncion() != null
                && expedirRCDController.getRcdNuevo().getDeptoDefuncion().getCodDepto() != null && expedirRCDController.getRcdNuevo().getDeptoDefuncion().getCodDepto().shortValue() > -1) {
            rcd.setDeptoDefuncion(expedirRCDController.getRcdNuevo().getDeptoDefuncion());
        } else {
            expedirRCDController.getRcdNuevo().setDeptoDefuncion(null);
        }
        /**
         * Municipio
         */
        if (expedirRCDController.getRcdNuevo().getMpioDefuncion() != null
                && expedirRCDController.getRcdNuevo().getMpioDefuncion().getCodMpio() != null && expedirRCDController.getRcdNuevo().getMpioDefuncion().getCodMpio().intValue() > 0) {
            rcd.setMpioDefuncion(expedirRCDController.getRcdNuevo().getMpioDefuncion());
        } else {
            expedirRCDController.getRcdNuevo().setMpioDefuncion(null);
        }
        /**
         * Corregimiento
         */
        if (expedirRCDController.getRcdNuevo().getCorregDefuncion() != null && expedirRCDController.getRcdNuevo().getCorregDefuncion().getIdCorreg().longValue() > 0) {
            rcd.setCorregDefuncion(expedirRCDController.getRcdNuevo().getCorregDefuncion());
        } else {
            expedirRCDController.getRcdNuevo().setCorregDefuncion(null);
        }
        /**
         * TipoDeclaranteJuridico
         */
        if (expedirRCDController.getRcdNuevo().getTipoDeclaranteJuridico() != null
                && expedirRCDController.getRcdNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null && !expedirRCDController.getRcdNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty()) {
            rcd.setTipoDeclaranteJuridico(expedirRCDController.getRcdNuevo().getTipoDeclaranteJuridico());
        } else {
            expedirRCDController.getRcdNuevo().setTipoDeclaranteJuridico(null);
        }
        /**
         * TipoDocAntecedente
         */
        if (expedirRCDController.getRcdNuevo().getDocAntecedente() != null
                && expedirRCDController.getRcdNuevo().getDocAntecedente().getCodTipoDocAntecedente() != null && !expedirRCDController.getRcdNuevo().getDocAntecedente().getCodTipoDocAntecedente().toString().isEmpty()) {
            rcd.setDocAntecedente(expedirRCDController.getRcdNuevo().getDocAntecedente());
        } else {
            expedirRCDController.getRcdNuevo().setDocAntecedente(null);
        }
        /**
         * Estado
         */
        if (expedirRCDController.getRcdNuevo().getEstadoProceso() != null
                && expedirRCDController.getRcdNuevo().getEstadoProceso().getCodEstados() != null && !expedirRCDController.getRcdNuevo().getEstadoProceso().getCodEstados().isEmpty()) {
            rcd.setEstadoProceso(expedirRCDController.getRcdNuevo().getEstadoProceso());
        } else {
            expedirRCDController.getRcdNuevo().setEstadoProceso(null);
        }
        /**
         * Inconsistencias en nombres. *
         */
        FormularioValidaciones validacion;

        expedirRCDController.getRcdNuevo().setInconsistenciaNombresInscrito(false);
        expedirRCDController.getRcdNuevo().setInconsistenciaSexo(false);
        expedirRCDController.getRcdNuevo().setInconsistenciaNombresDenunciante(false);
        expedirRCDController.getRcdNuevo().setInconsistenciaNombresTestigo1(false);
        expedirRCDController.getRcdNuevo().setInconsistenciaNombresTestigo2(false);

        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc() != null && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()
                && expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido() != null && !expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc());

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
                                objResultado = method.invoke(this, expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido());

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
                            objResultado = method.invoke(this, expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido());
                        }
                    }

                    if (objResultado != null) {
                        if (objResultado instanceof Ani && ((Ani) objResultado).getANINuip() != null) {
                            Ani ani = (Ani) objResultado;

                            if (!ani.getANIApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Fallecido())
                                    || (ani.getANIApellido2() != null && !ani.getANIApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Fallecido()))
                                    || !ani.getANINombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Fallecido())
                                    || (ani.getANINombre2() != null && !ani.getANINombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Fallecido()))
                                    || (ani.getPARId() != null && !ani.getPARId().toString().equals(expedirRCDController.getRcdNuevo().getParticulaFallecido()))) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresInscrito(true);
                            }

                            if (!ani.getANISexo().equals(expedirRCDController.getRcdNuevo().getSexo().getCodSexo())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircTI && ((SircTI) objResultado).getNumDocIdentidad() != null) {
                            SircTI sircTI = (SircTI) objResultado;

                            if (!sircTI.getApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Fallecido())
                                    || (sircTI.getApellido2() != null && !sircTI.getApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Fallecido()))
                                    || !sircTI.getNombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Fallecido())
                                    || (sircTI.getNombre2() != null && !sircTI.getNombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Fallecido()))) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircTI.getSexo().equals(expedirRCDController.getRcdNuevo().getSexo().getCodSexo())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                            SircRCNNuip sircRCNNuip = (SircRCNNuip) objResultado;

                            if (!sircRCNNuip.getApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Fallecido())
                                    || !sircRCNNuip.getApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Fallecido())
                                    || !sircRCNNuip.getNombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Fallecido())
                                    || !sircRCNNuip.getNombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Fallecido())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNuip.getSexo().equals(expedirRCDController.getRcdNuevo().getSexo().getCodSexo())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                            SircRCNNip sircRCNNip = (SircRCNNip) objResultado;

                            if (!sircRCNNip.getApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Fallecido())
                                    || !sircRCNNip.getApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Fallecido())
                                    || !sircRCNNip.getNombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Fallecido())
                                    || !sircRCNNip.getNombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Fallecido())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNip.getSexo().equals(expedirRCDController.getRcdNuevo().getSexo().getCodSexo())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaSexo(true);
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
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null && expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc() != null
                && !expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 2 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, expedirRCDController.getRcdNuevo().getNumDocIdentidadDenunciante());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;
                        
                        if (ani.getANINuip() != null) {
                            if (ani.getANINombre2() == null) {
                                ani.setANINombre2("");
                            }
                            if (ani.getANIApellido2() == null) {
                                ani.setANIApellido2("");
                            }
                            if (!ani.getANIApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Denunciante())
                                    || !ani.getANIApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Denunciante())
                                    || !ani.getANINombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Denunciante())
                                    || !ani.getANINombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Denunciante())
                                    || !ani.getPARId().toString().equals(expedirRCDController.getRcdNuevo().getParticulaDenunciante())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresDenunciante(true);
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
        if (expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1() != null && !expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1().isEmpty()
                && expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2() != null && !expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            //Testigo 1
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 3 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Testigo1())
                                    || !ani.getANIApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Testigo1())
                                    || !ani.getANINombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Testigo1())
                                    || !ani.getANINombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Testigo1())
                                    || !ani.getPARId().toString().equals(expedirRCDController.getRcdNuevo().getParticulaTestigo1())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresTestigo1(true);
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

            //Testigo 2
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 4 con reflection.", usuarioSes.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(expedirRCDController.getRcdNuevo().getApellido1Testigo2())
                                    || !ani.getANIApellido2().trim().equals(expedirRCDController.getRcdNuevo().getApellido2Testigo2())
                                    || !ani.getANINombre1().trim().equals(expedirRCDController.getRcdNuevo().getNombre1Testigo2())
                                    || !ani.getANINombre2().trim().equals(expedirRCDController.getRcdNuevo().getNombre2Testigo2())
                                    || !ani.getPARId().toString().equals(expedirRCDController.getRcdNuevo().getParticulaTestigo2())) {
                                expedirRCDController.getRcdNuevo().setInconsistenciaNombresTestigo2(true);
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
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadFallecido(n.completarNumDoc(expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().trim(), expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido()));
        }
        // Denunciante
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadDenunciante(n.completarNumDoc(expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().trim(), expedirRCDController.getRcdNuevo().getNumDocIdentidadDenunciante()));
        }
        // Testigos
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadTestigo1(n.completarNumDoc(expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().trim(), expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1()));
        }
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadTestigo2(n.completarNumDoc(expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().trim(), expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2()));
        }

        boolean error = false;
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inicia.", usuarioSes.getLogin());
        // Grabación
        try {
            expedirRCDController.getRcdNuevo().setFechaYHoraGrabacion(new Date());

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            grabado = jpaRcd.edit(expedirRCDController.getRcdNuevo(), expedirRCDController.getRcdNuevo().getIdRCD());

            if (!grabado) {
                msgResultado = jpaRcd.getMsgString();
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "rercd.grabacion.ok", FacesMessage.SEVERITY_INFO);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza.", usuarioSes.getLogin());
        // Inscrito
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadFallecido(new BigInteger(expedirRCDController.getRcdNuevo().getNumDocIdentidadFallecido()).toString());
        }
        // Denunciante
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadDenunciante(new BigInteger(expedirRCDController.getRcdNuevo().getNumDocIdentidadDenunciante()).toString());
        }
        // Testigos
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadTestigo1(new BigInteger(expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo1()).toString());
        }
        if (expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2() != null
                && expedirRCDController.getRcdNuevo().getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            expedirRCDController.getRcdNuevo().setNumDocIdentidadTestigo2(new BigInteger(expedirRCDController.getRcdNuevo().getNumDocIdentidadTestigo2()).toString());
        }

//        return !error ? expedirRCDController.getRcdNuevo() : null;
          return grabado;
    }

    /**
     * Se encarga de recuperar la información del libro de varios. 
     */
    private void recuperarLibroVarios(){
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios =  daolibroVarios.findQuery("LibroVarios.findByIdRcx", 
                new String[] {"idRcx"}, expedirRCDController.getRcdNuevo().getIdRCD());
        if(listaLibroVarios.isEmpty() ){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() == 1){
            libroVariosEdicion = listaLibroVarios.get(0);
            expedirRCDController.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            expedirRCDController.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            expedirRCDController.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg()!=null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            expedirRCDController.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() !=null ? listaLibroVarios.get(0).getNumDocReg() : null);
            expedirRCDController.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg()!=null ? listaLibroVarios.get(0).getFecDocReg() : null);
            expedirRCDController.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() !=null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            expedirRCDController.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            expedirRCDController.getLibroVariosDTO().setInfoObservaciones(
                    listaLibroVarios.get(0).getObservaciones() != null ? listaLibroVarios.get(0).getObservaciones() : null);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() > 2){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.grabados", FacesMessage.SEVERITY_INFO, listaLibroVarios.size());
        }
    }

    /**
     * Método para validar la edición del libro de varios.
     */
    private void confirmacionLibroVariosEdicion(){
        //Edición de libro de varios
        Boolean libroActualizado = false;
        Boolean registroActualizado = false;

        String fecha = Optional.ofNullable(expedirRCDController.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        expedirRCDController.getLibroVariosDTO().setErroresValidacion(
                expedirRCDController.getLibroVariosService().validarDocumentoRegistrado(
                        expedirRCDController.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        expedirRCDController.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        expedirRCDController.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (expedirRCDController.isActivaLibroVarios() && !expedirRCDController.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(expedirRCDController.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = expedirRCDController.getLibroVariosService().actualizarRcd(expedirRCDController.getLibroVariosDTO());
                if (registroActualizado) {
                    expedirRCDController.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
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
    private boolean actualizarLibroVarios(final LibroVariosDTO libroVariosDTO){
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
     * Método para truncar el texto del campo textArea con longitud de 500 caracteres
     * @param texto texto a modificar
     * @return texto modificado
     */
    private String truncarTexto(String texto){
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }    

    /** 
     * @return expedirRCDController.
     */
    public ExpedirRCDController getExpedirRCDController() {
        return expedirRCDController;
    }

    /**
     * @param expedirRCDController.
     */
    public void setExpedirRCDController(ExpedirRCDController expedirRCDController) {
        this.expedirRCDController = expedirRCDController;
    }

}
