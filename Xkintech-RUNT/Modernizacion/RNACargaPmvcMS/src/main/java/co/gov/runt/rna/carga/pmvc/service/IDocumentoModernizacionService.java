package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.library.dto.PathDTO;
import co.gov.runt.utilidades.exception.ErrorGeneralException;

/**
 * interfaz que permite gestionar los metodos de descarga de documentos
 *
 * @author Carlos Tafur
 */
public interface IDocumentoModernizacionService {

    /**
     * Metodo para generar certificado en PDF.
     *
     * @param idReporte identificador reporte.
     * @param idEtapa identificador etapa.
     * @param numeroCertificado numero certificado.
     * @param solicitud identificador de solicitud
     * @param nombreArchivo nombre de archivo.
     * @return DocumentosIn.
     */
    byte[] generarCertificado(
            String idReporte,
            String idEtapa,
            String numeroCertificado,
            String solicitud,
            String nombreArchivo)
            throws ErrorGeneralException;

    /**
     * Metodo para consultar documentos segun etapa de proceso.
     *
     * @param solicitud identificador de la solicitud.
     * @return Objecto con la validacion
     */
    MensajeCargaOUT consultarDocumentos(Long solicitud);

    /**
     * Metodo para obtener documento por path
     *
     * @param pathDTO objeto Path
     * @return bytes del archivo
     */
    byte[] descargaDocGeneradoPost(PathDTO pathDTO);
}
