/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.consultasWS.ConsultaVinculacion;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaVinculacion;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fachada para las consultas de vinculacion al web service.
 *
 * @author ljreyes
 */
public class ConsultaVinculacionFacade {
    private static final Logger LOG = Logger.getLogger(ConsultaVinculacionFacade.class.getName());
    
    private static ConsultaVinculacionFacade instance;
    
    /**
     * Constructor principal de la clase
     */
    private ConsultaVinculacionFacade() {
        
    }
    
    public static ConsultaVinculacionFacade getInstance() {
        synchronized (ConsultaEstadoFacade.class) {
            if (instance == null) {
                instance = new ConsultaVinculacionFacade();
            }
        }
        
        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la consulta sobre vincunación para un nuip/nip.
     * @param nuipNip
     *        nuip/nip a consultar.
     * @return objeto {@code WSResultadoConsultaVinculacion} con la información base del registro 
     *         civil de nacimiento vinculado al nuip/nip.
     * @throws WebServiceInvocationException 
     */
    public WSResultadoConsultaVinculacion consultarVinculacion(String nuipNip) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVinculacion");
        if (nuipNip != null && !nuipNip.trim().isEmpty()) {
            return ConsultaVinculacion.consultarVinculacion(nuipNip);
        } else {
            Object[] messageArguments = {"nuip/nip"};
            throw new WebServiceInvocationException(Utilidades.messageBundle(Constantes.FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
