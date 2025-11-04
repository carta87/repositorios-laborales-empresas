package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO con los datos de salida de la informacion del propietario
 *
 * @author samuel giraldo
 */
@Getter
@Setter
public class InfoPropietarioOut {
    private Long idPersona;
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombre;
    private String email;
    private List<PropietarioDTO> listaLocatarios;
}
