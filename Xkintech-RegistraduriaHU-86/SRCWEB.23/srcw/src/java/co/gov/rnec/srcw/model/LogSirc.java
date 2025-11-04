/*
 * To change this template, choose Tools | Templates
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
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "logSirc")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "LogSirc.findAll", query = "SELECT l FROM LogSirc l")})
public class LogSirc implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaConsulta")
    private Date fechaConsulta;
    
    @Column(name = "oficina", length = 3)
    private String oficina;
    
    @Column(name = "usuario", length = 30)
    private String usuario;
    
    @Basic(optional = false)
    @Column(name = "nombreConsulta", length = 200)
    private String nombreConsulta;
    
    @Lob
    @Column(name = "parametros")
    private String parametros;
    
    @Column(name = "ejecutada")
    private Boolean ejecutada;
    
    @Column(name = "hayDatos")
    private Boolean hayDatos;
    
    public LogSirc() {
    }
    
    public LogSirc(Long id) {
        this.id = id;
    }
    
    public LogSirc(Long id, Date fechaConsulta, String nombreConsulta) {
        this.id = id;
        this.fechaConsulta = fechaConsulta;
        this.nombreConsulta = nombreConsulta;
    }
    
    public LogSirc(Long id, Date fechaConsulta, String usuario, String nombreConsulta, String parametros) {
        this.id = id;
        this.fechaConsulta = fechaConsulta;
        this.usuario = usuario;
        this.nombreConsulta = nombreConsulta;
        this.parametros = parametros;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Date getFechaConsulta() {
        return fechaConsulta;
    }
    
    public void setFechaConsulta(Date fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }
    
    public String getOficina() {
        return oficina;
    }
    
    public void setOficina(String oficina) {
        this.oficina = oficina;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public String getNombreConsulta() {
        return nombreConsulta;
    }
    
    public void setNombreConsulta(String nombreConsulta) {
        this.nombreConsulta = nombreConsulta;
    }
    
    public String getParametros() {
        return parametros;
    }
    
    public void setParametros(String parametros) {
        this.parametros = parametros;
    }
    
    public Boolean getEjecutada() {
        return ejecutada;
    }
    
    public void setEjecutada(Boolean ejecutada) {
        this.ejecutada = ejecutada;
    }
    
    public Boolean getHayDatos() {
        return hayDatos;
    }
    
    public void setHayDatos(Boolean hayDatos) {
        this.hayDatos = hayDatos;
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
        if (!(object instanceof LogSirc)) {
            return false;
        }
        LogSirc other = (LogSirc) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.LogSirc[ id=" + id + " ]";
    }
}
