package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCIn;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCOut;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;

/**
 * Interfaz con los metodos para gestionar validaciones de los diferentes procesos.
 *
 * @author Deisy Diaz
 */
public interface IValidacionNormalizacionService {

  /**
   * CUR01141-Validar registro del vehículo
   *
   * @param solicitud identificador de la solicitud
   * @return MensajeOut
   */
  MensajeCargaOUT validarRegistroVehiculo(Long solicitud) throws ErrorGeneralException;

  /**
   * CUR01143-Validar tipo de servicio del vehículo
   *
   * @param solicitud identificador de la solicitud
   * @return MensajeOut
   */
  MensajeCargaOUT validarTipoServicioVehiculo(Long solicitud) throws ErrorGeneralException;

  /**
   * CUR0617-Validar fecha de matrícula para normalización.
   *
   * @param solicitud identificador de la solicitud
   * @return MensajeCargaOUT mensaje con respuesta de la validacion
   */
  MensajeCargaOUT validarFechaMatriculaVehiculo(Long solicitud) throws ErrorGeneralException;

  /**
   * CUR0642-Validar que el vehículo NO haya sido objeto de reposición
   *
   * @param placa placa de automotor a consultar
   * @param solicitud identificador de la solicitud
   * @return MensajeOut mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarNoReposicion(String placa, Long solicitud) throws ErrorGeneralException;

  /**
   * CUR01176-Validar placas aptas para normalización por CCR
   *
   * @param nroPlaca placa a validar
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarNormalizacionCCR(String nroPlaca, Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * CUR01144- Validar vehículos mal matriculados
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarVehiculoMalMatriculados(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR0622-Validar vehículo con normalizaciones duplicadas
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarSolicitudDuplicada(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR0695 validar estado vehiculos
   *
   * @param nroPlaca Numero de placa del vehiculo a consultar
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarPropietarios(String nroPlaca, Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * CUR0700 Validar vehículo pendiente de normalizar PMVC - consulta solicitudes normalización por
   * placa y estados solicitud
   *
   * @param solicitudesPNVCIn solicitudes PNVCIn
   * @return Lista solicitudesPNVCOut
   * @throws ErrorGeneralException en caso de error
   */
  List<SolicitudesPNVCOut> getSolEstByPlaca(SolicitudesPNVCIn solicitudesPNVCIn)
      throws ErrorGeneralException;

  /**
   * CUR01177-Validar vehículo en proceso de modernizacio.
   *
   * @param placa identificador de la solicitud
   * @param idSolicitud identificador de la solicitud
   * @return mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarProcModernizacionActivo(String placa, Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * CUR01221-Validar proceso registro inicial
   *
   * @param nroPlaca numero de placa
   * @param idSolicitud identificador de la solicitud
   * @return mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarRegInicial(String nroPlaca, Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException;

  /**
   * CUR00340-Validar existencia de la capacidad de carga
   *
   * @param idSolicitud identificador de la solicitud
   * @return mensaje con respuesta de la validación
   */
  MensajeCargaOUT validarCapacidadCarga(Long idSolicitud) throws ErrorGeneralException;
}
