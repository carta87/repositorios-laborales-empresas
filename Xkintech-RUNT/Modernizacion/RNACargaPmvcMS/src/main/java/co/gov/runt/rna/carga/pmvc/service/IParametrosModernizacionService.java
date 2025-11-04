package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.dto.ComConstanteDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rna.carga.utilidades.dto.TipoDocumentoDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.util.List;

/**
 * Interfaz con los metodos generales del proceso para modernizacion.
 *
 * @author Cindy Hernández
 */
public interface IParametrosModernizacionService {

  /**
   * Logica de negocio para obtener todos los subprocesos de carga/modernizacion
   *
   * @return lista de objetos con los subprocesos de modernización
   */
  List<SubTipoProcesoDTO> consultarListaSubtipoProcesosModernizacion();

  /**
   * Logica de negocio para obtener el contenido de la constante "Terminos" de modernizacion
   *
   * @return ComConstanteDTO objeto con el contenido de la constante Nombre, Valor ETC
   */
  ComConstanteDTO consultarTerminosModernizacion() throws ElementoNoEncontradoException;

  /**
   * Método encargado de obtener todos los tipos de documento
   *
   * @return List<TipoIdentEntity>
   */
  List<TipoDocumentoDTO> consultarTiposDocumentosTramite();

  /**
   * Método encargado de obtener todos los tipos de documento de persona juridica.
   *
   * @return List<TipoIdentEntity>
   */
  List<TipoDocumentoDTO> consultarTiposDocumentosPersonaJuridica();
}
