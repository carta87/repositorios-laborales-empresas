/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

// <editor-fold desc="Importar Paquetes" defaultstate="collapsed">
import co.gov.rnec.srcw.business.certificados.GenerarCertificacion;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
// </editor-fold>

/**
 * Bean encargado de la edicion de seriales, el cual permite editar registros
 * RCx posgGrabados y "reactivar" registros que fueron reemplazados erroneamente
 *
 * @author Henry
 */
@ManagedBean(name = "edicionSerialesSessionBean")
@SessionScoped
public class EdicionSerialesSessionBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    /**
     * El registro RCX seleccionado
     */
    private RcXDataModel rcxSeleccionado;

    /**
     * Bandera que indica si se esta editando el registro RCX
     */
    private boolean estaEnEdicion;

    /**
     * Bandera que indica si se va a reemplazar otro registro diferente al que
     * se reemplazo originalmente
     */
    private boolean reemplazarOtroRegistro;

    /**
     * El registro RCD reemplazado originalmente
     */
    private Rcd rcdReemplazadoOriginalmente;

    /**
     * El registro RCM reemplazado originalmente
     */
    private Rcm rcmReemplazadoOriginalmente;

    /**
     * El registro RCN reemplazado originalmente
     */
    private Rcn rcnReemplazadoOriginalmente;

    /**
     * Registro en actualizacionesSirc reemplazado originalmente
     * 22/01/2015
     * @author Lorena Bohórquez
     */
    private ActualizacionesSirc actualizacionesSircReemOriginalmenteRCN;

    /**
     * Registro RCM en actualizacionesSirc reemplazado originalmente
     * 22/01/2015
     * @author Lorena Bohórquez
     */
    private ActualizacionesSirc actualizacionesSircReemOriginalmenteRCM;

    /**
     * Registro RCD en actualizacionesSirc reemplazado originalmente
     * 22/01/2015
     * @author Lorena Bohórquez
     */
    private ActualizacionesSirc actualizacionesSircReemOriginalmenteRCD;

    /**
     * El registro SircRCD reemplazado originalmente
     */
    private SircRCD sircRCDReemplazadoOriginalmente;

    /**
     * El registro SircRCM reemplazado originalmente
     */
    private SircRCM sircRCMReemplazadoOriginalmente;

    /**
     * El registro SircRCNNip reemplazado originalmente
     */
    private SircRCNNip sircRCNNipReemplazadoOriginalmente;

    /**
     * El registro SircRCNNuip reemplazado originalmente
     */
    private SircRCNNuip sircRCNNuipReemplazadoOriginalmente;

    /**
     * La lista de observaciones del registro RCD
     */
    private List<ObservacionesRCD> observacionesRCD;

    /**
     * La lista de observaciones del registro RCM
     */
    private List<ObservacionesRCM> observacionesRCM;

    /**
     * La lista de observaciones del registro RCN
     */
    private List<ObservacionesRCN> observacionesRCN;

    /**
     * La lista de notas del registro RCD
     */
    private List<NotasUtilities.NotaConInfoAdicional> notasRCD;

    /**
     * La lista de notas del registro RCM
     */
    private List<NotasUtilities.NotaConInfoAdicional> notasRCM;

    /**
     * La lista de notas del registro RCN
     */
    private List<NotasUtilities.NotaConInfoAdicional> notasRCN;

    /**
     * DAO que realiza consultas sobre la tabla RCD
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * DAO que realiza consultas sobre la tabla RCM
     */
    private JpaGenericController<Rcm> daoRcm;

    /**
     * DAO que realiza consultas sobre la tabla RCN
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * DAO que realiza consultas sobre la tabla VRCD
     */
    private SircGenericController<SircRCD> daoSircRCD;

    /**
     * DAO que realiza consultas sobre la tabla estados
     */
    private JpaGenericController<Estados> daoEstados;

    /**
     * DAO que realiza consultas sobre la tabla tipoEventoRCx
     */
    private JpaGenericController<TipoEventoRCx> daoTipoEventoRCx;

    /**
     * DAO que realiza consultas sobre la tabla actualizacionesSirc
     */
    private JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc;

    /**
     * DAO que realiza la persistencia de RCD
     */
    private JpaGenericController<ObservacionesRCD> daoObservacionesRCD;

    /**
     * DAO que realiza la persistencia de RCM
     */
    private JpaGenericController<ObservacionesRCM> daoObservacionesRCM;

    /**
     * DAO que realiza la persistencia de RCN
     */
    private JpaGenericController<ObservacionesRCN> daoObservacionesRCN;

    /**
     * Bandera que indica si se renderizan los registros encontrados
     */
    private boolean renderedRegistrosEntontrados;

    /**
     * Lista de registros RCD encontrados
     */
    private List<Rcd> registrosRCDEncontradosList;

    /**
     * Lista de registros RCM encontrados
     */
    private List<Rcm> registrosRCMEncontradosList;

    /**
     * Lista de registros RCN encontrados
     */
    private List<Rcn> registrosRCNEncontradosList;

    /**
     * El serial del registro RCX a buscar
     */
    private String serial;

    /**
     * La fecha de inscripcion del registro RCX a buscar
     */
    private FechaInvalidaDataModel fechaInscripcion;

    /**
     * Bean que permite obtener los registros reemplazados
     */
    @ManagedProperty(value = "#{reemplazoBean}")
    private ReemplazoBean reemplazoBean;
    // </editor-fold>

    // <editor-fold desc="Declarar Properties" defaultstate="collapsed">
    private final String NOTA_REEMPLAZADO_POR = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");
    private final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    private final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");
    private final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    private final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");
    private final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    private final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    private final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");
    // </editor-fold>

    // <editor-fold desc="Inicializar Variables" defaultstate="collapsed"> 
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        inicializarDaos();
        inicializarVariables();
    }
    // </editor-fold>

    // <editor-fold desc="Inicializar DAOs" defaultstate="collapsed"> 
    public void inicializarDaos() {
        daoRcd = new JpaGenericController<Rcd>(Rcd.class);
        daoRcm = new JpaGenericController<Rcm>(Rcm.class);
        daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        daoEstados = new JpaGenericController<Estados>(Estados.class);
        daoTipoEventoRCx = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
        daoActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        daoObservacionesRCD = new JpaGenericController<ObservacionesRCD>(ObservacionesRCD.class);
        daoObservacionesRCM = new JpaGenericController<ObservacionesRCM>(ObservacionesRCM.class);
        daoObservacionesRCN = new JpaGenericController<ObservacionesRCN>(ObservacionesRCN.class);
    }
    // </editor-fold>

    // <editor-fold desc="Inicializar Variables" defaultstate="collapsed"> 
    public void inicializarVariables() {
        registrosRCDEncontradosList = new ArrayList<Rcd>();
        registrosRCMEncontradosList = new ArrayList<Rcm>();
        registrosRCNEncontradosList = new ArrayList<Rcn>();
        serial = null;
        fechaInscripcion = null;
        renderedRegistrosEntontrados = false;
    }
    // </editor-fold>

    // <editor-fold desc="Constructor" defaultstate="collapsed"> 
    /**
     * Creates a new instance of EdicionSerialesSessionBean
     */
    public EdicionSerialesSessionBean() {
    }
    // </editor-fold>

    // <editor-fold desc="Boton (Buscar RCD por Serial Y Fecha Insc) Continuar" defaultstate="collapsed">
    public void btBuscarRCDContinuar() {
        registrosRCDEncontradosList = buscarRegistrosRCDCoincidentes(serial, fechaInscripcion);
        rcxSeleccionado = null;
        renderedRegistrosEntontrados = true;
    }
    // </editor-fold>

    // <editor-fold desc="Boton (Buscar RCM por Serial Y Fecha Insc) Continuar" defaultstate="collapsed">
    public void btBuscarRCMContinuar() {
        registrosRCMEncontradosList = buscarRegistrosRCMCoincidentes(serial, fechaInscripcion);
        rcxSeleccionado = null;
        renderedRegistrosEntontrados = true;
    }
    // </editor-fold>

    // <editor-fold desc="Boton (Buscar RCN por Serial Y Fecha Insc) Continuar" defaultstate="collapsed">
    public void btBuscarRCNContinuar() {
        registrosRCNEncontradosList = buscarRegistrosRCNCoincidentes(serial, fechaInscripcion);
        rcxSeleccionado = null;
        renderedRegistrosEntontrados = true;
    }
    // </editor-fold>

    // <editor-fold desc="Boton (Registros Encontrados) Volver " defaultstate="collapsed">
    public void btRegistrosEncontradosVolver() {
        renderedRegistrosEntontrados = false;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCD Coincidentes" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por Fecha de Inscripcion y Serial
     *
     * @param serial el serial del registro RCD
     * @param fechaInscripcion La fecha de inscripcion del registro RCD
     * @return Los registros RCD coincidentes con la busqueda
     */
    public List<Rcd> buscarRegistrosRCDCoincidentes(String serial, FechaInvalidaDataModel fechaInscripcion) {
        System.out.println("BUSCAR POR FECHA INS Y SERIAL RCD");
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_GRABADO);

        List<String> tiposEventoRcx = new ArrayList<String>();
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        //Buscar por Serial y Fecha de Inscripcion
        //Buscar en RCD
        List<Rcd> registrosRCDCoincidentes = buscarRegistrosRCDSerialFechaInsc(
                serial, fechaInscripcion, estadosProceso, tiposEventoRcx);

        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (registrosRCDCoincidentes != null) {
            if (registrosRCDCoincidentes.isEmpty()) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "No se encuentra el registro en el sistema");
            } else {
                System.out.println("registrosRCDCoincidentes SIZE " + registrosRCDCoincidentes.size());
            }
        }
        return registrosRCDCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCM Coincidentes" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por Fecha de Inscripcion y Serial
     *
     * @param serial el serial del registro RCM
     * @param fechaInscripcion La fecha de inscripcion del registro RCM
     * @return Los registros RCD coincidentes con la busqueda
     */
    public List<Rcm> buscarRegistrosRCMCoincidentes(String serial, FechaInvalidaDataModel fechaInscripcion) {
        System.out.println("BUSCAR POR FECHA INS Y SERIAL RCM");
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_GRABADO);

        List<String> tiposEventoRcx = new ArrayList<String>();
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        //Buscar por Serial y Fecha de Inscripcion
        //Buscar en RCM
        List<Rcm> registrosRCMCoincidentes = buscarRegistrosRCMSerialFechaInsc(
                serial, fechaInscripcion, estadosProceso, tiposEventoRcx);

        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (registrosRCMCoincidentes != null) {
            if (registrosRCMCoincidentes.isEmpty()) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "No se encuentra el registro en el sistema");
            } else {
                System.out.println("registrosRCDCoincidentes SIZE " + registrosRCMCoincidentes.size());
            }
        }
        return registrosRCMCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCN Coincidentes" defaultstate="collapsed">
    /**
     * Busca registros coincidentes por Fecha de Inscripcion y Serial
     *
     * @param serial el serial del registro RCN
     * @param fechaInscripcion La fecha de inscripcion del registro RCN
     * @return Los registros RCD coincidentes con la busqueda
     */
    public List<Rcn> buscarRegistrosRCNCoincidentes(String serial, FechaInvalidaDataModel fechaInscripcion) {
        System.out.println("BUSCAR POR FECHA INS Y SERIAL RCN");
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_GRABADO);

        List<String> tiposEventoRcx = new ArrayList<String>();
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        //Buscar por Serial y Fecha de Inscripcion
        //Buscar en RCN
        List<Rcn> registrosRCNCoincidentes = buscarRegistrosRCNSerialFechaInsc(
                serial, fechaInscripcion, estadosProceso, tiposEventoRcx);

        //Lanzar mensaje en caso de que no encuentre ningun registro coincindente
        if (registrosRCNCoincidentes != null) {
            if (registrosRCNCoincidentes.isEmpty()) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "No se encuentra el registro en el sistema");
            } else {
                System.out.println("registrosRCDCoincidentes SIZE " + registrosRCNCoincidentes.size());
            }
        }
        return registrosRCNCoincidentes;
    }
    // </editor-fold>

    // <editor-fold desc="RowSelectListener" defaultstate="collapsed"> 
    /**
     * Metodo que se llama cuando se selecciona un registro RCX de la datatable
     * de registros encontrados
     *
     * @param evt El evento de seleccion
     */
    public void rowSelectListener(SelectEvent evt) {
        rcxSeleccionado = new RcXDataModel(evt.getObject());
        if (rcxSeleccionado != null) {
            if (rcxSeleccionado.getRcd() != null) {
                rcdReemplazadoOriginalmente = reemplazoBean.obternerRcdReemplazadoPorRcd(rcxSeleccionado.getRcd());
                sircRCDReemplazadoOriginalmente = reemplazoBean.obtenerSircRCDReemplazadoPorRcd(rcxSeleccionado.getRcd());

//              @autor Lorena Bohorquez 22/01/2016
                actualizacionesSircReemOriginalmenteRCD = reemplazoBean.obtenerActualizacionesSIRC(rcxSeleccionado.getRcd());
                
                observacionesRCD = obtenerObservacionesRCDporIdRCD(rcxSeleccionado.getRcd().getIdRCD());
                notasRCD = NotasUtilities.obtenerNotasConInfoAdicional(rcxSeleccionado.getRcd().getNotas());
            }
            if (rcxSeleccionado.getRcm() != null) {
                rcmReemplazadoOriginalmente = reemplazoBean.obternerRcmReemplazadoPorRcm(rcxSeleccionado.getRcm());
                sircRCMReemplazadoOriginalmente = reemplazoBean.obtenerSircRCMReemplazadoPorRcm(rcxSeleccionado.getRcm());
                actualizacionesSircReemOriginalmenteRCM = reemplazoBean.obtenerActualizacionesSIRC(rcxSeleccionado.getRcm());
                observacionesRCM = obtenerObservacionesRCMporIdRCM(rcxSeleccionado.getRcm().getIdRCM());
                notasRCM = NotasUtilities.obtenerNotasConInfoAdicional(rcxSeleccionado.getRcm().getNotas());
            }
            if (rcxSeleccionado.getRcn() != null) {
                rcnReemplazadoOriginalmente = reemplazoBean.obternerRcnReemplazadoPorRcn(rcxSeleccionado.getRcn());
                actualizacionesSircReemOriginalmenteRCN = reemplazoBean.obtenerActualizacionesSIRC(rcxSeleccionado.getRcn());
                sircRCNNipReemplazadoOriginalmente = reemplazoBean.obtenerSircRCNNipReemplazadoPorRcn(rcxSeleccionado.getRcn());
                sircRCNNuipReemplazadoOriginalmente = reemplazoBean.obtenerSircRCNNuipReemplazadoPorRcn(rcxSeleccionado.getRcn());
                observacionesRCN = obtenerObservacionesRCNporIdRCN(rcxSeleccionado.getRcn().getIdRCN());
                notasRCN = NotasUtilities.obtenerNotasConInfoAdicional(rcxSeleccionado.getRcn().getNotas());
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="RowUnselectListener" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se deselecciona un registro RCX de la
     * datatable de registros encontrados
     *
     * @param evt El evento de deseleccion
     */
    public void rowUnselectListener(UnselectEvent evt) {
        rcxSeleccionado = null;
    }
    // </editor-fold>

    // <editor-fold desc="Boton Editar Solo Registro Que Reemplazo" defaultstate="collapsed">
    public void btEditarSoloRegistroQueRemplazo() {
        reemplazarOtroRegistro = false;
        redireccionarACasosDeUsoCorrespondientes();
    }
    // </editor-fold>

    // <editor-fold desc="Boton Reemplazar Otro Registro" defaultstate="collapsed">
    public void btReemplazarOtroRegistro() {
        reemplazarOtroRegistro = true;
        redireccionarACasosDeUsoCorrespondientes();
    }
    // </editor-fold>

    // <editor-fold desc="Boton Confirmar Grabacion" defaultstate="collapsed">
    public void btConfirmarGrabacion() {
        if (rcxSeleccionado != null) {
            try {
                if (rcxSeleccionado.getRcd() != null) {
                    Rcd rcdAConfirmar = rcxSeleccionado.getRcd();
                    rcdAConfirmar.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_CONFIRMACION_GRABADO));
                    daoRcd.edit(rcdAConfirmar);
                }
                if (rcxSeleccionado.getRcm() != null) {
                    Rcm rcmAConfirmar = rcxSeleccionado.getRcm();
                    rcmAConfirmar.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_CONFIRMACION_GRABADO));
                    daoRcm.edit(rcmAConfirmar);
                }
                if (rcxSeleccionado.getRcn() != null) {
                    Rcn rcnAConfirmar = rcxSeleccionado.getRcn();
                    rcnAConfirmar.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_CONFIRMACION_GRABADO));
                    daoRcn.edit(rcnAConfirmar);
                }
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", "Confirmar Grabación Exitosa");
                inicializarVariables();
            } catch (Exception ex) {
                Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo realizar la confirmación de la grabación");
            }
            rcxSeleccionado = null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Redireccionar A Casos de Uso Correspondientes" defaultstate="collapsed">
    /**
     * Redirecciona a los casos de uso segun el tipo de RCX y el tipo de evento
     */
    public void redireccionarACasosDeUsoCorrespondientes() {
        if (rcxSeleccionado != null) {

            setEstaEnEdicion(true);
            ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();

            //Si el RCX seleccionado es de PostGrabacion Inscripcion...
            if (rcxSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_POSTGRABACION_INSCRIPCION)) {
                try {
                    ec.redirect(rcxSeleccionado.getRutaExpedicion());
                } catch (IOException ex) {
                    Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
                    lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error",
                            "No se pudo redireccionar a la Expedicion de Postgragacion");
                }
            }

            //Si el RCX seleccionado es de PostGrabacion Reemplazo...
            if (rcxSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_POSTGRABACION_REEMPLAZO)) {
                try {
                    ec.redirect(rcxSeleccionado.getRutaReemplazo());
                } catch (IOException ex) {
                    Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
                    lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error",
                            "No se pudo redireccionar al Reemplazo de PostGrabacion");
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar RCX Reemplazado Erroneamente" defaultstate="collapsed">
    /**
     * Reactiva RCX reemplazado erróneamente
     *
     * @return Si se reactivó o no
     *
     */
    public boolean reactivarRcXReemplazadoErroneamente() {
        try {
            //Si se entontro un RCD reemplazado originalmente...
            if (rcdReemplazadoOriginalmente != null) {
                reactivarRcdReemplazadoOriginalmente();
                return true;
            }
            //Si se entontro un RCM reemplazado originalmente...
            if (rcmReemplazadoOriginalmente != null) {
                reactivarRcmReemplazadoOriginalmente();
                return true;
            }
            //Si se entontro un RCN reemplazado originalmente...
            if (rcnReemplazadoOriginalmente != null) {
                reactivarRcnReemplazadoOriginalmente();
                return true;
            }
            //Si se encontró un SircRCD reemplazado originalmente... aquí
            if (sircRCDReemplazadoOriginalmente != null) {
                reactivarSircRCDReemplazadoOriginalmente();
                return true;
            }
            //Si se entontró un SircRCM reemplazado originalmente...
            if (sircRCMReemplazadoOriginalmente != null) {
                reactivarSircRCMReemplazadoOriginalmente();
                return true;
            }
            //Si se entontro un SircRCNNip reemplazado originalmente...
            if (sircRCNNipReemplazadoOriginalmente != null) {
                reactivarSircRCNNipReemplazadoOriginalmente();
                return true;
            }
            //Si se entontro un SircRCNNuip reemplazado originalmente...
            if (sircRCNNuipReemplazadoOriginalmente != null) {
                reactivarSircRCNNuipReemplazadoOriginalmente();
                return true;
            }
//            Sí RCD esta en actualizacionesSirc 22/01/2016 @autor Lorena Bohorquez
            if (actualizacionesSircReemOriginalmenteRCD != null) {
                actualizarRegistroActualizacionesSIRC(actualizacionesSircReemOriginalmenteRCD);
            }
//            Sí RCM esta en actualizacionesSirc 22/01/2016 @autor Lorena Bohorquez
            if (actualizacionesSircReemOriginalmenteRCM != null) {
                actualizarRegistroActualizacionesSIRC(actualizacionesSircReemOriginalmenteRCM);
            }
//            Sí RCN esta en actualizacionesSirc 22/01/2016 @autor Lorena Bohorquez
            if (actualizacionesSircReemOriginalmenteRCN != null) {
                actualizarRegistroActualizacionesSIRC(actualizacionesSircReemOriginalmenteRCN);
            }
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo corregir el registro reemplazado erroneamente");
            Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return false;
    }

    /**
     * Sí el registro reemplazado erroneamente se encuentra en actualizaciones SIRC lo busca y lo corrige.
     * @param registro 
     * 22/01/2016
     * @author Lorena Bohorquez 
     */
    public void actualizarRegistroActualizacionesSIRC(ActualizacionesSirc registro) {
        try {
            String serialSircReemp = registro.getSerial();
            Date fechaInsSircReemp = registro.getFechaInscripcion();
            buscarYactualizarRegistroActualizacionesSIRC(serialSircReemp, fechaInsSircReemp);
        } catch (Exception ex) {
            Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println("No se pudo eliminar registro de ActualizacionesSIRC");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar RCD Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el RCD reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarRcdReemplazadoOriginalmente() throws Exception {
        RcXDataModel rcdDataModel = new RcXDataModel(rcdReemplazadoOriginalmente);
        NotasUtilities.eliminarNotaDeRcx(rcdDataModel, rcdReemplazadoOriginalmente.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADO_POR));
        cambiarTipoEventoParaReactivar(rcdDataModel);
        rcdReemplazadoOriginalmente = rcdDataModel.getRcd();
        //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
        if (rcdReemplazadoOriginalmente.getNotas() != null) {
            rcdReemplazadoOriginalmente.setNotas(NotasUtilities.quitarUltimoCaracter(rcdReemplazadoOriginalmente.getNotas(), NotasUtilities.BARRA_VERTICAL));
        }
        if (rcdReemplazadoOriginalmente.getNotasIRG() != null) {
            rcdReemplazadoOriginalmente.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcdReemplazadoOriginalmente.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
        }
        daoRcd.edit(rcdReemplazadoOriginalmente);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro reemplazado erroneamente con serial: " + rcdReemplazadoOriginalmente.getSerial()
                + " y fecha de Inscripcion: " + rcdReemplazadoOriginalmente.getFechaInscripcion() + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar RCM Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el RCM reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarRcmReemplazadoOriginalmente() throws Exception {
        RcXDataModel rcmDataModel = new RcXDataModel(rcmReemplazadoOriginalmente);
        NotasUtilities.eliminarNotaDeRcx(rcmDataModel, rcmReemplazadoOriginalmente.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADO_POR));
        cambiarTipoEventoParaReactivar(rcmDataModel);
        rcmReemplazadoOriginalmente = rcmDataModel.getRcm();
        //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
        if (rcmReemplazadoOriginalmente.getNotas() != null) {
            rcmReemplazadoOriginalmente.setNotas(NotasUtilities.quitarUltimoCaracter(rcmReemplazadoOriginalmente.getNotas(), NotasUtilities.BARRA_VERTICAL));
        }
        if (rcmReemplazadoOriginalmente.getNotasIRG() != null) {
            rcmReemplazadoOriginalmente.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcmReemplazadoOriginalmente.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
        }
        daoRcm.edit(rcmReemplazadoOriginalmente);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro reemplazado erroneamente con serial: " + rcmReemplazadoOriginalmente.getSerial()
                + " y fecha de Inscripcion: " + rcmReemplazadoOriginalmente.getFechaInscripcion() + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar RCN Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el RCN reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarRcnReemplazadoOriginalmente() throws Exception {
        RcXDataModel rcnDataModel = new RcXDataModel(rcnReemplazadoOriginalmente);
        NotasUtilities.eliminarNotaDeRcx(rcnDataModel, rcnReemplazadoOriginalmente.getFechaInscripcionINV(), Integer.parseInt(NOTA_REEMPLAZADO_POR));
        cambiarTipoEventoParaReactivar(rcnDataModel);
        rcnReemplazadoOriginalmente = rcnDataModel.getRcn();
        //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
        if (rcnReemplazadoOriginalmente.getNotas() != null) {
            rcnReemplazadoOriginalmente.setNotas(NotasUtilities.quitarUltimoCaracter(rcnReemplazadoOriginalmente.getNotas(), NotasUtilities.BARRA_VERTICAL));
        }
        if (rcnReemplazadoOriginalmente.getNotasIRG() != null) {
            rcnReemplazadoOriginalmente.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcnReemplazadoOriginalmente.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
        }
        daoRcn.edit(rcnReemplazadoOriginalmente);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro reemplazado erroneamente con serial: " + rcnReemplazadoOriginalmente.getSerial()
                + " y fecha de Inscripcion: " + rcnReemplazadoOriginalmente.getFechaInscripcion() + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar SircRCD Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el SircRCD reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarSircRCDReemplazadoOriginalmente() throws Exception {
        String serialSircReemp = sircRCDReemplazadoOriginalmente.getSerial();
        Date fechaInsSircReemp = sircRCDReemplazadoOriginalmente.getFechaInscripcion();
        buscarYactualizarRegistroActualizacionesSIRC(serialSircReemp, fechaInsSircReemp);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro SIRC reemplazado erroneamente con serial: " + serialSircReemp
                + " y fecha de Inscripcion: " + fechaInsSircReemp + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar SircRCM Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el SircRCM reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarSircRCMReemplazadoOriginalmente() throws Exception {
        String serialSircReemp = sircRCMReemplazadoOriginalmente.getSerial();
        Date fechaInsSircReemp = sircRCMReemplazadoOriginalmente.getFechaInscripcion();
        buscarYactualizarRegistroActualizacionesSIRC(serialSircReemp, fechaInsSircReemp);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro SIRC reemplazado erroneamente con serial: " + serialSircReemp
                + " y fecha de Inscripcion: " + fechaInsSircReemp + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar SircRCNNip Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el SircRCNNip reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarSircRCNNipReemplazadoOriginalmente() throws Exception {
        String serialSircReemp = sircRCNNipReemplazadoOriginalmente.getSerial();
        Date fechaInsSircReemp = sircRCNNipReemplazadoOriginalmente.getFechaInscripcion();
        buscarYactualizarRegistroActualizacionesSIRC(serialSircReemp, fechaInsSircReemp);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro SIRC reemplazado erroneamente con serial: " + serialSircReemp
                + " y fecha de Inscripcion: " + fechaInsSircReemp + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Reactivar SircRCNNuip Reemplazado Originalmente" defaultstate="collapsed">
    /**
     * Reactiva el SircRCNNuip reemplazado originalmente
     *
     * @throws Exception La excepcion lanzada en caso de que la persitencia
     * falle
     */
    public void reactivarSircRCNNuipReemplazadoOriginalmente() throws Exception {
        String serialSircReemp = sircRCNNuipReemplazadoOriginalmente.getSerial();
        Date fechaInsSircReemp = sircRCNNuipReemplazadoOriginalmente.getFechaInscripcion();
        buscarYactualizarRegistroActualizacionesSIRC(serialSircReemp, fechaInsSircReemp);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion",
                "El registro SIRC reemplazado erroneamente con serial: " + serialSircReemp
                + " y fecha de Inscripcion: " + fechaInsSircReemp + " ha sido corregido!");
    }
    // </editor-fold>

    // <editor-fold desc="Cambiar Tipo Evento Para Reactivar RCX" defaultstate="collapsed">
    /**
     * Cambia el tipo evento para reactivar un RCX
     *
     * @param rcxReemplazadoOriginalmente El RCX a reactivar
     */
    public void cambiarTipoEventoParaReactivar(RcXDataModel rcxReemplazadoOriginalmente) {
        String tipoEventoActual = rcxReemplazadoOriginalmente.getTipoEventoRCx().getCodTipoEventoRCx();
        if (tipoEventoActual.equals(TIPO_EVENTO_INSCRIPCION)
                || tipoEventoActual.equals(TIPO_EVENTO_REEMPLAZO_SERIAL)) {
            rcxReemplazadoOriginalmente.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_AUTORIZADO));
        }
        if (tipoEventoActual.equals(TIPO_EVENTO_POSTGRABACION_INSCRIPCION)
                || tipoEventoActual.equals(TIPO_EVENTO_POSTGRABACION_REEMPLAZO)) {
            rcxReemplazadoOriginalmente.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_CONFIRMACION_GRABADO));
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar y Actualizar Registro Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Busca y actualiza un registro de la tabla ActualizacionesSIRC
     *
     * @param serialSircReemp el serial del registro SIRC reemplazado
     * @param fechaInsSircReemp la fecha de inscripcion del registro SIRC
     * reemplazado
     * @return TRUE si la actualzacion fue exitosa
     * @throws Exception La excepcion lanzada en caso de fallar la persistencia
     */
    public boolean buscarYactualizarRegistroActualizacionesSIRC(String serialSircReemp, Date fechaInsSircReemp) throws Exception {
        if (serialSircReemp != null && fechaInsSircReemp != null) {
            ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSirc(serialSircReemp, fechaInsSircReemp);
            if (actualizacionesSirc != null) {
                //Si tiene informacion de imagen asociada...
                if (actualizacionesSirc.getImagen() != null) {
                    //Editar el registro...
                    actualizacionesSirc.setTipoEventoRCx(null);
                    actualizacionesSirc.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_AUTORIZADO));
                    actualizacionesSirc.setNota(null);
                    actualizacionesSirc.setDescripcionNota(null);
                    actualizacionesSirc.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                    actualizacionesSirc.setIpUsuario(getIpClient());
                    actualizacionesSirc.setUsuario(getUserLogin());
                    daoActualizacionesSirc.edit(actualizacionesSirc);
                } else {
                    //Eliminar el registro
                    daoActualizacionesSirc.destroy(actualizacionesSirc.getIdactualizacionesSirc());
                }
                return true;
            }
        }
        return false;
    }
    // </editor-fold>     

    // <editor-fold desc="Obtener Fecha Segun String" defaultstate="collapsed"> 
    /**
     * Obtiene la fecha segun una fecha tipo String
     *
     * @param fechaString la fecha a convertir a Date
     * @param formato el formato de la fecha String
     * @return la fecha convertida
     */
    private Date obtenerFechaSegunString(String fechaString, String formato) {
        Date fechaObtenida;
        SimpleDateFormat formatter = new SimpleDateFormat(formato);
        try {
            fechaObtenida = formatter.parse(fechaString);
        } catch (ParseException e) {
            return null;
        }
        return fechaObtenida;
    }
    // </editor-fold>    

    // <editor-fold desc="Obtener Estado Por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "estados" segun el codigo
     *
     * @param codigo el codigo del estado a buscar
     * @return el estado encontrado
     */
    public Estados obtenerEstadoPorCodigo(String codigo) {
        String namedQuery = "Estados.findByCodEstados";
        String[] parametros = {"codEstados"};
        Object[] valores = {codigo};
        List<Estados> estadosEncontrados
                = daoEstados.findQuery(namedQuery, parametros, valores);
        if (estadosEncontrados != null && !estadosEncontrados.isEmpty()) {
            Estados estadoEncontrado = estadosEncontrados.get(0);
            return estadoEncontrado;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Tipo Evento RCX Por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "tipoEventoRCx" segun el codigo
     *
     * @param codigo El codigo del tipoEventoRCx a buscar
     * @return el tipoEventoRCx encontrado
     */
    public TipoEventoRCx obtenerTipoEventoRCxPorCodigo(String codigo) {
        String namedQuery = "TipoEventoRCx.findByCodTipoEventoRCx";
        String[] parametros = {"codTipoEventoRCx"};
        Object[] valores = {codigo};
        List<TipoEventoRCx> tiposEventosRCxEncontrados
                = daoTipoEventoRCx.findQuery(namedQuery, parametros, valores);
        if (tiposEventosRCxEncontrados != null
                && !tiposEventosRCxEncontrados.isEmpty()) {
            TipoEventoRCx tipoEventoRCxEncontrado
                    = tiposEventosRCxEncontrados.get(0);
            return tipoEventoRCxEncontrado;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Es PostGrabacion Reemplazo" defaultstate="collapsed">
    /**
     * Verifica si el registro seleccionado es PostGrabacion Reemplazo
     *
     * @return
     */
    public boolean esPostGrabacionnReemplazo() {
        if (rcxSeleccionado != null && rcxSeleccionado.getTipoEventoRCx() != null) {
            String codTipoEvento = rcxSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx();
            if (codTipoEvento.equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"))) {
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Encontro Registro Reemplazado por RCD" defaultstate="collapsed">
    /**
     * Verifica si se encontro un registro reemplazado en RCD o SircRCD
     *
     * @return TRUE si se encontro un registro reemplazado
     */
    public boolean encontroRegistroReemplazadoPorRCD() {
        return rcdReemplazadoOriginalmente != null
                || sircRCDReemplazadoOriginalmente != null 

//                22/01/2016 @autor Lorena Bohorquez                 
                || actualizacionesSircReemOriginalmenteRCD != null;
    }
    // </editor-fold>

    // <editor-fold desc="Encontro Registro Reemplazado por RCM" defaultstate="collapsed">
    /**
     * Verifica si se encontro un registro reemplazado en RCM o SircRCM
     *
     * @return TRUE si se encontro un registro reemplazado
     */
    public boolean encontroRegistroReemplazadoPorRCM() {
        return rcmReemplazadoOriginalmente != null
                || sircRCMReemplazadoOriginalmente != null 

//                22/01/2016 @autor Lorena Bohorquez 
                || actualizacionesSircReemOriginalmenteRCM != null;
    }
    // </editor-fold>

    // <editor-fold desc="Encontro Registro Reemplazado por RCN" defaultstate="collapsed">
    /**
     * Verifica si se encontro un registro reemplazado en RCN o SircRCNNip o
     * SircRCNNuip
     *
     * @return TRUE si se encontro un registro reemplazado
     */
    public boolean encontroRegistroReemplazadoPorRCN() {
        return rcnReemplazadoOriginalmente != null
                || sircRCNNipReemplazadoOriginalmente != null
                || sircRCNNuipReemplazadoOriginalmente != null
                
//                22/01/2016 @autor Lorena Bohorquez 
                || actualizacionesSircReemOriginalmenteRCN != null;
    }
    // </editor-fold>

    // <editor-fold desc="Es PostGrabacion Inscripcion" defaultstate="collapsed">
    /**
     * Verifica si el registro seleccionado es PostGrabacion Inscripcion
     *
     * @return
     */
    public boolean esPostGrabacionnInscripcion() {
        if (rcxSeleccionado != null && rcxSeleccionado.getTipoEventoRCx() != null) {
            String codTipoEvento = rcxSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx();
            if (codTipoEvento.equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"))) {
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensaje" defaultstate="collapsed">
    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    protected void lanzarMensaje(
            FacesMessage.Severity tipo,
            String titulo,
            String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener ActualizacionesSirc" defaultstate="collapsed">
    /**
     * Busca y devuelve un registro ActualizacionesSirc
     *
     * @param serial el serial a comparar
     * @param fechaInsc la fecha inscripcion a comparar
     * @return el registro ActualizacionesSirc encontrado
     */
    public ActualizacionesSirc obtenerActualizacionesSirc(String serial, Date fechaInsc) {
        if (serial != null && !serial.isEmpty() && fechaInsc != null) {
            String namedQuery = "ActualizacionesSirc.findBySerialFchInscripcion";
            String[] parametros = {"serial", "fechaInscripcion"};
            Object[] valores = {serial, fechaInsc};
            List<ActualizacionesSirc> actualizacionesSircEncontrados = daoActualizacionesSirc.findQuery(namedQuery, parametros, valores);
            if (actualizacionesSircEncontrados != null && !actualizacionesSircEncontrados.isEmpty()) {
                ActualizacionesSirc actualizacionesSircEncontrado = actualizacionesSircEncontrados.get(0);
                return actualizacionesSircEncontrado;
            }
        }
        return null;
    }
    // </editor-fold>    

    // <editor-fold desc="Agregar Ceros a la Izquierda" defaultstate="collapsed">
    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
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
    // </editor-fold>

    // <editor-fold desc="Obtener Ip Cliente" defaultstate="collapsed">
    /**
     * Obtiene la ip del cliente
     *
     * @return La ip del cliente
     */
    protected String getIpClient() {
        return ((HttpServletRequest) FacesContext.getCurrentInstance().
                getExternalContext().getRequest()).getRemoteAddr();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Usuario Logueado" defaultstate="collapsed">
    /**
     * Obtiene el userLogin en sesión
     *
     * @return El usuario
     */
    protected String getUserLogin() {
        String ret;
        ret = (String) this.getFromSession("login");
        return ret;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Objeto de Sesion" defaultstate="collapsed">
    /**
     * Obtiene un objeto en sesión
     *
     * @param nameOnSession Objeto en sesión a retornar
     * @return Objeto de sesión
     */
    private Object getFromSession(String nameOnSession) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        return sessionMap.get(nameOnSession);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCD por IdRCD" defaultstate="collapsed">
    public List<ObservacionesRCD> obtenerObservacionesRCDporIdRCD(Integer idRcd) {
        String namedQuery = "ObservacionesRCD.findByIdRcd";
        String[] parameterNames = {"idRCD"};
        List<ObservacionesRCD> observacionesRCDListEncontradas
                = daoObservacionesRCD.findQuery(namedQuery, parameterNames, idRcd);
        return observacionesRCDListEncontradas != null
                ? observacionesRCDListEncontradas : new ArrayList<ObservacionesRCD>();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCM por IdRCM" defaultstate="collapsed">
    public List<ObservacionesRCM> obtenerObservacionesRCMporIdRCM(Integer idRcm) {
        String namedQuery = "ObservacionesRCM.findByIdRcm";
        String[] parameterNames = {"idRCM"};
        List<ObservacionesRCM> observacionesRCMListEncontradas
                = daoObservacionesRCM.findQuery(namedQuery, parameterNames, idRcm);
        return observacionesRCMListEncontradas != null
                ? observacionesRCMListEncontradas : new ArrayList<ObservacionesRCM>();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCN por IdRCN" defaultstate="collapsed">
    public List<ObservacionesRCN> obtenerObservacionesRCNporIdRCN(Integer idRcn) {
        String namedQuery = "ObservacionesRCN.findByIdRcn";
        String[] parameterNames = {"idRCN"};
        List<ObservacionesRCN> observacionesRCNListEncontradas
                = daoObservacionesRCN.findQuery(namedQuery, parameterNames, idRcn);
        return observacionesRCNListEncontradas != null
                ? observacionesRCNListEncontradas : new ArrayList<ObservacionesRCN>();
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCD por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCD segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCD con los datos encontrados
     */
    public List<Rcd> buscarRegistrosRCDSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        Map<Integer, Rcd> registrosRCD = new HashMap<Integer, Rcd>();
        List<Rcd> registrosRCDEncontrados = new ArrayList<Rcd>();
        List<Rcd> registrosRCDEncontradosINV = new ArrayList<Rcd>();

        //Buscar por serial y fecha de inscripcion
        //22/01/2016  @autor Lorena Bohorquez 
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
            String namedQuery = "Rcd.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};

            if (fechaInscripcion.getFechaDate() == null) {
                Date fecha = DateOperations.getFecha(fechaInscripcion.getFechaString(), "yyyy-MM-dd");
                if (fecha != null) {
                    Object[] valores = {serial, fecha, listaEstadosProceso, listaTipoEventoRcx};
                    registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
                }
            } else {
                Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
                registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
            }
            //Buscar por serial y fecha de inscripcion invalida
            String namedQuery2 = "Rcd.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros2 = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
            registrosRCDEncontradosINV = daoRcd.findQuery(namedQuery2, parametros2, valores);
        }
        for (Rcd rcd : registrosRCDEncontrados) {
            registrosRCD.put(rcd.getIdRCD(), rcd);
        }
        for (Rcd rcd : registrosRCDEncontradosINV) {
            registrosRCD.put(rcd.getIdRCD(), rcd);
        }

        return new ArrayList(registrosRCD.values());
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCD por Serial, Fecha de Inscripcion y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCD segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice de RCD</li>
     * </ul>
     * 2018-04-13<br>
     * José Polo.
     * </p>
     * 
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCD con los datos encontrados
     */
    public List<SircRCD> buscarRegistrosSircRCDSerialFechaInscEstadoValido(String serial, FechaInvalidaDataModel fechaInscripcion) {
        List<SircRCD> registrosSircRCDEncontrados = new ArrayList<SircRCD>();
        
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            if(ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF.equals(ClienteWSUtilities.WS_OFF)){
                daoSircRCD = new SircGenericController<SircRCD>(SircRCD.class, null, null);
                String namedQuery = "SircRCD.findBySerial_FechaInscripcion_EstadoValido";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion.getFechaDate()};
                registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
                
            } else {
                try {
                    registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaInscripcion.getFechaDate());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                Logger.getLogger(EdicionSerialesSessionBean.class.getName()).log(Level.SEVERE, null, ex);
            } 
            }
        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCM por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCM segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCM con los datos encontrados
     */
    public List<Rcm> buscarRegistrosRCMSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        List<Rcm> registrosRCMEncontrados = new ArrayList<Rcm>();
        List<Rcm> registrosRCMEncontradosINV = new ArrayList<Rcm>();

        //Buscar por serial y fecha de inscripcion 
        // 22/01/2016  @autor Lorena Bohorquez 
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            String namedQuery = "Rcm.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
            System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            System.out.println("BUSCAR EN RCM POR SERIAL Y FECHA INSCRIPCION");
            System.out.println("serial " + serial);
            System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
            registrosRCMEncontrados = daoRcm.findQuery(namedQuery, parametros, valores);
        }

        //Si no encontro nada...
        if (registrosRCMEncontrados.isEmpty()) {
            //Buscar por serial y fecha de inscripcion invalida
            if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
                String namedQuery = "Rcm.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
                String[] parametros = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
                Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN RCM POR SERIAL Y FECHA INSCRIPCION INV");
                System.out.println("serial " + serial);
                System.out.println("fechaInscripcionINV " + fechaInscripcion.getFechaString());
                registrosRCMEncontradosINV = daoRcm.findQuery(namedQuery, parametros, valores);
            }
        }

        List<Rcm> totalRegistrosRCMEncontrados = new ArrayList<Rcm>();
        totalRegistrosRCMEncontrados.addAll(registrosRCMEncontrados);
        totalRegistrosRCMEncontrados.addAll(registrosRCMEncontradosINV);

        return totalRegistrosRCMEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCN por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCN segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCN con los datos encontrados
     */
    public List<Rcn> buscarRegistrosRCNSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        Map<Integer, Rcn> registrosRCN = new HashMap<Integer, Rcn>();
        List<Rcn> registrosRCNEncontrados = new ArrayList<Rcn>();
        List<Rcn> registrosRCNEncontradosInv = new ArrayList<Rcn>();

//        22/01/2016  @autor Lorena Bohorquez 
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
            //Buscar por serial y fecha de inscripcion
            String namedQuery = "Rcn.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};

            if (fechaInscripcion.getFechaDate() == null) {
                Date fecha = DateOperations.getFecha(fechaInscripcion.getFechaString(), "yyyy-MM-dd");
                if (fecha != null) {
                    Object[] valores = {serial, fecha, listaEstadosProceso, listaTipoEventoRcx};
                    registrosRCNEncontrados = daoRcn.findQuery(namedQuery, parametros, valores);
                }
            } else {
                Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
                registrosRCNEncontrados = daoRcn.findQuery(namedQuery, parametros, valores);
            }

            //Buscar por serial y fecha de inscripcion inválida
            String namedQuery2 = "Rcn.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros2 = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores2 = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
            registrosRCNEncontradosInv = daoRcn.findQuery(namedQuery2, parametros2, valores2);
        }
        for (Rcn rcn : registrosRCNEncontrados) {
            registrosRCN.put(rcn.getIdRCN(), rcn);
        }
        for (Rcn rcn : registrosRCNEncontradosInv) {
            registrosRCN.put(rcn.getIdRCN(), rcn);
        }

        return new ArrayList(registrosRCN.values());
    }
    // </editor-fold>    

    //<editor-fold defaultstate="collapsed" desc="Accesores y mutadores">
    public RcXDataModel getRcxSeleccionado() {
        return rcxSeleccionado;
    }

    public void setRcxSeleccionado(RcXDataModel rcxSeleccionado) {
        this.rcxSeleccionado = rcxSeleccionado;
    }

    public boolean isEstaEnEdicion() {
        return estaEnEdicion;
    }

    public void setEstaEnEdicion(boolean estaEnEdicion) {
        this.estaEnEdicion = estaEnEdicion;
    }

    public boolean isReemplazarOtroRegistro() {
        return reemplazarOtroRegistro;
    }

    public void setReemplazarOtroRegistro(boolean reemplazarOtroRegistro) {
        this.reemplazarOtroRegistro = reemplazarOtroRegistro;
    }

    public ReemplazoBean getReemplazoBean() {
        return reemplazoBean;
    }

    public void setReemplazoBean(ReemplazoBean reemplazoBean) {
        this.reemplazoBean = reemplazoBean;
    }

    public List<ObservacionesRCD> getObservacionesRCD() {
        return observacionesRCD;
    }

    public void setObservacionesRCD(List<ObservacionesRCD> observacionesRCD) {
        this.observacionesRCD = observacionesRCD;
    }

    public List<ObservacionesRCM> getObservacionesRCM() {
        return observacionesRCM;
    }

    public void setObservacionesRCM(List<ObservacionesRCM> observacionesRCM) {
        this.observacionesRCM = observacionesRCM;
    }

    public List<ObservacionesRCN> getObservacionesRCN() {
        return observacionesRCN;
    }

    public void setObservacionesRCN(List<ObservacionesRCN> observacionesRCN) {
        this.observacionesRCN = observacionesRCN;
    }

    public List<NotasUtilities.NotaConInfoAdicional> getNotasRCD() {
        return notasRCD;
    }

    public void setNotasRCD(List<NotasUtilities.NotaConInfoAdicional> notasRCD) {
        this.notasRCD = notasRCD;
    }

    public List<NotasUtilities.NotaConInfoAdicional> getNotasRCM() {
        return notasRCM;
    }

    public void setNotasRCM(List<NotasUtilities.NotaConInfoAdicional> notasRCM) {
        this.notasRCM = notasRCM;
    }

    public List<NotasUtilities.NotaConInfoAdicional> getNotasRCN() {
        return notasRCN;
    }

    public void setNotasRCN(List<NotasUtilities.NotaConInfoAdicional> notasRCN) {
        this.notasRCN = notasRCN;
    }

    public Rcd getRcdReemplazadoOriginalmente() {
        return rcdReemplazadoOriginalmente;
    }

    public void setRcdReemplazadoOriginalmente(Rcd rcdReemplazadoOriginalmente) {
        this.rcdReemplazadoOriginalmente = rcdReemplazadoOriginalmente;
    }

    public Rcm getRcmReemplazadoOriginalmente() {
        return rcmReemplazadoOriginalmente;
    }

    public void setRcmReemplazadoOriginalmente(Rcm rcmReemplazadoOriginalmente) {
        this.rcmReemplazadoOriginalmente = rcmReemplazadoOriginalmente;
    }

    public Rcn getRcnReemplazadoOriginalmente() {
        return rcnReemplazadoOriginalmente;
    }

    public void setRcnReemplazadoOriginalmente(Rcn rcnReemplazadoOriginalmente) {
        this.rcnReemplazadoOriginalmente = rcnReemplazadoOriginalmente;
    }

    public SircRCD getSircRCDReemplazadoOriginalmente() {
        return sircRCDReemplazadoOriginalmente;
    }

    public void setSircRCDReemplazadoOriginalmente(SircRCD sircRCDReemplazadoOriginalmente) {
        this.sircRCDReemplazadoOriginalmente = sircRCDReemplazadoOriginalmente;
    }

    public SircRCM getSircRCMReemplazadoOriginalmente() {
        return sircRCMReemplazadoOriginalmente;
    }

    public void setSircRCMReemplazadoOriginalmente(SircRCM sircRCMReemplazadoOriginalmente) {
        this.sircRCMReemplazadoOriginalmente = sircRCMReemplazadoOriginalmente;
    }

    public SircRCNNip getSircRCNNipReemplazadoOriginalmente() {
        return sircRCNNipReemplazadoOriginalmente;
    }

    public void setSircRCNNipReemplazadoOriginalmente(SircRCNNip sircRCNNipReemplazadoOriginalmente) {
        this.sircRCNNipReemplazadoOriginalmente = sircRCNNipReemplazadoOriginalmente;
    }

    public SircRCNNuip getSircRCNNuipReemplazadoOriginalmente() {
        return sircRCNNuipReemplazadoOriginalmente;
    }

    public void setSircRCNNuipReemplazadoOriginalmente(SircRCNNuip sircRCNNuipReemplazadoOriginalmente) {
        this.sircRCNNuipReemplazadoOriginalmente = sircRCNNuipReemplazadoOriginalmente;
    }

    public boolean isRenderedRegistrosEntontrados() {
        return renderedRegistrosEntontrados;
    }

    public void setRenderedRegistrosEntontrados(boolean renderedRegistrosEntontrados) {
        this.renderedRegistrosEntontrados = renderedRegistrosEntontrados;
    }

    public List<Rcd> getRegistrosRCDEncontradosList() {
        return registrosRCDEncontradosList;
    }

    public void setRegistrosRCDEncontradosList(List<Rcd> registrosRCDEncontradosList) {
        this.registrosRCDEncontradosList = registrosRCDEncontradosList;
    }

    public List<Rcm> getRegistrosRCMEncontradosList() {
        return registrosRCMEncontradosList;
    }

    public void setRegistrosRCMEncontradosList(List<Rcm> registrosRCMEncontradosList) {
        this.registrosRCMEncontradosList = registrosRCMEncontradosList;
    }

    public List<Rcn> getRegistrosRCNEncontradosList() {
        return registrosRCNEncontradosList;
    }

    public void setRegistrosRCNEncontradosList(List<Rcn> registrosRCNEncontradosList) {
        this.registrosRCNEncontradosList = registrosRCNEncontradosList;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public ActualizacionesSirc getActualizacionesSircReemOriginalmenteRCN() {
        return actualizacionesSircReemOriginalmenteRCN;
    }

    public void setActualizacionesSircReemOriginalmenteRCN(ActualizacionesSirc actualizacionesSircReemOriginalmenteRCN) {
        this.actualizacionesSircReemOriginalmenteRCN = actualizacionesSircReemOriginalmenteRCN;
    }

    public FechaInvalidaDataModel getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }
    //</editor-fold>

}
