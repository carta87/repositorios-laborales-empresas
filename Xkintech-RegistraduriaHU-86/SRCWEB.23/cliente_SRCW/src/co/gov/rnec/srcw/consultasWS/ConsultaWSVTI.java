package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.manejadores.ManejoVTI.createCaso1;
import static co.gov.rnec.srcw.manejadores.ManejoVTI.createCaso2;
import static co.gov.rnec.srcw.manejadores.ManejoVTI.getClienteVTIInfo;
import co.gov.rnec.srcw.modelos.VTIDatos;
import static co.gov.rnec.srcw.util.Constantes.RESPUESTA_NULA;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.consultas.vti.ConsultaVTIPort;
import ws.consultas.vti.ConsultaVTIRequest;
import ws.consultas.vti.ConsultaVTIResponse;
import ws.consultas.vti.ConsultaVtiService;
import ws.consultas.vti.ObjectFactory;
import ws.consultas.vti.Ok;
import ws.consultas.vti.RegistroVTI;

/**
 * En esta clase se realizan las consultas al web service VTI
 *
 * @author José Polo
 */
public class ConsultaWSVTI {

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVTIRequest con la respuesta del request enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVTIResponse getRespuestaConsulta(ConsultaVTIRequest request) throws WebServiceInvocationException {

        ConsultaVtiService SERVICE = new ConsultaVtiService();
        ConsultaVTIPort PORT = SERVICE.getConsultaVTIPortPort();
        ConsultaVTIResponse respuesta;
        request.setCliente(getClienteVTIInfo());
        dtoToStringConsultaVTI(request);
        
        respuesta = PORT.consultaVTI(request);
        
        if (respuesta == null) {
            throw new WebServiceInvocationException(RESPUESTA_NULA);
        }

        if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
            throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value() + " " + respuesta.getCodigoRespuesta().getError());
        }

        return respuesta;
    }

    /**
     * Realiza las consultas de tipo caso 1 Morpho
     *
     * @param vtiDatos
     * @return Listado de registros RegistroVTI
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVTI> consultaCaso1VTI(VTIDatos vtiDatos) throws WebServiceInvocationException {
        ConsultaVTIRequest request = new ConsultaVTIRequest();
        request.setCaso1(createCaso1(vtiDatos));
        return getRespuestaConsulta(request).getRegistroVTI();
    }

    /**
     * Realiza las consultas de tipo caso 2 Morpho
     *
     * @param vtiDatos
     * @return Listado de registros RegistroVTI
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVTI> consultaCaso2VTI(VTIDatos vtiDatos) throws WebServiceInvocationException {
        ConsultaVTIRequest request = new ConsultaVTIRequest();
        request.setCaso2(createCaso2(vtiDatos));
        return getRespuestaConsulta(request).getRegistroVTI();
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 2 de morpho
     *
     * @param vtiDatos
     * @return Listado de registros RegistroVTI
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVTI> consultaCaso1_2VTI(VTIDatos vtiDatos) throws WebServiceInvocationException {
        ConsultaVTIRequest request = new ConsultaVTIRequest();
        request.setCaso1(createCaso1(vtiDatos));
        request.setCaso2(createCaso2(vtiDatos));
        return getRespuestaConsulta(request).getRegistroVTI();
    }

    public static void dtoToStringConsultaVTI(ConsultaVTIRequest requestVTI){

        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ConsultaVTIRequest> je = objectFactory.createConsultaVTIRequest(requestVTI);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ConsultaVTIRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            
            String trama = writer.toString();
            Logger.getLogger(ConsultaWSVTI.class.getName()).log(Level.FINE, trama);
        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVTI.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
    
}