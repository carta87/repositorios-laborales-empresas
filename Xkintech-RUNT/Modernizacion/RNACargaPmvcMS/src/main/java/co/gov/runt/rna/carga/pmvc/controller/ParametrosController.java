package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.service.IParametrosModernizacionService;
import java.util.List;
import co.gov.runt.rna.carga.utilidades.dto.TipoDocumentoDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase encargada de exponer servicios generales del proceso de modernizacion.
 *
 * @author Cindy Hernandez
 */
@RestController
@RequestMapping("/serviciosParametros")
@RequiredArgsConstructor
public class ParametrosController {

  private final IParametrosModernizacionService iParametrosModernizacionService;

  /**
   * Servicio obtiene la lista de subprocesos de tipo modernizacion
   *
   * @return lista de subprocesos de tipo modernizacion
   */
  @GetMapping(path = "/subprocesos/modernizacion", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<SubTipoProcesoDTO> consultarListaSubtipoProcesosModernizacion() {
    return iParametrosModernizacionService.consultarListaSubtipoProcesosModernizacion();
  }

  /**
   * Servicio obtiene el termino para modernizacion.
   *
   * @return valor
   */
  @GetMapping("/terminos/modernizacion")
  public String getTerminosCondicionesModernizacion() throws ElementoNoEncontradoException {
    return iParametrosModernizacionService.consultarTerminosModernizacion().getValor();
  }

  /**
   * Servicio consulta el listado de tipos de documentos de persona para
   * tramites
   *
   * @return List<TipoDocumento>
   */
  @GetMapping(path = "/tiposDocumentos/tramite", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<TipoDocumentoDTO> consultarTiposDocumentosTramite() {
    return iParametrosModernizacionService.consultarTiposDocumentosTramite();
  }

  /**
   * Permite consultar el listado de tipos de documentos de persona juridica para
   * tramites
   *
   * @return List<TipoDocumento>
   */
  @GetMapping(path = "/tiposDocumentos/juridica", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<TipoDocumentoDTO> consultarTiposDocumentosPersonaJuridica() {
    return iParametrosModernizacionService.consultarTiposDocumentosPersonaJuridica();
  }
}
