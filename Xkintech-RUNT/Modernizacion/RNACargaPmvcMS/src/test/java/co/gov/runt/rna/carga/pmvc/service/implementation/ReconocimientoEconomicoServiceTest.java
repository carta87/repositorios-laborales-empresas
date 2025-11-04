package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.DatosPropietarioDTO;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ArchivosSolicitudReconEconoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudReconocimientoRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria ReconocimientoEconoServiceTest
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class ReconocimientoEconomicoServiceTest {

  @InjectMocks
  private ReconocimientoEconomicoService reconocimientoEconomicoService;

  @Mock
  private ArchivosSolicitudReconEconoRepository archivosSolicitudReconEconoRepository;
  @Mock
  private SolicitudReconocimientoRepository solicitudReconocimientoRepository;
  @Mock
  private SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;

  @Test
  @DisplayName("Registro solicitud de reconocimiento Exitoso")
  void registrarSolicitudReconocimientoExitoso() {

    when(solicitudReconocimientoRepository.validarRegistroSolNumTipDoc(any(), any(), any()))
        .thenReturn(0);

    when(solicitudProcesoCiudadanoRepository.findById(any()))
        .thenReturn(Optional.of(getSolicitudProcesoCiudadanoEntity()));

    when(solicitudReconocimientoRepository.save(any()))
        .thenReturn(getSolicitudReconocimientoEntity());

    MensajeCargaOUT resultado = reconocimientoEconomicoService.registrarSolicitudReconocimiento(
        getDatosSolicitudReconoEconoDTO());

    assertEquals(CodigoRespuestaEnum.EXITOSO.toString(), resultado.getCodigoRespuesta());
  }

  @Test
  @DisplayName("actualizar solicitud reconocimiento Exitoso")
  void actualizarSolicitudReconocimientoExitoso() {
    when(solicitudReconocimientoRepository.findByIdSolicitud(anyLong()))
        .thenReturn(Collections.singletonList(getSolicitudReconocimientoEntity()));
    when(archivosSolicitudReconEconoRepository.findByIdSolicitudReconocimiento(anyLong()))
        .thenReturn(Collections.singletonList(getArchivosSolicitudReconEconoEntity()));

    MensajeCargaOUT responseMethod = reconocimientoEconomicoService
        .actualizarSolicitudReconocimiento(getDatosSolicitudReconoEconoDTO());
    assertNotNull(responseMethod);
  }

  private ArchivosSolicitudReconEconoEntity getArchivosSolicitudReconEconoEntity() {
    ArchivosSolicitudReconEconoEntity archivosSolicitudReconEconoEntity = new ArchivosSolicitudReconEconoEntity();
    archivosSolicitudReconEconoEntity.setIdTipoAnexoSolRecno(1);
    return archivosSolicitudReconEconoEntity;
  }

  private DatosSolicitudReconoEconoDTO getDatosSolicitudReconoEconoDTO() {
    DatosSolicitudReconoEconoDTO solicitudReconoEconoDTO = new DatosSolicitudReconoEconoDTO();
    solicitudReconoEconoDTO.setIdRegistro(1L);
    solicitudReconoEconoDTO.setSolicitud(123L);
    solicitudReconoEconoDTO.setUsuarioRegistra("usuario123");
    solicitudReconoEconoDTO.setIpRegistro("192.168.1.1");
    solicitudReconoEconoDTO.setIdProceso(456);
    solicitudReconoEconoDTO.setEstadoAnterior("Activo");

    List<DatosPropietarioDTO> listPropiestarios = new ArrayList<>();
    DatosPropietarioDTO propietario1 = new DatosPropietarioDTO();
    propietario1.setTipoDocumentoPropietario("C");
    propietario1.setNumeroDocumentoPropietario("123456789");
    propietario1.setIdPropietario("1");

    List<DatosArchivoReconoEconoDTO> listArchivo = new ArrayList<>();
    DatosArchivoReconoEconoDTO datosArchivoReconoEconoDTO = new DatosArchivoReconoEconoDTO();
    datosArchivoReconoEconoDTO.setNombreArchivo("UNO");
    datosArchivoReconoEconoDTO.setExtensionArchivo("PDF");
    datosArchivoReconoEconoDTO.setPathArchivo("UNO/UNO/UNO");
    datosArchivoReconoEconoDTO.setIdAnexo(1);

    listArchivo.add(datosArchivoReconoEconoDTO);
    propietario1.setListArchivo(listArchivo);

    listPropiestarios.add(propietario1);
    solicitudReconoEconoDTO.setListaPropietarios(listPropiestarios);
    return solicitudReconoEconoDTO;
  }

  public static SolicitudReconocimientoEntity getSolicitudReconocimientoEntity() {
    SolicitudReconocimientoEntity entity = new SolicitudReconocimientoEntity();
    entity.setIdSolreconocimiento(1L);
    entity.setTipoDocuPropietarioSolreconocimiento("C");
    entity.setNroDocuPropietarioSolreconocimiento("123456789");
    entity.setIdtCuentaSolreconocimiento(1);
    entity.setIdBancoSolreconocimiento(1);
    entity.setNumeroCuentaSolreconocimiento("123456");
    entity.setPorcentajeSolreconocimiento("50%");
    entity.setUsuarioRegSolreconocimiento("usuario123");
    entity.setIpRegSolreconocimiento("192.168.1.1");

    return entity;
  }

  public SolicitudProcesoCiudadanoEntity getSolicitudProcesoCiudadanoEntity() {

    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = new SolicitudProcesoCiudadanoEntity();
    solicitudProcesoCiudadano.setPlaca("ABC123");

    SubTipoProcesoEntity subTipoProceso = new SubTipoProcesoEntity();
    subTipoProceso.setId(1L);

    solicitudProcesoCiudadano.setSubTipoProceso(subTipoProceso);

    return solicitudProcesoCiudadano;
  }
}
