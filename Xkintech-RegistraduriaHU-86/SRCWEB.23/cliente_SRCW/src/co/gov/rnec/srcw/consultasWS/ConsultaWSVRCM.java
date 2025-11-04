package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.manejadores.ManejoRCM.createCaso1;
import static co.gov.rnec.srcw.manejadores.ManejoRCM.createCaso2;
import static co.gov.rnec.srcw.manejadores.ManejoRCM.createCaso3;
import static co.gov.rnec.srcw.manejadores.ManejoRCM.getClienteRCMInfo;
import co.gov.rnec.srcw.modelos.RCMDatos;
import static co.gov.rnec.srcw.util.Constantes.RESPUESTA_NULA;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.consultas.vrcm.ConsultaVRCMPort;
import ws.consultas.vrcm.ConsultaVRCMRequest;
import ws.consultas.vrcm.ConsultaVRCMResponse;
import ws.consultas.vrcm.ConsultaVrcmService;
import ws.consultas.vrcm.ObjectFactory;
import ws.consultas.vrcm.Ok;
import ws.consultas.vrcm.RegistroVRCM;

/**
 * En esta clase se realizan las consultas al web service VRCM
 * @author José Polo
 */
public class ConsultaWSVRCM {
    
    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVRCMResponse con la respuesta del request enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVRCMResponse getRespuestaConsulta(ConsultaVRCMRequest request) throws WebServiceInvocationException {
        ConsultaVrcmService SERVICE = new ConsultaVrcmService();
        ConsultaVRCMPort PORT = SERVICE.getConsultaVRCMPortPort();
        ConsultaVRCMResponse respuesta;
        request.setCliente(getClienteRCMInfo());
        dtoToStringConsultaVRCM(request);
        
        respuesta = PORT.consultaVRCM(request);

        if (respuesta == null) {
            throw new WebServiceInvocationException(RESPUESTA_NULA);
        }

        if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
            throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value()
                    + " " + respuesta.getCodigoRespuesta().getError());
        }

        return respuesta;
    }
    
    /**
     * Realiza las consultas de tipo caso 1 Morpho
     *
     * @param rcmDatos
     * @return Listado de registros RegistroVRCM
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCM> consultaCaso1RCM(RCMDatos rcmDatos) throws WebServiceInvocationException {
        ConsultaVRCMRequest request = new ConsultaVRCMRequest();
        request.setCaso1(createCaso1(rcmDatos));
        return getRespuestaConsulta(request).getRegistroVRCM();
    }

    /**
     * Realiza las consultas de tipo caso 2 Morpho
     *
     * @param rcmDatos
     * @return Listado de registros RegistroVRCM
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCM> consultaCaso2RCM(RCMDatos rcmDatos) throws WebServiceInvocationException {
        ConsultaVRCMRequest request = new ConsultaVRCMRequest();
        request.setCaso2(createCaso2(rcmDatos));
        return getRespuestaConsulta(request).getRegistroVRCM();
    }

    /**
     * Realiza las consultas de tipo caso 3 Morpho
     *
     * @param rcmDatos
     * @return Listado de registros RegistroVRCM
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCM> consultaCaso3RCM(RCMDatos rcmDatos) throws WebServiceInvocationException {
        ConsultaVRCMRequest request = new ConsultaVRCMRequest();
        request.setCaso3(createCaso3(rcmDatos));
        return getRespuestaConsulta(request).getRegistroVRCM();
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 2 de Morpho
     *
     * @param rcmDatos
     * @return Listado de registros RegistroVRCM
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCM> consultaCaso1_2RCM(RCMDatos rcmDatos) throws WebServiceInvocationException {
        ConsultaVRCMRequest request = new ConsultaVRCMRequest();
        request.setCaso1(createCaso1(rcmDatos));
        List<RegistroVRCM> registroVRCMList = getRespuestaConsulta(request).getRegistroVRCM();
        
        if (registroVRCMList == null || registroVRCMList.isEmpty()) {
            request.setCaso1(null);
            request.setCaso2(createCaso2(rcmDatos));
            List<RegistroVRCM> registroVRCMListNAF = getRespuestaConsulta(request).getRegistroVRCM();
            registroVRCMList = new ArrayList<>();
            for(RegistroVRCM vrcm : registroVRCMListNAF){                
                if(vrcm.getSerial().equals(rcmDatos.getSerial())) {
                    registroVRCMList.add(vrcm);
                }
            }
        }

        return registroVRCMList;
    }

    public static void dtoToStringConsultaVRCM(ConsultaVRCMRequest requestVRCM) {

        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ConsultaVRCMRequest> je = objectFactory.createConsultaVRCMRequest(requestVRCM);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ConsultaVRCMRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            
            String trama = writer.toString();
            Logger.getLogger(ConsultaWSVRCM.class.getName()).log(Level.FINE, trama);
        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVRCM.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
    
}
