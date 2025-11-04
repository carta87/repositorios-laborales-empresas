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
 * @author Leonardo Herrera Rojas
 */
@Entity
@Table(name = "recepcionconveniotapa")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Recepcionconveniotapa.findAll", query = "SELECT r FROM Recepcionconveniotapa r"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTId", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTId = :rCONVTId"),
    @NamedQuery(name = "Recepcionconveniotapa.findByCONVId", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.cONVId = :cONVId"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTFchCreacionReg", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTFchCreacionReg = :rCONVTFchCreacionReg"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTTipoTx", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTTipoTx = :rCONVTTipoTx"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTEstado", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTEstado = :rCONVTEstado"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTFchModificacion", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTFchModificacion = :rCONVTFchModificacion"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTFchInicialProceso", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTFchInicialProceso = :rCONVTFchInicialProceso"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTFchFinalProceso", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTFchFinalProceso = :rCONVTFchFinalProceso"),
    @NamedQuery(name = "Recepcionconveniotapa.findByFechasProceso", query = "SELECT r FROM Recepcionconveniotapa r WHERE  :rCONVTFchInicialProceso <=  r.rCONVTFchFinalProceso AND :rCONVTFchFinalProceso >=  r.rCONVTFchFinalProceso"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadReg", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadReg = :rCONVTCantidadReg"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadVigentes", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadVigentes = :rCONVTCantidadVigentes"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadCancelados", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadCancelados = :rCONVTCantidadCancelados"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadConsistentes", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadConsistentes = :rCONVTCantidadConsistentes"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadIncon", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadIncon = :rCONVTCantidadIncon"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTObservacion", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTObservacion = :rCONVTObservacion"),
    @NamedQuery(name = "Recepcionconveniotapa.findByUSRId", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.uSRId = :uSRId"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCantidadNoExpedida", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCantidadNoExpedida = :rCONVTCantidadNoExpedida"),
    @NamedQuery(name = "Recepcionconveniotapa.findByRCONVTCancelacion", query = "SELECT r FROM Recepcionconveniotapa r WHERE r.rCONVTCancelacion = :rCONVTCancelacion")})
public class Recepcionconveniotapa implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "RCONVTId")
    private Long rCONVTId;
    @Basic(optional = false)
    @Column(name = "CONVId")
    private int cONVId;
    @Basic(optional = false)
    @Column(name = "RCONVTFchCreacionReg")
    @Temporal(TemporalType.TIMESTAMP)
    private Date rCONVTFchCreacionReg;
    @Column(name = "RCONVTTipoTx")
    private String rCONVTTipoTx;
    @Column(name = "RCONVTEstado")
    private String rCONVTEstado;
    @Column(name = "RCONVTFchModificacion")
    @Temporal(TemporalType.DATE)
    private Date rCONVTFchModificacion;
    @Column(name = "RCONVTFchInicialProceso")
    @Temporal(TemporalType.DATE)
    private Date rCONVTFchInicialProceso;
    @Column(name = "RCONVTFchFinalProceso")
    @Temporal(TemporalType.DATE)
    private Date rCONVTFchFinalProceso;
    @Column(name = "RCONVTCantidadReg")
    private BigInteger rCONVTCantidadReg;
    @Column(name = "RCONVTCantidadVigentes")
    private BigInteger rCONVTCantidadVigentes;
    @Column(name = "RCONVTCantidadCancelados")
    private BigInteger rCONVTCantidadCancelados;
    @Column(name = "RCONVTCantidadConsistentes")
    private BigInteger rCONVTCantidadConsistentes;
    @Column(name = "RCONVTCantidadIncon")
    private BigInteger rCONVTCantidadIncon;
    @Column(name = "RCONVTObservacion")
    private String rCONVTObservacion;
    @Column(name = "USRId")
    private String uSRId;
    @Column(name = "RCONVTCantidadNoExpedida")
    private BigInteger rCONVTCantidadNoExpedida;
    @Basic(optional = false)
    @Column(name = "RCONVTCancelacion")
    private boolean rCONVTCancelacion;

    public Recepcionconveniotapa() {
    }

    public Recepcionconveniotapa(Long rCONVTId) {
        this.rCONVTId = rCONVTId;
    }

    public Recepcionconveniotapa(Long rCONVTId, int cONVId, Date rCONVTFchCreacionReg, boolean rCONVTCancelacion) {
        this.rCONVTId = rCONVTId;
        this.cONVId = cONVId;
        this.rCONVTFchCreacionReg = rCONVTFchCreacionReg;
        this.rCONVTCancelacion = rCONVTCancelacion;
    }

    public Long getRCONVTId() {
        return rCONVTId;
    }

    public void setRCONVTId(Long rCONVTId) {
        this.rCONVTId = rCONVTId;
    }

    public int getCONVId() {
        return cONVId;
    }

    public void setCONVId(int cONVId) {
        this.cONVId = cONVId;
    }

    public Date getRCONVTFchCreacionReg() {
        return rCONVTFchCreacionReg;
    }

    public void setRCONVTFchCreacionReg(Date rCONVTFchCreacionReg) {
        this.rCONVTFchCreacionReg = rCONVTFchCreacionReg;
    }

    public String getRCONVTTipoTx() {
        return rCONVTTipoTx;
    }

    public void setRCONVTTipoTx(String rCONVTTipoTx) {
        this.rCONVTTipoTx = rCONVTTipoTx;
    }

    public String getRCONVTEstado() {
        return rCONVTEstado;
    }

    public void setRCONVTEstado(String rCONVTEstado) {
        this.rCONVTEstado = rCONVTEstado;
    }

    public Date getRCONVTFchModificacion() {
        return rCONVTFchModificacion;
    }

    public void setRCONVTFchModificacion(Date rCONVTFchModificacion) {
        this.rCONVTFchModificacion = rCONVTFchModificacion;
    }

    public Date getRCONVTFchInicialProceso() {
        return rCONVTFchInicialProceso;
    }

    public void setRCONVTFchInicialProceso(Date rCONVTFchInicialProceso) {
        this.rCONVTFchInicialProceso = rCONVTFchInicialProceso;
    }

    public Date getRCONVTFchFinalProceso() {
        return rCONVTFchFinalProceso;
    }

    public void setRCONVTFchFinalProceso(Date rCONVTFchFinalProceso) {
        this.rCONVTFchFinalProceso = rCONVTFchFinalProceso;
    }

    public BigInteger getRCONVTCantidadReg() {
        return rCONVTCantidadReg;
    }

    public void setRCONVTCantidadReg(BigInteger rCONVTCantidadReg) {
        this.rCONVTCantidadReg = rCONVTCantidadReg;
    }

    public BigInteger getRCONVTCantidadVigentes() {
        return rCONVTCantidadVigentes;
    }

    public void setRCONVTCantidadVigentes(BigInteger rCONVTCantidadVigentes) {
        this.rCONVTCantidadVigentes = rCONVTCantidadVigentes;
    }

    public BigInteger getRCONVTCantidadCancelados() {
        return rCONVTCantidadCancelados;
    }

    public void setRCONVTCantidadCancelados(BigInteger rCONVTCantidadCancelados) {
        this.rCONVTCantidadCancelados = rCONVTCantidadCancelados;
    }

    public BigInteger getRCONVTCantidadConsistentes() {
        return rCONVTCantidadConsistentes;
    }

    public void setRCONVTCantidadConsistentes(BigInteger rCONVTCantidadConsistentes) {
        this.rCONVTCantidadConsistentes = rCONVTCantidadConsistentes;
    }

    public BigInteger getRCONVTCantidadIncon() {
        return rCONVTCantidadIncon;
    }

    public void setRCONVTCantidadIncon(BigInteger rCONVTCantidadIncon) {
        this.rCONVTCantidadIncon = rCONVTCantidadIncon;
    }

    public String getRCONVTObservacion() {
        return rCONVTObservacion;
    }

    public void setRCONVTObservacion(String rCONVTObservacion) {
        this.rCONVTObservacion = rCONVTObservacion;
    }

    public String getUSRId() {
        return uSRId;
    }

    public void setUSRId(String uSRId) {
        this.uSRId = uSRId;
    }

    public BigInteger getRCONVTCantidadNoExpedida() {
        return rCONVTCantidadNoExpedida;
    }

    public void setRCONVTCantidadNoExpedida(BigInteger rCONVTCantidadNoExpedida) {
        this.rCONVTCantidadNoExpedida = rCONVTCantidadNoExpedida;
    }

    public boolean getRCONVTCancelacion() {
        return rCONVTCancelacion;
    }

    public void setRCONVTCancelacion(boolean rCONVTCancelacion) {
        this.rCONVTCancelacion = rCONVTCancelacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (rCONVTId != null ? rCONVTId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Recepcionconveniotapa)) {
            return false;
        }
        Recepcionconveniotapa other = (Recepcionconveniotapa) object;
        if ((this.rCONVTId == null && other.rCONVTId != null) || (this.rCONVTId != null && !this.rCONVTId.equals(other.rCONVTId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.Recepcionconveniotapa[ rCONVTId=" + rCONVTId + " ]";
    }
    
}
