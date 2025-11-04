package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

public interface IValidacionInvcService {

  /**
   * CUR01246-Validar tipo de servicio para INVC
   *
   * @param idSolicitud identificador de la solicitud
   * @param vin numero de vin
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  MensajeCargaOUT validarTipoServicioVehiculo(Long idSolicitud, String vin)
      throws ErrorGeneralException;

  /**
   * CUR01250-Validar clases de vehículos y tipos de carrocerías para INVC
   *
   * @param idSolicitud
   * @param vin
   * @return
   */
  MensajeCargaOUT validarClasesdeVehCarroceria(Long idSolicitud, String vin)
      throws ErrorGeneralException;
}
