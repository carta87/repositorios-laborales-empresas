/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones.complementacion;

import co.gov.rnec.srcw.manejadores.ManejoComplementacionRCN;
import co.gov.rnec.srcw.modelos.complementacion.rcn.ComplementacionRCNDatos;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.complementacion.rcn.ComplementacionRCNPort;
import ws.operaciones.complementacion.rcn.ComplementacionRCNRequest;
import ws.operaciones.complementacion.rcn.ComplementacionRCNResponse;
import ws.operaciones.complementacion.rcn.ComplementacionRcnService;
import ws.operaciones.complementacion.rcn.ObjectFactory;
import ws.operaciones.complementacion.rcn.Ok;

/**
 * En esta clase se realizan las solicitudes de complementacion para rcn al werb services de complementacion rcn
 * @author jdsanchez
 */
public class ProcesoComplementacionRCN {
    
    private static final Logger LOG = Logger.getLogger(ProcesoComplementacionRCN.class.getName());
    
    public static Long complementacionRCN(ComplementacionRCNDatos datosComplementacionRCN) throws WebServiceInvocationException {
        ComplementacionRCNRequest request;
        try{
            request = new ComplementacionRCNRequest();
            request.setComplementacionRCN(ManejoComplementacionRCN.crearObjetoComplementacionRCN(datosComplementacionRCN));
            return getRespuestaComplementacionRCN(request);
        } finally {
            request = null;
        }
    }
    
    private static Long getRespuestaComplementacionRCN(ComplementacionRCNRequest request) throws WebServiceInvocationException {
        ComplementacionRcnService service = new ComplementacionRcnService();
        ComplementacionRCNPort port = service.getComplementacionRCNPortPort();
        
        ComplementacionRCNResponse respuesta; 
        
        try {
            request.setCliente(ManejoComplementacionRCN.getClienteInfo());
            dtoToStringConsulta(request);
            
            respuesta = port.complementacionRCN(request);
            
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
    private static void dtoToStringConsulta(ComplementacionRCNRequest request) {
        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ComplementacionRCNRequest> je = objectFactory.createComplementacionRCNRequest(request);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ComplementacionRCNRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            String trama = writer.toString();
            LOG.log(Level.FINE, trama);
        } catch (JAXBException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
}
