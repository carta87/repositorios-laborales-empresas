package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos de la solicitud de modernizacion
 *
 * @author Cindy Hernandez
 */
@Getter
@Setter
@Builder
public class InfoSolicitudModernizacionDTO {

  private Long id;
  private String placa;

  private SubTipoProcesoDTO tipoModernizacion;
  private String tipoPersona;
  private String tipoDocumento;
  private String numeroDocumento;
  private String nombres;
  private String departamento;
  private String municipio;
  private String direccion;
  private String tel;
  private String cel;
  private String email;
  private String nombreEstadoAnterior;
  private Long valorModernizacion;
  private boolean tecnologiaLimpia;
  private InformacionAutomotorDTO automotor;

  private List<ArchivoAdjuntoDTO> listaAnexos;
  private List<ArchivoAdjuntoDTO> listaAnexosNuevos;

  private boolean requiereFecha;
  private String fechaHechos;

  private boolean esModificacion;
}
