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
@Table(name = "notaRCTemp")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "NotaRCTemp.findAll", query = "SELECT n FROM NotaRCTemp n"),
    @NamedQuery(name = "NotaRCTemp.findByRC", query = "SELECT n FROM NotaRCTemp n WHERE n.idRC = :idRC AND n.tipoRC = :tipoRC"),
    @NamedQuery(name = "NotaRCTemp.delByRC", query = "DELETE FROM NotaRCTemp n WHERE n.idRC = :idRC AND n.tipoRC = :tipoRC")
})
public class NotaRCTemp implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "idRC")
    private int idRC;
    
    @Basic(optional = false)
    @Column(name = "tipoRC")
    private String tipoRC;
    
    @Basic(optional = false)
    @Column(name = "fechaRegistro")
    @Temporal(TemporalType.DATE)
    private Date fechaRegistro;
    
    @Column(name = "descripcionUsuario")
    private String descripcionUsuario;
    
    @JoinColumn(name = "codNota", referencedColumnName = "codNota")
    @ManyToOne(optional = false)
    private Notas codNota;
    
    public NotaRCTemp() {
    }
    
    public NotaRCTemp(Long id) {
        this.id = id;
    }
    
    public NotaRCTemp(Long id, int idRC, String tipoRC, Date fechaRegistro) {
        this.id = id;
        this.idRC = idRC;
        this.tipoRC = tipoRC;
        this.fechaRegistro = fechaRegistro;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public int getIdRC() {
        return idRC;
    }
    
    public void setIdRC(int idRC) {
        this.idRC = idRC;
    }
    
    public String getTipoRC() {
        return tipoRC;
    }
    
    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }
    
    public Date getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public String getDescripcionUsuario() {
        return descripcionUsuario;
    }
    
    public void setDescripcionUsuario(String descripcionUsuario) {
        this.descripcionUsuario = descripcionUsuario;
    }
    
    public Notas getCodNota() {
        return codNota;
    }
    
    public void setCodNota(Notas codNota) {
        this.codNota = codNota;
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
        if (!(object instanceof NotaRCTemp)) {
            return false;
        }
        NotaRCTemp other = (NotaRCTemp) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.NotaRCTemp[ id=" + id + " ]";
    }
}
