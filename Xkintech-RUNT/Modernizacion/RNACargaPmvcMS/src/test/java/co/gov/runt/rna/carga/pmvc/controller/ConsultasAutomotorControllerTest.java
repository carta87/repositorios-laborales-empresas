package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.service.implementation.AutomotorService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * Prueba Unitaria ConsultasAutomotorController
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class ConsultasAutomotorControllerTest {

    @InjectMocks private ConsultasAutomotorController consultasAutomotorController;
    @Mock private AutomotorService automotorService;

    @Test
    @DisplayName("informacion de vehiculo por placa exitoso")
    void generarSimpleCaptcha() throws ElementoNoEncontradoException {
        when(automotorService.obtenerInformacionVehiculo(anyString())).thenReturn(new Automotor());

        Automotor resultado = consultasAutomotorController.getByPlaca("ABC123");
        assertNotNull(resultado);
    }
}
