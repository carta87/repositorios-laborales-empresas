package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.sirc.RcmJpaFacade;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_ANOMALO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.RcmParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import co.gov.rnec.srcw.web.ReemplazoSerialRCMCtrl;
import java.io.Serializable;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
 * Clase control usada para realizar la edición de Reemplazo RCM.
 * <p>
 * Diseñado para manejar la lógica de negocio asociada con la edición de
 * registros de Reemplazo RCM, en un contexto de gestión de registros
 * civiles.</p>
 * <p>
 * Creado para la HU-86 </p>
 *
 * @author Carlos Tafur - Nitolo - 2023/12/12
 */
@ViewScoped
@ManagedBean
public class EdicionBeanReemplazoRCM extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(EdicionBeanReemplazoRCM.class.getName());
    
    /**
     * Serial
     */
    private static final long serialVersionUID = 11000020L;

    /**
     * Identificador del tipo de evento para reemplazo serial.
     */
    private static final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");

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
     * Longitud de los seriales el sistema SIRC.
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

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
     * Objeto ayudante para dar formato a las fechas así "dd/MM/yyyy".
     */
    private SimpleDateFormat simpleDateFormat;

    /**
     * Objeto ayudante para saber a lo largo del caso de uso si el Rcm fue
     * encontrado en SircRCM.
     */
    private boolean onSircRcm;

    /**
     * Almacena valor de serial encontrado en las notas.
     */
    private String serialAntiguo;

    /**
     * Almacena valor de fecha inscripcion encontrado en las notas.
     */
    private Date fechaAntigua;
    
    /**
     * Obtiene el número de serial de la Base de Datos.
     */
    private Long numeroSerialBD; 
    
    /**
     * Obtiene la fecha de inscripción.
     */
    private Date fechaInscripcionBD;
    
    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición.
     */
    
    /**
     * Bean permite acceder a funcionalidades necesarias para la edición.
     */
    @ManagedProperty("#{reemplazoSerialRCMCtrl}")
    protected ReemplazoSerialRCMCtrl reemplazoSerialRCMCtrl;
    
     /**
     * Objeto de libro de varios para edicion.
     */
    private LibroVarios libroVariosEdicion;
    
    /**
     * Código de nota de libro de varios.
     */
    protected final Integer CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));
    
    /**
     * activa el bloqueo de motivos de reemplazo.
     */
    private boolean activarbloqueoMotivos;

    /**
     * identificador para bloqueo de notivo de reemplazo.
     */
    private Integer bloqueoLibroVarios;
    
    /**
     * Identificador nota libro de varios.
     */
    private Integer identificadorNotaLibroVarios;
    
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
        simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        //HU-86 Comienzo
        reemplazoSerialRCMCtrl.setMostrarConfirmacionImprimirBorradorEdicion(false);
        reemplazoSerialRCMCtrl.setMostrarConfirmacionImprimirBorrador(false);
        reemplazoSerialRCMCtrl.setNoSerial(null);
    }   //HU-86 Fin
    
   /**
     * Se encarga de recuperar los datos almacenados en la sección para el
     * formulario de edicion.
     */
    public void recuperarDatos() {
        //Se recupera datos para formulario de edicion.
        Rcm rcmEdicionSeriales = (Rcm) super.getFromSession("EdicionSerialRC");
        if (!cargarDatosFormulario && rcmEdicionSeriales != null) {
            reemplazoSerialRCMCtrl.setRcmNuevo(rcmEdicionSeriales);
            reemplazoSerialRCMCtrl.setFechaInscripcion(rcmEdicionSeriales.getFechaInscripcion());
            fechaInscripcionBD = rcmEdicionSeriales.getFechaInscripcion();// Variable temporal de Fecha de Inscripción.
            reemplazoSerialRCMCtrl.setTipoAntedenteSelected(rcmEdicionSeriales.getTipoDocAntecedente().getCodTipoDocAntecedente());
            if (rcmEdicionSeriales.getSerial() != null) {
                reemplazoSerialRCMCtrl.setNoSerial(Long.parseLong(rcmEdicionSeriales.getSerial()));
                numeroSerialBD = Long.parseLong(rcmEdicionSeriales.getSerial());//Variable temporal del Número de serial
            }
            reemplazoSerialRCMCtrl.setRcmNuevo(rcmEdicionSeriales);
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("EdicionSerialRC");

            //Alista los motivos de reemplazo
            reemplazoSerialRCMCtrl.changeDocAntecedente();

            //Alista los campos de descripción de documento antecedente y descripción declarante jurídico. 
            NotasDTO listaNotasRecuperadas = new NotasDTO();
            listaNotasRecuperadas.getListNotasDTO(NotaParser.stringToNotas(reemplazoSerialRCMCtrl.getRcmNuevo().getNotas()))
                    .forEach(nota -> {
                        if (rcmEdicionSeriales.getSerial() == null
                                && PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(nota.getNota().getCodNota()))) {
                            String[] descr = nota.getNota().getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));
                            reemplazoSerialRCMCtrl.setNoSerial(Long.parseLong(descr[1]));
                            serialAntiguo = descr[1];
                            String fechaProcesada = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                    DateOperations.DATE_FORMAT_DDMMYYYY,
                                    DateOperations.DATE_FORMAT_DD_MM_YYYY);
                            Date fecha = DateOperations.getFecha(fechaProcesada, DateOperations.DATE_FORMAT_DD_MM_YYYY);
                            fechaAntigua = fecha;
                            reemplazoSerialRCMCtrl.setFechaInscripcion(fechaAntigua);
                        }
                        reemplazoSerialRCMCtrl.getAntecedentesDocs().forEach(antecedentesDoc -> {
                            String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                reemplazoSerialRCMCtrl.setDescripcionAntecedente(nota.getNota().getDescripcionUsuario().substring(5));
                            }
                        });

                        reemplazoSerialRCMCtrl.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                            String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                reemplazoSerialRCMCtrl.setDescripcionDeclarante(nota.getNota().getDescripcionUsuario().substring(6));
                            }
                        });
                    });

            //Activa el panel de búsqueda y pestañas.
            reemplazoSerialRCMCtrl.setFase2(true);
            reemplazoSerialRCMCtrl.setMostrarPestanias(true);
            reemplazoSerialRCMCtrl.setNumeroPestanias(10);
            reemplazoSerialRCMCtrl.setVolverBuscarRegistro(false);
            reemplazoSerialRCMCtrl.setValidacionMensajesBusqueda(true);
            recuperarMotivosReemplazo();

            //Usada para recuperar datos en solo una ocasión.
            cargarDatosFormulario = true;
        }
        reemplazoSerialRCMCtrl.setBloquearSerialfechaBusqueda(true);
    }

    /**
     * Se encarga de realizar validaciones según la pestaña actual y
     * procesos que deberá ejecutar en cada una y realizar su actualización.
     * @param event recibido de la vista     
     * @return String nombre de pestaña que se presentara.
     */
    public String handleFlow(final FlowEvent event) throws ParseException {
        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        reemplazoSerialRCMCtrl.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("busqueda")) {
            reemplazoSerialRCMCtrl.setNumeroActual(1);
        } else if (pestaniaProxima.equals("oficinaRegistro")) {
            reemplazoSerialRCMCtrl.setNumeroActual(2);
        } else if (pestaniaProxima.equals("datosContrayentes")) {
            reemplazoSerialRCMCtrl.setNumeroActual(3);
        } else if (pestaniaProxima.equals("datosMatrimonio")) {
            reemplazoSerialRCMCtrl.setNumeroActual(4);
        } else if (pestaniaProxima.equals("datosDeclarante")) {
            reemplazoSerialRCMCtrl.setNumeroActual(5);
        } else if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
            reemplazoSerialRCMCtrl.setNumeroActual(6);
        } else if (pestaniaProxima.equals("hijosLegitimados")) {
            reemplazoSerialRCMCtrl.setNumeroActual(7);
        } else if (pestaniaProxima.equals("notas")) {
            reemplazoSerialRCMCtrl.setNumeroActual(8);
        }

        //Lógica en pestaña pestaniaActual
        LOG.log(Level.INFO, "ReemplazoRCM - pestaña Actual: {0} ", pestaniaActual);
        switch (pestaniaActual) {
            case "busqueda":
                if (Utilidades.isEmptyOrNullable(reemplazoSerialRCMCtrl.getTipoAntedenteSelected()) && reemplazoSerialRCMCtrl.getValidacionMensajesBusqueda()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                }

                if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCMCtrl.getTipoAntedenteSelected()) && reemplazoSerialRCMCtrl.getMotivosReemplazoSelected() != null
                        && reemplazoSerialRCMCtrl.getMotivosReemplazoSelected().isEmpty() && reemplazoSerialRCMCtrl.getValidacionMensajesBusqueda()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                }

                if (reemplazoSerialRCMCtrl.getFase2() == null) {
                    if (reemplazoSerialRCMCtrl.findRCM()) {
                        reemplazoSerialRCMCtrl.setMostrarPestanias(true);
                        reemplazoSerialRCMCtrl.setNumeroPestanias(10);
                        reemplazoSerialRCMCtrl.setVolverBuscarRegistro(false);
                        reemplazoSerialRCMCtrl.setValidacionMensajesBusqueda(true);
                    }
                }

                if (reemplazoSerialRCMCtrl.getMotivosReemplazoSelected() != null && !reemplazoSerialRCMCtrl.getMotivosReemplazoSelected().isEmpty()) {
                    reemplazoSerialRCMCtrl.goToFase3();// Carga la información del RCM luego de seleccionar los motivos de reemplazo
                } else {
                    pestaniaProxima = pestaniaActual;
                    reemplazoSerialRCMCtrl.setNumeroActual(1);
                }
                reemplazoSerialRCMCtrl.setNoSerial(numeroSerialBD);
                //Utilizado para mostrar los campos superiores del formulario: serial y fecha de inscripción.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                break;
            case "oficinaRegistro":
                //Inicio HU-86 
                if ("busqueda".equals(pestaniaProxima)) {
                    reemplazoSerialRCMCtrl.setNoSerial(Long.parseLong(serialAntiguo));
                    reemplazoSerialRCMCtrl.setFechaInscripcion(fechaAntigua);
                }
                //Fin HU-86
                if (cargarDatosFormulario) {
                    prepararDatos();
                }
                reemplazoSerialRCMCtrl.setFase2(true);
                reemplazoSerialRCMCtrl.setFase3(false);
                break;
            case "datosContrayentes":
                if ("datosMatrimonio".equals(pestaniaProxima)) {

                    reemplazoSerialRCMCtrl.setRequeridosCamposLaContrayente(false);
                    reemplazoSerialRCMCtrl.setRequeridosCamposContrayente(false);
                    if (!reemplazoSerialRCMCtrl.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc().equals(reemplazoSerialRCMCtrl.getTIPO_DOCUMENTO_SIN_INFORMACION())) {
                        if ((reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDeLaContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getSegundoApellidoDeLaContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeLaContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeLaContrayente().isEmpty())) {
                            reemplazoSerialRCMCtrl.setRequeridosCamposNumLaContrayente(true);
                            reemplazoSerialRCMCtrl.setRequeridosCamposLaContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            reemplazoSerialRCMCtrl.setNumeroActual(3);
                        }
                    } else {
                        if ((reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDeLaContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getSegundoApellidoDeLaContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente().isEmpty())) {
                            reemplazoSerialRCMCtrl.setRequeridosCamposNumLaContrayente(false);
                            reemplazoSerialRCMCtrl.setRequeridosCamposLaContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            reemplazoSerialRCMCtrl.setNumeroActual(3);
                        }
                    }
                    if (!reemplazoSerialRCMCtrl.getRcmNuevo().getClaseDocContrayente().getClaseDoc().equals(reemplazoSerialRCMCtrl.getTIPO_DOCUMENTO_SIN_INFORMACION())) {
                        if ((reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocContrayente().isEmpty())) {
                            reemplazoSerialRCMCtrl.setRequeridosCamposNumContrayente(true);
                            reemplazoSerialRCMCtrl.setRequeridosCamposContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            reemplazoSerialRCMCtrl.setNumeroActual(3);
                        }
                    } else {
                        if ((reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente().isEmpty())
                                || (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente().isEmpty())) {
                            reemplazoSerialRCMCtrl.setRequeridosCamposNumContrayente(false);
                            reemplazoSerialRCMCtrl.setRequeridosCamposContrayente(true);
                            pestaniaProxima = pestaniaActual;
                            reemplazoSerialRCMCtrl.setNumeroActual(3);
                        }
                    }
                    if (!reemplazoSerialRCMCtrl.verificarFechaNaContrayente()) {
                        pestaniaProxima = pestaniaActual;
                        reemplazoSerialRCMCtrl.setNumeroActual(3);
                    }
                    if (!reemplazoSerialRCMCtrl.verificarFechaNaLaContrayente()) {
                        pestaniaProxima = pestaniaActual;
                        reemplazoSerialRCMCtrl.setNumeroActual(3);
                    }
                }
                break;
                case "datosDeclarante":
                if (pestaniaProxima.equals("capitulacionesMatrimoniales")) {
                    if (reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante() != null) {
                        reemplazoSerialRCMCtrl.setRequeridosCamposDenunciante(false);
                        if (reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                            if ((reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDenunciante() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDenunciante().isEmpty())
                                    || (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDenunciante() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDenunciante().isEmpty())
                                    || (reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeclarante() == null || reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeclarante().isEmpty())) {
                                reemplazoSerialRCMCtrl.setRequeridosCamposDenunciante(true);
                                pestaniaProxima = pestaniaActual;
                                reemplazoSerialRCMCtrl.setNumeroActual(5);
                            }
                        } else {
                            reemplazoSerialRCMCtrl.setRequeridosCamposDenunciante(false);
                        }
                    }
                }
                break;
            case "notas":
                reemplazoSerialRCMCtrl.continuar();
                if ("hijosLegitimados".equals(pestaniaProxima)) {
                    reemplazoSerialRCMCtrl.setNumeroActual(7);
                    reemplazoSerialRCMCtrl.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    reemplazoSerialRCMCtrl.setTeclaAccesoBotonSiguiente("S");
                }
                if ("borrador".equals(pestaniaProxima)) {
                    reemplazoSerialRCMCtrl.generarReporteRCM(false);
                    reemplazoSerialRCMCtrl.setNumeroActual(9);
                    reemplazoSerialRCMCtrl.setTextoBotonSiguiente(mensajes.getString("label.boton.continuar.grabar"));
                    reemplazoSerialRCMCtrl.setTeclaAccesoBotonSiguiente("G");
                }
                break;
            case "borrador":
                if (!"notas".equals(pestaniaProxima)) {
                    //Dependiendo de la cantidad de notas va permitir continuar
                    if (reemplazoSerialRCMCtrl.validarMaxCaracteresNotas()) {
                        if (reemplazoSerialRCMCtrl.getContiuarGrabar()) {
                            actualizar();//Nuevo edicion Seriales
                        }
                        //mantenga en pestania de borrador para mostrar mensajes de confirmacion grabacion
                        if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && reemplazoSerialRCMCtrl.getMostrarDialogosGrabacion()) {
                            reemplazoSerialRCMCtrl.setMostrarDialogosGrabacion(false);
                            pestaniaProxima = pestaniaActual;
                            RequestContext context = RequestContext.getCurrentInstance();
                            context.execute("document.getElementById('panelPdf').style.display = 'none'; PF('confirmationContinuarGrabar').show();");
                        }

                        if ("imprimirBorrador".equals(pestaniaProxima)) {
                            reemplazoSerialRCMCtrl.setCancelarMensaje(mensajes.getString("alert.salida2"));
                            reemplazoSerialRCMCtrl.setNumeroActual(10);
                        }
                    } else {
                        reemplazoSerialRCMCtrl.setNumeroActual(9);
                        pestaniaProxima = pestaniaActual;
                    }
                }

                if ("notas".equals(event.getNewStep())) {
                    pestaniaProxima = event.getNewStep();
                    reemplazoSerialRCMCtrl.setNumeroActual(8);
                }

                if (!"borrador".equals(pestaniaProxima)) {
                    reemplazoSerialRCMCtrl.setTextoBotonSiguiente(mensajes.getString("boton.siguiente"));
                    reemplazoSerialRCMCtrl.setTeclaAccesoBotonSiguiente("S");
                }
                //Utilizado para ocultar los campos superiores del formulario: serial y fecha de inscripción.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                break;
            case "libroVarios":

                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    reemplazoSerialRCMCtrl.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    reemplazoSerialRCMCtrl.setNumeroActual(reemplazoSerialRCMCtrl.getActivaLibroVarios() ? 11 : 10);
                    reemplazoSerialRCMCtrl.actualizarRegistro(new Estados(ESTADO_GRABADO));
                     if (reemplazoSerialRCMCtrl.getLibroVariosDTO().getLibroVarios() != null &&
                         reemplazoSerialRCMCtrl.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    }else {
                        //Crea el libro de varios
                        reemplazoSerialRCMCtrl.confirmacionImpresion();
                    }
                }
                break;
            case "imprimirBorrador":
                if (reemplazoSerialRCMCtrl.getImpresionExitosa() == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;
        }

        if (pestaniaProxima.equals("libroVarios")) {
            reemplazoSerialRCMCtrl.setNumeroActual(10);
            Rcm registroActualizado = daoRcm.find(reemplazoSerialRCMCtrl.getRcmNuevo().getIdRCM());
            reemplazoSerialRCMCtrl.configurarDatosLibroVarios(registroActualizado, reemplazoSerialRCMCtrl.getLibroVariosDTO());
            recuperarLibroVarios();//Nuevo edicion Seriales

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:dlgConfirmacionBorrador"));
        }
        
        if ("busqueda".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().update("mainForm:datosBusquedaRCMPanelGrid");
            RequestContext.getCurrentInstance().execute("hide();");
        }
        
        if ("datosMatrimonio".equals(pestaniaProxima)) {
        RequestContext.getCurrentInstance().update("mainForm:detallesMatrimonio");
        RequestContext.getCurrentInstance().update("mainForm:panelDatosDeMatrimonio");
        }
        
        reemplazoSerialRCMCtrl.setPestania(pestaniaProxima);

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
    public void prepararDatos() {
        try {
            //Alista el campo nombre de la entidad del matrimonio.
            if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadQueAcredita())) {
                reemplazoSerialRCMCtrl.loadOficinasMatrimonio(reemplazoSerialRCMCtrl.getRcmNuevo().getClaseEntidadQueAcreditaMatrimonio());
                reemplazoSerialRCMCtrl.getOficinasMatrimonioList().forEach(oficinaBuscar -> {
                    if (oficinaBuscar.getCodOficina().equals(reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadQueAcredita())) {
                        reemplazoSerialRCMCtrl.setEntidadAcredita(oficinaBuscar);
                    }
                });
            }

            //Activa el panel según  declarante.
            reemplazoSerialRCMCtrl.setDeclaranteNatural(reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL));
            reemplazoSerialRCMCtrl.setDeclaranteJuridico(reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO));

            //Se utiliza para completar campo faltante y activar campos de solo lectura en la vista.
            ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null, reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadCapitulaciones());
            reemplazoSerialRCMCtrl.entidadCapitulacionValueChange(changeEvent);

            String serialBuscar = Utilidades.lpad(serialAntiguo + "", LONGITUD_SERIAL_SIRC, "0");
            List<SircRCM> sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serialBuscar, fechaAntigua, Arrays.asList(WS_SIRC_ESTADO_VALIDO,
                    WS_SIRC_ESTADO_ANOMALO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));

            if (sircRCMList != null && !sircRCMList.isEmpty()) {
                onSircRcm = true;
                Rcm rcmViejo = RcmParser.sircRcmToRcm(sircRCMList.get(0));
                reemplazoSerialRCMCtrl.setNotasActualesList(NotaParser.stringToNotas(rcmViejo.getNotas()));
            }
            //Usada para recuperar datos en solo una ocasión.
            cargarDatosFormulario = false;

        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    /**
     * Actuliza lista de motivos reemplazo.
     */
    public void changeDocAntecedente() {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            map.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            map.put("codTipoDocAntecedente", reemplazoSerialRCMCtrl.getTipoAntedenteSelected());
            map.put("aplica", Boolean.TRUE);
            reemplazoSerialRCMCtrl.setMotivosReemplazo( reemplazoSerialRCMCtrl.getDaoTipoDocumentoAntecedenteRCM().
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map));
            //HU-85 Comienzo
             RequestContext.getCurrentInstance().update("mainForm:panelDocAntecedenteMotivo");         
             //HU-85 Fin
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        reemplazoSerialRCMCtrl.setNotasNuevasList(null);
        recuperarMotivosReemplazo();
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:panelDocAntecedenteMotivo"));
    }

    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     *
     */
    private void recuperarMotivosReemplazo() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(reemplazoSerialRCMCtrl.getRcmNuevo().getNotas()));

        if (!listaTemporal.isEmpty()) {

            //Se excluye nota de descripción documento antecedente.
            NotaParser.stringToNotas(reemplazoSerialRCMCtrl.getRcmNuevo().getNotas()).forEach(nota -> {
                reemplazoSerialRCMCtrl.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                reemplazoSerialRCMCtrl.getClaseDocumentoDenuncianteJuridico().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de reemplazo
                if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(nota.getCodNota()))) {
                    listaTemporal.remove(nota);
                }
            });

            //Se asigna valor a las notas recuperadas a la tabla de notas.
            List<Integer> listaMotivosSelecionados = new ArrayList<>();
            listaTemporal.forEach(nota -> {
                reemplazoSerialRCMCtrl.getMotivosReemplazo().forEach(motivos -> {
                    if (nota.getCodNota().equals(motivos.getCodNota().getCodNota())) {
                        listaMotivosSelecionados.add(motivos.getIdAntecedenteNota());
                    }
                    if (nota.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                        activarbloqueoMotivos = true;
                    }
                });
            });
            reemplazoSerialRCMCtrl.setMotivosReemplazoSelected(listaMotivosSelecionados);
            getBloqeoMotivoReemplazo();
        }
    }
    
    /**
     * Metodo para bloquiar motivos de reemplazo.
     * 
     * @return valor de campo a bloquiar.
     */
    public Integer getBloqeoMotivoReemplazo() {
        if (activarbloqueoMotivos) {
            bloqueoLibroVarios = CODIGO_NOTA_LIBRO_VARIOS;
            reemplazoSerialRCMCtrl.getMotivosReemplazo().forEach(motivos -> {
                 if (motivos.getCodNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                     identificadorNotaLibroVarios = motivos.getIdAntecedenteNota();                   
                 }else{
                     reemplazoSerialRCMCtrl.getMotivosReemplazoSelected().add(identificadorNotaLibroVarios);
                 }
            });
            reemplazoSerialRCMCtrl.setActivaLibroVarios(true);
            reemplazoSerialRCMCtrl.setNumeroPestanias(11);
        } 
        return bloqueoLibroVarios;
    }
    
    /**
     * Valida si entre las de notas seleccionadas está el libro de varios según
     * el documento antecedente seleccionado para activar pestaña.
     *
     */
    public void validarVistaLibroVarios() {
        try {
            if(!activarbloqueoMotivos ){
                if (reemplazoSerialRCMCtrl.getTipoAntedenteSelected().equals("EP") || reemplazoSerialRCMCtrl.getTipoAntedenteSelected().equals("OJ")) {
                    reemplazoSerialRCMCtrl.setActivaLibroVarios(false);
                    Map<String, List> tempParam = new HashMap<>();
                    tempParam.put("idAntecedenteNota", reemplazoSerialRCMCtrl.getMotivosReemplazoSelected());
                    List<TipoAntecedenteNotaRCx> toFind = reemplazoSerialRCMCtrl.getDaoTipoDocumentoAntecedenteRCM().findByAttributeByOrValues(tempParam, null);
                    tempParam.clear();
                    for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                        if (tipoAntecedenteNotaRCx.getCodNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                            reemplazoSerialRCMCtrl.setActivaLibroVarios(true);
                        }
                        reemplazoSerialRCMCtrl.setNumeroPestanias(reemplazoSerialRCMCtrl.getActivaLibroVarios() ? 11 : 10);
                    }
                }
            }             
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /**
     * Se encarga de recuperar la información del libro de varios. 
     */
    private void recuperarLibroVarios(){
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios =  daolibroVarios.findQuery("LibroVarios.findByIdRcx", 
                new String[] {"idRcx"}, reemplazoSerialRCMCtrl.getRcmNuevo().getIdRCM());
        if(listaLibroVarios.isEmpty() ){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() == 1){
            libroVariosEdicion = listaLibroVarios.get(0);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg()!=null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() !=null ? listaLibroVarios.get(0).getNumDocReg() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg()!=null ? listaLibroVarios.get(0).getFecDocReg() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() !=null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            reemplazoSerialRCMCtrl.getLibroVariosDTO().setInfoObservaciones(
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

        String fecha = Optional.ofNullable(reemplazoSerialRCMCtrl.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        reemplazoSerialRCMCtrl.getLibroVariosDTO().setErroresValidacion(
                reemplazoSerialRCMCtrl.getLibroVariosService().validarDocumentoRegistrado(
                        reemplazoSerialRCMCtrl.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        reemplazoSerialRCMCtrl.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        reemplazoSerialRCMCtrl.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (reemplazoSerialRCMCtrl.getActivaLibroVarios() && !reemplazoSerialRCMCtrl.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(reemplazoSerialRCMCtrl.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = reemplazoSerialRCMCtrl.getLibroVariosService().actualizarRcm(reemplazoSerialRCMCtrl.getLibroVariosDTO());
                if (registroActualizado) {
                    reemplazoSerialRCMCtrl.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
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
    private boolean actualizar() throws ParseException {
        LOG.log(Level.INFO, "Edicion de seriales - Actualizacion ReemplazoRCM - {0} - Grabacion - Inicia.", super.getUserLogin());
        boolean actualizacionExitosa = false;
        try {
            RcmJpaFacade rcmJpaFacade = new RcmJpaFacade();
            Boolean ok = Boolean.TRUE;
            ok = reemplazoSerialRCMCtrl.validateAllChild() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = reemplazoSerialRCMCtrl.validateElDenunciante() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = reemplazoSerialRCMCtrl.validateFechaCapitulaciones() && ok ? Boolean.TRUE : Boolean.FALSE;
            ok = reemplazoSerialRCMCtrl.validateFechaCelebracion() && ok ? Boolean.TRUE : Boolean.FALSE;

            if (!ok) {
                return actualizacionExitosa;
            }

            //validar si la declarante es denunciante
            if (reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                if (reemplazoSerialRCMCtrl.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc()
                        .equals(reemplazoSerialRCMCtrl.getRcmNuevo().getClaseDocDeclarante().getClaseDoc())
                        && reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeLaContrayente()
                                .equals(reemplazoSerialRCMCtrl.getRcmNuevo().getNumDocDeclarante())) {
                    reemplazoSerialRCMCtrl.getRcmNuevo().setSegundoApellidoDenunciante(reemplazoSerialRCMCtrl.getRcmNuevo().getSegundoApellidoDeLaContrayente());
                }
            }

            String str;
            ok = Boolean.TRUE;

            //El Contrayente
            if (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente() == null
                    || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.apellido1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            } else if (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente() == null
                    || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.el")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.nombre1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            }
            //La Contrayente
            if (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDeLaContrayente() == null
                    || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerApellidoDeLaContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.apellido1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            } else if (reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente() == null
                    || reemplazoSerialRCMCtrl.getRcmNuevo().getPrimerNombreDeLaContrayente().isEmpty()) {
                str = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO, "expedir.rcm.pestaña.datosContrayentes")
                        + ": " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.contrayentes.la")
                        + " - " + super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "error.validar.campo.vacio",
                                super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "label.nombre1"));

                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL, str, null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                ok = Boolean.FALSE;
            }
            if (!ok) {
                return actualizacionExitosa;
            }

            reemplazoSerialRCMCtrl.getRcmNuevo().setCodOficinaRCM(oficina);

            Rcm rcmOld = null;
            Map<String, Object> map = new HashMap<>();
            JpaGenericController<Notas> notaFacade = new JpaGenericController<>(Notas.class);
            map.clear();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZADO_POR"));
            Notas notaSerialReemplazoPor = notaFacade.find("Notas.findByDescripcionNota", map);
            

            if (this.onSircRcm) {
                JpaGenericController<ActualizacionesSirc> actualizacionesSircFacade = new JpaGenericController<>(ActualizacionesSirc.class);
                map.clear();
                map.put("serial", serialAntiguo);
                map.put("fechaInscripcion", simpleDateFormat.parse(simpleDateFormat.format(reemplazoSerialRCMCtrl.getFechaInscripcion())));
                ActualizacionesSirc actualizacionesSirc = actualizacionesSircFacade.find("ActualizacionesSirc.findBySerialFchInscripcion", map);
                if (actualizacionesSirc == null) {
                    actualizacionesSirc = new ActualizacionesSirc();
                    actualizacionesSirc.setCodOficina(oficina.getCodOficina());
                    actualizacionesSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
                    actualizacionesSirc.setSerial(serialAntiguo);
                    actualizacionesSirc.setFechaInscripcion(reemplazoSerialRCMCtrl.getFechaInscripcion());
                }
                actualizacionesSirc.setFechaYHoraGrabacion(new Date());

                actualizacionesSirc.setEstadoProceso(daoEstados.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));

                actualizacionesSirc.setTipoEventoRCx(daoTipoEventoRcx.find(TIPO_EVENTO_REEMPLAZO_SERIAL));

                actualizacionesSirc.setNota(notaSerialReemplazoPor);
                actualizacionesSirc.setDescripcionNota(super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                        "notaActualizacionSirc", String.valueOf(serialAntiguo), simpleDateFormat.format(reemplazoSerialRCMCtrl.getFechaInscripcion())));
                actualizacionesSirc.setUsuario(super.getUserLogin());
                actualizacionesSirc.setIpUsuario(super.getIpClient());
                actualizacionesSircFacade.edit(actualizacionesSirc);
            } else {
                map.clear();
                if(reemplazoSerialRCMCtrl.getNoSerial().toString()!= null){
                map.put("serial", reemplazoSerialRCMCtrl.getNoSerial().toString());
                }else{
                map.put("serial", null); 
                }
                rcmOld = daoRcm.find(reemplazoSerialRCMCtrl.getRcmNuevo().getIdRCM());
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy"); 
                List<Notas> oldNotas = NotaParser.stringToNotas(rcmOld.getNotas());
                rcmOld.setNotas(NotaParser.notaToString(oldNotas));
                rcmOld.setFechaYHoraGrabacion(new Date());
                rcmOld.setUsuario(super.getUserLogin());
                rcmOld.setFechaAnulacion(new Date());
                rcmOld.setUsuarioAnulacion(super.getUserLogin());
                rcmOld.setIpUsuario(super.getIpClient());
                //this.daoRcmNuevo.edit(rcmOld);
            }

            reemplazoSerialRCMCtrl.getRcmNuevo().setSerial(null);
            reemplazoSerialRCMCtrl.getRcmNuevo().setTipoEventoRCx(daoTipoEventoRcx.find(TIPO_EVENTO_REEMPLAZO_SERIAL));
            reemplazoSerialRCMCtrl.getRcmNuevo().setFechaYHoraGrabacion(new Date());
            reemplazoSerialRCMCtrl.getRcmNuevo().setEstadoProceso(daoEstados.find(ESTADO_GRABADO));
            reemplazoSerialRCMCtrl.getRcmNuevo().setUsuario(super.getUserLogin());
            map.clear();

            //Capitulaciones
            if (reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadCapitulacionesDescripcion() != null
                    && !reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadCapitulacionesDescripcion().isEmpty()) {
                if (reemplazoSerialRCMCtrl.getRcmNuevo().getEntidadCapitulaciones() != null) {
                    reemplazoSerialRCMCtrl.getRcmNuevo().setEntidadCapitulacionesDescripcion(null);
                }
            }
            if (reemplazoSerialRCMCtrl.getDescripcionDeclarante() != null) {
                if (!reemplazoSerialRCMCtrl.getDescripcionDeclarante().equals("")
                        && reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO)) {
                    if (reemplazoSerialRCMCtrl.getNotasNuevasList() == null) {
                        reemplazoSerialRCMCtrl.setNotasNuevasList(new ArrayList<>());
                    }
                    Notas newNota = new Notas();
                    newNota.setFechaDeRegistro(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD));
                    newNota.setCodNota(Integer.parseInt(CODIGO_OTRO_COMENTARIO));
                    newNota.setDescripcionUsuario(reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + reemplazoSerialRCMCtrl.getDescripcionDeclarante());
                    newNota.setTieneFirma(true);
                    reemplazoSerialRCMCtrl.getNotasNuevasList().add(newNota);
                }
            }
            if (reemplazoSerialRCMCtrl.getNotasNuevasList() != null) {
                for (Notas n : reemplazoSerialRCMCtrl.getNotasNuevasList()) {
                    n.setFechaDeRegistro(null);
                }
            }

            reemplazoSerialRCMCtrl.getRcmNuevo().setNotas(NotaParser.notaToString(reemplazoSerialRCMCtrl.getNotasNuevasList()));
            reemplazoSerialRCMCtrl.getRcmNuevo().setNotasIRG(NotaParser.notaToStringIRG(reemplazoSerialRCMCtrl.getNotasNuevasList()));

            //Calculo Notas a Mostrar
            List<Notas> stringToNotas = NotaParser.stringToNotas(reemplazoSerialRCMCtrl.getRcmNuevo().getNotas());
            String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

            Map<String, String> aReemplazar = new HashMap<>();

            aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrocom"), "OTRO");

            aReemplazar.put(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);

            LOG.log(Level.INFO, "Edicion de seriales - ReemplazoRCM - NOTAS: {0} ", notasString);
            LOG.log(Level.INFO, "Edicion de seriales - ReemplazoRCM - Notas length: {0} ", notasString.length());
            reemplazoSerialRCMCtrl.setSizeNota(notasString.length());

            if (!reemplazoSerialRCMCtrl.getEditMap().containsKey("fechaInscripcion")) {
                reemplazoSerialRCMCtrl.getRcmNuevo().setFechaInscripcion(new Date());
            }

            if (reemplazoSerialRCMCtrl.getEditMap().containsKey("datosDeclarante")
                    && this.reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante() != null
                    && !this.reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().isEmpty()) {
                if (reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)) {
                    reemplazoSerialRCMCtrl.getRcmNuevo().setTipoDeclaranteJuridico(null);
                } else if (reemplazoSerialRCMCtrl.getRcmNuevo().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO)) {
                    reemplazoSerialRCMCtrl.getRcmNuevo().setClaseDocDeclarante(null);
                    reemplazoSerialRCMCtrl.getRcmNuevo().setNumDocDeclarante(null);
                    reemplazoSerialRCMCtrl.getRcmNuevo().setPrimerApellidoDenunciante(null);
                    reemplazoSerialRCMCtrl.getRcmNuevo().setSegundoApellidoDenunciante(null);
                    reemplazoSerialRCMCtrl.getRcmNuevo().setPrimerNombreDenunciante(null);
                    reemplazoSerialRCMCtrl.getRcmNuevo().setSegundoNombreDenunciante(null);
                }
            }

            reemplazoSerialRCMCtrl.getRcmNuevo().setIpUsuario(super.getIpClient());
            reemplazoSerialRCMCtrl.getRcmNuevo().setInconsistenciaNombresDenunciante(Boolean.FALSE);
            reemplazoSerialRCMCtrl.getRcmNuevo().setIncosistenciaNombresElContrayente(Boolean.FALSE);
            reemplazoSerialRCMCtrl.getRcmNuevo().setIncosistenciaNombresLaContrayente(Boolean.FALSE);
            rcmJpaFacade.edit(reemplazoSerialRCMCtrl.getRcmNuevo());

            if (rcmOld != null) {
                daoRcm.edit(rcmOld);
            }

            if (reemplazoSerialRCMCtrl.iniciarLibroVarios(reemplazoSerialRCMCtrl.getRcmNuevo())) {
                return actualizacionExitosa;
            }
            super.addMessage(null, AbstractCtrl.MENSAJES_MATRIMONIO,
                    "grabadoSatisfactorio", FacesMessage.SEVERITY_INFO);
            actualizacionExitosa = true;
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

        LOG.log(Level.INFO, "Edicion de seriales - Actualizacion ReemplazoRCM - {0} - Grabacion - Fin.", super.getUserLogin());
        return actualizacionExitosa;
    }

    /**
     * @return reemplazoSerialRCMCtrl Bean encargado de reemplazo RCM.
     */
    public ReemplazoSerialRCMCtrl getReemplazoSerialRCMCtrl() {
        return reemplazoSerialRCMCtrl;
    }

    /**
     * @param reemplazoSerialRCMCtrl Bean encargado de reemplazo RCM.
     */
    public void setReemplazoSerialRCMCtrl(ReemplazoSerialRCMCtrl reemplazoSerialRCMCtrl) {
        this.reemplazoSerialRCMCtrl = reemplazoSerialRCMCtrl;
    }

    /**
     * @return serialAntiguo.
     */
    public String getSerialAntiguo() {
        return serialAntiguo;
    }

    /**
     * @param serialAntiguo.
     */
    public void setSerialAntiguo(String serialAntiguo) {
        this.serialAntiguo = serialAntiguo;
    }

    /**
     * @return fechaAntigua.
     */
    public Date getFechaAntigua() {
        return fechaAntigua;
    }

    /**
     * @param fechaAntigua.
     */
    public void setFechaAntigua(Date fechaAntigua) {
        this.fechaAntigua = fechaAntigua;
    }
}
