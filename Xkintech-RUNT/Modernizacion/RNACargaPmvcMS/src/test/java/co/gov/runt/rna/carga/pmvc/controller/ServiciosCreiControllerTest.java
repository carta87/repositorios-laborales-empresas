package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.service.implementation.CreiService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/** Prueba Unitaria ServiciosCreiController
 *
 * @author Carlos Tafur
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class ServiciosCreiControllerTest {
    @InjectMocks private ServiciosCreiController serviciosCreiController;
    @Mock private CreiService creiService;

    @Test
    @DisplayName("validar fecha activacion crei -Exitoso")
    void validarFechaActivacionCreiExitoso()  {
        when(creiService.validarFechaActivacionCrei()).thenReturn(true);

        assertEquals(serviciosCreiController.validarFechaActivacionCrei(), getValor());
    }

    @Test
    @DisplayName("Aceptar IvaCrei Ok -Exitoso")
    void aceptarIvaCreiOkExitoso()  {
        when(creiService.rtaIvaCrei(eq(1L), eq(true), anyString())).thenReturn(new ValidacionModernizacionOut());

        ValidacionModernizacionOut resultado = serviciosCreiController.aceptarIvaCreiOk(1L,"");
        assertNotNull(resultado);
    }
    @Test
    @DisplayName("Aceptar IvaCrei Error -Exitoso")
    void aceptarIvaCreiErrorExitoso()  {
        when(creiService.rtaIvaCrei(eq(1L), eq(false), anyString())).thenReturn(new ValidacionModernizacionOut());

        ValidacionModernizacionOut resultado = serviciosCreiController.aceptarIvaCreiError(1L,"");
        assertNotNull(resultado);
    }
    @Test
    @DisplayName("Cancelar IvaCreiError -Exitoso")
    void cancelarIvaCreiErrorExitoso()  {
        when(creiService.cancelarIvaCreiError(1L)).thenReturn(new ValidacionModernizacionOut());

        ValidacionModernizacionOut resultado = serviciosCreiController.cancelarIvaCreiError(1L);
        assertNotNull(resultado);
    }
    private boolean getValor() {
        return Boolean.TRUE;
    }
}
