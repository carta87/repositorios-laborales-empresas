/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;

/**
 *
 * @author IDSYSTEM
 */
public class TipoOficinaIRG implements Serializable {
    private static final long serialVersionUID = 10001000L;
    
    /** Código del tipo de oficina. */
    private Integer codTipoOficina;
    
    /** Descripción del tipo de oficina. */
    private String descripcion;
    
    /**
     * <p>Inicializa un objeto con el código y la descripción del tipo de oficina.</p>
     * 
     * @param codTipoOficina
     *        código del tipo la oficina a usar.
     * 
     * @param descripcion
     *        descripción del tipo de oficina.
     */
    public TipoOficinaIRG(Integer codTipoOficina, String descripcion) {
        this.codTipoOficina = codTipoOficina;
        this.descripcion = descripcion;
    }
    
    /**
     * <p>Retorna el código a usar en la oficina.</p>
     * 
     * @return {@link #codTipoOficina}.
     */
    public Integer getCodTipoOficina() {
        return codTipoOficina;
    }
    
    /**
     * <p>Retorna la descripción del tipo de oficina.</p>
     * 
     * @return {@link #descripcion}.
     */
    public String getDescripcion() {
        return descripcion;
    }
    
    /**
     * <p>Establece el código a usar en la oficina.</p>
     * 
     * @param codTipoOficina
     *        código del tipo la oficina a usar.
     */
    public void setCodTipoOficina(Integer codTipoOficina) {
        this.codTipoOficina = codTipoOficina;
    }
    
    /**
     * <p>Establece la descripción del tipo de oficina.</p>
     * 
     * @param descripcion
     *        descripción del tipo de oficina.
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
