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
 * @author IDSYSTEM
 */
@Entity
@Table(name = "estadisticoConsultaConvenio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EstadisticoConsultaConvenio.findAll", query = "SELECT e FROM EstadisticoConsultaConvenio e"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findById", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.id = :id"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByTipoconsulta", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.tipoconsulta = :tipoconsulta"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByCodigoEntidad", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.codigoEntidad = :codigoEntidad"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByClaseConsulta", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.claseConsulta = :claseConsulta"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByTablasConsulta", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.tablasConsulta = :tablasConsulta"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByPeriodo", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.periodo = :periodo"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByNumeroConsultas", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.numeroConsultas = :numeroConsultas"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByTotalRegistros", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.totalRegistros = :totalRegistros"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByTotalRegistrosEncontrados", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.totalRegistrosEncontrados = :totalRegistrosEncontrados"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByTotalRegistrosNoEncontrados", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.totalRegistrosNoEncontrados = :totalRegistrosNoEncontrados"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByPeriodoYTablaRD", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.periodo BETWEEN :INICIO AND :FIN AND e.tablasConsulta LIKE '%RD%'"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByPeriodoYTablaSistema", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.periodo BETWEEN :INICIO AND :FIN AND e.tablasConsulta NOT IN ('RD')"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByFechaYHoraCreacion", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.fechaYHoraCreacion = :fechaYHoraCreacion"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByConsultasEfectuadas", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.tipoconsulta=:TIPOCONSULTA AND e.codigoEntidad=:CODIGOENTIDAD AND e.periodo BETWEEN :INICIO AND :FIN AND e.claseConsulta LIKE :CLASECONSULTA"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByConsultasEfectuadasMes",query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.tipoconsulta=:TIPOCONSULTA AND e.codigoEntidad=:CODIGOENTIDAD AND e.claseConsulta LIKE :CLASECONSULTA  AND e.periodo BETWEEN :INICIO AND :FIN"),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByPeriodoMinimo", query = "SELECT MIN(e.periodo) FROM EstadisticoConsultaConvenio e "),
    @NamedQuery(name = "EstadisticoConsultaConvenio.findByUsuario", query = "SELECT e FROM EstadisticoConsultaConvenio e WHERE e.usuario = :usuario")
})
public class EstadisticoConsultaConvenio implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "tipoEntidad")
    private String tipoEntidad;
    
    @Column(name = "tipoconsulta")
    private String tipoconsulta;
    
    @Column(name = "codigoEntidad")
    private Integer codigoEntidad;
    
    @Column(name = "claseConsulta")
    private String claseConsulta;
    
    @Column(name = "tablasConsulta")
    private String tablasConsulta;
    
    @Column(name = "periodo")
    @Temporal(TemporalType.DATE)
    private Date periodo;
    
    @Column(name = "numeroConsultas")
    private BigInteger numeroConsultas;
    
    @Column(name = "totalRegistros")
    private BigInteger totalRegistros;
    
    @Column(name = "totalRegistrosEncontrados")
    private BigInteger totalRegistrosEncontrados;
    
    @Column(name = "totalRegistrosNoEncontrados")
    private BigInteger totalRegistrosNoEncontrados;
    
    @Column(name = "fechaYHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCreacion;
    
    @Column(name = "usuario")
    private String usuario;

    public EstadisticoConsultaConvenio() {
    }

    public EstadisticoConsultaConvenio(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipoconsulta() {
        return tipoconsulta;
    }

    public void setTipoconsulta(String tipoconsulta) {
        this.tipoconsulta = tipoconsulta;
    }

    public Integer getCodigoEntidad() {
        return codigoEntidad;
    }

    public void setCodigoEntidad(Integer codigoEntidad) {
        this.codigoEntidad = codigoEntidad;
    }

    public String getClaseConsulta() {
        return claseConsulta;
    }

    public void setClaseConsulta(String claseCconsulta) {
        this.claseConsulta = claseCconsulta;
    }

    public String getTablasConsulta() {
        return tablasConsulta;
    }

    public void setTablasConsulta(String tablasConsulta) {
        this.tablasConsulta = tablasConsulta;
    }

    public Date getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Date periodo) {
        this.periodo = periodo;
    }

    public BigInteger getNumeroConsultas() {
        return numeroConsultas;
    }

    public void setNumeroConsultas(BigInteger numeroConsultas) {
        this.numeroConsultas = numeroConsultas;
    }

    public BigInteger getTotalRegistros() {
        return totalRegistros;
    }

    public void setTotalRegistros(BigInteger totalRegistros) {
        this.totalRegistros = totalRegistros;
    }

    public BigInteger getTotalRegistrosEncontrados() {
        return totalRegistrosEncontrados;
    }

    public void setTotalRegistrosEncontrados(BigInteger totalRegistrosEncontrados) {
        this.totalRegistrosEncontrados = totalRegistrosEncontrados;
    }

    public BigInteger getTotalRegistrosNoEncontrados() {
        return totalRegistrosNoEncontrados;
    }

    public void setTotalRegistrosNoEncontrados(BigInteger totalRegistrosNoEncontrados) {
        this.totalRegistrosNoEncontrados = totalRegistrosNoEncontrados;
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

    /**
     * @return the tipoEntidad
     */
    public String getTipoEntidad() {
        return tipoEntidad;
    }

    /**
     * @param tipoEntidad the tipoEntidad to set
     */
    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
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
        if (!(object instanceof EstadisticoConsultaConvenio)) {
            return false;
        }
        EstadisticoConsultaConvenio other = (EstadisticoConsultaConvenio) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EstadisticoConsultaConvenio[ id=" + id + " ]";
    }
}
