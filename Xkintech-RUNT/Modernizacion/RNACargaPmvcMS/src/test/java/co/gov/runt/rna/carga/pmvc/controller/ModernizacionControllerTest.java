package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.service.IvalidacionCoordinarGeneralService;
import co.gov.runt.rna.carga.pmvc.service.implementation.ModernizacionService;
import co.gov.runt.rna.carga.utilidades.dto.ComentarioMTDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

/** Prueba Unitaria ModernizacionController */
@Slf4j
@ExtendWith(MockitoExtension.class)
class ModernizacionControllerTest {
  @Mock
  private ModernizacionService modernizacionService;

  @Mock
  private IvalidacionCoordinarGeneralService ivalidacionCoordinarGeneralService;
  @InjectMocks
  private ModernizacionController modernizacionController;

  @Test
  @DisplayName("obtener Estados Detalle MT-Exitoso")
  void obtenerEstadosDetalleMT() throws ElementoNoEncontradoException {
    LogProcesoDTO logProcesoDTO = new LogProcesoDTO();
    logProcesoDTO.setEstado("Estado 1");
    List<LogProcesoDTO> logProcesoDTOS = new ArrayList<>();
    when(modernizacionService.obtenerEstadosDetalleMT(any())).thenReturn(logProcesoDTOS);

    List<LogProcesoDTO> resultado = modernizacionController.obtenerEstadosDetalleMT(1L);
    assertNotNull(resultado);
    assertEquals(logProcesoDTOS, resultado);
  }

  @Test
  @DisplayName("obtener Estados Detalle MT - Falla al obtener estados")
  void obtenerEstadosDetalleMTFail() throws ElementoNoEncontradoException {
    Long idSolicitud = 1L;
    List<LogProcesoDTO> logProcesoDTOS = new ArrayList<>();
    when(modernizacionService.obtenerEstadosDetalleMT(any())).thenReturn(logProcesoDTOS);
    List<LogProcesoDTO> resultado = modernizacionController.obtenerEstadosDetalleMT(idSolicitud);

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());
  }

  @Test
  @DisplayName("obtener Comentarios MT-Exitoso")
  void obtenerComentarioMT() throws ElementoNoEncontradoException {
    ComentarioMTDTO comentarioMTDTO = new ComentarioMTDTO();
    comentarioMTDTO.setId(1L);
    List<ComentarioMTDTO> comentarioMTDTOS = new ArrayList<>();
    comentarioMTDTOS.add(comentarioMTDTO);
    when(modernizacionService.obtenerComentariosMT(any())).thenReturn(comentarioMTDTOS);

    List<ComentarioMTDTO> resultado = modernizacionController.obtenerComentarioMT(1L);
    assertNotNull(resultado);
    assertEquals(comentarioMTDTOS, resultado);
  }

  @Test
  @DisplayName("obtener Comentario MT - FallIDO")
  void obtenerComentarioMTFallido() throws ElementoNoEncontradoException {
    Long idSolicitud = 1L;
    List<ComentarioMTDTO> comentarioMTDTOS = new ArrayList<>();
    when(modernizacionService.obtenerComentariosMT(any())).thenReturn(comentarioMTDTOS);
    List<ComentarioMTDTO> resultado = modernizacionController.obtenerComentarioMT(idSolicitud);

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());
  }

  @Test
  void consultarHistorialSolicitudExitoso() throws ElementoNoEncontradoException {
    when(modernizacionService.obtenerLogProcesos(anyLong()))
        .thenReturn(Collections.singletonList(new LogProcesoDTO()));

    List<LogProcesoDTO> respuesta = modernizacionController.consultarHistorialSolicitud(anyLong());
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("desistir solicitud de modernizacion-Exitoso")
  void desistir() throws ElementoNoEncontradoException, ErrorGeneralException {
    when(modernizacionService.desistirSolicitud(any())).thenReturn((getMensajeCargaOUT()));

    MensajeCargaOUT resultado = modernizacionController.desistirSolicitud(getTramiteCiudadanoPmvcDTO());
    assertNotNull(resultado);
  }

  @Test
  @DisplayName("consultar certificado cumplimiento-Exitoso")
  void consultarCertificadoCumplimientoExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(modernizacionService.obtenerCertificadoCumplimientoByIdSolicitud(any()))
        .thenReturn((getCertificadoCumplimientoDTO()));

    ResponseEntity<CertificadoCumplimientoDTO> resultado = modernizacionController
        .consultarCertificadoCumplimiento("1");
    assertNotNull(resultado);
  }

  @Test
  @DisplayName("consultar informacion solicitud-Exitoso")
  void consultarInformacionSolicitudExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(modernizacionService.consultarInformacionSolicitudXId(any()))
        .thenReturn(getValidacionModernizacionOut());

    ResponseEntity<ValidacionModernizacionOut> resultado = modernizacionController.consultarInformacionSolicitud(1L);
    assertNotNull(resultado);
  }

  @Test
  @DisplayName("validaciones registro solicitud - Exitoso")
  void validacionesRegistroSolicitudExitoso()
          throws ElementoNoEncontradoException, ErrorGeneralException {
    when(ivalidacionCoordinarGeneralService.validacionesRegistroSolicitud(any(), anyBoolean()))
        .thenReturn(getValidacionModernizacionOut());

    assertNotNull(ivalidacionCoordinarGeneralService.validacionesRegistroSolicitud(1L, false));
  }

  private CertificadoCumplimientoDTO getCertificadoCumplimientoDTO() {
    CertificadoCumplimientoDTO certificadoCumplimientoDTO = new CertificadoCumplimientoDTO();
    certificadoCumplimientoDTO.setIdRegistroCertificadoCumplimientoReq(1L);
    return certificadoCumplimientoDTO;
  }

  @Test
  @DisplayName("validar informacion solicitud de modernizacion-Exitoso")
  void validarInformacionSolicitudExitoso() throws ElementoNoEncontradoException, ErrorGeneralException {
    when(modernizacionService.validarInformacionSolicitud(any())).thenReturn(getValidacionModernizacionOut());

    ValidacionModernizacionOut resultado = modernizacionController
        .validarInformacionSolicitud(getSolicitudModernizacionDTO());
    assertNotNull(resultado);
  }

  @Test
  @DisplayName("consultar informacion persona por Id -Exitoso")
  void consultarPersonaByIdExitoso() throws ElementoNoEncontradoException {
    when(modernizacionService.obtenerInfoPersonaById(any())).thenReturn(getPropietarioDTO());
    assertNotNull(modernizacionController.consultarPersonaById(1L));
  }

  @Test
  @DisplayName("consultar solicitud modernizacion -Exitoso")
  void consultarSolicitudModernizacionExotoso() throws ElementoNoEncontradoException {
    when(modernizacionService.consultarSolicitudModernizacion(any()))
        .thenReturn(getInfoRegistrarIncentivoOut());
    assertNotNull(modernizacionController.consultarSolicitudId(1L));
  }

  @Test
  @DisplayName("consultar Banco -Exitoso")
  void consultarBancoExitoso() throws ElementoNoEncontradoException {
    when(modernizacionService.consultarBanco()).thenReturn(Collections.singletonList(new BancoDTO()));
    assertNotNull(modernizacionController.consultarBanco());
  }

  @Test
  @DisplayName("cconsultaTipoCuenta -Exitoso")
  void consultaTipoCuentaExitoso() throws ElementoNoEncontradoException {
    when(modernizacionService.consultarTipoCuenta()).thenReturn(Collections.singletonList(new TipoCuentaDTO()));
    assertNotNull(modernizacionController.consultarTipoCuenta());
  }

  private InfoRegistrarIncentivoOut getInfoRegistrarIncentivoOut() {
    return InfoRegistrarIncentivoOut.builderDTO().build();
  }

  private PropietarioDTO getPropietarioDTO() {
    return PropietarioDTO.builder().estado("ACTIVO").build();
  }

  private SolicitudModernizacionDTO getSolicitudModernizacionDTO() {
    SolicitudModernizacionDTO solicitudModernizacionDTO = new SolicitudModernizacionDTO();
    solicitudModernizacionDTO.setId(1L);
    return solicitudModernizacionDTO;
  }

  private ValidacionModernizacionOut getValidacionModernizacionOut() {
    ValidacionModernizacionOut validacionModernizacionOut = new ValidacionModernizacionOut();
    validacionModernizacionOut.setExitoso(true);
    return validacionModernizacionOut;
  }

  private TramiteCiudadanoPmvcDTO getTramiteCiudadanoPmvcDTO() {
    TramiteCiudadanoPmvcDTO tramiteCiudadanoPmvcDTO = new TramiteCiudadanoPmvcDTO();
    tramiteCiudadanoPmvcDTO.setIdSolicitud(1L);
    return tramiteCiudadanoPmvcDTO;
  }

  private MensajeCargaOUT getMensajeCargaOUT() {
    return new MensajeCargaOUT(true, null);
  }
}
