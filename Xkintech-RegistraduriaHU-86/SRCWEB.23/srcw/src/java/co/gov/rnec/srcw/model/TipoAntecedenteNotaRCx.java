/*
 * To change this template, choose Tools | Templates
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
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "tipoAntecedenteNotaRCx")
@NamedQueries({
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findAll", query = "SELECT t FROM TipoAntecedenteNotaRCx t"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByCodNota", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.codNota = :codNota"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByTipoRC", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.tipoRC = :tipoRC"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByTipoRCOrder", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.tipoRC = :tipoRC   ORDER BY t.tipoDocAntecedente, t.codNota.descripcionNota ASC"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByAplica", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.aplica = :aplica"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByTipoRC_Evento_TipoDocAntecedente_Aplica", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.tipoDocAntecedente.codTipoDocAntecedente = :codTipoDocAntecedente AND t.aplica = TRUE"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByIdAntecedenteNota", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.idAntecedenteNota = :idAntecedenteNota"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByIdEvento", query = "SELECT t FROM TipoAntecedenteNotaRCx t INNER JOIN t.tipoDocAntecedente tda INNER JOIN t.tipoEventoRCx te WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx = :tipoEventoRCx ORDER BY tda.codTipoDocAntecedente, t.codNota.descripcionNota ASC"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByIdFormularioDocAnt", query = "SELECT t FROM TipoAntecedenteNotaRCx t INNER JOIN t.tipoDocAntecedente tda INNER JOIN t.tipoEventoRCx te WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx = :tipoEventoRCx AND tda.codTipoDocAntecedente = :codTipoDocAntecedente AND t.aplica = :aplica ORDER BY tda.codTipoDocAntecedente, t.codNota.descripcionNota ASC"),
    @NamedQuery(name = "TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", query = "SELECT t FROM TipoAntecedenteNotaRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.tipoDocAntecedente.codTipoDocAntecedente = :codTipoDocAntecedente AND t.aplica = :aplica ORDER BY t.tipoDocAntecedente.codTipoDocAntecedente, t.codNota.descripcionNota ASC")
})
public class TipoAntecedenteNotaRCx implements Serializable {

    private static final long serialVersionUID = 47L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idAntecedenteNota")
    private Integer idAntecedenteNota;

    @Column(name = "tipoRC")
    private String tipoRC;

    @Column(name = "aplica")
    private Boolean aplica;

    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(optional = false)
    private TipoEventoRCx tipoEventoRCx;

    @JoinColumn(name = "tipoDocAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne(optional = false)
    private TipoDocAntecedente tipoDocAntecedente;

    @JoinColumn(name = "codNota", referencedColumnName = "codNota")
    @ManyToOne
    private Notas codNota;

    public TipoAntecedenteNotaRCx() {
    }

    public TipoAntecedenteNotaRCx(Integer idAntecedenteNota) {
        this.idAntecedenteNota = idAntecedenteNota;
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

    public Integer getIdAntecedenteNota() {
        return idAntecedenteNota;
    }

    public void setIdAntecedenteNota(Integer idAntecedenteNota) {
        this.idAntecedenteNota = idAntecedenteNota;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public TipoDocAntecedente getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    public Notas getCodNota() {
        return codNota;
    }

    public void setCodNota(Notas codNota) {
        this.codNota = codNota;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAntecedenteNota != null ? idAntecedenteNota.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoAntecedenteNotaRCx)) {
            return false;
        }
        TipoAntecedenteNotaRCx other = (TipoAntecedenteNotaRCx) object;
        if ((this.idAntecedenteNota == null && other.idAntecedenteNota != null) || (this.idAntecedenteNota != null && !this.idAntecedenteNota.equals(other.idAntecedenteNota))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx[ idAntecedenteNota=" + idAntecedenteNota + " ]";
    }
}
