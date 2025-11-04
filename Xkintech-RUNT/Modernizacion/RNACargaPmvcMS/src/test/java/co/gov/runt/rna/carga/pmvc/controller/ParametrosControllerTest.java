package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.dto.ComConstanteDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.service.implementation.ParametrosModernizacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/** Prueba Unitaria ParametrosController
 *
 * @author Carlos Tafur
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class ParametrosControllerTest {

    @InjectMocks private ParametrosController parametrosController;
    @Mock private ParametrosModernizacionService parametrosModernizacionService;

    @Test
    @DisplayName("consultar lista subtipo procesos modernizacion -Exitoso")
    void consultarListaSubtipoProcesosModernizacionExitoso()  {
        when(parametrosModernizacionService.consultarListaSubtipoProcesosModernizacion())
                .thenReturn(Collections.singletonList(new SubTipoProcesoDTO()));

        assertNotNull(parametrosController.consultarListaSubtipoProcesosModernizacion());
    }

    @Test
    @DisplayName("cconsultar terminos modernizacion -Exitoso")
    void consultarTerminosModernizacionExitoso() throws ElementoNoEncontradoException {
        when(parametrosModernizacionService.consultarTerminosModernizacion())
                .thenReturn(getComConstanteDTO());

        assertNotNull(parametrosController.getTerminosCondicionesModernizacion());
    }

    private ComConstanteDTO getComConstanteDTO() {
        ComConstanteDTO comConstanteDTO = new ComConstanteDTO();
        comConstanteDTO.setValor("<h2>Terminos y condiciones</h2>...");
        return comConstanteDTO;
    }

}
