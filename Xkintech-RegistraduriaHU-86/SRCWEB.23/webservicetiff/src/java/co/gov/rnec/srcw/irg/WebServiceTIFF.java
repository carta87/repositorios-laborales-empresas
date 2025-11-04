/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.irg;

import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;

/**
 *
 * @author LEONARDO HERRERA
 */
@WebService(serviceName = "WebServiceTIFF")
public class WebServiceTIFF {

    /**
     * This is a sample web service operation
     */
    @WebMethod(operationName = "generarImagen")
    public String generarImagen(@WebParam(name = "rutaPdf") String rutaPdf, @WebParam(name = "rutaImagen") String rutaImagen) {
        Proceso proceso = new Proceso();
        return proceso.generarImagen(rutaPdf, rutaImagen);
    }
}
