package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO que contiene los atributos requeridos para el manejo de tipos de documento.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class TipoDocumentoOutDTO {

    private Integer idAnexo;
    private Integer cantidadAnexo;
    private List<ArchivoAdjuntoDTO> listDocumento;
}
