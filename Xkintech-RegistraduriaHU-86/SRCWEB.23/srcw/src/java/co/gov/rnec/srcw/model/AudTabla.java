/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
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
 * Clase modelo de la tabla AUD_TABLA.
 * 
 * <p>Fecha de creación: 2-11-2018.</p>
 * 
 * @author María Paredes.
 */

@Entity
@Table(name = "AUD_TABLA")
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AudTabla.findAll", query = "SELECT a FROM AudTabla a")
    , @NamedQuery(name = "AudTabla.findById", query = "SELECT a FROM AudTabla a WHERE a.id = :id")
    , @NamedQuery(name = "AudTabla.findByCodigo", query = "SELECT a FROM AudTabla a WHERE a.codigo = :codigo")
    , @NamedQuery(name = "AudTabla.findByNombre", query = "SELECT a FROM AudTabla a WHERE a.nombre = :nombre")
    , @NamedQuery(name = "AudTabla.findByFchCreacion", query = "SELECT a FROM AudTabla a WHERE a.fchCreacion = :fchCreacion")
    , @NamedQuery(name = "AudTabla.findByFchModificacion", query = "SELECT a FROM AudTabla a WHERE a.fchModificacion = :fchModificacion")
    , @NamedQuery(name = "AudTabla.findByNroModificaciones", query = "SELECT a FROM AudTabla a WHERE a.nroModificaciones = :nroModificaciones")})
public class AudTabla implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * Identificador del registro.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    /**
     * Código unico de la tabla.
     */
    @Basic(optional = false)
    @Column(name = "codigo")
    private String codigo;
    
    /**
     * Nombre de la tabla registrada.
     */
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;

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
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idTabla", fetch = FetchType.LAZY)
    private List<Auditoria> auditoriaCollection;
    
    /**
     * Lista de columnas asociadas.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idTabla", fetch = FetchType.LAZY)
    private List<AudColumna> audColumnaCollection;


    /**
     * Método constructor vacío
     */
    public AudTabla() {
    }

    /**
     * Método constructor que recibe el identificacor de una AudTabla
     * @param id: Identificador del registro.
     */
    public AudTabla(Long id) {
        this.id = id;
    }
    
    /**
     * Método constructor que recibe los atributos de la clase.
     * @param id: Identificador del registro.
     * @param codigo: Código unico de la tabla.
     * @param nombre: Nombre de la tabla registrada.
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */

    public AudTabla(Long id, String codigo, String nombre, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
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
    public List<Auditoria> getAuditoriaCollection() {
        return auditoriaCollection;
    }

    public void setAuditoriaCollection(List<Auditoria> auditoriaCollection) {
        this.auditoriaCollection = auditoriaCollection;
    }

    @XmlTransient
    public List<AudColumna> getAudColumnaCollection() {
        return audColumnaCollection;
    }

    public void setAudColumnaCollection(List<AudColumna> audColumnaCollection) {
        this.audColumnaCollection = audColumnaCollection;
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
        if (!(object instanceof AudTabla)) {
            return false;
        }
        AudTabla other = (AudTabla) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.AudTabla[ id=" + id + " ]";
    }

}
