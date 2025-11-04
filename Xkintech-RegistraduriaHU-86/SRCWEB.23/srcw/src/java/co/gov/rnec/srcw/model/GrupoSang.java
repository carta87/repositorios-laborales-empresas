/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "grupoSang")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "GrupoSang.findAll", query = "SELECT g FROM GrupoSang g ORDER BY g.grupoSangPK.grupoSang ASC"),
    @NamedQuery(name = "GrupoSang.findByGrupoSang", query = "SELECT g FROM GrupoSang g WHERE g.grupoSangPK.grupoSang = :grupoSang"),
    @NamedQuery(name = "GrupoSang.findByGrupoSangPK", query = "SELECT g FROM GrupoSang g WHERE g.grupoSangPK = :grupoSangPK"),
    @NamedQuery(name = "GrupoSang.findByEquivalencia", query = "SELECT g from GrupoSang g WHERE g.equivalenciaSirc = :equivalenciaSirc")
})
public class GrupoSang implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Objeto {@link co.gov.rnec.srcw.model.GrupoSangPK GrupoSangPK} con la Llave primaria de la tabla grupoSang. */
    @EmbeddedId
    protected GrupoSangPK grupoSangPK;
    
    /** Código del sistema antiguo para el grupo sanguíneo. */
    private String equivalenciaSirc;
    
    /** Listado de rcn asociados al grupo sanguíneo. */
    @OneToMany(mappedBy = "grupoSang", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    /**
     * <p>Inicializa un objeto {@code GrupoSang} vacio.</p>
     */
    public GrupoSang() {
    }
    
    /**
     * <p>Inicializa un objeto {@code GrupoSang} con la llave primaria (compuesta por el grupo saguíneo y el factor rh).</p>
     * @param grupoSangPK objeto {@link co.gov.rnec.srcw.model.GrupoSangPK GrupoSangPK}
     *                    con el grupo sanguíneo y el factor RH.
     */
    public GrupoSang(GrupoSangPK grupoSangPK) {
        this.grupoSangPK = grupoSangPK;
    }
    
    /**
     * <p>Inicializa un objeto {@code GrupoSang} con el grupo saguíneo y el factor rh.</p>
     * @param grupoSang grupo sanguíneo.
     * @param factorRh factor RH.
     */
    public GrupoSang(String grupoSang, String factorRh) {
        this.grupoSangPK = new GrupoSangPK(grupoSang, factorRh);
    }
    
    /**
     * <p>Inicializa un objeto {@code GrupoSang} con el código del grupo sanguíneo en el sistema sirc.</p>
     * @param equivalenciaSirc código del grupo sanguíneo en el sistema sirc.
     */
    public GrupoSang(String equivalenciaSirc) {
        this.equivalenciaSirc = equivalenciaSirc;
    }
    
    /**
     * <p>Inicializa un objeto {@code GrupoSang} con el grupo saguíneo, el factor rh y la equivalencia.</p>
     * @param grupoSang grupo sanguíneo.
     * @param factorRh factor RH.
     * @param equivalenciaSirc código del grupo sanguíneo en el sistema sirc
     */
    public GrupoSang(String grupoSang, String factorRh, String equivalenciaSirc) {
        this.grupoSangPK = new GrupoSangPK(grupoSang, factorRh);
        this.equivalenciaSirc = equivalenciaSirc;
    }
    
    /**
     * <p>Retorna la llave primaria del objeto (compuesta por el grupo saguíneo y el factor rh).</p>
     * @return {@link #grupoSangPK}.
     */
    public GrupoSangPK getGrupoSangPK() {
        return grupoSangPK;
    }
    
    /**
     * <p>Establece la llave primaria del objeto (compuesta por el grupo saguíneo y el factor rh).</p>
     * @param grupoSangPK objeto {@link co.gov.rnec.srcw.model.GrupoSangPK GrupoSangPK}
     *                    con el grupo sanguíneo y el factor RH.
     */
    public void setGrupoSangPK(GrupoSangPK grupoSangPK) {
        this.grupoSangPK = grupoSangPK;
    }
    
    /**
     * <p>Retorna el valor del código del grupo sanguíneo del sistema sirc.<p>
     * @return {@link #equivalenciaSirc}.
     */
    public String getEquivalenciaSirc() {
        return equivalenciaSirc;
    }
    
    /**
     * <p>Establece el valor del código del grupo sanguíneo del sistema sirc.<p>
     * @param equivalenciaSirc código del grupo sanguíneo.
     */
    public void setEquivalenciaSirc(String equivalenciaSirc) {
        this.equivalenciaSirc = equivalenciaSirc;
    }
    
    /**
     * <p>Retorna la lista de rcn con el grupo sanguíneo.</p>
     * @return {@link #rcnList}.
     */
    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }
    
    /**
     * <p>Establece la lista de rcn con el grupo sanguíneo.</p>
     * @param rcnList lista de rcn.
     */
    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (grupoSangPK != null ? grupoSangPK.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GrupoSang)) {
            return false;
        }
        GrupoSang other = (GrupoSang) object;
        if ((this.grupoSangPK == null && other.grupoSangPK != null) || (this.grupoSangPK != null && !this.grupoSangPK.equals(other.grupoSangPK))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.GrupoSang[ grupoSangPK=" + grupoSangPK + " ]";
    }
}
