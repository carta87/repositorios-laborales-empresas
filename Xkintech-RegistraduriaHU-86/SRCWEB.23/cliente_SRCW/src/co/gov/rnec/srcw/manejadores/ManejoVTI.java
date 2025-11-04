/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.modelos.VTIDatos;
import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO_WS;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_DOCUMENTO;
import static co.gov.rnec.srcw.util.Utilidades.addZerosToLeft;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.consultas.vti.Apellidos;
import ws.consultas.vti.Caso1VTI;
import ws.consultas.vti.Caso2VTI;
import ws.consultas.vti.Cliente;
import ws.consultas.vti.NAF;
import ws.consultas.vti.Nombres;

/**
 * Clase encargada de manejar las consultas de la fachada VTI, en esta clase se
 * crean los parametros (objetos) enviados al web service.
 *
 * @author Jose Polo
 */
public class ManejoVTI {

    /**
     * Crea un objeto Caso1VTI con los datos enviados a través de vtiDatos
     *
     * @param vtiDatos
     * @return objeto tipo Caso1VTI
     */
    public static Caso1VTI createCaso1(VTIDatos vtiDatos) {
        Caso1VTI caso1 = new Caso1VTI();
        caso1.setNumDocIdentidad(addZerosToLeft(vtiDatos.getNumDocIdentidad(), TAMANO_NUMERO_DOCUMENTO));
        return caso1;
    }

    /**
     * Crea un objeto Caso2VTI con los datos enviados a través de vtiDatos
     *
     * @param vtiDatos
     * @return objeto tipo Caso1VTI
     * @throws WebServiceInvocationException
     */
    public static Caso2VTI createCaso2(VTIDatos vtiDatos) throws WebServiceInvocationException {
        NAF naf = createNaf(new NombresApellidos(vtiDatos.getNombre1(), vtiDatos.getNombre2(),
                vtiDatos.getApellido1(), vtiDatos.getApellido2()), vtiDatos.getFechaNacimiento());
        Caso2VTI caso2 = new Caso2VTI();
        caso2.setNAF(naf);
        if (vtiDatos.getGenero().equals(SEXO_VACIO)) {
            caso2.setGenero(SEXO_VACIO_WS);
        } else {
            caso2.setGenero(vtiDatos.getGenero());
        }
        return caso2;
    }

    /**
     * Crea un objeto NAF
     *
     * @param nombresApellidos
     * @param fechaCelebracion
     * @return objeto NAF
     * @throws WebServiceInvocationException
     */
    private static NAF createNaf(NombresApellidos nombresApellidos, String fechaCelebracion) throws WebServiceInvocationException {
        NAF naf = new NAF();

        naf.setNombres(nombresApellidos.getNombres());
        naf.setApellidos(nombresApellidos.getApellidos());
        if(fechaCelebracion != null){
            naf.setFecha(fechaCelebracion.isEmpty() ? null : fechaCelebracion);
        }
        return naf;
    }

    /**
     * clase interna para el manejo de los datos Nombres y Apellidos
     */
    private static class NombresApellidos {

        Nombres nombres = new Nombres();
        Apellidos apellidos = new Apellidos();

        public NombresApellidos(String nombre1, String nombre2, String apellido1, String apellido2) {
            this.nombres.setNombre1(nombre1);
            if (nombre2 != null && !nombre2.isEmpty()) {
                this.nombres.setNombre2(nombre2);
            }
            this.apellidos.setApellido1(apellido1);
            if (apellido2 != null && !apellido2.isEmpty()) {
                this.apellidos.setApellido2(apellido2);
            }
        }

        public Nombres getNombres() {
            return nombres;
        }

        public Apellidos getApellidos() {
            return apellidos;
        }
    }

    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión
     *
     * @return objeto de tipo ws.consultas.vti.Cliente
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getClienteVTIInfo() throws WebServiceInvocationException {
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
