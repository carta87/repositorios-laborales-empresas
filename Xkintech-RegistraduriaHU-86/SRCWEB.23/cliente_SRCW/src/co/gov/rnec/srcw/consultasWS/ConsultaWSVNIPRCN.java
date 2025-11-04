/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.consultasWS;

import static co.gov.rnec.srcw.manejadores.ManejoVNIPRCN.createCaso1;
import static co.gov.rnec.srcw.manejadores.ManejoVNIPRCN.createCaso2;
import static co.gov.rnec.srcw.manejadores.ManejoVNIPRCN.createCaso3;
import static co.gov.rnec.srcw.manejadores.ManejoVNIPRCN.createCaso4;
import static co.gov.rnec.srcw.manejadores.ManejoVNIPRCN.getClienteVNIPRCNInfo;
import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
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
import ws.consultas.vniprcn.ConsultaVNIPRCNPort;
import ws.consultas.vniprcn.ConsultaVNIPRCNRequest;
import ws.consultas.vniprcn.ConsultaVNIPRCNResponse;
import ws.consultas.vniprcn.ConsultaVniprcnService;
import ws.consultas.vniprcn.ObjectFactory;
import ws.consultas.vniprcn.Ok;
import ws.consultas.vniprcn.RegistroVNIPRCN;


/**
 * En esta clase se realizan las consultas al web service VNIPRCN
 *
 * @author José Polo
 */
public class ConsultaWSVNIPRCN {

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVNIPRCNRequest con la respuesta del request
     * enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVNIPRCNResponse getRespuestaConsulta(ConsultaVNIPRCNRequest request) throws WebServiceInvocationException {
        ConsultaVniprcnService SERVICE = new ConsultaVniprcnService();
        ConsultaVNIPRCNPort PORT = SERVICE.getConsultaVNIPRCNPortPort();
        ConsultaVNIPRCNResponse respuesta;
        request.setCliente(getClienteVNIPRCNInfo());
        dtoToStringConsultaVNIPRCN(request);
        
        respuesta = PORT.consultaVNIPRCN(request);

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
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso1VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso1(createCaso1(vniprcnDatos));
        return getRespuestaConsulta(request).getRegistroVNIPRCN();
    }

    /**
     * Realiza las consultas de tipo caso 2 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso2VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso2(createCaso2(vniprcnDatos));
        return getRespuestaConsulta(request).getRegistroVNIPRCN();
    }

    /**
     * Realiza las consultas de tipo caso 3 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso3VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso3(createCaso3(vniprcnDatos));
        return getRespuestaConsulta(request).getRegistroVNIPRCN();
    }

    /**
     * Realiza las consultas de tipo caso 4 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso4VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso4(createCaso4(vniprcnDatos));
        return getRespuestaConsulta(request).getRegistroVNIPRCN();
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 2 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso1_2VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso1(createCaso1(vniprcnDatos));
        List<RegistroVNIPRCN> registroVNIPRCNList = getRespuestaConsulta(request).getRegistroVNIPRCN();
        
        if(registroVNIPRCNList == null || registroVNIPRCNList.isEmpty()){
            request.setCaso1(null);
            request.setCaso2(createCaso2(vniprcnDatos));
            List<RegistroVNIPRCN> registroVNIPRCNListDoc = getRespuestaConsulta(request).getRegistroVNIPRCN();
            registroVNIPRCNList = new ArrayList<>();
            for(RegistroVNIPRCN vniprcn : registroVNIPRCNListDoc){
                if(vniprcn.getSerial().equals(vniprcnDatos.getSerial())){
                    registroVNIPRCNList.add(vniprcn);
                }
            }
        }
        return registroVNIPRCNList;
    }

    /**
     * Realiza las consultas que combinan los casos 1 y 4 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso1_4VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso1(createCaso1(vniprcnDatos));
        List<RegistroVNIPRCN> registroVNIPRCNList = getRespuestaConsulta(request).getRegistroVNIPRCN();
        
        if((registroVNIPRCNList == null || registroVNIPRCNList.isEmpty())
                && !vniprcnDatos.getNip().isEmpty()){
            request.setCaso1(null);
            request.setCaso4(createCaso4(vniprcnDatos));
            
            List<RegistroVNIPRCN> registroVNIPRCNListNip = getRespuestaConsulta(request).getRegistroVNIPRCN();
            registroVNIPRCNList = new ArrayList<>();
            for(RegistroVNIPRCN vniprcn : registroVNIPRCNListNip){
                if(vniprcn.getSerial().equals(vniprcnDatos.getSerial())){
                    registroVNIPRCNList.add(vniprcn);
                }
            }
        }
        return registroVNIPRCNList;
    }

    /**
     * Realiza las consultas que combinan los casos 2 y 3 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso2_3VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso2(createCaso2(vniprcnDatos));
        List<RegistroVNIPRCN> registroVNIPRCNList = getRespuestaConsulta(request).getRegistroVNIPRCN();
        
        if(registroVNIPRCNList == null || registroVNIPRCNList.isEmpty()){
            request.setCaso2(null);
            request.setCaso3(createCaso3(vniprcnDatos));
            List<RegistroVNIPRCN> registroVNIPRCNListDoc = getRespuestaConsulta(request).getRegistroVNIPRCN();
            registroVNIPRCNList = new ArrayList<>();
            for(RegistroVNIPRCN vniprcn : registroVNIPRCNListDoc){
                if(vniprcn.getClaseDoc().equals(vniprcnDatos.getClaseDoc()) && 
                        vniprcn.getNumDoc().equals(vniprcnDatos.getNumDoc())){
                    registroVNIPRCNList.add(vniprcn);
                }
            }
        }
        return registroVNIPRCNList;
    }

    /**
     * Realiza las consultas que combinan los casos 2 y 4 Morpho
     *
     * @param vniprcnDatos
     * @return Listado de registros RegistroVNIPRCN
     * @throws WebServiceInvocationException
     */
    public static List<RegistroVNIPRCN> consultaCaso2_4VNIPRCN(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        ConsultaVNIPRCNRequest request = new ConsultaVNIPRCNRequest();
        request.setCaso2(createCaso2(vniprcnDatos));
        List<RegistroVNIPRCN> registroVNIPRCNList = getRespuestaConsulta(request).getRegistroVNIPRCN();
        if(registroVNIPRCNList == null || registroVNIPRCNList.isEmpty()){
            request.setCaso2(null);
            request.setCaso4(createCaso4(vniprcnDatos));
            registroVNIPRCNList = getRespuestaConsulta(request).getRegistroVNIPRCN();
        }
        return registroVNIPRCNList;
    }

    public static void dtoToStringConsultaVNIPRCN(ConsultaVNIPRCNRequest requestVNIPRCN) {

        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<ConsultaVNIPRCNRequest> je = objectFactory.createConsultaVNIPRCNRequest(requestVNIPRCN);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(ConsultaVNIPRCNRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            String trama = writer.toString();
            Logger.getLogger(ConsultaWSVNIPRCN.class.getName()).log(Level.FINE, trama);
        } catch (JAXBException ex) {
            Logger.getLogger(ConsultaWSVNIPRCN.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}
