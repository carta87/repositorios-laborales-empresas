/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBean;
import co.gov.rnec.srcw.business.cucomunes.NotasBean;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.getListaEstadosValidosWS;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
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
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * Clase que administra los eventos para el proceso de postgrabación de
 * Reemplazo RCN
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añaden los métodos {@link #agregarResultadoSircRCNNuipAConsultaRCN(java.util.List, int, boolean) agregarResultadoSircRCNNuipAConsultaRCN}
 * y {@link #agregarResultadoSircRCNNipAConsultaRCN(java.util.List, java.lang.Integer, boolean) agregarResultadoSircRCNNipAConsultaRCN}</li>
 * </ul>
 * <p>José Polo - 2017-09-25.</p>
 * 
 * @author Leonardo Herrera Rojas Fecha 24-02-2015
 */
@ManagedBean
@ViewScoped
public class CtrlPostReemplazoRCN extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlPostReemplazoRCN.class.getName());
    /**
     * DAO que realiza consultas sobre la tabla RCD
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * DAO que realiza consultas sobre la tabla actualizacionesSirc
     */
    private JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc;

    // <editor-fold desc="Variables de clase" defaultstate="collapsed">
    //valiable del estado del proceso
    private String proceso;
    private boolean continuar = false;
    private Integer pestanaActual;

    // Variable para definir el tipo de búsqueda del registro a reemplazar
    private boolean buscaPorSerial;

    //Variables en busqueda de registro a reemplazar por tomo y folio o Serial y fecha
    private List<Sexo> listaSexo;
    private String tfPrimerApellido;
    private String tfSegundoApellido;
    private String tfPrimerNombre;
    private String tfSegundoNombre;
    private Date tfFecNacimiento;
    private Sexo tfSexo;
    private Oficina tfOficina;
    private HashMap<String, String> original;

    private String serialS = "";
    private FechaInvalidaDataModel fecInscripcionS;
    private List<ConsultaRCN> consultaRCN;
    private ConsultaRCN registroReemplazar;

    //Variables para búsqueda de registro a postGrabar
    private String serialPost;
    private FechaInvalidaDataModel fechaInscPost;
    private List<ClaseDoc> listaClaseDocPost;
    private ClaseDoc claseDocPost;
    private String numDocInscPost;
    private String otroDocInscPost;
    private List<ConsultaRCN> consultaRCNPost;
    private Oficina oficinaPost;

    //Variables del nuevo registro
    private String campoActual = "";
    private List<ObservacionesRCN> observacionesActual;
    private HashMap<String, List<ObservacionesRCN>> ListaObservacionesCampo;
    private HashMap<String, List<ObservacionesRCN>> seleccionObservacionesCampo;
    private HashMap<String, List<ObservacionesRCN>> sistemaObservacionesCampo;
    private List<TipoAntecedenteRCx> listaTipoAntecedente;
    private String tipoAntecedente;
    private List<TipoAntecedenteNotaRCx> listaTipoAntecedenteNota;
    private List<TipoAntecedenteNotaRCx> seleccionTipoAntecedenteNota;
    private List<Particula> listaParticula;
    private String codGrupoSang;
    private String factorRh;
    private List<TipoFiliacion> listaTipoFiliacion;
    private List<Pais> listaPais;
    private List<Depto> listaDepartamento;
    private List<Mpio> listaMunicipio;
    private List<Correg> listaCorregimiento;
    private List<String> listaGrupoSang;
    private List<String> listaFactorRh;
    private List<ClaseDoc> listaClaseDocMadre;
    private List<ClaseDoc> listaClaseDocPadre;
    private List<ClaseDoc> listaClaseDocTestigo1;
    private List<ClaseDoc> listaClaseDocTestigo2;
    private List<ClaseDoc> listaClaseDocDenunciante;
    private List<TipoDeclaranteJuridico> listaTipoDeclaranteJuridico;
    private List<Notas> listaNotas;
    private List<Notas> seleccionNotas;
    private List<Notas> listaNotasActual;
    private Notas notaReemplazo;
    private boolean firmaDec = false;
    private boolean firmaFunRec = false;
    private boolean firmaFunReg = false;
    private boolean firmaPadres = false;
    private boolean firmaValida = false;
    private boolean existeDoble = false;
    private FechaInvalidaDataModel fechaNacimientoInscrito;
    private String descripcionAntecedente = "";
    private String descripcionDeclarante = "";
    private Rcn registro;
    private Rcn rcnTemp;
    private Integer idRcn;

    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;

    /**
     * Oficina que ejecuto la asignación automática.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que ejecuto la asignación automática.
     */
    private String usuario;

    /**
     * Indicador de edición de serial
     */
    private boolean edicionSerial = false;

    /**
     * Registro para el cual se hace la edición de serial
     */
    private boolean modRegistro = false;

    @ManagedProperty(value = "#{especificarOficinaBean}")
    private EspecificarOficinaBean especificarOficinaBean;

    /**
     * Bean que maneja las notas del registro
     */
    @ManagedProperty(value = "#{notasBean}")
    protected NotasBean notasBean;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    @PostConstruct
    public void inicio() {
        daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        daoActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        this.ListaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();
        this.seleccionObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();
        this.sistemaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();
        this.observacionesActual = new ArrayList<ObservacionesRCN>();
        this.buscaPorSerial = true;
        this.original = new HashMap<String, String>();
        this.oficina = (Oficina) super.getFromSession("oficina");
        this.usuario = (String) super.getFromSession("login");
        inicializarObservaciones();
        registro = new Rcn();
        JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
        listaSexo = jpaSexo.findQuery("Sexo.findAll", null);

        inicializarEdicionSeriales();

    }

    /**
     * Recupera el id del registro a editar de la variable de sesion
     * "idRcdEditar" y obtiene el registro RCD con este id para cargar los datos
     * en el formulario
     *
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
     */
    public void inicializarEdicionSeriales() {

        //simular edicion de serial
        /*
         JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
         registro = jpaRcn.find(468);
         edicionSerialesSessionBean.setRcxSeleccionado(new RcXDataModel(registro));
         edicionSerialesSessionBean.setEstaEnEdicion(true);
         JpaGenericController<ObservacionesRCN> daoObservacionesRCN = new JpaGenericController<ObservacionesRCN>(ObservacionesRCN.class);
         String namedQuery = "ObservacionesRCN.findByIdRcn";
         String[] parameterNames = {"idRCN"};
         List<ObservacionesRCN> observacionesRCNListEncontradas
         = daoObservacionesRCN.findQuery(namedQuery, parameterNames, registro.getIdRCN());
         edicionSerialesSessionBean.setObservacionesRCN(observacionesRCNListEncontradas != null
         ? observacionesRCNListEncontradas : new ArrayList<ObservacionesRCN>());
         edicionSerialesSessionBean.setReemplazarOtroRegistro(true);
         */
        //fin simular
        if (edicionSerialesSessionBean.getRcxSeleccionado() != null
                && edicionSerialesSessionBean.getRcxSeleccionado().getRcn() != null) {
            Rcn rcnAEditar = edicionSerialesSessionBean.getRcxSeleccionado().getRcn();
            if (rcnAEditar != null) {
                cargarEdicionSerial(rcnAEditar);
                if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                    this.edicionSerial = edicionSerialesSessionBean.isEstaEnEdicion();
                    if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                        //Saltarse la busqueda del registro a reemplazar. 
                        //Ir directamante a los datos del registro que reemplazo
                        this.proceso = "VL-6";
                        oficinaPost = registro.getCodOficina();
                        especificarOficinaBean.setOficinaDeRegistro(oficinaPost);
                        List<Oficina> listaOficinas = new ArrayList<Oficina>();
                        listaOficinas.add(registro.getCodOficina());
                        especificarOficinaBean.setOficinasFiltradas(listaOficinas);
                    } else {
                        this.proceso = "VL-1";
                        modRegistro = true;
                    }
                }
            } else {
                this.proceso = "VL-1";
            }
            edicionSerialesSessionBean.setRcxSeleccionado(null);
        } else {
            this.proceso = "VL-1";
        }
    }

    /**
     * Cargar datos del registro en edición de seriales
     *
     * @param rcnAeditar
     */
    public void cargarEdicionSerial(Rcn rcnAeditar) {

        //JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        //registro = jpaRcn.find(209);
        registro = rcnAeditar;
        idRcn = registro.getIdRCN();
        serialPost = registro.getSerial();

        fechaInscPost = new FechaInvalidaDataModel();
        fechaInscPost.setFechaDate(registro.getFechaInscripcion());
        if (registro.getFechaInscripcionINV() != null && !registro.getFechaInscripcionINV().isEmpty()) {
            fechaInscPost.setFechaString(registro.getFechaInscripcionINV());
        } else {
            fechaInscPost.setFechaString(DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "dd/MM/yyyy"));
        }

        //Seleccionar los tipos de documento aplicables al proceso
        listaClaseDocPost = obtenerClaseDocImplicado("");
        claseDocPost = registro.getClaseDocIdentidadInscrito();

        if (claseDocPost == null) {
            claseDocPost = new ClaseDoc(PropertyGetter.getConfigProperty("SIN_INFORMACION"));
        } else {
            if (listaClaseDocPost.indexOf(claseDocPost) == -1) {
                claseDocPost = new ClaseDoc(PropertyGetter.getConfigProperty("OTRO"));
            }
        }

        numDocInscPost = registro.getNumeroDocIdentidadInscrito();
        otroDocInscPost = registro.getOtroDocIdentidadInscrito();

        tipoAntecedente = registro.getTipoDocAntecedente().getCodTipoDocAntecedente();
        cambiarDocAntecedente();

        seleccionNotas = new ArrayList<Notas>();
        seleccionTipoAntecedenteNota = new ArrayList<TipoAntecedenteNotaRCx>();
        seleccionNotas = NotaParser.stringToNotas(registro.getNotas());
        notaReemplazo = new Notas();

        for (int i = 0; i < seleccionNotas.size(); i++) {
            //Obtener informacion de declarante y antecedente
            if (seleccionNotas.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"))
                    && seleccionNotas.get(i).getDescripcionUsuario().contains(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - ")) {
                descripcionAntecedente = seleccionNotas.get(i).getDescripcionUsuario();
                descripcionAntecedente = descripcionAntecedente.replaceAll(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - ", "");

            }
            if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                if (seleccionNotas.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"))
                        && seleccionNotas.get(i).getDescripcionUsuario().contains(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ")) {
                    descripcionDeclarante = seleccionNotas.get(i).getDescripcionUsuario();
                    descripcionDeclarante = descripcionDeclarante.replaceAll(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ", "");
                }
            }

            if (seleccionNotas.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                notaReemplazo = seleccionNotas.get(i);
            }

            for (int j = 0; j < listaTipoAntecedenteNota.size(); j++) {
                if (seleccionNotas.get(i).getCodNota().toString().equals(listaTipoAntecedenteNota.get(j).getCodNota().getCodNota().toString())
                        && !seleccionNotas.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                    seleccionTipoAntecedenteNota.add(listaTipoAntecedenteNota.get(j));
                }
            }
        }

        if (registro.getGrupoSang() != null) {
            factorRh = registro.getGrupoSang().getGrupoSangPK().getFactorRh();
            codGrupoSang = registro.getGrupoSang().getGrupoSangPK().getGrupoSang();
        }
        seleccionNotas = new ArrayList<Notas>();

        //cargar las observaciones 
        cargarObservaciones(edicionSerialesSessionBean.getObservacionesRCN());
    }

    /**
     * Método para validar la seleccion inicial del usuario
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void validarInicio() {

        //Si el registro s por serial continuar con la siguiente ventana
        if (this.buscaPorSerial == false) {
            this.proceso = "VL-2";
        } else {
            this.proceso = "VL-3";
        }
    }

    /**
     * Método para buscar el registro a reemplazar según los datos de búsqueda
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     *
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void buscarRegistro() {
        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            Query query;
            String consulta;
            Integer contar = 0;
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            EntityManager em = jpaRcn.getEntityManager();
            JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
            consultaRCN = new ArrayList<ConsultaRCN>();
            boolean sircwebRegistro=false;
            boolean sircRegistro=false;
            String estadoProceso="";
            if (this.buscaPorSerial == true) {
                continuar=true;
                String fechainscripcionAux=fecInscripcionS.getFechaString();
                Date fechaInscripciond = fechainscripcionAux != null && !fechainscripcionAux.isEmpty()
                            ? DateOperations.getFecha(fechainscripcionAux, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                            : null;
                Rcn consultaSRCWeb=daoRcn.find("Rcn.findBySerialFecha", new String[]{"serial","fechaInscripcion"},serialS,fechaInscripciond);
                if(consultaSRCWeb!=null){
                    estadoProceso=consultaSRCWeb.getEstadoProceso().getDescripcion();
                    sircwebRegistro=true;
                }
                if (serialS.isEmpty()) {
                    super.addMessageDetails("form:sSerial", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaserial");
                    continuar = false;
                }

                if (fecInscripcionS.getFechaDate() == null && fecInscripcionS.getFechaString().isEmpty()) {
                    super.addMessageDetails("form:sFecInscripcion", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltafecins");
                    continuar = false;
                }

                if (continuar == false) {
                    return;
                }
            } else {
                continuar = true;
                if (tfPrimerApellido.isEmpty()) {
                    super.addMessageDetails("form:tfPrimerApellido", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriape");
                    continuar = false;
                }

                if (tfPrimerNombre.isEmpty()) {
                    super.addMessageDetails("form:tfPrimerNombre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinom");
                    continuar = false;
                }

                if (especificarOficinaBean.getOficinaDeRegistro() == null) {
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaoficina");
                    continuar = false;
                }

                if (continuar == false) {
                    return;
                }

            }

            tfOficina = especificarOficinaBean.getOficinaDeRegistro();

			//Consulta sobre RCN
            consulta = "SELECT r FROM Rcn r ";
            if (this.buscaPorSerial == true) {
                consulta += " AND  r.serial = :serial";
                if (this.fecInscripcionS.getFechaDate() != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion";
                } else {
                    consulta += " AND r.fechaInscripcionINV = :fechaInscripcion";
                }
            } else {
                consulta += " AND  r.primerApellidoInscrito = :primerApellidoInscrito"
                        + " AND r.primerNombreInscrito = :primerNombreInscrito"
                        + " AND r.codOficina = :codOficina";

                if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                    consulta += " AND r.segundoNombreInscrito = :segundoNombreInscrito";
                }

                if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                    consulta += " AND r.segundoApellidoInscrito = :segundoApellidoInscrito";
                }

                if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                    consulta += " AND r.sexo = :sexo";
                }

                if (tfFecNacimiento != null) {
                    consulta += " AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito";
                }
            }
            if(consulta.contains("AND")){
                consulta=consulta.replaceFirst("AND", "WHERE");
            }

            query = em.createQuery(consulta);
            if (this.buscaPorSerial == true) {
                query.setParameter("serial", serialS);
                if (this.fecInscripcionS.getFechaDate() != null) {
                    query.setParameter("fechaInscripcion", fecInscripcionS.getFechaDate());
                } else {
                    query.setParameter("fechaInscripcion", fecInscripcionS.getFechaString());
                }
            } else {
                query.setParameter("primerApellidoInscrito", tfPrimerApellido);
                query.setParameter("primerNombreInscrito", tfPrimerNombre);
                query.setParameter("codOficina", tfOficina);

                if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                    query.setParameter("segundoNombreInscrito", tfSegundoNombre);
                }

                if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                    query.setParameter("segundoApellidoInscrito", tfSegundoApellido);
                }

                if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                    query.setParameter("sexo", tfSexo);
                }

                if (tfFecNacimiento != null) {
                    query.setParameter("fechaNacimientoInscrito", tfFecNacimiento);
                }
            }

            List<Rcn> rcn;
            if (!query.getResultList().isEmpty()) {
                rcn = (List<Rcn>) query.getResultList();
                for (int i = 0; i < rcn.size(); i++) {
                    contar++;
                    String lugNac = "";
                    lugNac += rcn.get(i).getMpioNacimientoInscrito() != null ? rcn.get(i).getMpioNacimientoInscrito().getDescripcion() + "/" : "/";
                    lugNac += rcn.get(i).getDeptoNacimientoInscrito() != null ? rcn.get(i).getDeptoNacimientoInscrito().getDescripcion() + "/" : "/";
                    lugNac += rcn.get(i).getPaisNacimientoInscrito() != null ? rcn.get(i).getPaisNacimientoInscrito().getDescripcion() : "";
                    if (this.buscaPorSerial == true) {
                        
                    }else{
                        consultaRCN.add(new ConsultaRCN(contar,
                                rcn.get(i).getIdRCN(),
                                rcn.get(i).getSerial(),
                                rcn.get(i).getFechaInscripcion(),
                                rcn.get(i).getFechaInscripcionINV(),
                                rcn.get(i).getFechaNacimientoInscrito(),
                                rcn.get(i).getSexo() != null ? rcn.get(i).getSexo().getCodSexo().toString() : "",
                                rcn.get(i).getNumeroDocIdentidadInscrito(),
                                rcn.get(i).getClaseDocIdentidadInscrito() != null ? rcn.get(i).getClaseDocIdentidadInscrito().getClaseDoc() : "",
                                rcn.get(i).getPrimerApellidoInscrito(),
                                rcn.get(i).getSegundoApellidoInscrito(),
                                rcn.get(i).getPrimerNombreInscrito(),
                                rcn.get(i).getSegundoNombreInscrito(),
                                rcn.get(i).getParticulaInscrito(),
                                rcn.get(i).getFechaNacimientoInscrito(),
                                rcn.get(i).getTomo(),
                                rcn.get(i).getFolio(),
                                rcn.get(i).getTipoEventoRCx().getDescripcion(),
                                "SIRCW",
                                "SRCW",
                                rcn.get(i).getCodOficina().getCodOficina() + " - " + rcn.get(i).getCodOficina().getDescripcion(),
                                lugNac,
                                rcn.get(i),
                                null,
                                null));
                    }
                }
            }

            if (this.buscaPorSerial == false || (this.buscaPorSerial == true && this.fecInscripcionS.getFechaDate() != null)) {

                List<SircRCNNuip> sircRCNNuip = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
                    em = jpaSircRCNNuip.getEntityManager();

                    //Consulta sobre SicrNuip
                    consulta = "SELECT r FROM SircRCNNuip r WHERE r.estado in (:estado)";
                    if (this.buscaPorSerial == true) {
                        consulta += " AND r.serial = :serial"
                                + " AND r.fechaInscripcion = :fechaInscripcion";
                    } else {
                        consulta += " AND r.apellido1 = :primerApellidoInscrito"
                                + " AND r.nombre1 = :primerNombreInscrito"
                                + " AND r.codOficina = :codOficina";

                        if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                            consulta += " AND r.nombre2 = :segundoNombreInscrito";
                        }

                        if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                            consulta += " AND r.apellido2 = :segundoApellidoInscrito";
                        }

                        if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                            consulta += " AND r.sexo = :sexo";
                        }

                        if (tfFecNacimiento != null) {
                            consulta += " AND r.fechaNacimiento = :fechaNacimientoInscrito";
                        }
                    }
                    query = em.createQuery(consulta);

                    query.setParameter("estado", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                    if (this.buscaPorSerial == true) {
                        query.setParameter("serial", String.format("%010d", Integer.parseInt(serialS)));
                        query.setParameter("fechaInscripcion", fecInscripcionS.getFechaDate());
                    } else {
                        query.setParameter("primerApellidoInscrito", tfPrimerApellido);
                        query.setParameter("primerNombreInscrito", tfPrimerNombre);
                        query.setParameter("codOficina", tfOficina.getCodOficina());

                        if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                            query.setParameter("segundoNombreInscrito", tfSegundoNombre);
                        }

                        if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                            query.setParameter("segundoApellidoInscrito", tfSegundoApellido);
                        }

                        if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                            query.setParameter("sexo", tfSexo.getCodSexo().toString());
                        }

                        if (tfFecNacimiento != null) {
                            query.setParameter("fechaNacimientoInscrito", tfFecNacimiento);
                        }
                    }

                    if (!query.getResultList().isEmpty()) {
                        sircRCNNuip = (List<SircRCNNuip>) query.getResultList();
                        contar = agregarResultadoSircRCNNuipAConsultaRCN(sircRCNNuip, contar, false);
                    }
                } else {
                    try {
                        if (this.buscaPorSerial == true) {    
                            sircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(serialS, fecInscripcionS.getFechaDate(),
                                           ClienteWSUtilities.getListaEstadosValidosWS());
                            
                        } else {
                            sircRCNNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(tfOficina.getCodOficina(), tfPrimerNombre,
                                    tfSegundoNombre, tfPrimerApellido, tfSegundoApellido, tfFecNacimiento,
                                    tfSexo.getCodSexo().toString(), getListaEstadosValidosWS());
                        }
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                    if (sircRCNNuip != null && !sircRCNNuip.isEmpty()) {
                        contar = agregarResultadoSircRCNNuipAConsultaRCN(sircRCNNuip, contar, false);
                        SircRCNNuip respuestaWebService=(SircRCNNuip) sircRCNNuip.get(0);
                        String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                        String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                        String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
                        if(respuestaWebService.getEstado().equals(estadoValido) || respuestaWebService.getEstado().equals(estadoAnomaloValido)
                        || respuestaWebService.getEstado().equals(estadoReemplazadoValido) || respuestaWebService.getEstado().equals(estadoAnomaloReemplazadoValido)){
                            sircRegistro=true;
                        }else{
                            super.addMessageDetails("form:sSerial", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.estadoNoValido");
                            continuar = false;
                            return;
                        }
                    }
                    
                }

                List<SircRCNNip> sircRCNNip = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                    em = jpaSircRCNNip.getEntityManager();

                    //Consulta sobre SicrNip
                    consulta = "SELECT r FROM SircRCNNip r WHERE r.estado in (:estado)";
                    if (this.buscaPorSerial == true) {
                        consulta += " AND r.serial = :serial"
                                + " AND r.fechaInscripcion = :fechaInscripcion";
                    } else {
                        consulta += " AND r.apellido1 = :primerApellidoInscrito"
                                + " AND r.nombre1 = :primerNombreInscrito"
                                + " AND r.codOficina = :codOficina";

                        if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                            consulta += " AND r.nombre2 = :segundoNombreInscrito";
                        }

                        if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                            consulta += " AND r.apellido2 = :segundoApellidoInscrito";
                        }

                        if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                            consulta += " AND r.sexo = :sexo";
                        }

                        if (tfFecNacimiento != null) {
                            consulta += " AND r.fechaNacimiento = :fechaNacimientoInscrito";
                        }
                    }

                    query = em.createQuery(consulta);

                    query.setParameter("estado", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
                            PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                    if (this.buscaPorSerial == true) {
                        query.setParameter("serial", String.format("%010d", Integer.parseInt(serialS)));
                        query.setParameter("fechaInscripcion", fecInscripcionS.getFechaDate());
                    } else {
                        query.setParameter("primerApellidoInscrito", tfPrimerApellido);
                        query.setParameter("primerNombreInscrito", tfPrimerNombre);
                        query.setParameter("codOficina", tfOficina.getCodOficina());

                        if (tfSegundoNombre != null && !tfSegundoNombre.isEmpty()) {
                            query.setParameter("segundoNombreInscrito", tfSegundoNombre);
                        }

                        if (tfSegundoApellido != null && !tfSegundoApellido.isEmpty()) {
                            query.setParameter("segundoApellidoInscrito", tfSegundoApellido);
                        }

                        if (tfSexo != null && !tfSexo.getCodSexo().toString().trim().isEmpty()) {
                            query.setParameter("sexo", tfSexo.getCodSexo().toString());
                        }

                        if (tfFecNacimiento != null) {
                            query.setParameter("fechaNacimientoInscrito", tfFecNacimiento);
                        }
                    }

                    if (!query.getResultList().isEmpty()) {
                        sircRCNNip = (List<SircRCNNip>) query.getResultList();
                        agregarResultadoSircRCNNipAConsultaRCN(sircRCNNip, contar, false);
                    }
                } else {
                    try {
                        if (this.buscaPorSerial == true) {
                            sircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serialS, fecInscripcionS.getFechaDate(),
                                    getListaEstadosValidosWS());
                        } else {
                            sircRCNNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(tfOficina.getCodOficina(),
                                    tfPrimerNombre, tfSegundoNombre, tfPrimerApellido, tfSegundoApellido,
                                    tfFecNacimiento, tfSexo.getCodSexo().toString(), getListaEstadosValidosWS());
                        }
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                    if (sircRCNNip != null && !sircRCNNip.isEmpty()) {
                        agregarResultadoSircRCNNipAConsultaRCN(sircRCNNip, contar, false);
                        SircRCNNip respuestaWebService=(SircRCNNip) sircRCNNip.get(0);
                        String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                        String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                        String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
                        if(respuestaWebService.getEstado().equals(estadoValido) || respuestaWebService.getEstado().equals(estadoAnomaloValido)
                        || respuestaWebService.getEstado().equals(estadoReemplazadoValido) || respuestaWebService.getEstado().equals(estadoAnomaloReemplazadoValido)){
                        sircRegistro=true;
                        }else{
                            super.addMessageDetails("form:sSerial", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.estadoNoValido");
                            continuar = false;
                            return;
                        }
                    }
                }
            }
            if(sircRegistro){
                //Continuar con el proceso siguiente
                if (this.buscaPorSerial == true) {
                    this.proceso = "VL-5";
                } else {
                    this.proceso = "VL-4";
                }
            }else{
                if(sircwebRegistro){
                    super.addMessageDetails("form:sSerial", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.estadoNoII",estadoProceso);
                    continuar=false;
                    return;
                }else{
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.nohayreg");
                    continuar=false;
                    return; 
                }
            }
        } else {
            this.proceso = "VL-0";
        }
    }

    /**
     * Validar el resgistro selecionado a reemplazar
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void validarRegistro() {
        //Seleccionar los tipos de documento aplicables al proceso
        listaClaseDocPost = obtenerClaseDocImplicado("");

        if (this.edicionSerial == false || (this.edicionSerial == true && modRegistro)) {
            if (this.registroReemplazar == null) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaregreem");
                return;
            }

            claseDocPost = obtenerClaseDoc(registroReemplazar.getClaseDocIdentidadInscrito());
            numDocInscPost = registroReemplazar.getNumeroDocIdentidadInscrito();
            if (claseDocPost == null) {
                claseDocPost = new ClaseDoc(PropertyGetter.getConfigProperty("SIN_INFORMACION"));
            } else {
                if (listaClaseDocPost.indexOf(claseDocPost) == -1) {
                    claseDocPost = new ClaseDoc(PropertyGetter.getConfigProperty("OTRO"));
                }
            }
        }

        this.proceso = "VL-6";
    }

    /**
     * Validar los datos ingresados del registro a Post Grabar
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void validarRegistroPostGrabar() {

        continuar = true;
        if (serialPost.isEmpty()) {
            super.addMessageDetails("form:serialPost", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaserial");
            continuar = false;
        }

        if (fechaInscPost.getFechaDate() == null && fechaInscPost.getFechaString().isEmpty()) {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.fechainsinv");
            //onservacion
        }

        if (fechaInscPost.getFechaDate() != null) {
            if (fechaInscPost.getFechaDate().after(new Date())) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.fechainsmay");
                //onservacion
            }
        }

        if (claseDocPost == null) {
            super.addMessageDetails("form:claseDocPost", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasedoc");
            continuar = false;
        }

        if (numDocInscPost.isEmpty() && !claseDocPost.getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
            super.addMessageDetails("form:numDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdocpost");
            continuar = false;
        }

        if (especificarOficinaBean.getOficinaDeRegistro() == null) {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaoficina");
            continuar = false;
        }
        oficinaPost = especificarOficinaBean.getOficinaDeRegistro();

        if (claseDocPost != null) {
            if (!claseDocPost.getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))
                    && !claseDocPost.getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (otroDocInscPost.isEmpty()) {
                    super.addMessageDetails("form:otroDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaotrodoc");
                    continuar = false;
                }
            }
        }

        if (continuar == false) {
            return;
        }

        //validar el doucmento del inscrito
        /*Integer tipoDoc = validarNumDoc(numDocInscPost);
         if (fechaInscPost.getFechaDate() != null) {
         if (fechaInscPost.getFechaDate().compareTo(DateOperations.getFecha("2004/03/01", "yyyy/MM/dd")) > 0 && tipoDoc != 2) {
         super.addMessageDetails("form:numDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
         "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanuip");
         return;
         }
         }*/
        int contar = 0;
        if (fechaInscPost.getFechaDate() != null) {
            //Buscar el registro por el número de inscrito
            Query query;
            String consulta;
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            EntityManager em = jpaRcn.getEntityManager();

            consultaRCNPost = new ArrayList<ConsultaRCN>();

            //Consulta en RCN
            consulta = "SELECT r FROM Rcn r "
                    + " WHERE r.serial = :serial"
                    + " AND (r.fechaInscripcion = :fechaInscripcion"
                    + " OR r.fechaInscripcionINV = :fechaInscripcionINV)"
                    + " AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito";

            if (edicionSerial == true) {
                consulta += " AND r.idRCN <> " + registro.getIdRCN();
            }

            query = em.createQuery(consulta);
            query.setParameter("serial", serialPost);
            query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);
            query.setParameter("fechaInscripcion", fechaInscPost.getFechaDate());
            query.setParameter("fechaInscripcionINV", fechaInscPost.getFechaString());
            //query.setParameter("estadoProceso", Arrays.asList(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")),
            //        new Estados(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"))));

            List<Rcn> rcn;
            if (!query.getResultList().isEmpty()) {
                rcn = (List<Rcn>) query.getResultList();
                for (int i = 0; i < rcn.size(); i++) {
                    contar++;
                    String lugNac = "";
                    lugNac += rcn.get(i).getMpioNacimientoInscrito() != null ? rcn.get(i).getMpioNacimientoInscrito().getDescripcion() + "/" : "/";
                    lugNac += rcn.get(i).getDeptoNacimientoInscrito() != null ? rcn.get(i).getDeptoNacimientoInscrito().getDescripcion() + "/" : "/";
                    lugNac += rcn.get(i).getPaisNacimientoInscrito() != null ? rcn.get(i).getPaisNacimientoInscrito().getDescripcion() : "";
                    consultaRCNPost.add(new ConsultaRCN(contar,
                            rcn.get(i).getIdRCN(),
                            rcn.get(i).getSerial(),
                            rcn.get(i).getFechaInscripcion(),
                            rcn.get(i).getFechaInscripcionINV(),
                            rcn.get(i).getFechaNacimientoInscrito(),
                            rcn.get(i).getSexo() != null ? rcn.get(i).getSexo().getCodSexo().toString() : "",
                            rcn.get(i).getNumeroDocIdentidadInscrito(),
                            rcn.get(i).getClaseDocIdentidadInscrito() != null ? rcn.get(i).getClaseDocIdentidadInscrito().getClaseDoc() : "",
                            rcn.get(i).getPrimerApellidoInscrito(),
                            rcn.get(i).getSegundoApellidoInscrito(),
                            rcn.get(i).getPrimerNombreInscrito(),
                            rcn.get(i).getSegundoNombreInscrito(),
                            rcn.get(i).getParticulaInscrito(),
                            rcn.get(i).getFechaNacimientoInscrito(),
                            rcn.get(i).getTomo(),
                            rcn.get(i).getFolio(),
                            rcn.get(i).getTipoEventoRCx().getDescripcion(),
                            "SIRCW",
                            "SRCW",
                            rcn.get(i).getCodOficina().getCodOficina() + " - " + rcn.get(i).getCodOficina().getDescripcion(),
                            lugNac,
                            rcn.get(i),
                            null,
                            null));
                }
            }
            List<SircRCNNuip> sircRCNNuip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
                em = jpaSircRCNNuip.getEntityManager();

                //Consulta sobre SicrNuip
                consulta = "SELECT r FROM SircRCNNuip r WHERE r.serial = :serial"
                        + " AND r.fechaInscripcion = :fechaInscripcion";
                if (numDocInscPost != null && numDocInscPost.matches("\\d+")) {
                    consulta += " AND r.nUIPNumerico = :numeroDocIdentidadInscrito ";
                } else {
                    consulta += " AND r.nUIPAlfanumerico = :numeroDocIdentidadInscrito ";
                }

                query = em.createQuery(consulta);
                query.setParameter("serial", String.format("%010d", Long.parseLong(serialPost)));
                query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);
                query.setParameter("fechaInscripcion", fechaInscPost.getFechaDate());
                /*query.setParameter("estado", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                 */

                if (!query.getResultList().isEmpty()) {
                    sircRCNNuip = (List<SircRCNNuip>) query.getResultList();
                    contar = agregarResultadoSircRCNNuipAConsultaRCN(sircRCNNuip, contar, true);
                }
            } else {
                try {
                    sircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(serialPost, fechaInscPost.getFechaDate(), numDocInscPost);

                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
                if (sircRCNNuip != null && !sircRCNNuip.isEmpty()) {
                    contar = agregarResultadoSircRCNNuipAConsultaRCN(sircRCNNuip, contar, true);
                }

            }

            List<SircRCNNip> sircRCNNip = null;

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                em = jpaSircRCNNip.getEntityManager();

                //Consulta sobre SicrNip
                consulta = "SELECT r FROM SircRCNNip r WHERE  r.serial = :serial"
                        + " AND r.fechaInscripcion = :fechaInscripcion";
                consulta += " AND r.nip = :numeroDocIdentidadInscrito ";

                query = em.createQuery(consulta);
                query.setParameter("serial", String.format("%010d", Integer.parseInt(serialPost)));
                query.setParameter("fechaInscripcion", fechaInscPost.getFechaDate());
                query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);
                /*query.setParameter("estado", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
             PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                 */

                if (!query.getResultList().isEmpty()) {
                    sircRCNNip = (List<SircRCNNip>) query.getResultList();
                    contar = agregarResultadoSircRCNNipAConsultaRCN(sircRCNNip, contar, true);
                }
            } else {
                try {
                    sircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialyNipSircRCNNip(serialPost, fechaInscPost.getFechaDate(),
                            numDocInscPost);
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
                if (sircRCNNip != null && !sircRCNNip.isEmpty()) {
                    contar = agregarResultadoSircRCNNipAConsultaRCN(sircRCNNip, contar, true);
                }
            }
        }

        //continuar con el proceso
        if (contar > 0) {
            this.proceso = "VL-7";
        } else {
            bucarRegistroPostGrabar();
        }
    }

    /**
     * Método para identificar si ya existe un dato del registro a Post Grabar
     *
     * Se modifica metodo para que no vea como doble inscripcion el registro que
     * ya fue encontrado 13/12/2016 Leidy Rico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void bucarRegistroPostGrabar() {
        //Buscar el registro por el número de inscrito
        Query query;
        String consulta;
        existeDoble = false;
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();
        int contador = 0;

        //Consulta en RCN
        consulta = "SELECT r FROM Rcn r "
                + " WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito";

        if (edicionSerial == true) {
            consulta += " AND r.idRCN <> " + registro.getIdRCN();
        }

        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            if (registroReemplazar.getFuente().equals("SIRCW")) {
                consulta += " AND r.idRCN <> " + registroReemplazar.getRcn().getIdRCN();
            }
        }

        if (this.edicionSerial == true) {
            consulta += " AND r.idRCN <> " + registro.getIdRCN();
        }

        query = em.createQuery(consulta);
        query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);

        if (!query.getResultList().isEmpty()) {
            existeDoble = true;
            contador = contador + query.getResultList().size();
        }

        //Consulta sobre SicrNuip
        boolean huboResultados = false;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            
            SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
            em = jpaSircRCNNuip.getEntityManager();
            
            consulta = "SELECT r FROM SircRCNNuip r WHERE";
            if (numDocInscPost.matches("\\d+")) {
                consulta += "  r.nUIPNumerico = :numeroDocIdentidadInscrito ";
            } else {
                consulta += "  r.nUIPAlfanumerico = :numeroDocIdentidadInscrito ";
            }

            query = em.createQuery(consulta);
            query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);

            if (!query.getResultList().isEmpty()) {
                huboResultados = query.getResultList().size() > 1;
            }
        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocInscPost);
                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    huboResultados = true;
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            if (registroReemplazar.getFuente().equals("sircRCNNuip")) {
                if (huboResultados) {
                    existeDoble = true;
                    contador = contador + query.getResultList().size();
                }
            } else {
                existeDoble = true;
                contador = contador + query.getResultList().size();
            }
        }

        huboResultados = false;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            em = jpaSircRCNNip.getEntityManager();

            //Consulta sobre SicrNip
            consulta = "SELECT r FROM SircRCNNip r WHERE ";
            consulta += "  r.nip = :numeroDocIdentidadInscrito ";

            query = em.createQuery(consulta);
            query.setParameter("numeroDocIdentidadInscrito", numDocInscPost);

            if (!query.getResultList().isEmpty()) {
                huboResultados = true;
            }
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocInscPost);
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    huboResultados = true;
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            if (registroReemplazar.getFuente().equals("sircRCNNip")) {
                if (huboResultados) {
                    existeDoble = true;
                    contador = contador + query.getResultList().size();
                }
            } else {
                existeDoble = true;
                contador = contador + query.getResultList().size();
            }
        }

        if (existeDoble == true && contador > 1) {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.doble");
        }

        //Continuar con el proceso
        presentarDocAntecendente();
    }

    /**
     * Presentar documento antecedente y motivos de reemplazo
     */
    public void presentarDocAntecendente() {
        Query query;
        String consulta;

        //Seleccionar los tipos de documento aplicables al proceso
        JpaGenericController<TipoAntecedenteRCx> jpaTipoAntecedenteRCx = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);
        EntityManager em = jpaTipoAntecedenteRCx.getEntityManager();

        consulta = "SELECT t "
                + " FROM TipoAntecedenteRCx t"
                + " WHERE t.tipoRC = :tipoRC"
                + " AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx"
                + " AND t.aplica = TRUE"
                + " ORDER BY t.tipoDocumentoAntecedente.descripcion ASC";

        query = em.createQuery(consulta);
        query.setParameter("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
        query.setParameter("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));

        if (!query.getResultList().isEmpty()) {
            listaTipoAntecedente = (List<TipoAntecedenteRCx>) query.getResultList();
        } else {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.noantecedente");
            return;
        }

        //Continuar con el proceso
        this.proceso = "VL-8";

    }

    /**
     * Método para presentar las notas asociadas a un documento antecedente
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void cambiarDocAntecedente() {
        Query query;
        String consulta;

        JpaGenericController<TipoAntecedenteNotaRCx> jpaTipoAntecedenteNotaRCx = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);
        EntityManager em = jpaTipoAntecedenteNotaRCx.getEntityManager();

        consulta = "SELECT t "
                + " FROM TipoAntecedenteNotaRCx t"
                + " WHERE t.tipoRC = :tipoRC"
                + " AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx"
                + " AND t.tipoDocAntecedente.codTipoDocAntecedente = :codTipoDocAntecedente"
                + " AND t.aplica = TRUE "
                + " ORDER BY t.tipoDocAntecedente.codTipoDocAntecedente, t.codNota.descripcionNota ASC";

        query = em.createQuery(consulta);
        query.setParameter("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
        query.setParameter("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
        query.setParameter("codTipoDocAntecedente", tipoAntecedente);

        if (!query.getResultList().isEmpty()) {
            listaTipoAntecedenteNota = (List<TipoAntecedenteNotaRCx>) query.getResultList();
        } else {
            super.addMessageDetails("form:tipoAntecedente", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.nonotas");
        }
    }

    /**
     * Presentar información del registro a Reemplazar
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se reemplaza el "query" que halla la lista de partículas por uno que ordena los registros por su "ID" </li>
     * </ul>
     * <p>Luis Ocampo - 08-11-2022.</p>
     * 
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void presentarRegistro() {
        Query query;
        String consulta;
        if (this.tipoAntecedente.isEmpty()) {
            super.addMessageDetails("form:tipoAntecedente", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltatipoant");
            return;
        }

        if (this.seleccionTipoAntecedenteNota.isEmpty()) {
            super.addMessageDetails("form:tipoAntecedenteNota", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltamotreem");
            return;
        }

        JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
        JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);

        //hallar lista de particulas
        JpaGenericController<Particula> jpaParticula = new JpaGenericController<Particula>(Particula.class);
        listaParticula = jpaParticula.findQuery("Particula.findAllOrderById", null);

        //hallar lista de tipos de filiación
        JpaGenericController<TipoFiliacion> jpaTipoFiliacion = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);
        listaTipoFiliacion = jpaTipoFiliacion.findQuery("TipoFiliacion.findAll", null);

        //hallar lista de Pais
        JpaGenericController<Pais> jpaPais = new JpaGenericController<Pais>(Pais.class);
        listaPais = jpaPais.findQuery("Pais.findAll", null);

        //hallar un municipio de la oficina
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                this.oficinaPost.getPais(),
                this.oficinaPost.getDepto(),
                this.oficinaPost.getMpio());
        oficinaPost.setMpioDescripcion(m != null ? m.getDescripcion() : "");

        //Seleccionar los tipos de documento aplicables al proceso
        JpaGenericController<GrupoSang> jpaGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
        EntityManager em = jpaGrupoSang.getEntityManager();

        consulta = "SELECT DISTINCT g.grupoSangPK.grupoSang FROM GrupoSang g ORDER BY g.grupoSangPK.grupoSang ASC";
        query = em.createQuery(consulta);
        if (!query.getResultList().isEmpty()) {
            listaGrupoSang = (List<String>) query.getResultList();
        }

        consulta = "SELECT DISTINCT g.grupoSangPK.factorRh FROM GrupoSang g ORDER BY g.grupoSangPK.factorRh ASC";
        query = em.createQuery(consulta);
        if (!query.getResultList().isEmpty()) {
            listaFactorRh = (List<String>) query.getResultList();
        }

        for (int i = 0; i < listaFactorRh.size(); i++) {
            if (listaFactorRh.get(i).isEmpty()) {
                listaFactorRh.set(i, " ");
            }
        }

        //Hallar listas de clase de documento
        listaClaseDocPadre = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE"));
        listaClaseDocMadre = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_LA_MADRE"));
        listaClaseDocDenunciante = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE"));
        listaClaseDocTestigo1 = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO"));
        listaClaseDocTestigo2 = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO2"));

        //hallar lista de declarantes juridicos
        JpaGenericController<TipoDeclaranteJuridicoRCx> jpaTipoDeclaranteJuridicoRCx = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
        List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCx = jpaTipoDeclaranteJuridicoRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                new String[]{"tipoRC", "tipoEventoRCx"},
                PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
        listaTipoDeclaranteJuridico = new ArrayList<TipoDeclaranteJuridico>();
        for (int i = 0; i < tipoDeclaranteJuridicoRCx.size(); i++) {
            listaTipoDeclaranteJuridico.add(tipoDeclaranteJuridicoRCx.get(i).getTipoDeclaranteJuridico());
        }

        //generar la información inicial del nuevo registro
        //Verificar si es una edicion de serial
        if (edicionSerial == true && !modRegistro) {
            codGrupoSang = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getGrupoSang() : "";
            factorRh = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getFactorRh() : "";
            fechaNacimientoInscrito = new FechaInvalidaDataModel();
            fechaNacimientoInscrito.setFechaDate(registro.getFechaNacimientoInscrito());
            fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(registro.getFechaNacimientoInscrito(), "dd/MM/yyyy"));
        } else {
            registro = new Rcn();
            fechaNacimientoInscrito = new FechaInvalidaDataModel();
            if (edicionSerial == true) {
                registro.setIdRCN(idRcn);
            }
            if (registroReemplazar.getFuente().equals("SIRCW")) {
                registro = registroReemplazar.getRcn().clone();
                codGrupoSang = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getGrupoSang() : "";
                factorRh = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getFactorRh() : "";
                fechaNacimientoInscrito.setFechaDate(registro.getFechaNacimientoInscrito());
                fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(registro.getFechaNacimientoInscrito(), "dd/MM/yyyy"));
            }

            if (registroReemplazar.getFuente().equals("SIRC - vrcn")) {
                SircRCNNuip sircRCNNuip = registroReemplazar.getSircRCNNuip();

                registro.setPrimerApellidoInscrito(sircRCNNuip.getApellido1());
                registro.setSegundoApellidoInscrito(sircRCNNuip.getApellido2());
                registro.setPrimerNombreInscrito(sircRCNNuip.getNombre1());
                registro.setSegundoNombreInscrito(sircRCNNuip.getNombre2());
                registro.setClaseDocIdentidadInscrito(claseDocPost);
                registro.setNumeroDocIdentidadInscrito(numDocInscPost);

                //asignar los datos al nuevo registro
                fechaNacimientoInscrito.setFechaDate(sircRCNNuip.getFechaNacimiento());
                fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "dd/MM/yyyy"));
                registro.setNumeroDocIdentidadInscrito(sircRCNNuip.getNUIPNumerico());
                registro.setClaseDocIdentidadInscrito(obtenerClaseDoc(sircRCNNuip.getClaseDoc()));
                if (sircRCNNuip.getSexo() != null && !sircRCNNuip.getSexo().isEmpty()) {
                    registro.setSexo(obtenerSexo(sircRCNNuip.getSexo()));
                }
                if (sircRCNNuip.getGrupoSang() != null) {
                    registro.setGrupoSang(obtenerGrupoSang(sircRCNNuip.getGrupoSang()));
                }
                if (sircRCNNuip.getTipoFiliacion() != null) {
                    registro.setTipoFiliacion(obtenerTipoFiliacion(sircRCNNuip.getTipoFiliacion()));
                }
                if (sircRCNNuip.getPrimeraNacionalidadInscrito() != null) {
                    registro.setPrimeraNacionalidadInscrito(obtenerPais(sircRCNNuip.getPrimeraNacionalidadInscrito()));
                }
                if (sircRCNNuip.getSegundaNacionalidadInscrito() != null) {
                    registro.setSegundaNacionalidadInscrito(obtenerPais(sircRCNNuip.getSegundaNacionalidadInscrito()));
                }
                if (sircRCNNuip.getPaisNacimiento() != null) {
                    registro.setPaisNacimientoInscrito(obtenerPais(sircRCNNuip.getPaisNacimiento()));
                }
                if (sircRCNNuip.getDeptoNacimiento() != null) {
                    registro.setDeptoNacimientoInscrito(obtenerDepartamento(sircRCNNuip.getDeptoNacimiento()));
                }
                if (registro.getPaisNacimientoInscrito() != null && registro.getDeptoNacimientoInscrito() != null) {
                    if (sircRCNNuip.getMpioNacimiento() != null) {
                        if (registro.getPaisNacimientoInscrito().getTieneDpto() == true) {
                            registro.setMpioNacimientoInscrito(obtenerMunicipioDepto(sircRCNNuip.getDeptoNacimiento(), sircRCNNuip.getMpioNacimiento()));
                        } else {
                            registro.setMpioNacimientoInscrito(obtenerMunicipio(sircRCNNuip.getMpioNacimiento()));
                        }
                    }
                }
                registro.setNombreFuncionarioAutoriza(sircRCNNuip.getNombreFuncionarioAutoriza());
                registro.setClaseDocIdentidadMadre(obtenerClaseDoc(sircRCNNuip.getClaseDocMadre()));
                registro.setNumDocIdentidadMadre(sircRCNNuip.getNumDocMadre());
                registro.setPrimerApellidoMadre(sircRCNNuip.getPrimerApellidoMadre());
                registro.setSegundoApellidoMadre(sircRCNNuip.getSegundoApellidoMadre());
                registro.setPrimerNombreMadre(sircRCNNuip.getPrimerNombreMadre());
                registro.setSegundoNombreMadre(sircRCNNuip.getSegundoNombreMadre());
                if (sircRCNNuip.getPrimeraNacionalidadMadre() != null) {
                    registro.setPrimeraNacionalidadMadre(obtenerPais(sircRCNNuip.getPrimeraNacionalidadMadre()));
                }
                if (sircRCNNuip.getSegundaNacionalidadMadre() != null) {
                    registro.setSegundaNacionalidadMadre(obtenerPais(sircRCNNuip.getSegundaNacionalidadMadre()));
                }
                registro.setClaseDocIdentidadPadre(obtenerClaseDoc(sircRCNNuip.getClaseDocPadre()));
                registro.setNumeroDocIdentidadPadre(sircRCNNuip.getNumDocPadre());
                registro.setPrimerApellidoPadre(sircRCNNuip.getPrimerApellidoPadre());
                registro.setSegundoApellidoPadre(sircRCNNuip.getSegundoApellidoPadre());
                registro.setPrimerNombrePadre(sircRCNNuip.getPrimerNombrePadre());
                registro.setSegundoNombrePadre(sircRCNNuip.getSegundoNombrePadre());
                if (sircRCNNuip.getPrimeraNacionalidadPadre() != null) {
                    registro.setPrimeraNacionalidadPadre(obtenerPais(sircRCNNuip.getPrimeraNacionalidadPadre()));
                }
                if (sircRCNNuip.getSegundaNacionalidadPadre() != null) {
                    registro.setSegundaNacionalidadPadre(obtenerPais(sircRCNNuip.getSegundaNacionalidadPadre()));
                }
                if (sircRCNNuip.getTipoDeclarante() != null && !sircRCNNuip.getTipoDeclarante().isEmpty()) {
                    registro.setTipoDeclarante(sircRCNNuip.getTipoDeclarante().charAt(0));
                }
                registro.setTipoDeclaranteJuridico(obtenerTipoDeclaranteJuridico(sircRCNNuip.getTipoDeclaranteJuridico()));
                registro.setClaseDocIdentidadDeclarante(obtenerClaseDoc(sircRCNNuip.getClaseDocDeclarante()));
                registro.setNumDocIdentidadDeclarante(sircRCNNuip.getNumDocDeclarante());
                registro.setPrimerApellidoDeclarante(sircRCNNuip.getPrimerApellidoDeclarante());
                registro.setSegundoApellidoDeclarante(sircRCNNuip.getSegundoApellidoDeclarante());
                registro.setPrimerNombreDeclarante(sircRCNNuip.getPrimerNombreDeclarante());
                registro.setSegundoNombreDeclarante(sircRCNNuip.getSegundoNombreDeclarante());

            }

            if (registroReemplazar.getFuente().equals("SIRC - vniprcn")) {
                SircRCNNip sircRCNNip = registroReemplazar.getSircRCNNip();

                registro.setPrimerApellidoInscrito(sircRCNNip.getApellido1());
                registro.setSegundoApellidoInscrito(sircRCNNip.getApellido2());
                registro.setPrimerNombreInscrito(sircRCNNip.getNombre1());
                registro.setSegundoNombreInscrito(sircRCNNip.getNombre2());
                registro.setClaseDocIdentidadInscrito(claseDocPost);
                registro.setNumeroDocIdentidadInscrito(numDocInscPost);

                //asignar los datos al nuevo registro
                fechaNacimientoInscrito.setFechaDate(sircRCNNip.getFechaNacimiento());
                fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "dd/MM/yyyy"));
                registro.setNumeroDocIdentidadInscrito(sircRCNNip.getNip());
                registro.setClaseDocIdentidadInscrito(obtenerClaseDoc(sircRCNNip.getClaseDoc()));
                if (sircRCNNip.getSexo() != null && !sircRCNNip.getSexo().isEmpty()) {
                    registro.setSexo(obtenerSexo(sircRCNNip.getSexo()));
                }
                if (sircRCNNip.getGrupoSang() != null) {
                    registro.setGrupoSang(obtenerGrupoSang(sircRCNNip.getGrupoSang()));
                }
                if (sircRCNNip.getTipoFiliacion() != null) {
                    registro.setTipoFiliacion(obtenerTipoFiliacion(sircRCNNip.getTipoFiliacion()));
                }
                if (sircRCNNip.getPrimeraNacionalidadInscrito() != null) {
                    registro.setPrimeraNacionalidadInscrito(obtenerPais(sircRCNNip.getPrimeraNacionalidadInscrito()));
                }
                if (sircRCNNip.getSegundaNacionalidadInscrito() != null) {
                    registro.setSegundaNacionalidadInscrito(obtenerPais(sircRCNNip.getSegundaNacionalidadInscrito()));
                }
                if (sircRCNNip.getPaisNacimiento() != null) {
                    registro.setPaisNacimientoInscrito(obtenerPais(sircRCNNip.getPaisNacimiento()));
                }
                if (sircRCNNip.getDeptoNacimiento() != null) {
                    registro.setDeptoNacimientoInscrito(obtenerDepartamento(sircRCNNip.getDeptoNacimiento()));
                }
                if (registro.getPaisNacimientoInscrito() != null && registro.getDeptoNacimientoInscrito() != null) {
                    if (sircRCNNip.getMpioNacimiento() != null) {
                        if (registro.getPaisNacimientoInscrito().getTieneDpto() == true) {
                            registro.setMpioNacimientoInscrito(obtenerMunicipioDepto(sircRCNNip.getDeptoNacimiento(), sircRCNNip.getMpioNacimiento()));
                        } else {
                            registro.setMpioNacimientoInscrito(obtenerMunicipio(sircRCNNip.getMpioNacimiento()));
                        }
                    }
                }
                registro.setNombreFuncionarioAutoriza(sircRCNNip.getNombreFuncionarioAutoriza());
                registro.setClaseDocIdentidadMadre(obtenerClaseDoc(sircRCNNip.getClaseDocMadre()));
                registro.setNumDocIdentidadMadre(sircRCNNip.getNumDocMadre());
                registro.setPrimerApellidoMadre(sircRCNNip.getPrimerApellidoMadre());
                registro.setSegundoApellidoMadre(sircRCNNip.getSegundoApellidoMadre());
                registro.setPrimerNombreMadre(sircRCNNip.getPrimerNombreMadre());
                registro.setSegundoNombreMadre(sircRCNNip.getSegundoNombreMadre());
                if (sircRCNNip.getPrimeraNacionalidadMadre() != null) {
                    registro.setPrimeraNacionalidadMadre(obtenerPais(sircRCNNip.getPrimeraNacionalidadMadre()));
                }
                if (sircRCNNip.getSegundaNacionalidadMadre() != null) {
                    registro.setSegundaNacionalidadMadre(obtenerPais(sircRCNNip.getSegundaNacionalidadMadre()));
                }
                registro.setClaseDocIdentidadPadre(obtenerClaseDoc(sircRCNNip.getClaseDocPadre()));
                registro.setNumeroDocIdentidadPadre(sircRCNNip.getNumDocPadre());
                registro.setPrimerApellidoPadre(sircRCNNip.getPrimerApellidoPadre());
                registro.setSegundoApellidoPadre(sircRCNNip.getSegundoApellidoPadre());
                registro.setPrimerNombrePadre(sircRCNNip.getPrimerNombrePadre());
                registro.setSegundoNombrePadre(sircRCNNip.getSegundoNombrePadre());
                if (sircRCNNip.getPrimeraNacionalidadPadre() != null) {
                    registro.setPrimeraNacionalidadPadre(obtenerPais(sircRCNNip.getPrimeraNacionalidadPadre()));
                }
                if (sircRCNNip.getSegundaNacionalidadPadre() != null) {
                    registro.setSegundaNacionalidadPadre(obtenerPais(sircRCNNip.getSegundaNacionalidadPadre()));
                }
                if (sircRCNNip.getTipoDeclarante() != null && !sircRCNNip.getTipoDeclarante().isEmpty() ) {
                    registro.setTipoDeclarante(sircRCNNip.getTipoDeclarante().charAt(0));
                }
                registro.setTipoDeclaranteJuridico(obtenerTipoDeclaranteJuridico(sircRCNNip.getTipoDeclaranteJuridico()));
                registro.setClaseDocIdentidadDeclarante(obtenerClaseDoc(sircRCNNip.getClaseDocDeclarante()));
                registro.setNumDocIdentidadDeclarante(sircRCNNip.getNumDocDeclarante());
                registro.setPrimerApellidoDeclarante(sircRCNNip.getPrimerApellidoDeclarante());
                registro.setSegundoApellidoDeclarante(sircRCNNip.getSegundoApellidoDeclarante());
                registro.setPrimerNombreDeclarante(sircRCNNip.getPrimerNombreDeclarante());
                registro.setSegundoNombreDeclarante(sircRCNNip.getSegundoNombreDeclarante());
            }

        }

        //validar los datos iniciales de implicados
        rcnTemp = new Rcn();
        rcnTemp = registro.clone();
        //actualizar datos de implicados para validar inconsistencias
        actualizarDatosInscrito();
        actualizarDatosMadre();
        actualizarDatosPadre();
        if (registro.getTipoDeclarante() != null) {
            if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                actualizarDatosDeclarante();
            }
        }
        //actualizarDatosTestigo1();
        //actualizarDatosTestigo2();
        registro = rcnTemp;

        //validar tipo de filiacion
        if (registro.getTipoFiliacion() != null) {
            cambiarTipoFiliacion();
        }

        //Obtener nota actuales
        listaNotasActual = new ArrayList<Notas>();
        if (registro.getNotas() != null && !registro.getNotas().isEmpty()) {
            listaNotasActual = NotaParser.stringToNotas(registro.getNotas());
        }

        seleccionNotas = new ArrayList<Notas>();
        for (int i = 0; i < this.seleccionTipoAntecedenteNota.size(); i++) {
            seleccionNotas.add(seleccionTipoAntecedenteNota.get(i).getCodNota());
        }

        listaNotas = new ArrayList<Notas>();
        for (int i = 0; i < this.listaTipoAntecedenteNota.size(); i++) {
            listaNotas.add(listaTipoAntecedenteNota.get(i).getCodNota());
            listaNotas.get(i).setEditable(true);
            for (int j = 0; j < this.seleccionTipoAntecedenteNota.size(); j++) {
                if (seleccionTipoAntecedenteNota.get(j).getCodNota().getCodNota().toString().equals(listaNotas.get(i).getCodNota().toString())) {
                    listaNotas.get(i).setEditable(false);
                    break;
                }
            }
        }

        if (this.edicionSerial) {
            for (int i = 0; i < listaNotasActual.size(); i++) {
                for (int j = 0; j < listaNotas.size(); j++) {
                    if (listaNotasActual.get(i).getCodNota().toString().equals(listaNotas.get(j).getCodNota().toString()) && listaNotas.get(j).getDescripcionUsuario() == null) {
                        if (!listaNotasActual.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))
                                && !(listaNotasActual.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"))
                                && listaNotasActual.get(i).getDescripcionUsuario().contains(" - " + this.descripcionAntecedente))
                                && !(listaNotasActual.get(i).getCodNota().toString().equals(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"))
                                && listaNotasActual.get(i).getDescripcionUsuario().contains(" - " + this.descripcionDeclarante))) {
                            listaNotas.get(j).setDescripcionUsuario(listaNotasActual.get(i).getDescripcionUsuario());
                            listaNotas.get(j).setTieneFirma(listaNotasActual.get(i).getTieneFirma());
                        }
                    }
                }
            }
        }

        //Limpiar información de testigos
        registro.setClaseDocIdentidadTestigo1(null);
        registro.setPrimerApellidoTestigo1(null);
        registro.setParticulaTestigo1(null);
        registro.setSegundoApellidoTestigo1(null);
        registro.setPrimerNombreTestigo1(null);
        registro.setSegundoNombreTestigo1(null);
        registro.setClaseDocIdentidadTestigo2(null);
        registro.setPrimerApellidoTestigo2(null);
        registro.setParticulaTestigo2(null);
        registro.setSegundoApellidoTestigo2(null);
        registro.setPrimerNombreTestigo2(null);
        registro.setSegundoNombreTestigo2(null);

        codGrupoSang = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getGrupoSang() : "";
        factorRh = registro.getGrupoSang() != null ? registro.getGrupoSang().getGrupoSangPK().getFactorRh() : "";

        if (registro.getGrupoSang() != null) {
            if (registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NA"))
                    || registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NI"))) {
                this.factorRh = " ";
            }
        }
        registro.setClaseDocIdentidadInscrito(claseDocPost);
        registro.setNumeroDocIdentidadInscrito(numDocInscPost);
        /*
         if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
         registro.setPrimerApellidoInscrito(registroReemplazar.getPrimerApellidoInscrito());
         registro.setSegundoApellidoInscrito(registroReemplazar.getSegundoApellidoInscrito());
         registro.setPrimerNombreInscrito(registroReemplazar.getPrimerNombreInscrito());
         registro.setSegundoNombreInscrito(registroReemplazar.getSegundoNombreInscrito());
         }

         if (!edicionSerial) {
         //Actualizar la información de los implicados con cedula
         registro.setClaseDocIdentidadInscrito(claseDocPost);
         registro.setNumeroDocIdentidadInscrito(numDocInscPost);
         if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
         Ani ani = buscarDocumentoAni(registro.getNumeroDocIdentidadInscrito(), true);
         if (ani != null) {
         registro.setPrimerApellidoInscrito(ani.getANIApellido1());
         registro.setSegundoApellidoInscrito(ani.getANIApellido2());
         registro.setPrimerNombreInscrito(ani.getANINombre1());
         registro.setSegundoNombreInscrito(ani.getANINombre2());
         if (ani.getPais() != null) {
         registro.setPaisNacimientoInscrito(buscarPaisAni(Integer.valueOf(ani.getPais().toString())));
         registro.setPrimeraNacionalidadInscrito(registro.getPaisNacimientoInscrito());
         }
         if (ani.getDepto() != null) {
         registro.setDeptoNacimientoInscrito(obtenerDepartamento(ani.getDepto()));
         }
         if (ani.getMpio() != null && ani.getDepto() != null && ani.getPais() != null) {
         registro.setMpioNacimientoInscrito(buscarMpioAni(buscarCodPaisAni(Integer.valueOf(ani.getPais().toString())), Integer.valueOf(ani.getMpio().toString()), Short.valueOf(ani.getDepto().toString())));
         }
         if (ani.getANISexo() != null) {
         registro.setSexo(obtenerSexo(ani.getANISexo()));
         }
         if (ani.getPARId() != null) {
         registro.setParticulaInscrito(ani.getPARId().toString());
         }
         codGrupoSang = ani.getGrupoSang() != null ? ani.getGrupoSang() : "";
         factorRh = ani.getFactorRh() != null ? ani.getFactorRh() : "";
         if (ani.getANIFchNacimiento() != null) {
         fechaNacimientoInscrito.setFechaDate(ani.getANIFchNacimiento());
         fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(ani.getANIFchNacimiento(), "dd/MM/yyyy"));
         } else {
         fechaNacimientoInscrito.setFechaDate(null);
         fechaNacimientoInscrito.setFechaString("");
         }

         } else {
         registro.setPrimerApellidoInscrito(null);
         registro.setSegundoApellidoInscrito(null);
         registro.setPrimerNombreInscrito(null);
         registro.setSegundoNombreInscrito(null);
         registro.setPaisNacimientoInscrito(null);
         registro.setPrimeraNacionalidadInscrito(null);
         registro.setSexo(null);
         registro.setParticulaInscrito(null);
         codGrupoSang = "";
         factorRh = "";
         fechaNacimientoInscrito.setFechaDate(null);
         fechaNacimientoInscrito.setFechaString("");
         }
         }

         actualizarDatosMadre();
         actualizarDatosPadre();
         actualizarDatosDeclarante();
         }
        
         */
        if (registro.getPaisNacimientoInscrito() != null) {
            actualizarListaDepartamentos(registro.getPaisNacimientoInscrito());
            if (registro.getDeptoNacimientoInscrito() != null) {
                actualizaListaMunicipios(registro.getPaisNacimientoInscrito(), registro.getDeptoNacimientoInscrito());
                if (registro.getMpioNacimientoInscrito() != null) {
                    actualizaListaCorregimientos(registro.getDeptoNacimientoInscrito(), registro.getMpioNacimientoInscrito());
                }
            }
        }
        if (!edicionSerial) {
            registro.setNombreFuncionarioAutoriza("");
        }
        registro.setCodOficina(oficinaPost);
        registro.setSerial(serialPost);

        //continuar con el proceso
        this.proceso = "VL-9";

    }

    /**
     * Validar los datos ingresados en el formulario
     *
     * @param retornar Dtermina si el proceso continua a la grabación o si es
     * solo validación
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     *
     * Modificado: El campo de funcionario ante quien se hace el reconocimiento
     * no sea un campo obligatorio Leonardo Herrera Rojas - 18-10-2017
     */
    public void validarDatos(boolean retornar) {

        continuar = true;
        if (registro.getPrimerApellidoInscrito().isEmpty()) {
            super.addMessageDetails("form:tabs:primerApellidoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapeins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getPrimerNombreInscrito().isEmpty()) {
            super.addMessageDetails("form:tabs:primerNombreInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinomins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getSexo() == null) {
            super.addMessageDetails("form:tabs:sexo", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltasexoins");
            continuar = false;
            pestanaActual = 0;
        }

        if (fechaNacimientoInscrito.getFechaDate() == null && fechaNacimientoInscrito.getFechaString().isEmpty()) {
            super.addMessageDetails("form:tabs:fechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltafechanac");
            continuar = false;
            pestanaActual = 0;
        }

        if (codGrupoSang.isEmpty()) {
            super.addMessageDetails("form:tabs:codGrupoSang", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltagruposang");
            continuar = false;
            pestanaActual = 0;
        }

        if (factorRh == null) {
            super.addMessageDetails("form:tabs:factorRh", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltafactorrh");
            continuar = false;
            pestanaActual = 0;
        }

        GrupoSangPK gsPK = new GrupoSangPK();
        if (!codGrupoSang.isEmpty() && factorRh != null) {
            gsPK.setGrupoSang(codGrupoSang);
            gsPK.setFactorRh(factorRh);
            JpaGenericController<GrupoSang> jpaGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
            GrupoSang grupoSang = jpaGrupoSang.find("GrupoSang.findByGrupoSangPK", new String[]{"grupoSangPK"}, gsPK);

            if (grupoSang == null) {
                super.addMessageDetails("form:tabs:codGrupoSang", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.gruposanginv");
                continuar = false;
                pestanaActual = 0;
            }
        }

        if (registro.getTipoFiliacion() == null) {
            super.addMessageDetails("form:tabs:tipoFiliacion", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltatipofil");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getPrimeraNacionalidadInscrito() == null) {
            super.addMessageDetails("form:tabs:primeraNacionalidadInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinacins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getDeptoNacimientoInscrito() == null) {
            super.addMessageDetails("form:tabs:paisNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapaisins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getPaisNacimientoInscrito() == null) {
            super.addMessageDetails("form:tabs:deptoNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltadeptoins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getMpioNacimientoInscrito() == null) {
            super.addMessageDetails("form:tabs:mpioNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltampioins");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getReconocimientoPaterno() == null || registro.getReconocimientoPaterno().toString().trim().isEmpty()) {
            registro.setReconocimientoPaterno(null);
            registro.setFuncionarioReconocimiento(null);
        } else {

            if (!registro.getReconocimientoPaterno().toString().trim().equals("1")) {
                registro.setFuncionarioReconocimiento(null);
            }

            /*if (registro.getReconocimientoPaterno().toString().trim().equals("1")) {
                if (registro.getFuncionarioReconocimiento() == null || registro.getFuncionarioReconocimiento().isEmpty()) {
                    super.addMessageDetails("form:tabs:funcionarioReconocimiento", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltafunrec");
                    continuar = false;
                    pestanaActual = 0;
                }
            }*/
        }

        if (registro.getNombreFuncionarioAutoriza().isEmpty()) {
            super.addMessageDetails("form:tabs:nombreFuncionarioAutoriza", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltafunaut");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getClaseDocIdentidadMadre() == null) {
            super.addMessageDetails("form:tabs:claseDocIdentidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasdocmad");
            continuar = false;
            pestanaActual = 1;
        } else {

            if (!registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (registro.getNumDocIdentidadMadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:numDocIdentidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdocmad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimerApellidoMadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerApellidoMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapemad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimerNombreMadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerNombreMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinommad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimeraNacionalidadMadre() == null) {
                    super.addMessageDetails("form:tabs:primeraNacionalidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinacmad");
                    continuar = false;
                    pestanaActual = 1;
                }
            }
        }

        if (registro.getClaseDocIdentidadPadre() == null) {
            super.addMessageDetails("form:tabs:claseDocIdentidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasdocpad");
            continuar = false;
            pestanaActual = 1;
        } else {

            if (!registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (registro.getNumeroDocIdentidadPadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:numeroDocIdentidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdocpad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimerApellidoPadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerApellidoPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapepad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimerNombrePadre().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerNombrePadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinompad");
                    continuar = false;
                    pestanaActual = 1;
                }

                if (registro.getPrimeraNacionalidadPadre() == null) {
                    super.addMessageDetails("form:tabs:primeraNacionalidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinacpad");
                    continuar = false;
                    pestanaActual = 1;
                }

            }
        }

        if (registro.getTipoDeclarante() == null || registro.getTipoDeclarante().toString().trim().isEmpty()) {
            super.addMessageDetails("form:tabs:tipoDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltatipodec");
            continuar = false;
            pestanaActual = 2;
        }

        if (registro.getTipoDeclarante() != null) {
            if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                if (registro.getTipoDeclaranteJuridico() == null) {
                    super.addMessageDetails("form:tabs:tipoDeclaranteJuridico", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltadecjur");
                    continuar = false;
                    pestanaActual = 2;
                }
                registro.setClaseDocIdentidadDeclarante(null);
                registro.setNumDocIdentidadDeclarante(null);
                registro.setPrimerApellidoDeclarante(null);
                registro.setSegundoApellidoDeclarante(null);
                registro.setPrimerNombreDeclarante(null);
                registro.setSegundoNombreDeclarante(null);
                registro.setParticulaDeclarante(null);
            }

            if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                if (registro.getClaseDocIdentidadDeclarante() == null) {
                    super.addMessageDetails("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasdocdec");
                    continuar = false;
                    pestanaActual = 2;
                } else {

                    if (!registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        if (registro.getNumDocIdentidadDeclarante().isEmpty()) {
                            super.addMessageDetails("form:tabs:numDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdocdec");
                            continuar = false;
                            pestanaActual = 2;
                        }
                    }

                    if (registro.getPrimerApellidoDeclarante().isEmpty()) {
                        super.addMessageDetails("form:tabs:primerApellidoDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapedec");
                        continuar = false;
                        pestanaActual = 2;
                    }

                    if (registro.getPrimerNombreDeclarante().isEmpty()) {
                        super.addMessageDetails("form:tabs:primerNombreDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinomdec");
                        continuar = false;
                        pestanaActual = 2;
                    }

                }
                registro.setTipoDeclaranteJuridico(null);
            }
        }

        if (registro.getClaseDocIdentidadTestigo1() != null) {
            if (!registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (registro.getNumDocIdentidadTestigo1().isEmpty()) {
                    super.addMessageDetails("form:tabs:numDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdoct1");
                    continuar = false;
                    pestanaActual = 3;
                }

                if (registro.getPrimerApellidoTestigo1().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerApellidoTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapet1");
                    continuar = false;
                    pestanaActual = 3;
                }

                if (registro.getPrimerNombreTestigo1().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerNombreTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinomt1");
                    continuar = false;
                    pestanaActual = 3;
                }
            }
        }

        if (registro.getClaseDocIdentidadTestigo2() != null) {
            if (!registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                if (registro.getNumDocIdentidadTestigo2().isEmpty()) {
                    super.addMessageDetails("form:tabs:numDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdoct2");
                    continuar = false;
                    pestanaActual = 3;
                }

                if (registro.getPrimerApellidoTestigo2().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerApellidoTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriapet2");
                    continuar = false;
                    pestanaActual = 3;
                }

                if (registro.getPrimerNombreTestigo2().isEmpty()) {
                    super.addMessageDetails("form:tabs:primerNombreTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaprinomt2");
                    continuar = false;
                    pestanaActual = 3;
                }
            }
        }

        if (continuar == false) {
            return;
        }

        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

        for (int i = 0; i < camposRCX.size(); i++) {
            List<ObservacionesRCN> observacion = seleccionObservacionesCampo.get(camposRCX.get(i).getNombre());
            if (observacion != null) {
                if (observacion.size() > 0) {
                    super.addMessage("form:tabs:" + camposRCX.get(i).getNombre(), AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    super.addMessage("form:" + camposRCX.get(i).getNombre(), AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            }
        }

        inicializarObservacionesSistema();

        if (existeDoble == true) {
            asignarObservacion("serial", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.doble", (Object) null));
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (fechaInscPost.getFechaDate() == null && fechaInscPost.getFechaString().isEmpty()) {
            asignarObservacion("fechaInscripcion", 43, "");
            super.addMessage("form:tabs:fechaInscripcion", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (fechaInscPost.getFechaDate() == null && !fechaInscPost.getFechaString().isEmpty()) {
            asignarObservacion("fechaInscripcion", 53, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.fecinsin", (Object) null));
        }

        if (fechaInscPost.getFechaDate() != null) {
            if (fechaInscPost.getFechaDate().compareTo(new Date()) > 0) {
                asignarObservacion("fechaInscripcion", 53, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.fecinsmayor", (Object) null));
                super.addMessage("form:tabs:fechaInscripcion", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (fechaNacimientoInscrito.getFechaDate() == null) {
            asignarObservacion("fechaNacimientoInscrito", 51, "");
            super.addMessage("form:tabs:fechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.faltafechanac", FacesMessage.SEVERITY_ERROR);
        }

        if (fechaNacimientoInscrito.getFechaDate() != null) {
            if (fechaNacimientoInscrito.getFechaDate().compareTo(new Date()) > 0) {
                asignarObservacion("fechaNacimientoInscrito", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.fechanacmayor", (Object) null));
                super.addMessage("form:tabs:fechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.fechanacmayor", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (registro.getSexo().getCodSexo().toString().equals(PropertyGetter.getConfigProperty("SEXO_VACIO"))) {
            asignarObservacion("sexo", 42, "");
            super.addMessage("form:tabs:sexo", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        registro.setGrupoSang(new GrupoSang(gsPK));
        if (registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NA"))
                || registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NI"))) {
            asignarObservacion("codGrupoSang", 65, "");
            super.addMessage("form:tabs:codGrupoSang", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                asignarObservacion("claseDocIdentidadDeclarante", 57, "");
                super.addMessage("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (fechaNacimientoInscrito.getFechaDate() != null && fechaInscPost.getFechaDate() != null) {
            if (fechaNacimientoInscrito.getFechaDate().compareTo(fechaInscPost.getFechaDate()) > 0) {
                asignarObservacion("fechaInscripcion", 52, "");
                super.addMessage("form:tabs:fechaInscripcion", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        observacionNumDoc(registro.getNumeroDocIdentidadInscrito(), "numeroDocIdentidadInscrito");

        registro.setInconsistenciaNombresInscrito(false);
        registro.setInconsistenciaNombresDenunciante(false);
        registro.setInconsistenciaNombresMadre(false);
        registro.setInconsistenciaNombresPadre(false);
        registro.setInconsistenciaNombresTestigo1(false);
        registro.setInconsistenciaNombresTestigo2(false);
        registro.setInconsistenciaSexo(false);
        registro.setInconsistenciaGrupoSang(false);
        registro.setInconsistenciaFactorRh(false);
        registro.setInconsistenciaFechaNacimiento(false);
        registro.setInconsistenciaLugarNacimiento(false);

        if (registro.getClaseDocIdentidadInscrito() != null) {
            if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                    || registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                if (original.get("encontradoInscrito").equals("1")) {
                    if (!registro.getPrimerApellidoInscrito().equals(original.get("primerApellidoInscrito"))) {
                        registro.setInconsistenciaNombresInscrito(true);
                        asignarObservacion("primerApellidoInscrito", 212, original.get("primerApellidoInscrito"));
                        super.addMessage("form:tabs:primerApellidoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoApellidoInscrito().equals(original.get("segundoApellidoInscrito"))) {
                        registro.setInconsistenciaNombresInscrito(true);
                        asignarObservacion("segundoApellidoInscrito", 212, original.get("segundoApellidoInscrito"));
                        super.addMessage("form:tabs:segundoApellidoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getPrimerNombreInscrito().equals(original.get("primerNombreInscrito"))) {
                        registro.setInconsistenciaNombresInscrito(true);
                        asignarObservacion("primerNombreInscrito", 212, original.get("primerNombreInscrito"));
                        super.addMessage("form:tabs:primerNombreInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoNombreInscrito().equals(original.get("segundoNombreInscrito"))) {
                        registro.setInconsistenciaNombresInscrito(true);
                        asignarObservacion("segundoNombreInscrito", 212, original.get("segundoNombreInscrito"));
                        super.addMessage("form:tabs:segundoNombreInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getParticulaInscrito().equals(original.get("particulaInscrito"))) {
                        registro.setInconsistenciaNombresInscrito(true);
                        asignarObservacion("particulaInscrito", 212, original.get("particulaInscrito"));
                        super.addMessage("form:tabs:particulaInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (registro.getSexo() != null) {
                        if (!registro.getSexo().getCodSexo().toString().equals(original.get("sexoInscrito"))) {
                            registro.setInconsistenciaSexo(true);
                            asignarObservacion("sexo", 212, original.get("sexoInscrito"));
                            super.addMessage("form:tabs:sexo", AbstractCtrl.MENSAJES_GLOBALES,
                                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                        }
                    }
                    if (!registro.getPrimeraNacionalidadInscrito().getDescripcion().equals(original.get("primeraNacionalidadInscrito"))) {
                        asignarObservacion("primeraNacionalidadInscrito", 212, original.get("primeraNacionalidadInscrito"));
                        super.addMessage("form:tabs:primeraNacionalidadInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getDeptoNacimientoInscrito().getDescripcion().equals(original.get("deptoNacimientoInscrito"))) {
                        registro.setInconsistenciaLugarNacimiento(true);
                        asignarObservacion("deptoNacimientoInscrito", 212, original.get("deptoNacimientoInscrito"));
                        super.addMessage("form:tabs:deptoNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getMpioNacimientoInscrito().getDescripcion().equals(original.get("mpioNacimientoInscrito"))) {
                        registro.setInconsistenciaLugarNacimiento(true);
                        asignarObservacion("mpioNacimientoInscrito", 212, original.get("mpioNacimientoInscrito"));
                        super.addMessage("form:tabs:mpioNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (fechaNacimientoInscrito.getFechaDate() != null) {
                        if (!fechaNacimientoInscrito.getFechaString().equals(original.get("fechaNacimientoInscrito"))) {
                            registro.setInconsistenciaFechaNacimiento(true);
                            asignarObservacion("fechaNacimientoInscrito", 212, original.get("fechaNacimientoInscrito"));
                            super.addMessage("form:tabs:fechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                        }
                    } else {
                        registro.setInconsistenciaFechaNacimiento(true);
                        asignarObservacion("fechaNacimientoInscrito", 212, fechaNacimientoInscrito.getFechaString());
                        super.addMessage("form:tabs:fechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }

                    if (!codGrupoSang.equals(original.get("codGrupoSang"))) {
                        registro.setInconsistenciaGrupoSang(true);
                        asignarObservacion("codGrupoSang", 212, original.get("codGrupoSang"));
                        super.addMessage("form:tabs:codGrupoSang", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!factorRh.equals(original.get("factorRh"))) {
                        registro.setInconsistenciaFactorRh(true);
                        asignarObservacion("factorRh", 212, original.get("factorRh"));
                        super.addMessage("form:tabs:factorRh", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                } else {
                    asignarObservacion("claseDocIdentidadInscrito", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            }
        }

        if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            if (original.get("encontradoMadre").equals("1")) {
                if (!registro.getPrimerApellidoMadre().equals(original.get("primerApellidoMadre"))) {
                    registro.setInconsistenciaNombresMadre(true);
                    asignarObservacion("primerApellidoMadre", 212, original.get("primerApellidoMadre"));
                    super.addMessage("form:tabs:primerApellidoMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoApellidoMadre().equals(original.get("segundoApellidoMadre"))) {
                    registro.setInconsistenciaNombresMadre(true);
                    asignarObservacion("segundoApellidoMadre", 212, original.get("segundoApellidoMadre"));
                    super.addMessage("form:tabs:segundoApellidoMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimerNombreMadre().equals(original.get("primerNombreMadre"))) {
                    registro.setInconsistenciaNombresMadre(true);
                    asignarObservacion("primerNombreMadre", 212, original.get("primerNombreMadre"));
                    super.addMessage("form:tabs:primerNombreMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoNombreMadre().equals(original.get("segundoNombreMadre"))) {
                    registro.setInconsistenciaNombresMadre(true);
                    asignarObservacion("segundoNombreMadre", 212, original.get("segundoNombreMadre"));
                    super.addMessage("form:tabs:segundoNombreMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getParticulaMadre().equals(original.get("particulaMadre"))) {
                    registro.setInconsistenciaNombresMadre(true);
                    asignarObservacion("particulaMadre", 212, original.get("particulaMadre"));
                    super.addMessage("form:tabs:particulaMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!original.get("sexoMadre").equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO"))) {
                    asignarObservacion("claseDocIdentidadMadre", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.sexoinv", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimeraNacionalidadMadre().getDescripcion().equals(original.get("primeraNacionalidadMadre"))) {
                    asignarObservacion("primeraNacionalidadMadre", 212, original.get("particulaMadre"));
                    super.addMessage("form:tabs:primeraNacionalidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            } else {
                asignarObservacion("claseDocIdentidadMadre", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                super.addMessage("form:tabs:claseDocIdentidadMadre", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            if (original.get("encontradoPadre").equals("1")) {
                if (!registro.getPrimerApellidoPadre().equals(original.get("primerApellidoPadre"))) {
                    registro.setInconsistenciaNombresPadre(true);
                    asignarObservacion("primerApellidoPadre", 212, original.get("primerApellidoPadre"));
                    super.addMessage("form:tabs:primerApellidoPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoApellidoPadre().equals(original.get("segundoApellidoPadre"))) {
                    registro.setInconsistenciaNombresPadre(true);
                    asignarObservacion("segundoApellidoPadre", 212, original.get("segundoApellidoPadre"));
                    super.addMessage("form:tabs:segundoApellidoPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimerNombrePadre().equals(original.get("primerNombrePadre"))) {
                    registro.setInconsistenciaNombresPadre(true);
                    asignarObservacion("primerNombrePadre", 212, original.get("primerNombrePadre"));
                    super.addMessage("form:tabs:primerNombrePadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoNombrePadre().equals(original.get("segundoNombrePadre"))) {
                    registro.setInconsistenciaNombresPadre(true);
                    asignarObservacion("segundoNombrePadre", 212, original.get("segundoNombrePadre"));
                    super.addMessage("form:tabs:segundoNombrePadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!original.get("sexoPadre").equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO"))) {
                    asignarObservacion("claseDocIdentidadPadre", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.sexoinv", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimeraNacionalidadPadre().getDescripcion().equals(original.get("primeraNacionalidadPadre"))) {
                    asignarObservacion("primeraNacionalidadPadre", 212, original.get("particulaPadre"));
                    super.addMessage("form:tabs:primeraNacionalidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            } else {
                asignarObservacion("claseDocIdentidadPadre", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                super.addMessage("form:tabs:claseDocIdentidadPadre", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                    || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                if (original.get("encontradoDeclarante").equals("1")) {
                    if (!registro.getPrimerApellidoDeclarante().equals(original.get("primerApellidoDeclarante"))) {
                        registro.setInconsistenciaNombresDenunciante(true);
                        asignarObservacion("primerApellidoDeclarante", 212, original.get("primerApellidoDeclarante"));
                        super.addMessage("form:tabs:primerApellidoDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoApellidoDeclarante().equals(original.get("segundoApellidoDeclarante"))) {
                        registro.setInconsistenciaNombresDenunciante(true);
                        asignarObservacion("segundoApellidoDeclarante", 212, original.get("segundoApellidoDeclarante"));
                        super.addMessage("form:tabs:segundoApellidoDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getPrimerNombreDeclarante().equals(original.get("primerNombreDeclarante"))) {
                        registro.setInconsistenciaNombresDenunciante(true);
                        asignarObservacion("primerNombreDeclarante", 212, original.get("primerNombreDeclarante"));
                        super.addMessage("form:tabs:primerNombreDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoNombreDeclarante().equals(original.get("segundoNombreDeclarante"))) {
                        registro.setInconsistenciaNombresDenunciante(true);
                        asignarObservacion("segundoNombreDeclarante", 212, original.get("segundoNombreDeclarante"));
                        super.addMessage("form:tabs:segundoNombreDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getParticulaDeclarante().equals(original.get("particulaDeclarante"))) {
                        registro.setInconsistenciaNombresDenunciante(true);
                        asignarObservacion("particulaDeclarante", 212, original.get("particulaDeclarante"));
                        super.addMessage("form:tabs:particulaDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                } else {
                    asignarObservacion("claseDocIdentidadDeclarante", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            }

            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))
                    && (!registro.getPrimerNombreDeclarante().isEmpty() || !registro.getPrimerApellidoDeclarante().isEmpty())) {
                asignarObservacion("claseDocIdentidadDeclarante", 57, "");
                super.addMessage("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (registro.getClaseDocIdentidadTestigo1() != null) {
            if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo1(), false);
                if (ani != null) {
                    registro.setNumDocIdentidadTestigo1(completarCeros(registro.getNumDocIdentidadTestigo1(), 10));
                    if (!registro.getPrimerApellidoTestigo1().equals(ani.getANIApellido1())) {
                        registro.setInconsistenciaNombresTestigo1(true);
                        asignarObservacion("primerApellidoTestigo1", 212, ani.getANIApellido1());
                        super.addMessage("form:tabs:primerApellidoTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoApellidoTestigo1().equals(ani.getANIApellido2())) {
                        registro.setInconsistenciaNombresTestigo1(true);
                        asignarObservacion("segundoApellidoTestigo1", 212, ani.getANIApellido2());
                        super.addMessage("form:tabs:segundoApellidoTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getPrimerNombreTestigo1().equals(ani.getANINombre1())) {
                        registro.setInconsistenciaNombresTestigo1(true);
                        asignarObservacion("primerNombreTestigo1", 212, ani.getANINombre1());
                        super.addMessage("form:tabs:primerNombreTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoNombreTestigo1().equals(ani.getANINombre2())) {
                        registro.setInconsistenciaNombresTestigo1(true);
                        asignarObservacion("segundoNombreTestigo1", 212, ani.getANINombre2());
                        super.addMessage("form:tabs:segundoNombreTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getParticulaTestigo1().equals(ani.getPARId().toString())) {
                        registro.setInconsistenciaNombresTestigo1(true);
                        asignarObservacion("particulaTestigo1", 212, ani.getPARId().toString());
                        super.addMessage("form:tabs:particulaTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                } else {
                    asignarObservacion("claseDocIdentidadTestigo1", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.docnoani", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            }
        }

        if (registro.getClaseDocIdentidadTestigo2() != null) {
            if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo2(), false);
                if (ani != null) {
                    registro.setNumDocIdentidadTestigo2(completarCeros(registro.getNumDocIdentidadTestigo2(), 10));
                    if (!registro.getPrimerApellidoTestigo2().equals(ani.getANIApellido1())) {
                        registro.setInconsistenciaNombresTestigo2(true);
                        asignarObservacion("primerApellidoTestigo2", 212, ani.getANIApellido1());
                        super.addMessage("form:tabs:primerApellidoTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoApellidoTestigo2().equals(ani.getANIApellido2())) {
                        registro.setInconsistenciaNombresTestigo2(true);
                        asignarObservacion("segundoApellidoTestigo2", 212, ani.getANIApellido2());
                        super.addMessage("form:tabs:segundoApellidoTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getPrimerNombreTestigo2().equals(ani.getANINombre1())) {
                        registro.setInconsistenciaNombresTestigo2(true);
                        asignarObservacion("primerNombreTestigo2", 212, ani.getANINombre1());
                        super.addMessage("form:tabs:primerNombreTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getSegundoNombreTestigo2().equals(ani.getANINombre2())) {
                        registro.setInconsistenciaNombresTestigo2(true);
                        asignarObservacion("segundoNombreTestigo2", 212, ani.getANINombre2());
                        super.addMessage("form:tabs:segundoNombreTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                    if (!registro.getParticulaTestigo2().equals(ani.getPARId().toString())) {
                        registro.setInconsistenciaNombresTestigo2(true);
                        asignarObservacion("particulaTestigo2", 212, ani.getPARId().toString());
                        super.addMessage("form:tabs:particulaTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                    }
                } else {
                    asignarObservacion("claseDocIdentidadTestigo2", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.docnoani", (Object) null));
                    super.addMessage("form:tabs:claseDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            }
        }

        for (int i = 0; i < this.seleccionNotas.size(); i++) {
            if (seleccionNotas.get(i).getTieneFirma() == false) {
                asignarObservacion("notas", 45, "");
                break;
            }

        }

        if (firmaDec == true) {
            asignarObservacion("serial", 44, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }
        if (firmaFunRec == true) {
            asignarObservacion("serial", 46, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }
        if (firmaFunReg == true) {
            asignarObservacion("serial", 47, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }
        if (firmaPadres == true) {
            asignarObservacion("serial", 48, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        registro.setSerial(serialPost);
        registro.setFechaInscripcion(null);
        registro.setFechaInscripcionINV(null);
        registro.setFechaNacimientoInscrito(null);
        registro.setFechaNacimientoInscritoINV(null);

        if (fechaInscPost.getFechaDate() == null && fechaInscPost.getFechaString().isEmpty()) {
            fechaInscPost = fechaNacimientoInscrito;
        }

        if (fechaInscPost.getFechaDate() != null) {
            registro.setFechaInscripcion(fechaInscPost.getFechaDate());
            registro.setFechaInscripcionINV(fechaInscPost.getFechaString());
        }

        if (fechaInscPost.getFechaDate() == null && !fechaInscPost.getFechaString().isEmpty()) {
            registro.setFechaInscripcionINV(fechaInscPost.getFechaString());
        }

        if (fechaNacimientoInscrito.getFechaDate() != null) {
            registro.setFechaNacimientoInscrito(fechaNacimientoInscrito.getFechaDate());
            registro.setFechaNacimientoInscritoINV(fechaNacimientoInscrito.getFechaString());
        }

        if (fechaNacimientoInscrito.getFechaDate() == null && !fechaNacimientoInscrito.getFechaString().isEmpty()) {
            registro.setFechaNacimientoInscritoINV(fechaNacimientoInscrito.getFechaString());
        }

        //Después de todo al fin guardar!!!!!
        if (retornar == false) {
            this.proceso = "VL-10";
        }

    }

    /**
     * Guardar el registro en la base de datos
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015 Modificacion : 22/01/2016
     * Sergio Andres Reyes Lopez
     */
    public void grabarRegistro() {

        registro.setClaseDocIdentidadTestigo1(new ClaseDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")));
        registro.setClaseDocIdentidadTestigo2(new ClaseDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")));
        registro.setTipoDocAntecedente(new TipoDocAntecedente(tipoAntecedente));
        registro.setTipoEventoRCx(new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")));

        Notas nota;
        if (!tipoAntecedente.equals(PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO")) && !descripcionAntecedente.isEmpty()) {
            nota = new Notas();
            nota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            nota.setDescripcionUsuario(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
            nota.setTieneFirma(true);
            seleccionNotas.add(nota);
        }

        if (registro.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descripcionDeclarante.isEmpty()) {
            nota = new Notas();
            nota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            nota.setDescripcionUsuario(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
            nota.setTieneFirma(true);
            seleccionNotas.add(nota);
        }

        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            if (registroReemplazar.getFuente().equals("SIRC - vrcn") || registroReemplazar.getFuente().equals("SIRC - vniprcn")) {
                ActualizacionesSirc actSirc = new ActualizacionesSirc();
                actSirc = buscarSerialActualizacionesSirc(registroReemplazar.getSerial(), registroReemplazar.getFechaInscripcion());
                if (actSirc != null) {
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(super.getIpClient());
                    actSirc.setUsuario(super.getUserLogin());
                    actSirc.setNota(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO"))));
                    actSirc.setDescripcionNota("Serial;" + ajustarLongitud(registro.getSerial(), 10) + ";Fecha de Inscripción;" + (registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "ddMMyyyy") : registro.getFechaInscripcionINV().replaceAll("/", "")));
                    grabarActualizacionesSirc(actSirc, false);
                } else {
                    actSirc = new ActualizacionesSirc();
                    actSirc.setCodOficina(registro.getCodOficina().getCodOficina());
                    actSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                    actSirc.setSerial(registroReemplazar.getSerial());
                    actSirc.setFechaInscripcion(registroReemplazar.getFechaInscripcion());
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(super.getIpClient());
                    actSirc.setUsuario(super.getUserLogin());
                    actSirc.setNota(new Notas(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO"))));
                    actSirc.setDescripcionNota("Serial;" + ajustarLongitud(registro.getSerial(), 10) + ";Fecha de Inscripción;" + (registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "ddMMyyyy") : registro.getFechaInscripcionINV().replaceAll("/", "")));
                    grabarActualizacionesSirc(actSirc, true);
                }

            } else {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
                String[] params = {"idRCN"};
                Rcn rcnActual = jpaRcn.find("Rcn.findByIdRCN", params, registroReemplazar.getRcn().getIdRCN());
                List<Notas> notas = NotaParser.stringToNotas(rcnActual.getNotas());
                if (notas == null) {
                    notas = new ArrayList<Notas>();
                }
                nota = new Notas();
                nota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO")));
                nota.setDescripcionUsuario("Serial;" + ajustarLongitud(registro.getSerial(), 10) + ";Fecha de Inscripción;" + (registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "ddMMyyyy") : registro.getFechaInscripcionINV().replaceAll("/", "")));
                nota.setFechaDeRegistro(registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "dd/MM/yyyy") : registro.getFechaInscripcionINV());
                nota.setTieneFirma(true);
                notas.add(nota);
                rcnActual.setNotas(NotaParser.notaToString(notas));
                rcnActual.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                rcnActual.setFechaYHoraGrabacion(new Date());
                rcnActual.setIpUsuario(super.getIpClient());
                rcnActual.setUsuario(super.getUserLogin());
                grabarRcn(rcnActual, false);
            }
        }

        registro.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        registro.setFechaYHoraGrabacion(new Date());
        registro.setIpUsuario(super.getIpClient());
        registro.setUsuario(super.getUserLogin());
        registro.setOtroDocIdentidadInscrito(this.otroDocInscPost);
        registro.setOrigenRegistroPost("S");

        if ((this.edicionSerial == true && this.modRegistro == true) || this.edicionSerial == false) {
            nota = new Notas();
            nota.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO")));
            nota.setDescripcionUsuario("Serial;" + ajustarLongitud(registroReemplazar.getSerial(), 10) + ";Fecha de Inscripción;" + (registroReemplazar.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registroReemplazar.getFechaInscripcion(), "ddMMyyyy") : registroReemplazar.getFechaInscripcionINV().replaceAll("/", "")));
            nota.setTieneFirma(true);
            seleccionNotas.add(nota);
        } else {
            seleccionNotas.add(notaReemplazo);
        }

        for (int i = 0; i < seleccionNotas.size(); i++) {
            seleccionNotas.get(i).setFechaDeRegistro(registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "dd/MM/yyyy") : registro.getFechaInscripcionINV());
        }

        registro.setNotas(NotaParser.notaToString(seleccionNotas));
        registro.setNotasIRG(NotaParser.notaToStringIRG(seleccionNotas));
        registro.setImagen(null);
        registro.setLote(null);
        registro.setFechaDigitalizacion(null);
        registro.setTomo(null);
        registro.setFolio(null);
        //registro.setFuncionarioReconocimiento(null);
        //registro.setNumCertificadoNacidoVivo(null);
        if (!this.edicionSerial) {
            registro.setIdRCN(null);
        }

        registro = grabarRcn(registro, !this.edicionSerial);

        JpaGenericController jpaObservacionesRCN = new JpaGenericController(ObservacionesRCN.class);
        try {
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("idRCN", registro.getIdRCN());
            jpaObservacionesRCN.destroyElements("ObservacionesRCN.deleteByIdRcn", param);
        } catch (Exception ex) {
            System.out.println("Error al grabar observacion: " + ex.getMessage());
        }

        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

        for (int i = 0; i < camposRCX.size(); i++) {
            List<ObservacionesRCN> observacion = seleccionObservacionesCampo.get(camposRCX.get(i).getNombre());
            if (observacion != null) {
                for (int j = 0; j < observacion.size(); j++) {
                    observacion.get(j).setId(null);
                    observacion.get(j).setIdRCN(registro.getIdRCN());
                    observacion.get(j).setSerial(registro.getSerial());
                    observacion.get(j).setFechaInscripcion(registro.getFechaInscripcion());
                    observacion.get(j).setAsignadaPorSistema(false);
                    try {
                        jpaObservacionesRCN.create(observacion.get(j));
                    } catch (Exception ex) {
                        System.out.println("Error al grabar observacion: " + ex.getMessage());

                    }
                }
            }

            observacion = sistemaObservacionesCampo.get(camposRCX.get(i).getNombre());
            if (observacion != null) {
                for (int j = 0; j < observacion.size(); j++) {
                    observacion.get(j).setId(null);
                    observacion.get(j).setIdRCN(registro.getIdRCN());
                    observacion.get(j).setSerial(registro.getSerial());
                    observacion.get(j).setFechaInscripcion(registro.getFechaInscripcion());
                    observacion.get(j).setAsignadaPorSistema(true);
                    try {
                        jpaObservacionesRCN.create(observacion.get(j));
                    } catch (Exception ex) {
                        System.out.println("Error al grabar observacion: " + ex.getMessage());

                    }
                }
            }
        }

        if (this.edicionSerial) {
            //Si se va a reemplazar otro registro
            if (edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                //Reactivar el registro reemplazado originalmente
                edicionSerialesSessionBean.reactivarRcXReemplazadoErroneamente();
            } else {
                try {
                    //Actualizar la nota "Reemplazado Por" en el registro reemplazado
                    actualizarNotaReemplazadoPor(registro);
                } catch (Exception ex) {
                    System.out.println("ERROR: No se pudo actualizar la nota del registro reemplazado");
                    Logger.getLogger(CtrlPostReemplazoRCN.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        inicializarObservaciones();

        //terminar
        this.proceso = "VL-11";
    }

    // <editor-fold desc="Metodos Actualizar Nota Reemplazado Por" defaultstate="collapsed">
    // <editor-fold desc="Actualizar Nota Reemplazado Por" defaultstate="collapsed">
    /**
     * Actualiza la nota "Reemplazado Por" del regitro reemplazado, ya sea de
     * RCN o de SircRCN
     *
     * @param rcnNuevo El registro nuevo (el que reemplazo)
     * @throws Exception
     */
    private void actualizarNotaReemplazadoPor(Rcn rcnNuevo) throws Exception {
        Rcn rcnReemplazadoOriginalmente = edicionSerialesSessionBean.getRcnReemplazadoOriginalmente();
        if (rcnReemplazadoOriginalmente != null) {
            //Actualizar la nota "Reemplazado Por" del registro RCN reemplazado
            notasBean.actualizarNotaRCNReemplazadoPor(rcnReemplazadoOriginalmente, rcnNuevo);
            //Editar el registro reemplazado en base de datos
            editarRCN(rcnReemplazadoOriginalmente);
        } else {
            SircRCNNip sircRCNipReemplazadoOriginalmente = edicionSerialesSessionBean.getSircRCNNipReemplazadoOriginalmente();
            if (sircRCNipReemplazadoOriginalmente != null) {
                //Obtener el registro actualizacionesSirc asociado al sircRcn
                ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSirc(sircRCNipReemplazadoOriginalmente);
                //Si existe, actualiza el registro actualizacionesSirc
                if (actualizacionesSirc != null) {
                    //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                    //asociado al registro SircRCN reemplazado
                    notasBean.actualizarNotaRCNReemplazadoPor(actualizacionesSirc, rcnNuevo);

                    //Actualizar ip y usuario logueado
                    if (getIpClient() != null) {
                        actualizacionesSirc.setIpUsuario(getIpClient());
                    }
                    if (getUserLogin() != null) {
                        actualizacionesSirc.setUsuario(getUserLogin());
                    }

                    editarActualizacionesSirc(actualizacionesSirc);
                }
            } else {
                SircRCNNuip sircRCNuipReemplazadoOriginalmente = edicionSerialesSessionBean.getSircRCNNuipReemplazadoOriginalmente();
                if (sircRCNuipReemplazadoOriginalmente != null) {

                    //Obtener el registro actualizacionesSirc asociado al sircRcn
                    ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSirc(sircRCNuipReemplazadoOriginalmente);
                    //Si existe, actualiza el registro actualizacionesSirc
                    if (actualizacionesSirc != null) {
                        //Actualizar la nota "Reemplazado Por" del registro ActualizacionesSirc 
                        //asociado al registro SircRCN reemplazado
                        notasBean.actualizarNotaRCNReemplazadoPor(actualizacionesSirc, rcnNuevo);

                        //Actualizar ip y usuario logueado
                        if (getIpClient() != null) {
                            actualizacionesSirc.setIpUsuario(getIpClient());
                        }
                        if (getUserLogin() != null) {
                            actualizacionesSirc.setUsuario(getUserLogin());
                        }

                        editarActualizacionesSirc(actualizacionesSirc);
                    }

                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Busca el registro ActualizacionesSirc asociado a un sircRCD
     *
     * @param sircRCNNip el registro SircRCD asociado
     * @return el registro ActualizacionesSirc encontrado
     */
    private ActualizacionesSirc obtenerActualizacionesSirc(SircRCNNip sircRCNNip) {
        if (sircRCNNip != null) {
            String serialRegAReemplazar = sircRCNNip.getSerial();
            Date fechaInscRegAReemplazar = sircRCNNip.getFechaInscripcion();
            if (serialRegAReemplazar != null && fechaInscRegAReemplazar != null) {
                ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                        serialRegAReemplazar, fechaInscRegAReemplazar);
                return actualizacionesSirc;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Busca el registro ActualizacionesSirc asociado a un sircRCD
     *
     * @param sircRCNNuip el registro SircRCD asociado
     * @return el registro ActualizacionesSirc encontrado
     */
    private ActualizacionesSirc obtenerActualizacionesSirc(SircRCNNuip sircRCNNuip) {
        if (sircRCNNuip != null) {
            String serialRegAReemplazar = sircRCNNuip.getSerial();
            Date fechaInscRegAReemplazar = sircRCNNuip.getFechaInscripcion();
            if (serialRegAReemplazar != null && fechaInscRegAReemplazar != null) {
                ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                        serialRegAReemplazar, fechaInscRegAReemplazar);
                return actualizacionesSirc;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener ActualizacionesSirc por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Busca y devuelve un registro ActualizacionesSirc
     *
     * @param serial el serial a comparar
     * @param fechaInsc la fecha inscripcion a comparar
     * @return el registro ActualizacionesSirc encontrado
     */
    public ActualizacionesSirc obtenerActualizacionesSircPorSerialYFechaInsc(String serial, Date fechaInsc) {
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

    // <editor-fold desc="Editar ActualizacionesSirc" defaultstate="collapsed">
    /**
     * Edita un registro en la tabla "actualizacionesSirc"
     *
     * @param actualizacionesSirc El objeto tipo ActualizacionesSirc a editar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void editarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) throws Exception {
        if (actualizacionesSirc != null) {
            daoActualizacionesSirc.edit(actualizacionesSirc);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Editar RCN" defaultstate="collapsed">
    /**
     * Edita un registro en la tabla "rcn"
     *
     * @param rcn El objeto tipo Rcn a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void editarRCN(Rcn rcn) throws Exception {
        if (rcn != null) {
            //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
            if (rcn.getNotas() != null) {
                rcn.setNotas(NotasUtilities.quitarUltimoCaracter(rcn.getNotas(), NotasUtilities.BARRA_VERTICAL));
            }
            if (rcn.getNotasIRG() != null) {
                rcn.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcn.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
            }
            daoRcn.edit(rcn);
        }
    }
    // </editor-fold>
    // </editor-fold>

    /**
     * llamar los métodos del caso de uso correspondiente que permita la
     * impresión del formato de borrador del registro civil
     *
     * @return Formulario de destino para la impresión del borrador
     * @author Leonardo Herrera Rojas 04/25/2015
     */
    public String imprimirBorrador() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcn.class.getSimpleName().toUpperCase());
        sesion.setAttribute("impresionBorradorRC", registro.getIdRCN());
        return "impresionBorradorER";
    }

    /**
     * Grabar o actualizar registro en la tabla actualizacionesSirc .
     *
     * @param actSirc Instancia de la actualizacionesSirc con el registro a
     * actualizar.
     * @param nuevo Indica se es un nuevo registro o se está editando
     * @return Boolean con el resultado del proceso
     * @author Leonardo Herrera Rojas 04/25/2015
     */
    public boolean grabarActualizacionesSirc(ActualizacionesSirc actSirc, boolean nuevo) {
        boolean grabado = false;

        try {
            JpaGenericController jpaActualizacionesSirc = new JpaGenericController(ActualizacionesSirc.class);
            if (nuevo == true) {
                grabado = jpaActualizacionesSirc.create(actSirc);
            } else {
                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                grabado = true;
            }

            if (!grabado) {
                System.out.println(jpaActualizacionesSirc.getMsgString());
            }
        } catch (Exception ex) {
            System.out.println("Error al grabar el reporte: " + ex.getMessage());

        }
        return grabado;
    }

    /**
     * Grabar o actualizar registro en la tabla Rcd .
     *
     * @param rcn Instancia de la Rcn con el registro a actualizar.
     * @param nuevo Indica se es un nuevo registro o se está editando
     * @return Boolean con el resultado del proceso
     * @author Leonardo Herrera Rojas 04/25/2015
     */
    public Rcn grabarRcn(Rcn rcn, boolean nuevo) {
        boolean grabado = false;

        try {
            JpaGenericController jpaRcn = new JpaGenericController(Rcn.class);
            if (nuevo == true) {
                grabado = jpaRcn.create(rcn);
            } else {
//                Se asigna porque llega con el idRCN mal y edita el registro que no debe 
//                22/01/2016 @autor Lorena Bohorquez
                if (idRcn != null && rcn.getEstadoProceso().getCodEstados().equals("GR")) {
                    rcn.setIdRCN(idRcn);
                }
                grabado = jpaRcn.edit(rcn, rcn.getIdRCN());
            }

            if (!grabado) {
                System.out.println(jpaRcn.getMsgString());
            }
            return rcn;
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return rcn;
    }

    /**
     * Valida si existe el serial en la tabla actualizacionesSirc
     *
     * @param serial Número del serial a buscar
     * @param fechaInscripcion
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public ActualizacionesSirc buscarSerialActualizacionesSirc(String serial, Date fechaInscripcion) {
        ActualizacionesSirc actSirc = null;
        JpaGenericController<ActualizacionesSirc> actSircDao = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        String[] params = {"serial", "fechaInscripcion"};
        actSirc = actSircDao.find("ActualizacionesSirc.findBySerialFchInscripcion", params, serial, fechaInscripcion);
        return actSirc;
    }

    /**
     * Actualizar los datos de reconocimiento paterno a partir de la filiación
     *
     * @author: Leonardo Hrrera Rojas Fceha: 01-06-2015
     *
     * Mofificado: Incluir validaciones para los tipos de filiación
     * extramatrimonial con reconocimiento y sin reconocimiento
     *
     * Leonardo Herrera Rojas - 15-10-2017
     *
     */
    public void cambiarTipoFiliacion() {
        if (registro.getTipoFiliacion() != null && registro.getTipoFiliacion().getCodTipoFiliacion() != null) {
            if (registro.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("FILIACION_LEGITIMO"))
                    || registro.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
                String filiacion = "0";
                registro.setReconocimientoPaterno(filiacion.charAt(0));
            }

            if (registro.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                String filiacion = "1";
                registro.setReconocimientoPaterno(filiacion.charAt(0));
            }

            if (registro.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
                registro.setClaseDocIdentidadPadre(new ClaseDoc(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                registro.setNumeroDocIdentidadPadre(null);
                registro.setPrimerApellidoPadre(null);
                registro.setSegundoApellidoPadre(null);
                registro.setPrimerNombrePadre(null);
                registro.setSegundoNombrePadre(null);
                registro.setPrimeraNacionalidadPadre(null);
                registro.setSegundaNacionalidadPadre(null);
            }
        }
    }

    /**
     * Método para validar la consistencia de un número de identificación
     *
     * @param numDoc Numero de documento a validar
     * @param campo Nombtrre del campo en caso de que se deba asignar
     * observación
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private void observacionNumDoc(String numDoc, String campo) {
        //validar NUIP alfanumerico
        if (!numDoc.matches("\\d+")) {
            if (numDoc.length() != 10) {
                asignarObservacion(campo, 61, "");
                return;
            }

            //validar si los tres primeros caracteres corresponden a oficina
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            Oficina o = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, numDoc.substring(0, 3));

            if (o == null) {
                asignarObservacion(campo, 61, "");
                return;
            }

            //validar consecutivo
            if (!numDoc.substring(3, 10).matches("\\d+")) {
                asignarObservacion(campo, 61, "");
                return;
            }

            if (Integer.parseInt(numDoc.substring(3, 10)) < 30000) {
                asignarObservacion(campo, 61, "");
                return;
            }

        }

        //validar nuip numerico
        if (numDoc.matches("\\d+")) {

            if (numDoc.length() <= 9) {
                if (!claseDocPost.getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                    asignarObservacion(campo, 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.numdocinv", (Object) null));
                    return;
                }
            }

            if (numDoc.length() == 11) {
                Date d = DateOperations.getFecha(numDoc.substring(0, 8), "yyyyMMdd");
                if (d == null) {
                    asignarObservacion(campo, 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.numdocinv", (Object) null));
                    return;
                }
            }
        }

    }

    /**
     * Asiggnar una observacion a un campo
     *
     * @param campo Nombre del campo
     * @param observacion Código de la observación
     * @param comentario Comentario adicional
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private void asignarObservacion(String campo, Integer observacion, String comentario) {
        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        CamposRCX camposRCX = jpaCamposRCX.find("CamposRCX.findByNombreTipoRcx", new String[]{"tipoRCX", "nombre"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), campo);

        JpaGenericController<Observaciones> jpaObservaciones = new JpaGenericController<Observaciones>(Observaciones.class);
        Observaciones obser = jpaObservaciones.find("Observaciones.findByCodObservacion", new String[]{"codObservacion"}, observacion);

        List<ObservacionesRCN> observacionesRcn;
        observacionesRcn = sistemaObservacionesCampo.get(campo);
        if (observacionesRcn == null) {
            observacionesRcn = new ArrayList<ObservacionesRCN>();
        }
        observacionesRcn.add(new ObservacionesRCN());
        observacionesRcn.get(observacionesRcn.size() - 1).setCodObservacion(obser);
        observacionesRcn.get(observacionesRcn.size() - 1).setIdCampo(camposRCX);
        observacionesRcn.get(observacionesRcn.size() - 1).setComentario(comentario);
        observacionesRcn.get(observacionesRcn.size() - 1).setId(observacionesRcn.size() - 1);
        observacionesRcn.get(observacionesRcn.size() - 1).setSerial(registro.getSerial());
        observacionesRcn.get(observacionesRcn.size() - 1).setFechaInscripcion(registro.getFechaInscripcion());
        observacionesRcn.get(observacionesRcn.size() - 1).setAsignadaPorSistema(true);
        sistemaObservacionesCampo.put(campo, observacionesRcn);
    }

    /**
     * Actualizar los datos del inscrito en el formulario si este se encuentra
     * en las tablas de ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosInscrito() {
        String encontrado = "0";
        if (this.buscaPorSerial == true) {
            if (registro.getClaseDocIdentidadInscrito() != null) {
                if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                        || registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                        || registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                    registro.setPrimerApellidoInscrito(null);
                    registro.setSegundoApellidoInscrito(null);
                    registro.setPrimerNombreInscrito(null);
                    registro.setSegundoNombreInscrito(null);
                    registro.setPrimeraNacionalidadInscrito(null);
                    registro.setParticulaInscrito(null);
                    registro.setSexo(null);
                    registro.setPaisNacimientoInscrito(null);
                    registro.setDeptoNacimientoInscrito(null);
                    registro.setMpioNacimientoInscrito(null);
                }

                if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    Ani ani = buscarDocumentoAni(registro.getNumeroDocIdentidadInscrito(), true);
                    if (ani != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoInscrito(ani.getANIApellido1());
                        registro.setSegundoApellidoInscrito(ani.getANIApellido2());
                        registro.setPrimerNombreInscrito(ani.getANINombre1());
                        registro.setSegundoNombreInscrito(ani.getANINombre2());
                        if (ani.getANISexo() != null) {
                            registro.setSexo(obtenerSexo(ani.getANISexo()));
                        }
                        if (ani.getPARId() != null) {
                            registro.setParticulaInscrito(ani.getPARId().toString());
                        }
                        codGrupoSang = ani.getGrupoSang() != null ? ani.getGrupoSang() : "";
                        factorRh = ani.getFactorRh() != null ? ani.getFactorRh() : "";
                        if (ani.getANIFchNacimiento() != null) {
                            fechaNacimientoInscrito.setFechaDate(ani.getANIFchNacimiento());
                            fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(ani.getANIFchNacimiento(), "dd/MM/yyyy"));
                        }
                        if (ani.getPais() != null) {
                            registro.setPaisNacimientoInscrito(buscarPaisAni(Integer.valueOf(ani.getPais().toString())));
                            registro.setPrimeraNacionalidadInscrito(registro.getPaisNacimientoInscrito());
                        }
                        if (ani.getDepto() != null) {
                            registro.setDeptoNacimientoInscrito(obtenerDepartamento(ani.getDepto()));
                        }
                        if (ani.getMpio() != null && ani.getDepto() != null && ani.getPais() != null) {
                            registro.setMpioNacimientoInscrito(buscarMpioAni(buscarCodPaisAni(Integer.valueOf(ani.getPais().toString())), Integer.valueOf(ani.getMpio().toString()), Short.valueOf(ani.getDepto().toString())));
                        }

                    }
                } else if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                    SircTI sircti = buscarDocumentoSircTI(registro.getNumeroDocIdentidadInscrito());
                    if (sircti != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoInscrito(sircti.getApellido1());
                        registro.setSegundoApellidoInscrito(sircti.getApellido2());
                        registro.setPrimerNombreInscrito(sircti.getNombre1());
                        registro.setSegundoNombreInscrito(sircti.getNombre2());
                        if (sircti.getSexo() != null) {
                            registro.setSexo(obtenerSexo(sircti.getSexo()));
                        }
                        if (sircti.getCodGrupoSang() != null) {
                            GrupoSang grupoSang = obtenerGrupoSang(sircti.getCodGrupoSang().toString());
                            codGrupoSang = grupoSang != null ? grupoSang.getGrupoSangPK().getGrupoSang() : "";
                            factorRh = grupoSang != null ? grupoSang.getGrupoSangPK().getFactorRh() : "";
                        }
                        if (sircti.getFechaNacimiento() != null) {
                            fechaNacimientoInscrito.setFechaDate(sircti.getFechaNacimiento());
                            fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(sircti.getFechaNacimiento(), "dd/MM/yyyy"));
                        }
                        if (sircti.getPaisNacimiento() != null) {
                            registro.setPaisNacimientoInscrito(obtenerPais(sircti.getPaisNacimiento()));
                            registro.setPrimeraNacionalidadInscrito(registro.getPaisNacimientoInscrito());
                        }
                        if (sircti.getDeptoNacimiento() != null) {
                            registro.setDeptoNacimientoInscrito(obtenerDepartamento(sircti.getDeptoNacimiento()));
                        }
                        if (registro.getPaisNacimientoInscrito() != null && registro.getDeptoNacimientoInscrito() != null) {
                            if (sircti.getMpioNacimiento() != null) {
                                if (registro.getPaisNacimientoInscrito().getTieneDpto() == true) {
                                    registro.setMpioNacimientoInscrito(obtenerMunicipioDepto(sircti.getDeptoNacimiento(), sircti.getMpioNacimiento()));
                                } else {
                                    registro.setMpioNacimientoInscrito(obtenerMunicipio(sircti.getMpioNacimiento()));
                                }
                            }
                        }
                    }
                } else if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                    Rcn rcn = buscarSerialRCN(registro.getNumeroDocIdentidadInscrito());
                    if (rcn != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoInscrito(rcn.getPrimerApellidoInscrito());
                        registro.setSegundoApellidoInscrito(rcn.getSegundoApellidoInscrito());
                        registro.setPrimerNombreInscrito(rcn.getPrimerNombreInscrito());
                        registro.setSegundoNombreInscrito(rcn.getSegundoNombreInscrito());
                        registro.setParticulaInscrito(rcn.getParticulaInscrito());
                        registro.setPrimeraNacionalidadInscrito(rcn.getPrimeraNacionalidadInscrito());
                        registro.setSexo(rcn.getSexo());
                        codGrupoSang = rcn.getGrupoSang() != null ? rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() : "";
                        factorRh = rcn.getGrupoSang() != null ? rcn.getGrupoSang().getGrupoSangPK().getFactorRh() : "";
                        if (rcn.getFechaNacimientoInscrito() != null) {
                            fechaNacimientoInscrito.setFechaDate(rcn.getFechaNacimientoInscrito());
                            fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy"));
                        }
                        registro.setPaisNacimientoInscrito(registro.getPaisNacimientoInscrito());
                        registro.setDeptoNacimientoInscrito(registro.getDeptoNacimientoInscrito());
                        registro.setMpioNacimientoInscrito(registro.getMpioNacimientoInscrito());
                        registro.setCorregNacimientoInscrito(registro.getCorregNacimientoInscrito());
                    } else {
                        SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumeroDocIdentidadInscrito());
                        if (sircNuip != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoInscrito(sircNuip.getApellido1());
                            registro.setSegundoApellidoInscrito(sircNuip.getApellido2());
                            registro.setPrimerNombreInscrito(sircNuip.getNombre1());
                            registro.setSegundoNombreInscrito(sircNuip.getNombre2());
                            if (sircNuip.getSexo() != null) {
                                registro.setSexo(obtenerSexo(sircNuip.getSexo()));
                            }
                            if (sircNuip.getGrupoSang() != null) {
                                GrupoSang grupoSang = obtenerGrupoSang(sircNuip.getGrupoSang());
                                codGrupoSang = grupoSang != null ? grupoSang.getGrupoSangPK().getGrupoSang() : "";
                                factorRh = grupoSang != null ? grupoSang.getGrupoSangPK().getFactorRh() : "";
                            }
                            if (sircNuip.getFechaNacimiento() != null) {
                                fechaNacimientoInscrito.setFechaDate(sircNuip.getFechaNacimiento());
                                fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy"));
                            }
                            if (sircNuip.getPaisNacimiento() != null) {
                                registro.setPaisNacimientoInscrito(obtenerPais(sircNuip.getPaisNacimiento()));
                                registro.setPrimeraNacionalidadInscrito(registro.getPaisNacimientoInscrito());
                            }
                            if (sircNuip.getDeptoNacimiento() != null) {
                                registro.setDeptoNacimientoInscrito(obtenerDepartamento(sircNuip.getDeptoNacimiento()));
                            }
                            if (registro.getPaisNacimientoInscrito() != null && registro.getDeptoNacimientoInscrito() != null) {
                                if (sircNuip.getMpioNacimiento() != null) {
                                    if (registro.getPaisNacimientoInscrito().getTieneDpto() == true) {
                                        registro.setMpioNacimientoInscrito(obtenerMunicipioDepto(sircNuip.getDeptoNacimiento(), sircNuip.getMpioNacimiento()));
                                    } else {
                                        registro.setMpioNacimientoInscrito(obtenerMunicipio(sircNuip.getMpioNacimiento()));
                                    }
                                }
                            }
                        } else {
                            SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumeroDocIdentidadInscrito());
                            if (sircNip != null) {
                                encontrado = "1";
                                registro.setPrimerApellidoInscrito(sircNip.getApellido1());
                                registro.setSegundoApellidoInscrito(sircNip.getApellido2());
                                registro.setPrimerNombreInscrito(sircNip.getNombre1());
                                registro.setSegundoNombreInscrito(sircNip.getNombre2());
                                if (sircNip.getSexo() != null && !sircNip.getSexo().isEmpty()) {
                                    registro.setSexo(obtenerSexo(sircNip.getSexo()));
                                }
                                if (sircNip.getGrupoSang() != null) {
                                    GrupoSang grupoSang = obtenerGrupoSang(sircNip.getGrupoSang());
                                    codGrupoSang = grupoSang != null ? grupoSang.getGrupoSangPK().getGrupoSang() : "";
                                    factorRh = grupoSang != null ? grupoSang.getGrupoSangPK().getFactorRh() : "";
                                }
                                if (sircNip.getFechaNacimiento() != null) {
                                    fechaNacimientoInscrito.setFechaDate(sircNip.getFechaNacimiento());
                                    fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy"));
                                }
                                if (sircNip.getPaisNacimiento() != null) {
                                    registro.setPaisNacimientoInscrito(obtenerPais(sircNip.getPaisNacimiento()));
                                }
                                if (sircNip.getDeptoNacimiento() != null) {
                                    registro.setDeptoNacimientoInscrito(obtenerDepartamento(sircNip.getDeptoNacimiento()));
                                }
                                if (registro.getPaisNacimientoInscrito() != null && registro.getDeptoNacimientoInscrito() != null) {
                                    if (sircNip.getMpioNacimiento() != null) {
                                        if (registro.getPaisNacimientoInscrito().getTieneDpto() == true) {
                                            registro.setMpioNacimientoInscrito(obtenerMunicipioDepto(sircNip.getDeptoNacimiento(), sircNip.getMpioNacimiento()));
                                        } else {
                                            registro.setMpioNacimientoInscrito(obtenerMunicipio(sircNip.getMpioNacimiento()));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        original.put("encontradoInscrito", encontrado);
        original.put("primerApellidoInscrito", registro.getPrimerApellidoInscrito());
        original.put("segundoApellidoInscrito", registro.getSegundoApellidoInscrito());
        original.put("primerNombreInscrito", registro.getPrimerNombreInscrito());
        original.put("segundoNombreInscrito", registro.getSegundoNombreInscrito());
        original.put("particulaInscrito", registro.getParticulaInscrito());
        original.put("primeraNacionalidadInscrito", registro.getPrimeraNacionalidadInscrito() != null ? registro.getPrimeraNacionalidadInscrito().getDescripcion() : "");
        original.put("sexoInscrito", registro.getSexo() != null ? registro.getSexo().getCodSexo().toString() : "");
        original.put("codGrupoSang", codGrupoSang);
        original.put("factorRh", factorRh);
        original.put("fechaNacimientoInscrito", fechaNacimientoInscrito.getFechaString());
        original.put("paisNacimientoInscrito", registro.getPaisNacimientoInscrito() != null ? registro.getPaisNacimientoInscrito().getDescripcion() : "");
        original.put("deptoNacimientoInscrito", registro.getDeptoNacimientoInscrito() != null ? registro.getDeptoNacimientoInscrito().getDescripcion() : "");
        original.put("mpioNacimientoInscrito", registro.getMpioNacimientoInscrito() != null ? registro.getMpioNacimientoInscrito().getDescripcion() : "");

    }

    /**
     * Actualizar los datos de la madre en el formulario si se encuentra en las
     * tablas de Ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosMadre() {
        String encontrado = "0";
        String sexoMadre = "";
        if (registro.getClaseDocIdentidadMadre() != null) {
            if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                    || registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                registro.setPrimerApellidoMadre(null);
                registro.setSegundoApellidoMadre(null);
                registro.setPrimerNombreMadre(null);
                registro.setSegundoNombreMadre(null);
                registro.setPrimeraNacionalidadMadre(null);
                registro.setParticulaMadre(null);
            }

            if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadMadre(), false);
                if (ani != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoMadre(ani.getANIApellido1());
                    registro.setSegundoApellidoMadre(ani.getANIApellido2());
                    registro.setPrimerNombreMadre(ani.getANINombre1());
                    registro.setSegundoNombreMadre(ani.getANINombre2());
                    if (ani.getPais() != null) {
                        registro.setPrimeraNacionalidadMadre(buscarPaisAni(Integer.valueOf(ani.getPais().toString())));
                    }
                    if (ani.getPARId() != null) {
                        registro.setParticulaMadre(ani.getPARId().toString());
                    }
                    if (ani.getANISexo() != null) {
                        sexoMadre = ani.getANISexo();
                    }
                }
            } else if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                SircTI sircti = buscarDocumentoSircTI(registro.getNumDocIdentidadMadre());
                if (sircti != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoMadre(sircti.getApellido1());
                    registro.setSegundoApellidoMadre(sircti.getApellido2());
                    registro.setPrimerNombreMadre(sircti.getNombre1());
                    registro.setSegundoNombreMadre(sircti.getNombre2());
                    if (sircti.getPaisNacimiento() != null) {
                        registro.setPrimeraNacionalidadMadre(obtenerPais(sircti.getPaisNacimiento()));
                    }
                    registro.setParticulaMadre("");
                    sexoMadre = sircti.getSexo() != null ? sircti.getSexo() : "";
                }
            } else if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                Rcn rcn = buscarSerialRCN(registro.getNumDocIdentidadMadre());
                if (rcn != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoMadre(rcn.getPrimerApellidoInscrito());
                    registro.setSegundoApellidoMadre(rcn.getSegundoApellidoInscrito());
                    registro.setPrimerNombreMadre(rcn.getPrimerNombreInscrito());
                    registro.setSegundoNombreMadre(rcn.getSegundoNombreInscrito());
                    registro.setParticulaMadre(rcn.getParticulaInscrito());
                    registro.setPrimeraNacionalidadMadre(rcn.getPaisNacimientoInscrito());
                    sexoMadre = rcn.getSexo() != null ? rcn.getSexo().getCodSexo().toString() : "";
                } else {
                    SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumDocIdentidadMadre());
                    if (sircNuip != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoMadre(sircNuip.getApellido1());
                        registro.setSegundoApellidoMadre(sircNuip.getApellido2());
                        registro.setPrimerNombreMadre(sircNuip.getNombre1());
                        registro.setSegundoNombreMadre(sircNuip.getNombre2());
                        if (sircNuip.getPaisNacimiento() != null) {
                            registro.setPrimeraNacionalidadMadre(obtenerPais(sircNuip.getPaisNacimiento()));
                        }
                        sexoMadre = sircNuip.getSexo() != null ? sircNuip.getSexo() : "";
                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumDocIdentidadMadre());
                        if (sircNip != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoMadre(sircNip.getApellido1());
                            registro.setSegundoApellidoMadre(sircNip.getApellido2());
                            registro.setPrimerNombreMadre(sircNip.getNombre1());
                            registro.setSegundoNombreMadre(sircNip.getNombre2());
                            if (sircNip.getPaisNacimiento() != null) {
                                registro.setPrimeraNacionalidadMadre(obtenerPais(sircNip.getPaisNacimiento()));
                            }
                            registro.setParticulaMadre("");
                            sexoMadre = sircNip.getSexo() != null ? sircNip.getSexo() : "";
                        }
                    }
                }
            }
        }
        original.put("sexoMadre", sexoMadre);
        original.put("encontradoMadre", encontrado);
        original.put("primerApellidoMadre", registro.getPrimerApellidoMadre());
        original.put("segundoApellidoMadre", registro.getSegundoApellidoMadre());
        original.put("segundoNombreMadre", registro.getSegundoNombreMadre());
        original.put("primerNombreMadre", registro.getPrimerNombreMadre());
        original.put("particulaMadre", registro.getParticulaMadre());
        original.put("primeraNacionalidadMadre", registro.getPrimeraNacionalidadMadre() != null ? registro.getPrimeraNacionalidadMadre().getCodPais().toString() : "");
    }

    /**
     * Actualizar los datos del padre en el formulario si se encuentra en las
     * tablas de Ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosPadre() {
        String encontrado = "0";
        String sexoPadre = "";
        if (registro.getClaseDocIdentidadPadre() != null) {
            if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                    || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                registro.setPrimerApellidoPadre(null);
                registro.setSegundoApellidoPadre(null);
                registro.setPrimerNombrePadre(null);
                registro.setSegundoNombrePadre(null);
                registro.setPrimeraNacionalidadPadre(null);
            }

            if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumeroDocIdentidadPadre(), false);
                if (ani != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoPadre(ani.getANIApellido1());
                    registro.setSegundoApellidoPadre(ani.getANIApellido2());
                    registro.setPrimerNombrePadre(ani.getANINombre1());
                    registro.setSegundoNombrePadre(ani.getANINombre2());
                    if (ani.getPais() != null) {
                        registro.setPrimeraNacionalidadPadre(buscarPaisAni(Integer.valueOf(ani.getPais().toString())));
                    }
                    if (ani.getANISexo() != null) {
                        sexoPadre = ani.getANISexo();
                    }
                }
            } else if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                SircTI sircti = buscarDocumentoSircTI(registro.getNumeroDocIdentidadPadre());
                if (sircti != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoPadre(sircti.getApellido1());
                    registro.setSegundoApellidoPadre(sircti.getApellido2());
                    registro.setPrimerNombrePadre(sircti.getNombre1());
                    registro.setSegundoNombrePadre(sircti.getNombre2());
                    if (sircti.getPaisNacimiento() != null) {
                        registro.setPrimeraNacionalidadPadre(obtenerPais(sircti.getPaisNacimiento()));
                    }
                    sexoPadre = sircti.getSexo() != null ? sircti.getSexo() : "";
                }
            } else if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                Rcn rcn = buscarSerialRCN(registro.getNumeroDocIdentidadPadre());
                if (rcn != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoPadre(rcn.getPrimerApellidoInscrito());
                    registro.setSegundoApellidoPadre(rcn.getSegundoApellidoInscrito());
                    registro.setPrimerNombrePadre(rcn.getPrimerNombreInscrito());
                    registro.setSegundoNombrePadre(rcn.getSegundoNombreInscrito());
                    registro.setPrimeraNacionalidadPadre(rcn.getPaisNacimientoInscrito());
                    sexoPadre = rcn.getSexo() != null ? rcn.getSexo().getCodSexo().toString() : "";
                } else {
                    SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumeroDocIdentidadPadre());
                    if (sircNuip != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoPadre(sircNuip.getApellido1());
                        registro.setSegundoApellidoPadre(sircNuip.getApellido2());
                        registro.setPrimerNombrePadre(sircNuip.getNombre1());
                        registro.setSegundoNombrePadre(sircNuip.getNombre2());
                        if (sircNuip.getPaisNacimiento() != null) {
                            registro.setPrimeraNacionalidadPadre(obtenerPais(sircNuip.getPaisNacimiento()));
                        }
                        sexoPadre = sircNuip.getSexo() != null ? sircNuip.getSexo() : "";
                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumeroDocIdentidadPadre());
                        if (sircNip != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoPadre(sircNip.getApellido1());
                            registro.setSegundoApellidoPadre(sircNip.getApellido2());
                            registro.setPrimerNombrePadre(sircNip.getNombre1());
                            registro.setSegundoNombrePadre(sircNip.getNombre2());
                            if (sircNip.getPaisNacimiento() != null) {
                                registro.setPrimeraNacionalidadPadre(obtenerPais(sircNip.getPaisNacimiento()));
                            }
                            sexoPadre = sircNip.getSexo() != null ? sircNip.getSexo() : "";
                        }
                    }
                }
            }
        }
        original.put("sexoPadre", sexoPadre);
        original.put("encontradoPadre", encontrado);
        original.put("primerApellidoPadre", registro.getPrimerApellidoPadre());
        original.put("segundoApellidoPadre", registro.getSegundoApellidoPadre());
        original.put("segundoNombrePadre", registro.getSegundoNombrePadre());
        original.put("primerNombrePadre", registro.getPrimerNombrePadre());
        original.put("primeraNacionalidadPadre", registro.getPrimeraNacionalidadPadre() != null ? registro.getPrimeraNacionalidadPadre().getCodPais().toString() : "");
    }

    /**
     * Actualizar los datos del declarante (cuando el tipo de declarante es
     * persona natural) en el formulario si se encuentra en las tablas de Ani,
     * RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosDeclarante() {
        String encontrado = "0";
        if (registro.getClaseDocIdentidadDeclarante() != null) {
            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                    || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                registro.setPrimerApellidoDeclarante(null);
                registro.setSegundoApellidoDeclarante(null);
                registro.setPrimerNombreDeclarante(null);
                registro.setSegundoNombreDeclarante(null);
                registro.setParticulaDeclarante(null);
            }

            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadDeclarante(), false);
                if (ani != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoDeclarante(ani.getANIApellido1());
                    registro.setSegundoApellidoDeclarante(ani.getANIApellido2());
                    registro.setPrimerNombreDeclarante(ani.getANINombre1());
                    registro.setSegundoNombreDeclarante(ani.getANINombre2());
                    if (ani.getPARId() != null) {
                        registro.setParticulaDeclarante(ani.getPARId().toString());
                    }
                }
            } else if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                SircTI sircti = buscarDocumentoSircTI(registro.getNumDocIdentidadDeclarante());
                if (sircti != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoDeclarante(sircti.getApellido1());
                    registro.setSegundoApellidoDeclarante(sircti.getApellido2());
                    registro.setPrimerNombreDeclarante(sircti.getNombre1());
                    registro.setSegundoNombreDeclarante(sircti.getNombre2());
                    registro.setParticulaDeclarante("");
                }
            } else if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                Rcn rcn = buscarSerialRCN(registro.getNumDocIdentidadDeclarante());
                if (rcn != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoDeclarante(rcn.getPrimerApellidoInscrito());
                    registro.setSegundoApellidoDeclarante(rcn.getSegundoApellidoInscrito());
                    registro.setPrimerNombreDeclarante(rcn.getPrimerNombreInscrito());
                    registro.setSegundoNombreDeclarante(rcn.getSegundoNombreInscrito());
                    registro.setParticulaDeclarante(rcn.getParticulaInscrito());
                } else {
                    SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumDocIdentidadDeclarante());
                    if (sircNuip != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoDeclarante(sircNuip.getApellido1());
                        registro.setSegundoApellidoDeclarante(sircNuip.getApellido2());
                        registro.setPrimerNombreDeclarante(sircNuip.getNombre1());
                        registro.setSegundoNombreDeclarante(sircNuip.getNombre2());
                        registro.setParticulaDeclarante("");
                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumDocIdentidadDeclarante());
                        if (sircNip != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoDeclarante(sircNip.getApellido1());
                            registro.setSegundoApellidoDeclarante(sircNip.getApellido2());
                            registro.setPrimerNombreDeclarante(sircNip.getNombre1());
                            registro.setSegundoNombreDeclarante(sircNip.getNombre2());
                            registro.setParticulaDeclarante("");
                        }
                    }
                }
            }
        }
        original.put("encontradoDeclarante", encontrado);
        original.put("primerApellidoDeclarante", registro.getPrimerApellidoDeclarante());
        original.put("segundoApellidoDeclarante", registro.getSegundoApellidoDeclarante());
        original.put("segundoNombreDeclarante", registro.getSegundoNombreDeclarante());
        original.put("primerNombreDeclarante", registro.getPrimerNombreDeclarante());
        original.put("particulaDeclarante", registro.getParticulaDeclarante());
    }

    /**
     * Actualizar los datos del testigo 1 en el formulario si se encuentra en
     * las tablas de Ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void actualizarDatosTestigo1() {
        if (registro.getClaseDocIdentidadTestigo1() != null) {
            if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo1(), false);
                if (ani != null) {
                    registro.setPrimerApellidoTestigo1(ani.getANIApellido1());
                    registro.setSegundoApellidoTestigo1(ani.getANIApellido2());
                    registro.setPrimerNombreTestigo1(ani.getANINombre1());
                    registro.setSegundoNombreTestigo1(ani.getANINombre2());
                    if (ani.getPARId() != null) {
                        registro.setParticulaTestigo1(ani.getPARId().toString());
                    }
                } else {
                    registro.setPrimerApellidoTestigo1(null);
                    registro.setSegundoApellidoTestigo1(null);
                    registro.setPrimerNombreTestigo1(null);
                    registro.setSegundoNombreTestigo1(null);
                    registro.setParticulaTestigo1(null);
                }
            }
        }
    }

    /**
     * Actualizar los datos del testigo 2 en el formulario si se encuentra en
     * las tablas de Ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void actualizarDatosTestigo2() {
        if (registro.getClaseDocIdentidadTestigo2() != null) {
            if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo2(), false);
                if (ani != null) {
                    registro.setPrimerApellidoTestigo2(ani.getANIApellido1());
                    registro.setSegundoApellidoTestigo2(ani.getANIApellido2());
                    registro.setPrimerNombreTestigo2(ani.getANINombre1());
                    registro.setSegundoNombreTestigo2(ani.getANINombre2());
                    if (ani.getPARId() != null) {
                        registro.setParticulaTestigo2(ani.getPARId().toString());
                    }
                } else {
                    registro.setPrimerApellidoTestigo2(null);
                    registro.setSegundoApellidoTestigo2(null);
                    registro.setPrimerNombreTestigo2(null);
                    registro.setSegundoNombreTestigo2(null);
                    registro.setParticulaTestigo2(null);
                }
            }
        }
    }

    /**
     * Obtener la información del pais de acuerdo al código de Ani
     *
     * @param codPais
     * @return Pais de consulta
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Pais buscarPaisAni(Integer codPais) {
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        return pais;
    }

    /**
     * Método encargado de buscar el código largo del país a partir de su código
     * en la tabla ANI.
     *
     * @param codPais Código del país del lugar a consultar.
     * @return entero con el código largo del país
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Integer buscarCodPaisAni(Integer codPais) {
        Integer lugar;
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        lugar = datosPais != null ? datosPais.getCodPais() : 0;
        return lugar;
    }

    /**
     * Método encargado de buscar el nombre del municipio mediante su código.
     *
     * @param pais
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @param codDepto
     * @return String con el nombre del municipio
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Mpio buscarMpioAni(Integer pais, Integer codMunicipio, Short codDepto) {
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto", new String[]{"pais", "mpio", "depto"}, pais, codMunicipio, codDepto);
        return datosMpio;
    }

    /**
     * Obtener onjeto a partir de clase de documento
     *
     * @param strClaseDoc
     * @return ClaseDoc
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public ClaseDoc obtenerClaseDoc(String strClaseDoc) {
        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, strClaseDoc);
        return claseDoc;
    }

    /**
     * Obtener objeto partícula a partir de código
     *
     * @param PARId Código de partícula
     * @return Particula
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Particula obtenerParticula(Integer PARId) {
        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
        Particula particula = daoPart.find("Particula.findByPARId", new String[]{"pARId"}, PARId);
        return particula;
    }

    /**
     * Obtener objeto a partir de cadena de tecto de sexo
     *
     * @param strSexo
     * @return Sexo
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Sexo obtenerSexo(String strSexo) {
        JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
        Sexo sexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, strSexo);
        return sexo;
    }

    /**
     * Obtener objeto de grupo sanguíneo a partir de cadena de texto
     *
     * @param strGrupoSang
     * @return GrupoSang
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public GrupoSang obtenerGrupoSang(String strGrupoSang) {
        JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
        GrupoSang grupoSang = daoGrupoSang.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, strGrupoSang);
        return grupoSang;
    }

    /**
     * Obtener objeto de tipo de filiación a partir de cadena de texto
     *
     * @param strTipoFiliacion
     * @return TipoFiliacion
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public TipoFiliacion obtenerTipoFiliacion(String strTipoFiliacion) {
        JpaGenericController<TipoFiliacion> daoTipoFiliacion = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);
        TipoFiliacion tipoFiliacion = daoTipoFiliacion.find("TipoFiliacion.findByCodTipoFiliacion", new String[]{"codTipoFiliacion"}, strTipoFiliacion.charAt(0));
        return tipoFiliacion;
    }

    /**
     * Obtener objeto de pais a partir de cadena de texto
     *
     * @param strPais
     * @return Pais
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Pais obtenerPais(Integer strPais) {
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, strPais);
        return pais;
    }

    /**
     * Obtener objeto de departamento a partir de cadena de texto
     *
     * @param strDepto
     * @return Depto
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Depto obtenerDepartamento(Short strDepto) {
        JpaGenericController<Depto> daoPais = new JpaGenericController<Depto>(Depto.class);
        Depto depto = daoPais.find("Depto.findByCodDepto", new String[]{"codDepto"}, strDepto);
        return depto;
    }

    /**
     * Obtener objeto de departamento a partir de cadena de texto
     *
     * @param strDepto Código de departamento
     * @param strMpio Código del municipio
     * @return Mpio
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Mpio obtenerMunicipioDepto(Short strDepto, Integer strMpio) {
        JpaGenericController<Mpio> daoPais = new JpaGenericController<Mpio>(Mpio.class);
        Mpio mpio = daoPais.find("Mpio.findByMpioDepto", new String[]{"depto", "mpio"}, strDepto, strMpio);
        return mpio;
    }

    /**
     * Obtener objeto de departamento a partir de cadena de texto
     *
     * @param strMpio Código del municipio
     * @return Mpio
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Mpio obtenerMunicipio(Integer strMpio) {
        JpaGenericController<Mpio> daoPais = new JpaGenericController<Mpio>(Mpio.class);
        Mpio mpio = daoPais.find("Mpio.findByCodMpio", new String[]{"codMpio"}, strMpio);
        return mpio;
    }

    /**
     * Obtener objeto de tipo declarante juridico a partir de cadena de texto
     *
     * @param strTipo Código de tipo de declarante
     * @return tipoDeclaranteJuridico
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public TipoDeclaranteJuridico obtenerTipoDeclaranteJuridico(String strTipo) {
        JpaGenericController<TipoDeclaranteJuridico> daoTipoDeclaranteJuridico = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
        TipoDeclaranteJuridico tipoDeclaranteJuridico = daoTipoDeclaranteJuridico.find("TipoDeclaranteJuridico.findByCodTipoDeclaranteJuridico", new String[]{"codTipoDeclaranteJuridico"}, strTipo);
        return tipoDeclaranteJuridico;
    }

    /**
     * Método para obtener la lista de clase de doucmento por implicado
     *
     * @param implicado Código del implicado
     * @return List ClaseDoc
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public List<ClaseDoc> obtenerClaseDocImplicado(String implicado) {
        List<ClaseDoc> claseDoc = new ArrayList<ClaseDoc>();
        if (!implicado.isEmpty()) {
            JpaGenericController<TipoDocRCx> jpaTipoDocRCx = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
            List<TipoDocRCx> tipoDocRCx = jpaTipoDocRCx.findQuery("TipoDocRCx.findByImplicadoRCx_aplica",
                    new String[]{"tipoRC", "tipoEventoRCx", "implicado"},
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"),
                    implicado);

            for (TipoDocRCx tipoDocRCx1 : tipoDocRCx) {
                claseDoc.add(tipoDocRCx1.getTipoDoc());
            }
        } else {
            JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            claseDoc = jpaClaseDoc.findEntities();
        }
        return claseDoc;
    }

    /**
     * Inicializar la lista de observacionesRcn por campo
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void inicializarObservaciones() {
        //Consultar los campos que aplican para el evento y tipo de registro
        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

        //Consultar as observacionesRcn que el usuario puede aplicar a todos los campos
        JpaGenericController<Observaciones> jpaObservaciones = new JpaGenericController<Observaciones>(Observaciones.class);
        List<Observaciones> observacionesTodos = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_RE_RCN_OBSERVACION_TODOS_CAMPOS")));
        List<Observaciones> observacionesOficina = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_RE_RCN_OBSERVACION_OFICINA")));
        List<Observaciones> observacionesSexo = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_RE_RCN_OBSERVACION_SEXO")));

        //inicializar listas
        this.ListaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();
        this.seleccionObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();
        this.sistemaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();

        //asiganr a las listas de obserbaciones las disponibles por cada campo
        for (int i = 0; i < camposRCX.size(); i++) {
            List<ObservacionesRCN> observacionesRCN = new ArrayList<ObservacionesRCN>();

            if (camposRCX.get(i).getNombre().equals(PropertyGetter.getConfigProperty("PG_RE_RCN_CAMPO_OFICINA"))) {
                for (int j = 0; j < observacionesOficina.size(); j++) {
                    observacionesRCN.add(new ObservacionesRCN());
                    observacionesRCN.get(observacionesRCN.size() - 1).setId(j);
                    observacionesRCN.get(observacionesRCN.size() - 1).setCodObservacion(observacionesOficina.get(j));
                    observacionesRCN.get(observacionesRCN.size() - 1).setIdCampo(camposRCX.get(i));
                    observacionesRCN.get(observacionesRCN.size() - 1).setAsignadaPorSistema(false);
                }
            } else if (camposRCX.get(i).getNombre().equals(PropertyGetter.getConfigProperty("PG_RE_RCN_CAMPO_SEXO"))) {
                for (int j = 0; j < observacionesSexo.size(); j++) {
                    observacionesRCN.add(new ObservacionesRCN());
                    observacionesRCN.get(observacionesRCN.size() - 1).setId(j);
                    observacionesRCN.get(observacionesRCN.size() - 1).setCodObservacion(observacionesSexo.get(j));
                    observacionesRCN.get(observacionesRCN.size() - 1).setIdCampo(camposRCX.get(i));
                    observacionesRCN.get(observacionesRCN.size() - 1).setAsignadaPorSistema(false);
                }
            } else {
                for (int j = 0; j < observacionesTodos.size(); j++) {
                    observacionesRCN.add(new ObservacionesRCN());
                    observacionesRCN.get(observacionesRCN.size() - 1).setId(j);
                    observacionesRCN.get(observacionesRCN.size() - 1).setCodObservacion(observacionesTodos.get(j));
                    observacionesRCN.get(observacionesRCN.size() - 1).setIdCampo(camposRCX.get(i));
                    observacionesRCN.get(observacionesRCN.size() - 1).setAsignadaPorSistema(false);
                }
            }
            this.ListaObservacionesCampo.put(camposRCX.get(i).getNombre(), observacionesRCN);
        }
    }

    /**
     * Inicializar los listas de observaciones a aplicar por el sistema
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void inicializarObservacionesSistema() {
        //Consultar los campos que aplican para el evento y tipo de registro
        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

        this.sistemaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();

        //asiganr a las listas de obserbaciones las disponibles por cada campo
        for (int i = 0; i < camposRCX.size(); i++) {
            sistemaObservacionesCampo.put(camposRCX.get(i).getNombre(), null);
        }
    }

    /**
     * Asiggnar una observacion a un campo
     *
     * @param campo Nombre del campo
     * @param observacion Código de la observación
     * @param comentario Comentario adicional
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private void cargarObservaciones(List<ObservacionesRCN> listaObservaciones) {
        if (listaObservaciones != null) {
            for (int i = 0; i < listaObservaciones.size(); i++) {
                if (listaObservaciones.get(i).getAsignadaPorSistema() == false) {
                    List<ObservacionesRCN> observacionesRcn;
                    observacionesRcn = seleccionObservacionesCampo.get(listaObservaciones.get(i).getIdCampo().getNombre());
                    if (observacionesRcn == null) {
                        observacionesRcn = new ArrayList<ObservacionesRCN>();
                    }

                    observacionesRcn.add(new ObservacionesRCN());
                    List<ObservacionesRCN> disponible = ListaObservacionesCampo.get(listaObservaciones.get(i).getIdCampo().getNombre());
                    for (int j = 0; j < disponible.size(); j++) {
                        if (disponible.get(j).getCodObservacion().getCodObservacion().equals(listaObservaciones.get(i).getCodObservacion().getCodObservacion())) {
                            observacionesRcn.get(observacionesRcn.size() - 1).setId(disponible.get(j).getId());
                            disponible.get(j).setComentario(listaObservaciones.get(i).getComentario());
                            break;
                        }
                    }
                    ListaObservacionesCampo.put(listaObservaciones.get(i).getIdCampo().getNombre(), disponible);
                    observacionesRcn.get(observacionesRcn.size() - 1).setCodObservacion(listaObservaciones.get(i).getCodObservacion());
                    observacionesRcn.get(observacionesRcn.size() - 1).setIdCampo(listaObservaciones.get(i).getIdCampo());
                    observacionesRcn.get(observacionesRcn.size() - 1).setComentario(listaObservaciones.get(i).getComentario());

                    observacionesRcn.get(observacionesRcn.size() - 1).setSerial(registro.getSerial());
                    observacionesRcn.get(observacionesRcn.size() - 1).setFechaInscripcion(registro.getFechaInscripcion());
                    observacionesRcn.get(observacionesRcn.size() - 1).setAsignadaPorSistema(false);
                    seleccionObservacionesCampo.put(listaObservaciones.get(i).getIdCampo().getNombre(), observacionesRcn);
                } else {
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DECLARANTE"))) {
                        this.firmaDec = true;
                    }
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_RECONOCIMIENTO"))) {
                        this.firmaFunRec = true;
                    }
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO"))) {
                        this.firmaFunReg = true;
                    }
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_EL_PADRE_O_LA_MADRE_EN_RECONOCIMIENTO"))) {
                        this.firmaPadres = true;
                    }
                }
            }
        }
    }

    /**
     * Abre el dialgo para agregar o quitar observacionesRcn
     *
     * @param nombreCampo Nombre del campo para mostrar comentarios
     * observacionesRcn
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void abrirDialogoObservaciones(String nombreCampo) {
        campoActual = nombreCampo;
        observacionesActual = seleccionObservacionesCampo.get(campoActual);
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').show();");

    }

    /**
     * Cerrar dialogo de observacionesRcn
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void cerrarDialogoObservaciones() {
        seleccionObservacionesCampo.put(campoActual, observacionesActual);
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').hide();");
    }

    /**
     * Listener cuando cambia el valor para país.
     *
     * @param e Evento de cambio de valor JSF
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void cambiarValorPais(ValueChangeEvent e) {
        try {
            Pais p = (Pais) e.getNewValue();
            JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);

            if (p != null) {
                if (p.getTieneDpto()) {
                    this.listaDepartamento = daoDepto.findEntity("Depto.findByColombia", null);

                    this.listaMunicipio = null;

                } else {
                    this.listaDepartamento = daoDepto.findEntity("Depto.findByExterior", null);

                    if (this.listaDepartamento != null && !this.listaDepartamento.isEmpty()) {
                        this.registro.setDeptoNacimientoInscrito(this.listaDepartamento.get(0));

                        this.actualizaListaMunicipios(p, this.listaDepartamento.get(0));
                    }
                }
            } else {
                this.listaDepartamento = null;
                this.listaMunicipio = null;
            }
            this.listaCorregimiento = null;
        } catch (Exception ex) {
            super.addMessage("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para departamento.
     *
     * @param e Evento de cambio de valor JSF
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void cambiarValorDepartamento(ValueChangeEvent e) {
        Depto d = (Depto) e.getNewValue();

        if (d != null) {
            this.actualizaListaMunicipios(this.registro.getPaisNacimientoInscrito(), d);
        } else {
            this.listaMunicipio = null;
        }
        this.listaCorregimiento = null;
    }

    /**
     * Listener cuando cambia el valor para departamento.
     *
     * @param e Evento de cambio de valor JSF
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void cambiarValorMunicipio(ValueChangeEvent e) {
        Mpio m = (Mpio) e.getNewValue();

        if (m != null) {
            this.actualizaListaCorregimientos(this.registro.getDeptoNacimientoInscrito(), m);
        } else {
            this.listaCorregimiento = null;
        }

    }

    /**
     * Método que actualiza el listado de departamentos a mostrar al usuario.
     *
     * @param pais objeto {@code Pais} con la información del país a donde
     * pertenecen los municipios a buscar.
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     *
     */
    public void actualizarListaDepartamentos(Pais pais) {

        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);

        if (pais != null) {
            if (pais.getTieneDpto()) {
                this.listaDepartamento = daoDepto.findQuery("Depto.findByColombia", null);
                this.listaMunicipio = null;
            } else {
                this.listaDepartamento = daoDepto.findQuery("Depto.findByExterior", null);
                if (this.listaDepartamento != null && !this.listaDepartamento.isEmpty()) {
                    this.registro.setDeptoNacimientoInscrito(this.listaDepartamento.get(0));
                    this.actualizaListaMunicipios(pais, this.listaDepartamento.get(0));
                }
            }
        } else {
            this.listaDepartamento = null;
            this.listaMunicipio = null;
        }
        this.listaCorregimiento = null;

    }

    /**
     * Método que actualiza el listado de municipios a mostrar al usuario.
     *
     * @param pais objeto {@code Pais} con la información del país a donde
     * pertenecen los municipios a buscar.
     * @param depto objeto {@code Depto} con la información del departamento a
     * donde pertenecen los municipios a buscar.
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private void actualizaListaMunicipios(Pais pais, Depto depto) {
        try {
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);

            HashMap<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("pais", pais);
            tipoDocumentosParam.put("depto", depto);

            this.listaMunicipio = daoMpio.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
        } catch (Exception ex) {
            super.addMessage("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Método que actualiza el listado de municipios a mostrar al usuario
     *
     * @param pais objeto {@code Pais} con la información del país a donde
     * pertenecen los municipios a buscar.
     * @param depto objeto {@code Depto} con la información del departamento a
     * donde pertenecen los municipios a buscar.
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private void actualizaListaCorregimientos(Depto depto, Mpio mpio) {
        try {
            JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);

            HashMap<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("depto", depto.getCodDepto());
            tipoDocumentosParam.put("mpio", mpio.getMpio());

            this.listaCorregimiento = daoCorreg.findEntity("Correg.findByIdDeptoMpio", tipoDocumentosParam);
        } catch (Exception ex) {
            super.addMessage("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Buscar registros en la tabla ANI por numero de documento (nuip) que
     * coincidan con unos codigos de vigencia
     *
     * @param numDoc El numero de documento a comparar comparar
     * @param inscrito Depermina si la consulta es sobre el inscrito
     * @return El registro ANI encontrado
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Ani buscarDocumentoAni(String numDoc, boolean inscrito) {
        Ani ani = null;
        try {
            Long.parseLong(numDoc);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        List<Integer> codigosVigencia = new ArrayList<Integer>();
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE")));
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")));
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE")));
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009")));
        if (inscrito == true) {
            codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA")));
        }
        String namedQuery = "Ani.findByNuip_CodigosVIGId";
        String[] parametros = {"aNINuip", "vIGIdCodigos"};
        Object[] valores = {Long.parseLong(numDoc), codigosVigencia};
        List<Ani> aniEncontrados = daoAni.findQuery(namedQuery, parametros, valores);
        if (aniEncontrados != null && !aniEncontrados.isEmpty()) {
            Ani aniEncontrado = aniEncontrados.get(0);
            return aniEncontrado;
        }
        return null;
    }

    /**
     * Buscar un registro en SircTI a partir del documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentidad
     * @return
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentidad) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentidad);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"CtrlPostExpedicionRCN.buscarDocumentoSircTI", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircTI;
    }

    /**
     * Valida si existe el serial en la tabla RCN
     *
     * @param numDoc Número de serial a buscar
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcn buscarSerialRCN(String numDoc) {
        Rcn rcn = null;
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class);
        String[] params = {"numeroDocIdentidadInscrito", "estadoProceso"};
        rcn = rcnDao.find("Rcn.findByNumeroDocIdentidadInscritoInEstado", params, numDoc, Arrays.asList(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")),
                new Estados(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"))));
        return rcn;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String numDocIdentidad) {
        SircRCNNuip sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            if (numDocIdentidad.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumericoInEstado",
                        new String[]{"nUIPNumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")));
            } else {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumericoInEstado",
                        new String[]{"nUIPAlfanumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")));
            }
        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentidad,
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"CtrlPostReemplazoRCN.buscarDocumentoSircRCNNuip", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     * 
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentidad) {
        SircRCNNip sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);

            sircRCN = sircRCNDao.find("SircRCNNip.findByNipInEstado",
                    new String[]{"nip", "estado"}, numDocIdentidad,
                    Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")));
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocIdentidad,
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"CtrlPostReemplazoRCN.buscarDocumentoSircRCNNip", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @return String con el nombre del municipio
     */
    public String buscarMpio(Integer codMunicipio) {
        String lugar = "";
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, codMunicipio);
        lugar += datosMpio != null ? datosMpio.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param codPais Código de pais
     * @param codDepto Código de departamento
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @return String con el nombre del municipio
     */
    public String buscarMpioColombia(Integer codPais, Short codDepto, Integer codMunicipio) {
        String lugar = "";
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "depto", "mpio"},
                codPais,
                codDepto,
                codMunicipio);
        lugar += datosMpio != null ? datosMpio.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del departamento mediante su
     * código.</p>
     *
     * @param codDepto Código del departamento del lugar a consultar.
     * @return String con el nombre del departamento
     */
    public String buscarDepto(Short codDepto) {
        String lugar = "";
        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
        Depto datosDepto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, codDepto);
        lugar += datosDepto != null ? datosDepto.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del país a partir de su código.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return String con el nombre el país
     */
    public String buscarPais(Integer codPais) {
        String lugar = "";
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, codPais);
        lugar += datosPais != null ? datosPais.getDescripcion() : " ";
        return lugar;
    }

    /**
     * Método para convertir una cadena en una lista de enteros
     *
     * @param cadena Cadena de caracteres separados por coma
     * @return Liste de enteros
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public List<Integer> arrayEnteros(String cadena) {
        String[] cadenaStr = cadena.split(",");
        List<Integer> cadenaInt = new ArrayList<Integer>();
        for (String cadenaStr1 : cadenaStr) {
            cadenaInt.add(Integer.parseInt(cadenaStr1));
        }
        return cadenaInt;
    }

    /**
     * Completar con ceros a la izquierda la cadena de texto
     *
     * @param cadena Cadena a completar
     * @param largo Longitud de la cadena
     * @return Cadena rellena de ceros
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public String completarCeros(String cadena, Integer largo) {
        String salida = "";
        if (cadena.length() >= largo) {
            return cadena;
        }
        for (int i = 0; i < largo - cadena.length(); i++) {
            salida = salida + "0";
        }
        return salida + cadena;
    }

    /**
     * Método para validar la consistencia de un número de identificación
     *
     * @param numdoc número de doucmento a analizar
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    private Integer validarNumDoc(String numDoc) {
        Integer tipoDoc = 0;
        //validar NUIP alfanumerico
        if (!numDoc.matches("\\d+")) {
            tipoDoc = 1;
            if (numDoc.length() != 10) {
                //observacion
                return tipoDoc;

            }

            //validar si los tres primeros caracteres corresponden a oficina
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class
            );
            Oficina o = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, numDoc.substring(0, 3));

            if (o == null) {
                //observacion
                return tipoDoc;
            }

            //validar consecutivo
            if (!numDoc.substring(
                    3, 10).matches("\\d+")) {
                //observacion
                return tipoDoc;
            }

            if (Integer.parseInt(numDoc.substring(3, 10)) < 30000) {
                //observacion
                return tipoDoc;
            }

        }

        //validar nuip numerico
        if (numDoc.matches("\\d+")) {
            if (numDoc.length() <= 9) {
                tipoDoc = 2;
                if (!claseDocPost.getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                    //observacion
                    return tipoDoc;
                }
            }

            if (numDoc.length() == 10) {
                tipoDoc = 2;
                return tipoDoc;
            }

            if (numDoc.length() == 11) {
                tipoDoc = 3;
                Date d = DateOperations.getFecha(numDoc.substring(0, 8), "yyyyMMdd");
                if (d == null) {
                    //observacion
                    return tipoDoc;
                }

            }

            if (numDoc.length() >= 11) {
                //observacion
                tipoDoc = 3;
                return tipoDoc;
            }
        }

        return tipoDoc;
    }

    /**
     * Método para redirigir la aplicación a la edición de seriales
     */
    public void redirigirAEdicionDeSeriales() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        try {
            ec.redirect("/srcw/edicionRegistroCivil.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(CtrlPostReemplazoRCN.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.edicion");
        }
    }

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
     * Setter de Variable para definir el estado del proceso
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Getter de Variable para definir el estado del proceso
     *
     * @return
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Pestaña actal del formulario
     *
     * @return pestanaActual
     */
    public Integer getPestanaActual() {
        return pestanaActual;
    }

    /**
     * Pestaña actal del formulario
     *
     * @param pestanaActual Pestaña actual
     */
    public void setPestanaActual(Integer pestanaActual) {
        this.pestanaActual = pestanaActual;
    }

    /**
     * Establece sila búsqueda de registros es por serial
     *
     * @return buscaPorSerial
     */
    public boolean isBuscaPorSerial() {
        return buscaPorSerial;
    }

    /**
     * Establece sila búsqueda de registros es por serial
     *
     * @param buscaPorSerial Busca por serial
     */
    public void setBuscaPorSerial(boolean buscaPorSerial) {
        this.buscaPorSerial = buscaPorSerial;
    }

    /**
     * Lista de sexo disponible para el usuario
     *
     * @return Lista de objeto Sexo
     */
    public List<Sexo> getListaSexo() {
        return listaSexo;
    }

    /**
     * Lista de sexo disponible para el usuario
     *
     * @param listaSexo Lista de objeto seso
     */
    public void setListaSexo(List<Sexo> listaSexo) {
        this.listaSexo = listaSexo;
    }

    /**
     * Primer apellido en búsqueda por tomo y folio
     *
     * @return Primer apellido
     */
    public String getTfPrimerApellido() {
        return tfPrimerApellido;
    }

    /**
     * Primer apellido en búsqueda por tomo y folio
     *
     * @param tfPrimerApellido Primer apellido
     */
    public void setTfPrimerApellido(String tfPrimerApellido) {
        this.tfPrimerApellido = tfPrimerApellido.toUpperCase();
    }

    /**
     * Segundo apellido en búsqueda por tomo y folio
     *
     * @return Segundo apellido
     */
    public String getTfSegundoApellido() {
        return tfSegundoApellido;
    }

    /**
     * Segundo apellido en búsqueda por tomo y folio
     *
     * @param tfSegundoApellido Segundo apellido
     */
    public void setTfSegundoApellido(String tfSegundoApellido) {
        this.tfSegundoApellido = tfSegundoApellido.toUpperCase();
    }

    /**
     * Primer nombre en búsqueda por tomo y folio
     *
     * @return Primer nombre
     */
    public String getTfPrimerNombre() {
        return tfPrimerNombre;
    }

    /**
     * Primer nombre en búsqueda por tomo y folio
     *
     * @param tfPrimerNombre primer nombre
     */
    public void setTfPrimerNombre(String tfPrimerNombre) {
        this.tfPrimerNombre = tfPrimerNombre.toUpperCase();
    }

    /**
     * Segundo nombre en búsqueda de tomo y folio
     *
     * @return Segundo nombre
     */
    public String getTfSegundoNombre() {
        return tfSegundoNombre;
    }

    /**
     * Segundo nombre en búsqueda de tomo y folio
     *
     * @param tfSegundoNombre Segundo nombre
     */
    public void setTfSegundoNombre(String tfSegundoNombre) {
        this.tfSegundoNombre = tfSegundoNombre.toUpperCase();
    }

    /**
     * Fecha de nacimiento en búsqueda de tomo y folio
     *
     * @return Fecha de nacimiento
     */
    public Date getTfFecNacimiento() {
        return tfFecNacimiento;
    }

    /**
     * Fecha de nacimiento en búsqueda de tomo y folio
     *
     * @param tfFecNacimiento Fecha de nacimiento
     */
    public void setTfFecNacimiento(Date tfFecNacimiento) {
        this.tfFecNacimiento = tfFecNacimiento;
    }

    /**
     * Sexo en búsqueda de tomo y folio
     *
     * @return Sexo
     */
    public Sexo getTfSexo() {
        return tfSexo;
    }

    /**
     * Sexo en búsqueda de tomo y folio
     *
     * @param tfSexo Sexo
     */
    public void setTfSexo(Sexo tfSexo) {
        this.tfSexo = tfSexo;
    }

    /**
     * Objeto que determina la oficina seleccionada
     *
     * @return Oficina seleccionada
     */
    public EspecificarOficinaBean getEspecificarOficinaBean() {
        return especificarOficinaBean;
    }

    /**
     * Objeto que determina la oficina seleccionada
     *
     * @param especificarOficinaBean Oficina seleccionada
     */
    public void setEspecificarOficinaBean(EspecificarOficinaBean especificarOficinaBean) {
        this.especificarOficinaBean = especificarOficinaBean;
    }

    public NotasBean getNotasBean() {
        return notasBean;
    }

    public void setNotasBean(NotasBean notasBean) {
        this.notasBean = notasBean;
    }

    /**
     * Oficina en búsqueda de tomo y folio
     *
     * @return Oficina
     */
    public Oficina getTfOficina() {
        return tfOficina;
    }

    /**
     * Oficina en búsqueda de tomo y folio
     *
     * @param tfOficina Oficina
     */
    public void setTfOficina(Oficina tfOficina) {
        this.tfOficina = tfOficina;
    }

    /**
     * Lista de registros encontrados en la consulta por serial o tomo y folio
     *
     * @return Registros RCN
     */
    public List<ConsultaRCN> getConsultaRCN() {
        return consultaRCN;
    }

    /**
     * Lista de registros encontrados en la consulta por serial o tomo y folio
     *
     * @param consultaRCN Registros RCN
     */
    public void setConsultaRCN(List<ConsultaRCN> consultaRCN) {
        this.consultaRCN = consultaRCN;
    }

    /**
     * Registro seleccionado para reemplazar
     *
     * @return Registro RCN
     */
    public ConsultaRCN getRegistroReemplazar() {
        return registroReemplazar;
    }

    /**
     * Registro seleccionado para reemplazar
     *
     * @param registroReemplazar Registro RCN
     */
    public void setRegistroReemplazar(ConsultaRCN registroReemplazar) {
        this.registroReemplazar = registroReemplazar;
    }

    /**
     * Serial en búsqueda por serial
     *
     * @return Serial
     */
    public String getSerialS() {
        return serialS;
    }

    /**
     * Serial en búsqueda por serial
     *
     * @param serialS Serial
     */
    public void setSerialS(String serialS) {
        this.serialS = serialS;
    }

    /**
     * Fecha de inscripción en búsqueda por serial
     *
     * @return Fecha de inscripciñon
     */
    public FechaInvalidaDataModel getFecInscripcionS() {
        return fecInscripcionS;
    }

    /**
     * Fecha de inscripción en búsqueda por serial
     *
     * @param fecInscripcionS Fecha de inscripción
     */
    public void setFecInscripcionS(FechaInvalidaDataModel fecInscripcionS) {
        this.fecInscripcionS = fecInscripcionS;
    }

    /**
     * Nuevo serial para el registro
     *
     * @return Serial
     */
    public String getSerialPost() {
        return serialPost;
    }

    /**
     * Nuevo serial para el registro
     *
     * @param serialPost Serial
     */
    public void setSerialPost(String serialPost) {
        this.serialPost = serialPost;
    }

    /**
     * Nueva fecha para el registro
     *
     * @return Fecha de inscripción
     */
    public FechaInvalidaDataModel getFechaInscPost() {
        return fechaInscPost;
    }

    /**
     * Nueva fecha para el registro
     *
     * @param fechaInscPost Fecha de inscripción
     */
    public void setFechaInscPost(FechaInvalidaDataModel fechaInscPost) {
        this.fechaInscPost = fechaInscPost;
    }

    /**
     * Lista clase de documentos
     *
     * @return
     */
    public List<ClaseDoc> getListaClaseDocPost() {
        return listaClaseDocPost;
    }

    /**
     * Lista clase de documentos
     *
     * @param listaClaseDocPost
     */
    public void setListaClaseDocPost(List<ClaseDoc> listaClaseDocPost) {
        this.listaClaseDocPost = listaClaseDocPost;
    }

    /**
     * Clase de documento inscrito
     *
     * @return ClaseDoc
     */
    public ClaseDoc getClaseDocPost() {
        return claseDocPost;
    }

    /**
     * Clase de documento inscrito
     *
     * @param claseDocPost
     */
    public void setClaseDocPost(ClaseDoc claseDocPost) {
        this.claseDocPost = claseDocPost;
    }

    /**
     * Nímero de documento inscrito
     *
     * @return Número de documento
     */
    public String getNumDocInscPost() {
        return numDocInscPost;
    }

    /**
     * Nímero de documento inscrito
     *
     * @param numDocInscPost
     */
    public void setNumDocInscPost(String numDocInscPost) {
        this.numDocInscPost = numDocInscPost;
    }

    /**
     * Dato para otro documento inscrito
     *
     * @return Otro documento para el inscrito
     */
    public String getOtroDocInscPost() {
        return otroDocInscPost;
    }

    /**
     * Dato para otro documento inscrito
     *
     * @param otroDocInscPost Otro documento para el inscrito
     */
    public void setOtroDocInscPost(String otroDocInscPost) {
        this.otroDocInscPost = otroDocInscPost;
    }

    /**
     * Oficina del registro a post grabar
     *
     * @return Código de la oficina
     */
    public Oficina getOficinaPost() {
        return oficinaPost;
    }

    /**
     * Oficina del registro a post grabar
     *
     * @param oficinaPost Código de la oficina
     */
    public void setOficinaPost(Oficina oficinaPost) {
        this.oficinaPost = oficinaPost;
    }

    /**
     * Registros coincidentes en serial y fecha a post grabar
     *
     * @return registros RCN
     */
    public List<ConsultaRCN> getConsultaRCNPost() {
        return consultaRCNPost;
    }

    /**
     * Registros coincidentes en serial y fecha a post grabar
     *
     * @param consultaRCNPost Registros RCN
     */
    public void setConsultaRCNPost(List<ConsultaRCN> consultaRCNPost) {
        this.consultaRCNPost = consultaRCNPost;
    }

    /**
     * Lista de tipos de documento antecedente
     *
     * @return TipoAntecedenteRCx
     */
    public List<TipoAntecedenteRCx> getListaTipoAntecedente() {
        return listaTipoAntecedente;
    }

    /**
     * Lista de tipos de documento antecedente
     *
     * @param listaTipoAntecedente TipoAntecedenteRCx
     */
    public void setListaTipoAntecedente(List<TipoAntecedenteRCx> listaTipoAntecedente) {
        this.listaTipoAntecedente = listaTipoAntecedente;
    }

    /**
     * Tipo Antecedente seleccionado
     *
     * @return Tipo antecedente
     */
    public String getTipoAntecedente() {
        return tipoAntecedente;
    }

    /**
     * Tipo Antecedente seleccionado
     *
     * @param tipoAntecedente tipo antecedente
     */
    public void setTipoAntecedente(String tipoAntecedente) {
        this.tipoAntecedente = tipoAntecedente;
    }

    /**
     * Lista de notas por antecedente
     *
     * @return Notas
     */
    public List<TipoAntecedenteNotaRCx> getListaTipoAntecedenteNota() {
        return listaTipoAntecedenteNota;
    }

    /**
     * Lista de notas por antecedente
     *
     * @param listaTipoAntecedenteNota Notas
     */
    public void setListaTipoAntecedenteNota(List<TipoAntecedenteNotaRCx> listaTipoAntecedenteNota) {
        this.listaTipoAntecedenteNota = listaTipoAntecedenteNota;
    }

    /**
     * Notas seleccionadas para el antecedente
     *
     * @return Notas
     */
    public List<TipoAntecedenteNotaRCx> getSeleccionTipoAntecedenteNota() {
        return seleccionTipoAntecedenteNota;
    }

    /**
     * Notas seleccionadas para el antecedente
     *
     * @param seleccionTipoAntecedenteNota Notas
     */
    public void setSeleccionTipoAntecedenteNota(List<TipoAntecedenteNotaRCx> seleccionTipoAntecedenteNota) {
        this.seleccionTipoAntecedenteNota = seleccionTipoAntecedenteNota;
    }

    /**
     * Nuevo registro RCN a grabar
     *
     * @return Objeto RCN
     */
    public Rcn getRegistro() {
        return registro;
    }

    /**
     * Nuevo registro RCN a grabar
     *
     * @param registro Objeto RCN
     */
    public void setRegistro(Rcn registro) {
        this.registro = registro;
    }

    /**
     * Lista de partículas disponibles
     *
     * @return Lista de partículas
     */
    public List<Particula> getListaParticula() {
        return listaParticula;
    }

    /**
     * Lista de partículas disponibles
     *
     * @param listaParticula Lista de partículas
     */
    public void setListaParticula(List<Particula> listaParticula) {
        this.listaParticula = listaParticula;
    }

    /**
     * Mapa de observaciones disponibles para todos los campos
     *
     * @return Lista de observaciones
     */
    public HashMap<String, List<ObservacionesRCN>> getListaObservacionesCampo() {
        return ListaObservacionesCampo;
    }

    /**
     * Mapa de observaciones disponibles para todos los campos
     *
     * @param ListaObservacionesCampo Lista de observaciones
     */
    public void setListaObservacionesCampo(HashMap<String, List<ObservacionesRCN>> ListaObservacionesCampo) {
        this.ListaObservacionesCampo = ListaObservacionesCampo;
    }

    /**
     * Mapa de observaciones disponibles para todos los campos
     *
     * @return Lista de observaciones
     */
    public HashMap<String, List<ObservacionesRCN>> getSeleccionObservacionesCampo() {
        return seleccionObservacionesCampo;
    }

    /**
     * Observaciones seleccionadas por campo
     *
     * @param seleccionObservacionesCampo Lista de observaciones
     */
    public void setSeleccionObservacionesCampo(HashMap<String, List<ObservacionesRCN>> seleccionObservacionesCampo) {
        this.seleccionObservacionesCampo = seleccionObservacionesCampo;
    }

    /**
     * Observaciones seleccionadas por campo
     *
     * @return Lista de observaciones
     */
    public HashMap<String, List<ObservacionesRCN>> getSistemaObservacionesCampo() {
        return sistemaObservacionesCampo;
    }

    /**
     * Lista de observaciones asignadas por el sistema a cada campo
     *
     * @param sistemaObservacionesCampo Lista de observaciones
     */
    public void setSistemaObservacionesCampo(HashMap<String, List<ObservacionesRCN>> sistemaObservacionesCampo) {
        this.sistemaObservacionesCampo = sistemaObservacionesCampo;
    }

    /**
     * Lista de observaciones asignadas por el sistema a cada campo
     *
     * @return Lista de observaciones
     */
    public String getCampoActual() {
        return campoActual;
    }

    /**
     * Campo actual selecionado para aplicar observaciones
     *
     * @param campoActual Campo del formulario
     */
    public void setCampoActual(String campoActual) {
        this.campoActual = campoActual;
    }

    /**
     * Lista de opbservaciones para presentar en el campo actual
     *
     * @return Lista de observaciones
     */
    public List<ObservacionesRCN> getObservacionesActual() {
        return observacionesActual;
    }

    /**
     * Lista de opbservaciones para presentar en el campo actual
     *
     * @param observacionesActual Lista de observaciones
     */
    public void setObservacionesActual(List<ObservacionesRCN> observacionesActual) {
        this.observacionesActual = observacionesActual;
    }

    /**
     * Código del grupo sanguineo
     *
     * @return Código
     */
    public String getCodGrupoSang() {
        return codGrupoSang;
    }

    /**
     * Código del grupo sanguineo
     *
     * @param codGrupoSang Código
     */
    public void setCodGrupoSang(String codGrupoSang) {
        this.codGrupoSang = codGrupoSang;
    }

    /**
     * Código del factor RH
     *
     * @return facor RG
     */
    public String getFactorRh() {
        return factorRh;
    }

    /**
     * Código del factor RH
     *
     * @param factorRh
     */
    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    /**
     * Lista de tipo de filiación
     *
     * @return Lista
     */
    public List<TipoFiliacion> getListaTipoFiliacion() {
        return listaTipoFiliacion;
    }

    /**
     * Lista de tipo de filiación
     *
     * @param listaTipoFiliacion
     */
    public void setListaTipoFiliacion(List<TipoFiliacion> listaTipoFiliacion) {
        this.listaTipoFiliacion = listaTipoFiliacion;
    }

    /**
     * Lista de paises
     *
     * @return Lista
     */
    public List<Pais> getListaPais() {
        return listaPais;
    }

    /**
     * Lista de paises
     *
     * @param listaPais
     */
    public void setListaPais(List<Pais> listaPais) {
        this.listaPais = listaPais;
    }

    /**
     * Lista de departamentos
     *
     * @return
     */
    public List<Depto> getListaDepartamento() {
        return listaDepartamento;
    }

    /**
     * Lista de departamentos
     *
     * @param listaDepartamento
     */
    public void setListaDepartamento(List<Depto> listaDepartamento) {
        this.listaDepartamento = listaDepartamento;
    }

    /**
     * Lista de municipios
     *
     * @return Lista
     */
    public List<Mpio> getListaMunicipio() {
        return listaMunicipio;
    }

    /**
     * Lista de municipios
     *
     * @param listaMunicipio
     */
    public void setListaMunicipio(List<Mpio> listaMunicipio) {
        this.listaMunicipio = listaMunicipio;
    }

    /**
     * Lista de corregimientos
     *
     * @return Lista
     */
    public List<Correg> getListaCorregimiento() {
        return listaCorregimiento;
    }

    /**
     * Lista de corregimientos
     *
     * @param listaCorregimiento
     */
    public void setListaCorregimiento(List<Correg> listaCorregimiento) {
        this.listaCorregimiento = listaCorregimiento;
    }

    /**
     * Lista de clases de documento para el padre
     *
     * @return Lista
     */
    public List<ClaseDoc> getListaClaseDocPadre() {
        return listaClaseDocPadre;
    }

    /**
     * Lista de clases de documento para el padre
     *
     * @param listaClaseDocPadre
     */
    public void setListaClaseDocPadre(List<ClaseDoc> listaClaseDocPadre) {
        this.listaClaseDocPadre = listaClaseDocPadre;
    }

    /**
     * Lista de clases de documento para el testigo 1
     *
     * @return Lista
     */
    public List<ClaseDoc> getListaClaseDocTestigo1() {
        return listaClaseDocTestigo1;
    }

    /**
     * Lista de clases de documento para el testigo 1
     *
     * @param listaClaseDocTestigo1
     */
    public void setListaClaseDocTestigo1(List<ClaseDoc> listaClaseDocTestigo1) {
        this.listaClaseDocTestigo1 = listaClaseDocTestigo1;
    }

    /**
     * Lista de clases de documento para el declarante
     *
     * @return Lista
     */
    public List<ClaseDoc> getListaClaseDocDenunciante() {
        return listaClaseDocDenunciante;
    }

    /**
     * Lista de clases de documento para el declarante
     *
     * @param listaClaseDocDenunciante
     */
    public void setListaClaseDocDenunciante(List<ClaseDoc> listaClaseDocDenunciante) {
        this.listaClaseDocDenunciante = listaClaseDocDenunciante;
    }

    /**
     * Lista de clases de documento para el testigo 2
     *
     * @return Lista
     */
    public List<ClaseDoc> getListaClaseDocTestigo2() {
        return listaClaseDocTestigo2;
    }

    /**
     * Lista de clases de documento para el testigo 2
     *
     * @param listaClaseDocTestigo2
     */
    public void setListaClaseDocTestigo2(List<ClaseDoc> listaClaseDocTestigo2) {
        this.listaClaseDocTestigo2 = listaClaseDocTestigo2;
    }

    /**
     * Lista de tipos de declarante jurídico
     *
     * @return Lista
     */
    public List<TipoDeclaranteJuridico> getListaTipoDeclaranteJuridico() {
        return listaTipoDeclaranteJuridico;
    }

    /**
     * Lista de tipos de declarante jurídico
     *
     * @param listaTipoDeclaranteJuridico
     */
    public void setListaTipoDeclaranteJuridico(List<TipoDeclaranteJuridico> listaTipoDeclaranteJuridico) {
        this.listaTipoDeclaranteJuridico = listaTipoDeclaranteJuridico;
    }

    /**
     * Lista de notas aplicables al registro
     *
     * @return Lista
     */
    public List<Notas> getListaNotas() {
        return listaNotas;
    }

    /**
     * Lista de notas aplicables al registro
     *
     * @param listaNotas
     */
    public void setListaNotas(List<Notas> listaNotas) {
        this.listaNotas = listaNotas;
    }

    /**
     * Lista de notas selecionadas para el registro
     *
     * @return Lista
     */
    public List<Notas> getSeleccionNotas() {
        return seleccionNotas;
    }

    /**
     * Lista de notas selecionadas para el registro
     *
     * @param seleccionNotas
     */
    public void setSeleccionNotas(List<Notas> seleccionNotas) {
        this.seleccionNotas = seleccionNotas;
    }

    /**
     * Lista de notas selecionadas para el registro
     *
     * @return Lista
     */
    public List<Notas> getListaNotasActual() {
        return listaNotasActual;
    }

    /**
     * Lista de notas selecionadas para el registro
     *
     * @param listaNotasActual
     */
    public void setListaNotasActual(List<Notas> listaNotasActual) {
        this.listaNotasActual = listaNotasActual;
    }

    /**
     * Firma del declarante
     *
     * @return Existe firma del declarante
     */
    public boolean isFirmaDec() {
        return firmaDec;
    }

    /**
     * Firma del declarante
     *
     * @param firmaDec
     */
    public void setFirmaDec(boolean firmaDec) {
        this.firmaDec = firmaDec;
    }

    /**
     * Firma del funcionario
     *
     * @return Existe Firma del funcionario
     *
     */
    public boolean isFirmaFunRec() {
        return firmaFunRec;
    }

    /**
     * Firma del funcionario
     *
     * @param firmaFunRec
     */
    public void setFirmaFunRec(boolean firmaFunRec) {
        this.firmaFunRec = firmaFunRec;
    }

    /**
     * Firma del funcionario de registro
     *
     * @return existe firma del funcionario
     */
    public boolean isFirmaFunReg() {
        return firmaFunReg;
    }

    /**
     * Firma del funcionario de registro
     *
     * @param firmaFunReg
     */
    public void setFirmaFunReg(boolean firmaFunReg) {
        this.firmaFunReg = firmaFunReg;
    }

    /**
     * Firma de los padres
     *
     * @return Existe rirma de los padres
     */
    public boolean isFirmaPadres() {
        return firmaPadres;
    }

    /**
     * Firma de los padres
     *
     * @param firmaPadres
     */
    public void setFirmaPadres(boolean firmaPadres) {
        this.firmaPadres = firmaPadres;
    }

    /**
     * Firma válida en las notas
     *
     * @return Existe rirma válida en las notas
     */
    public boolean isFirmaValida() {
        return firmaValida;
    }

    /**
     * Firma válida en las notas
     *
     * @param firmaValida
     */
    public void setFirmaValida(boolean firmaValida) {
        this.firmaValida = firmaValida;
    }

    /**
     * Fecha inválida para el nacimiento del inscrito
     *
     * @return
     */
    public FechaInvalidaDataModel getFechaNacimientoInscrito() {
        return fechaNacimientoInscrito;
    }

    /**
     * Fecha inválida para el nacimiento del inscrito
     *
     * @param fechaNacimientoInscrito
     */
    public void setFechaNacimientoInscrito(FechaInvalidaDataModel fechaNacimientoInscrito) {
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
    }

    /**
     * Descripción del doucmento antecedente
     *
     * @return
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }

    /**
     * Descripción del doucmento antecedente
     *
     * @param descripcionAntecedente
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }

    /**
     * Descripción del declarante
     *
     * @return
     */
    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }

    /**
     * Descripción del declarante
     *
     * @param descripcionDeclarante
     */
    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }

    /**
     * Lista de grupos sanguñineos
     *
     * @return Lista
     */
    public List<String> getListaGrupoSang() {
        return listaGrupoSang;
    }

    /**
     * Lista de grupos sanguñineos
     *
     * @param listaGrupoSang
     */
    public void setListaGrupoSang(List<String> listaGrupoSang) {
        this.listaGrupoSang = listaGrupoSang;
    }

    /**
     * Lista de factor RH
     *
     * @return Lista
     */
    public List<String> getListaFactorRh() {
        return listaFactorRh;
    }

    /**
     * Lista de factor RH
     *
     * @param listaFactorRh
     */
    public void setListaFactorRh(List<String> listaFactorRh) {
        this.listaFactorRh = listaFactorRh;
    }

    public boolean isModRegistro() {
        return modRegistro;
    }

    public void setModRegistro(boolean modRegistro) {
        this.modRegistro = modRegistro;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    public List<ClaseDoc> getListaClaseDocMadre() {
        return listaClaseDocMadre;
    }

    public void setListaClaseDocMadre(List<ClaseDoc> listaClaseDocMadre) {
        this.listaClaseDocMadre = listaClaseDocMadre;
    }

    /**
     * Metodo creado durante la adaptación de la aplicacion al uso del web
     * service para RCN. Recibe el resultado de la consulta y el valor de la
     * variable contar. Se trata de mantener la estructura del codigo que se ha
     * venido usando.
     *
     * <P>
     * 25-09-2017
     * <p>
     * @param sircRCNNuip
     * @param contar
     * @param post si es true agrega los registros a consultaRCNPost en caso
     * contario los agrega a consultaRCN
     * @return
     * @Author Jose Polo
     */
    private int agregarResultadoSircRCNNuipAConsultaRCN(List<SircRCNNuip> sircRCNNuip, int contar, boolean post) {
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
        for (int i = 0; i < sircRCNNuip.size(); i++) {
            contar++;
            Oficina o = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, sircRCNNuip.get(i).getCodOficina());
            String descOfi = o != null ? o.getCodOficina() + " - " + o.getDescripcion() : "";
            String lugNac = "";
            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
            Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.get(i).getPaisNacimiento());
            if (pais != null) {
                if (pais.getTieneDpto()) {
                    lugNac += buscarMpioColombia(sircRCNNuip.get(i).getPaisNacimiento(), sircRCNNuip.get(i).getDeptoNacimiento(), sircRCNNuip.get(i).getMpioNacimiento()) + "/";
                } else {
                    lugNac += sircRCNNuip.get(i).getMpioNacimiento() != null ? buscarMpio(sircRCNNuip.get(i).getMpioNacimiento()) + "/" : "/";
                }
            } else {
                lugNac += sircRCNNuip.get(i).getMpioNacimiento() != null ? buscarMpio(sircRCNNuip.get(i).getMpioNacimiento()) + "/" : "/";
            }
            lugNac += sircRCNNuip.get(i).getDeptoNacimiento() != null ? buscarDepto(sircRCNNuip.get(i).getDeptoNacimiento()) + "/" : "/";
            lugNac += sircRCNNuip.get(i).getPaisNacimiento() != null ? buscarPais(sircRCNNuip.get(i).getPaisNacimiento()) : "";
            ConsultaRCN consultaRCNLocal = new ConsultaRCN(contar,
                    0,
                    sircRCNNuip.get(i).getSerial(),
                    sircRCNNuip.get(i).getFechaInscripcion(),
                    "",
                    sircRCNNuip.get(i).getFechaNacimiento(),
                    sircRCNNuip.get(i).getSexo(),
                    sircRCNNuip.get(i).getNUIPNumerico(),
                    sircRCNNuip.get(i).getClaseDoc(),
                    sircRCNNuip.get(i).getApellido1(),
                    sircRCNNuip.get(i).getApellido2(),
                    sircRCNNuip.get(i).getNombre1(),
                    sircRCNNuip.get(i).getNombre2(),
                    "",
                    sircRCNNuip.get(i).getFechaNacimiento(),
                    0,
                    0,
                    "",
                    "SIRC - vrcn",
                    "SIRC",
                    descOfi,
                    lugNac,
                    null,
                    sircRCNNuip.get(i),
                    null);
            if (post) {
                consultaRCNPost.add(consultaRCNLocal);
            } else {
                consultaRCN.add(consultaRCNLocal);
            }
        }
        return contar;
    }

    /**
     * Metodo creado durante la adaptación de la aplicacion al uso del web
     * service para RCN. Recibe el resultado de la consulta y el valor de la
     * variable contar. Se trata de mantener la estructura del codigo que se ha
     * venido usando.
     *
     * <P>
     * 25-09-2017
     * <p>
     * @param sircRCNNip
     * @param contar
     * @param post si es true agrega los registros a consultaRCNPost en caso
     * contario los agrega a consultaRCN
     * @return
     * @Author Jose Polo
     */
    private Integer agregarResultadoSircRCNNipAConsultaRCN(List<SircRCNNip> sircRCNNip, Integer contar, boolean post) {
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
        for (int i = 0; i < sircRCNNip.size(); i++) {
            contar++;
            Oficina o = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, sircRCNNip.get(i).getCodOficina());
            String descOfi = o != null ? o.getCodOficina() + " - " + o.getDescripcion() : "";
            String lugNac = "";
            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
            Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.get(i).getPaisNacimiento());
            if (pais != null) {
                if (pais.getTieneDpto()) {
                    lugNac += buscarMpioColombia(sircRCNNip.get(i).getPaisNacimiento(), sircRCNNip.get(i).getDeptoNacimiento(), sircRCNNip.get(i).getMpioNacimiento()) + "/";
                } else {
                    lugNac += sircRCNNip.get(i).getMpioNacimiento() != null ? buscarMpio(sircRCNNip.get(i).getMpioNacimiento()) + "/" : "/";
                }
            } else {
                lugNac += sircRCNNip.get(i).getMpioNacimiento() != null ? buscarMpio(sircRCNNip.get(i).getMpioNacimiento()) + "/" : "/";
            }
            lugNac += sircRCNNip.get(i).getDeptoNacimiento() != null ? buscarDepto(sircRCNNip.get(i).getDeptoNacimiento()) + "/" : "/";
            lugNac += sircRCNNip.get(i).getPaisNacimiento() != null ? buscarPais(sircRCNNip.get(i).getPaisNacimiento()) : "";
            ConsultaRCN consultaRCNLocal = new ConsultaRCN(contar,
                    0,
                    sircRCNNip.get(i).getSerial(),
                    sircRCNNip.get(i).getFechaInscripcion(),
                    "",
                    sircRCNNip.get(i).getFechaNacimiento(),
                    sircRCNNip.get(i).getSexo(),
                    sircRCNNip.get(i).getNip(),
                    sircRCNNip.get(i).getClaseDoc(),
                    sircRCNNip.get(i).getApellido1(),
                    sircRCNNip.get(i).getApellido2(),
                    sircRCNNip.get(i).getNombre1(),
                    sircRCNNip.get(i).getNombre2(),
                    "",
                    sircRCNNip.get(i).getFechaNacimiento(),
                    0,
                    0,
                    "",
                    "SIRC - vniprcn",
                    "SIRC",
                    descOfi,
                    lugNac,
                    null,
                    null,
                    sircRCNNip.get(i));
            if (post) {
                consultaRCNPost.add(consultaRCNLocal);
            } else {
                consultaRCN.add(consultaRCNLocal);
            }
        }
        return contar;
    }
}
