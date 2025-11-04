/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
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

/**
 *
 * @author LEONARDO HERRERA
 */
@Entity
@Table(name = "horarioingreso")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "HorarioIngreso.findAll", query = "SELECT h FROM HorarioIngreso h")
    , @NamedQuery(name = "HorarioIngreso.findByHOICodigo", query = "SELECT h FROM HorarioIngreso h WHERE h.hOICodigo = :hOICodigo")
    , @NamedQuery(name = "HorarioIngreso.findByHOIDescripcion", query = "SELECT h FROM HorarioIngreso h WHERE h.hOIDescripcion = :hOIDescripcion")
    , @NamedQuery(name = "HorarioIngreso.findByHOIHoraInicial", query = "SELECT h FROM HorarioIngreso h WHERE h.hOIHoraInicial = :hOIHoraInicial")
    , @NamedQuery(name = "HorarioIngreso.findByHOIHoraFinal", query = "SELECT h FROM HorarioIngreso h WHERE h.hOIHoraFinal = :hOIHoraFinal")
    , @NamedQuery(name = "HorarioIngreso.findByHOIEstado", query = "SELECT h FROM HorarioIngreso h WHERE h.hOIEstado = :hOIEstado")})
public class HorarioIngreso implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "HOICodigo")
    private Integer hOICodigo;
    
    @Basic(optional = false)
    @Column(name = "HOIDescripcion")
    private String hOIDescripcion;
    
    @Basic(optional = false)
    @Column(name = "HOIHoraInicial")
    private String hOIHoraInicial;
    
    @Basic(optional = false)
    @Column(name = "HOIHoraFinal")
    private String hOIHoraFinal;
    
    @Basic(optional = false)
    @Column(name = "HOIEstado")
    private String hOIEstado;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idHorario", fetch = FetchType.LAZY)
    private List<SgrGrupo> sgrGrupoList;

    public HorarioIngreso() {
    }

    public HorarioIngreso(Integer hOICodigo) {
        this.hOICodigo = hOICodigo;
    }

    public HorarioIngreso(Integer hOICodigo, String hOIDescripcion, String hOIHoraInicial, String hOIHoraFinal, String hOIEstado) {
        this.hOICodigo = hOICodigo;
        this.hOIDescripcion = hOIDescripcion;
        this.hOIHoraInicial = hOIHoraInicial;
        this.hOIHoraFinal = hOIHoraFinal;
        this.hOIEstado = hOIEstado;
    }

    public Integer getHOICodigo() {
        return hOICodigo;
    }

    public void setHOICodigo(Integer hOICodigo) {
        this.hOICodigo = hOICodigo;
    }

    public String getHOIDescripcion() {
        return hOIDescripcion;
    }

    public void setHOIDescripcion(String hOIDescripcion) {
        this.hOIDescripcion = hOIDescripcion;
    }

    public String getHOIHoraInicial() {
        return hOIHoraInicial;
    }

    public void setHOIHoraInicial(String hOIHoraInicial) {
        this.hOIHoraInicial = hOIHoraInicial;
    }

    public String getHOIHoraFinal() {
        return hOIHoraFinal;
    }

    public void setHOIHoraFinal(String hOIHoraFinal) {
        this.hOIHoraFinal = hOIHoraFinal;
    }

    public String getHOIEstado() {
        return hOIEstado;
    }

    public void setHOIEstado(String hOIEstado) {
        this.hOIEstado = hOIEstado;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (hOICodigo != null ? hOICodigo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof HorarioIngreso)) {
            return false;
        }
        HorarioIngreso other = (HorarioIngreso) object;
        if ((this.hOICodigo == null && other.hOICodigo != null) || (this.hOICodigo != null && !this.hOICodigo.equals(other.hOICodigo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.HorarioIngreso[ hOICodigo=" + hOICodigo + " ]";
    }

    @XmlTransient
    public List<SgrGrupo> getSgrGrupoList() {
        return sgrGrupoList;
    }

    public void setSgrGrupoList(List<SgrGrupo> sgrGrupoList) {
        this.sgrGrupoList = sgrGrupoList;
    }
    
}
