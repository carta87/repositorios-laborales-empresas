package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.utilities.ConstantesUtilidad;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.rna.carga.validador.api.service.implementation.ValidadorGeneralService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria CoordinarModernizacionService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class CoordinarModernizacionServiceTest {

  @InjectMocks private CoordinarModernizacionService coordinarModernizacionService;
  @Mock private SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  @Mock private ValidadorGeneralService validadorGeneralService;

  @Test
  @DisplayName("CUR0565 - Coordinar validaciones transversales solicitud PMVC exitoso")
  void coordinarValidacionesTransversalesExitoso() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValidacionesTransversales(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR0565 - CUR0566-Coordinar validaciones Alternativa 1 exitoso")
  void coordinarValRecEcoConRTMSOATExitoso() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValRecEcoConRTMSOAT(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR0568-Coordinar validaciones Alternativa 5 exitoso")
  void coordinarDestrucTotalRepoExitosa() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarDestrucTotalRepo(2854L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR0568-Coordinar validaciones Alternativa 5 fallido")
  void coordinarDestrucTotalRepoFallido() throws ErrorGeneralException {
    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarDestrucTotalRepo(null);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("Coordinar validaciones CREI Carga")
  void coordinarValCreiCarga() throws ErrorGeneralException {
    Long idSolicitud = 123L;
    RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
    respuestaValidacion.setIdValidacion(123);
    List<RespuestaValidacion> listaRespuestas = new ArrayList<>();
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadanoEntity =
        new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadanoEntity.setId(idSolicitud);
    solicitudProcesoCiudadanoEntity.setPlaca("ABC123");
    Mockito.when(solicitudProcesoCiudadanoRepository.findById(Mockito.any()))
        .thenReturn(Optional.of(solicitudProcesoCiudadanoEntity));
    Mockito.when(
            validadorGeneralService.procesarValidacionesGenerales(Mockito.any(), Mockito.any()))
        .thenReturn(listaRespuestas);
    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValCreiCarga(idSolicitud);
    Assertions.assertNotNull(respuesta);
  }

  @Test
  @DisplayName(
      "CUR01115 -Coordinar validaciones PMVC destrucción total o perdida con fines de reposición"
          + " exitoso")
  void coordinarValDestrucTotalOPerdExitosa() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValDestrucTotalOPerd(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR0567 -Coordinar validaciones Alternativa 2 exitoso")
  void coordinarValRepoHurtoExitosa() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValRepoHurto(1L, "20/08/2022");
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01145  Coordinar validaciones reposición por hurto exitoso")
  void coordinarValRepoRecoExitoso() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta = coordinarModernizacionService.coordinarValRepoReco(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01113 Coordinar validaciones Alternativa 3 exitoso")
  void coordinarValRecEcoSinRTMSOATExitoso() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValRecEcoSinRTMSOAT(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("CUR01114 Coordinar validaciones Alternativa 4 exitoso")
  void coordinarValFinesReposicionExitoso() throws ErrorGeneralException {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(validadorGeneralService.procesarValidacionesGenerales(anyMap(), anyInt()))
        .thenReturn(getRespuestaValidacion());

    List<RespuestaValidacion> respuesta =
        coordinarModernizacionService.coordinarValFinesReposicion(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("Coordinar validaciones CREI Carga - Caso de ID de Solicitud Nulo")
  void coordinarValCreiCargaIdSolicitudNulo() throws ErrorGeneralException {
    List<RespuestaValidacion> respuesta = coordinarModernizacionService.coordinarValCreiCarga(null);
    Assertions.assertNotNull(respuesta);
    Assertions.assertEquals(1, respuesta.size());
    RespuestaValidacion respuestaError = respuesta.get(0);
    Assertions.assertEquals(0, respuestaError.getIdValidacion());
    Assertions.assertEquals(
        ConstantesUtilidad.MSJ_ERROR_CAMPOS_OBLIGATORIOS,
        respuestaError
            .getRespuestaValidacionApiCLient()
            .getMensaje()); // Verificar el mensaje de error
  }

  private SolicitudProcesoCiudadanoEntity getSolicitudProcesoCiudadanoEntity() {
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadanoEntity =
        new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadanoEntity.setPlaca("MBT287");
    return solicitudProcesoCiudadanoEntity;
  }

  private List<RespuestaValidacion> getRespuestaValidacion() {
    RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
    respuestaValidacion.setIdValidacion(29);
    respuestaValidacion.setRespuestaValidacionApiCLient(new MensajeCargaOUT(true, "N/A"));
    return Collections.singletonList(respuestaValidacion);
  }
}
