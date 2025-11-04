/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.text.MessageFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

/**
 * Se usa para que los controladores de Faces tengan lógica no repetida, 
 * Acá se encontraran métodos comunes a lo largo de los diferentes controladores 
 * de faces
 *
 * <p>Modificacion</p>
 * 
 * <p>Se añade el metodo {@link #getPerfil(co.gov.rnec.srcw.model.sgr.SgrUsuario) getPerfil</p>
 * 
 * <p>Jose Polo 24/10/2018</p>
 * 
 * @author Angel Andres Rojas
 */
public abstract class AbstractCtrl {
    /**
     * Ruta de los mensajes globales
     */
    public static final String MENSAJES_GLOBALES = "co.gov.rnec.srcw.languages.Mensajes";
    
    /**
     * Ruta de los mensajes para matrimonio
     */
    public static final String MENSAJES_MATRIMONIO = "co.gov.rnec.srcw.languages.MensajesMatrimonio";
    
    /**
     * Ruta de los mensajes para nacimiento
     */
    public static final String MENSAJES_NACIMIENTO = "co.gov.rnec.srcw.languages.MensajesNacimiento";
    
    /**
     * Ruta de los mensajes para nacimiento
     */
    public static final String MENSAJES_DEFUNCION = "co.gov.rnec.srcw.languages.MensajesDefuncion";
    
    /**
     * Agrega un mensaje al contexto de faces
     *
     * @param clientId Si se desea que el mensaje sea para un campo en
     * especial acá debe ir el id del campo, si es mensaje global se deja nulo
     * @param bundle Ruta de donde se sacaran los mensajes
     * @param message Llave del mensaje a usar
     * @param severity Severidad Faces del mensaje
     * @param arguments Lista de argumentos del mensaje si los hubiera
     */
    protected void addMessage(String clientId, String bundle, String message, Severity severity, Object... arguments) {
        FacesMessage facesMessage = new FacesMessage(severity, this.getMessageFormat(bundle, message, arguments), null);
        FacesContext.getCurrentInstance().addMessage(clientId, facesMessage);
    }
    
        /**
     * Agrega un mensaje al contexto de faces incluyendo detalles 
     *
     * @param clientId Si se desea que el mensaje sea para un campo en
     * especial acá debe ir el id del campo, si es mensaje global se deja nulo
     * @param bundle Ruta de donde se sacaran los mensajes
     * @param message Llave del mensaje a usar
     * @param severity Severidad Faces del mensaje
     * @param details dato para incluir en los detalles del mensaje
     * @param arguments Lista de argumentos del mensaje si los hubiera
     */
    protected void addMessageDetails(String clientId, String bundle, String message, Severity severity, String details, Object... arguments) {
        FacesMessage facesMessage = new FacesMessage(severity, this.getMessageFormat(bundle, message, arguments),  this.getMessageFormat(bundle, details, arguments));
        FacesContext.getCurrentInstance().addMessage(clientId, facesMessage);
    }

    /**
     * En caso que se necesite traer un mensaje desde el controlador, con este 
     * método se traerá el mensaje
     *
     * @param bundle Ruta de donde se sacaran los mensajes
     * @param message Llave del mensaje a usar
     * @param arguments Severidad Faces del mensaje
     * @return El mensaje encontrado
     */
    protected String getMessageFormat(String bundle, String message, Object... arguments) {
        ResourceBundle properties = ResourceBundle.getBundle(bundle);
        return MessageFormat.format(properties.getString(message), arguments);
    }

    /**
     * En caso que se necesite traer un mensaje desde el controlador, con este 
     * método se traerá el mensaje
     * 
     * @param locale
     *        Objeto de representación geográfica.
     * 
     * @param bundle
     *        Ruta de donde se sacaran los mensajes.
     * 
     * @param message
     *        Llave del mensaje a usar.
     * 
     * @param arguments
     *        Severidad Faces del mensaje.
     * 
     * @return El mensaje encontrado.
     */
    protected String getMessageFormat(Locale locale, String bundle, String message, Object... arguments) {
        ResourceBundle properties = ResourceBundle.getBundle(bundle, locale);
        return MessageFormat.format(properties.getString(message), arguments);
    }

    /**
     * Obtiene el userLogin en sesión
     *
     * @return El usuario
     */
    protected String getUserLogin() {
        String ret;
        ret = (String) this.getFromSession("login");
        return ret;
    }

    /**
     * Obtiene un objeto en sesión
     *
     * @param nameOnSession Objeto en sesión a retornar
     * @return Objeto de sesión
     */
    protected Object getFromSession(String nameOnSession) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        return sessionMap.get(nameOnSession);
    }
    
    /**
     * Almacena un objeto en sesión.
     * 
     * @param key 
     *        llave del objeto en sesión.
     * 
     * @param value 
     *        objeto a almacenar en sesión.
     */
    protected void setObjectInSession(String key, Object value) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        externalContext.getSessionMap().put(key, value);
    }

    /**
     * Obtiene la ip del cliente
     *
     * @return La ip del cliente
     */
    protected String getIpClient() {
        return ((HttpServletRequest) FacesContext.getCurrentInstance().
                getExternalContext().getRequest()).getRemoteAddr();
    }

    /**
     * Retorna la fecha actual
     *
     * @return La fecha de hoy
     */
    public Date getToday() {
        return new Date();
    }
    
    /**
     * Obtiene los parámetros de la petición
     * @return Mapa de parámetros de la petición
     */
    public Map getRequestParameterMap(){
        return FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
    }
    
    /**
     * Retorna el perfil del usuario asociado a la opcion de menu en la que se encuentra.
     * 
     * @param usuario
     * @return 
     */
    public String getPerfil(SgrUsuario usuario){
        return Utilidades.getPerfil(usuario, (String) getRequestParameterMap().get("item"));
    }
}
