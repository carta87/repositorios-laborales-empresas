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
 * <p>Fecha de Creación: 11/06/2013</p>
 * 
 * <p>Modificado
 * <br>MANUEL FERNANDO SOTO REY 29-08-2017 
 * <br>Se Modifican consultas findByRangoNuevo, findByRangoNuevoCont, 
 * findByRangoEditar, findByRangoEditarCont, findByOficinaRegistroEstado.
 * <br>Se crean consultas findByEstadoEditar y findByRangoValorInTipoRegistro
 * <br>Se crea variable comentario con el respectivo GET y SET.</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "sircSerial")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircSerial.findAll", query = "SELECT s FROM SircSerial s"),
    @NamedQuery(name = "SircSerial.findByIdSIRCSerial", query = "SELECT s FROM SircSerial s WHERE s.idSIRCSerial = :idSIRCSerial"),
    @NamedQuery(name = "SircSerial.findByTipoRegistro", query = "SELECT s FROM SircSerial s WHERE s.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "SircSerial.findByValorInicial", query = "SELECT s FROM SircSerial s WHERE s.valorInicial = :valorInicial"),
    @NamedQuery(name = "SircSerial.findByValorFinal", query = "SELECT s FROM SircSerial s WHERE s.valorFinal = :valorFinal"),
    @NamedQuery(name = "SircSerial.findByEstadoRango", query = "SELECT s FROM SircSerial s WHERE s.estadoRango = :estadoRango"),
    @NamedQuery(name = "SircSerial.findByCantSerialesUtilizados", query = "SELECT s FROM SircSerial s WHERE s.cantSerialesUtilizados = :cantSerialesUtilizados"),
    @NamedQuery(name = "SircSerial.findByNumDocAdjudicacion", query = "SELECT s FROM SircSerial s WHERE s.numDocAdjudicacion = :numDocAdjudicacion"),
    @NamedQuery(name = "SircSerial.findByFechaDocAdjudicacion", query = "SELECT s FROM SircSerial s WHERE s.fechaDocAdjudicacion = :fechaDocAdjudicacion"),
    @NamedQuery(name = "SircSerial.findByComentario", query = "SELECT s FROM SircSerial s WHERE s.comentario = :comentario"),
    @NamedQuery(name = "SircSerial.findByFechaYHoraGrabacion", query = "SELECT s FROM SircSerial s WHERE s.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "SircSerial.findByUsuario", query = "SELECT s FROM SircSerial s WHERE s.usuario = :usuario"),
    @NamedQuery(name = "SircSerial.findByIpUsuario", query = "SELECT s FROM SircSerial s WHERE s.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "SircSerial.findByCodOficina", query = "SELECT s FROM SircSerial s WHERE s.codOficina.codOficina = :codOficina"),
    @NamedQuery(name = "SircSerial.findByRangoNuevo", query = "SELECT s FROM SircSerial s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "SircSerial.findByRangoNuevoCont", query = "SELECT s FROM SircSerial s WHERE s.valorInicial >= :valor1 AND s.valorFinal <= :valor2 AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "SircSerial.findByRangoEditar", query = "SELECT s FROM SircSerial s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.idSIRCSerial <> :id AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "SircSerial.findByRangoEditarCont", query = "SELECT s FROM SircSerial s WHERE s.valorInicial >= :valor1 AND s.valorFinal <= :valor2 AND s.idSIRCSerial <> :id AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "SircSerial.findByOficinaRegistroEstado", query = "SELECT s FROM SircSerial s INNER JOIN s.codOficina o WHERE s.estadoRango = :estadoRango AND o.codOficina = :codOficina AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "SircSerial.findByEstadoEditar", query = "SELECT s FROM SircSerial s WHERE s.estadoRango = :estadoRango AND s.codOficina.codOficina = :codOficina AND s.tipoRegistro = :tipoRegistro AND s.idSIRCSerial <> :id "),   
    @NamedQuery(name = "SircSerial.findByRangoValorInTipoRegistro", query = "SELECT s FROM SircSerial s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.tipoRegistro IN ('RCN','RCM','RCD')")     
})
public class SircSerial implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idSIRCSerial")
    private Long idSIRCSerial;

    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficina;

    @Column(name = "tipoRegistro")
    private String tipoRegistro;

    @Column(name = "valorInicial")
    private BigInteger valorInicial;

    @Column(name = "valorFinal")
    private BigInteger valorFinal;

    @Column(name = "estadoRango")
    private String estadoRango;

    @Column(name = "cantSerialesUtilizados")
    private BigInteger cantSerialesUtilizados;

    @Column(name = "numDocAdjudicacion")
    private String numDocAdjudicacion;

    @Column(name = "fechaDocAdjudicacion")
    @Temporal(TemporalType.DATE)
    private Date fechaDocAdjudicacion;

    @Column(name = "comentario")
    private String comentario;

    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "ipUsuario")
    private String ipUsuario;

    public SircSerial() {
    }

    public SircSerial(Long idSIRCSerial) {
        this.idSIRCSerial = idSIRCSerial;
    }

    public Long getIdSIRCSerial() {
        return idSIRCSerial;
    }

    public void setIdSIRCSerial(Long idSIRCSerial) {
        this.idSIRCSerial = idSIRCSerial;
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

    public String getEstadoRango() {
        return estadoRango;
    }

    public void setEstadoRango(String estadoRango) {
        this.estadoRango = estadoRango;
    }

    public BigInteger getCantSerialesUtilizados() {
        return cantSerialesUtilizados;
    }

    public void setCantSerialesUtilizados(BigInteger cantSerialesUtilizados) {
        this.cantSerialesUtilizados = cantSerialesUtilizados;
    }

    public String getNumDocAdjudicacion() {
        return numDocAdjudicacion;
    }

    public void setNumDocAdjudicacion(String numDocAdjudicacion) {
        this.numDocAdjudicacion = numDocAdjudicacion;
    }

    public Date getFechaDocAdjudicacion() {
        return fechaDocAdjudicacion;
    }

    public void setFechaDocAdjudicacion(Date fechaDocAdjudicacion) {
        this.fechaDocAdjudicacion = fechaDocAdjudicacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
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
        hash += (idSIRCSerial != null ? idSIRCSerial.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SircSerial)) {
            return false;
        }
        SircSerial other = (SircSerial) object;
        if ((this.idSIRCSerial == null && other.idSIRCSerial != null) || (this.idSIRCSerial != null && !this.idSIRCSerial.equals(other.idSIRCSerial))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SircSerial[ idSIRCSerial=" + idSIRCSerial + " ]";
    }
}
