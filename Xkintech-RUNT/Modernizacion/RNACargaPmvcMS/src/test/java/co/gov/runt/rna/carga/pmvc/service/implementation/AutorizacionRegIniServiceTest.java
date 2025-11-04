package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.automotor.dto.api.*;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHConItemsVehIn;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.FTH;
import co.gov.runt.rna.carga.automotor.dto.fth.Homologacion;
import co.gov.runt.rna.carga.automotor.dto.fth.ItemFTH;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.jpa.repository.RaCercumvehFinalRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumreqRepository;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumvehRepository;
import co.gov.runt.rna.carga.automotor.service.IFthService;
import co.gov.runt.rna.carga.automotor.service.IInfoTecnicaAutomService;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.ArchivoAdjuntoDTO;
import co.gov.runt.rna.carga.pmvc.dto.AutorizacionRegistroInicialDTO;
import co.gov.runt.rna.carga.pmvc.dto.PropietarioDTO;
import co.gov.runt.rna.carga.pmvc.jpa.repository.SolicitudAutRegistroInicialArchivosRepository;
import co.gov.runt.rna.carga.pmvc.library.service.ICambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.service.ICoordinarModernizacionService;
import co.gov.runt.rna.carga.utilidades.dto.DocumentosOut;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.dto.TipoCombustibleDTO;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.*;
import co.gov.runt.rna.carga.utilidades.service.*;
import co.gov.runt.rna.carga.utilidades.service.implementation.ComConstanteService;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import co.gov.runt.utilidades.utilities.InformacionUsuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria AutorizacionRegIniServiceTest
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class AutorizacionRegIniServiceTest {

  @InjectMocks AutorizacionRegIniService autorizacionRegIniService;
  @Mock LiquidacionCiudadanoRepository liquidacionCiudadanoRepository;
  @Mock IFthService iFthService;
  @Mock IInfoTecnicaAutomService iInfoTecnicaAutomService;
  @Mock
  ComConstanteService comConstanteService;
  @Mock
  MensajesValidacionRepository mensajesValidacionRepository;
  @Mock
  SmRaCercumvehRepository smRaCercumvehRepository;
  @Mock
  RaCercumvehFinalRepository raCercumvehFinalRepository;
  @Mock
  ITipoCombustibleService iTipoCombustibleService;
  @Mock
  ISolicitudModernizacion iSolicitudModernizacion;
  @Mock
  ISolicitudPmvcService iSolicitudPmvcService;
  @Mock
  SolicitudPmvcRepository solicitudPmvcRepository;
  @Mock
  ICoordinarModernizacionService iCoordinarModernizacionService;
  @Mock
  ISolicitudCiudadanoService iSolicitudCiudadanoService;
  @Mock
  ISubTipoProcesoService iSubTipoProcesoService;
  @Mock
  ICambiarEstadoService iCambiarEstadoService;
  @Mock
  SmRaCercumreqRepository smRaCercumreqRepository;
  @Mock
  SmRaPolcauproRepository smRaPolcauproRepository;
  @Mock
  SolicitudAutRegistroInicialArchivosRepository solicitudAutRegistroInicialArchivosRepository;
  @Mock IDocumentoService iDocumentoService;
  @Mock TrazabilidadService trazabilidadService;
  @Mock InformacionUsuario informacionUsuario;
  @Mock
  SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  @Mock
  INotificacionModernizacionService iNotificacionModernizacionService;

  private MensajeCargaOUT obtenerMensajeExitoso() {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    mensajeCargaOUT.setExitoso(true);
    mensajeCargaOUT.setCodigoResultado(ConstantesAutomotor.CodigoRespuesta.EXITOSO.toString());
    return mensajeCargaOUT;
  }

  @Test
  @DisplayName("Validar si hay uan tarifa por pagar")
  void validarTarifaExitoso() {
    Long idSolicitud = 123L;
    List<LiquidacionCiudadanoEntity> listaLiquidacionCiudadano = new ArrayList<>();
    LiquidacionCiudadanoEntity liquidacionCiudadano = new LiquidacionCiudadanoEntity();
    liquidacionCiudadano.setLqprocesosEstado("NO PAGADO");
    LiquidacionProcesoHQEntity liquidacionProcesoHQEntity = new LiquidacionProcesoHQEntity();
    liquidacionProcesoHQEntity.setId(anyLong());
    liquidacionCiudadano.setLiquidacionProcesoHQ(liquidacionProcesoHQEntity);
    listaLiquidacionCiudadano.add(liquidacionCiudadano);

    when(liquidacionCiudadanoRepository.buscarPorSolicitudProcesoCiudadano(idSolicitud))
        .thenReturn(listaLiquidacionCiudadano);

    MensajeCargaOUT resultado = autorizacionRegIniService.validarTarifa(idSolicitud);

    assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
    assertEquals(true, resultado.isExitoso());
    assertEquals(
        liquidacionCiudadano.getLiquidacionProcesoHQ().getId().toString(), resultado.getMensaje());
  }

  @Test
  @DisplayName("Automotor to DTO exitoso")
  void automotorToDTOExitoso() throws ErrorGeneralException {
    ConsultarFTHConItemsVehIn consultarFTHConItemsVehIn = new ConsultarFTHConItemsVehIn();
    when(iFthService.consultarFTHConItemsVeh(consultarFTHConItemsVehIn))
        .thenReturn(consultarFTHConItemsVehTest());
    when(iInfoTecnicaAutomService.consultarInfoTecnica(anyLong()))
        .thenReturn(consultarInfoTecnicaTest());
    when(iFthService.consultarFthChasisYCarroceria(anyLong()))
        .thenReturn(consultarFthChasisYCarroceriaTest());
    when(iFthService.getInfoTecnicaByFTH(anyString())).thenReturn(getInfoTecnicaByFTHTest());

    Automotor automotor = new Automotor();
    automotor.setNroRegistro(1L);
    automotor.setPlaca("test");
    automotor.setIdVehicularUnicoInternacional("test");
    automotor.setNroMotor("test");
    automotor.setAutomotorNrochasis("test");
    automotor.setNroSerie("test");
    automotor.setModelo((short) 1);
    TipoCarroceria tipo = new TipoCarroceria();
    tipo.setId(1);
    automotor.setTipoCarroceria(tipo);
    ModalidadServicio modalidad = new ModalidadServicio();
    modalidad.setId(1);
    automotor.setModalidadServicio(modalidad);
    ClaseVehiculo clasesVehiculoHQ = new ClaseVehiculo();
    clasesVehiculoHQ.setId((short) 1);
    clasesVehiculoHQ.setNombre("test");
    TipoServicio tipoServicioHQ = new TipoServicio();
    tipoServicioHQ.setId(1);
    tipoServicioHQ.setNombre("test");
    InformacionAutomotorDTO respuesta =
        autorizacionRegIniService.automotorToDTO(automotor);

    Assertions.assertNotNull(respuesta);
  }

  private ConsultarFTHIContemsOut consultarFTHConItemsVehTest() {
    ConsultarFTHIContemsOut response = new ConsultarFTHIContemsOut();
    ItemFTH item = new ItemFTH();
    item.setValor("1");
    List<ItemFTH> items = new ArrayList<>();
    items.add(item);
    response.setItemsFTH(items);
    return response;
  }

  private ConsultarInfoTecnicaOut consultarInfoTecnicaTest() {
    ConsultarInfoTecnicaOut response = new ConsultarInfoTecnicaOut();
    response.setPeso(1);
    response.setCapacidadCarga(1L);
    response.setEjes((short) 1);
    response.setConfiguracionDescripcion("Configuracion test");
    return response;
  }

  private FichaTecnicaDTO consultarFthChasisYCarroceriaTest() {
    FichaTecnicaDTO response = new FichaTecnicaDTO();
    FTH fth = new FTH();
    fth.setNumero("1");
    Homologacion homologacion = new Homologacion();
    homologacion.setNombre("test");
    fth.setHomologacion(homologacion);
    response.setCarroceria(fth);
    response.setChasis(fth);
    return response;
  }

  private ConsultarFTHDTO getInfoTecnicaByFTHTest() {
    ConsultarFTHDTO response = new ConsultarFTHDTO();
    response.setConfiguracion("test");
    response.setNroEjes("1");
    response.setPesoBrutoVehicular("1");
    return response;
  }

  @Test
  @DisplayName("registrar autorizacion registro inicial - exitoso")
  void registrarAutorizacionRegistroInicialExitoso()throws Exception {
    when(comConstanteService.consultarConstante(anyString(), anyString()))
            .thenReturn(consultarConstanteTest());
    when(mensajesValidacionRepository.findByMensajesvalCod(anyString())).thenReturn(findByMensajesvalCodTest());
    when(iSolicitudModernizacion.getById(anyLong())).thenReturn(getByIdTest());
    when(iTipoCombustibleService.obtenerTipoCombustiblePorVIN(anyString())).thenReturn(obtenerTipoCombustiblePorVINTest());
    when(iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(anyLong())).thenReturn(getSolicitudCiudadanoPorIdTest());
    when(solicitudProcesoCiudadanoRepository.buscarPorPlaca(null)).thenReturn(buscarPorPlacaTest());
    when(iSubTipoProcesoService.obtenerPorId(anyLong())).thenReturn(obtenerPorIdTest());
    when(iInfoTecnicaAutomService.getInfoTecnicaByPlaca(null)).thenReturn(getInfoTecnicaByPlacaTest());
    when(iSolicitudCiudadanoService.getSolicitudesCiudadanasByPlaca(null)).thenReturn(getSolicitudesCiudadanasByPlacaTest());
    when(iCambiarEstadoService.cambiarEstado(any())).thenReturn(obtenerMensajeExitoso());
    when(smRaCercumreqRepository.save(any())).thenReturn(saveCertificadoReqTest());
    when(smRaCercumvehRepository.save(any())).thenReturn(saveCertificadoVehTest());
    when(smRaPolcauproRepository.save(any())).thenReturn(savePropietarioTest());
    when(iNotificacionModernizacionService.enviarCorreoNotificacion(1L, null)).thenReturn(obtenerMensajeExitoso());
    AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO =
            new AutorizacionRegistroInicialDTO();
    List<InformacionAutomotorDTO> listaAutomotor = new ArrayList<>();
    InformacionAutomotorDTO automotor = InformacionAutomotorDTO.builder().id(1L).build();
    automotor.setNroVin("Test");
    automotor.setEjes(1);
    automotor.setConfiguracion("Test");
    automotor.setIdTipoServicio(1L);
    listaAutomotor.add(automotor);
    autorizacionRegistroInicialDTO.setListaVehiculos(listaAutomotor);
    List<PropietarioDTO> listaPropietario = new ArrayList<>();
    PropietarioDTO propietario = PropietarioDTO.builder().id(1L).build();
    propietario.setTipoDoc("Test");
    propietario.setNumDoc("Test");
    listaPropietario.add(propietario);
    autorizacionRegistroInicialDTO.setListaPropietarios(listaPropietario);
    autorizacionRegistroInicialDTO.setTecnologiasLimpias("true");
    autorizacionRegistroInicialDTO.setInformacionAutomotor(automotor);
    autorizacionRegistroInicialDTO.setModernizacion(1L);
    autorizacionRegistroInicialDTO.setReenvio(true);
    autorizacionRegistroInicialDTO.setTipoPropiedad("L");
    List<PropietarioDTO> listaLocatarios = new ArrayList<>();
    PropietarioDTO locatario = PropietarioDTO.builder().id(2L).build();
    locatario.setTipoDoc("Test2");
    locatario.setNumDoc("Test2");
    listaLocatarios.add(locatario);
    autorizacionRegistroInicialDTO.setListaLocatarios(listaLocatarios);
    List<ArchivoAdjuntoDTO> listaAdjuntos = new ArrayList<>();
    ArchivoAdjuntoDTO adjunto = ArchivoAdjuntoDTO.builder().id(1).build();
    listaAdjuntos.add(adjunto);
    autorizacionRegistroInicialDTO.setListaAnexos(listaAdjuntos);
    autorizacionRegistroInicialDTO.setSolicitud(1L);

    var response = autorizacionRegIniService.registrarAutorizacionRegistroInicial(autorizacionRegistroInicialDTO);

    Assertions.assertNotNull(response);
    Assertions.assertTrue(response.isExitoso());
    Assertions.assertEquals(response.getCodigoResultado(), CodigoRespuestaEnum.EXITOSO.toString());

  }

  private ComConstanteEntity consultarConstanteTest(){
    ComConstanteEntity response = new ComConstanteEntity();
    response.setValor("1");
    return response;
  }

  private MensajesValidacionEntity findByMensajesvalCodTest(){
    MensajesValidacionEntity response = new MensajesValidacionEntity();
    response.setMensajesvalMsj("Mensaje");
    return response;
  }

  private TipoCombustibleDTO obtenerTipoCombustiblePorVINTest(){
    TipoCombustibleDTO response = new TipoCombustibleDTO();
    response.setTecnologiaLimpia("S");
    return response;
  }

  private SolicitudModernizacionEntity getByIdTest(){
    SolicitudModernizacionEntity response = new SolicitudModernizacionEntity();
    SolicitudProcesoCiudadanoEntity ciudadano = new SolicitudProcesoCiudadanoEntity();
    PersonaCiudadanoEntity persona = new PersonaCiudadanoEntity();
    persona.setEmail("Test");
    SubTipoProcesoEntity proceso = new SubTipoProcesoEntity();
    proceso.setCodigo("REPO_HURTO");
    ciudadano.setSubTipoProceso(proceso);
    ciudadano.setPersonaCrei(persona);
    ciudadano.setId(1L);
    response.setSolicitudProcesoCiudadano(ciudadano);
    response.setIdMarcaCrei(2L);
    response.setSmodercargId(1L);
    return response;
  }

  private SolicitudPMVCOut getSolicitudPMVCPorPlacaTest(){
    SolicitudPMVCOut response = new SolicitudPMVCOut();
    response.setIdSolicitud(1L);
    return response;
  }

  private List<RespuestaValidacion> coordinarValCreiCargaTest(){
    List<RespuestaValidacion> response = new ArrayList<>();
    RespuestaValidacion respuesta = new RespuestaValidacion();
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setCodigoRespuesta("EXITOSO");
    respuesta.setRespuestaValidacionApiCLient(mensaje);
    response.add(respuesta);
    return response;
  }

  private SolicitudProcesoCiudadanoEntity getSolicitudCiudadanoPorIdTest(){
    SolicitudProcesoCiudadanoEntity response = new SolicitudProcesoCiudadanoEntity();
    SubTipoProcesoEntity proceso = new SubTipoProcesoEntity();
    proceso.setId(1L);
    response.setSubTipoProceso(proceso);
    response.setPlaca("Test");
    return response;
  }

  private SubTipoProcesoEntity obtenerPorIdTest(){
    SubTipoProcesoEntity response = new SubTipoProcesoEntity();
    response.setRequierePago("Test");
    return response;
  }

  private ConsultarInfoTecnicaOut getInfoTecnicaByPlacaTest(){
    ConsultarInfoTecnicaOut response = new ConsultarInfoTecnicaOut();
    response.setConfiguracion("Test");
    return response;
  }

  private List<SolicitudProcesoCiudadanoEntity> getSolicitudesCiudadanasByPlacaTest(){
    List<SolicitudProcesoCiudadanoEntity> response = new ArrayList<>();
    SolicitudProcesoCiudadanoEntity solicitud = new SolicitudProcesoCiudadanoEntity();
    solicitud.setId(1L);
    response.add(solicitud);
    return response;
  }

  private SmRaCercumreqEntity saveCertificadoReqTest(){
    SmRaCercumreqEntity response = new SmRaCercumreqEntity();
    response.setNroCertificado("Test");
    return response;
  }

  private SmRaCercumvehEntity saveCertificadoVehTest(){
    SmRaCercumvehEntity response = new SmRaCercumvehEntity();
    response.setId(1L);
    return response;
  }

  private SmRaPolcauproEntity savePropietarioTest(){
    SmRaPolcauproEntity response = new SmRaPolcauproEntity();
    response.setId(BigDecimal.valueOf(1));
    return response;
  }

  private SolicitudAutRegInicialArchivosEntity findByIdTest(){
    SolicitudAutRegInicialArchivosEntity response = new SolicitudAutRegInicialArchivosEntity();
    response.setId(1L);
    return response;
  }

  private DocumentosOut guardarDocumentoTest(){
    DocumentosOut response = new DocumentosOut();
    response.setArchivo("Test");
    return response;
  }

  private SolicitudAutRegInicialArchivosEntity saveArchivoTest(){
    SolicitudAutRegInicialArchivosEntity response = new SolicitudAutRegInicialArchivosEntity();
    response.setId(1L);
    return response;
  }

  private SolicitudProcesoCiudadanoEntity buscarPorPlacaTest() {
    SolicitudProcesoCiudadanoEntity response = new SolicitudProcesoCiudadanoEntity();
    response.setId(1L);
    return response;
  }

}
