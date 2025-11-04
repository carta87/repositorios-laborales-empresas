/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import co.gov.rnec.srcw.modelos.notasRcx.WSResultadoConsultaNotasRCX;
import co.gov.rnec.srcw.operaciones.consultas.ConsultaNotas;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fachada para las consultas de notas rcx al web service de las peticiones de
 * los sistemas de IDEMIA.
 * @author jdsanchez
 */
public class ConsultaNotasRCXFacade {
    
    private static final Logger LOG = Logger.getLogger(ConsultaNotasRCXFacade.class.getName());

    private static ConsultaNotasRCXFacade instance;
    
    /**
     * Constructor principal de la clase
     */
    public ConsultaNotasRCXFacade() {
    }
    
    public static ConsultaNotasRCXFacade getInstance() {
        synchronized (ConsultaNotasRCXFacade.class) {
            if (instance == null) {
                instance = new ConsultaNotasRCXFacade();
            }
        }

        return instance;
    }
    
    protected Object readResolve() {
        return getInstance();
    }
    
    /**
     * Realiza la consulta de notas rcx  en IDEMIA.
     *
     * @param fechaInscripcion
     * @param serial
     * @param tipoRegistro
     * @return la respuesta del webservice.
     * @throws WebServiceInvocationException
     */
    public WSResultadoConsultaNotasRCX consultarNotasRcx(String fechaInscripcion, String serial, String tipoRegistro) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarNotasRcx");
        if (fechaInscripcion != null && !fechaInscripcion.isEmpty() 
                && serial != null && !serial.isEmpty() &&  tipoRegistro != null && !tipoRegistro.isEmpty() ) {
            return ConsultaNotas.consultaNotasRCX(fechaInscripcion, serial, tipoRegistro);
        } else {
            Object[] messageArguments = {"Fecha Inscripción","Serial", "Tipo de Registro"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
    
}
