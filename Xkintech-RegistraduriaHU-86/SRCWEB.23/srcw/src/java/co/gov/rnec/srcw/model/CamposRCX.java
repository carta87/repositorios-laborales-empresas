/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author Henry
 */
@Entity
@Table(name = "camposRCX")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CamposRCX.findAll", query = "SELECT c FROM CamposRCX c"),
    @NamedQuery(name = "CamposRCX.findByIdCampo", query = "SELECT c FROM CamposRCX c WHERE c.idCampo = :idCampo"),
    @NamedQuery(name = "CamposRCX.findByNombreTipoRcx", query = "SELECT c FROM CamposRCX c WHERE c.nombre = :nombre AND c.tipoRCX = :tipoRCX"),
    @NamedQuery(name = "CamposRCX.findByTipoRcx", query = "SELECT c FROM CamposRCX c WHERE c.tipoRCX = :tipoRCX")})
public class CamposRCX implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idCampo")
    private Integer idCampo;
    @Lob
    @Column(name = "nombre")
    private String nombre;
    @Lob
    @Column(name = "tipoRCX")
    private String tipoRCX;
    
    @OneToMany(mappedBy = "idCampo", fetch = FetchType.LAZY)
    private List<ObservacionesRCD> observacionesRCDList;
    @OneToMany(mappedBy = "idCampo", fetch = FetchType.EAGER)
    private Set<ObservacionesRCN> observacionesRCNList;
    @OneToMany(mappedBy = "idCampo", fetch = FetchType.EAGER)
    private Set<ObservacionesRCM> observacionesRCMList;

    public CamposRCX() {
    }

    public CamposRCX(Integer idCampo) {
        this.idCampo = idCampo;
    }

    public Integer getIdCampo() {
        return idCampo;
    }

    public void setIdCampo(Integer idCampo) {
        this.idCampo = idCampo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipoRCX() {
        return tipoRCX;
    }

    public void setTipoRCX(String tipoRCX) {
        this.tipoRCX = tipoRCX;
    }

    @XmlTransient
    public List<ObservacionesRCD> getObservacionesRCDList() {
        return observacionesRCDList;
    }

    public void setObservacionesRCDList(List<ObservacionesRCD> observacionesRCDList) {
        this.observacionesRCDList = observacionesRCDList;
    }

    @XmlTransient
    public Set<ObservacionesRCN> getObservacionesRCNList() {
        return observacionesRCNList;
    }

    public void setObservacionesRCNList(Set<ObservacionesRCN> observacionesRCNList) {
        this.observacionesRCNList = observacionesRCNList;
    }

    @XmlTransient
    public Set<ObservacionesRCM> getObservacionesRCMList() {
        return observacionesRCMList;
    }

    public void setObservacionesRCMList(Set<ObservacionesRCM> observacionesRCMList) {
        this.observacionesRCMList = observacionesRCMList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idCampo != null ? idCampo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CamposRCX)) {
            return false;
        }
        CamposRCX other = (CamposRCX) object;
        if ((this.idCampo == null && other.idCampo != null) || (this.idCampo != null && !this.idCampo.equals(other.idCampo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.CamposRCX[ idCampo=" + idCampo + " ]";
    }
    
}
