/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * <p>
 * JavaBean que permite mapear la tabla item de la base de datos.
 * <br>
 * Fecha de Creación: 17/12/2012
 * </p>
 * 
 * <p>Modificacion</p>
 * <p>Se depreca la clase por cambio en el esquema de seguridad y permisos</p>
 * <p>Jose Polo - 30/10/2018</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 * @deprecated 
 */
@Entity
@Table(name = "item")
public class Item implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador del ítem en la aplicación Ani. */
    @Id
    @Basic(optional = false)
    @Column(name = "iditem")
    private Long idItem;
    
    /** Identificador del submódulo dentro de la aplicación Ani. */
    @JoinColumn(name = "idsubmodulo", referencedColumnName = "idsubmodulo")
    @ManyToOne
    private SubModulo subModulo;
    
    /** Nombre del submódulo. */
    @Column(name = "nombre")
    private String nombre;
    
    /** Nombre del archivo jsp que se ejecuta cuando se ingresa a cada ítem. */
    @Column(name = "path")
    private String path;
    
    /** Orden del ítem en la interfaz de la aplicación. Generalmente de izquierda a derecha. */
    @Column(name = "orden")
    private Integer orden;
    
    /** Identificador del estado del ítem, contiene dos estados 1=Activo o 0=Inactivo. */
    @Column(name = "idestado")
    private Integer idEstado;
    
    /**
     * Crea un objeto {@code Item} vacio.
     */
    public Item() {
        this.idItem = -1L;
        this.subModulo = null;
        this.nombre = null;
        this.path = null;
        this.orden = -1;
        this.idEstado = -1;
    }
    
    /**
     * <p>
     * Crea un objeto {@code Item} con los atributos de la clase.
     * </p>
     * 
     * @param idItem identificador del ítem.
     * @param subModulo identificador del submódulo.
     * @param nombre nombre del submódulo.
     * @param path nombre del archivo jsp.
     * @param orden orden en que se presenta el submódulo.
     * @param idEstado estado del submódulo (1=Activo o 0=Inactivo).
     */
    public Item(Long idItem, SubModulo subModulo, String nombre, String path, Integer orden, Integer idEstado) {
        this.subModulo = subModulo;
        this.idItem = idItem;
        this.nombre = nombre;
        this.path = path;
        this.orden = orden;
        this.idEstado = idEstado;
    }
    
    /**
     * Retornar el identificador del ítem.
     * @return {@link #idItem}.
     */
    public Long getIdItem() {
        return idItem;
    }
    
    /**
     * Retornar el identificador del submódulo.
     * @return {@link #subModulo}.
     */
    public SubModulo getIdSubModulo() {
        return subModulo;
    }
    
    /**
     * Retornar el nombre del ítem.
     * @return {@link #nombre}.
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * Retornar el nombre del archivo jsp.
     * @return {@link #path}.
     */
    public String getPath() {
        return path;
    }
    
    /**
     * Retornar el orden de presentación del ítem.
     * @return {@link #orden}.
     */
    public Integer getOrden() {
        return orden;
    }
    
    /**
     * Retornar el estado del ítem.
     * @return {@link #idEstado}.
     */
    public Integer getIdEstado() {
        return idEstado;
    }
    
    /**
     * Indica si el ítem esta activo o no.
     * @return true si el ítem esta activo (idEstado = 1), false en caso contrario.
     */
    public boolean activo() {
        return idEstado == 1 ? true : false;
    }
    
    /**
     * Guarda en el objeto el valor del identificador del ítem.
     * @param idItem identificador del ítem.
     */
    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }
    
    /**
     * Guarda en el objeto el valor del identificador del submódulo.
     * @param subModulo identificador del submódulo.
     */
    public void setIdSubModulo(SubModulo subModulo) {
        this.subModulo = subModulo;
    }
    
    /**
     * Guarda en el objeto el nombre del ítem.
     * @param nombre nombre del ítem.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    /**
     * Guarda en el objeto el nombre del formulario jsp a ejecutar.
     * @param path nombre del formulario jsp.
     */
    public void setPath(String path) {
        this.path = path;
    }
    
    /**
     * Guarda en el objeto el orden de presentación del ítem.
     * @param orden orden del ítem.
     */
    public void setOrden(Integer orden) {
        this.orden = orden;
    }
    
    /**
     * Guarda en el objeto el estado del ítem (1=activo, 0=inactivo).
     * @param idEstado estado del ítem.
     */
    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }
}
