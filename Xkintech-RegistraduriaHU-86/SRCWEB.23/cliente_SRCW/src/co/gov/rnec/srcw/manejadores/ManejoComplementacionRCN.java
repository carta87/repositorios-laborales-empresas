/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.complementacion.NotaDatos;
import co.gov.rnec.srcw.modelos.complementacion.rcn.ComplementacionRCNDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.operaciones.complementacion.rcn.Cliente;
import ws.operaciones.complementacion.rcn.ComplementacionRCN;
import ws.operaciones.complementacion.rcn.Nota;
import ws.operaciones.complementacion.rcn.Notas;

/**
 * Clase encargada de manejar la complementación rcn de la fachada ComplementacionRCN, en esta clase se
 * crean los parametros (objetos) envaidos al web service
 * @author jdsanchez
 */
public class ManejoComplementacionRCN {
    
    
    public static ComplementacionRCN crearObjetoComplementacionRCN(ComplementacionRCNDatos datosComplementacionRCN){
        ComplementacionRCN complementacionRCN = new ComplementacionRCN();
        complementacionRCN.setInscrFecha(datosComplementacionRCN.getInscrFecha());
        complementacionRCN.setNIP(datosComplementacionRCN.getNip());
        complementacionRCN.setNUIP(datosComplementacionRCN.getNuip() );
        if(datosComplementacionRCN.getNotas() != null && datosComplementacionRCN.getNotas().getNota() != null && !datosComplementacionRCN.getNotas().getNota().isEmpty()){
            complementacionRCN.setNotas(new Notas());
            Notas notas = new Notas();
            for(NotaDatos nd: datosComplementacionRCN.getNotas().getNota()){
                Nota nota = new Nota();
                nota.setCodigoNota(nd.getCodigoNota());
                nota.setFecha(nd.getFecha());
                nota.setFirma(nd.getFirma());
                nota.setTextoNota(nd.getTextoNota());
                notas.getNota().add(nota);
            }           
            complementacionRCN.setNotas(notas);
        }
        complementacionRCN.setOficina(datosComplementacionRCN.getOficina());
        complementacionRCN.setSerial(datosComplementacionRCN.getSerial());
        complementacionRCN.setTipoRCN(datosComplementacionRCN.getTipoRCN());
        return complementacionRCN;
    }
    
    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión
     *
     * @return objeto de tipo ws.operaciones.complementacion.rcn.Cliente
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
