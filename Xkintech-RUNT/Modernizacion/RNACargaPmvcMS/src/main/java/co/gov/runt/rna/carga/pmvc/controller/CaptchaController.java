package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rnf.captcha.dto.SimpleCaptchaOutDto;
import co.gov.runt.rnf.captcha.service.ISimpleCaptcha;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase donde se implementan servicios REST para la gestión de captcha
 *
 * @author Carlos Tafur
 */
@RestController
@RequestMapping("captcha")
@RequiredArgsConstructor
public class CaptchaController {
  private final ISimpleCaptcha captchaService;

  /**
   * Generar captcha
   *
   * @return ResponseEntity<SimpleCaptchaOutDto>
   * @throws ElementoNoEncontradoException error elemento no encontrado
   */
  @GetMapping("/generar")
  public ResponseEntity<SimpleCaptchaOutDto> generarSimpleCaptcha()
      throws ElementoNoEncontradoException {
    return ResponseEntity.ok(this.captchaService.generarSimpleCaptcha());
  }
}
