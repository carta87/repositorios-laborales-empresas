/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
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
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author 
 */
@Entity
@Table(name = "estadisticoRD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EstadisticoRD.findAll", query = "SELECT e FROM EstadisticoRD e"),
    @NamedQuery(name = "EstadisticoRD.findById", query = "SELECT e FROM EstadisticoRD e WHERE e.id = :id"),
    @NamedQuery(name = "EstadisticoRD.findByAnual", query = "SELECT e FROM EstadisticoRD e WHERE e.anual = :anual"),
    @NamedQuery(name = "EstadisticoRD.findByAnualMinimo", query = "SELECT MIN(e.anual) FROM EstadisticoRD e "),
    @NamedQuery(name = "EstadisticoRD.findByMes", query = "SELECT e FROM EstadisticoRD e WHERE e.mes = :mes"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosReportados", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosReportados = :numRegistrosReportados"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosReportadosCotejados", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosReportadosCotejados = :numRegistrosReportadosCotejados"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosReportadosNoCotejados", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosReportadosNoCotejados = :numRegistrosReportadosNoCotejados"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosCotejadosMes", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosCotejadosMes = :numRegistrosCotejadosMes"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosCotejadosRCD", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosCotejadosRCD = :numRegistrosCotejadosRCD"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosCotejadosSIRCRCD", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosCotejadosSIRCRCD = :numRegistrosCotejadosSIRCRCD"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosCotejadosNovedades", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosCotejadosNovedades = :numRegistrosCotejadosNovedades"),
    @NamedQuery(name = "EstadisticoRD.findByNumRegistrosCotejadosANI", query = "SELECT e FROM EstadisticoRD e WHERE e.numRegistrosCotejadosANI = :numRegistrosCotejadosANI"),
    @NamedQuery(name = "EstadisticoRD.findByFechaYHoraCreacion", query = "SELECT e FROM EstadisticoRD e WHERE e.fechaYHoraCreacion = :fechaYHoraCreacion"),
    @NamedQuery(name = "EstadisticoRD.findByPeriodoYCodOficina", query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual>=:anualInicial AND e.anual<=:anualFinal  AND  e.mes >=:mesInicial AND e.mes<=:mesFinal AND   e.codOficina=:CODIGO "),
    @NamedQuery(name = "EstadisticoRD.findByPeriodoYCodOficinaDepto",  query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual>=:anualInicial AND e.anual<=:anualFinal  AND  e.mes >=:mesInicial AND e.mes<=:mesFinal AND   e.codOficina=:CODIGO AND e.codOficina.depto.descripcion=:descripcionDepto"),
    @NamedQuery(name = "EstadisticoRD.findByPeriodoYCodOficinaDeptoMpio",    query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual>=:anualInicial AND e.anual<=:anualFinal  AND  e.mes >=:mesInicial AND e.mes<=:mesFinal AND   e.codOficina=:CODIGO AND e.codOficina.depto.descripcion=:descripcionDepto AND e.codOficina.mpio=:MPIO" ),
    @NamedQuery(name = "EstadisticoRD.findByPeriodo", query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual >= :anualInicial AND e.anual<= :anualFinal  AND  e.mes >= :mesInicial AND e.mes <= :mesFinal"),
    @NamedQuery(name = "EstadisticoRD.findByPeriodoDepto", query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual >= :anualInicial AND e.anual<= :anualFinal  AND  e.mes >= :mesInicial AND e.mes <= :mesFinal AND e.codOficina.depto.descripcion=:descripcionDepto" ),
    @NamedQuery(name = "EstadisticoRD.findByPeriodoDeptoMpio", query = "SELECT DISTINCT e FROM EstadisticoRD e WHERE e.anual >= :anualInicial AND e.anual<= :anualFinal  AND  e.mes >= :mesInicial AND e.mes <= :mesFinal AND e.codOficina.depto.descripcion=:descripcionDepto AND e.codOficina.mpio=:MPIO" ),
    @NamedQuery(name = "EstadisticoRD.findByMesAnualYCDocumentoCodOficina", query = "SELECT e  from EstadisticoRD  e WHERE  e.claseDocIdentidadFallecido = :claseDoc AND e.anual=:ANUAL AND e.mes=:MES AND  e.codOficina=:codOficina"),
    @NamedQuery(name = "EstadisticoRD.findByMesAnualYCodOficina", query = "SELECT e FROM EstadisticoRD e WHERE e.anual = :ANUAL AND e.mes = :MES AND e.codOficina.codOficina IN (:codOficina)"),
    @NamedQuery(name = "EstadisticoRD.findByRegReportadosPeriodoOficina", query = "SELECT e   from EstadisticoRD  e WHERE e.anual=:ANUAL AND e.mes=:MES AND e.codOficina=:CODIGO "),
    @NamedQuery(name = "EstadisticoRD.findByReporte", query = "SELECT e   from EstadisticoRD  e WHERE e.id=:ID AND  e.anual=:ANUAL AND e.mes=:MES  AND e.codOficina=:CODIGO "),
    @NamedQuery(name = "EstadisticoRD.findByUsuario", query = "SELECT e FROM EstadisticoRD e WHERE e.usuario = :usuario")
})
public class EstadisticoRD implements Serializable, Comparable<EstadisticoRD> {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "anual")
    private String anual;
    
    @Column(name = "mes")
    private String mes;
    
    @Column(name = "numRegistrosReportados")
    private BigInteger numRegistrosReportados;
    
    @Column(name = "numRegistrosReportadosCotejados")
    private BigInteger numRegistrosReportadosCotejados;
    
    @Column(name = "numRegistrosReportadosNoCotejados")
    private BigInteger numRegistrosReportadosNoCotejados;
    
    @Column(name = "numRegistrosCotejadosMes")
    private BigInteger numRegistrosCotejadosMes;
    
    @Column(name = "numRegistrosCotejadosRCD")
    private BigInteger numRegistrosCotejadosRCD;
    
    @Column(name = "numRegistrosCotejadosSIRC_RCD")
    private BigInteger numRegistrosCotejadosSIRCRCD;
    
    @Column(name = "numRegistrosCotejadosNovedades")
    private BigInteger numRegistrosCotejadosNovedades;
    
    @Column(name = "numRegistrosCotejadosANI")
    private BigInteger numRegistrosCotejadosANI;
    
    @Column(name = "fechaYHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCreacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    @JoinColumn(name = "claseDocIdentidadFallecido", referencedColumnName = "TipoDoc")
    @ManyToOne
    private TipoDocRD claseDocIdentidadFallecido;
    
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina codOficina;
    
    @Transient
    private String descripcionEstadistico;
    
    public EstadisticoRD() {
    }
    
    public EstadisticoRD(Long id) {
        this.id = id;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getAnual() {
        return anual;
    }
    
    public void setAnual(String anual) {
        this.anual = anual;
    }
    
    public String getMes() {
        return mes;
    }
    
    public void setMes(String mes) {
        this.mes = mes;
    }
    
    public BigInteger getNumRegistrosReportados() {
        return numRegistrosReportados;
    }
    
    public void setNumRegistrosReportados(BigInteger numRegistrosReportados) {
        this.numRegistrosReportados = numRegistrosReportados;
    }
    
    public BigInteger getNumRegistrosReportadosCotejados() {
        return numRegistrosReportadosCotejados;
    }
    
    public void setNumRegistrosReportadosCotejados(BigInteger numRegistrosReportadosCotejados) {
        this.numRegistrosReportadosCotejados = numRegistrosReportadosCotejados;
    }
    
    public BigInteger getNumRegistrosReportadosNoCotejados() {
        return numRegistrosReportadosNoCotejados;
    }
    
    public void setNumRegistrosReportadosNoCotejados(BigInteger numRegistrosReportadosNoCotejados) {
        this.numRegistrosReportadosNoCotejados = numRegistrosReportadosNoCotejados;
    }
    
    public BigInteger getNumRegistrosCotejadosMes() {
        return numRegistrosCotejadosMes;
    }
    
    public void setNumRegistrosCotejadosMes(BigInteger numRegistrosCotejadosMes) {
        this.numRegistrosCotejadosMes = numRegistrosCotejadosMes;
    }
    
    public BigInteger getNumRegistrosCotejadosRCD() {
        return numRegistrosCotejadosRCD;
    }
    
    public void setNumRegistrosCotejadosRCD(BigInteger numRegistrosCotejadosRCD) {
        this.numRegistrosCotejadosRCD = numRegistrosCotejadosRCD;
    }
    
    public BigInteger getNumRegistrosCotejadosSIRCRCD() {
        return numRegistrosCotejadosSIRCRCD;
    }
    
    public void setNumRegistrosCotejadosSIRCRCD(BigInteger numRegistrosCotejadosSIRCRCD) {
        this.numRegistrosCotejadosSIRCRCD = numRegistrosCotejadosSIRCRCD;
    }
    
    public BigInteger getNumRegistrosCotejadosNovedades() {
        return numRegistrosCotejadosNovedades;
    }
    
    public void setNumRegistrosCotejadosNovedades(BigInteger numRegistrosCotejadosNovedades) {
        this.numRegistrosCotejadosNovedades = numRegistrosCotejadosNovedades;
    }
    
    public BigInteger getNumRegistrosCotejadosANI() {
        return numRegistrosCotejadosANI;
    }
    
    public void setNumRegistrosCotejadosANI(BigInteger numRegistrosCotejadosANI) {
        this.numRegistrosCotejadosANI = numRegistrosCotejadosANI;
    }
    
    public Date getFechaYHoraCreacion() {
        return fechaYHoraCreacion;
    }
    
    public void setFechaYHoraCreacion(Date fechaYHoraCreacion) {
        this.fechaYHoraCreacion = fechaYHoraCreacion;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public TipoDocRD getClaseDocIdentidadFallecido() {
        return claseDocIdentidadFallecido;
    }
    
    public void setClaseDocIdentidadFallecido(TipoDocRD claseDocIdentidadFallecido) {
        this.claseDocIdentidadFallecido = claseDocIdentidadFallecido;
    }
    
    public Oficina getCodOficina() {
        return codOficina;
    }
    
    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }
    
    public String getDescripcionEstadistico() {
        return descripcionEstadistico;
    }
    
    public void setDescripcionEstadistico(String descripcionEstadistico) {
        this.descripcionEstadistico = descripcionEstadistico;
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
        if (!(object instanceof EstadisticoRD)) {
            return false;
        }
        EstadisticoRD other = (EstadisticoRD) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EstadisticoRD[ id=" + id + " ]";
    }
    
    @Override
    public int compareTo(EstadisticoRD t) { 
       return this.descripcionEstadistico.compareToIgnoreCase(t.descripcionEstadistico);
    }
}
