/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones.complementacion;

import co.gov.rnec.srcw.manejadores.ManejoComplementacionRCD;
import co.gov.rnec.srcw.modelos.complementacion.rcd.ComplementacionRCDDatos;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.complementacion.rcd.ComplementacionRCDPort;
import ws.operaciones.complementacion.rcd.ComplementacionRCDRequest;
import ws.operaciones.complementacion.rcd.ComplementacionRCDResponse;
import ws.operaciones.complementacion.rcd.ComplementacionRcdService;
import ws.operaciones.complementacion.rcd.ObjectFactory;
import ws.operaciones.complementacion.rcd.Ok;

/**
 * En esta clase se realizan las solicitudes de complementacion para rcn al werb services de complementacion rcn
 * @author jdsanchez
 */
public class ProcesoComplementacionRCD {
    
    private static final Logger LOG = Logger.getLogger(ProcesoComplementacionRCD.class.getName());
    
    public static Long complementacionRCD(ComplementacionRCDDatos datosComplementacionRCD) throws WebServiceInvocationException {
        ComplementacionRCDRequest request;
        try{
            request = new ComplementacionRCDRequest();
            request.setComplementacionRCD(ManejoComplementacionRCD.crearObjetoComplemtacionRCD(datosComplementacionRCD));
            return getRespuestaComplementacionRCD(request);
        } finally {
            request = null;
        }
    }
    
    private static Long getRespuestaComplementacionRCD(ComplementacionRCDRequest request) throws WebServiceInvocationException {
        ComplementacionRcdService service = new ComplementacionRcdService();
        ComplementacionRCDPort port = service.getComplementacionRCDPortPort();
        
        ComplementacionRCDResponse respuesta; 
        
        try {
            request.setCliente(ManejoComplementacionRCD.getClienteInfo());
            dtoToStringConsulta(request);
            
            respuesta = port.complementacionRCD(request);
            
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
    private static void dtoToStringConsulta(ComplementacionRCDRequest request) {
        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ComplementacionRCDRequest> je = objectFactory.createComplementacionRCDRequest(request);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ComplementacionRCDRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            String trama = writer.toString();
            LOG.log(Level.FINE, trama);
        } catch (JAXBException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
}
