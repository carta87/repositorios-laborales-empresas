/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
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
 *
 * @author user
 */
@Entity
@Table(name = "informacionPago")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "InformacionPago.findAll", query = "SELECT i FROM InformacionPago i"),
    @NamedQuery(name = "InformacionPago.findById", query = "SELECT i FROM InformacionPago i WHERE i.id = :id"),
    @NamedQuery(name = "InformacionPago.findByTipoSolicitud", query = "SELECT i FROM InformacionPago i WHERE i.tipoSolicitud = :tipoSolicitud"),
    @NamedQuery(name = "InformacionPago.findByIdRegistro", query = "SELECT i FROM InformacionPago i WHERE i.idRegistro = :idRegistro"),
    @NamedQuery(name = "InformacionPago.findByTipoIdRegistro", query = "SELECT i FROM InformacionPago i WHERE i.tipoSolicitud = :tipoSolicitud AND i.idRegistro = :idRegistro")
})
public class InformacionPago implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "tipoSolicitud")
    private short tipoSolicitud;
    
    @Basic(optional = false)
    @Column(name = "idRegistro")
    private Long idRegistro;
    
    @Column(name = "tipoPago1")
    private Short tipoPago1;
    
    @Column(name = "idBanco1")
    private Long idBanco1;
    
    @Column(name = "pin1")
    private BigInteger pin1;
    
    @Column(name = "fechaPago1")
    @Temporal(TemporalType.DATE)
    private Date fechaPago1;
    
    @Column(name = "sucursal1")
    private String sucursal1;
    
    @Column(name = "total1")
    private BigDecimal total1;
    
    @Column(name = "tipoPago2")
    private Short tipoPago2;
    
    @Column(name = "idBanco2")
    private Long idBanco2;
    
    @Column(name = "pin2")
    private BigInteger pin2;
    
    @Column(name = "fechaPago2")
    @Temporal(TemporalType.DATE)
    private Date fechaPago2;
    
    @Column(name = "sucursal2")
    private String sucursal2;
    
    @Column(name = "total2")
    private BigDecimal total2;
    
    @Column(name = "tipoPago3")
    private Short tipoPago3;
    
    @Column(name = "idBanco3")
    private Long idBanco3;
    
    @Column(name = "pin3")
    private BigInteger pin3;
    
    @Column(name = "fechaPago3")
    @Temporal(TemporalType.DATE)
    private Date fechaPago3;
    
    @Column(name = "sucursal3")
    private String sucursal3;
    
    @Column(name = "total3")
    private BigDecimal total3;
    
    @Column(name = "adhesivo")
    private BigInteger adhesivo;
    
    public InformacionPago() {
    }
    
    public InformacionPago(Long id) {
        this.id = id;
    }
    
    public InformacionPago(short tipoSolicitud, Long idRegistro, 
            Short tipoPago1, Long idBanco1, BigInteger pin1, Date fechaPago1, String sucursal1, BigDecimal total1, 
            Short tipoPago2, Long idBanco2, BigInteger pin2, Date fechaPago2, String sucursal2, BigDecimal total2, 
            Short tipoPago3, Long idBanco3, BigInteger pin3, Date fechaPago3, String sucursal3, BigDecimal total3, 
            BigInteger adhesivo) {
        this.tipoSolicitud = tipoSolicitud;
        this.idRegistro = idRegistro;
        this.tipoPago1 = tipoPago1;
        this.idBanco1 = idBanco1;
        this.pin1 = pin1;
        this.fechaPago1 = fechaPago1;
        this.sucursal1 = sucursal1;
        this.total1 = total1;
        this.tipoPago2 = tipoPago2;
        this.idBanco2 = idBanco2;
        this.pin2 = pin2;
        this.fechaPago2 = fechaPago2;
        this.sucursal2 = sucursal2;
        this.total2 = total2;
        this.tipoPago3 = tipoPago3;
        this.idBanco3 = idBanco3;
        this.pin3 = pin3;
        this.fechaPago3 = fechaPago3;
        this.sucursal3 = sucursal3;
        this.total3 = total3;
        this.adhesivo = adhesivo;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public short getTipoSolicitud() {
        return tipoSolicitud;
    }
    
    public void setTipoSolicitud(short tipoSolicitud) {
        this.tipoSolicitud = tipoSolicitud;
    }
    
    public Long getIdRegistro() {
        return idRegistro;
    }
    
    public void setIdRegistro(Long idRegistro) {
        this.idRegistro = idRegistro;
    }
    
    public Short getTipoPago1() {
        return tipoPago1;
    }
    
    public void setTipoPago1(Short tipoPago1) {
        this.tipoPago1 = tipoPago1;
    }
    
    public Long getIdBanco1() {
        return idBanco1;
    }
    
    public void setIdBanco1(Long idBanco1) {
        this.idBanco1 = idBanco1;
    }
    
    public BigInteger getPin1() {
        return pin1;
    }
    
    public void setPin1(BigInteger pin1) {
        this.pin1 = pin1;
    }
    
    public Date getFechaPago1() {
        return fechaPago1;
    }
    
    public void setFechaPago1(Date fechaPago1) {
        this.fechaPago1 = fechaPago1;
    }
    
    public String getSucursal1() {
        return sucursal1;
    }
    
    public void setSucursal1(String sucursal1) {
        this.sucursal1 = sucursal1;
    }
    
    public BigDecimal getTotal1() {
        return total1;
    }
    
    public void setTotal1(BigDecimal total1) {
        this.total1 = total1;
    }
    
    public Short getTipoPago2() {
        return tipoPago2;
    }
    
    public void setTipoPago2(Short tipoPago2) {
        this.tipoPago2 = tipoPago2;
    }
    
    public Long getIdBanco2() {
        return idBanco2;
    }
    
    public void setIdBanco2(Long idBanco2) {
        this.idBanco2 = idBanco2;
    }
    
    public BigInteger getPin2() {
        return pin2;
    }
    
    public void setPin2(BigInteger pin2) {
        this.pin2 = pin2;
    }
    
    public Date getFechaPago2() {
        return fechaPago2;
    }
    
    public void setFechaPago2(Date fechaPago2) {
        this.fechaPago2 = fechaPago2;
    }
    
    public String getSucursal2() {
        return sucursal2;
    }
    
    public void setSucursal2(String sucursal2) {
        this.sucursal2 = sucursal2;
    }
    
    public BigDecimal getTotal2() {
        return total2;
    }
    
    public void setTotal2(BigDecimal total2) {
        this.total2 = total2;
    }
    
    public Short getTipoPago3() {
        return tipoPago3;
    }
    
    public void setTipoPago3(Short tipoPago3) {
        this.tipoPago3 = tipoPago3;
    }
    
    public Long getIdBanco3() {
        return idBanco3;
    }
    
    public void setIdBanco3(Long idBanco3) {
        this.idBanco3 = idBanco3;
    }
    
    public BigInteger getPin3() {
        return pin3;
    }
    
    public void setPin3(BigInteger pin3) {
        this.pin3 = pin3;
    }
    
    public Date getFechaPago3() {
        return fechaPago3;
    }
    
    public void setFechaPago3(Date fechaPago3) {
        this.fechaPago3 = fechaPago3;
    }
    
    public String getSucursal3() {
        return sucursal3;
    }
    
    public void setSucursal3(String sucursal3) {
        this.sucursal3 = sucursal3;
    }
    
    public BigDecimal getTotal3() {
        return total3;
    }
    
    public void setTotal3(BigDecimal total3) {
        this.total3 = total3;
    }
    
    public BigInteger getAdhesivo() {
        return adhesivo;
    }
    
    public void setAdhesivo(BigInteger adhesivo) {
        this.adhesivo = adhesivo;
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
        if (!(object instanceof InformacionPago)) {
            return false;
        }
        InformacionPago other = (InformacionPago) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.InformacionPago[ id=" + id + " ]";
    }
}
