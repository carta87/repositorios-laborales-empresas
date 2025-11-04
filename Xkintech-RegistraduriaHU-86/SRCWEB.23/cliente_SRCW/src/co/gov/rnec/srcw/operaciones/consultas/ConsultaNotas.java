/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones.consultas;

import co.gov.rnec.srcw.manejadores.ManejoConsultaNotasRCX;
import co.gov.rnec.srcw.modelos.notasRcx.WSResultadoConsultaNotasRCX;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.consultas.notas.CONSULTANOTASRCXService;
import ws.consultas.notas.ConsultaNotasRCXPort;
import ws.consultas.notas.ConsultaNotasRCXRequest;
import ws.consultas.notas.ConsultaNotasRCXResponse;
import ws.consultas.notas.ObjectFactory;
import ws.consultas.vrcm.Ok;
import ws.operaciones.consultas.estado.ConsultaEstadoRequest;
import ws.consultas.notas.CodigoError;

/**
 *
 * @author jdsanchez
 * modificacion  se ajusta la excepcion en metodo getRespuestaConsulta 
 * para que retorne nulo  con la excepcion DB_DATOS_NO_ENCONTRADOS
 * Autor Carlos Tafur fecha 2023- 03-13 
 */
public class ConsultaNotas {
    
     private static final Logger LOG = Logger.getLogger(ConsultaNotas.class.getName());
     
     /**
      * Realiza la petición de consulta de notas rcx
     * @param fechaInscripcion
     * @param serial
     * @param tipoRegistro
      * @return
      * @throws WebServiceInvocationException 
      */
     public static WSResultadoConsultaNotasRCX consultaNotasRCX(String fechaInscripcion, String serial, String tipoRegistro) throws WebServiceInvocationException {
         ConsultaNotasRCXRequest request = new ConsultaNotasRCXRequest();
         ConsultaNotasRCXResponse response; 
         try {
             request.setConsultaNotasRCX(ManejoConsultaNotasRCX.createConsultaNotasRCX(fechaInscripcion, serial, tipoRegistro));
             response = getRespuestaConsulta(request);
             
             return response == null ? null : ManejoConsultaNotasRCX.resultadoConsultaNotasRCXParser(response);
         } finally {
             response = null;
             request = null;
         }
     }   
     
     private static ConsultaNotasRCXResponse getRespuestaConsulta(ConsultaNotasRCXRequest request) throws WebServiceInvocationException {
         CONSULTANOTASRCXService service = new CONSULTANOTASRCXService();
         ConsultaNotasRCXPort port;
         ConsultaNotasRCXResponse respuesta;
         
         try{
             port = service.getConsultaNotasRCXPortPort();
             
             request.setCliente(ManejoConsultaNotasRCX.getCliente());
             dtoToStringConsulta(request);
             
             respuesta = port.consultaNotasRCX(request);
             if(respuesta == null){
                return null;
            }
            if (!respuesta.getResultado().getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
                  //HU-52 se controla excepcecion caundo no existe notas en el registro a consultar sus notas
                if (CodigoError.DB_DATOS_NO_ENCONTRADOS.value().equals(respuesta.getResultado().getCodigoRespuesta().getCodigoError().value())) {
                    return null;
                } else {
                    throw new WebServiceInvocationException(
                            respuesta.getResultado().getCodigoRespuesta().getCodigoError().value()
                            + " "
                            + respuesta.getResultado().getCodigoRespuesta().getError());
                }
            }
            return respuesta;         
        } finally {
            port = null;
            service = null;
        }
    }
     
     /**
     * Convierte la petición a realizar al webservice a string y la imprime en el log.
     * 
     * @param request 
     *        petición a enviar al webservice.
     */
    private static void dtoToStringConsulta(ConsultaNotasRCXRequest request) {
        ObjectFactory objectFactory = new ObjectFactory();
        JAXBElement<ConsultaNotasRCXRequest> je;
        StringWriter writer;
        JAXBContext context;
        Marshaller m;
        String trama;
        
        try {
            je = objectFactory.createConsultaNotasRCXRequest(request);
            writer = new StringWriter();
            context = JAXBContext.newInstance(ConsultaNotasRCXRequest.class);
            m = context.createMarshaller();
            m.marshal(je, writer);
            trama = writer.toString();
            LOG.log(Level.FINE, trama);
        } catch (JAXBException ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            trama = null;
            m = null;
            context = null;
            writer = null;
            je = null;
            objectFactory = null;
        }
    }
}
