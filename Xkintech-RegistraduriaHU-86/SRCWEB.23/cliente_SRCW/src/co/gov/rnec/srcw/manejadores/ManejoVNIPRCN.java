/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_SERIAL;
import static co.gov.rnec.srcw.util.Utilidades.addZerosToLeft;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO_WS;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_NIP;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.consultas.vniprcn.Apellidos;
import ws.consultas.vniprcn.Caso1VNIPRCN;
import ws.consultas.vniprcn.Caso2VNIPRCN;
import ws.consultas.vniprcn.Caso3VNIPRCN;
import ws.consultas.vniprcn.Caso4VNIPRCN;
import ws.consultas.vniprcn.Cliente;
import ws.consultas.vniprcn.NAF;
import ws.consultas.vniprcn.Nombres;
import ws.consultas.vniprcn.TipodocDoc;

/**
 * Clase encargada de manejar las consultas de la fachada VNIPRCN, en esta clase
 * se crean los parametros (objetos) enviados al web service.
 *
 * @author Jose Polo
 */
public class ManejoVNIPRCN {

    /**
     * Crea un objeto Caso1VNIPRCN con los datos enviados a través de
     * vniprcnDatos
     *
     * @param vniprcnDatos
     * @return objeto tipo Caso1VNIPRCN
     * @throws WebServiceInvocationException
     */
    public static Caso1VNIPRCN createCaso1(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        Caso1VNIPRCN caso1 = new Caso1VNIPRCN();

        caso1.setSerial(addZerosToLeft(vniprcnDatos.getSerial(), TAMANO_SERIAL));
        if (vniprcnDatos.getFechaInscripcion() != null) {
            caso1.setFechaInscripcion(vniprcnDatos.getFechaInscripcion().isEmpty() ? null : vniprcnDatos.getFechaInscripcion());
        }
        caso1.setEstado(vniprcnDatos.getEstado());
        caso1.setCodOficina(vniprcnDatos.getCodOficina());

        return caso1;
    }

    /**
     * Crea un objeto Caso2VNIPRCN con los datos enviados a través de
     * vniprcnDatos
     *
     * @param vniprcnDatos
     * @return objeto tipo Caso2VNIPRCN
     * @throws WebServiceInvocationException
     */
    public static Caso2VNIPRCN createCaso2(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        Caso2VNIPRCN caso2 = new Caso2VNIPRCN();
        caso2.setTipodocDoc(createTipodocDoc(vniprcnDatos.getClaseDoc(), vniprcnDatos.getNumDoc()));
        return caso2;
    }

    /**
     * Crea un objeto Caso3VNIPRCN con los datos enviados a través de
     * vniprcnDatos
     *
     * @param vniprcnDatos
     * @return objeto tipo Caso3VNIPRCN
     * @throws WebServiceInvocationException
     */
    public static Caso3VNIPRCN createCaso3(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        NombresApellidos nombresApellidos = new NombresApellidos(vniprcnDatos.getNombre1(), vniprcnDatos.getNombre2(),
                vniprcnDatos.getApellido1(), vniprcnDatos.getApellido2());
        NAF naf = createNaf(nombresApellidos, vniprcnDatos.getFechaNacimiento());
        Caso3VNIPRCN caso3 = new Caso3VNIPRCN();
        caso3.setNAF(naf);
        if (vniprcnDatos.getGenero().equals(SEXO_VACIO)) {
            caso3.setGenero(SEXO_VACIO_WS);
        } else {
            caso3.setGenero(vniprcnDatos.getGenero());
        }
        caso3.setPaisNacimiento(vniprcnDatos.getPaisNacimiento());
        caso3.setDeptoNacimiento(vniprcnDatos.getDeptoNacimiento());
        caso3.setMpioNacimiento(vniprcnDatos.getMpioNacimiento());
        caso3.setCorregNacimiento(vniprcnDatos.getCorregNacimiento());
        return caso3;
    }

    /**
     * Crea un objeto Caso4VNIPRCN con los datos enviados a través de
     * vniprcnDatos
     *
     * @param vniprcnDatos
     * @return objeto tipo Caso4VNIPRCN
     * @throws WebServiceInvocationException
     */
    public static Caso4VNIPRCN createCaso4(VNIPRCNDatos vniprcnDatos) throws WebServiceInvocationException {
        Caso4VNIPRCN caso4 = new Caso4VNIPRCN();
        caso4.setNIP(addZerosToLeft(vniprcnDatos.getNip(),TAMANO_NUMERO_NIP));
        return caso4;
    }

    /**
     * Crea un objeto TipodocDoc
     *
     * @param claseDoc clase de documento
     * @param numDoc numero de documento
     * @return objeto tipo TipodocDoc
     */
    private static TipodocDoc createTipodocDoc(String claseDoc, String numDoc) {
        TipodocDoc docInfo = new TipodocDoc();
        docInfo.setTipodoc(claseDoc);
        docInfo.setDoc(addZerosToLeft(numDoc,TAMANO_NUMERO_NIP));
        return docInfo;
    }

    /**
     * Crea un objeto NAF
     *
     * @param nombresApellidos
     * @param fechaNacimiento
     * @return objeto NAF
     * @throws WebServiceInvocationException
     */
    private static NAF createNaf(NombresApellidos nombresApellidos, String fechaNacimiento) throws WebServiceInvocationException {
        NAF naf = new NAF();

        naf.setNombres(nombresApellidos.getNombres());
        naf.setApellidos(nombresApellidos.getApellidos());
        if(fechaNacimiento != null){
            naf.setFecha(fechaNacimiento.isEmpty() ? null : fechaNacimiento);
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
     * @return objeto de tipo ws.consultas.vrcn.Cliente
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getClienteVNIPRCNInfo() throws WebServiceInvocationException {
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
