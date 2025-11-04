package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.jpa.entity.LogValidaEntity;
import co.gov.runt.rna.carga.pmvc.library.dto.MotivoRechazoDTO;
import co.gov.runt.rna.carga.pmvc.library.mapper.LogValidacionMapper;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria LogValidacionController
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class LogValidacionControllerTest {

  @InjectMocks private LogValidacionController logValidacionController;
  @Mock private ILogValidacionService iLogValidacionService;
  @Mock private LogValidacionMapper logValidacionMapper;

  @Test
  @DisplayName("Obtener Motivos Rechazo RUNT Exitoso")
  void obtenerMotivosRechazo() throws ElementoNoEncontradoException {
    when(iLogValidacionService.obtenerMotivosRechazo(anyLong())).thenReturn(getMotivoRechazoDTO());

    List<MotivoRechazoDTO> respuesta = logValidacionController.obtenerMotivosRechazo(1L);
    assertNotNull(respuesta);
  }

  private List<LogValidaEntity> getMotivoRechazoDTO() {
    List<LogValidaEntity> listado = new ArrayList<>();
    LogValidaEntity motivoRechazoDTO = new LogValidaEntity();

    motivoRechazoDTO.setDescripcion("Exitoso");
    motivoRechazoDTO.setFechaValidacion(new Date());
    motivoRechazoDTO.setCodigoMotivoRechazo("EXITOSO");
    listado.add(motivoRechazoDTO);
    return listado;
  }
}
