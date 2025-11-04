/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 22/01/2013
 * </p>
 * 
 * <p>Modificacion</p>
 * <p>Se depreca la clase.</p>
 * <p>Jose Polo - 19/10/2018</p>
 * 
 * @deprecated 
 */
@Entity
@Table(name = "usuarioentidad")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "UsuarioEntidad.findByLogin", query = "SELECT u FROM UsuarioEntidad u WHERE u.login=:LOGIN")
})
public class UsuarioEntidad implements Serializable {
    private static final long serialVersionUID = -1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "login")
    private String login;
    
    @Column(name = "entidadid")
    private Integer entidadId;
    
    @Column(name = "codEntidad")
    private String codEntidad;
    
    @OneToOne(mappedBy = "usuarioEntidad")
    private Usuario usuario;
    
    public UsuarioEntidad() {
    }
    
    public UsuarioEntidad(String login) {
        this.login = login;
    }
    
    public UsuarioEntidad(String login, Integer entidadId, String codEntidad) {
        this.login = login;
        this.entidadId = entidadId;
        this.codEntidad = codEntidad;
    }
    
    @XmlTransient
    public String getLogin() {
        return login;
    }
    
    public void setLogin(String login) {
        this.login = login;
    }
    
    @XmlTransient
    public Integer getEntid() {
        return entidadId;
    }
    
    public void setEntid(Integer entidadId) {
        this.entidadId = entidadId;
    }
    
    @XmlTransient
    public String getCodEntidad() {
        return codEntidad;
    }
    
    public void setCodEntidad(String codEntidad) {
        this.codEntidad = codEntidad;
    }
    
    /**
     * @return {@link #usuario}
     */
    public Usuario getUsuario() {
        return usuario;
    }
    
    /**
     * @param usuario
     */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (login != null ? login.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof UsuarioEntidad)) {
            return false;
        }
        UsuarioEntidad other = (UsuarioEntidad) object;
        if ((this.login == null && other.login != null) || (this.login != null && !this.login.equals(other.login))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.ani.Usuarioentidad[ login=" + login + " ]";
    }
}
