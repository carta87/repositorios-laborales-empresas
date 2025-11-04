/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBean;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.VniprcnDao;
import co.gov.rnec.srcw.dataaccess.dao.VrcnDao;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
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
import co.gov.rnec.srcw.model.RangosNUIP;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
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
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.getListaEstadosValidosWS;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * <p>Clase usada para el manejo de los proceso relacionados con el caso de uso
 * post expedir RCN
 * <br>Fecha de creación: 25-05-2015</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el método {@link #agregarResultadosircRCNNipAConsultaRCN(java.util.List, int) agregarResultadosircRCNNipAConsultaRCN}</li>
 * </ul>
 * <p>José Polo - 2017-11-08.</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el método {@link #agregarResultadosircRCNNuipAConsultaRCN(java.util.List, int) agregarResultadosircRCNNuipAConsultaRCN}</li>
 * </ul>
 * <p>José Polo - 2017-09-22.</p>
 * 
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlPostExpedicionRCN extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlPostExpedicionRCN.class.getName());
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    private static final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    private static final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");
    private static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private static final String SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    private static final String ORIGEN_TOMO_Y_FOLIO = PropertyGetter.getConfigProperty("ORIGEN_TOMO_Y_FOLIO");
    private static final String OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    private static final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
    private static final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");
    private static final String OTRO = PropertyGetter.getConfigProperty("OTRO");
    private static final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    private static final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");
    private static final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    private static final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    private static final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");

    private String proceso;
    private boolean continuar = false;
    private Integer pestanaActual;
    private boolean estaEditando;

    private boolean buscaPorSerial;
    private Rcn registro;
    private FechaInvalidaDataModel fecInscripcion;
    private FechaInvalidaDataModel fechaNacimientoInscrito;
    private List<Sexo> listaSexo;
    private List<ClaseDoc> listaClaseDocPost;
    private List<ConsultaRCN> consultaRCN;

    private String campoActual = "";
    private List<ObservacionesRCN> observacionesActual;
    private HashMap<String, List<ObservacionesRCN>> ListaObservacionesCampo;
    private HashMap<String, List<ObservacionesRCN>> seleccionObservacionesCampo;
    private HashMap<String, List<ObservacionesRCN>> sistemaObservacionesCampo;

    private List<TipoAntecedenteRCx> listaTipoAntecedente;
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
    private List<ClaseDoc> listaClaseDocPadre;
    private List<ClaseDoc> listaClaseDocMadre;
    private List<ClaseDoc> listaClaseDocTestigo1;
    private List<ClaseDoc> listaClaseDocTestigo2;
    private List<ClaseDoc> listaClaseDocDenunciante;
    private Integer tomoMadre;
    private Integer folioMadre;
    private Integer tomoPadre;
    private Integer folioPadre;
    private List<TipoDeclaranteJuridico> listaTipoDeclaranteJuridico;
    private HashMap<String, String> original;
    private List<TipoAntecedenteNotaRCx> listaTipoAntecedenteNota;
    private List<Notas> listaNotas;
    private List<Notas> seleccionNotas;

    private String descripcionAntecedente;
    private String descripcionDeclarante;

    private boolean firmaDec = false;
    private boolean firmaFunRec = false;
    private boolean firmaFunReg = false;
    private boolean firmaPadres = false;
    private boolean firmaTestigo1 = false;
    private boolean firmaTestigo2 = false;
    private boolean existeDoble = false;

    private boolean edicionSerial = false;

    private Oficina oficina;
    private String usuario;

    private Rcn rcnTemp;

    @ManagedProperty(value = "#{especificarOficinaBean}")
    private EspecificarOficinaBean especificarOficinaBean;

    @ManagedProperty(value = "#{serialInternoBean}")
    private SerialInternoBean serialInternoBean;

    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;
    
    private String mensajeDobleIscripcion = "";
    
    private Boolean mostrarDlgDobleInscripcion = false;

    /**
     * Inicializar los atributos necesarios para el controlador funcione
     * correctamente
     *
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
     */
    @PostConstruct
    public void inicio() {
        this.buscaPorSerial = true;
        registro = new Rcn();
        JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
        listaSexo = jpaSexo.findQuery("Sexo.findAll", null);
        this.oficina = (Oficina) super.getFromSession("oficina");
        this.usuario = (String) super.getFromSession("login");
        inicializarObservaciones();
        listaClaseDocPost = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_IMPLICADO"));
        this.original = new HashMap<String, String>();
        fechaNacimientoInscrito = new FechaInvalidaDataModel();
        fecInscripcion = new FechaInvalidaDataModel();

        /*
         //simular edicion de serial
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

         //fin simular
         */
        if (edicionSerialesSessionBean.getRcxSeleccionado() != null
                && edicionSerialesSessionBean.getRcxSeleccionado().getRcn() != null) {
            estaEditando = true;
            inicializarEdicionSeriales();
        } else {
            this.proceso = "VL-1";
            estaEditando = false;
        }

    }

    /**
     * recuperar el id del registro a editar para cargar los datos en el
     * formulario
     *
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
     */
    public void inicializarEdicionSeriales() {
        registro = edicionSerialesSessionBean.getRcxSeleccionado().getRcn();
        if (registro != null) {
            this.edicionSerial = edicionSerialesSessionBean.isEstaEnEdicion();

            //Cargar fechas invalidas
            fecInscripcion.setFechaDate(registro.getFechaInscripcion() != null ? registro.getFechaInscripcion() : null);
            if (registro.getFechaInscripcionINV() != null && !registro.getFechaInscripcionINV().isEmpty()) {
                fecInscripcion.setFechaString(registro.getFechaInscripcionINV());
            } else {
                fecInscripcion.setFechaString(DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "dd/MM/yyyy"));
            }

            if (registro.getOrigenRegistroPost().equals(ORIGEN_TOMO_Y_FOLIO)) {
                this.buscaPorSerial = false;
            } else {
                this.buscaPorSerial = true;
            }

            //cargar oficina de registro 
            List<Oficina> listaOficinas = new ArrayList<Oficina>();
            listaOficinas.add(registro.getCodOficina());
            especificarOficinaBean.setOficinaDeRegistro(registro.getCodOficina());
            especificarOficinaBean.setOficinasFiltradas(listaOficinas);

            //actualizxr lista de notas
            cambiarDocAntecedente();
            seleccionNotas = new ArrayList<Notas>();
            seleccionNotas = NotaParser.stringToNotas(registro.getNotas());
            for (int i = 0; i < seleccionNotas.size(); i++) {
                //Obtener informacion de declarante y antecedente
                if (seleccionNotas.get(i).getCodNota().toString().equals(OTRO_COMENTARIO)
                        && seleccionNotas.get(i).getDescripcionUsuario().contains(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - ")) {
                    descripcionAntecedente = seleccionNotas.get(i).getDescripcionUsuario();
                    descripcionAntecedente = descripcionAntecedente.replaceAll(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - ", "");

                }
                if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_JURIDICO)) {
                    if (seleccionNotas.get(i).getCodNota().toString().equals(OTRO_COMENTARIO)
                            && seleccionNotas.get(i).getDescripcionUsuario().contains(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ")) {
                        descripcionDeclarante = seleccionNotas.get(i).getDescripcionUsuario();
                        descripcionDeclarante = descripcionDeclarante.replaceAll(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ", "");
                    }
                }

                //Reefrescar observación de notas y firmas 
                if (listaNotas != null) {
                    for (int j = 0; j < listaNotas.size(); j++) {
                        if (seleccionNotas.get(i).getCodNota().toString().equals(listaNotas.get(j).getCodNota().toString()) && listaNotas.get(j).getDescripcionUsuario() == null) {
                            listaNotas.get(j).setDescripcionUsuario(seleccionNotas.get(i).getDescripcionUsuario());
                            listaNotas.get(j).setTieneFirma(seleccionNotas.get(i).getTieneFirma());
                        }
                    }
                }
            }

            Iterator<Notas> recorrer = this.seleccionNotas.iterator();
            while (recorrer.hasNext()) {
                Notas seleccionNota = recorrer.next();
                if (seleccionNota.getCodNota().toString().equals(OTRO_COMENTARIO)
                        && seleccionNota.getDescripcionUsuario().contains(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - ")) {
                    recorrer.remove();
                } else if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_JURIDICO)) {
                    if (seleccionNota.getCodNota().toString().equals(OTRO_COMENTARIO)
                            && seleccionNota.getDescripcionUsuario().contains(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ")) {
                        recorrer.remove();
                    }
                }
            }

            rcnTemp = new Rcn();
            rcnTemp = registro.clone();
            //actualizar datos de implicados para validar inconsistencias
            actualizarDatosInscrito();
            actualizarDatosMadre();
            actualizarDatosPadre();
            if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_NATURAL)) {
                actualizarDatosDeclarante();
            }
            actualizarDatosTestigo1();
            actualizarDatosTestigo2();
            registro = rcnTemp;

            if (registro.getClaseDocIdentidadInscrito() == null) {
                registro.setClaseDocIdentidadInscrito(new ClaseDoc(SIN_INFORMACION));
            } else {
                if (listaClaseDocPost.indexOf(registro.getClaseDocIdentidadInscrito()) == -1) {
                    registro.setClaseDocIdentidadInscrito(new ClaseDoc(OTRO));
                }
            }

            fechaNacimientoInscrito.setFechaDate(registro.getFechaNacimientoInscrito() != null ? registro.getFechaNacimientoInscrito() : null);
            if (registro.getFechaNacimientoInscritoINV() != null && !registro.getFechaNacimientoInscritoINV().isEmpty()) {
                fechaNacimientoInscrito.setFechaString(registro.getFechaNacimientoInscritoINV());
            } else {
                fechaNacimientoInscrito.setFechaString(DateOperations.getFechaFormateada(registro.getFechaNacimientoInscrito(), "dd/MM/yyyy"));
            }
            if (registro.getGrupoSang() != null) {
                factorRh = registro.getGrupoSang().getGrupoSangPK().getFactorRh();
                codGrupoSang = registro.getGrupoSang().getGrupoSangPK().getGrupoSang();
                if (factorRh.isEmpty()) {
                    factorRh = " ";
                }
            }

            //cargar las observaciones 
            cargarObservaciones(edicionSerialesSessionBean.getObservacionesRCN());

            validarInicio();
        } else {
            this.proceso = "VL-1";
        }
        edicionSerialesSessionBean.setRcxSeleccionado(null);
    }

    /**
     * Método para validar la seleccion inicial del usuario
     *
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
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
     * Rrealizar la búsqueda de registros coincidentes con el registro civil a
     * expedir según los datos ingresados por el usuario, ya sea por serial o
     * tomo y folio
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
     * <p>Modificación:</p>
     * 
     * <p>Se añade la validacion del sexo.</p>
     * 
     * <p>José Polo - 2019-01-31.</p>
     *
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
     */
    public void buscarRegistro() {
        Query query;
        String consulta;
        Integer contar = 0;
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();

        consultaRCN = new ArrayList<ConsultaRCN>();

        //validar campos obligatorios
        if (this.buscaPorSerial == true) {
            continuar = true;
            if (registro.getSerial().isEmpty()) {
                super.addMessageDetails("form:serialPost", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaserial");
                continuar = false;
            }

            if (fecInscripcion.getFechaDate() == null && fecInscripcion.getFechaString().isEmpty()) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.fechainsinv");
                //onservacion
            }

            if (fecInscripcion.getFechaDate() != null) {
                if (fecInscripcion.getFechaDate().after(new Date())) {
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.fechainsmay");
                    //onservacion
                }
            }

            if (registro.getClaseDocIdentidadInscrito() == null) {
                super.addMessageDetails("form:claseDocPost", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasedoc");
                continuar = false;
            }

            if (registro.getClaseDocIdentidadInscrito() != null) {
                /*if (registro.getNumeroDocIdentidadInscrito().isEmpty() && !registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(SIN_INFORMACION)) {
                 super.addMessageDetails("form:numDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
                 "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdocpost");
                 continuar = false;
                 }*/
            }

            if (especificarOficinaBean.getOficinaDeRegistro() == null) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaoficina");
                continuar = false;
            }

            registro.setCodOficina(especificarOficinaBean.getOficinaDeRegistro());

            if (registro.getClaseDocIdentidadInscrito() != null && !registro.getNombreCompletoInscrito().isEmpty()) {
                if (!registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                        && !registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(SIN_INFORMACION)) {
                    if (registro.getOtroDocIdentidadInscrito().isEmpty()) {
                        super.addMessageDetails("form:otroDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
                                "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaotrodoc");
                        continuar = false;
                    }
                }
            }

            if (continuar == false) {
                return;
            }

            if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                    && !registro.getNombreCompletoInscrito().isEmpty()) {
                registro.setNumeroDocIdentidadInscrito(completarCeros(registro.getNumeroDocIdentidadInscrito(), 10));
            }

            //validar el doucmento del inscrito
            Integer tipoDoc = validarNumDoc(registro.getNumeroDocIdentidadInscrito());
            if (this.fecInscripcion.getFechaDate() != null) {
                if (fecInscripcion.getFechaDate().compareTo(DateOperations.getFecha("2004/03/01", "yyyy/MM/dd")) > 0 && tipoDoc != 2) {
                    super.addMessageDetails("form:numDocInscPost", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanuip");
                    return;
                }
            }
        } else {
            continuar = true;

            registro.setClaseDocIdentidadInscrito(new ClaseDoc(SIN_INFORMACION));

            if (fecInscripcion.getFechaDate() == null && fecInscripcion.getFechaString().isEmpty()) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.fechainsinv");
                //onservacion
            }

            if (fecInscripcion.getFechaDate() != null) {
                if (fecInscripcion.getFechaDate().after(new Date())) {
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.fechainsmay");
                    //onservacion
                }
            }

            if (fechaNacimientoInscrito.getFechaDate() == null && fechaNacimientoInscrito.getFechaString().isEmpty()) {
                super.addMessageDetails("form:tffechaNacimientoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltafecnac");
                continuar = false;
            }

            if (fechaNacimientoInscrito.getFechaDate() != null) {
                if (fechaNacimientoInscrito.getFechaDate().after(new Date())) {
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.fechanacmayor");
                    //onservacion
                }
            }

            if (registro.getPrimerApellidoInscrito().isEmpty()) {
                super.addMessageDetails("form:tfprimerApellidoInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltapriape");
                continuar = false;
            }

            if (registro.getSexo() == null) {
                super.addMessageDetails("form:tfSexo", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltasexoins");
                continuar = false;
            }
            
            if (registro.getPrimerNombreInscrito().isEmpty()) {
                super.addMessageDetails("form:tfprimerNombreInscrito", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaprinom");
                continuar = false;
            } //

            registro.setPrimerApellidoInscrito(registro.getPrimerApellidoInscrito().toUpperCase());
            registro.setPrimerNombreInscrito(registro.getPrimerNombreInscrito().toUpperCase());
            if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                registro.setSegundoNombreInscrito(registro.getSegundoNombreInscrito().toUpperCase());
            }

            if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                registro.setSegundoApellidoInscrito(registro.getSegundoApellidoInscrito().toUpperCase());
            }

            if (especificarOficinaBean.getOficinaDeRegistro() == null) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaoficina");
                continuar = false;
            }

            registro.setCodOficina(especificarOficinaBean.getOficinaDeRegistro());

            if (continuar == false) {
                return;
            }
            
            //INICIO HU-87
            // Se comenta la validación para permitir que el flujo continúe con 
            // el número de documento vacío.
            ////validar el documento del inscrito
            //Integer tipoDoc = validarNumDoc(registro.getNumeroDocIdentidadInscrito());
            //if (this.fecInscripcion.getFechaDate() != null) {
            //   if (fecInscripcion.getFechaDate().compareTo(DateOperations.getFecha("2004/03/01", "yyyy/MM/dd")) > 0 && tipoDoc != 2) {
            //     super.addMessageDetails("form:tfnumDocInsc", AbstractCtrl.MENSAJES_GLOBALES,
            //     "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanuip");
            //     return;
            //   }
            //}
            
            registro.setNumeroDocIdentidadInscrito("");
            //FIN HU-87
        }

        /**
        if (this.fecInscripcion.getFechaDate() != null && registro.getNumeroDocIdentidadInscrito() != null && !registro.getNumeroDocIdentidadInscrito().isEmpty() && registro.getCodOficina() != null) {
            if (registro.getCodOficina().getInicioAsignacionNuipNumero() != null) {
                if (!this.controlCupos(fecInscripcion.getFechaDate(), registro.getNumeroDocIdentidadInscrito(), registro.getCodOficina().getCodOficina())) {
                    return;
                }
            }
        }*/

        //Consulta sobre RCN
        consulta = "SELECT r FROM Rcn r WHERE ";
        if (this.buscaPorSerial == true) {
            consulta += " r.serial = :serial";
            if (this.fecInscripcion.getFechaDate() != null) {
                consulta += " AND r.fechaInscripcion = :fechaInscripcion";
            } else {
                consulta += " AND r.fechaInscripcionINV = :fechaInscripcion";
            }
            consulta += " AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito";
        } else {
            consulta += " r.estadoProceso IN (:estadoProceso)"
                    + " AND  r.primerApellidoInscrito = :primerApellidoInscrito"
                    + " AND r.primerNombreInscrito = :primerNombreInscrito"
                    + " AND r.codOficina = :codOficina";

            if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                consulta += " AND r.segundoNombreInscrito = :segundoNombreInscrito";
            }

            if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                consulta += " AND r.segundoApellidoInscrito = :segundoApellidoInscrito";
            }

            if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                consulta += " AND r.sexo = :sexo";
            }

            if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                consulta += " AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito";
            } else {
                if (!this.fechaNacimientoInscrito.getFechaString().isEmpty()) {
                    consulta += " AND r.fechaNacimientoInscritoINV = :fechaNacimientoInscrito";
                }
            }

        }

        if (edicionSerial == true) {
            consulta += " AND r.idRCN <> " + registro.getIdRCN();
        }

        query = em.createQuery(consulta);

        if (this.buscaPorSerial == true) {
            query.setParameter("serial", registro.getSerial());
            if (this.fecInscripcion.getFechaDate() != null) {
                query.setParameter("fechaInscripcion", fecInscripcion.getFechaDate());
            } else {
                query.setParameter("fechaInscripcion", fecInscripcion.getFechaString());
            }
            query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());
        } else {
            query.setParameter("estadoProceso", Arrays.asList(new Estados(ESTADO_AUTORIZADO),
                    new Estados(ESTADO_CONFIRMACION_GRABADO)));
            query.setParameter("primerApellidoInscrito", registro.getPrimerApellidoInscrito());
            query.setParameter("primerNombreInscrito", registro.getPrimerNombreInscrito());
            query.setParameter("codOficina", registro.getCodOficina());

            if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                query.setParameter("segundoNombreInscrito", registro.getSegundoNombreInscrito());
            }

            if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                query.setParameter("segundoApellidoInscrito", registro.getSegundoApellidoInscrito());
            }

            if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                query.setParameter("sexo", registro.getSexo());
            }

            if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                query.setParameter("fechaNacimientoInscrito", fechaNacimientoInscrito.getFechaDate());
            } else {
                if (!this.fechaNacimientoInscrito.getFechaString().isEmpty()) {
                    query.setParameter("fechaNacimientoInscrito", fechaNacimientoInscrito.getFechaString());
                }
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
                consultaRCN.add(new ConsultaRCN(contar,
                        rcn.get(i).getIdRCN(),
                        rcn.get(i).getSerial(),
                        rcn.get(i).getFechaInscripcion(),
                        rcn.get(i).getFechaInscripcionINV(),
                        rcn.get(i).getFechaNacimientoInscrito(),
                        rcn.get(i).getSexo() != null ? rcn.get(i).getSexo().getCodSexo() : "",
                        rcn.get(i).getNumeroDocIdentidadInscrito(),
                        rcn.get(i).getClaseDocIdentidadInscrito().getClaseDoc(),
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

        if (this.buscaPorSerial == false || (this.buscaPorSerial == true && this.fecInscripcion.getFechaDate() != null)) {

            //Consulta sobre SicrNuip
            List<SircRCNNuip> sircRCNNuip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
                em = jpaSircRCNNuip.getEntityManager();

                consulta = "SELECT r FROM SircRCNNuip r WHERE ";
                if (this.buscaPorSerial == true) {
                    consulta += " r.serial = :serial"
                            + " AND r.fechaInscripcion = :fechaInscripcion";
                    if (registro.getNumeroDocIdentidadInscrito().matches("\\d+")) {
                        consulta += " AND r.nUIPNumerico = :numeroDocIdentidadInscrito ";
                    } else {
                        consulta += " AND r.nUIPAlfanumerico = :numeroDocIdentidadInscrito ";
                    }
                } else {
                    consulta += " r.estado in (:estado)"
                            + " AND r.apellido1 = :primerApellidoInscrito"
                            + " AND r.nombre1 = :primerNombreInscrito"
                            + " AND r.codOficina = :codOficina";

                    if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                        consulta += " AND r.nombre2 = :segundoNombreInscrito";
                    }

                    if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                        consulta += " AND r.apellido2 = :segundoApellidoInscrito";
                    }

                    if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                        consulta += " AND r.sexo = :sexo";
                    }

                    if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                        consulta += " AND r.fechaNacimiento = :fechaNacimientoInscrito";
                    }
                }
                query = em.createQuery(consulta);

                if (this.buscaPorSerial == true) {
                    query.setParameter("serial", String.format("%010d", new BigInteger(registro.getSerial())));
                    query.setParameter("fechaInscripcion", fecInscripcion.getFechaDate());
                    query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());
                } else {
                    query.setParameter("estado", Arrays.asList(SIRC_ESTADO_VALIDO,
                            SIRC_ESTADO_REEMPLAZADO_VALIDO,
                            SIRC_ESTADO_ANOMALO_VALIDO,
                            SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                    query.setParameter("primerApellidoInscrito", registro.getPrimerApellidoInscrito());
                    query.setParameter("primerNombreInscrito", registro.getPrimerNombreInscrito());
                    query.setParameter("codOficina", registro.getCodOficina().getCodOficina());

                    if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                        query.setParameter("segundoNombreInscrito", registro.getSegundoNombreInscrito());
                    }

                    if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                        query.setParameter("segundoApellidoInscrito", registro.getSegundoApellidoInscrito());
                    }

                    if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                        query.setParameter("sexo", registro.getSexo().getCodSexo());
                    }

                    if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                        query.setParameter("fechaNacimientoInscrito", this.fechaNacimientoInscrito.getFechaDate());
                    }
                }

                if (!query.getResultList().isEmpty()) {
                    sircRCNNuip = (List<SircRCNNuip>) query.getResultList();
                    contar = agregarResultadosircRCNNuipAConsultaRCN(sircRCNNuip, contar);
                }
            } else {
                try {
                    if (this.buscaPorSerial == true) {

                        sircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(registro.getSerial(), fecInscripcion.getFechaDate(),
                                registro.getNumeroDocIdentidadInscrito());

                    } else {
                        sircRCNNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(registro.getCodOficina().getCodOficina(),
                                registro.getPrimerNombreInscrito(), registro.getSegundoNombreInscrito(),
                                registro.getPrimerApellidoInscrito(), registro.getSegundoApellidoInscrito(),
                                this.fechaNacimientoInscrito.getFechaDate(), registro.getSexo().getCodSexo(),
                                getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
                if (sircRCNNuip != null && !sircRCNNuip.isEmpty()) {
                    contar = agregarResultadosircRCNNuipAConsultaRCN(sircRCNNuip, contar);
                }
            }

            List<SircRCNNip> sircRCNNip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                em = jpaSircRCNNip.getEntityManager();
                //Consulta sobre SicrNip
                consulta = "SELECT r FROM SircRCNNip r WHERE ";
                if (this.buscaPorSerial == true) {
                    consulta += " r.serial = :serial"
                            + " AND r.fechaInscripcion = :fechaInscripcion";
                    consulta += " AND r.nip = :numeroDocIdentidadInscrito ";
                } else {
                    consulta += " r.estado in (:estado)"
                            + " AND r.apellido1 = :primerApellidoInscrito"
                            + " AND r.nombre1 = :primerNombreInscrito"
                            + " AND r.codOficina = :codOficina";

                    if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                        consulta += " AND r.nombre2 = :segundoNombreInscrito";
                    }

                    if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                        consulta += " AND r.apellido2 = :segundoApellidoInscrito";
                    }

                    if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                        consulta += " AND r.sexo = :sexo";
                    }

                    if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                        consulta += " AND r.fechaNacimiento = :fechaNacimientoInscrito";
                    }
                }

                query = em.createQuery(consulta);

                if (this.buscaPorSerial == true) {
                    query.setParameter("serial", String.format("%010d", Integer.parseInt(registro.getSerial())));
                    query.setParameter("fechaInscripcion", fecInscripcion.getFechaDate());
                    query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());
                } else {
                    query.setParameter("estado", Arrays.asList(SIRC_ESTADO_VALIDO,
                            SIRC_ESTADO_REEMPLAZADO_VALIDO,
                            SIRC_ESTADO_ANOMALO_VALIDO,
                            SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
                    query.setParameter("primerApellidoInscrito", registro.getPrimerApellidoInscrito());
                    query.setParameter("primerNombreInscrito", registro.getPrimerNombreInscrito());
                    query.setParameter("codOficina", registro.getCodOficina().getCodOficina());

                    if (registro.getSegundoNombreInscrito() != null && !registro.getSegundoNombreInscrito().isEmpty()) {
                        query.setParameter("segundoNombreInscrito", registro.getSegundoNombreInscrito());
                    }

                    if (registro.getSegundoApellidoInscrito() != null && !registro.getSegundoApellidoInscrito().isEmpty()) {
                        query.setParameter("segundoApellidoInscrito", registro.getSegundoApellidoInscrito());
                    }

                    if (registro.getSexo() != null && !registro.getSexo().getCodSexo().trim().isEmpty()) {
                        query.setParameter("sexo", registro.getSexo().getCodSexo());
                    }

                    if (this.fechaNacimientoInscrito.getFechaDate() != null) {
                        query.setParameter("fechaNacimientoInscrito", this.fechaNacimientoInscrito.getFechaDate());
                    }
                }

                if (!query.getResultList().isEmpty()) {
                    sircRCNNip = (List<SircRCNNip>) query.getResultList();
                    contar = agregarResultadosircRCNNipAConsultaRCN(sircRCNNip, contar);
                }
            } else {
                try {
                    if (this.buscaPorSerial == true) {
                        sircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialyNipSircRCNNip(registro.getSerial(), fecInscripcion.getFechaDate(),
                                registro.getNumeroDocIdentidadInscrito());
                    } else {
                        sircRCNNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(registro.getCodOficina().getCodOficina(),
                                registro.getPrimerNombreInscrito(), registro.getSegundoNombreInscrito(),
                                registro.getPrimerApellidoInscrito(), registro.getSegundoApellidoInscrito(),
                                this.fechaNacimientoInscrito.getFechaDate(), registro.getSexo().getCodSexo(),
                                getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
                if (sircRCNNip != null && !sircRCNNip.isEmpty()) {
                    contar = agregarResultadosircRCNNipAConsultaRCN(sircRCNNip, contar);
                }
            }
        }

        //Continuar on el proceso siguiente
        if (contar > 0) {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.yaexiste");
            if (this.buscaPorSerial == true) {
                this.proceso = "VL-5";
            } else {
                this.proceso = "VL-4";
            }
        } else {
            bucarRegistroPostGrabar();
        }
    }

    /**
     * Identificar si ya existe uno o más registro con los datos de
     * identificación del inscrito para advertir sobre la posible doble
     * inscripción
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
     * @author Leonardo Herrera Rojas Fecha 26-05-2015
     */
    public void bucarRegistroPostGrabar() {

        if (!registro.getNumeroDocIdentidadInscrito().isEmpty()) {
            //Buscar el registro por el número de inscrito
            Query query;
            String consulta;
            existeDoble = false;
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class
            );
            EntityManager em = jpaRcn.getEntityManager();

            //Consulta en RCN
            consulta = "SELECT r FROM Rcn r "
                    + " WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito";

            if (edicionSerial == true) {
                consulta += " AND r.idRCN <> " + registro.getIdRCN();
            }

            query = em.createQuery(consulta);

            query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());

            if (!query.getResultList().isEmpty()) {
                existeDoble = true;
            }

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
                em = jpaSircRCNNuip.getEntityManager();

                //Consulta sobre SicrNuip
                consulta = "SELECT r FROM SircRCNNuip r WHERE ";

                if (registro.getNumeroDocIdentidadInscrito().matches("\\d+")) {
                    consulta += "  r.nUIPNumerico = :numeroDocIdentidadInscrito ";
                } else {
                    consulta += "  r.nUIPAlfanumerico = :numeroDocIdentidadInscrito ";
                }

                query = em.createQuery(consulta);

                query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());

                if (!query.getResultList().isEmpty()) {
                    existeDoble = true;
                }
            } else {
                try {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(registro.getNumeroDocIdentidadInscrito());
                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        existeDoble = true;
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }

            }

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
                em = jpaSircRCNNip.getEntityManager();

                //Consulta sobre SicrNip
                consulta = "SELECT r FROM SircRCNNip r WHERE ";
                consulta += "  r.nip = :numeroDocIdentidadInscrito ";

                query = em.createQuery(consulta);

                query.setParameter("numeroDocIdentidadInscrito", registro.getNumeroDocIdentidadInscrito());

                if (!query.getResultList().isEmpty()) {
                    existeDoble = true;
                }
            } else {
                try {
                    List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(registro.getNumeroDocIdentidadInscrito());
                    if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                        existeDoble = true;
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (existeDoble == true) {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.doble");
            }
        }
        //Continuar con el proceso
        presentarRegistro();
    }

    /**
     * Presentar la información inicial del registro a post grabar en cada una
     * de las pestañas (inscrito, padres, declarante, testigos, notas y firmas)
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se reemplaza el "query" que halla la lista de partículas por uno que ordena los registros por su "ID" </li>
     * </ul>
     * <p>Luis Ocampo - 08-11-2022.</p>
     * 
     * @author Leonardo Herrera Rojas Fecha 27-05-2015
     */
    public void presentarRegistro() {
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
        query.setParameter("tipoRC", TIPO_REGISTRO_NACIMIENTO);
        query.setParameter("tipoEventoRCx", TIPO_EVENTO_POSTGRABACION_INSCRIPCION);

        if (!query.getResultList().isEmpty()) {
            listaTipoAntecedente = (List<TipoAntecedenteRCx>) query.getResultList();
        } else {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.noantecedente");
            return;
        }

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
                this.registro.getCodOficina().getPais(),
                this.registro.getCodOficina().getDepto(),
                this.registro.getCodOficina().getMpio());
        registro.getCodOficina().setMpioDescripcion(m != null ? m.getDescripcion() : "");

        //Seleccionar los tipos de documento aplicables al proceso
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

        listaClaseDocPadre = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE"));
        listaClaseDocMadre = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_LA_MADRE"));
        listaClaseDocDenunciante = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE"));
        listaClaseDocTestigo1 = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO"));
        listaClaseDocTestigo2 = obtenerClaseDocImplicado(PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO2"));

        //hallar lista de declarantes juridicos
        JpaGenericController<TipoDeclaranteJuridicoRCx> jpaTipoDeclaranteJuridicoRCx = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
        List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCx = jpaTipoDeclaranteJuridicoRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                new String[]{"tipoRC", "tipoEventoRCx"},
                TIPO_REGISTRO_NACIMIENTO,
                TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        listaTipoDeclaranteJuridico = new ArrayList<TipoDeclaranteJuridico>();
        for (int i = 0; i < tipoDeclaranteJuridicoRCx.size(); i++) {
            listaTipoDeclaranteJuridico.add(tipoDeclaranteJuridicoRCx.get(i).getTipoDeclaranteJuridico());
        }
        if (!edicionSerial) {
            actualizarDatosInscrito();
        }
        if (registro.getPaisNacimientoInscrito() == null && registro.getCodOficina().getPais() != null) {
            registro.setPaisNacimientoInscrito(registro.getCodOficina().getPais());
        }

        if (registro.getDeptoNacimientoInscrito() == null && registro.getCodOficina().getDepto() != null) {
            registro.setDeptoNacimientoInscrito(registro.getCodOficina().getDepto());
        }

        if (registro.getPaisNacimientoInscrito() != null && registro.getMpioNacimientoInscrito() == null && registro.getCodOficina().getMpio() != null) {
            registro.setMpioNacimientoInscrito(m);
        }

        if (registro.getPaisNacimientoInscrito() != null) {
            actualizarListaDepartamentos(registro.getPaisNacimientoInscrito());
            if (registro.getDeptoNacimientoInscrito() != null) {
                actualizaListaMunicipios(registro.getPaisNacimientoInscrito(), registro.getDeptoNacimientoInscrito());
                if (registro.getMpioNacimientoInscrito() != null) {
                    actualizaListaCorregimientos(registro.getDeptoNacimientoInscrito(), registro.getMpioNacimientoInscrito());
                }
            }
        }

        this.proceso = "VL-6";

    }

    /**
     * Validar los datos ingresados en el formulario y presentar las al usuario
     * los mensajes de inconsistencias, la validación de datos también debe
     * asignar a los campos correspondientes las observaciones del sistema
     *
     * @param retornar Dtermina si el proceso continua a la grabación o si es
     * solo validación
     *
     * @author Leonardo Herrera Rojas Fecha 27-05-2015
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

        if (codGrupoSang == null || codGrupoSang.isEmpty()) {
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
        if (codGrupoSang != null && !codGrupoSang.isEmpty() && factorRh != null) {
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

        if (registro.getTipoDocAntecedente() == null) {
            super.addMessageDetails("form:tabs:tipoDocAntecedente", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltatipoant");
            continuar = false;
            pestanaActual = 0;
        }

        if (registro.getReconocimientoPaterno() != null) {
            if (registro.getReconocimientoPaterno().toString().trim().isEmpty()) {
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
        }

        if (registro.getNombreFuncionarioAutoriza() != null && registro.getNombreFuncionarioAutoriza().isEmpty()) {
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

            if (!registro.getClaseDocIdentidadMadre().getClaseDoc().equals(SIN_INFORMACION)) {

                if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("RCN_DE_TOMO_Y_FOLIO"))) {
                    registro.setNumDocIdentidadMadre("T:" + tomoMadre + ",F:" + folioMadre);
                }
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

            if (!registro.getClaseDocIdentidadPadre().getClaseDoc().equals(SIN_INFORMACION)) {
                if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("RCN_DE_TOMO_Y_FOLIO"))) {
                    registro.setNumeroDocIdentidadPadre("T:" + tomoPadre + ",F:" + folioPadre);
                }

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
            if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_JURIDICO)) {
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

            if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_NATURAL)) {
                if (registro.getClaseDocIdentidadDeclarante() == null) {
                    super.addMessageDetails("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltaclasdocdec");
                    continuar = false;
                    pestanaActual = 2;
                } else {

                    if (!registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(SIN_INFORMACION)) {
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

        if (registro.getClaseDocIdentidadTestigo1() == null) {
            super.addMessageDetails("form:tabs:claseDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaclasedoct1");
            continuar = false;
            pestanaActual = 3;
        }

        if (registro.getClaseDocIdentidadTestigo1() != null) {
            if (!registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(SIN_INFORMACION)
                    && !registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                if (registro.getNumDocIdentidadTestigo1().isEmpty()) {
                    super.addMessageDetails("form:tabs:numDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdoct1");
                    continuar = false;
                    pestanaActual = 3;
                }
            }

            if (!registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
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

        if (registro.getClaseDocIdentidadTestigo2() == null) {
            super.addMessageDetails("form:tabs:claseDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.faltaclasedoct2");
            continuar = false;
            pestanaActual = 3;
        }

        if (registro.getClaseDocIdentidadTestigo2() != null) {
            if (!registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(SIN_INFORMACION)
                    && !registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                if (registro.getNumDocIdentidadTestigo2().isEmpty()) {
                    super.addMessageDetails("form:tabs:numDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.faltanumdoct2");
                    continuar = false;
                    pestanaActual = 3;
                }
            }

            if (!registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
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
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, TIPO_REGISTRO_NACIMIENTO);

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

        if (this.fecInscripcion.getFechaDate() == null && fecInscripcion.getFechaString().isEmpty()) {
            asignarObservacion("fechaInscripcion", 43, "");
            super.addMessage("form:tabs:fechaInscripcion", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (fecInscripcion.getFechaDate() == null && !fecInscripcion.getFechaString().isEmpty()) {
            asignarObservacion("fechaInscripcion", 53, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "prercn.error.fecinsin", (Object) null));
        }

        if (fecInscripcion.getFechaDate() != null) {
            if (fecInscripcion.getFechaDate().compareTo(new Date()) > 0) {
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

        if (registro.getSexo() == null) {
            asignarObservacion("sexo", 42, "");
            super.addMessage("form:tabs:sexo", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        } else {
            if (registro.getSexo().getCodSexo().equals(PropertyGetter.getConfigProperty("SEXO_VACIO"))) {
                asignarObservacion("sexo", 42, "");
                super.addMessage("form:tabs:sexo", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        registro.setGrupoSang(new GrupoSang(gsPK));
        if (registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NA"))
                || registro.getGrupoSang().getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NI"))) {
            asignarObservacion("codGrupoSang", 65, "");
            super.addMessage("form:tabs:codGrupoSang", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (fechaNacimientoInscrito.getFechaDate() != null && fecInscripcion.getFechaDate() != null) {
            if (fechaNacimientoInscrito.getFechaDate().compareTo(fecInscripcion.getFechaDate()) > 0) {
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
                    if (!registro.getSexo().getCodSexo().equals(original.get("sexoInscrito"))) {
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

        if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_NATURAL)) {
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

            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(SIN_INFORMACION)
                    && (!registro.getPrimerNombreDeclarante().isEmpty() || !registro.getPrimerApellidoDeclarante().isEmpty())) {
                asignarObservacion("claseDocIdentidadDeclarante", 57, "");
                super.addMessage("form:tabs:claseDocIdentidadDeclarante", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            if (original.get("encontradoTestigo1").equals("1")) {
                if (!registro.getPrimerApellidoTestigo1().equals(original.get("primerApellidoTestigo1"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("primerApellidoTestigo1", 212, original.get("primerApellidoTestigo1"));
                    super.addMessage("form:tabs:primerApellidoTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoApellidoTestigo1().equals(original.get("segundoApellidoTestigo1"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("segundoApellidoTestigo1", 212, original.get("segundoApellidoTestigo1"));
                    super.addMessage("form:tabs:segundoApellidoTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimerNombreTestigo1().equals(original.get("primerNombreTestigo1"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("primerNombreTestigo1", 212, original.get("primerNombreTestigo1"));
                    super.addMessage("form:tabs:primerNombreTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoNombreTestigo1().equals(original.get("segundoNombreTestigo1"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("segundoNombreTestigo1", 212, original.get("segundoNombreTestigo1"));
                    super.addMessage("form:tabs:segundoNombreTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getParticulaTestigo1().equals(original.get("particulaTestigo1"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("particulaTestigo1", 212, original.get("particulaTestigo1"));
                    super.addMessage("form:tabs:particulaTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }

            } else {
                asignarObservacion("claseDocIdentidadTestigo1", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                super.addMessage("form:tabs:claseDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if ((registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(SIN_INFORMACION)
                || registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")))
                && (!registro.getPrimerNombreTestigo1().isEmpty() || !registro.getPrimerApellidoTestigo1().isEmpty())) {
            asignarObservacion("claseDocIdentidadTestigo1", 58, "");
            super.addMessage("form:tabs:claseDocIdentidadTestigo1", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            if (original.get("encontradoTestigo2").equals("1")) {
                if (!registro.getPrimerApellidoTestigo2().equals(original.get("primerApellidoTestigo2"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("primerApellidoTestigo2", 212, original.get("primerApellidoTestigo2"));
                    super.addMessage("form:tabs:primerApellidoTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoApellidoTestigo2().equals(original.get("segundoApellidoTestigo2"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("segundoApellidoTestigo2", 212, original.get("segundoApellidoTestigo2"));
                    super.addMessage("form:tabs:segundoApellidoTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getPrimerNombreTestigo2().equals(original.get("primerNombreTestigo2"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("primerNombreTestigo2", 212, original.get("primerNombreTestigo2"));
                    super.addMessage("form:tabs:primerNombreTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getSegundoNombreTestigo2().equals(original.get("segundoNombreTestigo2"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("segundoNombreTestigo2", 212, original.get("segundoNombreTestigo2"));
                    super.addMessage("form:tabs:segundoNombreTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
                if (!registro.getParticulaTestigo2().equals(original.get("particulaTestigo2"))) {
                    registro.setInconsistenciaNombresDenunciante(true);
                    asignarObservacion("particulaTestigo2", 212, original.get("particulaTestigo2"));
                    super.addMessage("form:tabs:particulaTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                            "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
                }
            } else {
                asignarObservacion("claseDocIdentidadTestigo2", 212, this.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.error.docnoani", (Object) null));
                super.addMessage("form:tabs:claseDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                        "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
            }
        }

        if ((registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(SIN_INFORMACION)
                || registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")))
                && (!registro.getPrimerNombreTestigo2().isEmpty() || !registro.getPrimerApellidoTestigo2().isEmpty())) {
            asignarObservacion("claseDocIdentidadTestigo2", 58, "");
            super.addMessage("form:tabs:claseDocIdentidadTestigo2", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if ((registro.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("DOCUMENTO_OTRO"))
                || registro.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("DOCUMENTO_SIN_INFORMACION")))
                && (!registro.getPrimerNombreTestigo1().isEmpty() || !registro.getPrimerApellidoTestigo1().isEmpty()
                || !registro.getPrimerNombreTestigo2().isEmpty() || !registro.getPrimerApellidoTestigo2().isEmpty())) {
            asignarObservacion("tipoDocAntecedente", 39, "");
            super.addMessage("form:tabs:tipoDocAntecedente", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        if (this.buscaPorSerial == false) {
            asignarObservacion("serial", 60, "T:" + registro.getTomo() + ",F:" + registro.getFolio());
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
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
        if (firmaTestigo1 == true) {
            asignarObservacion("serial", 49, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }
        if (firmaTestigo1 == true) {
            asignarObservacion("serial", 50, "");
            super.addMessage("form:serial", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.error.tiene", FacesMessage.SEVERITY_ERROR);
        }

        registro.setFechaInscripcion(null);
        registro.setFechaInscripcionINV(null);
        registro.setFechaNacimientoInscrito(null);
        registro.setFechaNacimientoInscritoINV(null);

        if (fecInscripcion.getFechaDate() == null && fecInscripcion.getFechaString().isEmpty()) {
            fecInscripcion = fechaNacimientoInscrito;
        }

        if (fecInscripcion.getFechaDate() != null) {
            registro.setFechaInscripcion(fecInscripcion.getFechaDate());
            registro.setFechaInscripcionINV(fecInscripcion.getFechaString());
        }

        if (fecInscripcion.getFechaDate() == null && !fecInscripcion.getFechaString().isEmpty()) {
            registro.setFechaInscripcionINV(fecInscripcion.getFechaString());
        }

        if (fechaNacimientoInscrito.getFechaDate() != null) {
            registro.setFechaNacimientoInscrito(fechaNacimientoInscrito.getFechaDate());
            registro.setFechaNacimientoInscritoINV(fechaNacimientoInscrito.getFechaString());
        }

        if (fechaNacimientoInscrito.getFechaDate() == null && !fechaNacimientoInscrito.getFechaString().isEmpty()) {
            registro.setFechaNacimientoInscritoINV(fechaNacimientoInscrito.getFechaString());
        }

        if(validarDobleInscripcionNAFRcn(registro)){
            this.mostrarDlgDobleInscripcion = true;
        }else{
            //Después de todo al fin guardar!!!!!
            if (retornar == false) {
                this.proceso = "VL-10";
            }           
        }
    }

    /**
     * Prepara los datos del nuevo registro en las tablas Rcn y ObservacionesRCN
     *
     * @author Leonardo Herrera Rojas Fecha 27-05-2015
     */
    public void grabarRegistro() {
        if (registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            registro.setNumeroDocIdentidadInscrito(completarCeros(registro.getNumeroDocIdentidadInscrito(), 10));
        }

        if (registro.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            registro.setNumDocIdentidadMadre(completarCeros(registro.getNumDocIdentidadMadre(), 10));
        }

        if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            registro.setNumeroDocIdentidadPadre(completarCeros(registro.getNumeroDocIdentidadPadre(), 10));
        }

        if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_NATURAL)) {
            if (registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                registro.setNumDocIdentidadDeclarante(completarCeros(registro.getNumDocIdentidadDeclarante(), 10));
            }
        }

        if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            registro.setNumDocIdentidadTestigo1(completarCeros(registro.getNumDocIdentidadTestigo1(), 10));
        }

        if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            registro.setNumDocIdentidadTestigo2(completarCeros(registro.getNumDocIdentidadTestigo2(), 10));
        }

        registro.setTipoEventoRCx(new TipoEventoRCx(TIPO_EVENTO_POSTGRABACION_INSCRIPCION));
        Notas nota;
        if (!registro.getTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO")) && !descripcionAntecedente.isEmpty()) {
            nota = new Notas();
            nota.setCodNota(Integer.parseInt(OTRO_COMENTARIO));
            nota.setDescripcionUsuario(registro.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
            nota.setTieneFirma(true);
            seleccionNotas.add(nota);
        }

        if (registro.getTipoDeclarante().toString().equals(TIPO_DECLARANTE_JURIDICO) && !descripcionDeclarante.isEmpty()) {
            nota = new Notas();
            nota.setCodNota(Integer.parseInt(OTRO_COMENTARIO));
            nota.setDescripcionUsuario(registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
            nota.setTieneFirma(true);
            seleccionNotas.add(nota);
        }

        for (int i = 0; i < seleccionNotas.size(); i++) {
            seleccionNotas.get(i).setFechaDeRegistro(registro.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), "dd/MM/yyyy") : registro.getFechaInscripcionINV());
        }

        registro.setNotas(NotaParser.notaToString(seleccionNotas));
        registro.setNotasIRG(NotaParser.notaToStringIRG(seleccionNotas));

        registro.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
        registro.setFechaYHoraGrabacion(new Date());
        registro.setIpUsuario(super.getIpClient());
        registro.setUsuario(super.getUserLogin());
        if (this.buscaPorSerial == true) {
            registro.setOrigenRegistroPost("S");
        } else {
            registro.setOrigenRegistroPost("T");
            //Si no esta editando (es un registro nuevo)...
            if (!estaEditando) {
                //Asignar el serial autogenerado
                BigInteger serialAutoGenerado = serialInternoBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_NACIMIENTO);
                if (serialAutoGenerado != null) {
                    String serialString = serialAutoGenerado + "";
                    registro.setSerial(serialString);
                }
            }
        }

        registro = grabarRcn(registro, !edicionSerial);

        JpaGenericController jpaObservacionesRCN = new JpaGenericController(ObservacionesRCN.class);
        try {
            Map<String, Object> param = new HashMap<String, Object>();
            param.put("idRCN", registro.getIdRCN());
            jpaObservacionesRCN.destroyElements("ObservacionesRCN.deleteByIdRcn", param);
        } catch (Exception ex) {
            System.out.println("Error al grabar observacion: " + ex.getMessage());
        }

        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, TIPO_REGISTRO_NACIMIENTO);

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

        inicializarObservaciones();
        edicionSerialesSessionBean.setRcxSeleccionado(null);

        this.proceso = "VL-11";

    }

    /**
     * insertar o actualizar los datos del registro dependiendo de si es una
     * expedición o una edición de serial
     *
     * @param rcn Instancia de la Rcn con el registro a actualizar.
     * @param nuevo Indica se es un nuevo registro o se está editando
     * @return Boolean con el resultado del proceso
     *
     * @author Leonardo Herrera Rojas Fecha: 27-05-2015
     */
    public Rcn grabarRcn(Rcn rcn, boolean nuevo) {
        boolean grabado = false;

        try {
            JpaGenericController jpaRcn = new JpaGenericController(Rcn.class);
            if (nuevo == true) {
                grabado = jpaRcn.create(rcn);
            } else {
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
     * Llamar los métodos del caso de uso correspondiente que permita la
     * impresión del formato de borrador del registro civil
     *
     * @return Formulario de destino para la impresión del borrador
     *
     * @author Leonardo Herrera Rojas Fecha: 28-05-2015
     */
    public String imprimirBorrador() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcn.class.getSimpleName().toUpperCase());
        sesion.setAttribute("impresionBorradorRC", registro.getIdRCN());
        return "impresionBorradorER";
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
            if (registro.getClaseDocIdentidadInscrito() != null) {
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
                                if (sircNip.getSexo() != null) {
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
        if (registro.getClaseDocIdentidadMadre() != null) {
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
        if (registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            registro.setPrimerApellidoPadre(null);
            registro.setSegundoApellidoPadre(null);
            registro.setPrimerNombrePadre(null);
            registro.setSegundoNombrePadre(null);
            registro.setPrimeraNacionalidadPadre(null);
        }
        if (registro.getClaseDocIdentidadPadre() != null) {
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
        if (registro.getClaseDocIdentidadDeclarante() == null || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            registro.setPrimerApellidoDeclarante(null);
            registro.setSegundoApellidoDeclarante(null);
            registro.setPrimerNombreDeclarante(null);
            registro.setSegundoNombreDeclarante(null);
            registro.setParticulaDeclarante(null);
        }
        if (registro.getClaseDocIdentidadDeclarante() != null) {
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

                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumDocIdentidadDeclarante());
                        if (sircNip != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoDeclarante(sircNip.getApellido1());
                            registro.setSegundoApellidoDeclarante(sircNip.getApellido2());
                            registro.setPrimerNombreDeclarante(sircNip.getNombre1());
                            registro.setSegundoNombreDeclarante(sircNip.getNombre2());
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
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosTestigo1() {
        String encontrado = "0";
        if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            registro.setPrimerApellidoTestigo1(null);
            registro.setSegundoApellidoTestigo1(null);
            registro.setPrimerNombreTestigo1(null);
            registro.setSegundoNombreTestigo1(null);
            registro.setParticulaTestigo1(null);
        }
        if (registro.getClaseDocIdentidadTestigo1() != null) {
            if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo1(), false);
                if (ani != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo1(ani.getANIApellido1());
                    registro.setSegundoApellidoTestigo1(ani.getANIApellido2());
                    registro.setPrimerNombreTestigo1(ani.getANINombre1());
                    registro.setSegundoNombreTestigo1(ani.getANINombre2());
                    if (ani.getPARId() != null) {
                        registro.setParticulaTestigo1(ani.getPARId().toString());
                    }
                }
            } else if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                SircTI sircti = buscarDocumentoSircTI(registro.getNumDocIdentidadTestigo1());
                if (sircti != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo1(sircti.getApellido1());
                    registro.setSegundoApellidoTestigo1(sircti.getApellido2());
                    registro.setPrimerNombreTestigo1(sircti.getNombre1());
                    registro.setSegundoNombreTestigo1(sircti.getNombre2());
                }
            } else if (registro.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                Rcn rcn = buscarSerialRCN(registro.getNumDocIdentidadTestigo1());
                if (rcn != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo1(rcn.getPrimerApellidoInscrito());
                    registro.setSegundoApellidoTestigo1(rcn.getSegundoApellidoInscrito());
                    registro.setPrimerNombreTestigo1(rcn.getPrimerNombreInscrito());
                    registro.setSegundoNombreTestigo1(rcn.getSegundoNombreInscrito());
                    registro.setParticulaTestigo1(rcn.getParticulaInscrito());
                } else {
                    SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumDocIdentidadTestigo1());
                    if (rcn != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoTestigo1(sircNuip.getApellido1());
                        registro.setSegundoApellidoTestigo1(sircNuip.getApellido2());
                        registro.setPrimerNombreTestigo1(sircNuip.getNombre1());
                        registro.setSegundoNombreTestigo1(sircNuip.getNombre2());

                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumDocIdentidadTestigo1());
                        if (rcn != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoTestigo1(sircNip.getApellido1());
                            registro.setSegundoApellidoTestigo1(sircNip.getApellido2());
                            registro.setPrimerNombreTestigo1(sircNip.getNombre1());
                            registro.setSegundoNombreTestigo1(sircNip.getNombre2());
                        }
                    }
                }
            }
        }
        original.put("encontradoTestigo1", encontrado);
        original.put("primerApellidoTestigo1", registro.getPrimerApellidoTestigo1());
        original.put("segundoApellidoTestigo1", registro.getSegundoApellidoTestigo1());
        original.put("segundoNombreTestigo1", registro.getSegundoNombreTestigo1());
        original.put("primerNombreTestigo1", registro.getPrimerNombreTestigo1());
        original.put("particulaTestigo1", registro.getParticulaTestigo1());
    }

    /**
     * Actualizar los datos del testigo 2 en el formulario si se encuentra en
     * las tablas de Ani, RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosTestigo2() {
        String encontrado = "0";
        if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                || registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))
                || registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
            registro.setPrimerApellidoTestigo2(null);
            registro.setSegundoApellidoTestigo2(null);
            registro.setPrimerNombreTestigo2(null);
            registro.setSegundoNombreTestigo2(null);
            registro.setParticulaTestigo2(null);
        }
        if (registro.getClaseDocIdentidadTestigo2() != null) {
            if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Ani ani = buscarDocumentoAni(registro.getNumDocIdentidadTestigo2(), false);
                if (ani != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo2(ani.getANIApellido1());
                    registro.setSegundoApellidoTestigo2(ani.getANIApellido2());
                    registro.setPrimerNombreTestigo2(ani.getANINombre1());
                    registro.setSegundoNombreTestigo2(ani.getANINombre2());
                    if (ani.getPARId() != null) {
                        registro.setParticulaTestigo2(ani.getPARId().toString());
                    }
                }
            } else if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                SircTI sircti = buscarDocumentoSircTI(registro.getNumDocIdentidadTestigo2());
                if (sircti != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo2(sircti.getApellido1());
                    registro.setSegundoApellidoTestigo2(sircti.getApellido2());
                    registro.setPrimerNombreTestigo2(sircti.getNombre1());
                    registro.setSegundoNombreTestigo2(sircti.getNombre2());
                }
            } else if (registro.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                Rcn rcn = buscarSerialRCN(registro.getNumDocIdentidadTestigo2());
                if (rcn != null) {
                    encontrado = "1";
                    registro.setPrimerApellidoTestigo2(rcn.getPrimerApellidoInscrito());
                    registro.setSegundoApellidoTestigo2(rcn.getSegundoApellidoInscrito());
                    registro.setPrimerNombreTestigo2(rcn.getPrimerNombreInscrito());
                    registro.setSegundoNombreTestigo2(rcn.getSegundoNombreInscrito());
                    registro.setParticulaTestigo2(rcn.getParticulaInscrito());
                } else {
                    SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(registro.getNumDocIdentidadTestigo2());
                    if (rcn != null) {
                        encontrado = "1";
                        registro.setPrimerApellidoTestigo2(sircNuip.getApellido1());
                        registro.setSegundoApellidoTestigo2(sircNuip.getApellido2());
                        registro.setPrimerNombreTestigo2(sircNuip.getNombre1());
                        registro.setSegundoNombreTestigo2(sircNuip.getNombre2());

                    } else {
                        SircRCNNip sircNip = buscarDocumentoSircRCNNip(registro.getNumDocIdentidadTestigo2());
                        if (rcn != null) {
                            encontrado = "1";
                            registro.setPrimerApellidoTestigo2(sircNip.getApellido1());
                            registro.setSegundoApellidoTestigo2(sircNip.getApellido2());
                            registro.setPrimerNombreTestigo2(sircNip.getNombre1());
                            registro.setSegundoNombreTestigo2(sircNip.getNombre2());
                        }
                    }
                }
            }
        }
        original.put("encontradoTestigo2", encontrado);
        original.put("primerApellidoTestigo2", registro.getPrimerApellidoTestigo2());
        original.put("segundoApellidoTestigo2", registro.getSegundoApellidoTestigo2());
        original.put("segundoNombreTestigo2", registro.getSegundoNombreTestigo2());
        original.put("primerNombreTestigo2", registro.getPrimerNombreTestigo2());
        original.put("particulaTestigo2", registro.getParticulaTestigo2());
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
        rcn = rcnDao.find("Rcn.findByNumeroDocIdentidadInscritoInEstado", params, numDoc, Arrays.asList(new Estados(ESTADO_AUTORIZADO),
                new Estados(ESTADO_CONFIRMACION_GRABADO)));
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
        List<SircRCNNuip> sircRCNNuipList;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
            if (numDocIdentidad.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumericoInEstado",
                        new String[]{"nUIPNumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
            } else {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumericoInEstado",
                        new String[]{"nUIPAlfanumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
            }
        } else {
            try {
                sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentidad, 
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));
                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"CtrlPostExpedicionRCN.buscarDocumentoSircRCNNuip nuip ",
                            numDocIdentidad};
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
                    Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocIdentidad, 
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"CtrlPostExpedicionRCN.buscarDocumentoSircRCNNip", numDocIdentidad};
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
     * Inicializar la lista de observacionesRcn por campo
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public void inicializarObservaciones() {
        //Consultar los campos que aplican para el evento y tipo de registro
        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class
        );
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, TIPO_REGISTRO_NACIMIENTO);

        //Consultar as observacionesRcn que el usuario puede aplicar a todos los campos
        JpaGenericController<Observaciones> jpaObservaciones = new JpaGenericController<Observaciones>(Observaciones.class);
        List<Observaciones> observacionesTodos = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_EX_RCN_OBSERVACION_TODOS_CAMPOS")));
        List<Observaciones> observacionesOficina = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_EX_RCN_OBSERVACION_OFICINA")));
        List<Observaciones> observacionesSexo = jpaObservaciones.findQuery("Observaciones.findByInCodObservacion", new String[]{"codObservacion"}, arrayEnteros(PropertyGetter.getConfigProperty("PG_EX_RCN_OBSERVACION_SEXO")));

        //inicializar listas
        this.ListaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();

        this.seleccionObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();

        this.sistemaObservacionesCampo = new HashMap<String, List<ObservacionesRCN>>();

        //asiganr a las listas de obserbaciones las disponibles por cada campo
        for (int i = 0; i < camposRCX.size(); i++) {
            List<ObservacionesRCN> observacionesRCN = new ArrayList<ObservacionesRCN>();

            if (camposRCX.get(i).getNombre().equals(PropertyGetter.getConfigProperty("PG_EX_RCN_CAMPO_OFICINA"))) {
                for (int j = 0; j < observacionesOficina.size(); j++) {
                    observacionesRCN.add(new ObservacionesRCN());
                    observacionesRCN.get(observacionesRCN.size() - 1).setId(j);
                    observacionesRCN.get(observacionesRCN.size() - 1).setCodObservacion(observacionesOficina.get(j));
                    observacionesRCN.get(observacionesRCN.size() - 1).setIdCampo(camposRCX.get(i));
                    observacionesRCN.get(observacionesRCN.size() - 1).setAsignadaPorSistema(false);
                }
            } else if (camposRCX.get(i).getNombre().equals(PropertyGetter.getConfigProperty("PG_EX_RCN_CAMPO_SEXO"))) {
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
        List<CamposRCX> camposRCX = jpaCamposRCX.findQuery("CamposRCX.findByTipoRcx", new String[]{"tipoRCX"}, TIPO_REGISTRO_NACIMIENTO);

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
    private void asignarObservacion(String campo, Integer observacion, String comentario) {
        JpaGenericController<CamposRCX> jpaCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        CamposRCX camposRCX = jpaCamposRCX.find("CamposRCX.findByNombreTipoRcx", new String[]{"tipoRCX", "nombre"}, TIPO_REGISTRO_NACIMIENTO, campo);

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
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1"))) {
                        this.firmaTestigo1 = true;
                    }
                    if (listaObservaciones.get(i).getCodObservacion().getCodObservacion().toString().equals(PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2"))) {
                        this.firmaTestigo2 = true;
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
     * Método para obtener la lista de clase de doucmento por implicado
     *
     * @param implicado Código del implicado
     * @return List ClaseDoc
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public List<ClaseDoc> obtenerClaseDocImplicado(String implicado) {
        JpaGenericController<TipoDocRCx> jpaTipoDocRCx = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
        List<TipoDocRCx> tipoDocRCx = jpaTipoDocRCx.findQuery("TipoDocRCx.findByImplicadoRCx_aplica",
                new String[]{"tipoRC", "tipoEventoRCx", "implicado"},
                TIPO_REGISTRO_NACIMIENTO,
                TIPO_EVENTO_POSTGRABACION_INSCRIPCION,
                implicado);

        List<ClaseDoc> claseDoc = new ArrayList<ClaseDoc>();
        for (TipoDocRCx tipoDocRCx1 : tipoDocRCx) {
            claseDoc.add(tipoDocRCx1.getTipoDoc());
        }

        return claseDoc;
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
                    "errorSistema", FacesMessage.SEVERITY_ERROR, ex.getLocalizedMessage());
        }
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
        query.setParameter("tipoRC", TIPO_REGISTRO_NACIMIENTO);
        query.setParameter("tipoEventoRCx", TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        query.setParameter("codTipoDocAntecedente", registro.getTipoDocAntecedente().getCodTipoDocAntecedente());

        listaTipoAntecedenteNota = new ArrayList<TipoAntecedenteNotaRCx>();
        if (!query.getResultList().isEmpty()) {
            listaTipoAntecedenteNota = (List<TipoAntecedenteNotaRCx>) query.getResultList();

            listaNotas = new ArrayList<Notas>();
            for (int i = 0; i < this.listaTipoAntecedenteNota.size(); i++) {
                listaNotas.add(listaTipoAntecedenteNota.get(i).getCodNota());
                listaNotas.get(i).setEditable(true);
            }
        } else {
            super.addMessageDetails("form:tipoAntecedente", AbstractCtrl.MENSAJES_GLOBALES,
                    "prercn.label.error", FacesMessage.SEVERITY_ERROR, "prercn.error.nonotas");
        }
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
     */
    public void cambiarTipoFiliacion() {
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
            registro.setClaseDocIdentidadPadre(new ClaseDoc(SIN_INFORMACION));
            registro.setNumeroDocIdentidadPadre(null);
            registro.setPrimerApellidoPadre(null);
            registro.setSegundoApellidoPadre(null);
            registro.setPrimerNombrePadre(null);
            registro.setSegundoNombrePadre(null);
            registro.setPrimeraNacionalidadPadre(null);
            registro.setSegundaNacionalidadPadre(null);
        }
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
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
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
                if (!registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)) {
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
                if (!registro.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)) {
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
     * Metodo que valida lo ingresado en el campo nuip.
     *
     * @param fechaRegistro
     * @param numeroDocumento
     * @param codigoOficina
     * @return true si todo es correcto, permite continuar con el caso de uso
     * false si se presenta algún error, termina el caso de uso
     */
    private boolean controlCupos(Date fechaRegistro, String numeroDocumento, String codigoOficina) {
        FacesContext context = FacesContext.getCurrentInstance();
        JpaGenericController<Oficina> oficinaDao = new JpaGenericController<>(Oficina.class, JpaGenericController.SRCW);
        //Capturar oficina
        Oficina oficinaSeleccionada = oficinaDao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codigoOficina);
        //valida que sea alfanumerico
        boolean valAlfaNu = (numeroDocumento != null && !numeroDocumento.isEmpty() ? (numeroDocumento.matches("\\D\\D\\D[a-zA-Z0-9]+") ? (numeroDocumento.length() == 10 || numeroDocumento.length() == 11) : false) : false);
        if (oficinaSeleccionada != null) {
            //Validar que la fecha de registro sea mayor a la fecha de la oficina
            if (fechaRegistro.compareTo(oficinaSeleccionada.getInicioAsignacionNuipNumero()) >= 0) {
                //valida que el numero de documento no este vacio que sea numerico y que la longitud sea menor o igual a 10
                boolean validarNuip = numeroDocumento != null && !numeroDocumento.isEmpty() ? (numeroDocumento.matches("[0-9]+") ? (numeroDocumento.length() <= 10) : false) : false;
                if (validarNuip) {
                    //verificar que el nuip este en el rango de oficinas
                    JpaGenericController<RangosNUIP> rangosNuipController = new JpaGenericController<>(RangosNUIP.class, JpaGenericController.SRCW);
                    List<RangosNUIP> listaRangosNuip = rangosNuipController.findQuery("RangosNUIP.findByOficinaEstadoRango", new String[]{"estadoRango", "codigoOficina"}, "CERRADO", codigoOficina);
                    long nuipTemp = Long.valueOf(numeroDocumento);
                    if (listaRangosNuip != null) {
                        for (RangosNUIP rangosNuip : listaRangosNuip) {
                            if (nuipTemp >= rangosNuip.getValorInicial().longValue() && nuipTemp <= rangosNuip.getValorFinal().longValue()) {
                                return true;
                            }
                        }
                        super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES, "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.cupoideinv");
                    } else {
                        super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                                "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.cuponohay");
                    }
                } else {
                    super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                            "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.cupoidenuip");
                }
                //va al punto 5 del caso de uso, verifica que el número de documento ingresado NO corresponda a  NUIP numérico 
            } else if (valAlfaNu) {
                return true;
            } else if (numeroDocumento == null || numeroDocumento.isEmpty()) {
                return true;
            } else if (numeroDocumento.length() == 11) {
                return true;
            } else {
                super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                        "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.cupoidenonuip");
            }
        } else {
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.cuponooficina");
        }
        return false;
    }

    /**
     * Método para redirigir la aplicación a la edición de seriales
     */
    public void redirigirAEdicionDeSeriales() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        try {
            ec.redirect("/srcw/edicionRegistroCivil.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(CtrlPostExpedicionRCN.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessageDetails("form", AbstractCtrl.MENSAJES_GLOBALES,
                    "pexrcn.label.error", FacesMessage.SEVERITY_ERROR, "pexrcn.error.edicion");
        }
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
     * Fecha de inscripción del inscrito
     *
     * @return
     */
    public FechaInvalidaDataModel getFecInscripcion() {
        return fecInscripcion;
    }

    /**
     * Fecha de inscripción del inscrito
     *
     * @param fecInscripcion
     */
    public void setFecInscripcion(FechaInvalidaDataModel fecInscripcion) {
        this.fecInscripcion = fecInscripcion;
    }

    /**
     * Fecha de nacimiento del inscrito
     *
     * @return
     */
    public FechaInvalidaDataModel getFechaNacimientoInscrito() {
        return fechaNacimientoInscrito;
    }

    /**
     * Fecha de nacimiento del inscrito
     *
     * @param fechaNacimientoInscrito
     */
    public void setFechaNacimientoInscrito(FechaInvalidaDataModel fechaNacimientoInscrito) {
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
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
     * Dtermina si se debe continuar con la grabación despues de la validación
     *
     * @return
     */
    public boolean isContinuar() {
        return continuar;
    }

    /**
     * Dtermina si se debe continuar con la grabación despues de la validación
     *
     * @param continuar
     */
    public void setContinuar(boolean continuar) {
        this.continuar = continuar;
    }

    /**
     * Oficina del registro a post grabar
     *
     * @return Código de la oficina
     */
    public Oficina getOficina() {
        return oficina;
    }

    /**
     * Oficina del registro a post grabar
     *
     * @param oficina
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    /**
     * Usuario que ejecuta el proceso
     *
     * @return
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * Usuario que ejecuta el proceso
     *
     * @param usuario
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * Variable de control para la posible doble inscripción
     *
     * @return
     */
    public boolean isExisteDoble() {
        return existeDoble;
    }

    /**
     * Variable de control para la posible doble inscripción
     *
     * @param existeDoble
     */
    public void setExisteDoble(boolean existeDoble) {
        this.existeDoble = existeDoble;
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
     *
     * @return
     */
    public List<Mpio> getListaMunicipio() {
        return listaMunicipio;
    }

    /**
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
     * Lista de clases de documento para la madre
     *
     * @return
     */
    public List<ClaseDoc> getListaClaseDocMadre() {
        return listaClaseDocMadre;
    }

    /**
     * Lista de clases de documento para la madre
     *
     * @param listaClaseDocMadre
     */
    public void setListaClaseDocMadre(List<ClaseDoc> listaClaseDocMadre) {
        this.listaClaseDocMadre = listaClaseDocMadre;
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
     * Firma del testigo 1
     *
     * @return
     */
    public boolean isFirmaTestigo1() {
        return firmaTestigo1;
    }

    /**
     * Firma del testigo 1
     *
     * @param firmaTestigo1
     */
    public void setFirmaTestigo1(boolean firmaTestigo1) {
        this.firmaTestigo1 = firmaTestigo1;
    }

    /**
     * Firma del testigo 2
     *
     * @return
     */
    public boolean isFirmaTestigo2() {
        return firmaTestigo2;
    }

    /**
     * Firma del testigo 2
     *
     * @param firmaTestigo2
     */
    public void setFirmaTestigo2(boolean firmaTestigo2) {
        this.firmaTestigo2 = firmaTestigo2;
    }

    /**
     * Datos originales de los registros encontrados en la base de datos
     *
     * @return
     */
    public HashMap<String, String> getOriginal() {
        return original;
    }

    /**
     * Datos originales de los registros encontrados en la base de datos
     *
     * @param original
     */
    public void setOriginal(HashMap<String, String> original) {
        this.original = original;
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
     * Cálculo del serrial interno
     *
     * @return
     */
    public SerialInternoBean getSerialInternoBean() {
        return serialInternoBean;
    }

    /**
     * Cálculo del serrial interno
     *
     * @param serialInternoBean
     */
    public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
        this.serialInternoBean = serialInternoBean;
    }

    /**
     * Interfaz con caso de uso de edición de seriales
     *
     * @return
     */
    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    /**
     * Interfaz con caso de uso de edición de seriales
     *
     * @param edicionSerialesSessionBean
     */
    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    /**
     * Control de edición de seriales
     *
     * @return
     */
    public boolean isEdicionSerial() {
        return edicionSerial;
    }

    /**
     * Control de edición de seriales
     *
     * @param edicionSerial
     */
    public void setEdicionSerial(boolean edicionSerial) {
        this.edicionSerial = edicionSerial;
    }

    /**
     * RCN de tomo y folio para la madre
     *
     * @return
     */
    public Integer getTomoMadre() {
        return tomoMadre;
    }

    /**
     * RCN de tomo y folio para la madre
     *
     * @param tomoMadre
     */
    public void setTomoMadre(Integer tomoMadre) {
        this.tomoMadre = tomoMadre;
    }

    /**
     * RCN de tomo y folio para la madre
     *
     * @return
     */
    public Integer getFolioMadre() {
        return folioMadre;
    }

    /**
     * RCN de tomo y folio para la madre
     *
     * @param folioMadre
     */
    public void setFolioMadre(Integer folioMadre) {
        this.folioMadre = folioMadre;
    }

    /**
     * RCN de tomo y folio para el padre
     *
     * @return
     */
    public Integer getTomoPadre() {
        return tomoPadre;
    }

    /**
     * RCN de tomo y folio para el padre
     *
     * @param tomoPadre
     */
    public void setTomoPadre(Integer tomoPadre) {
        this.tomoPadre = tomoPadre;
    }

    /**
     * RCN de tomo y folio para el padre
     *
     * @return
     */
    public Integer getFolioPadre() {
        return folioPadre;
    }

    /**
     * RCN de tomo y folio para el padre
     *
     * @param folioPadre
     */
    public void setFolioPadre(Integer folioPadre) {
        this.folioPadre = folioPadre;
    }
    
    public String getMensajeDobleIscripcion() {
        return mensajeDobleIscripcion;
    }

    public void setMensajeDobleIscripcion(String mensajeDobleIscripcion) {
        this.mensajeDobleIscripcion = mensajeDobleIscripcion;
    }

    /**
     * Metodo creado durante la adapatación de la aplicacion al uso del web
     * service. Recibe el resultado de la consulta y el valor de la variable
     * contar. Se trata de mantener la estructura del codigo que se ha venido
     * usando.
     *
     * <P>
     * 22-09-2017
     * <p>
     * @param sircRCNNuip
     * @param contar
     * @return
     * @Author Jose Polo
     */
    private int agregarResultadosircRCNNuipAConsultaRCN(List<SircRCNNuip> sircRCNNuip, int contar) {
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
            consultaRCN.add(new ConsultaRCN(contar,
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
                    null));
        }
        return contar;
    }

    /**
     * Metodo creado durante la adaptación de la aplicacion al uso del web
     * service. Recibe el resultado de la consulta y el valor de la variable
     * contar. Se trata de mantener la estructura del codigo que se ha venido
     * usando.
     *
     * <P>
     * 08-11-2017
     * <p>
     * @param sircRCNNip
     * @param contar
     * @return
     * @Author Jose Polo
     */
    private int agregarResultadosircRCNNipAConsultaRCN(List<SircRCNNip> sircRCNNip, int contar) {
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
            consultaRCN.add(new ConsultaRCN(contar,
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
                    sircRCNNip.get(i)));
        }
        return contar;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y valida un RCN para una posible doble inscripción.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param rcn objeto {@link co.gov.rnec.srcw.model.Rcn Rcn} con los datos 
     * del registro a validar.
     * 
     * @return True sí existe una doble inscripción.
     */
    public boolean validarDobleInscripcionNAFRcn(Rcn rcn){
               
        List<String> listaEstadosValidos = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
        Locale locale = new Locale("ES");
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", locale);
        MessageFormat formatter = new MessageFormat("");
        mensajeDobleIscripcion = "";
        
        /*INICIO HU-78
        Se generan operadores ternarios para transformar los valores nulos en vacíos
        y así evitar inconvenientes con las validaciones.*/
        if (rcn.getPrimerApellidoInscrito() == null) {
            rcn.setPrimerApellidoInscrito("");
        }
        if (rcn.getSegundoApellidoInscrito() == null) {
            rcn.setSegundoApellidoInscrito("");
        }
        if (rcn.getPrimerNombreInscrito() == null) {
            rcn.setPrimerNombreInscrito("");
        }
        if (rcn.getSegundoNombreInscrito() == null) {
            rcn.setSegundoNombreInscrito("");
        }
        //FIN HU-78
                
        //limpia los espacios de mas y consulta el web servicee de SIRCNip
        VniprcnDao vniprcnDao = new VniprcnDao(this.oficina,this.usuario);
        List<SircRCNNip> listaConsultaNAFSNip = vniprcnDao.buscarPorNAFSRCNNip(validarEspacios(rcn.getPrimerApellidoInscrito()),
                validarEspacios(rcn.getSegundoApellidoInscrito()), validarEspacios(rcn.getPrimerNombreInscrito()),
                validarEspacios(rcn.getSegundoNombreInscrito()), rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo().toString());
        
        //limpia los espacios de mas y consulta el web service de SIRCNuip
        VrcnDao vrcnDao = new VrcnDao(this.oficina,this.usuario);
        List<SircRCNNuip> listaConsultaNAFSNuip = vrcnDao.buscarPorNAFSRCNNuip(validarEspacios(rcn.getPrimerApellidoInscrito()),
                validarEspacios(rcn.getSegundoApellidoInscrito()), validarEspacios(rcn.getPrimerNombreInscrito()),
                validarEspacios(rcn.getSegundoNombreInscrito()), rcn.getFechaNacimientoInscrito(), rcn.getSexo().getCodSexo().toString());
        
        boolean estadosInvalidos = false;
        
        if (listaConsultaNAFSNip != null && !listaConsultaNAFSNip.isEmpty()){
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCNNip r : listaConsultaNAFSNip) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado())) {
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;
                    IOficinaDao oficinaDAO = new OficinaDao();
                    Oficina o = oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                    formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                    Object[] argumentosMensaje = {
                        r.getEstado() != null ? r.getEstado().trim() : "",
                        "SIRC",
                        (r.getNombre1() != null ? r.getNombre1().trim() : "")
                        + (r.getNombre2() != null ? " " + r.getNombre2() : ""),
                        (r.getApellido1() != null ? r.getApellido1().trim() : "")
                        + (r.getApellido2() != null ? " " + r.getApellido2() : ""),
                        (s != null ? s.getDescripcion().trim() : ""),
                        r.getFechaNacimiento() != null ? DateOperations.getFechaFormateada(r.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        (o != null ? o.getDescripcion().trim() : "")
                    };

                    mensajeDobleIscripcion = formatter.format(argumentosMensaje);
                    return true;
                } else {
                    estadosInvalidos = true;
                }
            }
        }
                      
        if(listaConsultaNAFSNuip != null && !listaConsultaNAFSNuip.isEmpty()){
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCNNuip r : listaConsultaNAFSNuip) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado().trim())) {                
                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;
                    IOficinaDao oficinaDAO = new OficinaDao();
                    Oficina o = oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                    formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                    Object[] argumentosMensaje = {
                        r.getEstado() != null ? r.getEstado().trim() : "",
                        "SIRC",
                        (r.getNombre1() != null ? r.getNombre1().trim() : "")
                        + (r.getNombre2() != null ? " " + r.getNombre2() : ""),
                        (r.getApellido1() != null ? r.getApellido1().trim() : "")
                        + (r.getApellido2() != null ? " " + r.getApellido2() : ""),
                        (s != null ? s.getDescripcion().trim() : ""),
                        r.getFechaNacimiento() != null ? DateOperations.getFechaFormateada(r.getFechaNacimiento(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        (o != null ? o.getDescripcion().trim() : "")
                    };

                    mensajeDobleIscripcion = formatter.format(argumentosMensaje);
                    return true;    
                }else{
                    estadosInvalidos = true;
                }
            }          
        }
        //Si no existen resultados en SIRC o esxisten constados invalidos   
        if((listaConsultaNAFSNuip.isEmpty() && listaConsultaNAFSNip.isEmpty())|| (estadosInvalidos == true)) {
            //limpia los campos de espacios de mas y consulta en SrcWeb
            try {
                RcnDao rcnDao = new RcnDao();
                List<Rcn> listaConsultaSrweb = rcnDao.buscarPorNAFSSrcweb(
                        validarEspacios(rcn.getPrimerApellidoInscrito()),
                        validarEspacios(rcn.getSegundoApellidoInscrito()),
                        validarEspacios(rcn.getPrimerNombreInscrito()),
                        validarEspacios(rcn.getSegundoNombreInscrito()),
                        rcn.getFechaNacimientoInscrito(),
                        rcn.getSexo());
                if (listaConsultaSrweb != null && !listaConsultaSrweb.isEmpty()) {
                    for (Rcn r : listaConsultaSrweb) {
                        //Valida si el estado es diferente a Invalido u Otorgado
                        if (r.getEstadoProceso() != null) {
                            if ((!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO)) && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                                formatter.applyPattern(mensajesError.getString("val.rcn.doblenafs"));
                                Object[] argumentosMensaje = {
                                    r.getEstadoProceso() != null ? r.getEstadoProceso().getDescripcion().trim() : "",
                                    "SrcWeb",
                                    (r.getPrimerNombreInscrito() != null ? r.getPrimerNombreInscrito().trim() : "")
                                    + (r.getSegundoNombreInscrito() != null ? " " + r.getSegundoNombreInscrito() : ""),
                                    (r.getPrimerApellidoInscrito() != null ? r.getPrimerApellidoInscrito().trim() : "")
                                    + (r.getSegundoApellidoInscrito() != null ? " " + r.getSegundoApellidoInscrito() : ""),
                                    r.getSexo().getDescripcion().trim(),
                                    r.getFechaNacimientoInscrito() != null ? DateOperations.getFechaFormateada(r.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                    r.getCodOficina().getDescripcion().trim()
                                };

                                mensajeDobleIscripcion = formatter.format(argumentosMensaje);
                                return true;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                mensajeDobleIscripcion = mensajesError.getString("msg.error.consulta");
            }
                        
        }
        return false;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que limpia los espacios seguidos de un texto de tipo String.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param cadena objeto String para ser validado.
     * 
     * @return cadenaValida objeto String sin espacios dobles.
     */
    public String validarEspacios(String cadena) {
        String cadenaValida = cadena.replaceAll("\\s{2,}"," ").trim();
        return cadenaValida;
    }

    /**
     * Obtiene el valor del flag mostrarDlgDobleInscripcion.
     * @return El valor de mostrarDlgDobleInscripcion.
     */
    public Boolean getMostrarDlgDobleInscripcion() {
        return mostrarDlgDobleInscripcion;
    } 
    
    /**
     * Cierra el dialogo de doble inscripción y resetea la variable de mostrar 
     * el modal.
     */
    public void cerrarDlgDobleInscripcion() {
        this.mostrarDlgDobleInscripcion = false;
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgDobleInscripcion').hide();"); 
    }
}
