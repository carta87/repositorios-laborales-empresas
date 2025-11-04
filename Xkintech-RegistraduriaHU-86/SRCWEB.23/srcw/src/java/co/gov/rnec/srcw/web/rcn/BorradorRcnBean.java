/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.model.Rcn;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;
import org.apache.commons.io.IOUtils;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * Clase que maneja la presentación del PDF en JSF
 *
 * @author Cesar David Cañas Gamboa
 * @since 2019-12-12
 */
@ManagedBean
@SessionScoped
public class BorradorRcnBean implements Serializable {

    /**
     * Almacena el nombre del archivo
     */
    private String outFileName;

    /**
     * Almacena la ruta relativa en la que se almacena el PDF
     */
    private String relativePath;

    /**
     * Retorna el PDF del borrador RCN
     *
     * @return
     */
    public StreamedContent getBorrador() {
        try {
            return this.getStreamedContent(relativePath, outFileName);
        } catch (IOException ex) {
            Logger.getLogger(BorradorRcnBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    /**
     * Crea y retorna el PDF del borrador RCN. Llamado al entrar en la pestaña
     * ver borrador
     *
     * @param registroRcn Registro RCN
     * @param parameters Listado de parámetros que se imprimirán en el PDF
     * @return el archivo PDF del tregistro RCN
     */
    public StreamedContent mostrarBorrador(Rcn registroRcn, Map<String, Object> parameters) {

        //Buqueda de Ruta del Jasper
        ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
        String contextPathRpt = servletContext.getRealPath("/rpt/");
        
        File folder = new File(contextPathRpt, "preview");
        String outPathPdf = folder.getAbsolutePath();
        
        //Creando ruta para los pdf de previsualizacion
        if (folder.exists() == false) {
            folder.mkdir();
        }

        String reportName = "BorradorRCN_PREG.jasper";// "BorradorRCN.jasper";//
        this.outFileName = "BorradorRCN_PREG_".concat(String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000)));
        if (GenericPrinterManger.generatePDF(parameters, contextPathRpt, outPathPdf, reportName, outFileName, Boolean.FALSE)) {
            File f;
            try {
                f = new File(folder, this.outFileName.concat(".pdf"));
                this.relativePath = f.getAbsolutePath();
                StreamedContent streamedContent = this.getStreamedContent(relativePath, outFileName);
                System.out.println("Expedir RCN -  imprimir borrador fin - " + new Date());
                return streamedContent;
            } catch (Exception ex) {
                Logger.getLogger(BorradorRcnBean.class.getName()).log(Level.SEVERE, null, ex);
            } finally {
                f = null;
            }
        }
        return null;
    }
    
    /**
     * Crea un objeto StreamedContent del archivo PDF del registro de nacimiento
     *
     * @param relativePath ruta relativa en la que se encuentra ubicado el PDF
     * @param outFileName nombre del archivo PFD
     * @return Objeto StreamedContent del archivo PDF RCN
     * @throws FileNotFoundException
     * @throws IOException
     */
    private StreamedContent getStreamedContent(String relativePath, String outFileName) throws FileNotFoundException, IOException {
        File testPdfFile = new File(relativePath);
        FileInputStream fis = new FileInputStream(testPdfFile);
        InputStream inputStream = new ByteArrayInputStream(IOUtils.toByteArray(fis));
        return new DefaultStreamedContent(inputStream, "application/pdf",
                outFileName + ".pdf");
    }
}
