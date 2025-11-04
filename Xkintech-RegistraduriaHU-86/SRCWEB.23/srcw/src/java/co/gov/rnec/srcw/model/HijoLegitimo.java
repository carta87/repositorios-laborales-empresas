/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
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
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Angel Andrés Rojas
 */
@Entity
@Table(name = "hijolegitimo")
@XmlRootElement
@NamedQueries({
@NamedQuery(name = "HijoLegitimo.findByHijoLegitimoPorIdRCM", query = "SELECT h FROM HijoLegitimo h WHERE h.rcm.idRCM = :idRCM")
})
public class HijoLegitimo implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "primerApellido", length = 60)
    private String primerApellido;
    @Column(name = "segundoApellido", length = 60)
    private String segundoApellido;
    @Column(name = "primerNombre", length = 60)
    private String primerNombre;
    @Column(name = "segundoNombre", length = 60)
    private String segundoNombre;
    @JoinColumn(name = "claseDocIdentidadInscrito", referencedColumnName = "claseDoc")
    @ManyToOne
    private ClaseDoc claseDocIdentidadInscrito;
    @Column(name = "numeroDocIdentidadInscrito", length = 20)
    private String numeroDocIdentidadInscrito;
    @Column(name = "serial", length = 10)
    private String serial;
    @Column(name="fechaInscripcion")
    @Temporal(javax.persistence.TemporalType.DATE)
    private Date fechaInscripcion;
    @JoinColumn(name = "idRCM", referencedColumnName = "idRCM")
    @ManyToOne
    private Rcm rcm;

    public HijoLegitimo() {
    }

    public HijoLegitimo(Long id) {
        this.id = id;
    }

    @Transient
    private Boolean selected;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 79 * hash + (this.id != null ? this.id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof HijoLegitimo)) {
            return false;
        }
        HijoLegitimo other = (HijoLegitimo) object;
        if ((this.getId() == null && other.getId() != null) || (this.getId() != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.HijoLegitimo[ id=" + getId() + " ]";
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        HijoLegitimo clone = (HijoLegitimo) super.clone();
        clone.claseDocIdentidadInscrito = this.claseDocIdentidadInscrito;
        clone.fechaInscripcion = this.fechaInscripcion;
        clone.id = this.id;
        clone.numeroDocIdentidadInscrito = this.numeroDocIdentidadInscrito;
        clone.primerApellido = this.primerApellido;
        clone.primerNombre = this.primerNombre;
        clone.rcm = this.rcm;
        clone.segundoApellido = this.segundoApellido;
        clone.segundoNombre = this.segundoNombre;
        clone.selected = this.selected;
        clone.serial = this.serial;
        return clone;
    }

    /**
     * @return the primerApellido
     */
    public String getPrimerApellido() {
        return primerApellido;
    }

    /**
     * @param primerApellido the primerApellido to set
     */
    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    /**
     * @return the segundoApellido
     */
    public String getSegundoApellido() {
        return segundoApellido;
    }

    /**
     * @param segundoApellido the segundoApellido to set
     */
    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    /**
     * @return the primerNombre
     */
    public String getPrimerNombre() {
        return primerNombre;
    }

    /**
     * @param primerNombre the primerNombre to set
     */
    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    /**
     * @return the segundoNombre
     */
    public String getSegundoNombre() {
        return segundoNombre;
    }

    /**
     * @param segundoNombre the segundoNombre to set
     */
    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    /**
     * @return the rcm
     */
    public Rcm getRcm() {
        return rcm;
    }

    /**
     * @param rcm the rcm to set
     */
    public void setRcm(Rcm rcm) {
        this.rcm = rcm;
    }

    /**
     * @return the claseDocIdentidadInscrito
     */
    public ClaseDoc getClaseDocIdentidadInscrito() {
        return claseDocIdentidadInscrito;
    }

    /**
     * @param claseDocIdentidadInscrito the claseDocIdentidadInscrito to set
     */
    public void setClaseDocIdentidadInscrito(ClaseDoc claseDocIdentidadInscrito) {
        this.claseDocIdentidadInscrito = claseDocIdentidadInscrito;
    }

    /**
     * @return the numeroDocIdentidadInscrito
     */
    public String getNumeroDocIdentidadInscrito() {
        return numeroDocIdentidadInscrito;
    }

    /**
     * @param numeroDocIdentidadInscrito the numeroDocIdentidadInscrito to set
     */
    public void setNumeroDocIdentidadInscrito(String numeroDocIdentidadInscrito) {
        this.numeroDocIdentidadInscrito = numeroDocIdentidadInscrito;
    }

    /**
     * @return the serial
     */
    public String getSerial() {
        return serial;
    }

    /**
     * @param serial the serial to set
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     * @return the fechaInscripcion
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * @param fechaInscripcion the fechaInscripcion to set
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * @return the selected
     */
    public Boolean getSelected() {
        return selected;
    }

    /**
     * @param selected the selected to set
     */
    public void setSelected(Boolean selected) {
        this.selected = selected;
    }

}
