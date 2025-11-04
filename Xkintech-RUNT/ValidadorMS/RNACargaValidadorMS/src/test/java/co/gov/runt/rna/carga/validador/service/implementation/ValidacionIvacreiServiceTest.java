package co.gov.runt.rna.carga.validador.service.implementation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ParametroClaveRepository;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.IParametroClaveService;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.rna.carga.utilidades.service.implementation.ParametroClaveService;
import co.gov.runt.rna.carga.validador.dto.DatosPersonaIVACREI;
import co.gov.runt.rna.carga.validador.dto.RespuestaValDIANDTO;
import co.gov.runt.rna.carga.validador.enums.MensajesComunesIvaCreiEnum;
import co.gov.runt.rna.carga.validador.jpa.repository.AutomotorNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.PersonaNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.PostulacionCreiNativoRepository;
import co.gov.runt.rna.carga.validador.service.IValidarPersonaDianService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@Slf4j
@ExtendWith(MockitoExtension.class)
class ValidacionIvacreiServiceTest {

  @InjectMocks private ValidacionIvacreiService validacionIvacreiService;
  @Mock private ISolicitudCiudadanoService iSolicitudCiudadanoService;
  @Mock private AutomotorNativoRepository automotorNativoRepository;
  @Mock private ILogValidacionService iLogValidacionService;
  @Mock private PostulacionCreiNativoRepository postulacionCreiNativoRepository;
  @Mock private ParametroClaveService parametroClaveService;
  @Mock private PersonaNativoRepository personaNativoRepository;
  @Mock private ParametroClaveRepository parametroClaveRepository;
  @Mock private IValidarPersonaDianService iValidarPersonaDianService;

  private List<SolicitudProcesoCiudadanoEntity> solicitudes;

  @BeforeEach
  void setUp() throws ErrorGeneralException {
    solicitudes =
        UtilidadesJson.cargarJsonDesdeArchivo(
            "solicitudesCiudadano.json", new TypeReference<>() {});
  }

  @ParameterizedTest
  @CsvSource({"490614"})
  @DisplayName("Validacion service CUR01308 - OK")
  void validarPropietariosOK(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarExisteProp(any())).thenReturn("1");
    Mockito.when(
            automotorNativoRepository.validarPerteneceProp(
                solicitudCiudadano.getPlaca(),
                solicitudCiudadano.getPersonaCrei().getTipoDoc(),
                solicitudCiudadano.getPersonaCrei().getNumeroDoc()))
        .thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarPropietarios(1L);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    assertNotNull(resp.getCodigoResultado());
    assertEquals(ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"490614"})
  @DisplayName("Validacion service CUR01308 - Fallido")
  void validarPropietariosFallido(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarExisteProp(any())).thenReturn("0");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarPropietarios(1L);
    assertNotNull(resp);
    assertFalse(resp.isExitoso(), "Se esperaba una validación fallida.");
    assertNotNull(resp.getCodigoResultado());
    assertEquals(ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoResultado());
  }

  @Test
  @DisplayName("Validación de propietarios - Solicitud no existe")
  void validarPropietariosSolicitudNoExiste() throws ErrorGeneralException {
    when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(null);
    MensajeCargaOUT resultado = validacionIvacreiService.validarPropietarios(123L);
    assertNotNull(resultado);
    assertFalse(resultado.isExitoso());
    assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resultado.getCodigoResultado());
    assertNotNull(resultado.getDescripcionRespuesta());
    assertTrue(resultado.getDescripcionRespuesta().contains(""));
    verify(automotorNativoRepository, never()).validarExisteProp(anyString());
    verify(automotorNativoRepository, never())
        .validarPerteneceProp(anyString(), anyString(), anyString());
    verify(iLogValidacionService, never()).registrarLogValidador(any());
  }

  @ParameterizedTest
  @CsvSource({"100"})
  @DisplayName("Validación de propietarios - Placa no existe")
  void validarPropietariosPlacaNoExiste(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaFailed());
    MensajeCargaOUT resultado = validacionIvacreiService.validarPropietarios(100L);
    assertNotNull(resultado);
    assertFalse(resultado.isExitoso());
    assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resultado.getCodigoResultado());
    assertNotNull(resultado.getDescripcionRespuesta());
    assertTrue(resultado.getDescripcionRespuesta().contains(""));
  }

  @ParameterizedTest
  @CsvSource({"490614"})
  @DisplayName("Validacion postulacion iva crei - existe")
  void validarPostulacionIvaCreiExiste(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(postulacionCreiNativoRepository.consutarPostulacionCrei(any())).thenReturn("1");
    MensajeCargaOUT resp = validacionIvacreiService.validarPostulacionIvacrei(1L);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    assertNotNull(resp.getCodigoResultado());
    assertEquals(ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoResultado());
  }

  @DisplayName("Validacion postulacion iva crei - no existe la solicitud")
  public void validarPostulacionIvaCreiNoExisteSolicitud() throws ErrorGeneralException {
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(null);
    MensajeCargaOUT resp = validacionIvacreiService.validarPostulacionIvacrei(1L);
    assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    assertNotNull(resp.getCodigoResultado());
    assertEquals(ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01307 - EXITOSO")
  void validarEstadoVehiculoOk(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarEstadoVehiculo(any())).thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarEstadoVehiculo(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01307 - FALLIDO")
  void validarEstadoVehiculoFalla(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarEstadoVehiculo(any())).thenReturn("0");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarEstadoVehiculo(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoResultado());
  }

  @Test
  @DisplayName(
      "CUR01312 - Validar el numero maximo de vehiculos en los propietarios del vehiculo de la"
          + " solicitud-Exitoso")
  void validarMaxVehiculos() throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano =
        new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadano.setId(123L);
    solicitudProcesoCiudadano.setPlaca("ABC123");
    List<String> propActivos = new ArrayList<>();
    ParametroClaveEntity ruParametrosSistemaEntity = new ParametroClaveEntity();
    ruParametrosSistemaEntity.setClave(ConstantesValidador.MAX_VEHICULOS_PROP_IVA_CREI);
    when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudProcesoCiudadano);
    Mockito.when(automotorNativoRepository.consultarPropActivos(any())).thenReturn(propActivos);
    when(parametroClaveRepository.findByClave(any())).thenReturn(ruParametrosSistemaEntity);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarMaxVehiculos(123L);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName(
      "CUR01312 - Validar el numero maximo de vehiculos en los propietarios del vehiculo de la"
          + " solicitud-Fallido")
  void validarMaxVehiculosFail() throws ErrorGeneralException {
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(null);
    MensajeCargaOUT resp = validacionIvacreiService.validarMaxVehiculos(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01310 - EXITOSO")
  void validarModalidadVehiculoOk(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarModalidadServicio(any())).thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarModalidad(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoRespuesta());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoRespuesta());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01310 - FALLIDO")
  void validarModalidadVehiculoFallida(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarModalidadServicio(any())).thenReturn("0");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarModalidad(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoRespuesta());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoRespuesta());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01311 - EXITOSO")
  void validarClaseGrupoOk(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarClaseGrupo(any())).thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarClaseGrupo(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoRespuesta());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resp.getCodigoRespuesta());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01311 - FALLIDO")
  void validarClaseGrupoFallida(Long solicitud) throws ErrorGeneralException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarClaseGrupo(any())).thenReturn("0");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resp = validacionIvacreiService.validarClaseGrupo(1L);
    Assertions.assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertNotNull(resp.getCodigoRespuesta());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resp.getCodigoRespuesta());
  }

  void testValidarMaxBeneficios(Long solicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud))
        .thenReturn(solicitudCiudadano);

    List<String> propActivosMock = new ArrayList<>();
    propActivosMock.add("idProp1");
    Mockito.when(
            automotorNativoRepository.obtenerPropietariosActivos(solicitudCiudadano.getPlaca()))
        .thenReturn(propActivosMock);

    ParametroClaveEntity parametrosistemaMock = new ParametroClaveEntity();
    parametrosistemaMock.setValor("5");
    Mockito.when(parametroClaveService.obtenerPorClave(ConstantesValidador.MAX_BENEFICIOS_IVA_CREI))
        .thenReturn(parametrosistemaMock);
    Mockito.when(automotorNativoRepository.cantidadMaxBeneficios(Mockito.anyString()))
        .thenReturn("3");

    DatosPersonaIVACREI datosPersonaMock = new DatosPersonaIVACREI();
    datosPersonaMock.setTipoDocumento("DNI");
    datosPersonaMock.setNumDocumento("12345678");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado = validacionIvacreiService.validarMaxBeneficios(solicitud);

    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoRespuesta());
    Assertions.assertTrue(resultado.isExitoso());
  }

  @DisplayName("Test validar Max Vehiculos Crei Pasajeros Matricula Cancelada")
  @ParameterizedTest
  @CsvSource({"492159"})
  void validarMaxVehiculosCreiPasajerosMatriculaCancelada_Exitoso(Long solicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadanoMock = new SolicitudProcesoCiudadanoEntity();
    solicitudCiudadanoMock.setPlaca("ABC123");
    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud))
        .thenReturn(solicitudCiudadanoMock);

    List<String> propActivosMock = new ArrayList<>();
    propActivosMock.add("idProp1");
    Mockito.when(
            automotorNativoRepository.obtenerPropietariosActivos(solicitudCiudadanoMock.getPlaca()))
        .thenReturn(propActivosMock);

    Mockito.when(
            automotorNativoRepository.validarMaxVehiculosCREIPasajerosMatriculaCancelada(
                Mockito.anyString()))
        .thenReturn("1");

    DatosPersonaIVACREI datosPersonaMock = new DatosPersonaIVACREI();
    datosPersonaMock.setTipoDocumento("DNI");
    datosPersonaMock.setNumDocumento("12345678");
    Mockito.when(personaNativoRepository.consultarPersona(Mockito.anyString()))
        .thenReturn(datosPersonaMock);

    Mockito.when(iLogValidacionService.registrarLogValidador(Mockito.any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionIvacreiService.validarMaxVehiculosCreiPasajerosMatriculaCancelada(solicitud);

    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoRespuesta());
    Assertions.assertTrue(resultado.isExitoso());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01339 - EXITOSO")
  void validarEstadoVehiculoMatriculaCancelada_Exitoso(Long solicitud)
      throws ErrorGeneralException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);
    Mockito.when(automotorNativoRepository.validarEstadoVehiculoCancelada(any())).thenReturn("1");
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionIvacreiService.validarEstadoVehiculoMatriculaCancelada(1L);
    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoRespuesta());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR01283 - EXITOSO")
  void validarOtrasSolicitudesConPlaca_Exitosa(Long solicitud) throws ErrorGeneralException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(solicitudCiudadano);

    when(automotorNativoRepository.validarOtrasSolicitudes(anyString(), anyString()))
        .thenReturn(ConstantesValidador.VAR_VALIDACION_EXITOSA);

    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado = validacionIvacreiService.validarOtrasSolicitudes(solicitud);

    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoResultado());
  }

  @ParameterizedTest
  @CsvSource({"492159"})
  @DisplayName("Validacion service CUR011314 - EXITOSO")
  void validarRutDian(Long solicitud) throws ElementoNoEncontradoException, ErrorGeneralException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
            solicitudes.stream().filter(x -> solicitud.equals(x.getId())).findFirst().orElse(null);
    solicitudCiudadano.setPlaca("ABC123");

    ParametroClaveEntity validacionRutDian = new ParametroClaveEntity();
    validacionRutDian.setClave("VALIDACION_RUT_DIAN");
    validacionRutDian.setValor(ConstantesValidador.VALOR_SI);

    Mockito.when(parametroClaveService.obtenerPorClave(any()))
            .thenReturn(validacionRutDian);

    Mockito.when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(solicitudCiudadano);

    Mockito.when(automotorNativoRepository.obtenerPropietariosActivos(anyString())).thenReturn(Collections.singletonList("1"));

    DatosPersonaIVACREI datosPersona = new DatosPersonaIVACREI();
    datosPersona.setTipoDocumento("C");
    datosPersona.setNumDocumento("123456789");

    when(personaNativoRepository.consultarPersona(anyString())).thenReturn(datosPersona);

    RespuestaValDIANDTO respuestaDian = new RespuestaValDIANDTO();
    respuestaDian.setValido(true);
    respuestaDian.setErrorWs(false);
    respuestaDian.setMensaje(ConstantesValidador.ENCONTRADO);

    Mockito.when(iValidarPersonaDianService.validarPersonaAnteDian(anyString(), anyString())).thenReturn(respuestaDian);

    Mockito.when(iLogValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado = validacionIvacreiService.validarRutDian(solicitud);

    assertEquals(ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoResultado());
    assertTrue(resultado.isExitoso());

  }

  private MensajeCargaOUT getMensajeCargaFailed() {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(true);
    msj.setDescripcionRespuesta("No valido");
    return msj;
  }

  private MensajeCargaOUT getMensajeCargaOK() {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(true);
    return msj;
  }
}
