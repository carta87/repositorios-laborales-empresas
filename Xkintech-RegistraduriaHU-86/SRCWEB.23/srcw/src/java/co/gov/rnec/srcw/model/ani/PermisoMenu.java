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
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 * <p>
 * JavaBean que permite mapear la tabla permisomenu de la base de datos.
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
@Table(name = "permisomenu")
@NamedQueries({
    @NamedQuery(name = "PermisoMenu.findAll", query = "SELECT p FROM PermisoMenu p ORDER BY p.tipo"),
    @NamedQuery(name = "PermisoMenu.findByTipoGrupo", query = "SELECT p FROM PermisoMenu p WHERE p.tipo = :tipo AND p.grupo.idGrupo = :idGrupo"),
    @NamedQuery(name = "PermisoMenu.findByTipoGrupoId", query = "SELECT p FROM PermisoMenu p WHERE p.tipo = :tipo AND p.grupo.idGrupo = :idGrupo AND p.id = :id"),
    @NamedQuery(name = "PermisoMenu.findByTipoGrupoTipoOperacion", query = "SELECT p FROM PermisoMenu p WHERE p.tipo = :tipo AND p.grupo.idGrupo = :idGrupo AND p.tipoOperacion = :tipoOperacion")
})
public class PermisoMenu implements Serializable {
    /** Número serial para serializar los objetos de la clase. */
    private static final long serialVersionUID = 8L;
    
    /** Identificador del permiso para el manejo del menú. */
    @Id
    @Basic(optional = false)
    @Column(name = "idpermisomenu")
    private Integer idPermisoMenu;
    
    /**
     * Tipo de permiso que se puede tener sobre el menú, puede ser de nivel 
     * 1 = Módulo, 2 = Submódulo, 3 = Items.
     */
    @Column(name = "tipo")
    private Integer tipo;
    
    /** Grupo al cual se le va a dar permiso sobre el menú. */
    @JoinColumn(name = "idgrupo", referencedColumnName = "idgrupo")
    @ManyToOne
    private Grupo grupo;
    
    /** Identificador de la tabla permisomenu. */
    @Column(name = "id")
    private Integer id;
    
    /** Identificador del usuario que creó el permiso. */
    @Column(name = "idusuariocrea")
    private Long idUsuarioCrea;
    
    /** Fecha de creación del permiso. */
    @Column(name = "f_fechacrea")
    private String fFechaCrea;
    
    /** Fecha de modificación del permiso. */
    @Column(name = "f_fechamodifica")
    private String fFechaModifica;
    
    /** Identificación del usuario que realizo la modificación. */
    @Column(name = "idusuariomodifica")
    private Long idUsuarioModifica;
    
    /** Tipo de operación que realiza el usuario (MO = modificación o CO= consulta). */
    @Column(name = "tipo_operacion")
    private String tipoOperacion;
    
    /**
     * Crea un objeto {@code PermisoMenu} vacio.
     */
    public PermisoMenu() {
        super();
    }
    
    /**
     * <p>Crea un objeto {@code PermisoMenu} que recibe cuatro elementos de la clase.</p>
     * 
     * @param idPermisoMenu
     * @param tipo
     * @param grupo
     * @param id
     * @param idUsuarioCrea
     * @param fFechaCrea
     * @param fFechaModifica
     * @param idUsuarioModifica
     * @param tipoOperacion
     */
    public PermisoMenu(Integer idPermisoMenu, Integer tipo, Grupo grupo, Integer id, Long idUsuarioCrea, 
            String fFechaCrea, String fFechaModifica, Long idUsuarioModifica, 
            String tipoOperacion) {
        this.idPermisoMenu = idPermisoMenu;
        this.tipo = tipo;
        this.grupo = grupo;
        this.id = id;
        this.idUsuarioCrea = idUsuarioCrea;
        this.fFechaCrea = fFechaCrea;
        this.fFechaModifica = fFechaModifica;
        this.idUsuarioModifica = idUsuarioModifica;
        this.tipoOperacion = tipoOperacion;
    }
    
    /**
     * Retorna el valor del tipo de operación que el usuario realiza sobre el menú.
     * @return {@link #tipoOperacion}.
     */
    public String getTipoOperacion() {
        return tipoOperacion;
    }
    
    /**
     * Guarda en el objeto el valor del tipo de operación que el usuario realiza sobre el menú.
     * @param tipoOperacion tipo de operación a guardar.
     */
    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }
    
    /**
     * Retorna el valor del id del permiso que se genera sobre el menú.
     * @return {@link #idPermisoMenu}.
     */
    public Integer getIdPermisoMenu() {
        return idPermisoMenu;
    }
    
    /**
     * Guarda en el objeto el valor del id de los permisos que se generan sobre el menú.
     * @param IdPermisoMenu identificador del permiso sobre el menú.
     */
    public void setIdPermisoMenu(Integer IdPermisoMenu) {
        this.idPermisoMenu = IdPermisoMenu;
    }
    
    /**
     * Retorna el valor del tipo de permiso que se genera sobre el menú.
     * @return {@link #tipo}.
     */
    public Integer getTipo() {
        return tipo;
    }
    
    /**
     * Guarda en el objeto el valor del tipo de permiso que se genera sobre el menú.
     * @param Tipo tipo de permiso.
     */
    public void setTipo(Integer Tipo) {
        this.tipo = Tipo;
    }
    
    /**
     * Retorna el objeto grupo al cual se le crean los premisos sobre el menú.
     * @return {@link #grupo}.
     */
    public Grupo getGrupo() {
        return grupo;
    }
    
    /**
     * Guarda en el objeto el grupo al cual se le generaron los permisos sobre el menú.
     * @param Grupo objeto de la clase {@link co.gov.rnec.srcw.model.ani.Grupo Grupo}
     *              con la información del grupo al cual se le asigno el permiso.
     */
    public void setGrupo(Grupo Grupo) {
        this.grupo = Grupo;
    }
    
    /**
     * Retorna el Id del permiso de la tabla PermisoMenu con el cual se genera el permiso.
     * @return {@link #id}.
     */
    public Integer getId() {
        return id;
    }
    
    /**
     * Guarda en el objeto el Id del permiso de la tabla PermisoMenu.
     * @param Id identificador del permiso de la tabla PermisoMenu
     */
    public void setId(Integer Id) {
        this.id = Id;
    }
    
    /**
     * Retorna el identificador del usuario que crea el permiso.
     * @return {@link #idUsuarioCrea}.
     */
    public Long getIdUsuarioCrea() {
        return idUsuarioCrea;
    }
    
    /**
     * Guarda en el objeto el identificador del usuario que crea el permiso.
     * @param idUsuarioCrea identificador del usuario.
     */
    public void setIdUsuarioCrea(Long idUsuarioCrea) {
        this.idUsuarioCrea = idUsuarioCrea;
    }
    
    /**
     * Retorna la fecha de creación del permiso.
     * @return {@link #fFechaCrea}.
     */
    public String getFFechaCrea() {
        return fFechaCrea;
    }
    
    /**
     * Guarda en el objeto la fecha de creación del permiso.
     * @param fFechaCrea fecha de creación a guardar.
     */
    public void setFFechaCrea(String fFechaCrea) {
        this.fFechaCrea = fFechaCrea;
    }
    
    
    /**
     * Retorna la fecha de modificación del permiso.
     * @return {@link #fFechaModifica}.
     */
    public String getFFechaModifica() {
        return fFechaModifica;
    }
    
    
    /**
     * Guarda en el objeto la fecha de modificación del permiso.
     * @param fFechaModifica fecha de modificación a guardar.
     */
    public void setFFechaModifica(String fFechaModifica) {
        this.fFechaModifica = fFechaModifica;
    }
    
    
    /**
     * Retorna el identificador del usuario que realizo una modificación sobre el permiso.
     * @return {@link #idUsuarioModifica}.
     */
    public Long getIdUsuarioModifica() {
        return idUsuarioModifica;
    }
    
    
    /**
     * Guarda en el objeto el identificador del usuario que realizo una modificación sobre el permiso.
     * @param idUsuarioModifica identificador del usuario.
     */
    public void setIdUsuarioModifica(Long idUsuarioModifica) {
        this.idUsuarioModifica = idUsuarioModifica;
    }
}
