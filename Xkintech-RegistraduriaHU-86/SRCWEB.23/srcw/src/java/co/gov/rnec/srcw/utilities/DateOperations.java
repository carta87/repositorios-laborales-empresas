/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.DiasFestivoDao;
import co.gov.rnec.srcw.dataaccess.dao.IDiasFestivo;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.time.Period;
import java.time.ZoneId;
import java.util.TimeZone;
/**
 * <p>
 * Clase encargada de realizar operación con fechas.
 * <br>
 * Fecha de Creación: 15/12/2012
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class DateOperations {

    /**
     * <p>
     * Formato de fecha y hora: yyyy-MM-dd HH:mm:ss.</p>
     * <p>
     * Ejemplo: 2012-01-01 15:00:35.</p>
     */
    public static final String DATE_FORMAT_YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    /**
     * <p>
     * Formato de fecha y hora: yyyyMMddHHmmss.</p>
     * <p>
     * Ejemplo: 20120101150035.</p>
     */
    public static final String DATE_FORMAT_YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    /**
     * <p>
     * Formato de solo fecha: yyyy-MM-dd.</p>
     */
    public static final String DATE_FORMAT_YYYY_MM_DD = "yyyy-MM-dd";
    /**
     * <p>
     * Formato de solo fecha: yyyyMMdd.</p>
     */
    public static final String DATE_FORMAT_YYYYMMDD = "yyyyMMdd";
    /**
     * <p>
     * Formato de solo fecha: dd/MM/yyyy.</p>
     */
    public static final String DATE_FORMAT_DD_MM_YYYY = "dd/MM/yyyy";
    /**
     * <p>
     * Formato de solo fecha: ddMMyyyy.</p>
     */
    public static final String DATE_FORMAT_DDMMYYYY = "ddMMyyyy";
    /**
     * <p>
     * Formato de fecha: AAMMDD.</p>
     */
    public static final String DATE_FORMAT_AAMMDD = "yyMMdd";
    /**
     * <p>
     * Formato de solo horas y minutos es formato de horas 0-23: HH:mm.</p>
     */
    public static final String TIME_FORMAT_HH_MM = "HH:mm";

    /**
     * <p>
     * Formato de fecha: MM/yyyy.</p>
     */
    public static final String DATE_FORMAT_MMYYYY = "MM/yyyy";
    /**
     * <p>
     * Formato de Hora: hh:mm a (Hora:minutos am/pm).</p>
     * <p>
     * Ejemplo: 15:00 am.</p>
     */
    public static final String DATE_FORMAT_HHMMAA = "hh:mm a";
    
    /**
     * <p>Formato de fecha y hora con "zero hour offset": yyyy-MM-dd'T'HH:mm:ss'Z'.</p>
     * <p>Ejemplo: 2023-04-01T14:38:42Z</p>
     */
    public static final String DATE_FORMAT_ZULU_TIME = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    /**
     * <p>
     * Procesa la fecha actual y la retorna en el formato indicado por el
     * parametro <code>formato</code>.
     * </p>
     * <p>
     * Si ocurre un error al convertir la fecha, se retorna nulo.</p>
     *
     * @param fecha fecha a convertir.
     * @param formato formato en el que se va a retornar la fecha. Ejemplo:
     * dd/MM/yyyy.
     * @return objeto de la clase <code>Date</code> con la fecha ingresada.
     */
    public static Date getFecha(String fecha, String formato) {
        SimpleDateFormat formatoDelTexto = new SimpleDateFormat(formato);
        Date date;

        try {
            date = formatoDelTexto.parse(fecha);
        } catch (ParseException ex) {
            date = null;
        }

        return date;
    }
    
    /**
     * <p>
     * Procesa la fecha actual y la retorna en el formato indicado por el
     * parametro <code>formato</code>.
     * </p>
     * <p>
     * Si ocurre un error al convertir la fecha, se retorna nulo.</p>
     *
     * @param fecha fecha a convertir.
     * @param formato formato en el que se va a retornar la fecha. Ejemplo:
     * dd/MM/yyyy.
     * @param timeZone time zone a usar en el formateo de fecha.
     * @return objeto de la clase <code>Date</code> con la fecha ingresada.
     */
    public static Date getFecha(String fecha, String formato, TimeZone timeZone) {
        SimpleDateFormat formatoDelTexto = new SimpleDateFormat(formato);
        formatoDelTexto.setTimeZone(timeZone);
        Date date;
        
        try {
            date = formatoDelTexto.parse(fecha);
        } catch (ParseException ex) {
            date = null;
        }
        
        return date;
    }

    /**
     * Interpreta la fecha dado un texto y un formato.
     *
     * @param text Texto que define una fecha.
     * @param regex Formato en el que se debe leer el texto.
     * @return La fecha en {@link GregorianCalendar}.
     * @throws ParseException Cuando el texto de la fecha no cumple el formato
     */
    public static GregorianCalendar parseDate(String text, String regex) throws ParseException {
        if (text == null) {
            return null;
        }
        DateFormat df = new SimpleDateFormat(regex);
        Date date = df.parse(text);
        GregorianCalendar cal = new GregorianCalendar();//Calendar.getInstance();
        cal.setTime(date);
        return cal;
    }

    /**
     * <p>
     * Procesa la fecha actual y la retorna en el formato indicado por el
     * parametro <code>formato</code>.
     * </p>
     *
     * @param formato formato en el que se va a retornar la fecha. Ejemplo:
     * dd/MM/yyyy.
     * @return objeto de la clase <code>String</code> con la fecha actual
     * formateda.
     */
    public static String getFechaActual(String formato) {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat(formato);
        String fecha = dateFormat.format(date);

        return fecha;
    }

    /**
     * <p>
     * Transforma una fecha recibida al formato solicitado.</p>
     *
     * @param fecha objeto de la clase <code>java.util.Fecha</code> con el fecha
     * a formatear.
     * @param formato formato en el que se va a retornar la fecha. Ejemplo:
     * dd/MM/yyyy.
     * @return objeto de la clase <code>String</code> con la fecha actual
     * formateda.
     */
    public static String getFechaFormateada(Date fecha, String formato) {
        if (fecha != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat(formato, new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE").toLowerCase(), PropertyGetter.getConfigProperty("IDIOMA_BASE")));
            String fechaStr = dateFormat.format(fecha);

            return fechaStr;
        } else {
            return "";
        }
    }

    /**
     * <p>
     * Transforma una fecha recibida al formato solicitado.</p>
     *
     * @param fecha objeto de la clase <code>java.util.Fecha</code> con el fecha
     * a formatear.
     * @param formato formato en el que se va a retornar la fecha. Ejemplo:
     * dd/MM/yyyy.
     * @return objeto de la clase <code>String</code> con la fecha actual
     * formateda.
     */
    public static Date getFechaFormateada(String formato, Date fecha) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(formato);
        String fechaStr = dateFormat.format(fecha);

        return getFecha(fechaStr, formato);
    }

    /**
     * <p>
     * Cambia de formato una fecha indicada.</p>
     * <p>
     * Si se presenta un error en el cambio de formato se retorna la fecha con
     * el formato original.
     * </p>
     *
     * @param fecha fecha a reformatear.
     * @param formatoActual formato de la fecha a cambiar.
     * @param nuevoFormato nuevo formato de fecha a usar.
     * @return objeto de la clase <code>String</code> con la fecha reformateda.
     */
    public static String getConvertFechaYYYYMMDD(String fecha, String formatoActual,
            String nuevoFormato) {
        String nuevaFecha;

        try {
            nuevaFecha = new SimpleDateFormat(nuevoFormato).format((new SimpleDateFormat(formatoActual)).parse(fecha));
        } catch (ParseException ex) {
            nuevaFecha = fecha;
        }

        return nuevaFecha;
    }

    /**
     * Calcula la edad de una persona en años
     *
     * @param fecha La fecha que se va a calcular
     * @return La edad en años, -1 si no ha cumplido años
     * Luis Murcia: se actualiza el algotirmo para calcular la edad 2020-05-27
     */
    public static int calcularEdad(Date fecha) {
       int age;
    
        Date birthDate = fecha;
        Date currentDate = new Date(); //current date
       
          Period periodo = Period.between(birthDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                                          currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
          age=periodo.getYears();
        return age;
    }

    /**
     * Valida que la fecha de inscripción esté dentro de los dos días hábiles
     * después de la fecha de defunción.
     *
     * @param fInscripcion
     * @param fDefuncion
     * @return true si la diferencia de días entre (la fecha de inscripción a la
     * fecha de fefunción) y el número de días no hábiles es mayor a 2, False si
     * esta diferencia es menor.
     * @author Lorena Bohórquez
     */
    public boolean validarRangoDiasHabiles(String fInscripcion, String fDefuncion) {
        try {
            IDiasFestivo diasNoHabiles = new DiasFestivoDao();
            DateFormat format = new SimpleDateFormat(DATE_FORMAT_DD_MM_YYYY);
            Date dateInscripcion = format.parse(fInscripcion);
            Date dateDefuncion = format.parse(fDefuncion);
            long diferenciaDias = (dateInscripcion.getTime() - dateDefuncion.getTime()) / (24 * 60 * 60 * 1000);
            Integer diasNoHabilesI = diasNoHabiles.buscarNumDiasNoHabiles(sumarDia(dateDefuncion, 1), dateInscripcion);;
            Integer diasFinal = (int) diferenciaDias - diasNoHabilesI;
            return (diasFinal > 2);
        } catch (ParseException ex) {
            Logger.getLogger(DateOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    /**
     * Suma la cantidad de días recibido como parámetro a la fecha recibida y
     * retorna la nueva fecha.
     *
     * @param fecha fecha a incrementar
     * @param cantidadDias cantidad de días a incrementar
     * @return Fecha con el número de días sumados.
     * @author Lorena Bohórquez
     */
    public Date sumarDia(Date fecha, int cantidadDias) {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(fecha.getTime());
        cal.add(Calendar.DATE, cantidadDias);
        return new Date(cal.getTimeInMillis());
    }

    /**
     * Valida que el atributo fechaDate del DataModel no venga nulo y de ser así
     * toma el valor del atributo fechaString y lo convierte a Date para
     * retornarlo.
     *
     * @param fechaDataModel
     * @return
     * @author Lorena Bohórquez
     */
    public static Date validarFechaDataModel(FechaInvalidaDataModel fechaDataModel) {

        if (fechaDataModel.getFechaDate() == null) {
            Date date = getFecha(fechaDataModel.getFechaString(), "yyyy-MM-dd");
            return date;
        } else {
            return fechaDataModel.getFechaDate();
        }
    }

    /**
     * Recibe la fecha de inscripción para darle el formato yyyyMMdd sin
     * importar el formato con el que llegue (Separado por - o por /) para ser
     * concatenada en la nota a guardar. La fecha puede llegar dd/MM/yyyy o
     * yyyy-MM-dd
     *
     * 22/01/2016
     *
     * @author Lorena Bohorquez
     * @param fechaAsignacion
     * @return
     */
    public static String armarFechaParaNota(String fechaAsignacion) {

        String fechaAsignacionSt = "null";
        if (fechaAsignacion != null) {
            String[] partes = fechaAsignacion.split("/");
            if (partes.length <= 1) {
                partes = fechaAsignacion.split("-");
                StringBuilder sbFecha = new StringBuilder();
                sbFecha.append(partes[0]);
                sbFecha.append(partes[1]);
                sbFecha.append(partes[2]);
                fechaAsignacionSt = sbFecha.toString();
            } else if (partes.length == 3) {
                StringBuilder sbFecha = new StringBuilder();
                sbFecha.append(partes[2]);
                sbFecha.append(partes[1]);
                sbFecha.append(partes[0]);
                fechaAsignacionSt = sbFecha.toString();
            }
        }
        return fechaAsignacionSt;
    }
    
    /**
     * <p>Retorna el nombre del mes de una fecha dada.</p>
     * 
     * @param fecha
     *        fecha de la cual se tomara el nombre del mes.
     * 
     * @return nombre del mes de la fecha dada.
     * @throws ParseException
     */
    public static String obtenerNombreMes(Date fecha) throws ParseException {
        String nombreMes;
        
        SimpleDateFormat formatter = new SimpleDateFormat("MMMM", new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE").toLowerCase(), ""));
        nombreMes = formatter.format(fecha);
        
        return nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);
    }
}
