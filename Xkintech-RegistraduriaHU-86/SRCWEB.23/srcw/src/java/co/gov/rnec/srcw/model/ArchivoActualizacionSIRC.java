/*
 * To change this template, choose Tools | Templates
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
//import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

import org.hibernate.annotations.GenericGenerator;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "archivoActualizacionSIRC")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ArchivoActualizacionSIRC.findAll", query = "SELECT a FROM ArchivoActualizacionSIRC a"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findById", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.id = :id"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findByNombreArchProcesado", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.nombreArchProcesado = :nombreArchProcesado"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findByNumRegArchivo", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.numRegArchivo = :numRegArchivo"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findByNumRegCreado", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.numRegCreado = :numRegCreado"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findByNumRegActualizado", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.numRegActualizado = :numRegActualizado"),
    @NamedQuery(name = "ArchivoActualizacionSIRC.findByFechaEjecucionActualizacion", query = "SELECT a FROM ArchivoActualizacionSIRC a WHERE a.fechaEjecucionActualizacion = :fechaEjecucionActualizacion")})
public class ArchivoActualizacionSIRC implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GenericGenerator(name="RegASIRCGen",strategy="increment")
    @GeneratedValue(generator="RegASIRCGen")
    //@GeneratedValue(strategy=GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "nombreArchProcesado")
    private String nombreArchProcesado;
    
    @Column(name = "numRegArchivo")
    private BigInteger numRegArchivo;
    
    @Column(name = "numRegCreado")
    private BigInteger numRegCreado;
    
    @Column(name = "numRegActualizado")
    private BigInteger numRegActualizado;
    
    @Column(name = "fechaEjecucionActualizacion")
    @Temporal(TemporalType.DATE)
    private Date fechaEjecucionActualizacion;
    
    public ArchivoActualizacionSIRC() {
    }
    
    public ArchivoActualizacionSIRC(Long id) {
        this.id = id;
    }
    
    public ArchivoActualizacionSIRC(Long id, String nombreArchProcesado) {
        this.id = id;
        this.nombreArchProcesado = nombreArchProcesado;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombreArchProcesado() {
        return nombreArchProcesado;
    }
    
    public void setNombreArchProcesado(String nombreArchProcesado) {
        this.nombreArchProcesado = nombreArchProcesado;
    }
    
    public BigInteger getNumRegArchivo() {
        return numRegArchivo;
    }
    
    public void setNumRegArchivo(BigInteger numRegArchivo) {
        this.numRegArchivo = numRegArchivo;
    }
    
    public BigInteger getNumRegCreado() {
        return numRegCreado;
    }
    
    public void setNumRegCreado(BigInteger numRegCreado) {
        this.numRegCreado = numRegCreado;
    }
    
    public BigInteger getNumRegActualizado() {
        return numRegActualizado;
    }
    
    public void setNumRegActualizado(BigInteger numRegActualizado) {
        this.numRegActualizado = numRegActualizado;
    }
    
    public Date getFechaEjecucionActualizacion() {
        return fechaEjecucionActualizacion;
    }
    
    public void setFechaEjecucionActualizacion(Date fechaEjecucionActualizacion) {
        this.fechaEjecucionActualizacion = fechaEjecucionActualizacion;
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
        if (!(object instanceof ArchivoActualizacionSIRC)) {
            return false;
        }
        ArchivoActualizacionSIRC other = (ArchivoActualizacionSIRC) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ArchivoActualizacionSIRC[ id=" + id + " ]";
    }
}
