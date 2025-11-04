/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.imagen;

import co.gov.rnec.srcw.clientesrcw.Adaptador;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_LISTA_NULA;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_REEMPLAZADO_VALIDO;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_SIRC_ESTADO_VALIDO;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.util.Date;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.DataInputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Serializable;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import org.primefaces.event.FileUploadEvent;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;

/**
 * Habilita el sistema para que el actor adjunte imágenes de Registros Civiles
 * expedidos por Inscripción o Reemplazo de Serial
 *
 * <p>
 * Fecha Creación: 19/12/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlVincularImagen extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlVincularImagen.class.getName());
    //Variable para definir el estado del proceso
    private String proceso;
    //variables de la aplicacion
    private String rutaCarga;
    private String lote;
    private Date fechaDig;
    private String archivoTxt;
    private Oficina oficinaUsuario;
    private List<InconsistenciaImagen> incTipo1;
    private List<InconsistenciaImagen> incTipo2;
    private List<InconsistenciaImagen> incTipo2Seleccionados;
    private List<InconsistenciaImagen> incTipo3;
    private List<InconsistenciaImagen> incTipo3Seleccionados;
    private Integer totalInc;
    private Boolean verTipo1;
    private Boolean verTipo2;
    private Boolean verTipo3;

    /**
     * Nombre de usuario que realiza el reemplazo.
     */
    private String usuario;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        this.oficinaUsuario = (Oficina) super.getFromSession("oficina");
        this.usuario = (String) super.getFromSession("login");
        this.rutaCarga = PropertyGetter.getConfigProperty("RUTA_CARGA_IMAGENES");

        File folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            this.proceso = "VL-0";
            return;
        }

        //Si el folder de la oficina no existe, crearlo
        this.rutaCarga = this.rutaCarga + "/" + this.oficinaUsuario.getCodOficina();
        folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            folder.mkdir();
        }

        totalInc = 0;

        this.proceso = "VL-1";
    }

    /*
     * validar la información del lote
     */
    public void validarLote() {
        if (this.lote.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.label.faltalote", FacesMessage.SEVERITY_ERROR);
            System.out.println(lote);
            return;
        }

        if (this.fechaDig == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.label.faltafechadig", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //validar la carpeta del lote
        this.rutaCarga = this.rutaCarga + "/" + this.lote + "_" + DateOperations.getFechaFormateada(this.fechaDig, "yyyyMMdd");
        File folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            folder.mkdir();
        }

        //borrar la carpeta temporal
        folder = new File(this.rutaCarga + "/tmp");
        if (folder.exists() == false) {
            folder.mkdir();
        } else {
            File[] archivos = folder.listFiles();
            for (int i = 0; i < archivos.length; i++) {
                archivos[i].delete();
            }
        }
        this.proceso = "VL-2";
    }

    /*
     * Carga las imágenes en la carpeta temporal
     */
    public void cargarImagenTemporal(FileUploadEvent event) {
        try {
            InputStream in = event.getFile().getInputstream();
            OutputStream out = new FileOutputStream(new File(this.rutaCarga + "/tmp/" + event.getFile().getFileName()));

            int leer = 0;
            byte[] bytes = new byte[1024];

            while ((leer = in.read(bytes)) != -1) {
                out.write(bytes, 0, leer);
            }

            in.close();
            out.flush();
            out.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.cargaimg", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*
     * Carga el plano del lote en la carpeta temporal
     */
    public void cargarTextoTemporal(FileUploadEvent event) {
        try {
            InputStream in = event.getFile().getInputstream();
            OutputStream out = new FileOutputStream(new File(this.rutaCarga + "/tmp/" + event.getFile().getFileName()));

            int leer = 0;
            byte[] bytes = new byte[1024];

            while ((leer = in.read(bytes)) != -1) {
                out.write(bytes, 0, leer);
            }

            in.close();
            out.flush();
            out.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.cargatxt", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*
     * validar que se hayan cargado los archivos necesarios para el proceso
     */
    public void validarArchivos() {
        try {
            Boolean existeTxt;
            Boolean existeImg;
            existeTxt = false;
            existeImg = false;
            File folder = new File(this.rutaCarga + "/tmp");
            File[] archivos = folder.listFiles();
            for (int i = 0; i < archivos.length; i++) {
                if (archivos[i].getName().contains(".tif")) {
                    existeImg = true;
                }
                if (archivos[i].getName().contains(".txt")) {
                    existeTxt = true;
                    this.archivoTxt = archivos[i].getName();
                }
            }

            /*
             JpaGenericController<InconsistenciaImagen> jpaInconsistenciaImagen = new JpaGenericController<InconsistenciaImagen>(InconsistenciaImagen.class);
             Map<String, Object> params = new HashMap<String, Object>();
             params.put("codOficina", this.oficinaUsuario);
             params.put("lote", this.lote);
             params.put("fechaDigitalizacion", this.fechaDig);
             jpaInconsistenciaImagen.destroyElements("InconsistenciaImagen.deleteByCodOficina", params);
             */
            incTipo1 = new ArrayList<InconsistenciaImagen>();
            incTipo2 = new ArrayList<InconsistenciaImagen>();
            incTipo3 = new ArrayList<InconsistenciaImagen>();

            if (existeTxt == false) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "vinimg.error.faltatxt", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (existeImg == false) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "vinimg.error.faltaimg", FacesMessage.SEVERITY_ERROR);
                return;
            }

            //validar la estructura del archivo
            Integer numeroLinea = 0;
            try {
                FileInputStream fstream = new FileInputStream(this.rutaCarga + "/tmp/" + this.archivoTxt);
                // Creamos el objeto de entrada
                DataInputStream entrada = new DataInputStream(fstream);
                // Creamos el Buffer de Lectura
                BufferedReader buffer = new BufferedReader(new InputStreamReader(entrada));
                String linea;
                // Leer el archivo linea por linea
                while ((linea = buffer.readLine()) != null) {
                    numeroLinea++;
                    String[] arrayDatos = linea.replaceAll(";;", "; ;").replaceAll(";;", "; ;").split(";");
                    if (arrayDatos.length != 7) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(1);
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.estructura", arrayDatos.length));
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo1.add(inconsistenciaImagen);
                        entrada.close();
                        this.proceso = "VL-3";
                        return;
                    }
                }
                // Cerramos el archivo
                entrada.close();

            } catch (Exception e) {
                System.out.println(e.getMessage());
                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                inconsistenciaImagen.setLote(this.lote);
                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                inconsistenciaImagen.setTipo(1);
                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.abrir"));
                totalInc++;
                inconsistenciaImagen.setId(totalInc);
                incTipo1.add(inconsistenciaImagen);
                this.proceso = "VL-3";
                return;
            }
            procesarArchivos();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.validararc", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }

    }

    /*
     * Procesar archivos y validar inconsistencias
     */
    public void procesarArchivos() {
        Boolean seguir;
        Integer numeroLinea = 0;

        JpaGenericController<ActualizacionesSirc> jpaActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        try {
            FileInputStream fstream = new FileInputStream(this.rutaCarga + "/tmp/" + this.archivoTxt);
            // Creamos el objeto de entrada
            DataInputStream entrada = new DataInputStream(fstream);
            // Creamos el Buffer de Lectura
            BufferedReader buffer = new BufferedReader(new InputStreamReader(entrada));
            String linea;
            // Leer el archivo linea por linea
            linea = buffer.readLine();
            while ((linea = buffer.readLine()) != null) {
                //validar la estructura del archivo
                numeroLinea++;
                String[] arrayDatos = linea.split(";", 10);
                seguir = true;

                //validar imagen vacia
                if (arrayDatos[0].trim().equals("")) {
                    InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                    inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                    inconsistenciaImagen.setLote(this.lote);
                    inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                    inconsistenciaImagen.setTipo(1);
                    inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imgvacia", numeroLinea));
                    totalInc++;
                    inconsistenciaImagen.setId(totalInc);
                    incTipo1.add(inconsistenciaImagen);
                    seguir = false;
                }

                //validar archico no encontrado
                File imagen = new File(this.rutaCarga + "/tmp/" + arrayDatos[0]);
                if (!imagen.exists() && seguir == true) {
                    InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                    inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                    inconsistenciaImagen.setLote(this.lote);
                    inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                    inconsistenciaImagen.setTipo(1);
                    inconsistenciaImagen.setImagen(arrayDatos[0]);
                    inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.noexisteimg"));
                    totalInc++;
                    inconsistenciaImagen.setId(totalInc);
                    incTipo1.add(inconsistenciaImagen);
                    seguir = false;
                }

                //validar lote y fecha
                if ((!arrayDatos[5].toUpperCase().equals(this.lote.toUpperCase()) || !DateOperations.getFechaFormateada(this.fechaDig, "yyyyMMdd").equals(arrayDatos[4])) && seguir == true) {
                    InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                    inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                    inconsistenciaImagen.setLote(this.lote);
                    inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                    inconsistenciaImagen.setTipo(1);
                    inconsistenciaImagen.setImagen(arrayDatos[0]);
                    inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.lotefecha"));
                    totalInc++;
                    inconsistenciaImagen.setId(totalInc);
                    incTipo1.add(inconsistenciaImagen);
                    seguir = false;
                }

                //validar serial y tipoRC
                if ((arrayDatos[1].trim().equals("") || arrayDatos[2].trim().equals("")) && seguir == true) {
                    InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                    inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                    inconsistenciaImagen.setLote(this.lote);
                    inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                    inconsistenciaImagen.setTipo(1);
                    inconsistenciaImagen.setImagen(arrayDatos[0]);
                    inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.faltandatos"));
                    totalInc++;
                    inconsistenciaImagen.setId(totalInc);
                    incTipo1.add(inconsistenciaImagen);
                    seguir = false;
                }

                /*
                 * RCD
                 */
                if (arrayDatos[2].trim().equals("3") && seguir == true) {
                    //validar existencia de serial y tipoRC
                    List<Rcd> rcd = new ArrayList<Rcd>();
                    List<SircRCD> sircrcd = new ArrayList<SircRCD>();

                    rcd = buscarSerialRCD(arrayDatos[1], new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
                    sircrcd = buscarSerialSircRCD(arrayDatos[1], Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")), this.oficinaUsuario.getCodOficina());

                    if (rcd.isEmpty() && sircrcd.isEmpty() && seguir == true) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(1);
                        inconsistenciaImagen.setSerial(arrayDatos[1]);
                        inconsistenciaImagen.setImagen(arrayDatos[0]);
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.nohayserial", arrayDatos[1]));
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo1.add(inconsistenciaImagen);
                        seguir = false;
                    }

                    if (((!rcd.isEmpty() && !sircrcd.isEmpty())
                            || (rcd.size() == 1 && sircrcd.size() == 1)
                            || rcd.size() > 1 || sircrcd.size() > 1)
                            && seguir == true) {
                        //si hay registros en diferentes tablas

                        for (int i = 0; i < rcd.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(rcd.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(rcd.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito(rcd.get(i).getNombre1Fallecido() + " " + rcd.get(i).getApellido1Fallecido());
                            inconsistenciaImagen.setTipoRC("RCD");
                            inconsistenciaImagen.setTabla("Rcd");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            inconsistenciaImagen.setIdTabla(rcd.get(i).getIdRCD());
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        for (int i = 0; i < sircrcd.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(sircrcd.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(sircrcd.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito("");
                            if (sircrcd.get(i).getNombre1Fallecido() != null) {
                                inconsistenciaImagen.setNombreInscrito(sircrcd.get(i).getNombre1Fallecido());
                            }
                            if (sircrcd.get(i).getApellido1Fallecido() != null) {
                                inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcd.get(i).getApellido1Fallecido());
                            }
                            inconsistenciaImagen.setTipoRC("RCD");
                            inconsistenciaImagen.setTabla("SircRCD");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        seguir = false;
                    }

                    //validar registros con imagen existente
                    if (!rcd.isEmpty() && seguir == true) {
                        for (int i = 0; i < rcd.size(); i++) {
                            if (rcd.get(i).getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(rcd.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(rcd.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito(rcd.get(i).getNombre1Fallecido() + " " + rcd.get(i).getApellido1Fallecido());
                                inconsistenciaImagen.setTipoRC("RCD");
                                inconsistenciaImagen.setTabla("Rcd");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setIdTabla(rcd.get(i).getIdRCD());
                                inconsistenciaImagen.setImagenExistente(rcd.get(i).getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                rcd.get(i).setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                rcd.get(i).setLote(this.lote);
                                rcd.get(i).setFechaDigitalizacion(this.fechaDig);
                                rcd.get(i).setUsuarioImagen((String) super.getFromSession("login"));
                                jpaRcd.edit(rcd.get(i), rcd.get(i).getIdRCD());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }

                    if (!sircrcd.isEmpty() && seguir == true) {
                        for (int i = 0; i < sircrcd.size(); i++) {
                            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(sircrcd.get(i).getSerial(), sircrcd.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCD");
                            if (actSirc == null) {
                                actSirc = new ActualizacionesSirc();
                                actSirc.setCodOficina(this.oficinaUsuario.getCodOficina());
                                actSirc.setSerial(sircrcd.get(i).getSerial());
                                actSirc.setFechaInscripcion(sircrcd.get(i).getFechaInscripcion());
                                actSirc.setTipoRC("RCD");
                                actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                actSirc.setFechaYHoraGrabacion(new Date());
                                actSirc.setUsuario((String) super.getFromSession("login"));
                                actSirc.setIpUsuario(super.getIpClient());
                                jpaActualizacionesSirc.create(actSirc);
                                actSirc = buscarSerialActualizacionesSirc(sircrcd.get(i).getSerial(), sircrcd.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCD");
                            }
                            if (actSirc.getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(sircrcd.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(sircrcd.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito("");
                                if (sircrcd.get(i).getNombre1Fallecido() != null) {
                                    inconsistenciaImagen.setNombreInscrito(sircrcd.get(i).getNombre1Fallecido());
                                }
                                if (sircrcd.get(i).getApellido1Fallecido() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcd.get(i).getApellido1Fallecido());
                                }
                                inconsistenciaImagen.setTipoRC("RCD");
                                inconsistenciaImagen.setTabla("SircRCD");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setImagenExistente(actSirc.getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                actSirc.setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                actSirc.setLote(this.lote);
                                actSirc.setFechaDigitalizacion(this.fechaDig);
                                actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }
                }


                /*
                 * RCM
                 */
                if (arrayDatos[2].trim().equals("2") && seguir == true) {
                    //validar existencia de serial y tipoRC
                    List<Rcm> rcm = new ArrayList<Rcm>();
                    List<SircRCM> sircrcm = new ArrayList<SircRCM>();

                    rcm = buscarSerialRCM(arrayDatos[1], new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
                    sircrcm = buscarSerialSircRCM(arrayDatos[1], Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")), this.oficinaUsuario.getCodOficina());

                    if (rcm.isEmpty() && sircrcm.isEmpty() && seguir == true) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(1);
                        inconsistenciaImagen.setSerial(arrayDatos[1]);
                        inconsistenciaImagen.setImagen(arrayDatos[0]);
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.nohayserial", arrayDatos[1]));
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo1.add(inconsistenciaImagen);
                        seguir = false;
                    }

                    if (((!rcm.isEmpty() && !sircrcm.isEmpty())
                            || (rcm.size() == 1 && sircrcm.size() == 1)
                            || rcm.size() > 1
                            || sircrcm.size() > 1)
                            && seguir == true) {
                        //si hay registros en diferentes tablas

                        for (int i = 0; i < rcm.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(rcm.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(rcm.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito(rcm.get(i).getPrimerNombreContrayente() + " " + rcm.get(i).getPrimerApellidoContrayente() + " - " + rcm.get(i).getPrimerNombreDeLaContrayente() + " " + rcm.get(i).getPrimerApellidoDeLaContrayente());
                            inconsistenciaImagen.setTipoRC("RCM");
                            inconsistenciaImagen.setTabla("Rcm");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            inconsistenciaImagen.setIdTabla(rcm.get(i).getIdRCM());
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        for (int i = 0; i < sircrcm.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(sircrcm.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(sircrcm.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito("");
                            if (sircrcm.get(i).getPrimerNombreContrayente() != null) {
                                inconsistenciaImagen.setNombreInscrito(sircrcm.get(i).getPrimerNombreContrayente());
                            }
                            if (sircrcm.get(i).getPrimerApellidoContrayente() != null) {
                                inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerApellidoContrayente());
                            }
                            if (sircrcm.get(i).getPrimerNombreDeLaContrayente() != null) {
                                inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerNombreDeLaContrayente());
                            }
                            if (sircrcm.get(i).getPrimerApellidoDeLaContrayente() != null) {
                                inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerApellidoDeLaContrayente());
                            }
                            inconsistenciaImagen.setTipoRC("RCM");
                            inconsistenciaImagen.setTabla("SircRCM");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        seguir = false;
                    }

                    //validar registros con imagen existente
                    if (!rcm.isEmpty() && seguir == true) {
                        for (int i = 0; i < rcm.size(); i++) {
                            if (rcm.get(i).getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(rcm.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(rcm.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito(rcm.get(i).getPrimerNombreContrayente() + " " + rcm.get(i).getPrimerApellidoContrayente() + " - " + rcm.get(i).getPrimerNombreDeLaContrayente() + " " + rcm.get(i).getPrimerApellidoDeLaContrayente());
                                inconsistenciaImagen.setTipoRC("RCM");
                                inconsistenciaImagen.setTabla("Rcm");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setIdTabla(rcm.get(i).getIdRCM());
                                inconsistenciaImagen.setImagenExistente(rcm.get(i).getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                rcm.get(i).setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                rcm.get(i).setLote(this.lote);
                                rcm.get(i).setFechaDigitalizacion(this.fechaDig);
                                rcm.get(i).setUsuarioImagen((String) super.getFromSession("login"));
                                jpaRcm.edit(rcm.get(i), rcm.get(i).getIdRCM());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }

                    if (!sircrcm.isEmpty() && seguir == true) {
                        for (int i = 0; i < sircrcm.size(); i++) {
                            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(sircrcm.get(i).getSerial(), sircrcm.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCM");
                            if (actSirc == null) {
                                actSirc = new ActualizacionesSirc();
                                actSirc.setCodOficina(this.oficinaUsuario.getCodOficina());
                                actSirc.setSerial(sircrcm.get(i).getSerial());
                                actSirc.setFechaInscripcion(sircrcm.get(i).getFechaInscripcion());
                                actSirc.setTipoRC("RCM");
                                actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                actSirc.setFechaYHoraGrabacion(new Date());
                                actSirc.setUsuario((String) super.getFromSession("login"));
                                actSirc.setIpUsuario(super.getIpClient());
                                jpaActualizacionesSirc.create(actSirc);
                                actSirc = buscarSerialActualizacionesSirc(sircrcm.get(i).getSerial(), sircrcm.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCM");
                            }
                            if (actSirc.getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(sircrcm.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(sircrcm.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito("");
                                if (sircrcm.get(i).getPrimerNombreContrayente() != null) {
                                    inconsistenciaImagen.setNombreInscrito(sircrcm.get(i).getPrimerNombreContrayente());
                                }
                                if (sircrcm.get(i).getPrimerApellidoContrayente() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerApellidoContrayente());
                                }
                                if (sircrcm.get(i).getPrimerNombreDeLaContrayente() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerNombreDeLaContrayente());
                                }
                                if (sircrcm.get(i).getPrimerApellidoDeLaContrayente() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcm.get(i).getPrimerApellidoDeLaContrayente());
                                }
                                inconsistenciaImagen.setTipoRC("RCM");
                                inconsistenciaImagen.setTabla("SircRCM");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setImagenExistente(actSirc.getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                actSirc.setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                actSirc.setLote(this.lote);
                                actSirc.setFechaDigitalizacion(this.fechaDig);
                                actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }
                }


                /*
                 * RCN
                 */
                if (arrayDatos[2].trim().equals("1") && seguir == true) {
                    //validar existencia de serial y tipoRC
                    List<Rcn> rcn = new ArrayList<Rcn>();
                    List<SircRCNNip> sircrcnnip = new ArrayList<SircRCNNip>();
                    List<SircRCNNuip> sircrcnnuip = new ArrayList<SircRCNNuip>();

                    rcn = buscarSerialRCN(arrayDatos[1], new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario);
                    sircrcnnip = buscarSerialSircRCNNip(arrayDatos[1], Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO")), this.oficinaUsuario.getCodOficina());
                    sircrcnnuip = buscarSerialSircRCNNuip(arrayDatos[1], this.oficinaUsuario.getCodOficina());

                    if (rcn.isEmpty() && sircrcnnip.isEmpty() && sircrcnnuip.isEmpty() && seguir == true) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(1);
                        inconsistenciaImagen.setSerial(arrayDatos[1]);
                        inconsistenciaImagen.setImagen(arrayDatos[0]);
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.nohayserial", arrayDatos[1]));
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo1.add(inconsistenciaImagen);
                        seguir = false;
                    }

                    if (((!rcn.isEmpty() && !sircrcnnip.isEmpty())
                            || (!rcn.isEmpty() && !sircrcnnuip.isEmpty())
                            || (!sircrcnnuip.isEmpty() && !sircrcnnip.isEmpty())
                            || (rcn.size() == 1 && sircrcnnip.size() == 1)
                            || (rcn.size() == 1 && sircrcnnuip.size() == 1)
                            || (sircrcnnuip.size() == 1 && sircrcnnip.size() == 1)
                            || rcn.size() > 1
                            || sircrcnnuip.size() > 1
                            || sircrcnnip.size() > 1) && seguir == true) {
                        //si hay registros en diferentes tablas

                        for (int i = 0; i < rcn.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(rcn.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(rcn.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito(rcn.get(i).getPrimerNombreInscrito() + " " + rcn.get(i).getPrimerApellidoInscrito());
                            inconsistenciaImagen.setTipoRC("RCN");
                            inconsistenciaImagen.setTabla("Rcn");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            inconsistenciaImagen.setIdTabla(rcn.get(i).getIdRCN());
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        for (int i = 0; i < sircrcnnip.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(sircrcnnip.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(sircrcnnip.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito("");
                            if (sircrcnnip.get(i).getNombre1() != null) {
                                inconsistenciaImagen.setNombreInscrito(sircrcnnip.get(i).getNombre1());
                            }
                            if (sircrcnnip.get(i).getApellido1() != null) {
                                inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcnnip.get(i).getApellido1());
                            }
                            inconsistenciaImagen.setTipoRC("RCN");
                            inconsistenciaImagen.setTabla("SircRCNNip");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            System.out.println(totalInc + " " + sircrcnnip + " " + sircrcnnip.get(i).getFechaInscripcion());
                            incTipo2.add(inconsistenciaImagen);
                        }

                        for (int i = 0; i < sircrcnnuip.size(); i++) {
                            InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                            inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                            inconsistenciaImagen.setLote(this.lote);
                            inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                            inconsistenciaImagen.setTipo(2);
                            inconsistenciaImagen.setImagen(arrayDatos[0]);
                            inconsistenciaImagen.setSerial(sircrcnnuip.get(i).getSerial());
                            inconsistenciaImagen.setFechaInscripcion(sircrcnnuip.get(i).getFechaInscripcion());
                            inconsistenciaImagen.setNombreInscrito(sircrcnnuip.get(i).getNombre1() + " " + sircrcnnuip.get(i).getApellido1());
                            inconsistenciaImagen.setTipoRC("RCN");
                            inconsistenciaImagen.setTabla("SircRCNNuip");
                            inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.serialduplicado"));
                            inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                            totalInc++;
                            inconsistenciaImagen.setId(totalInc);
                            incTipo2.add(inconsistenciaImagen);
                        }

                        seguir = false;
                    }

                    //validar registros con imagen existente
                    if (!rcn.isEmpty() && seguir == true) {
                        for (int i = 0; i < rcn.size(); i++) {
                            if (rcn.get(i).getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(rcn.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(rcn.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito(rcn.get(i).getPrimerNombreInscrito() + " " + rcn.get(i).getPrimerApellidoInscrito());
                                inconsistenciaImagen.setTipoRC("RCN");
                                inconsistenciaImagen.setTabla("Rcn");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setIdTabla(rcn.get(i).getIdRCN());
                                inconsistenciaImagen.setImagenExistente(rcn.get(i).getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                rcn.get(i).setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                rcn.get(i).setLote(this.lote);
                                rcn.get(i).setFechaDigitalizacion(this.fechaDig);
                                rcn.get(i).setUsuarioImagen((String) super.getFromSession("login"));
                                jpaRcn.edit(rcn.get(i), rcn.get(i).getIdRCN());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }

                    if (!sircrcnnip.isEmpty() && seguir == true) {
                        for (int i = 0; i < sircrcnnip.size(); i++) {
                            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(sircrcnnip.get(i).getSerial(), sircrcnnip.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCN");
                            if (actSirc == null) {
                                actSirc = new ActualizacionesSirc();
                                actSirc.setCodOficina(this.oficinaUsuario.getCodOficina());
                                actSirc.setSerial(sircrcnnip.get(i).getSerial());
                                actSirc.setFechaInscripcion(sircrcnnip.get(i).getFechaInscripcion());
                                actSirc.setTipoRC("RCN");
                                actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                actSirc.setFechaYHoraGrabacion(new Date());
                                actSirc.setUsuario((String) super.getFromSession("login"));
                                actSirc.setIpUsuario(super.getIpClient());
                                jpaActualizacionesSirc.create(actSirc);
                                actSirc = buscarSerialActualizacionesSirc(sircrcnnip.get(i).getSerial(), sircrcnnip.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCN");
                            }
                            if (actSirc.getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(sircrcnnip.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(sircrcnnip.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito("");
                                if (sircrcnnip.get(i).getNombre1() != null) {
                                    inconsistenciaImagen.setNombreInscrito(sircrcnnip.get(i).getNombre1());
                                }
                                if (sircrcnnip.get(i).getApellido1() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcnnip.get(i).getApellido1());
                                }
                                inconsistenciaImagen.setTipoRC("RCN");
                                inconsistenciaImagen.setTabla("SircRCNNip");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setImagenExistente(actSirc.getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                actSirc.setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                actSirc.setLote(this.lote);
                                actSirc.setFechaDigitalizacion(this.fechaDig);
                                actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }

                    if (!sircrcnnuip.isEmpty() && seguir == true) {
                        for (int i = 0; i < sircrcnnuip.size(); i++) {
                            ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(sircrcnnuip.get(i).getSerial(), sircrcnnuip.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCN");
                            if (actSirc == null) {
                                actSirc = new ActualizacionesSirc();
                                actSirc.setCodOficina(this.oficinaUsuario.getCodOficina());
                                actSirc.setSerial(sircrcnnuip.get(i).getSerial());
                                actSirc.setFechaInscripcion(sircrcnnuip.get(i).getFechaInscripcion());
                                actSirc.setTipoRC("RCN");
                                actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                actSirc.setFechaYHoraGrabacion(new Date());
                                actSirc.setUsuario((String) super.getFromSession("login"));
                                actSirc.setIpUsuario(super.getIpClient());
                                jpaActualizacionesSirc.create(actSirc);
                                actSirc = buscarSerialActualizacionesSirc(sircrcnnuip.get(i).getSerial(), sircrcnnuip.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), "RCN");
                            }
                            if (actSirc.getImagen() != null) {
                                InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                                inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                                inconsistenciaImagen.setLote(this.lote);
                                inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                                inconsistenciaImagen.setTipo(3);
                                inconsistenciaImagen.setImagen(arrayDatos[0]);
                                inconsistenciaImagen.setSerial(sircrcnnuip.get(i).getSerial());
                                inconsistenciaImagen.setFechaInscripcion(sircrcnnuip.get(i).getFechaInscripcion());
                                inconsistenciaImagen.setNombreInscrito("");
                                if (sircrcnnuip.get(i).getNombre1() != null) {
                                    inconsistenciaImagen.setNombreInscrito(sircrcnnuip.get(i).getNombre1());
                                }
                                if (sircrcnnuip.get(i).getApellido1() != null) {
                                    inconsistenciaImagen.setNombreInscrito(inconsistenciaImagen.getNombreInscrito() + " " + sircrcnnuip.get(i).getApellido1());
                                }
                                inconsistenciaImagen.setTipoRC("RCN");
                                inconsistenciaImagen.setTabla("SircRCNNuip");
                                inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                                inconsistenciaImagen.setOrden(Integer.parseInt(arrayDatos[6]));
                                inconsistenciaImagen.setImagenExistente(actSirc.getImagen());
                                totalInc++;
                                inconsistenciaImagen.setId(totalInc);
                                incTipo3.add(inconsistenciaImagen);
                                seguir = false;
                            } else {
                                //actualizar el registro
                                actSirc.setImagen(arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                                actSirc.setLote(this.lote);
                                actSirc.setFechaDigitalizacion(this.fechaDig);
                                actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                                jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                                imagen.renameTo(new File(this.rutaCarga + "/" + arrayDatos[0].replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                            }
                        }
                    }
                }

            }
            // Cerramos el archivo
            entrada.close();

            this.proceso = "VL-3";

        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.procesararc", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*
     * Presentar resultados 
     */
    public void presentarInconsistencias() {
        if (this.verTipo1 == true) {
            this.proceso = "VL-4";
            this.verTipo1 = false;
            return;
        }
        if (this.verTipo2 == true) {
            this.proceso = "VL-5";
            this.verTipo2 = false;
            return;
        }

        if (this.verTipo3 == true) {
            this.proceso = "VL-6";
            this.verTipo3 = false;
            return;
        }

        this.proceso = "VL-7";

    }

    /*
     * Presentar resultados duplicados
     */
    public void procesarDuplicados() {
        if (this.incTipo2Seleccionados.isEmpty()) {
            presentarInconsistencias();
            return;
        }

        try {
            JpaGenericController<ActualizacionesSirc> jpaActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            for (int i = 0; i < this.incTipo2Seleccionados.size(); i++) {
                //validar archico  encontrado
                File imagen = new File(this.rutaCarga + "/tmp/" + this.incTipo2Seleccionados.get(i).getImagen());
                if (this.incTipo2Seleccionados.get(i).getTabla().equals("Rcd")) {

                    Rcd rcd = jpaRcd.find(this.incTipo2Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcd.getSerial()) && elemento.getTipoRC().equals("RCD")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcd.getSerial()) && elemento.getTipoRC().equals("RCD")) {
                            recorrer.remove();
                        }
                    }

                    if (rcd.getImagen() != null) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(3);
                        inconsistenciaImagen.setImagen(this.incTipo2Seleccionados.get(i).getImagen());
                        inconsistenciaImagen.setSerial(this.incTipo2Seleccionados.get(i).getSerial());
                        inconsistenciaImagen.setFechaInscripcion(this.incTipo2Seleccionados.get(i).getFechaInscripcion());
                        inconsistenciaImagen.setNombreInscrito(this.incTipo2Seleccionados.get(i).getNombreInscrito());
                        inconsistenciaImagen.setTipoRC(this.incTipo2Seleccionados.get(i).getTipoRC());
                        inconsistenciaImagen.setTabla(this.incTipo2Seleccionados.get(i).getTabla());
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                        inconsistenciaImagen.setOrden(this.incTipo2Seleccionados.get(i).getOrden());
                        inconsistenciaImagen.setIdTabla(this.incTipo2Seleccionados.get(i).getIdTabla());
                        inconsistenciaImagen.setImagenExistente(rcd.getImagen());
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo3.add(inconsistenciaImagen);
                        this.verTipo3 = true;
                    } else {
                        //actualizar el registro
                        rcd.setImagen(this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                        rcd.setLote(this.lote);
                        rcd.setFechaDigitalizacion(this.fechaDig);
                        rcd.setUsuarioImagen((String) super.getFromSession("login"));
                        jpaRcd.edit(rcd, rcd.getIdRCD());
                        imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                    }
                }

                if (this.incTipo2Seleccionados.get(i).getTabla().equals("Rcm")) {

                    Rcm rcm = jpaRcm.find(this.incTipo2Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcm.getSerial()) && elemento.getTipoRC().equals("RCM")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcm.getSerial()) && elemento.getTipoRC().equals("RCM")) {
                            recorrer.remove();
                        }
                    }

                    if (rcm.getImagen() != null) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(3);
                        inconsistenciaImagen.setImagen(this.incTipo2Seleccionados.get(i).getImagen());
                        inconsistenciaImagen.setSerial(this.incTipo2Seleccionados.get(i).getSerial());
                        inconsistenciaImagen.setFechaInscripcion(this.incTipo2Seleccionados.get(i).getFechaInscripcion());
                        inconsistenciaImagen.setNombreInscrito(this.incTipo2Seleccionados.get(i).getNombreInscrito());
                        inconsistenciaImagen.setTipoRC(this.incTipo2Seleccionados.get(i).getTipoRC());
                        inconsistenciaImagen.setTabla(this.incTipo2Seleccionados.get(i).getTabla());
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                        inconsistenciaImagen.setOrden(this.incTipo2Seleccionados.get(i).getOrden());
                        inconsistenciaImagen.setIdTabla(this.incTipo2Seleccionados.get(i).getIdTabla());
                        inconsistenciaImagen.setImagenExistente(rcm.getImagen());
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo3.add(inconsistenciaImagen);
                        this.verTipo3 = true;
                    } else {
                        //actualizar el registro
                        rcm.setImagen(this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                        rcm.setLote(this.lote);
                        rcm.setFechaDigitalizacion(this.fechaDig);
                        rcm.setUsuarioImagen((String) super.getFromSession("login"));
                        jpaRcm.edit(rcm, rcm.getIdRCM());
                        imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                    }
                }

                if (this.incTipo2Seleccionados.get(i).getTabla().equals("Rcn")) {

                    Rcn rcn = jpaRcn.find(this.incTipo2Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcn.getSerial()) && elemento.getTipoRC().equals("RCN")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcn.getSerial()) && elemento.getTipoRC().equals("RCN")) {
                            recorrer.remove();
                        }
                    }

                    if (rcn.getImagen() != null) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(3);
                        inconsistenciaImagen.setImagen(this.incTipo2Seleccionados.get(i).getImagen());
                        inconsistenciaImagen.setSerial(this.incTipo2Seleccionados.get(i).getSerial());
                        inconsistenciaImagen.setFechaInscripcion(this.incTipo2Seleccionados.get(i).getFechaInscripcion());
                        inconsistenciaImagen.setNombreInscrito(this.incTipo2Seleccionados.get(i).getNombreInscrito());
                        inconsistenciaImagen.setTipoRC(this.incTipo2Seleccionados.get(i).getTipoRC());
                        inconsistenciaImagen.setTabla(this.incTipo2Seleccionados.get(i).getTabla());
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                        inconsistenciaImagen.setOrden(this.incTipo2Seleccionados.get(i).getOrden());
                        inconsistenciaImagen.setIdTabla(this.incTipo2Seleccionados.get(i).getIdTabla());
                        inconsistenciaImagen.setImagenExistente(rcn.getImagen());
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo3.add(inconsistenciaImagen);
                        this.verTipo3 = true;
                    } else {
                        //actualizar el registro
                        rcn.setImagen(this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                        rcn.setLote(this.lote);
                        rcn.setFechaDigitalizacion(this.fechaDig);
                        rcn.setUsuarioImagen((String) super.getFromSession("login"));
                        jpaRcn.edit(rcn, rcn.getIdRCN());
                        imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                    }
                }

                if (this.incTipo2Seleccionados.get(i).getTabla().contains("Sirc")) {
                    ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(this.incTipo2Seleccionados.get(i).getSerial(), this.incTipo2Seleccionados.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), this.incTipo2Seleccionados.get(i).getTipoRC());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(this.incTipo2Seleccionados.get(i).getSerial()) && elemento.getTipoRC().equals(this.incTipo2Seleccionados.get(i).getTipoRC())) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(this.incTipo2Seleccionados.get(i).getSerial()) && elemento.getTipoRC().equals(this.incTipo2Seleccionados.get(i).getTipoRC())) {
                            recorrer.remove();
                        }
                    }

                    if (actSirc == null) {
                        actSirc = new ActualizacionesSirc();
                        actSirc.setCodOficina(this.oficinaUsuario.getCodOficina());
                        actSirc.setSerial(this.incTipo2Seleccionados.get(i).getSerial());
                        actSirc.setFechaInscripcion(this.incTipo2Seleccionados.get(i).getFechaInscripcion());
                        actSirc.setTipoRC(this.incTipo2Seleccionados.get(i).getTipoRC());
                        actSirc.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                        actSirc.setFechaYHoraGrabacion(new Date());
                        actSirc.setUsuario((String) super.getFromSession("login"));
                        actSirc.setIpUsuario(super.getIpClient());
                        jpaActualizacionesSirc.create(actSirc);
                        actSirc = buscarSerialActualizacionesSirc(this.incTipo2Seleccionados.get(i).getSerial(), this.incTipo2Seleccionados.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), this.incTipo2Seleccionados.get(i).getTipoRC());
                    }
                    if (actSirc.getImagen() != null) {
                        InconsistenciaImagen inconsistenciaImagen = new InconsistenciaImagen();
                        inconsistenciaImagen.setCodOficina(this.oficinaUsuario);
                        inconsistenciaImagen.setLote(this.lote);
                        inconsistenciaImagen.setFechaDigitalizacion(this.fechaDig);
                        inconsistenciaImagen.setTipo(3);
                        inconsistenciaImagen.setImagen(this.incTipo2Seleccionados.get(i).getImagen());
                        inconsistenciaImagen.setSerial(this.incTipo2Seleccionados.get(i).getSerial());
                        inconsistenciaImagen.setFechaInscripcion(this.incTipo2Seleccionados.get(i).getFechaInscripcion());
                        inconsistenciaImagen.setNombreInscrito(this.incTipo2Seleccionados.get(i).getNombreInscrito());
                        inconsistenciaImagen.setTipoRC(this.incTipo2Seleccionados.get(i).getTipoRC());
                        inconsistenciaImagen.setTabla(this.incTipo2Seleccionados.get(i).getTabla());
                        inconsistenciaImagen.setTexto(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "vinimg.error.imagenexistente"));
                        inconsistenciaImagen.setOrden(this.incTipo2Seleccionados.get(i).getOrden());
                        inconsistenciaImagen.setImagenExistente(actSirc.getImagen());
                        totalInc++;
                        inconsistenciaImagen.setId(totalInc);
                        incTipo3.add(inconsistenciaImagen);
                        this.verTipo3 = true;
                    } else {
                        //actualizar el registro
                        actSirc.setImagen(this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                        actSirc.setLote(this.lote);
                        actSirc.setFechaDigitalizacion(this.fechaDig);
                        actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                        jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                        imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo2Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                    }
                }
            }

            presentarInconsistencias();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.procesardup", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*
     * Presentar resultados de imágenes ya existentes
     */
    public void procesarExistentes() {
        if (this.incTipo3Seleccionados.isEmpty()) {
            presentarInconsistencias();
            return;
        }

        try {
            JpaGenericController<ActualizacionesSirc> jpaActualizacionesSirc = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class);
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            for (int i = 0; i < this.incTipo3Seleccionados.size(); i++) {
                //validar archico  encontrado
                File imagen = new File(this.rutaCarga + "/tmp/" + this.incTipo3Seleccionados.get(i).getImagen());
                if (this.incTipo3Seleccionados.get(i).getTabla().equals("Rcd")) {
                    Rcd rcd = jpaRcd.find(this.incTipo3Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcd.getSerial()) && elemento.getTipoRC().equals("RCD")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcd.getSerial()) && elemento.getTipoRC().equals("RCD")) {
                            recorrer.remove();
                        }
                    }

                    //actualizar el registro
                    rcd.setImagen(this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                    rcd.setLote(this.lote);
                    rcd.setFechaDigitalizacion(this.fechaDig);
                    rcd.setUsuarioImagen((String) super.getFromSession("login"));
                    jpaRcd.edit(rcd, rcd.getIdRCD());
                    imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                }

                if (this.incTipo3Seleccionados.get(i).getTabla().equals("Rcm")) {
                    Rcm rcm = jpaRcm.find(this.incTipo3Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcm.getSerial()) && elemento.getTipoRC().equals("RCM")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcm.getSerial()) && elemento.getTipoRC().equals("RCM")) {
                            recorrer.remove();
                        }
                    }

                    //actualizar el registro
                    rcm.setImagen(this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                    rcm.setLote(this.lote);
                    rcm.setFechaDigitalizacion(this.fechaDig);
                    rcm.setUsuarioImagen((String) super.getFromSession("login"));
                    jpaRcm.edit(rcm, rcm.getIdRCM());
                    imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                }

                if (this.incTipo3Seleccionados.get(i).getTabla().equals("Rcn")) {
                    Rcn rcn = jpaRcn.find(this.incTipo3Seleccionados.get(i).getIdTabla());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcn.getSerial()) && elemento.getTipoRC().equals("RCN")) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(rcn.getSerial()) && elemento.getTipoRC().equals("RCN")) {
                            recorrer.remove();
                        }
                    }

                    //actualizar el registro
                    rcn.setImagen(this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                    rcn.setLote(this.lote);
                    rcn.setFechaDigitalizacion(this.fechaDig);
                    rcn.setUsuarioImagen((String) super.getFromSession("login"));
                    jpaRcn.edit(rcn, rcn.getIdRCN());
                    imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));
                }

                if (this.incTipo3Seleccionados.get(i).getTabla().contains("Sirc")) {
                    ActualizacionesSirc actSirc = buscarSerialActualizacionesSirc(this.incTipo3Seleccionados.get(i).getSerial(), this.incTipo3Seleccionados.get(i).getFechaInscripcion(), new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")), this.oficinaUsuario.getCodOficina(), this.incTipo3Seleccionados.get(i).getTipoRC());

                    //borrar los elementos actuales
                    Iterator<InconsistenciaImagen> recorrer = this.incTipo2.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(actSirc.getSerial()) && elemento.getTipoRC().equals(this.incTipo3Seleccionados.get(i).getTipoRC())) {
                            recorrer.remove();
                        }
                    }

                    recorrer = this.incTipo3.iterator();
                    while (recorrer.hasNext()) {
                        InconsistenciaImagen elemento = recorrer.next();
                        if (elemento.getSerial().equals(actSirc.getSerial()) && elemento.getTipoRC().equals(this.incTipo3Seleccionados.get(i).getTipoRC())) {
                            recorrer.remove();
                        }
                    }

                    //actualizar el registro
                    actSirc.setImagen(this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif");
                    actSirc.setLote(this.lote);
                    actSirc.setFechaDigitalizacion(this.fechaDig);
                    actSirc.setUsuarioImagen((String) super.getFromSession("login"));
                    jpaActualizacionesSirc.edit(actSirc, actSirc.getIdactualizacionesSirc());
                    imagen.renameTo(new File(this.rutaCarga + "/" + this.incTipo3Seleccionados.get(i).getImagen().replaceAll(".tif", "") + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy") + ".tif"));

                }
            }

            presentarInconsistencias();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.procesarex", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /*
     * Exportar datos de inconsistencias
     */
    public void exportarDatos() {

        FileWriter archivo = null;
        PrintWriter pw = null;
        String linea;
        try {
            if (incTipo1.size() > 0 || incTipo2.size() > 0 || incTipo3.size() > 0) {
                archivo = new FileWriter(this.rutaCarga + "/INC_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy_HH mm") + ".txt");
                pw = new PrintWriter(archivo);

                pw.println(this.lote + ";" + DateOperations.getFechaFormateada(this.fechaDig, "ddMMyyyy") + ";");

                //Linea de encabezado
                pw.println("Inconsistencia;Imagen;Serial;fecha Inscripción;Tipo Registro;Nombre Inscrito/Contrayente;Imagen Existente;");
                for (int i = 0; i < incTipo1.size(); i++) {
                    linea = incTipo1.get(i).getTexto() == null ? "" : incTipo1.get(i).getTexto() + ";";
                    linea += incTipo1.get(i).getImagen() == null ? "" : incTipo1.get(i).getImagen() + ";";
                    linea += incTipo1.get(i).getSerial() == null ? "" : incTipo1.get(i).getSerial() + ";";
                    linea += incTipo1.get(i).getFechaInscripcion() == null ? "" : DateOperations.getFechaFormateada(incTipo1.get(i).getFechaInscripcion(), "ddMMyyyy") + ";";
                    linea += incTipo1.get(i).getTipoRC() == null ? "" : incTipo1.get(i).getTipoRC() + ";";
                    linea += incTipo1.get(i).getNombreInscrito() == null ? "" : incTipo1.get(i).getNombreInscrito() + ";";
                    linea += incTipo1.get(i).getImagenExistente() == null ? "" : incTipo1.get(i).getImagenExistente() + ";";
                    pw.println(linea);
                }

                for (int i = 0; i < incTipo2.size(); i++) {
                    linea = incTipo2.get(i).getTexto() == null ? "" : incTipo2.get(i).getTexto() + ";";
                    linea += incTipo2.get(i).getImagen() == null ? "" : incTipo2.get(i).getImagen() + ";";
                    linea += incTipo2.get(i).getSerial() == null ? "" : incTipo2.get(i).getSerial() + ";";
                    linea += incTipo2.get(i).getFechaInscripcion() == null ? "" : DateOperations.getFechaFormateada(incTipo2.get(i).getFechaInscripcion(), "ddMMyyyy") + ";";
                    linea += incTipo2.get(i).getTipoRC() == null ? "" : incTipo2.get(i).getTipoRC() + ";";
                    linea += incTipo2.get(i).getNombreInscrito() == null ? "" : incTipo2.get(i).getNombreInscrito() + ";";
                    linea += incTipo2.get(i).getImagenExistente() == null ? "" : incTipo2.get(i).getImagenExistente() + ";";
                    pw.println(linea);
                }

                for (int i = 0; i < incTipo3.size(); i++) {
                    linea = incTipo3.get(i).getTexto() == null ? "" : incTipo3.get(i).getTexto() + ";";
                    linea += incTipo3.get(i).getImagen() == null ? "" : incTipo3.get(i).getImagen() + ";";
                    linea += incTipo3.get(i).getSerial() == null ? "" : incTipo3.get(i).getSerial() + ";";
                    linea += incTipo3.get(i).getFechaInscripcion() == null ? "" : DateOperations.getFechaFormateada(incTipo3.get(i).getFechaInscripcion(), "ddMMyyyy") + ";";
                    linea += incTipo3.get(i).getTipoRC() == null ? "" : incTipo3.get(i).getTipoRC() + ";";
                    linea += incTipo3.get(i).getNombreInscrito() == null ? "" : incTipo3.get(i).getNombreInscrito() + ";";
                    linea += incTipo3.get(i).getImagenExistente() == null ? "" : incTipo3.get(i).getImagenExistente() + ";";
                    pw.println(linea);
                }

                archivo.close();

                //mover el archivo de texto
                File archivotxt = new File(this.rutaCarga + "/tmp/" + this.archivoTxt);
                archivotxt.renameTo(new File(this.rutaCarga + "/" + this.archivoTxt.substring(0, this.archivoTxt.indexOf(".txt")) + "_" + DateOperations.getFechaFormateada(new Date(), "ddMMyyyy HH mm") + ".txt"));
            }

            this.proceso = "VL-8";

        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "vinimg.error.procesarex", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }

    }

    /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @param estado Estado
     * @param oficina Oficina
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<Rcd> buscarSerialRCD(String serial, Estados estado, Oficina oficina) {
        JpaGenericController<Rcd> rcdDao = new JpaGenericController<Rcd>(Rcd.class, JpaGenericController.SRCW);
        String[] params = {"serial", "estadoProceso", "oficina"};
        List<Rcd> rcd = rcdDao.findQuery("Rcd.findBySerialEstadoOficina", params, serial, estado, oficina);
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla SircRCD
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     *
     * @param serial Número de serial a buscar
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<SircRCD> buscarSerialSircRCD(String serial, List<String> estado, String oficina) {
        List<SircRCD> sircRcd = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficinaUsuario, this.usuario);
            String[] params = {"serial", "estado", "oficina"};
            sircRcd = rcdDao.findQuery("SircRCD.findBySerialInEstadoOficina", params, getSerialSIRC(serial), estado, oficina);
        } else {
            try {
                sircRcd = ConsultarWebServiceRCD.buscarSircRCDSerial(serial, oficina, Adaptador.adaptaListaEstadosSrcw(estado));

            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRcd;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * @param serial Número de serial a buscar
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<Rcm> buscarSerialRCM(String serial, Estados estado, Oficina oficina) {
        JpaGenericController<Rcm> rcmDao = new JpaGenericController<Rcm>(Rcm.class, JpaGenericController.SRCW);
        String[] params = {"serial", "estadoProceso", "oficina"};
        List<Rcm> rcm = rcmDao.findQuery("Rcm.findBySerialEstadoOficina", params, serial, estado, oficina);
        return rcm;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice</li>
     * </ul>
     * <p>José Polo - 2017-09-18.</p>
     *
     * @param serial Número de serial a buscar
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<SircRCM> buscarSerialSircRCM(String serial, List<String> estado, String oficina) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCM> rcmDao = new SircGenericController<SircRCM>(SircRCM.class, this.oficinaUsuario, this.usuario);
            String[] params = {"serial", "estado", "oficina"};
            List<SircRCM> rcm = rcmDao.findQuery("SircRCM.findBySerialInEstadoOficina", params, getSerialSIRC(serial), estado, oficina);
            return rcm;

        } else {
            List<SircRCM> sircRCMList = null;
            try {
                sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, oficina, Adaptador.adaptaListaEstadosSrcw(estado));
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCMList;
        }
    }

    /**
     * Valida si existe el serial en la tabla RCN
     *
     * @param serial Número de serial a buscar
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<Rcn> buscarSerialRCN(String serial, Estados estado, Oficina oficina) {
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class, JpaGenericController.SRCW);
        String[] params = {"serial", "estadoProceso", "oficina"};
        List<Rcn> rcn = rcnDao.findQuery("Rcn.findBySerialEstadoOficina", params, serial, estado, oficina);
        return rcn;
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
     * @param serial Número de serial a buscar
     * @param estado Estado del proceso
     * @param oficina Oficina
     * @return El objeto SircRCNNip con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<SircRCNNip> buscarSerialSircRCNNip(String serial, List<String> estado, String oficina) {
        List<SircRCNNip> sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficinaUsuario, this.usuario);
            String[] params = {"serial", "estado", "oficina"};
            sircRCN = sircRCNDao.findQuery("SircRCNNip.findBySerialInEstadoOficina", params, getSerialSIRC(serial), estado, oficina);
        } else {
            try {
                sircRCN = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, oficina, Adaptador.adaptaListaEstadosSrcw(estado));
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCN == null) {
            sircRCN = new ArrayList<SircRCNNip>();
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
     * @param serial Número de serial a buscar
     * @param oficina Oficina
     * @return El objeto SircRCNNuip con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public List<SircRCNNuip> buscarSerialSircRCNNuip(String serial, String oficina) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            List<String> estado = Arrays.asList(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"), PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO"));
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficinaUsuario, this.usuario);
            String[] params = {"serial", "estado", "oficina"};
            List<SircRCNNuip> sircRCN = sircRCNDao.findQuery("SircRCNNuip.findBySerialInEstadoOficina", params, getSerialSIRC(serial), estado, oficina);
            return sircRCN;

        } else {
            List<SircRCNNuip> sircRCNList = null;
            List<String> estados = Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_REEMPLAZADO_VALIDO);
            try {
                sircRCNList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, oficina, estados);
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCNList;
        }
    }

    /**
     * Valida si existe el serial en la tabla actualizacionesSirc
     *
     * @param serial Número del serial a buscar
     * @param fechaInscripcion Fecha de inscripción
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public ActualizacionesSirc buscarSerialActualizacionesSirc(String serial, Date fechaInscripcion, Estados estado, String oficina, String tipoRC) {
        ActualizacionesSirc actSirc = null;
        JpaGenericController<ActualizacionesSirc> actSircDao = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estado", "oficina", "tiporc"};
        actSirc = actSircDao.find("ActualizacionesSirc.findBySerialFchInsEstadoOficinaTipo", params, serial, fechaInscripcion, estado, oficina, tipoRC);
        return actSirc;
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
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

    /**
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Getter de variable de clase
     */
    public String getLote() {
        return lote;
    }

    /**
     * Getter de variable de clase
     */
    public Date getFechaDig() {
        return fechaDig;
    }

    /**
     * Getter de variable de clase
     */
    public List<InconsistenciaImagen> getIncTipo1() {
        return incTipo1;
    }

    /**
     * Getter de variable de clase
     */
    public List<InconsistenciaImagen> getIncTipo2() {
        return incTipo2;
    }

    /**
     * Getter de variable de clase
     */
    public List<InconsistenciaImagen> getIncTipo3() {
        return incTipo3;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getVerTipo1() {
        return verTipo1;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getVerTipo2() {
        return verTipo2;
    }

    /**
     * Getter de variable de clase
     */
    public Boolean getVerTipo3() {
        return verTipo3;
    }

    /**
     * Getter de variable de clase
     */
    public List<InconsistenciaImagen> getIncTipo2Seleccionados() {
        return incTipo2Seleccionados;
    }

    /**
     * Getter de variable de clase
     */
    public List<InconsistenciaImagen> getIncTipo3Seleccionados() {
        return incTipo3Seleccionados;
    }

    /**
     * Setter de variable de clase
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Setter de variable de clase
     *
     * @param lote variable de clase
     */
    public void setLote(String lote) {
        this.lote = lote;
    }

    /**
     * Setter de variable de clase
     *
     * @param fechaDig variable de clase
     */
    public void setFechaDig(Date fechaDig) {
        this.fechaDig = fechaDig;
    }

    /**
     * Setter de variable de clase
     *
     * @param incTipo1 variable de clase
     */
    public void setIncTipo1(List<InconsistenciaImagen> incTipo1) {
        this.incTipo1 = incTipo1;
    }

    /**
     * Setter de variable de clase
     *
     * @param incTipo2 variable de clase
     */
    public void setIncTipo2(List<InconsistenciaImagen> incTipo2) {
        this.incTipo2 = incTipo2;
    }

    /**
     * Setter de variable de clase
     *
     * @param incTipo3 variable de clase
     */
    public void setIncTipo3(List<InconsistenciaImagen> incTipo3) {
        this.incTipo3 = incTipo3;
    }

    /**
     * Setter de variable de clase
     *
     * @param verTipo1 variable de clase
     */
    public void setVerTipo1(Boolean verTipo1) {
        this.verTipo1 = verTipo1;
    }

    /**
     * Setter de variable de clase
     *
     * @param verTipo2 variable de clase
     */
    public void setVerTipo2(Boolean verTipo2) {
        this.verTipo2 = verTipo2;
    }

    /**
     * Setter de variable de clase
     *
     * @param verTipo3 variable de clase
     */
    public void setVerTipo3(Boolean verTipo3) {
        this.verTipo3 = verTipo3;
    }

    /**
     * Setter de variable de clase
     *
     * @param incTipo2Seleccionados variable de clase
     */
    public void setIncTipo2Seleccionados(List<InconsistenciaImagen> incTipo2Seleccionados) {
        this.incTipo2Seleccionados = incTipo2Seleccionados;
    }

    /**
     * Setter de variable de clase
     *
     * @param incTipo3Seleccionados variable de clase
     */
    public void setIncTipo3Seleccionados(List<InconsistenciaImagen> incTipo3Seleccionados) {
        this.incTipo3Seleccionados = incTipo3Seleccionados;
    }

}
