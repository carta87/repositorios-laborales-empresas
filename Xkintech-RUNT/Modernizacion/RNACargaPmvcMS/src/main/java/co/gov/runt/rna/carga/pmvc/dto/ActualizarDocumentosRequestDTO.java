package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO que contiene los atributos requeridos para el manejo de documentos
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class ActualizarDocumentosRequestDTO {
    private Long idSolicitud;
    private String estadoAnterior;
    private List<ArchivoAdjuntoDTO> listaAnexos;
}
