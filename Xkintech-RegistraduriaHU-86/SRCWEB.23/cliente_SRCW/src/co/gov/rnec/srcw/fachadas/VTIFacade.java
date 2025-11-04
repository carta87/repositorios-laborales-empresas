/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import static co.gov.rnec.srcw.consultasWS.ConsultaWSVTI.consultaCaso1VTI;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVTI.consultaCaso2VTI;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.modelos.VTIDatos;
import static co.gov.rnec.srcw.util.Constantes.CASO_NO_SOPORTADO;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Constantes.VTI;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vti.RegistroVTI;

/**
 * Fachada para las consultas por VTI al web service
 *
 * @author José Polo
 */
public class VTIFacade {

    private static VTIFacade instance;
    private static final Logger LOG = Logger.getLogger(VNIPRCNFacade.class.getName());

    /**
     * Constructor principal de la clase
     */
    private VTIFacade() {
    }

    public static VTIFacade getInstance() {
        if (instance == null) {
            synchronized (RCNFacade.class) {
                if (instance == null) {
                    instance = new VTIFacade();
                }
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

    /**
     * Caso 1 consulta por número de documento.
     *
     * @param vtiDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVTI> consultarVTIIDSYSTEMCaso1(VTIDatos vtiDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVTIIDSYSTEMCaso1");
        if (vtiDatos.getNumDocIdentidad() != null) {
            return consultaCaso1VTI(vtiDatos);
        } else {
            Object[] messageArguments = {"numDocIdentidad"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 2 consulta por numDocIdentidad y naf Caso no soportado
     *
     * @param vtiDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVTI> consultarVTIIDSYSTEMCaso2(VTIDatos vtiDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVTIIDSYSTEMCaso2");
        if (vtiDatos.getNumDocIdentidad() != null && vtiDatos.getNombre1() != null
                && vtiDatos.getApellido1() != null) {
            //return ManejoVTI.consultaCaso1_2VTI(vtiDatos);
            Object[] messageArguments = {2, VTI};
            throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
        } else {
            Object[] messageArguments = {"numDocIdentidad, nombre1, apellido1"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * *
     *
     * Caso 3 consulta por naf
     *
     * @param vtiDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVTI> consultarVTIIDSYSTEMCaso3(VTIDatos vtiDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVTIIDSYSTEMCaso3");
        if (vtiDatos.getNombre1() != null && vtiDatos.getApellido1() != null && vtiDatos.getFechaNacimiento() != null) {
            return consultaCaso2VTI(vtiDatos);
        } else {
            Object[] messageArguments = {"nombre1, apellido1,fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * *
     * Caso 4 consulta por nombres y apellidos. Consulta no soportado.
     *
     * @param vtiDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVTI> consultarVTIIDSYSTEMCaso4(VTIDatos vtiDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVTIIDSYSTEMCaso4");
        if (vtiDatos.getNombre1() != null && vtiDatos.getApellido1() != null) {
            //return consultaCaso2VTI(vtiDatos);
            Object[] messageArguments = {4, VTI};
            throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
        } else {
            Object[] messageArguments = {"nombre1, apellido1"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

}
