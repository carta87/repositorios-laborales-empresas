/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.complementacion.rcm.ComplementacionRCMDatos;
import co.gov.rnec.srcw.operaciones.complementacion.ProcesoComplementacionRCM;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FAchada para la complementacion de rcm al web serice
 * @author jdsanchez
 */
public class ComplementacionRCMFacade {
    private static final Logger LOG = Logger.getLogger(ComplementacionRCMFacade.class.getName());
    
    private static ComplementacionRCMFacade instance;

    public ComplementacionRCMFacade() {
    }
    
    public static ComplementacionRCMFacade getInstance() {
        if (instance == null) {
            synchronized (ComplementacionRCMFacade.class) {
                if (instance == null) {
                    instance = new ComplementacionRCMFacade();
                }
            }
        }
        
        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la petición de complementar un registro rcm .
     * 
     * @param datos información de las notas a vincular .
     * @return Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     * @throws WebServiceInvocationException 
     */
    public Long complementacionRCM(ComplementacionRCMDatos datos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "Complementacion RCM");
        if (datos != null) {
            return ProcesoComplementacionRCM.complementacionRCM(datos);
        } else {
            Object[] messageArguments = {"datos complementación rcm"};
            throw new WebServiceInvocationException(Utilidades.messageBundle(Constantes.FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
    
    
}
