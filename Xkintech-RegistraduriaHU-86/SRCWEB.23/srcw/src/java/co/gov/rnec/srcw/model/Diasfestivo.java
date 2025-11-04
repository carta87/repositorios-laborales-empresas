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
 * @author CamiloR
 */
@Entity
@Table(name = "diasfestivo")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Diasfestivo.findAll", query = "SELECT d FROM Diasfestivo d"),
    @NamedQuery(name = "Diasfestivo.findByIddiasfestivo", query = "SELECT d FROM Diasfestivo d WHERE d.iddiasfestivo = :iddiasfestivo"),
    @NamedQuery(name = "Diasfestivo.findByDateRange", query = "SELECT d FROM Diasfestivo d WHERE d.dia BETWEEN :fInicial AND :fFinal"),
    @NamedQuery(name = "Diasfestivo.findByDia", query = "SELECT d FROM Diasfestivo d WHERE d.dia = :dia")})

public class Diasfestivo implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "iddiasfestivo")
    private Integer iddiasfestivo;
    @Column(name = "dia")
    @Temporal(TemporalType.DATE)
    private Date dia;

    public Diasfestivo() {
    }

    public Diasfestivo(Integer iddiasfestivo) {
        this.iddiasfestivo = iddiasfestivo;
    }

    public Integer getIddiasfestivo() {
        return iddiasfestivo;
    }

    public void setIddiasfestivo(Integer iddiasfestivo) {
        this.iddiasfestivo = iddiasfestivo;
    }

    public Date getDia() {
        return dia;
    }

    public void setDia(Date dia) {
        this.dia = dia;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (iddiasfestivo != null ? iddiasfestivo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Diasfestivo)) {
            return false;
        }
        Diasfestivo other = (Diasfestivo) object;
        if ((this.iddiasfestivo == null && other.iddiasfestivo != null) || (this.iddiasfestivo != null && !this.iddiasfestivo.equals(other.iddiasfestivo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Diasfestivo[ iddiasfestivo=" + iddiasfestivo + " ]";
    }

}
