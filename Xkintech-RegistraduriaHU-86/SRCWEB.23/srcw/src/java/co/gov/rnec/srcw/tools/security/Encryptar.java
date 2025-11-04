/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.tools.security;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.codec.binary.Base64;

/**
 * <p>
 * Clase encargada de encriptar información.
 * </p>
 *
 * <p>
 * Modificación:</p>
 * <p>
 * Se renombra el metodo {@code encriptarstr} a
 * {@link #encriptarSha1(java.lang.String) encriptarSha1}
 * </p>
 *
 * <p>
 * José Polo - 2018-09-28.</p>
 *
 * @author jmanotas@scsline.com
 */
public class Encryptar {

    /**
     * <p>
     * Método encargado de realizar el proceso de encriptación de cadenas. Para
     * este proceso se utiliza el algoritmo SHA1, este algoritmo lo que hace es
     * generar resúmenes de mensajes, lo primero que realiza el método es
     * guardar el código SHA1 para poder guardar la traducción de la contraseña
     * en hexadecimales, a continuación de esto se guarda este campo en Base64
     * con el fin de poder traducir los datos a código ASCII esto también se
     * utiliza para enviar datos adjuntos en un correo electrónico.
     * </p>
     *
     * <p>
     * Para comprobar que la contraseña digitada es la misma que la que se
     * encuentra en la base de datos, cuando esta es digitada se crea un hash,
     * este hash es el validado con la base de datos.
     * </p>
     *
     * <p>
     * Modificación:</p>
     * <p>
     * Se renombra el metodo de encriptarstr a encriptarSha1.
     * </p>
     *
     * <p>
     * José Polo - 2018-09-28.</p>
     *
     * @param textoPlano objeto que contiene el texto con los mensajes que se
     * van a encriptar.
     * @return <i>md</i> contiene el resumen del mensaje con la contraseña
     * encriptada.
     *
     * @throws java.lang.IllegalStateException
     */
    public static String encriptarSha1(String textoPlano) throws IllegalStateException {
        MessageDigest md = null;

        try {
            // Instancia de generador SHA-1
            md = MessageDigest.getInstance("SHA");

            // Generación de resumen de mensaje
            md.update(textoPlano.getBytes("UTF-8"));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e.getMessage());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e.getMessage());
        }

        // Obtención del resumen de mensaje
        byte raw[] = md.digest();

        // Traducción a BASE64
        String hash = new String(Base64.encodeBase64(raw));

        return hash;
    }
}
