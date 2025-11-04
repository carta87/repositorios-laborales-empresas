/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import static co.gov.rnec.srcw.util.Constantes.CEDULA_DE_CIUDADANIA;
import static co.gov.rnec.srcw.util.Constantes.REGISTRO_CIVIL;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_DOCUMENTO;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_SERIAL;
import static co.gov.rnec.srcw.util.Constantes.TARJETA_DE_IDENTIDAD;
import static co.gov.rnec.srcw.util.Utilidades.addZerosToLeft;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.modelos.RCNDatos;
import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO_WS;
import java.util.ArrayList;
import ws.consultas.vrcn.Apellidos;
import ws.consultas.vrcn.Caso1VRCN;
import ws.consultas.vrcn.Caso2VRCN;
import ws.consultas.vrcn.Caso3VRCN;
import ws.consultas.vrcn.Caso4VRCN;
import ws.consultas.vrcn.Cliente;
import ws.consultas.vrcn.NAF;
import ws.consultas.vrcn.Nombres;
import ws.consultas.vrcn.TipodocDoc;

/**
 * Clase encargada de manejar las consultas de la fachada RCN, en esta clase se
 * crean los parametros (objetos) enviados al web service.
 *
 * @author Jose Polo
 */
public class ManejoRCN {

    /**
     * Crea un objeto Caso1VRCN con los datos enviados a través de rcnDatos
     *
     * @param rcnDatos
     * @return objeto tipo Caso1VRCN
     * @throws WebServiceInvocationException
     */
    public static Caso1VRCN createCaso1(RCNDatos rcnDatos) throws WebServiceInvocationException {
        Caso1VRCN caso1 = new Caso1VRCN();

        caso1.setSerial(addZerosToLeft(rcnDatos.getSerial(), TAMANO_SERIAL));
        if(rcnDatos.getFechaInscrip() != null){
            caso1.setFechaInscripcion(rcnDatos.getFechaInscrip().isEmpty() ? null : rcnDatos.getFechaInscrip());
        }
        caso1.setEstado(rcnDatos.getEstado());
        caso1.setCodOficina(rcnDatos.getCodOficina());

        return caso1;
    }

    /**
     * Crea un objeto Caso2VRCN con los datos enviados a través de rcnDatos
     *
     * @param rcnDatos
     * @return objeto tipo Caso2VRCN
     */
    public static Caso2VRCN createCaso2(RCNDatos rcnDatos) {
        Caso2VRCN caso2 = new Caso2VRCN();
        caso2.setTipodocDoc(createTipodocDoc(rcnDatos.getClaseDoc(), rcnDatos.getNuip()));
        return caso2;
    }

    /**
     * Crea un objeto Caso3VRCN con los datos enviados a través de rcnDatos
     *
     * @param rcnDatos
     * @return objeto Caso3VRCM
     */
    public static Caso3VRCN createCaso3(RCNDatos rcnDatos) {
        Caso3VRCN caso3 = new Caso3VRCN();
        String nuip = rcnDatos.getNuip();
        if (nuip.matches("\\d+")) {
            nuip = addZerosToLeft(nuip, TAMANO_NUMERO_DOCUMENTO);
        }
        caso3.setNUIP(nuip);
        return caso3;
    }

    /**
     * Crea un objeto de tipo Caso4VRCN con los datos enviados a través de
     * rcnDatos
     *
     * @param rcnDatos
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Caso4VRCN createCaso4(RCNDatos rcnDatos) throws WebServiceInvocationException {
        NombresApellidos nombresApellidos = new NombresApellidos(rcnDatos.getPrimerNombre(), rcnDatos.getSegundoNombre(),
                rcnDatos.getPrimerApellido(), rcnDatos.getSegundoApellido());
        NAF naf = createNaf(nombresApellidos, rcnDatos.getFechaNacimiento());
        Caso4VRCN caso4 = new Caso4VRCN();
        caso4.setNAF(naf);
        if (rcnDatos.getGenero().equals(SEXO_VACIO)) {
            caso4.setGenero(SEXO_VACIO_WS);
        } else {
            caso4.setGenero(rcnDatos.getGenero());
        }
        caso4.setPaisNacimiento(rcnDatos.getPaisNacimiento());
        caso4.setDeptoNacimiento(rcnDatos.getDeptoNacimiento());
        caso4.setMpioNacimiento(rcnDatos.getMpioNacimiento());
        caso4.setCorregNacimiento(rcnDatos.getCorregNacimiento());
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
        if (claseDoc.equals(CEDULA_DE_CIUDADANIA) || claseDoc.equals(REGISTRO_CIVIL) || claseDoc.equals(TARJETA_DE_IDENTIDAD)) {
            numDoc = addZerosToLeft(numDoc, TAMANO_NUMERO_DOCUMENTO);
        }
        docInfo.setDoc(numDoc);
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
        naf.setFecha(fechaNacimiento.isEmpty() ? null : fechaNacimiento);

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
    public static Cliente getClienteRCNInfo() throws WebServiceInvocationException {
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
