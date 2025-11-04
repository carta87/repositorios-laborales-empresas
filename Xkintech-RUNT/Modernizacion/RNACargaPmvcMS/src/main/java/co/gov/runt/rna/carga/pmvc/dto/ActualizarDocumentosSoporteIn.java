package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO con los datos de entrada para actualizar los documentos de soporte.
 *
 * @author Samule giraldo
 */
@Getter
@Setter
public class ActualizarDocumentosSoporteIn {
    List<ArchivoAdjuntoDTO> listaAnexos;
    Long idSolicitud;
    String estadoAnterior;
}
