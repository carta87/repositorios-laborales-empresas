/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.DateFormat;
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
import javax.faces.bean.ViewScoped;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * Bean encargado de realizar todas las consultas a base de datos relacionadas
 * con la postGrabacion de un registro RCD
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el metodo
 * {@link #obtenerSircRCNNuipPorNuipYEstadoValido(java.lang.String)} para
 * eliminar codigo duplicado en
 * {@link #obtenerSircRCNNuipPorNuipNumericoYEstadoValido} y
 * {@link #obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido}</li>
 * </ul>
 * <p>José Polo - 2017-09-26.</p>
 *
 * @author SIE-DEV
 */
@ManagedBean(name = "postGrabacionRCDConsultasBean")
@ViewScoped
public class PostGrabacionRCDConsultasBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    private static final Logger LOG = Logger.getLogger(PostGrabacionRCDConsultasBean.class.getName());
    /**
     * DAO que realiza consultas sobre la tabla tipoDocRCx
     */
    private JpaGenericController<TipoDocRCx> daoTipoDocRCx;

    /**
     * DAO que realiza consultas sobre la tabla RCD
     */
    private JpaGenericController<Rcd> daoRcd;

    /**
     * DAO que realiza consultas sobre la tabla RCN
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * DAO que realiza consultas sobre la tabla tipoAntecedenteRCx
     */
    private JpaGenericController<TipoAntecedenteRCx> daoTipoAntecedenteRCx;

    /**
     * DAO que realiza consultas sobre la tabla tipoAntecedenteNotaRCx
     */
    private JpaGenericController<TipoAntecedenteNotaRCx> daoTipoAntecedenteNotaRCx;

    /**
     * DAO que realiza consultas sobre la tabla tipoAntecedenteRCx
     */
    private JpaGenericController<TipoDeclaranteJuridicoRCx> daoTipoDeclaranteJuridicoRCx;

    /**
     * DAO que realiza consultas sobre la tabla ANI
     */
    private JpaGenericController<Ani> daoAni;

    /**
     * DAO que realiza consultas sobre la tabla Sexo
     */
    private JpaGenericController<Sexo> daoSexo;

    /**
     * DAO que realiza consultas sobre la tabla notas
     */
    private JpaGenericController<Notas> daoNota;

    /**
     * DAO que realiza consultas sobre la tabla observaciones
     */
    private JpaGenericController<Observaciones> daoObservaciones;

    /**
     * DAO que realiza consultas sobre la tabla observacionesRCD
     */
    private JpaGenericController<ObservacionesRCD> daoObservacionesRCD;

    /**
     * DAO que realiza consultas sobre la tabla CamposRCX
     */
    private JpaGenericController<CamposRCX> daoCamposRCX;

    /**
     * DAO que realiza consultas sobre la tabla tipoEventoRCx
     */
    private JpaGenericController<TipoEventoRCx> daoTipoEventoRCx;

    /**
     * DAO que realiza consultas sobre la tabla estados
     */
    private JpaGenericController<Estados> daoEstados;

    /**
     * DAO que realiza consultas sobre la tabla depto
     */
    private JpaGenericController<Pais> daoPais;

    /**
     * DAO que realiza consultas sobre la tabla depto
     */
    private JpaGenericController<Depto> daoDepto;

    /**
     * DAO que realiza consultas sobre la tabla mpio
     */
    private JpaGenericController<Mpio> daoMpio;

    /**
     * DAO que realiza consultas sobre la tabla claseDoc
     */
    private JpaGenericController<ClaseDoc> daoClaseDoc;

    /**
     * DAO que realiza consultas sobre la tabla tipoDocAntecedente
     */
    private JpaGenericController<TipoDocAntecedente> daoTipoDocAntecedente;

    /**
     * DAO que realiza consultas sobre la tabla actualizacionesSirc
     */
    private JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc;

    /**
     * DAO que realiza consultas sobre la tabla o
     */
    private JpaGenericController<Oficina> daoOficina;

    /**
     * DAO que realiza consultas sobre la tabla o
     */
    private JpaGenericController<TipoDeclaranteJuridico> daoTipoDeclaranteJuridico;

    /**
     * DAO que realiza consultas sobre la tabla VRCD
     */
    private SircGenericController<SircRCD> daoSircRCD;

    /**
     * DAO que realiza consultas sobre la tabla VTI
     */
    private SircGenericController<SircTI> daoSircTI;

    /**
     * DAO que realiza consultas sobre la tabla VNIPRCN
     */
    private SircGenericController<SircRCNNip> daoSircRCNNip;

    /**
     * DAO que realiza consultas sobre la tabla VRCN
     */
    private SircGenericController<SircRCNNuip> daoSircRCNNuip;
    // </editor-fold>

    // <editor-fold desc="Inicializar Variables" defaultstate="collapsed">
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        //Incializar los DAOs
        inicializarDAOs();
    }

    /**
     * Inicializa todos los DAOs utilizados
     */
    public void inicializarDAOs() {
        daoTipoDocRCx = new JpaGenericController<TipoDocRCx>(TipoDocRCx.class);
        daoRcd = new JpaGenericController<Rcd>(Rcd.class);
        daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        daoTipoAntecedenteRCx = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);
        daoTipoAntecedenteNotaRCx = new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);
        daoTipoDeclaranteJuridicoRCx = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
        daoAni = new JpaGenericController<Ani>(Ani.class);
        daoSexo = new JpaGenericController<Sexo>(Sexo.class);
        daoNota = new JpaGenericController<Notas>(Notas.class);
        daoObservaciones = new JpaGenericController<Observaciones>(Observaciones.class);
        daoObservacionesRCD = new JpaGenericController<ObservacionesRCD>(ObservacionesRCD.class);
        daoCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        daoTipoEventoRCx = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
        daoEstados = new JpaGenericController<Estados>(Estados.class);
        daoPais = new JpaGenericController<Pais>(Pais.class);
        daoDepto = new JpaGenericController<Depto>(Depto.class);
        daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        daoTipoDocAntecedente = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
        daoActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        daoOficina = new JpaGenericController<Oficina>(Oficina.class);
        daoTipoDeclaranteJuridico = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);

        //Inicializar DAO´s de las "vistas SIRC"
        /*daoSircRCD = new SircGenericController<SircRCD>(SircRCD.class, null, null);
        daoSircTI = new SircGenericController<SircTI>(SircTI.class, null, null);
        daoSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, null, null);
        daoSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, null, null);*/
    }
    // </editor-fold>

    // <editor-fold desc="Tabla RCD" defaultstate="collapsed">
    // <editor-fold desc="Obtener RCD por Id" defaultstate="collapsed">
    /**
     * Busca un registro RCD por id
     *
     * @param id el id a buscar
     * @return el registro encontrado
     */
    public Rcd obtenerRcdPorId(Integer id) {
        return daoRcd.find(id);
    }
    // </editor-fold>

    // <editor-fold desc="Guardar RCD" defaultstate="collapsed">
    /**
     * Guarda un registro en la tabla "rcd"
     *
     * @param rcd El objeto tipo Rcd a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void guardarRCD(Rcd rcd) throws Exception {
        if (rcd != null) {
            //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
            if (rcd.getNotas() != null) {
                rcd.setNotas(NotasUtilities.quitarUltimoCaracter(rcd.getNotas(), NotasUtilities.BARRA_VERTICAL));
            }
            if (rcd.getNotasIRG() != null) {
                rcd.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcd.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
            }
            daoRcd.create(rcd);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Editar RCD" defaultstate="collapsed">
    /**
     * Edita un registro en la tabla "rcd"
     *
     * @param rcd El objeto tipo Rcd a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void editarRCD(Rcd rcd) throws Exception {
        if (rcd != null) {
            //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
            if (rcd.getNotas() != null) {
                rcd.setNotas(NotasUtilities.quitarUltimoCaracter(rcd.getNotas(), NotasUtilities.BARRA_VERTICAL));
            }
            if (rcd.getNotasIRG() != null) {
                rcd.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcd.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
            }
            daoRcd.edit(rcd);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCD por Serial, Fecha Inscripcion y Estados Proceso" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCD segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @return La lista RCD con los datos encontrados
     */
    public List<Rcd> buscarRegistrosRCDSerialFechaInscEstadosProceso(String serial, FechaInvalidaDataModel fechaInscripcion, List<String> listaEstadosProceso) {
        List<Rcd> registrosRCDEncontrados = new ArrayList<Rcd>();
        List<Rcd> registrosRCDEncontradosINV = new ArrayList<Rcd>();

        //Buscar por serial y fecha de inscripcion
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            String namedQuery = "Rcd.findBySerialFecha";
            String[] parametros = {"serial", "fechaInscripcion"};
            Object[] valores = {serial, fechaInscripcion.getFechaDate()};
            System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            System.out.println("BUSCAR EN RCD POR SERIAL Y FECHA INSCRIPCION");
            System.out.println("serial " + serial);
            System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
            registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
        }

        //Si no encontro nada...
        if (registrosRCDEncontrados.isEmpty()) {
            //Buscar por serial y fecha de inscripcion invalida
            if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
                String namedQuery = "Rcd.findBySerial_FechaInscripcionINV_ListaEstadoProcesos";
                String[] parametros = {"serial", "fechaInscripcionINV", "listaEstadosProceso"};
                Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN RCD POR SERIAL Y FECHA INSCRIPCION INV");
                System.out.println("serial " + serial);
                System.out.println("fechaInscripcion " + fechaInscripcion.getFechaString());
                registrosRCDEncontradosINV = daoRcd.findQuery(namedQuery, parametros, valores);
            }
        }

        List<Rcd> totalRegistrosRCDEncontrados = new ArrayList<Rcd>();
        totalRegistrosRCDEncontrados.addAll(registrosRCDEncontrados);
        totalRegistrosRCDEncontrados.addAll(registrosRCDEncontradosINV);

        return totalRegistrosRCDEncontrados;
    }
    // </editor-fold>    

    public List<Rcd> buscarRCDPorSerialFechaClaseDocNumDoc(
            String serial, FechaInvalidaDataModel fechaInscripcion,
            String claseDoc, String numeroDoc) {
        List<Rcd> registrosRCDEncontrados = new ArrayList<Rcd>();
        List<Rcd> registrosRCDEncontradosINV = new ArrayList<Rcd>();
        List<Rcd> totalRegistrosRCDEncontrados = new ArrayList<Rcd>();

        //Buscar por serial, fecha de inscripcion, clase y numero de documento del fallecido
        if (serial != null && fechaInscripcion != null
                && fechaInscripcion.getFechaDate() != null
                && claseDoc != null && numeroDoc != null) {
            String namedQuery = "Rcd.findBySerialFechaInsClaseYNumDocFallecido";
            String[] parametros = {"serial", "fechaInscripcion", "claseDocIdentidadFallecido", "numDocIdentidadFallecido"};
            Object[] valores = {serial, fechaInscripcion.getFechaDate(), claseDoc, numeroDoc};
            System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            System.out.println("BUSCAR EN RCD POR SERIAL, FECHA INSCRIPCION, CLASE Y NUM DOCUMENTO FALLECIDO");
            System.out.println("serial " + serial);
            System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
            System.out.println("claseDoc " + claseDoc);
            System.out.println("numeroDoc " + numeroDoc);
            registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
        }

        //Si no encontro nada...
        if (registrosRCDEncontrados.isEmpty()) {
            //Buscar por serial, fecha de inscripcion INVALIDA, clase y numero de documento del fallecido
            if (serial != null && fechaInscripcion != null
                    && fechaInscripcion.getFechaString() != null
                    && claseDoc != null && numeroDoc != null) {
                String namedQuery = "Rcd.findBySerialFechaInsINVClaseYNumDocFallecido";
                String[] parametros = {"serial", "fechaInscripcionINV", "claseDocIdentidadFallecido", "numDocIdentidadFallecido"};
                Object[] valores = {serial, fechaInscripcion.getFechaString(), claseDoc, numeroDoc};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN RCD POR SERIAL, FECHA INSCRIPCION INV, CLASE Y NUM DOCUMENTO FALLECIDO");
                System.out.println("serial " + serial);
                System.out.println("fechaInscripcionINV " + fechaInscripcion.getFechaString());
                System.out.println("claseDoc " + claseDoc);
                System.out.println("numeroDoc " + numeroDoc);
                registrosRCDEncontradosINV = daoRcd.findQuery(namedQuery, parametros, valores);
            }
        }

        totalRegistrosRCDEncontrados.addAll(registrosRCDEncontrados);
        totalRegistrosRCDEncontrados.addAll(registrosRCDEncontradosINV);
        return totalRegistrosRCDEncontrados;
    }

    // <editor-fold desc="Buscar Registros RCD por NAFS, Oficina y Estados Proceso" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCD segun NAFS y el estado del proceso
     *
     * @param apellido1 El primer apellido del inscrito
     * @param apellido2 El segundo apellido del inscrito
     * @param nombre1 El primer nombre del inscrito
     * @param nombre2 El segundo nombre del inscrito
     * @param sexo El sexo del inscrito
     * @param fechaDefuncion La fecha de defuncion del inscrito
     * @param codOficina El codigo de la oficina re registro
     * @param listaEstadosProceso La lista de los estados de proceso a comparar
     * @return La lista RCD con los datos encontrados
     */
    public List<Rcd> buscarRegistrosRCD_NAFS_EstadosProceso(String apellido1, String apellido2, String nombre1, String nombre2,
            Sexo sexo, FechaInvalidaDataModel fechaDefuncion, String codOficina, List<String> listaEstadosProceso) {

        StringBuilder query = new StringBuilder();
        query.append("SELECT * FROM RCD  WHERE apellido1Fallecido ='");
        query.append(apellido1).append("'");

        if (apellido2 != null && apellido2.length() > 0) {
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("apellido2Fallecido", apellido2));
        }

        query.append(" AND  ");
        query.append(generarPedazoDeQueryParaVacios("nombre1Fallecido", nombre1));

        if (nombre2 != null && nombre2.length() > 0) {
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("nombre2Fallecido", nombre2));
        }

        if (sexo != null) {
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("sexo", sexo.getCodSexo().toString()));
        }

        if (fechaDefuncion != null && fechaDefuncion.getFechaDate() != null) {
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaDefuncion", obtenerFechaFormateada(fechaDefuncion.getFechaDate())));
        }

        query.append(" AND ");
        query.append(generarPedazoDeQueryParaVacios("codOficinaRCD", codOficina));

        if (!listaEstadosProceso.isEmpty()) {
            query.append(" AND estadoProceso IN (");
            for (String s : listaEstadosProceso) {
                query.append("'").append(s).append("'").append(",");
            }
            query.deleteCharAt(query.length() - 1);
            query.append(")");
        }

        String queryArmadoNAFS_RCD = query.toString();
        System.out.println("QUERY ARMADO NAFS RCD: " + queryArmadoNAFS_RCD);

        List<Rcd> registrosRCDEncontrados = new ArrayList<Rcd>();
        try {
            Map<String, Object> params = new HashMap<String, Object>();
            registrosRCDEncontrados = daoRcd.executeNativeQuery(queryArmadoNAFS_RCD, true, params);
        } catch (Exception ex) {
            Logger.getLogger(PostGrabacionRCDConsultasBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return registrosRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCD por Clase, Numero de Documento y Estados Proceso" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCD segun la clase de documento, el numero
     * de documento y el estado del proceso
     *
     * @param claseDoc Clase de documento a buscar
     * @param numeroDoc Numero de documento a buscar
     * @return La lista RCD con los datos encontrados
     */
    public List<Rcd> buscarRegistrosRCDClaseYNumeroDoc(String claseDoc, String numeroDoc) {
        String namedQuery = "Rcd.findByClaseDoc_NumeroDoc";
        String[] parametros = {"claseDocIdentidadFallecido", "numDocIdentidadFallecido"};
        Object[] valores = {claseDoc, numeroDoc};
        List<Rcd> registrosRCDEncontrados = daoRcd.findQuery(namedQuery, parametros, valores);
        return registrosRCDEncontrados;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla SircRCD" defaultstate="collapsed">
    // <editor-fold desc="Buscar Registros SircRCD por Serial, Fecha de Inscripcion y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCD segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @return La lista SircRCD con los datos encontrados
     */
    public List<SircRCD> buscarRegistrosSircRCDSerialFechaInscEstadoValido(String serial, FechaInvalidaDataModel fechaInscripcion) {
        List<SircRCD> registrosSircRCDEncontrados = new ArrayList<SircRCD>();
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                String namedQuery = "SircRCD.findBySerial_FechaInscripcion_EstadoValido";
                String[] parametros = {"serial", "fechaInscripcion"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion.getFechaDate()};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN VRCD POR SERIAL Y FECHA INSCRIPCION");
                System.out.println("serial " + getSerialSIRC(serial));
                System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
                registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
            } else {
                try {
                    registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaInscripcion.getFechaDate(),
                            ClienteWSUtilities.getListaEstadosValidosWS());
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }

        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar SircRCD por Serial, Fecha, Clase y Numero de Documento del Inscrito" defaultstate="collapsed">
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDoc
     * @param numeroDoc
     * @return
     */
    public List<SircRCD> buscarVRCDPorSerialFechaClaseDocNumDoc(
            String serial, FechaInvalidaDataModel fechaInscripcion,
            String claseDoc, String numeroDoc) {
        List<SircRCD> registrosSircRCDEncontrados = new ArrayList<SircRCD>();
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                String namedQuery = "SircRCD.findBySerial_FechaInscripcion_ClaseDoc_NumeroDoc";
                String[] parametros = {"serial", "fechaInscripcion", "claseDocIdentidadFallecido", "numDocIdentidadFallecido"};
                Object[] valores = {getSerialSIRC(serial), fechaInscripcion.getFechaDate(), claseDoc, numeroDoc};
                System.out.println("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                System.out.println("BUSCAR EN VRCD POR SERIAL, FECHA INSCRIPCION, CLASE Y NUM DOCUMENTO FALLECIDO");
                System.out.println("serial " + serial);
                System.out.println("fechaInscripcion " + fechaInscripcion.getFechaDate());
                System.out.println("claseDoc " + claseDoc);
                System.out.println("numeroDoc " + numeroDoc);
                registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
            } else {
                try {
                    registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSircRCDSerialFechaInsClaseDocYNumDocFallecido(serial, fechaInscripcion.getFechaDate(),
                            claseDoc, numeroDoc);
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCD por NAFS, Oficina y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCD segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param sexo
     * @param fechaDefuncion
     * @param codOficina
     * @return La lista SircRCD con los datos encontrados
     */
    public List<SircRCD> buscarRegistrosSircRCD_NAFSEstadoValido(String apellido1, String apellido2, String nombre1, String nombre2,
            Sexo sexo, FechaInvalidaDataModel fechaDefuncion, String codOficina) {
//        String namedQuery = "SircRCD.findByNAFS_EstadoValido";
//        String[] parametros = {"apellido1Fallecido", "apellido2Fallecido", "nombre1Fallecido", "nombre2Fallecido", "codSexo", "fechaDefuncion", "codOficina"};
//        Object[] valores = {apellido1, apellido2, nombre1, nombre2, sexo, fechaDefuncion, codOficina};
//        List<SircRCD> registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
        List<SircRCD> registrosSircRCDEncontrados = new ArrayList<SircRCD>();
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            StringBuilder query = new StringBuilder();
            query.append("SELECT * FROM VRCD  WHERE apellido1Fallecido ='");
            query.append(apellido1.toUpperCase()).append("'");

            if (apellido2 != null && apellido2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("apellido2Fallecido", apellido2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("nombre1Fallecido", nombre1.toUpperCase()));

            if (nombre2 != null && nombre2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("nombre2Fallecido", nombre2.toUpperCase()));
            }

            if (sexo != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("sexo", sexo.getCodSexo().toString()));
            }

            if (fechaDefuncion != null && fechaDefuncion.getFechaDate() != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("fechaDefuncion", obtenerFechaFormateada(fechaDefuncion.getFechaDate())));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("codOficina", codOficina));

            query.append(" AND estado LIKE '%VALIDO%' ");
            query.append(" AND estado NOT LIKE '%INVALIDO%'");

            String queryArmadoNAFS_Sirc_RCD = query.toString();
            System.out.println("QUERY ARMADO NAFS SIRC_RCD: " + queryArmadoNAFS_Sirc_RCD);

            try {
                Map<String, Object> params = new HashMap<String, Object>();
                registrosSircRCDEncontrados = daoSircRCD.executeNativeQuery(queryArmadoNAFS_Sirc_RCD, true, params);
            } catch (Exception ex) {
                Logger.getLogger(PostGrabacionRCDConsultasBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            try {
                registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2,
                        sexo.getCodSexo().toString(), fechaDefuncion.getFechaDate(), ClienteWSUtilities.getListaEstadosValidosWS(),
                        codOficina);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros SircRCD por Clase, Numero de Documento y Estado Valido" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla SircRCD segun el serial, la fecha de
     * inscripcion y el estado del proceso
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param claseDoc La clase de documento a buscar
     * @param numeroDoc El numero de documento a buscar
     * @return La lista SircRCD con los datos encontrados
     */
    public List<SircRCD> buscarRegistrosSircRCDClaseYNumeroDoc(String claseDoc, String numeroDoc) {
        List<SircRCD> registrosSircRCDEncontrados = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery = "SircRCD.findByClaseDoc_NumDoc";
            String[] parametros = {"claseDocIdentidadFallecido", "numDocIdentidadFallecido"};
            Object[] valores = {claseDoc, numeroDoc};
            registrosSircRCDEncontrados = daoSircRCD.findQuery(namedQuery, parametros, valores);
        } else {
            try {
                registrosSircRCDEncontrados = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(claseDoc, numeroDoc);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return registrosSircRCDEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener SircRCD por Serial" defaultstate="collapsed">
    /**
     * Busca y devuelve un registro SircRCD por serial
     *
     * @param serial el serial a comparar
     * @return el registro SircRCD encontrado
     */
    public SircRCD obtenerSircRCDPorSerial(String serial) {
        SircRCD sircRCD = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            if (serial != null && !serial.isEmpty()) {
                sircRCD = daoSircRCD.find(getSerialSIRC(serial));
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(serial);
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"PostGrabacionRCDConsultasBean.obtenerSircRCDPorSerial", serial};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCD = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCD;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla ObservacionRCD" defaultstate="collapsed">
    // <editor-fold desc="Guardar Observacion RCD" defaultstate="collapsed">
    /**
     * Guarda un registro en la tabla "observacionesRCD"
     *
     * @param observacionRCD El objeto tipo ObservacionesRCD a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void guardarObservacionRCD(ObservacionesRCD observacionRCD) throws Exception {
        if (observacionRCD != null) {
            daoObservacionesRCD.create(observacionRCD);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observacion RCD" defaultstate="collapsed">
    /**
     * Elimina un registro en la tabla "observacionesRCD"
     *
     * @param observacionRCD El objeto tipo ObservacionesRCD a eliminar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void eliminarObservacionRCD(ObservacionesRCD observacionRCD) throws Exception {
        if (observacionRCD != null && observacionRCD.getId() != null) {
            daoObservacionesRCD.destroy(observacionRCD.getId());
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla SircTI" defaultstate="collapsed">
    // <editor-fold desc="Obtener SircTI por Numero de Documento" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VTI por numero de documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @param numeroDocumento El numero de documento a comparar
     * @return El registro SircTI encontrado
     */
    public SircTI obtenerSircTiPorNumeroDocumento(String numeroDocumento) {
        List<SircTI> sircTiEncontrados = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery = "SircTI.findByNumDocIdentidad";
            String[] parametros = {"numDocIdentidad"};
            Object[] valores = {numeroDocumento};
            sircTiEncontrados = daoSircTI.findQuery(namedQuery, parametros, valores);
        } else {
            try {
                sircTiEncontrados = ConsultarWebServiceTI.buscarNumDocTI(numeroDocumento);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        if (sircTiEncontrados != null && !sircTiEncontrados.isEmpty()) {
            SircTI sircTIEncontrado = sircTiEncontrados.get(0);
            return sircTIEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla SircRCNNip" defaultstate="collapsed">
    // <editor-fold desc="Obtener SircRCNNip por Nip y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VNIPRCN por numero de serial
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     * 
     * @param nip El nip a comparar
     * @return El registro SircRCNNip encontrado
     */
    public SircRCNNip obtenerSircRCNNipPorNipYEstadoValido(String nip) {
        List<SircRCNNip> sircRCNNipEncontrados = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery = "SircRCNNip.findByNip_EstadoValido";
            String[] parametros = {"nip"};
            Object[] valores = {nip};
            sircRCNNipEncontrados = daoSircRCNNip.findQuery(namedQuery, parametros, valores);
        } else {
            try {
                sircRCNNipEncontrados = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(nip, ClienteWSUtilities.getListaEstadosValidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNipEncontrados != null && !sircRCNNipEncontrados.isEmpty()) {
            if (sircRCNNipEncontrados.size() > 1) {
                Object[] messageArguments = {"PostGrabacionRCDConsultasBean.obtenerSircRCNNipPorNipYEstadoValido", nip};
                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
            }
            SircRCNNip sircRCNNipEncontrado = sircRCNNipEncontrados.get(0);
            return sircRCNNipEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla SircRCNNuip" defaultstate="collapsed">
    // <editor-fold desc="Obtener SircRCNNuip por Nuip Alfanumerico y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VRCN por nuip alfanumerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se modifica el metodo para que llame a
     * {@link #obtenerSircRCNNuipPorNuipYEstadoValido} eliminando código
     * duplicado.</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param nuipAlfanumerico El nuip alfanumerico a comparar
     * @return El registro SircRCNNuip encontrado
     */
    public SircRCNNuip obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(String nuipAlfanumerico) {
        return obtenerSircRCNNuipPorNuipYEstadoValido(nuipAlfanumerico);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener SircRCNNuip por Nuip Numerico y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VRCN por nuio numerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * <li>Se modifica el metodo para que llame a
     * {@link #obtenerSircRCNNuipPorNuipYEstadoValido} eliminando código
     * duplicado.</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param nuipNumerico El nuip numerico a comparar
     * @return El registro SircRCNNuip encontrado
     */
    public SircRCNNuip obtenerSircRCNNuipPorNuipNumericoYEstadoValido(String nuipNumerico) {
        return obtenerSircRCNNuipPorNuipYEstadoValido(nuipNumerico);
    }
    // </editor-fold>
    // </editor-fold>

    /**
     * Metodo creado para eliminar codigo duplicado en
     * {@link #obtenerSircRCNNuipPorNuipNumericoYEstadoValido} y
     * {@link #obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido}
     *
     * @param nuipNumerico
     * @return
     */
    private SircRCNNuip obtenerSircRCNNuipPorNuipYEstadoValido(String nuip) {
        List<SircRCNNuip> sircRCNNuipEncontrados = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery;
            String[] parametros = new String[1];

            if (nuip.matches("\\d+")) {
                namedQuery = "SircRCNNuip.findByNUIPNumerico_EstadoValido";
                parametros[0] = "nUIPNumerico";

            } else {
                namedQuery = "SircRCNNuip.findByNUIPAlfanumerico_EstadoValido";
                parametros[0] = "nUIPAlfanumerico";
            }
            Object[] valores = {nuip};
            sircRCNNuipEncontrados = daoSircRCNNuip.findQuery(namedQuery, parametros, valores);
        } else {
            try {
                sircRCNNuipEncontrados = ConsultarWebServiceRCN.buscarNuipSircRCN(nuip, ClienteWSUtilities.getListaEstadosValidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNuipEncontrados != null && !sircRCNNuipEncontrados.isEmpty()) {
            SircRCNNuip sircRCNNuipEncontrado = sircRCNNuipEncontrados.get(0);
            return sircRCNNuipEncontrado;
        }
        return null;

    }

    // <editor-fold desc="Tabla TipoDocRCx" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoDocRCx por Implicado" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla tipoDocRCx que sean de tipo RCD con evento
     * PI segun el tipo de implicado
     *
     * @param implicado el tipo de implicado a buscar
     * @return La lista con los tipos de documento encontrados
     */
    public List<TipoDocRCx> obtenerTiposDocumentoPorImplicado(String implicado) {
        String namedQuery = "TipoDocRCx.findByImplicadoRCx_aplica";
        String[] parametros = {"tipoRC", "tipoEventoRCx", "implicado"};
        Object[] valores = new Object[3];
        valores[0] = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
        valores[1] = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
        valores[2] = implicado;
        List<TipoDocRCx> tiposDocumento = daoTipoDocRCx.findQuery(namedQuery, parametros, valores);
        return tiposDocumento;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoAntecedenteRCx" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoAntecedenteRCx por TipoRC y TipoEventoRCX" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla tipoAntecedenteRCx que sean de tipo RCD con
     * evento PI
     *
     * @param tipoRC El tipo de registro
     * @param tipoEventoRCX El tipo de Evento
     * @return La lista con los tipos de documento encontrados
     */
    public List<TipoAntecedenteRCx> obtenerTiposDocumenoAntecedente(String tipoRC, String tipoEventoRCX) {
        String namedQuery = "TipoAntecedenteRCx.findByTipoRC_Evento_Aplica";
        String[] parametros = {"tipoRC", "tipoEventoRCx"};
        Object[] valores = new Object[2];
        valores[0] = tipoRC;
        valores[1] = tipoEventoRCX;
        List<TipoAntecedenteRCx> tiposDocumento = daoTipoAntecedenteRCx.findQuery(namedQuery, parametros, valores);
        return tiposDocumento;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener TipoAntecedenteRCx por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve un TipoAntecedenteRCx por codigo
     *
     * @param codigo el codigo a comparar
     * @return el TipoAntecedenteRCx encontrado
     */
    public TipoAntecedenteRCx obtenerTipoAntecedenteRCXPorCodigo(Integer codigo) {
        if (codigo != null) {
            TipoAntecedenteRCx tipoAntecedenteRCXEncontrado = daoTipoAntecedenteRCx.find(codigo);
            return tipoAntecedenteRCXEncontrado;
        } else {
            return null;
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoDeclaranteJuridicoRCx" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoDeclaranteJuridicoRCx por tipoRC y tipoEventoRCx" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla tipoDeclaranteJuridicoRCx que sean de tipo
     * RCD con evento PI
     *
     * @return La lista con los tipos de declarentes juridicos encontrados
     */
    public List<TipoDeclaranteJuridicoRCx> obtenerTiposDeclaranteJuridico() {
        String namedQuery = "TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx";
        String[] parametros = {"tipoRC", "tipoEventoRCx"};
        Object[] valores = new Object[2];
        valores[0] = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
        valores[1] = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
        List<TipoDeclaranteJuridicoRCx> tiposDeclaranteJuridico = daoTipoDeclaranteJuridicoRCx.findQuery(namedQuery, parametros, valores);
        return tiposDeclaranteJuridico;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoDeclaranteJuridico" defaultstate="collapsed">
    public TipoDeclaranteJuridico obtenerTipoDeclaranteJuridicoPorCodigo(String codigo) {
        if (codigo != null) {
            TipoDeclaranteJuridico tipoDeclaranteJuridico = daoTipoDeclaranteJuridico.find(codigo);
            return tipoDeclaranteJuridico;
        } else {
            return null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Tabla ANI" defaultstate="collapsed">
    // <editor-fold desc="Obtener ANI por Nuip y Codigos Vigencia" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla ANI por numero de documento (nuip) que
     * coincidan con unos codigos de vigencia
     *
     * @param nuip El numero de documento a comparar
     * @param codigosVigencia Una lista con los codigos de vigencia (vIGId) a
     * comparar
     * @return El registro ANI encontrado
     */
    public Ani obtenerAniPorNuipYCodigosVigencia(Long nuip, List<Integer> codigosVigencia) {
        String namedQuery = "Ani.findByNuip_CodigosVIGId";
        String[] parametros = {"aNINuip", "vIGIdCodigos"};
        Object[] valores = {nuip, codigosVigencia};
        List<Ani> aniEncontrados = daoAni.findQuery(namedQuery, parametros, valores);
        if (aniEncontrados != null && !aniEncontrados.isEmpty()) {
            Ani aniEncontrado = aniEncontrados.get(0);
            return aniEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoAntecedenteNotaRCx" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoAntecedenteNotaRCx por tipoRC, tipoEventoRCx y codTipoDocAntecedente" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "tipoAntecedenteNotaRCx" que sean de tipo
     * postGrabacion RCD
     *
     * @param codTipoDocAntecedente el codigo del tipo de documento antecedente
     * @return La lista de notas para postGrabacion RCD
     */
    public List<TipoAntecedenteNotaRCx> obtenerListaNotasPostGrabacionRCD(String codTipoDocAntecedente) {
        String namedQuery = "TipoAntecedenteNotaRCx.findByTipoRC_Evento_TipoDocAntecedente_Aplica";
        String[] parametros = {"tipoRC", "tipoEventoRCx", "codTipoDocAntecedente"};
        Object[] valores = new Object[3];
        valores[0] = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
        valores[1] = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
        valores[2] = codTipoDocAntecedente;
        List<TipoAntecedenteNotaRCx> tiposDeclaranteJuridico = daoTipoAntecedenteNotaRCx.findQuery(namedQuery, parametros, valores);
        return tiposDeclaranteJuridico;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla RCN" defaultstate="collapsed">
    // <editor-fold desc="Obtener RCN por Numero Documento del Inscrito y Estados Proceso" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCN segun el serial, la fecha de inscripcion
     * y el estado del proceso
     *
     * @param numeroDocIdentidadInscrito Número de documento de identidad del
     * inscrito
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @return El registro RCN con los datos encontrados
     */
    public Rcn buscarRegistroRCNPorNumDocInscritoYEstado(String numeroDocIdentidadInscrito, List<String> listaEstadosProceso) {
        String namedQuery = "Rcn.findByNumeroDocIdentidadInscrito_ListaEstadoProcesos";
        String[] parametros = {"numeroDocIdentidadInscrito", "listaEstadosProceso"};
        Object[] valores = {getSerialSIRC(numeroDocIdentidadInscrito), listaEstadosProceso};
        List<Rcn> registrosRCNEncontrados = daoRcn.findQuery(namedQuery, parametros, valores);
        if (registrosRCNEncontrados != null && !registrosRCNEncontrados.isEmpty()) {
            Rcn rcnEncontrado = registrosRCNEncontrados.get(0);
            return rcnEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Observaciones" defaultstate="collapsed">
    // <editor-fold desc="Obtener Observacion por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "observaciones" segun el codigo
     *
     * @param codigo El codigo de la observacion a buscar
     * @return La observacion entontrada
     */
    public Observaciones obtenerObservacionPorCodigo(Integer codigo) {
        String namedQuery = "Observaciones.findByCodObservacion";
        String[] parametros = {"codObservacion"};
        Object[] valores = {codigo};
        List<Observaciones> registrosObservacionesEncontrados = daoObservaciones.findQuery(namedQuery, parametros, valores);
        if (registrosObservacionesEncontrados != null && !registrosObservacionesEncontrados.isEmpty()) {
            Observaciones observacionEncontrada = registrosObservacionesEncontrados.get(0);
            return observacionEncontrada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Observaciones" defaultstate="collapsed">
    /**
     * Busca todas las observaciones
     *
     * @return La lista con todas las observaciones
     */
    public List<Observaciones> obtenerObservaciones() {
        String namedQuery = "Observaciones.findAll";
        List<Observaciones> todasLasObservaciones = daoObservaciones.findQuery(namedQuery, new String[0], new Object[0]);
        return todasLasObservaciones != null ? todasLasObservaciones : new ArrayList<Observaciones>();
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla CamposRCX" defaultstate="collapsed">
    // <editor-fold desc="Obtener CamposRCX por idCampo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "CamposRCX" segun el id del campo
     *
     * @param idCampo El codigo del campo a buscar
     * @return El campo encontrado
     */
    public CamposRCX obtenerCamposRCXPorIdCampo(Integer idCampo) {
        String namedQuery = "CamposRCX.findByIdCampo";
        String[] parametros = {"idCampo"};
        Object[] valores = {idCampo};
        List<CamposRCX> registrosCamposRCXEncontrados = daoCamposRCX.findQuery(namedQuery, parametros, valores);
        if (registrosCamposRCXEncontrados != null && !registrosCamposRCXEncontrados.isEmpty()) {
            CamposRCX campoRCXEncontrado = registrosCamposRCXEncontrados.get(0);
            return campoRCXEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Notas" defaultstate="collapsed">
    // <editor-fold desc="Obtener Nota por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "notas" segun el codigo
     *
     * @param codigo El codigo de la nota a buscar
     * @return La nota entontrada
     */
    public Notas obtenerNotaPorCodigo(Integer codigo) {
        String namedQuery = "Notas.findByCodNota";
        String[] parametros = {"codNota"};
        Object[] valores = {codigo};
        List<Notas> registrosNotasEncontrados = daoNota.findQuery(namedQuery, parametros, valores);
        if (registrosNotasEncontrados != null && !registrosNotasEncontrados.isEmpty()) {
            Notas notaEncontrada = registrosNotasEncontrados.get(0);
            return notaEncontrada;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoEventoRCx" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoEventoRCx Por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "tipoEventoRCx" segun el codigo
     *
     * @param codigo El codigo del tipoEventoRCx a buscar
     * @return el tipoEventoRCx encontrado
     */
    public TipoEventoRCx obtenerTipoEventoRCxPorCodigo(String codigo) {
        String namedQuery = "TipoEventoRCx.findByCodTipoEventoRCx";
        String[] parametros = {"codTipoEventoRCx"};
        Object[] valores = {codigo};
        List<TipoEventoRCx> tiposEventosRCxEncontrados = daoTipoEventoRCx.findQuery(namedQuery, parametros, valores);
        if (tiposEventosRCxEncontrados != null && !tiposEventosRCxEncontrados.isEmpty()) {
            TipoEventoRCx tipoEventoRCxEncontrado = tiposEventosRCxEncontrados.get(0);
            return tipoEventoRCxEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Estados" defaultstate="collapsed">
    // <editor-fold desc="Obtener Estado Por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "estados" segun el codigo
     *
     * @param codigo el codigo del estado a buscar
     * @return el estado encontrado
     */
    public Estados obtenerEstadoPorCodigo(String codigo) {
        String namedQuery = "Estados.findByCodEstados";
        String[] parametros = {"codEstados"};
        Object[] valores = {codigo};
        List<Estados> estadosEncontrados = daoEstados.findQuery(namedQuery, parametros, valores);
        if (estadosEncontrados != null && !estadosEncontrados.isEmpty()) {
            Estados estadoEncontrado = estadosEncontrados.get(0);
            return estadoEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Sexo" defaultstate="collapsed">
    // <editor-fold desc="Obtener Lista Sexo" defaultstate="collapsed">
    /**
     * Buscar todos los registros de la tabla "sexo"
     *
     * @return El listado con todos los registros de la tabla "sexo"
     */
    public List<Sexo> obtenerSexoList() {
        String namedQuery = "Sexo.findAll";
        List<Sexo> sexoList = daoSexo.findQuery(namedQuery, new String[0], new Object[0]);
        return sexoList;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Sexo Por Codigo" defaultstate="collapsed">
    /**
     * Buscar un registro de la tabla "sexo"
     *
     * @param codigoSexo el codigo del registro "sexo" a buscar
     * @return el registro de la tabla "sexo" encontrado
     */
    public Sexo obtenerSexoPorCodigo(String codigoSexo) {
        if (!codigoSexo.isEmpty()) {
            Sexo sexo = daoSexo.find(codigoSexo);
            return sexo;
        } else {
            return null;
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Oficina" defaultstate="collapsed">
    // <editor-fold desc="Obtener Oficina Por Codigo" defaultstate="collapsed">
    /**
     * Buscar un registro de la tabla "oficina"
     *
     * @param codigoOficina el codigo del registro "oficina" a buscar
     * @return el registro de la tabla "oficina" encontrado
     */
    public Oficina obtenerOficinaPorCodigo(String codigoOficina) {
        if (codigoOficina != null && !codigoOficina.isEmpty()) {
            Oficina oficina = daoOficina.find(codigoOficina);
            return oficina;
        } else {
            return null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Nombre Municipio Oficina" defaultstate="collapsed">
    /**
     * Busca el nombre del municipio de una oficina especifica
     *
     * @param oficina La oficina a la cual se le quiere obtener el municipio
     * @return El nombre del municipio de la oficina
     */
    public String obtenerNombreMunicipioOficina(Oficina oficina) {
        if (oficina != null) {
            Pais paisOficina = oficina.getPais();
            Depto deptoOficina = oficina.getDepto();
            Integer codMunicipio = oficina.getMpio();
            if (codMunicipio != null) {
                Mpio mpio = obtenerMpioPorLugar(paisOficina, deptoOficina, codMunicipio);
                if (mpio != null) {
                    String descMpio = mpio.getDescripcion();
                    return descMpio;
                }
            }
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla ClaseDoc" defaultstate="collapsed">
    // <editor-fold desc="Obtener ClaseDoc Por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve la clase de documento por codigo
     *
     * @param codigoClaseDoc el codigo a comparar
     * @return la clase de documento encontrada
     */
    public ClaseDoc obtenerClaseDocPorCodigo(String codigoClaseDoc) {
        if (codigoClaseDoc != null && !codigoClaseDoc.isEmpty()) {
            ClaseDoc claseDoc = daoClaseDoc.find(codigoClaseDoc);
            return claseDoc;
        } else {
            return null;
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla TipoDocAntecedente" defaultstate="collapsed">
    // <editor-fold desc="Obtener TipoDocAntecedente Por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve la clase de documento por codigo
     *
     * @param codigoTipoDocAntecedente el codigo a comparar
     * @return la clase de documento encontrada
     */
    public TipoDocAntecedente obtenerTipoDocAntecedentePorCodigo(
            String codigoTipoDocAntecedente) {
        if (codigoTipoDocAntecedente != null && !codigoTipoDocAntecedente.isEmpty()) {
            TipoDocAntecedente tipoDocAntecedente = daoTipoDocAntecedente.find(codigoTipoDocAntecedente);
            return tipoDocAntecedente;
        } else {
            return null;
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Pais" defaultstate="collapsed">
    // <editor-fold desc="Obtener Pais Por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve un pais por codigo
     *
     * @param codigoPais el codigo a comparar
     * @return el pais encontrado
     */
    public Pais obtenerPaisPorCodigo(Integer codigoPais) {
        if (codigoPais != null) {
            Pais pais = daoPais.find(codigoPais);
            return pais;
        } else {
            return null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Paises" defaultstate="collapsed">
    /**
     * Buscar todos los registros de la tabla pais
     *
     * @return La lista de todos los paises
     */
    public List<Pais> obtenerTodosLosPaises() {
        String namedQuery = "Pais.findAll";
        List<Pais> paisesList = daoPais.findQuery(namedQuery, new String[0], new Object[0]);
        return paisesList;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Depto" defaultstate="collapsed">
    // <editor-fold desc="Obtener Departamento Por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve un departamento por codigo
     *
     * @param codigoDepto el codigo a comparar
     * @return el departamento encontrado
     */
    public Depto obtenerDeptoPorCodigo(Short codigoDepto) {
        if (codigoDepto != null) {
            Depto depto = daoDepto.find(codigoDepto);
            return depto;
        } else {
            return null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Departamentos Colombia" defaultstate="collapsed">
    /**
     * Buscar los registros de la tabla "depto" que correspondan a Colombia
     *
     * @return El listado con los departamentos de Colombia
     */
    public List<Depto> obtenerDepartamentosColombia() {
        String namedQuery = "Depto.findByColombia";
        List<Depto> deptoList = daoDepto.findQuery(namedQuery, new String[0], new Object[0]);
        return deptoList;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Departamentos Exterior" defaultstate="collapsed">
    /**
     * Buscar los registros de la tabla "depto" que no correspondan a Colombia
     *
     * @return El listado con los departamentos que correspondan al exterior
     */
    public List<Depto> obtenerDepartamentosExterior() {
        String namedQuery = "Depto.findByExterior";
        List<Depto> deptoList = daoDepto.findQuery(namedQuery, new String[0], new Object[0]);
        return deptoList;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla Mpio" defaultstate="collapsed">
    // <editor-fold desc="Obtener Municipio Por Codigo" defaultstate="collapsed">
    /**
     * Busca y devuelve un municipio por codigo
     *
     * @param codigoMpio el codigo a comparar
     * @return el municipio encontrado
     */
    public Mpio obtenerMpioPorCodigo(Integer codigoMpio) {
        if (codigoMpio != null) {
            Mpio mpio = daoMpio.find(codigoMpio);
            return mpio;
        } else {
            return null;
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Municipio Por Columna Mpio" defaultstate="collapsed">
    /**
     * Busca y devuelve un municipio segun el pais, departamento y el codigo de
     * la columna "mpio"
     *
     * @param pais El pais al que pertenece el municipio
     * @param depto El departamento al que pertenece el municipio
     * @param columnaMpio La columna "mpio" del registro de la tabla "mpio"
     * @return El municipio encontrado
     */
    public Mpio obtenerMpioPorLugar(Pais pais, Depto depto, Integer columnaMpio) {
        List<Mpio> mpioEncontrados;
        if (columnaMpio != null) {
            if (pais.getTieneDpto() == true) {
                String namedQuery = "Mpio.findByLugar";
                String[] parametros = {"pais", "depto", "mpio"};
                Object[] valores = {pais, depto, columnaMpio};
                mpioEncontrados = daoMpio.findQuery(namedQuery, parametros, valores);
            } else {
                String namedQuery = "Mpio.findByCodMpio";
                String[] parametros = {"codMpio"};
                Object[] valores = {columnaMpio};
                mpioEncontrados = daoMpio.findQuery(namedQuery, parametros, valores);
            }
            if (mpioEncontrados != null && !mpioEncontrados.isEmpty()) {
                return mpioEncontrados.get(0);
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Municipios por Pais y Departamento" defaultstate="collapsed">
    /**
     * Busca los municipios por pais y departamento
     *
     * @param pais el pais a comparar
     * @param depto el departamento a comparar
     * @return La lista de municipios encontrados
     */
    public List<Mpio> obtenerMunicipiosPorPaisYDepto(Pais pais, Depto depto) {
        String namedQuery = "Mpio.findByPaisDepto";
        String[] parametros = {"pais", "depto"};
        Object[] valores = {pais, depto};
        List<Mpio> mpioList = daoMpio.findQuery(namedQuery, parametros, valores);
        return mpioList;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Tabla ActualizacionesSirc" defaultstate="collapsed">
    // <editor-fold desc="Obtener ActualizacionesSirc por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Busca y devuelve un registro ActualizacionesSirc
     *
     * @param serial el serial a comparar
     * @param fechaInsc la fecha inscripcion a comparar
     * @return el registro ActualizacionesSirc encontrado
     */
    public ActualizacionesSirc obtenerActualizacionesSircPorSerialYFechaInsc(String serial, Date fechaInsc) {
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

    // <editor-fold desc="Guardar ActualizacionesSirc" defaultstate="collapsed">
    /**
     * Guarda un registro en la tabla "actualizacionesSirc"
     *
     * @param actualizacionesSirc El objeto tipo ActualizacionesSirc a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void guardarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) throws Exception {
        if (actualizacionesSirc != null) {
            daoActualizacionesSirc.create(actualizacionesSirc);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Editar ActualizacionesSirc" defaultstate="collapsed">
    /**
     * Edita un registro en la tabla "actualizacionesSirc"
     *
     * @param actualizacionesSirc El objeto tipo ActualizacionesSirc a editar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void editarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) throws Exception {
        if (actualizacionesSirc != null) {
            daoActualizacionesSirc.edit(actualizacionesSirc);
        }
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Utilidades" defaultstate="collapsed">
    // <editor-fold desc="Generar Parte Query Para Vacios" defaultstate="collapsed">
    /**
     * Genera una sentencia que se agrega al query para manejar datos vacios
     *
     * @param nombreColumna el nombre de la columna
     * @param dato el dato a evaluar
     * @return la parte del query generada
     */
    public String generarPedazoDeQueryParaVacios(String nombreColumna, String dato) {
        StringBuilder sb = new StringBuilder();
        if (dato == null || dato.equals("")) {
            sb.append("(").append(nombreColumna).append("='' OR ").append(nombreColumna).append(" IS NULL ").append(")");
        } else {
            sb.append(nombreColumna).append("= '").append(dato).append("'");
        }
        return sb.toString();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Fecha Formateada" defaultstate="collapsed">
    /**
     * Formatea la fecha a String para poder realizar las consultas
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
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
    public String getSerialSIRC(String serial) {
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

    // <editor-fold desc="Quitar Ceros a la Izquierda" defaultstate="collapsed">
    /**
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     * @return el número procesado
     */
    public String convertirANumero(String valor) {
        String str = valor;
        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }
        return str;
    }
    // </editor-fold>

    // <editor-fold desc="Convertir Integer a Long" defaultstate="collapsed">
    /**
     * Convierte un Integer a un Long
     *
     * @param numeroInteger el numero tipo Integer a convertir
     * @return el numero tipo Long convertido
     */
    public Long convertirIntegerALong(Integer numeroInteger) {
        if (numeroInteger != null) {
            String numeroString = numeroInteger + "";
            Pattern patronNumerico = Pattern.compile("^[0-9]*$");
            Matcher comparadorNumerico = patronNumerico.matcher(numeroString);
            if (comparadorNumerico.matches()) {
                Long numeroLong = new Long(numeroString);
                return numeroLong;
            }
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>
    
    
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y obtiene el Inscrito, esta consulta se
     * realiza en el webservice de rcd.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaNacimiento
     * @param codSexo
     * 
     * @return La lista SircRCD con los datos encontrados.
     */
    public List<SircRCD> buscarPorNAFRCD(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaNacimiento, String codSexo) {

        List<SircRCD> listRcd = new ArrayList<>();
        try {
            listRcd = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2,
                    codSexo,fechaNacimiento);
        } catch (NumberFormatException | ParseException | WebServiceInvocationException e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listRcd;
    }

    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y obtiene el Inscrito, Esta consulta se
     * realiza en la tabla RCD de SRCWeb.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion 
     * @param sexo
     * 
     * @return La lista Rcd con los datos encontrados.
     */
    public List<Rcd> buscarPorNAFSrcweb(String apellido1, String apellido2, String nombre1, String nombre2,
        Date fechaDefuncion, Sexo sexo) throws Exception {
       
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        EntityManager em = jpaRcd.getEntityManager();
        List<Rcd> listRcd = new ArrayList<Rcd>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";

        try {

            Hql.append(" select r from Rcd r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido1Fallecido=:apellido1");
                ponerAnd = true;
            }
            
            if (apellido2.toUpperCase() != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido2Fallecido=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre1Fallecido=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre2Fallecido=:nombre2 ");
                ponerAnd = true;
            }
            
            if (fechaDefuncion != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaDefuncion=:fechaDefunc ");
                ponerAnd = true;
            }
            
            if (sexo != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.sexo=:sexoFallecido ");
                ponerAnd = true;
            }

            Query query = em.createQuery(Hql.toString());

            if (apellido1 != null && apellido1.length() > 0) {
                query.setParameter("apellido1", apellido1);
            }

            if (apellido2 != null && apellido2.length() > 0) {
                query.setParameter("apellido2", apellido2);
            }
            if (nombre1 != null && nombre1.length() > 0) {
                query.setParameter("nombre1", nombre1);
            }
            if (nombre2 != null && nombre2.length() > 0) {
                query.setParameter("nombre2", nombre2);
            }
            if (fechaDefuncion != null) {
                query.setParameter("fechaDefunc", fechaDefuncion);
            }
            if (sexo != null) {
                query.setParameter("sexoFallecido", sexo);
            }
            
            listRcd = query.getResultList();

        } finally {
            em.close();
        }     
        return listRcd;
    }
}
