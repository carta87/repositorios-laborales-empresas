package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.modelos.RCMDatos;
import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.util.Constantes.CEDULA_DE_CIUDADANIA;
import static co.gov.rnec.srcw.util.Constantes.REGISTRO_CIVIL;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_NUMERO_DOCUMENTO;
import static co.gov.rnec.srcw.util.Constantes.TAMANO_SERIAL;
import static co.gov.rnec.srcw.util.Constantes.TARJETA_DE_IDENTIDAD;
import static co.gov.rnec.srcw.util.Utilidades.addZerosToLeft;
import java.util.ArrayList;
import ws.consultas.vrcm.Apellidos;
import ws.consultas.vrcm.Caso1VRCM;
import ws.consultas.vrcm.Caso2VRCM;
import ws.consultas.vrcm.Caso3VRCM;
import ws.consultas.vrcm.Cliente;
import ws.consultas.vrcm.NAF;
import ws.consultas.vrcm.Nombres;
import ws.consultas.vrcm.TipodocDoc;

/**
 * Clase encargada de manejar las consultas de la fachada RCM, en esta clase se
 * crean los parametros (objetos) enviados al web service
 *
 * @author Jose Polo
 */
public class ManejoRCM {

    /**
     * Crea un objeto Caso1VRCM con los datos enviados a través de rcmDatos
     *
     * @param rcmDatos
     * @return
     * @throws WebServiceInvocationException
     */
    public static Caso1VRCM createCaso1(RCMDatos rcmDatos) throws WebServiceInvocationException {
        Caso1VRCM caso1 = new Caso1VRCM();
        caso1.setSerial(addZerosToLeft(rcmDatos.getSerial(), TAMANO_SERIAL));
        if(rcmDatos.getFechaInscrip() != null){
            caso1.setFechaInscripcion(rcmDatos.getFechaInscrip().isEmpty() ? null : rcmDatos.getFechaInscrip());
        }
        caso1.setEstado(rcmDatos.getEstado());
        caso1.setCodOficina(rcmDatos.getCodOficina());
        return caso1;
    }

    /**
     * Crea un objeto Caso2VRCM con los datos enviados a través de rcmDatos
     *
     * @param rcmDatos
     * @return objeto tipo Caso2VRCM
     */
    public static Caso2VRCM createCaso2(RCMDatos rcmDatos) {
        Caso2VRCM caso2 = new Caso2VRCM();
        if (rcmDatos.getClaseDocContrayente() != null && rcmDatos.getNumDocContrayente() != null) {
            caso2.setTipodocDoc(createTipodocDoc(rcmDatos.getClaseDocContrayente(), rcmDatos.getNumDocContrayente()));
        } else if (rcmDatos.getClaseDocDeLaContrayente() != null && rcmDatos.getNumDocDeLaContrayente() != null) {
            caso2.setTipodocDoc(createTipodocDoc(rcmDatos.getClaseDocDeLaContrayente(), rcmDatos.getNumDocDeLaContrayente()));
        }
        return caso2;
    }

    /**
     * Crea un objeto Caso3VRCM con los datos enviados a través de rcmDatos
     *
     * @param rcmDatos
     * @return objeto Caso3VRCM
     * @throws WebServiceInvocationException
     */
    public static Caso3VRCM createCaso3(RCMDatos rcmDatos) throws WebServiceInvocationException {
        NombresApellidos nombresApellidosContrayente = null;
        String fechaNacimiento = null;
        if (rcmDatos.getPrimerApellidoContrayente() != null && rcmDatos.getPrimerNombreContrayente() != null) {

            nombresApellidosContrayente = new NombresApellidos(rcmDatos.getPrimerNombreContrayente(), rcmDatos.getSegundoNombreContrayente(),
                    rcmDatos.getPrimerApellidoContrayente(), rcmDatos.getSegundoApellidoContrayente());
            fechaNacimiento = rcmDatos.getFechaNacimientoElContrayente();

        } else if (rcmDatos.getPrimerApellidoDeLaContrayente() != null && rcmDatos.getPrimerNombreDeLaContrayente() != null) {

            nombresApellidosContrayente = new NombresApellidos(rcmDatos.getPrimerNombreDeLaContrayente(), rcmDatos.getSegundoNombreDeLaContrayente(),
                    rcmDatos.getPrimerApellidoDeLaContrayente(), rcmDatos.getSegundoApellidoDeLaContrayente());
            fechaNacimiento = rcmDatos.getFechaNacimientoLaContrayente();
        }
        NAF naf = createNaf(nombresApellidosContrayente, rcmDatos.getFechaCelebracionMatrimonio());
        Caso3VRCM caso3 = new Caso3VRCM();

        caso3.setNAF(naf);
        caso3.setFechaNacimiento(fechaNacimiento);

        return caso3;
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
     * @param fechaCelebracion
     * @return objeto NAF
     * @throws WebServiceInvocationException
     */
    private static NAF createNaf(NombresApellidos nombresApellidos, String fechaCelebracion) throws WebServiceInvocationException {
        NAF naf = new NAF();

        naf.setNombres(nombresApellidos.getNombres());
        naf.setApellidos(nombresApellidos.getApellidos());
        if (fechaCelebracion != null) {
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
     * @return objeto tipo ws.consultas.vrcm.Cliente
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getClienteRCMInfo() throws WebServiceInvocationException {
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
