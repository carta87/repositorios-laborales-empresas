/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.complementacion.NotaDatos;
import co.gov.rnec.srcw.modelos.complementacion.rcd.ComplementacionRCDDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.operaciones.complementacion.rcd.Cliente;
import ws.operaciones.complementacion.rcd.ComplementacionRCD;
import ws.operaciones.complementacion.rcd.Nota;
import ws.operaciones.complementacion.rcd.Notas;


/**
 * Clase encargada de manejar la complementacion de rcd de la fachada, en esta clase se
 * crean los parametros (objetos) enviados al web service.
 * @author jdsanchez
 */
public class ManejoComplementacionRCD {
    
    public static ComplementacionRCD crearObjetoComplemtacionRCD(ComplementacionRCDDatos datosComplementacionRCD){
        ComplementacionRCD complementacionRCD = new ComplementacionRCD();
        complementacionRCD.setIdDoc(datosComplementacionRCD.getIdDoc());
        complementacionRCD.setIdDocTipo(datosComplementacionRCD.getIdDocTipo());
        complementacionRCD.setInscrFecha(complementacionRCD.getInscrFecha());
        if(datosComplementacionRCD.getNotas() != null && datosComplementacionRCD.getNotas().getNota() != null && !datosComplementacionRCD.getNotas().getNota().isEmpty()){
            complementacionRCD.setNotas(new Notas());
            Notas notas = new Notas();
            for(NotaDatos nd: datosComplementacionRCD.getNotas().getNota()){
                Nota nota = new Nota();
                nota.setCodigoNota(nd.getCodigoNota());
                nota.setFecha(nd.getFecha());
                nota.setFirma(nd.getFirma());
                nota.setTextoNota(nd.getTextoNota());
                notas.getNota().add(nota);
            }           
            complementacionRCD.setNotas(notas);
        }
        complementacionRCD.setOficina(datosComplementacionRCD.getOficina());
        complementacionRCD.setSerial(complementacionRCD.getSerial());
        return complementacionRCD;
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
