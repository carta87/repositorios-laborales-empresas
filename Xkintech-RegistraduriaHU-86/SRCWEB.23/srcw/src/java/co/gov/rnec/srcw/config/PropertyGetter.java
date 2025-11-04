/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config;

import co.gov.rnec.srcw.utilities.SRCWConstants;
import java.text.MessageFormat;
import java.util.ResourceBundle;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se agregan los metodos {@link #getClienteWSproperty(java.lang.String)}
 * {@link #getMensajeConParametros(java.lang.String, java.lang.Object[]) }
 * </li>
 * </ul>
 * <p>José Polo - 2017-09-21.</p>
 * 
 * @author IDSYSTEM
 */
public class PropertyGetter {

    public static String getConfigProperty(String property) {
        ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_PROPERTIES);
        return properties.getString(property);
    }

    //Metodo que devuelve un entero
    public static Integer getIntegerProperty(String property) {
        ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_PROPERTIES);
        return new Integer(properties.getString(property));
    }

    /**
     * Busca el mensaje asociado a una llave en el archivo de propiedades
     *
     * @param property
     * @return Mensaje asociado a la llave
     */
    public static String getLanguegeProperty(String property) {
        ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_LANGUAGES);
        return properties.getString(property);
    }

    /**
     * Busca el mensaje asociado a una llave en el archivo de propiedades
     * clientews
     *
     * @param property la llave asociada a la propiedad
     * @return Mensaje asociado a la llave
     */
    public static String getClienteWSproperty(String property) {
        ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_CLIENTEWS);
        return properties.getString(property);
    }

     /**
     * 
     * Recibe una propiedad y le añade los parametros enviados
     * 
     * @param property la llave asociada a la propiedad
     * @param messageArguments lista de objetos que se usaran como argumento.
     * @return Mensaje asociado a la llave juntos con los argumentos enviados
     */
    public static String getMensajeConParametros(String property, Object[] messageArguments) {
        MessageFormat messageForm = new MessageFormat("");
        String pattern = property;
        messageForm.applyPattern(pattern);
        return messageForm.format(messageArguments);
    }
}