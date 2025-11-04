package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.utilidades.dto.external.TransLiquidacionOutDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;
import java.util.Stack;

/**
 * Interfaz para establecer metodos de AutorizacionRegIniService
 *
 * @author David Pinillos
 */
public interface IAutorizacionRegIniService {

  /**
   * Metodo para para validar si hay uan tarifa por pagar.
   *
   * @param idSolicitud id de la solicitud de modernizacion.
   * @return  Objeto de validacion.
   */
  MensajeCargaOUT validarTarifa(Long idSolicitud);

  /**
   * Funcion para registrar la autorización de registro inicial.
   * @param autorizacionRegistroInicialDTO datos de la autorización.
   * @return Objeto de registro.
   */
  MensajeCargaOUT registrarAutorizacionRegistroInicial(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO);

  /**
   * Valida que la matricula del vehiculo asociado al usuario se encuentre cancelado.
   * @param placa numero de placa.
   * @return objeto tipo de autorizacion.
   */
  MensajeCargaOUT obtenerTipoAutorizacion(String placa);

  /**
   * Metodo que permite obtener la info automotor segun filtro de busqueda tipoAutorizacion y VIN.
   * @param nroVIN numero de VIN.
   * @return objeto busqueda.
   */
  MensajeCargaOUT buscarAutorizacionRegIni(String nroVIN) throws ErrorGeneralException;

  /**
   * Validaciones del vehiculo nuevo a reponer.
   * @param automotor automotor.
   * @return  Objeto de validacion.
   */
  MensajeCargaOUT realizarValidacionesVIN(InformacionAutomotorDTO automotor) throws ErrorGeneralException, ElementoNoEncontradoException;

  /**
   * Metodo que valdia si la placa de un vehiculo se encuentra en estado cancelada.
   * @param placa numero de placa.
   * @return  Objeto de validacion.
   */
  MensajeCargaOUT validarPlacaCancelada(String placa);

  /**
   * Propietarios del vehiculo al cual se le hara reposicion.
   * @param placa placa numero de placa.
   * @return bjecto de consulta.
   */
  MensajeCargaOUT consultarPropietarios(String placa);

  /**
   * Metodo para consultar informacion propetario.
   *
   * @param infoPropietarioIn informacion propetario.
   * @return  Objeto de consulta.
   */
  MensajeCargaOUT consultaInfoPropietario(InfoPropietarioIn infoPropietarioIn);


  /**
   * Metodo que consulta informacion de locatario.
   *
   * @param infoLocatarioIn informacion locatario
   * @return Objeto de consulta.
   */
  MensajeCargaOUT consultaInfoLocatario(InfoPropietarioIn infoLocatarioIn);


  /**
   * Metodo que recupera la informacion del vehiculo cancelado.
   * @param placa numero de placa.
   * @return  Objeto de consulta.
   */
  MensajeCargaOUT consultarDatosPlacaCancelada(String placa);

  /**
   * Metodo que actualiza los archivos registrados en la tabla SM_SOLAUTREGINIFILES.
   *
   * @param actualizarDocumentosSoporteIn datos para actualizacion.
   * @return objeto de validacion.
   */
  MensajeCargaOUT actualizarDocumentosSoporte(ActualizarDocumentosSoporteIn actualizarDocumentosSoporteIn);

  /**
   * Metodo para validaciones placas canceladas por reposicion.
   *
   * @param autorizacionRegistroInicialDTO datos para actualizar.
   * @return objeto de validacion.
   */
  MensajeCargaOUT validacionesPlacasCanceladasReposicion(AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO);

  /**
   * Metodo consultar los archivos adjutos parametrizados a utilizar en el registro de autorizacion inicial
   *
   * @param solicitudModernizacion datos para la consulta.
   * @return lista acrhivos adjuntos.
   */
  MensajeCargaOUT consultarSoportesSolicitud(SolicitudModernizacionDTO solicitudModernizacion, boolean nuevo);

  /**
   * Mètodo alterno de consulta de anexos de forma paramètrica
   *
   * @param tipoModernizacion tipo modernizacion.
   * @param nroId numero de id
   * @param tipoFTHChasis tipo fth chasis.
   * @return lista archivos.
   */
  List<ArchivoAdjuntoDTO> consultarAnexosSolicitud(String tipoModernizacion, String tipoFTHChasis, Long nroId);

  /**
   * Metodo que recupera la informacion del vehiculo cancelado.
   *
   * @param validarConfiguracion informacion de validacion.
   * @return objecto validacion.
   */
  MensajeCargaOUT consultarDatosPlacaValidada(ValidarConfiguracionDTO validarConfiguracion) throws ErrorGeneralException, ElementoNoEncontradoException;

  /**
   * Ajuste ingreso de la FTH carrocería por el ciudadano.
   * La FTH se debe verificar que se encuentre en estado APROBADA, que esté relacionada a la ficha técnica de homologación de chasis
   * y que la clase de vehículo de la ficha técnica de carrocería sea igual a la clase de vehículo del automotor
   *
   * @param fthChasis fth chasis
   * @param fthManual fth manual
   * @param claseVehiculo clase de vehiculo
   * @param modalidadServicio modalidad servicio.
   * @return objeto de validacion.
   */
  MensajeCargaOUT validarFTHManual(String fthChasis, String fthManual, String claseVehiculo, Long modalidadServicio);

  /**
   * Ajuste ingreso de la FTH carrocería por el ciudadano.
   *
   * @param fthManual fth manual.
   * @return objeto de validacion.
   */
  MensajeCargaOUT consultarFTH(String fthManual);

  /**
   * Metodo para generar la liquidacion de modernizacion.
   *
   * @param idSolicitud identificador solicitud.
   * @return objeto de liquidacion.
   */
  TransLiquidacionOutDTO generarCUPL(Long idSolicitud) throws ErrorGeneralException;
}
