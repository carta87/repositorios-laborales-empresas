/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import java.util.Arrays;
import java.util.List;
import static co.gov.rnec.srcw.config.PropertyGetter.getClienteWSproperty;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * Contiene utilidades usadas al momento de invocar el servicio web para
 * consultas sirc
 *
 * @author José Polo
 */
public class ClienteWSUtilities {

    /**
     * Variablde control para el estado del web service
     * si esta apagado devuelve WS_OFF si esta activado WS_ON
     */
    public static final String IS_WEB_SERVICE_ON_OFF = getClienteWSproperty("IS_WEB_SERVICE_ON_OFF");
    /**
     * Valor de apagado del web service
     */
    public static final String WS_OFF = getClienteWSproperty("WS_OFF");
    /**
     * Valor de encendido del web service
     */
    public static final String WS_ON = getClienteWSproperty("WS_ON");
    public static final String WARNING_MULTIPLE_RESULTADOS = getClienteWSproperty("WARNING_MULTIPLE_RESULTADOS");
    public static final String WS_LISTA_NULA = getClienteWSproperty("LISTA_NULA");
    /**
     * Se usa para enviar mensajes de información
     */
    public static final String WS_INFO = getClienteWSproperty("INFO");
    /**
     * Código de estado valido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_VALIDO");
    /**
     * Código de estado reemplazado valido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_REEMPLAZADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    /**
     * Código de estado anomalo valido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_VALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_VALIDO");
    /**
     * Código de estado anomalo reemplazado valido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    /**
     * Código de estado anomalo reemplazado invalido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO");
    /**
     * Código de estado anomalo invalido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_ANOMALO_INVALIDO = getClienteWSproperty("SIRC_ESTADO_ANOMALO_INVALIDO");
    /**
     * Código de estado invalido usado por el web service
     */
    public static final String WS_SIRC_ESTADO_INVALIDO = getClienteWSproperty("SIRC_ESTADO_INVALIDO");
    /**
     * Código de estado invalido con tilde usado por el web service
     */
    public static final String WS_SIRC_ESTADO_INVALIDO_TILDE = getClienteWSproperty("SIRC_ESTADO_INVALIDO_TILDE");
    
    public static final String FORMATO_FECHA_WEB_SERVICE = getClienteWSproperty("FORMATO_FECHA_WEB_SERVICE");
    
    public static final String FORMATOS_HORA_WEB_SERVICE = getClienteWSproperty("FORMATOS_HORA_WEB_SERVICE");
    
    public static final Logger LOG = Logger.getLogger(ClienteWSUtilities.class.getName());

    /**
     * Devuelve el listado de estados validos usados en el web service para usarse en consultas del tipo
     * WHERE estado LIKE '%VALIDO%' AND estado NO LIKE '%VALIDO%' WHERE estado IN (estados...)
     *
     * @return Lista con los estados validos
     */
    public static List<String> getListaEstadosValidosWS() {
        return Arrays.asList(WS_SIRC_ESTADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_VALIDO,
                WS_SIRC_ESTADO_REEMPLAZADO_VALIDO, WS_SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);

    }

    /**
     * Devuelve el listado de estados invalidos en el web service para usarse en consultas del tipo
     * WHERE (estado = '%INVALIDO%' AND estado NO LIKE '%VALIDO%') OR estado =
     * 'INVÁLIDO' WHERE estado IN (estados...)
     *
     * @return Lista con los estados invalidos
     */
    public static List<String> getListaEstadosInvalidosWS() {
        return Arrays.asList(WS_SIRC_ESTADO_ANOMALO_REEMPLAZO_INVALIDO, WS_SIRC_ESTADO_INVALIDO, 
                WS_SIRC_ESTADO_ANOMALO_INVALIDO, WS_SIRC_ESTADO_INVALIDO_TILDE);
    }
        
    /**
     * Convierte un String que contiene una fecha en el formato usado por el web
     * service y lo convierte en un obejto tipo Date
     *
     * @param fecha
     * @return
     * @throws ParseException
     * @author José Polo
     */
    public static Date stringToDate(String fecha) throws ParseException {
        DateFormat format = new SimpleDateFormat(FORMATO_FECHA_WEB_SERVICE);
        return format.parse(fecha);
    }
    
    /**
     * Convierte un string a formato hora HH:mm:ss usado para almacenar la hora
     * de nacimiento
     *
     * @param hora
     * @return
     * @author José Polo
     */
    public static Date stringToHour(String hora) {
        Date horaDate = null;
        List<String> formatosFecha = Arrays.asList(FORMATOS_HORA_WEB_SERVICE.split(","));
        for (String formatoFecha : formatosFecha) {
            try {
                horaDate = new SimpleDateFormat(formatoFecha).parse(hora);
            } catch (ParseException e) {}
        }
        if (horaDate == null) {
            LOG.log(Level.WARNING, "{0} No corresponde a ningún formato aceptado: {1}", new Object[]{hora,formatosFecha});
        }
        return horaDate;
    }
}
