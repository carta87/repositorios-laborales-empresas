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
@Table(name = "RCD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Rcd.findAll", query = "SELECT r FROM Rcd r"),
    @NamedQuery(name = "Rcd.findByEstadosProcesoHospi", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD.codOficina = :codOficinaRCD AND r.estadoProceso.codEstados IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:tipoEvento) ORDER BY r.codOficinaRCD.codOficina ASC, r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcd.findByEstadosProcesoFun", query = "SELECT r FROM Rcd r WHERE (r.codOficinaAutorizaRCD.codOficina = :codOficinaRCD OR r.codOficinaRCD.codOficina = :codOficinaRCD) AND r.estadoProceso.codEstados IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:tipoEvento) ORDER BY r.codOficinaRCD.codOficina ASC, r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcd.findBySerial", query = "SELECT r FROM Rcd r WHERE r.serial = :serial"),
    @NamedQuery(name = "Rcd.findBySerialFechaInsClaseYNumDocFallecido", query = "SELECT r FROM Rcd r WHERE r.serial = :serial AND r.fechaInscripcion = :fechaInscripcion AND r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido and r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rcd.findBySerialFechaInsINVClaseYNumDocFallecido", query = "SELECT r FROM Rcd r WHERE r.serial = :serial AND r.fechaInscripcionINV = :fechaInscripcionINV AND r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido and r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rcd.findBySerialEstadoOficina", query = "SELECT r FROM Rcd r WHERE r.serial = :serial AND r.estadoProceso = :estadoProceso AND r.codOficinaRCD = :oficina"),
    @NamedQuery(name = "Rcd.findBySerialFecha", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcd.findBySerialFechaOficina", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.codOficinaRCD = :oficina"),
    @NamedQuery(name = "Rcd.findBySerialFechaOficinaEstado", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.codOficinaRCD = :oficina AND r.estadoProceso = :estado"),
    @NamedQuery(name = "Rcd.findByFechaInscripcion", query = "SELECT r FROM Rcd r WHERE r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByNumDocIdentidadFallecido", query = "SELECT r FROM Rcd r WHERE r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rcd.findByApellido1Fallecido", query = "SELECT r FROM Rcd r WHERE r.apellido1Fallecido = :apellido1Fallecido"),
    @NamedQuery(name = "Rcd.findByApellido2Fallecido", query = "SELECT r FROM Rcd r WHERE r.apellido2Fallecido = :apellido2Fallecido"),
    @NamedQuery(name = "Rcd.findByParticulaFallecido", query = "SELECT r FROM Rcd r WHERE r.particulaFallecido = :particulaFallecido"),
    @NamedQuery(name = "Rcd.findByNombre1Fallecido", query = "SELECT r FROM Rcd r WHERE r.nombre1Fallecido = :nombre1Fallecido"),
    @NamedQuery(name = "Rcd.findByNombre2Fallecido", query = "SELECT r FROM Rcd r WHERE r.nombre2Fallecido = :nombre2Fallecido"),
    @NamedQuery(name = "Rcd.findByNombresInspector", query = "SELECT r FROM Rcd r WHERE r.nombresInspector = :nombresInspector"),
    @NamedQuery(name = "Rcd.findByTipoDeclarante", query = "SELECT r FROM Rcd r WHERE r.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "Rcd.findByNumDocIdentidadDenunciante", query = "SELECT r FROM Rcd r WHERE r.numDocIdentidadDenunciante = :numDocIdentidadDenunciante"),
    @NamedQuery(name = "Rcd.findByApellido1Denunciante", query = "SELECT r FROM Rcd r WHERE r.apellido1Denunciante = :apellido1Denunciante"),
    @NamedQuery(name = "Rcd.findByApellido2Denunciante", query = "SELECT r FROM Rcd r WHERE r.apellido2Denunciante = :apellido2Denunciante"),
    @NamedQuery(name = "Rcd.findByParticulaDenunciante", query = "SELECT r FROM Rcd r WHERE r.particulaDenunciante = :particulaDenunciante"),
    @NamedQuery(name = "Rcd.findByNumDocIdentidadTestigo1", query = "SELECT r FROM Rcd r WHERE r.numDocIdentidadTestigo1 = :numDocIdentidadTestigo1"),
    @NamedQuery(name = "Rcd.findByApellido1Testigo1", query = "SELECT r FROM Rcd r WHERE r.apellido1Testigo1 = :apellido1Testigo1"),
    @NamedQuery(name = "Rcd.findByApellido2Testigo1", query = "SELECT r FROM Rcd r WHERE r.apellido2Testigo1 = :apellido2Testigo1"),
    @NamedQuery(name = "Rcd.findByJuzgado", query = "SELECT r FROM Rcd r WHERE r.juzgado = :juzgado"),
    @NamedQuery(name = "Rcd.findByFechaSentencia", query = "SELECT r FROM Rcd r WHERE r.fechaSentencia = :fechaSentencia"),
    @NamedQuery(name = "Rcd.findByCargoFuncionario", query = "SELECT r FROM Rcd r WHERE r.cargoFuncionario = :cargoFuncionario"),
    @NamedQuery(name = "Rcd.findByParticulaTestigo1", query = "SELECT r FROM Rcd r WHERE r.particulaTestigo1 = :particulaTestigo1"),
    @NamedQuery(name = "Rcd.findByNombresFuncionario", query = "SELECT r FROM Rcd r WHERE r.nombresFuncionario = :nombresFuncionario"),
    @NamedQuery(name = "Rcd.findByCargoInspector", query = "SELECT r FROM Rcd r WHERE r.cargoInspector = :cargoInspector"),
    @NamedQuery(name = "Rcd.findByNumDocIdentidadTestigo2", query = "SELECT r FROM Rcd r WHERE r.numDocIdentidadTestigo2 = :numDocIdentidadTestigo2"),
    @NamedQuery(name = "Rcd.findByApellido1Testigo2", query = "SELECT r FROM Rcd r WHERE r.apellido1Testigo2 = :apellido1Testigo2"),
    @NamedQuery(name = "Rcd.findByFechaDefuncion", query = "SELECT r FROM Rcd r WHERE r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByHoraDefuncion", query = "SELECT r FROM Rcd r WHERE r.horaDefuncion = :horaDefuncion"),
    @NamedQuery(name = "Rcd.findByApellido2Testigo2", query = "SELECT r FROM Rcd r WHERE r.apellido2Testigo2 = :apellido2Testigo2"),
    @NamedQuery(name = "Rcd.findByParticulaTestigo2", query = "SELECT r FROM Rcd r WHERE r.particulaTestigo2 = :particulaTestigo2"),
    @NamedQuery(name = "Rcd.findByNombre1Denunciante", query = "SELECT r FROM Rcd r WHERE r.nombre1Denunciante = :nombre1Denunciante"),
    @NamedQuery(name = "Rcd.findByNombre2Denunciante", query = "SELECT r FROM Rcd r WHERE r.nombre2Denunciante = :nombre2Denunciante"),
    @NamedQuery(name = "Rcd.findByNombresFuncionarioAutoriza", query = "SELECT r FROM Rcd r WHERE r.nombresFuncionarioAutoriza = :nombresFuncionarioAutoriza"),
    @NamedQuery(name = "Rcd.findByNombre1Testigo1", query = "SELECT r FROM Rcd r WHERE r.nombre1Testigo1 = :nombre1Testigo1"),
    @NamedQuery(name = "Rcd.findByNombre2Testigo1", query = "SELECT r FROM Rcd r WHERE r.nombre2Testigo1 = :nombre2Testigo1"),
    @NamedQuery(name = "Rcd.findByNotas", query = "SELECT r FROM Rcd r WHERE r.notas = :notas"),
    @NamedQuery(name = "Rcd.findByNombre1Testigo2", query = "SELECT r FROM Rcd r WHERE r.nombre1Testigo2 = :nombre1Testigo2"),
    @NamedQuery(name = "Rcd.findByNombre2Testigo2", query = "SELECT r FROM Rcd r WHERE r.nombre2Testigo2 = :nombre2Testigo2"),
    @NamedQuery(name = "Rcd.findByNumCertificadoDefuncion", query = "SELECT r FROM Rcd r WHERE r.numCertificadoDefuncion = :numCertificadoDefuncion"),
    @NamedQuery(name = "Rcd.findByInconsistenciaNombresTestigo1", query = "SELECT r FROM Rcd r WHERE r.inconsistenciaNombresTestigo1 = :inconsistenciaNombresTestigo1"),
    @NamedQuery(name = "Rcd.findByInconsistenciaNombresTestigo2", query = "SELECT r FROM Rcd r WHERE r.inconsistenciaNombresTestigo2 = :inconsistenciaNombresTestigo2"),
    @NamedQuery(name = "Rcd.findByInconsistenciaSexo", query = "SELECT r FROM Rcd r WHERE r.inconsistenciaSexo = :inconsistenciaSexo"),
    @NamedQuery(name = "Rcd.findByFechaYHoraGrabacion", query = "SELECT r FROM Rcd r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "Rcd.findByUsuario", query = "SELECT r FROM Rcd r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "Rcd.findByIpUsuario", query = "SELECT r FROM Rcd r WHERE r.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "Rcd.findByInconsistenciaNombresInscrito", query = "SELECT r FROM Rcd r WHERE r.inconsistenciaNombresInscrito = :inconsistenciaNombresInscrito"),
    @NamedQuery(name = "Rcd.findByInconsistenciaNombresDenunciante", query = "SELECT r FROM Rcd r WHERE r.inconsistenciaNombresDenunciante = :inconsistenciaNombresDenunciante"),
    @NamedQuery(name = "Rcd.findByNAFS", query = "SELECT r FROM Rcd r where r.apellido1Fallecido = :apellido1Fallecido AND r.particulaFallecido = :particulaFallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByNAFS_ListaEstadoProcesos", query = "SELECT r FROM Rcd r WHERE (r.apellido1Fallecido = :apellido1Fallecido OR r.apellido1Fallecido IS NULL) AND (r.apellido2Fallecido = :apellido2Fallecido OR r.apellido2Fallecido IS NULL) AND (r.nombre1Fallecido = :nombre1Fallecido OR r.nombre1Fallecido IS NULL) AND (r.nombre2Fallecido = :nombre2Fallecido OR r.nombre2Fallecido IS NULL)  AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion AND r.codOficinaRCD.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:listaEstadosProceso)"),

    @NamedQuery(name = "Rcd.findByNAFSSinParticula", query = "SELECT r FROM Rcd r where r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByN1A1FSSinParticula", query = "SELECT r FROM Rcd r where r.apellido1Fallecido = :apellido1Fallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByN1A1A2FSSinParticula", query = "SELECT r FROM Rcd r where r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByN1N2A1FSSinParticula", query = "SELECT r FROM Rcd r where r.apellido1Fallecido = :apellido1Fallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.sexo.codSexo = :codSexo AND r.fechaDefuncion = :fechaDefuncion"),

    @NamedQuery(name = "Rcd.findByIdRCD", query = "SELECT r FROM Rcd r WHERE r.idRCD = :idRCD"),
    @NamedQuery(name = "Rcd.findByDocumentoValido", query = "SELECT r from Rcd r INNER JOIN r.estadoProceso estado INNER JOIN r.claseDocIdentidadFallecido c WHERE c.claseDoc = :claseDoc AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND estado.codEstados IN (:estadoList)"),
    @NamedQuery(name = "Rcd.findByOficinaUsuarioEstado", query = "SELECT r FROM Rcd r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND (r.codOficinaRCD = :oficina OR (r.tipoEventoRCx.codTipoEventoRCx IN (:eventos))) ORDER BY r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcd.findByOficinaEstado", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcd.findByOficinaUsuarioEstadoSinSerial", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcd.findByOficinaEstadoSinSerial", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcd.findByOficinaUsuarioEstadoConSerial", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcd.findByOficinaEstadoConSerial", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcd.findBySerialFechaEstado", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcd.findBySerial_FechaInscripcion_ListaEstadoProcesos", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN (:listaEstadosProceso)"),
    @NamedQuery(name = "Rcd.findBySerial_FechaInscripcionINV_ListaEstadoProcesos", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcionINV = :fechaInscripcionINV AND r.estadoProceso.codEstados IN (:listaEstadosProceso)"),
    @NamedQuery(name = "Rcd.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcd.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcd r WHERE r.serial = :serial and r.fechaInscripcionINV = :fechaInscripcionINV AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcd.findByClaseDoc_NumeroDoc", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido and r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumento", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumentoCompleta", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumentoCompletaSinCorreg", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumentoFD", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.fechaDefuncion = :fechaDefuncion"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumentoLD", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteDocumentoLDSinCorreg", query = "SELECT r FROM Rcd r WHERE r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.numDocIdentidadFallecido = :numDocIdentidadFallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombres", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombresCompleta", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombresCompletaSinCorreg", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombresFD", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.fechaDefuncion = :fechaDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombresLD", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion.idCorreg = :corregDefuncion AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByConsultaEnLoteNombresLDSinCorreg", query = "SELECT r FROM Rcd r WHERE (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre1Fallecido = :nombre1Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido) OR (r.claseDocIdentidadFallecido.claseDoc = :claseDocIdentidadFallecido AND r.nombre2Fallecido = :nombre2Fallecido AND r.apellido1Fallecido = :apellido1Fallecido AND r.apellido2Fallecido = :apellido2Fallecido AND r.paisDefuncion.codPais =:paisDefuncion AND r.deptoDefuncion.codDepto = :deptoDefuncion AND r.mpioDefuncion.codMpio = :mpioDefuncion AND r.corregDefuncion IS NULL AND r.particulaFallecido = :particulaFallecido)"),
    @NamedQuery(name = "Rcd.findByEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcd r WHERE r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcd.findByOficinaEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD IN (:oficina) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcd.findMinYear", query = "SELECT MIN(YEAR(r.fechaYHoraGrabacion)) FROM Rcd r"),
    @NamedQuery(name = "Rcd.findByOficinaAuEstado", query = "SELECT r FROM Rcd r WHERE (r.codOficinaRCD =:oficina OR r.codOficinaAutorizaRCD = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcd.findByInOficinaAuEstado", query = "SELECT r FROM Rcd r WHERE (r.codOficinaRCD =:oficina OR r.codOficinaRCD.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcd.findByInOficinaAuEstadoFecIns", query = "SELECT r FROM Rcd r WHERE (r.codOficinaRCD =:oficina OR r.codOficinaRCD.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByOficinaOfAuEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcd r WHERE (r.codOficinaRCD.codOficina = :oficina OR r.codOficinaAutorizaRCD.codOficina = :oficinaAu) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcd.findByPdfRegistroDigital", query = "SELECT r FROM Rcd r WHERE r.pdfRegistroDigital = :pdfRegistroDigital"),
    @NamedQuery(name = "Rcd.findByImagenRegistroDigital", query = "SELECT r FROM Rcd r WHERE r.imagenRegistroDigital = :imagenRegistroDigital"),
    @NamedQuery(name = "Rcd.findByUsuarioImagenDigital", query = "SELECT r FROM Rcd r WHERE r.usuarioImagenDigital = :usuarioImagenDigital"),
    @NamedQuery(name = "Rcd.findByFechaHoraFirmaDigital", query = "SELECT r FROM Rcd r WHERE r.fechaHoraFirmaDigital = :fechaHoraFirmaDigital"),
    @NamedQuery(name = "Rcd.findByNumeroPreparacionRegistro", query = "SELECT r FROM Rcd r WHERE r.numeroPreparacionRegistro = :numeroPreparacionRegistro"),
    @NamedQuery(name = "Rcd.findByImagenAntecedentes", query = "SELECT r FROM Rcd r WHERE r.imagenAntecedentes = :imagenAntecedentes"),
    @NamedQuery(name = "Rcd.findByFechaVinculacionAntecedentes", query = "SELECT r FROM Rcd r WHERE r.fechaVinculacionAntecedentes = :fechaVinculacionAntecedentes"),
    @NamedQuery(name = "Rcd.findByUsuarioVinculacionAntecedentes", query = "SELECT r FROM Rcd r WHERE r.usuarioVinculacionAntecedentes = :usuarioVinculacionAntecedentes"),
    @NamedQuery(name = "Rcd.findByFirmaDigitalCH", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) AND r.tipoEventoRCx.codTipoEventoRCx IN (:eventos) AND r.fechaHoraFirmaDigital IS NOT NULL ORDER BY r.codOficinaRCD.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByFirmaDigitalF", query = "SELECT r FROM Rcd r WHERE (r.codOficinaRCD.codOficina = :codOficina OR r.codOficinaAutorizaRCD.codOficina = :codOficinaAU) AND r.estadoProceso.codEstados IN (:estados) AND r.tipoEventoRCx.codTipoEventoRCx IN (:eventos) AND r.fechaHoraFirmaDigital IS NOT NULL ORDER BY r.codOficinaRCD.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByOficinaAuEstadoList", query = "SELECT r FROM Rcd r WHERE r.codOficinaAutorizaRCD.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficinaAutorizaRCD.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByOficinaEstadoList", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficinaRCD.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByCapturaHuellaFirmaClinicaHospitales",
            query = "SELECT r FROM Rcd r WHERE r.tipoEventoRCx.codTipoEventoRCx IN(:listaTipoEvento) and r.estadoProceso.codEstados=:estadoProceso and r.codOficinaRCD.codOficina=:codOficina ORDER BY r.codOficinaRCD, r.fechaInscripcion"),
    @NamedQuery(name = "Rcd.findByCapturaHuellaFirmaFuncionarioRcx",
            query = "SELECT r FROM Rcd r WHERE r.tipoEventoRCx.codTipoEventoRCx IN(:listaTipoEvento) and r.estadoProceso.codEstados=:estadoProceso and (r.codOficinaRCD.codOficina=:codOficina or r.codOficinaAutorizaRCD.codOficina=:codigoOficinaAutoriza) ORDER BY r.codOficinaRCD, r.fechaInscripcion"),
    
    @NamedQuery(name = "Rcd.findPendienteGed", query = "SELECT r FROM Rcd r WHERE r.fechaHoraFirmaDigital IS NOT NULL and r.imagenRegistroDigital IS NULL"),
    @NamedQuery(name = "Rcd.findByUsuarioOficinaEstado", query = "SELECT r FROM Rcd r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.codOficinaRCD = :oficina"),
    @NamedQuery(name = "Rcd.findByEstadoEventoTipoOfi", query = "SELECT r FROM Rcd r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficinaRCD.tipoOficina.tipoOficina  = :tipoOficina"),
    @NamedQuery(name = "Rcd.findByUsuarioEstado", query = "SELECT r FROM Rcd r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcd.findByEstadoEventoOficina", query = "SELECT r FROM Rcd r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficinaRCD.codOficina IN (:oficinas)"),
    // HU-86 Comienzo: Se generan querys necesarios para la consulta de registros.
    @NamedQuery(name = "Rcd.findByOficinaUsuarioEstadoEdicionSeriales", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)"),
    @NamedQuery(name = "Rcd.findByOficinaEstadoEdicionSeriales", query = "SELECT r FROM Rcd r WHERE r.codOficinaRCD = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)")
	//HU-86 Fin
})
public class Rcd implements Serializable {

    private static final long serialVersionUID = 11000001L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRCD")
    private Integer idRCD;

    @Column(name = "serial")
    private String serial;

    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;

    @Column(name = "numDocIdentidadFallecido")
    private String numDocIdentidadFallecido;

    @Column(name = "apellido1Fallecido")
    private String apellido1Fallecido;

    @Column(name = "apellido2Fallecido")
    private String apellido2Fallecido;

    @Column(name = "particulaFallecido")
    private String particulaFallecido;

    @Column(name = "nombre1Fallecido")
    private String nombre1Fallecido;

    @Column(name = "nombre2Fallecido")
    private String nombre2Fallecido;

    @Column(name = "nombresInspector")
    private String nombresInspector;

    @Column(name = "tipoDeclarante")
    private Character tipoDeclarante;

    @Column(name = "numDocIdentidadDenunciante")
    private String numDocIdentidadDenunciante;

    @Column(name = "apellido1Denunciante")
    private String apellido1Denunciante;

    @Column(name = "apellido2Denunciante")
    private String apellido2Denunciante;

    @Column(name = "particulaDenunciante")
    private String particulaDenunciante;

    @Column(name = "numDocIdentidadTestigo1")
    private String numDocIdentidadTestigo1;

    @Column(name = "apellido1Testigo1")
    private String apellido1Testigo1;

    @Column(name = "apellido2Testigo1")
    private String apellido2Testigo1;

    @Column(name = "juzgado")
    private String juzgado;

    @Column(name = "fechaSentencia")
    @Temporal(TemporalType.DATE)
    private Date fechaSentencia;

    @Column(name = "cargoFuncionario")
    private String cargoFuncionario;

    @Column(name = "particulaTestigo1")
    private String particulaTestigo1;

    @Column(name = "nombresFuncionario")
    private String nombresFuncionario;

    @Column(name = "cargoInspector")
    private String cargoInspector;

    @Column(name = "numDocIdentidadTestigo2")
    private String numDocIdentidadTestigo2;

    @Column(name = "apellido1Testigo2")
    private String apellido1Testigo2;

    @Column(name = "fechaDefuncion")
    @Temporal(TemporalType.DATE)
    private Date fechaDefuncion;

    @Column(name = "horaDefuncion")
    @Temporal(TemporalType.TIME)
    private Date horaDefuncion;

    @Column(name = "apellido2Testigo2")
    private String apellido2Testigo2;

    @Column(name = "particulaTestigo2")
    private String particulaTestigo2;

    @Column(name = "nombre1Denunciante")
    private String nombre1Denunciante;

    @Column(name = "nombre2Denunciante")
    private String nombre2Denunciante;

    @Column(name = "nombresFuncionarioAutoriza")
    private String nombresFuncionarioAutoriza;

    @Column(name = "nombre1Testigo1")
    private String nombre1Testigo1;

    @Column(name = "nombre2Testigo1")
    private String nombre2Testigo1;

    @Column(name = "notas")
    private String notas;

    @Column(name = "notasIRG")
    private String notasIRG;

    @Column(name = "nombre1Testigo2")
    private String nombre1Testigo2;

    @Column(name = "nombre2Testigo2")
    private String nombre2Testigo2;

    @Column(name = "numCertificadoDefuncion")
    private String numCertificadoDefuncion;

    @Column(name = "inconsistenciaNombresTestigo1")
    private Boolean inconsistenciaNombresTestigo1;

    @Column(name = "inconsistenciaNombresTestigo2")
    private Boolean inconsistenciaNombresTestigo2;

    @Column(name = "inconsistenciaSexo")
    private Boolean inconsistenciaSexo;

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

    @Column(name = "inconsistenciaNombresInscrito")
    private Boolean inconsistenciaNombresInscrito;

    @Column(name = "inconsistenciaNombresDenunciante")
    private Boolean inconsistenciaNombresDenunciante;

    @Column(name = "fechaActualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;

    @Column(name = "usuarioActualizacion")
    private String usuarioActualizacion;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;

    @JoinColumn(name = "estadoProceso", referencedColumnName = "codEstados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Estados estadoProceso;

    @JoinColumn(name = "claseDocIdentidadDenunciante", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadDenunciante;

    @JoinColumn(name = "claseDocIdentidadFallecido", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadFallecido;

    @JoinColumn(name = "claseDocIdentidadTestigo1", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadTestigo1;

    @JoinColumn(name = "claseDocIdentidadTestigo2", referencedColumnName = "claseDoc")
    @ManyToOne(fetch = FetchType.EAGER)
    private ClaseDoc claseDocIdentidadTestigo2;

    @JoinColumn(name = "codOficinaRCD", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficinaRCD;

    @JoinColumn(name = "deptoDefuncion", referencedColumnName = "codDepto")
    @ManyToOne(fetch = FetchType.EAGER)
    private Depto deptoDefuncion;

    @JoinColumn(name = "mpioDefuncion", referencedColumnName = "codMpio")
    @ManyToOne(fetch = FetchType.EAGER)
    private Mpio mpioDefuncion;

    @JoinColumn(name = "paisDefuncion", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.EAGER)
    private Pais paisDefuncion;

    @JoinColumn(name = "corregDefuncion", referencedColumnName = "idCorreg")
    @ManyToOne(fetch = FetchType.EAGER)
    private Correg corregDefuncion;

    @JoinColumn(name = "sexo", referencedColumnName = "codSexo")
    @ManyToOne(fetch = FetchType.EAGER)
    private Sexo sexo;

    @JoinColumn(name = "docAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDocAntecedente docAntecedente;

    @JoinColumn(name = "tipoDeclaranteJuridico", referencedColumnName = "codTipoDeclaranteJuridico")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoDeclaranteJuridico tipoDeclaranteJuridico;

    @Column(name = "tomo")
    private Integer tomo;

    @Column(name = "folio")
    private Integer folio;

    @Column(name = "fechaInscripcionINV")
    private String fechaInscripcionINV;

    @Column(name = "fechaDefuncionINV")
    private String fechaDefuncionINV;

    @Column(name = "fechaSentenciaINV")
    private String fechaSentenciaINV;

    @Column(name = "origenRegistroPost")
    private String origenRegistroPost;

    @Column(name = "camposInconsistencia")
    private String camposInconsistencia;

    @JoinColumn(name = "codOficinaAutoriza", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.EAGER)
    private Oficina codOficinaAutorizaRCD;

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
    
    @Column(name = "fechaAnulacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAnulacion;

    @Column(name = "usuarioAnulacion")
    private String usuarioAnulacion;

    public Rcd() {
    }

    public Rcd(Integer idRCD) {
        this.idRCD = idRCD;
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

    public String getParticulaFallecido() {
        return particulaFallecido;
    }

    public void setParticulaFallecido(String particulaFallecido) {
        this.particulaFallecido = particulaFallecido;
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

    public String getNombresInspector() {
        return nombresInspector;
    }

    public void setNombresInspector(String nombresInspector) {
        this.nombresInspector = nombresInspector;
    }

    public Character getTipoDeclarante() {
        return tipoDeclarante;
    }

    public void setTipoDeclarante(Character tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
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

    public String getParticulaDenunciante() {
        return particulaDenunciante;
    }

    public void setParticulaDenunciante(String particulaDenunciante) {
        this.particulaDenunciante = particulaDenunciante;
    }

    public String getNumDocIdentidadTestigo1() {
        return numDocIdentidadTestigo1;
    }

    public void setNumDocIdentidadTestigo1(String numDocIdentidadTestigo1) {
        this.numDocIdentidadTestigo1 = numDocIdentidadTestigo1;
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

    public String getJuzgado() {
        return juzgado;
    }

    public void setJuzgado(String juzgado) {
        this.juzgado = juzgado;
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

    public String getParticulaTestigo1() {
        return particulaTestigo1;
    }

    public void setParticulaTestigo1(String particulaTestigo1) {
        this.particulaTestigo1 = particulaTestigo1;
    }

    public String getNombresFuncionario() {
        return nombresFuncionario;
    }

    public void setNombresFuncionario(String nombresFuncionario) {
        this.nombresFuncionario = nombresFuncionario;
    }

    public String getCargoInspector() {
        return cargoInspector;
    }

    public void setCargoInspector(String cargoInspector) {
        this.cargoInspector = cargoInspector;
    }

    public String getNumDocIdentidadTestigo2() {
        return numDocIdentidadTestigo2;
    }

    public void setNumDocIdentidadTestigo2(String numDocIdentidadTestigo2) {
        this.numDocIdentidadTestigo2 = numDocIdentidadTestigo2;
    }

    public String getApellido1Testigo2() {
        return apellido1Testigo2;
    }

    public void setApellido1Testigo2(String apellido1Testigo2) {
        this.apellido1Testigo2 = apellido1Testigo2;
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

    public String getApellido2Testigo2() {
        return apellido2Testigo2;
    }

    public void setApellido2Testigo2(String apellido2Testigo2) {
        this.apellido2Testigo2 = apellido2Testigo2;
    }

    public String getParticulaTestigo2() {
        return particulaTestigo2;
    }

    public void setParticulaTestigo2(String particulaTestigo2) {
        this.particulaTestigo2 = particulaTestigo2;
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

    public String getNombresFuncionarioAutoriza() {
        return nombresFuncionarioAutoriza;
    }

    public void setNombresFuncionarioAutoriza(String nombresFuncionarioAutoriza) {
        this.nombresFuncionarioAutoriza = nombresFuncionarioAutoriza;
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

    public String getNumCertificadoDefuncion() {
        return numCertificadoDefuncion;
    }

    public void setNumCertificadoDefuncion(String numCertificadoDefuncion) {
        this.numCertificadoDefuncion = numCertificadoDefuncion;
    }

    public Boolean getInconsistenciaNombresTestigo1() {
        return inconsistenciaNombresTestigo1;
    }

    public void setInconsistenciaNombresTestigo1(Boolean inconsistenciaNombresTestigo1) {
        this.inconsistenciaNombresTestigo1 = inconsistenciaNombresTestigo1;
    }

    public Boolean getInconsistenciaNombresTestigo2() {
        return inconsistenciaNombresTestigo2;
    }

    public void setInconsistenciaNombresTestigo2(Boolean inconsistenciaNombresTestigo2) {
        this.inconsistenciaNombresTestigo2 = inconsistenciaNombresTestigo2;
    }

    public Boolean getInconsistenciaSexo() {
        return inconsistenciaSexo;
    }

    public void setInconsistenciaSexo(Boolean inconsistenciaSexo) {
        this.inconsistenciaSexo = inconsistenciaSexo;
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

    public Boolean getInconsistenciaNombresInscrito() {
        return inconsistenciaNombresInscrito;
    }

    public void setInconsistenciaNombresInscrito(Boolean inconsistenciaNombresInscrito) {
        this.inconsistenciaNombresInscrito = inconsistenciaNombresInscrito;
    }

    public Boolean getInconsistenciaNombresDenunciante() {
        return inconsistenciaNombresDenunciante;
    }

    public void setInconsistenciaNombresDenunciante(Boolean inconsistenciaNombresDenunciante) {
        this.inconsistenciaNombresDenunciante = inconsistenciaNombresDenunciante;
    }

    public Integer getIdRCD() {
        return idRCD;
    }

    public void setIdRCD(Integer idRCD) {
        this.idRCD = idRCD;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    public Estados getEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(Estados estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public ClaseDoc getClaseDocIdentidadDenunciante() {
        return claseDocIdentidadDenunciante;
    }

    public void setClaseDocIdentidadDenunciante(ClaseDoc claseDocIdentidadDenunciante) {
        this.claseDocIdentidadDenunciante = claseDocIdentidadDenunciante;
    }

    public ClaseDoc getClaseDocIdentidadFallecido() {
        return claseDocIdentidadFallecido;
    }

    public void setClaseDocIdentidadFallecido(ClaseDoc claseDocIdentidadFallecido) {
        this.claseDocIdentidadFallecido = claseDocIdentidadFallecido;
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

    public Oficina getCodOficinaRCD() {
        return codOficinaRCD;
    }

    public void setCodOficinaRCD(Oficina codOficinaRCD) {
        this.codOficinaRCD = codOficinaRCD;
    }

    public Depto getDeptoDefuncion() {
        return deptoDefuncion;
    }

    public void setDeptoDefuncion(Depto deptoDefuncion) {
        this.deptoDefuncion = deptoDefuncion;
    }

    public Mpio getMpioDefuncion() {
        return mpioDefuncion;
    }

    public void setMpioDefuncion(Mpio mpioDefuncion) {
        this.mpioDefuncion = mpioDefuncion;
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

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public TipoDocAntecedente getDocAntecedente() {
        return docAntecedente;
    }

    public void setDocAntecedente(TipoDocAntecedente docAntecedente) {
        this.docAntecedente = docAntecedente;
    }

    public TipoDeclaranteJuridico getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(TipoDeclaranteJuridico tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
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

    public String getFechaInscripcionINV() {
        return fechaInscripcionINV;
    }

    public void setFechaInscripcionINV(String fechaInscripcionINV) {
        this.fechaInscripcionINV = fechaInscripcionINV;
    }

    public String getFechaDefuncionINV() {
        return fechaDefuncionINV;
    }

    public void setFechaDefuncionINV(String fechaDefuncionINV) {
        this.fechaDefuncionINV = fechaDefuncionINV;
    }

    public String getFechaSentenciaINV() {
        return fechaSentenciaINV;
    }

    public void setFechaSentenciaINV(String fechaSentenciaINV) {
        this.fechaSentenciaINV = fechaSentenciaINV;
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

    public Oficina getCodOficinaAutorizaRCD() {
        return codOficinaAutorizaRCD;
    }

    public void setCodOficinaAutorizaRCD(Oficina codOficinaAutorizaRCD) {
        this.codOficinaAutorizaRCD = codOficinaAutorizaRCD;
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
    
    

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRCD != null ? idRCD.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Rcd)) {
            return false;
        }
        Rcd other = (Rcd) object;
        if ((this.idRCD == null && other.idRCD != null) || (this.idRCD != null && !this.idRCD.equals(other.idRCD))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Rcd[ idRCD=" + idRCD + " ]";
    }
}
