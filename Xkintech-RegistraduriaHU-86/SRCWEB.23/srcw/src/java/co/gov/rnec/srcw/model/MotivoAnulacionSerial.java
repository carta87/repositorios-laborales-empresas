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
 * <p></p>
 * <p>Fecha de Creación: 11/06/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "motivoAnulacionSerial")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "MotivoAnulacionSerial.findAll", query = "SELECT m FROM MotivoAnulacionSerial m"),
    @NamedQuery(name = "MotivoAnulacionSerial.findByCodMotivoAnulacionSerial", query = "SELECT m FROM MotivoAnulacionSerial m WHERE m.codMotivoAnulacionSerial = :codMotivoAnulacionSerial"),
    @NamedQuery(name = "MotivoAnulacionSerial.findByDescripcion", query = "SELECT m FROM MotivoAnulacionSerial m WHERE m.descripcion = :descripcion")})
public class MotivoAnulacionSerial implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codMotivoAnulacionSerial")
    private Character codMotivoAnulacionSerial;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "motivoAnulacion", fetch = FetchType.LAZY)
    private List<RangoSerialesAnulados> rangoSerialesAnuladosList;
    
    public MotivoAnulacionSerial() {
    }
    
    public MotivoAnulacionSerial(Character codMotivoAnulacionSerial) {
        this.codMotivoAnulacionSerial = codMotivoAnulacionSerial;
    }
    
    public Character getCodMotivoAnulacionSerial() {
        return codMotivoAnulacionSerial;
    }
    
    public void setCodMotivoAnulacionSerial(Character codMotivoAnulacionSerial) {
        this.codMotivoAnulacionSerial = codMotivoAnulacionSerial;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    @XmlTransient
    public List<RangoSerialesAnulados> getRangoSerialesAnuladosList() {
        return rangoSerialesAnuladosList;
    }
    
    public void setRangoSerialesAnuladosList(List<RangoSerialesAnulados> rangoSerialesAnuladosList) {
        this.rangoSerialesAnuladosList = rangoSerialesAnuladosList;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codMotivoAnulacionSerial != null ? codMotivoAnulacionSerial.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof MotivoAnulacionSerial)) {
            return false;
        }
        MotivoAnulacionSerial other = (MotivoAnulacionSerial) object;
        if ((this.codMotivoAnulacionSerial == null && other.codMotivoAnulacionSerial != null) || (this.codMotivoAnulacionSerial != null && !this.codMotivoAnulacionSerial.equals(other.codMotivoAnulacionSerial))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.MotivoAnulacionSerial[ codMotivoAnulacionSerial=" + codMotivoAnulacionSerial + " ]";
    }
}
