/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.sirc.CtrlLibroVariosConsulta;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.Capturafirmalibrovarios;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.HijoLegitimadoParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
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
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.File;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRPdfExporterParameter;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.primefaces.context.RequestContext;

/**
 * Impresión de libro de varios
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se añaden las constantes {@link #TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES}
 * y {@link #TIPO_ROL_FUNCIONARIOS_RCX TIPO_ROL_FUNCIONARIOS_RCX}</li>
 * </ul>
 * <p>José Polo - 24/10/2018</p>
 * 
 * @author LEONARDO HERRERA - 21-04-2016
 */
@ManagedBean
@ViewScoped
public class CtrlImprimirLibroVarios extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlImprimirLibroVarios.class.getName());
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    
    /**
     * Global para tipo de registro RCN
     */
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * Global para tipo de registro RCM
     */
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");

    /**
     * Global para tipo de registro RCD
     */
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Global para tipo de iamgen firma
     */
    private final String TIPO_IMAGEN_FIRMA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_FIRMA");

    /**
     * Global para tipo de iamgen huella
     */
    private final String TIPO_IMAGEN_HUELLA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_HUELLA");
    
    /**
     * Global para tipo de iamgen huella
     */
    private final String TIPO_DEDO = PropertyGetter.getConfigProperty("TIPO_DEDO");
    
    /**
     * Global para tipo de implicado padre
     */
    private final String IMPLICADO_EL_PADRE = PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE");
    
     /**
     * Constante con el id del tipo de perfil funcionarios rcx en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    /**
     * Constante con el id del tipo de perfil funcionarios clinicas hospitales
     * en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");

    /**
     * ConstanteId para Administrador Central en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private final String TIPO_GRUPO_ADMINISTRADOR_CENTRAL = PropertyGetter.getConfigProperty("TIPO_GRUPO_ADMINISTRADOR_CENTRAL");

    /**
     * Indica si el perfil del usuario es Administrador Central o no.
     */
    private boolean perfilAdministradorCentral;

    //Variable para definir el estado del proceso
    private String proceso;

    //Tipo de libro de varios que se va a generar
    private String tipoProceso;

    //Tipo de busqueda en la base de datos
    private boolean buscaPorSerial = true;
    private String serial;
    private Date fechaInscripcion;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private List<Sexo> listaSexo;
    private Sexo sexo;
    private Date fechaActo;

    //usuario conectado
    private SgrUsuario usuario;
    private Oficina oficina;

    //Oficinas del usuario
    private List<String> oficinaUsuario;
    private List<LibroVarios> listaLibroVarios;

    //Tipo de registro para la consulta
    private String tipoRegistro;

    private List<CtrlLibroVariosConsulta> listaRcx;
    //lista de la tabla de oficinas
    private List<Oficina> listaOficinas;
    private Oficina oficinaSeleciona;

    private CtrlLibroVariosConsulta rcxSeleccionado;

    //varisbles generales del proceso
    private String consulta;
    private Query query;

    private JpaGenericController<LibroVarios> daolibroVarios;
    private JpaGenericController<AudTabla> daoAudTabla;
    private JpaGenericController<AudColumna> daoAudColumna;
    private OficinaDao daoOficina =  new  OficinaDao();
    private AuditoriaDAO auditoriaDao;
    private boolean renderTablaResultado;
    private boolean renderAreaFiltro;
    private boolean estadoImpresion;
    private boolean renderBotonReimprimir;
    private boolean rendeRadioImpresion;
    private boolean deshabilitarBotonContinuar;

    //Indica si la impresión del libro de varios fue realizada de forma exitosa o no.
    private String impresionExitosa;

    //Objecto utilizado para auditaria 
    private LibroVarios libroVariosAntiguo;

    //Listado de tipos de registros civiles a usar en el proceso.
    private List<TipoRC> tiposRC;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     *
     * <p>Modificación HU-80:</p>
     *
     * <ul>
     * <li>Se valida el perfil administrador central asociado al rol, se realizará búsqueda 
     * de las oficinas que autoriza. Además, se realiza la instancia daoAudTabla, daoAudColumna.</li>
     * </ul>
     *
     * <p>Autor: Carlos Tafur - 2023/11/21.</p>
     */
    @PostConstruct
    public void init() {

        //Obtener información del usuario
        usuario = (SgrUsuario) super.getFromSession("usuario");
        oficina = usuario.getIdOficina();

        //oficinas del usuario
        
        //HU-80 Comienzo.
        auditoriaDao = new AuditoriaDAO();
        daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        daoAudTabla =  new JpaGenericController<>(AudTabla.class);
        daoAudColumna = new JpaGenericController<>(AudColumna.class);
        //HU-80 Fin.

        oficinaUsuario = new ArrayList<>();
        if (super.getPerfil(usuario).equals(TIPO_ROL_FUNCIONARIOS_RCX)
                || super.getPerfil(usuario).equals(TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            oficinaUsuario.add(oficina.getCodOficina());
        }

        //HU-80 Comienzo.
        if (super.getPerfil(usuario).equals(TIPO_GRUPO_ADMINISTRADOR_CENTRAL)) {
            perfilAdministradorCentral = true;
            oficinaUsuario.add(oficina.getCodOficina());
            listaOficinas = daoOficina.buscarTodos();
        }
        //HU-80 Fin.

        this.proceso = "VL-1";
    }

    /**
     * Validar la forma en que se va a grabar el libro de varios
     *
     * Leonardo Herrera Rojas - 16-04-2016
     * <p>
     * HU-80
     * Modificación: Se anticipa la búsqueda de opciones de sexo para en los dos
     * tipos de proceso para poder visualizar esta lista. Además, se actualiza la
     * presentación de la vista según la opción seleccionada del usuario.
     * </p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void validarTipoProceso() {

        if (oficinaUsuario.isEmpty()) {
            mostrarMensajeError("libvar.error.permiso");
            return;
        }

        if (tipoProceso == null || tipoProceso.isEmpty()) {
            mostrarMensajeError("libvar.error.nopro");
            return;
        }

        JpaGenericController<Sexo> jpaSexo = new JpaGenericController<>(Sexo.class);
        listaSexo = jpaSexo.findQuery("Sexo.findAll", null);

        //HU-80 Comienzo.
        if (Integer.parseInt(tipoProceso) == 0) {
            presentarRegistros();
            if (!listaRcx.isEmpty()) {
                renderTablaResultado = true;
                deshabilitarBotonContinuar = true;
            }
        }
        if (Integer.parseInt(tipoProceso) == 1) {
            this.proceso = "VL-2";
            TipoRC t; //alista lista de tipos de registro.
            this.tiposRC = new ArrayList<>();

            t = new TipoRC(TIPO_REGISTRO_DEFUNCION, super.getMessageFormat(
                    CtrlImprimirLibroVarios.MENSAJES_GLOBALES, "tiporc.label.rcd"));
            this.tiposRC.add(t);

            t = new TipoRC(TIPO_REGISTRO_MATRIMONIO, super.getMessageFormat(
                    CtrlImprimirLibroVarios.MENSAJES_GLOBALES, "tiporc.label.rcm"));
            this.tiposRC.add(t);

            t = new TipoRC(TIPO_REGISTRO_NACIMIENTO, super.getMessageFormat(
                    CtrlImprimirLibroVarios.MENSAJES_GLOBALES, "tiporc.label.rcn"));
            tiposRC.add(t);
        }
        //HU-80 Fin.
    }

    /**
     * Presentar los registros pendientes de generar libro de varios
     *
     * Leonardo Herrera Rojas - 16-04-2016
     * <p>
     * HU-80
     * Modificación: Se actualiza el flujo de consulta para el tipo de 
     * proceso y el manejo de los resultados de búsqueda.
     * </p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void presentarRegistros() {
        listaRcx = new ArrayList<>();

        //HU-80 Comienzo.
        if (Integer.parseInt(tipoProceso) == 0) {
            consultarRCD();
            consultarRCM();
            consultarRCN();
        }

        if (listaRcx.isEmpty()) {
            renderTablaResultado = false;
            mostrarMensajeError("libvar.error.sinreg");
        } else {
            //Retira la vista de estado de impresion 
            this.proceso = "0";
        }
        //HU-80 Fin.
    }

    /**
     * HU-80 
     * Maneja la presentación de la visualización
     * del formulario de consulta de libro de varios.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void presentarAreaConsulta() {
        renderAreaFiltro = true;
        //Retira la vista de estado de impresion 
        this.proceso = "0";
    }

    /**
     * generar en formato PDF el libro de varios del registro seleccionado
     *
     * Leonardo Herrera Rojas - 21-04-2016
     * <p>
     * HU-80
     * Modificación: Se agrega validación de estado de reimpresión.
     * Además cambia la funcionalidad de única impresión por la habilitación 
     * de opción de reimpresión del libro de varios.
     * </p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void validarSeleccion() {
        //validar si se selecciono un registro para procesar
        if (rcxSeleccionado == null) {
            deshabilitarBotonContinuar = true;
            mostrarMensajeError("libvar.error.norcx");
            return;
        }
        
         //HU-80 Comienzo.
        //realizara validacion en reimpresion
        if ( libroVariosAntiguo != null && libroVariosAntiguo.getReimpreso() &&
                libroVariosAntiguo.getIdRcx().equals(rcxSeleccionado.getIdRcx())) {
                rcxSeleccionado = null;
                mostrarMensajeError("libvar.label.estadoreimpreso");
                return;
        }

        impresionExitosa = null;
        rendeRadioImpresion = false;
        imprimirLibro();
        //HU-80 Fin.
    }

    /**
     * generar en formato PDF el libro de varios del registro seleccionado
     *
     * Leonardo Herrera Rojas - 21-04-2016
     *
     * Modificado: Tomar las imágenes de funcionario y declarante directamente
     * de la base de datos y no de archivos externos.
     *
     * Leonardo Herrera Rojas - 05-09-2017
     * 
     * Modificado: Enviar al reporte del libro de varios la información
     *             correspondiente el tipo de dedo del declarante
     * 
     * Leonardo Herrera Rojas - 31-08-2019
     * 
     * Modificado: Validar que cuando el declarante sea diferente al padre en 
     *             RCN se presente la información del  padre en el reporte
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     *<p>
     * HU-80
     * Modificado: Se almacena el documento PDF generado en el sistema.
     * </p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void imprimirLibro() {
        try {

            //Consultar la informacion del libro de varios del registro seleccionado
            LibroVarios libroVarios = rcxSeleccionado.getLibro();
            tipoRegistro = libroVarios.getTipoRcx();

            //HU-80 Comienzo.
            //Almacena los datos para Auditoria
             libroVariosAntiguo = (LibroVarios) libroVarios.clone();
            
            //Valida si la impresion del libro de varios ha sido creado.
            //en el caso de primera impresion sera false y tomara la creacion actual del PDF
            //en el caso de la reimpresion sera lo contrario buscara el PDF en el sistema  
            boolean existePDF = generarLibroVariosAlmacenado();
            if (!existePDF) {
            //HU-80 Fin.

            //parametros del reporte
            Map parametros = new HashMap();
            parametros.put("TIPO_RCX", tipoRegistro);

            parametros.put("SERIAL", rcxSeleccionado.getSerial() != null ? rcxSeleccionado.getSerial() : "");
            parametros.put("DIA_INS", DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "dd"));
            parametros.put("MES_INS", DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "MMM"));
            parametros.put("ANO_INS", DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "yyyy"));

            parametros.put("DIA_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "dd"));
            parametros.put("MES_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "MMM"));
            parametros.put("ANO_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "yyyy"));

            parametros.put("CLASE_DOC", libroVarios.getClaseDocReg() != null ? libroVarios.getClaseDocReg() : "");
            if (libroVarios.getClaseDocReg() != null && !libroVarios.getClaseDocReg().isEmpty()) {
                parametros.put("NUM_DOC", libroVarios.getNumDocReg());
                parametros.put("DIA_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "dd"));
                parametros.put("MES_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "MMM"));
                parametros.put("ANO_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "yyyy"));
            } else {
                parametros.put("NUM_DOC", "");
                parametros.put("DIA_DOC", "");
                parametros.put("MES_DOC", "");
                parametros.put("ANO_DOC", "");
            }
            parametros.put("OFI_DOC", libroVarios.getOfiDocReg() != null ? libroVarios.getOfiDocReg() : "");

            parametros.put("OFICINA", rcxSeleccionado.getOficina().getDescripcion());
            //hallar un municipio de la oficina
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
            Mpio m = daoMpio.find("Mpio.findByLugar",
                    new String[]{"pais", "depto", "mpio"},
                    this.rcxSeleccionado.getOficina().getPais(),
                    this.rcxSeleccionado.getOficina().getDepto(),
                    this.rcxSeleccionado.getOficina().getMpio());
            rcxSeleccionado.getOficina().setMpioDescripcion(m != null ? m.getDescripcion() : "");
            parametros.put("CIUDAD_OFICINA", rcxSeleccionado.getOficina().getMpioDescripcion());
            if (!tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                parametros.put("PERSONAS", rcxSeleccionado.getInscrito() + " - " + rcxSeleccionado.getIdInscrito());
            } else {
                parametros.put("PERSONAS", "");
            }

            if (rcxSeleccionado.getLibro().getClaseDocDeclarante() != null) {
                if (rcxSeleccionado.getLibro().getNombre1Declarante() == null) {
                    rcxSeleccionado.getLibro().setNombre1Declarante("");
                }
                if (rcxSeleccionado.getLibro().getNombre2Declarante() == null) {
                    rcxSeleccionado.getLibro().setNombre2Declarante("");
                }
                if (rcxSeleccionado.getLibro().getApellido1Declarante() == null) {
                    rcxSeleccionado.getLibro().setApellido1Declarante("");
                }
                if (rcxSeleccionado.getLibro().getApellido2Declarante() == null) {
                    rcxSeleccionado.getLibro().setApellido2Declarante("");
                }
                parametros.put("DECLARANTE", rcxSeleccionado.getLibro().getNombre1Declarante() + " " + rcxSeleccionado.getLibro().getNombre2Declarante() + " " + rcxSeleccionado.getLibro().getApellido1Declarante() + " " + rcxSeleccionado.getLibro().getApellido2Declarante());
                parametros.put("ID_DECLARANTE", rcxSeleccionado.getLibro().getClaseDocDeclarante().getClaseDoc() + " " + rcxSeleccionado.getLibro().getNumDocDeclarante());
            } else {
                parametros.put("DECLARANTE", "");
                parametros.put("ID_DECLARANTE", "");
            }
            
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                if (rcxSeleccionado.getRcn() != null) {
                    Rcn rcn = rcxSeleccionado.getRcn();
                    if (rcn.getReconocimientoPaterno() != null && rcn.getReconocimientoPaterno().toString().equals("1")) {
                        if (rcn.getClaseDocIdentidadPadre() != null) {
                            parametros.put("DECLARANTE", rcn.getPrimerNombrePadre()+ " " + rcn.getSegundoNombrePadre()+ " " + rcn.getPrimerApellidoPadre()+ " " + rcn.getSegundoApellidoPadre());
                            parametros.put("ID_DECLARANTE", rcn.getClaseDocIdentidadPadre().getClaseDoc() + " " + rcn.getNumeroDocIdentidadPadre());
                        }
                    }
                }
            }
            //validar la informacion de hijos lejitimos
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))
                    && (libroVarios.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                    || libroVarios.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

                if (rcxSeleccionado.getRcm() != null) {

                    Rcm rcmSeleccionado = rcxSeleccionado.getRcm();
                    for (int i = 0; i < rcmSeleccionado.getHijosLegitimos().size(); i++) {
                        if (!validarHijoLegitimo(rcmSeleccionado.getHijosLegitimos().get(i))) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "libvar.error.malhijo", FacesMessage.SEVERITY_ERROR);
                            return;
                        }
                    }

                    List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();
                    listaHijoLegitimo = rcmSeleccionado.getHijosLegitimos();

                    //Actualizar los nombres de los afectados
                    for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                        parametros.put("PERSONAS", parametros.get("PERSONAS") + "- " + hijoLegitimo.getPrimerNombre() + " " + hijoLegitimo.getSegundoNombre() + " " + hijoLegitimo.getPrimerApellido() + " " + hijoLegitimo.getSegundoApellido() + " " + hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc() + " " + hijoLegitimo.getNumeroDocIdentidadInscrito());
                    }
                } else {

                    List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();

                    try {
                        HijoLegitimo hijo1 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados1());
                        if (hijo1 != null) {
                            listaHijoLegitimo.add(hijo1);
                        }
                        HijoLegitimo hijo2 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados2());
                        if (hijo2 != null) {
                            listaHijoLegitimo.add(hijo2);
                        }
                        HijoLegitimo hijo3 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados3());
                        if (hijo3 != null) {
                            listaHijoLegitimo.add(hijo3);
                        }
                        HijoLegitimo hijo4 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados4());
                        if (hijo4 != null) {
                            listaHijoLegitimo.add(hijo4);
                        }
                        HijoLegitimo hijo5 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados5());
                        if (hijo5 != null) {
                            listaHijoLegitimo.add(hijo5);
                        }
                        HijoLegitimo hijo6 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados6());
                        if (hijo6 != null) {
                            listaHijoLegitimo.add(hijo6);
                        }
                        HijoLegitimo hijo7 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados7());
                        if (hijo7 != null) {
                            listaHijoLegitimo.add(hijo7);
                        }
                        HijoLegitimo hijo8 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados8());
                        if (hijo8 != null) {
                            listaHijoLegitimo.add(hijo8);
                        }
                    } catch (Exception e) {
                        listaHijoLegitimo.clear();
                    }

                    //Actualizar los nombres de los afectados
                    for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                        parametros.put("PERSONAS", parametros.get("PERSONAS") + "- " + hijoLegitimo.getPrimerNombre() + " " + hijoLegitimo.getSegundoNombre() + " " + hijoLegitimo.getPrimerApellido() + " " + hijoLegitimo.getSegundoApellido() + " " + hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc() + " " + hijoLegitimo.getNumeroDocIdentidadInscrito());
                    }
                }
            }

            parametros.put("PERSONAS", parametros.get("PERSONAS") + " " + libroVarios.getDescBeneficiarios());
            parametros.put("PERSONAS", parametros.get("PERSONAS").toString().replaceAll("null", ""));
            String observaciones=libroVarios.getObservaciones();
            String observacionesN="";
            String[] observacion=observaciones.split(",");
            observaciones="";
            for(int i=0;i<observacion.length;i++){
                observaciones=observaciones+observacion[i]+"\n";
            }
            
            if(libroVarios.getIdActo().getCodActo()==1){
                JpaGenericController<Firmahuellaimplicados> jpaFirmaHuellaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
                Firmahuellaimplicados declarante = jpaFirmaHuellaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx",
                    new String[]{"idRcx","tipoRcx", "tipoImplicado"}, libroVarios.getIdRcx(), "RCN","DE");
                try{
                    if(declarante.getDificultadHuella()!=null && !declarante.getDificultadHuella().isEmpty()){
						observacionesN=observacionesN+declarante.getDificultadHuella()+" Declarante"+"\n";
                    } 
                }catch(Exception err){}
                try{
                    if(declarante.getDificultadFirma()!=null && !declarante.getDificultadFirma().isEmpty()){
						observacionesN=observacionesN+declarante.getDificultadFirma()+" Declarante"+"\n";
                    } 
                }catch(Exception err){}
            }
            observacionesN=observacionesN+observaciones;
            parametros.put("OBSERVACIONES", observacionesN);
            parametros.put("NUM_LIBRO", libroVarios.getNumLibro());
            parametros.put("ACTO", libroVarios.getIdActo().getDescripcion());

            if (rcxSeleccionado.getSerial() != null && rcxSeleccionado.getFechaInscripcion() != null) {
                //Consultar la informacion del libro de varios del registro seleccionado
                JpaGenericController<Capturafirmalibrovarios> jpaCapturafirmalibrovarios = new JpaGenericController<Capturafirmalibrovarios>(Capturafirmalibrovarios.class);
                Capturafirmalibrovarios firmaHuella = jpaCapturafirmalibrovarios.find("Capturafirmalibrovarios.findBySerialFechaInscTipo", new String[]{"serial", "fechaInscripcion", "tipoRegistro"}, rcxSeleccionado.getSerial(), rcxSeleccionado.getFechaInscripcion(), tipoRegistro);

                if (firmaHuella != null) {
                    if (firmaHuella.getNombresApellidosResponsable() == null) {
                        firmaHuella.setNombresApellidosResponsable("");
                    }
                    parametros.put("RESPONSABLE", firmaHuella.getNombresApellidosResponsable());

                    InputStream inputStreamImagen;
                    if (firmaHuella.getFirmaResponsable() != null) {
                        inputStreamImagen = new ByteArrayInputStream(firmaHuella.getFirmaResponsable());
                        if (firmaHuella.getFirmaResponsable().length > 0) {
                            parametros.put("FIRMA_RESPONSABLE", inputStreamImagen);
                        }
                    
                    
                        inputStreamImagen = new ByteArrayInputStream(firmaHuella.getFirmaResponsable());
                        if (firmaHuella.getFirmaResponsable().length > 0) {
                            parametros.put("FIRMA_RESPONSABLE_ABAJO", inputStreamImagen);
                        }
                    }

                    if (firmaHuella.getFirmaDeclarante() != null) {
                        inputStreamImagen = new ByteArrayInputStream(firmaHuella.getFirmaDeclarante());
                        if (firmaHuella.getFirmaDeclarante().length > 0) {
                            parametros.put("FIRMA_DECLARANTE", inputStreamImagen);
                        }
                    }

                    if (firmaHuella.getHuellaDeclarante() != null) {
                        inputStreamImagen = new ByteArrayInputStream(firmaHuella.getHuellaDeclarante());
                        if (firmaHuella.getHuellaDeclarante().length > 0) {
                            parametros.put("HUELLA_DECLARANTE", inputStreamImagen);
                            parametros.put("DEDO_DECLARANTE", firmaHuella.getDedoDeclarante());
                        }
                    }
                    
                    if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                        if (rcxSeleccionado.getRcn() != null) {
                            Rcn rcn = rcxSeleccionado.getRcn();
                            if (rcn.getReconocimientoPaterno() != null && rcn.getReconocimientoPaterno().toString().equals("1")) {
                                if (rcn.getClaseDocIdentidadPadre() != null) {
                                    InputStream imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                            rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(),
                                            rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                                    InputStream imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                            rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(),
                                            rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                                    String tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO,
                                            rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(),
                                            rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                        
                                    if (imagenFirmaDeclarante != null) {
                                        parametros.put("FIRMA_DECLARANTE", imagenFirmaDeclarante);
                                    }

                                    if (imagenHuella != null) {
                                        parametros.put("HUELLA_DECLARANTE", imagenHuella);
                                        parametros.put("DEDO_DECLARANTE", tipoDedo);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    parametros.put("RESPONSABLE", "");
                }
            } else {
                parametros.put("RESPONSABLE", "");
            }

            String reporte = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/libroVarios.jasper");

            JasperPrint print = JasperFillManager.fillReport(reporte, parametros, new JREmptyDataSource());

            for (int i = print.getPages().size() - 1; i >= 0; i--) {
                JRPrintPage page = print.getPages().get(i);
                if (page.getElements() == null || page.getElements().isEmpty()) {
                    print.getPages().remove(i);
                }
            }

            HttpServletResponse httpServletResponse
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            httpServletResponse.setContentType("application/pdf");
            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"libroVarios.pdf\"");

            ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

            JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

            FacesContext.getCurrentInstance().responseComplete();
            //HU-80 Comienzo.
            //se consulta la ruta base para almacenar PDF
            String rutaAlmacenarPdf = obtenerRutaLibroVariosPDF();
            File rutaBase = new File(rutaAlmacenarPdf);
            if (rutaBase.exists() == false) {
                rutaBase.mkdir();
            }
            //Si el folder de la oficina no existe, crearlo
            rutaAlmacenarPdf += rcxSeleccionado.getOficina().getCodOficina();
            File folder = new File(rutaAlmacenarPdf);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            //Si el folder del tipo de registro no existe, crearlo
            rutaAlmacenarPdf +=  "/" + DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "yyyy");
            folder = new File(rutaAlmacenarPdf);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            rutaAlmacenarPdf +=  "/" + DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "MM");
            folder = new File(rutaAlmacenarPdf);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            String nombreArchivoPdf = rcxSeleccionado.getLibro().getIdLibroVarios() + ".pdf";

            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
            exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/" + nombreArchivoPdf));
            exporter.setParameter(JRPdfExporterParameter.METADATA_KEYWORDS, "");
            exporter.exportReport();
            }

            //actualizar los datos
            libroVarios.setOficinaImpresion(oficina);
            libroVarios.setUsuarioImpresion(usuario.getLogin());
            if (rcxSeleccionado.getLibro().getTotalImpresion() == null) rcxSeleccionado.getLibro().setTotalImpresion(0) ;
            libroVarios.setTotalImpresion(rcxSeleccionado.getLibro().getTotalImpresion() + 1);
            if (estadoImpresion) libroVarios.setReimpreso(true);
            daolibroVarios.edit(libroVarios);
            auditoriaLibroVarios();
            //HU-80 Fin.
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error grabando datos: ", e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
        }
    }

    /**
     * HU-80 
     * Consulta ruta base para almacenar documento PDF libro de varios.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     * @return String Valor de consulta.
     */
    private String obtenerRutaLibroVariosPDF() {
        String ruta = "";
        try {
            JpaGenericController<Parametro> parametro = new JpaGenericController<>();
            Integer id = Integer.valueOf(PropertyGetter.getConfigProperty("RUTA_PDF_LIBRO_DE_VARIOS"));
            Parametro param = parametro.find("Parametro.findById", new String[]{"listId"}, id);
            ruta = param.getValor();
        } catch (NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return ruta;
    }

    /**
     * HU-80 
     * Gestiona la respuesta del usuario del mensaje confirmación de impresión. 
     * realiza la auditoria del libro de varios cuando es exitosa la impresión.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void radioConfirmarImpresion() {
        try {
            if ((rcxSeleccionado == null) || (this.getImpresionExitosa() != null && this.getImpresionExitosa().equals("S"))) {
                RequestContext.getCurrentInstance().execute("PF('imprimirRCDialog').hide();");
                RequestContext.getCurrentInstance().update("form:imprimirRCDialog");
                impresionExitosa = null;
                renderBotonReimprimir = false;
                LibroVarios actualizarLibroVarios = rcxSeleccionado.getLibro();
                actualizarLibroVarios.setFechaImpresion(new Date());
                //Permite controlar el estado de reimpreso 
                if (libroVariosAntiguo.getFechaImpresion() != null) {
                    libroVariosAntiguo.setReimpreso(true);
                    actualizarLibroVarios.setReimpreso(true);                   
                }
                daolibroVarios.edit(actualizarLibroVarios);
            } else {
                renderBotonReimprimir = true;
                rendeRadioImpresion = true;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * HU-80 
     * Gestiona la respuesta del usuario del mensaje confirmación de reimpresión
     * realiza la auditoria del libro de varios cuando es exitosa la reimpresión.
     * <p>
     * Autor: Carlos Tafur - 21-11-2023.
     */
    public void radioConfirmarReImpresion() {
        try {
            if ((rcxSeleccionado == null) || (this.getImpresionExitosa() != null && this.getImpresionExitosa().equals("S"))) {
                RequestContext.getCurrentInstance().execute("PF('confirmacionReimpresion').hide();");
                RequestContext.getCurrentInstance().update("form:confirmacionReimpresion");
                renderBotonReimprimir = false;
                rendeRadioImpresion = false;
                LibroVarios actualizarLibroVarios = rcxSeleccionado.getLibro();
                actualizarLibroVarios.setFechaImpresion(new Date());
              
                //Permite controlar el estado de reimpreso 
                if (libroVariosAntiguo.getFechaImpresion() != null) {
                    libroVariosAntiguo.setReimpreso(true);
                    actualizarLibroVarios.setReimpreso(true);
                }
                 daolibroVarios.edit(actualizarLibroVarios);
            } else {
                RequestContext.getCurrentInstance().execute("PF('imprimirRCDialog').show();");
                renderBotonReimprimir = true;
            }
            impresionExitosa = null;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * HU-80 
     * Realiza la búsqueda del PDF almacenado en el sistema, actualiza tabla 
     * libro de varios y llama al proceso de auditoría del libro de varios.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void reImpresionLibro() {
        renderBotonReimprimir = true;
        try {
            impresionExitosa = null;
            if (generarLibroVariosAlmacenado()) {
                LibroVarios actualizarLibroVarios = rcxSeleccionado.getLibro();
                actualizarLibroVarios.setTotalImpresion(rcxSeleccionado.getLibro().getTotalImpresion() + 1);
                daolibroVarios.edit(actualizarLibroVarios);
            } 
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
    }

    /**
     * HU-80 
     * Realiza búsqueda del archivo que esta almacenado en el sistema.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     * @return Resultado de proceso.
     */
    private boolean generarLibroVariosAlmacenado() {
        boolean existePDF = false;
        String rutaPdf = obtenerRutaLibroVariosPDF();
        rutaPdf += rcxSeleccionado.getOficina().getCodOficina() + "/"
                + DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "yyyy") + "/"
                + DateOperations.getFechaFormateada(rcxSeleccionado.getFechaInscripcion(), "MM");
        String nombreArchivo = rcxSeleccionado.getLibro().getIdLibroVarios() + ".pdf";

        File rutaBuscar = new File(rutaPdf, nombreArchivo);
        if (!rutaBuscar.exists()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_WARN, "Adverticia: La ruta del archivo no existe", null));
            LOG.log(Level.WARNING, "No se encontro la ruta {0}", rutaPdf);
            return existePDF;
        }

        try (InputStream inputStream = FileUtils.openInputStream(new File(rutaPdf, nombreArchivo));) {
            existePDF = true;
            byte[] bytesPdfGenerado = IOUtils.toByteArray(inputStream);
            FacesContext faces = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) faces.getExternalContext().getResponse();
            response.setContentType("application/pdf");
            response.setContentLength(bytesPdfGenerado.length);
            response.setHeader("Content-disposition", "attachment; filename=\"libroVarios.pdf\"");

            ServletOutputStream out;
            out = response.getOutputStream();
            out.write(bytesPdfGenerado);
            out.flush();
            out.close();
            faces.responseComplete();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, ex.getMessage());
        }
        return existePDF;
    }

    /**
     * HU-80 
     * Prepara datos que se enviara para generación de auditoría.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    private void auditoriaLibroVarios() {
        String fechaImpresionAntigua = libroVariosAntiguo.getFechaImpresion() == null
                ? null : DateOperations.getFechaFormateada(libroVariosAntiguo.getFechaImpresion(),
                        DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS);
        String fechaImpresionNueva = DateOperations.getFechaFormateada(new Date(),
                DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS);
        String oficinaImpresionAntigua = libroVariosAntiguo.getOficinaImpresion() == null
                ? null : libroVariosAntiguo.getOficinaImpresion().getCodOficina();
        String usuarioImpresionAntigua = libroVariosAntiguo.getUsuarioImpresion() == null
                ? null : libroVariosAntiguo.getUsuarioImpresion();

        generarAuditoriaLibroVarios("AUD_COLUMNA_FECHA_IMPRESION", fechaImpresionAntigua, fechaImpresionNueva);
        generarAuditoriaLibroVarios("AUD_COLUMNA_USUARIO_IMPRESION", usuarioImpresionAntigua,
                rcxSeleccionado.getLibro().getUsuarioImpresion());
        generarAuditoriaLibroVarios("AUD_COLUMNA_OFICINA_IMPRESION", oficinaImpresionAntigua,
                rcxSeleccionado.getLibro().getOficinaImpresion().getCodOficina());
    }

    /**
     * HU-80 
     * Realiza la auditoría del libro de varios.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     * @param columna trae el tipo de dato que se modifico.
     * @param valorAnterior trae el valor que se encontraba almacenado previamente en la base de datos.
     * @param valorNuevo trae el nuevo valor que se asigno al dato en la base de datos.
     */
    private void generarAuditoriaLibroVarios(String columna, String valorAnterior, String valorNuevo) {
        try {
            List<AudTabla> audTabla = (List<AudTabla>) daoAudTabla.findQuery("AudTabla.findByCodigo",
                    new String[]{"codigo"}, PropertyGetter.getConfigProperty("TABLA_LIBRO_VARIOS"));
            List<AudColumna> audColumna = (List<AudColumna>) daoAudColumna.findQuery("AudColumna.findByCodigo",
                    new String[]{"codigo"}, PropertyGetter.getConfigProperty(columna));

            Auditoria auditoria = new Auditoria();
            auditoria.setFechaCambio(new Date());
            auditoria.setIdUsuario(usuario);
            auditoria.setIdTabla(new AudTabla(audTabla.iterator().next().getId()));
            auditoria.setIdColumna(new AudColumna(audColumna.iterator().next().getId()));
            if (valorAnterior != null) auditoria.setValorAnterior(valorAnterior);
            auditoria.setValorNuevo(valorNuevo);
            auditoria.setIdRegistroModificado(rcxSeleccionado.getIdRcx().longValue());
            auditoriaDao.create(auditoria);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
        }
    }

    /**
     * HU-80 
     * Gestiona la validación de campos de formulario de consulta y realiza
     * la búsqueda del libro de varios según los criterios ingresados.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     * @return String valor de validación.
     */
    public String consultarLibroVarios() {
        boolean error = false;

        if (Utilidades.isEmptyOrNullable(tipoRegistro)) {
            mostrarMensajeError("libvar.error.notipo");
            error = true;
        }

        //Se valida que este seleccionado al menos un parametro de consulta.
        if (Utilidades.isEmptyOrNullable(serial)
                && this.fechaInscripcion == null
                && Utilidades.isEmptyOrNullable(apellido1)
                && Utilidades.isEmptyOrNullable(apellido2)
                && Utilidades.isEmptyOrNullable(nombre1)
                && Utilidades.isEmptyOrNullable(nombre2)
                && this.fechaActo == null && this.sexo == null) {
            mostrarMensajeError("impresion.error.sin.datos");
            error = true;
        }

        if (error) return "";

        error = false;

        //Se valida si la consulta es por nasf.
        if (Utilidades.isEmptyOrNullable(serial)
                && this.fechaInscripcion == null) {
            if (!Utilidades.isEmptyOrNullable(apellido1)) {
                if (Utilidades.isEmptyOrNullable(nombre1)) {
                    mostrarMensajeError("libvar.error.sinnombre1");
                    error = true;
                }

                if (this.fechaActo == null) {
                    mostrarMensajeError("libvar.error.sinfechaact");
                    error = true;
                }

                if (this.sexo == null) {
                    mostrarMensajeError("libvar.error.sinsexo");
                    error = true;
                }
            } else if (!Utilidades.isEmptyOrNullable(nombre1)) {
                if (Utilidades.isEmptyOrNullable(apellido1)) {
                    mostrarMensajeError("libvar.error.sinapellido1");
                    error = true;
                }

                if (this.fechaActo == null) {
                    mostrarMensajeError("libvar.error.sinfechaact");
                    error = true;
                }

                if (this.sexo == null) {
                    mostrarMensajeError("libvar.error.sinsexo");
                    error = true;
                }
            } else if (this.fechaActo != null) {
                if (Utilidades.isEmptyOrNullable(apellido1)) {
                    mostrarMensajeError("libvar.error.sinapellido1");
                    error = true;
                }

                if (Utilidades.isEmptyOrNullable(nombre1)) {
                    mostrarMensajeError("libvar.error.sinnombre1");
                    error = true;
                }

                if (this.sexo == null) {
                    mostrarMensajeError("libvar.error.sinsexo");
                    error = true;
                }
            } else if (this.sexo != null) {
                if (Utilidades.isEmptyOrNullable(apellido1)) {
                    mostrarMensajeError("libvar.error.sinapellido1");
                    error = true;
                }

                if (Utilidades.isEmptyOrNullable(nombre1)) {
                    mostrarMensajeError("libvar.error.sinnombre1");
                    error = true;
                }

                if (this.fechaActo == null) {
                    mostrarMensajeError("libvar.error.sinfechaact");
                    error = true;
                }
            }
        }

        if (perfilAdministradorCentral && oficinaSeleciona == null){
            mostrarMensajeError("oficina.seleccion.una.error");
            error = true;
        } else if (perfilAdministradorCentral && oficinaSeleciona != null) {
            oficinaUsuario = new ArrayList<>();
            //Se buscan las oficinas adscritas segun el la oficina selecionada
            List<Oficina> oficinasAdscritas = daoOficina.findQuery("Oficina.findByOficinaAutoriza",
                    new String[]{"oficinaAutoriza"}, oficinaSeleciona.getCodOficina());

            oficinasAdscritas.forEach(e -> oficinaUsuario.add(e.getCodOficina()));
            oficinaUsuario.add(oficinaSeleciona.getCodOficina());
        }

        if (error) return "";

        if (tipoRegistro != null) {
            listaRcx = new ArrayList<>();

            //validacion de busqueda por nafs
            if ((Utilidades.isEmptyOrNullable(serial) && fechaInscripcion == null) && (!Utilidades.isEmptyOrNullable(apellido1)
                    && !Utilidades.isEmptyOrNullable(nombre1) && fechaActo != null && sexo != null)) {
                buscaPorSerial = false;
                apellido1 = apellido1.trim().toUpperCase();
                nombre1 = nombre1.trim().toUpperCase();
                apellido2 = !apellido2.isEmpty() ? apellido2.trim().toUpperCase() : apellido2;
                nombre2 = !nombre2.isEmpty() ? nombre2.trim().toUpperCase() : nombre2;
            }

            //validacion de busqueda por serial
            if ((!Utilidades.isEmptyOrNullable(serial) || fechaInscripcion != null) && (Utilidades.isEmptyOrNullable(apellido1)
                    && Utilidades.isEmptyOrNullable(nombre1) && fechaActo == null && sexo == null)) {
                buscaPorSerial = true;
            }

            if (tipoRegistro.equals(TIPO_REGISTRO_DEFUNCION)) {
                consultarRCD();
            } else if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)) {
                consultarRCM();
            } else if (tipoRegistro.equals(TIPO_REGISTRO_NACIMIENTO)) {
                consultarRCN();
            }
        }

         if (listaRcx.isEmpty()){
            mostrarMensajeError("libvar.error.sinreg");
        } else {
            renderAreaFiltro = false;
            renderTablaResultado = true;
            deshabilitarBotonContinuar = true;
        }
        return "";
    }
    
   /**
     * HU-80
     * Permite la habilitación del botón continuar de la tabla de resultados de consulta.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     */
    public void sorSeleccionOpcionListener() {
        if (rcxSeleccionado != null) {
            deshabilitarBotonContinuar = false;
        }
    }

    /**
     * HU-80 
     * Genera la presentación de mensaje de error.
     * <p>
     * Autor: Carlos Tafur - 2023/11/21.
     * @param mensaje a mostrar.
     */
   public void mostrarMensajeError (String mensaje){  
        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                mensaje, FacesMessage.SEVERITY_ERROR);
    }

    /**
     * validar la información obtenida de los hijos legítimos en un RCM
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * 2017-09-29<br>
     * José Polo.
     * </p>
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    private Boolean validarHijoLegitimo(HijoLegitimo hijo) {
        try {
            if (hijo.getSerial() != null && hijo.getFechaInscripcion() != null) {
                String serial = hijo.getSerial();

                //validar serial
                if (serial != null && serial.length() < 10) {
                    String str = "";
                    for (int i = 1; i <= (10 - serial.length()); i++) {
                        str += "0";
                    }
                    serial = str + serial;
                }

                JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

                Map<String, Object> map = new HashMap<String, Object>();

                map.put("serial", serial);
                map.put("fechaInscripcion", hijo.getFechaInscripcion());

                SircRCNNuip sircRCNNuip = null;

                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class,
                            this.oficina, this.usuario.getLogin());
                    sircRCNNuip = jpaSircRCNNuip.find("SircRCNNuip.findBySerialAndFechaInscripcion", map);
                } else {
                    List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, hijo.getFechaInscripcion());
                    if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                        if (sircRCNNuipList.size() > 0) {
                            Object[] messageArguments = {"CtrlImprimirLibroVarios.validarHijoLegitimo", serial + " fechaInscrip "
                                + hijo.getFechaInscripcion()};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        sircRCNNuip = sircRCNNuipList.get(0);
                    }
                }

                if (sircRCNNuip != null) {
                    if (sircRCNNuip.getClaseDoc() != null && !sircRCNNuip.getClaseDoc().isEmpty()) {
                        ClaseDoc c = jpaClaseDoc.find(sircRCNNuip.getClaseDoc());

                        if (c == null) {
                            c = jpaClaseDoc.find(PropertyGetter.getConfigProperty("OTRO"));
                        }

                        hijo.setClaseDocIdentidadInscrito(c);
                    } else {
                        hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                    }

                    hijo.setNumeroDocIdentidadInscrito(sircRCNNuip.getNUIPNumerico() != null ? sircRCNNuip.getNUIPNumerico() : "");
                    hijo.setPrimerApellido(sircRCNNuip.getApellido1());
                    hijo.setPrimerNombre(sircRCNNuip.getNombre1());
                    hijo.setSegundoApellido(sircRCNNuip.getApellido2());
                    hijo.setSegundoNombre(sircRCNNuip.getNombre2());
                } else {
                    SircRCNNip sircRCNNip = null;
                    if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class,
                        this.oficina, this.usuario.getLogin());
                    sircRCNNip = jpaSircRCNNip.find("SircRCNNip.findBySerialAndFechaInscripcion", map);
                    } else {
                        List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, hijo.getFechaInscripcion());
                        if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                            if (sircRCNNipList.size() > 0) {
                                Object[] messageArguments = {"CtrlImprimirLibroVarios.validarHijoLegitimo", serial + " fechaInscrip "
                                    + hijo.getFechaInscripcion()};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            sircRCNNip = sircRCNNipList.get(0);
                        }
                    }
                    
                    if (sircRCNNip != null) {
                        if (sircRCNNip.getClaseDoc() != null && !sircRCNNip.getClaseDoc().isEmpty()) {
                            ClaseDoc c = jpaClaseDoc.find(sircRCNNip.getClaseDoc());

                            if (c == null) {
                                c = jpaClaseDoc.find(PropertyGetter.getConfigProperty("OTRO"));
                            }

                            hijo.setClaseDocIdentidadInscrito(c);
                        } else {
                            hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                        }

                        hijo.setNumeroDocIdentidadInscrito(sircRCNNip.getNip() != null ? sircRCNNip.getNip() : "");
                        hijo.setPrimerApellido(sircRCNNip.getApellido1());
                        hijo.setPrimerNombre(sircRCNNip.getNombre1());
                        hijo.setSegundoApellido(sircRCNNip.getApellido2());
                        hijo.setSegundoNombre(sircRCNNip.getNombre2());
                    } else {
                        map.put("serial", hijo.getSerial());
                        Rcn rcn = jpaRcn.find("Rcn.findBySerialAndFechaInscripcion", map);

                        if (rcn != null) {
                            if (rcn.getClaseDocIdentidadInscrito() != null) {
                                ClaseDoc c = jpaClaseDoc.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());

                                if (c == null) {
                                    c = jpaClaseDoc.find(PropertyGetter.getConfigProperty("OTRO"));
                                }

                                hijo.setClaseDocIdentidadInscrito(c);
                            } else {
                                hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(PropertyGetter.getConfigProperty("SIN_INFORMACION")));
                            }

                            hijo.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            hijo.setPrimerApellido(rcn.getPrimerApellidoInscrito());
                            hijo.setPrimerNombre(rcn.getPrimerNombreInscrito());
                            hijo.setSegundoApellido(rcn.getSegundoApellidoInscrito());
                            hijo.setSegundoNombre(rcn.getSegundoNombreInscrito());
                        } else {
                            return Boolean.FALSE;
                        }
                    }
                }

                return Boolean.TRUE;
            } else {
                return Boolean.FALSE;
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            System.out.println("Error consultando hijo legitimo: " + ex.getMessage());
            return Boolean.FALSE;
        }
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     *
     * <p>Modificación HU-80:</p>
     * <ul>
     * <li>Se agrega flag  estadoImpresion para cuando el usuario requiera 
     * libros varios ya impresos y que su valor de reimpreso sea falso</li>
     * </ul>
     * <p>Autor: Carlos Tafur - 2023/11/21.</p> 
     */
    public void consultarRCD() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<>(Rcd.class);
        EntityManager em = jpaRcd.getEntityManager();
        
         //HU-80 Comienzo.
         if(estadoImpresion ){
            consulta = "SELECT r, l FROM Rcd r, LibroVarios l WHERE  "
                    + " r.idRCD = l.idRcx "
                    + " AND l.tipoRcx = 'RCD'"
                    + " AND l.fechaImpresion IS NOT NULL "
                    + " AND l.reimpreso = FALSE";
        } else {
            consulta = "SELECT r, l FROM Rcd r, LibroVarios l WHERE  "
                    + " r.idRCD = l.idRcx "
                    + " AND l.tipoRcx = 'RCD'"
                    + " AND l.fechaImpresion IS NULL ";
        }

        consulta += " AND ((l.origenLibro = 'Emisión RCX' "
                + "     AND (r.fechaHoraFirmaDigital IS NOT NULL OR r.estadoProceso.codEstados IN (:estadoProceso)) "
                + "     AND (r.codOficinaRCD.codOficina IN (:codOficina1) OR r.codOficinaAutorizaRCD.codOficina IN (:codOficina1))) "
                + " OR (l.origenLibro = 'Nota posterior RCX' "
                + "     AND l.oficinaExpide.codOficina IN (:codOficina2)))";
         //HU-80 Fin.

        if (Integer.parseInt(tipoProceso) > 0) {
            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.apellido1Fallecido = :apellido1"
                        + " AND r.nombre1Fallecido = :nombre1"
                        + " AND r.fechaDefuncion = :fechaActo"
                        + " AND r.sexo.codSexo = :sexo";

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.nombre2Fallecido = :nombre2";
                }

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.apellido2Fallecido = :apellido2";
                }
            }
        }
        query = em.createQuery(consulta);

        query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());
        if (Integer.parseInt(tipoProceso) > 0) {
            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    query.setParameter("serial", serial);
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                query.setParameter("sexo", sexo.getCodSexo());
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }
        }
        List<Object[]> listaRcd = (List<Object[]>) query.getResultList();
        for (Object[] objeto : listaRcd) {
            Rcd rcx = (Rcd) objeto[0];
            LibroVarios libro = (LibroVarios) objeto[1];
            CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
            registro.setId(listaRcx.size() + 1);
            registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
            registro.setFechaActo(rcx.getFechaDefuncion());
            registro.setFechaInscripcion(rcx.getFechaInscripcion());
            registro.setIdRcx(rcx.getIdRCD());
            registro.setInscrito((rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido()).replaceAll("null", ""));
            registro.setOficina(rcx.getCodOficinaRCD());
            registro.setSerial(rcx.getSerial());
            registro.setTabla("RCD");
            registro.setRcd(rcx);
            registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido().getClaseDoc().replaceAll("SI", "") + " - " + rcx.getNumDocIdentidadFallecido());
            registro.setLibro(libro);
            listaRcx.add(registro);
        }

        JpaGenericController<LibroVarios> jpalibro = new JpaGenericController<LibroVarios>(LibroVarios.class);
        em = jpalibro.getEntityManager();

        consulta = "SELECT l FROM LibroVarios l WHERE l.idRcx =0 "
                + " AND l.fechaImpresion IS NULL "
                + " AND l.tipoRcx = 'RCD'"
                + " AND ((l.origenLibro = 'Emisión RCX' AND  l.oficinaRcx.codOficina IN (:codOficina1))"
                + " OR (l.origenLibro = 'Nota posterior RCX' AND l.oficinaExpide.codOficina IN (:codOficina2)))";

        query = em.createQuery(consulta);

        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());

        listaLibroVarios = (List<LibroVarios>) query.getResultList();
        for (LibroVarios libro : listaLibroVarios) {
            List<SircRCD> listaSircRcd = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCD> jpaSircRCD = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario.getLogin());
                em = jpaSircRCD.getEntityManager();

                consulta = "SELECT r FROM SircRCD r WHERE r.estado IN (:estadoProceso) "
                        + " AND r.serial = :serial1 "
                        + " AND r.fechaInscripcion = :fechaInscripcion1 "
                        + " AND r.codOficina = :codOficina ";

                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            consulta += " AND r.serial = :serial";
                        }

                        if (fechaInscripcion != null) {
                            consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                        }
                    } else {
                        consulta += " AND r.apellido1Fallecido = :apellido1"
                                + " AND r.nombre1Fallecido = :nombre1"
                                + " AND r.fechaDefuncion = :fechaActo"
                                + " AND r.sexo = :sexo";

                        if (!nombre2.isEmpty()) {
                            consulta += " AND r.nombre2Fallecido = :nombre2";
                        }

                        if (!apellido2.isEmpty()) {
                            consulta += " AND r.apellido2Fallecido = :apellido2";
                        }
                    }
                }
                query = em.createQuery(consulta);

                query.setParameter("codOficina", libro.getOficinaRcx().getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO,
                        SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));

                query.setParameter("serial1", getSerialSIRC(libro.getSerial()));
                query.setParameter("fechaInscripcion1", libro.getFechaInscripcion());
                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            query.setParameter("serial", getSerialSIRC(serial));
                        }

                        if (fechaInscripcion != null) {
                            query.setParameter("fechaInscripcion", fechaInscripcion);
                        }
                    } else {
                        query.setParameter("apellido1", apellido1);
                        query.setParameter("nombre1", nombre1);
                        query.setParameter("fechaActo", fechaActo);
                        query.setParameter("sexo", sexo.getCodSexo());
                        if (!nombre2.isEmpty()) {
                            query.setParameter("nombre2", nombre2);
                        }

                        if (!apellido2.isEmpty()) {
                            query.setParameter("apellido2", apellido2);
                        }
                    }
                }
                listaSircRcd = (List<SircRCD>) query.getResultList();
            } else {
                try {
                    if (Integer.parseInt(tipoProceso) > 0) {
                        if (buscaPorSerial) {
                            listaSircRcd = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, libro.getOficinaRcx().getCodOficina(),
                                    fechaInscripcion, ClienteWSUtilities.getListaEstadosValidosWS());
                        } else {
                            listaSircRcd = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2,
                                    sexo.getCodSexo(), fechaActo, 
                                    ClienteWSUtilities.getListaEstadosValidosWS(), libro.getOficinaRcx().getCodOficina());
                        }
                    } else {
                        listaSircRcd = ConsultarWebServiceRCD.buscarSerialSircRCD(libro.getSerial(), libro.getOficinaRcx().getCodOficina(),
                                libro.getFechaInscripcion(), ClienteWSUtilities.getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }

            if (listaSircRcd != null && !listaSircRcd.isEmpty()) {
                for (SircRCD rcx : listaSircRcd) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento("");
                    registro.setFechaActo(rcx.getFechaDefuncion());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(0);
                    registro.setInscrito((rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido()).replaceAll("null", ""));
                    JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                    registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("SircRCD");
                    registro.setSircRCD(rcx);
                    registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido().replaceAll("SI", "") + " - " + rcx.getNumDocIdentidadFallecido());
                    registro.setLibro(libro);
                    listaRcx.add(registro);
                }
            }

        }

    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * <p>Modificación HU-80:</p>
     * <ul>
     * <li>Se agrega flag  estadoImpresion para cuando el usuario requiera 
     * libros varios ya impresos y que su valor de reimpreso sea falso</li>
     * </ul>
     * <p>Autor: Carlos Tafur - 2023/11/21.</p> 
     */
    public void consultarRCM() {
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<>(Rcm.class);
        EntityManager em = jpaRcm.getEntityManager();

        //HU-80 Comienzo.
        if (estadoImpresion) {
            consulta = "SELECT r, L FROM Rcm r, LibroVarios l WHERE "
                    + " r.idRCM = l.idRcx "
                    + " AND l.tipoRcx = 'RCM'"
                    + " AND l.fechaImpresion IS NOT NULL "
                    + " AND l.reimpreso = FALSE";;
        } else {
            consulta = "SELECT r, L FROM Rcm r, LibroVarios l WHERE "
                    + " r.idRCM = l.idRcx "
                    + " AND l.tipoRcx = 'RCM'"
                    + " AND l.fechaImpresion IS NULL ";
        }

        consulta += " AND ((l.origenLibro = 'Emisión RCX' "
                + "     AND (r.fechaHoraFirmaDigital IS NOT NULL OR r.estadoProceso.codEstados IN (:estadoProceso)) "
                + "     AND  l.oficinaRcx.codOficina IN (:codOficina1))"
                + " OR (l.origenLibro = 'Nota posterior RCX' "
                + "     AND l.oficinaExpide.codOficina IN (:codOficina2)))";
        //HU-80 Fin.

        if (Integer.parseInt(tipoProceso) > 0) {
            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {

                consulta += " AND r.fechaCelebracionMatrimonio = :fechaActo";

                consulta += " AND ((r.primerApellidoContrayente = :apellido1"
                        + " AND r.primerNombreContrayente = :nombre1";

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.segundoApellidoContrayente = :apellido2";
                }

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.segundoNombreContrayente = :nombre2";
                }

                consulta += ") OR (";

                consulta += "r.primerApellidoDeLaContrayente = :apellido1"
                        + " AND r.primerNombreDeLaContrayente = :nombre1";

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.segundoApellidoDeLaContrayente = :apellido2";
                }

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.segundoNombreDeLaContrayente = :nombre2";
                }

                consulta += "))";

            }
        }
        query = em.createQuery(consulta);
        query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());
        if (Integer.parseInt(tipoProceso) > 0) {
            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    query.setParameter("serial", serial);
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }
        }

        List<Object[]> listaRcm = (List<Object[]>) query.getResultList();
        for (Object[] objeto : listaRcm) {
            Rcm rcx = (Rcm) objeto[0];
            LibroVarios libro = (LibroVarios) objeto[1];
            CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
            registro.setId(listaRcx.size() + 1);
            registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
            registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
            registro.setFechaInscripcion(rcx.getFechaInscripcion());
            registro.setIdRcx(rcx.getIdRCM());
            registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                    + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
            registro.setOficina(rcx.getCodOficinaRCM());
            registro.setSerial(rcx.getSerial());
            registro.setTabla("RCM");
            registro.setRcm(rcx);
            registro.setLibro(libro);
            listaRcx.add(registro);
        }

        consulta = "SELECT l FROM LibroVarios l WHERE l.idRcx =0 "
                + " AND l.fechaImpresion IS NULL "
                + " AND l.tipoRcx = 'RCM'"
                + " AND ((l.origenLibro = 'Emisión RCX' AND  l.oficinaRcx.codOficina IN (:codOficina1))"
                + " OR (l.origenLibro = 'Nota posterior RCX' AND l.oficinaExpide.codOficina IN (:codOficina2)))";

        query = em.createQuery(consulta);

        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());

        listaLibroVarios = (List<LibroVarios>) query.getResultList();
        for (LibroVarios libro : listaLibroVarios) {
            List<SircRCM> listaSircRcm = null;

            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCM> jpaSircRCM = new SircGenericController<SircRCM>(SircRCM.class, oficina, usuario.getLogin());
                em = jpaSircRCM.getEntityManager();

                consulta = "SELECT r FROM SircRCM r WHERE r.estado IN (:estadoProceso) "
                        + " AND r.serial = :serial1 "
                        + " AND r.fechaInscripcion = :fechaInscripcion1 "
                        + " AND r.codOficina = :codOficina ";

                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            consulta += " AND r.serial = :serial";
                        }

                        if (fechaInscripcion != null) {
                            consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                        }
                    } else {
                        consulta += " AND r.fechaCelebracionMatrimonio = :fechaActo";

                        consulta += " AND ((r.primerApellidoContrayente = :apellido1"
                                + " AND r.primerNombreContrayente = :nombre1";

                        if (!apellido2.isEmpty()) {
                            consulta += " AND r.segundoApellidoContrayente = :apellido2";
                        }

                        if (!nombre2.isEmpty()) {
                            consulta += " AND r.segundoNombreContrayente = :nombre2";
                        }

                        consulta += ") OR (";

                        consulta += " r.primerApellidoDeLaContrayente = :apellido1"
                                + " AND r.primerNombreDeLaContrayente = :nombre1";

                        if (!apellido2.isEmpty()) {
                            consulta += " AND r.segundoApellidoDeLaContrayente = :apellido2";
                        }

                        if (!nombre2.isEmpty()) {
                            consulta += " AND r.segundoNombreDeLaContrayente = :nombre2";
                        }

                        consulta += "))";
                    }
                }
                query = em.createQuery(consulta);

                query.setParameter("codOficina", libro.getOficinaRcx().getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                query.setParameter("serial1", getSerialSIRC(libro.getSerial()));
                query.setParameter("fechaInscripcion1", libro.getFechaInscripcion());
                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            query.setParameter("serial", getSerialSIRC(serial));
                        }

                        if (fechaInscripcion != null) {
                            query.setParameter("fechaInscripcion", fechaInscripcion);
                        }
                    } else {
                        query.setParameter("apellido1", apellido1);
                        query.setParameter("nombre1", nombre1);
                        query.setParameter("fechaActo", fechaActo);
                        if (!nombre2.isEmpty()) {
                            query.setParameter("nombre2", nombre2);
                        }

                        if (!apellido2.isEmpty()) {
                            query.setParameter("apellido2", apellido2);
                        }
                    }
                }

                listaSircRcm = (List<SircRCM>) query.getResultList();

            } else {
                try {
                    if (Integer.parseInt(tipoProceso) > 0) {
                        if (buscaPorSerial) {
                            listaSircRcm = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, libro.getOficinaRcx().getCodOficina(),
                                    fechaInscripcion, ClienteWSUtilities.getListaEstadosValidosWS());
                        } else {
                            listaSircRcm = ConsultarWebServiceRCM.buscarNAFSircRCM(apellido1, apellido2, nombre1, nombre2, fechaActo, 
                                    ClienteWSUtilities.getListaEstadosValidosWS(), libro.getOficinaRcx().getCodOficina());
                        }
                    } else {
                        listaSircRcm = ConsultarWebServiceRCM.buscarSerialSircRCM(libro.getSerial(), libro.getOficinaRcx().getCodOficina(),
                                libro.getFechaInscripcion(), ClienteWSUtilities.getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (listaSircRcm != null && !listaSircRcm.isEmpty()) {
                for (SircRCM rcx : listaSircRcm) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento("");
                    registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(0);
                    registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                            + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
                    JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                    registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("SircRCM");
                    registro.setSircRCM(rcx);
                    registro.setLibro(libro);
                    listaRcx.add(registro);
                }
            } else {
                Object[] messageArguments = {"CtrlImprimirLibroVarios.consultaRCM", serial + " " + apellido1 + " " + nombre1};
                LOG.log(Level.WARNING, getMensajeConParametros("LISTA_NULA O VACIA", messageArguments));
            }
        }
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-22.</p>
     *
     * <p>Modificación HU-80:</p>
     * <ul>
     * <li>Se agrega flag  estadoImpresion para cuando el usuario requiera 
     * libros varios ya impresos y que su valor de reimpreso sea falso</li>
     * </ul>
     * <p>Autor: Carlos Tafur - 2023/11/21.</p> 
     */
    public void consultarRCN() {
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();
       
        //HU-80 Comienzo.
        if (estadoImpresion) {
            consulta = "SELECT r, l FROM Rcn r, LibroVarios l WHERE "
                    + " r.idRCN = l.idRcx "
                    + " AND l.fechaImpresion IS NOT NULL "
                    + " AND l.reimpreso = FALSE";
        } else {
            consulta = "SELECT r, l FROM Rcn r, LibroVarios l WHERE "
                    + " r.idRCN = l.idRcx "
                    + " AND l.fechaImpresion IS NULL ";
        }

        consulta += " AND l.tipoRcx = 'RCN'"
                + " AND ((l.origenLibro = 'Emisión RCX' "
                + "     AND (r.fechaHoraFirmaDigital IS NOT NULL OR r.estadoProceso.codEstados IN (:estadoProceso)) "
                + "     AND (r.codOficina.codOficina IN (:codOficina1) OR r.codOficinaAutoriza.codOficina IN (:codOficina1))) "
                + " OR (l.origenLibro = 'Nota posterior RCX' "
                + "     AND l.oficinaExpide.codOficina IN (:codOficina2)))";
        //HU-80 Fin.

        if (Integer.parseInt(tipoProceso) > 0) {

            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.primerApellidoInscrito = :apellido1"
                        + " AND r.primerNombreInscrito = :nombre1"
                        + " AND r.fechaNacimientoInscrito = :fechaActo"
                        + " AND r.sexo.codSexo = :sexo";

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.segundoNombreInscrito = :nombre2";
                }

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.segundoApellidoInscrito  = :apellido2";
                }
            }
        }
        query = em.createQuery(consulta);

        query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());
        if (Integer.parseInt(tipoProceso) > 0) {
            if (buscaPorSerial) {
                if (serial != null && !serial.isEmpty()) {
                    query.setParameter("serial", serial);
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                query.setParameter("sexo", sexo.getCodSexo());
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }
        }
        List<Object[]> listaRcn = (List<Object[]>) query.getResultList();
        for (Object[] objeto : listaRcn) {
            Rcn rcx = (Rcn) objeto[0];
            LibroVarios libro = (LibroVarios) objeto[1];
            CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
            registro.setId(listaRcx.size() + 1);
            registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
            registro.setFechaActo(rcx.getFechaNacimientoInscrito());
            registro.setFechaInscripcion(rcx.getFechaInscripcion());
            registro.setIdRcx(rcx.getIdRCN());
            registro.setInscrito((rcx.getPrimerNombreInscrito() + " " + rcx.getSegundoNombreInscrito() + " " + rcx.getPrimerApellidoInscrito() + " " + rcx.getSegundoApellidoInscrito()).replaceAll("null", ""));
            registro.setOficina(rcx.getCodOficina());
            registro.setSerial(rcx.getSerial());
            registro.setTabla("RCN");
            registro.setRcn(rcx);
            registro.setIdInscrito(rcx.getNumeroDocIdentidadInscrito());
            registro.setLibro(libro);
            listaRcx.add(registro);

        }

        consulta = "SELECT l FROM LibroVarios l WHERE l.idRcx =0 "
                + " AND l.fechaImpresion IS NULL "
                + " AND l.tipoRcx = 'RCN'"
                + " AND ((l.origenLibro = 'Emisión RCX' AND  l.oficinaRcx.codOficina IN (:codOficina1))"
                + " OR (l.origenLibro = 'Nota posterior RCX' AND l.oficinaExpide.codOficina IN (:codOficina2)))";

        query = em.createQuery(consulta);

        query.setParameter("codOficina1", oficinaUsuario);
        query.setParameter("codOficina2", oficina.getCodOficina());

        listaLibroVarios = (List<LibroVarios>) query.getResultList();
        for (LibroVarios libro : listaLibroVarios) {
            List<SircRCNNuip> listaSircNuip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, oficina, usuario.getLogin());
                em = jpaSircRCNNuip.getEntityManager();

                consulta = "SELECT r FROM SircRCNNuip r WHERE r.estado IN (:estadoProceso) "
                        + " AND r.serial = :serial1 "
                        + " AND r.fechaInscripcion = :fechaInscripcion1 "
                        + " AND r.codOficina = :codOficina";

                if (Integer.parseInt(tipoProceso) > 0) {

                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            consulta += " AND r.serial = :serial";
                        }

                        if (fechaInscripcion != null) {
                            consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                        }
                    } else {
                        consulta += " AND r.apellido1 = :apellido1"
                                + " AND r.nombre1 = :nombre1"
                                + " AND r.fechaNacimiento = :fechaActo"
                                + " AND r.sexo = :sexo";

                        if (!nombre2.isEmpty()) {
                            consulta += " AND r.nombre2 = :nombre2";
                        }

                        if (!apellido2.isEmpty()) {
                            consulta += " AND r.apellido2 = :apellido2";
                        }
                    }
                }
                query = em.createQuery(consulta);

                query.setParameter("codOficina", libro.getOficinaRcx().getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                query.setParameter("serial1", getSerialSIRC(libro.getSerial()));
                query.setParameter("fechaInscripcion1", libro.getFechaInscripcion());
                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            query.setParameter("serial", getSerialSIRC(serial));
                        }

                        if (fechaInscripcion != null) {
                            query.setParameter("fechaInscripcion", fechaInscripcion);
                        }
                    } else {
                        query.setParameter("apellido1", apellido1);
                        query.setParameter("nombre1", nombre1);
                        query.setParameter("fechaActo", fechaActo);
                        query.setParameter("sexo", sexo.getCodSexo());
                        if (!nombre2.isEmpty()) {
                            query.setParameter("nombre2", nombre2);
                        }

                        if (!apellido2.isEmpty()) {
                            query.setParameter("apellido2", apellido2);
                        }
                    }
                }

                listaSircNuip = (List<SircRCNNuip>) query.getResultList();
            } else {
                try {
                    if (Integer.parseInt(tipoProceso) > 0) {
                        if (buscaPorSerial) {
                            listaSircNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion, 
                                    libro.getOficinaRcx().getCodOficina(), ClienteWSUtilities.getListaEstadosValidosWS());
                        } else {
                            listaSircNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(libro.getOficinaRcx().getCodOficina(), nombre1,
                                    nombre2, apellido1, apellido2, fechaActo, sexo.getCodSexo(),
                                    ClienteWSUtilities.getListaEstadosValidosWS());
                        }
                    } else {
                        listaSircNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(getSerialSIRC(libro.getSerial()),
                                    libro.getFechaInscripcion(), libro.getOficinaRcx().getCodOficina(),
                                    ClienteWSUtilities.getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }

            }

            if (listaSircNuip != null && !listaSircNuip.isEmpty()) {
                for (SircRCNNuip rcx : listaSircNuip) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento("");
                    registro.setFechaActo(rcx.getFechaNacimiento());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(0);
                    registro.setInscrito((rcx.getNombre1() + " " + rcx.getNombre2() + " " + rcx.getApellido1() + " " + rcx.getApellido2()).replaceAll("null", ""));
                    JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                    registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("SircRCNNuip");
                    registro.setSircRCNNuip(rcx);
                    registro.setIdInscrito(rcx.getNUIPNumerico());
                    registro.setLibro(libro);
                    listaRcx.add(registro);
                }
            }

            List<SircRCNNip> listaSircNip = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, oficina, usuario.getLogin());
                em = jpaSircRCNNip.getEntityManager();

                consulta = "SELECT r FROM SircRCNNip r WHERE r.estado IN (:estadoProceso) "
                        + " AND r.serial = :serial1 "
                        + " AND r.fechaInscripcion = :fechaInscripcion1 "
                        + " AND r.codOficina = :codOficina";

                if (Integer.parseInt(tipoProceso) > 0) {

                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            consulta += " AND r.serial = :serial";
                        }

                        if (fechaInscripcion != null) {
                            consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                        }
                    } else {
                        consulta += " AND r.apellido1 = :apellido1"
                                + " AND r.nombre1 = :nombre1"
                                + " AND r.fechaNacimiento = :fechaActo"
                                + " AND r.sexo = :sexo";

                        if (!nombre2.isEmpty()) {
                            consulta += " AND r.nombre2 = :nombre2";
                        }

                        if (!apellido2.isEmpty()) {
                            consulta += " AND r.apellido2 = :apellido2";
                        }
                    }
                }
                query = em.createQuery(consulta);

                query.setParameter("codOficina", libro.getOficinaRcx().getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"),
                        PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO")));
                query.setParameter("serial1", getSerialSIRC(libro.getSerial()));
                query.setParameter("fechaInscripcion1", libro.getFechaInscripcion());
                if (Integer.parseInt(tipoProceso) > 0) {
                    if (buscaPorSerial) {
                        if (serial != null && !serial.isEmpty()) {
                            query.setParameter("serial", getSerialSIRC(serial));
                        }

                        if (fechaInscripcion != null) {
                            query.setParameter("fechaInscripcion", fechaInscripcion);
                        }
                    } else {
                        query.setParameter("apellido1", apellido1);
                        query.setParameter("nombre1", nombre1);
                        query.setParameter("fechaActo", fechaActo);
                        query.setParameter("sexo", sexo.getCodSexo());
                        if (!nombre2.isEmpty()) {
                            query.setParameter("nombre2", nombre2);
                        }

                        if (!apellido2.isEmpty()) {
                            query.setParameter("apellido2", apellido2);
                        }
                    }
                }

                listaSircNip = (List<SircRCNNip>) query.getResultList();
            } else {
                try {
                    if (Integer.parseInt(tipoProceso) > 0) {

                        if (buscaPorSerial) {
                            listaSircNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion,
                                libro.getOficinaRcx().getCodOficina(), ClienteWSUtilities.getListaEstadosValidosWS());                            
                        } else {
                            listaSircNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(libro.getOficinaRcx().getCodOficina(),
                                    nombre1, nombre2, apellido1, apellido2, fechaActo, sexo.getCodSexo(),
                                    ClienteWSUtilities.getListaEstadosValidosWS());
                        }
                    } else {
                        listaSircNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(libro.getSerial(),
                                libro.getFechaInscripcion(), oficina.getCodOficina(),
                                ClienteWSUtilities.getListaEstadosValidosWS());
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            

            if (listaSircNip != null && !listaSircNip.isEmpty()) {
                for (SircRCNNip rcx : listaSircNip) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento("");
                    registro.setFechaActo(rcx.getFechaNacimiento());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(0);
                    registro.setInscrito((rcx.getNombre1() + " " + rcx.getNombre2() + " " + rcx.getApellido1() + " " + rcx.getApellido2()).replaceAll("null", ""));
                    JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                    registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("SircRCNNip");
                    registro.setSircRCNNip(rcx);
                    registro.setIdInscrito(rcx.getNip());
                    registro.setLibro(libro);
                    listaRcx.add(registro);
                }
            }
        }

    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
    }
    
    /**
     * Obtener la cadena de bytes de la firma, huella digital o huella plantar
     * de los implicados en el registro civil
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @param claseDoc Clase de doucmento de identidad
     * @param numDoc Número de documento
     * @param tipoImagen Tipo de imagen firma o huella
     * @param tipoImplicado Tipo de impplicado
     * @param huellaIzquierda Obtener huella izquierda
     *
     * @return Imagen con firma o huella del implicado
     * 
     * Leonardo Herrera Rojas   02-09-2019
     */
    public InputStream obtenerImagenImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return null;
        }

        if (tipoImagen.equals(TIPO_IMAGEN_FIRMA)) {
            return obtenerImagen(implicado.getFirmaImagen());
        }


        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerImagen(implicado.getHuellaImagenIzq());
            } else {
                return obtenerImagen(implicado.getHuellaImagen());
            }
        }

        return null;
    }
    
    /**
     * Obtener el tipo de dedo usado en el registro de la huella digital
     * 
     * Leonardo Herrera Rojas     02-09-2019
     * 
     * @param tipoRcx Tipo de regisro 
     * @param idRcx ID del registro
     * @param claseDoc Clase de documento del implicado
     * @param numDoc Número e identidad del implicado
     * @param tipoImagen Tipo de imagen que se consulta
     * @param tipoImplicado Tipo de implicado al que pertenece la imagen
     * @param huellaIzquierda Idica si la huella es de la mano izquierda 
     * 
     * @return Descripción del tipo de dedo del implicado
     * 
     */
    public String obtenertipoDedoImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerTipoDedo(implicado.getHuellaImagenIzq());
            } else {
                return obtenerTipoDedo(implicado.getHuellaImagen());
            }
        }

        return null;
    }
    
    /**
     * Extraer del archivo por lotes la representación de una firma o huella
     *
     * @param idImagen c´pdigo de la imágen
     * @return Cadena de la imágen
     *
     * Modificado: obtener las imágenes de los implicados directamente de la
     * columna imagen en la tabla capturaFirmaHuellaDigital.
     *
     * Leonardo Herrera Rojas - 01-09-2017
     */
    private InputStream obtenerImagen(Integer idImagen) {

        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, idImagen);

        if (captura == null) {
            return null;
        }

        byte[] fileBytes = captura.getImagen();
        
        if (fileBytes != null) {
            InputStream inputStreamImagen = new ByteArrayInputStream(fileBytes);
            return inputStreamImagen;
        } else {
            return null;
        }

    }
    
    /**
     * Obteter el tipo de dedo de ina imagen de huella
     * 
     * @param idImagen
     * @return Descripción del tipo de dedo
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    private String obtenerTipoDedo(Integer idImagen) {

        String[] dedoLista = TIPO_DEDO.split(";");
        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, idImagen);

        if (captura == null) {
            return "";
        }
        
        if (captura.getImagen() != null) {
            if (captura.getDedo() != null) {
                return dedoLista[captura.getDedo()];
            } else {
                return "";
            }
        } else {
            return "";
        }

    }

    public String getProceso() {
        return proceso;
    }

    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public String getTipoProceso() {
        return tipoProceso;
    }

    public void setTipoProceso(String tipoProceso) {
        this.tipoProceso = tipoProceso;
    }

    public boolean isBuscaPorSerial() {
        return buscaPorSerial;
    }

    public void setBuscaPorSerial(boolean buscaPorSerial) {
        this.buscaPorSerial = buscaPorSerial;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getNombre1() {
        return nombre1;
    }

    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    public String getNombre2() {
        return nombre2;
    }

    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    public List<Sexo> getListaSexo() {
        return listaSexo;
    }

    public void setListaSexo(List<Sexo> listaSexo) {
        this.listaSexo = listaSexo;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Date getFechaActo() {
        return fechaActo;
    }

    public void setFechaActo(Date fechaActo) {
        this.fechaActo = fechaActo;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public List<CtrlLibroVariosConsulta> getListaRcx() {
        return listaRcx;
    }

    public void setListaRcx(List<CtrlLibroVariosConsulta> listaRcx) {
        this.listaRcx = listaRcx;
    }

    public CtrlLibroVariosConsulta getRcxSeleccionado() {
        return rcxSeleccionado;
    }

    public void setRcxSeleccionado(CtrlLibroVariosConsulta rcxSeleccionado) {
        this.rcxSeleccionado = rcxSeleccionado;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return impresionExitosa
     */
    public String getImpresionExitosa() {
        return impresionExitosa;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param impresionExitosa impresionExitosa 
     */
    public void setImpresionExitosa(String impresionExitosa) {
        this.impresionExitosa = impresionExitosa;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return  renderTablaResultado
     */
    public boolean getRenderTablaResultado() {
        return renderTablaResultado;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param renderTablaResultado
     */
    public void setRenderTablaResultado(boolean renderTablaResultado) {
        this.renderTablaResultado = renderTablaResultado;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return estadoImpresion
     */
    public boolean getEstadoImpresion() {
        return estadoImpresion;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param estadoImpresion
     */
    public void setEstadoImpresion(boolean estadoImpresion) {
        this.estadoImpresion = estadoImpresion;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return perfilAdministradorCentral
     */
    public boolean getPerfilAdministradorCentral() {
        return perfilAdministradorCentral;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param perfilAdministradorCentral
     */
    public void setPerfilAdministradorCentral(boolean perfilAdministradorCentral) {
        this.perfilAdministradorCentral = perfilAdministradorCentral;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return renderBotonReimprimir
     */
    public boolean getRenderBotonReimprimir() {
        return renderBotonReimprimir;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param renderBotonReimprimir
     */
    public void setRenderBotonReimprimir(boolean renderBotonReimprimir) {
        this.renderBotonReimprimir = renderBotonReimprimir;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return deshabilitarBotonContinuar
     */
    public boolean getDeshabilitarBotonContinuar() {
        return deshabilitarBotonContinuar;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param deshabilitarBotonContinuar 
     */
    public void setDeshabilitarBotonContinuar(boolean deshabilitarBotonContinuar) {
        this.deshabilitarBotonContinuar = deshabilitarBotonContinuar;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return renderAreaFiltro
     */
    public boolean getRenderAreaFiltro() {
        return renderAreaFiltro;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param renderAreaFiltro
     */
    public void setRenderAreaFiltro(boolean renderAreaFiltro) {
        this.renderAreaFiltro = renderAreaFiltro;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return rendeRadioImpresion
     */
    public boolean getRendeRadioImpresion() {
        return rendeRadioImpresion;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param rendeRadioImpresion rendeRadioImpresion
     */
    public void setRendeRadioImpresion(boolean rendeRadioImpresion) {
        this.rendeRadioImpresion = rendeRadioImpresion;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return tiposRC
     */
    public List<TipoRC> getTiposRC() {
        return tiposRC;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return oficinaSeleciona
     */
    public Oficina getOficinaSeleciona() {
        return oficinaSeleciona;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param oficinaSeleciona
     */
    public void setOficinaSeleciona(Oficina oficinaSeleciona) {
        this.oficinaSeleciona = oficinaSeleciona;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @return listaOficinas
     */
    public List<Oficina> getListaOficinas() {
        return listaOficinas;
    }

    /**
     * HU-80
     * <p> Carlos Tafur - 2023/11/21.</p>
     * @param listaOficinas 
     */
    public void setListaOficinas(List<Oficina> listaOficinas) {
        this.listaOficinas = listaOficinas;
    }
}
