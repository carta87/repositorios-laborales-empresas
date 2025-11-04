/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.AutOficinaImpresion;
import java.util.Date;

/**
 * <p>
 * Clase DTO de los registros de autorización de impresión de firma digital.</p>
 * <p>
 * Fecha de creación: 2016-05-06.</p>
 *
 * @author Leonardo Reyes.
 */
public class AutOficinaImpresionDTO {

    /**
     * Identificador del registro.
     */
    private Long idAutoriza;
    /**
     * Código del tipo de autorización (total, tipo oficina ó código de
     * oficina).
     */
    private String tipoAutorizado;
    /**
     * Descripción del tipo autorizado.
     */
    private String tipoAutorizadoDescr;
    /**
     * Indica si el tipo de autorización es masiva o individual.
     */
    private boolean autorizacionMasiva;
    /**
     * Código del tipo de atorización en producción (total, tipo oficina ó
     * código de oficina).
     */
    private String tipoProduccion;
    /**
     * Descripción del tipo de autorización en producción.
     */
    private String tipoProduccionDescr;
    /**
     * Código del tipo de oficina de autorización en producción (si aplica).
     */
    private String tipoOficinaProduccion;
    /**
     * Descripción del tipo de oficina de autorización en producción (si
     * aplica).
     */
    private String tipoOficinaProduccionDesc;
    /**
     * Indica si el tipo de autorización sobre producción es masiva o
     * individual.
     */
    private boolean autorizacionMasivaProduccion;
    /**
     * Indica si se tiene o no autorización.
     */
    private String modalidad;
    /**
     * Nombre de usuario de sistema que realiza la autorización o
     * desautorización.
     */
    private String login;
    /**
     * Nombres y apellidos del usuario que realiza la autorización o
     * desautorización.
     */
    private String nombresUsuario;
    /**
     * Fecha y hora en que se dio o retiro la autorización.
     */
    private Date fechaHora;
    /**
     * Motivo de autorización o desautorización.
     */
    private String motivo;

    /**
     * Constructor vacío.
     */
    public AutOficinaImpresionDTO() {
    }

    /**
     * <p>
     * Contructor para inicializar un objeto {@code AutOficinaImpresionDTO} con
     * un objeto {@code AutOficinaImpresion}.</p>
     *
     * @param autorizacion objeto {@code AutOficinaImpresion} con la información
     * de la autorización.
     */
    public AutOficinaImpresionDTO(AutOficinaImpresion autorizacion) {
        this.idAutoriza = autorizacion.getIdAutoriza();
        this.autorizacionMasiva = autorizacion.getTipoOficinaAutorizada() != null && !autorizacion.getTipoOficinaAutorizada().trim().isEmpty();
        this.autorizacionMasivaProduccion = autorizacion.getTipoOficinaProduccion() != null && !autorizacion.getTipoOficinaProduccion().trim().isEmpty();
        this.tipoAutorizado = this.autorizacionMasiva ? autorizacion.getTipoOficinaAutorizada() : autorizacion.getCodOficinaAutorizada();
        this.tipoProduccion = this.autorizacionMasivaProduccion ? autorizacion.getTipoOficinaProduccion() : autorizacion.getCodOficinaProduccion();
        this.modalidad = autorizacion.getModalidad();
        this.login = autorizacion.getLogin();
        this.fechaHora = autorizacion.getFechaHora();
        this.motivo = autorizacion.getMotivo();
    }

    public Long getIdAutoriza() {
        return idAutoriza;
    }

    public void setIdAutoriza(Long idAutoriza) {
        this.idAutoriza = idAutoriza;
    }

    public String getTipoAutorizado() {
        return tipoAutorizado;
    }

    public void setTipoAutorizado(String tipoAutorizado) {
        this.tipoAutorizado = tipoAutorizado;
    }

    public String getTipoAutorizadoDescr() {
        return tipoAutorizadoDescr;
    }

    public void setTipoAutorizadoDescr(String tipoAutorizadoDescr) {
        this.tipoAutorizadoDescr = tipoAutorizadoDescr;
    }

    public boolean isAutorizacionMasiva() {
        return autorizacionMasiva;
    }

    public void setAutorizacionMasiva(boolean autorizacionMasiva) {
        this.autorizacionMasiva = autorizacionMasiva;
    }

    public String getTipoProduccion() {
        return tipoProduccion;
    }

    public void setTipoProduccion(String tipoProduccion) {
        this.tipoProduccion = tipoProduccion;
    }

    public String getTipoProduccionDescr() {
        return tipoProduccionDescr;
    }

    public void setTipoProduccionDescr(String tipoProduccionDescr) {
        this.tipoProduccionDescr = tipoProduccionDescr;
    }

    public String getTipoOficinaProduccion() {
        return tipoOficinaProduccion;
    }

    public void setTipoOficinaProduccion(String tipoOficinaProduccion) {
        this.tipoOficinaProduccion = tipoOficinaProduccion;
    }

    public String getTipoOficinaProduccionDesc() {
        return tipoOficinaProduccionDesc;
    }

    public void setTipoOficinaProduccionDesc(String tipoOficinaProduccionDesc) {
        this.tipoOficinaProduccionDesc = tipoOficinaProduccionDesc;
    }

    public boolean isAutorizacionMasivaProduccion() {
        return autorizacionMasivaProduccion;
    }

    public void setAutorizacionMasivaProduccion(boolean autorizacionMasivaProduccion) {
        this.autorizacionMasivaProduccion = autorizacionMasivaProduccion;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getNombresUsuario() {
        return nombresUsuario;
    }

    public void setNombresUsuario(String nombresUsuario) {
        this.nombresUsuario = nombresUsuario;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    
    @Override
    public int hashCode() {
        int hash = 3;
        hash = 41 * hash + (this.idAutoriza != null ? this.idAutoriza.hashCode() : 0);
        return hash;
    }
    
//    @Override
//    public boolean equals(Object obj) {
//        if (obj == null) {
//            return false;
//        }
//        if (getClass() != obj.getClass()) {
//            return false;
//        }
//        final AutOficinaImpresionDTO other = (AutOficinaImpresionDTO) obj;
//        if (this.idAutoriza != other.idAutoriza && (this.idAutoriza == null || !this.idAutoriza.equals(other.idAutoriza))) {
//            return false;
//        }
//        if ((this.tipoAutorizado == null) ? (other.tipoAutorizado != null) : !this.tipoAutorizado.equals(other.tipoAutorizado)) {
//            return false;
//        }
//        if (this.autorizacionMasiva != other.autorizacionMasiva) {
//            return false;
//        }
//        if ((this.tipoProduccion == null) ? (other.tipoProduccion != null) : !this.tipoProduccion.equals(other.tipoProduccion)) {
//            return false;
//        }
//        if ((this.tipoOficinaProduccion == null) ? (other.tipoOficinaProduccion != null) : !this.tipoOficinaProduccion.equals(other.tipoOficinaProduccion)) {
//            return false;
//        }
//        if (this.autorizacionMasivaProduccion != other.autorizacionMasivaProduccion) {
//            return false;
//        }
//        if ((this.modalidad == null) ? (other.modalidad != null) : !this.modalidad.equals(other.modalidad)) {
//            return false;
//        }
//        if ((this.login == null) ? (other.login != null) : !this.login.equals(other.login)) {
//            return false;
//        }
//        if (this.fechaHora != other.fechaHora && (this.fechaHora == null || !this.fechaHora.equals(other.fechaHora))) {
//            return false;
//        }
//        return true;
//    }
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AutOficinaImpresionDTO)) {
            return false;
        }
        AutOficinaImpresionDTO other = (AutOficinaImpresionDTO) object;
        if ((this.idAutoriza == null && other.idAutoriza != null) || (this.idAutoriza != null && !this.idAutoriza.equals(other.idAutoriza))) {
            return false;
        }
        return true;
    }
}
