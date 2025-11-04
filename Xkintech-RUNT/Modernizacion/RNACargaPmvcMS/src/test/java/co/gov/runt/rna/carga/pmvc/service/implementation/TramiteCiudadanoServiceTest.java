package co.gov.runt.rna.carga.pmvc.service.implementation;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import co.gov.runt.rna.carga.automotor.jpa.repository.SmRaCercumreqRepository;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.FiltroTramitesDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.LiquidacionCiudadanoRepository;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Prueba Unitaria TramiteCiudadanoServiceTest
 *
 * @author David Pinillos
 */
@ExtendWith(MockitoExtension.class)
class TramiteCiudadanoServiceTest {

  @InjectMocks private TramiteCiudadanoService tramiteCiudadanoService;
  @Mock private SolicitudModernizacionRepository solicitudModernizacionRepository;
  @Mock private SmRaCercumreqRepository smRaCercumreqRepository;
  @Mock private LiquidacionCiudadanoRepository liquidacionCiudadanoRepository;

  private static final String PLACA = "TNB264";

  @Test
  @DisplayName("obtenerSolicitudesModernizacion Listado vacio")
  void obtenerSolicitudesModernizacionVacia() {

    List<SolicitudModernizacionEntity> listaSolicitudModernizacion = new ArrayList<>();

    when(solicitudModernizacionRepository.consultarSolicitud(anyLong(), anyLong(), anyString(), anyLong(), anyLong()))
        .thenReturn(listaSolicitudModernizacion);

    List<TramiteCiudadanoPmvcDTO> result =
        tramiteCiudadanoService.obtenerSolicitudesModernizacion(1L, getFiltroTramitesDTO());

    assertNotNull(result);
  }

  @Test
  @DisplayName("obtenerSolicitudesModernizacion Listado lleno")
  void obtenerSolicitudesModernizacion() {

    Long idPersona = 18677L;

    List<SolicitudModernizacionEntity> listaSolicitudModernizacion = new ArrayList<>();

    listaSolicitudModernizacion.add(getSolicitudModernizacionEntity());

    List<SmRaCercumreqEntity> certCumpReqList = new ArrayList<>();
    when(smRaCercumreqRepository.getByIdModernizacion(
            getSolicitudModernizacionEntity().getSolicitudProcesoCiudadano().getId().toString()))
        .thenReturn(certCumpReqList);

    when(liquidacionCiudadanoRepository.buscarPorIdSolicitudProcesoCiudadano(
            getSolicitudModernizacionEntity().getSolicitudProcesoCiudadano().getId()))
        .thenReturn(new LiquidacionCiudadanoEntity());

    when(solicitudModernizacionRepository.consultarSolicitud(anyLong(), any(), any(), any(), any()))
        .thenReturn(listaSolicitudModernizacion);

    List<TramiteCiudadanoPmvcDTO> result =
        tramiteCiudadanoService.obtenerSolicitudesModernizacion(idPersona, getFiltroTramitesDTO());

    assertNotNull(result);
  }

  private FiltroTramitesDTO getFiltroTramitesDTO(){
    FiltroTramitesDTO filtroTramites = new FiltroTramitesDTO();
    filtroTramites.setIdSolicitud(428060L);
    filtroTramites.setPlaca(PLACA);
    filtroTramites.setTipoProceso(10L);
    filtroTramites.setSubTipoProceso(1L);
    return filtroTramites;
  }


  private SolicitudModernizacionEntity getSolicitudModernizacionEntity() {
    SolicitudModernizacionEntity solicitudModernizacionEntity = new SolicitudModernizacionEntity();
    solicitudModernizacionEntity.setSmodercargId(1L);
    solicitudModernizacionEntity.setSmodercargFecha(new Date());
    solicitudModernizacionEntity.setSolicitudProcesoCiudadano(getSolicitudProcesoCiudadanoEntity());

    EstadoModernizacionEntity estadoModernizacionEntity = new EstadoModernizacionEntity();
    estadoModernizacionEntity.setEstadoId(1);
    solicitudModernizacionEntity.setEstadoModernizacion(estadoModernizacionEntity);

    return solicitudModernizacionEntity;
  }

  private SolicitudProcesoCiudadanoEntity getSolicitudProcesoCiudadanoEntity() {
    SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano =
        new SolicitudProcesoCiudadanoEntity();

    solicitudProcesoCiudadano.setFechaRegistro(new Date());
    solicitudProcesoCiudadano.setEstado("RECHAZADA");
    solicitudProcesoCiudadano.setId(1L);
    solicitudProcesoCiudadano.setPlaca(PLACA);
    solicitudProcesoCiudadano.setRequierePago(1);

    TipoProcesoEntity tipoProcesoEntity = new TipoProcesoEntity();
    tipoProcesoEntity.setId(2L);
    tipoProcesoEntity.setRequierePago(2);

    solicitudProcesoCiudadano.setTipoProceso(tipoProcesoEntity);

    SubTipoProcesoEntity subTipoProcesoEntity = new SubTipoProcesoEntity();
    subTipoProcesoEntity.setId(2L);
    subTipoProcesoEntity.setNombre("RECON_ECO_CON_TRM_SOAT");
    subTipoProcesoEntity.setTipoProceso(tipoProcesoEntity);
    solicitudProcesoCiudadano.setSubTipoProceso(subTipoProcesoEntity);

    return solicitudProcesoCiudadano;
  }
}
