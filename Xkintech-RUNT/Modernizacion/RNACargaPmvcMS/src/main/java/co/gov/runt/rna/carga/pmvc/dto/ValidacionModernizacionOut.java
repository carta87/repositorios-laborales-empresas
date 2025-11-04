package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import lombok.Data;

/**
 * DTO que contiene los atributos requerido para responder la validacion de modernizacion.
 *
 * @author Cindy Hernandez
 */
@Data
public class ValidacionModernizacionOut extends MensajeCargaOUT {

  private String nota;
  private boolean leasing;
  private InfoSolicitudModernizacionDTO infoSolicitudModernizacion;
  private boolean alerta;
  private String validacionIvaCrei;
}
