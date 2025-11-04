package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.utilidades.dto.ComentarioMTDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;

/**
 * Interfaz con los metodos para gestionar el proceso de modernizacion.
 *
 * @author Cindy Hernández
 */
public interface IModernizacionService {
    /**
     * Logica de negocio para validar los requisitos para la creación de una
     * solicitud de
     * modernizacion
     *
     * @param solicitudModernizacion solicitud de modernizacion
     * @return validaciones
     */
    ValidacionModernizacionOut validarInformacionSolicitud(
            SolicitudModernizacionDTO solicitudModernizacion)
            throws ElementoNoEncontradoException, ErrorGeneralException;

    /**
     * Funcion que permite consultar la información de una solicitud
     *
     * @param id Identificador de la solicitud del ciudadano
     * @return ValidacionModernizacionOutDTO
     */
    ValidacionModernizacionOut consultarInformacionSolicitudXId(final Long id)
            throws ElementoNoEncontradoException;

    /**
     * Logica de negocio para obtener el contenido de la solicitud de modernizacion
     *
     * @author Sergio Guerrero
     * @return InfoRegistrarIncentivoOutDTO
     */
    InfoRegistrarIncentivoOut consultarSolicitudModernizacion(Long id)
            throws ElementoNoEncontradoException;

    /**
     * Logica de negocio para obtener la informacion de una persona por Id
     *
     * @param id identificador
     * @return PropietarioDTO
     * @author Sergio Guerrero
     */
    PropietarioDTO obtenerInfoPersonaById(Long id) throws ElementoNoEncontradoException;

    /**
     * Logica de negocio para obtener el historial de una solicitud en log de procesos.
     *
     * @param id identificador
     * @return List<LogProcesoDTO>
     * @author Sergio Guerrero
     */
    List<LogProcesoDTO> obtenerLogProcesos(Long id) throws ElementoNoEncontradoException;

    /**
     * CUR01125-Logica para consultar los estados rechazados o devueltos que tenido
     * una solicitud.
     *
     * @param idSolicitud Identificador solicitud
     * @return Información log proceso
     * @throws ElementoNoEncontradoException Error en caso de no encontrar el log
     *                                       por ID
     */
    List<LogProcesoDTO> obtenerEstadosDetalleMT(Long idSolicitud)
            throws ElementoNoEncontradoException;

    /**
     * CUR01125-Método para consultar comentarios MT de una solicitud
     *
     * @param idSolicitud identificador de la solicitud
     * @return lista de comentario
     * @throws ElementoNoEncontradoException Error en caso de no encontrar
     *                                       comentarios
     */
    List<ComentarioMTDTO> obtenerComentariosMT(Long idSolicitud) throws ElementoNoEncontradoException;

    /**
     * Metodo para obtener el certificado de cumplimiento por id solicitud
     *
     * @param idPMVC identificador modernizacion
     * @return CertificadoCumplimientoDTO
     */
    CertificadoCumplimientoDTO obtenerCertificadoCumplimientoByIdSolicitud(String idPMVC)
            throws ElementoNoEncontradoException, ErrorGeneralException;

    /**
     * Metodo para desistir solicitud de modernizacion.
     *
     * @param tramiteCiudadanoDTO datos del tramite.
     * @return objecto de la validacion.
     */
    MensajeCargaOUT desistirSolicitud(TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO)
            throws ErrorGeneralException;

    /**
     * Metodo para consultar los bancos.
     *
     * @return lista de bancos.
     */
    List<BancoDTO> consultarBanco();

    /**
     * Metodo para consultar los tipos de cuenta.
     *
     * @return lista de tipos de cuenta.
     */
    List<TipoCuentaDTO> consultarTipoCuenta();

    /**
     * Funcion que permite registrar la solicitud de modernizacion.
     * CUR0571-Registrar solicitud programa modernización vehículos de carga
     * CUR0571- Se modifica para adicionar la funcionalidad de IVA CREI
     *
     * @param validacionModernizacionOut Informacion de la solicitud
     * @return ValidacionModernizacionOut
     */
    public ValidacionModernizacionOut registrarSolicitudModernizacion(ValidacionModernizacionOut validacionModernizacionOut);
}
