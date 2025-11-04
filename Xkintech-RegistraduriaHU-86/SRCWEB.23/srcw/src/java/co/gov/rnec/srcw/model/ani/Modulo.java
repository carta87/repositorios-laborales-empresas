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
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 * Clase Java Bean que permite mapear la tabla modulo de la base de datos.
 * <p>Fecha de Creación: 30/08/2012</p>
 * 
 * <p>Modificacion</p>
 * <p>Se depreca la clase por cambio en el esquema de seguridad y permisos</p>
 * <p>Jose Polo - 30/10/2018</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 * @deprecated 
 */
@Entity
@Table(name = "modulo")
@NamedQueries({
    @NamedQuery(name = "Modulo.findAll", query = "SELECT m FROM Modulo m WHERE m.sibrcd = :sibrcd")
})
public class Modulo implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador del módulo en la aplicación Ani. */
    @Id
    @Basic(optional = false)
    @Column(name = "idmodulo")
    private Long idModulo;
    
    /** Variable de tipo String, que contiene el nombre del módulo de la aplicación Ani. */
    @Column(name = "nombre")
    private String nombre;
    
    /** Variable de tipo String, que contiene el orden del módulo en la interfaz de la aplicación Ani. */
    @Column(name = "orden")
    private Integer orden;
    
    /**Variable de tipo entero, que contiene el identificador del estado del módulo si está activo (1) o inactivo (0). */
    @Column(name = "idestado")
    private Integer idEstado;
    
    /** */
    @Column(name = "sibrcd")
    private Boolean sibrcd;
    
    /** */
    @OneToMany(mappedBy = "modulo")
    private List<SubModulo> subModulos;
    
    /**
     * Constructor vacio de la clase Módulo
     */
    public Modulo() {
        this.idModulo = 0L;
        this.nombre = "";
        this.orden = 0;
        this.idEstado = 0;
    }
    
    /**
     * Constructor que crea e inicializa un objeto con los parámetros idModulo y nombre.
     * @param idModulo, variable de tipo entero con el identificador a guardar.
     * @param nombre, objeto de tipo String con el nombre del módulo.
     */
    public Modulo(Long idModulo, String nombre) {
        this.idModulo = idModulo;
        this.nombre = nombre;
    }
    
    /**
     * Constructor que crea e inicializa un objeto con todos los atributos de la clase.
     * @param idModulo variable de tipo entero con el identificador a guardar.
     * @param nombre objeto de tipo String con el nombre del módulo.
     * @param orden orden en que se presenta el módulo.
     * @param idEstado variable de tipo entero con el valor del estado.
     */
    public Modulo(Long idModulo, String nombre, Integer orden, Integer idEstado) {
        this.idModulo = idModulo;
        this.nombre = nombre;
        this.orden = orden;
        this.idEstado = idEstado;
    }
    
    /**
     * Retorna el identificador del módulo.
     * @return {@link #idModulo}.
     */
    public Long getIdModulo() {
        return idModulo;
    }
    
    /**
     * Retorna el nombre del módulo.
     * @return {@link #nombre}.
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * Retorna el orden del módulo.
     * @return {@link orden}.
     */
    public Integer getOrden() {
        return orden;
    }
    
    /**
     * Retorna el estado de los módulos que se encuentran en el sistema Ani pueden estar activos o inactivos.
     * @return {@link #idEstado}.
     */
    public Integer getIdEstado() {
        return idEstado;
    }
    
    /**
     * Guarda en el objeto el identificador del módulo.
     * @param idModulo, variable de tipo entero con el identificador a guardar.
     */
    public void setIdModulo(Long idModulo) {
        this.idModulo = idModulo;
    }
    
    /**
     * Guarda en el objeto el nombre del módulo
     * @param nombre, objeto de tipo String con el nombre del módulo.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    /**
     * Guarda en el objeto el orden del módulo.
     * @param orden, orden a mostrar en el menú.
     */
    public void setOrden(Integer orden) {
        this.orden = orden;
    }
    
    /**
     * Guarda en el objeto el estado del módulo.
     * @param idEstado, variable de tipo entero con el valor del estado.
     */
    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }
    
    /**
     * @return {@link #sibrcd}
     */
    public Boolean getSibrcd() {
        return sibrcd;
    }
    
    /**
     * @param sibrcd 
     */
    public void setSibrcd(Boolean sibrcd) {
        this.sibrcd = sibrcd;
    }
    
    /**
     * @return {@link #subModulos}
     */
    public List<SubModulo> getSubModulos() {
        return subModulos;
    }
    
    /**
     * @param subModulos 
     */
    public void setSubModulos(List<SubModulo> subModulos) {
        this.subModulos = subModulos;
    }
}
