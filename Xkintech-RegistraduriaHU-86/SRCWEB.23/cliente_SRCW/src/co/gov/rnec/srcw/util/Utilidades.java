package co.gov.rnec.srcw.util;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import ws.consultas.vrcm.RegistroVRCM;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import ws.consultas.vrcd.RegistroVRCD;
import ws.consultas.vrcn.RegistroVRCN;

/**
 * Contiene utilidades usadas por el cliente del web service
 *
 * @author José Polo
 */
public class Utilidades {

    private static final Logger LOG = Logger.getLogger(Utilidades.class.getName());
    
    /** Constante con la localización a usar en el formateo de las fechas */
    private static final String LOCALIZACION = "es";
    
    /**
     * Filtra una lista de Registros VRCM por estados y oficina si se reciben
     * ambos parametros. En caso de que uno de los parametros sea nulo se usara
     * el otro parametro para el filtro.
     *
     * @param listaRCM
     * @param estados
     * @param oficina
     * @return la lista de tipo RegistroVRCN filtrada
     * @author José Polo
     */
    public static List<RegistroVRCM> filtrarListaVRCM(List<RegistroVRCM> listaRCM, List<String> estados, String oficina) {

        if (listaRCM == null) {
            return null;
        }

        if (estados == null && oficina == null) {
            return listaRCM;
        }

        List<RegistroVRCM> listaFiltrada = new ArrayList<>();

        for (RegistroVRCM vrcm : listaRCM) {
            if (estados != null) {
                if (estados.contains(vrcm.getEstado())) {
                    if (oficina != null) {
                        if (vrcm.getCodOficina().equals(oficina)) {
                            listaFiltrada.add(vrcm);
                        }
                    } else {
                        listaFiltrada.add(vrcm);
                    }
                }
            } else if (oficina != null && vrcm.getCodOficina().equals(oficina)) {
                listaFiltrada.add(vrcm);
            }

        }
        return listaFiltrada;
    }

    /**
     * Filtra una lista de Registros VRCD por estados y oficina si se reciben
     * ambos parametros. En caso de que uno de los parametros sea nulo se usara
     * el otro parametro para el filtro.
     *
     * @param listaRcd
     * @param estados
     * @param oficina
     * @return
     */
    public static List<RegistroVRCD> filtrarListaVRCD(List<RegistroVRCD> listaRcd, List<String> estados, String oficina) {

        if (listaRcd == null) {
            return null;
        }
        if (estados == null && oficina == null) {
            return listaRcd;
        }
        ArrayList<RegistroVRCD> listaFiltrada = new ArrayList<>();

        for (RegistroVRCD vrcd : listaRcd) {
            if (estados != null) {
                if (estados.contains(vrcd.getEstado())) {
                    if (oficina != null) {
                        if (vrcd.getCodOficina().equals(oficina)) {
                            listaFiltrada.add(vrcd);
                        }
                    } else {
                        listaFiltrada.add(vrcd);
                    }
                }
            } else if (oficina != null && vrcd.getCodOficina().equals(oficina)) {
                listaFiltrada.add(vrcd);
            }

        }

        return listaFiltrada;
    }

    /**
     * Filtra la lista usando los criterios enviados, el filtro siempre se
     * realiza sobre la variable fecha Incripcion
     *
     * @param listaRcd
     * @param fechas
     * @return
     */
    public static List<RegistroVRCD> filtrarListaVRCDFechas(List<RegistroVRCD> listaRcd, List<String> fechas) {

        if (listaRcd == null) {
            return null;
        }
        
        if(fechas == null || fechas.isEmpty()){
            return listaRcd;
        }
        
        ArrayList<RegistroVRCD> listaFiltrada = new ArrayList<>();

        listaRcd.forEach((vrcd) -> {
            if (fechas.contains(vrcd.getFechaInscripcion())) {
                listaFiltrada.add(vrcd);
            }
        });

        return listaFiltrada;
    }

    /**
     * Filtra una lista de Registros VRCN por estados y oficina si se reciben
     * ambos parametros. En caso de que uno de los parametros sea nulo se usara
     * el otro parametro para el filtro.
     *
     * @param listaRCN
     * @param estados
     * @param oficina
     * @return la lista de tipo RegistroVRCN filtrada
     * @author José Polo
     */
    public static List<RegistroVRCN> filtrarListaVRCN(List<RegistroVRCN> listaRCN, List<String> estados, String oficina) {

        if (listaRCN == null) {
            return null;
        }

        if (estados == null && oficina == null) {
            return listaRCN;
        }
        
        ArrayList<RegistroVRCN> listaFiltrada = new ArrayList<>();

        for (RegistroVRCN vrcn : listaRCN) {
            if (estados != null) {
                if (estados.contains(vrcn.getEstado())) {
                    if (oficina != null) {
                        if (vrcn.getCodOficina().equals(oficina)) {
                            listaFiltrada.add(vrcn);
                        }
                    } else {
                        listaFiltrada.add(vrcn);
                    }
                }
            } else if (oficina != null && vrcn.getCodOficina().equals(oficina)) {
                listaFiltrada.add(vrcn);
            }

        }

        return listaFiltrada;
    }

    /**
     * Filtra una lista de Registros VNIPRCN por estados y oficina si se reciben
     * ambos parametros. En caso de que uno de los parametros sea nulo se usara
     * el otro parametro para el filtro.
     *
     * @param listaVNIPRCN
     * @param estados
     * @param oficina
     * @return la lista de tipo RegistroVNIPRCN filtrada
     * @author José Polo
     */
    public static List<RegistroVNIPRCN> filtrarListaVNIPRCN(List<RegistroVNIPRCN> listaVNIPRCN, List<String> estados, String oficina) {

        if (listaVNIPRCN == null) {
            return null;
        }
        
        if (estados == null && oficina == null) {
            return listaVNIPRCN;
        }
        
        ArrayList<RegistroVNIPRCN> listaFiltrada = new ArrayList<>();

        for (RegistroVNIPRCN vniprcn : listaVNIPRCN) {
            if (estados != null) {
                if (estados.contains(vniprcn.getEstado())) {
                    if (oficina != null) {
                        if (vniprcn.getCodOficina().equals(oficina)) {
                            listaFiltrada.add(vniprcn);
                        }
                    } else {
                        listaFiltrada.add(vniprcn);
                    }
                }
            } else if (oficina != null && vniprcn.getCodOficina().equals(oficina)) {
                listaFiltrada.add(vniprcn);
            }
        }

        return listaFiltrada;
    }

    /**
     * Filtra una lista de Registros VRCD por fecha de defunción.
     *
     * @param listaVRCD
     * @param fechaDefuncion
     * @return la lista de tipo RegistroVNIPRCN filtrada
     * @author José Polo
     */
    public static List<RegistroVRCD> filtrarListaVRCDFechaDefuncion(List<RegistroVRCD> listaVRCD, String fechaDefuncion) {

        if (listaVRCD == null) {
            return null;
        }
        if (fechaDefuncion == null || fechaDefuncion.isEmpty()) {
            return listaVRCD;
        }
        List<RegistroVRCD> listaFiltrada = new ArrayList<>();

        for (RegistroVRCD vrcd : listaVRCD) {
            if (fechaDefuncion.equals(vrcd.getFechaDefuncion())) {
                listaFiltrada.add(vrcd);
            }
        }
        return listaFiltrada;
    }

    /**
     * Metodo que recibe parametros para mensajes con parametros
     *
     * @param codigo
     * @param messageArguments
     * @return messageForm
     */
    public static String messageBundle(String codigo, Object[] messageArguments) {
        MessageFormat messageForm = new MessageFormat("");
        String pattern = codigo;
        messageForm.applyPattern(pattern);
        return messageForm.format(messageArguments);
    }

    /**
     * Añade ceros a la izquierda del string enviado hasta completar el tamaño 
     * enviado en el parametro size.
     *
     * @param s
     * @param size tamaño que debe tener el campo enviado
     * @return
     */
    public static String addZerosToLeft(String s, String size) {
        s = s.replaceAll("\\s+","");
        if (s.length() < Integer.parseInt(size)) {
            s = String.format("%0" + size + "d", Long.parseLong(s.isEmpty() ? "0" : s));
        }
        return s;
    }
    
    /**
     * <p>Convierte una fecha de tipo String a tipo Date.</p>
     * <p>Leonardo Reyes - 2014-02-13.</p>
     * 
     * @param fecha fecha a convertir.
     * @param formatoActual formato de la fecha a cambiar.
     * 
     * @return objeto de la clase {@code Date} con la fecha convertida.
     */
    public static Date getFecha(String fecha, String formatoActual) {
        Date nuevaFecha = null;
        
        if (fecha != null && !fecha.isEmpty()) {
            try {
                SimpleDateFormat formatter = new SimpleDateFormat(formatoActual, new Locale(LOCALIZACION, ""));
                nuevaFecha = formatter.parse(fecha);
            } catch (ParseException ex) {
                LOG.log(Level.SEVERE, "", ex);
                nuevaFecha = null;
            } finally {
                
            }
        }
        
        return nuevaFecha;
    }
}
