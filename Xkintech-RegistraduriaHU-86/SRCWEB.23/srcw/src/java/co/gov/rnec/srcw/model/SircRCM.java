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
import javax.persistence.JoinColumn;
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
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "VRCM")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircRCM.findAll", query = "SELECT s FROM SircRCM s"),
    @NamedQuery(name = "SircRCM.findBySerial", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial"),
    @NamedQuery(name = "SircRCM.findBySerialEstadoOficina", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND s.estado = :estado AND s.codOficina.codOficina = :oficina"),
    @NamedQuery(name = "SircRCM.findBySerialInEstadoOficina", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND s.estado IN (:estado) AND s.codOficina.codOficina = :oficina"),
    @NamedQuery(name = "SircRCM.findBySerialFechaEstado", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND  s.fechaInscripcion = :fechaInscripcion  AND s.estado = :estado"  ),
    @NamedQuery(name = "SircRCM.findBySerialFechaInEstado", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND  s.fechaInscripcion = :fechaInscripcion  AND s.estado IN (:estado)"  ),
    @NamedQuery(name = "SircRCM.findByFechaInscripcion", query = "SELECT s FROM SircRCM s WHERE s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCM.findBySerial_FechaInscripcion_EstadoValido", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado LIKE '%VALIDO%' and s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCM.findBySerialFechaEstadoInvalido", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND (s.estado NOT LIKE '%VALIDO%' or s.estado LIKE '%INVALIDO%')"),
    @NamedQuery(name = "SircRCM.findByEstado", query = "SELECT s FROM SircRCM s WHERE s.estado = :estado"),
    @NamedQuery(name = "SircRCM.findByCodOficina", query = "SELECT s FROM SircRCM s WHERE s.codOficina = :codOficina"),
    @NamedQuery(name = "SircRCM.findByPaisCelebracion", query = "SELECT s FROM SircRCM s WHERE s.paisCelebracion = :paisCelebracion"),
    @NamedQuery(name = "SircRCM.findByDeptoCelebracion", query = "SELECT s FROM SircRCM s WHERE s.departamentoCelebracion = :deptoCelebracion"),
    @NamedQuery(name = "SircRCM.findByMpioCelebracion", query = "SELECT s FROM SircRCM s WHERE s.mpioCelebracion = :mpioCelebracion"),
    @NamedQuery(name = "SircRCM.findByFechaCelebracionMatrimonio", query = "SELECT s FROM SircRCM s WHERE s.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "SircRCM.findByPrimerApellidoContrayente", query = "SELECT s FROM SircRCM s WHERE s.primerApellidoContrayente = :primerApellidoContrayente"),
    @NamedQuery(name = "SircRCM.findBySegundoApellidoContrayente", query = "SELECT s FROM SircRCM s WHERE s.segundoApellidoContrayente = :segundoApellidoContrayente"),
    @NamedQuery(name = "SircRCM.findByPrimerNombreContrayente", query = "SELECT s FROM SircRCM s WHERE s.primerNombreContrayente = :primerNombreContrayente"),
    @NamedQuery(name = "SircRCM.findBySegundoNombreContrayente", query = "SELECT s FROM SircRCM s WHERE s.segundoNombreContrayente = :segundoNombreContrayente"),
    @NamedQuery(name = "SircRCM.findByClaseDocContrayente", query = "SELECT s FROM SircRCM s WHERE s.claseDocContrayente = :claseDocContrayente"),
    @NamedQuery(name = "SircRCM.findByNumDocContrayente", query = "SELECT s FROM SircRCM s WHERE s.numDocContrayente = :numDocContrayente"),
    @NamedQuery(name = "SircRCM.findByPrimerApellidoDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findBySegundoApellidoDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findByPrimerNombreDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.primerNombreDeLaContrayente = :primerNombreDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findBySegundoNombreDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findByClaseDocDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.claseDocDeLaContrayente = :claseDocDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findByNumDocDeLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.numDocDeLaContrayente = :numDocDeLaContrayente"),
    @NamedQuery(name = "SircRCM.findByTipoDeclarante", query = "SELECT s FROM SircRCM s WHERE s.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "SircRCM.findByTipoDeclaranteJuridico", query = "SELECT s FROM SircRCM s WHERE s.tipoDeclaranteJuridico = :tipoDeclaranteJuridico"),
    @NamedQuery(name = "SircRCM.findByClaseDocDenunciante", query = "SELECT s FROM SircRCM s WHERE s.claseDocDenunciante = :claseDocDenunciante"),
    @NamedQuery(name = "SircRCM.findByNumDocDenunciante", query = "SELECT s FROM SircRCM s WHERE s.numDocDenunciante = :numDocDenunciante"),
    @NamedQuery(name = "SircRCM.findByPrimerApellidoDenunciante", query = "SELECT s FROM SircRCM s WHERE s.primerApellidoDenunciante = :primerApellidoDenunciante"),
    @NamedQuery(name = "SircRCM.findBySegundoApellidoDenunciante", query = "SELECT s FROM SircRCM s WHERE s.segundoApellidoDenunciante = :segundoApellidoDenunciante"),
    @NamedQuery(name = "SircRCM.findByPrimerNombreDenunciante", query = "SELECT s FROM SircRCM s WHERE s.primerNombreDenunciante = :primerNombreDenunciante"),
    @NamedQuery(name = "SircRCM.findBySegundoNombreDenunciante", query = "SELECT s FROM SircRCM s WHERE s.segundoNombreDenunciante = :segundoNombreDenunciante"),
    @NamedQuery(name = "SircRCM.findByClaseMatrimonio", query = "SELECT s FROM SircRCM s WHERE s.claseMatrimonio = :claseMatrimonio"),
    @NamedQuery(name = "SircRCM.findByTipoDocAntecedente", query = "SELECT s FROM SircRCM s WHERE s.tipoDocAntecedente = :tipoDocAntecedente"),
    @NamedQuery(name = "SircRCM.findByNumDocAntecedente", query = "SELECT s FROM SircRCM s WHERE s.numDocAntecedente = :numDocAntecedente"),
    @NamedQuery(name = "SircRCM.findByEntidadCapitulaciones", query = "SELECT s FROM SircRCM s WHERE s.entidadCapitulaciones = :entidadCapitulaciones"),
    @NamedQuery(name = "SircRCM.findByNumNotaria", query = "SELECT s FROM SircRCM s WHERE s.numNotaria = :numNotaria"),
    @NamedQuery(name = "SircRCM.findByNumEscritura", query = "SELECT s FROM SircRCM s WHERE s.numEscritura = :numEscritura"),
    @NamedQuery(name = "SircRCM.findByFechaOtorgamientoEscritura", query = "SELECT s FROM SircRCM s WHERE s.fechaOtorgamientoEscritura = :fechaOtorgamientoEscritura"),
    @NamedQuery(name = "SircRCM.findByFechaNacimientoElContrayente", query = "SELECT s FROM SircRCM s WHERE s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente"),
    @NamedQuery(name = "SircRCM.findByFechaNacimientoLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.fechaNacimientoLaContrayente = :fechaNacimientoLaContrayente"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados1", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados1 = :datosHijosLegitimados1"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados2", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados2 = :datosHijosLegitimados2"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados3", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados3 = :datosHijosLegitimados3"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados4", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados4 = :datosHijosLegitimados4"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados5", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados5 = :datosHijosLegitimados5"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados6", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados6 = :datosHijosLegitimados6"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados7", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados7 = :datosHijosLegitimados7"),
    @NamedQuery(name = "SircRCM.findByDatosHijosLegitimados8", query = "SELECT s FROM SircRCM s WHERE s.datosHijosLegitimados8 = :datosHijosLegitimados8"),
    @NamedQuery(name = "SircRCM.findByDatosHijosAdicionales", query = "SELECT s FROM SircRCM s WHERE s.datosHijosAdicionales = :datosHijosAdicionales"),
    @NamedQuery(name = "SircRCM.findByFuncionarioQueAutoriza", query = "SELECT s FROM SircRCM s WHERE s.funcionarioQueAutoriza = :funcionarioQueAutoriza"),
    @NamedQuery(name = "SircRCM.findByNotas", query = "SELECT s FROM SircRCM s WHERE s.notas = :notas"),
    @NamedQuery(name = "SircRCM.findBySerialAndFecha", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial and s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCM.findByClaseDocAndNumContrayente", query = "SELECT s FROM SircRCM s WHERE s.claseDocContrayente = :claseDocContrayente and s.numDocContrayente = :numDocContrayente AND s.estado IN (:estadoProceso)"), 
    @NamedQuery(name = "SircRCM.findByClaseDocAndNumLaContrayente", query = "SELECT s FROM SircRCM s WHERE s.claseDocDeLaContrayente = :claseDocDeLaContrayente and s.numDocDeLaContrayente = :numDocDeLaContrayente AND s.estado IN (:estadoProceso)"),
    @NamedQuery(name = "SircRCM.findBySerialAndFechaInscripcion", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial and s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCM.findByConsultaEnLoteDocumentoCompleta", query = "SELECT s FROM SircRCM s WHERE s.claseDocContrayente = :claseDocContrayente AND s.numDocContrayente = :numDocContrayente AND s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente"),
    @NamedQuery(name = "SircRCM.findByConsultaEnLoteDocumento", query = "SELECT s FROM SircRCM s WHERE s.claseDocContrayente = :claseDocContrayente AND s.numDocContrayente = :numDocContrayente"),
    @NamedQuery(name = "SircRCM.findByConsultaEnLoteNombres", query = "SELECT s FROM SircRCM s WHERE (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente)"),
    @NamedQuery(name = "SircRCM.findByConsultaEnLoteNombresCompleta", query = "SELECT s FROM SircRCM s WHERE (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente AND s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente AND s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente AND s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente) OR (s.claseDocContrayente = :claseDocContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.primerApellidoContrayente = :primerApellidoContrayente AND s.segundoApellidoContrayente = :segundoApellidoContrayente AND s.fechaNacimientoElContrayente = :fechaNacimientoElContrayente)"),
    @NamedQuery(name = "SircRCM.findSerialYFechaDeInscripcion", query = "SELECT s FROM SircRCM s WHERE s.serial=:serial AND s.fechaInscripcion=:fechaInscripcion AND  s.estado IN (:estadosValidoSerial)"),
    @NamedQuery(name = "SircRCM.findByApellidosYNombresContrayentesYOficinaYEstado", query = "SELECT s FROM SircRCM s WHERE s.primerApellidoContrayente = :primerApellidoContrayente and s.segundoApellidoContrayente = :segundoApellidoContrayente AND s.primerNombreContrayente = :primerNombreContrayente AND s.segundoNombreContrayente = :segundoNombreContrayente AND s.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND s.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente AND s.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND s.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente AND s.codOficina = :codOficinaRCM AND s.estado IN (:estadosList)"),
    @NamedQuery(name = "SircRCM.findBySerialTipoYNumeroContrayentes", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND s.claseDocContrayente = :claseDocContrayente AND s.numDocContrayente = :numDocContrayente AND s.claseDocDeLaContrayente = :claseDocDeLaContrayente AND s.numDocDeLaContrayente = :numDocDeLaContrayente AND s.estado IN (:estadosValidoSerial)"),
    @NamedQuery(name = "SircRCM.findByClaseDocAndNumContrayenteSirc", query = "SELECT s FROM SircRCM s WHERE s.claseDocContrayente = :claseDocContrayente and s.numDocContrayente = :numDocContrayente"),
    @NamedQuery(name = "SircRCM.findByClaseDocAndNumLaContrayenteSirc", query = "SELECT s FROM SircRCM s WHERE s.claseDocDeLaContrayente = :claseDocDeLaContrayente and s.numDocDeLaContrayente = :numDocDeLaContrayente "),
    @NamedQuery(name = "SircRCM.findBySerialTipoYNumeroContrayentesSirc", query = "SELECT s FROM SircRCM s WHERE s.serial = :serial AND (s.fechaInscripcion = :fechaInscripcion OR s.fechaInscripcion IS NULL) AND   s.claseDocContrayente = :claseDocContrayente AND s.numDocContrayente = :numDocContrayente AND s.claseDocDeLaContrayente = :claseDocDeLaContrayente AND s.numDocDeLaContrayente = :numDocDeLaContrayente")
})
public class SircRCM extends IntrospectionSerializable implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "SERIAL", length=10)
    private String serial;
    
    @Basic(optional = false)
    @ModelChecker(format="yyyy-MM-dd")
    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    
    @ModelChecker(forceUpperCase=true, removeAccents=true, validarEstado=true)
    @Column(name = "estado", length=60)
    private String estado;
    
    @Column(name = "codOficina", length=3)
    private String codOficina;
    
    @Column(name = "paisCelebracion", length=5)
    private Integer paisCelebracion;
    
    @Column(name = "deptoCelebracion", length=2)
    private Short departamentoCelebracion;
    
    @Column(name = "mpioCelebracion", length=6)
    private Integer mpioCelebracion;
    
    @ModelChecker(format="yyyy-MM-dd")
    @Column(name = "fechaCelebracionMatrimonio")
    @Temporal(TemporalType.DATE)
    private Date fechaCelebracionMatrimonio;
    
    @Column(name = "primerApellidoContrayente", length=60)
    private String primerApellidoContrayente;
    
    @Column(name = "segundoApellidoContrayente", length=60)
    private String segundoApellidoContrayente;
    
    @Column(name = "primerNombreContrayente", length=60)
    private String primerNombreContrayente;
    
    @Column(name = "segundoNombreContrayente", length=60)
    private String segundoNombreContrayente;
    
    @Column(name = "claseDocContrayente", length=2)
    private String claseDocContrayente;
    
    @Column(name = "numDocContrayente", length=30)
    private String numDocContrayente;
    
    @Column(name = "primerApellidoDeLaContrayente", length=60)
    private String primerApellidoDeLaContrayente;
    
    @Column(name = "segundoApellidoDeLaContrayente", length=60)
    private String segundoApellidoDeLaContrayente;
    
    @Column(name = "primerNombreDeLaContrayente", length=60)
    private String primerNombreDeLaContrayente;
    
    @Column(name = "segundoNombreDeLaContrayente", length=60)
    private String segundoNombreDeLaContrayente;
    
    @Column(name = "claseDocDeLaContrayente", length=2)
    private String claseDocDeLaContrayente;
    
    @Column(name = "numDocDeLaContrayente", length=30)
    private String numDocDeLaContrayente;
    
    @Column(name = "tipoDeclarante")
    private String tipoDeclarante;
    
    @Column(name = "tipoDeclaranteJuridico", length=3)
    private String tipoDeclaranteJuridico;
    
    @Column(name = "claseDocDenunciante", length=2)
    private String claseDocDenunciante;
    
    @Column(name = "numDocDenunciante", length=30)
    private String numDocDenunciante;
    
    @Column(name = "primerApellidoDenunciante", length=30)
    private String primerApellidoDenunciante;
    
    @Column(name = "segundoApellidoDenunciante", length=30)
    private String segundoApellidoDenunciante;
    
    @Column(name = "primerNombreDenunciante", length=30)
    private String primerNombreDenunciante;
    
    @Column(name = "segundoNombreDenunciante", length=30)
    private String segundoNombreDenunciante;
    
    @JoinColumn(name = "claseMatrimonio")
    @Column(name = "claseMatrimonio", length=1)
    private String claseMatrimonio;
    
    @Column(name = "tipoDocAntecedente", length=2)
    private String tipoDocAntecedente;
    
    @Column(name = "numDocAntecedente", length=20)
    private String numDocAntecedente;
    
    @Column(name = "entidadCapitulaciones", length=3)
    private String entidadCapitulaciones;
    
    @Column(name = "desccrentidadCapitulaciones", length=30)
    private String entidadCapitulacionesDescripcion;
    
    @Column(name = "numNotaria", length=3)
    private String numNotaria;
    
    @Column(name = "numEscritura", length=10)
    private String numEscritura;
    
    @ModelChecker(format="yyyy-MM-dd")
    @Column(name = "fechaOtorgamientoEscritura")
    @Temporal(TemporalType.DATE)
    private Date fechaOtorgamientoEscritura;
    
    @ModelChecker(format="yyyy-MM-dd")
    @Column(name = "fechaNacimientoElContrayente")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimientoElContrayente;
    
    @ModelChecker(format="yyyy-MM-dd")
    @Column(name = "fechaNacimientoLaContrayente")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimientoLaContrayente;
    
    @Column(name = "datosHijosLegitimados1", length=155)
    private String datosHijosLegitimados1;
    
    @Column(name = "datosHijosLegitimados2", length=155)
    private String datosHijosLegitimados2;
    
    @Column(name = "datosHijosLegitimados3", length=155)
    private String datosHijosLegitimados3;
    
    @Column(name = "datosHijosLegitimados4", length=155)
    private String datosHijosLegitimados4;
    
    @Column(name = "datosHijosLegitimados5", length=155)
    private String datosHijosLegitimados5;
    
    @Column(name = "datosHijosLegitimados6", length=155)
    private String datosHijosLegitimados6;
    
    @Column(name = "datosHijosLegitimados7", length=155)
    private String datosHijosLegitimados7;
    
    @Column(name = "datosHijosLegitimados8", length=155)
    private String datosHijosLegitimados8;
    
    @Column(name = "datosHijosAdicionales", length=255)
    private String datosHijosAdicionales;
    
    @Column(name = "funcionarioQueAutoriza", length=120)
    private String funcionarioQueAutoriza;
    
    @Column(name = "notas", length=500)
    private String notas;
    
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
    
    public SircRCM() {
    }
    
    public SircRCM(String serial) {
        this.serial = serial;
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
    
    public Integer getPaisCelebracion() {
        return paisCelebracion;
    }
    
    public void setPaisCelebracion(Integer paisCelebracion) {
        this.paisCelebracion = paisCelebracion;
    }
    
    public Integer getMpioCelebracion() {
        return mpioCelebracion;
    }
    
    public void setMpioCelebracion(Integer mpioCelebracion) {
        this.mpioCelebracion = mpioCelebracion;
    }
    
    public Date getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }
    
    public void setFechaCelebracionMatrimonio(Date fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }
    
    public String getPrimerApellidoContrayente() {
        return primerApellidoContrayente;
    }
    
    public void setPrimerApellidoContrayente(String primerApellidoContrayente) {
        this.primerApellidoContrayente = primerApellidoContrayente;
    }
    
    public String getSegundoApellidoContrayente() {
        return segundoApellidoContrayente;
    }
    
    public void setSegundoApellidoContrayente(String segundoApellidoContrayente) {
        this.segundoApellidoContrayente = segundoApellidoContrayente;
    }
    
    public String getPrimerNombreContrayente() {
        return primerNombreContrayente;
    }
    
    public void setPrimerNombreContrayente(String primerNombreContrayente) {
        this.primerNombreContrayente = primerNombreContrayente;
    }
    
    public String getSegundoNombreContrayente() {
        return segundoNombreContrayente;
    }
    
    public void setSegundoNombreContrayente(String segundoNombreContrayente) {
        this.segundoNombreContrayente = segundoNombreContrayente;
    }
    
    public String getClaseDocContrayente() {
        return claseDocContrayente;
    }
    
    public void setClaseDocContrayente(String claseDocContrayente) {
        this.claseDocContrayente = claseDocContrayente;
    }
    
    public String getNumDocContrayente() {
        return numDocContrayente;
    }
    
    public void setNumDocContrayente(String numDocContrayente) {
        this.numDocContrayente = numDocContrayente;
    }
    
    public String getPrimerApellidoDeLaContrayente() {
        return primerApellidoDeLaContrayente;
    }
    
    public void setPrimerApellidoDeLaContrayente(String primerApellidoDeLaContrayente) {
        this.primerApellidoDeLaContrayente = primerApellidoDeLaContrayente;
    }
    
    public String getSegundoApellidoDeLaContrayente() {
        return segundoApellidoDeLaContrayente;
    }
    
    public void setSegundoApellidoDeLaContrayente(String segundoApellidoDeLaContrayente) {
        this.segundoApellidoDeLaContrayente = segundoApellidoDeLaContrayente;
    }
    
    public String getPrimerNombreDeLaContrayente() {
        return primerNombreDeLaContrayente;
    }
    
    public void setPrimerNombreDeLaContrayente(String primerNombreDeLaContrayente) {
        this.primerNombreDeLaContrayente = primerNombreDeLaContrayente;
    }
    
    public String getSegundoNombreDeLaContrayente() {
        return segundoNombreDeLaContrayente;
    }
    
    public void setSegundoNombreDeLaContrayente(String segundoNombreDeLaContrayente) {
        this.segundoNombreDeLaContrayente = segundoNombreDeLaContrayente;
    }
    
    public String getClaseDocDeLaContrayente() {
        return claseDocDeLaContrayente;
    }
    
    public void setClaseDocDeLaContrayente(String claseDocDeLaContrayente) {
        this.claseDocDeLaContrayente = claseDocDeLaContrayente;
    }
    
    public String getNumDocDeLaContrayente() {
        return numDocDeLaContrayente;
    }
    
    public void setNumDocDeLaContrayente(String numDocDeLaContrayente) {
        this.numDocDeLaContrayente = numDocDeLaContrayente;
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
    
    public String getClaseDocDenunciante() {
        return claseDocDenunciante;
    }
    
    public void setClaseDocDenunciante(String claseDocDenunciante) {
        this.claseDocDenunciante = claseDocDenunciante;
    }
    
    public String getNumDocDenunciante() {
        return numDocDenunciante;
    }
    
    public void setNumDocDenunciante(String numDocDenunciante) {
        this.numDocDenunciante = numDocDenunciante;
    }
    
    public String getPrimerApellidoDenunciante() {
        return primerApellidoDenunciante;
    }
    
    public void setPrimerApellidoDenunciante(String primerApellidoDenunciante) {
        this.primerApellidoDenunciante = primerApellidoDenunciante;
    }
    
    public String getSegundoApellidoDenunciante() {
        return segundoApellidoDenunciante;
    }
    
    public void setSegundoApellidoDenunciante(String segundoApellidoDenunciante) {
        this.segundoApellidoDenunciante = segundoApellidoDenunciante;
    }
    
    public String getPrimerNombreDenunciante() {
        return primerNombreDenunciante;
    }
    
    public void setPrimerNombreDenunciante(String primerNombreDenunciante) {
        this.primerNombreDenunciante = primerNombreDenunciante;
    }
    
    public String getSegundoNombreDenunciante() {
        return segundoNombreDenunciante;
    }
    
    public void setSegundoNombreDenunciante(String segundoNombreDenunciante) {
        this.segundoNombreDenunciante = segundoNombreDenunciante;
    }
    
    public String getClaseMatrimonio() {
        return claseMatrimonio;
    }
    
    public void setClaseMatrimonio(String claseMatrimonio) {
        this.claseMatrimonio = claseMatrimonio;
    }
    
    public String getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }
    
    public void setTipoDocAntecedente(String tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }
    
    public String getNumDocAntecedente() {
        return numDocAntecedente;
    }
    
    public void setNumDocAntecedente(String numDocAntecedente) {
        this.numDocAntecedente = numDocAntecedente;
    }
    
    public String getEntidadCapitulaciones() {
        return entidadCapitulaciones;
    }
    
    public void setEntidadCapitulaciones(String entidadCapitulaciones) {
        this.entidadCapitulaciones = entidadCapitulaciones;
    }
    
    public String getEntidadCapitulacionesDescripcion() {
        return entidadCapitulacionesDescripcion;
    }
    
    public void setEntidadCapitulacionesDescripcion(String entidadCapitulacionesDescripcion) {
        this.entidadCapitulacionesDescripcion = entidadCapitulacionesDescripcion;
    }
    
    public String getNumNotaria() {
        return numNotaria;
    }
    
    public void setNumNotaria(String numNotaria) {
        this.numNotaria = numNotaria;
    }
    
    public String getNumEscritura() {
        return numEscritura;
    }
    
    public void setNumEscritura(String numEscritura) {
        this.numEscritura = numEscritura;
    }
    
    public Date getFechaOtorgamientoEscritura() {
        return fechaOtorgamientoEscritura;
    }
    
    public void setFechaOtorgamientoEscritura(Date fechaOtorgamientoEscritura) {
        this.fechaOtorgamientoEscritura = fechaOtorgamientoEscritura;
    }
    
    public Date getFechaNacimientoElContrayente() {
        return fechaNacimientoElContrayente;
    }
    
    public void setFechaNacimientoElContrayente(Date fechaNacimientoElContrayente) {
        this.fechaNacimientoElContrayente = fechaNacimientoElContrayente;
    }
    
    public Date getFechaNacimientoLaContrayente() {
        return fechaNacimientoLaContrayente;
    }
    
    public void setFechaNacimientoLaContrayente(Date fechaNacimientoLaContrayente) {
        this.fechaNacimientoLaContrayente = fechaNacimientoLaContrayente;
    }
    
    public String getDatosHijosLegitimados1() {
        return datosHijosLegitimados1;
    }
    
    public void setDatosHijosLegitimados1(String datosHijosLegitimados1) {
        this.datosHijosLegitimados1 = datosHijosLegitimados1;
    }
    
    public String getDatosHijosLegitimados2() {
        return datosHijosLegitimados2;
    }
    
    public void setDatosHijosLegitimados2(String datosHijosLegitimados2) {
        this.datosHijosLegitimados2 = datosHijosLegitimados2;
    }
    
    public String getDatosHijosLegitimados3() {
        return datosHijosLegitimados3;
    }
    
    public void setDatosHijosLegitimados3(String datosHijosLegitimados3) {
        this.datosHijosLegitimados3 = datosHijosLegitimados3;
    }
    
    public String getDatosHijosLegitimados4() {
        return datosHijosLegitimados4;
    }
    
    public void setDatosHijosLegitimados4(String datosHijosLegitimados4) {
        this.datosHijosLegitimados4 = datosHijosLegitimados4;
    }
    
    public String getDatosHijosLegitimados5() {
        return datosHijosLegitimados5;
    }
    
    public void setDatosHijosLegitimados5(String datosHijosLegitimados5) {
        this.datosHijosLegitimados5 = datosHijosLegitimados5;
    }
    
    public String getDatosHijosLegitimados6() {
        return datosHijosLegitimados6;
    }
    
    public void setDatosHijosLegitimados6(String datosHijosLegitimados6) {
        this.datosHijosLegitimados6 = datosHijosLegitimados6;
    }
    
    public String getDatosHijosLegitimados7() {
        return datosHijosLegitimados7;
    }
    
    public void setDatosHijosLegitimados7(String datosHijosLegitimados7) {
        this.datosHijosLegitimados7 = datosHijosLegitimados7;
    }
    
    public String getDatosHijosLegitimados8() {
        return datosHijosLegitimados8;
    }
    
    public void setDatosHijosLegitimados8(String datosHijosLegitimados8) {
        this.datosHijosLegitimados8 = datosHijosLegitimados8;
    }
    
    public String getDatosHijosAdicionales() {
        return datosHijosAdicionales;
    }
    
    public void setDatosHijosAdicionales(String datosHijosAdicionales) {
        this.datosHijosAdicionales = datosHijosAdicionales;
    }
    
    public String getFuncionarioQueAutoriza() {
        return funcionarioQueAutoriza;
    }
    
    public void setFuncionarioQueAutoriza(String funcionarioQueAutoriza) {
        this.funcionarioQueAutoriza = funcionarioQueAutoriza;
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
    
    /**
     * @return the departamentoCelebracion
     */
    public Short getDepartamentoCelebracion() {
        return departamentoCelebracion;
    }
    
    /**
     * @param departamento the departamentoCelebracion to set
     */
    public void setDepartamentoCelebracion(Short departamento) {
        this.departamentoCelebracion = departamento;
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
    public int hashCode() {
        int hash = 0;
        hash += (serial != null ? serial.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SircRCM)) {
            return false;
        }
        SircRCM other = (SircRCM) object;
        if ((this.serial == null && other.serial != null) || (this.serial != null && !this.serial.equals(other.serial))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.SircRCM[ serial=" + serial + " ]";
    }
    
    /**
     * Permite saber si existe ya un registro de SircRCM dada su llave serial, o no.
     * @param em El administrador de entidades
     * @return El objeto de la base de datos con el mismo serial
     * si existe previamente, o de lo contrario nulo.
     */
    @Override
    public IntrospectionSerializable searchOldEntity(EntityManager em) {
        /*
        Query q = em.createNamedQuery("SircRCM.findBySerialAndFechaInscripcion");
        q.setParameter("serial",serial);
        q.setParameter("fechaInscripcion",fechaInscripcion);
        */
        Query q = em.createNamedQuery("SircRCM.findBySerial");
        q.setParameter("serial",serial);
        List<?> todoList = q.getResultList();
        if (todoList.isEmpty())
            return null;
        return (IntrospectionSerializable) todoList.get(0);
    }
    
    /**
     * Este metodo entrega la lista de los atributos
     * ordenados como se espera en los archivos de texto plano
     * para SircRCM
     * @return Lista ordenada de nombres de atributos
     */
    @Override
    public String[] getOrderedFields() {
        return new String[] {
            "serial",
            "fechaInscripcion",
            "estado",
            "codOficina",
            
            "paisCelebracion",
            "departamentoCelebracion",
            "mpioCelebracion",
            "fechaCelebracionMatrimonio",
            "primerApellidoContrayente",
            "segundoApellidoContrayente",
            "primerNombreContrayente",
            "segundoNombreContrayente",
            "claseDocContrayente",
            "numDocContrayente",
            "primerApellidoDeLaContrayente",
            "segundoApellidoDeLaContrayente",
            "primerNombreDeLaContrayente",
            "segundoNombreDeLaContrayente",
            "claseDocDeLaContrayente",
            "numDocDeLaContrayente",
            "tipoDeclarante",
            "tipoDeclaranteJuridico",
            "claseDocDenunciante",
            "numDocDenunciante",
            "primerApellidoDenunciante",
            "segundoApellidoDenunciante",
            "primerNombreDenunciante",
            "segundoNombreDenunciante",
            "claseMatrimonio",
            "tipoDocAntecedente",
            "numDocAntecedente",
            "entidadCapitulaciones",
            "numNotaria",
            "numEscritura",
            "fechaOtorgamientoEscritura",
            "fechaNacimientoElContrayente",
            "fechaNacimientoLaContrayente",
            "datosHijosLegitimados1",
            "datosHijosLegitimados2",
            "datosHijosLegitimados3",
            "datosHijosLegitimados4",
            "datosHijosLegitimados5",
            "datosHijosLegitimados6",
            "datosHijosLegitimados7",
            "datosHijosLegitimados8",
            "datosHijosAdicionales",
            "funcionarioQueAutoriza",
            "notas",
            "observaciones"
        };
    }
}