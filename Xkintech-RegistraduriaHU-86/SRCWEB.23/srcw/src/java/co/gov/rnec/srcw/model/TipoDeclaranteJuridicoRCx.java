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
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "tipoDeclaranteJuridicoRCx")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findAll", query = "SELECT t FROM TipoDeclaranteJuridicoRCx t"),
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findByTipoRC", query = "SELECT t FROM TipoDeclaranteJuridicoRCx t WHERE t.tipoRC = :tipoRC"),
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findByAplica", query = "SELECT t FROM TipoDeclaranteJuridicoRCx t WHERE t.aplica = :aplica"),
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findByIdTipoDeclaranteJuridico", query = "SELECT t FROM TipoDeclaranteJuridicoRCx t WHERE t.idTipoDeclaranteJuridico = :idTipoDeclaranteJuridico"),
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findByEvento", query="SELECT t FROM TipoDeclaranteJuridicoRCx t WHERE t.tipoRC = :tipoRC and t.tipoEventoRCx = :tipoEventoRCx ORDER BY t.tipoDeclaranteJuridico.descripcion ASC"),
    @NamedQuery(name = "TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx", query = "SELECT t FROM TipoDeclaranteJuridicoRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.aplica = true ORDER BY t.tipoDeclaranteJuridico.descripcion ASC")
})
public class TipoDeclaranteJuridicoRCx implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "tipoRC")
    private String tipoRC;
    
    @Column(name = "aplica")
    private Boolean aplica;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idTipoDeclaranteJuridico")
    private Integer idTipoDeclaranteJuridico;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;
    
    @JoinColumn(name = "tipoDeclaranteJuridico", referencedColumnName = "codTipoDeclaranteJuridico")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private TipoDeclaranteJuridico tipoDeclaranteJuridico;

    public TipoDeclaranteJuridicoRCx() {
    }

    public TipoDeclaranteJuridicoRCx(Integer idTipoDeclaranteJuridico) {
        this.idTipoDeclaranteJuridico = idTipoDeclaranteJuridico;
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

    public Integer getIdTipoDeclaranteJuridico() {
        return idTipoDeclaranteJuridico;
    }

    public void setIdTipoDeclaranteJuridico(Integer idTipoDeclaranteJuridico) {
        this.idTipoDeclaranteJuridico = idTipoDeclaranteJuridico;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public TipoDeclaranteJuridico getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(TipoDeclaranteJuridico tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idTipoDeclaranteJuridico != null ? idTipoDeclaranteJuridico.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoDeclaranteJuridicoRCx)) {
            return false;
        }
        TipoDeclaranteJuridicoRCx other = (TipoDeclaranteJuridicoRCx) object;
        if ((this.idTipoDeclaranteJuridico == null && other.idTipoDeclaranteJuridico != null) || (this.idTipoDeclaranteJuridico != null && !this.idTipoDeclaranteJuridico.equals(other.idTipoDeclaranteJuridico))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoDeclaranteJuridicoRCx[ idTipoDeclaranteJuridico=" + idTipoDeclaranteJuridico + " ]";
    }

}
