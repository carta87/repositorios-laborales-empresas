/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.consultas.vinculacion.Cliente;
import ws.consultas.vinculacion.ConsultaVinculacion;

/**
 * Clase encargada de manejar la fachada Vinculacion, en esta clase se crean los
 * parametros (objetos) enviados al web service.
 *
 * @author ljreyes
 */
public class ManejoConsultaVinculacion {
    
    /**
     * Crea un objeto {@code ConsultaVinculacion} con el datod de la consulta de vinculación.
     * 
     * @param nuipNip
     *        nuip o nip a consultar.
     * 
     * @return objeto tipo {@code ConsultaVinculacion}.
     */
    public static ConsultaVinculacion createCasoConsulta(String nuipNip) {
        ConsultaVinculacion consultaVinculacion = new ConsultaVinculacion();
        consultaVinculacion.setNUIPNIP(Utilidades.addZerosToLeft(nuipNip, Constantes.TAMANO_NUMERO_DOCUMENTO));
        return consultaVinculacion;
    }

    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión.
     *
     * @return objeto de tipo {@code ws.consultas.vinculacion.Cliente}
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getCliente() throws WebServiceInvocationException {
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
