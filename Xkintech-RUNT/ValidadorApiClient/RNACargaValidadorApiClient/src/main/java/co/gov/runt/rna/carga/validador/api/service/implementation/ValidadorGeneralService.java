package co.gov.runt.rna.carga.validador.api.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.CoordinarValidacionEntity;
import co.gov.runt.rna.carga.validador.api.clients.IValidacionClientFeign;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.rna.carga.validador.api.jpa.repository.CoordinarValidacionRepository;
import co.gov.runt.rna.carga.validador.api.service.IValidadorGeneralService;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Implementacion de los metodos para procesar las validaciones automaticas y regresar el estado de
 * cada una
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidadorGeneralService implements IValidadorGeneralService {

  private final CoordinarValidacionRepository coordinarValidacionRepository;
  private final IValidacionClientFeign validacionClientFeign;

  @Override
  public List<RespuestaValidacion> procesarValidacionesGenerales(
      Map<String, Object> parametros, Integer coordinar) {
    log.info("Procesar validaciones transversales.");
    List<RespuestaValidacion> listaValidaciones = new ArrayList<>();
    List<CoordinarValidacionEntity> listaValidacionesAuto =
        coordinarValidacionRepository.consultarValidacionesAutomaticas(coordinar);
    // Llama a asingValidaciones y obtén el resultado del CompletableFuture
    CompletableFuture<List<RespuestaValidacion>> futureResult =
        asingValidaciones(parametros, listaValidacionesAuto, listaValidaciones);
    try {
      // Espera hasta que el CompletableFuture se complete y obtén el resultado
      listaValidaciones = futureResult.get();
    } catch (InterruptedException | ExecutionException e) {
      // Maneja cualquier excepción que pueda ocurrir al obtener el resultado del CompletableFuture
      log.error(
          "Error al obtener el resultado de las validaciones asincrónicas: {}", e.getMessage());
      // Puedes devolver una lista vacía o lanzar una excepción según el caso
      // Aquí devuelvo una lista vacía
      listaValidaciones = new ArrayList<>();
    }
    return listaValidaciones;
  }

  @Async("asyncExecutor")
  public CompletableFuture<List<RespuestaValidacion>> asingValidaciones(
      Map<String, Object> parametros,
      List<CoordinarValidacionEntity> listaValidacionesAuto,
      List<RespuestaValidacion> listaValidaciones) {
    for (CoordinarValidacionEntity validacion : listaValidacionesAuto) {
      log.info(
          "Validacion: {} Tiempo:{}", validacion.getValidacionId(), System.currentTimeMillis());
      String ruta = validacion.getValidacionId().getUrl();
      for (Map.Entry<String, Object> entry : parametros.entrySet()) {
        ruta = ruta.replace("{" + entry.getKey() + "}", String.valueOf(entry.getValue()));
        ruta =
            ruta.replace(
                "http://rnacargavalidadorms-service.carga.svc.cluster.local:8080",
                "http://localhost:8081");
      }
      RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
      respuestaValidacion.setIdValidacion(validacion.getId());
      URI urlServicio = URI.create(ruta);
      respuestaValidacion.setRespuestaValidacionApiCLient(
          validacionClientFeign.validacionAutomatica(urlServicio));
      listaValidaciones.add(respuestaValidacion);
      log.info(
          "Fin validacion: {} Tiempo:{}", validacion.getValidacionId(), System.currentTimeMillis());
    }
    return CompletableFuture.completedFuture(listaValidaciones);
  }

  @Override
  public List<RespuestaValidacion> procesarValidacionesGeneralesPost(
      Map<String, Object> parametros, Integer coordinar) {

    log.info("Procesar validaciones transversales post.");
    List<RespuestaValidacion> listaValidaciones = new ArrayList<>();
    List<CoordinarValidacionEntity> listaValidacionesAuto =
        coordinarValidacionRepository.consultarValidacionesAutomaticas(coordinar);
    for (CoordinarValidacionEntity validacion : listaValidacionesAuto) {
      log.info(
          "Validacion: {}Tiempo:{}",
          new Object[] {validacion.getValidacionId(), System.currentTimeMillis()});
      String ruta = validacion.getValidacionId().getUrl();
      Object request = parametros.get(validacion.getValidacionId().getNombre().trim());

      RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
      respuestaValidacion.setIdValidacion(validacion.getId());
      URI urlServicio = URI.create(ruta);
      respuestaValidacion.setRespuestaValidacionApiCLient(
          validacionClientFeign.validacionAutomaticaPost(urlServicio, request));
      listaValidaciones.add(respuestaValidacion);
      log.info(
          "Fin validacion: {}Tiempo:{}",
          new Object[] {validacion.getValidacionId(), System.currentTimeMillis()});
    }
    return listaValidaciones;
  }
}
