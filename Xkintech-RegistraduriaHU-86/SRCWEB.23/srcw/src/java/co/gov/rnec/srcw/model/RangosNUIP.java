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
 * <p>
 * </p>
 * <p>Fecha de Creación: 7/06/2013</p>
 * 
 * <p>Modificado
 * <br>MANUEL FERNANDO SOTO REY 29-08-2017 
 * <br>Se crean consulta findByComentario y findByEstadoEditar.
 * <br>Se crea variable comentario con el respectivo GET y SET.</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "rangosNUIP")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "RangosNUIP.findAll", query = "SELECT r FROM RangosNUIP r"),
    @NamedQuery(name = "RangosNUIP.findByIdRangosNUIP", query = "SELECT r FROM RangosNUIP r WHERE r.idRangosNUIP = :idRangosNUIP"),
    @NamedQuery(name = "RangosNUIP.findByValorInicial", query = "SELECT r FROM RangosNUIP r WHERE r.valorInicial = :valorInicial"),
    @NamedQuery(name = "RangosNUIP.findByValorFinal", query = "SELECT r FROM RangosNUIP r WHERE r.valorFinal = :valorFinal"),
    @NamedQuery(name = "RangosNUIP.findByEstadoRango", query = "SELECT r FROM RangosNUIP r WHERE r.estadoRango = :estadoRango"),
    @NamedQuery(name = "RangosNUIP.findByUltimoNUIPUtilizado", query = "SELECT r FROM RangosNUIP r WHERE r.ultimoNUIPUtilizado = :ultimoNUIPUtilizado"),
    @NamedQuery(name = "RangosNUIP.findByResolucionAdjudicacion", query = "SELECT r FROM RangosNUIP r WHERE r.resolucionAdjudicacion = :resolucionAdjudicacion"),
    @NamedQuery(name = "RangosNUIP.findByFechaResolucionAdjudicacion", query = "SELECT r FROM RangosNUIP r WHERE r.fechaResolucionAdjudicacion = :fechaResolucionAdjudicacion"),
    @NamedQuery(name = "RangosNUIP.findByResolucionCancelacion", query = "SELECT r FROM RangosNUIP r WHERE r.resolucionCancelacion = :resolucionCancelacion"),
    @NamedQuery(name = "RangosNUIP.findByFechaResolucionCancelacion", query = "SELECT r FROM RangosNUIP r WHERE r.fechaResolucionCancelacion = :fechaResolucionCancelacion"),
    @NamedQuery(name = "RangosNUIP.findByResolucionTransferencia", query = "SELECT r FROM RangosNUIP r WHERE r.resolucionTransferencia = :resolucionTransferencia"),
    @NamedQuery(name = "RangosNUIP.findByFechaResolucionTransferencia", query = "SELECT r FROM RangosNUIP r WHERE r.fechaResolucionTransferencia = :fechaResolucionTransferencia"),
    @NamedQuery(name = "RangosNUIP.findByConceptoCierre", query = "SELECT r FROM RangosNUIP r WHERE r.conceptoCierre = :conceptoCierre"),
    @NamedQuery(name = "RangosNUIP.findByFormaIngresoRango", query = "SELECT r FROM RangosNUIP r WHERE r.formaIngresoRango = :formaIngresoRango"),
    @NamedQuery(name = "RangosNUIP.findByFechaYHoraGrabacion", query = "SELECT r FROM RangosNUIP r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "RangosNUIP.findByUsuario", query = "SELECT r FROM RangosNUIP r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "RangosNUIP.findByIpUsuario", query = "SELECT r FROM RangosNUIP r WHERE r.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "RangosNUIP.findByOficinaEstadoFchAdjuAdjudicacionFchTransferencia", query = "SELECT r FROM RangosNUIP r INNER JOIN r.codOficina o WHERE r.estadoRango = :estadoRango AND o.codOficina = :codOficina ORDER BY IFNULL(r.fechaResolucionAdjudicacion, r.fechaResolucionTransferencia) ASC, r.valorInicial ASC"),
    @NamedQuery(name = "RangosNUIP.findByOficinaEstadoRango", query = "SELECT r FROM RangosNUIP r WHERE r.estadoRango = :estadoRango AND r.codOficina.codOficina = :codigoOficina"),
    @NamedQuery(name = "RangosNUIP.findByCodOficina", query = "SELECT r FROM RangosNUIP r WHERE r.codOficina.codOficina = :codOficina"),
    @NamedQuery(name = "RangosNUIP.findByRangoNuevo", query = "SELECT r FROM RangosNUIP r WHERE r.valorInicial <= :valor AND r.valorFinal >= :valor "),
    @NamedQuery(name = "RangosNUIP.findByRangoNuevoCont", query = "SELECT r FROM RangosNUIP r WHERE r.valorInicial >= :valor1 AND r.valorFinal <= :valor2 "),
    @NamedQuery(name = "RangosNUIP.findByRangoEditar", query = "SELECT r FROM RangosNUIP r WHERE r.valorInicial <= :valor AND r.valorFinal >= :valor AND r.idRangosNUIP <> :id"),
    @NamedQuery(name = "RangosNUIP.findByRangoEditarCont", query = "SELECT r FROM RangosNUIP r WHERE r.valorInicial >= :valor1 AND r.valorFinal <= :valor2 AND r.idRangosNUIP <> :id"),
    @NamedQuery(name = "RangosNUIP.findByOficinaInEstadoRango", query = "SELECT r FROM RangosNUIP r WHERE r.estadoRango IN (:estadoRango) AND r.codOficina.codOficina = :codigoOficina"),
    @NamedQuery(name = "RangosNUIP.findByComentario", query = "SELECT r FROM RangosNUIP r WHERE r.comentario = :comentario"),
    @NamedQuery(name = "RangosNUIP.findByEstadoEditar", query = "SELECT r FROM RangosNUIP r WHERE r.estadoRango = :estadoRango AND r.codOficina.codOficina = :codigoOficina AND r.idRangosNUIP <> :id")

})
public class RangosNUIP implements Serializable {

    private static final long serialVersionUID = 11000017L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRangosNUIP")
    private BigInteger idRangosNUIP;

    @Basic(optional = false)
    @Column(name = "valorInicial")
    private BigInteger valorInicial;

    @Basic(optional = false)
    @Column(name = "valorFinal")
    private BigInteger valorFinal;

    @Column(name = "estadoRango")
    private String estadoRango;

    @Column(name = "ultimoNUIPUtilizado")
    private BigInteger ultimoNUIPUtilizado;

    @Column(name = "resolucionAdjudicacion")
    private String resolucionAdjudicacion;

    @Column(name = "fechaResolucionAdjudicacion")
    @Temporal(TemporalType.DATE)
    private Date fechaResolucionAdjudicacion;

    @Column(name = "comentario")
    private String comentario;
    
    @Column(name = "resolucionCancelacion")
    private String resolucionCancelacion;

    @Column(name = "fechaResolucionCancelacion")
    @Temporal(TemporalType.DATE)
    private Date fechaResolucionCancelacion;

    @Column(name = "resolucionTransferencia")
    private String resolucionTransferencia;

    @Column(name = "fechaResolucionTransferencia")
    @Temporal(TemporalType.DATE)
    private Date fechaResolucionTransferencia;
        
    @Column(name = "conceptoCierre")
    private String conceptoCierre;

    @Column(name = "formaIngresoRango")
    private String formaIngresoRango;

    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "ipUsuario")
    private String ipUsuario;

    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Oficina codOficina;

    @Column(name = "observaciones")
    private String observaciones;

    public RangosNUIP() {
    }

    public RangosNUIP(BigInteger idRangosNUIP) {
        this.idRangosNUIP = idRangosNUIP;
    }

    public RangosNUIP(BigInteger idRangosNUIP, BigInteger valorInicial, BigInteger valorFinal) {
        this.idRangosNUIP = idRangosNUIP;
        this.valorInicial = valorInicial;
        this.valorFinal = valorFinal;
    }

    public BigInteger getIdRangosNUIP() {
        return idRangosNUIP;
    }

    public void setIdRangosNUIP(BigInteger idRangosNUIP) {
        this.idRangosNUIP = idRangosNUIP;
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

    public String getEstadoRango() {
        return estadoRango;
    }

    public void setEstadoRango(String estadoRango) {
        this.estadoRango = estadoRango;
    }

    public BigInteger getUltimoNUIPUtilizado() {
        return ultimoNUIPUtilizado;
    }

    public void setUltimoNUIPUtilizado(BigInteger ultimoNUIPUtilizado) {
        this.ultimoNUIPUtilizado = ultimoNUIPUtilizado;
    }

    public String getResolucionAdjudicacion() {
        return resolucionAdjudicacion;
    }

    public void setResolucionAdjudicacion(String resolucionAdjudicacion) {
        this.resolucionAdjudicacion = resolucionAdjudicacion;
    }

    public Date getFechaResolucionAdjudicacion() {
        return fechaResolucionAdjudicacion;
    }

    public void setFechaResolucionAdjudicacion(Date fechaResolucionAdjudicacion) {
        this.fechaResolucionAdjudicacion = fechaResolucionAdjudicacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
    
    public String getResolucionCancelacion() {
        return resolucionCancelacion;
    }

    public void setResolucionCancelacion(String resolucionCancelacion) {
        this.resolucionCancelacion = resolucionCancelacion;
    }

    public Date getFechaResolucionCancelacion() {
        return fechaResolucionCancelacion;
    }

    public void setFechaResolucionCancelacion(Date fechaResolucionCancelacion) {
        this.fechaResolucionCancelacion = fechaResolucionCancelacion;
    }

    public String getResolucionTransferencia() {
        return resolucionTransferencia;
    }

    public void setResolucionTransferencia(String resolucionTransferencia) {
        this.resolucionTransferencia = resolucionTransferencia;
    }

    public Date getFechaResolucionTransferencia() {
        return fechaResolucionTransferencia;
    }

    public void setFechaResolucionTransferencia(Date fechaResolucionTransferencia) {
        this.fechaResolucionTransferencia = fechaResolucionTransferencia;
    }
       
    public String getConceptoCierre() {
        return conceptoCierre;
    }

    public void setConceptoCierre(String conceptoCierre) {
        this.conceptoCierre = conceptoCierre;
    }

    public String getFormaIngresoRango() {
        return formaIngresoRango;
    }

    public void setFormaIngresoRango(String formaIngresoRango) {
        this.formaIngresoRango = formaIngresoRango;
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

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRangosNUIP != null ? idRangosNUIP.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof RangosNUIP)) {
            return false;
        }
        RangosNUIP other = (RangosNUIP) object;
        if ((this.idRangosNUIP == null && other.idRangosNUIP != null) || (this.idRangosNUIP != null && !this.idRangosNUIP.equals(other.idRangosNUIP))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.RangosNUIP[ idRangosNUIP=" + idRangosNUIP + " ]";
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

}
