/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 * </p>
 * <p>
 * Fecha de Creación: 30/04/2013</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "formularioValidaciones")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FormularioValidaciones.findAll", query = "SELECT f FROM FormularioValidaciones f"),
    @NamedQuery(name = "FormularioValidaciones.findByIdFormularioValidaciones", query = "SELECT f FROM FormularioValidaciones f WHERE f.idFormularioValidaciones = :idFormularioValidaciones"),
    @NamedQuery(name = "FormularioValidaciones.findByDato", query = "SELECT f FROM FormularioValidaciones f WHERE f.dato = :dato"),
    @NamedQuery(name = "FormularioValidaciones.findByCampo", query = "SELECT f FROM FormularioValidaciones f WHERE f.campo = :campo"),
    @NamedQuery(name = "FormularioValidaciones.findByMetodo", query = "SELECT f FROM FormularioValidaciones f WHERE f.metodo = :metodo"),
    @NamedQuery(name = "FormularioValidaciones.findByFormulario", query = "SELECT f FROM FormularioValidaciones f WHERE f.idFormularioEvento.idItem = :idItem"),
    @NamedQuery(name = "FormularioValidaciones.findByFormularioDatos", query = "SELECT f FROM FormularioValidaciones f WHERE f.idFormularioEvento.idItem = :idItem AND f.campo = :campo AND f.dato = :dato"),
    @NamedQuery(name = "FormularioValidaciones.findByFormularioDato", query = "SELECT f FROM FormularioValidaciones f WHERE f.idFormularioEvento.idItem = :idItem AND f.dato = :dato")})

public class FormularioValidaciones implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idFormularioValidaciones")
    private Integer idFormularioValidaciones;

    @Basic(optional = false)
    @Column(name = "dato")
    private String dato;

    @Column(name = "campo")
    private String campo;

    @Column(name = "metodo")
    private String metodo;

    @Lob
    @Column(name = "contenido")
    private String contenido;

    @JoinColumn(name = "idFormularioEvento", referencedColumnName = "idFormularioEvento")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private FormularioEvento idFormularioEvento;

    public FormularioValidaciones() {
    }

    public FormularioValidaciones(Integer idFormularioValidaciones) {
        this.idFormularioValidaciones = idFormularioValidaciones;
    }

    public FormularioValidaciones(Integer idFormularioValidaciones, String dato) {
        this.idFormularioValidaciones = idFormularioValidaciones;
        this.dato = dato;
    }

    public Integer getIdFormularioValidaciones() {
        return idFormularioValidaciones;
    }

    public void setIdFormularioValidaciones(Integer idFormularioValidaciones) {
        this.idFormularioValidaciones = idFormularioValidaciones;
    }

    public String getDato() {
        return dato;
    }

    public void setDato(String dato) {
        this.dato = dato;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public FormularioEvento getIdFormularioEvento() {
        return idFormularioEvento;
    }

    public void setIdFormularioEvento(FormularioEvento idFormularioEvento) {
        this.idFormularioEvento = idFormularioEvento;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idFormularioValidaciones != null ? idFormularioValidaciones.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioValidaciones)) {
            return false;
        }
        FormularioValidaciones other = (FormularioValidaciones) object;
        if ((this.idFormularioValidaciones == null && other.idFormularioValidaciones != null) || (this.idFormularioValidaciones != null && !this.idFormularioValidaciones.equals(other.idFormularioValidaciones))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioValidaciones[ idFormularioValidaciones=" + idFormularioValidaciones + " ]";
    }

}
