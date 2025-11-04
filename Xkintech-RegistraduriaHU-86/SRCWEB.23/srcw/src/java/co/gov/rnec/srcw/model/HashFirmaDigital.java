/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author LEONARDO HERRERA
 */
@Entity
@Table(name = "hashFirmaDigital")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "HashFirmaDigital.findAll", query = "SELECT h FROM HashFirmaDigital h"),
    @NamedQuery(name = "HashFirmaDigital.findByIdHash", query = "SELECT h FROM HashFirmaDigital h WHERE h.idHash = :idHash"),
    @NamedQuery(name = "HashFirmaDigital.findByTipoRcx", query = "SELECT h FROM HashFirmaDigital h WHERE h.tipoRcx = :tipoRcx"),
    @NamedQuery(name = "HashFirmaDigital.findByIdRcx", query = "SELECT h FROM HashFirmaDigital h WHERE h.idRcx = :idRcx"),
    @NamedQuery(name = "HashFirmaDigital.findByImplicado", query = "SELECT h FROM HashFirmaDigital h WHERE h.implicado = :implicado"),
    @NamedQuery(name = "HashFirmaDigital.findByTipoImagen", query = "SELECT h FROM HashFirmaDigital h WHERE h.tipoImagen = :tipoImagen"),
    @NamedQuery(name = "HashFirmaDigital.findByDedo", query = "SELECT h FROM HashFirmaDigital h WHERE h.dedo = :dedo"),
    @NamedQuery(name = "HashFirmaDigital.findByCadenaHash", query = "SELECT h FROM HashFirmaDigital h WHERE h.cadenaHash = :cadenaHash")})
public class HashFirmaDigital implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idHash")
    private Integer idHash;
    @Column(name = "tipoRcx")
    private String tipoRcx;
    @Column(name = "idRcx")
    private Integer idRcx;
    @Column(name = "implicado")
    private String implicado;
    @Column(name = "tipoImagen")
    private String tipoImagen;
    @Column(name = "dedo")
    private Integer dedo;
    @Column(name = "cadenaHash")
    private String cadenaHash;
    @Column(name = "template")
    private String template;

    public HashFirmaDigital() {
    }

    public HashFirmaDigital(Integer idHash) {
        this.idHash = idHash;
    }

    public Integer getIdHash() {
        return idHash;
    }

    public void setIdHash(Integer idHash) {
        this.idHash = idHash;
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

    public String getImplicado() {
        return implicado;
    }

    public void setImplicado(String implicado) {
        this.implicado = implicado;
    }

    public String getTipoImagen() {
        return tipoImagen;
    }

    public void setTipoImagen(String tipoImagen) {
        this.tipoImagen = tipoImagen;
    }

    public Integer getDedo() {
        return dedo;
    }

    public void setDedo(Integer dedo) {
        this.dedo = dedo;
    }

    public String getCadenaHash() {
        return cadenaHash;
    }

    public void setCadenaHash(String cadenaHash) {
        this.cadenaHash = cadenaHash;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }
    
    

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idHash != null ? idHash.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof HashFirmaDigital)) {
            return false;
        }
        HashFirmaDigital other = (HashFirmaDigital) object;
        if ((this.idHash == null && other.idHash != null) || (this.idHash != null && !this.idHash.equals(other.idHash))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.HashFirmaDigital[ idHash=" + idHash + " ]";
    }
    
}
