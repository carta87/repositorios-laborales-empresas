/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 19/04/2013
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "oficina")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Oficina.findAll", query = "SELECT o FROM Oficina o ORDER BY o.codOficina"),
    @NamedQuery(name = "Oficina.findByCodOficina", query = "SELECT o FROM Oficina o WHERE o.codOficina = :codOficina"),
    @NamedQuery(name = "Oficina.findByDescripcion", query = "SELECT o FROM Oficina o WHERE o.descripcion = :descripcion"),
    @NamedQuery(name = "Oficina.findByCondOficinaAndDescripcion", query = "SELECT o FROM Oficina o WHERE o.codOficina = :codOficina AND o.descripcion = :descripcion"),
    @NamedQuery(name = "Oficina.findByMpio", query = "SELECT o FROM Oficina o WHERE o.mpio = :mpio"),
    @NamedQuery(name = "Oficina.findByTipoOficinaAndPaisAndDepartamento", query = "SELECT o FROM Oficina o WHERE o.tipoOficina.tipoOficina = :tipoOficina AND o.pais.codPais = :pais AND o.depto.codDepto = :departamento ORDER BY o.descripcion ASC"),
    @NamedQuery(name = "Oficina.findByOficinaAutoriza", query = "SELECT o FROM Oficina o WHERE o.codOficinaAutoriza = :oficinaAutoriza ORDER BY o.descripcion ASC"),
    @NamedQuery(name = "Oficina.findByTipoOficina", query = "SELECT o FROM Oficina o WHERE o.tipoOficina.tipoOficina = :tipoOficina ORDER BY o.descripcion ASC"),
    @NamedQuery(name = "Oficina.findByTipoOficinaSinOficinaAutoriza", query = "SELECT o FROM Oficina o WHERE o.tipoOficina.tipoOficina = :tipo AND (o.codOficinaAutoriza IS NULL OR o.codOficinaAutoriza = :oficinaAutoriza) ORDER BY o.descripcion ASC"),
    @NamedQuery(name = "Oficina.findByTiposOficina", query = "SELECT o FROM Oficina o WHERE o.tipoOficina.tipoOficina IN (:tiposOficina) ORDER BY o.descripcion ASC"), 
    @NamedQuery(name = "Oficina.findByTipoOficinaEIgnorarOficinas", query = "SELECT o FROM Oficina o WHERE o.tipoOficina.tipoOficina IN (:tiposOficina) AND o.codOficina NOT IN (:oficinasIgnorar) ORDER BY o.descripcion ASC")
})
public class Oficina implements Serializable, Comparable<Oficina> {
    private static final long serialVersionUID = 11000009L;
    
    @Basic(optional = false)
    @Column(name = "Id")
    private long id;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codOficina")
    private String codOficina;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @Column(name = "esMovil")
    private boolean esMovil;
    
    @Column(name = "tieneMovil")
    private boolean tieneMovil;
    
    @Column(name = "mpio")
    private Integer mpio;
    
    @Column(name = "funcionarioResponsable")
    private String funcionarioResponsable;
    
    @JoinColumn(name = "pais", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais pais;
    
    @JoinColumn(name = "depto", referencedColumnName = "codDepto")
    @ManyToOne(fetch = FetchType.EAGER)
    private Depto depto;
    
    @JoinColumn(name = "tipoOficina", referencedColumnName = "tipoOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoOficina tipoOficina;
    
    @OneToMany(mappedBy = "codOficina", fetch = FetchType.LAZY)
    private List<SircSerial> sircSerialList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "codOficina", fetch = FetchType.LAZY)
    private List<RangosNUIP> rangosNUIPList;
    
    @OneToMany(mappedBy = "codOficina", fetch = FetchType.LAZY)
    private List<RangoSerialesAnulados> rangoSerialesAnuladosList;
    
    @OneToMany(mappedBy = "codOficina")
    private List<EstadisticoReportesRCN> estadisticoReportesRCNList;
    
    @OneToMany(mappedBy = "codOficina")
    private List<EstadisticoReportesRCM> estadisticoReportesRCMList;
    
    @OneToMany(mappedBy = "codOficina")
    private List<EstadisticoReportesRCD> estadisticoReportesRCDList;
    
    @OneToMany(mappedBy = "codOficina", fetch = FetchType.LAZY)
    private List<OficinaCertificacion> oficinaCertificacionList;
    
    @OneToMany(mappedBy = "codOficina")
    private Collection<EstadisticoRD> estadisticoRDCollection;
    
    @OneToMany(mappedBy = "codOficina", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "codOficinaRCM", cascade = CascadeType.ALL)
    private List<Rcm>rcmList;
    
    @Column(name = "inicioAsignacionNuipNumero")
    @Temporal(TemporalType.DATE)
    private Date inicioAsignacionNuipNumero;
    
    @Column(name = "codOfiAutoriza")
    private String codOficinaAutoriza;
    
    @Column(name = "correo")
    private String correo;
    
    @Column(name = "valorCertificado")
    private BigDecimal valorCertificado;
    
    @Basic(optional = false)
    @Column(name = "consecutivoRecaudo")
    private int consecutivoRecaudo;
    
    @Column(name = "correoOperaciones")
    private String correoOperaciones;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idOficina", fetch = FetchType.LAZY)
    private List<SgrUsuario> sgrUsuarioList;

    @XmlTransient
    public List<Rcm> getRcmList() {
        return rcmList;
    }

    public void setRcmList(List<Rcm> rcmList) {
        this.rcmList = rcmList;
    }
    
    
    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }

    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }

    @Transient
    private String mpioDescripcion;
    
    public Oficina() {
    }

    public Oficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isEsMovil() {
        return esMovil;
    }

    public void setEsMovil(boolean esMovil) {
        this.esMovil = esMovil;
    }

    public boolean isTieneMovil() {
        return tieneMovil;
    }

    public void setTieneMovil(boolean tieneMovil) {
        this.tieneMovil = tieneMovil;
    }

    public Integer getMpio() {
        return mpio;
    }

    public void setMpio(Integer mpio) {
        this.mpio = mpio;
    }

    public Pais getPais() {
        return pais;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public Depto getDepto() {
        return depto;
    }

    public void setDepto(Depto depto) {
        this.depto = depto;
    }
    
    public TipoOficina getTipoOficina() {
        return tipoOficina;
    }
    
    public String getTipoOficinaRCM(){
        return tipoOficina.getTipoOficina();
    }
    
    public void setTipoOficina(TipoOficina tipoOficina) {
        this.tipoOficina = tipoOficina;
    }
    
    public String getFuncionarioResponsable() {
        return funcionarioResponsable;
    }
    
    public void setFuncionarioResponsable(String funcionarioResponsable) {
        this.funcionarioResponsable = funcionarioResponsable;
    }
    
    @XmlTransient
    public List<SircSerial> getSircSerialList() {
        return sircSerialList;
    }
    
    public void setSircSerialList(List<SircSerial> sircSerialList) {
        this.sircSerialList = sircSerialList;
    }
    
    @XmlTransient
    public List<RangosNUIP> getRangosNUIPList() {
        return rangosNUIPList;
    }
    
    public void setRangosNUIPList(List<RangosNUIP> rangosNUIPList) {
        this.rangosNUIPList = rangosNUIPList;
    }

    @XmlTransient
    public List<RangoSerialesAnulados> getRangoSerialesAnuladosList() {
        return rangoSerialesAnuladosList;
    }

    public void setRangoSerialesAnuladosList(List<RangoSerialesAnulados> rangoSerialesAnuladosList) {
        this.rangoSerialesAnuladosList = rangoSerialesAnuladosList;
    }

    @XmlTransient
    public List<OficinaCertificacion> getOficinaCertificacionList() {
        return oficinaCertificacionList;
    }

    public void setOficinaCertificacionList(List<OficinaCertificacion> oficinaCertificacionList) {
        this.oficinaCertificacionList = oficinaCertificacionList;
    }
    
    @XmlTransient
    public List<EstadisticoReportesRCN> getEstadisticoReportesRCNList() {
        return estadisticoReportesRCNList;
    }

    public void setEstadisticoReportesRCNList(List<EstadisticoReportesRCN> estadisticoReportesRCNList) {
        this.estadisticoReportesRCNList = estadisticoReportesRCNList;
    }

    @XmlTransient
    public List<EstadisticoReportesRCM> getEstadisticoReportesRCMList() {
        return estadisticoReportesRCMList;
    }
    
    public void setEstadisticoReportesRCMList(List<EstadisticoReportesRCM> estadisticoReportesRCMList) {
        this.estadisticoReportesRCMList = estadisticoReportesRCMList;
    }
    
    @XmlTransient
    public List<EstadisticoReportesRCD> getEstadisticoReportesRCDList() {
        return estadisticoReportesRCDList;
    }
    
    public void setEstadisticoReportesRCDList(List<EstadisticoReportesRCD> estadisticoReportesRCDList) {
        this.estadisticoReportesRCDList = estadisticoReportesRCDList;
    }
    
    public String getMpioDescripcion() {
        return mpioDescripcion;
    }
    
    public void setMpioDescripcion(String mpioDescripcion) {
        this.mpioDescripcion = mpioDescripcion;
    }
    
    @Override
    public int compareTo(Oficina t) { 
        if(this.descripcion.compareToIgnoreCase(t.descripcion)==0)
            return 0;
        if(this.descripcion.compareToIgnoreCase(t.descripcion)<0)
            return -1;
        return 1;
    }
    
    @XmlTransient
    public Collection<EstadisticoRD> getEstadisticoRDCollection() {
        return estadisticoRDCollection;
    }
    
    public void setEstadisticoRDCollection(Collection<EstadisticoRD> estadisticoRDCollection) {
        this.estadisticoRDCollection = estadisticoRDCollection;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codOficina != null ? codOficina.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Oficina)) {
            return false;
        }
        Oficina other = (Oficina) object;
        if ((this.codOficina == null && other.codOficina != null) 
                || (this.codOficina != null && !this.codOficina.equals(other.codOficina))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Oficina[ codOficina=" + codOficina + " ]";
    }

    public Date getInicioAsignacionNuipNumero() {
        return inicioAsignacionNuipNumero;
    }

    public void setInicioAsignacionNuipNumero(Date inicioAsignacionNuipNumero) {
        this.inicioAsignacionNuipNumero = inicioAsignacionNuipNumero;
    }

    public String getCodOficinaAutoriza() {
        return codOficinaAutoriza;
    }

    public void setCodOficinaAutoriza(String codOficinaAutoriza) {
        this.codOficinaAutoriza = codOficinaAutoriza;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }


    public BigDecimal getValorCertificado() {
        return valorCertificado;
    }

    public void setValorCertificado(BigDecimal valorCertificado) {
        this.valorCertificado = valorCertificado;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getConsecutivoRecaudo() {
        return consecutivoRecaudo;
    }

    public void setConsecutivoRecaudo(int consecutivoRecaudo) {
        this.consecutivoRecaudo = consecutivoRecaudo;
    }
    
    public String getCorreoOperaciones() {
        return correoOperaciones;
    }
    
    public void setCorreoOperaciones(String correoOperaciones) {
        this.correoOperaciones = correoOperaciones;
    }
    
    @XmlTransient
    public List<SgrUsuario> getSgrUsuarioList() {
        return sgrUsuarioList;
    }

    public void setSgrUsuarioList(List<SgrUsuario> sgrUsuarioList) {
        this.sgrUsuarioList = sgrUsuarioList;
    }
}
