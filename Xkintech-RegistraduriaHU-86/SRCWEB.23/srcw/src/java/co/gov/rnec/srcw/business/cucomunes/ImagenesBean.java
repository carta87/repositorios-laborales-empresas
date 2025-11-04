/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.apache.commons.io.IOUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

/**
 * Se encarga de almacenar y obtener las imagenes relacionadas con la tabla
 * "capturafirmahuelladigital"
 *
 * @author leidy
 */
@ManagedBean
@ViewScoped
@Deprecated
public class ImagenesBean implements Serializable {

    private JpaGenericController<Capturafirmahuelladigital> facadeCapturaFirmaHuellaDigital;
    private final static String[] hexSymbols = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    public final static int BITS_PER_HEX_DIGIT = 4;
    private final String RUTA_FIRMA_HUELLA = PropertyGetter.getConfigProperty("RUTA_FIRMA_HUELLA");
    private final String RUTA_IMAGENES_TEMP_JASPER = PropertyGetter.getConfigProperty("RUTA_IMAGENES_TEMP_JASPER");

    // <editor-fold desc="Declarar Variables Firma" defaultstate="collapsed">
    private String firmaPosInicial;
    private String firmaLongitud;
    private UploadedFile firmaUploadedFile;
    private InputStream firmaInputStream;
    private int firmaIdImagenABuscar;
    private Capturafirmahuelladigital firmaCaptura;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables Huella" defaultstate="collapsed">
    private String huellaPosInicial;
    private String huellaLongitud;
    private UploadedFile huellaUploadedFile;
    private InputStream huellaInputStream;
    private int huellaIdImagenABuscar;
    private Capturafirmahuelladigital huellaCaptura;
    // </editor-fold>

    // <editor-fold desc="Inicializar" defaultstate="collapsed">
    /**
     * Creates a new instance of ImagenesBean
     */
    public ImagenesBean() {
    }

    @PostConstruct
    public void inicializarBean() {
        facadeCapturaFirmaHuellaDigital = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
    }
    // </editor-fold>

    // <editor-fold desc="Imagen Firma" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Firma" defaultstate="collapsed">
    public void cargarImagenFirma(FileUploadEvent event) {
        firmaUploadedFile = event.getFile();
        // lanzarMensajeInformacion("La imagen " + firmaUploadedFile.getFileName() + " se cargo correctemente");
        if (firmaUploadedFile != null) {
            try {
                firmaInputStream = firmaUploadedFile.getInputstream();
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            //   lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Imagen Firma" defaultstate="collapsed">
    public void guardarImagenFirma(String numeroIdentificacion, String huellaActiva) {
        if (firmaUploadedFile != null && firmaInputStream != null) {
            guardarImagenFirmaEnArchivoDat(numeroIdentificacion, huellaActiva);
            //lanzarMensajeInformacion("La imagen se guardo correctamente");
        } else {
            // lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    public void guardarImagenEnArchivoDat(String rutaArchivoDat, InputStream inputStreamImagen) {
        if (rutaArchivoDat != null && inputStreamImagen != null) {
            String contenido = "";
            long totalLengt = 0;
            try {
                //Guardar la imagen en el archivo DAT            
                File fileArchivoDat = new File(rutaArchivoDat);//Archivo
                if (!fileArchivoDat.exists()) {
                    fileArchivoDat.createNewFile();
                } else {
                    BufferedReader brArchivoDat = new BufferedReader(new FileReader(fileArchivoDat));
                    String sCurrentLine;
                    while ((sCurrentLine = brArchivoDat.readLine()) != null) {
                        contenido += sCurrentLine;
                    }
                    brArchivoDat.close();
                }
                BufferedWriter bwArchivoDat = new BufferedWriter(new FileWriter(fileArchivoDat, true));
                byte[] bytes = new byte[800];
                int value;
                do {
                    value = inputStreamImagen.read(bytes);
                    String str = toHexFromBytes(bytes);
                    totalLengt += str.length();
                    bwArchivoDat.write(str);
                } while (value != -1);
                inputStreamImagen.close();
                bwArchivoDat.flush();
                int posInicialL = contenido.length();
                int longitudL = (int) totalLengt;

            } catch (FileNotFoundException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void guardarImagenFirmaEnArchivoDat(String numeroIdentificacion, String huellaActiva) {
        String rutaArchivoDat = obtenerRutaArchivoDat();
        if (rutaArchivoDat != null) {
            String contenido = "";
            long totalLengt = 0;
            try {
                //Guardar la imagen en el archivo DAT            
                File dumpFile = new File(rutaArchivoDat);//Archivo
                if (!dumpFile.exists()) {
                    dumpFile.createNewFile();
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "posicion Inicial 0");
                } else {
                    BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                    String sCurrentLine;
                    while ((sCurrentLine = br.readLine()) != null) {
                        contenido += sCurrentLine;
                    }
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "posicion Inicial {0}", contenido.length());
                    br.close();
                }
                BufferedWriter addDump = new BufferedWriter(new FileWriter(dumpFile, true));
                byte[] bytes = new byte[800];
                int value;
                do {
                    value = firmaInputStream.read(bytes);
                    String str = toHexFromBytes(bytes);
                    totalLengt += str.length();
                    addDump.write(str);
                } while (value != -1);
                firmaInputStream.close();
                addDump.flush();
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Longitud {0}", totalLengt);
                int posInicialL = contenido.length();
                int longitudL = (int) totalLengt;
                //Guardar la imagen en base de datos
                guardarFirmaBD(posInicialL, longitudL, numeroIdentificacion, huellaActiva);
            } catch (FileNotFoundException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void guardarFirmaBD(int posInicialL, int longtudL, String numeroIdentificacion, String huellaActiva) {
        String rutaArchivoDat = obtenerRutaArchivoDat();
        if (rutaArchivoDat != null) {
            String posIni = Integer.toString(posInicialL);
            String logi = Integer.toString(longtudL);
            firmaCaptura = new Capturafirmahuelladigital();
            firmaCaptura.setNumeroIdentificacion(numeroIdentificacion);
            firmaCaptura.setPosicionInicial(posIni);
            firmaCaptura.setLongitud(logi);
            firmaCaptura.setNombreArchivo(rutaArchivoDat);
            firmaCaptura.setTipoImagen("F");
            firmaCaptura.setFechaCarga(Calendar.getInstance().getTime());
            try {
                facadeCapturaFirmaHuellaDigital.create(firmaCaptura);
            } catch (Exception ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma BD" defaultstate="collapsed">
    public void obtenerImagenFirmaBaseDatos(Integer idImagenFirmaHuellaDigital) {
        String namedQuery = "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital";
        String[] parametros = {"idImagenFirmaHuellaDigital"};
        Object[] valores = {idImagenFirmaHuellaDigital};
        List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
            firmaCaptura = capturaFirmaHuellaDigitalList.get(0);
            int idFirmaEncontrada = firmaCaptura.getIdImagenFirmaHuellaDigital();
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Carga la imagen de firma de CapturaFirmaHuellaDigital con id {0}", idFirmaEncontrada);
            firmaPosInicial = firmaCaptura.getPosicionInicial();
            firmaLongitud = firmaCaptura.getLongitud();
        } else {
            firmaPosInicial = "0";
            firmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontra una imagen para este registro ");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturafirmahuelladigital con id {0}", idImagenFirmaHuellaDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma BD 2" defaultstate="collapsed">
    public void obtenerImagenFirmaBaseDatos2(String numeroIdentificacion) {
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacion";
        String[] parametros = {"numeroIdentificacion", "tipoImagen", "tipoIdentificacion"};
        Object[] valores = {numeroIdentificacion, "F", "CC"};
        List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
            firmaCaptura = capturaFirmaHuellaDigitalList.get(0);
            int idFirmaEncontrada = firmaCaptura.getIdImagenFirmaHuellaDigital();
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Carga la imagen de firma de CapturaFirmaHuellaDigital con id {0}", idFirmaEncontrada);
            firmaPosInicial = firmaCaptura.getPosicionInicial();
            firmaLongitud = firmaCaptura.getLongitud();
        } else {
            firmaPosInicial = "0";
            firmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro la imagen de la firma para "
                    + "el numero de documento " + numeroIdentificacion);
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro la imagen de la firma para el numero de "
                    + "documento {0}", numeroIdentificacion);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener InputStream Firma" defaultstate="collapsed">
    public InputStream obtenerInputStreamFirma(Integer idImagenFirmaHuellaDigital) {
        obtenerImagenFirmaBaseDatos(idImagenFirmaHuellaDigital);
        return obtenerInputStreamImagen(firmaPosInicial, firmaLongitud);
    }

    public InputStream obtenerInputStreamFirma2(String numeroIdentificacion) {
        obtenerImagenFirmaBaseDatos2(numeroIdentificacion);
        return obtenerInputStreamImagen(firmaPosInicial, firmaLongitud);
    }
    // </editor-fold>

    // <editor-fold desc="Limpiar Imagen Firma" defaultstate="collapsed">
    public void limpiarImagenFirma() {
        firmaCaptura = new Capturafirmahuelladigital();
        firmaPosInicial = "0";
        firmaLongitud = "0";
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters Firma" defaultstate="collapsed">
    public String getFirmaPosInicial() {
        return firmaPosInicial;
    }

    public void setFirmaPosInicial(String firmaPosInicial) {
        this.firmaPosInicial = firmaPosInicial;
    }

    public String getFirmaLongitud() {
        return firmaLongitud;
    }

    public void setFirmaLongitud(String firmaLongitud) {
        this.firmaLongitud = firmaLongitud;
    }

    public UploadedFile getFirmaUploadedFile() {
        return firmaUploadedFile;
    }

    public void setFirmaUploadedFile(UploadedFile firmaUploadedFile) {
        this.firmaUploadedFile = firmaUploadedFile;
    }

    public InputStream getFirmaInputStream() {
        return firmaInputStream;
    }

    public void setFirmaInputStream(InputStream firmaInputStream) {
        this.firmaInputStream = firmaInputStream;
    }

    public int getFirmaIdImagenABuscar() {
        return firmaIdImagenABuscar;
    }

    public void setFirmaIdImagenABuscar(int firmaIdImagenABuscar) {
        this.firmaIdImagenABuscar = firmaIdImagenABuscar;
    }

    public Capturafirmahuelladigital getFirmaCaptura() {
        return firmaCaptura;
    }

    public void setFirmaCaptura(Capturafirmahuelladigital firmaCaptura) {
        this.firmaCaptura = firmaCaptura;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Imagen Huella" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Huella" defaultstate="collapsed">
    public void cargarImagenHuella(FileUploadEvent event) {
        huellaUploadedFile = event.getFile();
        // lanzarMensajeInformacion("La imagen " + huellaUploadedFile.getFileName() + " se cargo correctemente");
        if (huellaUploadedFile != null) {
            try {
                huellaInputStream = huellaUploadedFile.getInputstream();
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            //   lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Imagen Huella" defaultstate="collapsed">
    public void guardarImagenHuella(String numeroIdentificacion, String huellaActiva) {
        if (huellaUploadedFile != null && huellaInputStream != null) {
            guardarImagenHuellaEnArchivoDat(numeroIdentificacion, huellaActiva);
            //lanzarMensajeInformacion("La imagen se guardo correctamente");
        } else {
            //  lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenHuellaEnArchivoDat(String numeroIdentificacion, String huellaActiva) {
        String rutaArchivoDat = obtenerRutaArchivoDat();
        if (rutaArchivoDat != null) {
            String datosArchivoDump = "datosDump";
            String contenido = "";
            long totalLengt = 0;
            try {
                //Guardar la imagen en el archivo DAT            
                StringBuilder datosArchivo = new StringBuilder(huellaUploadedFile.getFileName());
                File dumpFile = new File(rutaArchivoDat);//Archivo
                File datosArchivoFile = new File(datosArchivoDump);
                if (!dumpFile.exists()) {
                    dumpFile.createNewFile();
                    datosArchivo.append("; 0");
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "posicion Inicial 0");
                } else {
                    BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                    String sCurrentLine;
                    while ((sCurrentLine = br.readLine()) != null) {
                        contenido += sCurrentLine;
                    }
                    datosArchivo.append("; ").append(contenido.length());
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "posicion Inicial {0}", contenido.length());
                    br.close();
                }
                BufferedWriter addDump = new BufferedWriter(new FileWriter(dumpFile, true));
                byte[] bytes = new byte[800];
                int value;
                do {
                    value = huellaInputStream.read(bytes);
                    String str = toHexFromBytes(bytes);
                    totalLengt += str.length();
                    addDump.write(str);
                } while (value != -1);
                huellaInputStream.close();
                addDump.flush();
                datosArchivo.append("; ").append(totalLengt);
                BufferedWriter addDatos = new BufferedWriter(new FileWriter(datosArchivoFile, true));
                addDatos.write("\n" + datosArchivo.toString());
                addDatos.flush();
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Longitud {0}", totalLengt);
                int posInicialL = contenido.length();
                int longitudL = (int) totalLengt;
                //Guardar la imagen en base de datos
                guardarHuellaBD(posInicialL, longitudL, numeroIdentificacion, huellaActiva);
            } catch (FileNotFoundException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void guardarHuellaBD(int posInicialL, int longtudL, String numeroIdentificacion, String huellaActiva) {
        String rutaArchivoDat = obtenerRutaArchivoDat();
        if (rutaArchivoDat != null) {
            String posIni = Integer.toString(posInicialL);
            String logi = Integer.toString(longtudL);
            huellaCaptura = new Capturafirmahuelladigital();
            huellaCaptura.setNumeroIdentificacion(numeroIdentificacion);
            huellaCaptura.setPosicionInicial(posIni);
            huellaCaptura.setLongitud(logi);
            huellaCaptura.setNombreArchivo(rutaArchivoDat);
            huellaCaptura.setTipoImagen("H");
            huellaCaptura.setFechaCarga(Calendar.getInstance().getTime());
            try {
                facadeCapturaFirmaHuellaDigital.create(huellaCaptura);
            } catch (Exception ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Huella BD" defaultstate="collapsed">
    public void obtenerImagenHuellaBaseDatos(Integer idImagenHuellaHuellaDigital) {
        String namedQuery = "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital";
        String[] parametros = {"idImagenFirmaHuellaDigital"};
        Object[] valores = {idImagenHuellaHuellaDigital};
        List<Capturafirmahuelladigital> capturaHuellaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaHuellaHuellaDigitalList != null && !capturaHuellaHuellaDigitalList.isEmpty()) {
            huellaCaptura = capturaHuellaHuellaDigitalList.get(0);
            int idHuellaEncontrada = huellaCaptura.getIdImagenFirmaHuellaDigital();
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Carga la imagen de huella de CapturaFirmaHuellaDigital con id {0}", idHuellaEncontrada);
            huellaPosInicial = huellaCaptura.getPosicionInicial();
            huellaLongitud = huellaCaptura.getLongitud();
        } else {
            huellaPosInicial = "0";
            huellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una firma para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturahuellahuelladigital con id {0}", idImagenHuellaHuellaDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Huella BD 2" defaultstate="collapsed">
    public void obtenerImagenHuellaBaseDatos2(String numeroIdentificacion) {
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacion";
        String[] parametros = {"numeroIdentificacion", "tipoImagen", "tipoIdentificacion"};
        Object[] valores = {numeroIdentificacion, "H", "CC"};
        List<Capturafirmahuelladigital> capturaHuellaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaHuellaHuellaDigitalList != null && !capturaHuellaHuellaDigitalList.isEmpty()) {
            huellaCaptura = capturaHuellaHuellaDigitalList.get(0);
            int idHuellaEncontrada = huellaCaptura.getIdImagenFirmaHuellaDigital();
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Carga la imagen de huella de CapturaFirmaHuellaDigital con id {0}", idHuellaEncontrada);
            huellaPosInicial = huellaCaptura.getPosicionInicial();
            huellaLongitud = huellaCaptura.getLongitud();
        } else {
            huellaPosInicial = "0";
            huellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro la imagen de la huella para el numero de documento " + numeroIdentificacion);
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro la imagen de la huella para el numero de documento {0}", numeroIdentificacion);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener InputStream Huella" defaultstate="collapsed">
    public InputStream obtenerInputStreamHuella(Integer idImagenFirmaHuellaDigital) {
        obtenerImagenHuellaBaseDatos(idImagenFirmaHuellaDigital);
        return obtenerInputStreamImagen(huellaPosInicial, huellaLongitud);
    }

    public InputStream obtenerInputStreamHuellaPorNumId(String numeroIdentificacion) {
        obtenerImagenHuellaBaseDatos2(numeroIdentificacion);
        return obtenerInputStreamImagen(huellaPosInicial, huellaLongitud);
    }
    // </editor-fold>

    // <editor-fold desc="Limpiar Imagen Huella" defaultstate="collapsed">
    public void limpiarImagenHuella() {
        huellaCaptura = new Capturafirmahuelladigital();
        huellaPosInicial = "0";
        huellaLongitud = "0";
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters Huella" defaultstate="collapsed">
    public String getHuellaPosInicial() {
        return huellaPosInicial;
    }

    public void setHuellaPosInicial(String huellaPosInicial) {
        this.huellaPosInicial = huellaPosInicial;
    }

    public String getHuellaLongitud() {
        return huellaLongitud;
    }

    public void setHuellaLongitud(String huellaLongitud) {
        this.huellaLongitud = huellaLongitud;
    }

    public UploadedFile getHuellaUploadedFile() {
        return huellaUploadedFile;
    }

    public void setHuellaUploadedFile(UploadedFile huellaUploadedFile) {
        this.huellaUploadedFile = huellaUploadedFile;
    }

    public InputStream getHuellaInputStream() {
        return huellaInputStream;
    }

    public void setHuellaInputStream(InputStream huellaInputStream) {
        this.huellaInputStream = huellaInputStream;
    }

    public int getHuellaIdImagenABuscar() {
        return huellaIdImagenABuscar;
    }

    public void setHuellaIdImagenABuscar(int huellaIdImagenABuscar) {
        this.huellaIdImagenABuscar = huellaIdImagenABuscar;
    }

    public Capturafirmahuelladigital getHuellaCaptura() {
        return huellaCaptura;
    }

    public void setHuellaCaptura(Capturafirmahuelladigital huellaCaptura) {
        this.huellaCaptura = huellaCaptura;
    }
    // </editor-fold>
    // </editor-fold>    

    // <editor-fold desc="Utilidades" defaultstate="collapsed">
    // <editor-fold desc="Almacenar Imagen Temporalmente" defaultstate="collapsed">
    /**
     * Almacena una imagen de la tabla capturafirmahuelladigital en el disco
     *
     * @param nombreImagenResultante El nombre con el que va a quedar almacenada
     * la imagen
     * @param idImagenFirmaHuellaDigital El id de la tabla
     * capturafirmahuelladigital
     * @return La ruta de la imagen resultante
     */
    public String almacenarImagenCapturaFirmaHuellaDigital(String nombreImagenResultante, Integer idImagenFirmaHuellaDigital) {
        File carpetaImagenesTemporalesJasper = new File(RUTA_IMAGENES_TEMP_JASPER);
        File carpetaFirmaHuella = new File(RUTA_FIRMA_HUELLA);
        if (carpetaImagenesTemporalesJasper.exists()) {
            if (carpetaFirmaHuella.exists()) {
                String namedQuery2 = "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital";
                String[] parametros2 = {"idImagenFirmaHuellaDigital"};
                Object[] valores2 = {idImagenFirmaHuellaDigital};
                List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery2, parametros2, valores2);
                if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
                    Capturafirmahuelladigital capturafirmahuelladigital = capturaFirmaHuellaDigitalList.get(0);
                    if (obtenerRutaArchivoDat() != null && capturafirmahuelladigital != null) {
                        File dumpFile = new File(obtenerRutaArchivoDat());
                        if (dumpFile.exists()) {
                            try {
                                String rutaImagenResultante = RUTA_IMAGENES_TEMP_JASPER + nombreImagenResultante + ".png";
                                Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Ruta Imagen Temporal Resultante {0}", rutaImagenResultante);
                                OutputStream outputStream = new FileOutputStream(new File(rutaImagenResultante));
                                InputStream inputStream = obtenerInputStreamImagen(capturafirmahuelladigital.getPosicionInicial(), capturafirmahuelladigital.getLongitud());
                                IOUtils.copy(inputStream, outputStream);
                                outputStream.close();
                                return rutaImagenResultante;
                            } catch (FileNotFoundException ex) {
                                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
                            } catch (IOException ex) {
                                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    }
                } else {
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, "No se encontro la imagen correspondiente al id de capturafirmahuelladigital {0}", idImagenFirmaHuellaDigital);
                    lanzarMensajeAdvetencia("No se encontro la imagen correspondiente al id de capturafirmahuelladigital " + idImagenFirmaHuellaDigital);
                }
            } else {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_FIRMA_HUELLA);
                lanzarMensajeAdvetencia("La ruta para del archivo de imagenes no existe");
            }
        } else {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, "No se encontro la ruta {0}", RUTA_IMAGENES_TEMP_JASPER);
            lanzarMensajeAdvetencia("La ruta para almacenar imagenes no existe");
        }
        return null;
    }
    // </editor-fold>    

    // <editor-fold desc="Eliminar Imagen Temporal" defaultstate="collapsed">
    public boolean eliminarImagenTemporal(String rutaImagenTemporal) {
        try {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "Ruta Imagen Temporal {0}", rutaImagenTemporal);
            File archivoImagenTemporal = new File(rutaImagenTemporal);
            return Files.deleteIfExists(archivoImagenTemporal.toPath());
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
    // </editor-fold>    

    // <editor-fold desc="Obtener InputStream Imagen" defaultstate="collapsed">
    private InputStream obtenerInputStreamImagen(String posIni, String longi) {
        if (obtenerRutaArchivoDat() != null) {
            File dumpFile = new File(obtenerRutaArchivoDat());
            if (dumpFile.exists()) {
                try {
                    FileInputStream fis = new FileInputStream(dumpFile);
                    BufferedInputStream inputStream = new BufferedInputStream(fis);
                    byte[] fileBytes = new byte[(int) dumpFile.length()];
                    inputStream.read(fileBytes);
                    inputStream.close();
                    InputStream inputStreamImagen = new ByteArrayInputStream(Arrays.copyOfRange(fileBytes, Integer.parseInt(posIni) - 1, Integer.parseInt(posIni) + Integer.parseInt(longi) - 1));
                    return inputStreamImagen;
                } catch (Exception ex) {
                    Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        return null;
    }
    // </editor-fold>  

    // <editor-fold desc="Obtener Ruta Archivo DAT" defaultstate="collapsed">
    public String obtenerRutaArchivoDat() {
        File carpetaFirmaHuella = new File(RUTA_FIRMA_HUELLA);
        if (carpetaFirmaHuella.exists()) {
            String rutaArchivoDat = RUTA_FIRMA_HUELLA + "loteFirmaHuella.dat";
            return rutaArchivoDat;
        } else {
            lanzarMensajeAdvetencia("No es posible guardar la imagen. La ruta para almacenar imagenes no existe");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.INFO, "No se encontro la ruta {0}", RUTA_FIRMA_HUELLA);
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Convertir Hexadecimal a Bytes" defaultstate="collapsed">
    /**
     * Tomado de: http://stackoverflow.com/questions/1314568/java-file-to-hex
     *
     * @param bytes
     * @return
     */
    private static String toHexFromBytes(final byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return ("");
        }

        // there are 2 hex digits per byte
        StringBuilder hexBuffer = new StringBuilder(bytes.length * 2);

        // for each byte, convert it to hex and append it to the buffer
        for (int i = 0; i < bytes.length; i++) {
            hexBuffer.append(toHexFromByte(bytes[i]));
        }

        return (hexBuffer.toString());
    }
    // </editor-fold>

    // <editor-fold desc="Byte a Hexadecimal" defaultstate="collapsed">
    /**
     * Tomado de: http://stackoverflow.com/questions/1314568/java-file-to-hex
     *
     * @param b
     * @return
     */
    private static String toHexFromByte(final byte b) {
        byte leftSymbol = (byte) ((b >>> BITS_PER_HEX_DIGIT) & 0x0f);
        byte rightSymbol = (byte) (b & 0x0f);

        return (hexSymbols[leftSymbol] + hexSymbols[rightSymbol]);
    }
     // </editor-fold>

    // <editor-fold desc="String a Bytes" defaultstate="collapsed">
    /**
     *
     * Convertir a imagen Tomado de:
     * http://stackoverflow.com/questions/140131/convert-a-string-representation-of-a-hex-dump-to-a-byte-array-using-java
     *
     * @param s
     * @return
     */
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
    // </editor-fold>   

    // <editor-fold desc="Lanzar Mensajes" defaultstate="collapsed">
    private void lanzarMensajeInformacion(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Informacion", mensaje));
    }

    private void lanzarMensajeAdvetencia(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Adverticia", mensaje));
    }
    // </editor-fold>
    // </editor-fold>   

}
