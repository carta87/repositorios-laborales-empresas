/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Clase model usada para realizar la parametrización de sexo.
 * <p>
 * Controla la parametrización de sexo.
 * </p>
 * <p>Creado por la HU 74</p> 
 * @author Kenne Arenas - Nitolo - 2023/04/20.
 */
@Entity
@Table(name = "ParametrizacionSexo")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ParametrizacionSexo.findAll", query = "SELECT p FROM ParametrizacionSexo p")
    , @NamedQuery(name = "ParametrizacionSexo.findById", query = "SELECT p FROM ParametrizacionSexo p WHERE p.id = :id")
    , @NamedQuery(name = "ParametrizacionSexo.findByEstado", query = "SELECT p FROM ParametrizacionSexo p WHERE p.estado = :estado")
    , @NamedQuery(name = "ParametrizacionSexo.findByTipoRegistro", query = "SELECT p FROM ParametrizacionSexo p WHERE p.tipoRegistro = :tipoRegistro")
    , @NamedQuery(name = "ParametrizacionSexo.findByTipoEventoRegistroEstado", query = "SELECT p FROM ParametrizacionSexo p WHERE p.tipoEvento = :tipoEvento AND p.tipoRegistro = :tipoRegistro AND p.estado = :estado")})
public class ParametrizacionSexo implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Integer id;
    @Column(name = "Estado")
    private Boolean estado;
    @Column(name = "TipoRegistro")
    private String tipoRegistro;
    @JoinColumn(name = "CodSexo", referencedColumnName = "codSexo")
    @ManyToOne(optional = false)
    private Sexo codSexo;
    @JoinColumn(name = "TipoEvento", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(optional = false)
    private TipoEventoRCx tipoEvento;

    public ParametrizacionSexo() {
    }

    public ParametrizacionSexo(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public Sexo getCodSexo() {
        return codSexo;
    }

    public void setCodSexo(Sexo codSexo) {
        this.codSexo = codSexo;
    }

    public TipoEventoRCx getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(TipoEventoRCx tipoEvento) {
        this.tipoEvento = tipoEvento;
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
        if (!(object instanceof ParametrizacionSexo)) {
            return false;
        }
        ParametrizacionSexo other = (ParametrizacionSexo) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ParametrizacionSexo[ id=" + id + " ]";
    }

        
}
