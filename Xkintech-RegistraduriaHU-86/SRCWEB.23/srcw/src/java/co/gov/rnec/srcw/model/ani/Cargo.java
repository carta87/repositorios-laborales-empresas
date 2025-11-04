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
 * JavaBean que permite mapear la tabla cargo de la base de datos.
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
@Table(name = "cargo")
public class Cargo implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificador del cargo en el sistema. */
    @Id
    @Basic(optional = false)
    @Column(name = "CARGOId")
    private Integer cargoId;
    
    /** Descripción del cargo. */
    @Column(name = "CARGODesc")
    protected String cargoDesc;
    
    /** Estado del cargo 1 (activo) o 0 (inactivo). */
    @Column(name = "CARGOIdEstado")
    private Integer cargoIdEstado;
    
    /**  */
    @Column(name = "CARGOIdUsuarioReg")
    private Integer cargoIdUsuarioReg;
    
    /**  */
    @Column(name = "CARGOFechaReg")
    private Integer cargoFechaReg;
    
    /** */
    @OneToMany(mappedBy = "cargo")
    private List<Usuario> usuarios;
    
    /**
     * Crea un objeto {@code Cargo} vacio.
     */
    public Cargo() {
        super();
    }

    /**
     * <p>Crea un objeto {@code Cargo} inicializando los atributos de la clase.</p>
     * 
     * @param cargoId identificador del cargo.
     * @param cargoDesc descripción del cargo.
     */
    public Cargo(Integer cargoId, String cargoDesc) {
        this.cargoId = cargoId;
        this.cargoDesc = cargoDesc;
    }

    /**
     * <p>Crea un objeto {@code Cargo} inicializando los atributos de la clase.</p>
     * 
     * @param cargoId identificador del cargo.
     * @param cargoDesc descripción del cargo.
     * @param cargoIdEstado estado del cargo, puede ser 1 (activo) o 0 (inactivo).
     */
    public Cargo(Integer cargoId, String cargoDesc, Integer cargoIdEstado) {
        this.cargoId = cargoId;
        this.cargoDesc = cargoDesc;
        this.cargoIdEstado = cargoIdEstado;
    }
    
    /**
     * Retorna el identificador del cargo.
     * @return  {@link #cargoId}
     */
    public Integer getCargoId() {
        return cargoId;
    }
    
    /**
     * Retorna la descripción del cargo.
     * @return {@link #cargoDesc}
     */
    public String getCargoDesc() {
        return cargoDesc;
    }
    
    /**
     * Retorna el estado del cargo, puede ser 1 (activo) o 0 (inactivo).
     * @return {@link #cargoIdEstado}
     */
    public Integer getCargoIdEstado() {
        return cargoIdEstado;
    }
    
    /**
     * Guarda en el objeto el identificador del cargo.
     * @param cargoId identificador del cargo.
     */
    public void setCargoId(Integer cargoId) {
        this.cargoId = cargoId;
    }
    
    /**
     * Guarda en el objeto la descripción del cargo.
     * @param cargoDesc descripción del cargo.
     */
    public void setCargoDesc(String cargoDesc) {
        this.cargoDesc = cargoDesc;
    }
    
    /**
     * Guarda en el objeto el identificador del estado.
     * @param cargoIdEstado identificador del estado, 1 (activo) o  0 (inactivo).
     */
    public void setCargoIdEstado(Integer cargoIdEstado) {
        this.cargoIdEstado = cargoIdEstado;
    }
    
    /**
     * @return {@link #cargoIdUsuarioReg}
     */
    public Integer getCargoIdUsuarioReg() {
        return cargoIdUsuarioReg;
    }
    
    /**
     * @param cargoIdUsuarioReg
     */
    public void setCargoIdUsuarioReg(Integer cargoIdUsuarioReg) {
        this.cargoIdUsuarioReg = cargoIdUsuarioReg;
    }
    
    /**
     * @return {@link #cargoFechaReg}
     */
    public Integer getCargoFechaReg() {
        return cargoFechaReg;
    }
    
    /**
     * @param cargoFechaReg
     */
    public void setCargoFechaReg(Integer cargoFechaReg) {
        this.cargoFechaReg = cargoFechaReg;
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
}
