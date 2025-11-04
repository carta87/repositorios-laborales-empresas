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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Camilo
 */
@Entity
@Table(name = "boletaCitacionNumero")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Boletacitacionnumero.findAll", query = "SELECT b FROM Boletacitacionnumero b"),
    @NamedQuery(name = "Boletacitacionnumero.findById", query = "SELECT b FROM Boletacitacionnumero b WHERE b.id = :id"),
    @NamedQuery(name = "Boletacitacionnumero.findByCodOficina", query = "SELECT b FROM Boletacitacionnumero b WHERE b.codOficina = :codOficina"),
    @NamedQuery(name = "Boletacitacionnumero.findByAnio", query = "SELECT b FROM Boletacitacionnumero b WHERE b.anio = :anio"),
    @NamedQuery(name = "Boletacitacionnumero.findByCodOficinaANDAnio", query = "SELECT b FROM Boletacitacionnumero b WHERE b.codOficina = :codOficina AND b.anio = :anio"),
    @NamedQuery(name = "Boletacitacionnumero.findByConsecutivo", query = "SELECT b FROM Boletacitacionnumero b WHERE b.consecutivo = :consecutivo")})
public class Boletacitacionnumero implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Column(name = "codOficina")
    private String codOficina;
    @Column(name = "anio")
    private Integer anio;
    @Column(name = "consecutivo")
    private Integer consecutivo;

    public Boletacitacionnumero() {
    }

    public Boletacitacionnumero(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(Integer consecutivo) {
        this.consecutivo = consecutivo;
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
        if (!(object instanceof Boletacitacionnumero)) {
            return false;
        }
        Boletacitacionnumero other = (Boletacitacionnumero) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Boletacitacionnumero[ id=" + id + " ]";
    }

}
