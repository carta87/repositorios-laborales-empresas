/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "infReporteFacturacion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "InfReporteFacturacion.findAll", query = "SELECT i FROM InfReporteFacturacion i"),
    @NamedQuery(name = "InfReporteFacturacion.findById", query = "SELECT i FROM InfReporteFacturacion i WHERE i.id = :id"),
    @NamedQuery(name = "InfReporteFacturacion.findByCodigoOficio", query = "SELECT i FROM InfReporteFacturacion i WHERE i.codigoOficio = :codigoOficio"),
    @NamedQuery(name = "InfReporteFacturacion.findByAsunto", query = "SELECT i FROM InfReporteFacturacion i WHERE i.asunto = :asunto"),
    @NamedQuery(name = "InfReporteFacturacion.findByParrafoUno", query = "SELECT i FROM InfReporteFacturacion i WHERE i.parrafoUno = :parrafoUno"),
    @NamedQuery(name = "InfReporteFacturacion.findByParrafoDos", query = "SELECT i FROM InfReporteFacturacion i WHERE i.parrafoDos = :parrafoDos"),
    @NamedQuery(name = "InfReporteFacturacion.findByDirectorFinanciero", query = "SELECT i FROM InfReporteFacturacion i WHERE i.directorFinanciero = :directorFinanciero"),
    @NamedQuery(name = "InfReporteFacturacion.findByTipoNombramientoDirFinanciero", query = "SELECT i FROM InfReporteFacturacion i WHERE i.tipoNombramientoDirFinanciero = :tipoNombramientoDirFinanciero"),
    @NamedQuery(name = "InfReporteFacturacion.findByCorreoDirFinanciero", query = "SELECT i FROM InfReporteFacturacion i WHERE i.correoDirFinanciero = :correoDirFinanciero"),
    @NamedQuery(name = "InfReporteFacturacion.findByDirectorIdentificacion", query = "SELECT i FROM InfReporteFacturacion i WHERE i.directorIdentificacion = :directorIdentificacion"),
    @NamedQuery(name = "InfReporteFacturacion.findByTipoNombramientoDirIdentificacion", query = "SELECT i FROM InfReporteFacturacion i WHERE i.tipoNombramientoDirIdentificacion = :tipoNombramientoDirIdentificacion"),
    @NamedQuery(name = "InfReporteFacturacion.findByCorreoDirIdentificacion", query = "SELECT i FROM InfReporteFacturacion i WHERE i.correoDirIdentificacion = :correoDirIdentificacion"),
    @NamedQuery(name = "InfReporteFacturacion.findByCoordinadorSoporteTecnico", query = "SELECT i FROM InfReporteFacturacion i WHERE i.coordinadorSoporteTecnico = :coordinadorSoporteTecnico"),
    @NamedQuery(name = "InfReporteFacturacion.findByTipoNombramientoSoporte", query = "SELECT i FROM InfReporteFacturacion i WHERE i.tipoNombramientoSoporte = :tipoNombramientoSoporte"),
    @NamedQuery(name = "InfReporteFacturacion.findByCorreoSoporte", query = "SELECT i FROM InfReporteFacturacion i WHERE i.correoSoporte = :correoSoporte")})
public class InfReporteFacturacion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "CodigoOficio")
    private String codigoOficio;
    
    @Column(name = "asunto")
    private String asunto;
    
    @Column(name = "parrafoUno")
    private String parrafoUno;
    
    @Column(name = "parrafoDos")
    private String parrafoDos;
    
    @Column(name = "directorFinanciero")
    private String directorFinanciero;
    
    @Column(name = "tipoNombramientoDirFinanciero")
    private String tipoNombramientoDirFinanciero;
    
    @Column(name = "correoDirFinanciero")
    private String correoDirFinanciero;
    
    @Column(name = "directorIdentificacion")
    private String directorIdentificacion;
    
    @Column(name = "tipoNombramientoDirIdentificacion")
    private String tipoNombramientoDirIdentificacion;
    
    @Column(name = "correoDirIdentificacion")
    private String correoDirIdentificacion;
    
    @Column(name = "coordinadorSoporteTecnico")
    private String coordinadorSoporteTecnico;
    
    @Column(name = "tipoNombramientoSoporte")
    private String tipoNombramientoSoporte;
    
    @Column(name = "correoSoporte")
    private String correoSoporte;

    public InfReporteFacturacion() {
    }

    public InfReporteFacturacion(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoOficio() {
        return codigoOficio;
    }

    public void setCodigoOficio(String codigoOficio) {
        this.codigoOficio = codigoOficio;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getParrafoUno() {
        return parrafoUno;
    }

    public void setParrafoUno(String parrafoUno) {
        this.parrafoUno = parrafoUno;
    }

    public String getParrafoDos() {
        return parrafoDos;
    }

    public void setParrafoDos(String parrafoDos) {
        this.parrafoDos = parrafoDos;
    }

    public String getDirectorFinanciero() {
        return directorFinanciero;
    }

    public void setDirectorFinanciero(String directorFinanciero) {
        this.directorFinanciero = directorFinanciero;
    }

    public String getTipoNombramientoDirFinanciero() {
        return tipoNombramientoDirFinanciero;
    }

    public void setTipoNombramientoDirFinanciero(String tipoNombramientoDirFinanciero) {
        this.tipoNombramientoDirFinanciero = tipoNombramientoDirFinanciero;
    }

    public String getCorreoDirFinanciero() {
        return correoDirFinanciero;
    }

    public void setCorreoDirFinanciero(String correoDirFinanciero) {
        this.correoDirFinanciero = correoDirFinanciero;
    }

    public String getDirectorIdentificacion() {
        return directorIdentificacion;
    }

    public void setDirectorIdentificacion(String directorIdentificacion) {
        this.directorIdentificacion = directorIdentificacion;
    }

    public String getTipoNombramientoDirIdentificacion() {
        return tipoNombramientoDirIdentificacion;
    }

    public void setTipoNombramientoDirIdentificacion(String tipoNombramientoDirIdentificacion) {
        this.tipoNombramientoDirIdentificacion = tipoNombramientoDirIdentificacion;
    }

    public String getCorreoDirIdentificacion() {
        return correoDirIdentificacion;
    }

    public void setCorreoDirIdentificacion(String correoDirIdentificacion) {
        this.correoDirIdentificacion = correoDirIdentificacion;
    }

    public String getCoordinadorSoporteTecnico() {
        return coordinadorSoporteTecnico;
    }

    public void setCoordinadorSoporteTecnico(String coordinadorSoporteTecnico) {
        this.coordinadorSoporteTecnico = coordinadorSoporteTecnico;
    }

    public String getTipoNombramientoSoporte() {
        return tipoNombramientoSoporte;
    }

    public void setTipoNombramientoSoporte(String tipoNombramientoSoporte) {
        this.tipoNombramientoSoporte = tipoNombramientoSoporte;
    }

    public String getCorreoSoporte() {
        return correoSoporte;
    }

    public void setCorreoSoporte(String correoSoporte) {
        this.correoSoporte = correoSoporte;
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
        if (!(object instanceof InfReporteFacturacion)) {
            return false;
        }
        InfReporteFacturacion other = (InfReporteFacturacion) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.InfReporteFacturacion[ id=" + id + " ]";
    }
    
}
