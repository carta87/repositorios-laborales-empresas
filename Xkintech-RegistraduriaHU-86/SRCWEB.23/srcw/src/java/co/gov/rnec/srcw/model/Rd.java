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
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p></p>
 * <p>Fecha de Creación: 7/05/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "RD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Rd.findAll", query = "SELECT r FROM Rd r"),
    @NamedQuery(name = "Rd.findByClaseDocIdentidadFallecido", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido"),
    @NamedQuery(name = "Rd.findByCodOficina", query = "SELECT r FROM Rd r WHERE r.codOficina = :codOficina"),
    @NamedQuery(name = "Rd.findByFechaReporte", query = "SELECT r FROM Rd r WHERE r.fechaReporte = :fechaReporte"),
    @NamedQuery(name = "Rd.findByNumDocIdentidadFallecido", query = "SELECT r FROM Rd r WHERE r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rd.findByNombre1Fallecido", query = "SELECT r FROM Rd r WHERE r.nombre1Fallecido = :nombre1Fallecido"),
    @NamedQuery(name = "Rd.findByNombre2Fallecido", query = "SELECT r FROM Rd r WHERE r.nombre2Fallecido = :nombre2Fallecido"),
    @NamedQuery(name = "Rd.findByApellido1Fallecido", query = "SELECT r FROM Rd r WHERE r.apellido1Fallecido = :apellido1Fallecido"),
    @NamedQuery(name = "Rd.findByApellido2Fallecido", query = "SELECT r FROM Rd r WHERE r.apellido2Fallecido = :apellido2Fallecido"),
    @NamedQuery(name = "Rd.findByParticulaFallecido", query = "SELECT r FROM Rd r WHERE r.particulaFallecido = :particulaFallecido"),
    @NamedQuery(name = "Rd.findBySexo", query = "SELECT r FROM Rd r WHERE r.sexo = :sexo"),
    @NamedQuery(name = "Rd.findByFechaDefuncion", query = "SELECT r FROM Rd r WHERE r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rd.findByHoraDefuncion", query = "SELECT r FROM Rd r WHERE r.horaDefuncion = :horaDefuncion"),
    @NamedQuery(name = "Rd.findBySerialEntidad", query = "SELECT r FROM Rd r WHERE r.serialEntidad = :serialEntidad"),
    @NamedQuery(name = "Rd.findByDiligencia", query = "SELECT r FROM Rd r WHERE r.diligencia = :diligencia"),
    @NamedQuery(name = "Rd.findByFechaDiligencia", query = "SELECT r FROM Rd r WHERE r.fechaDiligencia = :fechaDiligencia"),
    @NamedQuery(name = "Rd.findByDocAntecedente", query = "SELECT r FROM Rd r WHERE r.docAntecedente = :docAntecedente"),
    @NamedQuery(name = "Rd.findByFechaAntecedente", query = "SELECT r FROM Rd r WHERE r.fechaAntecedente = :fechaAntecedente"),
    @NamedQuery(name = "Rd.findByTipoEventoRCx", query = "SELECT r FROM Rd r WHERE r.tipoEventoRCx = :tipoEventoRCx"),
    @NamedQuery(name = "Rd.findByInconsistenciaNombres", query = "SELECT r FROM Rd r WHERE r.inconsistenciaNombres = :inconsistenciaNombres"),
    @NamedQuery(name = "Rd.findByInconsistenciaSexo", query = "SELECT r FROM Rd r WHERE r.inconsistenciaSexo = :inconsistenciaSexo"),
    @NamedQuery(name = "Rd.findByInconsistenciaFechaCertificado", query = "SELECT r FROM Rd r WHERE r.inconsistenciaFechaCertificado = :inconsistenciaFechaCertificado"),
    @NamedQuery(name = "Rd.findByInconsistenciaFechaSentencia", query = "SELECT r FROM Rd r WHERE r.inconsistenciaFechaSentencia = :inconsistenciaFechaSentencia"),
    @NamedQuery(name = "Rd.findByInconsistenciaFechaDiligencia", query = "SELECT r FROM Rd r WHERE r.inconsistenciaFechaDiligencia = :inconsistenciaFechaDiligencia"),
    @NamedQuery(name = "Rd.findByNumAntecedente", query = "SELECT r FROM Rd r WHERE r.numAntecedente = :numAntecedente"),
    @NamedQuery(name = "Rd.findByCerMedicoSentencia", query = "SELECT r FROM Rd r WHERE r.cerMedicoSentencia = :cerMedicoSentencia"),
    @NamedQuery(name = "Rd.findByFechaCerMedicoSentencia", query = "SELECT r FROM Rd r WHERE r.fechaCerMedicoSentencia = :fechaCerMedicoSentencia"),
    @NamedQuery(name = "Rd.findByFechaYHoraCotejo", query = "SELECT r FROM Rd r WHERE r.fechaYHoraCotejo = :fechaYHoraCotejo"),
    @NamedQuery(name = "Rd.findByTablaEncuentroCotejo", query = "SELECT r FROM Rd r WHERE r.tablaEncuentroCotejo = :tablaEncuentroCotejo"),
    @NamedQuery(name = "Rd.findByFechaYHoraGrabacion", query = "SELECT r FROM Rd r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "Rd.findByUsuario", query = "SELECT r FROM Rd r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "Rd.findByIpUsuario", query = "SELECT r FROM Rd r WHERE r.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "Rd.findByDatosIden", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.codOficina = :codOficina" ),
    @NamedQuery(name = "Rd.findForModRd", query = "SELECT r FROM Rd r WHERE r.codOficina = :codOficina and r.fechaYHoraCotejo = NULL and r.tablaEncuentroCotejo  = NULL and r.estadoProceso = 'GR'"),
    @NamedQuery(name = "Rd.findByIdRD", query = "SELECT r FROM Rd r WHERE r.idRD = :idRD"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumento", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumentoCompleta", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumentoFD", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumentoLD", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteDocumentoLDSinCorreg", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombres", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombresCompleta", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombresFD", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombresLD", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByConsultaEnLoteNombresLDSinCorreg", query = "SELECT r FROM Rd r WHERE (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rd.findByPeriodoGrabacion", query = "SELECT r FROM Rd r WHERE r.fechaYHoraGrabacion BETWEEN :INICIO AND :FIN"),
    @NamedQuery(name = "Rd.findByPeriodoGrabacionMinimo", query = "SELECT MIN(r.fechaYHoraGrabacion) FROM Rd r "),
    @NamedQuery(name = "Rd.findByCotejo", query = "SELECT r FROM Rd r WHERE r.claseDocIdentidadFallecido IS NOT NULL AND (r.tablaEncuentroCotejo is NULL OR r.tablaEncuentroCotejo = '')")
})
public class Rd implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "claseDocIdentidadFallecido")
    private String claseDocIdentidadFallecido;
    @Column(name = "codOficina")
    private String codOficina;
    @Column(name = "fechaReporte")
    @Temporal(TemporalType.DATE)
    private Date fechaReporte;
    @Column(name = "numDocIdentidadFallecido")
    private String numDocIdentidadFallecido;
    @Column(name = "nombre1Fallecido")
    private String nombre1Fallecido;
    @Column(name = "nombre2Fallecido")
    private String nombre2Fallecido;
    @Column(name = "apellido1Fallecido")
    private String apellido1Fallecido;
    @Column(name = "apellido2Fallecido")
    private String apellido2Fallecido;
    @Column(name = "particulaFallecido")
    private String particulaFallecido;
    @Column(name = "sexo")
    private String sexo;
    @Column(name = "fechaDefuncion")
    @Temporal(TemporalType.DATE)
    private Date fechaDefuncion;
    @Column(name = "horaDefuncion")
    @Temporal(TemporalType.TIME)
    private Date horaDefuncion;
    @Column(name = "serialEntidad")
    private String serialEntidad;
    @Column(name = "diligencia")
    private String diligencia;
    @Column(name = "fechaDiligencia")
    @Temporal(TemporalType.DATE)
    private Date fechaDiligencia;
    @Column(name = "docAntecedente")
    private String docAntecedente;
    @Column(name = "fechaAntecedente")
    @Temporal(TemporalType.DATE)
    private Date fechaAntecedente;
    @Column(name = "tipoEventoRCx")
    private String tipoEventoRCx;
    @Column(name = "inconsistenciaNombres")
    private Boolean inconsistenciaNombres;
    @Column(name = "inconsistenciaSexo")
    private Boolean inconsistenciaSexo;
    @Column(name = "inconsistenciaFechaCertificado")
    private Boolean inconsistenciaFechaCertificado;
    @Column(name = "inconsistenciaFechaSentencia")
    private Boolean inconsistenciaFechaSentencia;
    @Column(name = "inconsistenciaFechaDiligencia")
    private Boolean inconsistenciaFechaDiligencia;
    @Column(name = "numAntecedente")
    private String numAntecedente;
    @Column(name = "cerMedicoSentencia")
    private String cerMedicoSentencia;
    @Column(name = "fechaCerMedicoSentencia")
    @Temporal(TemporalType.DATE)
    private Date fechaCerMedicoSentencia;
    @Column(name = "fechaYHoraCotejo")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraCotejo;
    @Column(name = "tablaEncuentroCotejo")
    private String tablaEncuentroCotejo;
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    @Column(name = "usuario")
    private String usuario;
    @Column(name = "ipUsuario")
    private String ipUsuario;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRD")
    private Integer idRD;
    @JoinColumn(name = "mpioDefuncion", referencedColumnName = "codMpio")
    @ManyToOne(fetch = FetchType.EAGER)
    private Mpio mpioDefuncion;
    @JoinColumn(name = "deptoDefuncion", referencedColumnName = "codDepto")
    @ManyToOne(fetch = FetchType.EAGER)
    private Depto deptoDefuncion;
    @JoinColumn(name = "paisDefuncion", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais paisDefuncion;
    @JoinColumn(name = "corregDefuncion", referencedColumnName = "idCorreg")
    @ManyToOne(fetch = FetchType.EAGER)
    private Correg corregDefuncion;
    @JoinColumn(name = "estadoProceso", referencedColumnName = "codEstados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Estados estadoProceso;

    public Rd() {
    }

    public Rd(Integer idRD) {
        this.idRD = idRD;
    }

    public String getClaseDocIdentidadFallecido() {
        return claseDocIdentidadFallecido;
    }

    public void setClaseDocIdentidadFallecido(String claseDocIdentidadFallecido) {
        this.claseDocIdentidadFallecido = claseDocIdentidadFallecido;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public Date getFechaReporte() {
        return fechaReporte;
    }

    public void setFechaReporte(Date fechaReporte) {
        this.fechaReporte = fechaReporte;
    }

    public String getNumDocIdentidadFallecido() {
        return numDocIdentidadFallecido;
    }

    public void setNumDocIdentidadFallecido(String numDocIdentidadFallecido) {
        this.numDocIdentidadFallecido = numDocIdentidadFallecido;
    }

    public String getNombre1Fallecido() {
        return nombre1Fallecido;
    }

    public void setNombre1Fallecido(String nombre1Fallecido) {
        this.nombre1Fallecido = nombre1Fallecido;
    }

    public String getNombre2Fallecido() {
        return nombre2Fallecido;
    }

    public void setNombre2Fallecido(String nombre2Fallecido) {
        this.nombre2Fallecido = nombre2Fallecido;
    }

    public String getApellido1Fallecido() {
        return apellido1Fallecido;
    }

    public void setApellido1Fallecido(String apellido1Fallecido) {
        this.apellido1Fallecido = apellido1Fallecido;
    }

    public String getApellido2Fallecido() {
        return apellido2Fallecido;
    }

    public void setApellido2Fallecido(String apellido2Fallecido) {
        this.apellido2Fallecido = apellido2Fallecido;
    }

    public String getParticulaFallecido() {
        return particulaFallecido;
    }

    public void setParticulaFallecido(String particulaFallecido) {
        this.particulaFallecido = particulaFallecido;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Date getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(Date fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public Date getHoraDefuncion() {
        return horaDefuncion;
    }

    public void setHoraDefuncion(Date horaDefuncion) {
        this.horaDefuncion = horaDefuncion;
    }

    public String getSerialEntidad() {
        return serialEntidad;
    }

    public void setSerialEntidad(String serialEntidad) {
        this.serialEntidad = serialEntidad;
    }

    public String getDiligencia() {
        return diligencia;
    }

    public void setDiligencia(String diligencia) {
        this.diligencia = diligencia;
    }

    public Date getFechaDiligencia() {
        return fechaDiligencia;
    }

    public void setFechaDiligencia(Date fechaDiligencia) {
        this.fechaDiligencia = fechaDiligencia;
    }

    public String getDocAntecedente() {
        return docAntecedente;
    }

    public void setDocAntecedente(String docAntecedente) {
        this.docAntecedente = docAntecedente;
    }

    public Date getFechaAntecedente() {
        return fechaAntecedente;
    }

    public void setFechaAntecedente(Date fechaAntecedente) {
        this.fechaAntecedente = fechaAntecedente;
    }

    public String getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(String tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public Boolean getInconsistenciaNombres() {
        return inconsistenciaNombres;
    }

    public void setInconsistenciaNombres(Boolean inconsistenciaNombres) {
        this.inconsistenciaNombres = inconsistenciaNombres;
    }

    public Boolean getInconsistenciaSexo() {
        return inconsistenciaSexo;
    }

    public void setInconsistenciaSexo(Boolean inconsistenciaSexo) {
        this.inconsistenciaSexo = inconsistenciaSexo;
    }

    public Boolean getInconsistenciaFechaCertificado() {
        return inconsistenciaFechaCertificado;
    }

    public void setInconsistenciaFechaCertificado(Boolean inconsistenciaFechaCertificado) {
        this.inconsistenciaFechaCertificado = inconsistenciaFechaCertificado;
    }

    public Boolean getInconsistenciaFechaSentencia() {
        return inconsistenciaFechaSentencia;
    }

    public void setInconsistenciaFechaSentencia(Boolean inconsistenciaFechaSentencia) {
        this.inconsistenciaFechaSentencia = inconsistenciaFechaSentencia;
    }

    public Boolean getInconsistenciaFechaDiligencia() {
        return inconsistenciaFechaDiligencia;
    }

    public void setInconsistenciaFechaDiligencia(Boolean inconsistenciaFechaDiligencia) {
        this.inconsistenciaFechaDiligencia = inconsistenciaFechaDiligencia;
    }

    public String getNumAntecedente() {
        return numAntecedente;
    }

    public void setNumAntecedente(String numAntecedente) {
        this.numAntecedente = numAntecedente;
    }

    public String getCerMedicoSentencia() {
        return cerMedicoSentencia;
    }

    public void setCerMedicoSentencia(String cerMedicoSentencia) {
        this.cerMedicoSentencia = cerMedicoSentencia;
    }

    public Date getFechaCerMedicoSentencia() {
        return fechaCerMedicoSentencia;
    }

    public void setFechaCerMedicoSentencia(Date fechaCerMedicoSentencia) {
        this.fechaCerMedicoSentencia = fechaCerMedicoSentencia;
    }

    public Date getFechaYHoraCotejo() {
        return fechaYHoraCotejo;
    }

    public void setFechaYHoraCotejo(Date fechaYHoraCotejo) {
        this.fechaYHoraCotejo = fechaYHoraCotejo;
    }

    public String getTablaEncuentroCotejo() {
        return tablaEncuentroCotejo;
    }

    public void setTablaEncuentroCotejo(String tablaEncuentroCotejo) {
        this.tablaEncuentroCotejo = tablaEncuentroCotejo;
    }

    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }

    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getIpUsuario() {
        return ipUsuario;
    }

    public void setIpUsuario(String ipUsuario) {
        this.ipUsuario = ipUsuario;
    }
    
    public Integer getIdRD() {
        return idRD;
    }

    public void setIdRD(Integer idRD) {
        this.idRD = idRD;
    }

    public Mpio getMpioDefuncion() {
        return mpioDefuncion;
    }

    public void setMpioDefuncion(Mpio mpioDefuncion) {
        this.mpioDefuncion = mpioDefuncion;
    }

    public Depto getDeptoDefuncion() {
        return deptoDefuncion;
    }

    public void setDeptoDefuncion(Depto deptoDefuncion) {
        this.deptoDefuncion = deptoDefuncion;
    }

    public Pais getPaisDefuncion() {
        return paisDefuncion;
    }

    public void setPaisDefuncion(Pais paisDefuncion) {
        this.paisDefuncion = paisDefuncion;
    }

    public Correg getCorregDefuncion() {
        return corregDefuncion;
    }

    public void setCorregDefuncion(Correg corregDefuncion) {
        this.corregDefuncion = corregDefuncion;
    }

    public Estados getEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(Estados estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRD != null ? idRD.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Rd)) {
            return false;
        }
        Rd other = (Rd) object;
        if ((this.idRD == null && other.idRD != null) || (this.idRD != null && !this.idRD.equals(other.idRD))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Rd[ idRD=" + idRD + " ]";
    }

}
