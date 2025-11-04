/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p></p>
 * <p>Fecha de Creación: 6/05/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "RDDiligenciaAntecedente")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "RDDiligenciaAntecedente.findAll", query = "SELECT r FROM RDDiligenciaAntecedente r order by tipoDocumentoAntecedente.descripcion"),
    @NamedQuery(name = "RDDiligenciaAntecedente.findByAplica", query = "SELECT r FROM RDDiligenciaAntecedente r WHERE r.aplica = :aplica"),
    @NamedQuery(name = "RDDiligenciaAntecedente.findByIdDiligenciaAntecedente", query = "SELECT r FROM RDDiligenciaAntecedente r WHERE r.idDiligenciaAntecedente = :idDiligenciaAntecedente")})
public class RDDiligenciaAntecedente implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idDiligenciaAntecedente")
    private Integer idDiligenciaAntecedente;
    @Column(name = "aplica")
    private Boolean aplica;
    @JoinColumn(name = "tipoOficina", referencedColumnName = "tipoOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoOficina tipoOficina;
    @JoinColumn(name = "tipoDocumentoAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDocAntecedente tipoDocumentoAntecedente;
    @JoinColumn(name = "codDiligencia", referencedColumnName = "codDiligencia")
    @ManyToOne(fetch = FetchType.EAGER)
    private Diligencia codDiligencia;

    public RDDiligenciaAntecedente() {
    }

    public RDDiligenciaAntecedente(Integer idDiligenciaAntecedente) {
        this.idDiligenciaAntecedente = idDiligenciaAntecedente;
    }

    public Boolean getAplica() {
        return aplica;
    }

    public void setAplica(Boolean aplica) {
        this.aplica = aplica;
    }

    public Integer getIdDiligenciaAntecedente() {
        return idDiligenciaAntecedente;
    }

    public void setIdDiligenciaAntecedente(Integer idDiligenciaAntecedente) {
        this.idDiligenciaAntecedente = idDiligenciaAntecedente;
    }

    public TipoOficina getTipoOficina() {
        return tipoOficina;
    }

    public void setTipoOficina(TipoOficina tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public TipoDocAntecedente getTipoDocumentoAntecedente() {
        return tipoDocumentoAntecedente;
    }

    public void setTipoDocumentoAntecedente(TipoDocAntecedente tipoDocumentoAntecedente) {
        this.tipoDocumentoAntecedente = tipoDocumentoAntecedente;
    }

    public Diligencia getCodDiligencia() {
        return codDiligencia;
    }

    public void setCodDiligencia(Diligencia codDiligencia) {
        this.codDiligencia = codDiligencia;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idDiligenciaAntecedente != null ? idDiligenciaAntecedente.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof RDDiligenciaAntecedente)) {
            return false;
        }
        RDDiligenciaAntecedente other = (RDDiligenciaAntecedente) object;
        if ((this.idDiligenciaAntecedente == null && other.idDiligenciaAntecedente != null) || (this.idDiligenciaAntecedente != null && !this.idDiligenciaAntecedente.equals(other.idDiligenciaAntecedente))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.RDDiligenciaAntecedente[ idDiligenciaAntecedente=" + idDiligenciaAntecedente + " ]";
    }

}
