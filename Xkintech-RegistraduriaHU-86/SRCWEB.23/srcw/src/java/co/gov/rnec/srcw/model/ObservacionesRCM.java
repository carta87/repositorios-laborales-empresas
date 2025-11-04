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
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Henry
 */
@Entity
@Table(name = "observacionesRCM")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ObservacionesRCM.findAll", query = "SELECT o FROM ObservacionesRCM o"),
    @NamedQuery(name = "ObservacionesRCM.findById", query = "SELECT o FROM ObservacionesRCM o WHERE o.id = :id"),
    @NamedQuery(name = "ObservacionesRCM.findByIdRcm", query = "SELECT o FROM ObservacionesRCM o WHERE o.idRCM = :idRCM"),
    @NamedQuery(name = "ObservacionesRCM.findByFechaInscripcion", query = "SELECT o FROM ObservacionesRCM o WHERE o.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ObservacionesRCM.findByAsignadaPorSistema", query = "SELECT o FROM ObservacionesRCM o WHERE o.asignadaPorSistema = :asignadaPorSistema")})
public class ObservacionesRCM implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Lob
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    @Lob
    @Column(name = "comentario")
    private String comentario;
    @Column(name = "asignadaPorSistema")
    private Boolean asignadaPorSistema;
    @JoinColumn(name = "codObservacion", referencedColumnName = "codObservacion")
    @ManyToOne(fetch = FetchType.EAGER)
    private Observaciones codObservacion;
    @JoinColumn(name = "idCampo", referencedColumnName = "idCampo")
    @ManyToOne(fetch = FetchType.EAGER)
    private CamposRCX idCampo;
    @Basic(optional = false)
    @Column(name = "idRCM")
    private Integer idRCM;

    public ObservacionesRCM() {
    }

    public ObservacionesRCM(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Boolean getAsignadaPorSistema() {
        return asignadaPorSistema;
    }

    public void setAsignadaPorSistema(Boolean asignadaPorSistema) {
        this.asignadaPorSistema = asignadaPorSistema;
    }

    public Observaciones getCodObservacion() {
        return codObservacion;
    }

    public void setCodObservacion(Observaciones codObservacion) {
        this.codObservacion = codObservacion;
    }

    public CamposRCX getIdCampo() {
        return idCampo;
    }

    public void setIdCampo(CamposRCX idCampo) {
        this.idCampo = idCampo;
    }

    public Integer getIdRCM() {
        return idRCM;
    }

    public void setIdRCM(Integer idRCM) {
        this.idRCM = idRCM;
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
        if (!(object instanceof ObservacionesRCM)) {
            return false;
        }
        ObservacionesRCM other = (ObservacionesRCM) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ObservacionesRCM[ id=" + id + " ]";
    }

}
