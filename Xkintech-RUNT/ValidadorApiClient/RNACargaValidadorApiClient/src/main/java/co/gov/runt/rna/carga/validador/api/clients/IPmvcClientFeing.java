package co.gov.runt.rna.carga.validador.api.clients;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.api.configuration.FeignClientConfig;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import java.net.URI;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Interface de comunicacion con microservicio de validacion
 *
 * @author Carlos Tafur
 */
@FeignClient(
    name = "RNACargaValidadorMS", // Nombre del microservicio
    url = "http://localhost:8080/RNACargaValidadorMS/", // URL del microservicio
    configuration = FeignClientConfig.class)
public interface IPmvcClientFeing {

  /**
   * Metodo para consultar el número de solicitudes de postulación. por placa y códigos estado
   *
   * @param uri uri
   * @param consultaSolicitudPMVCIn Información para validar *
   * @return SolicitudPMVCOut Información solicitud PMVC
   */
  @PostMapping
  SolicitudPMVCOut validarPostulacionActiva(
      URI uri, @RequestBody ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn);

  /**
   * Validar vigencia RTM para PMVC.
   *
   * @param uri uri
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  @GetMapping
  MensajeCargaOUT validarVigenciaRTM(
      URI uri,
      @RequestParam("tipoModernizacionCodigo") String tipoModernizacionCodigo,
      @RequestParam("nroPlaca") String nroPlaca);

  /**
   * Validar vigencia RTM para PMVC.
   *
   * @param uri uri
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  @GetMapping
  MensajeCargaOUT validarVigenciaSOAT(
      URI uri,
      @RequestParam("tipoModernizacionCodigo") String tipoModernizacionCodigo,
      @RequestParam("nroPlaca") String nroPlaca);

  /**
   * Validar vigencia RTM para PMVC.
   *
   * @param uri uri
   * @param idSolicitud id solicitud
   * @return Objecto de validacion.
   */
  @GetMapping
  MensajeCargaOUT validaPersonaDian(URI uri, @RequestParam("idSolicitud") Long idSolicitud);
}
