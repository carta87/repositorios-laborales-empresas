/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones.complementacion;

import co.gov.rnec.srcw.manejadores.ManejoComplementacionRCM;
import co.gov.rnec.srcw.modelos.complementacion.rcm.ComplementacionRCMDatos;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.complementacion.rcm.ComplementacionRCMPort;
import ws.operaciones.complementacion.rcm.ComplementacionRCMRequest;
import ws.operaciones.complementacion.rcm.ComplementacionRCMResponse;
import ws.operaciones.complementacion.rcm.ComplementacionRcmService;
import ws.operaciones.complementacion.rcm.ObjectFactory;
import ws.operaciones.complementacion.rcm.ComplementacionRcmService;
import ws.operaciones.vinculacion.Ok;

/**
 * En esta clase se realizan las solicitudes de complementacion para rcm al werb services de complementacion rcm
 * @author jdsanchez
 */
public class ProcesoComplementacionRCM {
    
    private static final Logger LOG = Logger.getLogger(ProcesoComplementacionRCM.class.getName());
    
    public static Long complementacionRCM(ComplementacionRCMDatos datosComplementacionRCM) throws WebServiceInvocationException {
        ComplementacionRCMRequest request;
        try{
            request = new ComplementacionRCMRequest();
            request.setComplementacionRCM(ManejoComplementacionRCM.crearObjetoComplemtacionRCM(datosComplementacionRCM));
            return getRespuestaComplementacionRCM(request);
        } finally {
            request = null;
        }
    }
    
    private static Long getRespuestaComplementacionRCM(ComplementacionRCMRequest request) throws WebServiceInvocationException {
        ComplementacionRcmService service = new ComplementacionRcmService();
        ComplementacionRCMPort port = service.getComplementacionRCMPortPort();
        
        ComplementacionRCMResponse respuesta; 
        
        try {
            request.setCliente(ManejoComplementacionRCM.getClienteInfo());
            dtoToStringConsulta(request);
            
            respuesta = port.complementacionRCM(request);
            
            if (respuesta == null || respuesta.getResultado() == null) {
                throw new WebServiceInvocationException(Constantes.RESPUESTA_NULA);
            }

            if (!respuesta.getResultado().getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
                throw new WebServiceInvocationException(
                        respuesta.getResultado().getCodigoRespuesta().getCodigoError().value()
                        + " "
                        + respuesta.getResultado().getCodigoRespuesta().getError());
            }

            return respuesta.getResultado().getNUT();
        } finally {
            port = null;
            service = null;
        }
    }
    
    /**
     * Convierte la petición de consumo de web service a string y lo registra en
     * el log del aplicativo.
     *
     * @param request
     */
    private static void dtoToStringConsulta(ComplementacionRCMRequest request) {
        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ComplementacionRCMRequest> je = objectFactory.createComplementacionRCMRequest(request);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ComplementacionRCMRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            String trama = writer.toString();
            LOG.log(Level.FINE, trama);
        } catch (JAXBException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
}
