/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>Clase modelo para la tabla autOficinaImpresion.</p>
 * <p>Fecha de creación: 2016-05-03.</p>
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "autOficinaImpresion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AutOficinaImpresion.findAll", query = "SELECT a FROM AutOficinaImpresion a"),
    @NamedQuery(name = "AutOficinaImpresion.findByIdAutoriza", query = "SELECT a FROM AutOficinaImpresion a WHERE a.idAutoriza = :idAutoriza"),
    @NamedQuery(name = "AutOficinaImpresion.findByTipoOficinaAutorizada", query = "SELECT a FROM AutOficinaImpresion a WHERE a.tipoOficinaAutorizada = :tipoOficinaAutorizada"),
    @NamedQuery(name = "AutOficinaImpresion.findByCodOficinaAutorizada", query = "SELECT a FROM AutOficinaImpresion a WHERE a.codOficinaAutorizada = :codOficinaAutorizada"),
    @NamedQuery(name = "AutOficinaImpresion.findByTipoOficinaProduccion", query = "SELECT a FROM AutOficinaImpresion a WHERE a.tipoOficinaProduccion = :tipoOficinaProduccion"),
    @NamedQuery(name = "AutOficinaImpresion.findByCodOficinaProduccion", query = "SELECT a FROM AutOficinaImpresion a WHERE a.codOficinaProduccion = :codOficinaProduccion"),
    @NamedQuery(name = "AutOficinaImpresion.findByCodOficinaModalidad", query = "SELECT a FROM AutOficinaImpresion a WHERE a.codOficinaAutorizada = :oficinaAutorizada AND a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByAutorizadoMasivoModalidad", query = "SELECT a FROM AutOficinaImpresion a WHERE a.tipoOficinaAutorizada IN (:tiposAutorizados) AND a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByCodOficinaAutorizadaProduccion", query = "SELECT a FROM AutOficinaImpresion a WHERE a.codOficinaAutorizada = :codOficinaAutorizada AND a.codOficinaProduccion = :codOficinaProduccion AND a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByCodOficinaAutorizadaMasivoProduccion", query = "SELECT a FROM AutOficinaImpresion a WHERE a.codOficinaAutorizada = :codOficinaAutorizada AND a.tipoOficinaProduccion IN (:tiposProduccion) AND a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByAutorizadoMasivoProduccion", query = "SELECT a FROM AutOficinaImpresion a WHERE a.tipoOficinaAutorizada IN (:tiposAutorizados) AND a.tipoOficinaProduccion IN (:tiposProduccion) AND a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByModalidad", query = "SELECT a FROM AutOficinaImpresion a WHERE a.modalidad = :modalidad"),
    @NamedQuery(name = "AutOficinaImpresion.findByLogin", query = "SELECT a FROM AutOficinaImpresion a WHERE a.login = :login"),
    @NamedQuery(name = "AutOficinaImpresion.findByFechaHora", query = "SELECT a FROM AutOficinaImpresion a WHERE a.fechaHora = :fechaHora")
})
public class AutOficinaImpresion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idAutoriza")
    private Long idAutoriza;
    
    @Column(name = "tipoOficinaAutorizada")
    private String tipoOficinaAutorizada;
    
    @Column(name = "codOficinaAutorizada")
    private String codOficinaAutorizada;
    
    @Column(name = "tipoOficinaProduccion")
    private String tipoOficinaProduccion;
    
    @Column(name = "codOficinaProduccion")
    private String codOficinaProduccion;
    
    @Basic(optional = false)
    @Column(name = "modalidad")
    private String modalidad;
    
    @Basic(optional = false)
    @Column(name = "login")
    private String login;
    
    @Basic(optional = false)
    @Column(name = "fechaHora")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHora;
    
    @Basic(optional = false)
    @Lob
    @Column(name = "motivo")
    private String motivo;
    
    public AutOficinaImpresion() {
    }
    
    public AutOficinaImpresion(Long idAutoriza) {
        this.idAutoriza = idAutoriza;
    }
    
    public AutOficinaImpresion(Long idAutoriza, String modalidad, String login, Date fechaHora, String motivo) {
        this.idAutoriza = idAutoriza;
        this.modalidad = modalidad;
        this.login = login;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
    }
    
    public Long getIdAutoriza() {
        return idAutoriza;
    }
    
    public void setIdAutoriza(Long idAutoriza) {
        this.idAutoriza = idAutoriza;
    }
    
    public String getTipoOficinaAutorizada() {
        return tipoOficinaAutorizada;
    }
    
    public void setTipoOficinaAutorizada(String tipoOficinaAutorizada) {
        this.tipoOficinaAutorizada = tipoOficinaAutorizada;
    }
    
    public String getCodOficinaAutorizada() {
        return codOficinaAutorizada;
    }
    
    public void setCodOficinaAutorizada(String codOficinaAutorizada) {
        this.codOficinaAutorizada = codOficinaAutorizada;
    }
    
    public String getTipoOficinaProduccion() {
        return tipoOficinaProduccion;
    }
    
    public void setTipoOficinaProduccion(String tipoOficinaProduccion) {
        this.tipoOficinaProduccion = tipoOficinaProduccion;
    }
    
    public String getCodOficinaProduccion() {
        return codOficinaProduccion;
    }
    
    public void setCodOficinaProduccion(String codOficinaProduccion) {
        this.codOficinaProduccion = codOficinaProduccion;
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
        int hash = 0;
        hash += (idAutoriza != null ? idAutoriza.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AutOficinaImpresion)) {
            return false;
        }
        AutOficinaImpresion other = (AutOficinaImpresion) object;
        if ((this.idAutoriza == null && other.idAutoriza != null) || (this.idAutoriza != null && !this.idAutoriza.equals(other.idAutoriza))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.AutOficinaImpresion[ idAutoriza=" + idAutoriza + " ]";
    }
}
