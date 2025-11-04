/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;

/**
 * <p>
 * Clase modelo para los departamentos.
 * <br>
 * Fecha de Creación: 18/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated usar clase {@link co.gov.rnec.srcw.model.Depto Depto}.
 */
@Deprecated
public class Departamento implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer pAIId;
    
    private Integer dPTId;
    
    private String dPTDescr;
    
    private String dPTEstado;
    
    public static final String DPTO_ACTIVO = "AC";
    public static final String DPTO_INACTIVO = "IN";
    
    public Departamento() {
        
    }

    public Departamento(Integer pAIId, Integer dPTId) {
        this.pAIId = pAIId;
        this.dPTId = dPTId;
    }

    public Departamento(Integer pAIId, Integer dPTId, String dPTDescr) {
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.dPTDescr = dPTDescr;
    }

    public Departamento(Integer pAIId, Integer dPTId, String dPTDescr, String dPTEstado) {
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.dPTDescr = dPTDescr;
        this.dPTEstado = dPTEstado;
    }

     public Integer getPAIId() {
        return pAIId;
    }

    public void setPAIId(Integer pAIId) {
        this.pAIId = pAIId;
    }

    public Integer getDPTId() {
        return dPTId;
    }

    public void setDPTId(Integer dPTId) {
        this.dPTId = dPTId;
    }

    public String getDPTDescr() {
        return dPTDescr;
    }

    public void setDPTDescr(String dPTDescr) {
        this.dPTDescr = dPTDescr;
    }

    public String getDPTEstado() {
        return dPTEstado;
    }

    public void setDPTEstado(String dPTEstado) {
        this.dPTEstado = dPTEstado;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) pAIId;
        hash += (int) dPTId;
        
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Departamento)) {
            return false;
        }
        
        Departamento other = (Departamento) object;
        
        if (this.pAIId != other.pAIId) {
            return false;
        }
        
        if (this.dPTId != other.dPTId) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.ani.DepartamentoPK[ pAIId=" + pAIId + ", dPTId=" + dPTId + " ]";
    }
}
