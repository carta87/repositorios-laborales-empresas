package co.gov.runt.rna.carga.validador.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.validador.api.clients.IPmvcClientFeing;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.api.jpa.repository.ParametroClaveSistemaRepository;
import co.gov.runt.rna.carga.validador.api.service.implementation.ValidacionPmvcService;
import co.gov.runt.rna.carga.validador.api.utilities.ConstantesValidadorApiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria ValidacionPmvcService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class ValidacionPmvcServiceTest {

  @InjectMocks private ValidacionPmvcService validacionPmvcService;
  @Mock private IPmvcClientFeing iPmvcClientFeing;
  @Mock private ParametroClaveSistemaRepository parametroClaveSistemaRepository;

  @Test
  @DisplayName("validar postulacion activa Exitoso")
  void validarPostulacionActivaActivaExitoso() {
    when(parametroClaveSistemaRepository.findByClave(anyString()))
        .thenReturn(
            getParametroClaveEntity(
                ConstantesValidadorApiClient.PMVC_VALIDAR_POSTULACION_ACTIVA,
                "http://localhost:8080/validarPostulacionActiva"));
    when(iPmvcClientFeing.validarPostulacionActiva(any(), any()))
        .thenReturn(new SolicitudPMVCOut());

    assertNotNull(validacionPmvcService.validarPostulacionActiva(new ConsultaSolicitudPMVCIn()));
  }

  @Test
  @DisplayName("validar vigencia revicion tecnomecanica Exitoso")
  void validarVigenciaRtmExitosa() {
    when(parametroClaveSistemaRepository.findByClave(anyString()))
        .thenReturn(
            getParametroClaveEntity(
                ConstantesValidadorApiClient.PMVC_VALIDAR_VIGENCIA_RTM,
                "http://localhost:8080/validarVigenciaRTM"));
    when(iPmvcClientFeing.validarVigenciaRTM(any(), any(), anyString()))
        .thenReturn((new MensajeCargaOUT(Boolean.TRUE, null)));

    assertNotNull(validacionPmvcService.validarVigenciaRTM("DESINTF_REPO", "ABC123"));
  }

  @Test
  @DisplayName("validar vigencia soat Exitoso")
  void validarVigenciaSoatExitosa() {
    when(parametroClaveSistemaRepository.findByClave(anyString()))
        .thenReturn(
            getParametroClaveEntity(
                ConstantesValidadorApiClient.PMVC_VALIDAR_VIG_AMPARO_VEHICULO,
                "http://localhost:8080/validarVigenciaSOAT"));
    when(iPmvcClientFeing.validarVigenciaSOAT(any(), any(), anyString()))
        .thenReturn((new MensajeCargaOUT(Boolean.TRUE, null)));

    assertNotNull(validacionPmvcService.validarVigenciaSOAT("RECON_ECO_SIN_TRM_SOAT", "ABC456"));
  }

  private ParametroClaveEntity getParametroClaveEntity(String clave, String valor) {
    ParametroClaveEntity parametroClaveEntity = new ParametroClaveEntity();
    parametroClaveEntity.setClave(clave);
    parametroClaveEntity.setValor(valor);
    return parametroClaveEntity;
  }
}
