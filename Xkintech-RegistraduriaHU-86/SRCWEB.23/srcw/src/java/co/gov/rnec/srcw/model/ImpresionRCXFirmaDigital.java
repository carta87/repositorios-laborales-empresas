/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>Clase modelo para la tabla impRCXFirmaDigital.</p>
 * <p>Fecha de creación: 2016-04-21.</p>
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "impRCXFirmaDigital")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findAll", query = "SELECT i FROM ImpresionRCXFirmaDigital i"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findById", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.id = :id"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findByTipoRegistro", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findByCodOficinaRegistro", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.codOficinaRegistro = :codOficinaRegistro"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findBySerial", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.serial = :serial"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findByFechaInscripcion", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findByRegistro", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.tipoRegistro = :tipoRegistro AND i.serial = :serial AND i.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "ImpresionRCXFirmaDigital.findByRegistroResultado", query = "SELECT i FROM ImpresionRCXFirmaDigital i WHERE i.tipoRegistro = :tipoRegistro AND i.serial = :serial AND i.fechaInscripcion = :fechaInscripcion AND i.impresionSatisfactoria = :impresionSatisfactoria")
})
public class ImpresionRCXFirmaDigital implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    
    @Basic(optional = false)
    @Column(name = "codOficinaRegistro")
    private String codOficinaRegistro;
    
    @Basic(optional = false)
    @Column(name = "serial")
    private String serial;
    
    @Basic(optional = false)
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    
    @Column(name = "tipoSolicitante")
    private Character tipoSolicitante;
    
    @Column(name = "claseDocSolicitante")
    private String claseDocSolicitante;
    
    @Column(name = "numDocSolicitante")
    private String numDocSolicitante;
    
    @Column(name = "primerApellidoSolicitante")
    private String primerApellidoSolicitante;
    
    @Column(name = "segundoApellidoSolicitante")
    private String segundoApellidoSolicitante;
    
    @Column(name = "primerNombreSolicitante")
    private String primerNombreSolicitante;
    
    @Column(name = "segundoNombreSolicitante")
    private String segundoNombreSolicitante;
    
    @Column(name = "nombreEmpresa")
    private String nombreEmpresa;
    
    @Column(name = "motivoSolicitud")
    private String motivoSolicitud;
    
    @Basic(optional = false)
    @Column(name = "primeraVez")
    private String primeraVez;
    
    @Basic(optional = false)
    @Column(name = "fechaYHora")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHora;
    
    @Basic(optional = false)
    @Column(name = "impresionSatisfactoria")
    private String impresionSatisfactoria;
    @Column(name = "comentario")
    private String comentario;
    
    @Basic(optional = false)
    @Column(name = "usuario")
    private String usuario;
    
    @Basic(optional = false)
    @Column(name = "codOficinaUsuario")
    private String codOficinaUsuario;
    
    @Column(name = "fechaReporteRecaudos")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaReporteRecaudos;
    
    public ImpresionRCXFirmaDigital() {
    }
    
    public ImpresionRCXFirmaDigital(Long id) {
        this.id = id;
    }
    
    public ImpresionRCXFirmaDigital(Long id, String tipoRegistro, String codOficinaRegistro, String serial, Date fechaInscripcion, Character tipoSolicitante, String primeraVez, Date fechaYHora, String impresionSatisfactoria, String usuario, String codOficinaUsuario) {
        this.id = id;
        this.tipoRegistro = tipoRegistro;
        this.codOficinaRegistro = codOficinaRegistro;
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
        this.tipoSolicitante = tipoSolicitante;
        this.primeraVez = primeraVez;
        this.fechaYHora = fechaYHora;
        this.impresionSatisfactoria = impresionSatisfactoria;
        this.usuario = usuario;
        this.codOficinaUsuario = codOficinaUsuario;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTipoRegistro() {
        return tipoRegistro;
    }
    
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }
    
    public String getCodOficinaRegistro() {
        return codOficinaRegistro;
    }
    
    public void setCodOficinaRegistro(String codOficinaRegistro) {
        this.codOficinaRegistro = codOficinaRegistro;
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
    
    public Character getTipoSolicitante() {
        return tipoSolicitante;
    }
    
    public void setTipoSolicitante(Character tipoSolicitante) {
        this.tipoSolicitante = tipoSolicitante;
    }
    
    public String getClaseDocSolicitante() {
        return claseDocSolicitante;
    }
    
    public void setClaseDocSolicitante(String claseDocSolicitante) {
        this.claseDocSolicitante = claseDocSolicitante;
    }
    
    public String getNumDocSolicitante() {
        return numDocSolicitante;
    }
    
    public void setNumDocSolicitante(String numDocSolicitante) {
        this.numDocSolicitante = numDocSolicitante;
    }
    
    public String getPrimerApellidoSolicitante() {
        return primerApellidoSolicitante;
    }
    
    public void setPrimerApellidoSolicitante(String primerApellidoSolicitante) {
        this.primerApellidoSolicitante = primerApellidoSolicitante;
    }
    
    public String getSegundoApellidoSolicitante() {
        return segundoApellidoSolicitante;
    }
    
    public void setSegundoApellidoSolicitante(String segundoApellidoSolicitante) {
        this.segundoApellidoSolicitante = segundoApellidoSolicitante;
    }
    
    public String getPrimerNombreSolicitante() {
        return primerNombreSolicitante;
    }
    
    public void setPrimerNombreSolicitante(String primerNombreSolicitante) {
        this.primerNombreSolicitante = primerNombreSolicitante;
    }
    
    public String getSegundoNombreSolicitante() {
        return segundoNombreSolicitante;
    }
    
    public void setSegundoNombreSolicitante(String segundoNombreSolicitante) {
        this.segundoNombreSolicitante = segundoNombreSolicitante;
    }
    
    public String getNombreEmpresa() {
        return nombreEmpresa;
    }
    
    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }
    
    public String getMotivoSolicitud() {
        return motivoSolicitud;
    }
    
    public void setMotivoSolicitud(String motivoSolicitud) {
        this.motivoSolicitud = motivoSolicitud;
    }
    
    public String getPrimeraVez() {
        return primeraVez;
    }
    
    public void setPrimeraVez(String primeraVez) {
        this.primeraVez = primeraVez;
    }
    
    public Date getFechaYHora() {
        return fechaYHora;
    }
    
    public void setFechaYHora(Date fechaYHora) {
        this.fechaYHora = fechaYHora;
    }
    
    public String getImpresionSatisfactoria() {
        return impresionSatisfactoria;
    }
    
    public void setImpresionSatisfactoria(String impresionSatisfactoria) {
        this.impresionSatisfactoria = impresionSatisfactoria;
    }
    
    public String getComentario() {
        return comentario;
    }
    
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public String getCodOficinaUsuario() {
        return codOficinaUsuario;
    }
    
    public void setCodOficinaUsuario(String codOficinaUsuario) {
        this.codOficinaUsuario = codOficinaUsuario;
    }

    public Date getFechaReporteRecaudos() {
        return fechaReporteRecaudos;
    }

    public void setFechaReporteRecaudos(Date fechaReporteRecaudos) {
        this.fechaReporteRecaudos = fechaReporteRecaudos;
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
        if (!(object instanceof ImpresionRCXFirmaDigital)) {
            return false;
        }
        ImpresionRCXFirmaDigital other = (ImpresionRCXFirmaDigital) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ImpresionRCXFirmaDigital[ id=" + id + " ]";
    }
}
