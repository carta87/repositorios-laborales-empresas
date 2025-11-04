package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.jpa.entity.PersonaCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.service.ITramiteCiudadanoService;
import co.gov.runt.rna.carga.pmvc.service.ITrazabilidadService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudCiudadanoRequest;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone las operaciones correspondientes al recurso servicios ciudadanos modernizacion
 *
 * @author David Pinillos
 */
@Slf4j
@RestController
@RequestMapping("/servicioCiudadano")
@RequiredArgsConstructor
public class ServicioCiudadanoController {

  private final InformacionUsuario informacionUsuario;
  private final ITrazabilidadService trazabilidadService;
  private final ITramiteCiudadanoService tramiteCiudadanoService;
  private final ISolicitudCiudadanoService solicitudCiudadanoService;

  /**
   * Obtiene la informacion de las solicitudes de modernizacion
   *
   * @param filtroTramites con los datos para la realizar las consultas
   * @return Lista de las solicitudes realizadas segun los parametros de busqueda
   */
  @PostMapping(path = "/solicitudModernizacion", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<TramiteCiudadanoPmvcDTO> obtenerSolicitudModernizacion(
      @RequestBody FiltroTramitesDTO filtroTramites) throws ElementoNoEncontradoException {

    SolicitudCiudadanoRequest solicitudCiudadanoRequest = new SolicitudCiudadanoRequest();
    solicitudCiudadanoRequest.setTipoDocCiudadano(informacionUsuario.getTipoDocUsuario());
    solicitudCiudadanoRequest.setNumeroDocCiudadano(informacionUsuario.getNumDocUsuario());

    PersonaCiudadanoEntity personaCiudadano =
        solicitudCiudadanoService.getPersonaEntity(solicitudCiudadanoRequest);

    if (personaCiudadano != null) {
      String descripcion = ConstantesPmvc.PMVC_MJS_LOG_USR_CONSULTA;
      descripcion = descripcion.replace("{0}", filtroTramites.getIdSolicitud() !=null ? filtroTramites.getIdSolicitud().toString().trim() : "null" );
      descripcion = descripcion.replace("{1}", filtroTramites.getPlaca() !=null ? filtroTramites.getPlaca(): "");
      descripcion = descripcion.replace("{2}", filtroTramites.getTipoProceso().toString());

      trazabilidadService.insertarTrazaUsuario(
          ConstantesPmvc.FUNC_VER_SOL_MODERNIZACION,
          ConstantesPmvc.PMVC_MJS_LOG_USR_CONSULTA,
          descripcion, CodigoRespuestaEnum.EXITOSO);

      return tramiteCiudadanoService.obtenerSolicitudesModernizacion(
          personaCiudadano.getId(), filtroTramites);
    }

    return new ArrayList<>();
  }
}
