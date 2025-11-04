/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Clase encargada de realizar validaciones sobre la tupla Clase Document y
 * Número de Documento, de identificación de los implicados.
 *
 * @author Leonardo Reyes
 */
public class NumDocValidations {

    /**
     * Se implementan consultas genéricas para ser empleadas en todos los casos
     * de uso
     */

    public NumDocValidations() {
        
    }

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Archivo de idioma.
     */
    private Locale locale;
    
     /**
     * Identifica cuando el registro es válido.
     * Creado para la HU-85
     */
    public boolean valido;

    /**
     * <p>
     * Inicializa un objeto con un archivo de idioma.</p>
     *
     * @param locale indica el idioma a usar en los mensajes.
     */
    public NumDocValidations(Locale locale) {
        this.locale = locale;
    }

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación.</p>
     *
     * @return {@link #msgResultado}.
     */
    public String getMsgResultado() {
        return msgResultado;
    }

    /**
     * <p>
     * Validar que el tipo de dato documento ingresado si corresponda a un tipo
     * de documento.</p>
     *
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return {@code true} si la longitud del documento es valido,
     * {@code false} en caso contrario.
     */
    public boolean validarNumDocClaseTipoDato(String claseDoc, String numDoc) {
    	//HU-85 Comienzo
        valido = true;
        //HU-85 Fin
        if (this.locale == null) {
            this.locale = new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE"));
        }
        if (claseDoc != null && !claseDoc.isEmpty() && numDoc != null && !numDoc.isEmpty()) {
            if (claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                    || claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                if (!numDoc.matches("\\d+")) {
                    ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", this.locale);
                    MessageFormat formatter = new MessageFormat("", this.locale);

                    formatter.applyPattern(mensajesError.getString("error.validar.numdoc.numerico.valor"));

                    Object[] argumentosMensaje = {
                        numDoc.trim()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                    valido = false;
                }
            }
        }

        return valido;
    }

    /**
     * Validar que el documento ingresado no exceda la longitud máxima del tipo
     * de documento.
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return {@code true} si la longitud del documento es valido,
     * {@code false} en caso contrario.
     */
    public boolean validarNumDocClase(String claseDoc, String numDoc) {
        boolean valido = true;

        int numMax = 0;
        boolean error = false;

        if (claseDoc != null && !claseDoc.isEmpty() && numDoc != null && !numDoc.isEmpty()) {
            if (claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                numMax = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_CC"));

                if (numDoc.length() > numMax) {
                    error = true;
                }
            } else if (claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                numMax = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_TI"));
                int numMin = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_MIN_TI"));

                if ((numDoc.length() > numMax) || (numDoc.length() < numMin)) {
                    error = true;
                } else if (numDoc.length() == numMax) {
                    String fecha = numDoc.substring(0, 6);
                    String anio = numDoc.substring(0, 2);
                    String mes = numDoc.substring(2, 4);
                    String dia = numDoc.substring(4, 6);

                    Calendar calendar = Calendar.getInstance();
                    calendar.set(Integer.parseInt(anio), Integer.parseInt(mes) - 1, Integer.parseInt(dia));

                    String fechaStr = DateOperations.getFechaFormateada(calendar.getTime(), DateOperations.DATE_FORMAT_AAMMDD);
                    if (anio.equals("00")) {
                        fecha = "01" + fecha.substring(2, 6);
                    }
                    if (!fecha.equals(fechaStr)) {
                        error = true;
                    }
                }
            }

            if (error) {
                if (this.locale == null) {
                    this.locale = new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE"));
                }
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", this.locale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(this.locale);

                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = daoClase.find(claseDoc);

                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.digitos"));

                Object[] argumentosMensaje = {
                    numDoc.trim(),
                    c.getDescripcion().trim()
                };

                msgResultado = formatter.format(argumentosMensaje);
                valido = false;
            }
        }

        return valido;
    }

    /**
     * Validar que el documento ingresado tenga el tamaño máximo de un documento
     * de identidad.
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return {@code true} si la longitud del documento es valido,
     * {@code false} en caso contrario.
     */
    public boolean validarNumDocClaseMax(String claseDoc, String numDoc) {
        boolean valido = true;

        int numMax = 0;
        boolean error = false;

        if (claseDoc != null && !claseDoc.isEmpty() && numDoc != null && !numDoc.isEmpty()) {
            if (claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                numMax = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_CC"));

                if (numDoc.length() > numMax || numDoc.length() < 1) {
                    error = true;
                }
            } else if (claseDoc.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
                numMax = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_TI"));
                int numMin = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_MIN_TI"));

                if (!this.validarNumDocClaseTipoDato(claseDoc, numDoc)) {
                    error = true;
                } else if (numDoc.length() == numMin) {
                    Long n = Long.parseLong(numDoc);

                    if ((n.toString().length() > numMax) || (n.toString().length() < numMin)) {
                        error = true;
                    }
                }
            }

            if (error) {
                if (this.locale == null) {
                    this.locale = new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE"));
                }
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", this.locale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(this.locale);

                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                ClaseDoc c = daoClase.find(claseDoc);

                formatter.applyPattern(mensajesError.getString("error.validar.numdoc.digitos"));

                Object[] argumentosMensaje = {
                    numDoc.trim(),
                    c.getDescripcion().trim()
                };

                msgResultado = formatter.format(argumentosMensaje);
                valido = false;
            }
        }

        return valido;
    }

    /**
     * Asigna ceros a la izquierda al númerdo de documento ingresado.
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return el número de documento procesado.
     */
    public String completarNumDoc(String claseDoc, String numDoc) {
        int numMax;
        String numDocIdentidad = numDoc;

        if (claseDoc != null && !claseDoc.isEmpty() && numDoc != null && !numDoc.isEmpty()) {
            if (claseDoc.trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                numMax = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_CC"));

                if (numDoc.length() < numMax) {
                    numDocIdentidad = "";

                    for (int i = 1; i <= (numMax - numDoc.length()); i++) {
                        numDocIdentidad += "0";
                    }

                    numDocIdentidad += numDoc;
                }
            }
        }

        return numDocIdentidad;
    }

    /**
     * Quita ceros a la izquierda al númerdo de documento ingresado.
     *
     * @param claseDoc Clase de documento evaluado.
     *
     * @param numDoc Número del documento a evaluar.
     *
     * @return el número de documento procesado.
     */
    public String restaurarNumDoc(String claseDoc, String numDoc) {
        int numMax;
        String numDocIdentidad = numDoc;

        if (claseDoc != null && !claseDoc.isEmpty() && numDoc != null && !numDoc.isEmpty()) {
            if (claseDoc.trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                try {
                    numDocIdentidad = new BigInteger(numDocIdentidad).toString();
                } catch (NumberFormatException nfe) {
                    return numDoc;
                }
            }
        }

        return numDocIdentidad;
    }
}
