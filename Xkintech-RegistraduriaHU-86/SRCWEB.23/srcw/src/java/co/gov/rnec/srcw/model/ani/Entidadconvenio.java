/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import java.math.BigInteger;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Cristian Chaparro A.
 */
@Entity
@Table(name = "entidadconvenio", catalog = "ani", schema = "")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Entidadconvenio.findAll", query = "SELECT e FROM Entidadconvenio e"),
    @NamedQuery(name = "Entidadconvenio.findByEntidadConvenioPK", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK.eNTCId = :eNTCId AND e.entidadconvenioPK.eNTCTipoEntidad = :eNTCTipoEntidad"),
    @NamedQuery(name = "Entidadconvenio.findByLUGId", query = "SELECT e FROM Entidadconvenio e WHERE e.lUGId = :lUGId"),
    @NamedQuery(name = "Entidadconvenio.findByENTCId", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK.eNTCId = :eNTCId ORDER BY e.eNTCDescr ASC"),
    @NamedQuery(name = "Entidadconvenio.findByENTCTipoEntidad", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK.eNTCTipoEntidad = :eNTCTipoEntidad"),
    @NamedQuery(name = "Entidadconvenio.findByTipoId", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK.eNTCTipoEntidad = :eNTCTipoEntidad and e.entidadconvenioPK.eNTCId = :eNTCId"),
    @NamedQuery(name = "Entidadconvenio.findByENTCDependenciaId", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCDependenciaId = :eNTCDependenciaId"),
    @NamedQuery(name = "Entidadconvenio.findByENTCDescr", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCDescr = :eNTCDescr"),
    @NamedQuery(name = "Entidadconvenio.findByENTCDependenciaDescr", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCDependenciaDescr = :eNTCDependenciaDescr"),
    @NamedQuery(name = "Entidadconvenio.findByENTCDireccion", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCDireccion = :eNTCDireccion"),
    @NamedQuery(name = "Entidadconvenio.findByENTCTelefono", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCTelefono = :eNTCTelefono"),
    @NamedQuery(name = "Entidadconvenio.findByENTCContacto", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCContacto = :eNTCContacto"),
    @NamedQuery(name = "Entidadconvenio.findByENTCArea", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCArea = :eNTCArea"),
    @NamedQuery(name = "Entidadconvenio.findByENTCEstado", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCEstado = :eNTCEstado"),
    @NamedQuery(name = "Entidadconvenio.findByENTCObservacion", query = "SELECT e FROM Entidadconvenio e WHERE e.eNTCObservacion = :eNTCObservacion"),
    @NamedQuery(name = "Entidadconvenio.findByEntidad", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK IN (:entidad) ORDER BY e.eNTCDescr ASC")
})
public class Entidadconvenio implements Serializable {
    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected EntidadconvenioPK entidadconvenioPK;
    @Column(name = "LUGId")
    private BigInteger lUGId;
    @Column(name = "ENTCDependenciaId")
    private Integer eNTCDependenciaId;
    @Column(name = "ENTCDescr")
    private String eNTCDescr;
    @Column(name = "ENTCDependenciaDescr")
    private String eNTCDependenciaDescr;
    @Column(name = "ENTCDireccion")
    private String eNTCDireccion;
    @Column(name = "ENTCTelefono")
    private String eNTCTelefono;
    @Column(name = "ENTCContacto")
    private String eNTCContacto;
    @Column(name = "ENTCArea")
    private String eNTCArea;
    @Column(name = "ENTCEstado")
    private String eNTCEstado;
    @Column(name = "ENTCObservacion")
    private String eNTCObservacion;
    @Lob
    @Column(name = "ENTCEncabezado")
    private String eNTCEncabezado;

    
    public Entidadconvenio() {
    }

    public Entidadconvenio(EntidadconvenioPK entidadconvenioPK) {
        this.entidadconvenioPK = entidadconvenioPK;
    }

    public Entidadconvenio(int eNTCId, String eNTCTipoEntidad) {
        this.entidadconvenioPK = new EntidadconvenioPK(eNTCId, eNTCTipoEntidad);
    }

    public EntidadconvenioPK getEntidadconvenioPK() {
        return entidadconvenioPK;
    }

    public void setEntidadconvenioPK(EntidadconvenioPK entidadconvenioPK) {
        this.entidadconvenioPK = entidadconvenioPK;
    }

    public BigInteger getLUGId() {
        return lUGId;
    }

    public void setLUGId(BigInteger lUGId) {
        this.lUGId = lUGId;
    }

    public Integer getENTCDependenciaId() {
        return eNTCDependenciaId;
    }

    public void setENTCDependenciaId(Integer eNTCDependenciaId) {
        this.eNTCDependenciaId = eNTCDependenciaId;
    }

    public String getENTCDescr() {
        return eNTCDescr;
    }

    public void setENTCDescr(String eNTCDescr) {
        this.eNTCDescr = eNTCDescr;
    }

    public String getENTCDependenciaDescr() {
        return eNTCDependenciaDescr;
    }

    public void setENTCDependenciaDescr(String eNTCDependenciaDescr) {
        this.eNTCDependenciaDescr = eNTCDependenciaDescr;
    }

    public String getENTCDireccion() {
        return eNTCDireccion;
    }

    public void setENTCDireccion(String eNTCDireccion) {
        this.eNTCDireccion = eNTCDireccion;
    }

    public String getENTCTelefono() {
        return eNTCTelefono;
    }

    public void setENTCTelefono(String eNTCTelefono) {
        this.eNTCTelefono = eNTCTelefono;
    }

    public String getENTCContacto() {
        return eNTCContacto;
    }

    public void setENTCContacto(String eNTCContacto) {
        this.eNTCContacto = eNTCContacto;
    }

    public String getENTCArea() {
        return eNTCArea;
    }

    public void setENTCArea(String eNTCArea) {
        this.eNTCArea = eNTCArea;
    }

    public String getENTCEstado() {
        return eNTCEstado;
    }

    public void setENTCEstado(String eNTCEstado) {
        this.eNTCEstado = eNTCEstado;
    }

    public String getENTCObservacion() {
        return eNTCObservacion;
    }

    public void setENTCObservacion(String eNTCObservacion) {
        this.eNTCObservacion = eNTCObservacion;
    }

    public String getENTCEncabezado() {
        return eNTCEncabezado;
    }

    public void setENTCEncabezado(String eNTCEncabezado) {
        this.eNTCEncabezado = eNTCEncabezado;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (entidadconvenioPK != null ? entidadconvenioPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Entidadconvenio)) {
            return false;
        }
        Entidadconvenio other = (Entidadconvenio) object;
        if ((this.entidadconvenioPK == null && other.entidadconvenioPK != null) || (this.entidadconvenioPK != null && !this.entidadconvenioPK.equals(other.entidadconvenioPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.Entidadconvenio[ entidadconvenioPK=" + entidadconvenioPK + " ]";
    }
    
}
