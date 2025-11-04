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
import javax.persistence.Id;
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
@Table(name = "eventosProgramados")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EventosProgramados.findAll", query = "SELECT e FROM EventosProgramados e"),
    @NamedQuery(name = "EventosProgramados.findByCodigo", query = "SELECT e FROM EventosProgramados e WHERE e.codigo = :codigo"),
    @NamedQuery(name = "EventosProgramados.findByNombreEvento", query = "SELECT e FROM EventosProgramados e WHERE e.nombreEvento = :nombreEvento"),
    @NamedQuery(name = "EventosProgramados.findByGrupoEvento", query = "SELECT e FROM EventosProgramados e WHERE e.grupoEvento = :grupoEvento"),
    @NamedQuery(name = "EventosProgramados.findByUltimaEjecucion", query = "SELECT e FROM EventosProgramados e WHERE e.ultimaEjecucion = :ultimaEjecucion")})
public class EventosProgramados implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Código de identificación del evento. */
    @Id
    @Basic(optional = false)
    @Column(name = "codigo")
    private String codigo;
    
    /** Nombre del evento. */
    @Basic(optional = false)
    @Column(name = "nombreEvento")
    private String nombreEvento;
    
    /** Grupo al cual pertenece el evento. */
    @Basic(optional = false)
    @Column(name = "grupoEvento")
    private String grupoEvento;
    
    /** Fecha y hora de la última ejecución del evento. */
    @Basic(optional = false)
    @Column(name = "ultimaEjecucion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ultimaEjecucion;
    
    /** Expresion para tipos de periodos avanzados */
    @Basic(optional = true)
    @Column(name = "expresion")
    private String expresion;
   
        /**
     * <p>Crea una instancia {@code EventosProgramados} vacía.</p>
     */
    public EventosProgramados() {
    }
    
    /**
     * <p>Crea una instancia {@code EventosProgramados} con el código del evento.</p>
     */
    public EventosProgramados(String codigo) {
        this.codigo = codigo;
    }
    
    /**
     * <p>Crea una instancia {@code EventosProgramados} con los atributos de la clase.</p>
     * 
     * @param codigo
     *        Código de identificación del evento
     * 
     * @param nombreEvento
     *        Nombre del evento
     * 
     * @param grupoEvento
     *        Grupo al cual pertenece el evento
     * 
     * @param periodicidad
     *        Forma de ejecución: D-Diaria, W-Semanal, M-Mensual, T-Trimestral, S-Semestral, A-Anual
     * 
     * @param ejecucion
     *        Momento de ejecución: día del mes, mes del año, etc.
     * 
     * @param horaMinuto
     *        Hora y minuto de ejecución
     * 
     * @param ultimaEjecucion
     *        Fecha y hora de la última ejecución del evento
     * 
     * @param duracionEvento
     *        Horas de duracíon del evento
     */
    public EventosProgramados(String codigo, String nombreEvento, String grupoEvento, 
            char periodicidad, int ejecucion, Date horaMinuto, Date ultimaEjecucion, 
            int duracionEvento) {
        this.codigo = codigo;
        this.nombreEvento = nombreEvento;
        this.grupoEvento = grupoEvento;
        this.ultimaEjecucion = ultimaEjecucion;
    }
    
    /**
     * 
     */
    public String getCodigo() {
        return codigo;
    }
    
    /**
     * 
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    
    /**
     * 
     */
    public String getNombreEvento() {
        return nombreEvento;
    }
    
    /**
     * 
     */
    public void setNombreEvento(String nombreEvento) {
        this.nombreEvento = nombreEvento;
    }
    
    /**
     * 
     */
    public String getGrupoEvento() {
        return grupoEvento;
    }
    
    /**
     * 
     */
    public void setGrupoEvento(String grupoEvento) {
        this.grupoEvento = grupoEvento;
    }
    
    /**
     * 
     */
    public Date getUltimaEjecucion() {
        return ultimaEjecucion;
    }
    
    /**
     * 
     */
    public void setUltimaEjecucion(Date ultimaEjecucion) {
        this.ultimaEjecucion = ultimaEjecucion;
    }

    public String getExpresion() {
        return expresion;
    }

    public void setExpresion(String expresion) {
        this.expresion = expresion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codigo != null ? codigo.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof EventosProgramados)) {
            return false;
        }
        EventosProgramados other = (EventosProgramados) object;
        if ((this.codigo == null && other.codigo != null) || (this.codigo != null && !this.codigo.equals(other.codigo))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EventosProgramados[ codigo=" + codigo + " ]";
    }
}
