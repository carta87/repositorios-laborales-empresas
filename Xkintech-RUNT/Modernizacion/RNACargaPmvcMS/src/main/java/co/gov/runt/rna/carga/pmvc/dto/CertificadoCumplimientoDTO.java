package co.gov.runt.rna.carga.pmvc.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de Certificado de Cumplimiento.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class CertificadoCumplimientoDTO {

  private Long idRegistroCertificadoCumplimientoReq;
  private String nroCertificado;
  private String fechaExpedicionCertificado;
  private Long idEntidadTransito;
  private String estadoDocumento;
  private String tipoCertificadoReposicion;
  private String capacidadCarga;
  private Long pesoBrutoVehicular;
  private String estadoCertificado;
  private Short tipoServicioCodigo;
  private String fichaTecnicaHomologacionVehiculo;
  private String fichaTecnicaHomologacionCarroceria;
  private String configuracion;
  private Long vehAutomotor;
  private String fechaAnulacion;
  private String funcionarioAccionAnulacion;
  private String srs;
  private String usuarioAccionRegistra;
  private String fechaRegistro;
  private String ipRegistro;
  private Long motivoAnulacion;
  private String ipAnulacion;
  private Short procesoPMVC;
  private Short claseVehiculo;
  private Short carroceriaVehiculo;
  private Short ejesVehiculo;
  private Long idPolizaCaucion;
  private Short idAutorizacion;
  private String correoSolicitante;
  private Long cercumreqIdregdocHq;
  private String idProcesoPmvc;
  private List<CertificadoCumplimientoPropietarioDTO> certificadoCumplimientoPropietario;
  private CertificadoCumplimientoPropietarioDTO propietarioLeasing;
  private List<CertificadoCumplimientoAutomotorDTO> certificadoCumplimientoAutomotor;
  private String placa;
  private String vinAutomotor;
  private String tipoProdAut;
  private String valorRespuesta;
  private String valorDetalle;
  private Boolean esChasis;
  private Boolean esCarrozado;
  private Boolean esCarroceria;
  private Long idPersonaLeasing;
  private String fthManual;
  private String tipoCombustible;
}
