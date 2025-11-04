package co.gov.runt.rna.carga.validador.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.CoordinarValidacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.ValidacionEntity;
import co.gov.runt.rna.carga.validador.api.clients.IValidacionClientFeign;
import co.gov.runt.rna.carga.validador.api.jpa.repository.CoordinarValidacionRepository;
import co.gov.runt.rna.carga.validador.api.service.implementation.ValidadorGeneralService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria ValidadorGeneralService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class ValidadorGeneralServiceTest {
  @InjectMocks private ValidadorGeneralService validadorGeneralService;
  @Mock private IValidacionClientFeign validacionClientFeign;
  @Mock private CoordinarValidacionRepository coordinarValidacionRepository;

  @Test
  @DisplayName("procesar validaciones generales Exitoso")
  void procesarValidacionesGeneralesExotoso() {

    when(coordinarValidacionRepository.consultarValidacionesAutomaticas(anyInt()))
        .thenReturn(getCoordinarValidacionEntity());
    when(validacionClientFeign.validacionAutomatica(any())).thenReturn(new MensajeCargaOUT());

    assertNotNull(validadorGeneralService.procesarValidacionesGenerales(getParametros(), 1));
  }

  @Test
  @DisplayName("procesar validaciones generales post Exitoso")
  void procesarValidacionesGeneralesPostExitoso() {

    when(coordinarValidacionRepository.consultarValidacionesAutomaticas(anyInt()))
        .thenReturn(getCoordinarValidacionEntity());
    when(validacionClientFeign.validacionAutomaticaPost(any(), any()))
        .thenReturn(new MensajeCargaOUT());

    assertNotNull(validadorGeneralService.procesarValidacionesGeneralesPost(getParametros(), 1));
  }

  private Map<String, Object> getParametros() {
    return Collections.emptyMap();
  }

  private List<CoordinarValidacionEntity> getCoordinarValidacionEntity() {
    CoordinarValidacionEntity validacionEntity = new CoordinarValidacionEntity();
    ValidacionEntity validacionEntity1 = new ValidacionEntity();
    validacionEntity1.setUrl("http://localhost");
    validacionEntity1.setNombre("URL");
    validacionEntity1.setId(1);
    validacionEntity.setId(1);
    validacionEntity.setValidacionId(validacionEntity1);
    return Collections.singletonList(validacionEntity);
  }
}
