/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.business.dto.EstadoProcesoSircVCCDTO;
import co.gov.rnec.srcw.fachadas.ConsultaEstadoFacade;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * Controlador de consumo de cliente de webservice de consulta de estado.
 * @author ljreyes
 */
public class ConsultarEstadoWebService {
    
    private static final ConsultaEstadoFacade CONSULTA_FACADE_INSTANCE = ConsultaEstadoFacade.getInstance();
    
    /**
     * Realiza la consulta de estado de una petición de vinculación, complementación o corrección..
     * 
     * @param nut
     *        número de cédula de ciudadanía a consultar.
     * 
     * @return datos de identificación del rcn vinculado.
     * 
     * @throws WebServiceInvocationException 
     */
    public static EstadoProcesoSircVCCDTO consultarEstado(long nut) throws WebServiceInvocationException {
        return Adaptador.adaptaConsultaEstado(CONSULTA_FACADE_INSTANCE.consultarEstadoProceso(nut));
    }
}
