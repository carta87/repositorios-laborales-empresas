/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.complementacion.NotaDatos;
import co.gov.rnec.srcw.modelos.complementacion.rcm.ComplementacionRCMDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.operaciones.complementacion.rcm.Cliente;
import ws.operaciones.complementacion.rcm.ComplementacionRCM;
import ws.operaciones.complementacion.rcm.Nota;
import ws.operaciones.complementacion.rcm.Notas;

/**
 * Clase encargada de manejar la complementacion de rcm de la fachada, en esta clase se
 * crean los parametros (objetos) enviados al web service.
 * @author jdsanchez
 */
public class ManejoComplementacionRCM {
    
    public static ComplementacionRCM crearObjetoComplemtacionRCM(ComplementacionRCMDatos datosComplementacionRCM){
        ComplementacionRCM complementacionRCM = new ComplementacionRCM();
        complementacionRCM.setEsposaIdDoc(datosComplementacionRCM.getEsposaIdDoc());
        complementacionRCM.setEsposaIdDocTipo(datosComplementacionRCM.getEsposaIdDocTipo());
        complementacionRCM.setEsposoIdDoc(datosComplementacionRCM.getEsposoIdDoc());
        complementacionRCM.setEsposoIdDocTipo(datosComplementacionRCM.getEsposoIdDocTipo());
        complementacionRCM.setInscrFecha(datosComplementacionRCM.getInscrFecha());
        if(datosComplementacionRCM.getNotas() != null && datosComplementacionRCM.getNotas().getNota() != null && !datosComplementacionRCM.getNotas().getNota().isEmpty()){
            complementacionRCM.setNotas(new Notas());
            Notas notas = new Notas();
            for(NotaDatos nd: datosComplementacionRCM.getNotas().getNota()){
                Nota nota = new Nota();
                nota.setCodigoNota(nd.getCodigoNota());
                nota.setFecha(nd.getFecha());
                nota.setFirma(nd.getFirma());
                nota.setTextoNota(nd.getTextoNota());
                notas.getNota().add(nota);
            }           
            complementacionRCM.setNotas(notas);
        }
        complementacionRCM.setOficina(datosComplementacionRCM.getOficina());
        complementacionRCM.setSerial(complementacionRCM.getSerial());
        return complementacionRCM;
    }
    
    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión
     *
     * @return objeto de tipo ws.consultas.vrcn.Cliente
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getClienteInfo() throws WebServiceInvocationException {
        Cliente cliente = new Cliente();
        ConsultasBD datosConexionCliente = ConsultasBD.getInstanceConsultaBD();
        
        ArrayList<String> datosCliente = datosConexionCliente.getClienteInfoDB();
        cliente.setIPHost(datosCliente.get(0));
        cliente.setIPCliente(datosCliente.get(1));
        cliente.setMACHost(datosCliente.get(2));
        cliente.setMACCliente(datosCliente.get(3));
        cliente.setIDCliente(datosCliente.get(4));
        cliente.setClaveCliente(datosCliente.get(5));
        
        return cliente;
    }
    
}
