/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones.consultas;

import co.gov.rnec.srcw.manejadores.ManejoConsultaEstado;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaEstadoProceso;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.consultas.estado.CodigoError;
import ws.operaciones.consultas.estado.ConsultaEstadoPort;
import ws.operaciones.consultas.estado.ConsultaEstadoRequest;
import ws.operaciones.consultas.estado.ConsultaEstadoResponse;
import ws.operaciones.consultas.estado.ConsultaEstadoService;
import ws.operaciones.consultas.estado.ObjectFactory;
import ws.operaciones.consultas.estado.Ok;

/**
 *
 * @author ljreyes
 */
public class ConsultaEstado {
    private static final Logger LOG = Logger.getLogger(ConsultaEstado.class.getName());
    
    /**
     * Realiza la petición de consulta de vinculación.
     *
     * @param nut número unico de transacción a consultar.
     * @return
     * @throws WebServiceInvocationException
     */
    public static WSResultadoConsultaEstadoProceso consultarEstado(Long nut) throws WebServiceInvocationException {
        ConsultaEstadoRequest request = new ConsultaEstadoRequest();
        ConsultaEstadoResponse response;

        try {
            request.setConsultaEstado(ManejoConsultaEstado.createCasoConsulta(nut));
            response = getRespuestaConsulta(request);

            return response == null 
                    ? null 
                    : ManejoConsultaEstado.resultadoConsultaParser(response);
        } finally {
            response = null;
            request = null;
        }
    }
    
    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaEstadoResponse con la respuesta del request
     * enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaEstadoResponse getRespuestaConsulta(ConsultaEstadoRequest request) throws WebServiceInvocationException {
        ConsultaEstadoService service = new ConsultaEstadoService();
        ConsultaEstadoPort port;
        ConsultaEstadoResponse respuesta;

        try {
            port = service.getConsultaEstadoPortPort();
            
            request.setCliente(ManejoConsultaEstado.getCliente());
            dtoToStringConsulta(request);
            
            respuesta = port.consultaEstado(request);
            
            if (respuesta == null) {
                return null;
            }
            
            if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
                if (CodigoError.DB_DATOS_NO_ENCONTRADOS.equals(respuesta.getCodigoRespuesta().getCodigoError())
                        && Constantes.ERROR_NUT_NO_EXISTE.equals(respuesta.getCodigoRespuesta().getError())) {
                    return null;
                } else {
                    throw new WebServiceInvocationException(
                            respuesta.getCodigoRespuesta().getCodigoError().value() 
                                    + " "
                                    + respuesta.getCodigoRespuesta().getError()
                    );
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
    private static void dtoToStringConsulta(ConsultaEstadoRequest request) {
        ObjectFactory objectFactory = new ObjectFactory();
        JAXBElement<ConsultaEstadoRequest> je;
        StringWriter writer;
        JAXBContext context;
        Marshaller m;
        String trama;
        
        try {
            je = objectFactory.createConsultaEstadoRequest(request);
            writer = new StringWriter();
            context = JAXBContext.newInstance(ConsultaEstadoRequest.class);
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
