package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.*;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.FTH;
import co.gov.runt.rna.carga.automotor.dto.fth.ItemFTH;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumreqRepository;
import co.gov.runt.rna.carga.automotor.service.implementation.AutomotorService;
import co.gov.runt.rna.carga.automotor.service.implementation.FthService;
import co.gov.runt.rna.carga.automotor.service.implementation.InfoTecnicaAutomService;
import co.gov.runt.rna.carga.automotor.service.implementation.PropietarioService;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.jpa.repository.*;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.library.mapper.SubTipoProcesoMapper;
import co.gov.runt.rna.carga.pmvc.library.service.implementation.CambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.library.service.implementation.DocumentoPmvcService;
import co.gov.runt.rna.carga.pmvc.library.service.implementation.NotificacionPmvcService;
import co.gov.runt.rna.carga.pmvc.library.service.implementation.UtilitariosPmvcService;
import co.gov.runt.rna.carga.pmvc.mapper.*;
import co.gov.runt.rna.carga.pmvc.mapper.CertificadoCumplimientoAutomotorMapper;
import co.gov.runt.rna.carga.pmvc.mapper.CertificadoCumplimientoMapper;
import co.gov.runt.rna.carga.pmvc.mapper.CertificadoCumplimientoPropietarioMapper;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.*;
import co.gov.runt.rna.carga.utilidades.enums.EstadosSolicitudPmvcEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.mapper.ComentarioMTMapper;
import co.gov.runt.rna.carga.utilidades.service.implementation.*;
import co.gov.runt.rna.carga.validador.api.service.implementation.ValidacionPmvcService;
import co.gov.runt.rnf.captcha.dto.SimpleCaptchaInDto;
import co.gov.runt.rnf.captcha.service.ISimpleCaptcha;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import static java.util.Optional.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * Prueba Unitaria ModernizacionServiceTest
 *
 * @author Carlos Tafur
 */
@ExtendWith(MockitoExtension.class)
class ModernizacionServiceTest {

  @InjectMocks
  private ModernizacionService modernizacionService;
  @Mock
  private LogProcesoService logProcesoService;
  @Mock
  private PropietarioService propietarioService;
  @Mock
  private PersonaCiudadanoService personaCiudadanoService;
  @Mock
  private InformacionUsuario informacionUsuario;
  @Mock
  private FthService fthService;
  @Mock
  private PersonaService personaService;
  @Mock
  private AutomotorService automotorService;
  @Mock
  private ComentarioMTService comentarioMTService;
  @Mock
  private InfoTecnicaAutomService infoTecnicaAutomService;
  @Mock
  private AnexosRepository anexosRepository;
  @Mock
  private MunicipioRepository municipioRepository;
  @Mock
  private AutomotorRepository automotorRepository;
  @Mock
  private DepartamentoRepository departamentoRepository;
  @Mock
  private MotivoCancelacionRepository motivoCancelacionRepository;
  @Mock
  private AutoridadTransitoRepository autoridadTransitoRepository;
  @Mock
  private MensajesValidacionRepository mensajesValidacionRepository;
  @Mock
  private PersonaCiudadanoRepository personaCiudadanoRepository;
  @Mock
  private ArchivosModernizacionRepository archivosModernizacionRepository;
  @Mock
  private SolicitudModernizacionRepository solicitudModernizacionRepository;
  @Mock
  private SmRaCercumreqRepository smRaCercumreqRepository;
  @Mock
  private SolicitudModernizacionService solicitudModernizaionService;
  @Mock
  private SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  @Mock
  private ComConstanteService comConstanteService;
  @Mock
  private MensajesValidacionService mensajesValidacionService;
  @Mock
  private CertificadoDesinFisicaService certificadoDesinFisicaService;
  @Mock
  private DocumentoPmvcService documentoPmvcService;
  @Mock
  private UtilitariosPmvcService utilitariosPmvcService;
  @Mock
  private DevolverReconocimientoAsignado devolverReconocimientoAsignado;
  @Mock
  private CambiarEstadoService cambiarEstadoService;
  @Mock
  private NotificacionPmvcService notificacionPmvcService;
  @Mock
  private DijinService dijinService;
  @Mock
  private TipoIdentRepository tipoIdentRepository;
  @Mock
  private BancoRepository bancoRepository;
  @Mock
  private TipoCuentaRepository tipoCuentaRepository;
  @Mock private ISimpleCaptcha iSimpleCaptcha;
  @Mock private PostulacionHQRepository postulacionHQRepository;
  @Mock private CertificadoDesintFisicaRepository certificadoDesintFisicaRepository;
  @Mock private PropietarioEntityRepository propietarioEntityRepository;
  @Mock private ValidacionPmvcService validacionPmvcService;
  @Mock private CambioEstadoSolicitudService cambiarEstadoSolicitudModernizacion;
  @Mock private OpcionFinRegistroPmvcService opcionFinRegistroPmvcService;
  @Spy
  private BancoMapper bancoMapper = Mappers.getMapper(BancoMapper.class);
  @Spy
  private TipoCuentaMapper tipoCuentaMapper = Mappers.getMapper(TipoCuentaMapper.class);
  @Spy
  private SubTipoProcesoMapper subTipoProcesoMapper = Mappers.getMapper(SubTipoProcesoMapper.class);
  @Spy
  private LogProcesoMapper logProcesoMapper = Mappers.getMapper(LogProcesoMapper.class);
  @Spy
  private CertificadoCumplimientoMapper certificadoCumplimientoMapper = Mappers
      .getMapper(CertificadoCumplimientoMapper.class);
  @Spy
  private CertificadoCumplimientoAutomotorMapper certificadoCumplimientoAutomotorMapper = Mappers
      .getMapper(CertificadoCumplimientoAutomotorMapper.class);
  @Spy
  private CertificadoCumplimientoPropietarioMapper certificadoCumplimientoPropietarioMapper = Mappers
      .getMapper(CertificadoCumplimientoPropietarioMapper.class);
  @Spy
  private ComentarioMTMapper comentarioMTMapper = Mappers.getMapper(ComentarioMTMapper.class);
  private List<Propietario> propietarioList;
  private List<AutomotorEntity> atomotorList;
  private List<AnexosEntity> anexosEntityList;
  private List<ConsultarInfoTecnicaOut> consultarInfoTecnicaOutLis;
  private List<PersonaCiudadanoEntity> personaCiudadanoList;
  private List<SolicitudModernizacionEntity> solicitudModernizacionEntityList;
  private List<DepartamentoEntity> departamentoEntityList;
  private List<InfoPersonaDTO> infoPersonaDTOList;

  @BeforeEach
  public void setUp() throws ErrorGeneralException {
    atomotorList = UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {
    });
    anexosEntityList = UtilidadesJson.cargarJsonDesdeArchivo("anexos.json", new TypeReference<>() {
    });
    propietarioList = UtilidadesJson.cargarJsonDesdeArchivo("propetario.json", new TypeReference<>() {
    });
    personaCiudadanoList = UtilidadesJson.cargarJsonDesdeArchivo("personaCiudadano.json", new TypeReference<>() {
    });
    departamentoEntityList = UtilidadesJson.cargarJsonDesdeArchivo("departamentos.json", new TypeReference<>() {
    });
    consultarInfoTecnicaOutLis = UtilidadesJson.cargarJsonDesdeArchivo(
        "consultarInfoTecnicaOut.json", new TypeReference<>() {
        });
    solicitudModernizacionEntityList = UtilidadesJson.cargarJsonDesdeArchivo(
        "solicitudModernizacion.json", new TypeReference<>() {
        });
    infoPersonaDTOList = UtilidadesJson.cargarJsonDesdeArchivo("infoPersona.json", new TypeReference<>() {
    });
  }

  @Test
  void testValidarInformacionSolicitudVehiculoRegistrado() throws ElementoNoEncontradoException, ErrorGeneralException {

    when(informacionUsuario.getNumDocUsuario()).thenReturn("123456789");
    when(informacionUsuario.getTipoDocUsuario()).thenReturn("CC");
    when(iSimpleCaptcha.validarSimpleCaptcha(getSolicitudModernizacionDTO().getCaptcha())).thenReturn(true);
    when(automotorService.getByPlaca(anyString())).thenReturn(getAutomotorDTO());
    when(comConstanteService.consultarConstanteValor(ConstantesPmvc.GRUPO_SERVICIOS_CIUD, ConstantesPmvc.CONSTANTE_ESTADOS_VAL_VEH_MODERNIZACION)).thenReturn("ACTIVO");
    when(solicitudModernizacionRepository.cantidadSolicitudesEnProceso(getAutomotorDTO().getPlaca())).thenReturn(0);
    when(postulacionHQRepository.validarPostulacionesHqRegistradasConteo(getAutomotorDTO().getNroRegistro(), getEstadosPostulacion())).thenReturn(0);
    when(certificadoDesintFisicaRepository.validarCertificadoDesintegracion(getAutomotorDTO().getNroRegistro())).thenReturn(0);
    when(propietarioEntityRepository.getByAutomotor(getAutomotorDTO().getNroRegistro())).thenReturn(getPropietarioEntities());
    when(automotorService.validarClaseCarga(getAutomotorDTO().getClaseVehiculo().getId())).thenReturn(getMensajeCargaOUT(true));
    when(automotorService.consultarCarroceriaRestringida(any(Integer.class), eq(ConstantesPmvc.GENERAL), any(Date.class))).thenReturn(getMensajeCargaOUT(false));
    when(validacionPmvcService.validarVigenciaRTM(any(),any())).thenReturn(getMensajeCargaOUT(true));
    when(validacionPmvcService.validarVigenciaSOAT(any(),any())).thenReturn(getMensajeCargaOUT(true));
    when(personaCiudadanoRepository.findByTipoDocAndNumeroDoc(anyString(), anyString())).thenReturn(personaCiudadanoList);
    when(departamentoRepository.findById(any(Long.class))).thenReturn(ofNullable(getDepartamentoEntity(11L)));
    when(municipioRepository.findById(any(Long.class))).thenReturn(getMunicipioEntity());
    when(tipoIdentRepository.findById(anyString())).thenReturn(of(getTipoIdentEntity()));
    when(infoTecnicaAutomService.getInfoTecnicaByPlaca(anyString())).thenReturn(getConsultarInfoTecnicaOut());
    when(infoTecnicaAutomService.consultarInfoTecnica(getAutomotorDTO().getNroRegistro())).thenReturn(getConsultarInfoTecnicaOut());
    when(mensajesValidacionService.consultar(anyString())).thenReturn("Mensaje de vehículo registrado");

    ValidacionModernizacionOut resultado = modernizacionService.validarInformacionSolicitud(getSolicitudModernizacionDTO());

    assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
  }

  @Test
  @DisplayName("consultar solicitud Modernizacion exitoso")
  void consultarSolicitudModernizacionExitoso() throws ElementoNoEncontradoException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(propietarioService.consultarPropietariosPorPlaca(anyString()))
        .thenReturn(Collections.singletonList(getPropietario(15402755L)));
    InfoRegistrarIncentivoOut responseMethod = modernizacionService.consultarSolicitudModernizacion(1L);
    Assertions.assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("consultar solicitud Modernizacion Fallido")
  void consultarSolicitudModernizacionExcepcion() throws ElementoNoEncontradoException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong())).thenReturn(null);
    assertThrows(
        ElementoNoEncontradoException.class,
        () -> modernizacionService.consultarSolicitudModernizacion(5L));
  }

  @Test
  @DisplayName("obtener historial de solicitud  Exitoso")
  void obtenerHistorialSolicitudExitoso() throws ElementoNoEncontradoException {
    when(solicitudModernizaionService.obtenerHistorialSolicitud(anyLong()))
        .thenReturn(Collections.singletonList(getlogProcesoDTO()));
    assertNotNull(modernizacionService.obtenerLogProcesos(1L));
  }

  @Test
  @DisplayName("obtener historial de solicitud  vacio")
  void obtenerHistorialSolicitudExcepcion() throws ElementoNoEncontradoException {
    when(solicitudModernizaionService.obtenerHistorialSolicitud(anyLong())).thenReturn(null);
    assertEquals(modernizacionService.obtenerLogProcesos(1L), List.of());
  }

  @Test
  @DisplayName("obtener detalle MT exitoso")
  void obtenerDetalleMTExitoso() throws ElementoNoEncontradoException {
    when(logProcesoService.obtenerPorId(anyLong()))
        .thenReturn(Collections.singletonList(getLogProcesoEntity()));
    assertNotNull(modernizacionService.obtenerEstadosDetalleMT(1L));
  }

  @Test
  @DisplayName("obtener Informnacion persona por Id por Id Exitoso")
  void obtenerInfoPersonaByIdExitoso() throws ElementoNoEncontradoException {
    when(personaCiudadanoService.obtenerPorId(anyLong()))
        .thenReturn(
            getSolicitudModernizacionEntity(6556L).getSolicitudProcesoCiudadano().getPersonaCrei());
    Assertions.assertNotNull(modernizacionService.obtenerInfoPersonaById(1L));
  }

  @Test
  @DisplayName("obtener Informnacion persona por Id por Id Excepcion")
  void obtenerInfoPersonaByIdExcepcion() throws ElementoNoEncontradoException {
    when(personaCiudadanoService.obtenerPorId(anyLong())).thenReturn(null);
    assertThrows(
        ElementoNoEncontradoException.class, () -> modernizacionService.obtenerInfoPersonaById(5L));
  }

  @Test
  @DisplayName("Consultar informacion solicitud por Id Exitoso")
  void consultarInformacionSolicitudXIdExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong()))
        .thenReturn(getSolicitudModernizacionEntity(6556L));
    when(automotorRepository.findByPlaca(anyString())).thenReturn(getAutomotorEntity("VAG261"));
    when(anexosRepository.consultarAnexosByPantallaAndTipoPersonaAndTipoModerniza(
        anyString(), anyString(), anyString()))
        .thenReturn(anexosEntityList);
    when(informacionUsuario.getTipoDocUsuario()).thenReturn("N");
    when(informacionUsuario.getNumDocUsuario()).thenReturn("7895522");
//    when(archivosModernizacionRepository.archivosSolicitudTipoProceso(anyLong(), anyInt()))
//        .thenReturn(getArchivosSolicitudTipoProceso());
    when(personaCiudadanoRepository.findByTipoDocAndNumeroDoc(anyString(), anyString()))
        .thenReturn(personaCiudadanoList);
    when(departamentoRepository.findById(anyLong()))
        .thenReturn(ofNullable(getDepartamentoEntity(11L)));
    when(municipioRepository.findById(anyLong())).thenReturn(getMunicipioEntity());
    when(tipoIdentRepository.findById(anyString())).thenReturn(of(getTipoIdentEntity()));
    when(motivoCancelacionRepository.findByNombre(anyString()))
        .thenReturn(getMotivoCancelacionEntity());
    when(autoridadTransitoRepository.findByAutotransIdauttra(anyLong()))
        .thenReturn(getOrganismoAutoridadTransito());
    when(mensajesValidacionRepository.findByMensajesvalCod(anyString()))
        .thenReturn(getMensajesValidacionEntity(true));
    when(infoTecnicaAutomService.getInfoTecnicaByPlaca(anyString()))
        .thenReturn(getConsultarInfoTecnicaOut(2500L));
    when(fthService.consultarFTHConItemsVeh(Mockito.any())).thenReturn(consultarFTHConItemsVeh());
    when(fthService.consultarFthChasisYCarroceria(anyLong())).thenReturn(getFichaTecnicaDTO());
    when(fthService.getInfoTecnicaByFTH(anyString())).thenReturn(getConsultarFTHDTO());

    ValidacionModernizacionOut responseMethod = modernizacionService.consultarInformacionSolicitudXId(427959L);
    Assertions.assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("Consultar informacion solicitud por Id no hay informacion")
  void consultarInformacionSolicitudXIdNull() throws ElementoNoEncontradoException {
    when(solicitudModernizacionRepository.consultarSolicitud(anyLong())).thenReturn(null);
    when(mensajesValidacionRepository.findByMensajesvalCod(anyString()))
        .thenReturn(getMensajesValidacionEntity(false));
    ValidacionModernizacionOut responseMethod = modernizacionService.consultarInformacionSolicitudXId(427959L);
    Assertions.assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("Obtener Detalle MT por id exitoso")
  void obtenerEstadosDetalleMT() throws ElementoNoEncontradoException {
    Long idSolicitud = 1L;
    LogProcesoEntity logProcesoEntity = new LogProcesoEntity();
    logProcesoEntity.setId(idSolicitud);
    logProcesoEntity.setFechaProceso(new Date());
    List<LogProcesoEntity> logProcesoEntities = new ArrayList<>();
    logProcesoEntities.add(logProcesoEntity);
    Mockito.when(logProcesoService.obtenerPorId(anyLong())).thenReturn(logProcesoEntities);
    List<LogProcesoDTO> resp = modernizacionService.obtenerEstadosDetalleMT(idSolicitud);
    Assertions.assertNotNull(resp);
    Assertions.assertEquals(logProcesoEntities.size(), resp.size());
  }

  @Test
  @DisplayName("Obtener estados detalle MT - Falla al obtener estados")
  void obtenerEstadosDetalleMTFail() throws ElementoNoEncontradoException {

    Long idSolicitud = 1L;
    Mockito.when(logProcesoService.obtenerPorId(idSolicitud)).thenReturn(Collections.emptyList());

    List<LogProcesoDTO> resp = modernizacionService.obtenerEstadosDetalleMT(idSolicitud);
    Assertions.assertNotNull(resp);
    Assertions.assertTrue(resp.isEmpty());
  }

  @Test
  @DisplayName("Obtener comentarios MT - Falla al obtener comentarios")
  void obtenerComentariosMTFail() throws ElementoNoEncontradoException {

    Long idSolicitud = 1L;
    Mockito.when(comentarioMTService.obtenerComentarioMT(idSolicitud))
        .thenReturn(new ArrayList<>());
    List<ComentarioMTDTO> resultado = modernizacionService.obtenerComentariosMT(idSolicitud);
    Assertions.assertNotNull(resultado);
    Assertions.assertTrue(resultado.isEmpty());
  }

  @Test
  @DisplayName("Obtener comentarios MT por id exitoso")
  void obtenerComentariosMT() throws ElementoNoEncontradoException {
    Long idSolicitud = 1L;
    List<ComentarioMTEntity> comentarios = new ArrayList<>();

    when(comentarioMTService.obtenerComentarioMT(any())).thenReturn(comentarios);

    List<ComentarioMTDTO> resultado = modernizacionService.obtenerComentariosMT(idSolicitud);

    Assertions.assertEquals(Collections.emptyList(), resultado);
    Assertions.assertNotNull(resultado);
  }

  @Test
  void dadoConsumoConsultarInformacionSolicitudXIdCuandoNoHayInformacionEntoncesExpcecion()
      throws ElementoNoEncontradoException {
    assertThrows(
        ElementoNoEncontradoException.class,
        () -> modernizacionService.consultarSolicitudModernizacion(5L));
  }

  @Test
  @DisplayName("obtener certificado cumplimiento por Id de Solicitud Exitoso")
  void obtenerCertificadoCumplimientoByIdSolicitudExitoso()
      throws ElementoNoEncontradoException, ErrorGeneralException {
    when(smRaCercumreqRepository.obtenerCercumreq(anyString()))
        .thenReturn(Collections.singletonList(getSmRaCercumreqEntity()));
    when(personaService.consultarinfoBasicaPorIdPersona(null, null, 2121147L))
        .thenReturn(infoPersonaDTOList.get(0));
    when(fthService.getTipoFTH(anyString())).thenReturn(getTipoFTHDTO());
    when(automotorService.getByIdRegistro(anyLong())).thenReturn(getAutomotorDTO());
    when(infoTecnicaAutomService.consultarInfoTecnica(anyLong()))
        .thenReturn(getConsultarInfoTecnicaOut(2500L));
    CertificadoCumplimientoDTO responseMethod = modernizacionService
        .obtenerCertificadoCumplimientoByIdSolicitud(anyString());
    Assertions.assertNotNull(responseMethod);
  }

  @Test
  void obtenerComentarioMTExitoso() throws ElementoNoEncontradoException {
    when(comentarioMTService.obtenerComentarioMT(anyLong()))
        .thenReturn(Collections.singletonList(new ComentarioMTEntity()));
    assertNotNull(modernizacionService.obtenerComentariosMT(anyLong()));
  }

  @Test
  @DisplayName("CUR01130 desistir solicitud de modernizacion Exitoso")
  void desistirSolicitudExitoso() throws ElementoNoEncontradoException, ErrorGeneralException {
    when(certificadoDesinFisicaService.tieneCertificDesintegFisica(anyString()))
        .thenReturn(getMensajeCargaOUT(false));
    when(notificacionPmvcService.enviarCorreoNotificacion(anyLong(), any()))
        .thenReturn(getMensajeCargaOUT(true));
    when(dijinService.consultarRevisionesDijinXPlaca(anyString()))
        .thenReturn(getRevisionDijinDTO());
    when(utilitariosPmvcService.obtenerTipoModernPorCod(anyString()))
        .thenReturn(getTipoModernizacionDTO());
    when(utilitariosPmvcService.consultarMotivosRevisionXIdPostulacion(anyInt()))
        .thenReturn(Collections.singletonList(getMotivoRevisionDijinDTO()));
    assertNotNull(modernizacionService.desistirSolicitud(getTramiteCiudadanoPmvcDTO()));
  }

  @Test
  @DisplayName("consultar Banco Exitoso")
  void consultarBancoExotoso() {
    when(bancoRepository.findAllEstadoActivo()).thenReturn(Collections.singletonList((new BancoEntity())));

    assertNotNull(modernizacionService.consultarBanco());
  }

  @Test
  @DisplayName("consultar tipo cuenta Exitoso")
  void consultarTipoCuentaExitoso() {
    when(tipoCuentaRepository.findAllEstadoActivo()).thenReturn(Collections.singletonList((new TipoCuentaEntity())));

    assertNotNull(modernizacionService.consultarTipoCuenta());
  }

  private LogProcesoDTO getlogProcesoDTO() {
    LogProcesoDTO logProcesoDTO = new LogProcesoDTO();
    logProcesoDTO.setFechaCompleta("2019-09-03 08:55:27.000");
    logProcesoDTO.setEstado("RECHAZADA");
    return logProcesoDTO;
  }

  private SolicitudModernizacionEntity getSolicitudModernizacionEntity(Long smodercargId) {
    return solicitudModernizacionEntityList.stream()
        .filter(solicitudPmvc -> solicitudPmvc.getSmodercargId().equals(smodercargId))
        .findAny()
        .orElse(null);
  }

  private Propietario getPropietario(Long id) {
    return propietarioList.stream()
        .filter(propetario -> propetario.getId().equals(id))
        .findAny()
        .orElse(null);
  }

  private AutomotorEntity getAutomotorEntity(String placa) {
    return atomotorList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .findAny()
        .orElse(null);
  }

  private ConsultarInfoTecnicaOut getConsultarInfoTecnicaOut(Long capacidadCarga) {
    return consultarInfoTecnicaOutLis.stream()
        .filter(
            consultarInfoTecnica -> consultarInfoTecnica.getCapacidadCarga().equals(capacidadCarga))
        .findAny()
        .orElse(null);
  }

  private DepartamentoEntity getDepartamentoEntity(Long departamentoId) {
    return departamentoEntityList.stream()
        .filter(depto -> departamentoId.equals(depto.getId()))
        .findAny()
        .orElse(null);
  }

  private TipoIdentEntity getTipoIdentEntity() {
    TipoIdentEntity tipoIdentEntity = new TipoIdentEntity();
    tipoIdentEntity.setNombre("Cedula cuidadania");
    return tipoIdentEntity;
  }

  private MensajeCargaOUT getMensajeCargaOUT(boolean exitoso) {
    return exitoso ? new MensajeCargaOUT(true, null) : new MensajeCargaOUT(false, null);
  }

  private TramiteCiudadanoPmvcDTO getTramiteCiudadanoPmvcDTO() {
    TramiteCiudadanoPmvcDTO tramiteCiudadanoPmvcDTO = new TramiteCiudadanoPmvcDTO();
    SubTipoProcesoDTO subTipoProcesoDTO = new SubTipoProcesoDTO();
    subTipoProcesoDTO.setCodigo("RECON_ECO_CON_TRM_SOAT");
    tramiteCiudadanoPmvcDTO.setIdSolicitud(1L);
    tramiteCiudadanoPmvcDTO.setPlaca("ABC123");
    tramiteCiudadanoPmvcDTO.setTipoModernizacion(subTipoProcesoDTO);
    return tramiteCiudadanoPmvcDTO;
  }

  private List<RevisionDijinDTO> getRevisionDijinDTO() {
    RevisionDijinDTO revisionDijinDTO = new RevisionDijinDTO();
    ResultadoRevisionDijinDTO resultadoRevisionDijinDTO = new ResultadoRevisionDijinDTO();
    MotivoRevisionDijinDTO motivoRevisionDijinDTO = new MotivoRevisionDijinDTO();
    motivoRevisionDijinDTO.setNombre(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
    resultadoRevisionDijinDTO.setNombre(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
    revisionDijinDTO.setId(1L);
    revisionDijinDTO.setFechaExpedicion("2022-10-02");
    revisionDijinDTO.setRevidijinResrevdijNombre(resultadoRevisionDijinDTO);
    revisionDijinDTO.setEstadoDocumNombre("NO UTILIZADO");
    revisionDijinDTO.setRevidijinMotrevdijNombre(motivoRevisionDijinDTO);
    return Collections.singletonList(revisionDijinDTO);
  }

  private TipoModernizacionDTO getTipoModernizacionDTO() {
    TipoModernizacionDTO tipoModernizacionDTO = new TipoModernizacionDTO();
    tipoModernizacionDTO.setId(1L);
    tipoModernizacionDTO.setCodigo(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
    return tipoModernizacionDTO;
  }

  private MotivoRevisionDijinDTO getMotivoRevisionDijinDTO() {
    MotivoRevisionDijinDTO motivoRevisionDijinDTO = new MotivoRevisionDijinDTO();
    motivoRevisionDijinDTO.setNombre(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
    return motivoRevisionDijinDTO;
  }

  private MensajesValidacionEntity getMensajesValidacionEntity(boolean exitoso) {
    MensajesValidacionEntity mensajesValidacionEntity = new MensajesValidacionEntity();
    mensajesValidacionEntity.setMensajesvalMsj(
        exitoso
            ? "Señor usuario, si usted encuentra inconsistencia en la información aquí presentada,"
                + " debe dirigirse al organismo de tránsito donde se encuentra matriculado su"
                + " vehículo, para realizar la corrección de la información; Si no lo hace, será"
                + " devuelta su solicitud más adelante y tendrá que iniciar nuevamente el"
                + " trámite."
            : "Error al consultar el desatalle del vehículo y la solicitud");
    return mensajesValidacionEntity;
  }

  private Automotor getAutomotorDTO() {
    Automotor automotor = new Automotor();
    automotor.setIdVehicularUnicoInternacional("9GDFVZ349MB003064");
    automotor.setPlaca("ABC123");
    automotor.setEstaRepuesto("N");
    automotor.setEstado("ACTIVO");
    automotor.setNroRegistro(123L);
    automotor.setModelo((short) 2000);

    ModalidadServicio modalidad = new ModalidadServicio();
    modalidad.setId(2);
    automotor.setModalidadServicio(modalidad);

    ClaseVehiculo claseVehiculo = new ClaseVehiculo();
    claseVehiculo.setId((short) 2);
    automotor.setClaseVehiculo(claseVehiculo);

    TipoCarroceria tipoCarroceria = new TipoCarroceria();
    tipoCarroceria.setId(2);
    automotor.setTipoCarroceria(tipoCarroceria);

    return automotor;
  }

  private TipoFTHDTO getTipoFTHDTO() {
    TipoFTHDTO tipoFTHDTO = new TipoFTHDTO();
    tipoFTHDTO.setIdCarroceria("1");
    return tipoFTHDTO;
  }

  private SmRaCercumreqEntity getSmRaCercumreqEntity() {
    SmRaCercumreqEntity smRaCercumreqEntity = new SmRaCercumreqEntity();
    smRaCercumreqEntity.setIdRegistroCertificadoCumplimientoReq(3040L);
    SmRaPolcauproEntity smRaPolcauproEntity = new SmRaPolcauproEntity();
    smRaPolcauproEntity.setIdpersona(2121147L);
    smRaCercumreqEntity.setVehAutomotor(294407543L);
    smRaCercumreqEntity.setIdPersonaLeasing(2121147L);
    smRaCercumreqEntity.setFichaTecnicaHomologacionVehiculo("AA58263");
    smRaCercumreqEntity.setSmRaPolcauproEntidadList(Collections.singletonList(smRaPolcauproEntity));

    return smRaCercumreqEntity;
  }

  private ArchivosModernizacionEntity getArchivosSolicitudTipoProceso() {
    ArchivosModernizacionEntity archivosModernizacionEntity = new ArchivosModernizacionEntity();
    archivosModernizacionEntity.setId(6L);
    archivosModernizacionEntity.setNombreArchivo("Cedula.pdf");
    return archivosModernizacionEntity;
  }

  private MotivoCancelacionEntity getMotivoCancelacionEntity() {
    MotivoCancelacionEntity motivoCancelacionEntity = new MotivoCancelacionEntity();
    motivoCancelacionEntity.setDescripcion("MotivoCancelacionEntity");
    return motivoCancelacionEntity;
  }

  private ConsultarFTHIContemsOut consultarFTHConItemsVeh() {
    ConsultarFTHIContemsOut consultarFTHIContemsOut = new ConsultarFTHIContemsOut();
    consultarFTHIContemsOut.setCodigoResultado("EXITOSO");
    ItemFTH itemFTHS = new ItemFTH();
    itemFTHS.setValor("0");
    consultarFTHIContemsOut.setItemsFTH(Collections.singletonList(itemFTHS));
    return consultarFTHIContemsOut;
  }

  private FichaTecnicaDTO getFichaTecnicaDTO() {
    FichaTecnicaDTO fichaTecnicaDTO = new FichaTecnicaDTO();

    FTH fthAutomotorEntity = new FTH();
    fthAutomotorEntity.setNumero("58965741");
    TipoCarroceria tipoCarroceria = new TipoCarroceria();
    tipoCarroceria.setNombre("FURGON");
    fthAutomotorEntity.setCarroceria(tipoCarroceria);
    fichaTecnicaDTO.setCarroceria(fthAutomotorEntity);

    return fichaTecnicaDTO;
  }

  private ConsultarFTHDTO getConsultarFTHDTO() {
    ConsultarFTHDTO consultarFTHDTO = new ConsultarFTHDTO();
    consultarFTHDTO.setConfiguracion("DGo5555");
    consultarFTHDTO.setNroEjes("3");
    consultarFTHDTO.setPesoBrutoVehicular("23T");
    return consultarFTHDTO;
  }

  private Optional<MunicipioEntity> getMunicipioEntity() {
    MunicipioEntity municipioEntity = new MunicipioEntity();
    municipioEntity.setId(11001000L);
    municipioEntity.setNombre("BOGOTA");
    return Optional.of(municipioEntity);
  }

  private AutoridadTransitoHQEntity getOrganismoAutoridadTransito() {
    AutoridadTransitoHQEntity autoridadTransitoHQ = new AutoridadTransitoHQEntity();
    autoridadTransitoHQ.setAutotransIdauttra(63594000L);
    EmpresaEntity empresaEntity = new EmpresaEntity();
    empresaEntity.setEmpresaRazosocia("INS DE TTOyTTE QUIMBAYA");
    autoridadTransitoHQ.setEmpresa(empresaEntity);
    return autoridadTransitoHQ;
  }

  private LogProcesoEntity getLogProcesoEntity() {
    LogProcesoEntity logProcesoEntity = new LogProcesoEntity();
    logProcesoEntity.setFechaProceso(new Date());
    logProcesoEntity.setEstadoNuevo("ACTIVO");
    logProcesoEntity.setDescripcion("DESCRIPCION");
    return logProcesoEntity;
  }

  private SolicitudModernizacionDTO getSolicitudModernizacionDTO(){
    SolicitudModernizacionDTO solicitud = new SolicitudModernizacionDTO();
    solicitud.setPlaca("ABC123");

    SimpleCaptchaInDto captcha = new SimpleCaptchaInDto();
    captcha.setCaptchaLogin("OK");
    captcha.setValue("123456");
    solicitud.setCaptcha(captcha);

    SubTipoProcesoDTO subTipoProcesoDTO = new SubTipoProcesoDTO();
    subTipoProcesoDTO.setCodigo("PMVC");
    solicitud.setTpostulacion(subTipoProcesoDTO);

    solicitud.setTerminos(true);
    solicitud.setLeasing(false);
    solicitud.setTdoc("CC");
    solicitud.setNdoc("123456789");

    return solicitud;
  }

  private List<String> getEstadosPostulacion() {
    return Arrays.asList(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre(),
            EstadosSolicitudPmvcEnum.APROBADA.getNombre(), EstadosSolicitudPmvcEnum.DISPONIBILIDAD_EXISTENTE.getNombre());
  }

  private List<PropietarioEntity> getPropietarioEntities() {
    List<PropietarioEntity> listaPropietarios = new ArrayList<>();
    PropietarioEntity propietario = new PropietarioEntity();
    propietario.setId(1L);
    PersonaHQEntity personaHQEntity = new PersonaHQEntity();
    personaHQEntity.setPersonaNrodocume("123456789");
    TipoIdentEntity tipoIdentEntity= new TipoIdentEntity();
    tipoIdentEntity.setNombre("Cedula");
    tipoIdentEntity.setId("CC");
    tipoIdentEntity.setAbreviatura("CC");
    personaHQEntity.setTipoIdentEntidad(tipoIdentEntity);
    personaHQEntity.setEstado("ACTIVA");
    TipoPropiedadEntity tipoPropiedadEntity = new TipoPropiedadEntity();
    tipoPropiedadEntity.setId(1);
    propietario.setTipoPropiedadEntidad(tipoPropiedadEntity);
    propietario.setPersonaHQEntidad(personaHQEntity);
    listaPropietarios.add(propietario);
    return listaPropietarios;
  }

  private ConsultarInfoTecnicaOut getConsultarInfoTecnicaOut() {
    ConsultarInfoTecnicaOut consultarInfoTecnicaOutEsperado = new ConsultarInfoTecnicaOut();
    consultarInfoTecnicaOutEsperado.setExitoso(true);
    consultarInfoTecnicaOutEsperado.setPeso(10);
    consultarInfoTecnicaOutEsperado.setConfiguracionDescripcion("CONFIG");
    return consultarInfoTecnicaOutEsperado;
  }
}
