/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;


@Entity
@Table(name = "estadisticoCertificaciones")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EstadisticoCertificaciones.findAll", query = "SELECT e FROM EstadisticoCertificaciones e"),
    @NamedQuery(name = "EstadisticoCertificaciones.findById", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.id = :id"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByOficinaExpide", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.oficinaExpide = :oficinaExpide"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByTipoRegistro", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByTipoSolicitante", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.tipoSolicitante = :tipoSolicitante"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByTipoCertificacion", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.tipoCertificacion = :tipoCertificacion"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByTieneCosto", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.tieneCosto = :tieneCosto"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByAnual", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.anual = :anual"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByMes", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.mes = :mes"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByNumCertificacion", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.numCertificacion = :numCertificacion"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByNumCopias", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.numCopias = :numCopias"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByFechaYHoraCreacion", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.fechaYHoraCreacion = :fechaYHoraCreacion"),
    @NamedQuery(name = "EstadisticoCertificaciones.findByAnualMinimo", query = "SELECT MIN(e.anual) FROM EstadisticoCertificaciones e "),
    @NamedQuery(name = "EstadisticoCertificaciones.findByUsuario", query = "SELECT e FROM EstadisticoCertificaciones e WHERE e.usuario = :usuario")
})
public class EstadisticoCertificaciones implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "oficinaExpide")
    private String oficinaExpide;
    
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    
    @Column(name = "tipoSolicitante")
    private Character tipoSolicitante;
    
    @Column(name = "tipoCertificacion")
    private String tipoCertificacion;
    
    @Column(name = "tieneCosto")
    private Character tieneCosto;
    
    @Column(name = "anual")
    private String anual;
    
    @Column(name = "mes")
    private String mes;
    
    @Column(name = "numCertificacion")
    private BigInteger numCertificacion;
    
    @Column(name = "numCopias")
    private BigInteger numCopias;
    
    @Column(name = "fechaYHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCreacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    public EstadisticoCertificaciones() {
    }
    
    public EstadisticoCertificaciones(Long id) {
        this.id = id;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOficinaExpide() {
        return oficinaExpide;
    }
    
    public void setOficinaExpide(String oficinaExpide) {
        this.oficinaExpide = oficinaExpide;
    }
    
    public String getTipoRegistro() {
        return tipoRegistro;
    }
    
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }
    
    public Character getTipoSolicitante() {
        return tipoSolicitante;
    }
    
    public void setTipoSolicitante(Character tipoSolicitante) {
        this.tipoSolicitante = tipoSolicitante;
    }
    
    public String getTipoCertificacion() {
        return tipoCertificacion;
    }
    
    public void setTipoCertificacion(String tipoCertificacion) {
        this.tipoCertificacion = tipoCertificacion;
    }
    
    public Character getTieneCosto() {
        return tieneCosto;
    }
    
    public void setTieneCosto(Character tieneCosto) {
        this.tieneCosto = tieneCosto;
    }
    
    public String getAnual() {
        return anual;
    }
    
    public void setAnual(String anual) {
        this.anual = anual;
    }
    
    public String getMes() {
        return mes;
    }
    
    public void setMes(String mes) {
        this.mes = mes;
    }
    
    public BigInteger getNumCertificacion() {
        return numCertificacion;
    }
    
    public void setNumCertificacion(BigInteger numCertificacion) {
        this.numCertificacion = numCertificacion;
    }
    
    public BigInteger getNumCopias() {
        return numCopias;
    }
    
    public void setNumCopias(BigInteger numCopias) {
        this.numCopias = numCopias;
    }
    
    public Date getFechaYHoraCreacion() {
        return fechaYHoraCreacion;
    }
    
    public void setFechaYHoraCreacion(Date fechaYHoraCreacion) {
        this.fechaYHoraCreacion = fechaYHoraCreacion;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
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
        if (!(object instanceof EstadisticoCertificaciones)) {
            return false;
        }
        EstadisticoCertificaciones other = (EstadisticoCertificaciones) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EstadisticoCertificaciones[ id=" + id + " ]";
    }
}
