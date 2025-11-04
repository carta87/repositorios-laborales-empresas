package co.gov.rnec.srcw.fachadas;

import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso1RCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso1_3RCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso2_3RCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso2_4RCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso3RCN;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSVRCN.consultaCaso4RCN;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.modelos.RCNDatos;
import static co.gov.rnec.srcw.util.Constantes.FALTAN_DATOS_OBLIGATORIOS;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import static co.gov.rnec.srcw.util.Utilidades.filtrarListaVRCN;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vrcn.RegistroVRCN;

/**
 * Fachada para las consultas por RCN al web service
 *
 * @author José Polo
 */
public class RCNFacade {

    private static RCNFacade instance;
    private static final Logger LOG = Logger.getLogger(RCMFacade.class.getName());

    /**
     * Constructor principal de la clase
     */
    private RCNFacade() {
    }

    public static RCNFacade getInstance() {
        if (instance == null) {
            synchronized (RCNFacade.class) {
                if (instance == null) {
                    instance = new RCNFacade();
                }
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

    /**
     * Caso 1 consulta por serial, fechaInscrip IN estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso1(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso1");
        if (rcnDatos.getSerial() != null && rcnDatos.getFechaInscrip() != null && rcnDatos.getEstado() != null) {
            return consultaCaso1RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, estado"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 2 consulta por serial, fechaInscripcion, codOficina solo el serial
     * es obligatorio
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso2(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso2");
        if (rcnDatos.getSerial() != null) {
            return consultaCaso1RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 3 consulta por serial, fechaInscripcion, IN by estado
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso3(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso3");
        if (rcnDatos.getSerial() != null && rcnDatos.getFechaInscrip() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso1RCN(rcnDatos), rcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 4 consulta por serial, codOficina, IN by estado, colocar los
     * parametros del filtro usando RCNdatos.setEstados(List estados)
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso4(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso4");
        if (rcnDatos.getSerial() != null && rcnDatos.getCodOficina() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso1RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"serial, codOficina, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 5 consulta por serial, fechaInscripcion, codOficina, IN by estado,
     * colocar los parametros del filtro usando RCNdatos.setEstados(List
     * parametros)
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso5(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso5");
        if (rcnDatos.getSerial() != null && rcnDatos.getFechaInscrip() != null && rcnDatos.getCodOficina() != null
                && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso1RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion, codOficina, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 6 consulta por serial, codOficina
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso6(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso6");
        if (rcnDatos.getSerial() != null && rcnDatos.getCodOficina() != null) {
            return consultaCaso1RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"6 RCN", "consulta por consulta por serial, codOficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 7 consulta por serial, fechaInscripcion
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso7(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso7");
        if (rcnDatos.getSerial() != null && rcnDatos.getFechaInscrip() != null) {
            return consultaCaso1RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripcion"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 8 consulta por serial
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso8(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso8");
        if (rcnDatos.getSerial() != null) {
            return consultaCaso1RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"serial"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 9 consulta por serial IN estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso9(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso9");
        if (rcnDatos.getSerial() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso1RCN(rcnDatos), rcnDatos.getEstados(), null);
        } else {
            Object[] messageArguments = {"serial, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 10 consulta por claseDoc, nuip
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso10(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso10");
        if (rcnDatos.getClaseDoc() != null && rcnDatos.getNuip() != null) {
            return consultaCaso2_3RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"claseDoc, nuip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 11 consulta por nuip IN estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso11(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso11");
        if (rcnDatos.getNuip() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso3RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"nuip, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 12 consulta por primer nombre, segundo nombre, primer apellido,
     * segundo apellido, sexo, fecha nacimiento in codOficina and in estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso12(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso12");
        if (rcnDatos.getCodOficina() != null && rcnDatos.getPrimerNombre() != null
                && rcnDatos.getPrimerApellido() != null && rcnDatos.getFechaNacimiento() != null
                && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso4RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"codOficina, primerNombre, primerApellido, fechaNacimiento, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 13 consulta por claseDoc, NUIPNumerico, primer nombre, segundo
     * nombre, primer apellido, segundo apellido, fecha nacimiento,
     * paisNacimiento, deptoNacimiento, mpioNacimiento, corregNacimiento
     *
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso13(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso13");
        if (rcnDatos.getNuip() != null && rcnDatos.getClaseDoc() != null
                && rcnDatos.getPrimerNombre() != null
                && rcnDatos.getPrimerApellido() != null
                && rcnDatos.getFechaNacimiento() != null) {
            return consultaCaso2_4RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"claseDoc, NUIPNumerico, primerNombre, primerApellido, fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Consulta por nuip, este metodo cubre los casos 14,15,16 ya que el
     * webservice recibe un nuip en formato String y realiza la consulta
     * dependiendo de si es alfanumerico o numerico.
     *
     * Si se envia un nuip alfanumerico se retorna el nuip numerico.
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCasos14_15_16(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso14_15_16");
        if (rcnDatos.getNuip() != null) {
            return consultaCaso3RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"nuip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 17 consulta por nombres, apellidos, sexo y fecha de nacimiento
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso17(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso17");
        if (rcnDatos.getPrimerNombre() != null
                && rcnDatos.getPrimerApellido() != null
                && rcnDatos.getFechaNacimiento() != null) {
            return consultaCaso4RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"primerNombre, primerApellido, fechaNacimiento"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 18 consulta por serial, fecha inscripción y nuip
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso18(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso18");
        if (rcnDatos.getSerial() != null && rcnDatos.getFechaInscrip() != null && rcnDatos.getNuip() != null) {
            return consultaCaso1_3RCN(rcnDatos);
        } else {
            Object[] messageArguments = {"serial, fechaInscripción, nuip"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 20 consulta por clase de documento, nuip IN estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso20(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso20");
        if (rcnDatos.getClaseDoc() != null && rcnDatos.getNuip() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso2_3RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"claseDoc, nuip, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 21 consulta por nombres, apellidos, fecha de nacimiento, sexo IN
     * estados
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso21(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso21");
        if (rcnDatos.getPrimerNombre() != null && rcnDatos.getPrimerApellido() != null
                && rcnDatos.getFechaNacimiento() != null && rcnDatos.getEstados() != null) {
            return filtrarListaVRCN(consultaCaso4RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"primerNombre, primerApellido, fechaNacimiento, estados"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }

    /**
     * Caso 22 consulta por primer nombre, segundo nombre, primer apellido,
     * segundo apellido, sexo, fecha nacimiento in codOficina
     *
     * @param rcnDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public List<RegistroVRCN> consultarVRCNIDSYSTEMCaso22(RCNDatos rcnDatos) throws WebServiceInvocationException {
        LOG.log(Level.FINE, "consultarVRCNIDSYSTEMCaso22");
        if (rcnDatos.getPrimerNombre() != null
                && rcnDatos.getPrimerApellido() != null
                && rcnDatos.getFechaNacimiento() != null) {
            return filtrarListaVRCN(consultaCaso4RCN(rcnDatos), rcnDatos.getEstados(), rcnDatos.getCodOficina());
        } else {
            Object[] messageArguments = {"primerNombre, primerApellido, fechaNacimiento, estados, codOficina"};
            throw new WebServiceInvocationException(messageBundle(FALTAN_DATOS_OBLIGATORIOS, messageArguments));
        }
    }
}
