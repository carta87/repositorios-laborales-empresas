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
 * Modelo de tabla actaComplementaria
 *
 * @author Camilo
 *
 * Modificado: para incluir los métodos de escritura y lectura de la nueva
 * columna idRCN
 *
 * Leonardo Herrera Rojas - 27-01-2017
 */
@Entity
@Table(name = "actaComplementaria")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Actacomplementaria.findAll", query = "SELECT a FROM Actacomplementaria a"),
    @NamedQuery(name = "Actacomplementaria.findById", query = "SELECT a FROM Actacomplementaria a WHERE a.id = :id"),
    @NamedQuery(name = "Actacomplementaria.findByIdRCN", query = "SELECT a FROM Actacomplementaria a WHERE a.idRCN = :idRCN"),
    @NamedQuery(name = "Actacomplementaria.findBySerial", query = "SELECT a FROM Actacomplementaria a WHERE a.serial = :serial"),
    @NamedQuery(name = "Actacomplementaria.findByFechaInsc", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaInsc = :fechaInsc"),
    @NamedQuery(name = "Actacomplementaria.findBySerial_FechaInsc", query = "SELECT a FROM Actacomplementaria a WHERE a.serial = :serial AND a.fechaInsc = :fechaInsc"),
    @NamedQuery(name = "Actacomplementaria.findByTipoDeclarante", query = "SELECT a FROM Actacomplementaria a WHERE a.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "Actacomplementaria.findByCiudadDeclarante", query = "SELECT a FROM Actacomplementaria a WHERE a.ciudadDeclarante = :ciudadDeclarante"),
    @NamedQuery(name = "Actacomplementaria.findByDireccionDeclarante", query = "SELECT a FROM Actacomplementaria a WHERE a.direccionDeclarante = :direccionDeclarante"),
    @NamedQuery(name = "Actacomplementaria.findByTelefonoDeclarante", query = "SELECT a FROM Actacomplementaria a WHERE a.telefonoDeclarante = :telefonoDeclarante"),
    @NamedQuery(name = "Actacomplementaria.findByPrimerNombrePresunto", query = "SELECT a FROM Actacomplementaria a WHERE a.primerNombrePresunto = :primerNombrePresunto"),
    @NamedQuery(name = "Actacomplementaria.findBySegundoNombrePresunto", query = "SELECT a FROM Actacomplementaria a WHERE a.segundoNombrePresunto = :segundoNombrePresunto"),
    @NamedQuery(name = "Actacomplementaria.findByPrimerApellidoPresunto", query = "SELECT a FROM Actacomplementaria a WHERE a.primerApellidoPresunto = :primerApellidoPresunto"),
    @NamedQuery(name = "Actacomplementaria.findBySegundoApellidoPresunto", query = "SELECT a FROM Actacomplementaria a WHERE a.segundoApellidoPresunto = :segundoApellidoPresunto"),
    @NamedQuery(name = "Actacomplementaria.findByVecinoDe", query = "SELECT a FROM Actacomplementaria a WHERE a.vecinoDe = :vecinoDe"),
    @NamedQuery(name = "Actacomplementaria.findByResidenteEn", query = "SELECT a FROM Actacomplementaria a WHERE a.residenteEn = :residenteEn"),
    @NamedQuery(name = "Actacomplementaria.findByProfesionPresunto", query = "SELECT a FROM Actacomplementaria a WHERE a.profesionPresunto = :profesionPresunto"),
    @NamedQuery(name = "Actacomplementaria.findByHechos", query = "SELECT a FROM Actacomplementaria a WHERE a.hechos = :hechos"),
    @NamedQuery(name = "Actacomplementaria.findByFechaHoraDenuncia", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaHoraDenuncia = :fechaHoraDenuncia"),
    @NamedQuery(name = "Actacomplementaria.findByNombreFuncionario", query = "SELECT a FROM Actacomplementaria a WHERE a.nombreFuncionario = :nombreFuncionario"),
    @NamedQuery(name = "Actacomplementaria.findByFechaFirmaActa", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaFirmaActa = :fechaFirmaActa"),
    @NamedQuery(name = "Actacomplementaria.findByFechaHoraComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaHoraComparecio = :fechaHoraComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByClaseDocComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.claseDocComparecio = :claseDocComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByNumeroDocComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.numeroDocComparecio = :numeroDocComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByPrimerNombreComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.primerNombreComparecio = :primerNombreComparecio"),
    @NamedQuery(name = "Actacomplementaria.findBySegundoNombreComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.segundoNombreComparecio = :segundoNombreComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByPrimerApellidoComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.primerApellidoComparecio = :primerApellidoComparecio"),
    @NamedQuery(name = "Actacomplementaria.findBySegundoApellidoComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.segundoApellidoComparecio = :segundoApellidoComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByDeclaracion", query = "SELECT a FROM Actacomplementaria a WHERE a.declaracion = :declaracion"),
    @NamedQuery(name = "Actacomplementaria.findByAceptacionPaternidad", query = "SELECT a FROM Actacomplementaria a WHERE a.aceptacionPaternidad = :aceptacionPaternidad"),
    @NamedQuery(name = "Actacomplementaria.findByFechaFirmaActaComparecio", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaFirmaActaComparecio = :fechaFirmaActaComparecio"),
    @NamedQuery(name = "Actacomplementaria.findByFechaHoraGrabacion", query = "SELECT a FROM Actacomplementaria a WHERE a.fechaHoraGrabacion = :fechaHoraGrabacion"),
    @NamedQuery(name = "Actacomplementaria.findByUsuario", query = "SELECT a FROM Actacomplementaria a WHERE a.usuario = :usuario")})
public class Actacomplementaria implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    /**
     * Id del registro civil de nacimiento
     */
    @Column(name = "idRCN")
    private Integer idRCN;
    @Column(name = "serial")
    private String serial;
    @Column(name = "fechaInsc")
    @Temporal(TemporalType.DATE)
    private Date fechaInsc;
    @Column(name = "tipoDeclarante")
    private String tipoDeclarante;
    @Column(name = "ciudadDeclarante")
    private String ciudadDeclarante;
    @Column(name = "direccionDeclarante")
    private String direccionDeclarante;
    @Column(name = "telefonoDeclarante")
    private String telefonoDeclarante;
    @Column(name = "primerNombrePresunto")
    private String primerNombrePresunto;
    @Column(name = "segundoNombrePresunto")
    private String segundoNombrePresunto;
    @Column(name = "primerApellidoPresunto")
    private String primerApellidoPresunto;
    @Column(name = "segundoApellidoPresunto")
    private String segundoApellidoPresunto;
    @Column(name = "vecinoDe")
    private String vecinoDe;
    @Column(name = "residenteEn")
    private String residenteEn;
    @Column(name = "profesionPresunto")
    private String profesionPresunto;
    @Column(name = "hechos")
    private String hechos;
    @Column(name = "fechaHoraDenuncia")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraDenuncia;
    @Column(name = "nombreFuncionario")
    private String nombreFuncionario;
    @Column(name = "fechaFirmaActa")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaFirmaActa;
    @Column(name = "fechaHoraComparecio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraComparecio;
    @Column(name = "claseDocComparecio")
    private String claseDocComparecio;
    @Column(name = "numeroDocComparecio")
    private String numeroDocComparecio;
    @Column(name = "lugarDocComparecio")
    private String lugarDocComparecio;
    @Column(name = "primerNombreComparecio")
    private String primerNombreComparecio;
    @Column(name = "segundoNombreComparecio")
    private String segundoNombreComparecio;
    @Column(name = "primerApellidoComparecio")
    private String primerApellidoComparecio;
    @Column(name = "segundoApellidoComparecio")
    private String segundoApellidoComparecio;
    @Column(name = "declaracion")
    private String declaracion;
    @Column(name = "aceptacionPaternidad")
    private Character aceptacionPaternidad;
    @Column(name = "fechaFirmaActaComparecio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaFirmaActaComparecio;
    @Basic(optional = false)
    @Column(name = "fechaHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraGrabacion;
    @Basic(optional = false)
    @Column(name = "usuario")
    private String usuario;

    public Actacomplementaria() {
    }

    public Actacomplementaria(Integer id) {
        this.id = id;
    }

    public Actacomplementaria(Integer id, Date fechaHoraGrabacion, String usuario) {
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

    public Integer getIdRCN() {
        return idRCN;
    }

    public void setIdRCN(Integer idRCN) {
        this.idRCN = idRCN;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInsc() {
        return fechaInsc;
    }

    public void setFechaInsc(Date fechaInsc) {
        this.fechaInsc = fechaInsc;
    }

    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

    public String getCiudadDeclarante() {
        return ciudadDeclarante;
    }

    public void setCiudadDeclarante(String ciudadDeclarante) {
        this.ciudadDeclarante = ciudadDeclarante;
    }

    public String getDireccionDeclarante() {
        return direccionDeclarante;
    }

    public void setDireccionDeclarante(String direccionDeclarante) {
        this.direccionDeclarante = direccionDeclarante;
    }

    public String getTelefonoDeclarante() {
        return telefonoDeclarante;
    }

    public void setTelefonoDeclarante(String telefonoDeclarante) {
        this.telefonoDeclarante = telefonoDeclarante;
    }

    public String getPrimerNombrePresunto() {
        return primerNombrePresunto;
    }

    public void setPrimerNombrePresunto(String primerNombrePresunto) {
        this.primerNombrePresunto = primerNombrePresunto;
    }

    public String getSegundoNombrePresunto() {
        return segundoNombrePresunto;
    }

    public void setSegundoNombrePresunto(String segundoNombrePresunto) {
        this.segundoNombrePresunto = segundoNombrePresunto;
    }

    public String getPrimerApellidoPresunto() {
        return primerApellidoPresunto;
    }

    public void setPrimerApellidoPresunto(String primerApellidoPresunto) {
        this.primerApellidoPresunto = primerApellidoPresunto;
    }

    public String getSegundoApellidoPresunto() {
        return segundoApellidoPresunto;
    }

    public void setSegundoApellidoPresunto(String segundoApellidoPresunto) {
        this.segundoApellidoPresunto = segundoApellidoPresunto;
    }

    public String getVecinoDe() {
        return vecinoDe;
    }

    public void setVecinoDe(String vecinoDe) {
        this.vecinoDe = vecinoDe;
    }

    public String getResidenteEn() {
        return residenteEn;
    }

    public void setResidenteEn(String residenteEn) {
        this.residenteEn = residenteEn;
    }

    public String getProfesionPresunto() {
        return profesionPresunto;
    }

    public void setProfesionPresunto(String profesionPresunto) {
        this.profesionPresunto = profesionPresunto;
    }

    public String getHechos() {
        return hechos;
    }

    public void setHechos(String hechos) {
        this.hechos = hechos;
    }

    public String getNombreFuncionario() {
        return nombreFuncionario;
    }

    public void setNombreFuncionario(String nombreFuncionario) {
        this.nombreFuncionario = nombreFuncionario;
    }

    public Date getFechaHoraDenuncia() {
        return fechaHoraDenuncia;
    }

    public void setFechaHoraDenuncia(Date fechaHoraDenuncia) {
        this.fechaHoraDenuncia = fechaHoraDenuncia;
    }

    public Date getFechaFirmaActa() {
        return fechaFirmaActa;
    }

    public void setFechaFirmaActa(Date fechaFirmaActa) {
        this.fechaFirmaActa = fechaFirmaActa;
    }

    public Date getFechaHoraComparecio() {
        return fechaHoraComparecio;
    }

    public void setFechaHoraComparecio(Date fechaHoraComparecio) {
        this.fechaHoraComparecio = fechaHoraComparecio;
    }

    public String getClaseDocComparecio() {
        return claseDocComparecio;
    }

    public void setClaseDocComparecio(String claseDocComparecio) {
        this.claseDocComparecio = claseDocComparecio;
    }

    public String getNumeroDocComparecio() {
        return numeroDocComparecio;
    }

    public void setNumeroDocComparecio(String numeroDocComparecio) {
        this.numeroDocComparecio = numeroDocComparecio;
    }

    public String getLugarDocComparecio() {
        return lugarDocComparecio;
    }

    public void setLugarDocComparecio(String lugarDocComparecio) {
        this.lugarDocComparecio = lugarDocComparecio;
    }

    public String getPrimerNombreComparecio() {
        return primerNombreComparecio;
    }

    public void setPrimerNombreComparecio(String primerNombreComparecio) {
        this.primerNombreComparecio = primerNombreComparecio;
    }

    public String getSegundoNombreComparecio() {
        return segundoNombreComparecio;
    }

    public void setSegundoNombreComparecio(String segundoNombreComparecio) {
        this.segundoNombreComparecio = segundoNombreComparecio;
    }

    public String getPrimerApellidoComparecio() {
        return primerApellidoComparecio;
    }

    public void setPrimerApellidoComparecio(String primerApellidoComparecio) {
        this.primerApellidoComparecio = primerApellidoComparecio;
    }

    public String getSegundoApellidoComparecio() {
        return segundoApellidoComparecio;
    }

    public void setSegundoApellidoComparecio(String segundoApellidoComparecio) {
        this.segundoApellidoComparecio = segundoApellidoComparecio;
    }

    public String getDeclaracion() {
        return declaracion;
    }

    public void setDeclaracion(String declaracion) {
        this.declaracion = declaracion;
    }

    public Character getAceptacionPaternidad() {
        return aceptacionPaternidad;
    }

    public void setAceptacionPaternidad(Character aceptacionPaternidad) {
        this.aceptacionPaternidad = aceptacionPaternidad;
    }

    public Date getFechaFirmaActaComparecio() {
        return fechaFirmaActaComparecio;
    }

    public void setFechaFirmaActaComparecio(Date fechaFirmaActaComparecio) {
        this.fechaFirmaActaComparecio = fechaFirmaActaComparecio;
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
        if (!(object instanceof Actacomplementaria)) {
            return false;
        }
        Actacomplementaria other = (Actacomplementaria) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Actacomplementaria[ id=" + id + " ]";
    }

}
