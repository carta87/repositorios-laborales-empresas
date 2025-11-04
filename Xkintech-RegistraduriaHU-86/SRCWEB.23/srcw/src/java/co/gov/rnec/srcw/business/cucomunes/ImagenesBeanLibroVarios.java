/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Capturafirmalibrovarios;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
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
 * @author Camilo
 */
@ManagedBean
@ViewScoped
@Deprecated
public class ImagenesBeanLibroVarios implements Serializable {

    private JpaGenericController<Capturafirmalibrovarios> facadeCapturaFirmaHuellaDigital;
    private final static String[] hexSymbols = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    public final static int BITS_PER_HEX_DIGIT = 4;
    private final String RUTA_FIRMA_LIBRO_VARIOS = PropertyGetter.getConfigProperty("RUTA_FIRMA_LIBRO_VARIOS");

    private Capturafirmalibrovarios capturafirmalibrovarios;

    // <editor-fold desc="Declarar Variables Responsable" defaultstate="collapsed">
    private String responsableFirmaPosInicial;
    private String responsableFirmaLongitud;
    private UploadedFile responsableFirmaUploadedFile;
    private InputStream responsableFirmaInputStream;
    private int responsableIdImagenABuscar;
    private String numeroIdentificacionResponsable;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables Declarante" defaultstate="collapsed">
    private String declaranteFirmaPosInicial;
    private String declaranteFirmaLongitud;
    private UploadedFile declaranteFirmaUploadedFile;
    private InputStream declaranteFirmaInputStream;

    private String declaranteHuellaPosInicial;
    private String declaranteHuellaLongitud;
    private UploadedFile declaranteHuellaUploadedFile;
    private InputStream declaranteHuellaInputStream;

    private int declaranteIdImagenABuscar;
    private String numeroIdentificacionDeclarante;
    // </editor-fold>

    // <editor-fold desc="Inicializar" defaultstate="collapsed">
    /**
     * Creates a new instance of ImagenesBeanLibroVarios
     */
    public ImagenesBeanLibroVarios() {
    }

    @PostConstruct
    public void inicializarBean() {
        facadeCapturaFirmaHuellaDigital = new JpaGenericController<Capturafirmalibrovarios>(Capturafirmalibrovarios.class);
    }
    // </editor-fold>

    // <editor-fold desc="Responsable y Declarante" defaultstate="collapsed">
    /**
     * Se encarga de guardar en la tabla "capturaFirmaLibroVarios" la firma del
     * responsable, la firma y huella del declarante y asociar dichas imagenes
     * con el registro RCX correspondiente mediante el serial y la fecha de
     * inscripcion
     *
     * @param inputStreamFirmaResponsable El inputStream de la firma del
     * responsable
     * @param inputStreamFirmaDeclarante El inputStream de la firma del
     * declarante
     * @param inputStreamHuellaDeclarante El inputStream de la huella del
     * declarante
     * @param tipoRegistro El tipo de registro RCX(RCN, RCD, RCM)
     * @param serial El serial del registro RCX
     * @param fechaInscripcion La fecha de inscripcion del registro RCX
     * @param nombresApellidosResponsable Los nombres y apellidos del
     * responsable del registro RCX
     * @return TRUE en caso de que la operacion se realice exitosamente
     */
    public boolean guardarImagenResponsableYDeclarante(
            InputStream inputStreamFirmaResponsable,
            InputStream inputStreamFirmaDeclarante,
            InputStream inputStreamHuellaDeclarante,
            String tipoRegistro,
            String serial,
            Date fechaInscripcion,
            String nombresApellidosResponsable) {

        capturafirmalibrovarios = new Capturafirmalibrovarios();
        capturafirmalibrovarios.setTipoRegistro(tipoRegistro);
        capturafirmalibrovarios.setSerial(serial);
        capturafirmalibrovarios.setFechaInscripcion(fechaInscripcion);
        capturafirmalibrovarios.setNombreArchivo(obtenerRutaArchivoDat());
        capturafirmalibrovarios.setFechaCarga(Calendar.getInstance().getTime());

        if (inputStreamFirmaResponsable != null) {
            responsableFirmaInputStream = inputStreamFirmaResponsable;
            guardarImagenFirmaResponsableEnArchivoDat(nombresApellidosResponsable);
//            lanzarMensajeInformacion("Se actualizo la firma del responsable en el registro de LIBRO VARIOS");
        } else {
            lanzarMensajeAdvetencia("No se encontro la imagen de la firma del responsable");
        }

        if (inputStreamFirmaDeclarante != null) {
            declaranteFirmaInputStream = inputStreamFirmaDeclarante;
            guardarImagenFirmaDeclaranteEnArchivoDat();
//            lanzarMensajeInformacion("Se actualizo la firma del declarante en el registro de LIBRO VARIOS");
        } else {
            lanzarMensajeAdvetencia("No se encontro la imagen de la firma del declarante");
        }

        if (inputStreamHuellaDeclarante != null) {
            declaranteHuellaInputStream = inputStreamHuellaDeclarante;
            guardarImagenHuellaDeclaranteEnArchivoDat();
//            lanzarMensajeInformacion("Se actualizo la huella del declarante en el registro de LIBRO VARIOS");
        } else {
            lanzarMensajeAdvetencia("No se encontro la imagen de la huella del declarante");
        }

        return true;
    }

    /**
     * Se encarga de guardar en la tabla "capturaFirmaLibroVarios" la firma del
     * responsable, la firma y huella del declarante y asociar dichas imagenes
     * con el registro RCX correspondiente mediante el serial y la fecha de
     * inscripcion. Para usar este metodo es necesario haber seleccionado dichas
     * imagenes con el componente upload previamente
     *
     * @param tipoRegistro
     * @param serial
     * @param fechaInscripcion
     * @param nombresApellidosResponsable
     */
    public void guardarImagenResponsableYDeclarante(String tipoRegistro, String serial, Date fechaInscripcion, String nombresApellidosResponsable) {
        capturafirmalibrovarios = new Capturafirmalibrovarios();
        capturafirmalibrovarios.setTipoRegistro(tipoRegistro);
        capturafirmalibrovarios.setSerial(serial);
        capturafirmalibrovarios.setFechaInscripcion(fechaInscripcion);
        capturafirmalibrovarios.setNombreArchivo(obtenerRutaArchivoDat());
        capturafirmalibrovarios.setFechaCarga(Calendar.getInstance().getTime());
        guardarImagenFirmaResponsable(nombresApellidosResponsable);
        guardarImagenFirmaDeclarante();
        guardarImagenHuellaDeclarante();
        lanzarMensajeInformacion("El registro de LIBRO VARIOS se guardo correctamente");
    }

    public void obtenerImagenFirmaYHuellaDeclaranteBD(Integer idCapturaFirmaLibroVarios) {
        obtenerImagenFirmaDeclaranteBaseDatos(declaranteIdImagenABuscar);
        obtenerImagenHuellaDeclaranteBaseDatos(declaranteIdImagenABuscar);
    }

    public Capturafirmalibrovarios getCapturafirmalibrovarios() {
        return capturafirmalibrovarios;
    }

    public void setCapturafirmalibrovarios(Capturafirmalibrovarios capturafirmalibrovarios) {
        this.capturafirmalibrovarios = capturafirmalibrovarios;
    }
    // </editor-fold>

    // <editor-fold desc="Imagen Firma Responsable" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Firma Responsable" defaultstate="collapsed">
    public void cargarImagenFirmaResponsable(FileUploadEvent event) {
        responsableFirmaUploadedFile = event.getFile();
        lanzarMensajeInformacion("La responsable se ha guardado correctamente");
        if (responsableFirmaUploadedFile != null) {
            try {
                responsableFirmaInputStream = responsableFirmaUploadedFile.getInputstream();
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            //   lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Imagen Firma Responsable" defaultstate="collapsed">
    private void guardarImagenFirmaResponsable(String nombresApellidosResponsable) {
        if (responsableFirmaUploadedFile != null && responsableFirmaInputStream != null) {
            guardarImagenFirmaResponsableEnArchivoDat(nombresApellidosResponsable);
        } else {
            // lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenFirmaResponsableEnArchivoDat(String nombresApellidosResponsable) {
        String contenido = "";
        long totalLengt = 0;
        try {
            //Guardar la imagen en el archivo DAT            
            File dumpFile = new File(obtenerRutaArchivoDat());//Archivo
            if (!dumpFile.exists()) {
                dumpFile.createNewFile();
                System.out.println("posicion inicial 0");
            } else {
                BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                String sCurrentLine;
                while ((sCurrentLine = br.readLine()) != null) {
                    contenido += sCurrentLine;
                }
                System.out.println("posicion inicial " + contenido.length());
                br.close();
            }
            BufferedWriter addDump = new BufferedWriter(new FileWriter(dumpFile, true));
            byte[] bytes = new byte[800];
            int value;
            do {
                value = responsableFirmaInputStream.read(bytes);
                String str = toHexFromBytes(bytes);
                totalLengt += str.length();
                addDump.write(str);
            } while (value != -1);
            responsableFirmaInputStream.close();
            addDump.flush();
            System.out.println("longitud " + totalLengt);
            int posInicialL = contenido.length();
            int longitudL = (int) totalLengt;
            //Guardar la imagen en base de datos
            guardarResponsableFirmaBD(posInicialL, longitudL, nombresApellidosResponsable);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void guardarResponsableFirmaBD(int posInicialL, int longtudL, String nombresApellidosResponsable) {
        String posIni = Integer.toString(posInicialL);
        String logi = Integer.toString(longtudL);
        capturafirmalibrovarios.setPosInicialFirmaResponsable(posIni);
        capturafirmalibrovarios.setLongitudFirmaResponsable(logi);
        capturafirmalibrovarios.setNombresApellidosResponsable(nombresApellidosResponsable);
        try {
            if (capturafirmalibrovarios.getIdcapturafirmalibrovarios() == null) {
                facadeCapturaFirmaHuellaDigital.create(capturafirmalibrovarios);
            } else {
                facadeCapturaFirmaHuellaDigital.edit(capturafirmalibrovarios);
            }
        } catch (Exception ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma Responsable BD" defaultstate="collapsed">
    public void obtenerImagenFirmaResponsableBaseDatos(Integer idImagenResponsableDeclaranteDigital) {
        String namedQuery = "Capturafirmalibrovarios.findByIdcapturafirmalibrovarios";
        String[] parametros = {"idcapturafirmalibrovarios"};
        Object[] valores = {idImagenResponsableDeclaranteDigital};
        List<Capturafirmalibrovarios> capturaResponsableDeclaranteDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaResponsableDeclaranteDigitalList != null && !capturaResponsableDeclaranteDigitalList.isEmpty()) {
            capturafirmalibrovarios = capturaResponsableDeclaranteDigitalList.get(0);
            responsableFirmaPosInicial = capturafirmalibrovarios.getPosInicialFirmaResponsable();
            responsableFirmaLongitud = capturafirmalibrovarios.getLongitudFirmaResponsable();
        } else {
            responsableFirmaPosInicial = "0";
            responsableFirmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una imagen para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturaresponsabledeclarantedigital con id {0}", idImagenResponsableDeclaranteDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Limpiar Imagen Firma Responsable" defaultstate="collapsed">
    public void limpiarImagenFirmaResponsable() {
        capturafirmalibrovarios = new Capturafirmalibrovarios();
        responsableFirmaPosInicial = "0";
        responsableFirmaLongitud = "0";
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters Firma Responsable" defaultstate="collapsed">
    public String getResponsableFirmaPosInicial() {
        return responsableFirmaPosInicial;
    }

    public void setResponsableFirmaPosInicial(String responsableFirmaPosInicial) {
        this.responsableFirmaPosInicial = responsableFirmaPosInicial;
    }

    public String getResponsableFirmaLongitud() {
        return responsableFirmaLongitud;
    }

    public void setResponsableFirmaLongitud(String responsableFirmaLongitud) {
        this.responsableFirmaLongitud = responsableFirmaLongitud;
    }

    public int getResponsableIdImagenABuscar() {
        return responsableIdImagenABuscar;
    }

    public void setResponsableIdImagenABuscar(int responsableIdImagenABuscar) {
        this.responsableIdImagenABuscar = responsableIdImagenABuscar;
    }

    public String getNumeroIdentificacionResponsable() {
        return numeroIdentificacionResponsable;
    }

    public void setNumeroIdentificacionResponsable(String numeroIdentificacionResponsable) {
        this.numeroIdentificacionResponsable = numeroIdentificacionResponsable;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Imagen Firma Declarante" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Firma Declarante" defaultstate="collapsed">
    public void cargarImagenFirmaDeclarante(FileUploadEvent event) {
        declaranteFirmaUploadedFile = event.getFile();
        lanzarMensajeInformacion("La declarante se ha guardado correctamente");
        if (declaranteFirmaUploadedFile != null) {
            try {
                declaranteFirmaInputStream = declaranteFirmaUploadedFile.getInputstream();
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            //   lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Imagen Firma Declarante" defaultstate="collapsed">
    private void guardarImagenFirmaDeclarante() {
        if (declaranteFirmaUploadedFile != null && declaranteFirmaInputStream != null) {
            guardarImagenFirmaDeclaranteEnArchivoDat();
        } else {
            //  lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenFirmaDeclaranteEnArchivoDat() {
        String contenido = "";
        long totalLengt = 0;
        try {
            //Guardar la imagen en el archivo DAT            
            File dumpFile = new File(obtenerRutaArchivoDat());//Archivo
            if (!dumpFile.exists()) {
                dumpFile.createNewFile();
                System.out.println("posicion inicial 0");
            } else {
                BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                String sCurrentLine;
                while ((sCurrentLine = br.readLine()) != null) {
                    contenido += sCurrentLine;
                }
                System.out.println("posicion inicial " + contenido.length());
                br.close();
            }
            BufferedWriter addDump = new BufferedWriter(new FileWriter(dumpFile, true));
            byte[] bytes = new byte[800];
            int value;
            do {
                value = declaranteFirmaInputStream.read(bytes);
                String str = toHexFromBytes(bytes);
                totalLengt += str.length();
                addDump.write(str);
            } while (value != -1);
            declaranteFirmaInputStream.close();
            addDump.flush();
            System.out.println("longitud " + totalLengt);
            int posInicialL = contenido.length();
            int longitudL = (int) totalLengt;
            //Guardar la imagen en base de datos
            guardarFirmaDeclaranteBD(posInicialL, longitudL);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void guardarFirmaDeclaranteBD(int posInicialL, int longtudL) {
        String posIni = Integer.toString(posInicialL);
        String logi = Integer.toString(longtudL);
        capturafirmalibrovarios.setPosInicialFirmaDeclarante(posIni);
        capturafirmalibrovarios.setLongitudFirmaDeclarante(logi);
        try {
            if (capturafirmalibrovarios.getIdcapturafirmalibrovarios() == null) {
                facadeCapturaFirmaHuellaDigital.create(capturafirmalibrovarios);
            } else {
                facadeCapturaFirmaHuellaDigital.edit(capturafirmalibrovarios);
            }
        } catch (Exception ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Firma Declarante BD" defaultstate="collapsed">
    private void obtenerImagenFirmaDeclaranteBaseDatos(Integer idImagenDeclaranteDeclaranteDigital) {
        String namedQuery = "Capturafirmalibrovarios.findByIdcapturafirmalibrovarios";
        String[] parametros = {"idcapturafirmalibrovarios"};
        Object[] valores = {idImagenDeclaranteDeclaranteDigital};
        List<Capturafirmalibrovarios> capturaDeclaranteDeclaranteDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaDeclaranteDeclaranteDigitalList != null && !capturaDeclaranteDeclaranteDigitalList.isEmpty()) {
            capturafirmalibrovarios = capturaDeclaranteDeclaranteDigitalList.get(0);
            declaranteFirmaPosInicial = capturafirmalibrovarios.getPosInicialFirmaDeclarante();
            declaranteFirmaLongitud = capturafirmalibrovarios.getLongitudFirmaDeclarante();
        } else {
            declaranteFirmaPosInicial = "0";
            declaranteFirmaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una imagen para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturadeclarantedeclarantedigital con id {0}", idImagenDeclaranteDeclaranteDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Limpiar Imagen Firma Declarante" defaultstate="collapsed">
    public void limpiarImagenFirmaDeclarante() {
        capturafirmalibrovarios = new Capturafirmalibrovarios();
        declaranteFirmaPosInicial = "0";
        declaranteFirmaLongitud = "0";
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters Firma Declarante" defaultstate="collapsed">
    public String getDeclaranteFirmaPosInicial() {
        return declaranteFirmaPosInicial;
    }

    public void setDeclaranteFirmaPosInicial(String declaranteFirmaPosInicial) {
        this.declaranteFirmaPosInicial = declaranteFirmaPosInicial;
    }

    public String getDeclaranteFirmaLongitud() {
        return declaranteFirmaLongitud;
    }

    public void setDeclaranteFirmaLongitud(String declaranteFirmaLongitud) {
        this.declaranteFirmaLongitud = declaranteFirmaLongitud;
    }

    public UploadedFile getDeclaranteFirmaUploadedFile() {
        return declaranteFirmaUploadedFile;
    }

    public void setDeclaranteFirmaUploadedFile(UploadedFile declaranteFirmaUploadedFile) {
        this.declaranteFirmaUploadedFile = declaranteFirmaUploadedFile;
    }

    public InputStream getDeclaranteFirmaInputStream() {
        return declaranteFirmaInputStream;
    }

    public void setDeclaranteFirmaInputStream(InputStream declaranteFirmaInputStream) {
        this.declaranteFirmaInputStream = declaranteFirmaInputStream;
    }

    public int getDeclaranteIdImagenABuscar() {
        return declaranteIdImagenABuscar;
    }

    public void setDeclaranteIdImagenABuscar(int declaranteIdImagenABuscar) {
        this.declaranteIdImagenABuscar = declaranteIdImagenABuscar;
    }

    public String getNumeroIdentificacionDeclarante() {
        return numeroIdentificacionDeclarante;
    }

    public void setNumeroIdentificacionDeclarante(String numeroIdentificacionDeclarante) {
        this.numeroIdentificacionDeclarante = numeroIdentificacionDeclarante;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Imagen Huella Declarante" defaultstate="collapsed">
    // <editor-fold desc="Cargar Imagen Declarante" defaultstate="collapsed">
    public void cargarImagenHuellaDeclarante(FileUploadEvent event) {
        declaranteHuellaUploadedFile = event.getFile();
        lanzarMensajeInformacion("La declarante se ha guardado correctamente");
        if (declaranteHuellaUploadedFile != null) {
            try {
                declaranteHuellaInputStream = declaranteHuellaUploadedFile.getInputstream();
            } catch (IOException ex) {
                Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            //   lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Imagen Declarante" defaultstate="collapsed">
    private void guardarImagenHuellaDeclarante() {
        if (declaranteHuellaUploadedFile != null && declaranteHuellaInputStream != null) {
            guardarImagenHuellaDeclaranteEnArchivoDat();
        } else {
            //  lanzarMensajeAdvetencia("Debe seleccionar una imagen");
        }
    }

    private void guardarImagenHuellaDeclaranteEnArchivoDat() {
        String contenido = "";
        long totalLengt = 0;
        try {
            //Guardar la imagen en el archivo DAT            
            File dumpFile = new File(obtenerRutaArchivoDat());//Archivo
            if (!dumpFile.exists()) {
                dumpFile.createNewFile();
                System.out.println("posicion inicial 0");
            } else {
                BufferedReader br = new BufferedReader(new FileReader(dumpFile));
                String sCurrentLine;
                while ((sCurrentLine = br.readLine()) != null) {
                    contenido += sCurrentLine;
                }
                System.out.println("posicion inicial " + contenido.length());
                br.close();
            }
            BufferedWriter addDump = new BufferedWriter(new FileWriter(dumpFile, true));
            byte[] bytes = new byte[800];
            int value;
            do {
                value = declaranteHuellaInputStream.read(bytes);
                String str = toHexFromBytes(bytes);
                totalLengt += str.length();
                addDump.write(str);
            } while (value != -1);
            declaranteHuellaInputStream.close();
            addDump.flush();
            System.out.println("longitud " + totalLengt);
            int posInicialL = contenido.length();
            int longitudL = (int) totalLengt;
            //Guardar la imagen en base de datos
            guardarHuellaDeclaranteBD(posInicialL, longitudL);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void guardarHuellaDeclaranteBD(int posInicialL, int longtudL) {
        String posIni = Integer.toString(posInicialL);
        String logi = Integer.toString(longtudL);
        capturafirmalibrovarios.setPosInicialHuellaDeclarante(posIni);
        capturafirmalibrovarios.setLongitudHuellaDeclarante(logi);
        try {
            if (capturafirmalibrovarios.getIdcapturafirmalibrovarios() == null) {
                facadeCapturaFirmaHuellaDigital.create(capturafirmalibrovarios);
            } else {
                facadeCapturaFirmaHuellaDigital.edit(capturafirmalibrovarios);
            }
        } catch (Exception ex) {
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Imagen Declarante BD" defaultstate="collapsed">
    private void obtenerImagenHuellaDeclaranteBaseDatos(Integer idImagenDeclaranteDeclaranteDigital) {
        String namedQuery = "Capturafirmalibrovarios.findByIdcapturafirmalibrovarios";
        String[] parametros = {"idcapturafirmalibrovarios"};
        Object[] valores = {idImagenDeclaranteDeclaranteDigital};
        List<Capturafirmalibrovarios> capturaDeclaranteDeclaranteDigitalList = facadeCapturaFirmaHuellaDigital.findQuery(namedQuery, parametros, valores);
        if (capturaDeclaranteDeclaranteDigitalList != null && !capturaDeclaranteDeclaranteDigitalList.isEmpty()) {
            capturafirmalibrovarios = capturaDeclaranteDeclaranteDigitalList.get(0);
            declaranteHuellaPosInicial = capturafirmalibrovarios.getPosInicialHuellaDeclarante();
            declaranteHuellaLongitud = capturafirmalibrovarios.getLongitudHuellaDeclarante();
        } else {
            declaranteHuellaPosInicial = "0";
            declaranteHuellaLongitud = "0";
            lanzarMensajeAdvetencia("No se encontro una imagen para este registro");
            Logger.getLogger(ImagenesBean.class.getName()).log(Level.WARNING,
                    "No se encontro el registro Capturadeclarantedeclarantedigital con id {0}", idImagenDeclaranteDeclaranteDigital);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Limpiar Imagen Declarante" defaultstate="collapsed">
    public void limpiarImagenHuellaDeclarante() {
        capturafirmalibrovarios = new Capturafirmalibrovarios();
        declaranteHuellaPosInicial = "0";
        declaranteHuellaLongitud = "0";
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters Declarante" defaultstate="collapsed">
    public String getDeclaranteHuellaPosInicial() {
        return declaranteHuellaPosInicial;
    }

    public void setDeclaranteHuellaPosInicial(String declaranteHuellaPosInicial) {
        this.declaranteHuellaPosInicial = declaranteHuellaPosInicial;
    }

    public String getDeclaranteHuellaLongitud() {
        return declaranteHuellaLongitud;
    }

    public void setDeclaranteHuellaLongitud(String declaranteHuellaLongitud) {
        this.declaranteHuellaLongitud = declaranteHuellaLongitud;
    }

    public UploadedFile getDeclaranteHuellaUploadedFile() {
        return declaranteHuellaUploadedFile;
    }

    public void setDeclaranteHuellaUploadedFile(UploadedFile declaranteHuellaUploadedFile) {
        this.declaranteHuellaUploadedFile = declaranteHuellaUploadedFile;
    }

    public InputStream getDeclaranteHuellaInputStream() {
        return declaranteHuellaInputStream;
    }

    public void setDeclaranteHuellaInputStream(InputStream declaranteHuellaInputStream) {
        this.declaranteHuellaInputStream = declaranteHuellaInputStream;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Utilidades" defaultstate="collapsed">
    // <editor-fold desc="Obtener InputStream Imagen" defaultstate="collapsed">
    public InputStream obtenerInputStreamImagen(String posIni, String longi) {
        if (obtenerRutaArchivoDat() != null) {
            File dumpFile = new File(obtenerRutaArchivoDat());
            if (dumpFile.exists()) {
                try {
                    String contenido = new Scanner(dumpFile).useDelimiter("\\Z").next();
                    int posInicial = Integer.parseInt(posIni);
                    int longitud = Integer.parseInt(longi);
                    byte[] bytesImage = hexStringToByteArray(contenido.substring(posInicial, longitud + posInicial));
                    InputStream inputStreamImagen = new ByteArrayInputStream(bytesImage);
                    return inputStreamImagen;
                } catch (FileNotFoundException ex) {
                    Logger.getLogger(ImagenesBeanLibroVarios.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Ruta Archivo DAT" defaultstate="collapsed">
    public String obtenerRutaArchivoDat() {
//        String absoluteWebPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/");
//        System.out.println("absoluteWebPath " + absoluteWebPath);
//        String rutaArchivoDat = absoluteWebPath + "\\images\\miArchivo.dat";
        String rutaArchivoDat = RUTA_FIRMA_LIBRO_VARIOS + "miArchivo.dat";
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
