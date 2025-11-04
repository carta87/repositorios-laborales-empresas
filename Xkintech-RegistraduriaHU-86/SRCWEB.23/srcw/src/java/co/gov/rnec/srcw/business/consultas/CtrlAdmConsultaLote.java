/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ArchivoConvenio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.ani.Recepcionconveniotapa;
import co.gov.rnec.srcw.model.ani.Usuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import static co.gov.rnec.srcw.utilities.TareaProgramada.schedulermap;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * <p>
 * Clase control usada para procesar archivos cargados para consulta en
 * lote.</p>
 *
 * <p>
 * Fecha Creación: 07/04/2014.</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se realizan ajustes por revisión de código.</li>
 * </ul>
 * <p>María Paredes 23/08/2018.</p>
 * 
 * @author Leonardo Herrera Rojas
 * @deprecated
 */
@ManagedBean
@ViewScoped
public class CtrlAdmConsultaLote extends AbstractCtrl implements Serializable, Job {

    /**
     * Estado del proceso
     */
    private String proceso;
    /**
     * Mensajes al inicio del proceso
     */
    private String mensajeInicio;
    /**
     * Lista de archivos convenio
     */
    private List<ArchivoConvenio> listaArchivoConvenio;
    /**
     * Archivo seleccionado para prioridad
     */
    private ArchivoConvenio archivoSeleccionado;
    /**
     * Mensajes al inicio del proceso
     */
    private ResourceBundle rbMensajes;
    /**
     * Archivo para procesar
     */
    private ArchivoConvenio archivoConvenio;
    /**
     * Información del convenio
     */
    private Convenio convenio;
    /**
     * Archivo físico para procesar
     */
    private File file;
    /**
     * Ruta de carga de los archivos
     */
    private String rutaArchivo;
    /**
     * Nombre para registros inexistentes
     */
    private String nombreInexistentes;
    /**
     * Nombre para registros existentes
     */
    private String nombreExistentes;
    /**
     * Cadena con los nombres de los archivos existentes
     */
    private List<String> cadenaExistentes;
    /**
     * Total de registros encontrados
     */
    private Integer totalEncontrados;
    /**
     * Total de registros no encontrados
     */
    private Integer totalNoEncontrados;
    /**
     * Total registros vigentes
     */
    private Integer cantVigentes;
    /**
     * Total registros cancelados
     */
    private Integer cantCancelados;
    /**
     * Indicador de registro encontrado
     */
    private Boolean encontrado;
    /**
     * Tipo de archivo de salida
     */
    private String tipoArchivo;
    /**
     * Extensión del archivo de salida
     */
    private String extArchivo;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {

        Locale currentLocale = new Locale("ES");
        rbMensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);

        //Buscar registros con fecha nula
        JpaGenericController<ArchivoConvenio> jpaArchivoConvenio = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNull", null);

        if (listaArchivoConvenio.size() > 0) {
            //Buscar registros con prioridad 1
            listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", new String[]{"prioridad"}, PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
            if (listaArchivoConvenio.size() > 0) {
                mensajeInicio = rbMensajes.getString("admcon.error.conpriodidad");
                this.proceso = "VL-0";
            } else {
                //Buacr registros para mostrsr
                listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByConsultaEnLote", null);

                ANIGenericController<Entidadconvenio> jpaEntidadconvenio = new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);

                //completar la informacion con el nombre de la entidad
                for (int i = 0; i < this.listaArchivoConvenio.size(); i++) {
                    Entidadconvenio entidad = jpaEntidadconvenio.find("Entidadconvenio.findByEntidadConvenioPK",
                            new String[]{"eNTCId", "eNTCTipoEntidad"},
                            listaArchivoConvenio.get(i).getCodigoEntidad(), listaArchivoConvenio.get(i).getTipoEntidad());
                    if (entidad == null) {
                        mensajeInicio = rbMensajes.getString("admcon.error.noexisteent");
                        this.proceso = "VL-0";
                        return;
                    } else {
                        listaArchivoConvenio.get(i).setNombreEntidad(entidad.getENTCDescr());
                    }
                }

                this.proceso = "VL-1";
            }
        } else {
            mensajeInicio = rbMensajes.getString("admcon.error.sinpendientes");
            this.proceso = "VL-0";
        }

    }

    /*
     * Actualizar la prioridad del registro seleccionado
     */
    public void actualizarPrioridad() {
        if (this.archivoSeleccionado == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admcon.error.sinarchivo", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.archivoSeleccionado.setPrioridad(PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));

        JpaGenericController<ArchivoConvenio> jpaArchivoConvenio = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        try {
            jpaArchivoConvenio.edit(archivoSeleccionado, archivoSeleccionado.getId());
        } catch (Exception ex) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admcon.error.grabar", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            return;
        }

        mensajeInicio = rbMensajes.getString("admcon.label.ok") + archivoSeleccionado.getNombreArchivo();
        this.proceso = "VL-2";
    }

    /**
     * Getter de variable de clase para determinar el estado del proceso
     * @return 
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Setter de variable de clase para determinar el estado del proceso
     *
     * @param proceso variable de estado de proceso
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Getter de variable de clase para los mensajes de error al inicio del
     * proceso
     * @return 
     */
    public String getMensajeInicio() {
        return mensajeInicio;
    }

    /**
     * Setter de variable de clase para los mensajes de error al inicio del
     * proceso
     *
     * @param mensajeInicio variable de mensajes
     */
    public void setMensajeInicio(String mensajeInicio) {
        this.mensajeInicio = mensajeInicio;
    }

    /**
     * Getter de variable de clase para listar los archivos pendientes de
     * procesar
     * @return 
     */
    public List<ArchivoConvenio> getListaArchivoConvenio() {
        return listaArchivoConvenio;
    }

    /**
     * Setter de variable de clase para listar los archivos pendientes de
     * procesar
     *
     * @param ListaArchivoConvenio variable de mensajes
     */
    public void setListaArchivoConvenio(List<ArchivoConvenio> ListaArchivoConvenio) {
        this.listaArchivoConvenio = ListaArchivoConvenio;
    }

    /**
     * Getter de variable de clase para archivo seleccionado para establecer
     * prioridad
     * @return 
     */
    public ArchivoConvenio getArchivoSeleccionado() {
        return archivoSeleccionado;
    }

    /**
     * Setter de variable de clase para archivo seleccionado para establecer
     * prioridad
     *
     * @param archivoSeleccionado variable de mensajes
     */
    public void setArchivoSeleccionado(ArchivoConvenio archivoSeleccionado) {
        this.archivoSeleccionado = archivoSeleccionado;
    }

    /**
     * <p>
     * Ejecución la tarea de consulta en lote .</p>
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        Date fecha = new Date();
        Integer numLinea = 0;
        String linea;
        System.out.println("inicio consulta lote: " + fecha);

        //verifica si existe un registro en la tabla archivosconvenios, donde el campo Fecha inicio proceso no se encuentre vacío y el campo Fecha fin proceso esté vacío
        JpaGenericController<ArchivoConvenio> jpaArchivoConvenio = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByFechasProceso", null);

        //si hay archivos en proceso el proceso termina
        if (!listaArchivoConvenio.isEmpty()) {
            System.out.println("Consulta lote: No hay archivos para procesar");
            return;
        }

        archivoConvenio = null;
        //verifica entre los registros seleccionados, si alguno tiene valor “1”
        listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", new String[]{"prioridad"}, PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
        //si hay archivos con prioridad
        if (!listaArchivoConvenio.isEmpty()) {
            archivoConvenio = listaArchivoConvenio.get(0);
        } else {
            //buscalos registros donde el campo Fecha y hora inicio proceso se encuentre vacío
            listaArchivoConvenio = jpaArchivoConvenio.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNull", null);
            //si encuentra regisros selecciona el de fecha de carga mas antigua 
            if (!listaArchivoConvenio.isEmpty()) {
                archivoConvenio = listaArchivoConvenio.get(0);
            }
        }

        //si hay archivos para consultar el proceso termina
        if (archivoConvenio == null) {
            System.out.println("Consulta lote: No hay archivos para procesar");
            return;
        }

        System.out.println("Consulta lote: procesar archivo " + archivoConvenio.getNombreArchivo());

        //actualiza el registro seleccionado para procesar la consulta
        this.archivoConvenio.setFechaYHoraInicioProceso(new Date());
        try {
            jpaArchivoConvenio.edit(archivoConvenio, archivoConvenio.getId());
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }

        //cargar el archivo de consulta
        rutaArchivo = PropertyGetter.getConfigProperty("RUTA_CARGAR_CONSULTAS") + "/" + archivoConvenio.getTipoEntidad() + "_";
        rutaArchivo += ajustarLongitud(String.valueOf(archivoConvenio.getCodigoEntidad()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_ENTIDAD")) + "/";
        rutaArchivo += ajustarLongitud(String.valueOf(archivoConvenio.getConvenio()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_CONVENIO"));

        file = new File(rutaArchivo + "/" + archivoConvenio.getNombreArchivo());
        //Si el sistema no encuentra el archivo
        if (!file.exists()) {
            finalizarProceso();
            return;
        }

        //Si el sistema no puede leer el archivo
        if (!file.canRead()) {
            finalizarProceso();
            return;
        }

        //obtener los datos del convenio
        ANIGenericController<Convenio> jpaConvenio = new ANIGenericController<Convenio>(Convenio.class);
        convenio = jpaConvenio.find("Convenio.findByCONVId", new String[]{"cONVId"}, archivoConvenio.getConvenio());

        //Determinar el tipo de archivo de salida
        if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_PLANO"))) {
            extArchivo = "txt";
        }

        if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_EXCEL"))) {
            extArchivo = "csv";
        }

        if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
            extArchivo = "xml";
        }

        //de acuerdo a las tablas se efectuan los cilos de busqueda
        cadenaExistentes = new ArrayList<String>();
        totalEncontrados = 0;
        totalNoEncontrados = 0;
        cantVigentes = 0;
        cantCancelados = 0;
        String tablas[] = archivoConvenio.getTablasConsulta().split(";");
        if (archivoConvenio.getTablasConsulta().contains(PropertyGetter.getConfigProperty("REPORTE_DEFUNCION"))) {
            System.out.println("Consulta lote: Consultando registros en RD. Archivo: " + archivoConvenio.getNombreArchivo());
            if (!consultaRd()) {
                finalizarProceso();
                return;
            }
        } else {
            try {
                System.out.println("Consulta lote: Consultando registros. Archivo: " + archivoConvenio.getNombreArchivo());
                BufferedReader archivo =  new BufferedReader(new InputStreamReader(new FileInputStream(file), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                while ((linea = archivo.readLine()) != null) {
                    numLinea = numLinea + 1;
                    //Procesar datos a partor de la linea 5
                    if (numLinea > 5 && !linea.trim().equals("")) {
                        encontrado = false;
                        for (int i = 0; i < tablas.length; i++) {
                            if (tablas[i].equals(PropertyGetter.getConfigProperty("SIGLAS_TABLA_BUSQUEDA_ANI"))) {
                                if (!consultaAni(linea)) {
                                    finalizarProceso();
                                    archivo.close();
                                    return;
                                }
                            }

                            if (tablas[i].equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                                if (!consultaRCM(linea)) {
                                    finalizarProceso();
                                    archivo.close();
                                    return;
                                }
                            }

                            if (tablas[i].equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                                if (!consultaSircTI(linea)) {
                                    finalizarProceso();
                                    archivo.close();
                                    return;
                                }
                            }

                            if (tablas[i].equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                                if (!consultaRCD(linea)) {
                                    finalizarProceso();
                                    archivo.close();
                                    return;
                                }
                            }

                            if (tablas[i].equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                                if (!consultaRCN(linea)) {
                                    finalizarProceso();
                                    archivo.close();
                                    return;
                                }
                            }
                        }

                        //si no se encontro el registro escribir el archivo correspondiente
                        if (encontrado == false) {
                            BufferedWriter Escritura = null;
                            totalNoEncontrados = totalNoEncontrados + 1;
                            String[] nombreArchivoResultados = file.getName().split("\\.");
                            nombreInexistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                            File archivoResultados = new File(rutaArchivo + "/" + nombreInexistentes);
                            if (!archivoResultados.exists()) {
                                boolean crear = archivoResultados.createNewFile();
                                if(!crear){
                                    Logger.getLogger("Crear archivo: " +crear);
                                }
                            }
                            //Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                            Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                            Escritura.write(linea);
                            Escritura.write("\r\n");
                            Escritura.close();;
                        } else {
                            totalEncontrados = totalEncontrados + 1;
                        }
                    }
                }
                archivo.close();
            } catch (Exception ex) {
                Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }
        }

        //remombrar archivo procesado y actualizar datos
        String[] nombreArchivoResultados = file.getName().split("\\.");
        String nombreArchivo = nombreArchivoResultados[0] + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_PROCESADO") + "." + nombreArchivoResultados[1];
        boolean renombrar = file.renameTo(new File(rutaArchivo + "/" + nombreArchivo));
        if(!renombrar){
            Logger.getLogger("Renombrar archivo: " +renombrar);
        }

        //Cerrar tag principal para archivos XML
        if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
            for (int i = 0; i < cadenaExistentes.size(); i++) {
                File archivoResultados = new File(rutaArchivo + "/" + cadenaExistentes.get(i));
                BufferedWriter Escritura = null;
                try {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write("</datos>");
                } catch (Exception ex) {
                    Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
                    return;
                } finally{
                    try{
                        if (Escritura != null){
                            Escritura.close();
                        }
                    }catch (Exception ex){
                        
                    }
                }
            }
        }

        System.out.println("Consulta lote: Actualizar información de archivoConvenio. Archivo: " + archivoConvenio.getNombreArchivo());
        archivoConvenio.setEstado(PropertyGetter.getConfigProperty("ACTUALIZAR_ESTADO_REGISTRO_PROCESADO"));
        archivoConvenio.setFechaYHoraFinProceso(new Date());
        archivoConvenio.setUsuarioProceso(PropertyGetter.getConfigProperty("ACTUALIZAR_USUARIO_PROCESO"));
        archivoConvenio.setArchivoInexistentes(nombreInexistentes);
        archivoConvenio.setArchivoEncontrados(StringUtils.join(cadenaExistentes.toArray(), ";"));
        archivoConvenio.setRegistrosEncontrados(totalEncontrados);
        archivoConvenio.setRegistrosNoEncontrados(totalNoEncontrados);

        try {
            jpaArchivoConvenio.edit(archivoConvenio);
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }

        //actualizar recepcionConvenioTapa
        System.out.println("Consulta lote: Actualizar información de recepcionConvenioTapa. Archivo: " + archivoConvenio.getNombreArchivo());
        ANIGenericController<Recepcionconveniotapa> jpaRecepcionconveniotapa = new ANIGenericController<Recepcionconveniotapa>(Recepcionconveniotapa.class);
        Recepcionconveniotapa rct = new Recepcionconveniotapa();

        rct.setCONVId(archivoConvenio.getConvenio());
        rct.setRCONVTFchCreacionReg(new Date());
        rct.setRCONVTTipoTx(PropertyGetter.getConfigProperty("RECEPCION_CONVENIO_TAPA_TIPO_TX"));
        rct.setRCONVTEstado(PropertyGetter.getConfigProperty("RECEPCION_CONVENIO_TAPA_ESTADO"));
        rct.setRCONVTFchModificacion(new Date());
        rct.setRCONVTFchInicialProceso(archivoConvenio.getFechaYHoraInicioProceso());
        rct.setRCONVTFchFinalProceso(archivoConvenio.getFechaYHoraFinProceso());
        rct.setRCONVTCantidadReg(BigInteger.valueOf(archivoConvenio.getNumeroRegistros()));
        if (archivoConvenio.getTablasConsulta().contains(PropertyGetter.getConfigProperty("SIGLAS_TABLA_BUSQUEDA_ANI"))) {
            rct.setRCONVTCantidadVigentes(BigInteger.valueOf(cantVigentes));
            rct.setRCONVTCantidadCancelados(BigInteger.valueOf(cantCancelados));
        }

        rct.setRCONVTCantidadConsistentes(BigInteger.valueOf(totalEncontrados));
        rct.setRCONVTCantidadIncon(BigInteger.valueOf(totalNoEncontrados));
        rct.setRCONVTObservacion(archivoConvenio.getNombreArchivo() + ";" + PropertyGetter.getConfigProperty("EXTENCION_RECEPCION_CONVENIO_TAPA_OBSERVACION"));
        rct.setUSRId(PropertyGetter.getConfigProperty("CREACION_RECEPCION_CONVENIO_TAPA_USUARIO"));
        rct.setRCONVTCantidadNoExpedida(BigInteger.valueOf(Integer.valueOf(PropertyGetter.getConfigProperty("CREACION_RECEPCION_CONVENIO_TAPA_CANTIDAD_NO_EXPEDIDA"))));
        rct.setRCONVTCancelacion(false);
        try {
            jpaRecepcionconveniotapa.create(rct);
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }

        //Enviar correo de notificación
        System.out.println("Consulta lote: Enviar correo de notificación. Archivo: " + archivoConvenio.getNombreArchivo());
        JpaGenericController<TextoCorreo> daoCorreo = new JpaGenericController<TextoCorreo>(TextoCorreo.class);
        TextoCorreo textoCorreo = daoCorreo.find("TextoCorreo.findByCodCorreo", new String[]{"codCorreo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_CONSULTA_EN_LOTE"));
        EnvioCorreo correo = new EnvioCorreo();
        //Contenido del correo.        
        String texto = textoCorreo.getTextoCorreo();
        texto = texto.replace("@NombreArchivo", nombreArchivo);

        try {
            if (totalEncontrados > 0) {
                if (totalNoEncontrados > 0) {
                    texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS"));
                    texto = texto.replace("@NombresArchivosEncontrados", StringUtils.join(cadenaExistentes.toArray(), ","));
                    texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE"));
                    texto = texto.replace("@NombresArchivoInexistente", nombreInexistentes);
                } else {
                    texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS"));
                    texto = texto.replace("@NombresArchivosEncontrados", StringUtils.join(cadenaExistentes.toArray(), ","));
                    texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE_VACIO"));
                    texto = texto.replace("@NombresArchivoInexistente", "");
                }
            } else {
                if (totalNoEncontrados > 0) {
                    texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS_VACIO"));
                    texto = texto.replace("@NombresArchivosEncontrados", "");
                    texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE_CON_ARCHIVOSENCONTRADOS_VACIO"));
                    texto = texto.replace("@NombresArchivoInexistente", nombreInexistentes);
                }
            }
            Integer totalRegistros = totalEncontrados + totalNoEncontrados;
            texto = texto.replace("@TotalRegistros", totalRegistros.toString());
            texto = texto.replace("@TotalEncontrados", totalEncontrados.toString());
            texto = texto.replace("@TotalInexistentes", totalNoEncontrados.toString());
            correo.setText(texto);

            //Se indica a quien va diregido el correo, el listado de correos para la copia, y el asunto del correo.
            ANIGenericController<Usuario> daoUsu = new ANIGenericController<Usuario>(Usuario.class);
            Usuario usuario = daoUsu.find("Usuario.findUsuario", new String[]{"cLogin"}, archivoConvenio.getUsuarioCargue());
            correo.prepararCorreo(usuario.getcCorreo(), null, textoCorreo.getAsuntoCorreo());

            //Se envía el correo.
            correo.enviarCorreo();

            //actualizar fecha y hora de ejecución
            System.out.println("Consulta lote: Notificar fin de proceso. Archivo: " + archivoConvenio.getNombreArchivo());
            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.consulta.en.lote");
            EventosProgramados ev;
            ev = schedulermap.get(evento);

            ev.setUltimaEjecucion(new Date());
            JpaGenericController jpaEventosProgramados = new JpaGenericController(EventosProgramados.class, JpaGenericController.SRCW);
            jpaEventosProgramados.edit(ev, ev.getCodigo());

        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Actualizar fin de proceso cuando no se puede procesar el archivo
     */
    public void finalizarProceso() {
        JpaGenericController<ArchivoConvenio> jpaArchivoConvenio = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        archivoConvenio.setEstado(PropertyGetter.getConfigProperty("ACTUALIZAR_ESTADO_REGISTRO"));
        archivoConvenio.setFechaYHoraFinProceso(new Date());
        archivoConvenio.setObservacion(PropertyGetter.getConfigProperty("ACTUALIZAR_OBSERVACION_REGISTRO"));
        System.out.println("Consulta lote: Proceso finalizado debido a problemas con el archivo: " + archivoConvenio.getNombreArchivo());
        try {
            jpaArchivoConvenio.edit(archivoConvenio, archivoConvenio.getId());
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Consulta de datos en RD
     * @return 
     */
    public Boolean consultaRd() {
        String linea;
        String consulta;
        Integer numLinea = 0;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        JpaGenericController<Rd> jpaRd = new JpaGenericController<Rd>(Rd.class);
        EntityManager em = jpaRd.getEntityManager();
        BufferedReader archivo = null;
        
        NumDocValidations n = new NumDocValidations(null);
        
        try {
            archivo = new BufferedReader(new FileReader(file));
            nombreExistentes = "";
            while (archivo.ready()) {
                numLinea = numLinea + 1;
                linea = archivo.readLine();
                //Procesar datos a partor de la linea 5
                if (numLinea > 5 && !linea.trim().equals("")) {
                    consulta = "SELECT t FROM Rd t WHERE t.claseDocIdentidadFallecido = :claseDoc ";

                    if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                        consulta += " AND t.numDocIdentidadFallecido = :numdoc ";
                    }

                    if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                        /*
                         consulta += " AND ((t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido"
                         + " AND t.particulaFallecido = :particulaFallecido) "
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido)"
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido"
                         + " AND t.particulaFallecido = :particulaFallecido)"
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido"
                         + " AND t.particulaFallecido = :particulaFallecido)"
                         + " OR (t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido"
                         + " AND t.particulaFallecido = :particulaFallecido))";
                         */
                        String datos[] = linea.split(";");
                        consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1Fallecido)"
                                : " AND t.apellido1Fallecido = :apellido1Fallecido";
                        consulta += datos[1].equals("") ? " AND (t.particulaFallecido is null or t.particulaFallecido = :particulaFallecido)"
                                : " AND t.particulaFallecido = :particulaFallecido";
                        consulta += datos[2].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2Fallecido)"
                                : " AND t.apellido2Fallecido = :apellido2Fallecido";
                        consulta += datos[3].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1Fallecido)"
                                : " AND t.nombre1Fallecido = :nombre1Fallecido";
                        if (datos.length >= 5) {
                            consulta += datos[4].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2Fallecido)"
                                    : " AND t.nombre2Fallecido = :nombre2Fallecido";
                        } else {
                            consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2Fallecido)";
                        }
                    }

                    if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                        /*
                         consulta += " AND ((t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido) "
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido)"
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido)"
                         + " OR (t.nombre1Fallecido = :nombre1Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido)"
                         + " OR (t.nombre2Fallecido = :nombre2Fallecido"
                         + " AND t.apellido1Fallecido = :apellido1Fallecido"
                         + " AND t.apellido2Fallecido = :apellido2Fallecido))";
                         */
                        String datos[] = linea.split(";");
                        consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1Fallecido)"
                                : " AND t.apellido1Fallecido = :apellido1Fallecido";
                        consulta += datos[1].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2Fallecido)"
                                : " AND t.apellido2Fallecido = :apellido2Fallecido";
                        consulta += datos[2].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1Fallecido)"
                                : " AND t.nombre1Fallecido = :nombre1Fallecido";
                        if (datos.length >= 4) {
                            consulta += datos[3].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2Fallecido)"
                                    : " AND t.nombre2Fallecido = :nombre2Fallecido";
                        } else {
                            consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2Fallecido)";
                        }
                    }

                    if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                        consulta += " AND t.fechaDefuncion = :fechaDefuncion ";
                    }

                    if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                        consulta += " AND t.paisDefuncion.codPais =:paisDefuncion"
                                + " AND t.deptoDefuncion.codDepto = :deptoDefuncion"
                                + " AND t.mpioDefuncion.codMpio = :mpioDefuncion"
                                + " AND (t.corregDefuncion.idCorreg = :corregDefuncion"
                                + " OR t.corregDefuncion IS NULL)";
                    }

                    //Incluir los parámetros de la consulta
                    String datos[] = linea.split(";");
                    String campos[] = archivoConvenio.getCamposAdicionales().split(";");
                    query = em.createQuery(consulta);
                    query.setParameter("claseDoc", this.archivoConvenio.getTipoconsulta());
                    if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                        query.setParameter("numdoc", n.completarNumDoc(this.archivoConvenio.getTipoconsulta(), datos[0]));
                        totalCampos = 1;
                    }

                    if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                        query.setParameter("apellido1Fallecido", datos[0]);
                        query.setParameter("particulaFallecido", datos[1]);
                        query.setParameter("apellido2Fallecido", datos[2]);
                        query.setParameter("nombre1Fallecido", datos[3]);
                        if (datos.length >= 5) {
                            query.setParameter("nombre2Fallecido", datos[4]);
                        } else {
                            query.setParameter("nombre2Fallecido", "");
                        }
                        totalCampos = 5;
                    }
                    if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                        query.setParameter("apellido1Fallecido", datos[0]);
                        query.setParameter("apellido2Fallecido", datos[1]);
                        query.setParameter("nombre1Fallecido", datos[2]);
                        if (datos.length >= 4) {
                            query.setParameter("nombre2Fallecido", datos[3]);
                        } else {
                            query.setParameter("nombre2Fallecido", "");
                        }
                        totalCampos = 4;
                    }
                    for (int i = 0; i < campos.length; i++) {
                        if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                            query.setParameter("fechaDefuncion", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                        }
                        if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                            query.setParameter("paisDefuncion", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                            query.setParameter("deptoDefuncion", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                            query.setParameter("mpioDefuncion", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                            query.setParameter("corregDefuncion", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                        }
                    }

                    Rd rd;
                    if (!query.getResultList().isEmpty()) {
                        rd = (Rd) query.getResultList().get(0);
                    } else {
                        rd = null;
                    }

                    BufferedWriter Escritura = null;
                    //verificar si se hallaron resultados
                    if (rd != null) {
                        totalEncontrados = totalEncontrados + 1;
                        String[] nombreArchivoResultados = file.getName().split("\\.");
                        nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RD") + "." + extArchivo;
                        if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                            cadenaExistentes.add(nombreExistentes);
                        }
                        File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                        if (!archivoResultados.exists()) {
                            boolean creado = archivoResultados.createNewFile();
                            if(!creado){
                                Logger.getLogger("Archivo creado: " +creado);
                            }
                            
                            Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                            if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                                Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>\n");
                                Escritura.write("\r\n");
                                Escritura.write("<datos>");
                                Escritura.write("\r\n");
                            }
                        } else {
                            Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                        }
                        lineaSalida = archivoConvenio.getTipoconsulta() + ";" + n.restaurarNumDoc(rd.getClaseDocIdentidadFallecido(), rd.getNumDocIdentidadFallecido()) + ";";
                        lineaSalida += rd.getApellido1Fallecido() != null ? rd.getApellido1Fallecido() + ";" : ";";
                        if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                            lineaSalida += rd.getParticulaFallecido() != null ? buscarDescParticula(Integer.parseInt(rd.getParticulaFallecido())) + ";" : ";";
                        }
                        lineaSalida += rd.getApellido2Fallecido() != null ? rd.getApellido2Fallecido() + ";" : ";";
                        lineaSalida += rd.getNombre1Fallecido() != null ? rd.getNombre1Fallecido() + ";" : ";";
                        lineaSalida += rd.getNombre2Fallecido() != null ? rd.getNombre2Fallecido() + ";" : ";";
                        lineaSalida += rd.getSexo() != null ? buscarCodSexo(rd.getSexo()) : "";
                        if (convenio.getConvFchDefuncion() != null) {
                            if (convenio.getConvFchDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                                lineaSalida += rd.getFechaDefuncion() != null ? ";" + DateOperations.getFechaFormateada(rd.getFechaDefuncion(), "yyyy-MM-dd") : ";";
                            }
                        }
                        if (convenio.getConvLugDefuncion() != null) {
                            if (convenio.getConvLugDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                                lineaSalida += ";";
                                lineaSalida += rd.getMpioDefuncion() != null ? rd.getMpioDefuncion().getDescripcion() + "/" : "/";
                                lineaSalida += rd.getDeptoDefuncion() != null ? rd.getDeptoDefuncion().getDescripcion() + "/" : "/";
                                lineaSalida += rd.getPaisDefuncion() != null ? rd.getPaisDefuncion().getDescripcion() : "";
                            }
                        }
                        lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                        if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                            lineaSalida = convertirXML(lineaSalida);
                        }
                        Escritura.write(lineaSalida);
                        Escritura.write("\r\n");
                    } else {
                        totalNoEncontrados = totalNoEncontrados + 1;
                        String[] nombreArchivoResultados = file.getName().split("\\.");
                        nombreInexistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                        File archivoResultados = new File(rutaArchivo + "/" + nombreInexistentes);
                        if (!archivoResultados.exists()) {
                            boolean creado = archivoResultados.createNewFile();
                            if(!creado){
                                Logger.getLogger("Archivo creado: " + creado);
                            }
                        }
                        Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                        Escritura.write(linea + "\r\n");

                    }
                    Escritura.close();
                }
            }
            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(archivo != null){
                    archivo.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Consulta de datos en ANI
     *
     * @param linea Línea de datos para consultar
     * @return 
     */
    public Boolean consultaAni(String linea) {
        String consulta;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        JpaGenericController<Ani> jpaAni = new JpaGenericController<Ani>(Ani.class);
        EntityManager em = jpaAni.getEntityManager();
        BufferedWriter Escritura = null;
        
        try {
            consulta = "SELECT t FROM Ani t";
            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += ", Mpio m, Pais p ";
            }
            consulta += " WHERE 1 = 1 ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.aNINuip = :numdoc ";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                /*
                 consulta += " AND ((t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2"
                 + " AND t.pARId = :particula) "
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1)"
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido2 = :apellido2"
                 + " AND t.pARId = :particula)"
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2"
                 + " AND t.pARId = :particula)"
                 + " OR (t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2"
                 + " AND t.pARId = :particula))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.aNIApellido1 is null or t.aNIApellido1 = :apellido1)"
                        : " AND t.aNIApellido1 = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.pARId is null or t.pARId = :particula)"
                        : " AND t.pARId = :particula";
                consulta += datos[2].equals("") ? " AND (t.aNIApellido2 is null or t.aNIApellido2 = :apellido2)"
                        : " AND t.aNIApellido2 = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.aNINombre1 is null or t.aNINombre1 = :nombre1)"
                        : " AND t.aNINombre1 = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.aNINombre2 is null or t.aNINombre2 = :nombre2)"
                            : " AND t.aNINombre2 = :nombre2";
                } else {
                    consulta += " AND (t.aNINombre2 is null or t.aNINombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                /*
                 consulta += " AND ((t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2) "
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1)"
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido2 = :apellido2)"
                 + " OR (t.aNINombre1 = :nombre1"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2)"
                 + " OR (t.aNINombre2 = :nombre2"
                 + " AND t.aNIApellido1 = :apellido1"
                 + " AND t.aNIApellido2 = :apellido2))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.aNIApellido1 is null or t.aNIApellido1 = :apellido1)"
                        : " AND t.aNIApellido1 = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.aNIApellido2 is null or t.aNIApellido2 = :apellido2)"
                        : " AND t.aNIApellido2 = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.aNINombre1 is null or t.aNINombre1 = :nombre1)"
                        : " AND t.aNINombre1 = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.aNINombre2 is null or t.aNINombre2 = :nombre2)"
                            : " AND t.aNINombre2 = :nombre2";
                } else {
                    consulta += " AND (t.aNINombre2 is null or t.aNINombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND t.aNIFchNacimiento = :fechaNacimiento ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += " AND t.pais = p.codAni"
                        + " AND p.codPais =:paisNacimiento"
                        + " AND t.depto = :deptoNacimiento"
                        + " AND t.depto = m.depto.codDepto"
                        + " AND t.mpio = m.mpio "
                        + " AND m.codMpio = :mpioNacimiento"
                        + " AND (t.correg = :corregNacimiento"
                        + " OR t.correg IS NULL)";
            }
            //Incluir los parámetros de la consulta
            String datos[] = linea.split(";");
            String campos[] = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                query.setParameter("numdoc", Long.valueOf(datos[0]));
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("particula", buscarCodParticula(datos[1]));
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                    query.setParameter("paisNacimiento", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoNacimiento", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioNacimiento", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    query.setParameter("corregNacimiento", Short.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            Ani ani;
            List<Ani> aniLista = query.getResultList();
            if (aniLista != null) {
                ani = aniLista.isEmpty() == true ? null : aniLista.get(0);
            } else {
                ani = null;
            }

            //verificar si se hallaron resultados
            if (ani != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");

                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_ANI") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                        
                    if(!creado){
                        Logger.getLogger("Archivo creado: " +creado);
                    }
                    
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }

                lineaSalida = archivoConvenio.getTipoconsulta() + ";";
                lineaSalida += ani.getANINuip() != null ? ani.getANINuip() + ";" : ";";
                lineaSalida += ani.getANIApellido1() != null ? ani.getANIApellido1() + ";" : ";";
                lineaSalida += ani.getPARId() != null ? buscarDescParticula(ani.getPARId()) + ";" : ";";
                lineaSalida += ani.getANIApellido2() != null ? ani.getANIApellido2() + ";" : ";";
                lineaSalida += ani.getANINombre1() != null ? ani.getANINombre1() + ";" : ";";
                lineaSalida += ani.getANINombre2() != null ? ani.getANINombre2() + ";" : ";";
                lineaSalida += ani.getANISexo() != null ? buscarCodSexo(ani.getANISexo()) + ";" : ";";
                lineaSalida += ani.getaNIFchExpedicion() != null ? DateOperations.getFechaFormateada(ani.getaNIFchExpedicion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ani.getANIFchNacimiento() != null ? ";" + DateOperations.getFechaFormateada(ani.getANIFchNacimiento(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvLugNacimiento() != null) {
                    if (convenio.getConvLugNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        if (ani.getMpio() != null && ani.getDepto() != null && ani.getPais() != null) {
                            lineaSalida += buscarMpioAni(buscarCodPaisAni(Integer.valueOf(ani.getPais().toString())), Integer.valueOf(ani.getMpio().toString()), Short.valueOf(ani.getDepto().toString())) + "/";
                            lineaSalida += buscarDepto(Short.valueOf(ani.getDepto().toString())) + "/";
                            lineaSalida += buscarPaisAni(Integer.valueOf(ani.getPais().toString()));
                        }
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
                
                //Verificar el estado de la vigencia
                if (ani.getVIGId().toString().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1")) || ani.getVIGId().toString().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_0"))) {
                    cantVigentes = cantVigentes + 1;
                } else {
                    cantCancelados = cantCancelados + 1;
                }
            }

            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(Escritura != null){
                    Escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Consulta de datos en SIRC-TI
     *
     * @param linea Línea de datos para consultar
     * @return 
     */
    public Boolean consultaSircTI(String linea) {
        BufferedWriter Escritura = null; 
        String consulta;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        SircGenericController<SircTI> jpaSircTI = new SircGenericController<SircTI>(SircTI.class,
                new Oficina(convenio.getENTCTipoEntidad() + convenio.getENTCId()), archivoConvenio.getNombreArchivo());
        EntityManager em = jpaSircTI.getEntityManager();

        NumDocValidations n = new NumDocValidations(null);

        try {
            consulta = "SELECT t FROM SircTI t WHERE 1 = 1 ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.numDocIdentidad = :numdoc ";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                /*
                 consulta += " AND ((t.nombre1 = :nombre1"
                 + " AND t.nombre2 = :nombre2"
                 + " AND t.apellido1 = :apellido1"
                 + " AND t.apellido2 = :apellido2) "
                 + " OR (t.nombre1 = :nombre1"
                 + " AND t.nombre2 = :nombre2"
                 + " AND t.apellido1 = :apellido1)"
                 + " OR (t.nombre1 = :nombre1"
                 + " AND t.nombre2 = :nombre2"
                 + " AND t.apellido2 = :apellido2)"
                 + " OR (t.nombre1 = :nombre1"
                 + " AND t.apellido1 = :apellido1"
                 + " AND t.apellido2 = :apellido2)"
                 + " OR (t.nombre2 = :nombre2"
                 + " AND t.apellido1 = :apellido1"
                 + " AND t.apellido2 = :apellido2))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1 is null or t.apellido1 = :apellido1)"
                        : " AND t.apellido1 = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.apellido2 is null or t.apellido2 = :apellido2)"
                        : " AND t.apellido2 = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.nombre1 is null or t.nombre1 = :nombre1)"
                        : " AND t.nombre1 = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.nombre2 is null or t.nombre2 = :nombre2)"
                            : " AND t.nombre2 = :nombre2";
                } else {
                    consulta += " AND (t.nombre2 is null or t.nombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND t.fechaNacimiento = :fechaNacimiento ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += " AND t.paisNacimiento =:paisNacimiento"
                        + " AND t.deptoNacimiento = :deptoNacimiento"
                        + " AND t.mpioNacimiento = :mpioNacimiento"
                        + " AND (t.corregNacimiento = :corregNacimiento"
                        + " OR t.corregNacimiento IS NULL)";
            }
            //Incluir los parámetros de la consulta
            String datos[] = linea.split(";");
            String campos[] = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                if (n.validarNumDocClase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"), datos[0])) {
                    query.setParameter("numdoc", datos[0]);
                } else {
                    query.setParameter("numdoc", "0");
                }
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                    query.setParameter("paisNacimiento", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoNacimiento", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioNacimiento", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                    Mpio mpio = null;
                    if (pais != null) {
                        if (pais.getTieneDpto()) {
                            mpio = daoMpio.find("Mpio.findByCodLugar",
                                    new String[]{"pais", "depto", "codMpio"},
                                    Integer.valueOf(datos[totalCampos + i].substring(0, 5)),
                                    Short.valueOf(datos[totalCampos + i].substring(5, 7)),
                                    Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                            if (mpio != null) {
                                query.setParameter("mpioNacimiento", mpio.getMpio());
                            }
                        }
                    }
                    query.setParameter("corregNacimiento", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            SircTI sircTI;
            if (!query.getResultList().isEmpty()) {
                sircTI = (SircTI) query.getResultList().get(0);
            } else {
                sircTI = null;
            }

            //verificar si se hallaron resultados
            if (sircTI != null) {

                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_TI") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = archivoConvenio.getTipoconsulta() + ";";
                lineaSalida += sircTI.getNumDocIdentidad() != null ? sircTI.getNumDocIdentidad() + ";" : ";";
                lineaSalida += sircTI.getApellido1() != null ? sircTI.getApellido1() + ";" : ";";
                lineaSalida += sircTI.getApellido2() != null ? sircTI.getApellido2() + ";" : ";";
                lineaSalida += sircTI.getNombre1() != null ? sircTI.getNombre1() + ";" : ";";
                lineaSalida += sircTI.getNombre2() != null ? sircTI.getNombre2() + ";" : ";";
                lineaSalida += sircTI.getSexo() != null && !sircTI.getSexo().isEmpty() ? buscarCodSexo(sircTI.getSexo()) : "";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += sircTI.getFechaNacimiento() != null ? ";" + DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvLugNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircTI.getPaisNacimiento());
                        if (pais != null) {
                            if (pais.getTieneDpto()) {
                                lineaSalida += buscarMpioColombia(sircTI.getPaisNacimiento(), sircTI.getDeptoNacimiento(), sircTI.getMpioNacimiento()) + "/";
                            } else {
                                lineaSalida += sircTI.getMpioNacimiento() != null ? buscarMpio(sircTI.getMpioNacimiento()) + "/" : "/";
                            }
                        } else {
                            lineaSalida += sircTI.getMpioNacimiento() != null ? buscarMpio(sircTI.getMpioNacimiento()) + "/" : "/";
                        }
                        lineaSalida += sircTI.getDeptoNacimiento() != null ? buscarDepto(sircTI.getDeptoNacimiento()) + "/" : "/";
                        lineaSalida += sircTI.getPaisNacimiento() != null ? buscarPais(sircTI.getPaisNacimiento()) : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
            }

            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(Escritura != null){
                    Escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Consulta de datos en RCD
     *
     * @param linea Línea de datos para consultar
     * @return 
     */
    public Boolean consultaRCD(String linea) {
        String consulta;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        EntityManager em = jpaRcd.getEntityManager();
        BufferedWriter Escritura = null;
        NumDocValidations n = new NumDocValidations(null);

        try {
            consulta = "SELECT t FROM Rcd t WHERE t.claseDocIdentidadFallecido.claseDoc = :claseDoc ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.numDocIdentidadFallecido = :numdoc ";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                /*
                 consulta += " AND ((t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2"
                 + " AND t.particulaFallecido = :particula) "
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1)"
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido2Fallecido = :apellido2"
                 + " AND t.particulaFallecido = :particula)"
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2"
                 + " AND t.particulaFallecido = :particula)"
                 + " OR (t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2"
                 + " AND t.particulaFallecido = :particula))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1)"
                        : " AND t.apellido1Fallecido = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.particulaFallecido is null or t.particulaFallecido = :particula)"
                        : " AND t.particulaFallecido = :particula";
                consulta += datos[2].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2)"
                        : " AND t.apellido2Fallecido = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1)"
                        : " AND t.nombre1Fallecido = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)"
                            : " AND t.nombre2Fallecido = :nombre2";
                } else {
                    consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                /*
                 consulta += " AND ((t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2) "
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1)"
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido2Fallecido = :apellido2)"
                 + " OR (t.nombre1Fallecido = :nombre1"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2)"
                 + " OR (t.nombre2Fallecido = :nombre2"
                 + " AND t.apellido1Fallecido = :apellido1"
                 + " AND t.apellido2Fallecido = :apellido2))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1)"
                        : " AND t.apellido1Fallecido = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2)"
                        : " AND t.apellido2Fallecido = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1)"
                        : " AND t.nombre1Fallecido = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)"
                            : " AND t.nombre2Fallecido = :nombre2";
                } else {
                    consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                consulta += " AND t.fechaDefuncion = :fechaDefuncion ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                consulta += " AND t.paisDefuncion.codPais =:paisDefuncion"
                        + " AND t.deptoDefuncion.codDepto = :deptoDefuncion"
                        + " AND t.mpioDefuncion.codMpio = :mpioDefuncion"
                        + " AND (t.corregDefuncion.idCorreg = :corregDefuncion"
                        + " OR t.corregDefuncion IS NULL)";
            }
            //Incluir los parámetros de la consulta
            String datos[] = linea.split(";");
            String campos[] = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", this.archivoConvenio.getTipoconsulta());
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                query.setParameter("numdoc", n.completarNumDoc(this.archivoConvenio.getTipoconsulta(), datos[0]));
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("particula", buscarCodParticula(datos[1]).toString());
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                    query.setParameter("fechaDefuncion", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                    query.setParameter("paisDefuncion", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoDefuncion", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioDefuncion", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    query.setParameter("corregDefuncion", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            Rcd rcd;
            if (!query.getResultList().isEmpty()) {
                rcd = (Rcd) query.getResultList().get(0);
            } else {
                rcd = null;
            }

            //verificar si se hallaron resultados
            if (rcd != null) {

                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = archivoConvenio.getTipoconsulta() + ";";
                lineaSalida += rcd.getNumDocIdentidadFallecido() != null ? n.restaurarNumDoc(archivoConvenio.getTipoconsulta(), rcd.getNumDocIdentidadFallecido()) + ";" : ";";
                lineaSalida += rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() + ";" : ";";
                if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                    lineaSalida += rcd.getParticulaFallecido() != null ? buscarDescParticula(Integer.parseInt(rcd.getParticulaFallecido())) + ";" : ";";
                }
                lineaSalida += rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() + ";" : ";";
                lineaSalida += rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() + ";" : ";";
                lineaSalida += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() + ";" : ";";
                lineaSalida += rcd.getSexo() != null ? rcd.getSexo().getDescripcion() + ";" : ";";
                lineaSalida += rcd.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchDefuncion() != null) {
                    if (convenio.getConvFchDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += rcd.getFechaDefuncion() != null ? ";" + DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvLugDefuncion() != null) {
                    if (convenio.getConvLugDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        lineaSalida += rcd.getMpioDefuncion() != null ? rcd.getMpioDefuncion().getDescripcion() + "/" : "/";
                        lineaSalida += rcd.getDeptoDefuncion() != null ? rcd.getDeptoDefuncion().getDescripcion() + "/" : "/";
                        lineaSalida += rcd.getPaisDefuncion() != null ? rcd.getPaisDefuncion().getDescripcion() : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
                return true;

            }

            //si no se encontró el registro hace la búsqueda en SircRcd
            SircGenericController<SircRCD> jpaSircRCD = new SircGenericController<SircRCD>(SircRCD.class,
                    new Oficina(convenio.getENTCTipoEntidad() + convenio.getENTCId()), archivoConvenio.getNombreArchivo());
            em = jpaSircRCD.getEntityManager();
            consulta = "SELECT t FROM SircRCD t WHERE t.claseDocIdentidadFallecido = :claseDoc ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.numDocIdentidadFallecido = :numdoc ";
            }

            /*
             consulta += " AND ((t.nombre1Fallecido = :nombre1"
             + " AND t.nombre2Fallecido = :nombre2"
             + " AND t.apellido1Fallecido = :apellido1"
             + " AND t.apellido2Fallecido = :apellido2) "
             + " OR (t.nombre1Fallecido = :nombre1"
             + " AND t.nombre2Fallecido = :nombre2"
             + " AND t.apellido1Fallecido = :apellido1)"
             + " OR (t.nombre1Fallecido = :nombre1"
             + " AND t.nombre2Fallecido = :nombre2"
             + " AND t.apellido2Fallecido = :apellido2)"
             + " OR (t.nombre1Fallecido = :nombre1"
             + " AND t.apellido1Fallecido = :apellido1"
             + " AND t.apellido2Fallecido = :apellido2)"
             + " OR (t.nombre2Fallecido = :nombre2"
             + " AND t.apellido1Fallecido = :apellido1"
             + " AND t.apellido2Fallecido = :apellido2))";
             */
            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1)"
                        : " AND t.apellido1Fallecido = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2)"
                        : " AND t.apellido2Fallecido = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1)"
                        : " AND t.nombre1Fallecido = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)"
                            : " AND t.nombre2Fallecido = :nombre2";
                } else {
                    consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1Fallecido is null or t.apellido1Fallecido = :apellido1)"
                        : " AND t.apellido1Fallecido = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.apellido2Fallecido is null or t.apellido2Fallecido = :apellido2)"
                        : " AND t.apellido2Fallecido = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.nombre1Fallecido is null or t.nombre1Fallecido = :nombre1)"
                        : " AND t.nombre1Fallecido = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)"
                            : " AND t.nombre2Fallecido = :nombre2";
                } else {
                    consulta += " AND (t.nombre2Fallecido is null or t.nombre2Fallecido = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                consulta += " AND t.fechaDefuncion = :fechaDefuncion ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                consulta += " AND t.paisDefuncion =:paisDefuncion"
                        + " AND t.deptoDefuncion = :deptoDefuncion"
                        + " AND t.mpioDefuncion = :mpioDefuncion"
                        + " AND (t.corregDefuncion = :corregDefuncion"
                        + " OR t.corregDefuncion IS NULL)";
            }
            //Incluir los parámetros de la consulta
            datos = linea.split(";");
            campos = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", this.archivoConvenio.getTipoconsulta());
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                query.setParameter("numdoc", n.completarNumDoc(this.archivoConvenio.getTipoconsulta(), datos[0]));
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }

            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
                    query.setParameter("fechaDefuncion", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
                    query.setParameter("paisDefuncion", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoDefuncion", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioDefuncion", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                    Mpio mpio = null;
                    if (pais != null) {
                        if (pais.getTieneDpto()) {
                            mpio = daoMpio.find("Mpio.findByCodLugar",
                                    new String[]{"pais", "depto", "codMpio"},
                                    Integer.valueOf(datos[totalCampos + i].substring(0, 5)),
                                    Short.valueOf(datos[totalCampos + i].substring(5, 7)),
                                    Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                            if (mpio != null) {
                                query.setParameter("mpioDefuncion", mpio.getMpio());
                            }
                        }
                    }
                    query.setParameter("corregDefuncion", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            SircRCD sircRCD;
            if (!query.getResultList().isEmpty()) {
                sircRCD = (SircRCD) query.getResultList().get(0);
            } else {
                sircRCD = null;
            }

            //verificar si se hallaron resultados
            if (sircRCD != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = archivoConvenio.getTipoconsulta() + ";";
                lineaSalida += sircRCD.getNumDocIdentidadFallecido() != null ? n.restaurarNumDoc(archivoConvenio.getTipoconsulta(), sircRCD.getNumDocIdentidadFallecido()) + ";" : ";";
                lineaSalida += sircRCD.getApellido1Fallecido() != null ? sircRCD.getApellido1Fallecido() + ";" : ";";
                if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                    lineaSalida += ";";
                }
                lineaSalida += sircRCD.getApellido2Fallecido() != null ? sircRCD.getApellido2Fallecido() + ";" : ";";
                lineaSalida += sircRCD.getNombre1Fallecido() != null ? sircRCD.getNombre1Fallecido() + ";" : ";";
                lineaSalida += sircRCD.getNombre2Fallecido() != null ? sircRCD.getNombre2Fallecido() + ";" : ";";
                lineaSalida += sircRCD.getSexo() != null ? buscarCodSexo(sircRCD.getSexo()) + ";" : ";";
                lineaSalida += sircRCD.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(sircRCD.getFechaInscripcion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchDefuncion() != null) {
                    if (convenio.getConvFchDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += sircRCD.getFechaDefuncion() != null ? ";" + DateOperations.getFechaFormateada(sircRCD.getFechaDefuncion(), "yyyy-MM-dd") : ";";
                    }
                }

                if (convenio.getConvLugDefuncion() != null) {
                    if (convenio.getConvLugDefuncion().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCD.getPaisDefuncion());
                        if (pais != null) {
                            if (pais.getTieneDpto()) {
                                lineaSalida += buscarMpioColombia(sircRCD.getPaisDefuncion(), sircRCD.getDeptoDefuncion(), sircRCD.getMpioDefuncion()) + "/";
                            } else {
                                lineaSalida += sircRCD.getMpioDefuncion() != null ? buscarMpio(sircRCD.getMpioDefuncion()) + "/" : "/";
                            }
                        } else {
                            lineaSalida += sircRCD.getMpioDefuncion() != null ? buscarMpio(sircRCD.getMpioDefuncion()) + "/" : "/";
                        }
                        lineaSalida += sircRCD.getDeptoDefuncion() != null ? buscarDepto(sircRCD.getDeptoDefuncion()) + "/" : "/";
                        lineaSalida += sircRCD.getPaisDefuncion() != null ? buscarPais(sircRCD.getPaisDefuncion()) : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
            }
            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(Escritura != null){
                    Escritura.close();
                }
            }catch(Exception ex){
                
            }
        }

    }

    /**
     * Consulta de datos en RCN
     *
     * @param linea Línea de datos para consultar
     * @return 
     */
    public Boolean consultaRCN(String linea) {
        String consulta;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();
        BufferedWriter Escritura = null;

        NumDocValidations n = new NumDocValidations(null);

        try {
            if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                consulta = "SELECT t FROM Rcn t WHERE t.claseDocIdentidadInscrito.claseDoc = :claseDoc ";
            } else {
                consulta = "SELECT t FROM Rcn t WHERE (t.claseDocIdentidadInscrito.claseDoc <> :claseDoc OR t.claseDocIdentidadInscrito IS NULL)";
            }

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.numeroDocIdentidadInscrito = :numdoc ";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                /*
                 consulta += " AND ((t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2"
                 + " AND t.particulaInscrito = :particula) "
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1)"
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.segundoApellidoInscrito = :apellido2"
                 + " AND t.particulaInscrito = :particula)"
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2"
                 + " AND t.particulaInscrito = :particula)"
                 + " OR (t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2"
                 + " AND t.particulaInscrito = :particula))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.primerApellidoInscrito is null or t.primerApellidoInscrito = :apellido1)"
                        : " AND t.primerApellidoInscrito = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.particulaInscrito is null or t.particulaInscrito = :particula)"
                        : " AND t.particulaInscrito = :particula";
                consulta += datos[2].equals("") ? " AND (t.segundoApellidoInscrito is null or t.segundoApellidoInscrito = :apellido2)"
                        : " AND t.segundoApellidoInscrito = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.primerNombreInscrito is null or t.primerNombreInscrito = :nombre1)"
                        : " AND t.primerNombreInscrito = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.segundoNombreInscrito is null or t.segundoNombreInscrito = :nombre2)"
                            : " AND t.segundoNombreInscrito = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreInscrito is null or t.segundoNombreInscrito = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                /*
                 consulta += " AND ((t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2) "
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1)"
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.segundoNombreInscrito = :nombre2"
                 + " AND t.segundoApellidoInscrito = :apellido2)"
                 + " OR (t.primerNombreInscrito = :nombre1"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2)"
                 + " OR (t.segundoNombreInscrito = :nombre2"
                 + " AND t.primerApellidoInscrito = :apellido1"
                 + " AND t.segundoApellidoInscrito = :apellido2))";
                 */
                String datos[] = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.primerApellidoInscrito is null or t.primerApellidoInscrito = :apellido1)"
                        : " AND t.primerApellidoInscrito = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.segundoApellidoInscrito is null or t.segundoApellidoInscrito = :apellido2)"
                        : " AND t.segundoApellidoInscrito = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.primerNombreInscrito is null or t.primerNombreInscrito = :nombre1)"
                        : " AND t.primerNombreInscrito = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.segundoNombreInscrito is null or t.segundoNombreInscrito = :nombre2)"
                            : " AND t.segundoNombreInscrito = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreInscrito is null or t.segundoNombreInscrito = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND t.fechaNacimientoInscrito = :fechaNacimiento ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += " AND t.paisNacimientoInscrito.codPais =:paisNacimiento"
                        + " AND t.deptoNacimientoInscrito.codDepto = :deptoNacimiento"
                        + " AND t.mpioNacimientoInscrito.codMpio = :mpioNacimiento"
                        + " AND (t.corregNacimientoInscrito.idCorreg = :corregNacimiento"
                        + " OR t.corregNacimientoInscrito IS NULL)";
            }
            //Incluir los parámetros de la consulta
            String datos[] = linea.split(";");
            String campos[] = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    query.setParameter("numdoc", n.completarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), datos[0]));
                } else {
                    query.setParameter("numdoc", datos[0]);
                }
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("particula", buscarCodParticula(datos[1]).toString());
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                    query.setParameter("paisNacimiento", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoNacimiento", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioNacimiento", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    query.setParameter("corregNacimiento", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            Rcn rcn;
            if (!query.getResultList().isEmpty()) {
                rcn = (Rcn) query.getResultList().get(0);
            } else {
                rcn = null;
            }

            //verificar si se hallaron resultados
            if (rcn != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() + ";": ";";
                lineaSalida += rcn.getNumeroDocIdentidadInscrito() != null ? n.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "", rcn.getNumeroDocIdentidadInscrito()) + ";" : ";";
                lineaSalida += rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() + ";" : ";";
                if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                    lineaSalida += rcn.getParticulaInscrito() != null ? buscarDescParticula(Integer.parseInt(rcn.getParticulaInscrito())) + ";" : ";";
                }
                lineaSalida += rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() + ";" : ";";
                lineaSalida += rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() + ";" : ";";
                lineaSalida += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() + ";" : ";";
                lineaSalida += rcn.getSexo() != null ? rcn.getSexo().getDescripcion() + ";" : ";";
                lineaSalida += rcn.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += rcn.getFechaNacimientoInscrito() != null ? ";" + DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvLugNacimiento() != null) {
                    if (convenio.getConvLugNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        lineaSalida += rcn.getMpioNacimientoInscrito() != null ? rcn.getMpioNacimientoInscrito().getDescripcion() + "/" : "/";
                        lineaSalida += rcn.getDeptoNacimientoInscrito() != null ? rcn.getDeptoNacimientoInscrito().getDescripcion() + "/" : "/";
                        lineaSalida += rcn.getPaisNacimientoInscrito() != null ? rcn.getPaisNacimientoInscrito().getDescripcion() : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");

                return true;
            }

            //si no se encontró el registro hace la búsqueda en SircNuip
            SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class,
                    new Oficina(convenio.getENTCTipoEntidad() + convenio.getENTCId()), archivoConvenio.getNombreArchivo());
            em = jpaSircRCNNuip.getEntityManager();
            if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                consulta = "SELECT t FROM SircRCNNuip t WHERE t.claseDoc = :claseDoc ";
            } else {
                consulta = "SELECT t FROM SircRCNNuip t WHERE (t.claseDoc <> :claseDoc OR t.claseDoc IS NULL) ";
            }

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.nUIPNumerico = :numdoc ";
            }

            /*
             consulta += " AND ((t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2) "
             + " OR (t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1)"
             + " OR (t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido2 = :apellido2)"
             + " OR (t.nombre1 = :nombre1"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2)"
             + " OR (t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2))";
             */
            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1 is null or t.apellido1 = :apellido1)"
                        : " AND t.apellido1 = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.apellido2 is null or t.apellido2 = :apellido2)"
                        : " AND t.apellido2 = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.nombre1 is null or t.nombre1 = :nombre1)"
                        : " AND t.nombre1 = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.nombre2 is null or t.nombre2 = :nombre2)"
                            : " AND t.nombre2 = :nombre2";
                } else {
                    consulta += " AND (t.nombre2 is null or t.nombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1 is null or t.apellido1 = :apellido1)"
                        : " AND t.apellido1 = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.apellido2 is null or t.apellido2 = :apellido2)"
                        : " AND t.apellido2 = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.nombre1 is null or t.nombre1 = :nombre1)"
                        : " AND t.nombre1 = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.nombre2 is null or t.nombre2 = :nombre2)"
                            : " AND t.nombre2 = :nombre2";
                } else {
                    consulta += " AND (t.nombre2 is null or t.nombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND t.fechaNacimiento = :fechaNacimiento ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += " AND t.paisNacimiento =:paisNacimiento"
                        + " AND t.deptoNacimiento = :deptoNacimiento"
                        + " AND t.mpioNacimiento = :mpioNacimiento"
                        + " AND (t.corregNacimiento = :corregNacimiento"
                        + " OR t.corregNacimiento IS NULL)";
            }
            //Incluir los parámetros de la consulta
            datos = linea.split(";");
            campos = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    query.setParameter("numdoc", n.completarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), datos[0]));
                } else {
                    query.setParameter("numdoc", datos[0]);
                }
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                    query.setParameter("paisNacimiento", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoNacimiento", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioNacimiento", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                    Mpio mpio = null;
                    if (pais != null) {
                        if (pais.getTieneDpto()) {
                            mpio = daoMpio.find("Mpio.findByCodLugar",
                                    new String[]{"pais", "depto", "codMpio"},
                                    Integer.valueOf(datos[totalCampos + i].substring(0, 5)),
                                    Short.valueOf(datos[totalCampos + i].substring(5, 7)),
                                    Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                            if (mpio != null) {
                                query.setParameter("mpioNacimiento", mpio.getMpio());
                            }
                        }
                    }
                    query.setParameter("corregNacimiento", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            SircRCNNuip sircRCNNuip;
            if (!query.getResultList().isEmpty()) {
                sircRCNNuip = (SircRCNNuip) query.getResultList().get(0);
            } else {
                sircRCNNuip = null;
            }

            //verificar si se hallaron resultados
            if (sircRCNNuip != null) {
                Escritura = null;
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = sircRCNNuip.getClaseDoc() != null ? sircRCNNuip.getClaseDoc() + ";" : ";";
                lineaSalida += sircRCNNuip.getNUIPNumerico() != null ? n.restaurarNumDoc(sircRCNNuip.getClaseDoc(), sircRCNNuip.getNUIPNumerico()) + ";" : ";";
                lineaSalida += sircRCNNuip.getApellido1() != null ? sircRCNNuip.getApellido1() + ";" : ";";
                if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                    lineaSalida += ";";
                }
                lineaSalida += sircRCNNuip.getApellido2() != null ? sircRCNNuip.getApellido2() + ";" : ";";
                lineaSalida += sircRCNNuip.getNombre1() != null ? sircRCNNuip.getNombre1() + ";" : ";";
                lineaSalida += sircRCNNuip.getNombre2() != null ? sircRCNNuip.getNombre2() + ";" : ";";
                lineaSalida += sircRCNNuip.getSexo() != null && !sircRCNNuip.getSexo().isEmpty() ? buscarCodSexo(sircRCNNuip.getSexo()) + ";" : ";";
                lineaSalida += sircRCNNuip.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += sircRCNNuip.getFechaNacimiento() != null ? ";" + DateOperations.getFechaFormateada(sircRCNNuip.getFechaNacimiento(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvLugNacimiento() != null) {
                    if (convenio.getConvLugNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNuip.getPaisNacimiento());
                        if (pais != null) {
                            if (pais.getTieneDpto()) {
                                lineaSalida += buscarMpioColombia(sircRCNNuip.getPaisNacimiento(), sircRCNNuip.getDeptoNacimiento(), sircRCNNuip.getMpioNacimiento()) + "/";
                            } else {
                                lineaSalida += sircRCNNuip.getMpioNacimiento() != null ? buscarMpio(sircRCNNuip.getMpioNacimiento()) + "/" : "/";
                            }
                        } else {
                            lineaSalida += sircRCNNuip.getMpioNacimiento() != null ? buscarMpio(sircRCNNuip.getMpioNacimiento()) + "/" : "/";
                        }
                        lineaSalida += sircRCNNuip.getDeptoNacimiento() != null ? buscarDepto(sircRCNNuip.getDeptoNacimiento()) + "/" : "/";
                        lineaSalida += sircRCNNuip.getPaisNacimiento() != null ? buscarPais(sircRCNNuip.getPaisNacimiento()) : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
                Escritura.close();
                return true;
            }

            //si no se encontró el registro hace la búsqueda en SircNip
            SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class,
                    new Oficina(convenio.getENTCTipoEntidad() + convenio.getENTCId()), archivoConvenio.getNombreArchivo());
            em = jpaSircRCNNip.getEntityManager();
            if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                consulta = "SELECT t FROM SircRCNNip t WHERE t.claseDoc = :claseDoc ";
            } else {
                consulta = "SELECT t FROM SircRCNNip t WHERE (t.claseDoc <> :claseDoc OR  t.claseDoc IS NULL) ";
            }

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND t.nip = :numdoc ";
            }

            /*
             consulta += " AND ((t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2) "
             + " OR (t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1)"
             + " OR (t.nombre1 = :nombre1"
             + " AND t.nombre2 = :nombre2"
             + " AND t.apellido2 = :apellido2)"
             + " OR (t.nombre1 = :nombre1"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2)"
             + " OR (t.nombre2 = :nombre2"
             + " AND t.apellido1 = :apellido1"
             + " AND t.apellido2 = :apellido2))";
             */
            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1 is null or t.apellido1 = :apellido1)"
                        : " AND t.apellido1 = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.apellido2 is null or t.apellido2 = :apellido2)"
                        : " AND t.apellido2 = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.nombre1 is null or t.nombre1 = :nombre1)"
                        : " AND t.nombre1 = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.nombre2 is null or t.nombre2 = :nombre2)"
                            : " AND t.nombre2 = :nombre2";
                } else {
                    consulta += " AND (t.nombre2 is null or t.nombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                datos = linea.split(";");
                consulta += datos[0].equals("") ? " AND (t.apellido1 is null or t.apellido1 = :apellido1)"
                        : " AND t.apellido1 = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.apellido2 is null or t.apellido2 = :apellido2)"
                        : " AND t.apellido2 = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.nombre1 is null or t.nombre1 = :nombre1)"
                        : " AND t.nombre1 = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.nombre2 is null or t.nombre2 = :nombre2)"
                            : " AND t.nombre2 = :nombre2";
                } else {
                    consulta += " AND (t.nombre2 is null or t.nombre2 = :nombre2)";
                }
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND t.fechaNacimiento = :fechaNacimiento ";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                consulta += " AND t.paisNacimiento =:paisNacimiento"
                        + " AND t.deptoNacimiento = :deptoNacimiento"
                        + " AND t.mpioNacimiento = :mpioNacimiento"
                        + " AND (t.corregNacimiento = :corregNacimiento"
                        + " OR t.corregNacimiento IS NULL)";
            }
            //Incluir los parámetros de la consulta
            datos = linea.split(";");
            campos = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                if (this.archivoConvenio.getTipoconsulta().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                    query.setParameter("numdoc", n.completarNumDoc(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"), datos[0]));
                } else {
                    query.setParameter("numdoc", datos[0]);
                }
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }

            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
                if (campos[i].equals(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
                    query.setParameter("paisNacimiento", Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    query.setParameter("deptoNacimiento", Short.valueOf(datos[totalCampos + i].substring(5, 7)));
                    query.setParameter("mpioNacimiento", Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                    JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                    Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.valueOf(datos[totalCampos + i].substring(0, 5)));
                    JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                    Mpio mpio = null;
                    if (pais != null) {
                        if (pais.getTieneDpto()) {
                            mpio = daoMpio.find("Mpio.findByCodLugar",
                                    new String[]{"pais", "depto", "codMpio"},
                                    Integer.valueOf(datos[totalCampos + i].substring(0, 5)),
                                    Short.valueOf(datos[totalCampos + i].substring(5, 7)),
                                    Integer.valueOf(datos[totalCampos + i].substring(7, 13)));
                            if (mpio != null) {
                                query.setParameter("mpioNacimiento", mpio.getCodMpio());
                            }
                        }
                    }
                    query.setParameter("corregNacimiento", Integer.valueOf(datos[totalCampos + i].substring(13, 18)));
                }
            }

            SircRCNNip sircRCNNip;
            if (!query.getResultList().isEmpty()) {
                sircRCNNip = (SircRCNNip) query.getResultList().get(0);
            } else {
                sircRCNNip = null;
            }

            //verificar si se hallaron resultados
            if (sircRCNNip != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }
                    
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = sircRCNNip.getClaseDoc() != null ? sircRCNNip.getClaseDoc() + ";" : ";";
                lineaSalida += sircRCNNip.getNip() != null ? n.restaurarNumDoc(sircRCNNip.getClaseDoc(), sircRCNNip.getNip()) + ";" : ";";
                lineaSalida += sircRCNNip.getApellido1() != null ? sircRCNNip.getApellido1() + ";" : ";";
                if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                    lineaSalida += ";";
                }
                lineaSalida += sircRCNNip.getApellido2() != null ? sircRCNNip.getApellido2() + ";" : ";";
                lineaSalida += sircRCNNip.getNombre1() != null ? sircRCNNip.getNombre1() + ";" : ";";
                lineaSalida += sircRCNNip.getNombre2() != null ? sircRCNNip.getNombre2() + ";" : ";";
                lineaSalida += sircRCNNip.getSexo() != null && !sircRCNNip.getSexo().isEmpty() ? buscarCodSexo(sircRCNNip.getSexo()) + ";" : ";";
                lineaSalida += sircRCNNip.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), "yyyy-MM-dd") : "";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += sircRCNNip.getFechaNacimiento() != null ? ";" + DateOperations.getFechaFormateada(sircRCNNip.getFechaNacimiento(), "yyyy-MM-dd") : ";";
                    }
                }
                if (convenio.getConvLugNacimiento() != null) {
                    if (convenio.getConvLugNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += ";";
                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircRCNNip.getPaisNacimiento());
                        if (pais != null) {
                            if (pais.getTieneDpto()) {
                                lineaSalida += buscarMpioColombia(sircRCNNip.getPaisNacimiento(), sircRCNNip.getDeptoNacimiento(), sircRCNNip.getMpioNacimiento()) + "/";
                            } else {
                                lineaSalida += sircRCNNip.getMpioNacimiento() != null ? buscarMpio(sircRCNNip.getMpioNacimiento()) + "/" : "/";
                            }
                        } else {
                            lineaSalida += sircRCNNip.getMpioNacimiento() != null ? buscarMpio(sircRCNNip.getMpioNacimiento()) + "/" : "/";
                        }
                        lineaSalida += sircRCNNip.getDeptoNacimiento() != null ? buscarDepto(sircRCNNip.getDeptoNacimiento()) + "/" : "/";
                        lineaSalida += sircRCNNip.getPaisNacimiento() != null ? buscarPais(sircRCNNip.getPaisNacimiento()) : "";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
            }
            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(Escritura != null){
                    Escritura.close();
                }
            }catch (Exception ex){
                
            }
        }

    }

    /**
     * Consulta de datos en RCM
     *
     * @param linea Línea de datos para consultar
     * @return 
     */
    public Boolean consultaRCM(String linea) {
        String consulta;
        Query query;
        Integer totalCampos = 0;
        String lineaSalida;
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        EntityManager em = jpaRcm.getEntityManager();
        BufferedWriter Escritura = null;
        NumDocValidations n = new NumDocValidations(null);

        try {
            consulta = "SELECT t FROM Rcm t WHERE (t.claseDocContrayente.claseDoc = :claseDoc "
                    + " OR t.claseDocDeLaContrayente.claseDoc = :claseDoc) ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND (t.numDocContrayente = :numdoc "
                        + " OR t.numDocDeLaContrayente = :numdoc) ";
            }
            /*
             consulta += " AND (((t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2) "
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1)"
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.segundoApellidoContrayente = :apellido2)"
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2)"
             + " OR (t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2))"
             + " OR "
             + "     ((t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2) "
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1)"
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)"
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)"
             + " OR (t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)))";
             */
            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                String datos[] = linea.split(";");
                consulta += " AND ((";
                consulta += datos[0].equals("") ? " (t.primerApellidoContrayente is null or t.primerApellidoContrayente = :apellido1)"
                        : "  t.primerApellidoContrayente = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.segundoApellidoContrayente is null or t.segundoApellidoContrayente = :apellido2)"
                        : " AND t.segundoApellidoContrayente = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.primerNombreContrayente is null or t.primerNombreContrayente = :nombre1)"
                        : " AND t.primerNombreContrayente = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)"
                            : " AND t.segundoNombreContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)";
                }
                consulta += ") OR (";
                consulta += datos[0].equals("") ? " (t.primerApellidoDeLaContrayente is null or t.primerApellidoDeLaContrayente = :apellido1)"
                        : "  t.primerApellidoDeLaContrayente = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.segundoApellidoDeLaContrayente is null or t.segundoApellidoDeLaContrayente = :apellido2)"
                        : " AND t.segundoApellidoDeLaContrayente = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.primerNombreDeLaContrayente is null or t.primerNombreDeLaContrayente = :nombre1)"
                        : " AND t.primerNombreDeLaContrayente = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)"
                            : " AND t.segundoNombreDeLaContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)";
                }
                consulta += "))";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                String datos[] = linea.split(";");
                consulta += " AND ((";
                consulta += datos[0].equals("") ? " (t.primerApellidoContrayente is null or t.primerApellidoContrayente = :apellido1)"
                        : "  t.primerApellidoContrayente = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.segundoApellidoContrayente is null or t.segundoApellidoContrayente = :apellido2)"
                        : " AND t.segundoApellidoContrayente = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.primerNombreContrayente is null or t.primerNombreContrayente = :nombre1)"
                        : " AND t.primerNombreContrayente = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)"
                            : " AND t.segundoNombreContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)";
                }
                consulta += ") OR (";
                consulta += datos[0].equals("") ? " (t.primerApellidoDeLaContrayente is null or t.primerApellidoDeLaContrayente = :apellido1)"
                        : "  t.primerApellidoDeLaContrayente = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.segundoApellidoDeLaContrayente is null or t.segundoApellidoDeLaContrayente = :apellido2)"
                        : " AND t.segundoApellidoDeLaContrayente = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.primerNombreDeLaContrayente is null or t.primerNombreDeLaContrayente = :nombre1)"
                        : " AND t.primerNombreDeLaContrayente = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)"
                            : " AND t.segundoNombreDeLaContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)";
                }
                consulta += "))";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND (t.fechaNacElContrayente = :fechaNacimiento "
                        + "OR t.fechaNacLaContrayente = :fechaNacimiento) ";
            }

            //Incluir los parámetros de la consulta
            String datos[] = linea.split(";");
            String campos[] = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", this.archivoConvenio.getTipoconsulta());
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                query.setParameter("numdoc", n.completarNumDoc(this.archivoConvenio.getTipoconsulta(), datos[0]));
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }

            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
            }

            Rcm rcm;

            if (!query.getResultList().isEmpty()) {
                rcm = (Rcm) query.getResultList().get(0);
            } else {
                rcm = null;
            }

            //verificar si se hallaron resultados
            if (rcm != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }                   
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = rcm.getClaseDocContrayente() != null ? rcm.getClaseDocContrayente().getClaseDoc() + ";" : ";";
                lineaSalida += rcm.getNumDocContrayente() != null ? n.restaurarNumDoc(rcm.getClaseDocContrayente() != null ? rcm.getClaseDocContrayente().getClaseDoc().trim() : null, rcm.getNumDocContrayente()) : "";
                lineaSalida += rcm.getPrimerApellidoContrayente() != null ? ";" + rcm.getPrimerApellidoContrayente() : ";";
                lineaSalida += rcm.getSegundoApellidoContrayente() != null ? ";" + rcm.getSegundoApellidoContrayente() : ";";
                lineaSalida += rcm.getPrimerNombreContrayente() != null ? ";" + rcm.getPrimerNombreContrayente() : ";";
                lineaSalida += rcm.getSegundoNombreContrayente() != null ? ";" + rcm.getSegundoNombreContrayente() : ";";
                lineaSalida += rcm.getClaseDocDeLaContrayente() != null ? ";" + rcm.getClaseDocDeLaContrayente().getClaseDoc() + ";" : ";;";
                lineaSalida += rcm.getNumDocDeLaContrayente() != null ? n.restaurarNumDoc(rcm.getClaseDocDeLaContrayente() != null ? rcm.getClaseDocDeLaContrayente().getClaseDoc().trim() : null, rcm.getNumDocDeLaContrayente()) : "";
                lineaSalida += rcm.getPrimerApellidoDeLaContrayente() != null ? ";" + rcm.getPrimerApellidoDeLaContrayente() : ";";
                lineaSalida += rcm.getSegundoApellidoDeLaContrayente() != null ? ";" + rcm.getSegundoApellidoDeLaContrayente() : ";";
                lineaSalida += rcm.getPrimerNombreDeLaContrayente() != null ? ";" + rcm.getPrimerNombreDeLaContrayente() : ";";
                lineaSalida += rcm.getSegundoNombreDeLaContrayente() != null ? ";" + rcm.getSegundoNombreDeLaContrayente() : ";";
                lineaSalida += rcm.getFechaInscripcion() != null ? ";" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyy-MM-dd") : ";";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += rcm.getFechaNacElContrayente() != null ? ";" + DateOperations.getFechaFormateada(rcm.getFechaNacElContrayente(), "yyyy-MM-dd") : "/";
                        lineaSalida += rcm.getFechaNacLaContrayente() != null ? "/" + DateOperations.getFechaFormateada(rcm.getFechaNacLaContrayente(), "yyyy-MM-dd") : "/";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
                return true;
            }

            //si no se encontró el registro hace la búsqueda en SircRcm
            SircGenericController<SircRCM> jpaSircRCM = new SircGenericController<SircRCM>(SircRCM.class,
                    new Oficina(convenio.getENTCTipoEntidad() + convenio.getENTCId()), archivoConvenio.getNombreArchivo());
            em = jpaSircRCM.getEntityManager();
            consulta = "SELECT t FROM SircRCM t WHERE (t.claseDocContrayente = :claseDoc "
                    + " OR t.claseDocDeLaContrayente = :claseDoc) ";

            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                consulta += " AND (t.numDocContrayente = :numdoc "
                        + " OR t.numDocDeLaContrayente = :numdoc) ";
            }
            /*
             consulta += " AND (((t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2) "
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1)"
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.segundoNombreContrayente = :nombre2"
             + " AND t.segundoApellidoContrayente = :apellido2)"
             + " OR (t.primerNombreContrayente = :nombre1"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2)"
             + " OR (t.segundoNombreContrayente = :nombre2"
             + " AND t.primerApellidoContrayente = :apellido1"
             + " AND t.segundoApellidoContrayente = :apellido2))"
             + " OR "
             + "     ((t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2) "
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1)"
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)"
             + " OR (t.primerNombreDeLaContrayente = :nombre1"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)"
             + " OR (t.segundoNombreDeLaContrayente = :nombre2"
             + " AND t.primerApellidoDeLaContrayente = :apellido1"
             + " AND t.segundoApellidoDeLaContrayente = :apellido2)))";
             */

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                datos = linea.split(";");
                consulta += " AND ((";
                consulta += datos[0].equals("") ? " (t.primerApellidoContrayente is null or t.primerApellidoContrayente = :apellido1)"
                        : "  t.primerApellidoContrayente = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.segundoApellidoContrayente is null or t.segundoApellidoContrayente = :apellido2)"
                        : " AND t.segundoApellidoContrayente = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.primerNombreContrayente is null or t.primerNombreContrayente = :nombre1)"
                        : " AND t.primerNombreContrayente = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)"
                            : " AND t.segundoNombreContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)";
                }
                consulta += ") OR (";
                consulta += datos[0].equals("") ? " (t.primerApellidoDeLaContrayente is null or t.primerApellidoDeLaContrayente = :apellido1)"
                        : "  t.primerApellidoDeLaContrayente = :apellido1";
                consulta += datos[2].equals("") ? " AND (t.segundoApellidoDeLaContrayente is null or t.segundoApellidoDeLaContrayente = :apellido2)"
                        : " AND t.segundoApellidoDeLaContrayente = :apellido2";
                consulta += datos[3].equals("") ? " AND (t.primerNombreDeLaContrayente is null or t.primerNombreDeLaContrayente = :nombre1)"
                        : " AND t.primerNombreDeLaContrayente = :nombre1";
                if (datos.length >= 5) {
                    consulta += datos[4].equals("") ? " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)"
                            : " AND t.segundoNombreDeLaContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)";
                }
                consulta += "))";
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                datos = linea.split(";");
                consulta += " AND ((";
                consulta += datos[0].equals("") ? " (t.primerApellidoContrayente is null or t.primerApellidoContrayente = :apellido1)"
                        : "  t.primerApellidoContrayente = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.segundoApellidoContrayente is null or t.segundoApellidoContrayente = :apellido2)"
                        : " AND t.segundoApellidoContrayente = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.primerNombreContrayente is null or t.primerNombreContrayente = :nombre1)"
                        : " AND t.primerNombreContrayente = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)"
                            : " AND t.segundoNombreContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreContrayente is null or t.segundoNombreContrayente = :nombre2)";
                }
                consulta += ") OR (";
                consulta += datos[0].equals("") ? " (t.primerApellidoDeLaContrayente is null or t.primerApellidoDeLaContrayente = :apellido1)"
                        : "  t.primerApellidoDeLaContrayente = :apellido1";
                consulta += datos[1].equals("") ? " AND (t.segundoApellidoDeLaContrayente is null or t.segundoApellidoDeLaContrayente = :apellido2)"
                        : " AND t.segundoApellidoDeLaContrayente = :apellido2";
                consulta += datos[2].equals("") ? " AND (t.primerNombreDeLaContrayente is null or t.primerNombreDeLaContrayente = :nombre1)"
                        : " AND t.primerNombreDeLaContrayente = :nombre1";
                if (datos.length >= 4) {
                    consulta += datos[3].equals("") ? " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)"
                            : " AND t.segundoNombreDeLaContrayente = :nombre2";
                } else {
                    consulta += " AND (t.segundoNombreDeLaContrayente is null or t.segundoNombreDeLaContrayente = :nombre2)";
                }
                consulta += "))";
            }

            if (archivoConvenio.getCamposAdicionales().contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                consulta += " AND (t.fechaNacimientoElContrayente = :fechaNacimiento "
                        + "OR t.fechaNacimientoLaContrayente = :fechaNacimiento) ";
            }

            //Incluir los parámetros de la consulta
            datos = linea.split(";");
            campos = archivoConvenio.getCamposAdicionales().split(";");
            query = em.createQuery(consulta);

            query.setParameter("claseDoc", this.archivoConvenio.getTipoconsulta());
            if (archivoConvenio.getClaseConsulta().toUpperCase().equals(PropertyGetter.getConfigProperty("DOCUMENTO"))) {
                query.setParameter("numdoc", n.completarNumDoc(this.archivoConvenio.getTipoconsulta(), datos[0]));
                totalCampos = 1;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[2]);
                query.setParameter("nombre1", datos[3]);
                if (datos.length >= 5) {
                    query.setParameter("nombre2", datos[4]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 5;
            }

            if (archivoConvenio.getClaseConsulta().equals(PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA"))) {
                query.setParameter("apellido1", datos[0]);
                query.setParameter("apellido2", datos[1]);
                query.setParameter("nombre1", datos[2]);
                if (datos.length >= 4) {
                    query.setParameter("nombre2", datos[3]);
                } else {
                    query.setParameter("nombre2", "");
                }
                totalCampos = 4;
            }

            for (int i = 0; i < campos.length; i++) {
                if (campos[i].equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
                    query.setParameter("fechaNacimiento", DateOperations.getFecha(datos[totalCampos + i], "yyyyMMdd"));
                }
            }

            SircRCM sircRCM;
            if (!query.getResultList().isEmpty()) {
                sircRCM = (SircRCM) query.getResultList().get(0);
            } else {
                sircRCM = null;
            }

            //verificar si se hallaron resultados
            if (sircRCM != null) {
                encontrado = true;
                String[] nombreArchivoResultados = file.getName().split("\\.");
                nombreExistentes = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + extArchivo;
                if (cadenaExistentes.indexOf(nombreExistentes) == -1) {
                    cadenaExistentes.add(nombreExistentes);
                }
                File archivoResultados = new File(rutaArchivo + "/" + nombreExistentes);
                if (!archivoResultados.exists()) {
                    boolean creado = archivoResultados.createNewFile();
                    if(!creado){
                        Logger.getLogger("Archivo creado: " + creado);
                    }                    
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                    if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                        Escritura.write("<?xml version=\"1.0\" encoding=\"iso-8859-1\" ?>");
                        Escritura.write("\r\n");
                        Escritura.write("<datos>");
                        Escritura.write("\r\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivoResultados, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                lineaSalida = sircRCM.getClaseDocContrayente() != null ? sircRCM.getClaseDocContrayente() + ";" : ";";
                lineaSalida += sircRCM.getNumDocContrayente() != null ? n.restaurarNumDoc(sircRCM.getClaseDocContrayente(), sircRCM.getNumDocContrayente()) : "";
                lineaSalida += sircRCM.getPrimerApellidoContrayente() != null ? ";" + sircRCM.getPrimerApellidoContrayente() : ";";
                lineaSalida += sircRCM.getSegundoApellidoContrayente() != null ? ";" + sircRCM.getSegundoApellidoContrayente() : ";";
                lineaSalida += sircRCM.getPrimerNombreContrayente() != null ? ";" + sircRCM.getPrimerNombreContrayente() : ";";
                lineaSalida += sircRCM.getSegundoNombreContrayente() != null ? ";" + sircRCM.getSegundoNombreContrayente() : ";";
                lineaSalida += sircRCM.getClaseDocDeLaContrayente() != null ? ";" + sircRCM.getClaseDocDeLaContrayente() + ";"  : ";;";
                lineaSalida += sircRCM.getNumDocDeLaContrayente() != null ? n.restaurarNumDoc(sircRCM.getClaseDocDeLaContrayente(), sircRCM.getNumDocDeLaContrayente()) : "";
                lineaSalida += sircRCM.getPrimerApellidoDeLaContrayente() != null ? ";" + sircRCM.getPrimerApellidoDeLaContrayente() : ";";
                lineaSalida += sircRCM.getSegundoApellidoDeLaContrayente() != null ? ";" + sircRCM.getSegundoApellidoDeLaContrayente() : ";";
                lineaSalida += sircRCM.getPrimerNombreDeLaContrayente() != null ? ";" + sircRCM.getPrimerNombreDeLaContrayente() : ";";
                lineaSalida += sircRCM.getSegundoNombreDeLaContrayente() != null ? ";" + sircRCM.getSegundoNombreDeLaContrayente() : ";";
                lineaSalida += sircRCM.getFechaInscripcion() != null ? ";" + DateOperations.getFechaFormateada(sircRCM.getFechaInscripcion(), "yyyy-MM-dd") : ";";
                if (convenio.getConvFchNacimiento() != null) {
                    if (convenio.getConvFchNacimiento().toString().equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        lineaSalida += sircRCM.getFechaNacimientoElContrayente() != null ? ";" + DateOperations.getFechaFormateada(sircRCM.getFechaNacimientoElContrayente(), "yyyy-MM-dd") : "/";
                        lineaSalida += sircRCM.getFechaNacimientoLaContrayente() != null ? "/" + DateOperations.getFechaFormateada(sircRCM.getFechaNacimientoLaContrayente(), "yyyy-MM-dd") : "/";
                    }
                }
                lineaSalida = lineaSalida.replace("\n", "").replace("\r", "");
                if (archivoConvenio.getFormatoArchivoResultado().equals(PropertyGetter.getConfigProperty("CONSULTA_XML"))) {
                    lineaSalida = convertirXML(lineaSalida);
                }
                Escritura.write(lineaSalida);
                Escritura.write("\r\n");
            }
            return true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlAdmConsultaLote.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }finally{
            try{
                if(Escritura != null){
                    Escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * <p>
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.</p>
     * @param codigo
     * @param digitos
     * @return 
     */
    public String ajustarLongitud(String codigo, String digitos) {

        Integer longitud = Integer.valueOf(digitos) - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }

    /**
     * <p>
     * Método encargado de buscar la descripción del tipo de sexo mediante su
     * código.</p>
     *
     * @param codSexo Código del tipo de Sexo a consultar.
     * @return String con la descripción del tipo de Sexo.
     */
    public String buscarCodSexo(String codSexo) {
        String descripSexo;
        if (codSexo != null && !codSexo.trim().equals("")) {
            JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
            Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, codSexo);
            if (datosSexo != null) {
                descripSexo = datosSexo.getDescripcion();
            } else {
                descripSexo = "";
            }
        } else {
            descripSexo = " ";
        }
        return descripSexo;
    }

    /**
     * <p>
     * Método encargado de buscar el código de la partícula mediante su
     * descripción.</p>
     *
     * @param PARDescr Código del tipo de partícula a consultar.
     * @return Integer con el código de la partícula
     */
    public Integer buscarCodParticula(String PARDescr) {
        Integer PARId;
        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
        Particula p = daoPart.find("Particula.findByPARDescr",
                new String[]{"pARDescr"},
                PARDescr);
        if (p == null) {
            PARId = 10;
        } else {
            PARId = p.getPARId();
        }
        return PARId;
    }

    /**
     * <p>
     * Método encargado de buscar la descripción de la partícula mediante su
     * código.</p>
     *
     * @param PARId Código del tipo de partícula a consultar.
     * @return Integer con el código de la partícula
     */
    public String buscarDescParticula(Integer PARId) {
        String PARDescr;
        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
        Particula p = daoPart.find("Particula.findByPARId",
                new String[]{"pARId"},
                PARId);
        if (p == null) {
            PARDescr = " ";
        } else {
            PARDescr = p.getPARDescr();
        }
        return PARDescr;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del país a partir de su código.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return String con el nombre el país
     */
    public String buscarPais(Integer codPais) {
        String lugar = "";
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, codPais);
        lugar += datosPais != null ? datosPais.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del país a partir de su código en la
     * tabla ANI.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return String con el nombre del país
     */
    public String buscarPaisAni(Integer codPais) {
        String lugar = "";
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        lugar += datosPais != null ? datosPais.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el código largo del país a partir de su código
     * en la tabla ANI.</p>
     *
     * @param codPais Código del país del lugar a consultar.
     * @return entero con el código largo del país
     */
    public Integer buscarCodPaisAni(Integer codPais) {
        Integer lugar;
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        lugar = datosPais != null ? datosPais.getCodPais() : 0;
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del departamento mediante su
     * código.</p>
     *
     * @param codDepto Código del departamento del lugar a consultar.
     * @return String con el nombre del departamento
     */
    public String buscarDepto(Short codDepto) {
        String lugar = "";
        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
        Depto datosDepto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, codDepto);
        lugar += datosDepto != null ? datosDepto.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @return String con el nombre del municipio
     */
    public String buscarMpio(Integer codMunicipio) {
        String lugar = "";
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, codMunicipio);
        lugar += datosMpio != null ? datosMpio.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param codPais Código de pais
     * @param codDepto Código de departamento
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @return String con el nombre del municipio
     */
    public String buscarMpioColombia(Integer codPais, Short codDepto, Integer codMunicipio) {
        String lugar = "";
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "depto", "mpio"},
                codPais,
                codDepto,
                codMunicipio);
        lugar += datosMpio != null ? datosMpio.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param pais
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @param codDepto
     * @return String con el nombre del municipio
     */
    public String buscarMpioAni(Integer pais, Integer codMunicipio, Short codDepto) {
        String lugar = "";
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto", new String[]{"pais", "mpio", "depto"}, pais, codMunicipio, codDepto);
        lugar += datosMpio != null ? datosMpio.getDescripcion() : " ";
        return lugar;
    }

    /**
     * <p>
     * Método encargado de convertir las lineas de texto a XML
     * </p>
     *
     * @param cadena cadena de texto a convertir.
     * @return String con la cadena XML
     */
    public String convertirXML(String cadena) {
        String salida;
        salida = "<registro>";
        String campos[] = cadena.split(";");
        for (int i = 0; i < campos.length; i++) {
            salida += "<campo_" + i + ">" + campos[i].trim() + "</campo_" + i + ">";
        }
        salida += "</registro>";
        return salida;
    }
}
