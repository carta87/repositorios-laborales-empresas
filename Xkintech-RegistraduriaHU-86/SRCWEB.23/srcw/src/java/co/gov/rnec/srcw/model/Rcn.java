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
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>
 * </p>
 * <p>
 * Fecha de Creación: 7/05/2013 Fecha Modificacion: 18/01/2016 Sergio Andres
 * Reyes Lopez
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "RCN")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Rcn.findAll", query = "SELECT r FROM Rcn r"),
    @NamedQuery(name = "Rcn.findBySerial", query = "SELECT r FROM Rcn r WHERE r.serial = :serial"),
    @NamedQuery(name = "Rcn.findBySerialEstadoOficina", query = "SELECT r FROM Rcn r WHERE r.serial = :serial AND r.estadoProceso = :estadoProceso AND r.codOficina = :oficina"),
    @NamedQuery(name = "Rcn.findBySerialFechaOficinaEstado", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.codOficina =  :oficina AND r.estadoProceso = :estado"),
    @NamedQuery(name = "Rcn.findBySerialFecha", query = "SELECT r FROM Rcn r WHERE r.serial = :serial AND r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByFechaInscripcion", query = "SELECT r FROM Rcn r WHERE r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByNumeroDocIdentidadInscrito_ListaEstadoProcesos", query = "SELECT r FROM Rcn r WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.estadoProceso.codEstados IN (:listaEstadosProceso)"),
    @NamedQuery(name = "Rcn.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcn.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcionINV = :fechaInscripcionINV AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcn.findByNumeroDocIdentidadInscrito", query = "SELECT r FROM Rcn r WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito"),
    @NamedQuery(name = "Rcn.findByPrimerApellidoInscrito", query = "SELECT r FROM Rcn r WHERE r.primerApellidoInscrito = :primerApellidoInscrito"),
    @NamedQuery(name = "Rcn.findBySegundoApellidoInscrito", query = "SELECT r FROM Rcn r WHERE r.segundoApellidoInscrito = :segundoApellidoInscrito"),
    @NamedQuery(name = "Rcn.findByPrimerNombreInscrito", query = "SELECT r FROM Rcn r WHERE r.primerNombreInscrito = :primerNombreInscrito"),
    @NamedQuery(name = "Rcn.findBySegundoNombreInscrito", query = "SELECT r FROM Rcn r WHERE r.segundoNombreInscrito = :segundoNombreInscrito"),
    @NamedQuery(name = "Rcn.findByParticulaInscrito", query = "SELECT r FROM Rcn r WHERE r.particulaInscrito = :particulaInscrito"),
    @NamedQuery(name = "Rcn.findByFechaNacimientoInscrito", query = "SELECT r FROM Rcn r WHERE r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByNumDocIdentidadMadre", query = "SELECT r FROM Rcn r WHERE r.numDocIdentidadMadre = :numDocIdentidadMadre"),
    @NamedQuery(name = "Rcn.findByNumeroDocIdentidadPadre", query = "SELECT r FROM Rcn r WHERE r.numeroDocIdentidadPadre = :numeroDocIdentidadPadre"),
    @NamedQuery(name = "Rcn.findByTipoDeclarante", query = "SELECT r FROM Rcn r WHERE r.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "Rcn.findByNumDocIdentidadDeclarante", query = "SELECT r FROM Rcn r WHERE r.numDocIdentidadDeclarante = :numDocIdentidadDeclarante"),
    @NamedQuery(name = "Rcn.findByNumDocIdentidadTestigo1", query = "SELECT r FROM Rcn r WHERE r.numDocIdentidadTestigo1 = :numDocIdentidadTestigo1"),
    @NamedQuery(name = "Rcn.findByNumDocIdentidadTestigo2", query = "SELECT r FROM Rcn r WHERE r.numDocIdentidadTestigo2 = :numDocIdentidadTestigo2"),
    @NamedQuery(name = "Rcn.findByNumCertificadoNacidoVivo", query = "SELECT r FROM Rcn r WHERE r.numCertificadoNacidoVivo = :numCertificadoNacidoVivo"),
    @NamedQuery(name = "Rcn.findByReconocimientoPaterno", query = "SELECT r FROM Rcn r WHERE r.reconocimientoPaterno = :reconocimientoPaterno"),
    @NamedQuery(name = "Rcn.findByFuncionarioReconocimiento", query = "SELECT r FROM Rcn r WHERE r.funcionarioReconocimiento = :funcionarioReconocimiento"),
    @NamedQuery(name = "Rcn.findByNombreFuncionarioAutoriza", query = "SELECT r FROM Rcn r WHERE r.nombreFuncionarioAutoriza = :nombreFuncionarioAutoriza"),
    @NamedQuery(name = "Rcn.findByHoraNacimientoInscrito", query = "SELECT r FROM Rcn r WHERE r.horaNacimientoInscrito = :horaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByFechaYHoraGrabacion", query = "SELECT r FROM Rcn r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "Rcn.findByUsuario", query = "SELECT r FROM Rcn r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "Rcn.findByIdRCN", query = "SELECT r FROM Rcn r WHERE r.idRCN = :idRCN"),
    @NamedQuery(name = "Rcn.findByClaseDocId", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito"),
    @NamedQuery(name = "Rcn.findByClaseDocIdEstado", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.estadoProceso.codEstados IN (:estadoProceso)"),
    @NamedQuery(name = "Rcn.findByNAFS", query = "SELECT r FROM Rcn r INNER JOIN r.sexo se WHERE r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND se.codSexo = :codSexo AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),

    @NamedQuery(name = "Rcn.findByNAFSSinParticula", query = "SELECT r FROM Rcn r INNER JOIN r.sexo se WHERE r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND se.codSexo = :codSexo AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByN1A1FSSinParticula", query = "SELECT r FROM Rcn r INNER JOIN r.sexo se WHERE r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND se.codSexo = :codSexo AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByN1A1A2FSSinParticula", query = "SELECT r FROM Rcn r INNER JOIN r.sexo se WHERE r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND se.codSexo = :codSexo AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByN1N2A1FSSinParticula", query = "SELECT r FROM Rcn r INNER JOIN r.sexo se WHERE r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND se.codSexo = :codSexo AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),

    @NamedQuery(name = "Rcn.findBySerialAndFechaInscripcion", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByOficinaUsuarioEstado", query = "SELECT r FROM Rcn r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND (r.codOficina = :oficina OR (r.tipoEventoRCx.codTipoEventoRCx IN (:eventos))) ORDER BY r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcn.findByOficinaEstado", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcn.findByOficinaUsuarioEstadoSinSerial", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcn.findByOficinaEstadoSinSerial", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcn.findByOficinaUsuarioEstadoConSerial", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcn.findByOficinaEstadoConSerial", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcn.findBySerialFechaEstado", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcn.findBySerialFechaInEstado", query = "SELECT r FROM Rcn r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN (:estadoProceso)"),
    @NamedQuery(name = "Rcn.findByNumeroDocIdentidadInscritoEstado", query = "SELECT r FROM Rcn r WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcn.findByNumeroDocIdentidadInscritoInEstado", query = "SELECT r FROM Rcn r WHERE r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcn.findByEstadosProcesoHosp", query = "SELECT r FROM Rcn r WHERE r.codOficina.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:tipoEvento) ORDER BY r.codOficina.codOficina ASC, r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcn.findByEstadosProcesoFun", query = "SELECT r FROM Rcn r WHERE (r.codOficinaAutoriza.codOficina = :codOficinaA OR r.codOficina.codOficina = :codOficinaA) AND r.estadoProceso.codEstados IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:tipoEvento) ORDER BY r.codOficina.codOficina ASC, r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumento", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumentoCompleta", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumentoFN", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumentoLN", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteDocumentoLNSinCorreg", query = "SELECT r FROM Rcn r WHERE r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.numeroDocIdentidadInscrito = :numeroDocIdentidadInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombres", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito)"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombresCompleta", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito AND r.particulaInscrito = :particulaInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito AND r.particulaInscrito = :particulaInscrito)"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL AND r.particulaInscrito = :particulaInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL AND r.particulaInscrito = :particulaInscrito)"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombresFN", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.fechaNacimientoInscrito = :fechaNacimientoInscrito)"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombresLN", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito.idCorreg = :corregNacimientoInscrito)"),
    @NamedQuery(name = "Rcn.findByConsultaEnLoteNombresLNSinCorreg", query = "SELECT r FROM Rcn r WHERE (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.primerNombreInscrito = :primerNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL) OR (r.claseDocIdentidadInscrito.claseDoc = :claseDocIdentidadInscrito AND r.segundoNombreInscrito = :segundoNombreInscrito AND r.primerApellidoInscrito = :primerApellidoInscrito AND r.segundoApellidoInscrito = :segundoApellidoInscrito AND r.particulaInscrito = :particulaInscrito AND r.paisNacimientoInscrito.codPais =:paisNacimientoInscrito AND r.deptoNacimientoInscrito.codDepto = :deptoNacimientoInscrito AND r.mpioNacimientoInscrito.codMpio = :mpioNacimientoInscrito AND r.corregNacimientoInscrito IS NULL)"),
    @NamedQuery(name = "Rcn.findByEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcn r WHERE r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcn.findByOficinaEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcn r WHERE r.codOficina IN (:oficina) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcn.findByOtroDocIdentidadInscrito", query = "SELECT r FROM Rcn r WHERE r.otroDocIdentidadInscrito = :otroDocIdentidadInscrito"),
    @NamedQuery(name = "Rcn.findMinYear", query = "SELECT MIN(YEAR(r.fechaYHoraGrabacion)) FROM Rcn r"),
    @NamedQuery(name = "Rcn.findByOficinaAuEstado", query = "SELECT r FROM Rcn r WHERE (r.codOficina =:oficina OR r.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcn.findByInOficinaAuEstado", query = "SELECT r FROM Rcn r WHERE (r.codOficina =:oficina OR r.codOficina.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcn.findByInOficinaAuEstadoFecIns", query = "SELECT r FROM Rcn r WHERE (r.codOficina =:oficina OR r.codOficina.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByOficinaAuEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcn r WHERE (r.codOficina.codOficina =:oficina OR r.codOficinaAutoriza.codOficina = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcn.findByPdfRegistroDigital", query = "SELECT r FROM Rcn r WHERE r.pdfRegistroDigital = :pdfRegistroDigital"),
    @NamedQuery(name = "Rcn.findByImagenRegistroDigital", query = "SELECT r FROM Rcn r WHERE r.imagenRegistroDigital = :imagenRegistroDigital"),
    @NamedQuery(name = "Rcn.findByUsuarioImagenDigital", query = "SELECT r FROM Rcn r WHERE r.usuarioImagenDigital = :usuarioImagenDigital"),
    @NamedQuery(name = "Rcn.findByFechaHoraFirmaDigital", query = "SELECT r FROM Rcn r WHERE r.fechaHoraFirmaDigital = :fechaHoraFirmaDigital"),
    @NamedQuery(name = "Rcn.findByNumeroPreparacionRegistro", query = "SELECT r FROM Rcn r WHERE r.numeroPreparacionRegistro = :numeroPreparacionRegistro"),
    @NamedQuery(name = "Rcn.findByImagenAntecedentes", query = "SELECT r FROM Rcn r WHERE r.imagenAntecedentes = :imagenAntecedentes"),
    @NamedQuery(name = "Rcn.findByFechaVinculacionAntecedentes", query = "SELECT r FROM Rcn r WHERE r.fechaVinculacionAntecedentes = :fechaVinculacionAntecedentes"),
    @NamedQuery(name = "Rcn.findByUsuarioVinculacionAntecedentes", query = "SELECT r FROM Rcn r WHERE r.usuarioVinculacionAntecedentes = :usuarioVinculacionAntecedentes"),
    @NamedQuery(name = "Rcn.findByFirmaDigitalCH", query = "SELECT r FROM Rcn r WHERE r.codOficina.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) AND r.tipoEventoRCx.codTipoEventoRCx IN (:eventos) AND r.fechaHoraFirmaDigital IS NOT NULL ORDER BY r.codOficina.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByFirmaDigitalF", query = "SELECT r FROM Rcn r WHERE (r.codOficina.codOficina = :codOficina OR r.codOficinaAutoriza.codOficina = :codOficinaAU) AND r.estadoProceso.codEstados IN (:estados) AND r.tipoEventoRCx.codTipoEventoRCx IN (:eventos) AND r.fechaHoraFirmaDigital IS NOT NULL ORDER BY r.codOficina.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByOficinaAuEstadoList", query = "SELECT r FROM Rcn r WHERE r.codOficinaAutoriza.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficinaAutoriza.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByOficinaEstadoList", query = "SELECT r FROM Rcn r WHERE r.codOficina.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficina.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByCapturaHuellaFirmaClinicaHospitales",
            query = "SELECT r FROM Rcn r WHERE r.tipoEventoRCx.codTipoEventoRCx IN(:listaTipoEvento) and r.estadoProceso.codEstados=:estadoProceso and r.codOficina.codOficina=:codOficina ORDER BY r.codOficina,r.fechaInscripcion"),
    @NamedQuery(name = "Rcn.findByCapturaHuellaFirmaFuncionarioRcx",
            query = "SELECT r FROM Rcn r WHERE r.tipoEventoRCx.codTipoEventoRCx IN(:listaTipoEvento) and r.estadoProceso.codEstados=:estadoProceso and (r.codOficina.codOficina=:codOficina or r.codOficinaAutoriza.codOficina=:codigoOficinaAutoriza) ORDER BY r.codOficina,r.fechaInscripcion"),
    
    @NamedQuery(name = "Rcn.findPendienteGed", query = "SELECT r FROM Rcn r WHERE r.fechaHoraFirmaDigital IS NOT NULL and r.imagenRegistroDigital IS NULL"),
    
    @NamedQuery(name = "Rcn.findByUsuarioOficinaEstado", query = "SELECT r FROM Rcn r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.codOficina = :oficina"),
    @NamedQuery(name = "Rcn.findByEstadoEventoTipoOfi", query = "SELECT r FROM Rcn r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficina.tipoOficina.tipoOficina = :tipoOficina"),
    @NamedQuery(name = "Rcn.findByUsuarioEstado", query = "SELECT r FROM Rcn r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso)"), 
    //HU-86 Inicio.
    @NamedQuery(name = "Rcn.findByEstadoEventoOficina", query = "SELECT r FROM Rcn r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficina.codOficina IN (:oficinas)"),
    @NamedQuery(name = "Rcn.findByOficinaUsuarioEstadoEdicionSeriales", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)"),
    @NamedQuery(name = "Rcn.findByOficinaEstadoEdicionSeriales", query = "SELECT r FROM Rcn r WHERE r.codOficina = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)"),
    //HU-86 Fin.
})
public class Rcn implements Serializable, Cloneable {

    private static final long serialVersionUID = 11000003L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRCN")
    private Integer idRCN;

    @Column(name = "serial")
    private String serial;

    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;

    @Column(name = "numeroDocIdentidadInscrito")
    private String numeroDocIdentidadInscrito;

    @Column(name = "primerApellidoInscrito")
    private String primerApellidoInscrito;

    @Column(name = "segundoApellidoInscrito")
    private String segundoApellidoInscrito;

    @Column(name = "primerNombreInscrito")
    private String primerNombreInscrito;

    @Column(name = "segundoNombreInscrito")
    private String segundoNombreInscrito;

    @Column(name = "particulaInscrito")
    private String particulaInscrito;

    @Column(name = "fechaNacimientoInscrito")
    @Temporal(TemporalType.DATE)
    private Date fechaNacimientoInscrito;

    @Column(name = "numDocIdentidadMadre")
    private String numDocIdentidadMadre;

    @Column(name = "primerApellidoMadre")
    private String primerApellidoMadre;

    @Column(name = "segundoApellidoMadre")
    private String segundoApellidoMadre;

    @Column(name = "primerNombreMadre")
    private String primerNombreMadre;

    @Column(name = "segundoNombreMadre")
    private String segundoNombreMadre;

    @Column(name = "particulaMadre")
    private String particulaMadre;

    @Column(name = "numeroDocIdentidadPadre")
    private String numeroDocIdentidadPadre;

    @Column(name = "primerApellidoPadre")
    private String primerApellidoPadre;

    @Column(name = "segundoApellidoPadre")
    private String segundoApellidoPadre;

    @Column(name = "primerNombrePadre")
    private String primerNombrePadre;

    @Column(name = "segundoNombrePadre")
    private String segundoNombrePadre;

    @Column(name = "tipoDeclarante")
    private Character tipoDeclarante;

    @Column(name = "numDocIdentidadDeclarante")
    private String numDocIdentidadDeclarante;

    @Column(name = "primerApellidoDeclarante")
    private String primerApellidoDeclarante;

    @Column(name = "segundoApellidoDeclarante")
    private String segundoApellidoDeclarante;

    @Column(name = "primerNombreDeclarante")
    private String primerNombreDeclarante;

    @Column(name = "segundoNombreDeclarante")
    private String segundoNombreDeclarante;

    @Column(name = "particulaDeclarante")
    private String particulaDeclarante;

    @Column(name = "numDocIdentidadTestigo1")
    private String numDocIdentidadTestigo1;

    @Column(name = "primerApellidoTestigo1")
    private String primerApellidoTestigo1;

    @Column(name = "segundoApellidoTestigo1")
    private String segundoApellidoTestigo1;

    @Column(name = "primerNombreTestigo1")
    private String primerNombreTestigo1;

    @Column(name = "segundoNombreTestigo1")
    private String segundoNombreTestigo1;

    @Column(name = "particulaTestigo1")
    private String particulaTestigo1;

    @Column(name = "numDocIdentidadTestigo2")
    private String numDocIdentidadTestigo2;

    @Column(name = "primerApellidoTestigo2")
    private String primerApellidoTestigo2;

    @Column(name = "segundoApellidoTestigo2")
    private String segundoApellidoTestigo2;

    @Column(name = "primerNombreTestigo2")
    private String primerNombreTestigo2;

    @Column(name = "segundoNombreTestigo2")
    private String segundoNombreTestigo2;

    @Column(name = "particulaTestigo2")
    private String particulaTestigo2;

    @Column(name = "numCertificadoNacidoVivo")
    private String numCertificadoNacidoVivo;

    @Column(name = "reconocimientoPaterno")
    private Character reconocimientoPaterno;

    @Column(name = "funcionarioReconocimiento")
    private String funcionarioReconocimiento;

    @Column(name = "nombreFuncionarioAutoriza")
    private String nombreFuncionarioAutoriza;

    @Column(name = "notas")
    private String notas;

    @Column(name = "notasIRG")
    private String notasIRG;

    @Column(name = "horaNacimientoInscrito")
    @Temporal(TemporalType.TIME)
    private Date horaNacimientoInscrito;

    @Column(name = "inconsistenciaNombresInscrito")
    private Boolean inconsistenciaNombresInscrito;

    @Column(name = "inconsistenciaNombresDenunciante")
    private Boolean inconsistenciaNombresDenunciante;

    @Column(name = "inconsistenciaNombresMadre")
    private Boolean inconsistenciaNombresMadre;

    @Column(name = "inconsistenciaNombresPadre")
    private Boolean inconsistenciaNombresPadre;

    @Column(name = "inconsistenciaNombresTestigo1")
    private Boolean inconsistenciaNombresTestigo1;

    @Column(name = "inconsistenciaNombresTestigo2")
    private Boolean inconsistenciaNombresTestigo2;

    @Column(name = "inconsistenciaSexo")
    private Boolean inconsistenciaSexo;

    @Column(name = "inconsistenciaGrupoSang")
    private Boolean inconsistenciaGrupoSang;

    @Column(name = "inconsistenciaFactorRh")
    private Boolean inconsistenciaFactorRh;

    @Column(name = "inconsistenciaFechaNacimiento")
    private Boolean inconsistenciaFechaNacimiento;

    @Column(name = "inconsistenciaLugarNacimiento")
    private Boolean inconsistenciaLugarNacimiento;

    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "ipUsuario")
    private String ipUsuario;

    @Column(name = "imagen")
    private String imagen;

    @Column(name = "lote")
    private String lote;

    @Column(name = "fechaDigitalizacion")
    @Temporal(TemporalType.DATE)
    private Date fechaDigitalizacion;

    @Column(name = "usuarioImagen")
    private String usuarioImagen;

    @Column(name = "tomo")
    private Integer tomo;

    @Column(name = "folio")
    private Integer folio;

    @Column(name = "otroDocIdentidadInscrito")
    private String otroDocIdentidadInscrito;

    @Column(name = "fechaNacimientoInscritoINV")
    private String fechaNacimientoInscritoINV;

    @Column(name = "fechaInscripcionINV")
    private String fechaInscripcionINV;

    @JoinColumn(name = "tipoFiliacion", referencedColumnName = "codTipoFiliacion")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoFiliacion tipoFiliacion;

    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;

    @JoinColumn(name = "tipoDocAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDocAntecedente tipoDocAntecedente;

    @JoinColumn(name = "tipoDeclaranteJuridico", referencedColumnName = "codTipoDeclaranteJuridico")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDeclaranteJuridico tipoDeclaranteJuridico;

    @JoinColumn(name = "sexo", referencedColumnName = "codSexo")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Sexo sexo;

    @JoinColumn(name = "segundaNacionalidadPadre", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais segundaNacionalidadPadre;

    @JoinColumn(name = "segundaNacionalidadMadre", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais segundaNacionalidadMadre;

    @JoinColumn(name = "segundaNacionalidadInscrito", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais segundaNacionalidadInscrito;

    @JoinColumn(name = "corregNacimientoInscrito", referencedColumnName = "idCorreg")
    @ManyToOne(fetch = FetchType.EAGER)
    private Correg corregNacimientoInscrito;

    @JoinColumn(name = "primeraNacionalidadPadre", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais primeraNacionalidadPadre;

    @JoinColumn(name = "primeraNacionalidadMadre", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais primeraNacionalidadMadre;

    @JoinColumn(name = "estadoProceso", referencedColumnName = "codEstados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Estados estadoProceso;

    @JoinColumn(name = "claseDocIdentidadDeclarante", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadDeclarante;

    @JoinColumn(name = "claseDocIdentidadInscrito", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadInscrito;

    @JoinColumn(name = "claseDocIdentidadMadre", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadMadre;

    @JoinColumn(name = "claseDocIdentidadPadre", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadPadre;

    @JoinColumn(name = "claseDocIdentidadTestigo1", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadTestigo1;

    @JoinColumn(name = "claseDocIdentidadTestigo2", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadTestigo2;

    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficina;

    @JoinColumn(name = "deptoNacimientoInscrito", referencedColumnName = "codDepto")
    @ManyToOne(fetch = FetchType.EAGER)
    private Depto deptoNacimientoInscrito;

    @JoinColumns({
        @JoinColumn(name = "codGrupoSang", referencedColumnName = "grupoSang"),
        @JoinColumn(name = "factorRh", referencedColumnName = "factorRh")})
    @ManyToOne(fetch = FetchType.EAGER)
    private GrupoSang grupoSang;

    @JoinColumn(name = "mpioNacimientoInscrito", referencedColumnName = "codMpio")
    @ManyToOne(fetch = FetchType.EAGER)
    private Mpio mpioNacimientoInscrito;

    @JoinColumn(name = "paisNacimientoInscrito", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais paisNacimientoInscrito;

    @JoinColumn(name = "primeraNacionalidadInscrito", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais primeraNacionalidadInscrito;

    @Column(name = "origenRegistroPost")
    private String origenRegistroPost;

    @Column(name = "camposInconsistencia")
    private String camposInconsistencia;

    @JoinColumn(name = "codOficinaAutoriza", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficinaAutoriza;

    @Column(name = "fechaReporteRecaudos")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaReporteRecaudos;

    @Column(name = "pdfRegistroDigital")
    private String pdfRegistroDigital;

    @Column(name = "imagenRegistroDigital")
    private String imagenRegistroDigital;

    @Column(name = "usuarioImagenDigital")
    private String usuarioImagenDigital;

    @Column(name = "carpetaImagenDigital")
    private String carpetaImagenDigital;

    @Column(name = "fechaHoraFirmaDigital")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraFirmaDigital;

    @Column(name = "numeroPreparacionRegistro")
    private String numeroPreparacionRegistro;

    @Column(name = "observacionFirmaDigital")
    private String observacionFirmaDigital;

    @Column(name = "fechaHoraObservacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraObservacion;

    @Column(name = "imagenAntecedentes")
    private String imagenAntecedentes;

    @Column(name = "fechaVinculacionAntecedentes")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaVinculacionAntecedentes;

    @Column(name = "usuarioVinculacionAntecedentes")
    private String usuarioVinculacionAntecedentes;
    
    @Column(name = "origenAntecedente")
    private Integer origenAntecedente;
    
    @Column(name = "fechaActualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;

    @Column(name = "usuarioActualizacion")
    private String usuarioActualizacion;
    
    @Column(name = "fechaAnulacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAnulacion;

    @Column(name = "usuarioAnulacion")
    private String usuarioAnulacion;
    
    /**
     * Atributo usado en la impresion de borrador para verificar el ata del
     * registro
     *
     */
    @Transient
    private Boolean requireActaComplementaria = Boolean.FALSE;

    /**
     * <p>
     * Inicializa un objeto {@code Rcn} vacio.
     * </p>
     */
    public Rcn() {
    }

    /**
     * <p>
     * Inicializa un objeto {@code Rcn} con el identificardor del registro en la
     * base de datos.
     * </p>
     *
     * @param idRCN identificardor del registro.
     */
    public Rcn(Integer idRCN) {
        this.idRCN = idRCN;
    }

    /**
     * <p>
     * Inicializa un objeto {@code Rcn} a partir de un objeto {@link Rcn}.
     * </p>
     * <p>
     * Copia el valor de cada atributo, a excepción del atributo {@link #idRCN}
     * , del parámetro e inicializa un nuevo objeto con dichos valores.
     * </p>
     *
     * @param rcn objeto usado como base de inicialización.
     */
    public Rcn(Rcn rcn) {
        this.serial = rcn.serial;
        this.fechaInscripcion = rcn.fechaInscripcion;
        this.codOficina = rcn.codOficina;
        this.claseDocIdentidadInscrito = rcn.claseDocIdentidadInscrito;
        this.numeroDocIdentidadInscrito = rcn.numeroDocIdentidadInscrito;
        this.primerApellidoInscrito = rcn.primerApellidoInscrito;
        this.segundoApellidoInscrito = rcn.segundoApellidoInscrito;
        this.primerNombreInscrito = rcn.primerNombreInscrito;
        this.segundoNombreInscrito = rcn.segundoNombreInscrito;
        this.particulaInscrito = rcn.particulaInscrito;
        this.sexo = rcn.sexo;
        this.grupoSang = rcn.grupoSang;
        this.fechaNacimientoInscrito = rcn.fechaNacimientoInscrito;
        this.paisNacimientoInscrito = rcn.paisNacimientoInscrito;
        this.deptoNacimientoInscrito = rcn.deptoNacimientoInscrito;
        this.mpioNacimientoInscrito = rcn.mpioNacimientoInscrito;
        this.corregNacimientoInscrito = rcn.corregNacimientoInscrito;
        this.claseDocIdentidadMadre = rcn.claseDocIdentidadMadre;
        this.numDocIdentidadMadre = rcn.numDocIdentidadMadre;
        this.primerApellidoMadre = rcn.primerApellidoMadre;
        this.segundoApellidoMadre = rcn.segundoApellidoMadre;
        this.primerNombreMadre = rcn.primerNombreMadre;
        this.segundoNombreMadre = rcn.segundoNombreMadre;
        this.particulaMadre = rcn.particulaMadre;
        this.claseDocIdentidadPadre = rcn.claseDocIdentidadPadre;
        this.numeroDocIdentidadPadre = rcn.numeroDocIdentidadPadre;
        this.primerApellidoPadre = rcn.primerApellidoPadre;
        this.segundoApellidoPadre = rcn.segundoApellidoPadre;
        this.primerNombrePadre = rcn.primerNombrePadre;
        this.segundoNombrePadre = rcn.segundoNombrePadre;
        this.tipoDeclarante = rcn.tipoDeclarante;
        this.tipoDeclaranteJuridico = rcn.tipoDeclaranteJuridico;
        this.claseDocIdentidadDeclarante = rcn.claseDocIdentidadDeclarante;
        this.numDocIdentidadDeclarante = rcn.numDocIdentidadDeclarante;
        this.primerApellidoDeclarante = rcn.primerApellidoDeclarante;
        this.segundoApellidoDeclarante = rcn.segundoApellidoDeclarante;
        this.primerNombreDeclarante = rcn.primerNombreDeclarante;
        this.segundoNombreDeclarante = rcn.segundoNombreDeclarante;
        this.particulaDeclarante = rcn.particulaDeclarante;
        this.claseDocIdentidadTestigo1 = rcn.claseDocIdentidadTestigo1;
        this.numDocIdentidadTestigo1 = rcn.numDocIdentidadTestigo1;
        this.primerApellidoTestigo1 = rcn.primerApellidoTestigo1;
        this.segundoApellidoTestigo1 = rcn.segundoApellidoTestigo1;
        this.primerNombreTestigo1 = rcn.primerNombreTestigo1;
        this.segundoNombreTestigo1 = rcn.segundoNombreTestigo1;
        this.particulaTestigo1 = rcn.particulaTestigo1;
        this.claseDocIdentidadTestigo2 = rcn.claseDocIdentidadTestigo2;
        this.numDocIdentidadTestigo2 = rcn.numDocIdentidadTestigo2;
        this.primerApellidoTestigo2 = rcn.primerApellidoTestigo2;
        this.segundoApellidoTestigo2 = rcn.segundoApellidoTestigo2;
        this.primerNombreTestigo2 = rcn.primerNombreTestigo2;
        this.segundoNombreTestigo2 = rcn.segundoNombreTestigo2;
        this.particulaTestigo2 = rcn.particulaTestigo2;
        this.primeraNacionalidadMadre = rcn.primeraNacionalidadMadre;
        this.segundaNacionalidadMadre = rcn.segundaNacionalidadMadre;
        this.primeraNacionalidadPadre = rcn.primeraNacionalidadPadre;
        this.segundaNacionalidadPadre = rcn.segundaNacionalidadPadre;
        this.tipoFiliacion = rcn.tipoFiliacion;
        this.tipoDocAntecedente = rcn.tipoDocAntecedente;
        this.numCertificadoNacidoVivo = rcn.numCertificadoNacidoVivo;
        this.reconocimientoPaterno = rcn.reconocimientoPaterno;
        this.funcionarioReconocimiento = rcn.funcionarioReconocimiento;
        this.nombreFuncionarioAutoriza = rcn.nombreFuncionarioAutoriza;
        this.notas = rcn.notas;
        this.primeraNacionalidadInscrito = rcn.primeraNacionalidadInscrito;
        this.segundaNacionalidadInscrito = rcn.segundaNacionalidadInscrito;
        this.horaNacimientoInscrito = rcn.horaNacimientoInscrito;
        this.tipoEventoRCx = rcn.tipoEventoRCx;
        this.estadoProceso = rcn.estadoProceso;
        this.inconsistenciaNombresInscrito = rcn.inconsistenciaNombresInscrito;
        this.inconsistenciaNombresDenunciante = rcn.inconsistenciaNombresDenunciante;
        this.inconsistenciaNombresMadre = rcn.inconsistenciaNombresMadre;
        this.inconsistenciaNombresPadre = rcn.inconsistenciaNombresPadre;
        this.inconsistenciaNombresTestigo1 = rcn.inconsistenciaNombresTestigo1;
        this.inconsistenciaNombresTestigo2 = rcn.inconsistenciaNombresTestigo2;
        this.inconsistenciaSexo = rcn.inconsistenciaSexo;
        this.inconsistenciaGrupoSang = rcn.inconsistenciaGrupoSang;
        this.inconsistenciaFactorRh = rcn.inconsistenciaFactorRh;
        this.inconsistenciaFechaNacimiento = rcn.inconsistenciaFechaNacimiento;
        this.inconsistenciaLugarNacimiento = rcn.inconsistenciaLugarNacimiento;
        this.fechaYHoraGrabacion = rcn.fechaYHoraGrabacion;
        this.usuario = rcn.usuario;
        this.ipUsuario = rcn.ipUsuario;
        this.codOficinaAutoriza = rcn.codOficinaAutoriza;
    }

    /**
     * <p>
     * Inicializa un objeto {@code Rcn} a partir de un objeto
     * {@link co.gov.rnec.srcw.model.SircRCNNip SircRCNNip}.
     * </p>
     *
     * @param sircRCNNip objeto usado como base de inicialización.
     */
    public Rcn(SircRCNNip sircRCNNip) {
        this.serial = sircRCNNip.getSerial();
        this.fechaInscripcion = sircRCNNip.getFechaInscripcion();
        this.codOficina = sircRCNNip.getCodOficina() != null ? new Oficina(
                sircRCNNip.getCodOficina()) : null;
        this.estadoProceso = sircRCNNip.getEstado() != null ? new Estados(
                sircRCNNip.getEstado()) : null;

        // datos inscrito
        this.claseDocIdentidadInscrito = sircRCNNip.getClaseDoc() != null
                && !sircRCNNip.getClaseDoc().isEmpty() ? new ClaseDoc(
                                sircRCNNip.getClaseDoc()) : null;
        this.numeroDocIdentidadInscrito = sircRCNNip.getNip();
        this.primerApellidoInscrito = sircRCNNip.getApellido1();
        this.segundoApellidoInscrito = sircRCNNip.getApellido2();
        this.primerNombreInscrito = sircRCNNip.getNombre1();
        this.segundoNombreInscrito = sircRCNNip.getNombre2();
        this.sexo = sircRCNNip.getSexo() != null
                && !sircRCNNip.getSexo().isEmpty() ? new Sexo(sircRCNNip
                                .getSexo()) : null;

        this.grupoSang = sircRCNNip.getGrupoSang() != null ? new GrupoSang(
                sircRCNNip.getGrupoSang()) : null;

        this.fechaNacimientoInscrito = sircRCNNip.getFechaNacimiento();
        this.horaNacimientoInscrito = sircRCNNip.getHoraNacimientoInscrito();

        this.primeraNacionalidadInscrito = sircRCNNip
                .getPrimeraNacionalidadInscrito() != null
                && sircRCNNip.getPrimeraNacionalidadInscrito().intValue() != 0 ? new Pais(
                                sircRCNNip.getPrimeraNacionalidadInscrito()) : null;
        this.segundaNacionalidadInscrito = sircRCNNip
                .getSegundaNacionalidadInscrito() != null
                && sircRCNNip.getSegundaNacionalidadInscrito().intValue() != 0 ? new Pais(
                                sircRCNNip.getSegundaNacionalidadInscrito()) : null;

        this.paisNacimientoInscrito = sircRCNNip.getPaisNacimiento() != null
                && sircRCNNip.getPaisNacimiento() != 0 ? new Pais(
                                sircRCNNip.getPaisNacimiento()) : null;
        this.deptoNacimientoInscrito = sircRCNNip.getDeptoNacimiento() != null ? new Depto(
                sircRCNNip.getDeptoNacimiento()) : null;
        this.mpioNacimientoInscrito = sircRCNNip.getMpioNacimiento() != null
                && sircRCNNip.getMpioNacimiento() != 0 ? new Mpio(
                                sircRCNNip.getMpioNacimiento()) : null;

        Correg correg = sircRCNNip.getCorregNacimiento() != null
                && sircRCNNip.getCorregNacimiento() != 0 ? new Correg() : null;

        if (correg != null) {
            correg.setCodCorreg(sircRCNNip.getCorregNacimiento());
            correg.setMpio(sircRCNNip.getMpioNacimiento());
            correg.setDepto(sircRCNNip.getDeptoNacimiento());
        }

        this.corregNacimientoInscrito = correg;

        // declarante
        this.tipoDeclarante = sircRCNNip.getTipoDeclarante() != null
                && !sircRCNNip.getTipoDeclarante().isEmpty() ? sircRCNNip
                        .getTipoDeclarante().charAt(0) : null;
        this.tipoDeclaranteJuridico = sircRCNNip.getTipoDeclaranteJuridico() != null
                && !sircRCNNip.getTipoDeclaranteJuridico().isEmpty() ? new TipoDeclaranteJuridico(
                                sircRCNNip.getTipoDeclaranteJuridico()) : null;
        this.claseDocIdentidadDeclarante = sircRCNNip.getClaseDocDeclarante() != null ? new ClaseDoc(
                sircRCNNip.getClaseDocDeclarante()) : null;
        this.numDocIdentidadDeclarante = sircRCNNip.getNumDocDeclarante();
        this.primerApellidoDeclarante = sircRCNNip
                .getPrimerApellidoDeclarante();
        this.segundoApellidoDeclarante = sircRCNNip
                .getSegundoApellidoDeclarante();
        this.primerNombreDeclarante = sircRCNNip.getPrimerNombreDeclarante();
        this.segundoNombreDeclarante = sircRCNNip.getSegundoNombreDeclarante();

        // madre
        this.claseDocIdentidadMadre = sircRCNNip.getClaseDocMadre() != null
                && !sircRCNNip.getClaseDocMadre().isEmpty() ? new ClaseDoc(
                                sircRCNNip.getClaseDocMadre()) : null;
        this.numDocIdentidadMadre = sircRCNNip.getNumDocMadre();
        this.primerApellidoMadre = sircRCNNip.getPrimerApellidoMadre();
        this.segundoApellidoMadre = sircRCNNip.getSegundoApellidoMadre();
        this.primerNombreMadre = sircRCNNip.getPrimerNombreMadre();
        this.segundoNombreMadre = sircRCNNip.getSegundoNombreMadre();

        this.segundaNacionalidadMadre = sircRCNNip
                .getSegundaNacionalidadMadre() != null
                && sircRCNNip.getSegundaNacionalidadMadre().intValue() != 0 ? new Pais(
                                sircRCNNip.getSegundaNacionalidadMadre()) : null;
        this.primeraNacionalidadMadre = sircRCNNip
                .getPrimeraNacionalidadMadre() != null
                && sircRCNNip.getPrimeraNacionalidadMadre().intValue() != 0 ? new Pais(
                                sircRCNNip.getPrimeraNacionalidadMadre()) : null;

        // padre
        this.claseDocIdentidadPadre = sircRCNNip.getClaseDocPadre() != null
                && !sircRCNNip.getClaseDocPadre().isEmpty() ? new ClaseDoc(
                                sircRCNNip.getClaseDocPadre()) : null;
        this.numeroDocIdentidadPadre = sircRCNNip.getNumDocPadre();
        this.primerApellidoPadre = sircRCNNip.getPrimerApellidoPadre();
        this.segundoApellidoPadre = sircRCNNip.getSegundoApellidoPadre();
        this.primerNombrePadre = sircRCNNip.getPrimerNombrePadre();
        this.segundoNombrePadre = sircRCNNip.getSegundoNombrePadre();

        this.primeraNacionalidadPadre = sircRCNNip
                .getPrimeraNacionalidadPadre() != null
                && sircRCNNip.getPrimeraNacionalidadPadre().intValue() != 0 ? new Pais(
                                sircRCNNip.getPrimeraNacionalidadPadre()) : null;
        this.segundaNacionalidadPadre = sircRCNNip
                .getSegundaNacionalidadPadre() != null
                && sircRCNNip.getSegundaNacionalidadPadre().intValue() != 0 ? new Pais(
                                sircRCNNip.getSegundaNacionalidadPadre()) : null;

        // testigo 1
        this.claseDocIdentidadTestigo1 = sircRCNNip.getClaseDocTestigo1() != null
                && !sircRCNNip.getClaseDocTestigo1().isEmpty() ? new ClaseDoc(
                                sircRCNNip.getClaseDocTestigo1()) : null;
        this.numDocIdentidadTestigo1 = sircRCNNip.getNumDocTestigo1();
        this.primerApellidoTestigo1 = sircRCNNip.getPrimerApellidoTestigo1();
        this.segundoApellidoTestigo1 = sircRCNNip.getSegundoApellidoTestigo1();
        this.primerNombreTestigo1 = sircRCNNip.getPrimerNombreTestigo1();
        this.segundoNombreTestigo1 = sircRCNNip.getSegundoNombreTestigo1();

        // testigo 2
        this.claseDocIdentidadTestigo2 = sircRCNNip.getClaseDocTestigo2() != null
                && !sircRCNNip.getClaseDocTestigo2().isEmpty() ? new ClaseDoc(
                                sircRCNNip.getClaseDocTestigo2()) : null;
        this.numDocIdentidadTestigo2 = sircRCNNip.getNumDocTestigo2();
        this.primerApellidoTestigo2 = sircRCNNip.getPrimerApellidoTestigo2();
        this.segundoApellidoTestigo2 = sircRCNNip.getSegundoApellidoTestigo2();
        this.primerNombreTestigo2 = sircRCNNip.getPrimerNombreTestigo2();
        this.segundoNombreTestigo2 = sircRCNNip.getSegundoNombreTestigo2();

        // datos nacimiento
        this.nombreFuncionarioAutoriza = sircRCNNip
                .getNombreFuncionarioAutoriza();
        this.numCertificadoNacidoVivo = sircRCNNip
                .getNumCertificadoNacidoVivo();
        this.tipoDocAntecedente = sircRCNNip.getTipoDocAntecedente() != null
                && !sircRCNNip.getTipoDocAntecedente().isEmpty() ? new TipoDocAntecedente(
                                sircRCNNip.getTipoDocAntecedente()) : null;
        this.tipoFiliacion = sircRCNNip.getTipoFiliacion() != null
                && !sircRCNNip.getTipoFiliacion().isEmpty() ? new TipoFiliacion(
                                sircRCNNip.getTipoFiliacion().charAt(0)) : null;
        this.notas = sircRCNNip.getNotas();
    }

    /**
     * <p>
     * Inicializa un objeto {@code Rcn} a partir de un objeto
     * {@link co.gov.rnec.srcw.model.SircRCNNuip SircRCNNuip}.
     * </p>
     *
     * @param sircRCNNuip objeto usado como base de inicialización.
     */
    public Rcn(SircRCNNuip sircRCNNuip) {
        this.serial = sircRCNNuip.getSerial();
        this.fechaInscripcion = sircRCNNuip.getFechaInscripcion();
        this.codOficina = sircRCNNuip.getCodOficina() != null ? new Oficina(
                sircRCNNuip.getCodOficina()) : null;
        this.estadoProceso = sircRCNNuip.getEstado() != null ? new Estados(
                sircRCNNuip.getEstado()) : null;

        // datos inscrito
        this.claseDocIdentidadInscrito = sircRCNNuip.getClaseDoc() != null
                && !sircRCNNuip.getClaseDoc().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDoc()) : null;
        this.numeroDocIdentidadInscrito = String.valueOf(sircRCNNuip
                .getNUIPNumerico());
        this.primerApellidoInscrito = sircRCNNuip.getApellido1();
        this.segundoApellidoInscrito = sircRCNNuip.getApellido2();
        this.primerNombreInscrito = sircRCNNuip.getNombre1();
        this.segundoNombreInscrito = sircRCNNuip.getNombre2();
        this.sexo = sircRCNNuip.getSexo() != null && !sircRCNNuip.getSexo().isEmpty() 
                ? new Sexo(sircRCNNuip.getSexo()) 
                : null;

        this.grupoSang = sircRCNNuip.getGrupoSang() != null ? new GrupoSang(
                sircRCNNuip.getGrupoSang()) : null;

        this.fechaNacimientoInscrito = sircRCNNuip.getFechaNacimiento();
        this.horaNacimientoInscrito = sircRCNNuip.getHoraNacimientoInscrito();

        this.primeraNacionalidadInscrito = sircRCNNuip
                .getPrimeraNacionalidadInscrito() != null
                && sircRCNNuip.getPrimeraNacionalidadInscrito().intValue() != 0 ? new Pais(
                                sircRCNNuip.getPrimeraNacionalidadInscrito()) : null;
        this.segundaNacionalidadInscrito = sircRCNNuip
                .getSegundaNacionalidadInscrito() != null
                && sircRCNNuip.getSegundaNacionalidadInscrito().intValue() != 0 ? new Pais(
                                sircRCNNuip.getSegundaNacionalidadInscrito()) : null;

        this.paisNacimientoInscrito = sircRCNNuip.getPaisNacimiento() != null
                && sircRCNNuip.getPaisNacimiento() != 0 ? new Pais(
                                sircRCNNuip.getPaisNacimiento()) : null;
        this.deptoNacimientoInscrito = sircRCNNuip.getDeptoNacimiento() != null ? new Depto(
                sircRCNNuip.getDeptoNacimiento()) : null;
        this.mpioNacimientoInscrito = sircRCNNuip.getMpioNacimiento() != null
                && sircRCNNuip.getMpioNacimiento() != 0 ? new Mpio(
                                sircRCNNuip.getMpioNacimiento()) : null;

        Correg correg = sircRCNNuip.getCorregNacimiento() != null
                && sircRCNNuip.getCorregNacimiento() != 0 ? new Correg() : null;

        if (correg != null) {
            correg.setCodCorreg(sircRCNNuip.getCorregNacimiento());
            correg.setMpio(sircRCNNuip.getMpioNacimiento());
            correg.setDepto(sircRCNNuip.getDeptoNacimiento());
        }

        this.corregNacimientoInscrito = correg;

        // declarante
        this.tipoDeclarante = sircRCNNuip.getTipoDeclarante() != null
                && !sircRCNNuip.getTipoDeclarante().isEmpty() ? sircRCNNuip
                        .getTipoDeclarante().charAt(0) : null;
        this.tipoDeclaranteJuridico = sircRCNNuip.getTipoDeclaranteJuridico() != null
                && !sircRCNNuip.getTipoDeclaranteJuridico().isEmpty() ? new TipoDeclaranteJuridico(
                                sircRCNNuip.getTipoDeclaranteJuridico()) : null;
        this.claseDocIdentidadDeclarante = sircRCNNuip.getClaseDocDeclarante() != null
                && !sircRCNNuip.getClaseDocDeclarante().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDocDeclarante()) : null;
        this.numDocIdentidadDeclarante = sircRCNNuip.getNumDocDeclarante();
        this.primerApellidoDeclarante = sircRCNNuip
                .getPrimerApellidoDeclarante();
        this.segundoApellidoDeclarante = sircRCNNuip
                .getSegundoApellidoDeclarante();
        this.primerNombreDeclarante = sircRCNNuip.getPrimerNombreDeclarante();
        this.segundoNombreDeclarante = sircRCNNuip.getSegundoNombreDeclarante();

        // madre
        this.claseDocIdentidadMadre = sircRCNNuip.getClaseDocMadre() != null
                && !sircRCNNuip.getClaseDocMadre().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDocMadre()) : null;
        this.numDocIdentidadMadre = sircRCNNuip.getNumDocMadre();
        this.primerApellidoMadre = sircRCNNuip.getPrimerApellidoMadre();
        this.segundoApellidoMadre = sircRCNNuip.getSegundoApellidoMadre();
        this.primerNombreMadre = sircRCNNuip.getPrimerNombreMadre();
        this.segundoNombreMadre = sircRCNNuip.getSegundoNombreMadre();

        this.segundaNacionalidadMadre = sircRCNNuip
                .getSegundaNacionalidadMadre() != null
                && sircRCNNuip.getSegundaNacionalidadMadre().intValue() != 0 ? new Pais(
                                sircRCNNuip.getSegundaNacionalidadMadre()) : null;
        this.primeraNacionalidadMadre = sircRCNNuip
                .getPrimeraNacionalidadMadre() != null
                && sircRCNNuip.getPrimeraNacionalidadMadre().intValue() != 0 ? new Pais(
                                sircRCNNuip.getPrimeraNacionalidadMadre()) : null;

        // padre
        this.claseDocIdentidadPadre = sircRCNNuip.getClaseDocPadre() != null
                && !sircRCNNuip.getClaseDocPadre().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDocPadre()) : null;
        this.numeroDocIdentidadPadre = sircRCNNuip.getNumDocPadre();
        this.primerApellidoPadre = sircRCNNuip.getPrimerApellidoPadre();
        this.segundoApellidoPadre = sircRCNNuip.getSegundoApellidoPadre();
        this.primerNombrePadre = sircRCNNuip.getPrimerNombrePadre();
        this.segundoNombrePadre = sircRCNNuip.getSegundoNombrePadre();

        this.primeraNacionalidadPadre = sircRCNNuip
                .getPrimeraNacionalidadPadre() != null
                && sircRCNNuip.getPrimeraNacionalidadPadre().intValue() != 0 ? new Pais(
                                sircRCNNuip.getPrimeraNacionalidadPadre()) : null;
        this.segundaNacionalidadPadre = sircRCNNuip
                .getSegundaNacionalidadPadre() != null
                && sircRCNNuip.getSegundaNacionalidadPadre().intValue() != 0 ? new Pais(
                                sircRCNNuip.getSegundaNacionalidadPadre()) : null;

        // testigo 1
        this.claseDocIdentidadTestigo1 = sircRCNNuip.getClaseDocTestigo1() != null
                && !sircRCNNuip.getClaseDocTestigo1().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDocTestigo1()) : null;
        this.numDocIdentidadTestigo1 = sircRCNNuip.getNumDocTestigo1();
        this.primerApellidoTestigo1 = sircRCNNuip.getPrimerApellidoTestigo1();
        this.segundoApellidoTestigo1 = sircRCNNuip.getSegundoApellidoTestigo1();
        this.primerNombreTestigo1 = sircRCNNuip.getPrimerNombreTestigo1();
        this.segundoNombreTestigo1 = sircRCNNuip.getSegundoNombreTestigo1();

        this.claseDocIdentidadTestigo2 = sircRCNNuip.getClaseDocTestigo2() != null
                && !sircRCNNuip.getClaseDocTestigo2().isEmpty() ? new ClaseDoc(
                                sircRCNNuip.getClaseDocTestigo2()) : null;
        this.numDocIdentidadTestigo2 = sircRCNNuip.getNumDocTestigo2();
        this.primerApellidoTestigo2 = sircRCNNuip.getPrimerApellidoTestigo2();
        this.segundoApellidoTestigo2 = sircRCNNuip.getSegundoApellidoTestigo2();
        this.primerNombreTestigo2 = sircRCNNuip.getPrimerNombreTestigo2();
        this.segundoNombreTestigo2 = sircRCNNuip.getSegundoNombreTestigo2();

        // datos nacimiento
        this.nombreFuncionarioAutoriza = sircRCNNuip
                .getNombreFuncionarioAutoriza();
        this.numCertificadoNacidoVivo = sircRCNNuip
                .getNumCertificadoNacidoVivo();
        this.tipoDocAntecedente = sircRCNNuip.getTipoDocAntecedente() != null
                && !sircRCNNuip.getTipoDocAntecedente().isEmpty() ? new TipoDocAntecedente(
                                sircRCNNuip.getTipoDocAntecedente()) : null;
        this.tipoFiliacion = sircRCNNuip.getTipoFiliacion() != null
                && !sircRCNNuip.getTipoFiliacion().isEmpty() ? new TipoFiliacion(
                                sircRCNNuip.getTipoFiliacion().charAt(0)) : null;
        this.notas = sircRCNNuip.getNotas();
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

    public String getNumeroDocIdentidadInscrito() {
        return numeroDocIdentidadInscrito;
    }

    public void setNumeroDocIdentidadInscrito(String numeroDocIdentidadInscrito) {
        this.numeroDocIdentidadInscrito = numeroDocIdentidadInscrito;
    }

    public String getPrimerApellidoInscrito() {
        return primerApellidoInscrito;
    }

    public void setPrimerApellidoInscrito(String primerApellidoInscrito) {
        this.primerApellidoInscrito = primerApellidoInscrito;
    }

    public String getSegundoApellidoInscrito() {
        return segundoApellidoInscrito;
    }

    public void setSegundoApellidoInscrito(String segundoApellidoInscrito) {
        this.segundoApellidoInscrito = segundoApellidoInscrito;
    }

    public String getPrimerNombreInscrito() {
        return primerNombreInscrito;
    }

    public void setPrimerNombreInscrito(String primerNombreInscrito) {
        this.primerNombreInscrito = primerNombreInscrito;
    }

    public String getSegundoNombreInscrito() {
        return segundoNombreInscrito;
    }

    public void setSegundoNombreInscrito(String segundoNombreInscrito) {
        this.segundoNombreInscrito = segundoNombreInscrito;
    }

    public String getParticulaInscrito() {
        return particulaInscrito;
    }

    public void setParticulaInscrito(String particulaInscrito) {
        this.particulaInscrito = particulaInscrito;
    }

    public Date getFechaNacimientoInscrito() {
        return fechaNacimientoInscrito;
    }

    public void setFechaNacimientoInscrito(Date fechaNacimientoInscrito) {
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
    }

    public String getNumDocIdentidadMadre() {
        return numDocIdentidadMadre;
    }

    public void setNumDocIdentidadMadre(String numDocIdentidadMadre) {
        this.numDocIdentidadMadre = numDocIdentidadMadre;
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

    public void setPrimerNombreMadre(String primeNombreMadre) {
        this.primerNombreMadre = primeNombreMadre;
    }

    public String getSegundoNombreMadre() {
        return segundoNombreMadre;
    }

    public void setSegundoNombreMadre(String segundoNombreMadre) {
        this.segundoNombreMadre = segundoNombreMadre;
    }

    public String getParticulaMadre() {
        return particulaMadre;
    }

    public void setParticulaMadre(String particulaMadre) {
        this.particulaMadre = particulaMadre;
    }

    public String getNumeroDocIdentidadPadre() {
        return numeroDocIdentidadPadre;
    }

    public void setNumeroDocIdentidadPadre(String numeroDocIdentidadPadre) {
        this.numeroDocIdentidadPadre = numeroDocIdentidadPadre;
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

    public Character getTipoDeclarante() {
        return tipoDeclarante;
    }

    /**
     * <p>
     * Indica si el registro tiene como declarante a una persona jurídica o
     * natural.
     * </p>
     *
     * @return {@code true} si el tipo de declarante es jurídico (J),
     * {@code false} en caso contrario.
     */
    public boolean tipoDeclaranteJuridico() {
        return tipoDeclarante != null && tipoDeclarante == 'J' ? true : false;
    }

    public void setTipoDeclarante(Character tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

    public String getNumDocIdentidadDeclarante() {
        return numDocIdentidadDeclarante;
    }

    public void setNumDocIdentidadDeclarante(String numDocIdentidadDeclarante) {
        this.numDocIdentidadDeclarante = numDocIdentidadDeclarante;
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

    public String getParticulaDeclarante() {
        return particulaDeclarante;
    }

    public void setParticulaDeclarante(String particulaDeclarante) {
        this.particulaDeclarante = particulaDeclarante;
    }

    public String getNumDocIdentidadTestigo1() {
        return numDocIdentidadTestigo1;
    }

    public void setNumDocIdentidadTestigo1(String numDocIdentidadTestigo1) {
        this.numDocIdentidadTestigo1 = numDocIdentidadTestigo1;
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

    public String getParticulaTestigo1() {
        return particulaTestigo1;
    }

    public void setParticulaTestigo1(String particulaTestigo1) {
        this.particulaTestigo1 = particulaTestigo1;
    }

    public String getNumDocIdentidadTestigo2() {
        return numDocIdentidadTestigo2;
    }

    public void setNumDocIdentidadTestigo2(String numDocIdentidadTestigo2) {
        this.numDocIdentidadTestigo2 = numDocIdentidadTestigo2;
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

    public String getParticulaTestigo2() {
        return particulaTestigo2;
    }

    public void setParticulaTestigo2(String particulaTestigo2) {
        this.particulaTestigo2 = particulaTestigo2;
    }

    public String getNumCertificadoNacidoVivo() {
        return numCertificadoNacidoVivo;
    }

    public void setNumCertificadoNacidoVivo(String numCertificadoNacidoVivo) {
        this.numCertificadoNacidoVivo = numCertificadoNacidoVivo;
    }

    /**
     * <p>
     * Retorna el valor del atributo de reconicimiento paterno.
     * </p>
     *
     * @return {@link #reconocimientoPaterno}.
     */
    public Character getReconocimientoPaterno() {
        return reconocimientoPaterno;
    }

    /**
     * <p>
     * Indica si el registro tiene o no reconicimiento paterno.
     * </p>
     *
     * @return {@code true} si el registro tiene reconocimiento paterno,
     * {@code false} en caso contrario.
     */
    public boolean tieneReconocimientoPaterno() {
        return reconocimientoPaterno != null && reconocimientoPaterno == '1' ? true
                : false;
    }

    public void setReconocimientoPaterno(Character reconocimientoPaterno) {
        this.reconocimientoPaterno = reconocimientoPaterno;
    }

    public String getFuncionarioReconocimiento() {
        return funcionarioReconocimiento;
    }

    public void setFuncionarioReconocimiento(String funcionarioReconocimiento) {
        this.funcionarioReconocimiento = funcionarioReconocimiento;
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

    public String getNotasIRG() {
        return notasIRG;
    }

    public void setNotasIRG(String notasIRG) {
        this.notasIRG = notasIRG;
    }

    public Date getHoraNacimientoInscrito() {
        return horaNacimientoInscrito;
    }

    public void setHoraNacimientoInscrito(Date horaNacimientoInscrito) {
        this.horaNacimientoInscrito = horaNacimientoInscrito;
    }

    public Boolean getInconsistenciaNombresInscrito() {
        return inconsistenciaNombresInscrito;
    }

    public void setInconsistenciaNombresInscrito(
            Boolean inconsistenciaNombresInscrito) {
        this.inconsistenciaNombresInscrito = inconsistenciaNombresInscrito;
    }

    public Boolean getInconsistenciaNombresDenunciante() {
        return inconsistenciaNombresDenunciante;
    }

    public void setInconsistenciaNombresDenunciante(
            Boolean inconsistenciaNombresDenunciante) {
        this.inconsistenciaNombresDenunciante = inconsistenciaNombresDenunciante;
    }

    public Boolean getInconsistenciaNombresMadre() {
        return inconsistenciaNombresMadre;
    }

    public void setInconsistenciaNombresMadre(Boolean inconsistenciaNombresMadre) {
        this.inconsistenciaNombresMadre = inconsistenciaNombresMadre;
    }

    public Boolean getInconsistenciaNombresPadre() {
        return inconsistenciaNombresPadre;
    }

    public void setInconsistenciaNombresPadre(Boolean inconsistenciaNombresPadre) {
        this.inconsistenciaNombresPadre = inconsistenciaNombresPadre;
    }

    public Boolean getInconsistenciaNombresTestigo1() {
        return inconsistenciaNombresTestigo1;
    }

    public void setInconsistenciaNombresTestigo1(
            Boolean inconsistenciaNombresTestigo1) {
        this.inconsistenciaNombresTestigo1 = inconsistenciaNombresTestigo1;
    }

    public Boolean getInconsistenciaNombresTestigo2() {
        return inconsistenciaNombresTestigo2;
    }

    public void setInconsistenciaNombresTestigo2(
            Boolean inconsistenciaNombresTestigo2) {
        this.inconsistenciaNombresTestigo2 = inconsistenciaNombresTestigo2;
    }

    public Boolean getInconsistenciaSexo() {
        return inconsistenciaSexo;
    }

    public void setInconsistenciaSexo(Boolean inconsistenciaSexo) {
        this.inconsistenciaSexo = inconsistenciaSexo;
    }

    public Boolean getInconsistenciaGrupoSang() {
        return inconsistenciaGrupoSang;
    }

    public void setInconsistenciaGrupoSang(Boolean inconsistenciaGrupoSang) {
        this.inconsistenciaGrupoSang = inconsistenciaGrupoSang;
    }

    public Boolean getInconsistenciaFactorRh() {
        return inconsistenciaFactorRh;
    }

    public void setInconsistenciaFactorRh(Boolean inconsistenciaFactorRh) {
        this.inconsistenciaFactorRh = inconsistenciaFactorRh;
    }

    public Boolean getInconsistenciaFechaNacimiento() {
        return inconsistenciaFechaNacimiento;
    }

    public void setInconsistenciaFechaNacimiento(
            Boolean inconsistenciaFechaNacimiento) {
        this.inconsistenciaFechaNacimiento = inconsistenciaFechaNacimiento;
    }

    public Boolean getInconsistenciaLugarNacimiento() {
        return inconsistenciaLugarNacimiento;
    }

    public void setInconsistenciaLugarNacimiento(
            Boolean inconsistenciaLugarNacimiento) {
        this.inconsistenciaLugarNacimiento = inconsistenciaLugarNacimiento;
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

    public Integer getIdRCN() {
        return idRCN;
    }

    public void setIdRCN(Integer idRCN) {
        this.idRCN = idRCN;
    }

    public TipoFiliacion getTipoFiliacion() {
        return tipoFiliacion;
    }

    public void setTipoFiliacion(TipoFiliacion tipoFiliacion) {
        this.tipoFiliacion = tipoFiliacion;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public TipoDocAntecedente getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    /**
     * <p>
     * Retorna el tipo de declarante jurídico asociado al registro.
     * </p>
     *
     * @return {@link #tipoDeclaranteJuridico}.
     */
    public TipoDeclaranteJuridico getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(
            TipoDeclaranteJuridico tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Pais getSegundaNacionalidadPadre() {
        return segundaNacionalidadPadre;
    }

    public void setSegundaNacionalidadPadre(Pais segundaNacionalidadPadre) {
        this.segundaNacionalidadPadre = segundaNacionalidadPadre;
    }

    public Pais getSegundaNacionalidadMadre() {
        return segundaNacionalidadMadre;
    }

    public void setSegundaNacionalidadMadre(Pais segundaNacionalidadMadre) {
        this.segundaNacionalidadMadre = segundaNacionalidadMadre;
    }

    public Pais getSegundaNacionalidadInscrito() {
        return segundaNacionalidadInscrito;
    }

    public void setSegundaNacionalidadInscrito(Pais segundaNacionalidadInscrito) {
        this.segundaNacionalidadInscrito = segundaNacionalidadInscrito;
    }

    public Correg getCorregNacimientoInscrito() {
        return corregNacimientoInscrito;
    }

    public void setCorregNacimientoInscrito(Correg corregNacimientoInscrito) {
        this.corregNacimientoInscrito = corregNacimientoInscrito;
    }

    public Pais getPrimeraNacionalidadPadre() {
        return primeraNacionalidadPadre;
    }

    public void setPrimeraNacionalidadPadre(Pais primeraNacionalidadPadre) {
        this.primeraNacionalidadPadre = primeraNacionalidadPadre;
    }

    public Pais getPrimeraNacionalidadMadre() {
        return primeraNacionalidadMadre;
    }

    public void setPrimeraNacionalidadMadre(Pais primeraNacionalidadMadre) {
        this.primeraNacionalidadMadre = primeraNacionalidadMadre;
    }

    public Estados getEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(Estados estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public ClaseDoc getClaseDocIdentidadDeclarante() {
        return claseDocIdentidadDeclarante;
    }

    public void setClaseDocIdentidadDeclarante(
            ClaseDoc claseDocIdentidadDeclarante) {
        this.claseDocIdentidadDeclarante = claseDocIdentidadDeclarante;
    }

    public ClaseDoc getClaseDocIdentidadInscrito() {
        return claseDocIdentidadInscrito;
    }

    public void setClaseDocIdentidadInscrito(ClaseDoc claseDocIdentidadInscrito) {
        this.claseDocIdentidadInscrito = claseDocIdentidadInscrito;
    }

    public ClaseDoc getClaseDocIdentidadMadre() {
        return claseDocIdentidadMadre;
    }

    public void setClaseDocIdentidadMadre(ClaseDoc claseDocIdentidadMadre) {
        this.claseDocIdentidadMadre = claseDocIdentidadMadre;
    }

    public ClaseDoc getClaseDocIdentidadPadre() {
        return claseDocIdentidadPadre;
    }

    public void setClaseDocIdentidadPadre(ClaseDoc claseDocIdentidadPadre) {
        this.claseDocIdentidadPadre = claseDocIdentidadPadre;
    }

    public ClaseDoc getClaseDocIdentidadTestigo1() {
        return claseDocIdentidadTestigo1;
    }

    public void setClaseDocIdentidadTestigo1(ClaseDoc claseDocIdentidadTestigo1) {
        this.claseDocIdentidadTestigo1 = claseDocIdentidadTestigo1;
    }

    public ClaseDoc getClaseDocIdentidadTestigo2() {
        return claseDocIdentidadTestigo2;
    }

    public void setClaseDocIdentidadTestigo2(ClaseDoc claseDocIdentidadTestigo2) {
        this.claseDocIdentidadTestigo2 = claseDocIdentidadTestigo2;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public Depto getDeptoNacimientoInscrito() {
        return deptoNacimientoInscrito;
    }

    public void setDeptoNacimientoInscrito(Depto deptoNacimientoInscrito) {
        this.deptoNacimientoInscrito = deptoNacimientoInscrito;
    }

    public GrupoSang getGrupoSang() {
        return grupoSang;
    }

    public void setGrupoSang(GrupoSang grupoSang) {
        this.grupoSang = grupoSang;
    }

    public Mpio getMpioNacimientoInscrito() {
        return mpioNacimientoInscrito;
    }

    public void setMpioNacimientoInscrito(Mpio mpioNacimientoInscrito) {
        this.mpioNacimientoInscrito = mpioNacimientoInscrito;
    }

    public Pais getPaisNacimientoInscrito() {
        return paisNacimientoInscrito;
    }

    public void setPaisNacimientoInscrito(Pais paisNacimientoInscrito) {
        this.paisNacimientoInscrito = paisNacimientoInscrito;
    }

    public Pais getPrimeraNacionalidadInscrito() {
        return primeraNacionalidadInscrito;
    }

    public void setPrimeraNacionalidadInscrito(Pais primeraNacionalidadInscrito) {
        this.primeraNacionalidadInscrito = primeraNacionalidadInscrito;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public Date getFechaDigitalizacion() {
        return fechaDigitalizacion;
    }

    public void setFechaDigitalizacion(Date fechaDigitalizacion) {
        this.fechaDigitalizacion = fechaDigitalizacion;
    }

    public String getUsuarioImagen() {
        return usuarioImagen;
    }

    public void setUsuarioImagen(String usuarioImagen) {
        this.usuarioImagen = usuarioImagen;
    }

    public Integer getTomo() {
        return tomo;
    }

    public void setTomo(Integer tomo) {
        this.tomo = tomo;
    }

    public Integer getFolio() {
        return folio;
    }

    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    public String getOtroDocIdentidadInscrito() {
        return otroDocIdentidadInscrito;
    }

    public void setOtroDocIdentidadInscrito(String otroDocIdentidadInscrito) {
        this.otroDocIdentidadInscrito = otroDocIdentidadInscrito;
    }

    public String getFechaNacimientoInscritoINV() {
        return fechaNacimientoInscritoINV;
    }

    public void setFechaNacimientoInscritoINV(String fechaNacimientoInscritoINV) {
        this.fechaNacimientoInscritoINV = fechaNacimientoInscritoINV;
    }

    public String getFechaInscripcionINV() {
        return fechaInscripcionINV;
    }

    public void setFechaInscripcionINV(String fechaInscripcionINV) {
        this.fechaInscripcionINV = fechaInscripcionINV;
    }

    public String getCamposInconsistencia() {
        return camposInconsistencia;
    }

    public void setCamposInconsistencia(String camposInconsistencia) {
        this.camposInconsistencia = camposInconsistencia;
    }

    public String getOrigenRegistroPost() {
        return origenRegistroPost;
    }

    public void setOrigenRegistroPost(String origenRegistroPost) {
        this.origenRegistroPost = origenRegistroPost;
    }

    public Oficina getCodOficinaAutoriza() {
        return codOficinaAutoriza;
    }

    public void setCodOficinaAutoriza(Oficina codOficinaAutoriza) {
        this.codOficinaAutoriza = codOficinaAutoriza;
    }

    public Date getFechaReporteRecaudos() {
        return fechaReporteRecaudos;
    }

    public void setFechaReporteRecaudos(Date fechaReporteRecaudos) {
        this.fechaReporteRecaudos = fechaReporteRecaudos;
    }

    public String getPdfRegistroDigital() {
        return pdfRegistroDigital;
    }

    public void setPdfRegistroDigital(String pdfRegistroDigital) {
        this.pdfRegistroDigital = pdfRegistroDigital;
    }

    public String getImagenRegistroDigital() {
        return imagenRegistroDigital;
    }

    public void setImagenRegistroDigital(String imagenRegistroDigital) {
        this.imagenRegistroDigital = imagenRegistroDigital;
    }

    public String getUsuarioImagenDigital() {
        return usuarioImagenDigital;
    }

    public void setUsuarioImagenDigital(String usuarioImagenDigital) {
        this.usuarioImagenDigital = usuarioImagenDigital;
    }

    public String getCarpetaImagenDigital() {
        return carpetaImagenDigital;
    }

    public void setCarpetaImagenDigital(String carpetaImagenDigital) {
        this.carpetaImagenDigital = carpetaImagenDigital;
    }

    public Date getFechaHoraFirmaDigital() {
        return fechaHoraFirmaDigital;
    }

    public void setFechaHoraFirmaDigital(Date fechaHoraFirmaDigital) {
        this.fechaHoraFirmaDigital = fechaHoraFirmaDigital;
    }

    public String getNumeroPreparacionRegistro() {
        return numeroPreparacionRegistro;
    }

    public void setNumeroPreparacionRegistro(String numeroPreparacionRegistro) {
        this.numeroPreparacionRegistro = numeroPreparacionRegistro;
    }

    public String getObservacionFirmaDigital() {
        return observacionFirmaDigital;
    }

    public void setObservacionFirmaDigital(String observacionFirmaDigital) {
        this.observacionFirmaDigital = observacionFirmaDigital;
    }

    public Date getFechaHoraObservacion() {
        return fechaHoraObservacion;
    }

    public void setFechaHoraObservacion(Date fechaHoraObservacion) {
        this.fechaHoraObservacion = fechaHoraObservacion;
    }

    public String getImagenAntecedentes() {
        return imagenAntecedentes;
    }

    public void setImagenAntecedentes(String imagenAntecedentes) {
        this.imagenAntecedentes = imagenAntecedentes;
    }

    public Date getFechaVinculacionAntecedentes() {
        return fechaVinculacionAntecedentes;
    }

    public void setFechaVinculacionAntecedentes(Date fechaVinculacionAntecedentes) {
        this.fechaVinculacionAntecedentes = fechaVinculacionAntecedentes;
    }

    public String getUsuarioVinculacionAntecedentes() {
        return usuarioVinculacionAntecedentes;
    }

    public void setUsuarioVinculacionAntecedentes(String usuarioVinculacionAntecedentes) {
        this.usuarioVinculacionAntecedentes = usuarioVinculacionAntecedentes;
    }

    public Integer getOrigenAntecedente() {
        return origenAntecedente;
    }

    public void setOrigenAntecedente(Integer origenAntecedente) {
        this.origenAntecedente = origenAntecedente;
    }

    public Boolean getRequireActaComplementaria() {
        return requireActaComplementaria;
    }

    public void setRequireActaComplementaria(Boolean requireActaComplementaria) {
        this.requireActaComplementaria = requireActaComplementaria;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getUsuarioActualizacion() {
        return usuarioActualizacion;
    }

    public void setUsuarioActualizacion(String usuarioActualizacion) {
        this.usuarioActualizacion = usuarioActualizacion;
    }

    public Date getFechaAnulacion() {
        return fechaAnulacion;
    }

    public void setFechaAnulacion(Date fechaAnulacion) {
        this.fechaAnulacion = fechaAnulacion;
    }

    public String getUsuarioAnulacion() {
        return usuarioAnulacion;
    }

    public void setUsuarioAnulacion(String usuarioAnulacion) {
        this.usuarioAnulacion = usuarioAnulacion;
    }

    
    
    /**
     * <p>
     * Retorna el nombre completo del inscrito con la estructura:
     * </p>
     * <p>
     * primerNombre + segundoNombre + primerApellido + segundoApellido.
     * </p>
     *
     * @return nombre completo del inscrito.
     */
    public String getNombreCompletoInscrito() {
        return this.primerNombreInscrito
                + (this.segundoNombreInscrito != null ? " " + this.segundoNombreInscrito : "")
                + " " + this.primerApellidoInscrito
                + (this.segundoApellidoInscrito != null ? " " + this.segundoApellidoInscrito : "");
    }

    @Override
    public Rcn clone() {
        Object obj = null;
        try {
            obj = super.clone();
        } catch (CloneNotSupportedException ex) {
            System.out.println(" no se puede duplicar");
        }
        return (Rcn) obj;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRCN != null ? idRCN.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are
        // not set
        if (!(object instanceof Rcn)) {
            return false;
        }
        Rcn other = (Rcn) object;
        if ((this.idRCN == null && other.idRCN != null)
                || (this.idRCN != null && !this.idRCN.equals(other.idRCN))) {
            return false;
        }
        return true;
    }

    /**
     * <p>
     * Compara si el serial y la fecha de inscripción de este objeto es igual al
     * serial y fecha de inscripción del otro objeto.
     * </p>
     *
     * @param object objeto a comparar.
     * @return <code>true</code> si dos datos son iguales, <code>false</code> en
     * caso contrario.
     */
    public boolean igualSerialFechaInscripcion(Object object) {
        if (!(object instanceof Rcn)) {
            return false;
        }
        Rcn other = (Rcn) object;
        if ((this.getSerial() == null && other.getSerial() != null)
                || (this.getSerial() != null && !this.getSerial().equals(
                        other.getSerial()))) {
            return false;
        } else if ((this.getFechaInscripcion() == null && other
                .getFechaInscripcion() != null)
                || (this.getFechaInscripcion() != null && !this
                .getFechaInscripcion().equals(
                        other.getFechaInscripcion()))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Rcn{" + "idRCN=" + idRCN + ", serial=" + serial + ", fechaInscripcion=" + fechaInscripcion + ", numeroDocIdentidadInscrito=" + numeroDocIdentidadInscrito + ", primerApellidoInscrito=" + primerApellidoInscrito + ", segundoApellidoInscrito=" + segundoApellidoInscrito + ", primerNombreInscrito=" + primerNombreInscrito + ", segundoNombreInscrito=" + segundoNombreInscrito + ", particulaInscrito=" + particulaInscrito + ", fechaNacimientoInscrito=" + fechaNacimientoInscrito + ", numDocIdentidadMadre=" + numDocIdentidadMadre + ", primerApellidoMadre=" + primerApellidoMadre + ", segundoApellidoMadre=" + segundoApellidoMadre + ", primerNombreMadre=" + primerNombreMadre + ", segundoNombreMadre=" + segundoNombreMadre + ", particulaMadre=" + particulaMadre + ", numeroDocIdentidadPadre=" + numeroDocIdentidadPadre + ", primerApellidoPadre=" + primerApellidoPadre + ", segundoApellidoPadre=" + segundoApellidoPadre + ", primerNombrePadre=" + primerNombrePadre + ", segundoNombrePadre=" + segundoNombrePadre + ", tipoDeclarante=" + tipoDeclarante + ", numDocIdentidadDeclarante=" + numDocIdentidadDeclarante + ", primerApellidoDeclarante=" + primerApellidoDeclarante + ", segundoApellidoDeclarante=" + segundoApellidoDeclarante + ", primerNombreDeclarante=" + primerNombreDeclarante + ", segundoNombreDeclarante=" + segundoNombreDeclarante + ", particulaDeclarante=" + particulaDeclarante + ", numDocIdentidadTestigo1=" + numDocIdentidadTestigo1 + ", primerApellidoTestigo1=" + primerApellidoTestigo1 + ", segundoApellidoTestigo1=" + segundoApellidoTestigo1 + ", primerNombreTestigo1=" + primerNombreTestigo1 + ", segundoNombreTestigo1=" + segundoNombreTestigo1 + ", particulaTestigo1=" + particulaTestigo1 + ", numDocIdentidadTestigo2=" + numDocIdentidadTestigo2 + ", primerApellidoTestigo2=" + primerApellidoTestigo2 + ", segundoApellidoTestigo2=" + segundoApellidoTestigo2 + ", primerNombreTestigo2=" + primerNombreTestigo2 + ", segundoNombreTestigo2=" + segundoNombreTestigo2 + ", particulaTestigo2=" + particulaTestigo2 + ", numCertificadoNacidoVivo=" + numCertificadoNacidoVivo + ", reconocimientoPaterno=" + reconocimientoPaterno + ", funcionarioReconocimiento=" + funcionarioReconocimiento + ", nombreFuncionarioAutoriza=" + nombreFuncionarioAutoriza + ", notas=" + notas + ", notasIRG=" + notasIRG + ", horaNacimientoInscrito=" + horaNacimientoInscrito + ", inconsistenciaNombresInscrito=" + inconsistenciaNombresInscrito + ", inconsistenciaNombresDenunciante=" + inconsistenciaNombresDenunciante + ", inconsistenciaNombresMadre=" + inconsistenciaNombresMadre + ", inconsistenciaNombresPadre=" + inconsistenciaNombresPadre + ", inconsistenciaNombresTestigo1=" + inconsistenciaNombresTestigo1 + ", inconsistenciaNombresTestigo2=" + inconsistenciaNombresTestigo2 + ", inconsistenciaSexo=" + inconsistenciaSexo + ", inconsistenciaGrupoSang=" + inconsistenciaGrupoSang + ", inconsistenciaFactorRh=" + inconsistenciaFactorRh + ", inconsistenciaFechaNacimiento=" + inconsistenciaFechaNacimiento + ", inconsistenciaLugarNacimiento=" + inconsistenciaLugarNacimiento + ", fechaYHoraGrabacion=" + fechaYHoraGrabacion + ", usuario=" + usuario + ", ipUsuario=" + ipUsuario + ", imagen=" + imagen + ", lote=" + lote + ", fechaDigitalizacion=" + fechaDigitalizacion + ", usuarioImagen=" + usuarioImagen + ", tomo=" + tomo + ", folio=" + folio + ", otroDocIdentidadInscrito=" + otroDocIdentidadInscrito + ", fechaNacimientoInscritoINV=" + fechaNacimientoInscritoINV + ", fechaInscripcionINV=" + fechaInscripcionINV + ", tipoFiliacion=" + tipoFiliacion + ", tipoEventoRCx=" + tipoEventoRCx + ", tipoDocAntecedente=" + tipoDocAntecedente + ", tipoDeclaranteJuridico=" + tipoDeclaranteJuridico + ", sexo=" + sexo + ", segundaNacionalidadPadre=" + segundaNacionalidadPadre + ", segundaNacionalidadMadre=" + segundaNacionalidadMadre + ", segundaNacionalidadInscrito=" + segundaNacionalidadInscrito + ", corregNacimientoInscrito=" + corregNacimientoInscrito + ", primeraNacionalidadPadre=" + primeraNacionalidadPadre + ", primeraNacionalidadMadre=" + primeraNacionalidadMadre + ", estadoProceso=" + estadoProceso + ", claseDocIdentidadDeclarante=" + claseDocIdentidadDeclarante + ", claseDocIdentidadInscrito=" + claseDocIdentidadInscrito + ", claseDocIdentidadMadre=" + claseDocIdentidadMadre + ", claseDocIdentidadPadre=" + claseDocIdentidadPadre + ", claseDocIdentidadTestigo1=" + claseDocIdentidadTestigo1 + ", claseDocIdentidadTestigo2=" + claseDocIdentidadTestigo2 + ", codOficina=" + codOficina + ", deptoNacimientoInscrito=" + deptoNacimientoInscrito + ", grupoSang=" + grupoSang + ", mpioNacimientoInscrito=" + mpioNacimientoInscrito + ", paisNacimientoInscrito=" + paisNacimientoInscrito + ", primeraNacionalidadInscrito=" + primeraNacionalidadInscrito + ", origenRegistroPost=" + origenRegistroPost + ", camposInconsistencia=" + camposInconsistencia + ", codOficinaAutoriza=" + codOficinaAutoriza + ", fechaReporteRecaudos=" + fechaReporteRecaudos + ", pdfRegistroDigital=" + pdfRegistroDigital + ", imagenRegistroDigital=" + imagenRegistroDigital + ", usuarioImagenDigital=" + usuarioImagenDigital + ", carpetaImagenDigital=" + carpetaImagenDigital + ", fechaHoraFirmaDigital=" + fechaHoraFirmaDigital + ", numeroPreparacionRegistro=" + numeroPreparacionRegistro + ", observacionFirmaDigital=" + observacionFirmaDigital + ", fechaHoraObservacion=" + fechaHoraObservacion + ", imagenAntecedentes=" + imagenAntecedentes + ", fechaVinculacionAntecedentes=" + fechaVinculacionAntecedentes + ", usuarioVinculacionAntecedentes=" + usuarioVinculacionAntecedentes + ", fechaActualizacion=" + fechaActualizacion + ", usuarioActualizacion=" + usuarioActualizacion + ", fechaAnulacion=" + fechaAnulacion + ", usuarioAnulacion=" + usuarioAnulacion + ", requireActaComplementaria=" + requireActaComplementaria + '}';
    }
}
