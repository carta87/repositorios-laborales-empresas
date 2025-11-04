/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.consultasWS;

import co.gov.rnec.srcw.manejadores.ManejoConsultaEstado;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaEstadoProceso;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaVinculacion;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.consultas.estado.ConsultaEstadoPort;
import ws.operaciones.consultas.estado.ConsultaEstadoRequest;
import ws.operaciones.consultas.estado.ConsultaEstadoResponse;
import ws.operaciones.consultas.estado.ConsultaEstadoService;
import ws.operaciones.consultas.estado.ObjectFactory;
import ws.operaciones.consultas.estado.Ok;

/**
 * En esta clase se realizan las consultas al web service CONSULTA_ESTADO
 *
 * @author ljreyes
 */
public class ConsultaEstado {

    private static final Logger LOG = Logger.getLogger(ConsultaEstado.class.getName());

    /**
     * Realiza la petición de consulta de estado de proceso
     * (vinculación/complementación/corrección) al webservices CONSULTA_ESTADO.
     *
     * @param nut Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     *
     * @return resultado parseado de la respuesta del webservice.
     * @throws WebServiceInvocationException
     */
    public static WSResultadoConsultaEstadoProceso consultarEstado(Long nut) throws WebServiceInvocationException {
        ConsultaEstadoRequest request = new ConsultaEstadoRequest();

        try {
            request.setConsultaEstado(ManejoConsultaEstado.createCasoConsulta(nut));
            return ManejoConsultaEstado.resultadoConsultaParser(getRespuestaConsulta(request));
        } finally {
            request = null;
        }
    }

    /**
     * Envia el request al web service y obtiene la respuesta.
     *
     * @param request
     * @return Objeto ConsultaVNIPRCNRequest con la respuesta del request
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
            dtoToStringConsultaVNIPRCN(request);

            respuesta = port.consultaEstado(request);

            if (respuesta == null) {
                throw new WebServiceInvocationException(Constantes.RESPUESTA_NULA);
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
    private static void dtoToStringConsultaVNIPRCN(ConsultaEstadoRequest request) {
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
