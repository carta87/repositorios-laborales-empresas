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
@Table(name = "observacionesRCN")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ObservacionesRCN.findAll", query = "SELECT o FROM ObservacionesRCN o"),
    @NamedQuery(name = "ObservacionesRCN.findById", query = "SELECT o FROM ObservacionesRCN o WHERE o.id = :id"),
    @NamedQuery(name = "ObservacionesRCN.findByIdRcn", query = "SELECT o FROM ObservacionesRCN o WHERE o.idRCN = :idRCN"),
    @NamedQuery(name = "ObservacionesRCN.deleteByIdRcn", query = "DELETE FROM ObservacionesRCN o WHERE o.idRCN = :idRCN"),
    @NamedQuery(name = "ObservacionesRCN.findByFechaInscripcion", query = "SELECT o FROM ObservacionesRCN o WHERE o.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ObservacionesRCN.findByAsignadaPorSistema", query = "SELECT o FROM ObservacionesRCN o WHERE o.asignadaPorSistema = :asignadaPorSistema")})
public class ObservacionesRCN implements Serializable {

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
    @JoinColumn(name = "idCampo", referencedColumnName = "idCampo")
    @ManyToOne(fetch = FetchType.EAGER)
    private CamposRCX idCampo;
    @JoinColumn(name = "codObservacion", referencedColumnName = "codObservacion")
    @ManyToOne(fetch = FetchType.EAGER)
    private Observaciones codObservacion;
    @Column(name = "idRCN")
    private Integer idRCN;

    public ObservacionesRCN() {
    }

    public ObservacionesRCN(Integer id) {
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

    public CamposRCX getIdCampo() {
        return idCampo;
    }

    public void setIdCampo(CamposRCX idCampo) {
        this.idCampo = idCampo;
    }

    public Observaciones getCodObservacion() {
        return codObservacion;
    }

    public void setCodObservacion(Observaciones codObservacion) {
        this.codObservacion = codObservacion;
    }

    public Integer getIdRCN() {
        return idRCN;
    }

    public void setIdRCN(Integer idRCN) {
        this.idRCN = idRCN;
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
        if (!(object instanceof ObservacionesRCN)) {
            return false;
        }
        ObservacionesRCN other = (ObservacionesRCN) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ObservacionesRCN[ id=" + id + " ]";
    }

}
