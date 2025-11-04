package co.gov.runt.rna.carga.validador.api.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.validador.api.clients.IPmvcClientFeing;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.api.jpa.repository.ParametroClaveSistemaRepository;
import co.gov.runt.rna.carga.validador.api.service.IValidacionPmvcService;
import co.gov.runt.rna.carga.validador.api.utilities.ConstantesValidadorApiClient;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Implementacion de los metodos para procesar las validaciones
 *
 * @author Carlos Tafur
 */
@Service
@RequiredArgsConstructor
public class ValidacionPmvcService implements IValidacionPmvcService {

  private final IPmvcClientFeing iPmvcClientFeing;
  private final ParametroClaveSistemaRepository parametroClaveSistemaRepository;

  /**
   * Metodo para consultar el número de solicitudes de postulación. por placa y códigos estado
   *
   * @param consultaSolicitudPMVCIn datos para la postulacion
   * @return SolicitudPMVCOut
   */
  @Override
  public SolicitudPMVCOut validarPostulacionActiva(
      ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn) {
    ParametroClaveEntity parametroClaveEntity =
        parametroClaveSistemaRepository.findByClave(
            ConstantesValidadorApiClient.PMVC_VALIDAR_POSTULACION_ACTIVA);
    if (parametroClaveEntity != null && !parametroClaveEntity.getValor().isEmpty()) {
      URI uri = URI.create(parametroClaveEntity.getValor());
      return iPmvcClientFeing.validarPostulacionActiva(uri, consultaSolicitudPMVCIn);
    }
    return null;
  }

  @Override
  public MensajeCargaOUT validarVigenciaRTM(String tipoModernizacionCodigo, String nroPlaca) {
    ParametroClaveEntity parametroClaveEntity =
        parametroClaveSistemaRepository.findByClave(
            ConstantesValidadorApiClient.PMVC_VALIDAR_VIGENCIA_RTM);
    if (parametroClaveEntity != null && !parametroClaveEntity.getValor().isEmpty()) {
      URI uri = URI.create(parametroClaveEntity.getValor());
      return iPmvcClientFeing.validarVigenciaRTM(uri, tipoModernizacionCodigo, nroPlaca);
    }
    return new MensajeCargaOUT(false, null);
  }

  @Override
  public MensajeCargaOUT validarVigenciaSOAT(String tipoModernizacionCodigo, String nroPlaca) {
    ParametroClaveEntity parametroClaveEntity =
        parametroClaveSistemaRepository.findByClave(
            ConstantesValidadorApiClient.PMVC_VALIDAR_VIG_AMPARO_VEHICULO);
    if (parametroClaveEntity != null && !parametroClaveEntity.getValor().isEmpty()) {
      URI uri = URI.create(parametroClaveEntity.getValor());
      return iPmvcClientFeing.validarVigenciaSOAT(uri, tipoModernizacionCodigo, nroPlaca);
    }
    return new MensajeCargaOUT(false, null);
  }

  @Override
  public MensajeCargaOUT validarRutDian(Long idSolicitud) {
    ParametroClaveEntity parametroClaveEntity =
        parametroClaveSistemaRepository.findByClave(
            ConstantesValidadorApiClient.VALIDACION_RUT_DIAN);
    if (parametroClaveEntity != null && !parametroClaveEntity.getValor().isEmpty()) {
      URI uri = URI.create(parametroClaveEntity.getValor());
      return iPmvcClientFeing.validaPersonaDian(uri, idSolicitud);
    }
    return new MensajeCargaOUT(false, null);
  }
}
