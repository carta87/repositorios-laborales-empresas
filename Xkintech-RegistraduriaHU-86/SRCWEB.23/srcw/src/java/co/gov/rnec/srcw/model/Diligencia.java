/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "diligencia")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Diligencia.findAll", query = "SELECT d FROM Diligencia d order by nombreDiligencia"),
    @NamedQuery(name = "Diligencia.findByCodDiligencia", query = "SELECT d FROM Diligencia d WHERE d.codDiligencia = :codDiligencia"),
    @NamedQuery(name = "Diligencia.findByNombreDiligencia", query = "SELECT d FROM Diligencia d WHERE d.nombreDiligencia = :nombreDiligencia")})
public class Diligencia implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "codDiligencia")
    private String codDiligencia;
    @Column(name = "nombreDiligencia")
    private String nombreDiligencia;
    @OneToMany(mappedBy = "codDiligencia", fetch = FetchType.LAZY)
    private List<RDDiligenciaAntecedente> rDDiligenciaAntecedenteList;

    public Diligencia() {
    }

    public Diligencia(String codDiligencia) {
        this.codDiligencia = codDiligencia;
    }

    public String getCodDiligencia() {
        return codDiligencia;
    }

    public void setCodDiligencia(String codDiligencia) {
        this.codDiligencia = codDiligencia;
    }

    public String getNombreDiligencia() {
        return nombreDiligencia;
    }

    public void setNombreDiligencia(String nombreDiligencia) {
        this.nombreDiligencia = nombreDiligencia;
    }

    @XmlTransient
    public List<RDDiligenciaAntecedente> getRDDiligenciaAntecedenteList() {
        return rDDiligenciaAntecedenteList;
    }

    public void setRDDiligenciaAntecedenteList(List<RDDiligenciaAntecedente> rDDiligenciaAntecedenteList) {
        this.rDDiligenciaAntecedenteList = rDDiligenciaAntecedenteList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codDiligencia != null ? codDiligencia.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Diligencia)) {
            return false;
        }
        Diligencia other = (Diligencia) object;
        if ((this.codDiligencia == null && other.codDiligencia != null) || (this.codDiligencia != null && !this.codDiligencia.equals(other.codDiligencia))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Diligencia[ codDiligencia=" + codDiligencia + " ]";
    }

}
