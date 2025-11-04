package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.modelos.RCDDatos;
import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import static co.gov.rnec.srcw.util.Constantes.CEDULA_DE_CIUDADANIA;
import static co.gov.rnec.srcw.util.Constantes.REGISTRO_CIVIL;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_DOCUMENTO;
import static co.gov.rnec.srcw.util.Constantes.TARJETA_DE_IDENTIDAD;
import static co.gov.rnec.srcw.util.Utilidades.addZerosToLeft;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO;
import static co.gov.rnec.srcw.util.Constantes.SEXO_VACIO_WS;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_SERIAL;
import java.util.ArrayList;
import ws.consultas.vrcd.Caso1VRCD;
import ws.consultas.vrcd.TipodocDoc;
import ws.consultas.vrcd.Caso2VRCD;
import ws.consultas.vrcd.Nombres;
import ws.consultas.vrcd.Apellidos;
import ws.consultas.vrcd.NAF;
import ws.consultas.vrcd.Caso3VRCD;
import ws.consultas.vrcd.Cliente;
import ws.consultas.vrcd.ConsultaVRCDRequest;

/**
 *
 * Clase encargada de manejar la fachada RCD, en esta clase se crean los
 * parametros (objetos) enviados al web service.
 *
 * @author José Polo
 */
public class ManejoRCD {

    /**
     * Metodo de armado caso 1 Morpho con datos de clase rcdDatos
     *
     * @param rcdDatos
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Caso1VRCD createCaso1(RCDDatos rcdDatos) throws WebServiceInvocationException {

        Caso1VRCD caso1 = new Caso1VRCD();

        if (rcdDatos != null) {
            if (rcdDatos.getSerial() != null) {
                caso1.setSerial(addZerosToLeft(rcdDatos.getSerial(), TAMANO_SERIAL));
            }
            if (rcdDatos.getFechaInscrip() != null) {
                caso1.setFechaInscripcion(rcdDatos.getFechaInscrip().isEmpty() ? null: rcdDatos.getFechaInscrip());
            }
            if (rcdDatos.getEstado() != null) {
                caso1.setEstado(rcdDatos.getEstado());
            }
            if (rcdDatos.getCodOficina() != null) {
                caso1.setCodOficina(rcdDatos.getCodOficina());
            }
        }

        return caso1;
    }

    /**
     * Metodo de armado caso 2 Morpho con datos de clase TipodocDoc
     *
     *
     * @param rcdDatos
     * @return
     */
    public static Caso2VRCD createCaso2(RCDDatos rcdDatos) {
        Caso2VRCD caso2 = new Caso2VRCD();
        caso2.setTipodocDoc(getTipodocDoc(rcdDatos.getTipodoc(), rcdDatos.getDoc()));
        return caso2;
    }

    /**
     * Metodo de armado caso 3 Morpho con datos de clases naf, genero y rcdDatos
     *
     * @param rcdDatos
     *
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Caso3VRCD createCaso3(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso3VRCD caso3 = new Caso3VRCD();
        caso3.setNAF(getNAF(rcdDatos));
        if (rcdDatos.getGenero().equals(SEXO_VACIO)) {
            caso3.setGenero(SEXO_VACIO_WS);
        } else {
            caso3.setGenero(rcdDatos.getGenero());
        }
        caso3.setPaisDefuncion(rcdDatos.getPaisDefuncion());
        caso3.setDeptoDefuncion(rcdDatos.getDeptoDefuncion());
        caso3.setMpioDefuncion(rcdDatos.getDeptoDefuncion());
        caso3.setCorregDefuncion(rcdDatos.getCorregDefuncion());
        caso3.setDefextmpiocod(rcdDatos.getDefextmpiocod());
        return caso3;
    }

    /**
     * Crea un objeto TipodocDoc
     *
     * @param claseDoc
     * @param numDoc
     * @return tipodocDoc
     */
    private static TipodocDoc getTipodocDoc(String claseDoc, String numDoc) {
        TipodocDoc docInfo = new TipodocDoc();
        docInfo.setTipodoc(claseDoc);
        if (claseDoc.equals(CEDULA_DE_CIUDADANIA) || claseDoc.equals(REGISTRO_CIVIL) || claseDoc.equals(TARJETA_DE_IDENTIDAD)) {
            numDoc = addZerosToLeft(numDoc, TAMANO_NUMERO_DOCUMENTO);
        }
        docInfo.setDoc(numDoc);
        return docInfo;
    }

    /**
     * Metodo de armado Nombres Morpho con datos de clase rcdDatos
     *
     * @param rcdDatos
     *
     * @return nombres
     */
    private static Nombres getNombres(RCDDatos rcdDatos) {

        Nombres nombres = new Nombres();

        if (rcdDatos != null) {
            nombres.setNombre1(rcdDatos.getNombre1());
            if(rcdDatos.getNombre2()!= null && !rcdDatos.getNombre2().isEmpty()){
                nombres.setNombre2(rcdDatos.getNombre2());
            }
        }

        return nombres;
    }

    /**
     * Metodo de armado Apellidos Morpho con datos de clase rcdDatos
     *
     * @param rcdDatos
     *
     * @return apellidos
     */
    private static Apellidos getApellidos(RCDDatos rcdDatos) {

        Apellidos apellidos = new Apellidos();

        if (rcdDatos != null) {
            apellidos.setApellido1(rcdDatos.getApellido1());
            if(rcdDatos.getApellido2()!= null && !rcdDatos.getApellido2().isEmpty()){
                apellidos.setApellido2(rcdDatos.getApellido2());
            }
        }

        return apellidos;
    }

    /**
     * Metodo de armado NAF Morpho
     *
     * @param rcdDatos
     *
     * @return apellidos
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    private static NAF getNAF(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Nombres nombres = getNombres(rcdDatos);
        Apellidos apellidos = getApellidos(rcdDatos);
        NAF naf = new NAF();
        naf.setNombres(nombres);
        naf.setApellidos(apellidos);
        naf.setFecha(rcdDatos.getFechaDefuncion().isEmpty() ? null : rcdDatos.getFechaDefuncion());
        return naf;
    }

    /**
     * Metodo de armado objeto Cliente que tiene los datos del cliente que envia
     * el request al web service.
     *
     * @return
     * @throws java.sql.SQLException
     * @throws java.lang.ClassNotFoundException
     */
    private static Cliente getClienteRCDInfo() throws WebServiceInvocationException {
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

    /**
     * Metodo de armado ConsultaVRCDRequest Morpho con datos de clases caso1,
     * caso2 y caso3, usado caso a caso.
     *
     *
     * @param caso1
     * @param caso2
     * @param caso3
     *
     * @return caso3
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static ConsultaVRCDRequest getInput(Caso1VRCD caso1, Caso2VRCD caso2, Caso3VRCD caso3) throws WebServiceInvocationException {
        ConsultaVRCDRequest request = new ConsultaVRCDRequest();
        if (caso1 != null) {
            request.setCaso1(caso1);
        }
        if (caso2 != null) {
            request.setCaso2(caso2);
        }
        if (caso3 != null) {
            request.setCaso3(caso3);
        }
        request.setCliente(getClienteRCDInfo());
        return request;
    }

    /**
     * Metodo de armado ConsultaVRCDRequest Morpho con datos de clase rcdDatos
     *
     * @param rcdDatos
     *
     *
     * @return ConsultaVRCDRequest
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static ConsultaVRCDRequest generalRequest(RCDDatos rcdDatos) throws WebServiceInvocationException {
        Caso1VRCD caso1 = createCaso1(rcdDatos);
        Caso2VRCD caso2 = createCaso2(rcdDatos);
        Caso3VRCD caso3 = createCaso3(rcdDatos);
        return getInput(caso1, caso2, caso3);
    }

}
