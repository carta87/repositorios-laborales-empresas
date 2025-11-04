package co.gov.rnec.srcw.business.beans;

import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.primefaces.context.RequestContext;
import org.primefaces.event.TabChangeEvent;

import co.gov.rnec.srcw.business.dto.AniDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.fachadas.FachadaSRCW;
import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
import co.gov.rnec.srcw.business.impresion.CtrlImpresionBorrador;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.IObservacionesDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ObservacionesDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.ViewOficina;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_ON;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.FileJasperReportsHelper;
import co.gov.rnec.srcw.utilities.NotaParser;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;

/**
 * Bean que controla el jsf de consulta de sierales
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crean las variables claseDoc, stringClaseDoc, listaClaseDocPost, renderClaseDoc</li>
 * <li>Se crea el método {@link #setClaseDocRcx() setClaseDocRcx}</li>
 * <li>Se crea el método {@link #cargarTiposDocumento() cargarTiposDocumento}</li>
 * <li>Se crea el método {@link #validarFechaDeInscripcionMatrimonio() validarFechaDeInscripcionMatrimonio}</li>
 * <li>Se crean las constantes INGRESE_SERIAL, REGISTROS_ENCONTRADOS, REGISTROS_NO_ENCONTRADOS.</li>
 * </ul>
 * <p>José Polo - 2017-11-20.</p>
 * 
 * <p>Modificacion</p>
 * <p>Se elimina la propiedad (name = &quot;consultaSerialesBeans&quot;) de la etiqueta
 * ManagedBean</p>
 * <p>Jose Polo - 26/10/2018</p>
 * 
 * @author Mauricio Tascon
 */
@ManagedBean
@ViewScoped

public class ConsultaSerialesBeans implements Serializable {

    /**
     * Serial
     */
    private static final long serialVersionUID = 11000011L;
    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(ConsultaSerialesBeans.class.getName());
    
    private static String INGRESE_SERIAL = "Debe ingresar el serial del registro";
    private static String REGISTROS_ENCONTRADOS = "Se encontraron registros";
    private static String REGISTROS_NO_ENCONTRADOS = "No se encontraron registros";

    /**
     * RCN
     */
    private Rcn rcn;
    /**
     * RcnDTO
     */
    private RcnDTO rcnDTO;
    /**
     * RcdDTO
     */
    private RcdDTO rcdDTO;
    /**
     * RcmDTO
     */
    private RcmDTO rcmDTO;
    /**
     * Rcd
     */
    private Rcd rcd;
    /**
     * Rcm
     */
    private Rcm rcm;
    /**
     * List{@literal <}ObservacionesRCD{@literal >}
     */
    private List<ObservacionesRCD> listObservacionesRCD;
    /**
     * List{@literal <}ObservacionesRCM{@literal >}
     */
    private List<ObservacionesRCM> listObservacionesRCM;
    /**
     * List{@literal <}ObservacionesRCN{@literal >}
     */
    private List<ObservacionesRCN> listObservacionesRCN;
    /**
     * IFachadaSRCW
     */
    private IFachadaSRCW fachada;
    // Avanza entre pestanas
    private int activeSiguiente;

    // Retrocede entre pestanas
    private int activeAnterior;
    /**
     * List{@literal <}RcnDTO{@literal >}
     */
    private List<RcnDTO> listImplicado;
    /**
     * List{@literal <}RcdDTO{@literal >}
     */
    private List<RcdDTO> listImplicadoRcdPorHistorialDeRegistro = null;
    /**
     * List{@literal <}RcmDTO{@literal >}
     */
    private List<RcmDTO> listImplicadoRcmPorHistorialDeRegistroDelContrayente = null;
    /**
     * List{@literal <}RcmDTO{@literal >}
     */
    private List<RcmDTO> listImplicadoRcmPorHistorialDeRegistroDeLaContrayente = null;
    /**
     * List{@literal <}RcnDTO{@literal >}
     */
    private List<RcnDTO> listImplicadoRcnPorHistorialDeRegistro = null;
    /**
     * List{@literal <}RcnDTO{@literal >}
     */
    private List<RcnDTO> listImplicadoRcnPorHistorialDeRegistroMadre = null;
    /**
     * List{@literal <}RcnDTO{@literal >}
     */
    private List<RcnDTO> listImplicadoRcnPorHistorialDeRegistroPadre = null;
    /**
     * List{@literal <}RcnDTO{@literal >}
     */
    private List<RcnDTO> listImplicadoRcnPorHistorialDeRegistroPadres = null;
    /**
     * Ani
     */
    private Ani ani;
    /**
     * AniDTO
     */
    private AniDTO aniDTO;
    /**
     * List{@literal <}RcdDTO{@literal >}
     */
    private List<RcdDTO> listImplicadoRCD = null;
    /**
     * List{@literal <}RcmDTO{@literal >}
     */
    private List<RcmDTO> listImplicadoRCM = null;
    /**
     * List{@literal <}Oficina{@literal >}
     */
    private List<Oficina> listComparar;
    /**
     * List{@literal <}ViewOficina{@literal >}
     */
    private List<ViewOficina> listTodasOficinas;
    /**
     * RcmDTO
     */
    private RcmDTO rcmSelected;
    /**
     * RcmDTO
     */
    private RcmDTO rcmSelected2;
    /**
     * RcnDTO
     */
    private RcnDTO rcnSelected;
    /**
     * RcdDTO
     */
    private RcdDTO rcdSelected;

    /**
     * Lista que Obtiene la busqueda del metodo buscarNAFS
     */
    private List<RcdDTO> listNAFSRCD = null;

    /**
     * Lista que Obtiene la busqueda del metodo buscarNAFS
     */
    private List<RcmDTO> listNAFSRCM = null;

    /**
     * Lista que Obtiene la busqueda del metodo buscarNAFS
     */
    private List<RcnDTO> listNAFSRCN = null;

    /**
     * Lista que obtiene la busqueda del metodo validarRegistroExpedido
     */
    private List<RcnDTO> listExpedidoInscrito = null;

    /**
     * Lista que obtiene la busqueda del metodo
     * validarRegistroExpedidoPorSerialRCD
     */
    private List<RcdDTO> listExpedidoInscritoRCD = null;

    /**
     * Lista que obtiene la busqueda del metodo
     * validarRegistroExpedidoPorSerialRCM
     */
    private List<RcmDTO> listExpedidoInscritoRCM = null;
    /**
     * ViewOficina
     */
    private ViewOficina selectOficina;
    /**
     * Oficinaantiguo
     */
    private Oficinaantiguo oficinaAntigua;
    /**
     * Oficina
     */
    private Oficina compararOficinas;
    /**
     * IOficinaAntiguaDao
     */
    private IOficinaAntiguaDao ofinaAntiguaDao;
    /**
     * opciones
     */
    private String opciones;
    /**
     * opcionesNAFS
     */
    private String opcionesNAFS;
    /**
     * opcionesSerial
     */
    private String opcionesSerial;
    /**
     * mantenerOpcion
     */
    private String mantenerOpcion;
    /**
     * mantenerOpcionNAFS
     */
    private String mantenerOpcionNAFS;
    /**
     * mantenerOpcionSerial
     */
    private String mantenerOpcionSerial;
    /**
     * sexo
     */
    private String sexo;
    /**
     * fechaInscripcion
     */
    private FechaInvalidaDataModel fechaInscripcion;
    /**
     * fechaCelebracionMatrimonio
     */
    private FechaInvalidaDataModel fechaCelebracionMatrimonio;
    /**
     * fechaDefuncion
     */
    private FechaInvalidaDataModel fechaDefuncion;
    /**
     * renderNumeroDocumentoInscritoPorRcmContrayente
     */
    private Boolean renderNumeroDocumentoInscritoPorRcmContrayente = false;
    /**
     * renderNumeroDocumentoInscritoPorRcmDeLaContrayente
     */
    private Boolean renderNumeroDocumentoInscritoPorRcmDeLaContrayente = false;
    /**
     * renderNumeroDocumentoInscritoPorRcd
     */
    private Boolean renderNumeroDocumentoInscritoPorRcd = false;
    /**
     * renderNumeroDocumentoInscritoPorRcn
     */
    private Boolean renderNumeroDocumentoInscritoPorRcn = false;
    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * por Serial y fecha de Inscripcion
     */
    private Boolean renderedRegistroExpedido = false;

    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * por Serial y fecha de Inscripcion de un RCD
     */
    private Boolean renderedRegistroExpedidoRCD = false;

    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * por Serial y fecha de Inscripcion de un RCM
     */
    private Boolean renderedRegistroExpedidoRCM = false;
    /**
     * renderedOpciones
     */
    private Boolean renderedOpciones = false;

    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * NAFS
     */
    private Boolean renderedNAFSRCD = false;
    /**
     * renderedNAFSRCM
     */
    private Boolean renderedNAFSRCM = false;
    /**
     * renderedNAFSRCN
     */
    private Boolean renderedNAFSRCN = false;
    /**
     * renderedAni
     */
    private Boolean renderedAni = false;
    /**
     * renderedPorHistorialDeRegistro
     */
    private Boolean renderedPorHistorialDeRegistro = false;
    /**
     * renderedPorHistorialDeRegistroPadres
     */
    private Boolean renderedPorHistorialDeRegistroPadres = false;
    /**
     * renderedPorHistorialDeRegistroRCD
     */
    private Boolean renderedPorHistorialDeRegistroRCD = false;
    /**
     * renderedPorHistorialDeRegistroRCMDelContrayente
     */
    private Boolean renderedPorHistorialDeRegistroRCMDelContrayente = false;
    /**
     * renderedPorHistorialDeRegistroRCMDeLaContrayente
     */
    private Boolean renderedPorHistorialDeRegistroRCMDeLaContrayente = false;
    /**
     * renderedPorHistorialDeRegistroRCN
     */
    private Boolean renderedPorHistorialDeRegistroRCN = false;
    /**
     * message
     */
    private FacesMessage message;

    /**
     * Almacena la clase del documento
     */
    private ClaseDoc claseDoc;

    /**
     * Almacena el string que representa el tipo de documento seleccionado
     */
    private String stringClaseDoc;
    /**
     * Lista de tipos de documentos
     */
    private List<ClaseDoc> listaClaseDocPost;

    private boolean renderClaseDoc;

    private boolean renderlistaDatosPersonalesRcmContrayente;

    /**
     * Inicializa todos los objetos de la clase
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se añade la opción de mostrar la clase de documento en las consultas
     * por número de documento de rcd y rcm cuando el web service este activo.</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     */
    @PostConstruct
    public void init() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        rcn = new Rcn();
        rcd = new Rcd();
        rcm = new Rcm();
        ani = new Ani();
        rcdDTO = new RcdDTO();
        rcmDTO = new RcmDTO();
        rcnDTO = new RcnDTO();
        ofinaAntiguaDao = new OficinaAntiguaDao();
        fachada = new FachadaSRCW(o, u);
        activeSiguiente = 0;
        activeAnterior = 0;
        rcm.setEstadoProceso(new Estados());
        rcm.setCodOficinaRCM(new Oficina());
        rcm.setPaisCelebracion(new Pais());
        rcm.setDeptoCelebracion(new Depto());
        rcm.setMpioCelebracion(new Mpio());

        rcn.setEstadoProceso(new Estados());
        rcn.setSexo(new Sexo());
        rcn.setCodOficina(new Oficina());
        rcn.setPaisNacimientoInscrito(new Pais());
        rcn.setDeptoNacimientoInscrito(new Depto());
        rcn.setMpioNacimientoInscrito(new Mpio());

        rcd.setEstadoProceso(new Estados());
        rcd.setSexo(new Sexo());
        rcd.setCodOficinaRCD(new Oficina());
        rcd.setPaisDefuncion(new Pais());
        rcd.setDeptoDefuncion(new Depto());
        rcd.setMpioDefuncion(new Mpio());
        rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));

        listTodasOficinas = fachada.obtenerTodasOficinas();
        if (rcn.getNumeroDocIdentidadInscrito() != null && !rcn.getNumeroDocIdentidadInscrito().isEmpty()) {
            listImplicado = fachada.validarExistenciaDeUnInscritoPorRcn(rcn.getNumeroDocIdentidadInscrito());
        }
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_ON)) {
            renderClaseDoc = true;
            cargarTiposDocumento();
        } else {
            renderClaseDoc = false;
        }

    }

    /**
     * Método que inicializa los objetos utilizados en la vista
     */
    public void inicializar() {
        rcn = new Rcn();
        rcd = new Rcd();
        rcm = new Rcm();
        rcm.setEstadoProceso(new Estados());
        rcm.setCodOficinaRCM(new Oficina());
        rcm.setPaisCelebracion(new Pais());
        rcm.setDeptoCelebracion(new Depto());
        rcm.setMpioCelebracion(new Mpio());

        rcn.setEstadoProceso(new Estados());
        rcn.setSexo(new Sexo());
        rcn.setCodOficina(new Oficina());
        rcn.setPaisNacimientoInscrito(new Pais());
        rcn.setDeptoNacimientoInscrito(new Depto());
        rcn.setMpioNacimientoInscrito(new Mpio());

        rcd.setEstadoProceso(new Estados());
        rcd.setSexo(new Sexo());
        rcd.setCodOficinaRCD(new Oficina());
        rcd.setPaisDefuncion(new Pais());
        rcd.setDeptoDefuncion(new Depto());
        rcd.setMpioDefuncion(new Mpio());
        rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));
        ani = new Ani();
        rcdDTO = new RcdDTO();
        rcmDTO = new RcmDTO();
        rcnDTO = new RcnDTO();
        listNAFSRCM = new ArrayList<RcmDTO>();
        listNAFSRCN = new ArrayList<RcnDTO>();
        listNAFSRCD = new ArrayList<RcdDTO>();
        listExpedidoInscrito = new ArrayList<RcnDTO>();
        listExpedidoInscritoRCD = new ArrayList<RcdDTO>();
        listExpedidoInscritoRCM = new ArrayList<RcmDTO>();
        listImplicadoRCD = new ArrayList<RcdDTO>();
        listImplicadoRCM = new ArrayList<RcmDTO>();
        listImplicado = new ArrayList<RcnDTO>();
        selectOficina = new ViewOficina();

    }

    /**
     * Metodo que actua como escuchador cada vez que se cambia de tab en la
     * interfaz gráfica
     *
     * @param evt
     */
    public void tabChangeListenerConsultaRegistroCivil(TabChangeEvent evt) {

        switch (activeAnterior) {
            case 0:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 1:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 2:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 3:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;
        }

    }

    /**
     * mostrarMensajeError
     *
     * @param mensaje
     */
    public void mostrarMensajeError(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Error", mensaje));
    }

    /**
     * mostrarMensajeError
     *
     * @param idComponente
     * @param mensaje
     */
    public void mostrarMensajeError(String idComponente, String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(idComponente, new FacesMessage(
                FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    /**
     * mostrarMensajeInformacion
     *
     * @param mensaje
     */
    public void mostrarMensajeInformacion(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Informacion", mensaje));
    }

    /**
     * validarFechaInscripcionPorSerial
     */
    public void validarFechaInscripcionPorSerial() {
        rcn.setFechaInscripcion(null);

        if (fechaInscripcion != null) {
            rcn.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (fechaInscripcion.getFechaString() != null) {
                if (fechaInscripcion.getFechaString().length() <= 20) {
                    rcn.setFechaInscripcionINV(fechaInscripcion
                            .getFechaString());
                }
            }
        }
    }

    /**
     * validarFechaDefuncion
     */
    public void validarFechaDefuncion() {
        String msg = null;
        rcn.setFechaInscripcion(null);

        if (fechaDefuncion != null) {
            rcd.setFechaDefuncion(fechaDefuncion.getFechaDate());
            if (fechaDefuncion.getFechaString() != null) {
                if (fechaDefuncion.getFechaString().length() <= 20) {
                    rcd.setFechaDefuncionINV(fechaDefuncion
                            .getFechaString());
                }
            }
        }
    }

    /**
     * validarFechaDeCelebracionMatrimonio
     */
    public void validarFechaDeCelebracionMatrimonio() {
        String msg = null;
        rcm.setFechaCelebracionMatrimonio(null);

        if (fechaCelebracionMatrimonio != null) {
            rcm.setFechaCelebracionMatrimonio(fechaCelebracionMatrimonio.getFechaDate());
            if (fechaCelebracionMatrimonio.getFechaString() != null) {
                if (fechaCelebracionMatrimonio.getFechaString().length() <= 20) {
                    rcm.setFechaCelebracionMatrimonioINV(fechaCelebracionMatrimonio
                            .getFechaString());
                }
            }
        }
    }

    /**
     * Valida la fecha de inscripción de matrimonio ingresada.
     */
    public void validarFechaDeInscripcionMatrimonio() {
        rcm.setFechaInscripcion(null);

        if (fechaInscripcion != null) {
            rcm.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (fechaInscripcion.getFechaString() != null) {
                if (fechaInscripcion.getFechaString().length() <= 20) {
                    rcm.setFechaInscripcionINV(fechaInscripcion
                            .getFechaString());
                }
            }
        }
    }

    /**
     * Validacio de los campos requeridos
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoSerial(String campo, String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, "Campo Serial es requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de Primer Apellido Para cualquier
     * implicado
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoPrimerApellido(String campo,
            String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente,
                    "Campo Primer Apellido es Requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de PrimerNombre Para cualquier implicado
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoPrimerNombre(String campo,
            String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, "Campo Nombre es Requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Valida la existencia de un inscrito por rcn
     */
    public void validarExistenciaDeUnInscritoPorRcn() {
        String msg = null;

        this.listImplicado = null;
        this.rcnSelected = null;

        if (rcn != null && rcn.getNumeroDocIdentidadInscrito() != null
                && !rcn.getNumeroDocIdentidadInscrito().equals("")) {

            listImplicado = fachada.validarExistenciaDeUnInscritoPorRcn(rcn.getNumeroDocIdentidadInscrito());
            LOG.log(Level.INFO, "Tamaño lista implicado={0}", listImplicado);
            int idTemporal = 0;
            if (listImplicado != null && listImplicado.size() > 0) {
                for (RcnDTO rcnDTO : listImplicado) {
                    rcn.setPrimerApellidoInscrito(rcnDTO.getPrimerApellidoInscrito());
                    rcn.setSegundoApellidoInscrito(rcnDTO.getSegundoApellidoInscrito());
                    rcn.setPrimerNombreInscrito(rcnDTO.getPrimerNombreInscrito());
                    rcn.setSegundoNombreInscrito(rcnDTO.getSegundoNombreInscrito());
                    rcn.setSexo(rcnDTO.getSexo() != null && !rcnDTO.getSexo().isEmpty() ? new Sexo(rcnDTO.getSexo()) : null);
                    rcn.setFechaNacimientoInscrito(rcnDTO.getFechaNacimientoInscrito());
                    rcn.getGrupoSang().getGrupoSangPK().setGrupoSang(rcnDTO.getGrupoSanguineo());
                    rcn.getGrupoSang().getGrupoSangPK().setFactorRh(rcnDTO.getFactorRh());
                    rcn.getPaisNacimientoInscrito().setDescripcion(rcnDTO.getDescPais());;
                    rcn.getDeptoNacimientoInscrito().setDescripcion(rcnDTO.getDescDepto());
                    rcn.getMpioNacimientoInscrito().setDescripcion(rcnDTO.getDescMpio());
                    rcn.setFechaInscripcion(rcnDTO.getFechaInscripcion());
                    if (rcnDTO.getIdRCN() == null) {
                        rcnDTO.setIdRCN(idTemporal--);
                    }
                    break;
                }
                for (RcnDTO rcnDTO : listImplicado) {
                    LOG.log(Level.INFO, "Serial numero {0} del id {1}", new Object[]{rcnDTO.getSerial(), rcnDTO.getIdRCN()});
                }
                renderNumeroDocumentoInscritoPorRcn = true;
                msg = REGISTROS_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
            } else {

                renderNumeroDocumentoInscritoPorRcn = false;
                msg = REGISTROS_NO_ENCONTRADOS;
                mostrarMensajeInformacion(msg);

            }

        } else {
            renderNumeroDocumentoInscritoPorRcn = false;
            msg = REGISTROS_NO_ENCONTRADOS;
            mostrarMensajeInformacion(msg);
        }

    }

    /**
     * validar la existencia de un inscrito por rcd
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se envia la variable stringClaseDoc al llamado del método 
     * fachada.validarExistenciaDeUnInscritoPorRcd</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se cambió la forma de validar si la colección listImplicadoRCD esta vacía 
     * para que use isEmpty().</li>
     * </ul>
     * <p>José Polo - 2017-12-04.</p>
     */
    public void validarExistenciaDeUnInscritoPorRcd() {
        String msg = null;

        this.listImplicadoRCD = null;
        this.rcdSelected = null;

        if (rcd != null && rcd.getNumDocIdentidadFallecido() != null
                && !rcd.getNumDocIdentidadFallecido().equals("")) {
            listImplicadoRCD = fachada.validarExistenciaDeUnInscritoPorRcd(rcd.getNumDocIdentidadFallecido(),
                    stringClaseDoc);

            int idTemporal = 0;

            if (listImplicadoRCD != null && !listImplicadoRCD.isEmpty()) {
                for (RcdDTO r : listImplicadoRCD) {
                    rcd.setSerial(r.getSerial());
                    rcd.setTomo(r.getTomo());
                    rcd.setFolio(r.getFolio());
                    rcd.setApellido1Fallecido(r.getApellido1Fallecido());
                    rcd.setApellido2Fallecido(r.getApellido2Fallecido());
                    rcd.setNombre1Fallecido(r.getNombre1Fallecido());
                    rcd.setNombre2Fallecido(r.getNombre2Fallecido());
                    rcd.setSexo(r.getSexo() != null && !r.getSexo().isEmpty() ? new Sexo(r.getSexo()) : null);
                    rcd.setFechaDefuncion(r.getFechaDefuncion());
                    rcd.getPaisDefuncion().setDescripcion(r.getDescPais());
                    rcd.getDeptoDefuncion().setDescripcion(r.getDescDepto());
                    rcd.getMpioDefuncion().setDescripcion(r.getDescMpio());
                    rcd.setFechaInscripcion(r.getFechaInscripcion());

                    if (r.getIdRCD() == null) {
                        r.setIdRCD(idTemporal--);
                    }

                    break;
                }

                renderNumeroDocumentoInscritoPorRcd = true;
                msg = "Se encontraron registros ";
                mostrarMensajeInformacion(msg);
            } else {
                renderNumeroDocumentoInscritoPorRcd = false;
                msg = "No hay registros";
                mostrarMensajeInformacion(msg);
            }
        } else {
            renderNumeroDocumentoInscritoPorRcd = false;
            msg = "No hay registros";
            mostrarMensajeInformacion(msg);
        }
    }

    /**
     * validar la existencia de un inscrito por rcm
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se envia la variable stringClaseDoc al llamado de los métodos 
     * fachada.validarExistenciaDeUnInscritoPorRcmContrayente y 
     * fachada.validarExistenciaDeUnInscritoPorRcmDeLaContrayente</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se cambió la forma de validar si la colección listImplicadoRCM esta vacía 
     * para que use isEmpty().</li>
     * </ul>
     * <p>José Polo - 2017-12-04.</p>
     */
    public void validarExistenciaDeUnInscritoPorRcm() {
        String msg = null;
        String contrayente = "contrayente";
        String laContrayente = "laContrayente";

        this.listImplicadoRCM = null;
        this.rcmSelected = null;

        if (opciones != null && !opciones.equals("")) {
            if (opciones.equals(contrayente)) {

                if (rcm != null && rcm.getNumDocContrayente() != null
                        && !rcm.getNumDocContrayente().equals("")) {

                    listImplicadoRCM = fachada.validarExistenciaDeUnInscritoPorRcmContrayente(rcm.getNumDocContrayente(),
                            stringClaseDoc);
                    LOG.log(Level.INFO, "listImplicadoRCM:", listImplicadoRCM);
                    int idTemporal = 0;
                    if (listImplicadoRCM != null && !listImplicadoRCM.isEmpty()) {
                        renderlistaDatosPersonalesRcmContrayente = true;
                        for (RcmDTO rcmDTO : listImplicadoRCM) {
                            rcm.setSerial(rcmDTO.getSerial());
                            rcm.setTomo(rcmDTO.getTomo());
                            rcm.setFolio(rcmDTO.getFolio());
                            rcm.setNumDocContrayente(rcmDTO.getNumDocContrayente());
                            rcm.setPrimerApellidoContrayente(rcmDTO.getPrimerApellidoContrayente());
                            rcm.setSegundoApellidoContrayente(rcmDTO.getSegundoApellidoContrayente());
                            rcm.setPrimerNombreContrayente(rcmDTO.getPrimerNombreContrayente());
                            rcm.setSegundoNombreContrayente(rcmDTO.getSegundoNombreContrayente());
                            rcm.setFechaCelebracionMatrimonio(rcmDTO.getFechaCelebracionMatrimonio());
                            rcm.getPaisCelebracion().setDescripcion(rcmDTO.getDescPais());
                            rcm.getDeptoCelebracion().setDescripcion(rcmDTO.getDescDepto());
                            rcm.getMpioCelebracion().setDescripcion(rcmDTO.getDescMpio());
                            if (rcmDTO.getIdRCM() == null) {
                                rcmDTO.setIdRCM(idTemporal--);
                            }
                            break;
                        }

                        renderNumeroDocumentoInscritoPorRcmContrayente = true;
                        msg = "Se encontraron Registros ";
                        mostrarMensajeInformacion(msg);

                    } else {

                        renderNumeroDocumentoInscritoPorRcmContrayente = false;
                        msg = "No Se encontraron Registros por numero del Contrayente";
                        mostrarMensajeInformacion(msg);

                    }

                }

            } else if (opciones.equals(laContrayente)) {

                if (rcm != null && rcm.getNumDocContrayente() != null
                        && !rcm.getNumDocContrayente().equals("")) {

                    listImplicadoRCM = fachada.validarExistenciaDeUnInscritoPorRcmDeLaContrayente(rcm.getNumDocContrayente(),
                            stringClaseDoc);
                    LOG.log(Level.INFO, "listImplicadoRCM:", listImplicadoRCM);
                    int idTemporal = 0;
                    if (listImplicadoRCM != null && !listImplicadoRCM.isEmpty()) {
                        renderlistaDatosPersonalesRcmContrayente = true;
                        for (RcmDTO rcmDTO : listImplicadoRCM) {
                            rcm.setSerial(rcmDTO.getSerial());
                            rcm.setTomo(rcmDTO.getTomo());
                            rcm.setFolio(rcmDTO.getFolio());
                            rcm.setNumDocDeLaContrayente(rcmDTO.getNumDocDeLaContrayente());
                            rcm.setPrimerApellidoDeLaContrayente(rcmDTO.getPrimerApellidoDeLaContrayente());
                            rcm.setSegundoApellidoDeLaContrayente(rcmDTO.getSegundoApellidoDeLaContrayente());
                            rcm.setPrimerNombreDeLaContrayente(rcmDTO.getPrimerNombreDeLaContrayente());
                            rcm.setSegundoNombreDeLaContrayente(rcmDTO.getSegundoNombreDeLaContrayente());
                            rcm.setFechaCelebracionMatrimonio(rcmDTO.getFechaCelebracionMatrimonio());
                            rcm.getPaisCelebracion().setDescripcion(rcmDTO.getDescPais());
                            rcm.getDeptoCelebracion().setDescripcion(rcmDTO.getDescDepto());
                            rcm.getMpioCelebracion().setDescripcion(rcmDTO.getDescMpio());
                            if (rcmDTO.getIdRCM() == null) {
                                rcmDTO.setIdRCM(idTemporal--);
                            }
                            break;
                        }

                        renderNumeroDocumentoInscritoPorRcmDeLaContrayente = true;
                        msg = REGISTROS_ENCONTRADOS;
                        mostrarMensajeInformacion(msg);

                    } else {

                        renderNumeroDocumentoInscritoPorRcmDeLaContrayente = false;
                        msg = "No Se encontraron Registros por número de la Contrayente";
                        mostrarMensajeInformacion(msg);

                    }

                }

            } else {
                msg = "Seleccione una opción";
                mostrarMensajeInformacion(msg);
            }

        } else {
            opciones = mantenerOpcion;
            msg = "Seleccione una opción";
            mostrarMensajeInformacion(msg);
        }

    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" con un estado autorizado Y en las vistas "Vrcn,
     * Vniprcn" con una expresion valio Esta consulto la jalo de la fachadaSRCW
     * y esta a su vez la jala del manejador ManejadorPostGrabacionRCN Las
     * consulta Estan creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
     */
    public void consultarNAFSRCD() {
        rcd.setSexo(new Sexo(sexo));
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean valido = false;

        this.listNAFSRCD = null;
        this.rcdSelected = null;

        validoApellido = (validarCampoRequeridoPrimerApellido(
                rcd.getApellido1Fallecido(),
                "frmOpciones:tvPestanas:idApellido1Fallecido"));
        validoNombre = (validarCampoRequeridoPrimerNombre(
                rcd.getNombre1Fallecido(),
                "frmOpciones:tvPestanas:idNombre1Fallecido"));

        valido = validoApellido && validoNombre && (rcd.getFechaDefuncion() != null);

        try {
            if (valido) {
                listNAFSRCD = new ArrayList<RcdDTO>();

                listNAFSRCD = fachada.buscarPorNAFSRCD(rcd.getApellido1Fallecido(), rcd.getApellido2Fallecido(),
                        rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(),
                        rcd.getFechaDefuncion(), sexo, rcd.getCodOficinaRCD().getCodOficina());

                renderedNAFSRCD = true;
                if (listNAFSRCD == null || listNAFSRCD.isEmpty()) {
                    mostrarMensajeInformacion("No se encontraron registros coincidentes para los criterios de búsqueda");
                }
            } else {
                mostrarMensajeInformacion("Los campos Primer nombre, Primer Apellido y fecha de defunción no pueden estar vacíos");
                renderedNAFSRCD = false;
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion("No se encontraron registros coincidentes para los criterios de búsqueda");
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCM Esta consulta se
     * realiza en la tabla "Rcm" con un estado autorizado Y en la vista "VrcM"
     * con una expresion valio Esta consulto la jalo de la fachadaSRCW y esta a
     * su vez la jala del manejador ManejadorPostGrabacionRCN Las consulta Estan
     * creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
     */
    public void consultarNAFSRCM() {
        boolean valido = (rcm.getPrimerApellidoContrayente() != null && !rcm.getPrimerApellidoContrayente().isEmpty())
                && (rcm.getPrimerNombreContrayente() != null && !rcm.getPrimerNombreContrayente().isEmpty())
                && (rcm.getFechaCelebracionMatrimonio() != null);

        this.listNAFSRCM = null;
        this.rcmSelected = null;

        try {
            if (valido) {
                listNAFSRCM = new ArrayList<RcmDTO>();
                List<RcmDTO> listNAFSRCMTemp = new ArrayList<RcmDTO>();

                listNAFSRCM = fachada.buscarPorNAFSRCMDelContrayente(rcm.getPrimerApellidoContrayente(), rcm.getSegundoApellidoContrayente(),
                        rcm.getPrimerNombreContrayente(), rcm.getSegundoNombreContrayente(),
                        rcm.getFechaCelebracionMatrimonio(), rcm.getCodOficinaRCM().getCodOficina());
                listNAFSRCMTemp = fachada.buscarPorNAFSRCMDeLaContrayente(rcm.getPrimerApellidoContrayente(), rcm.getSegundoApellidoContrayente(),
                        rcm.getPrimerNombreContrayente(), rcm.getSegundoNombreContrayente(),
                        rcm.getFechaCelebracionMatrimonio(), rcm.getCodOficinaRCM().getCodOficina());
                LOG.log(Level.INFO, "listNAFSRCM:{0} -- listNAFSRCMTemp{1}", new Object[]{listNAFSRCM, listNAFSRCMTemp});
                if (listNAFSRCMTemp != null) {
                    listNAFSRCM.addAll(listNAFSRCMTemp);
                }

                renderedNAFSRCM = true;
                if (listNAFSRCM == null || listNAFSRCM.isEmpty()) {
                    mostrarMensajeInformacion("No se encontraron registros coincidentes para los criterios de búsqueda");
                }
            } else {
                renderedNAFSRCM = false;
                mostrarMensajeInformacion("Los campos Primer nombre, Primer Apellido y fecha de celebración no pueden estar vacíos");
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" con un estado autorizado Y en las vistas "Vrcn,
     * Vniprcn" con una expresion valio Esta consulta la jalo de la fachadaSRCW
     * y esta a su vez la jala del manejador ManejadorPostGrabacionRCN Las
     * consulta Estan creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
     */
    public void consultarNAFS() {
        rcn.setSexo(new Sexo(sexo));

        boolean valido = (rcn.getPrimerApellidoInscrito() != null && !rcn.getPrimerApellidoInscrito().isEmpty())
                && (rcn.getPrimerNombreInscrito() != null && !rcn.getPrimerNombreInscrito().isEmpty())
                && (rcn.getFechaNacimientoInscrito() != null);

        this.listNAFSRCN = null;
        this.rcnSelected = null;

        try {
            if (valido) {
                listNAFSRCN = new ArrayList<RcnDTO>();

                listNAFSRCN = fachada.buscarPorNAFSRCN(rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                        rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                        rcn.getFechaNacimientoInscrito(), sexo, rcn.getCodOficina().getCodOficina());

                if (listNAFSRCN == null || listNAFSRCN.isEmpty()) {
                    mostrarMensajeInformacion("No se encontraron registros coincidentes para los criterios de búsqueda");
                }

                renderedNAFSRCN = true;
            } else {
                mostrarMensajeInformacion("Los campos Primer nombre, Primer Apellido y fecha de nacimiento no pueden estar vacíos");
                renderedNAFSRCN = false;
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion("No se encontraron registros coincidentes para los criterios de búsqueda");
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que obtiene valida la existencia de un Inscrito Para un RCN Por
     * Padre y Madre Esta consulta se realiza en la tabla "Rcn" y en las vistas
     * "Vrcn" y "Vniprcn" Esta consulta la jalo de la fachadaSRCW y esta a su
     * vez la jala del manejador ManejadorConsultasSeriales Las consulta Estan
     * creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
     */
    public void consultarHistorialDeRegistroCivil() {
        this.listImplicadoRCD = null;
        this.rcdSelected = null;
        this.listImplicadoRcnPorHistorialDeRegistro = null;
        this.listImplicadoRcnPorHistorialDeRegistroMadre = null;
        this.listImplicadoRcnPorHistorialDeRegistroPadre = null;

        aniDTO = new AniDTO();
        String msg = null;
        if (rcn.getNumeroDocIdentidadInscrito().matches("[0-9]+")) {
            Long numeroDocIdentidad = Long.parseLong(rcn.getNumeroDocIdentidadInscrito());
            try {
                listImplicadoRcnPorHistorialDeRegistro = new ArrayList<RcnDTO>();
                listImplicadoRcdPorHistorialDeRegistro = new ArrayList<RcdDTO>();
                listImplicadoRcmPorHistorialDeRegistroDelContrayente = new ArrayList<RcmDTO>();
                listImplicadoRcmPorHistorialDeRegistroDeLaContrayente = new ArrayList<RcmDTO>();
                listImplicadoRcnPorHistorialDeRegistroPadres = new ArrayList<RcnDTO>();

                aniDTO = fachada.buscarporNuip(numeroDocIdentidad);
                listImplicadoRcdPorHistorialDeRegistro = fachada.validarExistenciaDeUnInscritoPorRcd(rcn.getNumeroDocIdentidadInscrito(),
                        stringClaseDoc);
                listImplicadoRcmPorHistorialDeRegistroDelContrayente = fachada.validarExistenciaDeUnInscritoPorRcmContrayente(rcn.getNumeroDocIdentidadInscrito(), stringClaseDoc);
                listImplicadoRcmPorHistorialDeRegistroDeLaContrayente = fachada.validarExistenciaDeUnInscritoPorRcmDeLaContrayente(rcn.getNumeroDocIdentidadInscrito(),
                        stringClaseDoc);
                listImplicadoRcnPorHistorialDeRegistro = fachada.validarExistenciaDeUnInscritoPorRcn(rcn.getNumeroDocIdentidadInscrito());

                if (IS_WEB_SERVICE_ON_OFF.equals(ClienteWSUtilities.WS_OFF)) {
                    listImplicadoRcnPorHistorialDeRegistroMadre = fachada.validarExistenciaDeUnInscritoPorRcnPorMadre(rcn.getNumeroDocIdentidadInscrito());
                    listImplicadoRcnPorHistorialDeRegistroPadre = fachada.validarExistenciaDeUnInscritoPorRcnPorPadre(rcn.getNumeroDocIdentidadInscrito());
                }

                if (listImplicadoRcnPorHistorialDeRegistroMadre != null && listImplicadoRcnPorHistorialDeRegistroMadre.size() > 0) {
                    listImplicadoRcnPorHistorialDeRegistroPadres.addAll(listImplicadoRcnPorHistorialDeRegistroMadre);
                }
                if (listImplicadoRcnPorHistorialDeRegistroPadre != null && listImplicadoRcnPorHistorialDeRegistroPadre.size() > 0) {
                    listImplicadoRcnPorHistorialDeRegistroPadres.addAll(listImplicadoRcnPorHistorialDeRegistroPadre);
                }

                if ((aniDTO != null && !aniDTO.equals("")) 
                        || (listImplicadoRcdPorHistorialDeRegistro != null && listImplicadoRcdPorHistorialDeRegistro.size() > 0)
                        || (listImplicadoRcmPorHistorialDeRegistroDelContrayente != null && listImplicadoRcmPorHistorialDeRegistroDelContrayente.size() > 0)
                        || (listImplicadoRcmPorHistorialDeRegistroDeLaContrayente != null && listImplicadoRcmPorHistorialDeRegistroDeLaContrayente.size() > 0)
                        || (listImplicadoRcnPorHistorialDeRegistro != null && listImplicadoRcnPorHistorialDeRegistro.size() > 0)
                        || (listImplicadoRcnPorHistorialDeRegistroPadres != null && listImplicadoRcnPorHistorialDeRegistroPadres.size() > 0)) {

                    if (aniDTO != null && !aniDTO.equals("")) {
                        renderedAni = true;
                    } else {
                        renderedAni = false;
                    }

                    if (listImplicadoRcdPorHistorialDeRegistro != null && listImplicadoRcdPorHistorialDeRegistro.size() > 0) {
                        int idRcdTemp = 0;
                        for (RcdDTO rcdDTOTemp : listImplicadoRcdPorHistorialDeRegistro) {
                            if (rcdDTOTemp.getIdRCD() == null) {
                                rcdDTOTemp.setIdRCD(idRcdTemp--);
                            }
                        }
                        renderedPorHistorialDeRegistroRCD = true;
                        msg = "Se encontraron Registros en Registro Civil de Defuncion";
                        mostrarMensajeInformacion(msg);
                    } else {
                        renderedPorHistorialDeRegistroRCD = false;
                    }

                    if (listImplicadoRcmPorHistorialDeRegistroDelContrayente != null && listImplicadoRcmPorHistorialDeRegistroDelContrayente.size() > 0) {
                        renderedPorHistorialDeRegistroRCMDelContrayente = true;
                        msg = "Se encontraron Registros en Registro Civil de Matrimonio por el Contrayente";
                        mostrarMensajeInformacion(msg);
                    } else {
                        renderedPorHistorialDeRegistroRCMDelContrayente = false;
                    }

                    if (listImplicadoRcmPorHistorialDeRegistroDeLaContrayente != null && listImplicadoRcmPorHistorialDeRegistroDeLaContrayente.size() > 0) {
                        renderedPorHistorialDeRegistroRCMDeLaContrayente = true;
                        msg = "Se encontraron Registros en Registro Civil de Matrimonio por la Contrayente";
                        mostrarMensajeInformacion(msg);
                    } else {
                        renderedPorHistorialDeRegistroRCMDeLaContrayente = false;
                    }

                    if (listImplicadoRcnPorHistorialDeRegistro != null && listImplicadoRcnPorHistorialDeRegistro.size() > 0) {
                        renderedPorHistorialDeRegistroRCN = true;
                        msg = "Se encontraron Registros en Registro Civil de Nacimiento";
                        mostrarMensajeInformacion(msg);
                    } else {
                        renderedPorHistorialDeRegistroRCN = false;
                    }

                    if (listImplicadoRcnPorHistorialDeRegistroPadres != null && listImplicadoRcnPorHistorialDeRegistroPadres.size() > 0) {
                        renderedPorHistorialDeRegistroPadres = true;
                        msg = "Se encontraron Registros en Registro Civil de Nacimiento Por los Padres";
                        mostrarMensajeInformacion(msg);
                    } else {
                        renderedPorHistorialDeRegistroPadres = false;
                    }
                } else {
                    renderedAni = false;
                    renderedPorHistorialDeRegistroRCD = false;
                    renderedPorHistorialDeRegistroRCMDelContrayente = false;
                    renderedPorHistorialDeRegistroRCMDeLaContrayente = false;
                    renderedPorHistorialDeRegistroRCN = false;
                    renderedPorHistorialDeRegistroPadres = false;
                    msg = "No se encontraron Registros en ningun Registro Civil";
                    mostrarMensajeInformacion(msg);
                }

            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        } else {
            listImplicadoRcnPorHistorialDeRegistro = new ArrayList<RcnDTO>();
            listImplicadoRcdPorHistorialDeRegistro = new ArrayList<RcdDTO>();
            listImplicadoRcmPorHistorialDeRegistroDelContrayente = new ArrayList<RcmDTO>();
            listImplicadoRcmPorHistorialDeRegistroDeLaContrayente = new ArrayList<RcmDTO>();
            listImplicadoRcnPorHistorialDeRegistroPadres = new ArrayList<RcnDTO>();
            msg = "Debe ingresar un texto de tipo numérico";
            mostrarMensajeInformacion(msg);
        }
    }

    /**
     * Compara si la oficina seleccionada es una oficina antigua Esta busqueda
     * la realiza en la tabla oficinaAntigua por medio del codigo Oficina, si
     * encuentra el codigo en dicha tabla, toma el codigoEquivalente y realiza
     * la busqueda de dicho condigo en el campo codOficina de la tabla Oficina
     * Si lo encuentra emite un mensaje al usuario, indicandle que la oficina
     * seleccionada Esta busqueda la obtine de la fachadaSRCW con los metodos
     * compararOficinasPorId ha sido cambiada por la oficina nueva
     */
    public void compararOficinasPorId() {
        // String codiOficina = null;
        String msg;
        compararOficinas = null;
        listComparar = null;
        
        rcn.getCodOficina().setCodOficina(selectOficina.getCodOficina());
        
        if (selectOficina.getCodOficina() != null && selectOficina.getCodOficina().length() > 0) {
            compararOficinas = fachada.compararOficinasPorId(selectOficina.getCodOficina());
            if (compararOficinas.getCodOficina() != null
                    && !compararOficinas.getCodOficina().equals("")) {
                /**
                 * Consulto la oficina en la tabla OficinaAntigua por medio del
                 * metodo buscarOficinaAntiguaPorIds para obtener su descripcion
                 */
                oficinaAntigua = ofinaAntiguaDao.buscarOficinaAntiguaPorIds(selectOficina.getCodOficina());

                msg = "La Oficina  " + oficinaAntigua.getDescripcion()
                        + "  fue cambiada por la oficina "
                        + compararOficinas.getDescripcion() + ".  ";

                mostrarMensajeInformacion(msg);
                selectOficina = new ViewOficina();
                selectOficina.setCodOficina(compararOficinas.getCodOficina());
                selectOficina.setDescOficina(compararOficinas.getDescripcion());
                selectOficina.setDescTipoOficina(compararOficinas.getTipoOficina().getDescripcion());
                selectOficina.setDescPais(compararOficinas.getPais().getDescripcion());
                selectOficina.setDescDepto(compararOficinas.getDepto().getDescripcion());
                selectOficina.setDescMpio(compararOficinas.getMpioDescripcion());

                rcn.getCodOficina().setCodOficina(compararOficinas.getCodOficina());

            }

        }
    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta la obtiene de la fachada y esta asu vez la obtiene el manejador
     * ManejadorPostGrabacionRCN La consulta esta creada en el Dao RcnDao
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se agrega validación del ingreso del serial desde el formulario</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     */
    public void validarRegistroExpedido() {
        String msg;
        
        validarFechaInscripcionPorSerial();
        listExpedidoInscrito = new ArrayList<RcnDTO>();

        boolean valido = true;
        if (rcn.getSerial() == null || rcn.getSerial().isEmpty()) {
            valido = false;
            msg = INGRESE_SERIAL;
            mostrarMensajeError(msg);
        }

        if (valido) {
            if (selectOficina == null) {
                selectOficina = new ViewOficina();
            }
            listExpedidoInscrito = fachada.validarRegistroExpedidoPorEdcionSeriales(rcn.getSerial(), rcn.getFechaInscripcion(),
                    selectOficina.getCodOficina());

            if (listExpedidoInscrito != null && listExpedidoInscrito.size() > 0) {
                msg = REGISTROS_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedido = true;
            } else {
                msg = REGISTROS_NO_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedido = false;
            }

        } else {
            renderedRegistroExpedido = false;
        }

    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta la obtiene de la fachada y esta asu vez la obtiene el manejador
     * ManejadorPostGrabacionRCN La consulta esta creada en el Dao RcnDao
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se agrega validación del ingreso del serial desde el formulario</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     */
    public void validarRegistroExpedidoPorSerialRCD() {
        String msg;
        validarFechaDefuncion();

        listExpedidoInscritoRCD = new ArrayList<RcdDTO>();

        boolean valido = true;

        if (rcd.getSerial() == null || rcd.getSerial().isEmpty()) {
            valido = false;
            msg = INGRESE_SERIAL;
            mostrarMensajeError(msg);
        }

        if (valido) {
            if (selectOficina == null) {
                selectOficina = new ViewOficina();
            }

            listExpedidoInscritoRCD = fachada.validarRegistroExpedidoPorEdcionSerialesRCD(rcd.getSerial(), rcd.getFechaDefuncion(),
                    selectOficina.getCodOficina());
            LOG.log(Level.INFO, "listExpedidoInscritoRCD:", listExpedidoInscritoRCD);
            if (listExpedidoInscritoRCD != null && listExpedidoInscritoRCD.size() > 0) {
                msg = REGISTROS_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedidoRCD = true;
            } else {
                msg = REGISTROS_NO_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedidoRCD = false;
            }

        } else {
            renderedRegistroExpedidoRCD = false;
        }

    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta la obtiene de la fachada y esta asu vez la obtiene el manejador
     * ManejadorPostGrabacionRCN La consulta esta creada en el Dao RcnDao
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se agrega validación del ingreso del serial desde el formulario</li>
     * <li>Se asigna la fecha de inscripción del registro</li>
     * </ul>
     * <p>José Polo - 2017-11-20.</p>
     */
    public void validarRegistroExpedidoPorSerialRCM() {
        String msg;
        validarFechaDeInscripcionMatrimonio();

        listExpedidoInscritoRCD = new ArrayList<RcdDTO>();

        boolean valido = true;

        if (rcm.getSerial() == null || rcm.getSerial().isEmpty()) {
            valido = false;
            msg = INGRESE_SERIAL;
            mostrarMensajeError(msg);
        }

        if (valido) {
            if (selectOficina == null) {
                selectOficina = new ViewOficina();
            }

            listExpedidoInscritoRCM = fachada.validarRegistroExpedidoPorEdcionSerialesRCM(rcm.getSerial(), rcm.getFechaInscripcion(),
                    selectOficina.getCodOficina());
            LOG.log(Level.INFO, "listExpedidoInscritoRCM:", listExpedidoInscritoRCM);
            if (listExpedidoInscritoRCM != null && listExpedidoInscritoRCM.size() > 0) {
                msg = REGISTROS_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedidoRCM = true;
            } else {
                msg = REGISTROS_NO_ENCONTRADOS;
                mostrarMensajeInformacion(msg);
                renderedRegistroExpedidoRCM = false;
            }

        } else {
            renderedRegistroExpedidoRCM = false;
        }

    }

    /**
     * Genera un pdf para ver el detalle de cualquier rcx
     *
     * @throws Exception
     */
    public void retornarFormatoPDF() throws Exception {
        byte[] file = null;
        FileJasperReportsHelper fileJasperReportsHelper = new FileJasperReportsHelper();
        if (listImplicado != null) {
            file = fileJasperReportsHelper.writeCollectionIntoPDFByte(listImplicado, "BorradorRCNConsultaSerial.jasper");
        }
        if (file != null) {
            FacesContext faces = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) faces.getExternalContext().getResponse();
            response.setContentType("application/pdf");
            response.setContentLength(file.length);
            response.setHeader("Content-disposition", "attachment;filename=\"" + "BorradorRCNConsultaSerial.pdf" + "\"");
            try {
                ServletOutputStream out;
                out = response.getOutputStream();
                out.write(file);
                out.flush();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            faces.responseComplete();
        }
    }

    /**
     * abrirDialogoImprimirBorrador
     */
    public void abrirDialogoImprimirBorrador() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorradorSerial').show();");
    }

    /**
     * abrirDialogoImprimirBorradorRCD
     */
    public void abrirDialogoImprimirBorradorRCD() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorradorSerialRCD').show();");
    }

    /**
     * ocultarDialogoImprimirBorrardor
     */
    public void ocultarDialogoImprimirBorrardor() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorradorSerial').hide();");
    }

    /**
     * ocultarDialogoImprimirBorrardorRCD
     */
    public void ocultarDialogoImprimirBorrardorRCD() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorradorSerialRCD').hide();");
    }

    /**
     * imprimirBorrador
     *
     * @return
     */
    public String imprimirBorrador() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcn.class
                .getSimpleName().toUpperCase());
        //this.rcn.setIdRCN(rcnDTO.getIdRCN());
        sesion.setAttribute("impresionBorradorRC", rcn.getIdRCN());
        return "/ConsultaDeSeriales/imprimirBorradorRCN.xhtml";
    }

    /**
     * imprimirBorradorRCD
     *
     * @return
     */
    public String imprimirBorradorRCD() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcn.class
                .getSimpleName().toUpperCase());
        sesion.setAttribute("impresionBorradorRC", rcn.getIdRCN());
        return "/ConsultaDeSeriales/imprimirBorradorRCD.xhtml";
    }

    /**
     * selectIdRCX
     */
    public void selectIdRCX() {
        rcd.setIdRCD(rcdDTO.getIdRCD());
        rcn.setIdRCN(rcnDTO.getIdRCN());
    }

    /**
     * getSerialSIRC
     *
     * @param serial
     * @return
     */
    public String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(
                PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }
        return str + serial;
    }

    /**
     * obtenerObservacionesRCD
     *
     * @param idRCD
     */
    public void obtenerObservacionesRCD(Integer idRCD) {
        IObservacionesDao observacionesRCDDao = new ObservacionesDao();
        listObservacionesRCD = observacionesRCDDao.obtenerObservacionesPorIdRCD(idRCD);

    }

    /**
     * obtenerObservacionesRCM
     *
     * @param idRCM
     */
    public void obtenerObservacionesRCM(Integer idRCM) {
        IObservacionesDao observacionesRCMDao = new ObservacionesDao();
        listObservacionesRCM = observacionesRCMDao.obtenerObservacionesPorIdRCM(idRCM);

    }

    /**
     * obtenerObservacionesRCN
     *
     * @param idRCN
     */
    public void obtenerObservacionesRCN(Integer idRCN) {
        IObservacionesDao observacionesRCNDao = new ObservacionesDao();
        listObservacionesRCN = observacionesRCNDao.obtenerObservacionesPorIdRCN(idRCN);

    }

    /**
     * redireccion
     */
    public void redireccion() {
        String msg = "";
        if (opciones != null && !opciones.equals("")) {
            mantenerOpcion = opciones;
            renderedOpciones = true;

        } else {
            if (renderedOpciones) {
                opciones = mantenerOpcion;
            }
            msg = "Seleccione una opcion";
            mostrarMensajeError(msg);

        }
    }

    /**
     * redireccionSerial
     */
    public void redireccionSerial() {
        String msg = "";
        if (opcionesSerial != null && !opcionesSerial.equals("")) {
            mantenerOpcionSerial = opcionesSerial;

        } else {
            opcionesSerial = mantenerOpcionSerial;
            msg = "Seleccione una opcion";
            mostrarMensajeError(msg);

        }
        inicializar();
    }

    /**
     * redireccionNAFS
     */
    public void redireccionNAFS() {
        
        if (opcionesNAFS != null && !opcionesNAFS.equals("")) {
            mantenerOpcionNAFS = opcionesNAFS;

        } else {
            opcionesNAFS = mantenerOpcionNAFS;
        }
        inicializar();
    }

    /**
     * boton regresar
     *
     * @param opcion
     * @return
     */
    public String regresar(String opcion) {
        String tipoRegistro = "tipoRegistro";
        this.opciones = opcion;
        if (opciones.equals(tipoRegistro)) {
            renderNumeroDocumentoInscritoPorRcd = false;
            renderNumeroDocumentoInscritoPorRcn = false;
            renderNumeroDocumentoInscritoPorRcmContrayente = false;
            renderNumeroDocumentoInscritoPorRcmDeLaContrayente = false;
        }
        renderlistaDatosPersonalesRcmContrayente = false;
        redireccion();
        return opciones;
    }

    /**
     * regresar2
     */
    public void regresar2() {
        renderedOpciones = false;
    }

    /**
     * ActiveSiguiente
     *
     * @return
     */
    public int getActiveSiguiente() {
        return activeSiguiente;
    }

    /**
     * ActiveSiguiente
     *
     * @param activeSiguiente
     */
    public void setActiveSiguiente(int activeSiguiente) {
        this.activeSiguiente = activeSiguiente;
    }

    /**
     * ActiveAnterior
     *
     * @return
     */
    public int getActiveAnterior() {
        return activeAnterior;
    }

    /**
     * ActiveAnterior
     *
     * @param activeAnterior
     */
    public void setActiveAnterior(int activeAnterior) {
        this.activeAnterior = activeAnterior;
    }

    public String getOpciones() {
        return opciones;
    }

    public void setOpciones(String opciones) {
        this.opciones = opciones;

    }

    public String getOpcionesNAFS() {
        return opcionesNAFS;
    }

    public void setOpcionesNAFS(String opcionesNAFS) {
        this.opcionesNAFS = opcionesNAFS;
    }

    public Boolean getRenderedOpciones() {
        return renderedOpciones;
    }

    public void setRenderedOpciones(Boolean renderedOpciones) {
        this.renderedOpciones = renderedOpciones;
    }

    public Rcm getRcm() {
        return rcm;
    }

    public void setRcm(Rcm rcm) {
        this.rcm = rcm;
    }

    public Rcn getRcn() {
        return rcn;
    }

    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

    public Rcd getRcd() {
        return rcd;
    }

    public void setRcd(Rcd rcd) {
        this.rcd = rcd;
    }

    public List<RcnDTO> getListImplicado() {
        return listImplicado;
    }

    public void setListImplicado(List<RcnDTO> listImplicado) {
        this.listImplicado = listImplicado;
    }

    public List<RcmDTO> getListImplicadoRCM() {
        return listImplicadoRCM;
    }

    public void setListImplicadoRCM(List<RcmDTO> listImplicadoRCM) {
        this.listImplicadoRCM = listImplicadoRCM;
    }

    public List<RcdDTO> getListImplicadoRCD() {
        return listImplicadoRCD;
    }

    public void setListImplicadoRCD(List<RcdDTO> listImplicadoRCD) {
        this.listImplicadoRCD = listImplicadoRCD;
    }

    public Boolean getRenderNumeroDocumentoInscritoPorRcmContrayente() {
        return renderNumeroDocumentoInscritoPorRcmContrayente;
    }

    public void setRenderNumeroDocumentoInscritoPorRcmContrayente(
            Boolean renderNumeroDocumentoInscritoPorRcmContrayente) {
        this.renderNumeroDocumentoInscritoPorRcmContrayente = renderNumeroDocumentoInscritoPorRcmContrayente;
    }

    public Boolean getRenderNumeroDocumentoInscritoPorRcmDeLaContrayente() {
        return renderNumeroDocumentoInscritoPorRcmDeLaContrayente;
    }

    public void setRenderNumeroDocumentoInscritoPorRcmDeLaContrayente(
            Boolean renderNumeroDocumentoInscritoPorRcmDeLaContrayente) {
        this.renderNumeroDocumentoInscritoPorRcmDeLaContrayente = renderNumeroDocumentoInscritoPorRcmDeLaContrayente;
    }

    public Boolean getRenderNumeroDocumentoInscritoPorRcn() {
        return renderNumeroDocumentoInscritoPorRcn;
    }

    public void setRenderNumeroDocumentoInscritoPorRcn(
            Boolean renderNumeroDocumentoInscritoPorRcn) {
        this.renderNumeroDocumentoInscritoPorRcn = renderNumeroDocumentoInscritoPorRcn;
    }

    public Boolean getRenderNumeroDocumentoInscritoPorRcd() {
        return renderNumeroDocumentoInscritoPorRcd;
    }

    public void setRenderNumeroDocumentoInscritoPorRcd(
            Boolean renderNumeroDocumentoInscritoPorRcd) {
        this.renderNumeroDocumentoInscritoPorRcd = renderNumeroDocumentoInscritoPorRcd;
    }

    public Boolean getRenderedNAFSRCD() {
        return renderedNAFSRCD;
    }

    public void setRenderedNAFSRCD(Boolean renderedNAFSRCD) {
        this.renderedNAFSRCD = renderedNAFSRCD;
    }

    public Boolean getRenderedNAFSRCM() {
        return renderedNAFSRCM;
    }

    public void setRenderedNAFSRCM(Boolean renderedNAFSRCM) {
        this.renderedNAFSRCM = renderedNAFSRCM;
    }

    public Boolean getRenderedNAFSRCN() {
        return renderedNAFSRCN;
    }

    public void setRenderedNAFSRCN(Boolean renderedNAFSRCN) {
        this.renderedNAFSRCN = renderedNAFSRCN;
    }

    public List<RcdDTO> getListNAFSRCD() {
        return listNAFSRCD;
    }

    public void setListNAFSRCD(List<RcdDTO> listNAFSRCD) {
        this.listNAFSRCD = listNAFSRCD;
    }

    public List<RcmDTO> getListNAFSRCM() {
        return listNAFSRCM;
    }

    public void setListNAFSRCM(List<RcmDTO> listNAFSRCM) {
        this.listNAFSRCM = listNAFSRCM;
    }

    public List<RcnDTO> getListNAFSRCN() {
        return listNAFSRCN;
    }

    public void setListNAFSRCN(List<RcnDTO> listNAFSRCN) {
        this.listNAFSRCN = listNAFSRCN;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getMantenerOpcionNAFS() {
        return mantenerOpcionNAFS;
    }

    public void setMantenerOpcionNAFS(String mantenerOpcionNAFS) {
        this.mantenerOpcionNAFS = mantenerOpcionNAFS;
    }

    public ViewOficina getSelectOficina() {
        if (selectOficina == null) {
            selectOficina = new ViewOficina();
        }
        return selectOficina;
    }

    public void setSelectOficina(ViewOficina selectOficina) {
        this.selectOficina = selectOficina;
    }

    public Oficinaantiguo getOficinaAntigua() {
        return oficinaAntigua;
    }

    public void setOficinaAntigua(Oficinaantiguo oficinaAntigua) {
        this.oficinaAntigua = oficinaAntigua;
    }

    public List<Oficina> getListComparar() {
        return listComparar;
    }

    public void setListComparar(List<Oficina> listComparar) {
        this.listComparar = listComparar;
    }

    public Oficina getCompararOficinas() {
        return compararOficinas;
    }

    public void setCompararOficinas(Oficina compararOficinas) {
        this.compararOficinas = compararOficinas;
    }

    public String getOpcionesSerial() {
        return opcionesSerial;
    }

    public void setOpcionesSerial(String opcionesSerial) {
        this.opcionesSerial = opcionesSerial;
    }

    public List<RcnDTO> getListExpedidoInscrito() {
        return listExpedidoInscrito;
    }

    public void setListExpedidoInscrito(List<RcnDTO> listExpedidoInscrito) {
        this.listExpedidoInscrito = listExpedidoInscrito;
    }

    public FechaInvalidaDataModel getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public Boolean getRenderedRegistroExpedido() {
        return renderedRegistroExpedido;
    }

    public void setRenderedRegistroExpedido(Boolean renderedRegistroExpedido) {
        this.renderedRegistroExpedido = renderedRegistroExpedido;
    }

    public List<ViewOficina> getListTodasOficinas() {

        return listTodasOficinas;
    }

    public void setListTodasOficinas(List<ViewOficina> listTodasOficinas) {
        this.listTodasOficinas = listTodasOficinas;
    }

    public List<RcdDTO> getListExpedidoInscritoRCD() {
        return listExpedidoInscritoRCD;
    }

    public void setListExpedidoInscritoRCD(List<RcdDTO> listExpedidoInscritoRCD) {
        this.listExpedidoInscritoRCD = listExpedidoInscritoRCD;
    }

    public Boolean getRenderedRegistroExpedidoRCD() {
        return renderedRegistroExpedidoRCD;
    }

    public void setRenderedRegistroExpedidoRCD(Boolean renderedRegistroExpedidoRCD) {
        this.renderedRegistroExpedidoRCD = renderedRegistroExpedidoRCD;
    }

    public FechaInvalidaDataModel getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(FechaInvalidaDataModel fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public List<RcmDTO> getListExpedidoInscritoRCM() {
        return listExpedidoInscritoRCM;
    }

    public void setListExpedidoInscritoRCM(List<RcmDTO> listExpedidoInscritoRCM) {
        this.listExpedidoInscritoRCM = listExpedidoInscritoRCM;
    }

    public Boolean getRenderedRegistroExpedidoRCM() {
        return renderedRegistroExpedidoRCM;
    }

    public void setRenderedRegistroExpedidoRCM(Boolean renderedRegistroExpedidoRCM) {
        this.renderedRegistroExpedidoRCM = renderedRegistroExpedidoRCM;
    }

    public FechaInvalidaDataModel getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }

    public void setFechaCelebracionMatrimonio(
            FechaInvalidaDataModel fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }

    public List<RcnDTO> getListImplicadoRcnPorHistorialDeRegistro() {
        return listImplicadoRcnPorHistorialDeRegistro;
    }

    public void setListImplicadoRcnPorHistorialDeRegistro(
            List<RcnDTO> listImplicadoRcnPorHistorialDeRegistro) {
        this.listImplicadoRcnPorHistorialDeRegistro = listImplicadoRcnPorHistorialDeRegistro;
    }

    public Boolean getRenderedPorHistorialDeRegistro() {
        return renderedPorHistorialDeRegistro;
    }

    public void setRenderedPorHistorialDeRegistro(
            Boolean renderedPorHistorialDeRegistro) {
        this.renderedPorHistorialDeRegistro = renderedPorHistorialDeRegistro;
    }

    public Ani getAni() {
        return ani;
    }

    public void setAni(Ani ani) {
        this.ani = ani;
    }

    public Boolean getRenderedAni() {
        return renderedAni;
    }

    public void setRenderedAni(Boolean renderedAni) {
        this.renderedAni = renderedAni;
    }

    public Boolean getRenderedPorHistorialDeRegistroPadres() {
        return renderedPorHistorialDeRegistroPadres;
    }

    public void setRenderedPorHistorialDeRegistroPadres(
            Boolean renderedPorHistorialDeRegistroPadres) {
        this.renderedPorHistorialDeRegistroPadres = renderedPorHistorialDeRegistroPadres;
    }

    public List<RcnDTO> getListImplicadoRcnPorHistorialDeRegistroPadres() {
        return listImplicadoRcnPorHistorialDeRegistroPadres;
    }

    public void setListImplicadoRcnPorHistorialDeRegistroPadres(
            List<RcnDTO> listImplicadoRcnPorHistorialDeRegistroPadres) {
        this.listImplicadoRcnPorHistorialDeRegistroPadres = listImplicadoRcnPorHistorialDeRegistroPadres;
    }

    public Boolean getRenderedPorHistorialDeRegistroRCD() {
        return renderedPorHistorialDeRegistroRCD;
    }

    public void setRenderedPorHistorialDeRegistroRCD(
            Boolean renderedPorHistorialDeRegistroRCD) {
        this.renderedPorHistorialDeRegistroRCD = renderedPorHistorialDeRegistroRCD;
    }

    public Boolean getRenderedPorHistorialDeRegistroRCN() {
        return renderedPorHistorialDeRegistroRCN;
    }

    public void setRenderedPorHistorialDeRegistroRCN(
            Boolean renderedPorHistorialDeRegistroRCN) {
        this.renderedPorHistorialDeRegistroRCN = renderedPorHistorialDeRegistroRCN;
    }

    public List<RcdDTO> getListImplicadoRcdPorHistorialDeRegistro() {
        return listImplicadoRcdPorHistorialDeRegistro;
    }

    public List<RcmDTO> getListImplicadoRcmPorHistorialDeRegistroDelContrayente() {
        return listImplicadoRcmPorHistorialDeRegistroDelContrayente;
    }

    public List<RcmDTO> getListImplicadoRcmPorHistorialDeRegistroDeLaContrayente() {
        return listImplicadoRcmPorHistorialDeRegistroDeLaContrayente;
    }

    public void setListImplicadoRcmPorHistorialDeRegistroDeLaContrayente(
            List<RcmDTO> listImplicadoRcmPorHistorialDeRegistroDeLaContrayente) {
        this.listImplicadoRcmPorHistorialDeRegistroDeLaContrayente = listImplicadoRcmPorHistorialDeRegistroDeLaContrayente;
    }

    public Boolean getRenderedPorHistorialDeRegistroRCMDelContrayente() {
        return renderedPorHistorialDeRegistroRCMDelContrayente;
    }

    public void setRenderedPorHistorialDeRegistroRCMDelContrayente(
            Boolean renderedPorHistorialDeRegistroRCMDelContrayente) {
        this.renderedPorHistorialDeRegistroRCMDelContrayente = renderedPorHistorialDeRegistroRCMDelContrayente;
    }

    public Boolean getRenderedPorHistorialDeRegistroRCMDeLaContrayente() {
        return renderedPorHistorialDeRegistroRCMDeLaContrayente;
    }

    public void setRenderedPorHistorialDeRegistroRCMDeLaContrayente(
            Boolean renderedPorHistorialDeRegistroRCMDeLaContrayente) {
        this.renderedPorHistorialDeRegistroRCMDeLaContrayente = renderedPorHistorialDeRegistroRCMDeLaContrayente;
    }

    public List<ObservacionesRCD> getListObservacionesRCD() {
        return listObservacionesRCD;
    }

    public List<ObservacionesRCM> getListObservacionesRCM() {
        return listObservacionesRCM;
    }

    public List<ObservacionesRCN> getListObservacionesRCN() {
        return listObservacionesRCN;
    }

    public AniDTO getAniDTO() {
        return aniDTO;
    }

    public void setAniDTO(AniDTO aniDTO) {
        this.aniDTO = aniDTO;
    }

    public RcdDTO getRcdDTO() {
        return rcdDTO;
    }

    public void setRcdDTO(RcdDTO rcdDTO) {
        this.rcdDTO = rcdDTO;
    }

    public RcmDTO getRcmDTO() {
        return rcmDTO;
    }

    public void setRcmDTO(RcmDTO rcmDTO) {
        this.rcmDTO = rcmDTO;
    }

    public RcnDTO getRcnDTO() {
        return rcnDTO;
    }

    public void setRcnDTO(RcnDTO rcnDTO) {
        this.rcnDTO = rcnDTO;
    }

    public RcmDTO getRcmSelected() {
        return rcmSelected;
    }

    public void setRcmSelected(RcmDTO rcmSelected) {
        this.rcmSelected = rcmSelected;
    }

    public RcmDTO getRcmSelected2() {
        return rcmSelected2;
    }

    public void setRcmSelected2(RcmDTO rcmSelected2) {
        this.rcmSelected2 = rcmSelected2;
    }

    public RcnDTO getRcnSelected() {
        return rcnSelected;
    }

    public void setRcnSelected(RcnDTO rcnSelected) {
        this.rcnSelected = rcnSelected;
    }

    public RcdDTO getRcdSelected() {
        return rcdSelected;
    }

    public void setRcdSelected(RcdDTO rcdSelected) {
        this.rcdSelected = rcdSelected;
    }

    /**
     * Genera un pdf con toda la información del registro seleccionado
     *
     * @param idParam
     * @param identificador
     * @param fuente de que sistema proviene la información.
     */
    public void generarPDF(final String idParam, final Integer identificador, String fuente) {
        if (idParam.equals("idRCM")) {
            if (this.rcmSelected2 != null && this.rcmSelected == null) {
                this.rcmSelected = this.rcmSelected2;
                this.rcmSelected2 = null;
            }
        }

        if (fuente.contains("Web")) {
            generarPdfSirweb(idParam, identificador);
        } else if (fuente.contains("SIRC") || fuente.contains("SRC")) {
            generarPdfVista(idParam);
        } else {
            LOG.log(Level.INFO, "La fuente no corresponde a ninguna de las validas: " + idParam + " - " + identificador + " - " + fuente );
        }
    }

    /**
     * Genera el detalle de los rcx en pdf
     *
     * <p>
     * Modificación</p>
     * <p>
     * HU-91 se retira la nota de corrección de sexo para la visualización del registro 
     * cuando el registro sea RCN</p>
     * <p>
     * Autor: David Santana - 28/11/2023.</p>
     * 
     * @param idParam
     * @param identificador
     */
    private void generarPdfSirweb(final String idParam, final Integer identificador) {
        List<NotaRCTemp> notasRC = new ArrayList<NotaRCTemp>();
        NotaRCTemp notaRC;
        List<Notas> notas = null;
        String tipoRcx = "";
        final String reportPath;

        if (idParam.equalsIgnoreCase("idRCN")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN_CS.jasper");
            if (rcnSelected.getNotas() != null) {
                notas = NotaParser.stringToNotas(rcnSelected.getNotas());
            }
            tipoRcx = "RCN";
        } else if (idParam.equalsIgnoreCase("idRCM")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCM_CS.jasper");
            if (rcmSelected.getNotas() != null) {
                notas = NotaParser.stringToNotas(rcmSelected.getNotas());
            }
            tipoRcx = "RCM";
        } else if (idParam.equalsIgnoreCase("idRC")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCD_CS.jasper");
            if (rcdSelected.getNotas() != null) {
                notas = NotaParser.stringToNotas(rcdSelected.getNotas());
            }
            tipoRcx = "RCD";
        } else {
            reportPath = "";
        }

        if (notas != null) {
            //HU-91 Inicio
            for (Notas n : notas) {
                if (!n.getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO")))) {
                    notaRC = new NotaRCTemp();
                    notaRC.setIdRC(identificador);
                    notaRC.setTipoRC(tipoRcx);
                    notaRC.setCodNota(n);
                    notaRC.setFechaRegistro(DateOperations.getFecha(n.getFechaDeRegistro(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                    notaRC.setDescripcionUsuario(n.getDescripcionUsuario());
                    notasRC.add(notaRC);
                } else {
                    if (!tipoRcx.equals("RCN")) {
                        notaRC = new NotaRCTemp();
                        notaRC.setIdRC(identificador);
                        notaRC.setTipoRC(tipoRcx);
                        notaRC.setCodNota(n);
                        notaRC.setFechaRegistro(DateOperations.getFecha(n.getFechaDeRegistro(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                        notaRC.setDescripcionUsuario(n.getDescripcionUsuario());
                        notasRC.add(notaRC);
                    }
                }
            }
        }
        //HU-91 Fin

        JpaGenericController<NotaRCTemp> daoNotaRCTemp = new JpaGenericController<NotaRCTemp>(NotaRCTemp.class);

        if (!notasRC.isEmpty()) {
            Map<String, Object> params = new HashMap<String, Object>();
            params.put("tipoRC", tipoRcx);
            params.put("idRC", identificador);
            try {
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            } catch (NonexistentEntityException ex) {
                Logger.getLogger(ConsultaSerialesBeans.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        daoNotaRCTemp.create(notasRC);

        try {
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            Session hibernateSession = em.unwrap(Session.class);
            hibernateSession.doWork(new Work() {
                @Override
                public void execute(Connection c) throws SQLException {
                    try {
                        Map parameters = new HashMap();
                        parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                        parameters.put(idParam, identificador);

                        JasperPrint print = JasperFillManager.fillReport(reportPath, parameters, c);

                        HttpServletResponse httpServletResponse
                                = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

                        httpServletResponse.setContentType("application/pdf");
                        httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"BorradorRC.pdf\"");

                        ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                        JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

                        servletOutputStream.flush();
                        servletOutputStream.close();

                        FacesContext.getCurrentInstance().responseComplete();
                    } catch (JRException ex) {
                        Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            });
            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                params.put("tipoRC", tipoRcx);
                params.put("idRC", identificador);
                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Generando PDF:", e);
        }
    }

    /**
     * Genera el detalle en pdf de las vistas rcx
     *
     * @param idParam
     */
    private void generarPdfVista(String idParam) {
        final Map parameters = new HashMap();
        final String reportPath;
        SimpleDateFormat formatoFechasVista = new SimpleDateFormat("yyyy-MM-dd");

        if (idParam.equalsIgnoreCase("idRCN")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN_CS_V.jasper");

            JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);

            JpaGenericController<Pais> paisDao = new JpaGenericController<Pais>(Pais.class);
            JpaGenericController<Depto> dptoDao = new JpaGenericController<Depto>(Depto.class);
            JpaGenericController<Mpio> mpioDao = new JpaGenericController<Mpio>(Mpio.class);
            JpaGenericController<Correg> corregDao = new JpaGenericController<Correg>(Correg.class);
            JpaGenericController<TipoDeclaranteJuridico> juridicoDao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
            JpaGenericController<Sexo> sexoDao = new JpaGenericController<Sexo>(Sexo.class);
            JpaGenericController<GrupoSang> gsDao = new JpaGenericController<GrupoSang>(GrupoSang.class);

            Oficina o = oficinaDao.find(this.rcnSelected.getCodOficina());

            Pais p = null;
            Depto d = null;
            Mpio m = null;
            Correg c = null;
            TipoDeclaranteJuridico t = null;
            Sexo s = null;
            GrupoSang gs = null;

            if (o != null) {
                m = mpioDao.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        o.getPais(),
                        o.getDepto(),
                        o.getMpio());
            }

            if (this.rcnSelected.getSexo() != null && !this.rcnSelected.getSexo().isEmpty()) {
                s = sexoDao.find(this.rcnSelected.getSexo());
            }

            if (this.rcnSelected.getGrupoSanguineo() != null) {
                gs = gsDao.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, this.rcnSelected.getGrupoSanguineo());
            }

            parameters.put("codOficina", this.rcnSelected.getCodOficina());
            parameters.put("NombreOficina", o != null ? o.getDescripcion() : "");
            parameters.put("tipoOficina", o != null ? o.getTipoOficina().getTipoOficina() : "");
            parameters.put("PaisOficina", o != null ? o.getPais().getDescripcion().toUpperCase() : "");
            parameters.put("codDptoOficina", o != null ? o.getDepto().getCodDepto().intValue() : new Integer("0"));
            parameters.put("DptoOficina", o != null && o.getDepto().getCodDepto() > 0 ? o.getDepto().getDescripcion().toUpperCase() : "");
            parameters.put("MpioOficina", m != null ? m.getDescripcion().toUpperCase() : "");

            parameters.put("SERIAL", this.rcnSelected.getSerial());
            parameters.put("fechaInscripcion", this.rcnSelected.getFechaInscripcion());
            parameters.put("annoInscripcion", this.rcnSelected.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(this.rcnSelected.getFechaInscripcion(), "yyyy") : "");
            parameters.put("mesInscripcion", this.rcnSelected.getFechaInscripcion() != null ? new Long(DateOperations.getFechaFormateada(this.rcnSelected.getFechaInscripcion(), "MM")) : 0L);
            parameters.put("diaInscripcion", this.rcnSelected.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(this.rcnSelected.getFechaInscripcion(), "dd") : "");

            parameters.put("claseDocIdentidadInscrito", this.rcnSelected.getClaseDoc());
            parameters.put("numeroDocIdentidadInscrito", this.rcnSelected.getNumeroDocIdentidadInscrito());
            parameters.put("primerApellidoInscrito", this.rcnSelected.getPrimerApellidoInscrito());
            parameters.put("particulaInscrito", "");
            parameters.put("segundoApellidoInscrito", this.rcnSelected.getSegundoApellidoInscrito());
            parameters.put("primerNombreInscrito", this.rcnSelected.getPrimerNombreInscrito());
            parameters.put("segundoNombreInscrito", this.rcnSelected.getSegundoNombreInscrito());
            parameters.put("sexo", this.rcnSelected.getSexo());
            parameters.put("sexoDescripcion", s != null ? s.getDescripcion() : "");
            parameters.put("codGrupoSang", gs != null ? gs.getGrupoSangPK().getGrupoSang() : "");
            parameters.put("factorRh", gs != null ? gs.getGrupoSangPK().getFactorRh() : "");
            parameters.put("annoNacimiento", this.rcnSelected.getFechaNacimientoInscrito() != null ? DateOperations.getFechaFormateada(this.rcnSelected.getFechaNacimientoInscrito(), "yyyy") : "");
            parameters.put("mesNacimiento", this.rcnSelected.getFechaNacimientoInscrito() != null ? new Long(DateOperations.getFechaFormateada(this.rcnSelected.getFechaNacimientoInscrito(), "MM")) : 0L);
            parameters.put("diaNacimiento", this.rcnSelected.getFechaNacimientoInscrito() != null ? DateOperations.getFechaFormateada(this.rcnSelected.getFechaNacimientoInscrito(), "dd") : "");
            parameters.put("paisNacimiento", this.rcnSelected.getDescPais());
            parameters.put("codDptoNacimiento", this.rcnSelected.getCodDpto() != null ? this.rcnSelected.getCodDpto().intValue() : new Integer(0));
            parameters.put("deptoNacimiento", this.rcnSelected.getDescDepto());
            parameters.put("mpioNacimiento", this.rcnSelected.getDescMpio());
            parameters.put("codCorregNacimiento", this.rcnSelected.getCodCorreg());

            m = null;

            if (this.rcnSelected.getCodPais() != null) {
                p = paisDao.find(this.rcnSelected.getCodPais());
            }
            if (this.rcnSelected.getCodDpto() != null) {
                d = dptoDao.find(this.rcnSelected.getCodDpto());
            }
            if (this.rcnSelected.getCodMpio() != null) {
                if (String.valueOf(this.rcnSelected.getCodMpio()).length() > 3) {
                    m = mpioDao.find(this.rcnSelected.getCodMpio());
                } else {
                    m = mpioDao.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            p,
                            d,
                            this.rcnSelected.getCodMpio());
                }
            }
            if (this.rcnSelected.getCodCorreg() != null
                    && d != null
                    && m != null) {
                c = corregDao.find("Correg.findByIdDeptoMpioCorreg",
                        new String[]{"depto", "mpio", "codCorreg"},
                        d.getCodDepto(),
                        m.getMpio(),
                        this.rcnSelected.getCodCorreg());
            }

            parameters.put("corregNacimiento", c != null ? c.getDescripcion() : "");

            parameters.put("claseDocIdentidadMadre", this.rcnSelected.getClaseDocMadre());
            parameters.put("numDocIdentidadMadre", this.rcnSelected.getNumDocIdentidadMadre());
            parameters.put("primerApellidoMadre", this.rcnSelected.getPrimerApellidoMadre());
            parameters.put("particulaMadre", "");
            parameters.put("segundoApellidoMadre", this.rcnSelected.getSegundoApellidoMadre());
            parameters.put("primerNombreMadre", this.rcnSelected.getPrimerNombreMadre());
            parameters.put("segundoNombreMadre", this.rcnSelected.getSegundoNombreMadre());

            parameters.put("claseDocIdentidadPadre", this.rcnSelected.getClaseDocPadre());
            parameters.put("numeroDocIdentidadPadre", this.rcnSelected.getNumeroDocIdentidadPadre());
            parameters.put("primerApellidoPadre", this.rcnSelected.getPrimerApellidoPadre());
            parameters.put("segundoApellidoPadre", this.rcnSelected.getSegundoApellidoPadre());
            parameters.put("primerNombrePadre", this.rcnSelected.getPrimerNombrePadre());
            parameters.put("segundoNombrePadre", this.rcnSelected.getSegundoNombrePadre());

            parameters.put("tipoDeclarante", this.rcnSelected.getTipoDeclarante());

            if (this.rcnSelected.getCodDeclaranteJuridico() != null) {
                t = juridicoDao.find(this.rcnSelected.getCodDeclaranteJuridico());
            }

            parameters.put("tipoDeclaranteJuridico", t != null ? t.getDescripcion() : null);
            parameters.put("claseDocIdentidadDeclarante", this.rcnSelected.getClaseDocDenunciante());
            parameters.put("numDocIdentidadDeclarante", this.rcnSelected.getNumDocIdentidadDeclarante());
            parameters.put("primerApellidoDeclarante", this.rcnSelected.getPrimerApellidoDeclarante());
            parameters.put("particulaDeclarante", "");
            parameters.put("segundoApellidoDeclarante", this.rcnSelected.getSegundoApellidoDeclarante());
            parameters.put("primerNombreDeclarante", this.rcnSelected.getPrimerNombreDeclarante());
            parameters.put("segundoNombreDeclarante", this.rcnSelected.getSegundoNombreDeclarante());

            parameters.put("claseDocIdentidadTestigo1", this.rcnSelected.getClaseDocTestigo1());
            parameters.put("numDocIdentidadTestigo1", this.rcnSelected.getNumDocIdentidadTestigo1());
            parameters.put("primerApellidoTestigo1", this.rcnSelected.getPrimerApellidoTestigo1());
            parameters.put("particulaTestigo1", "");
            parameters.put("segundoApellidoTestigo1", this.rcnSelected.getSegundoApellidoTestigo1());
            parameters.put("primerNombreTestigo1", this.rcnSelected.getPrimerNombreTestigo1());
            parameters.put("segundoNombreTestigo1", this.rcnSelected.getSegundoNombreTestigo1());

            parameters.put("claseDocIdentidadTestigo2", this.rcnSelected.getClaseDocTestigo2());
            parameters.put("numDocIdentidadTestigo2", this.rcnSelected.getNumDocIdentidadTestigo2());
            parameters.put("primerApellidoTestigo2", this.rcnSelected.getPrimerApellidoTestigo2());
            parameters.put("particulaTestigo2", "");
            parameters.put("segundoApellidoTestigo2", this.rcnSelected.getSegundoApellidoTestigo2());
            parameters.put("primerNombreTestigo2", this.rcnSelected.getPrimerNombreTestigo2());
            parameters.put("segundoNombreTestigo2", this.rcnSelected.getSegundoNombreTestigo2());

            if (this.rcnSelected.getPrimeraNacionalidadMadre() != null) {
                p = paisDao.find(this.rcnSelected.getPrimeraNacionalidadMadre());
            } else {
                p = null;
            }

            parameters.put("primeraNacionalidadMadre", p != null ? p.getDescripcion() : null);

            if (this.rcnSelected.getPrimeraNacionalidadPadre() != null) {
                p = paisDao.find(this.rcnSelected.getPrimeraNacionalidadPadre());
            } else {
                p = null;
            }

            parameters.put("primeraNacionalidadPadre", p != null ? p.getDescripcion() : null);
            parameters.put("tipoDocAntecedente", this.rcnSelected.getTipoDocAntecedente());
            parameters.put("numCertificadoNacidoVivo", this.rcnSelected.getNumCertificadoNacidoVivo());
            parameters.put("reconocimientoPaterno", "");
            parameters.put("funcionarioReconocimiento", "");
            parameters.put("nombreFuncionarioAutoriza", this.rcnSelected.getNombreFuncionarioAutoriza());
            parameters.put("tipoEventoRCx", this.rcnSelected.getTipoEventoRCX());
            parameters.put("estadoProceso", this.rcnSelected.getEstado());
        } else if (idParam.equalsIgnoreCase("idRCM")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCM_CS_V.jasper");

            JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);
            JpaGenericController<Mpio> mpioDao = new JpaGenericController<Mpio>(Mpio.class);
            JpaGenericController<TipoDeclaranteJuridico> juridicoDao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);

            Oficina o = oficinaDao.find(this.rcmSelected.getCodOficina());

            Mpio m = null;

            TipoDeclaranteJuridico t = null;

            if (o != null) {
                m = mpioDao.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        o.getPais(),
                        o.getDepto(),
                        o.getMpio());
            }

            parameters.put("codOficina", this.rcmSelected.getCodOficina());
            parameters.put("NombreOficina", this.rcmSelected.getDescripcionOficina());
            parameters.put("tipoOficina", o != null ? o.getTipoOficina().getTipoOficina() : "");
            parameters.put("PaisOficina", o != null ? o.getPais().getDescripcion().toUpperCase() : "");
            parameters.put("codDptoOficina", o != null ? o.getDepto().getCodDepto() : new Integer("0"));
            parameters.put("DptoOficina", o != null && o.getDepto().getCodDepto() > 0 ? o.getDepto().getDescripcion().toUpperCase() : "");
            parameters.put("MpioOficina", m != null ? m.getDescripcion().toUpperCase() : "");
            parameters.put("SERIAL", this.rcmSelected.getSerial());
            parameters.put("fechaInscripcion", this.rcmSelected.getFechaInscripcion());
            parameters.put("annoInscripcion", this.rcmSelected.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaInscripcion(), "yyyy") : "");
            parameters.put("mesInscripcion", this.rcmSelected.getFechaInscripcion() != null ? new Long(DateOperations.getFechaFormateada(this.rcmSelected.getFechaInscripcion(), "MM")) : 0L);
            parameters.put("diaInscripcion", this.rcmSelected.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaInscripcion(), "dd") : "");
            parameters.put("fechaCelebracionMatrimonio", this.rcmSelected.getFechaCelebracionMatrimonio());
            parameters.put("annoCelebracion", this.rcmSelected.getFechaCelebracionMatrimonio() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaCelebracionMatrimonio(), "yyyy") : "");
            parameters.put("mesCelebracion", this.rcmSelected.getFechaCelebracionMatrimonio() != null ? new Long(DateOperations.getFechaFormateada(this.rcmSelected.getFechaCelebracionMatrimonio(), "MM")) : 0L);
            parameters.put("diaCelebracion", this.rcmSelected.getFechaCelebracionMatrimonio() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaCelebracionMatrimonio(), "dd") : "");
            parameters.put("paisCelebracion", this.rcmSelected.getDescPais());
            parameters.put("deptoCelebracion", this.rcmSelected.getDescDepto());
            parameters.put("mpioCelebracion", this.rcmSelected.getDescMpio());
            parameters.put("entidadQueAcredita", "");
            parameters.put("otra", "");

            parameters.put("claseDocContrayente", this.rcmSelected.getClaseDocContrayente());
            parameters.put("numDocContrayente", this.rcmSelected.getNumDocContrayente());
            parameters.put("primerApellidoContrayente", this.rcmSelected.getPrimerApellidoContrayente());
            parameters.put("segundoApellidoContrayente", this.rcmSelected.getSegundoApellidoContrayente());
            parameters.put("primerNombreContrayente", this.rcmSelected.getPrimerNombreContrayente());
            parameters.put("segundoNombreContrayente", this.rcmSelected.getSegundoNombreContrayente());
            parameters.put("claseDocDeLaContrayente", this.rcmSelected.getClaseDocDeLaContrayente());
            parameters.put("numDocDeLaContrayente", this.rcmSelected.getNumDocDeLaContrayente());
            parameters.put("primerApellidoDeLaContrayente", this.rcmSelected.getPrimerApellidoDeLaContrayente());
            parameters.put("segundoApellidoDeLaContrayente", this.rcmSelected.getSegundoApellidoDeLaContrayente());
            parameters.put("primerNombreDeLaContrayente", this.rcmSelected.getPrimerNombreDeLaContrayente());
            parameters.put("segundoNombreDeLaContrayente", this.rcmSelected.getSegundoNombreDeLaContrayente());

            parameters.put("tipoDeclarante", this.rcmSelected.getTipoDeclarante());

            if (this.rcmSelected.getCodDeclaranteJuridico() != null) {
                t = juridicoDao.find(this.rcmSelected.getCodDeclaranteJuridico());
            }

            parameters.put("tipoDeclaranteJuridico", t != null ? t.getDescripcion() : null);
            parameters.put("claseDocDeclarante", this.rcmSelected.getClaseDocDeclarante());
            parameters.put("numDocDeclarante", this.rcmSelected.getNumDocIdentidadDeclarante());
            parameters.put("primerApellidoDenunciante", this.rcmSelected.getPrimerApellidoDeclarante());
            parameters.put("segundoApellidoDenunciante", this.rcmSelected.getSegundoApellidoDeclarante());
            parameters.put("primerNombreDenunciante", this.rcmSelected.getPrimerNombreDeclarante());
            parameters.put("segundoNombreDenunciante", this.rcmSelected.getSegundoNombreDeclarante());

            parameters.put("claseMatrimonio", this.rcmSelected.getClaseMatrimonio());
            parameters.put("tipoDocAntecedente", this.rcmSelected.getTipoDocAntecedente());
            parameters.put("numeDocAntecedente", this.rcmSelected.getNumDocAntecendente());
            parameters.put("entidadCapitulaciones", this.rcmSelected.getEntidadCapitulaciones());
            parameters.put("descripcionEntidadCapitulaciones", this.rcmSelected.getEntidadCapitulacionesDescripcion());

            if (this.rcmSelected.getEntidadCapitulaciones() != null) {
                o = oficinaDao.find(this.rcmSelected.getCodOficina());

                if (o != null) {
                    m = mpioDao.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            o.getPais(),
                            o.getDepto(),
                            o.getMpio());
                }
            } else {
                o = null;
                m = null;
            }

            parameters.put("paisCap", o != null ? o.getPais().getDescripcion() : "");
            parameters.put("deptoCap", o != null && o.getDepto().getCodDepto() > 0 ? o.getDepto().getDescripcion() : "");
            parameters.put("mpioCap", m != null ? m.getDescripcion() : "");

            parameters.put("numNotaria", this.rcmSelected.getNumNotaria());
            parameters.put("numEscritura", this.rcmSelected.getNumEscritura());
            parameters.put("fechaOtorgamientoEscritura", this.rcmSelected.getFechaOtorgamiento());
            parameters.put("annoOtorgamiento", this.rcmSelected.getFechaOtorgamiento() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaOtorgamiento(), "yyyy") : "");
            parameters.put("mesOtorgamiento", this.rcmSelected.getFechaOtorgamiento() != null ? new Long(DateOperations.getFechaFormateada(this.rcmSelected.getFechaOtorgamiento(), "MM")) : 0L);
            parameters.put("diaOtorgamiento", this.rcmSelected.getFechaOtorgamiento() != null ? DateOperations.getFechaFormateada(this.rcmSelected.getFechaOtorgamiento(), "dd") : "");

            parameters.put("funcionarioQueAutoriza", this.rcmSelected.getFuncionarioQueAutoriza());
            parameters.put("notas", "");
            parameters.put("tipoEventoRCx", this.rcmSelected.getTipoEventoRCX());
            parameters.put("estadoProceso", this.rcmSelected.getEstado());
            parameters.put("fechaYHoraGrabacion", null);
            parameters.put("usuario", "");
        } else if (idParam.equalsIgnoreCase("idRC")) {
            reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCD_CS_V.jasper");

            JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);
            JpaGenericController<Mpio> mpioDao = new JpaGenericController<Mpio>(Mpio.class);
            JpaGenericController<TipoDeclaranteJuridico> juridicoDao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);

            JpaGenericController<Pais> paisDao = new JpaGenericController<Pais>(Pais.class);
            JpaGenericController<Depto> dptoDao = new JpaGenericController<Depto>(Depto.class);
            Oficina o = null;
            if (this.rcdSelected.getCodOficina() != null) {
                o = oficinaDao.find(this.rcdSelected.getCodOficina());
            }

            Mpio m = null;

            if (o != null) {
                m = mpioDao.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        o.getPais(),
                        o.getDepto(),
                        o.getMpio());

                o.setMpioDescripcion(m != null ? m.getDescripcion() : "");
            }

            String annoDefuncion = "";
            String annoInscripcion = "";
            String annoSentencia = "";
            String diaDefuncion = "";
            String diaInscripcion = "";
            String diaSentencia = "";
            Long mesDefuncion = 0L;
            Long mesInscripcion = 0L;
            Long mesSentencia = 0L;

            if (this.rcdSelected.getFechaDefuncion() != null) {
                annoDefuncion = formatoFechasVista.format(this.rcdSelected.getFechaDefuncion()).substring(0, 4);
                mesDefuncion = Long.parseLong(formatoFechasVista.format(this.rcdSelected.getFechaDefuncion()).substring(5, 7));
                diaDefuncion = formatoFechasVista.format(this.rcdSelected.getFechaDefuncion()).substring(8, 10);
            }
            if (this.rcdSelected.getFechaInscripcion() != null) {
                annoInscripcion = formatoFechasVista.format(this.rcdSelected.getFechaInscripcion()).substring(0, 4);
                mesInscripcion = Long.parseLong(formatoFechasVista.format(this.rcdSelected.getFechaInscripcion()).substring(5, 7));
                diaInscripcion = formatoFechasVista.format(this.rcdSelected.getFechaInscripcion()).substring(8, 10);
            }
            if (this.rcdSelected.getFechaSentencia() != null) {
                annoSentencia = formatoFechasVista.format(this.rcdSelected.getFechaSentencia()).substring(0, 4);
                mesSentencia = Long.parseLong(formatoFechasVista.format(this.rcdSelected.getFechaSentencia()).substring(5, 7));
                diaSentencia = formatoFechasVista.format(this.rcdSelected.getFechaSentencia()).substring(8, 10);
            }/*
            if (this.rcdSelected.getPaisDefuncion() != null) {
                p = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, this.rcdSelected.getPaisDefuncion());
            }
            if (this.rcdSelected.getDeptoDefuncion() != null) {
                d = dptoDao.find("Depto.findByCodDepto", new String[]{"codDepto"}, this.rcdSelected.getDeptoDefuncion());
            }
            if (this.rcdSelected.getMpioDefuncion() != null) {
                m = mpioDao.find("Mpio.findByMpio", new String[]{"mpio"}, this.rcdSelected.getMpioDefuncion());
                
                if (m == null) {
                    m = mpioDao.find("Mpio.findByCodMpio", new String[]{"codMpio"}, this.rcdSelected.getMpioDefuncion());
                }
            }*/
            parameters.put("annoDefuncion", annoDefuncion);
            parameters.put("annoInscripcion", annoInscripcion);
            parameters.put("annoSentencia", annoSentencia);
            parameters.put("apellido1Denunciante", this.rcdSelected.getPrimerApellidoDeclarante() != null ? this.rcdSelected.getPrimerApellidoDeclarante() : "");
            parameters.put("apellido1Fallecido", this.rcdSelected.getApellido1Fallecido() != null ? this.rcdSelected.getApellido1Fallecido() : "");
            parameters.put("apellido1Testigo1", this.rcdSelected.getPrimerApellidoTestigo1() != null ? this.rcdSelected.getPrimerApellidoTestigo1() : "");
            parameters.put("apellido1Testigo2", this.rcdSelected.getPrimerApellidoTestigo2() != null ? this.rcdSelected.getPrimerApellidoTestigo2() : "");
            parameters.put("apellido2Denunciante", this.rcdSelected.getSegundoApellidoDeclarante() != null ? this.rcdSelected.getSegundoApellidoDeclarante() : "");
            parameters.put("apellido2Fallecido", this.rcdSelected.getApellido2Fallecido() != null ? this.rcdSelected.getApellido2Fallecido() : "");
            parameters.put("apellido2Testigo1", this.rcdSelected.getSegundoApellidoTestigo1() != null ? this.rcdSelected.getSegundoApellidoTestigo1() : "");
            parameters.put("apellido2Testigo2", this.rcdSelected.getSegundoApellidoTestigo2() != null ? this.rcdSelected.getSegundoApellidoTestigo2() : "");
            parameters.put("cargoFuncionario", this.rcdSelected.getCargoFuncionario() != null ? this.rcdSelected.getCargoFuncionario() : "");
            parameters.put("cargoInspector", this.rcdSelected.getCargoFuncionario());
            parameters.put("claseDocIdentidadDenunciante", this.rcdSelected.getClaseDocIdentidadDenunciante() != null ? this.rcdSelected.getClaseDocIdentidadDenunciante() : "");
            parameters.put("claseDocIdentidadFallecido", this.rcdSelected.getClaseDoc() != null ? this.rcdSelected.getClaseDoc() : "");
            parameters.put("claseDocIdentidadTestigo1", this.rcdSelected.getClaseDocIdentidadTestigo1() != null ? this.rcdSelected.getClaseDocIdentidadTestigo1() : "");
            parameters.put("claseDocIdentidadTestigo2", this.rcdSelected.getClaseDocIdentidadTestigo2() != null ? this.rcdSelected.getClaseDocIdentidadTestigo2() : "");
            parameters.put("codCorreg", "INTEGER");

            System.out.println(this.rcdSelected.getDeptoDefuncion());

            parameters.put("codDptoDefuncion", this.rcdSelected.getDeptoDefuncion() != null ? this.rcdSelected.getDeptoDefuncion().intValue() : new Integer(0));
            parameters.put("codDptoOficina", o != null && o.getDepto() != null && o.getDepto().getCodDepto() > 0 ? o.getDepto().getCodDepto().intValue() : 0);
            parameters.put("codOficina", this.rcdSelected.getCodOficina() != null ? this.rcdSelected.getCodOficina() : "");
            parameters.put("corregDefuncion", "");
            parameters.put("deptoDefuncion", this.rcdSelected.getDescDepto());
            parameters.put("diaDefuncion", diaDefuncion);
            parameters.put("diaInscripcion", diaInscripcion);
            parameters.put("diaSentencia", diaSentencia);
            parameters.put("docAntecedente", this.rcdSelected.getDocAntecedente() != null ? this.rcdSelected.getDocAntecedente() : "");
            parameters.put("DptoOficina", o != null && o.getDepto().getDescripcion() != null ? o.getDepto().getDescripcion() : "");
            parameters.put("estadoProceso", this.rcdSelected.getEstado() != null ? this.rcdSelected.getEstado() : "");
            parameters.put("fechaDefuncion", this.rcdSelected.getFechaDefuncion());
            parameters.put("fechaInscripcion", this.rcdSelected.getFechaInscripcion());
            parameters.put("fechaSentencia", this.rcdSelected.getFechaSentencia());
            parameters.put("horaDefuncion", this.rcdSelected.getHoraDefuncion());
            parameters.put("juzgado", "");//No existe ese campo en la vista
            parameters.put("mesDefuncion", mesDefuncion);
            parameters.put("mesInscripcion", mesInscripcion);
            parameters.put("mesSentencia", mesSentencia);
            parameters.put("minutosDefuncion", new Long(0));//No existe ese campo en la vista
            parameters.put("mpioDefuncion", this.rcdSelected.getDescMpio());
            parameters.put("MpioOficina", o != null && o.getMpioDescripcion() != null ? o.getMpioDescripcion() : "");
            parameters.put("nombre1Denunciante", this.rcdSelected.getPrimerNombreDeclarante() != null ? this.rcdSelected.getPrimerNombreDeclarante() : "");
            parameters.put("nombre1Fallecido", this.rcdSelected.getNombre1Fallecido() != null ? this.rcdSelected.getNombre1Fallecido() : "");
            parameters.put("nombre1Testigo1", this.rcdSelected.getPrimerNombreTestigo1() != null ? this.rcdSelected.getPrimerNombreTestigo1() : "");
            parameters.put("nombre1Testigo2", this.rcdSelected.getPrimerNombreTestigo2() != null ? this.rcdSelected.getPrimerNombreTestigo2() : "");
            parameters.put("nombre2Denunciante", this.rcdSelected.getSegundoNombreDeclarante() != null ? this.rcdSelected.getSegundoNombreDeclarante() : "");
            parameters.put("nombre2Fallecido", this.rcdSelected.getNombre2Fallecido() != null ? this.rcdSelected.getNombre2Fallecido() : "");
            parameters.put("nombre2Testigo1", this.rcdSelected.getSegundoNombreTestigo1() != null ? this.rcdSelected.getSegundoNombreTestigo1() : "");
            parameters.put("nombre2Testigo2", this.rcdSelected.getSegundoNombreTestigo2() != null ? this.rcdSelected.getSegundoNombreTestigo2() : "");
            parameters.put("NombreOficina", o != null && o.getDescripcion() != null ? o.getDescripcion() : "");
            parameters.put("nombresFuncionario", this.rcdSelected.getNombresFuncionario() != null ? this.rcdSelected.getNombresFuncionario() : "");
            parameters.put("nombresFuncionarioAutoriza", this.rcdSelected.getNombresFuncionarioAutoriza() != null ? this.rcdSelected.getNombresFuncionarioAutoriza() : "");
            parameters.put("nombresInspector", "");//No existe ese campo en la vista
            parameters.put("numCertificadoDefuncion", this.rcdSelected.getNumCertificadoDefuncion() != null ? this.rcdSelected.getNumCertificadoDefuncion() : "");
            parameters.put("numDocIdentidadDenunciante", this.rcdSelected.getNumDocIdentidadDeclarante() != null ? this.rcdSelected.getNumDocIdentidadDeclarante() : "");
            parameters.put("numDocIdentidadFallecido", this.rcdSelected.getNumeroDocIdentidadFallecido() != null ? this.rcdSelected.getNumeroDocIdentidadFallecido() : "");
            parameters.put("numDocIdentidadTestigo1", this.rcdSelected.getNumDocIdentidadTestigo1() != null ? this.rcdSelected.getNumDocIdentidadTestigo1() : "");
            parameters.put("numDocIdentidadTestigo2", this.rcdSelected.getNumDocIdentidadTestigo2() != null ? this.rcdSelected.getNumDocIdentidadTestigo2() : "");
            parameters.put("paisDefuncion", this.rcdSelected.getDescPais());
            parameters.put("PaisOficina", o.getPais().getDescripcion() != null ? o.getPais().getDescripcion() : "");
            parameters.put("particulaDenunciante", "");//No existe ese campo en la vista
            parameters.put("particulaFallecido", "");//No existe ese campo en la vista
            parameters.put("particulaTestigo1", "");//No existe ese campo en la vista
            parameters.put("particulaTestigo2", "");//No existe ese campo en la vista
            parameters.put("SERIAL", this.rcdSelected.getSerial() != null ? this.rcdSelected.getSerial() : "");
            parameters.put("sexo", this.rcdSelected.getSexo() != null ? this.rcdSelected.getSexo() : "");
            parameters.put("tipoDeclarante", this.rcdSelected.getTipoDeclarante() != null ? this.rcdSelected.getTipoDeclarante() : "");
            parameters.put("tipoDeclaranteJuridico", this.rcdSelected.getTipoDeclaranteJuridico() != null ? this.rcdSelected.getTipoDeclaranteJuridico() : null);
            parameters.put("tipoEventoRCx", this.rcdSelected.getTipoEventoRCX() != null ? this.rcdSelected.getTipoEventoRCX() : "");
            parameters.put("tipoOficina", o.getTipoOficina().getTipoOficina() != null ? o.getTipoOficina().getTipoOficina() : "");
        } else {
            reportPath = "";
        }

        try {
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            Session hibernateSession = em.unwrap(Session.class);

            hibernateSession.doWork(new Work() {
                @Override
                public void execute(Connection c) throws SQLException {
                    try {
                        //Map parameters = new HashMap();
                        parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);

                        JasperPrint print = JasperFillManager.fillReport(reportPath, parameters, c);

                        HttpServletResponse httpServletResponse
                                = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

                        httpServletResponse.setContentType("application/pdf");
                        httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"BorradorRC.pdf\"");

                        ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                        JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

                        servletOutputStream.flush();
                        servletOutputStream.close();

                        FacesContext.getCurrentInstance().responseComplete();
                    } catch (JRException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
            });
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Generando PDF:", e);
        }
    }

    /**
     * Obtiene el listado de tipos de documentos desde la base de datos
     */
    private void cargarTiposDocumento() {
        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        listaClaseDocPost = daoClaseDoc.findEntities();
    }

    /**
     * Borra la oficina seleccionada.
     * 
     * Autor: Jose Polo
     */
    public void resetOficina(){
        selectOficina = new ViewOficina();
    }
    
    /**
     * Asigna el tipo de documento seleccionado
     */
    public void setClaseDocRcx() {
        if (claseDoc != null) {
            stringClaseDoc = claseDoc.getClaseDoc();
        }
    }

    public ClaseDoc getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(ClaseDoc claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getStringClaseDoc() {
        return stringClaseDoc;
    }

    public void setStringClaseDoc(String stringClaseDoc) {
        this.stringClaseDoc = stringClaseDoc;
    }

    public List<ClaseDoc> getListaClaseDocPost() {
        return listaClaseDocPost;
    }

    public void setListaClaseDocPost(List<ClaseDoc> listaClaseDocPost) {
        this.listaClaseDocPost = listaClaseDocPost;
    }

    public boolean isRenderClaseDoc() {
        return renderClaseDoc;
    }

    public void setRenderClaseDoc(boolean renderClaseDoc) {
        this.renderClaseDoc = renderClaseDoc;
    }

    public boolean isRenderlistaDatosPersonalesRcmContrayente() {
        return renderlistaDatosPersonalesRcmContrayente;
    }

    public void setRenderlistaDatosPersonalesRcmContrayente(boolean renderlistaDatosPersonalesRcmContrayente) {
        this.renderlistaDatosPersonalesRcmContrayente = renderlistaDatosPersonalesRcmContrayente;
    }

}
