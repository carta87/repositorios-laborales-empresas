package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import java.util.List;

/**
 * Interfaz con los metodos generales de servicios de consulta
 *
 * @author Carlos Tafur
 */
public interface IServicioConsultaService {
    List<DatosArchivoReconoEconoDTO> consultarArchivosReconocimiento(Long idSolicitud);
}
