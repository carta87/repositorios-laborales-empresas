/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;

/**
 * <p>
 * Clase modelo para los municipios.
 * <br>
 * Fecha de Creación: 15/12/2012
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated usar clase {@link co.gov.rnec.srcw.model.Mpio Mpio}.
 */
@Deprecated
public class Municipio implements Serializable {
    private static final long serialVersionUID = 4L;
    
    private Integer pAIId;
    
    private Integer dPTId;
    
    private Integer mPIId;
    
    private String mPIDescr;
    
    private String mPIEstado;
    
    private String mPIDescrRuta;
    
    public static final String MUN_ACTIVO = "AC";
    public static final String MUN_INACTIVO = "IN";
    
    public Municipio() {
    }
    
    public Municipio(Integer pAIId, Integer dPTId, Integer mPIId) {
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.mPIId = mPIId;
    }
    
    public Municipio(Integer pAIId, Integer dPTId, Integer mPIId, String mPIDescr, String mPIEstado, String mPIDescrRuta) {
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.mPIId = mPIId;
        this.mPIDescr = mPIDescr;
        this.mPIEstado = mPIEstado;
        this.mPIDescrRuta = mPIDescrRuta;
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
    
    public Integer getMPIId() {
        return mPIId;
    }
    
    public void setMPIId(Integer mPIId) {
        this.mPIId = mPIId;
    }
    
    public String getMPIDescr() {
        return mPIDescr;
    }
    
    public void setMPIDescr(String mPIDescr) {
        this.mPIDescr = mPIDescr;
    }
    
    public String getMPIEstado() {
        return mPIEstado;
    }
    
    public void setMPIEstado(String mPIEstado) {
        this.mPIEstado = mPIEstado;
    }
    
    public String getMPIDescrRuta() {
        return mPIDescrRuta;
    }
    
    public void setMPIDescrRuta(String mPIDescrRuta) {
        this.mPIDescrRuta = mPIDescrRuta;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) pAIId;
        hash += (int) dPTId;
        hash += (int) mPIId;
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Municipio)) {
            return false;
        }
        Municipio other = (Municipio) object;
        if (this.pAIId != other.pAIId) {
            return false;
        }
        if (this.dPTId != other.dPTId) {
            return false;
        }
        if (this.mPIId != other.mPIId) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.Municipio[ pAIId=" + pAIId + ", dPTId=" + dPTId + ", mPIId=" + mPIId + " ]";
    }
}
