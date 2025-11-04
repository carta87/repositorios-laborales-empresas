package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.dto.CrearSolicitudINVCIn;
import co.gov.runt.rna.carga.validador.service.IValidacionAutomotorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/** Controlador de validaciones de Automotor */
@RestController
@RequestMapping("validacionAutomotor")
@RequiredArgsConstructor
public class ValidacionAutomotorController {

  private final IValidacionAutomotorService iValidacionAutomotorService;

  /**
   * Metodo para consultar la informacion del vehiculo mediante la placa.
   *
   * @param crearSolicitudINVCIn
   * @return
   */
  @PostMapping(path = "/validarDatosSolicitud", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarDatosSolicitudInvc(CrearSolicitudINVCIn crearSolicitudINVCIn) {
    return iValidacionAutomotorService.validarDatosSolicitud(crearSolicitudINVCIn);
  }
}
