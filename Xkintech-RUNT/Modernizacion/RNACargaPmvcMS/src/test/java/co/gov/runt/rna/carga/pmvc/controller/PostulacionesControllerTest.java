package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.pmvc.service.implementation.PostulacionesService;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria PostulacionesController
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class PostulacionesControllerTest {

  @InjectMocks private PostulacionesController postulacionesController;
  @Mock private PostulacionesService postulacionesService;

  @Test
  @DisplayName("Obtener historirial de una solicitud por id exitoso")
  void obtenerHistorialSolicitud() throws ElementoNoEncontradoException {
    when(postulacionesService.validarPostulacionActiva(any())).thenReturn(getSolicitudPMVCOut());

    SolicitudPMVCOut respuesta =
        postulacionesController.validarPostulacionActiva(getConsultaSolicitudPMVCIn());
    assertNotNull(respuesta);
  }

  private ConsultaSolicitudPMVCIn getConsultaSolicitudPMVCIn() {
    ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    consultaSolicitudPMVCIn.setPlaca("BHZ955");
    consultaSolicitudPMVCIn.setEstados(Arrays.asList("DP", "A", "D", "DE", "AP"));
    consultaSolicitudPMVCIn.setTiposProcesos(Collections.singletonList("10"));
    return consultaSolicitudPMVCIn;
  }

  private SolicitudPMVCOut getSolicitudPMVCOut() {
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setIdSolicitud(1235L);
    return solicitudPMVCOut;
  }
}
