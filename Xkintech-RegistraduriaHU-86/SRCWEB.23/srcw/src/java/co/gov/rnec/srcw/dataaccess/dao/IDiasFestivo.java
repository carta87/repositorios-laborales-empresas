/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Diasfestivo;
import java.util.Date;
import java.util.List;

/**
 * Se encarga de las operaciones de la tabla DiasFestivo
 * @author CamiloR
 */
public interface IDiasFestivo {

    /**
     * Busca toda la información que contenga la tabla.
     * @return Lista con todos los días festivos encontrados en la tabla.
     **/
    public List<Diasfestivo> buscarTodos();
    
    
    /**
     * Consulta todos los dias festivos filtrando por el año de la fecha recibida.
     * @param fecha 
     * @return Lista con los dias festivos encontrados en un año específico.
     */
    public List<Diasfestivo> buscarTodosAnio(Date fecha);

    /**
     * Busca los días festivos entre el rango de fechas marcado por las recibidas.
     * @param fechaInicial fecha inicial del rango
     * @param fechaFinal fecha final del rango.
     * @return Lista con todas las fechas encontradas en el rango.
     */
    public List<Diasfestivo> buscarDiasNoHabiles(Date fechaInicial, Date fechaFinal);

    /**
     * Busca la cantidad de días festivos entre el rango marcado por las fechas recibidas.
     * @param fechaInicial
     * @param fechaFinal
     * @return el número de días no habiles entre el rango.
     */
    public Integer buscarNumDiasNoHabiles(Date fechaInicial, Date fechaFinal);
}
