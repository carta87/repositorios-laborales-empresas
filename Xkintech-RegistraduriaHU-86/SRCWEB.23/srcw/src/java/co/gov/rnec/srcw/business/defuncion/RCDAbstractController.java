/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.IRcdDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import co.gov.rnec.srcw.model.ani.Particula;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.LOG;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedProperty;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.faces.event.ValueChangeEvent;
import org.primefaces.context.RequestContext;
import java.util.ResourceBundle;
import java.util.function.Function;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import co.gov.rnec.srcw.dataaccess.dao.ParametrizacionSexoDAO;
import co.gov.rnec.srcw.model.ParametrizacionSexo;

/**
 *
 * Clase controladora abstracta para RCD.
 *
 * <p>
 * Clase controladora abstracta para gestionar el flujo de trabajo relacionado
 * con registros civiles de defunción ("RCD"),en los módulos de expedición y
 * reemplazo de Serial.
 * </p>
 * <p> Creado por la HU 85 </p>
 * 
 * @author Daniel Salguero - Nitolo - 2023/10/30.
 * @author Maria Camila Herrera - Nitolo - 2023/10/30.
 *
 */
public abstract class RCDAbstractController extends AbstractCtrl implements Serializable {

    /**
     * DTO para datosOficina.
     */
    private OficinaCompletoDTO datosOficina;

    /**
     * Búsqueda de literales desde languages.Mensajes.
     */
    protected static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    /**
     * Indica habilitación de pestaña siguiente datosdefuncion.
     */
    protected boolean continuarPestanaDatosDefuncion;

    /**
     * Instancia de mensaje de confirmación.
     */
    protected String mensajesConfirmacion;

    /**
     * Instancia de mensaje de tipo Botón.
     */
    protected boolean mensajesButton;

    /**
     * Bandera para habilitar/deshabilitar campos de sólo números.
     */
    protected boolean soloNumeroDocumentoIdentidad;

    /**
     * Contexto del Mangebean para abrir modal.
     */
    protected RequestContext contexto;

    /**
     * Objeto de presentación que representa los clases de documentos.
     */
    protected List<String> clases;

    /**
     * Objeto de presentación que representa la clase de documentos del
     * inscrito.
     */
    protected List<TipoDocRCx> claseDocumentosInscrito;

    /**
     * Instancia de Fachada de negocio para TipoDocRCx.
     */
    protected JpaGenericController<TipoDocRCx> tiposDocumentoRCD;

    /**
     * Objeto de presentación que representa el RCD (Registro Civil de
     * Defunción).
     */
    public Rcd rcdNuevo;

    /**
     * Objeto de presentación que representa el RCD original(Registro Civil de
     * Defunción).
     */
    protected Rcd rcdOld;

    /**
     * Instancia de Fachada de negocio para TipoDocAntecedenteRCx.
     */
    protected JpaGenericController<TipoAntecedenteRCx> tipoDocumentoAntecedenteFacade;

    /**
     * Objeto lista de sexo.
     */
    protected List<Sexo> sexoList;
    
    /**
     * Objeto lista de sexo auxiliar.
     */
    protected List<Sexo> sexoListAux;

    /**
     * Instancia de Fachada de negocio para Sexo.
     */
    protected JpaGenericController<Sexo> sexoFacade;

    /**
     * Objeto lista de sexo.
     */
    protected List<Particula> particulaList;

    /**
     * Instancia de Fachada de negocio para Sexo.
     */
    protected JpaGenericController<Particula> particulaFacade;

    /**
     * Instancia de Fachada de negocio para Pais.
     */
    protected JpaGenericController<Pais> paisFacade;

    /**
     * Objeto lista de Departamento.
     */
    protected List<Depto> departamentoList;

    /**
     * Instancia de Fachada de negocio para Departamento.
     */
    protected JpaGenericController<Depto> departamentoFacade;

    /**
     * Objeto lista de Municipio.
     */
    protected List<Mpio> municipioList;

    /**
     * Instancia de Fachada de negocio para Municipio.
     */
    protected JpaGenericController<Mpio> municipioFacade;

    /**
     * Objeto lista de Municipio.
     */
    protected List<Correg> corregimientoList;

    /**
     * Instancia de Fachada de negocio para Municipio.
     */
    protected JpaGenericController<Correg> corregimientoFacade;

    /**
     * Objeto de presentación que representa las oficinas de defunción.
     */
    protected List<Oficina> oficinasDefuncionList;

    /**
     * Instancia de Fachada de negocio para Oficina.
     */
    protected JpaGenericController<Oficina> oficinaFacade;

    /**
     * Objeto de presentación que representa los documentos de antecedentes.
     */
    protected List<TipoAntecedenteRCx> antecedentesDocs;

    /**
     * Lista de Notas DTO.
     */
    public List<NotasDTO> listadoNotasDTO;

    /**
     * Objeto de presentación que representa la descripción del declarante.
     */
    protected String descripcionDeclarante;

    /**
     * Objeto de presentación que representa el proceso de continuar o no a la
     * grabación.
     */
    protected Boolean continuarGrabar;
    
    /**
     * Objeto de presentación que representa el proceso de continuar o no a la
     * grabación.
     */
    protected Boolean deshabilitadoFecha;
    
    /**
     * Objeto de presentación que representa el proceso de continuar o no a la
     * grabación.
     */
    protected Boolean deshabilitadoLugar;

    /**
     * Indica si el número del documento del contrayente es editable.
     */
    protected Boolean numDocInscritoEditable;

    /**
     * Objeto de presentación que representa si se trata de declarante Natural.
     */
    boolean declaranteNatural;

    /**
     * Objeto de presentación que representa los paises.
     */
    protected List<Pais> paisList;
    /**
     * Objeto de presentación que representa los corregimientos.
     */
    protected List<Correg> corregList;

    /**
     * Objeto de presentación que representa la clase de documentos del
     * fallecido.
     */
    protected List<TipoDocRCx> claseDocumentosFallecido;

    /**
     * Objeto de presentación que representa las clases de documento para el
     * Inscrito (Fallecido).
     */
    protected Boolean verificacionSerialFecha;

    /**
     * Objeto de presentación que representa las clases de documentos para el
     * Denunciante.
     */
    protected List<TipoDocRCx> claseDocumentosDenunciante;

    /**
     * Indica si la impresión del borrador fue realizada de forma exitosa o no.
     */
    protected String impresionExitosa;

    /**
     * Variable en la cual se guardan el valor seleccionado en la pestaña de
     * imprimir borrador.
     */
    protected String opcionSelecionadaFirmaDigital;

    /**
     * Objeto que almacena la información relacionada al formulario de libro de
     * varios.
     */
    @ManagedProperty("#{libroVariosDTO}")
    protected LibroVariosDTO libroVariosDTO;

    /**
     * Objeto de presentación que representa las clases de documentos para el
     * Denunciante Jurídico.
     */
    protected List<TipoDeclaranteJuridicoRCx> claseDocumentoDenuncianteJuridico;

    /**
     * Bandera que indica que el declarante es juridico, es utilizado para
     * mostrar u ocultar campos.
     */
    protected boolean denuncianteJuridico;

    /**
     * Bandera que indica que el declarante es natural, es utilizado para
     * mostrar u ocultar campos.
     */
    protected boolean denuncianteNatural;
    
    /**
     * Bandera que indica si se debe validar o no el campo de declarante.
     */
    protected boolean validaDeclarante;

    /**
     * Objeto de presentación que representa los tipos de denunciante.
     */
    protected List<SelectItem> tipoDenunciantes;

    /**
     * Objeto de presentación que representa el tipo de Denunciante Jurídico.
     */
    protected JpaGenericController<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoFacade;

    /**
     * Objeto de presentación que representa clase de documento.
     */
    protected JpaGenericController<ClaseDoc> claseDocFacade;

    /**
     * Objeto de presentación que representa las clases de documento.
     */
    protected List<ClaseDoc> claseDocList;

    /**
     * Instancia de Fachada de negocio para Rcd.
     */
    protected JpaGenericController<Rcd> rcdFacade;

    /**
     * Dao para manejo de consultas y transacciones de la tabla Rcd.
     */
    protected IRcdDao rcdDao;

    /**
     * Instancia los atributos necesarios para que el requerimiento Expedir RCD
     * funcione.
     */
    protected final static String TIPO_REGISTRO_RCD = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Muestra el los controles de confirmación de impresión de borrador.
     */
    private Boolean mostrarConfirmacionImprimirBorrador;
	
    /**
     * Muestra el los controles de confirmación de impresión de borrador para la
     * funcionalidad de Edición de Seriales.
     * Creada por la HU-86.
     * 
     */
    private Boolean mostrarConfirmacionImprimirBorradorEdicion;

    /**
     * Variable para controlar la aparición del botón siguiente con evento AJAX,
     * usado para actualizar las pestañas del wizard.
     */
    protected boolean botonSiguienteAjax;

    /**
     * Se utiliza para mostrar el paso en el cual se encuentra el formulario.
     */
    protected int numeroActual;

    /**
     * Variable usada para mostrar el diálogo de posponer libro de varios.
     */
    protected boolean posponerLibroVarios;

    /**
     * Variable almacena link reporte PDF.
     */
    protected String linkReportePDF;

    /**
     * Identificador de tabla RCD.
     */
    protected static final long ID_TABLA_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCD"));

    /**
     * Identificador de la columna estado RCD.
     */
    protected static final long ID_COLUMNA_ESTADO_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCD"));

    /**
     * Se utliza para mostrar el total de pasos.
     */
    protected int numeroPestanias;

    /**
     * Almacena el texto del botón de siguiente.	.
     */
    protected String textoBotonSiguiente;

    /**
     * Almacena valor de la pestaña actual.
     */
    protected String pestania;

    /**
     * Valor del texto que se muestra en el botón siguiente cuando se está en la
     * pestaña de imprimir borrador.
     */
    final protected String CONTINUAR_GRAB_GUARDAR_TEXTO = rb.getString("label.boton.continuar.grabar");

    /**
     * Valor de tecla de acceso abreviado del teclado con el botón siguiente.
     */
    protected String teclaAccesoBotonSiguiente;
    
    /**
     * Numero de Documento Auxiliar.
     */
    protected boolean numDocAuxiliar;

    /**
     * Objeto de instancia de LibroVariosService.
     * Creada por la HU-86.
     */
    protected LibroVariosService libroVariosService;

    /**
     * Objeto de presentación que representa las nuevas notas para el rcD
     */
    protected List<Notas> notasNuevasList;
    
    /**
     * Objeto de presentación que representa las nuevas notas para el RCD
     * en su validación del tamaño.
     */
    protected List<Notas> notasNuevasSize;

    /**
     * Bandera para bloquear diálogos después de grabar.
     */
    protected boolean mostrarDialogosGrabacion;

    /**
     * Usuario de la sesión.
     */
    protected SgrUsuario usuarioSes;

    /**
     * Bandera que indica que el declarante es jurídico y utilizado para mostrar
     * u ocultar campos.
     */
    protected boolean declaranteJuridico;

    /**
     * Booleano para activar el libro de varios.
     */
    public boolean activaLibroVarios;

    /**
     * Booleano para gestionar el botón Posponer.
     */
    protected boolean activaBotonPosponer;

    /**
     * Booleano para activar la pestaña documento presentado, orden judicial.
     */
    protected boolean activaAutorizacionJudicial;

    /**
     * Booleano para activar la pestaña documento presentado, certificado
     * médico.
     */
    protected boolean activaCertificadoMedico;

    /**
     * Booleano para activar la pestaña documento presentado, Orden judicial.
     */
    protected boolean activaOrdenJudicial;

    /**
     * Booleano para activar la pestaña documento presentado, sentencia
     * judicial.
     */
    protected boolean activaSentenciaJudicial;

    /**
     * Booleano para activar/desactivar campos testigo uno.
     */
    protected boolean deshabilitaCamposTestigoUno;

    /**
     * Booleano para activar/desactivar campos testigo dos.
     */
    protected boolean deshabilitaCamposTestigoDos;

    /**
     * Booleano para activar/desactivar el número de identificación del Testigo
     * uno.
     */
    protected boolean deshabilitaNumeroTestigoUno;

    /**
     * Booleano para activar/desactivar el número de identificación del Testigo
     * dos.
     */
    protected boolean deshabilitaNumeroTestigoDos;

    /**
     * Variable que almacena el valor de clase de documento de Testigo.
     */
    public ClaseDoc claseDocumentoTestigo;

    /**
     * Objeto de presentación que representa las notas a ser corregidas.
     */
    protected List<Notas> notasForCorreccion;

    /**
     * Instancia de Fachada de negocio para Notas.
     */
    protected JpaGenericController<Notas> notaFacade;

    /**
     * Código de nota de libro de varios.
     */
    protected final Integer CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));
    
    /**
     * Código de nota de otro motivo de reemplazo.
     */
    protected final Integer OTRO_MOTIVO_DE_REEMPLAZO = Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_MOTIVO_DE_REEMPLAZO"));
    
     /**
     * Código de nota de corrección de clase de defunción.
     */
    protected final Integer CORRECCION_CLASE_DE_DEFUNCION = Integer.parseInt(PropertyGetter.getConfigProperty("CORRECCION_CLASE_DE_DEFUNCION"));
    
    /**
     * Código de nota de otro comentario.
     */
    protected final Integer OTRO_COMENTARIO = Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"));
    
     /**
     * Código de nota de corrección nacionalidad.
     */
    protected final Integer CORRECCION_NACIONALIDAD = Integer.parseInt(PropertyGetter.getConfigProperty("CORRECCION_NACIONALIDAD"));
    
    /**
     * Tipo de denunciante natural.
     */
    protected 
            Character TIPO_DECLARANTE_NATURAL_CHAR = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").charAt(0);

    /**
     * Tipo de declarante jurídico.
     */
    protected final Character TIPO_DECLARANTE_JURIDICO_CHAR = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0);

    /**
     * Propiedad del tipo de Declarante Natural.
     */
    protected final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");

    /**
     * Propiedad del tipo de Declarante Jurídico.
     */
    protected final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");

    /**
     * Propiedad del tipo de Documento correspondiente a cédula de ciudadanía.
     */
    protected final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    
    /**
     * Propiedad del tipo de Documento correspondiente a tarjeta de identidad.
     */
    protected final String TIPO_DOCUMENTO_TARJETA_IDENTIDAD = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");
    
    /**
     * Propiedad del tipo de Documento correspondiente a Orden Judicial.
     */
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL");

    /**
     * Propiedad del tipo de Documento correspondiente a Sentencia Judicial.
     */
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL");

    /**
     * Propiedad del tipo de Documento correspondiente a Sin Información.
     */
    protected final String TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");

    /**
     * Propiedad del tipo de evento correspondiente a Reemplazo Serial.
     */
    protected final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");

    /**
     * Propiedad del tipo de evento correspondiente a Reemplazo Serial.
     */
    protected final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /**
     * Propiedad del tipo de Registro de Defunción.
     */
    protected final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Propiedad correspondiente al implicado.
     */
    protected final String IMPLICADO_EL_IMPLICADO = PropertyGetter.getConfigProperty("IMPLICADO_EL_IMPLICADO");

    /**
     * Propiedad correspondiente al Denunciante.
     */
    protected final String IMPLICADO_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE");

    /**
     * Propiedad correspondiente al Testigo Uno.
     */
    protected final String IMPLICADO_EL_TESTIGO = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO");

    /**
     * Propiedad correspondiente al Testigo Dos.
     */
    protected final String IMPLICADO_EL_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO2");

    /**
     * Propiedad correspondiente a las inconsistencias para género.
     */
    protected final String CI_RCD_GENERO = PropertyGetter.getConfigProperty("CI_RCD_GENERO");

    /**
     * Propiedad correspondiente a las inconsistencias para el Tipo de
     * Declarante.
     */
    protected final String CI_RCD_TIPDECLARANTE = PropertyGetter.getConfigProperty("CI_RCD_TIPDECLARANTE");

    /**
     * Propiedad correspondiente a las inconsistencias para el declarante
     * Jurídico.
     */
    protected final String CI_RCD_DECLARANTEJ = PropertyGetter.getConfigProperty("CI_RCD_DECLARANTEJ");

    /**
     * Propiedad correspondiente a las inconsistencias para Clase de Documento
     * de Identidad.
     */
    protected final String CI_RCD_CLASEDOCI = PropertyGetter.getConfigProperty("CI_RCD_CLASEDOCI");

    /**
     * Propiedad correspondiente a las inconsistencias para Número de Documento
     * de identidad.
     */
    protected final String CI_RCD_NUMDOCI = PropertyGetter.getConfigProperty("CI_RCD_NUMDOCI");

    /**
     * Propiedad correspondiente a las inconsistencias para la Clase de
     * Documento del Denunciante.
     */
    protected final String CI_RCD_CLASEDOCD = PropertyGetter.getConfigProperty("CI_RCD_CLASEDOCD");

    /**
     * Propiedad correspondiente a las inconsistencias para el número de
     * documento del Denunciante.
     */
    protected final String CI_RCD_NUMDOCD = PropertyGetter.getConfigProperty("CI_RCD_NUMDOCD");

    /**
     * Propiedad correspondiente a las inconsistencias para el país de
     * defunción.
     */
    protected final String CI_RCD_PAISDEFUNCION = PropertyGetter.getConfigProperty("CI_RCD_PAISDEFUNCION");

    /**
     * Propiedad correspondiente a las inconsistencias para el Departamento de
     * defunción.
     */
    protected final String CI_RCD_DPTODEFUNCION = PropertyGetter.getConfigProperty("CI_RCD_DPTODEFUNCION");

    /**
     * Propiedad correspondiente a las inconsistencias para el Municipio de
     * defunción.
     */
    protected final String CI_RCD_MPIODFUNCION = PropertyGetter.getConfigProperty("CI_RCD_MPIODFUNCION");

    /**
     * Propiedad correspondiente a las inconsistencias para la fecha de
     * defunción.
     */
    protected final String CI_RCD_FCHDEFUNCION = PropertyGetter.getConfigProperty("CI_RCD_FCHDEFUNCION");

    /**
     * Propiedad correspondiente a las inconsistencias para el primer apellido
     * del Inscrito.
     */
    protected final String CI_RCD_APELLIDO1I = PropertyGetter.getConfigProperty("CI_RCD_APELLIDO1I");

    /**
     * Propiedad correspondiente a las inconsistencias para primer Nombre del
     * Inscrito.
     */
    protected final String CI_RCD_NOMBRE1I = PropertyGetter.getConfigProperty("CI_RCD_NOMBRE1I");

    /**
     * Propiedad correspondiente a las inconsistencias para el primer apellido
     * del Declarante.
     */
    protected final String CI_RCD_APELLIDO1D = PropertyGetter.getConfigProperty("CI_RCD_APELLIDO1D");

    /**
     * Propiedad correspondiente a las inconsistencias para primer Nombre del
     * Declarante.
     */
    protected final String CI_RCD_NOMBRE1D = PropertyGetter.getConfigProperty("CI_RCD_NOMBRE1D");

    /**
     * Propiedad correspondiente a el estado válido cero.
     */
    protected final String ESTADO_CERO = PropertyGetter.getConfigProperty("ESTADO_CERO");

    /**
     * Propiedad correspondiente a el estado válido catorce.
     */
    protected final String ESTADO_CATORCE = PropertyGetter.getConfigProperty("ESTADO_CATORCE");

    /**
     * Propiedad correspondiente a el estado válido Doce.
     */
    protected final String ESTADO_DOCE = PropertyGetter.getConfigProperty("ESTADO_DOCE");

    /**
     * Propiedad correspondiente a el estado válido Veintiuno.
     */
    protected final String ESTADO_VEINTIUNO = PropertyGetter.getConfigProperty("ESTADO_VEINTIUNO");

    /**
     * Propiedad correspondiente a el estado válido Cincuenta y Uno.
     */
    protected final String ESTADO_CINCUENTA_Y_UNO = PropertyGetter.getConfigProperty("ESTADO_CINCUENTA_Y_UNO");
    
    /**
     * Propiedad correspondiente a la exclusión de la nota adicional.
     */
    protected final String EXCLUIR_NOTA_ADICIONAL = PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL");
    
    /**
     * Propiedad correspondiente a la exclusión de las notas de certificados.
     */
    protected final String EXCLUIR_NOTAS_CERTIFICADOS_2 = PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS_2");
    
    /**
     * Propiedad correspondiente al estado grabado del registro.
     */
    protected final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    
    /**
     * Propiedad correspondiente a texto para mostrar borrador.
     */
    protected final String OTRO_TEXTO = PropertyGetter.getConfigProperty("OTRO_TEXTO");
    
    /**
     * Propiedad correspondiente a texto para mostrar borrador.
     */
    protected final String OTRO_TEXTO_MR = PropertyGetter.getConfigProperty("OTRO_TEXTO_MR");  
    
    /**
     * Propiedad correspondiente a texto de inscripción para mostrar borrador.
     */
    protected final String INSCRIPCION_TEXTO = PropertyGetter.getConfigProperty("INSCRIPCION_TEXTO");  
     
    /**
     * Objeto de presentación que representa las clases de documentos para el
     * Testigo uno.
     */
    protected List<TipoDocRCx> claseDocumentosTestigoUno;

    /**
     * Objeto de presentación que representa las clases de documentos para el
     * Testigo dos.
     */
    protected List<TipoDocRCx> claseDocumentosTestigoDos;

    /**
     * Objeto de presentación que representa las clases de documentos para el La
     * particula.
     */
    protected List<Particula> listaParticulas;

    /**
     * Objeto de presentación que representa el tamaño de la nota.
     */
    protected int sizeNota;

    /**
     * Variable en la cual se guardan los mensajes de cancelar.
     */
    public String cancelarMensaje;

    /**
     * Valor del texto que se muestra en el botón siguiente cuando se está en la
     * pestania de imprimir borrador.
     */
    final protected String SIGUIENTE_TEXTO = rb.getString("boton.siguiente");

    /**
     * Habilita y deshabilita la lista de tipo de documento Testigos.
     */
    protected boolean habilitaDeshabilitaListaClaseDocumentoTestigos;

    /**
     * Booleano para activar/desactivar el número de identificación del Testigo
     * uno.
     */
    protected boolean deshabilitaCamposRequeridosUno;

    /**
     * Booleano para activar/desactivar el número de identificación del Testigo
     * dos.
     */
    protected boolean deshabilitaCamposRequeridosDos;

    /**
     * Booleano para activar/desactivar la consulta del registro.
     */
    public boolean buscarRegistro;

    /**
     * Almacena la hora de defunción en formato String.
     */
    public String horaDefuncion;

    /**
     * Instancia de Fachada de negocio para TipoAntecedenteRCx.
     */
    protected JpaGenericController<TipoAntecedenteRCx> antecedenteRegistroCivil;

    /**
     * Almacena la fecha de inscripción con formato String.
     */
    public String fechaInscripcion;

    /**
     * Booleano que permite determinar el tipo de fecha a mostrar.
     */
    public boolean tipoFecha = false;

    /**
     * String que almacena el tipo de documento Seleccionado.
     */
    public String tipoDocSeleccionado;
    /**
     * Bandera para bloquear el método limpiar campos en edición de serial.
     * Creada por la HU-86.
     */     
    protected boolean estaEdicionSeriales;    
	 /**
     * Propiedad correspondiente a texto de implicado el inscrito.
     */
    protected final String IMPLICADO_EL_INSCRITO = PropertyGetter.getConfigProperty("IMPLICADO_EL_INSCRITO");
    /**
     * Propiedad correspondiente a texto de implicado el denunciante.
     */
    protected final String IMPLICADO_EL_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE");
    /**
     * Propiedad correspondiente a tipo de documento sin testigo.
     */
    protected final String TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    /**
     * Inicializa los atributos del control necesarios.
     *
     * @throws Exception
     */
    protected void buildController() throws Exception {
        try {
            //cargar el funcionario por defecto de la oficina
            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.departamentoFacade = new JpaGenericController<>(Depto.class);
            this.corregimientoFacade = new JpaGenericController<>(Correg.class);
            this.tiposDocumentoRCD = new JpaGenericController<>(TipoDocRCx.class);
            this.claseDocFacade = new JpaGenericController<>(ClaseDoc.class);
            this.claseDocList = this.claseDocFacade.findEntities();
            this.rcdNuevo = new Rcd();
            this.rcdOld = new Rcd();
            this.paisFacade = new JpaGenericController<>(Pais.class);
            this.municipioFacade = new JpaGenericController<>(Mpio.class);
            this.antecedenteRegistroCivil = new JpaGenericController<>(TipoAntecedenteRCx.class);
            this.paisList = paisFacade.findEntity("Pais.findAll", null);
            this.departamentoList = departamentoFacade.findEntity("Depto.findAll", null);
            this.municipioList = municipioFacade.findEntity("Mpio.findAll", null);
            this.tipoDeclaranteJuridicoFacade = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);
            this.rcdNuevo.setNombresFuncionarioAutoriza(oficina.getFuncionarioResponsable());
            //cargar el funcionario por defecto de la oficina
            this.sexoFacade = new JpaGenericController<>(Sexo.class);
            this.particulaFacade = new JpaGenericController<>(Particula.class);
            this.notaFacade = new JpaGenericController<>(Notas.class);
            this.tiposDocumentoRCD = new JpaGenericController<>(TipoDocRCx.class);
            this.rcdNuevo.setPaisDefuncion(oficina.getPais());
            this.rcdNuevo.setDeptoDefuncion(oficina.getDepto());
            this.rcdFacade = new JpaGenericController<>(Rcd.class);
            this.particulaList = particulaFacade.findEntity("Particula.findAll", null);
            this.paisList = paisFacade.findEntity("Pais.findAll", null);
            //cargar el funcionario por defecto de la oficina
            this.rcdNuevo.setNombresFuncionarioAutoriza(oficina.getFuncionarioResponsable());
            this.rcdNuevo.setFechaInscripcion(Calendar.getInstance().getTime());
            this.rcdNuevo.getApellido1Denunciante();
            this.habilitaDeshabilitaListaClaseDocumentoTestigos = false;
            this.tipoDenunciantes = new ArrayList<>();
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_JURIDICO,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.juridico")));
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_NATURAL,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.natural")));
            //Declarantes Juridicos
            JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                    = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);
            claseDocumentoDenuncianteJuridico = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                    new String[]{"tipoRC", "tipoEventoRCx"},
                    TIPO_REGISTRO_DEFUNCION,
                    TIPO_EVENTO_REEMPLAZO_SERIAL);
            this.soloNumeroDocumentoIdentidad = true;

            //Cargar el funcionario por defecto de la oficina
            this.rcdNuevo.setNombresFuncionarioAutoriza(oficina.getFuncionarioResponsable());
            this.deshabilitaCamposTestigoUno = false;
            this.deshabilitaNumeroTestigoUno = true;
            this.deshabilitaCamposTestigoDos = false;
            this.deshabilitaNumeroTestigoDos = true;
            this.deshabilitaCamposRequeridosUno = true;
            this.deshabilitaCamposRequeridosDos = true;

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
            throw ex;
        }
    }

    /**
     * Método para consultar el objeto oficina a partir de su código.
     *
     * @param codOficina codigo de la oficina a consultar.
     * @return Oficina que conicide con el codigo enviado.
     * @throws java.lang.Exception
     */
    public Oficina consultarOficina(String codOficina) throws Exception {
        try {
            JpaGenericController<Oficina> dao = new JpaGenericController<>(Oficina.class);
            Oficina datoOficina = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codOficina);

            if (datoOficina.getTipoOficina() == null) {
                Oficina oficina = dao.find(datoOficina.getCodOficina());

                return oficina;
            }
            return datoOficina;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return null;
    }

    /**
     * Carga informacion de formulario de reemplazo de registro de defunción
     *
     * @param implicado si es para el inscrito (I), el denunciante (D) o los
     * testigos (T).
     * @return boolean valor de validación.
     */
    protected boolean validacionesExpedirReemplazoRCD(String implicado) {

        if ((IMPLICADO_EL_IMPLICADO.equals(implicado))
                || (IMPLICADO_EL_TESTIGO.equals(implicado))
                || (IMPLICADO_EL_TESTIGO2.equals(implicado))) {

            if (IMPLICADO_EL_IMPLICADO.equals(implicado)) {
                if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadDenunciante() != null) {
                    if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadDenunciante())
                            && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadDenunciante())
                            && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "rercd.error.igualinscritodenunciante");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesImplicado();");
                        rcdNuevo.setNumDocIdentidadFallecido(null);
                        return false;
                    }
                }
                if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadTestigo1() != null) {
                    if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadTestigo1())
                            && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadTestigo1())
                            && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.insctestigo", 1);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesImplicado();");
                        rcdNuevo.setNumDocIdentidadFallecido(null);
                        return false;
                    }
                }
                if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadTestigo2() != null) {
                    if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadTestigo2())
                            && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadTestigo2())
                            && !rcdNuevo.getClaseDocIdentidadFallecido().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.insctestigo", 2);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesImplicado();");
                        rcdNuevo.setNumDocIdentidadFallecido(null);
                        return false;
                    }
                }
            }
            //Valida que el testigo dos sea diferente de NULL o Vacio
            if (IMPLICADO_EL_TESTIGO.equals(implicado)
                    && rcdNuevo.getNumDocIdentidadTestigo1() != null 
                    && rcdNuevo.getClaseDocIdentidadTestigo1() != null) {
                if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadTestigo1() != null) {
                    if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadTestigo1())
                            && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadTestigo1())
                            && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.insctestigo", 1);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionTestigo");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesTestigosUno();");
                        rcdNuevo.setNumDocIdentidadTestigo1(null);
                        return false;
                    }
                }
                if (rcdNuevo.getNumDocIdentidadTestigo1() != null && rcdNuevo.getNumDocIdentidadTestigo2() != null) {
                    if (rcdNuevo.getNumDocIdentidadTestigo1().equals(rcdNuevo.getNumDocIdentidadTestigo2())
                            && rcdNuevo.getClaseDocIdentidadTestigo1().equals(rcdNuevo.getClaseDocIdentidadTestigo2())
                            && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                            && !rcdNuevo.getNumDocIdentidadTestigo1().isEmpty()
                            && !rcdNuevo.getNumDocIdentidadTestigo2().isEmpty()){
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.mismostestigos");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionTestigo");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesTestigosUno();");
                        rcdNuevo.setNumDocIdentidadTestigo1(null);
                        return false;
                    }
                }
            }
            //Valida que el testigo dos sea diferente de NULL o Vacio
            if (IMPLICADO_EL_TESTIGO2.equals(implicado)
                    && rcdNuevo.getNumDocIdentidadTestigo2() != null
                    && rcdNuevo.getClaseDocIdentidadTestigo2() != null) {
                if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadTestigo2() != null) {
                    if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadTestigo2())
                            && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadTestigo2())
                            && !rcdNuevo.getClaseDocIdentidadTestigo2().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.insctestigo", 2);
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionTestigo");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesTestigosDos();");
                        rcdNuevo.setNumDocIdentidadTestigo2(null);
                        return false;
                    }
                }
                if (rcdNuevo.getNumDocIdentidadTestigo1() != null && rcdNuevo.getNumDocIdentidadTestigo2() != null) {
                    if (rcdNuevo.getNumDocIdentidadTestigo1().equals(rcdNuevo.getNumDocIdentidadTestigo2())
                            && rcdNuevo.getClaseDocIdentidadTestigo1().equals(rcdNuevo.getClaseDocIdentidadTestigo2())
                            && !rcdNuevo.getClaseDocIdentidadTestigo1().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)
                            && !rcdNuevo.getNumDocIdentidadTestigo1().isEmpty()
                            && !rcdNuevo.getNumDocIdentidadTestigo2().isEmpty()) {
                        mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                "exprcd.val.error.mismostestigos");
                        RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacionTestigo");
                        contexto = RequestContext.getCurrentInstance();
                        contexto.execute("modalValidacionesTestigosDos();");
                        rcdNuevo.setNumDocIdentidadTestigo2(null);
                        return false;
                    }
                }
            }
        }
        if ((IMPLICADO_EL_DENUNCIANTE.equals(implicado))) {
            if (rcdNuevo.getNumDocIdentidadFallecido() != null && rcdNuevo.getNumDocIdentidadDenunciante() != null) {
                if (rcdNuevo.getNumDocIdentidadFallecido().equals(rcdNuevo.getNumDocIdentidadDenunciante())
                        && rcdNuevo.getClaseDocIdentidadFallecido().equals(rcdNuevo.getClaseDocIdentidadDenunciante())
                        && !rcdNuevo.getClaseDocIdentidadDenunciante().getClaseDoc().equals(TIPO_DOCUMENTO_SIN_INFORMACION)) {
                    mensajesConfirmacion = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "rercd.error.igualinscritodenunciante");
                    RequestContext.getCurrentInstance().update("formularioRCX:idMensajesConfirmacion");
                    contexto = RequestContext.getCurrentInstance();
                    contexto.execute("modalValidacionesDenunciante();");
                    rcdNuevo.setNumDocIdentidadDenunciante(null);
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Reinicia los valores de declarante natural.
     */
    protected void resetDeclaranteNatural() {
        this.rcdNuevo.setClaseDocIdentidadDenunciante(null);
        this.rcdNuevo.setNumDocIdentidadDenunciante(null);
        this.rcdNuevo.setNombre1Denunciante(null);
        this.rcdNuevo.setNombre2Denunciante(null);
        this.rcdNuevo.setApellido1Denunciante(null);
        this.rcdNuevo.setApellido2Denunciante(null);
        actualizarVista(rcdNuevo.getNumDocIdentidadDenunciante(), rcdNuevo.getNombre1Denunciante(), rcdNuevo.getNombre2Denunciante(), rcdNuevo.getApellido1Denunciante(),
                rcdNuevo.getApellido2Denunciante(), rcdNuevo.getParticulaDenunciante(), "", IMPLICADO_EL_DENUNCIANTE);
    }

    /**
     * Reinicia los valores del Testigo uno.
     */
    public void resetTestigoUno() {
        this.rcdNuevo.setClaseDocIdentidadTestigo1((ClaseDoc) getClaseDocumentoTestigo());
        this.rcdNuevo.setNumDocIdentidadTestigo1(null);
        this.rcdNuevo.setNombre1Testigo1(null);
        this.rcdNuevo.setApellido1Testigo1(null);
        this.rcdNuevo.setNombre2Testigo1(null);
        this.rcdNuevo.setApellido2Testigo1(null);
        this.rcdNuevo.setParticulaTestigo1("0");
        actualizarVista(rcdNuevo.getNumDocIdentidadTestigo1(), rcdNuevo.getNombre1Testigo1(), rcdNuevo.getNombre2Testigo1(), rcdNuevo.getApellido1Testigo1(),
                rcdNuevo.getApellido2Testigo1(), rcdNuevo.getParticulaTestigo1(), "", IMPLICADO_EL_TESTIGO);
        if(denuncianteJuridico == false) {
        actualizarTestigoUno();
        }
    }
    
    /**
     * Reinicia los valores del Testigo dos.
     */
    public void resetTestigoDos() {
        this.rcdNuevo.setClaseDocIdentidadTestigo2((ClaseDoc) getClaseDocumentoTestigo());
//        this.deshabilitaNumeroTestigoDos = false;
//        this.deshabilitaCamposTestigoDos = true;
        this.rcdNuevo.setNumDocIdentidadTestigo2(null);
        this.rcdNuevo.setNombre1Testigo2(null);
        this.rcdNuevo.setApellido1Testigo2(null);
        this.rcdNuevo.setNombre2Testigo2(null);
        this.rcdNuevo.setApellido2Testigo2(null);
        this.rcdNuevo.setParticulaTestigo2("0");
        actualizarVista(rcdNuevo.getNumDocIdentidadTestigo2(), rcdNuevo.getNombre1Testigo2(), rcdNuevo.getNombre2Testigo2(), rcdNuevo.getApellido1Testigo2(),
                rcdNuevo.getApellido2Testigo2(), rcdNuevo.getParticulaTestigo2(), "", IMPLICADO_EL_TESTIGO2);
        if(denuncianteJuridico == false) {
        actualizarTestigoDos();
        }
    }
    
    /**
     * Método para gestionar la actualización en las vistas para el denunciante,
     * testigo Uno y testigo Dos.
     * @param numero
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param apellido2
     * @param particula
     * @param sexo
     * @param implicado
     */
    public void actualizarVista(String numero, String nombre1, String nombre2, String apellido1, String apellido2, String particula, String sexo, String implicado) {
        String numeroImplicado = (numero == null) ? "" : escapeJavaScript(numero);
        String primerNombre = (nombre1 == null) ? "" : escapeJavaScript(nombre1);
        String segundoNombre = (nombre2 == null) ? "" : escapeJavaScript(nombre2);
        String primerApellido = (apellido1 == null) ? "" : escapeJavaScript(apellido1);
        String segundoApellido = (apellido2 == null) ? "" : escapeJavaScript(apellido2);
        String particulaImplicado = (particula == null) ? "0" : escapeJavaScript(particula);
        String sexoImplicado = (sexo == null) ? "" : escapeJavaScript(sexo);
        String script = "";
        if (implicado != null) {
            if (implicado.equals(IMPLICADO_DENUNCIANTE)) {
                if (!denuncianteJuridico) {
                    script = "actualizarCamposDenunciante('" + numeroImplicado + "','" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "', '" + particulaImplicado + "', '" + sexoImplicado + "',);";
                }
            } else if (implicado.equals(IMPLICADO_EL_TESTIGO)) {
                if (!denuncianteJuridico) {
                    script = "actualizarCamposTestigoUno('" + numeroImplicado + "','" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "', '" + particulaImplicado + "', '" + sexoImplicado + "',);";
                }
            } else if (implicado.equals(IMPLICADO_EL_TESTIGO2)) {
                if (!denuncianteJuridico) {
                    script = "actualizarCamposTestigoDos('" + numeroImplicado + "','" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "', '" + particulaImplicado + "', '" + sexoImplicado + "',);";
                }
            } else if (implicado.equals(IMPLICADO_EL_IMPLICADO)) {
                script = "actualizarCamposImplicado('" + numeroImplicado + "','" + primerNombre + "', '" + segundoNombre + "','" + primerApellido + "','" + segundoApellido + "', '" + particulaImplicado + "', '" + sexoImplicado + "',);";
            }
        }
        RequestContext.getCurrentInstance().execute(script);
    }
    /**
     * Método para gestionar la actualización en la vista para el serial
     * @param serial
     */
    public void actualizarVistaSerial(String serial) {
        String serialBusqueda = (serial == null) ? "" : escapeJavaScript(serial);
        String script = "";
        script = "actualizarSerial('" + serialBusqueda + "');";
        RequestContext.getCurrentInstance().execute(script);
    }

    /**
     * Método para procesar los datos para generar script.
     */
    private String escapeJavaScript(String input) {
        return input.replace("'", "\\'");
    }

    /**
     * Inicializa la lista de tipo de documento "SIN TESTIGO" y actualiza la
     * vista.
     */
    public void actualizarTestigoUno() {
        Map<String, Object> tipoDocumentosParam = new HashMap<>();
        tipoDocumentosParam.put("claseDoc", TIPO_DOCUMENTO_SIN_TESTIGO);
        List<ClaseDoc> listClaseDocSinTestigo;
        ClaseDoc claseDocSinTestigo = null;
        try {
            listClaseDocSinTestigo = claseDocFacade.findEntity("ClaseDoc.findByClaseDoc", tipoDocumentosParam);
            claseDocSinTestigo = listClaseDocSinTestigo.get(0);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        rcdNuevo.setClaseDocIdentidadTestigo1(claseDocSinTestigo);
        actualizarVista(rcdNuevo.getNumDocIdentidadTestigo1(), rcdNuevo.getNombre1Testigo1(), rcdNuevo.getNombre2Testigo1(), rcdNuevo.getApellido1Testigo1(),
                rcdNuevo.getApellido2Testigo1(), rcdNuevo.getParticulaTestigo1(), "", IMPLICADO_EL_TESTIGO);
    }

    /**
     * Inicializa la lista de tipo de documento "SIN TESTIGO" y actualiza la
     * vista.
     */
    public void actualizarTestigoDos() {
        Map<String, Object> tipoDocumentosParam = new HashMap<>();
        tipoDocumentosParam.put("claseDoc", TIPO_DOCUMENTO_SIN_TESTIGO);
        List<ClaseDoc> listClaseDocSinTestigo;
        ClaseDoc claseDocSinTestigo = null;
        try {
            listClaseDocSinTestigo = claseDocFacade.findEntity("ClaseDoc.findByClaseDoc", tipoDocumentosParam);
            claseDocSinTestigo = listClaseDocSinTestigo.get(0);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        rcdNuevo.setClaseDocIdentidadTestigo2(claseDocSinTestigo);
        actualizarVista(rcdNuevo.getNumDocIdentidadTestigo2(), rcdNuevo.getNombre1Testigo2(), rcdNuevo.getNombre2Testigo2(), rcdNuevo.getApellido1Testigo2(),
                rcdNuevo.getApellido2Testigo2(), rcdNuevo.getParticulaTestigo2(), "", IMPLICADO_EL_TESTIGO2);
    }

    /**
     * Cargar por defecto el pais, departamento y municipio de la oficina en los
     * datos de defunción.
     */
    public void cargarUbicacionDefuncion() {
        try {
            Pais paisDefuncion = this.rcdNuevo.getPaisDefuncion();
            if (paisDefuncion != null) {
                this.rcdNuevo.setPaisDefuncion(paisDefuncion);
                if (this.rcdNuevo.getPaisDefuncion().getTieneDpto()) {
                    this.departamentoList = this.departamentoFacade.findEntity("Depto.findByColombia", null);
                } else {
                    this.departamentoList = this.departamentoFacade.findEntity("Depto.findByExterior", null);
                }
                HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
                tipoDocumentosParam.put("pais", this.rcdNuevo.getPaisDefuncion());
                tipoDocumentosParam.put("depto", this.rcdNuevo.getDeptoDefuncion());
                this.municipioList = this.municipioFacade.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener cuando cambia el valor del país de defunción
     *
     * @param e Evento de cambio de valor JSF
     */
    public void paisDefuncionValueChange(ValueChangeEvent e) {
        try {
            Object newValue = e.getNewValue();
            Pais newPais = (Pais) newValue;
            this.rcdNuevo.setPaisDefuncion(newPais);
            this.rcdNuevo.setDeptoDefuncion(null);
            this.rcdNuevo.setMpioDefuncion(null);
            if (this.rcdNuevo.getPaisDefuncion().getTieneDpto()) {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByColombia", null);
            } else {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByExterior", null);
            }
            this.municipioList = null;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para departamento de Defunción.
     *
     * @param e Evento de cambio de valor JSF
     */
    public void departamentoDefuncionValueChange(ValueChangeEvent e) {
        try {
            this.rcdNuevo.setDeptoDefuncion((Depto) e.getNewValue());
            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("pais", this.rcdNuevo.getPaisDefuncion());
            tipoDocumentosParam.put("depto", this.rcdNuevo.getDeptoDefuncion());
            this.municipioList = municipioFacade.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
            this.rcdNuevo.setMpioDefuncion(null);
            if (this.rcdNuevo.getCodOficinaRCD() != null && this.rcdNuevo.getCodOficinaRCD().getTipoOficina() != null) {
                this.loadOficinaDefuncion(this.rcdNuevo.getCodOficinaRCD().getTipoOficina());
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para municipio de Defunción
     *
     * @param e Evento de cambio de valor JSF
     */
    public void municipioDefuncionValueChange(ValueChangeEvent e) {
        try {
            this.rcdNuevo.setMpioDefuncion((Mpio) e.getNewValue());
            HashMap<String, Object> tipoDocumentosParam = new HashMap<>();
            tipoDocumentosParam.put("depto", this.rcdNuevo.getDeptoDefuncion().getCodDepto());
            tipoDocumentosParam.put("mpio", this.rcdNuevo.getMpioDefuncion().getMpio());
            this.corregimientoList = corregimientoFacade.findEntity("Correg.findByIdDeptoMpio", tipoDocumentosParam);
            this.rcdNuevo.setCorregDefuncion(null);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para Tipo Declarante.
     *
     * @param e Evento de cambio de valor.
     */
    public void tipoDeclaranteValueChange(ValueChangeEvent e) {

        if (TIPO_DECLARANTE_JURIDICO.equals(e.getNewValue().toString())) {
            this.rcdNuevo.setNumDocIdentidadDenunciante(null);
            resetDeclaranteNatural();
        } else {
            this.rcdNuevo.setTipoDeclaranteJuridico(null);
            this.descripcionDeclarante = "";
        }
    }

    /**
     * Inicializa lista de tipo de documento de testigo "SIN TESTIGO".
     */
    public void inicializaListaSinTestigo() {
        Map<String, Object> tipoDocumentosParam = new HashMap<>();
        tipoDocumentosParam.put("claseDoc", TIPO_DOCUMENTO_SIN_TESTIGO);
        List<ClaseDoc> listClaseDocSinTestigo;
        ClaseDoc claseDocSinTestigo = null;
        try {
            listClaseDocSinTestigo = claseDocFacade.findEntity("ClaseDoc.findByClaseDoc", tipoDocumentosParam);
            claseDocSinTestigo = listClaseDocSinTestigo.get(0);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        rcdNuevo.setClaseDocIdentidadTestigo1(claseDocSinTestigo);
        rcdNuevo.setClaseDocIdentidadTestigo2(claseDocSinTestigo);
    }

    /**
     * Validador de campos obligatorios en el libro de varios.
     *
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

        if (componenteId.equals("formularioRCX:libroVarios_claseDocumento")) {
            this.libroVariosDTO.setErrorClaseDocRegistrado(true);
        } else if (componenteId.equals("formularioRCX:libroVarios_numeroDocumentoRegistrado")) {
            this.libroVariosDTO.setErrorNumeroDocumentoRegistrado(true);
        } else if (componenteId.equals("formularioRCX:libroVarios_fechaDocumentoInscrito")) {
            this.libroVariosDTO.setErrorFechaDocumentoRegistrado(true);
        } else if (componenteId.equals("formularioRCX:libroVarios_oficinaOrigen")) {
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
     * Método que graba el libro de varios y actualiza el estado del registro
     * RCD.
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
                registroActualizado = this.libroVariosService.actualizarRcd(this.libroVariosDTO);
                if (registroActualizado) {
                    this.libroVariosDTO.setProcesoFinalizado(registroActualizado);
                }
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL);
            }
        }

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "formularioRCX:libroVarios_procesoFinalizado"));
    }

    /**
     * Método que configura los valores iniciales del libro de varios cuando se
     * llega a su diligenciamiento.
     *
     * @param registroRCD Registro RCD actual
     * @param libroVariosDTO Objeto que guarda la información del libro de
     * varios
     * @return Verdadero si se logra configurar el libro de varios
     */
    public Boolean configurarDatosLibroVarios(Rcd registroRCD, LibroVariosDTO libroVariosDTO) {
        libroVariosDTO.setRegistroRcd(registroRCD);
        libroVariosDTO.setDeclarante(this.libroVariosService.getNombreDeclarante(registroRCD));
        libroVariosDTO.setDocDeclarante(this.libroVariosService.getTipoDocDeclarante(registroRCD));

        //Datos de persona beneficiada
        libroVariosDTO.setNombreInscrito(this.libroVariosService.getNombreFallecido(registroRCD));
        libroVariosDTO.setUsuario(usuarioSes);
        return true;
    }

    /**
     * Obtiene el mensaje a mostrar para corrección de Documentos de Inscrito.
     *
     * @return String con información del inscrito.
     */
    public String getCorreccionDocsInscrito() {
        String ret = null;
        if (this.getRcdNuevo() != null) {
            StringBuilder stringBuilderEI = new StringBuilder();
            stringBuilderEI.append(this.getRcdNuevo().getNombre1Fallecido() != null ? this.getRcdNuevo().getNombre1Fallecido() : "");
            stringBuilderEI.append(" ");
            stringBuilderEI.append(this.getRcdNuevo().getNombre2Fallecido() != null ? this.getRcdNuevo().getNombre2Fallecido() : "");
            stringBuilderEI.append(" ");
            stringBuilderEI.append(this.getRcdNuevo().getApellido1Fallecido() != null ? this.getRcdNuevo().getApellido1Fallecido() : "");
            stringBuilderEI.append(" ");
            stringBuilderEI.append(this.getRcdNuevo().getApellido2Fallecido() != null ? this.getRcdNuevo().getApellido2Fallecido() : "");

            ret = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "exprcd.val.error.reconfirmar",
                    stringBuilderEI.toString(),
                    (this.getRcdNuevo().getClaseDocIdentidadFallecido() != null ? this.getRcdNuevo().getClaseDocIdentidadFallecido().getClaseDoc() : "")
                    + " "
                    + (this.getRcdNuevo().getNumDocIdentidadFallecido() != null ? this.getRcdNuevo().getNumDocIdentidadFallecido() : ""));
        }
        return ret;
    }
    
    /**
     * Método creado para realizar la consulta de los sexos de la tabla "ParametrizacionSexo".
     * Se llama la lista de sexos para Inscripción y Reemplazo RCD.
     * <p>Creado por la HU 74</p>
     * <p>Author: Kenne Arenas - Nitolo - 2023/05/29</p>
     * @param tipoEvento tipo de evento a consultar.
     * @param tipoRegistro tipo de registro a consultar.
     * @exception Exception
     * @return retorna lista de sexo
     */
    public List<Sexo> getListadoSexo(String tipoEvento, String tipoRegistro) throws Exception{
        ParametrizacionSexoDAO ps = new ParametrizacionSexoDAO();
        List<ParametrizacionSexo> parametrizacionSexos = ps.listaParametrizacionSexo(tipoEvento, tipoRegistro);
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
     * Resetea Clase del documento de identificación del Testigo Uno.
     */
    public void inicializaListaTestigoUno() {
        this.rcdNuevo.setClaseDocIdentidadTestigo1(getClaseDocumentoTestigo());
    }

    /**
     * Resetea Clase del documento de identificación del Testigo Dos.
     */
    public void inicializaListaTestigoDos() {
        this.rcdNuevo.setClaseDocIdentidadTestigo2(getClaseDocumentoTestigo());
    }

    /**
     * Carga oficina defuncion.
     *
     * @param tipoOficina.
     */
    private void loadOficinaDefuncion(TipoOficina tipoOficina) {
    }

    /**
     * @return datosOficina
     */
    public OficinaCompletoDTO getDatosOficina() {
        return datosOficina;
    }

    /**
     * @param datosOficina.
     */
    public void setDatosOficina(OficinaCompletoDTO datosOficina) {
        this.datosOficina = datosOficina;
    }

    /**
     * @return rcdNuevo.
     */
    public Rcd getRcdNuevo() {
        return rcdNuevo;
    }

    /**
     *
     * @param rcdNuevo.
     */
    public void setRcdNuevo(Rcd rcdNuevo) {
        this.rcdNuevo = rcdNuevo;
    }

    /**
     * @return rcdOld.
     */
    public Rcd getRcdOld() {
        return rcdOld;
    }

    /**
     * @param rcdOld.
     */
    public void setRcdOld(Rcd rcdOld) {
        this.rcdOld = rcdOld;
    }

    /**
     * @return listadoNotasDTO.
     */
    public List<NotasDTO> getListadoNotasDTO() {
        return listadoNotasDTO;
    }

    /**
     * @param listadoNotasDTO.
     */
    public void setListadoNotasDTO(List<NotasDTO> listadoNotasDTO) {
        this.listadoNotasDTO = listadoNotasDTO;
    }

    /**
     * @return claseDocumentosInscrito.
     */
    public List<TipoDocRCx> getClaseDocumentosInscrito() {
        return claseDocumentosInscrito;
    }

    /**
     * @param claseDocumentosInscrito.
     */
    public void setClaseDocumentosInscrito(List<TipoDocRCx> claseDocumentosInscrito) {
        this.claseDocumentosInscrito = claseDocumentosInscrito;
    }

    /**
     * @return claseDocList.
     */
    public List<ClaseDoc> getClaseDocList() {
        return claseDocList;
    }

    /**
     * @return numeroActual.
     */
    public int getNumeroActual() {
        return numeroActual;
    }

    /**
     * @param numeroActual.
     */
    public void setNumeroActual(int numeroActual) {
        this.numeroActual = numeroActual;
    }

    /**
     * @return numeroPestanias.
     */
    public int getNumeroPestanias() {
        return numeroPestanias;
    }

    /**
     * @param numeroPestanias.
     */
    public void setNumeroPestanias(int numeroPestanias) {
        this.numeroPestanias = numeroPestanias;
    }

    /**
     * @return textoBotonSiguiente.
     */
    public String getTextoBotonSiguiente() {
        return textoBotonSiguiente;
    }

    /**
     * @param textoBotonSiguiente.
     */
    public void setTextoBotonSiguiente(String textoBotonSiguiente) {
        this.textoBotonSiguiente = textoBotonSiguiente;
    }

    /**
     * @return pestania
     */
    public String getPestania() {
        return pestania;
    }

    /**
     * @param pestania.
     */
    public void setPestania(String pestania) {
        this.pestania = pestania;
    }

    /**
     * @return teclaAccesoBotonSiguiente.
     */
    public String getTeclaAccesoBotonSiguiente() {
        return teclaAccesoBotonSiguiente;
    }

    /**
     * @param teclaAccesoBotonSiguiente.
     */
    public void setTeclaAccesoBotonSiguiente(String teclaAccesoBotonSiguiente) {
        this.teclaAccesoBotonSiguiente = teclaAccesoBotonSiguiente;
    }

    /**
     * @return posponerLibroVarios.
     */
    public boolean isPosponerLibroVarios() {
        return posponerLibroVarios;
    }

    /**
     * @param posponerLibroVarios.
     */
    public void setPosponerLibroVarios(boolean posponerLibroVarios) {
        this.posponerLibroVarios = posponerLibroVarios;
    }

    /**
     * @return libroVariosDTO.
     */
    public LibroVariosDTO getLibroVariosDTO() {
        return this.libroVariosDTO;
    }

    /**
     * @param libroVariosDTO.
     */
    public void setLibroVariosDTO(LibroVariosDTO libroVariosDTO) {
        this.libroVariosDTO = libroVariosDTO;
    }

    /**
     * @return mostrarDialogosGrabacion.
     */
    public boolean isMostrarDialogosGrabacion() {
        return mostrarDialogosGrabacion;
    }

    /**
     * @return declaranteJuridico.
     */
    public boolean isDeclaranteJuridico() {
        return declaranteJuridico;
    }

    /**
     * @param mostrarDialogosGrabacion.
     */
    public void setMostrarDialogosGrabacion(boolean mostrarDialogosGrabacion) {
        this.mostrarDialogosGrabacion = mostrarDialogosGrabacion;
    }

    /**
     * @return impresionExitosa.
     */
    public String getImpresionExitosa() {
        return impresionExitosa;
    }

    /**
     * @param impresionExitosa.
     */
    public void setImpresionExitosa(String impresionExitosa) {
        this.impresionExitosa = impresionExitosa;
    }

    /**
     * @return opcionSelecionadaFirmaDigital.
     */
    public String getOpcionSelecionadaFirmaDigital() {
        return opcionSelecionadaFirmaDigital;
    }

    /**
     * @param opcionSelecionadaFirmaDigital.
     */
    public void setOpcionSelecionadaFirmaDigital(String opcionSelecionadaFirmaDigital) {
        this.opcionSelecionadaFirmaDigital = opcionSelecionadaFirmaDigital;
    }

    /**
     * @return mostrarConfirmacionImprimirBorrador.
     */
    public Boolean getMostrarConfirmacionImprimirBorrador() {
        return mostrarConfirmacionImprimirBorrador;
    }

    /**
     * @param mostrarConfirmacionImprimirBorrador.
     */
    public void setMostrarConfirmacionImprimirBorrador(Boolean mostrarConfirmacionImprimirBorrador) {
        this.mostrarConfirmacionImprimirBorrador = mostrarConfirmacionImprimirBorrador;
    }

    /**
     * @return mostrarConfirmacionImprimirBorradorEdicion.
     * Creada por la HU-86.
     */
    public Boolean getMostrarConfirmacionImprimirBorradorEdicion() {
        return mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * @param mostrarConfirmacionImprimirBorradorEdicion.
     * Creada por la HU-86
     */
    public void setMostrarConfirmacionImprimirBorradorEdicion(Boolean mostrarConfirmacionImprimirBorradorEdicion) {
        this.mostrarConfirmacionImprimirBorradorEdicion = mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * @return sexoList, Objeto de presentación que representa los sexos.
     */
    public List<Sexo> getSexoList() {
        return sexoList;
    }

    /**
     * @param sexoList.
     */
    public void setSexoList(List<Sexo> sexoList) {
        this.sexoList = sexoList;
    }

    /**
     * @return sexoListAux, Objeto de presentación que representa los sexos 
     * auxiliar.
     */
    public List<Sexo> getSexoListAux() {
        return sexoListAux;
    }

    /**
     * @param sexoListAux.
     */
    public void setSexoListAux(List<Sexo> sexoListAux) {
        this.sexoListAux = sexoListAux;
    }
    /**
     * @return particulaList, Objeto de presentación que representa los sexos.
     */
    public List<Particula> getParticulaList() {
        return particulaList;
    }

    /**
     * @param particulaList.
     */
    public void setParticulaList(List<Particula> particulaList) {
        this.particulaList = particulaList;
    }

    /**
     * @return paisList.
     */
    public List<Pais> getPaisList() {
        return paisList;
    }

    /**
     * @param paisList.
     */
    public void setPaisList(List<Pais> paisList) {
        this.paisList = paisList;
    }

    /**
     * @return departamentoList.
     */
    public List<Depto> getDepartamentoList() {
        return departamentoList;
    }

    /**
     * @param departamentoList
     */
    public void setDepartamentoList(List<Depto> departamentoList) {
        this.departamentoList = departamentoList;
    }

    /**
     * @return municipioList.
     */
    public List<Mpio> getMunicipioList() {
        return municipioList;
    }

    /**
     * @param municipioList.
     */
    public void setMunicipioList(List<Mpio> municipioList) {
        this.municipioList = municipioList;
    }

    /**
     * @return corregimientoList.
     */
    public List<Correg> getCorregimientoList() {
        return corregimientoList;
    }

    /**
     * @param corregimientoList.
     */
    public void setCorregimientoList(List<Correg> corregimientoList) {
        this.corregimientoList = corregimientoList;
    }

    /**
     * @return antecedentesDocs, Objeto de presentación que representa los
     * documentos de antecedentes
     */
    public List<TipoAntecedenteRCx> getAntecedentesDocs() {
        return antecedentesDocs;
    }

    /**
     * @return denuncianteJuridico.
     */
    public boolean isDenuncianteJuridico() {
        return denuncianteJuridico;
    }

    /**
     * @param denuncianteJuridico.
     */
    public void setDenuncianteJuridico(boolean denuncianteJuridico) {
        this.denuncianteJuridico = denuncianteJuridico;
    }

    /**
     * @return denuncianteNatural.
     */
    public boolean isDenuncianteNatural() {
        return denuncianteNatural;
    }

    /**
     * @param denuncianteNatural.
     */
    public void setDenuncianteNatural(boolean denuncianteNatural) {
        this.denuncianteNatural = denuncianteNatural;
    }

    /**
     * @return tipoDenunciantes, Objeto de presentación que representa los tipos
     * de denunciante.
     */
    public List<SelectItem> getTipoDenunciantes() {
        return tipoDenunciantes;
    }

    /**
     * @return tipoDenunciantes, Objeto de presentación que representa los tipos
     * de clases.
     */
    public List<String> getClases() {
        return clases;
    }

    /**
     * @return claseDocumentoDenuncianteJuridico, Objeto de presentación que
     * representa los tipos de declarante jurídico.
     */
    public List<TipoDeclaranteJuridicoRCx> getClaseDocumentoDenuncianteJuridico() {
        return claseDocumentoDenuncianteJuridico;
    }

    /**
     * @param declaranteJuridico.
     */
    public void setDeclaranteJuridico(boolean declaranteJuridico) {
        this.declaranteJuridico = declaranteJuridico;
    }

    /**
     * @return denuncianteNatural.
     */
    public boolean isDeclaranteNatural() {
        return declaranteNatural;
    }

    /**
     * @param declaranteNatural.
     */
    public void setDeclaranteNatural(boolean declaranteNatural) {
        this.declaranteNatural = declaranteNatural;
    }

    /**
     * @return verificacionSerialFecha.
     */
    public Boolean getverificacionSerialFecha() {
        return verificacionSerialFecha;
    }

    /**
     * @return descripcionDeclarante.
     */
    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }

    /**
     * @param descripcionDeclarante.
     */
    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }

    /**
     * @return continuarGrabar.
     */
    public Boolean getContinuarGrabar() {
        return continuarGrabar;
    }
    
    /**
     * @return deshabilitadoFecha.
     */
    public Boolean getDeshabilitadoFecha() {
        return deshabilitadoFecha;
    }
    
    /**
     * @return deshabilitadoLugar.
     */
    public Boolean getDeshabilitadoLugar() {
        return deshabilitadoLugar;
    }

    /**
     * @return claseDocumentosFallecido.
     */
    public List<TipoDocRCx> getClaseDocumentosFallecido() {
        return claseDocumentosFallecido;
    }

    /**
     * @return claseDocumentosDenunciante.
     */
    public List<TipoDocRCx> getClaseDocumentosDenunciante() {
        return claseDocumentosDenunciante;
    }

    /**
     * @return activaLibroVarios.
     */
    public boolean isActivaLibroVarios() {
        return activaLibroVarios;
    }

    /**
     * @param activaLibroVarios.
     */
    public void setActivaLibroVarios(boolean activaLibroVarios) {
        this.activaLibroVarios = activaLibroVarios;
    }

    /**
     * @return notasNuevasList, Objeto de presentación que representa las nuevas
     * notas para el rcd.
     */
    public List<Notas> getNotasNuevasList() {
        return notasNuevasList;
    }

    /**
     * @param notasNuevasList.
     */
    public void setNotasNuevasList(List<Notas> notasNuevasList) {
        this.notasNuevasList = notasNuevasList;
    }

    /**
     * @return notasForCorreccion, Objeto de presentación que representa las
     * notas a ser corregidas.
     */
    public List<Notas> getNotasForCorreccion() {
        return notasForCorreccion;
    }

    /**
     * @return claseDocumentosTestigoUno.
     */
    public List<TipoDocRCx> getClaseDocumentosTestigoUno() {
        return claseDocumentosTestigoUno;
    }

    /**
     * @return claseDocumentosTestigoDos.
     */
    public List<TipoDocRCx> getClaseDocumentosTestigoDos() {
        return claseDocumentosTestigoDos;
    }

    /**
     * @return listaParticulas.
     */
    public List<Particula> getListaParticulas() {
        return listaParticulas;
    }

    /**
     * @return botonSiguienteAjax.
     */
    public boolean isBotonSiguienteAjax() {
        return botonSiguienteAjax;
    }

    /**
     * @param botonSiguienteAjax.
     */
    public void setBotonSiguienteAjax(boolean botonSiguienteAjax) {
        this.botonSiguienteAjax = botonSiguienteAjax;
    }

    /**
     * @return linkReportePDF.
     */
    public String getLinkReportePDF() {
        return linkReportePDF;
    }

    /**
     * @param linkReportePDF.
     */
    public void setLinkReportePDF(String linkReportePDF) {
        this.linkReportePDF = linkReportePDF;
    }

    /**
     * @return activaSentenciaJudicial.
     */
    public boolean isActivaSentenciaJudicial() {
        return activaSentenciaJudicial;
    }

    /**
     * @param activaSentenciaJudicial.
     */
    public void setActivaSentenciaJudicial(boolean activaSentenciaJudicial) {
        this.activaSentenciaJudicial = activaSentenciaJudicial;
    }

    /**
     * @return activaAutorizacionJudicial.
     */
    public boolean isActivaAutorizacionJudicial() {
        return activaAutorizacionJudicial;
    }

    /**
     * @param activaAutorizacionJudicial.
     */
    public void setActivaAutorizacionJudicial(boolean activaAutorizacionJudicial) {
        this.activaAutorizacionJudicial = activaAutorizacionJudicial;
    }

    /**
     * @return activaCertificadoMedico.
     */
    public boolean isActivaCertificadoMedico() {
        return activaCertificadoMedico;
    }

    /**
     * @param activaCertificadoMedico.
     */
    public void setActivaCertificadoMedico(boolean activaCertificadoMedico) {
        this.activaCertificadoMedico = activaCertificadoMedico;
    }

    /**
     * @return activaOrdenJudicial.
     */
    public boolean isActivaOrdenJudicial() {
        return activaOrdenJudicial;
    }

    /**
     * @param activaOrdenJudicial.
     */
    public void setActivaOrdenJudicial(boolean activaOrdenJudicial) {
        this.activaOrdenJudicial = activaOrdenJudicial;
    }

    /**
     * @return mensajesConfirmacion.
     */
    public String getMensajesConfirmacion() {
        return mensajesConfirmacion;
    }

    /**
     * @param mensajesConfirmacion.
     */
    public void setMensajesConfirmacion(String mensajesConfirmacion) {
        this.mensajesConfirmacion = mensajesConfirmacion;
    }

    /**
     * @return mensajesButton.
     */
    public boolean getMensajesButton() {
        return mensajesButton;
    }

    /**
     * @param mensajesButton.
     */
    public void setMensajesButton(boolean mensajesButton) {
        this.mensajesButton = mensajesButton;
    }

    /**
     * @return soloNumeroDocumentoIdentidad.
     */
    public boolean isSoloNumeroDocumentoIdentidad() {
        return soloNumeroDocumentoIdentidad;
    }

    /**
     * @return deshabilitaCamposTestigoUno.
     */
    public boolean isDeshabilitaCamposTestigoUno() {
        return deshabilitaCamposTestigoUno;
    }
    
     /**
     * @param deshabilitaCamposTestigoUno.
     */
    public void setDeshabilitaCamposTestigoUno(boolean deshabilitaCamposTestigoUno) {
        this.deshabilitaCamposTestigoUno = deshabilitaCamposTestigoUno;
    }

    /**
     * @return deshabilitaCamposTestigoDos.
     */
    public boolean isDeshabilitaCamposTestigoDos() {
        return deshabilitaCamposTestigoDos;
    }
    
    /**
     * @param deshabilitaCamposTestigoDos.
     */
    public void setDeshabilitaCamposTestigoDos(boolean deshabilitaCamposTestigoDos) {
        this.deshabilitaCamposTestigoDos = deshabilitaCamposTestigoDos;
    }

    /**
     * @return deshabilitaNumeroTestigoUno.
     */
    public boolean isDeshabilitaNumeroTestigoUno() {
        return deshabilitaNumeroTestigoUno;
    }

    /**
     * @return deshabilitaNumeroTestigoDos.
     */
    public boolean isDeshabilitaNumeroTestigoDos() {
        return deshabilitaNumeroTestigoDos;
    }

    /**
     * @return claseDocumentoTestigo.
     */
    public ClaseDoc getClaseDocumentoTestigo() {
        return claseDocumentoTestigo;
    }

    /**
     * @param claseDocumentoTestigo.
     */
    public void setClaseDocumentoTestigo(ClaseDoc claseDocumentoTestigo) {
        this.claseDocumentoTestigo = claseDocumentoTestigo;
    }

    /**
     * @return sizeNota.
     */
    public int getSizeNota() {
        return sizeNota;
    }

    /**
     * @param sizeNota.
     */
    public void setSizeNota(int sizeNota) {
        this.sizeNota = sizeNota;
    }

    /**
     * @return habilitaDeshabilitaListaClaseDocumentoTestigos.
     */
    public boolean isHabilitaDeshabilitaListaClaseDocumentoTestigos() {
        return habilitaDeshabilitaListaClaseDocumentoTestigos;
    }

    /**
     * @param habilitaDeshabilitaListaClaseDocumentoTestigos.
     */
    public void setHabilitaDeshabilitaListaClaseDocumentoTestigos(boolean habilitaDeshabilitaListaClaseDocumentoTestigos) {
        this.habilitaDeshabilitaListaClaseDocumentoTestigos = habilitaDeshabilitaListaClaseDocumentoTestigos;
    }

    /**
     * @return cancelarMensaje.
     */
    public String getCancelarMensaje() {
        return cancelarMensaje;
    }

    /**
     * @param cancelarMensaje.
     */
    public void setCancelarMensaje(String cancelarMensaje) {
        this.cancelarMensaje = cancelarMensaje;
    }

    /**
     * @return numDocInscritoEditable.
     */
    public Boolean getNumDocInscritoEditable() {
        return numDocInscritoEditable;
    }

    /**
     * @param numDocInscritoEditable.
     */
    public void setNumDocInscritoEditable(Boolean numDocInscritoEditable) {
        this.numDocInscritoEditable = numDocInscritoEditable;
    }

    /**
     * @return deshabilitaCamposRequeridosUno.
     */
    public boolean isDeshabilitaCamposRequeridosUno() {
        return deshabilitaCamposRequeridosUno;
    }

    /**
     * @param deshabilitaCamposRequeridosUno.
     */
    public void setDeshabilitaCamposRequeridosUno(boolean deshabilitaCamposRequeridosUno) {
        this.deshabilitaCamposRequeridosUno = deshabilitaCamposRequeridosUno;
    }

    /**
     * @return deshabilitaCamposRequeridosDos.
     */
    public boolean isDeshabilitaCamposRequeridosDos() {
        return deshabilitaCamposRequeridosDos;
    }

    /**
     * @param deshabilitaCamposRequeridosDos.
     */
    public void setDeshabilitaCamposRequeridosDos(boolean deshabilitaCamposRequeridosDos) {
        this.deshabilitaCamposRequeridosDos = deshabilitaCamposRequeridosDos;
    }

    /**
     * @return activaBotonPosponer.
     */
    public boolean isActivaBotonPosponer() {
        return activaBotonPosponer;
    }

    /**
     * @param activaBotonPosponer.
     */
    public void setActivaBotonPosponer(boolean activaBotonPosponer) {
        this.activaBotonPosponer = activaBotonPosponer;
    }

    /**
     * @return buscarRegistro.
     */
    public boolean getBuscarRegistro() {
        return buscarRegistro;
    }

    /**
     * @param buscarRegistro.
     */
    public void setBuscarRegistro(boolean buscarRegistro) {
        this.buscarRegistro = buscarRegistro;
    }

    /**
     * @return horaDefuncion.
     */
    public String getHoraDefuncion() {
        return horaDefuncion;
    }

    /**
     * @param horaDefuncion.
     */
    public void setHoraDefuncion(String horaDefuncion) {
        this.horaDefuncion = horaDefuncion;
    }

    /**
     * @param fechaInscripcion.
     */
    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * @return fechaInscripcion formateada en String.
     */
    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * @return tipoFecha.
     */
    public boolean isTipoFecha() {
        return tipoFecha;
    }

    /**
     * @param tipoFecha
     */
    public void setTipoFecha(boolean tipoFecha) {
        this.tipoFecha = tipoFecha;
    }

    /**
     * @return tipoDocSeleccionado con el tipo de documento antecedente
     * seleccionado.
     */
    public String getTipoDocSeleccionado() {
        return tipoDocSeleccionado;
    }

    /**
     * @param tipoDocSeleccionado con el tipo de documento antecedente
     * seleccionado.
     */
    public void setTipoDocSeleccionado(String tipoDocSeleccionado) {
        this.tipoDocSeleccionado = tipoDocSeleccionado;
    }

    /**
     * @return departamentoFacade fachada de negocio para el departamento.
     */
    public JpaGenericController<Depto> getDepartamentoFacade() {
        return departamentoFacade;
    }

    /**
     * @return municipioFacade fachada de negocio para el municipio.
     */
    public JpaGenericController<Mpio> getMunicipioFacade() {
        return municipioFacade;
    }

    /**
     * @return corregimientoFacade fachada de negocio para el corregimiento.
     */
    public JpaGenericController<Correg> getCorregimientoFacade() {
        return corregimientoFacade;
    }
    
    /**
     * @return validaDeclarante.
     */
    public boolean isValidaDeclarante() {
        return validaDeclarante;
    }
    
    /**
     * @param validaDeclarante
     */
    public void setValidaDeclarante(boolean validaDeclarante) {
        this.validaDeclarante = validaDeclarante;
    }
    
    /**
     * @return requeridoSerialBusqueda.
     */
    public boolean isNumDocAuxiliar() {
        return numDocAuxiliar;
    }
    
    /**
     * @param numDocAuxiliar.
     */
    public void setNumDocAuxiliar(boolean numDocAuxiliar) {
        this.numDocAuxiliar = numDocAuxiliar;
    }
    
    //HU-86 Comienzo
    /**
     * @return estaEdicionSeriales.
     */
    public boolean getEstaEdicionSeriales() {
        return estaEdicionSeriales;
	}

    /**
     * @param estaEdicionSeriales.
     */    
    public void setEstaEdicionSeriales(boolean estaEdicionSeriales) {
        this.estaEdicionSeriales = estaEdicionSeriales;
    }

    /**
     * @return libroVariosService.
     */    
    public LibroVariosService getLibroVariosService() {
        return libroVariosService;
    }
    
    /**
     * @return TIPO_DOCUMENTO_SIN_TESTIGO.
     */
    public String getTIPO_DOCUMENTO_SIN_TESTIGO() {
        return TIPO_DOCUMENTO_SIN_TESTIGO;
    }
        
    /**
     * @return TIPO_DECLARANTE_NATURAL_CHAR.
     */
    public Character getTIPO_DECLARANTE_NATURAL_CHAR() {
        return TIPO_DECLARANTE_NATURAL_CHAR;
    }

    //HU-86 Fin 
}
