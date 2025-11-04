/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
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
 *
 * @author ljreyes
 */
@Entity
@Table(name = "VINCULACION")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Vinculacion.findAll", query = "SELECT v FROM Vinculacion v")
    , @NamedQuery(name = "Vinculacion.findById", query = "SELECT v FROM Vinculacion v WHERE v.id = :id")
    , @NamedQuery(name = "Vinculacion.findByNut", query = "SELECT v FROM Vinculacion v WHERE v.NUT = :NUT")
    , @NamedQuery(name = "Vinculacion.findByEstado", query = "SELECT v FROM Vinculacion v WHERE v.idEstado.codigo = :codEstado")
    , @NamedQuery(name = "Vinculacion.findByEstados", query = "SELECT v FROM Vinculacion v WHERE v.idEstado.codigo IN (:codEstados)")
    , @NamedQuery(name = "Vinculacion.findByFecha", query = "SELECT v FROM Vinculacion v WHERE v.fechaCreacion BETWEEN :fechaCreacionInicio AND :fechaCreacionFin OR v.fechaActualizacion BETWEEN :fechaActualizacionInicio AND :fechaActualizacionFin")
})
public class Vinculacion implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "CIUDNuip")
    private long ciudNuip;
    
    @Basic(optional = false)
    @Column(name = "CIUDApellido1")
    private String ciudApellido1;
    
    @Column(name = "CIUDApellido2")
    private String ciudApellido2;
    
    @Basic(optional = false)
    @Column(name = "CIUDNombre1")
    private String ciudNombre1;
    
    @Column(name = "CIUDNombre2")
    private String ciudNombre2;
    
    @Column(name = "CIUDFechaNacimiento")
    @Temporal(TemporalType.DATE)
    private Date ciudFechaNacimiento;
    
    @Column(name = "CIUDSexo")
    private String ciudSexo;
    
    @Column(name = "CIUDPais")
    private Integer ciudPais;
    
    @Column(name = "CIUDDepartamento")
    private Short ciudDepartamento;
    
    @Column(name = "CIUDMunicipio")
    private Integer ciudMunicipio;
    
    @Column(name = "CIUDCorregimiento")
    private Integer ciudCorregimiento;
    
    @Column(name = "CIUDMunicipioExterior")
    private Integer ciudMunicipioExterior;
    
    @Basic(optional = false)
    @Column(name = "RCNSerial")
    private String rcnSerial;
    
    @Basic(optional = false)
    @Column(name = "RCNFechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date rcnFechaInscripcion;
    
    @Column(name = "RCNNIP")
    private String rcnNIP;
    
    @Basic(optional = false)
    @Column(name = "RCNApellido1")
    private String rcnApellido1;
    
    @Column(name = "RCNApellido2")
    private String rcnApellido2;
    
    @Basic(optional = false)
    @Column(name = "RCNNombre1")
    private String rcnNombre1;
    
    @Column(name = "RCNNombre2")
    private String rcnNombre2;
    
    @Column(name = "RCNSexo")
    private String rcnSexo;
    
    @Column(name = "RCNFechaNacimiento")
    @Temporal(TemporalType.DATE)
    private Date rcnFechaNacimiento;
    
    @Basic(optional = false)
    @Column(name = "NUT")
    private long NUT;
    
    @Column(name = "EstadoPeticionWS")
    private String estadoPeticionWS;
    
    @Column(name = "FechaVinculacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaVinculacion;
    
    @Basic(optional = false)
    @Column(name = "FechaCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    
    @Column(name = "FechaActualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;
    
    @JoinColumn(name = "IdOficina", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Oficina idOficina;
    
    @JoinColumn(name = "IdEstado", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private SgrCatalogo idEstado;
    
    @Basic(optional = false)
    private Long idUsuarioCreacion;

    public Vinculacion() {
    }

    public Vinculacion(Long id) {
        this.id = id;
    }

    public Vinculacion(long ciudNuip, String ciudApellido1, String ciudApellido2, String ciudNombre1, String ciudNombre2, Date ciudFechaNacimiento, String ciudSexo, Integer ciudPais, Short ciudDepartamento, Integer ciudMunicipio, Integer ciudCorregimiento, Integer ciudMunicipioExterior, String rcnSerial, Date rcnFechaInscripcion, String rcnNIP, String rcnApellido1, String rcnApellido2, String rcnNombre1, String rcnNombre2, String rcnSexo, Date rcnFechaNacimiento) {
        this.ciudNuip = ciudNuip;
        this.ciudApellido1 = ciudApellido1;
        this.ciudApellido2 = ciudApellido2;
        this.ciudNombre1 = ciudNombre1;
        this.ciudNombre2 = ciudNombre2;
        this.ciudFechaNacimiento = ciudFechaNacimiento;
        this.ciudSexo = ciudSexo;
        this.ciudPais = ciudPais;
        this.ciudDepartamento = ciudDepartamento;
        this.ciudMunicipio = ciudMunicipio;
        this.ciudCorregimiento = ciudCorregimiento;
        this.ciudMunicipioExterior = ciudMunicipioExterior;
        this.rcnSerial = rcnSerial;
        this.rcnFechaInscripcion = rcnFechaInscripcion;
        this.rcnNIP = rcnNIP;
        this.rcnApellido1 = rcnApellido1;
        this.rcnApellido2 = rcnApellido2;
        this.rcnNombre1 = rcnNombre1;
        this.rcnNombre2 = rcnNombre2;
        this.rcnSexo = rcnSexo;
        this.rcnFechaNacimiento = rcnFechaNacimiento;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getCiudNuip() {
        return ciudNuip;
    }

    public void setCiudNuip(long ciudNuip) {
        this.ciudNuip = ciudNuip;
    }

    public String getCiudApellido1() {
        return ciudApellido1;
    }

    public void setCiudApellido1(String ciudApellido1) {
        this.ciudApellido1 = ciudApellido1;
    }

    public String getCiudApellido2() {
        return ciudApellido2;
    }

    public void setCiudApellido2(String ciudApellido2) {
        this.ciudApellido2 = ciudApellido2;
    }

    public String getCiudNombre1() {
        return ciudNombre1;
    }

    public void setCiudNombre1(String ciudNombre1) {
        this.ciudNombre1 = ciudNombre1;
    }

    public String getCiudNombre2() {
        return ciudNombre2;
    }

    public void setCiudNombre2(String ciudNombre2) {
        this.ciudNombre2 = ciudNombre2;
    }

    public Date getCiudFechaNacimiento() {
        return ciudFechaNacimiento;
    }

    public void setCiudFechaNacimiento(Date ciudFechaNacimiento) {
        this.ciudFechaNacimiento = ciudFechaNacimiento;
    }

    public String getCiudSexo() {
        return ciudSexo;
    }

    public void setCiudSexo(String ciudSexo) {
        this.ciudSexo = ciudSexo;
    }

    public Integer getCiudPais() {
        return ciudPais;
    }

    public void setCiudPais(Integer ciudPais) {
        this.ciudPais = ciudPais;
    }

    public Short getCiudDepartamento() {
        return ciudDepartamento;
    }

    public void setCiudDepartamento(Short ciudDepartamento) {
        this.ciudDepartamento = ciudDepartamento;
    }

    public Integer getCiudMunicipio() {
        return ciudMunicipio;
    }

    public void setCiudMunicipio(Integer ciudMunicipio) {
        this.ciudMunicipio = ciudMunicipio;
    }

    public Integer getCiudCorregimiento() {
        return ciudCorregimiento;
    }

    public void setCiudCorregimiento(Integer ciudCorregimiento) {
        this.ciudCorregimiento = ciudCorregimiento;
    }

    public Integer getCiudMunicipioExterior() {
        return ciudMunicipioExterior;
    }

    public void setCiudMunicipioExterior(Integer ciudMunicipioExterior) {
        this.ciudMunicipioExterior = ciudMunicipioExterior;
    }

    public String getRcnSerial() {
        return rcnSerial;
    }

    public void setRcnSerial(String rcnSerial) {
        this.rcnSerial = rcnSerial;
    }

    public Date getRcnFechaInscripcion() {
        return rcnFechaInscripcion;
    }

    public void setRcnFechaInscripcion(Date rcnFechaInscripcion) {
        this.rcnFechaInscripcion = rcnFechaInscripcion;
    }

    public String getRcnNIP() {
        return rcnNIP;
    }

    public void setRcnNIP(String rcnNIP) {
        this.rcnNIP = rcnNIP;
    }

    public String getRcnApellido1() {
        return rcnApellido1;
    }

    public void setRcnApellido1(String rcnApellido1) {
        this.rcnApellido1 = rcnApellido1;
    }

    public String getRcnApellido2() {
        return rcnApellido2;
    }

    public void setRcnApellido2(String rcnApellido2) {
        this.rcnApellido2 = rcnApellido2;
    }

    public String getRcnNombre1() {
        return rcnNombre1;
    }

    public void setRcnNombre1(String rcnNombre1) {
        this.rcnNombre1 = rcnNombre1;
    }

    public String getRcnNombre2() {
        return rcnNombre2;
    }

    public void setRcnNombre2(String rcnNombre2) {
        this.rcnNombre2 = rcnNombre2;
    }

    public String getRcnSexo() {
        return rcnSexo;
    }

    public void setRcnSexo(String rcnSexo) {
        this.rcnSexo = rcnSexo;
    }

    public Date getRcnFechaNacimiento() {
        return rcnFechaNacimiento;
    }

    public void setRcnFechaNacimiento(Date rcnFechaNacimiento) {
        this.rcnFechaNacimiento = rcnFechaNacimiento;
    }

    public long getNUT() {
        return NUT;
    }

    public void setNUT(long NUT) {
        this.NUT = NUT;
    }

    public String getEstadoPeticionWS() {
        return estadoPeticionWS;
    }

    public void setEstadoPeticionWS(String estadoPeticionWS) {
        this.estadoPeticionWS = estadoPeticionWS;
    }

    public Date getFechaVinculacion() {
        return fechaVinculacion;
    }

    public void setFechaVinculacion(Date fechaVinculacion) {
        this.fechaVinculacion = fechaVinculacion;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Long getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(Long idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
    
    public Oficina getIdOficina() {
        return idOficina;
    }
    
    public void setIdOficina(Oficina idOficina) {
        this.idOficina = idOficina;
    }
    
    public SgrCatalogo getIdEstado() {
        return idEstado;
    }
    
    public void setIdEstado(SgrCatalogo idEstado) {
        this.idEstado = idEstado;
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
        if (!(object instanceof Vinculacion)) {
            return false;
        }
        Vinculacion other = (Vinculacion) object;
        return !((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Vinculacion[ id=" + id + " ]";
    }
    
}
