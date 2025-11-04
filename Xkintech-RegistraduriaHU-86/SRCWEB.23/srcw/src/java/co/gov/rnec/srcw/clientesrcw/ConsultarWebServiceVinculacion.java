/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.business.dto.vinculacion.ANIRCNVinculacionDTO;
import co.gov.rnec.srcw.fachadas.ConsultaVinculacionFacade;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * Controlador de consumo de cliente de webservice de consulta de vinculación.
 * @author ljreyes
 */
public class ConsultarWebServiceVinculacion {
    
    private static final ConsultaVinculacionFacade CONSULTA_FACADE_INSTANCE = ConsultaVinculacionFacade.getInstance();
    
    /**
     * Realiza la consulta del RCN vinculado al nuip suministrado.
     * 
     * @param nuip
     *        número de cédula de ciudadanía a consultar.
     * 
     * @return datos de identificación del rcn vinculado.
     * 
     * @throws WebServiceInvocationException 
     */
    public static ANIRCNVinculacionDTO consultarVinculacionNuip(long nuip) throws WebServiceInvocationException {
        return Adaptador.adaptaConsultaVinculacion(CONSULTA_FACADE_INSTANCE.consultarVinculacion(String.valueOf(nuip)));
    }
}
