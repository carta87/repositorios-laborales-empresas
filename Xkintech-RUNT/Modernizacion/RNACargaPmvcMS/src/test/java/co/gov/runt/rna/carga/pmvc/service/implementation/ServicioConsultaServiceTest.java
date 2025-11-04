package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.ArchivosSolicitudReconEconoEntity;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ArchivosSolicitudReconEconoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Prueba Unitaria ServicioConsultaService
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class ServicioConsultaServiceTest {
    @InjectMocks private ServicioConsultaService servicioConsultaService;
    @Mock private ArchivosSolicitudReconEconoRepository archivosSolicitudReconEconoRepository;

    @Test
    @DisplayName("consultar archivos reconocimiento exitoso")
    void consultarArchivosReconocimientoExitoso() {
        when(archivosSolicitudReconEconoRepository.findByIdSolicitudReconocimiento(anyLong())).thenReturn(getArchivosSolicitudReconEconoEntity());

        List<DatosArchivoReconoEconoDTO> responseMethod = servicioConsultaService.consultarArchivosReconocimiento(1L);
        assertNotNull(responseMethod);
    }

    private List<ArchivosSolicitudReconEconoEntity> getArchivosSolicitudReconEconoEntity() {
        ArchivosSolicitudReconEconoEntity archivosSolicitudReconEconoEntity = new ArchivosSolicitudReconEconoEntity();
        archivosSolicitudReconEconoEntity.setIdArchivoSolRecno(1L);
        return Collections.singletonList(archivosSolicitudReconEconoEntity);
    }
}
