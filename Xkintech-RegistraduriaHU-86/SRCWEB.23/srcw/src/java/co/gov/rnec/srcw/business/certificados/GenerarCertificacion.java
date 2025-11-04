/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.certificados;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Certificacion;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.ani.Particula;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ViewScoped;
import javax.persistence.EntityManager;

import java.util.HashMap;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.xml.bind.JAXBContext;
import org.docx4j.XmlUtils;
import org.docx4j.openpackaging.io.SaveToZipFile;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.wml.Document;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;

/**
 * <p>
 * Clase control usada para generar certificados .</p>
 *
 * <p>
 * Fecha Creación: 07/11/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 * @deprecated 
 */
@ManagedBean
@ViewScoped
public class GenerarCertificacion extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(GenerarCertificacion.class.getName());
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");

    //Variable para definir el estado del proceso
    private String proceso;
    //tipo de filtro para el proceso
    private Integer tipoFiltro = 0;
    //certificados disponibles para imprimir
    private List<Certificacion> certificadosDisponibles;
    //certificados seleccionados para imprimir
    private List<Certificacion> certificadosSeleccionados;
    //certificado que se está actualizando
    private Certificacion certificadoActual;
    //Ruta de carga de los archivos
    private String rutaCarga;
    //Ruta de descarga de los archivos
    private String rutaDescarga;
    //nombre del archivo temporal para descargar
    private String archivoTemporal;
    private StreamedContent file;
    //nombre de las plantillas de los certificados
    private String plantillaRCD;
    private String plantillaRCM;
    private String plantillaRCNEncabezado;
    private String plantillaRCNparetesco;
    //valida resultado de la impresion
    private Boolean validarResultado;
    private Boolean descargarArchivo;
    //cominación de correspondencia
    public static JAXBContext context = org.docx4j.jaxb.Context.jc;

    /**
     * Oficina que ejecuto la asignación automática.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que ejecuto la asignación automática.
     */
    private String usuario;

    private NumDocValidations valNumDoc;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        this.proceso = "VL-1";
        this.oficina = (Oficina) super.getFromSession("oficina");
        this.usuario = (String) super.getFromSession("login");
    }

    /**
     * Generar la lista de los certificados pendientes
     */
    public void listarPendientes() {

        if (this.tipoFiltro == 0) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.faltafiltro", FacesMessage.SEVERITY_ERROR);
            return;
        }

        String loginUsuario = (String) super.getFromSession("login");
        Oficina oficina = (Oficina) super.getFromSession("oficina");

        //Cosultar los certificados pendientes 
        String consulta = "SELECT t FROM Certificacion t WHERE t.copiaImpresa < t.numeroCopias ";
        if (this.tipoFiltro == 1) {
            consulta += "AND  t.oficinaExpide = '" + oficina.getCodOficina() + "'";
        } else {
            consulta += "AND  t.usuarioRegistra = '" + loginUsuario + "'";
        }

        JpaGenericController<Certificacion> jpaCertificacion
                = new JpaGenericController<Certificacion>(Certificacion.class);

        EntityManager em = jpaCertificacion.getEntityManager();

        this.certificadosDisponibles = (List<Certificacion>) em.createQuery(consulta)
                .getResultList();

        //completar la clase con el nombre del solicitante
        for (int i = 0; i < this.certificadosDisponibles.size(); i++) {
            if (this.certificadosDisponibles.get(i).getTipoSolicitante() == "1".charAt(0)) {
                this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreEmpresa());
            } else {
                if (this.certificadosDisponibles.get(i).getClaseDocSolicitante().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    Ani docAni = new Ani();
                    docAni = buscarDocumentoAni(valNumDoc.restaurarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), this.certificadosDisponibles.get(i).getNumDocSolicitante()));
                    if (docAni == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.error.noexistedocani", FacesMessage.SEVERITY_ERROR, this.certificadosDisponibles.get(i).getNumDocSolicitante());
                        return;
                    }
                    this.certificadosDisponibles.get(i).setNombreSolicitante("");
                    if (docAni.getANIApellido1() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docAni.getANIApellido1());
                    }
                    if (docAni.getPARId() != null) {
                        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
                        Particula p = daoPart.find("Particula.findByPARId",
                                new String[]{"pARId"},
                                docAni.getPARId());
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + p.getPARDescr());
                    }
                    if (docAni.getANIApellido2() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docAni.getANIApellido2());
                    }
                    if (docAni.getANINombre1() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docAni.getANINombre1());
                    }
                    if (docAni.getANINombre2() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docAni.getANINombre2());
                    }

                } else {
                    SircTI docSircTI = new SircTI();
                    docSircTI = buscarDocumentoSircTI(this.certificadosDisponibles.get(i).getNumDocSolicitante());
                    if (docSircTI == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "gencer.error.noexistedocti", FacesMessage.SEVERITY_ERROR, this.certificadosDisponibles.get(i).getNumDocSolicitante());
                        return;
                    }
                    this.certificadosDisponibles.get(i).setNombreSolicitante("");
                    if (docSircTI.getApellido1() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docSircTI.getApellido1());
                    }
                    if (docSircTI.getApellido2() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docSircTI.getApellido2());
                    }
                    if (docSircTI.getNombre1() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docSircTI.getNombre1());
                    }
                    if (docSircTI.getNombre2() != null) {
                        this.certificadosDisponibles.get(i).setNombreSolicitante(this.certificadosDisponibles.get(i).getNombreSolicitante() + " " + docSircTI.getNombre2());
                    }
                }
            }
        }

        if (this.certificadosDisponibles.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.sinpendientes", FacesMessage.SEVERITY_ERROR);
            return;
        }
        this.proceso = "VL-2";

    }

    /**
     * validar si seleccionó registros
     */
    public void validarSelecion() {

        if (this.certificadosSeleccionados.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.sinseleccion", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //cerificar que existan las plantillas para la oficina
        //ruta donde se almacenan las plantillas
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
        for (int i = 0; i < this.certificadosSeleccionados.size(); i++) {
            this.rutaCarga = rutaPlantilla + "/" + this.certificadosSeleccionados.get(i).getOficinaExpide().getCodOficina();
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
                        "gencer.error.sinplantilla", FacesMessage.SEVERITY_ERROR, this.certificadosSeleccionados.get(i).getOficinaExpide().getDescripcion());
                return;
            }
        }
        presentarCertificado();
    }

    /**
     * Presentar certificado para impresion
     */
    public void presentarCertificado() {

        this.certificadoActual = this.certificadosSeleccionados.get(0);

        this.proceso = "VL-3";
    }

    public interface ContentAccessor {

        public List<Object> getContent();
    }

    /**
     * Imprimir certificado para impresión
     */
    public void imprimirCertificado() {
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
        }finally{
            try{
                if(file != null){
                    
                }
            }catch (Exception e){
                
            }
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
        try {
            this.validarResultado = false;
            JpaGenericController jpaCertificacion
                    = new JpaGenericController(Certificacion.class);

            if (resultado == true) {
                this.certificadoActual.setCopiaImpresa(this.certificadoActual.getCopiaImpresa() + 1);
                this.certificadoActual.setUsuarioImprime((String) super.getFromSession("login"));
                if (this.certificadoActual.getCopiaImpresa() == this.certificadoActual.getNumeroCopias()) {
                    this.certificadosSeleccionados.remove(0);
                }
            }

            //Rutina de actualizacion de datos
            if (this.certificadosSeleccionados.isEmpty() == false) {

                if (resultado == true) {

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
                presentarCertificado();
            } else {
                jpaCertificacion.edit(this.certificadoActual, this.certificadoActual.getId());
                this.proceso = "VL-4";
            }

        } catch (Exception e) {
            System.out.println(e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "gencer.error.generarplantilla", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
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
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice de RCD</li>
     * </ul>
     * 2018-04-13<br>
     * José Polo.
     * </p>
     * 
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCD buscarSerialSircRCD(String serial, Date fecha) {
        SircRCD sircRcd = null;
        
        if(IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)){
            SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion", "estado"};
            sircRcd = rcdDao.find("SircRCD.findBySerialFechaInEstado", params, getSerialSIRC(serial), fecha,
                    Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fecha, 
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));
                
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"GenerarCertificacion.buscarSerialSircRCD", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRcd = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                Logger.getLogger(GenerarCertificacion.class.getName()).log(Level.SEVERE, null, ex);
            } 
        }
        return sircRcd;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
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
     * <li>Se edita el metodo para que utilice el webservice de RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-14.</p>
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto SircRCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCM buscarSerialSircRCM(String serial, Date fecha) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircRCM rcm;
            SircGenericController<SircRCM> rcmDao = new SircGenericController<>(SircRCM.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion", "estado"};
            rcm = rcmDao.find("SircRCM.findBySerialFechaInEstado", params, getSerialSIRC(serial), fecha,
                    Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
            return rcm;

        } else {
            List<SircRCM> sircRCMList;
            SircRCM sircRCM = null;
            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fecha,
                        Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO));

                if (sircRCMList != null && !sircRCMList.isEmpty()) {
                    if (sircRCMList.size() > 1) {
                        Object[] messageArguments = {"GenerarCertificacion.buscarSerialSircRCM", serial + " " + fecha};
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
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class);
        String[] params = {"numeroDocIdentidadInscrito", "estadoProceso"};
        rcn = rcnDao.find("Rcn.findByNumeroDocIdentidadInscritoEstado", params, numDoc, new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
        return rcn;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice de RCNNip</li>
     * </ul>
     * 2018-04-13<br>
     * José Polo.
     * </p>
     * 
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentidad) {
        
        SircRCNNip sircRCN = null;
        
        if(IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)){
        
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
                        Object[] messageArguments = {"GenerarCertificacion.buscarDocumentoSircRCNNip", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                Logger.getLogger(GenerarCertificacion.class.getName()).log(Level.SEVERE, null, ex);
            } 
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice de RCN</li>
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

            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<>(SircRCNNuip.class, this.oficina, this.usuario);

            if (numDocIdentidad != null && numDocIdentidad.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumericoInEstado",
                        new String[]{"nUIPNumerico", "estado"}, numDocIdentidad,
                        Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));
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
                        Object[] messageArguments = {"GenerarCertificacion.buscarDocumentoSircRCNNuip", numDocIdentidad};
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
     * @param numDocIdentitad Número del documento de identidad.
     * @return El objeto Ani con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Ani buscarDocumentoAni(String numDocIdentitad) {
        Ani ani = null;

        try {
            Long.parseLong(numDocIdentitad);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> aniDao = new JpaGenericController<Ani>(Ani.class, JpaGenericController.SRCW);

        ani = aniDao.find(Long.parseLong(numDocIdentitad));

        return ani;
    }

    /**
     * Valida si existe la persona en la tabla SircTI del documento de
     * identidad.
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice de sircTI</li>
     * </ul>
     * 2018-04-13<br>
     * José Polo.
     * </p>
     * 
     * @param numDocIdentidad
     * @return El objeto SircTI con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentidad) {
        
        SircTI sircTI = null;
        
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);

            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentidad);
        } else {
            List<SircTI> sircTIList;
            try {
                sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);
                
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"GenerarCertificacion.buscarDocumentoSircTI", numDocIdentidad};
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
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Getter de variable de clase
     */
    public Integer getTipoFiltro() {
        return tipoFiltro;
    }

    /**
     * Getter de variable de clase
     */
    public List<Certificacion> getCertificadosDisponibles() {
        return certificadosDisponibles;
    }

    /**
     * Getter de variable de clase
     */
    public List<Certificacion> getCertificadosSeleccionados() {
        return certificadosSeleccionados;
    }

    /**
     * Getter de variable de clase
     */
    public Certificacion getCertificadoActual() {
        return certificadoActual;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getValidarResultado() {
        return validarResultado;
    }

    /**
     * Getter de variable de clase
     */
    public String getArchivoTemporal() {
        return archivoTemporal;
    }

    /**
     * Getter de variable de clase
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getDescargarArchivo() {
        return descargarArchivo;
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
     * @param tipoFiltro variable de clase
     */
    public void setTipoFiltro(Integer tipoFiltro) {
        this.tipoFiltro = tipoFiltro;
    }

    /**
     * Setter de variable de clase
     *
     * @param certificadosDisponibles variable de clase
     */
    public void setCertificadosDisponibles(List<Certificacion> certificadosDisponibles) {
        this.certificadosDisponibles = certificadosDisponibles;
    }

    /**
     * Setter de variable de clase
     *
     * @param certificadosSeleccionados variable de clase
     */
    public void setCertificadosSeleccionados(List<Certificacion> certificadosSeleccionados) {
        this.certificadosSeleccionados = certificadosSeleccionados;
    }

    /**
     * Setter de variable de clase
     *
     * @param certificadoActual variable de clase
     */
    public void setCertificadoActual(Certificacion certificadoActual) {
        this.certificadoActual = certificadoActual;
    }

    /**
     * Setter de variable de clase
     *
     * @param validarResultado variable de clase
     */
    public void setValidarResultado(Boolean validarResultado) {
        this.validarResultado = validarResultado;
    }

    /**
     * Setter de variable de clase
     *
     * @param archivoTemporal variable de clase
     */
    public void setArchivoTemporal(String archivoTemporal) {
        this.archivoTemporal = archivoTemporal;
    }

    /**
     * Setter de variable de clase
     *
     * @param descargarArchivo variable de clase
     */
    public void setDescargarArchivo(Boolean descargarArchivo) {
        this.descargarArchivo = descargarArchivo;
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
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     *
     * @return el número procesado
     */
    public String convertirANumero(String valor) {
        String str = valor;

        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }

        return str;
    }
}
