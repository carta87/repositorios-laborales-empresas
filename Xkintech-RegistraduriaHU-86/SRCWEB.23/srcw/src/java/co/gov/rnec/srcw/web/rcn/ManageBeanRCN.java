/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasRCNDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.dto.TiposDocRCxDTO;
import co.gov.rnec.srcw.business.impresion.CtrlImpresionBorrador;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.nacimiento.CtrlExpedirRCN;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Actacomplementaria;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.ParseException;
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
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.PostConstruct;
import javax.el.ELContext;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.component.UISelectItems;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang.StringUtils;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FlowEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import javax.persistence.EntityManager;

import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.Session;
import org.primefaces.component.calendar.Calendar;
import org.primefaces.component.selectonemenu.SelectOneMenu;

/**
 * Manage Bean utilizad@ para controlar la logica de la vista del formulario
 * para expedir un RCN
 * <p>
 * 08/08/2019
 *
 * <p>
 * Modificacion</p>
 * <ul>
 * <li>Se agrega el atributo {@link #oficinaUsuario}</li>
 * <li>Se agrega el atributo {@link #fechaNacimientoMadre}</li>
 * <li>Se agrega el atributo {@link #fechaNacimientoPadre}</li>
 * <li>Se agrega el atributo {@link #sexoMadre}</li>
 * <li>Se agrega el atributo {@link #sexoPadre}</li>
 * <li>Se agrega el metodo {@link #validarEdadPadres()}</li>
 * <li>Se agrega el metodo {@link #validarSexoPadres()}</li>
 * <li>Se agrega el metodo {@link #intercambiarApellidos()}</li>
 * </ul>
 * <p>
 * Jose Polo - 31-10-2019</p>
 *
 * @author Carlos D. Escobar
 */
@ViewScoped
@ManagedBean(name = "ManageBeanRCN")
public class ManageBeanRCN extends AbstractCtrl implements Serializable {

    /**
     * Variable que almacena función que configura elementos de la vista (UIInput) como validos
     * <p>Modificaciones:</p>
 	 * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     *
     */
    protected static final Consumer<UIInput>ELEMENTO_VALIDO_SETTER = new Consumer<UIInput>() {
        @Override
        public void accept(UIInput element) {
            element.setValid(true);
        }
    };
    
    private static final Logger LOG = Logger.getLogger(ManageBeanRCN.class.getName());
    
     /** Identificador de tabla RCN en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    
     /** Identificador de la columna estado RCN en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));

    /**
     * Tipo de denunciante natural
     */
    private final Character TIPO_DECLARANTE_NATURAL = 'N';

    /**
     * Tipo de declarante jurídico
     */
    private final Character TIPO_DECLARANTE_JURIDICO = 'J';
    
    /**
     * Valor del campo usarDatosDe, cuando se selecciona padre
     */
    private final String USAR_DATOS_PADRE = "P";
    
    /**
     * Valor del campo usarDatosDe, cuando se selecciona padre
     */
    private final String USAR_DATOS_MADRE = "M";
    
    /**
     * Valor del campo usarDatosDe, cuando se selecciona otro
     */
    private final String USAR_DATOS_OTRO = "O";
    
    /**
     * Códogo de nota de libro de varios
     */
    private final Integer CODIGO_NOTA_LIBRO_VARIOS = 232;
    
    /**
     * Código de nota de acta complementaria
     */
    private final Integer CODIGO_NOTA_ACTA_COMPLEMENTARIA = 233;
    
    /**
     * Idioma de la session
     */
    private final String idioma = ((String) super.getFromSession("language") == null) || ((String) super.getFromSession("language")).isEmpty() ? 
            PropertyGetter.getConfigProperty("IDIOMA_BASE") : (String) super.getFromSession("language");
    
    /**
     * Objeto de localización geográfica.
     */
    private final Locale currentLocale = new Locale(idioma);
    
    /**
     * resourceBundle de los mensajes a obtener desde el archivo co.gov.rnec.srcw.languages.Mensajes
     */
    private final ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
    
    /**
     * Validacion de si el intercambio de apellidos fue seleccionado
     */
    boolean intercambioApellido = false;

    /**
     * Variable flag para indicar si se ha iniciado o no el bean
     */
    private Boolean beanIniciado;
    
    /**
     * Reconocimiento paterno afirmativo
     */
    private Character RECONOCIMIENTO_PATERNO_SI = '1';
    
    /**
     * Tipo de documento antecedente testigos
     */
    final private String TIPO_DOC_ANT_TESTIGOS = "TE";
    
    /**
     * Particula sin particula
     */
    private String PARTICULA_SIN_PARTICULA;
    
    /**
     * Valida si la acción del siguiente viene desde el modal idMensageExisteRcn
     */
    private Boolean siguienteDesdeModal;
    
    /**
     * ID cliente de pestaña de datos nacimiento
     */
    private Object PESTANIA_DATOS_NACIMIENTO_ID = "datosNacimiento";
    
    /**
     * Listado de ID de los elementos de la pestaña oficina de inscripción
     */
    private List<String> elementosOficina;
    
    /**
     * Listado de ID de los elementos de la pestaña datos de nacimiento
     */
    private List<String> elementosNacimiento;
    
    /**
     * ID del formulario generarRcn
     */
    private String CLIENTE_ID_FORMULARIO;
    
    /**
     * Listado de elementos en la pestaña denunciante
     */
    private List<String> elementosDenunciante;
    
    /**
     * Listado de elementos en la pestaña documento antecedente
     */
    private List<String> elementosDocumentoAntecedente;
    
    /**
     * Almacena el valor en base de datos ID=57 (SIRCANI.PARAMETRO) para mostrar o no condicionalmente el botón de intercambio de apellidos
     */
    private Boolean habilitarBotonIntercApellidos;
    
    /**
     * Listado de elementos que existen en el formulario
     */
    private List<List<String>> elementosFormulario;

    /**
     * Valor de tecla de acceso abreviado del teclado con el botón siguiente
     */
    private String teclaAccesoBotonSiguiente;
    
    /**
     * Valor del texto que se muestra en el botón siguiente cuando se está en la pestaña de imprimir borrador
     */
    final private String CONTINUAR_GRAB_GUARDAR_TEXTO = "G - Continuar grabación y Guardar";
    
    /**
     * ManagedBeanProperty que almacena una instancia a la clase BorradorRcnBean, usada para mostrar el PDF del registro
     */
    @ManagedProperty("#{borradorRcnBean}")
    private BorradorRcnBean borradorRcnBean;
    
    /**
     * Bean encargado de almacenar las listas usadas en el formulario de expedición
     */
    @ManagedProperty("#{managedBeanRcnListas}")
    private ManagedBeanRcnListas managedBeanRcnListas;
    
    /**
     * Objeto que almacena la información relacionada al formulario de libro de
     * varios
     */
    @ManagedProperty("#{libroVariosDTO}")
    private LibroVariosDTO libroVariosDTO;
    
    /**
     * Listado de notas asociadas al registro RCN 
     */
    private List<Notas> listadoNotas;
    
    /**
     * Muestra el los controles de confirmación de impresión de borrador
     */
    private Boolean mostrarConfirmacionImprimirBorrador;

    /**
     * Variable usada para mostrar el dialogo de posponer libro de varios
     */
    private boolean posponerLibroVarios;
    
    /**
     * Variable para controlar la aparición del botón siguiente con evento AJAX, usado para actualizar las pestañas del wizard
     */
    private boolean botonSiguienteAjax;
    
    /**
     * Tipo de campo numérico en los input element del navegador
     */
    private final String TIPO_CAMPO_NUMERICO = "number";

    /**
     * Tipo de campo de texto en los input element del navegador
     */
    private final String TIPO_CAMPO_TEXTO = "text";

    /**
     * @return Nombre de la pestaña
     */
    private String pestania;
    
    /**
     * ruta del borrador
     */
    
    private String rutaBorrador;

    /**
     * booleano para activar el libro de varios
     */
    private boolean activaLibroVarios;

    /**
     * Tipo de input según el tipo de documento que se seleccione para el
     * inscrito
     */
    private String tipoInputNumeroDocInscrito;

    /**
     * Almacena el texto del botón de siguiente
     */
    private String textoBotonSiguiente;

    /**
     * referencia del pdf con el borrador del registro
     */
    private StreamedContent borrador;

    /**
     * Indica si la impresión del borrador fue realizada de forma exitosa o no.
     */
    private String impresionExitosa;
    
    /**
     * parametro item get
     */
    private String paramItem;

    /**
     * flag que indica que se puede grabar el registro, se habilita cuando el
     * usuario esta de acuerdo con el borrador
     */
    private Boolean continuarGrabar;
    
    /**
     * Contexto del Mangebean para abrir modal
     */
    RequestContext contexto;
    
    /**
     * Contiene el listado de notas que se mostraran
     */
    List<NotasRCNDTO> listadoNotasDTO;
    
    /**
     * Variable que contiene la expresion regular que valida el numero de
     * documento del testigo 2
     */
    private String tipoInputNumeroDocTestigo2;
    
    /**
     * Variable que contiene la expresion regular que valida el numero de
     * documento del testigo 1
     */
    private String tipoInputNumeroDocTestigo1;
    
    /**
     * Variable que contiene la expresion regular que valida el numero de
     * documento del padre
     */
    private String tipoInputNumeroDocPadre;
    
    /**
     * Variable que contiene la expresion regular que valida el numero de
     * documento de la madre
     */
    private String tipoInputNumeroDocDeclarante;
    
    /**
     * Variable que contiene la expresion regular que valida el numero de
     * documento de la madre
     */
    private String tipoInputNumeroDocMadre;
    
    /**
     * Listado de tipos de antecedentes para los combobox del formulario
     */
    private List<TipoDocAntecedente> listadoTipoDocAntecentes;
    
    /**
     * Listado de declarantes juridos para los combobox del formulario
     */
    private List<TipoDeclaranteJuridicoRCx> listadoDeclarantesJuridicos;
    
    /**
     * Bandera que indica que el denunciante es juridico, es utilizado para
     * mostrar u ocultar campos
     */
    private boolean denuncianteJuridico;
    
    /**
     * Bandera que indica que el denunciante es natural, es utilizado para
     * mostrar u ocultar campos
     */
    private boolean denuncianteNatural;
    
    /**
     * Variable que almacenara los datos de la sangre del inscrito para
     * validaciones
     */
    private GrupoSang sangreInscrito;
    
    /**
     * Listado de tipos de documento por implicado
     */
    List<TiposDocRCxDTO> listadoDocumentosFormulario;
    
    /**
     * Bandera que indica si bloquear la informacion complementaria (Nombres,
     * apellidos, etc) del inscrito
     */
    private boolean bloquearInformacionInscrito;
    
    /**
     * Bandera que indica si bloquear el numero de documento del inscrito
     */
    private boolean bloquearNumeroInscrito;
    
    /**
     * Bandera para bloquear la nacionalidad de la madre
     */
    private boolean bloquearNacionalidadMadre;
    
    /**
     * Bandera para bloquear la segunda nacionalidad de la madre
     */
    private boolean bloquearNacionalidad2Madre;
    
    /**
     * Bandera para bloquear la numero de documento de la madre
     */
    private boolean bloquearNumDocumentoMadre;
    
    /**
     * Bandera para bloquear los nombres de la madre
     */
    private boolean bloquearNombresMadre;
    
    /**
     * Bandera para bloquear la nacionalidad del padre
     */
    private boolean bloquearNacionalidadPadre;
    
    /**
     * Bandera para bloquear la segunda nacionalidad del padre
     */
    private boolean bloquearNacionalidad2Padre;
    
    /**
     * Bandera para bloquear la numero de documento del padre
     */
    private boolean bloquearNumDocumentoPadre;
    
    /**
     * Bandera para bloquear los nombres del padre
     */
    private boolean bloquearNombresPadre;
    
    /**
     * Bandera para bloquear los datos (Nombre,apellidos..) del testigo 1
     */
    private boolean bloquearDatosT1;
    
    /**
     * Bandera para bloquear los datos (Nombre,apellidos..) del testigo 2
     */
    private boolean bloquearDatosT2;
    
    /**
     * Lista que contiene los tipos de documento para los combobox del
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosInscrito;
    
    /**
     * Lista que contiene los tipos de documento para los combobox del
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosMadre;
    
    /**
     * Lista que contiene los tipos de documento para los combobox del
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosPadre;
    
    /**
     * Listado de tipos de documento para el denunciante utilizado en el
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosDenunciante;
    
    /**
     * Listado de tipos de documento para el testigo 1 utilizado en el
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosTestigo1;
    
    /**
     * Listado de tipos de documento para el denunciante utilizado en el
     * formulario
     */
    private List<TipoDocRCx> tiposDocumentosTestigo2;
    
    /**
     * Listado de paises del formulario
     */
    private List<Pais> listadoPais;
    
    /**
     * Lista que contiene los departamentos para los combobox del formulario
     */
    private List<Depto> listadoDepartamentos;
    
    /**
     * Lista que contiene los municipios para los combobox del formulario
     */
    private List<Mpio> listadoMunicipios;
    
    /**
     * Lista que contiene los corregimientos para los combobox del formulario
     */
    private List<Correg> listadoCorregimiento;
    
    /**
     * Lista que contiene los grupos sanguineos para los combobox del formulario
     */
    private List<GrupoSang> listadoGrupoSanguineo;
    
    /**
     * Lista que contiene los factores sanguineos para los combobox del
     * formulario
     */
    private List<GrupoSang> listadoFactorSanguineo;
    
    /**
     * Lista que contiene los tipo de filiacion para los combobox del formulario
     */
    private List<TipoFiliacion> listadoTipoFilacion;
    
    /**
     * Formateador de la fecha
     */
    private DateTimeFormatter formatter;
    
    /**
     * Objeto para llamado al servicio
     */
    protected CtrlExpedirRCN expedirRCNServicio;
    
    /**
     * Objeto que contiene los datos de la oficina que registra el RCN
     */
    private OficinaCompletoDTO datosOficina;
    
    /**
     * Se utliza para informar que el rh es necesario o no segun el grupo
     * sanguineo
     */
    private boolean requeridoFactorRh;

    /**
     * Objeto de instancia de LibroVariosService
     */
    private LibroVariosService libroVariosService;

    /**
     * Objeto que contiene los datos del registro de nacimiento
     */
    private Rcn registroRCN;
    /**
     * Bandera para conocer si los datos de la madre se usaran como denunciante
     */
    private boolean usarMadreDenunciante;
    /**
     * Bandera para conocer si los datos del padre se usaran como denunciante
     */
    private boolean usarPadreDenunciante;

    /**
     * Variable que contiene la expresion regular que valida que no tenga
     * numeros
     */
    private String expresionRegularSinNumeros;

    /**
     * Bandera que indica si bloquear el campo "Funcionario ante quien se hace
     * el reconocimiento"
     */
    private boolean bloquearFuncionarioReconocimiento;
    
    /**
     * Bandera que indica si bloquear el campo pais de nacimiento
     */
    private boolean bloquearPaisNacimiento;
    
    /**
     * Bandera que indica si bloquear el campo departamento de nacimiento
     */
    private boolean bloquearDepartamentoNacimiento;
    
    /**
     * Bandera que indica si bloquear el campo Municipio de nacimiento
     */
    private boolean bloquearMunicipioNacimiento;
    
    /**
     * Bandera que indica si bloquear el campo corregimiento de nacimiento
     */
    private boolean bloquearCorregimientoNacimiento;
    
    /**
     * Bandera que indica si bloquear el campo fecha de nacimiento
     */
    private boolean bloquearFechaNacimiento;
    
    /**
     * tipo de registro a imprimeir (form impresion de borrador)
     */
    private String tipoRegistroImpresion;
    
    /**
     * Contiene los datos de oficina del usuario.
     */
    private Oficina oficinaUsuario;
    
    /**
     * Contiene la fecha de nacimiento de la madre.
     */
    private Date fechaNacimientoMadre;
    
    /**
     * Contiene la fecha de nacimiento del padre.
     */
    private Date fechaNacimientoPadre;
    
    /**
     * Contiene el sexo de la madre.
     */
    private String sexoMadre;
    
    /**
     * Contiene el sexo del padre.
     */
    private String sexoPadre;
    
    /**
     * Indica si el parametro que indica si debe mostrarse o no el boton de
     * intercambio de apellidos tiene el valo inhabilitado o habilitado.
     */
    private boolean parametroMostrarBotonIntercambioApeliidosInhabilitado;
    
    /**
     * Indica si debe mostrarse o no el boton de intercambio de apellidos del
     * inscrito.
     */
    private boolean mostrarBotonIntercambiarApellidos;
    
    /**
     * Indica si debe mostrarse o no el boton de intercambio de apellidos del
     * inscrito.
     */
    private boolean segundoApellInscritroRequerido;
    
    /**
     * Indica si el segundo apellido de la madre es requerido
     */
    private boolean segundoApellMadreRequerido;
    
    /**
     * Indica si el segundo apellido del testigo uno es requerido
     */
    private boolean segundoApellTestigoUnoRequerido;
    
    /**
     * Indica si el segundo apellido del testigo dos es requerido
     */
    private boolean segundoApellTestigoDosRequerido;
    
    /**
     * Indica si el segundo apellido del declarante es requerido
     */
    private boolean segundoApellDeclaranteRequerido;
    
    /**
     * Indica si debe bloquear el reconocimiento paterno o no.
     */
    private boolean bloqueoReconocimientoPaterno;

    /**
     * Indica cual dato se usara en el denunciate natural si OTRO O, PADRE P, MADRE M
     */
    private String usarDatosPadres;

    /**
     * Indica si debe mostrar el componete con el cual se selecciona el tipo de persona natural.
     */
    private boolean mostrarUsoDatosPadres;

    /**
     * Indica si debe bloquear los datos del denunciante
     */
    private boolean bloquearDatosDenuciante;

    /**
     * Indica si debe bloquear los datos del denunciante Padre, cuando este no es valido para ser denunciante
     */
    private boolean bloquearDenuciantePadre;

    /**
     * Indica si debe bloquear los datos del denunciante Madre, cuando este no es valido para ser denunciante
     */
    private boolean bloquearDenucianteMadre;

    /**
     * Indica si debe bloquear el numero de documento del denunciante, cuando se selecciona como denunciante el padre o madre.
     */
    private boolean bloquearNumeroDenuciante;

    /**
     * Indica si debe bloquear el tipo de documento del denunciante, cuando se selecciona como denunciante el padre o madre.
     */
    private boolean bloquearTipoDocDenuciante;
    
    /**
     * Indica si debe bloquear los campos de los testigos 
     */
    private boolean bloquearTestigos;

    /**
     * Se utliza para mostrar el paso en el cual se encuentra el formulario
     */
    private int numeroActual;
    
    /**
     * Se utliza para mostrar el total de pasos
     */
    private int numeroPestanias;

    /**
     * Indica si los datos de la madre son requeridos dado que esto depende del
     * tipo de documento.
     */
    private boolean requeridoDatosMadre;

    /**
     * Indica si el numero de documento del inscrito es requerido dado que esto
     * depende del tipo de documento.
     */
    private boolean requeridoNumDocInscrito;
    
    /**
     * Indica si los datos del padre son requeridos dado que esto depende del
     * tipo de documento.
     */
    private boolean requeridoDatosPadre;

    /**
     * variable en la cual se guardan los mensajes de error o de advertencias
     */
    private String reconfirmarMensaje;
    
    /**
     * variable en la cual se guardan los mensajes que indica que el inscrito
     * cuenta con particula
     */
    private String particulaMensaje;
    
    /**
     * variable en la cual se guardan los mensajes de cancelar
     */
    private String cancelarMensaje = mensajes.getString("alert.salida");

    /**
     * variable en la cual se guardan temporalmente el valor de documento
     * antecedente seleccionado
     */
    private String descDocAntecedente;
    
    /**
     * Indica si se debe bloquear el documento antecedente
     */
    private boolean bloquearClaseDocAnteseden;
    
    /**
     * variable en la cual se guardan los mensajes para cuando existe un rcn
     */
    private String mensageExisteRcn;

    /**
     * variable en la cual se guardan el valor seleccionado en la pestaña de
     * imprimir borrador
     */
    private String opcionSelecionadaFirmaDigital;
    
    /**
     * Indica que se debo bloquear o no el documento presentado
     */
    private boolean bloquearDocumentopresentado;

    /**
     * Indica si se debe mostrar el campo de nacido vivo.
     */
    private boolean mostrarNumeroNacidoVivo;
    
    /**
     * Indica si Existe un RCN.
     */
    private boolean existeRcn;
    
    /**
     * Indica si se debe grabajar la particula.
     */
    private boolean grabarParticula = true;
    
    /**
     * Indica que declarante fue seleccionado.
     */
    private String desJuridico;
    
    /**
     * usuario de la sesion
     */
    private SgrUsuario usuarioSes;
    
    /**
     * Arreglo que obtiene la particula y el apellido original cuando se realiza deschequea la particula
     */
    private final String[] cambiosParticula = new String[2];
    
    /**
     * Verdadero cuando el denunciante es valido
     */
    private boolean denuncianteValido;
    /**
     * Muestra el los controles de confirmación de impresión de borrador para la
     * funcionalidad de Edición de Seriales.
     * Creado para la HU-86.
     */
    private Boolean mostrarConfirmacionImprimirBorradorEdicion;
    
    /**
     * Mensje para la alerta de doble inscripcion NAF
     */
    private String mensajeExisteDobleInscripcion;
    /**
     * Formateador de la fecha.
     */
    private DateTimeFormatter formatterOficina;
    /**
     * Constructor
     */
    public ManageBeanRCN() {
        this.beanIniciado = false;
    }
    
    /**
     * Codigo que genera la reconfirmacion con los datos del inscrito para validar
     * si se ejecutara el cambio desde un modal.
     * 
     * <p><b>Sergio Portilla</b> - 22/01/2020</p>
     */
    public void asignarReconfirmarMensaje() {
        if (registroRCN != null) {
            MessageFormat formatter = new MessageFormat("", currentLocale);

            DateFormat formatearFecha = new SimpleDateFormat("dd/MM/yyyy");
            DateFormat formatearHora = new SimpleDateFormat("HH:mm");

            String particula = "";
            if (registroRCN.getParticulaInscrito() != null && !registroRCN.getParticulaInscrito().equals("0")) {
                particula = registroRCN.getParticulaInscrito().equals("1") ? " DE" : " VIUDA DE";
            }

            Object[] argumentosMensaje = {
                registroRCN.getPrimerApellidoInscrito() != null
                ? registroRCN.getPrimerApellidoInscrito()
                .concat(particula).concat(
                registroRCN.getSegundoApellidoInscrito() != null
                ? " " + registroRCN.getSegundoApellidoInscrito() : ""
                ) : "",
                registroRCN.getPrimerNombreInscrito() != null
                ? registroRCN.getPrimerNombreInscrito()
                .concat(
                registroRCN.getSegundoNombreInscrito() != null
                ? " " + registroRCN.getSegundoNombreInscrito() : ""
                ) : "",
                registroRCN.getClaseDocIdentidadInscrito() != null &&
                !registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals("SI")
                ? registroRCN.getClaseDocIdentidadInscrito().getDescripcion().concat(
                registroRCN.getNumeroDocIdentidadInscrito() != null
                ? registroRCN.getNumeroDocIdentidadInscrito() : "") :  (
                registroRCN.getClaseDocIdentidadInscrito() != null 
                ? registroRCN.getClaseDocIdentidadInscrito().getDescripcion():""),
                registroRCN.getFechaNacimientoInscrito() != null
                ? formatearFecha.format(registroRCN.getFechaNacimientoInscrito()).concat(" ") : "",
                registroRCN.getHoraNacimientoInscrito() != null
                ? formatearHora.format(registroRCN.getHoraNacimientoInscrito()) : ""
            };
            formatter.applyPattern(mensajes.getString("exprcn.val.error.reconfirmar"));
            reconfirmarMensaje = formatter.format(argumentosMensaje);
        }
    }

    /**
     * Metodo que guarda el tipo de documento de la madre cuando este es
     * seleccionado
     * <p>
     * Carlos D: Escobar
     * <p>
     * 20/08/2019
     *
     * <p>Modificación</p> 
     * <p>HU-91 Se agrega condicional para campos obligatorios de padre y madre
     * cuando el tipo de filiación sea legitimo o extramatrimonial reconocido
     * y cuando es extramatrimonial no reconocido se verifica el diligenciamiento
     * de un progenitor</p>
     * <p>Autor: David Santana - Nitolo - 28/11/2023.</p>
     * 
     * @param e evento de cambio
     */
    public void cargarTipoDocumentoMadre(ValueChangeEvent e) {
        registroRCN.setClaseDocIdentidadMadre((ClaseDoc) e.getNewValue());
        Pais paisNacimiento = this.expedirRCNServicio.buscarPais(24400);
        bloquearNacionalidadMadre = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadMadre());
        bloquearNacionalidad2Madre = false;
        if(registroRCN.getClaseDocIdentidadMadre() != null){
            //Se verifica si la madre pertenecía a algpun testigo antes de limpiar el valor del documento de identificación
            this.actualizarDatosTestigos(this.registroRCN.getNumDocIdentidadMadre(),(ClaseDoc) e.getOldValue());
            
            if ((registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA) 
                    || registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                tipoInputNumeroDocMadre = TIPO_CAMPO_NUMERICO;
                this.registroRCN.setPrimeraNacionalidadMadre(paisNacimiento);
                bloquearNumDocumentoMadre = false;
                bloquearNacionalidadMadre = true;
                bloquearNacionalidad2Madre = false;
                bloquearNombresMadre = true;
                requeridoDatosMadre = true;
                
            } else if (registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                //HU-91 Inicio
                if (PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO")
                        .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))
                        || PropertyGetter.getConfigProperty("FILIACION_LEGITIMO")
                                .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))) {
                    registroRCN.setClaseDocIdentidadMadre(null);
                    bloquearNumDocumentoMadre = true;
                    bloquearNacionalidadMadre = false;
                    bloquearNacionalidad2Madre = false;
                    bloquearNombresMadre = false;
                    requeridoDatosMadre = true;
                } else {
                    bloquearNumDocumentoMadre = true;
                    bloquearNacionalidadMadre = false;
                    bloquearNacionalidad2Madre = false;
                    bloquearNombresMadre = false;
                    requeridoDatosMadre = false;

                    //Limpieza del denunciante en caso de haber sido seleccionado
                    if (this.getUsarDatosPadres() != null && this.getUsarDatosPadres().equals(USAR_DATOS_MADRE)) {
                        Boolean isDenuncianteLimpiado = this.limpiarDenunciante();
                    }
                } //HU-91 Fin
            } else {
                bloquearNumDocumentoMadre = false;
                bloquearNacionalidadMadre = false;
                bloquearNacionalidad2Madre = false;
                bloquearNombresMadre = false;
                requeridoDatosMadre = true;
            }
            tipoInputNumeroDocMadre = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadMadre());
            this.registroRCN.setPrimeraNacionalidadMadre(null);
            this.registroRCN.setSegundaNacionalidadMadre(null);
            this.registroRCN.setPrimerApellidoMadre("");
            this.registroRCN.setSegundoApellidoMadre("");
            this.registroRCN.setPrimerNombreMadre("");
            this.registroRCN.setSegundoNombreMadre("");
            this.registroRCN.setParticulaMadre("0");
            this.registroRCN.setNumDocIdentidadMadre(null);
            this.fechaNacimientoMadre = null;
        }
        actualizarElementosMadre();
        sexoMadre = null;
        this.isBotonIntercambioApellidosEnabled();
        mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
    }

    /**
     * Metodo para cargar el tipo de documento del daclarante y buscarlo en ANI
     * <p>
     * Carlos D. Escobar
     * <p>
     * 27/08/2019
     *
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoDeclarante(ValueChangeEvent e) {
        registroRCN.setNumDocIdentidadDeclarante(null);
        registroRCN.setClaseDocIdentidadDeclarante((ClaseDoc) e.getNewValue());
        if (registroRCN.getClaseDocIdentidadDeclarante() != null) {
            if (Objects.equals(registroRCN.getClaseDocIdentidadDeclarante().getClaseDoc(), CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA)
                    || Objects.equals(registroRCN.getClaseDocIdentidadDeclarante().getClaseDoc(), CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD)) {
                tipoInputNumeroDocDeclarante = TIPO_CAMPO_NUMERICO;
                registroRCN.setNumDocIdentidadDeclarante(null);
                registroRCN.setParticulaDeclarante("");
                registroRCN.setPrimerApellidoDeclarante(null);
                registroRCN.setSegundoApellidoDeclarante(null);
                registroRCN.setPrimerNombreDeclarante(null);
                registroRCN.setSegundoNombreDeclarante(null);
                bloquearDatosDenuciante = false;
                bloquearNumeroDenuciante = false;
            } else {
                tipoInputNumeroDocDeclarante = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadDeclarante());
                registroRCN.setNumDocIdentidadDeclarante(null);
                registroRCN.setParticulaDeclarante("");
                registroRCN.setPrimerApellidoDeclarante(null);
                registroRCN.setSegundoApellidoDeclarante(null);
                registroRCN.setPrimerNombreDeclarante(null);
                registroRCN.setSegundoNombreDeclarante(null);
                bloquearDatosDenuciante = false;
                bloquearNumeroDenuciante = false;
            }
            cargarDatosAni("denunciante");
        }
        actualizarElementosDeclarante();
    }

    /**
     * Metodo que guarda el tipo de documento del padre cuando este es
     * seleccionado, y configura campos asociados
     * <p>
     * Carlos D: Escobar
     * <p>
     * 20/08/2019
     *
     * <p>Modificación</p> 
     * <p>HU-91 se agrega condicional para campos obligatorios de padre y madre
     * cuando el tipo de filiación sea legitimo o extramatrimonial reconocido
     * y cuando es extramatrimonial no reconocido se verifica el diligenciamiento
     * de un progenitor.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoPadre(ValueChangeEvent e) {
        registroRCN.setClaseDocIdentidadPadre((ClaseDoc) e.getNewValue());
        Pais paisNacimiento = this.expedirRCNServicio.buscarPais(24400);

        if(registroRCN.getClaseDocIdentidadPadre() != null){
            //Se verifica si el padre pertenecía a algúun testigo antes de limpiar el valor del documento de identificación
            this.actualizarDatosTestigos(this.registroRCN.getNumeroDocIdentidadPadre(),(ClaseDoc) e.getOldValue());
            
            if ((registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA) 
                    || registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
                tipoInputNumeroDocPadre = TIPO_CAMPO_NUMERICO;
                this.registroRCN.setPrimeraNacionalidadPadre(paisNacimiento);
                bloquearNumDocumentoPadre = false;
                bloquearNacionalidadPadre = true;
                bloquearNacionalidad2Padre = false;
                bloquearNombresPadre = true;
                requeridoDatosPadre = true;
            } else if (registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                //HU-91 Inicio
                if (PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO")
                        .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))
                        || PropertyGetter.getConfigProperty("FILIACION_LEGITIMO")
                                .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))) {
                    registroRCN.setClaseDocIdentidadPadre(null);
                    bloquearNumDocumentoPadre = true;
                    bloquearNacionalidadPadre = false;
                    bloquearNacionalidad2Padre = false;
                    bloquearNombresPadre = false;
                    requeridoDatosPadre = true;
                } else {
                    bloquearNumDocumentoPadre = true;
                    bloquearNacionalidadPadre = false;
                    bloquearNacionalidad2Padre = false;
                    bloquearNombresPadre = false;
                    requeridoDatosPadre = false;

                    //Limpieza del denunciante en caso de haber sido seleccionado
                    if (this.getUsarDatosPadres() != null && this.getUsarDatosPadres().equals(USAR_DATOS_PADRE)) {
                        Boolean isDenuncianteLimpiado = this.limpiarDenunciante();
                    }
                }
                //HU-91 Fin
            } else {
                bloquearNumDocumentoPadre = false;
                bloquearNacionalidadPadre = false;
                bloquearNacionalidadPadre = false;
                bloquearNombresPadre = false;
                requeridoDatosPadre = true;
            }

            tipoInputNumeroDocPadre = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadPadre());
            this.registroRCN.setPrimeraNacionalidadPadre(null);
            this.registroRCN.setSegundaNacionalidadPadre(null);
            this.registroRCN.setPrimerApellidoPadre("");
            this.registroRCN.setSegundoApellidoPadre("");
            this.registroRCN.setPrimerNombrePadre("");
            this.registroRCN.setSegundoNombrePadre("");
            this.registroRCN.setNumeroDocIdentidadPadre(null);
            this.fechaNacimientoPadre = null;
        }
        actualizarElementosPadre();
        sexoPadre = null;
        this.isBotonIntercambioApellidosEnabled();
        mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
    }

    /**
     * Metodo para cargar el dato de tipo de documento del testigo uno, ademas
     * de buscarlo en ANI
     * <p>
     * Carlos D. Escobar
     * <p>
     * 28/08/2019
     *
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoTestigo1(ValueChangeEvent e) {        
        cargarDatosAni("testigo1");
        bloquearDatosT1 = registroRCN.getClaseDocIdentidadTestigo1() != null && registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO);
        if (registroRCN.getClaseDocIdentidadTestigo1() != null && (registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA) || registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
            tipoInputNumeroDocTestigo1 = TIPO_CAMPO_NUMERICO;
        } else {
            tipoInputNumeroDocTestigo1 = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadTestigo1());
        }
        registroRCN.setNumDocIdentidadTestigo1(null);
        registroRCN.setClaseDocIdentidadTestigo1((ClaseDoc) e.getNewValue());
        registroRCN.setPrimerApellidoTestigo1("");
        registroRCN.setSegundoApellidoTestigo1("");
        registroRCN.setPrimerNombreTestigo1("");
        registroRCN.setSegundoNombreTestigo1("");
        registroRCN.setParticulaTestigo1(null);

    }

    /**
     * Metodo para cargar el dato de tipo de documento del testigo dos, ademas
     * de buscarlo en ANI
     * <p>
     * Carlos D. Escobar
     * <p>
     * 28/08/2019
     *
     * @param e Evento de cambio del combobox
     */
    public void cargarTipoDocumentoTestigo2(ValueChangeEvent e) {

        cargarDatosAni("testigo2");
        bloquearDatosT2 = registroRCN.getClaseDocIdentidadTestigo2() != null && registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO);
        if (registroRCN.getClaseDocIdentidadTestigo2() != null
                && (registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA)
                || registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD))) {
            tipoInputNumeroDocTestigo2 = TIPO_CAMPO_NUMERICO;
        } else {
            tipoInputNumeroDocTestigo2 = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadTestigo2());
        }
        registroRCN.setNumDocIdentidadTestigo2(null);
        registroRCN.setClaseDocIdentidadTestigo2((ClaseDoc) e.getNewValue());
        registroRCN.setPrimerApellidoTestigo2("");
        registroRCN.setSegundoApellidoTestigo2("");
        registroRCN.setPrimerNombreTestigo2("");
        registroRCN.setSegundoNombreTestigo2("");
        registroRCN.setParticulaTestigo2(null);
    }

    /**
     * Metodo que retorna los tipos de afilacion, si el objeto esta nulo, lo
     * consulta
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return listado de {@code TipoFiliacions}
     */
    public List<TipoFiliacion> getListadoTipoFilacion() {
        try {
            if (getManagedBeanRcnListas().getListadoTipoFiliacion() == null) {
                getManagedBeanRcnListas().setListadoTipoFilicion(expedirRCNServicio.consultarTipoFilacion());
            }
            listadoTipoFilacion = getManagedBeanRcnListas().getListadoTipoFiliacion();
            return listadoTipoFilacion;
        } catch (Exception ex) {
            Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, "Error de consulta", ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
            ex.printStackTrace();
            return null;
        }
    }

    /**
     * Metodo que retorna los grupos sanguineos, si el objeto esta nulo, lo
     * consulta
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return listado de {@code GrupoSang}
     */
    public List<GrupoSang> getListadoGrupoSanguineo() {
        if (listadoGrupoSanguineo == null) {
            consultarGrupoFactorSanguineo();
        }
        return listadoGrupoSanguineo;
    }

    /**
     * Metodo que retorna los factores sanguineos, si el objeto esta nulo, lo
     * consulta
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @return listado de {@code factorRh}
     */
    public List<GrupoSang> getListadoFactorSanguineo() {
        if (listadoFactorSanguineo == null) {
            consultarGrupoFactorSanguineo();
        }
        return listadoFactorSanguineo;
    }

    /**
     * Obtiene el listado de particulas
     * @return listado de {@code Particula}
     */
    public List<Particula> getListadoParticulas() {
        try {
            if(getManagedBeanRcnListas().getListadoParticulas() == null){
                getManagedBeanRcnListas().setListadosParticulas(expedirRCNServicio.consultarParticulas());
            }

            return getManagedBeanRcnListas().getListadoParticulas();
            
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
            ex.printStackTrace();
            return null;
        }
    }

    /**
     * Obtiene el listado de sexos
     * @return Listado de {@code Sexo}
     */
    public List<Sexo> getListadoGeneros() {
        try {
            if(getManagedBeanRcnListas().getListadoGenero() == null){
                getManagedBeanRcnListas().setListadoGenero(expedirRCNServicio.consultarGenero());
            }
            return getManagedBeanRcnListas().getListadoGenero();
            
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
            return null;
        }
    }

    /**
     * Metodo que retorna la fecha actual en el formato estandar para SRCW
     * <p>
     * Carlos D. Escobar
     * <p>
     * 09/08/2019
     * 
     * @return {@code String} con la fecha
     */
    public String getFechaFormateada() {
        if(!this.getMostrarConfirmacionImprimirBorradorEdicion()){
           String fechaString = null;
           String fechaAntigua = getRegistroRCN().getFechaInscripcion().toString(); 
            if (fechaAntigua != null) {
                if (fechaAntigua.length() == 10) {
                    String dia = fechaAntigua.substring(8, 10);
                    String mes = fechaAntigua.substring(5, 7);
                    String año = fechaAntigua.substring(0, 4);
                    fechaString = dia + "/" + mes + "/" + año;
                }
            } else {
                fechaString = null;
            }
            RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:panelOficinaExpedir"));
            return fechaString;
        }else{
        formatterOficina = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return formatterOficina.format(LocalDateTime.now());
        }
    } 

    /**
     * Postconstruccion del Managebean para inicializar las variables.
     * 
     * <ul>
     * <li>Consultar los paises</li>
     * <li>Consultar datos de oficina</li>
     * <li>Consultar tipos de documento</li>
     * <li>Establecer el lugar de nacimiento del inscrito</li>
     * <li>Carga datos juridicos</li>
     * <li>Carga documentos antecedentes</li>
     * </ul>
     *
     * <p>
     * Modificacion</p>
     * <p>
     * Se agrega la captura del nombre del funcionario que autoriza y del
     * funcionario ante el que se realiza el reconocimiento por medio del metodo
     * {
     *
     * @see
     * co.gov.rnec.srcw.business.nacimiento.CtrlExpedirRCN#obtenerNombreFuncionarioAutoriza(co.gov.rnec.srcw.model.Oficina)}</p>
     * <p>
     * Jose Polo - 29-10-2019</p>
     */
    @PostConstruct
    public void init() {

        if (!this.beanIniciado) {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            usuarioSes = (SgrUsuario) sessionMap.get("usuario");
            iniciarVariables(usuarioSes);
            consultarTiposDocumento(usuarioSes);

            consultarListadoPaises();
            cargarOficina();
            String nombreFuncionarioAutoriza = expedirRCNServicio.obtenerNombreFuncionarioAutoriza(oficinaUsuario);
            registroRCN.setNombreFuncionarioAutoriza(nombreFuncionarioAutoriza);
            registroRCN.setFuncionarioReconocimiento(null);
            cargarUbicacionNacimiento();
            consultarJuridico();
            if (this.tiposDocumentosInscrito.size() == 1) {
                registroRCN.setClaseDocIdentidadInscrito(tiposDocumentosInscrito.get(0).getTipoDoc());
                consultarDocAntecedentes("clinicas");
                registroRCN.setTipoDocAntecedente(listadoTipoDocAntecentes.get(0));
                setBloquearDocumentopresentado(true);
                setBloquearInformacionInscrito(false);
                bloquearDetallesNacimiento(false);
                setBloquearNumeroInscrito(true);
                setBloquearClaseDocAnteseden(true);
                setMostrarNumeroNacidoVivo(true);
                ValueChangeEvent ev = new ValueChangeEvent(new UISelectItems(), registroRCN.getTipoDocAntecedente(), registroRCN.getTipoDocAntecedente());
                mostrarNotas(ev);
            } else {
                consultarDocAntecedentes("");
                setBloquearDocumentopresentado(false);
                setMostrarNumeroNacidoVivo(false);
            }
            listadoNotas = new ArrayList<>();
            this.beanIniciado = true;
            //HU-86 Comienzo
            this.setMostrarConfirmacionImprimirBorradorEdicion(true);
            this.setMostrarConfirmacionImprimirBorrador(false);
            //HU-86 Fin
        }
    }

    /**
     * Inicialización de variables del managedBean.
     * 
     * <ul>
     * <li>Construir el objeto para comunicacion con el servicio</li>
     * <li>Instanciar el objeto RCN</li>
     * <li>Inicializar valores por defecto del objeto RCN</>
     * <li>Instanciar el objeto de grupo sanguineo</li>
     * <li>Bloquear datos del inscrito</li>
     * <li>Bloquear datos del denunciante</li>
     * <li>Bloquear nacionalidad padres</li>
     * <li>Configuración de variables asociadas al libro de varios</li>
     * <li>Listado de elementos UIInput del ManagedBean</li>
     * </ul>
     *
     * <p>Modificación </p>
     * <p>HU-91 se retiran elmentos de UIInput del ManageBean para actualizar los campos
     * en metodos separados que solo actualicen los datos de la pestaña actual.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    private void iniciarVariables(SgrUsuario usuarioAutenticado) {

        registroRCN = null;
        this.setTipoRegistroImpresion("Registro Civil de Nacimiento");
        setContinuarGrabar((Boolean) false);
        expedirRCNServicio = new CtrlExpedirRCN();
        expedirRCNServicio.setLocale(new Locale(CtrlExpedirRCN.IDIOMA_BASE));
        expedirRCNServicio.setManagedBeanRcnListas(managedBeanRcnListas);
        this.textoBotonSiguiente = "S - Siguiente";
        this.impresionExitosa = "";
        registroRCN = new Rcn();
        GrupoSang grp = new GrupoSang(null, null);
        registroRCN.setGrupoSang(grp);
        sangreInscrito = new GrupoSang(new GrupoSangPK());
        denuncianteJuridico = false;
        denuncianteNatural = false;
        bloquearInformacionInscrito = true;
        bloquearNumeroInscrito = true;
        bloquearNacionalidadMadre = true;
        bloquearNacionalidad2Madre = true;
        bloquearNumDocumentoMadre = true;
        bloquearNombresMadre = true;
        bloquearNacionalidadPadre = true;
        bloquearNacionalidad2Padre = true;
        bloquearNumDocumentoPadre = true;
        bloquearNombresPadre = true;
        bloquearDatosT1 = true;
        bloquearDatosT2 = true;
        this.siguienteDesdeModal = false;
        this.mostrarConfirmacionImprimirBorrador = false;
        expresionRegularSinNumeros = CtrlExpedirRCN.EXPRESION_REGULAR_SIN_NUMEROS;
        tipoInputNumeroDocPadre = TIPO_CAMPO_NUMERICO;
        tipoInputNumeroDocMadre = TIPO_CAMPO_NUMERICO;
        tipoInputNumeroDocDeclarante = TIPO_CAMPO_NUMERICO;
        tipoInputNumeroDocTestigo1 = TIPO_CAMPO_NUMERICO;
        tipoInputNumeroDocTestigo2 = TIPO_CAMPO_NUMERICO;
        this.setTeclaAccesoBotonSiguiente("S");

        bloquearFuncionarioReconocimiento = false;
        registroRCN.setNumeroDocIdentidadInscrito("");
        registroRCN.setNumDocIdentidadMadre("");
        registroRCN.setNumeroDocIdentidadPadre("");
        registroRCN.setNumDocIdentidadDeclarante("");
        registroRCN.setClaseDocIdentidadDeclarante(null);

        registroRCN.setPrimerApellidoDeclarante("");
        registroRCN.setPrimerNombreDeclarante("");
        registroRCN.setSegundoNombreDeclarante("");
        registroRCN.setSegundoApellidoDeclarante("");

        registroRCN.setParticulaTestigo1("0");
        registroRCN.setParticulaTestigo2("0");
        registroRCN.setUsuario(usuarioAutenticado.getLogin());
        registroRCN.setIpUsuario(super.getIpClient());

        this.setSegundoApellInscritroRequerido(false);
        this.setSegundoApellMadreRequerido(false);
        this.setSegundoApellDeclaranteRequerido(false);
        this.setSegundoApellTestigoDosRequerido(false);
        this.setSegundoApellTestigoUnoRequerido(false);

        bloqueoReconocimientoPaterno = false;

        parametroMostrarBotonIntercambioApeliidosInhabilitado = expedirRCNServicio.mostrarBotonIntercambiarApellidos();
        mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
        this.tipoInputNumeroDocInscrito = TIPO_CAMPO_NUMERICO;
        numeroActual = 1;
        numeroPestanias = 7;
        requeridoFactorRh = true;
        this.segundoApellInscritroRequerido = false;
        this.requeridoDatosMadre = true;
        this.requeridoNumDocInscrito = true;
        this.requeridoDatosPadre = true;

        //Configuración de variables asociadas al libro de varios
        this.libroVariosService = new LibroVariosService();
        this.libroVariosDTO = new LibroVariosDTO();
        this.libroVariosDTO.setListadoActos(this.libroVariosService.consultarActos());
        this.libroVariosDTO.setTienePerfilRcx(this.libroVariosService.validarPermisoUsuario(usuarioAutenticado));
        this.libroVariosDTO.setProcesoFinalizado(false);
        this.libroVariosDTO.setTipoRegistro(CtrlExpedirRCN.TIPO_RCN);
        this.activaLibroVarios = false;
        this.setBotonSiguienteAjax(false);
        this.setPosponerLibroVarios(false);
        this.mostrarUsoDatosPadres = false;
        impresionExitosa = null;
        setBloquearTipoDocDenuciante(false);
        
        this.CLIENTE_ID_FORMULARIO = "formularioRCN";
        //HU-91 Inicio
        this.elementosDocumentoAntecedente = Arrays.asList(
                "docAnt_tipoDocumento",
                "docPres_numeroCertificadoVivo",
                "primTest_claseDocIdent",
                "primerTest_docIdentidad",
                "primerTest_primerApellido",
                "primerTest_primerNombre",
                "segundoTest_claseDocIdent",
                "segundoTest_docIdentidad",
                "segundoTest_primerApellido",
                "segundoTest_segundoApellido",
                "segundoTest_primerNombre",
                "segundoTest_segundoNombre");
        //HU-91 Fin
    }
    
    /** 
     * Método que actualiza los campos de información de pestaña oficina de registro.
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosOficina() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:inputFuncionarioAutoriza"));
    }
    
    /** 
     * Método que actualiza los campos de información de pestaña datos de nacimiento 
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosNacimiento() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:datosNac_tipoDocumento",
                "formularioRCN:datosNac_numeroDocumento",
                "formularioRCN:datosNac_primerApellido",
                "formularioRCN:datosNac_segundoApellido",
                "formularioRCN:datosNac_primerNombre",
                "formularioRCN:datosNac_segundoNombre",
                "formularioRCN:datosNac_Sexo",
                "formularioRCN:datosNac_paisNacimiento",
                "formularioRCN:datosNac_deptoNacimiento",
                "formularioRCN:datosNac_municipioNacimiento",
                "formularioRCN:datosNac_corregimientoNacimiento",
                "formularioRCN:datosNac_fechaNacimiento",
                "formularioRCN:datosNac_horaNacimiento",
                "formularioRCN:datosNac_grupoSanguineo",
                "formularioRCN:datosNac_factorRh",
                "formularioRCN:datosNac_tipoFiliacion",
                "formularioRCN:datosNac_primeraNacionalidad",
                "formularioRCN:datosNac_segundaNacionalidad",
                "formularioRCN:datosPadre_tipoDocumento",
                "formularioRCN:datosPadre_numeroDocumento",
                "formularioRCN:datosPadre_primerApellido",
                "formularioRCN:datosPadre_segundoApellido",
                "formularioRCN:datosPadre_primerNombre",
                "formularioRCN:datosPadre_segundoNombre",
                "formularioRCN:datosPadre_primeraNacionalidad",
                "formularioRCN:datosPadre_segundaNacionalidad",
                "formularioRCN:datosMadre_tipoDocumento",
                "formularioRCN:datosMadre_numeroDocumento",
                "formularioRCN:datosMadre_primerApellido",
                "formularioRCN:datosMadre_particula",
                "formularioRCN:datosMadre_segundoApellido",
                "formularioRCN:datosMadre_primerNombre",
                "formularioRCN:datosMadre_segundoNombre",
                "formularioRCN:datosMadre_primeraNacionalidad",
                "formularioRCN:datosMadre_segundaNacionalidad",
                "formularioRCN:datosNac_reconocimientoPaterno",
                "formularioRCN:funcionarioAntqQuien"));
    }
    
    /** 
     * Método que actualiza los campos de información de la madre 
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosMadre(){
        RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCN:datosMadre_tipoDocumento",
                    "formularioRCN:datosMadre_numeroDocumento",
                    "formularioRCN:datosMadre_primerApellido",
                    "formularioRCN:datosMadre_segundoApellido",
                    "formularioRCN:datosMadre_particula",
                    "formularioRCN:datosMadre_primerNombre",
                    "formularioRCN:datosMadre_segundoNombre",
                    "formularioRCN:datosMadre_primeraNacionalidad",
                    "formularioRCN:datosMadre_segundaNacionalidad"));
    }
    
    /** 
     * Método que actualiza los campos de información del padre 
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosPadre(){
        RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCN:datosPadre_tipoDocumento",
                    "formularioRCN:datosPadre_numeroDocumento",
                    "formularioRCN:datosPadre_primerApellido",
                    "formularioRCN:datosPadre_segundoApellido",
                    "formularioRCN:datosPadre_primerNombre",
                    "formularioRCN:datosPadre_segundoNombre",
                    "formularioRCN:datosPadre_primeraNacionalidad",
                    "formularioRCN:datosPadre_segundaNacionalidad"));
    }
    
    /** 
     * Método que actualiza los campos de la pestaña declarante
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosDeclarante() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:denunc_tipoDenunciante",
                "formularioRCN:datosDe",
                "formularioRCN:denuncNat_claseDocIdent",
                "formularioRCN:denuncNat_primerApellido",
                "formularioRCN:denuncNat_primerNombre",
                "formularioRCN:denuncNat_segundoNombre",
                "formularioRCN:denuncNat_claseDocIdent",
                "formularioRCN:denuncNat_docIdentidad",
                "formularioRCN:denuncNat_particula",
                "formularioRCN:denuncNat_segundoApellido",
                "formularioRCN:denuncJur_tipoDeclarante",
                "formularioRCN:denuncJur_despDeclarante",
                "formularioRCN:docAnt_tipoDocumento",
                "formularioRCN:primTest_claseDocIdent",
                "formularioRCN:segundoTest_claseDocIdent",
                "formularioRCN:docPres_descripcionDoc",
                "formularioRCN:primerTest_docIdentidad",
                "formularioRCN:primerTest_primerApellido",
                "formularioRCN:datosT1_particula",
                "formularioRCN:primerTest_segundoApellido",
                "formularioRCN:primerTest_primerNombre",
                "formularioRCN:primerTest_segundoNombre",
                "formularioRCN:segundoTest_docIdentidad",
                "formularioRCN:segundoTest_primerApellido",
                "formularioRCN:segundoTest_particula",
                "formularioRCN:segundoTest_segundoApellido",
                "formularioRCN:segundoTest_primerNombre",
                "formularioRCN:segundoTest_segundoNombre"));
    }
    
    /** 
     * Método que actualiza los campos de la pestaña documento antecedente
     * <p>Creado por la HU-91</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    protected void actualizarElementosDocumentoAntecedente() {
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:docAnt_tipoDocumento",
                "formularioRCN:docPres_numeroCertificadoVivo",
                "formularioRCN:primTest_claseDocIdent",
                "formularioRCN:primerTest_docIdentidad",
                "formularioRCN:primerTest_primerApellido",
                "formularioRCN:primerTest_primerNombre",
                "formularioRCN:segundoTest_claseDocIdent",
                "formularioRCN:segundoTest_docIdentidad",
                "formularioRCN:segundoTest_primerApellido",
                "formularioRCN:segundoTest_segundoApellido",
                "formularioRCN:segundoTest_primerNombre",
                "formularioRCN:segundoTest_segundoNombre"));
    }

    /**
     * Metodo que maneja el flujo del wizard
     * <p>
     * Carlos D. Escobar
     * <p>
     * 03/09/2019
     *
     * <p>
     * Modificacion</p>
     * <ul>
     * <li>Se añade la validacion de la fecha de nacimiento del inscrito a
     * traves del metodo {@link #validarEdadPadres()}</li>
     * <li>Se añade una validación del parametro que indica si se muestra el
     * boton de intercambiar apellidos para que solo se valide el orden de los
     * apellidos si este parametro esta en 0 (inhabilitado).</li>
     * </ul>
     * <p>
     * Jose Polo - 30/10/2019</p>
     * 
     * <p>Modificación</p>
     * <p>HU-91 Se agrega condicional para campos obligatorios de padre y madre
     * cuando el tipo de filiación sea legitimo o extramatrimonial reconocido
     * y cuando es extramatrimonial no reconocido se verifica el diligenciamiento
     * de un progenitor.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param event Evento flow del wizzard
     * @return id de la pestaña a navegar
     */
    public String handleFlow(final FlowEvent event) {

        String pestaniaActual = event.getOldStep();
        String pestaniaProxima = event.getNewStep();

        //Al navegar entre pestañas actualiza al botón siguiente sin ajax que será usado para navegación
        this.setBotonSiguienteAjax(false);
        if (pestaniaProxima.equals("libroVarios")) {
            this.configurarDatosLibroVarios(
                    this.registroRCN,
                    this.libroVariosDTO);

            //Actualiza la vista para eliminar de esta los dialogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCN:dlgConfirmacionBorrador"));

        } else if (pestaniaProxima.equals("oficinaRegistro")) {
            numeroActual = 1;
        } else if (pestaniaProxima.equals("datosNacimiento")) {
            numeroActual = 2;
            //HU-91 Inicio
            if (registroRCN.getClaseDocIdentidadMadre() != null
                    && !Utilidades.isEmptyOrNullable(registroRCN.getClaseDocIdentidadMadre().getClaseDoc())) {
                bloquearNacionalidadMadre = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadMadre());
                if(registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)){
                    bloquearNumDocumentoMadre = true;
                    bloquearNacionalidadMadre = false;
                }
                RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:datosMadre_primeraNacionalidad",
                        "formularioRCN:datosMadre_numeroDocumento"));
            }
            if(registroRCN.getClaseDocIdentidadPadre()!= null 
                    && !Utilidades.isEmptyOrNullable(registroRCN.getClaseDocIdentidadPadre().getClaseDoc())){
                bloquearNacionalidadPadre = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadPadre());
                if(registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)){
                    bloquearNumDocumentoPadre = true;
                    bloquearNacionalidadPadre = false;
                }
                RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:datosPadre_primeraNacionalidad",
                        "formularioRCN:datosPadre_numeroDocumento"));
            }
            //HU-91 Fin
        } else if (pestaniaProxima.equals("denunciante")) {
            numeroActual = 3;
            if(pestaniaActual.equals(PESTANIA_DATOS_NACIMIENTO_ID)){
                this.actualizarDatosDenunciante();
                if(this.registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)){
                    RequestContext.getCurrentInstance().update("formularioRCN:idMensageExisteRcn");
                    if(!this.siguienteDesdeModal){
                        this.cargarDatosAni("inscrito");
                    }else{
                        this.siguienteDesdeModal = false;
                    }
                }
            }
        } else if (pestaniaProxima.equals("documentoPresentado")) {
            if ("denunciante".equals(pestaniaActual)) {
                if (!validarTipoYDocumentoInscrito("denunciante")) {
                    pestaniaProxima = event.getOldStep();
                    this.numeroActual = 3;
                }else{
                    this.numeroActual = 4;
                }
            }else{
                numeroActual = 4;
                this.setBotonSiguienteAjax(registroRCN.getTipoDocAntecedente() != null);
            }
            this.setBotonSiguienteAjax(registroRCN.getTipoDocAntecedente() != null);

        } else if (pestaniaProxima.equals("notas")) {
            numeroActual = 5;
            try {
                this.validacionSobreTipoFiliacion(registroRCN);
            } catch (Exception ex) {
                Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else if (pestaniaProxima.equals("borrador")) {
            this.mostrarBorrador(true);
        }

        //Lógica en pestaña próxima
        switch (pestaniaActual) {
            case "oficinaRegistro":
                registroRCN.setFechaInscripcion(new Date());
                if (registroRCN == null || registroRCN.getNombreFuncionarioAutoriza() == null || registroRCN.getNombreFuncionarioAutoriza().equals("")) {
                    pestaniaProxima = event.getOldStep();
                }
                break;
            case "datosNacimiento":
                if (!existeRcn){
                    if (registroRCN.getParticulaInscrito() == null || registroRCN.getParticulaInscrito().equals("")) {
                        registroRCN.setParticulaInscrito("0");
                    }

                    if (registroRCN.getParticulaMadre() == null || registroRCN.getParticulaMadre().equals("")) {
                        registroRCN.setParticulaMadre("0");
                    }

                    if ("datosNacimiento".equals(pestaniaActual) && !"oficinaRegistro".equals(pestaniaProxima)) {
                        if(this.expedirRCNServicio.validarDobleInscripcionNAFRcn(registroRCN)) {
                            //muestra la alerta    
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            contexto.execute("borrarGrupoRequerido({grupoLabel: 'inscrito'});");
                            expedirRCNServicio.setMsgResultado(null);
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 2;              //DEXTER        
                        }else{
                            vaidarBloqueoDenuciante();
                            if (validarTipoYDocumentoInscrito("padres")) {
                                if (!validarEdadPadres()) {
                                    super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                            "fecha.nacimiento.inscrito.menor.padres",
                                            FacesMessage.SEVERITY_ERROR, "");
                                    contexto = RequestContext.getCurrentInstance();
                                    contexto.execute("goToTop();");
                                    pestaniaProxima = event.getOldStep();
                                    numeroActual = 2;
                                    expedirRCNServicio.setMsgResultado(null);
                                }else{
                                    validarApellidos();
                                }
                            } else {
                                pestaniaProxima = event.getOldStep();
                                numeroActual = 2;
                            }
                        }
                    }
                } else {
                    pestaniaProxima = event.getOldStep();
                    numeroActual = 2;
                }
                //HU-91 Inicio
                if ("denunciante".equals(pestaniaProxima)) {
                    if (PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO")
                            .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))) {
                        if ((registroRCN.getPrimerNombreMadre().isEmpty()
                                || registroRCN.getPrimerNombreMadre() == null)
                                && (registroRCN.getPrimerApellidoMadre().isEmpty()
                                || registroRCN.getPrimerApellidoMadre() == null)
                                && registroRCN.getPrimeraNacionalidadMadre() == null) {
                            if ((registroRCN.getPrimerNombrePadre().isEmpty()
                                    || registroRCN.getPrimerNombrePadre() == null)
                                    && (registroRCN.getPrimerApellidoPadre().isEmpty()
                                    || registroRCN.getPrimerApellidoPadre() == null)
                                    && registroRCN.getPrimeraNacionalidadPadre() == null) {
                                pestaniaProxima = event.getOldStep();
                                numeroActual = 2;
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("goToTop();");
                            }
                        }
                        if ((registroRCN.getPrimerNombreMadre().isEmpty()
                                || registroRCN.getPrimerApellidoMadre().isEmpty()
                                || registroRCN.getPrimeraNacionalidadMadre() == null)
                                && (registroRCN.getPrimerNombrePadre().isEmpty()
                                || registroRCN.getPrimerApellidoPadre().isEmpty()
                                || registroRCN.getPrimeraNacionalidadPadre() == null)) {
                            pestaniaProxima = event.getOldStep();
                            numeroActual = 2;
                            super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                    "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("goToTop();");
                        }
                        if ((registroRCN.getNumDocIdentidadMadre() != null
                                    || !registroRCN.getPrimerNombreMadre().isEmpty()
                                    || !registroRCN.getPrimerApellidoMadre().isEmpty()
                                    || !registroRCN.getSegundoNombreMadre().isEmpty()
                                    || !registroRCN.getSegundoApellidoMadre().isEmpty()
                                    || registroRCN.getPrimeraNacionalidadMadre() != null
                                    || registroRCN.getSegundaNacionalidadMadre() != null)
                                    && (registroRCN.getNumeroDocIdentidadPadre() != null
                                    || !registroRCN.getPrimerNombrePadre().isEmpty()
                                    || !registroRCN.getSegundoNombrePadre().isEmpty()
                                    || !registroRCN.getPrimerApellidoPadre().isEmpty()
                                    || !registroRCN.getSegundoApellidoPadre().isEmpty()
                                    || registroRCN.getPrimeraNacionalidadPadre() != null
                                    || registroRCN.getSegundaNacionalidadPadre() != null)) {
                                pestaniaProxima = event.getOldStep();
                                registroRCN.setClaseDocIdentidadMadre(null);
                                registroRCN.setClaseDocIdentidadPadre(null);
                                registroRCN.setNumDocIdentidadMadre(null);
                                registroRCN.setNumeroDocIdentidadPadre(null);
                                limpiarDatosMadre();
                                limpiarDatosPadre();
                                actualizarElementosMadre();
                                actualizarElementosPadre();
                                numeroActual = 2;
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
                                contexto = RequestContext.getCurrentInstance();
                                contexto.execute("goToTop();");
                            }
                    }else if(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO")
                            .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))){
                        bloquearNumDocumentoPadre = false;
                        bloquearNacionalidadPadre = false;
                        bloquearNacionalidad2Padre = false;
                        bloquearNombresPadre = false;
                        requeridoDatosPadre = true;
                        bloquearNumDocumentoMadre = false;
                        bloquearNacionalidadMadre = false;
                        bloquearNacionalidad2Madre = false;
                        bloquearNombresMadre = false;
                        requeridoDatosMadre = true;
                        actualizarElementosMadre();
                        actualizarElementosPadre();
                    }
                }
                // HU-91 Fin
                break;
            case "denunciante":
                if (registroRCN.getParticulaDeclarante() == null || registroRCN.getParticulaDeclarante().equals("")) {
                    registroRCN.setParticulaDeclarante("0");
                }
                break;
            case "documentoPresentado":
                if (registroRCN.getParticulaTestigo1() == null || registroRCN.getParticulaTestigo1().equals("")) {
                    registroRCN.setParticulaTestigo1("0");
                }

                if (registroRCN.getParticulaTestigo2() == null || registroRCN.getParticulaTestigo2().equals("")) {
                    registroRCN.setParticulaTestigo2("0");
                }
                if ("notas".equals(pestaniaProxima)) {
                    if (!validarTestigos()) {
                        pestaniaProxima = event.getOldStep();
                        this.setBotonSiguienteAjax(true);
                    } else {
                        if (!validarTipoYDocumentoInscrito("testigos") || this.limpiarTipoDocAntecedente(registroRCN.getTipoDocAntecedente())) {
                            pestaniaProxima = event.getOldStep();
                            this.setBotonSiguienteAjax(true);
                        }
                    }
                }
                break;
            case "notas":

                if (listadoNotasDTO!=null && !listadoNotasDTO.isEmpty()) {
                    for (NotasRCNDTO notasRCNDTO : listadoNotasDTO) {
                        if (notasRCNDTO.isSeleccionado()) {
                            getListadoNotas().add(notasRCNDTO.getNota());
                        }
                    }
                    if ('J' == registroRCN.getTipoDeclarante().charValue() && !desJuridico.equals("")) {
                        NotasRCNDTO n = new NotasRCNDTO();
                        Notas note = new Notas();
                        note.setDescripcionNota(desJuridico);

                        note.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                        note.setDescripcionUsuario(registroRCN.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + desJuridico);
                        note.setTieneFirma(true);
                        n.setNota(note);
                        getListadoNotas().add(note);
                    }
                    
                    if (this.textoValido(this.descDocAntecedente)) {
                        Notas n = new Notas();
                        n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                        n.setDescripcionUsuario(this.registroRCN.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descDocAntecedente);
                        n.setTieneFirma(true);
                        getListadoNotas().add(n);
                    }
                    
                    registroRCN.setNotas(NotaParser.notaToString(getListadoNotas()));
                    registroRCN.setNotasIRG(NotaParser.notaToStringIRG(getListadoNotas()));
                    listadoNotas.clear();
                }
                if ("documentoPresentado".equals(pestaniaProxima)) {
                    numeroActual = 4;
                    textoBotonSiguiente = "S - Siguiente";
                }
                if ("borrador".equals(pestaniaProxima)) {
                    numeroActual = 6;
                    textoBotonSiguiente = CONTINUAR_GRAB_GUARDAR_TEXTO;
                    this.setTeclaAccesoBotonSiguiente("G");
                    this.mostrarBorrador(true);
                }
                break;
            case "borrador":
                if (getContinuarGrabar()) {
                    this.grabar();
                    pestaniaProxima = event.getNewStep();
                } else {
                    setContinuarGrabar(false);
                    if ("imprimirBorrador".equals(pestaniaProxima)) {
                        pestaniaProxima = event.getOldStep();
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("mostrarModal3();");
                    }

                }
                textoBotonSiguiente = "S - Siguiente";
                this.setTeclaAccesoBotonSiguiente("S");
                if ("notas".equals(pestaniaProxima)) {
                    numeroActual = 5;
                }
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = mensajes.getString("alert.salida2");
                    numeroActual = 7;
                } else {
                    if ("libroVarios".equals(pestaniaProxima)) {
                        numeroActual = 7;
                    }
                }
                break;
            case "libroVarios":
                
                if ("imprimirBorrador".equals(pestaniaProxima)) {
                    cancelarMensaje = mensajes.getString("alert.salida2");
                    numeroActual = 8;
                    actualizarRegistro(consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                    confirmacionImpresion();
                }
                break;
            case "imprimirBorrador":
                if (this.impresionExitosa == null) {
                    pestaniaProxima = "imprimirBorrador";
                }
                break;
        }

        if ("oficinaRegistro".equals(pestaniaProxima)) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        pestania = pestaniaProxima;

        //Modifica el número de pestañas en función de si se activa o no el libro de varios
        this.numeroPestanias = this.activaLibroVarios ? 8 : 7;
        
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
            actualizarElementosOficina();
        } else if (pestaniaProxima.equals("datosNacimiento")) {
            actualizarElementosNacimiento();
        } else if (pestaniaProxima.equals("denunciante")) {
            actualizarElementosDeclarante();
        } else if (pestaniaProxima.equals("documentoPresentado")) {
            actualizarElementosDocumentoAntecedente();
        }
        //HU-91 Fin
        RequestContext.getCurrentInstance().execute("componentUtils.controlTabkey()");        
        return pestaniaProxima;
    }

    /**
     * Clase que retorna un objeto función que construye los ID de los componentes de la aplicación para ser luego usados como
     * selectores de instancias UIInput
     * @return función constructora
     * @since 2020-02-27, Cesar David Cañas Gamboa
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     *
     */
    protected UnaryOperator<String> configuradorIdComponentes(){
        return new UnaryOperator<String>() {
            @Override
            public String apply(String str) {
                return ManageBeanRCN.this.CLIENTE_ID_FORMULARIO + ":" + str;
            }
        };
    }
    

    /**
     * Metodo para mostrar los datos del denunciante juridico o natural, segun
     * lo seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 27/08/2019
     *
     * <p>Modificación</p>
     * <p>HU-91 Se modifica el llamado de actualización de los campos de declarante</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param e evento de seleccion del combobox
     */
    public void mostrarNaturalJuridico(ValueChangeEvent e) {
        
        if(this.ejecutarMostrarNaturalJuridico(e)){
            //HU-91 Inicio
            actualizarElementosDeclarante();
            //HU-91 Fin
            if (e.getNewValue() == null) {
                this.denuncianteJuridico = false;
                this.denuncianteNatural = false;
                this.mostrarUsoDatosPadres = false;
                this.limpiarDatosDeclarante();
                desJuridico = "";
                this.bloquearTestigos = true;
            } else if (e.getNewValue().toString().equals("N")) {
                denuncianteJuridico = false;
                denuncianteNatural = true;
                mostrarUsoDatosPadres = true;
                bloquearTipoDocDenuciante = false;
                
                if(this.registroRCN.getTipoDocAntecedente() == null){
                    this.bloquearTestigos = true;
                }

                this.limpiarDatosDeclarante();
                usarDatosPadres = "O";
                desJuridico = "";
                registroRCN.setNotasIRG(pestania);
                
            } else {
                
                this.denuncianteJuridico = true;
                this.denuncianteNatural = false;
                this.mostrarUsoDatosPadres = false;
                this.bloquearTestigos = true;
                this.limpiarDatosDeclarante();
                
                this.limpiarTipoDocAntecedente(this.registroRCN.getTipoDocAntecedente());
                
                this.limpiarTestigo1(new Predicate<Rcn>() {
                    @Override
                    public boolean test(Rcn rcn) {
                        rcn.setClaseDocIdentidadTestigo1(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo1));
                        bloquearDatosT1 = registroRCN.getClaseDocIdentidadTestigo1() != null && registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO);
                        rcn.setNumDocIdentidadTestigo1(null);
                        return true;
                    }
                });
                this.limpiarTestigo2(new Predicate<Rcn>() {
                    @Override
                    public boolean test(Rcn rcn) {
                        registroRCN.setClaseDocIdentidadTestigo2(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo2));
                        bloquearDatosT2 = registroRCN.getClaseDocIdentidadTestigo2() != null && registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO);
                        rcn.setNumDocIdentidadTestigo2(null);
                        return true;
                    }
                });
                consultarDocAntecedentes("");
            }
        }
    }

    /**
     * Metodo que obtiene el objeto oficina de la sesion y consulta su oficina
     * que autoriza
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     */
    private void cargarOficina() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();

            oficinaUsuario = (Oficina) sessionMap.get("oficina");
            Mpio municipio = (Mpio) sessionMap.get("mpioOficina");
            Oficina oficinaAutoriza;
            if (oficinaUsuario.getCodOficinaAutoriza() == null) {
                oficinaAutoriza = expedirRCNServicio.consultarOficina(oficinaUsuario.getCodOficina());
            } else {
                oficinaAutoriza = expedirRCNServicio.consultarOficina(oficinaUsuario.getCodOficinaAutoriza());
            }
            OficinaCompletoDTO oficina = new OficinaCompletoDTO(oficinaUsuario, oficinaAutoriza);
            oficina.setCodMunicipio(municipio.getCodMpio());
            oficina.setDescMunicipio(municipio.getDescripcion());
            setDatosOficina(oficina);
            
            oficinaUsuario.setMpioDescripcion(oficina.getDescMunicipio());
            registroRCN.setCodOficina(oficinaUsuario);
            registroRCN.setCodOficinaAutoriza(oficinaAutoriza);

        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que carga la informacion de lugar de nacimiento dependiendo de la
     * ubicacion de la oficina
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     */
    public void cargarUbicacionNacimiento() {
        try {
            Pais paisNacimiento = this.expedirRCNServicio.buscarPais(this.getDatosOficina().getCodPais());
            if (paisNacimiento != null) {
                this.registroRCN.setPaisNacimientoInscrito(paisNacimiento);
                this.registroRCN.setPrimeraNacionalidadInscrito(paisNacimiento);
                Depto deptoNacimiento = this.expedirRCNServicio.consultarDeptoPorCodigo(this.getDatosOficina().getCodDepto());
                if (deptoNacimiento != null) {
                    this.consultarDptos(paisNacimiento);
                    this.registroRCN.setDeptoNacimientoInscrito(deptoNacimiento);
                    Mpio municipioNacimiento = this.expedirRCNServicio.consultarMunicipiosPorCodigo(this.getDatosOficina().getCodMunicipio());
                    if (municipioNacimiento != null) {
                        this.consultarMunicipio(paisNacimiento, deptoNacimiento);
                        this.registroRCN.setMpioNacimientoInscrito(municipioNacimiento);
                        this.consultarCorregimiento(deptoNacimiento, municipioNacimiento);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
        }
    }

    /**
     * Metodo que consulta el listado de paises
     * <p>
     * Carlos D. Escobar
     * <p>
     * 22/08/2019
     */
    public void consultarListadoPaises() {
        try {
            this.listadoDepartamentos = null;
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if(getManagedBeanRcnListas().getListadoPaises() == null){
                getManagedBeanRcnListas().setListadoPaises(expedirRCNServicio.consultarPaises());
            }
            this.listadoPais = getManagedBeanRcnListas().getListadoPaises();
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que consulta los departamentos segun el pais seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 09/08/2019
     *
     * @param e Evento del combobox
     */
    public void consultarDptos(ValueChangeEvent e) {
        try {
            this.listadoDepartamentos = null;
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (e.getNewValue() != null) {
                registroRCN.setDeptoNacimientoInscrito(null);
                this.listadoDepartamentos = expedirRCNServicio.consultarDepartamento((Pais) e.getNewValue());
            }
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
            ex.printStackTrace();
        }
    }

    /**
     * Sobrecarga del metodo consultarDptos que consulta un departamento
     * dependiendo del Pais recibido
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param pais
     */
    public void consultarDptos(Pais pais) {
        try {
            this.listadoDepartamentos = null;
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (pais != null) {
                this.listadoDepartamentos = expedirRCNServicio.consultarDepartamento(pais);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que consulta los municipios segun el departamento seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @param e Evento del combobox
     */
    public void consultarMunicipio(ValueChangeEvent e) {
        try {
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (e.getNewValue() != null) {
                registroRCN.setMpioNacimientoInscrito(null);
                this.listadoMunicipios = expedirRCNServicio.consultarListaMunicipios(this.registroRCN.getPaisNacimientoInscrito(), (Depto) e.getNewValue());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Sobrecarga del metodo consultarMunicipio en el se consulta es dependiendo
     * de los parametros recibidos
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param pais objeto {@code Pais} al que pertenece el municipio
     * @param depto objeto {@code Depto} al que pertenece el municipio
     */
    public void consultarMunicipio(Pais pais, Depto depto) {
        try {
            this.listadoMunicipios = null;
            this.listadoCorregimiento = null;
            if (depto != null) {
                this.listadoMunicipios = expedirRCNServicio.consultarListaMunicipios(pais, depto);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que consulta los corregimientos segun del municipio selecionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     *
     * @param e Evento del combobox
     */
    public void consultarCorregimiento(ValueChangeEvent e) {
        try {
            if (e.getNewValue() != null) {
                this.listadoCorregimiento = expedirRCNServicio.consultarListaCorregimientos(this.registroRCN.getDeptoNacimientoInscrito(), (Mpio) e.getNewValue());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Sobrecarga del metodo consultarCorregimiento el cual consulta un
     * corregimiento dependiendo de los parametros enviados
     * <p>
     * Carlos D. Escobar
     * <p>
     * 23/08/2019
     *
     * @param depto {@code Depto} al cual pertenece el corregimiento
     * @param municipio {@code Mpio} al cual pertenece el corregimiento
     */
    public void consultarCorregimiento(Depto depto, Mpio municipio) {
        try {
            if (municipio != null) {
                this.listadoCorregimiento = expedirRCNServicio.consultarListaCorregimientos(depto, municipio);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que asigna los tipos de documento a cada implicado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     *
     * @param usuarioAutenticado Objeto {@code SgrUsuario} del usuario
     * autenticado
     */
    private void consultarTiposDocumento(SgrUsuario usuarioAutenticado) {
        try {
            listadoDocumentosFormulario = expedirRCNServicio.consultarClaseDocFormulario(CtrlExpedirRCN.ITEM_RCN + StringUtils.EMPTY, usuarioAutenticado);
            setTiposDocumentosInscrito(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_EL_IMPLICADO));
            setTiposDocumentosPadre(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_EL_PADRE));
            setTiposDocumentosMadre(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_LA_MADRE));
            setTiposDocumentosDenunciante(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_EL_DENUNCIANTE));

            setTiposDocumentosTestigo1(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_TESTIGO1));
            registroRCN.setClaseDocIdentidadTestigo1(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo1));
            setTiposDocumentosTestigo2(buscarTipoDocumento(CtrlExpedirRCN.COD_IMPLICADO_TESTIGO2));
            registroRCN.setClaseDocIdentidadTestigo2(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo2));
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }
    }

    /**
     * Metodo que realiza la busqueda del listado de tipos de documentos segun
     * el implicado que se le haya enviado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 26/08/2019
     *
     * @param implicado Codigo del implicado del cual se desea consultar el
     * listado
     * @return Listado de tipos de documento {@code TipoDocRCx}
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
     * Metodo qu busca una clase de documento en la lista recibida, la busqueda
     * es realizada por el codigo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 28/08/2019
     * <p>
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
     * Metodo que consulta el grupo y factor sanguineo
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/08/2019
     */
    private void consultarGrupoFactorSanguineo() {
        try {
            if(getManagedBeanRcnListas().getFactorSanguineo() == null){
                getManagedBeanRcnListas().setFactorSanguineo(expedirRCNServicio.consultarFactorSanguineo());
                getManagedBeanRcnListas().getFactorSanguineo().sort(new Comparator<GrupoSang>() {
                    @Override
                    public int compare(GrupoSang o1, GrupoSang o2) {
                        return o2.getGrupoSangPK().getFactorRh().isEmpty() ? -1 : o1.getGrupoSangPK().getFactorRh().compareTo(o2.getGrupoSangPK().getFactorRh());
                    }
                });
            }
            this.listadoFactorSanguineo = getManagedBeanRcnListas().getFactorSanguineo();

            if(getManagedBeanRcnListas().getGrupoSanguineo() == null){
                getManagedBeanRcnListas().setGrupoSanguineo(expedirRCNServicio.consultarGrupoSanguineo());
            }
            this.listadoGrupoSanguineo = getManagedBeanRcnListas().getGrupoSanguineo();
            
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));

        }

    }

    /**
     * Permite guardar el dato original de la particula antes de ser modificado.
     * 
     * <p><b>Sergio Portilla</b> - 20/01/2020</p>
     */
    public void cambioParticula(){
        this.actualizarDatosInscritoEnVista();
        if(grabarParticula){
            registroRCN.setParticulaInscrito(getCambiosParticula()[0] != null ? getCambiosParticula()[0] : registroRCN.getParticulaInscrito());
            //registroRCN.setSegundoApellidoInscrito(getCambiosParticula()[1] != null ? getCambiosParticula()[1] : registroRCN.getSegundoApellidoInscrito());
        }else{
            cambiosParticula[0] = registroRCN.getParticulaInscrito();
            //cambiosParticula[1] = registroRCN.getSegundoApellidoInscrito();
            registroRCN.setParticulaInscrito("0");
        }
    }
    

    /**
     * Metodo que consulta los datos basicos de padre/madre
     * <p>
     * Carlos D. Escobar
     * <p>
     * 20/08/2019
     *
     * <p>Modificación</p>
     * <p>HU-91 Se modifica el llamado de actualización de los campos en la visual.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param origen dato que indica si se esta consultando el {@code padre} o
     * la {@code madre}
     */
    public void cargarDatosAni(String origen) {

        Rcn dtosAni;
            contexto = RequestContext.getCurrentInstance();
        switch (origen) {
            case "inscrito":
                this.actualizarDatosInscritoEnVista();
                
                Boolean docSinInfo = registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);
                if (this.tieneNacionalidadColombiana(this.registroRCN.getClaseDocIdentidadInscrito()) && ! docSinInfo){
                    this.limpiarDatosInscrito();
                }

                setGrabarParticula(true);
                if (docSinInfo
                        || (registroRCN.getClaseDocIdentidadInscrito() != null && registroRCN.getNumeroDocIdentidadInscrito() != null
                        && registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.CEDULA_DE_CIUDADANIA))) {
                    
                    expedirRCNServicio.registroRCNForm = true;
                    if (expedirRCNServicio.existeInscrito(registroRCN, CtrlExpedirRCN.ITEM_RCN, null)) {

                        if (expedirRCNServicio.getMsgResultado().contains("Se encontró un RCN con") || 
                                expedirRCNServicio.getMsgResultado().contains("cancelado por muerte")) {
                            existeRcn = true;
                                if (expedirRCNServicio.getMsgResultado() != null) {
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                                contexto.execute("goToTop();");
                                expedirRCNServicio.setMsgResultado(null);
                            }
                            consultarMunicipio(registroRCN.getPaisNacimientoInscrito(), registroRCN.getDeptoNacimientoInscrito());
                            consultarCorregimiento(registroRCN.getDeptoNacimientoInscrito(), registroRCN.getMpioNacimientoInscrito());
                            if (this.registroRCN.getGrupoSang().getGrupoSangPK() == null) {
                                GrupoSang grp = new GrupoSang(null, null);
                                registroRCN.setGrupoSang(grp);
                            }
                            asignarParticulaMensaje(contexto, existeRcn);
                            bloquearDetallesNacimiento(true);
                            expedirRCNServicio.setMsgResultado(null);
                        }
                        //INICIO HU-88
                        if (expedirRCNServicio.getNafsExiste()||expedirRCNServicio.getRcnExiste()|| expedirRCNServicio.getRcnNoVigente()){
                            existeRcn = true;
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                                contexto.execute("goToTop();");
                            contexto.execute("borrarGrupoRequerido({grupoLabel: 'inscrito'});");
                            expedirRCNServicio.setMsgResultado(null);
                            this.limpiarDatosInscrito();
                            this.registroRCN.setNumeroDocIdentidadInscrito(null);                            
                        //FIN HU-88
                        }else {
                            existeRcn = false;
                            registroRCN.setNumeroDocIdentidadInscrito(null);
                            if (expedirRCNServicio.getMsgResultado() != null) {
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                                contexto.execute("goToTop();");
                                expedirRCNServicio.setMsgResultado(null);
                            }

                            this.limpiarDatosInscrito();
                            this.registroRCN.setNumeroDocIdentidadInscrito(null);
                            cargarUbicacionNacimiento();
                        }
                    } else {
                        existeRcn = false;
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'inscrito'});");
                        consultarMunicipio(registroRCN.getPaisNacimientoInscrito(), registroRCN.getDeptoNacimientoInscrito());
                        consultarCorregimiento(registroRCN.getDeptoNacimientoInscrito(), registroRCN.getMpioNacimientoInscrito());
                        if (this.registroRCN.getGrupoSang().getGrupoSangPK() == null) {
                            GrupoSang grp = new GrupoSang(null, null);
                            registroRCN.setGrupoSang(grp);
                        }else{
                            ValueChangeEvent eventoGrupoSanguineo = new ValueChangeEvent(new UISelectItems(), null, registroRCN.getGrupoSang().getGrupoSangPK().getGrupoSang());
                            this.validarGrupoSangre(eventoGrupoSanguineo);
                        }
                        
                        asignarParticulaMensaje(contexto, existeRcn);
                        Boolean bloquearCampos= !CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION.equals(registroRCN.getClaseDocIdentidadInscrito().getClaseDoc());
                        bloquearDetallesNacimiento(bloquearCampos);
                    }
                }
                break;
            case "padre":
                Boolean padreColombiano = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadPadre());
                
                if (padreColombiano && registroRCN.getNumeroDocIdentidadPadre() != null) {
                    this.limpiarDatosPadre();
                    dtosAni = expedirRCNServicio.existePadres(registroRCN, CtrlExpedirRCN.ITEM_RCN, "P");
                    if (dtosAni != null) {
                        this.actualizarDatosPadre(dtosAni);
                        bloquearNombresPadre = false;
                        sexoPadre = expedirRCNServicio.getSexoPadre();
                        fechaNacimientoPadre = padreColombiano ? expedirRCNServicio.getFechaNacimientoPadre() : null;
                        validarSexoPadres();
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'padre'});");
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }
                    } else {
                        this.registroRCN.setNumeroDocIdentidadPadre(null);
                        sexoPadre = null;
                        fechaNacimientoPadre = null;
                        mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
                        bloquearNombresPadre = true;
                        bloquearNacionalidadPadre = true;
                        bloquearNacionalidad2Padre = true;
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }
                    }
                } else {
                    fechaNacimientoPadre = null;
                    mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
                }
                //HU-91 Inicio
                actualizarElementosPadre();
                //HU-91 Fin
                break;
            case "madre":
                Boolean esMadreColombiana = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadMadre());
                
                if (esMadreColombiana && this.registroRCN.getNumDocIdentidadMadre() != null) {
                    Boolean isLimpio = this.limpiarDatosMadre();
                    dtosAni = this.expedirRCNServicio.existePadres(registroRCN, CtrlExpedirRCN.ITEM_RCN, "M");
                    if (dtosAni != null && isLimpio) {
                        this.actualizarDatosMadre(dtosAni);
                        sexoMadre = expedirRCNServicio.getSexoMadre();
                        bloquearNombresMadre = false;
                        bloquearNacionalidadMadre = esMadreColombiana;
                        bloquearNacionalidad2Madre = false;
                        fechaNacimientoMadre = bloquearNacionalidadMadre ? expedirRCNServicio.getFechaNacimientoMadre() : null;
                        validarSexoPadres();
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'madre'});");
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }
                    } else {
                        this.registroRCN.setNumDocIdentidadMadre(null);
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }
                       
                        sexoMadre = null;
                        fechaNacimientoMadre = null;
                        mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
                        bloquearNombresMadre = true;
                        bloquearNacionalidadMadre = true;
                        bloquearNacionalidad2Madre = true;
                    }
                } else {
                    sexoMadre = null;
                    fechaNacimientoMadre = null;
                    mostrarBotonIntercambiarApellidos = parametroMostrarBotonIntercambioApeliidosInhabilitado;
                }
                //HU-91 Inicio
                actualizarElementosMadre();
                //HU-91 Fin
                break;
            case "denunciante":
                this.denuncianteValido = true;
                //HU-91 Inicio
                actualizarElementosDeclarante();
                //HU-91 Fin
                if (this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadDeclarante())
                        && registroRCN.getNumDocIdentidadDeclarante() != null) {
                    dtosAni = this.expedirRCNServicio.existeDenunciante(registroRCN, CtrlExpedirRCN.ITEM_RCN);
                    if (dtosAni != null) {
                        this.actualizarDatosDenunciante(dtosAni);
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'denunciante'});");

                        //Se comenta la linea debido a que los campos del denunciante deben quedar habilitados para edición
                        //this.bloquearDatosDenuciante = true;
                    } else {
                        this.denuncianteValido = false;
                        this.setCamposDeclaranteToNull();
                        this.registroRCN.setNumDocIdentidadDeclarante(null);
                        this.registroRCN.setClaseDocIdentidadDeclarante(null);
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }

                    }
                }
                break;
            case "testigo1":
                //HU-91 Inicio
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "formularioRCN:primTest_claseDocIdent",
                        "formularioRCN:primerTest_docIdentidad",
                        "formularioRCN:primerTest_primerApellido",
                        "formularioRCN:primerTest_segundoApellido",
                        "formularioRCN:primerTest_primerNombre",
                        "formularioRCN:primerTest_segundoNombre"));
                //HU-91 Fin
                
                Boolean esTestigoColombiano = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadTestigo1());
                if (esTestigoColombiano && registroRCN.getNumDocIdentidadTestigo1() != null) {
                    Boolean isLimpio = this.limpiarTestigo1();
                    dtosAni = this.expedirRCNServicio.existeTestigos(registroRCN, CtrlExpedirRCN.ITEM_RCN);
                    if (dtosAni != null && isLimpio) {
                        this.actualizarTestigo1(dtosAni);
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'testigo1'});");
                    } else {
                        this.registroRCN.setNumDocIdentidadTestigo1(null);
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }

                    }
                }
                break;
            case "testigo2":
                //HU-91 Inicio
                RequestContext.getCurrentInstance().update(Arrays.asList(
                        "formularioRCN:segundoTest_claseDocIdent",
                        "formularioRCN:segundoTest_docIdentidad",
                        "formularioRCN:segundoTest_primerApellido",
                        "formularioRCN:segundoTest_particula",
                        "formularioRCN:segundoTest_segundoApellido",
                        "formularioRCN:segundoTest_primerNombre",
                        "formularioRCN:segundoTest_segundoNombre"));
                //Hu-91 Fin
                
                esTestigoColombiano = this.tieneNacionalidadColombiana(this.registroRCN.getClaseDocIdentidadTestigo2());
                if (esTestigoColombiano && this.registroRCN.getNumDocIdentidadTestigo2() != null) {
                    Boolean isLimpio = this.limpiarTestigo2();
                    dtosAni = this.expedirRCNServicio.existeTestigos(registroRCN, CtrlExpedirRCN.ITEM_RCN);
                    if (dtosAni != null) {
                        this.actualizarTestigo2(dtosAni);
                        contexto.execute("borrarGrupoRequerido({grupoLabel: 'testigo2'});");
                    } else {
                        this.registroRCN.setNumDocIdentidadTestigo2(null);
                        if (expedirRCNServicio.getMsgResultado() != null) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, expedirRCNServicio.getMsgResultado(), ""));
                            contexto.execute("goToTop();");
                            expedirRCNServicio.setMsgResultado(null);
                        }
                    }
                }
                break;
        }
        
        this.isBotonIntercambioApellidosEnabled();
    }

    /**
     * Metodo que valida que el grupo de sangre sea valido con base en el factor
     * seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 20/08/2019
     *
     * <p>Modificación</p>
     * <p>HU-91 Se retira el llamado al servidor</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param e Evento de cambio
     */
    public void validarGrupoSangre(ValueChangeEvent e) {
        final Boolean rhValido;
        
        List<UIInput> elementos = this.actualizarCamposVista(Arrays.asList(
                "formularioRCN:datosNac_factorRh",
                "formularioRCN:datosNac_grupoSanguineo"));
        this.sangreInscrito.getGrupoSangPK().setGrupoSang(e.getNewValue().toString());
        try {
            //HU-91 Inicio
            if (this.sangreInscrito.getGrupoSangPK().getGrupoSang().equals("NA") || this.sangreInscrito.getGrupoSangPK().getGrupoSang().equals("NI")) {
                this.registroRCN.getGrupoSang().getGrupoSangPK().setFactorRh("");
                this.requeridoFactorRh = false;
            }else if (this.sangreInscrito.getGrupoSangPK().getGrupoSang() != null){
                if(this.registroRCN.getGrupoSang().getGrupoSangPK().getFactorRh() == null 
                        || this.registroRCN.getGrupoSang().getGrupoSangPK().getFactorRh().equals("")){
                    this.registroRCN.getGrupoSang().getGrupoSangPK().setFactorRh(null);
                    this.requeridoFactorRh = true;
                }
            }
            //HU-91 Fin
            rhValido = this.registroRCN.getGrupoSang().getGrupoSangPK().getFactorRh() != null && !this.registroRCN.getGrupoSang().getGrupoSangPK().getFactorRh().isEmpty();

            elementos
                    .stream()
                    .filter(new Predicate<UIInput>() {
                        @Override
                        public boolean test(UIInput element) {
                            return element.getClientId().equals("formularioRCN:datosNac_factorRh");
                        }
                    })
                    .forEach(ManageBeanRCN.ELEMENTO_VALIDO_SETTER);
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
        }
    }

    /**
     * Genera el mensaje a mostrar en el popup de particula, si es un inscrito con
     * RCN, agrega la segunda accion del onclic para el popup, si cuenta con RCN,
     * muestra el popup.
     * 
     * @author Sergio Portilla
     * 
     * @param contexto Objeto {@code RequestContext}
     * @param existeRcn {@code Boolean} de si existe el registro en ANI
     */
    private void asignarParticulaMensaje(RequestContext contexto, boolean existeRcn ){
        
        if (registroRCN.getParticulaInscrito() != null && !registroRCN.getParticulaInscrito().equals("0")){
            String particula = "";

            contexto.execute("habilitarFinalizar({enable: false});");
            if(existeRcn){
                contexto.execute("asignarModalParticula()");
            } else {
                contexto.execute("PF('dlgParticula').show();");
            }
                            
            MessageFormat formatter = new MessageFormat("", currentLocale);
            
            particula = registroRCN.getParticulaInscrito().equals("1") ? " DE" : " VIUDA DE";

            Object[] argumentosMensaje = {
                registroRCN.getClaseDocIdentidadInscrito().getDescripcion() != null
                ? registroRCN.getClaseDocIdentidadInscrito().getDescripcion(): " ",
                registroRCN.getNumeroDocIdentidadInscrito() != null
                ? registroRCN.getNumeroDocIdentidadInscrito() : " ",
                !particula.equals("")
                ? particula : "",
            };

            formatter.applyPattern(mensajes.getString("exprcn.val.error.ParticulaMensaje"));
            particulaMensaje = formatter.format(argumentosMensaje);
            RequestContext.getCurrentInstance().update("formularioRCN:dlgParticula");
        }
    }
    //asignarReconfirmarMensaje()
    /**
     * Metodo que valida que el factor de sangre sea valido con base al grupo
     * seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 21/08/2019
     *
     * <p>Modificación</p>
     * <p>HU-91 Se retira el llamado al servidor.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param e Evento de seleccion de un combobox
     *
     */
    public void validarFactorSangre(ValueChangeEvent e) {
        this.sangreInscrito.getGrupoSangPK().setFactorRh(Objects.toString(e.getNewValue(), ""));
        try {
            //HU-91 Inicio
            if (this.sangreInscrito.getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NA"))
                    || this.sangreInscrito.getGrupoSangPK().getGrupoSang().equals(PropertyGetter.getConfigProperty("GRUPO_SANGUINEO_NI"))) {
                if(this.sangreInscrito.getGrupoSangPK().getFactorRh().equals(PropertyGetter.getConfigProperty("FACTOR_SANGUINEO_POSITIVO"))
                        || this.sangreInscrito.getGrupoSangPK().getFactorRh().equals(PropertyGetter.getConfigProperty("FACTOR_SANGUINEO_NEGATIVO"))){
                    this.registroRCN.getGrupoSang().getGrupoSangPK().setGrupoSang(null);
                }
            }else if(this.sangreInscrito.getGrupoSangPK().getGrupoSang() != null){
                if(this.sangreInscrito.getGrupoSangPK().getGrupoSang().equals("")){
                    this.registroRCN.getGrupoSang().getGrupoSangPK().setGrupoSang(null);
                }
            }
            RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:datosNac_factorRh",
                "formularioRCN:datosNac_grupoSanguineo"));
            //HU-91 Fin
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
        }
    }

    /**
     * Metodo que valida que el inscrito no tenga primera y segunda nacionalidad
     * repetida
     * <p>
     * Carlos D. Escobar
     * <p>
     * 22/08/2019
     *
     * @param e evento de seleccion del combobox
     */
    public void validarPrimeraNacionalidadInscrito(ValueChangeEvent e) {
        
    }

    /**
     * Metodo que valida que el inscrito no tenga primera y segunda nacionalidad
     * repetida
     * <p>
     * Carlos D. Escobar
     * <p>
     * 22/08/2019
     *
     * @param e evento de seleccion del combobox
     */
    public void validarSegundaNacionalidadInscrito(ValueChangeEvent e) {
        
    }

    /**
     * Metodo que modifica la visibilidad de los datos del inscrito dependiendo
     * del tipo de documento seleccionado
     * <p>
     * Carlos D. Escobar
     * <p>
     * 22/08/2019
     *
     * <p>
     * Modificado: Cesar David Cañas Gamboa, 2019-11-12</p>
     * <ul>
     * <li>Se agrega validación para configurar el tipo de input en el documento
     * de identidad del inscrito</li>
     * </ul>
     *
     * @param e evento de seleccion de combobox
     */
    public void cargarTipoDocumentoInscrito(ValueChangeEvent e) {
        //Se verifica si la madre pertenecía a algpun testigo antes de limpiar el valor del documento de identificación
        this.actualizarDatosTestigos(this.registroRCN.getNumeroDocIdentidadInscrito(),(ClaseDoc) e.getOldValue());
            
        this.registroRCN.setNumeroDocIdentidadInscrito(null);
        this.registroRCN.setPrimerNombreInscrito(null);
        this.registroRCN.setSegundoNombreInscrito(null);
        this.registroRCN.setPrimerApellidoInscrito(null);
        this.registroRCN.setSegundoApellidoInscrito(null);
        this.registroRCN.setFechaNacimientoInscrito(null);
        setGrabarParticula(true);
        this.registroRCN.setParticulaInscrito(null);
        this.registroRCN.setSexo(null);
        GrupoSang grp = new GrupoSang(null, null);
        registroRCN.setGrupoSang(grp);
        sangreInscrito = new GrupoSang(new GrupoSangPK());
        
        //Ubicación de nacimiento
        cargarUbicacionNacimiento();

        this.registroRCN.setClaseDocIdentidadInscrito((ClaseDoc) e.getNewValue());
        if (this.registroRCN.getClaseDocIdentidadInscrito() == null) {
            setBloquearInformacionInscrito(true);
            setBloquearNumeroInscrito(true);
            bloquearDetallesNacimiento(false);
            this.requeridoNumDocInscrito = true;
        } else if (this.registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA)) {
            setBloquearInformacionInscrito(true);
            setBloquearNumeroInscrito(false);
            this.requeridoNumDocInscrito = true;
        } else if (this.registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
            setBloquearNumeroInscrito(true);
            setBloquearInformacionInscrito(false);
            bloquearDetallesNacimiento(false);
            this.requeridoNumDocInscrito = false;
        } else {
            setBloquearNumeroInscrito(false);
            setBloquearInformacionInscrito(false);
            bloquearDetallesNacimiento(false);
            this.requeridoNumDocInscrito = true;
        }
        
        this.isBotonIntercambioApellidosEnabled();

        //Configura el tipo de input en el documento de identidad del inscrito
        this.tipoInputNumeroDocInscrito = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadInscrito());
        RequestContext.getCurrentInstance().reset("formularioRCN:panelDatosDeNacimiento");
    }

    /**
     * Configura si se requiere el segundo apellido del inscrito según el tipo de particula seleccionada
     * @param e datos del evento de cambio
     */
    public void validarParticulaInscrito(ValueChangeEvent e) {
        
        if (!"0".equals(e.getNewValue()) && e.getNewValue() != null) {
            this.setSegundoApellInscritroRequerido(true);
        } else {
            this.setSegundoApellInscritroRequerido(false);
        }
    }
    
    /**
     * Verifica si deben ser deshabilitados los campos de tipo de documento de identidad de los testigos en función del tipo de documento antecedente seleccionado
     * @param item clase de documento de identidad del testigo
     * @return verdadero si se deshabilita el campo de clase de documento
     */
    public boolean isDisabled(String item) {
        return item.equals("ST") && registroRCN.getTipoDocAntecedente() != null && registroRCN.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_TESTIGOS"));
    }

    /**
     * Valida si la madre debería tener segundo apellido obligatorio cuando se define o no partícula.
     * 
     * <p>Modificación</p>
     * <p>HU-91 Se modifica el llamado de actualización de los campos en la visual.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @param e Objeto con información del evento lanzado
     * 
     */
    public void validarParticulaMadre(ValueChangeEvent e) {
        //HU-91 Inicio
        RequestContext.getCurrentInstance().update(Arrays.asList("formularioRCN:datosMadre_segundoApellido"));
        //HU-91 Fin
        if (!"0".equals(e.getNewValue()) && !"TI".equals(registroRCN.getClaseDocIdentidadMadre().getClaseDoc())) {
            this.setSegundoApellMadreRequerido(true);
        } else {
            this.setSegundoApellMadreRequerido(false);
        }
        
    }

    /**
     * Valida si el segundo apellido del testigo 1 debe ser obligatorio en función de la particula seleccionada
     * @param e evento asociado al campo particula del testigo1
     */
    public void validarParticulaTestigoUno(ValueChangeEvent e) {
        if (!"0".equals(e.getNewValue()) && !"TI".equals(registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc())) {
            this.setSegundoApellTestigoUnoRequerido(true);
        } else {
            this.setSegundoApellTestigoUnoRequerido(false);
        }
    }

    /**
     * Valida si el segundo apellido del testigo 2 debe ser obligatorio en función de la particula seleccionada
     * @param e evento asociado al campo particula del testigo2
     */
    public void validarParticulaTestigoDos(ValueChangeEvent e) {
        if (!"0".equals(e.getNewValue()) && !"TI".equals(registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc())) {
            this.setSegundoApellTestigoDosRequerido(true);
        } else {
            this.setSegundoApellTestigoDosRequerido(false);
        }
    }

    /**
     * Valida si el segundo apellido del denunciante debe ser obligatorio en función de la particula seleccionada
     * @param e evento asociado al campo particula del denunciante
     */
    public void validarParticulaDeclarante(ValueChangeEvent e) {
        if (registroRCN.getClaseDocIdentidadDeclarante() != null && !"0".equals(e.getNewValue()) && !"TI".equals(registroRCN.getClaseDocIdentidadDeclarante().getClaseDoc())) {
            this.setSegundoApellDeclaranteRequerido(true);
        } else {
            this.setSegundoApellDeclaranteRequerido(false);
        }
    }

    /**
     * Metodo para consultar los declarantes juridicos
     * <p>
     * Carlos D. Escobar
     * <p>
     * 27/08/2019
     */
    public void consultarJuridico() {
        try {
            setListadoDeclarantesJuridicos(expedirRCNServicio.consultarDeclarantesJuridicos());
        } catch (Exception ex) {
            ex.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Info", "Error interno"));
        }
    }

    /**
     * Metodo para consultar los documentos de antecedentes
     * <p>
     * Carlos D. Escobar
     * <p>
     * 29/08/2019
     * @param tipoAnteDoc
     */
    public void consultarDocAntecedentes(String tipoAnteDoc) {
        try {
            listadoTipoDocAntecentes = expedirRCNServicio.consultarDocumentosAntecedente(tipoAnteDoc);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Metodo para mostrar o ocultar el campo "Funcionario ante quien se hace el
     * reconocimiento" según el item escogido en el combobox "Tipo afiliacion"
     * <ul>
     *     <li>Modificación: Se agrega la configuración del libro de notas, que dependen de las opciones
     *     del tipo de filiación. Cesar David Cañas Gamboa. 2020-01-30.
     *     </li>
     * </ul>
     * 
     * <p>Modificación</p>
     * <p>HU-91 Se agrega condicional para campos obligatorios de padre y madre
     * cuando el tipo de filiación sea legitimo o extramatrimonial reconocido
     * y cuando es extramatrimonial no reconocido se verifica el diligenciamiento
     * de un progenitor.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     * 
     * @since 30/08/2019 - Andrea Sánchez
     *
     * @param e evento de seleccion del combobox
     * 
     */
    public void mostrarFuncionarioReconocimiento(ValueChangeEvent e) {
        List<UIInput> elementos = this.actualizarCamposVista(Arrays.asList(
                "formularioRCN:datosNac_reconocimientoPaterno",
                "formularioRCN:funcionarioAntqQuien"));
        
        this.configurarOpcionesNotas((TipoFiliacion) e.getNewValue(), (TipoFiliacion) e.getOldValue());
        registroRCN.setTipoFiliacion((TipoFiliacion) e.getNewValue());
        contexto = RequestContext.getCurrentInstance();
        if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'E' || registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'L') {
            contexto.execute("borrarGrupoRequerido({grupoLabel: 'reconoce'});");
            registroRCN.setReconocimientoPaterno('0');
            bloqueoReconocimientoPaterno = true;
            bloquearFuncionarioReconocimiento = false;
            registroRCN.setFuncionarioReconocimiento(null);
            //HU-91 Inicio
            if (PropertyGetter.getConfigProperty("FILIACION_LEGITIMO")
                    .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))) {
                bloquearNumDocumentoPadre = false;
                bloquearNacionalidadPadre = false;
                bloquearNacionalidad2Padre = false;
                bloquearNombresPadre = false;
                requeridoDatosPadre = true;
                bloquearNumDocumentoMadre = false;
                bloquearNacionalidadMadre = false;
                bloquearNacionalidad2Madre = false;
                bloquearNombresMadre = false;
                requeridoDatosMadre = true;
            }
            //HU-91 Fin
        } else {
            if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'R') {
                contexto.execute("borrarGrupoRequerido({grupoLabel: 'reconoce'});");
                registroRCN.setReconocimientoPaterno('1');
                //HU-91 Inicio
                bloquearNumDocumentoPadre = false;
                bloquearNacionalidadPadre = false;
                bloquearNacionalidad2Padre = false;
                bloquearNombresPadre = false;
                requeridoDatosPadre = true;
                bloquearNumDocumentoMadre = false;
                bloquearNacionalidadMadre = false;
                bloquearNacionalidad2Madre = false;
                bloquearNombresMadre = false;
                requeridoDatosMadre = true;
                //HU-91 Fin
                bloqueoReconocimientoPaterno = true;
                bloquearFuncionarioReconocimiento = true;
                registroRCN.setFuncionarioReconocimiento(expedirRCNServicio.obtenerNombreFuncionarioAutoriza(oficinaUsuario));
            } else {
                if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'H') {
                    registroRCN.setReconocimientoPaterno(null);
                    bloqueoReconocimientoPaterno = false;
                    bloquearFuncionarioReconocimiento = false;
                    registroRCN.setFuncionarioReconocimiento(expedirRCNServicio.obtenerNombreFuncionarioAutoriza(oficinaUsuario));
                    //HU-91 Inicio
                    requeridoDatosMadre = false;
                    requeridoDatosPadre = false;
                    //HU-91 Fin
                }
            }
        }
        
        if(this.registroRCN.getReconocimientoPaterno()!= null){
            elementos
                    .stream()
                    .filter(new Predicate<UIInput>() {
                        @Override
                        public boolean test(UIInput elemento) {
                            return elemento.getClientId().equals("formularioRCN:datosNac_reconocimientoPaterno");
                        }
                    })
                    .forEach(ManageBeanRCN.ELEMENTO_VALIDO_SETTER);
        }
        if (PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO")
                .equals(String.valueOf(registroRCN.getTipoFiliacion().getCodTipoFiliacion()))) {
            requeridoDatosMadre = false;
            requeridoDatosPadre = false;
            super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                    "exprcn.informacion.filiacion", FacesMessage.SEVERITY_INFO, "");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("goToTop();");
        }
        //INICIO HU-91
        if (registroRCN.getClaseDocIdentidadMadre() != null
                && !Utilidades.isEmptyOrNullable(registroRCN.getClaseDocIdentidadMadre().getClaseDoc())) {
            bloquearNacionalidadMadre = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadMadre());
            if (registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                bloquearNumDocumentoMadre = true;
                bloquearNacionalidadMadre = false;
            }
        }
        if (registroRCN.getClaseDocIdentidadPadre() != null
                && !Utilidades.isEmptyOrNullable(registroRCN.getClaseDocIdentidadPadre().getClaseDoc())) {
            bloquearNacionalidadPadre = this.tieneNacionalidadColombiana(registroRCN.getClaseDocIdentidadPadre());
            if (registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
                bloquearNumDocumentoPadre = true;
                bloquearNacionalidadPadre = false;
            }
        }
        //FIN HU-91
        actualizarElementosMadre();
        actualizarElementosPadre();
    }

    /**
     * Metodo para consultar el listado de notas dependiendo del tipo de
     * documento
     * <p>
     * Carlos D. Escobar
     * <p>
     * 04/09/2019
     * <ul>
     *     <li>Modificación: se agrega la limpieza de los campos del segmento del formulario documentoAntecedente. Cesar Cañas - 2020-02-27</li>
     * </ul>
     *
     * @param ev
     */
    public void mostrarNotas(ValueChangeEvent ev) {
        
        List<String> lista = this.elementosDocumentoAntecedente
                .stream()
                .map(ManageBeanRCN.this.configuradorIdComponentes())
                .collect(Collectors.toList());
        
        this.actualizarCamposVista(lista)
                .stream()
                .forEach(ManageBeanRCN.ELEMENTO_VALIDO_SETTER);
        
        try {
            registroRCN.setTipoDocAntecedente((TipoDocAntecedente) ev.getNewValue());
            this.validacionSobreTipoFiliacion(registroRCN);
            if (registroRCN.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO"))) {
                this.setMostrarNumeroNacidoVivo(true);
                datosTestigosNull();
                this.bloquearTestigos = true;
                this.bloquearDatosT1 = true;
                this.bloquearDatosT2 = true;
            } else {
                this.setMostrarNumeroNacidoVivo(false);
                registroRCN.setNumCertificadoNacidoVivo(null);
                if(registroRCN.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_TESTIGOS"))){
                    if('J' == registroRCN.getTipoDeclarante().charValue()){
                        super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                    "exprcn.error.testigo.invalido",
                                    FacesMessage.SEVERITY_ERROR, "");

                            this.actualizarCamposVista(Arrays.asList("formularioRCN:docAnt_tipoDocumento"));
                            this.limpiarTipoDocAntecedente(registroRCN.getTipoDocAntecedente());
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("goToTop();");
                        this.bloquearTestigos = true;
                    }else{
                        datosTestigosNull();
                        registroRCN.setClaseDocIdentidadTestigo1(null);
                        registroRCN.setClaseDocIdentidadTestigo2(null);
                        this.bloquearTestigos = false;
                        this.bloquearDatosT1 = true;
                        this.bloquearDatosT2 = true;
                    }
                }else{
                    datosTestigosNull();
                    this.bloquearTestigos = true;
                    this.bloquearDatosT1 = true;
                    this.bloquearDatosT2 = true;
                }
            }
            //Configura si se muestra el botón siguiente con ajax, con el que se hará el update de visualización del libro de varios
            this.setBotonSiguienteAjax(true);
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "formularioRCN:siguienteButtonGroupArriba"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Genera el PDF del RCN con los datos configurados en el registro
     * @param descargar Booleano si debe descargar el PDF
     * @return {@code StreamedContent} del PDF del borrador RCN
     */
    public StreamedContent mostrarBorrador(boolean descargar) {
        LOG.log(Level.INFO, "Expedir RCN  - imprimir borrador inicio  {0}", super.getUserLogin());
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);

        this.getRegistroRCN().setTipoEventoRCx(consultarTipoEventoRCx("IN"));
        this.getRegistroRCN().setEstadoProceso(consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));

        Map<String, Object> parameters;
        LOG.log(Level.INFO, "Expedir RCN  - imprimir borrador inicio carggar parametros {0}", super.getUserLogin());
        parameters = loadParametersReport(registroRCN, new Locale(CtrlExpedirRCN.IDIOMA_BASE), session);
        parameters.put("MpioOficina", this.registroRCN.getCodOficina().getMpioDescripcion());
        parameters.put("tipoEventoRCx", "Inscripción");
        String str = (String)parameters.get("NOTAS_STRING");
        str = str.replace(";", "");
        parameters.put("NOTAS_STRING", str);
        LOG.log(Level.INFO, "Expedir RCN  - imprimir borrador fin cargar parametros  {0}", super.getUserLogin());

        try {
            return this.getBorradorRcnBean().mostrarBorrador(registroRCN, parameters);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }

    /**
     * Retorna la fecha Formateada
     * @since 22/08/2019
     *
     * @return {@code String} de la fecha actual en formato d/M/yy
     */
    public String getFechaFormateadaValidate() {
        formatter = DateTimeFormatter.ofPattern("d/M/yy");
        return formatter.format(LocalDateTime.now());
    }

    /**
     * Configura el objeto que se usará para la construcción del PDF
     * @param rcn regsitro del que obtienen los datos de construcción
     * @param currentLocale Objeto fecha local
     * @param session variable que guarda la sesión
     * @return {@code Map<String, Object>} con los datos que se usarán en la generación del PDF
     */
    private Map<String, Object> loadParametersReport(Rcn rcn, Locale currentLocale, HttpSession session) {

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codOficina", this.getDatosOficina().getCodOficina());
        parameters.put("codOficinaP1", this.getDatosOficina().getCodOficina().substring(0, 1));
        parameters.put("codOficinaP2", this.getDatosOficina().getCodOficina().substring(1, 2));
        parameters.put("codOficinaP3", this.getDatosOficina().getCodOficina().substring(2, 3));
        parameters.put("NombreOficina", this.getDatosOficina().getDescripcion());
        parameters.put("tipoOficina", this.getDatosOficina().getTipoOficina().getTipoOficina());

        parameters.put("PaisOficina", this.getDatosOficina().getDescPais());
        parameters.put("codDptoOficina", this.getDatosOficina().getCodDepto().intValue());
        parameters.put("DptoOficina", this.getDatosOficina().getDescDpto());
        parameters.put("MpioOficina", this.getDatosOficina().getDescMunicipio());
        parameters.put("SERIAL", rcn.getSerial());
        parameters.put("fechaInscripcion", rcn.getFechaInscripcion());
        if(rcn.getFechaInscripcion()==null){
          rcn.setFechaInscripcion(new Date());
        }
        parameters.put("annoInscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy"));
        long mesInscrip = Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "MM"));
        mesInscrip = (mesInscrip > 9) ? mesInscrip : mesInscrip % 10;
        parameters.put("mesInscripcion", mesInscrip);
        int diaInscrip = Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd"));
        diaInscrip = (diaInscrip > 9) ? diaInscrip : diaInscrip % 10;
        parameters.put("diaInscripcion", String.valueOf(diaInscrip));
        parameters.put("claseDocIdentidadInscrito", (rcn.getClaseDocIdentidadInscrito() != null) ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "");
        if (rcn.getClaseDocIdentidadInscrito() != null) {
            if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.CEDULA_DE_CIUDADANIA)) {
                parameters.put("numeroDocIdentidadInscrito", rcn.getNumeroDocIdentidadInscrito());
            } else {
                parameters.put("numeroDocIdentidadInscrito", "");
            }
        } else {
            parameters.put("numeroDocIdentidadInscrito", rcn.getNumeroDocIdentidadInscrito());
        }
        parameters.put("primerApellidoInscrito", rcn.getPrimerApellidoInscrito());

        Particula particula = new Particula();
        JpaGenericController<Particula> particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaInscrito()));
        parameters.put("particulaInscrito", (particula.getPARId() > 0) ? particula.getPARDescr() : "");

        parameters.put("segundoApellidoInscrito", rcn.getSegundoApellidoInscrito());
        parameters.put("primerNombreInscrito", rcn.getPrimerNombreInscrito());
        parameters.put("segundoNombreInscrito", rcn.getSegundoNombreInscrito());
        parameters.put("sexo", rcn.getSexo().getCodSexo());

        Sexo sexo = null;
        if (rcn.getSexo().getCodSexo() != null) {
            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
            sexo = daoSexo.find(rcn.getSexo().getCodSexo());
        }
        parameters.put("sexoDescripcion", (sexo == null ? "" : sexo.getDescripcion()));

        parameters.put("codGrupoSang", rcn.getGrupoSang().getGrupoSangPK().getGrupoSang());
        parameters.put("factorRh", rcn.getGrupoSang().getGrupoSangPK().getFactorRh());
        boolean tieneFechNac = rcn.getFechaNacimientoInscrito() != null;
        parameters.put("annoNacimiento", tieneFechNac ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy") : "0000");
        long mesNac = tieneFechNac ? Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "MM")) : 0;
        mesNac = (mesNac > 9) ? mesNac : mesNac % 10;
        parameters.put("mesNacimiento", mesNac != 0 ? mesNac : 01);
        int diaNac = tieneFechNac ? Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd")): 0;
        diaNac = (diaNac > 9) ? diaNac : diaNac % 10;
        parameters.put("diaNacimiento", diaNac != 0 ? String.valueOf(diaNac) : "00");
        // parameters.put("paisNacimiento", rcn.getPaisNacimientoInscrito().getDescripcion());
        parameters.put("paisNacimiento", rcn.getPaisNacimientoInscrito() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "");
        parameters.put("codDptoNacimiento", rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito().getCodDepto().intValue(): "0");
        parameters.put("deptoNacimiento", rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito().getDescripcion() : "");
        parameters.put("mpioNacimiento", rcn.getMpioNacimientoInscrito() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() : "");
        parameters.put("codCorregNacimiento", rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito().getCodCorreg() : "0");
        parameters.put("corregNacimiento", rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito().getDescripcion() : "");
        parameters.put("claseDocIdentidadMadre", rcn.getClaseDocIdentidadMadre().getClaseDoc());
        parameters.put("numDocIdentidadMadre", rcn.getNumDocIdentidadMadre());
        parameters.put("primerApellidoMadre", rcn.getPrimerApellidoMadre());

        particula = new Particula();
        particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaMadre()));
        parameters.put("particulaMadre", (particula.getPARId() > 0) ? particula.getPARDescr() : "");

        parameters.put("segundoApellidoMadre", rcn.getSegundoApellidoMadre());
        parameters.put("primerNombreMadre", rcn.getPrimerNombreMadre());
        parameters.put("segundoNombreMadre", rcn.getSegundoNombreMadre());
        parameters.put("claseDocIdentidadPadre", rcn.getClaseDocIdentidadPadre().getClaseDoc());
        try{
        parameters.put("numeroDocIdentidadPadre", rcn.getNumeroDocIdentidadPadre());
        }catch(Exception e){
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
        parameters.put("tipoDocAntecedente", rcn.getTipoDocAntecedente().getDescripcion());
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
            }
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            parameters.put("NOTAS_STRING", notasString);
            session.setAttribute("sizeNota", notasString.length());

        } else {
            parameters.put("NOTAS_STRING", "");
        }
        parameters.put("notas", rcn.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcn.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcn.getNotas()).size()));
        parameters.put("tipoEventoRCx", rcn.getTipoEventoRCx().getDescripcion());
        parameters.put("estadoProceso", rcn.getEstadoProceso().getDescripcion());
        parameters.put("fechaNacimientoInscritoINV", "");
        parameters.put("fechaInscripcionINV", "");
        /*
        Iterator iterator = parameters.keySet().iterator();

        while (iterator.hasNext()) {
            String key = iterator.next().toString();
            String value = ".";
            try {
                value = parameters.get(key).toString();
            } catch (Exception e) {
            }
            System.out.println(key + " ..= " + value);
        }
         */
        return parameters;
    }

    /**
     * Confirma si el registro se grabará
     */
    public void continuarGrabacion() {
        this.setContinuarGrabar((Boolean) true);
        grabarRegistro();
    }

    /**
     * Realiza la grabacion del RCN,si s
     */
    public void grabar() {
        LOG.log(Level.INFO, "Expedir RCN  - grabar registro inicio 2 {0}", super.getUserLogin());
        boolean generarLibVarios = false;
        boolean grabado = expedirRCNServicio.grabarRegistroRCN(this.registroRCN, Integer.parseInt(this.getParamItem()), usuarioSes);
        String mensaje = expedirRCNServicio.getMsgResultado();
        LOG.log(Level.INFO, "Expedir RCN  - grabar registro fin 2 {0}", super.getUserLogin());


    }

    /**
     * Función para capturar parámetros enviados desde la vista
     */
    public void pasarParametros() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();
        Map params = externalContext.getRequestParameterMap();
        if (params.get("item") != null) {

            this.paramItem = (String) params.get("item");
        }
        if (pestania == null || pestania.equals("oficinaRegistro")) {
            RequestContext.getCurrentInstance().execute("hide();");
        }

        Logger.getLogger(this.getClass().getName()).log(Level.INFO, this.getParamItem());
    }

    /**
     * Imprime el registro RCN
     */
    public void imprimir() {
        List<NotaRCTemp> notasRC = new ArrayList<NotaRCTemp>();
        NotaRCTemp notaRC;
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
        try {
            List<Notas> notas = null;
            String tipoRC = "RCN";
            final Integer idRC;
            final String idParam;
            final String reportPath;
            final String quienAutoriza;
            final String notasString;
            final String serialParameter;
            String serialTemp = "";
            //Se busca el registro al cual se imprimira para optener las notas.

            idRC = this.registroRCN.getIdRCN();

            if (this.registroRCN != null && this.registroRCN.getNotas() != null) {
                notas = NotaParser.stringToNotas(this.registroRCN.getNotas());
            }

            idParam = "idRCN";

            if (PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION").equalsIgnoreCase(this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx())
                    || PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").equalsIgnoreCase(this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx())) {
                reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN.jasper");
                quienAutoriza = null;
            } else {
                reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN_PG.jasper");

                quienAutoriza = this.registroRCN.getNombreFuncionarioAutoriza() != null
                        ? this.registroRCN.getNombreFuncionarioAutoriza()
                        : "";
                serialTemp = this.registroRCN.getSerial() != null ? this.registroRCN.getSerial() : "";
            }

            if (notas != null) {
                for (Notas n : notas) {
                    notaRC = new NotaRCTemp();
                    notaRC.setIdRC(idRC);
                    notaRC.setTipoRC(tipoRC.toUpperCase());
                    notaRC.setCodNota(n);
                    notaRC.setFechaRegistro(DateOperations.getFecha(n.getFechaDeRegistro(), DateOperations.DATE_FORMAT_DD_MM_YYYY));

                    if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                        String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                        String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                DateOperations.DATE_FORMAT_DDMMYYYY,
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);

                        n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                    }

                    notaRC.setDescripcionUsuario(n.getDescripcionUsuario());

                    notasRC.add(notaRC);
                }
            }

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
            }
            // Asignacion serial (Para el caso dePostGrabacion)
            serialParameter = serialTemp;
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);

            Map<String, String> aReemplazar = new HashMap<String, String>();
            //aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            //aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);

            JpaGenericController<NotaRCTemp> daoNotaRCTemp = new JpaGenericController<NotaRCTemp>(NotaRCTemp.class);

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                params.put("tipoRC", "N");
                params.put("idRC", idRC);

                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            daoNotaRCTemp.create(notasRC);

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            Session hibernateSession = em.unwrap(Session.class);
            Map parameters = new HashMap();
            File file;
            parameters = loadParametersReport(registroRCN, new Locale(CtrlExpedirRCN.IDIOMA_BASE), session);
            try {

                parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                parameters.put("NOTAS_STRING", notasString);
                parameters.put(idParam, idRC);

                if (quienAutoriza != null) {
                    parameters.put("QUIEN_AUTORIZA", quienAutoriza);
                }
                ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();

                String contextPathRpt = servletContext.getRealPath("/rpt/");
                file = new File(contextPathRpt, "preview");
                String outPathPdf = file.getAbsolutePath();
                String outFileName = "BorradorRCN_".concat(String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000)));
                String reportName = "BorradorRCN.jasper";
                GenericPrinterManger.generatePDF(parameters, contextPathRpt, outPathPdf, reportName, outFileName, Boolean.FALSE);
                
                File testPdfFile = new File(file, outFileName.concat(".pdf"));
                StreamedContent streamedContent = new DefaultStreamedContent(new FileInputStream(testPdfFile), "application/pdf",
                        outFileName + ".pdf");
                this.borrador = streamedContent;
            } catch (Exception ex) {
                Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
            } finally {
                file = null;
            }

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                //  params.put("tipoRC", this.tipoRC);
                params.put("idRC", idRC);

                //   daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion", FacesMessage.SEVERITY_ERROR, e.getMessage());
            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "Imprimir borrador", e);
        }
    }

    /**
     * Verifica si el registro en creación requiere acta complementaria en función del tipo de filiación
     */
    public void validarActaComplementaria() {
        JpaGenericController jpaActa = new JpaGenericController<Actacomplementaria>(Actacomplementaria.class);

        if (registroRCN.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                && registroRCN.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
            //verificar si requiere acta complementaria 
            List<Actacomplementaria> listaActa = jpaActa.findQuery("Actacomplementaria.findByIdRCN",
                    new String[]{"idRCN"},
                    registroRCN.getIdRCN());
            if (listaActa == null || listaActa.isEmpty()) {
                registroRCN.setRequireActaComplementaria(Boolean.TRUE);
            }
        }
    }

    /**
     * <p>
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.</p>
     */
    public void actualizarRegistro_() {
        try {
            LOG.log(Level.INFO, "Expedir RCN  - actualizar registro incio 2  {0}", super.getUserLogin());
            RequestContext context = RequestContext.getCurrentInstance();

            FacesMessage msg = null;
            boolean actualizado = false;
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {
                JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
                String estadoRcn = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
                String valorAnterior = registroRCN.getEstadoProceso().getCodEstados();
                if (this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                        || this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                    this.registroRCN.setEstadoProceso(consultarEstados(estadoRcn));
                }
                
                AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
                
                long idTabla = ID_TABLA_RCN;
                long idColumna = ID_COLUMNA_ESTADO_RCN;
                long idRCx = registroRCN.getIdRCN();
                
                //this.registroRCN = dao.edit(this.registroRCN);
                dao.update(registroRCN, new String[]{"estadoProceso"},
                            registroRCN.getEstadoProceso());
                
                auditoriaCtrl.crearAuditoria(
                        (SgrUsuario) super.getFromSession("usuario"),
                        valorAnterior,
                        estadoRcn,
                        idTabla,
                        idColumna,
                        idRCx
                );
                actualizado = this.registroRCN != null;
                context.addCallbackParam("actualizado", actualizado);
                //HU-86 Comienzo
                if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                }

            } else {
                if (!getMostrarConfirmacionImprimirBorradorEdicion()) {
                    RequestContext.getCurrentInstance().execute("mostrarBtnEdicion()");
                    context.addCallbackParam("actualizado", true);
                } else {
                    context.addCallbackParam("actualizado", true);
                }
                //HU-86 Fin
            }
            LOG.log(Level.INFO, "Expedir RCN  - actualizar registro fin 2  {0}", super.getUserLogin());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     *
     *
     * <p>
     * Actualiza el registro civil validando si tiene libro de vario o no de
     * estado grabado GR a estado pendiente PD. exitosa.</p>
     *
     * @author Nicolas Rodriguez 13-12-2019
     * @param estado Estado del registro
     */
    public void actualizarRegistro(Estados estado) {
        try {
            LOG.log(Level.INFO, "Expedir RCN  - actualizar registro incio 1 {0}", super.getUserLogin());
            RequestContext context = RequestContext.getCurrentInstance();
            FacesMessage msg = null;
            boolean actualizado = false;
            JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
            String valorAnterior = registroRCN.getEstadoProceso().getCodEstados();
            this.registroRCN.setEstadoProceso(estado);
            
            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

            long idTabla = ID_TABLA_RCN;
            long idColumna = ID_COLUMNA_ESTADO_RCN;
            long idRCx = registroRCN.getIdRCN();

            dao.update(registroRCN, new String[]{"estadoProceso"},
                    registroRCN.getEstadoProceso());
            auditoriaCtrl.crearAuditoria(
                    (SgrUsuario) super.getFromSession("usuario"),
                    valorAnterior,
                    estado.getCodEstados(),
                    idTabla,
                    idColumna,
                    idRCx
            );
            context.addCallbackParam("actualizado", actualizado);
            LOG.log(Level.INFO, "Expedir RCN  - actualizar registro fin 1 {0}", super.getUserLogin());

        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * sobrecarga de método actualizar registro
     */
    public void actualizarRegistro() {
        FacesContext context_ = FacesContext.getCurrentInstance();
        try {
            LOG.log(Level.INFO, "Expedir RCN  - actualizar imprimir borrador incio {0}", super.getUserLogin());
            RequestContext context = RequestContext.getCurrentInstance();
            Integer idRCN = this.registroRCN.getIdRCN();//579922;//286030; //this.registroRCN.getIdRCN();
            this.registroRCN = null;
            FacesMessage msg = null;
            boolean actualizado = false;
            LOG.log(Level.INFO, "actualizandoo d");
            if (this.impresionExitosa == null || this.impresionExitosa.isEmpty()
                    || (!this.impresionExitosa.equals("N") && !this.impresionExitosa.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitosa.equals("S")) {

                JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
                this.registroRCN = dao.find(idRCN);
                String valorAnterior = registroRCN.getEstadoProceso().getCodEstados();

                if (this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                        || this.registroRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                    this.registroRCN.setEstadoProceso(consultarEstados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));
                }
                this.registroRCN.setFechaYHoraGrabacion(new Date());
                this.registroRCN.setUsuario(super.getUserLogin());

                this.registroRCN.setIpUsuario(super.getIpClient());
                LOG.log(Level.INFO, String.valueOf(registroRCN.getTipoDeclaranteJuridico()));
                //dao.edit(this.registroRCN);
                AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();

                long idTabla = ID_TABLA_RCN;
                long idColumna = ID_COLUMNA_ESTADO_RCN;
                long idRCx = registroRCN.getIdRCN();
                dao.update(registroRCN, new String[]{"estadoProceso", "ipUsuario", "fechaYHoraGrabacion", "usuario"},
                        registroRCN.getEstadoProceso(), registroRCN.getIpUsuario(), registroRCN.getFechaYHoraGrabacion(), registroRCN.getUsuario());

                auditoriaCtrl.crearAuditoria(
                        (SgrUsuario) super.getFromSession("usuario"),
                        valorAnterior,
                        PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"),
                        idTabla,
                        idColumna,
                        idRCx
                );
                context_.addMessage(null, new FacesMessage("Se registro la impresion exitosamente", ""));
                context.addCallbackParam("actualizado", actualizado);
            } else {
                context.addCallbackParam("actualizado", true);
                this.impresionExitosa = "";
            }
            LOG.log(Level.INFO, "Expedir RCN  - actualizar imprimir borrador fin {0}", super.getUserLogin());
        } catch (Exception e) {
            LOG.log(Level.INFO, "Error actualizando");
            context_.addMessage(null, new FacesMessage("Se produjo un error al registrar la impresion", ""));
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Método que graba el libro de varios y actualiza el estado del registro RCN
     */
    public void confirmacionImpresion() {
        //Actualización del estado de registro RCN
//        this.actualizarRegistro_();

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
                "formularioRCN:libroVarios_procesoFinalizado"));
    }

    /**
     * Método que configura los valores iniciales del libro de varios cuando se llega a su diligenciamiento
     * @param registroRCN
     * Registro RCN actual
     * @param libroVariosDTO
     * Objeto que guarda la información del libro de varios
     * @return Verdadero si se logra configurar el libro de varios
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     */
    protected Boolean configurarDatosLibroVarios(Rcn registroRCN, LibroVariosDTO libroVariosDTO) {
        libroVariosDTO.setRegistroRcn(registroRCN);
        libroVariosDTO.setDeclarante(this.libroVariosService.getNombreDeclarante(registroRCN));
        libroVariosDTO.setDocDeclarante(this.libroVariosService.getDocDeclarante(registroRCN));

        //Datos de persona beneficiada
        libroVariosDTO.setNombreInscrito(this.libroVariosService.getNombreInscrito(registroRCN));
        libroVariosDTO.setNumeroDocumentoRegistrado(registroRCN.getNumeroDocIdentidadInscrito());
        libroVariosDTO.setUsuario(usuarioSes);

        return true;
    }

    /**
     * Realiza el bloqueo de  los campos de detalle nacimiento segun la instruccion del boolean
     * 
     * @param b Boolean que indica si se bloquean los campos.
     */
    private void bloquearDetallesNacimiento(boolean b) {
        this.bloquearPaisNacimiento = b;
        this.bloquearDepartamentoNacimiento = b;
        this.bloquearMunicipioNacimiento = b;
        this.bloquearCorregimientoNacimiento = b;
        this.bloquearFechaNacimiento = b;
    }

    /**
     * Metodo que valida los apellidos de los padres con los del inscrito
     * <p>
     * Nicolas Rodriguez
     * <p>
     * 23/10/2019
     * <p>Modificaciones:</p>
     * <ul>    
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     *
     */
    protected void validarApellidos() {

        String validar = "";
        String primerApellido  = intercambioApellido ? registroRCN.getPrimerApellidoMadre() : registroRCN.getPrimerApellidoPadre();
        String segundoApellido = intercambioApellido ? registroRCN.getPrimerApellidoPadre() : registroRCN.getPrimerApellidoMadre();

        if (!"".equals(segundoApellido) && "".equals(primerApellido)) {
            validar = "m";
        }
        if ("".equals(segundoApellido) && !"".equals(primerApellido)) {
            validar = "p";
        }
        if (segundoApellido != null && primerApellido != null
                && !"".equals(segundoApellido) && !"".equals(primerApellido)) {
            
            if (!this.isValidoApellidosPadreYMadre(registroRCN)) {
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("mostrarModalApellidos();");
            }
        } else {//Valida cuando solo hay uno de los padres
            if ("p".equals(validar)) {
                if (!primerApellido.equals(registroRCN.getPrimerApellidoInscrito())) {
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("mostrarModalApellidos();");
                }
            } else {
                if ("m".equals(validar)) {
                    if (!segundoApellido.equals(registroRCN.getPrimerApellidoInscrito())) {
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("mostrarModalApellidos();");
                    }
                }
            }
        }
    }
    /**
     * <P>
     *  Valia el tipo de documento y el numero del incrito que no se igual al padre madre, denunciante o testigos
     * </p>
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     * @param tipo
     * @return
     * @author Nicolas Rodriguez Valbuena
     */
    protected boolean validarTipoYDocumentoInscrito(String tipo) {
        boolean validar = true;
        if ("padres".equals(tipo)) {
            if (registroRCN.getNumeroDocIdentidadPadre() != null 
                    && !registroRCN.getNumeroDocIdentidadPadre().isEmpty() 
                    && registroRCN.getNumeroDocIdentidadInscrito() != null
                    && !registroRCN.getNumeroDocIdentidadInscrito().isEmpty()) {
                if (registroRCN.getNumeroDocIdentidadInscrito().equals(registroRCN.getNumeroDocIdentidadPadre())
                        && registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(registroRCN.getClaseDocIdentidadPadre().getClaseDoc())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcn.error.padre.difinscrito",
                            FacesMessage.SEVERITY_ERROR, "");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("goToTop();");
                    validar = false;
                }
            }
            if (registroRCN.getNumDocIdentidadMadre() != null 
                    && !registroRCN.getNumDocIdentidadMadre().isEmpty()
                    && registroRCN.getNumeroDocIdentidadInscrito() != null
                    && !registroRCN.getNumeroDocIdentidadInscrito().isEmpty()) {
                if (registroRCN.getNumeroDocIdentidadInscrito().equals(registroRCN.getNumDocIdentidadMadre())
                        && registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(registroRCN.getClaseDocIdentidadMadre().getClaseDoc())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "exprcn.error.madre.difinscrito",
                            FacesMessage.SEVERITY_ERROR, "");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("goToTop();");
                    validar = false;
                }
            }

        } else {
            if ("denunciante".equals(tipo)) {
                if (registroRCN.getNumeroDocIdentidadInscrito() != null 
                        && registroRCN.getNumDocIdentidadDeclarante() != null
                        && !registroRCN.getNumeroDocIdentidadInscrito().isEmpty()
                        && !registroRCN.getNumDocIdentidadDeclarante().isEmpty()) {
                    if (!this.registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(expedirRCNServicio.COD_TIPO_DOCUMENTO_CEDULA)
                            && registroRCN.getNumeroDocIdentidadInscrito().equals(registroRCN.getNumDocIdentidadDeclarante())
                            && registroRCN.getClaseDocIdentidadInscrito().equals(registroRCN.getClaseDocIdentidadDeclarante())) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcn.error.denunciante.difinscrito",
                                FacesMessage.SEVERITY_ERROR, "");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("goToTop();");
                        validar = false;
                    }
                }
            } else {
                if ("testigos".equals(tipo)) {
                    if (registroRCN.getClaseDocIdentidadTestigo1() != null 
                            && registroRCN.getNumDocIdentidadTestigo1() != null
                            && registroRCN.getNumDocIdentidadTestigo2() != null 
                            && !registroRCN.getNumDocIdentidadTestigo1().isEmpty()
                            && !registroRCN.getNumDocIdentidadTestigo2().isEmpty()
                            && registroRCN.getClaseDocIdentidadTestigo1() != null) {
                        if (registroRCN.getClaseDocIdentidadTestigo1().equals(registroRCN.getClaseDocIdentidadTestigo2())
                                && registroRCN.getNumDocIdentidadTestigo1().equals(registroRCN.getNumDocIdentidadTestigo2())) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcd.val.error.mismostestigos",
                                    FacesMessage.SEVERITY_ERROR, "");
                            contexto = RequestContext.getCurrentInstance();
                            contexto.execute("goToTop();");
                            validar = false;
                        }
                    }

                }
            }
        }
        return validar;
    }

    /**
     * Valida si se debe bloquear el funcionario de reconocimiento paterno
     * @param e
     */
    public void validarReconocimientoParterno(ValueChangeEvent e) {

        registroRCN.setReconocimientoPaterno((Character) e.getNewValue());
        
        if(registroRCN.getReconocimientoPaterno() == '1'){
            registroRCN.setFuncionarioReconocimiento(expedirRCNServicio.obtenerNombreFuncionarioAutoriza(oficinaUsuario));
            bloquearFuncionarioReconocimiento = true;
        }else{
            registroRCN.setFuncionarioReconocimiento(null);
            bloquearFuncionarioReconocimiento = false;
        }
    }

    /**
     * Se crea el metodo para poder usar los datos del padre o la madre como
     * denuciante.
     * @param e Objeto con información del evento ejecutado
     * @since Nicolas Rodriguez 29-10-2019
     * 
     * <p>Modificaciones:</p>
     * <ul>
     *     <li>Se refactoriza el método para configurar los datos del denunciante cuando este es la madre o el padre . Cesar Cañas - 2019/02/04</li>
     * </ul>
     */
    public void usarDatosPadre(ValueChangeEvent e) {
        Boolean declaranteEsParental = false;
        List<UIInput> elementos = this.actualizarCamposVista(Arrays.asList(
                        "formularioRCN:denuncNat_claseDocIdent",
                        "formularioRCN:denuncNat_docIdentidad",
                        "formularioRCN:denuncNat_primerApellido",
                        "formularioRCN:denuncNat_particula",
                        "formularioRCN:denuncNat_segundoApellido",
                        "formularioRCN:denuncNat_primerNombre",
                        "formularioRCN:datosDe",
                        "formularioRCN:denuncNat_segundoNombre"));
        
        elementos
                .stream()
                .forEach(new Consumer<UIInput>() {
                    @Override
                    public void accept(UIInput elemento) {
                        elemento.setValid(true);
                    }
                });

        this.usarDatosPadres = (String) e.getNewValue();

        declaranteEsParental = this.configurarDeclaranteComoParental();
        ClaseDoc tipoDocumento = registroRCN.getClaseDocIdentidadDeclarante();
        Boolean esColombiano = this.tieneNacionalidadColombiana(tipoDocumento);

        if(esColombiano){
            //Se ejecuta con el fin de mostrar el mensaje de error de denunciante, en caso de existir
            cargarDatosAni("denunciante");
            
            //Se llama de nuevo la configuración de padre en caso de consulta en ANI debido a que cargarDatosAni sobreescribe la información
            //del denunciante con la recuperada en ANI
            this.configurarDeclaranteComoParental();
        }

        if (registroRCN.getClaseDocIdentidadDeclarante() != null && declaranteEsParental && (this.denuncianteValido || !esColombiano)) {
            bloquearDatosDenuciante = true;
            bloquearNumeroDenuciante = true;
            bloquearTipoDocDenuciante = true;
        }else{
            bloquearDatosDenuciante = false;
            bloquearNumeroDenuciante = false;
            bloquearTipoDocDenuciante = false;
            this.setCamposDeclaranteToNull();
            registroRCN.setClaseDocIdentidadDeclarante(null);
            registroRCN.setNumDocIdentidadDeclarante(null);
            if(!denuncianteValido){
                usarDatosPadres = USAR_DATOS_OTRO;
            }
        }
        
        tipoInputNumeroDocDeclarante = this.tipoInputNumeroDocInscritoMethod(registroRCN.getClaseDocIdentidadDeclarante());
    }


    /**
     * Intercambia los apellidos del inscrito.
     *
     * <p>
     * Jose Polo - 31-10-2019</p>
     */
    public void intercambiarApellidos() {

        if (registroRCN.getPrimerApellidoInscrito() != null && registroRCN.getSegundoApellidoInscrito() != null) {
            if (!"".equals(registroRCN.getPrimerApellidoInscrito()) && !"".equals(registroRCN.getSegundoApellidoInscrito())) {
                intercambioApellido = !intercambioApellido;
                String temp = registroRCN.getPrimerApellidoInscrito();
                registroRCN.setPrimerApellidoInscrito(registroRCN.getSegundoApellidoInscrito());
                registroRCN.setSegundoApellidoInscrito(temp);
            }
        }
        if(!"".equals(registroRCN.getPrimerApellidoInscrito()) && "".equals(registroRCN.getSegundoApellidoInscrito())){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "exprcn.error.inscrito.apellido2",
                    FacesMessage.SEVERITY_ERROR, "");
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("goToTop();");
        }
    }

    /**
     * valida si el sexo de los padres es el mismo. Se utiliza para determinar
     * si se debe mostrar el boton de intercambio de apellidos.
     *
     * <p>
     * Jose Polo - 31-10-2019</p>
     *
     */
    public void validarSexoPadres() {
        if(!parametroMostrarBotonIntercambioApeliidosInhabilitado){
            if (this.bloquearNacionalidadMadre 
                    && this.bloquearNacionalidadPadre
                    && sexoMadre != null && sexoPadre != null) {
                mostrarBotonIntercambiarApellidos = sexoMadre.equalsIgnoreCase(sexoPadre);
            }else{
                mostrarBotonIntercambiarApellidos = false;
            }
        }else{
            mostrarBotonIntercambiarApellidos = true;
        }
    }

    /**
     * validad que la diferencia de edad entre los padres y el inscrito sea
     * igual o mayor en el valor contenido en la tabla {@code SIRCANI_PARAMETRO}
     * <p>
     * Jose Polo - 31-10-2019</p>
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     * @return un booleano indicando si la fecha de nacimiento del inscrito es
     * valida o no.
     */
    protected boolean validarEdadPadres() {
        boolean edadValida = true;
        try {
            if (registroRCN.getFechaNacimientoInscrito() != null) {
                Date fchNacimientoMadre = fechaNacimientoMadre != null ? new Date(fechaNacimientoMadre.getTime()) : null;
                Date fchNacimientoPadre = fechaNacimientoPadre != null ? new Date(fechaNacimientoPadre.getTime()) : null;
                edadValida = expedirRCNServicio.validarEdadPadres(fchNacimientoMadre, fchNacimientoPadre, registroRCN.getFechaNacimientoInscrito());
            }
        } catch (Exception e) {
            Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, "Cancelar operación", e);
        }
        return edadValida;
    }

    /**
     * Valida si la información ingresada corresponde a un ciudadano Colombiano.
     * <p>
     * @author Cesar Cañas 13-11-2019
     * </p>
     * @param docAVerificar Tipo de documento a verificar
     * @return verdadero si la nacionalidad del documento es Colombiana
     */
    protected boolean tieneNacionalidadColombiana(ClaseDoc docAVerificar) {
        final List<String> docNacionalidadColombiana = new ArrayList();
        docNacionalidadColombiana.add(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_CEDULA);
        docNacionalidadColombiana.add(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_TARJETA_DE_IDENTIDAD);
        docNacionalidadColombiana.add(CtrlExpedirRCN.COD_TIPO_REGISTRO_NACIMIENTO);
        docNacionalidadColombiana.add(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION);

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
     * En caso de ser de nacionalidad Colombiana, este método configura la
     * nacionalidad para la primera nacionalidad.
     * <p>
     * @param nacionalidad1
     * @param nacionalidad2
     * @since Cesar Cañas 13-11-2019
     * </p>
     * @return el segundo pais en caso de que este sea Colombia, si no el
     * primero.
     */
    public Nacionalidades nacionalidadColombiana(final Pais nacionalidad1, final Pais nacionalidad2) {
        final Nacionalidades nacionalidades = new Nacionalidades();
        nacionalidades.setPrimeraNacionalidad(nacionalidad1);
        nacionalidades.setSegundaNacionalidad(nacionalidad2);

        Optional
                .ofNullable(nacionalidad2)
                .map(new Function<Pais, Integer>() {
                    @Override
                    public Integer apply(Pais nacionalidad2) {
                        return nacionalidad2.getCodAni();
                    }
                }).ifPresent(new Consumer<Integer>() {
                    @Override
                    public void accept(Integer codAniNacionalidad2) {

                        if (codAniNacionalidad2.equals(CtrlExpedirRCN.CODIGO_PAIS_COLOMBIA)
                                || !Optional.ofNullable(nacionalidad1).isPresent()) {
                            nacionalidades.setPrimeraNacionalidad(nacionalidad2);
                            nacionalidades.setSegundaNacionalidad(nacionalidad1);
                        }
                    }
                });

        return nacionalidades;
    }

    /**
     * Recupera el tipo de campo en función de la clase de documento de
     * identidad
     * <p>
     * @author Cesar Cañas 13-11-2019
     * </p>
     * @param claseDocIdentidadInscrito Calse de documento a verificar
     * @return Texto si el doc corresponde a cédula de extranjería, documento
     * extranjero o pasaporte
     */
    public String tipoInputNumeroDocInscritoMethod(final ClaseDoc claseDocIdentidadInscrito) {
        String response = TIPO_CAMPO_NUMERICO;
        List<String> documentos = new ArrayList<>();
        documentos.add(CtrlExpedirRCN.CEDULA_EXTRANJERA);
        documentos.add(CtrlExpedirRCN.DOCUMENTO_EXTRANJERO);
        documentos.add(CtrlExpedirRCN.PASAPORTE);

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
     * Se crea el metodo para validar cuando debe bloquear el uso de datos de
     * padre o madre si el tipo de documento es SIN INFORMACION
     * <p>
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     * @author Nicolas Rodriguez
     * </p>
     */
    protected void vaidarBloqueoDenuciante() {
        if (registroRCN.getClaseDocIdentidadMadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
            bloquearDenucianteMadre = true;
        } else {
            bloquearDenucianteMadre = false;
        }

        if (registroRCN.getClaseDocIdentidadPadre().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)) {
            bloquearDenuciantePadre = true;
        } else {
            bloquearDenuciantePadre = false;
        }
    }

    /**
     * Se valida el tipo de filiación y sobre este se configuran notas validaas
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul> 
     * @param registroRCN registro RCN
     * @throws Exception 
     */
    protected void validacionSobreTipoFiliacion(Rcn registroRCN) throws Exception {

        //Validaciones sobre las notas del registro
        if (registroRCN.getTipoDocAntecedente() != null) {
            List<TipoAntecedenteNotaRCx> listadoNotas = expedirRCNServicio.consultarNotas(registroRCN.getTipoDocAntecedente().getCodTipoDocAntecedente());
            NotasRCNDTO a = new NotasRCNDTO();
            if (listadoNotasDTO == null || listadoNotasDTO.size() == 0)
                listadoNotasDTO = a.getListNotasRCNDTO(listadoNotas);
            else if (listadoNotasDTO.size() != listadoNotas.size()) {
                List<NotasRCNDTO> nuevaLista = a.getListNotasRCNDTO(listadoNotas);
                nuevaLista.forEach(new Consumer<NotasRCNDTO>() {
                    @Override
                    public void accept(final NotasRCNDTO nota) {
                        listadoNotasDTO.forEach(new Consumer<NotasRCNDTO>() {
                            @Override
                            public void accept(NotasRCNDTO notaAnterior) {
                                if(nota.getNota().getCodNota().equals(notaAnterior.getNota().getCodNota())){
                                    nota.getNota().setDescripcionUsuario(notaAnterior.getNota().getDescripcionUsuario());
                                    nota.setHabilitadoCheck(notaAnterior.isHabilitadoCheck());
                                    nota.setSeleccionado(notaAnterior.isSeleccionado());
                                }
                            }
                        });
                    }
                });
                listadoNotasDTO = nuevaLista;
            }

            if(registroRCN.getTipoFiliacion() != null){
                if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'R') {
                    Boolean mostrarLibroVarios = this.listadoNotasDTO
                            .stream()
                            .filter(new Predicate<NotasRCNDTO>() {
                                @Override
                                public boolean test(NotasRCNDTO nota) {
                                    return nota.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS);
                                }
                            })
                            .findFirst()
                            .map(new Function<NotasRCNDTO, Boolean>() {
                                @Override
                                public Boolean apply(NotasRCNDTO nota) {
                                    Boolean activaLibroVarios = ManageBeanRCN.this.libroVariosDTO.getActivaLibroVarios();
                                    nota.getNota().setDescripcionUsuario("FOLIO");
                                    nota.setHabilitadoText(true);
                                    if(activaLibroVarios){
                                        nota.setSeleccionado(true);
                                    }
                                    return activaLibroVarios;
                                }
                            }).orElse(Boolean.FALSE);

                    this.setActivaLibroVarios(mostrarLibroVarios);

                }
                if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'E') {
                    for (NotasRCNDTO nota : listadoNotasDTO) {
                        if (nota.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                            nota.getNota().setDescripcionUsuario("FOLIO");
                            nota.setHabilitadoText(true);
                            if(!nota.isSeleccionado())
                                nota.setSeleccionado(false);
                        }
                        if (nota.getNota().getCodNota().equals(CODIGO_NOTA_ACTA_COMPLEMENTARIA)) {
                            nota.setSeleccionado(true);
                            nota.setHabilitadoCheck(true);
                        }
                    }
                }
                if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'L') {
                    for (NotasRCNDTO nota : listadoNotasDTO) {
                        if (nota.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                            nota.getNota().setDescripcionUsuario("");
                            nota.setHabilitadoText(true);
                            if(!nota.isSeleccionado())
                                nota.setSeleccionado(false);
                        }
                    }
                }
                if (registroRCN.getTipoFiliacion().getCodTipoFiliacion() == 'H') {
                    for (NotasRCNDTO nota : listadoNotasDTO) {
                        if (nota.getNota().getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                            nota.getNota().setDescripcionUsuario("FOLIO");
                            nota.setHabilitadoText(true);
                            if(!nota.isSeleccionado())
                                nota.setSeleccionado(false);
                        }
                    }
                }
            }
        }
    }

    /**
     * Graba el registro RCN y en caso de exsistir el libro de varios hace las actualizaciones correspondientes
     * 
     */
    private void grabarRegistro() {

        if (activaLibroVarios) {
            crearRegistro();
            actualizarRegistro(consultarEstados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));

        } else {
            crearRegistro();
        }
    }

    /**
     * Creacion registro RCN con todos sus datos ya obtenidos en pantalla
     */
    private void crearRegistro() {
        LOG.log(Level.INFO, "Expedir RCN  - grabar registro incio 1 {0}", super.getUserLogin());
        RequestContext context = RequestContext.getCurrentInstance();
        try {
            boolean actualizado = false;
            JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
            this.registroRCN.setFechaYHoraGrabacion(new Date());
            this.registroRCN.setUsuario(super.getUserLogin());
            this.registroRCN.setIpUsuario(super.getIpClient());
            
            if (dao.create(this.registroRCN)) {
                actualizado = this.registroRCN != null ? true : false;
                context.addCallbackParam("actualizado", actualizado);
            }
            LOG.log(Level.INFO, "Expedir RCN  - grabar registro fin 2 {0}", super.getUserLogin());
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
            LOG.log(Level.INFO, "Error creando registro {0}", e.getMessage());
        }
    }

    /**
     * Limpia los campos del declarante
     * @return Verdadero si limpia los campos del declarante
     */
    private Boolean setCamposDeclaranteToNull() {
        Boolean response = true;
        this.registroRCN.setPrimerNombreDeclarante(null);
        this.registroRCN.setSegundoNombreDeclarante(null);
        this.registroRCN.setPrimerApellidoDeclarante(null);
        this.registroRCN.setSegundoApellidoDeclarante(null);
        this.registroRCN.setParticulaDeclarante(null);
        this.bloquearDatosDenuciante = false;
        this.bloquearNumeroDenuciante = false;
        this.bloquearTipoDocDenuciante = false;

        return response;
    }

    /**
     * Función que limpia y actualiza los componentes de la vista cuando por errores de validación 
     * no se logra el adecuado update de los componentes.
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo -  2023/12/12</li>
     * </ul> 
     * @param elementos 
     * Listado de ID de elementos UIInput a actualizar
     * 
     * @since 2020-01-08. Cesar David Cañas Gamboa.
     *
     */
    protected List<UIInput> actualizarCamposVista(List<String> elementos) {
        
        final FacesContext c = FacesContext.getCurrentInstance();
        final List<UIInput> response = new ArrayList<>();

        elementos.forEach(new Consumer<String>() {
            @Override
            public void accept(String elementoId) {
                Optional
                        .ofNullable((UIInput)FacesContext.getCurrentInstance().getViewRoot().findComponent(elementoId))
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
     * Método que se encarga de actualizar los elementos asociados a los datos del incrito, forzando
     * la actualización si llega a ocurrir un error en la validación de los datos.
     * @return verdadero si actualiza los datos
     */
    private Boolean actualizarDatosInscritoEnVista() {
        this.actualizarCamposVista(Arrays.asList(
                    "formularioRCN:datosNac_particula",
                    "formularioRCN:datosNac_Sexo",
                    "formularioRCN:datosNac_numeroDocumento",
                    "formularioRCN:datosNac_primerApellido",
                    "formularioRCN:datosNac_segundoApellido",
                    "formularioRCN:datosNac_primerNombre",
                    "formularioRCN:datosNac_segundoNombre",
                    "formularioRCN:datosNac_paisNacimiento",
                    "formularioRCN:datosNac_deptoNacimiento",
                    "formularioRCN:datosNac_municipioNacimiento",
                    "formularioRCN:datosNac_corregimientoNacimiento",
                    "formularioRCN:datosNac_fechaNacimiento",
                    "formularioRCN:datosNac_horaNacimiento",
                    "formularioRCN:datosNac_grupoSanguineo",
                    "formularioRCN:datosNac_factorRh"));
        return true;
    }

    /**
     * Método que limpia la información asociada a la madre del inscrito
     * @return verdadero si se limpian todos los campos
     */
    protected Boolean limpiarDatosMadre() {
        this.registroRCN.setPrimerNombreMadre(null);
        this.registroRCN.setSegundoNombreMadre(null);
        this.registroRCN.setPrimerApellidoMadre(null);
        this.registroRCN.setSegundoApellidoMadre(null);
        this.registroRCN.setParticulaMadre(null);
        this.registroRCN.setPrimeraNacionalidadMadre(null);
        this.registroRCN.setSegundaNacionalidadMadre(null);
        fechaNacimientoMadre = null;

        return true;
    }

    /**
     * Actualizar los datos de la madre de los recuperados en ANI
     * @param dtosAni datos de la madre recuperados en ANI
     * @return verdadero si actualiza efectivamente los datos
     */
    private Boolean actualizarDatosMadre(Rcn dtosAni) {
        this.registroRCN.setPrimerNombreMadre(dtosAni.getPrimerNombreMadre());
        this.registroRCN.setSegundoNombreMadre(dtosAni.getSegundoNombreMadre());
        this.registroRCN.setPrimerApellidoMadre(dtosAni.getPrimerApellidoMadre());
        this.registroRCN.setSegundoApellidoMadre(dtosAni.getSegundoApellidoMadre());
        this.registroRCN.setParticulaMadre(dtosAni.getParticulaMadre());
        Nacionalidades nacMadre = this.nacionalidadColombiana(dtosAni.getPrimeraNacionalidadMadre(), dtosAni.getSegundaNacionalidadMadre());
        this.registroRCN.setPrimeraNacionalidadMadre(nacMadre.getPrimeraNacionalidad());
        this.registroRCN.setSegundaNacionalidadMadre(nacMadre.getSegundaNacionalidad());
        
        return true;
    }

    /**
     * Actualiza los datos del padre recuperados en ANI
     * @param dtosAni datos del padre recuperados en ANI
     * @return Verdadero si se actualizan los datos del padre
     */
    private Boolean actualizarDatosPadre(Rcn dtosAni) {
        registroRCN.setPrimerNombrePadre(dtosAni.getPrimerNombrePadre());
        registroRCN.setSegundoNombrePadre(dtosAni.getSegundoNombrePadre());
        registroRCN.setPrimerApellidoPadre(dtosAni.getPrimerApellidoPadre());
        registroRCN.setSegundoApellidoPadre(dtosAni.getSegundoApellidoPadre());
        Nacionalidades nacPadre = this.nacionalidadColombiana(
                dtosAni.getPrimeraNacionalidadPadre(),
                dtosAni.getSegundaNacionalidadPadre());
        this.registroRCN.setPrimeraNacionalidadPadre(nacPadre.getPrimeraNacionalidad());
        this.registroRCN.setSegundaNacionalidadPadre(nacPadre.getSegundaNacionalidad());
        
        return true;
    }

    /**
     * Limpia los datos del padre relacionados en el registro
     * @return Verdadero si logra limpiar los datos
     */
    protected Boolean limpiarDatosPadre() {
        this.registroRCN.setPrimerNombrePadre(null);
        this.registroRCN.setSegundoNombrePadre(null);
        this.registroRCN.setPrimerApellidoPadre(null);
        this.registroRCN.setSegundoApellidoPadre(null);
        this.registroRCN.setPrimeraNacionalidadPadre(null);
        this.registroRCN.setSegundaNacionalidadPadre(null);
        fechaNacimientoPadre = null;
        return true;
    }

    /**
     * Limpia los datos del inscrito
     * @return Veradero si logra limpiar los datos
     */
    private Boolean limpiarDatosInscrito() {
        this.registroRCN.setPrimerNombreInscrito(null);
        this.registroRCN.setSegundoNombreInscrito(null);
        this.registroRCN.setPrimerApellidoInscrito(null);
        this.registroRCN.setSegundoApellidoInscrito(null);
        this.registroRCN.setFechaNacimientoInscrito(null);
        this.registroRCN.setParticulaInscrito(null);
        this.registroRCN.setSexo(null);

        if (this.registroRCN.getGrupoSang().getGrupoSangPK() != null) {
            this.registroRCN.getGrupoSang().getGrupoSangPK().setFactorRh(null);
            this.registroRCN.getGrupoSang().getGrupoSangPK().setGrupoSang(null);
        }
        
        this.cambiosParticula[0] = null;
        this.cambiosParticula[1] = null;

        return null;
    }

    /**
     * Actualiza los datos del denunciante con la información consultada en ANI
     * @param dtosAni Datos del denunciante consultados en ANI
     * @return Verdadero si logra configurar la información del padre
     */
    private Boolean actualizarDatosDenunciante(Rcn dtosAni) {
        this.registroRCN.setPrimerNombreDeclarante(dtosAni.getPrimerNombreDeclarante());
        this.registroRCN.setSegundoNombreDeclarante(dtosAni.getSegundoNombreDeclarante());
        this.registroRCN.setPrimerApellidoDeclarante(dtosAni.getPrimerApellidoDeclarante());
        this.registroRCN.setSegundoApellidoDeclarante(dtosAni.getSegundoApellidoDeclarante());
        this.registroRCN.setParticulaDeclarante(dtosAni.getParticulaDeclarante());

        return true;
    }

    /**
     * Actualiza los datos del primer testigo consultados en ANI
     * @param dtosAni Datos del primer testigo recuperados de ANI
     * @return Verdadero si logra configurar los datos
     */
    private Boolean actualizarTestigo1(Rcn dtosAni) {
        this.registroRCN.setPrimerNombreTestigo1(dtosAni.getPrimerNombreTestigo1());
        this.registroRCN.setSegundoNombreTestigo1(dtosAni.getSegundoNombreTestigo1());
        this.registroRCN.setPrimerApellidoTestigo1(dtosAni.getPrimerApellidoTestigo1());
        this.registroRCN.setSegundoApellidoTestigo1(dtosAni.getSegundoApellidoTestigo1());
        this.registroRCN.setParticulaTestigo1(dtosAni.getParticulaTestigo1());
        return true;
    }

    /**
     * Limpia los datos del primer testigo, ejecutando despues una acción adicional
     * @param accionAdicional Objeto tipo {@code Predicate} que contiene la acción adicional a realizar
     * @return Verdadero si logra la limpieza y la acción adicional
     * @since 2019-12-14 Cesar David Cañas Gamboa
     */
    private Boolean limpiarTestigo1(Predicate<Rcn> accionAdicional){
        boolean result = false;
        if(this.limpiarTestigo1()){
            result = accionAdicional.test(this.registroRCN);
        }
        return result;
    }
    
    /**
     * Limpia los datos del primer testigo
     * @return Verdadero si logra limpiar los datos
     */
    private Boolean limpiarTestigo1() {
        this.registroRCN.setPrimerNombreTestigo1(null);
        this.registroRCN.setSegundoNombreTestigo1(null);
        this.registroRCN.setPrimerApellidoTestigo1(null);
        this.registroRCN.setSegundoApellidoTestigo1(null);
        this.registroRCN.setParticulaTestigo1(null);
        return true;
    }

    /**
     * Actualiza los datos del segundo testigo con los datos recuperados de ANI
     * @param dtosAni Datos recuperados de ANI
     * @return Verdadero si logra configurar el segundo testigo
     */
    private Boolean actualizarTestigo2(Rcn dtosAni) {
        this.registroRCN.setPrimerNombreTestigo2(dtosAni.getPrimerNombreTestigo2());
        this.registroRCN.setSegundoNombreTestigo2(dtosAni.getSegundoNombreTestigo2());
        this.registroRCN.setPrimerApellidoTestigo2(dtosAni.getPrimerApellidoTestigo2());
        this.registroRCN.setSegundoApellidoTestigo2(dtosAni.getSegundoApellidoTestigo2());
        this.registroRCN.setParticulaTestigo2(dtosAni.getParticulaTestigo2());
        return true;
    }

    /**
     * Limpia los datos del segundo testigo, ejecutando despues una acción adicional
     * @param accionAdicional Objeto tipo {@code Predicate} que contiene la acción adicional a realizar
     * @return Verdadero si logra la limpieza y la acción adicional
     * @since 2019-12-14 Cesar David Cañas Gamboa
     */
    private Boolean limpiarTestigo2(Predicate<Rcn> accionAdicional){
        boolean result = false;
        if(this.limpiarTestigo2()){
            result = accionAdicional.test(this.registroRCN);
        }
        return result;
    }
    
    /**
     * Limpia los datos del segundo testigo
     * @return Verdadero si logra limpiar los datos del segundo testigo
     */
    private Boolean limpiarTestigo2() {
        this.registroRCN.setPrimerNombreTestigo2(null);
        this.registroRCN.setSegundoNombreTestigo2(null);
        this.registroRCN.setPrimerApellidoTestigo2(null);
        this.registroRCN.setSegundoApellidoTestigo2(null);
        this.registroRCN.setParticulaTestigo2(null);
        return true;
    }

    /**
     * Limpia los datos del declarante
     * @return Verdadero si logra limpiar los datos del declarante
     */
    private Boolean limpiarDatosDeclarante() {
        registroRCN.setClaseDocIdentidadDeclarante(null);
        registroRCN.setNumDocIdentidadDeclarante(null);
        registroRCN.setPrimerApellidoDeclarante(null);
        registroRCN.setParticulaDeclarante("0");
        registroRCN.setSegundoApellidoDeclarante(null);
        registroRCN.setPrimerNombreDeclarante(null);
        registroRCN.setSegundoNombreDeclarante(null);
        registroRCN.setTipoDeclarante(null);
        registroRCN.setTipoDeclaranteJuridico(null);
         
       return true;
    }

    /**
     * Verifica si se debe mostrar el input natural juridico al realizar el cambio de
     * valor en el campo
     * 
     * @param e evento ejecutado en pantalla
     * @return  True si debe mostrarlo False si no.
     */
    private Boolean ejecutarMostrarNaturalJuridico(ValueChangeEvent e) {
        Boolean response = true;
        if(e.getOldValue() != null){
            if(e.getOldValue() instanceof String){
                response = !((Character)e.getNewValue()).equals(((String)e.getOldValue()).charAt(0));
            }else if(e.getOldValue() instanceof Character){
                response = !((Character)e.getNewValue()).equals(e.getOldValue());
            }
        }
        return response;
    }

    /**
     * Método que se encarga de configurar las notas en función del tipo de filiación del inscrito.
     * Cuando cambia el valor del tipo de filiación, se borran los datos de las notas que dependian de la selección
     * anterior y se conservan los demás
     * @param nuevo tipo de filiación previamente seleccionado
     * @param anterior tipo de filiación actualemnte seleccionado
     * @return verdadero si se configuran las notas
     */
    private Boolean configurarOpcionesNotas(TipoFiliacion nuevo, TipoFiliacion anterior) {

        final Character nuevoTipo = nuevo.getCodTipoFiliacion();

        this.libroVariosDTO.setActivaLibroVarios(nuevoTipo.equals('R'));

        return Optional
                .ofNullable(anterior)
                .map(new Function<TipoFiliacion, Boolean>() {
                    @Override
                    public Boolean apply(TipoFiliacion anteriorTipo) {
                        Integer selector = null;
                        if(anteriorTipo.getCodTipoFiliacion().equals('R')){
                            selector = CODIGO_NOTA_LIBRO_VARIOS;
                            setActivaLibroVarios(false);

                        }else if(anteriorTipo.getCodTipoFiliacion().equals('E')){
                            selector = CODIGO_NOTA_ACTA_COMPLEMENTARIA;
                        }

                        ManageBeanRCN.this.resetearConfiguracionListadoNotas(selector);
                        return true;
                    }
                }).orElse(false);
    }

    /**
     * Método que limpia las notas, dependiendo del selector usado
     * @param selector ID del listado de notas que debe ser reseteado
     */
    private void resetearConfiguracionListadoNotas(final Integer selector) {
        Optional
                .ofNullable(listadoNotasDTO)
                .map(new Function<List<NotasRCNDTO>, Stream<NotasRCNDTO>>() {
                    @Override
                    public Stream<NotasRCNDTO> apply(List<NotasRCNDTO> listado) {
                        return listado.stream();
                    }
                })
                .orElse(Stream.empty())
                .filter(new Predicate<NotasRCNDTO>() {
                    @Override
                    public boolean test(NotasRCNDTO nota) {
                        return nota.getNota().getCodNota().equals(selector);
                    }
                })
                .forEach(new Consumer<NotasRCNDTO>() {
                    @Override
                    public void accept(NotasRCNDTO nota) {
                        nota.setSeleccionado(false);
                        nota.getNota().setDescripcionUsuario(null);
                        nota.setHabilitadoCheck(false);
                    }
                });
}

    /**
     * Evalua si se debe limpiar el tipo de documento antecedente dependiendo de si el item seleccionado es TESTIGOS 
     * y el tipo de denunciante es jurídico
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     * @param tipoDocAntecedente Tipo de documento antecedente seleccionado
     * @return Veradero si debe limpiar el tipo de documento antecedente
     */
    protected Boolean limpiarTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        return Optional
                    .ofNullable(tipoDocAntecedente)
                    .map(new Function<TipoDocAntecedente, Boolean>() {
                        @Override
                        public Boolean apply(TipoDocAntecedente doc) {
                            Boolean response = false;
                            if(denuncianteJuridico && doc.getCodTipoDocAntecedente().equals("TE")){
                                registroRCN.setTipoDocAntecedente(null);
                                response = true;
                            }
                            return response;
                        }
                    }).orElse(false);
    }

    /**
     * Valida si los apellidos de los padres coinciden con los apellidos del inscrito
     * @param registroRCN Registro RCN
     * @return verdadero si coinciden los apellidos
     * @since 2020-01-27. Cesar David Cañas Gamboa
     */
    private Boolean isValidoApellidosPadreYMadre(Rcn registroRCN) {
        
        Boolean response = false;
        String primerApellidoInscrito = registroRCN.getPrimerApellidoInscrito();
        String segundoApellidoInscrito = registroRCN.getSegundoApellidoInscrito();
        String apellidoPadre = registroRCN.getPrimerApellidoPadre();
        String apellidoMadre = registroRCN.getPrimerApellidoMadre();

        if(!this.bloquearInformacionInscrito && this.mostrarBotonIntercambiarApellidos){
            response = (apellidoPadre.equals(primerApellidoInscrito) || apellidoPadre.equals(segundoApellidoInscrito))
                    && (apellidoMadre.equals(primerApellidoInscrito) || apellidoMadre.equals(segundoApellidoInscrito));
        }else{
            response = primerApellidoInscrito.equals(apellidoPadre) && segundoApellidoInscrito.equals(apellidoMadre);
        }

        return response;
    }

    /**
     * Limpia los datos del denunciante
     * @return Verdadero si logra hacer la eliminación
     * 
     * @Since 2020-01-30. Cesar David Cañas Gamboa
     * 
     * <p>Modificación</p>
     * <p>HU-91 Se modifica el llamado de actualización de los campos en la visual.</p>
     * <p>Autor: David Santana - 28/11/2023.</p>
     */
    private Boolean limpiarDenunciante() {
        Boolean response = false;
        this.setUsarDatosPadres(USAR_DATOS_OTRO);
        this.denuncianteJuridico = false;
        this.denuncianteNatural = false;
        this.mostrarUsoDatosPadres = false;
        //HU-91 Inicio
        actualizarElementosDeclarante();
        //HU-91 Fin
        response = this.limpiarDatosDeclarante();
        
        return response;
    }

    /**
     * Actualiza los datos del denunciante cuando se tienen datos del declarante y se se vuelve a páginas anteriores
     * @return Verdadero si se logra la adecuada configuración del declarante
     * 
     * @Since 2020-01-30. Cesar David Cañas Gamboa
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     */
    protected Boolean actualizarDatosDenunciante() {
        Boolean response = false;
        Rcn rcn = this.registroRCN;
        String numeroDoc = null;
        ClaseDoc claseDoc = null;

        if(rcn.getTipoDeclarante() != null && rcn.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL)){
            this.actualizarCamposVista(Arrays.asList(
                    "formularioRCN:denuncNat_particula",
                    "formularioRCN:denuncNat_claseDocIdent"));
            if(this.getUsarDatosPadres() != null && !this.getUsarDatosPadres().equals(USAR_DATOS_OTRO)){
                if(this.getUsarDatosPadres().equals(USAR_DATOS_PADRE) || this.getUsarDatosPadres().equals(USAR_DATOS_MADRE)){
                    this.configurarDeclaranteComoParental();
                }

                Boolean esColombiano = this.tieneNacionalidadColombiana(this.registroRCN.getClaseDocIdentidadDeclarante());
                if(esColombiano){
                    cargarDatosAni("denunciante");
                    this.configurarDeclaranteComoParental();
                }        

                Boolean actualizacionValida = !esColombiano || this.denuncianteValido;

                if(actualizacionValida){
                    this.configurarDeclaranteComoParental();
                }else{
                    this.limpiarDenunciante();
                    FacesContext context = FacesContext.getCurrentInstance();
                    Iterator<FacesMessage> it = context.getMessages();
                    while ( it.hasNext() ) {
                        it.next();
                        it.remove();
                    }
                }

            }else {
                if(rcn.getClaseDocIdentidadInscrito() != null 
                        && rcn.getNumeroDocIdentidadInscrito() != null 
                        && rcn.getClaseDocIdentidadDeclarante() != null
                        && rcn.getNumDocIdentidadDeclarante() != null){
                    numeroDoc = rcn.getNumeroDocIdentidadInscrito();
                    claseDoc = rcn.getClaseDocIdentidadInscrito();
                    if(!(rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.CEDULA_DE_CIUDADANIA) || !(rcn.getClaseDocIdentidadDeclarante().equals(claseDoc) && rcn.getNumDocIdentidadDeclarante().equals(numeroDoc)))){
                        this.limpiarDenunciante();
                    }
                }
            }
        }else if(rcn.getTipoDeclarante() != null && rcn.getTipoDeclarante().equals(TIPO_DECLARANTE_JURIDICO)){
            if(rcn.getReconocimientoPaterno().equals(RECONOCIMIENTO_PATERNO_SI)){
            }
        }

        return response;
    }

    /**
     * Actualiza los datos de ambos testigos cuando se diligencian valores previamente
     * con alguna informacion repetida.
     * 
     * @Since 2020-01-31. Sergio Portilla
     */
    private void actualizarDatosTestigos(String numeroDoc, ClaseDoc tipoDoc) {
        Rcn rcn = this.registroRCN;

        if(rcn.getTipoDeclarante() != null && rcn.getTipoDeclarante().equals(TIPO_DECLARANTE_NATURAL) && 
                rcn.getTipoDocAntecedente() != null && rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(TIPO_DOC_ANT_TESTIGOS)){
            this.actualizarCamposVista(Arrays.asList(
                    "formularioRCN:datosT1_particula",
                    "formularioRCN:primTest_claseDocIdent",
                    "formularioRCN:segundoTest_particula",
                    "formularioRCN:segundoTest_claseDocIdent"));

            if(tipoDoc.equals(rcn.getClaseDocIdentidadTestigo1()) && rcn.getNumDocIdentidadTestigo1() != null && numeroDoc != null && numeroDoc.equals(rcn.getNumDocIdentidadTestigo1())){
                this.limpiarTestigo1();
                rcn.setClaseDocIdentidadTestigo1(null);
                rcn.setNumDocIdentidadTestigo1(null);
                this.bloquearDatosT1 = true;
            }
            if(tipoDoc.equals(rcn.getClaseDocIdentidadTestigo2()) && rcn.getNumDocIdentidadTestigo2() != null && numeroDoc != null && numeroDoc.equals(rcn.getNumDocIdentidadTestigo2())){
                this.limpiarTestigo2();
                rcn.setClaseDocIdentidadTestigo2(null);
                rcn.setNumDocIdentidadTestigo2(null);
                this.bloquearDatosT2 = true;
            }
        }
    }

    /**
     * Valida si el denunciante es válido
     * @param numeroDocIdentidad 
     * Número de documento de identidad del denunciante
     * @param claseDocIdentidad
     * Clase de documento de identidad del denunciante
     * @return Verdadero si el denunciante cuenta con una vigencia válida
     * @since 2020-30-01. Cesar David Cañas Gamboa
     */
    private Boolean validarDenuncianteEnAni(String numeroDocIdentidad, ClaseDoc claseDocIdentidad) {
        FormularioValidaciones vigenciasValidas = null;
        final Ani registroAni;
        
        String claseDocEnValidaciones = Optional
                .ofNullable(claseDocIdentidad)
                .map(new Function<ClaseDoc, String>() {
                    @Override
                    public String apply(ClaseDoc claseDoc) {
                        return claseDoc.getClaseDoc();
                    }
                })
                .orElse(null);

        if(this.tieneNacionalidadColombiana(claseDocIdentidad) && numeroDocIdentidad != null){
            JpaGenericController<FormularioValidaciones> daoValidaciones = new JpaGenericController<>(FormularioValidaciones.class);
            vigenciasValidas = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    CtrlExpedirRCN.ITEM_RCN, "VL-D", claseDocEnValidaciones);

            registroAni = this.expedirRCNServicio.buscarDocumentoAni(numeroDocIdentidad);
        }else{
            registroAni = null;
        }

        return Optional
                .ofNullable(vigenciasValidas)
                .map(new Function<FormularioValidaciones, Stream<String>>() {
                    @Override
                    public Stream<String> apply(FormularioValidaciones vigencias) {
                        return Stream.of(vigencias.getContenido().split(","));
                    }
                })
                .orElse(Stream.empty())
                .anyMatch(new Predicate<String>() {
                    @Override
                    public boolean test(String vigencia) {
                        return vigencia.trim().equals(registroAni.getVIGId().toString());
                    }
                });
    }

    /**
     * Si la selección del campo usarDatosDe es padre o madre, actualiza esta información en el denunciante
     * @return Verdadero si actualiza el declarante como padre o madre
     */
    private Boolean configurarDeclaranteComoParental() {
        Boolean declaranteEsParental = false;
        if (USAR_DATOS_PADRE.equals(usarDatosPadres)) {
            registroRCN.setClaseDocIdentidadDeclarante(registroRCN.getClaseDocIdentidadPadre());
            registroRCN.setNumDocIdentidadDeclarante(registroRCN.getNumeroDocIdentidadPadre());
            registroRCN.setPrimerApellidoDeclarante(registroRCN.getPrimerApellidoPadre());
            registroRCN.setParticulaDeclarante(PARTICULA_SIN_PARTICULA);
            registroRCN.setSegundoApellidoDeclarante(registroRCN.getSegundoApellidoPadre());
            registroRCN.setPrimerNombreDeclarante(registroRCN.getPrimerNombrePadre());
            registroRCN.setSegundoNombreDeclarante(registroRCN.getSegundoNombrePadre());

            declaranteEsParental = true;
            this.bloquearDenuciantePadre = registroRCN.getClaseDocIdentidadDeclarante() == null;
        } else if (USAR_DATOS_MADRE.equals(usarDatosPadres)) {
            registroRCN.setClaseDocIdentidadDeclarante(registroRCN.getClaseDocIdentidadMadre());
            registroRCN.setNumDocIdentidadDeclarante(registroRCN.getNumDocIdentidadMadre());
            registroRCN.setPrimerApellidoDeclarante(registroRCN.getPrimerApellidoMadre());
            registroRCN.setSegundoApellidoDeclarante(registroRCN.getSegundoApellidoMadre());
            registroRCN.setParticulaDeclarante(registroRCN.getParticulaMadre());
            registroRCN.setPrimerNombreDeclarante(registroRCN.getPrimerNombreMadre());
            registroRCN.setSegundoNombreDeclarante(registroRCN.getSegundoNombreMadre());

            declaranteEsParental = true;
            this.bloquearDenucianteMadre = registroRCN.getClaseDocIdentidadDeclarante() == null;
        }
        
        return declaranteEsParental;
    }

    /**
     * Método para validar textos
     * @param texto String a validar
     * @return verdadero si el texto no es nulo y no es vacio
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     */
    protected Boolean textoValido(String texto) {
        return texto != null && !texto.isEmpty();
    }

    /**
     * Valida si se debe deshabilitar el botón de intercambio de apellidos
     * @param claseDocIdentidadInscrito Clase de docuemento de identidad del inscrito
     * @param primerApellidoPadre Primer apellido del padre
     * @param primerApellidoMadre Primer Apellido de la madre
     * @return Verdadero si el botón se debe deshabilitar
     */
    private Boolean isBotonIntercApellidosEnabled(ClaseDoc claseDocIdentidadInscrito, 
            String primerApellidoPadre, 
            String primerApellidoMadre,
            String numDocMadre,
            String numDocPadre,
            ClaseDoc docPadre,
            ClaseDoc docMadre) {
        Boolean response = false;
        
        if(Optional.ofNullable(claseDocIdentidadInscrito).isPresent() 
                && (!this.tieneNacionalidadColombiana(claseDocIdentidadInscrito) || claseDocIdentidadInscrito.getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION))){
            Boolean padreValido = this.isParentalValidoIntercApellidos(numDocPadre, primerApellidoPadre, docPadre);
            Boolean madreValida = this.isParentalValidoIntercApellidos(numDocMadre, primerApellidoMadre, docMadre);
            if(padreValido && madreValida){
                response = true;
            }
        }
        
        return response;
    }

    /**
     * Valida si los datos ingresados (de padre o madre) son validos para habilitar el botón de intercambio de apellidos
     * @param numDoc número de docuimento
     * @param primerApellido Primer apellido
     * @param claseDoc Clase de docuemento de identidad del implicado
     * @return Verdadero si los datos cumplen las condiciones para habilitar el campo
     */
    private Boolean isParentalValidoIntercApellidos(String numDoc, String primerApellido, ClaseDoc claseDoc) {
        Boolean response = false;
        if(Optional.ofNullable(claseDoc).isPresent() && claseDoc.getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)){
                response = this.textoValido(primerApellido);
        }else{
                response = this.textoValido(primerApellido) && this.textoValido(numDoc);
        }

        return response;
    }


    /**
     * Nested class para retornar la configuración de primera y segunda
     * nacionalidad usada en el método
     * {@link ManageBeanRCN#nacionalidadColombiana(Pais, Pais)}
     * <p>
     * @author Cesar Cañas 13-11-2019
     * </p>
     */
    public class Nacionalidades {

        private Pais primeraNacionalidad;
        private Pais segundaNacionalidad;

        /**
         * @return the primeraNacionalidad
         */
        public Pais getPrimeraNacionalidad() {
            return primeraNacionalidad;
        }

        /**
         * @param primeraNacionalidad the primeraNacionalidad to set
         */
        public void setPrimeraNacionalidad(Pais primeraNacionalidad) {
            this.primeraNacionalidad = primeraNacionalidad;
        }

        /**
         * @return the segundaNacionalidad
         */
        public Pais getSegundaNacionalidad() {
            return segundaNacionalidad;
        }

        /**
         * @param segundaNacionalidad the segundaNacionalidad to set
         */
        public void setSegundaNacionalidad(Pais segundaNacionalidad) {
            this.segundaNacionalidad = segundaNacionalidad;
        }
    }

    /**
     * Valida si entre los tipos de notas seleccionadas se ha seleccionado el
     * libro de varios en cuyo caso cambia el estado de las variables
     * activaLibroVarios= true y numeroPestanias = 8;
     */
    public void validarVistaLibroVarios() {

        this.listadoNotasDTO.stream()
                .filter(new Predicate<NotasRCNDTO>() {
                    @Override
                    public boolean test(NotasRCNDTO nota) {
                        return nota.getNota().getCodNota().compareTo(CODIGO_NOTA_LIBRO_VARIOS) == 0;
                    }
                })
                .forEach(new Consumer<NotasRCNDTO>() {
                    @Override
                    public void accept(NotasRCNDTO nota) {
                        activaLibroVarios = nota.isSeleccionado();
                        libroVariosDTO.setActivaLibroVarios(activaLibroVarios);
                        numeroPestanias = activaLibroVarios ? 8 : 7;
                    }
                });
    }

    /**
     * Método para cancelar la creación del libro de varios
     * @return verdadero si se logra cancelar y revertir el libro de varios
     */
    public Boolean cancelarCreacionLibroVarios() {
        Boolean response = false;
        if (this.registroRCN != null) {
            response = this.libroVariosService.cancelar(this.registroRCN);

            if(response) {
                this.libroVariosDTO.setProcesoFinalizado(true);
            } else {
                super.addMessage(
                        null,
                        AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema",
                        FacesMessage.SEVERITY_FATAL);
            }
        } else {
            super.addMessage(
                    null,
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.norcxcan",
                    FacesMessage.SEVERITY_ERROR);
        }

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCN:libroVarios_procesoFinalizado"));

        return response;
    }

    /**
     * Validador de campos obligatorios en el libro de varios
     *
     * @param context
     * Contexto de la aplicación
     * @param component
     * UIComponent que contiene referencia a todos los componentes de la aplicación
     * @param value
     * Valor del componente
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

        if (componenteId.equals("formularioRCN:libroVarios_claseDocumento")) {
            this.libroVariosDTO.setErrorClaseDocRegistrado(true);
        }
        
        else if (componenteId.equals("formularioRCN:libroVarios_numeroDocumentoRegistrado")) {
            this.libroVariosDTO.setErrorNumeroDocumentoRegistrado(true);
        }
        
        else if (componenteId.equals("formularioRCN:libroVarios_fechaDocumentoInscrito")) {
            this.libroVariosDTO.setErrorFechaDocumentoRegistrado(true);
        }
        
        else if (componenteId.equals("formularioRCN:libroVarios_oficinaOrigen")) {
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
     * Valida si los testigos tienen las condiciones requeridas
     * @return the true o false Se crea el metodo para validar que el usuario
     * ingreso los dos tesigos.
     * <p>
     * @author Nicolas Rodriguez 11-12-2019
     * </p>
     * <p>
     * Modificaci[on
     * </p>
     * <p>
     * @author Nicolas Rodriguez 17-01-2020
     * </p>
     * <p>
     * Se modifica el metodo para que permita realizar la validación para cuando el Tipo de Documento Antecedente, sea Testigo
     * Valide que se ingreo un tipo de documento valid.
     * </p>
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     */
    protected boolean validarTestigos() {

        boolean testigoUno = false;
        boolean testigoDos = false;
        if (registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)
                && registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)) {
            return true;
        }
        if (registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)
                && registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)
                && registroRCN.getTipoDocAntecedente().getDescripcion().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                        "exprcd.error.testigo1.claseinvalida",
                        FacesMessage.SEVERITY_ERROR, "");
            super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                        "exprcd.error.testigo2.claseinvalida",
                        FacesMessage.SEVERITY_ERROR, "");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("goToTop();");
                return false;
        }
        if (registroRCN.getNumDocIdentidadTestigo1() != null
                && registroRCN.getClaseDocIdentidadTestigo1() != null
                && !registroRCN.getClaseDocIdentidadTestigo1().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)) {
            testigoUno = true;
        }
        if (registroRCN.getNumDocIdentidadTestigo2() != null
                && registroRCN.getClaseDocIdentidadTestigo2() != null
                && !registroRCN.getClaseDocIdentidadTestigo2().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO)) {
            testigoDos = true;
        }
        if (testigoUno && testigoDos) {
            return true;
        } else {
            if (!testigoUno) {
                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                        "exprcd.error.testigo1.claseinvalida",
                        FacesMessage.SEVERITY_ERROR, "");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("goToTop();");
                return false;
            }
            if (!testigoDos) {
                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                        "exprcd.error.testigo2.claseinvalida",
                        FacesMessage.SEVERITY_ERROR, "");
                contexto = RequestContext.getCurrentInstance();
                contexto.execute("goToTop();");
                return false;
            }
        }
        return true;
    }

    /**
     * Se crea el metodo para dejar los datos del inscrito en NULL
     * <p>
     * @author Nicolas Rodriguez 11-12-2019
     * </p>
     */
    public void datosInscritoNull() {
        this.actualizarDatosInscritoEnVista();
        this.registroRCN.setNumeroDocIdentidadInscrito(null);
        this.registroRCN.setPrimerNombreInscrito(null);
        this.registroRCN.setSegundoNombreInscrito(null);
        this.registroRCN.setPrimerApellidoInscrito(null);
        this.registroRCN.setSegundoApellidoInscrito(null);
        this.registroRCN.setFechaNacimientoInscrito(null);
        this.registroRCN.setParticulaInscrito(null);
        this.registroRCN.setSexo(null);
        this.registroRCN.setNumeroDocIdentidadInscrito(null);
        bloquearDetallesNacimiento(false);
        cargarUbicacionNacimiento();
        if (this.registroRCN.getGrupoSang().getGrupoSangPK() != null) {
            this.registroRCN.getGrupoSang().getGrupoSangPK().setFactorRh(null);
            this.registroRCN.getGrupoSang().getGrupoSangPK().setGrupoSang(null);
        }
        existeRcn = false;
    }
    
     /**
     * Se crea el metodo para dejar los datos de los testigos en NULL
     * <p>
     * @author Nicolas Rodriguez 15-01-2020
     * </p>
     */
    public void datosTestigosNull() {
        ValueChangeEvent ev = new ValueChangeEvent(new UISelectItems(), buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo1)
                , buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo1));
        this.registroRCN.setClaseDocIdentidadTestigo1(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo1));
        registroRCN.setNumDocIdentidadTestigo1(null);
        registroRCN.setPrimerNombreTestigo1("");
        registroRCN.setSegundoNombreTestigo1("");
        registroRCN.setPrimerApellidoTestigo1("");
        registroRCN.setSegundoApellidoTestigo1("");
        registroRCN.setParticulaTestigo1(this.PARTICULA_SIN_PARTICULA);

        this.registroRCN.setClaseDocIdentidadTestigo2(buscarTipoDocumento(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_TESTIGO, tiposDocumentosTestigo2));
        registroRCN.setNumDocIdentidadTestigo2(null);
        registroRCN.setPrimerNombreTestigo2("");
        registroRCN.setSegundoNombreTestigo2("");
        registroRCN.setPrimerApellidoTestigo2("");
        registroRCN.setSegundoApellidoTestigo2("");
        registroRCN.setParticulaTestigo2(this.PARTICULA_SIN_PARTICULA);
    }
    
    /**
     * Si la opción seleccionada es NO, entonces sale al menú principal si la
     * opción es SI, entonces muestra un popuo
     */
    public void funcionFirmaDigital() {
        try {
            if (opcionSelecionadaFirmaDigital != null) {
                if (opcionSelecionadaFirmaDigital.equals("S")) {
                    RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();"
                            + "let modal4 = PF('dlgFirma');" +
                            "componentUtils.controlTabkey();" +
                            "modal4.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior([\"dlgFirmaAceptarButton\", \"dlgFirmaCancelarButton\"]);" +
                            "modal4.cfg.onHide = componentUtils.controlTabkey;");
                    opcionSelecionadaFirmaDigital = null;
                } else {
                    FacesContext context = FacesContext.getCurrentInstance();
                    FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                    opcionSelecionadaFirmaDigital = null;
                }
            }
        } catch (IOException ex) {
            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "Cancelar operación", ex);
        }

    }

    /**
     * Consultar el estado del registro por código
     * <p>Modificaciones:</p>
     * <ul>
     *    <li>HU-86: Se modifica de private a protected en el método para que pueda ser llamado al momento de editar Expedir RCN.</li>
     *    <li>Author: Kenne Arenas - Nitolo - 2023/12/12</li>
     * </ul>
     * @param codigoEstado Codigo del estado a buscar
     * @return Objeto tipo {@code Estados}
     */
    protected Estados consultarEstados(String codigoEstado) {
        JpaGenericController<Estados> dao = new JpaGenericController<Estados>(Estados.class);
        Estados estados = dao.find(codigoEstado);
        return estados;
    }

    /**
     * Consultar el tipo de evnto RCX
     * @param codigoTipoEventoRCx código del tipo de evento RCX
     * @return Tipo de evento consultado
     */
    private TipoEventoRCx consultarTipoEventoRCx(String codigoTipoEventoRCx) {
        JpaGenericController<TipoEventoRCx> dao = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
        TipoEventoRCx tipoEventoRCx = dao.find(codigoTipoEventoRCx);
        return tipoEventoRCx;
    }

    /**
     * Convierte en false la validacion de si existe RCN
     * 
     * <li>
     *     <ul>Modificación: se incluye validación cuando el doc del inscrito es sin información, avanzando a la siguiente pestaña. Cesar Cañas - 2020-02-07</ul>
     * </li>
     */
    public void existeRcn(){
        existeRcn = false;
        if(this.registroRCN.getClaseDocIdentidadInscrito().getClaseDoc().equals(CtrlExpedirRCN.COD_TIPO_DOCUMENTO_SIN_INFORMACION)){
            this.siguienteDesdeModal = true;
            RequestContext.getCurrentInstance().execute("controlSiguiente.siguiente()");
        }
    }

    /**
     * Método usado por un remoteCommand en la vista para guardar los datos ingresados en el formulario cuando
     * se le va a la vista anterior en el formulario. En el remoteCommand se envian los campos que deben ser actualizados
     * @param event Objeto con la información del evento
     */
    public void eventoActualizar(ActionEvent event){
        final FacesContext contexto = FacesContext.getCurrentInstance();
        final ELContext elContexto = FacesContext.getCurrentInstance().getELContext();

        Set<Entry<String, String>> parametros = FacesContext
                .getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .entrySet();

        parametros.forEach(new Consumer<Entry>() {
            @Override
            public void accept(final Entry elementoId) {
                Optional
                        .ofNullable(FacesContext.getCurrentInstance().getViewRoot().findComponent(elementoId.getKey().toString()))
                        .ifPresent(new Consumer<UIComponent>() {
                            @Override
                            public void accept(final UIComponent elemento) {
                                //elemento.setValue(null);
                                if (elemento instanceof Calendar && !elementoId.getValue().toString().isEmpty()) {
                                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                                    try {
                                        Date fecha = dateFormat.parse(elementoId.getValue().toString());
                                        ((UIInput) elemento).getValueExpression("value").setValue(FacesContext.getCurrentInstance().getELContext(), fecha);
                                    } catch (ParseException ex) {
                                        try {
                                            dateFormat = new SimpleDateFormat("HH:mm");
                                            Date fecha = dateFormat.parse(elementoId.getValue().toString());
                                            ((UIInput) elemento).getValueExpression("value").setValue(FacesContext.getCurrentInstance().getELContext(), fecha);
                                        } catch (ParseException e) {
                                            Logger.getLogger(ManageBeanRCN.class.getName()).log(Level.SEVERE, null, ex);
                                        }

                                    }
                                }else if(elemento instanceof SelectOneMenu){
                                    SelectOneMenu elementoSelect = (SelectOneMenu)elemento;
                                    if(elementoId.getValue().toString().isEmpty()){
                                        elementoSelect.setValue(null);
                                    }else{
                                        Object valorElemento = Optional
                                                .ofNullable(((SelectOneMenu)elemento).getConverter())
                                                .map(new Function<Converter, Object>() {
                                                    @Override
                                                    public Object apply(Converter c) {
                                                        return c.getAsObject(contexto, elemento, elementoId.getValue().toString());
                                                    }
                                                }).orElse(elementoId.getValue());
                                        elementoSelect.setValue(valorElemento);
                                    }
                                } else if(elemento instanceof UIInput){
                                    String valorInput = elementoId.getValue().toString().isEmpty() ? null: elementoId.getValue().toString();
                                    ((UIInput)elemento).setLocalValueSet(false);
                                    ((UIInput)elemento).setValue(valorInput);
                                    ((UIInput)elemento).updateModel(contexto);
                                }
                            }
                        });
            }
        });
    }
    
    /**
     * Actualiza los datos de los testigos cuando cambia el número de documento de identidad
     * @param event Objeto con la información del evento
     */
    public void validarOnChange(ValueChangeEvent event){  
        String numDocAnterior = (String) event.getOldValue();

        //UIInput
        ClaseDoc claseDoc = (ClaseDoc) ((SelectOneMenu) event.getComponent().getAttributes().get("claseDocumentoIdentificacion")).getValue();

        this.actualizarDatosTestigos(numDocAnterior, claseDoc);
    }
    
    /**
     * Cambia el estado de habilitación del botón de intercambio de apellidos en función de datos del registro de nacimiento
     */
    public void isBotonIntercambioApellidosEnabled(){
        this.setHabilitarBotonIntercApellidos(this.isBotonIntercApellidosEnabled(
                this.registroRCN.getClaseDocIdentidadInscrito(), 
                this.registroRCN.getPrimerApellidoPadre(),
                this.registroRCN.getPrimerApellidoMadre(),
                this.registroRCN.getNumDocIdentidadMadre(),
                this.registroRCN.getNumeroDocIdentidadPadre(),
                this.registroRCN.getClaseDocIdentidadPadre(),
                this.registroRCN.getClaseDocIdentidadMadre()));
    }

    /**
     * @return the teclaAccesoBotonSiguiente
     */
    public String getTeclaAccesoBotonSiguiente() {
        return teclaAccesoBotonSiguiente;
    }

    /**
     * @param teclaAccesoBotonSiguiente the teclaAccesoBotonSiguiente to set
     */
    public void setTeclaAccesoBotonSiguiente(String teclaAccesoBotonSiguiente) {
        this.teclaAccesoBotonSiguiente = teclaAccesoBotonSiguiente;
    }
    
    /**
     * @return the borradorRcnBean
     */
    public BorradorRcnBean getBorradorRcnBean() {
        return borradorRcnBean;
    }

    /**
     * @param borradorRcnBean the borradorRcnBean to set
     */
    public void setBorradorRcnBean(BorradorRcnBean borradorRcnBean) {
        this.borradorRcnBean = borradorRcnBean;
    }

    /**
     * @return the listadoNotas
     */
    public List<Notas> getListadoNotas() {
        return listadoNotas;
    }

    /**
     * @param listadoNotas the listadoNotas to set
     */
    public void setListadoNotas(List<Notas> listadoNotas) {
        this.listadoNotas = listadoNotas;
    }

    /**
     * @return the mostrarConfirmacionImprimirBorrador
     */
    public Boolean getMostrarConfirmacionImprimirBorrador() {
        return mostrarConfirmacionImprimirBorrador;
    }

    /**
     * @param mostrarConfirmacionImprimirBorrador the
     * mostrarConfirmacionImprimirBorrador to set
     */
    public void setMostrarConfirmacionImprimirBorrador(Boolean mostrarConfirmacionImprimirBorrador) {
        this.mostrarConfirmacionImprimirBorrador = mostrarConfirmacionImprimirBorrador;
    }

    /**
     * @return the botonSiguienteAjax
     */
    public boolean isBotonSiguienteAjax() {
        return botonSiguienteAjax;
    }

    /**
     * @return the posponerLibroVarios
     */
    public boolean isPosponerLibroVarios() {
        return posponerLibroVarios;
    }

    /**
     * @param posponerLibroVarios the posponerLibroVarios to set
     */
    public void setPosponerLibroVarios(boolean posponerLibroVarios) {
        this.posponerLibroVarios = posponerLibroVarios;
    }

    /*
     * @param botonSiguienteAjax the botonSiguienteAjax to set
     */
    public void setBotonSiguienteAjax(boolean botonSiguienteAjax) {
        this.botonSiguienteAjax = botonSiguienteAjax;
    }

    /**
     * @return the pestania
     */
    public String getPestania() {
        return pestania;
    }

    /**
     * @param pestania the pestania to set
     */
    public void setPestania(String pestania) {
        this.pestania = pestania;
    }

    /**
     * @return the rutaBorrador
     */
    public String getRutaBorrador() {
        return rutaBorrador;
    }

    /**
     * @param rutaBorrador the rutaBorrador to set
     */
    public void setRutaBorrador(String rutaBorrador) {
        this.rutaBorrador = rutaBorrador;
    }

    /**
     * @return the tipoInputNumeroDocInscrito
     */
    public String getTipoInputNumeroDocInscrito() {
        return tipoInputNumeroDocInscrito;
    }

    /**
     * @param tipoInputNumeroDocInscrito the tipoInputNumeroDocInscrito to set
     */
    public void setTipoInputNumeroDocInscrito(String tipoInputNumeroDocInscrito) {
        this.tipoInputNumeroDocInscrito = tipoInputNumeroDocInscrito;
    }

    /**
     * @return the textoBotonSiguiente
     */
    public String getTextoBotonSiguiente() {
        return textoBotonSiguiente;
    }

    /**
     * @param textoBotonSiguiente the textoBotonSiguiente to set
     */
    public void setTextoBotonSiguiente(String textoBotonSiguiente) {
        this.textoBotonSiguiente = textoBotonSiguiente;
    }

    /**
     * @return the libroVariosDTO
     */
    public LibroVariosDTO getLibroVariosDTO() {
        return this.libroVariosDTO;
    }

    /**
     * @param libroVariosDTO the libroVariosDTO to set
     */
    public void setLibroVariosDTO(LibroVariosDTO libroVariosDTO) {
        this.libroVariosDTO = libroVariosDTO;
    }
    
    /**
     *
     * @return
     */
    public String getDesJuridico() {
        return desJuridico;
    }

    /**
     *
     * @param desJuridico
     */
    public void setDesJuridico(String desJuridico) {
        this.desJuridico = desJuridico;
    }
    
    /**
     *
     * @return
     */
    public boolean isMostrarNumeroNacidoVivo() {
        return mostrarNumeroNacidoVivo;
    }

    /**
     *
     * @param mostrarNumeroNacidoVivo
     */
    public void setMostrarNumeroNacidoVivo(boolean mostrarNumeroNacidoVivo) {
        this.mostrarNumeroNacidoVivo = mostrarNumeroNacidoVivo;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDocumentopresentado() {
        return bloquearDocumentopresentado;
    }

    /**
     *
     * @param bloquearDocumentopresentado
     */
    public void setBloquearDocumentopresentado(boolean bloquearDocumentopresentado) {
        this.bloquearDocumentopresentado = bloquearDocumentopresentado;
    }

    /**
     *
     * @return
     */
    public String getOpcionSelecionadaFirmaDigital() {
        return opcionSelecionadaFirmaDigital;
    }

    /**
     *
     * @param opcionSelecionadaFirmaDigital
     */
    public void setOpcionSelecionadaFirmaDigital(String opcionSelecionadaFirmaDigital) {
        this.opcionSelecionadaFirmaDigital = opcionSelecionadaFirmaDigital;
    }

    /**
     *
     * @return
     */
    public String getMensageExisteRcn() {
        return mensageExisteRcn;
    }

    /**
     *
     * @param mensageExisteRcn
     */
    public void setMensageExisteRcn(String mensageExisteRcn) {
        this.mensageExisteRcn = mensageExisteRcn;
    }

    /**
     *
     * @return
     */
    public String getDescDocAntecedente() {
        return descDocAntecedente;
    }

    /**
     *
     * @param descDocAntecedente
     */
    public void setDescDocAntecedente(String descDocAntecedente) {
        this.descDocAntecedente = descDocAntecedente;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearClaseDocAnteseden() {
        return bloquearClaseDocAnteseden;
    }

    /**
     *
     * @param bloquearClaseDocAnteseden
     */
    public void setBloquearClaseDocAnteseden(boolean bloquearClaseDocAnteseden) {
        this.bloquearClaseDocAnteseden = bloquearClaseDocAnteseden;
    }

    /**
     *
     * @return
     */
    public String getReconfirmarMensaje() {
        return reconfirmarMensaje;
    }

    /**
     *
     * @return
     */
    public String getParticulaMensaje() {
        return particulaMensaje;
    }

    /**
     *
     * @return
     */
    public String getCancelarMensaje() {
        return cancelarMensaje;
    }
    
    /**
     *
     * @return
     */
    public boolean isRequeridoDatosPadre() {
        return requeridoDatosPadre;
    }

    /**
     *
     * @param requeridoDatosPadre
     */
    public void setRequeridoDatosPadre(boolean requeridoDatosPadre) {
        this.requeridoDatosPadre = requeridoDatosPadre;
    }

    /**
     *
     * @return
     */
    public boolean isRequeridoNumDocInscrito() {
        return requeridoNumDocInscrito;
    }

    /**
     *
     * @param requeridoNumDocInscrito
     */
    public void setRequeridoNumDocInscrito(boolean requeridoNumDocInscrito) {
        this.requeridoNumDocInscrito = requeridoNumDocInscrito;
    }

    /**
     *
     * @return
     */
    public boolean isRequeridoDatosMadre() {
        return requeridoDatosMadre;
    }

    /**
     *
     * @param requeridoDatosMadre
     */
    public void setRequeridoDatosMadre(boolean requeridoDatosMadre) {
        this.requeridoDatosMadre = requeridoDatosMadre;
    }

    /**
     *
     * @return
     */
    public int getNumeroActual() {
        return numeroActual;
    }

    /**
     *
     * @param numeroActual
     */
    public void setNumeroActual(int numeroActual) {
        this.numeroActual = numeroActual;
    }

    /**
     *
     * @return
     */
    public int getNumeroPestanias() {
        return numeroPestanias;
    }

    /**
     *
     * @param numeroPestanias
     */
    public void setNumeroPestanias(int numeroPestanias) {
        this.numeroPestanias = numeroPestanias;
    }

    /**
     *
     * @return
     */
    public boolean isMostrarUsoDatosPadres() {
        return mostrarUsoDatosPadres;
    }

    /**
     *
     * @param mostrarUsoDatosPadres
     */
    public void setMostrarUsoDatosPadres(boolean mostrarUsoDatosPadres) {
        this.mostrarUsoDatosPadres = mostrarUsoDatosPadres;
    }

    /**
     *
     * @return
     */
    public boolean isSegundoApellInscritroRequerido() {
        return segundoApellInscritroRequerido;
    }

    /**
     *
     * @param segundoApellInscritroRequerido
     */
    public void setSegundoApellInscritroRequerido(boolean segundoApellInscritroRequerido) {
        this.segundoApellInscritroRequerido = segundoApellInscritroRequerido;
    }

    /**
     *
     * @return
     */
    public boolean isSegundoApellMadreRequerido() {
        return segundoApellMadreRequerido;
    }

    /**
     *
     * @param segundoApellMadreRequerido
     */
    public void setSegundoApellMadreRequerido(boolean segundoApellMadreRequerido) {
        this.segundoApellMadreRequerido = segundoApellMadreRequerido;
    }

    /**
     *
     * @return
     */
    public boolean isSegundoApellTestigoUnoRequerido() {
        return segundoApellTestigoUnoRequerido;
    }

    /**
     *
     * @param segundoApellTestigoUnoRequerido
     */
    public void setSegundoApellTestigoUnoRequerido(boolean segundoApellTestigoUnoRequerido) {
        this.segundoApellTestigoUnoRequerido = segundoApellTestigoUnoRequerido;
    }

    /**
     *
     * @return
     */
    public boolean isSegundoApellTestigoDosRequerido() {
        return segundoApellTestigoDosRequerido;
    }

    /**
     *
     * @param segundoApellTestigoDosRequerido
     */
    public void setSegundoApellTestigoDosRequerido(boolean segundoApellTestigoDosRequerido) {
        this.segundoApellTestigoDosRequerido = segundoApellTestigoDosRequerido;
    }

    /**
     *
     * @return
     */
    public boolean isSegundoApellDeclaranteRequerido() {
        return segundoApellDeclaranteRequerido;
    }

    /**
     *
     * @param segundoApellDeclaranteRequerido
     */
    public void setSegundoApellDeclaranteRequerido(boolean segundoApellDeclaranteRequerido) {
        this.segundoApellDeclaranteRequerido = segundoApellDeclaranteRequerido;
    }

    /**
     *
     * @return
     */
    public String getUsarDatosPadres() {
        return usarDatosPadres;
    }

    /**
     *
     * @param usarDatosPadres
     */
    public void setUsarDatosPadres(String usarDatosPadres) {
        this.usarDatosPadres = usarDatosPadres;
    }

    /**
     *
     * @return
     */
    public String getImpresionExitosa() {
        return impresionExitosa;
    }

    /**
     * @param impresionExitosa
     */
    public void setImpresionExitosa(String impresionExitosa) {
        this.impresionExitosa = impresionExitosa;
    }

    /**
     * @return the tipoRegistroImpresion
     */
    public String getTipoRegistroImpresion() {
        return tipoRegistroImpresion;
    }

    /**
     * @param tipoRegistroImpresion the tipoRegistroImpresion to set
     */
    public void setTipoRegistroImpresion(String tipoRegistroImpresion) {
        this.tipoRegistroImpresion = tipoRegistroImpresion;
    }

    /**
     * @return the paramItem
     */
    public String getParamItem() {
        return paramItem;
    }

    /**
     * @param paramItem the paramItem to set
     */
    public void setParamItem(String paramItem) {
        this.paramItem = paramItem;
    }

    /**
     * @return the continuarGrabar
     */
    public Boolean getContinuarGrabar() {
        return continuarGrabar;
    }

    /**
     * @param continuarGrabar the continuarGrabar to set
     */
    public void setContinuarGrabar(Boolean continuarGrabar) {
        this.continuarGrabar = continuarGrabar;
    }
    
    /**
     *
     * @return
     */
    public List<NotasRCNDTO> getListadoNotasDTO() {
        return listadoNotasDTO;
    }

    /**
     *
     * @return
     */
    public boolean isGrabarParticula() {
        return grabarParticula;
    }
 
    /**
     *
     * @param grabarParticula
     */
    public void setGrabarParticula(boolean grabarParticula) {
        this.grabarParticula = grabarParticula;
    }
    /**
     * @return the borrador
     */
    public StreamedContent getBorrador() {
        return borrador;
    }

    /**
     * devuelve los nombres concatenados del inscrito
     * @return 
     */
    public String nombresInscrito() {
        return registroRCN.getPrimerNombreInscrito() + " " + registroRCN.getSegundoNombreInscrito() + " " + registroRCN.getPrimerApellidoInscrito() + " " + registroRCN.getSegundoApellidoInscrito();

    }

    /**
     * @param borrador the borrador to set
     */
    public void setBorrador(StreamedContent borrador) {
        this.borrador = borrador;
    }

    /**
     *
     * @param listadoNotasDTO
     */
    public void setListadoNotasDTO(List<NotasRCNDTO> listadoNotasDTO) {
        this.listadoNotasDTO = listadoNotasDTO;
    }

    /**
     *
     * @return
     */
    public String getTipoInputNumeroDocPadre() {
        return tipoInputNumeroDocPadre;
    }

    /**
     *
     * @return
     */
    public String getTipoInputNumeroDocDeclarante() {
        return tipoInputNumeroDocDeclarante;
    }

    /**
     *
     * @param tipoInputNumeroDocDeclarante
     */
    public void setTipoInputNumeroDocDeclarante(String tipoInputNumeroDocDeclarante) {
        this.tipoInputNumeroDocDeclarante = tipoInputNumeroDocDeclarante;
    }

    /**
     *
     * @param tipoInputNumeroDocPadre
     */
    public void setTipoInputNumeroDocPadre(String tipoInputNumeroDocPadre) {
        this.tipoInputNumeroDocPadre = tipoInputNumeroDocPadre;
    }

    /**
     *
     * @return
     */
    public String getTipoInputNumeroDocMadre() {
        return tipoInputNumeroDocMadre;
    }

    /**
     *
     * @param tipoInputNumeroDocMadre
     */
    public void setTipoInputNumeroDocMadre(String tipoInputNumeroDocMadre) {
        this.tipoInputNumeroDocMadre = tipoInputNumeroDocMadre;
    }

    /**
     *
     * @return
     */
    public String getTipoInputNumeroDocTestigo2() {
        return tipoInputNumeroDocTestigo2;
    }

    /**
     *
     * @param tipoInputNumeroDocTestigo2
     */
    public void setTipoInputNumeroDocTestigo2(String tipoInputNumeroDocTestigo2) {
        this.tipoInputNumeroDocTestigo2 = tipoInputNumeroDocTestigo2;
    }

    /**
     *
     * @return
     */
    public String getTipoInputNumeroDocTestigo1() {
        return tipoInputNumeroDocTestigo1;
    }

    /**
     *
     * @param tipoInputNumeroDocTestigo1
     */
    public void setTipoInputNumeroDocTestigo1(String tipoInputNumeroDocTestigo1) {
        this.tipoInputNumeroDocTestigo1 = tipoInputNumeroDocTestigo1;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDatosT1() {
        return bloquearDatosT1;
    }

    /**
     *
     * @param bloquearDatosT1
     */
    public void setBloquearDatosT1(boolean bloquearDatosT1) {
        this.bloquearDatosT1 = bloquearDatosT1;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDatosT2() {
        return bloquearDatosT2;
    }

    /**
     *
     * @param bloquearDatosT2
     */
    public void setBloquearDatosT2(boolean bloquearDatosT2) {
        this.bloquearDatosT2 = bloquearDatosT2;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosTestigo1() {
        return tiposDocumentosTestigo1;
    }

    /**
     *
     * @param tiposDocumentosTestigo1
     */
    public void setTiposDocumentosTestigo1(List<TipoDocRCx> tiposDocumentosTestigo1) {
        this.tiposDocumentosTestigo1 = tiposDocumentosTestigo1;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosTestigo2() {
        return tiposDocumentosTestigo2;
    }

    /**
     *
     * @param tiposDocumentosTestigo2
     */
    public void setTiposDocumentosTestigo2(List<TipoDocRCx> tiposDocumentosTestigo2) {
        this.tiposDocumentosTestigo2 = tiposDocumentosTestigo2;
    }

    /**
     *
     * @return
     */
    public List<TipoDocAntecedente> getListadoTipoDocAntecentes() {
        return listadoTipoDocAntecentes;
    }

    /**
     *
     * @param listadoTipoDocAntecentes
     */
    public void setListadoTipoDocAntecentes(List<TipoDocAntecedente> listadoTipoDocAntecentes) {
        this.listadoTipoDocAntecentes = listadoTipoDocAntecentes;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNacionalidadMadre() {
        return bloquearNacionalidadMadre;
    }

    /**
     *
     * @param bloquearNacionalidadMadre
     */
    public void setBloquearNacionalidadMadre(boolean bloquearNacionalidadMadre) {
        this.bloquearNacionalidadMadre = bloquearNacionalidadMadre;
    }

    public boolean isBloquearNacionalidad2Madre() {
        return bloquearNacionalidad2Madre;
    }

    public void setBloquearNacionalidad2Madre(boolean bloquearNacionalidad2Madre) {
        this.bloquearNacionalidad2Madre = bloquearNacionalidad2Madre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNacionalidadPadre() {
        return bloquearNacionalidadPadre;
    }

    /**
     *
     * @param bloquearNacionalidadPadre
     */
    public void setBloquearNacionalidadPadre(boolean bloquearNacionalidadPadre) {
        this.bloquearNacionalidadPadre = bloquearNacionalidadPadre;
    }

    public boolean isBloquearNacionalidad2Padre() {
        return bloquearNacionalidad2Padre;
    }

    public void setBloquearNacionalidad2Padre(boolean bloquearNacionalidad2Padre) {
        this.bloquearNacionalidad2Padre = bloquearNacionalidad2Padre;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosDenunciante() {
        return tiposDocumentosDenunciante;
    }

    /**
     *
     * @param tiposDocumentosDenunciante
     */
    public void setTiposDocumentosDenunciante(List<TipoDocRCx> tiposDocumentosDenunciante) {
        this.tiposDocumentosDenunciante = tiposDocumentosDenunciante;
    }

    /**
     *
     * @return
     */
    public List<TipoDeclaranteJuridicoRCx> getListadoDeclarantesJuridicos() {
        return listadoDeclarantesJuridicos;
    }

    /**
     *
     * @param listadoDeclarantesJuridicos
     */
    public void setListadoDeclarantesJuridicos(List<TipoDeclaranteJuridicoRCx> listadoDeclarantesJuridicos) {
        this.listadoDeclarantesJuridicos = listadoDeclarantesJuridicos;
    }

    /**
     *
     * @return
     */
    public boolean isDenuncianteNatural() {
        return denuncianteNatural;
    }

    /**
     *
     * @param denuncianteNatural
     */
    public void setDenuncianteNatural(boolean denuncianteNatural) {
        this.denuncianteNatural = denuncianteNatural;
    }

    /**
     *
     * @return
     */
    public boolean isDenuncianteJuridico() {
        return denuncianteJuridico;
    }

    /**
     *
     * @param denuncianteJuridico
     */
    public void setDenuncianteJuridico(boolean denuncianteJuridico) {
        this.denuncianteJuridico = denuncianteJuridico;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosMadre() {
        return tiposDocumentosMadre;
    }

    /**
     *
     * @param tiposDocumentosMadre
     */
    public void setTiposDocumentosMadre(List<TipoDocRCx> tiposDocumentosMadre) {
        this.tiposDocumentosMadre = tiposDocumentosMadre;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosPadre() {
        return tiposDocumentosPadre;
    }

    /**
     *
     * @param tiposDocumentosPadre
     */
    public void setTiposDocumentosPadre(List<TipoDocRCx> tiposDocumentosPadre) {
        this.tiposDocumentosPadre = tiposDocumentosPadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNumeroInscrito() {
        return bloquearNumeroInscrito;
    }

    /**
     *
     * @param bloquearNumeroInscrito
     */
    public void setBloquearNumeroInscrito(boolean bloquearNumeroInscrito) {
        this.bloquearNumeroInscrito = bloquearNumeroInscrito;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearInformacionInscrito() {
        return bloquearInformacionInscrito;
    }

    /**
     *
     * @param bloquearInformacionInscrito
     */
    public void setBloquearInformacionInscrito(boolean bloquearInformacionInscrito) {
        this.bloquearInformacionInscrito = bloquearInformacionInscrito;
    }

    /**
     *
     * @return
     */
    public String getExpresionRegularSinNumeros() {
        return expresionRegularSinNumeros;
    }

    /**
     *
     * @param expresionRegularSinNumeros
     */
    public void setExpresionRegularSinNumeros(String expresionRegularSinNumeros) {
        this.expresionRegularSinNumeros = expresionRegularSinNumeros;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearFuncionarioReconocimiento() {
        return bloquearFuncionarioReconocimiento;
    }

    /**
     *
     * @param bloquearFuncionarioReconocimiento
     */
    public void setBloquearFuncionarioReconocimiento(boolean bloquearFuncionarioReconocimiento) {
        this.bloquearFuncionarioReconocimiento = bloquearFuncionarioReconocimiento;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearPaisNacimiento() {
        return bloquearPaisNacimiento;
    }

    /**
     *
     * @param bloquearPaisNacimiento
     */
    public void setBloquearPaisNacimiento(boolean bloquearPaisNacimiento) {
        this.bloquearPaisNacimiento = bloquearPaisNacimiento;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDepartamentoNacimiento() {
        return bloquearDepartamentoNacimiento;
    }

    /**
     *
     * @param bloquearDepartamentoNacimiento
     */
    public void setBloquearDepartamentoNacimiento(boolean bloquearDepartamentoNacimiento) {
        this.bloquearDepartamentoNacimiento = bloquearDepartamentoNacimiento;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearMunicipioNacimiento() {
        return bloquearMunicipioNacimiento;
    }

    /**
     *
     * @param bloquearMunicipioNacimiento
     */
    public void setBloquearMunicipioNacimiento(boolean bloquearMunicipioNacimiento) {
        this.bloquearMunicipioNacimiento = bloquearMunicipioNacimiento;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearCorregimientoNacimiento() {
        return bloquearCorregimientoNacimiento;
    }

    /**
     *
     * @param bloquearCorregimientoNacimiento
     */
    public void setBloquearCorregimientoNacimiento(boolean bloquearCorregimientoNacimiento) {
        this.bloquearCorregimientoNacimiento = bloquearCorregimientoNacimiento;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearFechaNacimiento() {
        return bloquearFechaNacimiento;
    }

    /**
     *
     * @param bloquearFechaNacimiento
     */
    public void setBloquearFechaNacimiento(boolean bloquearFechaNacimiento) {
        this.bloquearFechaNacimiento = bloquearFechaNacimiento;
    }

    /**
     *
     * @return
     */
    public boolean isUsarMadreDenunciante() {
        return usarMadreDenunciante;
    }

    /**
     *
     * @param usarMadreDenunciante
     */
    public void setUsarMadreDenunciante(boolean usarMadreDenunciante) {
        this.usarMadreDenunciante = usarMadreDenunciante;
    }

    /**
     *
     * @return
     */
    public boolean isUsarPadreDenunciante() {
        return usarPadreDenunciante;
    }

    /**
     *
     * @param usarPadreDenunciante
     */
    public void setUsarPadreDenunciante(boolean usarPadreDenunciante) {
        this.usarPadreDenunciante = usarPadreDenunciante;
    }

    /**
     *
     * @return
     */
    public boolean isBloqueoReconocimientoPaterno() {
        return bloqueoReconocimientoPaterno;
    }

    /**
     *
     * @param bloqueoReconocimientoPaterno
     */
    public void setBloqueoReconocimientoPaterno(boolean bloqueoReconocimientoPaterno) {
        this.bloqueoReconocimientoPaterno = bloqueoReconocimientoPaterno;
    }

    /**
     *
     * @return
     */
    public boolean isMostrarBotonIntercambiarApellidos() {
        return mostrarBotonIntercambiarApellidos;
    }

    /**
     *
     * @param mostrarBotonIntercambiarApellidos
     */
    public void setMostrarBotonIntercambiarApellidos(boolean mostrarBotonIntercambiarApellidos) {
        this.mostrarBotonIntercambiarApellidos = mostrarBotonIntercambiarApellidos;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNumDocumentoMadre() {
        return bloquearNumDocumentoMadre;
    }

    /**
     *
     * @param bloquearNumDocumentoMadre
     */
    public void setBloquearNumDocumentoMadre(boolean bloquearNumDocumentoMadre) {
        this.bloquearNumDocumentoMadre = bloquearNumDocumentoMadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNombresMadre() {
        return bloquearNombresMadre;
    }

    /**
     *
     * @param bloquearNombresMadre
     */
    public void setBloquearNombresMadre(boolean bloquearNombresMadre) {
        this.bloquearNombresMadre = bloquearNombresMadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNumDocumentoPadre() {
        return bloquearNumDocumentoPadre;
    }

    /**
     *
     * @param bloquearNumDocumentoPadre
     */
    public void setBloquearNumDocumentoPadre(boolean bloquearNumDocumentoPadre) {
        this.bloquearNumDocumentoPadre = bloquearNumDocumentoPadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNombresPadre() {
        return bloquearNombresPadre;
    }

    /**
     *
     * @param bloquearNombresPadre
     */
    public void setBloquearNombresPadre(boolean bloquearNombresPadre) {
        this.bloquearNombresPadre = bloquearNombresPadre;
    }

    /**
     *
     * @return
     */
    public boolean isRequeridoFactorRh() {
        return requeridoFactorRh;
    }

    /**
     *
     * @param requeridoFactorRh
     */
    public void setRequeridoFactorRh(boolean requeridoFactorRh) {
        this.requeridoFactorRh = requeridoFactorRh;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDatosDenuciante() {
        return bloquearDatosDenuciante;
    }

    /**
     *
     * @param bloquearDatosDenuciante
     */
    public void setBloquearDatosDenuciante(boolean bloquearDatosDenuciante) {
        this.bloquearDatosDenuciante = bloquearDatosDenuciante;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDenuciantePadre() {
        return bloquearDenuciantePadre;
    }

    /**
     *
     * @param bloquearDenuciantePadre
     */
    public void setBloquearDenuciantePadre(boolean bloquearDenuciantePadre) {
        this.bloquearDenuciantePadre = bloquearDenuciantePadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearDenucianteMadre() {
        return bloquearDenucianteMadre;
    }

    /**
     *
     * @param bloquearDenucianteMadre
     */
    public void setBloquearDenucianteMadre(boolean bloquearDenucianteMadre) {
        this.bloquearDenucianteMadre = bloquearDenucianteMadre;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearNumeroDenuciante() {
        return bloquearNumeroDenuciante;
    }

    /**
     *
     * @param bloquearNumeroDenuciante
     */
    public void setBloquearNumeroDenuciante(boolean bloquearNumeroDenuciante) {
        this.bloquearNumeroDenuciante = bloquearNumeroDenuciante;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearTipoDocDenuciante() {
        return bloquearTipoDocDenuciante;
    }

    /**
     *
     * @param bloquearTipoDocDenuciante
     */
    public void setBloquearTipoDocDenuciante(boolean bloquearTipoDocDenuciante) {
        this.bloquearTipoDocDenuciante = bloquearTipoDocDenuciante;
    }

    /**
     *
     * @return
     */
    public boolean isBloquearTestigos() {
        return bloquearTestigos;
    }

    /**
     *
     * @param bloquearTestigos
     */
    public void setBloquearTestigos(boolean bloquearTestigos) {
        this.bloquearTestigos = bloquearTestigos;
    }
    
    /**
     *
     * @param listadoTipoFilacion
     */
    public void setListadoTipoFilacion(List<TipoFiliacion> listadoTipoFilacion) {
        this.listadoTipoFilacion = listadoTipoFilacion;
    }
    
    /**
     *
     * @param listadoGrupoSanguineo
     */
    public void setListadoGrupoSanguineo(List<GrupoSang> listadoGrupoSanguineo) {
        this.listadoGrupoSanguineo = listadoGrupoSanguineo;
    }
    
    /**
     *
     * @param listadoFactorSanguineo
     */
    public void setListadoFactorSanguineo(List<GrupoSang> listadoFactorSanguineo) {
        this.listadoFactorSanguineo = listadoFactorSanguineo;
    }

    /**
     *
     * @return
     */
    public List<Correg> getListadoCorregimiento() {
        return listadoCorregimiento;
    }

    /**
     *
     * @param listadoCorregimiento
     */
    public void setListadoCorregimiento(List<Correg> listadoCorregimiento) {
        this.listadoCorregimiento = listadoCorregimiento;
    }

    /**
     *
     * @return
     */
    public List<Mpio> getListadoMunicipios() {
        return listadoMunicipios;
    }

    /**
     *
     * @param listadoMunicipios
     */
    public void setListadoMunicipios(List<Mpio> listadoMunicipios) {
        this.listadoMunicipios = listadoMunicipios;
    }

    /**
     *
     * @return
     */
    public Rcn getRegistroRCN() {

        return registroRCN;
    }

    /**
     *
     * @param registroRCN
     */
    public void setRegistroRCN(Rcn registroRCN) {
        this.registroRCN = registroRCN;
    }

    /**
     *
     * @return
     */
    public List<Depto> getListadoDepartamentos() {
        return listadoDepartamentos;
    }

    /**
     *
     * @param listadoDepartamentos
     */
    public void setListadoDepartamentos(List<Depto> listadoDepartamentos) {
        this.listadoDepartamentos = listadoDepartamentos;
    }

    /**
     *
     * @return
     */
    public List<Pais> getListadoPaises() {
        return this.listadoPais;
    }

    /**
     *
     * @param paises
     */
    public void setListadoPaises(List<Pais> paises) {
        this.listadoPais = paises;
    }
    
    /**
     *
     * @return
     */
    public OficinaCompletoDTO getDatosOficina() {
        return datosOficina;
    }

    /**
     *
     * @param datosOficina
     */
    public void setDatosOficina(OficinaCompletoDTO datosOficina) {
        this.datosOficina = datosOficina;
    }

    /**
     *
     * @return
     */
    public List<TipoDocRCx> getTiposDocumentosInscrito() {
        return tiposDocumentosInscrito;
    }

    /**
     *
     * @param tiposDocumentosInscrito
     */
    public void setTiposDocumentosInscrito(List<TipoDocRCx> tiposDocumentosInscrito) {
        this.tiposDocumentosInscrito = tiposDocumentosInscrito;
    }
    
    /**
     * @return the activaLibroVarios
     */
    public boolean isActivaLibroVarios() {
        return activaLibroVarios;
    }

    /**
     * @param activaLibroVarios the activaLibroVarios to set
     */
    public void setActivaLibroVarios(boolean activaLibroVarios) {
        this.activaLibroVarios = activaLibroVarios;
    }
    
    /**
     * @return the cambiosParticula
     */
    public String[] getCambiosParticula() {
        return cambiosParticula;
    }
    
    /**
     * @return the habilitarBotonIntercApellidos
     */
    public Boolean getHabilitarBotonIntercApellidos() {
        return habilitarBotonIntercApellidos;
    }

    /**
     * @param habilitarBotonIntercApellidos the habilitarBotonIntercApellidos to set
     */
    public void setHabilitarBotonIntercApellidos(Boolean habilitarBotonIntercApellidos) {
        this.habilitarBotonIntercApellidos = habilitarBotonIntercApellidos;
    }
    
    /**
     * @return the managedBeanRcnListas
     */
    public ManagedBeanRcnListas getManagedBeanRcnListas() {
        return managedBeanRcnListas;
    }

    /**
     * @param managedBeanRcnListas the managedBeanRcnListas to set
     */
    public void setManagedBeanRcnListas(ManagedBeanRcnListas managedBeanRcnListas) {
        this.managedBeanRcnListas = managedBeanRcnListas;
    }
    /**
     * Establece si la acción del siguiente viene desde el modal.
     * <p> Creado por la HU-86 </p> 
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return siguienteDesdeModal Valida si la acción del siguiente viene desde el modal idMensageExisteRcn.
     */
    public Boolean getSiguienteDesdeModal() {
        return siguienteDesdeModal;
    }
    /**
     * Establece si la acción del siguiente viene desde el modal.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param siguienteDesdeModal Valor que indica si la acción del siguiente viene desde el modal. 
     */
    public void setSiguienteDesdeModal(Boolean siguienteDesdeModal) {
        this.siguienteDesdeModal = siguienteDesdeModal;
    }
    /**
     * Verifica si existe Rcn.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return true si existe Rcn, false en caso contrario.
     */
    public boolean isExisteRcn() {
        return existeRcn;
    }
    /**
     * Establece si existe Rcn.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param existeRcn Valor que indica si existe Rcn.
     */
    public void setExisteRcn(boolean existeRcn) {
        this.existeRcn = existeRcn;
    }
    /**
     * Obtiene el servicio de expedición de RCN.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return Objeto CtrlExpedirRCN que representa el servicio de expedición de RCN.
     */
    public CtrlExpedirRCN getExpedirRCNServicio() {
        return expedirRCNServicio;
    }
    /**
     * Establece el servicio de expedición de RCN.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param expedirRCNServicio Objeto CtrlExpedirRCN que representa el servicio de expedición de RCN.
     */
    public void setExpedirRCNServicio(CtrlExpedirRCN expedirRCNServicio) {
        this.expedirRCNServicio = expedirRCNServicio;
    }
    /**
     * Establece el mensaje de cancelación.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param cancelarMensaje Mensaje de cancelación a establecer.
     */
    public void setCancelarMensaje(String cancelarMensaje) {
        this.cancelarMensaje = cancelarMensaje;
    }
    /**
     * Obtiene los elementos del formulario.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return Lista de listas de cadenas que representan los elementos del formulario.
     */
    public List<List<String>> getElementosFormulario() {
        return elementosFormulario;
    }
    /**
     * Establece los elementos del formulario.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param elementosFormulario Lista de listas de cadenas que representan los elementos del formulario.
     */
    public void setElementosFormulario(List<List<String>> elementosFormulario) {
        this.elementosFormulario = elementosFormulario;
    }
    /**
     * Obtiene el texto de continuar, grabar y guardar.
     * <p> Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return Texto de continuar, grabar y guardar.
     */
    public String getCONTINUAR_GRAB_GUARDAR_TEXTO() {
        return CONTINUAR_GRAB_GUARDAR_TEXTO;
    }
    /**
     * Obtiene el servicio de libro varios.
     * <p>Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @return Objeto LibroVariosService que representa el servicio de libro varios.
     */
    public LibroVariosService getLibroVariosService() {
        return libroVariosService;
    }
    /**
     * Establece el servicio de libro varios.
     * <p>Creado por la HU-86 </p>
     * <p>Author: Arley Arenas - Nitolo - 2023/12/12</p>
     * @param libroVariosService Objeto LibroVariosService que representa el servicio de libro varios.
     */
    public void setLibroVariosService(LibroVariosService libroVariosService) {
        this.libroVariosService = libroVariosService;
    }
    
    /**
     * @return mostrarConfirmacionImprimirBorradorEdicion.
     */
    public Boolean getMostrarConfirmacionImprimirBorradorEdicion() {
        return mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * @param mostrarConfirmacionImprimirBorradorEdicion.
     */
    public void setMostrarConfirmacionImprimirBorradorEdicion(Boolean mostrarConfirmacionImprimirBorradorEdicion) {
        this.mostrarConfirmacionImprimirBorradorEdicion = mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    public String getMensajeExisteDobleInscripcion() {
        return mensajeExisteDobleInscripcion;
    }

    public void setMensajeExisteDobleInscripcion(String mensajeExisteDobleInscripcion) {
        this.mensajeExisteDobleInscripcion = mensajeExisteDobleInscripcion;
    }
}
