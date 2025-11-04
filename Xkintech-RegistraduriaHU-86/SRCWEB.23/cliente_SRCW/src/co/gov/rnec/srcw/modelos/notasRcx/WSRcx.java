/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

/**
 *
 * @author jdsanchez
 */
public class WSRcx {
    
    private WSNAFSIRG nafs;
    private WSNotasRCx2 notas;

    public WSRcx() {
    }

    public WSRcx(WSNAFSIRG nafs, WSNotasRCx2 notas) {
        this.nafs = nafs;
        this.notas = notas;
    }

    public WSNotasRCx2 getNotas() {
        return notas;
    }

    public void setNotas(WSNotasRCx2 notas) {
        this.notas = notas;
    }

    public WSNAFSIRG getNafs() {
        return nafs;
    }

    public void setNafs(WSNAFSIRG nafs) {
        this.nafs = nafs;
    }
    
    
    
}
