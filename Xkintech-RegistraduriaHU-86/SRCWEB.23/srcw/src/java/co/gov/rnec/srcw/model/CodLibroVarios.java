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
 * 
 * <p>Modificado
 * <br>MANUEL FERNANDO SOTO REY 29-08-2017 
 * <br>Se crean consulta findByComentario.
 * <br>Se crea variable comentario con el respectivo GET y SET.</p>
 *
 * @author LEONARDO HERRERA ROJAS
 */
@Entity
@Table(name = "codLibroVarios")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CodLibroVarios.findAll", query = "SELECT c FROM CodLibroVarios c"),
    @NamedQuery(name = "CodLibroVarios.findById", query = "SELECT c FROM CodLibroVarios c WHERE c.id = :id"),
    @NamedQuery(name = "CodLibroVarios.findByCodOficina", query = "SELECT c FROM CodLibroVarios c WHERE c.codOficina = :codOficina"),
    @NamedQuery(name = "CodLibroVarios.findByCodOficinaTomo", query = "SELECT c FROM CodLibroVarios c WHERE c.codOficina = :codOficina AND c.tomo = :tomo"),
    @NamedQuery(name = "CodLibroVarios.findByPeriodo", query = "SELECT c FROM CodLibroVarios c WHERE c.periodo = :periodo"),
    @NamedQuery(name = "CodLibroVarios.findByPeriodoCodOficinaNuevo", query = "SELECT c FROM CodLibroVarios c WHERE c.periodo = :periodo AND c.codOficina = :codOficina"),
    @NamedQuery(name = "CodLibroVarios.findByPeriodoCodOficinaEditar", query = "SELECT c FROM CodLibroVarios c WHERE c.periodo = :periodo AND c.codOficina = :codOficina AND c.id <> :id"),
    @NamedQuery(name = "CodLibroVarios.findByNumLibro", query = "SELECT c FROM CodLibroVarios c WHERE c.numLibro = :numLibro"),
    @NamedQuery(name = "CodLibroVarios.findByComentario", query = "SELECT s FROM CodLibroVarios s WHERE s.comentario = :comentario"),
    @NamedQuery(name = "CodLibroVarios.findByTomo", query = "SELECT c FROM CodLibroVarios c WHERE c.tomo = :tomo"),
    @NamedQuery(name = "CodLibroVarios.findByTomoOficina", query = "SELECT c FROM CodLibroVarios c WHERE c.tomo IS NOT null AND c.codOficina = :codOficina")
})
public class CodLibroVarios implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficina;
    @Column(name = "periodo")
    private Integer periodo;
    @Column(name = "numLibro")
    private Integer numLibro;
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    
    @Column(name = "comentario")
    private String comentario;

    @Column(name = "usuario")
    private String usuario;
    
    @Column(name = "tomo")
    private Long tomo;

    public CodLibroVarios() {
    }

    public CodLibroVarios(Integer id) {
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

    public Integer getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Integer periodo) {
        this.periodo = periodo;
    }

    public Integer getNumLibro() {
        return numLibro;
    }

    public void setNumLibro(Integer consecutivo) {
        this.numLibro = consecutivo;
    }

    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }

    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
    }
    
    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public Long getTomo() {
        return tomo;
    }

    public void setTomo(Long tomo) {
        this.tomo  = tomo;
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
        if (!(object instanceof CodLibroVarios)) {
            return false;
        }
        CodLibroVarios other = (CodLibroVarios) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.CodLibroVarios[ id=" + id + " ]";
    }
    
}
