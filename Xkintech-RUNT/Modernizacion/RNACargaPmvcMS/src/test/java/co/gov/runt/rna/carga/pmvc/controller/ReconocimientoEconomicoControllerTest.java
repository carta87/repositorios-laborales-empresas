package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.rna.carga.pmvc.service.implementation.ReconocimientoService;
import co.gov.runt.rna.carga.utilidades.jpa.repository.PersonaCiudadanoRepository;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Prueba Unitaria ReconocimientoEconomicoControllerTest
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class ReconocimientoEconomicoControllerTest {

  @InjectMocks
  private ReconocimientoEconomicoController reconocimientoEconomicoController;
  @Mock
  private InformacionUsuario informacionUsuario;
  @Mock
  private ReconocimientoService reconocimientoService;
  @Mock
  private PersonaCiudadanoRepository personaCiudadanoRepository;

  @Test
  @DisplayName("registrar Reconomiento Economico controller Exitoso")
  void registrarReconomientoEconoExitoso() {
    when(reconocimientoService.registrarReconomientoEcono(
        any(DatosSolicitudReconoEconoDTO.class)))
        .thenReturn(new MensajeCargaOUT());

    MensajeCargaOUT respuesta = reconocimientoEconomicoController
        .registrarReconomientoEcono(new DatosSolicitudReconoEconoDTO());
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("consultar adjuntos solicitud Exitoso")
  void consultarAdjuntosSolicitudExitoso() {
    when(reconocimientoService.consultarAdjuntosSolicitud(any())).thenReturn(new MensajeCargaOUT());

    MensajeCargaOUT respuesta = reconocimientoEconomicoController.consultarAdjuntosSolicitud(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("consultar reconocimiento Economico Exitoso")
  void consultarReconoEconoExotoso() {
    when(reconocimientoService.consultarReconoEcono(any()))
        .thenReturn(Collections.singletonList(new InformacionBancariaDTO()));

    List<InformacionBancariaDTO> respuesta = reconocimientoEconomicoController.consultarReconoEcono(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("validar tipo cancelacion Exitoso")
  void validarTipoCancelacionExitoso() {
    when(reconocimientoService.validarTipoCancelacion(any())).thenReturn(new MensajeCargaOUT());

    MensajeCargaOUT respuesta = reconocimientoEconomicoController.validarTipoCancelacion(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("actualizar reconomiento Economico Exitoso")
  void actualizarReconomientoEconoExitoso() {
    when(reconocimientoService.actualizarReconomientoEcono(any())).thenReturn(new MensajeCargaOUT());

    MensajeCargaOUT respuesta = reconocimientoEconomicoController
        .actualizarReconomientoEcono(new DatosSolicitudReconoEconoDTO());
    assertNotNull(respuesta);
  }
}
