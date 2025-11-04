package co.gov.runt.rna.carga.validador.controller;

import static org.mockito.ArgumentMatchers.anyLong;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.service.IValidacionIvacreiService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ValidacionIvacreiControllerServiceTest {
  @InjectMocks private ValidacionIvacreiController controller;
  @Mock private IValidacionIvacreiService iValidacionIvacreiService;

  @Test
  @DisplayName("Validacion controller CUR01308")
  void validarPropietarios() throws ErrorGeneralException {
    Mockito.when(iValidacionIvacreiService.validarPropietarios(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarPropietarios(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion postulación IVA CREI existente")
  void validarPostulacionExistente() {
    Mockito.when(iValidacionIvacreiService.validarPostulacionIvacrei(anyLong()))
        .thenReturn(getMensajeCargaExitoso());
    MensajeCargaOUT resp = controller.validarExclusionIvaCrei(1L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion postulación IVA CREI existente - No existe")
  void validarPostulacionExistenteFallida() {
    Mockito.when(iValidacionIvacreiService.validarPostulacionIvacrei(anyLong()))
        .thenReturn(getMensajeCargaFallido());
    MensajeCargaOUT resp = controller.validarExclusionIvaCrei(1L);
    validarRespuestaFallida(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01307")
  void validarEstadoVehiculo() throws ErrorGeneralException {
    Mockito.when(iValidacionIvacreiService.validarEstadoVehiculo(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarEstadoVehiculo(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01312")
  void validarMaxVehiculos() throws ErrorGeneralException {
    Mockito.when(iValidacionIvacreiService.validarMaxVehiculos(anyLong()))
        .thenReturn(getMensajeCargaExitoso());
    MensajeCargaOUT resp = controller.validarMaxVehiculos(1L);
    validarRespuestaComun(resp);
  }

  @DisplayName("Validacion controller CUR01313")
  void validarMaxBeneficios() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iValidacionIvacreiService.validarMaxBeneficios(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaxBeneficios(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01338")
  void validarMaxVehiculosPasajeros() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(
            iValidacionIvacreiService.validarMaxVehiculosCreiPasajerosMatriculaCancelada(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaxVehiculosPasajeros(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01339")
  void validarEstadoVehiculoMatriculaCancelada() throws ErrorGeneralException {
    Mockito.when(iValidacionIvacreiService.validarEstadoVehiculoMatriculaCancelada(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarEstadoVehiculoMatriculaCancelada(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01283")
  void validarOtrasSolicitudes() throws ErrorGeneralException {
    Mockito.when(iValidacionIvacreiService.validarOtrasSolicitudes(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarOtrasSolicitudes(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01314")
  void validaPersonaDian() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iValidacionIvacreiService.validarRutDian(anyLong()))
            .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validaPersonaDian(1L);

    validarRespuestaComun(resp);
  }

  private MensajeCargaOUT getMensajeCargaExitoso() {
    MensajeCargaOUT resp = new MensajeCargaOUT();
    resp.setCodigoResultado(ResultadoLogValidaEnum.EXITOSA.getValor());
    resp.setExitoso(true);
    return resp;
  }

  private MensajeCargaOUT getMensajeCargaFallido() {
    MensajeCargaOUT resp = new MensajeCargaOUT();
    resp.setCodigoResultado(ResultadoLogValidaEnum.FALLIDA.getValor());
    resp.setExitoso(false);
    return resp;
  }

  private void validarRespuestaComun(MensajeCargaOUT resp) {
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(ResultadoLogValidaEnum.EXITOSA.getValor(), resp.getCodigoResultado());
  }

  private void validarRespuestaFallida(MensajeCargaOUT resp) {
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(ResultadoLogValidaEnum.FALLIDA.getValor(), resp.getCodigoResultado());
  }
}
