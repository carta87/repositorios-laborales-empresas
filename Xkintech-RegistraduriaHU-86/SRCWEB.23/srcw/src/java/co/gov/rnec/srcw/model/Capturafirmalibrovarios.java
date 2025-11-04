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
 *
 * @author Camilo
 */
@Entity
@Table(name = "capturaFirmaLibroVarios")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Capturafirmalibrovarios.findAll", query = "SELECT c FROM Capturafirmalibrovarios c"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByIdcapturafirmalibrovarios", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.idcapturafirmalibrovarios = :idcapturafirmalibrovarios"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByTipoRegistro", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "Capturafirmalibrovarios.findBySerial", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.serial = :serial"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByFechaInscripcion", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Capturafirmalibrovarios.findBySerialFechaInscTipo", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.serial = :serial AND c.fechaInscripcion = :fechaInscripcion AND c.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByNombreArchivo", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.nombreArchivo = :nombreArchivo"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByPosInicialFirmaResponsable", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.posInicialFirmaResponsable = :posInicialFirmaResponsable"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByLongitudFirmaResponsable", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.longitudFirmaResponsable = :longitudFirmaResponsable"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByNombresApellidosResponsable", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.nombresApellidosResponsable = :nombresApellidosResponsable"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByPosInicialFirmaDeclarante", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.posInicialFirmaDeclarante = :posInicialFirmaDeclarante"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByLongitudFirmaDeclarante", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.longitudFirmaDeclarante = :longitudFirmaDeclarante"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByPosInicialHuellaDeclarante", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.posInicialHuellaDeclarante = :posInicialHuellaDeclarante"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByLongitudHuellaDeclarante", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.longitudHuellaDeclarante = :longitudHuellaDeclarante"),
    @NamedQuery(name = "Capturafirmalibrovarios.findByFechaCarga", query = "SELECT c FROM Capturafirmalibrovarios c WHERE c.fechaCarga = :fechaCarga")})
public class Capturafirmalibrovarios implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idCapturaFirmaLibroVarios")
    private Integer idcapturafirmalibrovarios;
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    @Column(name = "nombreArchivo")
    private String nombreArchivo;
    @Column(name = "posInicialFirmaResponsable")
    private String posInicialFirmaResponsable;
    @Column(name = "longitudFirmaResponsable")
    private String longitudFirmaResponsable;
    @Column(name = "nombresApellidosResponsable")
    private String nombresApellidosResponsable;
    @Column(name = "posInicialFirmaDeclarante")
    private String posInicialFirmaDeclarante;
    @Column(name = "longitudFirmaDeclarante")
    private String longitudFirmaDeclarante;
    @Column(name = "posInicialHuellaDeclarante")
    private String posInicialHuellaDeclarante;
    @Column(name = "longitudHuellaDeclarante")
    private String longitudHuellaDeclarante;
    @Column(name = "fechaCarga")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCarga;
    
    @Column(name = "firmaResponsable")
    private byte[] firmaResponsable;
    
    @Column(name = "firmaDeclarante")
    private byte[] firmaDeclarante;
    
    @Column(name = "huellaDeclarante")
    private byte[] huellaDeclarante;
    
    @Column(name = "dedoDeclarante")
    private String dedoDeclarante;
    

    public Capturafirmalibrovarios() {
    }

    public Capturafirmalibrovarios(Integer idcapturafirmalibrovarios) {
        this.idcapturafirmalibrovarios = idcapturafirmalibrovarios;
    }

    public Integer getIdcapturafirmalibrovarios() {
        return idcapturafirmalibrovarios;
    }

    public void setIdcapturafirmalibrovarios(Integer idcapturafirmalibrovarios) {
        this.idcapturafirmalibrovarios = idcapturafirmalibrovarios;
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

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getPosInicialFirmaResponsable() {
        return posInicialFirmaResponsable;
    }

    public void setPosInicialFirmaResponsable(String posInicialFirmaResponsable) {
        this.posInicialFirmaResponsable = posInicialFirmaResponsable;
    }

    public String getLongitudFirmaResponsable() {
        return longitudFirmaResponsable;
    }

    public void setLongitudFirmaResponsable(String longitudFirmaResponsable) {
        this.longitudFirmaResponsable = longitudFirmaResponsable;
    }

    public String getNombresApellidosResponsable() {
        return nombresApellidosResponsable;
    }

    public void setNombresApellidosResponsable(String nombresApellidosResponsable) {
        this.nombresApellidosResponsable = nombresApellidosResponsable;
    }

    public String getPosInicialFirmaDeclarante() {
        return posInicialFirmaDeclarante;
    }

    public void setPosInicialFirmaDeclarante(String posInicialFirmaDeclarante) {
        this.posInicialFirmaDeclarante = posInicialFirmaDeclarante;
    }

    public String getLongitudFirmaDeclarante() {
        return longitudFirmaDeclarante;
    }

    public void setLongitudFirmaDeclarante(String longitudFirmaDeclarante) {
        this.longitudFirmaDeclarante = longitudFirmaDeclarante;
    }

    public String getPosInicialHuellaDeclarante() {
        return posInicialHuellaDeclarante;
    }

    public void setPosInicialHuellaDeclarante(String posInicialHuellaDeclarante) {
        this.posInicialHuellaDeclarante = posInicialHuellaDeclarante;
    }

    public String getLongitudHuellaDeclarante() {
        return longitudHuellaDeclarante;
    }

    public void setLongitudHuellaDeclarante(String longitudHuellaDeclarante) {
        this.longitudHuellaDeclarante = longitudHuellaDeclarante;
    }

    public Date getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(Date fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public byte[] getFirmaResponsable() {
        return firmaResponsable;
    }

    public void setFirmaResponsable(byte[] firmaResponsable) {
        this.firmaResponsable = firmaResponsable;
    }

    public byte[] getFirmaDeclarante() {
        return firmaDeclarante;
    }

    public void setFirmaDeclarante(byte[] firmaDeclarante) {
        this.firmaDeclarante = firmaDeclarante;
    }

    public byte[] getHuellaDeclarante() {
        return huellaDeclarante;
    }

    public void setHuellaDeclarante(byte[] huellaDeclarante) {
        this.huellaDeclarante = huellaDeclarante;
    }

    public String getDedoDeclarante() {
        return dedoDeclarante;
    }

    public void setDedoDeclarante(String dedoDeclarante) {
        this.dedoDeclarante = dedoDeclarante;
    }
    
    

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idcapturafirmalibrovarios != null ? idcapturafirmalibrovarios.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Capturafirmalibrovarios)) {
            return false;
        }
        Capturafirmalibrovarios other = (Capturafirmalibrovarios) object;
        if ((this.idcapturafirmalibrovarios == null && other.idcapturafirmalibrovarios != null) || (this.idcapturafirmalibrovarios != null && !this.idcapturafirmalibrovarios.equals(other.idcapturafirmalibrovarios))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Capturafirmalibrovarios[ idcapturafirmalibrovarios=" + idcapturafirmalibrovarios + " ]";
    }
    
}
