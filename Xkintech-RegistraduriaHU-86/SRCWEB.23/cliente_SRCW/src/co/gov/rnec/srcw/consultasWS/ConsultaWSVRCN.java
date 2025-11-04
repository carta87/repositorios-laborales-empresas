/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.manejadores.ManejoRCN.createCaso1;
import static co.gov.rnec.srcw.manejadores.ManejoRCN.createCaso2;
import static co.gov.rnec.srcw.manejadores.ManejoRCN.createCaso3;
import static co.gov.rnec.srcw.manejadores.ManejoRCN.createCaso4;
import static co.gov.rnec.srcw.manejadores.ManejoRCN.getClienteRCNInfo;
import co.gov.rnec.srcw.modelos.RCNDatos;
import static co.gov.rnec.srcw.util.Constantes.RESPUESTA_NULA;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_DOCUMENTO;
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
import ws.consultas.vrcn.ObjectFactory;
import ws.consultas.vrcn.ConsultaVRCNPort;
import ws.consultas.vrcn.ConsultaVRCNRequest;
import ws.consultas.vrcn.ConsultaVRCNResponse;
import ws.consultas.vrcn.ConsultaVrcnService;
import ws.consultas.vrcn.Ok;
import ws.consultas.vrcn.RegistroVRCN;

/**
 * En esta clase se realizan las consultas al web service VRCN
 *
 * @author José Polo
 */
public class ConsultaWSVRCN {

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVRCNResponse con la respuesta del request enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVRCNResponse getRespuestaConsulta(ConsultaVRCNRequest request) throws WebServiceInvocationException {

        ConsultaVrcnService SERVICE = new ConsultaVrcnService();
        ConsultaVRCNPort PORT = SERVICE.getConsultaVRCNPortPort();
        ConsultaVRCNResponse respuesta;       
        request.setCliente(getClienteRCNInfo());
        dtoToStringConsultaVRCN(request);

        respuesta = PORT.consultaVRCN(request);
        
        if (respuesta == null) {
            throw new WebServiceInvocationException(RESPUESTA_NULA);
        }

        if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
            throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value() + " "
                    + respuesta.getCodigoRespuesta().getError());
        }

        return respuesta;
    }

    /**
     * Realiza las consultas de tipo caso 1 Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso1RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso1(createCaso1(rcnDatos));
        return getRespuestaConsulta(request).getRegistroVRCN();
    }

    /**
     * Realiza las consultas de tipo caso 2 Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso2RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso2(createCaso2(rcnDatos));
        return getRespuestaConsulta(request).getRegistroVRCN();
    }

    /**
     * Realiza las consultas de tipo caso 3 Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso3RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso3(createCaso3(rcnDatos));
        return getRespuestaConsulta(request).getRegistroVRCN();
    }

    /**
     * Realiza las consultas de tipo caso 4 Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso4RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso4(createCaso4(rcnDatos));
        return getRespuestaConsulta(request).getRegistroVRCN();
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 3 de Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso1_3RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        List<RegistroVRCN> registroVRCNList;
        request.setCaso1(createCaso1(rcnDatos));
        registroVRCNList = getRespuestaConsulta(request).getRegistroVRCN();
        
        if((registroVRCNList == null || registroVRCNList.isEmpty()) 
                && rcnDatos.getNuip().length() <= Integer.parseInt(TAMANO_NUMERO_DOCUMENTO)){
            request.setCaso1(null);
            request.setCaso3(createCaso3(rcnDatos));
            List<RegistroVRCN> registroVRCNListNuip = getRespuestaConsulta(request).getRegistroVRCN();
            registroVRCNList = new ArrayList<>();
            for(RegistroVRCN vrcn : registroVRCNListNuip){
                if(vrcn.getSerial().equals(rcnDatos.getSerial())){
                    registroVRCNList.add(vrcn);
                }
            }
        }
        return registroVRCNList;
    }

    /**
     * Realiza las consultas que combinan los casos 2 y 3 de Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso2_3RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso2(createCaso2(rcnDatos));
        List<RegistroVRCN> registroVRCNList = getRespuestaConsulta(request).getRegistroVRCN();
        if(registroVRCNList == null || registroVRCNList.isEmpty()){
            request.setCaso2(null);
            request.setCaso3(createCaso3(rcnDatos));
            registroVRCNList = getRespuestaConsulta(request).getRegistroVRCN();
        }
        return registroVRCNList;
    }

    /**
     * Realiza las consultas que combinan los casos 2 y 4 de Morpho
     *
     * @param rcnDatos
     * @return Listado de registros RegistroVRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVRCN> consultaCaso2_4RCN(RCNDatos rcnDatos) throws WebServiceInvocationException {
        ConsultaVRCNRequest request = new ConsultaVRCNRequest();
        request.setCaso2(createCaso2(rcnDatos));
        List<RegistroVRCN> registroVRCNList = getRespuestaConsulta(request).getRegistroVRCN();
        if(registroVRCNList == null || registroVRCNList.isEmpty()){
            request.setCaso2(null);
            request.setCaso4(createCaso4(rcnDatos));
            List<RegistroVRCN> registroVRCNListDoc = getRespuestaConsulta(request).getRegistroVRCN();
            registroVRCNList = new ArrayList<>();
            for(RegistroVRCN vrcn : registroVRCNListDoc){
                if(vrcn.getClaseDoc().equals(rcnDatos.getClaseDoc()) && 
                        vrcn.getNumDoc().equals(rcnDatos.getNuip())){
                    registroVRCNList.add(vrcn);
                }
            }
        }
        return registroVRCNList;
    }
    
    
    public static void dtoToStringConsultaVRCN(ConsultaVRCNRequest requestVRCN) {

        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ConsultaVRCNRequest> je = objectFactory.createConsultaVRCNRequest(requestVRCN);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ConsultaVRCNRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            
            String trama = writer.toString();
            Logger.getLogger(ConsultaWSVRCN.class.getName()).log(Level.FINE, trama);
        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVRCN.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}
