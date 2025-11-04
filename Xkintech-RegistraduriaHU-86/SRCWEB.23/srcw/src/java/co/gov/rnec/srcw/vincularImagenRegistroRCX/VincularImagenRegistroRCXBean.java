/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.vincularImagenRegistroRCX;

import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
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
import org.apache.commons.io.IOUtils;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.UploadedFile;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuarioLogueado usuarioLogueado} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimino el metodo {@code obtenerOficinaUsuarioLogueado}</li>
 * </ul>
 * <p>José Polo - 24/10/2018</p>
 * 
 * @author CamiloR
 */
@ManagedBean
@ViewScoped
public class VincularImagenRegistroRCXBean {

    private final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
    private final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    private final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    private final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");
    private final String FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    private final String FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    private final String RUTA_ARCHIVOS_ANTECEDENTES = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES");

    private String nombrePdfRcxSeleccionado;
    private UploadedFile pdfUploadedFileRcx;
    private byte[] pdfByte;
    private List<RcXDataModel> rcxList;
    private RcXDataModel rcxSeleccionado;
    private SgrUsuario usuarioLogueado;
    private Oficina oficinaUsuarioLogueado;

    private JpaGenericController<Rcn> facadeRcn;
    private JpaGenericController<Rcd> facadeRcd;
    private JpaGenericController<Rcm> facadeRcm;

    private boolean renderedPanelVisualizarPDF;
    private boolean renderedPanelVisualizarPDFconsultar;
    private boolean banderaVincularYconsultar;
    private boolean banderaConsultar;
    private boolean disabledBotonActualizar;
    private boolean disabledFileUpload;
    private boolean existeAntecedenteApp;

    public InputStream inputStreamPDFSeleccionado;
    public File archivoPdfAGenerar;

    @ManagedProperty(value = "#{jasperBean}")
    private JasperBean jasperBean;

    // <editor-fold desc="Inicializar" defaultstate="collapsed">
    /**
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    @PostConstruct
    public void inicializarBean() {
        facadeRcn = new JpaGenericController<>(Rcn.class);
        facadeRcd = new JpaGenericController<>(Rcd.class);
        facadeRcm = new JpaGenericController<>(Rcm.class);
        usuarioLogueado = (SgrUsuario)FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        disabledBotonActualizar = true;
        existeAntecedenteApp = false;
        oficinaUsuarioLogueado = usuarioLogueado.getIdOficina();
        verificarCargoUsuarioLogueado();
    }
     // </editor-fold>

        // <editor-fold desc="Llena Registro con Hospitales" defaultstate="collapsed">
    public void llenarListaRegistrosRCXHospital() {
        List<Rcn> listaRcn = obtenerRegistroEstadoProcesoRCNHospi();
        List<Rcd> listaRcd = obtenerRegistroEstadoProcesoRCDHospi();
        rcxList = new ArrayList<RcXDataModel>();
        for (Rcn rcn : listaRcn) {
            RcXDataModel rcx = new RcXDataModel(rcn);
            rcxList.add(rcx);
        }
        for (Rcd rcd : listaRcd) {
            RcXDataModel rcx = new RcXDataModel(rcd);
            rcxList.add(rcx);
        }
        if (rcxList.isEmpty()) {
            disabledFileUpload = true;
        } else {
            disabledFileUpload = rcxSeleccionado == null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Llena Registro con Funcionarios" defaultstate="collapsed">
    public void llenarListaRegistrosRCXFuncionario() {
        List<Rcn> listaRcn = obtenerRegistroEstadoProcesoRCNFuncionario();
        List<Rcd> listaRcd = obtenerRegistroEstadoProcesoRCDFuncionario();
        List<Rcm> listaRcm = obtenerRegistroEstadoProcesoRCMFuncionario();
        rcxList = new ArrayList<RcXDataModel>();
        for (Rcn rcn : listaRcn) {
            RcXDataModel rcx = new RcXDataModel(rcn);
            rcxList.add(rcx);
        }
        for (Rcd rcd : listaRcd) {
            RcXDataModel rcx = new RcXDataModel(rcd);
            rcxList.add(rcx);
        }
        for (Rcm rcm : listaRcm) {
            RcXDataModel rcx = new RcXDataModel(rcm);
            rcxList.add(rcx);
        }
        if (rcxList.isEmpty()) {
            disabledFileUpload = true;
        } else {
            disabledFileUpload = rcxSeleccionado == null;
        }
    }
     // </editor-fold>

    // <editor-fold desc="On RowselectRCX" defaultstate="collapsed">
    /**
     * Verificar si ya existe un documento antecedente cargado en el sistema y
     * presentar mensaje de validación
     * 
     * Leonardo Herrera Rojas - 21-08-2019
     *
     * @param event
     */
    public void onRowSelectRcx(SelectEvent event) {
        existeAntecedenteApp = false;
        rcxSeleccionado = (RcXDataModel) event.getObject();
        disabledFileUpload = rcxSeleccionado == null;
        if (rcxSeleccionado.getRcn() != null) {
            Rcn registro = rcxSeleccionado.getRcn();
            if (registro.getImagenAntecedentes() != null &&
                    !registro.getImagenAntecedentes().isEmpty() &&
                    registro.getOrigenAntecedente() != null &&
                    registro.getOrigenAntecedente() == 1) {
                existeAntecedenteApp = true;
            }
        }
        
        if (rcxSeleccionado.getRcm() != null) {
            Rcm registro = rcxSeleccionado.getRcm();
            if (registro.getImagenAntecedentes() != null &&
                    !registro.getImagenAntecedentes().isEmpty() &&
                    registro.getOrigenAntecedente() != null &&
                    registro.getOrigenAntecedente() == 1) {
                existeAntecedenteApp = true;
            }
        }
        
        if (rcxSeleccionado.getRcd() != null) {
            Rcd registro = rcxSeleccionado.getRcd();
            if (registro.getImagenAntecedentes() != null &&
                    !registro.getImagenAntecedentes().isEmpty() &&
                    registro.getOrigenAntecedente() != null &&
                    registro.getOrigenAntecedente() == 1) {
                existeAntecedenteApp = true;
            }
        }
        
    }

    public void onRowUnselectRcx(UnselectEvent event) {
        rcxSeleccionado = null;
        disabledFileUpload = rcxSeleccionado == null;
    }
  // </editor-fold>

    // <editor-fold desc="Cargar PDF" defaultstate="collapsed">
    public void cargarPDFRcx(FileUploadEvent event) {
        if (rcxSeleccionado != null) {
            pdfUploadedFileRcx = event.getFile();
            if (pdfUploadedFileRcx != null) {
                try {
                    pdfByte = IOUtils.toByteArray(pdfUploadedFileRcx.getInputstream());
                    String fechaInscripcionSeleccionado = obtenerFechaFormateada(
                            rcxSeleccionado.getFechaInscripcion());
                    String rutaCarpetaTipoRegistro = obtenerRutaOficinaTipoRegistro(
                            RUTA_ARCHIVOS_ANTECEDENTES, 
                            rcxSeleccionado.getOficina().getCodOficina(), 
                            rcxSeleccionado.getTipoRegistro());
                    nombrePdfRcxSeleccionado = rcxSeleccionado.getId() + "_" + fechaInscripcionSeleccionado;
                    verificarSiArchivoPDFYaExiste(pdfByte, rutaCarpetaTipoRegistro, nombrePdfRcxSeleccionado);
                } catch (IOException ex) {
                    Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
                }
            } else {
                lanzarMensajeAdvetencia("Debe seleccionar un archivo PDF");
            }
        } else {
            lanzarMensajeAdvetencia("Debe seleccionar por lo menos un registro RCX");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar en carpeta" defaultstate="collapsed">
    private void verificarSiArchivoPDFYaExiste(byte[] bytePdf, String rutaCarpeta, String nombrePdfAGenerar) {
        inputStreamPDFSeleccionado = new ByteArrayInputStream(bytePdf);
        File carpetaArchivosAntecedentesRCX = new File(rutaCarpeta);//Crea la Carpeta Raiz
        if (carpetaArchivosAntecedentesRCX.exists()) {
            archivoPdfAGenerar = new File(rutaCarpeta + nombrePdfAGenerar + ".pdf");
            //Si el archivo ya existe...
            if (archivoPdfAGenerar.exists()) {
                lanzarMensajeAdvetencia("EL archivo ya existe");
                abrirDialogoVincularAntecedente();
            } else { //Si el archivo no existe...
                guardarArchivoPDFYAsociarloARcx();
            }
        } else {
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta de la propiedad RUTA_ARCHIVOS_ANTECEDENTES: {0}", rutaCarpeta);
            lanzarMensajeInformacion("No se encontro la ruta de la propiedad RUTA_ARCHIVOS_ANTECEDENTES");
        }
    }
    // </editor-fold>

    /**
     * Abrir el dialogo vincular antecedente
     */
    public void abrirDialogoVincularAntecedente() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgVincularAntecedente').show();");
    }

    /**
     * Abrir el dialogo vincular antecedente
     */
    public void cerrarDialogoVincularAntecedente() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgVincularAntecedente').hide();");
    }
    
    public void cerrarDialogoActualizarAntecedente(Boolean remplazar) {
        disabledFileUpload = !remplazar;
        existeAntecedenteApp = false;
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgActualizarAntecedente').hide();");
        String fechaAntecedente = "";
        if (rcxSeleccionado.getRcn() != null) {
            Rcn registro = rcxSeleccionado.getRcn();
            fechaAntecedente = DateOperations.getFechaFormateada(registro.getFechaVinculacionAntecedentes(), "dd/MM/yyyy");
        }
        if (rcxSeleccionado.getRcm() != null) {
            Rcm registro = rcxSeleccionado.getRcm();
            fechaAntecedente = DateOperations.getFechaFormateada(registro.getFechaVinculacionAntecedentes(), "dd/MM/yyyy");
        }
        if (rcxSeleccionado.getRcd() != null) {
            Rcd registro = rcxSeleccionado.getRcd();
            fechaAntecedente = DateOperations.getFechaFormateada(registro.getFechaVinculacionAntecedentes(), "dd/MM/yyyy");
        }
        lanzarMensajeAdvetencia("Ya se vinculó un documento antecedente mediante el aplicativo SRCW App cliente. Fecha de Vinculación: " + fechaAntecedente);
    }

    public void guardarArchivoPDFYAsociarloARcx() {
        if (inputStreamPDFSeleccionado != null) {
            if (archivoPdfAGenerar != null) {
                //Guardar el archivo en el disco duro
                boolean archivoGuardado = guardarArchivoPdfEnDiscoDuro(
                        inputStreamPDFSeleccionado, archivoPdfAGenerar);
                //Si el archivo se guardo de forma correcta...
                if (archivoGuardado) {
                    //Asociar el archivo guardado al RCX
                    asociarArchivoPdfARcx();
                } else {
                    lanzarMensajeAdvetencia("El archivo PDF no pudo ser guardado");
                }
            }
        } else {
            lanzarMensajeAdvetencia("Debe seleccionar un archivo PDF");
        }
    }

    private boolean guardarArchivoPdfEnDiscoDuro(InputStream inputStreamPDFAGuardar, File archivoPdfAGuardar) {
        try {
            //Guardarlo en el disco duro
            OutputStream outputStreamPdfGenerado = new FileOutputStream(archivoPdfAGuardar); // Crea el Archivo
            IOUtils.copy(inputStreamPDFAGuardar, outputStreamPdfGenerado);
            outputStreamPdfGenerado.close();
            return true;
        } catch (FileNotFoundException ex) {
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE,
                    "No se encontro la ruta {0}", archivoPdfAGuardar.getAbsoluteFile());
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    private void asociarArchivoPdfARcx() {
        //Asociar el archivo almacenado al RCX
        if (rcxSeleccionado.getRcn() != null) {
            guardarPdfBDRcn();
        }
        if (rcxSeleccionado.getRcd() != null) {
            guardarPdfBDRcd();
        }
        if (rcxSeleccionado.getRcm() != null) {
            guardarPdfBDRcm();
        }
    }

    // <editor-fold desc="Guardar RCN" defaultstate="collapsed">
    private void guardarPdfBDRcn() {
        if (nombrePdfRcxSeleccionado != null) {
            rcxSeleccionado.getRcn().setImagenAntecedentes(nombrePdfRcxSeleccionado + ".pdf");
            rcxSeleccionado.getRcn().setFechaVinculacionAntecedentes(Calendar.getInstance().getTime());
            rcxSeleccionado.getRcn().setUsuarioVinculacionAntecedentes(getUserLogin());
            rcxSeleccionado.getRcn().setOrigenAntecedente(2);
            try {
                facadeRcn.edit(rcxSeleccionado.getRcn());
                lanzarMensajeInformacion("El archivo quedo asociado correctamente con el registro seleccionado");
            } catch (Exception ex) {
                Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            lanzarMensajeAdvetencia("Debe elegir y cargar un PDF para el registro seleccionado");
        }
    }
    // </editor-fold>    
    
    // <editor-fold desc="Guardar RCM" defaultstate="collapsed">
    private void guardarPdfBDRcm() {
        if (nombrePdfRcxSeleccionado != null) {
            rcxSeleccionado.getRcm().setImagenAntecedentes(nombrePdfRcxSeleccionado + ".pdf");
            rcxSeleccionado.getRcm().setFechaVinculacionAntecedentes(Calendar.getInstance().getTime());
            rcxSeleccionado.getRcm().setUsuarioVinculacionAntecedentes(getUserLogin());
            rcxSeleccionado.getRcm().setOrigenAntecedente(2);
            try {
                facadeRcm.edit(rcxSeleccionado.getRcm());
                lanzarMensajeInformacion("El archivo quedo asociado correctamente con el registro seleccionado");
            } catch (Exception ex) {
                Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            lanzarMensajeAdvetencia("Debe elegir y cargar un PDF para el registro seleccionado");
        }
    }
    // </editor-fold> 

    // <editor-fold desc="Guardar RCD" defaultstate="collapsed">
    private void guardarPdfBDRcd() {
        if (nombrePdfRcxSeleccionado != null) {
            rcxSeleccionado.getRcd().setImagenAntecedentes(nombrePdfRcxSeleccionado + ".pdf");
            rcxSeleccionado.getRcd().setFechaVinculacionAntecedentes(Calendar.getInstance().getTime());
            rcxSeleccionado.getRcd().setUsuarioVinculacionAntecedentes(getUserLogin());
            rcxSeleccionado.getRcd().setOrigenAntecedente(2);
            try {
                facadeRcd.edit(rcxSeleccionado.getRcd());
                lanzarMensajeInformacion("El archivo quedo asociado correctamente con el registro seleccionado");
            } catch (Exception ex) {
                Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            lanzarMensajeAdvetencia("Debe elegir y cargar un PDF para el registro seleccionado");
        }
    }
   // </editor-fold>

    // <editor-fold desc="Actualizar RCX" defaultstate="collapsed">
    public void listenerBtActualizarRegistroRcx() {
        if (rcxSeleccionado.getRcn() != null) {
            guardarPdfBDRcn();
        }
        if (rcxSeleccionado.getRcd() != null) {
            guardarPdfBDRcd();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Visualizar RCX" defaultstate="collapsed">
    public void listenerBtVisualizarPDFRcx(RcXDataModel rcxAVisualizar) {
        if (rcxAVisualizar != null) {
            if (rcxAVisualizar.getRcn() != null) {
                boolean pdfRcnGenerado = generarPdfRcn(rcxAVisualizar.getRcn());
                if (pdfRcnGenerado) {
                    irAVisualizarPDF();
                }
            }
            if (rcxAVisualizar.getRcd() != null) {
                boolean pdfRcdGenerado = generarPdfRcd(rcxAVisualizar.getRcd());
                if (pdfRcdGenerado) {
                    irAVisualizarPDF();
                }
            }
            if (rcxAVisualizar.getRcm() != null) {
                boolean pdfRcdGenerado = generarPdfRcm(rcxAVisualizar.getRcm());
                if (pdfRcdGenerado) {
                    irAVisualizarPDF();
                }
            }
        } else {
            lanzarMensajeInformacion("Debe seleccionar un registro");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Generar PDF RCN" defaultstate="collapsed">    
    private boolean generarPdfRcn(Rcn rcn) {
        if (rcn.getImagenAntecedentes() != null) {
            String rutaOficinaTipoRegistro = obtenerRutaOficinaTipoRegistro(RUTA_ARCHIVOS_ANTECEDENTES, rcn.getCodOficina().getCodOficina(), "RCN");
            File archivoImagenAntecedentes = new File(rutaOficinaTipoRegistro + rcn.getImagenAntecedentes());
            if (archivoImagenAntecedentes.exists()) {
                jasperBean.generarPDFParaVisualizar(rutaOficinaTipoRegistro + rcn.getImagenAntecedentes());
                return jasperBean.pdfGeneradoExitosamente();
            } else {
                lanzarMensajeAdvetencia("No es posible encontrar el archivo vinculado. "
                        + "La ruta del archivo no existe");
            }
        } else {
            lanzarMensajeAdvetencia("El registro no tiene un antecedente vinculado");
        }
        return false;
    }
     // </editor-fold>    

    // <editor-fold desc="Generar PDF RCD" defaultstate="collapsed">    
    private boolean generarPdfRcd(Rcd rcd) {
        if (rcd.getImagenAntecedentes() != null) {
            String rutaOficinaTipoRegistro = obtenerRutaOficinaTipoRegistro(RUTA_ARCHIVOS_ANTECEDENTES, rcd.getCodOficinaRCD().getCodOficina(), "RCD");
            File archivoImagenAntecedentes = new File(rutaOficinaTipoRegistro + rcd.getImagenAntecedentes());
            if (archivoImagenAntecedentes.exists()) {
                jasperBean.generarPDFParaVisualizar(rutaOficinaTipoRegistro + rcd.getImagenAntecedentes());
                return jasperBean.pdfGeneradoExitosamente();
            } else {
                lanzarMensajeAdvetencia("No es posible encontrar el archivo vinculado. "
                        + "La ruta del archivo no existe");
            }
        } else {
            lanzarMensajeAdvetencia("El registro no tiene un antecedente vinculado");
        }
        return false;
    }
     // </editor-fold>

        // <editor-fold desc="Generar PDF RCM" defaultstate="collapsed">    
    private boolean generarPdfRcm(Rcm rcm) {
        if (rcm.getImagenAntecedentes() != null) {
            String rutaOficinaTipoRegistro = obtenerRutaOficinaTipoRegistro(RUTA_ARCHIVOS_ANTECEDENTES, rcm.getCodOficinaRCM().getCodOficina(), "RCM");
            File archivoImagenAntecedentes = new File(rutaOficinaTipoRegistro + rcm.getImagenAntecedentes());
            if (archivoImagenAntecedentes.exists()) {
                jasperBean.generarPDFParaVisualizar(rutaOficinaTipoRegistro + rcm.getImagenAntecedentes());
                return jasperBean.pdfGeneradoExitosamente();
            } else {
                lanzarMensajeAdvetencia("No es posible encontrar el archivo vinculado. "
                        + "La ruta del archivo no existe");
            }
        } else {
            lanzarMensajeAdvetencia("El registro no tiene un antecedente vinculado");
        }
        return false;
    }
     // </editor-fold>
    
    // <editor-fold desc="Obtener Registros de Estado Procesos Hospital" defaultstate="collapsed">
    private List<Rcn> obtenerRegistroEstadoProcesoRCNHospi() {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_BORRADOR_IMPRESO);
        estadosProceso.add(ESTADO_GRABADO);
        List<String> tipoEvento = new ArrayList<String>();
        tipoEvento.add(TIPO_EVENTO_INSCRIPCION);
        tipoEvento.add(TIPO_EVENTO_REEMPLAZO_SERIAL);
        String namedQuery = "Rcn.findByEstadosProcesoHosp";
        String[] parametros = {"codOficina", "estadoProceso", "tipoEvento"};
        Object[] valores = {oficinaUsuarioLogueado.getCodOficina(), estadosProceso, tipoEvento};
        return facadeRcn.findQuery(namedQuery, parametros, valores);
    }

    private List<Rcd> obtenerRegistroEstadoProcesoRCDHospi() {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_BORRADOR_IMPRESO);
        estadosProceso.add(ESTADO_GRABADO);
        List<String> tipoEvento = new ArrayList<String>();
        tipoEvento.add(TIPO_EVENTO_INSCRIPCION);
        tipoEvento.add(TIPO_EVENTO_REEMPLAZO_SERIAL);
        String namedQuery = "Rcd.findByEstadosProcesoHospi";
        String[] parametros = {"codOficinaRCD", "estadoProceso", "tipoEvento"};
        Object[] valores = {oficinaUsuarioLogueado.getCodOficina(), estadosProceso, tipoEvento};
        return facadeRcd.findQuery(namedQuery, parametros, valores);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Registros de Estado Procesos Funcionario" defaultstate="collapsed">
    private List<Rcn> obtenerRegistroEstadoProcesoRCNFuncionario() {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_BORRADOR_IMPRESO);
        List<String> tipoEvento = new ArrayList<String>();
        tipoEvento.add(TIPO_EVENTO_INSCRIPCION);
        tipoEvento.add(TIPO_EVENTO_REEMPLAZO_SERIAL);
        String namedQuery = "Rcn.findByEstadosProcesoFun";
        String[] parametros = {"codOficinaA", "estadoProceso", "tipoEvento"};
        Object[] valores = {oficinaUsuarioLogueado.getCodOficina(), estadosProceso, tipoEvento};
        return facadeRcn.findQuery(namedQuery, parametros, valores);
    }

    private List<Rcd> obtenerRegistroEstadoProcesoRCDFuncionario() {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_BORRADOR_IMPRESO);
        List<String> tipoEvento = new ArrayList<String>();
        tipoEvento.add(TIPO_EVENTO_INSCRIPCION);
        tipoEvento.add(TIPO_EVENTO_REEMPLAZO_SERIAL);
        String namedQuery = "Rcd.findByEstadosProcesoFun";
        String[] parametros = {"codOficinaRCD", "estadoProceso", "tipoEvento"};
        Object[] valores = {oficinaUsuarioLogueado.getCodOficina(), estadosProceso, tipoEvento};
        return facadeRcd.findQuery(namedQuery, parametros, valores);
    }
    
    /**
     * Obtener los registros civiles de matrimonio para el perfil de funcionario 
     * 
     * Leoardo Herrera Rojas - 21-08-2019
     * 
     * @return Lista de registros RCM
     */
    private List<Rcm> obtenerRegistroEstadoProcesoRCMFuncionario() {
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(ESTADO_BORRADOR_IMPRESO);
        List<String> tipoEvento = new ArrayList<String>();
        tipoEvento.add(TIPO_EVENTO_INSCRIPCION);
        tipoEvento.add(TIPO_EVENTO_REEMPLAZO_SERIAL);
        String namedQuery = "Rcm.findByEstadosProcesoFun";
        String[] parametros = {"codOficinaRCM", "estadoProceso", "tipoEvento"};
        Object[] valores = {oficinaUsuarioLogueado.getCodOficina(), estadosProceso, tipoEvento};
        return facadeRcm.findQuery(namedQuery, parametros, valores);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener ruta de la carpeta" defaultstate="collapsed">
    public String obtenerRutaArchivo() {
        File carpetaFirmaHuella = new File(RUTA_ARCHIVOS_ANTECEDENTES);
        if (carpetaFirmaHuella.exists()) {
            String rutaArchivoDat = RUTA_ARCHIVOS_ANTECEDENTES;
            // lanzarMensajeInformacion("la ruta es " + rutaArchivoDat);

            return rutaArchivoDat;
        } else {
            lanzarMensajeAdvetencia("No es posible guardar . La ruta para almacenar imagenes no existe");
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_ARCHIVOS_ANTECEDENTES);
        }
        return null;
    }
    // </editor-fold>   

    // <editor-fold desc="Verificar Cargo Usuario Logueado" defaultstate="collapsed">
    /**
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo.</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    public void verificarCargoUsuarioLogueado() {
        String perfil = "";
        Long itemid = Long.valueOf((String) FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap().get("item"));
        for(SgrRolesSistema rol : usuarioLogueado.getIdGrupo().getSgrRolesSistemaList()){
            if(rol.getIdOpcionMenu() != null){
                if(Objects.equals(rol.getIdOpcionMenu().getId(), itemid)){
                    perfil = rol.getIdPerfil1() != null ? String.valueOf(rol.getIdPerfil1().getId()):"";
                    break;
                }
            }
        }
        if (perfil.equals(FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            iniciaHospitalYFuncionario();
            llenarListaRegistrosRCXHospital();
        } else if (perfil.equals(FUNCIONARIOS_RCX)) {
            iniciaHospitalYFuncionario();
            llenarListaRegistrosRCXFuncionario();
        } else {
            lanzarMensajeAdvetencia("El usuario no tiene permisos");
        }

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

    // <editor-fold desc="Banderas" defaultstate="collapsed">
    public void terminar() {
        banderaConsultar = false;
        banderaVincularYconsultar = false;
        renderedPanelVisualizarPDF = false;
        renderedPanelVisualizarPDFconsultar = false;
    }

    public void iniciaHospitalYFuncionario() {
        banderaVincularYconsultar = true;
        renderedPanelVisualizarPDF = false;
        banderaConsultar = false;
        renderedPanelVisualizarPDFconsultar = false;
    }

    public void irAVisualizarPDF() {
        terminar();
        renderedPanelVisualizarPDF = true;
    }

    public void irAVisualizarPDFconsultar() {
        terminar();
        renderedPanelVisualizarPDF = true;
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

    // <editor-fold desc="Notas Jasper" defaultstate="collapsed">
    public String obtenerParametroNotasJasperRcn(Rcn rcn) {
        List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
        return obtenerParametroNotasJasper(notas);
    }

    public String obtenerParametroNotasJasperRcd(Rcd rcd) {
        List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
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

    // <editor-fold desc="Obtener Ruta Oficina Tipo Registro" defaultstate="collapsed">
    /**
     * Crea las subcarpetas de la oficina y el tipo de registro en la ruta
     * especificada
     *
     * @param rutaRaiz La ruta donde se crearan las subcarpetas
     * @param codOficina El codigo de la oficina de la subcarpeta a crear
     * @param tipoRegistro El tipo de registro de la subcarpeta a crear
     * @return La ruta completa de las subcarpetas segun el codigo de oficina y
     * el tipo de registro
     */
    private String obtenerRutaOficinaTipoRegistro(String rutaRaiz, String codOficina, String tipoRegistro) {
        File carpetaPdfFirmado = new File(rutaRaiz);
        if (carpetaPdfFirmado.exists()) {
            String rutaOficina = rutaRaiz + codOficina + File.separator;
            boolean carpetaOficinaCreada = crearCarpeta(rutaRaiz, codOficina);
            if (carpetaOficinaCreada) {
                String rutaTipoRegistro = rutaRaiz + codOficina + File.separator + tipoRegistro + File.separator;
                boolean carpetaTipoRegistroCreada = crearCarpeta(rutaRaiz + codOficina + File.separator, tipoRegistro);
                if (carpetaTipoRegistroCreada) {
                    return rutaTipoRegistro;
                } else {
                    Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.WARNING,
                            "No se encontro la ruta {0}", rutaTipoRegistro);
                }
            } else {
                Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.WARNING,
                        "No se encontro la ruta {0}", rutaOficina);
            }
        } else {
            Logger.getLogger(VincularImagenRegistroRCXBean.class.getName()).log(Level.WARNING,
                    "No se encontro la ruta {0}", rutaRaiz);
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Crea Carpeta" defaultstate="collapsed">
    private boolean crearCarpeta(String rutaRaiz, String nombreCarpeta) {
        boolean result = false;
        File carpetaOficina = new File(rutaRaiz + nombreCarpeta);
        if (!carpetaOficina.exists()) {
            System.out.println("creando carpeta: " + nombreCarpeta);
            try {
                carpetaOficina.mkdir();
                result = true;
            } catch (SecurityException se) {
                //handle it
            }
            if (result) {
                System.out.println("DIR created");
            }
        } else {
            result = true;
        }
        return result;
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
            DateFormat df = new SimpleDateFormat("yyyyMMdd");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="GET Y SET" defaultstate="collapsed">
    public SgrUsuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public void setUsuarioLogueado(SgrUsuario usuarioLogueado) {
        this.usuarioLogueado = usuarioLogueado;
    }

    public boolean isDisabledFileUpload() {
        return disabledFileUpload;
    }

    public void setDisabledFileUpload(boolean disabledFileUpload) {
        this.disabledFileUpload = disabledFileUpload;
    }

    public boolean isBanderaVincularYconsultar() {
        return banderaVincularYconsultar;
    }

    public void setBanderaVincularYconsultar(boolean banderaVincularYconsultar) {
        this.banderaVincularYconsultar = banderaVincularYconsultar;
    }

    public boolean isBanderaConsultar() {
        return banderaConsultar;
    }

    public void setBanderaConsultar(boolean banderaConsultar) {
        this.banderaConsultar = banderaConsultar;
    }

    public boolean isDisabledBotonActualizar() {
        return disabledBotonActualizar;
    }

    public void setDisabledBotonActualizar(boolean disabledBotonActualizar) {
        this.disabledBotonActualizar = disabledBotonActualizar;
    }

    public boolean isRenderedPanelVisualizarPDF() {
        return renderedPanelVisualizarPDF;
    }

    public void setRenderedPanelVisualizarPDF(boolean renderedPanelVisualizarPDF) {
        this.renderedPanelVisualizarPDF = renderedPanelVisualizarPDF;
    }

    public JasperBean getJasperBean() {
        return jasperBean;
    }

    public void setJasperBean(JasperBean jasperBean) {
        this.jasperBean = jasperBean;
    }

    public List<RcXDataModel> getRcxList() {
        return rcxList;
    }

    public void setRcxList(List<RcXDataModel> rcxList) {
        this.rcxList = rcxList;
    }

    public RcXDataModel getRcxSeleccionado() {
        return rcxSeleccionado;
    }

    public void setRcxSeleccionado(RcXDataModel rcxSeleccionado) {
        this.rcxSeleccionado = rcxSeleccionado;
    }

    public boolean isExisteAntecedenteApp() {
        return existeAntecedenteApp;
    }

    public void setExisteAntecedenteApp(boolean existeAntecedenteApp) {
        this.existeAntecedenteApp = existeAntecedenteApp;
    }
    
    public boolean isRenderedPanelVisualizarPDFconsultar() {
        return renderedPanelVisualizarPDFconsultar;
    }

    public void setRenderedPanelVisualizarPDFconsultar(boolean renderedPanelVisualizarPDFconsultar) {
        this.renderedPanelVisualizarPDFconsultar = renderedPanelVisualizarPDFconsultar;
    }

    // </editor-fold>
}
