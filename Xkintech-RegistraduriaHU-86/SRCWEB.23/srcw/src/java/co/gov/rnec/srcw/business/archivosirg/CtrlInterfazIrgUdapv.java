/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.archivosirg;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcmDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.model.HistoricoIrg;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Busca los registros civiles de oficinas UDAPV para generar los respectivos archivos IRG.
 * 
 * @author ljreyes
 */
public class CtrlInterfazIrgUdapv {
    private static final Logger LOG = Logger.getLogger(CtrlInterfazIrgUdapv.class.getName());
    
    /** Código de parámetro de listado de oficinas de la UDAPV. */
    private static final int PARAMETRO_OFICINAS_UDAPV = Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_OFICINAS_UDAPV"));
    /** Tipo de registro civil de nacimiento. */
    private static final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    /** Tipo de registro civil de matrimonio. */
    private static final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    /** Tipo de registro civil de defuncion. */
    private static final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    /** Código de tipo de oficina de registraduria. */
    private static final String TIPO_OFICINA_REGISTRADURIA = PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA");
    /** Tipo de oficina. */
    private static final int NUM_TIPO_OFICINA_REGISTRADURIA = Integer.parseInt(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA_NUM"));
    /** Estado de interfaz IRG. */
    private static final String ESTADO_INTERFAZ_IRG = PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");
    /** Listado de estados aptos para procesar en interfaz IRG. */
    private static final List<String> ESTADOS_PARA_INTERFAZ = Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"));
    /** Listado de tipos de eventos de inscripción. */
    private static final List<String> EVENTOS_INSCRIPCION = Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"));
    /** Listado de tipos de eventos de reemplazo. */
    private static final List<String> EVENTOS_REEMPLAZO = Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO"));
    
    /** Controlador de lógica IRG. */
    private final CtrlIrg ctrlIRG;
    /** Ruta base de almacenamiento de los archivos IRG. */
    private String rutaBase;
    /** Listado de oficinas de la UDAPV*/
    private List<String> listaOficinas;
    /** Indica si el archivo IRG para inscripción RCN fue creado. */
    private boolean archivoRCNInscripcionCreado;
    /** Indica si el archivo IRG para reemplazo RCN fue creado. */
    private boolean archivoRCNReemplazoCreado;
    /** Indica si el archivo IRG para inscripción RCM fue creado. */
    private boolean archivoRCMInscripcionCreado;
    /** Indica si el archivo IRG para reemplazo RCM fue creado. */
    private boolean archivoRCMReemplazoCreado;
    /** Indica si el archivo IRG para inscripción RCD fue creado. */
    private boolean archivoRCDInscripcionCreado;
    /** Indica si el archivo IRG para reemplazo RCD fue creado. */
    private boolean archivoRCDReemplazoCreado;
    
    public CtrlInterfazIrgUdapv() {
        ctrlIRG = new CtrlIrg();
        archivoRCNInscripcionCreado = false;
        archivoRCNReemplazoCreado = false;
        archivoRCMInscripcionCreado = false;
        archivoRCMReemplazoCreado = false;
        archivoRCDInscripcionCreado = false;
        archivoRCDReemplazoCreado = false;
    }
    
    /**
     * Ejecuta las tareas de la interfaz IRG.
     */
    public void ejecutarInterfaz() {
        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
        Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("RUTA_LOCAL_IRG")));
        
        rutaBase = parametro.getValor();
        
        ctrlIRG.crearRuta(rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_NACIMIENTO);
        ctrlIRG.crearRuta(rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_MATRIMONIO);
        ctrlIRG.crearRuta(rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_DEFUNCION);
        
        parametro = null;
        parametro = jpaParametro.find(PARAMETRO_OFICINAS_UDAPV);
        
        listaOficinas = getOficinas(parametro);
        parametro = null;
        
        if (listaOficinas != null && !listaOficinas.isEmpty()) {
            procesarRCN(true);  // Inscripción
            procesarRCN(false); // Reemplazo
            
            procesarRCM(true);  // Inscripción
            procesarRCM(false); // Reemplazo
            
            procesarRCD(true);  // Inscripción
            procesarRCD(false); // Reemplazo
            
            if (archivoRCNInscripcionCreado || archivoRCNReemplazoCreado 
                    || archivoRCMInscripcionCreado || archivoRCMReemplazoCreado 
                    || archivoRCDInscripcionCreado || archivoRCDReemplazoCreado) {
                ctrlIRG.enviarCorreo();
            }
        }
    }
    
    /**
     * 
     * @param parametro
     * @return 
     */
    private List<String> getOficinas(Parametro parametro) {
        if (parametro != null && parametro.getValor() != null) {
            return Arrays.asList(parametro.getValor().split(";"));
        }
        
        return null;
    }
    
    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de nacimiento
     *
     * @param inscripcion 
     *        indica si el archivo es de registros civiles inscritos ({@code true}) 
     *        o reemplazados ({@code false}).
     */
    public void procesarRCN(boolean inscripcion) {
        LOG.log(Level.INFO, "IRG - UDAPV - RCN {0} - Inicia.", inscripcion ? "Inscripcion" : "Reemplazo");
        
        RcnDao rcnDAO = new RcnDao();
        List<Rcn> listaRcn = null;
        List<Integer> listaIdRcn = null;
        
        JpaGenericController<HistoricoIrg> daoHistorico = null;
        
        String nombreArchivo;
        String rutaArchivo;
        
        try {
            listaRcn = rcnDAO.findQuery(
                    "Rcn.findByEstadoEventoOficina", 
                    new String[]{"estadoProceso", "tipoEventoRCx", "oficinas"},
                    ESTADOS_PARA_INTERFAZ,
                    inscripcion ? EVENTOS_INSCRIPCION : EVENTOS_REEMPLAZO,
                    this.listaOficinas
            );

            if (listaRcn != null && !listaRcn.isEmpty() ) {
                int consecutivo = this.ctrlIRG.siguienteConsecutivo(TIPO_REGISTRO_NACIMIENTO, TIPO_OFICINA_REGISTRADURIA);
                rutaArchivo = this.ctrlIRG.getRutaArchivo(this.rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_NACIMIENTO);
                nombreArchivo = this.ctrlIRG.generarNombre(TIPO_REGISTRO_NACIMIENTO, inscripcion, consecutivo, NUM_TIPO_OFICINA_REGISTRADURIA);
                
                boolean archivoCreado = this.ctrlIRG.grabarArchivoRCN(TIPO_OFICINA_REGISTRADURIA, listaRcn, rutaArchivo + "/" + nombreArchivo, inscripcion);
                
                if (archivoCreado) {
                    if (inscripcion) {
                        this.archivoRCNInscripcionCreado = true;
                    } else {
                        this.archivoRCNReemplazoCreado = true;
                    }
                }
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCN {0} - Actualizar Registros.", inscripcion ? "Inscripcion" : "Reemplazo");
                listaIdRcn = new ArrayList<>();
                for (Rcn rcn : listaRcn) {
                    listaIdRcn.add(rcn.getIdRCN());
                }
                rcnDAO.actualizarEstadosFecha(listaIdRcn, ESTADO_INTERFAZ_IRG);
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCN {0} - Actualizar Historico.", inscripcion ? "Inscripción" : "Reemplazo");
                daoHistorico = new JpaGenericController<>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                daoHistorico.create(historicoIrg);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        
        LOG.log(Level.INFO, "IRG - UDAPV - RCN {0} - Termina.", inscripcion ? "Inscripcion" : "Reemplazo");
    }
    
    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de matrimonio
     *
     * @param inscripcion 
     *        indica si el archivo es de registros civiles inscritos ({@code true}) 
     *        o reemplazados ({@code false}).
     */
    public void procesarRCM(boolean inscripcion) {
        LOG.log(Level.INFO, "IRG - UDAPV - RCM {0} - Inicia.", inscripcion ? "Inscripcion" : "Reemplazo");
        
        RcmDao rcmDAO = new RcmDao();
        List<Rcm> listaRcm = null;
        List<Integer> listaIdRcm = null;
        
        JpaGenericController<HistoricoIrg> daoHistorico = null;
        
        String nombreArchivo;
        String rutaArchivo;
        
        try {
            listaRcm = rcmDAO.findQuery(
                    "Rcm.findByEstadoEventoOficina", 
                    new String[]{"estadoProceso", "tipoEventoRCx", "oficinas"},
                    ESTADOS_PARA_INTERFAZ,
                    inscripcion ? EVENTOS_INSCRIPCION : EVENTOS_REEMPLAZO,
                    this.listaOficinas
            );

            if (listaRcm != null && !listaRcm.isEmpty() ) {
                int consecutivo = this.ctrlIRG.siguienteConsecutivo(TIPO_REGISTRO_MATRIMONIO, TIPO_OFICINA_REGISTRADURIA);
                rutaArchivo = this.ctrlIRG.getRutaArchivo(this.rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_MATRIMONIO);
                nombreArchivo = this.ctrlIRG.generarNombre(TIPO_REGISTRO_MATRIMONIO, inscripcion, consecutivo, NUM_TIPO_OFICINA_REGISTRADURIA);
                
                boolean archivoCreado = this.ctrlIRG.grabarArchivoRCM(TIPO_OFICINA_REGISTRADURIA, listaRcm, rutaArchivo + "/" + nombreArchivo, inscripcion);
                
                if (archivoCreado) {
                    if (inscripcion) {
                        this.archivoRCMInscripcionCreado = true;
                    } else {
                        this.archivoRCMReemplazoCreado = true;
                    }
                }
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCM {0} - Actualizar Registros.", inscripcion ? "Inscripcion" : "Reemplazo");
                listaIdRcm = new ArrayList<>();
                for (Rcm rcm : listaRcm) {
                    listaIdRcm.add(rcm.getIdRCM());
                }
                rcmDAO.actualizarEstadosFecha(listaIdRcm, ESTADO_INTERFAZ_IRG);
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCM {0} - Actualizar Historico.", inscripcion ? "Inscripcion" : "Reemplazo");
                daoHistorico = new JpaGenericController<>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                daoHistorico.create(historicoIrg);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        
        LOG.log(Level.INFO, "IRG - UDAPV - RCM {0} - Termina.", inscripcion ? "Inscripcion" : "Reemplazo");
    }
    
    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de defunción
     *
     * @param inscripcion 
     *        indica si el archivo es de registros civiles inscritos ({@code true}) 
     *        o reemplazados ({@code false}).
     */
    public void procesarRCD(boolean inscripcion) {
        LOG.log(Level.INFO, "IRG - UDAPV - RCD {0} - Inicia.", inscripcion ? "Inscripcion" : "Reemplazo");
        
        RcdDao rcdDAO = new RcdDao();
        List<Rcd> listaRcd = null;
        List<Integer> listaIdRcd = null;
        
        JpaGenericController<HistoricoIrg> daoHistorico = null;
        
        String nombreArchivo;
        String rutaArchivo;
        
        try {
            listaRcd = rcdDAO.findQuery(
                    "Rcd.findByEstadoEventoOficina", 
                    new String[]{"estadoProceso", "tipoEventoRCx", "oficinas"},
                    ESTADOS_PARA_INTERFAZ,
                    inscripcion ? EVENTOS_INSCRIPCION : EVENTOS_REEMPLAZO,
                    this.listaOficinas
            );

            if (listaRcd != null && !listaRcd.isEmpty() ) {
                int consecutivo = this.ctrlIRG.siguienteConsecutivo(TIPO_REGISTRO_DEFUNCION, TIPO_OFICINA_REGISTRADURIA);
                rutaArchivo = this.ctrlIRG.getRutaArchivo(this.rutaBase, TIPO_OFICINA_REGISTRADURIA, TIPO_REGISTRO_DEFUNCION);
                nombreArchivo = this.ctrlIRG.generarNombre(TIPO_REGISTRO_DEFUNCION, inscripcion, consecutivo, NUM_TIPO_OFICINA_REGISTRADURIA);
                
                boolean archivoCreado = this.ctrlIRG.grabarArchivoRCD(TIPO_OFICINA_REGISTRADURIA, listaRcd, rutaArchivo + "/" + nombreArchivo, inscripcion);
                
                if (archivoCreado) {
                    if (inscripcion) {
                        this.archivoRCDInscripcionCreado = true;
                    } else {
                        this.archivoRCDReemplazoCreado = true;
                    }
                }
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCD {0} - Actualizar Registros.", inscripcion ? "Inscripcion" : "Reemplazo");
                listaIdRcd = new ArrayList<>();
                for (Rcd rcd : listaRcd) {
                    listaIdRcd.add(rcd.getIdRCD());
                }
                rcdDAO.actualizarEstadosFecha(listaIdRcd, ESTADO_INTERFAZ_IRG);
                
                LOG.log(Level.INFO, "IRG - UDAPV - RCD {0} - Actualizar Historico.", inscripcion ? "Inscripcion" : "Reemplazo");
                daoHistorico = new JpaGenericController<>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                daoHistorico.create(historicoIrg);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        
        LOG.log(Level.INFO, "IRG - UDAPV - RCD {0} - Termina.", inscripcion ? "Inscripcion" : "Reemplazo");
    }
}
