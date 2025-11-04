/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Notas;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Traductor de notas en string a un list de notas y vicerversa
 * @author Angel Andres Rojas
 */
public class NotaParser {
    /** Código de nota de reemplazo de serial. */
    private final static int NOTA_REEMPLAZO = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"));
    
    /**
     * <p>Convierte un listado de notas en la cadena {@code String}
     * requerida.</p>
     *
     * @param notas listado de objetos
     * {@link co.gov.rnec.srcw.model.Notas Notas} con las notas a parsear.
     *
     * @return un objeto {@code String} con la cadena de notas parseada.
     */
    public static String notaToString(List<Notas> notas) {
        StringBuilder stringBuilder = new StringBuilder();
        String today = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
        Boolean separator = Boolean.FALSE;
        
        if (notas != null) {
            for (Notas notas1 : notas) {
                if (separator) {
                    stringBuilder.append(Character.toString((char) 124));
                }
                
                if (notas1.getFechaDeRegistro() == null) {
                    stringBuilder.append(today);
                } else if (notas1.getFechaDeRegistro().contains("/")) {
                    String fecha[] = notas1.getFechaDeRegistro().split("/");
                    stringBuilder.append(fecha[2]).append(fecha[1]).append(fecha[0]);
                } else if (notas1.getFechaDeRegistro().contains("-")) {
                    String fecha[] = notas1.getFechaDeRegistro().split("/");
                    stringBuilder.append(fecha[0]).append(fecha[1]).append(fecha[2]);
                }
                stringBuilder.append("=");
                stringBuilder.append(notas1.getCodNota());
                stringBuilder.append("=");
                
                if (notas1.getDescripcionUsuario() != null) {
                    stringBuilder.append(notas1.getDescripcionUsuario());
                }
                
                stringBuilder.append("=");
                
                if (notas1.getTieneFirma() == true) {
                    stringBuilder.append("S");
                } else {
                    stringBuilder.append("N");
                }
                
                separator = Boolean.TRUE;
            }
        }

        return stringBuilder.toString();
    }
    
    /**
     * Transforma los identificadore de motivos a formato Nota
     * 
     * @param notas
     * @return 
     */
    public static List<Notas> getNotasPorMotivoIds(String notas) {
        List<Notas> notasList = new ArrayList<>();
        
        if (notas != null && !notas.isEmpty()) {
            JpaGenericController<Notas> notasFacade = new JpaGenericController<>(Notas.class);
            String[] splitedMotivo = notas.split("\\|");
            for (String motivoId : splitedMotivo) {
                notasList.add(notasFacade.find(Integer.parseInt(motivoId)));
            }
        }
        return notasList;
    }

    /**
     * <p>Convierte una cadena {@code String} a un listado de notas.</p>
     *
     * @param notas objeto {@code String} con la cadena de notas parseada.
     *
     * @return listado de objetos {@link co.gov.rnec.srcw.model.Notas Notas} con
     * las notas.
     */
    public static List<Notas> stringToNotas(String notas) {
        List<Notas> notasList = new ArrayList<Notas>();
        
        if (notas != null && !notas.isEmpty()) {
            JpaGenericController<Notas> notasFacade = new JpaGenericController<Notas>(Notas.class);
            String[] splited = notas.split("\\|");
            
            for (String string : splited) {
                Notas nota = null;
                String[] innerSplited = string.split("=");
                
                if (innerSplited.length > 1) {
                    nota = notasFacade.find(Integer.parseInt(innerSplited[1]));
                    if (null != nota) {
                        nota.setFechaDeRegistro(DateOperations.getConvertFechaYYYYMMDD(innerSplited[0],
                                DateOperations.DATE_FORMAT_YYYYMMDD,
                                DateOperations.DATE_FORMAT_DD_MM_YYYY));
                    }
                }
                
                if (innerSplited.length > 2 && nota != null) {
                    nota.setDescripcionUsuario(innerSplited[2]);
                }
                
                if (innerSplited.length > 3 && nota != null) {
                    if (innerSplited[3].equals("S")) {
                        nota.setTieneFirma(Boolean.TRUE);
                    } else {
                        nota.setTieneFirma(Boolean.FALSE);
                    }
                }
                
                if (null != nota) {
                    notasList.add(nota);
                }
            }
        }
        
        return notasList;
    }

    /**
     * <p>Convierte un listado de notas en la cadena {@code String}
     * requerida para IRG.</p>
     *
     * @param notas listado de objetos
     * {@link co.gov.rnec.srcw.model.Notas Notas} con las notas a parsear.
     *
     * @return un objeto {@code String} con la cadena de notas parseada.
     */
    public static String notaToStringIRG(List<Notas> notas) {
        StringBuilder stringBuilder = new StringBuilder();
        String today = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
        Boolean separator = Boolean.FALSE;
        
        if (notas != null) {
            for (Notas notas1 : notas) {
                if (separator) {
                    stringBuilder.append(Character.toString((char) 124));
                }
                
                if (notas1.getFechaDeRegistro() == null) {
                    stringBuilder.append(today);
                } else if (notas1.getFechaDeRegistro().contains("/")) {
                    String fecha[] = notas1.getFechaDeRegistro().split("/");
                    stringBuilder.append(fecha[2]).append(fecha[1]).append(fecha[0]);
                } else if (notas1.getFechaDeRegistro().contains("-")) {
                    String fecha[] = notas1.getFechaDeRegistro().split("/");
                    stringBuilder.append(fecha[0]).append(fecha[1]).append(fecha[2]);
                }
                stringBuilder.append("=");
                stringBuilder.append(notas1.getCodNota());
                stringBuilder.append("=");
                
                if (notas1.getTieneFirma() == true) {
                    stringBuilder.append("S");
                } else {
                    stringBuilder.append("N");
                }
                
                separator = Boolean.TRUE;
            }
        }
        
        return stringBuilder.toString();
    }
    
    
    /**
     * <p>Convierte un listado de notas en la cadena {@code String}
     * requerida para IREPORT.</p>
     *
     * @param notas listado de objetos
     * {@link co.gov.rnec.srcw.model.Notas Notas} con las notas a parsear.
     *
     * @return un objeto {@code String} con la cadena de notas parseada.
     */
    public static String obtenerNotasString(List<Notas> notas){
        String notasConcat= "";
        String fechaRegistro = "";
        if(notas!= null && !notas.isEmpty()){
            for(int i=0;i<notas.size();i++){
                Notas nota = notas.get(i);
                fechaRegistro = nota.getFechaDeRegistro();
                if(nota.getDescripcionNota() != null && !nota.getDescripcionNota().equals("")){
                    notasConcat += nota.getDescripcionNota().toUpperCase();
                }
                notasConcat += ":";
                if(nota.getDescripcionUsuario()!= null && !nota.getDescripcionUsuario().equals("")){
                    notasConcat += nota.getDescripcionUsuario().toUpperCase();
                }
                if((i+1)<notas.size()){
                    notasConcat += "; ";
                }
            }
        }
        if(notas!= null && !notas.isEmpty()){
            notasConcat += ";" + fechaRegistro;
        }
        return notasConcat;
    }
    
    /**
     * <p>Reemplaza los valores de la nota.</p>
     *
     * @param cadena cadena de notas concatendas para mostras en los RCX (JASPER)
     * @param valores mapa de String donde la llave es la descripcion de la nota
     * que se reemplazara por el valor
     *
     * @return un objeto {@code String} con la cadena de notas modificada.
     */
    public static String reemplazarDescripcionNotas(String cadena,Map<String,String> valores){
        String sCadena = cadena;
        if(valores != null && !valores.isEmpty()){
            Set<String> llaves = valores.keySet();
            Iterator<String> ite = llaves.iterator();
            while(ite.hasNext()){
                String llave = ite.next();
                sCadena = sCadena.replace(llave, valores.get(llave));
            }
        }
        return sCadena;
    }
    
    /**
     * Retorna el serial y la fecha de inscripción del registro reemplazado.
     * 
     * @param nota datos de la nota a reemplazar.
     * @return arreglo de 2 elementos, donde el primer elemento es el serial y 
     * el segundo elemento es la fecha de inscripción en formato yyyyMMdd. 
     * Si la nota no es de reemplazo retorna null.
     */
    public static String[] datosRCReemplazado(Notas nota) {
        if (nota.getCodNota() != NOTA_REEMPLAZO) {
            return null;
        }
        
        String [] str = nota.getDescripcionUsuario().split(";");
        
        String [] datos = {
            str[1], 
            str[3].substring(4) + str[3].substring(2, 4) + str[3].substring(0, 2)
        };
        
        return datos;
    }
}
