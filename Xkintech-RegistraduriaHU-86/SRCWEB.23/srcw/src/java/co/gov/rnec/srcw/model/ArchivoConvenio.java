/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "archivoConvenio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ArchivoConvenio.findAll", query = "SELECT a FROM ArchivoConvenio a"),
    @NamedQuery(name = "ArchivoConvenio.findById", query = "SELECT a FROM ArchivoConvenio a WHERE a.id = :id"),
    @NamedQuery(name = "ArchivoConvenio.findByNombreArchivo", query = "SELECT a FROM ArchivoConvenio a WHERE a.nombreArchivo = :nombreArchivo"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraCargue", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraCargue = :fechaYHoraCargue"),
    @NamedQuery(name = "ArchivoConvenio.findByUsuarioCargue", query = "SELECT a FROM ArchivoConvenio a WHERE a.usuarioCargue = :usuarioCargue"),
    @NamedQuery(name = "ArchivoConvenio.findByConvenio", query = "SELECT a FROM ArchivoConvenio a WHERE a.convenio = :convenio"),
    @NamedQuery(name = "ArchivoConvenio.findByTipoEntidad", query = "SELECT a FROM ArchivoConvenio a WHERE a.tipoEntidad = :tipoEntidad"),
    @NamedQuery(name = "ArchivoConvenio.findByCodigoEntidad", query = "SELECT a FROM ArchivoConvenio a WHERE a.codigoEntidad = :codigoEntidad"),
    @NamedQuery(name = "ArchivoConvenio.findByCodigoEntidadAndByEstado", query = "SELECT a FROM ArchivoConvenio a WHERE a.codigoEntidad = :codigoEntidad AND a.estado = :estado"),
    @NamedQuery(name = "ArchivoConvenio.findByTipoconsulta", query = "SELECT a FROM ArchivoConvenio a WHERE a.tipoconsulta = :tipoconsulta"),
    @NamedQuery(name = "ArchivoConvenio.findByClaseConsulta", query = "SELECT a FROM ArchivoConvenio a WHERE a.claseConsulta = :claseConsulta"),
    @NamedQuery(name = "ArchivoConvenio.findByTablasConsulta", query = "SELECT a FROM ArchivoConvenio a WHERE a.tablasConsulta = :tablasConsulta"),
    @NamedQuery(name = "ArchivoConvenio.findByCamposAdicionales", query = "SELECT a FROM ArchivoConvenio a WHERE a.camposAdicionales = :camposAdicionales"),
    @NamedQuery(name = "ArchivoConvenio.findByNumeroRegistros", query = "SELECT a FROM ArchivoConvenio a WHERE a.numeroRegistros = :numeroRegistros"),
    @NamedQuery(name = "ArchivoConvenio.findByFormatoArchivoResultado", query = "SELECT a FROM ArchivoConvenio a WHERE a.formatoArchivoResultado = :formatoArchivoResultado"),
    @NamedQuery(name = "ArchivoConvenio.findByEstado", query = "SELECT a FROM ArchivoConvenio a WHERE a.estado = :estado"),
    @NamedQuery(name = "ArchivoConvenio.findByPrioridad", query = "SELECT a FROM ArchivoConvenio a WHERE a.prioridad = :prioridad"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraInicioProceso", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso = :fechaYHoraInicioProceso"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraFinProceso", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraFinProceso = :fechaYHoraFinProceso"),
    @NamedQuery(name = "ArchivoConvenio.findByUsuarioProceso", query = "SELECT a FROM ArchivoConvenio a WHERE a.usuarioProceso = :usuarioProceso"),
    @NamedQuery(name = "ArchivoConvenio.findByArchivoInexistentes", query = "SELECT a FROM ArchivoConvenio a WHERE a.archivoInexistentes = :archivoInexistentes"),
    @NamedQuery(name = "ArchivoConvenio.findByArchivoEncontrados", query = "SELECT a FROM ArchivoConvenio a WHERE a.archivoEncontrados = :archivoEncontrados"),
    @NamedQuery(name = "ArchivoConvenio.findByRegistrosEncontrados", query = "SELECT a FROM ArchivoConvenio a WHERE a.registrosEncontrados = :registrosEncontrados"),
    @NamedQuery(name = "ArchivoConvenio.findByRegistrosNoEncontrados", query = "SELECT a FROM ArchivoConvenio a WHERE a.registrosNoEncontrados = :registrosNoEncontrados"),
    @NamedQuery(name = "ArchivoConvenio.findByPeriodo", query = "SELECT a FROM ArchivoConvenio  a WHERE a.fechaYHoraFinProceso BETWEEN  :INICIO AND :FIN"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraFinProcesoMinimo", query = "SELECT MIN(a.fechaYHoraFinProceso) FROM ArchivoConvenio  a "),
    @NamedQuery(name = "ArchivoConvenio.findByPeriodoCodigo", query = "SELECT DISTINCT a FROM ArchivoConvenio  a WHERE a.fechaYHoraFinProceso BETWEEN  :INICIO AND :FIN AND a.codigoEntidad= :CODIGO"),
    @NamedQuery(name = "ArchivoConvenio.findByPeriodoCodigoConvenio", query = "SELECT  a FROM ArchivoConvenio  a WHERE a.fechaYHoraFinProceso BETWEEN  :INICIO AND :FIN AND a.codigoEntidad= :CODIGO AND a.convenio =:CONVENIO"),
    @NamedQuery(name = "ArchivoConvenio.findByObservacion", query = "SELECT a FROM ArchivoConvenio a WHERE a.observacion = :observacion"),
    @NamedQuery(name = "ArchivoConvenio.findByConsultaArchivos", query = "SELECT a FROM ArchivoConvenio a WHERE a.estado = :estado AND a.usuarioCargue = :usuarioCargue"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraInicioProcesoEnNull", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL order by a.fechaYHoraCargue ASC"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL AND a.prioridad = :prioridad"),
    @NamedQuery(name = "ArchivoConvenio.findByConsultaEnLote", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL AND a.prioridad IS NULL"),
    @NamedQuery(name = "ArchivoConvenio.findByFechasProceso", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NOT NULL AND a.fechaYHoraFinProceso IS NULL"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraCargueMin", query = "SELECT MIN(a.fechaYHoraCargue) FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL AND a.prioridad IS NULL"),
    @NamedQuery(name = "ArchivoConvenio.findByFechaYHoraCargueMinConPrioridad", query = "SELECT MIN(a.fechaYHoraCargue) FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL AND a.prioridad = :prioridad"),
    @NamedQuery(name = "ArchivoConvenio.findByConsultaFechaYHoraCargueMin", query = "SELECT a FROM ArchivoConvenio a WHERE a.fechaYHoraInicioProceso IS NULL AND a.prioridad IS NULL AND a.fechaYHoraCargue = :fechaYHoraCargue")
})
public class ArchivoConvenio implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "nombreArchivo")
    private String nombreArchivo;
    
    @Column(name = "fechaYHoraCargue")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCargue;
    
    @Column(name = "usuarioCargue")
    private String usuarioCargue;
    
    @Column(name = "convenio")
    private Integer convenio;
    
    @Column(name = "tipoEntidad")
    private String tipoEntidad;
    
    @Column(name = "codigoEntidad")
    private Integer codigoEntidad;
    
    @Column(name = "tipoconsulta")
    private String tipoconsulta;
    
    @Column(name = "claseConsulta")
    private String claseConsulta;
    
    @Column(name = "tablasConsulta")
    private String tablasConsulta;
    
    @Column(name = "camposAdicionales")
    private String camposAdicionales;
    
    @Column(name = "numeroRegistros")
    private Integer numeroRegistros;
    
    @Column(name = "formatoArchivoResultado")
    private String formatoArchivoResultado;
    
    @Column(name = "estado")
    private String estado;
    
    @Column(name = "prioridad")
    private String prioridad;
    
    @Column(name = "fechaYHoraInicioProceso")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraInicioProceso;
    
    @Column(name = "fechaYHoraFinProceso")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraFinProceso;
    
    @Column(name = "usuarioProceso")
    private String usuarioProceso;
    
    @Column(name = "archivoInexistentes")
    private String archivoInexistentes;
    
    @Column(name = "archivoEncontrados")
    private String archivoEncontrados;
    
    @Column(name = "registrosEncontrados")
    private Integer registrosEncontrados;
    
    @Column(name = "registrosNoEncontrados")
    private Integer registrosNoEncontrados;
    
    @Column(name = "observacion")
    private String observacion;
    
    @Transient
    private String nombreEntidad;

    public ArchivoConvenio() {
    }

    public ArchivoConvenio(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public Date getFechaYHoraCargue() {
        return fechaYHoraCargue;
    }

    public void setFechaYHoraCargue(Date fechaYHoraCargue) {
        this.fechaYHoraCargue = fechaYHoraCargue;
    }

    public String getUsuarioCargue() {
        return usuarioCargue;
    }

    public void setUsuarioCargue(String usuarioCargue) {
        this.usuarioCargue = usuarioCargue;
    }

    public Integer getConvenio() {
        return convenio;
    }

    public void setConvenio(Integer convenio) {
        this.convenio = convenio;
    }

    public String getTipoEntidad() {
        return tipoEntidad;
    }

    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
    }

    public Integer getCodigoEntidad() {
        return codigoEntidad;
    }

    public void setCodigoEntidad(Integer codigoEntidad) {
        this.codigoEntidad = codigoEntidad;
    }

    public String getTipoconsulta() {
        return tipoconsulta;
    }

    public void setTipoconsulta(String tipoconsulta) {
        this.tipoconsulta = tipoconsulta;
    }

    public String getClaseConsulta() {
        return claseConsulta;
    }

    public void setClaseConsulta(String claseConsulta) {
        this.claseConsulta = claseConsulta;
    }

    public String getTablasConsulta() {
        return tablasConsulta;
    }

    public void setTablasConsulta(String tablasConsulta) {
        this.tablasConsulta = tablasConsulta;
    }

    public String getCamposAdicionales() {
        return camposAdicionales;
    }

    public void setCamposAdicionales(String camposAdicionales) {
        this.camposAdicionales = camposAdicionales;
    }

    public Integer getNumeroRegistros() {
        return numeroRegistros;
    }

    public void setNumeroRegistros(Integer numeroRegistros) {
        this.numeroRegistros = numeroRegistros;
    }

    public String getFormatoArchivoResultado() {
        return formatoArchivoResultado;
    }

    public void setFormatoArchivoResultado(String formatoArchivoResultado) {
        this.formatoArchivoResultado = formatoArchivoResultado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    public Date getFechaYHoraInicioProceso() {
        return fechaYHoraInicioProceso;
    }

    public void setFechaYHoraInicioProceso(Date fechaYHoraInicioProceso) {
        this.fechaYHoraInicioProceso = fechaYHoraInicioProceso;
    }

    public Date getFechaYHoraFinProceso() {
        return fechaYHoraFinProceso;
    }

    public void setFechaYHoraFinProceso(Date fechaYHoraFinProceso) {
        this.fechaYHoraFinProceso = fechaYHoraFinProceso;
    }

    public String getUsuarioProceso() {
        return usuarioProceso;
    }

    public void setUsuarioProceso(String usuarioProceso) {
        this.usuarioProceso = usuarioProceso;
    }

    public String getArchivoInexistentes() {
        return archivoInexistentes;
    }

    public void setArchivoInexistentes(String archivoInexistentes) {
        this.archivoInexistentes = archivoInexistentes;
    }

    public String getArchivoEncontrados() {
        return archivoEncontrados;
    }

    public void setArchivoEncontrados(String archivoEncontrados) {
        this.archivoEncontrados = archivoEncontrados;
    }

    public Integer getRegistrosEncontrados() {
        return registrosEncontrados;
    }

    public void setRegistrosEncontrados(Integer registrosEncontrados) {
        this.registrosEncontrados = registrosEncontrados;
    }

    public Integer getRegistrosNoEncontrados() {
        return registrosNoEncontrados;
    }

    public void setRegistrosNoEncontrados(Integer registrosNoEncontrados) {
        this.registrosNoEncontrados = registrosNoEncontrados;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getNombreEntidad() {
        return nombreEntidad;
    }

    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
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
        if (!(object instanceof ArchivoConvenio)) {
            return false;
        }
        ArchivoConvenio other = (ArchivoConvenio) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ArchivoConvenio[ id=" + id + " ]";
    }    
}
