/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.fachadas.VTIFacade;
import co.gov.rnec.srcw.model.SircTI;
import java.text.ParseException;
import java.util.List;
import co.gov.rnec.srcw.modelos.VTIDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vti.RegistroVTI;

/**
 *
 * @author User
 */
public class ConsultarWebServiceTI {

    private static final VTIFacade VTIFACADEINSTANCE = VTIFacade.getInstance();

    public static List<SircTI> buscarNumDocTI(String numDocIdentitad)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VTIDatos vtiDatos = new VTIDatos(numDocIdentitad);
        List<RegistroVTI> registroVTIList = VTIFACADEINSTANCE.consultarVTIIDSYSTEMCaso1(vtiDatos);
        List<SircTI> sircTIList = Adaptador.adaptaListSircTI(registroVTIList);
        return sircTIList;
    }
    
}
