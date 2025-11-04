/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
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
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Clase modelo de la tabla AUDITORIA.
 * 
 * <p>Fecha de creación: 2-11-2018.</p>
 * 
 * @author María Paredes.
 */

@Entity
@Table(name = "AUDITORIA")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Auditoria.findAll", query = "SELECT a FROM Auditoria a")
    , @NamedQuery(name = "Auditoria.findById", query = "SELECT a FROM Auditoria a WHERE a.id = :id")
    , @NamedQuery(name = "Auditoria.findByFechaCambio", query = "SELECT a FROM Auditoria a WHERE a.fechaCambio = :fechaCambio")})
public class Auditoria implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * Identificador del registro de auditoria.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    /**
     * Fecha y hora en que se ejecuto el cambio.
     */
    @Basic(optional = false)
    @Column(name = "fechaCambio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCambio;
    
    /**
     * Usuario que realizó el cambio
     */
    @JoinColumn(name = "idUsuario", referencedColumnName = "Id")
    @ManyToOne(optional = false)
    private SgrUsuario idUsuario;
    
    /**
     * Identificador de la tabla en la cual se realizó el cambio.
     */
    @JoinColumn(name = "idTabla", referencedColumnName = "id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AudTabla idTabla;

    /**
     * Identificador de la columna de la tabla en la cual se realizó el cambio.
     */
    @JoinColumn(name = "idColumna", referencedColumnName = "id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AudColumna idColumna;
    
    /**
     * Valor de la columna antes del cambio.
     */
    @Lob
    @Column(name = "valorAnterior")
    private String valorAnterior;
    
    /**
     * Valor de la columna despues del cambio.
     */
    @Lob
    @Column(name = "valorNuevo")
    private String valorNuevo;

    @Basic(optional = true)
    @Column(name = "idRegistroModificado")
    private Long idRegistroModificado;
    
    /**
     * Método constructor vacío.
     */
    public Auditoria() {
    }

    /**
     * Método constructor que recibe el identificador de la Auditoria.
     * @param id: Identificador del registro de auditoria.
     */
    public Auditoria(Long id) {
        this.id = id;
    }

    /**
     * Método constructor que recibe el identificador de la auditoria y la fecha de cambio.
     * @param id: Identificador del registro de auditoria.
     * @param fechaCambio: Fecha y hora en que se ejecuto el cambio.
     */
    public Auditoria(Long id, Date fechaCambio) {
        this.id = id;
        this.fechaCambio = fechaCambio;
    }
    
    /**
     * Método constructor que recibe los atributos de la clase.
     * @param fechaCambio: Fecha y hora en que se ejecuto el cambio.
     * @param idUsuario: Usuario que realizó el cambio
     * @param idTabla: Identificador de la tabla en la cual se realizó el cambio.
     * @param idColumna: Identificador de la columna de la tabla en la cual se realizó el cambio.
     * @param valorAnterior: Valor de la columna antes del cambio.
     * @param valorNuevo: Valor de la columna despues del cambio.
     */
    public Auditoria(Date fechaCambio, SgrUsuario idUsuario, AudTabla idTabla, AudColumna idColumna, String valorAnterior, String valorNuevo) {
        this.fechaCambio = fechaCambio;
        this.idUsuario = idUsuario;
        this.idTabla = idTabla;
        this.idColumna = idColumna;
        this.valorAnterior = valorAnterior;
        this.valorNuevo = valorNuevo;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Date fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public void setValorAnterior(String valorAnterior) {
        this.valorAnterior = valorAnterior;
    }

    public String getValorNuevo() {
        return valorNuevo;
    }

    public void setValorNuevo(String valorNuevo) {
        this.valorNuevo = valorNuevo;
    }

    public AudColumna getIdColumna() {
        return idColumna;
    }

    public void setIdColumna(AudColumna idColumna) {
        this.idColumna = idColumna;
    }

    public AudTabla getIdTabla() {
        return idTabla;
    }

    public void setIdTabla(AudTabla idTabla) {
        this.idTabla = idTabla;
    }

    public SgrUsuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(SgrUsuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Long getIdRegistroModificado() {
        return idRegistroModificado;
    }

    public void setIdRegistroModificado(Long idRegistroModificado) {
        this.idRegistroModificado = idRegistroModificado;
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
        if (!(object instanceof Auditoria)) {
            return false;
        }
        Auditoria other = (Auditoria) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.Auditoria[ id=" + id + " ]";
    }

}