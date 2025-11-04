/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.certificados;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Banco;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Certificacion;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.InformacionPago;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import co.gov.rnec.srcw.utilities.DateOperations;

import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Date;
import java.util.HashMap;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import org.docx4j.XmlUtils;
import org.docx4j.openpackaging.io.SaveToZipFile;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.wml.Document;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.OficinaCertificacionDao;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import javax.persistence.Query;

/**
 * <p>
 * Clase control usada para solicitar certificados .</p>
 *
 * <p>
 * Fecha Creación: 07/11/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 * @deprecated 
 * 
 */
@ManagedBean
@ViewScoped
public class RegistrarSolicitud extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(RegistrarSolicitud.class.getName());
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");

    //Variable para definir el estado del proceso
    private String proceso;
    //Oficinas sobre las que puede registrar certificados
    private String oficinas;
    private Oficina oficinaUsuario;
    //Tipo de registro a generar
    private Integer tipoRegistro = 0;
    private Integer tipoSolicitante = 0;
    private Integer tipoDocSolicitante = 0;
    private String numDocSolicitante = "";
    private String nombreSolicitante = "";
    private Date fechaSolicitud = null;
    private String costo = "0";
    private String motivo = "";
    private Integer copias = 1;
    /**
     * Indica que copia se esta procesando en el registro de información de
     * pago.
     */
    private Integer copiaProcesada;
    private String tipoRCN = "";
    private String oficinaRegistro = "";
    //serial y fecha de inscripcion
    private String serial = "";
    private Date fechaInscripcion = null;
    //consulta serial
    private Boolean consultarSerial = false;
    private List<ConsultaRegistros> listaRegistros;
    private ConsultaRegistros registroSeleccionado;

    /**
     * Primer tipo de pago (E-Efectivo, O-Otro).
     */
    private String tipoPago1;
    /**
     * Segundo tipo de pago (E-Efectivo, O-Otro).
     */
    private String tipoPago2;
    /**
     * Tercer tipo de pago (E-Efectivo, O-Otro).
     */
    private String tipoPago3;
    /**
     * Listado de bancos.
     */
    private List<Banco> bancos;
    /**
     * Primer banco para pago.
     */
    private Banco banco1;
    /**
     * Segundo banco para pago.
     */
    private Banco banco2;
    /**
     * Tercer banco para pago.
     */
    private Banco banco3;
    /**
     * Primer número de PIN para pago.
     */
    private BigInteger pin1;
    /**
     * Segundo número de PIN para pago.
     */
    private BigInteger pin2;
    /**
     * Tercer número de PIN para pago.
     */
    private BigInteger pin3;
    /**
     * Primera sucursal para pago.
     */
    private String sucursal1;
    /**
     * Segunda sucursal para pago.
     */
    private String sucursal2;
    /**
     * Tercera sucursal para pago.
     */
    private String sucursal3;
    /**
     * Indica si solo sehabilita el primer tipo de pago.
     */
    private Boolean soloUnPago;
    /**
     * Indica si se habilitan los campos correspondientes para el primer pago
     * por medio de banco.
     */
    private Boolean habilitarBanco1;
    /**
     * Indica si se habilitan los campos correspondientes para el segundo pago
     * por medio de banco.
     */
    private Boolean habilitarBanco2;
    /**
     * Indica si se habilitan los campos correspondientes para el tercer pago
     * por medio de banco.
     */
    private Boolean habilitarBanco3;
    /**
     * Primera fecha de pago.
     */
    private Date fechaPago1;
    /**
     * Segunda fecha de pago.
     */
    private Date fechaPago2;
    /**
     * Tercera fecha de pago.
     */
    private Date fechaPago3;
    /**
     * Primer valor de pago.
     */
    private BigDecimal valorPago1;
    /**
     * Segundo valor de pago.
     */
    private BigDecimal valorPago2;
    /**
     * Tercer valor de pago.
     */
    private BigDecimal valorPago3;
    /**
     * Número de adhesivo.
     */
    private BigInteger adhesivo;
    /**
     * Total de pago.
     */
    private BigDecimal totalPago;
    /**
     * Información de los pagos realizados por cada copiaa generar.
     */
    private List<InformacionPago> datosPagos;
    /**
     * Mínima cantidad de dígitos para el adhesivo.
     */
    private Integer minDigAdhesivo;
    /**
     * Máxima cantidad de dígitos para el adhesivo.
     */
    private Integer maxDigAdhesivo;
    /**
     * Indica si se habilita el campo de adhesivo o no en el formulario de
     * registro de información de pago.
     */
    private Boolean habilitarAdhesivo;

    //nombre del archivo temporal para descargar
    private String archivoTemporal;
    private StreamedContent file;

    //valida resultado de la impresion
    private Boolean validarResultado;
    private Boolean descargarArchivo;

    //Ruta de descarga de los archivos
    private String rutaDescarga;

    //certificado que se está actualizando
    private Certificacion certificadoActual;

    //Ruta de carga de los archivos
    private String rutaCarga;

    //nombre de las plantillas de los certificados
    private String plantillaRCD;
    private String plantillaRCM;
    private String plantillaRCNEncabezado;
    private String plantillaRCNparetesco;

    /**
     * Nombre de usuario que realiza el reemplazo.
     */
    private String usuario;

    //validacion de numeros de identificación
    private NumDocValidations valNumDoc;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        this.proceso = "VL-0";
        this.validarResultado = false;

        valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));

        this.usuario = (String) super.getFromSession("login");
        this.oficinaUsuario = (Oficina) super.getFromSession("oficina");
        SgrUsuario u = (SgrUsuario) super.getFromSession("usuario");
        
        if (u.getCertificacionOficina() == '0') {
            return;
        }

        this.proceso = "VL-1";
        this.oficinas = "";

        if (u.getCertificacionOtrasOficinas() == '1') {
            OficinaCertificacionDao daoOficinaCertificacion = new OficinaCertificacionDao();
            List<String> codigoOficinas = daoOficinaCertificacion.buscarOficinasUsuario(this.usuario);
            
            for (int i = 0; i < codigoOficinas.size(); i++) {
                this.oficinas += codigoOficinas.get(i) + ",";
            }
        }
        
        this.oficinas += (String) super.getFromSession("codoficina");
    }

    /* 
     * Solicitar serial y fecha de inscripción
     */
    public void solicitarSerial() {
        if (this.tipoRegistro == null || this.tipoRegistro == 0) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.sintiporegistro", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //presentar formularios de serial segun el tipo de registro
        if (this.tipoRegistro == 1 || this.tipoRegistro == 2) {
            this.proceso = "VL-2";
        }

        if (this.tipoRegistro == 3) {
            this.proceso = "VL-3";
        }

        this.consultarSerial = false;

    }

    /* 
     * consultar serial
     */
    public void consultarSerial() {
        if (this.serial.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.faltaserial", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.listaRegistros = new ArrayList<ConsultaRegistros>();
        Integer totalRegistros = 0;

        //si es RCD
        if (this.tipoRegistro == 1) {
            JpaGenericController<Rcd> jpaRcd
                    = new JpaGenericController<Rcd>(Rcd.class);

            EntityManager em = jpaRcd.getEntityManager();

            List<Rcd> rcd = (List<Rcd>) em.createQuery("SELECT  t  FROM Rcd t WHERE t.serial like '%" + this.serial + "%'")
                    .getResultList();

            for (int i = 0; i < rcd.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaRegistros(totalRegistros, rcd.get(i).getSerial(), rcd.get(i).getFechaInscripcion(), rcd.get(i).getNombre1Fallecido() + " " + rcd.get(i).getApellido1Fallecido()));
            }

            SircGenericController<SircRCD> jpaSircRCD
                    = new SircGenericController<SircRCD>(SircRCD.class, this.oficinaUsuario, this.usuario);

            em = jpaSircRCD.getEntityManager();

            List<SircRCD> sircRCD = (List<SircRCD>) em.createQuery("SELECT  t  FROM SircRCD t WHERE t.estado IN ('" + SIRC_ESTADO_VALIDO + "','" + SIRC_ESTADO_REEMPLAZADO_VALIDO + "') AND t.serial like '%" + this.serial + "%'")
                    .getResultList();

            for (int i = 0; i < sircRCD.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaRegistros(totalRegistros, sircRCD.get(i).getSerial(), sircRCD.get(i).getFechaInscripcion(), sircRCD.get(i).getNombre1Fallecido() + " " + sircRCD.get(i).getApellido1Fallecido()));
            }
        }

        //si es RCM
        if (this.tipoRegistro == 2) {
            JpaGenericController<Rcm> jpaRcm
                    = new JpaGenericController<Rcm>(Rcm.class);

            EntityManager em = jpaRcm.getEntityManager();

            List<Rcm> rcm = (List<Rcm>) em.createQuery("SELECT  t  FROM Rcm t WHERE t.serial like '%" + this.serial + "%'")
                    .getResultList();

            for (int i = 0; i < rcm.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaRegistros(totalRegistros, rcm.get(i).getSerial(), rcm.get(i).getFechaInscripcion(), rcm.get(i).getPrimerNombreContrayente() + " " + rcm.get(i).getPrimerApellidoContrayente()));
            }

            SircGenericController<SircRCM> jpaSircRCM
                    = new SircGenericController<SircRCM>(SircRCM.class, this.oficinaUsuario, this.usuario);

            em = jpaSircRCM.getEntityManager();

            List<SircRCM> sircRCM = (List<SircRCM>) em.createQuery("SELECT  t  FROM SircRCM t WHERE  t.estado IN ('" + SIRC_ESTADO_VALIDO + "','" + SIRC_ESTADO_REEMPLAZADO_VALIDO + "') AND t.serial like '%" + this.serial + "%'")
                    .getResultList();

            for (int i = 0; i < sircRCM.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaRegistros(totalRegistros, sircRCM.get(i).getSerial(), sircRCM.get(i).getFechaInscripcion(), sircRCM.get(i).getPrimerNombreContrayente() + " " + sircRCM.get(i).getPrimerApellidoContrayente()));
            }
        }

        if (totalRegistros == 0) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.nohayserial", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.consultarSerial = true;

    }

    /* 
     * Cancelar la consulta de serial
     */
    public void cancelarConsulta() {
        this.consultarSerial = false;
        this.serial = "";
        this.fechaInscripcion = null;
        this.registroSeleccionado = null;
        solicitarSerial();
    }

    /* 
     * validar la consulta de serial
     */
    public void validarConsulta() {

        if (this.registroSeleccionado == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.noseleccion", FacesMessage.SEVERITY_ERROR);
            cancelarConsulta();
            return;
        }

        this.consultarSerial = false;

        this.serial = this.registroSeleccionado.getSerial();
        this.fechaInscripcion = this.registroSeleccionado.getFechaInscripcion();
        solicitarSerial();
    }

    /* 
     * validar la informacion de serial y fecha de inscripcion
     */
    public void validarSerial() {

        Boolean existe = false;

        if (this.tipoRegistro == 1 || this.tipoRegistro == 2) {
            if (this.serial.equals("")) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.faltaserial", FacesMessage.SEVERITY_ERROR);
                cancelarConsulta();
                return;
            }

            if (this.fechaInscripcion == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.faltafecha", FacesMessage.SEVERITY_ERROR);
                cancelarConsulta();
                return;
            }

            if (this.tipoRegistro == 1) {

                Rcd rcd = buscarSerialRCD(this.serial, this.fechaInscripcion);
                existe = rcd == null ? false : true;
                if (!existe) {
                    SircRCD sircRcd = buscarSerialSircRCD(this.serial, this.fechaInscripcion);
                    existe = sircRcd == null ? false : true;
                    if (existe) {
                        this.oficinaRegistro = sircRcd.getCodOficina();
                    }
                } else {
                    this.oficinaRegistro = rcd.getCodOficinaRCD().getCodOficina();
                }

                if (!existe) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "solcer.error.noexisteserial", FacesMessage.SEVERITY_ERROR, this.serial, DateOperations.getFechaFormateada(this.fechaInscripcion, "dd/MM/yyyy"));
                    cancelarConsulta();
                    return;
                }
            }

            if (this.tipoRegistro == 2) {
                Rcm rcm = buscarSerialRCM(this.serial, this.fechaInscripcion);
                existe = rcm == null ? false : true;
                if (!existe) {
                    SircRCM sircRcm = buscarSerialSircRCM(this.serial, this.fechaInscripcion);
                    existe = sircRcm == null ? false : true;
                    if (existe) {
                        this.oficinaRegistro = sircRcm.getCodOficina();
                    }
                } else {
                    this.oficinaRegistro = rcm.getCodOficinaRCM().getCodOficina();
                }

                if (!existe) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "solcer.error.noexisteserial", FacesMessage.SEVERITY_ERROR, this.serial, DateOperations.getFechaFormateada(this.fechaInscripcion, "dd/MM/yyyy"));
                    cancelarConsulta();
                    return;
                }
            }
        }

        if (this.tipoRegistro == 3) {
            this.tipoRCN = PropertyGetter.getConfigProperty("CERTIFICADO_RCNENCABEZADO");
            if (this.serial.equals("")) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.faltanumdoc", FacesMessage.SEVERITY_ERROR);
                cancelarConsulta();
                return;
            }

            if (this.serial.length() < 10) {
                this.serial = valNumDoc.completarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), this.serial);
            }

            Rcn rcn = buscarSerialRCN(this.serial);
            existe = rcn == null ? false : true;
            if (!existe) {
                SircRCNNip sircRCNNip = buscarDocumentoSircRCNNip(this.serial);
                existe = sircRCNNip == null ? false : true;
                if (existe) {
                    this.oficinaRegistro = sircRCNNip.getCodOficina();
                    this.fechaInscripcion = sircRCNNip.getFechaInscripcion();
                }
            } else {
                this.oficinaRegistro = rcn.getCodOficina().getCodOficina();
                //this.serial = rcn.getSerial();
                this.fechaInscripcion = rcn.getFechaInscripcion();
            }

            if (!existe) {
                SircRCNNuip sircRCNNuip = buscarDocumentoSircRCNNuip(this.serial);
                existe = sircRCNNuip == null ? false : true;
                if (existe) {
                    this.oficinaRegistro = sircRCNNuip.getCodOficina();
                    this.fechaInscripcion = sircRCNNuip.getFechaInscripcion();
                }
            }

            if (!existe) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.noexistenumdoc", FacesMessage.SEVERITY_ERROR, this.serial);
                cancelarConsulta();
                return;
            }
        }

        if (!this.oficinas.contains(this.oficinaRegistro)) {
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            Oficina o = jpaOficina.find("Oficina.findByCodOficina",
                    new String[]{"codOficina"},
                    this.oficinaRegistro);
            if (o != null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.sinpermisoofi", FacesMessage.SEVERITY_ERROR, o.getDescripcion() + "(" + o.getCodOficina() + ")");
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.sinpermisoofi", FacesMessage.SEVERITY_ERROR, this.oficinaRegistro);
            }
            cancelarConsulta();
            return;
        }
        this.proceso = "VL-4";
    }

    /* 
     * validar el tipo de solicitante
     */
    public void validarTipoSol() {

        if (this.fechaSolicitud == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.faltafechasol", FacesMessage.SEVERITY_ERROR);
            return;
        }

        Date date = new Date();
        if (this.fechaSolicitud.after(date)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.fechasolmayoractual", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.proceso = "VL-5";

    }

    /* 
     * validar información de solicitante
     */
    public void validarInfoSol() {
        if (this.tipoSolicitante == 0) {
            if (this.nombreSolicitante.equals("")) {
                if (this.tipoDocSolicitante == 0) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "solcer.error.faltatipodoc", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (this.numDocSolicitante.equals("")) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "solcer.error.faltanumdocsol", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (this.tipoDocSolicitante == 1) {
                    if (!valNumDoc.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), this.numDocSolicitante)) {
                        FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, valNumDoc.getMsgResultado(), null);
                        FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                        return;
                    }
                    Ani ani = buscarDocumentoAni(valNumDoc.completarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), this.numDocSolicitante));
                    if (ani == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "solcer.error.noexistedoc", FacesMessage.SEVERITY_ERROR, PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), this.numDocSolicitante);
                        return;
                    } else {
                        this.nombreSolicitante = ".";
                        if (ani.getANIApellido1() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + ani.getANIApellido1();
                        }
                        if (ani.getPARId() != null) {
                            ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                            Particula p = daoPart.find("Particula.findByPARId",
                                    new String[]{"pARId"},
                                    ani.getPARId());
                            this.nombreSolicitante = this.nombreSolicitante + " " + p.getPARDescr();
                        }
                        if (ani.getANIApellido2() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + ani.getANIApellido2();
                        }
                        if (ani.getANINombre1() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + ani.getANINombre1();
                        }
                        if (ani.getANINombre2() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + ani.getANINombre2();
                        }
                    }
                }

                if (this.tipoDocSolicitante == 2) {
                    if (!valNumDoc.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), this.numDocSolicitante)) {
                        FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, valNumDoc.getMsgResultado(), null);
                        FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                        return;
                    }
                    SircTI sircTI = buscarDocumentoSircTI(this.numDocSolicitante);
                    if (sircTI == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "solcer.error.noexistedoc", FacesMessage.SEVERITY_ERROR, PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), this.numDocSolicitante);
                        return;
                    } else {
                        this.nombreSolicitante = ".";
                        if (sircTI.getApellido1() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + sircTI.getApellido1();
                        }
                        if (sircTI.getApellido2() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + sircTI.getApellido2();
                        }
                        if (sircTI.getNombre1() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + sircTI.getNombre1();
                        }
                        if (sircTI.getNombre2() != null) {
                            this.nombreSolicitante = this.nombreSolicitante + " " + sircTI.getNombre2();
                        }
                    }
                }
            } else {
                this.proceso = "VL-6";
            }
        }

        if (this.tipoSolicitante == 1) {
            if (this.nombreSolicitante.equals("")) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "solcer.error.faltanombreent", FacesMessage.SEVERITY_ERROR);
                return;
            } else {
                this.proceso = "VL-6";
            }
        }
    }

    /**
     * <p>
     * Usado para validar a que sección se debe redireccionar, esto es
     * dependiendo del costo de la certificación indicado por el usuario.</p>
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void validarRegistrarSolicitud() {
        if (this.costo.equals("1")) {
            JpaGenericController<Banco> dao = new JpaGenericController<Banco>(Banco.class);
            this.bancos = dao.findEntities();

            this.datosPagos = new ArrayList<InformacionPago>();
            this.minDigAdhesivo = new Integer(PropertyGetter.getConfigProperty("MIN_DIGITOS_ADHESIVO"));
            this.maxDigAdhesivo = new Integer(PropertyGetter.getConfigProperty("MAX_DIGITOS_ADHESIVO"));
            this.copiaProcesada = 1;

            this.soloUnPago = this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                    || this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));

            this.habilitarAdhesivo = !this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                    && !this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));

            this.habilitarBanco1 = !this.soloUnPago;

            this.proceso = "VL-IP";
        } else {
            guardarSolicitud();
        }
    }

    /**
     * Valida la selección del primer tipo de pago.
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago1OnChange() {
        if (this.tipoPago1.equalsIgnoreCase("E")) {
            this.habilitarBanco1 = Boolean.FALSE;

            if (!this.soloUnPago) {
                if ((this.tipoPago2 != null && this.tipoPago2.equalsIgnoreCase("E"))
                        || (this.tipoPago3 != null && this.tipoPago3.equalsIgnoreCase("E"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                    this.tipoPago1 = "";
                }
            }
        } else if (this.tipoPago1.equalsIgnoreCase("O")) {
            this.habilitarBanco1 = Boolean.TRUE;
        }
    }

    /**
     * Valida la selección del segundo tipo de pago.
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago2OnChange() {
        if (this.tipoPago2.equalsIgnoreCase("E")) {
            this.habilitarBanco2 = Boolean.FALSE;

            if ((this.tipoPago1 != null && this.tipoPago1.equalsIgnoreCase("E"))
                    || (this.tipoPago3 != null && this.tipoPago3.equalsIgnoreCase("E"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                this.tipoPago2 = "";
            }
        } else if (this.tipoPago2.equalsIgnoreCase("O")) {
            this.habilitarBanco2 = Boolean.TRUE;
        }
    }

    /**
     * Valida la selección del tercer tipo de pago.
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago3OnChange() {
        if (this.tipoPago3.equalsIgnoreCase("E")) {
            this.habilitarBanco3 = Boolean.FALSE;

            if ((this.tipoPago1 != null && this.tipoPago1.equalsIgnoreCase("E"))
                    || (this.tipoPago2 != null && this.tipoPago2.equalsIgnoreCase("E"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                this.tipoPago3 = "";
            }
        } else if (this.tipoPago3.equalsIgnoreCase("O")) {
            this.habilitarBanco3 = Boolean.TRUE;
        }
    }

    /**
     * <p>
     * Valida la longitud del número pin del primer pago.</p>
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void validarPIN1() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "primer");

        if (this.banco1 != null) {
            if (this.pin1.toString().length() < this.banco1.getDigPINMin()
                    || this.pin1.toString().length() > this.banco1.getDigPINMax()) {
                this.pin1 = null;

                if (this.banco1.getDigPINMin() == this.banco1.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco1.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco1.getDigPINMin(), this.banco1.getDigPINMax());
                }
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco",
                    FacesMessage.SEVERITY_ERROR,
                    stringPago);
        }
    }

    /**
     * <p>
     * Valida la longitud del número pin del segundo pago.</p>
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void validarPIN2() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "segundo");

        if (this.banco2 != null) {
            if (this.pin2.toString().length() < this.banco2.getDigPINMin()
                    || this.pin2.toString().length() > this.banco2.getDigPINMax()) {
                this.pin2 = null;

                if (this.banco2.getDigPINMin() == this.banco2.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco2.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco2.getDigPINMin(), this.banco2.getDigPINMax());
                }
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco",
                    FacesMessage.SEVERITY_ERROR,
                    stringPago);
        }
    }

    /**
     * <p>
     * Valida la longitud del número pin del tercer pago.</p>
     *
     * <p>
     * Leonardo Reyes - 2016-07.</p>
     */
    public void validarPIN3() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "tercer");

        if (this.banco3 != null) {
            if (this.pin3.toString().length() < this.banco3.getDigPINMin()
                    || this.pin3.toString().length() > this.banco3.getDigPINMax()) {
                this.pin3 = null;

                if (this.banco3.getDigPINMin() == this.banco3.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco3.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos",
                            FacesMessage.SEVERITY_ERROR,
                            stringPago, this.banco3.getDigPINMin(), this.banco3.getDigPINMax());
                }
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco",
                    FacesMessage.SEVERITY_ERROR,
                    stringPago);
        }
    }

    /**
     * Realiza la cancelación del registro de información de pago.
     */
    public void cancelarRegistroInformacionPago() {
        this.datosPagos = null;
        this.tipoPago1 = null;
        this.banco1 = null;
        this.pin1 = null;
        this.fechaPago1 = null;
        this.sucursal1 = null;
        this.valorPago1 = null;
        this.tipoPago2 = null;
        this.banco2 = null;
        this.pin2 = null;
        this.fechaPago2 = null;
        this.sucursal2 = null;
        this.valorPago2 = null;
        this.tipoPago3 = null;
        this.banco3 = null;
        this.pin3 = null;
        this.fechaPago3 = null;
        this.sucursal3 = null;
        this.valorPago3 = null;
        this.totalPago = null;
        this.adhesivo = null;
        this.copiaProcesada = null;

        this.proceso = "VL-6";
    }

    /**
     * Realiza las validaciones sobre los pagos a realizar por cada copia.
     *
     * @return null;
     */
    public String agregarInformacionPago() {
        if (this.soloUnPago) {
            if (this.tipoPago1 == null | this.tipoPago1.isEmpty()) {
                super.addMessageDetails(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.tipo.pago", FacesMessage.SEVERITY_ERROR, "primer");

                return null;
            }
        } else {
            if ((this.tipoPago1 == null | this.tipoPago1.isEmpty())
                    && (this.tipoPago2 == null | this.tipoPago2.isEmpty())
                    && (this.tipoPago3 == null | this.tipoPago3.isEmpty())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.tipo", FacesMessage.SEVERITY_ERROR);

                return null;
            }
        }

        boolean error = false;

        String textoPago;

        if (this.tipoPago1 != null && !this.tipoPago1.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "primer");

            if (this.tipoPago1.equals("O") && this.banco1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago1.equals("O") && this.pin1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago1.equals("O") && this.sucursal1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.fechaPago1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.valorPago1 == null || this.valorPago1.longValue() <= 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
        }

        if (!this.soloUnPago && this.tipoPago2 != null && !this.tipoPago2.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "segundo");

            if (this.tipoPago2.equals("O") && this.banco2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago2.equals("O") && this.pin2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago2.equals("O") && this.sucursal2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.fechaPago2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.valorPago2 == null || this.valorPago2.longValue() <= 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
        }

        if (!this.soloUnPago && this.tipoPago3 != null && !this.tipoPago3.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "tercer");

            if (this.tipoPago3.equals("O") && this.banco3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago3.equals("O") && this.pin3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.tipoPago3.equals("O") && this.sucursal3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.fechaPago3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
            if (this.valorPago3 == null || this.valorPago3.longValue() <= 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);

                error = true;
            }
        }

        if (!this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                && !this.oficinaUsuario.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                && (this.adhesivo == null || this.adhesivo.longValue() <= 0)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.adhesivo", FacesMessage.SEVERITY_ERROR);

            error = true;
        }

        if (error) {
            return null;
        }

        Short tipo1 = this.tipoPago1 != null && !this.tipoPago1.isEmpty()
                ? (this.tipoPago1.equals("E")
                ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO"))
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null;

        Short tipo2 = this.tipoPago2 != null && !this.tipoPago2.isEmpty()
                ? (this.tipoPago2.equals("E")
                ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO"))
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null;

        Short tipo3 = this.tipoPago3 != null && !this.tipoPago3.isEmpty()
                ? (this.tipoPago3.equals("E")
                ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO"))
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null;

        InformacionPago p = new InformacionPago(new Short(PropertyGetter.getConfigProperty("TIPO_SOLICITUD_CERTIFICACION")), null,
                tipo1, (this.banco1 != null ? this.banco1.getId() : null), this.pin1, this.fechaPago1, this.sucursal1, this.valorPago1,
                tipo2, (this.banco2 != null ? this.banco2.getId() : null), this.pin2, this.fechaPago2, this.sucursal2, this.valorPago2,
                tipo3, (this.banco3 != null ? this.banco3.getId() : null), this.pin3, this.fechaPago3, this.sucursal3, this.valorPago3,
                this.adhesivo
        );

        this.datosPagos.add(p);

        this.tipoPago1 = null;
        this.banco1 = null;
        this.pin1 = null;
        this.fechaPago1 = null;
        this.sucursal1 = null;
        this.valorPago1 = null;
        this.tipoPago2 = null;
        this.banco2 = null;
        this.pin2 = null;
        this.fechaPago2 = null;
        this.sucursal2 = null;
        this.valorPago2 = null;
        this.tipoPago3 = null;
        this.banco3 = null;
        this.pin3 = null;
        this.fechaPago3 = null;
        this.sucursal3 = null;
        this.valorPago3 = null;
        this.totalPago = null;
        this.adhesivo = null;

        if (this.copias <= this.copiaProcesada) {
            guardarSolicitud();
        } else {
            this.copiaProcesada++;
        }

        return null;
    }

    /*
     * Guardar datos de solicitud
     */
    public void guardarSolicitud() {
        try {
            Certificacion cert = new Certificacion();

            if (this.tipoRegistro == 1) {
                cert.setTipoRegistro(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));
                cert.setSerial(this.serial);
                cert.setFechaInscripcion(this.fechaInscripcion);
            }

            if (this.tipoRegistro == 2) {
                cert.setTipoRegistro(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
                cert.setSerial(this.serial);
                cert.setFechaInscripcion(this.fechaInscripcion);
            }

            if (this.tipoRegistro == 3) {
                cert.setNumeroDocumento(this.serial);
                cert.setTipoRegistro(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                cert.setTipoCertificacion(this.tipoRCN);
            }

            if (this.tipoSolicitante == 0) {

                if (this.tipoDocSolicitante == 1) {
                    cert.setClaseDocSolicitante(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
                }
                if (this.tipoDocSolicitante == 2) {
                    cert.setClaseDocSolicitante(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"));
                }
                cert.setNumDocSolicitante(valNumDoc.completarNumDoc(cert.getClaseDocSolicitante(), this.numDocSolicitante));
            }
            if (this.tipoSolicitante == 1) {
                cert.setNombreEmpresa(this.nombreSolicitante);
            }
            cert.setTieneCosto(this.costo.charAt(0));
            cert.setTipoSolicitante(this.tipoSolicitante.toString().charAt(0));
            cert.setMotivo(this.motivo);
            cert.setNumeroCopias(this.copias);
            cert.setCopiaImpresa(0);
            cert.setFormatoDanado(0);
            cert.setFechaGrabacion(new Date());
            cert.setFechaSolicitud(this.fechaSolicitud);
            cert.setUsuarioRegistra((String) super.getFromSession("login"));
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            Oficina o = jpaOficina.find("Oficina.findByCodOficina",
                    new String[]{"codOficina"},
                    this.oficinaRegistro);
            cert.setOficinaRegistro(o);
            cert.setOficinaExpide(this.oficinaUsuario);
            JpaGenericController jpaCertificacion
                    = new JpaGenericController(Certificacion.class);
            jpaCertificacion.create(cert);

            //Se graba la información de pago.
            if (this.datosPagos != null && !this.datosPagos.isEmpty()) {
                for (InformacionPago p : this.datosPagos) {
                    p.setIdRegistro(cert.getId());
                }

                JpaGenericController<InformacionPago> daoPago = new JpaGenericController<InformacionPago>(InformacionPago.class);
                daoPago.create(datosPagos);
            }
            //

            this.certificadoActual = cert;

            if (this.certificadoActual.getClaseDocSolicitante() != null) {
                if (this.certificadoActual.getClaseDocSolicitante().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    Ani docAni = new Ani();
                    docAni = buscarDocumentoAni(this.certificadoActual.getNumDocSolicitante());
                    if (docAni == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.error.noexistedocani", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getNumDocSolicitante());
                        return;
                    }
                    this.certificadoActual.setNombreSolicitante("");
                    if (docAni.getANIApellido1() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docAni.getANIApellido1());
                    }
                    if (docAni.getPARId() != null) {
                        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                        Particula p = daoPart.find("Particula.findByPARId",
                                new String[]{"pARId"},
                                docAni.getPARId());
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + p.getPARDescr());
                    }
                    if (docAni.getANIApellido2() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docAni.getANIApellido2());
                    }
                    if (docAni.getANINombre1() != null) {
                        this.certificadoActual.setNombreSolicitante(certificadoActual.getNombreSolicitante() + " " + docAni.getANINombre1());
                    }
                    if (docAni.getANINombre2() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docAni.getANINombre2());
                    }

                } else {
                    SircTI docSircTI = new SircTI();
                    docSircTI = buscarDocumentoSircTI(this.certificadoActual.getNumDocSolicitante());
                    if (docSircTI == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.error.noexistedocti", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getNumDocSolicitante());
                        return;
                    }
                    this.certificadoActual.setNombreSolicitante("");
                    if (docSircTI.getApellido1() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docSircTI.getApellido1());
                    }
                    if (docSircTI.getApellido2() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docSircTI.getApellido2());
                    }
                    if (docSircTI.getNombre1() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docSircTI.getNombre1());
                    }
                    if (docSircTI.getNombre2() != null) {
                        this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreSolicitante() + " " + docSircTI.getNombre2());
                    }
                }
            } else {
                this.certificadoActual.setNombreSolicitante(this.certificadoActual.getNombreEmpresa());
            }
            this.proceso = "VL-7";

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.label.procesook", FacesMessage.SEVERITY_INFO);

        } catch (Exception e) {
            System.out.println(e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "solcer.error.grabar", FacesMessage.SEVERITY_ERROR);
        }

    }

    /**
     * Imprimir certificado para impresión
     */
    public void imprimirCertificado() {
        //validar plantilla para el certificado
        String rutaPlantilla = PropertyGetter.getConfigProperty("RUTA_PLANTILLA_CERTIFICADOS");
        this.plantillaRCD = PropertyGetter.getConfigProperty("PLANTILLA_RCD");
        this.plantillaRCM = PropertyGetter.getConfigProperty("PLANTILLA_RCM");
        this.plantillaRCNEncabezado = PropertyGetter.getConfigProperty("PLANTILLA_RCNENCABEZADO");
        this.plantillaRCNparetesco = PropertyGetter.getConfigProperty("PLANTILLA_RCNPARENTESCO");
        boolean existeRCD = false;
        //Existe plantilla para RCM
        boolean existeRCM = false;
        //Existe plantilla para RCN encabezado
        boolean existeRCNencabezado = false;
        //Existe plantilla para RCN encabezado
        boolean existeRCNparetesco = false;

        this.rutaCarga = rutaPlantilla + "/" + this.certificadoActual.getOficinaExpide().getCodOficina();
        //RCD
        File folder = new File(this.rutaCarga + "/" + this.plantillaRCD + ".docx");
        if (folder.exists() == true) {
            existeRCD = true;
        }
        //RCM
        folder = new File(this.rutaCarga + "/" + this.plantillaRCM + ".docx");
        if (folder.exists() == true) {
            existeRCM = true;
        }
        //RCN encabezado
        folder = new File(this.rutaCarga + "/" + this.plantillaRCNEncabezado + ".docx");
        if (folder.exists() == true) {
            existeRCNencabezado = true;
        }
        //RCN parentezco
        folder = new File(this.rutaCarga + "/" + this.plantillaRCNparetesco + ".docx");
        if (folder.exists() == true) {
            existeRCNparetesco = true;
        }

        if (existeRCNparetesco == false
                || existeRCNencabezado == false
                || existeRCM == false
                || existeRCD == false) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.sinplantilla", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getOficinaExpide().getDescripcion());
            return;
        }

        this.rutaDescarga = PropertyGetter.getConfigProperty("RUTA_DESCARGA_CERTIFICADOS");

        if (this.certificadoActual.getFechaExpedicion() == null) {
            this.certificadoActual.setFechaExpedicion(new Date());
        }

        WordprocessingMLPackage plantillaWord = new WordprocessingMLPackage();;
        HashMap<String, String> mapeo = new HashMap<String, String>();
        try {
            //Rutina de impresion de certificado RCD
            SircRCD sircrcd = null;
            Rcd rcd = null;
            Rcm rcm = null;
            Rcn rcn = null;
            SircRCNNip sircRCNNip = null;
            SircRCNNuip sircRCNNuip = null;
            SircRCM sircrcm = null;
            Pais pais = null;
            Depto depto = null;
            Mpio mpio = null;
            Correg correg = null;
            if (this.certificadoActual.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                rcd = buscarSerialRCD(this.certificadoActual.getSerial(), this.certificadoActual.getFechaInscripcion());
                if (rcd == null) {
                    sircrcd = buscarSerialSircRCD(this.certificadoActual.getSerial(), this.certificadoActual.getFechaInscripcion());
                    if (sircrcd == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.label.noexistercd", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getSerial());
                        return;
                    }
                }

                //cargar la plantilla
                plantillaWord = WordprocessingMLPackage.load(new java.io.File(this.rutaCarga + "/" + this.plantillaRCD + ".docx"));

                //asignar valor a los campos
                mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "yyyy"));
                mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "MMM"));
                mapeo.put("diainscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "dd"));
                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                Mpio m = daoMpio.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        this.certificadoActual.getOficinaExpide().getPais(),
                        this.certificadoActual.getOficinaExpide().getDepto(),
                        this.certificadoActual.getOficinaExpide().getMpio());
                String descmpio = m != null ? m.getDescripcion() : "";
                mapeo.put("lugaroficina", this.certificadoActual.getOficinaExpide().getPais().getDescripcion());
                if (this.certificadoActual.getOficinaExpide().getDepto().getCodDepto() > 0) {
                    mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + this.certificadoActual.getOficinaExpide().getDepto().getDescripcion());
                }
                mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + descmpio);
                mapeo.put("codoficina", this.certificadoActual.getOficinaExpide().getDescripcion());
                mapeo.put("añoexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "yyyy"));
                mapeo.put("mesexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "MMM"));
                mapeo.put("diaexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "dd"));

                if (rcd != null) {
                    mapeo.put("serial", rcd.getSerial());
                    mapeo.put("lugarfallecimiento", "");
                    if (rcd.getPaisDefuncion() != null) {
                        mapeo.put("lugarfallecimiento", rcd.getPaisDefuncion().getDescripcion());
                    }
                    if (rcd.getDeptoDefuncion() != null) {
                        if (rcd.getDeptoDefuncion().getCodDepto() > 0) {
                            mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + "-" + rcd.getDeptoDefuncion().getDescripcion());
                        }
                    }
                    if (rcd.getMpioDefuncion() != null) {
                        mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + "-" + rcd.getMpioDefuncion().getDescripcion());
                    }
                    if (rcd.getCorregDefuncion() != null && rcd.getCorregDefuncion().getIdCorreg().longValue() > 0) {
                        mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + "-" + rcd.getCorregDefuncion().getDescripcion());
                    }
                    if (rcd.getFechaDefuncion() != null) {
                        mapeo.put("añofallecimiento", DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "yyyy"));
                        mapeo.put("mesfallecimiento", DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "MMM"));
                        mapeo.put("diafallecimiento", DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "dd"));
                    } else {
                        mapeo.put("añofallecimiento", "");
                        mapeo.put("mesfallecimiento", "");
                        mapeo.put("diafallecimiento", "");
                    }
                    if (rcd.getApellido1Fallecido() != null) {
                        mapeo.put("nombrefallecido", rcd.getApellido1Fallecido());
                    } else {
                        mapeo.put("nombrefallecido", "");
                    }
                    if (rcd.getParticulaFallecido() != null) {
                        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                        Particula p = daoPart.find("Particula.findByPARId",
                                new String[]{"pARId"},
                                Integer.parseInt(rcd.getParticulaFallecido()));
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + p.getPARDescr());

                    }
                    if (rcd.getApellido2Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + rcd.getApellido2Fallecido());
                    }
                    if (rcd.getNombre1Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + rcd.getNombre1Fallecido());
                    }
                    if (rcd.getNombre2Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + rcd.getNombre2Fallecido());
                    }

                    mapeo.put("claseynumerodoc", "");
                    if (rcd.getClaseDocIdentidadFallecido() != null) {
                        if (!rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                            mapeo.put("claseynumerodoc", rcd.getClaseDocIdentidadFallecido().getClaseDoc());
                        }
                    }
                    if (rcd.getNumDocIdentidadFallecido() != null) {
                        mapeo.put("claseynumerodoc", mapeo.get("claseynumerodoc") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodoc"), rcd.getNumDocIdentidadFallecido()));
                    }
                    if (rcd.getSexo() != null) {
                        mapeo.put("sexo", rcd.getSexo().getDescripcion());
                    } else {
                        mapeo.put("sexo", "");
                    }
                    mapeo.put("nota1", rcd.getNotas() != null ? consultaNota(rcd.getNotas(), 0) : "");
                    mapeo.put("nota2", rcd.getNotas() != null ? consultaNota(rcd.getNotas(), 1) : "");
                    mapeo.put("nota3", rcd.getNotas() != null ? consultaNota(rcd.getNotas(), 2) : "");
                }

                if (sircrcd != null) {
                    mapeo.put("serial", sircrcd.getSerial());
                    pais = null;
                    if (sircrcd.getPaisDefuncion() != null) {
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircrcd.getPaisDefuncion());
                        if (pais != null) {
                            mapeo.put("lugarfallecimiento", pais.getDescripcion());
                        } else {
                            mapeo.put("lugarfallecimiento", "");
                        }
                    }
                    if (sircrcd.getDeptoDefuncion() != null && pais != null) {
                        if ((pais.getTieneDpto() == true && sircrcd.getDeptoDefuncion() > 0)) {
                            JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                            depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircrcd.getDeptoDefuncion());
                            if (depto != null) {
                                mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + " - " + depto.getDescripcion());
                            }
                        }
                    }
                    if (sircrcd.getPaisDefuncion() != null && sircrcd.getDeptoDefuncion() != null && sircrcd.getMpioDefuncion() != null) {
                        daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                        if (sircrcd.getMpioDefuncion().toString().length() <= 3) {
                            mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                    new String[]{"pais", "depto", "mpio"},
                                    sircrcd.getPaisDefuncion(),
                                    sircrcd.getDeptoDefuncion(),
                                    sircrcd.getMpioDefuncion());
                        } else {
                            mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircrcd.getMpioDefuncion());
                        }
                        if (mpio != null) {
                            mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + " - " + mpio.getDescripcion());
                        }
                    }
                    if (sircrcd.getCorregDefuncion() != null) {
                        if (sircrcd.getCorregDefuncion() > 0) {
                            JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                            correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircrcd.getDeptoDefuncion(), sircrcd.getMpioDefuncion(), sircrcd.getCorregDefuncion());
                            if (correg != null) {
                                mapeo.put("lugarfallecimiento", mapeo.get("lugarfallecimiento") + " - " + correg.getDescripcion());
                            }
                        }
                    }
                    if (sircrcd.getFechaDefuncion() != null) {
                        mapeo.put("añofallecimiento", DateOperations.getFechaFormateada(sircrcd.getFechaDefuncion(), "yyyy"));
                        mapeo.put("mesfallecimiento", DateOperations.getFechaFormateada(sircrcd.getFechaDefuncion(), "MMM"));
                        mapeo.put("diafallecimiento", DateOperations.getFechaFormateada(sircrcd.getFechaDefuncion(), "dd"));
                    } else {
                        mapeo.put("añofallecimiento", "");
                        mapeo.put("mesfallecimiento", "");
                        mapeo.put("diafallecimiento", "");
                    }
                    if (sircrcd.getApellido1Fallecido() != null) {
                        mapeo.put("nombrefallecido", sircrcd.getApellido1Fallecido());
                    } else {
                        mapeo.put("nombrefallecido", "");
                    }
                    if (sircrcd.getApellido2Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + sircrcd.getApellido2Fallecido());
                    }
                    if (sircrcd.getNombre1Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + sircrcd.getNombre1Fallecido());
                    }
                    if (sircrcd.getNombre2Fallecido() != null) {
                        mapeo.put("nombrefallecido", mapeo.get("nombrefallecido") + " " + sircrcd.getNombre2Fallecido());
                    }
                    mapeo.put("claseynumerodoc", "");
                    if (sircrcd.getClaseDocIdentidadFallecido() != null) {
                        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircrcd.getClaseDocIdentidadFallecido());
                        if (claseDoc != null) {
                            if (!claseDoc.getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                mapeo.put("claseynumerodoc", sircrcd.getClaseDocIdentidadFallecido());
                            }
                        }
                    }
                    if (sircrcd.getNumDocIdentidadFallecido() != null) {
                        mapeo.put("claseynumerodoc", mapeo.get("claseynumerodoc") + " " + valNumDoc.restaurarNumDoc(sircrcd.getClaseDocIdentidadFallecido(), sircrcd.getNumDocIdentidadFallecido()));
                    }
                    if (sircrcd.getSexo() != null) {
                        JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                        Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sircrcd.getSexo());
                        if (datosSexo != null) {
                            mapeo.put("sexo", datosSexo.getDescripcion());
                        } else {
                            mapeo.put("sexo", "");
                        }
                    } else {
                        mapeo.put("sexo", "");
                    }
                    mapeo.put("nota1", sircrcd.getNotas() != null ? consultaNota(sircrcd.getNotas(), 0) : "");
                    mapeo.put("nota2", sircrcd.getNotas() != null ? consultaNota(sircrcd.getNotas(), 1) : "");
                    mapeo.put("nota3", sircrcd.getNotas() != null ? consultaNota(sircrcd.getNotas(), 2) : "");
                }

            }

            //Rutina de impresion de certificado RCM
            if (this.certificadoActual.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                rcm = buscarSerialRCM(this.certificadoActual.getSerial(), this.certificadoActual.getFechaInscripcion());
                if (rcm == null) {
                    sircrcm = buscarSerialSircRCM(this.certificadoActual.getSerial(), this.certificadoActual.getFechaInscripcion());
                    if (sircrcm == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.label.noexistercm", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getSerial());
                        return;
                    }
                }

                //cargar la plantilla
                plantillaWord = WordprocessingMLPackage.load(new java.io.File(this.rutaCarga + "/" + this.plantillaRCM + ".docx"));

                //asignar valor a los campos
                mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "yyyy"));
                mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "MMM"));
                mapeo.put("diainscripcion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaInscripcion(), "dd"));
                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                Mpio m = daoMpio.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        this.certificadoActual.getOficinaExpide().getPais(),
                        this.certificadoActual.getOficinaExpide().getDepto(),
                        this.certificadoActual.getOficinaExpide().getMpio());
                String descmpio = m != null ? m.getDescripcion() : "";
                mapeo.put("lugaroficina", this.certificadoActual.getOficinaExpide().getPais().getDescripcion());
                if (this.certificadoActual.getOficinaExpide().getDepto().getCodDepto() > 0) {
                    mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + this.certificadoActual.getOficinaExpide().getDepto().getDescripcion());
                }
                mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + descmpio);
                mapeo.put("codoficina", this.certificadoActual.getOficinaExpide().getDescripcion());
                mapeo.put("añoexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "yyyy"));
                mapeo.put("mesexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "MMM"));
                mapeo.put("diaexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "dd"));

                if (rcm != null) {
                    mapeo.put("serial", rcm.getSerial());
                    mapeo.put("lugarcelebracion", "");
                    if (rcm.getPaisCelebracion() != null) {
                        mapeo.put("lugarcelebracion", rcm.getPaisCelebracion().getDescripcion());
                    }
                    if (rcm.getDeptoCelebracion() != null) {
                        if (rcm.getDeptoCelebracion().getCodDepto() > 0) {
                            mapeo.put("lugarcelebracion", mapeo.get("lugarcelebracion") + "-" + rcm.getDeptoCelebracion().getDescripcion());
                        }
                    }
                    if (rcm.getMpioCelebracion() != null) {
                        mapeo.put("lugarcelebracion", mapeo.get("lugarcelebracion") + "-" + rcm.getMpioCelebracion().getDescripcion());
                    }
                    if (rcm.getFechaCelebracionMatrimonio() != null) {
                        mapeo.put("añocelebracion", DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "yyyy"));
                        mapeo.put("mescelebracion", DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "MMM"));
                        mapeo.put("diacelebracion", DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "dd"));
                    } else {
                        mapeo.put("añocelebracion", "");
                        mapeo.put("mescelebracion", "");
                        mapeo.put("diacelebracion", "");
                    }
                    if (rcm.getEntidadQueAcredita() != null) {
                        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                        Oficina o = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"}, rcm.getEntidadQueAcredita());
                        String descofi = o != null ? o.getDescripcion() : "";
                        mapeo.put("entidadacredita", descofi);
                    } else {
                        mapeo.put("entidadacredita", "");
                    }

                    if (rcm.getPrimerApellidoDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", rcm.getPrimerApellidoDeLaContrayente());
                    } else {
                        mapeo.put("nombrelacontrayente", "");
                    }
                    if (rcm.getSegundoApellidoContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + rcm.getSegundoApellidoDeLaContrayente());
                    }
                    if (rcm.getPrimerNombreDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + rcm.getPrimerNombreDeLaContrayente());
                    }
                    if (rcm.getSegundoNombreDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + rcm.getSegundoNombreDeLaContrayente());
                    }
                    mapeo.put("claseynumerodoclacontrayente", "");
                    if (rcm.getClaseDocDeLaContrayente() != null) {
                        if (!rcm.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                            mapeo.put("claseynumerodoclacontrayente", rcm.getClaseDocDeLaContrayente().getClaseDoc());
                        }
                    }
                    if (rcm.getNumDocDeLaContrayente() != null) {
                        mapeo.put("claseynumerodoclacontrayente", mapeo.get("claseynumerodoclacontrayente") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodoclacontrayente"), rcm.getNumDocDeLaContrayente()));
                    }
                    if (rcm.getSegundoNombreDeLaContrayente() != null) {
                        mapeo.put("nombreelcontrayente", rcm.getPrimerApellidoContrayente());
                    } else {
                        mapeo.put("nombreelcontrayente", "");
                    }
                    if (rcm.getSegundoApellidoContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + rcm.getSegundoApellidoContrayente());
                    }
                    if (rcm.getPrimerNombreContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + rcm.getPrimerNombreContrayente());
                    }
                    if (rcm.getSegundoNombreContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + rcm.getSegundoNombreContrayente());
                    }
                    mapeo.put("claseynumerodocelcontrayente", "");
                    if (rcm.getClaseDocContrayente() != null) {
                        if (!rcm.getClaseDocDeLaContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                            mapeo.put("claseynumerodocelcontrayente", rcm.getClaseDocContrayente().getClaseDoc());
                        }
                    }
                    if (rcm.getNumDocContrayente() != null) {
                        mapeo.put("claseynumerodocelcontrayente", mapeo.get("claseynumerodocelcontrayente") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocelcontrayente"), rcm.getNumDocContrayente()));
                    }
                    mapeo.put("nota1", rcm.getNotas() != null ? consultaNota(rcm.getNotas(), 0) : "");
                    mapeo.put("nota2", rcm.getNotas() != null ? consultaNota(rcm.getNotas(), 1) : "");
                    mapeo.put("nota3", rcm.getNotas() != null ? consultaNota(rcm.getNotas(), 2) : "");
                }

                if (sircrcm != null) {
                    mapeo.put("serial", sircrcm.getSerial());
                    mapeo.put("lugarcelebracion", "");
                    pais = null;
                    if (sircrcm.getPaisCelebracion() != null) {
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircrcm.getPaisCelebracion());
                        if (pais != null) {
                            mapeo.put("lugarcelebracion", pais.getDescripcion());
                        }
                    }
                    if (sircrcm.getDepartamentoCelebracion() != null && pais != null) {
                        if (pais.getTieneDpto() == true && sircrcm.getDepartamentoCelebracion() > 0) {
                            JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                            depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircrcm.getDepartamentoCelebracion());
                            if (depto != null) {
                                mapeo.put("lugarcelebracion", mapeo.get("lugarcelebracion") + " - " + depto.getDescripcion());
                            }
                        }
                    }
                    if (sircrcm.getPaisCelebracion() != null && sircrcm.getDepartamentoCelebracion() != null && sircrcm.getMpioCelebracion() != null) {
                        daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                        if (sircrcm.getMpioCelebracion().toString().length() <= 3) {
                            mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                    new String[]{"pais", "depto", "mpio"},
                                    sircrcm.getPaisCelebracion(),
                                    sircrcm.getDepartamentoCelebracion(),
                                    sircrcm.getMpioCelebracion());
                        } else {
                            mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircrcm.getMpioCelebracion());
                        }
                        if (mpio != null) {
                            mapeo.put("lugarcelebracion", mapeo.get("lugarcelebracion") + " - " + mpio.getDescripcion());
                        }
                    }
                    if (sircrcm.getFechaCelebracionMatrimonio() != null) {
                        mapeo.put("añocelebracion", DateOperations.getFechaFormateada(sircrcm.getFechaCelebracionMatrimonio(), "yyyy"));
                        mapeo.put("mescelebracion", DateOperations.getFechaFormateada(sircrcm.getFechaCelebracionMatrimonio(), "MMM"));
                        mapeo.put("diacelebracion", DateOperations.getFechaFormateada(sircrcm.getFechaCelebracionMatrimonio(), "dd"));
                    } else {
                        mapeo.put("añocelebracion", "");
                        mapeo.put("mescelebracion", "");
                        mapeo.put("diacelebracion", "");
                    }
                    mapeo.put("entidadacredita", "");
                    if (sircrcm.getPrimerApellidoDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", sircrcm.getPrimerApellidoDeLaContrayente());
                    } else {
                        mapeo.put("nombrelacontrayente", "");
                    }
                    if (sircrcm.getSegundoApellidoContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + sircrcm.getSegundoApellidoDeLaContrayente());
                    }
                    if (sircrcm.getPrimerNombreDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + sircrcm.getPrimerNombreDeLaContrayente());
                    }
                    if (sircrcm.getSegundoNombreDeLaContrayente() != null) {
                        mapeo.put("nombrelacontrayente", mapeo.get("nombrelacontrayente") + " " + sircrcm.getSegundoNombreDeLaContrayente());
                    }
                    mapeo.put("claseynumerodoclacontrayente", "");
                    if (sircrcm.getClaseDocDeLaContrayente() != null) {
                        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircrcm.getClaseDocDeLaContrayente());
                        if (claseDoc != null) {
                            if (!claseDoc.getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                mapeo.put("claseynumerodoclacontrayente", sircrcm.getClaseDocDeLaContrayente());
                            }
                        }
                    }
                    if (sircrcm.getNumDocDeLaContrayente() != null) {
                        mapeo.put("claseynumerodoclacontrayente", mapeo.get("claseynumerodoclacontrayente") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodoclacontrayente"), sircrcm.getNumDocDeLaContrayente()));
                    }
                    if (sircrcm.getPrimerApellidoContrayente() != null) {
                        mapeo.put("nombreelcontrayente", sircrcm.getPrimerApellidoContrayente());
                    } else {
                        mapeo.put("nombreelcontrayente", "");
                    }
                    if (sircrcm.getSegundoApellidoContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + sircrcm.getSegundoApellidoContrayente());
                    }
                    if (sircrcm.getPrimerNombreContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + sircrcm.getPrimerNombreContrayente());
                    }
                    if (sircrcm.getSegundoNombreContrayente() != null) {
                        mapeo.put("nombreelcontrayente", mapeo.get("nombreelcontrayente") + " " + sircrcm.getSegundoNombreContrayente());
                    }
                    mapeo.put("claseynumerodocelcontrayente", "");
                    if (sircrcm.getClaseDocContrayente() != null) {
                        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircrcm.getClaseDocContrayente());
                        if (claseDoc != null) {
                            if (!claseDoc.getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                mapeo.put("claseynumerodocelcontrayente", sircrcm.getClaseDocDeLaContrayente());
                            }
                        }
                    }
                    if (sircrcm.getNumDocContrayente() != null) {
                        mapeo.put("claseynumerodocelcontrayente", mapeo.get("claseynumerodocelcontrayente") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocelcontrayente"), sircrcm.getNumDocContrayente()));
                    }
                    mapeo.put("nota1", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 0) : "");
                    mapeo.put("nota2", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 1) : "");
                    mapeo.put("nota3", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 2) : "");
                    mapeo.put("nota4", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 3) : "");
                    mapeo.put("nota5", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 4) : "");
                    mapeo.put("nota6", sircrcm.getNotas() != null ? consultaNota(sircrcm.getNotas(), 5) : "");
                }
            }

            //Rutina de impresion de certificado RCM
            if (this.certificadoActual.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                rcn = buscarSerialRCN(this.certificadoActual.getNumeroDocumento());
                if (rcn == null) {
                    sircRCNNip = buscarDocumentoSircRCNNip(this.certificadoActual.getNumeroDocumento());
                    if (sircRCNNip == null) {
                        sircRCNNuip = buscarDocumentoSircRCNNuip(this.certificadoActual.getNumeroDocumento());
                        if (sircRCNNuip == null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "gencer.label.noexistercn", FacesMessage.SEVERITY_ERROR, this.certificadoActual.getNumeroDocumento());
                            return;
                        }
                    }

                }

                //asignar valor a los campos
                mapeo.put("nombresolicitante", this.certificadoActual.getNombreSolicitante());
                if (this.certificadoActual.getNumDocSolicitante() != null) {
                    mapeo.put("claseynumerodocsolicitante", this.certificadoActual.getClaseDocSolicitante() + " " + valNumDoc.restaurarNumDoc(this.certificadoActual.getClaseDocSolicitante(), this.certificadoActual.getNumDocSolicitante()));
                } else {
                    mapeo.put("claseynumerodocsolicitante", "");
                }

                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                Mpio m = daoMpio.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        this.certificadoActual.getOficinaExpide().getPais(),
                        this.certificadoActual.getOficinaExpide().getDepto(),
                        this.certificadoActual.getOficinaExpide().getMpio());
                String descmpio = m != null ? m.getDescripcion() : "";
                mapeo.put("lugaroficina", this.certificadoActual.getOficinaExpide().getPais().getDescripcion());
                if (this.certificadoActual.getOficinaExpide().getDepto().getCodDepto() > 0) {
                    mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + this.certificadoActual.getOficinaExpide().getDepto().getDescripcion());
                }
                mapeo.put("lugaroficina", mapeo.get("lugaroficina") + " " + descmpio);

                mapeo.put("codoficina", this.certificadoActual.getOficinaExpide().getDescripcion());
                mapeo.put("añoexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "yyyy"));
                mapeo.put("mesexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "MMM"));
                mapeo.put("diaexpedicion", DateOperations.getFechaFormateada(this.certificadoActual.getFechaExpedicion(), "dd"));

                if (this.certificadoActual.getTipoCertificacion().equals("Encabezado")) {
                    //cargar la plantilla
                    plantillaWord = WordprocessingMLPackage.load(new java.io.File(this.rutaCarga + "/" + this.plantillaRCNEncabezado + ".docx"));

                    if (rcn != null) {
                        if (rcn.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }

                        if (rcn.getNumeroDocIdentidadInscrito() != null) {
                            mapeo.put("numerodoc", valNumDoc.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito()));
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (rcn.getPrimerApellidoInscrito() != null) {
                            mapeo.put("nombreinscrito", rcn.getPrimerApellidoInscrito());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (rcn.getParticulaInscrito() != null) {
                            ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                            Particula p = daoPart.find("Particula.findByPARId",
                                    new String[]{"pARId"},
                                    Integer.parseInt(rcn.getParticulaInscrito()));
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + p.getPARDescr());
                        }
                        if (rcn.getSegundoApellidoInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getSegundoApellidoInscrito());
                        }
                        if (rcn.getPrimerNombreInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getPrimerNombreInscrito());
                        }
                        if (rcn.getSegundoNombreInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getSegundoNombreInscrito());
                        }
                        if (rcn.getFechaNacimientoInscrito() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (rcn.getSexo() != null) {
                            mapeo.put("sexo", rcn.getSexo().getDescripcion());
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (rcn.getGrupoSang() != null) {
                            mapeo.put("tiposanguineo", rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() + " " + rcn.getGrupoSang().getGrupoSangPK().getFactorRh());
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        if (rcn.getPaisNacimientoInscrito() != null) {
                            mapeo.put("lugarnacimiento", rcn.getPaisNacimientoInscrito().getDescripcion());
                        }
                        if (rcn.getDeptoNacimientoInscrito() != null) {
                            if (rcn.getDeptoNacimientoInscrito().getCodDepto() > 0) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getDeptoNacimientoInscrito().getDescripcion());
                            }
                        }
                        if (rcn.getMpioNacimientoInscrito() != null) {
                            mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getMpioNacimientoInscrito().getDescripcion());
                        }
                        if (rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getIdCorreg().longValue() > 0) {
                            mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getCorregNacimientoInscrito().getDescripcion());
                        }
                        mapeo.put("serial", rcn.getSerial());
                        mapeo.put("nota1", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 0) : "");
                        mapeo.put("nota2", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 1) : "");
                        mapeo.put("nota3", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 2) : "");
                        mapeo.put("nota4", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 3) : "");
                        mapeo.put("nota5", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 4) : "");
                        mapeo.put("nota6", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 5) : "");

                    }

                    if (sircRCNNuip != null) {
                        if (sircRCNNuip.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }

                        if (sircRCNNuip.getNUIPNumerico() != null) {
                            mapeo.put("numerodoc", sircRCNNuip.getNUIPNumerico());
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (sircRCNNuip.getApellido1() != null) {
                            mapeo.put("nombreinscrito", sircRCNNuip.getApellido1());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (sircRCNNuip.getApellido2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getApellido2());
                        }
                        if (sircRCNNuip.getNombre1() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getNombre1());
                        }
                        if (sircRCNNuip.getNombre2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getNombre2());
                        }
                        if (sircRCNNuip.getFechaNacimiento() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (sircRCNNuip.getSexo() != null) {
                            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                            Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sircRCNNuip.getSexo());
                            if (datosSexo != null) {
                                mapeo.put("sexo", datosSexo.getDescripcion());
                            } else {
                                mapeo.put("sexo", "");
                            }
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (sircRCNNuip.getGrupoSang() != null) {
                            GrupoSang grupoSang;
                            JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
                            grupoSang = daoGrupoSang.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, sircRCNNuip.getGrupoSang());
                            if (grupoSang != null) {
                                mapeo.put("tiposanguineo", grupoSang.getGrupoSangPK().getGrupoSang() + " " + grupoSang.getGrupoSangPK().getFactorRh());
                            } else {
                                mapeo.put("tiposanguineo", "");
                            }
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        pais = null;
                        if (sircRCNNuip.getPaisNacimiento() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.getPaisNacimiento());
                            if (pais != null) {
                                mapeo.put("lugarnacimiento", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNuip.getDeptoNacimiento() != null && pais != null) {
                            if (pais.getTieneDpto() == true && sircRCNNuip.getDeptoNacimiento() > 0) {
                                JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                                depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircRCNNuip.getDeptoNacimiento());
                                if (depto != null) {
                                    mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + depto.getDescripcion());
                                }
                            }
                        }
                        if (sircRCNNuip.getPaisNacimiento() != null && sircRCNNuip.getDeptoNacimiento() != null && sircRCNNuip.getMpioNacimiento() != null) {
                            daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                            if (sircRCNNuip.getMpioNacimiento().toString().length() <= 3) {
                                mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        sircRCNNuip.getPaisNacimiento(),
                                        sircRCNNuip.getDeptoNacimiento(),
                                        sircRCNNuip.getMpioNacimiento());
                            } else {
                                mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircRCNNuip.getMpioNacimiento());
                            }
                            if (mpio != null) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + mpio.getDescripcion());
                            }
                            if (sircRCNNuip.getCorregNacimiento() != null) {
                                if (sircRCNNuip.getCorregNacimiento() > 0) {
                                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                                    correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircRCNNuip.getDeptoNacimiento(), sircRCNNuip.getMpioNacimiento(), sircRCNNuip.getCorregNacimiento());
                                    if (correg != null) {
                                        mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + correg.getDescripcion());
                                    }
                                }
                            }
                        }
                        mapeo.put("serial", sircRCNNuip.getSerial());
                        mapeo.put("nota1", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 0) : "");
                        mapeo.put("nota2", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 1) : "");
                        mapeo.put("nota3", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 2) : "");
                        mapeo.put("nota4", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 3) : "");
                        mapeo.put("nota5", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 4) : "");
                        mapeo.put("nota6", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 5) : "");
                    }

                    if (sircRCNNip != null) {
                        if (sircRCNNip.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }
                        if (sircRCNNip.getNip() != null) {
                            mapeo.put("numerodoc", sircRCNNip.getNip());
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (sircRCNNip.getApellido1() != null) {
                            mapeo.put("nombreinscrito", sircRCNNip.getApellido1());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (sircRCNNip.getApellido2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getApellido2());
                        }
                        if (sircRCNNip.getNombre1() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getNombre1());
                        }
                        if (sircRCNNip.getNombre2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getNombre2());
                        }
                        if (sircRCNNip.getFechaNacimiento() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (sircRCNNip.getSexo() != null) {
                            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                            Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sircRCNNip.getSexo());
                            if (datosSexo != null) {
                                mapeo.put("sexo", datosSexo.getDescripcion());
                            } else {
                                mapeo.put("sexo", "");
                            }
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (sircRCNNip.getGrupoSang() != null) {
                            GrupoSang grupoSang;
                            JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
                            grupoSang = daoGrupoSang.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, sircRCNNip.getGrupoSang());
                            if (grupoSang != null) {
                                mapeo.put("tiposanguineo", grupoSang.getGrupoSangPK().getGrupoSang() + " " + grupoSang.getGrupoSangPK().getFactorRh());
                            } else {
                                mapeo.put("tiposanguineo", "");
                            }
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        pais = null;
                        if (sircRCNNip.getPaisNacimiento() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.getPaisNacimiento());
                            if (pais != null) {
                                mapeo.put("lugarnacimiento", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNip.getDeptoNacimiento() != null && pais != null) {
                            if (pais.getTieneDpto() == true && sircRCNNip.getDeptoNacimiento() > 0) {
                                JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                                depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircRCNNip.getDeptoNacimiento());
                                if (depto != null) {
                                    mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + depto.getDescripcion());
                                }
                            }
                        }
                        if (sircRCNNip.getPaisNacimiento() != null && sircRCNNip.getDeptoNacimiento() != null && sircRCNNip.getMpioNacimiento() != null) {
                            daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                            if (sircRCNNip.getMpioNacimiento().toString().length() <= 3) {
                                mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        sircRCNNip.getPaisNacimiento(),
                                        sircRCNNip.getDeptoNacimiento(),
                                        sircRCNNip.getMpioNacimiento());
                            } else {
                                mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircRCNNip.getMpioNacimiento());
                            }
                            if (mpio != null) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + mpio.getDescripcion());
                            }
                            if (sircRCNNip.getCorregNacimiento() != null) {
                                if (sircRCNNip.getCorregNacimiento() > 0) {
                                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                                    correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircRCNNip.getDeptoNacimiento(), sircRCNNip.getMpioNacimiento(), sircRCNNip.getCorregNacimiento());
                                    if (correg != null) {
                                        mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + correg.getDescripcion());
                                    }
                                }
                            }
                        }

                        if (sircRCNNip.getSerial() != null) {
                            mapeo.put("serial", sircRCNNip.getSerial());
                        } else {
                            mapeo.put("serial", "");
                        }
                        mapeo.put("nota1", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 0) : "");
                        mapeo.put("nota2", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 1) : "");
                        mapeo.put("nota3", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 2) : "");
                        mapeo.put("nota4", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 3) : "");
                        mapeo.put("nota5", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 4) : "");
                        mapeo.put("nota6", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 5) : "");
                    }
                }

                if (this.certificadoActual.getTipoCertificacion().equals("Parentesco")) {
                    //cargar la plantilla
                    plantillaWord = WordprocessingMLPackage.load(new java.io.File(this.rutaCarga + "/" + this.plantillaRCNparetesco + ".docx"));

                    //asignar valor a los campos
                    if (rcn != null) {
                        if (rcn.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }
                        if (rcn.getNumeroDocIdentidadInscrito() != null) {
                            mapeo.put("numerodoc", valNumDoc.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito()));
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (rcn.getPrimerApellidoInscrito() != null) {
                            mapeo.put("nombreinscrito", rcn.getPrimerApellidoInscrito());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (rcn.getParticulaInscrito() != null) {
                            ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                            Particula p = daoPart.find("Particula.findByPARId",
                                    new String[]{"pARId"},
                                    Integer.parseInt(rcn.getParticulaInscrito()));
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + p.getPARDescr());
                        }
                        if (rcn.getSegundoApellidoInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getSegundoApellidoInscrito());
                        }
                        if (rcn.getPrimerNombreInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getPrimerNombreInscrito());
                        }
                        if (rcn.getSegundoNombreInscrito() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + rcn.getSegundoNombreInscrito());
                        }
                        if (rcn.getFechaNacimientoInscrito() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (rcn.getSexo() != null) {
                            mapeo.put("sexo", rcn.getSexo().getDescripcion());
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (rcn.getGrupoSang() != null) {
                            mapeo.put("tiposanguineo", rcn.getGrupoSang().getGrupoSangPK().getGrupoSang() + " " + rcn.getGrupoSang().getGrupoSangPK().getFactorRh());
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        if (rcn.getPaisNacimientoInscrito() != null) {
                            mapeo.put("lugarnacimiento", rcn.getPaisNacimientoInscrito().getDescripcion());
                        }
                        if (rcn.getDeptoNacimientoInscrito() != null) {
                            if (rcn.getDeptoNacimientoInscrito().getCodDepto() > 0) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getDeptoNacimientoInscrito().getDescripcion());
                            }
                        }
                        if (rcn.getMpioNacimientoInscrito() != null) {
                            mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getMpioNacimientoInscrito().getDescripcion());
                        }
                        if (rcn.getCorregNacimientoInscrito() != null && rcn.getCorregNacimientoInscrito().getIdCorreg().longValue() > 0) {
                            mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + "-" + rcn.getCorregNacimientoInscrito().getDescripcion());
                        }
                        if (rcn.getSerial() != null) {
                            mapeo.put("serial", rcn.getSerial());
                        } else {
                            mapeo.put("serial", "");
                        }
                        if (rcn.getPrimerApellidoMadre() != null) {
                            mapeo.put("nombremadre", rcn.getPrimerApellidoMadre());
                        } else {
                            mapeo.put("nombremadre", "");
                        }
                        if (rcn.getParticulaMadre() != null) {
                            ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                            Particula p = daoPart.find("Particula.findByPARId",
                                    new String[]{"pARId"},
                                    Integer.parseInt(rcn.getParticulaMadre()));
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + p.getPARDescr());
                        }
                        if (rcn.getSegundoApellidoMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + rcn.getSegundoApellidoMadre());
                        }
                        if (rcn.getPrimerNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + rcn.getPrimerNombreMadre());
                        }
                        if (rcn.getSegundoNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + rcn.getSegundoNombreMadre());
                        }
                        mapeo.put("claseynumerodocmadre", "");
                        if (rcn.getClaseDocIdentidadMadre() != null) {
                            if (!rcn.getClaseDocIdentidadMadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                mapeo.put("claseynumerodocmadre", rcn.getClaseDocIdentidadMadre().getClaseDoc());
                            }
                        }
                        if (rcn.getNumDocIdentidadMadre() != null) {
                            mapeo.put("claseynumerodocmadre", mapeo.get("claseynumerodocmadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocmadre"), rcn.getNumDocIdentidadMadre()));
                        }
                        if (rcn.getPrimeraNacionalidadMadre() != null) {
                            mapeo.put("nacionalidadmadre", rcn.getPrimeraNacionalidadMadre().getDescripcion());
                        } else {
                            mapeo.put("nacionalidadmadre", "");
                        }
                        if (rcn.getPrimerApellidoPadre() != null) {
                            mapeo.put("nombrepadre", rcn.getPrimerApellidoPadre());
                        } else {
                            mapeo.put("nombrepadre", "");
                        }
                        /* Se retira el manejo de la partícula del padre ya que no aplica.
                         * if (rcn.getParticulaPadre() != null) {
                         daoPart = new ANIGenericController<Particula>(Particula.class);
                         Particula p = daoPart.find("Particula.findByPARId",
                         new String[]{"pARId"},
                         Integer.parseInt(rcn.getParticulaPadre()));
                         mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + p.getPARDescr());
                         }*/
                        if (rcn.getSegundoApellidoPadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + rcn.getSegundoApellidoPadre());
                        }
                        if (rcn.getPrimerNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + rcn.getPrimerNombrePadre());
                        }
                        if (rcn.getSegundoNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + rcn.getSegundoNombrePadre());
                        }
                        mapeo.put("claseynumerodocpadre", "");
                        if (rcn.getClaseDocIdentidadPadre() != null) {
                            if (!rcn.getClaseDocIdentidadPadre().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                mapeo.put("claseynumerodocpadre", rcn.getClaseDocIdentidadPadre().getClaseDoc());
                            }
                        }
                        if (rcn.getNumeroDocIdentidadPadre() != null) {
                            mapeo.put("claseynumerodocpadre", mapeo.get("claseynumerodocpadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocpadre"), rcn.getNumeroDocIdentidadPadre()));
                        }
                        if (rcn.getPrimeraNacionalidadPadre() != null) {
                            mapeo.put("nacionalidadpadre", rcn.getPrimeraNacionalidadPadre().getDescripcion());
                        } else {
                            mapeo.put("nacionalidadpadre", "");
                        }
                        mapeo.put("nota1", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 0) : "");
                        mapeo.put("nota2", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 1) : "");
                        mapeo.put("nota3", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 2) : "");
                        mapeo.put("nota4", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 3) : "");
                        mapeo.put("nota5", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 4) : "");
                        mapeo.put("nota6", rcn.getNotas() != null ? consultaNota(rcn.getNotas(), 5) : "");

                    }

                    if (sircRCNNuip != null) {
                        if (sircRCNNuip.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }
                        if (sircRCNNuip.getNUIPNumerico() != null) {
                            mapeo.put("numerodoc", sircRCNNuip.getNUIPNumerico());
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (sircRCNNuip.getApellido1() != null) {
                            mapeo.put("nombreinscrito", sircRCNNuip.getApellido1());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (sircRCNNuip.getApellido2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getApellido2());
                        }
                        if (sircRCNNuip.getNombre1() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getNombre1());
                        }
                        if (sircRCNNuip.getNombre2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNuip.getNombre2());
                        }
                        if (sircRCNNuip.getFechaNacimiento() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (sircRCNNuip.getSexo() != null) {
                            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                            Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sircRCNNuip.getSexo());
                            if (datosSexo != null) {
                                mapeo.put("sexo", datosSexo.getDescripcion());
                            } else {
                                mapeo.put("sexo", "");
                            }
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (sircRCNNuip.getGrupoSang() != null) {
                            GrupoSang grupoSang;
                            JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
                            grupoSang = daoGrupoSang.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, sircRCNNuip.getGrupoSang());
                            if (grupoSang != null) {
                                mapeo.put("tiposanguineo", grupoSang.getGrupoSangPK().getGrupoSang() + " " + grupoSang.getGrupoSangPK().getFactorRh());
                            } else {
                                mapeo.put("tiposanguineo", "");
                            }
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        pais = null;
                        if (sircRCNNuip.getPaisNacimiento() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.getPaisNacimiento());
                            if (pais != null) {
                                mapeo.put("lugarnacimiento", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNuip.getDeptoNacimiento() != null && pais != null) {
                            if (pais.getTieneDpto() == true && sircRCNNuip.getDeptoNacimiento() > 0) {
                                JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                                depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircRCNNuip.getDeptoNacimiento());
                                if (depto != null) {
                                    mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + depto.getDescripcion());
                                }
                            }
                        }
                        if (sircRCNNuip.getPaisNacimiento() != null && sircRCNNuip.getDeptoNacimiento() != null && sircRCNNuip.getMpioNacimiento() != null) {
                            daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                            if (sircRCNNuip.getMpioNacimiento().toString().length() <= 3) {
                                mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        sircRCNNuip.getPaisNacimiento(),
                                        sircRCNNuip.getDeptoNacimiento(),
                                        sircRCNNuip.getMpioNacimiento());
                            } else {
                                mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircRCNNuip.getMpioNacimiento());
                            }
                            if (mpio != null) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + mpio.getDescripcion());
                            }
                            if (sircRCNNuip.getCorregNacimiento() != null) {
                                if (sircRCNNuip.getCorregNacimiento() > 0) {
                                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                                    correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircRCNNuip.getDeptoNacimiento(), sircRCNNuip.getMpioNacimiento(), sircRCNNuip.getCorregNacimiento());
                                    if (correg != null) {
                                        mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + correg.getDescripcion());
                                    }
                                }
                            }
                        }

                        if (sircRCNNuip.getSerial() != null) {
                            mapeo.put("serial", sircRCNNuip.getSerial());
                        } else {
                            mapeo.put("serial", "");
                        }
                        if (sircRCNNuip.getPrimerApellidoMadre() != null) {
                            mapeo.put("nombremadre", sircRCNNuip.getPrimerApellidoMadre());
                        } else {
                            mapeo.put("nombremadre", "");
                        }
                        if (sircRCNNuip.getSegundoApellidoMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNuip.getSegundoApellidoMadre());
                        }
                        if (sircRCNNuip.getPrimerNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNuip.getPrimerNombreMadre());
                        }
                        if (sircRCNNuip.getSegundoNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNuip.getSegundoNombreMadre());
                        }
                        mapeo.put("claseynumerodocmadre", "");
                        if (sircRCNNuip.getClaseDocMadre() != null) {
                            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircRCNNuip.getClaseDocMadre());
                            if (claseDoc != null) {
                                if (!sircRCNNuip.getClaseDocMadre().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                    mapeo.put("claseynumerodocmadre", sircRCNNuip.getClaseDocMadre());
                                }
                            }
                        }
                        if (sircRCNNuip.getNumDocMadre() != null) {
                            mapeo.put("claseynumerodocmadre", mapeo.get("claseynumerodocmadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocmadre"), sircRCNNuip.getNumDocMadre()));
                        }
                        mapeo.put("nacionalidadmadre", "");
                        if (sircRCNNuip.getPrimeraNacionalidadMadre() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.getPrimeraNacionalidadMadre());
                            if (pais != null) {
                                mapeo.put("nacionalidadmadre", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNuip.getPrimerApellidoPadre() != null) {
                            mapeo.put("nombrepadre", sircRCNNuip.getPrimerApellidoPadre());
                        } else {
                            mapeo.put("nombrepadre", "");
                        }
                        if (sircRCNNuip.getSegundoApellidoPadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNuip.getSegundoApellidoPadre());
                        }
                        if (sircRCNNuip.getPrimerNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNuip.getPrimerNombrePadre());
                        }
                        if (sircRCNNuip.getSegundoNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNuip.getSegundoNombrePadre());
                        }
                        mapeo.put("claseynumerodocpadre", "");
                        if (sircRCNNuip.getClaseDocPadre() != null) {
                            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircRCNNuip.getClaseDocPadre());
                            if (claseDoc != null) {
                                if (!sircRCNNuip.getClaseDocPadre().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                    mapeo.put("claseynumerodocpadre", sircRCNNuip.getClaseDocPadre());
                                }
                            }
                        }
                        if (sircRCNNuip.getNumDocPadre() != null) {
                            mapeo.put("claseynumerodocpadre", mapeo.get("claseynumerodocpadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocpadre"), sircRCNNuip.getNumDocPadre()));
                        }
                        mapeo.put("nacionalidadpadre", "");
                        if (sircRCNNuip.getPrimeraNacionalidadPadre() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.getPrimeraNacionalidadPadre());
                            if (pais != null) {
                                mapeo.put("nacionalidadpadre", pais.getDescripcion());
                            }
                        }
                        mapeo.put("nota1", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 0) : "");
                        mapeo.put("nota2", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 1) : "");
                        mapeo.put("nota3", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 2) : "");
                        mapeo.put("nota4", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 3) : "");
                        mapeo.put("nota5", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 4) : "");
                        mapeo.put("nota6", sircRCNNuip.getNotas() != null ? consultaNota(sircRCNNuip.getNotas(), 5) : "");
                    }

                    if (sircRCNNip != null) {
                        if (sircRCNNip.getFechaInscripcion() != null) {
                            mapeo.put("añoinscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "yyyy"));
                            mapeo.put("mesinscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "MMM"));
                            mapeo.put("diainscripcion", DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "dd"));
                        } else {
                            mapeo.put("añoinscripcion", "");
                            mapeo.put("mesinscripcion", "");
                            mapeo.put("diainscripcion", "");
                        }

                        if (sircRCNNip.getNip() != null) {
                            mapeo.put("numerodoc", sircRCNNip.getNip());
                        } else {
                            mapeo.put("numerodoc", "");
                        }
                        if (sircRCNNip.getApellido1() != null) {
                            mapeo.put("nombreinscrito", sircRCNNip.getApellido1());
                        } else {
                            mapeo.put("nombreinscrito", "");
                        }
                        if (sircRCNNip.getApellido2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getApellido2());
                        }
                        if (sircRCNNip.getNombre1() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getNombre1());
                        }
                        if (sircRCNNip.getNombre2() != null) {
                            mapeo.put("nombreinscrito", mapeo.get("nombreinscrito") + " " + sircRCNNip.getNombre2());
                        }
                        if (sircRCNNip.getFechaNacimiento() != null) {
                            mapeo.put("añonacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "yyyy"));
                            mapeo.put("mesnacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "MMM"));
                            mapeo.put("dianacimiento", DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "dd"));
                        } else {
                            mapeo.put("añonacimiento", "");
                            mapeo.put("mesnacimiento", "");
                            mapeo.put("dianacimiento", "");
                        }
                        if (sircRCNNip.getSexo() != null) {
                            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                            Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sircRCNNip.getSexo());
                            if (datosSexo != null) {
                                mapeo.put("sexo", datosSexo.getDescripcion());
                            } else {
                                mapeo.put("sexo", "");
                            }
                        } else {
                            mapeo.put("sexo", "");
                        }
                        if (sircRCNNip.getGrupoSang() != null) {
                            GrupoSang grupoSang;
                            JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
                            grupoSang = daoGrupoSang.find("GrupoSang.findByEquivalencia", new String[]{"equivalenciaSirc"}, sircRCNNip.getGrupoSang());
                            if (grupoSang != null) {
                                mapeo.put("tiposanguineo", grupoSang.getGrupoSangPK().getGrupoSang() + " " + grupoSang.getGrupoSangPK().getFactorRh());
                            } else {
                                mapeo.put("tiposanguineo", "");
                            }
                        } else {
                            mapeo.put("tiposanguineo", "");
                        }
                        mapeo.put("lugarnacimiento", "");
                        pais = null;
                        if (sircRCNNip.getPaisNacimiento() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.getPaisNacimiento());
                            if (pais != null) {
                                mapeo.put("lugarnacimiento", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNip.getDeptoNacimiento() != null && pais != null) {
                            if (pais.getTieneDpto() == true && sircRCNNip.getDeptoNacimiento() > 0) {
                                JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
                                depto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, sircRCNNip.getDeptoNacimiento());
                                if (depto != null) {
                                    mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + depto.getDescripcion());
                                }
                            }
                        }
                        if (sircRCNNip.getPaisNacimiento() != null && sircRCNNip.getDeptoNacimiento() != null && sircRCNNip.getMpioNacimiento() != null) {
                            daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                            if (sircRCNNip.getMpioNacimiento().toString().length() <= 3) {
                                mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                                        new String[]{"pais", "depto", "mpio"},
                                        sircRCNNip.getPaisNacimiento(),
                                        sircRCNNip.getDeptoNacimiento(),
                                        sircRCNNip.getMpioNacimiento());
                            } else {
                                mpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, sircRCNNip.getMpioNacimiento());
                            }
                            if (mpio != null) {
                                mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + mpio.getDescripcion());
                            }
                            if (sircRCNNip.getCorregNacimiento() != null) {
                                if (sircRCNNip.getCorregNacimiento() > 0) {
                                    JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                                    correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircRCNNip.getDeptoNacimiento(), sircRCNNip.getMpioNacimiento(), sircRCNNip.getCorregNacimiento());
                                    if (correg != null) {
                                        mapeo.put("lugarnacimiento", mapeo.get("lugarnacimiento") + " - " + correg.getDescripcion());
                                    }
                                }
                            }
                        }
                        if (sircRCNNip.getSerial() != null) {
                            mapeo.put("serial", sircRCNNip.getSerial());
                        } else {
                            mapeo.put("serial", "");
                        }
                        if (sircRCNNip.getPrimerApellidoMadre() != null) {
                            mapeo.put("nombremadre", sircRCNNip.getPrimerApellidoMadre());
                        } else {
                            mapeo.put("nombremadre", "");
                        }
                        if (sircRCNNip.getSegundoApellidoMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNip.getSegundoApellidoMadre());
                        }
                        if (sircRCNNip.getPrimerNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNip.getPrimerNombreMadre());
                        }
                        if (sircRCNNip.getSegundoNombreMadre() != null) {
                            mapeo.put("nombremadre", mapeo.get("nombremadre") + " " + sircRCNNip.getSegundoNombreMadre());
                        }
                        mapeo.put("claseynumerodocmadre", "");
                        if (sircRCNNip.getClaseDocMadre() != null) {
                            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircRCNNip.getClaseDocMadre());
                            if (claseDoc != null) {
                                if (!sircRCNNip.getClaseDocMadre().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                    mapeo.put("claseynumerodocmadre", sircRCNNip.getClaseDocMadre());
                                }
                            }
                        }
                        if (sircRCNNip.getNumDocMadre() != null) {
                            mapeo.put("claseynumerodocmadre", mapeo.get("claseynumerodocmadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocmadre"), sircRCNNip.getNumDocMadre()));
                        }
                        mapeo.put("nacionalidadmadre", "");
                        if (sircRCNNip.getPrimeraNacionalidadMadre() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.getPrimeraNacionalidadMadre());
                            if (pais != null) {
                                mapeo.put("nacionalidadmadre", pais.getDescripcion());
                            }
                        }
                        if (sircRCNNip.getPrimerApellidoPadre() != null) {
                            mapeo.put("nombrepadre", sircRCNNip.getPrimerApellidoPadre());
                        } else {
                            mapeo.put("nombrepadre", "");
                        }
                        if (sircRCNNip.getSegundoApellidoPadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNip.getSegundoApellidoPadre());
                        }
                        if (sircRCNNip.getPrimerNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNip.getPrimerNombrePadre());
                        }
                        if (sircRCNNip.getSegundoNombrePadre() != null) {
                            mapeo.put("nombrepadre", mapeo.get("nombrepadre") + " " + sircRCNNip.getSegundoNombrePadre());
                        }
                        mapeo.put("claseynumerodocpadre", "");
                        if (sircRCNNip.getClaseDocPadre() != null) {
                            JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            ClaseDoc claseDoc = daoClaseDoc.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, sircRCNNip.getClaseDocPadre());
                            if (claseDoc != null) {
                                if (!sircRCNNip.getClaseDocPadre().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                                    mapeo.put("claseynumerodocpadre", sircRCNNip.getClaseDocPadre());
                                }
                            }
                        }
                        if (sircRCNNip.getNumDocPadre() != null) {
                            mapeo.put("claseynumerodocpadre", mapeo.get("claseynumerodocpadre") + " " + valNumDoc.restaurarNumDoc(mapeo.get("claseynumerodocpadre"), sircRCNNip.getNumDocPadre()));
                        }
                        mapeo.put("nacionalidadpadre", "");
                        if (sircRCNNip.getPrimeraNacionalidadPadre() != null) {
                            JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                            daoPais = new JpaGenericController<Pais>(Pais.class);
                            pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.getPrimeraNacionalidadPadre());
                            if (pais != null) {
                                mapeo.put("nacionalidadpadre", pais.getDescripcion());
                            }
                        }
                        mapeo.put("nota1", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 0) : "");
                        mapeo.put("nota2", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 1) : "");
                        mapeo.put("nota3", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 2) : "");
                        mapeo.put("nota4", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 3) : "");
                        mapeo.put("nota5", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 4) : "");
                        mapeo.put("nota6", sircRCNNip.getNotas() != null ? consultaNota(sircRCNNip.getNotas(), 5) : "");
                    }
                }
            }

            // Cargar el cuerpo del doucmento          
            MainDocumentPart documentPart = plantillaWord.getMainDocumentPart();

            org.docx4j.wml.Document wmlDocumentEl = (org.docx4j.wml.Document) documentPart
                    .getJaxbElement();

            //Convertir a XML
            String xml = XmlUtils.marshaltoString(wmlDocumentEl, true);

            //Reemplazar los campos
            Object obj = XmlUtils.unmarshallFromTemplate(xml, mapeo);

            //actulizar el JaxbElement
            documentPart.setJaxbElement((Document) obj);

            // guardar el archivo             
            SaveToZipFile saver = new SaveToZipFile(plantillaWord);
            if (this.certificadoActual.getSerial() != null) {
                this.archivoTemporal = this.rutaDescarga + "/" + this.certificadoActual.getTipoRegistro() + this.certificadoActual.getSerial() + ".docx";
            } else {
                this.archivoTemporal = this.rutaDescarga + "/" + this.certificadoActual.getTipoRegistro() + this.certificadoActual.getNumeroDocumento() + ".docx";
            }
            saver.save(this.archivoTemporal);

            this.descargarArchivo = true;
        } catch (Exception e) {
            System.out.println(e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.generarplantilla", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Descargar archivo de certificado
     */
    public void descargarArchivo() {
        try {
            String contentType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(rutaDescarga);
            if (this.certificadoActual.getSerial() != null) {
                file = new DefaultStreamedContent(new FileInputStream(this.archivoTemporal), contentType, this.certificadoActual.getTipoRegistro() + this.certificadoActual.getSerial() + ".docx");
            } else {
                file = new DefaultStreamedContent(new FileInputStream(this.archivoTemporal), contentType, this.certificadoActual.getTipoRegistro() + this.certificadoActual.getNumeroDocumento() + ".docx");
            }
        } catch (Exception e) {
            System.out.println(e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.generarplantilla", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * <p>
     * Borra el archivo temporal el cual fue creado para realizar la
     * descarga.</p>
     */
    public void borrarArchivoTempDescarga() {

        File fileArchivoDescargado = new File(this.archivoTemporal);
        fileArchivoDescargado.delete();
        this.descargarArchivo = false;
        this.validarResultado = true;
    }

    /**
     * Guardar cambios según el resultado de la impresión
     */
    public void actualizarCertificado(Boolean resultado) {
        System.out.println("aqui2 " + proceso);
        try {
            this.validarResultado = false;
            JpaGenericController jpaCertificacion
                    = new JpaGenericController(Certificacion.class);

            //Rutina de actualizacion de datos
            if (resultado == true) {
                this.certificadoActual.setCopiaImpresa(this.certificadoActual.getCopiaImpresa() + 1);
                this.certificadoActual.setUsuarioImprime((String) super.getFromSession("login"));
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "gencer.label.siguienteok", FacesMessage.SEVERITY_INFO);
            } else {
                if (this.certificadoActual.getCopiaImpresa() == 0) {
                    this.certificadoActual.setFechaExpedicion(null);
                }
                this.certificadoActual.setFormatoDanado(this.certificadoActual.getFormatoDanado() + 1);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "gencer.label.siguienteko", FacesMessage.SEVERITY_ERROR);
            }
            jpaCertificacion.edit(this.certificadoActual, this.certificadoActual.getId());
            if (this.certificadoActual.getCopiaImpresa() < this.certificadoActual.getNumeroCopias()) {
                this.proceso = "VL-7";
            } else {
                jpaCertificacion.edit(this.certificadoActual, this.certificadoActual.getId());
                this.proceso = "VL-8";
            }

        } catch (Exception e) {
            System.out.println(e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.generarplantilla", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Consulta las notas actuales con la fecha, tipo y descripción de la nota
     *
     * @param notas Cadena con estructura de nota de la tabla
     * @param pos Lugar de la nota desde la mas reciente
     * @return Cadena con la nota seleccionada
     * @author Leonardo Herrera Rojas 06/25/2013
     */
    public String consultaNota(String notas, Integer pos) {
        Notas nota;
        String[] simpleNota;
        String notaDevuelta;

        if (notas.equals("")) {
            return "";
        }

        String[] vectorAuxiliar = notas.split("\\|");

        int longitud = vectorAuxiliar.length;
        String[] grupoNotas = new String[longitud];

        for (int i = 0; i < longitud; i++) {
            grupoNotas[(longitud - 1) - i] = vectorAuxiliar[i];
        }

        if (pos > longitud - 1) {
            return "";
        }

        simpleNota = grupoNotas[pos].split("=");

        if (simpleNota.length < 2) {
            return "";
        }

        //Verificar si la nota debe ser excluida 
        if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + simpleNota[1] + ",")) {
            return "";
        }

        JpaGenericController<Notas> daoNotas
                = new JpaGenericController<Notas>(Notas.class, JpaGenericController.SRCW);

        nota = daoNotas.find("Notas.findByCodNota",
                new String[]{"codNota"},
                Integer.parseInt(simpleNota[1]));

        notaDevuelta = DateOperations.getFechaFormateada(DateOperations.getFecha(simpleNota[0], "yyyyMMdd"), "dd/MM/yyyy") + " ";
        notaDevuelta += nota.getDescripcionNota() + " ";
        if (simpleNota.length > 2) {
            notaDevuelta += simpleNota[2];
        }
        return notaDevuelta;
    }

    /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcd buscarSerialRCD(String serial, Date fecha) {
        Rcd rcd = null;
        JpaGenericController<Rcd> rcdDao = new JpaGenericController<Rcd>(Rcd.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estadoProceso"};
        rcd = rcdDao.find("Rcd.findBySerialFechaEstado", params, serial, fecha, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla SircRCD
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCD buscarSerialSircRCD(String serial, Date fecha) {
        SircRCD rcd = null;
        SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficinaUsuario, this.usuario);
        String[] params = {"serial", "fechaInscripcion", "estado"};
        rcd = rcdDao.find("SircRCD.findBySerialFechaInEstado", params, getSerialSIRC(serial), fecha,
                Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcm buscarSerialRCM(String serial, Date fecha) {
        Rcm rcm = null;
        JpaGenericController<Rcm> rcmDao = new JpaGenericController<Rcm>(Rcm.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estadoProceso"};
        rcm = rcmDao.find("Rcm.findBySerialFechaEstado", params, serial, fecha, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
        return rcm;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice</li>
     * </ul>
     * <p>José Polo - 2017-09-14.</p>
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripción
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCM buscarSerialSircRCM(String serial, Date fecha) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircRCM rcm = null;
            SircGenericController<SircRCM> rcmDao = new SircGenericController<SircRCM>(SircRCM.class, this.oficinaUsuario, this.usuario);
            String[] params = {"serial", "fechaInscripcion", "estado"};
            rcm = rcmDao.find("SircRCM.findBySerialFechaInEstado", params, getSerialSIRC(serial), fecha,
                    Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
            return rcm;

        } else {
            List<SircRCM> sircRCMList = null;
            SircRCM sircRCM = null;
            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fecha,
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));

                if (sircRCMList != null && !sircRCMList.isEmpty()) {
                    if (sircRCMList.size() > 1) {
                        Object[] messageArguments = {"RegistrarSolicitud.buscarSerialSircRCM", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCM = sircRCMList.get(0);
                }

            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

            return sircRCM;
        }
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
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class, JpaGenericController.SRCW);
        String[] params = {"numeroDocIdentidadInscrito", "estadoProceso"};
        if (valNumDoc.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), numDoc)) {
            rcn = rcnDao.find("Rcn.findByNumeroDocIdentidadInscritoEstado", params, numDoc, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
        } else {
            rcn = null;
        }
        return rcn;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentidad) {
        SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficinaUsuario, this.usuario);
        SircRCNNip sircRCN;
        if (valNumDoc.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), numDocIdentidad)) {
            sircRCN = sircRCNDao.find("SircRCNNip.findByNipInEstado",
                    new String[]{"nip", "estado"}, numDocIdentidad,
                    Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
        } else {
            sircRCN = null;
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-20.</p>
     *
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String numDocIdentidad) {

        SircRCNNuip sircRCN = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficinaUsuario, this.usuario);

            if (numDocIdentidad.matches("\\d+")) {
                if (valNumDoc.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), numDocIdentidad)) {
                    sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumericoInEstado",
                            new String[]{"nUIPNumerico", "estado"}, numDocIdentidad,
                            Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
                } else {
                    sircRCN = null;
                }
            } else {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumericoInEstado",
                        new String[]{"nUIPAlfanumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
            }
        } else {
            List<SircRCNNuip> sircRCNNuipList;
            try {
                sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentidad,
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"RegistrarSolicitud.buscarDocumentoSircRCNNuip", numDocIdentidad};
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
     * Valida si existe la persona en la tabla ANI del documento de identidad.
     *
     * @param numDocIdentidad Número del documento de identidad.
     * @return El objeto Ani con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Ani buscarDocumentoAni(String numDocIdentidad) {
        Ani ani = null;

        try {
            Long.parseLong(numDocIdentidad);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> aniDao = new JpaGenericController<Ani>(Ani.class, JpaGenericController.SRCW);

        ani = aniDao.find(Long.parseLong(numDocIdentidad));

        return ani;
    }

    /**
     * Valida si existe la persona en la tabla SircTI del documento de
     * identidad.
     *
     * @param numDocIdentitad Número del documento de identidad.
     * @return El objeto SircTI con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentitad) {
        SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficinaUsuario, this.usuario);

        SircTI sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad", new String[]{"numDocIdentidad"}, numDocIdentitad);

        return sircTI;
    }

    /**
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getTipoRegistro() {
        return tipoRegistro;
    }

    /**
     * Getter de variable de clase
     */
    public String getSerial() {
        return serial;
    }

    /**
     * Getter de variable de clase
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Getter de variable de clase
     */
    public List<ConsultaRegistros> getListaRegistros() {
        return listaRegistros;
    }

    /**
     * Getter de variable de clase
     */
    public ConsultaRegistros getRegistroSeleccionado() {
        return registroSeleccionado;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getConsultarSerial() {
        return consultarSerial;
    }

    /**
     * Getter de variable de clase
     */
    public Oficina getOficinaUsuario() {
        return oficinaUsuario;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getTipoSolicitante() {
        return tipoSolicitante;
    }

    /**
     * Getter de variable de clase
     */
    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getTipoDocSolicitante() {
        return tipoDocSolicitante;
    }

    /**
     * Getter de variable de clase
     */
    public String getNumDocSolicitante() {
        return numDocSolicitante;
    }

    /**
     * Getter de variable de clase
     */
    public String getNombreSolicitante() {
        return nombreSolicitante;
    }

    /**
     * Getter de variable de clase
     */
    public String getCosto() {
        return costo;
    }

    /**
     * Getter de variable de clase
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getCopias() {
        return copias;
    }

    /**
     * Retorna el número que identifica la copia a la cual se esta solicitando
     * el ingreso de la información de pago.
     */
    public Integer getCopiaProcesada() {
        return copiaProcesada;
    }

    /**
     * Getter de variable de clase
     */
    public String getTipoRCN() {
        return tipoRCN;
    }

    /**
     * Setter de variable de clase
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Setter de variable de clase
     *
     * @param tipoRegistro variable de clase
     */
    public void setTipoRegistro(Integer tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    /**
     * Setter de variable de clase
     *
     * @param serial variable de clase
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     * Setter de variable de clase
     *
     * @param fechaInscripcion variable de clase
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * Setter de variable de clase
     *
     * @param listaRegistros variable de clase
     */
    public void setListaRegistros(List<ConsultaRegistros> listaRegistros) {
        this.listaRegistros = listaRegistros;
    }

    /**
     * Setter de variable de clase
     *
     * @param registroSeleccionado variable de clase
     */
    public void setRegistroSeleccionado(ConsultaRegistros registroSeleccionado) {
        this.registroSeleccionado = registroSeleccionado;
    }

    /**
     * Setter de variable de clase
     *
     * @param consultarSerial variable de clase
     */
    public void setConsultarSerial(Boolean consultarSerial) {
        this.consultarSerial = consultarSerial;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinaUsuario variable de clase
     */
    public void setOficinaUsuario(Oficina oficinaUsuario) {
        this.oficinaUsuario = oficinaUsuario;
    }

    /**
     * Setter de variable de clase
     *
     * @param tipoSolicitante variable de clase
     */
    public void setTipoSolicitante(Integer tipoSolicitante) {
        this.tipoSolicitante = tipoSolicitante;
    }

    /**
     * Setter de variable de clase
     *
     * @param fechaSolicitud variable de clase
     */
    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Setter de variable de clase
     *
     * @param tipoDocSolicitante variable de clase
     */
    public void setTipoDocSolicitante(Integer tipoDocSolicitante) {
        this.tipoDocSolicitante = tipoDocSolicitante;
    }

    /**
     * Setter de variable de clase
     *
     * @param numDocSolicitante variable de clase
     */
    public void setNumDocSolicitante(String numDocSolicitante) {
        this.numDocSolicitante = numDocSolicitante;
    }

    /**
     * Setter de variable de clase
     *
     * @param nombreSolicitante variable de clase
     */
    public void setNombreSolicitante(String nombreSolicitante) {
        this.nombreSolicitante = nombreSolicitante;
    }

    /**
     * Setter de variable de clase
     *
     * @param costo variable de clase
     */
    public void setCosto(String costo) {
        this.costo = costo;
    }

    /**
     * Setter de variable de clase
     *
     * @param motivo variable de clase
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Setter de variable de clase
     *
     * @param copias variable de clase
     */
    public void setCopias(Integer copias) {
        this.copias = copias;
    }

    /**
     * Setter de variable de clase
     *
     * @param tipoRCN variable de clase
     */
    public void setTipoRCN(String tipoRCN) {
        this.tipoRCN = tipoRCN;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getValidarResultado() {
        return validarResultado;
    }

    public void setValidarResultado(Boolean validarResultado) {
        this.validarResultado = validarResultado;
    }

    public Boolean getDescargarArchivo() {
        return descargarArchivo;
    }

    public void setDescargarArchivo(Boolean descargarArchivo) {
        this.descargarArchivo = descargarArchivo;
    }

    public Certificacion getCertificadoActual() {
        return certificadoActual;
    }

    public void setCertificadoActual(Certificacion certificadoActual) {
        this.certificadoActual = certificadoActual;
    }

    public StreamedContent getFile() {
        return file;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }

    public List<Banco> getBancos() {
        return bancos;
    }

    public String getTipoPago1() {
        return tipoPago1;
    }

    public void setTipoPago1(String tipoPago1) {
        this.tipoPago1 = tipoPago1;
    }

    public String getTipoPago2() {
        return tipoPago2;
    }

    public void setTipoPago2(String tipoPago2) {
        this.tipoPago2 = tipoPago2;
    }

    public String getTipoPago3() {
        return tipoPago3;
    }

    public void setTipoPago3(String tipoPago3) {
        this.tipoPago3 = tipoPago3;
    }

    public Banco getBanco1() {
        return banco1;
    }

    public void setBanco1(Banco banco1) {
        this.banco1 = banco1;
    }

    public Banco getBanco2() {
        return banco2;
    }

    public void setBanco2(Banco banco2) {
        this.banco2 = banco2;
    }

    public Banco getBanco3() {
        return banco3;
    }

    public void setBanco3(Banco banco3) {
        this.banco3 = banco3;
    }

    public BigInteger getPin1() {
        return pin1;
    }

    public void setPin1(BigInteger pin1) {
        this.pin1 = pin1;
    }

    public BigInteger getPin2() {
        return pin2;
    }

    public void setPin2(BigInteger pin2) {
        this.pin2 = pin2;
    }

    public BigInteger getPin3() {
        return pin3;
    }

    public void setPin3(BigInteger pin3) {
        this.pin3 = pin3;
    }

    public String getSucursal1() {
        return sucursal1;
    }

    public void setSucursal1(String sucursal1) {
        this.sucursal1 = sucursal1;
    }

    public String getSucursal2() {
        return sucursal2;
    }

    public void setSucursal2(String sucursal2) {
        this.sucursal2 = sucursal2;
    }

    public String getSucursal3() {
        return sucursal3;
    }

    public void setSucursal3(String sucursal3) {
        this.sucursal3 = sucursal3;
    }

    public Boolean getSoloUnPago() {
        return soloUnPago;
    }

    public Boolean getHabilitarBanco1() {
        return habilitarBanco1;
    }

    public Boolean getHabilitarBanco2() {
        return habilitarBanco2;
    }

    public Boolean getHabilitarBanco3() {
        return habilitarBanco3;
    }

    public Date getFechaPago1() {
        return fechaPago1;
    }

    public void setFechaPago1(Date fechaPago1) {
        this.fechaPago1 = fechaPago1;
    }

    public Date getFechaPago2() {
        return fechaPago2;
    }

    public void setFechaPago2(Date fechaPago2) {
        this.fechaPago2 = fechaPago2;
    }

    public Date getFechaPago3() {
        return fechaPago3;
    }

    public void setFechaPago3(Date fechaPago3) {
        this.fechaPago3 = fechaPago3;
    }

    public BigDecimal getValorPago1() {
        return valorPago1;
    }

    public void setValorPago1(BigDecimal valorPago1) {
        this.valorPago1 = valorPago1;
        setTotalPago();
    }

    public BigDecimal getValorPago2() {
        return valorPago2;
    }

    public void setValorPago2(BigDecimal valorPago2) {
        this.valorPago2 = valorPago2;
        setTotalPago();
    }

    public BigDecimal getValorPago3() {
        return valorPago3;
    }

    public void setValorPago3(BigDecimal valorPago3) {
        this.valorPago3 = valorPago3;
        setTotalPago();
    }

    public BigInteger getAdhesivo() {
        return adhesivo;
    }

    public void setAdhesivo(BigInteger adhesivo) {
        this.adhesivo = adhesivo;
    }

    public BigDecimal getTotalPago() {
        return totalPago;
    }

    private void setTotalPago() {
        this.totalPago = this.valorPago1 != null ? this.valorPago1 : new BigDecimal("0");
        this.totalPago = this.totalPago.add(this.valorPago2 != null ? this.valorPago2 : new BigDecimal("0"));
        this.totalPago = this.totalPago.add(this.valorPago3 != null ? this.valorPago3 : new BigDecimal("0"));
    }

    public Integer getMinDigAdhesivo() {
        return minDigAdhesivo;
    }

    public Integer getMaxDigAdhesivo() {
        return maxDigAdhesivo;
    }

    public Boolean getHabilitarAdhesivo() {
        return habilitarAdhesivo;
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

    public String convertirANumero(String valor) {
        String str = valor;

        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }

        return str;
    }
}
