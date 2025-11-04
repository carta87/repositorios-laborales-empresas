/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * <p>
 * Clase definida como llave primaria para la entidad {@link co.gov.rnec.srcw.model.GrupoSang GrupoSang}.
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Embeddable
public class GrupoSangPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "grupoSang")
    private String grupoSang;
    
    @Basic(optional = false)
    @Column(name = "factorRh")
    private String factorRh;

    public GrupoSangPK() {
    }

    public GrupoSangPK(String grupoSang, String factorRh) {
        this.grupoSang = grupoSang;
        this.factorRh = factorRh;
    }

    public String getGrupoSang() {
        return grupoSang;
    }

    public void setGrupoSang(String grupoSang) {
        this.grupoSang = grupoSang;
    }

    public String getFactorRh() {
        return factorRh;
    }

    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (grupoSang != null ? grupoSang.hashCode() : 0);
        hash += (factorRh != null ?  factorRh.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GrupoSangPK)) {
            return false;
        }
        GrupoSangPK other = (GrupoSangPK) object;
        if ((this.grupoSang == null && other.grupoSang != null) || (this.grupoSang != null && !this.grupoSang.equals(other.grupoSang))) {
            return false;
        }
        if ((this.factorRh == null && other.factorRh != null) || (this.factorRh != null && !this.factorRh.equals(other.factorRh))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.GrupoSangPK[ grupoSang=" + grupoSang + ", factorRh=" + factorRh + " ]";
    }
}
