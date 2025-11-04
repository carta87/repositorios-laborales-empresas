/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporte;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;

/**
 * Clase encargada de generar los reportes en los formatos pdf y xsl.
 *
 * @author Cristian Camilo Chaparro A.
 */
public class Exporter {

    /**
     * Nombre del archivo a exportar sin extension.
     */
    private String nombreSalida = "";

    /**
     * Data source con el cual llenar el reporte.jasper.
     */
    private Collection dataSource;

    /**
     * Parametros que se le pasan al reporte.jasper.
     */
    private Map parametros;

    /**
     * Nombre del archivo generado por iReport(archivo.jasper) Teniendo en
     * cuenta que todos los reportes .jasper son alojado en la ruta
     * srcw/webPages/rpt/.
     */
    private String nombreReporteJasper;

    /**
     * Extensión PDF de apara exportar el reporte.
     */
    public static final String TYPEEXPORT_PDF = "pdf";

    /**
     * Extensión EXCEL de apara exportar el reporte.
     */
    public static final String TYPEEXPORT_EXCEL = "xls";

    public static final String PDF = "PDF";
    public static final String EXCEL = "EXCEL";

    /**
     * Constructor
     *
     * @param pathReportJasper Ubicación del reporte compilado por iReport
     * @param parametros Parámetros que requiere el reporte
     * @param datasource Fuente de datos para generar el reporte
     * @param nombreSalidaArchivo Nombre que tendrá el reporte
     */
    public Exporter(String pathReportJasper, Map parametros, List datasource, String nombreSalidaArchivo) {
        this.nombreSalida = nombreSalidaArchivo;
        this.dataSource = datasource;
        this.nombreReporteJasper = pathReportJasper;
        this.parametros = parametros;
    }

    /**
     * Constructor vacio.
     */
    public Exporter() {

    }

    /**
     * Permite ver un PDF en pantalla cuanto el origen de datos es una lista
     *
     * @return
     */
    public boolean visualizarPDF() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();

            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + this.nombreReporteJasper);

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, this.parametros,
                    new JRBeanCollectionDataSource(this.dataSource));

            //Obtener el archivo PDF en forma de array de bytes
            byte[] bytesPdfGenerado = JasperExportManager.exportReportToPdf(jasperPrint);
            InputStream inputStreamPdfGenerado = new ByteArrayInputStream(bytesPdfGenerado);
            HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
            req.getSession().setAttribute(PropertyGetter.getConfigProperty("ATRIBUTO_SESION_BYTES_PDF"), bytesPdfGenerado);
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return false;
    }

    /**
     * Función encargada de procesar el reporte en formateo PDF.
     *
     * @return Estado que indica si se exporto correctamente.
     */
    public boolean exportarAPDF() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.setResponseContentType("application/pdf");
            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + this.nombreReporteJasper);

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, this.parametros,
                    new JRBeanCollectionDataSource(this.dataSource));

            HttpServletResponse httpServletResponse
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            httpServletResponse.setContentType("application/pdf");
            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + this.nombreSalida + "\"" + ".pdf");

            ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

            JasperExportManager.exportReportToPdfStream(jasperPrint, servletOutputStream);
            servletOutputStream.flush();
            servletOutputStream.close();

            FacesContext.getCurrentInstance().responseComplete();

            return true;
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    /**
     * Función encargada de procesar el reporte en formateo PDF a tráves de una
     * conexión para que se realice la ejecuión del query que forma el reporte
     * desde jasper report.
     *
     * @param c conexión a la base de datos.
     * @return Estado que indica si se exporto correctamente.
     */
    public boolean exportarAPDF(Connection c) {
        Logger.getLogger(Exporter.class.getName()).log(Level.INFO, "Comienzo Metodo exportarAPDF", "Comienzo Metodo exportarAPDF");
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.setResponseContentType("application/pdf");
            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + this.nombreReporteJasper);

            JasperPrint print = JasperFillManager.fillReport(reportPath, parametros, c);

            HttpServletResponse httpServletResponse
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            httpServletResponse.setContentType("application/pdf");
            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + nombreSalida + "\".pdf");

            ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

            JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

            servletOutputStream.flush();
            servletOutputStream.close();

            FacesContext.getCurrentInstance().responseComplete();
            Logger.getLogger(Exporter.class.getName()).log(Level.INFO, "Termina Metodo exportarAPDF", "Termina Metodo exportarAPDF");
            return true;
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    /**
     * Función encargada de procesar el reporte en formateo excel.
     *
     * @param c Conexión a la base de datos.
     * @return Estado que indica si se exporto correctamente.
     */
    public boolean exportarAExcel(Connection c) {
        Logger.getLogger(Exporter.class.getName()).log(Level.INFO, "Comienzo Metodo exportarAExcel", "Comienzo Metodo exportarAExcel");
        ServletOutputStream servletOutputStream = null;
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();

            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + this.nombreReporteJasper);

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, parametros, c);

            HttpServletResponse httpServletResponse
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            httpServletResponse.setContentType("application/xlsx");
            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + this.nombreSalida + ".xlsx\"");
            servletOutputStream = httpServletResponse.getOutputStream();
            JRXlsxExporter excelExporter = new JRXlsxExporter();
            excelExporter.setParameter(JRXlsExporterParameter.JASPER_PRINT, jasperPrint);
            excelExporter.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, servletOutputStream);
            excelExporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_COLLAPSE_ROW_SPAN, Boolean.FALSE);

            excelExporter.setParameter(JRXlsExporterParameter.IS_IGNORE_GRAPHICS, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET, Boolean.FALSE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_FONT_SIZE_FIX_ENABLED, Boolean.TRUE);

            excelExporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, Boolean.FALSE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_COLUMNS, Boolean.FALSE);

            excelExporter.exportReport();
            servletOutputStream.flush();
            servletOutputStream.close();
            FacesContext.getCurrentInstance().responseComplete();
            Logger.getLogger(Exporter.class.getName()).log(Level.INFO, "Termina Metodo exportarAExcel", "Termina Metodo exportarAExcel");
            return true;
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        }

        return false;
    }

    /**
     * Función encargada de procesar el reporte en formateo excel.
     *
     * @return Estado que indica si se exporto correctamente.
     */
    public boolean exportarAExcel() {
        ServletOutputStream servletOutputStream = null;
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();

            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + this.nombreReporteJasper);

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, this.parametros,
                    new JRBeanCollectionDataSource(this.dataSource));

            HttpServletResponse httpServletResponse
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            httpServletResponse.setContentType("application/xlsx");
            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + this.nombreSalida + ".xlsx\"");
            servletOutputStream = httpServletResponse.getOutputStream();
            JRXlsxExporter excelExporter = new JRXlsxExporter();
            excelExporter.setParameter(JRXlsExporterParameter.JASPER_PRINT, jasperPrint);
            excelExporter.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, servletOutputStream);
            excelExporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_COLLAPSE_ROW_SPAN, Boolean.FALSE);

            excelExporter.setParameter(JRXlsExporterParameter.IS_IGNORE_GRAPHICS, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE, Boolean.TRUE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET, Boolean.FALSE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_FONT_SIZE_FIX_ENABLED, Boolean.TRUE);

            excelExporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, Boolean.FALSE);
            excelExporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_COLUMNS, Boolean.FALSE);

            excelExporter.exportReport();
            servletOutputStream.flush();
            servletOutputStream.close();
            FacesContext.getCurrentInstance().responseComplete();
            return true;
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        }

        return false;
    }

    /**
     * Método que se engarga de generar un archivo comprimido en formato zip con
     * una serie de pdf especificados.
     *
     * @param parametros Parámetros de configuración en el reporte.
     * @param dataSource Fuente de datos para llenar el reporte.
     * @param jasperFiles Arreglo con los nombres de los reportes a generar.
     * @param nombreSalida Nombre del archivo comprimido que se generará.
     */
    public void exportarPDFS(Map parametros, List dataSource, String[] jasperFiles, String nombreSalida) {
        ZipOutputStream zipfile = null;
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            ServletContext servletContext = (ServletContext) externalContext.getContext();

            HttpServletResponse response
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
            response.setContentType("application/zip");
            response.setHeader("Content-disposition", "attachement; filename=\"" + nombreSalida + ".zip\"");

            zipfile = new ZipOutputStream(response.getOutputStream());

            for (int i = 0; i < jasperFiles.length; i++) {
                String reportPath = servletContext.getRealPath("/rpt/" + jasperFiles[i]);

                JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, parametros,
                        new JRBeanCollectionDataSource(dataSource));

                byte[] pdfAsBytes = JasperExportManager.exportReportToPdf(jasperPrint);
                //byte[] pdfAsBytes = JasperExportManager.exportReportToPdf(jasperPrint, this.parametros, this.dataSource );
                // Create and add the zip entry 
                ZipEntry zipentry = new ZipEntry(nombreSalida + i + ".pdf");
                zipfile.putNextEntry(zipentry);
                zipfile.write(pdfAsBytes);
            }
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                zipfile.close();
            } catch (IOException ex) {
                Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Función que se encarga de generar un archivo zip con una serie de
     * reportes en formatos excel.
     *
     * @param parametros Parámetros de configuración del reporte.
     * @param dataSource Fuente de datos que se envia al reporte para mostrar.
     * @param jasperFiles Conjunto de reportes en formato .jasper .
     * @param nombreSalida nombre que se le dará al reporte.
     */
    public void exportarExcels(Map parametros, Collection dataSource,
            String[] jasperFiles, String nombreSalida) {
        ZipOutputStream zipfile = null;
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            ServletContext servletContext = (ServletContext) externalContext.getContext();

            HttpServletResponse response
                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

            response.setHeader("Content-disposition", "attachement; filename=\"" + nombreSalida + ".zip\"");
            response.setContentType("application/zip");

            zipfile = new ZipOutputStream(response.getOutputStream());

            for (int i = 0; i < jasperFiles.length; i++) {
                String reportPath = servletContext.getRealPath("/rpt/" + jasperFiles[i]);

                JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, parametros,
                        new JRBeanCollectionDataSource(dataSource));

                JRXlsxExporter excelExporter = new JRXlsxExporter();

                ByteArrayOutputStream xlsReport = new ByteArrayOutputStream();

                excelExporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
                excelExporter.setParameter(JRExporterParameter.OUTPUT_STREAM, xlsReport);
                //excelExporter.setParameter(JRExporterParameter.OUTPUT_STREAM, response );
                excelExporter.exportReport();

                byte[] excelAsBytes = xlsReport.toByteArray();

                ZipEntry zipentry = new ZipEntry(nombreSalida + i + ".xls");
                zipfile.putNextEntry(zipentry);
                zipfile.write(excelAsBytes);
                FacesContext.getCurrentInstance().responseComplete();
            }
        } catch (IOException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        } catch (JRException ex) {
            Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                if (zipfile != null) {
                    zipfile.close();
                }
            } catch (IOException ex) {
                Logger.getLogger(Exporter.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
}
