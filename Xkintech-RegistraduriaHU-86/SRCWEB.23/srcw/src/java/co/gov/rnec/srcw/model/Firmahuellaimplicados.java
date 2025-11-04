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
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author CamiloR
 */
@Entity
@Table(name = "firmaHuellaImplicados")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Firmahuellaimplicados.findAll", query = "SELECT f FROM Firmahuellaimplicados f"),
    @NamedQuery(name = "Firmahuellaimplicados.findByIdfirmaHuellaImplicados", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.idfirmaHuellaImplicados = :idfirmaHuellaImplicados"),
    @NamedQuery(name = "Firmahuellaimplicados.findByClaseDocumento", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.claseDocumento = :claseDocumento"),
    @NamedQuery(name = "Firmahuellaimplicados.findByDocumentoIdentidad", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.documentoIdentidad = :documentoIdentidad"),
    @NamedQuery(name = "Firmahuellaimplicados.findByPrimerNombre", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.primerNombre = :primerNombre"),
    @NamedQuery(name = "Firmahuellaimplicados.findBySegundoNombre", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.segundoNombre = :segundoNombre"),
    @NamedQuery(name = "Firmahuellaimplicados.findByPrimerApellido", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.primerApellido = :primerApellido"),
    @NamedQuery(name = "Firmahuellaimplicados.findBySegundoApellido", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.segundoApellido = :segundoApellido"),
    @NamedQuery(name = "Firmahuellaimplicados.findByFechaYhoraCreacion", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.fechaYhoraCreacion = :fechaYhoraCreacion"),
    @NamedQuery(name = "Firmahuellaimplicados.findByFirmaHuellaClaseDocNumeroIdentificaionNoVacia", query = "SELECT f FROM Firmahuellaimplicados f WHERE  f.documentoIdentidad = :documentoIdentidad AND f.claseDocumento IS NOT NULL"),
    @NamedQuery(name = "Firmahuellaimplicados.findByAutorLogueado", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.autorLogueado = :autorLogueado"),
    @NamedQuery(name = "Firmahuellaimplicados.findByHuellaImagen", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.huellaImagen = :huellaImagen"),
    @NamedQuery(name = "Firmahuellaimplicados.findByFirmaImagen", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.firmaImagen = :firmaImagen"),

    @NamedQuery(name = "Firmahuellaimplicados.findByImplicadoRcx", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.claseDocumento = :claseDoc AND f.documentoIdentidad = :numDoc AND f.tipoRcx = :tipoRcx AND f.idRcx = :idRcx"),
    @NamedQuery(name = "Firmahuellaimplicados.findByImplicadoRcxDocumento",
            query = "SELECT f FROM Firmahuellaimplicados f WHERE f.claseDocumento = :claseDoc AND f.documentoIdentidad = :numDoc AND f.tipoRcx = :tipoRcx AND f.idRcx = :idRcx AND f.tipoImplicado=:tipoImplicado"),
    @NamedQuery(name = "Firmahuellaimplicados.findByImplicadoRcx_2",
            query = "SELECT f FROM Firmahuellaimplicados f WHERE f.tipoRcx = :tipoRcx AND f.idRcx = :idRcx AND f.tipoImplicado=:tipoImplicado"),
    @NamedQuery(name = "Firmahuellaimplicados.findByFirmanteRuego",
            query = "SELECT f FROM Firmahuellaimplicados f WHERE f.tipoImplicado=:tipoImplicado AND f.tipoRcx=:tipoRcx AND f.idRcx=:idRcx"),

    @NamedQuery(name = "Firmahuellaimplicados.findByTipoImplicadoRcx", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.claseDocumento = :claseDoc AND f.documentoIdentidad = :numDoc AND f.tipoRcx = :tipoRcx AND f.idRcx = :idRcx AND f.tipoImplicado = :implicado ORDER BY f.idfirmaHuellaImplicados DESC"),
    @NamedQuery(name = "Firmahuellaimplicados.findByImplicadoRuego", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.tipoRcx = :tipoRcx AND f.idRcx = :idRcx AND f.tipoImplicado = 'FR'"),
    @NamedQuery(name = "Firmahuellaimplicados.findByIdTipoRcx", query = "SELECT f FROM Firmahuellaimplicados f WHERE f.idRcx = :idRcx and f.tipoRcx = :tipoRcx and f.tipoImplicado = :tipoImplicado"),
    @NamedQuery(name = "Firmahuellaimplicados.delete", query = "DELETE FROM Firmahuellaimplicados f WHERE f.idRcx=:idrcx AND f.tipoRcx=:tipoRcx AND f.tipoImplicado='FR'")
})

public class Firmahuellaimplicados implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idfirmaHuellaImplicados")
    private Integer idfirmaHuellaImplicados;
    @Column(name = "claseDocumento")
    private String claseDocumento;
    @Column(name = "documentoIdentidad")
    private String documentoIdentidad;
    @Column(name = "primerNombre")
    private String primerNombre;
    @Column(name = "segundoNombre")
    private String segundoNombre;
    @Column(name = "primerApellido")
    private String primerApellido;
    @Column(name = "segundoApellido")
    private String segundoApellido;
    @Column(name = "fechaYhoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYhoraCreacion;
    @Column(name = "autorLogueado")
    private String autorLogueado;
    @Column(name = "huellaImagen")
    private Integer huellaImagen;
    @Column(name = "dificultadHuella")
    private String dificultadHuella;
    @Column(name = "huellaImagenIzq")
    private Integer huellaImagenIzq;
    @Column(name = "dificultadHuellaIzq")
    private String dificultadHuellaIzq;
    @Column(name = "firmaImagen")
    private Integer firmaImagen;
    @Column(name = "dificultadFirma")
    private String dificultadFirma;
    @Column(name = "plantarImagen")
    private Integer plantarImagen;
    @Column(name = "dificultadPlantar")
    private String dificultadPlantar;
    @Column(name = "firmaRuego")
    private Boolean firmaRuego;
    @Column(name = "tipoRcx")
    private String tipoRcx;
    @Column(name = "idRcx")
    private Integer idRcx;
    @Column(name = "tipoImplicado")
    private String tipoImplicado;
    @Column(name = "domicilio")
    private String domicilio;
    /**
     * Concatenación de las observaciones de las imposibilidades
     */
    @Transient
    private String comentarios;

    public Firmahuellaimplicados() {
    }

    public Firmahuellaimplicados(Integer idfirmaHuellaImplicados) {
        this.idfirmaHuellaImplicados = idfirmaHuellaImplicados;
    }

    public Integer getIdfirmaHuellaImplicados() {
        return idfirmaHuellaImplicados;
    }

    public void setIdfirmaHuellaImplicados(Integer idfirmaHuellaImplicados) {
        this.idfirmaHuellaImplicados = idfirmaHuellaImplicados;
    }

    public String getClaseDocumento() {
        return claseDocumento;
    }

    public void setClaseDocumento(String claseDocumento) {
        this.claseDocumento = claseDocumento;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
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

    public Date getFechaYhoraCreacion() {
        return fechaYhoraCreacion;
    }

    public void setFechaYhoraCreacion(Date fechaYhoraCreacion) {
        this.fechaYhoraCreacion = fechaYhoraCreacion;
    }

    public String getAutorLogueado() {
        return autorLogueado;
    }

    public void setAutorLogueado(String autorLogueado) {
        this.autorLogueado = autorLogueado;
    }

    public Integer getHuellaImagen() {
        return huellaImagen;
    }

    public void setHuellaImagen(Integer huellaImagen) {
        this.huellaImagen = huellaImagen;
    }

    public Integer getFirmaImagen() {
        return firmaImagen;
    }

    public void setFirmaImagen(Integer firmaImagen) {
        this.firmaImagen = firmaImagen;
    }

    public Integer getPlantarImagen() {
        return plantarImagen;
    }

    public void setPlantarImagen(Integer plantarImagen) {
        this.plantarImagen = plantarImagen;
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

    public String getDificultadHuella() {
        return dificultadHuella;
    }

    public void setDificultadHuella(String dificultadHuella) {
        this.dificultadHuella = dificultadHuella;
    }

    public Integer getHuellaImagenIzq() {
        return huellaImagenIzq;
    }

    public void setHuellaImagenIzq(Integer huellaImagenIzq) {
        this.huellaImagenIzq = huellaImagenIzq;
    }

    public String getDificultadHuellaIzq() {
        return dificultadHuellaIzq;
    }

    public void setDificultadHuellaIzq(String dificultadHuellaIzq) {
        this.dificultadHuellaIzq = dificultadHuellaIzq;
    }

    public String getDificultadFirma() {
        return dificultadFirma;
    }

    public void setDificultadFirma(String dificultadFirma) {
        this.dificultadFirma = dificultadFirma;
    }

    public String getDificultadPlantar() {
        return dificultadPlantar;
    }

    public void setDificultadPlantar(String dificultadPlantar) {
        this.dificultadPlantar = dificultadPlantar;
    }

    public Boolean getFirmaRuego() {
        return firmaRuego;
    }

    public void setFirmaRuego(Boolean firmaRuego) {
        this.firmaRuego = firmaRuego;
    }

    public String getTipoImplicado() {
        return tipoImplicado;
    }

    public void setTipoImplicado(String tipoImplicado) {
        this.tipoImplicado = tipoImplicado;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getComentarios() {
        cargarComentarios();
        return comentarios;
    }

    private void cargarComentarios() {
        String diHuella = dificultadHuella != null && !dificultadHuella.isEmpty() ? "<b>Dificultad Huella:</b> " + dificultadHuella + ". " : "";
        String diHuellaIzq = dificultadHuellaIzq != null && !dificultadHuellaIzq.isEmpty() ? "<b>Dificultad Huella Izq:</b> " + dificultadHuellaIzq + ". " : "";
        String diFirma = dificultadFirma != null && !dificultadFirma.isEmpty() ? "<b>Dificultad Firma:</b> " + dificultadFirma + ". " : "";
        String diPlantar = dificultadPlantar != null && !dificultadPlantar.isEmpty() ? "<b>Dificultad Plantar:</b> " + dificultadPlantar + ". " : "";
        comentarios = diHuella + diHuellaIzq + diFirma + diPlantar;
        comentarios = comentarios != null ? comentarios.trim() : "";
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idfirmaHuellaImplicados != null ? idfirmaHuellaImplicados.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Firmahuellaimplicados)) {
            return false;
        }
        Firmahuellaimplicados other = (Firmahuellaimplicados) object;
        if ((this.idfirmaHuellaImplicados == null && other.idfirmaHuellaImplicados != null) || (this.idfirmaHuellaImplicados != null && !this.idfirmaHuellaImplicados.equals(other.idfirmaHuellaImplicados))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Firmahuellaimplicados[ idfirmaHuellaImplicados=" + idfirmaHuellaImplicados + " ]";
    }

}
