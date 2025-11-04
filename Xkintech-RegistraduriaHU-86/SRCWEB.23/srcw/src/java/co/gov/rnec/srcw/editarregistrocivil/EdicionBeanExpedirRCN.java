package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.NotasRCNDTO;
import co.gov.rnec.srcw.business.nacimiento.CtrlExpedirRCN;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import co.gov.rnec.srcw.web.rcn.ManageBeanRCN;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
 * Clase control usada para realizar la edición de expedir RCN.
 * <p> Diseñado para manejar la lógica de negocio asociada con la edición de
 * registros de inscripció RCN, en un contexto de gestión de registros civiles.</p>
 * <p> Creado por la HU 86 </p>
 * @author Kenne Arenas - Nitolo - 2023/12/12.
 */
@ViewScoped
@ManagedBean
public class EdicionBeanExpedirRCN extends ManageBeanRCN  implements Serializable {

    private static final long serialVersionUID = 1002L;
    /**
     * Muestra mensajes por LOG
     */
    private static final Logger LOG = Logger.getLogger(EdicionBeanExpedirRCN.class.getName());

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
     * Dao Estados
     */
    protected JpaGenericController<Estados> daoEstados;
    
    /**
     * Dao TipoDocRCx.
     */
    protected JpaGenericController<TipoEventoRCx> daoTipoEventoRcx;

    /**
     * Bean encargado de la edicion de seriales, el cual permite editar registros.
     * @author Carlos D. Escobar
     */
    @ManagedProperty("#{ManageBeanRCN}")
    protected ManageBeanRCN manageBeanRCN;
    
    /**
     * ID cliente de pestaña de datos nacimiento
     */
    private Object PESTANIA_DATOS_NACIMIENTO_ID = "datosNacimiento";
    /**
     * Contexto del Mangebean para abrir modal
     */
    RequestContext contexto;
    /**
     * Código nota libro de varios.
     */
    protected final Integer CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));
    /**
     * Obtiene el documento antecedente seleccionado.
     */
    private TipoDocAntecedente documentoAntenteSeleccionado;
    /**
     * Valida cuando carga las notas grabadas.
     */
    boolean cargarNotasGrabadas;
    /**
     * Carga los datos faltantes en la vista.
     */
    boolean prepararDatos;
    /**
     * Archivo de idioma.
     */
    private Locale locale;
    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;
    /**
     * Obtiene los mensajes properties.
     */
    private static final ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
    /**
     * Mensaje de error que se mostrara si no existe una oficina que autoriza la
     * creación del registro civil.
     */
    public static final String ERROR_SIN_OFICINA_AUTORIZA = mensajes.getString("error.validar.ofician.autriza");
    /**
     * Mensaje de error que se mostrara si eñ grupo sanguineo llega nulo.
     */
    public static final String ERROR_GRUPO_SANGUINEO_INVALIDO = mensajes.getString("error.validar.gruposanguineo.invalido");
    /**
     * Id del perfil Funcionarios clínicas y hospitales en la tabla SGR_PERFIL
     * 
     */
    public static final String TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    /**
     * usuario de la sesion
     */
    private SgrUsuario usuarioSes;
    /**
     * Instancia de Fachada de negocio para Depto.
     */
    protected JpaGenericController<Depto> departamentoEdicion;
    /**
     * Instancia de Fachada de negocio para Mpio.
     */
    protected JpaGenericController<Mpio> municipioEdicion;
    /**
     * Objeto de libro de varios para edicion.
     */
    private LibroVarios libroVariosEdicion;
    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición.
     */
    @PostConstruct
    private void buildCtrl() {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        usuarioSes = (SgrUsuario) sessionMap.get("usuario");
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);
        String idioma = (String) super.getFromSession("language");
        
        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        Locale locale = new Locale(idioma);

        super.init();//Inicializa los datos del ManageBeanRCN.java
        //Variable que permite que se cargue una sola vez las notas grabadas del registro.
        cargarNotasGrabadas = true;
        //Variable que permite que se cargue una sola vez los datos.
        prepararDatos = true;
        //Inicia clase departamentos.
        this.departamentoEdicion = new JpaGenericController<Depto>(Depto.class);
        //Inicia clase municipio.
        this.municipioEdicion = new JpaGenericController<Mpio>(Mpio.class);
        //HU-86 Comienzo
        manageBeanRCN.setMostrarConfirmacionImprimirBorradorEdicion(false);
        //HU-86 Fin
    }

    /**
     * Se encarga de realizar validaciones según la pestaña para habilitar
     * actual y procesos que deberá ejecutar en cada una y realizar su
     * actualización.
     * @param event recibido de la vista.
     * @return String nombre de pestaña que se presentara.
     */
    public String handleFlow(final FlowEvent event){

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();
        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        manageBeanRCN.setBotonSiguienteAjax(false);
        if (manageBeanRCN != null) {
            if (pestaniaProxima.equals("libroVarios")) {
                super.configurarDatosLibroVarios(
                        manageBeanRCN.getRegistroRCN(),
                        manageBeanRCN.getLibroVariosDTO());
                this.recuperarLibroVarios();//Nuevo edicion Seriales
                //Actualiza la vista para eliminar de esta los dialogos de confirmación de borrador, en caso de existir libro de varios
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "formularioRCN:dlgConfirmacionBorrador"));

            } else if (pestaniaProxima.equals("oficinaRegistro")) {
                manageBeanRCN.setNumeroActual(1);
            } else if (pestaniaProxima.equals("datosNacimiento")) {
                manageBeanRCN.setNumeroActual(2);
                //INICIO HU-91
                if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre() != null
                        && !Utilidades.isEmptyOrNullable(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc())) {
                    manageBeanRCN.setBloquearNacionalidadMadre(this.tieneNacionalidadColombiana(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre()));
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        manageBeanRCN.setBloquearNumDocumentoMadre(true);
                        manageBeanRCN.setBloquearNacionalidadMadre(false);
                    }
                    RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:datosMadre_primeraNacionalidad",
                            "formularioRCN:datosMadre_numeroDocumento"));
                }
                if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre() != null
                        && !Utilidades.isEmptyOrNullable(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc())) {
                    manageBeanRCN.setBloquearNacionalidadPadre(this.tieneNacionalidadColombiana(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre()));
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        manageBeanRCN.setBloquearNumDocumentoPadre(true);
                        manageBeanRCN.setBloquearNacionalidadPadre(false);
                    }
                    RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:datosPadre_primeraNacionalidad",
                            "formularioRCN:datosPadre_numeroDocumento"));
                }
                //FIN HU-91
            } else if (pestaniaProxima.equals("denunciante")) {
                manageBeanRCN.setNumeroActual(3);
                if (pestaniaActual.equals(PESTANIA_DATOS_NACIMIENTO_ID)) {
                    actualizarDatosDenunciante();
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        RequestContext.getCurrentInstance().update("formularioRCN:idMensageExisteRcn");
                        if (!manageBeanRCN.getSiguienteDesdeModal()) {
                            manageBeanRCN.cargarDatosAni("inscrito");
                        } else {
                            manageBeanRCN.setSiguienteDesdeModal(false);
                        }
                    }
                }
            } else if (pestaniaProxima.equals("documentoPresentado")) {
                if ("denunciante".equals(pestaniaActual)) {
                    if (!validarTipoYDocumentoInscrito("denunciante")) {
                        pestaniaProxima = event.getOldStep();
                        manageBeanRCN.setNumeroActual(3);
                    } else {
                        manageBeanRCN.setNumeroActual(4);
                    }
                } else {
                    manageBeanRCN.setNumeroActual(4);
                    manageBeanRCN.setBotonSiguienteAjax(manageBeanRCN.getRegistroRCN().getTipoDocAntecedente() != null);
                }
                manageBeanRCN.setBotonSiguienteAjax(manageBeanRCN.getRegistroRCN().getTipoDocAntecedente() != null);

            } else if (pestaniaProxima.equals("notas")) {
                manageBeanRCN.setNumeroActual(5);
                try {
                   validacionSobreTipoFiliacion(manageBeanRCN.getRegistroRCN());
                } catch (Exception ex) {
                    Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
                }
            } else if (pestaniaProxima.equals("borrador")) {
                super.mostrarBorrador(true);
            }else if (pestaniaProxima.equals("imprimirBorrador")) {
               
            }
        }
        switch (pestaniaActual) {
            case "oficinaRegistro":
                if (manageBeanRCN.getRegistroRCN() != null) {
                    //Habilita los campos de datos inscrito.
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito() != null
                            && manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc() != null) {
                        if (!manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc().equals("")) {
                            manageBeanRCN.setBloquearNumeroInscrito(false);
                            manageBeanRCN.setBloquearInformacionInscrito(false);
                            RequestContext.getCurrentInstance().update(Arrays.asList(
                                    "formularioRCN:datosNac_numeroDocumento",
                                    "formularioRCN:datosNac_primerApellido",
                                    "formularioRCN:datosNac_particula",
                                    "formularioRCN:datosNac_segundoApellido",
                                    "formularioRCN:datosNac_primerNombre",
                                    "formularioRCN:datosNac_segundoNombre",
                                    "formularioRCN:datosNac_Sexo"));
                        }
                        if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                            manageBeanRCN.setBloquearNumeroInscrito(true);
                            RequestContext.getCurrentInstance().update("formularioRCN:datosNac_numeroDocumento");
                        }
                    }
                    
                    //Habilita los campos de los datos de la madre del inscrito
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre() != null
                            && manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc() != null) {
                        if (!manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc().equals("")) {
                            manageBeanRCN.setBloquearNumDocumentoMadre(false);
                            manageBeanRCN.setBloquearNombresMadre(false);
                            manageBeanRCN.setBloquearNacionalidadMadre(false);
                            manageBeanRCN.setBloquearNacionalidad2Madre(false);
                            RequestContext.getCurrentInstance().update(Arrays.asList(
                                    "formularioRCN:datosMadre_numeroDocumento",
                                    "formularioRCN:datosMadre_primerApellido",
                                    "formularioRCN:datosMadre_particula",
                                    "formularioRCN:datosMadre_segundoApellido",
                                    "formularioRCN:datosMadre_primerNombre",
                                    "formularioRCN:datosMadre_segundoNombre",
                                    "formularioRCN:datosMadre_primeraNacionalidad",
                                    "formularioRCN:datosMadre_segundaNacionalidad"));
                        }
                        if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                            manageBeanRCN.setBloquearNumDocumentoMadre(true);
                            RequestContext.getCurrentInstance().update("formularioRCN:datosMadre_numeroDocumento");
                        }
                    }
                    //Habilita los campos de los datos del padre del inscrito
                    if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre() != null
                            && manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc() != null) {
                        if (!manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc().equals("")) {
                            manageBeanRCN.setBloquearNumDocumentoPadre(false);
                            manageBeanRCN.setBloquearNombresPadre(false);
                            manageBeanRCN.setBloquearNacionalidadPadre(false);
                            manageBeanRCN.setBloquearNacionalidad2Padre(false);
                            RequestContext.getCurrentInstance().update(Arrays.asList(
                                    "formularioRCN:datosPadre_numeroDocumento",
                                    "formularioRCN:datosPadre_primerApellido",
                                    "formularioRCN:datosPadre_segundoApellido",
                                    "formularioRCN:datosPadre_primerNombre",
                                    "formularioRCN:datosPadre_segundoNombre",
                                    "formularioRCN:datosPadre_primeraNacionalidad",
                                    "formularioRCN:datosPadre_segundaNacionalidad"));
                        }
                        if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                            manageBeanRCN.setBloquearNumDocumentoPadre(true);
                            RequestContext.getCurrentInstance().update("formularioRCN:datosPadre_numeroDocumento");
                        }
                    }

                    //Muestra funcionario ante quien se hace el reconocimiento.
                    if (manageBeanRCN.getRegistroRCN().getReconocimientoPaterno().equals('1')) {
                        manageBeanRCN.setBloquearFuncionarioReconocimiento(true);
                    }
                }
                //Valida si no existe funcionario que autoriza retorna a la pestaña incial
                if (manageBeanRCN.getRegistroRCN() == null || manageBeanRCN.getRegistroRCN().getNombreFuncionarioAutoriza() == null || manageBeanRCN.getRegistroRCN().getNombreFuncionarioAutoriza().equals("")) {
                    pestaniaProxima = event.getOldStep();
                }
                break;
            case "datosNacimiento":
                
                if (!manageBeanRCN.isExisteRcn()){
                    if (manageBeanRCN.getRegistroRCN().getParticulaInscrito() == null || manageBeanRCN.getRegistroRCN().getParticulaInscrito().equals("")) {
                        manageBeanRCN.getRegistroRCN().setParticulaInscrito("0");
                    }

                    if (manageBeanRCN.getRegistroRCN().getParticulaMadre() == null || manageBeanRCN.getRegistroRCN().getParticulaMadre().equals("")) {
                        manageBeanRCN.getRegistroRCN().setParticulaMadre("0");
                    }
                    if ("datosNacimiento".equals(pestaniaActual) && !"oficinaRegistro".equals(pestaniaProxima)) {

                        vaidarBloqueoDenuciante();
                        if (validarTipoYDocumentoInscrito("padres")) {
                            if (!validarEdadPadres()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "fecha.nacimiento.inscrito.menor.padres",
                                        FacesMessage.SEVERITY_ERROR, "");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("goToTop();");
                                pestaniaProxima = event.getOldStep();
                                manageBeanRCN.setNumeroActual(2);
                                manageBeanRCN.getExpedirRCNServicio().setMsgResultado(null);
                            }else{
                                validarApellidos();
                            }
                        } else {
                            pestaniaProxima = event.getOldStep();
                            manageBeanRCN.setNumeroActual(2);
                        }
                    }
                } else {
                    pestaniaProxima = event.getOldStep();
                    manageBeanRCN.setNumeroActual(2);
                }
                //HU-91 Inicio
                if ("denunciante".equals(pestaniaProxima)) {
                    if (PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO")
                            .equals(String.valueOf(manageBeanRCN.getRegistroRCN().getTipoFiliacion().getCodTipoFiliacion()))) {
                        if ((manageBeanRCN.getRegistroRCN().getPrimerNombreMadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimerNombreMadre() == null)
                                && (manageBeanRCN.getRegistroRCN().getPrimerApellidoMadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimerApellidoMadre() == null)
                                && manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadMadre() == null) {
                            if ((manageBeanRCN.getRegistroRCN().getPrimerNombrePadre().isEmpty()
                                    || manageBeanRCN.getRegistroRCN().getPrimerNombrePadre() == null)
                                    && (manageBeanRCN.getRegistroRCN().getPrimerApellidoPadre().isEmpty()
                                    || manageBeanRCN.getRegistroRCN().getPrimerApellidoPadre() == null)
                                    && manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadPadre() == null) {
                                pestaniaProxima = event.getOldStep();
                                manageBeanRCN.setNumeroActual(2);
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("goToTop();");
                            } 
                        }
                        if ((manageBeanRCN.getRegistroRCN().getPrimerNombreMadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimerApellidoMadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadMadre() == null)
                                && (manageBeanRCN.getRegistroRCN().getPrimerNombrePadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimerApellidoPadre().isEmpty()
                                || manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadPadre() == null)) {
                            pestaniaProxima = event.getOldStep();
                            manageBeanRCN.setNumeroActual(2);
                            super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                    "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("goToTop();");
                        }
                        if ((manageBeanRCN.getRegistroRCN().getNumDocIdentidadMadre() != null
                                    || !manageBeanRCN.getRegistroRCN().getPrimerNombreMadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getPrimerApellidoMadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getSegundoNombreMadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre().isEmpty()
                                    || manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadMadre() != null
                                    || manageBeanRCN.getRegistroRCN().getSegundaNacionalidadMadre() != null)
                                    && (manageBeanRCN.getRegistroRCN().getNumeroDocIdentidadPadre() != null
                                    || !manageBeanRCN.getRegistroRCN().getPrimerNombrePadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getSegundoNombrePadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getPrimerApellidoPadre().isEmpty()
                                    || !manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre().isEmpty()
                                    || manageBeanRCN.getRegistroRCN().getPrimeraNacionalidadPadre() != null
                                    || manageBeanRCN.getRegistroRCN().getSegundaNacionalidadPadre() != null)) {
                                pestaniaProxima = event.getOldStep();
                                manageBeanRCN.getRegistroRCN().setClaseDocIdentidadMadre(null);
                                manageBeanRCN.getRegistroRCN().setClaseDocIdentidadPadre(null);
                                manageBeanRCN.getRegistroRCN().setNumDocIdentidadMadre(null);
                                manageBeanRCN.getRegistroRCN().setNumeroDocIdentidadPadre(null);
                                super.limpiarDatosMadre();
                                super.limpiarDatosPadre();
                                actualizarElementosMadre();
                                actualizarElementosPadre();
                                manageBeanRCN.setNumeroActual(2);
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("goToTop();");
                            }
                    }else if(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO")
                            .equals(String.valueOf(manageBeanRCN.getRegistroRCN().getTipoFiliacion().getCodTipoFiliacion()))){
                        manageBeanRCN.setBloquearNumDocumentoPadre(false);
                        manageBeanRCN.setBloquearNacionalidadPadre(false);
                        manageBeanRCN.setBloquearNacionalidad2Padre(false);
                        manageBeanRCN.setBloquearNombresPadre(false);
                        manageBeanRCN.setRequeridoDatosPadre(true);
                        manageBeanRCN.setBloquearNumDocumentoMadre(false);
                        manageBeanRCN.setBloquearNacionalidadMadre(false);
                        manageBeanRCN.setBloquearNacionalidad2Madre(false);
                        manageBeanRCN.setBloquearNombresMadre(false);
                        manageBeanRCN.setRequeridoDatosMadre(true);
                        super.actualizarElementosMadre();
                        super.actualizarElementosPadre();
                    }
                }
                // HU-91 Fin
                break;
            case "denunciante":
                
                if (manageBeanRCN.getRegistroRCN().getParticulaDeclarante() == null || manageBeanRCN.getRegistroRCN().getParticulaDeclarante().equals("")) {
                    manageBeanRCN.getRegistroRCN().setParticulaDeclarante("0");
                }
                //Método que recupera las Notas que ya estan cargadas en el registro.
                if(cargarNotasGrabadas)recuperarNotasGrabadas();
                break;
            case "documentoPresentado":
                if (manageBeanRCN.getRegistroRCN().getParticulaTestigo1() == null || manageBeanRCN.getRegistroRCN().getParticulaTestigo1().equals("")) {
                    manageBeanRCN.getRegistroRCN().setParticulaTestigo1("0");
                }
                if (manageBeanRCN.getRegistroRCN().getParticulaTestigo2() == null || manageBeanRCN.getRegistroRCN().getParticulaTestigo2().equals("")) {
                    manageBeanRCN.getRegistroRCN().setParticulaTestigo2("0");
                }
                if ("notas".equals(pestaniaProxima)) {
                    if (!validarTestigos()) {
                        pestaniaProxima = event.getOldStep();
                        manageBeanRCN.setBotonSiguienteAjax(true);
                    } else {
                        if (!validarTipoYDocumentoInscrito("testigos") || limpiarTipoDocAntecedente(manageBeanRCN.getRegistroRCN().getTipoDocAntecedente())) {
                            pestaniaProxima = event.getOldStep();
                            manageBeanRCN.setBotonSiguienteAjax(true);
                        }
                    }
                }
                if (!manageBeanRCN.getRegistroRCN().getTipoDocAntecedente().equals(documentoAntenteSeleccionado)) {
                    limpiarSeleccionNotas();
                }
                break;
            case "notas":

                if (manageBeanRCN.getListadoNotasDTO()!=null && !manageBeanRCN.getListadoNotasDTO().isEmpty()) {
                    for (NotasRCNDTO notasRCNDTO : manageBeanRCN.getListadoNotasDTO()) {
                        if (notasRCNDTO.isSeleccionado()) {
                            manageBeanRCN.getListadoNotas().add(notasRCNDTO.getNota());
                        }
                    }
                    if ('J' == manageBeanRCN.getRegistroRCN().getTipoDeclarante().charValue() && !manageBeanRCN.getDesJuridico().equals("")) {
                        NotasRCNDTO n = new NotasRCNDTO();
                        Notas note = new Notas();
                        note.setDescripcionNota(manageBeanRCN.getDesJuridico());

                        note.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                        note.setDescripcionUsuario(manageBeanRCN.getRegistroRCN().getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + manageBeanRCN.getDesJuridico());
                        note.setTieneFirma(true);
                        n.setNota(note);
                        manageBeanRCN.getListadoNotas().add(note);
                    }
                    
                    if (textoValido(manageBeanRCN.getDescDocAntecedente())) {
                        Notas n = new Notas();
                        n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                        n.setDescripcionUsuario(manageBeanRCN.getRegistroRCN().getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + manageBeanRCN.getDescDocAntecedente());
                        n.setTieneFirma(true);
                        manageBeanRCN.getListadoNotas().add(n);
                    }
                    
                    manageBeanRCN.getRegistroRCN().setNotas(NotaParser.notaToString(manageBeanRCN.getListadoNotas()));
                    manageBeanRCN.getRegistroRCN().setNotasIRG(NotaParser.notaToStringIRG(manageBeanRCN.getListadoNotas()));
                    manageBeanRCN.getListadoNotas().clear();
                }
                if ("documentoPresentado".equals(pestaniaProxima)) {
                    manageBeanRCN.setNumeroActual(4);
                    manageBeanRCN.setTextoBotonSiguiente("S - Siguiente");
                }
                if ("borrador".equals(pestaniaProxima)) {
                    manageBeanRCN.setNumeroActual(6);
                    manageBeanRCN.setTextoBotonSiguiente(manageBeanRCN.getCONTINUAR_GRAB_GUARDAR_TEXTO());
                    manageBeanRCN.setTeclaAccesoBotonSiguiente("G");
                    mostrarBorrador(true);
                }
                break;
            case "borrador":
                if (this.actualizar()) {
                    pestaniaProxima = event.getNewStep();
                } else {
                    setContinuarGrabar(false);
                    if ("imprimirBorrador".equals(pestaniaProxima)) {
                        pestaniaProxima = event.getOldStep();
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("mostrarModal3();");
                    }
                }
                manageBeanRCN.setTextoBotonSiguiente("S - Siguiente");
                manageBeanRCN.setTeclaAccesoBotonSiguiente("S");
                if ("notas".equals(pestaniaProxima)) {
                    manageBeanRCN.setNumeroActual(5);
                }
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    manageBeanRCN.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    manageBeanRCN.setNumeroActual(7);
                } else {
                    if ("libroVarios".equals(pestaniaProxima)) {
                        manageBeanRCN.setNumeroActual(7);
                        recuperarLibroVarios();
                    }
                }
                break;
            case "libroVarios":
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    manageBeanRCN.setCancelarMensaje(mensajes.getString("alert.salida2"));
                    manageBeanRCN.setNumeroActual(8);
                    manageBeanRCN.actualizarRegistro(consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                    if (manageBeanRCN.getLibroVariosDTO().getLibroVarios() != null
                            && manageBeanRCN.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        this.confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    } else {
                        manageBeanRCN.confirmacionImpresion();
                    }
                }
                break;
            case "imprimirBorrador":
                if (manageBeanRCN.getImpresionExitosa() == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;
        }
        LOG.log(Level.INFO, "Edición Expedir RCN " + pestaniaActual + "->", pestaniaProxima);
        if ("oficinaRegistro".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        manageBeanRCN.setPestania(pestaniaProxima);
        //Modifica el número de pestañas en función de si se activa o no el libro de varios
        manageBeanRCN.setNumeroPestanias(manageBeanRCN.isActivaLibroVarios() ? 8 : 7);
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:pasos1",
                "formularioRCN:pasos2",
                "formularioRCN:siguienteButtonGroupArriba",
                "formularioRCN:siguienteButtonGroupAbajo",
                "formularioRCN:headerDiv",
                "formularioRCN:botonFinalizarAbajo",
                "formularioRCN:botonFinalizarArriba",
                "formularioRCN:cancelarButton",
                "formularioRCN:anteriorButtonArriba",
                "formularioRCN:anteriorButtonAbajo"));

        //HU-91 Inicio
        if (pestaniaProxima.equals("oficinaRegistro")) {
            super.actualizarElementosOficina();
        } else if (pestaniaProxima.equals("datosNacimiento")) {
            super.actualizarElementosNacimiento();
        } else if (pestaniaProxima.equals("denunciante")) {
            super.actualizarElementosDeclarante();
        } else if (pestaniaProxima.equals("documentoPresentado")) {
            super.actualizarElementosDocumentoAntecedente();
        }
        //HU-91 Fin
        RequestContext.getCurrentInstance().execute("componentUtils.controlTabkey()");   
        return pestaniaProxima;
    }
    /**
     * Método que obtiene los datos del registro seleccionado.
     */
    public void recuperarDatos() {
        manageBeanRCN.pasarParametros();
        Rcn rcnEdisionSeriales = (Rcn) super.getFromSession("EdicionSerialRC");
        if (rcnEdisionSeriales != null) {
            manageBeanRCN.setRegistroRCN(rcnEdisionSeriales);
            super.setRegistroRCN(rcnEdisionSeriales);
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("EdicionSerialRC");
            documentoAntenteSeleccionado = manageBeanRCN.getRegistroRCN().getTipoDocAntecedente();
            if (prepararDatos) {
                this.prepararDatos();
            }
        }
    }
    
    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas, además obtiene el departamento y municipio del inscrito.
     */
    private void prepararDatos() {
        try {
            if (manageBeanRCN.getRegistroRCN().getPaisNacimientoInscrito() != null
                    && !Utilidades.isEmptyOrNullable(manageBeanRCN.getRegistroRCN().getPaisNacimientoInscrito().getDescripcion())) {
                if (manageBeanRCN.getRegistroRCN().getPaisNacimientoInscrito().getTieneDpto()) {
                    manageBeanRCN.setListadoDepartamentos(getDepartamentoEdicion().findEntity("Depto.findByColombia", null));
                } else {
                    manageBeanRCN.setListadoDepartamentos(getDepartamentoEdicion().findEntity("Depto.findByExterior", null));
                }
                if (manageBeanRCN.getRegistroRCN().getDeptoNacimientoInscrito() != null) {
                    Map<String, Object> tipoDocumentosParam = new HashMap<>();
                    tipoDocumentosParam.put("pais", manageBeanRCN.getRegistroRCN().getPaisNacimientoInscrito());
                    tipoDocumentosParam.put("depto", manageBeanRCN.getRegistroRCN().getDeptoNacimientoInscrito());
                    manageBeanRCN.setListadoMunicipios(getMunicipioEdicion().findEntity("Mpio.findByPaisDepto", tipoDocumentosParam));
                }
            }
            if (manageBeanRCN.getRegistroRCN().getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL.charAt(0))) {
                manageBeanRCN.setDenuncianteJuridico(false);
                manageBeanRCN.setDenuncianteNatural(true);
            }
            if (manageBeanRCN.getRegistroRCN().getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO.charAt(0))) {
                manageBeanRCN.setDenuncianteJuridico(true);
                manageBeanRCN.setDenuncianteNatural(false);
            }
            //Muestra las  notas.
            ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null,
                        manageBeanRCN.getRegistroRCN().getTipoDocAntecedente());
                manageBeanRCN.mostrarNotas(changeEvent);
            //Obtiene las notas
            List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas()));
            NotasDTO listaNotasMostrar = new NotasDTO();
            listaNotasMostrar.getListNotasDTO(listaTemporal);
            //Se asigna valor a las notas recuperadas a la tabla de notas.
            listaTemporal.forEach(nota -> {
                manageBeanRCN.getListadoNotasDTO().forEach(notaDTO -> {
                    if (nota.getCodNota().equals(notaDTO.getNota().getCodNota())) {
                        notaDTO.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                        notaDTO.setSeleccionado(true);
                    }
                });

            });
            
            RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:pestananotas"));
            //Alista los campos de descripción de documento antecedente y descripción declarante jurídico. 
            NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas())
                    .forEach(nota -> {
                        //Alista el campo de descripción de documento antecedente.
                        manageBeanRCN.getListadoTipoDocAntecentes().forEach(antecedentesDoc -> {
                            String valorBuscar = antecedentesDoc.getCodTipoDocAntecedente() + " - ";
                            if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                                manageBeanRCN.setDescDocAntecedente(nota.getDescripcionUsuario().substring(5));
                            }
                        });
                        //Alista el campos de descripción declarante jurídico.
                        manageBeanRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                            String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                            if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                                manageBeanRCN.setDesJuridico(nota.getDescripcionUsuario().substring(6));
                            }
                        });
                    });

            prepararDatos = false;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    /**
     * Recupera las notas que se encuentran en el registro Expedido en RCN para
     * mostrarlas en la vista
     */
    private void recuperarNotasGrabadas() {
        try {
            List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas()));
            if (!listaTemporal.isEmpty() && listaTemporal != null) {
                NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas()).forEach(nota -> {
                    //Se excluye nota de descripción documento antecedente.
                    manageBeanRCN.getListadoTipoDocAntecentes().forEach(antecedentesDoc -> {
                        String valorBuscar = antecedentesDoc.getCodTipoDocAntecedente() + " - ";
                        if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                            listaTemporal.remove(nota);
                        }
                    });
                    //Se excluye nota de descripción declarante jurídico.
                    manageBeanRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                        String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                        if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                            listaTemporal.remove(nota);
                        }
                    });
                });
                //Llena lista de notas
                super.validacionSobreTipoFiliacion(manageBeanRCN.getRegistroRCN());
                ValueChangeEvent changeEvent = new ValueChangeEvent(new UISelectItems(), null,
                        manageBeanRCN.getRegistroRCN().getTipoDocAntecedente());
                manageBeanRCN.mostrarNotas(changeEvent);

                //Se asigna valor a las notas recuperadas a la tabla de notas.
                if (manageBeanRCN.getListadoNotasDTO() != null) {
                    //Obtiene la lista temporal.
                    NotasDTO listaNotasMostrar = new NotasDTO();
                    listaNotasMostrar.getListNotasDTO(listaTemporal);
                    listaTemporal.forEach(nota -> {
                        manageBeanRCN.getListadoNotasDTO().forEach(notaDTO -> {
                            if (nota.getCodNota().equals(notaDTO.getNota().getCodNota())) {
                                notaDTO.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                                notaDTO.setSeleccionado(true);
                            }
                        });
                    });
                    //Muestra la pestaña de libro de varios.
                    manageBeanRCN.validarVistaLibroVarios();
                }
            }
            //Bloquea la selección de libro de varios.
            if (manageBeanRCN.isActivaLibroVarios()) {
                for (int i = 0; i < manageBeanRCN.getListadoNotasDTO().size(); i++) {
                    if (manageBeanRCN.getListadoNotasDTO().get(i).getNota().getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                        manageBeanRCN.getListadoNotasDTO().get(i).setHabilitadoCheck(true);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
        }
        cargarNotasGrabadas = false;
    }
    /**
     * Se encarga de recuperar la información del libro de varios
     * para el registro Edición Expedir RCN. 
     */
    private void recuperarLibroVarios(){
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios =  daolibroVarios.findQuery("LibroVarios.findByIdRcx", 
                new String[] {"idRcx"}, manageBeanRCN.getRegistroRCN().getIdRCN());
        if(listaLibroVarios.isEmpty() ){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty()){
            libroVariosEdicion = listaLibroVarios.get(0);
            manageBeanRCN.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            manageBeanRCN.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            manageBeanRCN.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg()!=null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            manageBeanRCN.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() !=null ? listaLibroVarios.get(0).getNumDocReg() : null);
            manageBeanRCN.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg()!=null ? listaLibroVarios.get(0).getFecDocReg() : null);
            manageBeanRCN.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() !=null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            manageBeanRCN.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            manageBeanRCN.getLibroVariosDTO().setInfoObservaciones(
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

        String fecha = Optional.ofNullable(manageBeanRCN.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        manageBeanRCN.getLibroVariosDTO().setErroresValidacion(
                manageBeanRCN.getLibroVariosService().validarDocumentoRegistrado(
                        manageBeanRCN.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        manageBeanRCN.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        manageBeanRCN.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (manageBeanRCN.isActivaLibroVarios() && !manageBeanRCN.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(manageBeanRCN.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = manageBeanRCN.getLibroVariosService().actualizarRcn(manageBeanRCN.getLibroVariosDTO());
                if (registroActualizado) {
                    manageBeanRCN.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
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
     * Método para truncar el texto del campo textArea con longitud de 500 caracteres
     * @param texto texto a modificar
     * @return texto modificado
     */
    private String truncarTexto(String texto){
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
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
            libroVariosEdicion.setClaseDocDeclarante(libroVariosDTO.getRegistroRcn().getClaseDocIdentidadDeclarante());
            libroVariosEdicion.setNumDocDeclarante(libroVariosDTO.getRegistroRcn().getNumDocIdentidadDeclarante());
            libroVariosEdicion.setNombre1Declarante(libroVariosDTO.getRegistroRcn().getPrimerNombreDeclarante());
            libroVariosEdicion.setNombre2Declarante(libroVariosDTO.getRegistroRcn().getSegundoNombreDeclarante());
            libroVariosEdicion.setApellido1Declarante(libroVariosDTO.getRegistroRcn().getPrimerApellidoDeclarante());
            libroVariosEdicion.setApellido2Declarante(libroVariosDTO.getRegistroRcn().getSegundoNombreDeclarante());
            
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
     * Limpia la tabla de las notas al momento de cambiar
     * el tipo de documento presentado de lo contrario 
     * mantiene las notas del registro.
     */
    private void limpiarSeleccionNotas() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas()));
        
        if (!listaTemporal.isEmpty() && manageBeanRCN.getListadoNotasDTO() != null) {
            NotaParser.stringToNotas(manageBeanRCN.getRegistroRCN().getNotas()).forEach(nota -> {
                //Se excluye nota de descripción documento antecedente.
                manageBeanRCN.getListadoTipoDocAntecentes().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                manageBeanRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });
            });
            try {
                super.validacionSobreTipoFiliacion(manageBeanRCN.getRegistroRCN());
            } catch (Exception ex) {
                Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
            }
            //Valida que sea el mismo tipo documento antecente que se obtiene del registro.
            if (!manageBeanRCN.getRegistroRCN().getTipoDocAntecedente().equals(documentoAntenteSeleccionado)) {
                NotasDTO listaNotasMostrar = new NotasDTO();
                listaNotasMostrar.getListNotasDTO(listaTemporal);
                //Se asigna valor a las notas recuperadas a la tabla de notas.
                listaTemporal.forEach(nota -> {
                    manageBeanRCN.getListadoNotasDTO().forEach(notaDTO -> {
                        if (nota.getCodNota().equals(notaDTO.getNota().getCodNota())) {
                            notaDTO.getNota().setDescripcionUsuario("");
                            notaDTO.setSeleccionado(false);
                        }
                    });
                });
                manageBeanRCN.validarVistaLibroVarios();
            }
        }
    }
    /**
     * Se encarga de actualizar los datos del formulario en base de datos.
     * @return actualizado retorna si se actualizo o no el registro.
     */
    public boolean actualizar() {
        LOG.log(Level.INFO, "Edicion de seriales - Actualizacion ExpedirRCN - {0} - Grabaci\u00f3n - Inicia.", super.getUserLogin());
        int item = Integer.parseInt(manageBeanRCN.getParamItem());
        boolean actulizado = false;

        NumDocValidations n = new NumDocValidations(this.locale);

        try {
            manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.FALSE);
            manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.FALSE);
            manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.FALSE);
            manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.FALSE);
            manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.FALSE);

            Rcn rcnInicial = null;//(Rcn) sesion.getAttribute("expRcnValidado");

            if (rcnInicial != null) {
                if (rcnInicial.getPrimerApellidoMadre() != null && !rcnInicial.getPrimerApellidoMadre().isEmpty()
                        && rcnInicial.getPrimerNombreMadre() != null && !rcnInicial.getPrimerNombreMadre().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoMadre().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerApellidoMadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre() == null && !rcnInicial.getSegundoApellidoMadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() == null && manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre() != null && !manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoMadre() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre() != null
                            && !rcnInicial.getSegundoApellidoMadre().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoApellidoMadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreMadre().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerNombreMadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreMadre() == null && !rcnInicial.getSegundoNombreMadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() == null && manageBeanRCN.getRegistroRCN().getSegundoNombreMadre() != null && !manageBeanRCN.getRegistroRCN().getSegundoNombreMadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreMadre() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreMadre() != null
                            && !rcnInicial.getSegundoNombreMadre().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoNombreMadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaMadre() == null && manageBeanRCN.getRegistroRCN().getParticulaMadre() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaMadre().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaMadre() != null && manageBeanRCN.getRegistroRCN().getParticulaMadre() == null)
                            || (rcnInicial.getParticulaMadre() != null && manageBeanRCN.getRegistroRCN().getParticulaMadre() != null && !rcnInicial.getParticulaMadre().equals(manageBeanRCN.getRegistroRCN().getParticulaMadre()))) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresMadre(Boolean.TRUE);
                    }
                }
                /**
                 * Padre
                 */
                if (rcnInicial.getPrimerApellidoPadre() != null && !rcnInicial.getPrimerApellidoPadre().isEmpty()
                        && rcnInicial.getPrimerNombrePadre() != null && !rcnInicial.getPrimerNombrePadre().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoPadre().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerApellidoPadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre() == null && !rcnInicial.getSegundoApellidoPadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() == null && manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre() != null && !manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoPadre() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre() != null
                            && !rcnInicial.getSegundoApellidoPadre().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoApellidoPadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombrePadre().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerNombrePadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() != null && manageBeanRCN.getRegistroRCN().getSegundoNombrePadre() == null && !rcnInicial.getSegundoNombrePadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() == null && manageBeanRCN.getRegistroRCN().getSegundoNombrePadre() != null && !manageBeanRCN.getRegistroRCN().getSegundoNombrePadre().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombrePadre() != null && manageBeanRCN.getRegistroRCN().getSegundoNombrePadre() != null
                            && !rcnInicial.getSegundoNombrePadre().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoNombrePadre())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresPadre(Boolean.TRUE);
                    }
                }

                if (rcnInicial.getPrimerApellidoDeclarante() != null && !rcnInicial.getPrimerApellidoDeclarante().isEmpty()
                        && rcnInicial.getPrimerNombreDeclarante() != null && !rcnInicial.getPrimerNombreDeclarante().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoDeclarante().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerApellidoDeclarante())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoDeclarante() == null && !rcnInicial.getSegundoApellidoDeclarante().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() == null && manageBeanRCN.getRegistroRCN().getSegundoApellidoDeclarante() != null && !manageBeanRCN.getRegistroRCN().getSegundoApellidoDeclarante().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoDeclarante() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoDeclarante() != null
                            && !rcnInicial.getSegundoApellidoDeclarante().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoApellidoDeclarante())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreDeclarante().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerNombreDeclarante())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreDeclarante() == null && !rcnInicial.getSegundoNombreDeclarante().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() == null && manageBeanRCN.getRegistroRCN().getSegundoNombreDeclarante() != null && !manageBeanRCN.getRegistroRCN().getSegundoNombreDeclarante().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreDeclarante() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreDeclarante() != null
                            && !rcnInicial.getSegundoNombreDeclarante().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoNombreDeclarante())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaDeclarante() == null && manageBeanRCN.getRegistroRCN().getParticulaDeclarante() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaDeclarante().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaDeclarante() != null && manageBeanRCN.getRegistroRCN().getParticulaDeclarante() == null)
                            || (rcnInicial.getParticulaDeclarante() != null && manageBeanRCN.getRegistroRCN().getParticulaDeclarante() != null && !rcnInicial.getParticulaDeclarante().equals(manageBeanRCN.getRegistroRCN().getParticulaDeclarante()))) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresDenunciante(Boolean.TRUE);
                    }
                }

                if (rcnInicial.getPrimerApellidoTestigo1() != null && !rcnInicial.getPrimerApellidoTestigo1().isEmpty()
                        && rcnInicial.getPrimerNombreTestigo1() != null && !rcnInicial.getPrimerNombreTestigo1().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoTestigo1().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerApellidoTestigo1())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo1() == null && !rcnInicial.getSegundoApellidoTestigo1().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() == null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo1() != null && !manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo1().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo1() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo1() != null
                            && !rcnInicial.getSegundoApellidoTestigo1().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo1())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreTestigo1().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerNombreTestigo1())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo1() == null && !rcnInicial.getSegundoNombreTestigo1().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() == null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo1() != null && !manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo1().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo1() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo1() != null
                            && !rcnInicial.getSegundoNombreTestigo1().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo1())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaTestigo1() == null && manageBeanRCN.getRegistroRCN().getParticulaTestigo1() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaTestigo1().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaTestigo1() != null && manageBeanRCN.getRegistroRCN().getParticulaTestigo1() == null)
                            || (rcnInicial.getParticulaTestigo1() != null && manageBeanRCN.getRegistroRCN().getParticulaTestigo1() != null && !rcnInicial.getParticulaTestigo1().equals(manageBeanRCN.getRegistroRCN().getParticulaTestigo1()))) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo1(Boolean.TRUE);
                    }
                }

                if (rcnInicial.getPrimerApellidoTestigo2() != null && !rcnInicial.getPrimerApellidoTestigo2().isEmpty()
                        && rcnInicial.getPrimerNombreTestigo2() != null && !rcnInicial.getPrimerNombreTestigo2().isEmpty()) {
                    if (!rcnInicial.getPrimerApellidoTestigo2().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerApellidoTestigo2())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo2() == null && !rcnInicial.getSegundoApellidoTestigo2().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() == null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo2() != null && !manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo2().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoApellidoTestigo2() != null && manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo2() != null
                            && !rcnInicial.getSegundoApellidoTestigo2().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoApellidoTestigo2())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (!rcnInicial.getPrimerNombreTestigo2().trim().equals(manageBeanRCN.getRegistroRCN().getPrimerNombreTestigo2())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo2() == null && !rcnInicial.getSegundoNombreTestigo2().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() == null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo2() != null && !manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo2().trim().isEmpty()) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if (rcnInicial.getSegundoNombreTestigo2() != null && manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo2() != null
                            && !rcnInicial.getSegundoNombreTestigo2().trim().equals(manageBeanRCN.getRegistroRCN().getSegundoNombreTestigo2())) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    } else if ((rcnInicial.getParticulaTestigo2() == null && manageBeanRCN.getRegistroRCN().getParticulaTestigo2() != null /*&& sesion.getAttribute("particula-sv") != null && !rcn.getParticulaTestigo2().equals(sesion.getAttribute("particula-sv").toString())*/)
                            || (rcnInicial.getParticulaTestigo2() != null && manageBeanRCN.getRegistroRCN().getParticulaTestigo2() == null)
                            || (rcnInicial.getParticulaTestigo2() != null && manageBeanRCN.getRegistroRCN().getParticulaTestigo2() != null && !rcnInicial.getParticulaTestigo2().equals(manageBeanRCN.getRegistroRCN().getParticulaTestigo2()))) {
                        manageBeanRCN.getRegistroRCN().setInconsistenciaNombresTestigo2(Boolean.TRUE);
                    }
                }
            }
            //Inscrito
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumeroDocIdentidadInscrito(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadInscrito().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumeroDocIdentidadInscrito()));
            }
            //Padres
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumDocIdentidadMadre(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadMadre().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumDocIdentidadMadre()));
            }
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumeroDocIdentidadPadre(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadPadre().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumeroDocIdentidadPadre()));
            }
            //Denunciante
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadDeclarante() != null && manageBeanRCN.getRegistroRCN().getClaseDocIdentidadDeclarante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumDocIdentidadDeclarante(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadDeclarante().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumDocIdentidadDeclarante()));
            }
            //Testigos
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumDocIdentidadTestigo1(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadTestigo1().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumDocIdentidadTestigo1()));
            }
            if (manageBeanRCN.getRegistroRCN().getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                manageBeanRCN.getRegistroRCN().setNumDocIdentidadTestigo2(n.completarNumDoc(manageBeanRCN.getRegistroRCN().getClaseDocIdentidadTestigo2().getClaseDoc(), manageBeanRCN.getRegistroRCN().getNumDocIdentidadTestigo2()));
            }
            manageBeanRCN.getRegistroRCN().setFechaYHoraGrabacion(new Date());

            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            if (manageBeanRCN.getRegistroRCN().getIdRCN() != null) {
                actulizado = jpaRcn.edit(manageBeanRCN.getRegistroRCN(), manageBeanRCN.getRegistroRCN().getIdRCN());
            }
            if (!actulizado) {
                setMsgResultado(jpaRcn.getMsgString());
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            actulizado = false;
        }

        return actulizado;
    }
    /**
     * Obtiene parametros de ManageBeanRCN.
     * @return manageBeanRCN Obtiene los parámetros y métodos del Bean.
     */
    public ManageBeanRCN getManageBeanRCN() {
        return manageBeanRCN;
    }
    /**
     * Almacena los datos del manageBeanRCN.
     * @param manageBeanRCN Almacena los datos del Bean.
     */
    public void setManageBeanRCN(ManageBeanRCN manageBeanRCN) {
        this.manageBeanRCN = manageBeanRCN;
    }
    /**
     * Establece el mensaje del resultado.
     * @param msgResultado El mensaje a establecer.
     */
    public void setMsgResultado(String msgResultado) {
        this.msgResultado = msgResultado;
    }
    /**
     * Obtienen el departamento de edición.
     * @return departamentoEdicion departamento inscrito.
     */
    public JpaGenericController<Depto> getDepartamentoEdicion() {
        return departamentoEdicion;
    }
    /**
     * Obtiene el departamento de la edición.
     * @param departamentoEdicion departamento inscrito. 
     */
    public void setDepartamentoEdicion(JpaGenericController<Depto> departamentoEdicion) {
        this.departamentoEdicion = departamentoEdicion;
    }
    /**
     * Obtiene el municipio de la edición.
     * @return municipioEdicion municipio inscrito.
     */
    public JpaGenericController<Mpio> getMunicipioEdicion() {
        return municipioEdicion;
    }
    /**
     * Obtiene el municipio de la edición.
     * @param municipioEdicion  municipio edicion.
     */
    public void setMunicipioEdicion(JpaGenericController<Mpio> municipioEdicion) {
        this.municipioEdicion = municipioEdicion;
    }
 
}
