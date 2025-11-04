package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.ComConstanteEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SubTipoProcesoEntity;
import co.gov.runt.rna.carga.pmvc.jpa.repository.ConstantesRepository;
import co.gov.runt.rna.carga.pmvc.library.mapper.SubTipoProcesoMapper;
import co.gov.runt.rna.carga.pmvc.mapper.ComConstantesMapper;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SubTipoProcesoRepository;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/** Prueba Unitaria ParametrosModernizacionService
 *
 * @author Carlos Tafur
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class ParametrosModernizacionServiceTest {
    @InjectMocks private ParametrosModernizacionService parametrosModernizacionService;
    @Mock private  ConstantesRepository constantesRepository;
    @Mock private  SubTipoProcesoRepository subTipoProcesoRepository;
    @Spy private ComConstantesMapper comConstantesMapper = Mappers.getMapper(ComConstantesMapper.class);
    @Spy private SubTipoProcesoMapper subTipoProcesoMapper = Mappers.getMapper(SubTipoProcesoMapper.class);

    @Test
    @DisplayName("consultar lista subtipo procesos modernizacion -Exitoso")
    void consultarListaSubtipoProcesosModernizacionExitoso()  {
        when(subTipoProcesoRepository.findByTipoProcesoActivos(anyString())).thenReturn(getSubTipoProcesoEntityList());

        assertNotNull(parametrosModernizacionService.consultarListaSubtipoProcesosModernizacion());
    }

    @Test
    @DisplayName("cconsultar terminos modernizacion -Exitoso")
    void consultarTerminosModernizacionExitoso() throws ElementoNoEncontradoException {
        when(constantesRepository.findByIdNombreAndIdGrupo(anyString(), anyString())).thenReturn(getComConstanteEntity());

        assertNotNull(parametrosModernizacionService.consultarTerminosModernizacion());
    }

    private Optional<ComConstanteEntity> getComConstanteEntity() {
        ComConstanteEntity comConstanteEntity = new ComConstanteEntity();
        comConstanteEntity.setValor("<h2>Terminos y condiciones..");
        return Optional.of(comConstanteEntity);
    }

    private List<SubTipoProcesoEntity> getSubTipoProcesoEntityList() {
        SubTipoProcesoEntity subTipoProcesoEntity = new SubTipoProcesoEntity();
        subTipoProcesoEntity.setId(1L);
        return List.of(subTipoProcesoEntity);
    }
}
