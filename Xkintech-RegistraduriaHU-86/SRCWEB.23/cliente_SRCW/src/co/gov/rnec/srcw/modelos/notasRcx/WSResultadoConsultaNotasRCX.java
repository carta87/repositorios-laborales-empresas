/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

import java.util.List;

/**
 * Resultado del consumo del web service de consulta de notas rcx
 * @author jdsanchez
 */
public class WSResultadoConsultaNotasRCX {
    
    private WSResultado resultado;
    private List<WSRcx> rcx;

    public WSResultadoConsultaNotasRCX() {
    }

    public WSResultadoConsultaNotasRCX(WSResultado resultado, List<WSRcx> rcx) {
        this.resultado = resultado;
        this.rcx = rcx;
    }

    public List<WSRcx> getRcx() {
        return rcx;
    }

    public void setRcx(List<WSRcx> rcx) {
        this.rcx = rcx;
    }

    public WSResultado getResultado() {
        return resultado;
    }

    public void setResultado(WSResultado resultado) {
        this.resultado = resultado;
    }
    
    
    
}
