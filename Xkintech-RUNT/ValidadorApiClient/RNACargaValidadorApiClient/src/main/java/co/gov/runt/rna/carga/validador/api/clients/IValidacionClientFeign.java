package co.gov.runt.rna.carga.validador.api.clients;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.api.configuration.FeignClientConfig;
import feign.FeignException;
import java.net.URI;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/** Interfaz de comunicacion con microservicio de validacion */
@FeignClient(
    name = "RNACargaValidadorMS", // Nombre del microservicio
    url = "http://127.0.0.1", // URL del microservicio
    configuration = FeignClientConfig.class)
public interface IValidacionClientFeign {

  /**
   * Método de acceso a cada uno de los metodos de validacion de acuerdo a URL parametrizada
   *
   * @param uri parametrizada en base de datos de acuerdo a la validacion requerida
   * @return Respuesta de validaciones ejecutadas
   * @throws FeignException Información en caso de error
   */
  @GetMapping
  MensajeCargaOUT validacionAutomatica(URI uri) throws FeignException;

  /**
   * Metodo de acceso a cada uno de los metodos POST de validacion de acuerdo a URL parametrizada
   *
   * @param uri parametrizada en base de datos de acuerdo a la validacion requerida
   * @param parametros parametros requeridos por el endpoint
   * @return Respuesta de validaciones ejecutadas
   */
  @PostMapping
  MensajeCargaOUT validacionAutomaticaPost(URI uri, Object parametros);
}
