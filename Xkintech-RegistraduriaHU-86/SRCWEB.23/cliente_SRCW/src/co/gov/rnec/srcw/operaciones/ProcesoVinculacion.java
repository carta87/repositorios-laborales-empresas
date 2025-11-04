/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.operaciones;

import co.gov.rnec.srcw.manejadores.ManejoVinculacion;
import co.gov.rnec.srcw.modelos.VinculacionDatos;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import ws.operaciones.vinculacion.ObjectFactory;
import ws.operaciones.vinculacion.Ok;
import ws.operaciones.vinculacion.Resultado;
import ws.operaciones.vinculacion.VinculacionPort;
import ws.operaciones.vinculacion.VinculacionRequest;
import ws.operaciones.vinculacion.VinculacionResponse;
import ws.operaciones.vinculacion.VinculacionService;

/**
 * En esta clase se realizan las solicitudes de vinculación al web service
 * VINCULACION.
 *
 * @author ljreyes
 */
public class ProcesoVinculacion {

    private static final Logger LOG = Logger.getLogger(ProcesoVinculacion.class.getName());
    
    /**
     * Realiza el llamado del websercice de VINCULACIO con la infomación
     * suministrada.
     *
     * @param datosVinculacion
     * @return número Único de Transacción IDEMIA al que se le consultó el estado.
     * @throws WebServiceInvocationException
     */
    public static Long vincularNuip(VinculacionDatos datosVinculacion) throws WebServiceInvocationException {
        VinculacionRequest request;
        try {
            request = new VinculacionRequest();
            request.setVinculacion(ManejoVinculacion.crearObjetoVinculacion(datosVinculacion));
            return getRespuestaVinculacion(request);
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
    private static Long getRespuestaVinculacion(VinculacionRequest request) throws WebServiceInvocationException {
        VinculacionService service = new VinculacionService();
        VinculacionPort port = service.getVinculacionPortPort();

        VinculacionResponse respuesta;

        try {
            request.setCliente(ManejoVinculacion.getClienteInfo());

            dtoToStringConsulta(request);

            respuesta = port.vinculacion(request);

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
    private static void dtoToStringConsulta(VinculacionRequest request) {
        try {
            ObjectFactory objectFactory = new ObjectFactory();
            JAXBElement<VinculacionRequest> je = objectFactory.createVinculacionRequest(request);
            StringWriter writer = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(VinculacionRequest.class);
            Marshaller m = context.createMarshaller();
            m.marshal(je, writer);
            String trama = writer.toString();
            LOG.log(Level.FINE, trama);
        } catch (JAXBException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
}
