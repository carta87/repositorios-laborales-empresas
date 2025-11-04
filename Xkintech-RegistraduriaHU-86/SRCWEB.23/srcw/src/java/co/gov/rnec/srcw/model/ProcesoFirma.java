/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
 * Clase encargada dadministrar las transacciones realizadas en la base de datos
 * sobre la tabla procesoFirma
 *
 * @author Leonardo Herrera Rojas - 09/30/2019
 */
@Entity
@Table(name = "procesoFirma")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ProcesoFirma.findAll", query = "SELECT p FROM ProcesoFirma p")
    , @NamedQuery(name = "ProcesoFirma.findById", query = "SELECT p FROM ProcesoFirma p WHERE p.id = :id")
    , @NamedQuery(name = "ProcesoFirma.findByCodOficina", query = "SELECT p FROM ProcesoFirma p WHERE p.codOficina = :codOficina")
    , @NamedQuery(name = "ProcesoFirma.findByCodOficinaActivo", query = "SELECT p FROM ProcesoFirma p WHERE p.codOficina = :codOficina AND p.fechaFin > :fechaFin")
    , @NamedQuery(name = "ProcesoFirma.findByFechaInicio", query = "SELECT p FROM ProcesoFirma p WHERE p.fechaInicio = :fechaInicio")
    , @NamedQuery(name = "ProcesoFirma.findByFechaFin", query = "SELECT p FROM ProcesoFirma p WHERE p.fechaFin = :fechaFin")
    , @NamedQuery(name = "ProcesoFirma.findByTotalRegisros", query = "SELECT p FROM ProcesoFirma p WHERE p.totalRegisros = :totalRegisros")
    , @NamedQuery(name = "ProcesoFirma.findByUsuarioActualizacion", query = "SELECT p FROM ProcesoFirma p WHERE p.usuarioActualizacion = :usuarioActualizacion")})
public class ProcesoFirma implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficina;
    @Column(name = "fechaInicio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaInicio;
    @Column(name = "fechaFin")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaFin;
    @Column(name = "totalRegisros")
    private Integer totalRegisros;
    @Column(name = "usuarioActualizacion")
    private String usuarioActualizacion;

    public ProcesoFirma() {
    }

    public ProcesoFirma(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Integer getTotalRegisros() {
        return totalRegisros;
    }

    public void setTotalRegisros(Integer totalRegisros) {
        this.totalRegisros = totalRegisros;
    }

    public String getUsuarioActualizacion() {
        return usuarioActualizacion;
    }

    public void setUsuarioActualizacion(String usuarioActualizacion) {
        this.usuarioActualizacion = usuarioActualizacion;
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
        if (!(object instanceof ProcesoFirma)) {
            return false;
        }
        ProcesoFirma other = (ProcesoFirma) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ProcesoFirma[ id=" + id + " ]";
    }

}
