/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.postgrabacionrcm;

import co.gov.rnec.srcw.clientesrcw.Adaptador;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.ActualizacionesSircDao;
import co.gov.rnec.srcw.dataaccess.dao.IActualizacionesSircDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import java.io.Serializable;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crea el metodo
 * {@link #obtenerSircRCNNuipPorNuipYEstadoValido(java.lang.String) obtenerSircRCNNuipPorNuipYEstadoValido}
 * </li>
 * </ul>
 * <p>José Polo - 2017-09-21.</p>
 *
 * @author Camilo
 */
@ManagedBean(name = "postgrabacionRCMConsultasBean")
@ViewScoped
public class PostgrabacionRCMConsultasBean implements Serializable {

    // <editor-fold desc="Variables" defaultstate="collapsed">
    private static final Logger LOG = Logger.getLogger(PostgrabacionRCMConsultasBean.class.getName());

    /**
     * DAO que realiza consultas sobre la tabla ANI
     */
    private JpaGenericController<Ani> daoAni;
    /**
     * Dao que realiza consultas en la tabal Clase Doc
     */
    private JpaGenericController<ClaseDoc> daoClaseDoc;
    /**
     * DAO que realiza consultas sobre la tabla VTI
     */
    private SircGenericController<SircTI> daoSircTI;
    /**
     * DAO que realiza consultas sobre la tabla RCN
     */
    private JpaGenericController<Rcn> daoRcn;
    /**
     * DAO que realiza consultas sobre la tabla VNIPRCN
     */
    private SircGenericController<SircRCNNip> daoSircRCNNip;
    /**
     * DAO que realiza consultas sobre la tabla VRCN
     */
    private SircGenericController<SircRCNNuip> daoSircRCNNuip;
    /**
     * DAO que realiza consultas sobre la tabla VRCD
     */
    private SircGenericController<SircRCM> daoSircRCM;

    /**
     * Doa que realiza consultas sobre la tabla RCM
     */
    private JpaGenericController<Rcm> daoRcm;
    /**
     * DAO que realiza consultas sobre la tabla ActualizacionesSIRC
     */
    private IActualizacionesSircDao daoActualizacionesSirc;
    /**
     * DAO que realiza consultas sobre la tabla actualizacionesSirc
     */
    private JpaGenericController<ActualizacionesSirc> daoActualizacionesSircJpa;

    /**
     * DAO que realiza consultas sobre la tabla tipoAntecedenteRCx
     */
    private JpaGenericController<TipoDeclaranteJuridicoRCx> daoTipoDeclaranteJuridicoRCx;
    /**
     * DAO que realiza consultas sobre la tabla observacionesRCD
     */
    private JpaGenericController<ObservacionesRCM> daoObservacionesRCM;
    /**
     * Variable que trae hijo
     */
    private JpaGenericController<HijoLegitimo> daoHijoLegitimo;

    /**
     * Variable de observaciones rcm
     */
    private ObservacionesRCM observacionesRCM;
    /**
     * Variable de la oficina
     */
    private JpaGenericController<Oficina> daoOficina;
    // </editor-fold>

    @PostConstruct
    public void init() {
        //Incializar los DAOs
        inicializarDAOs();
    }

    //<editor-fold desc="Inicializar variables" defaultstate="collpsed">
    /**
     * Inicializa todos los DAOs utilizados
     */
    public void inicializarDAOs() {
        daoAni = new JpaGenericController<Ani>(Ani.class);
        daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        //Inicializar DAO´s de las "vistas SIRC"
        //daoSircRCM = new SircGenericController<SircRCM>(SircRCM.class, null, null);
        daoRcm = new JpaGenericController<Rcm>(Rcm.class);
        /*daoSircTI = new SircGenericController<SircTI>(SircTI.class, null, null);
        daoSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, null, null);
        daoSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, null, null);*/
        daoClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        daoActualizacionesSirc = new ActualizacionesSircDao();
        daoTipoDeclaranteJuridicoRCx = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
        daoHijoLegitimo = new JpaGenericController<HijoLegitimo>(HijoLegitimo.class);
        daoOficina = new JpaGenericController<Oficina>(Oficina.class);
    }
    //</editor-fold>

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
            System.out.println("Documento en ani" + aniEncontrado);
            return aniEncontrado;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener SircTI por Numero de Documento" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VTI por numero de documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numeroDocumento El numero de documento a comparar
     * @return El registro SircTI encontrado
     */
    public SircTI obtenerSircTiPorNumeroDocumento(String numeroDocumento) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery = "SircTI.findByNumDocIdentidad";
            String[] parametros = {"numDocIdentidad"};
            Object[] valores = {numeroDocumento};
            List<SircTI> sircTiEncontrados = daoSircTI.findQuery(namedQuery, parametros, valores);
            if (sircTiEncontrados != null && !sircTiEncontrados.isEmpty()) {
                SircTI sircTIEncontrado = sircTiEncontrados.get(0);
                return sircTIEncontrado;
            }
        } else {
                try {
                    List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numeroDocumento);

                    if (sircTIList != null && !sircTIList.isEmpty()) {
                        if (sircTIList.size() > 1) {
                            Object[] messageArguments = {"PostgrabacionRCMConsultasBean.obtenerSircTiPorNumeroDocumento", numeroDocumento};
                            LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                        }
                        return sircTIList.get(0);
                    }
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
        return null;
    }
    // </editor-fold>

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
    public Rcn buscarRegistroRCMPorNumDocInscritoYEstado(String numeroDocIdentidadInscrito, List<String> listaEstadosProceso) {
        String namedQuery = "Rcn.findByNumeroDocIdentidadInscrito_ListaEstadoProcesos";
        String[] parametros = {"numeroDocIdentidadInscrito", "listaEstadosProceso"};
        Object[] valores = {numeroDocIdentidadInscrito, listaEstadosProceso};
        List<Rcn> registrosRCMEncontrados = daoRcn.findQuery(namedQuery, parametros, valores);
        if (registrosRCMEncontrados != null && !registrosRCMEncontrados.isEmpty()) {
            Rcn rcnEncontrado = registrosRCMEncontrados.get(0);
            return rcnEncontrado;
        }
        return null;
    }
    // </editor-fold>

    /**
     * Metodo creado para eliminar codigo repetido en
     * {@link #obtenerSircRCNNuipPorNuipNumericoYEstadoValido(java.lang.String)}
     * y
     * {@link #obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(java.lang.String)}
     *
     * @param nuip
     * @return
     * @author José Polo
     */
    public SircRCNNuip obtenerSircRCNNuipPorNuipYEstadoValido(String nuip) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery;
            String[] parametros = new String[1];
            if (nuip != null && nuip.matches("\\d+")) {
                namedQuery = "SircRCNNuip.findByNUIPNumerico_EstadoValido";
                parametros[0] = "nUIPNumerico";
            } else {
                namedQuery = "SircRCNNuip.findByNUIPAlfanumerico_EstadoValido";
                parametros[0] = "nUIPAlfanumerico";
            }
            Object[] valores = {nuip};
            List<SircRCNNuip> sircRCNNuipEncontrados = daoSircRCNNuip.findQuery(namedQuery, parametros, valores);
            if (sircRCNNuipEncontrados != null && !sircRCNNuipEncontrados.isEmpty()) {
                SircRCNNuip sircRCNNuipEncontrado = sircRCNNuipEncontrados.get(0);
                return sircRCNNuipEncontrado;
            }
            return null;

        } else {
            SircRCNNuip sircRCNNuip = null;
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(nuip,
                        ClienteWSUtilities.getListaEstadosValidosWS());

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"PostgrabacionRCMConsultasBean.obtenerSircRCNNuipPorNuipYEstadoValido", nuip};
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

    // <editor-fold desc="Obtener SircRCNNuip por Nuip Numerico y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VRCN por nuip numerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * <li>Se modifica el metodo para que invoque a
     * {@link #obtenerSircRCNNuipPorNuipYEstadoValido(java.lang.String)} y
     * eliminar código repetido}</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * @param nuipNumerico El nuip numerico a comparar
     * @return El registro SircRCNNuip encontrado
     */
    public SircRCNNuip obtenerSircRCNNuipPorNuipNumericoYEstadoValido(String nuipNumerico) {
        return obtenerSircRCNNuipPorNuipYEstadoValido(nuipNumerico);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener SircRCNNuip por Nuip Alfanumerico y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VRCN por nuio alfanumerico
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * <li>Se modifica el metodo para que invoque a
     * {@link #obtenerSircRCNNuipPorNuipYEstadoValido(java.lang.String)} y
     * eliminar código repetido}</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * @param nuipAlfanumerico El nuip alfanumerico a comparar
     * @return El registro SircRCNNuip encontrado
     */
    public SircRCNNuip obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(String nuipAlfanumerico) {
        return obtenerSircRCNNuipPorNuipYEstadoValido(nuipAlfanumerico);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener SircRCNNip por Nip y Estado Valido" defaultstate="collapsed">
    /**
     * Busca registros en la tabla VNIPRCN por numero de serial
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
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
            daoSircRCNNip.findQuery(namedQuery, parametros, valores);
        } else {
            try {
                sircRCNNipEncontrados = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(nip, ClienteWSUtilities.getListaEstadosValidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNipEncontrados != null && !sircRCNNipEncontrados.isEmpty()) {
            if (sircRCNNipEncontrados.size() > 1) {
                Object[] messageArguments = {"PostgrabacionRCMConsultasBean.obtenerSircRCNNipPorNipYEstadoValido", nip};
                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
            }
            SircRCNNip sircRCNNipEncontrado = sircRCNNipEncontrados.get(0);
            return sircRCNNipEncontrado;
        }
        return null;
    }
    // </editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Obtener clase de documento por codigo">
    /**
     * Metodo qu econsulta y trae la clase de documento
     *
     * @param codigoClaseDoc
     * @return claseDoc
     */
    public ClaseDoc obtenerClaseDocPorCodigo(String codigoClaseDoc) {
        if (codigoClaseDoc != null && !codigoClaseDoc.isEmpty()) {
            ClaseDoc claseDoc = daoClaseDoc.find(codigoClaseDoc);
            return claseDoc;
        } else {
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerSircRCMPorTipoYNumeroDocumentoLaContrayenteSirc" defaultstate="collapsed">
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-15.</p>
     *
     * @param parameterValues
     * @return
     */
    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(Object[] parameterValues) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            String namedQuery = "SircRCM.findByClaseDocAndNumLaContrayenteSirc";
            String[] parameterNames = {"claseDocDeLaContrayente", "numDocDeLaContrayente"};
            System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRCMPorTipoYNumeroDocumentoLaContrayenteSirc)");
            System.out.println("namedQuery " + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("parameter " + parameter);
            }
            List<SircRCM> encontrados = daoSircRCM.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("cantidad encontrados " + encontrados.size());
            return encontrados;

        } else {
            List<SircRCM> rcmList = null;

            try {
                rcmList = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(null, null, parameterValues[0].toString(), parameterValues[1].toString());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return rcmList;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerSircRcmsParaTomoYFolioReemplazo" defaultstate="collapsed">
    /**
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCM</li>
     * </ul>
     * <p>José Polo - 2017-10-27.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita la firma del método para que reciba la fecha de celebración
     * del matrimonio.</li>
     * </ul>
     * <p>José Polo - 2017-11-25.</p>
     * 
     * @param fechaCelebracion
     * @param apellidoEl1
     * @param apellidoEl2
     * @param nombreEl1
     * @param nombreEl2
     * @param apellidoLa1
     * @param apellidoLa2
     * @param nombreLa1
     * @param nombreLa2
     * @param codOficinaRCM
     * @param estadosList
     * @return
     */
    public List<SircRCM> traerSircRcmsParaTomoYFolioReemplazo(Date fechaCelebracion, String apellidoEl1, String apellidoEl2,
            String nombreEl1, String nombreEl2, String apellidoLa1, String apellidoLa2, String nombreLa1, String nombreLa2,
            String codOficinaRCM, List<String> estadosList) {
        List<SircRCM> valores = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            try {
                StringBuilder query = new StringBuilder();

                query.append("SELECT * FROM VRCM WHERE primerApellidoContrayente ='");
                query.append(apellidoEl1.toUpperCase()).append("'");

                if (apellidoEl2 != null && apellidoEl2.length() > 0) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("segundoApellidoContrayente", apellidoEl2.toUpperCase()));
                }

                query.append(" AND  ");
                query.append(generarPedazoDeQueryParaVacios("primerNombreContrayente", nombreEl1.toUpperCase()));

                if (nombreEl2 != null && nombreEl2.length() > 0) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("segundoNombreContrayente", nombreEl2.toUpperCase()));
                }

                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("primerApellidoDeLaContrayente", apellidoLa1.toUpperCase()));

                if (apellidoLa2 != null && apellidoLa2.length() > 0) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("segundoApellidoDeLaContrayente", apellidoLa2.toUpperCase()));
                }

                query.append(" AND  ");
                query.append(generarPedazoDeQueryParaVacios("primerNombreDeLaContrayente", nombreLa1.toUpperCase()));

                if (nombreLa2 != null && nombreLa2.length() > 0) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("segundoNombreDeLaContrayente", nombreLa2.toUpperCase()));
                }

                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("codOficina", codOficinaRCM.toUpperCase()));

                if (!estadosList.isEmpty()) {
                    query.append(" AND estado IN (");
                    for (String s : estadosList) {
                        query.append("'").append(s.toUpperCase()).append("'").append(",");
                    }
                    query.deleteCharAt(query.length() - 1);
                    query.append(")");

                }
                System.out.println("QUERY ARMADO traerSircRcmsParaTomoYFolioReemplazo: " + query.toString());
                valores = daoSircRCM.executeNativeQuery(query.toString(), true, null);
                System.out.println("Valores encontrados-------------------------------------" + valores.size());
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
                return null;
            }
        } else {
            try {
                List<SircRCM> resultado = ConsultarWebServiceRCM.buscarNAFSircRCM(apellidoEl1, apellidoEl2, nombreEl1, nombreEl2,
                        fechaCelebracion, Adaptador.adaptaListaEstadosSrcw(estadosList), codOficinaRCM);
                valores = resultado;
                resultado = ConsultarWebServiceRCM.buscarNAFSircRCM(apellidoLa1, apellidoLa2, nombreLa1, nombreLa2,
                        fechaCelebracion, Adaptador.adaptaListaEstadosSrcw(estadosList), codOficinaRCM);
                if ((resultado != null && !resultado.isEmpty()) && (valores != null && !valores.isEmpty())) {
                    valores.addAll(resultado);
                } else {
                    if (resultado != null && !resultado.isEmpty()) {
                        valores = resultado;
                    }
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return valores;
    }
    //</editor-fold>

    //<editor-fold desc="traerSircRcmsParaSerial" defaultstate="collapsed">
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-15.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDocContrayente
     * @param numDocContrayente
     * @param claseDocLaContrayente
     * @param numDocLaContrayente
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerial(String serial, String fechaInscripcion, String claseDocContrayente,
            String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
                StringBuilder query = new StringBuilder();
                List<SircRCM> valores;

                query.append("SELECT * FROM  VRCM WHERE SERIAL='");
                query.append(serial).append("'");
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

                if (claseDocContrayente != null && numDocContrayente != null) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
                }

                if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
                }

                System.out.println("Query armado tabla VRCM------" + query.toString());
                valores = daoSircRCM.executeNativeQuery(query.toString(), true, null);
                System.out.println("Datos encontrados VRCM-----" + valores.size());
                return valores;
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
                return null;
            }
        } else {
            List<SircRCM> rcmList = null;
            try {
                rcmList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion, claseDocContrayente,
                        numDocContrayente, claseDocLaContrayente, numDocLaContrayente);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

            return rcmList;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerSircRcmsParaSerialContrayente" defaultstate="collapsed">
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-15.</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDocContrayente
     * @param numDocContrayente
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerialContrayente(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
                StringBuilder query = new StringBuilder();
                List<SircRCM> valores;

                query.append("SELECT * FROM  VRCM WHERE SERIAL='");
                query.append(serial).append("'");
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

                if (claseDocContrayente != null && numDocContrayente != null) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
                }

                System.out.println("Query armado tabla VRCM------" + query.toString());
                valores = daoSircRCM.executeNativeQuery(query.toString(), true, null);
                System.out.println("Datos encontrados VRCM-----" + valores.size());
                return valores;
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
                return null;
            }
        } else {
            List<SircRCM> sircRCMList = null;

            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion, claseDocContrayente,
                        numDocContrayente, null, null);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCMList;
        }
    }
    //</editor-fold>

    //<editor-fold desc="traerSircRcmsParaSerialLaContrayente" defaultstate="collapsed">
    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - .</p>
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDocLaContrayente
     * @param numDocLaContrayente
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerialLaContrayente(String serial, String fechaInscripcion, String claseDocLaContrayente, String numDocLaContrayente) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
                StringBuilder query = new StringBuilder();
                List<SircRCM> valores;

                query.append("SELECT * FROM  VRCM WHERE SERIAL='");
                query.append(serial).append("'");
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

                if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                    query.append(" AND ");
                    query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
                }

                System.out.println("Query armado tabla VRCM------" + query.toString());
                valores = daoSircRCM.executeNativeQuery(query.toString(), true, null);
                System.out.println("Datos encontrados VRCM-----" + valores.size());
                return valores;
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, null, ex);
                return null;
            }

        } else {
            List<SircRCM> sircRCMList = null;

            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion, null,
                        null, claseDocLaContrayente, numDocLaContrayente);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCMList;
        }
    }
    //</editor-fold>

    //<editor-fold desc="traerSircRcmsParaSerialReemplazo" defaultstate="collapsed">
    /**
     * Recibe como parametros serial, fechaInscripcion, estadosValidoSerial
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-18.</p>
     *
     * @param parameterValues
     * @return
     */
    public List<SircRCM> traerSircRcmsParaSerialReemplazo(Object[] parameterValues) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            String namedQuery = "SircRCM.findSerialYFechaDeInscripcion";
            String[] parameterNames = {"serial", "fechaInscripcion", "estadosValidoSerial"};
            System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRcmsParaSerialReemplazo)");
            System.out.println("namedQuery " + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("parameter " + parameter);
            }
            List<SircRCM> encontrados = daoSircRCM.findQuery(namedQuery, parameterNames, parameterValues);

            return encontrados;

        } else {
            List<SircRCM> sircRCMList = null;
            try {
                List<String> estados = (List<String>) (Object) parameterValues[2];

                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(parameterValues[0].toString(), (Date) parameterValues[1],
                        Adaptador.adaptaListaEstadosSrcw(estados));
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCMList;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerSircRCMPorTipoYNumeroDocumentoElContrayenteSirc"  defaultstate="collapsed">
    /**
     * Recibe como parametros claseDocContrayente, numDocContrayente
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCM</li>
     * </ul>
     * <p>José Polo - 2017-09-18.</p>
     *
     * @param parameterValues
     * @return
     */
    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(Object[] parameterValues) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            String namedQuery = "SircRCM.findByClaseDocAndNumContrayenteSirc";
            String[] parameterNames = {"claseDocContrayente", "numDocContrayente"};
            System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado)");
            System.out.println("namedQuery " + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("parameter " + parameter);
            }
            List<SircRCM> encontrados = daoSircRCM.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("encontrados " + encontrados.size());
            return encontrados;

        } else {
            List<SircRCM> rcmList = null;

            try {
                rcmList = ConsultarWebServiceRCM.buscarClaseYNumDocSircRCM(parameterValues[0].toString(), parameterValues[1].toString(), null, null);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return rcmList;
        }
    }

    //</editor-fold>
    //<editor-fold desc="generarPedazoDeQueryParaVacios" defaultstate="collapsed">
    public String generarPedazoDeQueryParaVacios(String nombreColumna, String dato) {
        StringBuilder sb = new StringBuilder();
        if (dato == null || dato.equals("")) {
            sb.append("(").append(nombreColumna).append("='' OR ").append(nombreColumna).append(" IS NULL ").append(")");
        } else {
            sb.append(nombreColumna).append("= '").append(dato).append("'");
        }
        return sb.toString();
    }

    //</editor-fold>
    //<editor-fold defaultstate="collapsed" desc="ActualizacionesSirc">
    public ActualizacionesSirc crearActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) {
        return daoActualizacionesSirc.crearActualizacionesSirc(actualizacionesSirc);
    }

    public List<ActualizacionesSirc> consultarActualizacionesSircPorSerialYFechaInscripcion(String serial, Date fechaInscripcion) {
        return daoActualizacionesSirc.consultarActualizacionesSircPorSerialYFechaInscripcion(serial, fechaInscripcion);
    }

    public ActualizacionesSirc acutalizarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) {
        return daoActualizacionesSirc.actualizarActualizacionesSirc(actualizacionesSirc);
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsParaTomoYFolio" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaTomoYFolio(String apellidoEl1, String apellidoEl2, String nombreEl1, String nombreEl2,
            String apellidoLa1, String apellidoLa2, String nombreLa1, String nombreLa2, String codOficinaRCM, List<String> estadosList) {
        try {
            StringBuilder query = new StringBuilder();

            query.append("SELECT * FROM RCM WHERE primerApellidoContrayente ='");
            query.append(apellidoEl1.toUpperCase()).append("'");

            if (apellidoEl2 != null && apellidoEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoContrayente", apellidoEl2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreContrayente", nombreEl1.toUpperCase()));

            if (nombreEl2 != null && nombreEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreContrayente", nombreEl2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("primerApellidoDeLaContrayente", apellidoLa1.toUpperCase()));

            if (apellidoLa2 != null && apellidoLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoDeLaContrayente", apellidoLa2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreDeLaContrayente", nombreLa1.toUpperCase()));

            if (nombreLa2 != null && nombreLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreDeLaContrayente", nombreLa2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("codOficinaRCM", codOficinaRCM.toUpperCase()));

            if (!estadosList.isEmpty()) {
                query.append(" AND estadoProceso IN (");
                for (String s : estadosList) {
                    query.append("'").append(s.toUpperCase()).append("'").append(",");
                }
                query.deleteCharAt(query.length() - 1);
                query.append(")");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsParaSerial" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaSerial(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }

    }
    //</editor-fold>

    //<editor-fold desc="traerRcmsParaSerialContrayente" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaSerialContrayente(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsParaSerialaContrayente" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaSerialaContrayente(String serial, String fechaInscripcion, String claseDocLaContrayente, String numDocLaContrayente) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsParaEdicionSeriales" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaEdicionSeriales(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }
    //</editor-fold>

    //<editor-fold desc="traerRcmsParaSerialContrayenteEdicionSeriales" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaSerialContrayenteEdicionSeriales(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente, Integer idRcm) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsParaSerialaContrayenteEdicionSeriales" defaultstate="collapsed">
    public List<Rcm> traerRcmsParaSerialaContrayenteEdicionSeriales(String serial, String fechaInscripcion, String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerPorSerialYFechaInscripcionReemplazo" defaultstate="collapsed">
    public List<Rcm> traerPorSerialYFechaInscripcionReemplazo(String serial, String fechaIncripcion, String fechaIncripcionINV) {
        try {
            StringBuilder query = new StringBuilder();

//           SELECT * FROM sircani.rcm where serial='1' and  (fechaInscripcionINV = '2015-06-03' or fechaInscripcion = '2015-06-03') AND estadoProceso IN ('AU','CG') ;
            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append("(").append("fechaInscripcionINV ='").append(fechaIncripcionINV).append("' ");
            query.append(" OR ");
            query.append("fechaInscripcion ='").append(fechaIncripcion).append("'").append(" )");

            System.out.println("Query armado " + query.toString());
            System.out.println("QUERY ARMADO traerSircRcmsParaTomoYFolioReemplazo: " + query.toString());
            List<Rcm> valores = daoRcm.executeNativeQuery(query.toString(), true, null);
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado" defaultstate="collapsed">
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(Object[] parameterValues) {
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocContrayenteRCM";
            String[] parameterNames = {"claseDocContrayente", "numDocContrayente"};
            System.out.println("Validar documentos matrimonio rcm----");
            System.out.println("Query----" + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("Valores----" + parameter);
            }
            List<Rcm> found = daoRcm.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("Encontrados----" + found.size());
            return found;
        } catch (Exception ex) {
            System.out.println(ex.getLocalizedMessage());
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado" defaultstate="collapsed">
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(Object[] parameterValues) {
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocLaContrayenteRCM";
            String[] parameterNames = {"claseDocDeLaContrayente", "numDocDeLaContrayente"};
            System.out.println("Validar documentos ani ella----");
            System.out.println("Query----" + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("Valores----" + parameter);
            }
            List<Rcm> found = daoRcm.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("Encontrados---" + found.size());
            return found;
        } catch (Exception ex) {
            System.out.println(ex.getLocalizedMessage());
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsPorTipoYNumeroDocumentoElContrayenteId" defaultstate="collapsed">
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoElContrayenteId(Object[] parameterValues) {
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocContrayenteRCMId";
            String[] parameterNames = {"claseDocContrayente", "numDocContrayente", "idRCM"};
            System.out.println("Validar documentos matrimonio rcm----");
            System.out.println("Query----" + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("Valores----" + parameter);
            }
            List<Rcm> found = daoRcm.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("Encontrados----" + found.size());
            return found;
        } catch (Exception ex) {
            System.out.println(ex.getLocalizedMessage());
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="traerRcmsPorTipoYNumeroDocumentoLaContrayenteId" defaultstate="collapsed">
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoLaContrayenteId(Object[] parameterValues) {
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocLaContrayenteRCMId";
            String[] parameterNames = {"claseDocDeLaContrayente", "numDocDeLaContrayente", "idRCM"};
            System.out.println("Validar documentos ani ella----");
            System.out.println("Query----" + namedQuery);
            for (Object parameter : parameterValues) {
                System.out.println("Valores----" + parameter);
            }
            List<Rcm> found = daoRcm.findQuery(namedQuery, parameterNames, parameterValues);
            System.out.println("Encontrados---" + found.size());
            return found;
        } catch (Exception ex) {
            System.out.println(ex.getLocalizedMessage());
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="consultaPorIdRCM" defaultstate="collapsed">
    public Rcm consultaPorIdRCM(Integer id) {
        return daoRcm.find(id);

    }

    //</editor-fold>
    // <editor-fold desc="Obtener Actualizaciones SIRC" defaultstate="collapsed">
    /**
     * Busca el registro ActualizacionesSirc asociado a un sircRCM
     *
     * @param sircRCM el registro SircRCM asociado
     * @return el registro ActualizacionesSirc encontrado
     */
    public ActualizacionesSirc obtenerActualizacionesSirc(SircRCM sircRCM) {
        if (sircRCM != null) {
            String serialRegAReemplazar = sircRCM.getSerial();
            Date fechaInscRegAReemplazar = sircRCM.getFechaInscripcion();
            if (serialRegAReemplazar != null && fechaInscRegAReemplazar != null) {
                ActualizacionesSirc actualizacionesSirc
                        = obtenerActualizacionesSircPorSerialYFechaInsc(
                                serialRegAReemplazar, fechaInscRegAReemplazar);
                return actualizacionesSirc;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener ActualizacionesSirc por Serial y Fecha de Inscripcion" defaultstate="collapsed">
    /**
     * Busca y devuelve un registro ActualizacionesSirc
     *
     * @param serial el serial a comparar
     * @param fechaInsc la fecha inscripcion a comparar
     * @return el registro ActualizacionesSirc encontrado
     */
    private ActualizacionesSirc obtenerActualizacionesSircPorSerialYFechaInsc(String serial, Date fechaInsc) {
        if (serial != null && !serial.isEmpty() && fechaInsc != null) {
            /*String namedQuery = "ActualizacionesSirc.findBySerialFchInscripcion";
            String[] parametros = {"serial", "fechaInscripcion"};
            Object[] valores = {serial, fechaInsc};*/
            List<ActualizacionesSirc> actualizacionesSircEncontrados = daoActualizacionesSirc.consultarActualizacionesSircPorSerialYFechaInscripcion(serial, fechaInsc);
            if (actualizacionesSircEncontrados != null && !actualizacionesSircEncontrados.isEmpty()) {
                ActualizacionesSirc actualizacionesSircEncontrado = actualizacionesSircEncontrados.get(0);
                return actualizacionesSircEncontrado;
            }
        }
        return null;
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
            daoActualizacionesSirc.actualizarActualizacionesSirc(actualizacionesSirc);
        }
    }
    // </editor-fold>

    //<editor-fold desc="actualizarRCM" defaultstate="collapsed">
    public Rcm actualizarRCM(Rcm rcm) {
        try {
//            rcm.setClaseDocContrayente(null);
//            rcm.setClaseDocDeLaContrayente(null);
//            rcm.setClaseDocDeclarante(null);
            //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
            if (rcm.getNotas() != null) {
                rcm.setNotas(NotasUtilities.quitarUltimoCaracter(rcm.getNotas(), NotasUtilities.BARRA_VERTICAL));
            }
            if (rcm.getNotasIRG() != null) {
                rcm.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcm.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
            }
            return daoRcm.edit(rcm);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        }
    }

    //</editor-fold>
    //<editor-fold desc="Traer Hijos por query " defaultstate="collapsed">
    public List<HijoLegitimo> traerHijoLegitimo(Integer idRCM) throws Exception {
        if (idRCM != null) {
            String namedQuery = "HijoLegitimo.findByHijoLegitimoPorIdRCM";
            Map<String, Object> ma = new HashMap<String, Object>();
            ma.put("idRCM", idRCM);
            List<HijoLegitimo> hijo = daoHijoLegitimo.findEntity(namedQuery, ma);
            return hijo;
        } else {
            return null;
        }
    }
    //</editor-fold>

    //<editor-fold desc="Consultar entidad por oficina" defaultstate="collapsed">
    public Oficina consultarEntidad(String entidadAcredita) {
        String consulta = "Oficina.findByCodOficina";
        String[] parameterNames = {"codOficina"};
        Object[] parameterValues = {entidadAcredita};
        return daoOficina.find(consulta, parameterNames, parameterValues);
    }
    //</editor-fold>

    //<editor-fold desc="guardarRcm" defaultstate="collapsed">
    public Rcm guardarRcm(Rcm rcm) throws Exception {
        //Quitar ultima barra vertical antes de editar el registro reemplazado en base de datos
        if (rcm.getNotas() != null) {
            rcm.setNotas(NotasUtilities.quitarUltimoCaracter(rcm.getNotas(), NotasUtilities.BARRA_VERTICAL));
        }
        if (rcm.getNotasIRG() != null) {
            rcm.setNotasIRG(NotasUtilities.quitarUltimoCaracter(rcm.getNotasIRG(), NotasUtilities.BARRA_VERTICAL));
        }
        boolean creado = daoRcm.create(rcm);
        if (creado) {
            return rcm;
        } else {
            return null;
        }
    }

    //</editor-fold>
}
