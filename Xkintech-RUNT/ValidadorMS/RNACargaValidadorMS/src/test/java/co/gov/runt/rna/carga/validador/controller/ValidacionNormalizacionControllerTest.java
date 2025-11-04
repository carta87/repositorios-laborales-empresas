package co.gov.runt.rna.carga.validador.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.service.IValidacionNormalizacionService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria ValidacionModernizacionController
 *
 * @author Camilo porras
 */
@ExtendWith(MockitoExtension.class)
class ValidacionNormalizacionControllerTest {

  @InjectMocks private ValidacionNormalizacionController controller;
  @Mock private IValidacionNormalizacionService validacionService;

  /**
   * Validacion Servicio validarEstadoVehiculo
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0695")
  void validarEstadoVehiculo() throws ErrorGeneralException {
    Mockito.when(validacionService.validarPropietarios(anyString(), anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarPropietarios("QGP890", 1L);

    validarRespuestaComun(resp);
  }

  /**
   * Validacion Servicio validarNormalizacionCCR
   *
   * @throws ErrorGeneralException excepcion
   */
  @Test
  @DisplayName("Validacion controller CUR01176")
  public void validarNormalizacionCCR() throws ErrorGeneralException {
    Mockito.when(validacionService.validarNormalizacionCCR(anyString(), anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarNormalizacionCCR(1L, "QGP890");
    validarRespuestaComun(resp);
  }

  /**
   * Validacion Servicio validarProcNormalizacionActivo
   *
   * @throws ErrorGeneralException excepcion
   */
  @Test
  @DisplayName("Validacion controller CUR01177")
  public void validarProcNormalizacionActivo() throws ErrorGeneralException {
    Mockito.when(validacionService.validarProcModernizacionActivo(anyString(), anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarProcNormalizacionActivo(1L, "QGP890");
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
