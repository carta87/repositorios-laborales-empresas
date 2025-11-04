package co.gov.runt.rna.carga.validador.api.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para SolicitudPMVCOut.
 *
 * @author Carlos Tafur
 */
@Data
@NoArgsConstructor
public class SolicitudPMVCOut {
  private Long idSolicitud;
  private Long idSolicitudPMVC;
  private String estadoNombre;
  private String fechaSolicitud; // dd/MM/yyyy
  private String fechaSolicitudCompleta;
  private String fechaHechos;
  private String placa;
  private String tipoIdentSolicitante;
  private String numIdentSolicitante;
  private String emailSolicitante;
  private List<String> causalesRechazo;
  private String tipoPersonaSolicitante;
  private String departamentSolicitante;
  private String municipioSolicitante;
  private String direccionSolicitante;
  private String personaNombre1;
  private String personaNombre2;
  private String personaApellido1;
  private String personaApellido2;
  private String telefonoFijo;
  private String telefonoCelular;
  private Long idMarcaCrei;
  private Long detalleValorReconocimiento;
  private String fechaDisponibPresupuestal; // dd/MM/yyy
  private List<String> estadosPostulaciones;
}
