package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.sirc.RcmJpaFacade;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import co.gov.rnec.srcw.web.ExpedirRCMController;
import java.io.Serializable;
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
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;

/**
 * Clase control usada para realizar la edición de expedir RCM.
 * 
 * <p>
 *  Clase controladora para gestionar el flujo de trabajo 
 *  relacionado con la edición de registro civil de matrimonio en estado grabado.
 * </p>
 * <p>Creado por la HU-86</p>
 * @author Carlos Tafur - 2023/12/12.
 */
@ViewScoped
@ManagedBean
public class EdicionBeanExpedirRCM extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1002L;

    private static final Logger LOG = Logger.getLogger(EdicionBeanExpedirRCM.class.getName());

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
     * Identificador de estado grabado.
     */
    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    
    /**
     * ID del libro varios en la tabla SIRCANI.notas. NOTA_LIBRO_VARIOS = 232
     */    
    private final static int LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));

    /**
     * Dao de RCM.
     */
    private JpaGenericController<Rcm> daoRcm;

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
    private String itemString;

    /**
     * Permitirá controlar la habilitación de cargue de datos.
     */
    private boolean cargarDatosFormulario;

    /**
     * Almacena valor clase documento del contrayente encontrado.
     */
    private ClaseDoc claseDocContrayente;

    /**
     * Almacena valor clase documento de la contrayente encontrado.
     */
    private ClaseDoc claseDocDeLaContrayente;

    /**
     * Almacena valor número documento del contrayente encontrado.
     */
    private String numDocContrayente;

    /**
     * Almacena valor número documento de la contrayente encontrado.
     */
    private String numDocDeLaContrayente;
    
    /**
     * Objeto de libro de varios para edicion.
     */
    private LibroVarios libroVariosEdicion;

    /**
     * Bean permite acceder a funcionalidades necesarias para la edicion.
     */
    @ManagedProperty("#{expedirRCMController}")
    private ExpedirRCMController expedirRCMController;

    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición.
     */
    @PostConstruct
    private void buildCtrl() {

        //incializacion de DAO
        daoRcm = new JpaGenericController<>(Rcm.class);
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);

        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        Locale locale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
        formatter = new MessageFormat("", locale);

        oficina = (Oficina) this.getFromSession("oficina");
        usuario = (SgrUsuario) super.getFromSession("usuario");
        modulo = (String) super.getRequestParameterMap().get("modulo");
        itemString = (String) super.getRequestParameterMap().get("item");
        //HU-86 Comienzo
        expedirRCMController.setMostrarConfirmacionImprimirBorradorEdicion(false);
        expedirRCMController.setMostrarConfirmacionImprimirBorrador(false);
        expedirRCMController.setBloquearNombresContrayente(false);
        expedirRCMController.setBloquearNombresLaContrayente(false);
        expedirRCMController.setBloquearApellidoLaContrayente(false);
        expedirRCMController.setBloquearApellidoContrayente(false);
    }   //HU-86 Fin

    /**
     * Se encarga de recuperar los datos almacenados en la sección para el
     * formulario de edicion.
     */
    public void recuperarDatos() {
        //Se recupera datos para formulario de edicion.
        Rcm rcmEdisionSeriales = (Rcm) super.getFromSession("EdicionSerialRC");
        if (rcmEdisionSeriales != null) {
            expedirRCMController.setRcmNuevo(rcmEdisionSeriales);
            setClaseDocContrayente(rcmEdisionSeriales.getClaseDocContrayente());
            setNumDocContrayente(rcmEdisionSeriales.getNumDocContrayente());
            setClaseDocDeLaContrayente(rcmEdisionSeriales.getClaseDocDeLaContrayente());
            setNumDocDeLaContrayente(rcmEdisionSeriales.getNumDocDeLaContrayente());

            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("EdicionSerialRC");
            //Habilita los campos para que no sean de solo lectura.
            expedirRCMController.setNumDocContrayenteEditable(false);
            expedirRCMController.setNumDocLaContrayenteEditable(false);
            expedirRCMController.setEstaEdicionSeriales(true);
            //Usada para recuperar datos en solo una ocasión.
            cargarDatosFormulario = true;
        }
    }

    /**
     * Se encarga de realizar validaciones según la pestaña actual y
     * procesos que deberá ejecutar en cada una y realizar su actualización.
     * @param event recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        expedirRCMController.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("oficinaRegistro")) {
            expedirRCMController.setNumeroActual(1);
        } else if (pestaniaProxima.equals("datosContrayentes")) {
            expedirRCMController.setNumeroActual(2);
        } else if (pestaniaProxima.equals("datosMatrimonio")) {
            expedirRCMController.setNumeroActual(3);
        } else if (pestaniaProxima.equals("datosDeclarante")) {
            expedirRCMController.setNumeroActual(4);
        } else if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
            expedirRCMController.setNumeroActual(5);
        } else if (pestaniaProxima.equals("hijosLegitimados")) {
            expedirRCMController.setNumeroActual(6);
        } else if (pestaniaProxima.equals("notas")) {
            expedirRCMController.setNumeroActual(7);
        } else if (pestaniaProxima.equals("borrador")) {
            expedirRCMController.setNumeroActual(8);
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ExpedirRCM - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "oficinaRegistro":
                if (cargarDatosFormulario) {
                    prepararDatos();//Nuevo edicion Seriales
                }
                break;
            case "datosContrayentes":
                if ("datosMatrimonio".equals(pestaniaProxima) && !expedirRCMController.getContinuarPestanaDatosMatrimonio()) {
                    expedirRCMController.setRequeridosCamposLaContrayente(false);
                    expedirRCMController.setRequeridosCamposContrayente(false);
                    if (!expedirRCMController.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc().equals(expedirRCMController.getTIPO_DOCUMENTO_SIN_INFORMACION())) {
                        if ((expedirRCMController.getRcmNuevo().getPrimerApellidoDeLaContrayente() == null || expedirRCMController.getRcmNuevo().getSegundoApellidoDeLaContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getPrimerNombreDeLaContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerNombreDeLaContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getNumDocDeLaContrayente() == null || expedirRCMController.getRcmNuevo().getNumDocDeLaContrayente().isEmpty())) {
                            expedirRCMController.setRequeridosCamposNumLaContrayente(true);
                            expedirRCMController.setRequeridosCamposLaContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosLaContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            expedirRCMController.setNumeroActual(2);
                        }
                    }else{
                        if ((expedirRCMController.getRcmNuevo().getPrimerApellidoDeLaContrayente() == null || expedirRCMController.getRcmNuevo().getSegundoApellidoDeLaContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getPrimerNombreDeLaContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerNombreDeLaContrayente().isEmpty())) {
                            expedirRCMController.setRequeridosCamposNumLaContrayente(false);
                            expedirRCMController.setRequeridosCamposLaContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosLaContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            expedirRCMController.setNumeroActual(2);
                        }
                    }
                    if (!expedirRCMController.getRcmNuevo().getClaseDocContrayente().getClaseDoc().equals(expedirRCMController.getTIPO_DOCUMENTO_SIN_INFORMACION())) {
                        if ((expedirRCMController.getRcmNuevo().getPrimerApellidoContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerApellidoContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getPrimerNombreContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerNombreContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getNumDocContrayente() == null || expedirRCMController.getRcmNuevo().getNumDocContrayente().isEmpty())) {
                            expedirRCMController.setRequeridosCamposNumContrayente(true);
                            expedirRCMController.setRequeridosCamposContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            expedirRCMController.setNumeroActual(2);
                        }
                    } else {
                        if ((expedirRCMController.getRcmNuevo().getPrimerApellidoContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerApellidoContrayente().isEmpty())
                                || (expedirRCMController.getRcmNuevo().getPrimerNombreContrayente() == null || expedirRCMController.getRcmNuevo().getPrimerNombreContrayente().isEmpty())) {
                            expedirRCMController.setRequeridosCamposNumContrayente(false);
                            expedirRCMController.setRequeridosCamposContrayente(true);
                            RequestContext.getCurrentInstance().update("mainForm:datosContrayentePanelGrid");
                            pestaniaProxima = pestaniaActual;
                            expedirRCMController.setNumeroActual(2);
                        }
                    }
                    expedirRCMController.setNotaDivorcioContrayente(null);
                    expedirRCMController.setNotaDivorcioLaContrayente(null);
                    if (!expedirRCMController.validation()) {
                        pestaniaProxima = pestaniaActual;
                        expedirRCMController.setNumeroActual(2);
                    }
                }
                if(!expedirRCMController.verificarFechaNaContrayente()){
                    pestaniaProxima = pestaniaActual;
                        expedirRCMController.setNumeroActual(2);
                }
                if(!expedirRCMController.verificarFechaNaLaContrayente()){
                    pestaniaProxima = pestaniaActual;
                        expedirRCMController.setNumeroActual(2);
                }
                break;
            case "datosMatrimonio":
                if (pestaniaProxima.equals("datosDeclarante")) {
                    if (!expedirRCMController.validacionFechaCelebración()) {
                        pestaniaProxima = pestaniaActual;
                        expedirRCMController.setNumeroActual(3);
                    }
                }
                break;
            case "datosDeclarante":
                if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
                    if (expedirRCMController.getRcmNuevo().getTipoDeclarante() != null) {
                        expedirRCMController.setRequeridosCamposDenunciante(false);
                        if (expedirRCMController.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                            if ((expedirRCMController.getRcmNuevo().getPrimerApellidoDenunciante() == null || expedirRCMController.getRcmNuevo().getPrimerApellidoDenunciante().isEmpty())
                                    || (expedirRCMController.getRcmNuevo().getPrimerNombreDenunciante() == null || expedirRCMController.getRcmNuevo().getPrimerNombreDenunciante().isEmpty())
                                    || (expedirRCMController.getRcmNuevo().getNumDocDeclarante() == null || expedirRCMController.getRcmNuevo().getNumDocDeclarante().isEmpty())) {
                                expedirRCMController.validateElDenunciante();
                                expedirRCMController.setRequeridosCamposDenunciante(true);
                                RequestContext.getCurrentInstance().update("mainForm:datosDeclaranteNatural");
                                pestaniaProxima = pestaniaActual;
                                expedirRCMController.setNumeroActual(4);
                            }
                        } else {
                            expedirRCMController.setRequeridosCamposDenunciante(false);
                            RequestContext.getCurrentInstance().update("mainForm:datosDeclaranteNatural");
                        }
                    }
                }
                break;
            case "capitulacionesMatrimoniales":
                if (pestaniaProxima.equals("hijosLegitimados") && expedirRCMController.getRcmNuevo().getEntidadCapitulaciones() == null
                        && ((expedirRCMController.getRcmNuevo().getNumEscritura() != null && !expedirRCMController.getRcmNuevo().getNumEscritura().trim().isEmpty())
                        || (expedirRCMController.getRcmNuevo().getNumNotaria() != null && !this.expedirRCMController.getRcmNuevo().getNumNotaria().trim().isEmpty())
                        || expedirRCMController.getRcmNuevo().getFechaOtorgamientoEscritura() != null)) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                            "expedir.rcm.error.capitulacion", FacesMessage.SEVERITY_FATAL);
                    pestaniaProxima = pestaniaActual;
                }
                break;
            case "hijosLegitimados":
                recuperarNotasGrabadas();//Nuevo edicion Seriales
                break;
            case "notas":
                if (pestaniaProxima.equals("borrador")) {
                    expedirRCMController.validarNotasBorrador();
                    expedirRCMController.continuar();
                }
                
                if (!expedirRCMController.validarContinuarGrabacion()) {
                    expedirRCMController.setNumeroActual(7);
                    if (pestaniaProxima.equals("borrador")) {
                        pestaniaProxima = pestaniaActual;
                    }
                }                 

                if ("hijosLegitimados".equals(pestaniaProxima)) {
                    expedirRCMController.setNumeroActual(6);
                    expedirRCMController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCMController.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima)) {
                    expedirRCMController.setNumeroActual(8);
                    expedirRCMController.setTextoBotonSiguiente(mensajes.getString("label.boton.continuar.grabar"));
                    expedirRCMController.setTeclaAccesoBotonSiguiente("G");
                }
                break;
            case "borrador":
                if (!"notas".equals(pestaniaProxima)) {
                    expedirRCMController.validarNotasBorrador();
                    expedirRCMController.continuar();
                }

                //Dependiendo de la cantidad de notas va permitir continuar
                if (expedirRCMController.validarContinuarGrabacion()) {
                    if (expedirRCMController.getContiuarGrabar()) {
                        actualizar();//Nuevo edicion Seriales
                    }

                    //mantenga en pestaña de borrador para mostrar mensajes de confirmación grabacion
                    if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && expedirRCMController.getMostrarDialogosGrabacion()) {
                        expedirRCMController.setMostrarDialogosGrabacion(false);
                        pestaniaProxima = pestaniaActual;
                        RequestContext context = RequestContext.getCurrentInstance();
                        context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                    }

                    if ("imprimirBorrador".equals(pestaniaProxima)) {
                        expedirRCMController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                        expedirRCMController.setNumeroActual(9);
                    }
                } else {
                    expedirRCMController.setNumeroActual(8);
                    pestaniaProxima = pestaniaActual;
                }
                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    expedirRCMController.setNumeroActual(7);
                }

                if (!"borrador".equals(pestaniaProxima)) {
                    expedirRCMController.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    expedirRCMController.setTeclaAccesoBotonSiguiente("S");
                }
                break;
            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    expedirRCMController.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    expedirRCMController.setNumeroActual(expedirRCMController.getActivaLibroVarios() ? 10 : 9);
                    expedirRCMController.actualizarRegistro(daoEstados.find(ESTADO_GRABADO));
                    if (expedirRCMController.getLibroVariosDTO().getLibroVarios() != null &&
                         expedirRCMController.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    }else {
                        //Crea el libro de varios
                        expedirRCMController.confirmacionImpresion();
                    }
                }
                break;
            case "imprimirBorrador":
                if (expedirRCMController.getImpresionExitosa() == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;
        }

        if (pestaniaProxima.equals("libroVarios")) {
            expedirRCMController.setNumeroActual(9);
            Rcm registroActualizado = daoRcm.find(expedirRCMController.getRcmNuevo().getIdRCM());
            expedirRCMController.configurarDatosLibroVarios(registroActualizado, expedirRCMController.getLibroVariosDTO());
            recuperarLibroVarios();//Nuevo edicion Seriales

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:dlgConfirmacionBorrador"));
        }

        if ("oficinaRegistro".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        expedirRCMController.setPestania(pestaniaProxima);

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
     * Se encarga de alistar la informacion del formulario para edicion.
     */
    private void prepararDatos() {
        try {
            //Alista los campos de departamento y municipio del lugar de matrimonio.
            if (expedirRCMController.getRcmNuevo().getPaisCelebracion() != null
                    && !Utilidades.isEmptyOrNullable(expedirRCMController.getRcmNuevo().getPaisCelebracion().getDescripcion())) {
                if (expedirRCMController.getRcmNuevo().getPaisCelebracion().getTieneDpto()) {
                    expedirRCMController.setDepartamentoList(expedirRCMController.getDepartamentoFacade().findEntity("Depto.findByColombia", null));
                } else {
                    expedirRCMController.setDepartamentoList(expedirRCMController.getDepartamentoFacade().findEntity("Depto.findByExterior", null));
                }
                if (expedirRCMController.getRcmNuevo().getDeptoCelebracion() != null) {
                    Map<String, Object> tipoDocumentosParam = new HashMap<>();
                    tipoDocumentosParam.put("pais", expedirRCMController.getRcmNuevo().getPaisCelebracion());
                    tipoDocumentosParam.put("depto", expedirRCMController.getRcmNuevo().getDeptoCelebracion());
                    expedirRCMController.setMunicipioList(expedirRCMController.getMunicipioFacade().findEntity("Mpio.findByPaisDepto", tipoDocumentosParam));
                }
            }

            //Alista el campo nombre de la entidad del matrimonio.
            if (!Utilidades.isEmptyOrNullable(expedirRCMController.getRcmNuevo().getEntidadQueAcredita())) {
                expedirRCMController.loadOficinasMatrimonio(expedirRCMController.getRcmNuevo().getClaseEntidadQueAcreditaMatrimonio());
                expedirRCMController.getOficinasMatrimonioList().forEach(oficinaBuscar -> {
                    if (oficinaBuscar.getCodOficina().equals(expedirRCMController.getRcmNuevo().getEntidadQueAcredita())) {
                        expedirRCMController.setEntidadAcredita(oficinaBuscar);
                    }
                });
            }

            NotaParser.stringToNotas(expedirRCMController.getRcmNuevo().getNotas())
                    .forEach(nota -> {
                        //Alista el campo de descripción de documento antecedente.
                        expedirRCMController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                            String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                            if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                                expedirRCMController.setDescripcionAntecedente(nota.getDescripcionUsuario().substring(5));
                            }
                        });

                        //Alista el campos de descripción declarante jurídico. 
                        expedirRCMController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                            String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                            if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                                expedirRCMController.setDescripcionDeclarante(nota.getDescripcionUsuario().substring(6));
                            }
                        });
                    });

            //Activa el panel según  declarante.
            expedirRCMController.setDeclaranteNatural(expedirRCMController.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL));
            expedirRCMController.setDeclaranteJuridico(expedirRCMController.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO));

            //Se utiliza para completar campo faltante y activar campos de solo lectura en la vista.
            ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null, expedirRCMController.getRcmNuevo().getEntidadCapitulaciones());
            expedirRCMController.entidadCapitulacionValueChange(changeEvent);

            //Usada para que no vuelva a diligenciar este método.
            cargarDatosFormulario = false;

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     */
    private void recuperarNotasGrabadas() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(expedirRCMController.getRcmNuevo().getNotas()));

        if (!listaTemporal.isEmpty() && expedirRCMController.getListadoNotasDTO() == null) {

            NotaParser.stringToNotas(expedirRCMController.getRcmNuevo().getNotas()).forEach(nota -> {
                //Se excluye nota de descripción documento antecedente.
                expedirRCMController.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                expedirRCMController.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });
            });

            //Se realiza cargue de table de notas según tipo de documento antecedente.
            ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null,
                    expedirRCMController.getRcmNuevo().getTipoDocAntecedente());
            expedirRCMController.docAntecedenteValueChange(changeEvent);

            if (expedirRCMController.getListadoNotasDTO() != null) {
                NotasDTO listaNotasMostrar = new NotasDTO();
                listaNotasMostrar.getListNotasDTO(listaTemporal);
                //Se asigna valor a las notas recuperadas a la tabla de notas.
                listaTemporal.forEach(nota -> {
                    expedirRCMController.getListadoNotasDTO().forEach(notaDTO -> {
                        if (nota.getCodNota().equals(notaDTO.getNota().getCodNota())) {
                            notaDTO.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                            notaDTO.setSeleccionado(true);
                        }
                    });
                });
                expedirRCMController.validarVistaLibroVarios();
            }
        }
        if (expedirRCMController.getActivaLibroVarios()) {
            for (int i = 0; i < expedirRCMController.getListadoNotasDTO().size(); i++) {
                if (expedirRCMController.getListadoNotasDTO().get(i).getNota().getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    expedirRCMController.getListadoNotasDTO().get(i).setHabilitadoCheck(true);
                }
            }
        }
    }
    
    /**
     * Se encarga de recuperar la información del libro de varios. 
     */
    private void recuperarLibroVarios(){
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios =  daolibroVarios.findQuery("LibroVarios.findByIdRcx", 
                new String[] {"idRcx"}, expedirRCMController.getRcmNuevo().getIdRCM());
        if(listaLibroVarios.isEmpty() ){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() == 1){
            libroVariosEdicion = listaLibroVarios.get(0);
            expedirRCMController.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            expedirRCMController.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            expedirRCMController.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg()!=null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            expedirRCMController.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() !=null ? listaLibroVarios.get(0).getNumDocReg() : null);
            expedirRCMController.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg()!=null ? listaLibroVarios.get(0).getFecDocReg() : null);
            expedirRCMController.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() !=null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            expedirRCMController.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            expedirRCMController.getLibroVariosDTO().setInfoObservaciones(
                    listaLibroVarios.get(0).getObservaciones() != null ? listaLibroVarios.get(0).getObservaciones() : null);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() > 2){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.grabados", FacesMessage.SEVERITY_INFO, listaLibroVarios.size());
        }
    }
    
    /**
     * Método para validar la edicion del libro de varios.
     */
    private void confirmacionLibroVariosEdicion(){
        //Edicion de libro de varios
        Boolean libroActualizado = false;
        Boolean registroActualizado = false;

        String fecha = Optional.ofNullable(expedirRCMController.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        expedirRCMController.getLibroVariosDTO().setErroresValidacion(
                expedirRCMController.getLibroVariosService().validarDocumentoRegistrado(
                        expedirRCMController.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        expedirRCMController.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        expedirRCMController.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (expedirRCMController.getActivaLibroVarios() && !expedirRCMController.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(expedirRCMController.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = expedirRCMController.getLibroVariosService().actualizarRcm(expedirRCMController.getLibroVariosDTO());
                if (registroActualizado) {
                    expedirRCMController.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
                }
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL);
            }
        }

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:libroVarios_procesoFinalizado"));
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
            libroVariosEdicion.setClaseDocDeclarante(libroVariosDTO.getRegistroRcm().getClaseDocDeclarante());
            libroVariosEdicion.setNumDocDeclarante(libroVariosDTO.getRegistroRcm().getNumDocDeclarante());
            libroVariosEdicion.setNombre1Declarante(libroVariosDTO.getRegistroRcm().getPrimerNombreDenunciante());
            libroVariosEdicion.setNombre2Declarante(libroVariosDTO.getRegistroRcm().getSegundoNombreDenunciante());
            libroVariosEdicion.setApellido1Declarante(libroVariosDTO.getRegistroRcm().getPrimerApellidoDenunciante());
            libroVariosEdicion.setApellido2Declarante(libroVariosDTO.getRegistroRcm().getSegundoApellidoDenunciante());
            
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
     * Se encarga de actualizar los datos del formulario en base de datos.
     * @return boolean estado de la actualización.
     */
    private boolean actualizar() {
        LOG.log(Level.INFO, "Edicion de seriales - Actualizacion ExpedirRCM - {0} - Grabacion - Inicia.", super.getUserLogin());
        boolean actualizacionExitosa = false;
        try {
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;

            LOG.log(Level.INFO, "Edicion de seriales - ExpedirRCM - {0} - Grabacion - Validaciones - Inicia.", super.getUserLogin());
            ok = expedirRCMController.validateAllChild() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "Edicion de seriales - ExpedirRCM - {0} - Grabacion - Validaciones - 3.", super.getUserLogin());
            ok = expedirRCMController.validateFechaCapitulaciones() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "Edicion de seriales - ExpedirRCM - {0} - Grabacion - Validaciones - 4.", super.getUserLogin());
            ok = expedirRCMController.validateFechaCelebracion() && ok ? Boolean.TRUE : Boolean.FALSE;
            LOG.log(Level.INFO, "Edicion de seriales - ExpedirRCM - {0} - Grabacion - Validaciones - Finaliza.", super.getUserLogin());

            if (!ok) {
                return actualizacionExitosa;
            }

            //validar si la declarante es denunciante
            if (expedirRCMController.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                if (expedirRCMController.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc()
                        .equals(expedirRCMController.getRcmNuevo().getClaseDocDeclarante().getClaseDoc())
                        && expedirRCMController.getRcmNuevo().getNumDocDeLaContrayente()
                                .equals(expedirRCMController.getRcmNuevo().getNumDocDeclarante())) {
                    expedirRCMController.getRcmNuevo().setSegundoApellidoDenunciante(expedirRCMController.getRcmNuevo().getSegundoApellidoDeLaContrayente());
                }
            }

            expedirRCMController.getRcmNuevo().setCodOficinaRCM(oficina);

            Map<String, Object> map = new HashMap<>();
            expedirRCMController.getRcmNuevo().setTipoEventoRCx(daoTipoEventoRcx.find(TIPO_EVENTO_INSCRIPCION));
            expedirRCMController.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            expedirRCMController.getRcmNuevo().setEstadoProceso(daoEstados.find(ESTADO_GRABADO));
            expedirRCMController.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            if (!expedirRCMController.getDescripcionAntecedente().equals("")) {
                if (expedirRCMController.getNotasNuevasList() == null) {
                    expedirRCMController.setNotasNuevasList(new ArrayList<>());
                }
                Notas newNota = new Notas();
                newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                newNota.setCodNota(Integer.parseInt(CODIGO_OTRO_COMENTARIO));
                newNota.setDescripcionUsuario(expedirRCMController.getRcmNuevo().getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + expedirRCMController.getDescripcionAntecedente());
                newNota.setTieneFirma(true);
                expedirRCMController.getNotasNuevasList().add(newNota);
            }

            if (expedirRCMController.getDescripcionDeclarante() != null) {
                if (!expedirRCMController.getDescripcionDeclarante().equals("")
                        && expedirRCMController.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO)) {
                    if (expedirRCMController.getNotasNuevasList() == null) {
                        expedirRCMController.setNotasNuevasList(new ArrayList<>());
                    }
                    Notas newNota = new Notas();
                    newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                    newNota.setCodNota(Integer.parseInt(CODIGO_OTRO_COMENTARIO));
                    newNota.setDescripcionUsuario(expedirRCMController.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + expedirRCMController.getDescripcionDeclarante());
                    newNota.setTieneFirma(true);
                    expedirRCMController.getNotasNuevasList().add(newNota);
                }
            }
            if (expedirRCMController.getNotasNuevasList() != null) {
                ArrayList<Notas> notasAEliminar = new ArrayList<>();
                for (Notas n : expedirRCMController.getNotasNuevasList()) {
                    n.setFechaDeRegistro(null);
                    if (n.getDescripcionUsuario() == null
                            || n.getDescripcionUsuario().isEmpty()) {
                        notasAEliminar.add(n);
                    }
                }
                expedirRCMController.getNotasNuevasList().removeAll(notasAEliminar);
            }

            expedirRCMController.getRcmNuevo().setNotas(NotaParser.notaToString(expedirRCMController.getNotasNuevasList()));
            expedirRCMController.getRcmNuevo().setNotasIRG(NotaParser.notaToStringIRG(expedirRCMController.getNotasNuevasList()));
            expedirRCMController.getRcmNuevo().setFechaInscripcion(new Date());
            expedirRCMController.getRcmNuevo().setIpUsuario(super.getIpClient());
            expedirRCMController.getRcmNuevo().setFechaInscripcion(super.getToday());
            expedirRCMController.getRcmNuevo().setInconsistenciaNombresDenunciante(Boolean.FALSE);
            expedirRCMController.getRcmNuevo().setIncosistenciaNombresElContrayente(Boolean.FALSE);
            expedirRCMController.getRcmNuevo().setIncosistenciaNombresLaContrayente(Boolean.FALSE);
            rcmJpaFacade.edit(expedirRCMController.getRcmNuevo());

            if (!expedirRCMController.iniciarLibroVarios(expedirRCMController.getRcmNuevo())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                        "grabadoSatisfactorioExpedicion", FacesMessage.SEVERITY_INFO);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }

        LOG.log(Level.INFO, "Edicion de seriales - Actualizacion ExpedirRCM - {0} - Grabacion - Fin.", super.getUserLogin());
        return actualizacionExitosa;
    }

    /**
     * @return expedirRCMController Bean encargado de expedir RCM.
     */
    public ExpedirRCMController getExpedirRCMController() {
        return expedirRCMController;
    }

    /**
     * @param expedirRCMController Bean encargado de expedir RCM.
     */
    public void setExpedirRCMController(ExpedirRCMController expedirRCMController) {
        this.expedirRCMController = expedirRCMController;
    }

    /**
     * @return claseDocContrayente.
     */
    public ClaseDoc getClaseDocContrayente() {
        return claseDocContrayente;
    }

    /**
     * @param claseDocContrayente.
     */
    public void setClaseDocContrayente(ClaseDoc claseDocContrayente) {
        this.claseDocContrayente = claseDocContrayente;
    }

    /**
     * @return claseDocDeLaContrayente.
     */
    public ClaseDoc getClaseDocDeLaContrayente() {
        return claseDocDeLaContrayente;
    }

    /**
     * @param claseDocDeLaContrayente. 
     */
    public void setClaseDocDeLaContrayente(ClaseDoc claseDocDeLaContrayente) {
        this.claseDocDeLaContrayente = claseDocDeLaContrayente;
    }

    /**
     * @return numDocContrayente.
     */
    public String getNumDocContrayente() {
        return numDocContrayente;
    }

    /**
     * @param numDocContrayente.
     */
    public void setNumDocContrayente(String numDocContrayente) {
        this.numDocContrayente = numDocContrayente;
    }

    /**
     * @return numDocDeLaContrayente.
     */
    public String getNumDocDeLaContrayente() {
        return numDocDeLaContrayente;
    }

    /**
     * @param numDocDeLaContrayente.
     */
    public void setNumDocDeLaContrayente(String numDocDeLaContrayente) {
        this.numDocDeLaContrayente = numDocDeLaContrayente;
    }
}
