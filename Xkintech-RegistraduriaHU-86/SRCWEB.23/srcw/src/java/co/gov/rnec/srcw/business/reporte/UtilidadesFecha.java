/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporte;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 *Funciones que son empleados en los controladores EstadísticoConsulta 
 * y ListadoConsulta.
 * 
 * @author Cristian Camilo Chaparro A.
 */

public class UtilidadesFecha 
{
    /**
     * Instancia estática de la clase para realizar
     * el singleton adecuadamente.
     */
    private static UtilidadesFecha INSTANCIA;
    /**
     * Meses del año.
     */
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
      /**
     * Identifica si en el período evaluado la fecha inicial supera la fecha 
     * final.
     */
    public static final int FECHA_POSTERIOR =0;
    /**
     * Identifica si que el período evaluado es valido. 
     */
    public static final int FECHA_VALIDA = 1;
    /**
     * Identifica que el período evaluado no es valido. 
     */
    public static final int FECHA_PERIDO_INVALIDO = 2;

    /**
     * Constructor vacío.
     */
    private UtilidadesFecha(){
    }
    /**
     * Método estático que retorna la instancia de 
     * la clase.
     * @return UtilidadesFecha instancia de la clase.
     */
    public static UtilidadesFecha getInstacia()
    {
        if( UtilidadesFecha.INSTANCIA== null){
            return new UtilidadesFecha();
        }
        else return UtilidadesFecha.INSTANCIA;
            
    }
    /**
     * Obtiene el primer día de un mes específico. 
     * @param mes al cual obtener el primer día.
     * @return primer día del mes.
     */
    public int getPrimerDiaMes(int mes ){
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.MONTH,mes);
        return  calendario.getActualMinimum(Calendar.DAY_OF_MONTH);
    }
    /**
     * Obtiene el primer día de un mes actual.
     * @return primer día del mes acutual.
     */
    public int getPrimerDiaMesActual(){
       return  getPrimerDiaMes(0);
    }
    /**
     * Obtiene el último día de un mes en específico. 
     * @param mes mes al que se le obtiene el último día.
     * @return día del mes especificado. 
     */
    public int getUltimoDiaMes(int mes)
    {
        Calendar calendario = Calendar.getInstance();
        calendario.set(Calendar.MONTH, mes);
        return calendario.getActualMaximum(Calendar.DAY_OF_MONTH);
    }
    /**
     * Obtiene el último día del mes actual.
     * @return día último del mes actual.
     */
    public int getUltimoDiaMesActual(){
        return getUltimoDiaMes(0);
    }
    /**
     * Obtiene el mes actual del año en curso.
     * @return mes actual
     */
    public int getMesActual(){
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.MONTH, 0);
        return   calendario.get(Calendar.MONTH);
    }
    /**
     * Extrae  el año de una fecha en caso de no poder 
     * obtener el año retorna -1 como valor.
     * @param fecha fecha  a la cual extraer el año
     * @return año obtenido.
     */
    public int getAno(Date fecha)
    {
        if(fecha!=null){
            Calendar calendario = Calendar.getInstance();
            calendario.setTime(fecha);
            return calendario.get(Calendar.YEAR);
        }
        return -1;
    }
    /**
     * Método encargado de obtener el año actual.
     * @return año actual.
     */
    public int getAnoActual(){
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.MONTH, 0);
        return calendario.get(Calendar.YEAR);
    }

    /**
     * Este método establece el primer  día del mes actual
     * a la fecha que se pasa como parámetro. 
     * @param fecha a la que se agrega el día
     * @return Date fecha con el día establecido.
     */
    private Date agregarPrimerDiaMes(Date fecha){
        if(fecha!=null){
            Calendar calendarioFecha= Calendar.getInstance();
            calendarioFecha.setTime(fecha);
            int mes = calendarioFecha.get(Calendar.MONTH);
            int ano = calendarioFecha.get(Calendar.YEAR); 
            int primerDia = this.getPrimerDiaMes(mes);
            Calendar calendario= Calendar.getInstance();
            calendario.set(ano,mes,primerDia);
            return calendario.getTime();
        }
        return null;
    }
      /**
     * Este método se encarga de verificar que las fechas esten dentro de un
     * período especificado.
     *
     * @param inicio fecha en la cual inicial el período a validar
     * @param fin fecha en la cual termina el período a validar
     * @param diferencia período de diferencia a validar.
     * 
     * @return estado de la validación del período.
     */
    public int  validarFecha(Date inicio, Date fin,int diferencia ) {
        Date fecha = (Date) (inicio.clone());
        Calendar fechaMaxima = Calendar.getInstance();
        fechaMaxima.setTime(fecha);
        fechaMaxima.add(Calendar.MONTH, diferencia);
        
        Calendar cinicio = Calendar.getInstance();
         cinicio.setTime(inicio);
        Calendar cfin = Calendar.getInstance();
        cfin.setTime(fin);
        if( cinicio.get( Calendar.MONTH) == cfin.get(Calendar.MONTH)
                && cinicio.get(Calendar.YEAR) == cfin.get(Calendar.YEAR) 
          )
        {
            return FECHA_VALIDA;
        }
        if( inicio.after(fin) ){
            return FECHA_POSTERIOR;
        }
        if( inicio.before(fin) && fin.before(fechaMaxima.getTime()) && fin.after(inicio) ){
            return FECHA_VALIDA;
        }
        else{
            return FECHA_PERIDO_INVALIDO;
        }

    }
    
     /**
      * Este método establece el último  día del mes actual
     * a la fecha que se pasa como parámetro. 
     * @param fecha a la que se agrega el día
     * @return Date fecha con el día establecido.
     */
    private Date agregarUltimoDiaMes(Date fecha){
        if( fecha!=null){
            Calendar calendarioFecha= Calendar.getInstance();
            calendarioFecha.setTime(fecha);
            int mes = calendarioFecha.get(Calendar.MONTH);
            int ano = calendarioFecha.get(Calendar.YEAR); 
            int ultimoDia = this.getUltimoDiaMes(mes);
            Calendar calendario= Calendar.getInstance();
            calendario.set(ano,mes,ultimoDia);
            return calendario.getTime();
        }
        return null;
    }

    /** Obtiene el nombre de un mes a partir de un número entre 
     * un rango de cero y once. 
     * @param  m - número de mes a convertir. 
     * @return nombre del mes. 
     */
    public  String getNombreMes(int m) 
    {
        String month = "";
        if (m >= 0 && m <= 11 ) {
            month = this.mesesArray[m];
        }
        return month;
    }
    /**Obtiene el nombre de un mes a partir de una fecha 
     * específica, en caso de que la fecha sea nula retorna
     * un valor indicando que no se puede obtener el nombre del mes. 
     * @param  fecha- fecha de la cual obtener el mes.
     * @return nombre del mes. 
     */
    public String getNombreMes(Date fecha ){
        if(fecha !=null){
            Calendar calendario = Calendar.getInstance();
            calendario.setTime(fecha);
            
            return getNombreMes(calendario.get (Calendar.MONTH) );
        }
        return "";
    }
    /**
     * Obtiene el número de mes de una fecha especificada.
     * 
     * @param fecha Fecha a la cual se le quiere averiguar el número de mes.
     * @return Número del mes que corresponde a al fecha especificada.
     */
    public int getMes( Date fecha){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fecha);
        return calendar.get(Calendar.MONTH);
    }
    
    
    /**
     * Médodo realizado para cambiar el formato de las fechas  
     * seleccionadas en el calendario ya que este trae un formato 
     * '1/07/2013 12:00:00 AM' y para este caso se requiere 
     * '2013-09-30'.
     * @param fecha
     * @return fecha con el formato adecuado.
     */
    public  String formatearFecha( Date fecha ){
        return new SimpleDateFormat("yyyy-MM-dd").format(fecha);
    }
      /**
     * Método en convertir una fecha que proviene de una cadena de caracteres a
     * un objeto de fechas apropiado para realizar consultas.
     *
     * @param fecString Fecha que será convertida a formtato SQL. 
     * @return fecha para consultar en base de datos.
     */
    public java.sql.Date stringToSQLDate(String fecString) {

        java.sql.Date fecFormatoDate = null;
        try {
            SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", new Locale("es", "ES"));
            return new java.sql.Date(sdf.parse(fecString).getTime());
        } catch (ParseException ex) {
        }
        return null;
    }
}
