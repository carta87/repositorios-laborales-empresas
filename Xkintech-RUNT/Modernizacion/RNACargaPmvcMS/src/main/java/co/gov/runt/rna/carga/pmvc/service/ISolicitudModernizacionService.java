package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCIn;
import co.gov.runt.rna.carga.pmvc.dto.CrearSolicitudPMVCOut;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;

/**
 * Interfaz con los metodos generales de solicitud para modernizacion.
 *
 * @author Carlos Tafur
 */
public interface ISolicitudModernizacionService {

  /**
   * Metodo para consultar los estados que ha tenido una solicitud.
   *
   * @param idSolicitud identificador de la solicitud
   * @return List<LogProcesoDTO>
   */
  List<LogProcesoDTO> obtenerHistorialSolicitud(Long idSolicitud)
      throws ElementoNoEncontradoException;

  /**
   * Metodo para crear una solicitud PMVC
   *
   * @param crearSolicitudPMVCIn datos a registrar
   * @return CrearSolicitudPMVCOut dto mensaje del registro
   */
  CrearSolicitudPMVCOut crearSolicitudPMVC(CrearSolicitudPMVCIn crearSolicitudPMVCIn)
          throws ErrorGeneralException;

  /**
   * metodo para cambiar el estado en la tabla postulacion y realizar la devolucion del dinero.
   *
   * @param idSolicitud identificador de la solicitud.
   * @param nuevoEstado nuevo estado.
   * @return objeto de validacion
   */
  MensajeCargaOUT cambiarEstadoPostuladoPorIdPostulado(Long idSolicitud, String nuevoEstado);

  /**
   * metodo que verifica si el vehículo está en el listado de despostulados, de ser así verifica que
   * la fecha de la solicitud esté dentro de las parametrizadas, si es así actualiza el
   * identificador de la solicitud en el listado de despostulados y envía correo de notificación al
   * MT.
   *
   * @param idSolicitud identificador de la solicitud.
   * @param placa placa del automotor.
   */
  MensajeCargaOUT verificarDespostuladoNuevaSol(String placa, Long idSolicitud)
      throws ErrorGeneralException;
}
