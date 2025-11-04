package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO con los datos de informacion de propietario/locatario de una solicitud.
 *
 * @author samuel giraldo
 */
@Getter
@Setter
public class InfoPropietarioIn {
    private String placa;
    private String tipoDocumento;
    private String numeroDocumento;
}
