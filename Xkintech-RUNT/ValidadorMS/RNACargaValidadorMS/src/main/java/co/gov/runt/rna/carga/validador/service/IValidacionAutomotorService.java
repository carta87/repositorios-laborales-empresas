package co.gov.runt.rna.carga.validador.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.dto.CrearSolicitudINVCIn;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;

/**
 * Interfaz con todos los métodos disponibles para Automotor
 *
 * @since 1.0.0
 */
public interface IValidacionAutomotorService {

  /**
   * Metodo para validar los mensajes de vin y placa
   *
   * @param mensaje
   * @param placa
   * @param vin
   * @return
   */
  public String getMensajeValidarPlacaVin(String mensaje, String placa, String vin)
      throws ElementoNoEncontradoException;

  public MensajeCargaOUT validarDatosSolicitud(CrearSolicitudINVCIn crearSolicitudINVCIn);
}
