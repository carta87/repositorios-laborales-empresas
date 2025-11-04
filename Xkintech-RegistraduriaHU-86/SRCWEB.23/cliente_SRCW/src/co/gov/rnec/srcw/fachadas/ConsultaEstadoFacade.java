/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.WSResultadoConsultaEstadoProceso;
import co.gov.rnec.srcw.operaciones.consultas.ConsultaEstado;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;
import ws.operaciones.consultas.estado.ConsultaEstadoResponse;

/**
 * Fachada para las consultas de estado al web service de las peticiones de
 * vinculación, complementación y corrección que se encuentran registradas en
 * los sistemas de IDEMIA.
 *
 * @author ljreyes
 */
public class ConsultaEstadoFacade {

    private static final Logger LOG = Logger.getLogger(ConsultaEstadoFacade.class.getName());

    private static ConsultaEstadoFacade instance;

    /**
     * Constructor principal de la clase
     */
    private ConsultaEstadoFacade() {
    }

    public static ConsultaEstadoFacade getInstance() {
        synchronized (ConsultaEstadoFacade.class) {
            if (instance == null) {
                instance = new ConsultaEstadoFacade();
            }
        }

        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

    /**
     * Realiza la consulta de estado de proceso en IDEMIA.
     *
     * @param nut Número Único de Transacción IDEMIA al que se le consultó el
     * estado.
     * @return la respuesta del webservice.
     * @throws WebServiceInvocationException
     */
    public WSResultadoConsultaEstadoProceso consultarEstadoProceso(Long nut) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarEstadoProceso");
        if (nut != null && nut > 0) {
            return ConsultaEstado.consultarEstado(nut);
        } else {
            Object[] messageArguments = {"nut"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
