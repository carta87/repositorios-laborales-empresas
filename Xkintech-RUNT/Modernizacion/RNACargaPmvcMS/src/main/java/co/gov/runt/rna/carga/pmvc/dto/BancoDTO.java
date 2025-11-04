package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de bancos.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class BancoDTO {

    private Integer idBanco;
    private String detalleBanco;
    private String estadoBanco;
}
