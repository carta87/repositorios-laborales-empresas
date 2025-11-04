package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/** Validaciones IVACREI */
public interface IValidacionCargaExceptuadaService {

  /**
   * CUR01362-Validar existencia otras solicitudes IVA CREI Carga Exceptuada
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarOtrasSolicitudesCargExc(Long solicitud) throws ErrorGeneralException;
  /**
   * CUR01353-Validar estado vehículo carga exceptuada
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarEstadoCargExc(Long solicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException;

  /**
   * CUR01354-Validar modalidad de transporte
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarModalidadCargExc(Long solicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException;
  /**
   * CUR01355-Validar clase y carrocería del vehículo carga exceptuada
   *
   * @param solicitud Número de solicitud ciudadano
   * @return Información sobre la validación ejecutada
   */
  MensajeCargaOUT validarClaseCarroceria(Long solicitud) throws ErrorGeneralException;
}
