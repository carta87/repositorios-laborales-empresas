/** DatosVehiculoSolINVC 9/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.validador.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * {Clase que contiene los datos del vehiculo para crear la solicitud}
 *
 * @version 1.0.0
 * @author mmontoya
 */
@Data
@NoArgsConstructor
public class DatosVehiculoINVC {

  private Long nroRegistro;

  /** placa */
  private String placa;

  /** Numero del VIN */
  private String idVehicularUnicoInternacional;

  /** Numero del motor */
  private String nroMotor;

  /** Numero del chasis */
  private String automotorNrochasis;

  /** Numero de serie */
  private String nroSerie;

  /** id de la marca */
  private Long marcaId;

  /** id de la linea */
  private Long lindeaId;

  /** Modelo del vehiculo */
  private Short modelo;

  /** id de la clase */
  private Short claseId;

  /** id de la carroceria */
  private Integer tipoCarroceriaid;

  /** Id del tipo de servicio */
  private Short tipoServicioId;

  /** Fth chasis y carrozado */
  private String fthChasisCarrozado;

  /** Fth carroceria */
  private String fthCarroceria;

  /** Capacidad de carga */
  private Long capacidadCarga;

  /** peso bruto vehicular */
  private Long pesoBrutoVehicular;

  /** Numero de ejes */
  private Short ejes;

  /** Configuracion del vehiculo */
  private String configuracion;

  /** Configuracion del vehiculo */
  private Short tipoPropietarioId;
  /** Indica si el tipo de servicio lo ingresa el usuario */
  private Boolean alertaTipoServicio;
  /** Indica si la FTH de carroceria la ingresa el usuario */
  private Boolean alertaFTHCarroceria;
}
