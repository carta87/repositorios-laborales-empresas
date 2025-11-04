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
@Table(name = "VRCD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircRCD.findAll", query = "SELECT s FROM SircRCD s"),
    @NamedQuery(name = "SircRCD.findBySerial", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial"),
    @NamedQuery(name = "SircRCD.findBySerialEstadoOficina", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.estado = :estado AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCD.findBySerialInEstadoOficina", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.estado IN (:estado) AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCD.findBySerialFechaEstado", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado = :estado"),
    @NamedQuery(name = "SircRCD.findBySerialFechaInEstado", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado IN (:estado)"),
    @NamedQuery(name = "SircRCD.findBySerial_FechaInscripcion_EstadoValido", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado LIKE '%VALIDO%' and s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCD.findBySerialFechaEstadoInvalido", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND (s.estado NOT LIKE '%VALIDO%' OR s.estado LIKE '%INVALIDO%')"),
    @NamedQuery(name = "SircRCD.findBySerial_FechaInscripcion_ClaseDoc_NumeroDoc", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByNAFS_EstadoValido", query = "SELECT s FROM SircRCD s WHERE (s.apellido1Fallecido = :apellido1Fallecido OR s.apellido1Fallecido IS NULL) AND (s.apellido2Fallecido = :apellido2Fallecido OR s.apellido2Fallecido IS NULL) AND (s.nombre1Fallecido = :nombre1Fallecido OR s.nombre1Fallecido IS NULL) AND (s.nombre2Fallecido = :nombre2Fallecido OR s.nombre2Fallecido IS NULL) AND s.sexo = :codSexo AND s.fechaDefuncion = :fechaDefuncion AND s.codOficina = :codOficina  AND s.estado LIKE '%valido%' and s.estado NOT LIKE '%invalido%'"),
    @NamedQuery(name = "SircRCD.findByClaseDoc_NumDoc_EstadoValido", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.estado LIKE '%valido%' and s.estado NOT LIKE '%invalido%'"),
    @NamedQuery(name = "SircRCD.findByClaseDoc_NumDoc", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByFechaInscripcion", query = "SELECT s FROM SircRCD s WHERE s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCD.findByEstado", query = "SELECT s FROM SircRCD s WHERE s.estado = :estado"),
    @NamedQuery(name = "SircRCD.findByCodOficina", query = "SELECT s FROM SircRCD s WHERE s.codOficina = :codOficina"),
    @NamedQuery(name = "SircRCD.findByClaseDocIdentidadFallecido", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByNumDocIdentidadFallecido", query = "SELECT s FROM SircRCD s WHERE s.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByApellido1Fallecido", query = "SELECT s FROM SircRCD s WHERE s.apellido1Fallecido = :apellido1Fallecido"),
    @NamedQuery(name = "SircRCD.findByApellido2Fallecido", query = "SELECT s FROM SircRCD s WHERE s.apellido2Fallecido = :apellido2Fallecido"),
    @NamedQuery(name = "SircRCD.findByNombre1Fallecido", query = "SELECT s FROM SircRCD s WHERE s.nombre1Fallecido = :nombre1Fallecido"),
    @NamedQuery(name = "SircRCD.findByNombre2Fallecido", query = "SELECT s FROM SircRCD s WHERE s.nombre2Fallecido = :nombre2Fallecido"),
    @NamedQuery(name = "SircRCD.findBySexo", query = "SELECT s FROM SircRCD s WHERE s.sexo = :sexo"),
    @NamedQuery(name = "SircRCD.findByPaisDefuncion", query = "SELECT s FROM SircRCD s WHERE s.paisDefuncion = :paisDefuncion"),
    @NamedQuery(name = "SircRCD.findByDeptoDefuncion", query = "SELECT s FROM SircRCD s WHERE s.deptoDefuncion = :deptoDefuncion"),
    @NamedQuery(name = "SircRCD.findByMpioDefuncion", query = "SELECT s FROM SircRCD s WHERE s.mpioDefuncion = :mpioDefuncion"),
    @NamedQuery(name = "SircRCD.findByCorregDefuncion", query = "SELECT s FROM SircRCD s WHERE s.corregDefuncion = :corregDefuncion"),
    @NamedQuery(name = "SircRCD.findByFechaDefuncion", query = "SELECT s FROM SircRCD s WHERE s.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "SircRCD.findByHoraDefuncion", query = "SELECT s FROM SircRCD s WHERE s.horaDefuncion = :horaDefuncion"),
    @NamedQuery(name = "SircRCD.findByFechaSentencia", query = "SELECT s FROM SircRCD s WHERE s.fechaSentencia = :fechaSentencia"),
    @NamedQuery(name = "SircRCD.findByCargoFuncionario", query = "SELECT s FROM SircRCD s WHERE s.cargoFuncionario = :cargoFuncionario"),
    @NamedQuery(name = "SircRCD.findByNombresFuncionario", query = "SELECT s FROM SircRCD s WHERE s.nombresFuncionario = :nombresFuncionario"),
    @NamedQuery(name = "SircRCD.findByTipoDeclarante", query = "SELECT s FROM SircRCD s WHERE s.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "SircRCD.findByTipoDeclaranteJuridico", query = "SELECT s FROM SircRCD s WHERE s.tipoDeclaranteJuridico = :tipoDeclaranteJuridico"),
    @NamedQuery(name = "SircRCD.findByClaseDocIdentidadDenunciante", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadDenunciante = :claseDocIdentidadDenunciante"),
    @NamedQuery(name = "SircRCD.findByNumDocIdentidadDenunciante", query = "SELECT s FROM SircRCD s WHERE s.numDocIdentidadDenunciante = :numDocIdentidadDenunciante"),
    @NamedQuery(name = "SircRCD.findByApellido1Denunciante", query = "SELECT s FROM SircRCD s WHERE s.apellido1Denunciante = :apellido1Denunciante"),
    @NamedQuery(name = "SircRCD.findByApellido2Denunciante", query = "SELECT s FROM SircRCD s WHERE s.apellido2Denunciante = :apellido2Denunciante"),
    @NamedQuery(name = "SircRCD.findByNombre1Denunciante", query = "SELECT s FROM SircRCD s WHERE s.nombre1Denunciante = :nombre1Denunciante"),
    @NamedQuery(name = "SircRCD.findByNombre2Denunciante", query = "SELECT s FROM SircRCD s WHERE s.nombre2Denunciante = :nombre2Denunciante"),
    @NamedQuery(name = "SircRCD.findByNumDocIdentidadTestigo1", query = "SELECT s FROM SircRCD s WHERE s.numDocIdentidadTestigo1 = :numDocIdentidadTestigo1"),
    @NamedQuery(name = "SircRCD.findByClaseDocIdentidadTestigo1", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadTestigo1 = :claseDocIdentidadTestigo1"),
    @NamedQuery(name = "SircRCD.findByApellido1Testigo1", query = "SELECT s FROM SircRCD s WHERE s.apellido1Testigo1 = :apellido1Testigo1"),
    @NamedQuery(name = "SircRCD.findByApellido2Testigo1", query = "SELECT s FROM SircRCD s WHERE s.apellido2Testigo1 = :apellido2Testigo1"),
    @NamedQuery(name = "SircRCD.findByNombre1Testigo1", query = "SELECT s FROM SircRCD s WHERE s.nombre1Testigo1 = :nombre1Testigo1"),
    @NamedQuery(name = "SircRCD.findByNombre2Testigo1", query = "SELECT s FROM SircRCD s WHERE s.nombre2Testigo1 = :nombre2Testigo1"),
    @NamedQuery(name = "SircRCD.findByNumDocIdentidadTestigo2", query = "SELECT s FROM SircRCD s WHERE s.numDocIdentidadTestigo2 = :numDocIdentidadTestigo2"),
    @NamedQuery(name = "SircRCD.findByClaseDocIdentidadTestigo2", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadTestigo2 = :claseDocIdentidadTestigo2"),
    @NamedQuery(name = "SircRCD.findByApellido1Testigo2", query = "SELECT s FROM SircRCD s WHERE s.apellido1Testigo2 = :apellido1Testigo2"),
    @NamedQuery(name = "SircRCD.findByApellido2Testigo2", query = "SELECT s FROM SircRCD s WHERE s.apellido2Testigo2 = :apellido2Testigo2"),
    @NamedQuery(name = "SircRCD.findByNombre1Testigo2", query = "SELECT s FROM SircRCD s WHERE s.nombre1Testigo2 = :nombre1Testigo2"),
    @NamedQuery(name = "SircRCD.findByNombre2Testigo2", query = "SELECT s FROM SircRCD s WHERE s.nombre2Testigo2 = :nombre2Testigo2"),
    @NamedQuery(name = "SircRCD.findByNombresFuncionarioAutoriza", query = "SELECT s FROM SircRCD s WHERE s.nombresFuncionarioAutoriza = :nombresFuncionarioAutoriza"),
    @NamedQuery(name = "SircRCD.findByDocAntecedente", query = "SELECT s FROM SircRCD s WHERE s.docAntecedente = :docAntecedente"),
    @NamedQuery(name = "SircRCD.findByNumCertificadoDefuncion", query = "SELECT s FROM SircRCD s WHERE s.numCertificadoDefuncion = :numCertificadoDefuncion"),
    @NamedQuery(name = "SircRCD.findByNotas", query = "SELECT s FROM SircRCD s WHERE s.notas = :notas"),
    @NamedQuery(name = "SircRCD.findByDocumento", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByDocumentoValido", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.estado IN (:estadoList)"),
    @NamedQuery(name = "SircRCD.findByNAFS", query = "SELECT s FROM SircRCD s WHERE s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.sexo = :sexo AND s.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "SircRCD.findByNAFSN2Nulo", query = "SELECT s from SircRCD s WHERE s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.nombre1Fallecido = :nombre1Fallecido AND (s.nombre2Fallecido IS NULL OR s.nombre2Fallecido = '') AND s.sexo = :sexo AND s.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "SircRCD.findByNAFSA2Nulo", query = "SELECT s from SircRCD s WHERE s.apellido1Fallecido = :apellido1Fallecido AND (s.apellido2Fallecido IS NULL OR s.apellido2Fallecido = '') AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.sexo = :sexo AND s.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "SircRCD.findByNAFSA2N2Nulo", query = "SELECT s from SircRCD s WHERE s.apellido1Fallecido = :apellido1Fallecido AND (s.apellido2Fallecido IS NULL OR s.apellido2Fallecido = '') AND s.nombre1Fallecido = :nombre1Fallecido AND (s.nombre2Fallecido IS NULL OR s.nombre2Fallecido = '') AND s.sexo = :sexo AND s.fechaDefuncion = :fechaDefuncion"),    
    @NamedQuery(name = "SircRCD.findBySerialAndFechaInscripcion", query = "SELECT s FROM SircRCD s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion"),    
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumentoCompleta", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumento", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumentoFD", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumentoLD", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion"),    
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteDocumentoLDSinCorreg", query = "SELECT s FROM SircRCD s WHERE s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.numDocIdentidadFallecido = :numDocIdentidadFallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL"),    
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombres", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido)"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombresCompleta", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion)"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL)"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombresFD", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.fechaDefuncion = :fechaDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.fechaDefuncion = :fechaDefuncion)"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombresLD", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion = :corregDefuncion)"),
    @NamedQuery(name = "SircRCD.findByConsultaEnLoteNombresLDSinCorreg", query = "SELECT s FROM SircRCD s WHERE (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre1Fallecido = :nombre1Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL) OR (s.claseDocIdentidadFallecido = :claseDocIdentidadFallecido AND s.nombre2Fallecido = :nombre2Fallecido AND s.apellido1Fallecido = :apellido1Fallecido AND s.apellido2Fallecido = :apellido2Fallecido AND s.paisDefuncion =:paisDefuncion AND s.deptoDefuncion = :deptoDefuncion AND s.mpioDefuncion = :mpioDefuncion AND s.corregDefuncion IS NULL)"),
    @NamedQuery(name = "SircRCD.findByNAFSNamedQuery", query = "SELECT s FROM SircRCD s WHERE s.apellido1Fallecido=:apellido1Fallecido AND s.nombre1Fallecido=:nombre1Fallecido AND s.sexo=:sexo")
})
public class SircRCD extends IntrospectionSerializable implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "SERIAL", length=10)
    private String serial;
    
    @Basic(optional = false)
    @Column(name = "fechaInscripcion")
    @ModelChecker(format="yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    
    @ModelChecker(forceUpperCase=true, removeAccents=true, validarEstado=true)
    @Column(name = "estado", length=60)
    private String estado;
    
    @Column(name = "codOficina", length=3)
    private String codOficina;
    
    @Column(name = "claseDocIdentidadFallecido", length=2)
    private String claseDocIdentidadFallecido;
    
    @Column(name = "numDocIdentidadFallecido", length=30)
    private String numDocIdentidadFallecido;
    
    @Column(name = "apellido1Fallecido", length=60)
    private String apellido1Fallecido;
    
    @Column(name = "apellido2Fallecido", length=60)
    private String apellido2Fallecido;
    
    @Column(name = "nombre1Fallecido", length=60)
    private String nombre1Fallecido;
    
    @Column(name = "nombre2Fallecido", length=60)
    private String nombre2Fallecido;
    
    @Column(name = "sexo")
    private String sexo;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "paisDefuncion")
    private Integer paisDefuncion;
    
    @ModelChecker(numberLenght=2)
    @Column(name = "deptoDefuncion")
    private Short deptoDefuncion;
    
    @ModelChecker(numberLenght=6)
    @Column(name = "mpioDefuncion")
    private Integer mpioDefuncion;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "corregDefuncion")
    private Integer corregDefuncion;
    
    @Column(name = "fechaDefuncion")
    @ModelChecker(format="yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaDefuncion;
    
    @Column(name = "horaDefuncion")
    private String horaDefuncion;
    
    @Column(name = "fechaSentencia")
    @ModelChecker(format="yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaSentencia;
    
    @Column(name = "cargoFuncionario", length=30)
    private String cargoFuncionario;
    
    @Column(name = "nombresFuncionario", length=120)
    private String nombresFuncionario;
    
    @Column(name = "tipoDeclarante")
    private String tipoDeclarante;
    
    @Column(name = "tipoDeclaranteJuridico", length=3)
    private String tipoDeclaranteJuridico;
    
    @Column(name = "claseDocIdentidadDenunciante", length=2)
    private String claseDocIdentidadDenunciante;
    
    @Column(name = "numDocIdentidadDenunciante", length=30)
    private String numDocIdentidadDenunciante;
    
    @Column(name = "apellido1Denunciante", length=60)
    private String apellido1Denunciante;
    
    @Column(name = "apellido2Denunciante", length=60)
    private String apellido2Denunciante;
    
    @Column(name = "nombre1Denunciante", length=60)
    private String nombre1Denunciante;
    
    @Column(name = "nombre2Denunciante", length=60)
    private String nombre2Denunciante;
    
    @Column(name = "numDocIdentidadTestigo1", length=30)
    private String numDocIdentidadTestigo1;
    
    @Column(name = "claseDocIdentidadTestigo1", length=2)
    private String claseDocIdentidadTestigo1;
    
    @Column(name = "apellido1Testigo1", length=60)
    private String apellido1Testigo1;
    
    @Column(name = "apellido2Testigo1", length=60)
    private String apellido2Testigo1;
    
    @Column(name = "nombre1Testigo1", length=60)
    private String nombre1Testigo1;
    
    @Column(name = "nombre2Testigo1", length=60)
    private String nombre2Testigo1;
    
    @Column(name = "numDocIdentidadTestigo2", length=30)
    private String numDocIdentidadTestigo2;
    
    @Column(name = "claseDocIdentidadTestigo2", length=2)
    private String claseDocIdentidadTestigo2;
    
    @Column(name = "apellido1Testigo2", length=60)
    private String apellido1Testigo2;
    
    @Column(name = "apellido2Testigo2", length=60)
    private String apellido2Testigo2;
    
    @Column(name = "nombre1Testigo2", length=60)
    private String nombre1Testigo2;
    
    @Column(name = "nombre2Testigo2", length=60)
    private String nombre2Testigo2;
    
    @Column(name = "nombresFuncionarioAutoriza", length=120)
    private String nombresFuncionarioAutoriza;
    
    @Column(name = "docAntecedente", length=2)
    private String docAntecedente;
    
    @Column(name = "numCertificadoDefuncion", length=20)
    private String numCertificadoDefuncion;
    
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
    
    public SircRCD() {
    }

    public SircRCD(String serial) {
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

    public String getClaseDocIdentidadFallecido() {
        return claseDocIdentidadFallecido;
    }

    public void setClaseDocIdentidadFallecido(String claseDocIdentidadFallecido) {
        this.claseDocIdentidadFallecido = claseDocIdentidadFallecido;
    }

    public String getNumDocIdentidadFallecido() {
        return numDocIdentidadFallecido;
    }

    public void setNumDocIdentidadFallecido(String numDocIdentidadFallecido) {
        this.numDocIdentidadFallecido = numDocIdentidadFallecido;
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

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Integer getPaisDefuncion() {
        return paisDefuncion;
    }

    public void setPaisDefuncion(Integer paisDefuncion) {
        this.paisDefuncion = paisDefuncion;
    }

    public Short getDeptoDefuncion() {
        return deptoDefuncion;
    }

    public void setDeptoDefuncion(Short deptoDefuncion) {
        this.deptoDefuncion = deptoDefuncion;
    }

    public Integer getMpioDefuncion() {
        return mpioDefuncion;
    }

    public void setMpioDefuncion(Integer mpioDefuncion) {
        this.mpioDefuncion = mpioDefuncion;
    }

    public Integer getCorregDefuncion() {
        return corregDefuncion;
    }

    public void setCorregDefuncion(Integer corregDefuncion) {
        this.corregDefuncion = corregDefuncion;
    }

    public Date getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(Date fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public String getHoraDefuncion() {
        return horaDefuncion;
    }

    public void setHoraDefuncion(String horaDefuncion) {
        this.horaDefuncion = horaDefuncion;
    }

    public Date getFechaSentencia() {
        return fechaSentencia;
    }

    public void setFechaSentencia(Date fechaSentencia) {
        this.fechaSentencia = fechaSentencia;
    }

    public String getCargoFuncionario() {
        return cargoFuncionario;
    }

    public void setCargoFuncionario(String cargoFuncionario) {
        this.cargoFuncionario = cargoFuncionario;
    }

    public String getNombresFuncionario() {
        return nombresFuncionario;
    }

    public void setNombresFuncionario(String nombresFuncionario) {
        this.nombresFuncionario = nombresFuncionario;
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

    public String getClaseDocIdentidadDenunciante() {
        return claseDocIdentidadDenunciante;
    }

    public void setClaseDocIdentidadDenunciante(String claseDocIdentidadDenunciante) {
        this.claseDocIdentidadDenunciante = claseDocIdentidadDenunciante;
    }

    public String getNumDocIdentidadDenunciante() {
        return numDocIdentidadDenunciante;
    }

    public void setNumDocIdentidadDenunciante(String numDocIdentidadDenunciante) {
        this.numDocIdentidadDenunciante = numDocIdentidadDenunciante;
    }

    public String getApellido1Denunciante() {
        return apellido1Denunciante;
    }

    public void setApellido1Denunciante(String apellido1Denunciante) {
        this.apellido1Denunciante = apellido1Denunciante;
    }

    public String getApellido2Denunciante() {
        return apellido2Denunciante;
    }

    public void setApellido2Denunciante(String apellido2Denunciante) {
        this.apellido2Denunciante = apellido2Denunciante;
    }

    public String getNombre1Denunciante() {
        return nombre1Denunciante;
    }

    public void setNombre1Denunciante(String nombre1Denunciante) {
        this.nombre1Denunciante = nombre1Denunciante;
    }

    public String getNombre2Denunciante() {
        return nombre2Denunciante;
    }

    public void setNombre2Denunciante(String nombre2Denunciante) {
        this.nombre2Denunciante = nombre2Denunciante;
    }

    public String getNumDocIdentidadTestigo1() {
        return numDocIdentidadTestigo1;
    }

    public void setNumDocIdentidadTestigo1(String numDocIdentidadTestigo1) {
        this.numDocIdentidadTestigo1 = numDocIdentidadTestigo1;
    }

    public String getClaseDocIdentidadTestigo1() {
        return claseDocIdentidadTestigo1;
    }

    public void setClaseDocIdentidadTestigo1(String claseDocIdentidadTestigo1) {
        this.claseDocIdentidadTestigo1 = claseDocIdentidadTestigo1;
    }

    public String getApellido1Testigo1() {
        return apellido1Testigo1;
    }

    public void setApellido1Testigo1(String apellido1Testigo1) {
        this.apellido1Testigo1 = apellido1Testigo1;
    }

    public String getApellido2Testigo1() {
        return apellido2Testigo1;
    }

    public void setApellido2Testigo1(String apellido2Testigo1) {
        this.apellido2Testigo1 = apellido2Testigo1;
    }

    public String getNombre1Testigo1() {
        return nombre1Testigo1;
    }

    public void setNombre1Testigo1(String nombre1Testigo1) {
        this.nombre1Testigo1 = nombre1Testigo1;
    }

    public String getNombre2Testigo1() {
        return nombre2Testigo1;
    }

    public void setNombre2Testigo1(String nombre2Testigo1) {
        this.nombre2Testigo1 = nombre2Testigo1;
    }

    public String getNumDocIdentidadTestigo2() {
        return numDocIdentidadTestigo2;
    }

    public void setNumDocIdentidadTestigo2(String numDocIdentidadTestigo2) {
        this.numDocIdentidadTestigo2 = numDocIdentidadTestigo2;
    }

    public String getClaseDocIdentidadTestigo2() {
        return claseDocIdentidadTestigo2;
    }

    public void setClaseDocIdentidadTestigo2(String claseDocIdentidadTestigo2) {
        this.claseDocIdentidadTestigo2 = claseDocIdentidadTestigo2;
    }

    public String getApellido1Testigo2() {
        return apellido1Testigo2;
    }

    public void setApellido1Testigo2(String apellido1Testigo2) {
        this.apellido1Testigo2 = apellido1Testigo2;
    }

    public String getApellido2Testigo2() {
        return apellido2Testigo2;
    }

    public void setApellido2Testigo2(String apellido2Testigo2) {
        this.apellido2Testigo2 = apellido2Testigo2;
    }

    public String getNombre1Testigo2() {
        return nombre1Testigo2;
    }

    public void setNombre1Testigo2(String nombre1Testigo2) {
        this.nombre1Testigo2 = nombre1Testigo2;
    }

    public String getNombre2Testigo2() {
        return nombre2Testigo2;
    }

    public void setNombre2Testigo2(String nombre2Testigo2) {
        this.nombre2Testigo2 = nombre2Testigo2;
    }

    public String getNombresFuncionarioAutoriza() {
        return nombresFuncionarioAutoriza;
    }

    public void setNombresFuncionarioAutoriza(String nombresFuncionarioAutoriza) {
        this.nombresFuncionarioAutoriza = nombresFuncionarioAutoriza;
    }

    public String getDocAntecedente() {
        return docAntecedente;
    }

    public void setDocAntecedente(String docAntecedente) {
        this.docAntecedente = docAntecedente;
    }

    public String getNumCertificadoDefuncion() {
        return numCertificadoDefuncion;
    }

    public void setNumCertificadoDefuncion(String numCertificadoDefuncion) {
        this.numCertificadoDefuncion = numCertificadoDefuncion;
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
        if (!(object instanceof SircRCD)) {
            return false;
        }
        SircRCD other = (SircRCD) object;
        if ((this.serial == null && other.serial != null) || (this.serial != null && !this.serial.equals(other.serial))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.SircRCD[ serial=" + serial + " ]";
    }
    
    /**
     * Permite saber si existe ya un registro de SircRCD dada dada su llave serial, o no.
     * @param em El administrador de entidades
     * @return El objeto de la base de datos con el mismo serial
     * si existe previamente, o de lo contrario nulo.
     */
    @Override
    public IntrospectionSerializable searchOldEntity(EntityManager em) {
        /*
        Query q = em.createNamedQuery("SircRCD.findBySerialAndFechaInscripcion");
        q.setParameter("serial",serial);
        q.setParameter("fechaInscripcion",fechaInscripcion);
        */
        Query q = em.createNamedQuery("SircRCD.findBySerial");
        q.setParameter("serial",serial);	    
        List<?> todoList = q.getResultList();
        
        if (todoList.size()==0)
            return null;
        return (IntrospectionSerializable) todoList.get(0);
    }

    /**
     * Este metodo entrega la lista de los atributos
     * ordenados como se espera en los archivos de texto plano
     * para SircRCD
     * @return Lista ordenada de nombres de atributos
     */
    @Override
    public String[] getOrderedFields() {
        return new String[] {
                        "serial",
                        "fechaInscripcion",
                        "estado",
                        "codOficina",
                        
                        "claseDocIdentidadFallecido",
                        "numDocIdentidadFallecido",
                        "apellido1Fallecido",
                        "apellido2Fallecido",
                        "nombre1Fallecido",
                        "nombre2Fallecido",
                        "sexo",
                        "paisDefuncion",
                        "deptoDefuncion",
                        "mpioDefuncion",
                        "corregDefuncion",
                        "fechaDefuncion",
                        "horaDefuncion",
                        "fechaSentencia",
                        "cargoFuncionario",
                        "nombresFuncionario",
                        "tipoDeclarante",
                        "tipoDeclaranteJuridico",
                        "claseDocIdentidadDenunciante",
                        "numDocIdentidadDenunciante",
                        "apellido1Denunciante",
                        "apellido2Denunciante",
                        "nombre1Denunciante",
                        "nombre2Denunciante",
                        "numDocIdentidadTestigo1",
                        "claseDocIdentidadTestigo1",
                        "apellido1Testigo1",
                        "apellido2Testigo1",
                        "nombre1Testigo1",
                        "nombre2Testigo1",
                        "numDocIdentidadTestigo2",
                        "claseDocIdentidadTestigo2",
                        "apellido1Testigo2",
                        "apellido2Testigo2",
                        "nombre1Testigo2",
                        "nombre2Testigo2",
                        "nombresFuncionarioAutoriza",
                        "docAntecedente",
                        "numCertificadoDefuncion",
                        "notas",
                        "observaciones"
        };
    }
}
