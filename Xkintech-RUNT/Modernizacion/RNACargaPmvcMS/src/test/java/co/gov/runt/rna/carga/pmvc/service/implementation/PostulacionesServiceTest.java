package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.api.service.implementation.ValidacionPmvcService;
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
 * Prueba Unitaria PostulacionesService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class PostulacionesServiceTest {

  @InjectMocks private PostulacionesService postulacionesService;
  @Mock private ValidacionPmvcService validacionPmvcService;

  @Test
  @DisplayName("Obtener historirial de una solicitud por id exitoso")
  void obtenerHistorialSolicitud() throws ElementoNoEncontradoException {
    when(validacionPmvcService.validarPostulacionActiva(any())).thenReturn(getSolicitudPMVCOut());

    SolicitudPMVCOut respuesta =
        postulacionesService.validarPostulacionActiva(getConsultaSolicitudPMVCIn());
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
