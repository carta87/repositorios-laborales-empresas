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
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 * <p>
 * JavaBean que permite mapear la tabla grupo de la base de datos.
 * <br>
 * Fecha de Creación: 15/12/2012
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
@Table(name = "grupo")
public class Grupo implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador del grupo. */
    @Id
    @Basic(optional = false)
    @Column(name = "idgrupo")
    private Integer idGrupo;
    
    /** Código del grupo. */
    @Column(name = "codigo")
    private String codigo;
    
    /** Nombre del grupo. */
    @Column(name = "nombre")
    private String nombre;
    
    /** Descripción del grupo. */
    @Column(name = "descripcion")
    private String descripcion;
    
    /** 
     * Identificador del estado del grupo. Puede tener dos estados AC (activo) 
     * e IN (inactivo).
     */
    @Column(name = "idestado")
    private String idEstado;
    
    /** 
     * 
     */
    @Column(name = "idusuariocrea")
    private Integer idUsuarioCrea;
    
    /** 
     * 
     */
    @Column(name = "f_fechacrea")
    private Integer fFechaCrea;
    
    @Column(name = "tipo")
    private Integer tipo;
    
    /** 
     * 
     */
    @OneToMany(mappedBy = "grupo")
    private List<Usuario> usuarios;
    
    /** */
    @OneToMany(mappedBy = "grupo")
    private List<PermisoMenu> permisoMenus;
    
    /**
     * Crea un objeto {@code Grupo} vacio.
     */
    public Grupo() {
        super();
    }
    
    /**
     * <p>Crea un objeto {@code Cargo} con el identificador, nombre y estado del grupo.</p>
     * 
     * @param idGrupo identificador del grupo.
     * @param nombre nombre del grupo.
     * @param idEstado estado del grupo. AC (activo) o IN (inactivo).
     */
    public Grupo(Integer idGrupo, String nombre, String idEstado) {
        this.idGrupo = idGrupo;
        this.nombre = nombre;
        this.idEstado = idEstado;
    }
    
    /**
     * <p>Crea un objeto {@code Cargo} inicializando los atributos de la clase.</p>
     * 
     * @param idGrupo identificador del grupo.
     * @param codigo código del grupo.
     * @param nombre nombre del grupo.
     * @param descripcion descripción del grupo.
     * @param idEstado estado del grupo. AC (activo) o IN (inactivo).
     */
    public Grupo(Integer idGrupo, String codigo, String nombre, String descripcion, String idEstado) {
        this.idGrupo = idGrupo;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.idEstado = idEstado;
    }
    
    /**
     * Retorna el identificador del grupo.
     * @return {@link #idGrupo}
     */
    public Integer getIdGrupo() {
        return idGrupo;
    }
    
    /**
     * Método que retorna el código del grupo.
     * @return {@link #codigo}
     */
    public String getCodigo() {
        return codigo;
    }
    
    /**
     * Retorna el nombre del grupo.
     * @return {@link #nombre}.
     */
    public String getNombre() {
        return nombre;
    }
    
    /**
     * Retorna la descripción del grupo.
     * @return {@link #descripcion}.
     */
    public String getDescripcion() {
        return descripcion;
    }
    
    /**
     * Retorna el estado del grupo, activo (AC) o inactivo (IN).
     * @return {@link #idEstado}.
     */
    public String getIdEstado() {
        return idEstado;
    }
    
    /**
     * Indica si el grupo está activo o no en el sistema.
     * @return true si el grupo está activo en el sistema.
     */
    public boolean estadoActivo() {
        return (idEstado.equals("AC") ? true : false);
    }
    
    /**
     * Guarda en el objeto el identificador del grupo.
     * @param idGrupo identificador del grupo.
     */
    public void setIdGrupo(Integer idGrupo) {
        this.idGrupo = idGrupo;
    }
    
    /**
     * Guarda en el objeto el código del grupo.
     * @param codigo código del grupo.
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    
    /**
     * Guarda en el objeto el nombre del grupo.
     * @param nombre nombre del grupo.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    /**
     * Guarda en el objeto la descripción del grupo.
     * @param descripcion descripción del grupo.
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    /**
     * Guarda en el objeto el estado del grupo.
     * @param idEstado estado del grupo. AC (activo) o IN (inactivo).
     */
    public void setIdEstado(String idEstado) {
        this.idEstado = idEstado;
    }
    
    /**
     * @return {@link #idUsuarioCrea}
     */
    public Integer getIdUsuarioCrea() {
        return idUsuarioCrea;
    }
    
    /**
     * @param idUsuarioCrea
     */
    public void setIdUsuarioCrea(Integer idUsuarioCrea) {
        this.idUsuarioCrea = idUsuarioCrea;
    }
    
    /**
     * @return {@link #fFechaCrea}
     */
    public Integer getfFechaCrea() {
        return fFechaCrea;
    }
    
    /**
     * @param fFechaCrea
     */
    public void setfFechaCrea(Integer fFechaCrea) {
        this.fFechaCrea = fFechaCrea;
    }
    
    /**
     * @return {@link #usuarios}
     */
    public List<Usuario> getUsuarios() {
        return usuarios;
    }
    
    /**
     * @param usuarios
     */
    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }
    
    /**
     * @return {@link #permisoMenus}
     */
    public List<PermisoMenu> getPermisoMenus() {
        return permisoMenus;
    }
    
    /**
     * @param permisoMenus 
     */
    public void setPermisoMenus(List<PermisoMenu> permisoMenus) {
        this.permisoMenus = permisoMenus;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }
    
    
}
