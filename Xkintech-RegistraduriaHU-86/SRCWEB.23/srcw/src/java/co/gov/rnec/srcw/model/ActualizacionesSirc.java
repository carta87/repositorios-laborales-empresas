/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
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
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "actualizacionesSirc")
@NamedQueries({
    @NamedQuery(name = "ActualizacionesSirc.findAll", query = "SELECT a FROM ActualizacionesSirc a"),
    @NamedQuery(name = "ActualizacionesSirc.findByCodOficina", query = "SELECT a FROM ActualizacionesSirc a WHERE a.codOficina = :codOficina"),
    @NamedQuery(name = "ActualizacionesSirc.findByTipoRC", query = "SELECT a FROM ActualizacionesSirc a WHERE a.tipoRC = :tipoRC"),
    @NamedQuery(name = "ActualizacionesSirc.findBySerial", query = "SELECT a FROM ActualizacionesSirc a WHERE a.serial = :serial"),
    @NamedQuery(name = "ActualizacionesSirc.findByFechaInscripcion", query = "SELECT a FROM ActualizacionesSirc a WHERE a.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ActualizacionesSirc.findByNota", query = "SELECT a FROM ActualizacionesSirc a WHERE a.nota = :nota"),
    @NamedQuery(name = "ActualizacionesSirc.findByDescripcionNota", query = "SELECT a FROM ActualizacionesSirc a WHERE a.descripcionNota = :descripcionNota"),
    @NamedQuery(name = "ActualizacionesSirc.findByFechaYHoraGrabacion", query = "SELECT a FROM ActualizacionesSirc a WHERE a.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "ActualizacionesSirc.findByUsuario", query = "SELECT a FROM ActualizacionesSirc a WHERE a.usuario = :usuario"),
    @NamedQuery(name = "ActualizacionesSirc.findByIpUsuario", query = "SELECT a FROM ActualizacionesSirc a WHERE a.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "ActualizacionesSirc.findByIdactualizacionesSirc", query = "SELECT a FROM ActualizacionesSirc a WHERE a.idactualizacionesSirc = :idactualizacionesSirc"),
    @NamedQuery(name = "ActualizacionesSirc.findBySerialFchInscripcion", query = "SELECT a FROM ActualizacionesSirc a WHERE a.serial = :serial AND a.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ActualizacionesSirc.findBySerialFchInsEstadoOficinaTipo", query = "SELECT a FROM ActualizacionesSirc a WHERE a.serial = :serial AND a.fechaInscripcion = :fechaInscripcion AND a.estadoProceso = :estado AND a.codOficina = :oficina AND a.tipoRC = :tiporc")
})
public class ActualizacionesSirc implements Serializable {
    private static final long serialVersionUID = 5L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idactualizacionesSirc")
    private Integer idactualizacionesSirc;
    
    @Column(name = "codOficina")
    private String codOficina;
    
    @Column(name = "tipoRC")
    private String tipoRC;
    
    @Column(name = "serial")
    private String serial;
    
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    
    @JoinColumn(name = "nota", referencedColumnName="codNota")
    @ManyToOne
    private Notas nota;
    
    @Column(name = "descripcionNota")
    private String descripcionNota;
    
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    @Column(name = "ipUsuario")
    private String ipUsuario;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;
    
    @JoinColumn(name = "estadoProceso", referencedColumnName = "codEstados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Estados estadoProceso;
    
    @Column(name = "imagen")
    private String imagen;
    
    @Column(name = "lote")
    private String lote;
    
    @Column(name = "fechaDigitalizacion")
    @Temporal(TemporalType.DATE)
    private Date fechaDigitalizacion;
    
    @Column(name = "usuarioImagen")
    private String usuarioImagen;
    
    public ActualizacionesSirc() {
    }
    
    public ActualizacionesSirc(Integer idactualizacionesSirc) {
        this.idactualizacionesSirc = idactualizacionesSirc;
    }
    
    public String getCodOficina() {
        return codOficina;
    }
    
    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }
    
    public String getTipoRC() {
        return tipoRC;
    }
    
    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }
    
    public String getSerial() {
        return serial;
    }
    
    public void setSerial(String serial) {
        this.serial = serial;
    }
    
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }
    
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }
    
    public Notas getNota() {
        return nota;
    }
    
    public void setNota(Notas nota) {
        this.nota = nota;
    }
    
    public String getDescripcionNota() {
        return descripcionNota;
    }
    
    public void setDescripcionNota(String descripcionNota) {
        this.descripcionNota = descripcionNota;
    }
    
    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }
    
    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public String getIpUsuario() {
        return ipUsuario;
    }
    
    public void setIpUsuario(String ipUsuario) {
        this.ipUsuario = ipUsuario;
    }
    
    public Integer getIdactualizacionesSirc() {
        return idactualizacionesSirc;
    }
    
    public void setIdactualizacionesSirc(Integer idactualizacionesSirc) {
        this.idactualizacionesSirc = idactualizacionesSirc;
    }
    
    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }
    
    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }
    
    public Estados getEstadoProceso() {
        return estadoProceso;
    }
    
    public void setEstadoProceso(Estados estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public Date getFechaDigitalizacion() {
        return fechaDigitalizacion;
    }

    public void setFechaDigitalizacion(Date fechaDigitalizacion) {
        this.fechaDigitalizacion = fechaDigitalizacion;
    }

    public String getUsuarioImagen() {
        return usuarioImagen;
    }

    public void setUsuarioImagen(String usuarioImagen) {
        this.usuarioImagen = usuarioImagen;
    }
    
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idactualizacionesSirc != null ? idactualizacionesSirc.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ActualizacionesSirc)) {
            return false;
        }
        ActualizacionesSirc other = (ActualizacionesSirc) object;
        if ((this.idactualizacionesSirc == null && other.idactualizacionesSirc != null) || (this.idactualizacionesSirc != null && !this.idactualizacionesSirc.equals(other.idactualizacionesSirc))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ActualizacionesSirc[ idactualizacionesSirc=" + idactualizacionesSirc + " ]";
    }
}
