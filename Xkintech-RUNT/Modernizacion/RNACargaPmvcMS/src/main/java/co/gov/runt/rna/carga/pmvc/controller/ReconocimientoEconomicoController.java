package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.DatosSolicitudReconoEconoDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.InformacionBancariaDTO;
import co.gov.runt.rna.carga.pmvc.service.IReconocimientoEconoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador que expone los servicios para el reconocimiento economico
 *
 * @author David Pinillos
 */
@RestController
@RequestMapping("/auth/reconoEcono")
@RequiredArgsConstructor
public class ReconocimientoEconomicoController {

  private final IReconocimientoEconoService iReconocimientoEconoService;

  /**
   * Servicio para registrar solicitud de reconocimiento economico
   *
   * @param datosSolicitudReconoEconoDTO DTO datos solicitud.
   * @return Objecto de validacion.
   */
  @PostMapping(path = "/registrar", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT registrarReconomientoEcono(@RequestBody
      DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO) {
    return iReconocimientoEconoService.registrarReconomientoEcono(datosSolicitudReconoEconoDTO);
  }

  /**
   * CUR01134 Servicio para consultar adjuntos de una solicitud.
   *
   * @param solicitud identificador de la solicitud.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/anexos/{solicitud}", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarAdjuntosSolicitud(@PathVariable("solicitud") Long solicitud) {
    return iReconocimientoEconoService.consultarAdjuntosSolicitud(solicitud);
  }

  /**
   * CUR01134 - Servicio para consulta reconocimientos económicos.
   *
   * @param idSolicitud identificador de solicitud.
   * @return lista de informacion bancaria.
   */
  @GetMapping(path = "consultar/{solicitud}", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<InformacionBancariaDTO> consultarReconoEcono(@PathVariable("solicitud") Long idSolicitud) {
    return  iReconocimientoEconoService.consultarReconoEcono(idSolicitud);
  }

  /**
   * CUR01134 - Servicio para consulta para consultar tipo de cancelacion.
   *
   * @param solicitud identificador de solicitud.
   * @return  Objecto de validacion.
   */
  @GetMapping(path = "/tipoCancelacion/{solicitud}", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTipoCancelacion(@PathVariable("solicitud") Long solicitud) {
    return iReconocimientoEconoService.validarTipoCancelacion(solicitud);
  }

  /**
   * CUR01134 - Servicio para consulta para actualizar reconocimiento economico.
   *
   * @param datosSolicitudReconoEconoDTO datos de reconocimiento.
   * @return Objecto de validacion.
   */
  @PostMapping(path = "/actualizar", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT actualizarReconomientoEcono(@RequestBody DatosSolicitudReconoEconoDTO datosSolicitudReconoEconoDTO) {
    return iReconocimientoEconoService.actualizarReconomientoEcono(datosSolicitudReconoEconoDTO);
  }
}
