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
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * <p>
 * </p>
 * <p>
 * Fecha de Creación: 7/05/2013</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "RCM")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Rcm.findAll", query = "SELECT r FROM Rcm r"),
    @NamedQuery(name = "Rcm.findBySerial", query = "SELECT r FROM Rcm r WHERE r.serial = :serial"),
    @NamedQuery(name = "Rcm.findBySerialEstadoOficina", query = "SELECT r FROM Rcm r WHERE r.serial = :serial AND r.estadoProceso = :estadoProceso AND r.codOficinaRCM = :oficina"),
    @NamedQuery(name = "Rcm.findBySerialFechaOficinaEstado", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.codOficinaRCM = :oficina AND r.estadoProceso = :estado"),
    @NamedQuery(name = "Rcm.findBySerialFecha", query = "SELECT r FROM Rcm r WHERE r.serial = :serial AND r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcm.findByFechaInscripcion", query = "SELECT r FROM Rcm r WHERE r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcm.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcm.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcionINV = :fechaInscripcionINV AND r.estadoProceso.codEstados IN (:listaEstadosProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:listaTipoEventoRcx)"),
    @NamedQuery(name = "Rcm.findByFechaCelebracionMatrimonio", query = "SELECT r FROM Rcm r WHERE r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByEntidadQueAcredita", query = "SELECT r FROM Rcm r WHERE r.entidadQueAcredita = :entidadQueAcredita"),
    @NamedQuery(name = "Rcm.findByOtra", query = "SELECT r FROM Rcm r WHERE r.otra = :otra"),
    @NamedQuery(name = "Rcm.findByPrimerApellidoContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente"),
    @NamedQuery(name = "Rcm.findBySegundoApellidoContrayente", query = "SELECT r FROM Rcm r WHERE r.segundoApellidoContrayente = :segundoApellidoContrayente"),
    @NamedQuery(name = "Rcm.findByPrimerNombreContrayente", query = "SELECT r FROM Rcm r WHERE r.primerNombreContrayente = :primerNombreContrayente"),
    @NamedQuery(name = "Rcm.findBySegundoNombreContrayente", query = "SELECT r FROM Rcm r WHERE r.segundoNombreContrayente = :segundoNombreContrayente"),
    @NamedQuery(name = "Rcm.findByNumDocContrayente", query = "SELECT r FROM Rcm r WHERE r.numDocContrayente = :numDocContrayente"),
    @NamedQuery(name = "Rcm.findByPrimerApellidoDeLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente"),
    @NamedQuery(name = "Rcm.findBySegundoApellidoDeLaContrayente", query = "SELECT r FROM Rcm r WHERE r.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente"),
    @NamedQuery(name = "Rcm.findByPrimerNombreDeLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente"),
    @NamedQuery(name = "Rcm.findBySegundoNombreDeLaContrayente", query = "SELECT r FROM Rcm r WHERE r.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente"),
    @NamedQuery(name = "Rcm.findByNumDocDeLaContrayente", query = "SELECT r FROM Rcm r WHERE r.numDocDeLaContrayente = :numDocDeLaContrayente"),
    @NamedQuery(name = "Rcm.findByTipoDeclarante", query = "SELECT r FROM Rcm r WHERE r.tipoDeclarante = :tipoDeclarante"),
    @NamedQuery(name = "Rcm.findByNumDocDeclarante", query = "SELECT r FROM Rcm r WHERE r.numDocDeclarante = :numDocDeclarante"),
    @NamedQuery(name = "Rcm.findByPrimerApellidoDenunciante", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDenunciante = :primerApellidoDenunciante"),
    @NamedQuery(name = "Rcm.findBySegundoApellidoDenunciante", query = "SELECT r FROM Rcm r WHERE r.segundoApellidoDenunciante = :segundoApellidoDenunciante"),
    @NamedQuery(name = "Rcm.findByPrimerNombreDenunciante", query = "SELECT r FROM Rcm r WHERE r.primerNombreDenunciante = :primerNombreDenunciante"),
    @NamedQuery(name = "Rcm.findBySegundoNombreDenunciante", query = "SELECT r FROM Rcm r WHERE r.segundoNombreDenunciante = :segundoNombreDenunciante"),
    @NamedQuery(name = "Rcm.findByNumeDocAntecedente", query = "SELECT r FROM Rcm r WHERE r.numeDocAntecedente = :numeDocAntecedente"),
    @NamedQuery(name = "Rcm.findByNumNotaria", query = "SELECT r FROM Rcm r WHERE r.numNotaria = :numNotaria"),
    @NamedQuery(name = "Rcm.findByNumEscritura", query = "SELECT r FROM Rcm r WHERE r.numEscritura = :numEscritura"),
    @NamedQuery(name = "Rcm.findByFechaOtorgamientoEscritura", query = "SELECT r FROM Rcm r WHERE r.fechaOtorgamientoEscritura = :fechaOtorgamientoEscritura"),
    @NamedQuery(name = "Rcm.findByFuncionarioQueAutoriza", query = "SELECT r FROM Rcm r WHERE r.funcionarioQueAutoriza = :funcionarioQueAutoriza"),
    @NamedQuery(name = "Rcm.findByNotas", query = "SELECT r FROM Rcm r WHERE r.notas = :notas"),
    @NamedQuery(name = "Rcm.findByFechaNacElContrayente", query = "SELECT r FROM Rcm r WHERE r.fechaNacElContrayente = :fechaNacElContrayente"),
    @NamedQuery(name = "Rcm.findByFechaNacLaContrayente", query = "SELECT r FROM Rcm r WHERE r.fechaNacLaContrayente = :fechaNacLaContrayente"),
    @NamedQuery(name = "Rcm.findByInconsistenciaNombresDenunciante", query = "SELECT r FROM Rcm r WHERE r.inconsistenciaNombresDenunciante = :inconsistenciaNombresDenunciante"),
    @NamedQuery(name = "Rcm.findByIncosistenciaNombresElContrayente", query = "SELECT r FROM Rcm r WHERE r.incosistenciaNombresElContrayente = :incosistenciaNombresElContrayente"),
    @NamedQuery(name = "Rcm.findByIncosistenciaNombresLaContrayente", query = "SELECT r FROM Rcm r WHERE r.incosistenciaNombresLaContrayente = :incosistenciaNombresLaContrayente"),
    @NamedQuery(name = "Rcm.findByFechaYHoraGrabacion", query = "SELECT r FROM Rcm r WHERE r.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "Rcm.findByUsuario", query = "SELECT r FROM Rcm r WHERE r.usuario = :usuario"),
    @NamedQuery(name = "Rcm.findByIpUsuario", query = "SELECT r FROM Rcm r WHERE r.ipUsuario = :ipUsuario"),
    @NamedQuery(name = "Rcm.findByIdRCM", query = "SELECT r FROM Rcm r WHERE r.idRCM = :idRCM"),
    @NamedQuery(name = "Rcm.findBySerialAndFecha", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcm.findBySerialAndFechaAndEstado", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion and r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcm.findBySerialAndFechaInEstado", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion and r.estadoProceso.codEstados IN (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByOficinaUsuarioEstado", query = "SELECT r FROM Rcm r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND (r.codOficinaRCM = :oficina OR (r.tipoEventoRCx.codTipoEventoRCx IN (:eventos))) ORDER BY r.fechaInscripcion ASC"),
    @NamedQuery(name = "Rcm.findByOficinaEstado", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByOficinaUsuarioEstadoSinSerial", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcm.findByOficinaEstadoSinSerial", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NULL"),
    @NamedQuery(name = "Rcm.findByOficinaUsuarioEstadoConSerial", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcm.findByOficinaEstadoConSerial", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) AND r.serial IS NOT NULL"),
    @NamedQuery(name = "Rcm.findBySerialFechaEstado", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcm.findBySerialFechaInEstado", query = "SELECT r FROM Rcm r WHERE r.serial = :serial and r.fechaInscripcion = :fechaInscripcion AND r.estadoProceso.codEstados IN  (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocContrayente", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente and r.numDocContrayente = :numDocContrayente AND  r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocContrayenteEstados", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente and r.numDocContrayente = :numDocContrayente and r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocLaContrayente", query = "SELECT r FROM Rcm r WHERE r.claseDocDeLaContrayente.claseDoc = :claseDocDeLaContrayente and r.numDocDeLaContrayente = :numDocDeLaContrayente and r.estadoProceso = :estadoProceso"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocLaContrayenteEstados", query = "SELECT r FROM Rcm r WHERE r.claseDocDeLaContrayente.claseDoc = :claseDocDeLaContrayente and r.numDocDeLaContrayente = :numDocDeLaContrayente and r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByPeriodoEstadoProceso", query = "SELECT r FROM Rcm r WHERE r.fechaYHoraGrabacion BETWEEN  :INICIO AND :FIN and r.estadoProceso IN (:estadoProceso)"),
    @NamedQuery(name = "Rcm.findByConsultaEnLoteDocumento", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente"),
    @NamedQuery(name = "Rcm.findByConsultaEnLoteDocumentoCompleta", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.fechaNacElContrayente = :fechaNacElContrayente"),
    @NamedQuery(name = "Rcm.findByConsultaEnLoteNombres", query = "SELECT r FROM Rcm r WHERE (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente)"),
    @NamedQuery(name = "Rcm.findByConsultaEnLoteNombresCompleta", query = "SELECT r FROM Rcm r WHERE (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente AND r.fechaNacElContrayente = :fechaNacElContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.fechaNacElContrayente = :fechaNacElContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.fechaNacElContrayente = :fechaNacElContrayente) OR (r.claseDocContrayente.claseDoc = :claseDocContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.fechaNacElContrayente = :fechaNacElContrayente)"),
    @NamedQuery(name = "Rcm.findByEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcm r WHERE r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcm.findByApellidosYNombresContrayentesYOficinaYEstado", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND r.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente AND r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND r.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente AND r.codOficinaRCM = :codOficinaRCM AND r.estadoProceso IN (:estados)"),
    @NamedQuery(name = "Rcm.findBySerialTipoYNumeroContrayentes", query = "SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente"),
    @NamedQuery(name = "Rcm.findByOficinaEstadoFechaYHoraGrabacion", query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM IN (:oficina) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal"),
    @NamedQuery(name = "Rcm.findSerialYFechaDeInscripcion", query = "SELECT r FROM Rcm r INNER JOIN FETCH r.tipoEventoRCx WHERE r.serial=:serial AND r.fechaInscripcion=:fechaInscripcion  AND  r.estadoProceso IN (:estados)"),
    @NamedQuery(name = "Rcm.findSerialYFechaDeInscripcionINV", query = "SELECT r FROM Rcm r INNER JOIN FETCH r.tipoEventoRCx WHERE r.serial=:serial AND r.fechaInscripcionINV=:fechaInscripcionINV  AND  r.estadoProceso IN (:estados)"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocContrayenteRCM", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente and r.numDocContrayente = :numDocContrayente "),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocLaContrayenteRCM", query = "SELECT r FROM Rcm r WHERE r.claseDocDeLaContrayente.claseDoc = :claseDocDeLaContrayente and r.numDocDeLaContrayente = :numDocDeLaContrayente"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocContrayenteRCMId", query = "SELECT r FROM Rcm r WHERE r.claseDocContrayente.claseDoc = :claseDocContrayente and r.numDocContrayente = :numDocContrayente AND r.idRCM != :idRCM"),
    @NamedQuery(name = "Rcm.findMinYear", query = "SELECT MIN(YEAR(r.fechaYHoraGrabacion)) FROM Rcm r"),
    @NamedQuery(name = "Rcm.findSerialYFechaDeInscripcionRCM", query = "SELECT r FROM Rcm r  WHERE r.serial=:serial AND r.fechaInscripcion = :fechaInscripcion  AND  r.estadoProceso IN (:estados)"),
    @NamedQuery(name = "Rcm.findByEstadosProcesoHospi", query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM.codOficina = :codOficinaRCM AND r.estadoProceso.codEstados IN (:estadoProceso) ORDER BY r.codOficinaRCM.codOficina ASC "),
    @NamedQuery(name = "Rcm.findByEstadosProcesoFun", query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM.codOficina = :codOficinaRCM AND r.estadoProceso.codEstados IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:tipoEvento) ORDER BY r.codOficinaRCM.codOficina ASC "),
    @NamedQuery(name = "Rcm.findByOficinaAuEstado", query = "SELECT r FROM Rcm r WHERE (r.codOficinaRCM =:oficina OR r.codOficinaRCM = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcm.findByInOficinaAuEstado", query = "SELECT r FROM Rcm r INNER JOIN FETCH r.tipoEventoRCx WHERE (r.codOficinaRCM =:oficina OR r.codOficinaRCM.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados)"),
    @NamedQuery(name = "Rcm.findByInOficinaAuEstadoFecIns", query = "SELECT r FROM Rcm r WHERE (r.codOficinaRCM =:oficina OR r.codOficinaRCM.codOficinaAutoriza = :oficinaAu ) AND r.estadoProceso.codEstados IN (:estados) AND r.fechaInscripcion = :fechaInscripcion"),
    @NamedQuery(name = "Rcm.findByClaseDocAndNumDocLaContrayenteRCMId", query = "SELECT r FROM Rcm r WHERE r.claseDocDeLaContrayente.claseDoc = :claseDocDeLaContrayente and r.numDocDeLaContrayente = :numDocDeLaContrayente  AND r.idRCM != :idRCM"),
    @NamedQuery(name = "Rcm.findByPdfRegistroDigital", query = "SELECT r FROM Rcm r WHERE r.pdfRegistroDigital = :pdfRegistroDigital"),
    @NamedQuery(name = "Rcm.findByImagenRegistroDigital", query = "SELECT r FROM Rcm r WHERE r.imagenRegistroDigital = :imagenRegistroDigital"),
    @NamedQuery(name = "Rcm.findByUsuarioImagenDigital", query = "SELECT r FROM Rcm r WHERE r.usuarioImagenDigital = :usuarioImagenDigital"),
    @NamedQuery(name = "Rcm.findByFechaHoraFirmaDigital", query = "SELECT r FROM Rcm r WHERE r.fechaHoraFirmaDigital = :fechaHoraFirmaDigital"),
    @NamedQuery(name = "Rcm.findByNumeroPreparacionRegistro", query = "SELECT r FROM Rcm r WHERE r.numeroPreparacionRegistro = :numeroPreparacionRegistro"),
    @NamedQuery(name = "Rcm.findByImagenAntecedentes", query = "SELECT r FROM Rcm r WHERE r.imagenAntecedentes = :imagenAntecedentes"),
    @NamedQuery(name = "Rcm.findByFechaVinculacionAntecedentes", query = "SELECT r FROM Rcm r WHERE r.fechaVinculacionAntecedentes = :fechaVinculacionAntecedentes"),

    @NamedQuery(name = "Rcm.findByNAFSElContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1A1FSElContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1A1A2FSElContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente AND r.segundoApellidoContrayente = :segundoApellidoContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1N2A1FSElContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoContrayente = :primerApellidoContrayente AND r.primerNombreContrayente = :primerNombreContrayente AND r.segundoNombreContrayente = :segundoNombreContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByNAFSLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND r.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente AND r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND r.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1A1FSLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1A1A2FSLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND r.segundoApellidoDeLaContrayente = :segundoApellidoDeLaContrayente AND r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByN1N2A1FSLaContrayente", query = "SELECT r FROM Rcm r WHERE r.primerApellidoDeLaContrayente = :primerApellidoDeLaContrayente AND r.primerNombreDeLaContrayente = :primerNombreDeLaContrayente AND r.segundoNombreDeLaContrayente = :segundoNombreDeLaContrayente AND r.fechaCelebracionMatrimonio = :fechaCelebracionMatrimonio"),
    @NamedQuery(name = "Rcm.findByUsuarioVinculacionAntecedentes", query = "SELECT r FROM Rcm r WHERE r.usuarioVinculacionAntecedentes = :usuarioVinculacionAntecedentes"),
    @NamedQuery(name = "Rcm.findByOficinaAuEstadoList", query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM.codOficinaAutoriza = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficinaRCM.codOficinaAutoriza ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcm.findByOficinaEstadoList", query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) ORDER BY r.codOficinaRCM.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcm.findByFirmaDigital",
            query = "SELECT r FROM Rcm r WHERE r.codOficinaRCM.codOficina = :codOficina AND r.estadoProceso.codEstados IN (:estados) AND r.tipoEventoRCx.codTipoEventoRCx IN (:eventos) AND r.fechaHoraFirmaDigital IS NOT NULL ORDER BY r.codOficinaRCM.codOficina ASC, r.fechaInscripcion"),
    @NamedQuery(name = "Rcm.findByCapturaHuellaFirma",
            query = "SELECT r FROM Rcm r WHERE r.tipoEventoRCx.codTipoEventoRCx IN(:listaTipoEvento)  and r.estadoProceso.codEstados=:estadoProceso and r.codOficinaRCM.codOficina=:codOficina ORDER BY r.codOficinaRCM, r.fechaInscripcion"),
    
    @NamedQuery(name = "Rcm.findPendienteGed", query = "SELECT r FROM Rcm r WHERE r.fechaHoraFirmaDigital IS NOT NULL and r.imagenRegistroDigital IS NULL"),
    @NamedQuery(name = "Rcm.findByUsuarioOficinaEstado", query = "SELECT r FROM Rcm r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.codOficinaRCM = :oficina"),
    @NamedQuery(name = "Rcm.findByEstadoEventoTipoOfi", query = "SELECT r FROM Rcm r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficinaRCM.tipoOficina.tipoOficina = :tipoOficina"),
    @NamedQuery(name = "Rcm.findByUsuarioEstado", query = "SELECT r FROM Rcm r WHERE r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso)"), 
    @NamedQuery(name = "Rcm.findByEstadoEventoOficina", query = "SELECT r FROM Rcm r WHERE r.estadoProceso.codEstados in (:estadoProceso) and r.tipoEventoRCx.codTipoEventoRCx in (:tipoEventoRCx) and r.codOficinaRCM.codOficina IN (:oficinas)"),
    //HU-86: Comienzo
    @NamedQuery(name = "Rcm.findByOficinaUsuarioEstadoEdicionSeriales", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.usuario = :usuario AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)"),
    @NamedQuery(name = "Rcm.findByOficinaEstadoEdicionSeriales", query = "SELECT r FROM Rcm r JOIN FETCH r.tipoEventoRCx WHERE r.codOficinaRCM = :oficina AND r.estadoProceso IN (:estadoProceso) AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento)")
	//HU-86: Fin
	})

public class Rcm implements Serializable, Cloneable {

    private static final long serialVersionUID = 11000002L;

    @Column(name = "serial")
    private String serial;

    @Column(name = "fechaInscripcion")
    @Temporal(TemporalType.DATE)
    private Date fechaInscripcion;

    @Column(name = "fechaCelebracionMatrimonio")
    @Temporal(TemporalType.DATE)
    private Date fechaCelebracionMatrimonio;

    @Column(name = "entidadQueAcredita")
    private String entidadQueAcredita;

    @Column(name = "otra")
    private String otra;

    @Column(name = "primerApellidoContrayente")
    private String primerApellidoContrayente;

    @Column(name = "segundoApellidoContrayente")
    private String segundoApellidoContrayente;

    @Column(name = "primerNombreContrayente")
    private String primerNombreContrayente;

    @Column(name = "segundoNombreContrayente")
    private String segundoNombreContrayente;

    @Column(name = "numDocContrayente")
    private String numDocContrayente;

    @Column(name = "primerApellidoDeLaContrayente")
    private String primerApellidoDeLaContrayente;

    @Column(name = "segundoApellidoDeLaContrayente")
    private String segundoApellidoDeLaContrayente;

    @Column(name = "primerNombreDeLaContrayente")
    private String primerNombreDeLaContrayente;

    @Column(name = "segundoNombreDeLaContrayente")
    private String segundoNombreDeLaContrayente;

    @Column(name = "numDocDeLaContrayente")
    private String numDocDeLaContrayente;

    @Column(name = "tipoDeclarante")
    private String tipoDeclarante;

    @Column(name = "numDocDeclarante")
    private String numDocDeclarante;

    @Column(name = "primerApellidoDenunciante")
    private String primerApellidoDenunciante;

    @Column(name = "segundoApellidoDenunciante")
    private String segundoApellidoDenunciante;

    @Column(name = "primerNombreDenunciante")
    private String primerNombreDenunciante;

    @Column(name = "segundoNombreDenunciante")
    private String segundoNombreDenunciante;

    @Column(name = "numeDocAntecedente")
    private String numeDocAntecedente;

    @Column(name = "numNotaria")
    private String numNotaria;

    @Column(name = "numEscritura")
    private String numEscritura;

    @Column(name = "fechaOtorgamientoEscritura")
    @Temporal(TemporalType.DATE)
    private Date fechaOtorgamientoEscritura;

    @Column(name = "funcionarioQueAutoriza")
    private String funcionarioQueAutoriza;

    @Column(name = "notas")
    private String notas;

    @Column(name = "notasIRG")
    private String notasIRG;

    @Column(name = "fechaNacElContrayente")
    @Temporal(TemporalType.DATE)
    private Date fechaNacElContrayente;

    @Column(name = "fechaNacLaContrayente")
    @Temporal(TemporalType.DATE)
    private Date fechaNacLaContrayente;

    @Column(name = "inconsistenciaNombresDenunciante")
    private Boolean inconsistenciaNombresDenunciante;

    @Column(name = "incosistenciaNombresElContrayente")
    private Boolean incosistenciaNombresElContrayente;

    @Column(name = "incosistenciaNombresLaContrayente")
    private Boolean incosistenciaNombresLaContrayente;

    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "ipUsuario")
    private String ipUsuario;

    @Column(name = "tomo")
    private Integer tomo;

    @Column(name = "folio")
    private Integer folio;

    @Column(name = "fechaCelebracionMatrimonioINV")
    private String fechaCelebracionMatrimonioINV;

    @Column(name = "fechaInscripcionINV")
    private String fechaInscripcionINV;

    @Column(name = "fechaOtorgamientoEscrituraINV")
    private String fechaOtorgamientoEscrituraINV;

    @Column(name = "fechaNacElContrayenteINV")
    private String fechaNacElContrayenteINV;

    @Column(name = "fechaNacLaContrayenteINV")
    private String fechaNacLaContrayenteINV;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idRCM")
    private Integer idRCM;
                   

    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;

    @JoinColumn(name = "estadoProceso", referencedColumnName = "codEstados")
    @ManyToOne(fetch = FetchType.EAGER)
    private Estados estadoProceso;

    @JoinColumn(name = "claseDocContrayente", referencedColumnName = "claseDoc")
    @ManyToOne
    private ClaseDoc claseDocContrayente;

    @JoinColumn(name = "claseDocDeclarante", referencedColumnName = "claseDoc")
    @ManyToOne
    private ClaseDoc claseDocDeclarante;

    @JoinColumn(name = "claseDocDeLaContrayente", referencedColumnName = "claseDoc")
    @ManyToOne
    private ClaseDoc claseDocDeLaContrayente;

    @JoinColumn(name = "claseMatrimonio", referencedColumnName = "codClaseMatrimonio")
    @ManyToOne
    private ClaseMatrimonio claseMatrimonio;

    @JoinColumn(name = "codOficinaRCM", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina codOficinaRCM;

    @JoinColumn(name = "deptoCelebracion", referencedColumnName = "codDepto")
    @ManyToOne
    private Depto deptoCelebracion;

    @JoinColumn(name = "entidadCapitulaciones", referencedColumnName = "codOficina")
    @ManyToOne
    private Oficina entidadCapitulaciones;

    @Column(name = "descripcionEntidadCapitulaciones")
    private String entidadCapitulacionesDescripcion;

    @JoinColumn(name = "mpioCelebracion", referencedColumnName = "codMpio")
    @ManyToOne
    private Mpio mpioCelebracion;

    @JoinColumn(name = "paisCelebracion", referencedColumnName = "codPais")
    @ManyToOne
    private Pais paisCelebracion;

    @Column(name = "imagen")
    private String imagen;

    @Column(name = "lote")
    private String lote;

    @Column(name = "fechaDigitalizacion")
    @Temporal(TemporalType.DATE)
    private Date fechaDigitalizacion;

    @Column(name = "usuarioImagen")
    private String usuarioImagen;

    @Column(name = "origenRegistroPost")
    private String origenRegistroPost;

    @JoinColumn(name = "tipoDeclaranteJuridico", referencedColumnName = "codTipoDeclaranteJuridico")
    @ManyToOne
    private TipoDeclaranteJuridico tipoDeclaranteJuridico;

    @JoinColumn(name = "tipoDocAntecedente", referencedColumnName = "codTipoDocAntecedente")
    @ManyToOne
    private TipoDocAntecedente tipoDocAntecedente;

    @JoinColumn(name = "claseEntidadQueAcreditaMatrimonio", referencedColumnName = "tipoOficina")
    @ManyToOne
    private TipoOficina claseEntidadQueAcreditaMatrimonio;

    @OneToMany(mappedBy = "rcm", fetch = FetchType.EAGER)
    @Fetch(value = FetchMode.SUBSELECT)
    private List<HijoLegitimo> hijosLegitimos;

    @Transient
    private List<String> errorHijoLegitimado;

    @Column(name = "camposInconsistencia")
    private String camposInconsistencia;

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

    @Column(name = "observacionFirmaDigital")
    private String observacionFirmaDigital;
    
    @Column(name = "fechaHoraObservacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraObservacion;
    
    @Column(name = "numeroPreparacionRegistro")
    private String numeroPreparacionRegistro;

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
    
    @Column(name = "datosHijosLegitimados1")
    private String datosHijosLegitimados1;
    @Column(name = "datosHijosLegitimados2")
    private String datosHijosLegitimados2;
    @Column(name = "datosHijosLegitimados3")
    private String datosHijosLegitimados3;
    @Column(name = "datosHijosLegitimados4")
    private String datosHijosLegitimados4;
    @Column(name = "datosHijosLegitimados5")
    private String datosHijosLegitimados5;
    @Column(name = "datosHijosLegitimados6")
    private String datosHijosLegitimados6;
    @Column(name = "datosHijosLegitimados7")
    private String datosHijosLegitimados7;
    @Column(name = "datosHijosLegitimados8")
    private String datosHijosLegitimados8;
    @Column(name = "hijosAdicionales")
    private String hijosAdicionales;
    
    public Rcm() {
    }

    public Rcm(Integer idRCM) {
        this.idRCM = idRCM;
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

    public Date getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }

    public void setFechaCelebracionMatrimonio(Date fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }

    public String getEntidadQueAcredita() {
        return entidadQueAcredita;
    }

    public void setEntidadQueAcredita(String entidadQueAcredita) {
        this.entidadQueAcredita = entidadQueAcredita;
    }

    public String getOtra() {
        return otra;
    }

    public void setOtra(String otra) {
        this.otra = otra;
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

    public String getNumDocDeclarante() {
        return numDocDeclarante;
    }

    public void setNumDocDeclarante(String numDocDeclarante) {
        this.numDocDeclarante = numDocDeclarante;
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

    public String getNumeDocAntecedente() {
        return numeDocAntecedente;
    }

    public void setNumeDocAntecedente(String numeDocAntecedente) {
        this.numeDocAntecedente = numeDocAntecedente;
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

    public String getFuncionarioQueAutoriza() {
        return funcionarioQueAutoriza;
    }

    public void setFuncionarioQueAutoriza(String funcionarioQueAutoriza) {
        this.funcionarioQueAutoriza = funcionarioQueAutoriza;
    }

    public String getNotas() {
        return notas;
    }

    public String getNotasIRG() {
        return notasIRG;
    }

    public void setNotasIRG(String notasIRG) {
        this.notasIRG = notasIRG;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Date getFechaNacElContrayente() {
        return fechaNacElContrayente;
    }

    public void setFechaNacElContrayente(Date fechaNacElContrayente) {
        this.fechaNacElContrayente = fechaNacElContrayente;
    }

    public Date getFechaNacLaContrayente() {
        return fechaNacLaContrayente;
    }

    public void setFechaNacLaContrayente(Date fechaNacLaContrayente) {
        this.fechaNacLaContrayente = fechaNacLaContrayente;
    }

    public String getFechaCelebracionMatrimonioINV() {
        return fechaCelebracionMatrimonioINV;
    }

    public void setFechaCelebracionMatrimonioINV(String fechaCelebracionMatrimonioINV) {
        this.fechaCelebracionMatrimonioINV = fechaCelebracionMatrimonioINV;
    }

    public String getFechaInscripcionINV() {
        return fechaInscripcionINV;
    }

    public void setFechaInscripcionINV(String fechaInscripcionINV) {
        this.fechaInscripcionINV = fechaInscripcionINV;
    }

    public String getFechaOtorgamientoEscrituraINV() {
        return fechaOtorgamientoEscrituraINV;
    }

    public void setFechaOtorgamientoEscrituraINV(String fechaOtorgamientoEscrituraINV) {
        this.fechaOtorgamientoEscrituraINV = fechaOtorgamientoEscrituraINV;
    }

    public String getFechaNacElContrayenteINV() {
        return fechaNacElContrayenteINV;
    }

    public void setFechaNacElContrayenteINV(String fechaNacElContrayenteINV) {
        this.fechaNacElContrayenteINV = fechaNacElContrayenteINV;
    }

    public String getFechaNacLaContrayenteINV() {
        return fechaNacLaContrayenteINV;
    }

    public void setFechaNacLaContrayenteINV(String fechaNacLaContrayenteINV) {
        this.fechaNacLaContrayenteINV = fechaNacLaContrayenteINV;
    }

    public Boolean getInconsistenciaNombresDenunciante() {
        return inconsistenciaNombresDenunciante;
    }

    public void setInconsistenciaNombresDenunciante(Boolean inconsistenciaNombresDenunciante) {
        this.inconsistenciaNombresDenunciante = inconsistenciaNombresDenunciante;
    }

    public Boolean getIncosistenciaNombresElContrayente() {
        return incosistenciaNombresElContrayente;
    }

    public void setIncosistenciaNombresElContrayente(Boolean incosistenciaNombresElContrayente) {
        this.incosistenciaNombresElContrayente = incosistenciaNombresElContrayente;
    }

    public Boolean getIncosistenciaNombresLaContrayente() {
        return incosistenciaNombresLaContrayente;
    }

    public void setIncosistenciaNombresLaContrayente(Boolean incosistenciaNombresLaContrayente) {
        this.incosistenciaNombresLaContrayente = incosistenciaNombresLaContrayente;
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

    public Integer getIdRCM() {
        return idRCM;
    }

    public void setIdRCM(Integer idRCM) {
        this.idRCM = idRCM;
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

    public ClaseDoc getClaseDocContrayente() {
        return claseDocContrayente;
    }

    public void setClaseDocContrayente(ClaseDoc claseDocContrayente) {
        this.claseDocContrayente = claseDocContrayente;
    }

    public ClaseDoc getClaseDocDeclarante() {
        return claseDocDeclarante;
    }

    public void setClaseDocDeclarante(ClaseDoc claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
    }

    public ClaseDoc getClaseDocDeLaContrayente() {
        return claseDocDeLaContrayente;
    }

    public void setClaseDocDeLaContrayente(ClaseDoc claseDocDeLaContrayente) {
        this.claseDocDeLaContrayente = claseDocDeLaContrayente;
    }

    public ClaseMatrimonio getClaseMatrimonio() {
        return claseMatrimonio;
    }

    public void setClaseMatrimonio(ClaseMatrimonio claseMatrimonio) {
        this.claseMatrimonio = claseMatrimonio;
    }

    public Oficina getCodOficinaRCM() {
        return codOficinaRCM;
    }

    public void setCodOficinaRCM(Oficina codOficinaRCM) {
        this.codOficinaRCM = codOficinaRCM;
    }

    public Depto getDeptoCelebracion() {
        return deptoCelebracion;
    }

    public void setDeptoCelebracion(Depto deptoCelebracion) {
        this.deptoCelebracion = deptoCelebracion;
    }

    public Oficina getEntidadCapitulaciones() {
        return entidadCapitulaciones;
    }

    public void setEntidadCapitulaciones(Oficina entidadCapitulaciones) {
        this.entidadCapitulaciones = entidadCapitulaciones;
    }

    public String getEntidadCapitulacionesDescripcion() {
        return entidadCapitulacionesDescripcion;
    }

    public void setEntidadCapitulacionesDescripcion(String entidadCapitulacionesDescripcion) {
        this.entidadCapitulacionesDescripcion = entidadCapitulacionesDescripcion;
    }

    public Mpio getMpioCelebracion() {
        return mpioCelebracion;
    }

    public void setMpioCelebracion(Mpio mpioCelebracion) {
        this.mpioCelebracion = mpioCelebracion;
    }

    public Pais getPaisCelebracion() {
        return paisCelebracion;
    }

    public void setPaisCelebracion(Pais paisCelebracion) {
        this.paisCelebracion = paisCelebracion;
    }

    public TipoDeclaranteJuridico getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    public void setTipoDeclaranteJuridico(TipoDeclaranteJuridico tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    public TipoDocAntecedente getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    public TipoOficina getClaseEntidadQueAcreditaMatrimonio() {
        return claseEntidadQueAcreditaMatrimonio;
    }

    public void setClaseEntidadQueAcreditaMatrimonio(TipoOficina claseEntidadQueAcreditaMatrimonio) {
        this.claseEntidadQueAcreditaMatrimonio = claseEntidadQueAcreditaMatrimonio;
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

    public String getUsuarioImagen() {
        return usuarioImagen;
    }

    public void setUsuarioImagen(String usuarioImagen) {
        this.usuarioImagen = usuarioImagen;
    }

    /**
     * @return the hijosLegitimos
     */
    public List<HijoLegitimo> getHijosLegitimos() {
        return hijosLegitimos;
    }

    /**
     * @param hijosLegitimos the hijosLegitimos to set
     */
    public void setHijosLegitimos(List<HijoLegitimo> hijosLegitimos) {
        this.hijosLegitimos = hijosLegitimos;
    }

    public List<String> getErrorHijoLegitimado() {
        return errorHijoLegitimado;
    }

    public void setErrorHijoLegitimado(List<String> errorHijoLegitimado) {
        this.errorHijoLegitimado = errorHijoLegitimado;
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
    
    public void setNumeroPreparacionRegistro(String numeroPreparacionRegistro) {
        this.numeroPreparacionRegistro = numeroPreparacionRegistro;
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

    public String getHijosAdicionales() {
        return hijosAdicionales;
    }

    public void setHijosAdicionales(String hijosAdicionales) {
        this.hijosAdicionales = hijosAdicionales;
    }
    
    

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRCM != null ? idRCM.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Rcm)) {
            return false;
        }
        Rcm other = (Rcm) object;
        if ((this.idRCM == null && other.idRCM != null) || (this.idRCM != null && !this.idRCM.equals(other.idRCM))) {
            return false;
        }
        return true;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Rcm[ idRCM=" + idRCM + " ]";
    }

}
