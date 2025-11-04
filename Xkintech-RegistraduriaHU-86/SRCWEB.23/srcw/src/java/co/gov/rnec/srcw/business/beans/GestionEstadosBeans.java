/*
Proyecto Registraduria
HU-39 Gestion de estados
Raul Barrios /  05-09-2022  
 */
package co.gov.rnec.srcw.business.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import org.primefaces.event.TabChangeEvent;

import co.gov.rnec.srcw.business.dto.AniDTO;
import co.gov.rnec.srcw.business.dto.RcdDTO;
import co.gov.rnec.srcw.business.dto.RcmDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;

import co.gov.rnec.srcw.business.fachadas.FachadaSRCW;
import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.GestionEstadosRCXDao;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GestionEstadosRCX;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bean que controla el jsf de gestion de estados HU-39
 *
 * @author Raul Barrios
 */
@ManagedBean
@ViewScoped

public class GestionEstadosBeans implements Serializable {

    /**
     * Serial
     */
    private static final long serialVersionUID = 11000011L;
    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(GestionEstadosBeans.class.getName());

    private static String MSG_NO_DATA = PropertyGetter.getLanguegeProperty("adminUsuarios.msg.notFoudData");
    private static String MSG_FECHA_REQUERIDA = PropertyGetter.getLanguegeProperty("requerido.fecha.inscripcion.consultar");
    private static String MSG_APELLIDO_REQUERIDO = PropertyGetter.getLanguegeProperty("postgrabacion.expedir.rcm.primerapellidorequerido");
    private static String MSG_NOMBRE_REQUERIDO = PropertyGetter.getLanguegeProperty("postgrabacion.expedir.rcm.primernombrerequerido");
    private static String MSG_CARGAR_ESTADOS = PropertyGetter.getLanguegeProperty("gestionEstados.Estado.Cargar");
    private static String MSG_ESTADO_REQUERIDO = PropertyGetter.getLanguegeProperty("gestionEstados.Estado.Requerido");
    private static String MSG_CAMPOS_REQUERIDOS = PropertyGetter.getLanguegeProperty("gestionEstados.camposRequeridos");
    private static String MSG_GESTIONESTADOS_OK = PropertyGetter.getLanguegeProperty("gestionEstados.Cambio.ok");
    private static String MSG_GESTIONESTADOS_ERROR = PropertyGetter.getLanguegeProperty("gestionEstados.Cambio.error");
    private static String MSG_ESTADO_BLOQUEADO = PropertyGetter.getLanguegeProperty("gestionEstados.Estado.Bloqueado");

    private Rcn rcn;
    private Rcd rcd;
    private Rcm rcm;
    private RcnDTO rcnDTO;
    private RcdDTO rcdDTO;
    private RcmDTO rcmDTO;
    private IFachadaSRCW fachada;
    private int activeSiguiente;
    private int activeAnterior;

    private Ani ani;
    private AniDTO aniDTO;
    private RcmDTO rcmSelected;
    private RcnDTO rcnSelected;
    private RcdDTO rcdSelected;
    private List<RcdDTO> listNAFSRCD = null;
    private List<RcmDTO> listNAFSRCM = null;
    private List<RcnDTO> listNAFSRCN = null;
    private List<GestionEstadosRCX> listaEstadosPosibles = null;
    private String opciones;
    private String opcionesNAFS;
    private String mantenerOpcion;
    private String mantenerOpcionNAFS;
    private String origen;
    private String sexo;
    private Boolean renderedOpciones = false;
    private Boolean renderedNAFSRCD = false;
    private Boolean renderedNAFSRCM = false;
    private Boolean renderedNAFSRCN = false;
    int idRCD;
    int idRCM;
    int idRCN;
    private boolean renderNuevoEstadoRCN;
    private boolean renderNuevoEstadoRCD;
    private boolean renderNuevoEstadoRCM;
    private String newEstado;
    private String loginUsuarioActual;

    /**
     * Inicializa todos los objetos de la clase
     *
     * <p>
     * Raul Barrios 2022-09-09</p>
     */
    @PostConstruct
    public void init() {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        setLoginUsuarioActual(u);
        rcn = new Rcn();
        rcd = new Rcd();
        rcm = new Rcm();
        ani = new Ani();
        rcdDTO = new RcdDTO();
        rcmDTO = new RcmDTO();
        rcnDTO = new RcnDTO();
        fachada = new FachadaSRCW(o, u);
        activeSiguiente = 0;
        activeAnterior = 0;
        rcm.setEstadoProceso(new Estados());
        rcm.setCodOficinaRCM(new Oficina());

        rcn.setEstadoProceso(new Estados());
        rcn.setSexo(new Sexo());
        rcn.setCodOficina(new Oficina());

        rcd.setEstadoProceso(new Estados());
        rcd.setSexo(new Sexo());
        rcd.setCodOficinaRCD(new Oficina());

        renderNuevoEstadoRCN = false;
        renderNuevoEstadoRCD = false;
        renderNuevoEstadoRCM = false;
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

        rcn.setEstadoProceso(new Estados());
        rcn.setSexo(new Sexo());
        rcn.setCodOficina(new Oficina());

        rcd.setEstadoProceso(new Estados());
        rcd.setSexo(new Sexo());
        rcd.setCodOficinaRCD(new Oficina());
        ani = new Ani();
        rcdDTO = new RcdDTO();
        rcmDTO = new RcmDTO();
        rcnDTO = new RcnDTO();
        listNAFSRCM = new ArrayList<>();
        listNAFSRCN = new ArrayList<>();
        listNAFSRCD = new ArrayList<>();
        renderNuevoEstadoRCN = false;
        renderNuevoEstadoRCD = false;
        renderNuevoEstadoRCM = false;
        listaEstadosPosibles = null;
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
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    /**
     * mostrarMensajeError
     *
     * @param idComponente
     * @param mensaje
     */
    public void mostrarMensajeError(String idComponente, String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(idComponente, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    /**
     * mostrarMensajeInformacion
     *
     * @param mensaje
     */
    public void mostrarMensajeInformacion(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", mensaje));
    }

    /**
     * Validacion del campo requerido de Primer Apellido Para cualquier
     * implicado
     *
     * @param campo
     * @param idComponente
     * @return
     */
    public boolean validarCampoRequeridoPrimerApellido(String campo,
            String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, MSG_APELLIDO_REQUERIDO);
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de Documento identificacion fallecido
     *
     * @param fechaRC
     * @param idComponente
     * @return
     */
    public boolean validarCampoRequeridoFecha(Date fechaRC, String idComponente) {
        if (fechaRC == null || fechaRC.equals("")) {
            mostrarMensajeError(idComponente, MSG_FECHA_REQUERIDA);
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de PrimerNombre Para cualquier implicado
     *
     * @param campo
     * @param idComponente
     * @return
     */
    public boolean validarCampoRequeridoPrimerNombre(String campo, String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, MSG_NOMBRE_REQUERIDO);
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * selectIdRCX
     */
    public void selectIdRCX() {
        rcd.setIdRCD(rcdDTO.getIdRCD());
        rcn.setIdRCN(rcnDTO.getIdRCN());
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

        }
        redireccion();
        return opciones;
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

    public Ani getAni() {
        return ani;
    }

    public void setAni(Ani ani) {
        this.ani = ani;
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

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN HU-39
     */
    public void consultarNAFSRCN() {
        rcn.setSexo(new Sexo(sexo));
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean validoFecha = false;
        boolean valido = false;

        validoApellido = (validarCampoRequeridoPrimerApellido(rcn.getPrimerApellidoInscrito(), "frmOpciones:tvPestanas:idApellidoRCN"));
        validoNombre = (validarCampoRequeridoPrimerNombre(rcn.getPrimerNombreInscrito(), "frmOpciones:tvPestanas:idNombreRCN"));
        validoFecha = (validarCampoRequeridoFecha(rcn.getFechaNacimientoInscrito(), "frmOpciones:tvPestanas:idFechaRCN"));
        valido = validoApellido && validoNombre && validoFecha;

        this.listNAFSRCN = null;
        this.rcnSelected = null;
        renderedNAFSRCN = false;
        renderNuevoEstadoRCN = false;
        try {
            if (valido) {
                listNAFSRCN = new ArrayList<>();
                listNAFSRCN = fachada.buscarPorNAFSRCN_GestionEstados(rcn.getNumeroDocIdentidadInscrito(), rcn.getPrimerApellidoInscrito(), rcn.getSegundoApellidoInscrito(),
                        rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                        rcn.getFechaNacimientoInscrito(), sexo);
                if (listNAFSRCN == null || listNAFSRCN.isEmpty()) {
                    mostrarMensajeInformacion(MSG_NO_DATA);
                } else {
                    renderNuevoEstadoRCN = true;
                    renderedNAFSRCN = true;
                    if (this.rcnSelected == null) {
                        mostrarMensajeInformacion(MSG_CARGAR_ESTADOS);
                    }
                }
            } else {
                mostrarMensajeInformacion(MSG_CAMPOS_REQUERIDOS);
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion(MSG_NO_DATA);
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCD HU-39
     */
    public void consultarNAFSRCD() {
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean valido = false;
        boolean validoFecha = false;

        validoApellido = (validarCampoRequeridoPrimerApellido(rcd.getApellido1Fallecido(), "frmOpciones:tvPestanas:idApellidoRCD"));
        validoNombre = (validarCampoRequeridoPrimerNombre(rcd.getNombre1Fallecido(), "frmOpciones:tvPestanas:idNombreRCD"));
        validoFecha = (validarCampoRequeridoFecha(rcd.getFechaDefuncion(), "frmOpciones:tvPestanas:idFechaRCD"));
        valido = validoApellido && validoNombre && validoFecha;

        rcd.setSexo(new Sexo(sexo));
        this.listNAFSRCD = null;
        this.rcdSelected = null;
        renderedNAFSRCD = false;
        renderNuevoEstadoRCD = false;
        
        try {
            if (valido) {
                listNAFSRCD = new ArrayList<>();
                
                listNAFSRCD = fachada.buscarPorNAFSRCD_GestionEstados(
                        rcd.getNumDocIdentidadFallecido(), rcd.getApellido1Fallecido(), rcd.getApellido2Fallecido(),
                        rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(),
                        rcd.getFechaDefuncion(), sexo
                );
                if (listNAFSRCD == null || listNAFSRCD.isEmpty()) {
                    mostrarMensajeInformacion(MSG_NO_DATA);
                } else {
                    renderedNAFSRCD = true;
                    renderNuevoEstadoRCD = true;
                    if (this.rcdSelected == null) {
                        mostrarMensajeInformacion(MSG_CARGAR_ESTADOS);
                    }
                }
            } else {
                mostrarMensajeInformacion(MSG_CAMPOS_REQUERIDOS);
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion(MSG_NO_DATA);
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCM
     *
     */
    public void consultarNAFSRCM() {
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean validoFecha = false;
        boolean valido = false;

        validoApellido = (validarCampoRequeridoPrimerApellido(rcm.getPrimerApellidoContrayente(), "frmOpciones:tvPestanas:idApellidoRCM"));
        validoNombre = (validarCampoRequeridoPrimerNombre(rcm.getPrimerNombreContrayente(), "frmOpciones:tvPestanas:idNombreRCM"));
        validoFecha = (validarCampoRequeridoFecha(rcm.getFechaCelebracionMatrimonio(), "frmOpciones:tvPestanas:idFechaRCM"));
        valido = validoApellido && validoNombre && validoFecha;

        this.listNAFSRCM = null;
        this.rcmSelected = null;
        renderedNAFSRCM = false;
        renderNuevoEstadoRCM = false;
        try {
            if (valido) {
                listNAFSRCM = new ArrayList<>();
                listNAFSRCM = fachada.buscarPorNAFSRCM_GestionEstados(rcm.getNumDocContrayente(),
                        rcm.getPrimerApellidoContrayente(), rcm.getSegundoApellidoContrayente(),
                        rcm.getPrimerNombreContrayente(), rcm.getSegundoNombreContrayente(),
                        rcm.getFechaCelebracionMatrimonio());

                if (listNAFSRCM == null || listNAFSRCM.isEmpty()) {
                    mostrarMensajeInformacion(MSG_NO_DATA);
                } else {
                    renderedNAFSRCM = true;
                    renderNuevoEstadoRCM = true;
                    if (this.rcmSelected == null) {
                        mostrarMensajeInformacion(MSG_CARGAR_ESTADOS);
                    }
                }
            } else {
                mostrarMensajeInformacion(MSG_NO_DATA);
                mostrarMensajeInformacion(MSG_CAMPOS_REQUERIDOS);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    public void CargarEstados(String tipoRC, String codTipoEventoRCx, String estadoActual) {
        GestionEstadosRCXDao gestionEstadosDAO = new GestionEstadosRCXDao();
        if (estadoActual.equals("BQ")) {
            mostrarMensajeInformacion(MSG_ESTADO_BLOQUEADO);
        } else {
            if (estadoActual.equals("PF")) {
                // Se asume por defecto que si el RC está en PF es porque está en 
                // el proceso de firma digital.
                origen = "D";
            } else {
                if (tipoRC.equals("RCD")) {
                    origen = rcdSelected.getFechaHoraFirmaDigital() == null ? "P" : "D";
                } else if (tipoRC.equals("RCM")) {
                    origen = rcmSelected.getFechaHoraFirmaDigital() == null ? "P" : "D";
                } else if (tipoRC.equals("RCN")) {
                    origen = rcnSelected.getFechaHoraFirmaDigital() == null ? "P" : "D";
                }
            }
            List<GestionEstadosRCX> estadosDisponibles = gestionEstadosDAO.buscarEstadosDisponibles(tipoRC, origen, codTipoEventoRCx, estadoActual);
            if (tipoRC.equals("RCD")) {
                renderNuevoEstadoRCD = !estadosDisponibles.isEmpty();
            } else if (tipoRC.equals("RCM")) {
                renderNuevoEstadoRCM = !estadosDisponibles.isEmpty();
            } else if (tipoRC.equals("RCN")) {
                renderNuevoEstadoRCN = !estadosDisponibles.isEmpty();
            }
            setListaEstadosPosibles(estadosDisponibles);
        }
    }

    public boolean isRenderNuevoEstadoRCN() {
        return renderNuevoEstadoRCN;
    }

    public void setRenderNuevoEstadoRCN(boolean renderNuevoEstadoRCN) {
        this.renderNuevoEstadoRCN = renderNuevoEstadoRCN;
    }

    public boolean isRenderNuevoEstadoRCD() {
        return renderNuevoEstadoRCD;
    }

    public void setRenderNuevoEstadoRCD(boolean renderNuevoEstadoRCD) {
        this.renderNuevoEstadoRCD = renderNuevoEstadoRCD;
    }

    public boolean isRenderNuevoEstadoRCM() {
        return renderNuevoEstadoRCM;
    }

    public void setRenderNuevoEstadoRCM(boolean renderNuevoEstadoRCM) {
        this.renderNuevoEstadoRCM = renderNuevoEstadoRCM;
    }

    public int getIdRCD() {
        return idRCD;
    }

    public void setIdRCD(int idRCD) {
        this.idRCD = idRCD;
    }

    public int getIdRCM() {
        return idRCM;
    }

    public void setIdRCM(int idRCM) {
        this.idRCM = idRCM;
    }

    public int getIdRCN() {
        return idRCN;
    }

    public void setIdRCN(int idRCN) {
        this.idRCN = idRCN;
    }

    public String getLoginUsuarioActual() {
        return loginUsuarioActual;
    }

    public void setLoginUsuarioActual(String loginUsuarioActual) {
        this.loginUsuarioActual = loginUsuarioActual;
    }

    public void cambiarEstadoRCD() {
        try {
            if (newEstado != null) {
                if (listNAFSRCD.get(0).getEstado().equals("BQ")) {
                    mostrarMensajeInformacion(MSG_ESTADO_BLOQUEADO);
                } else {
                    fachada.cambiarEstadoRCD(listNAFSRCD.get(0).getIdRCD(), listNAFSRCD.get(0).getEstado(), newEstado, loginUsuarioActual);
                    renderedNAFSRCD = false;
                    mostrarMensajeInformacion(MSG_GESTIONESTADOS_OK);
                }
            } else {
                mostrarMensajeInformacion(MSG_ESTADO_REQUERIDO);
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion(MSG_GESTIONESTADOS_ERROR);
            LOG.log(Level.SEVERE, null, ex.toString());
        }
    }

    public void cambiarEstadoRCM() {
        try {
            if (newEstado != null) {
                if (listNAFSRCM.get(0).getEstado().equals("BQ")) {
                    mostrarMensajeInformacion(MSG_ESTADO_BLOQUEADO);
                } else {

                    fachada.cambiarEstadoRCM(listNAFSRCM.get(0).getIdRCM(), listNAFSRCM.get(0).getEstado(), newEstado, loginUsuarioActual);
                    renderedNAFSRCM = false;
                    mostrarMensajeInformacion(MSG_GESTIONESTADOS_OK);
                }
            } else {
                mostrarMensajeInformacion(MSG_ESTADO_REQUERIDO);
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion(MSG_GESTIONESTADOS_ERROR);
            LOG.log(Level.SEVERE, null, ex.toString());
        }
    }

    public void cambiarEstadoRCN() {
        try {
            if (newEstado != null) {
                if (listNAFSRCN.get(0).getEstado().equals("BQ")) {
                    mostrarMensajeInformacion(MSG_ESTADO_BLOQUEADO);
                } else {
                    fachada.cambiarEstadoRCN(this.rcnSelected.getIdRCN(), this.rcnSelected.getEstado(), newEstado, loginUsuarioActual);
                    renderedNAFSRCN = false;
                    mostrarMensajeInformacion(MSG_GESTIONESTADOS_OK);
                }
            } else {
                mostrarMensajeInformacion(MSG_ESTADO_REQUERIDO);
            }
        } catch (Exception ex) {
            mostrarMensajeInformacion(MSG_GESTIONESTADOS_ERROR);
            LOG.log(Level.SEVERE, null, ex.toString());
        }
    }

    public List<GestionEstadosRCX> getListaEstadosPosibles() {
        return listaEstadosPosibles;
    }

    public void setListaEstadosPosibles(List<GestionEstadosRCX> listaEstadosPosibles) {
        this.listaEstadosPosibles = listaEstadosPosibles;
    }

    public String getNewEstado() {
        return newEstado;
    }

    public void setNewEstado(String newEstado) {
        this.newEstado = newEstado;
    }

    public boolean isRenderNuevoEstadoRCN(boolean renderNuevoEstadoRCN) {
        return renderNuevoEstadoRCN;
    }

    public boolean isRenderNuevoEstadoRCD(boolean renderNuevoEstadoRCD) {
        return renderNuevoEstadoRCD;
    }

    public boolean isRenderNuevoEstadoRCM(boolean renderNuevoEstadoRCM) {
        return renderNuevoEstadoRCM;
    }

    public RcmDTO getRcmSelected() {
        return rcmSelected;
    }

    public void setRcmSelected(RcmDTO rcmSelected) {
        this.rcmSelected = rcmSelected;
    }

    public RcnDTO getRcnSelected() {
        return rcnSelected;
    }

    public void setRcnSelected(RcnDTO rcnSelected) {
        //cargar estados PROBAR ESTO MAÑANA.
        this.rcnSelected = rcnSelected;
    }

    public RcdDTO getRcdSelected() {
        return rcdSelected;
    }

    public void setRcdSelected(RcdDTO rcdSelected) {
        this.rcdSelected = rcdSelected;
    }

} //End Class
