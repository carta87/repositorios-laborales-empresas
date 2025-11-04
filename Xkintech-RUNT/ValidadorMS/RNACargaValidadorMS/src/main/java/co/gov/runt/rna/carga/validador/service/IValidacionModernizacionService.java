package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;

/**
 * Interfaz con los metodos para gestionar validaciones de modernizacion.
 *
 * @author Cindy Hernandez
 */
public interface IValidacionModernizacionService {

  /**
   * CUR0573-Validar medidas cautelares registradas para el automotor seleccionado
   *
   * @param idSolicitud identificador de la solicitud
   * @param nroPlaca numero de placa del automotor
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarMedidasCautelares(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException;

  /**
   * CUR0575-Validar gravámenes a la propiedad para PMVC
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarGravamenes(Long idSolicitud, String nroPlaca) throws ErrorGeneralException;

  /**
   * CUR0579- Logica de negocio para validar peso bruto vehicular para PMVC.
   *
   * @param idSolicitud Identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarPesoBrutoVehicular(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException;

  /**
   * CUR0581- Logica de negocio para validar certificación de motín PMVC.
   *
   * @param idSolicitud Identificador de la solicitud
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarCertificacionMotin(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR0584-Validar número máximo de PMVC Metodo que permite validar si se puede realizar una
   * solicitud por reconocimiento economico
   *
   * @param idSolicitud Identificador de la solicitud
   * @return DTO
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarMaximoSolicitudes(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR0700-Validar vehículo pendiente de normalizar PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return DTO
   * @throws ErrorGeneralException Información en caso de error
   * @throws ElementoNoEncontradoException Información en caso de no encotrar elemento
   */
  MensajeCargaOUT validarVehiculoPendienteNormalizar(Long idSolicitud, String placa)
      throws ElementoNoEncontradoException, ErrorGeneralException;

  /**
   * CUR0701- Validar características básicas vehículo
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarCaracteristicasBasicas(Long idSolicitud, String placa)
      throws ErrorGeneralException;

  /**
   * CUR0586- Logica de negocio para Validar certificación de accidente PMVC.
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   */
  MensajeCargaOUT validarTieneCertificacionAccidente(Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException;

  /**
   * CUR01147-Validar registro de denuncia por hurto
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarDenunciaHurto(Long idSolicitud, String fecha) throws ErrorGeneralException;

  /**
   * Metodo para consultar el número de solicitudes de postulación. por placa y códigos estado
   *
   * @param nroPlaca Numero de placa del vehiculo
   * @param estados estados Postulacion.
   * @return SolicitudPMVCOut
   */
  SolicitudPMVCOut validarPostulacionActiva(String nroPlaca, List<String> estados);

  /**
   * CUR0577-Metodo para consultar clases de vehículos y tipos de carrocerías
   *
   * @param idSolicitud estados Postulacion.
   * @param nroPlaca Numero de placa del vehiculo.
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarClasesdeVehCarroceria(Long idSolicitud, String nroPlaca)
      throws ErrorGeneralException;

  /**
   * CUR01136- Metodo para validar numero maximo de vehiculos PMVC.
   *
   * @param idSolicitud identificador de solicitud.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT validarMaximoVehiculos(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR01271- Metodo consulta la cantidad de vehiculos que tienen entre los propietarios sumarlos y
   * validar si pueden acceder al beneficio CREI.
   *
   * @param idSolicitud identificador de solicitud.
   * @return retorna un MensajeOut de validacion.
   */
  MensajeCargaOUT validarMaximoVehiculosCrei(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR01282- Metodo valida la cantidad maxima de solicitudes crei que pueden sumar entre los
   * propietarios del vehiculo.
   *
   * @param idSolicitud identificador de solicitud.
   * @return retorna un MensajeOut de validacion.
   */
  MensajeCargaOUT validarMaximoSolicitudesCrei(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR0574-Metodo para validar tipo de servicio del vehículo
   *
   * @param idSolicitud identificador de la solicitud
   * @param placa numero de placa del automotor
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarTipoServicioVehiculo(Long idSolicitud, String placa)
      throws ErrorGeneralException;

  /**
   * CUR0585- Validar antiguedad del propietario del vehículo para PMVC
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   */
  MensajeCargaOUT validarAntiguedadVehiculo(Long idSolicitud) throws ErrorGeneralException;

  /**
   * CUR01152-Validar Motivos cancelacion MI vs desintegracion PMVC
   *
   * @param placa Identificador de la solicitud.
   * @param nroTramite Codigo que identifica el tipo de tramite que se esta realizando de
   *     cancelacion de matricula inicial
   * @param nroSolicitud Numero que identifica la solicitud del tramite de cancelacion de matricula
   *     inicial
   * @return Resultado de la validacion.
   */
  MensajeCargaOUT validarMotivosCancelacionMIDesintegracionPMVC(
      String placa, Long nroTramite, Long nroSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException;

  /**
   * CUR01105 - Validar vigencia RTM para PMVC.
   *
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  MensajeCargaOUT validarVigenciaRTM(String tipoModernizacionCodigo, String nroPlaca)
      throws ElementoNoEncontradoException;

  /**
   * CUR0578- Validar transformación de tipo de carrocería realizada al vehículo para PMVC.
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @param placa Placa del vehículo a consultar.
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarTransformacion(Long idSolicitud, String placa)
      throws ErrorGeneralException;

  /**
   * CUR0583- Validar vigencia de amparo del vehículo por SOAT para PMVC
   *
   * @param tipoModernizacionCodigo tipo modernización
   * @param placa Placa del vehículo a consultar.
   * @return MensajeCargaOUT
   */
  MensajeCargaOUT validarVigenciaAmparoVehXSoat(String tipoModernizacionCodigo, String placa)
      throws ErrorGeneralException;

  /**
   * CUR0582- Validar antigüedad del propietario del vehículo para PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   * @throws ErrorGeneralException error aplicación
   * @throws ElementoNoEncontradoException elemento no encontrado
   */
  MensajeCargaOUT validarAntiguedadPropietario(Long idSolicitud) throws ErrorGeneralException, ElementoNoEncontradoException;
}
