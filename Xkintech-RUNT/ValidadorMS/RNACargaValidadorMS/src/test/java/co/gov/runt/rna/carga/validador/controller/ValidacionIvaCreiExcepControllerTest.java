package co.gov.runt.rna.carga.validador.controller;

import static org.mockito.ArgumentMatchers.anyLong;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.service.IValidacionCargaExceptuadaService;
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
class ValidacionIvaCreiExcepControllerTest {

  @InjectMocks private ValidacionIvaCreiExcepController controller;
  @Mock private IValidacionCargaExceptuadaService iValidacionCargaExceptuadaService;

  @Test
  @DisplayName("Validacion controller CUR01362")
  void validarOtrasSolicitudesCargExcTest() throws ErrorGeneralException {
    Mockito.when(iValidacionCargaExceptuadaService.validarOtrasSolicitudesCargExc(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarOtrasSolicitudesCargExc(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01353")
  void validarEstadoCargExc() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iValidacionCargaExceptuadaService.validarEstadoCargExc(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarEstadoCargExc(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01354")
  void validarModalidadCargExc() throws ErrorGeneralException, ElementoNoEncontradoException {
    Mockito.when(iValidacionCargaExceptuadaService.validarModalidadCargExc(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarModalidadCargExc(1L);

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01355")
  void validarClaseCarroceriaExcTest() throws ErrorGeneralException {
    Mockito.when(iValidacionCargaExceptuadaService.validarClaseCarroceria(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarClaseCarroceria(1L);

    validarRespuestaComun(resp);
  }

  private MensajeCargaOUT getMensajeCargaExitoso() {
    MensajeCargaOUT resp = new MensajeCargaOUT();
    resp.setCodigoResultado(ResultadoLogValidaEnum.EXITOSA.getValor());
    resp.setExitoso(true);
    return resp;
  }

  private void validarRespuestaComun(MensajeCargaOUT resp) {
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(ResultadoLogValidaEnum.EXITOSA.getValor(), resp.getCodigoResultado());
  }
}
