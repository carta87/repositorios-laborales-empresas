/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.business.dto.RcnDTO;
import co.gov.rnec.srcw.business.fachadas.IFachadaSRCW;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Rcn;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import org.primefaces.context.RequestContext;

/**
 *
 * @author Sergio
 */
@ManagedBean
@ViewScoped
public class ValidarExistenciaRCx {

    private RcnDTO RcnDTO;
    private Rcn rcn;
    private IFachadaSRCW fachada;

    /**
     * Creates a new instance of ValidarExistenciaRCx
     */
    public ValidarExistenciaRCx() {
    }

    public void validarExistenciaDeUnRcn() {
        RcnDTO = new RcnDTO();
        String estado = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
        // estado = CodigosTabla.TIPO_Estado_Rcn.getCodigo();
        String msg = null;
        // postGrabacionDataModel = new PostGrabacionDataModel(RcnDTO);
        if (rcn != null && rcn.getNumeroDocIdentidadInscrito() != null
                && rcn.getNumeroDocIdentidadInscrito().length() > 0) {
//            RcnDTO = fachada.validarExistenciaDeUnRcn(
//                    rcn.getNumeroDocIdentidadInscrito(), estado);

            if (RcnDTO != null
                    && RcnDTO.getNumeroDocIdentidadInscrito() != null) {
                msg = "El inscrito existe";
//                message = new FacesMessage(FacesMessage.SEVERITY_INFO,
//                        "Alerta", msg);
//                // FacesContext.getCurrentInstance().addMessage(null, message);
//                RequestContext.getCurrentInstance()
//                        .showMessageInDialog(message);

            }
        }

    }

}
