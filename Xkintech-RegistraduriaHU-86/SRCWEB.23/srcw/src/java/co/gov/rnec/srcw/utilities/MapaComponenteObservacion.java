/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.business.cucomunes.ObservacionesBean;
import java.io.Serializable;
import java.util.HashMap;

/**
 * Mediante esta clase se mapean las causas y observaciones asociadas con los id
 * de componentes que emplearán observaciones automáticas de fechas
 *
 * @author Sergio
 */
public class MapaComponenteObservacion implements Serializable {
    
    private HashMap<String, Integer> componenteCampo;

    public MapaComponenteObservacion(ObservacionesBean observacionesBean) {
        componenteCampo = new HashMap<String, Integer>();
        componenteCampo.put("itFechaInscripcionSerial", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()));
        componenteCampo.put("calFechaDatosIncripcionDelMatrimonio", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()));
        componenteCampo.put("itFechaInscripcionTomoFolio", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_INSCRIPCION()));
        componenteCampo.put("calFechaDatosDelMatrimonio", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO()));
        componenteCampo.put("fechaElContrayenteRCMNuevo", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE()));
        componenteCampo.put("fechaLaContrayenteRCMNuevo", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE()));
        componenteCampo.put("fechaOtorgamientoEscrituraCapitulacionesRCMNuevo", Integer.parseInt(observacionesBean.getCAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA()));
    }

    public HashMap<String, Integer> getComponenteCampo() {
        return componenteCampo;
    }

    public void setComponenteCampo(HashMap<String, Integer> componenteCampo) {
        this.componenteCampo = componenteCampo;
    }

}
