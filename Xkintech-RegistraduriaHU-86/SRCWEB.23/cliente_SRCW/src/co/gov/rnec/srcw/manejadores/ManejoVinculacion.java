/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.VinculacionDatos;
import co.gov.rnec.srcw.util.Constantes;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.operaciones.vinculacion.Cliente;
import ws.operaciones.vinculacion.Vinculacion;

/**
 * Clase encargada de manejar las consultas de la fachada Vinculacion, en esta clase se
 * crean los parametros (objetos) enviados al web service.
 * 
 * @author ljreyes
 */
public class ManejoVinculacion {
    
    /**
     * Mapea el objeto {@code VinculacionDatos} al tipo de dato a enviar en la vinculación.
     * 
     * @param datosVinculacion
     *        información de cédula y rcn a vincular.
     * 
     * @return objeto {@code Vinculacion} a enviar al webservice.
     */
    public static Vinculacion crearObjetoVinculacion(VinculacionDatos datosVinculacion) {
        Vinculacion vinculacion = new Vinculacion();
        vinculacion.setCIUDNuip(datosVinculacion.getCiudNuip());
        vinculacion.setCIUDApellido1(datosVinculacion.getCiudApellido2());
        vinculacion.setCIUDApellido2(datosVinculacion.getCiudApellido2());
        vinculacion.setCIUDNombre1(datosVinculacion.getCiudNombre1());
        vinculacion.setCIUDNombre2(datosVinculacion.getCiudNombre2());
        vinculacion.setCIUDNacFecha(datosVinculacion.getCiudFechaNacimiento());
        vinculacion.setCIUDSexo(datosVinculacion.getCiudSexo());
        vinculacion.setCIUDNacPais(datosVinculacion.getCiudCodigoPaisNacimiento());
        vinculacion.setCIUDNacDepto(datosVinculacion.getCiudCodigoDepartamentoNacimiento());
        vinculacion.setCIUDNacMpio(datosVinculacion.getCiudCodigoMunicipioNacimiento());
        vinculacion.setCIUDNacCodCor(datosVinculacion.getCiudCodigoCorrregimientoNacimiento());
        vinculacion.setCIUDNacExtMpioCod(datosVinculacion.getCiudCodigoMunicipioExteriorNacimiento());
        vinculacion.setRCNSerial(Utilidades.addZerosToLeft(datosVinculacion.getRcnSerial(), Constantes.TAMANO_SERIAL));
        vinculacion.setRCNInscFecha(datosVinculacion.getRcnFechaInscripcion());
        vinculacion.setRCNNIP(datosVinculacion.getRcnNIP());
        vinculacion.setRCNApellido1(datosVinculacion.getRcnApellido1());
        vinculacion.setRCNApellido2(datosVinculacion.getRcnApellido2());
        vinculacion.setRCNNombre1(datosVinculacion.getRcnNombre1());
        vinculacion.setRCNNombre2(datosVinculacion.getRcnNombre2());
        vinculacion.setRCNSexo(datosVinculacion.getRcnSexo());
        vinculacion.setRCNNacFecha(datosVinculacion.getRcnFechaNacimiento());
        
        return vinculacion;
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
