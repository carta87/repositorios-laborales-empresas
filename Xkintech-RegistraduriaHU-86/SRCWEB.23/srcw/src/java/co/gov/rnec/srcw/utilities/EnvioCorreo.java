/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.util.List;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.NoSuchProviderException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;

/**
 * <p>Clase encargada del envío de correos electrónicos a uno o más correos.</p>
 * 
 * <p>Fecha de Creación: 26/07/2012</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class EnvioCorreo {
    /** Archivo de configuración del correo usado para enviar mensajes. */
    private Properties conexionCorreo;
    
    /** Objeto usado para el envío del correo electrónico. */
    private Session sesion;
    
    /** Objeto usado para el envío del correo electrónico. Contiene el mensaje y los datos adjuntos del correo. */
    private MimeMultipart multiPart;
    
    /** Mensaje a enviar. */
    private MimeMessage mensaje;
    
    /**
     * <p>Inicializa un objeto {@code EnvioCorreo}.</p>
     * 
     * <p>Carga la configuración del correo electrónico desde el cual se envían los mensajes.</p>
     */
    public EnvioCorreo () {
        conexionCorreo = new Properties();
        multiPart = new MimeMultipart();
        
        // Nombre del host de correo, es smtp.gmail.com
        conexionCorreo.setProperty("mail.smtp.host", PropertyGetter.getConfigProperty("email.servidor"));
        
        // Puerto de gmail para envio de correos
        conexionCorreo.setProperty("mail.smtp.port", PropertyGetter.getConfigProperty("email.puerto"));
        
        // Nombre del usuario
        conexionCorreo.setProperty("mail.smtp.user", PropertyGetter.getConfigProperty("email.correo"));
        
        // Si requiere o no usuario y password para conectarse.
        conexionCorreo.setProperty("mail.smtp.auth", "true");
        
        sesion = Session.getDefaultInstance(conexionCorreo);
        sesion.setDebug(false);
    }
    
    /**
     * <p>Método encargado de agregar archivos adjuntos al correo a enviar.</p>
     * 
     * @param ruta 
     *        ruta del sistema donde se encuentra el archivo a adjuntar.
     * 
     * @param nombreArchivo 
     *        nombre del archivo a adjuntar.
     * 
     * @throws MessagingException
     */
    public void addAjunto(String ruta, String nombreArchivo) throws MessagingException {
        BodyPart adjunto = new MimeBodyPart();
        adjunto.setDataHandler(new DataHandler(new FileDataSource(ruta + nombreArchivo)));
        adjunto.setFileName(nombreArchivo);
        multiPart.addBodyPart(adjunto);
    }
    
    /**
     * <p>Método encargado de agregar archivos adjuntos al correo a enviar.</p>
     * 
     * @param ruta 
     *        ruta del sistema donde se encuentra el archivo a adjuntar.
     * 
     * @param nombreArchivos 
     *        nombre del archivo a adjuntar.
     * 
     * @throws MessagingException
     */
    public void addAjuntos(String ruta, List<String> nombreArchivos) throws MessagingException {
        if (nombreArchivos != null && !nombreArchivos.isEmpty()) {
            BodyPart adjunto;
            
            for (String archivo: nombreArchivos) {
                adjunto = new MimeBodyPart();
                
                adjunto.setDataHandler(new DataHandler(new FileDataSource(ruta + archivo)));
                adjunto.setFileName(archivo);
                
                multiPart.addBodyPart(adjunto);
            }
        }
    }
    
    /**
     * <p>Establece en el correo el texto a enviar.</p>
     * 
     * @param texto 
     *        contiene el texto a enviar en el correo.
     * 
     * @throws Exception 
     */
    public void setText(String texto) throws Exception {
        BodyPart txtBodyPart = new MimeBodyPart();
        txtBodyPart.setContent(texto, PropertyGetter.getConfigProperty("CONTENT"));
        multiPart.addBodyPart(txtBodyPart);
    }
    
    /**
     * <p>Método que establece a quien es dirigido el correo y agrega el texto y los archivos adjuntados a este.</p>
     * 
     * @param correoPrincipal 
     *        correo principal al cual se envía el correo electrónico.
     * 
     * @param correosCopia 
     *        listado de correos a los que se les envía una copia del correo.
     * 
     * @param asunto 
     *        asunto del correo.
     * 
     * @throws Exception 
     */
    public void prepararCorreo(String correoPrincipal, List<String> correosCopia, String asunto) throws Exception {
        mensaje = new MimeMessage(sesion);
        
        mensaje.setFrom(new InternetAddress(PropertyGetter.getConfigProperty("email.correo"))); // Quien envia el correo
        
        if (correoPrincipal != null && !correoPrincipal.equals("")) {
            mensaje.addRecipient(Message.RecipientType.TO, new InternetAddress(correoPrincipal)); //A quien
        }
        
        if (correosCopia != null && !correosCopia.isEmpty()) {
            for (String correo: correosCopia) {
                if (correo != null && !correo.isEmpty()) {
                    mensaje.addRecipient(Message.RecipientType.CC, new InternetAddress(correo)); //Copia a
                }
            }
        }
        
        //Se establece el asunto.
        mensaje.setSubject(MimeUtility.encodeText(asunto, PropertyGetter.getConfigProperty("CHARSET"), "Q"));
        
        //Se establece el contenido del correo.
        if (multiPart != null) {
            mensaje.setContent(multiPart);
        }
    }
    
    /**
     * <p>Método encargado de realizar el envío del correo electrónico.</p>
     * 
     * @throws NoSuchProviderException
     * @throws MessagingException
     */
    public void enviarCorreo () throws NoSuchProviderException, MessagingException {
        Transport t = sesion.getTransport("smtp");
        t.connect(PropertyGetter.getConfigProperty("email.correo"), PropertyGetter.getConfigProperty("email.contrasena"));
        t.sendMessage(mensaje, mensaje.getAllRecipients());
        t.close();
    }
}
