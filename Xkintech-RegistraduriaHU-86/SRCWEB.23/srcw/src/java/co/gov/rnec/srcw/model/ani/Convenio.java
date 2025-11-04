/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "convenio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Convenio.findAll", query = "SELECT c FROM Convenio c"),
    @NamedQuery(name = "Convenio.findByCONVId", query = "SELECT c FROM Convenio c WHERE c.cONVId = :cONVId"),
    @NamedQuery(name = "Convenio.findByCONVNumero", query = "SELECT c FROM Convenio c WHERE c.cONVNumero = :cONVNumero"),
    @NamedQuery(name = "Convenio.findByCONVFchInicio", query = "SELECT c FROM Convenio c WHERE c.cONVFchInicio = :cONVFchInicio"),
    @NamedQuery(name = "Convenio.findByCONVFchFin", query = "SELECT c FROM Convenio c WHERE c.cONVFchFin = :cONVFchFin"),
    @NamedQuery(name = "Convenio.findByCONVTipoRenovacion", query = "SELECT c FROM Convenio c WHERE c.cONVTipoRenovacion = :cONVTipoRenovacion"),
    @NamedQuery(name = "Convenio.findByCONVTipoConvenio", query = "SELECT c FROM Convenio c WHERE c.cONVTipoConvenio = :cONVTipoConvenio"),
    @NamedQuery(name = "Convenio.findByENTCTipoEntidad", query = "SELECT c FROM Convenio c WHERE c.eNTCTipoEntidad = :eNTCTipoEntidad"),
    @NamedQuery(name = "Convenio.findByENTCId", query = "SELECT c FROM Convenio c WHERE c.eNTCId = :eNTCId"),
    @NamedQuery(name = "Convenio.findByCONVEstado", query = "SELECT c FROM Convenio c WHERE c.cONVEstado = :cONVEstado"),
    @NamedQuery(name = "Convenio.findByCONVNumRenovaciones", query = "SELECT c FROM Convenio c WHERE c.cONVNumRenovaciones = :cONVNumRenovaciones"),
    @NamedQuery(name = "Convenio.findByCONVNumTransacciones", query = "SELECT c FROM Convenio c WHERE c.cONVNumTransacciones = :cONVNumTransacciones"),
    @NamedQuery(name = "Convenio.findByCONVNumTXRealizadas", query = "SELECT c FROM Convenio c WHERE c.cONVNumTXRealizadas = :cONVNumTXRealizadas"),
    @NamedQuery(name = "Convenio.findByCONVValorPrepago", query = "SELECT c FROM Convenio c WHERE c.cONVValorPrepago = :cONVValorPrepago"),
    @NamedQuery(name = "Convenio.findByCONVValor", query = "SELECT c FROM Convenio c WHERE c.cONVValor = :cONVValor"),
    @NamedQuery(name = "Convenio.findByCONVValorLinea", query = "SELECT c FROM Convenio c WHERE c.cONVValorLinea = :cONVValorLinea"),
    @NamedQuery(name = "Convenio.findByCONVNombreContacto", query = "SELECT c FROM Convenio c WHERE c.cONVNombreContacto = :cONVNombreContacto"),
    @NamedQuery(name = "Convenio.findByCONVTelefono", query = "SELECT c FROM Convenio c WHERE c.cONVTelefono = :cONVTelefono"),
    @NamedQuery(name = "Convenio.findByCONVObservacion", query = "SELECT c FROM Convenio c WHERE c.cONVObservacion = :cONVObservacion"),
    @NamedQuery(name = "Convenio.findByCONVValorAcumulado", query = "SELECT c FROM Convenio c WHERE c.cONVValorAcumulado = :cONVValorAcumulado"),
    @NamedQuery(name = "Convenio.findByCONVMaxTxDia", query = "SELECT c FROM Convenio c WHERE c.cONVMaxTxDia = :cONVMaxTxDia"),
    @NamedQuery(name = "Convenio.findByCONVNumTxDia", query = "SELECT c FROM Convenio c WHERE c.cONVNumTxDia = :cONVNumTxDia"),
    @NamedQuery(name = "Convenio.findByCONVFchTx", query = "SELECT c FROM Convenio c WHERE c.cONVFchTx = :cONVFchTx"),
    @NamedQuery(name = "Convenio.findByCONVFchProrroga", query = "SELECT c FROM Convenio c WHERE c.cONVFchProrroga = :cONVFchProrroga"),
    @NamedQuery(name = "Convenio.findByCONVSupervisores", query = "SELECT c FROM Convenio c WHERE c.cONVSupervisores = :cONVSupervisores")})
public class Convenio implements Serializable {
    private static final long serialVersionUID = -1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "CONVId")
    private Integer cONVId;
    
    @Basic(optional = false)
    @Column(name = "CONVNumero")
    private String cONVNumero;
    
    @Column(name = "CONVFchInicio")
    @Temporal(TemporalType.DATE)
    private Date cONVFchInicio;
    
    @Column(name = "CONVFchFin")
    @Temporal(TemporalType.DATE)
    private Date cONVFchFin;
    
    @Basic(optional = false)
    @Column(name = "CONVTipoRenovacion")
    private String cONVTipoRenovacion;
    
    @Basic(optional = false)
    @Column(name = "CONVTipoConvenio")
    private String cONVTipoConvenio;
    
    @Column(name = "ENTCTipoEntidad")
    private String eNTCTipoEntidad;
    
    @Column(name = "ENTCId")
    private Integer eNTCId;
    
    @Basic(optional = false)
    @Column(name = "CONVEstado")
    private String cONVEstado;
    
    @Column(name = "CONVNumRenovaciones")
    private Integer cONVNumRenovaciones;
    
    @Column(name = "CONVNumTransacciones")
    private Integer cONVNumTransacciones;
    
    @Column(name = "CONVNumTXRealizadas")
    private Integer cONVNumTXRealizadas;
    
    @Column(name = "CONVValorPrepago")
    private BigInteger cONVValorPrepago;
    
    @Column(name = "CONVValor")
    private Integer cONVValor;
    
    @Column(name = "CONVValorLinea")
    private Integer cONVValorLinea;
    
    @Column(name = "CONVNombreContacto")
    private String cONVNombreContacto;
    
    @Column(name = "CONVTelefono")
    private String cONVTelefono;
    
    @Column(name = "CONVObservacion")
    private String cONVObservacion;
    
    @Column(name = "CONVValorAcumulado")
    private BigInteger cONVValorAcumulado;
    
    @Column(name = "CONVMaxTxDia")
    private Integer cONVMaxTxDia;
    
    @Column(name = "CONVNumTxDia")
    private Integer cONVNumTxDia;
    
    @Column(name = "CONVFchTx")
    @Temporal(TemporalType.DATE)
    private Date cONVFchTx;
    
    @Column(name = "CONVFchProrroga")
    @Temporal(TemporalType.DATE)
    private Date cONVFchProrroga;
    
    @Column(name = "CONVSupervisores")
    private String cONVSupervisores;
    
    @Column(name = "CONVFchNacimiento")
    private Character convFchNacimiento;
    
    @Column(name = "CONVLugNacimiento")
    private Character convLugNacimiento;
    
    @Column(name = "CONVFchDefuncion")
    private Character convFchDefuncion;
    
    @Column(name = "CONVLugDefuncion")
    private Character convLugDefuncion;
    
    public Convenio() {
    }
    
    public Convenio(Integer cONVId) {
        this.cONVId = cONVId;
    }
    
    public Convenio(Integer cONVId, String cONVNumero, String cONVTipoRenovacion, String cONVTipoConvenio, String cONVEstado) {
        this.cONVId = cONVId;
        this.cONVNumero = cONVNumero;
        this.cONVTipoRenovacion = cONVTipoRenovacion;
        this.cONVTipoConvenio = cONVTipoConvenio;
        this.cONVEstado = cONVEstado;
    }
    
    public Integer getCONVId() {
        return cONVId;
    }
    
    public void setCONVId(Integer cONVId) {
        this.cONVId = cONVId;
    }
    
    public String getCONVNumero() {
        return cONVNumero;
    }
    
    public void setCONVNumero(String cONVNumero) {
        this.cONVNumero = cONVNumero;
    }
    
    public Date getCONVFchInicio() {
        return cONVFchInicio;
    }
    
    public void setCONVFchInicio(Date cONVFchInicio) {
        this.cONVFchInicio = cONVFchInicio;
    }
    
    public Date getCONVFchFin() {
        return cONVFchFin;
    }
    
    public void setCONVFchFin(Date cONVFchFin) {
        this.cONVFchFin = cONVFchFin;
    }
    
    public String getCONVTipoRenovacion() {
        return cONVTipoRenovacion;
    }
    
    public void setCONVTipoRenovacion(String cONVTipoRenovacion) {
        this.cONVTipoRenovacion = cONVTipoRenovacion;
    }
    
    public String getCONVTipoConvenio() {
        return cONVTipoConvenio;
    }
    
    public void setCONVTipoConvenio(String cONVTipoConvenio) {
        this.cONVTipoConvenio = cONVTipoConvenio;
    }
    
    public String getENTCTipoEntidad() {
        return eNTCTipoEntidad;
    }
    
    public void setENTCTipoEntidad(String eNTCTipoEntidad) {
        this.eNTCTipoEntidad = eNTCTipoEntidad;
    }
    
    public Integer getENTCId() {
        return eNTCId;
    }
    
    public void setENTCId(Integer eNTCId) {
        this.eNTCId = eNTCId;
    }
    
    public String getCONVEstado() {
        return cONVEstado;
    }
    
    public void setCONVEstado(String cONVEstado) {
        this.cONVEstado = cONVEstado;
    }
    
    public Integer getCONVNumRenovaciones() {
        return cONVNumRenovaciones;
    }
    
    public void setCONVNumRenovaciones(Integer cONVNumRenovaciones) {
        this.cONVNumRenovaciones = cONVNumRenovaciones;
    }
    
    public Integer getCONVNumTransacciones() {
        return cONVNumTransacciones;
    }
    
    public void setCONVNumTransacciones(Integer cONVNumTransacciones) {
        this.cONVNumTransacciones = cONVNumTransacciones;
    }
    
    public Integer getCONVNumTXRealizadas() {
        return cONVNumTXRealizadas;
    }
    
    public void setCONVNumTXRealizadas(Integer cONVNumTXRealizadas) {
        this.cONVNumTXRealizadas = cONVNumTXRealizadas;
    }
    
    public BigInteger getCONVValorPrepago() {
        return cONVValorPrepago;
    }
    
    public void setCONVValorPrepago(BigInteger cONVValorPrepago) {
        this.cONVValorPrepago = cONVValorPrepago;
    }
    
    public Integer getCONVValor() {
        return cONVValor;
    }
    
    public void setCONVValor(Integer cONVValor) {
        this.cONVValor = cONVValor;
    }
    
    public Integer getCONVValorLinea() {
        return cONVValorLinea;
    }
    
    public void setCONVValorLinea(Integer cONVValorLinea) {
        this.cONVValorLinea = cONVValorLinea;
    }
    
    public String getCONVNombreContacto() {
        return cONVNombreContacto;
    }
    
    public void setCONVNombreContacto(String cONVNombreContacto) {
        this.cONVNombreContacto = cONVNombreContacto;
    }
    
    public String getCONVTelefono() {
        return cONVTelefono;
    }
    
    public void setCONVTelefono(String cONVTelefono) {
        this.cONVTelefono = cONVTelefono;
    }
    
    public String getCONVObservacion() {
        return cONVObservacion;
    }
    
    public void setCONVObservacion(String cONVObservacion) {
        this.cONVObservacion = cONVObservacion;
    }
    
    public BigInteger getCONVValorAcumulado() {
        return cONVValorAcumulado;
    }
    
    public void setCONVValorAcumulado(BigInteger cONVValorAcumulado) {
        this.cONVValorAcumulado = cONVValorAcumulado;
    }
    
    public Integer getCONVMaxTxDia() {
        return cONVMaxTxDia;
    }
    
    public void setCONVMaxTxDia(Integer cONVMaxTxDia) {
        this.cONVMaxTxDia = cONVMaxTxDia;
    }
    
    public Integer getCONVNumTxDia() {
        return cONVNumTxDia;
    }
    
    public void setCONVNumTxDia(Integer cONVNumTxDia) {
        this.cONVNumTxDia = cONVNumTxDia;
    }
    
    public Date getCONVFchTx() {
        return cONVFchTx;
    }
    
    public void setCONVFchTx(Date cONVFchTx) {
        this.cONVFchTx = cONVFchTx;
    }
    
    public Date getCONVFchProrroga() {
        return cONVFchProrroga;
    }
    
    public void setCONVFchProrroga(Date cONVFchProrroga) {
        this.cONVFchProrroga = cONVFchProrroga;
    }
    
    public String getCONVSupervisores() {
        return cONVSupervisores;
    }
    
    public void setCONVSupervisores(String cONVSupervisores) {
        this.cONVSupervisores = cONVSupervisores;
    }
    
    public Character getConvFchNacimiento() {
        return convFchNacimiento;
    }
    
    public void setConvFchNacimiento(Character convFchNacimiento) {
        this.convFchNacimiento = convFchNacimiento;
    }
    
    public Character getConvLugNacimiento() {
        return convLugNacimiento;
    }
    
    public void setConvLugNacimiento(Character convLugNacimiento) {
        this.convLugNacimiento = convLugNacimiento;
    }
    
    public Character getConvFchDefuncion() {
        return convFchDefuncion;
    }
    
    public void setConvFchDefuncion(Character convFchDefuncion) {
        this.convFchDefuncion = convFchDefuncion;
    }
    
    public Character getConvLugDefuncion() {
        return convLugDefuncion;
    }
    
    public void setConvLugDefuncion(Character convLugDefuncion) {
        this.convLugDefuncion = convLugDefuncion;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (cONVId != null ? cONVId.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Convenio)) {
            return false;
        }
        Convenio other = (Convenio) object;
        if ((this.cONVId == null && other.cONVId != null) || (this.cONVId != null && !this.cONVId.equals(other.cONVId))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.Convenio[ cONVId=" + cONVId + " ]";
    }
}
