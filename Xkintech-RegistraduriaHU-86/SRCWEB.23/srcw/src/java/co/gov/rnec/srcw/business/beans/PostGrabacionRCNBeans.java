package co.gov.rnec.srcw.business.beans;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.TabChangeEvent;
import org.primefaces.event.UnselectEvent;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.dto.ObservacionesDTO;
import co.gov.rnec.srcw.business.dto.OficinaDTO;
import co.gov.rnec.srcw.business.dto.PostGrabacionRCNDTO;
import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.dto.TipoDocRCxDTO;
import co.gov.rnec.srcw.business.fachadas.FachadaSRCW;
import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AniDao;
import co.gov.rnec.srcw.dataaccess.dao.IAniDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcnDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoDeclaranteJuridicoDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoFiliacionDao;
import co.gov.rnec.srcw.dataaccess.dao.IViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.IVtiDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoDeclaranteJuridicoDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoFiliacionDao;
import co.gov.rnec.srcw.dataaccess.dao.ViewLugarNacimientoDao;
import co.gov.rnec.srcw.dataaccess.dao.VtiDao;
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
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import co.gov.rnec.srcw.model.ViewOficina;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;

import javax.servlet.http.HttpServletRequest;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>Se marca como deprecada ya que no es usada en el aplicativo.</li>
 * </ul>
 * <p>José Polo - 2017-11-09.</p>
 *
 * @author Mauricio Tascon
 */
@Deprecated
@ManagedBean(name = "PostGrabacionRCNBeans")
@ViewScoped
public class PostGrabacionRCNBeans implements Serializable {

    private static final long serialVersionUID = 11000011L;
    private Rcn rcn;
    Rcn rcnPrueba;
    private OficinaDTO oficinaDTO;
    private Oficina compararOficinas;
    private Oficinaantiguo oficinaAntigua;
    private ObservacionesRCN observacionesRCN;
    private FacesMessage message;
    private String nombre1 = null;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private Boolean validacionNuip = true;
    boolean validacionNuipAlfanumerico = true;
    boolean validacionNuipnumerico = true;
    private String comentarioNota;
    private String grupoSang;
    private String factorRh;
    private String sexo;
    private Date horaDeNacimiento;
    private Date fechaN;
    private Date fechaPrueba;
    private Oficina oficina;
    private String descDocumentAntecedente;
    private String sexoMadre;
    private String sexoPadre;

    /**
     * Objeto de la Entidad ViewOficina que llama la vista en la BD sircani y
     * lista todas las oficinas
     */
    private ViewOficina viewOficina;

    private RcnDTO rcnDTO = null;

    private PostGrabacionRCNDTO postGrabacionRCNDTO;

    private IFachadaSRCW fachada;

    private IOficinaAntiguaDao ofinaAntiguaDao;

    private FechaInvalidaDataModel fechaInscripcion;

    private FechaInvalidaDataModel fechaNacimiento;

    private Timestamp initDate;

    /**
     * Objeto que itera las consulta de todas las observaciones por el id del
     * campo
     */
    private ObservacionesDTO observacionesDTO;

    private ObservacionesDTO valueSelected = null;

    /**
     * Objeto que itera las consulta de los departamentos y de los municipios
     */
    private IViewLugarNacimientoDao viewLugarDao;

    private Ani anis;

    private SircTI vti;

    private Locale locale;

    /**
     * Variable que desactiva los campos obligatorios del padre en caso de que
     * el tipo de documento sea "Sin Informacion"
     */
    private Boolean renderedSinInformacionDePadre = false;

    private Boolean renderedTomoYFolioDeMadre = false;

    private Boolean renderedEdicionSeriales = false;

    private Boolean renderedTomoYFolioDePadre = false;

    private Integer folioMadre;

    private Integer tomoMadre;

    private Integer folioPadre;

    private Integer tomoPadre;

    private List<String> tomoYFolioPadres = null;

    private Boolean renderedVerificacion = false;

    private Boolean renderedDescricionTipoAntecedente = false;

    private Boolean nuipAlfanumerico = false;

    private Boolean nuipAlfanumericoValido = false;

    private Boolean nipNumericoDeOnce = false;

    private Boolean nipNumericoDeOnceValido = false;

    private Boolean renderedExistenciaRCN = false;

    private Boolean renderedTipoDeFiliacion = true;

    private List<ObservacionesDTO> asignadasPorSistema = null;

    /**
     * Variable que activa los campos del tipo declarante natural
     */
    private Boolean rendertipoDeclaranteNatural = false;

    /**
     * Variable que Desactiva los campos obligatotios del testigo1 en caso que
     * se elija como clase de documento "Sin testigo"
     */
    private Boolean renderSinTestigo1 = true;

    /**
     * Variable que Desactiva los campos obligatotios del testigo2 en caso que
     * se elija como clase de documento "Sin testigo"
     */
    private Boolean renderSinTestigo2 = true;

    private ITipoDeclaranteJuridicoDao tipoDeclaranteJuridicoDao;

    /**
     * Variable que activa los campos del tipo declarante Juridico
     */
    private Boolean rendertipoDeclaranteJuridico = false;

    /**
     * Variable que activa los campos del Inscrito en caso de que el documento a
     * registrar no exista
     */
    private Boolean renderNumeroDocumentoInscrito = false;

    /**
     * Variable que activa los campos del Inscrito en caso de que el documento a
     * registrar no exista
     */
    private Boolean renderNumeroDocumentoInscritoPorBotonContinuar = false;

    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * por Serial y fecha de Inscripcion
     */
    private Boolean renderedRegistroExpedido = false;

    private Boolean renderedConsultaRegistroExpedido = false;

    /**
     * Variable que activa La DataTable que lista los resultado de la consulta
     * NAFS
     */
    private Boolean renderedNAFS = false;

    /**
     * Variable que renderiza todos los Campos de los implicados despues de
     * consultar sus numeros de documentos en la BD
     */
    private Boolean verificar = false;

    private Boolean PersonaJuridica = false;

    private String serial;

    private String tipoRC = "RCN";

    private String tipoEventoRCx = "PI";

    private Short codDepto = 0;

    private Integer codPais;

    private Integer codPrimeraNacionalidadPais;

    private Integer codSegundaNacionalidadPais;

    private Integer codMpio;

    private int activeSiguiente;

    private int activeAnterior;

    private int codCorreg;

    private String codiOficina;

    private String numeroDocumentoAValidar;

    private String notaOtro;

    /**
     * Lista que persiste todas las observaciones creadas tanto por el sistema
     * como por el usuario Despues se envia dicha lista al metodo
     * insertarObservacionesRCN de la FachadaSRCW para luego persistir todos los
     * datos en la tabla ObservacionesRCN
     */
    private List<ObservacionesRCN> registrosObservacionesRCN = new ArrayList<ObservacionesRCN>();

    /**
     * Lista que obtiene la busqueda del metodo validarRegistroExpedido
     */
    private List<RcnDTO> listExpedidoInscrito = null;

    private List<OficinaDTO> listTipoOficinas;

    /**
     * Lista que obtiene la busqueda del metodo obtenerTodasOficinas() Tanto las
     * nuevas como las antiguas
     */
    private List<ViewOficina> listTodasOficinas;

    private List<ViewOficina> filteredOficina;

    private ViewOficina selectOficina;

    private ViewOficina oficinaSeleccionada;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerLugarDeNacimiento
     */
    private List<ViewLugarNacimiento> listLugarDeNacimiento;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerPaises
     */
    private List<Pais> listPais;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerDeptoPorPais
     */
    private List<ViewLugarNacimiento> listDeptos;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerMunicipiosPorDepto
     */
    private List<ViewLugarNacimiento> listMpios = null;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerCorregimientosPorMpio
     */
    private List<Correg> listCorregs;

    private List<Oficina> listComparar;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerAntecedentesParaRCN
     */
    private List<TipoDocAntecedente> listTipoDocAntecedente;

    /**
     * Lista que Obtiene la busqueda del metodo obtenerAntecedentesParaRCN
     */
    private List<TipoFiliacion> listTipoFiliacion;

    /**
     * Lista que Obtiene la busqueda del metodo
     * obtenerNotasPorTipoDocAntecedente
     */
    private List<Notas> listNotas;

    /**
     * Array que almacena la lista de Notas seleccionadas por el usuario
     */
    private List<Notas> selectListNotas;

    /**
     * Lista que Obtiene la busqueda del metodo buscarNAFS
     */
    private List<RcnDTO> listNAFS;

    /**
     * Lista que obtiene todas las Observaciones con el id del campo
     */
    private List<ObservacionesDTO> listObservacionesDTO;

    /**
     * Lista que se inyecta en la DataTable de las Observaciones;
     */
    private List<ObservacionesDTO> listObservaciones = null;

    /**
     * Lista que se inyecta en la DataTable de las Observaciones;
     */
    private List<ObservacionesDTO> listFinalObservaciones = null;

    private List<ObservacionesDTO> listFinalObservacionesPorSistema = null;

    /**
     * Array que almacena la lista de observaciones seleccionadas por el usuario
     */
    private List<ObservacionesDTO> selectListObservaciones;

    /**
     * Lista que contiente las observaciones seleccionadas para el registro
     */
    private List<ObservacionesRCN> observacionesRCNList;

    private ArrayList<Integer> lista;

    /**
     * Lista que obtiene el tipo de documento Inscrito
     */
    private List<TipoDocRCxDTO> listInscrito;

    /**
     * Lista que obtiene el tipo de documento del padres
     */
    private List<TipoDocRCxDTO> listPadreRCN;

    /**
     * Lista que obtiene el tipo de documento del Declarante
     */
    private List<TipoDocRCxDTO> listDeclarante;

    /**
     * Lista que obtiene el tipo de documento del Declarante Juridico
     */
    private List<TipoDeclaranteJuridico> listDeclaranteJuridico;

    /**
     * Lista que obtiene el tipo de documento de los Testigos
     */
    private List<TipoDocRCxDTO> listTestigos;

    private List<String> selectedFirmas;

    private Set<GrupoSang> listGrupSanguineo;

    /**
     * Lista que obtiene el grupo Sanguineo
     */
    private Set<GrupoSang> listFactorRH;

    private List<Particula> listParticula;

    /**
     * Hace referencia al codigo del campo RCN (tabla CamposRCX) seleccionado
     */
    private Integer codigoCampoRCNSeleccionado;

    public PostGrabacionRCNBeans() {
        rcn = new Rcn();
    }

    @PostConstruct
    public void prepararNuevo() {

        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");

        rcn = new Rcn();
        rcn.setUsuario(u);
        fachada = new FachadaSRCW(o, u);
        viewOficina = new ViewOficina();
        ofinaAntiguaDao = new OficinaAntiguaDao();
        observacionesRCN = new ObservacionesRCN();
        observacionesDTO = new ObservacionesDTO();
        viewLugarDao = new ViewLugarNacimientoDao();
        tipoDeclaranteJuridicoDao = new TipoDeclaranteJuridicoDao();
        listFinalObservaciones = new ArrayList<ObservacionesDTO>();
        codiOficina = null;
        activeSiguiente = 0;
        activeAnterior = 0;
        rcn.setSerial(serial);
        rcn.setSexo(new Sexo());
        rcn.setTomo(null);
        rcn.setFolio(null);
        rcn.setCorregNacimientoInscrito(new Correg());
        rcn.setTipoDocAntecedente(new TipoDocAntecedente());
        rcn.setCodOficina(new Oficina());
        rcn.setTipoDocAntecedente(new TipoDocAntecedente());
        rcn.setClaseDocIdentidadInscrito(new ClaseDoc());
        rcn.setClaseDocIdentidadMadre(new ClaseDoc());
        rcn.setClaseDocIdentidadPadre(new ClaseDoc());
        rcn.setClaseDocIdentidadTestigo1(new ClaseDoc());
        rcn.setClaseDocIdentidadTestigo2(new ClaseDoc());
        rcn.setClaseDocIdentidadDeclarante(new ClaseDoc());
        rcn.setEstadoProceso(new Estados());
        rcn.setTipoFiliacion(new TipoFiliacion());
        rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));
        rcn.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico());
        rcn.setPrimeraNacionalidadInscrito(new Pais(codPrimeraNacionalidadPais));
        rcn.setSegundaNacionalidadInscrito(new Pais(codSegundaNacionalidadPais));
        rcn.setPrimeraNacionalidadMadre(new Pais());
        rcn.setPrimeraNacionalidadPadre(new Pais());
        rcn.setPrimeraNacionalidadInscrito(new Pais());
        rcn.setPaisNacimientoInscrito(new Pais());
        rcn.setDeptoNacimientoInscrito(new Depto());
        rcn.setMpioNacimientoInscrito(new Mpio());
        rcn.setCorregNacimientoInscrito(new Correg());

        rcn.setIpUsuario(getIpClient());
        notas = new Notas();

        tomoYFolioPadres = new ArrayList<String>();

        /**
         * Lita todos los paises
         */
        listPais = new ArrayList<Pais>();

        /**
         * Lista los Departamentos
         */
        listDeptos = new ArrayList<ViewLugarNacimiento>();

        /**
         * Lista los Municipios
         */
        listMpios = new ArrayList<ViewLugarNacimiento>();

        /**
         * Lista los Corregimientos
         */
        listCorregs = new ArrayList<Correg>();

        listLugarDeNacimiento = new ArrayList<ViewLugarNacimiento>();

        listTipoDocAntecedente = new ArrayList<TipoDocAntecedente>();

        selectListObservaciones = new ArrayList<ObservacionesDTO>();

        listFinalObservacionesPorSistema = new ArrayList<ObservacionesDTO>();

        /**
         * Lista donde se almacena las obasevaciones seleccionadas por el
         * usuario
         */
        listFinalObservaciones = new ArrayList<ObservacionesDTO>();

        /**
         * Lista que obtiene todas las notas
         */
        listNotas = new ArrayList<Notas>();

        /**
         * Parametro de busqueda para todo tipo de documentos *
         */
        boolean aplica = true;
        /**
         * Se obtine la lista del tipo de documento del padre que aplicada para
         * RCN, por medio de los parametros
         *
         * @tipoDocumento(RCN)
         * @Implicado(EP)
         * @TipoEvento(PI)
         * @aplica(true) esta consulta se obtiene de la fachada invocando el
         * metodo buscarTipoDocumentoPadreRCN
         */
        listPadreRCN = fachada.buscarTipoDocumentoPadreRCN(PropertyGetter
                .getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
                .getConfigProperty("IMPLICADO_EL_PADRE"), PropertyGetter
                .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
                aplica);

        /**
         * Se obtine la lista del tipo de documento del Inscrito que aplicada
         * para RCN, por medio de los parametros
         *
         * @tipoDocumento(RCN)
         * @Implicado(EI)
         * @TipoEvento(PI)
         * @aplica(true) esta consulta se obtiene de la fachada invocando el
         * metodo buscarTipoDocumentoInscritoRCN
         */
        listInscrito = fachada.buscarTipoDocumentoInscritoRCN(PropertyGetter
                .getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
                .getConfigProperty("IMPLICADO_EL_INSCRITO"), PropertyGetter
                .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
                aplica);

        /**
         * Se obtine la lista del tipo de documento del Declarante que aplicada
         * para RCN, por medio de los parametros
         *
         * @tipoDocumento (RCN)
         * @Implicado (DE)
         * @TipoEvento (PI)
         * @aplica(true) esta consulta se obtiene de la fachada invocando el
         * metodo buscarTipoDocumentoDeclaranteRCN
         */
        listDeclarante = fachada
                .buscarTipoDocumentoDeclaranteRCN(
                        PropertyGetter
                                .getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                        PropertyGetter
                                .getConfigProperty("IMPLICADO_EL_DENUNCIANTE"),
                        PropertyGetter
                                .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
                        aplica);

        listDeclaranteJuridico = tipoDeclaranteJuridicoDao
                .buscarTipoDocumentoDeclaranteJuridicoRCN(
                        PropertyGetter
                                .getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                        PropertyGetter
                                .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
                        aplica);

        /**
         * Se obtine la lista del tipo de documento de los Testigos que aplicada
         * para RCN, por medio de los parametros
         *
         * @tipoDocumento (RCN)
         * @Implicado (TI)
         * @TipoEvento (PI)
         * @aplica(true) esta consulta se obtiene de la fachada invocando el
         * metodo buscarTipoDocumentoTestigosRCN
         */
        listTestigos = fachada.buscarTipoDocumentoTestigosRCN(PropertyGetter
                .getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), PropertyGetter
                .getConfigProperty("IMPLICADO_EL_TESTIGO"), PropertyGetter
                .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"),
                aplica);

        listLugarDeNacimiento = fachada.obtenerLugardeNacimiento();
        listTipoDocAntecedente = fachada.obtenerAntecedentesParaRCN(tipoRC,
                tipoEventoRCx);
        listTodasOficinas = fachada.obtenerTodasOficinas();
        listPais = viewLugarDao.obtenerPaises();

        // listMpios = fachada.obtenerMunicipiosPorDepto(codPais, codDepto);
//		IRcnDao rcnDao = new RcnDao();
//		rcnPrueba = rcnDao.buscarPorId(12);
//		edicionSeriales(rcnPrueba); 
        inicializarEdicionSeriales();

    }

    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;

    public void cancelar() {
        renderedNAFS = false;
        prepararNuevo();
    }

    @ManagedProperty(value = "#{serialInternoBean}")
    private SerialInternoBean serialInternoBean;
    private Notas notas;

    public void inicializarEdicionSeriales() {
        Rcn rcnEditar = new Rcn();
        if (edicionSerialesSessionBean.getRcxSeleccionado() != null
                && edicionSerialesSessionBean.getRcxSeleccionado().getRcn() != null) {
            rcnEditar = edicionSerialesSessionBean.getRcxSeleccionado().getRcn();
            edicionSeriales(rcnEditar);

        }
        edicionSerialesSessionBean.setRcxSeleccionado(null);
    }

    /**
     * Validacion de pestanas Por opcion de Serial
     *
     * @param evt
     */
    public void tabChangeListenerSerial(TabChangeEvent evt) {
        
        boolean valido = false;
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean validoFechaNacimiento = false;
        boolean validoSexo = false;
        boolean validoOficina = false;
        boolean validarDocumento = false;
        String msg = null;

        String idTomoMadre = String.valueOf(tomoMadre);
        String idFolioMadre = String.valueOf(folioMadre);
        String idTomoPadre = String.valueOf(tomoPadre);
        String idFolioPadre = String.valueOf(folioPadre);

        if (activeSiguiente > 0) {
            renderedVerificacion = true;
        } else {
            renderedVerificacion = false;
        }

        switch (activeAnterior) {
            case 0:
                if (activeSiguiente > activeAnterior) {

                    valido = renderedRegistroExpedido;

                    if (valido) {

                        valido = (validarCampoRequerido(rcn.getSerial(),
                                "frmNuevo:tvPestanas:idSerial"));

                        if (renderedConsultaRegistroExpedido) {
                            valido = false;
                            msg = "No se puede continuar, Se encontraron Registros por "
                                    + "serial, fecha de inscripcion y numero de documento";
                            mostrarMensajeError(msg);

                        }

                        if (valido) {
                            activeAnterior = activeSiguiente;

                        } else {
                            activeSiguiente = activeAnterior;
                        }

                        if (activeSiguiente > 0 && valido) {
                            renderedVerificacion = true;
                        } else {
                            renderedVerificacion = false;
                        }

                    } else {
                        activeSiguiente = activeAnterior;

                    }
                }

                break;

            case 1:
                if (activeSiguiente > activeAnterior) {
                    if (verificar) {
                        validoApellido = (validarCampoRequeridoPrimerApellido(
                                rcn.getPrimerApellidoInscrito(),
                                "frmNuevo:tvPestanas:idPrimerApellidoI"));
                        validoNombre = (validarCampoRequeridoPrimerNombre(
                                rcn.getPrimerNombreInscrito(),
                                "frmNuevo:tvPestanas:idPrimerNombreI"));

                        validoFechaNacimiento = (validarCampoFechaNacimiento(
                                fechaNacimiento, "frmNuevo:tvPestanas:calendar"));

                        validoSexo = (validarCampoSexo(sexo,
                                "frmNuevo:tvPestanas:idSexo"));

                        validoOficina = (validarCampoRequeridoOficina(codiOficina,
                                "frmNuevo:tvPestanas:listOficina"));

                        valido = validoApellido && validoNombre
                                && validoFechaNacimiento && validoSexo && validoOficina;

                        if (valido) {
                            if (rcn.getNumeroDocIdentidadInscrito() != null && !rcn.getNumeroDocIdentidadInscrito().equals("")) {
                                validarDocumento = validarNumDocClase(rcn
                                        .getNumeroDocIdentidadInscrito());

                                if (validacionNuip) {
                                    valido = true;
                                } else {
                                    valido = false;
                                    msg = "Documento Nuip no es valido: la fecha de "
                                            + "inscripcion es superior al 1 de marzo del 2004 "
                                            + "Nuip debe ser numerico";
                                    mostrarMensajeError(msg);
                                }
                            }
                        }

                        if (valido) {
                            validarFechaNacimiento();
                            asignarObservacionesGrupoSanguineo();
                            asignarObservacionesNumeroDocInscrito();
                            asignarObservacionesFechaInscripcion();
                            activeAnterior = activeSiguiente;

                        } else {
                            activeSiguiente = activeAnterior;
                        }

                        if (activeSiguiente > 0 && valido) {
                            renderedVerificacion = true;
                        } else {
                            renderedVerificacion = false;
                        }

                    } else {
                        activeAnterior = activeSiguiente;
                    }
                } else {
                    activeAnterior = activeSiguiente;
                }

                break;

            case 2:
                if (activeSiguiente > activeAnterior) {
                    if (!verificar && rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                            && verificar
                            && rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    }

                    //Valido que el boton verificar lo hayan oprimido, en caso contrario, se puede avanzar entre las pestanas
                    if (verificar) {
                        boolean nombreMadre = true;
                        boolean apellidoMadre = true;
                        boolean nombrePadre = true;
                        boolean apellidoPadre = true;

                        //Valido que la clase del documento de la Madre sea Diferente de "Sin Informacion"
                        if (!rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {

                            //Si se cumple la condicion, valido los campos obligatorios de la Madre
                            nombreMadre = (validarCampoRequeridoPrimerApellido(rcn.getPrimerApellidoMadre(), "frmNuevo:tvPestanas:idsPrimerApellidoMadre"));
                            apellidoMadre = (validarCampoRequeridoPrimerNombre(rcn.getPrimerNombreMadre(), "frmNuevo:tvPestanas:idPrimerNombreMadre"));
                            valido = nombreMadre && apellidoMadre;
                        }

                        //Valido que la clase del documento del Padre sea Diferente de "Sin Informacion"
                        if (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {

                            //Si se cumple la condicion, valido los campos obligatorios del Padre
                            nombrePadre = (validarCampoRequeridoPrimerApellido(rcn.getPrimerApellidoPadre(), "frmNuevo:tvPestanas:idsPrimerApellidoPadre"));
                            apellidoPadre = (validarCampoRequeridoPrimerNombre(rcn.getPrimerNombrePadre(), "frmNuevo:tvPestanas:idPrimerNombrePadre"));
                        }

                        //Asigno los resultados de los campos obligatorios de la madre y el padre
                        valido = nombreMadre && apellidoMadre && nombrePadre && apellidoPadre;
                        //valido si la clase del documento de la Madre es de Tomo Y Folio
                        if (renderedTomoYFolioDeMadre) {
                            tomoYFolioPadres = new ArrayList<String>();
                            tomoYFolioPadres.add(idTomoMadre);
                            tomoYFolioPadres.add(idFolioMadre);
                            rcn.setNumDocIdentidadMadre(TomoYfolioPadresToString(tomoYFolioPadres));
                        }

                        //valido si la clase del documento del Padre es de Tomo Y Folio
                        if (renderedTomoYFolioDePadre) {
                            tomoYFolioPadres = new ArrayList<String>();
                            tomoYFolioPadres.add(idTomoPadre);
                            tomoYFolioPadres.add(idFolioPadre);
                            rcn.setNumeroDocIdentidadPadre(TomoYfolioPadresToString(tomoYFolioPadres));
                        }

                        //Si valido es true, continuo en la siguiente pestana, en caso contrario, no se avanza de pestana                       
                        if (valido) {
                            activeAnterior = activeSiguiente;
                        } else {
                            activeSiguiente = activeAnterior;
                        }

                    } else {
                        activeAnterior = activeSiguiente;
                    }

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 3:
                if (activeSiguiente > activeAnterior) {
                    if (verificar) {

                        if (rendertipoDeclaranteNatural) {
                            if (!rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("")
                                    && !rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("")
                                    && !rcn.getClaseDocIdentidadDeclarante()
                                            .getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {

                                if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE"),
                                        PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA"))) {

                                    eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA"),
                                            PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE"));
                                }

                                valido = (validarCampoRequeridoPrimerApellido(
                                        rcn.getPrimerApellidoDeclarante(),
                                        "frmNuevo:tvPestanas:idPrimerApellidoDeclaranteNatural"));

                                valido = (validarCampoRequeridoPrimerNombre(
                                        rcn.getPrimerNombreDeclarante(),
                                        "frmNuevo:tvPestanas:idPrimerNombreDeclaranteNatural"));

                                if (valido) {
                                    activeAnterior = activeSiguiente;
                                } else {
                                    activeSiguiente = activeAnterior;
                                }

                            } else {
                                asignarObservacionesTipoDeclarante();
                                activeAnterior = activeSiguiente;
                            }

                        } else {
                            activeAnterior = activeSiguiente;
                        }

                    } else {
                        activeAnterior = activeSiguiente;
                    }
                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 4:
                if (activeSiguiente > activeAnterior) {

                    if (verificar) {
                        if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {

                            valido = (validarCampoRequeridoPrimerApellido(
                                    rcn.getPrimerApellidoTestigo1(),
                                    "frmNuevo:tvPestanas:idPrimerApellidoTestigo1"));

                            valido = (validarCampoRequeridoPrimerNombre(
                                    rcn.getPrimerNombreTestigo1(),
                                    "frmNuevo:tvPestanas:idPrimerNombreTestigo1"));

                            if (valido) {
                                activeAnterior = activeSiguiente;
                            } else {
                                activeSiguiente = activeAnterior;
                            }

                        }

                        if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(
                                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {

                            valido = (validarCampoRequeridoPrimerApellido(
                                    rcn.getPrimerApellidoTestigo2(),
                                    "frmNuevo:tvPestanas:idPrimerApellidoTestigo2"));

                            valido = (validarCampoRequeridoPrimerNombre(
                                    rcn.getPrimerNombreTestigo2(),
                                    "frmNuevo:tvPestanas:idPrimerNombreTestigo2"));

                            if (valido) {
                                asignarObservacionesTestigos();
                                activeAnterior = activeSiguiente;
                            } else {
                                activeSiguiente = activeAnterior;
                            }

                        } else {

                            activeAnterior = activeSiguiente;
                        }
                        asignarObservacionesTestigos();

                    } else {
                        activeAnterior = activeSiguiente;
                    }

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 5:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 6:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 7:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

        }
    }

    /**
     * Validacion de pestanas Tomo y Folio
     * @param evt
     */
    public void tabChangeListenerTomoYFolio(TabChangeEvent evt) {
        boolean valido = false;
        boolean validarDocumento = false;
        boolean validoPadre = false;
        String msg;
        String idTomoMadre = String.valueOf(tomoMadre);
        String idFolioMadre = String.valueOf(folioMadre);
        String idTomoPadre = String.valueOf(tomoPadre);
        String idFolioPadre = String.valueOf(folioPadre);

        if (activeSiguiente > 0) {
            renderedVerificacion = true;
        } else {
            renderedVerificacion = false;
        }

        /**
         * Caso 0: Pestana del inscrito Caso 1: Pestana de los padres Caso 2:
         * Pestana del declarante Caso 3: Pestana de los Testigos Caso 4:
         * Pestana de las firmas Caso 5: Pestana de las Notas
         */
        if (activeAnterior == 0 && activeSiguiente == 2
                && renderNumeroDocumentoInscrito) {
            activeAnterior = 1;
        }

        switch (activeAnterior) {

            case 0:
                if (activeSiguiente > activeAnterior) {

                    validarExistenciaDeUnInscrito();
                    valido = renderedNAFS;

                    if (valido) {
                        if (rcn.getNumeroDocIdentidadInscrito() != null && !rcn.getNumeroDocIdentidadInscrito().equals("")) {
                            validarDocumento = validarNumDocClase(rcn.getNumeroDocIdentidadInscrito());
                            if (validacionNuip) {
                                valido = true;
                            } else {
                                valido = false;
                                msg = "Documento Nuip no es valido: la fecha de "
                                        + "inscripcion es superior al 1 de marzo del 2004 "
                                        + "Nuip debe ser numerico";
                                mostrarMensajeError(msg);
                            }
                        }

                        if (valido) {
                            asignarObservacionesGrupoSanguineo();
                            asignarObservacionesNumeroDocInscrito();
                            activeAnterior = activeSiguiente;
                        } else {

                            activeSiguiente = activeAnterior;
                        }

                    } else {

                        activeSiguiente = activeAnterior;
                    }

                    if (activeSiguiente > 0 && valido) {
                        renderedVerificacion = true;
                    } else {
                        renderedVerificacion = false;
                    }
                }

                break;

            case 1:
                if (activeSiguiente > activeAnterior) {
                    if (!verificar && rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                            && verificar
                            && rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                        validoPadre = true;
                    }

                    //Valido que el boton verificar lo hayan oprimido, en caso contrario, se puede avanzar entre las pestanas
                    if (verificar) {
                        boolean nombreMadre = true;
                        boolean apellidoMadre = true;
                        boolean nombrePadre = true;
                        boolean apellidoPadre = true;

                        //Valido que la clase del documento de la Madre sea Diferente de "Sin Informacion"
                        if (!rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {

                            //Si se cumple la condicion, valido los campos obligatorios de la Madre
                            nombreMadre = (validarCampoRequeridoPrimerApellido(rcn.getPrimerApellidoMadre(), "frmNuevo:tvPestanas:idsPrimerApellidoMadre"));
                            apellidoMadre = (validarCampoRequeridoPrimerNombre(rcn.getPrimerNombreMadre(), "frmNuevo:tvPestanas:idPrimerNombreMadre"));
                            valido = nombreMadre && apellidoMadre;

                        }
                        //Valido que la clase del documento del Padre sea Diferente de "Sin Informacion"
                        if (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {

                            //Si se cumple la condicion, valido los campos obligatorios del Padre
                            nombrePadre = (validarCampoRequeridoPrimerApellido(rcn.getPrimerApellidoPadre(), "frmNuevo:tvPestanas:idsPrimerApellidoPadre"));
                            apellidoPadre = (validarCampoRequeridoPrimerNombre(rcn.getPrimerNombrePadre(), "frmNuevo:tvPestanas:idPrimerNombrePadre"));

                        }

                        //Asigno los resultados de los campos obligatorios de la madre y el padre
                        valido = nombreMadre && apellidoMadre && nombrePadre && apellidoPadre;
                        //valido si la clase del documento de la Madre es de Tomo Y Folio
                        if (renderedTomoYFolioDeMadre) {
                            tomoYFolioPadres = new ArrayList<String>();
                            tomoYFolioPadres.add(idTomoMadre);
                            tomoYFolioPadres.add(idFolioMadre);
                            rcn.setNumDocIdentidadMadre(TomoYfolioPadresToString(tomoYFolioPadres));
                        }

                        //valido si la clase del documento del Padre es de Tomo Y Folio
                        if (renderedTomoYFolioDePadre) {
                            tomoYFolioPadres = new ArrayList<String>();
                            tomoYFolioPadres.add(idTomoPadre);
                            tomoYFolioPadres.add(idFolioPadre);
                            rcn.setNumeroDocIdentidadPadre(TomoYfolioPadresToString(tomoYFolioPadres));
                        }

                        //Si valido es true, continuo en la siguiente pestana, en caso contrario, no se avanza de pestana                       
                        if (valido) {
                            activeAnterior = activeSiguiente;
                        } else {
                            activeSiguiente = activeAnterior;
                        }

                    } else {
                        activeAnterior = activeSiguiente;
                    }

                } else {
                    activeAnterior = activeSiguiente;
                }

                break;

            case 2:
                if (activeSiguiente > activeAnterior) {
                    if (verificar) {

                        if (rendertipoDeclaranteNatural) {
                            if (!rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("")
                                    && !rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("")
                                    && !rcn.getClaseDocIdentidadDeclarante()
                                            .getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {

                                if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE"),
                                        PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA"))) {

                                    eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA"),
                                            PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE"));
                                }

                                valido = (validarCampoRequeridoPrimerApellido(
                                        rcn.getPrimerApellidoDeclarante(),
                                        "frmNuevo:tvPestanas:idPrimerApellidoDeclaranteNatural"));

                                valido = (validarCampoRequeridoPrimerNombre(
                                        rcn.getPrimerNombreDeclarante(),
                                        "frmNuevo:tvPestanas:idPrimerNombreDeclaranteNatural"));

                                if (valido) {
                                    activeAnterior = activeSiguiente;
                                } else {
                                    activeSiguiente = activeAnterior;
                                }

                            } else {
                                asignarObservacionesTipoDeclarante();
                                activeAnterior = activeSiguiente;
                            }

                        } else {
                            activeAnterior = activeSiguiente;
                        }

                    } else {
                        activeAnterior = activeSiguiente;
                    }
                } else {
                    activeAnterior = activeSiguiente;
                }

                break;

            case 3:
                if (activeSiguiente > activeAnterior) {

                    if (verificar) {
                        if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {

                            valido = (validarCampoRequeridoPrimerApellido(
                                    rcn.getPrimerApellidoTestigo1(),
                                    "frmNuevo:tvPestanas:idPrimerApellidoTestigo1"));

                            valido = (validarCampoRequeridoPrimerNombre(
                                    rcn.getPrimerNombreTestigo1(),
                                    "frmNuevo:tvPestanas:idPrimerNombreTestigo1"));

                            if (valido) {
                                activeAnterior = activeSiguiente;
                            } else {
                                activeSiguiente = activeAnterior;
                            }

                        }

                        if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("")
                                && !rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(
                                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {

                            valido = (validarCampoRequeridoPrimerApellido(
                                    rcn.getPrimerApellidoTestigo2(),
                                    "frmNuevo:tvPestanas:idPrimerApellidoTestigo2"));

                            valido = (validarCampoRequeridoPrimerNombre(
                                    rcn.getPrimerNombreTestigo2(),
                                    "frmNuevo:tvPestanas:idPrimerNombreTestigo2"));

                            if (valido) {
                                asignarObservacionesTestigos();
                                activeAnterior = activeSiguiente;
                            } else {
                                activeSiguiente = activeAnterior;
                            }

                        } else {

                            activeAnterior = activeSiguiente;
                        }
                        asignarObservacionesTestigos();

                    } else {
                        activeAnterior = activeSiguiente;
                    }

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 4:
                if (activeSiguiente > activeAnterior) {
                    if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null
                            && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("")
                            && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("CN")
                            || (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("SI"))
                            || (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("TE"))) {

                        asignarNotasPortipoAntecedente();

                    } else {
                        selectListNotas.remove(notas);
                    }

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 5:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

            case 6:
                if (activeSiguiente > activeAnterior) {

                    activeAnterior = activeSiguiente;

                } else {
                    activeAnterior = activeSiguiente;
                }
                break;

        }
    }

    /**
     * Validacio de los campos requeridos
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequerido(String campo, String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, "Campo requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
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
     * Validacion del campo requerido de TOMO
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoTomo(String campo, String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente,
                    "Campo numero de Tomo es requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de Folio
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoFolio(String campo, String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente,
                    "Campo numero de Folio es requerido");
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
     * Validacion del campo requerido de PrimerNombre Para cualquier implicado
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoRequeridoOficina(String campo,
            String idComponente) {
        if (campo == null || campo.equals("") || campo.equals("0")) {
            mostrarMensajeError(idComponente, "Campo Oficina es Requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido de Fecha de Nacimiento
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoFechaNacimiento(FechaInvalidaDataModel campo,
            String idComponente) {
        if (campo == null || campo.equals("")) {
            mostrarMensajeError(idComponente,
                    "Campo Fecha de Nacimiento es Requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    /**
     * Validacion del campo requerido del Sexo
     * @param campo
     * @param idComponente
     * @return 
     */
    public boolean validarCampoSexo(String campo, String idComponente) {
        if (campo == null || campo.equals("-")) {
            mostrarMensajeError(idComponente, "Campo Sexo es Requerido");
            activeSiguiente = activeAnterior;
            return false;
        } else {
            return true;
        }
    }

    public void mostrarMensajeError(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Error", mensaje));

    }

    public void mostrarMensajeError(String idComponente, String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(idComponente, new FacesMessage(
                FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    public void mostrarMensajeInformacion(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Informacion", mensaje));
    }

    /**
     * Valido si el tipo de declarante es Juridico o Natural Este metodo se hace
     * con el fin de dar manejo a la validacion por pestanas en caso de que se
     * selecciones una perosna juridica el tipo de documento del declarante sera
     * con "SI" si es natural, el usuario debe elegir una clase de documento
     * para el declarante y los campos primer nombre y primer apellido, son
     * obligatorios toda esta validacion, se realiza en las pestanas
     */
    public void validarTipodeclarante() {
        String msg;
        if (rcn.getTipoDeclarante() != null
                && rcn.getTipoDeclarante().equals('J')) {
            rendertipoDeclaranteJuridico = rcn.getTipoDeclarante().equals('J');
            msg = "Si el Tipo de Declarante Juridico esta errado o no existe en la lista o esta vacio, "
                    + " seleccione ENTIDAD ";
            mostrarMensajeInformacion(msg);
            rcn.getClaseDocIdentidadDeclarante().setClaseDoc("SI");

        } else {
            rendertipoDeclaranteJuridico = false;
        }

        if (rcn.getTipoDeclarante() != null
                && rcn.getTipoDeclarante().equals('N')) {
            rendertipoDeclaranteNatural = rcn.getTipoDeclarante().equals('N');
        } else {
            rendertipoDeclaranteNatural = false;
        }

    }

    /**
     * Valido si el tipo de documento de los testigos es sin tentigo, para no
     * validar los campos requeridos en los testigos 1 y 2 y prmitir desplazarme
     * entre pestanas
     */
    public void validarTestigos() {
        if (rcn.getClaseDocIdentidadTestigo1()
                .getClaseDoc()
                .equals(PropertyGetter
                        .getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
            renderSinTestigo1 = false;
        } else {
            renderSinTestigo1 = true;
        }

        if (rcn.getClaseDocIdentidadTestigo2()
                .getClaseDoc()
                .equals(PropertyGetter
                        .getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
            renderSinTestigo2 = false;
        } else {
            renderSinTestigo2 = true;
        }

    }

    /**
     * Valido si el tipo de documento de los testigos es sin tentigo, para no
     * validar los campos requeridos en los testigos 1 y 2 y prmitir desplazarme
     * entre pestanas
     */
    public void validarPadreSinInformacion() {
        if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                && rcn.getClaseDocIdentidadPadre()
                        .getClaseDoc()
                        .equals(PropertyGetter
                                .getConfigProperty("SIN_INFORMACION"))) {
            renderedSinInformacionDePadre = true;
        }

    }

    /**
     * Valido si la clase de documento de la Madre es de tomo y Folio
     * @return 
     */
    public boolean validarMadreConTF() {
        if (rcn.getClaseDocIdentidadMadre().getClaseDoc() != null
                && rcn.getClaseDocIdentidadMadre()
                        .getClaseDoc()
                        .equals(PropertyGetter
                                .getConfigProperty("TIPO_DOCUMENTO_TOMO_FOLIO"))) {
            renderedTomoYFolioDeMadre = true;
        } else {
            renderedTomoYFolioDeMadre = false;
        }
        return renderedTomoYFolioDeMadre;

    }

    /**
     * Valido si la clase de documento del Padre es de tomo y Folio
     * @return 
     */
    public boolean validarPadreConTF() {
        if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                && rcn.getClaseDocIdentidadPadre()
                        .getClaseDoc()
                        .equals(PropertyGetter
                                .getConfigProperty("TIPO_DOCUMENTO_TOMO_FOLIO"))) {
            renderedTomoYFolioDePadre = true;
        } else {
            renderedTomoYFolioDePadre = false;
        }
        return renderedTomoYFolioDePadre;

    }

    /**
     * <p>Valido la estructura del documento del inscrito La primera validacion se
     * realiza mediante una longitud de 11 digitos el cual corresponde a un nip
     * y debe tener las siguiente estructra los primeros 6 digitos corresponden
     * a la fecha de Nacimiento las ultimas cinco posiciones del NIP,
     * corresponden a un consecutivo</p>
     * 
     * <p>La Segunda validacion es Entre 1 y 9 digitos (1-999999999), caso en el
     * cual el nnmero es un NUIP</p>
     * 
     * <p>La Tercera validacion es un numero NUIP el cual tiene una longitud de 10
     * digitos y alfa numerico. comprendido entre (1000 millones 1999 millones)
     * los primeros 3 digitos corresponden a un codigo de oficina, los ultios 7
     * digitos son numericos</p>
     * 
     * @param numDoc
     * @return 
     */
    public boolean validarNumDocClase(String numDoc) {
        boolean valido = false;
        boolean validacion1 = false;
        boolean validacion2 = false;
        boolean validacion3 = false;
        boolean nuipnumerico = false;

        String numero = null;
        int numMaxOnce = 11;
        

        SimpleDateFormat formatoDelTexto = new SimpleDateFormat("yyyy/MM/dd");
        String fechaComparar = PropertyGetter
                .getConfigProperty("FECHA_MAYOR_O_IGUAL_A_2004");
        Date fechaAlmacenaComparar = null;
        try {
            fechaAlmacenaComparar = formatoDelTexto.parse(fechaComparar);
        } catch (ParseException e) {

            e.printStackTrace();
        }

        if (numDoc != null && !numDoc.isEmpty()) {
            /**
             * si longitud del docuento del inscrito es igual a 11 digitos
             */
            if (numDoc.length() == numMaxOnce) {
                nipNumericoDeOnce = true;
                String fecha = numDoc.substring(0, 6);
                String fchNac = null;

                if (rcn.getFechaNacimientoInscrito() != null) {
                    fchNac = DateOperations.getFechaFormateada(
                            rcn.getFechaNacimientoInscrito(), "yyMMdd");
                }
                String consecutivo = numDoc.substring(6);
                Pattern patron6Digitos = Pattern.compile("[0-9]*$");
                Matcher comparador = patron6Digitos.matcher(consecutivo);

                validacion1 = comparador.matches();
                /**
                 * Verificar que los primeros 6 digitos correspondes a la fecha
                 * de nacimiento
                 */
                if (fecha.equals(fchNac) && validacion1) {
                    validacion1 = true;
                    nuipnumerico = true;
                    nipNumericoDeOnceValido = true;
                    numero = "nip";
                } else {
                    validacion1 = false;
                    nipNumericoDeOnceValido = false;
                }
            }

            if (numDoc.length() >= 1 && numDoc.length() <= 9) {
                numero = "nuip";

                /**
                 * Verificar que los caracteres esten entre (1-999999999)
                 */
                Pattern patronNumerico = Pattern.compile("^[0-9]*$");
                Matcher comparadorNumerico = patronNumerico.matcher(numDoc);
                boolean validacionInterna2 = false;
                if (comparadorNumerico.matches()) {
                    nuipnumerico = true;
                    Integer consecutivoInt = Integer.parseInt(numDoc);
                    if (consecutivoInt >= 1 && consecutivoInt <= 999999999) {
                        validacionInterna2 = true;
                    }
                }
                validacion2 = validacionInterna2;
                validacionNuipnumerico = validacionInterna2;

            }

            if (numDoc.length() == 10) {
                numero = "nuip";

                /**
                 * Verificar que los caracteres esten entre (1-999999999)
                 */
                Pattern patronNumerico = Pattern.compile("^[0-9]*$");
                Matcher comparadorNumerico = patronNumerico.matcher(numDoc);
                boolean validacionInterna2 = false;
                if (comparadorNumerico.matches()) {
                    nuipnumerico = true;
                    Integer consecutivoInt = Integer.parseInt(numDoc.toString());
                    if (consecutivoInt >= 1000000000 && consecutivoInt <= 1999999999) {
                        validacionInterna2 = true;
                    }
                }
                validacion2 = validacionInterna2;
                validacionNuipnumerico = validacionInterna2;

            }

            if (numDoc.length() >= 1 && numDoc.length() <= 10 && nuipnumerico == false) {
                numero = "nuip";
                nuipAlfanumerico = true;

                /**
                 * Verificar que los 3 primeros caracteres sean alfanumericos
                 */
                String codOficina = numDoc.substring(0, 3);
                Pattern patronAlfanumerico = Pattern.compile("^\\d+$");
                Matcher comparadorAlfaNumerico = patronAlfanumerico.matcher(codOficina);
                boolean validacionInterna1 = !comparadorAlfaNumerico.matches();

                /**
                 * Verificar que los caracteres esten entre (1000 milones -
                 * 19999 millones)
                 */
                String consecutivo = numDoc.substring(3);
                Pattern patronNumerico = Pattern.compile("^[0-9]*$");
                Matcher comparadorNumerico = patronNumerico.matcher(consecutivo);
                boolean validacionInterna2 = false;
                if (comparadorNumerico.matches()) {
                    Integer consecutivoInt = Integer.parseInt(consecutivo);
                    if (consecutivoInt >= 300000) {
                        validacionInterna2 = true;
                    }
                }
                validacion3 = validacionInterna1 && validacionInterna2;
                if (validacion3) {
                    nuipAlfanumericoValido = true;
                }
            }

            valido = validacion1 || validacion2 || validacion3;
        }

        if (rcn.getFechaInscripcion() != null
                && !rcn.getFechaInscripcion().before(fechaAlmacenaComparar)) {
            if (nuipnumerico) {
                valido = true;
                validacionNuip = true;
            } else {
                valido = false;
                validacionNuip = false;
            }
        } else {
            validacionNuip = true;
        }
        return valido;

    }

    public void validarFechas() {
        String msg = null;
        rcn.setFechaInscripcion(null);
        rcn.setFechaNacimientoInscrito(null);

        if (fechaInscripcion != null) {
            rcn.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (fechaInscripcion.getFechaString() != null) {
                rcn.setFechaInscripcionINV(fechaInscripcion.getFechaString());

            }
        }

        if (rcn.getFechaInscripcion() == null) {
            msg = "La Fecha de Inscripcion esta vacia o no es valida";
            mostrarMensajeInformacion(msg);
        }

        if (fechaNacimiento != null) {
            rcn.setFechaNacimientoInscrito(fechaNacimiento.getFechaDate());
            if (fechaNacimiento.getFechaString() != null) {
                rcn.setFechaNacimientoInscritoINV(fechaNacimiento.getFechaString());

            }
        }

        if (rcn.getFechaNacimientoInscrito() == null) {
            msg = "La Fecha de Nacimiento esta vacia o no es valida";
            mostrarMensajeInformacion(msg);
        }
    }

    public void validarFechaInscripcion() {
        if (rcn.getFechaInscripcion() == null) {
            rcn.setFechaInscripcion(rcn.getFechaNacimientoInscrito());

        }
    }

    public void validarFechaNacimiento() {
        String msg = null;

        rcn.setFechaNacimientoInscrito(null);
        if (fechaNacimiento != null) {
            rcn.setFechaNacimientoInscrito(fechaNacimiento.getFechaDate());
            if (fechaNacimiento.getFechaString() != null) {
                rcn.setFechaNacimientoInscritoINV(fechaNacimiento.getFechaString());
            }
        }

        if (rcn.getFechaNacimientoInscrito() == null) {
            msg = "La Fecha de Nacimiento esta vacia o no es valida";
            mostrarMensajeInformacion(msg);
        }
    }

    public void validarFechaInscripcionPorSerial() {
        String msg = null;
        rcn.setFechaInscripcion(null);
        if (fechaInscripcion != null) {
            rcn.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (fechaInscripcion.getFechaString() != null) {
                rcn.setFechaInscripcionINV(fechaInscripcion.getFechaString());

            }
        }

        if (rcn.getFechaInscripcion() == null) {
            msg = "La Fecha de Inscripcion esta vacia o no es valida";
            mostrarMensajeInformacion(msg);
        }
    }

    public void validarFechaNacimientoPorSerial() throws Exception {
        String msg = null;
        rcn.setFechaNacimientoInscrito(null);

        if (fechaNacimiento != null) {
            rcn.setFechaNacimientoInscrito(fechaNacimiento.getFechaDate());
            if (fechaNacimiento.getFechaString() != null) {
                if (fechaNacimiento.getFechaString().length() <= 20) {
                    rcn.setFechaNacimientoInscritoINV(fechaNacimiento
                            .getFechaString());
                }
            }
        }

        if (rcn.getFechaNacimientoInscrito() == null) {
            msg = "La Fecha de Nacimiento esta vacia o no es valida";
            mostrarMensajeInformacion(msg);
        }
    }

    public void edicionSeriales(Rcn rcnPrueba) {
        ViewLugarNacimiento municipio;

        verificar = true;
        renderedEdicionSeriales = true;
        this.rcn = rcnPrueba;
        if (rcn.getTipoDeclarante() != null
                && rcn.getTipoDeclarante().equals('N')) {
            rendertipoDeclaranteNatural = true;
        }
        if (rcn.getClaseDocIdentidadInscrito() != null) {
            rcn.setClaseDocIdentidadInscrito(new ClaseDoc());
        }
        if (rcn.getPrimeraNacionalidadMadre() == null) {
            rcn.setPrimeraNacionalidadMadre(new Pais());
        }

        if (rcn.getPrimeraNacionalidadPadre() == null) {
            rcn.setPrimeraNacionalidadPadre(new Pais());
        }
        if (rcn.getTipoDocAntecedente() == null) {
            rcn.setTipoDocAntecedente(new TipoDocAntecedente());
        }

        if (rcn.getClaseDocIdentidadInscrito() == null) {
            rcn.setClaseDocIdentidadInscrito(new ClaseDoc());
        }

        if (rcn.getClaseDocIdentidadTestigo1() == null) {
            rcn.setClaseDocIdentidadTestigo1(new ClaseDoc());
        }

        if (rcn.getClaseDocIdentidadTestigo2() == null) {
            rcn.setClaseDocIdentidadTestigo2(new ClaseDoc());
        }

        if (rcn.getClaseDocIdentidadDeclarante() == null) {
            rcn.setClaseDocIdentidadDeclarante(new ClaseDoc());
        }

//		rcn.setPaisNacimientoInscrito(new Pais());
//		rcn.setDeptoNacimientoInscrito(new Depto());
//		rcn.setMpioNacimientoInscrito(new Mpio());
//		rcn.setCorregNacimientoInscrito(new Correg());
//		rcn.setPrimeraNacionalidadPadre(new Pais());
        this.fechaInscripcion = new FechaInvalidaDataModel();
        this.fechaInscripcion.setFechaDate(rcn.getFechaInscripcion());
        this.fechaInscripcion.setFechaString(rcn.getFechaInscripcionINV());
        this.fechaNacimiento = new FechaInvalidaDataModel();
        this.fechaNacimiento.setFechaDate(rcn.getFechaNacimientoInscrito());
        this.fechaNacimiento.setFechaString(rcn.getFechaNacimientoInscritoINV());

        this.sexo = rcn.getSexo().getCodSexo();
        this.codPais = rcn.getPaisNacimientoInscrito().getCodPais();
        this.codDepto = rcn.getDeptoNacimientoInscrito().getCodDepto();
        this.codMpio = rcn.getMpioNacimientoInscrito().getCodMpio();
        selectOficina = new ViewOficina();
        compararOficinas = fachada.obtenerOficinaPorId(rcn.getCodOficina().getCodOficina());
        if (compararOficinas.getCodOficina() != null
                && !compararOficinas.getCodOficina().equals("")) {
            selectOficina.setCodOficina(compararOficinas.getCodOficina());
            selectOficina.setDescOficina(compararOficinas.getDescripcion());
            selectOficina.setDescTipoOficina(compararOficinas.getTipoOficina().getDescripcion());
            selectOficina.setDescPais(compararOficinas.getPais().getDescripcion());
            selectOficina.setDescDepto(compararOficinas.getDepto().getDescripcion());
            municipio = viewLugarDao.obtenerLugardeNacimientoMpio(compararOficinas.getPais().getCodPais(), compararOficinas.getDepto().getCodDepto(),
                    compararOficinas.getMpio());
            selectOficina.setDescMpio(municipio.getDescMpio());

        }

        if (rcnPrueba.getGrupoSang() != null) {
            this.grupoSang = rcnPrueba.getGrupoSang().getGrupoSangPK().getGrupoSang();
            this.factorRh = rcn.getGrupoSang().getGrupoSangPK().getFactorRh();
        }
        if (rcnPrueba.getPrimeraNacionalidadInscrito() != null) {
            this.codPrimeraNacionalidadPais = rcn.getPrimeraNacionalidadInscrito().getCodPais();
        }
        if (rcnPrueba.getSegundaNacionalidadInscrito() != null) {
            this.codSegundaNacionalidadPais = rcn.getSegundaNacionalidadInscrito().getCodPais();
        }
        obtenerDeptoPorPais();
        obtenerMunicipiosPorDepto();
    }

    /**
     * Valida si la fecha de Inscripcion, es superior a la Actual En caso de que
     * sea superior, lanza un mesaje indicandole al usuario que la fecha es
     * superior a la actual
     */
    public void validarFechaInscripcionConLaActual() {

        Date fechaActual = new Date();
        String msg = null;
        if (fechaInscripcion != null) {
            rcn.setFechaInscripcion(fechaInscripcion.getFechaDate());
            if (rcn.getFechaInscripcion() != null) {

                if (fechaActual.before(rcn.getFechaInscripcion())) {
                    msg = "La Fecha inscripcion es superior a la fecha atual, Cambiela o Continue";
                    mostrarMensajeInformacion(msg);

                }
            }
        }

        asignarObservacionesFechaInscripcion();
    }

    /**
     * Valida si la fecha de Nacimiento, es superior a la Actual En caso de que
     * sea superior, lanza un mesaje indicandole al usuario que la fecha es
     * superior a la actual
     */
    public void validarFechaNacimientoConLaActual() {
        Date fechaActual = new Date();
        String msg = null;
        if (fechaNacimiento != null) {
            rcn.setFechaNacimientoInscrito(fechaNacimiento.getFechaDate());
            if (rcn.getFechaNacimientoInscrito() != null) {

                if (fechaActual.before(rcn.getFechaNacimientoInscrito())) {
                    msg = "La Fecha de nacimiento es superior a la fecha atual, Cambiela o Continue";
                    mostrarMensajeInformacion(msg);
                    observacionesRCN.setCodObservacion(new Observaciones(212));

                }
            }
        }
        asignarObservacionesFechaNacimiento();
    }

    public void validarTipoDeFiliacion() {
        if (rcn.getTipoFiliacion().getCodTipoFiliacion() != null && rcn.getTipoFiliacion().getCodTipoFiliacion().equals('E')) {
            renderedTipoDeFiliacion = false;
            rcn.setClaseDocIdentidadPadre(new ClaseDoc());
            rcn.setSegundaNacionalidadInscrito(new Pais());
            rcn.getClaseDocIdentidadPadre().setClaseDoc("SI");
            rcn.setPrimerNombrePadre(null);
            rcn.setSegundoNombrePadre(null);
            rcn.setPrimerApellidoPadre(null);
            rcn.setSegundoApellidoPadre(null);
            rcn.setNumeroDocIdentidadPadre(null);

            if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"),
                    PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))) {
                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));
            }

        } else {
            renderedTipoDeFiliacion = true;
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
        String msg = null;
        ViewLugarNacimiento municipio;
        compararOficinas = null;
        listComparar = null;

        codiOficina = selectOficina.getCodOficina();
        rcn.getCodOficina().setCodOficina(selectOficina.getCodOficina());

        if (codiOficina != null && codiOficina.length() > 0) {
            compararOficinas = fachada.compararOficinasPorId(codiOficina);
            if (compararOficinas.getCodOficina() != null
                    && !compararOficinas.getCodOficina().equals("")) {
                /**
                 * Consulto la oficina en la tabla OficinaAntigua por medio del
                 * metodo buscarOficinaAntiguaPorIds para obtener su descripcion
                 */
                oficinaAntigua = ofinaAntiguaDao.buscarOficinaAntiguaPorIds(codiOficina);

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
                municipio = viewLugarDao.obtenerLugardeNacimientoMpio(compararOficinas.getPais().getCodPais(), compararOficinas.getDepto().getCodDepto(),
                        compararOficinas.getMpio());
                selectOficina.setDescMpio(municipio.getDescMpio());

                rcn.getCodOficina().setCodOficina(compararOficinas.getCodOficina());

            } else {
                municipio = viewLugarDao.obtenerLugardeNacimientoMpio(selectOficina.getCodPais(), selectOficina.getCodDepto(), selectOficina.getMpio());
                selectOficina.setDescMpio(municipio.getDescMpio());
            }

        }
    }

    public void buscarOficinaporId(String codOficina) {
        IOficinaDao oficinaDAO = new OficinaDao();
        compararOficinas = oficinaDAO.obtenerOficinaporId(codOficina);

    }

    /**
     * Metodo que obtiene El NAFS del Inscrito Para un RCN Esta consulta se
     * realiza en la tabla "Rcn" con un estado autorizado Y en las vistas "Vrcn,
     * Vniprcn" con una expresion valio Esta consulto la jalo de la fachadaSRCW
     * y esta a su vez la jala del manejador ManejadorPostGrabacionRCN Las
     * consulta Estan creadas en los Daos "RcnDao, VniprcnDao VrcnDao"
     *
     */
    public void consultarNAFS() {
        String codiOficina = null;
        rcn.setSexo(new Sexo(sexo));
        if (selectOficina != null) {
            codiOficina = selectOficina.getCodOficina();
        }

        boolean validoTomo = false;
        boolean validoFolio = false;
        boolean validoApellido = false;
        boolean validoNombre = false;
        boolean validoFechaNacimiento = false;
        boolean validoSexo = false;
        boolean validoOficina = false;
        boolean valido = false;

        validoApellido = (validarCampoRequeridoPrimerApellido(
                rcn.getPrimerApellidoInscrito(),
                "frmNuevo:tvPestanas:idPrimerApellidoI"));
        validoNombre = (validarCampoRequeridoPrimerNombre(
                rcn.getPrimerNombreInscrito(),
                "frmNuevo:tvPestanas:idPrimerNombreI"));

        validoFechaNacimiento = (validarCampoFechaNacimiento(fechaNacimiento,
                "frmNuevo:tvPestanas:calendar"));

        validoSexo = (validarCampoSexo(sexo, "frmNuevo:tvPestanas:idSexo"));

        validoOficina = (validarCampoRequeridoOficina(codiOficina,
                "frmNuevo:tvPestanas:listOficina"));

        valido = validoApellido && validoNombre
                && validoFechaNacimiento && validoSexo && validoOficina;

        try {

            if (valido) {

                if (fechaNacimiento != null) {
                    rcn.setFechaNacimientoInscrito(fechaNacimiento
                            .getFechaDate());
                }
                String oficina = rcn.getCodOficina().getCodOficina();
                listNAFS = new ArrayList<RcnDTO>();
                String estadoRCN = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
                String estadoVRCN = PropertyGetter.getConfigProperty("ESTADO_VALIDO");
                String estadoVNIPRCN = PropertyGetter.getConfigProperty("ESTADO_VALIDO");

                nombre1 = rcn.getPrimerNombreInscrito();
                apellido1 = rcn.getPrimerApellidoInscrito();
                apellido2 = rcn.getSegundoApellidoInscrito();
                nombre2 = rcn.getSegundoNombreInscrito();
                fechaN = rcn.getFechaNacimientoInscrito();

                if (rcn != null && rcn.getPrimerNombreInscrito() != null && rcn.getPrimerNombreInscrito().length() > 0) {

                    listNAFS = fachada.buscarPorNAFS(apellido1, apellido2, nombre1, nombre2, fechaN, sexo,
                            oficina, estadoRCN, estadoVRCN, estadoVNIPRCN);

                    renderedNAFS = true;
                } else {
                    listNAFS = null;
                    renderedNAFS = true;
                }

                validarFechas();
                asignarObservacionesFechaInscripcion();
                asignarObservacionesFechaNacimiento();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    public void regresar() {
        renderedNAFS = false;
    }

    public void regresarPorSerial() {
        renderedRegistroExpedido = false;
    }

    /**
     * Valida si existe un inscrito en rcn por su numero de identidad y estado
     * Despues invoco el metodo validarNumDocClase para validar la estructura
     * del documento del inscritos
     *
     */
    public void validarExistenciaDeUnInscrito() {
        String comentario = "Posible Doble Inscripcion";
        String msg = null;
        RcnDTO rcnDTO = null;
        rcnDTO = new RcnDTO();
        boolean validarDocumento = false;
        boolean valido = true;
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");

        if (rcn != null && rcn.getNumeroDocIdentidadInscrito() != null
                && !rcn.getNumeroDocIdentidadInscrito().equals("")) {

            validarDocumento = validarNumDocClase(rcn.getNumeroDocIdentidadInscrito());

            if (validacionNuip) {
                valido = true;
            } else {
                valido = false;
                msg = "Documento Nuip no es valido: la fecha de "
                        + "inscripcion es superior al 1 de marzo del 2004 "
                        + "Nuip debe ser numerico";
                mostrarMensajeError(msg);
            }

            if (valido) {

                rcnDTO = fachada.validarExistenciaDeUnInscrito(rcn.getNumeroDocIdentidadInscrito());
                if (rcnDTO == null) {
                    rcnDTO = fachada.validarExistenciaDeUnInscritoAlfaNumerico(rcn.getNumeroDocIdentidadInscrito());
                }

                if (rcnDTO != null) {
                    msg = "Se encuentra un Registro Civil de Nacimiento valido para el inscrito";
                    message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Alerta", msg);
                    RequestContext.getCurrentInstance().showMessageInDialog(message);

                    renderNumeroDocumentoInscrito = true;

                    /**
                     * Se asigna la observacion 212 en caso que Exista un
                     * registro
                     */
                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"));
                    observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"));
                    observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
                    observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
                    observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
                    observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
                    observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
                    observacionesDTO.setComentario(comentario);
                    observacionesDTO.setSerial(rcn.getSerial());
                    observacionesDTO.setAsignadaPorSistema(true);

                    /**
                     * si existe la observacion 212, no se agraga
                     */
                    if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                        listFinalObservacionesPorSistema.add(observacionesDTO);
                    }

                } else {

                    renderNumeroDocumentoInscrito = true;

                    /**
                     * si la observacion 212 esta agregada y no existe un
                     * registro, se elimina la observacion
                     */
                    if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"),
                            PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))
                            && fechaInscripcion != null) {

                        ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                        observacionesDTO.setIdCampo(126);
                        observacionesDTO.setCodigoObservacion(43);
                        eliminarObservacionPorSistemas(
                                observacionesDTO.getCodigoObservacion(),
                                observacionesDTO.getIdCampo());
                    }
                }

            } else {
                renderNumeroDocumentoInscrito = false;
            }

        } else {
            renderNumeroDocumentoInscrito = true;
        }

    }

    public void validarExistenciaDeUnInscritoConBotonContinuar() {
        String comentario = "Posible Doble Inscripcion";
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
        boolean validarDocumento = false;
        boolean valido = true;

        RcnDTO rcnDTO = null;
        rcnDTO = new RcnDTO();

        String msg = null;

        if (rcn != null && rcn.getNumeroDocIdentidadInscrito() != null
                && !rcn.getNumeroDocIdentidadInscrito().equals("")) {

            validarDocumento = validarNumDocClase(rcn.getNumeroDocIdentidadInscrito());

            if (validacionNuip) {
                valido = true;
            } else {
                valido = false;
                msg = "Documento Nuip no es valido: la fecha de "
                        + "inscripcion es superior al 1 de marzo del 2004 "
                        + "Nuip debe ser numerico";
                mostrarMensajeError(msg);
            }

            if (valido) {

                rcnDTO = fachada.validarExistenciaDeUnInscrito(rcn.getNumeroDocIdentidadInscrito());

                if (rcnDTO == null) {
                    rcnDTO = fachada.validarExistenciaDeUnInscritoAlfaNumerico(rcn.getNumeroDocIdentidadInscrito());
                }

                if (rcnDTO != null) {
                    msg = "Se encuentra un Registro Civil de Nacimiento valido para el inscrito";
                    message = new FacesMessage(FacesMessage.SEVERITY_INFO,
                            "Alerta", msg);

                    RequestContext.getCurrentInstance()
                            .showMessageInDialog(message);

                    renderNumeroDocumentoInscrito = true;

                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(126);
                    observacionesDTO.setCodigoObservacion(212);
                    observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
                    observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
                    observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
                    observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
                    observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
                    observacionesDTO.setComentario(comentario);
                    observacionesDTO.setSerial(rcn.getSerial());
                    observacionesDTO.setAsignadaPorSistema(true);

                    if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                        listFinalObservacionesPorSistema.add(observacionesDTO);
                    }

                } else {

                    renderNumeroDocumentoInscrito = true;
                    /**
                     * si la observacion 212 esta agregada y no existe un
                     * registro, se elimina la observacion
                     */
                    if (yaExisteObservacionesPorSistema(126, 212)
                            && fechaInscripcion != null) {

                        ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                        observacionesDTO.setIdCampo(126);
                        observacionesDTO.setCodigoObservacion(43);
                        eliminarObservacionPorSistemas(
                                observacionesDTO.getCodigoObservacion(),
                                observacionesDTO.getIdCampo());
                    }
                }

                /**
                 * Se asigna la observacion 61 en caso de que el documento del
                 * inscrito tenga una longitud de 10 y este incorrecto
                 */
                if (nuipAlfanumerico && !nuipAlfanumericoValido) {
                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(126);
                    observacionesDTO
                            .setCodigoObservacion(PropertyGetter
                                    .getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"));
                    observacionesIdDTO = fachada
                            .obtenerObservcionesPorId(observacionesDTO
                                    .getCodigoObservacion());
                    observacionesDTO.setDescrObservacion(observacionesIdDTO
                            .getDescrObservacion());
                    observacionesIdDTO = fachada
                            .obtenerCampoPorId(observacionesDTO.getIdCampo());
                    observacionesDTO.setNombreCamposRCX(observacionesIdDTO
                            .getNombreCamposRCX());
                    observacionesDTO
                            .setTipoRCX(observacionesIdDTO.getTipoRCX());
                    observacionesDTO.setSerial(rcn.getSerial());
                    observacionesDTO.setAsignadaPorSistema(true);

                    /**
                     * se verifica si ya existe la observacion 61 en caso de que
                     * exista, no la agraga de nuevo
                     */
                    if (!yaExisteObservacionesPorSistema(
                            observacionesDTO.getIdCampo(),
                            observacionesDTO.getCodigoObservacion())) {
                        listFinalObservacionesPorSistema.add(observacionesDTO);
                    }

                    /**
                     * Se elimina la observacion 61 en caso de que exista y que
                     * el documento del inscrito tenga una longitud de 10 y este
                     * correcto
                     */
                } else if (nuipAlfanumerico && nuipAlfanumericoValido) {
                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(126);
                    observacionesDTO
                            .setCodigoObservacion(PropertyGetter
                                    .getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"));
                    eliminarObservacionPorSistemas(
                            observacionesDTO.getCodigoObservacion(),
                            observacionesDTO.getIdCampo());

                }

                /**
                 * Se asigna la observacion 212 en caso de que el documento del
                 * inscrito tenga una longitud de 11 y este incorrecto
                 */
                if (nipNumericoDeOnce && !nipNumericoDeOnceValido) {
                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(126);
                    observacionesDTO.setCodigoObservacion(212);
                    observacionesIdDTO = fachada
                            .obtenerObservcionesPorId(observacionesDTO
                                    .getCodigoObservacion());
                    observacionesDTO.setDescrObservacion(observacionesIdDTO
                            .getDescrObservacion());
                    observacionesIdDTO = fachada
                            .obtenerCampoPorId(observacionesDTO.getIdCampo());
                    observacionesDTO.setNombreCamposRCX(observacionesIdDTO
                            .getNombreCamposRCX());
                    observacionesDTO
                            .setTipoRCX(observacionesIdDTO.getTipoRCX());
                    observacionesDTO.setSerial(rcn.getSerial());
                    observacionesDTO.setAsignadaPorSistema(true);

                    /**
                     * se verifica si ya existe la observacion 212 en caso de
                     * que exista, no la agraga de nuevo
                     */
                    if (!yaExisteObservacionesPorSistema(
                            observacionesDTO.getIdCampo(),
                            observacionesDTO.getCodigoObservacion())) {
                        listFinalObservacionesPorSistema.add(observacionesDTO);
                    }

                    /**
                     * Se elimina la observacion 212 en caso de que exista y que
                     * el documento del inscrito tenga una longitud de 11 y este
                     * correcto
                     */
                } else if (nuipAlfanumerico && nuipAlfanumericoValido) {
                    ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                    observacionesDTO.setIdCampo(126);
                    observacionesDTO.setCodigoObservacion(212);
                    eliminarObservacionPorSistemas(
                            observacionesDTO.getCodigoObservacion(),
                            observacionesDTO.getIdCampo());

                }

                renderedVerificacion = true;
                setActiveSiguiente(1);

            } else {
                renderedVerificacion = false;
            }

        } else {
            renderedVerificacion = true;
            renderNumeroDocumentoInscrito = true;
            setActiveSiguiente(1);
        }

    }

    /**
     * Metodo que valida si ya exite un Registro expedido por medio del Serial y
     * la fecha de Inscripcion, esta consulta la realiza en la tabla Rcn La
     * consulta la obtiene de la fachada y esta asu vez la obtiene el manejador
     * ManejadorPostGrabacionRCN La consulta esta creada en el Dao RcnDao
     *
     */
    public void validarRegistroExpedido() {
        listExpedidoInscrito = new ArrayList<RcnDTO>();
        boolean valido = false;

        valido = (validarCampoRequeridoSerial(rcn.getSerial(),
                "frmNuevo:tvPestanas:idSerial"));

        if (valido) {
            validarFechaInscripcionPorSerial();
            asignarObservacionesFechaInscripcion();

            if (fechaInscripcion != null) {
                rcn.setFechaInscripcion(fechaInscripcion.getFechaDate());
            }

            if (rcn.getSerial() != null && rcn.getFechaInscripcion() != null) {

                listExpedidoInscrito = fachada.validarRegistroExpedido(rcn.getSerial(), rcn.getFechaInscripcion(),
                        rcn.getNumeroDocIdentidadInscrito());

                if (listExpedidoInscrito != null && listExpedidoInscrito.size() > 0) {
                    renderedConsultaRegistroExpedido = true;

                } else {
                    renderedConsultaRegistroExpedido = false;

                }
            }

            renderedRegistroExpedido = true;

        } else {
            renderedConsultaRegistroExpedido = false;
            renderedRegistroExpedido = false;
        }

    }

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
     * Se verifica la calse del documento del Inscrito Si el tipo de documento
     * es "CC" Consulto la tabla Ani Y busco su numero de documento y con los
     * siguientes estados: 0,12,14,21,51. Esta consulta esta creada en el Dao
     * AniDao con el metodo buscarporNuipInscrito si se encuentra el documento,
     * muestro en pantalla los datos correspondientes del NAFS Si el tipo de
     * documento es "TI" Consulto la tabla Vti Y busco su numero de documento.
     * si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS. Si el tipo de documento es "RC" Consulto la
     * tabla RCN Y busco su numero de documento y un estado Autorizado si se
     * encuentra el documento, muestro en pantalla los datos correspondientes
     * del NAFS.
     *
     *
     */
    public void verificacionClaseDocumentoDelInscrito() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IAniDao aniDao = new AniDao();
        IVtiDao vtiDao = new VtiDao(o, u);
        RcnDTO rcnDTO = new RcnDTO();
        List<Ani> listAnis = null;
        listAnis = new ArrayList<Ani>();
        List<SircTI> listVti = null;
        listVti = new ArrayList<SircTI>();
        Long numeroDocIdentidadInscrito = 0L;
        if (rcn.getClaseDocIdentidadInscrito().getClaseDoc() != null
                && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {

            if (!rcn.getNumeroDocIdentidadInscrito().equals("")) {
                numeroDocIdentidadInscrito = Long.parseLong(rcn.getNumeroDocIdentidadInscrito());
            }
            listAnis = aniDao.buscarporNuipImplicados(numeroDocIdentidadInscrito);
            if (listAnis != null && listAnis.size() > 0) {
                for (Ani anis : listAnis) {
                    ViewLugarNacimiento lugar = new ViewLugarNacimiento();
                    rcn.setNumeroDocIdentidadInscrito(anis.getANINuip().toString());
                    rcn.setPrimerApellidoInscrito(anis.getANIApellido1());
                    rcn.setSegundoApellidoInscrito(anis.getANIApellido2());
                    rcn.setPrimerNombreInscrito(anis.getANINombre1());
                    rcn.setSegundoNombreInscrito(anis.getANINombre2());
                    grupoSang = anis.getGrupoSang();
                    factorRh = anis.getFactorRh();

                    this.fechaNacimiento = new FechaInvalidaDataModel();

                    this.fechaNacimiento.setFechaDate(anis.getANIFchNacimiento());
                    this.fechaNacimiento.setFechaString(anis.getANIFchNacimiento().toString());
                    this.sexo = anis.getANISexo();

                    if (anis.getPais() != null) {
                        this.codPais = anis.getPais().intValue();
                    }

                    if (anis.getDepto() != null) {
                        this.codDepto = anis.getDepto();
                    }

                    if (anis.getMpio() != null) {
                        lugar = viewLugarDao.obtenerLugardeNacimientoMpio(codPais, codDepto, anis.getMpio().intValue());
                        this.codMpio = lugar.getCodMpio();
                    }
                    obtenerDeptoPorPais();
                    obtenerMunicipiosPorDepto();
                }
            }
        } else {
            this.codPais = selectOficina.getCodPais();
            obtenerDeptoPorPais();
            this.codDepto = selectOficina.getCodDepto();
            obtenerMunicipiosPorDepto();
            this.codMpio = selectOficina.getMpio();
            obtenerCorregimientosPorMpio();
        }

//        if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
//            listVti = vtiDao.buscarporId(rcn.getNumeroDocIdentidadPadre());
//            if (listVti != null && listVti.size() > 0) {
//                for (SircTI vti : listVti) {
//                    rcn.setNumeroDocIdentidadInscrito(vti.getNumDocIdentidad());
//                    rcn.setPrimerApellidoInscrito(vti.getApellido1());
//                    rcn.setSegundoApellidoInscrito(vti.getApellido2());
//                    rcn.setPrimerNombreInscrito(vti.getNombre1());
//                    rcn.setSegundoNombreInscrito(vti.getNombre2());
//                }
//            }
//        }
//
//        if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))) {
//            rcnDTO = fachada.buscarImplicadoInscrito(rcn.getNumeroDocIdentidadInscrito());
//
//            if (rcnDTO != null) {
//                rcn.setNumeroDocIdentidadInscrito(rcnDTO
//                        .getNumeroDocIdentidadInscrito());
//                rcn.setPrimerApellidoInscrito(rcnDTO
//                        .getPrimerApellidoInscrito());
//                rcn.setSegundoApellidoInscrito(rcnDTO
//                        .getSegundoApellidoInscrito());
//                rcn.setPrimerNombreInscrito(rcnDTO.getPrimerNombreInscrito());
//                rcn.setSegundoNombreInscrito(rcnDTO.getSegundoNombreInscrito());
//            } else {
//                rcnDTO = null;
//            }
//        }
    }

    /**
     * Se verifica la calse del documento de la Madre Si el tipo de documento es
     * "CC" Consulto la tabla Ani Y busco su numero de documento y con los
     * siguientes estados: 0 or 12. Esta consulta esta creada en el Dao AniDao
     * con el metodo buscarporNuipImplicados si se encuentra el documento,
     * muestro en pantalla los datos correspondientes del NAFS Si el tipo de
     * documento es "TI" Consulto la tabla Vti Y busco su numero de documento.
     * si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS. Si el tipo de documento es "RC" Consulto las
     * vistas VRC y VRCM Busco su numero de documento y un estado con expresion
     * Valido si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS.
     *
     *
     */
    public void verificacionClaseDocumentoDeLaMadre() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IAniDao aniDao = new AniDao();
        IVtiDao vtiDao = new VtiDao(o, u);
        RcnDTO rcnDTO = new RcnDTO();
        List<Ani> listAnis = null;
        listAnis = new ArrayList<Ani>();
        List<SircTI> listVti = null;
        listVti = new ArrayList<SircTI>();
        Integer paisMadre = 0;
        String sexoMadre = null;
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");

        if (rcn.getClaseDocIdentidadMadre().getClaseDoc() != null && !rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("null") && rcn.getNumDocIdentidadMadre() != null) {

            if (rcn.getClaseDocIdentidadMadre().getClaseDoc() != null
                    && rcn.getClaseDocIdentidadMadre()
                            .getClaseDoc()
                            .equals(PropertyGetter
                                    .getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                Long numeroDocIdentidadMadre = Long.parseLong(rcn.getNumDocIdentidadMadre());
                listAnis = aniDao.buscarporNuipImplicados(numeroDocIdentidadMadre);
                if (listAnis != null && listAnis.size() > 0) {
                    for (Ani anis : listAnis) {
                        rcn.setNumDocIdentidadMadre(anis.getANINuip().toString());
                        rcn.setPrimerApellidoMadre(anis.getANIApellido1());
                        rcn.setSegundoApellidoMadre(anis.getANIApellido2());
                        rcn.setPrimerNombreMadre(anis.getANINombre1());
                        rcn.setSegundoNombreMadre(anis.getANINombre2());
                        sexoMadre = anis.getANISexo();
                        if (anis.getPais() != null) {
                            paisMadre = new Integer(anis.getPais());
                            rcn.getPrimeraNacionalidadMadre().setCodPais(paisMadre);

                        } else {
                            rcn.setPrimeraNacionalidadMadre(new Pais());
                        }

                    }
                } else {
                    rcn.setNumDocIdentidadMadre(rcn.getNumDocIdentidadMadre());
                    rcn.setPrimerApellidoMadre(null);
                    rcn.setSegundoApellidoMadre(null);
                    rcn.setPrimerNombreMadre(null);
                    rcn.setSegundoNombreMadre(null);
                    rcn.setPrimeraNacionalidadMadre(new Pais());
                }
            } else if (rcn.getClaseDocIdentidadMadre().getClaseDoc() != null
                    && rcn.getClaseDocIdentidadMadre()
                            .getClaseDoc()
                            .equals(PropertyGetter
                                    .getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                listVti = vtiDao.buscarporId(rcn.getNumDocIdentidadMadre());
                if (listVti != null && listVti.size() > 0) {
                    for (SircTI vti : listVti) {
                        rcn.setNumDocIdentidadMadre(vti.getNumDocIdentidad());
                        rcn.setPrimerApellidoMadre(vti.getApellido1());
                        rcn.setSegundoApellidoMadre(vti.getApellido2());
                        rcn.setPrimerNombreMadre(vti.getNombre1());
                        rcn.setSegundoNombreMadre(vti.getNombre2());
                        sexoMadre = vti.getSexo();
                        rcn.getPrimeraNacionalidadMadre().setCodPais(vti.getPaisNacimiento());
                    }
                } else {
                    rcn.setNumDocIdentidadMadre(rcn.getNumDocIdentidadMadre());
                    rcn.setPrimerApellidoMadre(null);
                    rcn.setSegundoApellidoMadre(null);
                    rcn.setPrimerNombreMadre(null);
                    rcn.setSegundoNombreMadre(null);
                    sexoMadre = null;
                    rcn.setPrimeraNacionalidadMadre(new Pais());
                }
            } else if (rcn.getClaseDocIdentidadMadre().getClaseDoc() != null
                    && rcn.getClaseDocIdentidadMadre()
                            .getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))) {
                rcnDTO = fachada.buscarImplicadoMadre(rcn.getNumDocIdentidadMadre(), estado);
                if (rcnDTO != null) {
                    rcn.setNumDocIdentidadMadre(rcnDTO.getNumDocIdentidadMadre());
                    rcn.setPrimerApellidoMadre(rcnDTO.getPrimerApellidoMadre());
                    rcn.setSegundoApellidoMadre(rcnDTO.getSegundoApellidoMadre());
                    rcn.setPrimerNombreMadre(rcnDTO.getPrimerNombreMadre());
                    rcn.setSegundoNombreMadre(rcnDTO.getSegundoNombreMadre());
                    sexoMadre = rcnDTO.getSexo();
                    rcn.getPrimeraNacionalidadMadre().setCodPais(rcnDTO.getCodPaisPrimerNacionalidad());
                } else {
                    rcn.setNumDocIdentidadMadre(rcn.getNumDocIdentidadMadre());
                    rcn.setPrimerApellidoMadre(null);
                    rcn.setSegundoApellidoMadre(null);
                    rcn.setPrimerNombreMadre(null);
                    rcn.setSegundoNombreMadre(null);
                    sexoMadre = null;
                    rcn.setPrimeraNacionalidadMadre(new Pais());
                }
            } else {
                rcn.setNumDocIdentidadMadre(rcn.getNumDocIdentidadMadre());
                rcn.setPrimerApellidoMadre(null);
                rcn.setSegundoApellidoMadre(null);
                rcn.setPrimerNombreMadre(null);
                rcn.setSegundoNombreMadre(null);
                sexoMadre = null;
                rcn.setPrimeraNacionalidadMadre(new Pais());
            }

        } else {
            rcn.setNumDocIdentidadMadre(rcn.getNumDocIdentidadMadre());
            rcn.setPrimerApellidoMadre(null);
            rcn.setSegundoApellidoMadre(null);
            rcn.setPrimerNombreMadre(null);
            rcn.setSegundoNombreMadre(null);
            sexoMadre = null;
            rcn.setPrimeraNacionalidadMadre(new Pais());
        }

        if (sexoMadre != null && sexoMadre.equals("M") || (rcnDTO == null)) {
            asignarObservacionesMadre(sexoMadre, rcnDTO);
        } else {
            if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE"),
                    PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))) {

                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE"));

            }
        }

    }

    /**
     * Se Verifica la calse del documento del padre Si el tipo de documento es
     * "CC" Consulto la tabla Ani Busco su numero de documento y con los
     * siguientes estados: 0 or 12. Esta consulta esta creada en el Dao AniDao
     * con el metodo buscarporNuipImplicados si se encuentra el documento,
     * muestro en pantalla los datos correspondientes del NAFS Si el tipo de
     * documento es "TI" Consulto la tabla Vti Y busco su numero de documento.
     * si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS. Si el tipo de documento es "RC" Consulto las
     * vistas VRC y VRCM Busco su numero de documento y un estado con expresion
     * Valido si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS.
     *
     *
     */
    public void verificacionClaseDocumentoDelPadre() {

        if (renderedTipoDeFiliacion) {
            ExternalContext externalContext = FacesContext.getCurrentInstance()
                    .getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            Oficina o = (Oficina) sessionMap.get("oficina");
            String u = (String) sessionMap.get("login");
            IAniDao aniDao = new AniDao();
            IVtiDao vtiDao = new VtiDao(o, u);
            RcnDTO rcnDTO = new RcnDTO();
            List<Ani> listAnis = null;
            listAnis = new ArrayList<Ani>();

            List<SircTI> listVti = null;
            listVti = new ArrayList<SircTI>();
            Integer paisPadre = 0;
            String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
            String sexoPadre = null;

            if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null && !rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("null") && rcn.getNumeroDocIdentidadPadre() != null) {

                if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                        && rcn.getClaseDocIdentidadPadre()
                                .getClaseDoc()
                                .equals(PropertyGetter
                                        .getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    Long numeroDocIdentidadPadre = Long.parseLong(rcn
                            .getNumeroDocIdentidadPadre());

                    listAnis = aniDao.buscarporNuipImplicados(numeroDocIdentidadPadre);
                    if (listAnis != null && listAnis.size() > 0) {
                        for (Ani anis : listAnis) {
                            rcn.setNumeroDocIdentidadPadre(anis.getANINuip().toString());
                            rcn.setPrimerApellidoPadre(anis.getANIApellido1());
                            rcn.setSegundoApellidoPadre(anis.getANIApellido2());
                            rcn.setPrimerNombrePadre(anis.getANINombre1());
                            rcn.setSegundoNombrePadre(anis.getANINombre2());
                            sexoPadre = anis.getANISexo();
                            if (anis.getPais() != null) {
                                paisPadre = new Integer(anis.getPais());
                                rcn.getPrimeraNacionalidadPadre().setCodPais(paisPadre);
                            } else {
                                rcn.setPrimeraNacionalidadPadre(new Pais());
                            }

                        }
                    } else {
                        rcn.setNumeroDocIdentidadPadre(null);
                        rcn.setPrimerApellidoPadre(null);
                        rcn.setSegundoApellidoPadre(null);
                        rcn.setPrimerNombrePadre(null);
                        rcn.setSegundoNombrePadre(null);
                        sexoPadre = null;
                        rcn.setPrimeraNacionalidadPadre(new Pais());
                    }
                }

                if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                        && rcn.getClaseDocIdentidadPadre()
                                .getClaseDoc()
                                .equals(PropertyGetter
                                        .getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                    listVti = vtiDao.buscarporId(rcn.getNumeroDocIdentidadPadre());
                    if (listVti != null && listVti.size() > 0) {
                        for (SircTI vti : listVti) {
                            rcn.setNumeroDocIdentidadPadre(vti.getNumDocIdentidad());
                            rcn.setPrimerApellidoPadre(vti.getApellido1());
                            rcn.setSegundoApellidoPadre(vti.getApellido2());
                            rcn.setPrimerNombrePadre(vti.getNombre1());
                            rcn.setSegundoNombrePadre(vti.getNombre2());
                            sexoPadre = vti.getSexo();
                            rcn.getPrimeraNacionalidadPadre().setCodPais(vti.getPaisNacimiento());
                        }
                    } else {
                        rcn.setNumeroDocIdentidadPadre(rcn.getNumeroDocIdentidadPadre());
                        rcn.setPrimerApellidoPadre(null);
                        rcn.setSegundoApellidoPadre(null);
                        rcn.setPrimerNombrePadre(null);
                        rcn.setSegundoNombrePadre(null);
                        sexoPadre = null;
                        rcn.setPrimeraNacionalidadPadre(new Pais());
                    }
                }

                if (rcn.getClaseDocIdentidadPadre().getClaseDoc() != null
                        && rcn.getClaseDocIdentidadPadre()
                                .getClaseDoc()
                                .equals(PropertyGetter
                                        .getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))) {
                    rcnDTO = fachada.buscarImplicadoPadre(
                            rcn.getNumeroDocIdentidadPadre(), estado);
                    if (rcnDTO != null) {
                        rcn.setNumeroDocIdentidadPadre(rcnDTO
                                .getNumeroDocIdentidadPadre());
                        rcn.setPrimerApellidoPadre(rcnDTO.getPrimerApellidoPadre());
                        rcn.setSegundoApellidoPadre(rcnDTO.getSegundoApellidoPadre());
                        rcn.setPrimerNombrePadre(rcnDTO.getPrimerNombrePadre());
                        rcn.setSegundoNombrePadre(rcnDTO.getSegundoNombrePadre());
                        rcn.getPrimeraNacionalidadPadre().setCodPais(rcnDTO.getCodPaisPrimerNacionalidad());
                        sexoPadre = rcnDTO.getSexo();
                    } else {
                        rcn.setNumeroDocIdentidadPadre(rcn.getNumeroDocIdentidadPadre());
                        rcn.setPrimerApellidoPadre(null);
                        rcn.setSegundoApellidoPadre(null);
                        rcn.setPrimerNombrePadre(null);
                        rcn.setSegundoNombrePadre(null);
                        sexoPadre = null;
                        rcn.setPrimeraNacionalidadPadre(new Pais());
                    }
                }

            } else {
                rcn.setNumeroDocIdentidadPadre(rcn.getNumeroDocIdentidadPadre());
                rcn.setPrimerApellidoPadre(null);
                rcn.setSegundoApellidoPadre(null);
                rcn.setPrimerNombrePadre(null);
                rcn.setSegundoNombrePadre(null);
                sexoPadre = null;
                rcn.setPrimeraNacionalidadPadre(new Pais());
            }

            if (sexoPadre != null && sexoPadre.equals("F") || (rcnDTO == null)) {
                asignarObservacionesPadre(sexoPadre, rcnDTO);
            } else {

                if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"),
                        PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))) {

                    eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                            PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));

                }

            }

        }

    }

    /**
     * En este caso los testigos solo tienes 3 clases de documentos (Cedula,
     * Cedula Extranjera y si testigos) en consecuencia solo hara la busqueda
     * por tipo de Cedula
     *
     * Si la clase de documento es "CC" Consulto la tabla Ani Y busco su numero
     * de documento y con los siguientes estados: 0 or 12. Esta consulta esta
     * creada en el Dao AniDao con el metodo buscarporNuipImplicados
     *
     */
    public void verificacionClaseDocumentoDelTestigo1() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IAniDao aniDao = new AniDao();
        IVtiDao vtiDao = new VtiDao(o, u);
        List<Ani> listAnis = null;
        listAnis = new ArrayList<Ani>();
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
        if (rcn.getClaseDocIdentidadTestigo1()
                .getClaseDoc()
                .equals(PropertyGetter
                        .getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            Long numeroDocIdentidadTestigo1 = Long.parseLong(rcn
                    .getNumDocIdentidadTestigo1());
            listAnis = aniDao
                    .buscarporNuipImplicados(numeroDocIdentidadTestigo1);
            if (listAnis != null && listAnis.size() > 0) {
                for (Ani anis : listAnis) {
                    rcn.setNumDocIdentidadTestigo1(anis.getANINuip().toString());
                    rcn.setPrimerApellidoTestigo1(anis.getANIApellido1());
                    rcn.setSegundoApellidoTestigo1(anis.getANIApellido2());
                    rcn.setPrimerNombreTestigo1(anis.getANINombre1());
                    rcn.setSegundoNombreTestigo1(anis.getANINombre2());
                }
            }
        }

    }

    /**
     * En este caso los testigos solo tienes 3 clases de documentos (Cedula,
     * Cedula Extranjera y si testigos) en consecuencia solo hara la busqueda
     * por tipo de Cedula
     *
     * Si la clase de documento es "CC" Consulto la tabla Ani Y busco su numero
     * de documento y con los siguientes estados: 0 or 12. Esta consulta esta
     * creada en el Dao AniDao con el metodo buscarporNuipImplicados
     */
    public void verificacionClaseDocumentoDelTestigo2() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IAniDao aniDao = new AniDao();
        IVtiDao vtiDao = new VtiDao(o, u);
        List<Ani> listAnis = null;
        listAnis = new ArrayList<Ani>();
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
        if (rcn.getClaseDocIdentidadTestigo2()
                .getClaseDoc()
                .equals(PropertyGetter
                        .getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            Long numeroDocIdentidadTestigo2 = Long.parseLong(rcn
                    .getNumDocIdentidadTestigo2());
            listAnis = aniDao
                    .buscarporNuipImplicados(numeroDocIdentidadTestigo2);
            if (listAnis != null && listAnis.size() > 0) {
                for (Ani anis : listAnis) {
                    rcn.setNumDocIdentidadTestigo2(anis.getANINuip().toString());
                    rcn.setPrimerApellidoTestigo2(anis.getANIApellido1());
                    rcn.setSegundoApellidoTestigo2(anis.getANIApellido2());
                    rcn.setPrimerNombreTestigo2(anis.getANINombre1());
                    rcn.setSegundoNombreTestigo2(anis.getANINombre2());
                }
            }
        }

    }

    /**
     * Se verifica la calse del documento del Declarante Si el tipo de documento
     * es "CC" Consulto la tabla Ani Y busco su numero de documento y con los
     * siguientes estados: 0 or 12. Esta consulta esta creada en el Dao AniDao
     * con el metodo buscarporNuipImplicados si se encuentra el documento,
     * muestro en pantalla los datos correspondientes del NAFS Si el tipo de
     * documento es "TI" Consulto la tabla Vti Y busco su numero de documento.
     * si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS. Si el tipo de documento es "RC" Consulto las
     * vistas VRC y VRCM Busco su numero de documento y un estado con expresion
     * Valido si se encuentra el documento, muestro en pantalla los datos
     * correspondientes del NAFS.
     */
    public void verificacionClaseDocumentoDelDeclarante() {
        ExternalContext externalContext = FacesContext.getCurrentInstance()
                .getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        Oficina o = (Oficina) sessionMap.get("oficina");
        String u = (String) sessionMap.get("login");
        IAniDao aniDao = new AniDao();
        IVtiDao vtiDao = new VtiDao(o, u);
        List<Ani> listAnis = null;
        listAnis = new ArrayList<Ani>();
        List<SircTI> listVti = null;
        listVti = new ArrayList<SircTI>();
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");

        if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() != null
                && rcn.getClaseDocIdentidadDeclarante()
                        .getClaseDoc()
                        .equals(PropertyGetter
                                .getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            Long numeroDocIdentidadDeclarante = Long.parseLong(rcn
                    .getNumDocIdentidadDeclarante());

            listAnis = aniDao
                    .buscarporNuipImplicados(numeroDocIdentidadDeclarante);
            if (listAnis != null && listAnis.size() > 0) {
                for (Ani anis : listAnis) {
                    rcn.setNumDocIdentidadDeclarante(anis.getANINuip().toString());
                    rcn.setPrimerApellidoDeclarante(anis.getANIApellido1());
                    rcn.setSegundoApellidoDeclarante(anis.getANIApellido2());
                    rcn.setPrimerNombreDeclarante(anis.getANINombre1());
                    rcn.setSegundoNombreDeclarante(anis.getANINombre2());
                }
            }
        }

        if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() != null
                && rcn.getClaseDocIdentidadDeclarante()
                        .getClaseDoc()
                        .equals(PropertyGetter
                                .getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {

            listVti = vtiDao.buscarporId(rcn.getNumDocIdentidadDeclarante());
            if (listVti != null && listVti.size() > 0) {
                for (SircTI vti : listVti) {
                    rcn.setNumDocIdentidadDeclarante(vti.getNumDocIdentidad());
                    rcn.setPrimerApellidoDeclarante(vti.getApellido1());
                    rcn.setSegundoApellidoDeclarante(vti.getApellido2());
                    rcn.setPrimerNombreDeclarante(vti.getNombre1());
                    rcn.setSegundoNombreDeclarante(vti.getNombre2());
                }
            }
        }

    }

    public void verificacion() {
        verificacionClaseDocumentoDelInscrito();
        verificacionClaseDocumentoDeLaMadre();
        verificacionClaseDocumentoDelPadre();
        verificacionClaseDocumentoDelTestigo1();
        verificacionClaseDocumentoDelTestigo2();
        verificacionClaseDocumentoDelDeclarante();
        validarNumDocClase(numeroDocumentoAValidar);
        verificar = true;
    }

    public void verificacionPorSerial() {
        verificacionClaseDocumentoDelInscrito();
        verificacionClaseDocumentoDeLaMadre();
        verificacionClaseDocumentoDelPadre();
        verificacionClaseDocumentoDelTestigo1();
        verificacionClaseDocumentoDelTestigo2();
        verificacionClaseDocumentoDelDeclarante();
        validarNumDocClase(numeroDocumentoAValidar);
        verificar = true;
    }

    public void valideitor() {
        if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals("CC")) {
            String msg = null;
            msg = "Debe ingresar el numero de la Cedula del Inscrito";
            //mostrarMensajeInformacion(msg);
            // RequestContext.getCurrentInstance().showMessageInDialog(message);
        }

    }

    public void asignarObservacionesNumeroDocInscrito() {

        // Se asigna la observacion 61 en caso de que el documento del inscrito tenga una longitud de 10 y este incorrecto
        if (nuipAlfanumerico && !nuipAlfanumericoValido) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //se verifica si ya existe la observacion 61 en caso de que exista, no la agraga de  nuevo
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            //Se elimina la observacion 61 en caso de que exista y que el documento del inscrito  tenga una longitud de 10 y este correcto            
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO"))
                && nuipAlfanumerico && nuipAlfanumericoValido) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"));
        }

        // Se asigna la observacion 212 en caso de que el documento del inscrito tenga una longitud de 11 y este incorrecto        
        if (nipNumericoDeOnce && !nipNumericoDeOnceValido) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //se verifica si ya existe la observacion 212 en caso de que exista, no la agraga de  nuevo
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            //Se elimina la observacion 212 en caso de que exista y que el documento del inscrito tenga una longitud de 11 y este correcto          
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"))
                && nuipAlfanumerico && nuipAlfanumericoValido) {
            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO"));
        }
    }

    public void asignarObservacionesFechaInscripcion() {

        Date fechaActual = new Date();
        //Se asigna la observacion 43 en caso de que la fecha de Inscripcion sea vacia
        if (fechaInscripcion == null) {
            String comentario = "Falta Fecha de Inscripcion";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FECHA_INSCRIPCION"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //si ya existe la observacion 43, no se agraga                 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

            if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                    PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"))) {
                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            }

            // si ya la observacion 43, esta agrega y ya existe un valor en la fecha, se elimina la observacion                
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FECHA_INSCRIPCION"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FECHA_INSCRIPCION"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

        //Se asigna la observacion 53 en caso de que la fecha de Inscripcion sea incorrecta           
        if (rcn.getFechaInscripcion() == null && fechaInscripcion != null) {
            String comentario = "Fecha de Inscripcion Invalida";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaInscripcion().before(fechaActual)
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

        //Se asigna la observacion 53 en caso de que la fecha de  Inscripcion sea Mayor a la actual
        if (rcn.getFechaInscripcion() != null && fechaActual.before(rcn.getFechaInscripcion())) {
            String comentario = "Fecha de Inscripcion superior a la actual";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

        // Se asigna la observacion 53 en caso de que la fecha de Inscripcion sea Mayor a la fecha de Nacimiento                                                                  
        if (rcn.getFechaInscripcion() != null && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaNacimientoInscrito().before(rcn.getFechaInscripcion())) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaInscripcion().before(fechaActual)) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

        //Se asigna la observacion 52 en caso de que la fecha de  Nacimiento sea Mayor a Fecha de Inscripcion          
        if (rcn.getFechaNacimientoInscrito() != null && rcn.getFechaInscripcion() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {
            String comentario = "Fecha de Nacimiento superior a la Fecha Actua";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

    }

    public void asignarObservacionesFechaNacimiento() {

        Date fechaActual = new Date();

        //Se asigna la observacion 53 en caso de que la fecha de Inscripcion sea incorrecta           
        if (rcn.getFechaNacimientoInscrito() == null && fechaNacimiento != null) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"));
            observacionesDTO.setCodigoObservacion(51);
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"),
                51)
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaInscripcion().before(fechaActual)
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(51,
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"));
        }

        //Se asigna la observacion 51 en caso de que la fecha de  Nacimiento sea Mayor a la actual
        if (rcn.getFechaNacimientoInscrito() != null && fechaActual.before(rcn.getFechaNacimientoInscrito())) {
            String comentario = "Fecha de Nacimiento superior a la Fecha Actua";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO"));
        }

        //Se asigna la observacion 52 en caso de que la fecha de  Nacimiento sea Mayor a Fecha de Inscripcion          
        if (rcn.getFechaNacimientoInscrito() != null && rcn.getFechaInscripcion() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {
            String comentario = "Fecha de Nacimiento superior a la Fecha Actua";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"))
                && rcn.getFechaInscripcion() != null
                && rcn.getFechaNacimientoInscrito() != null
                && rcn.getFechaInscripcion().before(rcn.getFechaNacimientoInscrito())) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_FECHA_INSRIPCION"));
        }

    }

    public void asignarObservacionesSexo() {
        rcn.setSexo(new Sexo(sexo));

        /**
         * Se asigna la observacion 42 en caso de que el sexo sea Vacio
         */
        if (rcn.getSexo().getCodSexo().equals("N")) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_SEXO"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO"));
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());

            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_SEXO"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_SEXO"));
        }

    }

    public void asignarObservacionesGrupoSanguineo() {
        if (verificar) {
            // Se asigna la observacion 65 en caso de que el grupo sanguineo sea igual a "NA" o "NI"
            if (grupoSang != null && grupoSang.equals("NA") || (grupoSang.equals("NI"))) {
                factorRh = "";
                ObservacionesDTO observacionesDTO = new ObservacionesDTO();
                ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
                observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_GRUPO_SANGUINEO"));
                observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_GRUPO_SANGUINEO_O_RH_INVALIDO"));
                observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
                observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
                observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
                observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
                observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
                observacionesDTO.setSerial(rcn.getSerial());
                observacionesDTO.setAsignadaPorSistema(true);

                // se verifica que no exista la observacion 65 para agregarla 
                if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                    agregarObservacionesPorElSistema(observacionesDTO);

                }

                // Se elimina la observacion 65 en caso de que el grupo sanguineo sea diferente de "NA" o "NI"
            } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_GRUPO_SANGUINEO"),
                    PropertyGetter.getIntegerProperty("OBSERVACIONES_GRUPO_SANGUINEO_O_RH_INVALIDO"))) {

                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_GRUPO_SANGUINEO_O_RH_INVALIDO"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_GRUPO_SANGUINEO"));

            }

        }
    }

    public void asignarObservacionesMadre(String sexo, RcnDTO rcnDTO) {

        // Se asigna la observacion 212 en caso de que no se encuentre el documento de la Madre	  	  
        if (rcnDTO == null) {
            String comentario = "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado  ANI, SRCW o SIRC";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //Valido si ya fue asignada la misma observacion por el campo sexo de la Madre
            if (sexoMadre != null && sexoMadre.equals("M")) {
                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE"));
            }

            // se verifica que no exista la observacion 212 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);
            }

        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))) {
            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE"));
        }

        // Se asigna la observacion 212 en caso de que el Sexo sea Masculino
        if (sexo != null && sexo.equals("M")) {
            String comentario = "El documento no se corresponde con el sexo de la persona";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            // se verifica que no exista la observacion 212 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);

            }

        }
        sexoMadre = sexo;

    }

    public void asignarObservacionesPadre(String sexo, RcnDTO rcnDTO) {

        // Se asigna la observacion 212 en caso de que no se encuentre el documento de la Madre
        if (rcnDTO == null) {
            String comentario = "El documento no fue encontrado en las bases de datos o no cumple las condiciones de estado  ANI, SRCW o SIRC";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //Valido si ya fue asignada la misma observacion por el campo sexo del Padre
            if (sexoPadre != null && sexoPadre.equals("F")) {
                eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                        PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));
            }

            // se verifica que no exista la observacion 212 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);

            }
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));

        }

        // Se asigna la observacion 212 en caso de que el Sexo sea Femenino
        if (sexo != null && sexo.equals("F")) {
            String comentario = "El documento no se corresponde con el sexo de la persona";
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_OTRO_(COMENTARIO_CON_ANOMALIA)"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setComentario(comentario);
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            // se verifica que no exista la observacion 212 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                agregarObservacionesPorElSistema(observacionesDTO);

            }
        }

        sexoPadre = sexo;

    }

    public void asignarObservacionesTipoDeclarante() {
        if (!rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("")
                && rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {

            // Se asigna la observacion 57 en caso de que el documento del Declarante sea Sin Informacion
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            //se verifica si ya existe la observacion 57 en caso de que exista, no la agrega de nuevo          
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

    }

    public void asignarObservacionesTestigos() {

        //Se asigna la observacion 58 en caso de que el la clase de documento del testigo1 sea igual a "SI" 
        if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("")
                && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(
                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))
                && rcn.getPrimerApellidoTestigo1() != null && !rcn.getPrimerApellidoTestigo1().equals("")
                && rcn.getPrimerNombreTestigo1() != null && !rcn.getPrimerNombreTestigo1().equals("")) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            // se verifica que no exista la observacion 58 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            // Se elimina la observacion 58 en caso de que el la clase de documento del testigo1 sea diferente de "SI" 
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1"));

        }

        //Se asigna la observacion 58 en caso de que el la clase de documento del testigo2 sea igual a "SI" 
        if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("")
                && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(
                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))
                && rcn.getPrimerApellidoTestigo2() != null && !rcn.getPrimerApellidoTestigo2().equals("")
                && rcn.getPrimerNombreTestigo2() != null && !rcn.getPrimerNombreTestigo2().equals("")) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            // se verifica que no exista la observacion 58 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            // Se elimina la observacion 58 en caso de que el la clase de documento del testigo2 sea diferente de "SI" 
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2"));

        }

    }

    public void asignarObservacionesTipoAntecedente() {

        //Se asigna la observacion 58 en caso de que el la clase de documento del testigo1 sea igual a "SI" 
        if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("")
                && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(
                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))
                && rcn.getPrimerApellidoTestigo1() != null && !rcn.getPrimerApellidoTestigo1().equals("")
                && rcn.getPrimerNombreTestigo1() != null && !rcn.getPrimerNombreTestigo1().equals("")
                || (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("")
                && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(
                        PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))
                && rcn.getPrimerApellidoTestigo2() != null && !rcn.getPrimerApellidoTestigo2().equals("")
                && rcn.getPrimerNombreTestigo2() != null && !rcn.getPrimerNombreTestigo2().equals(""))) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_DOC_ANTECEDENTE"));
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            // se verifica que no exista la observacion 58 para agregarla 
            if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            // Se elimina la observacion 58 en caso de que el la clase de documento del testigo1 sea diferente de "SI" 
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_DOC_ANTECEDENTE"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_DOC_ANTECEDENTE"));

        }

    }

    public void asignarObservacionTomoYFolio() {
        ObservacionesDTO observacionesDTO = new ObservacionesDTO();
        ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
        observacionesDTO.setIdCampo(PropertyGetter.getIntegerProperty("CAMPO_RCN_TOMO"));
        observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO"));
        observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
        observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
        observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
        observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
        observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
        observacionesDTO.setSerial(rcn.getSerial());
        observacionesDTO.setComentario("T:" + rcn.getTomo() + " F:" + rcn.getFolio() + " ");
        observacionesDTO.setAsignadaPorSistema(true);

        // se verifica que no exista la observacion 58 para agregarla 
        if (!yaExisteObservacionesPorSistema(observacionesDTO.getIdCampo(), observacionesDTO.getCodigoObservacion())) {
            listFinalObservacionesPorSistema.add(observacionesDTO);
        }
    }

    /**
     * Metodo encargado de consultar Las notas por medio de el tipo de documento
     * antecedente Esta consulta se realiza en las tablas "Notas y
     * tipoAntecedenteNotaRCx " haciendo un join en ambas. El flitro de la
     * consulta se realiza por medio de los parametros "TipoDocAntecedente,
     * tipoRcx y tipoEventoRCx " en la tabla tipoAntecedenteNotasRCx La consulta
     * la jala de la fachada y esta a su vez la obtiene del manejador Esta
     * consulta esta creada en el Dao TipoDocAntecedenteDao
     */
    public void obtenerNotasPorTipoDocAntecedente() {
        if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null
                && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente()
                        .equals("")) {
            listNotas = fachada.obtenerNotasPorTipoDocAntecedente(rcn
                    .getTipoDocAntecedente().getCodTipoDocAntecedente(),
                    tipoRC, tipoEventoRCx);
        } else {
            listNotas = null;
        }

        if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null
                && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("")
                && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("CN")
                || (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("SI"))
                || (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("TE"))) {

            renderedDescricionTipoAntecedente = true;

        } else {

            renderedDescricionTipoAntecedente = false;

        }

        //Valido que el tipo de documento sea igual a Sin Informacio u "Otro"
        //Si es igual, llamo al metodo asignarObservacionesTipoAntecedente
        if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() != null
                && !rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("")
                && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("SI")
                || (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals("OT"))) {

            //Llamada al metodo      
            asignarObservacionesTipoAntecedente();

            //En caso de que no sea igual, valido que la observacion 39 este asiganada,
            //si esta asignada, la elimino
        } else if (yaExisteObservacionesPorSistema(PropertyGetter.getIntegerProperty("CAMPO_RCN_DOC_ANTECEDENTE"),
                PropertyGetter.getIntegerProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO"))) {

            eliminarObservacionPorSistemas(PropertyGetter.getIntegerProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO"),
                    PropertyGetter.getIntegerProperty("CAMPO_RCN_DOC_ANTECEDENTE"));

        }

    }

    public void asignarNotasPortipoAntecedente() {

        Integer codNota = 34;
        notas.setCodNota(codNota);
        String codigoCapturado = rcn.getTipoDocAntecedente().getCodTipoDocAntecedente();
        notas.setDescripcionNota(codigoCapturado + " " + descDocumentAntecedente);
        notas.setDescripcionUsuario(descDocumentAntecedente);
        selectListNotas.add(notas);
    }

    /**
     * Metodo encargado de consultar los departamentos por medio de un pais Esta
     * consulta se realiza en la vista "ViewLugarNacimiento " Esta vista tiene
     * una union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto" El
     * flitro de la consulta se realiza por medio del parametro "codPais" Esta
     * consulta esta creada en el Dao ViewLugarNacimientoDao Esta consulta Se
     * obtine de la fchada con el metodo obtenerDeptoPorPais La fachada a su vez
     * obtiene la consulta del manejador
     */
    public void obtenerDeptoPorPais() {
        listDeptos = fachada.obtenerDeptoPorPais(codPais);
        if (listDeptos.size() <= 0) {
            obtenerMunicipiosSinDepto();
        } else {
            listMpios = new ArrayList<ViewLugarNacimiento>();
        }
    }

    /**
     * Metodo encargado de consultar los Municipios por medio de un departamento
     * Esta consulta se realiza en la vista "ViewLugarNacimiento " Esta vista
     * tiene una union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto"
     * Esta consulta esta creada en el Dao ViewLugarNacimientoDao El flitro de
     * la consulta se realiza por medio del parametro "codDepto" Esta consulta
     * Se obtine de la fchada con el metodo obtenerMunicipiosPorDepto La fachada
     * a su vez obtiene la consulta del manejador
     */
    public void obtenerMunicipiosPorDepto() {
        listMpios = new ArrayList<ViewLugarNacimiento>();
        List<ViewLugarNacimiento> listMpio = new ArrayList<ViewLugarNacimiento>();
        listMpio = fachada.obtenerMunicipiosPorDepto(codPais, codDepto);
        listMpios.addAll(listMpio);
    }

    public void obtenerMunicipiosSinDepto() {
        listMpios = fachada.obtenerMnpios();
    }

    /**
     * Metodo encargado de consultar los Corregimientos por medio de un
     * Municipio Esta consulta se realiza en la Tabla "corregs " El codigo del
     * municipio se obtine de la "viewLugarNacimiento" Esta vista tiene una
     * union de consultas entre las tablas "Pais-Mpio" "Mpio-Depto" El flitro de
     * la consulta se realiza por medio del parametro "codMpio" Esta consulta Se
     * obtine de la fchada con el metodo obtenerCorregimientosPorMpio La fachada
     * a su vez obtiene la consulta del manejador
     */
    public void obtenerCorregimientosPorMpio() {
        listCorregs = fachada.obtenerCorregimientosPorMpio(codMpio);
    }

    public static String TomoYfolioPadresToString(List<String> tomoYFolioPadres) {
        StringBuilder stringBuilder = new StringBuilder();
        String today = DateOperations
                .getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
        Boolean coma = Boolean.FALSE;
        Boolean tomo = Boolean.TRUE;

        if (tomoYFolioPadres != null) {
            for (String tomoYfolio : tomoYFolioPadres) {
                if (coma) {
                    stringBuilder.append(Character.toString((char) 44));
                }

                if (tomo) {
                    stringBuilder.append("T:");
                } else {
                    stringBuilder.append("F:");
                }

                stringBuilder.append(tomoYfolio);

                coma = Boolean.TRUE;
                tomo = Boolean.FALSE;
            }
        }

        return stringBuilder.toString();
    }

    /**
     * Metodo que llaMa al dialogo confirmacionGuardarRCN para confirmar la
     * insercion de un registro RCN Por la Opcion de Tomo y Folio
     */
    public void botonConfirmarGuardar() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgConfirmacionGuardarRCN').show();");
    }

    /**
     * Metodo que llaMa al dialogo confirmacionGuardarRCN para confirmar la
     * insercion de un registro RCN Por la Opcion de Seriales
     */
    public void botonConfirmarGuardarPorSerial() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgConfirmacionGuardarRCNPorSerial').show();");
    }

    /**
     * Boton que cancela los registros a Guardar
     */
    public void cancelarGuardar() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgConfirmacionGuardarRCN').hide();");
    }

    /**
     * Boton que cancela los registros a Guardar
     */
    public void cancelarGuardarPorSerial() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgConfirmacionGuardarRCN').hide();");
    }

    /**
     * Este metodo Invoca al archivo confirmacionGuardarRCN.xhtml El cual
     * contine los datos basicos del inscrito y pregunta si desea Grabar
     * @return 
     */
    public String abrirConfirmacionGuardar() {
        return "/ExpedirRCN/confirmacionGuardarRCN.xhtml";
    }

    /**
     * Este metodo Invoca al archivo confirmacionGuardarPorSerialRCN.xhtml El
     * cual contine los datos basicos del inscrito y pregunta si desea Grabar
     * @return 
     */
    public String abrirConfirmacionGuardarPorSerial() {
        return "/ExpedirRCN/confirmacionGuardarPorSerialRCN.xhtml";
    }

    /**
     * Metodo que inserta toda la informacion creada por el susuario un RCN.
     * Dentro del mismo metodo llamo el metodo insertarObservaciones
     */
    public void insertar() {

        String sinInformacion = PropertyGetter
                .getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");
        String msg = null;
        rcn.setSexo(new Sexo(sexo));
        String declaranteNatural = null;
        IRcnDao rcnDao = new RcnDao();
        boolean respuesta = false;

        if (verificar) {
            asignarObservacionTomoYFolio();

            if (rcn.getCorregNacimientoInscrito() == null || rcn.getCorregNacimientoInscrito().getCodCorreg() == 0) {
                rcn.setCorregNacimientoInscrito(null);
            }

            if (grupoSang.equals("null") || grupoSang == null) {
                rcn.getGrupoSang().setGrupoSangPK(null);
            } else {

                rcn.getGrupoSang().getGrupoSangPK().setGrupoSang(grupoSang);
            }

            if (grupoSang != null && grupoSang.equals("NA") || (grupoSang.equals("NI"))) {
                factorRh = "";
                rcn.getGrupoSang().getGrupoSangPK().setFactorRh(factorRh);
            } else if (factorRh.equals("null") || factorRh == null) {
                rcn.getGrupoSang().setGrupoSangPK(null);
            } else {
                rcn.getGrupoSang().getGrupoSangPK().setFactorRh(factorRh);
            }

            if (codPrimeraNacionalidadPais == 0) {
                rcn.setPrimeraNacionalidadInscrito(null);
            } else {
                rcn.getPrimeraNacionalidadInscrito().setCodPais(
                        codPrimeraNacionalidadPais);
            }

            if (codSegundaNacionalidadPais == 0) {
                rcn.setSegundaNacionalidadInscrito(null);
            } else {
                rcn.getSegundaNacionalidadInscrito().setCodPais(
                        codSegundaNacionalidadPais);
            }

            if (rcn.getPrimeraNacionalidadMadre() == null || rcn.getPrimeraNacionalidadMadre().getCodPais() == 0) {
                rcn.setPrimeraNacionalidadMadre(null);
            }

            if (rcn.getPrimeraNacionalidadPadre().getCodPais() == null || rcn.getPrimeraNacionalidadPadre().getCodPais() == 0) {
                rcn.setPrimeraNacionalidadPadre(null);
            }

            if (rcn.getSexo().getCodSexo().equals('-')) {
                rcn.setSexo(new Sexo(PropertyGetter.getConfigProperty("SEXO_VACIO")));
            }

            if (rcn.getClaseDocIdentidadInscrito() == null || rcn.getClaseDocIdentidadInscrito().getClaseDoc() == null) {
                rcn.getClaseDocIdentidadInscrito().setClaseDoc(sinInformacion);
            }

            if (rendertipoDeclaranteJuridico) {

                declaranteNatural = "SI";
                rcn.getClaseDocIdentidadDeclarante().setClaseDoc(declaranteNatural);

            } else {
                rcn.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico("FEN"));
            }

            rcn.setPaisNacimientoInscrito(new Pais(codPais));

            rcn.setDeptoNacimientoInscrito(new Depto(codDepto));
            rcn.setMpioNacimientoInscrito(new Mpio(codMpio));

            rcn.setEstadoProceso(new Estados(PropertyGetter
                    .getConfigProperty("ESTADO_GRABADO")));
            rcn.setTipoEventoRCx(new TipoEventoRCx(PropertyGetter
                    .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")));
            rcn.setNotas(NotaParser.notaToString(selectListNotas));
            rcn.setNotasIRG(NotaParser.notaToStringIRG(selectListNotas));

            if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() == null || rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("null")
                    && rendertipoDeclaranteNatural
                    || rcn.getTipoDeclaranteJuridico()
                            .getCodTipoDeclaranteJuridico().equals("")
                    && rendertipoDeclaranteJuridico
                    || rcn.getTipoFiliacion().getCodTipoFiliacion() == null
                    || rcn.getTipoFiliacion().getCodTipoFiliacion() == '-'
                    || rcn.getClaseDocIdentidadTestigo1().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("null")
                    || rcn.getClaseDocIdentidadTestigo2().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("null")
                    || rcn.getClaseDocIdentidadMadre().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("")
                    || rcn.getClaseDocIdentidadPadre().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                    || rcn.getCodOficina().getCodOficina() == null
                    || rcn.getPaisNacimientoInscrito().getCodPais().equals(0)
                    || rcn.getDeptoNacimientoInscrito().getCodDepto().equals(0)
                    || rcn.getMpioNacimientoInscrito().getCodMpio().equals(0)
                    || rcn.getTipoDocAntecedente().getCodTipoDocAntecedente()
                            .equals("")
                    || rcn.getGrupoSang().getGrupoSangPK() == null) {

                rcn.setCorregNacimientoInscrito(new Correg());
                rcn.getCorregNacimientoInscrito().setCodCorreg(0);
                rcn.setPrimeraNacionalidadInscrito(new Pais());
                rcn.setSegundaNacionalidadInscrito(new Pais());
                rcn.setPrimeraNacionalidadMadre(new Pais());
                rcn.setPrimeraNacionalidadPadre(new Pais());

                rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));

                if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() == null || rcn.getClaseDocIdentidadDeclarante().getClaseDoc()
                        .equals("null")
                        && rendertipoDeclaranteNatural) {
                    msg = "Seleccione clase documento para el tipo de declarante natural en la pestana del Declarante";
                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()
                        .equals("")
                        && rendertipoDeclaranteJuridico) {
                    msg = "Si el Tipo de Declarante Juridico si esta errado o no existe en la lista o esta vacio, "
                            + " seleccione ENTIDAD ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadMadre().getClaseDoc() == null || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento De la Madre";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadPadre().getClaseDoc() == null || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Del Padre";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadTestigo1().getClaseDoc() == null || rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Testigo 1, Si no existe"
                            + " Seleccione sin informacion ";

                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadTestigo2().getClaseDoc() == null || rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Testigo 2, Si no existe"
                            + " Seleccione sin informacion ";

                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoFiliacion().getCodTipoFiliacion() == '-') {
                    msg = "Seleccione tipo Filiacion en la pestana del Inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getCodOficina().getCodOficina() == null) {
                    msg = "Seleccione Oficina de registro en la pestana del Inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getPaisNacimientoInscrito().getCodPais().equals(0)) {
                    msg = "Seleccione Pais en la pestana del Inscrito";
                    mostrarMensajeError(msg);
                }

                if (rcn.getDeptoNacimientoInscrito().getCodDepto().equals(0)) {
                    msg = "Seleccione Departamento en la pestana del Inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getMpioNacimientoInscrito().getCodMpio().equals(0)) {
                    msg = "Seleccione Municipio en la pestana del Inscrito";
                    mostrarMensajeError(msg);
                }

                if (grupoSang.equals("null")) {
                    msg = "Seleccione grupo de sangre en la pestana del Inscrito";
                    mostrarMensajeError(msg);
                }

                if (factorRh.equals("null")) {
                    msg = "Seleccione Factor RH";
                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente()
                        .equals("")) {
                    msg = "Seleccione Tipo Documento antecedente";
                    mostrarMensajeError(msg);
                }

            } else {
                BigInteger serialAutoGenerado = serialInternoBean.asignarYObtenerSerialInterno(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                if (serialAutoGenerado != null) {
                    String serialString = serialAutoGenerado + "";
                    System.out.println("Serial auto generado" + serialString);
                    rcn.setSerial(serialString);
                }
                if (rcn.getSerial() != null) {
                    rcn.setFechaYHoraGrabacion(new Date());
                    validarFechaInscripcion();
                    if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                        System.out.println("Se esta editando");
                        respuesta = rcnDao.update(rcn);
                    } else {
                        respuesta = rcnDao.insertar(rcn);
                    }
                } else {
                    rcn.setCorregNacimientoInscrito(new Correg());
                    rcn.getCorregNacimientoInscrito().setCodCorreg(0);
                    rcn.setPrimeraNacionalidadInscrito(new Pais());
                    rcn.setSegundaNacionalidadInscrito(new Pais());
                    rcn.setPrimeraNacionalidadMadre(new Pais());
                    rcn.setPrimeraNacionalidadPadre(new Pais());
                    rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));
                }
            }
            if (respuesta) {
                msg = "Se inserto Correctamente";
                mostrarMensajeInformacion(msg);
                insertarObservaciones();

                if (rcn.getIdRCN() != null) {
                    System.out.println("id rcn generado " + rcn.getIdRCN());
                    abrirDialogoImprimirBorrador();
                }

                rcn.setTipoFiliacion(new TipoFiliacion());
                rcn.setPrimeraNacionalidadMadre(new Pais());
                rcn.setPrimeraNacionalidadPadre(new Pais());
            } else {
                rcn.setCorregNacimientoInscrito(new Correg());
                rcn.getCorregNacimientoInscrito().setCodCorreg(0);
                rcn.setPrimeraNacionalidadInscrito(new Pais());
                rcn.setSegundaNacionalidadInscrito(new Pais());
                rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));
                rcn.setPrimeraNacionalidadMadre(new Pais());
                rcn.setPrimeraNacionalidadPadre(new Pais());
                msg = "no se inserto El documento RCN ";
                mostrarMensajeInformacion(msg);

            }

        } else {
            rcn.setCorregNacimientoInscrito(new Correg());
            rcn.getCorregNacimientoInscrito().setCodCorreg(0);
            rcn.setPrimeraNacionalidadInscrito(new Pais());
            rcn.setSegundaNacionalidadInscrito(new Pais());
            rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));
            rcn.setPrimeraNacionalidadMadre(new Pais());
            rcn.setPrimeraNacionalidadPadre(new Pais());
            msg = "Inicie verificacion ";
            mostrarMensajeInformacion(msg);
        }

    }

    /**
     * Metodo que inserta toda la informacion creada por el susuario un RCN.
     * Dentro del mismo metodo llamo el metodo insertarObservaciones
     */
    public void insertarPorSerial() {

        String msg = null;
        rcn.setSexo(new Sexo(sexo));
        String declaranteNatural = null;
        IRcnDao rcnDao = new RcnDao();
        boolean respuesta = false;
        if (verificar) {
            if (rcn.getCorregNacimientoInscrito() == null || rcn.getCorregNacimientoInscrito().getCodCorreg() == 0) {
                rcn.setCorregNacimientoInscrito(null);
            }

            if (grupoSang.equals("null") || grupoSang == null) {
                rcn.getGrupoSang().setGrupoSangPK(null);
            } else {

                rcn.getGrupoSang().getGrupoSangPK().setGrupoSang(grupoSang);
            }

            if (grupoSang != null && grupoSang.equals("NA") || (grupoSang.equals("NI"))) {
                factorRh = "";
                rcn.getGrupoSang().getGrupoSangPK().setFactorRh(factorRh);
            } else if (factorRh.equals("null") || factorRh == null) {
                rcn.getGrupoSang().setGrupoSangPK(null);
            } else {
                rcn.getGrupoSang().getGrupoSangPK().setFactorRh(factorRh);
            }

            if (codPrimeraNacionalidadPais == 0) {
                rcn.setPrimeraNacionalidadInscrito(null);
            } else {
                rcn.getPrimeraNacionalidadInscrito().setCodPais(
                        codPrimeraNacionalidadPais);
            }

            if (codSegundaNacionalidadPais == 0) {
                rcn.setSegundaNacionalidadInscrito(null);
            } else {
                rcn.getSegundaNacionalidadInscrito().setCodPais(
                        codSegundaNacionalidadPais);

            }

            if (rcn.getPrimeraNacionalidadMadre() == null || rcn.getPrimeraNacionalidadMadre().getCodPais() == 0) {
                rcn.setPrimeraNacionalidadMadre(null);
            }

            if (rcn.getPrimeraNacionalidadPadre().getCodPais() == null || rcn.getPrimeraNacionalidadPadre().getCodPais() == 0) {
                rcn.setPrimeraNacionalidadPadre(null);
            }

            if (rcn.getSexo().getCodSexo().equals('-')) {
                rcn.setSexo(new Sexo(PropertyGetter.getConfigProperty("SEXO_VACIO")));
            }

            if (rendertipoDeclaranteJuridico) {

                declaranteNatural = "SI";
                rcn.getClaseDocIdentidadDeclarante().setClaseDoc(declaranteNatural);

            } else {
                rcn.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico("FEN"));
            }

            rcn.setPaisNacimientoInscrito(new Pais(codPais));

            rcn.setDeptoNacimientoInscrito(new Depto(codDepto));
            rcn.setMpioNacimientoInscrito(new Mpio(codMpio));

            rcn.setEstadoProceso(new Estados(PropertyGetter
                    .getConfigProperty("ESTADO_GRABADO")));
            rcn.setTipoEventoRCx(new TipoEventoRCx(PropertyGetter
                    .getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")));
            rcn.setNotas(NotaParser.notaToString(selectListNotas));
            rcn.setNotasIRG(NotaParser.notaToStringIRG(selectListNotas));

            if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() == null || rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals("null")
                    && rendertipoDeclaranteNatural
                    || rcn.getTipoDeclaranteJuridico()
                            .getCodTipoDeclaranteJuridico().equals("")
                    && rendertipoDeclaranteJuridico
                    || rcn.getClaseDocIdentidadInscrito().getClaseDoc()
                            .equals("null")
                    || rcn.getClaseDocIdentidadTestigo1().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("null")
                    || rcn.getClaseDocIdentidadTestigo2().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("null")
                    || rcn.getClaseDocIdentidadMadre().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("")
                    || rcn.getClaseDocIdentidadPadre().getClaseDoc() == null
                    || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("")
                    || rcn.getCodOficina().getCodOficina() == null
                    || rcn.getPaisNacimientoInscrito().getCodPais().equals(0)
                    || rcn.getDeptoNacimientoInscrito().getCodDepto().equals(0)
                    || rcn.getMpioNacimientoInscrito().getCodMpio().equals(0)
                    || rcn.getTipoDocAntecedente().getCodTipoDocAntecedente()
                            .equals("")
                    || rcn.getTipoFiliacion().getCodTipoFiliacion() == '-'
                    || rcn.getGrupoSang().getGrupoSangPK() == null) {

                rcn.setCorregNacimientoInscrito(new Correg());
                rcn.getCorregNacimientoInscrito().setCodCorreg(0);

                rcn.setPrimeraNacionalidadInscrito(new Pais());
                rcn.setSegundaNacionalidadInscrito(new Pais());

                rcn.setPrimeraNacionalidadMadre(new Pais());
                rcn.setPrimeraNacionalidadPadre(new Pais());

                rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));

                if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc() == null || rcn.getClaseDocIdentidadDeclarante().getClaseDoc()
                        .equals("null")
                        && rendertipoDeclaranteNatural) {
                    msg = "Seleccione clase documento para el tipo de declarante natural";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals("null")) {
                    msg = "Seleccione clase de documento para el Inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()
                        .equals("")
                        && rendertipoDeclaranteJuridico) {
                    msg = "Si el Tipo de Declarante Juridico si esta errado o no existe en la lista o esta vacio, "
                            + " seleccione ENTIDAD en la pestana denunciantes ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadMadre().getClaseDoc() == null || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento De la Madre";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadPadre().getClaseDoc() == null || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Del Padre";
                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadTestigo1().getClaseDoc() == null || rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Testigo 1, Si no existe"
                            + " Seleccione sin informacion ";

                    mostrarMensajeError(msg);
                }

                if (rcn.getClaseDocIdentidadTestigo2().getClaseDoc() == null || rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals("null")) {
                    msg = "Seleccione tipo documento Testigo 2, Si no existe"
                            + " Seleccione sin informacion ";

                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoFiliacion().getCodTipoFiliacion() == '-') {
                    msg = "Seleccione tipo Filiacion en la pestana del inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getCodOficina().getCodOficina() == null) {
                    msg = "Seleccione Oficina de registro en la pestana del inscrito";
                    mostrarMensajeError(msg);
                }

                if (rcn.getPaisNacimientoInscrito().getCodPais().equals(0)) {
                    msg = "Seleccione Pais en la pestana del inscrito ";
                    mostrarMensajeError(msg);
                }

                if (rcn.getDeptoNacimientoInscrito().getCodDepto().equals(0)) {
                    msg = "Seleccione Departamento en la pestana del inscrito";
                    mostrarMensajeError(msg);
                }

                if (rcn.getMpioNacimientoInscrito().getCodMpio().equals(0)) {
                    msg = "Seleccione Municipio en la pestana del inscrito ";
                    mostrarMensajeError(msg);
                }

                if (grupoSang.equals("null")) {
                    msg = "Seleccione grupo de sangre en la pestana del inscrito ";
                    mostrarMensajeError(msg);
                }

                if (factorRh.equals("null")) {
                    msg = "Seleccione Factor RH en la pestana del inscrito";
                    mostrarMensajeError(msg);
                }

                if (rcn.getTipoDocAntecedente().getCodTipoDocAntecedente()
                        .equals("")) {
                    msg = "Seleccione Tipo Documento antecedente en la pestana de las notas";
                    mostrarMensajeError(msg);
                }

            } else {
                rcn.setFechaYHoraGrabacion(new Date());
                validarFechaInscripcion();
                if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                    System.out.println("Se esta editando");
                    respuesta = rcnDao.update(rcn);
                } else {
                    respuesta = rcnDao.insertar(this.rcn);
                }
            }
            if (respuesta) {
                if (rcn.getIdRCN() != null) {
                    System.out.println("id rcn generado " + rcn.getIdRCN());
                    abrirDialogoImprimirBorrador();
                }
                msg = "Se inserto Correctamente";
                mostrarMensajeInformacion(msg);
                insertarObservaciones();
                rcn.setPrimeraNacionalidadMadre(new Pais());
                rcn.setPrimeraNacionalidadPadre(new Pais());
                //prepararNuevo();

            } else {
                msg = "no se inserto El documento RCN ";
                mostrarMensajeInformacion(msg);

            }
        } else {
            rcn.setCorregNacimientoInscrito(new Correg());
            rcn.getCorregNacimientoInscrito().setCodCorreg(0);
            rcn.setPrimeraNacionalidadInscrito(new Pais());
            rcn.setSegundaNacionalidadInscrito(new Pais());
            rcn.setPrimeraNacionalidadMadre(new Pais());
            rcn.setPrimeraNacionalidadPadre(new Pais());
            rcn.setGrupoSang(new GrupoSang(new GrupoSangPK()));

            msg = "Inicie verificacion ";
            mostrarMensajeInformacion(msg);
        }
    }

    /**
     * Metodo que inserta la lista de ObservacionesRCN Primero se evaluan las
     * posibles observaciones asignadas por el sistema Despues traigo la lista
     * de observaciones asignadas por el usuario
     */
    public void insertarObservaciones() {
        boolean respuesta = false;
        String msg = null;
        validarFirmasSeleccionadas(this.selectedFirmas);

        if ((listFinalObservaciones != null && listFinalObservaciones.size() > 0)
                || (listFinalObservacionesPorSistema != null && listFinalObservacionesPorSistema.size() > 0)) {

            if (listFinalObservaciones != null && listFinalObservaciones.size() > 0) {
                for (ObservacionesDTO obserDTO : listFinalObservaciones) {
                    ObservacionesRCN observacionesRCN = new ObservacionesRCN();
                    observacionesRCN.setIdCampo(new CamposRCX(obserDTO.getIdCampo()));
                    observacionesRCN.setCodObservacion(new Observaciones(obserDTO.getCodigoObservacion()));
                    observacionesRCN.setSerial(rcn.getSerial());
                    observacionesRCN.setFechaInscripcion(rcn.getFechaInscripcion());
                    observacionesRCN.setComentario(obserDTO.getComentario());
                    observacionesRCN.setAsignadaPorSistema(false);
                    observacionesRCN.setIdRCN(rcn.getIdRCN());
                    registrosObservacionesRCN.add(observacionesRCN);
                }
            }

            if (listFinalObservacionesPorSistema != null && listFinalObservacionesPorSistema.size() > 0) {
                for (ObservacionesDTO obserDTO : listFinalObservacionesPorSistema) {
                    ObservacionesRCN observacionesRCN = new ObservacionesRCN();
                    observacionesRCN.setIdCampo(new CamposRCX(obserDTO.getIdCampo()));
                    observacionesRCN.setCodObservacion(new Observaciones(obserDTO.getCodigoObservacion()));
                    observacionesRCN.setSerial(rcn.getSerial());
                    observacionesRCN.setFechaInscripcion(rcn.getFechaInscripcion());
                    observacionesRCN.setComentario(obserDTO.getComentario());
                    observacionesRCN.setAsignadaPorSistema(true);
                    observacionesRCN.setIdRCN(rcn.getIdRCN());
                    registrosObservacionesRCN.add(observacionesRCN);
                }
            }

            respuesta = fachada.insertarObservacionesRCN(registrosObservacionesRCN);
            if (respuesta) {
                msg = "Se inserto correctamente las Observaciones";
                registrosObservacionesRCN.clear();
            } else {
                msg = "No se inserto correctamente las Observaciones";
            }
        }
    }

    public String obtenerIconoObservacionesRCN(Integer codigoCampo) {
        List<ObservacionesDTO> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCNPorCampo(codigoCampo);
        List<ObservacionesDTO> observacionesYaAgregadasAlCampoPorSistema = obtenerListaObservacionesRCNPorSistema(codigoCampo);
        if ((observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty())
                || (observacionesYaAgregadasAlCampoPorSistema != null && !observacionesYaAgregadasAlCampoPorSistema.isEmpty())) {
            return "ui-icon-notice";
        }
        return "ui-icon-comment";
    }

    public String obtenerColorIconoObservacionesRCN(Integer codigoCampo) {
        List<ObservacionesDTO> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCNPorCampo(codigoCampo);
        List<ObservacionesDTO> observacionesYaAgregadasAlCampoPorSistema = obtenerListaObservacionesRCNPorSistema(codigoCampo);
        if ((observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty())
                || (observacionesYaAgregadasAlCampoPorSistema != null && !observacionesYaAgregadasAlCampoPorSistema.isEmpty())) {
            return "background: #ce2a2a";
        }
        return "background: #e6e6e6";
    }

    /**
     * Metodo que lista todas las observaciones que aplican para cada campo Esta
     * busqueda la realiza en la tabla Observaciones A su vez este metodo lista
     * el id del campo al cual se le va a asignar una observacion en la tabla
     * camposRCx La consulta la jala de la fachada con el metodo
     * obtenerObservaciones y la Itera en un DTO llamado ListObservacionesDTO La
     * fachada a su vez jala la consulta del Manejador con el mismo nombre del
     * metodo
     * @param idCampo
     */
    public void obtenerObservaciones(Integer idCampo) {
        codigoCampoRCNSeleccionado = idCampo;
        listObservaciones = new ArrayList<ObservacionesDTO>();
        listObservacionesDTO = new ArrayList<ObservacionesDTO>();
        listObservacionesDTO = fachada
                .obtenerObservaciones(codigoCampoRCNSeleccionado);
        listObservaciones.addAll(listObservacionesDTO);
    }

    public void inicializarObservacionesPorCampos() {

        listObservaciones = new ArrayList<ObservacionesDTO>();
        for (ObservacionesDTO observacion : listObservacionesDTO) {
            ObservacionesDTO observacionDTO = new ObservacionesDTO();
            observacionDTO.setCodigoObservacion(observacion
                    .getCodigoObservacion());
            observacionDTO.setDescrObservacion(observacion
                    .getDescrObservacion());
            observacionDTO.setIdCampo(observacion.getIdCampo());
            observacionDTO.setNombreCamposRCX(observacion.getNombreCamposRCX());
            observacionDTO.setTipoRCX(observacion.getTipoRCX());
            observacionDTO.setComentario(null);
            listObservaciones.add(observacionDTO);
        }
    }

    public void listarObservacionesAPS(Integer codigoCampo) {
        asignadasPorSistema = new ArrayList<ObservacionesDTO>();
        // Obtengo todas las observaciones con su id del campo correspondiente
        // obtenerObservaciones(codigoCampo);

        // Limpiar la lista de observaciones por campo
        // inicializarObservacionesPorCampos();
        // Obtener la lista de observaciones seleccionadas para el campo
        selectListObservaciones = obtenerListaObservacionesRCNPorSistema(codigoCampo);
        for (ObservacionesDTO obserAsignadaPorSistema : selectListObservaciones) {
            if (obserAsignadaPorSistema.getAsignadaPorSistema()) {
                ObservacionesDTO obserDTO = new ObservacionesDTO();
                obserDTO.setCodigoObservacion(obserAsignadaPorSistema.getCodigoObservacion());
                obserDTO.setIdCampo(obserAsignadaPorSistema.getIdCampo());
                obserDTO.setDescrObservacion(obserAsignadaPorSistema.getDescrObservacion());
                obserDTO.setNombreCamposRCX(obserAsignadaPorSistema.getNombreCamposRCX());
                obserDTO.setTipoRCX(obserAsignadaPorSistema.getTipoRCX());
                obserDTO.setComentario(obserAsignadaPorSistema.getComentario());
                asignadasPorSistema.add(obserDTO);
            }
        }

    }

    /**
     * Se listan todas las observaciones mediante el metodo obtenerObservaciones
     * El cual recibe un parametro del idCampo
     * @param codigoCampo
     */
    public void listarObservaciones(Integer codigoCampo) {
        // Obtengo todas las observaciones con su id del campo correspondiente
        obtenerObservaciones(codigoCampo);
        listarObservacionesAPS(codigoCampo);
        // Limpiar la lista de observaciones por campo
        inicializarObservacionesPorCampos();
        // Obtener la lista de observaciones seleccionadas para el campo
        selectListObservaciones = obtenerListaObservacionesRCNPorCampo(codigoCampo);
        // Setear el comentario de la observacion seleccionada a la observacion
        // de la lista
        for (ObservacionesDTO obsSeleccionada : selectListObservaciones) {
            for (ObservacionesDTO obsToda : listObservaciones) {
                if (obsSeleccionada.getCodigoObservacion().equals(obsToda.getCodigoObservacion())) {
                    obsToda.setCodigoObservacion(obsSeleccionada.getCodigoObservacion());
                    obsToda.setDescrObservacion(obsSeleccionada.getDescrObservacion());
                    obsToda.setIdCampo(obsSeleccionada.getIdCampo());
                    obsToda.setComentario(obsSeleccionada.getComentario());
                    break;
                }
            }
        }
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgNuevaObser').show();");
    }

    public List<ObservacionesDTO> obtenerListaObservacionesRCNPorCampo(
            Integer codigoCampo) {
        List<ObservacionesDTO> observacionesYaAgregadasAlCampo = new ArrayList<ObservacionesDTO>();
        for (ObservacionesDTO observacionDTO : listFinalObservaciones) {
            if (observacionDTO.getIdCampo() != null) {
                if (observacionDTO.getIdCampo().equals(codigoCampo)) {
                    observacionesYaAgregadasAlCampo.add(observacionDTO);
                }
            }
        }
        return observacionesYaAgregadasAlCampo;
    }

    public List<ObservacionesDTO> obtenerListaObservacionesRCNPorSistema(
            Integer codigoCampo) {
        List<ObservacionesDTO> observacionesYaAgregadasAlCampo = new ArrayList<ObservacionesDTO>();
        for (ObservacionesDTO observacionDTO : listFinalObservacionesPorSistema) {
            if (observacionDTO.getIdCampo() != null
                    && observacionDTO.getIdCampo().equals(codigoCampo)) {
                observacionesYaAgregadasAlCampo.add(observacionDTO);
            }
        }
        return observacionesYaAgregadasAlCampo;
    }

    /**
     * Agrega las observaciones seleccionadas desde la datatable que se muestra
     * en el dialogo que se despliega cuando se oprime el boton "observaciones"
     * correspondiente a cada campo
     */
    public void agregarObservacionesSeleccionadas() {
        // Recorrer todas las observaciones seleccionadas y agregarlas al campo

        for (ObservacionesDTO observacionRCNSeleccionada : selectListObservaciones) {
            ObservacionesDTO obserDTO = new ObservacionesDTO();
            obserDTO.setIdCampo(observacionRCNSeleccionada.getIdCampo());
            obserDTO.setCodigoObservacion(observacionRCNSeleccionada.getCodigoObservacion());
            obserDTO.setComentario(observacionRCNSeleccionada.getComentario());
            obserDTO.setSerial(rcn.getSerial());
            obserDTO.setComentario(observacionRCNSeleccionada.getComentario());

            if (!yaExisteObservaciones(obserDTO.getIdCampo(),
                    obserDTO.getCodigoObservacion())) {
                listFinalObservaciones.add(obserDTO);

                lanzarMensaje(FacesMessage.SEVERITY_INFO, "La Observacion",
                        "La observacion " + obserDTO.getCodigoObservacion()
                        + " fue agregada ");
            }

            // else {
            // lanzarMensaje(FacesMessage.SEVERITY_ERROR,
            // "Observacion no agregada",
            // "No fue posible agregar la observacion");
            // }
        }

        // Obtener observaciones no seleccionadas
        List<ObservacionesDTO> observacionesNoSeleccionadas = obtenerListaObservacionesNoSeleccionadas(
                listObservaciones, selectListObservaciones);

        // Eliminar las observaciones no seleccionadas
        for (ObservacionesDTO observacionNoSeleccionada : observacionesNoSeleccionadas) {
            Integer codigoObservacion = observacionNoSeleccionada
                    .getCodigoObservacion();
            Integer codigoCampo = codigoCampoRCNSeleccionado;
            eliminarObservacion(codigoObservacion, codigoCampo);
        }

    }

    public void agregarObservacionesPorElSistema(ObservacionesDTO observacionesDTO) {
        listFinalObservacionesPorSistema.add(observacionesDTO);
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion "
                + observacionesDTO.getCodigoObservacion() + " Asignada", "La observacion "
                + observacionesDTO.getCodigoObservacion() + " fue Asignada al registro RCN");
    }

    /**
     * Obtiene la lista de las observaciones no seleccionadas para el campo
     *
     * @param listaObservacionesTotal
     * @param listaObservacionesSeleccionadas
     * @return la lista de observaciones no seleccionadas para el campo
     */
    public List<ObservacionesDTO> obtenerListaObservacionesNoSeleccionadas(
            List<ObservacionesDTO> listaObservacionesTotal,
            List<ObservacionesDTO> listaObservacionesSeleccionadas) {
        List<ObservacionesDTO> listaNoSeleccionadas = new ArrayList<ObservacionesDTO>();
        for (ObservacionesDTO obs : listaObservacionesTotal) {
            if (!listaObservacionesSeleccionadas.contains(obs)) {
                listaNoSeleccionadas.add(obs);
            }
        }
        return listaNoSeleccionadas;
    }

    /**
     * Verifica si la observacion ya fue agregada al registro
     * 
     * @param codigoCampo el codigo del campo que contiene la observacion a
     * verificar
     * @param codigoObservacion el codigo de la observacion a verificar
     * 
     * @return {@code true}
     */
    public boolean yaExisteObservaciones(Integer codigoCampo,
            Integer codigoObservacion) {
        // Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesDTO obser : listFinalObservaciones) {
            // Si se encuentra la observacion y asignada al campo indicado
            if (obser.getIdCampo().equals(codigoCampo)
                    && obser.getCodigoObservacion().equals(codigoObservacion)) {
                // lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " +
                // codigoObservacion + " Existente",
                // "La observacion " + codigoObservacion +
                // " ya fue agregada con anterioridad");
                return true;
            }
        }
        return false;
    }

    public boolean yaExisteObservacionesPorSistema(Integer codigoCampo,
            Integer codigoObservacion) {
        // Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesDTO obser : listFinalObservacionesPorSistema) {
            // Si se encuentra la observacion y asignada al campo indicado
            if (obser.getIdCampo().equals(codigoCampo)
                    && obser.getCodigoObservacion().equals(codigoObservacion)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Elimina una observacion agregada al registro RCN
     *
     * @param codigoCampo el codigo del campo que contiene la observacion a
     * eliminar
     * @param codigoObservacion el codigo de la observacion a eliminar
     */
    public void eliminarObservacion(Integer codigoObservacion,
            Integer codigoCampo) {
        // Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesDTO observacionDTO : listFinalObservaciones) {
            // Si se encuentra la observacion y asignada al campo indicado
            if (observacionDTO.getCodigoObservacion().equals(codigoObservacion)
                    && observacionDTO.getIdCampo().equals(codigoCampo)) {

                listFinalObservaciones.remove(observacionDTO);
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion "
                        + codigoObservacion + " eliminada", "La observacion "
                        + codigoObservacion + " fue elminada del registro RCN");
                break;
            }
        }
    }

    public void eliminarObservacionPorSistemas(Integer codigoObservacion,
            Integer codigoCampo) {
        // Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesDTO observacionDTO : listFinalObservacionesPorSistema) {
            // Si se encuentra la observacion y asignada al campo indicado
            if (observacionDTO.getCodigoObservacion().equals(codigoObservacion)
                    && observacionDTO.getIdCampo().equals(codigoCampo)) {

                listFinalObservacionesPorSistema.remove(observacionDTO);
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion "
                        + codigoObservacion + " eliminada", "La observacion "
                        + codigoObservacion + " fue elminada del registro RCN");
                break;
            }
        }
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(FacesMessage.Severity tipo, String titulo,
            String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    public String imprimirBorrador() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcn.class
                .getSimpleName().toUpperCase());
        sesion.setAttribute("impresionBorradorRC", rcn.getIdRCN());
        return "/ExpedirRCN/imprimirBorradorRCN.xhtml";
    }

    public void abrirDialogoImprimirBorrador() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').show();");
    }

    public void ocultarDialogoImprimirBorrardor() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').hide();");
        String msg = "Se inserto Correctamente";
        mostrarMensajeInformacion(msg);
        codPrimeraNacionalidadPais = null;
        codSegundaNacionalidadPais = null;
        codPais = null;
        codDepto = null;
        serial = null;
        PersonaJuridica = null;
        this.selectOficina = new ViewOficina();
        verificar = false;
        grupoSang = null;
        factorRh = null;
        sexo = null;
        this.fechaInscripcion = new FechaInvalidaDataModel();
        this.fechaNacimiento = new FechaInvalidaDataModel();
        renderedNAFS = false;
        renderedRegistroExpedido = false;
        renderedConsultaRegistroExpedido = false;
        prepararNuevo();
    }

    protected String getIpClient() {

        return ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).getRemoteAddr();
    }

    public Rcn getRcn() {

        if (rcn == null) {
            rcn = new Rcn();
        }
        return rcn;
    }

    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

    public List<Oficina> getListComparar() {
        return listComparar;
    }

    public void setListComparar(List<Oficina> listComparar) {
        this.listComparar = listComparar;
    }

    public List<OficinaDTO> getListTipoOficinas() {
        listTipoOficinas = fachada.obtenerTiposDeOficinas();
        return listTipoOficinas;
    }

    public ObservacionesDTO getValueSelected() {
        return valueSelected;
    }

    public void setValueSelected(ObservacionesDTO valueSelected) {
        this.valueSelected = valueSelected;
    }

    public List<RcnDTO> getListNAFS() {
        return listNAFS;
    }

    public List<ViewOficina> getListTodasOficinas() {
        return listTodasOficinas;
    }

    public void setListTodasOficinas(List<ViewOficina> listTodasOficinas) {
        this.listTodasOficinas = listTodasOficinas;
    }

    public List<ObservacionesDTO> getListObservaciones() {
        return listObservaciones;
    }

    public void setListObservaciones(List<ObservacionesDTO> listObservaciones) {
        this.listObservaciones = listObservaciones;
    }

    public List<ObservacionesDTO> getListObservacionesDTO() {
        return listObservacionesDTO;
    }

    public void setListObservacionesDTO(
            List<ObservacionesDTO> listObservacionesDTO) {
        this.listObservacionesDTO = listObservacionesDTO;
    }

    public List<ObservacionesDTO> getSelectListObservaciones() {
        return selectListObservaciones;
    }

    public void setSelectListObservaciones(
            List<ObservacionesDTO> selectListObservaciones) {
        this.selectListObservaciones = selectListObservaciones;
    }

    public List<RcnDTO> getListExpedidoInscrito() {
        return listExpedidoInscrito;
    }

    public void setListExpedidoInscrito(List<RcnDTO> listExpedidoInscrito) {
        this.listExpedidoInscrito = listExpedidoInscrito;
    }

    public ViewOficina getViewOficina() {
        return viewOficina;
    }

    public void setViewOficina(ViewOficina viewOficina) {
        this.viewOficina = viewOficina;
    }

    public Oficinaantiguo getOficinaAntigua() {
        return oficinaAntigua;
    }

    public void setOficinaAntigua(Oficinaantiguo oficinaAntigua) {
        this.oficinaAntigua = oficinaAntigua;
    }

    public Oficina getCompararOficinas() {
        return compararOficinas;
    }

    public void setCompararOficinas(Oficina compararOficinas) {
        this.compararOficinas = compararOficinas;
    }

    public FechaInvalidaDataModel getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public OficinaDTO getOficinaDTO() {
        return oficinaDTO;
    }

    public void setOficinaDTO(OficinaDTO oficinaDTO) {
        this.oficinaDTO = oficinaDTO;
    }

    public ObservacionesDTO getObservacionesDTO() {
        if (observacionesDTO == null) {
            observacionesDTO = new ObservacionesDTO();
        }
        return observacionesDTO;
    }

    public void setObservacionesDTO(ObservacionesDTO observacionesDTO) {
        this.observacionesDTO = observacionesDTO;
    }

    public List<TipoDocRCxDTO> getListPadreRCN() {

        return listPadreRCN;
    }

    public void setListPadreRCN(List<TipoDocRCxDTO> listPadreRCN) {
        this.listPadreRCN = listPadreRCN;
    }

    public List<TipoDocRCxDTO> getListInscrito() {
        return listInscrito;
    }

    public List<TipoDocRCxDTO> getListDeclarante() {
        return listDeclarante;
    }

    public List<TipoDocRCxDTO> getListTestigos() {
        return listTestigos;
    }

    public void setListTestigos(List<TipoDocRCxDTO> listTestigos) {
        this.listTestigos = listTestigos;
    }

    public void setListDeclarante(List<TipoDocRCxDTO> listDeclarante) {
        this.listDeclarante = listDeclarante;
    }

    public void setListInscrito(List<TipoDocRCxDTO> listInscrito) {
        this.listInscrito = listInscrito;
    }

    public ArrayList<Integer> getLista() {
        return lista;
    }

    public void setLista(ArrayList<Integer> lista) {
        this.lista = lista;
    }

    public Boolean getRendertipoDeclaranteNatural() {
        return rendertipoDeclaranteNatural;
    }

    public void setRendertipoDeclaranteNatural(
            Boolean rendertipoDeclaranteNatural) {
        this.rendertipoDeclaranteNatural = rendertipoDeclaranteNatural;
    }

    public Boolean getRenderNumeroDocumentoInscrito() {
        return renderNumeroDocumentoInscrito;
    }

    public void setRenderNumeroDocumentoInscrito(
            Boolean renderNumeroDocumentoInscrito) {
        this.renderNumeroDocumentoInscrito = renderNumeroDocumentoInscrito;
    }

    public int getActiveSiguiente() {
        return activeSiguiente;
    }

    public void setActiveSiguiente(int activeSiguiente) {
        this.activeSiguiente = activeSiguiente;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public PostGrabacionRCNDTO getPostGrabacionRCNDTO() {

        return postGrabacionRCNDTO;
    }

    public void setPostGrabacionRCNDTO(PostGrabacionRCNDTO postGrabacionRCNDTO) {
        this.postGrabacionRCNDTO = postGrabacionRCNDTO;
    }

    public Timestamp getInitDate() {
        return initDate;
    }

    public void setInitDate(Timestamp initDate) {
        this.initDate = initDate;
    }

    public SerialInternoBean getSerialInternoBean() {
        return serialInternoBean;
    }

    public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
        this.serialInternoBean = serialInternoBean;
    }

    public Boolean getVerificar() {
        return verificar;
    }

    public void setVerificar(Boolean verificar) {
        this.verificar = verificar;
    }

    public SircTI getVti() {
        return vti;
    }

    public void setVti(SircTI vti) {
        this.vti = vti;
    }

    public List<TipoDocAntecedente> getListTipoDocAntecedente() {
        return listTipoDocAntecedente;
    }

    public void setListTipoDocAntecedente(
            List<TipoDocAntecedente> listTipoDocAntecedente) {
        this.listTipoDocAntecedente = listTipoDocAntecedente;
    }

    public List<Notas> getListNotas() {
        return listNotas;
    }

    public void setListNotas(List<Notas> listNotas) {
        this.listNotas = listNotas;
    }

    public List<Notas> getSelectListNotas() {

        return selectListNotas;
    }

    public void setSelectListNotas(List<Notas> selectListNotas) {
        this.selectListNotas = selectListNotas;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public List<ViewLugarNacimiento> getListLugarDeNacimiento() {
        return listLugarDeNacimiento;
    }

    public void setListLugarDeNacimiento(
            List<ViewLugarNacimiento> listLugarDeNacimiento) {
        this.listLugarDeNacimiento = listLugarDeNacimiento;
    }

    public List<Pais> getListPais() {
        return listPais;
    }

    public void setListPais(List<Pais> listPais) {
        this.listPais = listPais;
    }

    public List<ViewLugarNacimiento> getListDeptos() {
        return listDeptos;
    }

    public void setListDeptos(List<ViewLugarNacimiento> listDeptos) {
        this.listDeptos = listDeptos;
    }

    public Short getCodDepto() {
        return codDepto;
    }

    public void setCodDepto(Short codDepto) {
        this.codDepto = codDepto;
    }

    public Integer getCodPais() {
        return codPais;
    }

    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }

    public List<ViewLugarNacimiento> getListMpios() {

        return listMpios;
    }

    public void setListMpios(List<ViewLugarNacimiento> listMpios) {
        this.listMpios = listMpios;
    }

    public Integer getCodMpio() {
        return codMpio;
    }

    public void setCodMpio(Integer codMpio) {
        this.codMpio = codMpio;
    }

    public int getCodCorreg() {
        return codCorreg;
    }

    public void setCodCorreg(int codCorreg) {
        this.codCorreg = codCorreg;
    }

    public List<Correg> getListCorregs() {
        return listCorregs;
    }

    public void setListCorregs(List<Correg> listCorregs) {
        this.listCorregs = listCorregs;
    }

    public String getCodiOficina() {
        return codiOficina;
    }

    public void setCodiOficina(String codiOficina) {
        this.codiOficina = codiOficina;
    }

    public Boolean getRendertipoDeclaranteJuridico() {
        return rendertipoDeclaranteJuridico;
    }

    public void setRendertipoDeclaranteJuridico(
            Boolean rendertipoDeclaranteJuridico) {
        this.rendertipoDeclaranteJuridico = rendertipoDeclaranteJuridico;
    }

    public List<TipoDeclaranteJuridico> getListDeclaranteJuridico() {
        return listDeclaranteJuridico;
    }

    public void setListDeclaranteJuridico(
            List<TipoDeclaranteJuridico> listDeclaranteJuridico) {
        this.listDeclaranteJuridico = listDeclaranteJuridico;
    }

    public List<ViewOficina> getFilteredOficina() {
        return filteredOficina;
    }

    public void setFilteredOficina(List<ViewOficina> filteredOficina) {
        this.filteredOficina = filteredOficina;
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

    public void onRowSelect(SelectEvent event) {
        FacesMessage msg = new FacesMessage("Car Selected",
                ((ViewOficina) event.getObject()).getCodOficina());
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    public void onRowUnselect(UnselectEvent event) {
        FacesMessage msg = new FacesMessage("Car Unselected",
                ((ViewOficina) event.getObject()).getCodOficina());
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    public Boolean getPersonaJuridica() {
        return PersonaJuridica;
    }

    public void setPersonaJuridica(Boolean personaJuridica) {
        PersonaJuridica = personaJuridica;
    }

    public Boolean getRenderSinTestigo1() {
        return renderSinTestigo1;
    }

    public void setRenderSinTestigo1(Boolean renderSinTestigo1) {
        this.renderSinTestigo1 = renderSinTestigo1;
    }

    public Boolean getRenderSinTestigo2() {
        return renderSinTestigo2;
    }

    public void setRenderSinTestigo2(Boolean renderSinTestigo2) {
        this.renderSinTestigo2 = renderSinTestigo2;
    }

    public List<String> getSelectedFirmas() {
        return selectedFirmas;
    }

    public void setSelectedFirmas(List<String> selectedFirmas) {

        this.selectedFirmas = selectedFirmas;

    }

    public void validarFirmasSeleccionadas(List<String> verificacionFirmasSeleccionadasList) {

        if (verificacionFirmasSeleccionadasList.contains("FD")) {
            System.out.println("NO selecciono FD");
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(153);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DECLARANTE"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 61 en caso de que exista,
             * no la agraga de nuevo
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

            /**
             * Se elimina la observacion 61 en caso de que exista y que el
             * documento del inscrito tenga una longitud de 10 y este correcto
             */
//        } else if (!verificacionFirmasSeleccionadasList.contains("FD")) {
//            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
//            observacionesDTO.setIdCampo(153);
//            observacionesDTO
//                    .setCodigoObservacion(PropertyGetter
//                            .getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DECLARANTE"));
//            eliminarObservacionPorSistemas(
//                    observacionesDTO.getCodigoObservacion(),
//                    observacionesDTO.getIdCampo());
        }

        if (verificacionFirmasSeleccionadasList.contains("FFA")) {
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(185);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_RECONOCIMIENTO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 44 en caso de que exista,
             * no la agraga de nuevo
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

        if (verificacionFirmasSeleccionadasList.contains("FFR")) {
            System.out.println("NO selecciono FFR");
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(184);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 44 en caso de que exista,
             * no la agraga de nuevo
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

        if (verificacionFirmasSeleccionadasList.contains("FP")) {
            System.out.println("NO selecciono FP");
            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(141);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_EL_PADRE_O_LA_MADRE_EN_RECONOCIMIENTO"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 45
             *
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

        if (verificacionFirmasSeleccionadasList.contains("FT1")) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(162);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 45
             *
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

        if (verificacionFirmasSeleccionadasList.contains("FT2")) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(169);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 45
             *
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

        if (verificacionFirmasSeleccionadasList.contains("FT2")) {

            ObservacionesDTO observacionesDTO = new ObservacionesDTO();
            ObservacionesDTO observacionesIdDTO = new ObservacionesDTO();
            observacionesDTO.setIdCampo(169);
            observacionesDTO.setCodigoObservacion(PropertyGetter.getIntegerProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2"));
            observacionesIdDTO = fachada.obtenerObservcionesPorId(observacionesDTO.getCodigoObservacion());
            observacionesDTO.setDescrObservacion(observacionesIdDTO.getDescrObservacion());
            observacionesIdDTO = fachada.obtenerCampoPorId(observacionesDTO.getIdCampo());
            observacionesDTO.setNombreCamposRCX(observacionesIdDTO.getNombreCamposRCX());
            observacionesDTO.setTipoRCX(observacionesIdDTO.getTipoRCX());
            observacionesDTO.setSerial(rcn.getSerial());
            observacionesDTO.setAsignadaPorSistema(true);

            /**
             * se verifica si ya existe la observacion 45
             *
             */
            if (!yaExisteObservacionesPorSistema(
                    observacionesDTO.getIdCampo(),
                    observacionesDTO.getCodigoObservacion())) {
                listFinalObservacionesPorSistema.add(observacionesDTO);
            }

        }

    }

    public Integer getCodigoCampoRCNSeleccionado() {
        return codigoCampoRCNSeleccionado;
    }

    public void setCodigoCampoRCNSeleccionado(Integer codigoCampoRCNSeleccionado) {
        this.codigoCampoRCNSeleccionado = codigoCampoRCNSeleccionado;
    }

    public ObservacionesRCN getObservacionesRCN() {
        return observacionesRCN;
    }

    public void setObservacionesRCN(ObservacionesRCN observacionesRCN) {
        this.observacionesRCN = observacionesRCN;
    }

    public List<ObservacionesDTO> getListFinalObservaciones() {
        return listFinalObservaciones;
    }

    public void setListFinalObservaciones(
            List<ObservacionesDTO> listFinalObservaciones) {
        this.listFinalObservaciones = listFinalObservaciones;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public String getNotaOtro() {
        return notaOtro;
    }

    public void setNotaOtro(String notaOtro) {
        this.notaOtro = notaOtro;
    }

    public Boolean getValidacionNuip() {
        return validacionNuip;
    }

    public void setValidacionNuip(Boolean validacionNuip) {
        this.validacionNuip = validacionNuip;
    }

    public Set<GrupoSang> getListGrupSanguineo() {
        IRcnDao rcnDao = new RcnDao();
        listGrupSanguineo = rcnDao.obtenerGrupoSanguineo();
        return listGrupSanguineo;
    }

    public void setListGrupSanguineo(Set<GrupoSang> listGrupSanguineo) {
        this.listGrupSanguineo = listGrupSanguineo;
    }

    public Boolean getRenderedNAFS() {
        return renderedNAFS;
    }

    public void setRenderedNAFS(Boolean renderedNAFS) {
        this.renderedNAFS = renderedNAFS;
    }

    public Boolean getRenderedRegistroExpedido() {
        return renderedRegistroExpedido;
    }

    public void setRenderedRegistroExpedido(Boolean renderedRegistroExpedido) {
        this.renderedRegistroExpedido = renderedRegistroExpedido;
    }

    public Boolean getRenderedSinInformacionDePadre() {
        return renderedSinInformacionDePadre;
    }

    public void setRenderedSinInformacionDePadre(
            Boolean renderedSinInformacionDePadre) {
        this.renderedSinInformacionDePadre = renderedSinInformacionDePadre;
    }

    public Boolean getRenderedExistenciaRCN() {
        return renderedExistenciaRCN;
    }

    public void setRenderedExistenciaRCN(Boolean renderedExistenciaRCN) {
        this.renderedExistenciaRCN = renderedExistenciaRCN;
    }

    public Boolean getRenderedVerificacion() {
        return renderedVerificacion;
    }

    public void setRenderedVerificacion(Boolean renderedVerificacion) {
        this.renderedVerificacion = renderedVerificacion;
    }

    public String getComentarioNota() {
        return comentarioNota;
    }

    public void setComentarioNota(String comentarioNota) {
        this.comentarioNota = comentarioNota;
    }

    public List<TipoFiliacion> getListTipoFiliacion() {
        ITipoFiliacionDao tipoFiliacionDao = new TipoFiliacionDao();
        listTipoFiliacion = tipoFiliacionDao.ObtenerTodos();
        return listTipoFiliacion;
    }

    public void setListTipoFiliacion(List<TipoFiliacion> listTipoFiliacion) {
        this.listTipoFiliacion = listTipoFiliacion;
    }

    public Set<GrupoSang> getListFactorRH() {
        IRcnDao rcnDao = new RcnDao();
        listFactorRH = rcnDao.obtenerFactorRH();
        return listFactorRH;
    }

    public void setListFactorRH(Set<GrupoSang> listFactorRH) {
        this.listFactorRH = listFactorRH;
    }

    public String getGrupoSang() {
        return grupoSang;
    }

    public void setGrupoSang(String grupoSang) {
        this.grupoSang = grupoSang;
    }

    public Integer getCodSegundaNacionalidadPais() {
        return codSegundaNacionalidadPais;
    }

    public Integer getCodPrimeraNacionalidadPais() {
        return codPrimeraNacionalidadPais;
    }

    public void setCodPrimeraNacionalidadPais(Integer codPrimeraNacionalidadPais) {
        this.codPrimeraNacionalidadPais = codPrimeraNacionalidadPais;
    }

    public void setCodSegundaNacionalidadPais(Integer codSegundaNacionalidadPais) {
        this.codSegundaNacionalidadPais = codSegundaNacionalidadPais;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Date getHoraDeNacimiento() {
        return horaDeNacimiento;
    }

    public void setHoraDeNacimiento(Date horaDeNacimiento) {
        this.horaDeNacimiento = horaDeNacimiento;
    }

    public List<Particula> getListParticula() {
        IRcnDao particulaDao = new RcnDao();
        listParticula = particulaDao.obtenerParticula();
        return listParticula;
    }

    public void setListParticula(List<Particula> listParticula) {
        this.listParticula = listParticula;
    }

    public List<ObservacionesDTO> getAsignadasPorSistema() {
        return asignadasPorSistema;
    }

    public void setAsignadasPorSistema(
            List<ObservacionesDTO> asignadasPorSistema) {
        this.asignadasPorSistema = asignadasPorSistema;
    }

    public List<ObservacionesDTO> getListFinalObservacionesPorSistema() {
        return listFinalObservacionesPorSistema;
    }

    public void setListFinalObservacionesPorSistema(
            List<ObservacionesDTO> listFinalObservacionesPorSistema) {
        this.listFinalObservacionesPorSistema = listFinalObservacionesPorSistema;
    }

    public Date getFechaPrueba() {
        return fechaPrueba;
    }

    public void setFechaPrueba(Date fechaPrueba) {
        this.fechaPrueba = fechaPrueba;
    }

    public FechaInvalidaDataModel getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(FechaInvalidaDataModel fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Boolean getNuipAlfanumerico() {
        return nuipAlfanumerico;
    }

    public void setNuipAlfanumerico(Boolean nuipAlfanumerico) {
        this.nuipAlfanumerico = nuipAlfanumerico;
    }

    public Boolean getNuipAlfanumericoValido() {
        return nuipAlfanumericoValido;
    }

    public void setNuipAlfanumericoValido(Boolean nuipAlfanumericoValido) {
        this.nuipAlfanumericoValido = nuipAlfanumericoValido;
    }

    public Boolean getNipNumericoDeOnce() {
        return nipNumericoDeOnce;
    }

    public void setNipNumericoDeOnce(Boolean nipNumericoDeOnce) {
        this.nipNumericoDeOnce = nipNumericoDeOnce;
    }

    public Boolean getNipNumericoDeOnceValido() {
        return nipNumericoDeOnceValido;
    }

    public void setNipNumericoDeOnceValido(Boolean nipNumericoDeOnceValido) {
        this.nipNumericoDeOnceValido = nipNumericoDeOnceValido;
    }

    public Boolean getRenderedTomoYFolioDePadre() {
        return renderedTomoYFolioDePadre;
    }

    public void setRenderedTomoYFolioDePadre(Boolean renderedTomoYFolioDePadre) {
        this.renderedTomoYFolioDePadre = renderedTomoYFolioDePadre;
    }

    public Boolean getRenderedTomoYFolioDeMadre() {
        return renderedTomoYFolioDeMadre;
    }

    public void setRenderedTomoYFolioDeMadre(Boolean renderedTomoYFolioDeMadre) {
        this.renderedTomoYFolioDeMadre = renderedTomoYFolioDeMadre;
    }

    public List<String> getTomoYFolioPadres() {
        return tomoYFolioPadres;
    }

    public void setTomoYFolioPadres(List<String> tomoYFolioPadres) {
        this.tomoYFolioPadres = tomoYFolioPadres;
    }

    public String getFactorRh() {
        return factorRh;
    }

    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    public Integer getFolioPadre() {
        return folioPadre;
    }

    public void setFolioPadre(Integer folioPadre) {
        this.folioPadre = folioPadre;
    }

    public Integer getTomoPadre() {
        return tomoPadre;
    }

    public void setTomoPadre(Integer tomoPadre) {
        this.tomoPadre = tomoPadre;
    }

    public Integer getFolioMadre() {
        return folioMadre;
    }

    public void setFolioMadre(Integer folioMadre) {
        this.folioMadre = folioMadre;
    }

    public Integer getTomoMadre() {
        return tomoMadre;
    }

    public void setTomoMadre(Integer tomoMadre) {
        this.tomoMadre = tomoMadre;
    }

    public Boolean getRenderNumeroDocumentoInscritoPorBotonContinuar() {
        return renderNumeroDocumentoInscritoPorBotonContinuar;
    }

    public void setRenderNumeroDocumentoInscritoPorBotonContinuar(
            Boolean renderNumeroDocumentoInscritoPorBotonContinuar) {
        this.renderNumeroDocumentoInscritoPorBotonContinuar = renderNumeroDocumentoInscritoPorBotonContinuar;
    }

    public ViewOficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }

    public void setOficinaSeleccionada(ViewOficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
    }

    public Rcn getRcnPrueba() {
        return rcnPrueba;
    }

    public void setRcnPrueba(Rcn rcnPrueba) {
        this.rcnPrueba = rcnPrueba;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(
            EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    public Boolean getRenderedDescricionTipoAntecedente() {
        return renderedDescricionTipoAntecedente;
    }

    public void setRenderedDescricionTipoAntecedente(
            Boolean renderedDescricionTipoAntecedente) {
        this.renderedDescricionTipoAntecedente = renderedDescricionTipoAntecedente;
    }

    public String getDescDocumentAntecedente() {
        return descDocumentAntecedente;
    }

    public void setDescDocumentAntecedente(String descDocumentAntecedente) {
        this.descDocumentAntecedente = descDocumentAntecedente;
    }

    public Boolean getRenderedConsultaRegistroExpedido() {
        return renderedConsultaRegistroExpedido;
    }

    public void setRenderedConsultaRegistroExpedido(
            Boolean renderedConsultaRegistroExpedido) {
        this.renderedConsultaRegistroExpedido = renderedConsultaRegistroExpedido;
    }

    public Boolean getRenderedTipoDeFiliacion() {
        return renderedTipoDeFiliacion;
    }

    public void setRenderedTipoDeFiliacion(Boolean renderedTipoDeFiliacion) {
        this.renderedTipoDeFiliacion = renderedTipoDeFiliacion;
    }

    public String getSexoMadre() {
        return sexoMadre;
    }

    public void setSexoMadre(String sexoMadre) {
        this.sexoMadre = sexoMadre;
    }

    public String getSexoPadre() {
        return sexoPadre;
    }

    public void setSexoPadre(String sexoPadre) {
        this.sexoPadre = sexoPadre;
    }

}
