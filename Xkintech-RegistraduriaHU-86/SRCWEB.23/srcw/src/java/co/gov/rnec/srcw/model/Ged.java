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
 * @author User
 */
@Entity
@Table(name = "ged")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Ged.findAll", query = "SELECT g FROM Ged g")
    , @NamedQuery(name = "Ged.findById", query = "SELECT g FROM Ged g WHERE g.id = :id")
    , @NamedQuery(name = "Ged.findByIdPaquete", query = "SELECT g FROM Ged g WHERE g.idPaquete = :idPaquete")
    , @NamedQuery(name = "Ged.findByTipoRcx", query = "SELECT g FROM Ged g WHERE g.tipoRcx = :tipoRcx")
    , @NamedQuery(name = "Ged.findByRegistros", query = "SELECT g FROM Ged g WHERE g.registros = :registros")
    , @NamedQuery(name = "Ged.findByFehaCrea", query = "SELECT g FROM Ged g WHERE g.fehaCrea = :fehaCrea")})
public class Ged implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Column(name = "idPaquete")
    private Integer idPaquete;
    @Column(name = "tipoRcx")
    private String tipoRcx;
    @Column(name = "registros")
    private Integer registros;
    @Column(name = "fehaCrea")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fehaCrea;

    public Ged() {
    }

    public Ged(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdPaquete() {
        return idPaquete;
    }

    public void setIdPaquete(Integer idPaquete) {
        this.idPaquete = idPaquete;
    }

    public String getTipoRcx() {
        return tipoRcx;
    }

    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    public Integer getRegistros() {
        return registros;
    }

    public void setRegistros(Integer registros) {
        this.registros = registros;
    }

    public Date getFehaCrea() {
        return fehaCrea;
    }

    public void setFehaCrea(Date fehaCrea) {
        this.fehaCrea = fehaCrea;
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
        if (!(object instanceof Ged)) {
            return false;
        }
        Ged other = (Ged) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Ged[ id=" + id + " ]";
    }
    
}
