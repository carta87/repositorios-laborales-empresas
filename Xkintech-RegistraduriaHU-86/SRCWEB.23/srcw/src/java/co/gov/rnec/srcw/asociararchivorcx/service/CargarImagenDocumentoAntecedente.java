/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.asociararchivorcx.service;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.DocumentoAntecedenteDao;
import co.gov.rnec.srcw.dataaccess.dao.IDocumentoAntecedenteDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

/**
 * <p>
 * Servlet para la carga de imagen documento antecedente en el navegador
 * <br>Fecha de creación: 09/12/2016</p>
 *
 * @author Jaime Aguilar
 */
@WebServlet(name = "CargarImagenDocumentoAntecedente", urlPatterns = {"/CargarImagenDocumentoAntecedente"})
public class CargarImagenDocumentoAntecedente extends HttpServlet {

    private static final Logger logger = Logger.getLogger(CargarImagenDocumentoAntecedente.class.getName());
    private static final String ASOCIAR_IMAGEN = "AI";
    private static final String CONSULTAR_IMAGEN = "CI";
    private static IDocumentoAntecedenteDao antecedenteDao = new DocumentoAntecedenteDao();

    /**
     * Global para tipo de registro RCD
     */
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Global para tipo de registro RCM
     */
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");

    /**
     * Global para tipo de registro RCN
     */
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * Conector a la tabla RCM
     */
    private JpaGenericController<Rcn> jpaRcn;

    /**
     * Conector a la tabla RCD
     */
    private JpaGenericController<Rcd> jpaRcd;

    /**
     * Conector a la tabla RCM
     */
    private JpaGenericController<Rcm> jpaRcm;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String tipoRcx = request.getParameter("tipoRcx");
        String codOficina = request.getParameter("codOficina");
        String codTipoAntecedente = request.getParameter("codTipoAntecedente");
        String oparacion = request.getParameter("operacion");
        String idRcx = request.getParameter("idRcx");

        if (logger.isLoggable(Level.INFO)) {
            logger.log(Level.INFO, "tipoRcx = {0}", tipoRcx);
            logger.log(Level.INFO, "codOficina = {0}", codOficina);
            logger.log(Level.INFO, "codTipoAntecedente = {0}", codTipoAntecedente);
            logger.log(Level.INFO, "oparacion = {0}", oparacion);
            logger.log(Level.INFO, "idRcx = {0}", idRcx);
        }

        jpaRcn = new JpaGenericController<>(Rcn.class);
        jpaRcd = new JpaGenericController<>(Rcd.class);
        jpaRcm = new JpaGenericController<>(Rcm.class);

        String rutaImagen = "";
        String imagenAntecedentes;
        InputStream inputStreamPdfGenerado;
        byte[] bytesPdfGenerado;
        if (tipoRcx.equals(TIPO_REGISTRO_DEFUNCION)) {
            Rcd rcd = jpaRcd.find(Integer.parseInt(idRcx));
            rutaImagen = rcd.getImagenAntecedentes() != null ? rcd.getCodOficinaRCD().getCodOficina() + "/" + TIPO_REGISTRO_DEFUNCION + "/" + rcd.getImagenAntecedentes() : "";
        }

        if (tipoRcx.equals(TIPO_REGISTRO_MATRIMONIO)) {
            Rcm rcm = jpaRcm.find(Integer.parseInt(idRcx));
            rutaImagen = rcm.getImagenAntecedentes() != null ? rcm.getCodOficinaRCM().getCodOficina() + "/" + TIPO_REGISTRO_MATRIMONIO + "/" + rcm.getImagenAntecedentes() : "";
        }

        if (tipoRcx.equals(TIPO_REGISTRO_NACIMIENTO)) {
            Rcn rcn = jpaRcn.find(Integer.parseInt(idRcx));
            rutaImagen = rcn.getImagenAntecedentes() != null ? rcn.getCodOficina().getCodOficina() + "/" + TIPO_REGISTRO_NACIMIENTO + "/" + rcn.getImagenAntecedentes() : "";
        }

        if (!rutaImagen.isEmpty()) {
            rutaImagen = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES") + "/" + rutaImagen;
            File archivoImagenAntecedentes = new File(rutaImagen);
            if (archivoImagenAntecedentes.exists()) {
                inputStreamPdfGenerado = FileUtils.openInputStream(archivoImagenAntecedentes);
                bytesPdfGenerado = IOUtils.toByteArray(inputStreamPdfGenerado);
                response.setContentType("application/pdf");
                response.setContentLength(bytesPdfGenerado.length);
                response.getOutputStream().write(bytesPdfGenerado);
            }
        }

    }

}
