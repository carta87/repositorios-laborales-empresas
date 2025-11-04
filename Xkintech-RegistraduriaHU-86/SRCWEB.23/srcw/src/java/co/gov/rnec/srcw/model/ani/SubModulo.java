/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 * <p>
 * JavaBean que permite mapear la tabla submodulo de la base de datos.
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
@Table(name = "submodulo")
public class SubModulo implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador del submódulo dentro de la aplicación Ani. */
    @Id
    @Basic(optional = false)
    @Column(name = "idsubmodulo")
    private Long idSubModulo;
    
    /** Identificador del módulo en la aplicación Ani. */
    @JoinColumn(name = "idmodulo", referencedColumnName = "idmodulo")
    @ManyToOne
    private Modulo modulo;
    
    /** Nombre del submódulo. */
    @Column(name = "nombre")
    private String nombre;
    
    /** Nombre del archivo jsp que se ejecuta cuando se ingresa a cada submódulo. */
    @Column(name = "path")
    private String path;
    
    /** Orden de los submódulos en la interfaz de la aplicación. Generalmente de izquierda a derecha. */
    @Column(name = "orden")
    private Integer orden;
    
    /**Identificador del estado de cada submódulo, contiene dos estados 1=Activo o 0=Inactivo. */
    @Column(name = "idestado")
    private Integer idEstado;
    
    /** */
    @OneToMany(mappedBy = "subModulo")
    private List<Item> items;
    
    /**
     * Crea un objeto {@code SubModulo} vacio.
     */
    public SubModulo() {
        this.idSubModulo = -1L;
        this.modulo = null;
        this.nombre = null;
        this.path = null;
        this.orden = -1;
        this.idEstado = -1;
    }
    
    /**
     * <p>
     * Crea un objeto {@code SubModulo} con los atributos de la clase.
     * </p>
     * 
     * @param idSubModulo identificador del submódulo.
     * @param modulo identificador del módulo.
     * @param nombre nombre del submódulo.
     * @param path nombre del archivo jsp.
     * @param orden orden en que se presenta el submódulo.
     * @param idEstado estado del submódulo (1=Activo o 0=Inactivo).
     */
    public SubModulo(Long idSubModulo, Modulo modulo, String nombre, String path, Integer orden, Integer idEstado) {
        this.idSubModulo = idSubModulo;
        this.modulo = modulo;
        this.nombre = nombre;
        this.path = path;
        this.orden = orden;
        this.idEstado = idEstado;
    }
    
    /**
     * Retornar el identificador del submódulo.
     * @return {@link #idSubModulo}.
     */
    public Long getIdSubModulo() {
        return idSubModulo;
    }
    
    /**
     * Retornar el identificador del módulo.
     * @return {@link #modulo}.
     */
    public Modulo getIdModulo() {
        return modulo;
    }
    
    /**
     * Retornar el nombre del submódulo.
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
     * Retornar el orden de presentación del submódulo.
     * @return {@link #orden}.
     */
    public Integer getOrden() {
        return orden;
    }
    
    /**
     * Retornar el estado del submódulo.
     * @return {@link #idEstado}.
     */
    public Integer getIdEstado() {
        return idEstado;
    }
    
    /**
     * Indica si el submódulo está activo o no.
     * @return true si el submódulo está activo (idEstado = 1), false en caso contrario.
     */
    public boolean activo() {
        return idEstado == 1 ? true : false;
    }
    
    /**
     * Guarda en el objeto el valor del identificador del submódulo.
     * @param idSubModulo identificador del submódulo.
     */
    public void setIdSubModulo(Long idSubModulo) {
        this.idSubModulo = idSubModulo;
    }
    
    /**
     * Guarda en el objeto el valor del identificador del módulo.
     * @param modulo identificador del módulo.
     */
    public void setIdModulo(Modulo modulo) {
        this.modulo = modulo;
    }
    
    /**
     * Guarda en el objeto el nombre del submódulo.
     * @param nombre nombre del submódulo.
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
     * Guarda en el objeto el orden de presentación del submódulo.
     * @param orden orden del submódulo.
     */
    public void setOrden(Integer orden) {
        this.orden = orden;
    }
    
    /**
     * Guarda en el objeto el estado del submódulo (1=activo, 0=inactivo).
     * @param idEstado estado del submódulo.
     */
    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }
    
    /**
     * @return {@link #modulo}
     */
    public Modulo getModulo() {
        return modulo;
    }
    
    /**
     * @param modulo
     */
    public void setModulo(Modulo modulo) {
        this.modulo = modulo;
    }
    
    /**
     * @return {@link #items}
     */
    public List<Item> getItems() {
        return items;
    }
    
    /**
     * @param items
     */
    public void setItems(List<Item> items) {
        this.items = items;
    }
}
