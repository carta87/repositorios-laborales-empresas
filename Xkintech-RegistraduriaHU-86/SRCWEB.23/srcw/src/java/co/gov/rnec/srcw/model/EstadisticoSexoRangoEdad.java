/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;

/**
 * <p>Clase que maneja el estadístico según Sexo - Rango Edad para los registros 
 * civiles de defunción, matrimonio y nacimiento.</p>
 * 
 * @author Leonardo Reyes
 */
public class EstadisticoSexoRangoEdad implements Serializable {
    private static final long serialVersionUID = 21000000L;
    
    /** Identificador del estadístico. */
    private Long codigoEstadistico;
    
    /** Año en el cual se genero el estadístico. */
    private Integer ano;
    
    /** Mes del año en el cual se genero el estadístico. */
    private String mes;
    
    /** Oficina a la cual pertenece el registro estadístico. */
    private Oficina oficina;
    
    /** Listado del destadístico para una oficina en un periodo indicado. */
    private List<EstadisticoSexoRangoEdadDetalle> registros;
    
    /** Consolidado del estadístico por sus elementos. */
    private EstadisticoSexoRangoEdadDetalle totalEstadistico;
    
    /**
     * <p>Constructor vacio.</p>
     */
    public EstadisticoSexoRangoEdad() {
    }
    
    /**
     * <p>Inicializa un objeto {@code EstadisticoSexoRangoEdad} con valores indicados.</p>
     * 
     * @param codigoEstadistico
     *        identificador de estadístico.
     * 
     * @param ano
     *        año a asignar.
     * 
     * @param mes
     *        mes a asignar.
     * 
     * @param oficina
     *        oficina a la cual pertenece el registro estadístico.
     */
    public EstadisticoSexoRangoEdad(Long codigoEstadistico, Integer ano, String mes, Oficina oficina) {
        this.codigoEstadistico = codigoEstadistico;
        this.ano = ano;
        this.mes = mes;
        this.oficina = oficina;
    }
    
    /**
     * <p>Retorna el identificador del estadístico.</p>
     * 
     * @return {@link #codigoEstadistico}.
     */
    public Long getCodigoEstadistico() {
        return codigoEstadistico;
    }
    
    /**
     * <p>Establece el identificador del estadístico.</p>
     * 
     * @param codigoEstadistico
     *        identificador de estadístico.
     */
    public void setCodigoEstadistico(Long codigoEstadistico) {
        this.codigoEstadistico = codigoEstadistico;
    }
    
    /**
     * <p>Retorna el año del estadístico.</p>
     * 
     * @return {@link #ano}.
     */
    public Integer getAno() {
        return ano;
    }
    
    /**
     * <p>Establece el año del estadístico.</p>
     * 
     * @param ano
     *        año a asignar.
     */
    public void setAno(Integer ano) {
        this.ano = ano;
    }
    
    /**
     * <p>Retorna el mes del estadístico.</p>
     * 
     * @return {@link #mes}.
     */
    public String getMes() {
        return mes;
    }
    
    /**
     * <p>Establece el mes del estadístico.</p>
     * 
     * @param mes
     *        mes a asignar.
     */
    public void setMes(String mes) {
        this.mes = mes;
    }
    
    /**
     * <p>Retorna la oficina del registro estadístico.</p>
     * 
     * @return {@link #oficina}.
     */
    public Oficina getOficina() {
        return oficina;
    }
    
    /**
     * <p>Establece la oficina del registro estadístico.</p>
     * 
     * @param oficina
     *        oficina a la cual pertenece el registro estadístico.
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }
    
    /**
     * <p>Retorna el listado de registros estadísticos de la oficina.</p>
     * 
     * @return {@link #registros}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getRegistros() {
        return registros;
    }
    
    /**
     * <p>Establece el listado de registros estadísticos de la oficina.</p>
     * 
     * @param registros
     *        listado estadístico.
     */
    public void setRegistros(List<EstadisticoSexoRangoEdadDetalle> registros) {
        this.registros = registros;
    }
    
    /**
     * <p>Retorna el consolido del estadístico.</p>
     * 
     * @return {@link #totalEstadistico}.
     */
    public EstadisticoSexoRangoEdadDetalle getTotalEstadistico() {
        return totalEstadistico;
    }
    
    /**
     * <p>Establece el consolido del estadístico.</p>
     * 
     * @param totalEstadistico
     *        total del estadístico consolidado.
     */
    public void setTotalEstadistico(EstadisticoSexoRangoEdadDetalle totalEstadistico) {
        this.totalEstadistico = totalEstadistico;
    }
}
