package co.gov.rnec.srcw.fachadas;

import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCM.consultaCaso1RCM;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCM.consultaCaso1_2RCM;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCM.consultaCaso2RCM;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCM.consultaCaso3RCM;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.modelos.RCMDatos;
import static co.gov.rnec.srcw.util.Constantes.CASO_NO_SOPORTADO;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Constantes.RCM;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vrcm.RegistroVRCM;
import static co.gov.rnec.srcw.util.Utilidades.filtrarListaVRCM;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;

/**
 * Fachada para las consultas por RCM al web service
 *
 * @author Jose Polo
 */
public class RCMFacade {

    private static RCMFacade instance;
    private static final Logger LOG = Logger.getLogger(RCMFacade.class.getName());

    /**
     * Constructor principal de la clase
     */
    private RCMFacade() {
    }

    public static RCMFacade getInstanceRCM() {
        if (instance == null) {
            synchronized (RCMFacade.class) {
                if (instance == null) {
                    instance = new RCMFacade();
                }
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstanceRCM();
    }

    /**
     * caso 1 consulta por serial, fechaInscripcion, estado
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso1(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso1");
        if (rcmDatos.getSerial() != null && rcmDatos.getFechaInscrip() != null && rcmDatos.getEstado() != null) {
            return consultaCaso1RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 2 IDsystem Consulta por serial, fechaInscripcion, codOficina
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso2(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso2");
        if (rcmDatos.getSerial() != null) {
            return consultaCaso1RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 3 consulta por serial, fechaInscripcion, IN by estado, colocar los parametros del
     * filtro usando RCMdatos.setEstados(List estados)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso3(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso3");
        if (rcmDatos.getSerial() != null && rcmDatos.getFechaInscrip() != null && rcmDatos.getEstados() != null) {
            return filtrarListaVRCM(consultaCaso1RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Serial, fechaInscripcion, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 4 consulta por serial, codOficina, IN by estado, colocar los parametros del
     * filtro usando RCMdatos.setEstados(List estados)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso4(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso4");
        if (rcmDatos.getSerial() != null && rcmDatos.getCodOficina() != null && rcmDatos.getEstados() != null) {
            return filtrarListaVRCM(consultaCaso1RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Serial, código oficina, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 5 consulta por serial, fechaInscripcion, codOficina, IN by estado, colocar los
     * parametros del filtro usando RCMdatos.setEstados(List parametros)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso5(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso5");
        if (rcmDatos.getSerial() != null && rcmDatos.getFechaInscrip() != null && rcmDatos.getCodOficina() != null
                && rcmDatos.getEstados() != null) {
            return filtrarListaVRCM(consultaCaso1RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Serial, fechaInscripcion y codOficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 6 consulta por serial, codOficina
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso6(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso6");
        if (rcmDatos.getSerial() != null && rcmDatos.getCodOficina() != null) {
            return consultaCaso1RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial, codOficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * caso 7 consulta por serial, fechaInscripcion
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso7(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso7");
        if (rcmDatos.getSerial() != null && rcmDatos.getFechaInscrip() != null) {
            return consultaCaso1RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial, fechaInscripcion"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * caso 8 consulta por serial
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso8(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso8");
        if (rcmDatos.getSerial() != null) {
            return consultaCaso1RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 9 consulta por serial IN by estado, colocar los parametros del filtro usando
     * RCMdatos.setEstados(List estados)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso9(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso9");
        if (rcmDatos.getSerial() != null && rcmDatos.getEstados() != null) {
            return filtrarListaVRCM(consultaCaso1RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"Serial, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 10 consulta por  claseDocContrayente,
     * numDocContrayente, claseDocDeLaContrayente, numDocDeLaContrayente. Por
     * limitaciones del webservice solo deben enviarse los datos de uno de los
     * contrayentes
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso10(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso10");
        if ((rcmDatos.getClaseDocContrayente() != null && rcmDatos.getNumDocContrayente() != null)
                || (rcmDatos.getClaseDocDeLaContrayente() != null && rcmDatos.getNumDocDeLaContrayente() != null)) {
            return consultaCaso2RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"ClaseDocContrayente, numDocContrayente, o ClaseDocDeLaContrayente, numDocDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 11 consulta por claseDocContrayente, numDocContrayente, claseDocDeLaContrayente,
     * numDocDeLaContrayente, primerApellidoContrayente,
     * segundoApellidoContrayente, primerNombreContrayente,
     * segundoNombreContrayente, primerApellidoDeLaContrayente,
     * segundoApellidoDeLaContrayente, primerNombreDeLaContrayente,
     * segundoNombreDeLaContrayente.
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso11(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {11, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 12 consulta por claseDocContrayente, numDocContrayente, claseDocDeLaContrayente,
     * numDocDeLaContrayente, primerApellidoContrayente,
     * segundoApellidoContrayente, primerNombreContrayente,
     * segundoNombreContrayente, primerApellidoDeLaContrayente,
     * segundoApellidoDeLaContrayente, primerNombreDeLaContrayente,
     * segundoNombreDeLaContrayente, fechaNacimientoElContrayente,
     * fechaNacimientoLaContrayente.
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso12(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {12, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 13 consulta por  primerApellidoContrayente, segundoApellidoContrayente,
     * primerNombreContrayente, segundoNombreContrayente,
     * primerApellidoDeLaContrayente, segundoApellidoDeLaContrayente,
     * primerNombreDeLaContrayente, segundoNombreDeLaContrayente
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso13(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {13, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 14 consulta por primerApellidoContrayente, segundoApellidoContrayente,
     * primerNombreContrayente, segundoNombreContrayente,
     * primerApellidoDeLaContrayente, segundoApellidoDeLaContrayente,
     * primerNombreDeLaContrayente, segundoNombreDeLaContrayente,
     * fechaNacimientoElContrayente, fechaNacimientoLaContrayente.
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso14(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {14, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 15 consulta por serial, fecha de
     * inscripcion, primerApellidoContrayente, segundoApellidoContrayente,
     * primerNombreContrayente, segundoNombreContrayente,
     * primerApellidoDeLaContrayente, segundoApellidoDeLaContrayente,
     * primerNombreDeLaContrayente, segundoNombreDeLaContrayente,
     * fechaCelebracionMatrimonio y se filtra por estado.
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso15(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {15, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));

    }

    /**
     * Caso 16 consulta por claseDocDeLaContrayente, numDocDeLaContrayente IN by
     * estado, colocar los parametros del filtro usando RCMdatos.setEstados(List
     * estados)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso16(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso16");
        if (rcmDatos.getClaseDocDeLaContrayente() != null && rcmDatos.getNumDocDeLaContrayente() != null) {
            return filtrarListaVRCM(consultaCaso2RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"ClaseDocDeLaContrayente, numDocDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 17 consulta por claseDocContrayente, numDocContrayente IN by estado, colocar los
     * parametros del filtro usando RCMdatos.setEstados(List parametros)
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso17(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso17");
        if (rcmDatos.getClaseDocContrayente() != null && rcmDatos.getNumDocContrayente() != null) {
            return filtrarListaVRCM(consultaCaso2RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"ClaseDocContrayente, numDocContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 18 consulta por serial, claseDocContrayente, numDocContrayente,
     * claseDocDeLaContrayente, numDocDeLaContrayente.
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso18(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso18");
        if (rcmDatos.getSerial() != null
                && ((rcmDatos.getClaseDocContrayente() != null && rcmDatos.getNumDocContrayente() != null)
                || (rcmDatos.getClaseDocDeLaContrayente() != null && rcmDatos.getNumDocDeLaContrayente() != null))) {
            return consultaCaso1_2RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial, ClaseDocContrayente, numDocContrayente, o ClaseDocDeLaContrayente, numDocDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     *
     * Caso 19 consulta por  serial, fechaInscripcion,
     * claseDocContrayente, numDocContrayente, claseDocDeLaContrayente,
     * numDocDeLaContrayente. Por limitaciones del webservice solo deben
     * enviarse los datos de uno de los contrayentes. Solo el serial y la fecha
     * de inscripción son datos obligatorios.
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso19(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso19");
        if (rcmDatos.getSerial() != null && rcmDatos.getFechaInscrip() != null
                && ((rcmDatos.getClaseDocContrayente() != null && rcmDatos.getNumDocContrayente() != null)
                || (rcmDatos.getClaseDocDeLaContrayente() != null && rcmDatos.getNumDocDeLaContrayente() != null))) {
            return consultaCaso1_2RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"Serial, fechaInscripcion, claseDocContrayente, numDocContrayente,"
                + " o claseDocDeLaContrayente, numDocDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 20 consulta por serial, un rango de fechas de inscripcion, codOficina IN by estado,
     * colocar los parametros del filtro usando RCMdatos.setEstados(List
     * estados)
     *
     * Este caso no esta soportado por el webservice
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso20(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Object[] messageArguments = {20, RCM};
        throw new WebServiceInvocationException(messageBundle(CASO_NO_SOPORTADO, messageArguments));
    }

    /**
     * Caso 21 Consulta por fechaCelebracionMatrimonio, codOficina,
     * claseDocContrayente, numDocContrayente, claseDocDeLaContrayente,
     * numDocDeLaContrayente, primerApellidoContrayente,
     * segundoApellidoContrayente, primerNombreContrayente,
     * segundoNombreContrayente, primerApellidoDeLaContrayente,
     * segundoApellidoDeLaContrayente, primerNombreDeLaContrayente,
     * segundoNombreDeLaContrayente. IN by estado
     *
     * Por limitaciones del webservice solo deben enviarse los datos de uno de
     * los contrayentes.
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso21(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso21");
        if (rcmDatos.getFechaCelebracionMatrimonio() != null && rcmDatos.getCodOficina() != null
                && ((rcmDatos.getPrimerApellidoContrayente() != null && rcmDatos.getPrimerNombreContrayente() != null)
                || (rcmDatos.getPrimerApellidoDeLaContrayente() != null && rcmDatos.getPrimerNombreDeLaContrayente() != null))) {

            return filtrarListaVRCM(consultaCaso3RCM(rcmDatos), rcmDatos.getEstados(), rcmDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"fechaCelebracionMatrimonio, codOficina, primerApellidoContrayente, primerNombreContrayente,"
                + " o primerApellidoDeLaContrayente, primerNombreDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 22 consulta por primerApellidoContrayente,
     * segundoApellidoContrayente, primerNombreContrayente,
     * segundoNombreContrayente, primerApellidoDeLaContrayente,
     * segundoApellidoDeLaContrayente, primerNombreDeLaContrayente,
     * segundoNombreDeLaContrayente, fechaCelebracionMatrimonio. El segundo
     * nombre y el segundo apellido de los contrayentes son opcionales. Solo es
     * necesario enviar los datos de uno de los contrayentes.
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso22(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso22");
        if (rcmDatos.getFechaCelebracionMatrimonio() != null
                && ((rcmDatos.getPrimerApellidoContrayente() != null
                && rcmDatos.getPrimerNombreContrayente() != null)
                || (rcmDatos.getPrimerApellidoDeLaContrayente() != null
                && rcmDatos.getPrimerNombreDeLaContrayente() != null))) {

            return consultaCaso3RCM(rcmDatos);
        } else {
            Object[] messageArguments = {"FechaCelebracionMatrimonio, primerApellidoContrayente, primerNombreContrayente,"
                + " o primerApellidoDeLaContrayente, primerNombreDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 23 consulta por primerApellidoContrayente,
     * segundoApellidoContrayente, primerNombreContrayente,
     * segundoNombreContrayente, primerApellidoDeLaContrayente,
     * segundoApellidoDeLaContrayente, primerNombreDeLaContrayente,
     * segundoNombreDeLaContrayente, fechaCelebracionMatrimonio y filtra por
     * estados. El segundo nombre y el segundo apellido de los contrayentes son
     * opcionales. Solo es necesario enviar los datos de uno de los
     * contrayentes.
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCM> consultarVRCMIDSYSTEMCaso23(RCMDatos rcmDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCMIDSYSTEMCaso23");
        if (rcmDatos.getFechaCelebracionMatrimonio() != null && rcmDatos.getEstados() != null
                && ((rcmDatos.getPrimerApellidoContrayente() != null && rcmDatos.getPrimerNombreContrayente() != null)
                || (rcmDatos.getPrimerApellidoDeLaContrayente() != null && rcmDatos.getPrimerNombreDeLaContrayente() != null))) {
            return filtrarListaVRCM(consultaCaso3RCM(rcmDatos), rcmDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"fechaCelebracionMatrimonio, estados, primerApellidoContrayente, primerNombreContrayente,"
                + " primerApellidoDeLaContrayente, primerNombreDeLaContrayente"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
