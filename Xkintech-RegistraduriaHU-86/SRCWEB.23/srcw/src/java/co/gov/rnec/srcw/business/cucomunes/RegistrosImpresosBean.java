/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.model.Rcn;
import java.io.Serializable;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

/**
 *
 * @author Camilo
 */
@ManagedBean
@SessionScoped
public class RegistrosImpresosBean implements Serializable{

    private Rcn registroRcnImpreso;

    /**
     * Creates a new instance of RegistrosImpresosBean
     */
    public RegistrosImpresosBean() {
    }

    public Rcn getRegistroRcnImpreso() {
        return registroRcnImpreso;
    }

    public void setRegistroRcnImpreso(Rcn registroRcnImpreso) {
        this.registroRcnImpreso = registroRcnImpreso;
    }

}
