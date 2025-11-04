package co.gov.runt.rna.carga.validador.service.implementation;

import static co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import co.gov.runt.rna.carga.automotor.dto.api.*;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHOut;
import co.gov.runt.rna.carga.automotor.dto.fth.FTH;
import co.gov.runt.rna.carga.automotor.dto.fth.ItemFTH;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.jpa.repository.CarroceriaRestringidaRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.MotinRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.PropietarioRepository;
import co.gov.runt.rna.carga.automotor.service.IConsultasPolizaService;
import co.gov.runt.rna.carga.automotor.service.implementation.*;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.utilidades.dto.*;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.service.ICertificadoDesintFisicaService;
import co.gov.runt.rna.carga.utilidades.service.implementation.*;
import co.gov.runt.rna.carga.utilidades.service.implementation.ComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.implementation.LogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.implementation.SolicitudCiudadanoService;
import co.gov.runt.rna.carga.utilidades.service.implementation.SolicitudPmvcService;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCIn;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCOut;
import co.gov.runt.rna.carga.validador.enums.ConstantesKeysPmvcEnum;
import co.gov.runt.rna.carga.validador.enums.EstadosSolicitudPmvcEnum;
import co.gov.runt.rna.carga.validador.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Prueba Unitaria ValidacionModernizacionService
 *
 * @author Cindy Hernandez
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ValidacionModernizacionServiceTest {

  @InjectMocks private ValidacionModernizacionService validacionModernizacionService;
  @Mock private LogValidacionService logValidacionService;
  @Mock private ConsultasAutomotorService consultasAutomotorService;
  @Mock private AutomotorService automotorService;
  @Mock private ComConstanteService comConstanteService;
  @Mock private PropietarioService propietarioService;
  @Mock private LogProcesoRepository logProcesoRepository;
  @Mock private SolicitudCiudadanoService solicitudCiudadanoService;
  @Mock private SolicitudModernizacionRepository solicitudModernizacionRepository;
  @Mock private ValidacionNormalizacionService validacionNormalizacionService;
  @Mock private MotinRepository motinRepository;
  @Mock private FthService fthService;
  @Mock private InfoTecnicaAutomService infoTecnicaAutomService;
  @Mock private DenunciaHurtoRepository denunciaHurtoRepository;
  @Mock private PostulacionHQRepository postulacionHQRepository;
  @Mock private SolicitudPmvcService solicitudPmvcService;
  @Mock private PropietarioRepository propietarioRepository;
  @Mock private PersonaHQRepository personaHQRepository;
  @Mock private TramiteService tramiteService;
  @Mock private CarroceriaRestringidaRepository carroceriaRestringidaRepository;
  @Mock private TrasAutomRepository trasAutomRepository;
  @Mock private SolicitudPmvcRepository solicitudPmvcRepository;
  @Mock private SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  @Mock private ICertificadoDesintFisicaService certificadoDesintFisicaService;
  @Mock private IConsultasPolizaService consultasPolizaService;
  private List<SolicitudProcesoCiudadanoEntity> solicitudes;
  private List<FTH> fthList;
  private List<Automotor> atomotorList;
  private List<AutomotorEntity> atomotorEntityList;
  private List<Propietario> propietarioList;
  private List<PropietarioEntity> propietarioEntityList;
  private List<SolicitudModernizacionEntity> solicitudModernizacionEntityList;

  @BeforeEach
  void setUp() throws ErrorGeneralException {
    solicitudes =
        UtilidadesJson.cargarJsonDesdeArchivo(
            "solicitudesCiudadano.json", new TypeReference<>() {});
    atomotorList =
        UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {});
    atomotorEntityList =
        UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {});
    propietarioEntityList =
        UtilidadesJson.cargarJsonDesdeArchivo("propetario.json", new TypeReference<>() {});
    propietarioList =
        UtilidadesJson.cargarJsonDesdeArchivo("propetario.json", new TypeReference<>() {});
    fthList = UtilidadesJson.cargarJsonDesdeArchivo("fth.json", new TypeReference<>() {});
    solicitudModernizacionEntityList =
        UtilidadesJson.cargarJsonDesdeArchivo(
            "solicitudModernizacion.json", new TypeReference<>() {});
  }

  /**
   * Validacion cuando alguno de los parametros es nulo
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion service CUR0575 - Datos Nulos")
  void validarGravamenesFailNull() throws ErrorGeneralException {
    Long idSolicitud = null;
    String nroPlaca = null;

    when(consultasAutomotorService.consultarGravamenes(nroPlaca)).thenReturn(new MensajeCargaOUT());

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarGravamenes(idSolicitud, nroPlaca);

    Assertions.assertNotNull(resultado);
    Assertions.assertFalse(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    assertEquals(
        ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS, resultado.getMensaje());
  }

  /**
   * Validacion cuando un idSolicitud + Placa tienen prendas Inscritas consultarGravamenes(nroPlaca)
   * = FALLIDO
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion service CUR0575 - OK")
  void validarGravamenesOK() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(false);
    msj.setCodigoResultado(FALLIDO.toString());
    msj.setDescripcionRespuesta(ConstantesAutomotor.MSJ_CONSULTA_SINDATOS_GRAVAMENES);

    when(consultasAutomotorService.consultarGravamenes(nroPlaca)).thenReturn(msj);

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarGravamenes(idSolicitud, nroPlaca);

    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoResultado());
  }

  /**
   * Validacion cuando un idSolicitud + Placa tienen prendas Levantadas
   * consultarGravamenes(nroPlaca) = EXITOSO
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion service CUR0575 - Fail")
  void validarGravamenesFail() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(true);
    msj.setCodigoResultado(ConstantesAutomotor.CodigoRespuesta.EXITOSO.toString());

    when(consultasAutomotorService.consultarGravamenes(nroPlaca)).thenReturn(msj);
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarGravamenes(idSolicitud, nroPlaca);

    Assertions.assertNotNull(resultado);
    Assertions.assertNotNull(resultado.getCodigoResultado());
    assertEquals(FALLIDO.toString(), resultado.getCodigoResultado());
  }

  /**
   * Validacion con Medidas Cautelares
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion service CUR0573 - Con Medidas Cautelares")
  void validarMedidasCautelaresConMedidasCautelares() throws ErrorGeneralException {
    Long idSolicitud = 123L;
    String nroPlaca = Mockito.anyString();

    MensajeCargaOUT mensajeConMedidasCautelares = new MensajeCargaOUT();
    mensajeConMedidasCautelares.setExitoso(true);
    when(consultasAutomotorService.validarMedidasCautelares(nroPlaca))
        .thenReturn(mensajeConMedidasCautelares);

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarMedidasCautelares(idSolicitud, nroPlaca);

    Assertions.assertTrue(resultado.isExitoso());
    assertEquals(
        ConstantesAutomotor.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoResultado());
  }

  /**
   * Validacion con Medidas Cautelares
   *
   * @throws ErrorGeneralException
   */
  @Test
  @DisplayName("Validacion service CUR0573 - Sin Medidas Cautelares")
  void validarMedidasCautelaresSinMedidasCautelares() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    MensajeCargaOUT mensajeSinMedidasCautelares = new MensajeCargaOUT();
    mensajeSinMedidasCautelares.setExitoso(false);
    when(consultasAutomotorService.validarMedidasCautelares(nroPlaca))
        .thenReturn(mensajeSinMedidasCautelares);
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado =
        validacionModernizacionService.validarMedidasCautelares(idSolicitud, nroPlaca);

    Assertions.assertFalse(resultado.isExitoso());
    assertEquals(FALLIDO.toString(), resultado.getCodigoResultado());
  }

  /** Validacion Medidas Cautelares - Excepcion */
  @Test
  @DisplayName("Validacion service CUR0573 - Excepcion")
  void validarMedidasCautelaresExcepcion() {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();
    when(consultasAutomotorService.validarMedidasCautelares(nroPlaca))
        .thenThrow(new RuntimeException("Simulación de excepción"));
    Assertions.assertThrows(
        ErrorGeneralException.class,
        () -> validacionModernizacionService.validarMedidasCautelares(idSolicitud, nroPlaca));
  }

  /**
   * Validacion con maximo solicitudes - Datos Exitos
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service CUR0584 - Exitoso")
  void validarMaximoSolicitudesExitoso()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("VAG261"));
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_VALIDAR_RECONOCIMIENTO_ECONOMICO.toString()))
        .thenReturn("24/10/2019");
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_MAXIMO_PMVC.toString()))
        .thenReturn("1");
    when(propietarioService.consularPropietariosVehiculo(anyLong()))
        .thenReturn(Collections.singletonList(getPropietario(15402755L)));
    when(solicitudModernizacionRepository.getSolicitudesPMVC(
            anyString(), anyString(), any(), any()))
        .thenReturn(Collections.singletonList(getSolicitudModernizacionEntity(6556L)));
    when(logProcesoRepository.fechaInicioEstado(anyLong(), anyString())).thenReturn(new Date());
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    Assertions.assertNotNull(validacionModernizacionService.validarMaximoSolicitudes(anyLong()));
  }

  /**
   * Validacion con maximo solicitudes - Excepcion
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service CUR0584 - Excepcion ")
  void validarMaximoSolicitudesExcepcion()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    ErrorGeneralException ex =
        Assertions.assertThrows(
            ErrorGeneralException.class,
            () -> validacionModernizacionService.validarMaximoSolicitudes(anyLong()));

    Assertions.assertNotNull(ex);
  }

  /**
   * Validacion con maximo solicitudes - Datos nulos
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service CUR0584 -Datos Nulos ")
  void validarMaximoSolicitudesNull() throws ErrorGeneralException {
    MensajeCargaOUT respuestaEsperada = new MensajeCargaOUT();
    respuestaEsperada.setExitoso(false);
    respuestaEsperada.setCodigoResultado(FALLIDO.toString());
    respuestaEsperada.setMensaje(ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
    MensajeCargaOUT respuestaMetodo = validacionModernizacionService.validarMaximoSolicitudes(null);
    assertNotNull(respuestaMetodo);
    assertFalse(respuestaMetodo.isExitoso());
    assertEquals(ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS, respuestaMetodo.getMensaje());
  }

  @Test
  @DisplayName("Validacion service CUR0701 - OK")
  void validacionCaracteristicasBasicas() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = "GOB11C";
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("VAG261"));
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado =
        validacionModernizacionService.validarCaracteristicasBasicas(idSolicitud, nroPlaca);
    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoResultado());
  }

  @Test
  @DisplayName("Validacion service CUR0701 - Fallido")
  void validacionCaracteristicasBasicas_Fallido() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = "1C";
    Automotor automotor = crearAutomotorFallido();
    when(automotorService.getByPlaca(anyString())).thenReturn(automotor);
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado =
        validacionModernizacionService.validarCaracteristicasBasicas(idSolicitud, nroPlaca);
    Assertions.assertNotNull(resultado);
    Assertions.assertFalse(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    assertEquals(FALLIDO.toString(), resultado.getCodigoResultado());
  }

  /**
   * CUR0579 - Validacion peso Bruto Vehicular para Camion.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar peso Bruto Vehicular para camion service CUR0579 - OK")
  void validarPesoBrutoVehicularCamionConconsultarFTHConItemsExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstanteValor(anyString(), anyString())).thenReturn("10500");
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("UZO881"));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "vehiculo encontrado"));
    when(fthService.consultarFTHVehiculoXTipoFth(anyLong(), anyString()))
        .thenReturn(getConsultarFTHOut());
    when(fthService.consultarFTHConItems(any())).thenReturn(getConsultarFTHOut2());

    Assertions.assertNotNull(
        validacionModernizacionService.validarPesoBrutoVehicular(anyLong(), anyString()));
  }

  /**
   * CUR0579 - Validacion peso Bruto Vehicular para Camion.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar peso Bruto Vehicular para camion service CUR0579 - OK")
  void validarPesoBrutoVehicularCamionSinconsultarFTHConItemsExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstante(anyString(), anyString()))
        .thenReturn(getComConstanteEntity("MINIMO_PESO_BRUTO_VEHICULAR", "10500"));
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("VAG261"));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "vehiculo encontrado"));
    when(fthService.consultarFTHVehiculoXTipoFth(anyLong(), anyString()))
        .thenReturn(getConsultarFTHOut());
    when(infoTecnicaAutomService.consultarInfoTecnica(anyLong()))
        .thenReturn(getConsultarFTHOutInfoTecnica());

    Assertions.assertNotNull(
        validacionModernizacionService.validarPesoBrutoVehicular(anyLong(), anyString()));
  }

  /**
   * CUR0579 - Validacion peso Bruto Vehicular para Tractocamion.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar peso Bruto Vehicular para Tractocanion service CUR0579 - OK")
  void validarPesoBrutoVehicularTractocamionExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstante(anyString(), anyString()))
        .thenReturn(getComConstanteEntity("MINIMO_PESO_BRUTO_VEHICULAR", "10500"));
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("UZU380"));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "vehiculo encontrado"));

    Assertions.assertNotNull(
        validacionModernizacionService.validarPesoBrutoVehicular(anyLong(), anyString()));
  }

  /**
   * CUR0579 - Validacion peso Bruto Vehicular para Tractocamion.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar peso Bruto Vehicular para Tractocamion service CUR0579 - Excepcion")
  void validarPesoBrutoVehicularTractocamionExcepcion()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstante(anyString(), anyString()))
        .thenReturn(getComConstanteEntity("MINIMO_PESO_BRUTO_VEHICULAR", "10500"));
    when(automotorService.getByPlaca(anyString())).thenReturn(null);
    when(logValidacionService.registrarLogValidador(any()))
            .thenReturn(null);
    ErrorGeneralException ex =
        Assertions.assertThrows(
                ErrorGeneralException.class,
            () -> validacionModernizacionService.validarPesoBrutoVehicular(anyLong(), anyString()));
    assertEquals(ConstantesValidador.MSJ_ERROR_GENERAL_VALIDACIONES_MODERNIZACION, ex.getMessage());
  }

  /**
   * CUR0581 - Validar certificación de motín PMVC.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar certificacion motin fecha expedicion antes fecha hechos  CUR0581 - Exitoso")
  void validarCertificacionMotinFechaAntesExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(motinRepository.getCertificadoMotinNoUtil(anyString())).thenReturn(getMotinEntity(true));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false, "vehiculo No encontrado"));

    MensajeCargaOUT responseMethod =
        validacionModernizacionService.validarCertificacionMotin(anyLong());
    assertNotNull(responseMethod);
  }

  /**
   * CUR0581 - Validar certificación de motín PMVC.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName(
      "validar certificacion motin fecha expedicion Despues fecha hechos CUR0581 - Exitoso")
  void validarCertificacionMotinFechaDespuesExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {

    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));

    when(motinRepository.getCertificadoMotinNoUtil(anyString())).thenReturn(getMotinEntity(false));
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_DECRETO.toString()))
        .thenReturn(getComConstanteEntity("FECHA_DECRETO", "01/10/2012"));

    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false, ""));

    assertNotNull(validacionModernizacionService.validarCertificacionMotin(1L));
  }

  /**
   * CUR0581 - Validar certificación de motín PMVC.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar certificacion motin service CUR0581 - Excepcion")
  void validarCertificacionMotinExcepcion()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(motinRepository.getCertificadoMotinNoUtil(anyString())).thenReturn(getMotinEntity(false));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false, "vehiculo No encontrado"));

    Assertions.assertThrows(
        ErrorGeneralException.class,
        () -> validacionModernizacionService.validarCertificacionMotin(anyLong()));
  }

  /**
   * CUR01147 - Validar registro de denuncia por hurto.
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar registro de denuncia por hurto service CUR01147 - Exitoso")
  public void validarDenunciaHurtoOK() throws ElementoNoEncontradoException, ErrorGeneralException {
    Long idSolicitud = 1L;
    String fecha = "01-02-2024";
    AutomotorEntity automotor = new AutomotorEntity();
    automotor.setNroRegistro(123L);
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano =
        new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadano.setPlaca("ABC123");
    SolicitudModernizacionEntity solModernizaCarg =
        Mockito.mock(SolicitudModernizacionEntity.class);
    when(solModernizaCarg.getAutomotor()).thenReturn(automotor);
    when(solModernizaCarg.getSolicitudProcesoCiudadano()).thenReturn(solicitudProcesoCiudadano);
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(solModernizaCarg);
    when(denunciaHurtoRepository.obtenerDenuncia(1L)).thenReturn(getDenunciaHurtoEntity());
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_DECRETO.toString()))
        .thenReturn(getComConstanteEntity("", "01/10/2012"));
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    assertNotNull(validacionModernizacionService.validarDenunciaHurto(idSolicitud, fecha));
  }

  @Test
  @DisplayName(
      "validar registro de denuncia por hurto service CUR01147 - Fallido cuando denunciaHurto es"
          + " null")
  void validarDenunciaHurtoFallidoDenunciaEsNull()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    Long idSolicitud = 1L;
    String fecha = "01-02-2024";
    AutomotorEntity automotor = new AutomotorEntity();
    automotor.setNroRegistro(123L);
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano =
        new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadano.setPlaca("ABC123");
    SolicitudModernizacionEntity solModernizaCarg =
        Mockito.mock(SolicitudModernizacionEntity.class);
    Mockito.when(solModernizaCarg.getAutomotor()).thenReturn(automotor);
    Mockito.when(solModernizaCarg.getSolicitudProcesoCiudadano())
        .thenReturn(solicitudProcesoCiudadano);
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(solModernizaCarg);
    when(denunciaHurtoRepository.obtenerDenuncia(1L)).thenReturn(null);
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_DECRETO.toString()))
        .thenReturn(getComConstanteEntity("", "01/10/2012"));
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado =
        validacionModernizacionService.validarDenunciaHurto(idSolicitud, fecha);
    Assertions.assertNotNull(resultado);
    Assertions.assertFalse(resultado.isExitoso());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resultado.getCodigoResultado());
  }

  private DenunciaHurtoEntity getDenunciaHurtoEntity() {
    DenunciaHurtoEntity denunciaHurto = new DenunciaHurtoEntity();
    denunciaHurto.setIdAutomotor(getAutomotorEntity("VAG261"));
    return denunciaHurto;
  }

  /**
   * Validacion vehículo NO pendiente de normalizar
   *
   * @throws ErrorGeneralException
   * @throws ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service CUR0700 - vehiculo NO pendiente de normalizar")
  void validarVehiculoPendienteNormalizarExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    Long idSolicitud = 123L;
    String nroPlaca = Mockito.anyString();
    List<SolicitudesPNVCOut> solicitudesPNVCOut = Collections.emptyList();
    SolicitudesPNVCIn solicitudesPNVCIn = new SolicitudesPNVCIn();

    MensajeCargaOUT mensajeMalMatriculado = new MensajeCargaOUT();
    mensajeMalMatriculado.setExitoso(false);
    when(automotorService.validarMalMatriculado(nroPlaca)).thenReturn(mensajeMalMatriculado);
    when(validacionNormalizacionService.getSolEstByPlaca(solicitudesPNVCIn))
        .thenReturn(solicitudesPNVCOut);
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarVehiculoPendienteNormalizar(idSolicitud, nroPlaca);

    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertEquals(
        ConstantesAutomotor.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoResultado());
  }

  /**
   * validar Certido de Accidente
   *
   * @throws ErrorGeneralException
   * @throws ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar certificacido de accidente CUR0586 - Exitoso validar CertiAccidente")
  public void validarTieneCertificacionAccidenteExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(comConstanteService.consultarConstante(anyString(), anyString()))
        .thenReturn(getComConstanteEntity("VALIDAR_IPAT", "SI"));
    when(consultasAutomotorService.validarVehiculoTieneCertificacionAccidente(
            anyString(), anyString()))
        .thenReturn(getMensajeCargaOUT(true, ""));

    assertNotNull(validacionModernizacionService.validarTieneCertificacionAccidente(anyLong()));
  }

  /**
   * Validacion vehículo pendiente de normalizar
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service CUR0700 - Vehiculo pendiente de normalizar ")
  void validarVehiculoPendienteNormalizarFallido()
      throws ErrorGeneralException, ElementoNoEncontradoException {
    Long idSolicitud = 123L;
    String nroPlaca = Mockito.anyString();
    List<SolicitudesPNVCOut> solicitudesPNVCOut = Collections.emptyList();
    SolicitudesPNVCIn solicitudesPNVCIn = new SolicitudesPNVCIn();

    MensajeCargaOUT mensajeMalMatriculado = new MensajeCargaOUT();
    mensajeMalMatriculado.setExitoso(true);
    when(automotorService.validarMalMatriculado(nroPlaca)).thenReturn(mensajeMalMatriculado);
    when(validacionNormalizacionService.getSolEstByPlaca(solicitudesPNVCIn))
        .thenReturn(solicitudesPNVCOut);
    when(logValidacionService.registrarLogValidador(any())).thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarVehiculoPendienteNormalizar(idSolicitud, nroPlaca);

    Assertions.assertFalse(resultado.isExitoso());
  }

  /**
   * validar Certicado de Accidente
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar certificacido de accidente CUR0586 - Fallido validar CertiAccidente")
  void validarTieneCertificacionAccidenteFallido()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.VALIDAR_IPAT.toString()))
        .thenReturn(getComConstanteEntity("VALIDAR_IPAT", "SI"));
    when(consultasAutomotorService.validarVehiculoTieneCertificacionAccidente(
            anyString(), anyString()))
        .thenReturn(getMensajeCargaOUT(false, ""));
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false, "vehiculo No encontrado"));

    MensajeCargaOUT responseMethod =
        validacionModernizacionService.validarTieneCertificacionAccidente(anyLong());
    Assertions.assertNotNull(responseMethod);
  }

  /** Validacion Vehículo pendiente normalizar - Excepcion */
  @Test
  @DisplayName("Validacion service CUR0700 - Excepcion")
  void validarVehiculoPendienteNormalizarExcepcion() {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    when(automotorService.validarMalMatriculado(nroPlaca))
        .thenThrow(new RuntimeException("Simulación de excepción"));
    Assertions.assertThrows(
        ErrorGeneralException.class,
        () ->
            validacionModernizacionService.validarVehiculoPendienteNormalizar(
                idSolicitud, nroPlaca));
  }

  /**
   * validar postulacion activa en modernizacion.
   *
   * @throws ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar postulacion activa - Exitoso")
  void validarPostulacionActiva() throws ElementoNoEncontradoException {
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotor("VAG261"));
    when(postulacionHQRepository.validarPostulacionesHqRegistradas(anyLong(), anyList()))
        .thenReturn(Collections.singletonList(getPostulacionHQEntity()));

    assertNotNull(
        validacionModernizacionService.validarPostulacionActiva(
            "VAG261", Arrays.asList("DP", "A", "D", "DE", "AP")));
  }

  /**
   * validar si tiene certificacion de accidentes
   *
   * @throws ErrorGeneralException, ElementoNoEncontradoException
   */
  @Test
  @DisplayName("validar certificacido de accidente CUR0586 - datos null")
  void validarTieneCertificacionAccidenteDatosNull()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false, null));

    MensajeCargaOUT responseMethod =
        validacionModernizacionService.validarTieneCertificacionAccidente(anyLong());
    assertEquals(responseMethod, getMensajeCargaOUT(false, null));
  }

  @Test
  @DisplayName("Validar clases de vehículos y tipos de carrocerías CUR0577")
  void validarClasesdeVehCarroceria() throws ErrorGeneralException, ElementoNoEncontradoException {
    Long idSolicitud = 1L;
    String nroPlaca = "ABC123";
    String proceso = "Proceso";

    TipoPMVC tipoPMVC = new TipoPMVC();
    tipoPMVC.setNombreSubProceso(proceso);
    when(solicitudPmvcService.obtenerPMVC(idSolicitud)).thenReturn(tipoPMVC);

    Automotor automotor = new Automotor();
    ClaseVehiculo claseVehiculo = new ClaseVehiculo();
    claseVehiculo.setId((short) 1);
    TipoCarroceria tipoCarroceria = new TipoCarroceria();
    tipoCarroceria.setId(1);
    automotor.setClaseVehiculo(claseVehiculo);
    automotor.setTipoCarroceria(tipoCarroceria);
    when(automotorService.getByPlaca(nroPlaca)).thenReturn(automotor);

    MensajeCargaOUT validacionClaseCargaExitosa = new MensajeCargaOUT(true, null);
    when(automotorService.validarClaseCarga(automotor.getClaseVehiculo().getId()))
        .thenReturn(validacionClaseCargaExitosa);

    MensajeCargaOUT consultarCarroceriaRestringidaExitosa = new MensajeCargaOUT(false, null);
    when(automotorService.consultarCarroceriaRestringida(any(), any(), any()))
        .thenReturn(consultarCarroceriaRestringidaExitosa);

    when(comConstanteService.consultarConstanteValor(any(), any())).thenReturn("SI");

    MensajeCargaOUT validacionBlindajeExitoso = new MensajeCargaOUT(false, null);
    when(automotorService.tieneRegistrosBlindaje(nroPlaca)).thenReturn(validacionBlindajeExitoso);

    MensajeCargaOUT mensajeLogValidacion = new MensajeCargaOUT();
    when(logValidacionService.registrarLogValidador(any(LogValidacionIn.class)))
        .thenReturn(mensajeLogValidacion);

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarClasesdeVehCarroceria(idSolicitud, nroPlaca);

    assertEquals(
        ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), resultado.getCodigoRespuesta());
  }

  @Test
  @DisplayName("CUR01136 - Validar numero maximo de vehiculos PMVC Exitoso")
  void validarMaximoVehiculosExitoso() throws ErrorGeneralException, ElementoNoEncontradoException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_MAXIMO_VEHICULOS.toString()))
        .thenReturn("3");
    when(propietarioRepository.consultarPropietariosVehiculoPorPlaca(anyString()))
        .thenReturn(Collections.singletonList(getPropietarioEntity(15402799L)));
    when(personaHQRepository.obtenerPersonasActivas(anyString(), anyString()))
        .thenReturn(Collections.singletonList(getPersonaHQEntity()));
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesValidador.CONST_ESTA_VEH_VAL_PROP))
        .thenReturn(getComConstanteEntity("ESTA_VEH_VAL_PROP", "INCONSISTENTE,ACTIVO,INACTIVO"));
    when(comConstanteService.consultarConstante(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.MINIMO_PESO_BRUTO_VEHICULAR.toString()))
        .thenReturn(getComConstanteEntity("MINIMO_PESO_BRUTO_VEHICULAR", "10500"));
    when(propietarioRepository.obtenerNumVehCargaPorProp(anyLong(), anyList(), anyInt()))
        .thenReturn(0);

    Assertions.assertNotNull(validacionModernizacionService.validarMaximoVehiculos(428410L));
  }

  @Test
  @DisplayName("CUR01136 - Validar numero maximo de vehiculos PMVC Fallido")
  void validarMaximoVehiculosFallido() throws ErrorGeneralException, ElementoNoEncontradoException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_MAXIMO_VEHICULOS.toString()))
        .thenReturn("3");
    when(propietarioRepository.consultarPropietariosVehiculoPorPlaca(anyString()))
        .thenReturn(Collections.singletonList(getPropietarioEntity(15402799L)));
    when(personaHQRepository.obtenerPersonasActivas(anyString(), anyString()))
        .thenReturn(Collections.singletonList(new PersonaHQEntity()));

    Assertions.assertThrows(
        ErrorGeneralException.class,
        () -> {
          validacionModernizacionService.validarMaximoVehiculos(428410L);
        });
  }

  @Test
  @DisplayName("CUR01271 - validar numero máximo de vehiculos IVA CREI Carga Exitoso.")
  void validarMaximoVehiculosCreiExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_MAXIMO_VEHICULOS_CREI.toString()))
        .thenReturn("2");
    when(propietarioRepository.consultarPropietariosVehiculoPorPlaca(anyString()))
        .thenReturn(Collections.singletonList(getPropietarioEntity(15402799L)));

    assertNotNull(validacionModernizacionService.validarMaximoVehiculosCrei(428410L));
  }

  @Test
  @DisplayName("CUR01271 - validar numero máximo de vehiculos IVA CREI Carga. solicitud no existe ")
  void validarMaximoVehiculosCreiFallidoSolicitud()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(
            getMensajeCargaOUT(false, "La solicitud no se encuentra registrada en el sistema"));

    assertNotNull(validacionModernizacionService.validarMaximoVehiculosCrei(495959222L));
  }

  @Test
  @DisplayName("Validar número máximo de solicitudes IVA CREI Carga. - CUR01282")
  void validarMaximoSolicitudesCreiExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong()))
        .thenReturn(getSolicitudCiudadano(492159L));
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_MAXIMO_BENEFICIOS_CREI.toString()))
        .thenReturn("2");
    when(propietarioRepository.consultarPropietariosVehiculoPorPlaca(anyString()))
        .thenReturn(Collections.singletonList(getPropietarioEntity(15402799L)));
    when(personaHQRepository.obtenerPersonasActivas(anyString(), anyString()))
        .thenReturn(Collections.singletonList(getPersonaHQEntity()));
    when(solicitudPmvcRepository.getCantBenefCreiPorProp(anyLong(), anyLong()))
        .thenReturn(Integer.valueOf("0"));
    when(solicitudProcesoCiudadanoRepository.cantidadSolicitudesCargExcept(anyString()))
        .thenReturn("0");
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "Consulta o transacción exitosa"));

    assertNotNull(validacionModernizacionService.validarMaximoSolicitudesCrei(1L));
  }

  @Test
  @DisplayName("Validar certificado desintegracion para la cancelacion de MI. - CUR01152")
  void validarMotivosCancelacionMIDesintegracionPMVC()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    List<String> estados = new ArrayList<>();
    estados.add(EstadosSolicitudPmvcEnum.ACEPTADA.getCodigo());
    String placa = "ABC123";
    String motivoCancelacion = "DESINTEGRACION";
    Long nroTramite = 1234L;
    Long nroSolicitud = 123L;
    ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    consultaSolicitudPMVCIn.setPlaca(placa);
    consultaSolicitudPMVCIn.setEstados(estados);
    Automotor automotor = new Automotor();
    automotor.setNroRegistro(nroTramite);
    automotor.setPlaca(placa);
    automotor.setMotivoCancelacion(motivoCancelacion);
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setEstadoNombre("ACEPTADA");
    CertificadoDesintegracionOut certificadoDesintegracionOut = new CertificadoDesintegracionOut();
    certificadoDesintegracionOut.setMotivoDesintegracion(motivoCancelacion);
    certificadoDesintegracionOut.setEstado("NO UTILIZADO");
    List<CertificadoDesintegracionOut> certificadoDesintegracionOutList = new ArrayList<>();
    certificadoDesintegracionOutList.add(certificadoDesintegracionOut);
    when(automotorService.getByIdRegistro(any())).thenReturn(automotor);
    when(solicitudPmvcService.getSolicitudPMVCPorPlaca(any())).thenReturn(solicitudPMVCOut);
    when(certificadoDesintFisicaService.obtenerCertificadosPorPlaca(any()))
        .thenReturn(certificadoDesintegracionOutList);
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "Consulta o transacción exitosa"));
    MensajeCargaOUT respuesta =
        validacionModernizacionService.validarMotivosCancelacionMIDesintegracionPMVC(
            placa, nroTramite, nroSolicitud);

    Assertions.assertNotNull(respuesta);
    Assertions.assertEquals(
        automotor.getMotivoCancelacion(), certificadoDesintegracionOut.getMotivoDesintegracion());
    Assertions.assertTrue(respuesta.isExitoso());
  }

  @DisplayName("Validar vigencia RTM para PMVC - CUR01105")
  void validarVigenciaRTMExitoso() throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.CANTIDAD_DIAS_RTM_PMVC.toString()))
        .thenReturn("2920");
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_DIAS_PMVC_RTM.toString()))
        .thenReturn("1095");
    when(consultasAutomotorService.consultarRTMAprobada(anyString(), anyString()))
        .thenReturn(getRevisionTecnoMecanicaDTO());

    assertNotNull(validacionModernizacionService.validarVigenciaRTM("MODERNIZACION", "1"));
  }

  private List<RevisionTecnoMecanicaDTO> getRevisionTecnoMecanicaDTO() {
    RevisionTecnoMecanicaDTO revisionTecnoMecanicaDTO = new RevisionTecnoMecanicaDTO();
    revisionTecnoMecanicaDTO.setFechaVencimiento("13/08/1990");
    revisionTecnoMecanicaDTO.setFechaExpedicion("10/12/1989");
    return Collections.singletonList(revisionTecnoMecanicaDTO);
  }

  private PersonaHQEntity getPersonaHQEntity() {
    PersonaHQEntity personaHQEntity = new PersonaHQEntity();
    personaHQEntity.setPersonaNrodocume("93825695");
    TipoIdentEntity tipoIdentEntity = new TipoIdentEntity();
    tipoIdentEntity.setId("C");
    personaHQEntity.setTipoIdentEntidad(tipoIdentEntity);
    return personaHQEntity;
  }

  @Test
  @DisplayName(
      "Validar certificado desintegracion para la cancelacion de MI. - CUR01152-FALLIDO; El estado"
          + " de Desinteegracion es diferente de NO UTILIZADO")
  void validarMotivosCancelacionMIDesintegracionPMVCFallido()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    List<String> estados = new ArrayList<>();
    estados.add(EstadosSolicitudPmvcEnum.ACEPTADA.getCodigo());
    String placa = "ABC123";
    String motivoCancelacion = "DESINTEGRACION";
    Long nroTramite = 1234L;
    Long nroSolicitud = 123L;
    ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    consultaSolicitudPMVCIn.setPlaca(placa);
    consultaSolicitudPMVCIn.setEstados(estados);
    Automotor automotor = new Automotor();
    automotor.setNroRegistro(nroTramite);
    automotor.setPlaca(placa);
    automotor.setMotivoCancelacion(motivoCancelacion);
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setEstadoNombre("ACEPTADA");
    CertificadoDesintegracionOut certificadoDesintegracionOut = new CertificadoDesintegracionOut();
    certificadoDesintegracionOut.setMotivoDesintegracion(motivoCancelacion);
    certificadoDesintegracionOut.setEstado("UTILIZADO");
    List<CertificadoDesintegracionOut> certificadoDesintegracionOutList = new ArrayList<>();
    certificadoDesintegracionOutList.add(certificadoDesintegracionOut);
    when(automotorService.getByIdRegistro(any())).thenReturn(automotor);
    when(solicitudPmvcService.getSolicitudPMVCPorPlaca(any())).thenReturn(solicitudPMVCOut);
    when(certificadoDesintFisicaService.obtenerCertificadosPorPlaca(any()))
        .thenReturn(certificadoDesintegracionOutList);
    when(logValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true, "Consulta o transacción exitosa"));
    MensajeCargaOUT respuesta =
        validacionModernizacionService.validarMotivosCancelacionMIDesintegracionPMVC(
            placa, nroTramite, nroSolicitud);

    Assertions.assertNotNull(respuesta);
    Assertions.assertEquals(
        automotor.getMotivoCancelacion(), certificadoDesintegracionOut.getMotivoDesintegracion());
    Assertions.assertFalse(respuesta.isExitoso());
  }

  @DisplayName("Validar tipo de servicio del vehículo CUR0574")
  void validarTipoServicioVehiculoExitoso() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = "ABC123";
    String proceso = "Proceso";

    TipoPMVC tipoPMVC = new TipoPMVC();
    tipoPMVC.setIdSubProceso(3L);
    tipoPMVC.setNombreSubProceso(proceso);
    when(solicitudPmvcService.obtenerPMVC(idSolicitud)).thenReturn(tipoPMVC);

    Automotor automotor = new Automotor();
    TipoServicio tipoServicio = new TipoServicio();
    tipoServicio.setNombre("Particular");
    automotor.setTipoServicio(tipoServicio);
    when(automotorService.getByPlaca(nroPlaca)).thenReturn(automotor);

    List<TipoServicioPostulacionDTO> tipoDeServicioListMock = new ArrayList<>();
    TipoServicioPostulacionDTO tipoServicioPostulacionDTO = new TipoServicioPostulacionDTO();
    tipoServicioPostulacionDTO.setIdentificador(2L);
    tipoServicioPostulacionDTO.setNombre("Particular");
    tipoDeServicioListMock.add(tipoServicioPostulacionDTO);
    when(solicitudPmvcService.getTipoServicioPostulacion(anyLong()))
        .thenReturn(tipoDeServicioListMock);

    MensajeCargaOUT mensajeLogValidacion = new MensajeCargaOUT();
    when(logValidacionService.registrarLogValidador(any(LogValidacionIn.class)))
        .thenReturn(mensajeLogValidacion);

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarTipoServicioVehiculo(idSolicitud, nroPlaca);

    assertEquals(ConstantesValidador.MSJ_VALIDACION_EXITOSA, resultado.getMensaje());
  }

  @Test
  @DisplayName("Validar antiguedad del propietario del vehículo para PMVC CUR0585")
  void validarAntiguedadVehiculoExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {

    SolicitudProcesoCiudadanoEntity solicitud = new SolicitudProcesoCiudadanoEntity();
    solicitud.setId(1L);
    solicitud.setPlaca("AWM984");
    solicitud.setFechaRegistro(new Date());

    when(solicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(solicitud);

    when(automotorService.getAntiguedad(anyString(), anyString()))
        .thenReturn(getMensajeCargaOUTContenido(true, 45L));

    when(comConstanteService.consultarConstanteValor(anyString(), anyString())).thenReturn("15");

    MensajeCargaOUT mensajeLogValidacion =
        new MensajeCargaOUT(
            true, null, null, ConstantesValidador.CodigoRespuesta.EXITOSO.toString(), null);
    when(logValidacionService.registrarLogValidador(any(LogValidacionIn.class)))
        .thenReturn(mensajeLogValidacion);

    assertNotNull(validacionModernizacionService.validarAntiguedadVehiculo(1L));
  }

  @Test
  @DisplayName("Validar transformación de tipo de carrocería realizada al vehículo CUR0578")
  void validarTransformacionExitoso() throws ElementoNoEncontradoException, ErrorGeneralException {
    // Arrange
    Long idSolicitud = 1L;
    String placa = "ABC123";
    String fechaTransformacionPostulacion = "01/01/2024";
    String fechaModeloPostulacion = "2020";

    TrasautomEntity trasautom = new TrasautomEntity();
    trasautom.setTrasautomIdentific(1L);
    trasautom.setTrasautomAutomotorNroregveh(1001L);
    trasautom.setTrasautomTipotransNombre("CAMBIO CARROCERIA");
    trasautom.setTrasautomDescripci("Descripción del trasautom");
    trasautom.setTrasautomEstadoNombre("INACTIVO");
    trasautom.setTrasautomFechinici(new Date());

    Automotor automotor = new Automotor();
    automotor.setModelo((short) 2010);

    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_TRANSFORMACION_POSTULACION.toString()))
        .thenReturn(fechaTransformacionPostulacion);

    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.FECHA_MODELO_POSTULACION.toString()))
        .thenReturn(fechaModeloPostulacion);

    when(tramiteService.consultarTramitesVehiculo(any())).thenReturn(new ArrayList<>());
    when(tramiteService.detalleTramiteTransformacion(anyLong())).thenReturn(new ArrayList<>());
    when(trasAutomRepository.consultarPlaca(placa)).thenReturn(trasautom);
    when(automotorService.getByIdRegistro(any())).thenReturn(automotor);
    when(automotorService.getByPlaca(placa)).thenReturn(automotor);
    when(carroceriaRestringidaRepository.listaConsultarIdCarroceria(any()))
        .thenReturn(new ArrayList<>());

    MensajeCargaOUT mensajeLogValidacion = new MensajeCargaOUT();
    mensajeLogValidacion.setExitoso(true);
    when(logValidacionService.registrarLogValidador(any(LogValidacionIn.class)))
        .thenReturn(mensajeLogValidacion);

    MensajeCargaOUT resultado =
        validacionModernizacionService.validarTransformacion(idSolicitud, placa);

    assertTrue(resultado.isExitoso());
  }

  /**
   * Validacion vigencia amparo SOAT
   *
   * @throws ErrorGeneralException error general
   * @throws ElementoNoEncontradoException elemento no encontrado
   */
  @Test
  @DisplayName("Validar vigencia amparo SOAT - Exitoso")
  void validarVigenciaAmparoVehXSoat() throws ElementoNoEncontradoException, ErrorGeneralException {
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.NUMERO_DIAS_PMVC_SOAT.toString()))
        .thenReturn("1095");
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.CANTIDAD_DIAS_SOAT_POSTULACION.toString()))
        .thenReturn("2920");
    when(consultasPolizaService.consultarSoatsByPlacaXFecha(any(), any()))
        .thenReturn(getSegurosDTO());

    MensajeCargaOUT mensajeCargaOUT =
        validacionModernizacionService.validarVigenciaAmparoVehXSoat(null, "ABC123");
    assertNotNull(mensajeCargaOUT);
    assertTrue(mensajeCargaOUT.isExitoso());
  }

  private List<Seguro> getSegurosDTO() {
    Seguro seguro = new Seguro();
    seguro.setFechaInicio("12/04/2021");
    seguro.setFechaVencimiento("12/05/2024");
    seguro.setPlaca("ABC123");
    seguro.setNroPoliza(123L);

    return Collections.singletonList(seguro);
  }

  private AutomotorEntity getAutomotorEntity(String placa) {
    return atomotorEntityList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .findAny()
        .orElse(null);
  }

  private MotinEntity getMotinEntity(boolean fechaAntesDecreto) {
    MotinEntity motinEntity = new MotinEntity();
    motinEntity.setFechaExpedicion(
        fechaAntesDecreto
            ? FechaUtilidad.convertirStringToDateShort("10/05/2003")
            : FechaUtilidad.convertirStringToDateShort("30/06/2022"));
    return motinEntity;
  }

  private ConsultarFTHOut getConsultarFTHOut() {
    ConsultarFTHOut consultarFTHOut = new ConsultarFTHOut();
    consultarFTHOut.setFichas(fthList);
    return consultarFTHOut;
  }

  private ConsultarInfoTecnicaOut getConsultarFTHOutInfoTecnica() {
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut = new ConsultarInfoTecnicaOut();
    consultarInfoTecnicaOut.setPeso(10);
    return consultarInfoTecnicaOut;
  }

  private ConsultarFTHIContemsOut getConsultarFTHOut2() {
    ConsultarFTHIContemsOut consultarFTHIContemsOut = new ConsultarFTHIContemsOut();
    ItemFTH itemFTH = new ItemFTH();
    itemFTH.setValor("14");
    consultarFTHIContemsOut.setItemsFTH(Arrays.asList(itemFTH));
    return consultarFTHIContemsOut;
  }

  private MensajeCargaOUT getMensajeCargaOUT(boolean exitoso, String descripcion) {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    if (exitoso) {
      msj.setExitoso(exitoso);
      msj.setDescripcionRespuesta(descripcion);
      msj.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    } else {
      msj.setExitoso(exitoso);
      msj.setDescripcionRespuesta(descripcion);
      msj.setCodigoResultado(FALLIDO.toString());
    }
    return msj;
  }

  private static ComConstanteEntity getComConstanteEntity(String nombre, String valor) {
    ComConstantePK idConstante = new ComConstantePK();
    idConstante.setGrupo("MODERNIZACION");
    idConstante.setNombre(nombre);

    ComConstanteEntity constante = new ComConstanteEntity();
    constante.setEstado("A");
    constante.setId(idConstante);
    constante.setValor(valor);
    return constante;
  }

  private Automotor getAutomotor(String placa) {
    return atomotorList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .findAny()
        .orElse(null);
  }

  public SolicitudModernizacionEntity getSolicitudModernizacionEntity(Long smodercargId) {
    return solicitudModernizacionEntityList.stream()
        .filter(solicitudPmvc -> solicitudPmvc.getSmodercargId().equals(smodercargId))
        .findAny()
        .orElse(null);
  }

  private MensajeCargaOUT getMensajeCargaOK() {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(false);
    return msj;
  }

  private static Automotor crearAutomotorFallido() {
    Automotor automotor = new Automotor();
    // Crear ClaseVehiculo y asignar el nombre
    ClaseVehiculo claseVehiculo = new ClaseVehiculo();
    claseVehiculo.setNombre("Clase");
    automotor.setClaseVehiculo(claseVehiculo);
    // Crear Marca y asignar el nombre
    Marca marca = new Marca();
    marca.setNombre("nombreMarca");
    automotor.setMarca(marca);
    return automotor;
  }

  private SolicitudProcesoCiudadanoEntity getSolicitudCiudadano(Long idSolicitud) {
    Optional<SolicitudProcesoCiudadanoEntity> solicitudCiudadano =
        solicitudes.stream().filter(solicitud -> solicitud.getId().equals(idSolicitud)).findFirst();
    return solicitudCiudadano.get();
  }

  private Propietario getPropietario(Long id) {
    Optional<Propietario> propietario =
        propietarioList.stream().filter(propetario -> propetario.getId().equals(id)).findAny();
    return propietario.get();
  }

  private PropietarioEntity getPropietarioEntity(Long id) {
    Optional<PropietarioEntity> propietario =
        propietarioEntityList.stream()
            .filter(propetario -> propetario.getId().equals(id))
            .findAny();
    return propietario.get();
  }

  private PostulacionHQEntity getPostulacionHQEntity() {
    PostulacionHQEntity postulacionHQEntity = new PostulacionHQEntity();
    postulacionHQEntity.setEstadoPostulacion("ACEPTADA");
    postulacionHQEntity.setFechaPostulacion(new Date());
    return postulacionHQEntity;
  }

  private MensajeCargaOUT getMensajeCargaOUTContenido(boolean exitoso, Long contenido) {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    if (exitoso) {
      msj.setExitoso(exitoso);
      msj.setContenido(contenido);
      msj.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    } else {
      msj.setExitoso(exitoso);
      msj.setContenido(contenido);
      msj.setCodigoResultado(FALLIDO.toString());
    }
    return msj;
  }
}
