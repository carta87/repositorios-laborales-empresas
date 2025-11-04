/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Clase modelo de la tabla AUDITORIA_ROLES.
 *
 * <p>
 * Fecha de creación: 2-11-2018.</p>
 *
 * @author María Paredes.
 */
@Entity
@Table(name = "AUDITORIA_ROLES")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AuditoriaRoles.findAll", query = "SELECT a FROM AuditoriaRoles a")
    , @NamedQuery(name = "AuditoriaRoles.findById", query = "SELECT a FROM AuditoriaRoles a WHERE a.id = :id")
    , @NamedQuery(name = "AuditoriaRoles.findByFechaCambio", query = "SELECT a FROM AuditoriaRoles a WHERE a.fechaCambio = :fechaCambio")})
public class AuditoriaRoles implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identificador del registro.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;

    /**
     * Fecha y hora en que se ejecuto el cambio.
     */
    @Basic(optional = false)
    @Column(name = "fechaCambio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCambio;

    /**
     * Usuario que realizó el cambio.
     */
    @JoinColumn(name = "idUsuario", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuario;

    /**
     * Identificador del grupo cuyos roles fueron modificados.
     */
    @JoinColumn(name = "idGrupo", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrGrupo idGrupo;

    /**
     * Rol que fue agregado o eliminado del grupo.
     */
    @JoinColumn(name = "idRol", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrRolesSistema idRol;
    
    /**
     * Tipo de operación efectuada con el rol (agregado o eliminado).
     */
    @JoinColumn(name = "operacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo operacion;

    /**
     * Método constructor vacío.
     */
    public AuditoriaRoles() {
    }

    /**
     * Método constructor que recibe el identificador de una AuditoriaRoles.
     * @param id: Identificador del registro.
     */
    public AuditoriaRoles(Long id) {
        this.id = id;
    }

    
    /**
     * Método constructor que recibe el identificador y la fecha de cambio de una AuditoriaRoles.
     * @param id: Identificador del registro.
     * @param fechaCambio: Fecha y hora en que se ejecuto el cambio.
     */
    public AuditoriaRoles(Long id, Date fechaCambio) {
        this.id = id;
        this.fechaCambio = fechaCambio;
    }

    /**
     * Método constructor que recibe los atributos de la clase.
     * @param fechaCambio: Fecha y hora en que se ejecuto el cambio.
     * @param idUsuario: Usuario que realizó el cambio.
     * @param idGrupo: Identificador del grupo cuyos roles fueron modificados.
     * @param idRol: Rol que fue agregado o eliminado del grupo.
     * @param operacion: Tipo de operación efectuada con el rol (agregado o eliminado).
     */
    public AuditoriaRoles(Date fechaCambio, SgrUsuario idUsuario, SgrGrupo idGrupo, SgrRolesSistema idRol, SgrCatalogo operacion) {
        this.fechaCambio = fechaCambio;
        this.idUsuario = idUsuario;
        this.idGrupo = idGrupo;
        this.idRol = idRol;
        this.operacion = operacion;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Date fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AuditoriaRoles)) {
            return false;
        }
        AuditoriaRoles other = (AuditoriaRoles) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.AuditoriaRoles[ id=" + id + " ]";
    }

    public SgrCatalogo getOperacion() {
        return operacion;
    }

    public void setOperacion(SgrCatalogo operacion) {
        this.operacion = operacion;
    }

    public SgrGrupo getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(SgrGrupo idGrupo) {
        this.idGrupo = idGrupo;
    }

    public SgrRolesSistema getIdRol() {
        return idRol;
    }

    public void setIdRol(SgrRolesSistema idRol) {
        this.idRol = idRol;
    }

    public SgrUsuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(SgrUsuario idUsuario) {
        this.idUsuario = idUsuario;
    }

}
