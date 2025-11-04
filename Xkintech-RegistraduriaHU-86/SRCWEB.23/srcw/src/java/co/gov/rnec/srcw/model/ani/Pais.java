/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;

/**
 * <p>
 * Clase modelo para los paises.
 * <br>
 * Fecha de Creación: 13/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated usar clase {@link co.gov.rnec.srcw.model.Pais Pais}.
 */
@Deprecated
public class Pais implements Serializable {
    private static final long serialVersionUID = 2L;
    
    private Integer pAIId;
    
    private String pAIEstado;
    
    private String pAIDescr;
    
    public static final String PAIS_ACTIVO = "AC";
    public static final String PAIS_INACTIVO = "IN";
    
    public Pais() {
    }
    
    public Pais(Integer pAIId) {
        this.pAIId = pAIId;
    }
    
    public Pais(Integer pAIId, String pAIDescr) {
        this.pAIId = pAIId;
        this.pAIDescr = pAIDescr;
    }
    
    public Pais(Integer pAIId, String pAIDescr, String pAIEstado) {
        this.pAIId = pAIId;
        this.pAIDescr = pAIDescr;
        this.pAIEstado = pAIEstado;
    }
    
    public Integer getPAIId() {
        return pAIId;
    }
    
    public void setPAIId(Integer pAIId) {
        this.pAIId = pAIId;
    }
    
    public String getPAIEstado() {
        return pAIEstado;
    }
    
    public void setPAIEstado(String pAIEstado) {
        this.pAIEstado = pAIEstado;
    }
    
    public String getPAIDescr() {
        return pAIDescr;
    }
    
    public void setPAIDescr(String pAIDescr) {
        this.pAIDescr = pAIDescr;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (pAIId != null ? pAIId.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Pais)) {
            return false;
        }
        Pais other = (Pais) object;
        if ((this.pAIId == null && other.pAIId != null) || (this.pAIId != null && !this.pAIId.equals(other.pAIId))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.Pais[ pAIId=" + pAIId + " ]";
    }
}
