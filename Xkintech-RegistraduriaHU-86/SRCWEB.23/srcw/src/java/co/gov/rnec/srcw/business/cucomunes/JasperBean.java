/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;

/**
 *
 * @author Camilo
 */
@ManagedBean
@ViewScoped
public class JasperBean implements Serializable {

    private final String ATRIBUTO_SESION_BYTES_PDF = PropertyGetter.getConfigProperty("ATRIBUTO_SESION_BYTES_PDF");
    private byte[] bytesPdfGenerado;
    private InputStream inputStreamPdfGenerado;

    /**
     * Creates a new instance of JasperBean
     */
    public JasperBean() {
    }

    @PostConstruct
    public void init() {
        System.out.println("PostConstruct JASPERBEAN");
    }

    public void imprimirJasper(final Map parametersL, final String rutaJasper, final String nommbrePdf) {
        JpaGenericController dao = new JpaGenericController(null);
        final EntityManager em = dao.getEntityManager();
        Session hibernateSession = em.unwrap(Session.class);
        hibernateSession.doWork(new Work() {
            @Override
            public void execute(Connection c) throws SQLException {
                try {
                    Map parameters = new HashMap();
                    parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                    parameters.putAll(parametersL);
                    JasperPrint print = JasperFillManager.fillReport(rutaJasper, parameters, c);
                    HttpServletResponse httpServletResponse
                            = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
                    httpServletResponse.setContentType("application/pdf");
                    httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"" + nommbrePdf + ".pdf\"");
                    ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();
                    //Exportar el PDF (generarlo y descargarlo en el navegador)
                    JasperExportManager.exportReportToPdfStream(print, servletOutputStream);
                    servletOutputStream.flush();
                    servletOutputStream.close();
                    FacesContext.getCurrentInstance().responseComplete();
                } catch (JRException ex) {
                    Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
                } catch (IOException ex) {
                    Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    public void generarPDFParaVisualizar(final Map parametersL, final String rutaJasper, final String nommbrePdf) {
        JpaGenericController dao = new JpaGenericController(null);
        final EntityManager em = dao.getEntityManager();
        Session hibernateSession = em.unwrap(Session.class);
        hibernateSession.doWork(new Work() {
            @Override
            public void execute(Connection c) throws SQLException {
                try {
                    Map parameters = new HashMap();
                    parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                    parameters.putAll(parametersL);
                    JasperPrint print = JasperFillManager.fillReport(rutaJasper, parameters, c);
                    //Obtener el archivo PDF en forma de array de bytes
                    bytesPdfGenerado = JasperExportManager.exportReportToPdf(print);
                    inputStreamPdfGenerado = new ByteArrayInputStream(bytesPdfGenerado);
                    HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
                    req.getSession().setAttribute(ATRIBUTO_SESION_BYTES_PDF, bytesPdfGenerado);
                } catch (JRException ex) {
                    Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    public void generarPDFParaVisualizar(String rutaPdf) {
        try {
            File archivoPdf = new File(rutaPdf);
            inputStreamPdfGenerado = FileUtils.openInputStream(archivoPdf);
            bytesPdfGenerado = IOUtils.toByteArray(inputStreamPdfGenerado);
            HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
            req.getSession().setAttribute(ATRIBUTO_SESION_BYTES_PDF, bytesPdfGenerado);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(JasperBean.class.getName()).log(Level.WARNING, "No se encontro la ruta {0}", rutaPdf);
        } catch (IOException ex) {
            Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void generarPDFParaVisualizar(byte[] Pdf) {
        try {
            bytesPdfGenerado = Pdf;
            HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
            req.getSession().setAttribute(ATRIBUTO_SESION_BYTES_PDF, bytesPdfGenerado);
        } catch (Exception ex) {
            Logger.getLogger(JasperBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public boolean pdfGeneradoExitosamente() {
        return bytesPdfGenerado != null && bytesPdfGenerado.length > 0;
    }

    public byte[] getBytesPdfGenerado() {
        return bytesPdfGenerado;
    }

    public InputStream getInputStreamPdfGenerado() {
        return inputStreamPdfGenerado;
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
