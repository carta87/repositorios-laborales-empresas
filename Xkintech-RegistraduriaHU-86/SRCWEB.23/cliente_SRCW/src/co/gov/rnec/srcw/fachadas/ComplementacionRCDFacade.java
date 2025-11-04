/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.complementacion.rcd.ComplementacionRCDDatos;
import co.gov.rnec.srcw.operaciones.complementacion.ProcesoComplementacionRCD;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FAchada para la complementacion de rcd al web serice
 * @author jdsanchez
 */
public class ComplementacionRCDFacade {
    private static final Logger LOG = Logger.getLogger(ComplementacionRCDFacade.class.getName());
    
    private static ComplementacionRCDFacade instance;

    public ComplementacionRCDFacade() {
    }
    
    public static ComplementacionRCDFacade getInstance() {
        if (instance == null) {
            synchronized (ComplementacionRCDFacade.class) {
                if (instance == null) {
                    instance = new ComplementacionRCDFacade();
                }
            }
        }
        
        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la petición de complementar un registro rcd .
     * 
     * @param datos información de las notas a vincular .
     * @return Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     * @throws WebServiceInvocationException 
     */
    public Long complementacionRCD(ComplementacionRCDDatos datos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "Complementacion RCD");
        if (datos != null) {
            return ProcesoComplementacionRCD.complementacionRCD(datos);
        } else {
            Object[] messageArguments = {"datos complementación rcd"};
            throw new WebServiceInvocationException(Utilidades.messageBundle(Constantes.FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
    
    
}
