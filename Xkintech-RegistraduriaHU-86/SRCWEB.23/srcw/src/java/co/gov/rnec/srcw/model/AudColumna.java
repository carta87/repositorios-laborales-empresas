/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Clase modelo de la tabla AUD_COLUMNA.
 * 
 * <p>Fecha de creación: 2-11-2018.</p>
 * 
 * @author María Paredes.
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "AUD_COLUMNA")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AudColumna.findAll", query = "SELECT a FROM AudColumna a")
    , @NamedQuery(name = "AudColumna.findById", query = "SELECT a FROM AudColumna a WHERE a.id = :id")
    , @NamedQuery(name = "AudColumna.findByCodigo", query = "SELECT a FROM AudColumna a WHERE a.codigo = :codigo")
    , @NamedQuery(name = "AudColumna.findByNombre", query = "SELECT a FROM AudColumna a WHERE a.nombre = :nombre")
    , @NamedQuery(name = "AudColumna.findByFchCreacion", query = "SELECT a FROM AudColumna a WHERE a.fchCreacion = :fchCreacion")
    , @NamedQuery(name = "AudColumna.findByFchModificacion", query = "SELECT a FROM AudColumna a WHERE a.fchModificacion = :fchModificacion")
    , @NamedQuery(name = "AudColumna.findByNroModificaciones", query = "SELECT a FROM AudColumna a WHERE a.nroModificaciones = :nroModificaciones")})
public class AudColumna implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * Identificador de la columna.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    /**
     * Código unico de la columna.
     */
    @Basic(optional = false)
    @Column(name = "codigo")
    private String codigo;
    
    /**
     * Nombre de la columna registrada.
     */
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;

    /**
     * Identificador de la tabla a la que pertenece la columna.
     */
    @JoinColumn(name = "idTabla", referencedColumnName = "id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AudTabla idTabla;    

    /**
     * Auditoría: Identificador de usuario que crea el registro.
     */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false)
    private SgrUsuario idUsuarioCreacion;
    
    /**
     * Auditoría: Fecha de creación del registro.
     */
    @Basic(optional = false)
    @Column(name = "FchCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fchCreacion;

    /**
     * Auditoría: Identificacdor de usuario que modifica el registro.
     */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = false)
    private SgrUsuario idUsuarioModificacion;    
    
    /**
     * Auditoría: Fecha de Modificación del registro.
     */
    @Basic(optional = false)
    @Column(name = "FchModificacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fchModificacion;
    
    /**
     * Auditoría: Cantidad de modificaciones realizadas al registro.
     */
    @Basic(optional = false)
    @Column(name = "NroModificaciones")
    private long nroModificaciones;
    
    /**
     * Lista de auditorías asociadas.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idColumna", fetch = FetchType.LAZY)
    private Collection<Auditoria> auditoriaCollection;
    
    /**
     * Método constructor vacío
     */
    public AudColumna() {
    }

    /**
     * Método constructor que recibe el identificador de una AudColumna
     * @param id: Identificador de la columna.
     */
    public AudColumna(Long id) {
        this.id = id;
    }
    
    /**
     * Método constructor que recibe los atributos para inicializar un objeto
     * @param id: Identificador de la columna.
     * @param codigo: Código unico de la columna.
     * @param nombre: Nombre de la columna registrada.
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */

    public AudColumna(Long id, String codigo, String nombre, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.fchCreacion = fchCreacion;
        this.fchModificacion = fchModificacion;
        this.nroModificaciones = nroModificaciones;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFchCreacion() {
        return fchCreacion;
    }

    public void setFchCreacion(Date fchCreacion) {
        this.fchCreacion = fchCreacion;
    }

    public Date getFchModificacion() {
        return fchModificacion;
    }

    public void setFchModificacion(Date fchModificacion) {
        this.fchModificacion = fchModificacion;
    }

    public long getNroModificaciones() {
        return nroModificaciones;
    }

    public void setNroModificaciones(long nroModificaciones) {
        this.nroModificaciones = nroModificaciones;
    }

    @XmlTransient
    public Collection<Auditoria> getAuditoriaCollection() {
        return auditoriaCollection;
    }

    public void setAuditoriaCollection(Collection<Auditoria> auditoriaCollection) {
        this.auditoriaCollection = auditoriaCollection;
    }

    public AudTabla getIdTabla() {
        return idTabla;
    }

    public void setIdTabla(AudTabla idTabla) {
        this.idTabla = idTabla;
    }

    public SgrUsuario getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(SgrUsuario idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    public SgrUsuario getIdUsuarioModificacion() {
        return idUsuarioModificacion;
    }

    public void setIdUsuarioModificacion(SgrUsuario idUsuarioModificacion) {
        this.idUsuarioModificacion = idUsuarioModificacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AudColumna)) {
            return false;
        }
        AudColumna other = (AudColumna) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.AudColumna[ id=" + id + " ]";
    }

}
