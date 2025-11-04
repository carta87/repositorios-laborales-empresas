/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>Modificacion:</p> 
 * <ul>
 *   <li>Se cambia el decorador del atributo vIGObservacion por @Transient</li>
 * </ul>
 * 
 * <p><b>Sergio Portilla</b> - 2018-11-23</p>
 * 
 * @author User
 */
@Entity
@Table(name = "vigencia")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Vigencia.findAll", query = "SELECT v FROM Vigencia v")
    , @NamedQuery(name = "Vigencia.findByVIGId", query = "SELECT v FROM Vigencia v WHERE v.vIGId = :vIGId")
    , @NamedQuery(name = "Vigencia.findByVIGDescr", query = "SELECT v FROM Vigencia v WHERE v.vIGDescr = :vIGDescr")})
public class Vigencia implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "VIGId")
    private Integer vIGId;
    @Basic(optional = false)
    @Column(name = "VIGDescr")
    private String vIGDescr;
    @Transient
    private String vIGObservacion;

    public Vigencia() {
    }

    public Vigencia(Integer vIGId) {
        this.vIGId = vIGId;
    }

    public Vigencia(Integer vIGId, String vIGDescr) {
        this.vIGId = vIGId;
        this.vIGDescr = vIGDescr;
    }

    public Integer getVIGId() {
        return vIGId;
    }

    public void setVIGId(Integer vIGId) {
        this.vIGId = vIGId;
    }

    public String getVIGDescr() {
        return vIGDescr;
    }

    public void setVIGDescr(String vIGDescr) {
        this.vIGDescr = vIGDescr;
    }

    public String getVIGObservacion() {
        return vIGObservacion;
    }

    public void setVIGObservacion(String vIGObservacion) {
        this.vIGObservacion = vIGObservacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (vIGId != null ? vIGId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Vigencia)) {
            return false;
        }
        Vigencia other = (Vigencia) object;
        if ((this.vIGId == null && other.vIGId != null) || (this.vIGId != null && !this.vIGId.equals(other.vIGId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Vigencia[ vIGId=" + vIGId + " ]";
    }
    
}
