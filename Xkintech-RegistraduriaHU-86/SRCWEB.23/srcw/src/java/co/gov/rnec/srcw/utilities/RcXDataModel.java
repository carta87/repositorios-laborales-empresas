/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Mediante esta clase se crea un modelo de datos para casos comunes de RcX con
 * el fin de emplearlos ante el requerimiento de campos que no se incluyen en
 * alguno de los RcX
 *
 * @author Sergio
 */
public class RcXDataModel implements Serializable, Comparable {

    private Rcm rcm;
    private Rcd rcd;
    private Rcn rcn;
    private Integer id;
    private TipoEventoRCx tipoEventoRCx;
    private String rutaExpedicion;
    private String rutaReemplazo;
    private String notas;
    private String notasIRG;
    private String serial;
    private Estados estadoProceso;
    private Date fechaInscripcion;
    private String fechaInscripcionINV;
    private String tipoRegistro;
    private String inscritoOContrayentes;
    private String documentoInscrito;
    private Oficina oficina;
    private String oficinaAutoriza;

    //Datos para firma digital
    private String observacionFirmaDigital;
    private Date fechaHoraObservacion;
    private Boolean habilitado = true;
    private String dificultadTecnica;
    private Date fechaHoraGrabacion;
    private Boolean firmasCompletas;

    /**
     * Instancia un nuevo objeto <code>RcXDataModel</code>
     *
     * @param rcx El Rcx que puede ser de clase <code>Rcm</code>,
     * <code>Rcn</code> o <code>Rcd</code>.
     * <br>
     * El constructor asigna el valor a la variable de acuerdo al tipo de objeto
     * enviado
     */
    public RcXDataModel(Object rcx) {
        if (rcx instanceof Rcm) {
            rcm = (Rcm) rcx;
            id = rcm.getIdRCM();
            tipoEventoRCx = rcm.getTipoEventoRCx();
            rutaExpedicion = "/srcw/postgrabarExpedicionRCM.xhtml";
            rutaReemplazo = "/srcw/postgrabarExpedicionRCM.xhtml";
            notas = rcm.getNotas();
            notasIRG = rcm.getNotasIRG();
            serial = rcm.getSerial();
            estadoProceso = rcm.getEstadoProceso();
            fechaInscripcion = rcm.getFechaInscripcion();
            fechaInscripcionINV = rcm.getFechaInscripcionINV();
            tipoRegistro = "RCM";
            inscritoOContrayentes = "";
            oficina = rcm.getCodOficinaRCM(); 
            oficinaAutoriza = rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getCodOficinaAutoriza() : "";
            inscritoOContrayentes += rcm.getPrimerNombreContrayente() != null ? rcm.getPrimerNombreContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getPrimerApellidoContrayente() != null ? rcm.getPrimerApellidoContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() + " " : " ";
            inscritoOContrayentes += " y ";
            inscritoOContrayentes += rcm.getPrimerNombreDeLaContrayente() != null ? rcm.getPrimerNombreDeLaContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getSegundoNombreDeLaContrayente() != null ? rcm.getSegundoNombreDeLaContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getPrimerApellidoDeLaContrayente() != null ? rcm.getPrimerApellidoDeLaContrayente() + " " : " ";
            inscritoOContrayentes += rcm.getSegundoApellidoDeLaContrayente() != null ? rcm.getSegundoApellidoDeLaContrayente() + " " : " ";
            
            
            documentoInscrito = "";
            if (rcm.getClaseDocContrayente() != null) {
                if (!rcm.getClaseDocContrayente().getClaseDoc().equals("SI")) {
                    documentoInscrito = rcm.getClaseDocContrayente().getClaseDoc();
                }
            }
            if (rcm.getNumDocContrayente() != null) {
                documentoInscrito +=  " " + rcm.getNumDocContrayente();
            }
            observacionFirmaDigital = rcm.getObservacionFirmaDigital();
            fechaHoraObservacion = rcm.getFechaHoraObservacion();
            fechaHoraGrabacion = rcm.getFechaYHoraGrabacion();
            
            firmasCompletas = false;

        }
        if (rcx instanceof Rcd) {
            rcd = (Rcd) rcx;
            id = rcd.getIdRCD();
            tipoEventoRCx = rcd.getTipoEventoRCx();
            rutaExpedicion = "/srcw/postGrabacionRCDExp.xhtml";
            rutaReemplazo = "/srcw/postGrabacionRCDRem.xhtml";
            notas = rcd.getNotas();
            notasIRG = rcd.getNotasIRG();
            serial = rcd.getSerial();
            estadoProceso = rcd.getEstadoProceso();
            fechaInscripcion = rcd.getFechaInscripcion();
            fechaInscripcionINV = rcd.getFechaInscripcionINV();
            tipoRegistro = "RCD";
            inscritoOContrayentes = "";
            oficina = rcd.getCodOficinaRCD();
            oficinaAutoriza = rcd.getCodOficinaAutorizaRCD() != null ? rcd.getCodOficinaAutorizaRCD().getCodOficina() : "";
            inscritoOContrayentes += rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() + " " : " ";
            inscritoOContrayentes += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() + " " : " ";
            inscritoOContrayentes += rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() + " " : " ";
            inscritoOContrayentes += rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() + " " : " ";
            documentoInscrito = "";
            if (rcd.getClaseDocIdentidadFallecido() != null ) {  
                if (!rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals("SI")) {
                    documentoInscrito = rcd.getClaseDocIdentidadFallecido().getClaseDoc();
                }
            }
            if (rcd.getNumDocIdentidadFallecido()!= null) {
                documentoInscrito +=  " " + rcd.getNumDocIdentidadFallecido();
            }
            observacionFirmaDigital = rcd.getObservacionFirmaDigital();
            fechaHoraObservacion = rcd.getFechaHoraObservacion();
            fechaHoraGrabacion = rcd.getFechaYHoraGrabacion();
            
            firmasCompletas = false;
        }
        if (rcx instanceof Rcn) {
            rcn = (Rcn) rcx;
            id = rcn.getIdRCN();
            tipoEventoRCx = rcn.getTipoEventoRCx();
            rutaExpedicion = "/srcw/postExpedicionRCN.xhtml";
            rutaReemplazo = "/srcw/postReemplazoRCN.xhtml";
            notas = rcn.getNotas();
            notasIRG = rcn.getNotasIRG();
            serial = rcn.getSerial();
            estadoProceso = rcn.getEstadoProceso();
            fechaInscripcion = rcn.getFechaInscripcion();
            fechaInscripcionINV = rcn.getFechaInscripcionINV();
            tipoRegistro = "RCN";
            inscritoOContrayentes = "";
            oficina = rcn.getCodOficina();
            oficinaAutoriza = rcn.getCodOficinaAutoriza() != null ? rcn.getCodOficinaAutoriza().getCodOficina() : "";
            inscritoOContrayentes += rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() + " " : " ";
            inscritoOContrayentes += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() + " " : " ";
            inscritoOContrayentes += rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() + " " : " ";
            inscritoOContrayentes += rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() + " " : " ";
            documentoInscrito = "";
            if (rcn.getClaseDocIdentidadInscrito()!= null ) { 
                if (!rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals("SI")) {
                    documentoInscrito = rcn.getClaseDocIdentidadInscrito().getClaseDoc();
                }
            }
            if (rcn.getNumeroDocIdentidadInscrito()!= null) {
                documentoInscrito +=  " " + rcn.getNumeroDocIdentidadInscrito();
            }
            observacionFirmaDigital = rcn.getObservacionFirmaDigital();
            fechaHoraObservacion = rcn.getFechaHoraObservacion();
            fechaHoraGrabacion = rcn.getFechaYHoraGrabacion();
            
            firmasCompletas = false;
        }
    }

    /**
     * Concatena un número de documento de tipo Registro Civil de Tomo y Folio
     *
     * @param tomo El número de tomo
     * @param folio EL número de folio
     * @param codigoOficina El código de oficina
     * @return El número concatenado de acuerdo al caso de uso (T:(número de
     * tomo), F:(número de folio), xxxxxx(código Oficina y Tipo de Registro))
     */
    public String concatenarDocumentoTomoFolioContrayenteRcm(String tomo, String folio, String codigoOficina) {
        StringBuilder sb = new StringBuilder();
        sb.append("T:").append(tomo).append(",");
        sb.append("F:").append(folio).append(",");
        sb.append(codigoOficina);
        return sb.toString();
    }

    /**
     * Coloca el número de documento cuando es tipo Registro Civil de Tomo y
     * Folio para el contrayente
     *
     * @param tomo El número de tomo
     * @param folio EL número de folio
     * @param codigoOficina El código de oficina
     */
    public void setNumeroDocumentoTipoTomoYFolioElContrayente(String tomo, String folio, String codigoOficina) {
        if (rcm != null) {
            rcm.setNumDocContrayente(concatenarDocumentoTomoFolioContrayenteRcm(tomo, folio, codigoOficina));
        }
    }

    /**
     * Coloca el número de documento cuando es tipo Registro Civil de Tomo y
     * Folio para la contrayente
     *
     * @param tomo El número de tomo
     * @param folio EL número de folio
     * @param codigoOficina El código de oficina
     */
    public void setNumeroDocumentoTipoTomoYFolioLaContrayente(String tomo, String folio, String codigoOficina) {
        if (rcm != null) {
            rcm.setNumDocDeLaContrayente(concatenarDocumentoTomoFolioContrayenteRcm(tomo, folio, codigoOficina));
        }
    }

    /**
     * Coloca el número de documento cuando es tipo Registro Civil de Tomo y
     * Folio para el denunciante
     *
     * @param tomo El número de tomo
     * @param folio EL número de folio
     * @param codigoOficina El código de oficina
     */
    public void setNumeroDocumentoTipoTomoYFolioElDenunciante(String tomo, String folio, String codigoOficina) {
        if (rcm != null) {
            rcm.setNumDocDeclarante(concatenarDocumentoTomoFolioContrayenteRcm(tomo, folio, codigoOficina));
        }
    }

    /**
     * Obtiene el número de Tomo y número de folio a partir del número de
     * documento cuando el tipo de documento es Registro Civil de Tomo y Folio
     *
     * @param numDoc El número de documento concatenado
     * @return Un <code>List</code> con los valores así:
     * <br>List[0] = Número de tomo
     * <br>List[0] = Número de folio
     */
    public List<String> getDocumentoTomoFolioContrayenteRcm(String numDoc) {
        List<String> numerosDocumentos = new ArrayList<String>();
        StringTokenizer st = new StringTokenizer(numDoc, ":");
        st.nextToken();
        numerosDocumentos.add(st.nextToken(",").replace(":", ""));
        st.nextToken(":");
        numerosDocumentos.add(st.nextToken(",").replace(":", ""));
        return numerosDocumentos;
    }

    //<editor-fold defaultstate="collapsed" desc="Accesores y mutadores">
    public Rcm getRcm() {
        if (rcm != null) {
            rcm.setNotas(notas);
            rcm.setNotasIRG(notasIRG);
            rcm.setSerial(serial);
            rcm.setTipoEventoRCx(tipoEventoRCx);
            rcm.setEstadoProceso(estadoProceso);
            rcm.setFechaInscripcionINV(fechaInscripcionINV);
        }
        return rcm;
    }

    public void setRcm(Rcm rcm) {
        this.rcm = rcm;
    }

    public Rcd getRcd() {
        if (rcd != null) {
            rcd.setNotas(notas);
            rcd.setNotasIRG(notasIRG);
            rcd.setSerial(serial);
            rcd.setTipoEventoRCx(tipoEventoRCx);
            rcd.setEstadoProceso(estadoProceso);
            rcd.setFechaInscripcionINV(fechaInscripcionINV);
        }
        return rcd;
    }

    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

    public Rcn getRcn() {
        if (rcn != null) {
            rcn.setNotas(notas);
            rcn.setNotasIRG(notasIRG);
            rcn.setSerial(serial);
            rcn.setTipoEventoRCx(tipoEventoRCx);
            rcn.setEstadoProceso(estadoProceso);
            rcn.setFechaInscripcionINV(fechaInscripcionINV);
        }
        return rcn;
    }

    public int compareTo(Object o) {
        RcXDataModel rcXDataModel = (RcXDataModel) o;
        return this.fechaHoraGrabacion.compareTo(rcXDataModel.fechaHoraGrabacion);
    }

    public void setRcd(Rcd rcd) {
        this.rcd = rcd;
    }

    public String getNotasIRG() {
        return notasIRG;
    }

    public void setNotasIRG(String notasIRG) {
        this.notasIRG = notasIRG;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public String getRutaExpedicion() {
        return rutaExpedicion;
    }

    public void setRutaExpedicion(String rutaExpedicion) {
        this.rutaExpedicion = rutaExpedicion;
    }

    public String getRutaReemplazo() {
        return rutaReemplazo;
    }

    public void setRutaReemplazo(String rutaReemplazo) {
        this.rutaReemplazo = rutaReemplazo;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Estados getEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(Estados estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getFechaInscripcionINV() {
        return fechaInscripcionINV;
    }

    public void setFechaInscripcionINV(String fechaInscripcionINV) {
        this.fechaInscripcionINV = fechaInscripcionINV;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public String getInscritoOContrayentes() {
        return inscritoOContrayentes;
    }

    public void setInscritoOContrayentes(String inscritoOContrayentes) {
        this.inscritoOContrayentes = inscritoOContrayentes;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public String getOficinaAutoriza() {
        return oficinaAutoriza;
    }

    public void setOficinaAutoriza(String oficinaAutoriza) {
        this.oficinaAutoriza = oficinaAutoriza;
    }
    
    public String getObservacionFirmaDigital() {
        return observacionFirmaDigital;
    }

    public void setObservacionFirmaDigital(String observacionFirmaDigital) {
        this.observacionFirmaDigital = observacionFirmaDigital;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }

    public String getDificultadTecnica() {
        return dificultadTecnica;
    }

    public void setDificultadTecnica(String dificultadTecnica) {
        this.dificultadTecnica = dificultadTecnica;
    }

    public Date getFechaHoraGrabacion() {
        return fechaHoraGrabacion;
    }

    public void setFechaHoraGrabacion(Date fechaHoraGrabacion) {
        this.fechaHoraGrabacion = fechaHoraGrabacion;
    }

    public String getDocumentoInscrito() {
        return documentoInscrito;
    }

    public void setDocumentoInscrito(String documentoInscrito) {
        this.documentoInscrito = documentoInscrito;
    }

    public Boolean getFirmasCompletas() {
        return firmasCompletas;
    }

    public void setFirmasCompletas(Boolean firmasCompletas) {
        this.firmasCompletas = firmasCompletas;
    }
    
    public Date getFechaHoraObservacion() {
        return fechaHoraObservacion;
    }

    public void setFechaHoraObservacion(Date fechaHoraObservacion) {
        this.fechaHoraObservacion = fechaHoraObservacion;
    }
    
    

    //</editor-fold>
}
