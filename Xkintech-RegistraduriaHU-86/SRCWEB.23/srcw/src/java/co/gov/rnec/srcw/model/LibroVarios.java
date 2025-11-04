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
import javax.xml.bind.annotation.XmlRootElement;

/**
 *HU-80
 * Modificación: Se implementan  interface Cloneable y su implementacion.
 * Se agregan propiedades totalImpresion y reimpresion.
 * @author LEONARDO HERRERA
 * @author Carlos Tafur - 2023/11/21.
 */
@Entity
@Table(name = "libroVarios")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "LibroVarios.findAll", query = "SELECT l FROM LibroVarios l"),
    @NamedQuery(name = "LibroVarios.findByIdLibroVarios", query = "SELECT l FROM LibroVarios l WHERE l.idLibroVarios = :idLibroVarios"),
    @NamedQuery(name = "LibroVarios.findByTipoRcx", query = "SELECT l FROM LibroVarios l WHERE l.tipoRcx = :tipoRcx"),
    @NamedQuery(name = "LibroVarios.findByTipoRcxIdRcx", query = "SELECT l FROM LibroVarios l WHERE l.tipoRcx = :tipoRcx AND l.idRcx = :idRcx"),
    @NamedQuery(name = "LibroVarios.findByIdRcx", query = "SELECT l FROM LibroVarios l WHERE l.idRcx = :idRcx"),
    @NamedQuery(name = "LibroVarios.findByNumLibro", query = "SELECT l FROM LibroVarios l WHERE l.numLibro = :numLibro"),
    @NamedQuery(name = "LibroVarios.findByDescBeneficiarios", query = "SELECT l FROM LibroVarios l WHERE l.descBeneficiarios = :descBeneficiarios"),
    @NamedQuery(name = "LibroVarios.findByObservaciones", query = "SELECT l FROM LibroVarios l WHERE l.observaciones = :observaciones"),
    @NamedQuery(name = "LibroVarios.findByFecGrabacion", query = "SELECT l FROM LibroVarios l WHERE l.fechaGrabacion = :fechaGrabacion"),
    @NamedQuery(name = "LibroVarios.findByPeriodo", query = "SELECT l FROM LibroVarios l WHERE l.fechaGrabacion >= :fechaInicio AND l.fechaGrabacion <= :fechaFin"),
    @NamedQuery(name = "LibroVarios.findByPeriodoInOficina", query = "SELECT l FROM LibroVarios l WHERE l.fechaGrabacion >= :fechaInicio AND l.fechaGrabacion <= :fechaFin AND l.oficinaExpide.codOficina IN (:oficina)"),
    @NamedQuery(name = "LibroVarios.findByTipoRcxFechaSerial", query = "SELECT l FROM LibroVarios l WHERE l.tipoRcx = :tipoRcx AND l.fechaInscripcion = :fechaInsc AND l.serial = :serial AND l.idRcx = 0")
})
public class LibroVarios implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idLibroVarios")
    private Integer idLibroVarios;
    @Column(name = "tipoRcx")
    private String tipoRcx;
    @Column(name = "idRcx")
    private Integer idRcx;
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    @Column(name = "numLibro")
    private Integer numLibro;
    @Column(name = "periodo")
    private Integer periodo;
    @Column(name = "descBeneficiarios")
    private String descBeneficiarios;
    @Column(name = "observaciones")
    private String observaciones;
    @Column(name = "fechaGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaGrabacion;

    @Column(name = "origenLibro")
    private String origenLibro;

    @Column(name = "usuario")
    private String usuario;

    @JoinColumn(name = "oficinaRcx", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaRcx;
    
    @JoinColumn(name = "oficinaExpide", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaExpide;

    @JoinColumn(name = "idActo", referencedColumnName = "codActo")
    @ManyToOne(fetch = FetchType.EAGER)
    private ActoLibroVarios idActo;

    @JoinColumn(name = "claseDocDeclarante", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocDeclarante;

    @Column(name = "numDocDeclarante")
    private String numDocDeclarante;

    @Column(name = "nombre1Declarante")
    private String nombre1Declarante;

    @Column(name = "nombre2Declarante")
    private String nombre2Declarante;

    @Column(name = "apellido1Declarante")
    private String apellido1Declarante;

    @Column(name = "apellido2Declarante")
    private String apellido2Declarante;

    @JoinColumn(name = "oficinaImpresion", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina oficinaImpresion;

    @Column(name = "fechaImpresion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaImpresion;

    @Column(name = "usuarioImpresion")
    private String usuarioImpresion;
    
    @Column(name = "claseDocReg")
    private String claseDocReg;
    
    @Column(name = "fecDocReg")
    @Temporal(TemporalType.DATE)
    private Date fecDocReg;
    
    @Column(name = "numDocReg")
    private String numDocReg;
    
    @Column(name = "ofiDocReg")
    private String ofiDocReg;
    
    @Column(name = "tomo")
    private Long tomo;
    
   //HU-80 Comienzo.
   @Column(name = "totalImpresion")
    private Integer totalImpresion;
     
    @Column(name = "reimpreso")
    private boolean reimpreso;
    //HU-80 Fin.

    public LibroVarios() {
    }

    public LibroVarios(Integer idLibroVarios) {
        this.idLibroVarios = idLibroVarios;
    }

    public Integer getIdLibroVarios() {
        return idLibroVarios;
    }

    public void setIdLibroVarios(Integer idLibroVarios) {
        this.idLibroVarios = idLibroVarios;
    }

    public String getTipoRcx() {
        return tipoRcx;
    }

    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    public Integer getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(Integer idRcx) {
        this.idRcx = idRcx;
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

    public Integer getNumLibro() {
        return numLibro;
    }

    public void setNumLibro(Integer numLibro) {
        this.numLibro = numLibro;
    }

    public String getDescBeneficiarios() {
        return descBeneficiarios;
    }

    public void setDescBeneficiarios(String descBeneficiarios) {
        this.descBeneficiarios = descBeneficiarios;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Date getFechaGrabacion() {
        return fechaGrabacion;
    }

    public void setFechaGrabacion(Date fechaGrabacion) {
        this.fechaGrabacion = fechaGrabacion;
    }

    public Oficina getOficinaRcx() {
        return oficinaRcx;
    }

    public void setOficinaRcx(Oficina oficinaRcx) {
        this.oficinaRcx = oficinaRcx;
    }

    public Oficina getOficinaExpide() {
        return oficinaExpide;
    }

    public void setOficinaExpide(Oficina oficinaExpide) {
        this.oficinaExpide = oficinaExpide;
    }
    
    public ActoLibroVarios getIdActo() {
        return idActo;
    }

    public void setIdActo(ActoLibroVarios idActo) {
        this.idActo = idActo;
    }

    public Integer getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Integer periodo) {
        this.periodo = periodo;
    }

    public String getOrigenLibro() {
        return origenLibro;
    }

    public void setOrigenLibro(String origenLibro) {
        this.origenLibro = origenLibro;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public ClaseDoc getClaseDocDeclarante() {
        return claseDocDeclarante;
    }

    public void setClaseDocDeclarante(ClaseDoc claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
    }

    public String getNumDocDeclarante() {
        return numDocDeclarante;
    }

    public void setNumDocDeclarante(String numDocDeclarante) {
        this.numDocDeclarante = numDocDeclarante;
    }

    public String getNombre1Declarante() {
        return nombre1Declarante;
    }

    public void setNombre1Declarante(String nombre1Declarante) {
        this.nombre1Declarante = nombre1Declarante;
    }

    public String getNombre2Declarante() {
        return nombre2Declarante;
    }

    public void setNombre2Declarante(String nombre2Declarante) {
        this.nombre2Declarante = nombre2Declarante;
    }

    public String getApellido1Declarante() {
        return apellido1Declarante;
    }

    public void setApellido1Declarante(String apellido1Declarante) {
        this.apellido1Declarante = apellido1Declarante;
    }

    public String getApellido2Declarante() {
        return apellido2Declarante;
    }

    public void setApellido2Declarante(String apellido2Declarante) {
        this.apellido2Declarante = apellido2Declarante;
    }

    public Oficina getOficinaImpresion() {
        return oficinaImpresion;
    }

    public void setOficinaImpresion(Oficina oficinaImpresion) {
        this.oficinaImpresion = oficinaImpresion;
    }

    public Date getFechaImpresion() {
        return fechaImpresion;
    }

    public void setFechaImpresion(Date fechaImpresion) {
        this.fechaImpresion = fechaImpresion;
    }

    public String getUsuarioImpresion() {
        return usuarioImpresion;
    }

    public void setUsuarioImpresion(String usuarioImpresion) {
        this.usuarioImpresion = usuarioImpresion;
    }

    public String getClaseDocReg() {
        return claseDocReg;
    }

    public void setClaseDocReg(String claseDocReg) {
        this.claseDocReg = claseDocReg;
    }

    public Date getFecDocReg() {
        return fecDocReg;
    }

    public void setFecDocReg(Date fecDocReg) {
        this.fecDocReg = fecDocReg;
    }

    public String getNumDocReg() {
        return numDocReg;
    }

    public void setNumDocReg(String numDocReg) {
        this.numDocReg = numDocReg;
    }

    public String getOfiDocReg() {
        return ofiDocReg;
    }

    public void setOfiDocReg(String ofiDocReg) {
        this.ofiDocReg = ofiDocReg;
    }
    
    public Long getTomo() {
        return tomo;
    }

    public void setTomo(Long tomo) {
        this.tomo  = tomo;
    }
    
    //HU-80 Comienzo.
    public Integer getTotalImpresion() {
        return totalImpresion;
    }


    public void setTotalImpresion(Integer totalImpresion) {
        this.totalImpresion = totalImpresion;
    }


    public boolean getReimpreso() {
        return reimpreso;
    }


    public void setReimpreso(boolean reimpreso) {
        this.reimpreso = reimpreso;
    }
    //HU-80 Fin.

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idLibroVarios != null ? idLibroVarios.hashCode() : 0);
        return hash;
    }
    
    

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof LibroVarios)) {
            return false;
        }
        LibroVarios other = (LibroVarios) object;
        if ((this.idLibroVarios == null && other.idLibroVarios != null) || (this.idLibroVarios != null && !this.idLibroVarios.equals(other.idLibroVarios))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.LibroVarios[ idLibroVarios=" + idLibroVarios + " ]";
    }
    
    //HU-80 Comienzo.
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
    //HU-80 Fin.
 }  
