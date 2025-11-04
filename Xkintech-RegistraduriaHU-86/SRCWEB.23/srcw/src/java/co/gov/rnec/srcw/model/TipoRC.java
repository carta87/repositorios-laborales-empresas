/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;

/**
 * <p>Clase modelo para almacenar temporalmente el nombre y código de 
 * identificación un tipo de registro civil.</p>
 * 
 * <p>Fecha de creación: 29/07/2013</p>
 * 
 * @author Leonardo Reyes
 */
public class TipoRC implements Serializable {
    private static final long serialVersionUID = 110010L;
    
    /** Código de identificación del tipo de registro civil. */
    private String codTipoRC;
    
    /** Nombre completo del tipo de registro civil. */
    private String nombre;
    
    /**
     * <p>Inicializa un objeto {@code TipoRC} vacio.</p>
     */
    public TipoRC() {
        this.codTipoRC = "";
        this.nombre = "";
    }
    
    /**
     * <p>Inicializa un objeto {@code TipoRC} con el código y el nombre de este.</p>
     * 
     * @param codTipoRC
     *        código a establecer.
     * 
     * @param nombre
     *        nombre del tipo de registro civil a establecer.
     */
    public TipoRC(String codTipoRC, String nombre) {
        this.codTipoRC = codTipoRC;
        this.nombre = nombre;
    }
    
    /**
     * <p>Retorna el código de identificación del tipo de registro civil.</p>
     * 
     * @return {@link #codTipoRC}
     */
    public String getCodTipoRC() {
        return codTipoRC;
    }
    
    /**
     * <p>Establece el código de identificación del tipo de registro civil.</p>
     * 
     * @param codTipoRC
     *        código a establecer.
     */
    public void setCodTipoRC(String codTipoRC) {
        this.codTipoRC = codTipoRC;
    }
    
    /**
     * <p>Retorna el nombre del tipo de registro civil.</p>
     * 
     * @return {@link #nombre}
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * <p>Establece el nombre del tipo de registro civil en el objeto.</p>
     * 
     * @param nombre
     *        nombre del tipo de registro civil a establecer.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
