/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;

/**
 * Contiene métodos comunes a las clases del paquete
 *
 * @author José Polo
 */
public class Validaciones {

    private static final Logger LOG = Logger.getLogger(Validaciones.class.getName());
    private static final String SIN_INFORMACION = PropertyGetter.getConfigProperty("SIN_INFORMACION");
    private static final String OTRO = PropertyGetter.getConfigProperty("OTRO");

    /**
     * Validar la información obtenida de los hijos legítimos en un RCM
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNuip</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     * 
     * @param hijo
     * @param oficina
     * @param usuario
     * @return 
     */
    public static Boolean validarHijoLegitimo(HijoLegitimo hijo, Oficina oficina, SgrUsuario usuario) {
        try {
            if (hijo.getSerial() != null && hijo.getFechaInscripcion() != null) {
                hijo.setSerial(String.valueOf(Integer.parseInt(hijo.getSerial())));
                String serial = hijo.getSerial();

                //validar serial
                if (serial != null && serial.length() < 10) {
                    String str = "";
                    for (int i = 1; i <= (10 - serial.length()); i++) {
                        str += "0";
                    }
                    serial = str + serial;
                }

                JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

                Map<String, Object> map = new HashMap<String, Object>();

                map.put("serial", serial);
                map.put("fechaInscripcion", hijo.getFechaInscripcion());

                SircRCNNuip sircRCNNuip = null;
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class,
                            oficina, usuario.getLogin());

                    sircRCNNuip = jpaSircRCNNuip.find("SircRCNNuip.findBySerialAndFechaInscripcion", map);
                } else {
                    try {

                        List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, hijo.getFechaInscripcion());

                        if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                            if (sircRCNNuipList.size() > 1) {
                                Object[] messageArguments = {"Validaciones.validarHijoLegitimo", serial + " " + hijo.getFechaInscripcion()};
                                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                            }
                            sircRCNNuip = sircRCNNuipList.get(0);
                        }
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }

                }
                if (sircRCNNuip != null) {
                    if (sircRCNNuip.getClaseDoc() != null && !sircRCNNuip.getClaseDoc().isEmpty()) {
                        ClaseDoc c = jpaClaseDoc.find(sircRCNNuip.getClaseDoc());

                        if (c == null) {
                            c = jpaClaseDoc.find(OTRO);
                        }

                        hijo.setClaseDocIdentidadInscrito(c);
                    } else {
                        hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(SIN_INFORMACION));
                    }

                    hijo.setNumeroDocIdentidadInscrito(sircRCNNuip.getNUIPNumerico() != null ? sircRCNNuip.getNUIPNumerico() : "");
                    hijo.setPrimerApellido(sircRCNNuip.getApellido1());
                    hijo.setPrimerNombre(sircRCNNuip.getNombre1());
                    hijo.setSegundoApellido(sircRCNNuip.getApellido2());
                    hijo.setSegundoNombre(sircRCNNuip.getNombre2());
                } else {
                    SircRCNNip sircRCNNip = null;
                    if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                        SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class,
                                oficina, usuario.getLogin());
                        sircRCNNip = jpaSircRCNNip.find("SircRCNNip.findBySerialAndFechaInscripcion", map);
                    } else {
                        try {
                            List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, hijo.getFechaInscripcion());
                            if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                                if (sircRCNNipList.size() > 1) {
                                    Object[] messageArguments = {"Validaciones.validarHijoLegitimo", serial + " " + hijo.getFechaInscripcion()};
                                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                                }
                                sircRCNNip = sircRCNNipList.get(0);
                            }
                        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                            LOG.log(Level.SEVERE, null, ex);
                        }
                    }
                    if (sircRCNNip != null) {
                        if (sircRCNNip.getClaseDoc() != null && !sircRCNNip.getClaseDoc().isEmpty()) {
                            ClaseDoc c = jpaClaseDoc.find(sircRCNNip.getClaseDoc());

                            if (c == null) {
                                c = jpaClaseDoc.find(OTRO);
                            }

                            hijo.setClaseDocIdentidadInscrito(c);
                        } else {
                            hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(SIN_INFORMACION));
                        }

                        hijo.setNumeroDocIdentidadInscrito(sircRCNNip.getNip() != null ? sircRCNNip.getNip() : "");
                        hijo.setPrimerApellido(sircRCNNip.getApellido1());
                        hijo.setPrimerNombre(sircRCNNip.getNombre1());
                        hijo.setSegundoApellido(sircRCNNip.getApellido2());
                        hijo.setSegundoNombre(sircRCNNip.getNombre2());
                    } else {
                        map.put("serial", hijo.getSerial());
                        Rcn rcn = jpaRcn.find("Rcn.findBySerialAndFechaInscripcion", map);

                        if (rcn != null) {
                            if (rcn.getClaseDocIdentidadInscrito() != null) {
                                ClaseDoc c = jpaClaseDoc.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());

                                if (c == null) {
                                    c = jpaClaseDoc.find(OTRO);
                                }

                                hijo.setClaseDocIdentidadInscrito(c);
                            } else {
                                hijo.setClaseDocIdentidadInscrito(jpaClaseDoc.find(SIN_INFORMACION));
                            }

                            hijo.setNumeroDocIdentidadInscrito(rcn.getNumeroDocIdentidadInscrito());
                            hijo.setPrimerApellido(rcn.getPrimerApellidoInscrito());
                            hijo.setPrimerNombre(rcn.getPrimerNombreInscrito());
                            hijo.setSegundoApellido(rcn.getSegundoApellidoInscrito());
                            hijo.setSegundoNombre(rcn.getSegundoNombreInscrito());
                        } else {
                            return Boolean.FALSE;
                        }
                    }
                }

                return Boolean.TRUE;
            } else {
                return Boolean.FALSE;
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Error consultando hijo legitimo: {0}", ex.getMessage());
            return Boolean.FALSE;
        }
    }
}
