package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.service.IAutorizacionRegIniService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
class AutorizacionRegIniControllerTest {
  @Mock private IAutorizacionRegIniService autorizacionRegIniService;
  @Mock private InformacionUsuario informacionUsuario;
  @InjectMocks AutorizacionRegIniController autorizacionRegIniController;

  private MensajeCargaOUT obtenerMensajeExitoso() {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    mensajeCargaOUT.setExitoso(true);
    mensajeCargaOUT.setCodigoResultado(ConstantesAutomotor.CodigoRespuesta.EXITOSO.toString());
    return mensajeCargaOUT;
  }

  @ParameterizedTest
  @CsvSource({"86"})
  @DisplayName("Validar tarifa - exitoso")
  void validarTarifaExitoso(Long idSolicitud) {
    when(autorizacionRegIniService.validarTarifa(idSolicitud)).thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.validarTarifa(idSolicitud);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("Registrar autorizacion registro inicial - exitoso")
  void registrarAutorizacionRegistroInicialExitoso() throws Exception {
    AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO =
        new AutorizacionRegistroInicialDTO();
    when(autorizacionRegIniService.registrarAutorizacionRegistroInicial(
            autorizacionRegistroInicialDTO))
        .thenReturn(obtenerMensajeExitoso());
    var response =
        autorizacionRegIniController.registrarAutorizacionRegistroInicial(
            autorizacionRegistroInicialDTO);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("Obtener tipo de autorizacion - exitoso")
  void obtenerTipoAutorizacionExitoso() {
    when(autorizacionRegIniService.obtenerTipoAutorizacion(anyString()))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.obtenerTipoAutorizacion(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("buscar autorizacion registro inicial - exitoso")
  void buscarAutorizacionRegIniExitoso() throws ErrorGeneralException {
    when(autorizacionRegIniService.buscarAutorizacionRegIni(anyString()))
        .thenReturn(obtenerMensajeExitoso());
    var response =
        autorizacionRegIniController.buscarAutorizacionRegIni(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("realizar validaciones por vin - exitoso")
  void realizarValidacionesExitoso() throws ErrorGeneralException, ElementoNoEncontradoException {
    InformacionAutomotorDTO automotor = InformacionAutomotorDTO.builder().build();
    when(autorizacionRegIniService.realizarValidacionesVIN(automotor))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.realizarValidaciones(automotor);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("validar placas canceladas - exitoso")
  void validarPlacaCanceladaExitoso() {
    when(autorizacionRegIniService.validarPlacaCancelada(anyString()))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.validarPlacaCancelada(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar propietarios - exitoso")
  void consultarPropietariosExitoso() {
    when(autorizacionRegIniService.consultarPropietarios(anyString()))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultarPropietarios(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar info propietarios - exitoso")
  void consultaInfoPropietarioExitoso() {
    InfoPropietarioIn infoPropietarioIn = new InfoPropietarioIn();
    when(autorizacionRegIniService.consultaInfoPropietario(infoPropietarioIn))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultaInfoPropietario(infoPropietarioIn);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar info locatarios - exitoso")
  void consultaInfoLocatarioExitoso() {
    InfoPropietarioIn infoPropietarioIn = new InfoPropietarioIn();
    when(autorizacionRegIniService.consultaInfoLocatario(infoPropietarioIn))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultaInfoLocatario(infoPropietarioIn);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar placas canceladas - exitoso")
  void consultarDatosPlacaCanceladaExitoso() {
    when(autorizacionRegIniService.consultarDatosPlacaCancelada(anyString()))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultarDatosPlacaCancelada(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("actualizar documentos soporte - exitoso")
  void actualizarDocuemntosSoporteExitoso() {
    ActualizarDocumentosSoporteIn actualizarDocumentosSoporteIn =
        new ActualizarDocumentosSoporteIn();
    when(autorizacionRegIniService.actualizarDocumentosSoporte(
            actualizarDocumentosSoporteIn))
        .thenReturn(obtenerMensajeExitoso());
    var response =
        autorizacionRegIniController.actualizarDocumentosSoporte(actualizarDocumentosSoporteIn);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("validaciones placas canceladas reposicion - exitoso")
  void validacionesPlacasCanceladasReposicionExitoso() {
    AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO =
        new AutorizacionRegistroInicialDTO();
    when(autorizacionRegIniService.validacionesPlacasCanceladasReposicion(
            autorizacionRegistroInicialDTO))
        .thenReturn(obtenerMensajeExitoso());
    var response =
        autorizacionRegIniController.validacionesPlacasCanceladasReposicion(
            autorizacionRegistroInicialDTO);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar datos placa validada - exitoso")
  void consultarDatosPlacaValidadaExitoso()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    ValidarConfiguracionDTO validarConfiguracion = new ValidarConfiguracionDTO();
    when(autorizacionRegIniService.consultarDatosPlacaValidada(validarConfiguracion))
        .thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultarDatosPlacaValidada(validarConfiguracion);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("validar fth manual - exitoso")
  void validarFTHManualExitoso() {
    when(autorizacionRegIniService.validarFTHManual(
            anyString(), anyString(), anyString(), anyLong()))
        .thenReturn(obtenerMensajeExitoso());
    var response =
        autorizacionRegIniController.validarFTHManual(
            anyString(), anyString(), anyString(), anyLong());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consultar fth manual - exitoso")
  void consultarFTHManualExitoso() {
    when(autorizacionRegIniService.consultarFTH(anyString())).thenReturn(obtenerMensajeExitoso());
    var response = autorizacionRegIniController.consultarFTHManual(anyString());

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());
  }

  @Test
  @DisplayName("consulta el listado de soportes a utilizar en la solicitud- exitoso")
  void consultarSoportesSolicitudExitoso() {
    when(autorizacionRegIniService.consultarSoportesSolicitud(any(), anyBoolean())).thenReturn(obtenerMensajeExitoso());

    MensajeCargaOUT respuesta = autorizacionRegIniController.consultarSoportesSolicitud();
    assertNotNull(respuesta);
    assertEquals(respuesta.isExitoso(), obtenerMensajeExitoso().isExitoso());
  }

  @Test
  @DisplayName("consulta el listado de soportes alterno- exitoso")
  void consultarAnexosSolicitudExitoso() {
    when(autorizacionRegIniService.consultarAnexosSolicitud(anyString(), anyString(), anyLong())).thenReturn(Collections.singletonList(ArchivoAdjuntoDTO.builder().build()));

    List<ArchivoAdjuntoDTO> respuesta = autorizacionRegIniController.consultarAnexosSolicitud("null", 42795L, "12");
    assertNotNull(respuesta);
  }
}
