package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.dto.TiposDocRCxDTO;
import co.gov.rnec.srcw.business.nacimiento.CtrlReemplazoSerialRCN;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getConfigProperty;
import co.gov.rnec.srcw.dataaccess.dao.ITipoAntecedenteRCx;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.TipoAntecedenteRCxDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoDocRCxDao;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.RcnParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import org.apache.commons.lang.StringUtils;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;
import org.primefaces.model.StreamedContent;
import co.gov.rnec.srcw.dataaccess.dao.ParametrizacionSexoDAO;
import co.gov.rnec.srcw.model.ParametrizacionSexo;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * ManageBean para Reemplazo de Registro Civil de Nacimiento.
 * 
 * <p> Diseñado para manejar la lógica de negocio asociada con el reemplazo de serial RCN,
 *  en un contexto de gestión de registros civiles.</p>
 * <p>Creado por la HU-85</p> 
 * 
 * @author David Santana - Nitolo - 2023/10/30.
 */
@ViewScoped
@ManagedBean(name = "ManageBeanReemplazoRCN")
public class ManageBeanReemplazoRCN extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(ManageBeanReemplazoRCN.class.getName());
    
    /**
     * Variable que almacena el valor de la tabla RCN
     */
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    
    /**
     * Variable que almacena el valor de la columna de estado rcx
     */
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));
    
    /**
     * Variable que permite acceso a los mensajes globales
     */
    private static final ResourceBundle MENSAJES_GENERALES = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    
    /**
     * Variable que almacena el tipo de registro
     */
    private static final String TIPO_REGISTRO_RCN = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    
    /**
     * Variable de texto de boton continuar grabación
     */
    private String CONTINUAR_GRAB_GUARDAR_TEXTO = MENSAJES_GENERALES.getString("label.boton.continuar.grabar");

    /**
     * Variable de texto de boton siguiente
     */
    private String SIGUIENTE_TEXTO = MENSAJES_GENERALES.getString("boton.siguiente");

    /**
     * Variable de codigo de propiedades del libro de varios
     */
    private Integer CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));

    /**
     * Variable entera que almacena la longitud del serial
     */
    private final int LONGITUD_SERIAL_SIRC = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
    
    /**
     * Variable que almacena el tipo de campo numerico
     */
    private String TIPO_CAMPO_NUMERICO = "number";
    
    /**
     * Variable que almacena el tipo de campo texto
     */
    private String TIPO_CAMPO_TEXTO = "text";
    
    /**
     * Codigo del tipo de documento cedula "CC" 
     */
    private static final String COD_TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    
    /**
     * Codigo de tipo de documento tarjeta de identidad "TI"
     */
    private static final String COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    
    /**
     * Codigo del tipo de registo civil de nacimiento "RCN" 
     */
    private static final String COD_TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    
    /**
     * Codigo de tipo de documento sin información "SI"
     */
    private static final String COD_TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    
    /**
     * Nombre de documento sin información para RCN
     * Creado por la HU-86
     */
    private static final String SIN_INFORMACION_RCN = PropertyGetter.getConfigProperty("SIN_INFORMACION_RCN");
    
    /**
     * Codigo de tipo de documento cedula de cuidadania "CC"
     */
    private static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    
     /**
     * Nombre de documento de cedula de cuidadania para RCN
     * Creado por la HU-86
     */
    private static final String CEDULA_RCN = PropertyGetter.getConfigProperty("CEDULA_RCN");
    
    /**
     * Codigo de tipo de documento tarjeta de identidad "TI"
     */
    private static final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    
    /**
     * Nombre de documento de tarjeta de identidad para RCN
     * Creado por la HU-86
     */
    private static final String TARJETA_IDENTIDAD_RCN = PropertyGetter.getConfigProperty("TARJETA_IDENTIDAD_RCN");
    
    /**
     * Codigo de tipo de documento pasaporte "pp"
     */
    private static final String PASAPORTE = PropertyGetter.getConfigProperty("PASAPORTE");
    
    /**
     * Codigo de tipo de documento sin testigo "ST"
     */
    private static final String COD_TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    
    /**
     * contiene el codigo del implicado "EI"
     */
    private static final String COD_IMPLICADO_EL_IMPLICADO = PropertyGetter.getConfigProperty("IMPLICADO_EL_IMPLICADO");
    
    /**
     * Objeto de presentación que representa los tipos de denunciante.
     */
    private List<SelectItem> tipoDenunciantes;
    
    /**
     * Objeto de presentación que representa los motivos de reemplazo
     */
    private List<TipoAntecedenteNotaRCx> motivosReemplazo;

    /**
     * Objeto de presentación que representa los tipos de documentos de
     * antecedente
     */
    private List<TipoDocAntecedente> tipoDocAntecedente;

    /**
     * Objeto de presentación que representa los tipos de antecedentes
     */
    private List<TipoAntecedenteRCx> antecedentesDocs;

    /**
     * Objeto de presentación que representa los motivos de reemplazo
     * seleccionados
     */
    private List<Notas> motivos;

    /**
     * Objeto de presentación que representa las notas que tiene el registro
     */
    private List<Notas> notasRRCN;

    /**
     * Objeto de presentación que representa los codigos de los motivos
     * seleccionados
     */
    private List<Integer> motivosReemplazoSelected;

    /**
     * Objeto de presentación que representa los grupos sanguineos
     */
    private List<GrupoSang> listadoGrupoSanguineo;

    /**
     * Objeto de presentación que representa el factor RH de los grupos
     * sanguineos
     */
    private List<GrupoSang> listadoFactorSanguineo;

    /**
     * Objeto de presentación que representa los paises
     */
    private List<Pais> listadoPais;
    /**
     * Objeto de presentación que representa los departamentos
     */
    private List<Depto> listadoDepartamentos;

    /**
     * Objeto de presentación que representa los municipios
     */
    private List<Mpio> listadoMunicipios;

    /**
     * Objeto de presentación que representa los corregimientos
     */
    private List<Correg> listadoCorregimiento;

    /**
     * Objeto de presentación que representa los tipos de filacion
     */
    private List<TipoFiliacion> listadoTipoFilacion;

    /**
     * Objeto de presentación que representa los tipos de documentos para la
     * madre del inscrito
     */
    private List<TipoDocRCx> tiposDocumentosMadre;

    /**
     * Objeto de presentación que representa los tipos de documentos para el
     * padre del inscrito
     */
    private List<TipoDocRCx> tiposDocumentosPadre;

    /**
     * Objeto de presentación que representa los tipos de declarante
     */
    private List<TipoDeclaranteJuridico> declaranteJuridicoRRCN;

    /**
     * Objeto de presentación que representa los tipos de documento para el
     * testigo uno
     */
    private List<TipoDocRCx> tiposDocumentosTestigoUno;

    /**
     * Objeto de presentación que representa los tipos de documento para el
     * testigo Dos
     */
    private List<TipoDocRCx> tiposDocumentosTestigoDos;

    /**
     * Objeto de presentación que representa los tipos de declarante juridico
     */
    private List<TipoDeclaranteJuridicoRCx> listadoDeclarantesJuridicos;

    /**
     * Objeto de presentación que representa los tipos de documento del
     * declarante
     */
    private List<TipoDocRCx> tiposDocumentosDeclarante;

    /**
     * Objeto de presentación que representa las notas a visualizar en el
     * borrador
     */
    private List<Notas> notas;

    /**
     * Instancia de Fachada de negocio para RCN.
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * Objeto de ayudante para cargar las listas de tipos de documentos
     */
    private List<TiposDocRCxDTO> listadoDocumentosFormulario;

    /**
     * Vector que almacena los tipos de particula al realizar un cambio
     */
    private final String[] cambiosParticula = new String[2];

    /**
     * Descripción impresión exitosa
     */
    private String impresionExitosa;

    /**
     * opcion de seleccionada en firma digital
     */
    private String opcionSelecionadaFirmaDigital;

    /**
     * Descripción del tipo de documento de antecedente
     */
    private String descripcionAntecedente;

    /**
     * Descripción del tipo de pestaña actual a presentar
     */
    private String pestaniaActual;

    /**
     * Descripción del tipo de pestaña proxima a presentar
     */
    private String pestaniaProxima;

    /**
     * Almacena valor de serial a reemplazar
     */
    private String serialAReemplazarRCN;

    /**
     * Almacena valor de operacion actual
     */
    private String operacion = "";

    /**
     * Almacena la descripción de notas del reemplazo
     */
    private String notasReemplazoRCN;

    /**
     * Descripción del tipo de documento seleccionado
     */
    private String tipoDocSeleccionado;

    /**
     * Almacena valor de hora actual
     */
    private String horaActualRRCN;

    /**
     * Almacena valor de fecha de inscripcion del registro
     */
    private String fechaInscripcionRCN;

    /**
     * Almacena valor de la edad de padres
     */
    private String edadPadresRCN;

    /**
     * Almacena indicador para cambio de apellidos
     */
    private String cambiarApellidos;

    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento de
     * testigo uno
     */
    private String tipoInputNumeroDocTestigoUno;

    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento de
     * testigo dos
     */
    private String tipoInputNumeroDocTestigoDos;

    /**
     * Almacena valor auxiliar de la pestaña a utilizar
     */
    private String pestania;

    /**
     * Almacena valor de hora de nacimiento del inscrito
     */
    private String horaNacimientoRRCN;

    /**
     * Almacena valor de hora de nacimiento del inscrito
     */
    private String descripcionDeclarante;

    /**
     * Almacena valor del texto a visualizar en el boton de siguiente
     */
    private String textoBotonSiguiente;

    /**
     * Almacena valor del acceso al boton siguiente
     */
    private String teclaAccesoBotonSiguiente;
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento de la
     * madre del inscrito
     */
    private String tipoInputNumeroDocMadre;

    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento de padre
     * del inscrito
     */
    private String tipoInputNumeroDocPadre;
    
    /**
     * Almacena expresión regular sin numeros
     */
    private String expresionRegularSinNumeros;

    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * declarante
     */
    private String tipoInputNumeroDocDeclarante;

    /**
     * Almacena valor del tipo de registro para la impresión
     */
    private String tipoRegistroImpresion;

    /**
     * Almacena valor del boton cancelar
     */
    private String cancelarMensaje;

    /**
     * Instancia el llamado al controlador CtrlReemplazoSerialRCN
     */
    private CtrlReemplazoSerialRCN reemplazoRCNServicio;

    /**
     * Instancia el llamado al objeto RCN el cual contendra los datos antiguos
     * del registro
     */
    private Rcn oldRcn;

    /**
     * Instancia el llamado al objeto RCN el cual contendra los datos nuevos del
     * registro
     */
    private Rcn rcn = null;

    /**
     * controlGeneral que almacena una instancia a la clase VCRCGeneral, usada
     * para realizar consultas de listas.
     */
    private VCRCGeneral controlGeneral;

    /**
     * objeto que almacena los datos encontrados en SircRCNNuip
     */
    private Object objetoRRCN;

    /**
     * objeto que almacena los datos encontrados en Sirc utilizado para realizar
     * validaciones
     */
    private Object resultadoSession;

    /**
     * objeto que almacena el tipo de sangre del inscrito ustilizado para
     * realizar validación del mismo
     */
    private GrupoSang sangreInscrito;
    
    /**
     * Valriable que permite agregar formatos a fechas
     */
    private DateTimeFormatter formatter;
    
    /**
     * Valriable que almacena los datos de la oficina completa
     */
    private OficinaCompletoDTO datosOficina;
    
    /**
     * Valriable que almacena los datos de la oficina 
     */
    private Oficina oficina;
    
    /**
     * Valriable que almacena los datos del usuario de session
     */
    private SgrUsuario usuarioSes;
    
    /**
     * Valriable que permite acceso a la clase LibroVariosService
     */
    private LibroVariosService libroVariosService;

    /**
     * Almacena la fecha de inscripcion del registro
     */
    private Date fechaInscripcionReemplazo;

    /**
     * Almacena la fecha de nacimiento del inscrito
     */
    private Date fechaNacimientoRRCN;

    /**
     * Almacena el valor de la pestaña actual mostrada en la vista
     */
    private int numeroActual;

    /**
     * Almacena el valor total de pestañas a mostrar
     */
    private int numeroPestanias;

    /**
     * Almacena la cantidad de caracteres total de las notas
     */
    private int sizeNota;

    /**
     * utilizado para realizar verificación de datos encontrados en Sirc web
     */
    private boolean sircwebRegistro;

    /**
     * utilizado para realizar verificación de datos encontrados en Sirc
     */
    private boolean sircRegistro;

    /**
     * utilizado para realizar verificación de datos encontrados en Sirc
     */
    private boolean activaLibroVarios;

    /**
     * utilizado para validar el reconociemiento parterno del inscrito
     */
    private boolean reconocimientoPaternoRRCN;

    /**
     * utilizado para habilitar o deshabilitar campos del declarante
     */
    private boolean deshabilitaCamposDeclarante;

    /**
     * utilizado para habilitar o deshabilitar panel declarante juridico
     */
    private boolean denuncianteJuridico;

    /**
     * utilizado para habilitar o deshabilitar panel declarante natural
     */
    private boolean denuncianteNatural;

    /**
     * utilizado para habilitar o deshabilitar el tipo de documento del
     * declarante
     */
    private boolean bloquearTipoDocDeclarante;

    /**
     * utilizado para habilitar o deshabilitar campos de testigos
     */
    private boolean deshabilitaCamposTestigos;

    /**
     * utilizado para habilitar o deshabilitar campo de numero de documento del
     * inscrito
     */
    private boolean bloquearNumeroDocumetoInscrito;

    /**
     * utilizado para validar busqueda de registro
     */
    private boolean verificacion;

    /**
     * utilizado para habilitar o deshabilitar el panel de docemneto de
     * antecedente de la pestaña busqueda
     */
    private boolean verificacionPanelDocumentoAntecedente;

    /**
     * utilizado para verificar si los datos de la madre del inscrito son
     * requeridos
     */
    private boolean requeridoDatosMadre;

    /**
     * utilizado para verificar si los datos del padre del inscrito son
     * requeridos
     */
    private boolean requeridoDatosPadre;

    /**
     * utilizado mostrar el boton de intercambiar apellidos
     */
    private boolean mostrarBotonIntercambiarApellidos;

    /**
     * utilizado para volver requerido el segundo apellido de la madre cuando
     * tiene particula
     */
    private boolean segundoApellMadreRequerido;

    /**
     * utilizado para bloquear campos de reconocimiento paterno
     */
    private boolean bloqueoReconocimientoPaterno;

    /**
     * utilizado para bloquear campo funcionario de reconocimiento paterno
     */
    private boolean bloquearFuncionarioReconocimiento;

    /**
     * utilizado para mostrar las demas pestañas al momento de encontrar el
     * registro
     */
    private boolean mostrarPestanias;

    /**
     * utilizado validar y mostrar mensajes al realizar la busqueda del registro
     */
    private boolean validacionMensajesBusqueda;

    /**
     * utilizado validar y mostrar mensajes al realizar la busqueda del registro
     */
    private boolean volverBuscarRegistro;

    /**
     * utilizado para volver requerido el segundo apellido del inscrito cuando
     * tiene particula
     */
    private boolean segundoApellInscritroRequerido;

    /**
     * utilizado mostrar dialogo de confirmacion al imprimir el borrador
     */
    private boolean mostrarConfirmacionImprimirBorrador;

    /**
     * utilizado continuar a la pestaña de Oficina de Inscrito
     */
    private boolean continuarPestanaOficinaRegistro;

    /**
     * utilizado para cuando se realiza asignacion de NUIP
     */
    private boolean asignarNUIP;

    /**
     * utilizado para reconocer cuando se ha realizado el intercambio de
     * apellidos del inscrito
     */
    private boolean intercambioApellido = false;

    /**
     * utilizado para grabar el registro con o sin particula
     */
    private boolean grabarParticula = true;

    /**
     * utilizado para posponer el libro de varios
     */
    private boolean posponerLibroVarios;

    /**
     * bandera para habilitar y deshabilitar
     */
    private boolean continuarGrabar;
    /**
     * bandera para habilitar y deshabilitar la calse de documento de los
     * testigos
     */
    private boolean habilitaListaClaseDocumentoTestigos;
    /**
     * bandera para deshabilitar dialogos despues de grabar
     */
    private boolean mostrarPrimerDialogoGrabacion;
    /**
     * bandera para deshabilitar dialogos despues de grabar
     */
    private boolean mostrarSegundoDialogoGrabacion;
    
    /**
      * Habilita campos de pestaña de búsqueda.
      */
    private boolean bloquearSerialfechaBusqueda;
    
    /**
      * Habilita busqueda de registro de pestaña de búsqueda.
      */
    private boolean faseDos;
    
    /**
      * bandera para los datos requeridos de libro de varios.
      */
    private boolean informacionLibroVariosRequerido;

    /**
      * Variable para resetear el tipo de documento de los testigos.
      */
    private ClaseDoc claseDocumentoTestigo;
    
    /**
     * ManagedBeanProperty que almacena una instancia a la clase
     * BorradorRcnBean, usada para mostrar el PDF del registro.
     */
    @ManagedProperty("#{borradorRcnBean}")
    private BorradorRcnBean borradorRcnBean;
    
    /**
     * ManagedBeanRcnListas que almacena una instancia a la clase
     * ManagedBeanRcnListas, usada para cargar las listas del registro.
     */
    @ManagedProperty("#{managedBeanRcnListas}")
    private ManagedBeanRcnListas managedBeanRcnListas;

    /**
     * Objeto que almacena la información relacionada al formulario de
     * libro de varios.
     */
    @ManagedProperty("#{libroVariosDTO}")
    private LibroVariosDTO libroVariosDTO;
    
    /**
     * Dao para manejo de consultas y transacciones de la tabla
     * TipoAntecedenteRCx
     */
    protected ITipoAntecedenteRCx tipoAntecedenteRCxDao;
    
    /**
     * Muestra el los controles de confirmación de impresión de borrador para la
     * funcionalidad de Edición de Seriales.
     * Creado por la HU-86
     */
    private Boolean mostrarConfirmacionImprimirBorradorEdicion;
    
    /**
     * Contiene los tipos de documentos de la visual.
     * Creado por la HU-86
     */
    private HashMap<Object, Object> tiposDocumentos;
    
    /**
     * Almacena codigo de la nota adopcion
     * Creado por la HU-86
     */
    private final int NOTA_ADOPCION = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_ADOPCION"));
    
    /**
     * Almacena codigo de la nota coree
     * Creado por la HU-86
     */
    private final int NOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO"));
    
    /**
     * Bandera para validar los campos requeridos de la pestaña declarante.
     */
    private boolean requeridoCamposDeclarante;
    /**
     * Inicializar variables necesarias para el formulario RCN.
     */
    @PostConstruct
    public void iniciarVariables() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            this.setTipoRegistroImpresion(MENSAJES_GENERALES.getString("tiporc.label.rcn"));
            String particulaBase = (String) sessionMap.get("particula-sv");
            oficina = (Oficina) sessionMap.get("oficina");
            usuarioSes = (SgrUsuario) sessionMap.get("usuario");
            reemplazoRCNServicio = new CtrlReemplazoSerialRCN(particulaBase, oficina, usuarioSes.getLogin());
            //HU-86 Inicio.
            JpaGenericController<FormularioEvento> daoFrmEvento = new JpaGenericController<FormularioEvento>(FormularioEvento.class);
            FormularioEvento frmEvento = daoFrmEvento.find("FormularioEvento.findTipoRCEnvento",
                    new String[]{"tipoRC", "codTipoEventoRCx"},
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            String item = frmEvento.getIdItem().toString();
            reemplazoRCNServicio.setItemReemplazoRcn(Integer.parseInt(item));
            consultarListadoPaises();
            daoRcn = new JpaGenericController<Rcn>(Rcn.class);
            //HU-86 Fin.
            rcn = new Rcn();
            rcn.setUsuario(usuarioSes.getLogin());
            rcn.setIpUsuario(super.getIpClient());
            consultarTiposDocumento(usuarioSes);
            verificacion = false;
            volverBuscarRegistro = true;
            cargarOficina();
            this.tipoDenunciantes = new ArrayList<>();
            this.getTipoDenunciantes().add(
                    new SelectItem(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"),
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.juridico")));
            this.getTipoDenunciantes().add(
                    new SelectItem(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"),
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.natural")));
            mostrarPestanias = false;
            verificacionPanelDocumentoAntecedente = false;
            this.mostrarConfirmacionImprimirBorrador = false;
            this.impresionExitosa = null;
            GrupoSang grp = new GrupoSang(null, null);
            rcn.setGrupoSang(grp);
            sangreInscrito = new GrupoSang(new GrupoSangPK());
            bloquearFuncionarioReconocimiento = false;
            bloqueoReconocimientoPaterno = false;
            expresionRegularSinNumeros = PropertyGetter.getConfigProperty("EXPRESION_REGULAR_SIN_NUMEROS");
            this.setSegundoApellInscritroRequerido(false);
            this.setSegundoApellMadreRequerido(false);
            this.numeroActual = 1;
            this.numeroPestanias = 1;
            this.validacionMensajesBusqueda = false;
            this.textoBotonSiguiente = SIGUIENTE_TEXTO;
            consultarJuridico();
            this.setTeclaAccesoBotonSiguiente("S");
            this.continuarPestanaOficinaRegistro = false;
            this.asignarNUIP = false;
            this.setPosponerLibroVarios(false);
            this.libroVariosDTO = new LibroVariosDTO();
            //Configuración de variables asociadas al libro de varios.
            this.libroVariosService = new LibroVariosService();
            this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
            this.libroVariosDTO.setTienePerfilRcx(true);
            this.libroVariosDTO.setProcesoFinalizado(false);
            this.libroVariosDTO.setTipoRegistro(TIPO_REGISTRO_RCN);
            this.activaLibroVarios = false;
            this.cancelarMensaje = MENSAJES_GENERALES.getString("alert.salida");
            notas = new ArrayList<>();
            setContinuarGrabar((Boolean) false);
            setMostrarPrimerDialogoGrabacion(true);
            this.bloquearNumeroDocumetoInscrito = false;
            this.bloquearSerialfechaBusqueda = false;
            this.tipoAntecedenteRCxDao = new TipoAntecedenteRCxDao();
            antecedentesDocs = tipoAntecedenteRCxDao.traerPorRcYEvento(TIPO_REGISTRO_RCN, PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"));
            this.faseDos = false;
            this.setInformacionLibroVariosRequerido(false);
            //HU-86 Inicio.
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            tiposDocumentos = new HashMap<>();
            tiposDocumentos.put(CEDULA_RCN,COD_TIPO_DOCUMENTO_CEDULA);
            tiposDocumentos.put(SIN_INFORMACION_RCN,COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
            tiposDocumentos.put(TARJETA_IDENTIDAD_RCN,COD_TIPO_DOCUMENTO_SIN_INFORMACION);
            this.requeridoCamposDeclarante = false;
            //HU-86 Fin.
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Verificación del registro a realizar el reemplazo, realiza el
     * cargue de datos de datos del registro encontrado
     */
    public void verificarPeticionReemplazoRCN() {
        boolean alerta = false;
        if (this.serialAReemplazarRCN == null) {
            alerta = true;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rrcn.alert.serial", FacesMessage.SEVERITY_ERROR, "");
            reemplazoRCNServicio.getContexto().execute("goToTop();");
        }
        if (this.fechaInscripcionReemplazo == null) {
            alerta = true;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "rrcn.alert.fchinscripcion", FacesMessage.SEVERITY_ERROR, "");
            reemplazoRCNServicio.getContexto().execute("goToTop();");
        }

        if (alerta == false) {
            this.controlGeneral = new VCRCGeneral();
            tipoDocAntecedente = controlGeneral.getListadoDocAntecedentesRCx(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()));
            motivos = new ArrayList<Notas>();
            daoRcn = new JpaGenericController<Rcn>(Rcn.class);
            sircwebRegistro = false;
            sircRegistro = false;
            boolean consultaBD = true;
            boolean errorEstados = false;
            boolean error = false;

            try {
                String serial = String.valueOf(serialAReemplazarRCN);
                Rcn registroRCN = daoRcn.find("Rcn.findBySerialFecha", new String[]{"serial", "fechaInscripcion"}, serial, fechaInscripcionReemplazo);
                String estadoProceso = "";

                if (registroRCN != null) {
                    estadoProceso = registroRCN.getEstadoProceso().getDescripcion().trim();
                    consultaBD = false;
                    sircwebRegistro = true;

                } else {
                    consultaBD = false;
                }
                if (consultaBD == true) {

                } else {
                    if (!error) {

                        Object resultado = reemplazoRCNServicio.validarDatosReemplazoRCN(serial, fechaInscripcionReemplazo, Integer.parseInt(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn())));
                        if (resultado != null || "" == resultado) {
                            boolean estadosValidos = false;
                            String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                            String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                            String estadoValidoSRCW = PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");
                            String estadoReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                            String estadoAnomaloReemplazadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

                            if (resultado instanceof SircRCNNip) {
                                SircRCNNip sircRCNNip = (SircRCNNip) resultado;
                                if (sircRCNNip.getEstado().equals(estadoValido) || sircRCNNip.getEstado().equals(estadoAnomaloValido)
                                        || sircRCNNip.getEstado().equals(estadoReemplazadoValido) || sircRCNNip.getEstado().equals(estadoAnomaloReemplazadoValido)) {
                                    estadosValidos = true;
                                    sircRegistro = true;
                                }
                            } else if (resultado instanceof SircRCNNuip) {
                                SircRCNNuip sircRCNNuip = (SircRCNNuip) resultado;
                                if (sircRCNNuip.getEstado().equals(estadoValido) || sircRCNNuip.getEstado().equals(estadoAnomaloValido)
                                        || sircRCNNuip.getEstado().equals(estadoReemplazadoValido) || sircRCNNuip.getEstado().equals(estadoAnomaloReemplazadoValido)) {
                                    estadosValidos = true;
                                    sircRegistro = true;
                                }
                            } else if (resultado instanceof Rcn) {
                                Rcn rcn = (Rcn) resultado;
                                estadoProceso = rcn.getEstadoProceso().getCodEstados();
                                if (!(estadoProceso.equals(estadoValidoSRCW))) {
                                    estadoProceso = rcn.getEstadoProceso().getDescripcion();
                                    String mensajeSircWeb = PropertyGetter.getLanguegeProperty("prercn.error.estadoNoII");
                                    mensajeSircWeb = mensajeSircWeb.replace("{0}", estadoProceso);
                                    reemplazoRCNServicio.setMensajeError(reemplazoRCNServicio.getMensajeError() + mensajeSircWeb);

                                } else {
                                    estadosValidos = true;
                                    sircRegistro = true;
                                }
                            }
                            if (estadosValidos == true) {
                                if (operacion == null || !operacion.equals("V")) {
                                    controlGeneral = new VCRCGeneral();
                                    operacion = "V";
                                    numeroPestanias = 9;
                                    validacionMensajesBusqueda = true;
                                    mostrarPestanias = true;
                                    volverBuscarRegistro = false;
                                    this.objetoRRCN = resultado;
                                    notasReemplazoRCN = controlGeneral.getNotasFormulario(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()));
                                    tipoDocAntecedente = controlGeneral.getListadoDocAntecedentesRCx(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()));
                                    verificacionPanelDocumentoAntecedente = true;
                                } else if (operacion != null && operacion.equals("V")) {
                                    this.resultadoSession = this.objetoRRCN;
                                    boolean iguales = true;
                                    if (resultadoSession != null) {
                                        if ((resultadoSession instanceof SircRCNNip || resultadoSession instanceof SircRCNNuip)
                                                && !resultadoSession.equals(resultado)) {
                                            iguales = false;
                                        } else if (resultadoSession instanceof Rcn && !((Rcn) resultadoSession).igualSerialFechaInscripcion(resultado)) {
                                            iguales = false;
                                        }
                                    }

                                    if (!iguales) {
                                        error = true;

                                        MessageFormat formatter = new MessageFormat("");
                                        formatter.setLocale(reemplazoRCNServicio.getCurrentLocale());

                                        Object[] argumentosMensaje = {
                                            serial,
                                            fechaInscripcionReemplazo,
                                            ((Rcn) resultadoSession).getSerial(),
                                            ((Rcn) resultadoSession).getFechaInscripcion() != null
                                            ? DateOperations.getFechaFormateada(((Rcn) resultadoSession).getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                            : ""
                                        };

                                        formatter.applyPattern(MENSAJES_GENERALES.getString("rrcn.val.serial.invalido"));

                                        if (resultadoSession instanceof SircRCNNip) {
                                            SircRCNNip sircRCNNip = (SircRCNNip) resultadoSession;
                                            argumentosMensaje[0] = sircRCNNip.getSerial() != null ? sircRCNNip.getSerial() : "";
                                            argumentosMensaje[1] = sircRCNNip.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                        } else if (resultadoSession instanceof SircRCNNuip) {
                                            SircRCNNuip sircRCNNuip = (SircRCNNuip) resultadoSession;
                                            argumentosMensaje[0] = sircRCNNuip.getSerial() != null ? sircRCNNuip.getSerial() : "";
                                            argumentosMensaje[1] = sircRCNNuip.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                        } else if (resultadoSession instanceof Rcn) {
                                            Rcn rcn = (Rcn) resultadoSession;
                                            argumentosMensaje[0] = rcn.getSerial() != null ? rcn.getSerial() : "";
                                            argumentosMensaje[1] = rcn.getFechaInscripcion() != null
                                                    ? DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                        }

                                        reemplazoRCNServicio.setMensajeError(reemplazoRCNServicio.getMensajeError() + formatter.format(argumentosMensaje));
                                    } else {
                                        if (resultado instanceof Rcn) {
                                            oldRcn = (Rcn) resultado;
                                            rcn = new Rcn(oldRcn);
                                            rcn.setIdRCN(null);
                                            rcn.setEstadoProceso(null);
                                            rcn.setFechaYHoraGrabacion(null);
                                            rcn.setIpUsuario(null);
                                            rcn.setUsuario(null);
                                            reemplazoRCNServicio.setTipoDatoRRCN(Rcn.class.getSimpleName());
                                        } else {
                                            if (resultado instanceof SircRCNNuip) {
                                                rcn = new Rcn((SircRCNNuip) resultado);

                                                reemplazoRCNServicio.setTipoDatoRRCN(SircRCNNuip.class.getSimpleName());
                                            } else if (resultado instanceof SircRCNNip) {
                                                rcn = new Rcn((SircRCNNip) resultado);

                                                reemplazoRCNServicio.setTipoDatoRRCN(SircRCNNip.class.getSimpleName());
                                            }
                                            rcn.setIdRCN(null);
                                            rcn.setEstadoProceso(null);
                                            rcn.setFechaYHoraGrabacion(null);
                                            rcn.setIpUsuario(null);
                                            rcn.setUsuario(null);
                                            if (resultado instanceof SircRCNNuip) {
                                                this.setRcn(RcnParser.sircRcnToRcn((SircRCNNuip) resultado));
                                            }else if (resultado instanceof SircRCNNip) {
                                                this.setRcn(RcnParser.sircRcnToRcn((SircRCNNip) resultado));
                                            }

                                            if (rcn.getTipoFiliacion() != null && !rcn.getTipoFiliacion().toString().isEmpty()) {
                                                validarFuncionarioReconocimiento(rcn.getTipoFiliacion());
                                            }

                                            oldRcn = new Rcn(rcn);
                                        }

                                        if (rcn.getTipoDocAntecedente() != null) {
                                            rcn.getTipoDocAntecedente().setCodTipoDocAntecedente(tipoDocSeleccionado);
                                        } else {
                                            rcn.setTipoDocAntecedente(new TipoDocAntecedente(tipoDocSeleccionado));
                                        }
                                        //La fecha de inscripción es la actual.
                                        rcn.setFechaInscripcion(new Date());

                                        Oficina oficina = (Oficina) this.getFromSession("oficina");

                                        rcn.setNombreFuncionarioAutoriza(this.oficina != null ? reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina) : null);

                                        this.controlGeneral = new VCRCGeneral();
                                        this.fechaInscripcionRCN = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY);
                                        this.fechaNacimientoRRCN = rcn.getFechaNacimientoInscrito() != null
                                                ? rcn.getFechaNacimientoInscrito()
                                                : null;
                                        this.horaNacimientoRRCN = rcn.getHoraNacimientoInscrito() != null
                                                ? DateOperations.getFechaFormateada(rcn.getHoraNacimientoInscrito(), DateOperations.TIME_FORMAT_HH_MM)
                                                : "";
                                        this.horaActualRRCN = DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM);
                                        if (oldRcn.getNotas() != null && !oldRcn.getNotas().isEmpty()) {
                                            List<Notas> notas = NotaParser.stringToNotas(oldRcn.getNotas());

                                            this.notasRRCN = notas;
                                        } else {
                                            this.notasRRCN = null;
                                        }

                                        this.reconocimientoPaternoRRCN = rcn.getReconocimientoPaterno() != null
                                                ? rcn.tieneReconocimientoPaterno() : false;

                                        rcn.setNombreFuncionarioAutoriza(this.oficina != null ? reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina) : null);
                                        if (rcn.tieneReconocimientoPaterno()) {
                                            rcn.setFuncionarioReconocimiento(reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina));
                                        }
                                        this.declaranteJuridicoRRCN = controlGeneral.getListaDeclarantesJuridicos(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()));
                                        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
                                        Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_EDAD_INSCRITO_RCN")));
                                        if (parametro != null) {
                                            edadPadresRCN = parametro.getValor();
                                        } else {
                                            edadPadresRCN = "100";
                                        }
                                        jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
                                        parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_CAMBIAR_APELLIDOS_RCN")));
                                        if (parametro != null) {
                                            cambiarApellidos = parametro.getValor();
                                        } else {
                                            cambiarApellidos = "0";
                                        }

                                        NumDocValidations n = new NumDocValidations(null);

                                        rcn.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim() : null,
                                                rcn.getNumeroDocIdentidadInscrito()));
                                        rcn.setNumDocIdentidadMadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadMadre() != null ? rcn.getClaseDocIdentidadMadre().getClaseDoc().trim() : null,
                                                rcn.getNumDocIdentidadMadre()));
                                        rcn.setNumeroDocIdentidadPadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc().trim() : null,
                                                rcn.getNumeroDocIdentidadPadre()));
                                        rcn.setNumDocIdentidadDeclarante(n.restaurarNumDoc(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim() : null,
                                                rcn.getNumDocIdentidadDeclarante()));
                                        rcn.setNumDocIdentidadTestigo1(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim() : null,
                                                rcn.getNumDocIdentidadTestigo1()));
                                        rcn.setNumDocIdentidadTestigo2(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim() : null,
                                                rcn.getNumDocIdentidadTestigo2()));
                                        //Se limpian los valores de los campos asociados al documento antecedente.
                                        rcn.setNumCertificadoNacidoVivo(null);
                                        
                                        verificacion = true;
                                    }
                                } else {
                                }
                            } else {
                                String mensajeSirc = PropertyGetter.getLanguegeProperty("prercn.error.estadoNoValido");
                                reemplazoRCNServicio.setMensajeError(mensajeSirc);
                                RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                                reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                                reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                            }
                        }
                    }
                    if (error) {
                        serialAReemplazarRCN = serial;

                        if (operacion != null && operacion.equals("V")) {
                            VCRCGeneral controlGeneral = new VCRCGeneral();
                            notasReemplazoRCN = controlGeneral.getNotasFormulario(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()));
                        }
                    }
                }
                if (sircRegistro) {
                } else {
                    if (sircwebRegistro) {
                        reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.estadoNoII",
                                estadoProceso));
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                        reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");

                    } else {
                        if(reemplazoRCNServicio.getMensajeError()== null || reemplazoRCNServicio.getMensajeError().isEmpty()){
                        reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "prercn.error.nohayreg"));
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                        reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                    }
                        //Inicio HU-38
                        RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                        serialAReemplazarRCN = "";
                        fechaInscripcionReemplazo = null;
                        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                        reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                        //Fin HU-38  
                    }
                }

            } catch (Exception e) {
                LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
            }
        }
    }

    /**
     * Realiza la carga de los motivos de reemplazo acordes al tipo de
     * documento seleccionado
     */
    public void changeDocAntecedente() {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            map.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
            map.put("codTipoDocAntecedente", tipoDocSeleccionado);
            map.put("aplica", true);
            this.motivosReemplazo = reemplazoRCNServicio.getDaoTipoAntecedenteNotaRCx().
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map);
            RequestContext.getCurrentInstance().update("mainForm:panelDocAntecedenteMotivo");
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Realiza el cargue de los motivos seleccionado de reemplazo
     */
    public void continuarVerificacionReemplazoRCN() {
        try {
            if (operacion != null && operacion.equals("V")) {
                if (tipoDocSeleccionado == null || tipoDocSeleccionado.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "rrcn.alert.docAntecedente", FacesMessage.SEVERITY_ERROR, "");
                    reemplazoRCNServicio.getContexto().execute("goToTop();");
                } else {
                    NumDocValidations n = new NumDocValidations(reemplazoRCNServicio.getCurrentLocale());
                    Map<String, List> tempParam = new HashMap<String, List>();
                    tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
                    List<TipoAntecedenteNotaRCx> toFind = reemplazoRCNServicio.getDaoTipoAntecedenteNotaRCx().findByAttributeByOrValues(tempParam, null);
                    tempParam.clear();
                    List toQuery = new ArrayList();
                    toQuery.add(PropertyGetter.getConfigProperty("TIPO_DATO_FORMULARIO_NOTA_EDITABLE"));
                    tempParam.put("tipo", toQuery);
                    toQuery = new ArrayList();
                    toQuery.add(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                    tempParam.put("tipoRC", toQuery);
                    Boolean tipoEventoRc = Boolean.TRUE;
                    motivos = new ArrayList<Notas>();
                    for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                        if (tipoEventoRc) {
                            toQuery = new ArrayList();
                            toQuery.add(tipoAntecedenteNotaRCx.getTipoEventoRCx());
                            tempParam.put("tipoEventoRCx", toQuery);
                            tipoEventoRc = Boolean.FALSE;
                        }
                        motivos.add(tipoAntecedenteNotaRCx.getCodNota());
                    }
                    tempParam.put("nota", motivos);
                    if (motivos.isEmpty()) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "rrcn.alert.motivos", FacesMessage.SEVERITY_ERROR, "");
                        reemplazoRCNServicio.getContexto().execute("goToTop();");
                    } else {
                        if (rcn.getClaseDocIdentidadInscrito() == null
                                && oldRcn.getClaseDocIdentidadInscrito() != null) {
                            rcn.setClaseDocIdentidadInscrito(oldRcn.getClaseDocIdentidadInscrito());
                        }
                        if (Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadInscrito())
                                && !Utilidades.isEmptyOrNullable(oldRcn.getNumeroDocIdentidadInscrito())) {
                            rcn.setNumeroDocIdentidadInscrito(oldRcn.getNumeroDocIdentidadInscrito());
                        }
                        if (rcn.getSexo() == null && oldRcn.getSexo() != null) {
                            rcn.setSexo(oldRcn.getSexo());
                        }
                        if (rcn.getGrupoSang() == null && oldRcn.getGrupoSang() != null) {
                            rcn.setGrupoSang(oldRcn.getGrupoSang());
                        }
                        if (rcn.getTipoFiliacion() == null && oldRcn.getTipoFiliacion() != null) {
                            rcn.setTipoFiliacion(oldRcn.getTipoFiliacion());
                        }
                        if (rcn.getPrimeraNacionalidadInscrito() == null
                                && oldRcn.getPrimeraNacionalidadInscrito() != null) {
                            rcn.setPrimeraNacionalidadInscrito(oldRcn.getPrimeraNacionalidadInscrito());
                        }
                        if (rcn.getSegundaNacionalidadInscrito() == null
                                && oldRcn.getSegundaNacionalidadInscrito() != null) {
                            rcn.setSegundaNacionalidadInscrito(oldRcn.getSegundaNacionalidadInscrito());
                        }
                        if (rcn.getPaisNacimientoInscrito() == null
                                && oldRcn.getPaisNacimientoInscrito() != null) {
                            rcn.setPaisNacimientoInscrito(oldRcn.getPaisNacimientoInscrito());
                        }
                        if (rcn.getDeptoNacimientoInscrito() == null
                                && oldRcn.getDeptoNacimientoInscrito() != null) {
                            rcn.setDeptoNacimientoInscrito(oldRcn.getDeptoNacimientoInscrito());
                        }
                        if (rcn.getClaseDocIdentidadMadre() == null
                                && oldRcn.getClaseDocIdentidadMadre() != null) {
                            rcn.setClaseDocIdentidadMadre(oldRcn.getClaseDocIdentidadMadre());
                        }
                        if (Utilidades.isEmptyOrNullable(rcn.getNumDocIdentidadMadre())
                                && !Utilidades.isEmptyOrNullable(oldRcn.getNumDocIdentidadMadre())) {
                            rcn.setNumDocIdentidadMadre(oldRcn.getNumDocIdentidadMadre());
                        }
                        if (rcn.getClaseDocIdentidadPadre() == null
                                && oldRcn.getClaseDocIdentidadPadre() != null) {
                            rcn.setClaseDocIdentidadPadre(oldRcn.getClaseDocIdentidadPadre());
                        }
                        if (Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadPadre())
                                && !Utilidades.isEmptyOrNullable(oldRcn.getNumeroDocIdentidadPadre())) {
                            rcn.setNumeroDocIdentidadPadre(oldRcn.getNumeroDocIdentidadPadre());
                        }
                        if (rcn.getPrimeraNacionalidadMadre() == null
                                && oldRcn.getPrimeraNacionalidadMadre() != null) {
                            rcn.setPrimeraNacionalidadMadre(oldRcn.getPrimeraNacionalidadMadre());
                        }
                        if (rcn.getPrimeraNacionalidadPadre() == null
                                && oldRcn.getPrimeraNacionalidadPadre() != null) {
                            rcn.setPrimeraNacionalidadPadre(oldRcn.getPrimeraNacionalidadPadre());
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }

    }

    /**
     * Realiza el cargue de datos de los tipos de particulas
     * @return Lista de particulas
     */
    public List<Particula> getListadoParticulas() {
        try {
            if (getManagedBeanRcnListas().getListadoParticulas() == null) {
                getManagedBeanRcnListas().setListadosParticulas(reemplazoRCNServicio.consultarParticulas());
            }
            return getManagedBeanRcnListas().getListadoParticulas();

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return null;
        }
    }

    /**
     * Realiza la validacion de la seleccion del combo se sexo en Reemplazo RCN.
     * <p>Creado por la HU 74</p>
     * <p>Author: Kenne Arenas - Nitolo - 2023/05/29</p>
     * @return retorna lista de sexo.
     */
    public List<Sexo> getListadoGenerosParametrizacion() {
        try {
            //Llenamos la lista de los sexos segun la parametrización correspondiente.
            getManagedBeanRcnListas().setListadoGenero(getListadoSexo());
            return getManagedBeanRcnListas().getListadoGenero();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
            return null;
        }
    }
    
     /**
     * Método creado para realizar la consulta de los sexos de la tabla "ParametrizacionSexo".
     * Se llama la lista de sexos para Reemplazo RCN.
     * <p>Creado por la HU 74</p>
     * <p>Author: Kenne Arenas - Nitolo - 2023/05/29</p>
     * @exception Exception 
     * @return retorna lista de sexo
     */
    public List<Sexo> getListadoSexo() throws Exception{
        ParametrizacionSexoDAO ps = new ParametrizacionSexoDAO();
        String evento = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");
        String registro = TIPO_REGISTRO_RCN;
        List<ParametrizacionSexo> parametrizacionSexos = ps.listaParametrizacionSexo(evento, registro);
        List<Sexo> sexos = new ArrayList<>();
        for (ParametrizacionSexo parametrizacionSexo : parametrizacionSexos) {
        Sexo sexo = new Sexo();
        sexo.setCodSexo(String.valueOf(parametrizacionSexo.getCodSexo().getCodSexo()));
        sexo.setDescripcion(parametrizacionSexo.getCodSexo().getDescripcion());
        sexos.add(sexo);
    }
        return sexos;
    }

    /**
     * Realiza el cargue de datos de grupos y factores sanguíneos
     */
    private void consultarGrupoFactorSanguineo() {
        try {
            if (getManagedBeanRcnListas().getFactorSanguineo() == null) {
                getManagedBeanRcnListas().setFactorSanguineo(reemplazoRCNServicio.consultarFactorSanguineo());
                getManagedBeanRcnListas().getFactorSanguineo().sort(new Comparator<GrupoSang>() {
                    @Override
                    public int compare(GrupoSang o1, GrupoSang o2) {
                        return o2.getGrupoSangPK().getFactorRh().isEmpty() ? -1 : o1.getGrupoSangPK().getFactorRh().compareTo(o2.getGrupoSangPK().getFactorRh());
                    }
                });
            }
            this.listadoFactorSanguineo = getManagedBeanRcnListas().getFactorSanguineo();

            if (getManagedBeanRcnListas().getGrupoSanguineo() == null) {
                getManagedBeanRcnListas().setGrupoSanguineo(reemplazoRCNServicio.consultarGrupoSanguineo());
            }
            this.listadoGrupoSanguineo = getManagedBeanRcnListas().getGrupoSanguineo();

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }

    }

    /**
     * Realiza el cargue de datos de países
     */
    public void consultarListadoPaises() {
        try {
            this.listadoDepartamentos = null;
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (getManagedBeanRcnListas().getListadoPaises() == null) {
                getManagedBeanRcnListas().setListadoPaises(reemplazoRCNServicio.consultarPaises());
            }
            this.listadoPais = getManagedBeanRcnListas().getListadoPaises();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza el cargue de datos de departamentos
     * @param e evento generado
     */
    public void consultarDptos(ValueChangeEvent e) {
        try {
            this.listadoDepartamentos = null;
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (e.getNewValue() != null) {
                rcn.setDeptoNacimientoInscrito(null);
                this.listadoDepartamentos = reemplazoRCNServicio.consultarDepartamento((Pais) e.getNewValue());
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza el cargue de datos de municipios
     * @param e evento generado
     */
    public void consultarMunicipio(ValueChangeEvent e) {
        try {
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (e.getNewValue() != null) {
                rcn.setMpioNacimientoInscrito(null);
                this.listadoMunicipios = reemplazoRCNServicio.consultarListaMunicipios(this.rcn.getPaisNacimientoInscrito(), (Depto) e.getNewValue());
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza el cargue de datos de corregimientos
     * @param e evento generado
     */
    public void consultarCorregimiento(ValueChangeEvent e) {
        try {
            if (e.getNewValue() != null) {
                this.listadoCorregimiento = reemplazoRCNServicio.consultarListaCorregimientos(this.rcn.getDeptoNacimientoInscrito(), (Mpio) e.getNewValue());
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza el cargue de datos de los tipos de filiación
     * @return Lista de tipos de filacion
     */
    public List<TipoFiliacion> getListadoTipoFiliacion() {
        try {
            if (getManagedBeanRcnListas().getListadoTipoFiliacion() == null) {
                getManagedBeanRcnListas().setListadoTipoFilicion(reemplazoRCNServicio.consultarTipoFilacion());
            }
            listadoTipoFilacion = getManagedBeanRcnListas().getListadoTipoFiliacion();
            return listadoTipoFilacion;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error de consulta", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return null;
        }
    }

    /**
     * Realiza el cargue de datos de los tipos de documentos al formulario
     * @param usuarioAutenticado Usuario autenticado.
     */
    private void consultarTiposDocumento(SgrUsuario usuarioAutenticado) {
        try {
            listadoDocumentosFormulario = consultarClaseDocFormulario(reemplazoRCNServicio.getItemReemplazoRcn() + StringUtils.EMPTY, usuarioAutenticado);
            setTiposDocumentosPadre(buscarTipoDocumento(PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE")));
            setTiposDocumentosMadre(buscarTipoDocumento(PropertyGetter.getConfigProperty("IMPLICADO_LA_MADRE")));
            setTiposDocumentosDeclarante(buscarTipoDocumento(PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE")));
            setTiposDocumentosTestigoUno(buscarTipoDocumento(PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO1")));
            rcn.setClaseDocIdentidadTestigo1(buscarTipoDocumento(COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigoUno));
            setTiposDocumentosTestigoDos(buscarTipoDocumento(PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO1")));
            rcn.setClaseDocIdentidadTestigo2(buscarTipoDocumento(COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigoDos));
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Realiza la asignación de la clase de documento seleccionado y
     * limpia los campos de la madre del inscrito
     * @param e evento generado
     */
    public void cargarTipoDocumentoMadre(ValueChangeEvent e) {
        rcn.setClaseDocIdentidadMadre((ClaseDoc) e.getNewValue());
        tipoInputNumeroDocMadre = this.tipoInputNumeroDocInscritoMethod(rcn.getClaseDocIdentidadMadre());
        this.rcn.setPrimeraNacionalidadMadre(null);
        this.rcn.setSegundaNacionalidadMadre(null);
        this.rcn.setPrimerApellidoMadre("");
        this.rcn.setSegundoApellidoMadre("");
        this.rcn.setPrimerNombreMadre("");
        this.rcn.setSegundoNombreMadre("");
        this.rcn.setParticulaMadre(PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA"));
        this.rcn.setNumDocIdentidadMadre(null);
        this.reemplazoRCNServicio.setFechaNacimientoMadre(null);
        Pais paisNacimiento = this.reemplazoRCNServicio.buscarPais(Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA_PMT")));
        reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(this.tieneNacionalidadColombiana(rcn.getClaseDocIdentidadMadre()));
        if (this.tieneNacionalidadColombiana(rcn.getClaseDocIdentidadMadre())) {
            rcn.setPrimeraNacionalidadMadre(paisNacimiento);
        }
        if (rcn.getClaseDocIdentidadMadre() != null) {
            validaRequeridoMadre();
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:datosMadre_numeroDocumento",
                    "mainForm:datosMadre_primerApellido",
                    "mainForm:datosMadre_segundoApellido",
                    "mainForm:datosMadre_particula",
                    "mainForm:datosMadre_primerNombre",
                    "mainForm:datosMadre_segundoNombre",
                    "mainForm:datosMadre_primeraNacionalidad",
                    "mainForm:datosMadre_segundaNacionalidad"));
        }
        this.isBotonIntercambioApellidosEnabled(cambiarApellidos);
    }

    /**
     * Realiza validación si los datos de la madre del inscrito son
     * requeridos
     */
    public void validaRequeridoMadre() {
        if (rcn.getClaseDocIdentidadMadre() != null
                && !Utilidades.isEmptyOrNullable(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
            if ((rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_CEDULA)
                    || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                tipoInputNumeroDocMadre = TIPO_CAMPO_NUMERICO;
                reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadMadre(true);
                requeridoDatosMadre = true;
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(false);
            } else if (rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                requeridoDatosMadre = false;
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(true);
                this.rcn.setPrimeraNacionalidadMadre(null);
            } else {
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(true);
                requeridoDatosMadre = true;
                tipoInputNumeroDocMadre = TIPO_CAMPO_TEXTO;
            }
        }else{
            requeridoDatosMadre = true;
            tipoInputNumeroDocMadre = TIPO_CAMPO_NUMERICO;
            reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(true);
        }
    }

    /**
     * Realiza la asignación de la clase de documento seleccionado y
     * limpia los campos del padre del inscrito
     * @param e evento generado
     */
    public void cargarTipoDocumentoPadre(ValueChangeEvent e) {
        rcn.setClaseDocIdentidadPadre((ClaseDoc) e.getNewValue());
        tipoInputNumeroDocPadre = this.tipoInputNumeroDocInscritoMethod(rcn.getClaseDocIdentidadPadre());
        this.rcn.setPrimeraNacionalidadPadre(null);
        this.rcn.setSegundaNacionalidadPadre(null);
        this.rcn.setPrimerApellidoPadre("");
        this.rcn.setSegundoApellidoPadre("");
        this.rcn.setPrimerNombrePadre("");
        this.rcn.setSegundoNombrePadre("");
        this.rcn.setNumeroDocIdentidadPadre(null);
        Pais paisNacimiento = this.reemplazoRCNServicio.buscarPais(Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA_PMT")));
        reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(this.tieneNacionalidadColombiana(rcn.getClaseDocIdentidadPadre()));
        if (this.tieneNacionalidadColombiana(rcn.getClaseDocIdentidadPadre())) {
            rcn.setPrimeraNacionalidadPadre(paisNacimiento);
        }
        if (rcn.getClaseDocIdentidadPadre() != null) {
            validaRequeridoPadre();
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:datosPadre_primeraNacionalidad",
                    "mainForm:datosPadre_segundaNacionalidad",
                    "mainForm:datosPadre_numeroDocumento",
                    "mainForm:datosPadre_primerApellido",
                    "mainForm:datosPadre_segundoApellido",
                    "mainForm:datosPadre_primerNombre",
                    "mainForm:datosPadre_segundoNombre"));
        }

        this.isBotonIntercambioApellidosEnabled(cambiarApellidos);
    }

    /**
     * Realiza validación si los datos del padre del inscrito son
     * requeridos
     */
    public void validaRequeridoPadre() {
        if (rcn.getClaseDocIdentidadPadre() != null
                && !Utilidades.isEmptyOrNullable(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
            if ((rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_CEDULA)
                    || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                tipoInputNumeroDocPadre = TIPO_CAMPO_NUMERICO;
                reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadPadre(true);
                requeridoDatosPadre = true;
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(false);
            } else if (rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                requeridoDatosPadre = false;
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(true);
                this.rcn.setPrimeraNacionalidadPadre(null);
            } else {
                reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(true);
                requeridoDatosPadre = true;
                tipoInputNumeroDocPadre = TIPO_CAMPO_TEXTO;
            }
        } else {
            reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(true);
            requeridoDatosPadre = true;
            tipoInputNumeroDocPadre = TIPO_CAMPO_NUMERICO;
        }
    }

    /**
     * Realiza asignación de datos del padre del inscrito como declarante
     * natural
     */
    public void usarDatosPadreDeclarante() {
        if (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)
                && rcn.getClaseDocIdentidadPadre().getClaseDoc() != null) {
            mostrarNaturalJuridico(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"));
            rcn.setTipoDeclarante(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").charAt(0));
            rcn.setClaseDocIdentidadDeclarante(rcn.getClaseDocIdentidadPadre());
            rcn.setNumDocIdentidadDeclarante(rcn.getNumeroDocIdentidadPadre());
            rcn.setPrimerApellidoDeclarante(rcn.getPrimerApellidoPadre());
            rcn.setSegundoApellidoDeclarante(rcn.getSegundoApellidoPadre());
            rcn.setParticulaDeclarante(PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA"));
            rcn.setPrimerNombreDeclarante(rcn.getPrimerNombrePadre());
            rcn.setSegundoNombreDeclarante(rcn.getSegundoNombrePadre());
            actualizarCampoDeclarante();
        }
    }

    /**
     * Realiza asignación de datos de la madre del inscrito como
     * declarante natural
     */
    public void usarDatosMadreDeclarante() {
        if (!rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)
                && rcn.getClaseDocIdentidadMadre().getClaseDoc() != null) {
            mostrarNaturalJuridico(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"));
            rcn.setTipoDeclarante(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").charAt(0));
            rcn.setClaseDocIdentidadDeclarante(rcn.getClaseDocIdentidadMadre());
            rcn.setNumDocIdentidadDeclarante(rcn.getNumDocIdentidadMadre());
            rcn.setPrimerApellidoDeclarante(rcn.getPrimerApellidoMadre());
            rcn.setSegundoApellidoDeclarante(rcn.getSegundoApellidoMadre());
            rcn.setParticulaDeclarante(rcn.getParticulaMadre());
            rcn.setPrimerNombreDeclarante(rcn.getPrimerNombreMadre());
            rcn.setSegundoNombreDeclarante(rcn.getSegundoNombreMadre());
            actualizarCampoDeclarante();
        }
    }

    /**
     * Realiza verificación para la visualización del botón de intercambio
     * de apellidos del inscrito
     * @param indicardorCambiarApellidos valida el intercambio de apellidos
     */
    public void isBotonIntercambioApellidosEnabled(String indicardorCambiarApellidos) {
        if ((rcn.getClaseDocIdentidadPadre() != null && rcn.getPrimerApellidoPadre() != null
                && !rcn.getPrimerApellidoPadre().equals("") && rcn.getPrimerApellidoPadre() != null
                && !rcn.getPrimerApellidoPadre().equals("")
                && (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)
                && rcn.getNumeroDocIdentidadPadre() != null && !rcn.getNumeroDocIdentidadPadre().equals("")))
                && (rcn.getClaseDocIdentidadMadre() != null && rcn.getPrimerApellidoMadre() != null
                && !rcn.getPrimerApellidoMadre().equals("") && rcn.getPrimerApellidoMadre() != null
                && !rcn.getPrimerApellidoMadre().equals("")
                && (!rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)
                && rcn.getNumDocIdentidadMadre() != null && !rcn.getNumDocIdentidadMadre().equals("")))) {
            if (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)
                    && !rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                if (indicardorCambiarApellidos.equals("0")) {
                    mostrarBotonIntercambiarApellidos = true;
                } else {
                    if (reemplazoRCNServicio.getSexoMadre() == reemplazoRCNServicio.getSexoPadre()
                            && !reemplazoRCNServicio.getSexoPadre().equals("") && reemplazoRCNServicio.getSexoPadre() != null) {
                        mostrarBotonIntercambiarApellidos = true;
                    } else {
                        mostrarBotonIntercambiarApellidos = false;
                    }
                }
            }
        } else {
            mostrarBotonIntercambiarApellidos = false;
        }
    }

    /**
     * Realiza la verificación del tipo de dato a ingresar en el número de
     * documento del inscrito
     * @param claseDocIdentidadInscrito Clase de documento de identidad del inscrito
     * @return Tipo de dato del campo numero documento inscrito
     */
    public String tipoInputNumeroDocInscritoMethod(final ClaseDoc claseDocIdentidadInscrito) {
        String response = TIPO_CAMPO_NUMERICO;
        List<String> documentos = new ArrayList<>();
        documentos.add(PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA"));
        documentos.add(PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO"));
        documentos.add(PASAPORTE);

        Boolean esTexto = documentos.stream().anyMatch(new Predicate<String>() {
            @Override
            public boolean test(String doc) {
                return claseDocIdentidadInscrito != null && claseDocIdentidadInscrito.getClaseDoc().equals(doc);
            }
        });

        if (esTexto) {
            response = TIPO_CAMPO_TEXTO;
        }
        return response;
    }

    /**
     * Realiza consulta de los tipos de clase de documentos del formulario
     * @return Lista de tipos de documentos
     * @param item item RCN
     * @param usuario Usuario en sesión 
     */
    public List<TiposDocRCxDTO> consultarClaseDocFormulario(String item, SgrUsuario usuario) {
        List<TipoDocRCx> documentosConsulta;
        List<TiposDocRCxDTO> documentosRetorno;
        TiposDocRCxDTO tipo;
        List<TipoDocRCx> tiposDocumento = new ArrayList<>();
        String implicado = "";
        documentosRetorno = new ArrayList<>();
        try {
            String tipoPerfil;
            tipoPerfil = Utilidades.getPerfil(usuario, item);

            TipoDocRCxDao tipoDocRCxDao = new TipoDocRCxDao();
            if (getManagedBeanRcnListas().getDocumentosConsulta() == null) {
                documentosConsulta = tipoDocRCxDao.buscarTipoDocumentoRCN(COD_TIPO_REGISTRO_NACIMIENTO, PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), true);
                getManagedBeanRcnListas().setDocumentosConsulta(documentosConsulta);
            } else {
                documentosConsulta = getManagedBeanRcnListas().getDocumentosConsulta();
            }

            if (documentosConsulta != null && !documentosConsulta.isEmpty()) {
                implicado = documentosConsulta.get(0).getImplicado().getCodImplicados();

                for (TipoDocRCx tipoDocRCx : documentosConsulta) {

                    if (!implicado.equals(tipoDocRCx.getImplicado().getCodImplicados())) {
                        tipo = new TiposDocRCxDTO();
                        tipo.setListadoTiposDoc(tiposDocumento);
                        tipo.setCodImplicado(implicado);
                        documentosRetorno.add(tipo);
                        tiposDocumento = new ArrayList<>();
                        implicado = tipoDocRCx.getImplicado().getCodImplicados();
                    }
                    if (tipoPerfil.equals(PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES"))) {
                        if (implicado.equals(COD_IMPLICADO_EL_IMPLICADO) && tipoDocRCx.getTipoDoc().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                            tiposDocumento.add(tipoDocRCx);
                        } else if (!implicado.equals(COD_IMPLICADO_EL_IMPLICADO)) {
                            tiposDocumento.add(tipoDocRCx);
                        }
                    } else {
                        tiposDocumento.add(tipoDocRCx);
                    }
                }
            }
            tipo = new TiposDocRCxDTO();
            tipo.setListadoTiposDoc(tiposDocumento);
            tipo.setCodImplicado(implicado);
            documentosRetorno.add(tipo);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        return documentosRetorno;
    }

    /**
     * Realiza actualización de los campos del formulario
     * @param elementos elementos a actualizar
     * @return Lista de campos a actualizar
     */
    private List<UIInput> actualizarCamposVista(List<String> elementos) {

        final FacesContext c = FacesContext.getCurrentInstance();
        final List<UIInput> response = new ArrayList<>();

        elementos.forEach(new Consumer<String>() {
            @Override
            public void accept(String elementoId) {
                Optional
                        .ofNullable((UIInput) FacesContext.getCurrentInstance().getViewRoot().findComponent(elementoId))
                        .ifPresent(new Consumer<UIInput>() {
                            @Override
                            public void accept(UIInput elemento) {
                                response.add(elemento);
                                elemento.updateModel(c);
                            }
                        });
            }
        });

        return response;
    }

    /**
     * Realiza validación si la nacionalidad del tipo de documento
     * seleccionado es colombiana
     * @param docAVerificar Tipo de documento a verificar. 
     * @return Valor booleano
     */
    private boolean tieneNacionalidadColombiana(ClaseDoc docAVerificar) {
        final List<String> docNacionalidadColombiana = new ArrayList();
        docNacionalidadColombiana.add(COD_TIPO_DOCUMENTO_CEDULA);
        docNacionalidadColombiana.add(COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        docNacionalidadColombiana.add(COD_TIPO_REGISTRO_NACIMIENTO);

        return Optional.ofNullable(docAVerificar).map(new Function<ClaseDoc, Boolean>() {
            @Override
            public Boolean apply(final ClaseDoc doc) {
                return docNacionalidadColombiana.stream().anyMatch(new Predicate<String>() {
                    @Override
                    public boolean test(String tipoDoc) {
                        return tipoDoc.equals(doc.getClaseDoc());
                    }
                });
            }
        }).orElse(Boolean.FALSE);
    }

    /**
     * Método que busca el tipo de documento del implicado recibido
     * @param implicado Listado de tipos de documento
     * @return Clase de documento que coincide con el implicado
     */
    public List<TipoDocRCx> buscarTipoDocumento(String implicado) {
        for (TiposDocRCxDTO tiposDocRCxDTO : listadoDocumentosFormulario) {
            if (tiposDocRCxDTO.getCodImplicado().equals(implicado)) {
                return tiposDocRCxDTO.getListadoTiposDoc();
            }
        }
        return null;
    }

    /**
     * Método que busca una clase de documento en la lista recibida, la búsqueda
     * realizada por el código.
     * @param codDoc codigo de la clase de documento
     * @param listado Listado de tipos de documento
     * @return Clase de documento que coincide con el codigo enviado, nulo en
     * caso de no encontrarlo
     */
    public ClaseDoc buscarTipoDocumento(String codDoc, List<TipoDocRCx> listado) {
        for (TipoDocRCx tipoDocRCx : listado) {
            if (tipoDocRCx.getTipoDoc().getClaseDoc().equals(codDoc)) {
                return tipoDocRCx.getTipoDoc();
            }
        }
        return null;
    }

    /**
     * Se encarga de realizar validaciones según la pestaña para habilitar la
     * actual y procesos que deberá ejecutar en cada una y realizar su
     * actualización.
     * 
     * <p>Modificación</p>
     * <p>HU-91 se modifica llamado al método de prepararNotasBorrador</p>
     * <p>Autor David Santana - Nitolo - 28/11/2023.</p>
     * 
     * @param event evento generado
     * @return nombre de pestaña a mostrar
     */
    public String handleFlow(final FlowEvent event) {

        pestaniaActual = event.getOldStep();
        pestaniaProxima = event.getNewStep();
        textoBotonSiguiente = "S - Siguiente";
        this.setTeclaAccesoBotonSiguiente("S");
        if (pestaniaActual.equals("busqueda")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("oficinaRegistro")) {
            numeroActual = 2;
        } else if (pestaniaProxima.equals("datosNacimiento")) {
            numeroActual = 3;
        } else if (pestaniaProxima.equals("padres")) {
            numeroActual = 4;
        } else if (pestaniaProxima.equals("tipoDeclarante")) {
            numeroActual = 5;
        } else if (pestaniaProxima.equals("testigos")) {
            numeroActual = 6;
        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 7;
        } else if (pestaniaProxima.equals("borrador")) {
            numeroActual = 8;
        } else if (pestaniaProxima.equals("libroVarios") && activaLibroVarios) {
            numeroActual = 9;
        } else if (pestaniaProxima.equals("imprimirBorrador") && !activaLibroVarios) {
            numeroActual = 9;
        } else if (pestaniaProxima.equals("imprimirBorrador") && activaLibroVarios) {
            numeroActual = 10;
        } else if (pestaniaProxima.equals("busqueda")) {
            numeroActual = 1;
            continuarPestanaOficinaRegistro = false;
            bloquearNumeroDocumetoInscrito = false;
            asignarNUIP = false;
            reemplazoRCNServicio.setHabilitaCampoGrupoSanguineo(false);
            reemplazoRCNServicio.setHabilitaCampoLugarNacimiento(false);
            reemplazoRCNServicio.setHabilitaCampoNacionalidadInscrito(false);
            reemplazoRCNServicio.setHabilitaCampoTipoFiliacion(false);
            reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(false);
            reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(false);
            reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadMadre(false);
            reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadPadre(false);
        }
        switch (pestaniaActual) {
            case "busqueda":
                try {
                    if (!faseDos) {
                        if (!mostrarPestanias) {
                            verificarPeticionReemplazoRCN();
                        } else {
                            if (Utilidades.isEmptyOrNullable(tipoDocSeleccionado) && validacionMensajesBusqueda) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                            }

                            if (motivosReemplazoSelected != null
                                    && motivosReemplazoSelected.isEmpty() && validacionMensajesBusqueda) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                            }
                            if (!Utilidades.isEmptyOrNullable(tipoDocSeleccionado) && motivosReemplazoSelected != null
                                    && !motivosReemplazoSelected.isEmpty() && validacionMensajesBusqueda) {
                                verificarPeticionReemplazoRCN();
                            }
                        }
                    }
                } catch (Exception e) {
                    LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
                }
                if (!verificacion) {
                    pestaniaProxima = pestaniaActual;
                } else {
                    continuarVerificacionReemplazoRCN();
                    int contador = 0;
                    for (Notas motivo : motivos) {
                        if (!continuarPestanaOficinaRegistro && motivo.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_ADOPCION")) && (tipoDocSeleccionado.equals("DA") || tipoDocSeleccionado.equals("SU"))) {
                            contador++;
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.sentencia.nuip"
                            ));
                            RequestContext.getCurrentInstance().update("mainForm:idDialogoMotivoReemplazo");
                            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                            reemplazoRCNServicio.getContexto().execute("modalMotivosReemplazo();");
                            pestaniaProxima = pestaniaActual;
                        }
                    }
                    if (contador == 0) {
                        verificarMotivosReemplazo();
                        faseDos = true;
                    }

                }
                //Utilizado para mostrar los campos superiores del formulario: serial y fecha de inscripción.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");

                break;
            case "oficinaRegistro":
                if (!pestaniaProxima.equals("busqueda")) {
                    rcn.setFechaInscripcion(new Date());
                    if (pestaniaProxima.equals("datosNacimiento") && verificacion == true) {
                        try {
                            if (rcn.getPaisNacimientoInscrito() != null) {
                                rcn.setPaisNacimientoInscrito(reemplazoRCNServicio.buscarPais(rcn.getPaisNacimientoInscrito().getCodPais()));
                                this.listadoDepartamentos = reemplazoRCNServicio.consultarDepartamento(rcn.getPaisNacimientoInscrito());
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_deptoNacimiento"));
                                rcn.setDeptoNacimientoInscrito(reemplazoRCNServicio.buscarDepartamento(rcn.getDeptoNacimientoInscrito()));
                                this.listadoMunicipios = reemplazoRCNServicio.consultarListaMunicipios(rcn.getPaisNacimientoInscrito(), rcn.getDeptoNacimientoInscrito());
                                if (String.valueOf(rcn.getMpioNacimientoInscrito().getCodMpio()).length() > 3) {
                                    rcn.setMpioNacimientoInscrito(reemplazoRCNServicio.buscarMunicipio(rcn.getMpioNacimientoInscrito()));
                                } else {
                                    rcn.setMpioNacimientoInscrito(reemplazoRCNServicio.buscarMunicipio(rcn.getPaisNacimientoInscrito(),
                                            rcn.getDeptoNacimientoInscrito(), rcn.getMpioNacimientoInscrito()));
                                }
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_municipioNacimiento"));
                                this.listadoCorregimiento = reemplazoRCNServicio.consultarListaCorregimientos(rcn.getDeptoNacimientoInscrito(), rcn.getMpioNacimientoInscrito());
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_corregimientoNacimiento"));
                            }
                            if (asignarNUIP) {
                                rcn.setNumeroDocIdentidadInscrito("");
                            }
                            isBotonIntercambioApellidosEnabled(cambiarApellidos);
                            deshabilitaCamposTestigos = rcn.getClaseDocIdentidadTestigo1() != null
                                    && rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_TESTIGO);
                            if (rcn.getClaseDocIdentidadTestigo1() != null
                                    && (rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(COD_TIPO_DOCUMENTO_CEDULA)
                                    || rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                                tipoInputNumeroDocTestigoUno = TIPO_CAMPO_NUMERICO;
                            } else {
                                tipoInputNumeroDocTestigoUno = TIPO_CAMPO_TEXTO;
                            }
                            deshabilitaCamposTestigos = rcn.getClaseDocIdentidadTestigo2() != null
                                    && rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_TESTIGO);
                            if (rcn.getClaseDocIdentidadTestigo2() != null
                                    && (rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(COD_TIPO_DOCUMENTO_CEDULA)
                                    || rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                                tipoInputNumeroDocTestigoDos = TIPO_CAMPO_NUMERICO;
                            } else {
                                tipoInputNumeroDocTestigoDos = TIPO_CAMPO_TEXTO;
                            }

                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
                        }
                    }
                }
                break;
            case "datosNacimiento":
                if ("padres".equals(pestaniaProxima)) {
                    if (rcn.getParticulaInscrito() == null || rcn.getParticulaInscrito().equals("")) {
                        rcn.setParticulaInscrito("0");
                    }
                    if (reemplazoRCNServicio.isErrorInscritoPadres() && !this.asignarNUIP) {
                        reemplazoRCNServicio.validarDocumentoInscrito(this.rcn, rcn.getFechaNacimientoInscrito(), false, this.oficina, false);
                        if (reemplazoRCNServicio.isErrorInscritoPadres()) {
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 3;
                        }
                    }
                    validaRequeridoMadre();
                    validaRequeridoPadre();
                }

                break;
            case "padres":
                if ("tipoDeclarante".equals(pestaniaProxima)) {
                    if (rcn.getParticulaMadre() == null || rcn.getParticulaMadre().equals("")) {
                        rcn.setParticulaMadre("0");
                    }
                    boolean error = false;
                    if (rcn.getClaseDocIdentidadMadre() != null
                            && rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {

                        if (Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoMadre())
                                && Utilidades.isEmptyOrNullable(rcn.getPrimerNombreMadre())
                                && (rcn.getPrimeraNacionalidadMadre() != null
                                || rcn.getSegundaNacionalidadMadre() != null)) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "val.error.sin.nacionalidad.madre"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoMadre())
                                && Utilidades.isEmptyOrNullable(rcn.getPrimerNombreMadre())) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.madre.nombre1"));
                            error = true;
                        } else if (Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoMadre())
                                && !Utilidades.isEmptyOrNullable(rcn.getPrimerNombreMadre())) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.madre.apellido1"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoMadre())
                                && !Utilidades.isEmptyOrNullable(rcn.getPrimerNombreMadre())
                                && rcn.getPrimeraNacionalidadMadre() == null
                                && rcn.getSegundaNacionalidadMadre() == null) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            error = true;
                        }
                        if (error) {
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                            reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 4;
                        }
                    }
                    if (rcn.getClaseDocIdentidadPadre() != null
                            && rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        if (Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoPadre())
                                && Utilidades.isEmptyOrNullable(rcn.getPrimerNombrePadre())
                                && (rcn.getPrimeraNacionalidadPadre() != null
                                || rcn.getSegundaNacionalidadPadre() != null)) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "val.error.sin.nacionalidad.padre"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoPadre())
                                && Utilidades.isEmptyOrNullable(rcn.getPrimerNombrePadre())) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.padre.nombre1"));
                            error = true;
                        } else if (Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoPadre())
                                && !Utilidades.isEmptyOrNullable(rcn.getPrimerNombrePadre())) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.padre.apellido1"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoPadre())
                                && !Utilidades.isEmptyOrNullable(rcn.getPrimerNombrePadre())
                                && rcn.getPrimeraNacionalidadPadre() == null
                                && rcn.getSegundaNacionalidadPadre() == null) {
                            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            error = true;
                        }
                        if (error) {
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 4;
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                            reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                        }
                    }
                    if (reemplazoRCNServicio.isErrorInscritoPadres()) {
                        rcn = reemplazoRCNServicio.validarDocumentoPadres(rcn,
                                PropertyGetter.getConfigProperty("IDENTIFICADOR_MADRE").charAt(0),
                                reemplazoRCNServicio.getItemReemplazoRcn());
                    }
                    if (reemplazoRCNServicio.isErrorInscritoPadres()) {
                        pestaniaProxima = event.getOldStep();
                        numeroActual = 4;
                        return pestaniaProxima;
                    }
                    if (reemplazoRCNServicio.isErrorInscritoPadres()) {
                        rcn = reemplazoRCNServicio.validarDocumentoPadres(rcn,
                                PropertyGetter.getConfigProperty("IDENTIFICADOR_PADRE").charAt(0),
                                reemplazoRCNServicio.getItemReemplazoRcn());
                    }
                    if (reemplazoRCNServicio.isErrorInscritoPadres()) {
                        pestaniaProxima = event.getOldStep();
                        numeroActual = 4;
                        return pestaniaProxima;
                    }
                    if ("padres".equals(pestaniaActual) && !error && !reemplazoRCNServicio.isErrorInscritoPadres()) {
                        if (validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("TIPO_IMPLICADOS_PADRES"))) {
                            if (!validarEdadPadres()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "fecha.nacimiento.inscrito.menor.padres",
                                        FacesMessage.SEVERITY_ERROR, "");
                                reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                                reemplazoRCNServicio.getContexto().execute("goToTop();");
                                pestaniaProxima = "datosNacimiento";
                                numeroActual = 3;
                                rcn.setFechaNacimientoInscrito(null);
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:labelFechaNac",
                                        "mainForm:datosNac_fechaNacimiento"
                                ));
                            } else {
                                if (!validarApellidos()) {
                                    pestaniaProxima = event.getOldStep();
                                    numeroActual = 4;
                                }
                            }
                        } else {
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 4;
                        }
                    }
                }
                break;
            case "tipoDeclarante":
                this.setRequeridoCamposDeclarante(false);           
                if ("testigos".equals(pestaniaProxima)) {
                    if (rcn.getTipoDeclarante() != null
                            && String.valueOf(rcn.getTipoDeclarante()).equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                        if (Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoDeclarante())
                                || Utilidades.isEmptyOrNullable(rcn.getPrimerNombreDeclarante())
                                || Utilidades.isEmptyOrNullable(rcn.getNumDocIdentidadDeclarante())) {
                            this.setRequeridoCamposDeclarante(true);
                            actualizarCampoDeclarante();
                            pestaniaProxima = pestaniaActual;
                            numeroActual = 5;
                            
                        }
                    }
                    if (!validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE"))) {
                        pestaniaProxima = event.getOldStep();
                        numeroActual = 5;
                    }
                    //Define los campos SIN Testigo
                    resetTestigoUno();
                    resetTestigoDos();
                    inicializaListaSinTestigo();
                    this.habilitaListaClaseDocumentoTestigos = true;
                    actualizarCampoTestigoUno();
                    actualizarCampoTestigoDos();
                }
                break;
            case "testigos":
                if ("notas".equals(pestaniaProxima)) {
                    if (!validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("TIPO_IMPLICADOS_TESTIGOS"))) {
                        pestaniaProxima = event.getOldStep();
                        numeroActual = 6;
                    }
                }
                break;
            case "notas":
                if (rcn != null) {
                    if ("borrador".equals(pestaniaProxima)) {
                        if (!reemplazoRCNServicio.validaNotasTabla()) {
                            pestaniaProxima = pestaniaActual;
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                            reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                            numeroActual = 7;
                        } else {
                            //HU-91 Inicio
                            prepararNotasBorrador(false); // carga las notas seleccionadas  
                            //HU-91 Fin
                            // carga las notas seleccionadas 
                            if (validarMaxCaracteresNotas()) {
                                this.mostrarBorrador(false);
                                numeroActual = 8;
                                textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                                this.setTeclaAccesoBotonSiguiente("G");
                                setMostrarPrimerDialogoGrabacion(true);
                                setMostrarSegundoDialogoGrabacion(true);
                            }else{
                                numeroActual = 7;
                                pestaniaProxima = pestaniaActual;
                                return pestaniaProxima;
                            }
                        }
                    }
                }
                break;
            case "borrador":
                if (pestaniaProxima.equals("libroVarios") || pestaniaProxima.equals("imprimirBorrador")) {
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                    if (!"notas".equals(pestaniaProxima)) {
                        //Dependiendo de la cantidad de notas va permitir continuar
                        if (validarMaxCaracteresNotas()) {
                            if (getContiuarGrabar()) {
                                LOG.getLogger(ManageBeanReemplazoRCN.class.getName()).log(Level.INFO, "hay que guardar");
                                prepararDatosReemplazoRCN();
                            }
                            //mantenga en pestania de borrador para mostrar mensajes de confirmacion grabacion
                            if (("libroVarios".equals(pestaniaProxima) || "imprimirBorrador".equals(pestaniaProxima)) && mostrarPrimerDialogoGrabacion) {
                                pestaniaProxima = event.getOldStep();
                                RequestContext context = RequestContext.getCurrentInstance();
                                context.execute("PF('confirmationContinuarGrabar').show();");
                                numeroActual = 8;
                            } else {
                                if (mostrarSegundoDialogoGrabacion) {
                                    pestaniaProxima = event.getOldStep();
                                    RequestContext context = RequestContext.getCurrentInstance();
                                    context.execute("PF('dlg4').show();");
                                    numeroActual = 8;
                                }
                            }

                            if ("imprimirBorrador".equals(pestaniaProxima) && !mostrarPrimerDialogoGrabacion
                                    && !mostrarSegundoDialogoGrabacion) {
                                cancelarMensaje = MENSAJES_GENERALES.getString("alert.salida2");
                                //numeroActual = this.activaLibroVarios ? 10 : 9;
                            }
                        } else {
                            numeroActual = 8;
                            pestaniaProxima = pestaniaActual;
                        }

                        if ("notas".equals(event.getNewStep())) {
                            pestaniaProxima = event.getNewStep();
                            numeroActual = 7;
                        }
                    }

                    if (!"borrador".equals(pestaniaProxima)) {
                        textoBotonSiguiente = "S - Siguiente";
                        this.setTeclaAccesoBotonSiguiente("S");
                    }
                    //Utilizado para ocultar los campos superiores del formulario: serial y fecha de inscripción.
                    RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                }
                break;
            case "libroVarios":
                setInformacionLibroVariosRequerido(true);
                if (libroVariosDTO.getActoSeleccionado() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libvar.seleccionar.acto", FacesMessage.SEVERITY_ERROR);
                    pestaniaProxima = pestaniaActual;
                } else if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = MENSAJES_GENERALES.getString("alert.salida2");
                    numeroActual = this.activaLibroVarios ? 10 : 9;
                    actualizarRegistro(reemplazoRCNServicio.consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                    confirmacionImpresion();
                }
                break;

        }
        if (pestaniaProxima.equals("libroVarios")) {
            numeroActual = 9;
            Rcn registroActualizado = daoRcn.find(rcn.getIdRCN());
            configurarDatosLibroVarios(registroActualizado, libroVariosDTO);

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:dlgConfirmacionBorrador"));
            }
        LOG.log(Level.INFO, "ReemplazoRCN - pestaña proxima: {0} ", pestaniaProxima);

        if ("busqueda".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        pestania = pestaniaProxima;

        //Modifica el número de pestañas en función de si se activa o no el libro de varios
        this.numeroPestanias = this.activaLibroVarios ? 10 : 9;
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:pasos1",
                "mainForm:pasos2",
                "mainForm:siguienteButtonGroupArriba",
                "mainForm:siguienteButtonGroupAbajo",
                "mainForm:headerDiv",
                "mainForm:cancelarButton",
                "mainForm:anteriorButtonArriba",
                "mainForm:anteriorButtonAbajo",
                "mainForm:noSerialAReemplazarEncabezado",
                "mainForm:fechaInscripcionEnbabezado",
                "mainForm:panelnoSerialAReemplazarEncabezado",
                "mainForm:panelfechaInscripcionEnbabezado"));

        return pestaniaProxima;
    }

    /**
     * Método que realiza validación de las inconsistencias del registro,
     * validaciones de las inconsistencias del inscrito y padres del mismo
     */
    public void verificarMotivosReemplazo() {
        if (mostrarPestanias) {
            volverBuscarRegistro = false;
        }
        if (rcn.getGrupoSang() == null) {
            GrupoSang grp = new GrupoSang(null, null);
            rcn.setGrupoSang(grp);
            sangreInscrito = new GrupoSang(new GrupoSangPK());
        }
        if (verificacion) {
            numeroActual = 2;
            validarVigenciaInscrito(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1"));
            continuarPestanaOficinaRegistro = true;
            RequestContext.getCurrentInstance().execute("controlSiguiente.siguiente()");
        }
        if (pestaniaActual.equals("busqueda") && pestaniaProxima.equals("oficinaRegistro")) {
            //Define los campos SIN Testigo
            resetTestigoUno();
            resetTestigoDos();
            inicializaListaSinTestigo();
            this.habilitaListaClaseDocumentoTestigos = true;
            actualizarCampoTestigoUno();
            actualizarCampoTestigoDos();
            rcn = reemplazoRCNServicio.validarFormularioPresentar(tipoDocSeleccionado, rcn.getTipoDocAntecedente().getCodTipoDocAntecedente(),
                    rcn, motivosReemplazoSelected);
        }
    }

    /**
     * Valida el tipo de documento y el número del inscrito no se igual al
     * padre, madre o denunciante.
     * @return Valor booleano que detiene o permite el paso de pestaña
     * @param tipo
     */
    public boolean validarTipoYDocumentoInscrito(String tipo) {
        boolean validar = true;
        //HU-86: Comienzo      
        if(reemplazoRCNServicio.getSexoPadre() == null)reemplazoRCNServicio.setSexoPadre("");
        if(reemplazoRCNServicio.getSexoMadre() == null)reemplazoRCNServicio.setSexoMadre("");
        //HU-86 Fin
        if (PropertyGetter.getConfigProperty("TIPO_IMPLICADOS_PADRES").equals(tipo)) {
            if (rcn.getNumeroDocIdentidadPadre() != null
                    && !rcn.getNumeroDocIdentidadPadre().isEmpty()
                    && rcn.getNumeroDocIdentidadInscrito() != null
                    && !rcn.getNumeroDocIdentidadInscrito().isEmpty()) {
                if (rcn.getNumeroDocIdentidadInscrito().equals(rcn.getNumeroDocIdentidadPadre())
                        && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(rcn.getClaseDocIdentidadPadre().getClaseDoc())) {
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalApellidos();");
                    validar = false;
                } else if (!reemplazoRCNServicio.getSexoPadre().equals(PropertyGetter.getConfigProperty("SEXO_MASCULINO"))
                        && rcn.getClaseDocIdentidadPadre() != null
                        && (rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                        || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(TARJETA_DE_IDENTIDAD))) {
                    reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.val.error.padre.sexoinvalido"));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                    //validar = false; cambio obligatorio
                }
            }
            if (rcn.getNumDocIdentidadMadre() != null
                    && !rcn.getNumDocIdentidadMadre().isEmpty()
                    && rcn.getNumeroDocIdentidadInscrito() != null
                    && !rcn.getNumeroDocIdentidadInscrito().isEmpty()) {
                if (rcn.getNumeroDocIdentidadInscrito().equals(rcn.getNumDocIdentidadMadre())
                        && rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalApellidos();");
                    validar = false;
                } else if (!reemplazoRCNServicio.getSexoMadre().equals(PropertyGetter.getConfigProperty("SEXO_FEMENINO"))
                        && rcn.getClaseDocIdentidadMadre() != null
                        && (rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                        || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(TARJETA_DE_IDENTIDAD))) {
                    reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                            "exprcn.val.error.madre.sexoinvalido"));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
                    //validar = false; cambio obligatorio
                }
            }

        } else {
            if (PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE").equals(tipo)) {
                if (rcn.getNumeroDocIdentidadInscrito() != null
                        && rcn.getNumDocIdentidadDeclarante() != null
                        && !rcn.getNumeroDocIdentidadInscrito().isEmpty()
                        && !rcn.getNumDocIdentidadDeclarante().isEmpty()) {
                    if (rcn.getNumeroDocIdentidadInscrito().equals(rcn.getNumDocIdentidadDeclarante())
                            && rcn.getClaseDocIdentidadInscrito().equals(rcn.getClaseDocIdentidadDeclarante())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                "rrcn.val.docIdentidadIgualDeclarante",
                                FacesMessage.SEVERITY_WARN, "");
                        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                        reemplazoRCNServicio.getContexto().execute("goToTop();");
                        //validar = false; cambio obligatorio
                        deshabilitaCamposDeclarante = true;
                    } else {
                        deshabilitaCamposDeclarante = false;
                    }
                }
            } else {
            }
        }
        return validar;
    }

    /**
     * Validad que la diferencia de edad entre los padres y el inscrito sea
     * igual o mayor en el valor contenido en la tabla {@code SIRCANI_PARAMETRO}
     * @return un booleano indicando si la fecha de nacimiento del inscrito es valida o no
     */
    public boolean validarEdadPadres() {
        boolean edadValida = true;
        try {
            if (rcn.getFechaNacimientoInscrito() != null) {
                Date fchNacimientoMadre = reemplazoRCNServicio.getFechaNacimientoMadre() != null ? new Date(reemplazoRCNServicio.getFechaNacimientoMadre().getTime()) : null;
                Date fchNacimientoPadre = reemplazoRCNServicio.getFechaNacimientoPadre() != null ? new Date(reemplazoRCNServicio.getFechaNacimientoPadre().getTime()) : null;
                edadValida = reemplazoRCNServicio.validarEdadPadres(fchNacimientoMadre, fchNacimientoPadre, rcn.getFechaNacimientoInscrito());
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Cancelar operación", e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        return edadValida;
    }

    /**
     * Método que valida si se ha seleccionado el cambio de NUIP en el registro
     */
    public void verificarCambioNuip() {
        if (numeroActual == 1) {
            verificarMotivosReemplazo();
            if (asignarNUIP) {
                bloquearNumeroDocumetoInscrito = true;
            }
        } else if (numeroActual == 3 && asignarNUIP) {
            rcn.setNumeroDocIdentidadInscrito("");
            bloquearNumeroDocumetoInscrito = true;
            if (reemplazoRCNServicio.getCodigoError() == 1) {
                habilitarCamposInscrito();
            }
        }
        actualizarCampoInscrito();
    }

    /**
     * Método que valida habilita los campos deshabilitados en la pestaña Inscrito.
     */
    public void habilitarCamposInscrito() {
        reemplazoRCNServicio.setHabilitaCampoGrupoSanguineo(true);
        reemplazoRCNServicio.setHabilitaCampoLugarNacimiento(true);
        reemplazoRCNServicio.setHabilitaCampoNacionalidadInscrito(true);
        reemplazoRCNServicio.setHabilitaCampoTipoFiliacion(true);
        reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadMadre(true);
        reemplazoRCNServicio.setHabilitaCampoPrimeraNacionalidadPadre(true);
        reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadMadre(true);
        reemplazoRCNServicio.setHabilitaCampoSegundaNacionalidadPadre(true);
    }

    /**
     * Método que reinicia las variables necesarias para volver a realizar una
     * consulta de un registro diferente.
     * @throws ParseException 
     */
    public void verificacionSerialFechaValueChange() throws ParseException{
        verificarFechaBusqueda();
        if (!volverBuscarRegistro) {
            mostrarPestanias = false;
            tipoDocSeleccionado = null;
            activaLibroVarios = false;
            motivosReemplazoSelected = new ArrayList<>();
            verificacion = false;
            this.operacion = "";
            verificacionPanelDocumentoAntecedente = false;
            rcn = null;
            descripcionAntecedente = null;
            descripcionDeclarante = null;
            reemplazoRCNServicio.setNotasMotivos(null);
            reemplazoRCNServicio.setNotasObligatoriasRRCN(null);
            reemplazoRCNServicio.setListadoNotasDTO(null);
            setNotasRRCN(null);
            faseDos = false;
            denuncianteJuridico = false;
            denuncianteNatural = false;
        }
        this.numeroPestanias = 1;
    }
    
    /**
     * Método para validar la fecha de inscripción del registro.
     */
    public void verificarFechaBusqueda(){
        Date fechaBusqueda = (Date) fechaInscripcionReemplazo;
        Date fecha = new Date();
        if (fechaInscripcionReemplazo!= null) {
            LocalDate fechaBusquedaDate = fechaBusqueda.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate fechaDate = fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (fechaBusquedaDate.isAfter(fechaDate)) {
                reemplazoRCNServicio.setMensajeError(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                        "fecha.mayoractual"));
                RequestContext.getCurrentInstance().update("mainForm:idNoEncontradoInscritoConsulta");
                reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                reemplazoRCNServicio.getContexto().execute("modalValidacionInscritoConsulta();");
                fechaInscripcionReemplazo = null;
                RequestContext.getCurrentInstance().update(
                        "mainForm:campoFechaInscripcion");
            }
        }
    }
    
    /**
     * Método que valida el grupo sanguíneo seleccionado en el formulario.
     * @param e evento generado.
     */
    public void validarGrupoSangre(ValueChangeEvent e) {
        final Boolean rhValido;
        GrupoSang grp = new GrupoSang(null, null);
        rcn.setGrupoSang(grp);
        sangreInscrito = new GrupoSang(new GrupoSangPK());
        if (e.getNewValue() != null) {
            this.sangreInscrito.getGrupoSangPK().setGrupoSang(e.getNewValue().toString());
            rcn = reemplazoRCNServicio.validarGrupoSangre(rcn, sangreInscrito);
            rhValido = rcn.getGrupoSang().getGrupoSangPK().getFactorRh() != null && !rcn.getGrupoSang().getGrupoSangPK().getFactorRh().isEmpty();
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosNac_factorRh",
                "mainForm:datosNac_grupoSanguineo"));
    }

    /**
     * Método que valida el factor sanguíneo seleccionado en el formulario.
     * @param e evento generado.
     */
    public void validarFactorSangre(ValueChangeEvent e) {
        if (e.getNewValue() != null) {
            this.sangreInscrito.getGrupoSangPK().setFactorRh(Objects.toString(e.getNewValue(), ""));
            rcn = reemplazoRCNServicio.validarFactorSangre(rcn, sangreInscrito);
        } else {
            GrupoSang grp = new GrupoSang(null, null);
            rcn.setGrupoSang(grp);
            sangreInscrito = new GrupoSang(new GrupoSangPK());
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosNac_factorRh",
                "mainForm:datosNac_grupoSanguineo"));
    }

    /**
     * Asigna el valor seleccionado en el formulario a una variable de texto
     * para realizar el llamado a método mostrarNaturalJuridico.
     * @param e evento generado
     */
    public void mostrarNaturalJuridicoValueChange(ValueChangeEvent e) {
        String valorSeleccionado = e.getNewValue().toString();
        if (this.ejecutarMostrarNaturalJuridico(e)) {
            actualizarCampoDeclarante();
            mostrarNaturalJuridico(valorSeleccionado);
        }
    }

    /**
     * Método que muestra u oculta los paneles de declarante dependiendo del
     * tipo de declarante seleccionado.
     * @param valorSeleccionado declarante seleccionado .
     */
    public void mostrarNaturalJuridico(String valorSeleccionado) {

        if (valorSeleccionado == null) {
            this.denuncianteJuridico = false;
            this.denuncianteNatural = false;
            this.limpiarDatosDeclarante();
            descripcionDeclarante = "";
        } else if (valorSeleccionado.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
            denuncianteJuridico = false;
            denuncianteNatural = true;
            bloquearTipoDocDeclarante = false;

            if (this.rcn.getTipoDocAntecedente() == null) {
            }

            this.limpiarDatosDeclarante();
            descripcionDeclarante = "";
            rcn.setNotasIRG(pestania);
        } else {

            this.denuncianteJuridico = true;
            this.denuncianteNatural = false;
            this.limpiarDatosDeclarante();
            this.limpiarTipoDocAntecedente(this.rcn.getTipoDocAntecedente());
        }
    }

    /**
     * Método que realiza la actualización de campos del declarante en el
     * formulario.
     */
    public void actualizarCampoDeclarante() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:denunc_tipoDenunciante",
                "mainForm:panelDenunciante",
                "mainForm:denuncNat_claseDocIdent",
                "mainForm:denuncNat_docIdentidad",
                "mainForm:denuncNat_primerApellido",
                "mainForm:denuncNat_particula",
                "mainForm:denuncNat_segundoApellido",
                "mainForm:denuncNat_primerNombre",
                "mainForm:denuncNat_segundoNombre",
                "mainForm:denuncJur_tipoDeclarante",
                "mainForm:denuncJur_despDeclarante",
                "mainForm:docAnt_tipoDocumento",
                "mainForm:primTest_claseDocIdent",
                "mainForm:segundoTest_claseDocIdent",
                "mainForm:docPres_descripcionDoc",
                "mainForm:primerTest_docIdentidad",
                "mainForm:primerTest_primerApellido",
                "mainForm:datosT1_particula",
                "mainForm:primerTest_segundoApellido",
                "mainForm:primerTest_primerNombre",
                "mainForm:primerTest_segundoNombre",
                "mainForm:segundoTest_docIdentidad",
                "mainForm:segundoTest_primerApellido",
                "mainForm:segundoTest_particula",
                "mainForm:segundoTest_segundoApellido",
                "mainForm:segundoTest_primerNombre",
                "mainForm:segundoTest_segundoNombre"));
    }

    /**
     * Método que asigna el valor del tipo documento del declarante y limpia los
     * demás campos del declarante Natural.
     * @param e evento recibido de la vista.
     */
    public void cargarTipoDocumentoDeclarante(ValueChangeEvent e) {
        this.actualizarCamposVista(Arrays.asList(
                "mainForm:denuncNat_claseDocIdent",
                "mainForm:denuncNat_docIdentidad",
                "mainForm:denuncNat_primerApellido",
                "mainForm:denuncNat_particula",
                "mainForm:denuncNat_segundoApellido",
                "mainForm:denuncNat_primerNombre",
                "mainForm:denuncNat_segundoNombre"));

        rcn.setNumDocIdentidadDeclarante(null);
        rcn.setClaseDocIdentidadDeclarante((ClaseDoc) e.getNewValue());
        if (rcn.getClaseDocIdentidadDeclarante() != null) {
            if (Objects.equals(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), COD_TIPO_DOCUMENTO_CEDULA)
                    || Objects.equals(rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD)) {
                tipoInputNumeroDocDeclarante = TIPO_CAMPO_NUMERICO;
                rcn.setNumDocIdentidadDeclarante(null);
                rcn.setParticulaDeclarante("");
                rcn.setPrimerApellidoDeclarante(null);
                rcn.setSegundoApellidoDeclarante(null);
                rcn.setPrimerNombreDeclarante(null);
                rcn.setSegundoNombreDeclarante(null);
            } else {
                tipoInputNumeroDocDeclarante = this.tipoInputNumeroDocInscritoMethod(rcn.getClaseDocIdentidadDeclarante());
                rcn.setNumDocIdentidadDeclarante(null);
                rcn.setParticulaDeclarante("");
                rcn.setPrimerApellidoDeclarante(null);
                rcn.setSegundoApellidoDeclarante(null);
                rcn.setPrimerNombreDeclarante(null);
                rcn.setSegundoNombreDeclarante(null);
            }
        }

    }

    /**
     * Método que limpia el tipo de documento de antecedente del declarante
     * juridico cuando se cambia a declarante natural.
     */
    private Boolean limpiarTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        return Optional
                .ofNullable(tipoDocAntecedente)
                .map(new Function<TipoDocAntecedente, Boolean>() {
                    @Override
                    public Boolean apply(TipoDocAntecedente doc) {
                        Boolean response = false;
                        if (denuncianteJuridico && doc.getCodTipoDocAntecedente().equals("TE")) {
                            rcn.setTipoDocAntecedente(null);
                            response = true;
                        }
                        return response;
                    }
                }).orElse(false);
    }

    /**
     * Método que devuelve vacíos los datos de la pestaña declarante.
     */
    public void limpiarDatosDeclarante() {
        rcn.setClaseDocIdentidadDeclarante(null);
        rcn.setNumDocIdentidadDeclarante(null);
        rcn.setPrimerApellidoDeclarante(null);
        rcn.setParticulaDeclarante("0");
        rcn.setSegundoApellidoDeclarante(null);
        rcn.setPrimerNombreDeclarante(null);
        rcn.setSegundoNombreDeclarante(null);
        rcn.setTipoDeclarante(null);
        rcn.setTipoDeclaranteJuridico(null);
    }
    
    /**
     * Método que devuelve vacíos los datos de la pestaña declarante natural.
     * @param e evento
     */
    public void limpiarDatosDeclaranteNatural(ValueChangeEvent e) {
        rcn.setNumDocIdentidadDeclarante(null);
        rcn.setPrimerApellidoDeclarante(null);
        rcn.setParticulaDeclarante("0");
        rcn.setSegundoApellidoDeclarante(null);
        rcn.setPrimerNombreDeclarante(null);
        rcn.setSegundoNombreDeclarante(null);
        if (e.getNewValue() != null) {
            rcn.setClaseDocIdentidadDeclarante((ClaseDoc) e.getNewValue());
            if (rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                    || rcn.getClaseDocIdentidadDeclarante().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
                this.setTipoInputNumeroDocDeclarante(TIPO_CAMPO_NUMERICO);
            }else{
                this.setTipoInputNumeroDocDeclarante(TIPO_CAMPO_TEXTO);
            }
        }
    }

    /**
     * Método que realiza la consulta de la lista de declarantes jurídicos.
     */
    public void consultarJuridico() {
        try {
            setListadoDeclarantesJuridicos(reemplazoRCNServicio.consultarDeclarantesJuridicos());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Método que ejecuta el cambio del tipo de declarante natural o juridico
     * @return devuelve valor booleano del cambio realizado
     */
    private Boolean ejecutarMostrarNaturalJuridico(ValueChangeEvent e) {
        Boolean response = true;
        if (e.getOldValue() != null) {
            if (e.getOldValue() instanceof String) {
                response = !((Character) e.getNewValue()).equals(((String) e.getOldValue()).charAt(0));
            } else if (e.getOldValue() instanceof Character) {
                response = !((Character) e.getNewValue()).equals(e.getOldValue());
            }
        }
        return response;
    }

    /**
     * Método que carga datos y valida la identidad del inscrito de acuerdo con
     * el número de identidad ingresado en el formulario.
     * @param e evento generado.
     */
    public void validarIdentidadInscrito(ValueChangeEvent e) {
        rcn.setNumeroDocIdentidadInscrito(String.valueOf(e.getNewValue()));
        validarNumDocInscrito(rcn.getFechaNacimientoInscrito() != null
                ? rcn.getFechaNacimientoInscrito()
                : rcn.getFechaNacimientoInscrito(),
                oficina, false,true);
        if (reemplazoRCNServicio.getCodigoError() == 0) {
            habilitarCamposInscrito();
        }
    }

    /**
     * Método que carga y actualiza datos del inscrito de acuerdo al numero de
     * documento ingresado en el formulario.
     * @param fechaNacimientoInscrito fecha de nacimiento del inscrito.
     * @param oficina Oficina.
     * @param cambioSexo bandera que valida si se realiza cambio de sexo.
     * @param validacionNuip bandera que indica si la consulta del número del inscrito
     * se puede asignar nuip
     */
    public void validarNumDocInscrito(Date fechaNacimientoInscrito, Oficina oficina, Boolean cambioSexo, Boolean validacionNuip) {
        try {
            rcn = reemplazoRCNServicio.validarDocumentoInscrito(this.rcn, fechaNacimientoInscrito, cambioSexo, this.oficina, validacionNuip);
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            String fechaNacimiento = rcn.getFechaNacimientoInscrito() == null ? "" : dateFormat.format(rcn.getFechaNacimientoInscrito());
            SimpleDateFormat dateFormatHora = new SimpleDateFormat("HH:mm");
            String horaNacimiento = rcn.getFechaNacimientoInscrito() == null ? "" : dateFormatHora.format(rcn.getFechaNacimientoInscrito());
            actualizarVistaInscrito(rcn.getPrimerApellidoInscrito(), rcn.getParticulaInscrito(), rcn.getSegundoApellidoInscrito(),
                    rcn.getPrimerNombreInscrito(), rcn.getSegundoNombreInscrito(),
                    rcn.getSexo() != null && rcn.getSexo().getCodSexo() != null ? rcn.getSexo().getCodSexo() : "",
                    fechaNacimiento, horaNacimiento,
                    rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null 
                    && rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() != null 
                    ? rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() : "",
                    rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null 
                    && rcn.getGrupoSang().getGrupoSangPK().getFactorRh() != null
                    ? rcn.getGrupoSang().getGrupoSangPK().getFactorRh() : "",
                    rcn.getTipoFiliacion() != null && Utilidades.isEmptyOrNullable(rcn.getTipoFiliacion().getCodTipoFiliacion().toString())
                    ? rcn.getTipoFiliacion().getCodTipoFiliacion().toString() : "",
                    rcn.getPrimeraNacionalidadInscrito() != null && rcn.getPrimeraNacionalidadInscrito().getCodPais() != null 
                    ? rcn.getPrimeraNacionalidadInscrito().getCodPais().toString() : "",
                    rcn.getSegundaNacionalidadInscrito() != null && rcn.getSegundaNacionalidadInscrito().getCodPais() != null
                    ? rcn.getSegundaNacionalidadInscrito().getCodPais().toString() : "",
                    rcn.getPaisNacimientoInscrito() != null && rcn.getPaisNacimientoInscrito().getCodPais() != null
                    ? rcn.getPaisNacimientoInscrito().getCodPais().toString() : "",
                    rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() != null
                    ? rcn.getDeptoNacimientoInscrito().getCodDepto().toString() : "",
                    rcn.getMpioNacimientoInscrito() != null && rcn.getMpioNacimientoInscrito().getCodMpio() != null
                    ? rcn.getMpioNacimientoInscrito().getCodMpio().toString() : "",
                    rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getCodCorreg() != 0
                    ? String.valueOf(rcn.getCorregNacimientoInscrito().getCodCorreg()) : "",
                    rcn.getReconocimientoPaterno() != null ? rcn.getReconocimientoPaterno().toString() : "",
                    rcn.getFuncionarioReconocimiento());
            actualizarCampoInscrito();
            if (rcn.getNumeroDocIdentidadInscrito() != null
                    && rcn.getPaisNacimientoInscrito() != null) {
                this.listadoDepartamentos = reemplazoRCNServicio.consultarDepartamento(rcn.getPaisNacimientoInscrito());
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "mainForm:datosNac_deptoNacimiento"));
            }
            if (rcn.getNumeroDocIdentidadInscrito() != null
                    && rcn.getPaisNacimientoInscrito() != null
                    && rcn.getDeptoNacimientoInscrito() != null) {
                this.listadoMunicipios = reemplazoRCNServicio.consultarListaMunicipios(rcn.getPaisNacimientoInscrito(), rcn.getDeptoNacimientoInscrito());

                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "mainForm:datosNac_municipioNacimiento"));
            }
            if (rcn.getNumeroDocIdentidadInscrito() != null
                    && rcn.getDeptoNacimientoInscrito() != null
                    && rcn.getMpioNacimientoInscrito() != null) {
                this.listadoCorregimiento = reemplazoRCNServicio.consultarListaCorregimientos(rcn.getDeptoNacimientoInscrito(), rcn.getMpioNacimientoInscrito());
            }
            if (rcn.getNumeroDocIdentidadInscrito() != null) {
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "mainForm:datosNac_corregimientoNacimiento",
                        "mainForm:datosNac_factorRh",
                        "mainForm:datosNac_grupoSanguineo",
                        "mainForm:datosNac_grabarParticula"));
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Método que valida la vigencia del inscrito cargado en la búsqueda del
     * registro.
     * @param vigencia vigencia del documento.
     */
    public void validarVigenciaInscrito(String vigencia) {
        String validacionVigencia = vigencia;
        int contador = 0;
        for (Notas motivo : motivos) {
            if (motivo.getCodNota().equals(Integer.parseInt(getConfigProperty("NOTA_CORR_FECHA_HORA_NAC")))) {
                contador++;
            }
            if (motivo.getCodNota().equals(Integer.parseInt(getConfigProperty("NOTA_CAMBIO_SEXO")))) {
                contador++;
            }
        }
        if (contador != 2) {
            if (validacionVigencia != null && !validacionVigencia.equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_0"))) {
                if (validacionVigencia.equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1"))) {
                    //Se valida la existencia del inscrito en ANI como vigencia de documento.
                    reemplazoRCNServicio.validarVigencia(rcn, reemplazoRCNServicio.getItemReemplazoRcn());
                }
            }
        }
    }

    /**
     * Método que realiza un formato a la fecha actual y devuelve una cadena de texto.
     * @return devuelve la fecha actual formateada.
     */
    public String getFechaFormateadaValidate() {
        formatter = DateTimeFormatter.ofPattern("d/M/yy");
        return formatter.format(LocalDateTime.now());
    }

    /**
     * Método que valida información de la madre del inscrito.
     * @param e evento generado.
     */
    public void validarDocumentoMadre(ValueChangeEvent e) {
        rcn.setNumDocIdentidadMadre(String.valueOf(e.getNewValue()));
        char identificador = PropertyGetter.getConfigProperty("IDENTIFICADOR_MADRE").charAt(0);
        if (rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                || rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
            rcn = reemplazoRCNServicio.validarDocumentoPadres(rcn, identificador, reemplazoRCNServicio.getItemReemplazoRcn());
            actualizarVistaMadre(rcn.getPrimerApellidoMadre(), rcn.getParticulaMadre(), rcn.getSegundoApellidoMadre(),
                    rcn.getPrimerNombreMadre(), rcn.getSegundoNombreMadre(),
                    rcn.getPrimeraNacionalidadMadre() != null && rcn.getPrimeraNacionalidadMadre().getCodPais() != null
                    ? rcn.getPrimeraNacionalidadMadre().getCodPais().toString() : "",
                    rcn.getSegundaNacionalidadMadre() != null && rcn.getSegundaNacionalidadMadre().getCodPais() != null
                    ? rcn.getSegundaNacionalidadMadre().getCodPais().toString() : "");
            if (!Utilidades.isEmptyOrNullable(rcn.getNumDocIdentidadMadre())
                    && !Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadPadre())
                    && !Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoMadre())) {
                validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("TIPO_IMPLICADOS_PADRES"));
            }
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosMadre",
                "mainForm:datosMadre_numeroDocumento",
                "mainForm:datosMadre_primerApellido",
                "mainForm:datosMadre_particula",
                "mainForm:datosMadre_segundoApellido",
                "mainForm:datosMadre_primerNombre",
                "mainForm:datosMadre_segundoNombre",
                "mainForm:labelNacionalidad1Madre"));
    }

    /**
     * Método que valida información del padre del inscrito.
     * @param e evento generado.
     */
    public void validarDocumentoPadre(ValueChangeEvent e) {
        rcn.setNumeroDocIdentidadPadre(String.valueOf(e.getNewValue()));
        char identificador = PropertyGetter.getConfigProperty("IDENTIFICADOR_PADRE").charAt(0);
        if (rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)
                || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(TARJETA_DE_IDENTIDAD)
                || rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
            rcn = reemplazoRCNServicio.validarDocumentoPadres(rcn, identificador, reemplazoRCNServicio.getItemReemplazoRcn());
            actualizarVistaPadre(rcn.getPrimerApellidoPadre(), rcn.getSegundoApellidoPadre(),
                    rcn.getPrimerNombrePadre(), rcn.getSegundoNombrePadre(),
                    rcn.getPrimeraNacionalidadPadre() != null && rcn.getPrimeraNacionalidadPadre().getCodPais() != null
                    ? rcn.getPrimeraNacionalidadPadre().getCodPais().toString() : "",
                    rcn.getSegundaNacionalidadPadre() != null && rcn.getSegundaNacionalidadPadre().getCodPais() != null
                    ? rcn.getSegundaNacionalidadPadre().getCodPais().toString() : "");
            if (!Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadPadre())
                    && !Utilidades.isEmptyOrNullable(rcn.getNumDocIdentidadMadre())
                    && !Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoPadre())) {
                validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("TIPO_IMPLICADOS_PADRES"));
            }
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:datosPadre",
                    "mainForm:datosPadre_tipoDocumento",
                    "mainForm:datosPadre_numeroDocumento",
                    "mainForm:datosPadre_primerApellido",
                    "mainForm:datosPadre_primerNombre",
                    "mainForm:datosPadre_segundoNombre",
                    "mainForm:datosPadre_primeraNacionalidad"));
        }
    }

    /**
     * Método que valida información del declarante del registro.
     * @param e evento recibido de la vista.
     */
    public void validarDocumentoDeclarante(ValueChangeEvent e) {
        rcn.setNumDocIdentidadDeclarante(String.valueOf(e.getNewValue()));
        try {
            if (rcn.getClaseDocIdentidadDeclarante() != null) {
                rcn = reemplazoRCNServicio.validarDocumentoDeclarante(this.rcn, reemplazoRCNServicio.getItemReemplazoRcn());
                validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE"));
                actualizarVistaDeclarante(rcn.getPrimerApellidoDeclarante(), rcn.getParticulaDeclarante(), rcn.getSegundoApellidoDeclarante(),
                        rcn.getPrimerNombreDeclarante(), rcn.getSegundoNombreDeclarante());
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "mainForm:panelDenunciante",
                        "mainForm:denuncNat_claseDocIdent",
                        "mainForm:denuncNat_docIdentidad",
                        "mainForm:denuncNat_primerApellido",
                        "mainForm:denuncNat_particula",
                        "mainForm:denuncNat_segundoApellido",
                        "mainForm:denuncNat_primerNombre",
                        "mainForm:denuncNat_segundoNombre"));
            }else{
                reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                reemplazoRCNServicio.getContexto().execute("limpiarNumDocDeclarante;");
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /**
     * Método para gestionar la actualización en la vista para pestaña declarante.
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param particula
     * @param apellido2
     */
    public void actualizarVistaDeclarante(String apellido1, String particula, String apellido2, 
            String nombre1, String nombre2) { 
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String particulaDeclarante = (particula == null) ? "" : escapeJavaScript(particula);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String script = "actualizarCamposDeclarante('" + primerApellido + "', '" + particulaDeclarante 
                + "','" + segundoApellido + "','" + primerNombre + "','" + segundoNombre + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para gestionar la actualización en la vista para pestaña madre.
     * @param apellido1
     * @param particula
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param nacionalidad1
     * @param nacionalidad2 
     */
    public void actualizarVistaMadre(String apellido1, String particula, String apellido2, String nombre1,
            String nombre2, String nacionalidad1, String nacionalidad2) {
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String particulaMadre = (particula == null) ? "" : escapeJavaScript(particula);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primeraNacionalidad = (nacionalidad1 == null) ? "" : escapeJavaScript(nacionalidad1);
        String segundaNacionalidad = (nacionalidad2 == null) ? "" : escapeJavaScript(nacionalidad2);
        String script = "actualizarCamposMadre('" + primerApellido + "', '" + particulaMadre + "','"
                + segundoApellido + "','" + primerNombre + "','" + segundoNombre + "','" + primeraNacionalidad
                + "','" + segundaNacionalidad + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para gestionar la actualización en la vista para pestaña padre.
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param nacionalidad1
     * @param nacionalidad2 
     */
    public void actualizarVistaPadre(String apellido1, String apellido2, String nombre1, String nombre2,
            String nacionalidad1, String nacionalidad2) {
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primeraNacionalidad = (nacionalidad1 == null) ? "" : escapeJavaScript(nacionalidad1);
        String segundaNacionalidad = (nacionalidad2 == null) ? "" : escapeJavaScript(nacionalidad2);
        String script = "actualizarCamposPadre('" + primerApellido + "', '" + segundoApellido
                + "','" + primerNombre + "','" + segundoNombre + "','" + primeraNacionalidad + 
                "','" + segundaNacionalidad + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para gestionar la actualización en la vista para pestaña inscrito.
     * @param apellido1
     * @param particula
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param sexo
     * @param fecha
     * @param hora
     * @param grupo
     * @param factor
     * @param filiacion
     * @param nacionalidad1
     * @param nacionalidad2
     * @param pais
     * @param departamento
     * @param municipio
     * @param corregimiento
     * @param reconocimiento
     * @param funcionario 
     */
    public void actualizarVistaInscrito(String apellido1, String particula, String apellido2, String nombre1, 
            String nombre2, String sexo, String fecha, String hora, String grupo, String factor, 
            String filiacion, String nacionalidad1, String nacionalidad2, String pais, String departamento,
            String municipio, String corregimiento, String reconocimiento, String funcionario) {
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String particulaInscrito = (particula == null) ? "" : escapeJavaScript(particula);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String sexoInscrito = (sexo == null) ? "" : escapeJavaScript(sexo);
        String fechaNacimiento = (fecha == null) ? "" : escapeJavaScript(fecha);
        String horaNacimiento = (hora == null) ? "" : escapeJavaScript(hora);
        String grupoSanguineo = (grupo == null) ? "" : escapeJavaScript(grupo);
        String factorRH = (factor == null) ? "" : escapeJavaScript(factor);
        String tipoFiliacion = (filiacion == null) ? "" : escapeJavaScript(filiacion);
        String primeraNacionalidad = (nacionalidad1 == null) ? "" : escapeJavaScript(nacionalidad1);
        String segundaNacionalidad = (nacionalidad2 == null) ? "" : escapeJavaScript(nacionalidad2);
        String paisNacimiento = (pais == null) ? "" : escapeJavaScript(pais);
        String departamentoNacimiento = (departamento == null) ? "" : escapeJavaScript(departamento);
        String municipioNacimiento = (municipio == null) ? "" : escapeJavaScript(municipio);
        String corregimientoNacimineto = (corregimiento == null) ? "" : escapeJavaScript(corregimiento);
        String reconocimientoPaterno = (reconocimiento == null) ? "" : escapeJavaScript(reconocimiento);
        String funcionarioReconocimiento = (funcionario == null) ? "" : escapeJavaScript(funcionario);
        String script = "actualizarCamposInscrito('" + primerApellido + "', '" + particulaInscrito + "', '" + segundoApellido
                + "','" + primerNombre + "','" + segundoNombre + "','" + sexoInscrito + "','" + fechaNacimiento
                + "','" + horaNacimiento + "','" + grupoSanguineo + "','" + factorRH + "','" + tipoFiliacion 
                + "','" + primeraNacionalidad + "','" + segundaNacionalidad + "','" + paisNacimiento + "','" + departamentoNacimiento 
                + "','" + municipioNacimiento + "','" + corregimientoNacimineto + "','" + reconocimientoPaterno + "','" 
                + funcionarioReconocimiento + "');";
        RequestContext.getCurrentInstance().execute(script);
    }
    
    /**
     * Método para procesar los datos para generar script.
     */
    private String escapeJavaScript(String input) {
        return input.replace("'", "\\'");
    }

    /**
     * Método que actualiza los campos del formulario del testigo uno.
     */
    public void actualizarCampoTestigoUno() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:panelDatosDeTestigos",
                "mainForm:claseDocTestigoUno",
                "mainForm:datosTestigoUno_numeroDocumento",
                "mainForm:datosTestigoUno_primerApellido",
                "mainForm:datosTestigoUno_particula",
                "mainForm:datosTestigoUno_segundoApellido",
                "mainForm:datosTestigoUno_primerNombre",
                "mainForm:datosTestigoUno_segundoNombre"));
    }

    /**
     * Método que actualiza los campos del formulario del testigo dos.
     */
    public void actualizarCampoTestigoDos() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:panelDatosDeTestigos",
                "mainForm:claseDocTestigoDos",
                "mainForm:datosTestigoDos_numeroDocumento",
                "mainForm:datosTestigoDos_primerApellido",
                "mainForm:datosTestigoDos_particula",
                "mainForm:datosTestigoDos_segundoApellido",
                "mainForm:datosTestigoDos_primerNombre",
                "mainForm:datosTestigoDos_segundoNombre"));
    }

    /**
     * Método que actualiza los campos del formulario del inscrito.
     */
    public void actualizarCampoInscrito() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosInscrito",
                "mainForm:datosNac_particula",
                "mainForm:datosNac_Sexo",
                "mainForm:datosNac_datosApellido",
                "mainForm:datosNac_numeroDocumento",
                "mainForm:datosNac_primerApellido",
                "mainForm:datosNac_segundoApellido",
                "mainForm:datosNac_primerNombre",
                "mainForm:labelFechaNac",
                "mainForm:datosNac_tipoFiliacion",
                "mainForm:datosNac_segundoNombre",
                "mainForm:datosNac_paisNacimiento",
                "mainForm:datosNac_deptoNacimiento",
                "mainForm:datosNac_municipioNacimiento",
                "mainForm:datosNac_corregimientoNacimiento",
                "mainForm:datosNac_fechaNacimiento",
                "mainForm:datosNac_horaNacimiento",
                "mainForm:datosNac_grupoSanguineo",
                "mainForm:datosNac_primeraNacionalidad",
                "mainForm:datosNac_factorRh"));
    }

    /**
     * Método que realiza un formato a la fecha de inscripción del registro y
     * devuelve una cadena de texto.
     * @return devuelve la fecha actual formateada.
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        if (fechaInscripcionReemplazo != null) {
            return sdf.format(fechaInscripcionReemplazo);
        }
        return "";
    }

    /**
     * Método que valida la particula de la madre del inscrito.
     * @param e evento generado.
     */
    public void validarParticulaMadre(ValueChangeEvent e) {
        this.actualizarCamposVista(Arrays.asList("mainForm:datosMadre_segundoApellido"));
        if (!PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA").equals(e.getNewValue()) 
                && !TARJETA_DE_IDENTIDAD.equals(rcn.getClaseDocIdentidadMadre().getClaseDoc())) {
            this.setSegundoApellMadreRequerido(true);
        } else {
            this.setSegundoApellMadreRequerido(false);
        }
    }

    /**
     * Método que carga los datos de la oficina en la sesión iniciada.
     */
    private void cargarOficina() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();

            this.oficina = (Oficina) sessionMap.get("oficina");
            Mpio municipio = (Mpio) sessionMap.get("mpioOficina");
            Oficina oficinaAutoriza;
            if (this.oficina.getCodOficinaAutoriza() == null) {
                oficinaAutoriza = reemplazoRCNServicio.consultarOficina(this.oficina.getCodOficina());
            } else {
                oficinaAutoriza = reemplazoRCNServicio.consultarOficina(this.oficina.getCodOficinaAutoriza());
            }
            OficinaCompletoDTO oficina = new OficinaCompletoDTO(this.oficina, oficinaAutoriza);
            oficina.setCodMunicipio(municipio.getCodMpio());
            oficina.setDescMunicipio(municipio.getDescripcion());
            setDatosOficina(oficina);

            this.oficina.setMpioDescripcion(oficina.getDescMunicipio());
            rcn.setCodOficina(this.oficina);
            rcn.setCodOficinaAutoriza(oficinaAutoriza);

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error interno", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Método que almacena el valor seleccionado en la lista de tipo de filiación.
     * @param e evento generado.
     */
    public void mostrarFuncionarioReconocimiento(ValueChangeEvent e) {
        rcn.setTipoFiliacion((TipoFiliacion) e.getNewValue());
        validarFuncionarioReconocimiento(rcn.getTipoFiliacion());
    }

    /**
     * Método que habilita o deshabilita los campos de selección de
     * reconocimiento paterno según el tipo de filiación recibido.
     * @param tipoFiliacion tipo filiación seleccionado.
     */
    public void validarFuncionarioReconocimiento(TipoFiliacion tipoFiliacion) {
        //this.configurarOpcionesNotas((TipoFiliacion) e.getNewValue(), (TipoFiliacion) e.getOldValue());
        rcn.setTipoFiliacion((TipoFiliacion) tipoFiliacion);
        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance()); 
        if (rcn.getTipoFiliacion().getCodTipoFiliacion() == PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO").charAt(0)
                || rcn.getTipoFiliacion().getCodTipoFiliacion() == PropertyGetter.getConfigProperty("FILIACION_LEGITIMO").charAt(0)) {
            reemplazoRCNServicio.getContexto().execute("borrarGrupoRequerido({grupoLabel: 'reconoce'});");
            rcn.setReconocimientoPaterno('0');
            bloqueoReconocimientoPaterno = true;
            bloquearFuncionarioReconocimiento = false;
            rcn.setFuncionarioReconocimiento("");
        } else {
            if (rcn.getTipoFiliacion().getCodTipoFiliacion() == PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO").charAt(0)) {
                reemplazoRCNServicio.getContexto().execute("borrarGrupoRequerido({grupoLabel: 'reconoce'});");
                rcn.setReconocimientoPaterno('1');
                bloqueoReconocimientoPaterno = true;
                bloquearFuncionarioReconocimiento = true;
                rcn.setFuncionarioReconocimiento(reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina));
            } else {
                if (rcn.getTipoFiliacion().getCodTipoFiliacion() == PropertyGetter.getConfigProperty("EXPOSITO_O_HIJO_DE_PADRES_DESCONOCIDOS").charAt(0)) { 
                    rcn.setReconocimientoPaterno(null);
                    bloqueoReconocimientoPaterno = false;
                    bloquearFuncionarioReconocimiento = false;
                    rcn.setFuncionarioReconocimiento("");
                }
            }
        }
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:datosNac_reconocimientoPaterno",
                "mainForm:funcionarioAntqQuien",
                "mainForm:grupoDetallePaterno"));
    }

    /**
     * Método que habilita o deshabilita los campos de selección de
     * reconocimiento paterno según el tipo de filiación recibido.
     * @param e evento generado.
     */
    public void validarReconocimientoParterno(ValueChangeEvent e) {

        rcn.setReconocimientoPaterno((Character) e.getNewValue());

        if (rcn.getReconocimientoPaterno() == PropertyGetter.getConfigProperty("RECONOCIMIENTO_PATERNO").charAt(0)) {
            rcn.setFuncionarioReconocimiento(reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina));
            bloquearFuncionarioReconocimiento = true;
        } else {
            rcn.setFuncionarioReconocimiento("");
            bloquearFuncionarioReconocimiento = false;
        }
    }

    /**
     * Método que habilita la vista de la pestaña libro de varios al seleccionar
     * la nota libro de varios en la pestaña de notas.
     */
    public void vistaLibroVariosTablaNotas() {
        activaLibroVarios = false;
        //Quitar la nota de libro de varios
        for (NotasDTO n : reemplazoRCNServicio.getListadoNotasDTO()) {
            if (n.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS) && n.isSeleccionado()) {
                activaLibroVarios = true;              
                break;
            }
        }
        for (Notas motivo : motivos) {
            if(motivo.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)){
                activaLibroVarios = true;
            }
        }
        this.numeroPestanias = activaLibroVarios ? 10 : 9;
        RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
    }

    /**
     * Genera el PDF del RCN con los datos configurados en el registro.
     * @param descargar Booleano si debe descargar el PDF.
     * @return {@code StreamedContent} del PDF del borrador RCN.
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        LOG.log(Level.INFO, "Reemplazo Serial RCN  - imprimir borrador inicio  {0}", super.getUserLogin());

        this.getRcn().setTipoEventoRCx(reemplazoRCNServicio.consultarTipoEventoRCx("RS"));
        this.getRcn().setEstadoProceso(reemplazoRCNServicio.consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));

        Map<String, Object> parameters;
        LOG.log(Level.INFO, "Reemplazo Serial RCN  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
        parameters = loadParametersReport(rcn);
        if (descargar) {
            String str = (String) parameters.get("NOTAS_STRING");
            str = str.replace(";", "");
            parameters.put("NOTAS_STRING", str);
        }
        LOG.log(Level.INFO, "Reemplazo Serial RCN  - imprimir borrador fin cargar parametros  {0}", super.getUserLogin());

        try {
            return this.getBorradorRcnBean().mostrarBorrador(rcn, parameters);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Archivo no existe", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }

        return null;
    }

    /**
     * Método que realiza el intercambio de apellidos del inscrito.
     */
    public void intercambiarApellidos() {

        if (rcn.getPrimerApellidoInscrito() != null && rcn.getSegundoApellidoInscrito() != null) {
            if (!"".equals(rcn.getPrimerApellidoInscrito()) && !"".equals(rcn.getSegundoApellidoInscrito())) {
                intercambioApellido = !intercambioApellido;
                String temp = rcn.getPrimerApellidoInscrito();
                rcn.setPrimerApellidoInscrito(rcn.getSegundoApellidoInscrito());
                rcn.setSegundoApellidoInscrito(temp);
            }
        }
        if (!"".equals(rcn.getPrimerApellidoInscrito()) && "".equals(rcn.getSegundoApellidoInscrito())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "exprcn.error.inscrito.apellido2",
                    FacesMessage.SEVERITY_ERROR, "");
            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
            reemplazoRCNServicio.getContexto().execute("goToTop();");
        }
    }

    /**
     * Método que realiza la validación de los apellidos de los padres e inscrito.
     * @return boolean resultado validación.
     */
    public boolean validarApellidos() {
        boolean apellidosValidos = true;
        String validar = "";
        String primerApellido = this.intercambioApellido ? this.rcn.getPrimerApellidoMadre() : this.rcn.getPrimerApellidoPadre();
        String segundoApellido = this.intercambioApellido ? this.rcn.getPrimerApellidoPadre() : this.rcn.getPrimerApellidoMadre();

        if (!"".equals(segundoApellido) && "".equals(primerApellido)) {
            validar = "m";
        }
        if ("".equals(segundoApellido) && !"".equals(primerApellido)) {
            validar = "p";
        }
        if (segundoApellido != null && primerApellido != null
                && !"".equals(segundoApellido) && !"".equals(primerApellido)) {

            if (!this.isValidoApellidosPadreYMadre(this.rcn)) {
                reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                reemplazoRCNServicio.getContexto().execute("modalApellidos();");
                apellidosValidos = true;// cambio a false para hacerlo obligatorio
            }
        } else {//Valida cuando solo hay uno de los padres
            if ("p".equals(validar)) {
                if (!primerApellido.equals(this.rcn.getPrimerApellidoInscrito())) {
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalApellidos();");
                    apellidosValidos = true;// cambio a false para hacerlo obligatorio
                }
            } else {
                if ("m".equals(validar)) {
                    if (!segundoApellido.equals(this.rcn.getSegundoApellidoInscrito())) {
                        reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                        reemplazoRCNServicio.getContexto().execute("modalApellidos();");
                        apellidosValidos = true;// cambio a false para hacerlo obligatorio
                    }
                }
            }
        }
        return apellidosValidos;
    }

    /**
     * Método que realiza el cambio de partícula en la casilla de verificación de grabación con partícula.
     */
    public void cambioParticula() {
        actualizarCampoInscrito();
        if (grabarParticula) {
            rcn.setParticulaInscrito(getCambiosParticula()[0] != null ? getCambiosParticula()[0] : rcn.getParticulaInscrito());
        } else {
            cambiosParticula[0] = rcn.getParticulaInscrito();
            rcn.setParticulaInscrito(PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA"));
        }
    }
    
    /**
     * Método que valida los primeros apellidos de los padres con los apellidos del inscrito.
     * @return booleano de la verificación de los apellidos.
     * @param rcn objeto rcn actual.
     */
    private Boolean isValidoApellidosPadreYMadre(Rcn rcn) {

        Boolean response = false;
        String primerApellidoInscrito = rcn.getPrimerApellidoInscrito();
        String segundoApellidoInscrito = rcn.getSegundoApellidoInscrito();
        String apellidoPadre = rcn.getPrimerApellidoPadre();
        String apellidoMadre = rcn.getPrimerApellidoMadre();

        if (this.mostrarBotonIntercambiarApellidos) {
            response = (apellidoPadre.equals(primerApellidoInscrito) || apellidoPadre.equals(segundoApellidoInscrito))
                    && (apellidoMadre.equals(primerApellidoInscrito) || apellidoMadre.equals(segundoApellidoInscrito));
        } else {
            response = primerApellidoInscrito.equals(apellidoPadre) && segundoApellidoInscrito.equals(apellidoMadre);
        }

        return response;
    }

    /**
     * Método que configura el objeto que se usará para la construcción del PDF.
     * <p>Modificación</p>
     * <p>HU-91 se modifica método de loadParametersReport para remover el motivo corrección de sexo.</p>
     * <p>Autor David Santana - Nitolo - 28/11/2023.</p>
     * @param rcn regsitro del que obtienen los datos de construcción.
     * @return {@code Map<String, Object>} con los datos que se usarán en la
     * generación del PDF.
     */
    private Map<String, Object> loadParametersReport(Rcn rcn) {

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codOficina", this.getDatosOficina() != null &&
                !Utilidades.isEmptyOrNullable(this.getDatosOficina().getCodOficina()) 
                ? this.getDatosOficina().getCodOficina() : "");
        parameters.put("codOficinaP1", this.getDatosOficina()!= null 
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getCodOficina()) 
                ? this.getDatosOficina().getCodOficina().substring(0, 1) : "");
        parameters.put("codOficinaP2", this.getDatosOficina()!= null 
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getCodOficina()) 
                ? this.getDatosOficina().getCodOficina().substring(1, 2) : "");
        parameters.put("codOficinaP3", this.getDatosOficina()!= null 
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getCodOficina()) 
                ? this.getDatosOficina().getCodOficina().substring(2, 3) : "");
        parameters.put("NombreOficina", this.getDatosOficina()!= null 
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getDescripcion()) 
                ? this.getDatosOficina().getDescripcion() : "");
        parameters.put("tipoOficina", this.getDatosOficina() != null 
                && this.getDatosOficina().getTipoOficina() != null
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getTipoOficina().getTipoOficina())
                ? this.getDatosOficina().getTipoOficina().getTipoOficina() : "");
        parameters.put("PaisOficina", this.getDatosOficina() != null 
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getDescPais())
                ? this.getDatosOficina().getDescPais() : "");
        parameters.put("codDptoOficina", this.getDatosOficina() != null 
                && this.getDatosOficina().getCodDepto() != null
                ? this.getDatosOficina().getCodDepto().intValue() : "");
        parameters.put("DptoOficina", this.getDatosOficina() != null
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getDescDpto())
                ? this.getDatosOficina().getDescDpto() : "");
        parameters.put("MpioOficina", this.getDatosOficina() != null
                && !Utilidades.isEmptyOrNullable(this.getDatosOficina().getDescMunicipio())
                ? this.getDatosOficina().getDescMunicipio() : "");
        parameters.put("SERIAL", !Utilidades.isEmptyOrNullable(rcn.getSerial()) ? rcn.getSerial() : "");
        parameters.put("fechaInscripcion", rcn.getFechaInscripcion() != null ? rcn.getFechaInscripcion() : "");
        LOG.log(Level.INFO, "ReemplazoRCN - fecha: {0} ", rcn.getFechaInscripcion() != null ? rcn.getFechaInscripcion() : "");
        //HU-86 Inicio.
        if (rcn.getFechaInscripcion() == null) {
            if (getMostrarConfirmacionImprimirBorradorEdicion()) {
                rcn.setFechaInscripcion(new Date());
            }
        }
        //HU-86 FIn.
        parameters.put("annoInscripcion", rcn.getFechaInscripcion() != null 
                ? DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy") : "");
        long mesInscrip = Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "MM"));
        mesInscrip = (mesInscrip > 9) ? mesInscrip : mesInscrip % 10;
        parameters.put("mesInscripcion", mesInscrip);
        int diaInscrip = Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd"));
        diaInscrip = (diaInscrip > 9) ? diaInscrip : diaInscrip % 10;
        parameters.put("diaInscripcion", String.valueOf(diaInscrip));
        parameters.put("claseDocIdentidadInscrito", (rcn.getClaseDocIdentidadInscrito() != null) ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "");
        parameters.put("numeroDocIdentidadInscrito", !Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadInscrito())
                ? rcn.getNumeroDocIdentidadInscrito() : "");
        parameters.put("primerApellidoInscrito", !Utilidades.isEmptyOrNullable(rcn.getPrimerApellidoInscrito())
                ? rcn.getPrimerApellidoInscrito() : "");

        Particula particula = new Particula();
        JpaGenericController<Particula> particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaInscrito()));
        parameters.put("particulaInscrito", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        parameters.put("segundoApellidoInscrito", rcn.getSegundoApellidoInscrito());
        parameters.put("primerNombreInscrito", rcn.getPrimerNombreInscrito());
        parameters.put("segundoNombreInscrito", rcn.getSegundoNombreInscrito());
        parameters.put("sexo", rcn.getSexo() != null && !Utilidades.isEmptyOrNullable(rcn.getSexo().getCodSexo()) 
                ? rcn.getSexo().getCodSexo() : "");

        Sexo sexo = null;
        if (rcn.getSexo()!= null && rcn.getSexo().getCodSexo() != null) {
            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
            sexo = daoSexo.find(rcn.getSexo().getCodSexo());
        }
        parameters.put("sexoDescripcion", (sexo == null ? "" : sexo.getDescripcion()));

        parameters.put("codGrupoSang", rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null
                && !Utilidades.isEmptyOrNullable(rcn.getGrupoSang().getGrupoSangPK().getGrupoSang())
                ? rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() : "");
        parameters.put("factorRh", rcn.getGrupoSang() != null && rcn.getGrupoSang().getGrupoSangPK() != null
                && !Utilidades.isEmptyOrNullable(rcn.getGrupoSang().getGrupoSangPK().getFactorRh())
                ? rcn.getGrupoSang().getGrupoSangPK().getFactorRh() : "");
        boolean tieneFechNac = rcn.getFechaNacimientoInscrito() != null;
        parameters.put("annoNacimiento", tieneFechNac ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy") : "0000");
        long mesNac = tieneFechNac ? Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "MM")) : 0;
        mesNac = (mesNac > 9) ? mesNac : mesNac % 10;
        parameters.put("mesNacimiento", mesNac != 0 ? mesNac : 01);
        int diaNac = tieneFechNac ? Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd")) : 0;
        diaNac = (diaNac > 9) ? diaNac : diaNac % 10;
        parameters.put("diaNacimiento", diaNac != 0 ? String.valueOf(diaNac) : "00");
        // parameters.put("paisNacimiento", rcn.getPaisNacimientoInscrito().getDescripcion());
        parameters.put("paisNacimiento", rcn.getPaisNacimientoInscrito() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
        parameters.put("codDptoNacimiento", rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito().getCodDepto().intValue() : "0");
        parameters.put("deptoNacimiento", rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
        parameters.put("mpioNacimiento", rcn.getMpioNacimientoInscrito() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");
        parameters.put("codCorregNacimiento", rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito().getCodCorreg() : "0");
        parameters.put("corregNacimiento", rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito().getDescripcion() : "");
        parameters.put("claseDocIdentidadMadre", rcn.getClaseDocIdentidadMadre() != null 
                && !Utilidades.isEmptyOrNullable(rcn.getClaseDocIdentidadMadre().getClaseDoc())
                ? rcn.getClaseDocIdentidadMadre().getClaseDoc() : "");
        parameters.put("numDocIdentidadMadre", rcn.getNumDocIdentidadMadre());
        parameters.put("primerApellidoMadre", rcn.getPrimerApellidoMadre());

        particula = new Particula();
        particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaMadre()));
        parameters.put("particulaMadre", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
//        parameters.put("particulaMadre", "");
        parameters.put("segundoApellidoMadre", rcn.getSegundoApellidoMadre());
        parameters.put("primerNombreMadre", rcn.getPrimerNombreMadre());
        parameters.put("segundoNombreMadre", rcn.getSegundoNombreMadre());
        parameters.put("claseDocIdentidadPadre", rcn.getClaseDocIdentidadPadre() != null 
                && !Utilidades.isEmptyOrNullable(rcn.getClaseDocIdentidadPadre().getClaseDoc())
                ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : "");
        try {
            parameters.put("numeroDocIdentidadPadre", rcn.getNumeroDocIdentidadPadre());
        } catch (Exception e) {
            parameters.put("numeroDocIdentidadPadre", "10");

        }
        parameters.put("primerApellidoPadre", rcn.getPrimerApellidoPadre());
        parameters.put("segundoApellidoPadre", rcn.getSegundoApellidoPadre());
        parameters.put("primerNombrePadre", rcn.getPrimerNombrePadre());
        parameters.put("segundoNombrePadre", rcn.getSegundoNombrePadre());
        parameters.put("tipoDeclarante", rcn.getTipoDeclarante());
        parameters.put("tipoDeclaranteJuridico", (rcn.getTipoDeclaranteJuridico() != null) ? rcn.getTipoDeclaranteJuridico().getDescripcion() : null);
        parameters.put("claseDocIdentidadDeclarante", (rcn.getClaseDocIdentidadDeclarante() != null) ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : "");
        parameters.put("numDocIdentidadDeclarante", rcn.getNumDocIdentidadDeclarante());
        parameters.put("primerApellidoDeclarante", rcn.getPrimerApellidoDeclarante());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaDeclarante())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaDeclarante()));
            parameters.put("particulaDeclarante", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaDeclarante", "");
        }

        parameters.put("segundoApellidoDeclarante", rcn.getSegundoApellidoDeclarante());
        parameters.put("primerNombreDeclarante", rcn.getPrimerNombreDeclarante());
        parameters.put("segundoNombreDeclarante", rcn.getSegundoNombreDeclarante());
        parameters.put("claseDocIdentidadTestigo1", (rcn.getClaseDocIdentidadTestigo1() != null) ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
        parameters.put("numDocIdentidadTestigo1", rcn.getNumDocIdentidadTestigo1());
        parameters.put("primerApellidoTestigo1", rcn.getPrimerApellidoTestigo1());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaTestigo1())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaTestigo1()));
            parameters.put("particulaTestigo1", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo1", "");
        }

        parameters.put("segundoApellidoTestigo1", rcn.getSegundoApellidoTestigo1());
        parameters.put("primerNombreTestigo1", rcn.getPrimerNombreTestigo1());
        parameters.put("segundoNombreTestigo1", rcn.getSegundoNombreTestigo1());
        parameters.put("claseDocIdentidadTestigo2", (rcn.getClaseDocIdentidadTestigo2() != null) ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
        parameters.put("numDocIdentidadTestigo2", rcn.getNumDocIdentidadTestigo2());
        parameters.put("primerApellidoTestigo2", rcn.getPrimerApellidoTestigo2());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaTestigo2())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaTestigo2()));
            parameters.put("particulaTestigo2", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo2", "");
        }

        parameters.put("segundoApellidoTestigo2", rcn.getSegundoApellidoTestigo2());
        parameters.put("primerNombreTestigo2", rcn.getPrimerNombreTestigo2());
        parameters.put("segundoNombreTestigo2", rcn.getSegundoNombreTestigo2());
        parameters.put("primeraNacionalidadMadre", (rcn.getPrimeraNacionalidadMadre() != null)
                ? rcn.getPrimeraNacionalidadMadre().getDescripcion() : "");
        parameters.put("primeraNacionalidadPadre", (rcn.getPrimeraNacionalidadPadre() != null)
                ? rcn.getPrimeraNacionalidadPadre().getDescripcion() : "");
        String descripcionDocAntecedente = "";
        for(TipoAntecedenteNotaRCx m : motivosReemplazo){
            if(m.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente())){
                descripcionDocAntecedente = m.getTipoDocAntecedente().getDescripcion();
            }
        }
        parameters.put("tipoDocAntecedente", descripcionDocAntecedente);
        parameters.put("numCertificadoNacidoVivo", rcn.getNumCertificadoNacidoVivo());
        parameters.put("reconocimientoPaterno", rcn.getReconocimientoPaterno().toString());
        parameters.put("funcionarioReconocimiento", rcn.getFuncionarioReconocimiento());
        parameters.put("nombreFuncionarioAutoriza", rcn.getNombreFuncionarioAutoriza());

        if (!Utilidades.isEmptyOrNullable(rcn.getNotas())) {
            List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
            Map<String, String> aReemplazar = new HashMap<>();

            if (notas != null) {

                Iterator<Notas> recorrer = notas.iterator();

                boolean notaRemovida = false;
                boolean notaRemovida2 = false;
                boolean notaRemovida3 = false;

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + n.getCodNota() + ",")) {
                        recorrer.remove();
                        notaRemovida = true;
                    }
                }

                recorrer = notas.iterator();
                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (notaRemovida && (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS_2").contains("," + n.getCodNota() + ","))) {
                            recorrer.remove();
                        }
                    }
                }
                //HU-91 Inicio.
                recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO").equals("" + n.getCodNota())) {
                            recorrer.remove();
                        }
                    }
                //HU-91 Fin.
            }
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            parameters.put("NOTAS_STRING", notasString);
            LOG.log(Level.INFO, "ReemplazoRCN - NOTAS: {0} ", notasString);
            LOG.log(Level.INFO, "ReemplazoRCN - Notas length: {0} ", notasString.length());
            this.setSizeNota(notasString.length());

        } else {
            parameters.put("NOTAS_STRING", "");
        }
        parameters.put("notas", rcn.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcn.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcn.getNotas()).size()));
        parameters.put("tipoEventoRCx", rcn.getTipoEventoRCx().getDescripcion());
        parameters.put("estadoProceso", rcn.getEstadoProceso().getDescripcion());
        parameters.put("fechaNacimientoInscritoINV", "");
        parameters.put("fechaInscripcionINV", "");
        return parameters;
    }

    /**
     * Método que valida la partícula del inscrito.
     * @param e evento generado.
     */
    public void validarParticulaInscrito(ValueChangeEvent e) {

        if (!"0".equals(e.getNewValue()) && e.getNewValue() != null) {
            this.setSegundoApellInscritroRequerido(true);
        } else {
            this.setSegundoApellInscritroRequerido(false);
        }
    }
    
    /**
     * Validador de campos obligatorios en el libro de varios.
     * @param context Contexto de la aplicación.
     * @param component UIComponent que contiene referencia a todos los
     * componentes de la aplicación.
     * @param value Valor del componente.
     */
    public void validarCamposLibroVarios(FacesContext context, UIComponent component, java.lang.Object value) {

        Map<String, Object> atributos = component.getAttributes();
        String componenteId = component.getClientId();

        //UIInput
        UIInput claseDocumentoRegistradoI = (UIInput) atributos.get("claseDocumentoRegistrado");
        UIInput numeroDocumentoRegistradoI = (UIInput) atributos.get("numeroDocumentoRegistrado");
        UIInput oficinaDocumentoRegistradoI = (UIInput) atributos.get("oficinaDocumentoRegistrado");
        UIInput fechaDocumentoRegistradoI = (UIInput) atributos.get("fechaDocumentoRegistrado");

        String claseDocumentoRegistrado = (String) claseDocumentoRegistradoI.getSubmittedValue();
        String numeroDocumentoRegistrado = (String) numeroDocumentoRegistradoI.getSubmittedValue();
        String oficinaDocumentoRegistrado = (String) oficinaDocumentoRegistradoI.getSubmittedValue();
        String fechaDocumentoRegistrado = (String) fechaDocumentoRegistradoI.getSubmittedValue();

        //Si actualmente no ha corrido ninguna validación y es necesario correrla
        if (this.libroVariosService.validarDocumentoRegistrado(claseDocumentoRegistrado,
                numeroDocumentoRegistrado,
                oficinaDocumentoRegistrado,
                fechaDocumentoRegistrado)) {

            //Inicia los valores de los campos que deben ser validados. Aquellos que no están vacios
            if (!this.libroVariosDTO.isErrorCamposDocumentoRegistrado()) {
                this.libroVariosDTO.setErroresValidacion(false);
                this.libroVariosDTO.setErrorClaseDocRegistrado(this.libroVariosService.errorCampoDocumentoRegistrado(claseDocumentoRegistrado));
                this.libroVariosDTO.setErrorNumeroDocumentoRegistrado(this.libroVariosService.errorCampoDocumentoRegistrado(numeroDocumentoRegistrado));
                this.libroVariosDTO.setErrorOficinaDocumentoRegistrado(this.libroVariosService.errorCampoDocumentoRegistrado(oficinaDocumentoRegistrado));
                this.libroVariosDTO.setErrorFechaDocumentoRegistrado(this.libroVariosService.errorCampoDocumentoRegistrado(fechaDocumentoRegistrado));

                if (this.libroVariosService.errorCampoDocumentoRegistrado(claseDocumentoRegistrado)) {
                    this.libroVariosDTO.setErrorCamposDocumentoRegistrado(true);
                    this.libroVariosDTO.setErroresValidacion(true);
                    claseDocumentoRegistradoI.setValid(false);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "libvar.error.claseDocumentoRegistrado", FacesMessage.SEVERITY_ERROR);
                }

                if (this.libroVariosService.errorCampoDocumentoRegistrado(numeroDocumentoRegistrado)) {
                    this.libroVariosDTO.setErrorCamposDocumentoRegistrado(true);
                    this.libroVariosDTO.setErroresValidacion(true);
                    numeroDocumentoRegistradoI.setValid(false);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "libvar.error.numeroDocumentoRegistrado", FacesMessage.SEVERITY_ERROR);
                }

                if (this.libroVariosService.errorCampoDocumentoRegistrado(oficinaDocumentoRegistrado)) {
                    this.libroVariosDTO.setErrorCamposDocumentoRegistrado(true);
                    this.libroVariosDTO.setErroresValidacion(true);
                    oficinaDocumentoRegistradoI.setValid(false);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "libvar.error.oficinaDocumentoRegistrado", FacesMessage.SEVERITY_ERROR);
                }

                if (this.libroVariosService.errorCampoDocumentoRegistrado(fechaDocumentoRegistrado)) {
                    this.libroVariosDTO.setErrorCamposDocumentoRegistrado(true);
                    this.libroVariosDTO.setErroresValidacion(true);
                    fechaDocumentoRegistradoI.setValid(false);
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "libvar.error.fechaDocumentoRegistrado", FacesMessage.SEVERITY_ERROR);
                }
            }
        } else {
            this.libroVariosDTO.setErrorCamposDocumentoRegistrado(true);
            this.libroVariosDTO.setErrorClaseDocRegistrado(false);
            this.libroVariosDTO.setErrorNumeroDocumentoRegistrado(false);
            this.libroVariosDTO.setErrorFechaDocumentoRegistrado(false);
            this.libroVariosDTO.setErrorOficinaDocumentoRegistrado(false);
            this.libroVariosDTO.setErroresValidacion(false);
        }

        if (componenteId.equals("mainForm:libroVarios_claseDocumento")) {
            this.libroVariosDTO.setErrorClaseDocRegistrado(true);
        } else if (componenteId.equals("mainForm:libroVarios_numeroDocumentoRegistrado")) {
            this.libroVariosDTO.setErrorNumeroDocumentoRegistrado(true);
        } else if (componenteId.equals("mainForm:libroVarios_fechaDocumentoInscrito")) {
            this.libroVariosDTO.setErrorFechaDocumentoRegistrado(true);
        } else if (componenteId.equals("mainForm:libroVarios_oficinaOrigen")) {
            this.libroVariosDTO.setErrorOficinaDocumentoRegistrado(true);
        }

        if ((this.libroVariosDTO.isErrorClaseDocRegistrado()
                && this.libroVariosDTO.isErrorNumeroDocumentoRegistrado()
                && this.libroVariosDTO.isErrorFechaDocumentoRegistrado()
                && this.libroVariosDTO.isErrorOficinaDocumentoRegistrado())) {
            this.libroVariosDTO.setErrorCamposDocumentoRegistrado(false);
        }
    }
    
    /**
     * Si la opción seleccionada es NO, entonces sale al menú principal si la
     * opción es SI, entonces muestra un mensaje.
     */
    public void funcionFirmaDigital() {
        try {
            if (opcionSelecionadaFirmaDigital != null) {
                if (opcionSelecionadaFirmaDigital.equals("S")) {
                    RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();"
                            + "let modal4 = PF('dlgFirma');"
                            + "componentUtils.controlTabkey();"
                            + "modal4.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior([\"dlgFirmaAceptarButton\", \"dlgFirmaCancelarButton\"]);"
                            + "modal4.cfg.onHide = componentUtils.controlTabkey;");
                    opcionSelecionadaFirmaDigital = null;
                } else {
                    FacesContext context = FacesContext.getCurrentInstance();
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                    opcionSelecionadaFirmaDigital = null;
                }
            }
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Cancelar operación", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /**
     * Actualiza el registro civil impreso cuando este se imprimió de forma exitosa.
     */
    public void validacionImpresion() {
        try {
            LOG.log(Level.INFO, "Reemplazo Serial RCN  - actualizar registro incio 2  {0}", super.getUserLogin());
            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());

            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {
                //actualiza estado y su auditoria.
                actualizarRegistro(reemplazoRCNServicio.consultarEstados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));

                actualizado = this.daoRcn != null;
                reemplazoRCNServicio.getContexto().addCallbackParam("actualizado", actualizado);
                //HU-86 Inicio.
                if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                }
            } else {
                  if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    RequestContext.getCurrentInstance().execute("mostrarBtnEdicion()");
                    reemplazoRCNServicio.getContexto().addCallbackParam("actualizado", true);
                } else {
                    reemplazoRCNServicio.getContexto().addCallbackParam("actualizado", true);
                }
                //HU-86 Fin.
            }
            LOG.log(Level.INFO, "Reemplazo Serial RCN  - actualizar registro fin 2  {0}", super.getUserLogin());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }
    
    /**
     * Actualiza el registro civil validando según el tipo de estado
     * y realiza su auditoria.
     * @param estado Estado del registro
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "Reemplazo Serial RCN  - actualizar registro incio 1 {0}", super.getUserLogin());
            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
            boolean actualizado = false;
            String valorAnterior = rcn.getEstadoProceso().getCodEstados();
            this.rcn.setEstadoProceso(estado);

            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

            long idTabla = ID_TABLA_RCN;
            long idColumna = ID_COLUMNA_ESTADO_RCN;
            long idRCx = rcn.getIdRCN();

            daoRcn.update(rcn, new String[]{"estadoProceso"},
                    rcn.getEstadoProceso());
            auditoriaCtrl.crearAuditoria(
                    usuarioSes,
                    valorAnterior,
                    estado.getCodEstados(),
                    idTabla,
                    idColumna,
                    idRCx
            );
            reemplazoRCNServicio.getContexto().addCallbackParam("actualizado", actualizado);
            LOG.log(Level.INFO, "Reemplazo Serial RCN  - actualizar registro fin 1 {0}", super.getUserLogin());

        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }
    
    /**
     * Método que prepara los datos para realizar la grabación del registro.
     * 
     * <p>Modificación</p>
     * <p>HU-91 se agrega llamado al método de prepararNotasBorrador</p>
     * <p>Autor David Santana - Nitolo - 28/11/2023.</p>
     */
    public void prepararDatosReemplazoRCN() {
        try {

            boolean grabado = false;
            Boolean generarLibVarios = false;
            this.asignarNUIP = /*signarNuipStr != null && asignarNuipStr.equals("S") ? Boolean.TRUE :*/ Boolean.FALSE;
            String mensaje = "";
            //HU-91 Inicio
            prepararNotasBorrador(true);
            //HU-91 Fin
            try {
                //ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);

                //Datos Oficina reportante
                rcn.setCodOficina(oficina != null ? oficina : null);
                rcn.setNombreFuncionarioAutoriza(this.oficina != null ? reemplazoRCNServicio.obtenerNombreFuncionarioAutoriza(this.oficina) : null);

                rcn.setSerial(null);
                if (rcn.getFechaNacimientoInscrito() != null) {
                    Date fechaActual = DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY);

                    if (rcn.getFechaNacimientoInscrito().after(fechaActual)) {
                        throw new Exception(MENSAJES_GENERALES.getString("exprcn.val.error.nacimientomayoractual"));
                    }

                    if (rcn.getFechaInscripcion() != null && rcn.getFechaNacimientoInscrito().after(rcn.getFechaInscripcion())) {
                        throw new Exception(MENSAJES_GENERALES.getString("exprcn.val.error.nacimientomayor"));
                    }
                }

                //Notas
                if (rcn.getNotas() != null) {
                    notas = NotaParser.stringToNotas(rcn.getNotas());
                    for (Notas n : notas) {
                        if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                            String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                            String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                    DateOperations.DATE_FORMAT_DD_MM_YYYY,
                                    DateOperations.DATE_FORMAT_DDMMYYYY);

                            n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                        }
                    }
                    this.getRcn().setNotas(NotaParser.notaToString(notas));
                }
                // Notas que se mostraran en el reporte
                List<Notas> stringToNotas = NotaParser.stringToNotas(rcn.getNotas());

                String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

                Map<String, String> aReemplazar = new HashMap<>();
                aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrocom"), "OTRO");
                aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrmotre"), "OTRO MR");
                String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
                int sizeTotalNotas = notasString.length() + 70;
                LOG.log(Level.INFO, "ReemplazoRCN - Notas Formato: {0} ", notasString);
                LOG.log(Level.INFO, "ReemplazoRCN - Notas Formato - length: {0} ", notasString.length());

                //Reconocimiento Paterno
                this.rcn.setReconocimientoPaterno(this.rcn.getReconocimientoPaterno() != null
                        ? (this.rcn.getReconocimientoPaterno().equals('S') ? '1' : '0')
                        : null);

                this.getRcn().setIpUsuario(super.getIpClient());
                this.rcn.setUsuario(this.usuarioSes.getLogin());
                grabado = reemplazoRCNServicio.grabarRegistroReemplazoRCN(rcn, oldRcn, this.asignarNUIP);
                mensaje = reemplazoRCNServicio.getMensajeError()
                        + (this.asignarNUIP ? reemplazoRCNServicio.getNuipAsignadoMsg() : "");

                if (grabado) {
                    generarLibVarios = iniciarLibroVarios();
                    if (generarLibVarios) {
                        return;
                    }

                }
            } catch (Exception ex) {
                grabado = false;
                LOG.log(Level.SEVERE, "prepararDatosReemplazoRCN", ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "grabar.reemplazo.error", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            } finally {
                if (!grabado) {
                    horaActualRRCN = DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM);
                } else {
                    reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "grabado.ok"));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacionGrabacion");
                    reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
                    reemplazoRCNServicio.getContexto().execute("modalValidacionGrabacion();");
                    iniciarLibroVarios();
                }

            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "prepararDatosReemplazoRCN", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /** 
     * Método que modificar el estado del registro a PD e iniciar
     * el proceso de expedición del libro de varios.
     * 
     * <p>
     * Modificación.</p>
     * <p>
     * Se cambia método privado a publico para poder acceder desde EdicionBeanReemplazoRCN. </p>
     * <p> Creado por la HU-86.</p>
     * <p> Author David Santana - Nitolo - 2023/12/12</p>
     * @return booleano que genera o no el libro de varios.
     */
    public Boolean iniciarLibroVarios() {
        Boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas = new ArrayList<>(NotaParser.stringToNotas(rcn.getNotas()));

        //Quitar la nota de libro de varios
        for (Notas nota : listadoNotas) {
            if (nota.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                generarLibro = true;
                break;
            }
        }
        if (!generarLibro) {
            return false;
        }
        //cambiar el estado del registro
        actualizarRegistro(reemplazoRCNServicio.consultarEstados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));
      
        return true;
    }
    
    /**
     * Método que graba el libro de varios y actualiza el estado del
     * registro RCN.
     */
    public void confirmacionImpresion() {

        //Creación de libro de varios
        Boolean libroGuardado = false;
        Boolean registroActualizado = false;

        String fecha = Optional.ofNullable(this.libroVariosDTO.getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        this.libroVariosDTO.setErroresValidacion(
                this.libroVariosService.validarDocumentoRegistrado(
                        this.libroVariosDTO.getClaseDocumentoRegistrado(),
                        this.libroVariosDTO.getNumeroDocumentoRegistrado(),
                        this.libroVariosDTO.getOficinaDocumentoRegistrado(),
                        fecha));
        if (this.isActivaLibroVarios() && !this.libroVariosDTO.getErroresValidacion()) {
            libroGuardado = this.libroVariosService.guardar(this.libroVariosDTO);
            if (libroGuardado) {
                registroActualizado = this.libroVariosService.actualizarRcn(this.libroVariosDTO);
                if (registroActualizado) {
                    this.libroVariosDTO.setProcesoFinalizado(registroActualizado);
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
     * Método que configura los valores iniciales del libro de varios
     * cuando se llega a su diligenciamiento.
     * @param registroRCN Registro RCN actual.
     * @param libroVariosDTO Objeto que guarda la información del libro de
     * varios.
     * @return Verdadero si se logra configurar el libro de varios.
     */
    public Boolean configurarDatosLibroVarios(Rcn registroRCN, LibroVariosDTO libroVariosDTO) {
        libroVariosDTO.setRegistroRcn(registroRCN);
        libroVariosDTO.setDeclarante(this.libroVariosService.getNombreDeclarante(registroRCN));
        libroVariosDTO.setDocDeclarante(this.libroVariosService.getDocDeclarante(registroRCN));

        //Datos de persona beneficiada
        libroVariosDTO.setNombreInscrito(this.libroVariosService.getNombreInscrito(registroRCN));
        libroVariosDTO.setNumeroDocumentoRegistrado(null);
        libroVariosDTO.setUsuario(usuarioSes);
        return true;
    }
    
    /**
     * Método que prepara las notas del registro a mostrar en el borrador. 
     * 
     * <p>Modificación</p>
     * <p>HU-91 se modifica llamado al método de prepararNotasBorrador.</p>
     * <p>Autor David Santana - Nitolo - 28/11/2023.</p>
     */
    public void prepararNotasBorrador(Boolean correccionSexo) {
        try {
            notas.clear();
            String serial = oldRcn.getSerial() != null
                    ? Utilidades.lpad(String.valueOf(oldRcn.getSerial()),
                            LONGITUD_SERIAL_SIRC, "0")
                    : "";
            Map<String, Object> map = new HashMap<>();
            map.put("descripcionNota", PropertyGetter.getConfigProperty("NOTA_SERIAL_REEMPLAZA_A"));
            Notas nota74 = reemplazoRCNServicio.getNotaFacade().find("Notas.findByDescripcionNota", map);
            SimpleDateFormat ddmmyyyy = new SimpleDateFormat(DateOperations.DATE_FORMAT_DD_MM_YYYY); 
            nota74.setDescripcionUsuario(super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "nota74", serial.replaceAll("\\.", ""), ddmmyyyy.format(oldRcn.getFechaInscripcion())));
            nota74.setEditable(Boolean.FALSE);
            nota74.setTieneFirma(true);
            notas.add(nota74);

            List<Notas> notasOrganizadas = controlGeneral.getListadoNotasFormularioDocAntecedente(String.valueOf(reemplazoRCNServicio.getItemReemplazoRcn()), tipoDocSeleccionado);
            List<Notas> notasTemporal = new ArrayList<>();

            notasOrganizadas.forEach(e -> {
                for (Notas notasOrden : motivos) {
                    if (e.getCodNota().equals(notasOrden.getCodNota())) {
                        notasTemporal.add(e);
                        //HU-91 Inicio
                        if (!correccionSexo) {
                            if (!notasOrden.getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO")))) {
                                notasOrden.setTieneFirma(true);
                                notas.add(notasOrden);
                            }
                        } else {
                            notasOrden.setTieneFirma(true);
                            notas.add(notasOrden);
                        }
                        //HU-91 Fin
                    }
                }
            });

            //Notas segun motivos seleccionados en pestaña busqueda
            notas.forEach(e -> {
                for (Notas notasMotivo : reemplazoRCNServicio.getNotasMotivos()) {
                    if (e.getCodNota().equals(notasMotivo.getCodNota())
                            && notasMotivo.getDescripcionUsuario() != null) {
                        e.setDescripcionUsuario(notasMotivo.getDescripcionUsuario());
                    }
                }
            });

            //Notas obligatorias
            reemplazoRCNServicio.getNotasObligatoriasRRCN().forEach(e -> {
                e.setTieneFirma(true);
                notas.add(e);
            });
            //Notas Opcionales
            if (reemplazoRCNServicio.getListadoNotasDTO() != null
                    && !reemplazoRCNServicio.getListadoNotasDTO().isEmpty()) {
                for (NotasDTO notaDTO : reemplazoRCNServicio.getListadoNotasDTO()) {
                    String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
                    if (notaDTO.isSeleccionado()) {
                    	// COMIENZO HU-91
                        if (!notaDTO.getNota().getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO")))) {
                            notaDTO.getNota().setFechaDeRegistro(fechaNota);
                            notaDTO.getNota().setTieneFirma(true);
                            notas.add(notaDTO.getNota());
                        }else if(correccionSexo){
                            notaDTO.getNota().setFechaDeRegistro(fechaNota);
                            notaDTO.getNota().setTieneFirma(true);
                            notas.add(notaDTO.getNota());
                        }
                        //FIN HU-91
                    }
                }
            }

            //Descripción del documento antecedente 
            if (!rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(
                    PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO"))
                    && !descripcionAntecedente.equals("")) {
                Notas n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descripcionAntecedente);
                n.setTieneFirma(true);
                notas.add(n);
            }

            if (rcn.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descripcionDeclarante.equals("")) {
                Notas n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descripcionDeclarante);
                n.setTieneFirma(true);
                notas.add(n);
            }

            for (Notas n : notas) {
                n.setFechaDeRegistro(null);
            }

            this.getRcn().setNotas(NotaParser.notaToString(notas));
            this.getRcn().setNotasIRG(NotaParser.notaToStringIRG(notas));

            //validacion de 
            List<Notas> stringToNotas = NotaParser.stringToNotas(rcn.getNotas());
            String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

            Map<String, String> aReemplazar = new HashMap<>();
            aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            LOG.log(Level.INFO, "Notas Formato: {0} ", notasString);
            this.setSizeNota(notasString.length());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
        }
    }

    /**
     * Método que valida el maximo de caracteres de las notas a mostrar en el registro.
     * @return booleano valido.
     */
    public boolean validarMaxCaracteresNotas() {
        boolean valido = true;
        if (!NotasUtilities.isLogitudPermitidaNota("rcn", getSizeNota())) {
            valido = false;
            reemplazoRCNServicio.setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "comunes.exceso.notas",
                    NotasUtilities.numCaracteresExcedente("rcn", getSizeNota())));
            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
            reemplazoRCNServicio.setContexto(RequestContext.getCurrentInstance());
            reemplazoRCNServicio.getContexto().execute("modalValidacionInscrito();");
        }
        return valido;
    }

    /**
     * Método que asigna el mensaje de grabación al dialogo.
     * @return Mensaje de grabación.
     */
    public String asignarReconfirmarMensaje() {
        String reconfirmarMensaje = "";
        if (rcn != null) {
            MessageFormat formatter = new MessageFormat("", reemplazoRCNServicio.getCurrentLocale());

            DateFormat formatearFecha = new SimpleDateFormat("dd/MM/yyyy");
            DateFormat formatearHora = new SimpleDateFormat("HH:mm");

            String particula = "";
            if (rcn.getParticulaInscrito() != null && !rcn.getParticulaInscrito().equals(PropertyGetter.getConfigProperty("PARTICULA_SIN_PARTICULA"))) {
                particula = rcn.getParticulaInscrito().equals(PropertyGetter.getConfigProperty("PARTICULA_DE")) ? " "+PropertyGetter.getConfigProperty("TIPO_PARTICULA_DE") : " "+PropertyGetter.getConfigProperty("TIPO_PARTICULA_VDA_DE");
            }

            Object[] argumentosMensaje = {
                rcn.getPrimerApellidoInscrito() != null
                ? rcn.getPrimerApellidoInscrito()
                .concat(particula).concat(
                rcn.getSegundoApellidoInscrito() != null
                ? " " + rcn.getSegundoApellidoInscrito() : ""
                ) : "",
                rcn.getPrimerNombreInscrito() != null
                ? rcn.getPrimerNombreInscrito()
                .concat(
                rcn.getSegundoNombreInscrito() != null
                ? " " + rcn.getSegundoNombreInscrito() : ""
                ) : "",
                rcn.getClaseDocIdentidadInscrito() != null
                && !rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("DOCUMENTO_SIN_INFORMACION")) 
                ? rcn.getClaseDocIdentidadInscrito().getDescripcion().concat(
                rcn.getNumeroDocIdentidadInscrito() != null
                ? rcn.getNumeroDocIdentidadInscrito() : "") : (rcn.getClaseDocIdentidadInscrito() != null
                ? rcn.getClaseDocIdentidadInscrito().getDescripcion() : ""),
                rcn.getFechaNacimientoInscrito() != null
                ? formatearFecha.format(rcn.getFechaNacimientoInscrito()).concat(" ") : "",
                rcn.getHoraNacimientoInscrito() != null
                ? formatearHora.format(rcn.getHoraNacimientoInscrito()) : ""
            };
            formatter.applyPattern(MENSAJES_GENERALES.getString("exprcn.val.error.reconfirmar"));
            reconfirmarMensaje = formatter.format(argumentosMensaje);
        }
        return reconfirmarMensaje;
    }
    
    /**
     * Método que inicializa las listas de clase de documentos de testigo a sin testigo.
     */
    public void inicializaListaSinTestigo() {
        Map<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
        tipoDocumentosParam.put("claseDoc", getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"));
        List<ClaseDoc> listClaseDocSinTestigo;
        ClaseDoc claseDocSinTestigo = null;
        JpaGenericController<ClaseDoc> claseDocFacade = null;
        claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        try {
            listClaseDocSinTestigo = claseDocFacade.findEntity("ClaseDoc.findByClaseDoc", tipoDocumentosParam);
            claseDocSinTestigo = listClaseDocSinTestigo.get(0);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        rcn.setClaseDocIdentidadTestigo1(claseDocSinTestigo);
        rcn.setClaseDocIdentidadTestigo2(claseDocSinTestigo);
    }
    
    /**
     * Método que limpia la información del testigo dos.
     */
    public void resetTestigoDos() {
        this.rcn.setClaseDocIdentidadTestigo2((ClaseDoc) getClaseDocumentoTestigo());
        this.deshabilitaCamposTestigos = true;
        this.rcn.setNumDocIdentidadTestigo2(null);
        this.rcn.setPrimerApellidoTestigo2(null);
        this.rcn.setSegundoApellidoTestigo2(null);
        this.rcn.setPrimerNombreTestigo2(null);
        this.rcn.setSegundoNombreTestigo2(null);
        this.rcn.setParticulaTestigo2(null);
        actualizarCampoTestigoDos();
    }
    
    /**
     * Método que limpia la información del testigo uno.
     */
    public void resetTestigoUno() {
        this.rcn.setClaseDocIdentidadTestigo1((ClaseDoc) getClaseDocumentoTestigo());
        this.deshabilitaCamposTestigos = true;
        this.rcn.setNumDocIdentidadTestigo1(null);
        this.rcn.setNumDocIdentidadTestigo1(null);
        this.rcn.setPrimerApellidoTestigo1(null);
        this.rcn.setSegundoApellidoTestigo1(null);
        this.rcn.setPrimerNombreTestigo1(null);
        this.rcn.setSegundoNombreTestigo1(null);
        this.rcn.setParticulaTestigo1(null);
        actualizarCampoTestigoUno();
    }
    
    /**
     * Método que muestra la pestaña de libro de varios al 
     * seleccionar el motivo en la pestaña de búsqueda.
     */
    public void vistaLibroVariosPestaniaBusqueda() {
        try {
            activaLibroVarios = false;
            if (!tipoDocSeleccionado.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_OTRO"))) { 
                if (!tipoDocSeleccionado.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL"))) { 
                    activaLibroVarios = false;
                    Map<String, List> tempParam = new HashMap<>();
                    tempParam.put("idAntecedenteNota", motivosReemplazoSelected);
                    List<TipoAntecedenteNotaRCx> toFind = reemplazoRCNServicio.getDaoTipoAntecedenteNotaRCx().findByAttributeByOrValues(tempParam, null);
                    tempParam.clear();
                    for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : toFind) {
                        if (tipoAntecedenteNotaRCx.getCodNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                            activaLibroVarios = true;
                            RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                        }
                        this.numeroPestanias = activaLibroVarios ? 10 : 9;
                    }
                }

            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    
    /**
     * Método que valida el continuar a la grabación del registro.
     * @return texto que valida la grabación.
     */
    public String continuarGrabar() {
        this.continuarGrabar = Boolean.TRUE;
        setMostrarSegundoDialogoGrabacion(false);
        return null;

    }
    
    /**
     * Método que valida la vigencia del inscrito para validar la mayoría de 
     * edad y la existencia del documento en la base de datos.
     * <p> Creado por la HU-41. </p>
     * <p>Author: Maria Camila Herrera - Nitolo - 2023/05/29</p>
     */
    public void validarVigenciaDenuncianteInscrito() {
        //Se valida la existencia del inscrito en ANI como vigencia de documento.
        if(!Utilidades.isEmptyOrNullable(rcn.getNumeroDocIdentidadInscrito())){
        rcn = reemplazoRCNServicio.validarVigenciaInscritoDeclarante(rcn, reemplazoRCNServicio.getItemReemplazoRcn());
        }
    }
    
    /**
     * @return motivos almacena objeto de tipo nota con los motivos seleccionados.
     */
    public List<Notas> getMotivos() {
        return motivos;
    }
    
    /**
     * @param motivos almacena objeto de tipo nota con los motivos seleccionados.
     */
    public void setMotivos(List<Notas> motivos) {
        this.motivos = motivos;
    }
    
    /**
     * @return tipoDocAntecedente lista tipo documentos antecedente.
     */
    public List<TipoDocAntecedente> getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }
    
    /**
     * @param tipoDocAntecedente lista tipo documentos antecedente.
     */
    public void setTipoDocAntecedente(List<TipoDocAntecedente> tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }
    
    /**
     * @return fechaInscripcionReemplazo almacena fecha de inscripción. 
     */
    public Date getFechaInscripcionReemplazo() {
        return fechaInscripcionReemplazo;
    }
    
    /**
     * @param fechaInscripcionReemplazo almacena fecha de inscripción. 
     */
    public void setFechaInscripcionReemplazo(Date fechaInscripcionReemplazo) {
        this.fechaInscripcionReemplazo = fechaInscripcionReemplazo;
    }
    
    /**
     * @return notasReemplazoRCN almacena notas del reemplazo.
     */
    public String getNotasReemplazoRCN() {
        return notasReemplazoRCN;
    }
    
    /**
     * @param notasReemplazoRCN almacena notas del reemplazo.
     */
    public void setNotasReemplazoRCN(String notasReemplazoRCN) {
        this.notasReemplazoRCN = notasReemplazoRCN;
    }
    
    /**
     * @return tipoDocSeleccionado tipo documento antecedente seleccionado.
     */
    public String getTipoDocSeleccionado() {
        return tipoDocSeleccionado;
    }
    
    /**
     * @param tipoDocSeleccionado tipo documento antecedente seleccionado.
     */
    public void setTipoDocSeleccionado(String tipoDocSeleccionado) {
        this.tipoDocSeleccionado = tipoDocSeleccionado;
    }
    
    /**
     * @return motivosReemplazo lista de motivos de antecedente seleccionados.
     */
    public List<TipoAntecedenteNotaRCx> getMotivosReemplazo() {
        return motivosReemplazo;
    }
    
    /**
     * @param motivosReemplazo lista de motivos de antecedente seleccionados.
     */
    public void setMotivosReemplazo(List<TipoAntecedenteNotaRCx> motivosReemplazo) {
        this.motivosReemplazo = motivosReemplazo;
    }
    
    /**
     * @return antecedentesDocs lista tipo documentos antecedentes.
     */
    public List<TipoAntecedenteRCx> getAntecedentesDocs() {
        return antecedentesDocs;
    }
    
    /**
     * @return motivosReemplazoSelected almacena los motivos de reemplazo seleccionados.
     */
    public List<Integer> getMotivosReemplazoSelected() {
        return motivosReemplazoSelected;
    }
    
    /**
     * @param motivosReemplazoSelected almacena los motivos de reemplazo seleccionados.
     */
    public void setMotivosReemplazoSelected(List<Integer> motivosReemplazoSelected) {
        this.motivosReemplazoSelected = motivosReemplazoSelected;
    }
    
    /**
     * @return fechaInscripcionRCN almacena fecha de inscripción.
     */
    public String getFechaInscripcionRCN() {
        return fechaInscripcionRCN;
    }
    
    /**
     * @param fechaInscripcionRCN almacena fecha de inscripción.
     */
    public void setFechaInscripcionRCN(String fechaInscripcionRCN) {
        this.fechaInscripcionRCN = fechaInscripcionRCN;
    }
    
    /**
     * @return fechaNacimientoRRCN almacena fecha nacimiento.
     */
    public Date getFechaNacimientoRRCN() {
        return fechaNacimientoRRCN;
    }
    
    /**
     * @param fechaNacimientoRRCN almacena fecha nacimiento.
     */
    public void setFechaNacimientoRRCN(Date fechaNacimientoRRCN) {
        this.fechaNacimientoRRCN = fechaNacimientoRRCN;
    }
    
    /**
     * @return horaNacimientoRRCN almacena hora nacimiento.
     */
    public String getHoraNacimientoRRCN() {
        return horaNacimientoRRCN;
    }
    
    /**
     * @param horaNacimientoRRCN almacena hora nacimiento.
     */
    public void setHoraNacimientoRRCN(String horaNacimientoRRCN) {
        this.horaNacimientoRRCN = horaNacimientoRRCN;
    }
    
    /**
     * @return horaActualRRCN obtiene hora actual.
     */
    public String getHoraActualRRCN() {
        return horaActualRRCN;
    }
    
    /**
     * @param horaActualRRCN obtiene hora actual.
     */
    public void setHoraActualRRCN(String horaActualRRCN) {
        this.horaActualRRCN = horaActualRRCN;
    }
    
    /**
     * @return notasRRCN notas registro.
     */
    public List<Notas> getNotasRRCN() {
        return notasRRCN;
    }
    
    /**
     * @param notasRRCN notas registro.
     */
    public void setNotasRRCN(List<Notas> notasRRCN) {
        this.notasRRCN = notasRRCN;
    }
    
    /**
     * @return reconocimientoPaternoRRCN.
     */
    public Boolean getReconocimientoPaternoRRCN() {
        return reconocimientoPaternoRRCN;
    }   
    
    /**
     * @param reconocimientoPaternoRRCN valida reconocimiento paterno.
     */
    public void setReconocimientoPaternoRRCN(Boolean reconocimientoPaternoRRCN) {
        this.reconocimientoPaternoRRCN = reconocimientoPaternoRRCN;
    }
    
    /**
     * @return declaranteJuridicoRRCN lista tipos declarantes jurídicos.
     */
    public List<TipoDeclaranteJuridico> getDeclaranteJuridicoRRCN() {
        return declaranteJuridicoRRCN;
    }
    
    /**
     * @param declaranteJuridicoRRCN lista tipos declarantes jurídicos.
     */
    public void setDeclaranteJuridicoRRCN(List<TipoDeclaranteJuridico> declaranteJuridicoRRCN) {
        this.declaranteJuridicoRRCN = declaranteJuridicoRRCN;
    }

    /**
     * @return denuncianteJuridico activa panel declarante jurídico.
     */
    public boolean isDenuncianteJuridico() {
        return denuncianteJuridico;
    }
    
    /**
     * @param denuncianteJuridico activa panel declarante jurídico.
     */
    public void setDenuncianteJuridico(boolean denuncianteJuridico) {
        this.denuncianteJuridico = denuncianteJuridico;
    }

    /**
     * @return denuncianteNatural activa panel declarante natural. 
     */
    public boolean isDenuncianteNatural() {
        return denuncianteNatural;
    }
    
    /**
     * @param denuncianteNatural activa panel declarante natural.
     */
    public void setDenuncianteNatural(boolean denuncianteNatural) {
        this.denuncianteNatural = denuncianteNatural;
    }
    
    /**
     * @return descripcionDeclarante almacena la descripción del declarante. 
     */
    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }
    
    /**
     * @param descripcionDeclarante almacena la descripción del declarante. 
     */
    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }
    
    /**
     * @return bloquearTipoDocDeclarante bloquea tipo documento del declarante.
     */
    public boolean isBloquearTipoDocDeclarante() {
        return bloquearTipoDocDeclarante;
    }
    
    /**
     * @param bloquearTipoDocDeclarante bloquea tipo documento del declarante.
     */
    public void setBloquearTipoDocDeclarante(boolean bloquearTipoDocDeclarante) {
        this.bloquearTipoDocDeclarante = bloquearTipoDocDeclarante;
    }

    /**
     * @return pestania pestaña a la cual se prosigue a cambiar.
     */
    public String getPestania() {
        return pestania;
    }
    
    /**
     * @param pestania pestaña a la cual se prosigue a cambiar.
     */
    public void setPestania(String pestania) {
        this.pestania = pestania;
    }
    
    /**
     * @return listadoDeclarantesJuridicos lista declarantes jurídicos.
     */
    public List<TipoDeclaranteJuridicoRCx> getListadoDeclarantesJuridicos() {
        return listadoDeclarantesJuridicos;
    }
    
    /**
     * @param listadoDeclarantesJuridicos lista declarantes jurídicos.
     */
    public void setListadoDeclarantesJuridicos(List<TipoDeclaranteJuridicoRCx> listadoDeclarantesJuridicos) {
        this.listadoDeclarantesJuridicos = listadoDeclarantesJuridicos;
    }
    
    /**
     * @return edadPadresRCN obtiene la edad de los padres del inscrito.
     */
    public String getEdadPadresRCN() {
        return edadPadresRCN;
    }
    
    /**
     * @param edadPadresRCN obtiene la edad de los padres del inscrito.
     */
    public void setEdadPadresRCN(String edadPadresRCN) {
        this.edadPadresRCN = edadPadresRCN;
    }
    
    /**
     * @return cambiarApellidos activa botón intercambiar apellidos. 
     */
    public String getCambiarApellidos() {
        return cambiarApellidos;
    }
    
    /**
     * @param cambiarApellidos activa botón intercambiar apellidos. 
     */
    public void setCambiarApellidos(String cambiarApellidos) {
        this.cambiarApellidos = cambiarApellidos;
    }
    
    /**
     * @return numeroActual pestaña actual.
     */
    public int getNumeroActual() {
        return numeroActual;
    }
    
    /**
     * @param numeroActual pestaña actual.
     */
    public void setNumeroActual(int numeroActual) {
        this.numeroActual = numeroActual;
    }
    
    /**
     * @return numeroPestanias numero de pestañas.
     */
    public int getNumeroPestanias() {
        return numeroPestanias;
    }
    
    /**
     * @param numeroPestanias numero de pestañas.
     */
    public void setNumeroPestanias(int numeroPestanias) {
        this.numeroPestanias = numeroPestanias;
    }
    
    /**
     * @return textoBotonSiguiente texto botón siguiente.
     */
    public String getTextoBotonSiguiente() {
        return textoBotonSiguiente;
    }   
    
    /**
     * @param textoBotonSiguiente texto botón siguiente.
     */
    public void setTextoBotonSiguiente(String textoBotonSiguiente) {
        this.textoBotonSiguiente = textoBotonSiguiente;
    }
    
    /**
     * @return teclaAccesoBotonSiguiente tecla de acceso botón siguiente.
     */
    public String getTeclaAccesoBotonSiguiente() {
        return teclaAccesoBotonSiguiente;
    }
    
    /**
     * @param teclaAccesoBotonSiguiente tecla de acceso botón siguiente. 
     */
    public void setTeclaAccesoBotonSiguiente(String teclaAccesoBotonSiguiente) {
        this.teclaAccesoBotonSiguiente = teclaAccesoBotonSiguiente;
    }

    /**
     * @return libroVariosDTO clase libroVariosDTO.
     */
    public LibroVariosDTO getLibroVariosDTO() {
        return this.libroVariosDTO;
    }
    
    /**
     * @param libroVariosDTO clase libroVariosDTO.
     */
    public void setLibroVariosDTO(LibroVariosDTO libroVariosDTO) {
        this.libroVariosDTO = libroVariosDTO;
    }

    /**
     * @return activaLibroVarios activa pestaña libro de varios.
     */
    public boolean isActivaLibroVarios() {
        return activaLibroVarios;
    }
    
    /**
     * @param activaLibroVarios activa pestaña libro de varios.
     */
    public void setActivaLibroVarios(boolean activaLibroVarios) {
        this.activaLibroVarios = activaLibroVarios;
    }
    
    /**
     * @return rcn objeto RCN.
     */
    public Rcn getRcn() {
        return rcn;
    }
    
    /**
     * @param rcn objeto RCN.
     */
    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }
    
    /**
     * @return managedBeanRcnListas Listas RCN.
     */
    public ManagedBeanRcnListas getManagedBeanRcnListas() {
        return managedBeanRcnListas;
    }
    
    /**
     * @param managedBeanRcnListas Listas RCN.
     */
    public void setManagedBeanRcnListas(ManagedBeanRcnListas managedBeanRcnListas) {
        this.managedBeanRcnListas = managedBeanRcnListas;
    }
    
    /**
     * @return listadoGrupoSanguineo lista grupo sanguíneo.
     */
    public List<GrupoSang> getListadoGrupoSanguineo() {
        if (listadoGrupoSanguineo == null) {
            consultarGrupoFactorSanguineo();
        }
        return listadoGrupoSanguineo;
    }
    
    /**
     * @param listadoGrupoSanguineo lista grupo sanguíneo.
     */
    public void setListadoGrupoSanguineo(List<GrupoSang> listadoGrupoSanguineo) {
        this.listadoGrupoSanguineo = listadoGrupoSanguineo;
    }
    
    /**
     * @return listadoFactorSanguineo lista factor sanguíneo. 
     */
    public List<GrupoSang> getListadoFactorSanguineo() {
        if (listadoFactorSanguineo == null) {
            consultarGrupoFactorSanguineo();
        }
        return listadoFactorSanguineo;
    }
    
    /**
     * @param listadoFactorSanguineo lista factor sanguíneo. 
     */
    public void setListadoFactorSanguineo(List<GrupoSang> listadoFactorSanguineo) {
        this.listadoFactorSanguineo = listadoFactorSanguineo;
    }

    /**
     * @return listadoDepartamentos lista departamentos.
     */
    public List<Depto> getListadoDepartamentos() {
        return listadoDepartamentos;
    }

    /**
     * @param listadoDepartamentos lista departamentos.
     */
    public void setListadoDepartamentos(List<Depto> listadoDepartamentos) {
        this.listadoDepartamentos = listadoDepartamentos;
    }

    /**
     * @return listadoCorregimiento lista corregimientos.
     */
    public List<Correg> getListadoCorregimiento() {
        return listadoCorregimiento;
    }
    
    /**
     * @param listadoCorregimiento lista corregimientos.
     */
    public void setListadoCorregimiento(List<Correg> listadoCorregimiento) {
        this.listadoCorregimiento = listadoCorregimiento;
    }

    /**
     * @return listadoMunicipios lista municipios.
     */
    public List<Mpio> getListadoMunicipios() {
        return listadoMunicipios;
    }
    
    /**
     * @param listadoMunicipios lista municipios.
     */
    public void setListadoMunicipios(List<Mpio> listadoMunicipios) {
        this.listadoMunicipios = listadoMunicipios;
    }

    /**
     * @return paises lista de países. 
     */
    public List<Pais> getListadoPaises() {
        return this.listadoPais;
    }
    
    /**
     * @param paises lista de paises. 
     */
    public void setListadoPaises(List<Pais> paises) {
        this.listadoPais = paises;
    }

    /**
     * @param listadoTipoFilacion lista tipo filiación.
     */
    public void setListadoTipoFilacion(List<TipoFiliacion> listadoTipoFilacion) {
        this.listadoTipoFilacion = listadoTipoFilacion;
    }

    /**
     * @return tiposDocumentosMadre lista documentos de la madre del inscrito.
     */
    public List<TipoDocRCx> getTiposDocumentosMadre() {
        return tiposDocumentosMadre;
    }
    
    /**
     * @param tiposDocumentosMadre lista documentos de la madre del inscrito.
     */
    public void setTiposDocumentosMadre(List<TipoDocRCx> tiposDocumentosMadre) {
        this.tiposDocumentosMadre = tiposDocumentosMadre;
    }

    /**
     * @return tiposDocumentosPadre lista documentos del padre del inscrito.
     */
    public List<TipoDocRCx> getTiposDocumentosPadre() {
        return tiposDocumentosPadre;
    }
    
    /**
     * @param tiposDocumentosPadre lista documentos del padre del inscrito.
     */
    public void setTiposDocumentosPadre(List<TipoDocRCx> tiposDocumentosPadre) {
        this.tiposDocumentosPadre = tiposDocumentosPadre;
    }

    /**
     * @return tipoInputNumeroDocMadre tipo campo número documento de la madre del inscrito. 
     */
    public String getTipoInputNumeroDocMadre() {
        return tipoInputNumeroDocMadre;
    }
    
    /**
     * @param tipoInputNumeroDocMadre tipo campo número documento de la madre del inscrito. 
     */
    public void setTipoInputNumeroDocMadre(String tipoInputNumeroDocMadre) {
        this.tipoInputNumeroDocMadre = tipoInputNumeroDocMadre;
    }

    /**
     * @return requeridoDatosMadre vuelve requeridos los datos de la madre del inscrito.
     */
    public boolean isRequeridoDatosMadre() {
        return requeridoDatosMadre;
    }
    
    /**
     * @param requeridoDatosMadre vuelve requeridos los datos de la madre del inscrito.
     */
    public void setRequeridoDatosMadre(boolean requeridoDatosMadre) {
        this.requeridoDatosMadre = requeridoDatosMadre;
    }
    
    /**
     * @return requeridoDatosPadre vuelve requeridos los datos del padre del inscrito.
     */
    public boolean isRequeridoDatosPadre() {
        return requeridoDatosPadre;
    }   
    
    /**
     * @param requeridoDatosPadre vuelve requeridos los datos del padre del inscrito.
     */
    public void setRequeridoDatosPadre(boolean requeridoDatosPadre) {
        this.requeridoDatosPadre = requeridoDatosPadre;
    }
    
    /**
     * @return verificacion variable para detectar cuando el registro es valido.
     */
    public boolean isVerificacion() {
        return verificacion;
    }
    
    /**
     * @param verificacion variable para detectar cuando el registro es valido.
     */
    public void setVerificacion(boolean verificacion) {
        this.verificacion = verificacion;
    }

    /**
     * @return verificacionPanelDocumentoAntecedente activa panel documento antecedente.
     */
    public boolean isVerificacionPanelDocumentoAntecedente() {
        return verificacionPanelDocumentoAntecedente;
    }
    
    /**
     * @param verificacionPanelDocumentoAntecedente activa panel documento antecedente.
     */
    public void setVerificacionPanelDocumentoAntecedente(boolean verificacionPanelDocumentoAntecedente) {
        this.verificacionPanelDocumentoAntecedente = verificacionPanelDocumentoAntecedente;
    }
    
    /**
     * @return tiposDocumentosDeclarante Lista documentos declarante.
     */
    public List<TipoDocRCx> getTiposDocumentosDeclarante() {
        return tiposDocumentosDeclarante;
    }
    
    /**
     * @param tiposDocumentosDeclarante Lista documentos declarante.
     */
    public void setTiposDocumentosDeclarante(List<TipoDocRCx> tiposDocumentosDeclarante) {
        this.tiposDocumentosDeclarante = tiposDocumentosDeclarante;
    }
    
    /**
     * @return tipoInputNumeroDocDeclarante tipo de campo número documento declarante. 
     */
    public String getTipoInputNumeroDocDeclarante() {
        return tipoInputNumeroDocDeclarante;
    }
    
    /**
     * @param tipoInputNumeroDocDeclarante tipo de campo número documento declarante.
     */
    public void setTipoInputNumeroDocDeclarante(String tipoInputNumeroDocDeclarante) {
        this.tipoInputNumeroDocDeclarante = tipoInputNumeroDocDeclarante;
    }
    
    /**
     * @return datosOficina datos de oficina. 
     */
    public OficinaCompletoDTO getDatosOficina() {
        return datosOficina;
    }
    
    /**
     * @param datosOficina datos de oficina.
     */
    public void setDatosOficina(OficinaCompletoDTO datosOficina) {
        this.datosOficina = datosOficina;
    }
    
    /**
     * @return reemplazoRCNServicio genera comunicación con el controlador.
     */
    public CtrlReemplazoSerialRCN getReemplazoRCNServicio() {
        return reemplazoRCNServicio;
    }
    
    /**
     * @param reemplazoRCNServicio genera comunicación con el controlador.
     */
    public void setReemplazoRCNServicio(CtrlReemplazoSerialRCN reemplazoRCNServicio) {
        this.reemplazoRCNServicio = reemplazoRCNServicio;
    }
    
    /**
     * @return bloqueoReconocimientoPaterno bloquea reconocimiento paterno.
     */
    public boolean isBloqueoReconocimientoPaterno() {
        return bloqueoReconocimientoPaterno;
    }
    
    /**
     * @param bloqueoReconocimientoPaterno bloquea reconocimiento paterno.
     */
    public void setBloqueoReconocimientoPaterno(boolean bloqueoReconocimientoPaterno) {
        this.bloqueoReconocimientoPaterno = bloqueoReconocimientoPaterno;
    }
    
    /**
     * @return bloquearFuncionarioReconocimiento bloquea el funcionario de reconocimiento. 
     */
    public boolean isBloquearFuncionarioReconocimiento() {
        return bloquearFuncionarioReconocimiento;
    }
    
    /**
     * @param bloquearFuncionarioReconocimiento bloquea el funcionario de reconocimiento. 
     */
    public void setBloquearFuncionarioReconocimiento(boolean bloquearFuncionarioReconocimiento) {
        this.bloquearFuncionarioReconocimiento = bloquearFuncionarioReconocimiento;
    }
    
    /**
     * @return expresionRegularSinNumeros expresión regular sin números.
     */
    public String getExpresionRegularSinNumeros() {
        return expresionRegularSinNumeros;
    }
    
    /**
     * @param expresionRegularSinNumeros expresión regular sin números. 
     */
    public void setExpresionRegularSinNumeros(String expresionRegularSinNumeros) {
        this.expresionRegularSinNumeros = expresionRegularSinNumeros;
    }
    
    /**
     * @return borradorRcnBean almacena el borrador del registro.
     */
    public BorradorRcnBean getBorradorRcnBean() {
        return borradorRcnBean;
    }
    
    /**
     * @param borradorRcnBean almacena el borrador del registro.
     */
    public void setBorradorRcnBean(BorradorRcnBean borradorRcnBean) {
        this.borradorRcnBean = borradorRcnBean;
    }
    
    /**
     * @return mostrarPestanias muestra las pestañas después de encontrar un registro valido.  
     */
    public boolean isMostrarPestanias() {
        return mostrarPestanias;
    }
    
    /**
     * @param mostrarPestanias muestra las pestañas después de encontrar un registro valido.
     */
    public void setMostrarPestanias(boolean mostrarPestanias) {
        this.mostrarPestanias = mostrarPestanias;
    }
    
    /**
     * @return segundoApellInscritroRequerido vuelve requerido el segundo apellido del inscrito.
     */
    public boolean isSegundoApellInscritroRequerido() {
        return segundoApellInscritroRequerido;
    }
    
    /**
     * @param segundoApellInscritroRequerido vuelve requerido el segundo apellido del inscrito.
     */
    public void setSegundoApellInscritroRequerido(boolean segundoApellInscritroRequerido) {
        this.segundoApellInscritroRequerido = segundoApellInscritroRequerido;
    }
    
    /**
     * @return tipoRegistroImpresion almacena el tipo de registro.
     */
    public String getTipoRegistroImpresion() {
        return tipoRegistroImpresion;
    }
    
    /**
     * @param tipoRegistroImpresion almacena el tipo de registro.
     */
    public void setTipoRegistroImpresion(String tipoRegistroImpresion) {
        this.tipoRegistroImpresion = tipoRegistroImpresion;
    }
    
    /**
     * @return retorna el nombre completo del inscrito.
     */
    public String nombresInscrito() {
        return rcn.getPrimerNombreInscrito() + " " + rcn.getSegundoNombreInscrito() + " " + rcn.getPrimerApellidoInscrito() + " " + rcn.getSegundoApellidoInscrito();

    }
    
    /**
     * @return mostrarConfirmacionImprimirBorrador muestra confirmación de imprimir borrador.
     */
    public Boolean getMostrarConfirmacionImprimirBorrador() {
        return mostrarConfirmacionImprimirBorrador;
    }
    
    /**
     * @param mostrarConfirmacionImprimirBorrador muestra confirmación de imprimir borrador.
     */
    public void setMostrarConfirmacionImprimirBorrador(Boolean mostrarConfirmacionImprimirBorrador) {
        this.mostrarConfirmacionImprimirBorrador = mostrarConfirmacionImprimirBorrador;
    }
    
    /**
     * @return impresionExitosa almacena el valor de la impresión exitosa.
     */
    public String getImpresionExitosa() {
        return impresionExitosa;
    }
    
    /**
     * @param impresionExitosa almacena el valor de la impresión exitosa.
     */
    public void setImpresionExitosa(String impresionExitosa) {
        this.impresionExitosa = impresionExitosa;
    }
    
    /**
     * @return opcionSelecionadaFirmaDigital almacena opción seleccionada en firma digital.
     */
    public String getOpcionSelecionadaFirmaDigital() {
        return opcionSelecionadaFirmaDigital;
    }
    
    /**
     * @param opcionSelecionadaFirmaDigital almacena opción seleccionada en firma digital.
     */
    public void setOpcionSelecionadaFirmaDigital(String opcionSelecionadaFirmaDigital) {
        this.opcionSelecionadaFirmaDigital = opcionSelecionadaFirmaDigital;
    }
    
    /**
     * @return descripcionAntecedente almacena la descripción del documento antecedente.
     */
    public String getDescripcionAntecedente() {
        return descripcionAntecedente;
    }
    
    /**
     * @param descripcionAntecedente almacena la descripción del documento antecedente.
     */
    public void setDescripcionAntecedente(String descripcionAntecedente) {
        this.descripcionAntecedente = descripcionAntecedente;
    }
    
    /**
     * @return bloquearNumeroDocumetoInscrito bloquea campo numero documento inscrito.
     */
    public boolean isBloquearNumeroDocumetoInscrito() {
        return bloquearNumeroDocumetoInscrito;
    }
    
    /**
     * @param bloquearNumeroDocumetoInscrito bloquea campo numero documento inscrito.
     */
    public void setBloquearNumeroDocumetoInscrito(boolean bloquearNumeroDocumetoInscrito) {
        this.bloquearNumeroDocumetoInscrito = bloquearNumeroDocumetoInscrito;
    }
    
    /**
     * @return asignarNUIP realiza asignación de NUIP.
     */
    public boolean isAsignarNUIP() {
        return asignarNUIP;
    }
    
    /**
     * @param asignarNUIP realiza asignación de NUIP.
     */
    public void setAsignarNUIP(boolean asignarNUIP) {
        this.asignarNUIP = asignarNUIP;
        verificarCambioNuip();
    }
    
    /**
     * @return segundoApellMadreRequerido vuelve requerido el segundo apellido de la madre del inscrito.
     */
    public boolean isSegundoApellMadreRequerido() {
        return segundoApellMadreRequerido;
    }
    
    /**
     * @param segundoApellMadreRequerido vuelve requerido el segundo apellido de la madre del inscrito.
     */
    public void setSegundoApellMadreRequerido(boolean segundoApellMadreRequerido) {
        this.segundoApellMadreRequerido = segundoApellMadreRequerido;
    }

    /**
     * @return mostrarBotonIntercambiarApellidos muestra botón de intercambio de apellidos.
     */
    public boolean isMostrarBotonIntercambiarApellidos() {
        return mostrarBotonIntercambiarApellidos;
    }
    
    /**
     * @param mostrarBotonIntercambiarApellidos muestra botón de intercambio de apellidos.
     */
    public void setMostrarBotonIntercambiarApellidos(boolean mostrarBotonIntercambiarApellidos) {
        this.mostrarBotonIntercambiarApellidos = mostrarBotonIntercambiarApellidos;
    }

    /**
     * @return cambiosParticula arreglo que contiene la partícula del inscrito.
     */
    public String[] getCambiosParticula() {
        return cambiosParticula;
    }
    
    /**
     * @return grabarParticula incluye partícula. 
     */
    public boolean isGrabarParticula() {
        return grabarParticula;
    }
    
    /**
     * @param grabarParticula incluye partícula. 
     */
    public void setGrabarParticula(boolean grabarParticula) {
        this.grabarParticula = grabarParticula;
    }
    
    /**
     * @return cancelarMensaje mensaje cancelar registro.
     */
    public String getCancelarMensaje() {
        return cancelarMensaje;
    }
    
    /**
     * @param cancelarMensaje mensaje cancelar registro.
     */
    public void setCancelarMensaje(String cancelarMensaje) {
        this.cancelarMensaje = cancelarMensaje;
    }
    
    /**
     * @return posponerLibroVarios pospone libro de varios.
     */
    public boolean isPosponerLibroVarios() {
        return posponerLibroVarios;
    }
    
    /**
     * @param posponerLibroVarios pospone libro de varios.
     */
    public void setPosponerLibroVarios(boolean posponerLibroVarios) {
        this.posponerLibroVarios = posponerLibroVarios;
    }
    
    /**
     * @return sizeNota tamaño de las notas ingresadas.
     */
    public int getSizeNota() {
        return sizeNota;
    }
    
    /**
     * @param sizeNota tamaño de las notas ingresadas.
     */
    public void setSizeNota(int sizeNota) {
        this.sizeNota = sizeNota;
    }
    
    /**
     * @return serialAReemplazarRCN seria a reemplazar.
     */
    public String getSerialAReemplazarRCN() {
        return serialAReemplazarRCN;
    }
    
    /**
     * @param serialAReemplazarRCN seria a reemplazar.
     */
    public void setSerialAReemplazarRCN(String serialAReemplazarRCN) {
        this.serialAReemplazarRCN = serialAReemplazarRCN;
    }
    
    /**
     * @return continuarGrabar bandera para continuar grabación.
     */
    public Boolean getContiuarGrabar() {
        return continuarGrabar;
    }
    
    /**
     * @param continuarGrabar bandera para continuar grabación.
     */
    public void setContinuarGrabar(Boolean continuarGrabar) {
        this.continuarGrabar = continuarGrabar;
    }
    
    /**
     * @return mostrarPrimerDialogoGrabacion bandera para mostrar dialogo grabación.
     */
    public boolean isMostrarPrimerDialogoGrabacion() {
        return mostrarPrimerDialogoGrabacion;
    }
    
    /**
     * @param mostrarPrimerDialogoGrabacion bandera para mostrar dialogo grabación.
     */
    public void setMostrarPrimerDialogoGrabacion(boolean mostrarPrimerDialogoGrabacion) {
        this.mostrarPrimerDialogoGrabacion = mostrarPrimerDialogoGrabacion;
    }
    
    /**
     * @return mostrarSegundoDialogoGrabacion bandera para mostrar dialogo grabación.
     */
    public boolean isMostrarSegundoDialogoGrabacion() {
        return mostrarSegundoDialogoGrabacion;
    }   
    
    /**
     * @param mostrarSegundoDialogoGrabacion bandera para mostrar dialogo grabación.
     */
    public void setMostrarSegundoDialogoGrabacion(boolean mostrarSegundoDialogoGrabacion) {
        this.mostrarSegundoDialogoGrabacion = mostrarSegundoDialogoGrabacion;
    }
    
    /**
     * @return habilitaListaClaseDocumentoTestigos habilita lista clase documento testigos.
     */
    public boolean isHabilitaListaClaseDocumentoTestigos() {
        return habilitaListaClaseDocumentoTestigos;
    }
    
    /**
     * @param habilitaListaClaseDocumentoTestigos habilita lista clase documento testigos.
     */
    public void setHabilitaListaClaseDocumentoTestigos(boolean habilitaListaClaseDocumentoTestigos) {
        this.habilitaListaClaseDocumentoTestigos = habilitaListaClaseDocumentoTestigos;
    }
    
    /**
     * @return deshabilitaCamposTestigos deshabilita campos testigos.
     */
    public boolean isDeshabilitaCamposTestigos() {
        return deshabilitaCamposTestigos;
    }
    
    /**
     * @param deshabilitaCamposTestigos deshabilita campos testigos.
     */
    public void setDeshabilitaCamposTestigos(boolean deshabilitaCamposTestigos) {
        this.deshabilitaCamposTestigos = deshabilitaCamposTestigos;
    }
    
    /**
     * @return tiposDocumentosTestigoUno lista documentos testigo uno.
     */
    public List<TipoDocRCx> getTiposDocumentosTestigoUno() {
        return tiposDocumentosTestigoUno;
    }
    
    /**
     * @param tiposDocumentosTestigoUno lista documentos testigo uno.
     */
    public void setTiposDocumentosTestigoUno(List<TipoDocRCx> tiposDocumentosTestigoUno) {
        this.tiposDocumentosTestigoUno = tiposDocumentosTestigoUno;
    }
    
    /**
     * @return tiposDocumentosTestigoDos lista documentos testigo dos.
     */
    public List<TipoDocRCx> getTiposDocumentosTestigoDos() {
        return tiposDocumentosTestigoDos;
    }
    
    /**
     * @param tiposDocumentosTestigoDos lista documentos testigo dos.
     */
    public void setTiposDocumentosTestigoDos(List<TipoDocRCx> tiposDocumentosTestigoDos) {
        this.tiposDocumentosTestigoDos = tiposDocumentosTestigoDos;
    }
    
    /**
     * @return tipoInputNumeroDocTestigoUno tipo de campo testigo uno.
     */
    public String getTipoInputNumeroDocTestigoUno() {
        return tipoInputNumeroDocTestigoUno;
    }
    
    /**
     * @param tipoInputNumeroDocTestigoUno tipo de campo testigo uno.
     */
    public void setTipoInputNumeroDocTestigoUno(String tipoInputNumeroDocTestigoUno) {
        this.tipoInputNumeroDocTestigoUno = tipoInputNumeroDocTestigoUno;
    }
    
    /**
     * @return tipoInputNumeroDocTestigoDos tipo de campo testigo dos.
     */
    public String getTipoInputNumeroDocTestigoDos() {
        return tipoInputNumeroDocTestigoDos;
    }
    
    /**
     * @param tipoInputNumeroDocTestigoDos tipo de campo testigo dos.
     */
    public void setTipoInputNumeroDocTestigoDos(String tipoInputNumeroDocTestigoDos) {
        this.tipoInputNumeroDocTestigoDos = tipoInputNumeroDocTestigoDos;
    }
    
    /**
     * @return deshabilitaCamposDeclarante deshabilita campos declarante.
     */
    public boolean isDeshabilitaCamposDeclarante() {
        return deshabilitaCamposDeclarante;
    }
    
    /**
     * @param deshabilitaCamposDeclarante deshabilita campos declarante.
     */
    public void setDeshabilitaCamposDeclarante(boolean deshabilitaCamposDeclarante) {
        this.deshabilitaCamposDeclarante = deshabilitaCamposDeclarante;
    }
    
    /**
     * @return tipoInputNumeroDocPadre tipo de campo número documento del padre del inscrito. 
     */
    public String getTipoInputNumeroDocPadre() {
        return tipoInputNumeroDocPadre;
    }
    
    /**
     * @param tipoInputNumeroDocPadre tipo de campo número documento del padre del inscrito.
     */
    public void setTipoInputNumeroDocPadre(String tipoInputNumeroDocPadre) {
        this.tipoInputNumeroDocPadre = tipoInputNumeroDocPadre;
    }
    
    /**
     * @return claseDocumentoTestigo clase de documento del testigo.
     */
    public ClaseDoc getClaseDocumentoTestigo() {
        return claseDocumentoTestigo;
    }
    
    /**
     * @param claseDocumentoTestigo clase de documento del testigo.
     */
    public void setClaseDocumentoTestigo(ClaseDoc claseDocumentoTestigo) {
        this.claseDocumentoTestigo = claseDocumentoTestigo;
    }
    
    /**
     * @return bloquearSerialfechaBusqueda.
     */
    public boolean isBloquearSerialfechaBusqueda() {
        return bloquearSerialfechaBusqueda;
    }

    /**
     * @param bloquearSerialfechaBusqueda.
     */
    public void setBloquearSerialfechaBusqueda(boolean bloquearSerialfechaBusqueda) {
        this.bloquearSerialfechaBusqueda = bloquearSerialfechaBusqueda;
    }
    
    /**
     * @return controlGeneral genera conexión con DB.
     */
    public VCRCGeneral getControlGeneral() {
        return controlGeneral;
    }
    
    /**
     * @param controlGeneral genera conexión con DB.
     */
    public void setControlGeneral(VCRCGeneral controlGeneral) {
        this.controlGeneral = controlGeneral;
    }
    
    /**
     * @return pestaniaActual.
     */
    public String getPestaniaActual() {
        return pestaniaActual;
    }
    
    /**
     * @param pestaniaActual.
     */
    public void setPestaniaActual(String pestaniaActual) {
        this.pestaniaActual = pestaniaActual;
    }

    /**
     * @return pestaniaProxima.
     */
    public String getPestaniaProxima() {
        return pestaniaProxima;
    }
    
    /**
     * @param pestaniaProxima.
     */
    public void setPestaniaProxima(String pestaniaProxima) {
        this.pestaniaProxima = pestaniaProxima;
    }

    /**
     * @return continuarPestanaOficinaRegistro.
     */
    public boolean isContinuarPestanaOficinaRegistro() {
        return continuarPestanaOficinaRegistro;
    }
    
    /**
     * @param continuarPestanaOficinaRegistro.
     */
    public void setContinuarPestanaOficinaRegistro(boolean continuarPestanaOficinaRegistro) {
        this.continuarPestanaOficinaRegistro = continuarPestanaOficinaRegistro;
    }

    /**
     * @return TIPO_CAMPO_NUMERICO.
     */
    public String getTIPO_CAMPO_NUMERICO() {
        return TIPO_CAMPO_NUMERICO;
    }
    
    /**
     * @return  TIPO_CAMPO_TEXTO.
     */
    public String getTIPO_CAMPO_TEXTO() {
        return TIPO_CAMPO_TEXTO;
    }

    /**
     * @return SIGUIENTE_TEXTO.
     */
    public String getSIGUIENTE_TEXTO() {
        return SIGUIENTE_TEXTO;
    }
    
    /**
     * @param SIGUIENTE_TEXTO.
     */
    public void setSIGUIENTE_TEXTO(String SIGUIENTE_TEXTO) {
        this.SIGUIENTE_TEXTO = SIGUIENTE_TEXTO;
    }
    
    /**
     * @return CONTINUAR_GRAB_GUARDAR_TEXTO.
     */
    public String getCONTINUAR_GRAB_GUARDAR_TEXTO() {
        return CONTINUAR_GRAB_GUARDAR_TEXTO;
    }

    /**
     * @return operacion.
     */
    public String getOperacion() {
        return operacion;
    }
    
    /**
     * @param operacion.
     */
    public void setOperacion(String operacion) {
        this.operacion = operacion;
    }
    
    /**
     * @return CODIGO_NOTA_LIBRO_VARIOS.
     */
    public Integer getCODIGO_NOTA_LIBRO_VARIOS() {
        return CODIGO_NOTA_LIBRO_VARIOS;
    }
    
    /**
     * @param CODIGO_NOTA_LIBRO_VARIOS.
     */
    public void setCODIGO_NOTA_LIBRO_VARIOS(Integer CODIGO_NOTA_LIBRO_VARIOS) {
        this.CODIGO_NOTA_LIBRO_VARIOS = CODIGO_NOTA_LIBRO_VARIOS;
    }
    
    /**
     * @return oldRcn Objeto rcn antiguo.
     */
    public Rcn getOldRcn() {
        return oldRcn;
    }
    
    /**
     * @param oldRcn Objeto rcn antiguo.
     */
    public void setOldRcn(Rcn oldRcn) {
        this.oldRcn = oldRcn;
    }

    /**
     * @return tipoDenunciantes, Objeto de presentación que representa los tipos
     * de declarante.
     */
    public List<SelectItem> getTipoDenunciantes() {
        return tipoDenunciantes;
    }
    
    /**
     * @param informacionLibroVariosRequerido Información requerida libro varios.
     */
    public boolean isInformacionLibroVariosRequerido() {
        return informacionLibroVariosRequerido;
    }
    
    /**
     * @return informacionLibroVariosRequerido información requerida libro varios.
     */
    public void setInformacionLibroVariosRequerido(boolean informacionLibroVariosRequerido) {
        this.informacionLibroVariosRequerido = informacionLibroVariosRequerido;
    }
    
    /**
     * @return requeridoCamposDeclarante.
     */
    public boolean isRequeridoCamposDeclarante() {
        return requeridoCamposDeclarante;
    }

    /**
     * @param requeridoCamposDeclarante.
     */
    public void setRequeridoCamposDeclarante(boolean requeridoCamposDeclarante) {
        this.requeridoCamposDeclarante = requeridoCamposDeclarante;
    }
    
    /**
     * @return mostrarConfirmacionImprimirBorradorEdicion.
     * Creado por la HU-86
     */
    public Boolean getMostrarConfirmacionImprimirBorradorEdicion() {
        return mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * @param mostrarConfirmacionImprimirBorradorEdicion.
     * Creado por la HU-86
     */
    public void setMostrarConfirmacionImprimirBorradorEdicion(Boolean mostrarConfirmacionImprimirBorradorEdicion) {
        this.mostrarConfirmacionImprimirBorradorEdicion = mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * @return libroVariosService.
     * Creado por la HU-86
     */
    public LibroVariosService getLibroVariosService() {
        return libroVariosService;
    }
    
    /**
     * @param libroVariosService.
     * Creado por la HU-86
     */
    public void setLibroVariosService(LibroVariosService libroVariosService) {
        this.libroVariosService = libroVariosService;
    }
    
    /**
     * @return notas.
     * Creado por la HU-86
     */
    public List<Notas> getNotas() {
        return notas;
    }
    
    /**
     * @param notas.
     * Creado por la HU-86
     */
    public void setNotas(List<Notas> notas) {
        this.notas = notas;
    }
    
    /**
     * @return tiposDocumentos.
     * Creado por la HU-86
     */
    public HashMap<Object, Object> getTiposDocumentos() {
        return tiposDocumentos;
    }

    /**
     * @return NOTA_NOTA_ADOPCION.
     * Creado por la HU-86
     */
    public int getNOTA_ADOPCION() {
        return NOTA_ADOPCION;
    }
    
    /**
     * @return NOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO.
     * Creado por la HU-86
     */
    public int getNOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO() {
        return NOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO;
    }
   
    /**
     * @return COD_TIPO_DOCUMENTO_SIN_INFORMACION.
     * Creado por la HU-86
     */
    public static String getCOD_TIPO_DOCUMENTO_SIN_INFORMACION() {
        return COD_TIPO_DOCUMENTO_SIN_INFORMACION;
    }  
}
