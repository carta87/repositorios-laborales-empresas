package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.library.dto.PathDTO;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.IDocumentoModernizacionService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;

/**
 * Clase encargada de exponer servicios generales de documentos para normalizacion.
 *
 * @author David Pinillos
 */
@Slf4j
@RestController
@RequestMapping("/solicitudDocumentos")
@RequiredArgsConstructor
public class DocumentoPmvcController {

  private final IDocumentoModernizacionService iDocumentoModernizacionService;

  /**
   * Metodo para informar informacion del servicio.
   *
   * @return Valor 1.0.0
   */
  @GetMapping(path = "info")
  public ResponseEntity<String> infoService() {
    return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body("1.0.0");
  }

  /**
   * Servicio para descargar documentos
   *
   * @param servletResponse servletResponse
   * @param pathDTO info de path del payload
   * @return lista de tipos de modernizacion
   */
  @PostMapping(path = "/descargaDocumento", produces = MediaType.APPLICATION_PDF_VALUE)
  public byte[] descargaDocGeneradoPost(
      HttpServletResponse servletResponse, @RequestBody PathDTO pathDTO) {
    servletResponse.addHeader("Access-Control-Expose-Headers", "Content-Disposition");
    return iDocumentoModernizacionService.descargaDocGeneradoPost(pathDTO);
  }

  /**
   * Servicio para consultar documentos segun etapa de proceso.
   *
   * @param solicitud identificador de la solicitud.
   * @return Objecto con la validacion
   */
  @GetMapping(path = "consultaDocumento", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarDocumentos(@RequestParam("solicitud") Long solicitud) {
    return iDocumentoModernizacionService.consultarDocumentos(solicitud);
  }

  /**
   * Servicio para generar certificado segun etapa de proceso.
   *
   * @param servletResponse servletResponse
   * @param idReporte identificador de reporte
   * @param idEtapa identificador etapa
   * @param numeroCertificado numero de cerftificado
   * @param solicitud identificador de la solicitud
   * @return byte de acrchivo
   */
  @GetMapping(
      value = "descargarCertificadoBackend/{idReporte}/{idEtapa}/{numeroCertificado}/{solicitud}",
      produces = MediaType.APPLICATION_PDF_VALUE)
  public byte[] generarCertificado(
      HttpServletResponse servletResponse,
      @PathVariable("idReporte") String idReporte,
      @PathVariable("idEtapa") String idEtapa,
      @PathVariable("numeroCertificado") String numeroCertificado,
      @PathVariable("solicitud") String solicitud)
      throws ErrorGeneralException {
    String nombreArchivo;
    if (numeroCertificado == null) {
      nombreArchivo = solicitud;
      servletResponse.addHeader(
          ConstantesPMVCLibrary.ENCABEZADO_PDF, ConstantesPMVCLibrary.PROP_FILE_NAME + solicitud + ".pdf");
    } else {
      nombreArchivo = numeroCertificado;
      servletResponse.addHeader(
              ConstantesPMVCLibrary.ENCABEZADO_PDF,
              ConstantesPMVCLibrary.PROP_FILE_NAME + numeroCertificado + ".pdf");
    }
    return iDocumentoModernizacionService.generarCertificado(
        idReporte, idEtapa, numeroCertificado, solicitud, nombreArchivo);
  }
}
