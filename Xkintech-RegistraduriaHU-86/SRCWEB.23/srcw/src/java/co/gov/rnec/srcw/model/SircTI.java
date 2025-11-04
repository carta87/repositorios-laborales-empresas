/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityManager;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Query;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;
import co.gov.rnec.srcw.modelreader.IntrospectionSerializable;
import co.gov.rnec.srcw.modelreader.ModelChecker;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "VTI")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircTI.findAll", query = "SELECT s FROM SircTI s"),
    @NamedQuery(name = "SircTI.findByNumDocIdentidad", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad"),
    @NamedQuery(name = "SircTI.findByNombre1", query = "SELECT s FROM SircTI s WHERE s.nombre1 = :nombre1"),
    @NamedQuery(name = "SircTI.findByNombre2", query = "SELECT s FROM SircTI s WHERE s.nombre2 = :nombre2"),
    @NamedQuery(name = "SircTI.findByApellido1", query = "SELECT s FROM SircTI s WHERE s.apellido1 = :apellido1"),
    @NamedQuery(name = "SircTI.findByApellido2", query = "SELECT s FROM SircTI s WHERE s.apellido2 = :apellido2"),
    @NamedQuery(name = "SircTI.findBySexo", query = "SELECT s FROM SircTI s WHERE s.sexo = :sexo"),
    @NamedQuery(name = "SircTI.findByFechaNacimiento", query = "SELECT s FROM SircTI s WHERE s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircTI.findByPaisNacimiento", query = "SELECT s FROM SircTI s WHERE s.paisNacimiento = :paisNacimiento"),
    @NamedQuery(name = "SircTI.findByDeptoNacimiento", query = "SELECT s FROM SircTI s WHERE s.deptoNacimiento = :deptoNacimiento"),
    @NamedQuery(name = "SircTI.findByMpioNacimiento", query = "SELECT s FROM SircTI s WHERE s.mpioNacimiento = :mpioNacimiento"),
    @NamedQuery(name = "SircTI.findByCorregNacimiento", query = "SELECT s FROM SircTI s WHERE s.corregNacimiento = :corregNacimiento"),    
    @NamedQuery(name = "SircTI.findByConsultaEnLoteDocumentoCompleta", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteDocumentoFN", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteDocumentoLN", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteDocumentoLNSinCorreg", query = "SELECT s FROM SircTI s WHERE s.numDocIdentidad = :numDocIdentidad AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombresCompleta", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento)"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL)"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombres", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2)"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombresFN", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento)"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombresLN", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento)"),
    @NamedQuery(name = "SircTI.findByConsultaEnLoteNombresLNSinCorreg", query = "SELECT s FROM SircTI s WHERE (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento = :paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL)")
})
public class SircTI extends IntrospectionSerializable implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "numDocIdentidad", length=20)
    private String numDocIdentidad;
    
    @Column(name = "nombre1", length=60)
    private String nombre1;
    
    @Column(name = "nombre2", length=60)
    private String nombre2;
    
    @Column(name = "apellido1", length=60)
    private String apellido1;
    
    @Column(name = "apellido2", length=60)
    private String apellido2;
    
    @Column(name = "sexo")
    private String sexo;
    
    @Column(name = "fechaNacimiento")
    @ModelChecker(format="yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimiento;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "paisNacimiento")
    private Integer paisNacimiento;
    
    @ModelChecker(numberLenght=2)
    @Column(name = "deptoNacimiento")
    private Short deptoNacimiento;
    
    @ModelChecker(numberLenght=6)
    @Column(name = "mpioNacimiento")
    private Integer mpioNacimiento;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "corregNacimiento")
    private Integer corregNacimiento;
    
    @Column(name = "codGrupoSang", length=5)
    private Integer codGrupoSang;
    
    //@Column(name = "fechaCreacionRegistro")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaCreacionRegistro;
    
    //@Column(name = "fechaUltimaActualizacion")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaUltimaActualizacion;
    
    public SircTI() {
    }
    
    public SircTI(String numDocIdentidad) {
        this.numDocIdentidad = numDocIdentidad;
    }
    
    public String getNumDocIdentidad() {
        return numDocIdentidad;
    }
    
    public void setNumDocIdentidad(String numDocIdentidad) {
        this.numDocIdentidad = numDocIdentidad;
    }
    
    public String getNombre1() {
        return nombre1;
    }
    
    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }
    
    public String getNombre2() {
        return nombre2;
    }
    
    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }
    
    public String getApellido1() {
        return apellido1;
    }
    
    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }
    
    public String getApellido2() {
        return apellido2;
    }
    
    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }
    
    public String getSexo() {
        return sexo;
    }
    
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }
    
    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }
    
    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public Integer getPaisNacimiento() {
        return paisNacimiento;
    }
    
    public void setPaisNacimiento(Integer paisNacimiento) {
        this.paisNacimiento = paisNacimiento;
    }
    
    public Short getDeptoNacimiento() {
        return deptoNacimiento;
    }
    
    public void setDeptoNacimiento(Short deptoNacimiento) {
        this.deptoNacimiento = deptoNacimiento;
    }
    
    public Integer getMpioNacimiento() {
        return mpioNacimiento;
    }
    
    public void setMpioNacimiento(Integer mpioNacimiento) {
        this.mpioNacimiento = mpioNacimiento;
    }
    
    public Integer getCorregNacimiento() {
        return corregNacimiento;
    }
    
    public void setCorregNacimiento(Integer corregNacimiento) {
        this.corregNacimiento = corregNacimiento;
    }
    
    /**
     * <p>Retorna el grupo sanguíneo.</p>
     * @return {@link #codGrupoSang}.
     */
    public Integer getCodGrupoSang() {
        return codGrupoSang;
    }
    
    /**
     * <p>Establece el grupo sanguíneo.</p>
     * @param codGrupoSang grupo sanguíneo a asignar.
     */
    public void setCodGrupoSang(Integer codGrupoSang) {
        this.codGrupoSang = codGrupoSang;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (numDocIdentidad != null ? numDocIdentidad.hashCode() : 0);
        return hash;
    }
    
    public Date getFechaCreacionRegistro() {
        return fechaCreacionRegistro;
    }
    
    @Override
    public void setFechaCreacionRegistro(Date fechaCreacionRegistro) {
        this.fechaCreacionRegistro = fechaCreacionRegistro;
    }
    
    public Date getFechaUltimaActualizacion() {
        return fechaUltimaActualizacion;
    }
    
    @Override
    public void setFechaUltimaActualizacion(Date fechaUltimaActualizacion) {
        this.fechaUltimaActualizacion = fechaUltimaActualizacion;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SircTI)) {
            return false;
        }
        SircTI other = (SircTI) object;
        if ((this.numDocIdentidad == null && other.numDocIdentidad != null) || (this.numDocIdentidad != null && !this.numDocIdentidad.equals(other.numDocIdentidad))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.SircTI[ numDocIdentidad=" + numDocIdentidad + " ]";
    }
    
    /**
     * Permite saber si existe ya un registro de SircTI dada su lave numDocIdentidad.
     * @param em El administrador de entidades
     * @return El objeto de la base de datos con el mismo numDocIdentidad 
     * si existe previamente, o de lo contrario nulo.
     */
    public IntrospectionSerializable searchOldEntity(EntityManager em) {
            Query q = em.createNamedQuery("SircTI.findByNumDocIdentidad");
            q.setParameter("numDocIdentidad",numDocIdentidad);
            List<?> todoList = q.getResultList();
        if (todoList.size()==0)
            return null;
            return (IntrospectionSerializable) todoList.get(0);
    }
    
    /**
     * Este metodo entrega la lista de los atributos
     * ordenados como se espera en los archivos de texto plano
     * para SircRCNNuipTI
     * @return Lista ordenada de nombres de atributos
     */
    @Override
    public String[] getOrderedFields() {
        return new String[] {
            "numDocIdentidad",
            "nombre1",
            "nombre2",
            "apellido1",
            "apellido2",
            "sexo",
            "fechaNacimiento",
            "paisNacimiento",
            "deptoNacimiento",
            "mpioNacimiento",
            "corregNacimiento",
            "codGrupoSang"
        };
    }
}