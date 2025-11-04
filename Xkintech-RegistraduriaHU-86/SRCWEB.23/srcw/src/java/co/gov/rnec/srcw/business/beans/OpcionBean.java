package co.gov.rnec.srcw.business.beans;

import java.io.Serializable;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean(name = "opcionBean")
@SessionScoped
public class OpcionBean implements Serializable {

    private String opciones;

    public OpcionBean() {
    }

    public String redireccion() {
        return opciones;
    }

    public String getOpciones() {
        return opciones;
    }

    public void setOpciones(String opciones) {
        this.opciones = opciones;
    }

}
