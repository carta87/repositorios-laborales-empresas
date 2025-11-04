package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.jpa.entity.LogProcesoEntity;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.mapper.LogProcesoMapper;
import co.gov.runt.rna.carga.utilidades.jpa.repository.LogProcesoRepository;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.Collections;
import java.util.Date;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria SolicitudServiceTest
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class SolicitudModernizacionServiceTest {

  @InjectMocks private SolicitudModernizacionService solicitudPmvcService;
  @Mock private LogProcesoRepository logProcesoRepository;
  @Spy private LogProcesoMapper logProcesoMapper = Mappers.getMapper(LogProcesoMapper.class);

  @Test
  @DisplayName("Consulta los estados que ha tenido una solicitud. - Exitosa")
  void obtenerHistorialSolicitudExitosa() throws ElementoNoEncontradoException {
    when(logProcesoRepository.obtenerLogProcesos(anyLong()))
        .thenReturn(Collections.singletonList(getLogProcesoEntityList()));
    Assertions.assertNotNull(solicitudPmvcService.obtenerHistorialSolicitud(Mockito.anyLong()));
  }

  @Test
  @DisplayName("Consulta los estados que ha tenido una solicitud. - Excepcion")
  void obtenerHistorialSolicitudExcepcion() throws ElementoNoEncontradoException {
    when(logProcesoRepository.obtenerLogProcesos(anyLong())).thenReturn(null);

    Assertions.assertNull(solicitudPmvcService.obtenerHistorialSolicitud(anyLong()));
  }


  private LogProcesoEntity getLogProcesoEntityList() {
    LogProcesoEntity logProcesoEntity = new LogProcesoEntity();
    logProcesoEntity.setIdSolicitud(397027L);
    logProcesoEntity.setFechaProceso(new Date());
    return logProcesoEntity;
  }
}
