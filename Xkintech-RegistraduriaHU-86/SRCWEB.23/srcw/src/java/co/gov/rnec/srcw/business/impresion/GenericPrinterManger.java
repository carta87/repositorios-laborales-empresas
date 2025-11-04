/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;

/**
 * Usada para generacion de archivos
 * Fecha Creacion: 10/10/2016
 * 
 * @author Jaime Aguilar IDSYSTEM
 */
public class GenericPrinterManger {
    private static final Logger log = Logger.getLogger(GenericPrinterManger.class.getName());

    
    /**
     * Genera un archivo pdf en la ruta indicada por parmetro haciendo uso de jasper
     * <br>Fecha creación 10/10/2016
     * 
     * @param parametersReport      mapa de parametros
     * @param reportPath            ruta ubicacion del archivo jasper
     * @param reportOutPath         ruta de salida del archivo pdf
     * @param reportName            nombre del jasper a ser leido
     * @param outNameFile           nombre del archivo a generar
     * @param isDownload            indica si el archivo es descargable
     * @author Jaime Aguilar
     * @return true si el archivo fue generado exitosamente, en caso contrario false
     */
    public static boolean generatePDF(final Map<String, Object> parametersReport, final String reportPath, final String reportOutPath, final String reportName, 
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
                        System.out.println("generic report "+reportName);
                        
                        file = new File(reportPath, reportName);
                        
                        JasperPrint print = JasperFillManager.fillReport(file.getAbsolutePath(), parameters, new  JREmptyDataSource());
                        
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
                        //FacesContext.getCurrentInstance().responseComplete();
                    } catch (JRException ex) {
                        ex.printStackTrace();
                        if(log.isLoggable(Level.SEVERE)) log.info(ex.getMessage());

                    } catch (IOException ex) {
                        ex.printStackTrace();
                        if(log.isLoggable(Level.SEVERE)) log.info(ex.getMessage());
                    
                    } finally {
                        file = null;
                        
                        if (c != null) {
                            try {
                                c.close();
                            } catch (Exception e) {
                                if(log.isLoggable(Level.SEVERE)) log.info(e.getMessage());
                            }
                        }
                    }
                }
            });
        } catch (Exception ex) {
            Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
            generatedFile = false;

        }
        return generatedFile;
    }
}
