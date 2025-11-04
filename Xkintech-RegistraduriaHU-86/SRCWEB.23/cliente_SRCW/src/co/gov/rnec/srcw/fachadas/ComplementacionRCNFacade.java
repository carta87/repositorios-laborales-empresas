/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.complementacion.rcn.ComplementacionRCNDatos;
import co.gov.rnec.srcw.operaciones.complementacion.ProcesoComplementacionRCN;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FAchada para la complementacion de rcn al web serice
 * @author jdsanchez
 */
public class ComplementacionRCNFacade {
    private static final Logger LOG = Logger.getLogger(ComplementacionRCNFacade.class.getName());
    
    private static ComplementacionRCNFacade instance;

    public ComplementacionRCNFacade() {
    }
    
    public static ComplementacionRCNFacade getInstance() {
        if (instance == null) {
            synchronized (ComplementacionRCNFacade.class) {
                if (instance == null) {
                    instance = new ComplementacionRCNFacade();
                }
            }
        }
        
        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la petición de complementar un registro rcn .
     * 
     * @param datos información de las notas a vincular .
     * @return Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     * @throws WebServiceInvocationException 
     */
    public Long complementacionRCN(ComplementacionRCNDatos datos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "Complementacion RCN");
        if (datos != null) {
            return ProcesoComplementacionRCN.complementacionRCN(datos);
        } else {
            Object[] messageArguments = {"datos complementación rcn"};
            throw new WebServiceInvocationException(Utilidades.messageBundle(Constantes.FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
    
    
}
