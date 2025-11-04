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
@Table(name = "datosFormularioNota", catalog = "SIRCANI", schema = "")
@NamedQueries({
    @NamedQuery(name = "DatosFormularioNota.findAll", query = "SELECT d FROM DatosFormularioNota d"),
    @NamedQuery(name = "DatosFormularioNota.findByIdDatosFormularioNota", query = "SELECT d FROM DatosFormularioNota d WHERE d.idDatosFormularioNota = :idDatosFormularioNota"),
    @NamedQuery(name = "DatosFormularioNota.findByCampo", query = "SELECT d FROM DatosFormularioNota d WHERE d.campo = :campo"),
    @NamedQuery(name = "DatosFormularioNota.findByTipo", query = "SELECT d FROM DatosFormularioNota d WHERE d.tipo = :tipo"),
    @NamedQuery(name = "DatosFormularioNota.findByEventoNota", query = "SELECT d FROM DatosFormularioNota d WHERE d.tipoRC = :tipoRC AND d.tipoEventoRCx = :tipoEventoRCx and d.nota IN (:notas)")
})
public class DatosFormularioNota implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idDatosFormularioNota")
    private Long idDatosFormularioNota;
    @Column(name = "campo")
    private String campo;
    @Column(name = "tipo")
    private String tipo;
    @JoinColumn(name = "codNota", referencedColumnName = "codNota")
    @ManyToOne
    private Notas nota;
    @Column(name = "tipoRC")
    private String tipoRC;
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne
    private TipoEventoRCx tipoEventoRCx;

    public DatosFormularioNota() {
    }

    public DatosFormularioNota(Long idDatosFormularioNota) {
        this.idDatosFormularioNota = idDatosFormularioNota;
    }

    public Long getIdDatosFormularioNota() {
        return idDatosFormularioNota;
    }

    public void setIdDatosFormularioNota(Long idDatosFormularioNota) {
        this.idDatosFormularioNota = idDatosFormularioNota;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idDatosFormularioNota != null ? idDatosFormularioNota.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof DatosFormularioNota)) {
            return false;
        }
        DatosFormularioNota other = (DatosFormularioNota) object;
        if ((this.idDatosFormularioNota == null && other.idDatosFormularioNota != null) || (this.idDatosFormularioNota != null && !this.idDatosFormularioNota.equals(other.idDatosFormularioNota))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.DatosFormularioNota[ idDatosFormularioNota=" + idDatosFormularioNota + " ]";
    }

    /**
     * @return the nota
     */
    public Notas getNota() {
        return nota;
    }

    /**
     * @param nota the nota to set
     */
    public void setNota(Notas nota) {
        this.nota = nota;
    }

    /**
     * @return the tipoRC
     */
    public String getTipoRC() {
        return tipoRC;
    }

    /**
     * @param tipoRC the tipoRC to set
     */
    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    /**
     * @return the tipoEventoRCx
     */
    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    /**
     * @param tipoEventoRCx the tipoEventoRCx to set
     */
    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }
    
}
