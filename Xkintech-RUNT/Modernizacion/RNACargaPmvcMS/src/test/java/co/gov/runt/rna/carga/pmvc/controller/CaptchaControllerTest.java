package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rnf.captcha.dto.SimpleCaptchaOutDto;
import co.gov.runt.rnf.captcha.service.ISimpleCaptcha;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

/**
 * Prueba Unitaria CaptchaController
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class CaptchaControllerTest {

  @InjectMocks private CaptchaController captchaController;
  @Mock private ISimpleCaptcha captchaService;

  @Test
  @DisplayName("Generar captcha")
  void generarSimpleCaptcha() throws ElementoNoEncontradoException {
    SimpleCaptchaOutDto expectedCaptcha = new SimpleCaptchaOutDto();
    expectedCaptcha.setImage("image");
    expectedCaptcha.setValue("value");
    Mockito.when(captchaService.generarSimpleCaptcha()).thenReturn(expectedCaptcha);
    ResponseEntity<SimpleCaptchaOutDto> responseEntity = captchaController.generarSimpleCaptcha();
    SimpleCaptchaOutDto responseCaptcha = responseEntity.getBody();

    Assertions.assertEquals(200, responseEntity.getStatusCodeValue());
    Assertions.assertEquals(expectedCaptcha, responseEntity.getBody());
    Assertions.assertNotNull(responseCaptcha);
    Assertions.assertNotNull(responseCaptcha.getImage());
    Assertions.assertNotNull(responseCaptcha.getValue());
  }
}
