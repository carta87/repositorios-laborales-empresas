/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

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
 * @author LEONARDO HERRERA
 */
@Entity
@Table(name = "diaingreso")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "DiaIngreso.findAll", query = "SELECT d FROM DiaIngreso d")
    , @NamedQuery(name = "DiaIngreso.findByIdDiaIngreso", query = "SELECT d FROM DiaIngreso d WHERE d.idDiaIngreso = :idDiaIngreso")
    , @NamedQuery(name = "DiaIngreso.findByHOICodigo", query = "SELECT d FROM DiaIngreso d WHERE d.hOICodigo = :hOICodigo")
    , @NamedQuery(name = "DiaIngreso.findByHOICodigoDiaIngreso", query = "SELECT d FROM DiaIngreso d WHERE d.hOICodigo = :hOICodigo AND d.dia = :dia")
    , @NamedQuery(name = "DiaIngreso.findByDia", query = "SELECT d FROM DiaIngreso d WHERE d.dia = :dia")})
public class DiaIngreso implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "IdDiaIngreso")
    private Integer idDiaIngreso;
    @Column(name = "HOICodigo")
    private Integer hOICodigo;
    @Column(name = "Dia")
    private Integer dia;

    public DiaIngreso() {
    }

    public DiaIngreso(Integer idDiaIngreso) {
        this.idDiaIngreso = idDiaIngreso;
    }

    public Integer getIdDiaIngreso() {
        return idDiaIngreso;
    }

    public void setIdDiaIngreso(Integer idDiaIngreso) {
        this.idDiaIngreso = idDiaIngreso;
    }

    public Integer getHOICodigo() {
        return hOICodigo;
    }

    public void setHOICodigo(Integer hOICodigo) {
        this.hOICodigo = hOICodigo;
    }

    public Integer getDia() {
        return dia;
    }

    public void setDia(Integer dia) {
        this.dia = dia;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idDiaIngreso != null ? idDiaIngreso.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof DiaIngreso)) {
            return false;
        }
        DiaIngreso other = (DiaIngreso) object;
        if ((this.idDiaIngreso == null && other.idDiaIngreso != null) || (this.idDiaIngreso != null && !this.idDiaIngreso.equals(other.idDiaIngreso))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.DiaIngreso[ idDiaIngreso=" + idDiaIngreso + " ]";
    }
    
}
