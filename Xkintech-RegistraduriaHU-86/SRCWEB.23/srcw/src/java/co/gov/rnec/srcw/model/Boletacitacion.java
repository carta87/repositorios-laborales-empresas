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
@Table(name = "boletaCitacion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Boletacitacion.findAll", query = "SELECT b FROM Boletacitacion b"),
    @NamedQuery(name = "Boletacitacion.findById", query = "SELECT b FROM Boletacitacion b WHERE b.id = :id"),
    @NamedQuery(name = "Boletacitacion.findByCodOficina", query = "SELECT b FROM Boletacitacion b WHERE b.codOficina = :codOficina"),
    @NamedQuery(name = "Boletacitacion.findBySerial", query = "SELECT b FROM Boletacitacion b WHERE b.serial = :serial"),
    @NamedQuery(name = "Boletacitacion.findByFechaInscripcion", query = "SELECT b FROM Boletacitacion b WHERE b.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Boletacitacion.findBy_Serial_FechaIns", query = "SELECT b FROM Boletacitacion b WHERE b.serial = :serial AND b.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Boletacitacion.findByCodOficina_Serial_FechaIns", query = "SELECT b FROM Boletacitacion b WHERE b.codOficina = :codOficina AND b.serial = :serial AND b.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Boletacitacion.findByCodOficina_FechaHoraCitacion", query = "SELECT b FROM Boletacitacion b WHERE b.codOficina = :codOficina AND b.fechaConfirmacionCita IS NOT NULL AND b.fechaHoraCitacion > :fechaActual ORDER BY b.fechaHoraCitacion ASC"),
    @NamedQuery(name = "Boletacitacion.findByNumeroBoleta", query = "SELECT b FROM Boletacitacion b WHERE b.numeroBoleta = :numeroBoleta"),
    @NamedQuery(name = "Boletacitacion.findByFechaHoraCitacion", query = "SELECT b FROM Boletacitacion b WHERE b.fechaHoraCitacion = :fechaHoraCitacion"),
    @NamedQuery(name = "Boletacitacion.findByFechaBoleta", query = "SELECT b FROM Boletacitacion b WHERE b.fechaBoleta = :fechaBoleta"),
    @NamedQuery(name = "Boletacitacion.findByFechaConfirmacionCita", query = "SELECT b FROM Boletacitacion b WHERE b.fechaConfirmacionCita = :fechaConfirmacionCita"),
    @NamedQuery(name = "Boletacitacion.findByFechaHoraGrabacion", query = "SELECT b FROM Boletacitacion b WHERE b.fechaHoraGrabacion = :fechaHoraGrabacion"),
    @NamedQuery(name = "Boletacitacion.findByUsuario", query = "SELECT b FROM Boletacitacion b WHERE b.usuario = :usuario")})
public class Boletacitacion implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Column(name = "codOficina")
    private String codOficina;
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaInscripcion;
    @Column(name = "numeroBoleta")
    private Integer numeroBoleta;
    @Column(name = "fechaHoraCitacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraCitacion;
    @Column(name = "fechaBoleta")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBoleta;
    @Column(name = "fechaConfirmacionCita")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaConfirmacionCita;
    @Basic(optional = false)
    @Column(name = "fechaHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraGrabacion;
    @Basic(optional = false)
    @Column(name = "usuario")
    private String usuario;

    public Boletacitacion() {
    }

    public Boletacitacion(Integer id) {
        this.id = id;
    }

    public Boletacitacion(Integer id, Date fechaHoraGrabacion, String usuario) {
        this.id = id;
        this.fechaHoraGrabacion = fechaHoraGrabacion;
        this.usuario = usuario;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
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

    public Integer getNumeroBoleta() {
        return numeroBoleta;
    }

    public void setNumeroBoleta(Integer numeroBoleta) {
        this.numeroBoleta = numeroBoleta;
    }

    public Date getFechaHoraCitacion() {
        return fechaHoraCitacion;
    }

    public void setFechaHoraCitacion(Date fechaHoraCitacion) {
        this.fechaHoraCitacion = fechaHoraCitacion;
    }

    public Date getFechaBoleta() {
        return fechaBoleta;
    }

    public void setFechaBoleta(Date fechaBoleta) {
        this.fechaBoleta = fechaBoleta;
    }

    public Date getFechaConfirmacionCita() {
        return fechaConfirmacionCita;
    }

    public void setFechaConfirmacionCita(Date fechaConfirmacionCita) {
        this.fechaConfirmacionCita = fechaConfirmacionCita;
    }

    public Date getFechaHoraGrabacion() {
        return fechaHoraGrabacion;
    }

    public void setFechaHoraGrabacion(Date fechaHoraGrabacion) {
        this.fechaHoraGrabacion = fechaHoraGrabacion;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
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
        if (!(object instanceof Boletacitacion)) {
            return false;
        }
        Boletacitacion other = (Boletacitacion) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Boletacitacion[ id=" + id + " ]";
    }

}
