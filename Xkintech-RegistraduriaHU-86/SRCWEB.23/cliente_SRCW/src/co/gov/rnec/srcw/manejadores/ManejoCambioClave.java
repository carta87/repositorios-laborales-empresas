package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import static co.gov.rnec.srcw.consultasWS.ConsultaWSCambioClave.getRespuestaConsulta;
import static co.gov.rnec.srcw.util.Constantes.ERROR_ACTUALIZAR_CLAVE;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import static org.apache.commons.codec.binary.Base64.encodeBase64;
import ws.consultas.cambioClave.CambioClaveRequest;
import ws.consultas.cambioClave.Cliente;

/**
 * Clase encargada de crear los parametros necesarios para invocar el servicio
 * de cambio de clave.
 *
 * @author José Polo
 */
public class ManejoCambioClave {

    /**
     * Realiza el cambio de clave
     * @param clave en texto claro
     * @return 
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException 
     */
    public static boolean cambiarClave(String clave) throws WebServiceInvocationException{
        ConsultasBD consultaDB = ConsultasBD.getInstanceConsultaBD();
        String llave = consultaDB.getLlaveCifrado();
        clave = cifrarClave(llave, clave);
        getRespuestaConsulta(crearRequest(clave));
        consultaDB.actualizarContrasena(clave);
        return true;
    }
    
    /**
     * Crea el request con los datos para realizar el cambio de clave.
     *
     * @param clave cifrada
     * @return
     * @throws WebServiceInvocationException
     */
    private static CambioClaveRequest crearRequest(String clave) throws WebServiceInvocationException {
        CambioClaveRequest request = new CambioClaveRequest();
        request.setCliente(getClienteInfo());
        request.setNuevaClaveCliente(clave);
        return request;
    }

    /**
     * Cifra la clave enviada usando AES 128 con cifrado ECB y padding PKCS5.
     *
     * @param llave
     * @param clave
     * @return
     * @throws WebServiceInvocationException
     */
    private static String cifrarClave(String llave, String clave) throws WebServiceInvocationException {
        String alg = "AES";
        String cI = "AES/ECB/PKCS5Padding";
        try {
            Cipher cipher = Cipher.getInstance(cI);
            SecretKeySpec skeySpec = new SecretKeySpec(llave.getBytes(), alg);
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
            byte[] encrypted = cipher.doFinal(clave.getBytes());
            return new String(encodeBase64(encrypted));
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException
                | IllegalBlockSizeException | BadPaddingException ex) {
            Object[] messageArguments = {ex.toString()};
            throw new WebServiceInvocationException(messageBundle(ERROR_ACTUALIZAR_CLAVE, messageArguments));
        }
    }

    /**
     * Obtiene los datos del cliente desde la base de datos.
     *
     * @return
     * @throws WebServiceInvocationException
     */
    private static Cliente getClienteInfo() throws WebServiceInvocationException {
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
