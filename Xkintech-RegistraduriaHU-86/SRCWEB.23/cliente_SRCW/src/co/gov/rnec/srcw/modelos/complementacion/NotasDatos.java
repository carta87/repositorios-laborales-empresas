/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.complementacion;

import java.util.List;

/**
 *
 * @author jdsanchez
 */
public class NotasDatos {
    private List<NotaDatos> nota;

    public NotasDatos() {
    }

    public NotasDatos(List<NotaDatos> nota) {
        this.nota = nota;
    }
    
    

    public List<NotaDatos> getNota() {
        return nota;
    }

    public void setNota(List<NotaDatos> nota) {
        this.nota = nota;
    }
    
    
}
