/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.consultasWS;

import co.gov.rnec.srcw.manejadores.ManejoConsultaVinculacion;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaVinculacion;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.consultas.vinculacion.ConsultaEstadoService;
import ws.consultas.vinculacion.ConsultaVinculacionPort;
import ws.consultas.vinculacion.ConsultaVinculacionRequest;
import ws.consultas.vinculacion.ConsultaVinculacionResponse;
import ws.consultas.vinculacion.ObjectFactory;
import ws.consultas.vinculacion.Ok;

/**
 * En esta clase se realizan las consultas al web service CONSULTA_VINCULACION
 *
 * @author ljreyes
 */
public class ConsultaVinculacion {

    private static final Logger LOG = Logger.getLogger(ConsultaVinculacion.class.getName());

    /**
     * Realiza la petición de consulta de vinculación.
     *
     * @param nuipNip nuip/nip a consultar.
     * @return
     * @throws WebServiceInvocationException
     */
    public static WSResultadoConsultaVinculacion consultarVinculacion(String nuipNip) throws WebServiceInvocationException {
        ConsultaVinculacionRequest request = new ConsultaVinculacionRequest();
        ConsultaVinculacionResponse response;

        try {
            request.setConsultaVinculacion(ManejoConsultaVinculacion.createCasoConsulta(nuipNip));
            response = getRespuestaConsulta(request);

            return response == null 
                    ? null 
                    : new WSResultadoConsultaVinculacion(
                            response.getNUIPNIP(), 
                            response.getRCNSerial(), 
                            response.getRCNFecha()
                    );
        } finally {
            response = null;
            request = null;
        }
    }

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVinculacionResponse con la respuesta del request
     * enviado.
     * @throws WebServiceInvocationException
     */
    private static ConsultaVinculacionResponse getRespuestaConsulta(ConsultaVinculacionRequest request) throws WebServiceInvocationException {
        ConsultaEstadoService service = new ConsultaEstadoService();
        ConsultaVinculacionPort port;
        ConsultaVinculacionResponse respuesta;

        try {
            port = service.getConsultaVinculacionPortPort();

            request.setCliente(ManejoConsultaVinculacion.getCliente());
            dtoToStringConsulta(request);

            respuesta = port.consultaVinculacion(request);

            if (respuesta == null) {
                return null;
            }

            if (!respuesta.getCodigoRespuesta().getEstado().value().equalsIgnoreCase(Ok.OK.toString())) {
                throw new WebServiceInvocationException(respuesta.getCodigoRespuesta().getCodigoError().value() + " "
                        + respuesta.getCodigoRespuesta().getError());
            }

            return respuesta;
        } finally {
            port = null;
            service = null;
        }
    }

    /**
     * Convierte la petición a realizar al webservice a string y la imprime en
     * el log.
     *
     * @param request petición a enviar al webservice.
     */
    private static void dtoToStringConsulta(ConsultaVinculacionRequest request) {
        ObjectFactory objectFactory = new ObjectFactory();
        JAXBElement<ConsultaVinculacionRequest> je;
        StringWriter writer;
        JAXBContext context;
        Marshaller m;
        String trama;

        try {
            je = objectFactory.createConsultaVinculacionRequest(request);
            writer = new StringWriter();
            context = JAXBContext.newInstance(ConsultaVinculacionRequest.class);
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
