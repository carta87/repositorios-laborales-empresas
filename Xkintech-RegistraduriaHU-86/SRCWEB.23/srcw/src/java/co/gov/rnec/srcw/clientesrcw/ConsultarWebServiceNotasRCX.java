/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.fachadas.ConsultaNotasRCXFacade;
import co.gov.rnec.srcw.modelos.notasRcx.WSNotaRCx2;
import co.gov.rnec.srcw.modelos.notasRcx.WSResultadoConsultaNotasRCX;
import co.gov.rnec.srcw.operaciones.consultas.ConsultaNotas;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.DateOperations;
import static co.gov.rnec.srcw.utilities.DateOperations.getFechaFormateada;
import java.text.ParseException;
import java.util.Date;



/**
 *
 * Clase para que los metodos en SRCW realicen las consultas al servicio web
 * notasRCX
 *
 * @author Carlos Tafur 
 */
public class ConsultarWebServiceNotasRCX {
    
    private static final ConsultaNotasRCXFacade NOTASRCXFACADEINSTANCE = ConsultaNotasRCXFacade.getInstance();
    
     /**
     * Consulta los registros por serial
     *
     * @param fechaInscripcion
     * @param serial del registro
     * @param tipoRegistro
     * @return obejtos rcx con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static WSResultadoConsultaNotasRCX consultarNotasRCX(Date fechaInscripcion, String serial, String tipoRegistro) throws WebServiceInvocationException, ParseException, NumberFormatException {
         
       WSResultadoConsultaNotasRCX registroNotasRCX = NOTASRCXFACADEINSTANCE.consultarNotasRcx(getFechaFormateada(fechaInscripcion,DateOperations.DATE_FORMAT_YYYYMMDD ), serial, tipoRegistro);
        return registroNotasRCX  == null ?  new WSResultadoConsultaNotasRCX(): registroNotasRCX  ;
    }
       
}
