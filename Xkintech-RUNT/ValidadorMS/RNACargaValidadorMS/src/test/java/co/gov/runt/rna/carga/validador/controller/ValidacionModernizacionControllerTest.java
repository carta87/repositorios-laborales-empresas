package co.gov.runt.rna.carga.validador.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.utilidades.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.service.IValidacionModernizacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

/**
 * Prueba Unitaria ValidacionModernizacionController
 *
 * @author Cindy Hernandez
 */
@ExtendWith(MockitoExtension.class)
class ValidacionModernizacionControllerTest {

  @InjectMocks private ValidacionModernizacionController controller;
  @Mock private IValidacionModernizacionService validacionModernizacionService;

  /**
   * Validacion Servicio validarGravamenes
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0575")
  void validarGravamenes() throws ErrorGeneralException {
    when(validacionModernizacionService.validarGravamenes(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarGravamenes(1L, "QGP890");

    validarRespuestaComun(resp);
  }

  /**
   * Validacion Servicio validarCaracteristicasBasicas
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0701")
  void validarCaracteristicasBasicas() throws ErrorGeneralException {
    when(validacionModernizacionService.validarCaracteristicasBasicas(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarCaracteristicasBasicas(1L, "GOB11C");

    validarRespuestaComun(resp);
  }

  /**
   * Validacion Servicio validarPesoBrutoVehicular
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0579")
  void validarPesoBrutoVehicular() throws ErrorGeneralException {
    when(validacionModernizacionService.validarPesoBrutoVehicular(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    ResponseEntity<MensajeCargaOUT> resp = controller.validarPesoBrutoVehicular(1L, "GOB11C");
    validarRespuestaComun(resp.getBody());
  }

  /**
   * CUR0584-Validar número máximo de PMVC
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0584")
  void validarMaximoSolicitudes() throws ErrorGeneralException {
    when(validacionModernizacionService.validarMaximoSolicitudes(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaximoSolicitudes(1L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Obtener historirial de una solicitud por id exitoso")
  void obtenerHistorialSolicitud() throws ElementoNoEncontradoException {
    when(validacionModernizacionService.validarPostulacionActiva(anyString(), anyList()))
        .thenReturn(getSolicitudPMVCOut());

    SolicitudPMVCOut respuesta = controller.validarPostulacionActiva(getConsultaSolicitudPMVCIn());
    assertNotNull(respuesta);
  }

  /**
   * Validacion Servicio validarCertifMotin
   *
   * @throws ErrorGeneralException excepcion
   */
  @Test
  @DisplayName("Validacion controller CUR0581")
  void validarCertifMotin() throws ErrorGeneralException {
    when(validacionModernizacionService.validarCertificacionMotin(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    ResponseEntity<MensajeCargaOUT> resp = controller.validarCertifMotin(1L);
    validarRespuestaComun(resp.getBody());
  }

  /**
   * Validacion si tiene certificacion de accidente.
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR0581")
  void validarTieneCertificacionAccidente()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    when(validacionModernizacionService.validarTieneCertificacionAccidente(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    ResponseEntity<MensajeCargaOUT> resp = controller.validarTieneCertificacionAccidente(1L);
    validarRespuestaComun(resp.getBody());
  }

  /**
   * Validacion Servicio validarDenunciaHurto
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion controller CUR01147")
  void validarDenunciaHurto() throws ErrorGeneralException {
    when(validacionModernizacionService.validarDenunciaHurto(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarDenunciaHurto(1L, "12-11-10");
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR0577")
  void validarClasesdeVehCarroceria() throws ErrorGeneralException {
    when(validacionModernizacionService.validarClasesdeVehCarroceria(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarClasesdeVehCarroceria(1L, "QGP890");

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("validar numero maximo de vehiculos PMVC - CUR01136")
  void validarMaximoVehiculosExitoso() throws ErrorGeneralException {
    when(validacionModernizacionService.validarMaximoVehiculos(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaximoVehiculos(428410L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validar numero máximo de vehiculos IVA CREI Carga - CUR01271")
  void validarMaximoVehiculosCreiExitoso() throws ErrorGeneralException {
    when(validacionModernizacionService.validarMaximoVehiculosCrei(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaximoVehiculosCrei(495959L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR0574")
  void validarTipoServicioVehiculo() throws ErrorGeneralException {
    when(validacionModernizacionService.validarTipoServicioVehiculo(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarTipoServicioVehiculo(1L, "QGP890");

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validar número máximo de solicitudes IVA CREI Carga. - CUR01282")
  void validarMaximoSolicitudesCreiExitoso() throws ErrorGeneralException {
    when(validacionModernizacionService.validarMaximoSolicitudesCrei(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMaximoSolicitudesCrei(1L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR0585")
  void validarAntiguedadVehiculo() throws ErrorGeneralException {
    when(validacionModernizacionService.validarAntiguedadVehiculo(anyLong()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarAntiguedadVehiculo(1L);
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validar vigencia RTM para PMVC - CUR01105")
  void validarVigenciaRTMExitoso() throws ElementoNoEncontradoException {
    when(validacionModernizacionService.validarVigenciaRTM(anyString(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarVigenciaRTM("MODERNIZACION", "1");
    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR0578")
  void validarTransformacion() throws ErrorGeneralException {
    when(validacionModernizacionService.validarTransformacion(anyLong(), anyString()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarTransformacion(1L, "QGP890");

    validarRespuestaComun(resp);
  }

  @Test
  @DisplayName("Validacion controller CUR01152")
  void validarMotivosCancelacion()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    when(validacionModernizacionService.validarMotivosCancelacionMIDesintegracionPMVC(
            any(), any(), any()))
        .thenReturn(getMensajeCargaExitoso());

    MensajeCargaOUT resp = controller.validarMotivosCancelacion("ABC123", 1234L, 123L);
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

  private SolicitudPMVCOut getSolicitudPMVCOut() {
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setIdSolicitud(1235L);
    return solicitudPMVCOut;
  }

  private ConsultaSolicitudPMVCIn getConsultaSolicitudPMVCIn() {
    ConsultaSolicitudPMVCIn ConsultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    ConsultaSolicitudPMVCIn.setPlaca("BHZ955");
    ConsultaSolicitudPMVCIn.setEstados(Arrays.asList("DP", "A", "D", "DE", "AP"));
    ConsultaSolicitudPMVCIn.setTiposProcesos(Collections.singletonList("10"));
    return ConsultaSolicitudPMVCIn;
  }
}
