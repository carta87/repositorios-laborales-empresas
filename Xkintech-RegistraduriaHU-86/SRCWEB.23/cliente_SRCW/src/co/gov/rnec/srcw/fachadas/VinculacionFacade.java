/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.VinculacionDatos;
import co.gov.rnec.srcw.operaciones.ProcesoVinculacion;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fachada para la vinculacion al web service
 * 
 * @author ljreyes
 */
public class VinculacionFacade {
    private static final Logger LOG = Logger.getLogger(VinculacionFacade.class.getName());
    
    private static VinculacionFacade instance;
    
    private VinculacionFacade() {
        
    }
    
    public static VinculacionFacade getInstance() {
        if (instance == null) {
            synchronized (VNIPRCNFacade.class) {
                if (instance == null) {
                    instance = new VinculacionFacade();
                }
            }
        }
        
        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la petición de vincunación para de una cédula con un rcn.
     * 
     * @param datos información de cédula y rcn a vincular.
     * @return Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     * @throws WebServiceInvocationException 
     */
    public Long vincularNuip(VinculacionDatos datos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "vincular");
        if (datos != null) {
            return ProcesoVinculacion.vincularNuip(datos);
        } else {
            Object[] messageArguments = {"datos vinculación"};
            throw new WebServiceInvocationException(Utilidades.messageBundle(Constantes.FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
