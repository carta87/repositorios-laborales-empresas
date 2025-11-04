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
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Desarrollo
 */
@Entity
@Table(name = "observacionrc")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Observacionrc.findAll", query = "SELECT o FROM Observacionrc o"),
    @NamedQuery(name = "Observacionrc.findBySerial", query = "SELECT o FROM Observacionrc o WHERE o.serial = :serial"),
    @NamedQuery(name = "Observacionrc.findByFechaInscripcion", query = "SELECT o FROM Observacionrc o WHERE o.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Observacionrc.findByTipoRC", query = "SELECT o FROM Observacionrc o WHERE o.tipoRC = :tipoRC"),
    @NamedQuery(name = "Observacionrc.findByObservacion", query = "SELECT o FROM Observacionrc o WHERE o.observacion = :observacion"),
    @NamedQuery(name = "Observacionrc.findByObservacionIRG", query = "SELECT o FROM Observacionrc o WHERE o.observacionIRG = :observacionIRG"),
    @NamedQuery(name = "Observacionrc.findByIdObservacionRC", query = "SELECT o FROM Observacionrc o WHERE o.idObservacionRC = :idObservacionRC"),
    @NamedQuery(name = "Observacionrc.findByObsernombre", query = "SELECT o FROM Observacionrc o WHERE o.obsernombre = :obsernombre")})
public class Observacionrc implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    @Column(name = "tipoRC")
    private String tipoRC;
    @Column(name = "observacion")
    private String observacion;
    @Column(name = "observacionIRG")
    private String observacionIRG;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idObservacionRC")
    private Integer idObservacionRC;
    @Column(name = "obsernombre")
    private Integer obsernombre;

    public Observacionrc() {
    }

    public Observacionrc(Integer idObservacionRC) {
        this.idObservacionRC = idObservacionRC;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getTipoRC() {
        return tipoRC;
    }

    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getObservacionIRG() {
        return observacionIRG;
    }

    public void setObservacionIRG(String observacionIRG) {
        this.observacionIRG = observacionIRG;
    }

    public Integer getIdObservacionRC() {
        return idObservacionRC;
    }

    public void setIdObservacionRC(Integer idObservacionRC) {
        this.idObservacionRC = idObservacionRC;
    }

    public Integer getObsernombre() {
        return obsernombre;
    }

    public void setObsernombre(Integer obsernombre) {
        this.obsernombre = obsernombre;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idObservacionRC != null ? idObservacionRC.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Observacionrc)) {
            return false;
        }
        Observacionrc other = (Observacionrc) object;
        if ((this.idObservacionRC == null && other.idObservacionRC != null) || (this.idObservacionRC != null && !this.idObservacionRC.equals(other.idObservacionRC))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Observacionrc[ idObservacionRC=" + idObservacionRC + " ]";
    }
    
}
