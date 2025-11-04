package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCIn;
import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCOut;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.service.ISolicitudModernizacionService;
import co.gov.runt.rna.carga.utilidades.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudPmvcService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.List;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Clase encargada de exponer servicios generales de solicitudes para modernizacion.
 *
 * @author Carlos tafur
 */
@RestController
@RequestMapping("/solicitud")
@RequiredArgsConstructor
public class SolicitudModernizacionController {

  private final ISolicitudPmvcService iSolicitudPmvcService;
  private final ISolicitudModernizacionService iSolicitudModernizacionService;

  /** Servicio para consultar los estados que ha tenido una solicitud. */
  @GetMapping(path = "/consulta/logProceso/{idSolicitudPMVC}", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<LogProcesoDTO> obtenerHistorialSolicitud(
      @PathVariable("idSolicitudPMVC") Long idSolicitudPMVC) throws ElementoNoEncontradoException {
    return iSolicitudModernizacionService.obtenerHistorialSolicitud(idSolicitudPMVC);
  }

  /**
   * Servicio para consultar las solicitudes por placa, códigos estado y Tipos Proceso
   *
   * @param consultaSolicitudPMVCIn datos de consulta
   * @return lista de consulta
   */
  @PostMapping(
      path = "/consulta/obtenerSolicitudPorPLacaEstadosTipoProceso",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public List<SolicitudPMVCOut> obtenerSolicitudPorPLacaEstadosTipoProceso(
      @RequestBody ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn) {
    return iSolicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(
        consultaSolicitudPMVCIn);
  }

  /**
   * CUR0564-Crear solicitud PMVC. Permite crear una solicitud para el Programa de Modernización de Vehículos de Carga (PMVC).
   *
   * @param crearSolicitudPMVCIn datos solicitud
   * @return CrearSolicitudPMVCOut dto con mensaje del registro
   */
  @PostMapping(
          path = "/registrar/crearSolicitudPMVC",
          produces = MediaType.APPLICATION_JSON_VALUE)
  public CrearSolicitudPMVCOut crearSolicitudPMVC(@RequestBody CrearSolicitudPMVCIn crearSolicitudPMVCIn) throws ErrorGeneralException {
    return iSolicitudModernizacionService.crearSolicitudPMVC(crearSolicitudPMVCIn);
  }
}
