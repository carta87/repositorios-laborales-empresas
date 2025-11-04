/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.capturafirmahuellaimplicados;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.ani.Grupo;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;

/**
 * Managed bean, encargado de la lógica que da solución a la fae-13 se encarga
 * de asignar las huellas y firmas y sus respectivos implicados
 *
 * @author EDUARDO
 */
@ManagedBean
@ViewScoped
@Deprecated
public class CapturaFirmaHuellaImplicados extends AbstractCtrl implements Serializable {

    /**
     * Constante string rcn
     */
    private static final String RCN = "RCN";
    /**
     * Constante string rcm
     */
    private static final String RCM = "RCM";
    /**
     * Constante string rcd
     */
    private static final String RCD = "RCD";
    /**
     * Huella
     */
    private static final String HUELLA = "H";
    /**
     * Firma
     */
    private static final String FIRMA = "F";
    /**
     * Plantar
     */
    private static final String PLANTAR = "P";
    /**
     * Encargado de las transacciones a la base <b>ani</b>
     */
    private ANIGenericController<Grupo> controladorGrupoJpa;
    /**
     * Encargado de las transacciones a la base <b>sircani</b>
     */
    private JpaGenericController controladorJpaSircani;
    /**
     * Encargado de las transacciones a la base <b>sircani</b> para la tabla
     * 'Firmahuellaimplicados'
     */
    private JpaGenericController<Firmahuellaimplicados> controladorJpaSircaniFirmahuellaimplicados;
    /**
     * Tipo de Rcx seleccionado del componenete selectonemenu
     */
    private String tipoRcx;
    /**
     * Lista de objetos que guarda los registros encontrados del Rcx encontrado
     */
    private List<TablaRelacionHuellasDto> tabla;
    /**
     * Objeto de tipo <b>TablaRelacionHuellasDto</b> que contiene la fila
     * seleccionada
     */
    private TablaRelacionHuellasDto filaSeleccionada;
    /**
     * Código de oficina con el que ingresa el usuario al sistema
     */
    private String codigoOficinaSession;
    /**
     * El grupo con el que ingreso el usuario
     */
    private Grupo grupo;
    /**
     * Renderiza el formulario de implicados
     */
    private boolean renderFormulario;
    /**
     * Renderiza la fila de testigos sólo si Rcx lo necesita
     */
    private boolean renderImplicadoTestigos;
    /**
     * Renderiza la fila de padre sólo si Rcx lo necesita
     */
    private boolean renderImplicadoPadre;
    /**
     * Objeto implicado declarante
     */
    private ImplicadosDto declaranteImplicado;
    /**
     * Objeto implicado primer testigo
     */
    private ImplicadosDto primerTestigoImplicado;
    /**
     * Objeto implicado segundo testigo
     */
    private ImplicadosDto segundoTestigoImplicado;
    /**
     * Objeto implicado padre
     */
    private ImplicadosDto padreImplicado;
    /**
     * Objeto que almacena los datos del firmante a ruego
     */
    private FirmanteRuegoDto firmanteRuego;
    /**
     * Implicado inscrito, aplica únicamente para el evento IN y RCN
     */
    private ImplicadoInscritoDto inscritoImplicado;
    /**
     * Usuario logueado
     */
    private String usuarioLogueado;
    /**
     * Renderiza los campos de firmante a ruego
     */
    private boolean renderFirmanteRuego;
    /**
     * implicadoInscrito
     */
    private Firmahuellaimplicados implicadoInscrito;
    /**
     * implicadoDeclarante
     */
    private Firmahuellaimplicados implicadoDeclarante;
    /**
     * implicadoPrimerTestigo
     */
    private Firmahuellaimplicados implicadoPrimerTestigo;
    /**
     * implicadoSegundoTestigo
     */
    private Firmahuellaimplicados implicadoSegundoTestigo;
    /**
     * implicadoPadre
     */
    private Firmahuellaimplicados implicadoPadre;
    /**
     * implicadoFirmanteRuego
     */
    private Firmahuellaimplicados implicadoFirmanteRuego;
    /**
     * objFirmaHuellaImplicados el cual carga cualquier rcx
     */
    private Object objFirmaHuellaImplicados;
    /**
     * listaImplicadosRelacionarImagenes
     */
    private List<Firmahuellaimplicados> listaImplicadosRelacionarImagenes;
    /**
     * renderTablaRelacion
     */
    private boolean renderTablaRelacion;
    /**
     * imagenSeleccionada
     */
    private Integer imagenSeleccionada;
    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;
    /**
     * objetoSeleccionadoImpresionBorrador
     */
    private Object objetoSeleccionadoImpresionBorrador;
    /**
     * flujoInicioImpresionBorrador
     */
    private boolean flujoInicioImpresionBorrador;
    /**
     * renderMensajePersonaJuriduca
     */
    private boolean renderMensajePersonaJuriduca;
    /**
     * mensajeConsultaCedulaFirmanteRuego
     */
    private String mensajeConsultaCedulaFirmanteRuego;
    /**
     * edad
     */
    private double edad;
    /**
     * padreIgualDeclarante
     */
    private boolean padreIgualDeclarante;
    /**
     * codigoOficinaRcxSeleccionado
     */
    private String codigoOficinaRcxSeleccionado;
    /**
     * Puede ser natural o juridico
     */
    private String tipoDeclarante;

    /**
     * Creates a new instance of CapturaFirmaHuellaImplicados
     */
    public CapturaFirmaHuellaImplicados() {
    }

    /**
     * Método encargado de inicializar los componentes del ManagedBean
     */
    @PostConstruct
    public void init() {
        inicializarObjetos();
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        flujoInicioImpresionBorrador = Boolean.TRUE;
        renderFormulario = Boolean.FALSE;
        validaInicioFlujo();
        Object objCodOficina = session.getAttribute("codoficina");
        Object objGrupo = session.getAttribute("idgrupo");
        Object objLogin = session.getAttribute("login");
        usuarioLogueado = objLogin != null ? objLogin.toString() : "";
        if (objGrupo != null && objCodOficina != null) {
            Integer grupoIdSession = Integer.parseInt(objGrupo.toString());
            codigoOficinaSession = objCodOficina.toString();
            grupo = controladorGrupoJpa.getEntityManager().find(Grupo.class, grupoIdSession);
        } else {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
            } catch (IOException ex) {
                Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Destruye el bean cuando termina el flujo
     */
    @PreDestroy
    public void remove() {
        init();
    }

    /**
     * Valida si el flujo inicia desde el módulo de impresión borrador o desde
     * el menú
     */
    private void validaInicioFlujo() {
        objetoSeleccionadoImpresionBorrador = null;
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        String idioma = (String) super.getFromSession("language");
        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        Locale currentLocale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        Object tipoRcxImpresionBorrador = session.getAttribute("tiporcx");
        if (tipoRcxImpresionBorrador != null) {
            String tipoRcxSession = tipoRcxImpresionBorrador.toString();
            filaSeleccionada = new TablaRelacionHuellasDto();
            if (tipoRcxSession.equals("Rcd") || tipoRcxSession.equals(RCD)) {
                objetoSeleccionadoImpresionBorrador = session.getAttribute("objectorcd");
                Rcd rcdTemp = (Rcd) objetoSeleccionadoImpresionBorrador;
                filaSeleccionada.setEvento(rcdTemp.getTipoEventoRCx().getCodTipoEventoRCx());
                filaSeleccionada.setTipoDeclarante(rcdTemp.getTipoDeclarante() + "");
                tipoRcx = RCD;
            } else if (tipoRcxSession.equals("Rcm") || tipoRcxSession.equals(RCM)) {
                objetoSeleccionadoImpresionBorrador = session.getAttribute("objectorcm");
                Rcm rcmTemp = (Rcm) objetoSeleccionadoImpresionBorrador;
                filaSeleccionada.setEvento(rcmTemp.getTipoEventoRCx().getCodTipoEventoRCx());
                filaSeleccionada.setTipoDeclarante(rcmTemp.getTipoDeclarante() + "");
                tipoRcx = RCM;
            } else if (tipoRcxSession.equals("Rcn") || tipoRcxSession.equals(RCN)) {
                objetoSeleccionadoImpresionBorrador = session.getAttribute("objectorcn");
                Rcn rcnTemp = (Rcn) objetoSeleccionadoImpresionBorrador;
                filaSeleccionada.setEvento(rcnTemp.getTipoEventoRCx().getCodTipoEventoRCx());
                filaSeleccionada.setTipoDeclarante(rcnTemp.getTipoDeclarante() + "");
                tipoRcx = RCN;
            }
            session.setAttribute("tiporcx", null);
            session.setAttribute("objectorcm", null);
            session.setAttribute("objectorcn", null);
            session.setAttribute("objectorcd", null);
            listenerFilaSeleccionada();
            flujoInicioImpresionBorrador = Boolean.FALSE;
            renderFormulario = Boolean.TRUE;
        }

    }

    /**
     * Inicializa las variables de la clase
     */
    private void inicializarObjetos() {
        setTabla(new ArrayList<TablaRelacionHuellasDto>());
        setFilaSeleccionada(new TablaRelacionHuellasDto());
        controladorGrupoJpa = new ANIGenericController(Grupo.class);
        controladorJpaSircani = new JpaGenericController(Rcn.class);
        controladorJpaSircaniFirmahuellaimplicados = new JpaGenericController(Rcn.class);
        listaImplicadosRelacionarImagenes = new ArrayList<Firmahuellaimplicados>();
        inicializarImplicados();
    }

    /**
     * Inicializa los objetos de los implicados
     */
    private void inicializarImplicados() {
        setDeclaranteImplicado(new ImplicadosDto());
        setPrimerTestigoImplicado(new ImplicadosDto());
        setSegundoTestigoImplicado(new ImplicadosDto());
        setPadreImplicado(new ImplicadosDto());
        setFirmanteRuego(new FirmanteRuegoDto());
        setInscritoImplicado(new ImplicadoInscritoDto());
        implicadoInscrito = null;
        implicadoDeclarante = null;
        implicadoPrimerTestigo = null;
        implicadoSegundoTestigo = null;
        implicadoPadre = null;
        implicadoFirmanteRuego = null;
        firmanteRuego = new FirmanteRuegoDto();
    }

    /**
     * Método llamado por el botón Continuar de la interfaz gráfica
     * capturarFirmaAutografa.xhtml
     */
    public void continuar() {
        consultarRegistros();
    }

    /**
     * Asigna los parámetros de consulta según el rcx seleccionado
     */
    private void consultarRegistros() {
        //Logica funcionarios clinicas y hospitales
        String estadoProceso = "BI";
        List listaTipoEvento = new ArrayList();
        listaTipoEvento.add("IN");
        listaTipoEvento.add("RS");
        if (getTipoRcx().equals(RCN)) {
            consultarRcn(listaTipoEvento, estadoProceso);
        } else if (getTipoRcx().equals(RCM)) {
            consultarRcm(listaTipoEvento, estadoProceso);
        } else if (getTipoRcx().equals(RCD)) {
            consultarRcd(listaTipoEvento, estadoProceso);
        }
        setRenderFormulario(Boolean.FALSE);
        renderTablaRelacion = Boolean.FALSE;
    }

    /**
     * Consulta los registros de la tabla rcn según los parámetros enviados
     *
     * @param listaTipoEvento
     * @param estadoProceso
     */
    private void consultarRcn(List listaTipoEvento, String estadoProceso) {
        Integer idGrupoHospitales = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES"));
        Integer idGrupoFuncionarioRcx = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX"));
        if (grupo.getTipo() != null && (grupo.getTipo().equals(idGrupoHospitales))) {
            Query query = controladorJpaSircani.getEntityManager().createNamedQuery("Rcn.findByCapturaHuellaFirmaClinicaHospitales");
            query.setParameter("listaTipoEvento", listaTipoEvento);
            query.setParameter("estadoProceso", estadoProceso);
            query.setParameter("codOficina", codigoOficinaSession);
            List<Rcn> listaRcn = query.getResultList();
            alimentarObjetoTabla(listaRcn, RCN);
            //Logica funcionarioRcx
        } else if (grupo.getTipo() != null && (grupo.getTipo().equals(idGrupoFuncionarioRcx))) {
            Query query = controladorJpaSircani.getEntityManager().createNamedQuery("Rcn.findByCapturaHuellaFirmaFuncionarioRcx");
            query.setParameter("listaTipoEvento", listaTipoEvento);
            query.setParameter("estadoProceso", estadoProceso);
            query.setParameter("codOficina", codigoOficinaSession);
            query.setParameter("codigoOficinaAutoriza", codigoOficinaSession);
            List<Rcn> listaRcn = query.getResultList();
            alimentarObjetoTabla(listaRcn, RCN);
        } else {
            setTabla(new ArrayList<TablaRelacionHuellasDto>());
        }
    }

    /**
     * Consulta los registros de la tabla rcm según los parámetros enviados
     *
     * @param listaTipoEvento
     * @param estadoProceso
     */
    private void consultarRcm(List listaTipoEvento, String estadoProceso) {
        Integer idGrupoFuncionarioRcx = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX"));
        if (grupo.getTipo() != null && (grupo.getTipo().equals(7)) || grupo.getTipo().equals(idGrupoFuncionarioRcx)) {
            Query query = controladorJpaSircani.getEntityManager().createNamedQuery("Rcm.findByCapturaHuellaFirma");
            query.setParameter("listaTipoEvento", listaTipoEvento);
            query.setParameter("estadoProceso", estadoProceso);
            query.setParameter("codOficina", codigoOficinaSession);
            List<Rcm> listaRcm = query.getResultList();
            alimentarObjetoTabla(listaRcm, RCM);
        } else {
            setTabla(new ArrayList<TablaRelacionHuellasDto>());
        }
    }

    /**
     * Consulta los registros de la tabla rcd según los parámetros enviados
     *
     * @param listaTipoEvento
     * @param estadoProceso
     */
    private void consultarRcd(List listaTipoEvento, String estadoProceso) {
        Integer idGrupoHospitales = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES"));
        Integer idGrupoFuncionarioRcx = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX"));
        if (grupo.getTipo() != null && (grupo.getTipo().equals(idGrupoHospitales))) {
            Query query = controladorJpaSircani.getEntityManager().createNamedQuery("Rcd.findByCapturaHuellaFirmaClinicaHospitales");
            query.setParameter("listaTipoEvento", listaTipoEvento);
            query.setParameter("estadoProceso", estadoProceso);
            query.setParameter("codOficina", codigoOficinaSession);
            List<Rcd> listaRcd = query.getResultList();
            alimentarObjetoTabla(listaRcd, RCD);
        } else if (grupo.getTipo() != null && (grupo.getTipo().equals(idGrupoFuncionarioRcx))) {
            Query query = controladorJpaSircani.getEntityManager().createNamedQuery("Rcd.findByCapturaHuellaFirmaFuncionarioRcx");
            query.setParameter("listaTipoEvento", listaTipoEvento);
            query.setParameter("estadoProceso", estadoProceso);
            query.setParameter("codOficina", codigoOficinaSession);
            query.setParameter("codigoOficinaAutoriza", codigoOficinaSession);
            List<Rcn> listaRcd = query.getResultList();
            alimentarObjetoTabla(listaRcd, RCD);
        } else {
            setTabla(new ArrayList<TablaRelacionHuellasDto>());
        }
    }

    /**
     * Una vez consultados los datos estos se pasan a la lista de tipo
     * List<TablaRelacionHuellasDto>
     *
     * @param lista
     * @param tipoRcx
     */
    private void alimentarObjetoTabla(List lista, String tipoRcx) {
        setTabla(new ArrayList<TablaRelacionHuellasDto>());
        SimpleDateFormat sdm = new SimpleDateFormat("dd/MM/YYYY");
        if (tipoRcx.equals(RCN)) {
            List<Rcn> listaTempRcn = lista;
            for (Rcn rcn : listaTempRcn) {
                TablaRelacionHuellasDto dto = new TablaRelacionHuellasDto();
                dto.setEvento(rcn.getTipoEventoRCx().getCodTipoEventoRCx());
                dto.setFechaInscripcion(sdm.format(rcn.getFechaInscripcion()));
                dto.setId(rcn.getIdRCN());
                String nombres = rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito();
                dto.setNombres(nombres.trim());
                dto.setOfinica(rcn.getCodOficina().getCodOficina());
                dto.setRcx(rcn);
                dto.setTipoDeclarante(rcn.getTipoDeclarante() != null ? rcn.getTipoDeclarante().toString() : "");
                getTabla().add(dto);
            }
        } else if (tipoRcx.equals(RCM)) {
            List<Rcm> listaTempRcm = lista;
            for (Rcm rcm : listaTempRcm) {
                TablaRelacionHuellasDto dto = new TablaRelacionHuellasDto();
                dto.setEvento(rcm.getTipoEventoRCx().getCodTipoEventoRCx());
                dto.setFechaInscripcion(sdm.format(rcm.getFechaInscripcion()));
                dto.setId(rcm.getIdRCM());
                String nombres = rcm.getPrimerNombreContrayente() + " " + rcm.getSegundoNombreContrayente() + " " + rcm.getPrimerApellidoContrayente() + " " + rcm.getSegundoApellidoContrayente();
                dto.setNombres(nombres.trim());
                dto.setOfinica(rcm.getCodOficinaRCM().getCodOficina());
                dto.setRcx(rcm);
                dto.setTipoDeclarante(rcm.getTipoDeclarante() != null ? rcm.getTipoDeclarante().toString() : "");
                getTabla().add(dto);
            }
        } else if (tipoRcx.equals(RCD)) {
            List<Rcd> listaTempRcd = lista;
            for (Rcd rcd : listaTempRcd) {
                TablaRelacionHuellasDto dto = new TablaRelacionHuellasDto();
                dto.setEvento(rcd.getTipoEventoRCx().getCodTipoEventoRCx());
                dto.setFechaInscripcion(sdm.format(rcd.getFechaInscripcion()));
                dto.setId(rcd.getIdRCD());
                String nombres = rcd.getNombre1Fallecido() + " " + rcd.getNombre2Fallecido() + " " + rcd.getApellido1Fallecido() + " " + rcd.getApellido2Fallecido();
                dto.setNombres(nombres.trim());
                dto.setOfinica(rcd.getCodOficinaRCD().getCodOficina());
                dto.setRcx(rcd);
                dto.setTipoDeclarante(rcd.getTipoDeclarante() != null ? rcd.getTipoDeclarante().toString() : "");
                getTabla().add(dto);
            }
        }
    }

    /**
     * Listener que se encarga de renderizar o no el segmento de firmante a
     * ruego
     *
     */
    public void listenerCamposHuellaFirmaRenderFirmanteRuego() {
        renderFirmanteRuego = getDeclaranteImplicado().isFirma()
                || getPrimerTestigoImplicado().isFirma()
                || getSegundoTestigoImplicado().isFirma()
                || getPadreImplicado().isFirma();
        if (!renderFirmanteRuego) {
            implicadoFirmanteRuego = new Firmahuellaimplicados();
            firmanteRuego = new FirmanteRuegoDto();
        }
    }

    /**
     * Valida si el padre y declarante son la misma persona
     */
    public void listenerPadreImplicadosIguales() {
        if (declaranteImplicado != null && padreImplicado != null) {
            String documentoDeclarante = declaranteImplicado.getNumeroDocumento() != null ? declaranteImplicado.getNumeroDocumento() : "";
            String documentoPadre = padreImplicado.getNumeroDocumento() != null ? padreImplicado.getNumeroDocumento() : "";
            if (documentoDeclarante.equals(documentoPadre)) {
                padreImplicado.setFirma(declaranteImplicado.isFirma());
                padreImplicado.setHuella(declaranteImplicado.isHuella());
                if (!padreImplicado.isFirma()) {
                    padreImplicado.setObservacionesFirma("");
                }
                if (!padreImplicado.isHuella()) {
                    padreImplicado.setObservacionesHuella("");
                }
            }
        }
    }

    /**
     * Listener que muestra el popup en pantalla, después de seleccionar una
     * fila
     */
    public void listenerPopupFirmaDigital() {
        renderFormulario = Boolean.FALSE;
        renderTablaRelacion = Boolean.FALSE;
        renderMensajePersonaJuriduca = Boolean.FALSE;
        RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();");
    }

    /**
     * Llama el popup para firmante a ruego cuando no cumple las condiciones
     * descritas en la fae-13
     */
    public void listenerPopupFirmaDigitalCerrar() {
        RequestContext.getCurrentInstance().execute("PF('dlgFirma').hide();");
        renderFormulario = Boolean.FALSE;
        inicializarImplicados();
    }

    /**
     * Cancela la fae-13 y envía al usuario al index
     */
    public void cancelarBoton() {
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
        } catch (IOException ex) {
            Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, "Cancelar operación", ex);
        }
    }

    /**
     * Listener ejecutado cada vez que se selecciona una fila de la tabla
     */
    public void listenerFilaSeleccionada() {
        Object objRcx;
        if (objetoSeleccionadoImpresionBorrador == null) {
            objRcx = getFilaSeleccionada().getRcx();
        } else {
            objRcx = objetoSeleccionadoImpresionBorrador;
        }
        setRenderFormulario(Boolean.TRUE);
        inicializarImplicados();
        padreIgualDeclarante = false;
        if (objRcx instanceof Rcn) {
            Rcn rcn = (Rcn) objRcx;
            tipoDeclarante = rcn.getTipoDeclarante() == null ? "N" : rcn.getTipoDeclarante().toString();
            codigoOficinaRcxSeleccionado = rcn.getCodOficina().getCodOficina();
            String numeroDocDeclarante = rcn.getNumDocIdentidadDeclarante() != null ? rcn.getNumDocIdentidadDeclarante() : "";
            String numeroDocPadre = rcn.getNumeroDocIdentidadPadre() != null ? rcn.getNumeroDocIdentidadPadre() : "";
            padreIgualDeclarante = numeroDocDeclarante.equals(numeroDocPadre);
            //carga si existe un firmante a ruego
            consultarFirmanteRuego(RCN, rcn.getIdRCN());

            setRenderImplicadoPadre(Boolean.TRUE);
            setRenderImplicadoTestigos(Boolean.TRUE);
            //Inscrito, aplica únicamente para el evento IN
            edad = calcularEdad(rcn.getFechaNacimientoInscrito());
            getInscritoImplicado().setTipoRcx(RCN);
            getInscritoImplicado().setIdRcx(rcn.getIdRCN());
            getInscritoImplicado().setClaseDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "");
            getInscritoImplicado().setNumeroDocumento(rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : "");
            getInscritoImplicado().setPrimerNombre(rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() : "");
            getInscritoImplicado().setSegundoNombre(rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "");
            getInscritoImplicado().setPrimerApellido(rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() : "");
            getInscritoImplicado().setSegundoApellido(rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() : "");
            String nombre1Ins = rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() : "";
            String nombre2Ins = rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "";
            String apellido1Ins = rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() : "";
            String apellido2Ins = rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() : "";
            String nombresInscrito = nombre1Ins + " " + nombre2Ins + " " + apellido1Ins + " " + apellido2Ins;
            getInscritoImplicado().setNombres(nombresInscrito);
            getInscritoImplicado().setMenorAnio(edad <= 1);
//            boolean existeImplicado = buscarImplicado(getInscritoImplicado().getNumeroDocumento(), getInscritoImplicado().getClaseDoc(),
//                    TipoImplicados.INSCRITO.getCodigo(), RCN, getInscritoImplicado().getIdRcx());
            boolean existeImplicado = buscarImplicado(TipoImplicados.INSCRITO.getCodigo(), RCN, getInscritoImplicado().getIdRcx());
            if (existeImplicado) {
                implicadoInscrito = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getInscritoImplicado().setHuellaPlantar(implicadoInscrito.getDificultadPlantar() != null && !implicadoInscrito.getDificultadPlantar().isEmpty());
                getInscritoImplicado().setDificultadTecnicaPlantarDescripcion(implicadoInscrito.getDificultadPlantar());
                getInscritoImplicado().setHuellaDigitalIzquierda(implicadoInscrito.getDificultadHuellaIzq() != null && !implicadoInscrito.getDificultadHuellaIzq().isEmpty());
                getInscritoImplicado().setDificultadTecnicaHuellaIzqDescripcion(implicadoInscrito.getDificultadHuellaIzq());
                getInscritoImplicado().setHuellaDigitalDerecha(implicadoInscrito.getDificultadHuella() != null && !implicadoInscrito.getDificultadHuella().isEmpty());
                getInscritoImplicado().setDificultadTecnicaHuellaDerDescripcion(implicadoInscrito.getDificultadHuella());
            } else {
                implicadoInscrito = new Firmahuellaimplicados();
                implicadoInscrito.setTipoRcx(RCN);
                implicadoInscrito.setTipoImplicado(TipoImplicados.INSCRITO.getCodigo());
                implicadoInscrito.setIdRcx(rcn.getIdRCN());
                implicadoInscrito.setClaseDocumento(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "");
                implicadoInscrito.setDocumentoIdentidad(rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : "");
                implicadoInscrito.setPrimerNombre(rcn.getPrimerNombreInscrito());
                implicadoInscrito.setSegundoNombre(rcn.getSegundoNombreInscrito());
                implicadoInscrito.setPrimerApellido(rcn.getPrimerApellidoInscrito());
                implicadoInscrito.setSegundoApellido(rcn.getSegundoApellidoInscrito());
                guardarInscritoImplicados(implicadoInscrito, true);
                buscarImplicado(TipoImplicados.INSCRITO.getCodigo(), RCN, rcn.getIdRCN());
                implicadoInscrito = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoInscrito, true);
                    if (padreIgualDeclarante) {
                        getPadreImplicado().setTipoRcx(RCN);
                        getPadreImplicado().setIdRcx(rcn.getIdRCN());
                        getPadreImplicado().setClaseDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : "");
                        getPadreImplicado().setNumeroDocumento(rcn.getNumeroDocIdentidadPadre());
                        String nombre1Padre = rcn.getPrimerNombrePadre() != null ? rcn.getPrimerNombrePadre() : "";
                        String nombre2Padre = rcn.getSegundoNombrePadre() != null ? rcn.getSegundoNombrePadre() : "";
                        String apellido1Padre = rcn.getPrimerApellidoPadre() != null ? rcn.getPrimerApellidoPadre() : "";
                        String apellido2Padre = rcn.getSegundoApellidoPadre() != null ? rcn.getSegundoApellidoPadre() : "";
                        String nombresPadre = nombre1Padre + " " + nombre2Padre + " " + apellido1Padre + " " + apellido2Padre;
                        getPadreImplicado().setPrimerNombre(rcn.getPrimerNombrePadre() != null ? rcn.getPrimerNombrePadre() : "");
                        getPadreImplicado().setSegundoNombre(rcn.getSegundoNombrePadre() != null ? rcn.getSegundoNombrePadre() : "");
                        getPadreImplicado().setPrimerApellido(rcn.getPrimerApellidoPadre() != null ? rcn.getPrimerApellidoPadre() : "");
                        getPadreImplicado().setSegundoApellido(rcn.getSegundoApellidoPadre() != null ? rcn.getSegundoApellidoPadre() : "");
                        getPadreImplicado().setNombres(nombresPadre != null ? nombresPadre.trim() : "");
                        getPadreImplicado().setReconocimientoPaterno(rcn.getReconocimientoPaterno() != null ? rcn.getReconocimientoPaterno().toString() : "");
                        getPadreImplicado().setFiliacion(rcn.getTipoFiliacion() != null ? rcn.getTipoFiliacion().getCodTipoFiliacion().toString() : "");
                        implicadoPadre = new Firmahuellaimplicados();
                        implicadoPadre.setTipoRcx(RCN);
                        implicadoPadre.setTipoImplicado(TipoImplicados.PADRE.getCodigo());
                        implicadoPadre.setIdRcx(rcn.getIdRCN());
                        implicadoPadre.setClaseDocumento(getPadreImplicado().getClaseDoc());
                        implicadoPadre.setDocumentoIdentidad(getPadreImplicado().getNumeroDocumento());
                        implicadoPadre.setPrimerNombre(getPadreImplicado().getPrimerNombre());
                        implicadoPadre.setSegundoNombre(getPadreImplicado().getSegundoNombre());
                        implicadoPadre.setPrimerApellido(getPadreImplicado().getPrimerApellido());
                        implicadoPadre.setSegundoApellido(getPadreImplicado().getSegundoApellido());
                        guardarInscritoImplicados(implicadoPadre, true);
                        buscarImplicado(TipoImplicados.PADRE.getCodigo(), RCN, getInscritoImplicado().getIdRcx());
                        implicadoPadre = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                    }
                    buscarImplicado(TipoImplicados.INSCRITO.getCodigo(), RCN, getInscritoImplicado().getIdRcx());
                    implicadoInscrito = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                }
            }
            //Declarante
            getDeclaranteImplicado().setTipoRcx(RCN);
            getDeclaranteImplicado().setIdRcx(rcn.getIdRCN());
            getDeclaranteImplicado().setClaseDoc(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : "");
            getDeclaranteImplicado().setNumeroDocumento(rcn.getNumDocIdentidadDeclarante());
            String nombre1Decl = rcn.getPrimerNombreDeclarante() != null ? rcn.getPrimerNombreDeclarante() : "";
            String nombre2Decl = rcn.getSegundoNombreDeclarante() != null ? rcn.getSegundoNombreDeclarante() : "";
            String apellido1Decl = rcn.getPrimerApellidoDeclarante() != null ? rcn.getPrimerApellidoDeclarante() : "";
            String apellido2Decl = rcn.getSegundoApellidoDeclarante() != null ? rcn.getSegundoApellidoDeclarante() : "";
            String nombresDeclarante = nombre1Decl + " " + nombre2Decl + " " + apellido1Decl + " " + apellido2Decl;
            getDeclaranteImplicado().setNombres(nombresDeclarante != null ? nombresDeclarante.trim() : "");
            getDeclaranteImplicado().setPrimerNombre(rcn.getPrimerNombreDeclarante() != null ? rcn.getPrimerNombreDeclarante() : "");
            getDeclaranteImplicado().setSegundoNombre(rcn.getSegundoNombreDeclarante() != null ? rcn.getSegundoNombreDeclarante() : "");
            getDeclaranteImplicado().setPrimerApellido(rcn.getPrimerApellidoDeclarante() != null ? rcn.getPrimerApellidoDeclarante() : "");
            getDeclaranteImplicado().setSegundoApellido(rcn.getSegundoApellidoDeclarante() != null ? rcn.getSegundoApellidoDeclarante() : "");
            boolean existeImplicadoDeclarante = buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCN, getDeclaranteImplicado().getIdRcx());
//            boolean existeImplicadoDeclarante = buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                    TipoImplicados.DECLARANTE.getCodigo(), RCN, getDeclaranteImplicado().getIdRcx());
            if (existeImplicadoDeclarante) {
                implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getDeclaranteImplicado().setFirma(implicadoDeclarante.getDificultadFirma() != null && !implicadoDeclarante.getDificultadFirma().isEmpty());
                getDeclaranteImplicado().setObservacionesFirma(implicadoDeclarante.getDificultadFirma());
                getDeclaranteImplicado().setHuella(implicadoDeclarante.getDificultadHuella() != null && !implicadoDeclarante.getDificultadHuella().isEmpty());
                getDeclaranteImplicado().setObservacionesHuella(implicadoDeclarante.getDificultadHuella());
            } else {
                implicadoDeclarante = new Firmahuellaimplicados();
                implicadoDeclarante.setTipoRcx(RCN);
                implicadoDeclarante.setIdRcx(rcn.getIdRCN());
                implicadoDeclarante.setTipoImplicado(TipoImplicados.DECLARANTE.getCodigo());
                implicadoDeclarante.setClaseDocumento(getDeclaranteImplicado().getClaseDoc());
                implicadoDeclarante.setDocumentoIdentidad(getDeclaranteImplicado().getNumeroDocumento());
                implicadoDeclarante.setPrimerNombre(getDeclaranteImplicado().getPrimerNombre());
                implicadoDeclarante.setSegundoNombre(getDeclaranteImplicado().getSegundoNombre());
                implicadoDeclarante.setPrimerApellido(getDeclaranteImplicado().getPrimerApellido());
                implicadoDeclarante.setSegundoApellido(getDeclaranteImplicado().getSegundoApellido());
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoDeclarante, true);
                    buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCN, getDeclaranteImplicado().getIdRcx());
//                buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                        TipoImplicados.DECLARANTE.getCodigo(), RCN, getDeclaranteImplicado().getIdRcx());
                    implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                }
            }
            //Primer testigo
            getPrimerTestigoImplicado().setTipoRcx(RCN);
            getPrimerTestigoImplicado().setIdRcx(rcn.getIdRCN());
            getPrimerTestigoImplicado().setClaseDoc(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
            getPrimerTestigoImplicado().setNumeroDocumento(rcn.getNumDocIdentidadTestigo1());
            String nombre1t1 = rcn.getPrimerNombreTestigo1() != null ? rcn.getPrimerNombreTestigo1() : "";
            String nombre2t1 = rcn.getSegundoNombreTestigo1() != null ? rcn.getSegundoNombreTestigo1() : "";
            String apellido1t1 = rcn.getPrimerApellidoTestigo1() != null ? rcn.getPrimerApellidoTestigo1() : "";
            String apellido2t1 = rcn.getSegundoApellidoTestigo1() != null ? rcn.getSegundoApellidoTestigo1() : "";
            String nombresTestigo_1 = nombre1t1 + " " + nombre2t1 + " " + apellido1t1 + " " + apellido2t1;
            getPrimerTestigoImplicado().setPrimerNombre(rcn.getPrimerNombreTestigo1() != null ? rcn.getPrimerNombreTestigo1() : "");
            getPrimerTestigoImplicado().setSegundoNombre(rcn.getSegundoNombreTestigo1() != null ? rcn.getSegundoNombreTestigo1() : "");
            getPrimerTestigoImplicado().setPrimerApellido(rcn.getPrimerApellidoTestigo1() != null ? rcn.getPrimerApellidoTestigo1() : "");
            getPrimerTestigoImplicado().setSegundoApellido(rcn.getSegundoApellidoTestigo1() != null ? rcn.getSegundoApellidoTestigo1() : "");
            getPrimerTestigoImplicado().setNombres(nombresTestigo_1 != null ? nombresTestigo_1.trim() : "");
            boolean existeImplicadoPrimerTestigo = buscarImplicado(TipoImplicados.TESTIGO_1.getCodigo(), RCN, getPrimerTestigoImplicado().getIdRcx());
//            boolean existeImplicadoPrimerTestigo = buscarImplicado(getPrimerTestigoImplicado().getNumeroDocumento(), getPrimerTestigoImplicado().getClaseDoc(),
//                    TipoImplicados.TESTIGO_1.getCodigo(), RCN, getPrimerTestigoImplicado().getIdRcx());
            if (existeImplicadoPrimerTestigo) {
                implicadoPrimerTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getPrimerTestigoImplicado().setFirma(implicadoPrimerTestigo.getDificultadFirma() != null && !implicadoPrimerTestigo.getDificultadFirma().isEmpty());
                getPrimerTestigoImplicado().setObservacionesFirma(implicadoPrimerTestigo.getDificultadFirma());
                getPrimerTestigoImplicado().setHuella(implicadoPrimerTestigo.getDificultadHuella() != null && !implicadoPrimerTestigo.getDificultadHuella().isEmpty());
                getPrimerTestigoImplicado().setObservacionesHuella(implicadoPrimerTestigo.getDificultadHuella());
            } else {
                implicadoPrimerTestigo = new Firmahuellaimplicados();
                implicadoPrimerTestigo.setTipoRcx(RCN);
                implicadoPrimerTestigo.setIdRcx(getPrimerTestigoImplicado().getIdRcx());
                implicadoPrimerTestigo.setTipoImplicado(TipoImplicados.TESTIGO_1.getCodigo());
                implicadoPrimerTestigo.setClaseDocumento(getPrimerTestigoImplicado().getClaseDoc());
                implicadoPrimerTestigo.setDocumentoIdentidad(getPrimerTestigoImplicado().getNumeroDocumento());
                implicadoPrimerTestigo.setPrimerNombre(getPrimerTestigoImplicado().getPrimerNombre());
                implicadoPrimerTestigo.setSegundoNombre(getPrimerTestigoImplicado().getSegundoNombre());
                implicadoPrimerTestigo.setPrimerApellido(getPrimerTestigoImplicado().getPrimerApellido());
                implicadoPrimerTestigo.setSegundoApellido(getPrimerTestigoImplicado().getSegundoApellido());
                if (implicadoPrimerTestigo.getClaseDocumento() != null && !implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                    if (tipoDeclarante.equals("N")) {
                        guardarInscritoImplicados(implicadoPrimerTestigo, true);
                        buscarImplicado(TipoImplicados.TESTIGO_1.getCodigo(), RCN, getPrimerTestigoImplicado().getIdRcx());
//                    buscarImplicado(getPrimerTestigoImplicado().getNumeroDocumento(), getPrimerTestigoImplicado().getClaseDoc(),
//                            TipoImplicados.TESTIGO_1.getCodigo(), RCN, getPrimerTestigoImplicado().getIdRcx());
                        implicadoPrimerTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                    }
                }
            }
            //Segundo testigo
            getSegundoTestigoImplicado().setTipoRcx(RCN);
            getSegundoTestigoImplicado().setIdRcx(rcn.getIdRCN());
            getSegundoTestigoImplicado().setClaseDoc(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
            getSegundoTestigoImplicado().setNumeroDocumento(rcn.getNumDocIdentidadTestigo2());
            String nombre1t2 = rcn.getPrimerNombreTestigo2() != null ? rcn.getPrimerNombreTestigo2() : "";
            String nombre2t2 = rcn.getSegundoNombreTestigo2() != null ? rcn.getSegundoNombreTestigo2() : "";
            String apellido1t2 = rcn.getPrimerApellidoTestigo2() != null ? rcn.getPrimerApellidoTestigo2() : "";
            String apellido2t2 = rcn.getSegundoApellidoTestigo2() != null ? rcn.getSegundoApellidoTestigo2() : "";
            String nombresTestigo_2 = nombre1t2 + " " + nombre2t2 + " " + apellido1t2 + " " + apellido2t2;
            getSegundoTestigoImplicado().setPrimerNombre(rcn.getPrimerNombreTestigo2() != null ? rcn.getPrimerNombreTestigo2() : "");
            getSegundoTestigoImplicado().setSegundoNombre(rcn.getSegundoNombreTestigo2() != null ? rcn.getSegundoNombreTestigo2() : "");
            getSegundoTestigoImplicado().setPrimerApellido(rcn.getPrimerApellidoTestigo2() != null ? rcn.getPrimerApellidoTestigo2() : "");
            getSegundoTestigoImplicado().setSegundoApellido(rcn.getSegundoApellidoTestigo2() != null ? rcn.getSegundoApellidoTestigo2() : "");
            getSegundoTestigoImplicado().setNombres(nombresTestigo_2 != null ? nombresTestigo_2.trim() : "");
            boolean existeImplicadoSegundoTestigo = buscarImplicado(TipoImplicados.TESTIGO_2.getCodigo(), RCN, getSegundoTestigoImplicado().getIdRcx());
//            boolean existeImplicadoSegundoTestigo = buscarImplicado(getSegundoTestigoImplicado().getNumeroDocumento(), getSegundoTestigoImplicado().getClaseDoc(),
//                    TipoImplicados.TESTIGO_2.getCodigo(), RCN, getSegundoTestigoImplicado().getIdRcx());
            if (existeImplicadoSegundoTestigo) {
                implicadoSegundoTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getSegundoTestigoImplicado().setFirma(implicadoSegundoTestigo.getDificultadFirma() != null && !implicadoSegundoTestigo.getDificultadFirma().isEmpty());
                getSegundoTestigoImplicado().setObservacionesFirma(implicadoSegundoTestigo.getDificultadFirma());
                getSegundoTestigoImplicado().setHuella(implicadoSegundoTestigo.getDificultadHuella() != null && !implicadoSegundoTestigo.getDificultadHuella().isEmpty());
                getSegundoTestigoImplicado().setObservacionesHuella(implicadoSegundoTestigo.getDificultadHuella());
            } else {
                implicadoSegundoTestigo = new Firmahuellaimplicados();
                implicadoSegundoTestigo.setTipoRcx(RCN);
                implicadoSegundoTestigo.setTipoImplicado(TipoImplicados.TESTIGO_2.getCodigo());
                implicadoSegundoTestigo.setIdRcx(getSegundoTestigoImplicado().getIdRcx());
                implicadoSegundoTestigo.setClaseDocumento(getSegundoTestigoImplicado().getClaseDoc());
                implicadoSegundoTestigo.setDocumentoIdentidad(getSegundoTestigoImplicado().getNumeroDocumento());
                implicadoSegundoTestigo.setPrimerNombre(getSegundoTestigoImplicado().getPrimerNombre());
                implicadoSegundoTestigo.setSegundoNombre(getSegundoTestigoImplicado().getSegundoNombre());
                implicadoSegundoTestigo.setPrimerApellido(getSegundoTestigoImplicado().getPrimerApellido());
                implicadoSegundoTestigo.setSegundoApellido(getSegundoTestigoImplicado().getSegundoApellido());
                if (implicadoSegundoTestigo.getClaseDocumento() != null && !implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                    if (tipoDeclarante.equals("N")) {
                        guardarInscritoImplicados(implicadoSegundoTestigo, true);
                        buscarImplicado(TipoImplicados.TESTIGO_2.getCodigo(), RCN, getSegundoTestigoImplicado().getIdRcx());
//                    buscarImplicado(getSegundoTestigoImplicado().getNumeroDocumento(), getSegundoTestigoImplicado().getClaseDoc(),
//                            TipoImplicados.TESTIGO_2.getCodigo(), RCN, getSegundoTestigoImplicado().getIdRcx());
                        implicadoSegundoTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                    }
                }
            }
            //Padre
            getPadreImplicado().setTipoRcx(RCN);
            getPadreImplicado().setIdRcx(rcn.getIdRCN());
            getPadreImplicado().setClaseDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : "");
            getPadreImplicado().setNumeroDocumento(rcn.getNumeroDocIdentidadPadre());
            String nombre1Padre = rcn.getPrimerNombrePadre() != null ? rcn.getPrimerNombrePadre() : "";
            String nombre2Padre = rcn.getSegundoNombrePadre() != null ? rcn.getSegundoNombrePadre() : "";
            String apellido1Padre = rcn.getPrimerApellidoPadre() != null ? rcn.getPrimerApellidoPadre() : "";
            String apellido2Padre = rcn.getSegundoApellidoPadre() != null ? rcn.getSegundoApellidoPadre() : "";
            String nombresPadre = nombre1Padre + " " + nombre2Padre + " " + apellido1Padre + " " + apellido2Padre;
            getPadreImplicado().setPrimerNombre(rcn.getPrimerNombrePadre() != null ? rcn.getPrimerNombrePadre() : "");
            getPadreImplicado().setSegundoNombre(rcn.getSegundoNombrePadre() != null ? rcn.getSegundoNombrePadre() : "");
            getPadreImplicado().setPrimerApellido(rcn.getPrimerApellidoPadre() != null ? rcn.getPrimerApellidoPadre() : "");
            getPadreImplicado().setSegundoApellido(rcn.getSegundoApellidoPadre() != null ? rcn.getSegundoApellidoPadre() : "");
            getPadreImplicado().setNombres(nombresPadre != null ? nombresPadre.trim() : "");
            getPadreImplicado().setReconocimientoPaterno(rcn.getReconocimientoPaterno() != null ? rcn.getReconocimientoPaterno().toString() : "");
            getPadreImplicado().setFiliacion(rcn.getTipoFiliacion() != null ? rcn.getTipoFiliacion().getCodTipoFiliacion().toString() : "");
            //si b es true, entonces los campos son habilitados,
            boolean b = (getPadreImplicado().getReconocimientoPaterno() != null && getPadreImplicado().getReconocimientoPaterno().equals("1"))
                    || (getPadreImplicado().getFiliacion() != null && getPadreImplicado().getFiliacion().equals("R"));
            getPadreImplicado().setHabilitaPadreFirma(!b);
            boolean existeImplicadoPadre = buscarImplicado(TipoImplicados.PADRE.getCodigo(), RCN, getPadreImplicado().getIdRcx());
//            boolean existeImplicadoPadre = buscarImplicado(getPadreImplicado().getNumeroDocumento(), getPadreImplicado().getClaseDoc(),
//                    TipoImplicados.PADRE.getCodigo(), RCN, getPadreImplicado().getIdRcx());
            if (existeImplicadoPadre) {
                implicadoPadre = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getPadreImplicado().setFirma(implicadoPadre.getDificultadFirma() != null && !implicadoPadre.getDificultadFirma().isEmpty());
                getPadreImplicado().setObservacionesFirma(implicadoPadre.getDificultadFirma());
                getPadreImplicado().setHuella(implicadoPadre.getDificultadHuella() != null && !implicadoPadre.getDificultadHuella().isEmpty());
                getPadreImplicado().setObservacionesHuella(implicadoPadre.getDificultadHuella());
            } else {
                if (implicadoPadre == null) {
                    implicadoPadre = new Firmahuellaimplicados();
                }
                implicadoPadre.setTipoRcx(RCN);
                implicadoPadre.setTipoImplicado(TipoImplicados.PADRE.getCodigo());
                implicadoPadre.setIdRcx(getPadreImplicado().getIdRcx());
                implicadoPadre.setClaseDocumento(getPadreImplicado().getClaseDoc());
                implicadoPadre.setDocumentoIdentidad(getPadreImplicado().getNumeroDocumento());
                implicadoPadre.setPrimerNombre(getPadreImplicado().getPrimerNombre());
                implicadoPadre.setSegundoNombre(getPadreImplicado().getSegundoNombre());
                implicadoPadre.setPrimerApellido(getPadreImplicado().getPrimerApellido());
                implicadoPadre.setSegundoApellido(getPadreImplicado().getSegundoApellido());
                if (implicadoPadre.getClaseDocumento() != null && !implicadoPadre.getClaseDocumento().equals("SI")) {
                    if (!getPadreImplicado().isHabilitaPadreFirma()) {
                        if (tipoDeclarante.equals("N")) {
                            guardarInscritoImplicados(implicadoPadre, true);
                            buscarImplicado(TipoImplicados.PADRE.getCodigo(), RCN, getPadreImplicado().getIdRcx());
//                        buscarImplicado(getPadreImplicado().getNumeroDocumento(), getPadreImplicado().getClaseDoc(),
//                                TipoImplicados.PADRE.getCodigo(), RCN, getPadreImplicado().getIdRcx());
                            implicadoPadre = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                        }
                    }
                }
            }
        } else if (objRcx instanceof Rcm) {
            Rcm rcm = (Rcm) objRcx;
            codigoOficinaRcxSeleccionado = rcm.getCodOficinaRCM().getCodOficina();
            tipoDeclarante = rcm.getTipoDeclarante() == null ? "N" : rcm.getTipoDeclarante();
            if (rcm.getTipoDeclarante() != null && rcm.getTipoDeclarante().equals("J")) {
                renderMensajePersonaJuriduca = true;
                RequestContext.getCurrentInstance().execute("PF('dlgFirma').hide();");
                return;
            }
            //carga si existe un firmante a ruego
            consultarFirmanteRuego(RCM, rcm.getIdRCM());

            setRenderImplicadoPadre(Boolean.FALSE);
            setRenderImplicadoTestigos(Boolean.FALSE);
            //Declarante
            getDeclaranteImplicado().setTipoRcx(RCM);
            getDeclaranteImplicado().setIdRcx(rcm.getIdRCM());
            getDeclaranteImplicado().setClaseDoc(rcm.getClaseDocDeclarante() != null ? rcm.getClaseDocDeclarante().getClaseDoc() : "");
            getDeclaranteImplicado().setNumeroDocumento(rcm.getNumDocDeclarante());
            String nombre1Decl = rcm.getPrimerNombreDenunciante() != null ? rcm.getPrimerNombreDenunciante() : "";
            String nombre2Decl = rcm.getSegundoNombreDenunciante() != null ? rcm.getSegundoNombreDenunciante() : "";
            String apellido1Decl = rcm.getPrimerApellidoDenunciante() != null ? rcm.getPrimerApellidoDenunciante() : "";
            String apellido2Decl = rcm.getSegundoApellidoDenunciante() != null ? rcm.getSegundoApellidoDenunciante() : "";
            String nombresDeclarante = nombre1Decl + " " + nombre2Decl + " " + apellido1Decl + " " + apellido2Decl;
            getDeclaranteImplicado().setPrimerNombre(rcm.getPrimerNombreDenunciante() != null ? rcm.getPrimerNombreDenunciante() : "");
            getDeclaranteImplicado().setSegundoNombre(rcm.getSegundoNombreDenunciante() != null ? rcm.getSegundoNombreDenunciante() : "");
            getDeclaranteImplicado().setPrimerApellido(rcm.getPrimerApellidoDenunciante() != null ? rcm.getPrimerApellidoDenunciante() : "");
            getDeclaranteImplicado().setSegundoApellido(rcm.getSegundoApellidoDenunciante() != null ? rcm.getSegundoApellidoDenunciante() : "");
            getDeclaranteImplicado().setNombres(nombresDeclarante != null ? nombresDeclarante.trim() : "");
            boolean existeImplicadoDeclarante = buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCM, getDeclaranteImplicado().getIdRcx());
//            boolean existeImplicadoDeclarante = buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                    TipoImplicados.DECLARANTE.getCodigo(), RCM, getDeclaranteImplicado().getIdRcx());
            if (existeImplicadoDeclarante) {
                implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getDeclaranteImplicado().setFirma(implicadoDeclarante.getDificultadFirma() != null && !implicadoDeclarante.getDificultadFirma().isEmpty());
                getDeclaranteImplicado().setObservacionesFirma(implicadoDeclarante.getDificultadFirma());
                getDeclaranteImplicado().setHuella(implicadoDeclarante.getDificultadHuella() != null && !implicadoDeclarante.getDificultadHuella().isEmpty());
                getDeclaranteImplicado().setObservacionesHuella(implicadoDeclarante.getDificultadHuella());
            } else {
                implicadoDeclarante = new Firmahuellaimplicados();
                implicadoDeclarante.setTipoRcx(RCM);
                implicadoDeclarante.setTipoImplicado(TipoImplicados.DECLARANTE.getCodigo());
                implicadoDeclarante.setIdRcx(getDeclaranteImplicado().getIdRcx());
                implicadoDeclarante.setClaseDocumento(getDeclaranteImplicado().getClaseDoc());
                implicadoDeclarante.setDocumentoIdentidad(getDeclaranteImplicado().getNumeroDocumento());
                implicadoDeclarante.setPrimerNombre(getDeclaranteImplicado().getPrimerNombre());
                implicadoDeclarante.setSegundoNombre(getDeclaranteImplicado().getSegundoNombre());
                implicadoDeclarante.setPrimerApellido(getDeclaranteImplicado().getPrimerApellido());
                implicadoDeclarante.setSegundoApellido(getDeclaranteImplicado().getSegundoApellido());
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoDeclarante, true);
                    buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCM, getDeclaranteImplicado().getIdRcx());
//                buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                        TipoImplicados.DECLARANTE.getCodigo(), RCM, getDeclaranteImplicado().getIdRcx());
                    implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                }
            }
        } else if (objRcx instanceof Rcd) {
            Rcd rcd = (Rcd) objRcx;
            tipoDeclarante = rcd.getTipoDeclarante() == null ? "N" : rcd.getTipoDeclarante().toString();
            codigoOficinaRcxSeleccionado = rcd.getCodOficinaRCD().getCodOficina();
            if (rcd.getTipoDeclarante() != null && rcd.getTipoDeclarante().toString().equals("J")) {
                renderMensajePersonaJuriduca = true;
                RequestContext.getCurrentInstance().execute("PF('dlgFirma').hide();");
                return;
            }
            //carga si existe un firmante a ruego
            consultarFirmanteRuego(RCD, rcd.getIdRCD());

            setRenderImplicadoPadre(Boolean.FALSE);
            setRenderImplicadoTestigos(Boolean.TRUE);
            //Declarante  
            getDeclaranteImplicado().setTipoRcx(RCD);
            getDeclaranteImplicado().setIdRcx(rcd.getIdRCD());
            getDeclaranteImplicado().setClaseDoc(rcd.getClaseDocIdentidadDenunciante() != null ? rcd.getClaseDocIdentidadDenunciante().getClaseDoc() : "");
            getDeclaranteImplicado().setNumeroDocumento(rcd.getNumDocIdentidadDenunciante());
            String nombre1Decl = rcd.getNombre1Denunciante() != null ? rcd.getNombre1Denunciante() : "";
            String nombre2Decl = rcd.getNombre2Denunciante() != null ? rcd.getNombre2Denunciante() : "";
            String apellido1Decl = rcd.getApellido1Denunciante() != null ? rcd.getApellido1Denunciante() : "";
            String apellido2Decl = rcd.getApellido2Denunciante() != null ? rcd.getApellido2Denunciante() : "";
            String nombresDeclarante = nombre1Decl + " " + nombre2Decl + " " + apellido1Decl + " " + apellido2Decl;
            getDeclaranteImplicado().setPrimerNombre(rcd.getNombre1Denunciante() != null ? rcd.getNombre1Denunciante() : "");
            getDeclaranteImplicado().setSegundoNombre(rcd.getNombre2Denunciante() != null ? rcd.getNombre2Denunciante() : "");
            getDeclaranteImplicado().setPrimerApellido(rcd.getApellido1Denunciante() != null ? rcd.getApellido1Denunciante() : "");
            getDeclaranteImplicado().setSegundoApellido(rcd.getApellido2Denunciante() != null ? rcd.getApellido2Denunciante() : "");
            getDeclaranteImplicado().setNombres(nombresDeclarante != null ? nombresDeclarante.trim() : "");
            boolean existeImplicadoDeclarante = buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCD, getDeclaranteImplicado().getIdRcx());
//            boolean existeImplicadoDeclarante = buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                    TipoImplicados.DECLARANTE.getCodigo(), RCD, getDeclaranteImplicado().getIdRcx());
            if (existeImplicadoDeclarante) {
                implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getDeclaranteImplicado().setFirma(implicadoDeclarante.getDificultadFirma() != null && !implicadoDeclarante.getDificultadFirma().isEmpty());
                getDeclaranteImplicado().setObservacionesFirma(implicadoDeclarante.getDificultadFirma());
                getDeclaranteImplicado().setHuella(implicadoDeclarante.getDificultadHuella() != null && !implicadoDeclarante.getDificultadHuella().isEmpty());
                getDeclaranteImplicado().setObservacionesHuella(implicadoDeclarante.getDificultadHuella());
            } else {
                implicadoDeclarante = new Firmahuellaimplicados();
                implicadoDeclarante.setTipoRcx(RCD);
                implicadoDeclarante.setTipoImplicado(TipoImplicados.DECLARANTE.getCodigo());
                implicadoDeclarante.setIdRcx(getDeclaranteImplicado().getIdRcx());
                implicadoDeclarante.setClaseDocumento(getDeclaranteImplicado().getClaseDoc());
                implicadoDeclarante.setDocumentoIdentidad(getDeclaranteImplicado().getNumeroDocumento());
                implicadoDeclarante.setPrimerNombre(getDeclaranteImplicado().getPrimerNombre());
                implicadoDeclarante.setSegundoNombre(getDeclaranteImplicado().getSegundoNombre());
                implicadoDeclarante.setPrimerApellido(getDeclaranteImplicado().getPrimerApellido());
                implicadoDeclarante.setSegundoApellido(getDeclaranteImplicado().getSegundoApellido());
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoDeclarante, true);
                    buscarImplicado(TipoImplicados.DECLARANTE.getCodigo(), RCD, getDeclaranteImplicado().getIdRcx());
//                buscarImplicado(getDeclaranteImplicado().getNumeroDocumento(), getDeclaranteImplicado().getClaseDoc(),
//                        TipoImplicados.DECLARANTE.getCodigo(), RCD, getDeclaranteImplicado().getIdRcx());
                    implicadoDeclarante = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                }
            }
            //Primer testigo
            getPrimerTestigoImplicado().setTipoRcx(RCD);
            getPrimerTestigoImplicado().setIdRcx(rcd.getIdRCD());
            getPrimerTestigoImplicado().setClaseDoc(rcd.getClaseDocIdentidadTestigo1() != null ? rcd.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
            getPrimerTestigoImplicado().setNumeroDocumento(rcd.getNumDocIdentidadTestigo1());
            String nombre1t1 = rcd.getNombre1Testigo1() != null ? rcd.getNombre1Testigo1() : "";
            String nombre2t1 = rcd.getNombre2Testigo1() != null ? rcd.getNombre2Testigo1() : "";
            String apellido1t1 = rcd.getApellido1Testigo1() != null ? rcd.getApellido1Testigo1() : "";
            String apellido2t1 = rcd.getApellido2Testigo1() != null ? rcd.getApellido2Testigo1() : "";
            String nombresTestigo_1 = nombre1t1 + " " + nombre2t1 + " " + apellido1t1 + " " + apellido2t1;
            getPrimerTestigoImplicado().setPrimerNombre(rcd.getNombre1Testigo1() != null ? rcd.getNombre1Testigo1() : "");
            getPrimerTestigoImplicado().setSegundoNombre(rcd.getNombre2Testigo1() != null ? rcd.getNombre2Testigo1() : "");
            getPrimerTestigoImplicado().setPrimerApellido(rcd.getApellido1Testigo1() != null ? rcd.getApellido1Testigo1() : "");
            getPrimerTestigoImplicado().setSegundoApellido(rcd.getApellido2Testigo1() != null ? rcd.getApellido2Testigo1() : "");
            getPrimerTestigoImplicado().setNombres(nombresTestigo_1 != null ? nombresTestigo_1.trim() : "");
            boolean existeImplicadoPrimerTestigo = buscarImplicado(TipoImplicados.TESTIGO_1.getCodigo(), RCD, getPrimerTestigoImplicado().getIdRcx());
//            boolean existeImplicadoPrimerTestigo = buscarImplicado(getPrimerTestigoImplicado().getNumeroDocumento(), getPrimerTestigoImplicado().getClaseDoc(),
//                    TipoImplicados.TESTIGO_1.getCodigo(), RCD, getPrimerTestigoImplicado().getIdRcx());
            if (existeImplicadoPrimerTestigo) {
                implicadoPrimerTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getPrimerTestigoImplicado().setFirma(implicadoPrimerTestigo.getDificultadFirma() != null && !implicadoPrimerTestigo.getDificultadFirma().isEmpty());
                getPrimerTestigoImplicado().setObservacionesFirma(implicadoPrimerTestigo.getDificultadFirma());
                getPrimerTestigoImplicado().setHuella(implicadoPrimerTestigo.getDificultadHuella() != null && !implicadoPrimerTestigo.getDificultadHuella().isEmpty());
                getPrimerTestigoImplicado().setObservacionesHuella(implicadoPrimerTestigo.getDificultadHuella());
            } else {
                implicadoPrimerTestigo = new Firmahuellaimplicados();
                implicadoPrimerTestigo.setTipoRcx(RCD);
                implicadoPrimerTestigo.setTipoImplicado(TipoImplicados.TESTIGO_1.getCodigo());
                implicadoPrimerTestigo.setIdRcx(getPrimerTestigoImplicado().getIdRcx());
                implicadoPrimerTestigo.setClaseDocumento(getPrimerTestigoImplicado().getClaseDoc());
                implicadoPrimerTestigo.setDocumentoIdentidad(getPrimerTestigoImplicado().getNumeroDocumento());
                implicadoPrimerTestigo.setPrimerNombre(getPrimerTestigoImplicado().getPrimerNombre());
                implicadoPrimerTestigo.setSegundoNombre(getPrimerTestigoImplicado().getSegundoNombre());
                implicadoPrimerTestigo.setPrimerApellido(getPrimerTestigoImplicado().getPrimerApellido());
                implicadoPrimerTestigo.setSegundoApellido(getPrimerTestigoImplicado().getSegundoApellido());
                if (implicadoPrimerTestigo.getClaseDocumento() != null && !implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                    if (tipoDeclarante.equals("N")) {
                        guardarInscritoImplicados(implicadoPrimerTestigo, true);
                        buscarImplicado(TipoImplicados.TESTIGO_1.getCodigo(), RCD, getPrimerTestigoImplicado().getIdRcx());
//                    buscarImplicado(getPrimerTestigoImplicado().getNumeroDocumento(), getPrimerTestigoImplicado().getClaseDoc(),
//                            TipoImplicados.TESTIGO_1.getCodigo(), RCD, getPrimerTestigoImplicado().getIdRcx());
                        implicadoPrimerTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                    }
                }
            }
            //Segundo testigo
            getSegundoTestigoImplicado().setTipoRcx(RCD);
            getSegundoTestigoImplicado().setIdRcx(rcd.getIdRCD());
            getSegundoTestigoImplicado().setClaseDoc(rcd.getClaseDocIdentidadTestigo2() != null ? rcd.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
            getSegundoTestigoImplicado().setNumeroDocumento(rcd.getNumDocIdentidadTestigo2());
            String nombre1t2 = rcd.getNombre1Testigo2() != null ? rcd.getNombre1Testigo2() : "";
            String nombre2t2 = rcd.getNombre2Testigo2() != null ? rcd.getNombre2Testigo2() : "";
            String apellido1t2 = rcd.getApellido1Testigo2() != null ? rcd.getApellido1Testigo2() : "";
            String apellido2t2 = rcd.getApellido2Testigo2() != null ? rcd.getApellido2Testigo2() : "";
            String nombresTestigo_2 = nombre1t2 + " " + nombre2t2 + " " + apellido1t2 + " " + apellido2t2;
            getSegundoTestigoImplicado().setPrimerNombre(rcd.getNombre1Testigo2() != null ? rcd.getNombre1Testigo2() : "");
            getSegundoTestigoImplicado().setSegundoNombre(rcd.getNombre2Testigo2() != null ? rcd.getNombre2Testigo2() : "");
            getSegundoTestigoImplicado().setPrimerApellido(rcd.getApellido1Testigo2() != null ? rcd.getApellido1Testigo2() : "");
            getSegundoTestigoImplicado().setSegundoApellido(rcd.getApellido2Testigo2() != null ? rcd.getApellido2Testigo2() : "");
            getSegundoTestigoImplicado().setNombres(nombresTestigo_2 != null ? nombresTestigo_2.trim() : "");
            boolean existeImplicadoSegundoTestigo = buscarImplicado(TipoImplicados.TESTIGO_2.getCodigo(), RCD, getSegundoTestigoImplicado().getIdRcx());
//            boolean existeImplicadoSegundoTestigo = buscarImplicado(getSegundoTestigoImplicado().getNumeroDocumento(), getSegundoTestigoImplicado().getClaseDoc(),
//                    TipoImplicados.TESTIGO_2.getCodigo(), RCD, getSegundoTestigoImplicado().getIdRcx());
            if (existeImplicadoSegundoTestigo) {
                implicadoSegundoTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                getSegundoTestigoImplicado().setFirma(implicadoSegundoTestigo.getDificultadFirma() != null && !implicadoSegundoTestigo.getDificultadFirma().isEmpty());
                getSegundoTestigoImplicado().setObservacionesFirma(implicadoSegundoTestigo.getDificultadFirma());
                getSegundoTestigoImplicado().setHuella(implicadoSegundoTestigo.getDificultadHuella() != null && !implicadoSegundoTestigo.getDificultadHuella().isEmpty());
                getSegundoTestigoImplicado().setObservacionesHuella(implicadoSegundoTestigo.getDificultadHuella());
            } else {
                implicadoSegundoTestigo = new Firmahuellaimplicados();
                implicadoSegundoTestigo.setTipoRcx(RCD);
                implicadoSegundoTestigo.setTipoImplicado(TipoImplicados.TESTIGO_2.getCodigo());
                implicadoSegundoTestigo.setIdRcx(getSegundoTestigoImplicado().getIdRcx());
                implicadoSegundoTestigo.setClaseDocumento(getSegundoTestigoImplicado().getClaseDoc());
                implicadoSegundoTestigo.setDocumentoIdentidad(getSegundoTestigoImplicado().getNumeroDocumento());
                implicadoSegundoTestigo.setPrimerNombre(getSegundoTestigoImplicado().getPrimerNombre());
                implicadoSegundoTestigo.setSegundoNombre(getSegundoTestigoImplicado().getSegundoNombre());
                implicadoSegundoTestigo.setPrimerApellido(getSegundoTestigoImplicado().getPrimerApellido());
                implicadoSegundoTestigo.setSegundoApellido(getSegundoTestigoImplicado().getSegundoApellido());
                if (implicadoSegundoTestigo.getClaseDocumento() != null && !implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                    if (tipoDeclarante.equals("N")) {
                        guardarInscritoImplicados(implicadoSegundoTestigo, true);
                    }
//                    buscarImplicado(getSegundoTestigoImplicado().getNumeroDocumento(), getSegundoTestigoImplicado().getClaseDoc(),
//                            TipoImplicados.TESTIGO_2.getCodigo(), RCD, getSegundoTestigoImplicado().getIdRcx());
//                    implicadoSegundoTestigo = (Firmahuellaimplicados) objFirmaHuellaImplicados;
                }
            }
        }
        listenerAsignarHuellaFirmaImplicados();
        listenerCamposHuellaFirmaRenderFirmanteRuego();
        botonGuardarImplicados();
        RequestContext.getCurrentInstance().execute("PF('dlgFirma').hide();");
    }

    /**
     * Guarda los cambios realizados en el formulario
     */
    public void botonInterfazGuardarCambios() {
        if (renderFirmanteRuego) {
            if (firmanteRuego != null && firmanteRuego.getNumeroDocumento() != null && !firmanteRuego.getNumeroDocumento().isEmpty()) {
                botonGuardarImplicados();
                botonGuardarImplicados();
                showInfoMessage("Cambios guardados");
            } else {
                showWarningMessage("Numero de documento del firmante a ruego es obligatorio");
            }
        } else {
            botonGuardarImplicados();
            botonGuardarImplicados();
            showInfoMessage("Cambios guardados");
        }
    }

    /**
     * Guarda todos los implicados que tiene el rcx seleccionado
     */
    public void botonGuardarImplicados() {
        listenerAsignarHuellaFirmaImplicados();
        if (implicadoDeclarante != null) {
            implicadoDeclarante.setDificultadFirma(declaranteImplicado.getObservacionesFirma());
            implicadoDeclarante.setDificultadHuella(declaranteImplicado.getObservacionesHuella());
            if (padreIgualDeclarante) {
                implicadoPadre.setDificultadFirma(declaranteImplicado.getObservacionesFirma());
                implicadoPadre.setDificultadHuella(declaranteImplicado.getObservacionesHuella());
                if (declaranteImplicado.getObservacionesFirma() != null && !declaranteImplicado.getObservacionesFirma().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoPadre.getFirmaImagen());
                    if (implicadoPadre.getHuellaImagen() != null) {
                        actualizarFechaVinculacionANull(implicadoPadre.getHuellaImagen());
                    }
                    implicadoPadre.setFirmaImagen(null);
                    implicadoPadre.setHuellaImagen(null);
                    implicadoPadre.setDificultadHuella(null);
                    padreImplicado.setObservacionesHuella(null);

                }
                if (declaranteImplicado.getObservacionesHuella() != null && !declaranteImplicado.getObservacionesHuella().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoPadre.getHuellaImagen());
                    implicadoPadre.setHuellaImagen(null);
                }
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoPadre, false);
                }
            }
            if (declaranteImplicado.getObservacionesFirma() != null && !declaranteImplicado.getObservacionesFirma().isEmpty()) {
                actualizarFechaVinculacionANull(implicadoDeclarante.getFirmaImagen());
                if (implicadoDeclarante.getHuellaImagen() != null) {
                    actualizarFechaVinculacionANull(implicadoDeclarante.getHuellaImagen());
                }
                implicadoDeclarante.setHuellaImagen(null);
                implicadoDeclarante.setDificultadHuella(null);
                implicadoDeclarante.setFirmaImagen(null);
                declaranteImplicado.setHuella(false);
                declaranteImplicado.setObservacionesHuella(null);
            }
            if (declaranteImplicado.getObservacionesHuella() != null && !declaranteImplicado.getObservacionesHuella().isEmpty()) {
                actualizarFechaVinculacionANull(implicadoDeclarante.getHuellaImagen());
                implicadoDeclarante.setHuellaImagen(null);
            }
            if (tipoDeclarante.equals("N")) {
                guardarInscritoImplicados(implicadoDeclarante, false);
            }
        }
        if (implicadoInscrito != null) {
            implicadoInscrito.setDificultadHuella(inscritoImplicado.getDificultadTecnicaHuellaDerDescripcion());
            implicadoInscrito.setDificultadHuellaIzq(inscritoImplicado.getDificultadTecnicaHuellaIzqDescripcion());
            implicadoInscrito.setDificultadPlantar(inscritoImplicado.getDificultadTecnicaPlantarDescripcion());
            if (inscritoImplicado.getDificultadTecnicaHuellaDerDescripcion() != null && !inscritoImplicado.getDificultadTecnicaHuellaDerDescripcion().isEmpty()) {
                actualizarFechaVinculacionANull(implicadoInscrito.getHuellaImagen());
                implicadoInscrito.setHuellaImagen(null);
            }
            if (inscritoImplicado.getDificultadTecnicaHuellaIzqDescripcion() != null && !inscritoImplicado.getDificultadTecnicaHuellaIzqDescripcion().isEmpty()) {
                actualizarFechaVinculacionANull(implicadoInscrito.getHuellaImagenIzq());
                implicadoInscrito.setHuellaImagenIzq(null);
            }
            if (inscritoImplicado.getDificultadTecnicaPlantarDescripcion() != null && !inscritoImplicado.getDificultadTecnicaPlantarDescripcion().isEmpty()) {
                actualizarFechaVinculacionANull(implicadoInscrito.getPlantarImagen());
                implicadoInscrito.setPlantarImagen(null);
            }
            guardarInscritoImplicados(implicadoInscrito, false);
        }
        if (implicadoPadre != null) {
            if (!getPadreImplicado().isHabilitaPadreFirma()) {
                if (!padreIgualDeclarante) {
                    implicadoPadre.setDificultadFirma(padreImplicado.getObservacionesFirma());
                    implicadoPadre.setDificultadHuella(padreImplicado.getObservacionesHuella());

                    if (padreImplicado.getObservacionesFirma() != null && !padreImplicado.getObservacionesFirma().isEmpty()) {
                        actualizarFechaVinculacionANull(implicadoPadre.getFirmaImagen());
                        if (implicadoPadre.getHuellaImagen() != null) {
                            actualizarFechaVinculacionANull(implicadoPadre.getHuellaImagen());
                        }
                        implicadoPadre.setHuellaImagen(null);
                        implicadoPadre.setDificultadHuella(null);
                        implicadoPadre.setFirmaImagen(null);
                        padreImplicado.setObservacionesHuella(null);
                        padreImplicado.setHuella(false);
                    }
                    if (padreImplicado.getObservacionesHuella() != null && !padreImplicado.getObservacionesHuella().isEmpty()) {
                        actualizarFechaVinculacionANull(implicadoPadre.getHuellaImagen());
                        implicadoPadre.setHuellaImagen(null);
                    }
                }
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoPadre, false);
                }
            }

        }
        if (implicadoPrimerTestigo != null) {
            if (!implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                implicadoPrimerTestigo.setDificultadFirma(primerTestigoImplicado.getObservacionesFirma());
                implicadoPrimerTestigo.setDificultadHuella(primerTestigoImplicado.getObservacionesHuella());
                if (primerTestigoImplicado.getObservacionesFirma() != null && !primerTestigoImplicado.getObservacionesFirma().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoPrimerTestigo.getFirmaImagen());
                    if (implicadoPrimerTestigo.getHuellaImagen() != null) {
                        actualizarFechaVinculacionANull(implicadoPrimerTestigo.getHuellaImagen());
                    }
                    implicadoPrimerTestigo.setHuellaImagen(null);
                    implicadoPrimerTestigo.setDificultadHuella(null);
                    implicadoPrimerTestigo.setFirmaImagen(null);
                    primerTestigoImplicado.setHuella(false);
                    primerTestigoImplicado.setObservacionesHuella(null);
                }
                if (primerTestigoImplicado.getObservacionesHuella() != null && !primerTestigoImplicado.getObservacionesHuella().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoPrimerTestigo.getHuellaImagen());
                    implicadoPrimerTestigo.setHuellaImagen(null);
                }
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoPrimerTestigo, false);
                }
            }
        }
        if (implicadoSegundoTestigo != null) {
            if (!implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                implicadoSegundoTestigo.setDificultadFirma(segundoTestigoImplicado.getObservacionesFirma());
                implicadoSegundoTestigo.setDificultadHuella(segundoTestigoImplicado.getObservacionesHuella());
                if (segundoTestigoImplicado.getObservacionesFirma() != null && !segundoTestigoImplicado.getObservacionesFirma().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoSegundoTestigo.getFirmaImagen());
                    if (implicadoSegundoTestigo.getHuellaImagen() != null) {
                        actualizarFechaVinculacionANull(implicadoSegundoTestigo.getHuellaImagen());
                    }
                    implicadoSegundoTestigo.setHuellaImagen(null);
                    implicadoSegundoTestigo.setDificultadHuella(null);
                    implicadoSegundoTestigo.setFirmaImagen(null);
                    segundoTestigoImplicado.setHuella(false);
                    segundoTestigoImplicado.setObservacionesHuella(null);
                }
                if (segundoTestigoImplicado.getObservacionesHuella() != null && !segundoTestigoImplicado.getObservacionesHuella().isEmpty()) {
                    actualizarFechaVinculacionANull(implicadoSegundoTestigo.getHuellaImagen());
                    implicadoSegundoTestigo.setHuellaImagen(null);
                }
                if (tipoDeclarante.equals("N")) {
                    guardarInscritoImplicados(implicadoSegundoTestigo, false);
                }
            }
        }
        if (getFirmanteRuego() != null) {
            if (renderFirmanteRuego) {
                if (implicadoFirmanteRuego == null) {
                    implicadoFirmanteRuego = new Firmahuellaimplicados();
                }
                implicadoFirmanteRuego.setDocumentoIdentidad(getFirmanteRuego().getNumeroDocumento());
                implicadoFirmanteRuego.setClaseDocumento(getFirmanteRuego().getTipoDocumento());
                implicadoFirmanteRuego.setDomicilio(getFirmanteRuego().getDomicilio());
                implicadoFirmanteRuego.setPrimerNombre(getFirmanteRuego().getNombres() != null ? getFirmanteRuego().getNombres().toUpperCase() : "");
                implicadoFirmanteRuego.setSegundoNombre(getFirmanteRuego().getSegundoNombre() != null ? getFirmanteRuego().getSegundoNombre().toUpperCase() : "");
                implicadoFirmanteRuego.setPrimerApellido(getFirmanteRuego().getPrimerApellido() != null ? getFirmanteRuego().getPrimerApellido().toUpperCase() : "");
                implicadoFirmanteRuego.setSegundoApellido(getFirmanteRuego().getSegundoApellido() != null ? getFirmanteRuego().getSegundoApellido().toUpperCase() : "");
                if (implicadoDeclarante != null) {
                    implicadoFirmanteRuego.setTipoRcx(implicadoDeclarante.getTipoRcx());
                    implicadoFirmanteRuego.setIdRcx(implicadoDeclarante.getIdRcx());
                }
                implicadoFirmanteRuego.setTipoImplicado("FR");
                if (firmanteRuego.getNumeroDocumento() != null) {
                    if (renderFirmanteRuego) {
                        if (implicadoFirmanteRuego.getIdfirmaHuellaImplicados() != null) {
                            if (tipoDeclarante.equals("N")) {
                                guardarInscritoImplicados(implicadoFirmanteRuego, false);
                            }
                        } else {
                            if (tipoDeclarante.equals("N")) {
                                guardarInscritoImplicados(implicadoFirmanteRuego, true);
                            }
                        }
                    }
                }
            } else {
                if (implicadoDeclarante != null && implicadoDeclarante.getIdRcx() != null && implicadoDeclarante.getTipoRcx() != null) {
                    Firmahuellaimplicados firmahuellaimplicadosTemp = controladorJpaSircaniFirmahuellaimplicados.find("Firmahuellaimplicados.findByImplicadoRuego",
                            new String[]{"tipoRcx", "idRcx",}, implicadoDeclarante.getTipoRcx(), implicadoDeclarante.getIdRcx());
                    //
                    if (firmahuellaimplicadosTemp != null) {
                        if (firmahuellaimplicadosTemp.getHuellaImagen() != null) {
                            Object temp = controladorJpaSircani.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                                    new String[]{"idImagenFirmaHuellaDigital"}, firmahuellaimplicadosTemp.getHuellaImagen());
                            if (temp != null) {
                                Capturafirmahuelladigital entidad = (Capturafirmahuelladigital) temp;
                                entidad.setFechaVinculacion(null);
                                try {
                                    controladorJpaSircani.edit(entidad);
                                } catch (Exception ex) {
                                    Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
                                }
                            }
                        }
                        if (firmahuellaimplicadosTemp.getFirmaImagen() != null) {
                            Object temp = controladorJpaSircani.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                                    new String[]{"idImagenFirmaHuellaDigital"}, firmahuellaimplicadosTemp.getFirmaImagen());
                            if (temp != null) {
                                Capturafirmahuelladigital entidad = (Capturafirmahuelladigital) temp;
                                entidad.setFechaVinculacion(null);
                                try {
                                    controladorJpaSircani.edit(entidad);
                                } catch (Exception ex) {
                                    Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
                                }
                            }
                        }
                    }
                    EntityManagerFactory emf = controladorJpaSircaniFirmahuellaimplicados.getEntityManager().getEntityManagerFactory();
                    EntityManager em = emf.createEntityManager();
                    em.getTransaction().begin();
                    Query queryDelete = em.createNamedQuery("Firmahuellaimplicados.delete");
                    queryDelete.setParameter("idrcx", implicadoDeclarante.getIdRcx());
                    queryDelete.setParameter("tipoRcx", implicadoDeclarante.getTipoRcx());
                    queryDelete.executeUpdate();
                    em.getTransaction().commit();
                    em.close();
                    //Update fecha vinculacion a null

                }
            }

        }
    }

    /**
     * Consulta en la base de datos 'ani' si la cédula existe
     */
    public void consultarFirmanteRuegoAni() {
        if (getFirmanteRuego().getTipoDocumento().equals("CC")) {
            getFirmanteRuego().setNombres("");
            getFirmanteRuego().setSegundoNombre("");
            getFirmanteRuego().setPrimerApellido("");
            getFirmanteRuego().setSegundoApellido("");
            try {
                Long id = Long.parseLong(getFirmanteRuego().getNumeroDocumento());
                Ani ani = (Ani) controladorJpaSircani.find("Ani.findByANINuip", new String[]{"aNINuip"}, id);
                if (ani != null) {
                    if (ani.getVIGId() != null && (ani.getVIGId() == 0 || ani.getVIGId() == 12)) {
                        getFirmanteRuego().setNombres(ani.getANINombre1() != null ? ani.getANINombre1().toUpperCase() : "");
                        getFirmanteRuego().setSegundoNombre(ani.getANINombre2() != null ? ani.getANINombre2().toUpperCase() : "");
                        getFirmanteRuego().setPrimerApellido(ani.getANIApellido1() != null ? ani.getANIApellido1().toUpperCase() : "");
                        getFirmanteRuego().setSegundoApellido(ani.getANIApellido2() != null ? ani.getANIApellido2().toUpperCase() : "");
                    } else {
                        mensajeConsultaCedulaFirmanteRuego = "La cédula no cumple la vigencia";
                        RequestContext.getCurrentInstance().execute("PF('dlgMensajeFirmanteruego').show();");
                    }
                } else {
                    mensajeConsultaCedulaFirmanteRuego = "La cédula no existe";
                    RequestContext.getCurrentInstance().execute("PF('dlgMensajeFirmanteruego').show();");
                }
            } catch (Exception e) {
                RequestContext.getCurrentInstance().execute("PF('dlgMensajeFirmanteruego').show();");
                mensajeConsultaCedulaFirmanteRuego = "La cédula no existe";
            }
        }
    }

    /**
     * Consulta en la tabla 'capturafirmahuelladigital' si existe un firmante a
     * ruego
     */
    private void consultarFirmanteRuego(String tipoRcx, int idRcx) {
        objFirmaHuellaImplicados = controladorJpaSircani.find("Firmahuellaimplicados.findByFirmanteRuego",
                new String[]{"tipoImplicado", "tipoRcx", "idRcx"},
                TipoImplicados.FIRMANTE_RUEGO.getCodigo(), tipoRcx, idRcx);
        if (objFirmaHuellaImplicados != null) {
            implicadoFirmanteRuego = (Firmahuellaimplicados) objFirmaHuellaImplicados;
            getFirmanteRuego().setNombres(implicadoFirmanteRuego.getPrimerNombre() != null ? implicadoFirmanteRuego.getPrimerNombre() : "");
            getFirmanteRuego().setSegundoNombre(implicadoFirmanteRuego.getSegundoNombre() != null ? implicadoFirmanteRuego.getSegundoNombre() : "");
            getFirmanteRuego().setPrimerApellido(implicadoFirmanteRuego.getPrimerApellido() != null ? implicadoFirmanteRuego.getPrimerApellido() : "");
            getFirmanteRuego().setSegundoApellido(implicadoFirmanteRuego.getSegundoApellido() != null ? implicadoFirmanteRuego.getSegundoApellido() : "");
            getFirmanteRuego().setNumeroDocumento(implicadoFirmanteRuego.getDocumentoIdentidad());
            getFirmanteRuego().setDomicilio(implicadoFirmanteRuego.getDomicilio());
            getFirmanteRuego().setTipoDocumento(implicadoFirmanteRuego.getClaseDocumento());
        }
    }

    /**
     * Renderiza la tabla de relación de imágenes con los implicados
     */
    public void renderTablaRelacionImagenesImplicados() {
        if (renderTablaRelacion) {
            renderTablaRelacion = Boolean.FALSE;
            return;
        }
        renderTablaRelacion = Boolean.TRUE;
    }

    /**
     * Se encarga de relacionar las imagenes con los implicados de los rcx
     */
    public void listenerAsignarHuellaFirmaImplicados() {
        listaImplicadosRelacionarImagenes = new ArrayList<Firmahuellaimplicados>();
        if (implicadoInscrito != null) {
            listaImplicadosRelacionarImagenes.add(implicadoInscrito);
        }
        if (implicadoDeclarante != null) {
            if (tipoDeclarante.equals("N")) {
                listaImplicadosRelacionarImagenes.add(implicadoDeclarante);
            }
        }
        if (implicadoPrimerTestigo != null) {
            if (!implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                if (tipoDeclarante.equals("N")) {
                    listaImplicadosRelacionarImagenes.add(implicadoPrimerTestigo);
                }
            }
        }
        if (implicadoSegundoTestigo != null) {
            if (!implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                if (tipoDeclarante.equals("N")) {
                    listaImplicadosRelacionarImagenes.add(implicadoSegundoTestigo);
                }
            }
        }
        if (implicadoPadre != null) {
            if (!implicadoPadre.getClaseDocumento().equals("SI")) {
                if (!getPadreImplicado().isHabilitaPadreFirma()) {
                    if (tipoDeclarante.equals("N")) {
                        listaImplicadosRelacionarImagenes.add(implicadoPadre);
                    }
                }
            }
        }
        if (implicadoFirmanteRuego != null) {
            if (renderFirmanteRuego) {
                if (tipoDeclarante.equals("N")) {
                    listaImplicadosRelacionarImagenes.add(implicadoFirmanteRuego);
                }
            }
        }
        //De la tabla 'firmahuelladigital' se consulta por el campo 'codoficina'
        //y se captura el número de identificación
//        List<Firmahuelladigital> fhd = controladorJpaSircani.findQuery("Firmahuelladigital.findByCodOficina",
//                new String[]{"codOficina"}, codigoOficinaSession);
//        if (fhd == null || fhd.isEmpty()) {
//            System.out.println("No existe en la oficina una persona que autorice");
//            return;
//        }
//        Firmahuelladigital objFirmaHuella = fhd.get(0);
        //Después de capturar el número de identificación, se consulta en la tabla 'capturafirmahuelladigital'
        //el grupo de registros que están para asignar, para esta consulta se debe tener en cuenta, el número de 
        //identificación capturado en la anterior consulta, que la fecha actual que este entre las 0 y 24 horas
        //y que la fecha de vinculación sea nula.
        Calendar fechaInicioDia = Calendar.getInstance();
        fechaInicioDia.set(Calendar.HOUR, 0);
        fechaInicioDia.set(Calendar.MINUTE, 0);
        fechaInicioDia.set(Calendar.SECOND, 0);
        fechaInicioDia.set(Calendar.AM_PM, Calendar.AM);
        Calendar fechaFinDia = Calendar.getInstance();
        fechaFinDia.setTime(fechaInicioDia.getTime());
        fechaFinDia.set(Calendar.HOUR, 23);
        fechaFinDia.set(Calendar.MINUTE, 59);
        fechaFinDia.set(Calendar.SECOND, 59);
        List<Capturafirmahuelladigital> cfhd = controladorJpaSircani.findQuery(
                "Capturafirmahuelladigital.findByNumeroIdentificacionImagenesSinVincular",
                new String[]{"oficina", "fechaCargaInicio", "fechaCargaFinal"},
                codigoOficinaRcxSeleccionado, fechaInicioDia.getTime(), fechaFinDia.getTime());
        if (cfhd == null || cfhd.isEmpty()) {
            return;
        }
        //Si existe algún grupo se relaciona con los registros de la tabla 'firmahuellaimplicados',
        //si en los datos consultados a parecen con distinto valor en el campo 'grupo', se debe tomar
        //el grupo de mayor valor, y los otros son ignorados
        //primero organizo la lista por grupo, de mayor a menor
        Collections.sort(cfhd, new Comparator<Capturafirmahuelladigital>() {
            @Override
            public int compare(Capturafirmahuelladigital o1, Capturafirmahuelladigital o2) {
                return o2.getGrupo() - o1.getGrupo();
            }
        });
        //se captura el primer grupo del primer registro, ese será el grupo mayor
        Integer mayorGrupo = cfhd.get(0).getGrupo();
        //Creo una nueva lista que tendrá los registro que se van a usar
        List<Capturafirmahuelladigital> cfhdRegistrosUsar = new ArrayList<Capturafirmahuelladigital>();
        //Se recorre la lista 'cfhd' para capturar los registros que tengan el mayor grupo
        //Y asignarlos a la nueva lista
        for (Capturafirmahuelladigital capturaFirma : cfhd) {
            if (capturaFirma.getGrupo().equals(mayorGrupo)) {
                cfhdRegistrosUsar.add(capturaFirma);
            }
        }
        //Ordenar por fecha
        Collections.sort(cfhdRegistrosUsar, new Comparator<Capturafirmahuelladigital>() {
            @Override
            public int compare(Capturafirmahuelladigital o1, Capturafirmahuelladigital o2) {
                return o1.getFechaCarga().compareTo(o2.getFechaCarga());
            }
        });
        //Eliminar grupos repetigos, por ejemplo si tipo de declarante y tipo de imagen son iguales, sólo tomará la última
        Set<Capturafirmahuelladigital> temp = new HashSet<Capturafirmahuelladigital>();
        for (Capturafirmahuelladigital tempSet : cfhdRegistrosUsar) {
//            for (Capturafirmahuelladigital tempSet2 : cfhdRegistrosUsar) {
//                if (!tempSet.equals(tempSet2)) {
            temp.add(tempSet);
//                }
//            }
        }
        //Se recorre la lista con los datos a relacionar       
        //for (Capturafirmahuelladigital objetoRelacion : temp) {
        for (Capturafirmahuelladigital objetoRelacion : cfhdRegistrosUsar) {
            //Preguntar por inscrito: Plantar, huella izq, huella der
            if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.INSCRITO.getCodigo())) {
                //Preguntar el tipo de imagen
                if (objetoRelacion.getTipoImagen().equals(PLANTAR)) {
                    if (implicadoInscrito != null) {
                        if (edad <= 1) {
                            implicadoInscrito.setPlantarImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                            //implicadoInscrito.setDificultadPlantar(null);
                            actualizarFechaVinculacion(objetoRelacion);
                        }
                    }
                } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                    //Pregunta por el indice derecho
                    if (objetoRelacion.getDedo() == 1) {
                        if (implicadoInscrito != null) {
                            implicadoInscrito.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                            //implicadoInscrito.setDificultadHuella(null);
                            actualizarFechaVinculacion(objetoRelacion);
                        }
                    } else if (objetoRelacion.getDedo() == 6) {//Pregunta por el indice izquierdo
                        if (implicadoInscrito != null) {
                            implicadoInscrito.setHuellaImagenIzq(objetoRelacion.getIdImagenFirmaHuellaDigital());
                            //implicadoInscrito.setDificultadHuellaIzq(null);
                            actualizarFechaVinculacion(objetoRelacion);
                        }
                    }
                }
                //DECLARANTE
            } else if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.DECLARANTE.getCodigo())) {
                boolean entraValidacionPadreDeclarante = false;
                if (implicadoPadre != null && implicadoDeclarante != null) {
                    String numeroDocPadre = implicadoPadre.getDocumentoIdentidad() != null ? implicadoPadre.getDocumentoIdentidad() : "";
                    String numeroDocDeclarante = implicadoDeclarante.getDocumentoIdentidad() != null ? implicadoDeclarante.getDocumentoIdentidad() : "";
                    if (numeroDocPadre.equals(numeroDocDeclarante)) {
                        if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                            if (implicadoDeclarante.getDificultadFirma() == null || implicadoDeclarante.getDificultadFirma().isEmpty()) {
                                implicadoDeclarante.getDificultadFirma();
                                implicadoDeclarante.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoDeclarante.setDificultadFirma(null);
                                implicadoPadre.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoPadre.setDificultadFirma(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                            if (implicadoDeclarante.getDificultadFirma() == null || implicadoDeclarante.getDificultadFirma().isEmpty()) {
                                implicadoDeclarante.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoDeclarante.setDificultadHuella(null);
                                implicadoPadre.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoPadre.setDificultadHuella(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        }
                        entraValidacionPadreDeclarante = true;
                    }
                }
                if (!entraValidacionPadreDeclarante) {
                    if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                        if (implicadoDeclarante != null) {
                            if (objetoRelacion.getFechaVinculacion() == null) {
                                if (implicadoDeclarante.getDificultadFirma() == null || implicadoDeclarante.getDificultadFirma().isEmpty()) {
                                    implicadoDeclarante.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                    //implicadoDeclarante.setDificultadFirma(null);
                                    actualizarFechaVinculacion(objetoRelacion);
                                }
                            }
                        }
                    } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                        if (implicadoDeclarante != null) {
                            if (objetoRelacion.getFechaVinculacion() == null) {
                                if (implicadoDeclarante.getDificultadFirma() == null || implicadoDeclarante.getDificultadFirma().isEmpty()) {
                                    implicadoDeclarante.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                    //implicadoDeclarante.setDificultadHuella(null);
                                    actualizarFechaVinculacion(objetoRelacion);
                                }
                            }
                        }
                    }
                }
                //TESTIGO UNO
            } else if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.TESTIGO_1.getCodigo())) {
                if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                    if (implicadoPrimerTestigo != null) {
                        if (!implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                            if (implicadoPrimerTestigo.getDificultadFirma() == null || implicadoPrimerTestigo.getDificultadFirma().isEmpty()) {
                                implicadoPrimerTestigo.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoPrimerTestigo.setDificultadFirma(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        }
                    }
                } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                    if (implicadoPrimerTestigo != null) {
                        if (!implicadoPrimerTestigo.getClaseDocumento().equals("ST")) {
                            if (implicadoPrimerTestigo.getDificultadFirma() == null || implicadoPrimerTestigo.getDificultadFirma().isEmpty()) {
                                implicadoPrimerTestigo.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
//                                implicadoPrimerTestigo.setDificultadHuella(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        }
                    }
                }
                //TESTIGO DOS
            } else if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.TESTIGO_2.getCodigo())) {
                if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                    if (implicadoSegundoTestigo != null) {
                        if (!implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                            if (implicadoSegundoTestigo.getDificultadFirma() == null || implicadoSegundoTestigo.getDificultadFirma().isEmpty()) {
                                implicadoSegundoTestigo.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoSegundoTestigo.setDificultadFirma(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        }
                    }
                } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                    if (implicadoSegundoTestigo != null) {
                        if (!implicadoSegundoTestigo.getClaseDocumento().equals("ST")) {
                            if (implicadoSegundoTestigo.getDificultadFirma() == null || implicadoSegundoTestigo.getDificultadFirma().isEmpty()) {
                                implicadoSegundoTestigo.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                //implicadoSegundoTestigo.setDificultadHuella(null);
                                actualizarFechaVinculacion(objetoRelacion);
                            }
                        }
                    }
                }
                //PADRE
            } else if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.PADRE.getCodigo())) {
                boolean entraValidacionPadreDeclarante = false;
                if (implicadoPadre != null && implicadoDeclarante != null) {
                    String numeroDocPadre = implicadoPadre.getDocumentoIdentidad() != null ? implicadoPadre.getDocumentoIdentidad() : "";
                    String numeroDocDeclarante = implicadoDeclarante.getDocumentoIdentidad() != null ? implicadoDeclarante.getDocumentoIdentidad() : "";
                    if (numeroDocPadre.equals(numeroDocDeclarante)) {
//                        if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
//                            implicadoDeclarante.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
//                            implicadoDeclarante.setDificultadFirma(null);
//                            implicadoPadre.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
//                            implicadoPadre.setDificultadFirma(null);
//                            actualizarFechaVinculacion(objetoRelacion);
//                        } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
//                            implicadoDeclarante.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
//                            implicadoDeclarante.setDificultadHuella(null);
//                            implicadoPadre.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
//                            implicadoPadre.setDificultadHuella(null);
//                            actualizarFechaVinculacion(objetoRelacion);
//                        }
                        entraValidacionPadreDeclarante = true;
                    }
                }
                if (!entraValidacionPadreDeclarante) {
                    if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                        if (implicadoPadre != null) {
                            if (objetoRelacion.getFechaVinculacion() == null) {
                                if (implicadoPadre.getDificultadFirma() == null || implicadoPadre.getDificultadFirma().isEmpty()) {
                                    implicadoPadre.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                    //implicadoPadre.setDificultadFirma(null);
                                    actualizarFechaVinculacion(objetoRelacion);
                                }
                            }
                        }
                    } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                        if (implicadoPadre != null) {
                            if (objetoRelacion.getFechaVinculacion() == null) {
                                if (implicadoPadre.getDificultadFirma() == null || implicadoPadre.getDificultadFirma().isEmpty()) {
                                    implicadoPadre.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                                    //implicadoPadre.setDificultadHuella(null);
                                    actualizarFechaVinculacion(objetoRelacion);
                                }
                            }
                        }
                    }
                }
                //FIRMANTE A RUEGO
            } else if (objetoRelacion.getImplicado().getCodImplicados().equals(TipoImplicados.FIRMANTE_RUEGO.getCodigo())) {
                if (implicadoFirmanteRuego != null) {
                    if (renderFirmanteRuego) {
                        if (objetoRelacion.getTipoImagen().equals(FIRMA)) {
                            implicadoFirmanteRuego.setFirmaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                            actualizarFechaVinculacion(objetoRelacion);
                        } else if (objetoRelacion.getTipoImagen().equals(HUELLA)) {
                            implicadoFirmanteRuego.setHuellaImagen(objetoRelacion.getIdImagenFirmaHuellaDigital());
                            actualizarFechaVinculacion(objetoRelacion);
                        }
                    }
                }
            }
        }
    }

    /**
     * Actualiza la fecha de vinculación, con la fecha actual del sistema
     *
     * @param objetoRelacion
     */
    private void actualizarFechaVinculacion(Capturafirmahuelladigital objetoRelacion) {
        //Se actualiza el registro estableciendole en el campo 'fechavinculacion'
        //la fecha actual            
        try {
            objetoRelacion.setFechaVinculacion(Calendar.getInstance().getTime());
            controladorJpaSircani.edit(objetoRelacion, objetoRelacion.getIdImagenFirmaHuellaDigital());
        } catch (Exception ex) {
            Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Cuando la imagen se deja de utilizar, se deja el campo de
     * fechadevinculacion en null
     *
     * @param idCapturafirmahuelladigital
     */
    private void actualizarFechaVinculacionANull(Integer idCapturafirmahuelladigital) {
        //Se actualiza el registro estableciendole en el campo 'fechavinculacion' el valor null        
        if (idCapturafirmahuelladigital != null) {
            try {
                Capturafirmahuelladigital objetoRelacion = (Capturafirmahuelladigital) controladorJpaSircani.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                        new String[]{"idImagenFirmaHuellaDigital"}, idCapturafirmahuelladigital);
                //if (objetoRelacion != null) {
                //    objetoRelacion.setFechaVinculacion(null);
                //    controladorJpaSircani.edit(objetoRelacion, objetoRelacion.getIdImagenFirmaHuellaDigital());
                //}
            } catch (Exception ex) {
                Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Crea en la tabla 'firmahuellaimplicados' el inscrito del RCX
     */
    private void guardarInscritoImplicados(Firmahuellaimplicados inscritoImplicadoEntidad, boolean crear) {
        //Inscrito
        try {
            inscritoImplicadoEntidad.setFechaYhoraCreacion(Calendar.getInstance().getTime());
            inscritoImplicadoEntidad.setAutorLogueado(usuarioLogueado);
            if (crear) {
                controladorJpaSircaniFirmahuellaimplicados.create(inscritoImplicadoEntidad);
            } else {
                controladorJpaSircaniFirmahuellaimplicados.edit(inscritoImplicadoEntidad);
            }
        } catch (Exception ex) {
            Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método que busca en la tabla 'firmahuellaimplicados' la existencia de una
     * persona según los parámetros descritos. Retorna true si el implicado
     * existe en la tabla y false por lo contrario
     *
     * @param numeroDocumento
     * @param tipoDocumento
     * @param tipoImplicado
     * @param tipoRcx
     * @param idRcx
     * @return boolean
     */
    private boolean buscarImplicado(String numeroDocumento, String tipoDocumento, String tipoImplicado, String tipoRcx, int idRcx) {
        if (numeroDocumento == null || tipoDocumento == null) {
            return false;
        }
        objFirmaHuellaImplicados = controladorJpaSircani.find("Firmahuellaimplicados.findByImplicadoRcxDocumento",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "tipoImplicado"}, tipoDocumento, numeroDocumento, tipoRcx, idRcx, tipoImplicado);
        return objFirmaHuellaImplicados != null;
    }

    /**
     * * Método que busca en la tabla 'firmahuellaimplicados' la existencia de
     * una persona según los parámetros descritos. Retorna true si el implicado
     * existe en la tabla y false por lo contrario
     *
     * @param tipoImplicado
     * @param tipoRcx
     * @param idRcx
     * @return
     */
    private boolean buscarImplicado(String tipoImplicado, String tipoRcx, int idRcx) {
        objFirmaHuellaImplicados = controladorJpaSircani.find("Firmahuellaimplicados.findByImplicadoRcx_2",
                new String[]{"tipoRcx", "idRcx", "tipoImplicado"}, tipoRcx, idRcx, tipoImplicado);
        return objFirmaHuellaImplicados != null;
    }

    /**
     * Cambia las siglas de IN y RS por sus respectivas definiciones
     *
     * @param tipoEvento
     * @return
     */
    public String castingNombreEvento(String tipoEvento) {
        TipoEventoRCx nombreEvento = (TipoEventoRCx) controladorJpaSircani.find("TipoEventoRCx.findByCodTipoEventoRCx", new String[]{"codTipoEventoRCx"}, tipoEvento);
        //return tipoEvento.equals("IN") ? "Inscripción" : "Reemplazo Serial";
        return nombreEvento != null ? nombreEvento.getDescripcion() : "";
    }

    /**
     * Calcula la edad a partir de la fecha de nacimiento
     *
     * @param fechaNac
     * @return
     */
    private double calcularEdad(Date fechaNac) {
        long dia = 86400000;
        double anio = dia * 365.25;
        Calendar fechaActual = Calendar.getInstance();
        Calendar fechaNacimiento = Calendar.getInstance();
        fechaNacimiento.setTime(fechaNac);
        fechaNacimiento.add(Calendar.DATE, 1);
        double diferenciaFechas = (fechaActual.getTimeInMillis() - fechaNacimiento.getTimeInMillis()) / anio;
        return diferenciaFechas;
    }

    /**
     * Retorna el nombre completo del implicado
     *
     * @param str
     * @return
     */
    public String nombreImplicado(String str) {
        return TipoImplicados.value(str).getDescripcion();
    }

    /**
     * Captura el id de la imagen para ser utilizado en el formulario mediante
     * un popup
     *
     * @param idImagen
     */
    public void capturarImagen(Integer idImagen) {
        if (idImagen != null) {
            imagenSeleccionada = idImagen;
            RequestContext.getCurrentInstance().execute("PF('dlgMostrarImagen').show();");
        }
    }

    /**
     * Deja el campo huella izquierda vacío
     */
    public void resetCampoHuellaIzquierda() {
        inscritoImplicado.setDificultadTecnicaHuellaIzqDescripcion("");
    }

    /**
     * Deja el campo huella plantar vacío
     */
    public void resetCampoHuellaPlantar() {
        inscritoImplicado.setDificultadTecnicaPlantarDescripcion("");
    }

    /**
     * Deja el campo huella derecha vacío
     */
    public void resetCampoHuellaDerecha() {
        inscritoImplicado.setDificultadTecnicaHuellaDerDescripcion("");
    }

    /**
     * Deja el campo firma vacío
     */
    public void resetCampoFirmaDeclarante() {
        declaranteImplicado.setObservacionesFirma("");
        listenerPadreImplicadosIguales();
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo huella vacío
     */
    public void resetCampoHuellaDeclarante() {
        declaranteImplicado.setObservacionesHuella("");
        listenerPadreImplicadosIguales();
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo huella vacío
     */
    public void resetCampoHuellaPrimerTestigo() {
        primerTestigoImplicado.setObservacionesHuella("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo firma vacío
     */
    public void resetCampoFirmaPrimerTestigo() {
        primerTestigoImplicado.setObservacionesFirma("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo huella vacío
     */
    public void resetCampoHuellaSegundoTestigo() {
        segundoTestigoImplicado.setObservacionesHuella("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo firma vacío
     */
    public void resetCampoFirmaSegundoTestigo() {
        segundoTestigoImplicado.setObservacionesFirma("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo huella vacío
     */
    public void resetCampoHuellaPadre() {
        padreImplicado.setObservacionesHuella("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Deja el campo firma vacío
     */
    public void resetCampoFirmaPadre() {
        padreImplicado.setObservacionesFirma("");
        listenerCamposHuellaFirmaRenderFirmanteRuego();
    }

    /**
     * Cuando el estado de una persona con tipo de documento CC es diferente de
     * 12 o 0, entonces tiene que dejar en blanco el campo de número de
     * documento
     */
    public void condicionNoCumple() {
        firmanteRuego.setNumeroDocumento("");
        RequestContext.getCurrentInstance().execute("PF('dlgMensajeFirmanteruego').hide();");
    }

    /**
     * Muestra el popup con severidad error
     *
     * @param detail
     */
    public void showErrorMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", detail));
    }

    /**
     * Muestra el popup con severidad informacion
     *
     * @param detail
     */
    public void showInfoMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", detail));
    }

    /**
     * Muestra el popup con severidad advertencia
     *
     * @param detail
     */
    public void showWarningMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", detail));
    }

    /**
     * Según las reglas de la fae-13 el mensaje de huellla pendiente por
     * transferir no siempre puede ser visible
     *
     * @param relacion
     * @param tipoHuella
     * @return
     */
    public boolean renderHuellaMensaje(Firmahuellaimplicados relacion, String tipoHuella) {
        if (tipoHuella.equals("HI")) {
            if (relacion.getDificultadHuellaIzq() == null || relacion.getDificultadHuellaIzq().isEmpty()) {
                return relacion.getHuellaImagenIzq() == null;
            }
            return false;
        } else if (tipoHuella.equals("HD")) {
            if (relacion.getDificultadHuella() == null || relacion.getDificultadHuella().isEmpty()) {
                if (relacion.getDificultadFirma() != null && !relacion.getDificultadFirma().isEmpty()) {
                    return false;
                }
                return relacion.getHuellaImagen() == null;
            }
        } else if (tipoHuella.equals("P")) {
            if (relacion.getDificultadPlantar() == null || relacion.getDificultadPlantar().isEmpty()) {
                return relacion.getPlantarImagen() == null;
            }
        } else if (tipoHuella.equals("F")) {
            if (relacion.getDificultadFirma() == null || relacion.getDificultadFirma().isEmpty()) {
                return relacion.getFirmaImagen() == null;
            }
            //BH Boton huella
        } else if (tipoHuella.equals("BH")) {
            if (relacion.getDificultadFirma() == null || relacion.getDificultadFirma().isEmpty()) {
                if (relacion.getDificultadHuella() == null || relacion.getDificultadHuella().isEmpty()) {
                    return relacion.getHuellaImagen() != null;
                }
            } else {
                return false;
            }
        }
        return false;
    }

    /**
     * @return the tipoRcx
     */
    public String getTipoRcx() {
        return tipoRcx;
    }

    /**
     * @param tipoRcx the tipoRcx to set
     */
    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    /**
     * @return the tabla
     */
    public List<TablaRelacionHuellasDto> getTabla() {
        return tabla;
    }

    /**
     * @param tabla the tabla to set
     */
    public void setTabla(List<TablaRelacionHuellasDto> tabla) {
        this.tabla = tabla;
    }

    /**
     * @return the filaSeleccionada
     */
    public TablaRelacionHuellasDto getFilaSeleccionada() {
        return filaSeleccionada;
    }

    /**
     * @param filaSeleccionada the filaSeleccionada to set
     */
    public void setFilaSeleccionada(TablaRelacionHuellasDto filaSeleccionada) {
        this.filaSeleccionada = filaSeleccionada;
    }

    /**
     * @return the renderFormulario
     */
    public boolean isRenderFormulario() {
        return renderFormulario;
    }

    /**
     * @param renderFormulario the renderFormulario to set
     */
    public void setRenderFormulario(boolean renderFormulario) {
        this.renderFormulario = renderFormulario;
    }

    /**
     * @return the renderImplicadoTestigos
     */
    public boolean isRenderImplicadoTestigos() {
        return renderImplicadoTestigos;
    }

    /**
     * @param renderImplicadoTestigos the renderImplicadoTestigos to set
     */
    public void setRenderImplicadoTestigos(boolean renderImplicadoTestigos) {
        this.renderImplicadoTestigos = renderImplicadoTestigos;
    }

    /**
     * @return the renderImplicadoPadre
     */
    public boolean isRenderImplicadoPadre() {
        return renderImplicadoPadre;
    }

    /**
     * @param renderImplicadoPadre the renderImplicadoPadre to set
     */
    public void setRenderImplicadoPadre(boolean renderImplicadoPadre) {
        this.renderImplicadoPadre = renderImplicadoPadre;
    }

    /**
     * @return the declaranteImplicado
     */
    public ImplicadosDto getDeclaranteImplicado() {
        return declaranteImplicado;
    }

    /**
     * @param declaranteImplicado the declaranteImplicado to set
     */
    public void setDeclaranteImplicado(ImplicadosDto declaranteImplicado) {
        this.declaranteImplicado = declaranteImplicado;
    }

    /**
     * @return the primerTestigoImplicado
     */
    public ImplicadosDto getPrimerTestigoImplicado() {
        return primerTestigoImplicado;
    }

    /**
     * @param primerTestigoImplicado the primerTestigoImplicado to set
     */
    public void setPrimerTestigoImplicado(ImplicadosDto primerTestigoImplicado) {
        this.primerTestigoImplicado = primerTestigoImplicado;
    }

    /**
     * @return the segundoTestigoImplicado
     */
    public ImplicadosDto getSegundoTestigoImplicado() {
        return segundoTestigoImplicado;
    }

    /**
     * @param segundoTestigoImplicado the segundoTestigoImplicado to set
     */
    public void setSegundoTestigoImplicado(ImplicadosDto segundoTestigoImplicado) {
        this.segundoTestigoImplicado = segundoTestigoImplicado;
    }

    /**
     * @return the padreImplicado
     */
    public ImplicadosDto getPadreImplicado() {
        return padreImplicado;
    }

    /**
     * @param padreImplicado the padreImplicado to set
     */
    public void setPadreImplicado(ImplicadosDto padreImplicado) {
        this.padreImplicado = padreImplicado;
    }

    /**
     * @return the firmanteRuego
     */
    public FirmanteRuegoDto getFirmanteRuego() {
        return firmanteRuego;
    }

    /**
     * @param firmanteRuego the firmanteRuego to set
     */
    public void setFirmanteRuego(FirmanteRuegoDto firmanteRuego) {
        this.firmanteRuego = firmanteRuego;
    }

    /**
     * @return the inscritoImplicado
     */
    public ImplicadoInscritoDto getInscritoImplicado() {
        return inscritoImplicado;
    }

    /**
     * @param inscritoImplicado the inscritoImplicado to set
     */
    public void setInscritoImplicado(ImplicadoInscritoDto inscritoImplicado) {
        this.inscritoImplicado = inscritoImplicado;
    }

    /**
     * @return the renderFirmanteRuego
     */
    public boolean isRenderFirmanteRuego() {
        return renderFirmanteRuego;
    }

    /**
     * @param renderFirmanteRuego the renderFirmanteRuego to set
     */
    public void setRenderFirmanteRuego(boolean renderFirmanteRuego) {
        this.renderFirmanteRuego = renderFirmanteRuego;
    }

    /**
     * @return the implicadoInscrito
     */
    public Firmahuellaimplicados getImplicadoInscrito() {
        return implicadoInscrito;
    }

    /**
     * @param implicadoInscrito the implicadoInscrito to set
     */
    public void setImplicadoInscrito(Firmahuellaimplicados implicadoInscrito) {
        this.implicadoInscrito = implicadoInscrito;
    }

    /**
     * @return the implicadoDeclarante
     */
    public Firmahuellaimplicados getImplicadoDeclarante() {
        return implicadoDeclarante;
    }

    /**
     * @param implicadoDeclarante the implicadoDeclarante to set
     */
    public void setImplicadoDeclarante(Firmahuellaimplicados implicadoDeclarante) {
        this.implicadoDeclarante = implicadoDeclarante;
    }

    /**
     * @return the implicadoPrimerTestigo
     */
    public Firmahuellaimplicados getImplicadoPrimerTestigo() {
        return implicadoPrimerTestigo;
    }

    /**
     * @param implicadoPrimerTestigo the implicadoPrimerTestigo to set
     */
    public void setImplicadoPrimerTestigo(Firmahuellaimplicados implicadoPrimerTestigo) {
        this.implicadoPrimerTestigo = implicadoPrimerTestigo;
    }

    /**
     * @return the implicadoSegundoTestigo
     */
    public Firmahuellaimplicados getImplicadoSegundoTestigo() {
        return implicadoSegundoTestigo;
    }

    /**
     * @param implicadoSegundoTestigo the implicadoSegundoTestigo to set
     */
    public void setImplicadoSegundoTestigo(Firmahuellaimplicados implicadoSegundoTestigo) {
        this.implicadoSegundoTestigo = implicadoSegundoTestigo;
    }

    /**
     * @return the implicadoPadre
     */
    public Firmahuellaimplicados getImplicadoPadre() {
        return implicadoPadre;
    }

    /**
     * @param implicadoPadre the implicadoPadre to set
     */
    public void setImplicadoPadre(Firmahuellaimplicados implicadoPadre) {
        this.implicadoPadre = implicadoPadre;
    }

    /**
     * @return the implicadoFirmanteRuego
     */
    public Firmahuellaimplicados getImplicadoFirmanteRuego() {
        return implicadoFirmanteRuego;
    }

    /**
     * @param implicadoFirmanteRuego the implicadoFirmanteRuego to set
     */
    public void setImplicadoFirmanteRuego(Firmahuellaimplicados implicadoFirmanteRuego) {
        this.implicadoFirmanteRuego = implicadoFirmanteRuego;
    }

    /**
     * @return the objFirmaHuellaImplicados
     */
    public Object getObjFirmaHuellaImplicados() {
        return objFirmaHuellaImplicados;
    }

    /**
     * @param objFirmaHuellaImplicados the objFirmaHuellaImplicados to set
     */
    public void setObjFirmaHuellaImplicados(Object objFirmaHuellaImplicados) {
        this.objFirmaHuellaImplicados = objFirmaHuellaImplicados;
    }

    /**
     * @return the listaImplicadosRelacionarImagenes
     */
    public List<Firmahuellaimplicados> getListaImplicadosRelacionarImagenes() {
        return listaImplicadosRelacionarImagenes;
    }

    /**
     * @param listaImplicadosRelacionarImagenes the
     * listaImplicadosRelacionarImagenes to set
     */
    public void setListaImplicadosRelacionarImagenes(List<Firmahuellaimplicados> listaImplicadosRelacionarImagenes) {
        this.listaImplicadosRelacionarImagenes = listaImplicadosRelacionarImagenes;
    }

    /**
     * @return the renderTablaRelacion
     */
    public boolean isRenderTablaRelacion() {
        return renderTablaRelacion;
    }

    /**
     * @param renderTablaRelacion the renderTablaRelacion to set
     */
    public void setRenderTablaRelacion(boolean renderTablaRelacion) {
        this.renderTablaRelacion = renderTablaRelacion;
    }

    /**
     * @return the imagenSeleccionada
     */
    public Integer getImagenSeleccionada() {
        return imagenSeleccionada;
    }

    /**
     * @param imagenSeleccionada the imagenSeleccionada to set
     */
    public void setImagenSeleccionada(Integer imagenSeleccionada) {
        this.imagenSeleccionada = imagenSeleccionada;
    }

    /**
     * @return the flujoInicioImpresionBorrador
     */
    public boolean isFlujoInicioImpresionBorrador() {
        return flujoInicioImpresionBorrador;
    }

    /**
     * @param flujoInicioImpresionBorrador the flujoInicioImpresionBorrador to
     * set
     */
    public void setFlujoInicioImpresionBorrador(boolean flujoInicioImpresionBorrador) {
        this.flujoInicioImpresionBorrador = flujoInicioImpresionBorrador;
    }

    /**
     * @return the renderMensajePersonaJuriduca
     */
    public boolean isRenderMensajePersonaJuriduca() {
        return renderMensajePersonaJuriduca;
    }

    /**
     * @param renderMensajePersonaJuriduca the renderMensajePersonaJuriduca to
     * set
     */
    public void setRenderMensajePersonaJuriduca(boolean renderMensajePersonaJuriduca) {
        this.renderMensajePersonaJuriduca = renderMensajePersonaJuriduca;
    }

    /**
     * @return the mensajeConsultaCedulaFirmanteRuego
     */
    public String getMensajeConsultaCedulaFirmanteRuego() {
        return mensajeConsultaCedulaFirmanteRuego;
    }

    /**
     * @param mensajeConsultaCedulaFirmanteRuego the
     * mensajeConsultaCedulaFirmanteRuego to set
     */
    public void setMensajeConsultaCedulaFirmanteRuego(String mensajeConsultaCedulaFirmanteRuego) {
        this.mensajeConsultaCedulaFirmanteRuego = mensajeConsultaCedulaFirmanteRuego;
    }

    /**
     * @return the edad
     */
    public double getEdad() {
        return edad;
    }

    /**
     * @param edad the edad to set
     */
    public void setEdad(double edad) {
        this.edad = edad;
    }

    /**
     * @return the padreIgualDeclarante
     */
    public boolean isPadreIgualDeclarante() {
        return padreIgualDeclarante;
    }

    /**
     * @param padreIgualDeclarante the padreIgualDeclarante to set
     */
    public void setPadreIgualDeclarante(boolean padreIgualDeclarante) {
        this.padreIgualDeclarante = padreIgualDeclarante;
    }

    /**
     *
     * @return
     */
    public String getCodigoOficinaRcxSeleccionado() {
        return codigoOficinaRcxSeleccionado;
    }

    /**
     *
     * @param codigoOficinaRcxSeleccionado
     */
    public void setCodigoOficinaRcxSeleccionado(String codigoOficinaRcxSeleccionado) {
        this.codigoOficinaRcxSeleccionado = codigoOficinaRcxSeleccionado;
    }

    /**
     * @return the tipoDeclarante
     */
    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    /**
     * @param tipoDeclarante the tipoDeclarante to set
     */
    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

}

/**
 * Enum que describe los tipos de implicados
 *
 * @author EDUARDO
 */
enum TipoImplicados {

    INSCRITO("EI", "INSCRITO"), PADRE("EP", "PADRE"), TESTIGO_1("T1", "TESTIGO UNO"), TESTIGO_2("T2", "TESTIGO DOS"), DECLARANTE("DE", "DECLARANTE"),
    FIRMANTE_RUEGO("FR", "FIRMANTE A RUEGO");

    /**
     * Codigo del implicado
     */
    private final String codigo;
    /**
     * Descripción del tipo de implicado
     */
    private final String descripcion;

    /**
     * Constructor privado utilizado para la creación del enum
     *
     * @param str
     * @param descripcion
     */
    private TipoImplicados(String str, String descripcion) {
        this.codigo = str;
        this.descripcion = descripcion;
    }

    /**
     * Busca según el paráemtro capturado y retorna un objeto enum con el
     * implicado encontrado
     *
     * @param str
     * @return
     */
    public static TipoImplicados value(String str) {
        for (TipoImplicados col : TipoImplicados.values()) {
            if (str.equals(col.getCodigo())) {
                return col;
            }
        }
        return null;
    }

    /**
     *
     * @return
     */
    public String getCodigo() {
        return this.codigo;
    }

    /**
     *
     * @return
     */
    public String getDescripcion() {
        return this.descripcion;
    }
}
