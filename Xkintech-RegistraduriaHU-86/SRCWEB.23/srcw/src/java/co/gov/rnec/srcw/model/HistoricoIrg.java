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
 * @author LEONARDO HERRERA
 */
@Entity
@Table(name = "historicoirg")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "HistoricoIrg.findAll", query = "SELECT h FROM HistoricoIrg h")
    , @NamedQuery(name = "HistoricoIrg.findById", query = "SELECT h FROM HistoricoIrg h WHERE h.id = :id")
    , @NamedQuery(name = "HistoricoIrg.findByArchivo", query = "SELECT h FROM HistoricoIrg h WHERE h.archivo = :archivo")
    , @NamedQuery(name = "HistoricoIrg.findByFecha", query = "SELECT h FROM HistoricoIrg h WHERE h.fecha = :fecha")
    , @NamedQuery(name = "HistoricoIrg.findByMenorFecha", query = "SELECT h FROM HistoricoIrg h WHERE h.fecha <= :fecha")
    , @NamedQuery(name = "HistoricoIrg.findByBorrado", query = "SELECT h FROM HistoricoIrg h WHERE h.borrado = :borrado")})
public class HistoricoIrg implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Basic(optional = false)
    @Column(name = "archivo")
    private String archivo;
    @Basic(optional = false)
    @Column(name = "fecha")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;
    @Basic(optional = false)
    @Column(name = "borrado")
    private int borrado;

    public HistoricoIrg() {
    }

    public HistoricoIrg(Integer id) {
        this.id = id;
    }

    public HistoricoIrg(Integer id, String archivo, Date fecha, short borrado) {
        this.id = id;
        this.archivo = archivo;
        this.fecha = fecha;
        this.borrado = borrado;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getArchivo() {
        return archivo;
    }

    public void setArchivo(String archivo) {
        this.archivo = archivo;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getBorrado() {
        return borrado;
    }

    public void setBorrado(int borrado) {
        this.borrado = borrado;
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
        if (!(object instanceof HistoricoIrg)) {
            return false;
        }
        HistoricoIrg other = (HistoricoIrg) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.HistoricoIrg[ id=" + id + " ]";
    }
    
}
