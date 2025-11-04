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
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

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
@Cache(usage=CacheConcurrencyStrategy.READ_ONLY)
@Table(name = "tipoDocRCx")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoDocRCx.findAll", query = "SELECT t FROM TipoDocRCx t"),
    @NamedQuery(name = "TipoDocRCx.findByTipoRC", query = "SELECT t FROM TipoDocRCx t WHERE t.tipoRC = :tipoRC"),
    @NamedQuery(name = "TipoDocRCx.findByAplica", query = "SELECT t FROM TipoDocRCx t WHERE t.aplica = :aplica"),
    @NamedQuery(name = "TipoDocRCx.findByImplicadoRCx_aplica", query = "SELECT t FROM TipoDocRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.implicado.codImplicados = :implicado AND t.aplica = TRUE"),
    @NamedQuery(name = "TipoDocRCx.findByIdTipoDocRCx", query = "SELECT t FROM TipoDocRCx t WHERE t.idTipoDocRCx = :idTipoDocRCx"),
    @NamedQuery(name = "TipoDocRCx.findByEvento", query = "SELECT t FROM TipoDocRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx = :tipoEventoRCx ORDER BY t.implicado.codImplicados, t.tipoDoc.descripcion ASC"),
    @NamedQuery(name = "TipoDocRCx.findByImplicadoRCx", query = "SELECT t FROM TipoDocRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx = :tipoEventoRCx AND t.implicado = :implicado"),
    @NamedQuery(name = "TipoDocRCx.findByIdImplicadoRCx", query = "SELECT t FROM TipoDocRCx t WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx AND t.implicado.codImplicados = :implicado AND t.aplica = true ORDER BY t.tipoDoc.descripcion ASC")
})
public class TipoDocRCx implements Serializable {

    private static final long serialVersionUID = 1L;
    @Column(name = "tipoRC")
    private String tipoRC;

    @Column(name = "aplica")
    private Boolean aplica;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idTipoDocRCx")
    private Integer idTipoDocRCx;

    @JoinColumn(name = "tipoDoc", referencedColumnName = "claseDoc")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private ClaseDoc tipoDoc;

    @JoinColumn(name = "implicado", referencedColumnName = "codImplicados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Implicados implicado;

    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;

    public TipoDocRCx() {
        this.implicado = new Implicados();
        this.tipoEventoRCx = new TipoEventoRCx();
    }

    public TipoDocRCx(String tipoRC, Boolean aplica, Integer idTipoDocRCx, ClaseDoc tipoDoc, Implicados implicado, TipoEventoRCx tipoEventoRCx) {
        this.tipoRC = tipoRC;
        this.aplica = aplica;
        this.idTipoDocRCx = idTipoDocRCx;
        this.tipoDoc = tipoDoc;
        this.implicado = implicado;
        this.tipoEventoRCx = tipoEventoRCx;
    }
    
    

    public TipoDocRCx(Integer idTipoDocRCx) {
        this.idTipoDocRCx = idTipoDocRCx;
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

    public Integer getIdTipoDocRCx() {
        return idTipoDocRCx;
    }

    public void setIdTipoDocRCx(Integer idTipoDocRCx) {
        this.idTipoDocRCx = idTipoDocRCx;
    }

    public ClaseDoc getTipoDoc() {
        return tipoDoc;
    }

    public void setTipoDoc(ClaseDoc tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public Implicados getImplicado() {
        return implicado;
    }

    public void setImplicado(Implicados implicado) {
        this.implicado = implicado;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idTipoDocRCx != null ? idTipoDocRCx.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoDocRCx)) {
            return false;
        }
        TipoDocRCx other = (TipoDocRCx) object;
        if ((this.idTipoDocRCx == null && other.idTipoDocRCx != null) || (this.idTipoDocRCx != null && !this.idTipoDocRCx.equals(other.idTipoDocRCx))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoDocRCx[ idTipoDocRCx=" + idTipoDocRCx + " ]";
    }

}
