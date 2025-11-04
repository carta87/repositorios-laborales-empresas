/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmacertificadodigital;

import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.business.cucomunes.FirmarPDFBean;
import co.gov.rnec.srcw.business.cucomunes.ImagenesBean;
import co.gov.rnec.srcw.business.cucomunes.ImagenesBeanLibroVarios;
import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.ani.Usuario;
import co.gov.rnec.srcw.model.ani.UsuarioEntidad;
import co.gov.rnec.srcw.serialinterno.SerialRcxDigitalBean;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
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
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.io.IOUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

/**
 *
 * @author Camilo
 */
@ManagedBean
@ViewScoped
@Deprecated
public class FirmaCertificadoDigitalBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    private final String RUTA_FIRMA_HUELLA = PropertyGetter.getConfigProperty("RUTA_FIRMA_HUELLA");
    private final String RUTA_IMAGENES_TEMP_JASPER = PropertyGetter.getConfigProperty("RUTA_IMAGENES_TEMP_JASPER");
    private final String RUTA_PDF_FIRMADO = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
    private final String RUTA_IMAGEN_PDF_FIRMADO = PropertyGetter.getConfigProperty("RUTA_IMAGEN_PDF_FIRMADO");

    private final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
    private final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");

    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * El tipo de instancia del certificado digital de la oficina central
     */
    private final String TIPO_INSTANCIA_FIRMA_DIGITAL = PropertyGetter.getConfigProperty("TIPO_INSTANCIA_FIRMA_DIGITAL");

    //Constantes Jasper RCN
    private final String JASPER_RCN = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCN.jasper");
    private final String JASPER_RCN_PARAM_IDRCN = "idRCN";
    private final String JASPER_RCN_PARAM_NOTASSTRING = "NOTAS_STRING";
    private final String JASPER_RCN_PARAM_FIRMA_FUNCIONARIO_AUTORIZA = "FIRMA_FUNCIONARIO_AUTORIZA";
    private final String JASPER_RCN_PARAM_FIRMA_DECLARANTE = "FIRMA_DECLARANTE";
    private final String JASPER_RCN_PARAM_FIRMA_TESTIGO1 = "FIRMA_TESTIGO1";
    private final String JASPER_RCN_PARAM_FIRMA_TESTIGO2 = "FIRMA_TESTIGO2";
    private final String JASPER_RCN_NOMBREPDF = "FirmaCertDigital_RCN";
    private final String JASPER_RCN_NOMBREJPG = "IMA_FirmaCertDigital_RCN";
    private final String JASPER_RCN_NOMBREIMAGEN_FIRMAFUNCIONARIO = "FirmaFuncionario";
    private final String JASPER_RCN_NOMBREIMAGEN_FIRMADECLARANTE = "FirmaDeclarante";
    private final String JASPER_RCN_NOMBREIMAGEN_FIRMATESTIGO1 = "FirmaTestigo1";
    private final String JASPER_RCN_NOMBREIMAGEN_FIRMATESTIGO2 = "FirmaTestigo2";

    //Constantes Jasper RCD
    private final String JASPER_RCD = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCD.jasper");
    private final String JASPER_RCD_PARAM_IDRCD = "idRCD";
    private final String JASPER_RCD_PARAM_NOTASSTRING = "NOTAS_STRING";
    private final String JASPER_RCD_PARAM_FIRMA_FUNCIONARIO_AUTORIZA = "FIRMA_FUNCIONARIO_AUTORIZA";
    private final String JASPER_RCD_PARAM_FIRMA_DENUNCIANTE = "FIRMA_DENUNCIANTE";
    private final String JASPER_RCD_PARAM_FIRMA_TESTIGO1 = "FIRMA_TESTIGO1";
    private final String JASPER_RCD_PARAM_FIRMA_TESTIGO2 = "FIRMA_TESTIGO2";
    private final String JASPER_RCD_NOMBREPDF = "FirmaCertDigital_RCD";
    private final String JASPER_RCD_NOMBREJPG = "IMA_FirmaCertDigital_RCD";
    private final String JASPER_RCD_NOMBREIMAGEN_FIRMAFUNCIONARIO = "FirmaFuncionario";
    private final String JASPER_RCD_NOMBREIMAGEN_FIRMADENUNCIANTE = "FirmaDenunciante";
    private final String JASPER_RCD_NOMBREIMAGEN_FIRMATESTIGO1 = "FirmaTestigo1";
    private final String JASPER_RCD_NOMBREIMAGEN_FIRMATESTIGO2 = "FirmaTestigo2";

    //Constantes Jasper RCM
    private final String JASPER_RCM = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCM.jasper");
    private final String JASPER_RCM_PARAM_IDRCM = "idRCM";
    private final String JASPER_RCM_PARAM_NOTASSTRING = "NOTAS_STRING";
    private final String JASPER_RCM_PARAM_FIRMA_FUNCIONARIO_AUTORIZA = "FIRMA_FUNCIONARIO_AUTORIZA";
    private final String JASPER_RCM_PARAM_FIRMA_DENUNCIANTE = "FIRMA_DENUNCIANTE";
    private final String JASPER_RCM_NOMBREPDF = "FirmaCertDigital_RCM";
    private final String JASPER_RCM_NOMBREJPG = "IMA_FirmaCertDigital_RCM";
    private final String JASPER_RCM_NOMBREIMAGEN_FIRMAFUNCIONARIO = "FirmaFuncionario";
    private final String JASPER_RCM_NOMBREIMAGEN_FIRMADENUNCIANTE = "FirmaDenunciante";

    private final String LABEL_FALTA_FIRMA = "Falta Firma";
    private final String LABEL_LISTO_PARA_FIRMAR = "Listo para firmar digitalmente";
    private final String AVISO_NO_EXISTEN_REG_LISTOS = "No existen registros listos para firmar digitalmente";
    private final String AVISO_DEBE_SELECCIONAR_UN_REG = "Debe seleccionar por lo menos un registro";
    private final String AVISO_FALTAN_FIRMAS_IMPLICADOS = "El registro seleccionado no tiene todas las firmas de los implicados";

    private final String EXTENSION_PDF = PropertyGetter.getConfigProperty("EXTENSION_PDF");
    private final String EXTENSION_IMAGEN_PDF = PropertyGetter.getConfigProperty("EXTENSION_IMAGEN_PDF");

    /**
     * StringBuilder que almacena los resultados del proceso de firmar los
     * registros
     */
    private StringBuilder sbResultadoFirma;

    /**
     * Bean que maneja la logica de negocio de la generacion del serial interno
     */
    @ManagedProperty(value = "#{serialRcxDigitalBean}")
    protected SerialRcxDigitalBean serialRcxDigitalBean;

    @ManagedProperty(value = "#{jasperBean}")
    private JasperBean jasperBean;

    @ManagedProperty(value = "#{imagenesBean}")
    private ImagenesBean imagenesBean;

    @ManagedProperty(value = "#{firmarPDFBean}")
    private FirmarPDFBean firmarPDFBean;

    @ManagedProperty(value = "#{imagenesBeanLibroVarios}")
    private ImagenesBeanLibroVarios imagenesBeanLibroVarios;

    private JpaGenericController<Rcn> facadeRcn;
    private JpaGenericController<Rcd> facadeRcd;
    private JpaGenericController<Rcm> facadeRcm;

    private ANIGenericController<UsuarioEntidad> facadeUsuarioEntidad;
    private ANIGenericController<Usuario> facadeUsuario;
    private JpaGenericController<Oficina> facadeOficina;
    private JpaGenericController<Firmahuelladigital> facadeFirmaHuellaDigital;
    private JpaGenericController<Firmahuellaimplicados> facadeFirmaHuellaImplicados;
    private JpaGenericController<Capturafirmahuelladigital> facadeCapturaFirmaHuellaDigital;
    private JpaGenericController<Estados> facadeEstados;

    private Oficina oficinaUsuarioLogueado;
    private Usuario usuarioLogueado;
    private Firmahuelladigital firmahuelladigital;
    private Firmahuellaimplicados firmaHuellaImplicados;

    private UploadedFile certificadoFirmaUploadedFile;
    private byte[] certificadoFirmaByte;
    private String itPasswordKeyStore;
    private String itAliasKeyStore;

    private List<RcXDataModel> rcxList;
    private List<RcXDataModel> rcxSeleccionadosList;
    private List<RcXDataModel> rcxConFirmas;
    private List<RcXDataModel> rcxSinFirmas;

    private boolean renderedPanelSeleccionarRegistros;
    private boolean renderedPanelAgregarFirmaDigital;
    private boolean renderedPanelVisualizarPDF;
    private boolean renderedPanelVisualizarAntecedente;
    private boolean renderedPanelResultado;

    private boolean existenRegListosParaFirmar;
    // </editor-fold>

    // <editor-fold desc="Inicializar" defaultstate="collapsed">
    /**
     * Creates a new instance of FirmaCertificadoDigitalBean
     */
    public FirmaCertificadoDigitalBean() {
    }

    @PostConstruct
    public void init() {
        renderedPanelSeleccionarRegistros = true;

        facadeRcn = new JpaGenericController<Rcn>(Rcn.class);
        facadeRcd = new JpaGenericController<Rcd>(Rcd.class);
        facadeRcm = new JpaGenericController<Rcm>(Rcm.class);
        facadeEstados = new JpaGenericController<Estados>(Estados.class);
        facadeUsuario = new ANIGenericController<Usuario>(Usuario.class);
        facadeUsuarioEntidad = new ANIGenericController<UsuarioEntidad>(UsuarioEntidad.class);
        facadeOficina = new JpaGenericController<Oficina>(Oficina.class);
        facadeFirmaHuellaDigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
        facadeFirmaHuellaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        facadeCapturaFirmaHuellaDigital = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);

        oficinaUsuarioLogueado = obtenerOficinaUsuarioLogueado();
        usuarioLogueado = facadeUsuario.find("Usuario.findUsuario", new String[]{"cLogin"}, this.getUserLogin());

        rcxSinFirmas = new ArrayList<RcXDataModel>();
        rcxConFirmas = new ArrayList<RcXDataModel>();
        llenarListaRegistrosRCX();
    }

    public void llenarListaRegistrosRCX() {
        List<Rcn> rcnList = buscarRegistrosRCN();
        List<Rcd> rcdList = buscarRegistrosRCD();
        List<Rcm> rcmList = buscarRegistrosRCM();
        rcxList = new ArrayList<RcXDataModel>();
        rcxSeleccionadosList = new ArrayList<RcXDataModel>();
        for (Rcn rcn : rcnList) {
            RcXDataModel rcx = new RcXDataModel(rcn);
            rcxList.add(rcx);
        }
        for (Rcd rcd : rcdList) {
            RcXDataModel rcx = new RcXDataModel(rcd);
            rcxList.add(rcx);
        }
        for (Rcm rcm : rcmList) {
            RcXDataModel rcx = new RcXDataModel(rcm);
            rcxList.add(rcx);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listeners" defaultstate="collapsed">
    public void listenerBtContinuarRegistrosSeleccionados() {
        rcxSinFirmas = new ArrayList<RcXDataModel>();
        rcxConFirmas = new ArrayList<RcXDataModel>();
        //Si se seleccionaron registros de la tabla
        if (rcxSeleccionadosList != null && !rcxSeleccionadosList.isEmpty()) {
            for (RcXDataModel rcxSeleccionado : rcxSeleccionadosList) {
                //Si el registro seleccionado es un RCN...
                if (rcxSeleccionado.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                    Rcn rcn = rcxSeleccionado.getRcn();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcn(rcn);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxSeleccionado.setObservacionFirmaDigital(labelFirmas);
                        rcxSinFirmas.add(rcxSeleccionado);
                    } else {
                        rcxSeleccionado.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        rcxConFirmas.add(rcxSeleccionado);
                    }
                }
                //Si el registro seleccionado es un RCD...
                if (rcxSeleccionado.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                    Rcd rcd = rcxSeleccionado.getRcd();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcd(rcd);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxSeleccionado.setObservacionFirmaDigital(labelFirmas);
                        rcxSinFirmas.add(rcxSeleccionado);
                    } else {
                        rcxSeleccionado.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        rcxConFirmas.add(rcxSeleccionado);
                    }
                }
                //Si el registro seleccionado es un RCM...
                if (rcxSeleccionado.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                    Rcm rcm = rcxSeleccionado.getRcm();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcm(rcm);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxSeleccionado.setObservacionFirmaDigital(labelFirmas);
                        rcxSinFirmas.add(rcxSeleccionado);
                    } else {
                        rcxSeleccionado.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        rcxConFirmas.add(rcxSeleccionado);
                    }
                }
            }
            //Deseleccionar los registros que no tienen todas las firmas
            for (RcXDataModel rcxSinFirma : rcxSinFirmas) {
                rcxSeleccionadosList.remove(rcxSinFirma);
            }
            existenRegListosParaFirmar = !rcxConFirmas.isEmpty();
        } else {
            lanzarMensajeAdvetencia(AVISO_DEBE_SELECCIONAR_UN_REG);
        }
    }

    public void listenerBtVerificarFirmaActivaOficina() {
        if (!rcxConFirmas.isEmpty()) {
            boolean existeFirmaActiva = verificarExistenciaFirmaActivaPorOficina(
                    oficinaUsuarioLogueado.getCodOficina());
            if (existeFirmaActiva) {
                lanzarMensajeInformacion("Los datos de identificacion del funcionario responsable "
                        + "de la Oficina que firmara los registros, son : "
                        + firmahuelladigital.getPrimerNombre() + " "
                        + firmahuelladigital.getSegundoNombre() + " "
                        + firmahuelladigital.getPrimerApellido() + " "
                        + firmahuelladigital.getSegundoApellido() + ", "
                        + "C.C. " + firmahuelladigital.getNumeroIdentificacion());
                irAAgregarFirmaDigital();
            } else {
                lanzarMensajeAdvetencia("No existe firma Activa para la oficina actual "
                        + oficinaUsuarioLogueado.getCodOficina());
            }
        } else {
            lanzarMensajeAdvetencia(AVISO_NO_EXISTEN_REG_LISTOS);
        }
    }

    public void listenerBtFirmarRegistros() {

        //Verificar si existen todas las carpetas necesarias para la ejecucion del proceso de firmado
        File carpetaImagenesTemporalesJasper = new File(RUTA_IMAGENES_TEMP_JASPER);
        File carpetaFirmaHuella = new File(RUTA_FIRMA_HUELLA);
        File carpetaPdfFirmado = new File(RUTA_PDF_FIRMADO);
        File carpetaImagenPdfFirmado = new File(RUTA_IMAGEN_PDF_FIRMADO);

        boolean existenTodasLasCarpetasNecesarias = carpetaImagenesTemporalesJasper.exists()
                && carpetaFirmaHuella.exists() && carpetaPdfFirmado.exists() && carpetaImagenPdfFirmado.exists();

        //Si existen todas las carpetas necesarias...
        if (existenTodasLasCarpetasNecesarias) {
            boolean firmaVerificada = verificarFirmaDigital();
            if (firmaVerificada) {
                firmarRegistrosRcxConFirmas();
                irAResultado();
            } else {
                lanzarMensajeAdvetencia("La firma no es valida");
            }
        } else { //Si no existen todas las carpetas necesarias...
            if (!carpetaImagenesTemporalesJasper.exists()) {
                Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_IMAGENES_TEMP_JASPER);
                lanzarMensajeAdvetencia("La ruta para almacenar imagenes no existe");
            }
            if (!carpetaFirmaHuella.exists()) {
                Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_FIRMA_HUELLA);
                lanzarMensajeAdvetencia("La ruta para del archivo de imagenes no existe");
            }
            if (!carpetaPdfFirmado.exists()) {
                Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_PDF_FIRMADO);
                lanzarMensajeAdvetencia("La ruta para almacenar los PDFs firmados no existe");
            }
            if (!carpetaImagenPdfFirmado.exists()) {
                Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_IMAGEN_PDF_FIRMADO);
                lanzarMensajeAdvetencia("La ruta para almacenar las imagenes de los PDFs firmados no existe");
            }
        }
    }

    public void listenerBtVisualizarPDF(RcXDataModel rcxAVisualizar) {
        boolean existeFirmaActiva = verificarExistenciaFirmaActivaPorOficina(
                oficinaUsuarioLogueado.getCodOficina());
        if (existeFirmaActiva) {
            if (rcxAVisualizar != null) {
                //Si el registro seleccionado es un RCN...
                if (rcxAVisualizar.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                    Rcn rcn = rcxAVisualizar.getRcn();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcn(rcn);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxAVisualizar.setObservacionFirmaDigital(labelFirmas);
                        lanzarMensajeAdvetencia(AVISO_FALTAN_FIRMAS_IMPLICADOS);
                    } else {
                        rcxAVisualizar.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        if (generarPdfRcn(rcn)) {
                            irAVisualizarPDF();
                        }
                    }

                }
                //Si el registro seleccionado es un RCD...
                if (rcxAVisualizar.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                    Rcd rcd = rcxAVisualizar.getRcd();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcd(rcd);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxAVisualizar.setObservacionFirmaDigital(labelFirmas);
                        lanzarMensajeAdvetencia(AVISO_FALTAN_FIRMAS_IMPLICADOS);
                    } else {
                        rcxAVisualizar.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        if (generarPdfRcd(rcd)) {
                            irAVisualizarPDF();
                        }
                    }
                }
                //Si el registro seleccionado es un RCM...
                if (rcxAVisualizar.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                    Rcm rcm = rcxAVisualizar.getRcm();

                    Object[] resultadoVerificarFirmas = verificarExistenciaFirmasImplicadosRcm(rcm);
                    boolean tieneTodasLasFirmasImplicados = (Boolean) resultadoVerificarFirmas[0];
                    String labelFirmas = (String) resultadoVerificarFirmas[1];

                    if (!tieneTodasLasFirmasImplicados) {
                        rcxAVisualizar.setObservacionFirmaDigital(labelFirmas);
                        lanzarMensajeAdvetencia(AVISO_FALTAN_FIRMAS_IMPLICADOS);
                    } else {
                        rcxAVisualizar.setObservacionFirmaDigital(LABEL_LISTO_PARA_FIRMAR);
                        if (generarPdfRcm(rcm)) {
                            irAVisualizarPDF();
                        }
                    }
                }
            }
        } else {
            lanzarMensajeAdvetencia("No existe una firma activa para la oficina actual "
                    + oficinaUsuarioLogueado.getCodOficina());
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Imagen Firma" defaultstate="collapsed">
    public void cargarImagenFirma(FileUploadEvent event) {
        certificadoFirmaUploadedFile = event.getFile();
        if (certificadoFirmaUploadedFile != null) {
            try {
                certificadoFirmaByte = IOUtils.toByteArray(certificadoFirmaUploadedFile.getInputstream());
                lanzarMensajeInformacion("El archivo " + certificadoFirmaUploadedFile.getFileName() + " se cargo correctemente");
            } catch (IOException ex) {
                Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Logica de Negocio Generica" defaultstate="collapsed">   
    public boolean verificarFirmaDigital() {
        if (certificadoFirmaByte != null) {
            //Obtener el InputStream del certificado digital
            InputStream inputStreamCertificadoDigital = new ByteArrayInputStream(certificadoFirmaByte);
            //Verificar el alias y el password del certificado digital (.keyStore)
            boolean aliasPasswordKeyStore = firmarPDFBean.verificarAliasPasswordArchivoKeyStore(
                    inputStreamCertificadoDigital, TIPO_INSTANCIA_FIRMA_DIGITAL,
                    itAliasKeyStore, itPasswordKeyStore);
            if (aliasPasswordKeyStore) {
                //Verificar si el certificado digital (.keyStore) no esta revocado y esta vigente
                boolean revocadoVigenteKeyStore = firmarPDFBean.verificarRevocadoVigenteArchivoKeyStore(
                        inputStreamCertificadoDigital, itAliasKeyStore, itPasswordKeyStore);
                if (revocadoVigenteKeyStore) {
                    return true;
                }
            }
        } else {
            lanzarMensajeAdvetencia("Debe seleccionar el archivo de la firma digital");
        }
        return false;
    }

    private void firmarRegistrosRcxConFirmas() {
        sbResultadoFirma = new StringBuilder();
        if (!rcxConFirmas.isEmpty()) {
            for (RcXDataModel rcxConFirma : rcxConFirmas) {
                if (rcxConFirma.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                    //Obtener el registro RCN
                    Rcn rcn = rcxConFirma.getRcn();
                    //Si se obtuvo el registro RCN...
                    if (rcn != null) {
                        firmarRcn(rcn, rcxConFirma.getInscritoOContrayentes());
                    }
                }
                if (rcxConFirma.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                    //Obtener el registro RCD
                    Rcd rcd = rcxConFirma.getRcd();
                    //Si se obtuvo el registro RCD...
                    if (rcd != null) {
                        firmarRcd(rcd, rcxConFirma.getInscritoOContrayentes());
                    }
                }
                if (rcxConFirma.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                    //Obtener el registro RCM
                    Rcm rcm = rcxConFirma.getRcm();
                    //Si se obtuvo el registro RCM...
                    if (rcm != null) {
                        firmarRcm(rcm, rcxConFirma.getInscritoOContrayentes());
                    }
                }
            }
        }
    }

    private boolean firmarPDF(String nombrePDFFirmado, String nombreImagenGenerada, String tipoRegistro) {
        if (certificadoFirmaByte != null) {
            //Obtener el InputStream del certificado digital
            InputStream inputStreamCertificadoDigital = new ByteArrayInputStream(certificadoFirmaByte);
            InputStream inputStreamPdfGenerado = jasperBean.getInputStreamPdfGenerado();
            String codOficina = oficinaUsuarioLogueado.getCodOficina();

            //Definir Metadata
            HashMap metadata = new HashMap();
            metadata.put("Subject", "CERTIFICADO SRCW");
            metadata.put("Author", "HENRY YAMID");
            metadata.put("Keywords", "PALABRAS CLAVE");
            metadata.put("Title", "TITULO CERTIFICADO SRCW");
            metadata.put("Creator", "REGISTRADURIA");
            metadata.put("Apostilla", "VALOR APOSTILLA");

            //firmar y almacenar el PDF
            String rutaPDFFirmado = firmarPDFBean.firmarYAlmacenarYColocarMetadataPDF(
                    inputStreamPdfGenerado,
                    inputStreamCertificadoDigital,
                    TIPO_INSTANCIA_FIRMA_DIGITAL,
                    itAliasKeyStore,
                    itPasswordKeyStore,
                    RUTA_PDF_FIRMADO,
                    RUTA_IMAGEN_PDF_FIRMADO,
                    nombrePDFFirmado,
                    nombreImagenGenerada,
                    EXTENSION_PDF,
                    EXTENSION_IMAGEN_PDF,
                    codOficina,
                    tipoRegistro,
                    metadata);
            //Si el PDF fue firmado exitosamente...
            if (rutaPDFFirmado != null) {
                return true;
            }
        } else {
            lanzarMensajeAdvetencia("Debe seleccionar el archivo del cerificado digital");
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Logica de Negocio Rcn" defaultstate="collapsed">
    private void firmarRcn(Rcn rcn, String inscritoContrayentes) {
        sbResultadoFirma.append("------------------------------------------------------------").append("\n");
        sbResultadoFirma.append("INFO: Firmando el ").append(TIPO_REGISTRO_NACIMIENTO).append(" de ").append(inscritoContrayentes).append("...\n");
        boolean serialYNuipRcnAsignado = asignarSerialYNuipARcn(rcn);
        if (serialYNuipRcnAsignado) {
            sbResultadoFirma.append("INFO: Serial y NUIP asignados correctamente al ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
            boolean infoRcnLibroVariosActualizada = guardarInfoRcnLibroVarios(rcn);
            if (infoRcnLibroVariosActualizada) {
                sbResultadoFirma.append("INFO: Informacion de registro de LIBRO VARIOS actualizada correctamente al ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
                boolean pdfRcnGenerado = generarPdfRcn(rcn);
                if (pdfRcnGenerado) {
                    sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_NACIMIENTO).append(" generado correctamente").append("\n");
                    String nombrePdfFirmado = JASPER_RCN_NOMBREPDF + rcn.getIdRCN();
                    String nombreImagenGenerada = JASPER_RCN_NOMBREJPG + rcn.getIdRCN();
                    boolean pdfRcnFirmado = firmarPDF(nombrePdfFirmado, nombreImagenGenerada, TIPO_REGISTRO_NACIMIENTO);
                    if (pdfRcnFirmado) {
                        sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_NACIMIENTO).append(" firmado correctamente").append("\n");
                        //Vincular la imagen y el pdf al registro
                        rcn.setPdfRegistroDigital(nombrePdfFirmado + "." + EXTENSION_PDF);
                        rcn.setImagenRegistroDigital(nombreImagenGenerada + "." + EXTENSION_IMAGEN_PDF);
                        rcn.setUsuarioImagenDigital(usuarioLogueado.getLogin());
                        rcn.setFechaHoraFirmaDigital(Calendar.getInstance().getTime());
                        rcn.setNumeroPreparacionRegistro(null);
                        //Actualizar datos
                        rcn.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_AUTORIZADO));
                        rcn.setCodOficinaAutoriza(oficinaUsuarioLogueado);
                        rcn.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                        rcn.setUsuario(usuarioLogueado.getLogin());
                        rcn.setIpUsuario(getIpClient());
                        try {
                            facadeRcn.edit(rcn);
                            sbResultadoFirma.append("INFO: El PDF y la imagen se vincularon al registro ").append(TIPO_REGISTRO_NACIMIENTO).append(" correctamente").append("\n");
                        } catch (Exception e) {
                            sbResultadoFirma.append("ADVERTENCIA: El PDF y la imagen no se vincularon al registro ").append(TIPO_REGISTRO_NACIMIENTO).append("").append("\n");
                        }
                    } else {
                        sbResultadoFirma.append("ADVERTENCIA: No se pudo firmar el PDF generado para el ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
                    }
                } else {
                    sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el PDF para el ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
                }
            } else {
                sbResultadoFirma.append("ADVERTENCIA: No se pudo actualizar  la informacion de libro de varios para el ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
            }
        }
    }

    private boolean asignarSerialYNuipARcn(Rcn rcn) {
        //Obtener el serial Autogenerado
        BigInteger serialGeneradoRCN = serialRcxDigitalBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_NACIMIENTO).getUltimoSerialUtilizado();

        //Obtener el nuip
        CtrlAsignarNUIP ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
        List<BigInteger> listaNuipSirc = new ArrayList<>();
        BigInteger nuip = ctrlAsignarNUIP.asignarNuip(oficinaUsuarioLogueado, new Locale("ES"), listaNuipSirc, null);
        ctrlAsignarNUIP.terminar(nuip != null);
        //Si se obtuvo el serial autogenerado y el nuip...
        if (serialGeneradoRCN != null && nuip != null) {
            //Setear el serial al registro RCN
            String serialAutoGeneradoSt = serialGeneradoRCN + "";
            rcn.setSerial(serialAutoGeneradoSt);
            sbResultadoFirma.append("INFO: serial ").append(TIPO_REGISTRO_NACIMIENTO).append(" generado ").append(serialAutoGeneradoSt).append("\n");
            //Asignar el nuip obtenido
            rcn.setNumeroDocIdentidadInscrito(String.valueOf(nuip));
            sbResultadoFirma.append("INFO: nuip ").append(TIPO_REGISTRO_NACIMIENTO).append(" generado ").append(nuip).append("\n");
            return true;
        } else {
            if (serialGeneradoRCN == null) {
                sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el serial ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
            }
            if (nuip == null) {
                sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el nuip ").append(TIPO_REGISTRO_NACIMIENTO).append("\n");
            }
        }
        return false;
    }

    /**
     * Se encarga de guardar la informacion de libro de varios (imagenes firma y
     * huella de responsable y declarante) para el registro RCN correspondiente.
     * Esta informacion se almacena en la tabla "capturaFirmaLibroVarios"
     *
     * @param rcn El registro RCN con la informacion de libro de varios
     * @return
     */
    private boolean guardarInfoRcnLibroVarios(Rcn rcn) {
        //Obtener la firma del funcionario
        InputStream inputStreamFirmaFuncionario = null;
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            int idImagenFirmaFuncionario = firmahuelladigital.getIdCapturaFirma();
            inputStreamFirmaFuncionario = imagenesBean.obtenerInputStreamFirma(idImagenFirmaFuncionario);
        }

        //Obtener la firma del declarante   
        InputStream inputStreamFirmaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadDeclarante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            int idImagenFirmaDeclarante = firmaHuellaImplicados.getFirmaImagen();
            inputStreamFirmaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenFirmaDeclarante);
        }

        //Obtener la huella del declarante   
        InputStream inputStreamHuellaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadDeclarante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getHuellaImagen() != null) {
            int idImagenHuellaDeclarante = firmaHuellaImplicados.getHuellaImagen();
            inputStreamHuellaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenHuellaDeclarante);
        }

        boolean operacionExitosa = imagenesBeanLibroVarios.guardarImagenResponsableYDeclarante(
                inputStreamFirmaFuncionario, inputStreamFirmaDeclarante,
                inputStreamHuellaDeclarante, TIPO_REGISTRO_NACIMIENTO,
                rcn.getSerial(), rcn.getFechaInscripcion(),
                rcn.getNombreFuncionarioAutoriza());

        return operacionExitosa;
    }

    private boolean generarPdfRcn(Rcn rcn) {

        String rutaImagenFirmaFuncionario = null;
        String rutaImagenFirmaDeclarante = null;
        String rutaImagenFirmaTestigo1 = null;
        String rutaImagenFirmaTestigo2 = null;

        //Obtener y almacenar temporalmente la firma del funcionario        
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            Integer idCapturaFirma = firmahuelladigital.getIdCapturaFirma();
            String nombreImagenFirmaFuncionario = JASPER_RCN_NOMBREIMAGEN_FIRMAFUNCIONARIO + TIPO_REGISTRO_NACIMIENTO + rcn.getIdRCN();
            rutaImagenFirmaFuncionario = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaFuncionario, idCapturaFirma);
        }

        //Obtener y almacenar temporalmente la firma del declarante
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadDeclarante());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaDeclarante = JASPER_RCN_NOMBREIMAGEN_FIRMADECLARANTE + TIPO_REGISTRO_NACIMIENTO + rcn.getIdRCN();
                rutaImagenFirmaDeclarante = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaDeclarante, idCapturaFirma);
            }
        }

        //Obtener y almacenar temporalmente la firma del testigo 1
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadTestigo1());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaTestigo1 = JASPER_RCN_NOMBREIMAGEN_FIRMATESTIGO1 + TIPO_REGISTRO_NACIMIENTO + rcn.getIdRCN();
                rutaImagenFirmaTestigo1 = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaTestigo1, idCapturaFirma);
            }
        }

        //Obtener y almacenar temporalmente la firma del testigo 2
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadTestigo2());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaTestigo2 = JASPER_RCN_NOMBREIMAGEN_FIRMATESTIGO2 + TIPO_REGISTRO_NACIMIENTO + rcn.getIdRCN();
                rutaImagenFirmaTestigo2 = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaTestigo2, idCapturaFirma);
            }
        }

        if (rutaImagenFirmaFuncionario != null && rutaImagenFirmaDeclarante != null
                && rutaImagenFirmaTestigo1 != null && rutaImagenFirmaTestigo2 != null) {
            Map parametros = new HashMap();
            parametros.put(JASPER_RCN_PARAM_IDRCN, rcn.getIdRCN());
            parametros.put(JASPER_RCN_PARAM_NOTASSTRING, obtenerParametroNotasJasperRcn(rcn));
            parametros.put(JASPER_RCN_PARAM_FIRMA_FUNCIONARIO_AUTORIZA, rutaImagenFirmaFuncionario);
            parametros.put(JASPER_RCN_PARAM_FIRMA_DECLARANTE, rutaImagenFirmaDeclarante);
            parametros.put(JASPER_RCN_PARAM_FIRMA_TESTIGO1, rutaImagenFirmaTestigo1);
            parametros.put(JASPER_RCN_PARAM_FIRMA_TESTIGO2, rutaImagenFirmaTestigo2);
            String nombrePDF = JASPER_RCN_NOMBREPDF + rcn.getIdRCN();
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, JASPER_RCN, nombrePDF);

            //Eliminar imagenes temporales
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaFuncionario);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaDeclarante);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaTestigo1);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaTestigo2);
            return jasperBean.pdfGeneradoExitosamente();
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Logica de Negocio Rcd" defaultstate="collapsed">  
    private void firmarRcd(Rcd rcd, String inscritoContrayentes) {
        sbResultadoFirma.append("------------------------------------------------------------").append("\n");
        sbResultadoFirma.append("INFO: Firmando el ").append(TIPO_REGISTRO_DEFUNCION).append(" de ").append(inscritoContrayentes).append("...\n");
        boolean serialRcdAsignado = asignarSerialARcd(rcd);
        if (serialRcdAsignado) {
            sbResultadoFirma.append("INFO: Serial asignado correctamente al ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
            boolean infoRcdLibroVariosActualizada = guardarInfoRcdLibroVarios(rcd);
            if (infoRcdLibroVariosActualizada) {
                sbResultadoFirma.append("INFO: Informacion de registro de LIBRO VARIOS actualizada correctamente al ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
                boolean pdfRcdGenerado = generarPdfRcd(rcd);
                if (pdfRcdGenerado) {
                    sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_DEFUNCION).append(" generado correctamente").append("\n");
                    String nombrePdfFirmado = JASPER_RCD_NOMBREPDF + rcd.getIdRCD();
                    String nombreImagenGenerada = JASPER_RCD_NOMBREJPG + rcd.getIdRCD();
                    boolean pdfRcdFirmado = firmarPDF(nombrePdfFirmado, nombreImagenGenerada, TIPO_REGISTRO_DEFUNCION);
                    if (pdfRcdFirmado) {
                        sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_DEFUNCION).append(" firmado correctamente").append("\n");
                        //Vincular la imagen y el pdf al registro
                        rcd.setPdfRegistroDigital(nombrePdfFirmado + "." + EXTENSION_PDF);
                        rcd.setImagenRegistroDigital(nombreImagenGenerada + "." + EXTENSION_IMAGEN_PDF);
                        rcd.setUsuarioImagenDigital(usuarioLogueado.getLogin());
                        rcd.setFechaHoraFirmaDigital(Calendar.getInstance().getTime());
                        rcd.setNumeroPreparacionRegistro(null);
                        //Actualizar datos
                        rcd.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_AUTORIZADO));
                        rcd.setCodOficinaAutorizaRCD(oficinaUsuarioLogueado);
                        rcd.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                        rcd.setUsuario(usuarioLogueado.getLogin());
                        rcd.setIpUsuario(getIpClient());
                        try {
                            facadeRcd.edit(rcd);
                            sbResultadoFirma.append("INFO: El PDF y la imagen se vincularon al registro ").append(TIPO_REGISTRO_DEFUNCION).append(" correctamente").append("\n");
                        } catch (Exception e) {
                            sbResultadoFirma.append("ADVERTENCIA: El PDF y la imagen no se vincularon al registro ").append(TIPO_REGISTRO_DEFUNCION).append("").append("\n");
                        }
                    } else {
                        sbResultadoFirma.append("ADVERTENCIA: No se pudo firmar el PDF generado para el ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
                    }
                } else {
                    sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el PDF para el ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
                }
            } else {
                sbResultadoFirma.append("ADVERTENCIA: No se pudo actualizar  la informacion de libro de varios para el ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
            }
        }
    }

    private boolean asignarSerialARcd(Rcd rcd) {
        //Obtener el serial Autogenerado
        BigInteger serialGeneradoRCD = serialRcxDigitalBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_DEFUNCION).getUltimoSerialUtilizado();

        //Si se obtuvo el serial autogenerado...
        if (serialGeneradoRCD != null) {
            //Setear el serial al registro RCD
            String serialAutoGeneradoSt = serialGeneradoRCD + "";
            rcd.setSerial(serialAutoGeneradoSt);
            sbResultadoFirma.append("INFO: serial ").append(TIPO_REGISTRO_DEFUNCION).append(" generado").append(serialAutoGeneradoSt).append("\n");
            return true;
        } else {
            sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el serial ").append(TIPO_REGISTRO_DEFUNCION).append("\n");
        }
        return false;
    }

    /**
     * Se encarga de guardar la informacion de libro de varios (imagenes firma y
     * huella de responsable y declarante) para el registro RCD correspondiente.
     * Esta informacion se almacena en la tabla "capturaFirmaLibroVarios"
     *
     * @param rcd El registro RCD con la informacion de libro de varios
     * @return
     */
    private boolean guardarInfoRcdLibroVarios(Rcd rcd) {
        //Obtener la firma del funcionario
        InputStream inputStreamFirmaFuncionario = null;
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            int idImagenFirmaFuncionario = firmahuelladigital.getIdCapturaFirma();
            inputStreamFirmaFuncionario = imagenesBean.obtenerInputStreamFirma(idImagenFirmaFuncionario);
        }

        //Obtener la firma del declarante   
        InputStream inputStreamFirmaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadDenunciante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            int idImagenFirmaDeclarante = firmaHuellaImplicados.getFirmaImagen();
            inputStreamFirmaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenFirmaDeclarante);
        }

        //Obtener la huella del declarante   
        InputStream inputStreamHuellaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadDenunciante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getHuellaImagen() != null) {
            int idImagenHuellaDeclarante = firmaHuellaImplicados.getHuellaImagen();
            inputStreamHuellaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenHuellaDeclarante);
        }

        boolean operacionExitosa = imagenesBeanLibroVarios.guardarImagenResponsableYDeclarante(
                inputStreamFirmaFuncionario, inputStreamFirmaDeclarante,
                inputStreamHuellaDeclarante, TIPO_REGISTRO_DEFUNCION,
                rcd.getSerial(), rcd.getFechaInscripcion(),
                rcd.getNombresFuncionarioAutoriza());

        return operacionExitosa;
    }

    private boolean generarPdfRcd(Rcd rcd) {

        String rutaImagenFirmaFuncionario = null;
        String rutaImagenFirmaDenunciante = null;
        String rutaImagenFirmaTestigo1 = null;
        String rutaImagenFirmaTestigo2 = null;

        //Obtener y almacenar temporalmente la firma del funcionario
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            Integer idCapturaFirma = firmahuelladigital.getIdCapturaFirma();
            String nombreImagenFirmaFuncionario = JASPER_RCD_NOMBREIMAGEN_FIRMAFUNCIONARIO + TIPO_REGISTRO_DEFUNCION + rcd.getIdRCD();
            rutaImagenFirmaFuncionario = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaFuncionario, idCapturaFirma);
        }

        //Obtener y almacenar temporalmente la firma del denunciante
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadDenunciante());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaDeclarante = JASPER_RCD_NOMBREIMAGEN_FIRMADENUNCIANTE + TIPO_REGISTRO_DEFUNCION + rcd.getIdRCD();
                rutaImagenFirmaDenunciante = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaDeclarante, idCapturaFirma);
            }
        }

        //Obtener y almacenar temporalmente la firma del testigo 1
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadTestigo1());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaTestigo1 = JASPER_RCD_NOMBREIMAGEN_FIRMATESTIGO1 + TIPO_REGISTRO_DEFUNCION + rcd.getIdRCD();
                rutaImagenFirmaTestigo1 = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaTestigo1, idCapturaFirma);
            }
        }

        //Obtener y almacenar temporalmente la firma del testigo 2
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadTestigo2());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaTestigo2 = JASPER_RCD_NOMBREIMAGEN_FIRMATESTIGO2 + TIPO_REGISTRO_DEFUNCION + rcd.getIdRCD();
                rutaImagenFirmaTestigo2 = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaTestigo2, idCapturaFirma);
            }
        }

        if (rutaImagenFirmaFuncionario != null && rutaImagenFirmaDenunciante != null
                && rutaImagenFirmaTestigo1 != null && rutaImagenFirmaTestigo2 != null) {
            Map parametros = new HashMap();
            parametros.put(JASPER_RCD_PARAM_IDRCD, rcd.getIdRCD());
            parametros.put(JASPER_RCD_PARAM_NOTASSTRING, obtenerParametroNotasJasperRcd(rcd));
            parametros.put(JASPER_RCD_PARAM_FIRMA_FUNCIONARIO_AUTORIZA, rutaImagenFirmaFuncionario);
            parametros.put(JASPER_RCD_PARAM_FIRMA_DENUNCIANTE, rutaImagenFirmaDenunciante);
            parametros.put(JASPER_RCD_PARAM_FIRMA_TESTIGO1, rutaImagenFirmaTestigo1);
            parametros.put(JASPER_RCD_PARAM_FIRMA_TESTIGO2, rutaImagenFirmaTestigo2);
            String nombrePDF = JASPER_RCD_NOMBREPDF + rcd.getIdRCD();
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, JASPER_RCD, nombrePDF);

            //Eliminar imagenes temporales
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaFuncionario);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaDenunciante);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaTestigo1);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaTestigo2);
            return jasperBean.pdfGeneradoExitosamente();
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Logica de Negocio Rcm" defaultstate="collapsed">
    private void firmarRcm(Rcm rcm, String inscritoContrayentes) {
        sbResultadoFirma.append("------------------------------------------------------------").append("\n");
        sbResultadoFirma.append("INFO: Firmando el ").append(TIPO_REGISTRO_MATRIMONIO).append(" de ").append(inscritoContrayentes).append("...\n");
        boolean serialRcmAsignado = asignarSerialARcm(rcm);
        if (serialRcmAsignado) {
            sbResultadoFirma.append("INFO: Serial asignado correctamente al ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
            boolean infoRcmLibroVariosActualizada = guardarInfoRcmLibroVarios(rcm);
            if (infoRcmLibroVariosActualizada) {
                sbResultadoFirma.append("INFO: Informacion de registro de LIBRO VARIOS actualizada correctamente al ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
                boolean pdfRcmGenerado = generarPdfRcm(rcm);
                if (pdfRcmGenerado) {
                    sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_MATRIMONIO).append(" generado correctamente").append("\n");
                    String nombrePdfFirmado = JASPER_RCM_NOMBREPDF + rcm.getIdRCM();
                    String nombreImagenGenerada = JASPER_RCM_NOMBREJPG + rcm.getIdRCM();
                    boolean pdfRcmFirmado = firmarPDF(nombrePdfFirmado, nombreImagenGenerada, TIPO_REGISTRO_MATRIMONIO);
                    if (pdfRcmFirmado) {
                        sbResultadoFirma.append("INFO: PDF ").append(TIPO_REGISTRO_MATRIMONIO).append(" firmado correctamente").append("\n");
                        //Vincular la imagen y el pdf al registro
                        rcm.setPdfRegistroDigital(nombrePdfFirmado + "." + EXTENSION_PDF);
                        rcm.setImagenRegistroDigital(nombreImagenGenerada + "." + EXTENSION_IMAGEN_PDF);
                        rcm.setUsuarioImagenDigital(usuarioLogueado.getLogin());
                        rcm.setFechaHoraFirmaDigital(Calendar.getInstance().getTime());
                        rcm.setNumeroPreparacionRegistro(null);
                        //Actualizar datos
                        rcm.setEstadoProceso(obtenerEstadoPorCodigo(ESTADO_AUTORIZADO));
                        rcm.setFechaYHoraGrabacion(Calendar.getInstance().getTime());
                        rcm.setUsuario(usuarioLogueado.getLogin());
                        rcm.setIpUsuario(getIpClient());
                        try {
                            facadeRcm.edit(rcm);
                            sbResultadoFirma.append("INFO: El PDF y la imagen se vincularon al registro ").append(TIPO_REGISTRO_MATRIMONIO).append(" correctamente").append("\n");
                        } catch (Exception e) {
                            sbResultadoFirma.append("ADVERTENCIA: El PDF y la imagen no se vincularon al registro ").append(TIPO_REGISTRO_MATRIMONIO).append("").append("\n");
                        }
                    } else {
                        sbResultadoFirma.append("ADVERTENCIA: No se pudo firmar el PDF generado para el ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
                    }
                } else {
                    sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el PDF para el ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
                }
            } else {
                sbResultadoFirma.append("ADVERTENCIA: No se pudo actualizar  la informacion de libro de varios para el ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
            }
        }
    }

    private boolean asignarSerialARcm(Rcm rcm) {
        //Obtener el serial Autogenerado
        BigInteger serialGeneradoRCM = serialRcxDigitalBean.asignarYObtenerSerialInterno(TIPO_REGISTRO_MATRIMONIO).getUltimoSerialUtilizado();

        //Si se obtuvo el serial autogenerado...
        if (serialGeneradoRCM != null) {
            //Setear el serial al registro RCM
            String serialAutoGeneradoSt = serialGeneradoRCM + "";
            rcm.setSerial(serialAutoGeneradoSt);
            sbResultadoFirma.append("INFO: serial ").append(TIPO_REGISTRO_MATRIMONIO).append(" generado ").append(serialAutoGeneradoSt).append("\n");
            return true;
        } else {
            sbResultadoFirma.append("ADVERTENCIA: No se pudo generar el serial ").append(TIPO_REGISTRO_MATRIMONIO).append("\n");
        }
        return false;
    }

    /**
     * Se encarga de guardar la informacion de libro de varios (imagenes firma y
     * huella de responsable y declarante) para el registro RCM correspondiente.
     * Esta informacion se almacena en la tabla "capturaFirmaLibroVarios"
     *
     * @param rcm El registro RCM con la informacion de libro de varios
     * @return
     */
    private boolean guardarInfoRcmLibroVarios(Rcm rcm) {
        //Obtener la firma del funcionario
        InputStream inputStreamFirmaFuncionario = null;
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            int idImagenFirmaFuncionario = firmahuelladigital.getIdCapturaFirma();
            inputStreamFirmaFuncionario = imagenesBean.obtenerInputStreamFirma(idImagenFirmaFuncionario);
        }

        //Obtener la firma del declarante   
        InputStream inputStreamFirmaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcm.getNumDocDeclarante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            int idImagenFirmaDeclarante = firmaHuellaImplicados.getFirmaImagen();
            inputStreamFirmaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenFirmaDeclarante);
        }

        //Obtener la huella del declarante   
        InputStream inputStreamHuellaDeclarante = null;
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcm.getNumDocDeclarante());
        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getHuellaImagen() != null) {
            int idImagenHuellaDeclarante = firmaHuellaImplicados.getHuellaImagen();
            inputStreamHuellaDeclarante = imagenesBean.obtenerInputStreamFirma(idImagenHuellaDeclarante);
        }

        boolean operacionExitosa = imagenesBeanLibroVarios.guardarImagenResponsableYDeclarante(
                inputStreamFirmaFuncionario, inputStreamFirmaDeclarante,
                inputStreamHuellaDeclarante, TIPO_REGISTRO_MATRIMONIO,
                rcm.getSerial(), rcm.getFechaInscripcion(),
                rcm.getFuncionarioQueAutoriza());

        return operacionExitosa;
    }

    private boolean generarPdfRcm(Rcm rcm) {

        String rutaImagenFirmaFuncionario = null;
        String rutaImagenFirmaDenunciante = null;

        //Obtener y almacenar temporalmente la firma del funcionario
        if (firmahuelladigital != null && firmahuelladigital.getIdCapturaFirma() != null) {
            Integer idCapturaFirma = firmahuelladigital.getIdCapturaFirma();
            String nombreImagenFirmaFuncionario = JASPER_RCM_NOMBREIMAGEN_FIRMAFUNCIONARIO + TIPO_REGISTRO_MATRIMONIO + rcm.getIdRCM();
            rutaImagenFirmaFuncionario = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaFuncionario, idCapturaFirma);
        }

        //Obtener y almacenar temporalmente la firma del denunciante
        verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcm.getNumDocDeclarante());

        if (firmaHuellaImplicados != null && firmaHuellaImplicados.getFirmaImagen() != null) {
            String idCapturaFirmaSt = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (idCapturaFirmaSt != null) {
                Integer idCapturaFirma = Integer.parseInt(idCapturaFirmaSt);
                String nombreImagenFirmaDeclarante = JASPER_RCM_NOMBREIMAGEN_FIRMADENUNCIANTE + TIPO_REGISTRO_MATRIMONIO + rcm.getIdRCM();
                rutaImagenFirmaDenunciante = imagenesBean.almacenarImagenCapturaFirmaHuellaDigital(nombreImagenFirmaDeclarante, idCapturaFirma);
            }
        }

        if (rutaImagenFirmaFuncionario != null && rutaImagenFirmaDenunciante != null) {
            Map parametros = new HashMap();
            parametros.put(JASPER_RCM_PARAM_IDRCM, rcm.getIdRCM());
            parametros.put(JASPER_RCM_PARAM_NOTASSTRING, obtenerParametroNotasJasperRcm(rcm));
            parametros.put(JASPER_RCM_PARAM_FIRMA_FUNCIONARIO_AUTORIZA, rutaImagenFirmaFuncionario);
            parametros.put(JASPER_RCM_PARAM_FIRMA_DENUNCIANTE, rutaImagenFirmaDenunciante);
            String nombrePDF = JASPER_RCM_NOMBREPDF + rcm.getIdRCM();
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, JASPER_RCM, nombrePDF);

            //Eliminar imagenes temporales
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaFuncionario);
            imagenesBean.eliminarImagenTemporal(rutaImagenFirmaDenunciante);
            return jasperBean.pdfGeneradoExitosamente();
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Consultas a Base de Datos" defaultstate="collapsed">
    private List<Rcn> buscarRegistrosRCN() {
        List<String> estados = new ArrayList<String>();
        estados.add(ESTADO_BORRADOR_IMPRESO);
        String namedQuery = "Rcn.findByOficinaAuEstado";
        String[] parametros = {"oficina", "oficinaAu", "estados"};
        Object[] valores = {oficinaUsuarioLogueado, oficinaUsuarioLogueado, estados};
        List<Rcn> registrosRCNEncontrados = facadeRcn.findQuery(namedQuery, parametros, valores);
        return registrosRCNEncontrados;
    }

    private List<Rcd> buscarRegistrosRCD() {
        List<String> estados = new ArrayList<String>();
        estados.add(ESTADO_BORRADOR_IMPRESO);
        String namedQuery = "Rcd.findByOficinaAuEstado";
        String[] parametros = {"oficina", "oficinaAu", "estados"};
        Object[] valores = {oficinaUsuarioLogueado, oficinaUsuarioLogueado, estados};
        List<Rcd> registrosRCDEncontrados = facadeRcd.findQuery(namedQuery, parametros, valores);
        return registrosRCDEncontrados;
    }

    private List<Rcm> buscarRegistrosRCM() {
        List<String> estados = new ArrayList<String>();
        estados.add(ESTADO_BORRADOR_IMPRESO);
        String namedQuery = "Rcm.findByOficinaAuEstado";
        String[] parametros = {"oficina", "oficinaAu", "estados"};
        Object[] valores = {oficinaUsuarioLogueado, oficinaUsuarioLogueado, estados};
        List<Rcm> registrosRCMEncontrados = facadeRcm.findQuery(namedQuery, parametros, valores);
        return registrosRCMEncontrados;
    }

    private Object[] verificarExistenciaFirmasImplicadosRcn(Rcn rcn) {

        Object[] resultado = new Object[2];

        boolean existeFirmaDeclarante = false;
        boolean existeFirmaTestigo1 = false;
        boolean existeFirmaTestigo2 = false;
        boolean existeFirmaFuncionarioReconocimiento = true;

        StringBuilder labelFirmasSb = new StringBuilder();

        if (rcn.getNumDocIdentidadDeclarante() != null && !rcn.getNumDocIdentidadDeclarante().isEmpty()) {
            existeFirmaDeclarante = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadDeclarante());
            if (existeFirmaDeclarante) {
                labelFirmasSb.append("Firma Declarante Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Declarante,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Declarante,");
        }

        if (rcn.getNumDocIdentidadTestigo1() != null && !rcn.getNumDocIdentidadTestigo1().isEmpty()) {
            existeFirmaTestigo1 = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadTestigo1());
            if (existeFirmaTestigo1) {
                labelFirmasSb.append("Firma Testigo 1 Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Testigo 1,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Testigo 1,");
        }

        if (rcn.getNumDocIdentidadTestigo2() != null && !rcn.getNumDocIdentidadTestigo2().isEmpty()) {
            existeFirmaTestigo2 = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcn.getNumDocIdentidadTestigo2());
            if (existeFirmaTestigo2) {
                labelFirmasSb.append("Firma Testigo 2 Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Testigo 2,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Testigo 2,");
        }

        boolean existenTodasLasFirmas = existeFirmaDeclarante && existeFirmaTestigo1 && existeFirmaTestigo2 && existeFirmaFuncionarioReconocimiento;

        resultado[0] = existenTodasLasFirmas;
        resultado[1] = labelFirmasSb.toString();

        return resultado;
    }

    private Object[] verificarExistenciaFirmasImplicadosRcd(Rcd rcd) {

        Object[] resultado = new Object[2];

        boolean existeFirmaDeclarante = false;
        boolean existeFirmaTestigo1 = false;
        boolean existeFirmaTestigo2 = false;

        StringBuilder labelFirmasSb = new StringBuilder();

        if (rcd.getNumDocIdentidadDenunciante() != null && !rcd.getNumDocIdentidadDenunciante().isEmpty()) {
            existeFirmaDeclarante = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadDenunciante());
            if (existeFirmaDeclarante) {
                labelFirmasSb.append("Firma Declarante Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Declarante,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Declarante,");
        }

        if (rcd.getNumDocIdentidadTestigo1() != null && !rcd.getNumDocIdentidadTestigo1().isEmpty()) {
            existeFirmaTestigo1 = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadTestigo1());
            if (existeFirmaTestigo1) {
                labelFirmasSb.append("Firma Testigo 1 Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Testigo 1,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Testigo 1,");
        }

        if (rcd.getNumDocIdentidadTestigo2() != null && !rcd.getNumDocIdentidadTestigo2().isEmpty()) {
            existeFirmaTestigo2 = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcd.getNumDocIdentidadTestigo2());
            if (existeFirmaTestigo2) {
                labelFirmasSb.append("Firma Testigo 2 Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Testigo 2,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Testigo 2,");
        }

        boolean existenTodasLasFirmas = existeFirmaDeclarante && existeFirmaTestigo1 && existeFirmaTestigo2;

        resultado[0] = existenTodasLasFirmas;
        resultado[1] = labelFirmasSb.toString();

        return resultado;
    }

    private Object[] verificarExistenciaFirmasImplicadosRcm(Rcm rcm) {

        Object[] resultado = new Object[2];

        boolean existeFirmaDeclarante = false;

        StringBuilder labelFirmasSb = new StringBuilder();

        if (rcm.getNumDocDeclarante() != null && !rcm.getNumDocDeclarante().isEmpty()) {
            existeFirmaDeclarante = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(rcm.getNumDocDeclarante());
            if (existeFirmaDeclarante) {
                labelFirmasSb.append("Firma Declarante Encontrada,");
            } else {
                labelFirmasSb.append("Falta Firma Declarante,");
            }
        } else {
            labelFirmasSb.append("Falta Documento de Identidad del Declarante,");
        }

        boolean existenTodasLasFirmas = existeFirmaDeclarante;
        resultado[0] = existenTodasLasFirmas;
        resultado[1] = labelFirmasSb.toString();

        return resultado;
    }

    private boolean verificarExistenciaFirmaActivaPorOficina(String codOficina) {
        String namedQuery = "Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia";
        String[] parametros = {"codOficina", "firmaActiva"};
        Object[] valores = {codOficina, "SI"};
        List<Firmahuelladigital> listaFirmaHuellaDigital = facadeFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (listaFirmaHuellaDigital != null && !listaFirmaHuellaDigital.isEmpty()) {
            firmahuelladigital = listaFirmaHuellaDigital.get(0);
            //Cargar datos de la firmaHuellaDigital enontrada a la interfaz
            List<String> tipoIdentificacion = new ArrayList<String>();
            tipoIdentificacion.add("CC");
            tipoIdentificacion.add("CE");
            tipoIdentificacion.add("TI");
            tipoIdentificacion.add("PP");
            tipoIdentificacion.add("DE");
            String numeroIdentificacion = firmahuelladigital.getNumeroIdentificacion();
            if (numeroIdentificacion != null) {
                String namedQuery2 = "Capturafirmahuelladigital.findByNumeroIdentificacionTipoIdenti";
                String[] parametros2 = {"numeroIdentificacion", "tipoImagen", "tipoIdentificacion"};
                Object[] valores2 = {numeroIdentificacion, "F", tipoIdentificacion};
                List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery2, parametros2, valores2);
                if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(String numeroIdentidad) {
        String namedQuery = "Firmahuellaimplicados.findByFirmaHuellaClaseDocNumeroIdentificaionNoVacia";
        String[] parametros = {"documentoIdentidad"};
        Object[] valores = {numeroIdentidad};
        List<Firmahuellaimplicados> listaFirmaHuellaDigital = facadeFirmaHuellaImplicados.findQuery(namedQuery, parametros, valores);
        if (listaFirmaHuellaDigital != null && !listaFirmaHuellaDigital.isEmpty()) {
            firmaHuellaImplicados = listaFirmaHuellaDigital.get(0);
            String imagenFirma = String.valueOf(firmaHuellaImplicados.getFirmaImagen());
            if (imagenFirma != null) {
                Integer imagenFirmaInt = Integer.parseInt(imagenFirma);
                String namedQuery2 = "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital";
                String[] parametros2 = {"idImagenFirmaHuellaDigital"};
                Object[] valores2 = {imagenFirmaInt};
                List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery2, parametros2, valores2);
                if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Busca registros en la tabla "estados" segun el codigo
     *
     * @param codigo el codigo del estado a buscar
     * @return el estado encontrado
     */
    public Estados obtenerEstadoPorCodigo(String codigo) {
        String namedQuery = "Estados.findByCodEstados";
        String[] parametros = {"codEstados"};
        Object[] valores = {codigo};
        List<Estados> estadosEncontrados = facadeEstados.findQuery(namedQuery, parametros, valores);
        if (estadosEncontrados != null && !estadosEncontrados.isEmpty()) {
            Estados estadoEncontrado = estadosEncontrados.get(0);
            return estadoEncontrado;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Navegacion" defaultstate="collapsed">
    private void apagarTodosLosRendered() {
        renderedPanelAgregarFirmaDigital = false;
        renderedPanelSeleccionarRegistros = false;
        renderedPanelVisualizarPDF = false;
        renderedPanelVisualizarAntecedente = false;
        renderedPanelResultado = false;
    }

    public void irASeleccionarRegistros() {
        apagarTodosLosRendered();
        renderedPanelSeleccionarRegistros = true;
    }

    public void irAAgregarFirmaDigital() {
        apagarTodosLosRendered();
        renderedPanelAgregarFirmaDigital = true;
    }

    public void irAVisualizarPDF() {
        apagarTodosLosRendered();
        renderedPanelVisualizarPDF = true;
    }

    public void irAVisualizarAntecedente() {
        apagarTodosLosRendered();
        renderedPanelVisualizarAntecedente = true;
    }

    public void irAResultado() {
        apagarTodosLosRendered();
        renderedPanelResultado = true;
    }

    /**
     * Metodo que se lanza cuando se oprime el boton "Cancelar"
     */
    public void listenerBtCancelar() {
        try {
            init();
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
        } catch (IOException ex) {
            Logger.getLogger(FirmaCertificadoDigitalBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
     // </editor-fold>

    // <editor-fold desc="Visualizar Antecedente" defaultstate="collapsed">
    public void listenerBtVisualizarAntecedenteRcx(RcXDataModel rcxAVisualizar) {
        if (rcxAVisualizar != null) {
            if (rcxAVisualizar.getRcn() != null) {
                boolean pdfRcnGenerado = generarPdfAntecedenteRcn(rcxAVisualizar.getRcn());
                if (pdfRcnGenerado) {
                    irAVisualizarAntecedente();
                }
            }
            if (rcxAVisualizar.getRcd() != null) {
                boolean pdfRcdGenerado = generarPdfAntecedenteRcd(rcxAVisualizar.getRcd());
                if (pdfRcdGenerado) {
                    irAVisualizarAntecedente();
                }
            }
            if (rcxAVisualizar.getRcm() != null) {
                lanzarMensajeAdvetencia("Los registros de matrimonio no tienen antecedentes vinculados");
            }
        } else {
            lanzarMensajeInformacion("Debe seleccionar un registro");
        }
    }

    private boolean generarPdfAntecedenteRcn(Rcn rcn) {
        if (rcn.getImagenAntecedentes() != null) {
            File archivoImagenAntecedentes = new File(rcn.getImagenAntecedentes());
            if (archivoImagenAntecedentes.exists()) {
                jasperBean.generarPDFParaVisualizar(rcn.getImagenAntecedentes());
                return jasperBean.pdfGeneradoExitosamente();
            } else {
                lanzarMensajeAdvetencia("No es posible encontrar el archivo vinculado. "
                        + "La ruta del archivo no existe");
            }
        } else {
            lanzarMensajeAdvetencia("El registro no tiene un antecendente vinculado");
        }
        return false;
    }

    private boolean generarPdfAntecedenteRcd(Rcd rcd) {
        if (rcd.getImagenAntecedentes() != null) {
            File archivoImagenAntecedentes = new File(rcd.getImagenAntecedentes());
            if (archivoImagenAntecedentes.exists()) {
                jasperBean.generarPDFParaVisualizar(rcd.getImagenAntecedentes());
                return jasperBean.pdfGeneradoExitosamente();
            } else {
                lanzarMensajeAdvetencia("No es posible encontrar el archivo vinculado. "
                        + "La ruta del archivo no existe");
            }
        } else {
            lanzarMensajeAdvetencia("El registro no tiene un antecendente vinculado");
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Recursos" defaultstate="collapsed">
    // <editor-fold desc="Notas Jasper" defaultstate="collapsed">
    public String obtenerParametroNotasJasperRcn(Rcn rcn) {
        List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
        return obtenerParametroNotasJasper(notas);
    }

    public String obtenerParametroNotasJasperRcd(Rcd rcd) {
        List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
        return obtenerParametroNotasJasper(notas);
    }

    public String obtenerParametroNotasJasperRcm(Rcm rcm) {
        List<Notas> notas = NotaParser.stringToNotas(rcm.getNotas());
        return obtenerParametroNotasJasper(notas);
    }

    public String obtenerParametroNotasJasper(List<Notas> notas) {
        if (notas != null) {
            String idioma = (String) getFromSession("language");
            if (idioma == null || idioma.isEmpty()) {
                idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
            }
            Locale currentLocale = new Locale(idioma);
            ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            Map<String, String> aReemplazar = new HashMap<String, String>();
            aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            return notasString;
        }
        return "";
    }
    // </editor-fold>

    // <editor-fold desc="Obtener FechaInvalidaDataModel" defaultstate="collapsed">
    public FechaInvalidaDataModel obtenerFechaInvalidaDataModel(Date fecha) {
        FechaInvalidaDataModel fechaInvalidaDataModel = new FechaInvalidaDataModel();
        fechaInvalidaDataModel.setFechaDate(fecha);
        fechaInvalidaDataModel.setFechaString(obtenerFechaFormateada(fecha));
        return fechaInvalidaDataModel;
    }
    // </editor-fold> 

    // <editor-fold desc="Obtener Oficina Usuario Logueado" defaultstate="collapsed">
    public Oficina obtenerOficinaUsuarioLogueado() {
        String namedQuery = "UsuarioEntidad.findByLogin";
        String[] parametros = {"LOGIN"};
        Object[] valores = {getUserLogin()};
        List<UsuarioEntidad> usuariosEntidadList = facadeUsuarioEntidad.findEntities(namedQuery, parametros, valores);
        if (usuariosEntidadList != null && !usuariosEntidadList.isEmpty()) {
            UsuarioEntidad usuarioEntidadEncontrado = usuariosEntidadList.get(0);
            String namedQuery2 = "Oficina.findByCodOficina";
            String[] parametros2 = {"codOficina"};
            Object[] valores2 = {usuarioEntidadEncontrado.getCodEntidad()};
            List<Oficina> oficinaList = facadeOficina.findQuery(namedQuery2, parametros2, valores2);
            if (oficinaList != null && !oficinaList.isEmpty()) {
                Oficina oficinaEncontrada = oficinaList.get(0);
                return oficinaEncontrada;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Usuario Logueado" defaultstate="collapsed">
    /**
     * Obtiene el userLogin en sesión
     *
     * @return El usuario
     */
    protected String getUserLogin() {
        String ret;
        ret = (String) this.getFromSession("login");
        return ret;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Ip Usuario Logueado" defaultstate="collapsed">
    /**
     * Obtiene la ip del cliente
     *
     * @return La ip del cliente
     */
    protected String getIpClient() {
        return ((HttpServletRequest) FacesContext.getCurrentInstance().
                getExternalContext().getRequest()).getRemoteAddr();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Objeto de Sesion" defaultstate="collapsed">
    /**
     * Obtiene un objeto en sesión
     *
     * @param nameOnSession Objeto en sesión a retornar
     * @return Objeto de sesión
     */
    private Object getFromSession(String nameOnSession) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        return sessionMap.get(nameOnSession);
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
        return null;
    }

    public String obtenerFechaFormateadaHora(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensajes" defaultstate="collapsed">
    public void lanzarMensajeInformacion(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Informacion", mensaje));
    }

    public void lanzarMensajeAdvetencia(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Adverticia", mensaje));
    }
    // </editor-fold>

    // <editor-fold desc="Random Boolean" defaultstate="collapsed">
    public boolean getRandomBoolean() {
        Random random = new Random();
        return random.nextBoolean();
    }
    // </editor-fold>    
    // </editor-fold>

    // <editor-fold desc="Getters y Setters" defaultstate="collapsed">
    public List<RcXDataModel> getRcxList() {
        return rcxList;
    }

    public void setRcxList(List<RcXDataModel> rcxList) {
        this.rcxList = rcxList;
    }

    public List<RcXDataModel> getRcxSeleccionadosList() {
        return rcxSeleccionadosList;
    }

    public void setRcxSeleccionadosList(List<RcXDataModel> rcxSeleccionadosList) {
        this.rcxSeleccionadosList = rcxSeleccionadosList;
    }

    public Firmahuelladigital getFirmahuelladigital() {
        return firmahuelladigital;
    }

    public void setFirmahuelladigital(Firmahuelladigital firmahuelladigital) {
        this.firmahuelladigital = firmahuelladigital;
    }

    public Firmahuellaimplicados getFirmaHuellaImplicados() {
        return firmaHuellaImplicados;
    }

    public void setFirmaHuellaImplicados(Firmahuellaimplicados firmaHuellaImplicados) {
        this.firmaHuellaImplicados = firmaHuellaImplicados;
    }

    public boolean isRenderedPanelSeleccionarRegistros() {
        return renderedPanelSeleccionarRegistros;
    }

    public void setRenderedPanelSeleccionarRegistros(boolean renderedPanelSeleccionarRegistros) {
        this.renderedPanelSeleccionarRegistros = renderedPanelSeleccionarRegistros;
    }

    public boolean isRenderedPanelAgregarFirmaDigital() {
        return renderedPanelAgregarFirmaDigital;
    }

    public void setRenderedPanelAgregarFirmaDigital(boolean renderedPanelAgregarFirmaDigital) {
        this.renderedPanelAgregarFirmaDigital = renderedPanelAgregarFirmaDigital;
    }

    public boolean isRenderedPanelVisualizarPDF() {
        return renderedPanelVisualizarPDF;
    }

    public void setRenderedPanelVisualizarPDF(boolean renderedPanelVisualizarPDF) {
        this.renderedPanelVisualizarPDF = renderedPanelVisualizarPDF;
    }

    public boolean isRenderedPanelVisualizarAntecedente() {
        return renderedPanelVisualizarAntecedente;
    }

    public void setRenderedPanelVisualizarAntecedente(boolean renderedPanelVisualizarAntecedente) {
        this.renderedPanelVisualizarAntecedente = renderedPanelVisualizarAntecedente;
    }

    public boolean isRenderedPanelResultado() {
        return renderedPanelResultado;
    }

    public void setRenderedPanelResultado(boolean renderedPanelResultado) {
        this.renderedPanelResultado = renderedPanelResultado;
    }

    public String getItPasswordKeyStore() {
        return itPasswordKeyStore;
    }

    public void setItPasswordKeyStore(String itPasswordKeyStore) {
        this.itPasswordKeyStore = itPasswordKeyStore;
    }

    public String getItAliasKeyStore() {
        return itAliasKeyStore;
    }

    public void setItAliasKeyStore(String itAliasKeyStore) {
        this.itAliasKeyStore = itAliasKeyStore;
    }

    public SerialRcxDigitalBean getSerialRcxDigitalBean() {
        return serialRcxDigitalBean;
    }

    public void setSerialRcxDigitalBean(SerialRcxDigitalBean serialRcxDigitalBean) {
        this.serialRcxDigitalBean = serialRcxDigitalBean;
    }

    public JasperBean getJasperBean() {
        return jasperBean;
    }

    public void setJasperBean(JasperBean jasperBean) {
        this.jasperBean = jasperBean;
    }

    public ImagenesBean getImagenesBean() {
        return imagenesBean;
    }

    public void setImagenesBean(ImagenesBean imagenesBean) {
        this.imagenesBean = imagenesBean;
    }

    public FirmarPDFBean getFirmarPDFBean() {
        return firmarPDFBean;
    }

    public void setFirmarPDFBean(FirmarPDFBean firmarPDFBean) {
        this.firmarPDFBean = firmarPDFBean;
    }

    public ImagenesBeanLibroVarios getImagenesBeanLibroVarios() {
        return imagenesBeanLibroVarios;
    }

    public void setImagenesBeanLibroVarios(ImagenesBeanLibroVarios imagenesBeanLibroVarios) {
        this.imagenesBeanLibroVarios = imagenesBeanLibroVarios;
    }

    public boolean isExistenRegListosParaFirmar() {
        return existenRegListosParaFirmar;
    }

    public void setExistenRegListosParaFirmar(boolean existenRegListosParaFirmar) {
        this.existenRegListosParaFirmar = existenRegListosParaFirmar;
    }

    public StringBuilder getSbResultadoFirma() {
        return sbResultadoFirma;
    }

    public void setSbResultadoFirma(StringBuilder sbResultadoFirma) {
        this.sbResultadoFirma = sbResultadoFirma;
    }
    // </editor-fold>
}
