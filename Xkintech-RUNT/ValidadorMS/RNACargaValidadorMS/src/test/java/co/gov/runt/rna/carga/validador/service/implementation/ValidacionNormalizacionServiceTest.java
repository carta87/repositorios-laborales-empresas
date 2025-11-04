package co.gov.runt.rna.carga.validador.service.implementation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.automotor.dto.api.*;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.service.implementation.AutomotorService;
import co.gov.runt.rna.carga.automotor.service.implementation.GeneralService;
import co.gov.runt.rna.carga.automotor.service.implementation.PropietarioService;
import co.gov.runt.rna.carga.automotor.service.implementation.VehiculoRetiradoService;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.jpa.repository.PostulacionHQRepository;
import co.gov.runt.rna.carga.utilidades.service.implementation.ComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.implementation.LogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.implementation.SolicitudCiudadanoService;
import co.gov.runt.rna.carga.utilidades.service.implementation.SolicitudPmvcService;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCIn;
import co.gov.runt.rna.carga.validador.dto.SolicitudesPNVCOut;
import co.gov.runt.rna.carga.validador.enums.EstadoVehiculoEnum;
import co.gov.runt.rna.carga.validador.enums.EstadosNormalizacionEnum;
import co.gov.runt.rna.carga.validador.enums.TipoServicioEnum;
import co.gov.runt.rna.carga.validador.jpa.repository.CercumvehRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.SolicitudNormalizacionRepository;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria ValidacionNormalizacionService
 *
 * @author Deisy Diaz
 */
@ExtendWith(MockitoExtension.class)
class ValidacionNormalizacionServiceTest {

  @InjectMocks private ValidacionNormalizacionService validacionNormalizacionService;
  @Mock private AutomotorService automotorService;
  @Mock private LogValidacionService iLogValidacionService;
  @Mock private SolicitudNormalizacionRepository solicitudNormalizacionRepository;
  @Mock private PropietarioService propietarioService;
  @Mock private ComConstanteService comConstanteService;
  @Mock private GeneralService generalService;
  @Mock private VehiculoRetiradoService vehiculoRetiradoService;
  @Mock private SolicitudCiudadanoService solicitudCiudadanoService;
  @Mock private SolicitudPmvcService solicitudPmvcService;
  @Mock private PostulacionHQRepository postulacionHQRepository;
  @Mock private CercumvehRepository cercumvehRepository;
  @Mock private co.gov.runt.rna.carga.automotor.service.IFthService fthService;

  @Mock
  private co.gov.runt.rna.carga.automotor.service.IInfoTecnicaAutomService infoTecnicaAutomService;

  private List<Automotor> atomotorList;

  @BeforeEach
  public void setUp() throws ErrorGeneralException {
    atomotorList =
        UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {});
  }

  @Test
  @DisplayName("CUR01141-Validar registro del vehículo - OK")
  void validarRegistroVehiculoAutomotorValido() throws ErrorGeneralException {

    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    Automotor automotor = new Automotor();
    automotor.setPlaca("ABC123");
    automotor.setEstado(EstadoVehiculoEnum.ACTIVO.getNombre());
    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);

    MensajeCargaOUT resp = validacionNormalizacionService.validarRegistroVehiculo(solicitud);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01141-Validar registro del vehículo - NO OK")
  void validarRegistroVehiculoAutomotorNoValido() throws ErrorGeneralException {

    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();

    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    Automotor automotor = new Automotor();
    automotor.setPlaca("ABC123");
    automotor.setEstado(EstadoVehiculoEnum.INACTIVO.getNombre());
    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.FALSE);
    mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + "ABC123");

    MensajeCargaOUT resp = validacionNormalizacionService.validarRegistroVehiculo(solicitud);
    assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertEquals(
        resp.descripcionRespuesta, ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + "ABC123");
  }

  @Test
  @DisplayName("CUR01143-Validar tipo de servicio del vehículo OK")
  void validarTipoServicioVehiculoValido() throws ErrorGeneralException {

    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    Automotor automotor = getAutomotor();

    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);

    MensajeCargaOUT resp = validacionNormalizacionService.validarTipoServicioVehiculo(solicitud);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
  }

  @Test
  @DisplayName("CUR01143-Validar tipo de servicio del vehículo NO OK")
  void validarTipoServicioVehiculoNoValido() throws ErrorGeneralException {

    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    Automotor automotor = new Automotor();
    automotor.setPlaca("ABC123");
    automotor.setEstado(EstadoVehiculoEnum.ACTIVO.getNombre());

    TipoServicio tipoServicio = new TipoServicio();
    tipoServicio.setNombre(ConstantesValidador.CARGA.toString());
    automotor.setTipoServicio(tipoServicio);

    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);

    MensajeCargaOUT resp = validacionNormalizacionService.validarTipoServicioVehiculo(solicitud);
    assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertEquals(
        ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR, resp.descripcionRespuesta);
  }

  @Test
  @DisplayName("CUR01144-Validar vehículos mal matriculados NO OK")
  void validarVehiculoMalMatriculados() throws ErrorGeneralException {

    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.FALSE);
    mensaje.setDescripcionRespuesta(
        ConstantesAutomotor.MSJ_ERROR_VALIDAR_REGISTRO_MALMATROCULADO + "ABC123");

    Mockito.when(automotorService.validarMalMatriculado(Mockito.anyString())).thenReturn(mensaje);

    MensajeCargaOUT resp = validacionNormalizacionService.validarVehiculoMalMatriculados(solicitud);
    assertNotNull(resp);
    Assertions.assertFalse(resp.isExitoso());
    Assertions.assertEquals(
        resp.descripcionRespuesta,
        ConstantesAutomotor.MSJ_ERROR_VALIDAR_REGISTRO_MALMATROCULADO + "ABC123");
  }

  @Test
  @DisplayName("CUR0622-Validar vehículo con normalizaciones duplicadas OK")
  void validarSolicitudDuplicada() throws ErrorGeneralException {
    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();

    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    List<SolicitudNormalizacionEntity> solicitudList = new ArrayList<>();
    solicitudList.add(solicitudNormalizacion);

    Mockito.when(solicitudNormalizacionRepository.findByPlaca(Mockito.anyString()))
        .thenReturn(solicitudList);

    MensajeCargaOUT resp = validacionNormalizacionService.validarSolicitudDuplicada(solicitud);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertEquals(resp.descripcionRespuesta, ConstantesValidador.MSJ_VALIDACION_EXITOSA);
  }

  @Test
  @DisplayName("Validacion service CUR0695 - Validar OK")
  void validarPropietarioOK() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    List<Propietario> propietarios = obtenerListaPropietario();

    Mockito.when(propietarioService.consultarPropietariosPorPlaca(nroPlaca))
        .thenReturn(propietarios);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());
    MensajeCargaOUT resultado =
        validacionNormalizacionService.validarPropietarios(nroPlaca, idSolicitud);

    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.MSJ_VALIDACION_EXITOSA, resultado.descripcionRespuesta);
  }

  @Test
  @DisplayName("CUR0617-Validar fecha de matrícula para normalización OK")
  void validarFechaMatriculaVehiculo() throws ElementoNoEncontradoException, ErrorGeneralException {
    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);

    Automotor automotor = getAutomotor();
    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    ComConstanteEntity consIni = new ComConstanteEntity();
    consIni.setValor("02/05/2005");
    Mockito.when(
            comConstanteService.consultarConstante(
                ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
                ConstantesValidador.CONST_RANGO_FECHA_MAT_INI))
        .thenReturn(consIni);

    ComConstanteEntity consFin = new ComConstanteEntity();
    consFin.setValor("27/08/2019");
    Mockito.when(
            comConstanteService.consultarConstante(
                ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
                ConstantesValidador.CONST_RANGO_FECHA_MAT_FIN))
        .thenReturn(consFin);

    MensajeCargaOUT resp = validacionNormalizacionService.validarFechaMatriculaVehiculo(solicitud);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertEquals(ConstantesValidador.MSJ_VALIDACION_EXITOSA, resp.descripcionRespuesta);
  }

  /**
   * Validacion servicio obtener solicitudes por placa y estado
   *
   * @throws ErrorGeneralException
   * @throws ElementoNoEncontradoException
   */
  @Test
  @DisplayName("Validacion service getSolEstByPlaca - Exitosa")
  void obtenerSolicitudesEstadoPlaca() throws ErrorGeneralException, ElementoNoEncontradoException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadanoReal = new SolicitudProcesoCiudadanoEntity();
    solicitudCiudadanoReal.setId(1L);

    SolicitudNormalizacionEntity solicitudNormalizacionEntity = getSolicitudNormalizacion();

    Mockito.when(solicitudCiudadanoService.getSolicitudesCiudadanasByPlaca(anyString()))
        .thenReturn(Collections.singletonList(solicitudCiudadanoReal));

    Mockito.when(solicitudNormalizacionRepository.findByIdSolCiudEstados(anyLong(), any()))
        .thenReturn(Collections.singletonList(solicitudNormalizacionEntity));

    SolicitudesPNVCIn solicitudesPNVCIn = getSolicitudesPNVCIn();

    List<SolicitudesPNVCOut> result =
        validacionNormalizacionService.getSolEstByPlaca(solicitudesPNVCIn);

    Assertions.assertNotNull(result);
    Assertions.assertEquals(1, result.size());
  }

  /** Validacion Vehículo pendiente normalizar - Excepción */
  @Test
  @DisplayName("Validacion service getSolEstByPlaca - Excepcion")
  void validarVehiculoPendienteNormalizarExcepcion() throws ElementoNoEncontradoException {
    String nroPlaca = Mockito.anyString();

    when(solicitudCiudadanoService.getSolicitudesCiudadanasByPlaca(nroPlaca))
        .thenThrow(new RuntimeException("Simulación de excepción"));
    Assertions.assertThrows(
        ErrorGeneralException.class,
        () -> validacionNormalizacionService.getSolEstByPlaca(new SolicitudesPNVCIn()));
  }

  @Test
  @DisplayName("Validacion service CUR0695 - Fallida")
  void validarPropietarioListaVacia() throws ErrorGeneralException {
    Long idSolicitud = 1L;
    String nroPlaca = Mockito.anyString();

    List<Propietario> propietarios = obtenerListaPropietarioInactivo();

    Mockito.when(propietarioService.consultarPropietariosPorPlaca(nroPlaca))
        .thenReturn(propietarios);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOK());

    MensajeCargaOUT resultado =
        validacionNormalizacionService.validarPropietarios(nroPlaca, idSolicitud);

    Assertions.assertNotNull(resultado);
    Assertions.assertFalse(resultado.isExitoso());
    Assertions.assertNotNull(resultado.getCodigoResultado());
    Assertions.assertEquals(
        ConstantesValidador.CodigoRespuesta.FALLIDO.toString(), resultado.getCodigoResultado());
  }

  @Test
  @DisplayName(
      "validar normalizacion CCR por cancelado mot rechazo destru acci trans repo - CUR01176 OK")
  void validarNormalizacionCCRExitoso1()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(automotorService.getByPlaca(anyString()))
        .thenReturn(
            getAutomotorEntity("VAG261", "DESINT_FIS_DESTRUC_TOT_PERD_TOT_ACCID_TRANS_REPO"));
    when(vehiculoRetiradoService.consultarPlacaRetiro(anyString(), anyLong()))
        .thenReturn(getMensajeCargaOUT(true));
    when(automotorService.accidentesVehiculo(anyString())).thenReturn(getAccidenteOut());
    when(comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
            ConstantesValidador.CONST_FECHA_CANCELACION))
        .thenReturn("12/03/2022");

    assertNotNull(validacionNormalizacionService.validarNormalizacionCCR("VAG261", 122L));
  }

  @Test
  @DisplayName("validar normalizacion CCR por desintegracion fisica total reposicion - CUR01176 OK")
  void validarNormalizacionCCRExitoso2()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(automotorService.getByPlaca(anyString()))
        .thenReturn(getAutomotorEntity("VAG261", "DESINTEGRACION_FISICA_TOTAL_REPOSICION"));
    when(vehiculoRetiradoService.consultarPlacaRetiro(anyString(), anyLong()))
        .thenReturn(getMensajeCargaOUT(true));
    when(comConstanteService.consultarConstanteValor(anyString(), anyString()))
        .thenReturn("12/03/2022");
    when(solicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(any()))
        .thenReturn(Collections.singletonList(getSolicitudPMVCOut()));
    when(postulacionHQRepository.validarPostulacionesHqRegistradas(any(), anyList()))
        .thenReturn(Collections.singletonList(getPostulacionHQEntity()));

    assertNotNull(validacionNormalizacionService.validarNormalizacionCCR("VAG261", 122L));
  }

  @Test
  @DisplayName("validar normalizacion CCR por hurto - CUR01176 OK")
  void validarNormalizacionCCRExitosoHurto()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(automotorService.getByPlaca(anyString()))
        .thenReturn(getAutomotorEntity("VAG261", "REPOSICION_HURTO"));
    when(vehiculoRetiradoService.consultarPlacaRetiro(anyString(), anyLong()))
        .thenReturn(getMensajeCargaOUT(true));
    when(generalService.getCarguePlacaHurtadasPorPlaca(anyString()))
        .thenReturn(getCarguePlacasHurto());

    assertNotNull(validacionNormalizacionService.validarNormalizacionCCR("VAG261", 122L));
  }

  @Test
  @DisplayName("validar proceso Modernizacion Activo - CUR01177 Exitoso")
  void validarProcModernizacionActivoExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    List<SolicitudPMVCOut> solicitudPMVCOutList = new ArrayList<>();
    List<PostulacionHQEntity> postulacionHQEntities = new ArrayList<>();
    when(solicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(any()))
        .thenReturn(solicitudPMVCOutList);
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotorEntity("VAG261", ""));
    // when(postulacionesPmvcClient.validarPostulacionActiva(any())).thenReturn(new
    // SolicitudPMVCOut());
    when(postulacionHQRepository.validarPostulacionesHqRegistradas(any(), anyList()))
        .thenReturn(postulacionHQEntities);
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(true));

    assertNotNull(validacionNormalizacionService.validarProcModernizacionActivo("VAG261", 122L));
  }

  @Test
  @DisplayName(
      "validar proceso Modernizacion Activo - CUR01177 fallido por solicitud en modernizacion")
  void validarProcModernizacionActivoFallidoModernizacion()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(any()))
        .thenReturn(Collections.singletonList(getSolicitudPMVCOut()));
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotorEntity("VAG261", ""));
    when(postulacionHQRepository.validarPostulacionesHqRegistradas(any(), anyList()))
        .thenReturn(Collections.singletonList(getPostulacionHQEntity()));
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false));

    assertNotNull(validacionNormalizacionService.validarProcModernizacionActivo("VAG261", 122L));
  }

  @Test
  @DisplayName(
      "validar proceso Modernizacion Activo - CUR01177 fallido por solicitud en postulacion")
  void validarProcModernizacionActivoFallidoPostulaion()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    List<SolicitudPMVCOut> solicitudPMVCOutList = new ArrayList<>();
    when(solicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(any()))
        .thenReturn(solicitudPMVCOutList);
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotorEntity("VAG261", ""));
    when(postulacionHQRepository.validarPostulacionesHqRegistradas(any(), anyList()))
        .thenReturn(Collections.singletonList(getPostulacionHQEntity()));
    Mockito.when(iLogValidacionService.registrarLogValidador(any()))
        .thenReturn(getMensajeCargaOUT(false));

    assertNotNull(validacionNormalizacionService.validarProcModernizacionActivo("VAG261", 122L));
  }

  @Test
  @DisplayName("Validar proceso registro inicial - CUR01221 Exitoso")
  public void validarRegInicialExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    String nroPlaca = "ABC123";
    Long idSolicitud = 123L;
    MensajeCargaOUT mensajeEsperado =
        new MensajeCargaOUT(true, ConstantesValidador.MSJ_REGISTRO_EXITOSO);
    Automotor automotor = new Automotor();
    automotor.setNroRegistro(456L);

    when(automotorService.getByPlaca(nroPlaca)).thenReturn(automotor);
    when(automotorService.getByIdRegistro(automotor.getNroRegistro())).thenReturn(getAutomotor());
    when(cercumvehRepository.findByPlaca(nroPlaca)).thenReturn(Collections.emptyList());

    MensajeCargaOUT mensajeResultante =
        validacionNormalizacionService.validarRegInicial(nroPlaca, idSolicitud);

    assertEquals(mensajeEsperado, mensajeResultante);
  }

  @Test
  @DisplayName("Validar proceso registro inicial - CUR01221 Fallido por solicitud asociada")
  public void validarRegInicialFallido()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    String nroPlaca = "ABC123";
    Long idSolicitud = 123L;
    MensajeCargaOUT mensajeEsperado =
        new MensajeCargaOUT(
            false, MessageFormat.format(ConstantesValidador.MSJ_PLACA_ASOCIADA, idSolicitud));
    Automotor automotor = new Automotor();
    automotor.setNroRegistro(456L);

    when(automotorService.getByPlaca(nroPlaca)).thenReturn(automotor);
    when(automotorService.getByIdRegistro(automotor.getNroRegistro())).thenReturn(getAutomotor());
    when(cercumvehRepository.findByPlaca(nroPlaca))
        .thenReturn(Collections.singletonList(getSmRaCercumvehEntity()));
    MensajeCargaOUT mensajeResultante =
        validacionNormalizacionService.validarRegInicial(nroPlaca, idSolicitud);

    assertEquals(mensajeEsperado, mensajeResultante);
  }

  @Test
  @DisplayName(
      "CUR00340-Validar capacidad de carga obligatoria para camion o volqueta y configuracion 2 OK")
  void validarCapacidadCarga() throws ElementoNoEncontradoException, ErrorGeneralException {
    Long solicitud = 123L;
    SolicitudNormalizacionEntity solicitudNormalizacion = getSolicitudNormalizacion();
    Mockito.when(solicitudNormalizacionRepository.findBySolicitudCiudadanoId(Mockito.anyLong()))
        .thenReturn(solicitudNormalizacion);
    Short idClase = 4;
    Automotor automotor = new Automotor();
    automotor.setNroRegistro(1L);
    automotor.setPlaca("ABC123");
    automotor.setEstado(EstadoVehiculoEnum.ACTIVO.getNombre());
    automotor.setFechaRegistro("25/06/2005");
    ClaseVehiculo clase = new ClaseVehiculo();
    clase.setId(idClase);
    automotor.setClaseVehiculo(clase);

    Mockito.when(automotorService.getByPlaca(Mockito.anyString())).thenReturn(automotor);

    ComConstanteEntity consIni = new ComConstanteEntity();
    consIni.setValor("02/05/2005");
    Mockito.when(
            comConstanteService.consultarConstante(
                ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
                ConstantesValidador.FECHAINICIO_VALIDA_CAUCION))
        .thenReturn(consIni);

    ComConstanteEntity consFin = new ComConstanteEntity();
    consFin.setValor("30/03/2009");
    Mockito.when(
            comConstanteService.consultarConstante(
                ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
                ConstantesValidador.FECHAFIN_VALIDA_CAUCION))
        .thenReturn(consFin);

    Short ejes = 2;
    ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 = new ConsultarInfoTecnicaOut();
    consultarInfoTecnicaOut1.setEjes(ejes);
    consultarInfoTecnicaOut1.setCapacidadCarga(1000L);
    Mockito.when(infoTecnicaAutomService.consultarInfoTecnica(Mockito.anyLong()))
        .thenReturn(consultarInfoTecnicaOut1);

    MensajeCargaOUT configuracion = new MensajeCargaOUT();
    configuracion.setExitoso(Boolean.TRUE);
    configuracion.setDescripcionRespuesta("2");
    Mockito.when(generalService.getConfiguracion(Mockito.anyShort(), Mockito.anyShort()))
        .thenReturn(configuracion);

    MensajeCargaOUT resp = validacionNormalizacionService.validarCapacidadCarga(solicitud);
    assertNotNull(resp);
    Assertions.assertTrue(resp.isExitoso());
    Assertions.assertEquals(ConstantesValidador.MSJ_VALIDACION_EXITOSA, resp.descripcionRespuesta);
  }

  private SmRaCercumvehEntity getSmRaCercumvehEntity() {
    SmRaCercumvehEntity smRaCercumvehEntity = new SmRaCercumvehEntity();
    smRaCercumvehEntity.setId(1L);
    smRaCercumvehEntity.setPlaca("XYZ987");
    return smRaCercumvehEntity;
  }

  private Automotor getAutomotorEntity(String placa, String motivoCancelacion) {
    atomotorList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .forEach(automotor -> automotor.setMotivoCancelacion(motivoCancelacion));
    return atomotorList.get(0);
  }

  private PostulacionHQEntity getPostulacionHQEntity() {
    PostulacionHQEntity postulacionHQEntity = new PostulacionHQEntity();
    postulacionHQEntity.setEstadoPostulacion("APROBADA");
    postulacionHQEntity.setFechaPostulacion(new Date());
    return postulacionHQEntity;
  }

  private SolicitudPMVCOut getSolicitudPMVCOut() {
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    solicitudPMVCOut.setEstadoNombre("APROBADA");
    solicitudPMVCOut.setEstadosPostulaciones(List.of("ACEPTADA"));
    solicitudPMVCOut.setFechaSolicitud("10/02/2021");
    return solicitudPMVCOut;
  }

  private SolicitudesPNVCIn getSolicitudesPNVCIn() {
    SolicitudesPNVCIn solicitudesPNVCIn = new SolicitudesPNVCIn();
    solicitudesPNVCIn.setIdSolicitud(123L);
    solicitudesPNVCIn.setPlaca("ABC123");

    List<String> estados = new ArrayList<String>();
    estados.add(EstadosNormalizacionEnum.REGISTRADA.getCodigo().toString());
    estados.add(EstadosNormalizacionEnum.ACEPTADA.getCodigo().toString());

    solicitudesPNVCIn.setEstados(estados);
    return solicitudesPNVCIn;
  }

  private SolicitudNormalizacionEntity getSolicitudNormalizacion() {
    SolicitudNormalizacionEntity solicitudNormalizacion = new SolicitudNormalizacionEntity();
    solicitudNormalizacion.setId(123L);

    EstadoNormalizacionEntity estadoNormalizacion = new EstadoNormalizacionEntity();
    estadoNormalizacion.setId(
        Long.parseLong(EstadosNormalizacionEnum.REGISTRADA.getCodigo().toString()));
    solicitudNormalizacion.setEstado(estadoNormalizacion);

    SolicitudProcesoCiudadanoEntity solicitudCiudadano = new SolicitudProcesoCiudadanoEntity();
    solicitudCiudadano.setId(456L);
    solicitudCiudadano.setPlaca("ABC123");

    SubTipoProcesoEntity subTipoProcesoEntity = new SubTipoProcesoEntity();
    subTipoProcesoEntity.setId(1L);
    subTipoProcesoEntity.setCodigo("NORMA_CAUCION");

    solicitudCiudadano.setSubTipoProceso(subTipoProcesoEntity);

    solicitudNormalizacion.setSolicitudCiudadano(solicitudCiudadano);

    return solicitudNormalizacion;
  }

  private Automotor getAutomotor() {
    Automotor automotor = new Automotor();
    automotor.setPlaca("ABC123");
    automotor.setEstado(EstadoVehiculoEnum.ACTIVO.getNombre());
    automotor.setFechaRegistro("17/12/2015");

    TipoServicio tipoServicio = new TipoServicio();
    tipoServicio.setNombre(TipoServicioEnum.PARTICULAR_VALIDADOR.getValor());
    automotor.setTipoServicio(tipoServicio);

    return automotor;
  }

  private MensajeCargaOUT getMensajeCargaOK() {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    msj.setExitoso(false);
    return msj;
  }

  private static List<Propietario> obtenerListaPropietario() {
    List<Propietario> propietarioEntities = new ArrayList<>();
    propietarioEntities.add(crearPropietario(1L, "ACTIVO"));
    propietarioEntities.add(crearPropietario(2L, "ACTIVO"));
    return propietarioEntities;
  }

  private static List<Propietario> obtenerListaPropietarioInactivo() {
    List<Propietario> propietarioEntities = new ArrayList<>();
    propietarioEntities.add(crearPropietario(1L, "INACTIVO"));
    return propietarioEntities;
  }

  private static Propietario crearPropietario(Long id, String estado) {
    Propietario propietario = new Propietario();
    propietario.setId(id);
    propietario.setEstado(estado);
    return propietario;
  }

  private AccidenteOut getAccidenteOut() {
    AccidenteOut accidenteOut = new AccidenteOut();
    accidenteOut.setFechaAccidente(Collections.singletonList(new Date()));
    return accidenteOut;
  }

  private CarguePlacasHurto getCarguePlacasHurto() {
    CarguePlacasHurto carguePlacasHurto = new CarguePlacasHurto();
    carguePlacasHurto.setPlaca("VAG261");
    return carguePlacasHurto;
  }

  private MensajeCargaOUT getMensajeCargaOUT(boolean exitoso) {
    MensajeCargaOUT msj = new MensajeCargaOUT();
    if (exitoso) {
      msj.setExitoso(exitoso);
      msj.setDescripcionRespuesta("vehiculo encontrado");
    } else {
      msj.setExitoso(exitoso);
      msj.setDescripcionRespuesta("vehiculo no encontrado");
    }
    return msj;
  }
}
