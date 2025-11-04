/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * <p>
 *
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "ANI")
@NamedQueries({
    @NamedQuery(name = "Ani.findAll", query = "SELECT a FROM Ani a"),
    @NamedQuery(name = "Ani.findByANINuip", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip"),
    @NamedQuery(name = "Ani.findByNuip_CodigosVIGId", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.vIGId IN :vIGIdCodigos"),
    @NamedQuery(name = "Ani.findByANINombre1", query = "SELECT a FROM Ani a WHERE a.aNINombre1 = :aNINombre1"),
    @NamedQuery(name = "Ani.findByANINombre2", query = "SELECT a FROM Ani a WHERE a.aNINombre2 = :aNINombre2"),
    @NamedQuery(name = "Ani.findByANIApellido1", query = "SELECT a FROM Ani a WHERE a.aNIApellido1 = :aNIApellido1"),
    @NamedQuery(name = "Ani.findByANIApellido2", query = "SELECT a FROM Ani a WHERE a.aNIApellido2 = :aNIApellido2"),
    @NamedQuery(name = "Ani.findByPARId", query = "SELECT a FROM Ani a WHERE a.pARId = :pARId"),
    @NamedQuery(name = "Ani.findByANISexo", query = "SELECT a FROM Ani a WHERE a.aNISexo = :aNISexo"),
    @NamedQuery(name = "Ani.findByANIFchNacimiento", query = "SELECT a FROM Ani a WHERE a.aNIFchNacimiento = :aNIFchNacimiento"),
    @NamedQuery(name = "Ani.findByLUGNacimiento", query = "SELECT a FROM Ani a WHERE a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg"),
    @NamedQuery(name = "Ani.findByGrupoSanguineo", query = "SELECT a FROM Ani a WHERE a.grupoSang = :grupoSang AND a.factorRh = :factorRh"),
    @NamedQuery(name = "Ani.findByVIGId", query = "SELECT a FROM Ani a WHERE a.vIGId = :vIGId"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteDocumentoCompleta", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteDocumentoFN", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.aNIFchNacimiento = :aNIFchNacimiento"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteDocumentoLN", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteDocumentoLNSinCorreg", query = "SELECT a FROM Ani a WHERE a.aNINuip = :aNINuip AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombresCompleta", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg)"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL)"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombres", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARIdAND) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId)"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombresFN", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.aNIFchNacimiento = :aNIFchNacimiento)"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombresLN", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg = :correg)"),
    @NamedQuery(name = "Ani.findByConsultaEnLoteNombresLNSinCorreg", query = "SELECT a FROM Ani a WHERE (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre1 = :aNINombre1 AND a.aNINombre2 = :aNINombre2 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre1 = :aNINombre1 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL) OR (a.aNINombre2 = :aNINombre2 AND a.aNIApellido1 = :aNIApellido1 AND a.aNIApellido2 = :aNIApellido2 AND a.pARId = :pARId AND a.pais = :pais AND a.depto = :depto AND a.mpio = :mpio AND a.correg IS NULL)"),
    @NamedQuery(name = "Ani.findByNASV", query = "SELECT a FROM Ani a WHERE a.aNIApellido1 = :aniApellido1 AND a.aNIApellido2 = :aniApellido2 AND a.pARId = :parId AND a.aNINombre1 = :aniNombre1 AND a.aNINombre2 = :aniNombre2 AND a.aNISexo = :aNISexo AND ( a.vIGId = :vIGId1 OR  a.vIGId = :vIGId2)")
})
public class Ani implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "ANINuip")
    private Long aNINuip;

    @Column(name = "ANINombre1")
    private String aNINombre1;

    @Column(name = "ANINombre2")
    private String aNINombre2;

    @Column(name = "ANIApellido1")
    private String aNIApellido1;

    @Column(name = "ANIApellido2")
    private String aNIApellido2;

    @Column(name = "PARId")
    private Integer pARId;

    @Column(name = "ANISexo")
    private String aNISexo;

    @Column(name = "ANIFchNacimiento")
    @Temporal(TemporalType.DATE)
    private Date aNIFchNacimiento;

    @Column(name = "VIGId")
    private Integer vIGId;

    @Column(name = "pais")
    private Short pais;

    @Column(name = "depto")
    private Short depto;

    @Column(name = "mpio")
    private Short mpio;

    @Column(name = "correg")
    private Short correg;

    @Column(name = "grupoSang")
    private String grupoSang;

    @Column(name = "factorRh")
    private String factorRh;

    @Column(name = "ANIFchExpedicion")
    @Temporal(TemporalType.DATE)
    private Date aNIFchExpedicion;

    @Column(name = "paisExp")
    private Short paisExp;

    @Column(name = "deptoExp")
    private Short deptoExp;

    @Column(name = "mpioExp")
    private Short mpioExp;

    @Column(name = "corregExp")
    private Short corregExp;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "ani")
    private List<ANINovedad> aNINovedadList;

    public Ani() {
    }

    public Ani(Long aNINuip) {
        this.aNINuip = aNINuip;
    }

    public Long getANINuip() {
        return aNINuip;
    }

    public void setANINuip(Long aNINuip) {
        this.aNINuip = aNINuip;
    }

    public String getANINombre1() {
        return aNINombre1;
    }

    public void setANINombre1(String aNINombre1) {
        this.aNINombre1 = aNINombre1;
    }

    public String getANINombre2() {
        return aNINombre2;
    }

    public void setANINombre2(String aNINombre2) {
        this.aNINombre2 = aNINombre2;
    }

    public String getANIApellido1() {
        return aNIApellido1;
    }

    public void setANIApellido1(String aNIApellido1) {
        this.aNIApellido1 = aNIApellido1;
    }

    public String getANIApellido2() {
        return aNIApellido2;
    }

    public void setANIApellido2(String aNIApellido2) {
        this.aNIApellido2 = aNIApellido2;
    }

    public Integer getPARId() {
        return pARId;
    }

    public void setPARId(Integer pARId) {
        this.pARId = pARId;
    }

    public String getANISexo() {
        return aNISexo;
    }

    public void setANISexo(String aNISexo) {
        this.aNISexo = aNISexo;
    }

    public Date getANIFchNacimiento() {
        return aNIFchNacimiento;
    }

    public void setANIFchNacimiento(Date aNIFchNacimiento) {
        this.aNIFchNacimiento = aNIFchNacimiento;
    }

    public Integer getVIGId() {
        return vIGId;
    }

    public void setVIGId(Integer vIGId) {
        this.vIGId = vIGId;
    }

    public Short getPais() {
        return pais;
    }

    public void setPais(Short pais) {
        this.pais = pais;
    }

    public Short getDepto() {
        return depto;
    }

    public void setDepto(Short depto) {
        this.depto = depto;
    }

    public Short getMpio() {
        return mpio;
    }

    public void setMpio(Short mpio) {
        this.mpio = mpio;
    }

    public Short getCorreg() {
        return correg;
    }

    public void setCorreg(Short correg) {
        this.correg = correg;
    }

    public String getGrupoSang() {
        return grupoSang;
    }

    public void setGrupoSang(String grupoSang) {
        this.grupoSang = grupoSang;
    }

    public String getFactorRh() {
        return factorRh;
    }

    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    public List<ANINovedad> getANINovedadList() {
        return aNINovedadList;
    }

    public void setANINovedadList(List<ANINovedad> aNINovedadList) {
        this.aNINovedadList = aNINovedadList;
    }

    public Date getaNIFchExpedicion() {
        return aNIFchExpedicion;
    }

    public void setaNIFchExpedicion(Date aNIFchExpedicion) {
        this.aNIFchExpedicion = aNIFchExpedicion;
    }

    public Short getPaisExp() {
        return paisExp;
    }

    public void setPaisExp(Short paisExp) {
        this.paisExp = paisExp;
    }

    public Short getDeptoExp() {
        return deptoExp;
    }

    public void setDeptoExp(Short deptoExp) {
        this.deptoExp = deptoExp;
    }

    public Short getMpioExp() {
        return mpioExp;
    }

    public void setMpioExp(Short mpioExp) {
        this.mpioExp = mpioExp;
    }

    public Short getCorregExp() {
        return corregExp;
    }

    public void setCorregExp(Short corregExp) {
        this.corregExp = corregExp;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (aNINuip != null ? aNINuip.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Ani)) {
            return false;
        }
        Ani other = (Ani) object;
        if ((this.aNINuip == null && other.aNINuip != null) || (this.aNINuip != null && !this.aNINuip.equals(other.aNINuip))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Ani[ aNINuip=" + aNINuip + " ]";
    }
}
