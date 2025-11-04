/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 *
 * @author Henry
 */
@ManagedBean(name = "reemplazoBean")
@SessionScoped
public class ReemplazoBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    private static final Logger LOG = Logger.getLogger(ReemplazoBean.class.getName());
    /**
     * Codigo Nota Reemplazado
     */
    private static final String NOTA_REEMPLAZADO_POR = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");

    /**
     * Codigo Nota Reemplazo
     */
    private static final String NOTA_REEMPLAZO_A = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");

    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    private static final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    private static final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    private static final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");
    private static final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    private static final String TIPO_EVENTO_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");

    /**
     * DAO que realiza consultas sobre la tabla RCD
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * DAO que realiza consultas sobre la tabla RCM
     */
    private JpaGenericController<Rcm> daoRcm;

    /**
     * DAO que realiza consultas sobre la tabla RCN
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * DAO que realiza consultas sobre la tabla VRCD
     */
    private SircGenericController<SircRCD> daoSircRCD;

    /**
     * DAO que realiza consultas sobre la tabla VRCM
     */
    private SircGenericController<SircRCM> daoSircRCM;

    /**
     * DAO que realiza consultas sobre la tabla VNIPRCN
     */
    private SircGenericController<SircRCNNip> daoSircRCNNip;

    /**
     * DAO que realiza consultas sobre la tabla VRCN
     */
    private SircGenericController<SircRCNNuip> daoSircRCNNuip;

    /**
     * DAO que realiza consultas sobre la tabla actualizacionesSirc
     */
    private JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc;
    // </editor-fold>

    // <editor-fold desc="Inicializar Variables" defaultstate="collapsed"> 
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        daoRcd = new JpaGenericController<Rcd>(Rcd.class);
        daoRcm = new JpaGenericController<Rcm>(Rcm.class);
        daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        /*daoSircRCD = new SircGenericController<SircRCD>(SircRCD.class, null, null);
        daoSircRCM = new SircGenericController<SircRCM>(SircRCM.class, null, null);
        daoSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, null, null);
        daoSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, null, null);*/
        daoActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
    }
    // </editor-fold>

    // <editor-fold desc="Obterner Rcd Reemplazado Por Rcd" defaultstate="collapsed">
    /**
     * Busca el registro RCD reemplazado por el RCD nuevo
     *
     * @param rcdNuevo el registro RCD nuevo (el que reemplaza)
     * @return el registro que fue reemplazado (el que quedo invalido)
     */
    public Rcd obternerRcdReemplazadoPorRcd(Rcd rcdNuevo) {
        if (rcdNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcd(rcdNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazado != null && fechaInscReemplazado.length() == 8) {
                    String dia = fechaInscReemplazado.substring(0, 2);
                    String mes = fechaInscReemplazado.substring(2, 4);
                    String anio = fechaInscReemplazado.substring(4, 8);
                    fechaInscReemplazado = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazado);
                if (serialReemplazado != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_INVALIDO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_INSCRIPCION);
                    List<Rcd> posiblesRegistrosReemplazados = buscarRegistrosRCDSerialFechaInsc(serialReemplazado, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (posiblesRegistrosReemplazados != null && !posiblesRegistrosReemplazados.isEmpty()) {
                        for (Rcd posibleRegistroReemplazado : posiblesRegistrosReemplazados) {
                            List<Rcd> registrosQuePosiblementeReemplazaron = obternerRegistrosRcdQuePosiblementeReemplazonARcd(posibleRegistroReemplazado);
                            if (registrosQuePosiblementeReemplazaron != null) {
                                for (Rcd rcdQueReemplaza : registrosQuePosiblementeReemplazaron) {
                                    //Si efectivamente fue reemplazado por el rcdNuevo
                                    if (rcdQueReemplaza.equals(rcdNuevo)) {
                                        return posibleRegistroReemplazado;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner Rcm Reemplazado Por Rcm" defaultstate="collapsed">
    /**
     * Busca el registro RCM reemplazado por el RCM nuevo
     *
     * @param rcmNuevo el registro RCM nuevo (el que reemplaza)
     * @return el registro que fue reemplazado (el que quedo invalido)
     */
    public Rcm obternerRcmReemplazadoPorRcm(Rcm rcmNuevo) {
        if (rcmNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcm(rcmNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazado != null && fechaInscReemplazado.length() == 8) {
                    String dia = fechaInscReemplazado.substring(0, 2);
                    String mes = fechaInscReemplazado.substring(2, 4);
                    String anio = fechaInscReemplazado.substring(4, 8);
                    fechaInscReemplazado = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazado);
                if (serialReemplazado != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_INVALIDO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_INSCRIPCION);
                    List<Rcm> posiblesRegistrosReemplazados = buscarRegistrosRCMSerialFechaInsc(serialReemplazado, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (posiblesRegistrosReemplazados != null && !posiblesRegistrosReemplazados.isEmpty()) {
                        for (Rcm posibleRegistroReemplazado : posiblesRegistrosReemplazados) {
                            List<Rcm> registrosQuePosiblementeReemplazaron = obternerRegistrosRcmQuePosiblementeReemplazonARcm(posibleRegistroReemplazado);
                            if (registrosQuePosiblementeReemplazaron != null) {
                                for (Rcm rcmQueReemplaza : registrosQuePosiblementeReemplazaron) {
                                    //Si efectivamente fue reemplazado por el rcmNuevo
                                    if (rcmQueReemplaza.equals(rcmNuevo)) {
                                        return posibleRegistroReemplazado;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner Rcn Reemplazado Por Rcn" defaultstate="collapsed">
    /**
     * Busca el registro RCN reemplazado por el RCN nuevo
     *
     * @param rcnNuevo el registro RCN nuevo (el que reemplaza)
     * @return el registro que fue reemplazado (el que quedo invalido)
     */
    public Rcn obternerRcnReemplazadoPorRcn(Rcn rcnNuevo) {
        if (rcnNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcn(rcnNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazado != null && fechaInscReemplazado.length() == 8) {
                    String dia = fechaInscReemplazado.substring(0, 2);
                    String mes = fechaInscReemplazado.substring(2, 4);
                    String anio = fechaInscReemplazado.substring(4, 8);
                    fechaInscReemplazado = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazado);
                if (serialReemplazado != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_INVALIDO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_REEMPLAZO);
                    tiposEventoRcx.add(TIPO_EVENTO_INSCRIPCION);
                    List<Rcn> posiblesRegistrosReemplazados = buscarRegistrosRCNSerialFechaInsc(serialReemplazado, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (posiblesRegistrosReemplazados != null && !posiblesRegistrosReemplazados.isEmpty()) {
                        for (Rcn posibleRegistroReemplazado : posiblesRegistrosReemplazados) {
                            List<Rcn> registrosQuePosiblementeReemplazaron = obternerRegistrosRcnQuePosiblementeReemplazonARcn(posibleRegistroReemplazado);
                            if (registrosQuePosiblementeReemplazaron != null) {
                                for (Rcn rcnQueReemplaza : registrosQuePosiblementeReemplazaron) {
                                    //Si efectivamente fue reemplazado por el rcnNuevo
                                    if (rcnQueReemplaza.equals(rcnNuevo)) {
                                        return posibleRegistroReemplazado;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner SircRCD Reemplazado Por Rcd" defaultstate="collapsed">
    /**
     * Obterner SircRCD Reemplazado Por Rcx
     *
     * @param rcdNuevo el registro RCD nuevo (el que reemplaza)
     * @return el registro SircRCD que fue reemplazado (el que quedo invalido)
     */
    public SircRCD obtenerSircRCDReemplazadoPorRcd(Rcd rcdNuevo) {
        if (rcdNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcd(rcdNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);

                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {
                    //Buscar en la tabla VRCD
                    List<SircRCD> sircRcdEncontrados = buscarRegistrosSircRCDSerialFechaInsc(
                            serialReemplazado, fechaInscrReemplazado);
                    if (sircRcdEncontrados != null && !sircRcdEncontrados.isEmpty()) {
                        for (SircRCD sircRcdEncontrado : sircRcdEncontrados) {
                            Rcd reemplazadoPor = obtenerRcdQueReemplazoASircRCD(sircRcdEncontrado);
                            if (reemplazadoPor != null) {
                                //Si efectivamente fue reemplazado por el rcdNuevo
                                if (reemplazadoPor.equals(rcdNuevo)) {
                                    return sircRcdEncontrado;
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner SircRCM Reemplazado Por Rcm" defaultstate="collapsed">
    /**
     * Obterner SircRCM Reemplazado Por Rcm
     *
     * @param rcmNuevo el registro RCM nuevo (el que reemplaza)
     * @return el registro SircRCM que fue reemplazado (el que quedo invalido)
     */
    public SircRCM obtenerSircRCMReemplazadoPorRcm(Rcm rcmNuevo) {
        if (rcmNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcm(rcmNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {

                    //Buscar en la tabla VRCM
                    List<SircRCM> sircRcmEncontrados = buscarRegistrosSircRCMSerialFechaInscEstadoValido(
                            serialReemplazado, fechaInscrReemplazado);
                    if (sircRcmEncontrados != null && !sircRcmEncontrados.isEmpty()) {
                        for (SircRCM sircRcmEncontrado : sircRcmEncontrados) {
                            Rcm reemplazadoPor = obtenerRcmQueReemplazoASircRCM(sircRcmEncontrado);
                            if (reemplazadoPor != null) {
                                //Si efectivamente fue reemplazado por el rcmNuevo
                                if (reemplazadoPor.equals(rcmNuevo)) {
                                    return sircRcmEncontrado;
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner SircRCNNip Reemplazado Por Rcm" defaultstate="collapsed">
    /**
     * Obterner SircRCNNip Reemplazado Por Rcn
     *
     * @param rcnNuevo el registro RCN nuevo (el que reemplaza)
     * @return el registro SircRCNNip que fue reemplazado (el que quedo
     * invalido)
     */
    public SircRCNNip obtenerSircRCNNipReemplazadoPorRcn(Rcn rcnNuevo) {
        if (rcnNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcn(rcnNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {

                    //Buscar en la tabla VNIPRCN
                    List<SircRCNNip> sircRcnNipEncontrados = buscarRegistrosSircRCNNipSerialFechaInsc(
                            serialReemplazado, fechaInscrReemplazado);
                    if (sircRcnNipEncontrados != null && !sircRcnNipEncontrados.isEmpty()) {
                        for (SircRCNNip sircRcnNipEncontrado : sircRcnNipEncontrados) {
                            Rcn reemplazadoPor = obtenerRcnQueReemplazoASircRCNNip(sircRcnNipEncontrado);
                            if (reemplazadoPor != null) {
                                //Si efectivamente fue reemplazado por el rcnNuevo
                                if (reemplazadoPor.equals(rcnNuevo)) {
                                    return sircRcnNipEncontrado;
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner SircRCNNuip Reemplazado Por Rcn" defaultstate="collapsed">
    /**
     * Obterner SircRCNNuip Reemplazado Por Rcx
     *
     * @param rcnNuevo el registro RCX nuevo (el que reemplaza)
     * @return el registro SircRCNNuip que fue reemplazado (el que quedo
     * invalido)
     */
    public SircRCNNuip obtenerSircRCNNuipReemplazadoPorRcn(Rcn rcnNuevo) {
        if (rcnNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcn(rcnNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {

                    //Buscar en la tabla VRCN
                    List<SircRCNNuip> sircRcnNuipEncontrados = buscarRegistrosSircRCNNuipSerialFechaInsc(
                            serialReemplazado, fechaInscrReemplazado);
                    if (sircRcnNuipEncontrados != null && !sircRcnNuipEncontrados.isEmpty()) {
                        for (SircRCNNuip sircRcnNuipEncontrado : sircRcnNuipEncontrados) {
                            Rcn reemplazadoPor = obtenerRcnQueReemplazoASircRCNNuip(sircRcnNuipEncontrado);
                            if (reemplazadoPor != null) {
                                //Si efectivamente fue reemplazado por el rcnNuevo
                                if (reemplazadoPor.equals(rcnNuevo)) {
                                    return sircRcnNuipEncontrado;
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Utilidades" defaultstate="collapsed">
    // <editor-fold desc="Obtener Rcd Que Reemplazo A SircRCD" defaultstate="collapsed">
    /**
     * Busca el RCD que Reemplazo al SircRCD reemplazado
     *
     * @param rcxReemplazadoInvalido el registro reemplazado (el que quedo
     * invalido)
     * @return el registro RCD nuevo (el que lo reemplazo)
     */
    private Rcd obtenerRcdQueReemplazoASircRCD(SircRCD sircRcdReemplazadoInvalido) {
        ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                sircRcdReemplazadoInvalido.getSerial(), sircRcdReemplazadoInvalido.getFechaInscripcion());
        if (actualizacionesSirc.getNota().getCodNota().toString().equals(NOTA_REEMPLAZADO_POR)) {
            String notaReemplazadoPor = actualizacionesSirc.getDescripcionNota();
            System.out.println("actualizacionesSircRCD notaReemplazadoPor === " + notaReemplazadoPor);
            Pattern p = Pattern.compile("[0-9]+");
            Matcher m = p.matcher(notaReemplazadoPor);
            List<String> lista = new ArrayList<String>();
            while (m.find()) {
                lista.add(m.group());
            }
            if (lista.size() >= 2) {
                String serialReemplazadoPor = lista.get(0);
                String fechaInscReemplazadoPor = lista.get(1);
                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                if (serialReemplazadoPor != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_GRABADO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    List<Rcd> rcdEncontrados = buscarRegistrosRCDSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (rcdEncontrados != null && !rcdEncontrados.isEmpty()) {
                        Rcd rcdReemplazado = rcdEncontrados.get(0);
                        return rcdReemplazado;
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Rcm Que Reemplazo A SircRCM" defaultstate="collapsed">
    /**
     * Busca el RCM que Reemplazo al SircRCM reemplazado
     *
     * @param sircRcmReemplazadoInvalido el registro reemplazado (el que quedo
     * invalido)
     * @return el registro RCX nuevo (el que lo reemplazo)
     */
    private Rcm obtenerRcmQueReemplazoASircRCM(SircRCM sircRcmReemplazadoInvalido) {
        ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                sircRcmReemplazadoInvalido.getSerial(), sircRcmReemplazadoInvalido.getFechaInscripcion());
        if (actualizacionesSirc != null) {
            if (actualizacionesSirc.getNota().getCodNota().toString().equals(NOTA_REEMPLAZADO_POR)) {
                String notaReemplazadoPor = actualizacionesSirc.getDescripcionNota();
                System.out.println("actualizacionesSircRCM notaReemplazadoPor === " + notaReemplazadoPor);
                Pattern p = Pattern.compile("[0-9]+");
                Matcher m = p.matcher(notaReemplazadoPor);
                List<String> lista = new ArrayList<String>();
                while (m.find()) {
                    lista.add(m.group());
                }
                if (lista.size() >= 2) {
                    String serialReemplazadoPor = lista.get(0);
                    String fechaInscReemplazadoPor = lista.get(1);
                    System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                    System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                    FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                    if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                        String dia = fechaInscReemplazadoPor.substring(0, 2);
                        String mes = fechaInscReemplazadoPor.substring(2, 4);
                        String anio = fechaInscReemplazadoPor.substring(4, 8);
                        fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                    }
                    fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                    if (serialReemplazadoPor != null) {
                        List<String> estadosProceso = new ArrayList<String>();
                        estadosProceso.add(ESTADO_GRABADO);
                        List<String> tiposEventoRcx = new ArrayList<String>();
                        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                        tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                        List<Rcm> rcmEncontrados = buscarRegistrosRCMSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                        if (rcmEncontrados != null && !rcmEncontrados.isEmpty()) {
                            Rcm rcmReemplazado = rcmEncontrados.get(0);
                            return rcmReemplazado;
                        }
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Rcn Que Reemplazo A SircRCNNip" defaultstate="collapsed">
    /**
     * Busca el RCN que Reemplazo al SircRCNNip reemplazado
     *
     * @param sircRcnNipReemplazadoInvalido el registro reemplazado (el que
     * quedo invalido)
     * @return el registro RCX nuevo (el que lo reemplazo)
     */
    private Rcn obtenerRcnQueReemplazoASircRCNNip(SircRCNNip sircRcnNipReemplazadoInvalido) {
        ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                sircRcnNipReemplazadoInvalido.getSerial(), sircRcnNipReemplazadoInvalido.getFechaInscripcion());
        if (actualizacionesSirc.getNota().getCodNota().toString().equals(NOTA_REEMPLAZADO_POR)) {
            String notaReemplazadoPor = actualizacionesSirc.getDescripcionNota();
            System.out.println("actualizacionesSircRCN notaReemplazadoPor === " + notaReemplazadoPor);
            Pattern p = Pattern.compile("[0-9]+");
            Matcher m = p.matcher(notaReemplazadoPor);
            List<String> lista = new ArrayList<String>();
            while (m.find()) {
                lista.add(m.group());
            }
            if (lista.size() >= 2) {
                String serialReemplazadoPor = lista.get(0);
                String fechaInscReemplazadoPor = lista.get(1);
                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                if (serialReemplazadoPor != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_GRABADO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    List<Rcn> rcnEncontrados = buscarRegistrosRCNSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (rcnEncontrados != null && !rcnEncontrados.isEmpty()) {
                        Rcn rcnReemplazado = rcnEncontrados.get(0);
                        return rcnReemplazado;
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Rcn Que Reemplazo A SircRCNNuip" defaultstate="collapsed">
    /**
     * Busca el RCX que Reemplazo al SircRCNNuip reemplazado
     *
     * @param sircRcnNuipReemplazadoInvalido el registro reemplazado (el que
     * quedo invalido)
     * @return el registro RCX nuevo (el que lo reemplazo)
     */
    private Rcn obtenerRcnQueReemplazoASircRCNNuip(SircRCNNuip sircRcnNuipReemplazadoInvalido) {
        ActualizacionesSirc actualizacionesSirc = obtenerActualizacionesSircPorSerialYFechaInsc(
                sircRcnNuipReemplazadoInvalido.getSerial(), sircRcnNuipReemplazadoInvalido.getFechaInscripcion());
        if (actualizacionesSirc.getNota().getCodNota().toString().equals(NOTA_REEMPLAZADO_POR)) {
            String notaReemplazadoPor = actualizacionesSirc.getDescripcionNota();
            System.out.println("actualizacionesSircRCN notaReemplazadoPor === " + notaReemplazadoPor);
            Pattern p = Pattern.compile("[0-9]+");
            Matcher m = p.matcher(notaReemplazadoPor);
            List<String> lista = new ArrayList<String>();
            while (m.find()) {
                lista.add(m.group());
            }
            if (lista.size() >= 2) {
                String serialReemplazadoPor = lista.get(0);
                String fechaInscReemplazadoPor = lista.get(1);
                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                }
                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                if (serialReemplazadoPor != null) {
                    List<String> estadosProceso = new ArrayList<String>();
                    estadosProceso.add(ESTADO_GRABADO);
                    List<String> tiposEventoRcx = new ArrayList<String>();
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                    List<Rcn> rcnEncontrados = buscarRegistrosRCNSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                    if (rcnEncontrados != null && !rcnEncontrados.isEmpty()) {
                        Rcn rcnReemplazado = rcnEncontrados.get(0);
                        return rcnReemplazado;
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>  

    // <editor-fold desc="Obterner Registros Rcd Que Posiblemente Reemplazon A Rcd" defaultstate="collapsed">
    /**
     * Busca la lista de registros RCD que posiblemente reemplazaron al registro
     * RCD reemplazado invalido
     *
     * @param rcdReemplazadoInvalido el registro reemplazado (el que quedo
     * invalido)
     * @return la lista de registros RCD que posiblemente reemplazaron al
     * registro
     */
    private List<Rcd> obternerRegistrosRcdQuePosiblementeReemplazonARcd(Rcd rcdReemplazadoInvalido) {
        if (rcdReemplazadoInvalido != null) {
            String notas = rcdReemplazadoInvalido.getNotas();
            if (notas != null) {
                System.out.println("+++NOTAS " + notas);
                List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                        = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        System.out.println("xxx cod " + notaConInfoAdicional.getCodigo());
                        System.out.println("xxx fechaIns " + notaConInfoAdicional.getFechaInscripcion());
                        System.out.println("xxx descAdi " + notaConInfoAdicional.getDescripcionAdicional());
                        System.out.println("xxx tieneFirma " + notaConInfoAdicional.isTieneFirma());
                        if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZADO_POR))) {
                            System.out.println("Encontro Nota Reemplazado por!!!");
                            String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                            Pattern p = Pattern.compile("[0-9]+");
                            Matcher m = p.matcher(descripcionAdicional);
                            List<String> lista = new ArrayList<String>();
                            while (m.find()) {
                                lista.add(m.group());
                            }
                            if (lista.size() >= 2) {
                                String serialReemplazadoPor = lista.get(0);
                                String fechaInscReemplazadoPor = lista.get(1);
                                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                                }
                                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                                if (serialReemplazadoPor != null) {
                                    List<String> estadosProceso = new ArrayList<String>();
                                    estadosProceso.add(ESTADO_GRABADO);
                                    List<String> tiposEventoRcx = new ArrayList<String>();
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                                    List<Rcd> posiblesRegistrosQueReemplazaron = buscarRegistrosRCDSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                                    return posiblesRegistrosQueReemplazaron;
                                }
                            }
                        }
                        System.out.println("-------------------------------------------------");
                    }
                }
            }
        }

        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner Registros Rcm Que Posiblemente Reemplazon A Rcm" defaultstate="collapsed">
    /**
     * Busca la lista de registros RCM que posiblemente reemplazaron al registro
     * RCM reemplazado invalido
     *
     * @param rcmReemplazadoInvalido el registro reemplazado (el que quedo
     * invalido)
     * @return la lista de registros RCM que posiblemente reemplazaron al
     * registro
     */
    private List<Rcm> obternerRegistrosRcmQuePosiblementeReemplazonARcm(Rcm rcmReemplazadoInvalido) {
        if (rcmReemplazadoInvalido != null) {
            String notas = rcmReemplazadoInvalido.getNotas();
            if (notas != null) {
                System.out.println("+++NOTAS " + notas);
                List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                        = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        System.out.println("xxx cod " + notaConInfoAdicional.getCodigo());
                        System.out.println("xxx fechaIns " + notaConInfoAdicional.getFechaInscripcion());
                        System.out.println("xxx descAdi " + notaConInfoAdicional.getDescripcionAdicional());
                        System.out.println("xxx tieneFirma " + notaConInfoAdicional.isTieneFirma());
                        if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZADO_POR))) {
                            System.out.println("Encontro Nota Reemplazado por!!!");
                            String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                            Pattern p = Pattern.compile("[0-9]+");
                            Matcher m = p.matcher(descripcionAdicional);
                            List<String> lista = new ArrayList<String>();
                            while (m.find()) {
                                lista.add(m.group());
                            }
                            if (lista.size() >= 2) {
                                String serialReemplazadoPor = lista.get(0);
                                String fechaInscReemplazadoPor = lista.get(1);
                                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                                }
                                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                                if (serialReemplazadoPor != null) {
                                    List<String> estadosProceso = new ArrayList<String>();
                                    estadosProceso.add(ESTADO_GRABADO);
                                    List<String> tiposEventoRcx = new ArrayList<String>();
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                                    List<Rcm> posiblesRegistrosQueReemplazaron = buscarRegistrosRCMSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                                    return posiblesRegistrosQueReemplazaron;
                                }
                            }
                        }
                        System.out.println("-------------------------------------------------");
                    }
                }
            }
        }

        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obterner Registros Rcn Que Posiblemente Reemplazon A Rcn" defaultstate="collapsed">
    /**
     * Busca la lista de registros RCN que posiblemente reemplazaron al registro
     * RCN reemplazado invalido
     *
     * @param rcnReemplazadoInvalido el registro reemplazado (el que quedo
     * invalido)
     * @return la lista de registros RCN que posiblemente reemplazaron al
     * registro
     */
    private List<Rcn> obternerRegistrosRcnQuePosiblementeReemplazonARcn(Rcn rcnReemplazadoInvalido) {
        if (rcnReemplazadoInvalido != null) {
            String notas = rcnReemplazadoInvalido.getNotas();
            if (notas != null) {
                System.out.println("+++NOTAS " + notas);
                List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                        = NotasUtilities.obtenerNotasConInfoAdicional(notas);
                if (notasConInfoAdicional != null) {
                    for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                        System.out.println("xxx cod " + notaConInfoAdicional.getCodigo());
                        System.out.println("xxx fechaIns " + notaConInfoAdicional.getFechaInscripcion());
                        System.out.println("xxx descAdi " + notaConInfoAdicional.getDescripcionAdicional());
                        System.out.println("xxx tieneFirma " + notaConInfoAdicional.isTieneFirma());
                        if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZADO_POR))) {
                            System.out.println("Encontro Nota Reemplazado por!!!");
                            String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                            Pattern p = Pattern.compile("[0-9]+");
                            Matcher m = p.matcher(descripcionAdicional);
                            List<String> lista = new ArrayList<String>();
                            while (m.find()) {
                                lista.add(m.group());
                            }
                            if (lista.size() >= 2) {
                                String serialReemplazadoPor = lista.get(0);
                                String fechaInscReemplazadoPor = lista.get(1);
                                System.out.println("serialReemplazadoPor " + serialReemplazadoPor);
                                System.out.println("fechaInscReemplazadoPor " + fechaInscReemplazadoPor);
                                FechaInvalidaDataModel fechaInscrReemplazado = new FechaInvalidaDataModel();
                                if (fechaInscReemplazadoPor != null && fechaInscReemplazadoPor.length() == 8) {
                                    String dia = fechaInscReemplazadoPor.substring(0, 2);
                                    String mes = fechaInscReemplazadoPor.substring(2, 4);
                                    String anio = fechaInscReemplazadoPor.substring(4, 8);
                                    fechaInscReemplazadoPor = dia + "/" + mes + "/" + anio;
                                }
                                fechaInscrReemplazado.setFechaString(fechaInscReemplazadoPor);
                                if (serialReemplazadoPor != null) {
                                    List<String> estadosProceso = new ArrayList<String>();
                                    estadosProceso.add(ESTADO_GRABADO);
                                    List<String> tiposEventoRcx = new ArrayList<String>();
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
                                    tiposEventoRcx.add(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
                                    List<Rcn> posiblesRegistrosQueReemplazaron = buscarRegistrosRCNSerialFechaInsc(serialReemplazadoPor, fechaInscrReemplazado, estadosProceso, tiposEventoRcx);
                                    return posiblesRegistrosQueReemplazaron;
                                }
                            }
                        }
                        System.out.println("-------------------------------------------------");
                    }
                }
            }
        }

        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Serial Y Fecha Inscripcion Reemplazado Por Rcd" defaultstate="collapsed">
    /**
     * Obtiene el serial y la fecha de inscripcion del registro reemplazado
     *
     * @param rcdNuevo el rcd que reemplazo (el nuevo)
     * @return una lista de String que contiene el serial y la fecha de
     * inscripcion
     */
    private List<String> obtenerSerialYFechaInscRegistroReemplazadoRcd(Rcd rcdNuevo) {
        String notas = rcdNuevo.getNotas();
        List<String> lista = new ArrayList<String>();
        if (notas != null) {
            System.out.println("+++NOTAS " + notas);
            List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                    = NotasUtilities.obtenerNotasConInfoAdicional(notas);
            if (notasConInfoAdicional != null) {
                for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                    System.out.println("xxx cod " + notaConInfoAdicional.getCodigo());
                    System.out.println("xxx fechaIns " + notaConInfoAdicional.getFechaInscripcion());
                    System.out.println("xxx descAdi " + notaConInfoAdicional.getDescripcionAdicional());
                    System.out.println("xxx tieneFirma " + notaConInfoAdicional.isTieneFirma());
                    if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZO_A))) {
                        System.out.println("Encontro Nota Reemplazo a!!!");
                        String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                        Pattern p = Pattern.compile("[0-9]+");
                        Matcher m = p.matcher(descripcionAdicional);
                        while (m.find()) {
                            lista.add(m.group());
                        }
                    }
                }
            }
        }
        return lista;
    }
    // </editor-fold>    

    // <editor-fold desc="Obtener Serial Y Fecha Inscripcion Reemplazado Por Rcm" defaultstate="collapsed">
    /**
     * Obtiene el serial y la fecha de inscripcion del registro reemplazado
     *
     * @param rcmNuevo el rcm que reemplazo (el nuevo)
     * @return una lista de String que contiene el serial y la fecha de
     * inscripcion
     */
    private List<String> obtenerSerialYFechaInscRegistroReemplazadoRcm(Rcm rcmNuevo) {
        String notas = rcmNuevo.getNotas();
        List<String> lista = new ArrayList<String>();
        if (notas != null) {
            System.out.println("+++NOTAS " + notas);
            List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                    = NotasUtilities.obtenerNotasConInfoAdicional(notas);
            if (notasConInfoAdicional != null) {
                for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                    if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZO_A))) {
                        System.out.println("Encontro Nota Reemplazo a!!!");
                        String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                        Pattern p = Pattern.compile("[0-9]+");
                        Matcher m = p.matcher(descripcionAdicional);
                        while (m.find()) {
                            lista.add(m.group());
                        }
                    }
                }
            }
        }
        return lista;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Serial Y Fecha Inscripcion Reemplazado Por Rcn" defaultstate="collapsed">
    /**
     * Obtiene el serial y la fecha de inscripcion del registro reemplazado
     *
     * @param rcnNuevo el rcn que reemplazo (el nuevo)
     * @return una lista de String que contiene el serial y la fecha de
     * inscripcion
     */
    private List<String> obtenerSerialYFechaInscRegistroReemplazadoRcn(Rcn rcnNuevo) {
        String notas = rcnNuevo.getNotas();
        List<String> lista = new ArrayList<String>();
        if (notas != null) {
            System.out.println("+++NOTAS " + notas);
            List<NotasUtilities.NotaConInfoAdicional> notasConInfoAdicional
                    = NotasUtilities.obtenerNotasConInfoAdicional(notas);
            if (notasConInfoAdicional != null) {
                for (NotasUtilities.NotaConInfoAdicional notaConInfoAdicional : notasConInfoAdicional) {
                    if (notaConInfoAdicional.getCodigo().equals(Integer.parseInt(NOTA_REEMPLAZO_A))) {
                        System.out.println("Encontro Nota Reemplazo a!!!");
                        String descripcionAdicional = notaConInfoAdicional.getDescripcionAdicional();
                        Pattern p = Pattern.compile("[0-9]+");
                        Matcher m = p.matcher(descripcionAdicional);
                        while (m.find()) {
                            lista.add(m.group());
                        }
                    }
                }
            }
        }
        return lista;
    }
    // </editor-fold>    

    // <editor-fold desc="Buscar Registros RCD por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCD segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCD con los datos encontrados
     */
    public List<Rcd> buscarRegistrosRCDSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        Map<Integer, Rcd> registrosRCD = new HashMap<Integer, Rcd>();
        List<Rcd> registrosRCDEncontrados = new ArrayList<Rcd>();
        List<Rcd> registrosRCDEncontradosINV = new ArrayList<Rcd>();

        //Buscar por serial y fecha de inscripcion
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
            String namedQuery = "Rcd.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};

            if (fechaInscripcion.getFechaDate() == null) {
                Date fecha = DateOperations.getFecha(fechaInscripcion.getFechaString(), "dd/MM/yyyy");
                Object[] valores = {serial, fecha, listaEstadosProceso, listaTipoEventoRcx};
                registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
            } else {
                Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
                registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
            }
            String namedQuery2 = "Rcd.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros2 = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
            registrosRCDEncontradosINV = daoRcd.findQuery(namedQuery2, parametros2, valores);
        }

        //Buscar por serial y fecha de inscripcion invalida
        for (Rcd rcd : registrosRCDEncontrados) {
            registrosRCD.put(rcd.getIdRCD(), rcd);
        }
        for (Rcd rcd : registrosRCDEncontradosINV) {
            registrosRCD.put(rcd.getIdRCD(), rcd);
        }
        return new ArrayList(registrosRCD.values());
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCM por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCM segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCM con los datos encontrados
     */
    public List<Rcm> buscarRegistrosRCMSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        Map<Integer, Rcm> registrosRCM = new HashMap<Integer, Rcm>();
        List<Rcm> registrosRCMEncontrados = new ArrayList<Rcm>();
        List<Rcm> registrosRCMEncontradosINV = new ArrayList<Rcm>();

        //Buscar por serial y fecha de inscripcion
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
            String namedQuery = "Rcm.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};

            if (fechaInscripcion.getFechaDate() == null) {
                Date fecha = DateOperations.getFecha(fechaInscripcion.getFechaString(), "yyyy-MM-dd");
                if (fecha != null) {
                    Object[] valores = {serial, fecha, listaEstadosProceso, listaTipoEventoRcx};
                    registrosRCMEncontrados = daoRcm.findQuery(namedQuery, parametros, valores);
                }
            } else {
                Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
                registrosRCMEncontrados = daoRcm.findQuery(namedQuery, parametros, valores);
            }
            //Buscar por serial y fecha de inscripcion invalida
            String namedQuery2 = "Rcm.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros2 = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
            registrosRCMEncontradosINV = daoRcm.findQuery(namedQuery2, parametros2, valores);

        }
        for (Rcm rcm : registrosRCMEncontrados) {
            registrosRCM.put(rcm.getIdRCM(), rcm);
        }
        for (Rcm rcm : registrosRCMEncontradosINV) {
            registrosRCM.put(rcm.getIdRCM(), rcm);
        }

        return new ArrayList(registrosRCM.values());
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCN por Serial y Fecha Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCN segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCN con los datos encontrados
     */
    public List<Rcn> buscarRegistrosRCNSerialFechaInsc(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        List<Rcn> registrosRCNEncontrados = new ArrayList<Rcn>();
        List<Rcn> registrosRCNEncontradosINV = new ArrayList<Rcn>();

        //Buscar por serial y fecha de inscripcion
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            String namedQuery = "Rcn.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
            System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            System.out.println("BUSCAR EN RCN POR SERIAL Y FECHA INSCRIPCION");
            System.out.println("serial " + serial);
            System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
            registrosRCNEncontrados = daoRcn.findQuery(namedQuery, parametros, valores);
        }

        //Si no encontro nada...
        if (registrosRCNEncontrados.isEmpty()) {
            //Buscar por serial y fecha de inscripcion invalida
            if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
                String namedQuery = "Rcn.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
                String[] parametros = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
                Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN RCN POR SERIAL Y FECHA INSCRIPCION INV");
                System.out.println("serial " + serial);
                System.out.println("fechaInscripcion " + fechaInscripcion.getFechaString());
                registrosRCNEncontradosINV = daoRcn.findQuery(namedQuery, parametros, valores);
            }
        }

        List<Rcn> totalRegistrosRCNEncontrados = new ArrayList<Rcn>();
        totalRegistrosRCNEncontrados.addAll(registrosRCNEncontrados);
        totalRegistrosRCNEncontrados.addAll(registrosRCNEncontradosINV);

        return totalRegistrosRCNEncontrados;
    }
    // </editor-fold>  

    // <editor-fold desc="Buscar Registros SircRCD por Serial, Fecha de Inscripcion y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCD segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * 2017-09-29<br>
     * José Polo.
     * </p>
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCD con los datos encontrados
     */
    private List<SircRCD> buscarRegistrosSircRCDSerialFechaInsc(String serial, Date fechaInscripcion) {
        List<SircRCD> registrosSircRCDEncontrados = new ArrayList<SircRCD>();
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            if (serial != null && fechaInscripcion != null) {
                String namedQuery = "SircRCD.findBySerialAndFechaInscripcion";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN VRCD POR SERIAL Y FECHA INSCRIPCION");
                System.out.println("serial " + getSerialSIRC(serial));
                System.out.println("fechaInscripcion " + fechaInscripcion);
                registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
            }
        } else {
            try {
                registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSerialSircRCD(getSerialSIRC(serial), fechaInscripcion);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCM por Serial, Fecha de Inscripcion y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCM segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * 2017-09-18<br>
     * José Polo.
     * </p>
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCM con los datos encontrados
     */
    private List<SircRCM> buscarRegistrosSircRCMSerialFechaInscEstadoValido(String serial, Date fechaInscripcion) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            List<SircRCM> registrosSircRCMEncontrados = new ArrayList<SircRCM>();
            if (serial != null && fechaInscripcion != null) {
                String namedQuery = "SircRCM.findBySerialAndFechaInscripcion";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN VRCM POR SERIAL Y FECHA INSCRIPCION");
                System.out.println("serial " + getSerialSIRC(serial));
                System.out.println("fechaInscripcion " + fechaInscripcion);
                registrosSircRCMEncontrados = daoSircRCM.findQuery(namedQuery, parametros, valores);
            }
            return registrosSircRCMEncontrados;
        } else {
            List<SircRCM> sircRCMList = null;
            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCMList;
        }

    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCNNip por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCNNip segun el serial y la fecha de
     * inscripcion
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * 2017-11-08<br>
     * José Polo.
     * </p>
     * 
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCNNip con los datos encontrados
     */
    private List<SircRCNNip> buscarRegistrosSircRCNNipSerialFechaInsc(String serial, Date fechaInscripcion) {
        List<SircRCNNip> registrosSircRCNNipEncontrados = new ArrayList<SircRCNNip>();
        if (serial != null && fechaInscripcion != null) {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                String namedQuery = "SircRCNNip.findBySerialAndFechaInscripcion";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion};
                registrosSircRCNNipEncontrados = daoSircRCNNip.findQuery(namedQuery, parametros, valores);
            } else {
                try {
                    registrosSircRCNNipEncontrados = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion);
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
        }
        return registrosSircRCNNipEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCNNuip por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCNNuip segun el serial y la fecha de
     * inscripcion
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * 2017-09-21<br>
     * José Polo.
     * </p>
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCNNuip con los datos encontrados
     */
    private List<SircRCNNuip> buscarRegistrosSircRCNNuipSerialFechaInsc(String serial, Date fechaInscripcion) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            List<SircRCNNuip> registrosSircRCNNuipEncontrados = new ArrayList<SircRCNNuip>();
            if (serial != null && fechaInscripcion != null) {
                String namedQuery = "SircRCNNuip.findBySerialAndFechaInscripcion";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN VRCN POR SERIAL Y FECHA INSCRIPCION");
                System.out.println("serial " + getSerialSIRC(serial));
                System.out.println("fechaInscripcion " + fechaInscripcion);
                registrosSircRCNNuipEncontrados = daoSircRCNNuip.findQuery(namedQuery, parametros, valores);
            }
            return registrosSircRCNNuipEncontrados;

        } else {
            List<SircRCNNuip> sircRCNNuipList = null;

            try {
                sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

            return sircRCNNuipList;
        }
    }
    // </editor-fold>      

    // <editor-fold desc="Obtener ActualizacionesSirc por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Recibe un RCN para obtener su fecha de inscripción y el serial
     * reemplazado y buscar registros en la tabla ActualizacionesSirc segun este
     * serial y la fecha de inscripcion
     *
     * 22/01/2016
     *
     * @author Lorena Bohorquez
     * @param rcnNuevo
     * @return ActualizacionesSirc con los datos encontrados
     */
    public ActualizacionesSirc obtenerActualizacionesSIRC(Rcn rcnNuevo) {
        if (rcnNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcn(rcnNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {
                    ActualizacionesSirc aSirc = obtenerActualizacionesSircPorSerialYFechaInsc(serialReemplazado, fechaInscrReemplazado);
                    return aSirc;
                }
            }
        }
        return null;
    }

    /**
     * Recibe un RCM para obtener su fecha de inscripción y el serial
     * reemplazado y buscar registros en la tabla ActualizacionesSirc segun este
     * serial y la fecha de inscripcion
     *
     * 22/01/2016
     *
     * @author Lorena Bohorquez
     * @param rcmNuevo
     * @return ActualizacionesSirc con los datos encontrados
     */
    public ActualizacionesSirc obtenerActualizacionesSIRC(Rcm rcmNuevo) {
        if (rcmNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcm(rcmNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {
                    ActualizacionesSirc aSirc = obtenerActualizacionesSircPorSerialYFechaInsc(serialReemplazado, fechaInscrReemplazado);
                    return aSirc;
                }
            }
        }
        return null;
    }

    /**
     * Recibe un RCD para obtener su fecha de inscripción y el serial
     * reemplazado y buscar registros en la tabla ActualizacionesSirc segun este
     * serial y la fecha de inscripcion
     *
     * 22/01/2016
     *
     * @author Lorena Bohorquez
     * @param rcdNuevo
     * @return ActualizacionesSirc con los datos encontrados
     */
    public ActualizacionesSirc obtenerActualizacionesSIRC(Rcd rcdNuevo) {
        if (rcdNuevo != null) {
            List<String> serialYFechaInsRegReemplazado = obtenerSerialYFechaInscRegistroReemplazadoRcd(rcdNuevo);
            if (serialYFechaInsRegReemplazado != null && serialYFechaInsRegReemplazado.size() == 2) {
                String serialReemplazado = serialYFechaInsRegReemplazado.get(0);
                String fechaInscReemplazado = serialYFechaInsRegReemplazado.get(1);
                System.out.println("serialReemplazado " + serialReemplazado);
                System.out.println("fechaInscReemplazado " + fechaInscReemplazado);
                Date fechaInscrReemplazado = obtenerFechaSegunString(fechaInscReemplazado, "ddMMyyyy");
                if (serialReemplazado != null && fechaInscrReemplazado != null) {
                    ActualizacionesSirc aSirc = obtenerActualizacionesSircPorSerialYFechaInsc(serialReemplazado, fechaInscrReemplazado);
                    return aSirc;
                }
            }
        }
        return null;
    }

    /**
     * Busca y devuelve un registro ActualizacionesSirc
     *
     * @param serial el serial a comparar
     * @param fechaInsc la fecha inscripcion a comparar
     * @return el registro ActualizacionesSirc encontrado
     */
    private ActualizacionesSirc obtenerActualizacionesSircPorSerialYFechaInsc(String serial, Date fechaInsc) {
        if (serial != null && !serial.isEmpty() && fechaInsc != null) {
            String namedQuery = "ActualizacionesSirc.findBySerialFchInscripcion";
            String[] parametros = {"serial", "fechaInscripcion"};
            Object[] valores = {serial, fechaInsc};
            List<ActualizacionesSirc> actualizacionesSircEncontrados = daoActualizacionesSirc.findQuery(namedQuery, parametros, valores);
            if (actualizacionesSircEncontrados != null && !actualizacionesSircEncontrados.isEmpty()) {
                ActualizacionesSirc actualizacionesSircEncontrado = actualizacionesSircEncontrados.get(0);
                return actualizacionesSircEncontrado;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Fecha Segun String" defaultstate="collapsed"> 
    /**
     * Obtiene la fecha segun una fecha tipo String
     *
     * @param fechaString la fecha a convertir a Date
     * @param formato el formato de la fecha String
     * @return la fecha convertida
     */
    private Date obtenerFechaSegunString(String fechaString, String formato) {
        Date fechaObtenida;
        SimpleDateFormat formatter = new SimpleDateFormat(formato);
        try {
            fechaObtenida = formatter.parse(fechaString);
        } catch (ParseException e) {
            return null;
        }
        return fechaObtenida;
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Ceros a la Izquierda" defaultstate="collapsed">
    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));
        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }
        return str + serial;
    }
    // </editor-fold>
    // </editor-fold>
}
