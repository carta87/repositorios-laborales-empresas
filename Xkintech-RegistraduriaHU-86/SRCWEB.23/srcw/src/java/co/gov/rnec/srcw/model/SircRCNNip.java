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
import javax.xml.bind.annotation.XmlRootElement;

import co.gov.rnec.srcw.modelreader.IntrospectionSerializable;
import co.gov.rnec.srcw.modelreader.ModelChecker;
import javax.persistence.Transient;

/**
 * <p>
 * </p>
 * <p>
 * Fecha de Creación: 17/05/2013</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "VNIPRCN")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircRCNNip.findAll", query = "SELECT s FROM SircRCNNip s"),
    @NamedQuery(name = "SircRCNNip.findBySerial", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial"),
    @NamedQuery(name = "SircRCNNip.findBySerialEstadoOficina", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.estado = :estado AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCNNip.findBySerialInEstadoOficina", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.estado IN (:estado) AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCNNip.findByFechaInscripcion", query = "SELECT s FROM SircRCNNip s WHERE s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCNNip.findByEstado", query = "SELECT s FROM SircRCNNip s WHERE s.estado = :estado"),
    @NamedQuery(name = "SircRCNNip.findByNip_EstadoValido", query = "SELECT s FROM SircRCNNip s WHERE s.nip = :nip AND s.estado LIKE '%VALIDO%' and s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCNNip.findByCodOficina", query = "SELECT s FROM SircRCNNip s WHERE s.codOficina = :codOficina"),
    @NamedQuery(name = "SircRCNNip.findByClaseDoc", query = "SELECT s FROM SircRCNNip s WHERE s.claseDoc = :claseDoc"),
    @NamedQuery(name = "SircRCNNip.findByNombre1", query = "SELECT s FROM SircRCNNip s WHERE s.nombre1 = :nombre1"),
    @NamedQuery(name = "SircRCNNip.findByNombre2", query = "SELECT s FROM SircRCNNip s WHERE s.nombre2 = :nombre2"),
    @NamedQuery(name = "SircRCNNip.findByApellido1", query = "SELECT s FROM SircRCNNip s WHERE s.apellido1 = :apellido1"),
    @NamedQuery(name = "SircRCNNip.findByApellido2", query = "SELECT s FROM SircRCNNip s WHERE s.apellido2 = :apellido2"),
    @NamedQuery(name = "SircRCNNip.findBySexo", query = "SELECT s FROM SircRCNNip s WHERE s.sexo = :sexo"),
    @NamedQuery(name = "SircRCNNip.findByFechaNacimiento", query = "SELECT s FROM SircRCNNip s WHERE s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByPaisNacimiento", query = "SELECT s FROM SircRCNNip s WHERE s.paisNacimiento = :paisNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByDeptoNacimiento", query = "SELECT s FROM SircRCNNip s WHERE s.deptoNacimiento = :deptoNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByMpioNacimiento", query = "SELECT s FROM SircRCNNip s WHERE s.mpioNacimiento = :mpioNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByCorregNacimiento", query = "SELECT s FROM SircRCNNip s WHERE s.corregNacimiento = :corregNacimiento"),
    @NamedQuery(name = "SircRCNNip.findBySegundaNacionalidadInscrito", query = "SELECT s FROM SircRCNNip s WHERE s.segundaNacionalidadInscrito = :segundaNacionalidadInscrito"),
    @NamedQuery(name = "SircRCNNip.findByHoraNacimientoInscrito", query = "SELECT s FROM SircRCNNip s WHERE s.horaNacimientoInscrito = :horaNacimientoInscrito"),
    @NamedQuery(name = "SircRCNNip.findByGrupoSang", query = "SELECT s FROM SircRCNNip s WHERE s.grupoSang = :grupoSang"),
    @NamedQuery(name = "SircRCNNip.findByTipoFiliacion", query = "SELECT s FROM SircRCNNip s WHERE s.tipoFiliacion = :tipoFiliacion"),
    @NamedQuery(name = "SircRCNNip.findByTipoDocAntecedente", query = "SELECT s FROM SircRCNNip s WHERE s.tipoDocAntecedente = :tipoDocAntecedente"),
    @NamedQuery(name = "SircRCNNip.findByNumCertificadoNacidoVivo", query = "SELECT s FROM SircRCNNip s WHERE s.numCertificadoNacidoVivo = :numCertificadoNacidoVivo"),
    @NamedQuery(name = "SircRCNNip.findByClaseDocMadre", query = "SELECT s FROM SircRCNNip s WHERE s.claseDocMadre = :claseDocMadre"),
    @NamedQuery(name = "SircRCNNip.findByNumDocMadre", query = "SELECT s FROM SircRCNNip s WHERE s.numDocMadre = :numDocMadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimerApellidoMadre", query = "SELECT s FROM SircRCNNip s WHERE s.primerApellidoMadre = :primerApellidoMadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundoApellidoMadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundoApellidoMadre = :segundoApellidoMadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimerNombreMadre", query = "SELECT s FROM SircRCNNip s WHERE s.primerNombreMadre = :primerNombreMadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundoNombreMadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundoNombreMadre = :segundoNombreMadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimeraNacionalidadMadre", query = "SELECT s FROM SircRCNNip s WHERE s.primeraNacionalidadMadre = :primeraNacionalidadMadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundaNacionalidadMadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundaNacionalidadMadre = :segundaNacionalidadMadre"),
    @NamedQuery(name = "SircRCNNip.findByClaseDocPadre", query = "SELECT s FROM SircRCNNip s WHERE s.claseDocPadre = :claseDocPadre"),
    @NamedQuery(name = "SircRCNNip.findByNumDocPadre", query = "SELECT s FROM SircRCNNip s WHERE s.numDocPadre = :numDocPadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimerApellidoPadre", query = "SELECT s FROM SircRCNNip s WHERE s.primerApellidoPadre = :primerApellidoPadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundoApellidoPadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundoApellidoPadre = :segundoApellidoPadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimerNombrePadre", query = "SELECT s FROM SircRCNNip s WHERE s.primerNombrePadre = :primerNombrePadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundoNombrePadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundoNombrePadre = :segundoNombrePadre"),
    @NamedQuery(name = "SircRCNNip.findByPrimeraNacionalidadPadre", query = "SELECT s FROM SircRCNNip s WHERE s.primeraNacionalidadPadre = :primeraNacionalidadPadre"),
    @NamedQuery(name = "SircRCNNip.findBySegundaNacionalidadPadre", query = "SELECT s FROM SircRCNNip s WHERE s.segundaNacionalidadPadre = :segundaNacionalidadPadre"),
    @NamedQuery(name = "SircRCNNip.findByClaseDocDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.claseDocDeclarante = :claseDocDeclarante"),
    @NamedQuery(name = "SircRCNNip.findByNumDocDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.numDocDeclarante = :numDocDeclarante"),
    @NamedQuery(name = "SircRCNNip.findByPrimerApellidoDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.primerApellidoDeclarante = :primerApellidoDeclarante"),
    @NamedQuery(name = "SircRCNNip.findBySegundoApellidoDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.segundoApellidoDeclarante = :segundoApellidoDeclarante"),
    @NamedQuery(name = "SircRCNNip.findByPrimerNombreDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.primerNombreDeclarante = :primerNombreDeclarante"),
    @NamedQuery(name = "SircRCNNip.findBySegundoNombreDeclarante", query = "SELECT s FROM SircRCNNip s WHERE s.segundoNombreDeclarante = :segundoNombreDeclarante"),
    @NamedQuery(name = "SircRCNNip.findByClaseDocTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.claseDocTestigo1 = :claseDocTestigo1"),
    @NamedQuery(name = "SircRCNNip.findByNumDocTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.numDocTestigo1 = :numDocTestigo1"),
    @NamedQuery(name = "SircRCNNip.findByPrimerApellidoTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.primerApellidoTestigo1 = :primerApellidoTestigo1"),
    @NamedQuery(name = "SircRCNNip.findBySegundoApellidoTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.segundoApellidoTestigo1 = :segundoApellidoTestigo1"),
    @NamedQuery(name = "SircRCNNip.findByPrimerNombreTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.primerNombreTestigo1 = :primerNombreTestigo1"),
    @NamedQuery(name = "SircRCNNip.findBySegundoNombreTestigo1", query = "SELECT s FROM SircRCNNip s WHERE s.segundoNombreTestigo1 = :segundoNombreTestigo1"),
    @NamedQuery(name = "SircRCNNip.findByClaseDocTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.claseDocTestigo2 = :claseDocTestigo2"),
    @NamedQuery(name = "SircRCNNip.findByNumDocTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.numDocTestigo2 = :numDocTestigo2"),
    @NamedQuery(name = "SircRCNNip.findByPrimerApellidoTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.primerApellidoTestigo2 = :primerApellidoTestigo2"),
    @NamedQuery(name = "SircRCNNip.findBySegundoApellidoTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.segundoApellidoTestigo2 = :segundoApellidoTestigo2"),
    @NamedQuery(name = "SircRCNNip.findByPrimerNombreTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.primerNombreTestigo2 = :primerNombreTestigo2"),
    @NamedQuery(name = "SircRCNNip.findBySegundoNombreTestigo2", query = "SELECT s FROM SircRCNNip s WHERE s.segundoNombreTestigo2 = :segundoNombreTestigo2"),
    @NamedQuery(name = "SircRCNNip.findByNombreFuncionarioAutoriza", query = "SELECT s FROM SircRCNNip s WHERE s.nombreFuncionarioAutoriza = :nombreFuncionarioAutoriza"),
    @NamedQuery(name = "SircRCNNip.findByNotas", query = "SELECT s FROM SircRCNNip s WHERE s.notas = :notas"),
    @NamedQuery(name = "SircRCNNip.findByNumDoc", query = "SELECT s FROM SircRCNNip s WHERE s.numDoc = :numDoc"),
    @NamedQuery(name = "SircRCNNip.findByClaseNumDoc", query = "SELECT s FROM SircRCNNip s WHERE s.claseDoc = :claseDoc AND s.numDoc = :numDoc"),
    @NamedQuery(name = "SircRCNNip.findByNip", query = "SELECT s FROM SircRCNNip s WHERE s.nip = :nip"),
    @NamedQuery(name = "SircRCNNip.findByNipEstado", query = "SELECT s FROM SircRCNNip s WHERE s.nip = :nip AND s.estado in ('VALIDO', 'AUTORIZADO')"),
    @NamedQuery(name = "SircRCNNip.findByNipInEstado", query = "SELECT s FROM SircRCNNip s WHERE s.nip = :nip AND s.estado in (:estado)"),
    @NamedQuery(name = "SircRCNNip.findByNAFS", query = "SELECT s from SircRCNNip s WHERE s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByNAFSA2Nulo", query = "SELECT s from SircRCNNip s WHERE s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND (s.apellido2 IS NULL OR s.apellido2 = '') AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByNAFSN2Nulo", query = "SELECT s from SircRCNNip s WHERE s.nombre1 = :nombre1 AND (s.nombre2 IS NULL OR s.nombre2 = '') AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNip.findByNAFSA2N2Nulo", query = "SELECT s from SircRCNNip s WHERE s.nombre1 = :nombre1 AND (s.nombre2 IS NULL OR s.nombre2 = '') AND s.apellido1 = :apellido1 AND (s.apellido2 IS NULL OR s.apellido2 = '') AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNip.findBySerialFchInscripcion", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCNNip.findBySerialFechaEstadoInvalido", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND (s.estado NOT LIKE '%VALIDO%' or s.estado LIKE '%INVALIDO%')"),
    @NamedQuery(name = "SircRCNNip.findBySerialFechaEstadoValido", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado  LIKE '%VALIDO%' AND s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCNNip.findBySerialAndFechaInscripcion", query = "SELECT s FROM SircRCNNip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion")
})
public class SircRCNNip extends IntrospectionSerializable implements Serializable {

    private static final long serialVersionUID = 11000015L;

    @Id
    @Basic(optional = false)
    @Column(name = "SERIAL", length = 10)
    private String serial;

    @Id
    @Basic(optional = false)
    @Column(name = "fechaInscripcion")
    @ModelChecker(format = "yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;

    @Basic(optional = false)
    @ModelChecker(forceUpperCase = true, removeAccents = true, validarEstado = true)
    @Column(name = "estado", length = 20)
    private String estado;

    @Column(name = "codOficina", length = 3)
    private String codOficina;

    @Column(name = "claseDoc", length = 2)
    private String claseDoc;

    @Column(name = "nombre1", length = 60)
    private String nombre1;

    @Column(name = "nombre2", length = 60)
    private String nombre2;

    @Column(name = "apellido1", length = 60)
    private String apellido1;

    @Column(name = "apellido2", length = 60)
    private String apellido2;

    @Column(name = "sexo")
    private String sexo;

    @Column(name = "fechaNacimiento")
    @ModelChecker(format = "yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimiento;

    @ModelChecker(numberLenght = 5)
    @Column(name = "paisNacimiento")
    private Integer paisNacimiento;

    @ModelChecker(numberLenght = 2)
    @Column(name = "deptoNacimiento")
    private Short deptoNacimiento;

    @ModelChecker(numberLenght = 6)
    @Column(name = "mpioNacimiento")
    private Integer mpioNacimiento;

    @ModelChecker(numberLenght = 5)
    @Column(name = "corregNacimiento")
    private Integer corregNacimiento;

    @ModelChecker(numberLenght = 5)
    @Column(name = "primeraNacionalidadInscrito")
    private Integer primeraNacionalidadInscrito;

    @ModelChecker(numberLenght = 5)
    @Column(name = "segundaNacionalidadInscrito")
    private Integer segundaNacionalidadInscrito;

    @Column(name = "horaNacimientoInscrito")
    @ModelChecker(format = "HH:mm:ss")
    @Temporal(TemporalType.TIME)
    private Date horaNacimientoInscrito;

    @Column(name = "grupoSang", length = 2)
    private String grupoSang;

    @Column(name = "tipoFiliacion")
    private String tipoFiliacion;

    @Column(name = "tipoDocAntecedente", length = 2)
    private String tipoDocAntecedente;

    @Column(name = "numCertificadoNacidoVivo", length = 20)
    private String numCertificadoNacidoVivo;

    @Column(name = "claseDocMadre", length = 2)
    private String claseDocMadre;

    @Column(name = "numDocMadre", length = 20)
    private String numDocMadre;

    @Column(name = "primerApellidoMadre", length = 60)
    private String primerApellidoMadre;

    @Column(name = "segundoApellidoMadre", length = 60)
    private String segundoApellidoMadre;

    @Column(name = "primerNombreMadre", length = 60)
    private String primerNombreMadre;

    @Column(name = "segundoNombreMadre", length = 60)
    private String segundoNombreMadre;

    @ModelChecker(numberLenght = 5)
    @Column(name = "primeraNacionalidadMadre")
    private Integer primeraNacionalidadMadre;

    @ModelChecker(numberLenght = 5)
    @Column(name = "segundaNacionalidadMadre")
    private Integer segundaNacionalidadMadre;

    @Column(name = "claseDocPadre", length = 2)
    private String claseDocPadre;

    @Column(name = "numDocPadre", length = 20)
    private String numDocPadre;

    @Column(name = "primerApellidoPadre", length = 60)
    private String primerApellidoPadre;

    @Column(name = "segundoApellidoPadre", length = 60)
    private String segundoApellidoPadre;

    @Column(name = "primerNombrePadre", length = 60)
    private String primerNombrePadre;

    @Column(name = "segundoNombrePadre", length = 60)
    private String segundoNombrePadre;

    @ModelChecker(numberLenght = 5)
    @Column(name = "primeraNacionalidadPadre")
    private Integer primeraNacionalidadPadre;

    @ModelChecker(numberLenght = 5)
    @Column(name = "segundaNacionalidadPadre")
    private Integer segundaNacionalidadPadre;

    @Column(name = "claseDocDeclarante", length = 2)
    private String claseDocDeclarante;

    @Column(name = "tipoDeclarante", length = 1)
    private String tipoDeclarante;

    @Column(name = "tipoDeclaranteJuridico", length = 3)
    private String tipoDeclaranteJuridico;

    @Column(name = "numDocDeclarante", length = 20)
    private String numDocDeclarante;

    @Column(name = "primerApellidoDeclarante", length = 60)
    private String primerApellidoDeclarante;

    @Column(name = "segundoApellidoDeclarante", length = 60)
    private String segundoApellidoDeclarante;

    @Column(name = "primerNombreDeclarante", length = 60)
    private String primerNombreDeclarante;

    @Column(name = "segundoNombreDeclarante", length = 60)
    private String segundoNombreDeclarante;

    @Column(name = "claseDocTestigo1", length = 2)
    private String claseDocTestigo1;

    @Column(name = "numDocTestigo1", length = 20)
    private String numDocTestigo1;

    @Column(name = "primerApellidoTestigo1", length = 60)
    private String primerApellidoTestigo1;

    @Column(name = "segundoApellidoTestigo1", length = 60)
    private String segundoApellidoTestigo1;

    @Column(name = "primerNombreTestigo1", length = 60)
    private String primerNombreTestigo1;

    @Column(name = "segundoNombreTestigo1", length = 60)
    private String segundoNombreTestigo1;

    @Column(name = "claseDocTestigo2", length = 2)
    private String claseDocTestigo2;

    @Column(name = "numDocTestigo2", length = 20)
    private String numDocTestigo2;

    @Column(name = "primerApellidoTestigo2", length = 60)
    private String primerApellidoTestigo2;

    @Column(name = "segundoApellidoTestigo2", length = 60)
    private String segundoApellidoTestigo2;

    @Column(name = "primerNombreTestigo2", length = 60)
    private String primerNombreTestigo2;

    @Column(name = "segundoNombreTestigo2", length = 60)
    private String segundoNombreTestigo2;

    @Column(name = "nombreFuncionarioAutoriza", length = 120)
    private String nombreFuncionarioAutoriza;

    @Column(name = "notas", length = 500)
    private String notas;

    @Column(name = "numDoc", length = 30)
    private String numDoc;

    @Column(name = "nip", length = 11)
    private String nip;

    //@Column(name = "observaciones", length=500)
    @Transient
    private String observaciones;

    //@Column(name = "fechaCreacionRegistro")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaCreacionRegistro;

    //@Column(name = "fechaUltimaActualizacion")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaUltimaActualizacion;

    public SircRCNNip() {
    }

    public SircRCNNip(String serial) {
        this.serial = serial;
    }

    public SircRCNNip(String serial, String estado) {
        this.serial = serial;
        this.estado = estado;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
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

    public Integer getPrimeraNacionalidadInscrito() {
        return primeraNacionalidadInscrito;
    }

    public void setPrimeraNacionalidadInscrito(Integer primeraNacionalidadInscrito) {
        this.primeraNacionalidadInscrito = primeraNacionalidadInscrito;
    }

    public Integer getSegundaNacionalidadInscrito() {
        return segundaNacionalidadInscrito;
    }

    public void setSegundaNacionalidadInscrito(Integer segundaNacionalidadInscrito) {
        this.segundaNacionalidadInscrito = segundaNacionalidadInscrito;
    }

    public Date getHoraNacimientoInscrito() {
        return horaNacimientoInscrito;
    }

    public void setHoraNacimientoInscrito(Date horaNacimientoInscrito) {
        this.horaNacimientoInscrito = horaNacimientoInscrito;
    }

    public String getGrupoSang() {
        return grupoSang;
    }

    public void setGrupoSang(String grupoSang) {
        this.grupoSang = grupoSang;
    }

    public String getTipoFiliacion() {
        return tipoFiliacion;
    }

    public void setTipoFiliacion(String tipoFiliacion) {
        this.tipoFiliacion = tipoFiliacion;
    }

    public String getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(String tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    public String getNumCertificadoNacidoVivo() {
        return numCertificadoNacidoVivo;
    }

    public void setNumCertificadoNacidoVivo(String numCertificadoNacidoVivo) {
        this.numCertificadoNacidoVivo = numCertificadoNacidoVivo;
    }

    public String getClaseDocMadre() {
        return claseDocMadre;
    }

    public void setClaseDocMadre(String claseDocMadre) {
        this.claseDocMadre = claseDocMadre;
    }

    public String getNumDocMadre() {
        return numDocMadre;
    }

    public void setNumDocMadre(String numDocMadre) {
        this.numDocMadre = numDocMadre;
    }

    public String getPrimerApellidoMadre() {
        return primerApellidoMadre;
    }

    public void setPrimerApellidoMadre(String primerApellidoMadre) {
        this.primerApellidoMadre = primerApellidoMadre;
    }

    public String getSegundoApellidoMadre() {
        return segundoApellidoMadre;
    }

    public void setSegundoApellidoMadre(String segundoApellidoMadre) {
        this.segundoApellidoMadre = segundoApellidoMadre;
    }

    public String getPrimerNombreMadre() {
        return primerNombreMadre;
    }

    public void setPrimerNombreMadre(String primerNombreMadre) {
        this.primerNombreMadre = primerNombreMadre;
    }

    public String getSegundoNombreMadre() {
        return segundoNombreMadre;
    }

    public void setSegundoNombreMadre(String segundoNombreMadre) {
        this.segundoNombreMadre = segundoNombreMadre;
    }

    public Integer getPrimeraNacionalidadMadre() {
        return primeraNacionalidadMadre;
    }

    public void setPrimeraNacionalidadMadre(Integer primeraNacionalidadMadre) {
        this.primeraNacionalidadMadre = primeraNacionalidadMadre;
    }

    public Integer getSegundaNacionalidadMadre() {
        return segundaNacionalidadMadre;
    }

    public void setSegundaNacionalidadMadre(Integer segundaNacionalidadMadre) {
        this.segundaNacionalidadMadre = segundaNacionalidadMadre;
    }

    public String getClaseDocPadre() {
        return claseDocPadre;
    }

    public void setClaseDocPadre(String claseDocPadre) {
        this.claseDocPadre = claseDocPadre;
    }

    public String getNumDocPadre() {
        return numDocPadre;
    }

    public void setNumDocPadre(String numDocPadre) {
        this.numDocPadre = numDocPadre;
    }

    public String getPrimerApellidoPadre() {
        return primerApellidoPadre;
    }

    public void setPrimerApellidoPadre(String primerApellidoPadre) {
        this.primerApellidoPadre = primerApellidoPadre;
    }

    public String getSegundoApellidoPadre() {
        return segundoApellidoPadre;
    }

    public void setSegundoApellidoPadre(String segundoApellidoPadre) {
        this.segundoApellidoPadre = segundoApellidoPadre;
    }

    public String getPrimerNombrePadre() {
        return primerNombrePadre;
    }

    public void setPrimerNombrePadre(String primerNombrePadre) {
        this.primerNombrePadre = primerNombrePadre;
    }

    public String getSegundoNombrePadre() {
        return segundoNombrePadre;
    }

    public void setSegundoNombrePadre(String segundoNombrePadre) {
        this.segundoNombrePadre = segundoNombrePadre;
    }

    public Integer getPrimeraNacionalidadPadre() {
        return primeraNacionalidadPadre;
    }

    public void setPrimeraNacionalidadPadre(Integer primeraNacionalidadPadre) {
        this.primeraNacionalidadPadre = primeraNacionalidadPadre;
    }

    public Integer getSegundaNacionalidadPadre() {
        return segundaNacionalidadPadre;
    }

    public void setSegundaNacionalidadPadre(Integer segundaNacionalidadPadre) {
        this.segundaNacionalidadPadre = segundaNacionalidadPadre;
    }

    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

    public String getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(String tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    public String getClaseDocDeclarante() {
        return claseDocDeclarante;
    }

    public void setClaseDocDeclarante(String claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
    }

    public String getNumDocDeclarante() {
        return numDocDeclarante;
    }

    public void setNumDocDeclarante(String numDocDeclarante) {
        this.numDocDeclarante = numDocDeclarante;
    }

    public String getPrimerApellidoDeclarante() {
        return primerApellidoDeclarante;
    }

    public void setPrimerApellidoDeclarante(String primerApellidoDeclarante) {
        this.primerApellidoDeclarante = primerApellidoDeclarante;
    }

    public String getSegundoApellidoDeclarante() {
        return segundoApellidoDeclarante;
    }

    public void setSegundoApellidoDeclarante(String segundoApellidoDeclarante) {
        this.segundoApellidoDeclarante = segundoApellidoDeclarante;
    }

    public String getPrimerNombreDeclarante() {
        return primerNombreDeclarante;
    }

    public void setPrimerNombreDeclarante(String primerNombreDeclarante) {
        this.primerNombreDeclarante = primerNombreDeclarante;
    }

    public String getSegundoNombreDeclarante() {
        return segundoNombreDeclarante;
    }

    public void setSegundoNombreDeclarante(String segundoNombreDeclarante) {
        this.segundoNombreDeclarante = segundoNombreDeclarante;
    }

    public String getClaseDocTestigo1() {
        return claseDocTestigo1;
    }

    public void setClaseDocTestigo1(String claseDocTestigo1) {
        this.claseDocTestigo1 = claseDocTestigo1;
    }

    public String getNumDocTestigo1() {
        return numDocTestigo1;
    }

    public void setNumDocTestigo1(String numDocTestigo1) {
        this.numDocTestigo1 = numDocTestigo1;
    }

    public String getPrimerApellidoTestigo1() {
        return primerApellidoTestigo1;
    }

    public void setPrimerApellidoTestigo1(String primerApellidoTestigo1) {
        this.primerApellidoTestigo1 = primerApellidoTestigo1;
    }

    public String getSegundoApellidoTestigo1() {
        return segundoApellidoTestigo1;
    }

    public void setSegundoApellidoTestigo1(String segundoApellidoTestigo1) {
        this.segundoApellidoTestigo1 = segundoApellidoTestigo1;
    }

    public String getPrimerNombreTestigo1() {
        return primerNombreTestigo1;
    }

    public void setPrimerNombreTestigo1(String primerNombreTestigo1) {
        this.primerNombreTestigo1 = primerNombreTestigo1;
    }

    public String getSegundoNombreTestigo1() {
        return segundoNombreTestigo1;
    }

    public void setSegundoNombreTestigo1(String segundoNombreTestigo1) {
        this.segundoNombreTestigo1 = segundoNombreTestigo1;
    }

    public String getClaseDocTestigo2() {
        return claseDocTestigo2;
    }

    public void setClaseDocTestigo2(String claseDocTestigo2) {
        this.claseDocTestigo2 = claseDocTestigo2;
    }

    public String getNumDocTestigo2() {
        return numDocTestigo2;
    }

    public void setNumDocTestigo2(String numDocTestigo2) {
        this.numDocTestigo2 = numDocTestigo2;
    }

    public String getPrimerApellidoTestigo2() {
        return primerApellidoTestigo2;
    }

    public void setPrimerApellidoTestigo2(String primerApellidoTestigo2) {
        this.primerApellidoTestigo2 = primerApellidoTestigo2;
    }

    public String getSegundoApellidoTestigo2() {
        return segundoApellidoTestigo2;
    }

    public void setSegundoApellidoTestigo2(String segundoApellidoTestigo2) {
        this.segundoApellidoTestigo2 = segundoApellidoTestigo2;
    }

    public String getPrimerNombreTestigo2() {
        return primerNombreTestigo2;
    }

    public void setPrimerNombreTestigo2(String primerNombreTestigo2) {
        this.primerNombreTestigo2 = primerNombreTestigo2;
    }

    public String getSegundoNombreTestigo2() {
        return segundoNombreTestigo2;
    }

    public void setSegundoNombreTestigo2(String segundoNombreTestigo2) {
        this.segundoNombreTestigo2 = segundoNombreTestigo2;
    }

    public String getNombreFuncionarioAutoriza() {
        return nombreFuncionarioAutoriza;
    }

    public void setNombreFuncionarioAutoriza(String nombreFuncionarioAutoriza) {
        this.nombreFuncionarioAutoriza = nombreFuncionarioAutoriza;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getNumDoc() {
        return numDoc;
    }

    public void setNumDoc(String numDoc) {
        this.numDoc = numDoc;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public Date getFechaCreacionRegistro() {
        return fechaCreacionRegistro;
    }

    public void setFechaCreacionRegistro(Date fechaCreacionRegistro) {
        this.fechaCreacionRegistro = fechaCreacionRegistro;
    }

    public Date getFechaUltimaActualizacion() {
        return fechaUltimaActualizacion;
    }

    public void setFechaUltimaActualizacion(Date fechaUltimaActualizacion) {
        this.fechaUltimaActualizacion = fechaUltimaActualizacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (serial != null ? serial.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SircRCNNip)) {
            return false;
        }
        SircRCNNip other = (SircRCNNip) object;
        if ((this.serial == null && other.serial != null) || (this.serial != null && !this.serial.equals(other.serial))) {
            return false;
        } else if ((this.fechaInscripcion == null && other.fechaInscripcion != null) || (this.fechaInscripcion != null && !this.fechaInscripcion.equals(other.fechaInscripcion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SircRCNNip[ serial=" + serial + " ]";
    }

    /**
     * Este metodo entrega la lista de los atributos ordenados como se espera en
     * los archivos de texto plano para SircRCNNuip
     *
     * @return Lista ordenada de nombres de atributos
     */
    @Override
    public String[] getOrderedFields() {
        return new String[]{
            "serial",
            "fechaInscripcion",
            "estado",
            "codOficina",
            "nip",
            "claseDoc",
            "numDoc",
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
            "primeraNacionalidadInscrito",
            "segundaNacionalidadInscrito",
            "horaNacimientoInscrito",
            "grupoSang",
            "tipoFiliacion",
            "tipoDocAntecedente",
            "numCertificadoNacidoVivo",
            "claseDocMadre",
            "numDocMadre",
            "primerApellidoMadre",
            "segundoApellidoMadre",
            "primerNombreMadre",
            "segundoNombreMadre",
            "primeraNacionalidadMadre",
            "segundaNacionalidadMadre",
            "claseDocPadre",
            "numDocPadre",
            "primerApellidoPadre",
            "segundoApellidoPadre",
            "primerNombrePadre",
            "segundoNombrePadre",
            "primeraNacionalidadPadre",
            "segundaNacionalidadPadre",
            "claseDocDeclarante",
            "numDocDeclarante",
            "primerApellidoDeclarante",
            "segundoApellidoDeclarante",
            "primerNombreDeclarante",
            "segundoNombreDeclarante",
            "claseDocTestigo1",
            "numDocTestigo1",
            "primerApellidoTestigo1",
            "segundoApellidoTestigo1",
            "primerNombreTestigo1",
            "segundoNombreTestigo1",
            "claseDocTestigo2",
            "numDocTestigo2",
            "primerApellidoTestigo2",
            "segundoApellidoTestigo2",
            "primerNombreTestigo2",
            "segundoNombreTestigo2",
            "nombreFuncionarioAutoriza",
            "notas",
            "observaciones",
            "tipoDeclarante",
            "tipoDeclaranteJuridico"
        };
    }

    /**
     * Permite saber si existe ya un registro de SircRCNNip dada dada su llave
     * serial, o no.
     *
     * @param em El administrador de entidades
     * @return El objeto de la base de datos con el mismo serial si existe
     * previamente, o de lo contrario nulo.
     */
    @Override
    public IntrospectionSerializable searchOldEntity(EntityManager em) {
        /*
         Query q = em.createNamedQuery("SircRCNNip.findBySerialAndFechaInscripcion");
         q.setParameter("serial",serial);
         q.setParameter("fechaInscripcion",fechaInscripcion);
         */
        Query q = em.createNamedQuery("SircRCNNip.findBySerial");
        q.setParameter("serial", serial);
        List<?> todoList = q.getResultList();
        if (todoList.size() == 0) {
            return null;
        }
        return (IntrospectionSerializable) todoList.get(0);
    }
}
