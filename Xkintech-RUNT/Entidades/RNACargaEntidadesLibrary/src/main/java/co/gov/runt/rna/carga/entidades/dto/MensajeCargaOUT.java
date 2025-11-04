package co.gov.runt.rna.carga.entidades.dto;

import co.gov.runt.rna.carga.entidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.entidades.utilities.ConstantesEntidades;
import co.gov.runt.utilidades.model.Mensaje;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO MensajeCargaOUT donde se definen atributos a utilizar en la comunicación entre el back y el
 * front
 *
 * @since 1.0.3
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MensajeCargaOUT extends Mensaje {
  private boolean exitoso;
  private String fecha;
  private Object contenido;
  private String codigoRespuesta;
  private String mensaje;

  public MensajeCargaOUT(boolean exitoso, String mensaje) {
    this.exitoso = exitoso;
    if (exitoso) {
      this.setMensaje(ConstantesEntidades.MENSAJE_OK);
      this.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      this.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    } else {
      this.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      this.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
    }
    if (mensaje != null) {
      this.setMensaje(mensaje);
    }
    this.setFecha(FechaUtilidad.convertirDateToStringLargoGuion(new Date()));
  }
}
