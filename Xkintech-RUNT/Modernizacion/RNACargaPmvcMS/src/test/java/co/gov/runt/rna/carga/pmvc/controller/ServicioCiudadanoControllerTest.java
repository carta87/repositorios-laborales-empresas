package co.gov.runt.rna.carga.pmvc.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import co.gov.runt.rna.carga.entidades.jpa.entity.PersonaCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.FiltroTramitesDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.service.implementation.TramiteCiudadanoService;
import co.gov.runt.rna.carga.pmvc.service.implementation.TrazabilidadService;
import co.gov.runt.rna.carga.utilidades.service.implementation.SolicitudCiudadanoService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioCiudadanoControllerTest {

  @InjectMocks private ServicioCiudadanoController servicioCiudadanoController;
  @Mock private InformacionUsuario informacionUsuario;
  @Mock private SolicitudCiudadanoService solicitudCiudadanoService;
  @Mock private TramiteCiudadanoService tramiteCiudadanoService;
  @Mock private TrazabilidadService trazabilidadService;

  @Test
  @DisplayName("Obtener solicitudes de modernizacion exitoso")
  void obtenerSolicitudModernizacion() throws ElementoNoEncontradoException {

    when(informacionUsuario.getTipoDocUsuario()).thenReturn("tipoDoc");
    when(informacionUsuario.getNumDocUsuario()).thenReturn("numDoc");

    when(solicitudCiudadanoService.getPersonaEntity(any())).thenReturn(getPersonaCiudadanoEntity());
    when(tramiteCiudadanoService.obtenerSolicitudesModernizacion(anyLong(), any()))
        .thenReturn(Collections.singletonList(getTramiteCiudadanoPmvcDTO()));

    List<TramiteCiudadanoPmvcDTO> result =
        servicioCiudadanoController.obtenerSolicitudModernizacion(getfiltroTramites());

    assertNotNull(result);
  }

  private PersonaCiudadanoEntity getPersonaCiudadanoEntity() {
    PersonaCiudadanoEntity personaCiudadanoEntity = new PersonaCiudadanoEntity();
    personaCiudadanoEntity.setId(1L);
    return personaCiudadanoEntity;
  }

  private FiltroTramitesDTO getfiltroTramites() {
    FiltroTramitesDTO filtroTramites = new FiltroTramitesDTO();
    filtroTramites.setIdSolicitud(428060L);
    filtroTramites.setPlaca("TNB264");
    filtroTramites.setTipoProceso(10L);
    filtroTramites.setSubTipoProceso(1L);
    return filtroTramites;
  }

  private TramiteCiudadanoPmvcDTO getTramiteCiudadanoPmvcDTO() {
    TramiteCiudadanoPmvcDTO tramiteCiudadanoPmvcDTO = new TramiteCiudadanoPmvcDTO();
    tramiteCiudadanoPmvcDTO.setIdSolicitud(1L);
    return tramiteCiudadanoPmvcDTO;
  }
}
