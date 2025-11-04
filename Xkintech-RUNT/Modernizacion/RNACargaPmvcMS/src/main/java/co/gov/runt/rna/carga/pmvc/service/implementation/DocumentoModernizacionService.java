package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.library.dto.PathDTO;
import co.gov.runt.rna.carga.pmvc.library.enums.EtapasProcesoEnum;
import co.gov.runt.rna.carga.pmvc.library.service.IGeneralCertificadoReporteService;
import co.gov.runt.rna.carga.pmvc.service.IDocumentoModernizacionService;
import co.gov.runt.rna.carga.utilidades.dto.DatosLogCertificadoOutDTO;
import co.gov.runt.rna.carga.utilidades.service.IDocumentosEtapaProcesoService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.exception.WebApplicationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Clase que implementa las funcionalidades de la interfaz IDocumentoModernizacionService.
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentoModernizacionService implements IDocumentoModernizacionService {

    private final IDocumentosEtapaProcesoService iDocumentosEtapaProcesoService;
    private final IGeneralCertificadoReporteService iGeneralCertificadoReporteService;

    @Override
    public byte[] descargaDocGeneradoPost(PathDTO pathDTO) {

        log.info(">>>> PATH - descargaDocGeneradoPost: " + pathDTO.getPayload());

        String path = pathDTO.getPayload();
        File archivo = new File(path);

        if (!archivo.exists()) {
            log.error(">>>> Archivo no existe en path: " + pathDTO.getPayload());
            return new byte[0];
        }
        try {
            log.info(">>>> Absolute path " + archivo.getAbsolutePath());
            return FileCopyUtils.copyToByteArray(archivo);
        } catch (IOException e) {
            log.error("Error al leer el archivo: " + e.getMessage());
            throw new WebApplicationException(
                    "Error al leer el archivo", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public byte[] generarCertificado(
            String idReporte,
            String idEtapa,
            String numeroCertificado,
            String solicitud,
            String nombreArchivo)
            throws ErrorGeneralException {
       return iGeneralCertificadoReporteService.generarCertificado(idReporte, idEtapa, numeroCertificado, solicitud, nombreArchivo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public MensajeCargaOUT consultarDocumentos(Long solicitud) {
        MensajeCargaOUT salida = iDocumentosEtapaProcesoService.consultarDocumentos(solicitud);
        List<DatosLogCertificadoOutDTO> lista = (List<DatosLogCertificadoOutDTO>) salida.getContenido();
        if (!Objects.isNull(salida.getContenido()) && !lista.isEmpty()) {
            lista.forEach(
                datos -> {
                    if (EtapasProcesoEnum.CER_AUTREGINI.name().equals(datos.getIdEtapa())) {
                        datos.setNumeroCertificado(Long.toString(solicitud));
                    }
                });
        }
        return salida;
    }
}
