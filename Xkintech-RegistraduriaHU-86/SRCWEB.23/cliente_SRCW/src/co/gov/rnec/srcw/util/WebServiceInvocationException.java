package co.gov.rnec.srcw.util;

/**
 * Clase encargada de lanzar excepciones especificas del cliente.
 * 11/09/2017
 *
 * @author Jose Polo
 */
public class WebServiceInvocationException extends Exception {

    /**
     * Crea la excepción con el mensaje enviado.
     * @param mensaje 
     */
    public WebServiceInvocationException(String mensaje) {
        super(mensaje);
    }

}
