package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.mapper.LogProcesoMapper;
import co.gov.runt.rna.carga.pmvc.service.ISolicitudModernizacionService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.dto.DatosArchivosPMVC;
import co.gov.runt.rna.carga.utilidades.dto.DatosVehiculoSolPMVC;
import co.gov.runt.rna.carga.utilidades.enums.EstadosSolicitudPmvcEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.EstadoModernizacionRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.LogProcesoRepository;
import co.gov.runt.rna.carga.utilidades.mapper.ArchivosModernizacionMapper;
import co.gov.runt.rna.carga.utilidades.mapper.DatosVehModernizacionMapper;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.rna.carga.utilidades.utilities.ConstantesUtilidad;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.extern.slf4j.Slf4j;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.library.enums.CodigosContenidoCorreoEnum;
import co.gov.runt.rna.carga.pmvc.library.enums.ConstantesKeysPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.enums.EstadosNombrePostulacionEnum;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.DespostuladoRepository;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.utilidades.dto.InfoPersonaDTO;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.utilidades.jpa.repository.PostulacionHQRepository;
import co.gov.runt.rna.carga.utilidades.mapper.SolicitudPMVCMapper;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.INotificacionService;
import co.gov.runt.rna.carga.utilidades.service.IPersonaService;
import java.util.*;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clase que implementa las funcionalidades de la interfaz IParametrosModernizacionService
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudModernizacionService implements ISolicitudModernizacionService {

  private final IPersonaService iPersonaService;
  private final LogProcesoMapper logProcesoMapper;
  private final SolicitudPMVCMapper solicitudPMVCMapper;
  private final INotificacionService iNotificacionService;
  private final LogProcesoRepository logProcesoRepository;
  private final IComConstanteService iComConstanteService;
  private final DespostuladoRepository despostuladoRepository;
  private final PostulacionHQRepository postulacionHQRepository;
  private final ISolicitudCiudadanoService solicitudCiudadanoService;
  private final DatosVehModernizacionMapper datosVehModernizacionMapper;
  private final ArchivosModernizacionMapper archivosModernizacionMapper;
  private final EstadoModernizacionRepository estadoModernizacionRepository;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;

  @Override
  public List<LogProcesoDTO> obtenerHistorialSolicitud(Long idSolicitud)
      throws ElementoNoEncontradoException {
    //consultar los estados que ha tenido una solicitud.
    List<LogProcesoEntity> logProcesoEntidades =
        logProcesoRepository.obtenerLogProcesos(idSolicitud);
    List<LogProcesoDTO> logProceso = logProcesoMapper.entidadToDto(logProcesoEntidades);
    if (logProcesoEntidades != null && !logProcesoEntidades.isEmpty()) {
      LogProcesoEntity logProcesoEntidad = logProcesoEntidades.get(logProcesoEntidades.size() - 1);
      LogProcesoDTO estadoInicial = logProcesoMapper.entidadToDto(logProcesoEntidad);
      estadoInicial.setEstado(logProcesoEntidad.getEstadoAnterior());
      estadoInicial.setDescripcion(null);
      logProceso.add(estadoInicial);
    }
    return logProceso;
  }

  @Override
  public CrearSolicitudPMVCOut crearSolicitudPMVC(CrearSolicitudPMVCIn crearSolicitudPMVCIn) throws ErrorGeneralException {
    //CUR0564-Crear solicitud PMVC. Permite crear una solicitud para el
    //Programa de Modernización de Vehículos de Carga (PMVC).
    try {
      if (!validarInput(crearSolicitudPMVCIn)) {
        return new CrearSolicitudPMVCOut(false, ConstantesUtilidad.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
      }
      SolicitudProcesoCiudadanoEntity solicitudCiudadano = solicitudCiudadanoService.getSolicitudCiudadanoPorId(crearSolicitudPMVCIn.getSolicitudId());
      if (solicitudCiudadano == null) {
        return new CrearSolicitudPMVCOut(false, MessageFormat.format(ConstantesPmvc.MSJ_VAL_SOLICITUD, crearSolicitudPMVCIn.getSolicitudId()));
      }

      EstadoModernizacionEntity estadoRegistrada = estadoModernizacionRepository.findByEstadoNombre(EstadosSolicitudPmvcEnum.REGISTRADA.getNombre());

      SolicitudModernizacionEntity solModernizaCargEntidad = new SolicitudModernizacionEntity();
      solModernizaCargEntidad.setEstadoModernizacion(estadoRegistrada);
      solModernizaCargEntidad.setSmodercargFecha(new Date());
      solModernizaCargEntidad.setSolicitudProcesoCiudadano(solicitudCiudadano);

      List<DatosVehModernizacionEntity> datosVehModernizacion = datosVehModernizacionMapper.dtoToEntidadDatosVeh(crearSolicitudPMVCIn.getDatosVehiculo());
      datosVehModernizacion.forEach(datosVehiculo -> datosVehiculo.setSolicitudPMVC(solModernizaCargEntidad));
      solModernizaCargEntidad.setDatosVehiculo(datosVehModernizacion);

      List<ArchivosModernizacionEntity> archivos = archivosModernizacionMapper.dtoToEntidadDatosArch(crearSolicitudPMVCIn.getArchivosAdjuntos());
      archivos.forEach(archivo -> archivo.setSolicitudModernizacionEntity(solModernizaCargEntidad));
      solModernizaCargEntidad.setArchivosAdjuntos(archivos);

      if (createSolicitudPmvc(solModernizaCargEntidad)) {
        CrearSolicitudPMVCOut crearSolicitudPMVCOut = new CrearSolicitudPMVCOut(true, null);
        crearSolicitudPMVCOut.setIdSolicitudPMVC(solModernizaCargEntidad.getSmodercargId());
        return crearSolicitudPMVCOut;
      } else {
        return new CrearSolicitudPMVCOut(false, ConstantesPmvc.MSJ_ERROR_CREAR_SOLICITUD_PMVC);
      }
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesPmvc.MSJ_ERROR_GENERAL);
    }
  }

  private boolean validarInput(CrearSolicitudPMVCIn crearSolicitudPMVCIn) {
    if (crearSolicitudPMVCIn == null || crearSolicitudPMVCIn.getSolicitudId() == null) {
      return false;
    }
    if (crearSolicitudPMVCIn.getDatosVehiculo() == null || crearSolicitudPMVCIn.getDatosVehiculo().isEmpty()) {
      return false;
    }
    if (validarDatosVehiculo(crearSolicitudPMVCIn)) {
      return false;
    }
    if (crearSolicitudPMVCIn.getArchivosAdjuntos() != null && !crearSolicitudPMVCIn.getArchivosAdjuntos().isEmpty()) {
      for (DatosArchivosPMVC datosArchivosPMVC : crearSolicitudPMVCIn.getArchivosAdjuntos()) {
        if (datosArchivosPMVC.getNombreArchivo() == null || datosArchivosPMVC.getExtension() == null || datosArchivosPMVC.getPath() == null) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean validarDatosVehiculo(CrearSolicitudPMVCIn crearSolicitudPMVCIn) {
    for (DatosVehiculoSolPMVC datosVehiculoSolPMVC : crearSolicitudPMVCIn.getDatosVehiculo()) {
      if (datosVehiculoSolPMVC.getPlaca() == null || datosVehiculoSolPMVC.getMarcaId() == null || datosVehiculoSolPMVC.getLindeaId() == null) {
        return true;
      }
      if (datosVehiculoSolPMVC.getClaseId() == null || datosVehiculoSolPMVC.getNroEjes() == null || datosVehiculoSolPMVC.getColorId() == null) {
        return true;
      }
      if (datosVehiculoSolPMVC.getCapacidadCarga() == null || datosVehiculoSolPMVC.getTipoServicioId() == null || datosVehiculoSolPMVC.getModelo() == null) {
        return true;
      }
      if (datosVehiculoSolPMVC.getAutoridadId() == null || datosVehiculoSolPMVC.getConfiguracion() == null || datosVehiculoSolPMVC.getTipoCarroceriaid() == null) {
        return true;
      }
    }
    return false;
  }

  private boolean createSolicitudPmvc(SolicitudModernizacionEntity solicitudPmvc) {
    try {
      solicitudModernizacionRepository.save(solicitudPmvc);
      return true;
    } catch (Exception e) {
      log.info("SolicitudModernizaciónService >> createSolicitudPmvc >> error [0]", e);
    }
    return false;
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public MensajeCargaOUT cambiarEstadoPostuladoPorIdPostulado(
      Long idSolicitud, String nuevoEstado) {
    try {
      SolicitudModernizacionEntity estadoSolicitud =
          solicitudModernizacionRepository.consultarSolicitud(idSolicitud);
      log.info("Cambiar estado Cancelado postulado:" + idSolicitud + ", " + nuevoEstado);

      if (estadoSolicitud != null
          && estadoSolicitud.getRegistroEnHQ() != null
          && estadoSolicitud.getRegistroEnHQ().intValue() == 1
          && estadoSolicitud.getIdPostulaci() != null) {
        Optional<PostulacionHQEntity> postulacionEntidad =
            postulacionHQRepository.findById(estadoSolicitud.getIdPostulaci());

        if (postulacionEntidad.isPresent()
            && (postulacionEntidad
                    .get()
                    .getEstadoPostulacion()
                    .equals(EstadosNombrePostulacionEnum.DISPONIBILIDAD_EXISTENTE.getNombre())
                || postulacionEntidad
                    .get()
                    .getEstadoPostulacion()
                    .equals(EstadosNombrePostulacionEnum.ACEPTADA.getNombre()))) {
          postulacionEntidad.get().setEstadoPostulacion(nuevoEstado);
          postulacionEntidad
              .get()
              .setFechaPostulacion(
                  FechaUtilidad.sumarDiasAFecha(
                      postulacionEntidad.get().getFechaPostulacion(), -1));
          postulacionHQRepository.save(postulacionEntidad.get());
          return new MensajeCargaOUT(Boolean.TRUE, null);
        } else {
          return new MensajeCargaOUT(Boolean.FALSE, ConstantesPMVCLibrary.MSJ_ERROR_ESTADO_NO_PERMITIDO);
        }
      } else {
        return new MensajeCargaOUT(
            false,
            "La solicitud de modernizacion no tiene asociado un registro de postulación asociado");
      }
    } catch (Exception e) {
      log.info("Error al cambiar estado postulación asociado");
      return new MensajeCargaOUT(Boolean.FALSE, null);
    }
  }

  public List<SolicitudPMVCOut> consultarSolicitudPlacaYCodigoEstado(
      String placa, String codigoEstado) {
    //consular los datos de una solicitud en estado DISPONIBILIDAD EXISTENTE
    return solicitudPMVCMapper.mapToDtoSolicitud(
        solicitudModernizacionRepository.findPlacaYCodigoEstado(placa, codigoEstado));
  }

  @Override
  public MensajeCargaOUT verificarDespostuladoNuevaSol(String placa, Long idSolicitud)
      throws ErrorGeneralException {
    try {
      DespostuladoEntity despostuladoEntidad = despostuladoRepository.findByPlaca(placa);
      if (despostuladoEntidad != null) {
        boolean tieneSolicitudesNoValidas = false;

        List<SolicitudPMVCOut> lista =
            consultarSolicitudPlacaYCodigoEstado(
                placa, EstadosSolicitudPmvcEnum.VENCIDA.getCodigo());
        if (lista != null && !lista.isEmpty()) {
          tieneSolicitudesNoValidas = true;
        } else {
          tieneSolicitudesNoValidas = isTieneSolicitudesNoValidas(placa, tieneSolicitudesNoValidas);
        }

        if (!tieneSolicitudesNoValidas) {
          Date despFechIni =
              FechaUtilidad.convertirStringToDateShort(
                  iComConstanteService.consultarConstanteValor(
                      ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
                      ConstantesKeysPmvcEnum.DESPOSTULADOS_FECHINI.toString()));
          Date despFechFin =
              FechaUtilidad.convertirStringToDateShort(
                  iComConstanteService.consultarConstanteValor(
                      ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
                      ConstantesKeysPmvcEnum.DESPOSTULADOS_FECHFIN.toString()));
          Date fechaHoy = new Date();

          if (fechaHoy.after(despFechIni)
              && fechaHoy.before(FechaUtilidad.sumarDiasAFecha(despFechFin, 1))) {
            despostuladoEntidad.setIdSolicitudCiudadano(idSolicitud);
            despostuladoEntidad.setEstado("ACTIVO");
            despostuladoRepository.save(despostuladoEntidad);
            log.info("se realizo cambio de estado en despustados");
            SolicitudModernizacionEntity solModernizaCargEntidad =
                solicitudModernizacionRepository.consultarSolicitud(idSolicitud);
            SolicitudProcesoCiudadanoEntity solicitudCiudadano =
                solModernizaCargEntidad.getSolicitudProcesoCiudadano();
            PersonaCiudadanoEntity personaEntidad = solicitudCiudadano.getPersonaCrei();
            InfoPersonaDTO infoPersona =
                iPersonaService.consultarinfoBasicaPorIdPersona(
                    personaEntidad.getTipoDoc(), personaEntidad.getNumeroDoc(), null);
            log.info("Va realizar notificacion MT al siguiente numero de documento " + infoPersona.getNumeroDocumento()
                     + " y con el numero de placa " + solicitudCiudadano.getPlaca());
            enviarNotificacionMT(
                FechaUtilidad.convertirDateToString(solModernizaCargEntidad.getSmodercargFecha()),
                solicitudCiudadano.getId().toString(),
                infoPersona.getTipoDocumentoNombre(),
                personaEntidad.getNumeroDoc(),
                infoPersona.getNombreRazon(),
                solicitudCiudadano.getSubTipoProceso().getNombre(),
                solicitudCiudadano.getPlaca());
          }
        }
      }
      return new MensajeCargaOUT(Boolean.TRUE, null);
    } catch (ElementoNoEncontradoException e) {
      throw new ErrorGeneralException(
          MessageFormat.format(ConstantesPMVCLibrary.MSJ_ERROR_GENERAL, e.getMessage()));
    }
  }

  private boolean isTieneSolicitudesNoValidas(String placa, boolean tieneSolicitudesNoValidas) {
    List<SolicitudPMVCOut> lista;
    lista =
        consultarSolicitudPlacaYCodigoEstado(placa, EstadosSolicitudPmvcEnum.RECHAZADA.getCodigo());
    if (lista != null && !lista.isEmpty()) {
      tieneSolicitudesNoValidas = true;
    } else {
      lista =
          consultarSolicitudPlacaYCodigoEstado(
              placa, EstadosSolicitudPmvcEnum.DESISTIDA.getCodigo());
      if (lista != null && !lista.isEmpty()) {
        tieneSolicitudesNoValidas = true;
      }
    }
    return tieneSolicitudesNoValidas;
  }

  private void enviarNotificacionMT(
      String fechaSolicitud,
      String idSolicitud,
      String tipDoc,
      String numDoc,
      String nombreSolicitante,
      String tipoModernizacion,
      String placa)
      throws ElementoNoEncontradoException {
    ComConstanteEntity correosMTConst =
        iComConstanteService.consultarConstante(
            ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.CORREOS_MT.toString());
    List<String> destinatarios =
        new ArrayList<>(Arrays.asList(correosMTConst.getValor().split(",")));
    List<String> destinatariosCopia = new ArrayList<>();
    ComConstanteEntity correosCopiaConf =
        iComConstanteService.consultarConstante(ConstantesPMVCLibrary.CORREO, ConstantesPMVCLibrary.CORREOS_COPIA);
    if (correosCopiaConf != null) {
      destinatariosCopia = Arrays.asList(correosCopiaConf.getValor().split(","));
    }
    String codigoPlanillaCorreo = CodigosContenidoCorreoEnum.PMVC_DESPOSTULADOS_MT.toString();
    Map<Integer, String> parametros = new HashMap<>();
    parametros.put(2, fechaSolicitud);
    parametros.put(3, idSolicitud);
    parametros.put(4, tipDoc);
    parametros.put(5, numDoc);
    parametros.put(6, nombreSolicitante);
    parametros.put(7, tipoModernizacion);
    parametros.put(8, placa);

    iNotificacionService.enviarNotificacionConCopia(
        destinatarios, destinatariosCopia, codigoPlanillaCorreo, parametros);
  }
}
