package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.service.ICreiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Clase donde se implementan servicios REST para la gestión de servicios crei
 *
 * @author Carlos Tafur
 */
@RestController
@RequestMapping("serviciosCREI")
@RequiredArgsConstructor
public class ServiciosCreiController {

    private final ICreiService iCreiService;

    /**
     * Metodo de validacion de la fecha de inicio de vigencia de IVA CREI.
     *
     * @return resultado de la validacion.
     */
    @GetMapping(path = "validarFechaCrei", produces = MediaType.APPLICATION_JSON_VALUE)
    public boolean validarFechaActivacionCrei() {
        return iCreiService.validarFechaActivacionCrei();
    }

    /**
     * Metodo para aceptar el beneficio de iva crei
     * @param idSolicitudCiudadano id solicitud
     * @param tipoModernCodigo tipo de modernizacion
     *
     * @return retorna un objeto json
     */
    @PostMapping(path = "/aceptarIvaCreiOk", produces = MediaType.APPLICATION_JSON_VALUE)
    public ValidacionModernizacionOut aceptarIvaCreiOk(@RequestParam("idSolicitudCiudadano") Long idSolicitudCiudadano, @RequestParam("tipoModernCod") String tipoModernCodigo) {
        return iCreiService.rtaIvaCrei(idSolicitudCiudadano, true, tipoModernCodigo);
    }

    /**
     * Metodo que permite continuar con el proceso de Solicitud de Modernizacion
     * cuando el usuario no puede acceder al beneficio IVA CREI
     *
     * @param idSolicitudCiudadano id solicitud
     * @param tipoModernCodigo tipo de modernizacion
     * @return resultado de la validacion.
     */
    @PostMapping(path = "/aceptarIvaCreiError", produces = MediaType.APPLICATION_JSON_VALUE)
    public ValidacionModernizacionOut aceptarIvaCreiError(@RequestParam("idSolicitudCiudadano") Long idSolicitudCiudadano, @RequestParam("tipoModernCod") String tipoModernCodigo) {
        return iCreiService.rtaIvaCrei(idSolicitudCiudadano, false, tipoModernCodigo);
    }

    /**
     * Metodo para Desistir la solicitud cuado se cancela
     * el formulario modal de IVA CREI error
     *
     * @param idSolicitudCiudadano id solicitud
     * @return retorna un objeto JSON
     */
    @PostMapping(path = "/cancelarIvaCreiError", produces = MediaType.APPLICATION_JSON_VALUE)
    public ValidacionModernizacionOut cancelarIvaCreiError(@RequestParam("idSolicitudCiudadano") Long idSolicitudCiudadano) {
        return iCreiService.cancelarIvaCreiError(idSolicitudCiudadano);
    }
}
