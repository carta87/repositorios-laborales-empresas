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
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "textoCorreo")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TextoCorreo.findAll", query = "SELECT t FROM TextoCorreo t"),
    @NamedQuery(name = "TextoCorreo.findByCodCorreo", query = "SELECT t FROM TextoCorreo t WHERE t.codCorreo = :codCorreo")
})
public class TextoCorreo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codCorreo")
    private String codCorreo;
    
    @Basic(optional = false)
    @Column(name = "casoDeUso")
    private String casoDeUso;
    
    @Basic(optional = false)
    @Column(name = "asuntoCorreo")
    private String asuntoCorreo;
    
    @Basic(optional = false)
    @Lob
    @Column(name = "textoCorreo")
    private String textoCorreo;
    
    public TextoCorreo() {
    }
    
    public TextoCorreo(String codCorreo) {
        this.codCorreo = codCorreo;
    }
    
    public TextoCorreo(String codCorreo, String casoDeUso, String asuntoCorreo, String textoCorreo) {
        this.codCorreo = codCorreo;
        this.casoDeUso = casoDeUso;
        this.asuntoCorreo = asuntoCorreo;
        this.textoCorreo = textoCorreo;
    }
    
    public String getCodCorreo() {
        return codCorreo;
    }
    
    public void setCodCorreo(String codCorreo) {
        this.codCorreo = codCorreo;
    }
    
    public String getCasoDeUso() {
        return casoDeUso;
    }
    
    public void setCasoDeUso(String casoDeUso) {
        this.casoDeUso = casoDeUso;
    }
    
    public String getAsuntoCorreo() {
        return asuntoCorreo;
    }
    
    public void setAsuntoCorreo(String asuntoCorreo) {
        this.asuntoCorreo = asuntoCorreo;
    }
    
    public String getTextoCorreo() {
        return textoCorreo;
    }
    
    public void setTextoCorreo(String textoCorreo) {
        this.textoCorreo = textoCorreo;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codCorreo != null ? codCorreo.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TextoCorreo)) {
            return false;
        }
        TextoCorreo other = (TextoCorreo) object;
        if ((this.codCorreo == null && other.codCorreo != null) || (this.codCorreo != null && !this.codCorreo.equals(other.codCorreo))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.TextoCorreo[ codCorreo=" + codCorreo + " ]";
    }
}
