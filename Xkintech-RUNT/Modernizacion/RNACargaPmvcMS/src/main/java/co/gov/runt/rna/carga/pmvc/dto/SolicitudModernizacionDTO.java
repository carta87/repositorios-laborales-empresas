package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.pmvc.library.dto.SubTipoProcesoDTO;
import co.gov.runt.rnf.captcha.dto.SimpleCaptchaInDto;
import lombok.Data;

/**
 * DTO que contiene los atributos requeridos para la realizacion de una solicitud de modernizacion
 *
 * @author Cindy Hernandez
 */
@Data
public class SolicitudModernizacionDTO {

  private SubTipoProcesoDTO tpostulacion;
  private String placa;
  private SimpleCaptchaInDto captcha;
  private boolean terminos;
  private boolean tecnologiasLimpias;

  private boolean leasing;
  private String tdoc;
  private String ndoc;
  private Long id;
}
