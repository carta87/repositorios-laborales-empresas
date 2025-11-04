package co.gov.rnec.srcw.model;

import java.io.Serializable;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

import co.gov.rnec.srcw.modelreader.ModelChecker;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añade la columna codAni</li>
 * </ul>
 * <p>José Polo - 2017-12-14.</p>
 *
 *
 * @author MauricioTascon Mapeo de la vista para obtener informacion de la
 * entidad asociada de un usuario
 */
@Entity
@Table(name = "viewLugarNacimiento")
@XmlRootElement
public class ViewLugarNacimiento implements Serializable {

    private static final long serialVersionUID = 11000003L;

    @Id
    @Basic(optional = false)
    @ModelChecker(numberLenght = 5)
    @Column(name = "codPais")
    private Integer codPais;

    @Column(name = "codAni")
    private Integer codAni;

    @Column(name = "descPais")
    private String descPais;

    @Column(name = "codDepto")
    private Short codDepto;

    @Column(name = "descDepto")
    private String descDepto;

    @Column(name = "codMpio")
    private Integer codMpio;

    @Column(name = "mpio")
    private Integer mpio;

    @Column(name = "descMpio")
    private String descMpio;

    public Integer getCodPais() {
        return codPais;
    }

    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }

    public Integer getCodAni() {
        return codAni;
    }

    public void setCodAni(Integer codAni) {
        this.codAni = codAni;
    }

    public String getDescPais() {
        return descPais;
    }

    public void setDescPais(String descPais) {
        this.descPais = descPais;
    }

    public Short getCodDepto() {
        return codDepto;
    }

    public void setCodDepto(Short codDepto) {
        this.codDepto = codDepto;
    }

    public String getDescDepto() {
        return descDepto;
    }

    public void setDescDepto(String descDepto) {
        this.descDepto = descDepto;
    }

    public Integer getCodMpio() {
        return codMpio;
    }

    public void setCodMpio(Integer codMpio) {
        this.codMpio = codMpio;
    }

    public Integer getMpio() {
        return mpio;
    }

    public void setMpio(Integer mpio) {
        this.mpio = mpio;
    }

    public String getDescMpio() {
        return descMpio;
    }

    public void setDescMpio(String descMpio) {
        this.descMpio = descMpio;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codPais != null ? codPais.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are
        // not set
        if (!(object instanceof ViewLugarNacimiento)) {
            return false;
        }
        ViewLugarNacimiento other = (ViewLugarNacimiento) object;
        if ((this.codPais == null && other.codPais != null)
                || (this.codPais != null && !this.codPais.equals(other.codPais))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ViewLugarNacimiento[ codPais=" + codPais
                + " ]";
    }

}
