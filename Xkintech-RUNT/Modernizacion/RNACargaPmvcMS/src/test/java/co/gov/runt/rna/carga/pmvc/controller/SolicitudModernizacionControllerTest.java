package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCIn;
import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCOut;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.service.implementation.SolicitudModernizacionService;
import co.gov.runt.rna.carga.utilidades.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudPmvcService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.Collections;
import java.util.List;

import co.gov.runt.utilidades.exception.ErrorGeneralException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria SolicitudModernizacionController
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class SolicitudModernizacionControllerTest {
  @InjectMocks private SolicitudModernizacionController solicitudController;
  @Mock private SolicitudModernizacionService iSolicitudModernizacionService;
  @Mock private ISolicitudPmvcService solicitudService;

  @Test
  @DisplayName("Obtener historirial de una solicitud por id exitoso")
  void obtenerHistorialSolicitud() throws ElementoNoEncontradoException {
    when(iSolicitudModernizacionService.obtenerHistorialSolicitud(anyLong()))
        .thenReturn(Collections.singletonList(getlogProcesoDTO()));

    List<LogProcesoDTO> respuesta = solicitudController.obtenerHistorialSolicitud(1L);
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("Obtener solicitudes PMVC Por Placa EstadosTiposProceso exitoso")
  void getSolicitudesPMVCPorPlacaEstadosTiposProceso()  {
    when(solicitudService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(any()))
        .thenReturn(Collections.singletonList(getSolicitudPMVCOut()));

    List<SolicitudPMVCOut> respuesta =
        solicitudController.obtenerSolicitudPorPLacaEstadosTipoProceso(
            new ConsultaSolicitudPMVCIn());
    assertNotNull(respuesta);
  }

  @Test
  @DisplayName("crear solicitud PMVC exitoso")
  void crearSolicitudPMVCExitoso() throws ErrorGeneralException {
    when(iSolicitudModernizacionService.crearSolicitudPMVC(any()))
            .thenReturn(new CrearSolicitudPMVCOut());

    CrearSolicitudPMVCOut respuesta =
            solicitudController.crearSolicitudPMVC(
                    new CrearSolicitudPMVCIn());
    assertNotNull(respuesta);

  }

  private SolicitudPMVCOut getSolicitudPMVCOut() {
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setIdSolicitud(1235L);
    return solicitudPMVCOut;
  }

  private LogProcesoDTO getlogProcesoDTO() {
    LogProcesoDTO logProcesoDTO = new LogProcesoDTO();
    logProcesoDTO.setFechaCompleta("2019-09-03 08:55:27.000");
    logProcesoDTO.setEstado("RECHAZADA");
    return logProcesoDTO;
  }
}
