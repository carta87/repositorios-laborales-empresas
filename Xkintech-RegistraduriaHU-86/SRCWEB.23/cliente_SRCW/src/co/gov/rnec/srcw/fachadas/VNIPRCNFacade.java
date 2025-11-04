/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.fachadas;

import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso1VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso1_4VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso2VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso2_3VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso2_4VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso3VNIPRCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVNIPRCN.consultaCaso4VNIPRCN;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Utilidades.filtrarListaVNIPRCN;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import static co.gov.rnec.srcw.util.Constantes.CASO_NO_SOPORTADO;
import static co.gov.rnec.srcw.util.Constantes.VNIPRCN;

/**
 * Fachada para las consultas por VNIPRCN al web service
 *
 * @author José Polo
 */
public class VNIPRCNFacade {

    private static VNIPRCNFacade instance;
    private static final Logger LOG = Logger.getLogger(VNIPRCNFacade.class.getName());

    /**
     * Constructor principal de la clase
     */
    private VNIPRCNFacade() {
    }

    public static VNIPRCNFacade getInstance() {
        if (instance == null) {
            synchronized (VNIPRCNFacade.class) {
                if (instance == null) {
                    instance = new VNIPRCNFacade();
                }
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

    /**
     * Caso 1 consulta por serial, fecha de inscripción y estado
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso1(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso1");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getFechaInscripcion() != null && vniprcnDatos.getEstado() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, estado"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 2 consulta por serial, fecha de inscripción y código de oficina.
     * Solo el serial es obligatorio.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso2(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso2");
        if (vniprcnDatos.getSerial() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 3 consulta por serial y fecha de inscripción IN estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso3(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso3");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getFechaInscripcion() != null && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso1VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 4 consulta por serial y código de oficina IN estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso4(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso4");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getCodOficina() != null && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso1VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"serial, codOficina, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 5 consulta por serial, fecha de inscripción y código de oficina IN
     * estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso5(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso5");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getFechaInscripcion() != null
                && vniprcnDatos.getCodOficina() != null && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso1VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, codOficina, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 6 consulta por serial y código de oficina
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso6(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso6");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getCodOficina() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial, codOficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 7 consulta por serial y fecha de inscripción
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso7(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso7");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getFechaInscripcion() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 8 consulta por serial
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso8(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso8");
        if (vniprcnDatos.getSerial() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 9 consulta por serial IN estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso9(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso9");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getEstados() != null) {
            return consultaCaso1VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 10 consulta por clase de documento, número de documento y nip
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso10(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso10");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNumDoc() != null && vniprcnDatos.getNip() != null) {
            return consultaCaso2_4VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"claseDoc, numDoc, nip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 11 consulta por clase de documento, número de documento, nip IN
     * estados. Originalmente no se solicitaba la clase de documento, pero el
     * webservice exige este dato.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso11(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso11");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNumDoc() != null
                && vniprcnDatos.getNip() != null && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso2_4VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"claseDoc, numDoc, nip, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 12 consulta por NAF IN código de oficina
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso12(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso12");
        if (vniprcnDatos.getNombre1() != null && vniprcnDatos.getApellido1() != null
                && vniprcnDatos.getFechaNacimiento() != null && !vniprcnDatos.getFechaNacimiento().isEmpty()) {
            return filtrarListaVNIPRCN(consultaCaso3VNIPRCN(vniprcnDatos), null, vniprcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"nombre1, apellido1, fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 13 consulta por clasedoc y NAF Este caso no esta soportado
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso13(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso13");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNombre1() != null && vniprcnDatos.getApellido1() != null) {
            Object[] messageArguments = {VNIPRCN};
            throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
        } else {
            Object[] messageArguments = {"claseDoc, nombre1, apellido1"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 14 consulta por clase de docuemnto y nip. No esta soportado por el
     * webservice se usará el
     * {@link #consultarVNIPRCNIDSYSTEMCaso10(modelos.VNIPRCNDatos) caso10} en
     * su lugar.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso14(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso14");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNip() != null) {
            Object[] messageArguments = {VNIPRCN};
            throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
        } else {
            Object[] messageArguments = {"claseDoc, nip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 15 consulta por clase de documento y número de documento.
     * Originalmente no se solicitaba la clase de documento, pero el webservice
     * exige este dato.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso15(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso15");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNumDoc() != null) {
            return consultaCaso2VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"claseDoc, numDoc"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 16 consulta por nip
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso16(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso16");
        if (vniprcnDatos.getNip() != null) {
            return consultaCaso4VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"nip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 17 consulta por clase de documento, número de documento, nombres,
     * apellidos y fecha de naciemiento. Originalmente no se solicitaba el
     * número de documento ni la fecha de nacimiento pero el webservice exige
     * estos datos.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso17(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso17");
        if (vniprcnDatos.getClaseDoc() != null && vniprcnDatos.getNumDoc() != null && vniprcnDatos.getNombre1() != null
                && vniprcnDatos.getApellido1() != null && vniprcnDatos.getFechaNacimiento() != null
                && !vniprcnDatos.getFechaNacimiento().isEmpty()) {
            return consultaCaso2_3VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"claseDoc, numDoc, nombre1, apellido1, fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 18 consulta por serial, fecha de inscripción y nip.
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso18(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso18");
        if (vniprcnDatos.getSerial() != null && vniprcnDatos.getFechaInscripcion() != null
                && vniprcnDatos.getNip() != null) {
            return consultaCaso1_4VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, nip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 19 consulta por nip in estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso19(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso19");
        if (vniprcnDatos.getNip() != null && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso4VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"nip, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 20 consulta por NAF
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso20(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso20");
        if (vniprcnDatos.getNombre1() != null && vniprcnDatos.getApellido1() != null
                && vniprcnDatos.getFechaNacimiento() != null && !vniprcnDatos.getFechaNacimiento().isEmpty()) {
            return consultaCaso3VNIPRCN(vniprcnDatos);
        } else {
            Object[] messageArguments = {"nombre1, apellido1, fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 21 consulta por NAF IN estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso21(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        if (vniprcnDatos.getNombre1() != null && vniprcnDatos.getApellido1() != null
                && vniprcnDatos.getFechaNacimiento() != null && !vniprcnDatos.getFechaNacimiento().isEmpty()
                && vniprcnDatos.getEstados() != null) {
            return filtrarListaVNIPRCN(consultaCaso3VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"nombre1, apellido1, fechaNacimiento, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 22 consulta por NAF y código de oficina IN estados
     *
     * @param vniprcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVNIPRCN> consultarVNIPRCNIDSYSTEMCaso22(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVNIPRCNIDSYSTEMCaso21");
        if (vniprcnDatos.getNombre1() != null && vniprcnDatos.getApellido1() != null
                && vniprcnDatos.getFechaNacimiento() != null && !vniprcnDatos.getFechaNacimiento().isEmpty()) {
            return filtrarListaVNIPRCN(consultaCaso3VNIPRCN(vniprcnDatos), vniprcnDatos.getEstados(), vniprcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"nombre1, apellido1, fechaNacimiento, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
