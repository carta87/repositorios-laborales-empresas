/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.math.BigInteger;
import java.util.List;

/**
 * <p>Clase que maneja el detalle de un estado (o un grupo de estados) en 
 * el estadístico según Sexo - Rango Edad.</p>
 * 
 * <p>Debido a que esta clase se usa para la presentación de información de los 
 * estadísticos generados para los registros civiles de defunción, matrimonio y 
 * nacimiento, el total de cada sexo se maneja como una lista de totales donde 
 * se tendrá un número de elementos fijos para cada tipo de estadístico.</p>
 * 
 * <p>Para cada estadístico, los listados de totates ({@link totalMasculino} y 
 * {@link totalMasculino}) tendrán los siguientes elementos:</p>
 * 
 * <ul>
 * <li>Estadístico RCD
 * <ol>
 * <li>Total general.</li>
 * </ol>
 * </li>
 * <li>Estadístico RCM
 * <ol>
 * <li>Total menores de edad.</li>
 * <li>Total mayores de edad.</li>
 * </ol>
 * </li>
 * <li>Estadístico RCN
 * <ol>
 * <li>Total rango 0-5 años.</li>
 * <li>Total rango 6-12 años.</li>
 * <li>Total rango 13-18 años.</li>
 * <li>Total rango mayores de 18 años.</li>
 * </ol>
 * </li>
 * </ul>
 * 
 * @author Leonardo Reyes
 */
public class EstadisticoSexoRangoEdadDetalleEstado {
    /** Total de registros reportados en el estado (o grupo de estados) indicado. */
    private BigInteger totalEstado;
    
    /** Listado de totales para el sexo masculino. */
    private List<BigInteger> totalMasculino;
    
    /** Listado de totales para el sexo femenino */
    private List<BigInteger> totalFemenino;
    
    /**
     * <p>Retorna el total de registros reportados en el objeto.</p>
     * 
     * @return {@link #totalEstado}.
     */
    public BigInteger getTotalEstado() {
        return totalEstado;
    }
    
    /**
     * <p>Establece el total de registros reportados en el objeto.</p>
     * 
     * @param totalEstado
     *        total de registros reportados.
     */
    public void setTotalEstado(BigInteger totalEstado) {
        this.totalEstado = totalEstado;
    }
    
    /**
     * <p>Retorna el listado de totales de registros para el sexo masculino.</p>
     * 
     * @return {@link #totalMasculino}.
     */
    public List<BigInteger> getTotalMasculino() {
        return totalMasculino;
    }
    
    /**
     * <p>Establece el listado de totales de registros para el sexo masculino.</p>
     * 
     * @param totalMasculino
     *        lsitado de totales.
     */
    public void setTotalMasculino(List<BigInteger> totalMasculino) {
        this.totalMasculino = totalMasculino;
    }
    
    /**
     * <p>Retorna el listado de totales de registros para el sexo femenino.</p>
     * 
     * @return {@link #totalFemenino}.
     */
    public List<BigInteger> getTotalFemenino() {
        return totalFemenino;
    }
    
    /**
     * <p>Establece el listado de totales de registros para el sexo femenino.</p>
     * 
     * @param totalFemenino
     *        lsitado de totales.
     */
    public void setTotalFemenino(List<BigInteger> totalFemenino) {
        this.totalFemenino = totalFemenino;
    }
}
