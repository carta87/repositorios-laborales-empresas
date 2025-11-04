package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.pmvc.dto.ComConstanteDTO;
import co.gov.runt.rna.carga.pmvc.jpa.repository.ConstantesRepository;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.pmvc.library.mapper.SubTipoProcesoMapper;
import co.gov.runt.rna.carga.pmvc.mapper.ComConstantesMapper;
import co.gov.runt.rna.carga.pmvc.service.IParametrosModernizacionService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.TipoDocumentoDTO;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SubTipoProcesoRepository;
import co.gov.runt.rna.carga.utilidades.service.ITipoDocumentoService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz IParametrosService.
 *
 * @author Cindy Hernandez
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParametrosModernizacionService implements IParametrosModernizacionService {

  private final ComConstantesMapper comConstantesMapper;
  private final SubTipoProcesoMapper subTipoProcesoMapper;
  private final ConstantesRepository constantesRepository;
  private final ITipoDocumentoService iTipoDocumentoService;
  private final SubTipoProcesoRepository subTipoProcesoRepository;

  @Override
  public List<SubTipoProcesoDTO> consultarListaSubtipoProcesosModernizacion() {
    //obtener todos los subprocesos de carga/modernizacion
    List<SubTipoProcesoDTO> listaSubProcesos =
        subTipoProcesoMapper.mapToDto(
            subTipoProcesoRepository.findByTipoProcesoActivos(
                ConstantesPmvc.MODERNIZACION_VEH_CARGA));
    if (listaSubProcesos != null && !listaSubProcesos.isEmpty()) {
      return listaSubProcesos;
    }
    return Collections.emptyList();
  }

  @Override
  public ComConstanteDTO consultarTerminosModernizacion() throws ElementoNoEncontradoException {
    // obtener el contenido de la constante "Terminos" de modernizacion
    return constantesRepository
        .findByIdNombreAndIdGrupo(
            ConstantesPmvc.CONSTANTE_PMVC_INFO_TERMINOS_Y_CONDICIONES_HTML,
            ConstantesPmvc.SERVICIO_CIUDADANO)
        .map(comConstantesMapper::mapToDto)
        .orElseThrow(() -> new ElementoNoEncontradoException("No se encontró la constante {}"));
  }

  @Override
  public List<TipoDocumentoDTO> consultarTiposDocumentosTramite() {
    return iTipoDocumentoService.consultarTiposDocumentoValidos();
  }

  @Override
  public List<TipoDocumentoDTO> consultarTiposDocumentosPersonaJuridica() {
    return iTipoDocumentoService.consultarTiposDocumentoPersonaJuridica();
  }
}
