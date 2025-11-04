/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web;

import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.business.dto.OficinaCompletoDTO;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AniDao;
import co.gov.rnec.srcw.dataaccess.dao.IAniDao;
import co.gov.rnec.srcw.dataaccess.dao.IRcmDao;
import co.gov.rnec.srcw.dataaccess.dao.ISircRCMDao;
import co.gov.rnec.srcw.dataaccess.dao.ITipoAntecedenteRCx;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.RcmDao;
import co.gov.rnec.srcw.dataaccess.dao.SircRCMDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoAntecedenteRCxDao;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedProperty;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;

/**
 * Clase Abstracta que reúne lógica compartida para Expedir RCM y Reemplazo
 * Serial RCM
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se agregan los atributos {@link #LIBRO_VARIOS LIBRO_VARIOS} y {@link #NOTA_LIBRO_VARIOS NOTA_LIBRO_VARIOS}</li>
 * <li>Se añade el metodo {@link #notaValueChange(javax.faces.event.ValueChangeEvent) notaValueChange}</li>
 * </ul>
 * 2018-02-27<br>
 * José Polo.
 * </p>
 * 
 * @author Angel Andrés Rojas
 */
public abstract class RCMAbstractController extends AbstractCtrl implements Serializable {

    /**
     * Instancia de Fachada de negocio para País.
     */
    protected JpaGenericController<Pais> paisFacade;
    /**
     * Instancia de Fachada de negocio para Depto.
     */
    protected JpaGenericController<Depto> departamentoFacade;
    /**
     * Instancia de Fachada de negocio para Mpio.
     */
    protected JpaGenericController<Mpio> municipioFacade;
    /**
     * Instancia de Fachada de negocio para ClaseMatrimonio.
     */
    protected JpaGenericController<ClaseMatrimonio> claseMatrimonioFacade;
    /**
     * Instancia de Fachada de negocio para TipoAntecedenteRCx.
     */
    protected JpaGenericController<TipoAntecedenteRCx> antecedenteRegistroCivil;
    /**
     * Instancia de Fachada de negocio para TipoOficina.
     */
    protected JpaGenericController<TipoOficina> tipoOficinaFacade;

    /**
     * Instancia de Fachada de negocio para Rcm.
     */
    protected JpaGenericController<Rcm> rcmFacade;

    /**
     * Instancia de Fachada de negocio para Estados.
     */
    protected JpaGenericController<Estados> estadosFacade;

    /**
     * Instancia de Fachada de negocio para Estados.
     */
    protected JpaGenericController<HijoLegitimo> hijoFacade;

    /**
     * Objeto de presentación que representa el RCM (Registro Civil de
     * Matrimonio).
     */
    protected Rcm rcmNuevo;
    
     protected Rcm rcm;
    /**
     * Objeto de presentación que representa los departamentos
     */
    protected List<Depto> departamentoList;
    /**
     * Objeto de presentación que representa los países
     */
    protected List<Pais> paisList;
    /**
     * Objeto de presentación que representa los municipios
     */
    protected List<Mpio> municipioList;
    /**
     * Objeto de presentación que representa las clases de matrimonio
     */
    private List<ClaseMatrimonio> claseMatrimonioList;
    /**
     * Objeto de presentación que representa los documentos de antecedentes
     */
    protected List<TipoAntecedenteRCx> antecedentesDocs;
    /**
     * Objeto de presentación que representa los documentos de antecedentes
     */
    protected List<TipoAntecedenteRCx> antecedentesDocsReemplazo;
    /**
     * Objeto de presentación que representa los tipos de oficina
     */
    protected List<TipoOficina> tipoOficinas;
    /**
     * Objeto de presentación que representa las oficinas de matrimonio
     */
    protected List<Oficina> oficinasMatrimonioList;
    /**
     * Objeto de presentación que representa las clases de documento para el
     * contrayente
     */
    protected List<TipoDocRCx> claseDocumentosElContrayente;
    /**
     * Objeto de presentación que representa las clases de documento para la
     * contrayente
     */
    protected List<TipoDocRCx> claseDocumentosLaContrayente;
    /**
     * Objeto de presentación que representa las clases de documento para el
     * denunciante
     */
    protected List<TipoDocRCx> claseDocumentosDenunciante;
    /**
     * Objeto de presentación que representa las clases de documento para el
     * hijo legitimo
     */
    protected List<TipoDocRCx> claseDocumentosHijos;
    /**
     * Objeto de presentación que representa los tipos de declarante jurídico
     */
    protected List<TipoDeclaranteJuridicoRCx> claseDocumentoDenuncianteJuridico;
    /**
     * Instancia de Fachada de negocio para Oficina.
     */
    protected JpaGenericController<Oficina> oficinaFacade;
    /**
     * Instancia de Fachada de negocio para TipoDocRCx.
     */
    protected JpaGenericController<TipoDocRCx> tiposDocumentoRCM;

    /**
     * Instancia de Fachada de negocio para TipoDocRCx.
     */
    protected JpaGenericController<TipoEventoRCx> tipoEventoRcx;

    /**
     * Instancia de Fachada de negocio para TipoDeclaranteJuridicoRCx.
     */
    protected JpaGenericController<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoFacade;
    /**
     * Objeto de presentación que representa el tipo antecedente seleccionado
     */
    protected String tipoAntedenteSelected;
    /**
     * Instancia de Fachada de negocio para Notas.
     */
    protected JpaGenericController<Notas> notaFacade;

    /**
     * Instancia de Fachada de negocio para ClaseDoc.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected JpaGenericController<ClaseDoc> claseDocFacade;

    /**
     * Objeto de presentación que representa las oficinas de capitulaciones
     */
    private List<Oficina> oficinasCapitulacionesList;
    /**
     * Objeto de presentación que representa las nuevas notas para
     * el rcm
     */
    protected List<Notas> notasNuevasList;
    /**
     * Objeto de presentación que representa las notas a ser corregidas
     */
    protected List<Notas> notasForCorreccion;
    /**
     * Objeto ayudante para saber si el guardado fue exitoso.
     */
    protected Boolean saveOk;
    /**
     * Objeto que obtiene el valor de continuar o no.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean continuar;
    /**
     * Link que obtiene el reporte.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String linkReporte;
    /**
     * Objeto que obtiene el valor de continuar a grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean continuarGrabar;
    /**
     * Objeto que obtiene la particula del contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean particulaElContrayente;
    /**
     * Objeto que obtiene la particula de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean particulaLaContrayente;
    /**
     * Objeto que obtiene el valor de continuar a grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected Boolean continuarGrabarImprimir;
    
    /**
     * Objeto de presentación que representa los tipos de denunciante
     */
    protected List<SelectItem> tipoDenunciantes;

    /**
     * Municipio donde se encuentra la endidad de capitulaciones.
     */
    protected Mpio mpioCapitulaciones;

    /**
     * Indica si el número del documento del contrayente es editable.
     */
    protected Boolean numDocContrayenteEditable;
    
    /**
     * Indica si el número del documento de la contrayente es editable.
     */
    protected Boolean numDocLaContrayenteEditable;

    /**
     * Indica si el número de la notaria de las capitulaciones es no editable.
     */
    protected Boolean numNotariaNoEditable;

    /**
     * Dao para manejo de consultas y transacciones de la tabla Rcm
     */
    protected IRcmDao rcmDao;

    /**
     * Dao para manejo de consultas y transacciones de la tabla Ani
     */
    protected IAniDao aniDao;

    /**
     * Dao para manejo de consultas y transacciones de la tabla SircRCM
     */
    protected ISircRCMDao sircRCMDao;

    /**
     * Dao para manejo de consultas y transacciones de la tabla
     * TipoAntecedenteRCx
     */
    protected ITipoAntecedenteRCx tipoAntecedenteRCxDao;
    /**
     * Lista que obtiene la seleccion de notas.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *  
     */
    protected List<Notas> notaSeleccion;

    /**
     * Texto de la nota cuando es tipo Libro de varios.
     */
    protected final static String NOTA_LIBRO_VARIOS = PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS");

    /**
     * Código de nota de libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected final Integer CODIGO_NOTA_LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));

    /**
     * Tipo de registro civil para matrimonio.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected final static String TIPO_REGISTRO_RCM = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");

    /**
     * Búsqueda de literales desde languages.Mensajes.
     */
    protected static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    /**
     * Identificador de la columna estado RCM.
     */
    protected static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));

    /**
     * Identificador de la columna estado RCM.
     */
    protected static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));

    /**
     * Contexto del Mangebean para abrir modal.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected RequestContext contexto;

    /**
     * Bandera que indica que el declarante es jurídico y utilizado para mostrar
     * u ocultar campos.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean declaranteJuridico;

    /**
     * Bandera que indica que el declarante es natural y utilizado para mostrar
     * u ocultar campos.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean declaranteNatural;

    /**
     * booleano para activar el libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean activaLibroVarios;

    /**
     * Contiene el listado de notas que se mostraran.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    List<NotasDTO> listadoNotasDTO;

    /**
     * Indica habilitación del campo del contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Daniel Salguero- Nitolo - 2023/10/30.</p>
     */    
    protected boolean bloquearNumeroDocContrayente;

    /**
     * Indica habilitación del campo de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Daniel Salguero- Nitolo - 2023/10/30.</p>
     */    
    protected boolean bloquearNumeroDocLaContrayente;
    
    /**
     * Indica habilitación de campos para contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean bloquearNombresContrayente;

    /**
     * Indica habilitación de campos parab la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean bloquearNombresLaContrayente;
    
    /**
     * Indica habilitación de campos para la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected  boolean bloquearApellidoLaContrayente;
    /**
     * Indica habilitación de campos para el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected  boolean bloquearApellidoContrayente;
    
    /**
     * Indica habilitación de pestaña siguiente datos matrimonio.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean continuarPestanaDatosMatrimonio;

    /**
     * Descripción del tipo de declarante jurídico .
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String descripcionDeclarante;

    /**
     * Objeto de presentación que representa las clases de documento.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected List<ClaseDoc> claseDocList;

    /**
     * Objeto que contiene los datos de la oficina que registra el RCM.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    private OficinaCompletoDTO datosOficina;

    /**
     * Variable para controlar la aparición del botón siguiente con evento AJAX,
     * usado para actualizar las pestañas del wizard.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean botonSiguienteAjax;

    /**
     * Se utiliza para mostrar el paso en el cual se encuentra el formulario.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected int numeroActual;

    /**
     * Se utiliza para mostrar el total de pestañas.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected int numeroPestanias;

    /**
     * Almacena el texto del botón de siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String textoBotonSiguiente;

    /**
     * Almacena valor de la pestaña actual.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String pestania;

    /**
     * Valor del texto que se muestra en el botón siguiente cuando se está en la
     * pestania de imprimir borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    final protected String CONTINUAR_GRAB_GUARDAR_TEXTO = rb.getString("label.boton.continuar.grabar");

    /**
     * Valor del texto que se muestra en el botón siguiente cuando no se está en
     * la pestania de imprimir borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    final protected String SIGUIENTE_TEXTO = rb.getString("boton.siguiente");

    /**
     * Variable en la cual se guardan los mensajes de cancelar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String cancelarMensaje;

    /**
     * Valor de tecla de acceso abreviado del teclado con el botón siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String teclaAccesoBotonSiguiente;

    /**
     * Variable usada para mostrar el dialogo de posponer libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean posponerLibroVarios;

    /**
     * Indica si la impresión del borrador fue realizada de forma exitosa o no.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String impresionExitosa;

    /**
     * Variable en la cual se guardan el valor seleccionado en la pestaña de
     * imprimir borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected String opcionSelecionadaFirmaDigital;

    /**
     * Muestra los controles de confirmación de impresión de borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean mostrarConfirmacionImprimirBorrador;

    /**
     * Objeto de instancia de LibroVariosService.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected LibroVariosService libroVariosService;
	
	
    /**
     * Bandera para bloquear diálogos después de grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected boolean mostrarDialogosGrabacion;

    /**
     * Usuario de la sesión.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected SgrUsuario usuarioSes;
    /**
     * Obtiene la propiedad de cedula de ciudadania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    /**
     * Obtiene la propiedad de targeta de identidad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    /**
     * Obtiene la propiedad de cedula extranjera.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String CEDULA_EXTRANJERA = PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA");
    /**
     * Obtiene la propiedad de pasaporte.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String PASAPORTE = PropertyGetter.getConfigProperty("PASAPORTE");
    /**
     * Obtiene la propiedad de documento extranjero.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String DOCUMENTO_EXTRANJERO = PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO");
    /**
     * Obtiene la propiedad de otro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String OTRO = PropertyGetter.getConfigProperty("OTRO");
    /**
     * Obtiene la propiedad de sin información.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    /**
     * Obtiene la propiedad de tipo parroquia o iglesia.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_OFICINA_PARROQUIA_O_IGLESIA = PropertyGetter.getConfigProperty("TIPO_OFICINA_PARROQUIA_O_IGLESIA");
    /**
     * Obtiene el código de excluir nota adicional.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String EXCLUIR_NOTA_ADICIONAL = PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL");
    /**
     * Obtiene el código de nota libro varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String NOTAS_LIBRO_VARIOS = PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
    
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String VIGENCIA_VIGENTE = PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS = PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA = PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_INTERDICCION_JUDICIAL_POR_DEMENCIA");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String VIGENCIA_CANCELADA_POR_MUERTE = PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009 = PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String IMPLICADO_EL_CONTRAYENTE = PropertyGetter.getConfigProperty("IMPLICADO_EL_CONTRAYENTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String IMPLICADO_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("IMPLICADO_LA_CONTRAYENTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String IMPLICADO_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String PARTICULA_DE = PropertyGetter.getConfigProperty("PARTICULA_DE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"); 
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String CLASE_MATRIMONIO_RELIGIOSO = PropertyGetter.getConfigProperty("CLASE_MATRIMONIO_RELIGIOSO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String NOTA_DIVORCIO = PropertyGetter.getConfigProperty("NOTA_DIVORCIO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_INVALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_INVALIDO"); 
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_INVALIDO_TILDE = PropertyGetter.getConfigProperty("SIRC_ESTADO_INVALIDO_TILDE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_ANOMALO_INVALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_INVALIDO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SEXO_MASCULINO = PropertyGetter.getConfigProperty("SEXO_MASCULINO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String SEXO_FEMENINO = PropertyGetter.getConfigProperty("SEXO_FEMENINO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DOCUMENTO_TARJETA_IDENTIDAD = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String CLASE_MATRIMONIO_CIVIL = PropertyGetter.getConfigProperty("CLASE_MATRIMONIO_CIVIL");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String TIPO_DOC_ANTECEDENTE_ACTA_RELIGIOSA = PropertyGetter.getConfigProperty("TIPO_DOC_ANTECEDENTE_ACTA_RELIGIOSA");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String ESTADO_PENDIENTE = PropertyGetter.getConfigProperty("ESTADO_PENDIENTE");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
    /**
     * Obtiene la propiedad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/02/07.</p>
     */
    protected final String INSCRIPCION_TEXTO = PropertyGetter.getConfigProperty("INSCRIPCION_TEXTO");
    /**
     * HU-86
     * Muestra el los controles de confirmación de impresión de borrador para la
     * funcionalidad de Edición de Seriales.
     * <p>
     * Autor: Maria Camila Herrera - 2024/01/11.
     */
    private Boolean mostrarConfirmacionImprimirBorradorEdicion;
     
    
    /**
     * HU-86
     * Bandera para controlar lógica de edicion de seriales.
     * <p>
     * Autor: Carlos Tafur - 2023/12/12.
     */
    protected boolean estaEdicionSeriales;
    /**
     * Valida campo requerido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private boolean requeridosCamposContrayente;
    /**
     * Valida campo requerido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private boolean requeridosCamposNumContrayente;
    
    /**
     * Valida campo requerido de La contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */private boolean requeridosCamposNumLaContrayente;
    /**
     * Valida campo requerido de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private boolean requeridosCamposLaContrayente;
    /**
     * Valida campo requerido denunciante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private boolean requeridosCamposDenunciante; 
    /**
     * Variable que almacena el tipo de campo numerico.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private String TIPO_CAMPO_NUMERICO = "number";
     /**
     * Variable que almacena el tipo de campo texto.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private String TIPO_CAMPO_TEXTO = "text";
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private String tipoInputNumeroDocContrayente;
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     */
    private String tipoInputNumeroDocLaContrayente;
     /**
     * Obtiene el código de nota libro varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    @ManagedProperty("#{libroVariosDTO}")
    protected LibroVariosDTO libroVariosDTO;
    
    /**
     * Instancia los atributos necesarios para los requerimientos que involucran
     * RCM
     *
     * @throws java.lang.Exception
     */
    protected void buildController() throws Exception {
        try {
            this.paisFacade = new JpaGenericController<Pais>(Pais.class);
            this.departamentoFacade = new JpaGenericController<Depto>(Depto.class);
            this.municipioFacade = new JpaGenericController<Mpio>(Mpio.class);
            this.claseMatrimonioFacade = new JpaGenericController<ClaseMatrimonio>(ClaseMatrimonio.class);
            this.antecedenteRegistroCivil = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);
            this.tipoOficinaFacade = new JpaGenericController<TipoOficina>(TipoOficina.class);
            this.oficinaFacade = new JpaGenericController<Oficina>(Oficina.class);
            this.tiposDocumentoRCM = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
            this.tipoEventoRcx = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            this.tipoDeclaranteJuridicoFacade = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
            this.hijoFacade = new JpaGenericController<HijoLegitimo>(HijoLegitimo.class);
            this.notaFacade = new JpaGenericController<Notas>(Notas.class);
            this.rcmFacade = new JpaGenericController<Rcm>(Rcm.class);
            this.estadosFacade = new JpaGenericController<Estados>(Estados.class);
            this.rcmDao = new RcmDao();
            this.aniDao = new AniDao();
            this.sircRCMDao = new SircRCMDao();
            this.tipoAntecedenteRCxDao = new TipoAntecedenteRCxDao();
            this.claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            this.claseDocList = this.claseDocFacade.findEntities();
            this.paisList = paisFacade.findEntity("Pais.findAll", null);
            this.claseMatrimonioList = claseMatrimonioFacade.findEntities();
            List<String> tipoOficinasConsulta = new ArrayList<String>();
            tipoOficinasConsulta.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
            tipoOficinasConsulta.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
            tipoOficinasConsulta.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"));
            tipoOficinasConsulta.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_PARROQUIA_O_IGLESIA"));
            Map<String, List> duplaAttributeParams = new HashMap<String, List>();
            duplaAttributeParams.put("tipoOficina", tipoOficinasConsulta);
            this.tipoOficinas = tipoOficinaFacade.findByAttributeByOrValues(duplaAttributeParams, null);
            this.rcmNuevo = new Rcm();
            this.rcmNuevo.setCodOficinaRCM(new Oficina());
            antecedentesDocs = tipoAntecedenteRCxDao.traerPorRcYEvento(TIPO_REGISTRO_RCM, PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"));
            antecedentesDocsReemplazo = tipoAntecedenteRCxDao.traerPorRcYEvento(TIPO_REGISTRO_RCM, PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
            duplaAttributeParams.clear();
            List<String> tipoOficinasCapitulaciones = new ArrayList<String>();
            tipoOficinasCapitulaciones.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
            tipoOficinasCapitulaciones.add(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
            duplaAttributeParams.put("tipoOficina", tipoOficinasCapitulaciones);
            List<TipoOficina> tiposOficinaCapitu = tipoOficinaFacade.findByAttributeByOrValues(duplaAttributeParams, null);
            duplaAttributeParams.clear();
            duplaAttributeParams.put("tipoOficina", tiposOficinaCapitu);
            this.oficinasCapitulacionesList = oficinaFacade.findByAttributeByOrValues(duplaAttributeParams, "descripcion");

            this.tipoDenunciantes = new ArrayList<SelectItem>();
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_JURIDICO,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.juridico")));
            this.getTipoDenunciantes().add(
                    new SelectItem(TIPO_DECLARANTE_NATURAL,
                            super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "cmb.declarante.label.natural")));
            //cargar el funcionario por defecto de la oficina
            Oficina oficina = (Oficina) super.getFromSession("oficina");
            this.rcmNuevo.setFuncionarioQueAutoriza(oficina.getFuncionarioResponsable());
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
            throw ex;
        }
    }

    /**
     * Reinicia los valores del contrayente
     */
    protected void resetContrayente() {
        this.rcmNuevo.setPrimerApellidoContrayente(null);
        this.rcmNuevo.setSegundoApellidoContrayente(null);
        this.rcmNuevo.setPrimerNombreContrayente(null);
        this.rcmNuevo.setSegundoNombreContrayente(null);
        this.rcmNuevo.setFechaNacElContrayente(null);
    }

    /**
     * Reinicia los valores de la contrayente
     */
    protected void resetLaContrayente() {
        this.rcmNuevo.setPrimerApellidoDeLaContrayente(null);
        this.rcmNuevo.setSegundoApellidoDeLaContrayente(null);
        this.rcmNuevo.setPrimerNombreDeLaContrayente(null);
        this.rcmNuevo.setSegundoNombreDeLaContrayente(null);
        this.rcmNuevo.setFechaNacLaContrayente(null);
    }

    /**
     * Reinicia los valores de declarante natural.
     * <p>Creado por la HU-85</p>
     * <p>Autor: Carlos Tafur - Nitolo - 2023/10/30.</p>
     */
    protected void resetDeclaranteNatural() {
        this.rcmNuevo.setPrimerApellidoDenunciante(null);
        this.rcmNuevo.setPrimerNombreDenunciante(null);
        this.rcmNuevo.setSegundoApellidoDenunciante(null);
        this.rcmNuevo.setSegundoNombreDenunciante(null);
    }
    /**
     * Resetea el número de identificación del Denunciante.
     * <p>Creado por la HU-85</p>
     * <p>Autor: Kenne Arenas - Nitolo - 2024/05/10.</p>
     */
    public void resetNumDenunciante() {
        rcmNuevo.setNumDocDeclarante(null);
    }
    /**
     * Listener cuando cambia el valor para clase Oficina Matrimonio
     *
     * @param e Evento de cambio de valor JSF
     */
    public void claseOficinaMatrimonioValueChange(ValueChangeEvent e) {
        try {
            this.loadOficinasMatrimonio((TipoOficina) e.getNewValue());
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para clase de matrimonio
     *
     * @param e Evento de cambio de valor JSF
     */
    public void claseMatrimonioListener(AjaxBehaviorEvent e) {
        try {
            this.loadOficinasMatrimonio(this.rcmNuevo.getClaseEntidadQueAcreditaMatrimonio());
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Carga las oficinas de Matrimonio
     * <p>Modificación</p>
     * <p>HU-85 Se cambia metodo  de acceso. </p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param tipoOficina
     */
    public void loadOficinasMatrimonio(TipoOficina tipoOficina) {
        if (tipoOficina != null) {
            try {
                HashMap<String, Object> params = new HashMap<String, Object>();
                params.put("tipoOficina", tipoOficina.getTipoOficina());
                //params.put("pais", this.rcmNuevo.getPaisCelebracion().getCodPais());
                //params.put("departamento", this.rcmNuevo.getDeptoCelebracion().getCodDepto());
                // EStaba mal, una cosa es oficina celebracion y otra oficina registro
                this.oficinasMatrimonioList = oficinaFacade.findEntity("Oficina.findByTipoOficina", params);
            } catch (Exception ex) {
                Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            }
        } else {
            this.oficinasMatrimonioList = null;
        }
    }

    /**
     * Listener cuando cambia el valor para país de Celebración
     *
     * @param e Evento de cambio de valor JSF
     */
    public void paisCelebracionValueChange(ValueChangeEvent e) {
        try {
            Object newValue = e.getNewValue();
            Pais newPais = (Pais) newValue;
            this.rcmNuevo.setPaisCelebracion(newPais);
            this.rcmNuevo.setDeptoCelebracion(null);
            this.rcmNuevo.setMpioCelebracion(null);
            if (this.rcmNuevo.getPaisCelebracion().getTieneDpto()) {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByColombia", null);
            } else {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByExterior", null);
            }
            this.municipioList = null;
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para país de Celebración
     *
     * @param newPais
     */
    public void cargarDepartamentos(Pais newPais) {
        try {
            if (newPais.getTieneDpto()) {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByColombia", null);
            } else {
                this.departamentoList = this.departamentoFacade.findEntity("Depto.findByExterior", null);
            }
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para departamento de Celebración
     *
     * @param e Evento de cambio de valor JSF
     */
    public void departamentoCelebracionValueChange(ValueChangeEvent e) {
        try {
            this.rcmNuevo.setDeptoCelebracion((Depto) e.getNewValue());
            HashMap<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("pais", this.rcmNuevo.getPaisCelebracion());
            tipoDocumentosParam.put("depto", this.rcmNuevo.getDeptoCelebracion());
            this.municipioList = municipioFacade.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
            this.rcmNuevo.setMpioCelebracion(null);
            if (this.rcmNuevo.getCodOficinaRCM() != null && this.rcmNuevo.getCodOficinaRCM().getTipoOficina() != null) {
                this.loadOficinasMatrimonio(this.rcmNuevo.getCodOficinaRCM().getTipoOficina());
            }
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }
    /**
     * Listener cuando cambia el valor para departamento de Celebración
     *
     * @param newPais
     * @param newDepto
     */
    public void cargarMunicipio(Pais newPais,Depto newDepto) {
        try {
            HashMap<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("pais",newPais);
            tipoDocumentosParam.put("depto",newDepto);
            this.municipioList = municipioFacade.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
            if (this.rcmNuevo.getCodOficinaRCM() != null && this.rcmNuevo.getCodOficinaRCM().getTipoOficina() != null) {
                this.loadOficinasMatrimonio(this.rcmNuevo.getCodOficinaRCM().getTipoOficina());
            }
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Método para consultar el objeto oficina a partir de su código.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param codOficina codigo de la oficina a consultar.
     * @return Oficina que conicide con el codigo enviado.
     * @throws java.lang.Exception
     */
    public Oficina consultarOficina(String codOficina) throws Exception {
        Oficina datoOficina = oficinaFacade.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codOficina);
        if (datoOficina.getTipoOficina() == null) {
            Oficina oficina = oficinaFacade.find(datoOficina.getCodOficina());
            return oficina;
        }
        return datoOficina;
    }

    /**
     * Listener cuando cambia el valor para municipio de Celebración
     *
     * @param e Evento de cambio de valor JSF
     */
    public void municipioCelebracionValueChange(ValueChangeEvent e) {
        this.rcmNuevo.setMpioCelebracion((Mpio) e.getNewValue());
    }

    /**
     * Listener cuando cambia el valor para clase de Matrimonio
     * <p>Modificación</p>
     * <p>HU-85 Se cambia manejo de asignación de valor seleccionado por el usuario.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF
     */
    public void claseMatrimonioValueChange(ValueChangeEvent e) {
        //HU-85 Inicio.
         if (e.getNewValue() instanceof ClaseMatrimonio) {
             ClaseMatrimonio newClaseMatrimonio = (ClaseMatrimonio) e.getNewValue();
             this.rcmNuevo.setClaseMatrimonio(newClaseMatrimonio);
         }
         //HU-85 Fin.
    }

    /**
     * Agrega una nueva nota a corrección de notas
     * 
     * @return null para que la navegación continúe en la misma página
     */
    public String addNewNota() {
        if (this.notasNuevasList == null) {
            this.notasNuevasList = new ArrayList<>();
        }
        Notas newNota = new Notas();
        newNota.setDescripcionUsuarioMandatory(Boolean.TRUE);
        newNota.setTieneFirma(true);
        this.notasNuevasList.add(newNota);
        this.notaSeleccion = null;
        return null;
    }

    /**
     * Elimina una nota de corrección de notas
     *
     * @param nota a ser eliminada
     */
    public void deleteNewNota(Notas nota) {
        this.notasNuevasList.remove(nota);
    }
    /**
     * Permite la selección de una fila.
     * @param event 
     */
    public void onRowSelect(SelectEvent event) {
    }
    
    /**
     * Obtiene el mensaje a mostrar para corrección de Documentos de
     * Contrayentes
     *
     * @return null para que la navegación continúe en la misma página
     */
    public String getCorreccionDocsContrayentesMessage() {
        String ret = null;
        if (this.getRcmNuevo() != null) {
            StringBuilder stringBuilderEL = new StringBuilder();
            stringBuilderEL.append(this.getRcmNuevo().getPrimerNombreContrayente() != null ? this.getRcmNuevo().getPrimerNombreContrayente() : "");
            stringBuilderEL.append(" ");
            stringBuilderEL.append(this.getRcmNuevo().getSegundoNombreContrayente() != null ? this.getRcmNuevo().getSegundoNombreContrayente() : "");
            stringBuilderEL.append(" ");
            stringBuilderEL.append(this.getRcmNuevo().getPrimerApellidoContrayente() != null ? this.getRcmNuevo().getPrimerApellidoContrayente() : "");
            stringBuilderEL.append(" ");
            stringBuilderEL.append(this.getRcmNuevo().getSegundoApellidoContrayente() != null ? this.getRcmNuevo().getSegundoApellidoContrayente() : "");

            StringBuilder stringBuilderLC = new StringBuilder();
            stringBuilderLC.append(this.getRcmNuevo().getPrimerNombreDeLaContrayente() != null ? this.getRcmNuevo().getPrimerNombreDeLaContrayente() : "");
            stringBuilderLC.append(" ");
            stringBuilderLC.append(this.getRcmNuevo().getSegundoNombreDeLaContrayente() != null ? this.getRcmNuevo().getSegundoNombreDeLaContrayente() : "");
            stringBuilderLC.append(" ");
            stringBuilderLC.append(this.getRcmNuevo().getPrimerApellidoDeLaContrayente() != null ? this.getRcmNuevo().getPrimerApellidoDeLaContrayente() : "");
            stringBuilderLC.append(" ");
            stringBuilderLC.append(this.getRcmNuevo().getSegundoApellidoDeLaContrayente() != null ? this.getRcmNuevo().getSegundoApellidoDeLaContrayente() : "");

            ret = super.getMessageFormat(AbstractCtrl.MENSAJES_MATRIMONIO,
                    "mensajeCorreccionDocsContrayentes",
                    stringBuilderEL.toString(),
                    stringBuilderLC.toString(),
                    (this.getRcmNuevo().getClaseDocContrayente() != null ? this.getRcmNuevo().getClaseDocContrayente().getClaseDoc() : "")
                    + " "
                    + (this.getRcmNuevo().getNumDocContrayente() != null ? this.getRcmNuevo().getNumDocContrayente() : ""),
                    (this.getRcmNuevo().getClaseDocDeLaContrayente() != null ? this.getRcmNuevo().getClaseDocDeLaContrayente().getClaseDoc() : "")
                    + " "
                    + (this.getRcmNuevo().getNumDocDeLaContrayente() != null ? this.getRcmNuevo().getNumDocDeLaContrayente() : ""));
        }

        return ret;
    }

    /**
     * Selecciona un hijo legitimado para edición
     *
     * @param hijoLegitimo seleccionado
     * @return nulo para que la navegación continúe en la misma página
     */
    public String selectSon(HijoLegitimo hijoLegitimo) {
        for (HijoLegitimo iterator : this.getRcmNuevo().getHijosLegitimos()) {
            if (hijoLegitimo != iterator) {
                iterator.setSelected(Boolean.FALSE);
            }
        }
        return null;
    }

    /**
     * Selecciona un hijo legitimado para eliminar
     *
     * @param hijoLegitimo seleccionado
     * @return nulo para que la navegación continúe en la misma página
     */
    public String deleteSon(HijoLegitimo hijoLegitimo) {
        Integer toDelete = null;
        for (int i = 0; i < this.rcmNuevo.getHijosLegitimos().size(); i++) {
            HijoLegitimo hijo = this.rcmNuevo.getHijosLegitimos().get(i);
            if (hijo.getSelected() != null && hijo.getSelected()) {
                toDelete = i;
                break;
            }
        }
        if (toDelete != null) {
            this.rcmNuevo.getHijosLegitimos().remove(toDelete.intValue());
        }
        return null;
    }

    /**
     * Listener cuando cambia el valor para Tipo Declarante
     *
     * <p> Modificación </p>
     * <p>HU-85  Se extrae en método el seteo de campos de declarante natural
     * y cuando el declarante es jurídico setea el campo descripción.</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param e Evento de cambio de valor JSF
     */
    public void tipoDeclaranteValueChange(ValueChangeEvent e) {
        String newTipoDeclarante = (String) e.getNewValue();
        if (TIPO_DECLARANTE_JURIDICO.equals(newTipoDeclarante)) {
            this.rcmNuevo.setClaseDocDeclarante(null);
            this.rcmNuevo.setNumDocDeclarante(null);
            resetDeclaranteNatural();
        } else {
            this.rcmNuevo.setTipoDeclaranteJuridico(null);
            this.setDescripcionDeclarante(null);
        }
    }

    /**
     * <p>
     * Listener cuando cambia el valor para la Entidad de Capitulaciones.</p>
     *
     * <p>
     * Usado para optener el nombre del municipio donde se encuentra la
     * entidad.</p>
     *
     * @param e Evento de cambio de valor JSF
     */
    public void entidadCapitulacionValueChange(ValueChangeEvent e) {
        Oficina o = (Oficina) e.getNewValue();
        if (o != null) {
            this.mpioCapitulaciones = this.municipioFacade.find("Mpio.findByPaisMpioDepto",
                    new String[]{"pais", "depto", "mpio"},
                    o.getPais().getCodPais(),
                    o.getDepto().getCodDepto(),
                    o.getMpio());

            if (PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA").equalsIgnoreCase(o.getTipoOficina().getTipoOficina().trim())) {
                this.numNotariaNoEditable = Boolean.FALSE;
            } else {
                this.numNotariaNoEditable = Boolean.TRUE;
                this.rcmNuevo.setNumNotaria(null);
            }
        } else {
            this.rcmNuevo.setEntidadCapitulaciones(null);
            this.mpioCapitulaciones = null;
        }
    }

    /**
     * Quita ceros a la izquierda al númerdo de documento indicado.
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return el número de documento procesado.
     */
    public String restoreNumDoc(String claseDoc, String numDoc) {
        NumDocValidations n = new NumDocValidations(null);

        return n.restaurarNumDoc(claseDoc, numDoc);
    }

    /**
     * Actualiza el campo descripcion del sub formulario notasNuevas.xhtml si se
     * selecciona Libro de Varios.
     *
     * @param e objecto con el evento lanzado
     */
    public void notaValueChange(ValueChangeEvent e) {
        activaLibroVarios = false;
        try {
            Notas nota = (Notas) e.getComponent().getAttributes().get("notaSeleccionada");
            nota.setCodNota((int) e.getNewValue());
            if (nota.getCodNota().equals(CODIGO_NOTA_LIBRO_VARIOS)) {
                nota.setDescripcionUsuario(NOTA_LIBRO_VARIOS);
                activaLibroVarios = true;
            } else {
                nota.setDescripcionUsuario("");
            }
            RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
            this.numeroPestanias = activaLibroVarios ? 11 : 10;
        } catch (Exception ex) {
            Logger.getLogger(RCMAbstractController.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * Método que configura los valores iniciales del libro de varios
     * cuando se llega a su diligenciamiento.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param registroRCM Registro RCM actual.
     * @param libroVariosDTO Objeto que guarda la información del libro de varios.
     * @return Verdadero si se logra configurar el libro de varios.
     */
    public Boolean configurarDatosLibroVarios(Rcm registroRCM, LibroVariosDTO libroVariosDTO) {
        libroVariosDTO.setRegistroRcm(registroRCM);
        libroVariosDTO.setDeclarante(this.libroVariosService.getNombreDeclarante(registroRCM));
        libroVariosDTO.setDocDeclarante(this.libroVariosService.getDocDeclarante(registroRCM));

        //Datos de persona beneficiada
        //tabla hijos
        libroVariosDTO.setUsuario(usuarioSes);
        return true;
    }

    /**
     * Validador de campos obligatorios en el libro de varios.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     * @param context Contexto de la aplicación.
     * @param component UIComponent que contiene referencia a todos los componentes de la aplicación.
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
     * Método que graba el libro de varios y actualiza el estado del
     * registro RCM.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * 
     */
    public void confirmacionImpresion() {
        //Actualización del estado de registro RCM
        // this.actualizarRegistro_(); Ver expedir RCN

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
        if (activaLibroVarios && !this.libroVariosDTO.getErroresValidacion()) {
            libroGuardado = this.libroVariosService.guardar(this.libroVariosDTO);
            if (libroGuardado) {
                registroActualizado = this.libroVariosService.actualizarRcm(this.libroVariosDTO);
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
     * Método para validar la fecha de nacimiento de el contrayente.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param e Obtiene el valor.
     * @return retorna boolean.
     */
    public boolean verificarFechaNaContrayente(){
        boolean validacion = true;
        if (rcmNuevo.getFechaNacElContrayente() != null && rcmNuevo.getFechaNacElContrayente().after(getToday())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "fechaMayorActualMatrimonio", FacesMessage.SEVERITY_FATAL);
            rcmNuevo.setFechaNacElContrayente(null);
            validacion = false;
        }        
        return validacion;
    }
    /**
     * Método para validar la fecha de nacimiento de el contrayente.
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param e Obtiene el valor.
     * @return retorna boolean.
     */
    public boolean verificarFechaNaLaContrayente(){
        boolean validacion = true;
        if (rcmNuevo.getFechaNacLaContrayente() != null && rcmNuevo.getFechaNacLaContrayente().after(getToday())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "fechaMayorActualMatrimonio", FacesMessage.SEVERITY_FATAL);
            rcmNuevo.setFechaNacLaContrayente(null);
            validacion = false;
        }        
        return validacion;
    }
    
    /**
     * Obtiene objeto de presentación que representa los departamentos
     *
     * @return departamentoList, Objeto de presentación que representa los
     * departamentos
     */
    public List<Depto> getDepartamentoList() {
        return departamentoList;
    }

    /**
     * Coloca objeto de presentación que representa los departamentos
     *
     * @param departamentoList, departamentoList a colocar
     */
    public void setDepartamentoList(List<Depto> departamentoList) {
        this.departamentoList = departamentoList;
    }

    /**
     * Obtiene objeto de presentación que representa los países
     *
     * @return paisList, Objeto de presentación que representa los países
     */
    public List<Pais> getPaisList() {
        return paisList;
    }

    /**
     * Coloca objeto de presentación que representa los países
     *
     * @param paisList, paisList a colocar
     */
    public void setPaisList(List<Pais> paisList) {
        this.paisList = paisList;
    }

    /**
     * Obtiene objeto de presentación que representa los municipios
     *
     * @return municipioList, Objeto de presentación que representa los
     * municipios
     */
    public List<Mpio> getMunicipioList() {
        return municipioList;
    }

    /**
     * Coloca objeto de presentación que representa los municipios
     *
     * @param municipioList, municipioList a colocar
     */
    public void setMunicipioList(List<Mpio> municipioList) {
        this.municipioList = municipioList;
    }

    /**
     * Obtiene objeto de presentación que representa las clases de matrimonio
     *
     * @return claseMatrimonioList, Objeto de presentación que representa las
     * clases de matrimonio
     */
    public List<ClaseMatrimonio> getClaseMatrimonioList() {
        return claseMatrimonioList;
    }

    /**
     * Coloca objeto de presentación que representa las clases de matrimonio
     *
     * @param claseMatrimonioList, claseMatrimonioList a ser colocado
     */
    public void setClaseMatrimonioList(List<ClaseMatrimonio> claseMatrimonioList) {
        this.claseMatrimonioList = claseMatrimonioList;
    }

    /**
     * Retorna objeto de presentación que representa los documentos de
     * antecedentes
     *
     * @return antecedentesDocs, Objeto de presentación que representa los
     * documentos de antecedentes
     */
    public List<TipoAntecedenteRCx> getAntecedentesDocs() {
        return antecedentesDocs;
    }
    /**
     * Retorna objeto de presentación que representa los documentos de
     * antecedentes
     *
     * @return antecedentesDocsReemplazo, Objeto de presentación que representa los
     * documentos de antecedentes
     */
    public List<TipoAntecedenteRCx> getAntecedentesDocsReemplazo() {
        return antecedentesDocsReemplazo;
    }
    

    /**
     * Obtiene objeto de presentación que representa los tipos de oficina
     *
     * @return tipoOficinas, Objeto de presentación que representa los tipos de
     * oficina
     */
    public List<TipoOficina> getTipoOficinas() {
        return tipoOficinas;
    }

    /**
     * Obtiene, objeto de presentación que representa las oficinas de matrimonio
     *
     * @return oficinasMatrimonioList, Objeto de presentación que representa las
     * oficinas de matrimonio
     */
    public List<Oficina> getOficinasMatrimonioList() {
        return oficinasMatrimonioList;
    }

    /**
     * Obtiene objeto de presentación que representa el RCM (Registro Civil de
     * Matrimonio)
     *
     * @return rcmNuevo, Objeto de presentación que representa el RCM (Registro
     * Civil de Matrimonio)
     */
    public Rcm getRcmNuevo() {
        return rcmNuevo;
    }

    /**
     * Coloca objeto de presentación que representa el RCM (Registro Civil de
     * Matrimonio)
     *
     * @param rcmNuevo, rcmNuevo a colocar
     */
    public void setRcmNuevo(Rcm rcmNuevo) {
        this.rcmNuevo = rcmNuevo;
    }

    /**
     * Obtiene el objeto de presentación que representa el RcmDao
     *
     * @return
     */
    public IRcmDao getRcmDao() {
        return rcmDao;
    }

    /**
     * Coloca el objeto de presentación que representa el RcmDao
     *
     * @param rcmDao
     */
    public void setRcmDao(IRcmDao rcmDao) {
        this.rcmDao = rcmDao;
    }

    /**
     * Obtiene objeto de presentación que representa los tipos de declarante
     * jurídico
     *
     * @return claseDocumentoDenuncianteJuridico, Objeto de presentación que
     * representa los tipos de declarante jurídico
     */
    public List<TipoDeclaranteJuridicoRCx> getClaseDocumentoDenuncianteJuridico() {
        return claseDocumentoDenuncianteJuridico;
    }

    /**
     * Obtiene objeto de presentación que representa el tipo antecedente
     * seleccionado
     *
     * @return tipoAntedenteSelected, Objeto de presentación que representa el
     * tipo antecedente seleccionado
     */
    public String getTipoAntedenteSelected() {
        return tipoAntedenteSelected;
    }

    /**
     * Coloca objeto de presentación que representa el tipo antecedente
     * seleccionado
     *
     * @param tipoAntedenteSelected, tipoAntedenteSelected a colocar
     */
    public void setTipoAntedenteSelected(String tipoAntedenteSelected) {
        this.tipoAntedenteSelected = tipoAntedenteSelected;
    }

    /**
     *
     * @return
     */
    public IAniDao getAniDao() {
        return aniDao;
    }

    /**
     *
     * @param aniDao
     */
    public void setAniDao(IAniDao aniDao) {
        this.aniDao = aniDao;
    }

    /**
     * Obtiene objeto de presentación que representa las oficinas de
     * capitulaciones
     *
     * @return oficinasCapitulacionesList, Objeto de presentación que representa
     * las oficinas de capitulaciones
     */
    public List<Oficina> getOficinasCapitulacionesList() {
        return oficinasCapitulacionesList;
    }

    /**
     * Obtiene objeto de presentación que representa las nuevas notas para el
     * rcm
     *
     * @return notasNuevasList, Objeto de presentación que representa las nuevas
     * notas para el rcm
     */
    public List<Notas> getNotasNuevasList() {
        return notasNuevasList;
    }

    /**
     * Coloca objeto de presentación que representa las nuevas notas para el rcm
     *
     * @param notasNuevasList, notasNuevasList a colocar
     */
    public void setNotasNuevasList(List<Notas> notasNuevasList) {
        this.notasNuevasList = notasNuevasList;
    }

    /**
     * Obtiene objeto de presentación que representa las notas a ser corregidas
     *
     * @return notasForCorreccion, Objeto de presentación que representa las
     * notas a ser corregidas
     */
    public List<Notas> getNotasForCorreccion() {
        return notasForCorreccion;
    }

    /**
     * Obtiene objeto ayudante para saber si el guardado fue exitoso
     *
     * @return saveOk, Objeto ayudante para saber si el guardado fue exitoso.
     */
    public Boolean getSaveOk() {
        return saveOk;
    }
    /**
     * Objeto valida continuar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna true o false en el objeto continuar. 
     */
     public Boolean getContinuar() {
        return continuar;
    }
    /**
     * Objeto que almacena la ruta del reporte.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna el link del reporte en el objeto linkReporte.
     */
    public String getLinkReporte() {
        return linkReporte;
    }
    /**
     * Objeto que obtiene el valor de continuar a grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna true o false en el objeto continuarGrabar. 
     */
    public Boolean getContiuarGrabar() {
        return continuarGrabar;
    }
    /**
     * Objeto que obtiene la particula del contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna en el objeto la particula del contrayente.
     */
    public Boolean getParticulaElContrayente() {
        return particulaElContrayente;
    }
    /**
     * Objeto que obtiene la particula de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna en el objeto la particula de la contrayente. 
     */
    public Boolean getParticulaLaContrayente() {
        return particulaLaContrayente;
    }
    /**
     * Objeto que obtiene el valor de continuar a grabar imprimir.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @return retorna true o false en el objeto continuarGrabarImprimir. 
     */
    public Boolean getContinuarGrabarImprimir() {
        return continuarGrabarImprimir;
    }
    
    /**
     * Retorna Objeto de presentación que representa los tipos de denunciante
     *
     * @return tipoDenunciantes, Objeto de presentación que representa los tipos
     * de denunciante
     */
    public List<SelectItem> getTipoDenunciantes() {
        return tipoDenunciantes;
    }

    /**
     * Retorna Objeto de presentación que representa las clases de documento
     * para el contrayente
     *
     * @return claseDocumentosElContrayente, Objeto de presentación que
     * representa las clases de documento para el contrayente
     */
    public List<TipoDocRCx> getClaseDocumentosElContrayente() {
        return claseDocumentosElContrayente;
    }

    /**
     * Retorna Objeto de presentación que representa las clases de documento
     * para la contrayente
     *
     * @return claseDocumentosLaContrayente, Objeto de presentación que
     * representa las clases de documento para la contrayente
     */
    public List<TipoDocRCx> getClaseDocumentosLaContrayente() {
        return claseDocumentosLaContrayente;
    }

    /**
     * Retorna Objeto de presentación que representa las clases de documento
     * para el denunciante
     *
     * @return claseDocumentosDenunciante, Objeto de presentación que representa
     * las clases de documento para el denunciante
     */
    public List<TipoDocRCx> getClaseDocumentosDenunciante() {
        return claseDocumentosDenunciante;
    }

    /**
     * Retorna Objeto de presentación que representa el DAO SIRC
     *
     * @return El objeto
     */
    public ISircRCMDao getSircRCMDao() {
        return sircRCMDao;
    }

    /**
     *
     * @param sircRCMDao
     */
    public void setSircRCMDao(ISircRCMDao sircRCMDao) {
        this.sircRCMDao = sircRCMDao;
    }

    /**
     * <p>
     * Retorna el municipio de la entidad de capitulaciones.</p>
     *
     * @return {@link #mpioCapitulaciones}
     */
    public Mpio getMpioCapitulaciones() {
        return mpioCapitulaciones;
    }

    /**
     * Retorna si el número del documento del contrayente es editable o no.
     *
     * @return {@link #numDocContrayenteEditable}.
     */
    public Boolean getNumDocContrayenteEditable() {
        return numDocContrayenteEditable;
    }

    /**
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param numDocContrayenteEditable  para habilitar.
     */
    public void setNumDocContrayenteEditable(Boolean numDocContrayenteEditable) {
        this.numDocContrayenteEditable = numDocContrayenteEditable;
    }

    /**
     * Retorna si el número del documento de la contrayente es editable o no.
     *
     * @return {@link #numDocContrayenteEditable}.
     */
    public Boolean getNumDocLaContrayenteEditable() {
        return numDocLaContrayenteEditable;
    }
    
    /**
     * <p>Creado por la HU-85</p>
     * <p>Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     * @param numDocLaContrayenteEditable para habilitar.
     */
    public void setNumDocLaContrayenteEditable(Boolean numDocLaContrayenteEditable) {
        this.numDocLaContrayenteEditable = numDocLaContrayenteEditable;
    }

    /**
     * Retorna si el número de la notaria de las capitulaciones es editable o
     * no.
     *
     * @return {@link #numNotariaNoEditable}.
     */
    public Boolean getNumNotariaNoEditable() {
        return numNotariaNoEditable;
    }

     /**
     * Indica si el número de la notaria de las capitulaciones es no editable.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param numNotariaNoEditable para habilitar.
     */
    public void setNumNotariaNoEditable(Boolean numNotariaNoEditable) {
        this.numNotariaNoEditable = numNotariaNoEditable;
    }

    /**
     * Retorna un alista de documentos validas para hijo legitimo
    **/

    public List<TipoDocRCx> getClaseDocumentosHijos() {
        return claseDocumentosHijos;
    }

    /**
     * Lista de selección de notas.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return retorna el objeto notaseleccion.
     */
    public List<Notas> getNotaSeleccion() {
        return notaSeleccion;
    }

    /**
     * Lista de selección de notas.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param notaSeleccion notas seleccionadas.
     */
    public void setNotaSeleccion(List<Notas> notaSeleccion) {
        this.notaSeleccion = notaSeleccion;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return denuncianteJuridico para habilitar.
     */
    public boolean isDeclaranteJuridico() {
        return declaranteJuridico;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param declaranteJuridico para habilitar.
     */
    public void setDeclaranteJuridico(boolean declaranteJuridico) {
        this.declaranteJuridico = declaranteJuridico;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return denuncianteNatural para habilitar.
     */
    public boolean isDeclaranteNatural() {
        return declaranteNatural;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param declaranteNatural declaranteNatural para habilitar.
     */
    public void setDeclaranteNatural(boolean declaranteNatural) {
        this.declaranteNatural = declaranteNatural;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return activaLibroVarios para habilitar.
     */
    public boolean getActivaLibroVarios() {
        return activaLibroVarios;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param activaLibroVarios para habilitar.
     */
    public void setActivaLibroVarios(boolean activaLibroVarios) {
        this.activaLibroVarios = activaLibroVarios;
    }

    /**
     * Lista de notasDTO.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return listadoNotasDTO.
     */
    public List<NotasDTO> getListadoNotasDTO() {
        return listadoNotasDTO;
    }

    /**
     * Lista de notasDTO.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param listadoNotasDTO.
     */
    public void setListadoNotasDTO(List<NotasDTO> listadoNotasDTO) {
        this.listadoNotasDTO = listadoNotasDTO;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return bloquearNombresContrayente.
     */
    public boolean isBloquearNombresContrayente() {
        return bloquearNombresContrayente;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param bloquearNombresContrayente.
     */
    public void setBloquearNombresContrayente(boolean bloquearNombresContrayente) {
        this.bloquearNombresContrayente = bloquearNombresContrayente;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return bloquearNombresLaContrayente.
     */
    public boolean isBloquearNombresLaContrayente() {
        return bloquearNombresLaContrayente;
    }

    /**
     * Objeto que habilita o deshabilita.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param bloquearNombresLaContrayente.
     */
    public void setBloquearNombresLaContrayente(boolean bloquearNombresLaContrayente) {
        this.bloquearNombresLaContrayente = bloquearNombresLaContrayente;
    }

    /**
     * Objeto que obtiene la descripción del declarante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return descripcionDeclarante.
     */
    public String getDescripcionDeclarante() {
        return descripcionDeclarante;
    }

    /**
     * Objeto que obtiene la descripción del declarante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param descripcionDeclarante.
     */
    public void setDescripcionDeclarante(String descripcionDeclarante) {
        this.descripcionDeclarante = descripcionDeclarante;
    }

    /**
     * Lista de clase de documento.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return la lista de clases de Documento.
     */
    public List<ClaseDoc> getClaseDocList() {
        return claseDocList;
    }

    /**
     * Objeto de datos de oficina.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return datosOficina.
     */
    public OficinaCompletoDTO getDatosOficina() {
        return datosOficina;
    }

    /**
     * Objeto de datos de oficina.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param datosOficina.
     */
    public void setDatosOficina(OficinaCompletoDTO datosOficina) {
        this.datosOficina = datosOficina;
    }

    /**
     * Objeto de continuar a grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param continuarGrabar.
     */
    public void setContinuarGrabar(Boolean continuarGrabar) {
        this.continuarGrabar = continuarGrabar;
    }

    /**
     * Objeto de continuar a grabar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return the botonSiguienteAjax.
     */
    public boolean isBotonSiguienteAjax() {
        return botonSiguienteAjax;
    }

    /**
     * Objeto que muestra el botonSiguienteAjax.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param botonSiguienteAjax.
     */
    public void setBotonSiguienteAjax(boolean botonSiguienteAjax) {
        this.botonSiguienteAjax = botonSiguienteAjax;
    }

    /**
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return numeroActual.
     */
    public int getNumeroActual() {
        return numeroActual;
    }

    /**
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param numeroActual.
     */
    public void setNumeroActual(int numeroActual) {
        this.numeroActual = numeroActual;
    }

    /**
     * Objeto que obtiene el numero de pestanias.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return numeroPestanias.
     */
    public int getNumeroPestanias() {
        return numeroPestanias;
    }

    /**
     * Objeto que obtiene el numero de pestanias.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param numeroPestanias.
     */
    public void setNumeroPestanias(int numeroPestanias) {
        this.numeroPestanias = numeroPestanias;
    }

    /**
     * Obtiene el texto de boton siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return textoBotonSiguiente.
     */
    public String getTextoBotonSiguiente() {
        return textoBotonSiguiente;
    }

    /**
     * Obtiene el texto de boton siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param textoBotonSiguiente.
     */
    public void setTextoBotonSiguiente(String textoBotonSiguiente) {
        this.textoBotonSiguiente = textoBotonSiguiente;
    }

    /**
     * Objeto que obtiene el valor de la pestania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return pestania.
     */
    public String getPestania() {
        return pestania;
    }

    /**
     * Objeto que obtiene el valor de la pestania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param pestania.
     */
    public void setPestania(String pestania) {
        this.pestania = pestania;
    }

    /**
     * Objeto que muestra el acceso de boton siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return teclaAccesoBotonSiguiente.
     */
    public String getTeclaAccesoBotonSiguiente() {
        return teclaAccesoBotonSiguiente;
    }

    /**
     * Objeto que muestra el acceso de boton siguiente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param teclaAccesoBotonSiguiente.
     */
    public void setTeclaAccesoBotonSiguiente(String teclaAccesoBotonSiguiente) {
        this.teclaAccesoBotonSiguiente = teclaAccesoBotonSiguiente;
    }

    /**
     * Objeto que pospone libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return posponerLibroVarios.
     */
    public boolean isPosponerLibroVarios() {
        return posponerLibroVarios;
    }

    /**
     * Objeto que pospone libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param posponerLibroVarios.
     */
    public void setPosponerLibroVarios(boolean posponerLibroVarios) {
        this.posponerLibroVarios = posponerLibroVarios;
    }

    /**
     * Lista de libro de varios DTO.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return libroVariosDTO.
     */
    public LibroVariosDTO getLibroVariosDTO() {
        return this.libroVariosDTO;
    }

    /**
     * Lista de libro de varios DTO.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param libroVariosDTO.
     */
    public void setLibroVariosDTO(LibroVariosDTO libroVariosDTO) {
        this.libroVariosDTO = libroVariosDTO;
    }

    /**
     * Objeto que muestra dialogo de grabación.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return mostrarDialogosGrabacion.
     */
    public boolean getMostrarDialogosGrabacion() {
        return mostrarDialogosGrabacion;
    }

    /**
     * Objeto que muestra dialogo de grabación.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param mostrarDialogosGrabacion.
     */
    public void setMostrarDialogosGrabacion(boolean mostrarDialogosGrabacion) {
        this.mostrarDialogosGrabacion = mostrarDialogosGrabacion;
    }

    /**
     * Objeto que valida la si la impresion es exitosa.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return impresionExitosa.
     */
    public String getImpresionExitosa() {
        return impresionExitosa;
    }

    /**
     * Objeto que valida la si la impresion es exitosa.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param impresionExitosa.
     */
    public void setImpresionExitosa(String impresionExitosa) {
        this.impresionExitosa = impresionExitosa;
    }

    /**
     * Objeto que obtiene la selccion de si es firma digital.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return opcionSelecionadaFirmaDigital.
     */
    public String getOpcionSelecionadaFirmaDigital() {
        return opcionSelecionadaFirmaDigital;
    }

    /**
     * Objeto que obtiene la selccion de si es firma digital.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param opcionSelecionadaFirmaDigital.
     */
    public void setOpcionSelecionadaFirmaDigital(String opcionSelecionadaFirmaDigital) {
        this.opcionSelecionadaFirmaDigital = opcionSelecionadaFirmaDigital;
    }

    /**
     * Objeto que muestra confirma la impresion del borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return mostrarConfirmacionImprimirBorrador.
     */
    public boolean getMostrarConfirmacionImprimirBorrador() {
        return mostrarConfirmacionImprimirBorrador;
    }

    /**
     * Objeto que muestra confirma la impresion del borrador.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param mostrarConfirmacionImprimirBorrador.
     */
    public void setMostrarConfirmacionImprimirBorrador(boolean mostrarConfirmacionImprimirBorrador) {
        this.mostrarConfirmacionImprimirBorrador = mostrarConfirmacionImprimirBorrador;
    }

    /**
     * Mensaje cancelar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return cancelarMensaje.
     */
    public String getCancelarMensaje() {
        return cancelarMensaje;
    }

    /**
     * Mensaje cancelar.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param cancelarMensaje.
     */
    public void setCancelarMensaje(String cancelarMensaje) {
        this.cancelarMensaje = cancelarMensaje;
    }

    /**
     * Objeto permite continuar pestana datos matrimonio.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return continuarPestanaDatosMatrimonio.
     */
    public boolean getContinuarPestanaDatosMatrimonio() {
        return continuarPestanaDatosMatrimonio;
    }

    /**
     * Objeto permite continuar pestana datos matrimonio.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @param continuarPestanaDatosMatrimonio.
     */
    public void setContinuarPestanaDatosMatrimonio(boolean continuarPestanaDatosMatrimonio) {
        this.continuarPestanaDatosMatrimonio = continuarPestanaDatosMatrimonio;
    }

    /**
     * Objeto que obtiene el departamento.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return departamentoFacade.
     */
    public JpaGenericController<Depto> getDepartamentoFacade() {
        return departamentoFacade;
    }

    /**
     * Objeto que obtiene el municipio.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Carlos Tafur - Nitolo - 2023/10/30.</p>
     *
     * @return municipioFacade.
     */
    public JpaGenericController<Mpio> getMunicipioFacade() {
        return municipioFacade;
    }
    /**
     * Código excluir nota adicional.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/07.</p>
     * 
     * @return retorna el codigo.
     */
    public String getEXCLUIR_NOTA_ADICIONAL() {
        return EXCLUIR_NOTA_ADICIONAL;
    }
    /**
     * Código nota libro de varios.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/07.</p>
     * 
     * @return retorna el codigo.
     */
    public String getNOTAS_LIBRO_VARIOS() {
        return NOTAS_LIBRO_VARIOS;
    }
    /**
     * Propiedad cedula de ciudadania.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getCEDULA_DE_CIUDADANIA() {
        return CEDULA_DE_CIUDADANIA;
    }
    /**
     * Propiedad tarjeta identidad.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getTARJETA_DE_IDENTIDAD() {
        return TARJETA_DE_IDENTIDAD;
    }
    /**
     * Propiedad cedula extrajera.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getCEDULA_EXTRANJERA() {
        return CEDULA_EXTRANJERA;
    }
    /**
     * Propiedad pasaporte.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getPASAPORTE() {
        return PASAPORTE;
    }
    /**
     * Propiedad documento extranjero.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getDOCUMENTO_EXTRANJERO() {
        return DOCUMENTO_EXTRANJERO;
    }
    /**
     * Propiedad otro.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getOTRO() {
        return OTRO;
    }
    /**
     * Propiedad sin información.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getSIN_INFORMACION() {
        return SIN_INFORMACION;
    }
    /**
     * Propiedad de Tipo de oficina.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * 
     * @return retorna la propiedad.
     */
    public String getTIPO_OFICINA_PARROQUIA_O_IGLESIA() {
        return TIPO_OFICINA_PARROQUIA_O_IGLESIA;
    }
    /**
     * @return estaEdicionSeriales
     * Creado para la HU-86 
     * <p>Autor: Carlos Tafur - 2023/12/12.</p>
     */
    public boolean getEstaEdicionSeriales() {
        return estaEdicionSeriales;
    }

    /**
     * <p>Autor: Carlos Tafur - 2023/12/12.</p>
     * Creado para la HU-86
     * @param estaEdicionSeriales
     */
    public void setEstaEdicionSeriales(boolean estaEdicionSeriales) {
        this.estaEdicionSeriales = estaEdicionSeriales;
    }

     /**
     * <p>Autor: Carlos Tafur - 2023/10/30.</p>
     * Creado para la HU-86
     * @return libroVariosService
     */
    public LibroVariosService getLibroVariosService() {
        return libroVariosService;
    }
        
    /**
     * <p>Autor: Maria Camila Herrera - 2024/01/11.</p>
     * Creado para la HU-86
     * @return mostrarConfirmacionImprimirBorradorEdicion.
     */
    public Boolean getMostrarConfirmacionImprimirBorradorEdicion() {
        return mostrarConfirmacionImprimirBorradorEdicion;
    }
    
    /**
     * <p>Autor: Maria Camila Herrera - 2024/01/11.</p>
     * Creado para la HU-86
     * @param mostrarConfirmacionImprimirBorradorEdicion.
     */
    public void setMostrarConfirmacionImprimirBorradorEdicion(Boolean mostrarConfirmacionImprimirBorradorEdicion) {
        this.mostrarConfirmacionImprimirBorradorEdicion = mostrarConfirmacionImprimirBorradorEdicion;
    }
    /**
     * Bloquea segundo apellido de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * @return 
     */
    public boolean isBloquearApellidoLaContrayente() {
        return bloquearApellidoLaContrayente;
    }
    /**
     * Bloquea segundo apellido de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * @param bloquearApellidoLaContrayente 
     */
    public void setBloquearApellidoLaContrayente(boolean bloquearApellidoLaContrayente) {
        this.bloquearApellidoLaContrayente = bloquearApellidoLaContrayente;
    }
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * @return 
     */
    public boolean isBloquearApellidoContrayente() {
        return bloquearApellidoContrayente;
    }
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/02/08.</p>
     * @param bloquearApellidoContrayente 
     */
    public void setBloquearApellidoContrayente(boolean bloquearApellidoContrayente) {
        this.bloquearApellidoContrayente = bloquearApellidoContrayente;
    } 
    
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Daniel Salguero - Nitolo - 2024/02/08.</p>
     * @return 
     */
    public boolean isBloquearNumeroDocContrayente() {
        return bloquearNumeroDocContrayente;
    }
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Daniel Salguero - Nitolo - 2024/02/08.</p>
     * @param bloquearApellidoContrayente 
     */
    public void setBloquearNumeroDocContrayente(boolean bloquearNumeroDocContrayente) {
        this.bloquearNumeroDocContrayente = bloquearNumeroDocContrayente;
    } 
    
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Daniel Salguero - Nitolo - 2024/02/08.</p>
     * @return 
     */
    public boolean isBloquearNumeroDocLaContrayente() {
        return bloquearNumeroDocLaContrayente;
    }
    /**
     * Bloquea segundo apellido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Daniel Salguero - Nitolo - 2024/02/08.</p>
     * @param bloquearApellidoContrayente 
     */
    public void setBloquearNumeroDocLaContrayente(boolean bloquearNumeroDocLaContrayente) {
        this.bloquearNumeroDocLaContrayente = bloquearNumeroDocLaContrayente;
    }
    /**
     * Valida el número de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return retorna requerido.
     */
    public boolean isRequeridosCamposNumContrayente() {
        return requeridosCamposNumContrayente;
    }
    /**
     * Valida el número de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param requeridosCamposNumContrayente obtiene requerido.
     */
    public void setRequeridosCamposNumContrayente(boolean requeridosCamposNumContrayente) {
        this.requeridosCamposNumContrayente = requeridosCamposNumContrayente;
    }
    /**
     * Valida el número de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return retorna requerido.
     */
    public boolean isRequeridosCamposNumLaContrayente() {
        return requeridosCamposNumLaContrayente;
    }
    /**
     * Valida el número de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param requeridosCamposNumLaContrayente obtiene requerido.
     */
    public void setRequeridosCamposNumLaContrayente(boolean requeridosCamposNumLaContrayente) {
        this.requeridosCamposNumLaContrayente = requeridosCamposNumLaContrayente;
    }
    
    /**
     * Valida campo requerido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return 
     */
    public boolean isRequeridosCamposContrayente() {
        return requeridosCamposContrayente;
    }
    /**
     * Valida campo requerido de el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param requeridosCamposContrayente 
     */
    public void setRequeridosCamposContrayente(boolean requeridosCamposContrayente) {
        this.requeridosCamposContrayente = requeridosCamposContrayente;
    }
    /**
     * Valida campo requerido de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return 
     */
    public boolean isRequeridosCamposLaContrayente() {
        return requeridosCamposLaContrayente;
    }
    /**
     * Valida campo requerido de la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param requeridosCamposLaContrayente 
     */
    public void setRequeridosCamposLaContrayente(boolean requeridosCamposLaContrayente) {
        this.requeridosCamposLaContrayente = requeridosCamposLaContrayente;
    }
    /**
     * Valida campo requerido denunciante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return 
     */
    public boolean isRequeridosCamposDenunciante() {
        return requeridosCamposDenunciante;
    }
    /**
     * Valida campo requerido denunciante.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param requeridosCamposDenunciante 
     */
    public void setRequeridosCamposDenunciante(boolean requeridosCamposDenunciante) {
        this.requeridosCamposDenunciante = requeridosCamposDenunciante;
    }
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * el contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return tipo de dato.
     */
    public String getTipoInputNumeroDocContrayente() {
        return tipoInputNumeroDocContrayente;
    }
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param tipoInputNumeroDocContrayente 
     */
    public void setTipoInputNumeroDocContrayente(String tipoInputNumeroDocContrayente) {
        this.tipoInputNumeroDocContrayente = tipoInputNumeroDocContrayente;
    }
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return tipo de dato.
     */
    public String getTipoInputNumeroDocLaContrayente() {
        return tipoInputNumeroDocLaContrayente;
    }
    /**
     * Almacena valor de tipo de dato a almacenar en el campo documento
     * la contrayente.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return Retorna boolean.
     */
    public void setTipoInputNumeroDocLaContrayente(String tipoInputNumeroDocLaContrayente) {    
        this.tipoInputNumeroDocLaContrayente = tipoInputNumeroDocLaContrayente;
    }

    /**
     * Obtiene el valor del tipo de texto del campo.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return tiene el tipo de texto para el campo.
     */
    public String getTIPO_CAMPO_NUMERICO() {
        return TIPO_CAMPO_NUMERICO;
    }
    /**
     * Obtiene el valor del tipo de texto del campo.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param TIPO_CAMPO_NUMERICO tiene el tipo de texto para el campo. 
     */
    public void setTIPO_CAMPO_NUMERICO(String TIPO_CAMPO_NUMERICO) {
        this.TIPO_CAMPO_NUMERICO = TIPO_CAMPO_NUMERICO;
    }
    /**
     * Obtiene el valor del tipo de texto del campo.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return tiene el tipo de texto para el campo.
     */
    public String getTIPO_CAMPO_TEXTO() {
        return TIPO_CAMPO_TEXTO;
    }
    /**
     * Obtiene el valor del tipo de texto del campo.
     * <p>
     * Creado por la HU-85</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @param TIPO_CAMPO_TEXTO tiene el tipo de texto para el campo.
     */
    public void setTIPO_CAMPO_TEXTO(String TIPO_CAMPO_TEXTO) {
        this.TIPO_CAMPO_TEXTO = TIPO_CAMPO_TEXTO;
    }
    /**
     * Obtiene el valor del tipo de documento sin información.
     * <p>
     * Creado por la HU-86</p>
     * <p>
     * Author: Kenne Arenas - Nitolo - 2024/05/20.</p>
     * @return 
     */
    public String getTIPO_DOCUMENTO_SIN_INFORMACION() {
        return TIPO_DOCUMENTO_SIN_INFORMACION;
    }
    
}