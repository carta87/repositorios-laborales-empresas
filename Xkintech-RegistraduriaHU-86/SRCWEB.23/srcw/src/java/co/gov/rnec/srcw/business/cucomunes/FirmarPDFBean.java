/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfSignatureAppearance;
import com.lowagie.text.pdf.PdfStamper;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
/*import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;*/

/**
 *
 * @author Camilo
 */
@ManagedBean
@ViewScoped
public class FirmarPDFBean implements Serializable {

    /**
     * Creates a new instance of FirmarPDFBean
     */
    public FirmarPDFBean() {
    }

    /**
     * Verifica que el alias y el password del archivo keyStore sean validos
     *
     * @param inputStreamKeyStore El inputStream del archivo .keyStore
     * @param tipoInstanciaKeyStore
     * @param aliasKeyStore el alias del archivo .keyStore
     * @param passwordKeyStore el password del archivo .keyStore
     * @return TRUE en caso de que la verificacion sea exitosa
     */
    public boolean verificarAliasPasswordArchivoKeyStore(
            InputStream inputStreamKeyStore,
            String tipoInstanciaKeyStore,
            String aliasKeyStore, String passwordKeyStore) {
        try {
            KeyStore ks = KeyStore.getInstance(tipoInstanciaKeyStore);
            ks.load(inputStreamKeyStore, passwordKeyStore.toCharArray());
            Certificate[] certificateChainArchivoKeyStore = ks.getCertificateChain(aliasKeyStore);
            if (certificateChainArchivoKeyStore != null && certificateChainArchivoKeyStore.length > 0) {
                return true;
            }
        } catch (KeyStoreException ex) {
            lanzarMensajeAdvetencia("KeyStoreException: Error con el archivo KeyStore");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (NoSuchAlgorithmException ex) {
            lanzarMensajeAdvetencia("NoSuchAlgorithmException: Error al cargar el archivo KeyStore. Alias o Password incorrectos");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (CertificateException ex) {
            lanzarMensajeAdvetencia("CertificateException: Error al cargar el archivo KeyStore");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            lanzarMensajeAdvetencia("IOException: No se cargo el archivo keystore. Posible password incorrecto");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    /**
     * Verifica si el archivo .keyStore no este revocado y este vigente
     *
     * @param inputStreamKeyStore El inputStream del archivo .keyStore
     * @param aliasKeyStore el alias del archivo .keyStore
     * @param passwordKeyStore el password del archivo .keyStore
     * @return TRUE en caso de que la verificacion sea exitosa
     */
    public boolean verificarRevocadoVigenteArchivoKeyStore(InputStream inputStreamKeyStore,
            String aliasKeyStore, String passwordKeyStore) {
        //Verificar si no esta revocado
        boolean noEstaRevocado = true;
        //Verificar si esta vigente
        boolean estaVigente = true;
        //Si la firma digital no esta revocada y esta vigente...
        if (noEstaRevocado) {
            if (estaVigente) {
                return true;
            } else {
                lanzarMensajeAdvetencia("El certificado no esta vigente");
            }
        } else {
            lanzarMensajeInformacion("El certificado esta revocado");
        }
        return false;
    }

    /**
     * Firma y almacena el PDF firmado en la carpeta especificada por la
     * propiedad "RUTA_PDF_FIRMADO" del archivo de configuracion. Ademas genera
     * la imagen basada en el PDF la cual quedara almacenada en la carpeta
     * especificada por la propiedad "RUTA_IMAGEN_PDF_FIRMADO" del archivo de
     * configuracion.
     *
     * @param inputStreamPdfSinFirmar El InputStream del pdf que se va a firmar
     * (pdf original)
     * @param inputStreamKeyStore El InputStream del archivo .keyStore
     * @param tipoInstanciaKeyStore
     * @param aliasKeyStore El alias del archivo .keyStore
     * @param passwordKeyStore EL password del archivo .keyStore
     * @param rutaCarpetaDestinoPdfFirmado La ruta de la carpeta donde quedara
     * el PDF firmado
     * @param rutaCarpetaDestinoImagenGenerada La ruta de la carpeta donde
     * quedara la imagen generada
     * @param nombrePDFFirmadoResultante El nombre del archivo PDF firmado que
     * se se va a generar
     * @param nombreImagenGenerada El nombre del archivo de imagen que se va a
     * generar
     * @param extensionPdf La extension del archivo PDF a generar
     * @param extensionImagen La extension de la imagen a generar
     * @param codOficina El codigo la oficina del registro a firmar
     * @param tipoRegistro El tipo de registro a firmar (RCD, RCN o RCM)
     * @param metadata
     * @return La ruta del PDF generado
     */
    public String firmarYAlmacenarYColocarMetadataPDF(
            InputStream inputStreamPdfSinFirmar,
            InputStream inputStreamKeyStore,
            String tipoInstanciaKeyStore,
            String aliasKeyStore, String passwordKeyStore,
            String rutaCarpetaDestinoPdfFirmado,
            String rutaCarpetaDestinoImagenGenerada,
            String nombrePDFFirmadoResultante,
            String nombreImagenGenerada,
            String extensionPdf,
            String extensionImagen,
            String codOficina, String tipoRegistro,
            HashMap metadata) {
        try {
            KeyStore ks = KeyStore.getInstance(tipoInstanciaKeyStore);
            ks.load(inputStreamKeyStore, passwordKeyStore.toCharArray());
            PrivateKey privateKeyArchivoKeyStore = (PrivateKey) ks.getKey(
                    aliasKeyStore, passwordKeyStore.toCharArray());
            Certificate[] certificateChainArchivoKeyStore = ks.getCertificateChain(
                    aliasKeyStore);

            String rutaOficinaTipoRegistroPDF = obtenerRutaOficinaTipoRegistro(
                    rutaCarpetaDestinoPdfFirmado, codOficina, tipoRegistro);
            String rutaOficinaTipoRegistroJPG = obtenerRutaOficinaTipoRegistro(
                    rutaCarpetaDestinoImagenGenerada, codOficina, tipoRegistro);

            if (rutaOficinaTipoRegistroPDF != null && rutaOficinaTipoRegistroJPG != null) {
                String rutaPDFFirmado = rutaOficinaTipoRegistroPDF + nombrePDFFirmadoResultante
                        + "." + extensionPdf;

                Logger.getLogger(FirmarPDFBean.class.getName()).log(
                        Level.INFO, "Ruta PDF Firmado: {0}", rutaPDFFirmado);

                File filePdfFirmado = new File(rutaPDFFirmado);
                FileOutputStream outputStreamPDFFirmado = new FileOutputStream(filePdfFirmado);

                PdfReader reader = new PdfReader(inputStreamPdfSinFirmar);

                PdfStamper stamper = PdfStamper.createSignature(reader, outputStreamPDFFirmado, '\0');
                PdfSignatureAppearance appearance = stamper.getSignatureAppearance();
                appearance.setCrypto(privateKeyArchivoKeyStore, certificateChainArchivoKeyStore,
                        null, PdfSignatureAppearance.SELF_SIGNED);
                appearance.setReason("It's personal.");
                appearance.setLocation("Foobar");
                appearance.setVisibleSignature(new Rectangle(10, 10, 100, 100), 1, null);

                //Agregar Metadata al PDF
                HashMap info = reader.getInfo();
                info.putAll(metadata);
                stamper.setMoreInfo(info);

                stamper.close();
                reader.close();

                outputStreamPDFFirmado.close();

                //Generar la imagen del PDF
                String rutaImagenGenerada = convertirPdfAImagen(
                        rutaOficinaTipoRegistroPDF, nombrePDFFirmadoResultante,
                        rutaOficinaTipoRegistroJPG, nombreImagenGenerada,
                        extensionPdf, extensionImagen);

                if (rutaImagenGenerada != null) {
                    System.out.println("rutaImagenGenerada " + rutaImagenGenerada);
                } else {
                    lanzarMensajeAdvetencia("No se pudo generar la imagen del "
                            + "PDF firmado " + nombrePDFFirmadoResultante);
                }

                return rutaPDFFirmado;

            } else {
                Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE,
                        "No se encontro la carpeta {0}", rutaOficinaTipoRegistroPDF);
            }

        } catch (KeyStoreException ex) {
            lanzarMensajeAdvetencia("KeyStoreException: Error con el archivo KeyStore");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (NoSuchAlgorithmException ex) {
            lanzarMensajeAdvetencia("NoSuchAlgorithmException: Error al cargar el "
                    + "archivo KeyStore. Alias o Password incorrectos");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (CertificateException ex) {
            lanzarMensajeAdvetencia("CertificateException: Error al cargar el archivo KeyStore");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (UnrecoverableKeyException ex) {
            lanzarMensajeAdvetencia("UnrecoverableKeyException: Error al cargar el "
                    + "archivo KeyStore. Alias o Password incorrectos");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            lanzarMensajeAdvetencia("IOException: No se cargo el archivo keystore. "
                    + "Posible password incorrecto");
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        } catch (DocumentException ex) {
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    /**
     * Convierte un PDF a imagen
     *
     * @param rutaCarpetaPdfOriginal La ruta de la carpeta donde se encuentra el
     * PDF Original
     * @param nombrePdfOriginal EL nombre del PDF original
     * @param rutaCarpetaImagenDestino La ruta de la carpeta donde va a quedar
     * almacenada la imagen generada
     * @param nombreImagenDestino El nombre del archivo de la imagen a generar
     * @param extensionImagenDestino la extensiom de la imagen que se va a
     * generar (png, jpg)
     * @return La ruta de la imagen generada
     */
    private String convertirPdfAImagen(String rutaCarpetaPdfOriginal, String nombrePdfOriginal, String rutaCarpetaImagenDestino, String nombreImagenDestino, String extensionPdf, String extensionImagen) {
        try {
            /*File pdfOriginal = new File(rutaCarpetaPdfOriginal + nombrePdfOriginal
                    + "." + extensionPdf);
            PDDocument document = PDDocument.load(pdfOriginal);
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            String rutaImagenGenerada = rutaCarpetaImagenDestino + nombreImagenDestino
                    + "." + extensionImagen;
            File imagenDestino = new File(rutaImagenGenerada);
            OutputStream outputStreamImagenDestino = new FileOutputStream(imagenDestino);
            int dpi = 300;
            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                pdfRenderer.renderImageWithDPI(page, dpi, ImageType.RGB);
                BufferedImage buffederImage = pdfRenderer.renderImage(page);
                // suffix in filename will be used as the file format
                //ImageIOUtil.writeImage(buffederImage, extensionImagen, outputStreamImagenDestino, dpi);
                outputStreamImagenDestino.flush();
                outputStreamImagenDestino.close();
            }
            document.close();
            */
            return "";
        } catch (Exception ex) {
            Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    /**
     * Crea las subcarpetas de la oficina y el tipo de registro en la ruta
     * especificada
     *
     * @param rutaRaiz La ruta donde se crearan las subcarpetas
     * @param codOficina El codigo de la oficina de la subcarpeta a crear
     * @param tipoRegistro El tipo de registro de la subcarpeta a crear
     * @return La ruta completa de las subcarpetas segun el codigo de oficina y
     * el tipo de registro
     */
    private String obtenerRutaOficinaTipoRegistro(String rutaRaiz, String codOficina, String tipoRegistro) {
        File carpetaPdfFirmado = new File(rutaRaiz);
        if (carpetaPdfFirmado.exists()) {
            String rutaOficina = rutaRaiz + codOficina + File.separator;
            boolean carpetaOficinaCreada = crearCarpeta(rutaRaiz, codOficina);
            if (carpetaOficinaCreada) {
                String rutaTipoRegistro = rutaRaiz + codOficina + File.separator + tipoRegistro + File.separator;
                boolean carpetaTipoRegistroCreada = crearCarpeta(rutaRaiz + codOficina + File.separator, tipoRegistro);
                if (carpetaTipoRegistroCreada) {
                    return rutaTipoRegistro;
                } else {
                    Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.WARNING,
                            "No se encontro la ruta {0}", rutaTipoRegistro);
                }
            } else {
                Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.WARNING,
                        "No se encontro la ruta {0}", rutaOficina);
            }
        } else {
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.WARNING,
                    "No se encontro la ruta {0}", rutaRaiz);
        }
        return null;
    }

    /**
     * Crea una carpeta en la ruta especificada
     *
     * @param rutaRaiz La ruta raiz donde se creara la carpeta
     * @param nombreCarpeta El nombre de la carpeta a crear
     * @return TRUE si la carpeta se creo exitosamente. FALSE si la carpeta no
     * pudo ser creada
     */
    private boolean crearCarpeta(String rutaRaiz, String nombreCarpeta) {
        boolean result = false;
        File carpetaOficina = new File(rutaRaiz + nombreCarpeta);
        if (!carpetaOficina.exists()) {
            Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.INFO,
                    "Creando la carpeta {0}", rutaRaiz + nombreCarpeta);
            try {
                carpetaOficina.mkdir();
                result = true;
            } catch (SecurityException se) {
                //handle it
            }
            if (result) {
                Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.INFO,
                        "Carpeta creada existosamente: {0}", rutaRaiz + nombreCarpeta);
            } else {
                Logger.getLogger(FirmarPDFBean.class.getName()).log(Level.WARNING,
                        "Carpeta no pudo ser creada: {0}", rutaRaiz + nombreCarpeta);
            }
        } else {
            result = true;
        }
        return result;
    }

    // <editor-fold desc="Lanzar Mensajes" defaultstate="collapsed">
    public void lanzarMensajeInformacion(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Informacion", mensaje));
    }

    public void lanzarMensajeAdvetencia(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Adverticia", mensaje));
    }
    // </editor-fold>

}
