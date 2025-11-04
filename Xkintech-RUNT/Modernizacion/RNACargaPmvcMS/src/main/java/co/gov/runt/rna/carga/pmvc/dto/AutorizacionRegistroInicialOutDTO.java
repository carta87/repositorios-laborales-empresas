package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.automotor.dto.api.EquivalenciaConfiguracion;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO de salida par la solicitud de registro inicial.
 *
 * @author Samule giraldo
 */
@Getter
@Setter
public class AutorizacionRegistroInicialOutDTO {

    private List<EquivalenciaConfiguracion> listaConfiguracion;
    private boolean equivalencias;
    private Long idSolicitud;
}
