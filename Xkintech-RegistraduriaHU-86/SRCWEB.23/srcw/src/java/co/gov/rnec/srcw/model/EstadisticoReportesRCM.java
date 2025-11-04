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
@Table(name = "estadisticoReportesRCM")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EstadisticoReportesRCM.findAll", query = "SELECT e FROM EstadisticoReportesRCM e"),
    @NamedQuery(name = "EstadisticoReportesRCM.findById", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.id = :id"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByAnual", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.anual = :anual"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByMes", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.mes = :mes"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByNumRegistros", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.numRegistros = :numRegistros"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByMasculinoMenor", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.masculinoMenor = :masculinoMenor"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByMasculinoMayor", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.masculinoMayor = :masculinoMayor"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByFemeninoMenor", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.femeninoMenor = :femeninoMenor"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByFemeninoMayor", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.femeninoMayor = :femeninoMayor"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByFechaYHoraCreacion", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.fechaYHoraCreacion = :fechaYHoraCreacion"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByUsuario", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.usuario = :usuario"),
    @NamedQuery(name = "EstadisticoReportesRCM.findMinYear", query = "SELECT MIN(e.anual) FROM EstadisticoReportesRCM e"),
    @NamedQuery(name = "EstadisticoReportesRCM.findByOficinaPeriodo", query = "SELECT e FROM EstadisticoReportesRCM e WHERE e.codOficina IN (:oficinas) AND e.anual BETWEEN :anualInicial AND :anualFinal AND e.mes BETWEEN :mesInicial AND :mesFinal"),
    @NamedQuery(name = "EstadisticoReportesRCM.findOficinasByPeriodo", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCM e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCM.findOficinasByPeriodoPais", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCM e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCM.findOficinasByPeriodoPaisDpto", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCM e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais AND e.codOficina.depto = :dpto ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCM.findOficinasByPeriodoPaisDptoMpio", query = "SELECT DISTINCT(e.codOficina) FROM EstadisticoReportesRCM e WHERE STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal AND e.codOficina.pais = :pais AND e.codOficina.depto = :dpto AND e.codOficina.mpio = :mpio ORDER BY e.codOficina.descripcion"),
    @NamedQuery(name = "EstadisticoReportesRCM.findEstadisticoByOficinaperiodo", query = "SELECT e.anual, e.mes, e.codOficina, e.claseMatrimonio, e.estado, m, SUM(e.numRegistros), SUM(e.femeninoMenor), SUM(e.femeninoMayor), SUM(e.masculinoMenor), SUM(e.masculinoMayor) FROM EstadisticoReportesRCM e, Mpio m WHERE m.pais = e.codOficina.pais AND m.depto = e.codOficina.depto AND m.mpio = e.codOficina.mpio AND e.codOficina IN (:oficinas) AND STR_TO_DATE(CONCAT(e.anual, '-', e.mes, '-01'), '%Y-%m-%d') BETWEEN :fechaInicial AND :fechaFinal GROUP BY e.codOficina, e.claseMatrimonio.codClaseMatrimonio, e.estado, e.anual, e.mes ORDER BY e.codOficina.pais.descripcion, e.codOficina.depto.descripcion, e.codOficina.mpio, e.codOficina.tipoOficina.descripcion, e.codOficina.descripcion, e.anual, e.mes, e.claseMatrimonio.descripcion")
})
public class EstadisticoReportesRCM implements Serializable {
    private static final long serialVersionUID = 11000005L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "anual")
    private String anual;
    
    @Column(name = "mes")
    private String mes;
    
    @Column(name = "numRegistros")
    private BigInteger numRegistros;
    
    @Column(name = "masculinoMenor")
    private BigInteger masculinoMenor;
    
    @Column(name = "masculinoMayor")
    private BigInteger masculinoMayor;
    
    @Column(name = "femeninoMenor")
    private BigInteger femeninoMenor;
    
    @Column(name = "femeninoMayor")
    private BigInteger femeninoMayor;
    
    @Column(name = "fechaYHoraCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCreacion;
    
    @Column(name = "usuario")
    private String usuario;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne
    private TipoEventoRCx tipoEventoRCx;
    
    @JoinColumn(name = "estado", referencedColumnName = "codEstados")
    @ManyToOne
    private Estados estado;
    
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina codOficina;
    
    @JoinColumn(name = "claseMatrimonio", referencedColumnName = "codClaseMatrimonio")
    @ManyToOne
    private ClaseMatrimonio claseMatrimonio;

    public EstadisticoReportesRCM() {
    }

    public EstadisticoReportesRCM(Long id) {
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

    public BigInteger getNumRegistros() {
        return numRegistros;
    }

    public void setNumRegistros(BigInteger numRegistros) {
        this.numRegistros = numRegistros;
    }

    public BigInteger getMasculinoMenor() {
        return masculinoMenor;
    }

    public void setMasculinoMenor(BigInteger masculinoMenor) {
        this.masculinoMenor = masculinoMenor;
    }

    public BigInteger getMasculinoMayor() {
        return masculinoMayor;
    }

    public void setMasculinoMayor(BigInteger masculinoMayor) {
        this.masculinoMayor = masculinoMayor;
    }

    public BigInteger getFemeninoMenor() {
        return femeninoMenor;
    }

    public void setFemeninoMenor(BigInteger femeninoMenor) {
        this.femeninoMenor = femeninoMenor;
    }

    public BigInteger getFemeninoMayor() {
        return femeninoMayor;
    }

    public void setFemeninoMayor(BigInteger femeninoMayor) {
        this.femeninoMayor = femeninoMayor;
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

    public Estados getEstado() {
        return estado;
    }

    public void setEstado(Estados estado) {
        this.estado = estado;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public ClaseMatrimonio getClaseMatrimonio() {
        return claseMatrimonio;
    }

    public void setClaseMatrimonio(ClaseMatrimonio claseMatrimonio) {
        this.claseMatrimonio = claseMatrimonio;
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
        if (!(object instanceof EstadisticoReportesRCM)) {
            return false;
        }
        EstadisticoReportesRCM other = (EstadisticoReportesRCM) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EstadisticoReportesRCM[ id=" + id + " ]";
    }
    
}
