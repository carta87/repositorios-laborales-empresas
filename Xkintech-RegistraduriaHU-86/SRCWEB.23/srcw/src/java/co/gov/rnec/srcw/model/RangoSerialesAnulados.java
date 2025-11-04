/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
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
 * <p></p>
 * <p>Fecha de Creación: 11/06/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "rangoSerialesAnulados")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "RangoSerialesAnulados.findAll", query = "SELECT r FROM RangoSerialesAnulados r"),
    @NamedQuery(name = "RangoSerialesAnulados.findByIdRangoSerialesAnulados", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.idRangoSerialesAnulados = :idRangoSerialesAnulados"),
    @NamedQuery(name = "RangoSerialesAnulados.findByTipoRegistro", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "RangoSerialesAnulados.findByValorInicial", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.valorInicial = :valorInicial"),
    @NamedQuery(name = "RangoSerialesAnulados.findByValorFinal", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.valorFinal = :valorFinal"),
    @NamedQuery(name = "RangoSerialesAnulados.findByFechaYHoraGrabacion", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "RangoSerialesAnulados.findByUsuario", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "RangoSerialesAnulados.findByIpUsuario", query = "SELECT r FROM RangoSerialesAnulados r WHERE r.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "RangoSerialesAnulados.findByOficinaRegistroRango", query = "SELECT r FROM RangoSerialesAnulados r INNER JOIN r.codOficina o WHERE o.codOficina = :codOficina AND r.tipoRegistro = :tipoRegistro AND :serial BETWEEN r.valorInicial AND r.valorFinal")
})
public class RangoSerialesAnulados implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRangoSerialesAnulados")
    private Integer idRangoSerialesAnulados;
    
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    
    @Column(name = "valorInicial")
    private BigInteger valorInicial;
    
    @Column(name = "valorFinal")
    private BigInteger valorFinal;
    
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    @Column(name = "ipUsuario")
    private String ipUsuario;
    
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficina;
    
    @JoinColumn(name = "motivoAnulacion", referencedColumnName = "codMotivoAnulacionSerial")
    @ManyToOne(fetch = FetchType.EAGER)
    private MotivoAnulacionSerial motivoAnulacion;
    
    @Column(name = "fechaReporteRecaudos")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaReporteRecaudos;
    
    public RangoSerialesAnulados() {
    }
    
    public RangoSerialesAnulados(Integer idRangoSerialesAnulados) {
        this.idRangoSerialesAnulados = idRangoSerialesAnulados;
    }
    
    public Integer getIdRangoSerialesAnulados() {
        return idRangoSerialesAnulados;
    }
    
    public void setIdRangoSerialesAnulados(Integer idRangoSerialesAnulados) {
        this.idRangoSerialesAnulados = idRangoSerialesAnulados;
    }
    
    public String getTipoRegistro() {
        return tipoRegistro;
    }
    
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }
    
    public BigInteger getValorInicial() {
        return valorInicial;
    }
    
    public void setValorInicial(BigInteger valorInicial) {
        this.valorInicial = valorInicial;
    }
    
    public BigInteger getValorFinal() {
        return valorFinal;
    }
    
    public void setValorFinal(BigInteger valorFinal) {
        this.valorFinal = valorFinal;
    }
    
    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }
    
    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public String getIpUsuario() {
        return ipUsuario;
    }
    
    public void setIpUsuario(String ipUsuario) {
        this.ipUsuario = ipUsuario;
    }
    
    public Oficina getCodOficina() {
        return codOficina;
    }
    
    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }
    
    public MotivoAnulacionSerial getMotivoAnulacion() {
        return motivoAnulacion;
    }
    
    public void setMotivoAnulacion(MotivoAnulacionSerial motivoAnulacion) {
        this.motivoAnulacion = motivoAnulacion;
    }

    public Date getFechaReporteRecaudos() {
        return fechaReporteRecaudos;
    }

    public void setFechaReporteRecaudos(Date fechaReporteRecaudos) {
        this.fechaReporteRecaudos = fechaReporteRecaudos;
    }
    
    
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRangoSerialesAnulados != null ? idRangoSerialesAnulados.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof RangoSerialesAnulados)) {
            return false;
        }
        RangoSerialesAnulados other = (RangoSerialesAnulados) object;
        if ((this.idRangoSerialesAnulados == null && other.idRangoSerialesAnulados != null) || (this.idRangoSerialesAnulados != null && !this.idRangoSerialesAnulados.equals(other.idRangoSerialesAnulados))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.RangoSerialesAnulados[ idRangoSerialesAnulados=" + idRangoSerialesAnulados + " ]";
    }
}
