/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

// <editor-fold desc="Importar Paquetes" defaultstate="collapsed">
import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBean;
import co.gov.rnec.srcw.business.cucomunes.NotasBean;
import co.gov.rnec.srcw.business.cucomunes.ObservacionesBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.postgrabacionrcd.CargarDatosBean.RegistroCoincidente;
import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NotasUtilities.NotaConInfoAdicional;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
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
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.primefaces.component.tabview.TabView;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.TabChangeEvent;
import org.primefaces.event.UnselectEvent;
// </editor-fold>

/**
 *
 * @author SIE-DEV
 */
@ManagedBean(name = "postGrabacionRCDBean")
@ViewScoped
public class PostGrabacionRCDBean implements Serializable {

    // <editor-fold desc="Datos Registro RCD" defaultstate="collapsed">
    /**
     * Bandera que indica si se resetean los valores despues de elegir el tipo
     * de postgrabacion
     */
    public boolean resetearValores;
    /**
     * Bandera que indica si actualmente se esta en Expedicion
     */
    private boolean estaEnExpedicion;

    /**
     * Bandera que indica si actualmente se esta en Reemplazo
     */
    private boolean estaEnReemplazo;
    /**
     * El nombre del archivo de la interfaz grafica de Expedicion
     */
    private final String nombreArchivoVistaExpedicion = "postGrabacionRCDExp.xhtml";

    /**
     * El nombre del archivo de la interfaz grafica de Reemplazo
     */
    private final String nombreArchivoVistaReemplazo = "postGrabacionRCDRem.xhtml";

    /**
     * Representa un registro de la entidad RCD
     */
    private Rcd rcd;

    /**
     * Representa el registro coincidente seleccionado
     */
    private RegistroCoincidente registroCoincidenteSeleccionado;

    /**
     * Representa el registro Rcd seleccionado de la busqueda
     */
    private Rcd rcdSeleccionadoBusqueda;

    /**
     * Representa el registro SircRCD seleccionado de la busqueda
     */
    private SircRCD sircRcdSeleccionadoBusqueda;

    /**
     * Fecha Invalida DataModel para la fecha de inscripcion
     */
    private FechaInvalidaDataModel fechaInscripcion;

    /**
     * Fecha Invalida DataModel para la fecha de defuncion
     */
    private FechaInvalidaDataModel fechaDefuncion;

    /**
     * Fecha Invalida DataModel para la fecha de sentencia
     */
    private FechaInvalidaDataModel fechaSentencia;

    /**
     * La fecha actual del sistema
     */
    private Date fechaActual;

    /**
     * Hace referencia a la pestana actual del tabView
     */
    private int pestanaActual;

    /**
     * Valida si la opcion de postGrabacion elegida es serial
     */
    private Integer opcionPostGrabacion;

    /**
     * Valida si se deshabilita la opcion de postgrabacion
     */
    private boolean disabledOpcionPostGrabacion;

    /**
     * Bandera que indica si se renderiza la opcion para seleccionar el tipo de
     * postgrabacion
     */
    private boolean renderedOpcionPostGrabacion;

    /**
     * Bandera que indica si se renderiza la busqueda del registro RCD para el
     * reemplazo
     */
    private boolean renderedBuscarFechaInsSerial;

    /**
     * Bandera que indica si se renderiza los registros coincidentes con la
     * busqueda
     */
    private boolean renderedRegistrosAReemplazar;

    /**
     * Bandera que indica si se deshabilita el boton continuar de la seccion
     * "Buscar"
     */
    private boolean disabledBuscarBtContinuar;

    /**
     * lista que contiene las clases de documento para el implicado
     */
    private List<TipoDocRCx> claseDocumentoEIList;

    /**
     * lista que contiene las clases de documento para el denunciante
     */
    private List<TipoDocRCx> claseDocumentoEDList;

    /**
     * lista que contiene las clases de documento para el testigo 1
     */
    private List<TipoDocRCx> claseDocumentoT1List;

    /**
     * lista que contiene las clases de documento para el testigo 2
     */
    private List<TipoDocRCx> claseDocumentoT2List;

    /**
     * Lista que contiene los tipos de documento antecedente
     */
    private List<TipoAntecedenteRCx> tipoDocumentoAntecedenteList;

    /**
     * Lista que contiente los tipos de declarante juridico
     */
    private List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoList;

    /**
     * Lista que contiente las opciones para el selector sexo
     */
    private List<Sexo> sexoList;

    /**
     * La lista de las firmas seleccionadas en la verificacion de firmas
     */
    private List<String> verificacionFirmasSeleccionadasList;

    /**
     * La lista de departamentos
     */
    private List<Pais> paisList;

    /**
     * La lista de departamentos
     */
    private List<Depto> departamentosList;

    /**
     * La lista de municipios
     */
    private List<Mpio> municipiosList;

    /**
     * La lista de registros coincidentes por RCD y VRCD
     */
    private List<RegistroCoincidente> registrosCoincidentes;

    /**
     * La lista de registros coincidentes por RCD y VRCD
     */
    private List<RegistroCoincidente> registrosCoincidentesBusq;

    /**
     * Tipo de declarante juridico seleccionado
     */
    private TipoDeclaranteJuridicoRCx tipoDeclaranteJuridico;

    /**
     * Tipo de documento antecedente seleccionado
     */
    private TipoAntecedenteRCx tipoDocumentoAntecedente;

    /**
     * El tipo de denunciante seleccionado en el selectOneMenu
     * "somTipoDenunciante"
     */
    private String tipoDenunciate;

    /**
     * Clase de Documento seleccionada para el inscrito
     */
    private TipoDocRCx claseDocumentoInscrito;

    /**
     * Clase de Documento seleccionada para el denunciante
     */
    private TipoDocRCx claseDocumentoDenunciante;

    /**
     * Clase de Documento seleccionada para el testigo 1
     */
    private TipoDocRCx claseDocumentoTestigo1;

    /**
     * Clase de Documento seleccionada para el testigo 2
     */
    private TipoDocRCx claseDocumentoTestigo2;

    /**
     * Bandera que indica si el numero de documento del inscrito es requerido
     */
    private boolean numDocumentoInscritoRequerido;

    /**
     * Bandera que indica si el numero de documento del inscrito es renderizado
     */
    private boolean numDocumentoInscritoRendered;

    /**
     * Bandera que indica si el numero de documento del denunciante es requerido
     */
    private boolean numDocumentoDenuncianteRequerido;

    /**
     * Bandera que indica si el numero de documento del denunciante es
     * renderizado
     */
    private boolean numDocumentoDenuncianteRendered;

    /**
     * Bandera que indica si el numero de documento del testigo 1 es requerido
     */
    private boolean numDocumentoTestigo1Requerido;

    /**
     * Bandera que indica si el numero de documento del testigo 1 es renderizado
     */
    private boolean numDocumentoTestigo1Rendered;

    /**
     * Bandera que indica si el numero de documento del testigo 2 es requerido
     */
    private boolean numDocumentoTestigo2Requerido;

    /**
     * Bandera que indica si el numero de documento del testigo 1 es renderizado
     */
    private boolean numDocumentoTestigo2Rendered;

    /**
     * Bandera que indica si las opciones para persona natural son renderizadas
     */
    private boolean personaNaturalRendered;

    /**
     * Bandera que indica si deshabilitan los datos basicos del inscrito
     */
    private boolean renderedDocumentosImplicados;

    /**
     * Bandera que indica si ya se validaron los documentos implicados
     */
    public boolean renderedDatosImplicados;

    /**
     * Bandera que indica si se renderiza la busqueda de los registros
     * coincidentes
     */
    public boolean renderedBuscarRegistrosCoincidentes;

    /**
     * Bandera que indica si se renderiza la seccion "Registros Coincidentes"
     */
    public boolean renderedRegistrosCoincidentes;

    /**
     * Bandera que indica si se renderiza la descripcion del documento
     * presentado
     */
    private boolean descripcionDocumentoPresentadoRendered;

    /**
     * Bandera que indica si se renderiza la informacion de la autorizacion
     * judicial
     */
    private boolean informacionAutorizacionJudicialRendered;
    
    // Adicion por HU-69, Nitolo Inicia
    /**
     * Bandera que indica si se renderiza la informacion del nombre y 
     * cargo funcionario medico
     */
    private boolean informacionNombreCargoFuncionarioMedicoRendered;
    // Adicion por HU-69, Nitolo Finaliza

    /**
     * Bandera que indica si se renderiza la informacion de la orden judicial
     */
    private boolean informacionOrdenJudicialRendered;

    /**
     * La descripcion adicional para el documento presentado
     */
    private String descripcionDocumentoPresentado;

    /**
     * La descripcion adicional para el declarante
     */
    private String descripcionDeclarante;

    /**
     * El numero de tomo en caso de que la clase de documento del inscrito
     * elegida sea tomo y folio
     */
    private String numDocInscritoNumTomo;

    /**
     * El numero de folio en caso de que la clase de documento del inscrito
     * elegida sea tomo y folio
     */
    private String numDocInscritoNumFolio;

    /**
     * El codigo de oficina en caso de que la clase de documento del inscrito
     * elegida sea tomo y folio
     */
    private String numDocInscritoCodOficina;

    /**
     * El tipo de registro en caso de que la clase de documento del inscrito
     * elegida sea tomo y folio
     */
    private String numDocInscritoTipoRegistro;

    /**
     * Lista de los registros encontrados en la tabla RCD coincidentes con el
     * serial y la fecha de inscripcion
     */
    private List<Rcd> registrosRCDCoincidentes;

    /**
     * Lista de los registros encontrados en la tabla RCD coincidentes con el
     * serial y la fecha de inscripcion mediante la busqueda inicial para el
     * reemplazo
     */
    private List<Rcd> registrosRCDCoincidentesBusq;

    /**
     * Lista de los registros encontrados en la tabla VRCD coincidentes con el
     * serial y la fecha de inscripcion
     */
    private List<SircRCD> registrosSircRCDCoincidentes;

    /**
     * Lista de los registros encontrados en la tabla VRCD coincidentes con el
     * serial y la fecha de inscripcion mediante la busqueda inicial para el
     * reemplazo
     */
    private List<SircRCD> registrosSircRCDCoincidentesBusq;
    
    /**
     * Codigo para el estado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    
    private String mensajeDobleIscripcion = "";
    // </editor-fold>  

    // <editor-fold desc="Datos Busqueda Registro A Editar" defaultstate="collapsed">
    /**
     * La fecha de inscripcion insertada para realizar la busqueda de los
     * registros rcd coincidentes
     */
    private FechaInvalidaDataModel fechaInscripcionBusq;

    /**
     * La fecha de defuncion insertado para realizar la busqueda de los
     * registros rcd coincidentes por NAFS
     */
    private FechaInvalidaDataModel fechaDefuncionBusq;

    /**
     * El serial insertado para realizar la busqueda de los registros rcd
     * coincidentes
     */
    private String serialBusq;

    /**
     * El primer nombre del inscrito insertado para realizar la busqueda de los
     * registros rcd coincidentes por NAFS
     */
    private String primerNombreInscritoBusq;

    /**
     * El segundo nombre del inscrito insertado para realizar la busqueda de los
     * registros rcd coincidentes por NAFS
     */
    private String segundoNombreInscritoBusq;

    /**
     * El primer apellido del inscrito insertado para realizar la busqueda de
     * los registros rcd coincidentes por NAFS
     */
    private String primerApellidoInscritoBusq;

    /**
     * El segundo apellido del inscrito insertado para realizar la busqueda de
     * los registros rcd coincidentes por NAFS
     */
    private String segundoApellidoInscritoBusq;

    /**
     * El sexo del inscrito insertado para realizar la busqueda de los registros
     * rcd coincidentes por NAFS
     */
    private Sexo sexoInscritoBusq;
    // </editor-fold>  

    // <editor-fold desc="Datos Busqueda NAFS" defaultstate="collapsed">
    /**
     * Primer apellido del inscrito para validar por NAFS
     */
    private String nafsPrimerApellido;

    /**
     * Segundo apellido del inscrito para validar por NAFS
     */
    private String nafsSegundoApellido;

    /**
     * Primer nombre del inscrito para validar por NAFS
     */
    private String nafsPrimerNombre;

    /**
     * Segundo nombre del inscrito para validar por NAFS
     */
    private String nafsSegundoNombre;

    /**
     * Sexo del inscrito para validar por NAFS
     */
    private Sexo nafsSexo;
    // </editor-fold>    

    // <editor-fold desc="Datos del Registro A Editar" defaultstate="collapsed">
    /**
     * Serial del registro a editar (Seleccionado en Edicion de Seriales)
     */
    private String serialAEditar;

    /**
     * Fecha de Inscripcion del registro a editar (Seleccionado en Edicion de
     * Seriales)
     */
    private Date fechaInscripcionAEditar;

    /**
     * Clase de Documento del Inscrito del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private ClaseDoc claseDocumentoInscritoAEditar;

    /**
     * Numero de Documento del Inscrito del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private String numeroDocumentoInscritoAEditar;

    /**
     * Clase de Documento del denunciante del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private ClaseDoc claseDocumentoDenuncianteAEditar;

    /**
     * Numero de Documento del Denunciante del registro a editar (Seleccionado
     * en Edicion de Seriales)
     */
    private String numeroDocumentoDenuncianteAEditar;

    /**
     * Clase de Documento del testigo1 del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private ClaseDoc claseDocumentoTestigo1AEditar;

    /**
     * Numero de Documento del testigo1 del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private String numeroDocumentoTestigo1AEditar;
    /**
     * Clase de Documento del testigo2 del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private ClaseDoc claseDocumentoTestigo2AEditar;

    /**
     * Numero de Documento del testigo2 del registro a editar (Seleccionado en
     * Edicion de Seriales)
     */
    private String numeroDocumentoTestigo2AEditar;
    // </editor-fold>    

    // <editor-fold desc="Datos del Registro Original Encontrado en BD" defaultstate="collapsed">
    /**
     * El primer nombre del inscrito encontrado originalmente en base de datos
     */
    private String primerNombreInscritoOriginal;

    /**
     * El segundo nombre del inscrito encontrado originalmente en base de datos
     */
    private String segundoNombreInscritoOriginal;

    /**
     * El primer apellido del inscrito encontrado originalmente en base de datos
     */
    private String primerApellidoInscritoOriginal;

    /**
     * El segundo apellido del inscrito encontrado originalmente en base de
     * datos
     */
    private String segundoApellidoInscritoOriginal;

    /**
     * El sexo del inscrito encontrado originalmente en base de datos
     */
    private Sexo sexoInscritoOriginal;

    /**
     * El primer nombre del denunciante encontrado originalmente en base de
     * datos
     */
    private String primerNombreDenuncianteOriginal;

    /**
     * El segundo nombre del denunciante encontrado originalmente en base de
     * datos
     */
    private String segundoNombreDenuncianteOriginal;

    /**
     * El primer apellido del denunciante encontrado originalmente en base de
     * datos
     */
    private String primerApellidoDenuncianteOriginal;

    /**
     * El segundo apellido del denunciante encontrado originalmente en base de
     * datos
     */
    private String segundoApellidoDenuncianteOriginal;

    /**
     * El primer nombre del testigo 1 encontrado originalmente en base de datos
     */
    private String primerNombreTestigo1Original;

    /**
     * El segundo nombre del testigo 1 encontrado originalmente en base de datos
     */
    private String segundoNombreTestigo1Original;

    /**
     * El primer apellido del testigo 1 encontrado originalmente en base de
     * datos
     */
    private String primerApellidoTestigo1Original;

    /**
     * El segundo apellido del testigo 1 encontrado originalmente en base de
     * datos
     */
    private String segundoApellidoTestigo1Original;

    /**
     * El primer nombre del testigo 2 encontrado originalmente en base de datos
     */
    private String primerNombreTestigo2Original;

    /**
     * El segundo nombre del testigo 2 encontrado originalmente en base de datos
     */
    private String segundoNombreTestigo2Original;

    /**
     * El primer apellido del testigo 2 encontrado originalmente en base de
     * datos
     */
    private String primerApellidoTestigo2Original;

    /**
     * El segundo apellido del testigo 2 encontrado originalmente en base de
     * datos
     */
    private String segundoApellidoTestigo2Original;
    // </editor-fold>    

    // <editor-fold desc="Inyectar Beans" defaultstate="collapsed">
    /**
     * Bean que maneja la especificacion de la oficina de registro
     */
    @ManagedProperty(value = "#{especificarOficinaBean}")
    private EspecificarOficinaBean especificarOficinaBean;

    /**
     * Bean que maneja las observaciones del registro
     */
    @ManagedProperty(value = "#{observacionesBean}")
    private ObservacionesBean observacionesBean;

    /**
     * Bean que maneja las notas del registro
     */
    @ManagedProperty(value = "#{notasBean}")
    private NotasBean notasBean;

    /**
     * Bean que maneja logina de negocio para el inscrito
     */
    @ManagedProperty(value = "#{inscritoBean}")
    private InscritoBean inscritoBean;

    /**
     * Bean que maneja logina de negocio para el denunciante
     */
    @ManagedProperty(value = "#{denuncianteBean}")
    private DenuncianteBean denuncianteBean;

    /**
     * Bean que maneja logina de negocio para el testigo 1
     */
    @ManagedProperty(value = "#{testigo1Bean}")
    private Testigo1Bean testigo1Bean;

    /**
     * Bean que maneja logina de negocio para el testigo 2
     */
    @ManagedProperty(value = "#{testigo2Bean}")
    private Testigo2Bean testigo2Bean;

    /**
     * Bean que maneja logina del registro
     */
    @ManagedProperty(value = "#{persistirBean}")
    private PersistirBean persistirBean;

    /**
     * Bean que maneja logina del registro
     */
    @ManagedProperty(value = "#{setearCamposBean}")
    private SetearCamposBean setearCamposBean;

    /**
     * Bean que maneja la logica de las busquedas
     */
    @ManagedProperty(value = "#{busquedaBean}")
    private BusquedaBean busquedaBean;

    /**
     * Bean que maneja la logica de las busquedas
     */
    @ManagedProperty(value = "#{cargarDatosBean}")
    private CargarDatosBean cargarDatosBean;

    /**
     * Bean que maneja la logica de las busquedas
     */
    @ManagedProperty(value = "#{validarBean}")
    private ValidarBean validarBean;

    /**
     * Bean para manejar lo necesario para integración de edición de seriales
     */
    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;

    /**
     * Bean encargado de auto-generar el serial interno para los registros de
     * tomo y folio
     */
    @ManagedProperty(value = "#{serialInternoBean}")
    private SerialInternoBean serialInternoBean;
    // </editor-fold>

    // <editor-fold desc="Declarar Properties" defaultstate="collapsed">
    //Implicados
    private final String IMPLICADO_EL_INSCRITO = PropertyGetter.getConfigProperty("IMPLICADO_EL_INSCRITO");
    private final String IMPLICADO_EL_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE");
    private final String IMPLICADO_EL_TESTIGO = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO");
    private final String IMPLICADO_EL_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO2");
    //Estados del Registro
    private final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    private final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");
    private final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    private final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    // Constante para el estado del registro VALIDO, ESTADO_VALIDO = VALIDO
    private final String VALIDO = PropertyGetter.getConfigProperty("ESTADO_VALIDO");
    // Constante para el estado del registro ANOMALO VALIDO, ESTADO_ANOMALO_VALIDO = ANOMALO VALIDO
    private final String ANOMALO_VALIDO = PropertyGetter.getConfigProperty("ESTADO_ANOMALO_VALIDO");
    //Tipos de Evento
    private final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    private final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");
    //Tipos de Documento
    private final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    private final String TIPO_DOCUMENTO_TARJETA_IDENTIDAD = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");
    private final String TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");
    private final String TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    private final String TIPO_DOCUMENTO_REGISTRO_CIVIL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL");
    private final String TIPO_DOCUMENTO_TOMO_FOLIO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TOMO_FOLIO");
    //Estados Sexo
    private final String SEXO_FEMENINO = PropertyGetter.getConfigProperty("SEXO_FEMENINO");
    private final String SEXO_MASCULINO = PropertyGetter.getConfigProperty("SEXO_MASCULINO");
    private final String SEXO_VACIO = PropertyGetter.getConfigProperty("SEXO_VACIO");
    //Tipo Registro
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    //Tipos Documento Antecedente
    private final String TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL");
    private final String TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL");
    private final String TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL");
    private final String TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION");
    // Adicion por HU-69, Nitolo Inicia
    private final String TIPO_DOCUMENTO_ANTECEDENTE_CERTIFICADO_MEDICO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_CERTIFICADO_MEDICO");
    // Adicion por HU-69, Nitolo Finaliza
    //Tipos Declarante
    private final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");
    private final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
    //Codigos Notas    
    private final String NOTA_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    /** Valor de estado otorgado para un RCD. */
    private static final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");
    // </editor-fold>

    // <editor-fold desc="Inicializar Variables" defaultstate="collapsed">
    // <editor-fold desc="Init" defaultstate="collapsed">
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {

        //Habilitar el reset de los valores
        resetearValores = true;

        //Mostrar el panel para elegir la opcion de postGrabacion
        renderedOpcionPostGrabacion = true;

        //Inicializar la representacion de la entidar RCD
        rcd = new Rcd();

        //Inicializar la fecha actual
        fechaActual = Calendar.getInstance().getTime();

        //Inicializar las clases de documento
        claseDocumentoInscrito = new TipoDocRCx();
        claseDocumentoDenunciante = new TipoDocRCx();
        claseDocumentoTestigo1 = new TipoDocRCx();
        claseDocumentoTestigo2 = new TipoDocRCx();

        //Inicializar el tipo de documento antecedente
        tipoDocumentoAntecedente = new TipoAntecedenteRCx();

        //Inicializar la descripcion del declarante
        descripcionDeclarante = null;

        //Inicializar la descripcion del documento presentado
        descripcionDocumentoPresentado = null;

        //Inicializar las listas de notas
        notasBean.setNotasConInfoAdicionalRCDList(
                new ArrayList<NotaConInfoAdicional>());

        notasBean.setNotasConInfoAdicionalRCDSeleccionadasList(
                new ArrayList<NotaConInfoAdicional>());

        //Inicializar Oficina
        especificarOficinaBean.setOficinaDeRegistro(new Oficina());

        //Inicializar Variables NAFS
        nafsPrimerApellido = null;
        nafsPrimerNombre = null;
        nafsSegundoApellido = null;
        nafsSegundoNombre = null;
        nafsSexo = null;

        //Inicializar Variables de Busqueda
        fechaInscripcionBusq = null;
        fechaDefuncionBusq = null;
        serialBusq = null;
        primerNombreInscritoBusq = null;
        segundoNombreInscritoBusq = null;
        primerApellidoInscritoBusq = null;
        segundoApellidoInscritoBusq = null;
        sexoInscritoBusq = null;

        //Inicializar el tipo de declarante juridico
        tipoDeclaranteJuridico = new TipoDeclaranteJuridicoRCx();

        //Inicializa la lista de registros coincidentes encontrados en RCD
        registrosRCDCoincidentes = new ArrayList<Rcd>();

        //Inicializa la lista de registros coincidentes encontrados en SircRCD
        registrosSircRCDCoincidentes = new ArrayList<SircRCD>();

        //Inicializar el tipo de denunciante como NATURAL
        tipoDenunciate = TIPO_DECLARANTE_NATURAL;

        //Inicializa la opcion de postGrabacion
        opcionPostGrabacion = 1;

        //Inicializar banderas
        inicializarBanderas();

        //Verificar si esta en Expedicion o Reemplazo
        HttpServletRequest origRequest
                = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        String url = origRequest.getRequestURL().toString();
        if (url.contains(nombreArchivoVistaReemplazo)) {
            estaEnReemplazo = true;
            estaEnExpedicion = false;
        }
        if (url.contains(nombreArchivoVistaExpedicion)) {
            estaEnReemplazo = false;
            estaEnExpedicion = true;
        }

        //Inicializar banderas segun expedicion o reemplazo
        inicializarBanderasSegunExpedicionOReemplazo();

        //Inicializar las listas de los selectOneMenu
        inicializarListasSelectores();

        verificacionFirmasSeleccionadasList = new ArrayList<String>();
        registrosCoincidentes = new ArrayList<RegistroCoincidente>();
        registrosCoincidentesBusq = new ArrayList<RegistroCoincidente>();
        registroCoincidenteSeleccionado = null;

        //Inicializar la lista de observaciones
        inicializarListaObservaciones();

        //Inicializar Fechas Invalidas DataModel
        fechaInscripcion = new FechaInvalidaDataModel();
        fechaDefuncion = new FechaInvalidaDataModel();
        fechaSentencia = new FechaInvalidaDataModel();

        //Inicializa la edicion de seriales
        inicializarEdicionSeriales();
    }
    // </editor-fold>   

    // <editor-fold desc="Inicializar Banderas Expedicion - Reemplazo" defaultstate="collapsed">
    /**
     * Inicializa las banderas que indican si actualmente se esta en expedicion
     * o en reemplazo
     */
    public void inicializarBanderasSegunExpedicionOReemplazo() {
        if (estaEnReemplazo) {
            renderedBuscarFechaInsSerial = true;
            renderedBuscarRegistrosCoincidentes = false;
        }
        if (estaEnExpedicion) {
            renderedBuscarFechaInsSerial = false;
            renderedBuscarRegistrosCoincidentes = true;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Inicializar Banderas" defaultstate="collapsed">
    /**
     * Inicializa todas las banderas (booleanos) utilizados
     */
    public void inicializarBanderas() {
        numDocumentoInscritoRequerido = true;
        numDocumentoInscritoRendered = true;
        numDocumentoDenuncianteRequerido = true;
        numDocumentoDenuncianteRendered = true;
        numDocumentoTestigo1Requerido = true;
        numDocumentoTestigo1Rendered = true;
        numDocumentoTestigo2Requerido = true;
        numDocumentoTestigo2Rendered = true;
        personaNaturalRendered = true;
        disabledBuscarBtContinuar = true;
    }
    // </editor-fold>

    // <editor-fold desc="Inicializar Listas Selectores" defaultstate="collapsed">
    /**
     * Inicializa las listas de los selectOneMenu utilizados en la interfaz
     */
    public void inicializarListasSelectores() {
        claseDocumentoEIList = busquedaBean.buscarTiposDocumentoPorImplicado(IMPLICADO_EL_INSCRITO);
        claseDocumentoEDList = busquedaBean.buscarTiposDocumentoPorImplicado(IMPLICADO_EL_DENUNCIANTE);
        claseDocumentoT1List = busquedaBean.buscarTiposDocumentoPorImplicado(IMPLICADO_EL_TESTIGO);
        claseDocumentoT2List = busquedaBean.buscarTiposDocumentoPorImplicado(IMPLICADO_EL_TESTIGO2);
        if (estaEnExpedicion) {
            tipoDocumentoAntecedenteList = busquedaBean.buscarTiposDocumentoAntecedente(TIPO_REGISTRO_DEFUNCION, TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        }
        if (estaEnReemplazo) {
            tipoDocumentoAntecedenteList = busquedaBean.buscarTiposDocumentoAntecedente(TIPO_REGISTRO_DEFUNCION, TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        }
        tipoDeclaranteJuridicoList = busquedaBean.buscarTodosLosTiposDeclaranteJuridico();
        paisList = busquedaBean.buscarTodosLosPaises();
        sexoList = busquedaBean.buscarTodosLosTipoSexo();
    }
    // </editor-fold>

    // <editor-fold desc="Alimentar Observaciones Bean" defaultstate="collapsed">
    /**
     * Inicializa la lista de observaciones disponibles para el registro RCD
     */
    public void inicializarListaObservaciones() {
        List<Integer> observacionesCod = new ArrayList<Integer>();
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_SIN_ANOMALIA()));
        observacionesCod.add(Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()));
        observacionesBean.setObservacionesList(observacionesBean.obtenerObservaciones(observacionesCod));
        observacionesBean.setObservacionesRCDList(new ArrayList<ObservacionesRCD>());
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Edicion Seriales" defaultstate="collapsed">
    // <editor-fold desc="Inicializar Edicion Seriales" defaultstate="collapsed">
    /**
     * Recupera el registro RCD seleccionado en "Edicion de Seriales" para
     * cargar los datos en el formulario
     */
    public void inicializarEdicionSeriales() {
        if (edicionSerialesSessionBean.getRcxSeleccionado() != null
                && edicionSerialesSessionBean.getRcxSeleccionado().getRcd() != null) {
            Rcd rcdAEditar = edicionSerialesSessionBean.getRcxSeleccionado().getRcd();
            if (rcdAEditar != null) {

                //Obtener serial del registro a editar
                serialAEditar = rcdAEditar.getSerial();
                //Obtener la fecha de inscripcion del documento a editar
                fechaInscripcionAEditar = rcdAEditar.getFechaInscripcion();
                //Obtener la clase de documento del inscrito del registro a editar
                claseDocumentoInscritoAEditar = rcdAEditar.getClaseDocIdentidadFallecido();
                //Obtener el numero de documento del inscrito del registro a editar
                numeroDocumentoInscritoAEditar = rcdAEditar.getNumDocIdentidadFallecido();
                //Obtener la clase de documento del denunciante del registro a editar
                claseDocumentoDenuncianteAEditar = rcdAEditar.getClaseDocIdentidadDenunciante();
                //Obtener el numero de documento del denunciante del registro a editar
                numeroDocumentoDenuncianteAEditar = rcdAEditar.getNumDocIdentidadDenunciante();
                //Obtener la clase de documento del testigo1 del registro a editar
                claseDocumentoTestigo1AEditar = rcdAEditar.getClaseDocIdentidadTestigo1();
                //Obtener el numero de documento del testigo1 del registro a editar
                numeroDocumentoTestigo1AEditar = rcdAEditar.getNumDocIdentidadTestigo1();
                //Obtener la clase de documento del testigo2 del registro a editar
                claseDocumentoTestigo2AEditar = rcdAEditar.getClaseDocIdentidadTestigo2();
                //Obtener el numero de documento del testigo2 del registro a editar
                numeroDocumentoTestigo2AEditar = rcdAEditar.getNumDocIdentidadTestigo2();

                verificarOrigenRegistroPost(rcdAEditar.getOrigenRegistroPost());

                //Cargar los datos en la interfaz
                cargarDatosParaEditar(rcdAEditar);

                //Cargar las observaciones del registro a editar 
                List<ObservacionesRCD> observacionesEncontradas = edicionSerialesSessionBean.getObservacionesRCD();
                observacionesBean.setObservacionesRCDList(observacionesEncontradas);

                //Cargar las notas del registro a editar
                List<NotaConInfoAdicional> notasAgregadasRCD = edicionSerialesSessionBean.getNotasRCD();
                cargarNotas(notasAgregadasRCD);

                //Cargar las firmas seleccionadas
                cargarFirmas();
                rcd = edicionSerialesSessionBean.getRcxSeleccionado().getRcd();;

                if (edicionSerialesSessionBean.isEstaEnEdicion()) {
                    if (!edicionSerialesSessionBean.isReemplazarOtroRegistro()) {
                        //Saltarse la busqueda del registro a reemplazar. 
                        //Ir directamante a los datos del registro que reemplazo                        
                        renderedBuscarFechaInsSerial = false;
                        renderedBuscarRegistrosCoincidentes = true;
                    }
                }
            }
        } else {
            disabledOpcionPostGrabacion = false;
            edicionSerialesSessionBean.setEstaEnEdicion(false);
            edicionSerialesSessionBean.setReemplazarOtroRegistro(false);
        }
        edicionSerialesSessionBean.setRcxSeleccionado(null);
    }
    // </editor-fold>

    // <editor-fold desc="Verificar Origen Registro Post" defaultstate="collapsed">
    /**
     * Verifica el origen del registro a editar, selecciona la opcion de
     * postgrabacion adecuada y la inhabilita para que no pueda ser modificada
     *
     * @param origenRegistroPost Codigo del origen del registro
     */
    public void verificarOrigenRegistroPost(String origenRegistroPost) {
        if (origenRegistroPost != null) {
            if (origenRegistroPost.equals(PropertyGetter.getConfigProperty("ORIGEN_TOMO_Y_FOLIO"))) {
                opcionPostGrabacion = 2;
            } else {
                opcionPostGrabacion = 1;
            }
        } else {
            opcionPostGrabacion = 1;
        }
        disabledOpcionPostGrabacion = true;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Para Editar" defaultstate="collapsed">
    /**
     * Carga los datos del registro a editar en el formulario del registro RCD
     *
     * @param rcdAEditar el registro RCD a cargar y editar
     */
    public void cargarDatosParaEditar(Rcd rcdAEditar) {
        try {
            //Reutlizar el metodo que se usa para cargar los datos 
            //encontrados en la busqueda del registro a reemplazar
            cargarDatosRegistroSRCW(rcdAEditar);

            //Cargar datos extras necesarios para la edicion
            cargarDatosExtraParaEditar(rcdAEditar);

            resetearValores = false;

            lanzarMensajesCargueDatos();

        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "Error al cargar los datos del registro seleccionado");
        }
    }
        // </editor-fold>

    // <editor-fold desc="Cargar Datos Extra Para Editar" defaultstate="collapsed">
    /**
     * Carga datos extra que son solo necesario en la edicion de seriales
     *
     * @param rcdAEditar el registr RCD a cargar y editar
     */
    public void cargarDatosExtraParaEditar(Rcd rcdAEditar) {
        //Cargar el id
        rcd.setIdRCD(rcdAEditar.getIdRCD());
        //Cargar el serial
        rcd.setSerial(rcdAEditar.getSerial());
        //Cargar la Fecha de Inscripcion
        fechaInscripcion = cargarDatosBean.cargarFechaInscripcion(rcdAEditar);
        //Cargar la clase de documento del inscrito
        claseDocumentoInscrito = cargarDatosBean.cargaClaseDocumentoInscrito(rcdAEditar, claseDocumentoEIList);
        //Cargar Numero de documento del inscrito
        listenerSomClaseDocInscrito();
        cargarDatosNumeroDocumentoInscrito(rcdAEditar);
        cargarOficinaEnDataTable(rcdAEditar.getCodOficinaRCD());
        //Cargar datos basicos del inscrito
        cargarDatosBean.cargarDatosBasicosInscrito(rcd, rcdAEditar, claseDocumentoInscrito);
        //Cargar Datos Testigo 1
        claseDocumentoTestigo1 = cargarDatosBean.cargarClaseDocumentoTestigo1(rcdAEditar, claseDocumentoT1List);
        listenerSomClaseDocTestigo1();
        cargarDatosBean.cargarDatosBasicosTestigo1(rcd, rcdAEditar, claseDocumentoTestigo1);
        //Cargar Datos Testigo 2
        claseDocumentoTestigo2 = cargarDatosBean.cargarClaseDocumentoTestigo2(rcdAEditar, claseDocumentoT2List);
        listenerSomClaseDocTestigo2();
        cargarDatosBean.cargarDatosBasicosTestigo2(rcd, rcdAEditar, claseDocumentoTestigo2);
        //Cargar Tipo Documento Antecedente
        tipoDocumentoAntecedente = cargarDatosBean.cargarTipoDocumentoAntecedente(rcdAEditar, tipoDocumentoAntecedenteList);
        listenerSomTipoDocumentoAntecedente();
        //Cargar campos NAFS
        nafsPrimerApellido = rcd.getApellido1Fallecido();
        nafsSegundoApellido = rcd.getApellido2Fallecido();
        nafsPrimerNombre = rcd.getNombre1Fallecido();
        nafsSegundoNombre = rcd.getNombre2Fallecido();
        nafsSexo = rcd.getSexo();
    }
    // </editor-fold>  

    // <editor-fold desc="Cargar Datos Numero Documento Incrito" defaultstate="collapsed">
    /**
     * Carga los datos cuando el tipo de documento del inscrito es "RCN de tomo
     * y folio"
     *
     * @param rcdAEditar EL registro a editar
     */
    public void cargarDatosNumeroDocumentoInscrito(Rcd rcdAEditar) {
        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento es "RCN de tomo y folio"
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_TOMO_FOLIO)) {
                String numeroDocInscrito = rcdAEditar.getNumDocIdentidadFallecido();
                if (numeroDocInscrito != null) {
                    String[] numDocTomoYFolio = numeroDocInscrito.split(",");
                    if (numDocTomoYFolio.length == 3) {
                        String tomoSplit = numDocTomoYFolio[0];
                        String folioSplit = numDocTomoYFolio[1];
                        String oficinaTipoRegSplit = numDocTomoYFolio[2];
                        if (tomoSplit != null) {
                            numDocInscritoNumTomo = tomoSplit.substring(2, tomoSplit.length());
                        }
                        if (folioSplit != null) {
                            numDocInscritoNumFolio = folioSplit.substring(2, folioSplit.length());
                        }
                        if (oficinaTipoRegSplit != null) {
                            numDocInscritoCodOficina = oficinaTipoRegSplit.substring(0, 3);
                            numDocInscritoTipoRegistro = oficinaTipoRegSplit.substring(3, oficinaTipoRegSplit.length());
                        }
                    }
                }
            }
        }
    }
    // </editor-fold>  

    // <editor-fold desc="Cargar Notas" defaultstate="collapsed">
    /**
     * Carga las notas del registro a editar en la interfaz
     *
     * @param rcdAEditar El registro a editar (elegido en edicion de seriales)
     */
    private void cargarNotas(List<NotaConInfoAdicional> notasAgregadasRCD) {
        for (NotaConInfoAdicional notaAgregada : notasAgregadasRCD) {
            //Si la nota agregada es NOTA_OTRO_COMENTARIO y aun falta por cargar
            //la descripcion del declarante o la descripcion del documento presentado...
            if (notaAgregada.getCodigo().equals(Integer.parseInt(NOTA_OTRO_COMENTARIO))
                    && (descripcionDeclarante == null || descripcionDocumentoPresentado == null)) {
                //Verificar si la descripcion de la nota contiene la descripcion de un tipo de declarante juridico
                boolean agregoDescDeclarante = false;
                for (TipoDeclaranteJuridicoRCx tipoDeclaranteJuridicoRCx : tipoDeclaranteJuridicoList) {
                    String descripcionTipoDeclaranteJuridico = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getDescripcion();
                    if (notaAgregada.getDescripcionAdicional().contains(descripcionTipoDeclaranteJuridico + " - ")) {
                        String descAdicional = notaAgregada.getDescripcionAdicional();
                        descAdicional = descAdicional.replaceAll(descripcionTipoDeclaranteJuridico + " - ", "");
                        //Cargar la descripcion del declarante en la interfaz
                        if (descripcionDeclarante == null) {
                            descripcionDeclarante = descAdicional;
                        }
                        agregoDescDeclarante = true;
                        break;
                    }
                }
                if (agregoDescDeclarante) {
                    continue;
                }
                //Verificar si la descripcion de la nota contiene el codigo de un tipo de documento antecedente
                boolean agregoDescDocPresentado = false;
                for (TipoAntecedenteRCx tipoAntecedenteRCx : tipoDocumentoAntecedenteList) {
                    String codigoTipoDocumentoAntecedente = tipoAntecedenteRCx.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();
                    if (notaAgregada.getDescripcionAdicional().contains(codigoTipoDocumentoAntecedente + " - ")) {
                        String descAdicional = notaAgregada.getDescripcionAdicional();
                        descAdicional = descAdicional.replaceAll(codigoTipoDocumentoAntecedente + " - ", "");
                        //Cargar la descripcion del declarante en la interfaz
                        if (descripcionDocumentoPresentado == null) {
                            descripcionDocumentoPresentado = descAdicional;
                        }
                        agregoDescDocPresentado = true;
                        break;
                    }
                }
                if (agregoDescDocPresentado) {
                    continue;
                }
            }

            //Si la nota NOTA_OTRO_COMENTARIO no pertenecia ni a la descripcion del declarante
            //ni a la descripcion del documento presentado, entonces agregarla a la lista
            //de notas seleccionadas por el usuario (datatable pestaña notas)
            notasBean.getNotasConInfoAdicionalRCDSeleccionadasList().add(notaAgregada);
        }

        //Cargar informacion en la datatable de notas
        for (NotaConInfoAdicional notaConInfoAdic : notasBean.getNotasConInfoAdicionalRCDList()) {
            for (NotaConInfoAdicional notaConInfoAdicSeleccionada : notasBean.getNotasConInfoAdicionalRCDSeleccionadasList()) {
                if (notaConInfoAdic.getCodigo().equals(notaConInfoAdicSeleccionada.getCodigo())) {
                    notaConInfoAdic.setDescripcionAdicional(notaConInfoAdicSeleccionada.getDescripcionAdicional());
                    notaConInfoAdic.setFechaInscripcion(notaConInfoAdicSeleccionada.getFechaInscripcion());
                    notaConInfoAdic.setTieneFirma(notaConInfoAdicSeleccionada.isTieneFirma());
                    break;
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Firmas" defaultstate="collapsed">
    /**
     * Carga las firmas seleccionadas en la interfaz
     */
    private void cargarFirmas() {
        for (ObservacionesRCD observacionRCD : observacionesBean.getObservacionesRCDList()) {
            boolean faltaFirmaDeclarante = observacionRCD.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()));
            boolean faltaFirmaFuncionarioAutoriza = observacionRCD.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()));
            boolean faltaFirmaTestigo1 = observacionRCD.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1()));
            boolean faltaFirmaTestigo2 = observacionRCD.getCodObservacion().getCodObservacion().equals(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2()));
            if (faltaFirmaDeclarante) {
                verificacionFirmasSeleccionadasList.add("FD");
            }
            if (faltaFirmaFuncionarioAutoriza) {
                verificacionFirmasSeleccionadasList.add("FF");
            }
            if (faltaFirmaTestigo1) {
                verificacionFirmasSeleccionadasList.add("FT1");
            }
            if (faltaFirmaTestigo2) {
                verificacionFirmasSeleccionadasList.add("FT2");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensajes Cargue Datos" defaultstate="collapsed">
    /**
     * Lanza mensajes en pantalla en el caso de que los datos se carguen de
     * forma exitosa
     */
    public void lanzarMensajesCargueDatos() {
        String origen = "";
        if (estaEnExpedicion) {
            origen = "PostGrabacion Expedicion";
        }
        if (estaEnReemplazo) {
            origen = "PostGrabacion Reemplazo";
        }
        String mensaje = "Datos cargados exitosamente para editar en " + origen;
        lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", mensaje);
    }
    // </editor-fold>

    // <editor-fold desc="Redirigir A Edicion Seriales" defaultstate="collapsed">
    /**
     * Realiza un redireccionamiento a la interfaz de "Edicion de Seriales"
     */
    public void redirigirAEdicionDeSeriales() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        try {
            ec.redirect("/srcw/edicionRegistroCivil.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(PostGrabacionRCDBean.class.getName()).log(Level.SEVERE, null, ex);
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                    "No fue posible volver a la Edicion de Seriales");
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Accordion Panel" defaultstate="collapsed">
    public void onTabChange(TabChangeEvent event) {
        TabView tabView = (TabView) event.getComponent();
        pestanaActual = tabView.getChildren().indexOf(event.getTab());
        FacesContext.getCurrentInstance().renderResponse();
    }
    // </editor-fold>

    // <editor-fold desc="Listener Opcion PostGrabacion" defaultstate="collapsed">
    /**
     * Metodo que se lanza cuando se elige una opcion de postgrabacion y
     * posteriormente se da click en el boton "Aceptar"
     */
    public void listenerSorOpcionPostGrabacionSerial() {
        renderedOpcionPostGrabacion = false;
    }

    /**
     * Metodo que se lanza cuando se oprime el boton "Cancelar"
     */
    public void listenerBtCancelar() {
        try {
            init();
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
        } catch (IOException ex) {
            Logger.getLogger(PostGrabacionRCDBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Inscrito" defaultstate="collapsed">
    // <editor-fold desc="Listener Clase Documento" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somClaseDocInscrito"
     */
    public void listenerSomClaseDocInscrito() {
        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es diferente 
            //de TIPO_DOCUMENTO_SIN_INFORMACION(Sin información), 
            //el numero de documento del inscrito se marca como NO Requerido
            numDocumentoInscritoRequerido = !claseDocInscritoElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION);
            //Si la clase de documento elegida es diferente 
            //de TIPO_DOCUMENTO_TOMO_FOLIO(RCN de Tomo y Folio), 
            //el numero de documento del inscrito se marca como NO Visible
            numDocumentoInscritoRendered = !claseDocInscritoElegido.equals(TIPO_DOCUMENTO_TOMO_FOLIO);
            //Si la clase de documento es TIPO_DOCUMENTO_SIN_INFORMACION
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                //Limpiar el numero de documento el inscrito
                rcd.setNumDocIdentidadFallecido(null);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listeners Sexo" defaultstate="collapsed">
    public void listenerRCDSexo() {
        //Validar si la casilla sexo del inscrito esta vacia
        inscritoBean.validarSexoVacioInscrito(rcd.getSexo());
    }

    public void listenerNafsSexo() {
        //Validar si la casilla sexo del inscrito esta vacia
        inscritoBean.validarSexoVacioInscrito(nafsSexo);
    }

    public void listenerSexoInscritoBusq() {
        //Validar si la casilla sexo del inscrito esta vacia
        inscritoBean.validarSexoVacioInscrito(sexoInscritoBusq);
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Denunciante" defaultstate="collapsed">
    // <editor-fold desc="Listener Tipo Denunciante" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somTipoDenunciante"
     */
    public void listenerSomTipoDenunciante() {
        //Si se eligió un tipo de denunciante
        if (tipoDenunciate != null) {
            //Si el tipo de denunciante elegido es Natural
            if (tipoDenunciate.equals(TIPO_DECLARANTE_NATURAL)) {
                personaNaturalRendered = true;
            }
            //Si el tipo de denunciante elegido es Juridico
            if (tipoDenunciate.equals(TIPO_DECLARANTE_JURIDICO)) {
                personaNaturalRendered = false;
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listener Clase Documento" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somClaseDocDenunciante"
     */
    public void listenerSomClaseDocDenunciante() {
        //Si se eligió una clase de documento
        if (claseDocumentoDenunciante != null) {
            String claseDocDenuncianteElegido = claseDocumentoDenunciante.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es diferente 
            //de TIPO_DOCUMENTO_SIN_INFORMACION(Sin información), 
            //el numero de documento del inscrito se marca como NO Requerido
            numDocumentoDenuncianteRequerido = !claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Required Datos Basicos Denunciante" defaultstate="collapsed">
    /**
     * Evalua el tipo de denunciante elegido
     *
     * @return TRUE si es "PERSONA NATURAL"
     */
    public boolean getRequiredDatosBasicosDenunciante() {
        return tipoDenunciate.equals(TIPO_DECLARANTE_NATURAL);
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Testigo 1" defaultstate="collapsed">
    // <editor-fold desc="Listener Clase Documento" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somClaseDocTestigo1"
     */
    public void listenerSomClaseDocTestigo1() {
        //Si se eligió una clase de documento
        if (claseDocumentoTestigo1 != null) {
            String claseDocDenuncianteElegido = claseDocumentoTestigo1.getTipoDoc().getClaseDoc();
            boolean seEligioSinInformacion = claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION);
            boolean seEligioClaseDocSinTestigo = claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_SIN_TESTIGO);
            //Si la clase de documento elegida es diferente 
            //de TIPO_DOCUMENTO_SIN_INFORMACION(Sin información)
            //o es diferente a TIPO_DOCUMENTO_SIN_TESTIGO, el numero de documento del
            //testigo se marca como NO Requerido
            numDocumentoTestigo1Requerido = !seEligioSinInformacion && !seEligioClaseDocSinTestigo;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Required Datos Basicos Testigo 1" defaultstate="collapsed">
    /**
     * Evalua la clase de documento del testigo 1
     *
     * @return TRUE si no se eligio "SIN TESTIGO"
     */
    public boolean getRequiredDatosBasicosTestigo1() {
        if (claseDocumentoTestigo1 != null) {
            String claseDocTestigo1Elegido = claseDocumentoTestigo1.getTipoDoc().getClaseDoc();
            boolean seEligioClaseDocSinTestigo = claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_SIN_TESTIGO);
            //Si se eligio "Sin testigo" 
            if (seEligioClaseDocSinTestigo) {
                //No colocar obligatorio los datos basicos
                return false;
            }
        }
        //Colocar obligatorio los datos basicos
        return true;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Testigo 2" defaultstate="collapsed">
    // <editor-fold desc="Listener Clase Documento" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somClaseDocTestigo2"
     */
    public void listenerSomClaseDocTestigo2() {
        //Si se eligió una clase de documento
        if (claseDocumentoTestigo2 != null) {
            String claseDocDenuncianteElegido = claseDocumentoTestigo2.getTipoDoc().getClaseDoc();
            boolean seEligioSinInformacion = claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION);
            boolean seEligioClaseDocSinTestigo = claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_SIN_TESTIGO);
            //Si la clase de documento elegida es diferente 
            //de TIPO_DOCUMENTO_SIN_INFORMACION(Sin información)
            //o es diferente a TIPO_DOCUMENTO_SIN_TESTIGO (Sin Testigo),
            //el numero de documento del
            //testigo se marca como NO Requerido
            numDocumentoTestigo2Requerido = !seEligioSinInformacion && !seEligioClaseDocSinTestigo;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Required Datos Basicos Testigo 2" defaultstate="collapsed">
    /**
     * Evalua la clase de documento del testigo 2
     *
     * @return TRUE si no se eligio "SIN TESTIGO"
     */
    public boolean getRequiredDatosBasicosTestigo2() {
        if (claseDocumentoTestigo2 != null) {
            String claseDocTestigo2Elegido = claseDocumentoTestigo2.getTipoDoc().getClaseDoc();
            boolean seEligioClaseDocSinTestigo = claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_SIN_TESTIGO);
            //Si se eligio "Sin testigo" 
            if (seEligioClaseDocSinTestigo) {
                //No colocar obligatorio los datos basicos
                return false;
            }
        }
        //Colocar obligatorio los datos basicos
        return true;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Oficina" defaultstate="collapsed">
    /**
     * Verifica la oficina seleccionada
     *
     * @return TRUE si ya se eligio alguna oficina
     */
    public boolean oficinaYaSeleccionada() {
        Oficina oficina = especificarOficinaBean.getOficinaDeRegistro();
        return oficina != null;
    }

    /**
     * Carga la oficina en la datatable, filtrando los registros para que
     * apareca solamente dicha oficina ya seleccionada
     *
     * @param oficinaACargar La oficina a cargar en la datatable
     */
    private void cargarOficinaEnDataTable(Oficina oficinaACargar) {
        if (oficinaACargar != null) {
            List<Oficina> oficinasFiltradas = new ArrayList<Oficina>();
            oficinasFiltradas.add(oficinaACargar);
            especificarOficinaBean.setOficinasFiltradas(oficinasFiltradas);
            especificarOficinaBean.setOficinaDeRegistro(oficinaACargar);
        }

    }
    // </editor-fold>

    // <editor-fold desc="Defuncion" defaultstate="collapsed">
    // <editor-fold desc="Listener Tipo Documento Antecedente" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somTipoDocumentoAntecedente"
     */
    public void listenerSomTipoDocumentoAntecedente() {
        //Si se selecciono el tipo de documento antecedente
        if (tipoDocumentoAntecedente != null) {
            //Obtener el codigo del tipo de documento antecedente seleccionado
            String codTipoDocAntecedente = tipoDocumentoAntecedente.getTipoDocumentoAntecedente().getCodTipoDocAntecedente();

            if (codTipoDocAntecedente != null && !codTipoDocAntecedente.isEmpty()) {
                //Si selecciono tipo de documento antecedente como "sin informacion"
                //ocultar la caja de texto para la descripcion del documento presentado
                boolean seEligioTipoDocAntecedenteSI = codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION);
                descripcionDocumentoPresentadoRendered = !seEligioTipoDocAntecedenteSI;

                //Si selecciono tipo de documento antecedente como "Autorizacion Judicial"
                //mostrar la infromacion respectiva
                boolean seEligioTipoDocAntecedenteAU = codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL);
                informacionAutorizacionJudicialRendered = seEligioTipoDocAntecedenteAU;

                //Si selecciono tipo de documento antecedente como "Orden Judicial"
                //o como "Sentencia Judicial" mostrar la infromacion respectiva
                boolean seEligioTipoDocAntecedenteOJ = codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL);
                boolean seEligioTipoDocAntecedenteSJ = codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL);
                informacionOrdenJudicialRendered = seEligioTipoDocAntecedenteOJ || seEligioTipoDocAntecedenteSJ;
                
                // Adicion por HU-69, Nitolo Inicia
                // Si se selecciona tipo de documento antecedente "CERTIFICADO MEDICO DE DEFUNCION"
                // mostrar los campos  Nombre del medico y Cargo funcionario (medico) en la pestania defuncion
                boolean seEligioTipoDocAntecedenteCMD = codTipoDocAntecedente.equals(TIPO_DOCUMENTO_ANTECEDENTE_CERTIFICADO_MEDICO);
                informacionNombreCargoFuncionarioMedicoRendered = seEligioTipoDocAntecedenteCMD;
                // Adicion por HU-69, Nitolo Finaliza

                //Inicializar la lista de notas segun tipo de 
                //documento antecedente seleccionado
                if (estaEnExpedicion) {
                    notasBean.inicializarNotasRCD(TIPO_REGISTRO_DEFUNCION, TIPO_EVENTO_POSTGRABACION_INSCRIPCION, codTipoDocAntecedente);
                }
                if (estaEnReemplazo) {
                    notasBean.inicializarNotasRCD(TIPO_REGISTRO_DEFUNCION, TIPO_EVENTO_POSTGRABACION_REEMPLAZO, codTipoDocAntecedente);
                }
            }
        } else {
            //Limiar la lista de notas
            notasBean.limpiarNotasRCD();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listener Pais" defaultstate="collapsed">
    /**
     * Listener cuando cambia el valor para país
     *
     * @param e Evento de cambio de valor JSF
     */
    public void paisCelebracionValueChange(ValueChangeEvent e) {
        Object valorSeleccionado = e.getNewValue();
        if (valorSeleccionado != null) {
            rcd.setPaisDefuncion((Pais) valorSeleccionado);
            rcd.setDeptoDefuncion(null);
        }
        if (rcd.getPaisDefuncion() != null) {
            if (rcd.getPaisDefuncion().getTieneDpto()) {
                departamentosList = busquedaBean.buscarTodosLosDepartamentosColombia();
            } else {
                departamentosList = busquedaBean.buscarTodosLosDepartamentosExterior();
            }
            municipiosList = null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listener Departamento" defaultstate="collapsed">
    /**
     * Listener cuando cambia el valor para departamento
     *
     * @param e Evento de cambio de valor JSF
     */
    public void departamentoCelebracionValueChange(ValueChangeEvent e) {
        Object valorSeleccionado = e.getNewValue();
        if (valorSeleccionado != null) {
            rcd.setDeptoDefuncion((Depto) valorSeleccionado);
        }
        if (rcd.getDeptoDefuncion() != null) {
            municipiosList = busquedaBean.buscarMunicipiosPorPaisYDepartamento(
                    rcd.getPaisDefuncion(), rcd.getDeptoDefuncion());
        } else {
            municipiosList = null;
        }
    }
    // </editor-fold>
    // </editor-fold>    

    // <editor-fold desc="Notas" defaultstate="collapsed">
    // <editor-fold desc="RowSelect Listener" defaultstate="collapsed">
    public void rowSelectListenerSomNotas(SelectEvent event) {

    }
    // </editor-fold>

    // <editor-fold desc="RowUnselect Listener" defaultstate="collapsed">
    public void rowUnselectListenerSomNotas(UnselectEvent event) {

    }
    // </editor-fold>     
    // </editor-fold>

    // <editor-fold desc="Reemplazo" defaultstate="collapsed">
    // <editor-fold desc="RowSelect Listener Registro Coincidente Busqueda" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se selecciona uno de los registros de la
     * grilla de regitros RCD coincidentes
     *
     * @param evt
     */
    public void rowSelectListenerRegistroCoincidenteBusqueda(SelectEvent evt) {
        if (registroCoincidenteSeleccionado.getFuente().equals("SRCW")) {
            rcdSeleccionadoBusqueda = busquedaBean.buscarRcdPorId(registroCoincidenteSeleccionado.getIdRCD());

//Valida si rcd viene vacío para diferenciar si viene de Post grabación reemplazo o de Edición de seriales.
            if (rcd.getSerial() != null) {
//Asígna la información al dataModel para ser mostrado en la vista final de Edición de Seriales.
                fechaInscripcion = new FechaInvalidaDataModel();
                fechaInscripcion.setFechaDate(rcd.getFechaInscripcion());
                fechaInscripcion.setFechaString(rcd.getFechaInscripcion().toString());
            } else {
                cargarDatosRegistroSRCW(rcdSeleccionadoBusqueda);
            }
        }
        if (registroCoincidenteSeleccionado.getFuente().equals("SIRC")) {
            sircRcdSeleccionadoBusqueda = busquedaBean.buscarSircRcdPorSerial(registroCoincidenteSeleccionado.getSerial());
            cargarDatosRegistroSIRC(sircRcdSeleccionadoBusqueda);
        }
    }
    // </editor-fold>

    // <editor-fold desc="RowUnselect Listener Registro Coincidente Busqueda" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se deselecciona uno de los registros de la
     * grilla de regitros RCD coincidentes
     *
     * @param evt
     */
    public void rowUnselectListenerRegistroCoincidenteBusqueda(UnselectEvent evt) {
        registroCoincidenteSeleccionado = null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Registro SRCW" defaultstate="collapsed">
    /**
     * Se encarga de cargar los datos de un registro RCD en la interfaz
     *
     * @param rcdACargar El registro RCD a cargar en la interfaz
     */
    public void cargarDatosRegistroSRCW(Rcd rcdACargar) {
        try {
            //Si el registro fue encontrado
            if (rcdACargar != null) {

                //Limpiar datos que NO debe cargar
                rcd.setSerial(null);
                fechaInscripcion = null;
                claseDocumentoInscrito = null;
                rcd.setNumDocIdentidadFallecido(null);
                especificarOficinaBean.setOficinaDeRegistro(null);

                rcd.setCargoFuncionario(rcdACargar.getCargoFuncionario());
                rcd.setCargoInspector(rcdACargar.getCargoInspector());
                rcd.setEstadoProceso(rcdACargar.getEstadoProceso());
                rcd.setFechaDigitalizacion(rcdACargar.getFechaDigitalizacion());
                rcd.setFechaYHoraGrabacion(rcdACargar.getFechaYHoraGrabacion());
                rcd.setFolio(rcdACargar.getFolio());
                rcd.setJuzgado(rcdACargar.getJuzgado());
                rcd.setLote(rcdACargar.getLote());

                if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                    rcd.setNotas(null);
                    rcd.setNotasIRG(null);
                } else {
                    rcd.setNotas(rcdACargar.getNotas());
                    rcd.setNotasIRG(rcdACargar.getNotasIRG());
                }

                rcd.setNumCertificadoDefuncion(rcdACargar.getNumCertificadoDefuncion());
                rcd.setSexo(rcdACargar.getSexo());
                rcd.setTipoEventoRCx(rcdACargar.getTipoEventoRCx());
                rcd.setTomo(rcdACargar.getTomo());

                //Cargar la Fecha de Defuncion
                fechaDefuncion = cargarDatosBean.cargarFechaDefuncion(rcdACargar);

                //Cargar la Fecha de Sentencia
                fechaSentencia = cargarDatosBean.cargarFechaSentencia(rcdACargar);

                //Cargar Datos Denunciante
                tipoDenunciate = cargarDatosBean.cargarTipoDenunciante(rcdACargar);
                listenerSomTipoDenunciante();
                tipoDeclaranteJuridico = cargarDatosBean.cargarTipoDeclaranteJuridico(rcdACargar, tipoDeclaranteJuridicoList);
                claseDocumentoDenunciante = cargarDatosBean.cargaClaseDocumentoDenunciante(rcdACargar, claseDocumentoEDList);
                listenerSomClaseDocDenunciante();
                cargarDatosBean.cargarDatosBasicosDenunciante(rcd, rcdACargar, claseDocumentoDenunciante);

                //Cargar Pais Defuncion
                cargarDatosBean.cargarPaisDefuncion(rcd, rcdACargar);
                departamentosList = cargarDatosBean.cargarListaDepartamentos(rcd);
                municipiosList = null;

                //Cargar Departamento Defuncion
                cargarDatosBean.cargarDepartamentoDefuncion(rcd, rcdACargar);
                municipiosList = cargarDatosBean.cargarListaMunicipios(rcd);

                //Cargar Municipio Defuncion
                cargarDatosBean.cargarMunicipioDefuncion(rcd, rcdACargar);

                //Cargar Hora Defuncion
                cargarDatosBean.cargarHoraDefuncion(rcd, rcdACargar);

                //Cargar Numero Certificado Defuncion                
                cargarDatosBean.cargarNumeroCertificadoDefuncion(rcd, rcdACargar);

            }
            //lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Datos cargados exitosamente");
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "Error al cargar los datos del registro seleccionado");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Registro SIRC" defaultstate="collapsed">
    /**
     * Se encarga de cargar los datos de un registro SircRCD en la interfaz
     *
     * @param sircRcdACargar el registro SircRCD a cargar
     */
    public void cargarDatosRegistroSIRC(SircRCD sircRcdACargar) {
        try {
            if (sircRcdACargar != null) {

                //Limpiar datos que NO debe cargar
                rcd.setSerial(null);
                fechaInscripcion = null;
                claseDocumentoInscrito = null;
                rcd.setNumDocIdentidadFallecido(null);
                especificarOficinaBean.setOficinaDeRegistro(null);

                rcd.setCargoFuncionario(sircRcdACargar.getCargoFuncionario());
                rcd.setNumCertificadoDefuncion(sircRcdACargar.getNumCertificadoDefuncion());

                //Cargar la Fecha de Defuncion
                fechaDefuncion = cargarDatosBean.cargarFechaDefuncion(sircRcdACargar);

                //Cargar la Fecha de Sentencia
                fechaSentencia = cargarDatosBean.cargarFechaSentencia(sircRcdACargar);

                //Cargar Datos Denunciante
                claseDocumentoDenunciante = cargarDatosBean.cargaClaseDocumentoDenunciante(sircRcdACargar, claseDocumentoEDList);
                tipoDenunciate = cargarDatosBean.cargarTipoDenunciante(sircRcdACargar);
                listenerSomTipoDenunciante();
                tipoDeclaranteJuridico = cargarDatosBean.cargarTipoDeclaranteJuridico(sircRcdACargar, tipoDeclaranteJuridicoList);
                cargarDatosBean.cargarDatosBasicosDenunciante(rcd, sircRcdACargar);

                //Cargar Pais Defuncion
                cargarDatosBean.cargarPaisDefuncion(rcd, sircRcdACargar);
                departamentosList = cargarDatosBean.cargarListaDepartamentos(rcd);
                municipiosList = null;

                //Cargar Departamento Defuncion
                cargarDatosBean.cargarDepartamentoDefuncion(rcd, sircRcdACargar);
                municipiosList = cargarDatosBean.cargarListaMunicipios(rcd);

                //Cargar Municipio Defuncion
                cargarDatosBean.cargarMunicipioDefuncion(rcd, sircRcdACargar);

                //Cargar Hora Defuncion
                cargarDatosBean.cargarHoraDefuncion(rcd, sircRcdACargar);

                //Cargar Numero Certificado Defuncion
                cargarDatosBean.cargarNumeroCertificadoDefuncion(rcd, sircRcdACargar);
            }
            //lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "Datos cargados exitosamente");
        } catch (Exception ex) {
            lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Error", "Error al cargar los datos del registro seleccionado");
        }
    }
    // </editor-fold>
    // </editor-fold>  

    // <editor-fold desc="Se Modificaron Datos" defaultstate="collapsed">
    // <editor-fold desc="Se Modifico Serial, Fecha Insc, Clase O NumDoc del Inscrito" defaultstate="collapsed">
    /**
     * Verifica si se modifico el serial o la fecha de inscripcion o la clase de
     * documento del inscrito o el numero de documento del inscrito con respecto
     * al registro a editar (elegido en edicion de seriales)
     *
     * @return TRUE si se modifico alguno de los campos
     */
    private boolean seModificoSerialFechaInscClaseONumDoc() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Obtener serial digitado
            String serialDigitado = rcd.getSerial();
            //Obtener fecha inscripcion elegida
            Date fechaInscripcionElegida = null;
            if (fechaInscripcion != null) {
                fechaInscripcionElegida = fechaInscripcion.getFechaDate();
            }
            //Obtener clase de documento elegida
            ClaseDoc claseDocumentoElegida = claseDocumentoInscrito.getTipoDoc();
            //Obtener numero de documento digitado
            String numeroDocumentoDigitado = rcd.getNumDocIdentidadFallecido();

            //Verificar si el serial fue modificado
            boolean serialModificado = false;
            if (serialDigitado != null && serialAEditar != null) {
                serialModificado = !serialDigitado.equals(serialAEditar);
            }

            //Verificar si la fecha de inscripcion fue modificada
            boolean fechaInscripcionModificada = false;
            if (fechaInscripcionElegida != null && fechaInscripcionAEditar != null) {
                fechaInscripcionModificada = !fechaInscripcionElegida.equals(fechaInscripcionAEditar);
            }

            //Verificar si la clase de documento fue modificada
            boolean claseDocumentoModificada = false;
            if (claseDocumentoElegida != null && claseDocumentoInscritoAEditar != null) {
                claseDocumentoModificada = !claseDocumentoElegida.equals(claseDocumentoInscritoAEditar);
            }

            //Verificar si el numero de documento fue modificado
            boolean numeroDocumentoModificado = false;
            if (numeroDocumentoDigitado != null && numeroDocumentoInscritoAEditar != null) {
                String numeroDocumentoDigitadoConCeros = agregarCerosALaIzquierda(numeroDocumentoDigitado);
                numeroDocumentoModificado = !numeroDocumentoDigitadoConCeros.equals(numeroDocumentoInscritoAEditar);
            }

            boolean modificoAlgo = serialModificado || fechaInscripcionModificada
                    || claseDocumentoModificada || numeroDocumentoModificado;

            return modificoAlgo;
        } else {
            return true;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Se Modifico Clase O NumDoc del Denunciante" defaultstate="collapsed">
    /**
     * Verifica si se modificaron la clase o el numero de documento del
     * denuciante con respecto a la clase o numero de documento del denunciante
     * del registro a editar(elegido en edicion de seriales)
     *
     * @return TRUE si se modifico alguno de los campos
     */
    private boolean seModificoClaseONumeroDocDenunciante() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {

            boolean claseDocumentoModificada = false;
            boolean numeroDocumentoModificado = false;

            if (claseDocumentoDenunciante != null) {
                //Obtener clase de documento elegida
                ClaseDoc claseDocumentoElegida = claseDocumentoDenunciante.getTipoDoc();
                //Verificar si la clase de documento fue modificada
                if (claseDocumentoElegida != null && claseDocumentoDenuncianteAEditar != null) {
                    claseDocumentoModificada = !claseDocumentoElegida.equals(claseDocumentoDenuncianteAEditar);
                }
            }

            if (rcd != null) {
                //Obtener numero de documento digitado
                String numeroDocumentoDigitado = rcd.getNumDocIdentidadDenunciante();
                //Verificar si el numero de documento fue modificado
                if (numeroDocumentoDigitado != null && numeroDocumentoDenuncianteAEditar != null) {
                    String numeroDocumentoDigitadoConCeros = agregarCerosALaIzquierda(numeroDocumentoDigitado);
                    numeroDocumentoModificado = !numeroDocumentoDigitadoConCeros.equals(numeroDocumentoDenuncianteAEditar);
                }
            }
            boolean modificoAlgo = claseDocumentoModificada || numeroDocumentoModificado;
            return modificoAlgo;
        } else {
            return true;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Se Modifico Clase O NumDoc del Testigo1" defaultstate="collapsed">
    /**
     * Verifica si se modificaron la clase o el numero de documento del testigo1
     * con respecto a la clase o numero de documento del testigo1 del registro a
     * editar(elegido en edicion de seriales)
     *
     * @return TRUE si se modifico alguno de los campos
     */
    private boolean seModificoClaseONumeroDocTestigo1() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Obtener clase de documento elegida
            ClaseDoc claseDocumentoElegida = claseDocumentoTestigo1.getTipoDoc();
            //Obtener numero de documento digitado
            String numeroDocumentoDigitado = rcd.getNumDocIdentidadTestigo1();
            //Verificar si la clase de documento fue modificada
            boolean claseDocumentoModificada = false;
            if (claseDocumentoElegida != null && claseDocumentoTestigo1AEditar != null) {
                claseDocumentoModificada = !claseDocumentoElegida.equals(claseDocumentoTestigo1AEditar);
            }
            //Verificar si el numero de documento fue modificado
            boolean numeroDocumentoModificado = false;
            if (numeroDocumentoDigitado != null && numeroDocumentoTestigo1AEditar != null) {
                String numeroDocumentoDigitadoConCeros = agregarCerosALaIzquierda(numeroDocumentoDigitado);
                numeroDocumentoModificado = !numeroDocumentoDigitadoConCeros.equals(numeroDocumentoTestigo1AEditar);
            }
            boolean modificoAlgo = claseDocumentoModificada || numeroDocumentoModificado;
            return modificoAlgo;
        } else {
            return true;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Se Modifico Clase O NumDoc del Testigo2" defaultstate="collapsed">
    /**
     * Verifica si se modificaron la clase o el numero de documento del testigo2
     * con respecto a la clase o numero de documento del testigo2 del registro a
     * editar(elegido en edicion de seriales)
     *
     * @return TRUE si se modifico alguno de los campos
     */
    private boolean seModificoClaseONumeroDocTestigo2() {
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Obtener clase de documento elegida
            ClaseDoc claseDocumentoElegida = claseDocumentoTestigo2.getTipoDoc();
            //Obtener numero de documento digitado
            String numeroDocumentoDigitado = rcd.getNumDocIdentidadTestigo2();
            //Verificar si la clase de documento fue modificada
            boolean claseDocumentoModificada = false;
            if (claseDocumentoElegida != null && claseDocumentoTestigo2AEditar != null) {
                claseDocumentoModificada = !claseDocumentoElegida.equals(claseDocumentoTestigo2AEditar);
            }
            //Verificar si el numero de documento fue modificado
            boolean numeroDocumentoModificado = false;
            if (numeroDocumentoDigitado != null && numeroDocumentoTestigo2AEditar != null) {
                String numeroDocumentoDigitadoConCeros = agregarCerosALaIzquierda(numeroDocumentoDigitado);
                numeroDocumentoModificado = !numeroDocumentoDigitadoConCeros.equals(numeroDocumentoTestigo2AEditar);
            }
            boolean modificoAlgo = claseDocumentoModificada || numeroDocumentoModificado;
            return modificoAlgo;
        } else {
            return true;
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Botones" defaultstate="collapsed">
    // <editor-fold desc="(Buscar) Boton Continuar " defaultstate="collapsed">
    public void buscarRegistroAReemplazarBtContinuar() {
        boolean sircwebRegistro=false;
        boolean sircRegistro=false;
        String estadoProceso="";
        //Si la opcion de postgrabacion es serial
        if (estaEnPostGrabacionSerial()) {
            if (fechaInscripcionBusq != null && fechaInscripcionBusq.getFechaDate() == null) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "La Fecha de Inscripcion no es válida");
            }

            //Buscar en SRCW por Serial y Fecha de Inscripcion
            registrosRCDCoincidentesBusq = busquedaBean.buscarEnRCDParaReemplazoPorSerialFechaIns(serialBusq, fechaInscripcionBusq);
            if(registrosRCDCoincidentesBusq.size()==0){
                /*lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                "no se encontro ningun registro con estas caracteristicas en SIRCWeb");
                return;*/
            }else{
                estadoProceso=registrosRCDCoincidentesBusq.get(0).getEstadoProceso().getDescripcion();
                sircwebRegistro=true;
            }
            //Buscar en SIRC por Serial y Fecha de Inscripcion
            registrosSircRCDCoincidentesBusq = busquedaBean.buscarEnVRCDParaReemplazoPorSerialFechaIns(serialBusq, fechaInscripcionBusq);
            if(registrosSircRCDCoincidentesBusq.size()==0){
                
            }else{
                String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
                if(registrosSircRCDCoincidentesBusq.get(0).getEstado().equals(estadoValido) || registrosSircRCDCoincidentesBusq.get(0).getEstado().equals(estadoAnomaloValido)
                || registrosSircRCDCoincidentesBusq.get(0).getEstado().equals(estadoReemplazadoValido) || registrosSircRCDCoincidentesBusq.get(0).getEstado().equals(estadoAnomaloReemplazadoValido)){
                    sircRegistro=true;
                }else{
                    String mensajeSirc=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoValido");
                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",mensajeSirc);
                    return;
                }
            }
            if(sircRegistro){
                registrosRCDCoincidentesBusq=null;
            }else{
                if(sircwebRegistro){
                    String mensajeSircWeb=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoII");
                    mensajeSircWeb=mensajeSircWeb.replace("{0}", estadoProceso);
                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",mensajeSircWeb);
                    registrosRCDCoincidentesBusq=null;
                    registrosSircRCDCoincidentesBusq=null;
					return;
                }else{
                    registrosRCDCoincidentesBusq=null;
                    registrosSircRCDCoincidentesBusq=null;
                }
                
            }
            //Obtener los registros coincidentes tanto de SRCW como de SIRC
            registrosCoincidentesBusq = cargarDatosBean.alimentarListaRegistrosCoincidentes(registrosRCDCoincidentesBusq, registrosSircRCDCoincidentesBusq);

            if (registrosCoincidentesBusq.isEmpty()) {
                lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                        "El registro a reemplazar no existe en la base de datos. "
                        + "Debe efectuar la Post Grabación del registro, para proceder con el reemplazo");
            }
            renderedBuscarFechaInsSerial = false;
            renderedRegistrosAReemplazar = true;
        }

        //Si la opcion de postgrabacion es tomo y folio
        if (estaEnPostGrabacionTomoFolio()) {
            if (oficinaYaSeleccionada()) {
                if (fechaDefuncionBusq != null && fechaDefuncionBusq.getFechaDate() == null) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Informacion", "La Fecha de Defuncion no es válida");
                }

                //Obtener la oficina de registro
                Oficina oficinaDeRegistro = especificarOficinaBean.getOficinaDeRegistro();

                //Buscar en SRCW por NAFS y Oficina de Registro
                registrosRCDCoincidentesBusq = busquedaBean.buscarEnRCDParaReemplazoPorNAFSyOficina(
                        primerApellidoInscritoBusq, segundoApellidoInscritoBusq,
                        primerNombreInscritoBusq, segundoNombreInscritoBusq,
                        sexoInscritoBusq, fechaDefuncionBusq, oficinaDeRegistro);

                //Buscar en SIRC por NAFS y Oficina de Registro
                registrosSircRCDCoincidentesBusq = busquedaBean.buscarEnVRCDParaReemplazoPorNAFSyOficina(
                        primerApellidoInscritoBusq, segundoApellidoInscritoBusq, primerNombreInscritoBusq,
                        segundoNombreInscritoBusq, sexoInscritoBusq, fechaDefuncionBusq, oficinaDeRegistro);

                //Obtener los registros coincidentes tanto de SRCW como de SIRC
                registrosCoincidentesBusq = cargarDatosBean.alimentarListaRegistrosCoincidentes(
                        registrosRCDCoincidentesBusq, registrosSircRCDCoincidentesBusq);

                if (registrosCoincidentesBusq.isEmpty()) {
                    lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                            "El registro a reemplazar no existe en la base de datos. "
                            + "Debe efectuar la Post Grabación del registro, para proceder con el reemplazo");
                }

                renderedBuscarFechaInsSerial = false;
                renderedRegistrosAReemplazar = true;
            } else {
                lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "Debe seleccionar una oficina");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="(Buscar) Boton Volver " defaultstate="collapsed">
    public void buscarRegistroAReemplazarBtVolver() {
        if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
            init();
        }
        reiniciarRendereds();
    }
    // </editor-fold>

    // <editor-fold desc="(Registros Coincidentes Busqueda) Boton Volver" defaultstate="collapsed">
    public void registrosAReemplazarBtVolver() {
        renderedRegistrosAReemplazar = false;
        renderedBuscarFechaInsSerial = true;
    }
    // </editor-fold>

    // <editor-fold desc="(Registros Coincidentes Busqueda) Boton Continuar" defaultstate="collapsed">
    public void registrosAReemplazarBtContinuar() {
        renderedRegistrosAReemplazar = false;
        renderedBuscarRegistrosCoincidentes = true;
//        CONTINUAR
    }
    // </editor-fold>

    // <editor-fold desc="(Buscar Registros Coincidentes) Boton Continuar" defaultstate="collapsed">
    public void buscarRegistrosCoincidentesBtContinuar() {
        //Si se modifico alguno de los campos, volver a realizar todas las validaciones...
        if (seModificoSerialFechaInscClaseONumDoc()) {
            //Validar Fecha de Inscripcion
            validarBean.validarFechaInscripcion(fechaInscripcion);
            //Si esta en Expedicion
            if (estaEnExpedicion) {
                //Si la opcion de postgrabacion es serial
                if (estaEnPostGrabacionSerial()) {
                    accionesPorOpcionSerial();
                }
                //Si la opcion de postgrabacion es tomo y folio
                if (estaEnPostGrabacionTomoFolio()) {
                    accionesPorOpcionTomoYFolio();
                }
            }
            //Si esta en Reemplazo
            if (estaEnReemplazo) {
                accionesPorOpcionSerial();
            }
        } else {
            //Mostrar los documentos de los implicados
            renderedDocumentosImplicados = true;
            renderedBuscarRegistrosCoincidentes = false;
        }
    }
    // </editor-fold>

    // <editor-fold desc="(Buscar Registros Coincidentes) Boton Volver" defaultstate="collapsed">
    public void buscarRegistrosCoincidentesBtVolver() {
        if (estaEnExpedicion) {
            if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                init();
            }
            reiniciarRendereds();
        }
        if (estaEnReemplazo) {
            if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
                renderedBuscarRegistrosCoincidentes = false;
                renderedRegistrosAReemplazar = true;
            } else {
                redirigirAEdicionDeSeriales();
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="(Registros Coincidentes) Boton Volver " defaultstate="collapsed">
    public void registrosCoincidentesBtVolver() {
        renderedRegistrosCoincidentes = false;
        renderedBuscarRegistrosCoincidentes = true;
    }
    // </editor-fold>   

    // <editor-fold desc="(Documentos Implicados) Boton Volver" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se oprime el boton "Volver" de la seccion de
     * documentos
     */
    public void documentosBtVolver() {
        renderedDocumentosImplicados = false;
        renderedBuscarRegistrosCoincidentes = true;
    }
    // </editor-fold>

    // <editor-fold desc="(Documentos Implicados) Boton Continuar" defaultstate="collapsed">
    public void documentosBtContinuar() {
        //Validar Documento Denunciante
        denuncianteBean.validarDocumentoDenunciante(claseDocumentoDenunciante, tipoDenunciate);
        denuncianteBean.validarDifuntoRegistraComoActor(rcd, claseDocumentoDenunciante, claseDocumentoInscrito, tipoDenunciate);
        if (seModificoClaseONumeroDocDenunciante()) {
            denuncianteBean.buscarYCargarDatosDenunciante(rcd, claseDocumentoDenunciante, tipoDenunciate);
        }

        //Obtener los datos originales de base de datos para el denunciante
        primerApellidoDenuncianteOriginal = rcd.getApellido1Denunciante();
        segundoApellidoDenuncianteOriginal = rcd.getApellido2Denunciante();
        primerNombreDenuncianteOriginal = rcd.getNombre1Denunciante();
        segundoNombreDenuncianteOriginal = rcd.getNombre2Denunciante();

        //Validar Documento Testigo 1
        if (seModificoClaseONumeroDocTestigo1()) {
            testigo1Bean.buscarYCargarDatosTestigo1(rcd, claseDocumentoTestigo1);
        }

        //Obtener los datos originales de base de datos para el testigo 1
        primerApellidoTestigo1Original = rcd.getApellido1Testigo1();
        segundoApellidoTestigo1Original = rcd.getApellido2Testigo1();
        primerNombreTestigo1Original = rcd.getNombre1Testigo1();
        segundoNombreTestigo1Original = rcd.getNombre2Testigo1();

        //Validar Documento Testigo 2
        if (seModificoClaseONumeroDocTestigo2()) {
            testigo2Bean.buscarYCargarDatosTestigo2(rcd, claseDocumentoTestigo2);
        }

        //Obtener los datos originales de base de datos para el testigo 2
        primerApellidoTestigo2Original = rcd.getApellido1Testigo2();
        segundoApellidoTestigo2Original = rcd.getApellido2Testigo2();
        primerNombreTestigo2Original = rcd.getNombre1Testigo2();
        segundoNombreTestigo2Original = rcd.getNombre2Testigo2();

        if (estaEnPostGrabacionTomoFolio()) {
            //Cargar los datos del inscrito ya ingresados por la busqueda NAFS
            if (estaEnExpedicion) {
                inscritoBean.cargarDatosIngresadosPorNAFS(
                        rcd, nafsPrimerApellido, nafsSegundoApellido,
                        nafsPrimerNombre, nafsSegundoNombre, nafsSexo);
            }
        }

        renderedDocumentosImplicados = false;
        renderedDatosImplicados = true;
    }
    // </editor-fold>

    // <editor-fold desc="(Datos) Boton Volver" defaultstate="collapsed">
    /**
     * Metodo que se llama cuando se oprime el boton "Volver" de la seccion de
     * datos restantes
     */
    public void datosBtVolver() {
        renderedDatosImplicados = false;
        renderedDocumentosImplicados = true;

    }
    // </editor-fold>

    // <editor-fold desc="(Datos) Boton Guardar" defaultstate="collapsed">
    public void datosBtGuardar() {
        if (oficinaYaSeleccionada()) {

            testigo1Bean.validarDocumentoTestigo1(rcd, claseDocumentoTestigo1);
            testigo2Bean.validarDocumentoTestigo2(rcd, claseDocumentoTestigo2);

            //Validar los datos basicos del inscrito
            inscritoBean.validarDatosBasicosInscrito(
                    rcd, primerApellidoInscritoOriginal, segundoApellidoInscritoOriginal,
                    primerNombreInscritoOriginal, segundoNombreInscritoOriginal, sexoInscritoOriginal);

            //Validar los datos basicos del denunciante
            denuncianteBean.validarDatosBasicosDenunciante(rcd, primerApellidoDenuncianteOriginal, segundoApellidoDenuncianteOriginal,
                    primerNombreDenuncianteOriginal, segundoNombreDenuncianteOriginal);

            //Validar los datos basicos del testigo 1
            testigo1Bean.validarDatosBasicosTestigo1(rcd, primerApellidoTestigo1Original, segundoApellidoTestigo1Original,
                    primerNombreTestigo1Original, segundoNombreTestigo1Original);

            //Validar los datos basicos del testigo 2
            testigo2Bean.validarDatosBasicosTestigo2(rcd, primerApellidoTestigo2Original, segundoApellidoTestigo2Original,
                    primerNombreTestigo2Original, segundoNombreTestigo2Original);

            //Validar Fecha de Defuncion
            validarBean.validarFechaDefuncion(fechaDefuncion);
            //Asumir la fecha de defuncion como fecha de inscripcion (si es necesario)
            fechaInscripcion = validarBean.validarFechaInscripcionAsumeFechaDefuncion(fechaInscripcion, fechaDefuncion);
            //Validar si la fecha de inscripcion es anterior a la fecha de defuncion
            validarBean.validarFechaInscripcionAnteriorFechaDefuncion(fechaInscripcion, fechaDefuncion);
            //Validar si la fecha de defuncion es posterior a la fecha de sentencia
            validarBean.validarFechaDefuncionSuperiorAFechaSentencia(fechaDefuncion, fechaSentencia);

            //Validar si existe informacion de testigos
            validarBean.validarExisteInformacionTestigos(rcd, tipoDocumentoAntecedente);

            //Validar las firmas seleccionadas
            if (estaEnExpedicion) {
                boolean validarFirmasTestigos = true;
                validarBean.validarFirmasSeleccionadas(verificacionFirmasSeleccionadasList, validarFirmasTestigos);
            }
            if (estaEnReemplazo) {
                boolean validarFirmasTestigos = false;
                validarBean.validarFirmasSeleccionadas(verificacionFirmasSeleccionadasList, validarFirmasTestigos);

                //Obtener la clase de documento "Sin Testigo"
                ClaseDoc claseDocSinTestigo = busquedaBean.buscarClaseDocPorCodigo(TIPO_DOCUMENTO_SIN_TESTIGO);
                if (claseDocSinTestigo != null) {
                    //Establecer la clase de documento "Sin Testigo" al testigo 1
                    for (TipoDocRCx tipoDocRCx : claseDocumentoT1List) {
                        if (tipoDocRCx.getTipoDoc().equals(claseDocSinTestigo)) {
                            claseDocumentoTestigo1 = tipoDocRCx;
                            break;
                        }
                    }
                    //Establecer la clase de documento "Sin Testigo" al testigo 2
                    for (TipoDocRCx tipoDocRCx : claseDocumentoT2List) {
                        if (tipoDocRCx.getTipoDoc().equals(claseDocSinTestigo)) {
                            claseDocumentoTestigo2 = tipoDocRCx;
                            break;
                        }
                    }
                }
                //Borrar los datos basicos del testigo 1
                rcd.setApellido1Testigo1(null);
                rcd.setApellido2Testigo1(null);
                rcd.setNombre1Testigo1(null);
                rcd.setNombre2Testigo1(null);
                //Borrar los datos basicos del testigo 2
                rcd.setApellido1Testigo2(null);
                rcd.setApellido2Testigo2(null);
                rcd.setNombre1Testigo2(null);
                rcd.setNombre2Testigo2(null);
            }

            //Setear los campos restantes al registro RCD
            rcd = setearCamposBean.setearCamposRestantesInscrito(rcd, claseDocumentoInscrito);
            rcd = setearCamposBean.setearCamposRestantesDenunciante(rcd, claseDocumentoDenunciante);
            rcd = setearCamposBean.setearCamposRestantesTestigo1(rcd, claseDocumentoTestigo1);
            rcd = setearCamposBean.setearCamposRestantesTestigo2(rcd, claseDocumentoTestigo2);
            rcd = setearCamposBean.setearFechas(rcd, fechaInscripcion, fechaDefuncion, fechaSentencia);
            rcd = setearCamposBean.setearTipoDenunciante(rcd, tipoDenunciate);
            rcd = setearCamposBean.setearTipoDeclaranteJuridico(rcd, tipoDeclaranteJuridico);
            rcd = setearCamposBean.setearTipoDocumentoAntecedente(rcd, tipoDocumentoAntecedente);
            rcd = setearCamposBean.setearCamposRestantesRegistro(rcd, opcionPostGrabacion);

            //Agregar ceros a la izquierda a las cedulas
            rcd = setearCamposBean.agregarCerosANumerosCC(rcd, claseDocumentoInscrito, claseDocumentoDenunciante,
                    claseDocumentoTestigo1, claseDocumentoTestigo2);

            if (estaEnExpedicion) {
                rcd = setearCamposBean.setearCamposParaExpedicion(rcd);
            }
            if (estaEnReemplazo) {
                rcd = setearCamposBean.setearCamposParaReemplazo(rcd);
            }

            validarBean.validarIndicacionTomoFolioSerialInterno(rcd, estaEnPostGrabacionTomoFolio());

            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('dlgConfirmacionGuardar').show();");

        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "Debe seleccionar una oficina");
        }
    }
    // </editor-fold>

    // <editor-fold desc="(Datos) Boton Confirmar Guardar" defaultstate="collapsed">
    public void datosBtConfirmarGuardar() {
        if(!validarDobleInscripcionNAFRcd(rcd)){      
            //Actualizar las notas del registro RCD
            actualizarNotasRCD();

            //Verigicar si al menos una nota no tiene firma
            validarBean.validarSiAlMenosUnaNotaNoTieneFirma(rcd);

            if (estaEnPostGrabacionSerial()) {
                rcd.setOrigenRegistroPost(PropertyGetter.getConfigProperty("ORIGEN_SERIAL"));
            } else if (estaEnPostGrabacionTomoFolio() && (rcd.getSerial() == null || rcd.getSerial().equals(""))) {
                rcd.setOrigenRegistroPost(PropertyGetter.getConfigProperty("ORIGEN_TOMO_Y_FOLIO"));
                //Obtener el serial interno auto-generado
                BigInteger serialAutoGenerado = serialInternoBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_DEFUNCION);
                if (serialAutoGenerado != null) {
                    String serialAutoGeneradoSt = serialAutoGenerado + "";
                    rcd.setSerial(serialAutoGeneradoSt);
                }
            }

            //Si el registro RCD tiene un serial asociado...
            if (rcd.getSerial() != null) {
                //Guardar el registro RCD en base de datos
                rcd = persistirBean.guardar(rcd, rcdSeleccionadoBusqueda, sircRcdSeleccionadoBusqueda, estaEnReemplazo);
            }

            if (rcd.getIdRCD() != null) {
                RequestContext context = RequestContext.getCurrentInstance();
                context.execute("PF('dlgConfirmacionGuardar').hide();");
                reiniciarRendereds();
                abrirDialogoImprimirBorrador();
            }     
        }else{
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('dlgConfirmacionGuardar').hide();");
            context.execute("PF('dlgDobleInscripcion').show();");
        }
    }
    // </editor-fold>

    // <editor-fold desc="(Datos) Boton Cancelar Guardar" defaultstate="collapsed">
    public void datosBtCancelarGuardar() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgConfirmacionGuardar').hide();");
    }
    // </editor-fold>
    // </editor-fold>    

    // <editor-fold desc="Actualizar Notas RCD" defaultstate="collapsed">
    /**
     * Se encarga de actualizar las notas de un registro RCD
     */
    public void actualizarNotasRCD() {
        //Obtener la nota "Reemplazado Por"
        String notaReemplazadoPor = NotasUtilities.obtenerNotaReemplazadoPor(new RcXDataModel(rcd), false);

        //Obtener la nota "Reemplaza A"
        String notaReemplazaA = NotasUtilities.obtenerNotaReemplazaA(new RcXDataModel(rcd), false);

        //Obtener la nota IRG "Reemplazado Por"
        String notaReemplazadoPorIRG = NotasUtilities.obtenerNotaReemplazadoPor(new RcXDataModel(rcd), true);

        //Obtener la nota IRG "Reemplaza A"
        String notaReemplazaAIRG = NotasUtilities.obtenerNotaReemplazaA(new RcXDataModel(rcd), true);

        //Limpiar las notas
        rcd.setNotas(null);

        //Limpiar las notas IRG
        rcd.setNotasIRG(null);

        //Si encontro la nota "Reemplazado Por", agregarla nuevamente
        if (notaReemplazadoPor != null) {
            rcd.setNotas(notaReemplazadoPor);
        }

        //Si encontro la nota "Reemplaza A", agregarla nuevamente
        if (notaReemplazaA != null) {
            rcd.setNotas(notaReemplazaA);
        }

        //Si encontro la nota IRG "Reemplazado Por", agregarla nuevamente
        if (notaReemplazadoPorIRG != null) {
            rcd.setNotasIRG(notaReemplazadoPorIRG);
        }

        //Si encontro la nota IRG "Reemplaza A", agregarla nuevamente
        if (notaReemplazaAIRG != null) {
            rcd.setNotasIRG(notaReemplazaAIRG);
        }

        //Validar la descripcion del documento presentado y agregar la nota correspondiente
        validarBean.validarDescripcionDocumentoPresentado(rcd, tipoDocumentoAntecedente, descripcionDocumentoPresentado);

        //Validar la descripcion del declarante  y agregar la nota correspondiente
        denuncianteBean.validarDescripcionDeclarante(rcd, tipoDenunciate, descripcionDeclarante, tipoDeclaranteJuridico);

        //Agregar notas seleccionadas (pestaña notas) al registro RCD         
        notasBean.agregarNotasSeleccionadasARCD(rcd);
    }
    // </editor-fold>    

    // <editor-fold desc="Acciones Por Opcion Serial" defaultstate="collapsed">
    /**
     * Realizar las acciones correspondientes a la opcion Serial
     */
    private void accionesPorOpcionSerial() {
        realizarValidacionesOpcionSerial();
        realizarDobleBusquedaPorOpcionSerial();
    }
    // </editor-fold>

    // <editor-fold desc="Acciones Por Opcion Tomo y Folio" defaultstate="collapsed">
    /**
     * Realizar las acciones correspondientes a la opcion Tomo y Folio
     */
    private void accionesPorOpcionTomoYFolio() {
        realizarValidacionesOpcionTomoYFolio();
        realizarBusquedaOpcionTomoyFolio();
    }
    // </editor-fold>

    // <editor-fold desc="Se Modifico La Clase O El Numero De Documento" defaultstate="collapsed">
    /**
     * Verifica si se modifico la clase y el numero de docuemnto con respecto a
     * la clase y numero de documento del reeemplazado, ya que si esto no se
     * valida, siempre va a encontrar un registro duplicado por clase y numero
     *
     * @param claseDocInscritoElegido La clase de documento del inscrito elegida
     * @param documentoIdentidadInscrito El numero de documento del inscrito
     * digitado
     * @return TRUE si se modifico alguno de los dos con respecto al reemplazado
     */
    private boolean seModificoLaClaseOElNumeroDeDocumento(String claseDocInscritoElegido, String documentoIdentidadInscrito) {
        String claseDocumentoInscritoDelRegistroReemplazado = null;
        String numeroDocumentoInscrioDelRegistroReemplazado = null;

        //Si no esta en edicion
        if (!edicionSerialesSessionBean.isEstaEnEdicion()) {
            //Obtener la clase y numero de documento del reemplazado del registro 
            //seleccionado en la grilla (registro a reemplazar)
            if (registroCoincidenteSeleccionado != null) {
                claseDocumentoInscritoDelRegistroReemplazado = registroCoincidenteSeleccionado.getCodigoClaseDocumento();
                numeroDocumentoInscrioDelRegistroReemplazado = registroCoincidenteSeleccionado.getNumeroDocumento();
            }
        } else { //Si esta en edicion...
            //Obtener la clase y numero de documento del reemplazado del registro 
            //reemplazado detectado en edicion de seriales           
            Rcd registroReemplazado = edicionSerialesSessionBean.getRcdReemplazadoOriginalmente();
            if (registroReemplazado != null) {
                ClaseDoc claseDocumentoInscritoDelReemplazado = registroReemplazado.getClaseDocIdentidadFallecido();
                if (claseDocumentoInscritoDelReemplazado != null) {
                    claseDocumentoInscritoDelRegistroReemplazado = claseDocumentoInscritoDelReemplazado.getClaseDoc();
                }
                numeroDocumentoInscrioDelRegistroReemplazado = registroReemplazado.getNumDocIdentidadFallecido();
            }
        }

        if (claseDocumentoInscritoDelRegistroReemplazado != null && numeroDocumentoInscrioDelRegistroReemplazado != null) {
            if (!claseDocInscritoElegido.equals(claseDocumentoInscritoDelRegistroReemplazado)
                    || !agregarCerosALaIzquierda(documentoIdentidadInscrito).equals(numeroDocumentoInscrioDelRegistroReemplazado)) {
                return true;
            }
        }

        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Doble Busqueda Por Opcion Serial" defaultstate="collapsed">
    /**
     * Realiza la doble busqueda de la opcion tomo y folio. La primera busqueda
     * es por serial, fecha de inscripcion, clase y numero de documento del
     * inscrito. La segunda busqueda es solamente por clase y numero de
     * documento del inscrito.
     */
    private void realizarDobleBusquedaPorOpcionSerial() {
        //Si se eligió una clase de documento y ya se selecciono una oficina
        if (claseDocumentoInscrito != null && oficinaYaSeleccionada()) {
            //Obtener el serial ingresado
            String serialIngresado = rcd.getSerial();
            //Obtener la fecha de inscripcion elegida
            FechaInvalidaDataModel fechaInscripcionElegida = fechaInscripcion;
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Obtener el número de documento de identidad del inscrito
            String documentoIdentidadInscrito = rcd.getNumDocIdentidadFallecido();
            //Si la clase de documento es diferente a "Sin Informacion" 
            if (!claseDocInscritoElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                //Realizar la primera busqueda (Serial, Fecha Inscripcion, Clase y Numero de Documento)
                boolean primeraBusquedaEncontroAlgo = realizarPrimeraBusquedaPorOpcionSerial(
                        serialIngresado, fechaInscripcionElegida, claseDocInscritoElegido, documentoIdentidadInscrito);
                //Si se encontro algo por la primera busqueda...
                if (primeraBusquedaEncontroAlgo) {
                    //Lanzar mensaje correspondiente    
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información",
                            "Se encuentra un Registro Civil de Defunción válido para el inscrito");
                    //Mostrar la tabla de registros coincidentes y no permitir continuar
                    renderedBuscarRegistrosCoincidentes = false;
                    renderedRegistrosCoincidentes = true;
                } else {
                    if (estaEnExpedicion) {
                        //Realizar la segunda busqueda (Clase y Numero de Documento)
                        boolean segundaBusquedaEncontroAlgo = realizarSegundaBusquedaPorOpcionSerial(
                                claseDocInscritoElegido, documentoIdentidadInscrito);
                        //Si se encontro algo por la segunda busqueda...
                        if (segundaBusquedaEncontroAlgo) {
                            //Agregar la observacion de posible doble inscripcion
                            agregarObservacionDobleInscripcion();
                        } else {
                            //Eliminar la observacion de posible doble inscripcion
                            eliminarObservacionDobleInscripcion();
                        }
                    }
                    if (estaEnReemplazo) {
                        //Si se modifico la clase o el numero de documento con respecto al registro reemplazado...
                        if (seModificoLaClaseOElNumeroDeDocumento(claseDocInscritoElegido, documentoIdentidadInscrito)) {
                            //Realizar la segunda busqueda (Clase y Numero de Documento)
                            boolean segundaBusquedaEncontroAlgo = realizarSegundaBusquedaPorOpcionSerial(
                                    claseDocInscritoElegido, documentoIdentidadInscrito);
                            //Si se encontro algo por la segunda busqueda...
                            if (segundaBusquedaEncontroAlgo) {
                                //Agregar la observacion de posible doble inscripcion
                                agregarObservacionDobleInscripcion();
                            } else {
                                //Eliminar la observacion de posible doble inscripcion
                                eliminarObservacionDobleInscripcion();
                            }
                        }
                    }

                    //Buscar y cargar los datos del inscrito
                    inscritoBean.buscarYCargarDatosInscrito(rcd, claseDocumentoInscrito);
                    primerApellidoInscritoOriginal = rcd.getApellido1Fallecido();
                    segundoApellidoInscritoOriginal = rcd.getApellido2Fallecido();
                    primerNombreInscritoOriginal = rcd.getNombre1Fallecido();
                    segundoNombreInscritoOriginal = rcd.getNombre2Fallecido();
                    sexoInscritoOriginal = rcd.getSexo();

                    //Mostrar los documentos de los implicados
                    renderedDocumentosImplicados = true;
                    renderedBuscarRegistrosCoincidentes = false;
                }
            } else {
                //Mostrar los documentos de los implicados
                renderedDocumentosImplicados = true;
                renderedBuscarRegistrosCoincidentes = false;
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                    "Debe seleccionar una oficina y una clase de documento");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Primera Busqueda Por Opcion Serial" defaultstate="collapsed">
    /**
     * Busca un registro duplicado en RCD por serial, fecha, clase y numero de
     * documento del inscrito
     *
     * @param serialIngresado el serial del ingresado
     * @param fechaInscripcionElegida la fecha de inscripcion elegida
     * @param claseDocInscritoElegido la clase de documento del inscrito elegida
     * @param documentoIdentidadInscrito el numero de documento digitado para el
     * inscrito
     * @return
     */
    private boolean realizarPrimeraBusquedaPorOpcionSerial(
            String serialIngresado, FechaInvalidaDataModel fechaInscripcionElegida,
            String claseDocInscritoElegido, String documentoIdentidadInscrito) {
        //Buscar en SRCW por Serial, Fecha de Inscripcion, Clase y Numero de Documento del Inscrito
        registrosRCDCoincidentes = busquedaBean.buscarRegistrosCoincidentesRCDPorSerialFechaClaseDocNumDoc(
                serialIngresado, fechaInscripcionElegida, claseDocInscritoElegido, documentoIdentidadInscrito);
        //Buscar en SIRC por Serial, Fecha de Inscripcion, Clase y Numero de Documento del Inscrito
        registrosSircRCDCoincidentes = busquedaBean.buscarRegistrosCoincidentesVRCDPorSerialFechaClaseDocNumDoc(
                serialIngresado, fechaInscripcionElegida, claseDocInscritoElegido, documentoIdentidadInscrito);
        //Obtener los registros coincidentes tanto de SRCW como de SIRC
        registrosCoincidentes = cargarDatosBean.alimentarListaRegistrosCoincidentes(
                registrosRCDCoincidentes, registrosSircRCDCoincidentes);
        //Si encontro registros coincidentes
        return registrosCoincidentes != null && !registrosCoincidentes.isEmpty();
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Segunda Busqueda Por Opcion Serial" defaultstate="collapsed">
    /**
     * Busca un registro duplicado en RCD por clase y numero de documento del
     * inscrito
     *
     * @param claseDocInscritoElegido la clase de documento del inscrito elegida
     * @param documentoIdentidadInscrito el numero de documento digitado para el
     * inscrito
     * @return
     */
    private boolean realizarSegundaBusquedaPorOpcionSerial(String claseDocInscritoElegido, String documentoIdentidadInscrito) {
        //Verificar si el registro RCD existe por clase y numero de documento
        boolean registroEncontradoPorClaseYNumDoc = validarBean.validarExistenciaRegistroPorClaseNumDoc(
                claseDocInscritoElegido, documentoIdentidadInscrito);
        return registroEncontradoPorClaseYNumDoc;
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Validaciones Opcion Serial" defaultstate="collapsed">
    /**
     * Realiza las validaciones necesarias para la opcion Serial
     */
    private void realizarValidacionesOpcionSerial() {
        //Si se eligió una clase de documento
        if (claseDocumentoInscrito != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento es diferente a "Sin Informacion" 
            if (!claseDocInscritoElegido.equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                //Verificar el formato del numero de documento del inscrito
                inscritoBean.verificarFormatoNumDocumento(rcd, claseDocumentoInscrito);
                //Establecer el numero documento tipo tomo y folio (si es necesario)
                inscritoBean.establecerNumeroDocTomoFolio(rcd, claseDocumentoInscrito, numDocInscritoNumTomo,
                        numDocInscritoNumFolio, numDocInscritoCodOficina, numDocInscritoTipoRegistro);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Validaciones Opcion Tomo y Folio" defaultstate="collapsed">
    /**
     * Realiza las validaciones necesarias para la opcion Tomo y Folio
     */
    private void realizarValidacionesOpcionTomoYFolio() {
        //Validar Fecha de Defuncion
        validarBean.validarFechaDefuncion(fechaDefuncion);
        //Asumir la fecha de defuncion como fecha de inscripcion (si es necesario)
        fechaInscripcion = validarBean.validarFechaInscripcionAsumeFechaDefuncion(fechaInscripcion, fechaDefuncion);
        //Validar si la fecha de inscripcion es anterior a la fecha de defuncion
        validarBean.validarFechaInscripcionAnteriorFechaDefuncion(fechaInscripcion, fechaDefuncion);

        //Establecer la clase de documento como "Sin Informacion"
        ClaseDoc claseDocSI = busquedaBean.buscarClaseDocPorCodigo(TIPO_DOCUMENTO_SIN_INFORMACION);
        if (claseDocSI != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoEIList) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocSI)) {
                    claseDocumentoInscrito = tipoDocRCx;
                    break;
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Observacion Posible Doble Incripcion" defaultstate="collapsed">
    /**
     * Agrega la observacion de posible doble inscripcion
     */
    private void agregarObservacionDobleInscripcion() {
        //Agregar la observacion de posible doble inscripción
        observacionesBean.agregarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                "Posible doble inscripción",
                true, true
        );
        //Lanzar mensaje advirtiendo la posible doble inscripcion
        lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia",
                "Se encuentra un Registro Civil de Defunción para el inscrito."
                + " Posible doble inscripción");
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observacion Posible Doble Incripcion" defaultstate="collapsed">
    /**
     * Elimina la observacion de posible doble inscripcion
     */
    private void eliminarObservacionDobleInscripcion() {
        //Eliminar la observacion de posible doble inscripción
        observacionesBean.eliminarObservacionRCD(
                Integer.parseInt(observacionesBean.getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA()),
                Integer.parseInt(observacionesBean.getCAMPO_RCD_ID_RCD()),
                true
        );
    }
    // </editor-fold>

    // <editor-fold desc="Realizar Busqueda Opcion Tomo y Folio" defaultstate="collapsed">
    /**
     * Realiza la busqueda por NAFS y oficina requerida en la opcion Tomo y
     * Folio
     */
    private void realizarBusquedaOpcionTomoyFolio() {
        if (oficinaYaSeleccionada()) {
            String primerApellidoDigitado = nafsPrimerApellido;
            String segundoApellidoDigitado = nafsSegundoApellido;
            String primerNombreDigitado = nafsPrimerNombre;
            String segundoNombreDigitado = nafsSegundoNombre;
            Sexo sexoElegido = nafsSexo;
            FechaInvalidaDataModel fechaDefuncionElegida = fechaDefuncion;
            String codigoOficinaSeleccionado = especificarOficinaBean.getOficinaDeRegistro().getCodOficina();
            //Buscar en SRCW por NAFS y Oficina de Registro
            registrosRCDCoincidentes = busquedaBean.buscarRegistrosCoincidentesNAFSyOficinaRCD(
                    primerApellidoDigitado, segundoApellidoDigitado,
                    primerNombreDigitado, segundoNombreDigitado,
                    sexoElegido, fechaDefuncionElegida, codigoOficinaSeleccionado);
            //Buscar en SIRC por NAFS y Oficina de Registro
            registrosSircRCDCoincidentes = busquedaBean.buscarRegistrosCoincidentesNAFSyOficinaVRCD(
                    primerApellidoDigitado, segundoApellidoDigitado,
                    primerNombreDigitado, segundoNombreDigitado,
                    sexoElegido, fechaDefuncionElegida, codigoOficinaSeleccionado);
            //Obtener los registros coincidentes tanto de SRCW como de SIRC
            registrosCoincidentes = cargarDatosBean.alimentarListaRegistrosCoincidentes(
                    registrosRCDCoincidentes, registrosSircRCDCoincidentes);
            //Si se encontro algo NAFS...
            boolean encontroAlgoPorNAFS = registrosCoincidentes != null && !registrosCoincidentes.isEmpty();
            if (encontroAlgoPorNAFS) {
                //Lanzar mensaje correspondiente    
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información",
                        "Se encuentra un Registro Civil de Defunción válido para el inscrito");
                //Mostrar la tabla de registros coincidentes y no permitir continuar
                renderedBuscarRegistrosCoincidentes = false;
                renderedRegistrosCoincidentes = true;
            } else {
                //Mostrar los documentos de los implicados
                renderedDocumentosImplicados = true;
                renderedBuscarRegistrosCoincidentes = false;
            }
        } else {
            lanzarMensaje(FacesMessage.SEVERITY_WARN, "Advertencia", "Debe seleccionar una oficina");
        }
    }

    /**
     * Continuar con el proceso despues de encontrar registros coincidentes de
     * tomo y folio
     *
     */
    public void continuarTomoFolio() {
        //Mostrar los documentos de los implicados
        renderedRegistrosCoincidentes = false;
        renderedDocumentosImplicados = true;
        renderedBuscarRegistrosCoincidentes = false;
    }
    // </editor-fold>

    // <editor-fold desc="Borrador" defaultstate="collapsed">
    // <editor-fold desc="Abrir Dialogo Imprimir Borrador" defaultstate="collapsed">
    public void abrirDialogoImprimirBorrador() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').show();");
    }
    // </editor-fold>

    // <editor-fold desc="Ocultar Dialogo Imprimir Borrador" defaultstate="collapsed">
    public void ocultarDialogoImprimirBorrardor() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgImprimirBorrador').hide();");
        init();
        if (edicionSerialesSessionBean.isEstaEnEdicion()) {
            redirigirAEdicionDeSeriales();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Imprimir Borrador" defaultstate="collapsed">
    public String imprimirBorrador() {
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.setAttribute("impresionBorradorTipoRC", Rcd.class.getSimpleName().toUpperCase());
        sesion.setAttribute("impresionBorradorRC", rcd.getIdRCD());
        return "postGrabacionRCD/expedicion/imprimirBorradorRCD.xhtml";
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensaje" defaultstate="collapsed">
    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    protected void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Fecha Formateada" defaultstate="collapsed">
    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return "";
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Hora Formateada" defaultstate="collapsed">
    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerHoraFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("HH:mm");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return "";
    }
    // </editor-fold>

    // <editor-fold desc="Reiniciar Rendereds" defaultstate="collapsed">
    public void reiniciarRendereds() {
        renderedRegistrosCoincidentes = false;
        renderedDocumentosImplicados = false;
        renderedDatosImplicados = false;
        renderedOpcionPostGrabacion = true;
        inicializarBanderasSegunExpedicionOReemplazo();
    }
    // </editor-fold>

    // <editor-fold desc="Esta en PostGrabacion Serial" defaultstate="collapsed">
    /**
     * Verifica si esta en postGrabacion Serial
     *
     * @return true si esta en postGrabacion Serial
     */
    public boolean estaEnPostGrabacionSerial() {
        if (opcionPostGrabacion != null) {
            if (opcionPostGrabacion == 1) {
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Esta en PostGrabacion Tomo y Folio" defaultstate="collapsed">
    /**
     * Verifica si esta en postGrabacion Tomo y Folio
     *
     * @return true si esta en postGrabacion Serial
     */
    public boolean estaEnPostGrabacionTomoFolio() {
        if (opcionPostGrabacion != null) {
            if (opcionPostGrabacion == 2) {
                return true;
            }
        }
        return false;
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
    public String agregarCerosALaIzquierda(String serial) {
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

    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y valida un RCD para una posible doble inscripción.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con los datos 
     * del registro a validar.
     * 
     * @return True sí existe una doble inscripción.
     */
    public boolean validarDobleInscripcionNAFRcd(Rcd rcd){
               
        List<String> listaEstadosValidos = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);
        Locale currentLocale = new Locale("ES");
        mensajeDobleIscripcion = "";
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);
        
        /*INICIO HU-78
        Se generan operadores ternarios para transformar los valores nulos en vacíos
        y así evitar inconvenientes con las validaciones.*/
        if (rcd.getApellido1Fallecido() == null) {
            rcd.setApellido1Fallecido("");
        }
        if (rcd.getApellido2Fallecido() == null) {
            rcd.setApellido2Fallecido("");
        }
        if (rcd.getNombre1Fallecido() == null) {
            rcd.setNombre1Fallecido("");
        }
        if (rcd.getNombre2Fallecido() == null) {
            rcd.setNombre2Fallecido("");
        }
        //FIN HU-78
             
        //consultar el web service de SIRC
        List<SircRCD> listaConsultaSirc = busquedaBean.buscarPorNAFRCD(rcd.getApellido1Fallecido(),rcd.getApellido2Fallecido(),
                rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(), rcd.getFechaDefuncion(), rcd.getSexo().getCodSexo());
        
        if (listaConsultaSirc != null && !listaConsultaSirc.isEmpty()) {
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCD r : listaConsultaSirc) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado())) {
                    if ((validarEspacios(rcd.getApellido1Fallecido()).equals(r.getApellido1Fallecido().trim()))
                            && (validarEspacios(rcd.getApellido2Fallecido()).equals(r.getApellido2Fallecido().trim()))
                            && (validarEspacios(rcd.getNombre1Fallecido()).equals(r.getNombre1Fallecido().trim()))
                            && (validarEspacios(rcd.getNombre2Fallecido()).equals(r.getNombre2Fallecido().trim())) ) {
                        
                        formatter.applyPattern(mensajesError.getString("val.rcd.doblenafs"));
                        
                        JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                        
                        Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;
                        
                        IOficinaDao oficinaDAO = new OficinaDao();
                        Oficina o= oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                        Object[] argumentosMensaje = {
                            r.getEstado() != null ? r.getEstado().trim() : "",
                            "SIRC",
                            (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                            + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                            (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                            + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                            (s != null ? s.getDescripcion() : ""),
                            r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            (o != null ? o.getDescripcion() :"" )
                        };

                        mensajeDobleIscripcion = formatter.format(argumentosMensaje);
                        return true;
                    }
                    break;
                }
            }      
        } else {  
            try {
                //Si no existen resultados en SIRC consulta en SrcWeb
                List<Rcd> listaConsultaSrweb = busquedaBean.buscarPorNAFSrcweb(rcd.getApellido1Fallecido(), rcd.getApellido2Fallecido(),
                        rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(), rcd.getFechaDefuncion(), rcd.getSexo());
                if (listaConsultaSrweb != null && !listaConsultaSrweb.isEmpty()) {
                    for (Rcd r : listaConsultaSrweb) {
                        //Validar si el estado es diferente a Invalido u otorgado
                        if(r.getEstadoProceso() != null && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO) && !r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                            if ((validarEspacios(rcd.getApellido1Fallecido()).equals(r.getApellido1Fallecido().trim()))
                                    && (validarEspacios(rcd.getApellido2Fallecido()).equals(r.getApellido2Fallecido().trim()))
                                    && (validarEspacios(rcd.getNombre1Fallecido()).equals(r.getNombre1Fallecido().trim()))
                                    && (validarEspacios(rcd.getNombre2Fallecido()).equals(r.getNombre2Fallecido().trim()))) {

                                formatter.applyPattern(mensajesError.getString("val.rcd.doblenafs"));

                                Object[] argumentosMensaje = {
                                    r.getEstadoProceso() != null ? r.getEstadoProceso().getDescripcion().trim() : "",
                                    "SrcWeb",
                                    (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                                    + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                                    (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                                    + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                                    r.getSexo().getDescripcion().trim(),
                                    r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                    r.getCodOficinaRCD().getDescripcion()
                                };

                                mensajeDobleIscripcion = formatter.format(argumentosMensaje);
                                return true;
                            }
                            break;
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
    
    // <editor-fold desc="Getter y Setter" defaultstate="collapsed">
    public InscritoBean getInscritoBean() {
        return inscritoBean;
    }

    public void setInscritoBean(InscritoBean inscritoBean) {
        this.inscritoBean = inscritoBean;
    }

    public boolean isDisabledOpcionPostGrabacion() {
        return disabledOpcionPostGrabacion;
    }

    public void setDisabledOpcionPostGrabacion(boolean disabledOpcionPostGrabacion) {
        this.disabledOpcionPostGrabacion = disabledOpcionPostGrabacion;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    public SerialInternoBean getSerialInternoBean() {
        return serialInternoBean;
    }

    public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
        this.serialInternoBean = serialInternoBean;
    }

    public DenuncianteBean getDenuncianteBean() {
        return denuncianteBean;
    }

    public void setDenuncianteBean(DenuncianteBean denuncianteBean) {
        this.denuncianteBean = denuncianteBean;
    }

    public Testigo1Bean getTestigo1Bean() {
        return testigo1Bean;
    }

    public void setTestigo1Bean(Testigo1Bean testigo1Bean) {
        this.testigo1Bean = testigo1Bean;
    }

    public Testigo2Bean getTestigo2Bean() {
        return testigo2Bean;
    }

    public void setTestigo2Bean(Testigo2Bean testigo2Bean) {
        this.testigo2Bean = testigo2Bean;
    }

    public PersistirBean getPersistirBean() {
        return persistirBean;
    }

    public void setPersistirBean(PersistirBean persistirBean) {
        this.persistirBean = persistirBean;
    }

    public SetearCamposBean getSetearCamposBean() {
        return setearCamposBean;
    }

    public void setSetearCamposBean(SetearCamposBean setearCamposBean) {
        this.setearCamposBean = setearCamposBean;
    }

    public BusquedaBean getBusquedaBean() {
        return busquedaBean;
    }

    public void setBusquedaBean(BusquedaBean busquedaBean) {
        this.busquedaBean = busquedaBean;
    }

    public CargarDatosBean getCargarDatosBean() {
        return cargarDatosBean;
    }

    public void setCargarDatosBean(CargarDatosBean cargarDatosBean) {
        this.cargarDatosBean = cargarDatosBean;
    }

    public ValidarBean getValidarBean() {
        return validarBean;
    }

    public void setValidarBean(ValidarBean validarBean) {
        this.validarBean = validarBean;
    }

    public boolean isResetearValores() {
        return resetearValores;
    }

    public void setResetearValores(boolean resetearValores) {
        this.resetearValores = resetearValores;
    }

    public Rcd getRcd() {
        return rcd;
    }

    public void setRcd(Rcd rcd) {
        this.rcd = rcd;
    }

    public boolean isEstaEnExpedicion() {
        return estaEnExpedicion;
    }

    public void setEstaEnExpedicion(boolean estaEnExpedicion) {
        this.estaEnExpedicion = estaEnExpedicion;
    }

    public boolean isEstaEnReemplazo() {
        return estaEnReemplazo;
    }

    public void setEstaEnReemplazo(boolean estaEnReemplazo) {
        this.estaEnReemplazo = estaEnReemplazo;
    }

    public Rcd getRcdSeleccionadoBusqueda() {
        return rcdSeleccionadoBusqueda;
    }

    public void setRcdSeleccionadoBusqueda(Rcd rcdSeleccionadoBusqueda) {
        this.rcdSeleccionadoBusqueda = rcdSeleccionadoBusqueda;
    }

    public SircRCD getSircRcdSeleccionadoBusqueda() {
        return sircRcdSeleccionadoBusqueda;
    }

    public void setSircRcdSeleccionadoBusqueda(SircRCD sircRcdSeleccionadoBusqueda) {
        this.sircRcdSeleccionadoBusqueda = sircRcdSeleccionadoBusqueda;
    }

    public String getSerialBusq() {
        return serialBusq;
    }

    public void setSerialBusq(String serialBusq) {
        this.serialBusq = serialBusq;
    }

    public List<Rcd> getRegistrosRCDCoincidentesBusq() {
        return registrosRCDCoincidentesBusq;
    }

    public void setRegistrosRCDCoincidentesBusq(List<Rcd> registrosRCDCoincidentesBusq) {
        this.registrosRCDCoincidentesBusq = registrosRCDCoincidentesBusq;
    }

    public List<SircRCD> getRegistrosSircRCDCoincidentesBusq() {
        return registrosSircRCDCoincidentesBusq;
    }

    public void setRegistrosSircRCDCoincidentesBusq(List<SircRCD> registrosSircRCDCoincidentesBusq) {
        this.registrosSircRCDCoincidentesBusq = registrosSircRCDCoincidentesBusq;
    }

    public boolean isRenderedBuscarFechaInsSerial() {
        return renderedBuscarFechaInsSerial;
    }

    public void setRenderedBuscarFechaInsSerial(boolean renderedBuscarFechaInsSerial) {
        this.renderedBuscarFechaInsSerial = renderedBuscarFechaInsSerial;
    }

    public ObservacionesBean getObservacionesBean() {
        return observacionesBean;
    }

    public void setObservacionesBean(ObservacionesBean observacionesBean) {
        this.observacionesBean = observacionesBean;
    }

    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public int getPestanaActual() {
        return pestanaActual;
    }

    public void setPestanaActual(int pestanaActual) {
        this.pestanaActual = pestanaActual;
    }

    public List<Pais> getPaisList() {
        return paisList;
    }

    public void setPaisList(List<Pais> paisList) {
        this.paisList = paisList;
    }

    public List<Depto> getDepartamentosList() {
        return departamentosList;
    }

    public void setDepartamentosList(List<Depto> departamentosList) {
        this.departamentosList = departamentosList;
    }

    public List<Mpio> getMunicipiosList() {
        return municipiosList;
    }

    public void setMunicipiosList(List<Mpio> municipiosList) {
        this.municipiosList = municipiosList;
    }

    public String getNumDocInscritoNumTomo() {
        return numDocInscritoNumTomo;
    }

    public void setNumDocInscritoNumTomo(String numDocInscritoNumTomo) {
        this.numDocInscritoNumTomo = numDocInscritoNumTomo;
    }

    public String getNumDocInscritoNumFolio() {
        return numDocInscritoNumFolio;
    }

    public void setNumDocInscritoNumFolio(String numDocInscritoNumFolio) {
        this.numDocInscritoNumFolio = numDocInscritoNumFolio;
    }

    public String getNumDocInscritoCodOficina() {
        return numDocInscritoCodOficina;
    }

    public void setNumDocInscritoCodOficina(String numDocInscritoCodOficina) {
        this.numDocInscritoCodOficina = numDocInscritoCodOficina;
    }

    public String getNumDocInscritoTipoRegistro() {
        return numDocInscritoTipoRegistro;
    }

    public void setNumDocInscritoTipoRegistro(String numDocInscritoTipoRegistro) {
        this.numDocInscritoTipoRegistro = numDocInscritoTipoRegistro;
    }

    public List<String> getVerificacionFirmasSeleccionadasList() {
        return verificacionFirmasSeleccionadasList;
    }

    public void setVerificacionFirmasSeleccionadasList(List<String> verificacionFirmasSeleccionadasList) {
        this.verificacionFirmasSeleccionadasList = verificacionFirmasSeleccionadasList;
    }

    public Integer getOpcionPostGrabacion() {
        return opcionPostGrabacion;
    }

    public void setOpcionPostGrabacion(Integer opcionPostGrabacion) {
        this.opcionPostGrabacion = opcionPostGrabacion;
    }

    public List<RegistroCoincidente> getRegistrosCoincidentes() {
        return registrosCoincidentes;
    }

    public void setRegistrosCoincidentes(List<RegistroCoincidente> registrosCoincidentes) {
        this.registrosCoincidentes = registrosCoincidentes;
    }

    public List<TipoDocRCx> getClaseDocumentoEIList() {
        return claseDocumentoEIList;
    }

    public void setClaseDocumentoEIList(List<TipoDocRCx> claseDocumentoEIList) {
        this.claseDocumentoEIList = claseDocumentoEIList;
    }

    public List<TipoDocRCx> getClaseDocumentoEDList() {
        return claseDocumentoEDList;
    }

    public void setClaseDocumentoEDList(List<TipoDocRCx> claseDocumentoEDList) {
        this.claseDocumentoEDList = claseDocumentoEDList;
    }

    public List<TipoDocRCx> getClaseDocumentoT1List() {
        return claseDocumentoT1List;
    }

    public void setClaseDocumentoT1List(List<TipoDocRCx> claseDocumentoT1List) {
        this.claseDocumentoT1List = claseDocumentoT1List;
    }

    public List<TipoDocRCx> getClaseDocumentoT2List() {
        return claseDocumentoT2List;
    }

    public void setClaseDocumentoT2List(List<TipoDocRCx> claseDocumentoT2List) {
        this.claseDocumentoT2List = claseDocumentoT2List;
    }

    public List<TipoAntecedenteRCx> getTipoDocumentoAntecedenteList() {
        return tipoDocumentoAntecedenteList;
    }

    public void setTipoDocumentoAntecedenteList(List<TipoAntecedenteRCx> tipoDocumentoAntecedenteList) {
        this.tipoDocumentoAntecedenteList = tipoDocumentoAntecedenteList;
    }

    public List<TipoDeclaranteJuridicoRCx> getTipoDeclaranteJuridicoList() {
        return tipoDeclaranteJuridicoList;
    }

    public void setTipoDeclaranteJuridicoList(List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoList) {
        this.tipoDeclaranteJuridicoList = tipoDeclaranteJuridicoList;
    }

    public List<Sexo> getSexoList() {
        return sexoList;
    }

    public void setSexoList(List<Sexo> sexoList) {
        this.sexoList = sexoList;
    }

    public TipoDeclaranteJuridicoRCx getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(TipoDeclaranteJuridicoRCx tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    public TipoAntecedenteRCx getTipoDocumentoAntecedente() {
        return tipoDocumentoAntecedente;
    }

    public void setTipoDocumentoAntecedente(TipoAntecedenteRCx tipoDocumentoAntecedente) {
        this.tipoDocumentoAntecedente = tipoDocumentoAntecedente;
    }

    public String getTipoDenunciate() {
        return tipoDenunciate;
    }

    public void setTipoDenunciate(String tipoDenunciate) {
        this.tipoDenunciate = tipoDenunciate;
    }

    public TipoDocRCx getClaseDocumentoInscrito() {
        return claseDocumentoInscrito;
    }

    public void setClaseDocumentoInscrito(TipoDocRCx claseDocumentoInscrito) {
        this.claseDocumentoInscrito = claseDocumentoInscrito;
    }

    public TipoDocRCx getClaseDocumentoDenunciante() {
        return claseDocumentoDenunciante;
    }

    public void setClaseDocumentoDenunciante(TipoDocRCx claseDocumentoDenunciante) {
        this.claseDocumentoDenunciante = claseDocumentoDenunciante;
    }

    public TipoDocRCx getClaseDocumentoTestigo1() {
        return claseDocumentoTestigo1;
    }

    public void setClaseDocumentoTestigo1(TipoDocRCx claseDocumentoTestigo1) {
        this.claseDocumentoTestigo1 = claseDocumentoTestigo1;
    }

    public TipoDocRCx getClaseDocumentoTestigo2() {
        return claseDocumentoTestigo2;
    }

    public void setClaseDocumentoTestigo2(TipoDocRCx claseDocumentoTestigo2) {
        this.claseDocumentoTestigo2 = claseDocumentoTestigo2;
    }

    public boolean isNumDocumentoInscritoRequerido() {
        return numDocumentoInscritoRequerido;
    }

    public void setNumDocumentoInscritoRequerido(boolean numDocumentoInscritoRequerido) {
        this.numDocumentoInscritoRequerido = numDocumentoInscritoRequerido;
    }

    public boolean isNumDocumentoInscritoRendered() {
        return numDocumentoInscritoRendered;
    }

    public void setNumDocumentoInscritoRendered(boolean numDocumentoInscritoRendered) {
        this.numDocumentoInscritoRendered = numDocumentoInscritoRendered;
    }

    public boolean isNumDocumentoDenuncianteRequerido() {
        return numDocumentoDenuncianteRequerido;
    }

    public void setNumDocumentoDenuncianteRequerido(boolean numDocumentoDenuncianteRequerido) {
        this.numDocumentoDenuncianteRequerido = numDocumentoDenuncianteRequerido;
    }

    public boolean isNumDocumentoDenuncianteRendered() {
        return numDocumentoDenuncianteRendered;
    }

    public void setNumDocumentoDenuncianteRendered(boolean numDocumentoDenuncianteRendered) {
        this.numDocumentoDenuncianteRendered = numDocumentoDenuncianteRendered;
    }

    public boolean isNumDocumentoTestigo1Requerido() {
        return numDocumentoTestigo1Requerido;
    }

    public void setNumDocumentoTestigo1Requerido(boolean numDocumentoTestigo1Requerido) {
        this.numDocumentoTestigo1Requerido = numDocumentoTestigo1Requerido;
    }

    public boolean isNumDocumentoTestigo1Rendered() {
        return numDocumentoTestigo1Rendered;
    }

    public void setNumDocumentoTestigo1Rendered(boolean numDocumentoTestigo1Rendered) {
        this.numDocumentoTestigo1Rendered = numDocumentoTestigo1Rendered;
    }

    public boolean isNumDocumentoTestigo2Requerido() {
        return numDocumentoTestigo2Requerido;
    }

    public void setNumDocumentoTestigo2Requerido(boolean numDocumentoTestigo2Requerido) {
        this.numDocumentoTestigo2Requerido = numDocumentoTestigo2Requerido;
    }

    public boolean isNumDocumentoTestigo2Rendered() {
        return numDocumentoTestigo2Rendered;
    }

    public void setNumDocumentoTestigo2Rendered(boolean numDocumentoTestigo2Rendered) {
        this.numDocumentoTestigo2Rendered = numDocumentoTestigo2Rendered;
    }

    public boolean isPersonaNaturalRendered() {
        return personaNaturalRendered;
    }

    public void setPersonaNaturalRendered(boolean personaNaturalRendered) {
        this.personaNaturalRendered = personaNaturalRendered;
    }

    public boolean isDescripcionDocumentoPresentadoRendered() {
        return descripcionDocumentoPresentadoRendered;
    }

    public void setDescripcionDocumentoPresentadoRendered(boolean descripcionDocumentoPresentadoRendered) {
        this.descripcionDocumentoPresentadoRendered = descripcionDocumentoPresentadoRendered;
    }

    public boolean isInformacionAutorizacionJudicialRendered() {
        return informacionAutorizacionJudicialRendered;
    }

    public void setInformacionAutorizacionJudicialRendered(boolean informacionAutorizacionJudicialRendered) {
        this.informacionAutorizacionJudicialRendered = informacionAutorizacionJudicialRendered;
    }

    public boolean isInformacionOrdenJudicialRendered() {
        return informacionOrdenJudicialRendered;
    }

    public void setInformacionOrdenJudicialRendered(boolean informacionOrdenJudicialRendered) {
        this.informacionOrdenJudicialRendered = informacionOrdenJudicialRendered;
    }

    public String getDescripcionDocumentoPresentado() {
        return descripcionDocumentoPresentado;
    }

    public void setDescripcionDocumentoPresentado(String descripcionDocumentoPresentado) {
        this.descripcionDocumentoPresentado = descripcionDocumentoPresentado;
    }

    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }

    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }

    public List<Rcd> getRegistrosRCDCoincidentes() {
        return registrosRCDCoincidentes;
    }

    public void setRegistrosRCDCoincidentes(List<Rcd> registrosRCDCoincidentes) {
        this.registrosRCDCoincidentes = registrosRCDCoincidentes;
    }

    public List<SircRCD> getRegistrosSircRCDCoincidentes() {
        return registrosSircRCDCoincidentes;
    }

    public void setRegistrosSircRCDCoincidentes(List<SircRCD> registrosSircRCDCoincidentes) {
        this.registrosSircRCDCoincidentes = registrosSircRCDCoincidentes;
    }

    public NotasBean getNotasBean() {
        return notasBean;
    }

    public void setNotasBean(NotasBean notasBean) {
        this.notasBean = notasBean;
    }

    public EspecificarOficinaBean getEspecificarOficinaBean() {
        return especificarOficinaBean;
    }

    public void setEspecificarOficinaBean(EspecificarOficinaBean especificarOficinaBean) {
        this.especificarOficinaBean = especificarOficinaBean;
    }

    public boolean isRenderedBuscarRegistrosCoincidentes() {
        return renderedBuscarRegistrosCoincidentes;
    }

    public void setRenderedBuscarRegistrosCoincidentes(boolean renderedBuscarRegistrosCoincidentes) {
        this.renderedBuscarRegistrosCoincidentes = renderedBuscarRegistrosCoincidentes;
    }

    public boolean isRenderedRegistrosAReemplazar() {
        return renderedRegistrosAReemplazar;
    }

    public void setRenderedRegistrosAReemplazar(boolean renderedRegistrosAReemplazar) {
        this.renderedRegistrosAReemplazar = renderedRegistrosAReemplazar;
    }

    public RegistroCoincidente getRegistroCoincidenteSeleccionado() {
        return registroCoincidenteSeleccionado;
    }

    public void setRegistroCoincidenteSeleccionado(RegistroCoincidente registroCoincidenteSeleccionado) {
        this.registroCoincidenteSeleccionado = registroCoincidenteSeleccionado;
    }

    public List<RegistroCoincidente> getRegistrosCoincidentesBusq() {
        return registrosCoincidentesBusq;
    }

    public void setRegistrosCoincidentesBusq(List<RegistroCoincidente> registrosCoincidentesBusq) {
        this.registrosCoincidentesBusq = registrosCoincidentesBusq;
    }

    public boolean isRenderedRegistrosCoincidentes() {
        return renderedRegistrosCoincidentes;
    }

    public void setRenderedRegistrosCoincidentes(boolean renderedRegistrosCoincidentes) {
        this.renderedRegistrosCoincidentes = renderedRegistrosCoincidentes;
    }

    public boolean isRenderedDocumentosImplicados() {
        return renderedDocumentosImplicados;
    }

    public void setRenderedDocumentosImplicados(boolean renderedDocumentosImplicados) {
        this.renderedDocumentosImplicados = renderedDocumentosImplicados;
    }

    public boolean isRenderedDatosImplicados() {
        return renderedDatosImplicados;
    }

    public void setRenderedDatosImplicados(boolean renderedDatosImplicados) {
        this.renderedDatosImplicados = renderedDatosImplicados;
    }

    public boolean isDisabledBuscarBtContinuar() {
        return disabledBuscarBtContinuar;
    }

    public void setDisabledBuscarBtContinuar(boolean disabledBuscarBtContinuar) {
        this.disabledBuscarBtContinuar = disabledBuscarBtContinuar;
    }

    public FechaInvalidaDataModel getFechaInscripcionBusq() {
        return fechaInscripcionBusq;
    }

    public void setFechaInscripcionBusq(FechaInvalidaDataModel fechaInscripcionBusq) {
        this.fechaInscripcionBusq = fechaInscripcionBusq;
    }

    public FechaInvalidaDataModel getFechaDefuncionBusq() {
        return fechaDefuncionBusq;
    }

    public void setFechaDefuncionBusq(FechaInvalidaDataModel fechaDefuncionBusq) {
        this.fechaDefuncionBusq = fechaDefuncionBusq;
    }

    public String getPrimerNombreInscritoBusq() {
        return primerNombreInscritoBusq;
    }

    public void setPrimerNombreInscritoBusq(String primerNombreInscritoBusq) {
        this.primerNombreInscritoBusq = primerNombreInscritoBusq;
    }

    public String getSegundoNombreInscritoBusq() {
        return segundoNombreInscritoBusq;
    }

    public void setSegundoNombreInscritoBusq(String segundoNombreInscritoBusq) {
        this.segundoNombreInscritoBusq = segundoNombreInscritoBusq;
    }

    public String getPrimerApellidoInscritoBusq() {
        return primerApellidoInscritoBusq;
    }

    public void setPrimerApellidoInscritoBusq(String primerApellidoInscritoBusq) {
        this.primerApellidoInscritoBusq = primerApellidoInscritoBusq;
    }

    public String getSegundoApellidoInscritoBusq() {
        return segundoApellidoInscritoBusq;
    }

    public void setSegundoApellidoInscritoBusq(String segundoApellidoInscritoBusq) {
        this.segundoApellidoInscritoBusq = segundoApellidoInscritoBusq;
    }

    public Sexo getSexoInscritoBusq() {
        return sexoInscritoBusq;
    }

    public void setSexoInscritoBusq(Sexo sexoInscritoBusq) {
        this.sexoInscritoBusq = sexoInscritoBusq;
    }

    public String getNafsPrimerApellido() {
        return nafsPrimerApellido;
    }

    public void setNafsPrimerApellido(String nafsPrimerApellido) {
        this.nafsPrimerApellido = nafsPrimerApellido;
    }

    public String getNafsSegundoApellido() {
        return nafsSegundoApellido;
    }

    public void setNafsSegundoApellido(String nafsSegundoApellido) {
        this.nafsSegundoApellido = nafsSegundoApellido;
    }

    public String getNafsPrimerNombre() {
        return nafsPrimerNombre;
    }

    public void setNafsPrimerNombre(String nafsPrimerNombre) {
        this.nafsPrimerNombre = nafsPrimerNombre;
    }

    public String getNafsSegundoNombre() {
        return nafsSegundoNombre;
    }

    public void setNafsSegundoNombre(String nafsSegundoNombre) {
        this.nafsSegundoNombre = nafsSegundoNombre;
    }

    public Sexo getNafsSexo() {
        return nafsSexo;
    }

    public void setNafsSexo(Sexo nafsSexo) {
        this.nafsSexo = nafsSexo;
    }

    public boolean isRenderedOpcionPostGrabacion() {
        return renderedOpcionPostGrabacion;
    }

    public void setRenderedOpcionPostGrabacion(boolean renderedOpcionPostGrabacion) {
        this.renderedOpcionPostGrabacion = renderedOpcionPostGrabacion;
    }

    public FechaInvalidaDataModel getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(FechaInvalidaDataModel fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public FechaInvalidaDataModel getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(FechaInvalidaDataModel fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public FechaInvalidaDataModel getFechaSentencia() {
        return fechaSentencia;
    }

    public void setFechaSentencia(FechaInvalidaDataModel fechaSentencia) {
        this.fechaSentencia = fechaSentencia;
    }

    public String getIMPLICADO_EL_INSCRITO() {
        return IMPLICADO_EL_INSCRITO;
    }

    public String getIMPLICADO_EL_DENUNCIANTE() {
        return IMPLICADO_EL_DENUNCIANTE;
    }

    public String getIMPLICADO_EL_TESTIGO() {
        return IMPLICADO_EL_TESTIGO;
    }

    public String getIMPLICADO_EL_TESTIGO2() {
        return IMPLICADO_EL_TESTIGO2;
    }

    public String getESTADO_AUTORIZADO() {
        return ESTADO_AUTORIZADO;
    }

    public String getESTADO_CONFIRMACION_GRABADO() {
        return ESTADO_CONFIRMACION_GRABADO;
    }

    public String getESTADO_GRABADO() {
        return ESTADO_GRABADO;
    }

    public String getESTADO_INVALIDO() {
        return ESTADO_INVALIDO;
    }

    public String getTIPO_EVENTO_POSTGRABACION_INSCRIPCION() {
        return TIPO_EVENTO_POSTGRABACION_INSCRIPCION;
    }

    public String getTIPO_EVENTO_POSTGRABACION_REEMPLAZO() {
        return TIPO_EVENTO_POSTGRABACION_REEMPLAZO;
    }

    public String getTIPO_DOCUMENTO_CEDULA() {
        return TIPO_DOCUMENTO_CEDULA;
    }

    public String getTIPO_DOCUMENTO_TARJETA_IDENTIDAD() {
        return TIPO_DOCUMENTO_TARJETA_IDENTIDAD;
    }

    public String getTIPO_DOCUMENTO_SIN_INFORMACION() {
        return TIPO_DOCUMENTO_SIN_INFORMACION;
    }

    public String getTIPO_DOCUMENTO_SIN_TESTIGO() {
        return TIPO_DOCUMENTO_SIN_TESTIGO;
    }

    public String getTIPO_DOCUMENTO_REGISTRO_CIVIL() {
        return TIPO_DOCUMENTO_REGISTRO_CIVIL;
    }

    public String getTIPO_DOCUMENTO_TOMO_FOLIO() {
        return TIPO_DOCUMENTO_TOMO_FOLIO;
    }

    public String getSEXO_FEMENINO() {
        return SEXO_FEMENINO;
    }

    public String getTIPO_REGISTRO_DEFUNCION() {
        return TIPO_REGISTRO_DEFUNCION;
    }

    public String getTIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL() {
        return TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL;
    }

    public String getTIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL() {
        return TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL;
    }

    public String getTIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL() {
        return TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL;
    }

    public String getSEXO_MASCULINO() {
        return SEXO_MASCULINO;
    }

    public String getSEXO_VACIO() {
        return SEXO_VACIO;
    }
    
    public String getMensajeDobleIscripcion() {
        return mensajeDobleIscripcion;
    }

    public void setMensajeDobleIscripcion(String mensajeDobleIscripcion) {
        this.mensajeDobleIscripcion = mensajeDobleIscripcion;
    }

    // </editor-fold>

    // Adicion por HU-69, Nitolo Inicia
    public boolean isInformacionNombreCargoFuncionarioMedicoRendered() {
        return informacionNombreCargoFuncionarioMedicoRendered;
    }

    public void setInformacionNombreCargoFuncionarioMedicoRendered(boolean informacionNombreCargoFuncionarioMedicoRendered) {
        this.informacionNombreCargoFuncionarioMedicoRendered = informacionNombreCargoFuncionarioMedicoRendered;
    }
    // Adicion por HU-69, Nitolo Finaliza
}
