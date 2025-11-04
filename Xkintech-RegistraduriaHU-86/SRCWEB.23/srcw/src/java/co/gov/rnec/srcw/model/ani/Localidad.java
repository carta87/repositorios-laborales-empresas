/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;

/**
 * <p>
 * Clase modelo para las localidades.
 * <br>
 * Fecha de Creación: 15/12/2012
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated reemplazada por las clases {@link co.gov.rnec.srcw.model.Pais Pais}, 
 *             {@link co.gov.rnec.srcw.model.Depto Depto}, {@link co.gov.rnec.srcw.model.Mpio Mpio} 
 *             y {@link co.gov.rnec.srcw.model.Correg Correg}.
 */
@Deprecated
public class Localidad implements Serializable {
    private static final long serialVersionUID = 5L;
    
    private Long lUGId;
    
    private Integer lOCId;
    
    private String cLLTipo;
    
    private Integer pAIId;
    
    private Integer dPTId;
    
    private Integer mPIId;
    
    private String lOCDescr;
    
    private Integer lOCCodigoDane;
    
    private String lOCEstado;
    
    private String lOCObservacion;
    
    private String lOCDescrCompleta;
    
    private String lOCDescrRuta;
    
    private String lOCDescrCompletaRuta;
    
    public static final String LOCALIDAD_ACTIVA = "AC";
    public static final String LOCALIDAD_INACTIVA = "IN";
    
    public Localidad() {
    }
    
    public Localidad(Long lUGId) {
        this.lUGId = lUGId;
    }
    
    public Localidad(Long lUGId, String lOCDescr) {
        this.lUGId = lUGId;
        this.lOCDescr = lOCDescr;
    }
    
    public Localidad(Long lUGId, Integer lOCId, Integer pAIId, Integer dPTId, Integer mPIId, String lOCDescr) {
        this.lUGId = lUGId;
        this.lOCId = lOCId;
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.mPIId = mPIId;
        this.lOCDescr = lOCDescr;
    }
    
    public Localidad(Long lUGId, Integer lOCId, String cLLTipo, Integer pAIId, Integer dPTId, 
            Integer mPIId, String lOCDescr, Integer lOCCodigoDane, String lOCEstado, 
            String lOCObservacion, String lOCDescrCompleta, String lOCDescrRuta, 
            String lOCDescrCompletaRuta) {
        this.lUGId = lUGId;
        this.lOCId = lOCId;
        this.cLLTipo = cLLTipo;
        this.pAIId = pAIId;
        this.dPTId = dPTId;
        this.mPIId = mPIId;
        this.lOCDescr = lOCDescr;
        this.lOCCodigoDane = lOCCodigoDane;
        this.lOCEstado = lOCEstado;
        this.lOCObservacion = lOCObservacion;
        this.lOCDescrCompleta = lOCDescrCompleta;
        this.lOCDescrRuta = lOCDescrRuta;
        this.lOCDescrCompletaRuta = lOCDescrCompletaRuta;
    }
    
    public Long getLUGId() {
        return lUGId;
    }
    
    public void setLUGId(Long lUGId) {
        this.lUGId = lUGId;
    }

    public Integer getLOCId() {
        return lOCId;
    }

    public void setLOCId(Integer lOCId) {
        this.lOCId = lOCId;
    }

    public String getCLLTipo() {
        return cLLTipo;
    }

    public void setCLLTipo(String cLLTipo) {
        this.cLLTipo = cLLTipo;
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

    public String getLOCDescr() {
        return lOCDescr;
    }

    public void setLOCDescr(String lOCDescr) {
        this.lOCDescr = lOCDescr;
    }

    public Integer getLOCCodigoDane() {
        return lOCCodigoDane;
    }

    public void setLOCCodigoDane(Integer lOCCodigoDane) {
        this.lOCCodigoDane = lOCCodigoDane;
    }

    public String getLOCEstado() {
        return lOCEstado;
    }

    public void setLOCEstado(String lOCEstado) {
        this.lOCEstado = lOCEstado;
    }

    public String getLOCObservacion() {
        return lOCObservacion;
    }

    public void setLOCObservacion(String lOCObservacion) {
        this.lOCObservacion = lOCObservacion;
    }

    public String getLOCDescrCompleta() {
        return lOCDescrCompleta;
    }

    public void setLOCDescrCompleta(String lOCDescrCompleta) {
        this.lOCDescrCompleta = lOCDescrCompleta;
    }

    public String getLOCDescrRuta() {
        return lOCDescrRuta;
    }

    public void setLOCDescrRuta(String lOCDescrRuta) {
        this.lOCDescrRuta = lOCDescrRuta;
    }

    public String getLOCDescrCompletaRuta() {
        return lOCDescrCompletaRuta;
    }

    public void setLOCDescrCompletaRuta(String lOCDescrCompletaRuta) {
        this.lOCDescrCompletaRuta = lOCDescrCompletaRuta;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (lUGId != null ? lUGId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Localidad)) {
            return false;
        }
        Localidad other = (Localidad) object;
        if ((this.lUGId == null && other.lUGId != null) || (this.lUGId != null && !this.lUGId.equals(other.lUGId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.Localidad[ lUGId=" + lUGId + " ]";
    }
}
