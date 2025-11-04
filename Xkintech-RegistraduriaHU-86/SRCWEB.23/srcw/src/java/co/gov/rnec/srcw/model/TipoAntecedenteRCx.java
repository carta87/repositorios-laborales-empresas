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
 * <p>
 *
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "tipoAntecedenteRCx")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoAntecedenteRCx.findAll", query = "SELECT t FROM TipoAntecedenteRCx t"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByTipoRC", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.tipoRC = :tipoRC"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByAplica", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.aplica = :aplica"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByTipoRC_Evento_Aplica", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.aplica = TRUE"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByIdTipoAntecedenteRCx", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.idTipoAntecedenteRCx = :idTipoAntecedenteRCx"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByEvento", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.tipoEventoRCx = :tipoEventoRCx AND t.tipoRC = :tipoRC AND t.aplica = :aplica ORDER BY t.tipoDocumentoAntecedente.descripcion ASC"),
    @NamedQuery(name = "TipoAntecedenteRCx.findByEventoForString", query = "SELECT t FROM TipoAntecedenteRCx t WHERE t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.tipoRC = :tipoRC AND t.aplica = :aplica ORDER BY t.tipoDocumentoAntecedente.descripcion ASC")
})
public class TipoAntecedenteRCx implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "tipoRC")
    private String tipoRC;

    @Column(name = "aplica")
    private Boolean aplica;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idTipoAntecedenteRCx")
    private Integer idTipoAntecedenteRCx;

    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;

    @JoinColumn(name = "tipoDocumentoAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDocAntecedente tipoDocumentoAntecedente;

    public TipoAntecedenteRCx() {
    }

    public TipoAntecedenteRCx(Integer idTipoAntecedenteRCx) {
        this.idTipoAntecedenteRCx = idTipoAntecedenteRCx;
    }

    public String getTipoRC() {
        return tipoRC;
    }

    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    public Boolean getAplica() {
        return aplica;
    }

    public void setAplica(Boolean aplica) {
        this.aplica = aplica;
    }

    public Integer getIdTipoAntecedenteRCx() {
        return idTipoAntecedenteRCx;
    }

    public void setIdTipoAntecedenteRCx(Integer idTipoAntecedenteRCx) {
        this.idTipoAntecedenteRCx = idTipoAntecedenteRCx;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public TipoDocAntecedente getTipoDocumentoAntecedente() {
        return tipoDocumentoAntecedente;
    }

    public void setTipoDocumentoAntecedente(TipoDocAntecedente tipoDocumentoAntecedente) {
        this.tipoDocumentoAntecedente = tipoDocumentoAntecedente;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idTipoAntecedenteRCx != null ? idTipoAntecedenteRCx.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoAntecedenteRCx)) {
            return false;
        }
        TipoAntecedenteRCx other = (TipoAntecedenteRCx) object;
        if ((this.idTipoAntecedenteRCx == null && other.idTipoAntecedenteRCx != null) || (this.idTipoAntecedenteRCx != null && !this.idTipoAntecedenteRCx.equals(other.idTipoAntecedenteRCx))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoAntecedenteRCx[ idTipoAntecedenteRCx=" + idTipoAntecedenteRCx + " ]";
    }

}
