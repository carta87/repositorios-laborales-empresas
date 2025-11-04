/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.capturafirmahuellaimplicados;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author EDUARDO
 */
@Deprecated
@WebServlet(name = "CargarImagenServlet", urlPatterns = {"/CargarImagenServlet"})
public class CargarImagenServlet extends HttpServlet {

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idIm = request.getParameter("idImagen");
        if (idIm != null && !idIm.isEmpty()) {
            Integer idImagen = Integer.parseInt(idIm);
            JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
            Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                    new String[]{"idImagenFirmaHuellaDigital"}, idImagen);
            if (captura == null) {
                return;
            }
            String rutaArchivoFirmas = PropertyGetter.getConfigProperty("RUTA_FIRMA_HUELLA");
            //String rutaArchivoFirmas = "C:\\ejemplos";
            File dumpFile = new File(rutaArchivoFirmas + "/" + captura.getNombreArchivo());
            if (dumpFile.exists()) {
                try {
                    FileInputStream fis = new FileInputStream(dumpFile);
                    BufferedInputStream inputStream = new BufferedInputStream(fis);
                    byte[] fileBytes = new byte[(int) dumpFile.length()];

                    //response.setContentType(getServletContext().getMimeType("image/jpeg"));
                    //response.setContentLength(fileBytes.length);
                    //response.setHeader("Content-Disposition", "inline;filename=\"" + "imagen\"");

                    inputStream.read(fileBytes);
                    inputStream.close();
                    InputStream inputStreamImagen = new ByteArrayInputStream(Arrays.copyOfRange(fileBytes, Integer.parseInt(captura.getPosicionInicial()) - 1, Integer.parseInt(captura.getPosicionInicial()) + Integer.parseInt(captura.getLongitud()) - 1));
                    int read = 0;
                    OutputStream os = response.getOutputStream();
                    //while ((read = inputStreamImagen.read(fileBytes)) != -1) {
                    read = inputStreamImagen.read(fileBytes);
                        os.write(fileBytes, 0, read);
                    //}
                    os.flush();
                    os.close();
                    //jpaCaptura.getEntityManager().close();
                } catch (IOException ex) {
                    Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
                } catch (NumberFormatException ex) {
                    Logger.getLogger(CapturaFirmaHuellaImplicados.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }

    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
