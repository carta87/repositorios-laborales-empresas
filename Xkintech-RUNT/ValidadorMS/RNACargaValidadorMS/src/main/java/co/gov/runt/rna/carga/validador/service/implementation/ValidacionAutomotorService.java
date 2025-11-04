package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.utilidades.service.IMensajesValidacionService;
import co.gov.runt.rna.carga.validador.dto.CrearSolicitudINVCIn;
import co.gov.runt.rna.carga.validador.dto.DatosPropietariosINVC;
import co.gov.runt.rna.carga.validador.service.IValidacionAutomotorService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.text.MessageFormat;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz DepartamentoPersistenceOutPort
 *
 * @author mmontoya
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionAutomotorService implements IValidacionAutomotorService {
  private final IMensajesValidacionService mensajesValidacionService;
  /**
   * Metodo para validar los mensajes de vin y placa
   *
   * @param mensaje
   * @param placa
   * @param vin
   * @return
   */
  @Override
  public String getMensajeValidarPlacaVin(String mensaje, String placa, String vin)
      throws ElementoNoEncontradoException {
    String placaMensaje = (placa == null || placa.isEmpty()) ? "" : "placa " + placa;
    String vinMensaje;
    vinMensaje = (vin == null || vin.isEmpty()) ? "" : "VIN " + vin;
    return MessageFormat.format(
        mensajesValidacionService.consultar(mensaje), placaMensaje, vinMensaje);
  }

  /**
   * Registrar solicitud ingreso nuevos vehículos de carga Metodo que permite validar los datos
   * basicos para la creacion de la solicitud
   *
   * @param crearSolicitudINVCIn
   * @return
   */
  public MensajeCargaOUT validarDatosSolicitud(CrearSolicitudINVCIn crearSolicitudINVCIn) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    respuesta.setDescripcionRespuesta("");
    if (crearSolicitudINVCIn == null) {
      respuesta.setDescripcionRespuesta("Solicitud nula");
      return respuesta;
    }

    if (crearSolicitudINVCIn.getDatosVehiculo().getIdVehicularUnicoInternacional() == null
        || crearSolicitudINVCIn.getDatosVehiculo().getIdVehicularUnicoInternacional().isEmpty()) {

      respuesta.setDescripcionRespuesta("Numero de VIN vacio");
      return respuesta;
    }

    if (crearSolicitudINVCIn.getDatosVehiculo().getNroMotor() == null
        || crearSolicitudINVCIn.getDatosVehiculo().getNroMotor().isEmpty()) {
      respuesta.setMensaje("Numero de motor vacio");
      return respuesta;
    }
    if (crearSolicitudINVCIn.getDatosVehiculo().getAutomotorNrochasis() == null
        || crearSolicitudINVCIn.getDatosVehiculo().getAutomotorNrochasis().isEmpty()) {

      respuesta.setDescripcionRespuesta("Numero de chasis vacio");
      return respuesta;
    }

    if (crearSolicitudINVCIn.getDatosVehiculo().getNroSerie() == null
        || crearSolicitudINVCIn.getDatosVehiculo().getNroSerie().isEmpty()) {
      respuesta.setDescripcionRespuesta("Numero de serie vacio");
      return respuesta;
    }
    if (crearSolicitudINVCIn.getDatosVehiculo().getMarcaId() == null) {

      respuesta.setDescripcionRespuesta("Numero de marca vacio");
      return respuesta;
    }

    if (crearSolicitudINVCIn.getDatosVehiculo().getModelo() == null) {
      respuesta.setDescripcionRespuesta("Numero de modelo vacio");
      return respuesta;
    }
    respuesta = validarPesoBrutoChasis(crearSolicitudINVCIn);
    if (!respuesta.getDescripcionRespuesta().equals("")) {
      return respuesta;
    }

    respuesta = validarPropietariosLocatarios(crearSolicitudINVCIn.getListaPropietarios());
    if (!respuesta.getDescripcionRespuesta().equals("")) {
      return respuesta;
    }
    respuesta = validarPropietariosLocatarios(crearSolicitudINVCIn.getListaLocatarios());
    if (!respuesta.getDescripcionRespuesta().equals("")) {
      return respuesta;
    }

    return respuesta;
  }
  /**
   * metodo que permite validar los propietarios.
   *
   * @param listado
   */
  public MensajeCargaOUT validarPropietariosLocatarios(List<DatosPropietariosINVC> listado) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    respuesta.setDescripcionRespuesta("");

    for (DatosPropietariosINVC prop : listado) {
      if (prop.getCorreoElectronico() == null || prop.getCorreoElectronico().isEmpty()) {
        respuesta.setDescripcionRespuesta("Correo electronico vacio");
        return respuesta;
      }

      if (prop.getNomRazonSocial() == null || prop.getNomRazonSocial().isEmpty()) {
        respuesta.setDescripcionRespuesta("Razon social vacia");
        return respuesta;
      }

      if (prop.getNumDocumento() == null || prop.getNumDocumento().isEmpty()) {
        respuesta.setDescripcionRespuesta("Numero de documento vacio");
        return respuesta;
      }

      if (prop.getTipoDocumento() == null || prop.getTipoDocumento().isEmpty()) {
        respuesta.setDescripcionRespuesta("Tipo de documento vacio");
        return respuesta;
      }
    }
    return respuesta;
  }
  /**
   * metodo que permite validar los propietarios.
   *
   * @param crearSolicitudINVCIn
   */
  public MensajeCargaOUT validarPesoBrutoChasis(CrearSolicitudINVCIn crearSolicitudINVCIn) {
    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    respuesta.setDescripcionRespuesta("");

    if (crearSolicitudINVCIn.getDatosVehiculo().getPesoBrutoVehicular() == null) {
      respuesta.setDescripcionRespuesta("Peso bruto vehicular vacio");
      return respuesta;
    }

    if (crearSolicitudINVCIn.getDatosVehiculo().getFthChasisCarrozado() == null
        || crearSolicitudINVCIn.getDatosVehiculo().getFthChasisCarrozado().isEmpty()) {
      respuesta.setDescripcionRespuesta("Fth de chasis carrozado vacio");
      return respuesta;
    }
    return respuesta;
  }
}
