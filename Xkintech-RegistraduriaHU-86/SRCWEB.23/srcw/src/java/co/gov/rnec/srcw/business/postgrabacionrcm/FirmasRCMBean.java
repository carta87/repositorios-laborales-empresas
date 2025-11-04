/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.postgrabacionrcm;

import co.gov.rnec.srcw.business.cucomunes.ObservacionesBean;
import java.io.Serializable;
import java.util.List;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

/**
 *
 * @author Camilo
 */
@ManagedBean(name = "firmasRCMBean")
@ViewScoped
public class FirmasRCMBean implements Serializable {

    @ManagedProperty(value = "#{observacionesBean}")
    private ObservacionesBean observacionesBean;

// <editor-fold desc="Validar Firmas Seleccionadas RCM" defaultstate="collapsed">
    /**
     * Valida las firmas seleccionadas por el usuario y asigna las observaciones
     * correspondientes
     *
     * @param verificacionFirmasSeleccionadasList
     */
    public void validarFirmasSeleccionadas(List<String> verificacionFirmasSeleccionadasList) {
        //System.out.println("cantidad firmas seleccionadas " + verificacionFirmasSeleccionadasList.size());
        if (verificacionFirmasSeleccionadasList.contains("FD")) {
            System.out.println("selecciono FD");
            //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DECLARANTE al registro RCM
            observacionesBean.agregarObservacionRCM(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()),
                    "Falta firma del declarante",
                    true, false);
        } else {
            //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DECLARANTE del registro RCM
            observacionesBean.eliminarObservacionRCM(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DECLARANTE()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()),
                    false);
        }

        if (verificacionFirmasSeleccionadasList.contains("FF")) {
            System.out.println("selecciono FF");
            //El sistema asigna la observacion OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO al registro RCM
            observacionesBean.agregarObservacionRCM(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()),
                    "Falta firma del funcionario que autoriza",
                    true, false);
        } else {
            //El sistema elimina la observacion OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO del registro RCM
            observacionesBean.eliminarObservacionRCM(
                    Integer.parseInt(observacionesBean.getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO()),
                    Integer.parseInt(observacionesBean.getCAMPO_RCM_ID_RCM()),
                    false);
        }
    }
     
// </editor-fold>

    public ObservacionesBean getObservacionesBean() {
        return observacionesBean;
    }

    public void setObservacionesBean(ObservacionesBean observacionesBean) {
        this.observacionesBean = observacionesBean;
    }
    
    
    
}
