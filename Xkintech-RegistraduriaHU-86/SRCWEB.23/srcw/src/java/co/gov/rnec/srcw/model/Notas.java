/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p>
 * Clase modelo usada para mapear la tabla
 * <code>notas</code>.
 * <br>
 * Fecha de Creación: 27/06/2013
 * </p>
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "notas")
@NamedQueries({
    @NamedQuery(name = "Notas.findAll", query = "SELECT n FROM Notas n"),
    @NamedQuery(name = "Notas.findByCodNota", query = "SELECT n FROM Notas n WHERE n.codNota = :codNota"),
    @NamedQuery(name = "Notas.findByDescripcionNota", query = "SELECT n FROM Notas n WHERE n.descripcionNota like :descripcionNota"),
    @NamedQuery(name = "Notas.findByIdDocAntecedentesRCEventos", query = "SELECT DISTINCT n FROM TipoAntecedenteNotaRCx t INNER JOIN t.codNota n WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx IN (:tipoEventosRCx) AND t.tipoDocAntecedente.codTipoDocAntecedente IN (:codTipoDocAntecedente) AND t.aplica = :aplica ORDER BY n.descripcionNota ASC"),
    @NamedQuery(name = "Notas.findByIdDocAntecedentesRCEvento", query = "SELECT DISTINCT n FROM TipoAntecedenteNotaRCx t INNER JOIN t.codNota n WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx IN (:tipoEventosRCx) AND t.tipoDocAntecedente.codTipoDocAntecedente IN (:codTipoDocAntecedente) AND t.aplica = :aplica ORDER BY n.descripcionNota ASC"),
    @NamedQuery(name = "Notas.findByIdDocAntecedentesRCEventoAndNotaRcm", query = "SELECT DISTINCT n FROM TipoAntecedenteNotaRCx t INNER JOIN t.codNota n WHERE t.tipoRC = :tipoRC AND t.tipoEventoRCx.codTipoEventoRCx IN (:tipoEventosRCx) AND (t.tipoDocAntecedente.codTipoDocAntecedente = :codTipoDocAntecedente OR t.tipoDocAntecedente.codTipoDocAntecedente = :codTipoDocAntecedenteRCM) AND t.aplica = :aplica ORDER BY n.descripcionNota ASC")
})
public class Notas implements Serializable {

    private static final long serialVersionUID = 48L;
    @Id
    @Basic(optional = false)
    @Column(name = "codNota")
    private Integer codNota;
    @Column(name = "descripcionNota")
    private String descripcionNota;
    /**
     * <p>Descripción de la nota ingresada por el usuario.</p>
     * <p>No es almacenado en la tabla {@code notas}</p>
     */
    @Transient
    private String descripcionUsuario;
    /**
     * <p>Fecha en que se adiciona la nota a un registro civil.</p>
     * <p>No es almacenado en la tabla {@code notas}</p>
     */
    @Transient
    private String fechaDeRegistro;
    /*
     * Atributo usado en la seccion de vista del proyecto para indicar que es una
     * nota que no se deja eliminar, este atributo no es persistente
     */
    @Transient
    private Boolean notForDelete;
    /*
     * Atributo usado en la seccion de vista del proyecto para indicar que el texto de la
     * nota es oblitagorio, este atributo no es persistente
     */
    @Transient
    private Boolean descripcionUsuarioMandatory = Boolean.FALSE;
    
    /*
     * Atributo usado en la seccion de vista del proyecto para indicar que el texto de la
     * nota es editable, este atributo no es persistente
     */
    @Transient
    private Boolean editable = Boolean.TRUE;
    
    /*
     * Atributo usado en la seccion de vista del proyecto para indicar 
     * si la nota tiene forma o no, este atributo no es persistente
     */
    @Transient
    private Boolean tieneFirma = Boolean.FALSE;
    
    @OneToMany(mappedBy = "codNota")
    private List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList;
    @OneToMany(mappedBy = "nota")
    private List<ActualizacionesSirc> actualizacionesSircs;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "codNota")
    private List<NotaRCTemp> notaRCTempList;

    /**
     *
     */
    public Notas() {
    }

    /**
     *
     * @param codNota
     */
    public Notas(Integer codNota) {
        this.codNota = codNota;
    }

    /**
     *
     * @return
     */
    public Integer getCodNota() {
        return codNota;
    }

    /**
     *
     * @param codNota
     */
    public void setCodNota(Integer codNota) {
        this.codNota = codNota;
    }

    /**
     *
     * @return
     */
    public String getDescripcionNota() {
        return descripcionNota;
    }

    /**
     *
     * @param descripcionNota
     */
    public void setDescripcionNota(String descripcionNota) {
        this.descripcionNota = descripcionNota;
    }

    /**
     *
     * @return
     */
    public List<TipoAntecedenteNotaRCx> getTipoAntecedenteNotaRCxList() {
        return tipoAntecedenteNotaRCxList;
    }

    /**
     *
     * @param tipoAntecedenteNotaRCxList
     */
    public void setTipoAntecedenteNotaRCxList(List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList) {
        this.tipoAntecedenteNotaRCxList = tipoAntecedenteNotaRCxList;
    }

    /**
     * <p>Retorna la descripción de la nota ingresada por el usuario.</p>
     *
     * @return {@link #descripcionUsuario}.
     */
    public String getDescripcionUsuario() {
        return descripcionUsuario;
    }

    /**
     * <p>Establece la descripción de la nota ingresada por el usuario.</p>
     *
     * @param descripcionUsuario descripción de la nota.
     */
    public void setDescripcionUsuario(String descripcionUsuario) {
        this.descripcionUsuario = descripcionUsuario;
    }

    /**
     * <p>Retorna la fecha de asignación de la nota a un registro civil.</p>
     *
     * @return {@link #fechaDeRegistro}.
     */
    public String getFechaDeRegistro() {
        return fechaDeRegistro;
    }

    /**
     * <p>Establece la fecha de asignación de la nota a un registro civil.</p>
     *
     * @param fechaDeRegistro fecha de asignación de nota.
     */
    public void setFechaDeRegistro(String fechaDeRegistro) {
        this.fechaDeRegistro = fechaDeRegistro;
    }

    /**
     * @return {@link #actualizacionesSircs}.
     */
    public List<ActualizacionesSirc> getActualizacionesSircs() {
        return actualizacionesSircs;
    }

    /**
     * @param actualizacionesSircs
     */
    public void setActualizacionesSircs(List<ActualizacionesSirc> actualizacionesSircs) {
        this.actualizacionesSircs = actualizacionesSircs;
    }

    /**
     * @return the notForDelete
     */
    public Boolean getNotForDelete() {
        return notForDelete;
    }

    /**
     * @param notForDelete the notForDelete to set
     */
    public void setNotForDelete(Boolean notForDelete) {
        this.notForDelete = notForDelete;
    }

    /**
     * @return the descripcionUsuarioMandatory
     */
    public Boolean getDescripcionUsuarioMandatory() {
        return descripcionUsuarioMandatory;
    }

    /**
     * @param descripcionUsuarioMandatory the descripcionUsuarioMandatory to set
     */
    public void setDescripcionUsuarioMandatory(Boolean descripcionUsuarioMandatory) {
        this.descripcionUsuarioMandatory = descripcionUsuarioMandatory;
    }

    @XmlTransient
    public List<NotaRCTemp> getNotaRCTempList() {
        return notaRCTempList;
    }

    public void setNotaRCTempList(List<NotaRCTemp> notaRCTempList) {
        this.notaRCTempList = notaRCTempList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codNota != null ? codNota.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Notas)) {
            return false;
        }
        Notas other = (Notas) object;
        if ((this.codNota == null && other.codNota != null)
                || (this.codNota != null && !this.codNota.equals(other.codNota))
                || (this.descripcionUsuario == null && other.descripcionUsuario != null)
                || (this.descripcionUsuario != null && !this.descripcionUsuario.equals(other.descripcionUsuario))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Notas[ codNota=" + codNota + " ]";
    }

    /**
     * @return the editable
     */
    public Boolean getEditable() {
        return editable;
    }

    /**
     * @param editable the editable to set
     */
    public void setEditable(Boolean editable) {
        this.editable = editable;
    }

    /**
     *
     * @return
     */
    public Boolean getTieneFirma() {
        return tieneFirma;
    }

    /**
     *
     * @param tieneFirma
     */
    public void setTieneFirma(Boolean tieneFirma) {
        this.tieneFirma = tieneFirma;
    }
    
    
}
