package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.automotor.dto.api.EquivalenciaConfiguracion;
import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO con la información de la solicitud de registro inicial.
 *
 * @author Samule giraldo
 */
@Getter
@Setter
public class AutorizacionRegistroInicialDTO {

    /**
     * Identificador de la solicitud del ciudadano
     */
    private Long solicitud;
    /**
     * Identificador de la modernizacion
     */
    private Long modernizacion;
    /**
     * Vehiculo nuevo
     */
    private InformacionAutomotorDTO informacionAutomotor;
    /**
     * Lista de propietarios
     */
    private List<PropietarioDTO> listaPropietarios;
    private List<PropietarioDTO> listaLocatarios;
    /**
     * *
     * Lista vehiculos a reponer
     */
    private List<InformacionAutomotorDTO> listaVehiculos;
    /**
     * listado de anexos
     */
    private List<ArchivoAdjuntoDTO> listaAnexos;
    /**
     * Configuacion seleccionada
     */
    private EquivalenciaConfiguracion equivalenciaConfiguracion;

    private String tipoPropiedad;
    /**
     * Confirmacion
     */
    private boolean reenvio;

    private boolean fthManual;

    private String tecnologiasLimpias;
}
