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
 * @author CamiloR
 */
@Entity
@Table(name = "firmaHuellaDigital")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Firmahuelladigital.findAll", query = "SELECT f FROM Firmahuelladigital f"),
    @NamedQuery(name = "Firmahuelladigital.findByIdfirmaHuellaDigital", query = "SELECT f FROM Firmahuelladigital f WHERE f.idfirmaHuellaDigital = :idfirmaHuellaDigital"),
    @NamedQuery(name = "Firmahuelladigital.findByNumeroIdentificacion", query = "SELECT f FROM Firmahuelladigital f WHERE f.numeroIdentificacion = :numeroIdentificacion"),
    @NamedQuery(name = "Firmahuelladigital.findByCodOficina", query = "SELECT f FROM Firmahuelladigital f WHERE f.codOficina.codOficina = :codOficina"),
    @NamedQuery(name = "Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia", query = "SELECT f FROM Firmahuelladigital f WHERE f.codOficina.codOficina = :codOficina AND f.firmaActiva = :firmaActiva AND f.fechaHoraFinal IS NULL"),
    @NamedQuery(name = "Firmahuelladigital.findByNumIdentificacionAndFirmaActAndFechaFinVacia", query = "SELECT f FROM Firmahuelladigital f WHERE f.numeroIdentificacion = :numeroIdentificacion AND f.firmaActiva = :firmaActiva AND f.fechaHoraFinal IS NULL"),
    @NamedQuery(name = "Firmahuelladigital.findByNumIdentificacionAndFechaHoraFinNotNull", query = "SELECT f FROM Firmahuelladigital f WHERE f.numeroIdentificacion = :numeroIdentificacion AND f.fechaHoraFinal IS NOT NULL ORDER BY f.fechaHoraCreacion DESC"),
    @NamedQuery(name = "Firmahuelladigital.findByPrimerNombre", query = "SELECT f FROM Firmahuelladigital f WHERE f.primerNombre = :primerNombre"),
    @NamedQuery(name = "Firmahuelladigital.findBySegundoNombre", query = "SELECT f FROM Firmahuelladigital f WHERE f.segundoNombre = :segundoNombre"),
    @NamedQuery(name = "Firmahuelladigital.findByPrimerApellido", query = "SELECT f FROM Firmahuelladigital f WHERE f.primerApellido = :primerApellido"),
    @NamedQuery(name = "Firmahuelladigital.findBySegundoApellido", query = "SELECT f FROM Firmahuelladigital f WHERE f.segundoApellido = :segundoApellido"),
    @NamedQuery(name = "Firmahuelladigital.findByFirmaActiva", query = "SELECT f FROM Firmahuelladigital f WHERE f.firmaActiva = :firmaActiva"),
    @NamedQuery(name = "Firmahuelladigital.findByfechaHoraCreacion", query = "SELECT f FROM Firmahuelladigital f WHERE f.fechaHoraCreacion = :fechaHoraCreacion"),
    @NamedQuery(name = "Firmahuelladigital.findByfechaHoraFinal", query = "SELECT f FROM Firmahuelladigital f WHERE f.fechaHoraFinal = :fechaHoraFinal"),
    @NamedQuery(name = "Firmahuelladigital.findByActivaCodOficina", query = "SELECT f FROM Firmahuelladigital f WHERE f.firmaActiva = 'SI' AND f.codOficina.codOficina = :codOficina"),
    @NamedQuery(name = "Firmahuelladigital.findByNumIdentificacionOficina", query = "SELECT f FROM Firmahuelladigital f WHERE f.numeroIdentificacion = :numeroIdentificacion  AND f.codOficina.codOficina = :codOficina"),
    
        })
public class Firmahuelladigital implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idfirmaHuellaDigital")
    private Integer idfirmaHuellaDigital;
    @Column(name = "claseDocumento")
    private String claseDocumento;
    @Column(name = "numeroIdentificacion")
    private String numeroIdentificacion;
    @Column(name = "primerNombre")
    private String primerNombre;
    @Column(name = "segundoNombre")
    private String segundoNombre;
    @Column(name = "primerApellido")
    private String primerApellido;
    @Column(name = "segundoApellido")
    private String segundoApellido;
    @Column(name = "cargo")
    private String cargo;
    @Column(name = "firmaActiva")
    private String firmaActiva;
    @Column(name = "fechaHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraCreacion;
    @Column(name = "fechaHoraFinal")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraFinal;
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina codOficina;
    @Column(name = "idCapturaFirma")
    private Integer idCapturaFirma;
    @Column(name = "idCapturaHuella")
    private Integer idCapturaHuella;

    public Firmahuelladigital() {
    }

    public Firmahuelladigital(Integer idfirmaHuellaDigital) {
        this.idfirmaHuellaDigital = idfirmaHuellaDigital;
    }

    public Integer getIdfirmaHuellaDigital() {
        return idfirmaHuellaDigital;
    }

    public void setIdfirmaHuellaDigital(Integer idfirmaHuellaDigital) {
        this.idfirmaHuellaDigital = idfirmaHuellaDigital;
    }

    public String getClaseDocumento() {
        return claseDocumento;
    }

    public void setClaseDocumento(String claseDocumento) {
        this.claseDocumento = claseDocumento;
    }

    public String getNumeroIdentificacion() {
        return numeroIdentificacion;
    }

    public void setNumeroIdentificacion(String numeroIdentificacion) {
        this.numeroIdentificacion = numeroIdentificacion;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getFirmaActiva() {
        return firmaActiva;
    }

    public void setFirmaActiva(String firmaActiva) {
        this.firmaActiva = firmaActiva;
    }

    public Date getFechaHoraFinal() {
        return fechaHoraFinal;
    }

    public void setFechaHoraFinal(Date fechaHoraFinal) {
        this.fechaHoraFinal = fechaHoraFinal;
    }

    public Date getFechaHoraCreacion() {
        return fechaHoraCreacion;
    }

    public void setFechaHoraCreacion(Date fechaHoraCreacion) {
        this.fechaHoraCreacion = fechaHoraCreacion;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public Integer getIdCapturaFirma() {
        return idCapturaFirma;
    }

    public void setIdCapturaFirma(Integer idCapturaFirma) {
        this.idCapturaFirma = idCapturaFirma;
    }

    public Integer getIdCapturaHuella() {
        return idCapturaHuella;
    }

    public void setIdCapturaHuella(Integer idCapturaHuella) {
        this.idCapturaHuella = idCapturaHuella;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idfirmaHuellaDigital != null ? idfirmaHuellaDigital.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Firmahuelladigital)) {
            return false;
        }
        Firmahuelladigital other = (Firmahuelladigital) object;
        if ((this.idfirmaHuellaDigital == null && other.idfirmaHuellaDigital != null) || (this.idfirmaHuellaDigital != null && !this.idfirmaHuellaDigital.equals(other.idfirmaHuellaDigital))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Firmahuelladigital[ idfirmaHuellaDigital=" + idfirmaHuellaDigital + " ]";
    }

}
