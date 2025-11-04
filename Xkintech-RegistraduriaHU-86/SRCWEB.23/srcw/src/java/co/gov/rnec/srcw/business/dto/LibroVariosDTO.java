/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.Date;
import java.util.List;

/**
 * Clase DTO que se encarga de almacenar los valores necesarios en el formulario, tanto información como estados de validaciones.
 * @author cesar.cañas
 */
public class LibroVariosDTO {

    /**
     * @return the activaLibroVarios
     */
    public Boolean getActivaLibroVarios() {
        return activaLibroVarios;
    }

    /**
     * @param activaLibroVarios the activaLibroVarios to set
     */
    public void setActivaLibroVarios(Boolean activaLibroVarios) {
        this.activaLibroVarios = activaLibroVarios;
    }

    /**
     * controla si se muestra o no el libro de varios
     */
    private Boolean activaLibroVarios;

    /**
     * @return the erroresValidacion
     */
    public Boolean getErroresValidacion() {
        return erroresValidacion;
    }

    /**
     * @param erroresValidacion the erroresValidacion to set
     */
    public void setErroresValidacion(Boolean erroresValidacion) {
        this.erroresValidacion = erroresValidacion;
    }

    /**
     * Variable para verificar si el campo clase de documento reguistrado es valido
     */
    private Boolean errorClaseDocRegistrado;
    
    /**
     * Variable para verificar si el campo fecha de documento registrado es valido
     */
    private Boolean errorFechaDocumentoRegistrado;

    /**
     * Variable para verificar si el campo oficina de documento registrado es valido
     */
    private Boolean errorOficinaDocumentoRegistrado;
    
    /**
     * Variable para verificar so el número de documento registrado es valido
     */
    private Boolean errorNumeroDocumentoRegistrado;


    /**
     * @return the errorCamposDocumentoRegistrado
     */
    public boolean isErrorCamposDocumentoRegistrado() {
        return errorCamposDocumentoRegistrado;
    }

    /**
     * @param errorCamposDocumentoRegistrado the errorCamposDocumentoRegistrado to set
     */
    public void setErrorCamposDocumentoRegistrado(boolean errorCamposDocumentoRegistrado) {
        this.errorCamposDocumentoRegistrado = errorCamposDocumentoRegistrado;
    }

    /**
     * Variable para almacenar el estado de error en los campos del documento registrado
     */
    private boolean errorCamposDocumentoRegistrado;

    /**
     * @return the procesoFinalizado
     */
    public Boolean getProcesoFinalizado() {
        return procesoFinalizado;
    }

    /**
     * @param procesoFinalizado the procesoFinalizado to set
     */
    public void setProcesoFinalizado(Boolean procesoFinalizado) {
        this.procesoFinalizado = procesoFinalizado;
    }
     /**
     * @return the tienePerfilRcx
     */
    public Boolean getTienePerfilRcx() {
        return tienePerfilRcx;
    }

    /**
     * @param tienePerfilRcx the tienePerfilRcx to set
     */
    public void setTienePerfilRcx(Boolean tienePerfilRcx) {
        this.tienePerfilRcx = tienePerfilRcx;
    }

    /**
     * @return the libroVarios
     */
    public LibroVarios getLibroVarios() {
        return libroVarios;
    }

    /**
     * @param libroVarios the libroVarios to set
     */
    public void setLibroVarios(LibroVarios libroVarios) {
        this.libroVarios = libroVarios;
    }

    /**
     * @return the usuario
     */
    public SgrUsuario getUsuario() {
        return usuario;
    }

    /**
     * @param usuario the usuario to set
     */
    public void setUsuario(SgrUsuario usuario) {
        this.usuario = usuario;
    }

    /**
     * @return the claseDocumentoRegistrado
     */
    public String getClaseDocumentoRegistrado() {
        return claseDocumentoRegistrado;
    }

    /**
     * @param claseDocumentoRegistrado the claseDocumentoRegistrado to set
     */
    public void setClaseDocumentoRegistrado(String claseDocumentoRegistrado) {
        this.claseDocumentoRegistrado = claseDocumentoRegistrado;
    }

    /**
     * @return the actoSeleccionado
     */
    public ActoLibroVarios getActoSeleccionado() {
        return actoSeleccionado;
    }

    /**
     * @param actoSeleccionado the actoSeleccionado to set
     */
    public void setActoSeleccionado(ActoLibroVarios actoSeleccionado) {
        this.actoSeleccionado = actoSeleccionado;
    }
     /**
     * boolean que almacena si el usuario tiene perfil RCX
     */
    private Boolean tienePerfilRcx;
    

    /**
     * Listado de actos de libro de varios
     */
    private List<ActoLibroVarios> listadoActos;

    /**
     * Declarante
     */
    private String declarante;
    
    /**
     * Tipo de documento de declarante
     */
    private String docDeclarante;
    
    /**
     * Clase de documento de declarante
     */
    private String claseDocumentoDeclarante;
    
    /**
     * Número de documento registrado
     */
    private String numeroDocumentoRegistrado;
    
    /**
     * Fecha de documento de registro
     */
    private Date fechaDocumentoRegistrado;

    /**
     * Oficina origen del documento
     */
    private String oficinaDocumentoRegistrado;
    
    /**
     * Información adicional sobre personas beneficiadas
     */
    private String infoPersonasBeneficiadas;
    
    /**
     * Observaciones adicionales sobre el libro de varios
     */
    private String infoObservaciones;
    
    /**
     * Nombre del inscrito
     */
    private String nombreInscrito;
    
    /**
     * Tipo de registro
     */
    private String tipoRegistro;
    
    /**
     * Fecha de grabación
     */
    private Date fechaGrabacion;
    
    /**
     * Acto seleccionado
     */
    private ActoLibroVarios actoSeleccionado;
    
    /**
     * Registro Rcn
     */
    private Rcn registroRcn;
    
    /**
     * Registro Rcm
     */
    private Rcm registroRcm;
    
    /**
     * Registro Rcd
     */
    private Rcd registroRcd;
    
    /**
     * clase de documento registrado
     */
    private String claseDocumentoRegistrado;
    
    /**
     * Usuario que ingresa al sistema
     */
    private SgrUsuario usuario;
    
    /**
     * Libro de varios
     */
    private LibroVarios libroVarios;
    
    /**
     * Variable para marcar si el proceso de finalización de libro de varios ha finalizado
     */
    private Boolean procesoFinalizado;
    
    /**
     * errores en la validación
     */
    private Boolean erroresValidacion;
    
    /**
     * Número de tomo - Libro de varios
     */
    private Long tomo;
    
   
    /**
     * @return the listadoActos
     */
    public List<ActoLibroVarios> getListadoActos() {
        return listadoActos;
    }

    /**
     * Metodo set
     * @param listadoActos listado a configurar
     */
    public void setListadoActos(List<ActoLibroVarios> listadoActos) {
        this.listadoActos = listadoActos;
    }

    /**
     * @return the declarante
     */
    public String getDeclarante() {
        return declarante;
    }

    /**
     * @param declarante the declarante to set
     */
    public void setDeclarante(String declarante) {
        this.declarante = declarante;
    }

    /**
     * @return the docDeclarante
     */
    public String getDocDeclarante() {
        return docDeclarante;
    }

    /**
     * @param docDeclarante the docDeclarante to set
     */
    public void setDocDeclarante(String docDeclarante) {
        this.docDeclarante = docDeclarante;
    }

    /**
     * @return the claseDocumentoDeclarante
     */
    public String getClaseDocumentoDeclarante() {
        return claseDocumentoDeclarante;
    }

    /**
     * @param claseDocumentoDeclarante the claseDocumentoDeclarante to set
     */
    public void setClaseDocumentoDeclarante(String claseDocumentoDeclarante) {
        this.claseDocumentoDeclarante = claseDocumentoDeclarante;
    }

    /**
     * @return the numeroDocumentoRegistrado
     */
    public String getNumeroDocumentoRegistrado() {
        return numeroDocumentoRegistrado;
    }

    /**
     * @param numeroDocumentoRegistrado the numeroDocumentoRegistrado to set
     */
    public void setNumeroDocumentoRegistrado(String numeroDocumentoRegistrado) {
        this.numeroDocumentoRegistrado = numeroDocumentoRegistrado;
    }

    /**
     * @return the fechaDocumentoRegistrado
     */
    public Date getFechaDocumentoRegistrado() {
        return fechaDocumentoRegistrado;
    }

    /**
     * @param fechaDocumentoRegistrado the fechaDocumentoRegistrado to set
     */
    public void setFechaDocumentoRegistrado(Date fechaDocumentoRegistrado) {
        this.fechaDocumentoRegistrado = fechaDocumentoRegistrado;
    }

    /**
     * @return the oficinaDocumentoRegistrado
     */
    public String getOficinaDocumentoRegistrado() {
        return oficinaDocumentoRegistrado;
    }

    /**
     * @param oficinaDocumentoRegistrado the oficinaDocumentoRegistrado to set
     */
    public void setOficinaDocumentoRegistrado(String oficinaDocumentoRegistrado) {
        this.oficinaDocumentoRegistrado = oficinaDocumentoRegistrado;
    }

    /**
     * @return the infoPersonasBeneficiadas
     */
    public String getInfoPersonasBeneficiadas() {
        return infoPersonasBeneficiadas;
    }

    /**
     * @param infoPersonasBeneficiadas the infoPersonasBeneficiadas to set
     */
    public void setInfoPersonasBeneficiadas(String infoPersonasBeneficiadas) {
        this.infoPersonasBeneficiadas = infoPersonasBeneficiadas;
    }

    /**
     * @return the infoObservaciones
     */
    public String getInfoObservaciones() {
        return infoObservaciones;
    }

    /**
     * @param infoObservaciones the infoObservaciones to set
     */
    public void setInfoObservaciones(String infoObservaciones) {
        this.infoObservaciones = infoObservaciones;
    }

    /**
     * @return the nombreInscrito
     */
    public String getNombreInscrito() {
        return nombreInscrito;
    }

    /**
     * @param nombreInscrito the nombreInscrito to set
     */
    public void setNombreInscrito(String nombreInscrito) {
        this.nombreInscrito = nombreInscrito;
    }

    /**
     * @return the tipoRegistro
     */
    public String getTipoRegistro() {
        return tipoRegistro;
    }

    /**
     * @param tipoRegistro the tipoRegistro to set
     */
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    /**
     * @return the fechaGrabacion
     */
    public Date getFechaGrabacion() {
        return fechaGrabacion;
    }

    /**
     * @param fechaGrabacion the fechaGrabacion to set
     */
    public void setFechaGrabacion(Date fechaGrabacion) {
        this.fechaGrabacion = fechaGrabacion;
    }

    /**
     * @return the registroRcn
     */
    public Rcn getRegistroRcn() {
        return registroRcn;
    }

    /**
     * @param registroRcn the registroRcn to set
     */
    public void setRegistroRcn(Rcn registroRcn) {
        this.registroRcn = registroRcn;
    }

    /**
     * @return the registroRcm
     */
    public Rcm getRegistroRcm() {
        return registroRcm;
    }

    /**
     * @param registroRcm the registroRcm to set
     */
    public void setRegistroRcm(Rcm registroRcm) {
        this.registroRcm = registroRcm;
    }

    /**
     * @return the registroRcd
     */
    public Rcd getRegistroRcd() {
        return registroRcd;
    }

    /**
     * @param registroRcd the registroRcd to set
     */
    public void setRegistroRcd(Rcd registroRcd) {
        this.registroRcd = registroRcd;
    }
    
    /**
     * @return the tomo
     */
    public Long getTomo() {
        return tomo;
    }

    /**
     * @param tomo the tomo to set
     */
    public void setTomo(Long tomo) {
        this.tomo  = tomo;
    }

    public void setErrorClaseDocRegistrado(Boolean errorClaseDocRegistrado) {
        this.errorClaseDocRegistrado = errorClaseDocRegistrado;
    }
    
    public Boolean isErrorClaseDocRegistrado() {
        return this.errorClaseDocRegistrado;
    }

    public void setErrorNumeroDocumentoRegistrado(Boolean errorNumeroDocumentoRegistrado) {
        this.errorNumeroDocumentoRegistrado = errorNumeroDocumentoRegistrado;
    }

    public void setErrorOficinaDocumentoRegistrado(Boolean errorOficinaDocumentoRegistrado) {
        this.errorOficinaDocumentoRegistrado = errorOficinaDocumentoRegistrado;
    }

    public void setErrorFechaDocumentoRegistrado(Boolean errorFechaDocumentoRegistrado) {
        this.errorFechaDocumentoRegistrado = errorFechaDocumentoRegistrado;
    }
    
    public Boolean isErrorNumeroDocumentoRegistrado() {
        return this.errorNumeroDocumentoRegistrado;
    }
    
    public Boolean isErrorOficinaDocumentoRegistrado() {
        return this.errorOficinaDocumentoRegistrado;
    }
    public Boolean isErrorFechaDocumentoRegistrado() {
        return this.errorFechaDocumentoRegistrado;
    }
}
