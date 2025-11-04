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
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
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
@Table(name = "estadisticoReportesRCD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EstadisticoReportesRCD.findAll", query = "SELECT e FROM EstadisticoReportesRCD e"),
    @NamedQuery(name = "EstadisticoReportesRCD.findById", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.id = :id"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByClaseDocIdentidadFallecido", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.claseDocIdentidadFallecido = :claseDocIdentidadFallecido"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByAnual", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.anual = :anual"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByMes", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.mes = :mes"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByNumRegistros", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.numRegistros = :numRegistros"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByFechaYHoraCreacion", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.fechaYHoraCreacion = :fechaYHoraCreacion"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByUsuario", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.usuario = :usuario"),
    @NamedQuery(name = "EstadisticoReportesRCD.findMinYear", query = "SELECT MIN(e.anual) FROM EstadisticoReportesRCD e"),
    @NamedQuery(name = "EstadisticoReportesRCD.findByOficinaPeriodo", query = "SELECT e FROM EstadisticoReportesRCD e WHERE e.codOficina IN (:oficinas) AND e.anual BETWEEN :anualInicial AND :anualFinal AND e.mes BETWEEN :mesInicial AND :mesFinal"),
    @NamedQuery(name = "EstadisticoReportesRCD.findOficinasByPeriodo", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCD e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCD.findOficinasByPeriodoPais", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCD e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCD.findOficinasByPeriodoPaisDpto", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCD e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais AND e.codOficina.depto = :dpto ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCD.findOficinasByPeriodoPaisDptoMpio", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCD e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais AND e.codOficina.depto = :dpto AND e.codOficina.mpio = :mpio ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCD.findEstadisticoByOficinaperiodo", query = "SELECT e.anual, e.mes, e.codOficina, c, e.estado, m, SUM(e.numRegistros), SUM(CASE WHEN e.sexo.codSexo = :sexoF THEN e.numRegistros ELSE 0 END), SUM(CASE WHEN e.sexo.codSexo = :sexoM THEN e.numRegistros ELSE 0 END) FROM EstadisticoReportesRCD e, Mpio m, ClaseDoc c WHERE c.claseDoc = e.claseDocIdentidadFallecido AND m.pais = e.codOficina.pais AND m.depto = e.codOficina.depto AND m.mpio = e.codOficina.mpio AND e.codOficina IN (:oficinas) AND STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal GROUP BY e.codOficina, e.claseDocIdentidadFallecido, e.estado, e.anual, e.mes ORDER BY e.codOficina.pais.codPais, e.codOficina.depto.codDepto, e.codOficina.mpio, e.codOficina.tipoOficina.descripcion, e.codOficina.descripcion, e.anual, e.mes, e.claseDocIdentidadFallecido")
})
public class EstadisticoReportesRCD implements Serializable {
    private static final long serialVersionUID = 11000006L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "claseDocIdentidadFallecido")
    private String claseDocIdentidadFallecido;
    
    @Column(name = "anual")
    private String anual;
    
    @Column(name = "mes")
    private String mes;
    
    @Column(name = "numRegistros")
    private BigInteger numRegistros;
    
    @Column(name = "fechaYHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCreacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne
    private TipoEventoRCx tipoEventoRCx;
    
    @JoinColumn(name = "sexo", referencedColumnName = "codSexo")
    @ManyToOne
    private Sexo sexo;
    
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina codOficina;
    
    @JoinColumn(name = "estado", referencedColumnName = "codEstados")
    @ManyToOne
    private Estados estado;

    public EstadisticoReportesRCD() {
    }

    public EstadisticoReportesRCD(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClaseDocIdentidadFallecido() {
        return claseDocIdentidadFallecido;
    }

    public void setClaseDocIdentidadFallecido(String claseDocIdentidadFallecido) {
        this.claseDocIdentidadFallecido = claseDocIdentidadFallecido;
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

    public BigInteger getNumRegistros() {
        return numRegistros;
    }

    public void setNumRegistros(BigInteger numRegistros) {
        this.numRegistros = numRegistros;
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

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public Estados getEstado() {
        return estado;
    }

    public void setEstado(Estados estado) {
        this.estado = estado;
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
        if (!(object instanceof EstadisticoReportesRCD)) {
            return false;
        }
        EstadisticoReportesRCD other = (EstadisticoReportesRCD) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EstadisticoReportesRCD[ id=" + id + " ]";
    }
    
}
