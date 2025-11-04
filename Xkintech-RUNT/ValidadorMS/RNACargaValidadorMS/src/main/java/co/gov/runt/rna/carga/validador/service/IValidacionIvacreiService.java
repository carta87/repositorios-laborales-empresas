package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/** Validaciones IVACREI */
public interface IValidacionIvacreiService {
  /**
   * CUR01308-Validar propiedad del vehiculo
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarPropietarios(Long solicitud) throws ErrorGeneralException;

  /**
   * Validar existencia de una postulación iva crei
   *
   * @param solicitud solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarPostulacionIvacrei(Long solicitud);

  /**
   * CUR01307-Validar el estado del vehiculo de la solicitud
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarEstadoVehiculo(Long solicitud) throws ErrorGeneralException;

  /**
   * CUR01315-Validar Estado TO (Tarjeta Operación)
   *
   * @param idSolicitud identificador solicitud ciudadana
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarTO(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR01309 - Método para validar el tipo de servicio del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarTipoServicio(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR01312 - Validar el numero maximo de vehiculos en los propietarios del vehiculo de la
   * solicitud
   *
   * @param idSolicitud identificador solicitud ciudadana
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarMaxVehiculos(Long idSolicitud) throws ErrorGeneralException;

  /**
   * Metopo para validar el estado del vehiculo matricula cancelada
   *
   * @param solicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarEstadoVehiculoMatriculaCancelada(Long solicitud)
      throws ErrorGeneralException;

  /**
   * CURO1310 - Validar la modalidad del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarModalidad(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CURO1311 - Validar Clase y grupo
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarClaseGrupo(Long idSolicitud) throws ErrorGeneralException;

  /**
   * Metodo para validar el número maximo de beneficios en los propietarios del vehículo de la
   * solicitud
   *
   * @param solicitud id solicitud
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarMaxBeneficios(Long solicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException;

  /**
   * CUR01338-Validar num mox vehiculos CREI pasajeros Matricula Cancelada Este caso de uso permite
   * validar que, para el o los propietarios del vehoculo para el cual se esto generando la
   * solicitud de IVA CREI pasajeros con matrocula cancelada, no tengan un nomero de vehoculos
   * superior al parometro permitido.
   *
   * @param solicitud id solicitud
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarMaxVehiculosCreiPasajerosMatriculaCancelada(Long solicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException;

  /**
   * CUR01283 - Metodo para validar la existencia otras solicitudes de IVA CREI del vehiculo de la
   * solicitud
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarOtrasSolicitudes(Long solicitud) throws ErrorGeneralException;

  /**
   * CUR01314-Validar RUT ante DIAN
   *
   * @param idSolicitud id de la Solicitud
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarRutDian (Long idSolicitud) throws ErrorGeneralException, ElementoNoEncontradoException;
}
