/** CrearSolicitudINVCIn 9/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.validador.api.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Clase que contiene los datos de los anexos para el ingreso de nuevos vehiculos
 *
 * @version 1.0.0
 * @author mmontoya
 */
@Data
@NoArgsConstructor
public class CrearSolicitudINVCIn {

  /** Id de la solicitud */
  private Long solicitudId;

  /** Lista de los archivos adjuntos */
  private List<DatosArchivosINVCIn> archivosAdjuntos;

  /** Lista de los propietarios */
  private List<DatosPropietariosINVC> listaPropietarios;

  /** Lista de los locatarios */
  private List<DatosPropietariosINVC> listaLocatarios;

  /** Lista de las facturas */
  private List<DatosFacturaINVCIn> listaFactura;

  /** datos del vehiculo */
  private DatosVehiculoINVC datosVehiculo;
}
