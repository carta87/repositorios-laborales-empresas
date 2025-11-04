/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircRCNNip;
import java.text.ParseException;

import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 * <p>
 * Métodos y funciones para lógica de negocio de reporte de defunción.
 * <br>
 * Fecha de Creación: 23/04/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ReporteDefuncion {

    private static final Logger LOG = Logger.getLogger(ReporteDefuncion.class.getName());

    /**
     * Oficina que realiza el reemplazo.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el reemplazo.
     */
    private String usuario;

    /**
     *
     */
    private String msgString;
    //Clases
    private final String CLASE_NUEVO = "CREACION";

    /**
     * <p>
     * Inicializa un objeto con la información de oficina y usuario que
     * reporta.</p>
     *
     * @param oficina oficina donde se realiza el reemplazo.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public ReporteDefuncion(Oficina oficina, String usuario) {
        this.oficina = oficina;
        this.usuario = usuario;
    }

    /**
     *
     */
    public String getMsgString() {
        return msgString;
    }

    /**
     * Valida si existe o no un registro en la tabla RD con la clase y el número
     * del documento de identidad.
     *
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentitadFallecido número del documento de identidad.
     * @param codOficina código de la entidad que reporta.
     * @return un objeto Rd con los datos encontrados .
     */
    public Rd entidadYaEfectuoReporteDocumento(String claseDocIdentidadFallecido, String numDocIdentitadFallecido, String codOficina) {

        Rd rd = null;

        JpaGenericController<Rd> rdDao = new JpaGenericController<Rd>(Rd.class, JpaGenericController.SRCW);

        String[] params = {"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "codOficina"};

        rd = rdDao.find("Rd.findByDatosIden", params, claseDocIdentidadFallecido, numDocIdentitadFallecido, codOficina);

        return rd;
    }

    /**
     * Valida si existe la persona en la tabla ANI del documento de identidad.
     *
     * @param numDocIdentitadFallecido número del documento de identidad.
     * @return el objeto Ani con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Ani buscarDocumentoAni(String numDocIdentitadFallecido) {

        JpaGenericController<Ani> aniDao = new JpaGenericController<Ani>(Ani.class, JpaGenericController.SRCW);

        Ani ani = aniDao.find(Long.parseLong(numDocIdentitadFallecido));

        return ani;
    }

    /**
     * Valida si existe la persona en la tabla SircTI del documento de
     * identidad.
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentitadFallecido número del documento de identidad.
     * @return el objeto SircTI con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentitadFallecido) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);

            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentitadFallecido);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentitadFallecido);

                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"ReporteDefuncion.buscarDocumentoSircRCNNuip", numDocIdentitadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircTI;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @param numDocIdentitadFallecido número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentitadFallecido) {
        SircRCNNip sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            sircRCN = sircRCNDao.find("SircRCNNip.findByNip",
                    new String[]{"nip"}, numDocIdentitadFallecido);
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocIdentitadFallecido);
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"ReporteDefuncion.buscarDocumentoSircRCNNip", numDocIdentitadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * @param numDocIdentidadFallecido
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String numDocIdentidadFallecido) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircRCNNuip sircRCN;
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            if (numDocIdentidadFallecido.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumerico",
                        new String[]{"nUIPNumerico"}, numDocIdentidadFallecido);
            } else {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumerico",
                        new String[]{"nUIPAlfanumerico"}, numDocIdentidadFallecido);
            }
            return sircRCN;

        } else {
            SircRCNNuip sircRCNNuip = null;
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentidadFallecido);

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"ReporteDefuncion.buscarDocumentoSircRCNNuip", numDocIdentidadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNuip = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

            return sircRCNNuip;
        }
    }

    public boolean grabarRD(Rd reporte) {
        boolean grabado = false;
        msgString = "";

        if (reporte == null) {
            msgString = "No hay un datos a guardar.";
            return grabado;
        }
        /*
         if (!this.validarFechas(reporte.getFechaDefuncion(), null, null, reporte.getFechaDiligencia(), reporte.getFechaReporte())) {
         reporte.setInconsistenciaFechas("Error");
         }*/
        reporte.setFechaYHoraGrabacion(new Date());

        try {
            JpaGenericController jpaRd = new JpaGenericController(Rd.class, JpaGenericController.SRCW);
            grabado = jpaRd.create(reporte);

            if (!grabado) {
                msgString = jpaRd.getMsgString();
            }
        } catch (Exception ex) {
            msgString = "Error al grabar el reporte: " + ex.getMessage();
            System.out.println(new Date() + " - " + msgString);
        }

        return grabado;
    }
}
