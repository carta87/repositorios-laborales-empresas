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
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "certificacion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Certificacion.findAll", query = "SELECT c FROM Certificacion c"),
    @NamedQuery(name = "Certificacion.findById", query = "SELECT c FROM Certificacion c WHERE c.id = :id"),
    @NamedQuery(name = "Certificacion.findByTipoRegistro", query = "SELECT c FROM Certificacion c WHERE c.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "Certificacion.findBySerial", query = "SELECT c FROM Certificacion c WHERE c.serial = :serial"),
    @NamedQuery(name = "Certificacion.findByFechaInscripcion", query = "SELECT c FROM Certificacion c WHERE c.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Certificacion.findByNumeroDocumento", query = "SELECT c FROM Certificacion c WHERE c.numeroDocumento = :numeroDocumento"),
    @NamedQuery(name = "Certificacion.findByOficinaRegistro", query = "SELECT c FROM Certificacion c WHERE c.oficinaRegistro = :oficinaRegistro"),
    @NamedQuery(name = "Certificacion.findByTipoSolicitante", query = "SELECT c FROM Certificacion c WHERE c.tipoSolicitante = :tipoSolicitante"),
    @NamedQuery(name = "Certificacion.findByClaseDocSolicitante", query = "SELECT c FROM Certificacion c WHERE c.claseDocSolicitante = :claseDocSolicitante"),
    @NamedQuery(name = "Certificacion.findByNumDocSolicitante", query = "SELECT c FROM Certificacion c WHERE c.numDocSolicitante = :numDocSolicitante"),
    @NamedQuery(name = "Certificacion.findByNombreEmpresa", query = "SELECT c FROM Certificacion c WHERE c.nombreEmpresa = :nombreEmpresa"),
    @NamedQuery(name = "Certificacion.findByFechaSolicitud", query = "SELECT c FROM Certificacion c WHERE c.fechaSolicitud = :fechaSolicitud"),
    @NamedQuery(name = "Certificacion.findByNumeroCopias", query = "SELECT c FROM Certificacion c WHERE c.numeroCopias = :numeroCopias"),
    @NamedQuery(name = "Certificacion.findByTieneCosto", query = "SELECT c FROM Certificacion c WHERE c.tieneCosto = :tieneCosto"),
    @NamedQuery(name = "Certificacion.findByMotivo", query = "SELECT c FROM Certificacion c WHERE c.motivo = :motivo"),
    @NamedQuery(name = "Certificacion.findByTipoCertificacion", query = "SELECT c FROM Certificacion c WHERE c.tipoCertificacion = :tipoCertificacion"),
    @NamedQuery(name = "Certificacion.findByOficinaExpide", query = "SELECT c FROM Certificacion c WHERE c.oficinaExpide = :oficinaExpide"),
    @NamedQuery(name = "Certificacion.findByUsuarioRegistra", query = "SELECT c FROM Certificacion c WHERE c.usuarioRegistra = :usuarioRegistra"),
    @NamedQuery(name = "Certificacion.findByFechaGrabacion", query = "SELECT c FROM Certificacion c WHERE c.fechaGrabacion = :fechaGrabacion"),
    @NamedQuery(name = "Certificacion.findByUsuarioImprime", query = "SELECT c FROM Certificacion c WHERE c.usuarioImprime = :usuarioImprime"),
    @NamedQuery(name = "Certificacion.findByFechaExpedicion", query = "SELECT c FROM Certificacion c WHERE c.fechaExpedicion = :fechaExpedicion"),
    @NamedQuery(name = "Certificacion.findByFechaExpedicionMinima", query = "SELECT MIN(c.fechaExpedicion) FROM Certificacion c "),
    @NamedQuery(name = "Certificacion.findByCopiaImpresa", query = "SELECT c FROM Certificacion c WHERE c.copiaImpresa = :copiaImpresa"),
    @NamedQuery(name = "Certificacion.findByPeriodo", query = "SELECT c FROM Certificacion c WHERE c.fechaExpedicion BETWEEN :INICIO AND :FIN"),
    @NamedQuery(name = "Certificacion.findByPeriodoOficina", query = "SELECT c FROM Certificacion c WHERE c.fechaExpedicion BETWEEN :INICIO AND :FIN AND c.oficinaExpide=:OFICINA"),
    @NamedQuery(name = "Certificacion.findByFormatoDanado", query = "SELECT c FROM Certificacion c WHERE c.formatoDanado = :formatoDanado")})
public class Certificacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;

    @Column(name = "tipoRegistro")
    private String tipoRegistro;

    @Column(name = "serial")
    private String serial;

    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;

    @Column(name = "numeroDocumento")
    private String numeroDocumento;

    @JoinColumn(name = "oficinaRegistro", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaRegistro;

    @Column(name = "tipoSolicitante")
    private Character tipoSolicitante;

    @Column(name = "claseDocSolicitante")
    private String claseDocSolicitante;

    @Column(name = "numDocSolicitante")
    private String numDocSolicitante;

    @Column(name = "nombreEmpresa")
    private String nombreEmpresa;

    @Column(name = "fechaSolicitud")
    @Temporal(TemporalType.DATE)
    private Date fechaSolicitud;

    @Column(name = "numeroCopias")
    private Integer numeroCopias;

    @Column(name = "tieneCosto")
    private Character tieneCosto;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "tipoCertificacion")
    private String tipoCertificacion;

    @JoinColumn(name = "oficinaExpide", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaExpide;

    @Column(name = "usuarioRegistra")
    private String usuarioRegistra;

    @Column(name = "fechaGrabacion")
    @Temporal(TemporalType.DATE)
    private Date fechaGrabacion;

    @Column(name = "usuarioImprime")
    private String usuarioImprime;

    @Column(name = "fechaExpedicion")
    @Temporal(TemporalType.DATE)
    private Date fechaExpedicion;

    @Column(name = "copiaImpresa")
    private Integer copiaImpresa;

    @Column(name = "formatoDanado")
    private Integer formatoDanado;

    @Column(name = "fechaReporteRecaudos")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaReporteRecaudos;

    @Transient
    private String nombreSolicitante;

    @Column(name = "funcionHash")
    private String funcionHash;

    @Column(name = "certificacionDigital")
    private String certificacionDigital;

    @Column(name = "tipoConsulta")
    private String tipoConsulta;

    @Column(name = "tipoContrayente")
    private String tipoContrayente;

    @Column(name = "claseDocInscCont")
    private String claseDocInscCont;

    @Column(name = "numeroDocInscCont")
    private String numeroDocInscCont;

    @Column(name = "serialSolicitud")
    private String serialSolicitud;

    @Column(name = "fechaInscSolicitud")
    @Temporal(TemporalType.DATE)
    private Date fechaInscSolicitud;

    @Column(name = "primerNombreSolicitud")
    private String primerNombreSolicitud;

    @Column(name = "segundoNombreSolicitud")
    private String segundoNombreSolicitud;

    @Column(name = "primerApellidoSolicitud")
    private String primerApellidoSolicitud;

    @Column(name = "segundoApellidoSolicitud")
    private String segundoApellidoSolicitud;

    @Column(name = "fechaTipoSolicitud")
    @Temporal(TemporalType.DATE)
    private Date fechaTipoSolicitud;

    @JoinColumn(name = "oficinaSolicitante", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaSolicitante;

    public Certificacion() {
    }

    public Certificacion(Long id) {
        this.id = id;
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

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public Oficina getOficinaRegistro() {
        return oficinaRegistro;
    }

    public void setOficinaRegistro(Oficina oficinaRegistro) {
        this.oficinaRegistro = oficinaRegistro;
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

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Integer getNumeroCopias() {
        return numeroCopias;
    }

    public void setNumeroCopias(Integer numeroCopias) {
        this.numeroCopias = numeroCopias;
    }

    public Character getTieneCosto() {
        return tieneCosto;
    }

    public void setTieneCosto(Character tieneCosto) {
        this.tieneCosto = tieneCosto;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getTipoCertificacion() {
        return tipoCertificacion;
    }

    public void setTipoCertificacion(String tipoCertificacion) {
        this.tipoCertificacion = tipoCertificacion;
    }

    public Oficina getOficinaExpide() {
        return oficinaExpide;
    }

    public void setOficinaExpide(Oficina oficinaExpide) {
        this.oficinaExpide = oficinaExpide;
    }

    public String getUsuarioRegistra() {
        return usuarioRegistra;
    }

    public void setUsuarioRegistra(String usuarioRegistra) {
        this.usuarioRegistra = usuarioRegistra;
    }

    public Date getFechaGrabacion() {
        return fechaGrabacion;
    }

    public void setFechaGrabacion(Date fechaGrabacion) {
        this.fechaGrabacion = fechaGrabacion;
    }

    public String getUsuarioImprime() {
        return usuarioImprime;
    }

    public void setUsuarioImprime(String usuarioImprime) {
        this.usuarioImprime = usuarioImprime;
    }

    public Date getFechaExpedicion() {
        return fechaExpedicion;
    }

    public void setFechaExpedicion(Date fechaExpedicion) {
        this.fechaExpedicion = fechaExpedicion;
    }

    public Integer getCopiaImpresa() {
        return copiaImpresa;
    }

    public void setCopiaImpresa(Integer copiaImpresa) {
        this.copiaImpresa = copiaImpresa;
    }

    public Integer getFormatoDanado() {
        return formatoDanado;
    }

    public void setFormatoDanado(Integer formatoDanado) {
        this.formatoDanado = formatoDanado;
    }

    public String getNombreSolicitante() {
        return nombreSolicitante;
    }

    public void setNombreSolicitante(String nombreSolicitante) {
        this.nombreSolicitante = nombreSolicitante;
    }

    public Date getFechaReporteRecaudos() {
        return fechaReporteRecaudos;
    }

    public void setFechaReporteRecaudos(Date fechaReporteRecaudos) {
        this.fechaReporteRecaudos = fechaReporteRecaudos;
    }

    public String getFuncionHash() {
        return funcionHash;
    }

    public void setFuncionHash(String funcionHash) {
        this.funcionHash = funcionHash;
    }

    public String getCertificacionDigital() {
        return certificacionDigital;
    }

    public void setCertificacionDigital(String certificacionDigital) {
        this.certificacionDigital = certificacionDigital;
    }

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public String getTipoContrayente() {
        return tipoContrayente;
    }

    public void setTipoContrayente(String tipoContrayente) {
        this.tipoContrayente = tipoContrayente;
    }

    public String getClaseDocInscCont() {
        return claseDocInscCont;
    }

    public void setClaseDocInscCont(String claseDocInscCont) {
        this.claseDocInscCont = claseDocInscCont;
    }

    public String getNumeroDocInscCont() {
        return numeroDocInscCont;
    }

    public void setNumeroDocInscCont(String numeroDocInscCont) {
        this.numeroDocInscCont = numeroDocInscCont;
    }

    public String getSerialSolicitud() {
        return serialSolicitud;
    }

    public void setSerialSolicitud(String serialSolicitud) {
        this.serialSolicitud = serialSolicitud;
    }

    public Date getFechaInscSolicitud() {
        return fechaInscSolicitud;
    }

    public void setFechaInscSolicitud(Date fechaInscSolicitud) {
        this.fechaInscSolicitud = fechaInscSolicitud;
    }

    public String getPrimerNombreSolicitud() {
        return primerNombreSolicitud;
    }

    public void setPrimerNombreSolicitud(String primerNombreSolicitud) {
        this.primerNombreSolicitud = primerNombreSolicitud;
    }

    public String getSegundoNombreSolicitud() {
        return segundoNombreSolicitud;
    }

    public void setSegundoNombreSolicitud(String segundoNombreSolicitud) {
        this.segundoNombreSolicitud = segundoNombreSolicitud;
    }

    public String getPrimerApellidoSolicitud() {
        return primerApellidoSolicitud;
    }

    public void setPrimerApellidoSolicitud(String primerApellidoSolicitud) {
        this.primerApellidoSolicitud = primerApellidoSolicitud;
    }

    public String getSegundoApellidoSolicitud() {
        return segundoApellidoSolicitud;
    }

    public void setSegundoApellidoSolicitud(String segundoApellidoSolicitud) {
        this.segundoApellidoSolicitud = segundoApellidoSolicitud;
    }

    public Date getFechaTipoSolicitud() {
        return fechaTipoSolicitud;
    }

    public void setFechaTipoSolicitud(Date fechaTipoSolicitud) {
        this.fechaTipoSolicitud = fechaTipoSolicitud;
    }

    public Oficina getOficinaSolicitante() {
        return oficinaSolicitante;
    }

    public void setOficinaSolicitante(Oficina oficinaSolicitante) {
        this.oficinaSolicitante = oficinaSolicitante;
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
        if (!(object instanceof Certificacion)) {
            return false;
        }
        Certificacion other = (Certificacion) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Certificacion[ id=" + id + " ]";
    }

}
