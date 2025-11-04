package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.manejadores.ManejoRCD.createCaso1;
import static co.gov.rnec.srcw.manejadores.ManejoRCD.createCaso2;
import static co.gov.rnec.srcw.manejadores.ManejoRCD.createCaso3;
import static co.gov.rnec.srcw.manejadores.ManejoRCD.getInput;
import co.gov.rnec.srcw.modelos.RCDDatos;
import static co.gov.rnec.srcw.util.Constantes.OK;
import static co.gov.rnec.srcw.util.Constantes.RESPUESTA_NULA;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamSource;
import ws.consultas.vrcd.Caso1VRCD;
import ws.consultas.vrcd.Caso2VRCD;
import ws.consultas.vrcd.Caso3VRCD;
import ws.consultas.vrcd.ConsultaVRCDPort;
import ws.consultas.vrcd.ConsultaVRCDRequest;
import ws.consultas.vrcd.ConsultaVRCDResponse;
import ws.consultas.vrcd.ConsultaVrcdService;
import ws.consultas.vrcd.ObjectFactory;
import ws.consultas.vrcd.RegistroVRCD;

/**
 * En esta clase se realizan las consultas al web service VRCD
 *
 * @author José Polo
 */
public class ConsultaWSVRCD {

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto tipo ConsultaVRCDResponse con la respuesta del request
     * enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVRCDResponse getRespuestaConsulta(ConsultaVRCDRequest request) throws WebServiceInvocationException {

        ConsultaVrcdService SERVICE = new ConsultaVrcdService();
        ConsultaVRCDPort PORT = SERVICE.getConsultaVRCDPortPort();
        ConsultaVRCDResponse respuesta;
        dtoToStringConsultaVRCD(request);
        
        respuesta = PORT.consultaVRCD(request);

        if (respuesta == null) {
            throw new WebServiceInvocationException(RESPUESTA_NULA);
        }

        if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(OK)) {
            throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value() + " : " + respuesta.getCodigoRespuesta().getError());
        }

        return respuesta;
    }

    /**
     * Realiza las consultas de tipo caso 1 Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso1RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso1VRCD caso1 = createCaso1(rcdDatos);
        ConsultaVRCDRequest request = getInput(caso1, null, null);
        return getRespuestaConsulta(request).getRegistroVRCD();
    }

    /**
     * Realiza las consultas de tipo caso 2 Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso2RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso2VRCD caso2 = createCaso2(rcdDatos);
        ConsultaVRCDRequest request = getInput(null, caso2, null);
        return getRespuestaConsulta(request).getRegistroVRCD();
    }

    /**
     * Realiza las consultas de tipo caso 3 Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso3RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso3VRCD caso3 = createCaso3(rcdDatos);
        ConsultaVRCDRequest request = getInput(null, null, caso3);
        return getRespuestaConsulta(request).getRegistroVRCD();
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 2 de Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso1_2RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso1VRCD caso1 = createCaso1(rcdDatos);
        Caso2VRCD caso2 = createCaso2(rcdDatos);
        ConsultaVRCDRequest request = getInput(caso1, null, null);
        List<RegistroVRCD> registroVRCDList = getRespuestaConsulta(request).getRegistroVRCD();
        if(registroVRCDList == null || registroVRCDList.isEmpty()){
            request = getInput(null, caso2, null);
            List<RegistroVRCD> registroVRCDListDoc = getRespuestaConsulta(request).getRegistroVRCD();
            registroVRCDList = new ArrayList<>();
            
            for(RegistroVRCD vrcd: registroVRCDListDoc){
                if(vrcd.getSerial().equals(rcdDatos.getSerial())){
                    registroVRCDList.add(vrcd);
                }
            } 
        }
        return registroVRCDList;
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 3 de Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso1_3RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso1VRCD caso1 = createCaso1(rcdDatos);
        Caso3VRCD caso3 = createCaso3(rcdDatos);
        ConsultaVRCDRequest request = getInput(caso1, null, null);
        List<RegistroVRCD> registroVRCDList = getRespuestaConsulta(request).getRegistroVRCD();
        
        if(registroVRCDList == null || registroVRCDList.isEmpty()){
            request = getInput(null, null, caso3);
            List<RegistroVRCD> registroVRCDListNAF = getRespuestaConsulta(request).getRegistroVRCD();
            registroVRCDList = new ArrayList<>();
            for(RegistroVRCD vrcd: registroVRCDListNAF){
                if(vrcd.getSerial().equals(rcdDatos.getSerial())){
                    registroVRCDList.add(vrcd);
                }
            } 
        }
        return registroVRCDList;
    }

    /**
     * Realiza las consultas que combinan los casos 2 y 3 de Morpho
     *
     * @param rcdDatos
     * @return Listado de registros RegistroVRCD
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCD> consultaCaso2_3RCD(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso2VRCD caso2 = createCaso2(rcdDatos);
        Caso3VRCD caso3 = createCaso3(rcdDatos);
        ConsultaVRCDRequest request = getInput(null, caso2, null);
        List<RegistroVRCD> registroVRCDList = getRespuestaConsulta(request).getRegistroVRCD();
        
        if(registroVRCDList == null || registroVRCDList.isEmpty()){
            request = getInput(null, null, caso3);
            List<RegistroVRCD> registroVRCDListNAF = getRespuestaConsulta(request).getRegistroVRCD();
            registroVRCDList = new ArrayList<>();
            for(RegistroVRCD vrcd: registroVRCDListNAF){
                if(vrcd.getClaseDocIdentidadFallecido().equals(rcdDatos.getTipodoc())
                        && vrcd.getNumDocIdentidadFallecido().equals(rcdDatos.getDoc())){
                    registroVRCDList.add(vrcd);
                }
            } 
        }
        return registroVRCDList;
    }

    //opcional para pruebas
    public static ConsultaVRCDRequest stringToDtoConsultaVRCD(String xmlConsulta) {

        ConsultaVRCDRequest consulta = null;

        try {
            ByteArrayInputStream request = new ByteArrayInputStream(xmlConsulta.getBytes());
            JAXBContext contextSession = JAXBContext.newInstance(ConsultaVRCDRequest.class);
            Unmarshaller unSession = contextSession.createUnmarshaller();
            JAXBElement<ConsultaVRCDRequest> root = unSession.unmarshal(new StreamSource(request), ConsultaVRCDRequest.class);
            consulta = (ConsultaVRCDRequest) root.getValue();

        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVRCD.class.getName()).log(Level.SEVERE, null, ex);
        }
        return consulta;
    }

    public static void dtoToStringConsultaVRCD(ConsultaVRCDRequest requestVRCD) {

        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ConsultaVRCDRequest> je = objectFactory.createConsultaVRCDRequest(requestVRCD);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ConsultaVRCDRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            
            String trama = writer.toString();
            Logger.getLogger(ConsultaWSVRCD.class.getName()).log(Level.FINE, trama);
        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVRCD.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}
