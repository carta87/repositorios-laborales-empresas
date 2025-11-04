/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

import java.util.List;

/**
 *
 * @author jdsanchez
 */
public class WSNotasRCx2 {
    
    private List<WSNotaRCx2> nota;

    public WSNotasRCx2() {
    }  
    
    public WSNotasRCx2(List<WSNotaRCx2> nota) {
        this.nota = nota;
    }

    public List<WSNotaRCx2> getNota() {
        return nota;
    }

    public void setNota(List<WSNotaRCx2> nota) {
        this.nota = nota;
    }
    
    
    
}
