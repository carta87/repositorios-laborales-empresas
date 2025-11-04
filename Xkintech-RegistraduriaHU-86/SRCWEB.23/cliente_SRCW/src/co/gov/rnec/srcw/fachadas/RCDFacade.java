package co.gov.rnec.srcw.fachadas;

import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCD.consultaCaso1RCD;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCD.consultaCaso1_2RCD;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCD.consultaCaso2RCD;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCD.consultaCaso3RCD;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.modelos.RCDDatos;
import ws.consultas.vrcd.RegistroVRCD;
import static co.gov.rnec.srcw.util.Utilidades.filtrarListaVRCD;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import static co.gov.rnec.srcw.util.Constantes.CASO_NO_SOPORTADO;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Constantes.RCD;
import static co.gov.rnec.srcw.util.Utilidades.filtrarListaVRCDFechaDefuncion;

/**
 *
 * Fachada para las consultas por RCD al web service
 * @author Manuel Fernando José Polo
 */
public class RCDFacade {

    private static RCDFacade INSTANCE;
    private final static String FECHAS_CASO_21 = "al,I";
    private static final Logger LOG = Logger.getLogger(RCDFacade.class.getName());

    /**
     * Constructor principal de la clase
     */
    private RCDFacade() {
    }

    public static RCDFacade getInstanceRCD() {
        if (INSTANCE == null) {
            synchronized (RCMFacade.class) {
                if (INSTANCE == null) {
                    INSTANCE = new RCDFacade();
                }
            }
        }
        return INSTANCE;
    }

    protected Object readResolve() {
        return getInstanceRCD();
    }

    /**
     * Caso 1 ID SYSTEM consulta por serial, fecha
     * inscripcion y estado.
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso1(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso1");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaInscrip() != null && rcdDatos.getEstado() != null) {
            return consultaCaso1RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, fecha Inscripción, estado"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 2 ID SYSTEM consulta por serial, fecha
     * inscripción y código de oficina. Solo el serial es obligatorio
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso2(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso2");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaDefuncion() != null && rcdDatos.getCodOficina() != null) {
            return consultaCaso1RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, fecha inscripción, código oficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 3 ID SYSTEM consulta por serial y
     * fecha inscripcion ( filtrado por IN estado ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso3(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso3");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaInscrip() != null) {
            return filtrarListaVRCD(consultaCaso1RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"Serial, fecha inscripción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 4 ID SYSTEM consulta por serial y
     * código de oficina ( filtrado por IN estado ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso4(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso4");
        if (rcdDatos.getSerial() != null && rcdDatos.getCodOficina() != null) {
            return filtrarListaVRCD(consultaCaso1RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"Serial, código de oficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 5 ID SYSTEM consulta por serial, fecha
     * de inscripcion y código de oficina ( filtrado por IN estado ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso5(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso5");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaInscrip() != null && rcdDatos.getCodOficina() != null) {
            return filtrarListaVRCD(consultaCaso1RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"Serial, fecha inscripción, código oficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 6 ID SYSTEM consulta por serial y
     * código de oficina
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso6(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso6");
        if (rcdDatos.getSerial() != null && rcdDatos.getCodOficina() != null) {
            return consultaCaso1RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, código oficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 7 ID SYSTEM consulta por Numero
     * Documento Identidad Fallecido ( filtrado por IN estado ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso7(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        List<RegistroVRCD> listadoRcd = null;

        if (rcdDatos.getDoc() != null) {

            TipodocDoc tipoDoc = ManejoRCD.getTipodocDoc(rcdDatos);
            Caso2VRCD caso2 = ManejoRCD.getCaso2(tipoDoc);
            ConsultaVRCDRequest input = ManejoRCD.getInput(null, caso2, null);
            listadoRcd = getRespuestaConsulta(input).getRegistroVRCD();

            listadoRcd = filtrarListaVRCD(listadoRcd, rcdDatos.getEstados(), null);

        } else {
            Object[] messageArguments = {7, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }

        return listadoRcd;
         */
        Object[] messageArguments = {7, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 8 ID SYSTEM consulta por Numero
     * Documento Identidad Fallecido
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso8(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        List<RegistroVRCD> listadoRcd = null;

        if (rcdDatos.getDoc() != null) {

            TipodocDoc tipoDoc = ManejoRCD.getTipodocDoc(rcdDatos);
            Caso2VRCD caso2 = ManejoRCD.getCaso2(tipoDoc);
            ConsultaVRCDRequest input = ManejoRCD.getInput(null, caso2, null);
            listadoRcd = getRespuestaConsulta(input).getRegistroVRCD();

        } else {
            Object[] messageArguments = {8, RCD};
            throw new WebServiceInvocationException(messageBundle(ERROR_CASO, messageArguments));
        }

        return listadoRcd;
         */
        Object[] messageArguments = {8, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 9 ID SYSTEM consulta por Numero
     * Documento Identidad Fallecido y Clase Documento Identidad Fallecido.
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso9(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso9");
        if (rcdDatos.getDoc() != null && rcdDatos.getTipodoc() != null) {
            return consultaCaso2RCD(rcdDatos);

        } else {
            Object[] messageArguments = {"Clase documento, número documento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 10 ID SYSTEM consulta por código de
     * oficina (opcional), apellido 1 Fallecido, apellido 2 Fallecido, nombre 1
     * Fallecido, nombre 2 Fallecido, sexo y Fecha de Defuncion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso10(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, Thread.currentThread().getStackTrace()[1].toString());
        if (rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null && rcdDatos.getFechaDefuncion() != null) {
            return filtrarListaVRCD(consultaCaso3RCD(rcdDatos), null, rcdDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Apellido1, nombre1, fecha defunción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 11 ID SYSTEM consulta por Clase
     * Documento Identidad Fallecido, apellido 1 Fallecido, apellido 2
     * Fallecido, nombre 1 Fallecido y nombre 2 Fallecido
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso11(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        if (rcdDatos.getTipodoc() != null && rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null) {
            return consultaCaso2_3RCD(rcdDatos);
        } else {
            Object[] messageArguments = {11, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }*/
        Object[] messageArguments = {11, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 12 ID SYSTEM consulta por Clase
     * Documento Identidad Fallecido, apellido 1 Fallecido, apellido 2
     * Fallecido, nombre 1 Fallecido, nombre 2 Fallecido y fecha de Defuncion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso12(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        if (rcdDatos.getTipodoc() != null && rcdDatos.getApellido1() != null
                && rcdDatos.getNombre1() != null && rcdDatos.getFechaDefuncion() != null) {
            return consultaCaso2_3RCD(rcdDatos);

        } else {
            Object[] messageArguments = {12, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }*/
        Object[] messageArguments = {12, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 13 ID SYSTEM consulta por Clase
     * Documento Identidad Fallecido, apellido 1 Fallecido, apellido 2
     * Fallecido, nombre 1 Fallecido, nombre 2 Fallecido, fecha de Defuncion,
     * pais Defuncion, departamento Defuncion, municipio Defuncion, y
     * corregimiento Defuncion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso13(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        if (rcdDatos.getTipodoc() != null && rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null 
                && rcdDatos.getFechaDefuncion() != null && rcdDatos.getPaisDefuncion() != null 
                && rcdDatos.getDeptoDefuncion() != null && rcdDatos.getMpioDefuncion() != null 
                && rcdDatos.getCorregDefuncion() != null) {
            return consultaCaso2_3RCD(rcdDatos);
        } else {
            Object[] messageArguments = {13, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }*/
        Object[] messageArguments = {13, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 14 ID SYSTEM consulta por Serial y
     * Fecha de Inscripcion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso14(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso14");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaInscrip() != null) {
            return consultaCaso1RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, fecha de inscripción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 15 ID SYSTEM consulta por Numero
     * Documento Identidad Fallecido y Clase Documento Identidad Fallecido (
     * filtrado por IN estado ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso15(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso15");
        if (rcdDatos.getDoc() != null && rcdDatos.getTipodoc() != null) {
            return filtrarListaVRCD(consultaCaso2RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"Clase documento, número documento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 16 ID SYSTEM consulta por Serial.
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso16(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso16");
        if (rcdDatos.getSerial() != null) {
            return consultaCaso1RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 17 ID SYSTEM consulta por apellido 1
     * Fallecido, apellido 2 Fallecido, nombre 1 Fallecido, nombre 2 Fallecido,
     * sexo y Fecha de defuncion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso17(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso17");
        if (rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null
                && rcdDatos.getGenero() != null && rcdDatos.getFechaDefuncion() != null) {
            return consultaCaso3RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Apellido1, nombre1, genero, fecha defunción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 18 ID SYSTEM consulta por Serial,
     * Numero Documento Identidad Fallecido y Clase Documento Identidad
     * Fallecido
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso18(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso18");
        if (rcdDatos.getSerial() != null && rcdDatos.getDoc() != null && rcdDatos.getTipodoc() != null) {
            return consultaCaso1_2RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, clase documento, número documento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 19 ID SYSTEM consulta por Serial,
     * fecha de inscripcion, Numero Documento Identidad Fallecido y Clase
     * Documento Identidad Fallecido
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso19(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso19");
        if (rcdDatos.getSerial() != null && rcdDatos.getFechaInscrip() != null && rcdDatos.getDoc() != null && rcdDatos.getTipodoc() != null) {
            return consultaCaso1_2RCD(rcdDatos);
        } else {
            Object[] messageArguments = {"Serial, clase documento, número documento, fecha inscripción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 20 ID SYSTEM consulta por Serial IN
     * estado.
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso20(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso20");
        if (rcdDatos.getSerial() != null) {
            return filtrarListaVRCD(consultaCaso1RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {20, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 21 ID SYSTEM consulta por código de
     * Oficina ( filtrado por IN estado y fecha de inscripcion <= >= ).
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso21(RCDDatos rcdDatos) throws WebServiceInvocationException {
        /*
        List<RegistroVRCD> listadoRcd = null;
        if (rcdDatos.getCodOficina() != null) {
            listadoRcd = filtrarListaVRCD(consultaCaso1RCD(rcdDatos), rcdDatos.getEstados(), null);
            if (listadoRcd != null) {
                listadoRcd = filtrarListaVRCDFechas(listadoRcd, Arrays.asList(FECHAS_CASO_21));
            }
        } else {
            Object[] messageArguments = {21, RCD};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
        return listadoRcd;*/
        Object[] messageArguments = {21, RCD};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 22 ID SYSTEM consulta por apellido 1
     * Fallecido, apellido 2 Fallecido, nombre 1 Fallecido, nombre 2 Fallecido,
     * sexo y Fecha de Defuncion
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso22(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso22");
        if (rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null
                && rcdDatos.getFechaDefuncion() != null) {
            return filtrarListaVRCD(consultaCaso3RCD(rcdDatos), rcdDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"Apellido1, nombre1, fecha defunción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 23 ID SYSTEM consulta por apellido 1 Fallecido, apellido 2
     * Fallecido, nombre 1 Fallecido, nombre 2 Fallecido,sexo, Fecha de
     * Defuncion, código de oficina IN estados
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso23(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso23");
        if (rcdDatos.getApellido1() != null && rcdDatos.getNombre1() != null && rcdDatos.getFechaDefuncion() != null) {
            return filtrarListaVRCD(consultaCaso3RCD(rcdDatos), rcdDatos.getEstados(), rcdDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Apellido1, nombre1, fecha defunción"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 24 ID SYSTEM consulta por serial, código de oficina y fecha de
     * defunción
     *
     * @param rcdDatos
     *
     * @return listadoRcd
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public List<RegistroVRCD> consultarVRCDIDSYSTEMCaso24(RCDDatos rcdDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCDIDSYSTEMCaso24");
        if (rcdDatos.getSerial() != null) {
            return filtrarListaVRCDFechaDefuncion(consultaCaso1RCD(rcdDatos), rcdDatos.getFechaDefuncion());
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
