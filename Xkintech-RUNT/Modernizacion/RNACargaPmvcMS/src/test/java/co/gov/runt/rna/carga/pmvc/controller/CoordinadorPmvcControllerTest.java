package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.service.implementation.CoordinarModernizacionService;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria CoordinadorPmvcController
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class CoordinadorPmvcControllerTest {
  @InjectMocks private CoordinadorPmvcController coordinadorPmvcController;
  @Mock private CoordinarModernizacionService coordinarModernizacionService;

  @Test
  @DisplayName("Coordinar validaciones CREI Carga")
  void coordinarValCreiCarga() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValCreiCarga(anyLong()))
        .thenReturn(Collections.singletonList(getRespuesta()));

    List<RespuestaValidacion> respuesta = coordinadorPmvcController.coordinarValCreiCarga(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("Coordinar validaciones CREI Carga")
  void coordinarValCreiCargaFallido() throws ErrorGeneralException {

    when(coordinarModernizacionService.coordinarValCreiCarga(anyLong()))
        .thenThrow(new ErrorGeneralException("Error en validacion Val Crei Carga"));

    Throwable exception =
        Assertions.assertThrows(
            ErrorGeneralException.class, () -> coordinadorPmvcController.coordinarValCreiCarga(1L));

    Assertions.assertEquals("Error en validacion Val Crei Carga", exception.getMessage());
  }

  private RespuestaValidacion getRespuesta() {
    RespuestaValidacion respuesta = new RespuestaValidacion();
    respuesta.setIdValidacion(123);

    return respuesta;
  }

  @Test
  @DisplayName("CUR0565 - Coordinar validaciones transversales solicitud PMVC exitoso")
  void coordinarValidacionesTransversalesExitosa() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValidacionesTransversales(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarValidacionesTransversales(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR0566 - Coordinar validaciones Alternativa 1 exitoso")
  void coordinarValRecEcoConRTMSOATExitosa() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValRecEcoConRTMSOAT(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarValRecEcoConRTMSOAT(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName(
      "CUR0567 - oordinar validaciones PMVC con fines de reposición y reconocimiento exitoso")
  void coordinarValRepoRecoExitoso() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValRepoReco(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta = coordinadorPmvcController.coordinarValRepoReco(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName(
      "CUR0568 - Coordinar validaciones PMVC destrucción total por accidente transito con repo"
          + " exitoso")
  void coordinarDestrucTotalRepoExitosa() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarDestrucTotalRepo(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarDestrucTotalRepo(2854L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01113 - Coordinar validaciones Reconocimiento económico sin RTM y SOAT exitoso")
  void coordinarValRecEcoSinRTMSOATExitoso() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValRecEcoSinRTMSOAT(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarValRecEcoSinRTMSOAT(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01114 - Coordinar validaciones PMVC con fines de reposición exitoso")
  void coordinarValFinesReposicionExitoso() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValFinesReposicion(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta = coordinadorPmvcController.coordinarValFinesReposicion(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName(
      "CUR01115 - Coordinar validaciones PMVC destrucción total o perdida con fines de reposición"
          + " exitoso")
  void coordinarValDestrucTotalOPerdExitoso() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValDestrucTotalOPerd(anyLong()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarValDestrucTotalOPerd(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01145 - Coordinar validaciones reposición por hurto exitoso")
  void coordinarValRepoHurtoExitoso() throws ErrorGeneralException {
    when(coordinarModernizacionService.coordinarValRepoHurto(anyLong(), anyString()))
        .thenReturn(Collections.singletonList(getRespuestaValidacion()));

    List<RespuestaValidacion> respuesta =
        coordinadorPmvcController.coordinarValRepoHurto(1L, "20/08/2022");
    assertNotNull(respuesta);
  }

  private RespuestaValidacion getRespuestaValidacion() {
    RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
    respuestaValidacion.setIdValidacion(29);
    respuestaValidacion.setRespuestaValidacionApiCLient(new MensajeCargaOUT(true, "N/A"));
    return respuestaValidacion;
  }
}
