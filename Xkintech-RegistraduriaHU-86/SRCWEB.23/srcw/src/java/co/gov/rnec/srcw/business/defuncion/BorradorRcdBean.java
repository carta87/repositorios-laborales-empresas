/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Rcd;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.servlet.ServletContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.apache.commons.io.IOUtils;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 *
 * Clase que maneja la presentación del PDF en JSF.
 *
 * <p>
 * Contiene Métodos que permite obtener, procesar y retornar un pdf con la 
 * información del borrador de Imprimir, para los registros civiles de 
 * defunción. 
 * </p>
 * <p> Creado por la HU 85 </p>
 *
 * @author Arley Arenas - 2023/10/30
 *
 */
@ManagedBean
@SessionScoped
public class BorradorRcdBean implements Serializable {

    private static final Logger LOG = Logger.getLogger(BorradorRcdBean.class.getName());

    /**
     * Almacena el nombre del archivo.
     */
    private String outFileName;

    /**
     * Almacena la ruta relativa en la que se almacena el PDF.
     */
    private String relativePath;

    /**
     * Retorna el PDF del borrador RCD.
     */
    public StreamedContent getBorrador() {
        try {
            return this.getStreamedContent(relativePath, outFileName);
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return null;
    }

    /**
     * Crea y retorna el PDF del borrador RCD. 
     *
     * @param registroRcd Registro RCD
     * @param parameters Listado de parámetros que se imprimirán en el PDF
     * @return el archivo PDF del tregistro RCD
     */
    public StreamedContent mostrarBorrador(Rcd registroRcd, Map<String, Object> parameters) {

        //Buqueda de Ruta del Jasper
        ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
        String contextPathRpt = servletContext.getRealPath("/rpt/");

        File folder = new File(contextPathRpt, "preview");
        String outPathPdf = folder.getAbsolutePath();

        //Creando ruta para los pdf de previsualizacion
        if (folder.exists() == false) {
            folder.mkdir();
        }
        String reportName = "BorradorRCD_PG.jasper";
        this.outFileName = "BorradorRC".concat(String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000)));
        if (generatePDF(parameters, contextPathRpt, outPathPdf, reportName, outFileName, Boolean.FALSE)) {
            File f;
            try {
                f = new File(folder, this.outFileName.concat(".pdf"));
                this.relativePath = f.getAbsolutePath();
                StreamedContent streamedContent = this.getStreamedContent(relativePath, outFileName);
                LOG.log(Level.INFO, "RCD -  imprimir borrador fin - ", new Date());
                return streamedContent;
            } catch (IOException ex) {
                LOG.log(Level.SEVERE, null, ex);
            } finally {
                f = null;
            }
        }
        return null;
    }

    /**
     * Crea un objeto StreamedContent del archivo PDF del registro de defunción
     *
     * @param relativePath ruta relativa en la que se encuentra ubicado el PDF
     * @param outFileName nombre del archivo PFD
     * @return Objeto StreamedContent del archivo PDF RCD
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

    /**
     * Genera un archivo pdf en la ruta indicada por parámetro haciendo uso de
     * jasper
     *
     * @param parametersReport mapa de parametros
     * @param reportPath ruta ubicacion del archivo jasper
     * @param reportOutPath ruta de salida del archivo pdf
     * @param reportName nombre del jasper a ser leido
     * @param outNameFile nombre del archivo a generar
     * @param isDownload indica si el archivo es descargable
     * @return true si el archivo fue generado exitosamente, en caso contrario
     * false
     */
    public boolean generatePDF(final Map<String, Object> parametersReport, final String reportPath, final String reportOutPath, final String reportName,
            final String outNameFile, final boolean isDownload) {

        boolean generatedFile = true;
        JpaGenericController dao = new JpaGenericController(null);
        final EntityManager em = dao.getEntityManager();
        Session hibernateSession = em.unwrap(Session.class);
        try {
            hibernateSession.doWork(new Work() {
                @Override
                public void execute(Connection c) throws SQLException {
                    File file;
                    try {
                        Map parameters = new HashMap();
                        parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                        parameters.putAll(parameters);
                        parameters.putAll(parametersReport);
                        LOG.log(Level.INFO, "RCD -  generic report ", reportName);

                        file = new File(reportPath, reportName);

                        JasperPrint print = JasperFillManager.fillReport(file.getAbsolutePath(), parameters, c);

                        if (isDownload) {
                            HttpServletResponse httpServletResponse
                                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
                            httpServletResponse.setContentType("application/pdf");
                            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + outNameFile + ".pdf\"");
                            ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                            //Exportar el PDF (generarlo y descargarlo en el navegador)
                            JasperExportManager.exportReportToPdfStream(print, servletOutputStream);
                            servletOutputStream.flush();
                            servletOutputStream.close();
                        } else {
                            file = null;
                            file = new File(reportOutPath, outNameFile + ".pdf");

                            JRPdfExporter exp = new JRPdfExporter();
                            exp.setParameter(JRExporterParameter.JASPER_PRINT, print);
                            FileOutputStream fileOutputStream = new FileOutputStream(file);
                            exp.setParameter(JRExporterParameter.OUTPUT_STREAM, fileOutputStream);
                            exp.exportReport();

                            fileOutputStream.flush();
                            fileOutputStream.close();
                        }
                    } catch (JRException ex) {
                        ex.printStackTrace();
                        if (LOG.isLoggable(Level.SEVERE)) {
                            LOG.info(ex.getMessage());
                        }

                    } catch (IOException ex) {
                        ex.printStackTrace();
                        if (LOG.isLoggable(Level.SEVERE)) {
                            LOG.info(ex.getMessage());
                        }

                    } finally {
                        file = null;

                        if (c != null) {
                            try {
                                c.close();
                            } catch (Exception e) {
                                if (LOG.isLoggable(Level.SEVERE)) {
                                    LOG.info(e.getMessage());
                                }
                            }
                        }
                    }
                }
            });
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            generatedFile = false;
        }
        return generatedFile;
    }
}
