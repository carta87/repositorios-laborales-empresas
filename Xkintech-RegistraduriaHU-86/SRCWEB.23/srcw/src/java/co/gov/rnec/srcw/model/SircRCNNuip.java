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
 * <p></p>
 * <p>Fecha de Creación: 17/05/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "VRCN")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SircRCNNuip.findAll", query = "SELECT s FROM SircRCNNuip s"),
    @NamedQuery(name = "SircRCNNuip.findBySerial", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial"),
    @NamedQuery(name = "SircRCNNuip.findBySerialEstadoOficina", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial AND s.estado = :estado AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCNNuip.findBySerialInEstadoOficina", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial AND s.estado in (:estado) AND s.codOficina = :oficina"),
    @NamedQuery(name = "SircRCNNuip.findByFechaInscripcion", query = "SELECT s FROM SircRCNNuip s WHERE s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCNNuip.findByEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.estado = :estado"),
    @NamedQuery(name = "SircRCNNuip.findByCodOficina", query = "SELECT s FROM SircRCNNuip s WHERE s.codOficina = :codOficina"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDoc", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPAlfanumerico", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPAlfanumerico = :nUIPAlfanumerico"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPAlfanumericoEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPAlfanumerico = :nUIPAlfanumerico AND s.estado in ('VALIDO', 'AUTORIZADO')"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPAlfanumericoInEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPAlfanumerico = :nUIPAlfanumerico AND s.estado in (:estado)"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPAlfanumerico_EstadoValido", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPAlfanumerico = :nUIPAlfanumerico AND s.estado LIKE '%VALIDO%' and s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPNumerico", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPNumerico = :nUIPNumerico"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPNumericoEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPNumerico = :nUIPNumerico AND s.estado in ('VALIDO', 'AUTORIZADO')"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPNumericoInEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPNumerico = :nUIPNumerico AND s.estado in (:estado)"),
    @NamedQuery(name = "SircRCNNuip.findByNUIPNumerico_EstadoValido", query = "SELECT s FROM SircRCNNuip s WHERE s.nUIPNumerico = :nUIPNumerico AND s.estado LIKE '%VALIDO%' and s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCNNuip.findBySerialFechaEstadoInvalido", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND (s.estado NOT LIKE '%VALIDO%' or s.estado LIKE '%INVALIDO%')"),
    @NamedQuery(name = "SircRCNNuip.findBySerialFechaEstadoValido", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion AND s.estado  LIKE '%VALIDO%' AND s.estado NOT LIKE '%INVALIDO%'"),
    @NamedQuery(name = "SircRCNNuip.findByNombre1", query = "SELECT s FROM SircRCNNuip s WHERE s.nombre1 = :nombre1"),
    @NamedQuery(name = "SircRCNNuip.findByNombre2", query = "SELECT s FROM SircRCNNuip s WHERE s.nombre2 = :nombre2"),
    @NamedQuery(name = "SircRCNNuip.findByApellido1", query = "SELECT s FROM SircRCNNuip s WHERE s.apellido1 = :apellido1"),
    @NamedQuery(name = "SircRCNNuip.findByApellido2", query = "SELECT s FROM SircRCNNuip s WHERE s.apellido2 = :apellido2"),
    @NamedQuery(name = "SircRCNNuip.findBySexo", query = "SELECT s FROM SircRCNNuip s WHERE s.sexo = :sexo"),
    @NamedQuery(name = "SircRCNNuip.findByFechaNacimiento", query = "SELECT s FROM SircRCNNuip s WHERE s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByPaisNacimiento", query = "SELECT s FROM SircRCNNuip s WHERE s.paisNacimiento = :paisNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByDeptoNacimiento", query = "SELECT s FROM SircRCNNuip s WHERE s.deptoNacimiento = :deptoNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByMpioNacimiento", query = "SELECT s FROM SircRCNNuip s WHERE s.mpioNacimiento = :mpioNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByCorregNacimiento", query = "SELECT s FROM SircRCNNuip s WHERE s.corregNacimiento = :corregNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findBySegundaNacionalidadInscrito", query = "SELECT s FROM SircRCNNuip s WHERE s.segundaNacionalidadInscrito = :segundaNacionalidadInscrito"),
    @NamedQuery(name = "SircRCNNuip.findByHoraNacimientoInscrito", query = "SELECT s FROM SircRCNNuip s WHERE s.horaNacimientoInscrito = :horaNacimientoInscrito"),
    @NamedQuery(name = "SircRCNNuip.findByGrupoSang", query = "SELECT s FROM SircRCNNuip s WHERE s.grupoSang = :grupoSang"),
    @NamedQuery(name = "SircRCNNuip.findByTipoFiliacion", query = "SELECT s FROM SircRCNNuip s WHERE s.tipoFiliacion = :tipoFiliacion"),
    @NamedQuery(name = "SircRCNNuip.findByTipoDocAntecedente", query = "SELECT s FROM SircRCNNuip s WHERE s.tipoDocAntecedente = :tipoDocAntecedente"),
    @NamedQuery(name = "SircRCNNuip.findByNumCertificadoNacidoVivo", query = "SELECT s FROM SircRCNNuip s WHERE s.numCertificadoNacidoVivo = :numCertificadoNacidoVivo"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDocMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDocMadre = :claseDocMadre"),
    @NamedQuery(name = "SircRCNNuip.findByNumDocMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.numDocMadre = :numDocMadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerApellidoMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primerApellidoMadre = :primerApellidoMadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoApellidoMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoApellidoMadre = :segundoApellidoMadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerNombreMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primerNombreMadre = :primerNombreMadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoNombreMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoNombreMadre = :segundoNombreMadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimeraNacionalidadMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primeraNacionalidadMadre = :primeraNacionalidadMadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundaNacionalidadMadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundaNacionalidadMadre = :segundaNacionalidadMadre"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDocPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDocPadre = :claseDocPadre"),
    @NamedQuery(name = "SircRCNNuip.findByNumDocPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.numDocPadre = :numDocPadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerApellidoPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primerApellidoPadre = :primerApellidoPadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoApellidoPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoApellidoPadre = :segundoApellidoPadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerNombrePadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primerNombrePadre = :primerNombrePadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoNombrePadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoNombrePadre = :segundoNombrePadre"),
    @NamedQuery(name = "SircRCNNuip.findByPrimeraNacionalidadPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.primeraNacionalidadPadre = :primeraNacionalidadPadre"),
    @NamedQuery(name = "SircRCNNuip.findBySegundaNacionalidadPadre", query = "SELECT s FROM SircRCNNuip s WHERE s.segundaNacionalidadPadre = :segundaNacionalidadPadre"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDocDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDocDeclarante = :claseDocDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findByNumDocDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.numDocDeclarante = :numDocDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerApellidoDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.primerApellidoDeclarante = :primerApellidoDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoApellidoDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoApellidoDeclarante = :segundoApellidoDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerNombreDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.primerNombreDeclarante = :primerNombreDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoNombreDeclarante", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoNombreDeclarante = :segundoNombreDeclarante"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDocTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDocTestigo1 = :claseDocTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findByNumDocTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.numDocTestigo1 = :numDocTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerApellidoTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.primerApellidoTestigo1 = :primerApellidoTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoApellidoTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoApellidoTestigo1 = :segundoApellidoTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerNombreTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.primerNombreTestigo1 = :primerNombreTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoNombreTestigo1", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoNombreTestigo1 = :segundoNombreTestigo1"),
    @NamedQuery(name = "SircRCNNuip.findByClaseDocTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDocTestigo2 = :claseDocTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findByNumDocTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.numDocTestigo2 = :numDocTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerApellidoTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.primerApellidoTestigo2 = :primerApellidoTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoApellidoTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoApellidoTestigo2 = :segundoApellidoTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findByPrimerNombreTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.primerNombreTestigo2 = :primerNombreTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findBySegundoNombreTestigo2", query = "SELECT s FROM SircRCNNuip s WHERE s.segundoNombreTestigo2 = :segundoNombreTestigo2"),
    @NamedQuery(name = "SircRCNNuip.findByNombreFuncionarioAutoriza", query = "SELECT s FROM SircRCNNuip s WHERE s.nombreFuncionarioAutoriza = :nombreFuncionarioAutoriza"),
    @NamedQuery(name = "SircRCNNuip.findByNotas", query = "SELECT s FROM SircRCNNuip s WHERE s.notas = :notas"),
    @NamedQuery(name = "SircRCNNuip.findByNumDoc", query = "SELECT s FROM SircRCNNuip s WHERE s.numDoc = :numDoc"),
    @NamedQuery(name = "SircRCNNuip.findByClaseNuipNumerico", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :clase AND s.nUIPNumerico = :docId"),
    @NamedQuery(name = "SircRCNNuip.findByClaseNuipNumericoEstado", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :clase AND s.nUIPNumerico = :docId AND s.estado IN (:estado)"),
    @NamedQuery(name = "SircRCNNuip.findByClaseNuipAlfanumerico", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPAlfanumerico = :docId"),
    @NamedQuery(name = "SircRCNNuip.findByNAFS", query = "SELECT s from SircRCNNuip s WHERE s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByNAFSA2Nulo", query = "SELECT s from SircRCNNuip s WHERE s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND (s.apellido2 IS NULL OR s.apellido2 = '') AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByNAFSN2Nulo", query = "SELECT s from SircRCNNuip s WHERE s.nombre1 = :nombre1 AND (s.nombre2 IS NULL OR s.nombre2 = '') AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByNAFSA2N2Nulo", query = "SELECT s from SircRCNNuip s WHERE s.nombre1 = :nombre1 AND (s.nombre2 IS NULL OR s.nombre2 = '') AND s.apellido1 = :apellido1 AND (s.apellido2 IS NULL OR s.apellido2 = '') AND s.sexo = :sexo AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findBySerialFchInscripcion", query = "SELECT s FROM SircRCNNuip s WHERE s.serial = :serial AND s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCNNuip.findBySerialAndFechaInscripcion", query="SELECT s from SircRCNNuip s WHERE s.serial = :serial and s.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumentoCompleta", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumento", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumentoFN", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico AND s.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumentoLN", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento"),    
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteDocumentoLNSinCorreg", query = "SELECT s FROM SircRCNNuip s WHERE s.claseDoc = :claseDoc AND s.nUIPNumerico = :nUIPNumerico AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL"),    
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombres", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2)"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombresCompleta", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento)"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL)"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombresFN", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.fechaNacimiento = :fechaNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.fechaNacimiento = :fechaNacimiento)"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombresLN", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento = :corregNacimiento)"),
    @NamedQuery(name = "SircRCNNuip.findByConsultaEnLoteNombresLNSinCorreg", query = "SELECT s FROM SircRCNNuip s WHERE (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.nombre2 = :nombre2 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre1 = :nombre1 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL) OR (s.claseDoc = :claseDoc AND s.nombre2 = :nombre2 AND s.apellido1 = :apellido1 AND s.apellido2 = :apellido2 AND s.paisNacimiento =:paisNacimiento AND s.deptoNacimiento = :deptoNacimiento AND s.mpioNacimiento = :mpioNacimiento AND s.corregNacimiento IS NULL)")
})
public class SircRCNNuip extends IntrospectionSerializable implements Serializable {
    private static final long serialVersionUID = 11000016L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "SERIAL", length=10)
    private String serial;
    
    @Basic(optional = false)
    @Column(name = "fechaInscripcion")
    @ModelChecker(format="yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;
    
    @Basic(optional = false)
    @ModelChecker(forceUpperCase=true, removeAccents=true, validarEstado=true)
    @Column(name = "estado", length=60)
    private String estado;
    
    @Column(name = "codOficina", length=3)
    private String codOficina;
    
    @Column(name = "claseDoc", length=2)
    private String claseDoc;
    
    @Column(name = "NUIPAlfanumerico", length=10)
    private String nUIPAlfanumerico;
    
    @ModelChecker(numberLenght=10)
    @Column(name = "NUIPNumerico")
    private String nUIPNumerico;
    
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
    
    @ModelChecker(numberLenght=5)
    @Column(name = "primeraNacionalidadInscrito")
    private Integer primeraNacionalidadInscrito;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "segundaNacionalidadInscrito")
    private Integer segundaNacionalidadInscrito;
    
    @Column(name = "horaNacimientoInscrito")
    @ModelChecker(format="HH:mm:ss")
    @Temporal(TemporalType.TIME)
    private Date horaNacimientoInscrito;
    
    @Column(name = "grupoSang", length=2)
    private String grupoSang;
    
    @Column(name = "tipoFiliacion")
    private String tipoFiliacion;
    
    @Column(name = "tipoDocAntecedente", length=2)
    private String tipoDocAntecedente;
    
    @Column(name = "numCertificadoNacidoVivo", length=20)
    private String numCertificadoNacidoVivo;
    
    @Column(name = "claseDocMadre", length=2)
    private String claseDocMadre;
    
    @Column(name = "numDocMadre", length=30)
    private String numDocMadre;
    
    @Column(name = "primerApellidoMadre", length=60)
    private String primerApellidoMadre;
    
    @Column(name = "segundoApellidoMadre", length=60)
    private String segundoApellidoMadre;
    
    @Column(name = "primerNombreMadre", length=60)
    private String primerNombreMadre;
    
    @Column(name = "segundoNombreMadre", length=60)
    private String segundoNombreMadre;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "primeraNacionalidadMadre")
    private Integer primeraNacionalidadMadre;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "segundaNacionalidadMadre")
    private Integer segundaNacionalidadMadre;
    
    @Column(name = "claseDocPadre", length=2)
    private String claseDocPadre;
    
    @Column(name = "numDocPadre", length=30)
    private String numDocPadre;
    
    @Column(name = "primerApellidoPadre", length=60)
    private String primerApellidoPadre;
    
    @Column(name = "segundoApellidoPadre", length=60)
    private String segundoApellidoPadre;
    
    @Column(name = "primerNombrePadre", length=60)
    private String primerNombrePadre;
    
    @Column(name = "segundoNombrePadre", length=60)
    private String segundoNombrePadre;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "primeraNacionalidadPadre")
    private Integer primeraNacionalidadPadre;
    
    @ModelChecker(numberLenght=5)
    @Column(name = "segundaNacionalidadPadre")
    private Integer segundaNacionalidadPadre;
    
    @Column(name = "tipoDeclarante", length=1)
    private String tipoDeclarante;
    
    @Column(name = "tipoDeclaranteJuridico", length=3)
    private String tipoDeclaranteJuridico;
    
    @Column(name = "claseDocDeclarante", length=2)
    private String claseDocDeclarante;
    
    @Column(name = "numDocDeclarante", length=20)
    private String numDocDeclarante;
    
    @Column(name = "primerApellidoDeclarante", length=60)
    private String primerApellidoDeclarante;
    
    @Column(name = "segundoApellidoDeclarante", length=60)
    private String segundoApellidoDeclarante;
    
    @Column(name = "primerNombreDeclarante", length=60)
    private String primerNombreDeclarante;
    
    @Column(name = "segundoNombreDeclarante", length=60)
    private String segundoNombreDeclarante;
    
    @Column(name = "claseDocTestigo1", length=2)
    private String claseDocTestigo1;
    
    @Column(name = "numDocTestigo1", length=20)
    private String numDocTestigo1;
    
    @Column(name = "primerApellidoTestigo1", length=60)
    private String primerApellidoTestigo1;
    
    @Column(name = "segundoApellidoTestigo1", length=60)
    private String segundoApellidoTestigo1;
    
    @Column(name = "primerNombreTestigo1", length=60)
    private String primerNombreTestigo1;
    
    @Column(name = "segundoNombreTestigo1", length=60)
    private String segundoNombreTestigo1;
    
    @Column(name = "claseDocTestigo2", length=2)
    private String claseDocTestigo2;
    
    @Column(name = "numDocTestigo2", length=20)
    private String numDocTestigo2;
    
    @Column(name = "primerApellidoTestigo2", length=60)
    private String primerApellidoTestigo2;
    
    @Column(name = "segundoApellidoTestigo2", length=60)
    private String segundoApellidoTestigo2;
    
    @Column(name = "primerNombreTestigo2", length=60)
    private String primerNombreTestigo2;
    
    @Column(name = "segundoNombreTestigo2", length=60)
    private String segundoNombreTestigo2;
    
    @Column(name = "nombreFuncionarioAutoriza", length=120)
    private String nombreFuncionarioAutoriza;
    
    @Column(name = "notas", length=500)
    private String notas;
    
    //@Column(name = "observaciones", length=500)
    @Transient
    private String observaciones;
    
    @Column(name = "numDoc", length=20)
    private String numDoc;
    
    //@Column(name = "fechaCreacionRegistro")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaCreacionRegistro;
    
    //@Column(name = "fechaUltimaActualizacion")
    //@Temporal(TemporalType.DATE)
    @Transient
    private Date fechaUltimaActualizacion;
    
    public SircRCNNuip() {
    }
    
    public SircRCNNuip(String serial) {
        this.serial = serial;
    }
    
    public SircRCNNuip(String serial, String estado) {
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
    
    public String getNUIPAlfanumerico() {
        return nUIPAlfanumerico;
    }
    
    public void setNUIPAlfanumerico(String nUIPAlfanumerico) {
        this.nUIPAlfanumerico = nUIPAlfanumerico;
    }
    
    public String getNUIPNumerico() {
        return nUIPNumerico;
    }
    
    public void setNUIPNumerico(String nUIPNumerico) {
        this.nUIPNumerico = nUIPNumerico;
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
    
    public String getClaseDocDeclarante() {
        return claseDocDeclarante;
    }
    
    public void setClaseDocDeclarante(String claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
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
        if (!(object instanceof SircRCNNuip)) {
            return false;
        }
        SircRCNNuip other = (SircRCNNuip) object;
        if ((this.serial == null && other.serial != null) || (this.serial != null && !this.serial.equals(other.serial))) {
            return false;
        } else if ((this.fechaInscripcion == null && other.fechaInscripcion != null) || (this.fechaInscripcion != null && !this.fechaInscripcion.equals(other.fechaInscripcion))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SircRCNNuip[ serial=" + serial + " ]";
    }

    /**
     * Este metodo entrega la lista de los atributos
     * ordenados como se espera en los archivos de texto plano
     * para SircRCNNuip
     * @return Lista ordenada de nombres de atributos
     */
    @Override
    public String[] getOrderedFields() {
        return new String[] {
            "serial",
            "fechaInscripcion",
            "estado",
            "codOficina",
            
            "nUIPAlfanumerico",
            "nUIPNumerico",
            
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
     * Permite saber si existe ya un registro de SircRCNNuip dada su llave serial, o no.
     * @param em El administrador de entidades
     * @return El objeto de la base de datos con el mismo serial
     * si existe previamente, o de lo contrario nulo.
     */
    @Override
    public IntrospectionSerializable searchOldEntity(EntityManager em) {
        /*
        Query q = em.createNamedQuery("SircRCNNuip.findBySerialAndFechaInscripcion");
        q.setParameter("serial",serial);
        q.setParameter("fechaInscripcion",fechaInscripcion);
        */
        Query q = em.createNamedQuery("SircRCNNuip.findBySerial");
        q.setParameter("serial",serial);
        List<?> todoList = q.getResultList();
        if (todoList.size()==0)
            return null;
        return (IntrospectionSerializable) todoList.get(0);
    }
}
