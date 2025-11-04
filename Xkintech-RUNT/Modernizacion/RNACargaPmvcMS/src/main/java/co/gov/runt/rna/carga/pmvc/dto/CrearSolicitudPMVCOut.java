package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para respuesta al registrar solicitud pmvc
 *
 * @author Kevin Hernandez
 */
@Setter
@Getter
@NoArgsConstructor
public class CrearSolicitudPMVCOut extends MensajeCargaOUT {
    public CrearSolicitudPMVCOut(boolean exitoso, String mensaje) {
        super(exitoso, mensaje);
    }

    private Long idSolicitudPMVC;
}
