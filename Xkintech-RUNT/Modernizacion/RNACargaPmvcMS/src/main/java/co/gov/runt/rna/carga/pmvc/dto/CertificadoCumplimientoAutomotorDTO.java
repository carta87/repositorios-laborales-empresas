package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de Certificado de Cumplimiento del
 * Automotor.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class CertificadoCumplimientoAutomotorDTO {

  private Long id;
  private Long vehAutomotor;
  private String placa;
  private Long capacidadCargaRNA;
  private Long capacidadCargaMT;
  private Long pesoBrutoVehicularRNA;
  private Long pesoBrutoAutorizado;
  private String cedeDerechos;
  private String transferencia;
}
