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
 *
 * @author CamiloR
 */
@Entity
@Table(name = "capturaFirmaHuellaDigital")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Capturafirmahuelladigital.findAll", query = "SELECT c FROM Capturafirmahuelladigital c"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.idImagenFirmaHuellaDigital = :idImagenFirmaHuellaDigital "),
    @NamedQuery(name = "Capturafirmahuelladigital.findByNumeroIdentificacionTipoIdenti", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.numeroIdentificacion = :numeroIdentificacion AND c.tipoImagen = :tipoImagen AND c.tipoIdentificacion IN :tipoIdentificacion ORDER BY c.fechaCarga DESC"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByIdentificacionImagen", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.numeroIdentificacion = :numeroIdentificacion AND c.tipoImagen = :tipoImagen AND c.tipoIdentificacion = :tipoIdentificacion ORDER BY c.fechaCarga DESC"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByNumeroIdentificacion", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.numeroIdentificacion = :numeroIdentificacion AND c.tipoImagen = :tipoImagen AND c.tipoIdentificacion = :tipoIdentificacion ORDER BY c.fechaCarga DESC"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByNombreArchivo", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.nombreArchivo = :nombreArchivo"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByPosicionInicial", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.posicionInicial = :posicionInicial"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByLongitud", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.longitud = :longitud"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByPosicionInicialyLongitudCargaImagen", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.posicionInicial = :posicionInicial AND c.longitud = :longitud"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByTipoIdentificacion", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.tipoIdentificacion = :tipoIdentificacion"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByTipoImagen", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.tipoImagen = :tipoImagen"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByFechaCarga", query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.fechaCarga = :fechaCarga"),
    @NamedQuery(name = "Capturafirmahuelladigital.findByNumeroIdentificacionImagenesSinVincular",
            query = "SELECT c FROM Capturafirmahuelladigital c WHERE c.oficina.codOficina = :oficina AND c.fechaVinculacion IS NULL AND c.fechaCarga BETWEEN :fechaCargaInicio  AND :fechaCargaFinal ORDER BY idImagenFirmaHuellaDigital DESC")
})

public class Capturafirmahuelladigital implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idImagenFirmaHuellaDigital")
    private Integer idImagenFirmaHuellaDigital;
    @Column(name = "numeroIdentificacion")
    private String numeroIdentificacion;
    @Column(name = "tipoIdentificacion")
    private String tipoIdentificacion;
    @Column(name = "tipoImagen")
    private String tipoImagen;
    @Column(name = "nombreArchivo")
    private String nombreArchivo;
    @Column(name = "posicionInicial")
    private String posicionInicial;
    @Column(name = "longitud")
    private String longitud;

    @Column(name = "fechaCarga")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCarga;

    @JoinColumn(name = "oficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.LAZY)
    private Oficina oficina;

    @JoinColumn(name = "implicado", referencedColumnName = "codImplicados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Implicados implicado;

    @Column(name = "dedo")
    private Integer dedo;

    @Column(name = "grupo")
    private Integer grupo;

    @Column(name = "fechaVinculacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaVinculacion;
    
    @Column(name = "imagen")
    private byte[] imagen;

    public Capturafirmahuelladigital() {
    }

    public Capturafirmahuelladigital(Integer idImagenFirmaHuellaDigital) {
        this.idImagenFirmaHuellaDigital = idImagenFirmaHuellaDigital;
    }

    public Integer getIdImagenFirmaHuellaDigital() {
        return idImagenFirmaHuellaDigital;
    }

    public void setIdImagenFirmaHuellaDigital(Integer idImagenFirmaHuellaDigital) {
        this.idImagenFirmaHuellaDigital = idImagenFirmaHuellaDigital;
    }

    public String getNumeroIdentificacion() {
        return numeroIdentificacion;
    }

    public void setNumeroIdentificacion(String numeroIdentificacion) {
        this.numeroIdentificacion = numeroIdentificacion;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getPosicionInicial() {
        return posicionInicial;
    }

    public void setPosicionInicial(String posicionInicial) {
        this.posicionInicial = posicionInicial;
    }

    public String getLongitud() {
        return longitud;
    }

    public void setLongitud(String longitud) {
        this.longitud = longitud;
    }

    public String getTipoIdentificacion() {
        return tipoIdentificacion;
    }

    public void setTipoIdentificacion(String tipoIdentificacion) {
        this.tipoIdentificacion = tipoIdentificacion;
    }

    public String getTipoImagen() {
        return tipoImagen;
    }

    public void setTipoImagen(String tipoImagen) {
        this.tipoImagen = tipoImagen;
    }

    public Date getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(Date fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public Implicados getImplicado() {
        return implicado;
    }

    public void setImplicado(Implicados implicado) {
        this.implicado = implicado;
    }

    public Integer getDedo() {
        return dedo;
    }

    public void setDedo(Integer dedo) {
        this.dedo = dedo;
    }

    public Integer getGrupo() {
        return grupo;
    }

    public void setGrupo(Integer grupo) {
        this.grupo = grupo;
    }

    public Date getFechaVinculacion() {
        return fechaVinculacion;
    }

    public void setFechaVinculacion(Date fechaVinculacion) {
        this.fechaVinculacion = fechaVinculacion;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public void setImagen(byte[] imagen) {
        this.imagen = imagen;
    }
    

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 37 * hash + (this.tipoImagen != null ? this.tipoImagen.hashCode() : 0);
        hash = 37 * hash + (this.implicado.getCodImplicados() != null ? this.implicado.getCodImplicados().hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Capturafirmahuelladigital)) {
            return false;
        }
        Capturafirmahuelladigital other = (Capturafirmahuelladigital) object;
        if (this.tipoImagen.equals(other.tipoImagen) && this.implicado.getCodImplicados().equals(other.implicado.getCodImplicados())) {
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Capturafirmahuelladigital[ idImagenFirmaHuellaDigital=" + idImagenFirmaHuellaDigital + " ]";
    }

}
