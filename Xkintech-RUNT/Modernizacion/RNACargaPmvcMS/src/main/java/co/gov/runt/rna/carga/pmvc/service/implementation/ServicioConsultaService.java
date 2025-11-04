package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.ArchivosSolicitudReconEconoEntity;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.service.IServicioConsultaService;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ArchivosSolicitudReconEconoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que implementa las funcionalidades de la interfaz IServicioConsultaService
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServicioConsultaService implements IServicioConsultaService {

    private final ArchivosSolicitudReconEconoRepository archivosSolicitudReconEconoRepository;

    @Override
    public List<DatosArchivoReconoEconoDTO> consultarArchivosReconocimiento(Long idSolicitud) {
        List<ArchivosSolicitudReconEconoEntity> listaArchivosAux = archivosSolicitudReconEconoRepository.findByIdSolicitudReconocimiento(idSolicitud);
        List<DatosArchivoReconoEconoDTO> listDocumentos = new ArrayList<>();
        DatosArchivoReconoEconoDTO datosAuxiliar = new DatosArchivoReconoEconoDTO();

        for (ArchivosSolicitudReconEconoEntity archivo: listaArchivosAux){
            datosAuxiliar.setId(archivo.getIdArchivoSolRecno());
            datosAuxiliar.setNombreArchivo(archivo.getNombreArchivoSolRecno());
            datosAuxiliar.setExtensionArchivo(archivo.getExtensionArchivoSolRecno());
            datosAuxiliar.setPathArchivo(archivo.getPathArchivoSolRecno());
            datosAuxiliar.setIdAnexo(archivo.getIdTipoAnexoSolRecno());
            datosAuxiliar.setSubTipoProceso(archivo.getIdSubProcesArchivoSolRecno());
            listDocumentos.add(datosAuxiliar);
        }
        return listDocumentos;
    }
}
