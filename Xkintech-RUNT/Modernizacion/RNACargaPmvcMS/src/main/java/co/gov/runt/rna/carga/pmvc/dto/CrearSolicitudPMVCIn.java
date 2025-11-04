package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.utilidades.dto.DatosArchivosPMVC;
import co.gov.runt.rna.carga.utilidades.dto.DatosVehiculoSolPMVC;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * DTO que contiene los atributos requeridos para registrar solicitud pmvc
 *
 * @author Kevin Hernandez
 */
@Data
@NoArgsConstructor
public class CrearSolicitudPMVCIn {
    private Long solicitudId;
    private List<DatosVehiculoSolPMVC> datosVehiculo;
    private List<DatosArchivosPMVC> archivosAdjuntos;
}
