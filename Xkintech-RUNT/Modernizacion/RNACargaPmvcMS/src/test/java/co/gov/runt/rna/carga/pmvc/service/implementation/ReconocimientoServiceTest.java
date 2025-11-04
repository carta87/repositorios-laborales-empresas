package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.automotor.jpa.repository.AutomotorRepository;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.AutomotorEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SubTipoProcesoEntity;
import co.gov.runt.rna.carga.pmvc.dto.ArchivoAdjuntoDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosPropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.dto.TipoAnexoDTO;
import co.gov.runt.rna.carga.pmvc.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.jpa.repository.HomologacionTipoCancelacionRespository;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.rna.carga.pmvc.library.service.implementation.CambiarEstadoService;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.service.implementation.ComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.implementation.DocumentoService;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.*;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.UtilidadesJson;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Prueba Unitaria ReconocimientoEconoService
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class ReconocimientoServiceTest {

  @InjectMocks
  private ReconocimientoService reconocimientoService;
  @Mock
  private DocumentoService documentoService;
  @Mock
  private InformacionUsuario informacionUsuario;
  @Mock
  private AutomotorRepository automotorRepository;
  @Mock
  private ComConstanteService comConstanteService;
  @Mock
  private TrazabilidadService trazabilidadService;
  @Mock
  private ModernizacionService modernizacionService;
  @Mock
  private CambiarEstadoService cambiarEstadoService;
  @Mock
  private ServicioConsultaService servicioConsultaService;
  @Mock
  private InformacionBancariaService informacionBancariaService;
  @Mock
  private ReconocimientoEconomicoService reconocimientoEconomicoService;
  @Mock
  private SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;
  @Mock
  private HomologacionTipoCancelacionRespository homologacionTipoCancelacionRespository;
  private List<AutomotorEntity> atomotorList;

  @BeforeEach
  public void setUp() throws ErrorGeneralException {
    atomotorList = UtilidadesJson.cargarJsonDesdeArchivo("automotor.json", new TypeReference<>() {
    });
  }

  @Test
  @DisplayName("Registrar solicitud de reconocimiento economico exitoso")
  void registrarReconomientoEconoExitoso() {

    when(reconocimientoEconomicoService.registrarSolicitudReconocimiento(
        any(DatosSolicitudReconoEconoDTO.class)))
        .thenReturn(getMensajeCargaOUT());

    when(solicitudProcesoCiudadanoRepository.findById(
        getDatosSolicitudReconoEconoDTO().getSolicitud()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));

    MensajeCargaOUT resultado = reconocimientoService.registrarReconomientoEcono(getDatosSolicitudReconoEconoDTO());

    Assertions.assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
  }

  @Test
  @DisplayName("consultar adjuntos solicitud exitoso")
  void consultarAdjuntosSolicitudExitoso() {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(modernizacionService.consultarAdjuntosSolicitud(anyString(), any(), anyString(), any()))
        .thenReturn(getArchivoAdjuntoDTO());

    MensajeCargaOUT responseMethod = reconocimientoService.consultarAdjuntosSolicitud(1L);
    assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("consultar reconocimiento Economico exitoso")
  void consultarReconoEconoExitoso() {
    when(informacionBancariaService.obtenerInformacionCuentasPropietarios(anyLong()))
        .thenReturn(getInformacionBancariaDTO());
    when(servicioConsultaService.consultarArchivosReconocimiento(anyLong()))
        .thenReturn(Collections.singletonList(getDatosArchivoReconoEconoDTO()));

    List<InformacionBancariaDTO> responseMethod = reconocimientoService.consultarReconoEcono(1L);
    assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("validar tipo cancelacion exitoso")
  void validarTipoCancelacionExitoso() {
    when(solicitudProcesoCiudadanoRepository.findById(anyLong()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));
    when(automotorRepository.findByPlaca(anyString())).thenReturn(getAutomotorEntity("VAG261"));
    when(homologacionTipoCancelacionRespository.findMotivo(anyString(), anyLong())).thenReturn(1);

    MensajeCargaOUT responseMethod = reconocimientoService.validarTipoCancelacion(1L);
    assertNotNull(responseMethod);
  }

  @Test
  @DisplayName("actualizar reconomiento Economico exitoso")
  void actualizarReconomientoEconoExitoso() throws ElementoNoEncontradoException {
    when(reconocimientoEconomicoService.actualizarSolicitudReconocimiento(any()))
        .thenReturn(new MensajeCargaOUT(true, null));
    when(comConstanteService.consultarConstanteValor(anyString(), anyString()))
        .thenReturn("/oracle/applications/archivosSHQ/Modernizacion/");

    MensajeCargaOUT responseMethod = reconocimientoService
        .actualizarReconomientoEcono(getDatosSolicitudReconoEconoDTO());
    assertNotNull(responseMethod);
  }

  private AutomotorEntity getAutomotorEntity(String placa) {
    return atomotorList.stream()
        .filter(automotor -> automotor.getPlaca().equals(placa))
        .findAny()
        .orElse(null);
  }

  private List<InformacionBancariaDTO> getInformacionBancariaDTO() {
    InformacionBancariaDTO informacionBancariaDTO = new InformacionBancariaDTO();
    informacionBancariaDTO.setIdInfoBancaria(1L);
    return Collections.singletonList(informacionBancariaDTO);
  }

  private List<ArchivoAdjuntoDTO> getArchivoAdjuntoDTO() {
    return Collections.singletonList(ArchivoAdjuntoDTO.builder()
        .id(42)
        .tamano(1)
        .tipoAnexo(TipoAnexoDTO.builder().id(1L).build())
        .msjInformativo("documento")
        .nombre("CEDULAPROXAJ251094.pdf")
        .pedirPorPropietario(Boolean.FALSE)
        .extension(
            "/oracle/applications/archivosSHQ/Modernizacion//reconoEcono/439117//C_1019095984/CEDULAPROXAJ251094.pdf")
        .extension("pdf").build());
  }

  private DatosSolicitudReconoEconoDTO getDatosSolicitudReconoEconoDTO() {
    DatosSolicitudReconoEconoDTO solicitudReconoEconoDTO = new DatosSolicitudReconoEconoDTO();
    solicitudReconoEconoDTO.setIdRegistro(1L);
    solicitudReconoEconoDTO.setSolicitud(123L);
    solicitudReconoEconoDTO.setUsuarioRegistra("usuario123");
    solicitudReconoEconoDTO.setIpRegistro("192.168.1.1");
    solicitudReconoEconoDTO.setIdProceso(456);
    solicitudReconoEconoDTO.setEstadoAnterior("ACEPTADA");

    List<DatosPropietarioDTO> listPropiestarios = new ArrayList<>();
    DatosPropietarioDTO propietario1 = new DatosPropietarioDTO();
    propietario1.setIdPropietario("1");
    listPropiestarios.add(propietario1);

    DatosPropietarioDTO propietario2 = new DatosPropietarioDTO();
    propietario2.setIdPropietario("2");
    listPropiestarios.add(propietario2);
    propietario2.setListArchivo(Collections.singletonList(getDatosArchivoReconoEconoDTO()));
    solicitudReconoEconoDTO.setListaPropietarios(listPropiestarios);
    return solicitudReconoEconoDTO;
  }

  private DatosArchivoReconoEconoDTO getDatosArchivoReconoEconoDTO() {
    DatosArchivoReconoEconoDTO datosArchivoReconoEconoDTO = new DatosArchivoReconoEconoDTO();
    datosArchivoReconoEconoDTO.setId(1L);
    datosArchivoReconoEconoDTO.setNombreArchivo("CEDULAPROXAJ251094.pd");
    return datosArchivoReconoEconoDTO;
  }

  private MensajeCargaOUT getMensajeCargaOUT() {
    MensajeCargaOUT mensajeCarga = new MensajeCargaOUT();
    mensajeCarga.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());

    return mensajeCarga;
  }

  private SolicitudProcesoCiudadanoEntity getSolicitudProcesoCiudadanoEntity() {
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = new SolicitudProcesoCiudadanoEntity();
    SubTipoProcesoEntity subTipoProcesoEntity = new SubTipoProcesoEntity();
    subTipoProcesoEntity.setId(2L);
    subTipoProcesoEntity.setCodigo("RECON_ECO_CON_TRM_SOAT");
    solicitudProcesoCiudadano.setId(1L);
    solicitudProcesoCiudadano.setPlaca("VAG261");
    solicitudProcesoCiudadano.setSubTipoProceso(subTipoProcesoEntity);
    return solicitudProcesoCiudadano;
  }
}
