package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de tipos cuenta.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class TipoCuentaDTO {

    private Integer idCuenta;
    private String detalleCuenta;
    private String estadoCuenta;
}
