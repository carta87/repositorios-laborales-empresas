/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.util.Constantes.RESPUESTA_NULA;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.cambioClave.CambioClavePort;
import ws.consultas.cambioClave.CambioClaveRequest;
import ws.consultas.cambioClave.CambioClaveResponse;
import ws.consultas.cambioClave.CambioClaveService;
import ws.consultas.cambioClave.Ok;


/**
 * En esta clase se realizan las consultas al web service CambioClave
 *
 * @author José Polo
 */
public class ConsultaWSCambioClave {
    
    /**
     * Envia el request al web service y obtiene la respuesta.
     * @param request
     * @return
     * @throws WebServiceInvocationException 
     */
    public static CambioClaveResponse getRespuestaConsulta(CambioClaveRequest request) throws WebServiceInvocationException {
        CambioClaveService service = new CambioClaveService();
        CambioClavePort port = service.getCambioClavePortPort();
        CambioClaveResponse respuesta = port.cambioClave(request);
        
        if (respuesta == null) {
            throw new WebServiceInvocationException(RESPUESTA_NULA);
        }

        if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
            throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value() + " "
                    + respuesta.getCodigoRespuesta().getError());
        }

        return respuesta;
    }
}
