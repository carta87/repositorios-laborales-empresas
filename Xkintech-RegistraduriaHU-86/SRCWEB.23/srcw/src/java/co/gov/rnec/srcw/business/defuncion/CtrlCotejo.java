/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.ANINovedad;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.SircRCD;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * Realiza el proceso de cotejo entre las tablas RD y RCD, sircRCD, ANI y
 * ANINOVEDADES.
 *
 * @author Leonardo Reyes
 */
public class CtrlCotejo implements Job {

    private static final Logger LOG = Logger.getLogger(CtrlCotejo.class.getName());

    /**
     * <p>Ejecución del proceso de cotejo.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     * @param jec
     * @throws org.quartz.JobExecutionException
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        JpaGenericController<Rd> daoRD = new JpaGenericController<Rd>(Rd.class);
        String consulta = "";
        Date fecha = new Date();
        System.out.println("inicio cotejo: " + fecha);

        try {
            List<Rd> reportes = daoRD.findQuery("Rd.findByCotejo", null);

            if (reportes != null && !reportes.isEmpty()) {
                JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
                JpaGenericController<ANINovedad> daoANINovedad = new JpaGenericController<ANINovedad>(ANINovedad.class);
                JpaGenericController<Rcd> daoRcd = new JpaGenericController<Rcd>(Rcd.class);

                for (Rd r : reportes) {
                    String tablaEncuentroCotejo = "";

                    if (!r.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))) {
                        // Se verifica si existe en registro civil de defunción en la tabla RCD.
                        List<Rcd> rcds = daoRcd.findQuery("Rcd.findByConsultaEnLoteDocumento",
                                new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido"},
                                r.getClaseDocIdentidadFallecido(),
                                r.getNumDocIdentidadFallecido());

                        if (rcds != null && !rcds.isEmpty()) {
                            tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_RCD");
                        } else {
                            List<SircRCD> sRcds = null;
                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircRCD> daoSircRCD = new SircGenericController<SircRCD>(SircRCD.class, null, "COTEJO");
                                sRcds = daoSircRCD.findQuery("SircRCD.findByDocumento",
                                        new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido"},
                                        r.getClaseDocIdentidadFallecido(),
                                        r.getNumDocIdentidadFallecido());
                            } else {
                                try {
                                    sRcds = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(r.getClaseDocIdentidadFallecido(),
                                            r.getNumDocIdentidadFallecido());
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                }
                            }
                            if (sRcds != null && !sRcds.isEmpty()) {
                                tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_SIRC_RCD");
                            } else if (r.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                                List<ANINovedad> novedades = daoANINovedad.findQuery("ANINovedad.findByANINuip",
                                        new String[]{"aNINuip"},
                                        new Long(r.getNumDocIdentidadFallecido()));

                                if (novedades != null && !novedades.isEmpty()) {
                                    Ani a = daoAni.find("Ani.findByANINuip",
                                            new String[]{"aNINuip"},
                                            new Long(r.getNumDocIdentidadFallecido()));

                                    if (a != null) {
                                        int vigenciaMuerte = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE"));
                                        int vigenciaMuerteLey = Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009"));

                                        if (a.getVIGId() != null
                                                && (a.getVIGId() == vigenciaMuerte || a.getVIGId() == vigenciaMuerteLey)) {
                                            tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_ANI_NOVEDADES");
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Map<String, Object> params = new HashMap<String, Object>();
                        params.put("apellido1Fallecido", r.getApellido1Fallecido());
                        params.put("particulaFallecido", r.getParticulaFallecido());
                        params.put("apellido2Fallecido", r.getApellido2Fallecido());
                        params.put("nombre1Fallecido", r.getNombre1Fallecido());
                        params.put("nombre2Fallecido", r.getNombre2Fallecido());
                        params.put("codSexo", r.getSexo());
                        params.put("fechaDefuncion", r.getFechaDefuncion());

                        List<Rcd> rcds = daoRcd.findEntity("Rcd.findByNAFS", params);

                        if (rcds != null && !rcds.isEmpty()) {
                            tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_RCD");
                        } else {
                            List<SircRCD> sRcds = null;

                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                SircGenericController<SircRCD> daoSircRCD = new SircGenericController<SircRCD>(SircRCD.class, null, "COTEJO");
                                params = new HashMap<String, Object>();
                                params.put("apellido1Fallecido", r.getApellido1Fallecido());
                                if (r.getApellido2Fallecido() != null && !r.getApellido2Fallecido().equals("")) {
                                    params.put("apellido2Fallecido", r.getApellido2Fallecido());
                                }
                                params.put("nombre1Fallecido", r.getNombre1Fallecido());
                                if (r.getNombre2Fallecido() != null && !r.getNombre2Fallecido().equals("")) {
                                    params.put("nombre2Fallecido", r.getNombre2Fallecido());
                                }
                                params.put("sexo", r.getSexo());
                                params.put("fechaDefuncion", r.getFechaDefuncion());

                                consulta = "SELECT * FROM VRCD s WHERE ";
                                consulta += " s.apellido1Fallecido = :apellido1Fallecido ";
                                consulta += r.getApellido2Fallecido() == null || r.getApellido2Fallecido().equals("") ? " AND (s.apellido2Fallecido is null or s.apellido2Fallecido = '') " : " AND s.apellido2Fallecido = :apellido2Fallecido ";
                                consulta += " AND s.nombre1Fallecido = :nombre1Fallecido ";
                                consulta += r.getNombre2Fallecido() == null || r.getNombre2Fallecido().equals("") ? " AND (s.nombre2Fallecido is null or s.nombre2Fallecido = '') " : " AND s.nombre2Fallecido = :nombre2Fallecido ";
                                consulta += " AND s.sexo = :sexo ";
                                consulta += " AND s.fechaDefuncion = :fechaDefuncion";
                                sRcds = daoSircRCD.executeNativeQuery(consulta, true, params);
                            } else {
                                try {
                                    sRcds = ConsultarWebServiceRCD.buscarSircRCDNAF(r.getApellido1Fallecido(), r.getApellido2Fallecido(),
                                            r.getNombre1Fallecido(), r.getNombre2Fallecido(), r.getSexo(), r.getFechaDefuncion());
                                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                                    LOG.log(Level.SEVERE, null, ex);
                                }
                            }
                            if (sRcds != null && !sRcds.isEmpty()) {
                                tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_SIRC_RCD");
                            } else {
                                params = new HashMap<String, Object>();
                                params.put("aniApellido1", r.getApellido1Fallecido());
                                params.put("parId", Integer.parseInt(r.getParticulaFallecido()));
                                params.put("aniApellido2", r.getApellido2Fallecido() != null ? r.getApellido2Fallecido() : "");
                                params.put("aniNombre1", r.getNombre1Fallecido());
                                params.put("aniNombre2", r.getNombre2Fallecido() != null ? r.getNombre2Fallecido() : "");
                                params.put("aNISexo", r.getSexo());
                                params.put("vIGId1", Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE")));
                                params.put("vIGId2", Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_CANCELADA_POR_MUERTE_FACULTAD_LEY_1365_2009")));
                                List<Ani> res = daoAni.findEntity("Ani.findByNASV", params);

                                if (res != null && !res.isEmpty()) {
                                    tablaEncuentroCotejo = PropertyGetter.getConfigProperty("COTEJO_ANI");
                                }
                            }
                        }
                    }
                    if (!tablaEncuentroCotejo.equals("")) {
                        r.setTablaEncuentroCotejo(tablaEncuentroCotejo);
                        r.setFechaYHoraCotejo(new Date());
                        daoRD.edit(r);
                    }

                }
            } else {
                System.out.println("Cotejo: No hay registros para procesar");
            }
            System.out.println("Cotejo: Fin de proceso");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
    }

}
