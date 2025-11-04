/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

/**
 *
 * @author Leidy
 */
@ManagedBean
@ViewScoped
@Deprecated
public class ImagenesBeanImplicados implements Serializable {

    private JpaGenericController<Capturafirmahuelladigital> facadeCapturaFirmaHuellaDigital;
    private final static String[] hexSymbols = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    public final static int BITS_PER_HEX_DIGIT = 4;
    private final String RUTA_FIRMA_HUELLA = PropertyGetter.getConfigProperty("RUTA_FIRMA_HUELLA");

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
    @PostConstruct
    public void inicializarBean() {
        facadeCapturaFirmaHuellaDigital = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
    }
    // </editor-fold>

    // <editor-fold desc="Imagen Firma" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Firma" defaultstate="collapsed">
    public void cargarImagenFirma(FileUploadEvent event) {
        firmaUploadedFile = event.getFile();
        lanzarMensajeInformacion("La firma se ha guardado correctamente");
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
    public void guardarImagenFirma(String numeroIdentificacion) {
        if (firmaUploadedFile != null && firmaInputStream != null) {
            guardarImagenFirmaEnArchivoDat(numeroIdentificacion);

        } else {
            // lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenFirmaEnArchivoDat(String numeroIdentificacion) {
        String datosArchivoDump = "datosDump";
        String contenido = "";
        long totalLengt = 0;
        try {

            //Guardar la imagen en el archivo DAT            
            StringBuilder datosArchivo = new StringBuilder(firmaUploadedFile.getFileName());
            File dumpFile = new File(obtenerRutaArchivoDat());//Archivo
            File datosArchivoFile = new File(datosArchivoDump);
            if (!dumpFile.exists()) {
                dumpFile.createNewFile();
                datosArchivo.append("; 0");
                System.out.println("posicion inicial 0");
            } else {
                BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                String sCurrentLine;
                while ((sCurrentLine = br.readLine()) != null) {
                    contenido += sCurrentLine;
                }
                datosArchivo.append("; ").append(contenido.length());
                System.out.println("posicion inicial " + contenido.length());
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
            datosArchivo.append("; ").append(totalLengt);
            BufferedWriter addDatos = new BufferedWriter(new FileWriter(datosArchivoFile, true));
            addDatos.write("\n" + datosArchivo.toString());
            addDatos.flush();
            System.out.println("longitud " + totalLengt);
            int posInicialL = contenido.length();
            int longitudL = (int) totalLengt;

            //Guardar la imagen en base de datos
            guardarFirmaBD(posInicialL, longitudL, numeroIdentificacion);

        } catch (FileNotFoundException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void guardarFirmaBD(int posInicialL, int longtudL, String numeroIdentificacion) {
        String posIni = Integer.toString(posInicialL);
        String logi = Integer.toString(longtudL);
        firmaCaptura = new Capturafirmahuelladigital();

        firmaCaptura.setNumeroIdentificacion(numeroIdentificacion);
        firmaCaptura.setPosicionInicial(posIni);
        firmaCaptura.setLongitud(logi);
        firmaCaptura.setTipoImagen("F");
        firmaCaptura.setFechaCarga(Calendar.getInstance().getTime());
        firmaCaptura.setNombreArchivo(obtenerRutaArchivoDat());

        try {
            facadeCapturaFirmaHuellaDigital.create(firmaCaptura);
        } catch (Exception ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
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
            firmaPosInicial = firmaCaptura.getPosicionInicial();
            firmaLongitud = firmaCaptura.getLongitud();
        } else {
            firmaPosInicial = "0";
            firmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una imagen para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturafirmahuelladigital con id {0}", idImagenFirmaHuellaDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma BD Implicado" defaultstate="collapsed">
    public void obtenerImagenFirmaBaseDatosImplicado(String numeroIdentificacion) {
        List<String> tipoIdentificacion = new ArrayList<String>();
        tipoIdentificacion.add("CC");
        tipoIdentificacion.add("CE");
        tipoIdentificacion.add("TI");
        tipoIdentificacion.add("PP");
        tipoIdentificacion.add("DE");
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacionTipoIdenti";
        String[] parametros = {"numeroIdentificacion", "tipoImagen", "tipoIdentificacion"};
        Object[] valores = {numeroIdentificacion, "F", tipoIdentificacion};
        List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
            firmaCaptura = capturaFirmaHuellaDigitalList.get(0);
            firmaPosInicial = firmaCaptura.getPosicionInicial();
            firmaLongitud = firmaCaptura.getLongitud();
        } else {
            firmaPosInicial = "0";
            firmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontra una firma para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturafirmahuelladigital con id {0}", numeroIdentificacion);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma BD 2" defaultstate="collapsed">
    public void obtenerImagenFirmaBaseDatos2(String numeroIdentificacion) {
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacion";
        String[] parametros = {"numeroIdentificacion", "tipoImagen"};
        Object[] valores = {numeroIdentificacion, "F"};
        List<Capturafirmahuelladigital> capturaFirmaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaFirmaHuellaDigitalList != null && !capturaFirmaHuellaDigitalList.isEmpty()) {
            firmaCaptura = capturaFirmaHuellaDigitalList.get(0);
            firmaPosInicial = firmaCaptura.getPosicionInicial();
            firmaLongitud = firmaCaptura.getLongitud();
        } else {
            firmaPosInicial = "0";
            firmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontra una firma para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturafirmahuelladigital con id {0}", numeroIdentificacion);
        }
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
        lanzarMensajeInformacion("La huella se ha guardado correctamente");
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
    public void guardarImagenHuella(String numeroIdentificacion) {
        if (huellaUploadedFile != null && huellaInputStream != null) {
            guardarImagenHuellaEnArchivoDat(numeroIdentificacion);

        } else {
            //  lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenHuellaEnArchivoDat(String numeroIdentificacion) {
        String datosArchivoDump = "datosDump";
        String contenido = "";
        long totalLengt = 0;
        try {

            //Guardar la imagen en el archivo DAT            
            StringBuilder datosArchivo = new StringBuilder(huellaUploadedFile.getFileName());
            File dumpFile = new File(obtenerRutaArchivoDat());//Archivo
            File datosArchivoFile = new File(datosArchivoDump);
            if (!dumpFile.exists()) {
                dumpFile.createNewFile();
                datosArchivo.append("; 0");
                System.out.println("posicion inicial 0");
            } else {
                BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                String sCurrentLine;
                while ((sCurrentLine = br.readLine()) != null) {
                    contenido += sCurrentLine;
                }
                datosArchivo.append("; ").append(contenido.length());
                System.out.println("posicion inicial " + contenido.length());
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
            System.out.println("longitud " + totalLengt);
            int posInicialL = contenido.length();
            int longitudL = (int) totalLengt;

            //Guardar la imagen en base de datos
            guardarHuellaBD(posInicialL, longitudL, numeroIdentificacion);

        } catch (FileNotFoundException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void guardarHuellaBD(int posInicialL, int longtudL, String numeroIdentificacion) {
        String posIni = Integer.toString(posInicialL);
        String logi = Integer.toString(longtudL);
        huellaCaptura = new Capturafirmahuelladigital();
        huellaCaptura.setNumeroIdentificacion(numeroIdentificacion);
        huellaCaptura.setPosicionInicial(posIni);
        huellaCaptura.setLongitud(logi);
        huellaCaptura.setTipoImagen("H");
        huellaCaptura.setFechaCarga(Calendar.getInstance().getTime());
        huellaCaptura.setNombreArchivo(obtenerRutaArchivoDat());

        try {
            facadeCapturaFirmaHuellaDigital.create(huellaCaptura);
        } catch (Exception ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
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
            huellaPosInicial = huellaCaptura.getPosicionInicial();
            huellaLongitud = huellaCaptura.getLongitud();
        } else {
            huellaPosInicial = "0";
            huellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una imagen para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturahuellahuelladigital con id {0}", idImagenHuellaHuellaDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Huella BD Implicado" defaultstate="collapsed">
    public void obtenerImagenHuellaBaseDatosImplicado(String numeroIdentificacion) {
        List<String> tipoIdentificaion = new ArrayList<String>();
        tipoIdentificaion.add("CC");
        tipoIdentificaion.add("CE");
        tipoIdentificaion.add("TI");
        tipoIdentificaion.add("PP");
        tipoIdentificaion.add("DE");
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacionTipoIdenti";
        String[] parametros = {"numeroIdentificacion", "tipoImagen", "tipoIdentificacion"};
        Object[] valores = {numeroIdentificacion, "H", tipoIdentificaion};
        List<Capturafirmahuelladigital> capturaHuellaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaHuellaHuellaDigitalList != null && !capturaHuellaHuellaDigitalList.isEmpty()) {
            huellaCaptura = capturaHuellaHuellaDigitalList.get(0);
            huellaPosInicial = huellaCaptura.getPosicionInicial();
            huellaLongitud = huellaCaptura.getLongitud();
        } else {
            huellaPosInicial = "0";
            huellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una huella para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturahuellahuelladigital con id {0}", numeroIdentificacion);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Huella BD" defaultstate="collapsed">
    public void obtenerImagenHuellaBaseDatos2(String numeroIdentificacion) {
        String namedQuery = "Capturafirmahuelladigital.findByNumeroIdentificacion";
        String[] parametros = {"numeroIdentificacion", "tipoImagen"};
        Object[] valores = {numeroIdentificacion, "H"};
        List<Capturafirmahuelladigital> capturaHuellaHuellaDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaHuellaHuellaDigitalList != null && !capturaHuellaHuellaDigitalList.isEmpty()) {
            huellaCaptura = capturaHuellaHuellaDigitalList.get(0);
            huellaPosInicial = huellaCaptura.getPosicionInicial();
            huellaLongitud = huellaCaptura.getLongitud();
        } else {
            huellaPosInicial = "0";
            huellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una huella para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturahuellahuelladigital con id {0}", numeroIdentificacion);
        }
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
    // <editor-fold desc="Obtener Ruta Archivo DAT" defaultstate="collapsed">
    public String obtenerRutaArchivoDat() {
        String rutaArchivoDat = RUTA_FIRMA_HUELLA + "loteFirmaHuella.dat";
        return rutaArchivoDat;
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
