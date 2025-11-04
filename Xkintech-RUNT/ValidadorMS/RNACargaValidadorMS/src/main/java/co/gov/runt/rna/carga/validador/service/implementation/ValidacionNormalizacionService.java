package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.AccidenteOut;
import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.dto.api.CarguePlacasHurto;
import co.gov.runt.rna.carga.automotor.dto.api.Motin;
import co.gov.runt.rna.carga.automotor.dto.api.Propietario;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.service.*;
import co.gov.runt.rna.carga.automotor.utilities.ConstantesAutomotor;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.*;
import co.gov.runt.rna.carga.utilidades.dto.*;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.PostulacionHQRepository;
import co.gov.runt.rna.carga.utilidades.service.*;
import co.gov.runt.rna.carga.validador.dto.*;
import co.gov.runt.rna.carga.validador.enums.*;
import co.gov.runt.rna.carga.validador.jpa.repository.*;
import co.gov.runt.rna.carga.validador.service.IValidacionNormalizacionService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.*;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import java.text.MessageFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implementación de cada una de las validaciones que deben realizarse durante el proceso de
 * registro de una solicitud
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionNormalizacionService implements IValidacionNormalizacionService {

  private final IFthService fthService;
  private final IGeneralService generalService;
  private final IAutomotorService automotorService;
  private final IPropietarioService propietarioService;
  private final CercumvehRepository cercumvehRepository;
  private final IComConstanteService comConstanteService;
  private final ILogValidacionService logValidacionService;
  private final ISolicitudPmvcService iSolicitudPmvcService;
  private final PostulacionHQRepository postulacionHQRepository;
  private final IInfoTecnicaAutomService infoTecnicaAutomService;
  private final IVehiculoRetiradoService vehiculoRetiradoService;
  private final ISolicitudCiudadanoService solicitudCiudadanoService;
  private final SolicitudNormalizacionRepository solicitudNormalizacionRepository;

  @Override
  public MensajeCargaOUT validarRegistroVehiculo(Long solicitud) throws ErrorGeneralException {

    List<String> parametros = new ArrayList<>();
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);
    String placa;

    try {
      // 1 Obtener Solicitud normalizacion por id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm;
      solicitudNorm = solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
      // 2 retornar mensaje cuando no se encuentra la solicitud
      if (Objects.isNull(solicitudNorm)) {
        return msjCargaOutSolPnvNoEncontrada(solicitud);
      }
      // 3 obtener id solcitud cuidadano
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 4 obtener placa
      placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 5 obtener automotor
      Automotor automotor = automotorService.getByPlaca(placa);
      // 6 validar el estado del vehiculo
      if (automotor != null
          && !automotor.getEstado().equals(EstadoVehiculoEnum.ACTIVO.getNombre())) {
        parametros.add(placa);
        // 6.1 validar que el estado sea diferente de activo
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR01141.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO29.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + placa);
        return mensaje;
      }
      // 7 validacion exitosa
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01141.getCodigo(), null, null, solicitudCiu);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      return mensaje;
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  @Override
  public MensajeCargaOUT validarTipoServicioVehiculo(Long solicitud) throws ErrorGeneralException {

    List<String> parametros = new ArrayList<>();
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);
    String placa;

    try {
      // 1 Obtener Solicitud normalizacion por id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm =
          solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
      // 2 retornar mensaje cuando no se encuentra la solicitud
      if (null == solicitudNorm) {
        return msjCargaOutSolPnvNoEncontrada(solicitud);
      }
      // 3 obtener id solicitud cuidadano
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 4 obtener placa
      placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 5 obtener automotor
      Automotor automotor = automotorService.getByPlaca(placa);
      if (automotor == null) {
        log.info(
            MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA, solicitud),
            placa);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + placa);
        return mensaje;
      }
      // 6 validar que el tipo de servicio sea particular o publico
      String tipoServicio = automotor.getTipoServicio().getNombre();
      if (!(TipoServicioEnum.PARTICULAR.getValor().equals(tipoServicio)
          || TipoServicioEnum.PUBLICO.getValor().equals(tipoServicio)
          || TipoServicioEnum.PUBLICO_VALIDADOR.getValor().equals(tipoServicio)
          || TipoServicioEnum.PARTICULAR_VALIDADOR.getValor().equals(tipoServicio))) {
        log.info(ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
        parametros.add(placa);
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR01143.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO30.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
        return mensaje;
      }
      // 7 retornar el resultado de la validacion
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01143.getCodigo(), null, null, solicitudCiu);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      return mensaje;
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  @Override
  public MensajeCargaOUT validarFechaMatriculaVehiculo(Long solicitud)
      throws ErrorGeneralException {

    List<String> parametros = new ArrayList<>();
    MensajeCargaOUT mensaje = new MensajeCargaOUT();

    try {
      // 1 Obtener Solicitud normalizacion por id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm =
          solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
      // 2 retornar mensaje cuando no se encuentra la solicitud
      if (null == solicitudNorm) {
        return msjCargaOutSolPnvNoEncontrada(solicitud);
      }
      // 3 obtener id solcitud cuidadano
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 4 obtener placa
      String placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 5 obtener automotor
      Automotor automotor = automotorService.getByPlaca(placa);
      if (automotor == null) {
        log.info(
            MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA, solicitud),
            placa);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + placa);
        return mensaje;
      }
      // 6 obtener fecha de registro del vehiculo
      Date fechaSolicitud = FechaUtilidad.convertirStringToDateShort(automotor.getFechaRegistro());
      // 7 obtener fecha de rango principal
      ComConstanteEntity consIni =
          comConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
              ConstantesValidador.CONST_RANGO_FECHA_MAT_INI);
      if (consIni == null) {
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR0617.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO32.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            MessageFormat.format(
                ConstantesValidador.MJS_ERROR_CONSTANTE,
                ConstantesValidador.CONST_RANGO_FECHA_MAT_INI));
        return mensaje;
      }
      Date rango2005 = FechaUtilidad.convertirStringToDateShort(consIni.getValor());
      // 8 obtener fecha de rango final
      ComConstanteEntity consFin =
          comConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
              ConstantesValidador.CONST_RANGO_FECHA_MAT_FIN);
      if (consFin == null) {
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR0617.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO32.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            MessageFormat.format(
                ConstantesValidador.MJS_ERROR_CONSTANTE,
                ConstantesValidador.CONST_RANGO_FECHA_MAT_FIN));
        return mensaje;
      }
      Date rango2015 = FechaUtilidad.convertirStringToDateShort(consFin.getValor());
      // 9 validar registro en rango de fechas
      boolean exitoso = FechaUtilidad.fechaEnRangos(fechaSolicitud, rango2005, rango2015);
      // 10 mostrar resultado de la validacion
      if (Boolean.TRUE.booleanValue() == exitoso) {
        registrarLogValidacion(true, CasoUsoRNAEnum.CUR0617.getCodigo(), null, null, solicitudCiu);
        mensaje.setExitoso(Boolean.TRUE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
        return mensaje;
      } else {
        parametros.add(placa);
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR0617.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO32.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_ERROR_RANGO_MATRICULAS + placa);
        return mensaje;
      }
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  @Override
  public MensajeCargaOUT validarNoReposicion(String placa, Long solicitud)
      throws ErrorGeneralException {

    List<String> parametros = new ArrayList<>();
    parametros.add(placa);
    MensajeCargaOUT mensaje = new MensajeCargaOUT();

    SolicitudNormalizacionEntity solicitudNorm =
        solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
    if (null == solicitudNorm) {
      return msjCargaOutSolPnvNoEncontrada(solicitud);
    }

    Automotor automotor = automotorService.getByPlaca(placa);
    boolean reposicion =
        ConstantesValidador.CONSTANTE_REPOSICION_AFIRMATIVO.equals(automotor.getEstaRepuesto());
    if (reposicion) {
      // FA1: Vehículo se encuentra marcado como repuesto.
      registrarLogValidacion(
          false,
          CasoUsoRNAEnum.CUR0642.getCodigo(),
          MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO43.getCodigo(),
          parametros,
          solicitud);
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_MARCADO_REPUESTO);
    } else {
      // Validación exitosa
      mensaje.setExitoso(Boolean.TRUE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR0642.getCodigo(), null, null, solicitud);
    }

    return mensaje;
  }

  @Override
  public MensajeCargaOUT validarNormalizacionCCR(String nroPlaca, Long idSolicitud)
      throws ErrorGeneralException {

    boolean validoCCR = false;
    boolean motivoHurto = false;
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.FALSE);
    mensaje.setDescripcionRespuesta(ConstantesValidador.NO_TIENE_MOTIVOS_CANCELACION);

    Date fechaRegis = null;
    Automotor automotor = automotorService.getByPlaca(nroPlaca);
    if (!automotor.getEstado().equals(ConstantesValidador.CONSTANTE_ESTADO_CANCELADO_AUTOMOTOR)) {
      registrarLogValidacion(false, ConstantesValidador.CUR01176, 40, null, idSolicitud);
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.ESTADO_DIFERENTE_CANCELADO);
      return mensaje;
    }
    MensajeCargaOUT msjPlacaRetiro =
        vehiculoRetiradoService.consultarPlacaRetiro(nroPlaca, idSolicitud);
    log.info("Validar placa a retirar {}", nroPlaca);
    log.info("PlacaRetiro descripcionRespuesta {}", msjPlacaRetiro.getDescripcionRespuesta());
    if (!msjPlacaRetiro.isExitoso()) {
      registrarLogValidacion(false, ConstantesValidador.CUR01176, 39, null, idSolicitud);
      return msjPlacaRetiro;
    }
    if (automotor.getMotivoCancelacion() == null || automotor.getMotivoCancelacion().isEmpty()) {
      registrarLogValidacion(false, ConstantesValidador.CUR01176, 41, null, idSolicitud);
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.NO_TIENE_MOTIVOS_CANCELACION);
      return mensaje;
    }
    switch (automotor.getMotivoCancelacion()) {
      case ConstantesValidador.CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_FUER_MAYOR_REPO:
        Motin motin = generalService.getMotinPorIdAutomotor(automotor.getNroRegistro());
        if (motin == null) {
          registrarLogValidacion(false, ConstantesValidador.CUR01176, 41, null, idSolicitud);
          mensaje.setExitoso(Boolean.FALSE);
          mensaje.setDescripcionRespuesta(ConstantesValidador.NO_HAY_DATOS_MOTIN);
          return mensaje;
        }
        fechaRegis = motin.getFechaSuceso();
        validoCCR = true;
        break;
      case ConstantesValidador.CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_ACCI_REPO:
        Date fechaAccidente = fechaAccidente(nroPlaca);
        if (fechaAccidente == null) {
          registrarLogValidacion(false, ConstantesValidador.CUR01176, 41, null, idSolicitud);
          mensaje.setExitoso(Boolean.FALSE);
          mensaje.setDescripcionRespuesta(ConstantesValidador.NO_HAY_DATOS_ACCIDENTE);
          return mensaje;
        }
        fechaRegis = fechaAccidente;
        validoCCR = true;
        break;
      case ConstantesValidador.CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_REPO:
        fechaRegis = fechaPostulacionModernizacion(nroPlaca);
        validoCCR = true;
        break;
      case ConstantesValidador.CONSTANTE_ESTADO_CANCELADO_MOT_RECHAZO_DESTRU_HURTO:
        motivoHurto = true;
        break;
      default:
        registrarLogValidacion(false, ConstantesValidador.CUR01176, 41, null, idSolicitud);
        break;
    }
    log.info("VPCCR solicitud {} motivoHurto {}", idSolicitud, motivoHurto);
    if (motivoHurto) {
      mensaje = motivoHurto(nroPlaca, idSolicitud);
    }
    log.info("VPCCR solicitud {} validoCCR {}", idSolicitud, validoCCR);
    if (validoCCR) {
      mensaje = validoCCR(idSolicitud, fechaRegis);
    }
    log.info("VPCCR resultado {} estado {}", idSolicitud, mensaje.getDescripcionRespuesta());
    return mensaje;
  }

  private MensajeCargaOUT motivoHurto(String nroPlaca, Long idSolicitud)
      throws ErrorGeneralException {
    MensajeCargaOUT mensaje = new MensajeCargaOUT();

    CarguePlacasHurto carguePlacasHurtoEntidad =
        generalService.getCarguePlacaHurtadasPorPlaca(nroPlaca);
    if (carguePlacasHurtoEntidad != null) {
      registrarLogValidacion(true, ConstantesValidador.CUR01176, null, null, idSolicitud);
      mensaje.setExitoso(Boolean.TRUE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_REGISTRO_EXITOSO);
      return mensaje;
    }

    registrarLogValidacion(false, ConstantesValidador.CUR01176, 49, null, idSolicitud);
    mensaje.setExitoso(Boolean.FALSE);
    mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_CCR_HURTO);
    return mensaje;
  }

  private MensajeCargaOUT validoCCR(Long idSolicitud, Date fechaRegis)
      throws ErrorGeneralException {
    Date fechaCancel;
    MensajeCargaOUT mensaje = new MensajeCargaOUT();

    try {
      log.info("validoCCR inicia {} ", idSolicitud);

      fechaCancel =
          FechaUtilidad.convertirStringToDateSlash(
              comConstanteService.consultarConstanteValor(
                  ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
                  ConstantesValidador.CONST_FECHA_CANCELACION));
      log.info("VPCCR fechaRegis {}", fechaRegis);
      if (null == fechaRegis) {
        registrarLogValidacion(false, ConstantesValidador.CUR01176, 50, null, idSolicitud);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_CCR_FEHCA_CANCELACION);
        return mensaje;
      }
      log.info("validoCCR fechas {} {}", fechaRegis, fechaCancel);
      if (fechaRegis.after(fechaCancel)) {
        registrarLogValidacion(true, ConstantesValidador.CUR01176, null, null, idSolicitud);
        log.info("validoCCR exitoso {} ", idSolicitud);
        mensaje.setExitoso(Boolean.TRUE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_REGISTRO_EXITOSO);
      } else {
        registrarLogValidacion(false, ConstantesValidador.CUR01176, 51, null, idSolicitud);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_CCR_FEHCA_CANCELACION);
      }
    } catch (Exception e) {
      throw new ErrorGeneralException(e.getMessage());
    }
    log.info("validoCCR finalizo {} estado val {}", idSolicitud, mensaje.getDescripcionRespuesta());
    return mensaje;
  }

  private Date fechaAccidente(String nroPlaca) {
    Date fecha = null;
    AccidenteOut accidente = automotorService.accidentesVehiculo(nroPlaca);
    if (accidente != null && accidente.getFechaAccidente() != null) {
      for (Date date : accidente.getFechaAccidente()) {
        fecha = date;
      }
    }
    return fecha;
  }

  private MensajeCargaOUT registrarLogValidacion(
      boolean exito,
      final String casoUso,
      final Integer idCausal,
      final List<String> parametros,
      final Long solicitud)
      throws ErrorGeneralException {
    LogValidacionIn logValidacionIn = new LogValidacionIn();
    // en caso de que el codigo causal sea null
    if (idCausal != null) {
      logValidacionIn.setCodigoMotivoRechazo(idCausal.toString());
    }
    log.info("registrarLogValidacion SOLICITUD {}", solicitud);
    log.info(
        "registrarLogValidacion ResultadoValidacion {}", logValidacionIn.getResultadoValidacion());
    logValidacionIn.setResultadoValidacion(
        exito
            ? ConstantesValidador.CodigoRespuesta.EXITOSO.name()
            : ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    logValidacionIn.setIdSolicitud(solicitud);
    logValidacionIn.setCodigoValidacion(casoUso);
    logValidacionIn.setParametros(parametros);
    return logValidacionService.registrarLogValidador(logValidacionIn);
  }

  @Override
  public MensajeCargaOUT validarVehiculoMalMatriculados(Long solicitud)
      throws ErrorGeneralException {

    MensajeCargaOUT respuesta = new MensajeCargaOUT();
    List<String> parametros = new ArrayList<>();
    String placa;
    try {
      // 1 Obtener Solicitud de normalizacion con el id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm =
          solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
      if (null == solicitudNorm) {
        return msjCargaOutSolPnvNoEncontrada(solicitud);
      }

      // 2 validar el estado del vehiculo
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 3 obtener la placa
      placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 4 validar vehiculo mal matriculado
      MensajeCargaOUT mensaje = automotorService.validarMalMatriculado(placa);
      // 5 retornar respuesta de la validacion
      if (Boolean.FALSE.booleanValue() == mensaje.isExitoso()) {
        if (mensaje
            .getDescripcionRespuesta()
            .contains(ConstantesAutomotor.MSJ_ERROR_VALIDAR_REGISTRO_MALMATROCULADO)) {
          registrarLogValidacion(
              false,
              CasoUsoRNAEnum.CUR01144.getCodigo(),
              MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO33.getCodigo(),
              parametros,
              solicitudCiu);
        } else {
          registrarLogValidacion(
              false,
              CasoUsoRNAEnum.CUR01144.getCodigo(),
              MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO31.getCodigo(),
              parametros,
              solicitudCiu);
        }
        respuesta.setExitoso(Boolean.FALSE);
        respuesta.setDescripcionRespuesta(mensaje.getDescripcionRespuesta());
        return respuesta;
      }
      // 6 retornar resultado de la validacion
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01144.getCodigo(), null, null, solicitudCiu);
      respuesta.setExitoso(Boolean.TRUE);
      respuesta.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      return respuesta;

    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  @Override
  public MensajeCargaOUT validarSolicitudDuplicada(Long solicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensaje = new MensajeCargaOUT();

    try {
      // 1 Obtener Solicitud normalizacon con el id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm =
          solicitudNormalizacionRepository.findBySolicitudCiudadanoId(solicitud);
      // 2 validar que exista la solicitud
      if (null == solicitudNorm) {
        return msjCargaOutSolPnvNoEncontrada(solicitud);
      }
      List<String> parametros = new ArrayList<>();
      // 3 obtener el id de la solicitud ciudadano
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 4 obtener la placa
      String placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 5 obtener solicitudes por placa
      List<SolicitudNormalizacionEntity> solicitudList =
          solicitudNormalizacionRepository.findByPlaca(placa);
      parametros.add(placa);
      // 6 valiudar si existen solicitudes con esa palca
      if (solicitudList.isEmpty()) {
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_NO_EXISTE_SOLICITUD + placa);
        return mensaje;
      }
      // 7 validar la cantidad de solicitudes en la que se encuentra una placa
      int cantRegistradas = 0;
      for (SolicitudNormalizacionEntity solNormalizaCargEntidad : solicitudList) {
        int estado = solNormalizaCargEntidad.getEstado().getId().intValue();
        if (estado == EstadosNormalizacionEnum.REGISTRADA.getCodigo()
            || estado == EstadosNormalizacionEnum.ACEPTADA.getCodigo()
            || estado == EstadosNormalizacionEnum.PENDIENTE_PAGO.getCodigo()
            || estado == EstadosNormalizacionEnum.APROBADA.getCodigo()
            || estado == EstadosNormalizacionEnum.DEVUELTA.getCodigo()
            || estado == EstadosNormalizacionEnum.SUSPENDIDA.getCodigo()) cantRegistradas++;
      }
      if (solicitudList.size() > 1 && cantRegistradas > 1) {
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR0622.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO28.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            ConstantesValidador.MSJ_EXISTE_MAS_DE_UNA_SOLICITUD + placa);
        return mensaje;
      }
      // 9 retornar el resultado de la validacion
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR0622.getCodigo(), null, null, solicitudCiu);
      mensaje.setExitoso(Boolean.TRUE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      return mensaje;
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  @Override
  public MensajeCargaOUT validarPropietarios(String nroPlaca, Long idSolicitud)
      throws ErrorGeneralException {
    List<Propietario> listaPropietarios =
        propietarioService.consultarPropietariosPorPlaca(nroPlaca);
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);
    if (Objects.isNull(listaPropietarios) || listaPropietarios.isEmpty()) {
      registrarLogValidacion(
          false,
          CasoUsoRNAEnum.CUR0695.getCodigo(),
          MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO34.getCodigo(),
          null,
          idSolicitud);
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.CONSULTA_PROPIETARIO_INACTIVO);
      mensaje.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      return mensaje;
    }
    List<Propietario> listaPropietariosNoAct =
        listaPropietarios.stream()
            .filter(propietario -> !propietario.getEstado().equals("ACTIVO"))
            .toList();
    if (!listaPropietariosNoAct.isEmpty()) {
      registrarLogValidacion(
          false,
          CasoUsoRNAEnum.CUR0695.getCodigo(),
          MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO34.getCodigo(),
          null,
          idSolicitud);
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.CONSULTA_PROPIETARIO_INACTIVO);
      mensaje.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      return mensaje;
    } else {
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR0695.getCodigo(), null, null, idSolicitud);
      mensaje.setExitoso(Boolean.TRUE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      mensaje.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
      return mensaje;
    }
  }

  private MensajeCargaOUT msjCargaOutSolPnvNoEncontrada(Long solicitud) {
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.FALSE);
    mensaje.setDescripcionRespuesta(
        ConstantesValidador.MSJ_NO_ENCUENTRA_PNVC_SOLICITUD + solicitud);
    return mensaje;
  }

  @Override
  public List<SolicitudesPNVCOut> getSolEstByPlaca(SolicitudesPNVCIn solicitudesPNVCIn)
      throws ErrorGeneralException {
    try {
      List<SolicitudesPNVCOut> solicitudes = new ArrayList<>();
      // 1 obtener solicitudes por placa
      List<SolicitudProcesoCiudadanoEntity> solicitudesCiudadano =
          solicitudCiudadanoService.getSolicitudesCiudadanasByPlaca(solicitudesPNVCIn.getPlaca());
      List<SolicitudNormalizacionEntity> solicitudesNorm;
      // 2 recorrer la lista de todas las solicitudes
      for (SolicitudProcesoCiudadanoEntity solicitudCiudadanoEntidad : solicitudesCiudadano) {
        Long idSolicitud = solicitudCiudadanoEntidad.getId();
        SolicitudesPNVCOut solicitudPNCOut = new SolicitudesPNVCOut();
        // 3 generar el objeto que se retornara
        solicitudesNorm =
            solicitudNormalizacionRepository.findByIdSolCiudEstados(
                idSolicitud, solicitudesPNVCIn.getEstados());

        if (!solicitudesNorm.isEmpty()) {
          for (SolicitudNormalizacionEntity solNormalizaCargEntidad : solicitudesNorm) {
            solicitudPNCOut.setIdSolicitudPNVC(solNormalizaCargEntidad.getId());
            solicitudPNCOut.setIdSolicitudCiudadano(idSolicitud);
            solicitudPNCOut.setEstadoSolicitud(solNormalizaCargEntidad.getEstado().getNombre());
            solicitudes.add(solicitudPNCOut);
          }
        }
      }
      return solicitudes;
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  /**
   * CUR01177-Validar vehículo en proceso de modernizacio.
   *
   * @param placa identificador de la solicitud
   * @param idSolicitud identificador de la solicitud
   * @return mensaje con respuesta de la validación
   */
  @Override
  public MensajeCargaOUT validarProcModernizacionActivo(String placa, Long idSolicitud)
      throws ErrorGeneralException {
    try {
      // FB1 Vehículo no esté en otra solicitud modernización con algún estado:
      // Disponibilidad pendiente, Aceptada, Devuelta, Disponibilidad existente o Aprobada
      List<SolicitudPMVCOut> solicitudesPMVC = solicitudPMVCPorPlacaEstadosTipoProceso(placa);
      SolicitudPMVCOut resultadoValidacionPostulaciones = validarPostulacionActiva(placa);
      if (solicitudesPMVC != null && resultadoValidacionPostulaciones != null) {
        if (!solicitudesPMVC.isEmpty()) {
          List<String> paramFA1 = new ArrayList<>();
          StringBuilder sbFA1 = new StringBuilder();

          for (SolicitudPMVCOut s : solicitudesPMVC) {
            sbFA1.append(s.getEstadoNombre()).append(", ");
          }
          sbFA1.setLength(sbFA1.lastIndexOf(","));

          paramFA1.add(placa);
          paramFA1.add(sbFA1.toString());
          paramFA1.add(MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO37.getCodigo().toString());
          MensajeCargaOUT mensajeOutFA1 =
              registrarLogValidacion(
                  false,
                  CasoUsoRNAEnum.CUR01177.getCodigo(),
                  MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO37.getCodigo(),
                  paramFA1,
                  idSolicitud);
          mensajeOutFA1.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
          mensajeOutFA1.setExitoso(false);
          return mensajeOutFA1;

        } else if (resultadoValidacionPostulaciones.getEstadosPostulaciones() != null
            && !resultadoValidacionPostulaciones.getEstadosPostulaciones().isEmpty()) {
          List<String> paramFA2 = new ArrayList<>();
          StringBuilder sbFA2 = new StringBuilder();

          for (String e : resultadoValidacionPostulaciones.getEstadosPostulaciones()) {
            sbFA2.append(e).append(", ");
          }
          sbFA2.setLength(sbFA2.lastIndexOf(","));

          paramFA2.add(placa);
          paramFA2.add(sbFA2.toString());
          paramFA2.add(MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO38.getCodigo().toString());
          MensajeCargaOUT mensajeOutFA2 =
              registrarLogValidacion(
                  false,
                  CasoUsoRNAEnum.CUR01177.getCodigo(),
                  MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO38.getCodigo(),
                  paramFA2,
                  idSolicitud);
          mensajeOutFA2.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());
          mensajeOutFA2.setExitoso(false);
          return mensajeOutFA2;
        }
      }
      /* Registro cuando la placa no se encuentra asociada a una solicitud de modernizacion: APROBADA, ACEPTADA, DEVUELTA,
      DISPONIBILIDAD EXISTENTE, DISPONIBILIDAD PENDIENTE ni en postulaciones en estados ACEPTADA, INCENTIVO RECONOCIDO,
       INCENTIVO PAGADO o DISPONIBILIDAD EXISTENTE*/
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01177.getCodigo(), null, null, idSolicitud);
      MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
      mensajeCargaOUT.setExitoso(true);
      mensajeCargaOUT.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
      return mensajeCargaOUT;

    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  private Date fechaPostulacionModernizacion(String placa) {
    Date fecha = null;
    List<SolicitudPMVCOut> modernizacion = solicitudPMVCPorPlacaEstadosTipoProceso(placa);
    SolicitudPMVCOut postulacion = validarPostulacionActiva(placa);

    try {
      if (postulacion != null && null != postulacion.getFechaSolicitud()) {
        fecha = FechaUtilidad.convertirStringToDate(postulacion.getFechaSolicitud());
        log.info("postulacion.getFechaSolicitud() {}", postulacion.getFechaSolicitud());
        return fecha;
      }
      if (!modernizacion.isEmpty() && null != modernizacion.get(0).getFechaSolicitud()) {
        fecha = FechaUtilidad.convertirStringToDate(modernizacion.get(0).getFechaSolicitud());
        log.info(
            "modernizacion.get(0).getFechaSolicitud() {}",
            modernizacion.get(0).getFechaSolicitud());
        return fecha;
      }

    } catch (Exception e) {
      log.info("Hubo un error al consultar las fechas de postulacion");
    }
    return fecha;
  }

  /**
   * Metodo para obtener solicitud modernizacion por placa, estados y tipo de proceso
   *
   * @param placa numero de placa del vehiculo
   * @return lista SolicitudPMVCOut
   */
  public List<SolicitudPMVCOut> solicitudPMVCPorPlacaEstadosTipoProceso(String placa) {

    ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn = new ConsultaSolicitudPMVCIn();
    List<String> estadosCodigos = new ArrayList<>();
    estadosCodigos.add(EstadosSolicitudPmvcEnum.DISPONIBILIDAD_PENDIENTE.getCodigo());
    estadosCodigos.add(EstadosSolicitudPmvcEnum.ACEPTADA.getCodigo());
    estadosCodigos.add(EstadosSolicitudPmvcEnum.DEVUELTA.getCodigo());
    estadosCodigos.add(EstadosSolicitudPmvcEnum.DISPONIBILIDAD_EXISTENTE.getCodigo());
    estadosCodigos.add(EstadosSolicitudPmvcEnum.APROBADA.getCodigo());

    List<String> tipoProceso = new ArrayList<>();
    tipoProceso.add(TiposProcesosSolicitudPMVCEnum.MODERNIZACION_VEHICULOS_DE_CARGA.getCodigo());
    consultaSolicitudPMVCIn.setPlaca(placa);
    consultaSolicitudPMVCIn.setEstados(estadosCodigos);
    consultaSolicitudPMVCIn.setTiposProcesos(tipoProceso);
    consultaSolicitudPMVCIn.setTiposProcesosId(
        Long.parseLong(
            TiposProcesosSolicitudPMVCEnum.MODERNIZACION_VEHICULOS_DE_CARGA.getCodigo()));

    return iSolicitudPmvcService.getSolicitudesPMVCPorPlacaEstadosTiposProceso(
        consultaSolicitudPMVCIn);
  }

  /**
   * Metodo para validar postulacion activa para modernizacion.
   *
   * @param placa numero de placa del vehiculo
   * @return SolicitudPMVCOut
   */
  public SolicitudPMVCOut validarPostulacionActiva(String placa) {

    ConsultaSolicitudPMVCIn consultaPostulacionPMVCIn = new ConsultaSolicitudPMVCIn();
    List<String> estadosPostulacion = new ArrayList<>();
    estadosPostulacion.add(EstadosSolicitudPmvcEnum.ACEPTADA.getNombre());
    estadosPostulacion.add(EstadosSolicitudPmvcEnum.INCENTIVO_RECONOCIDO.getNombre());
    estadosPostulacion.add(EstadosSolicitudPmvcEnum.INCENTIVO_PAGADO.getNombre());
    estadosPostulacion.add(EstadosSolicitudPmvcEnum.DISPONIBILIDAD_EXISTENTE.getNombre());
    consultaPostulacionPMVCIn.setPlaca(placa);
    consultaPostulacionPMVCIn.setEstados(estadosPostulacion);
    return validarPostulacionActiva(
        consultaPostulacionPMVCIn.getPlaca(), consultaPostulacionPMVCIn.getEstados());
  }

  /**
   * Metodo para consultar cuántas solicitudes de postulacion tiene un vehículo por placa y estados.
   * de solicitud
   *
   * @param nroPlaca Placa del vehículo.
   * @param estados Estados de postulaciones a consultar.
   * @return SolicitudPMVCOut
   */
  public SolicitudPMVCOut validarPostulacionActiva(String nroPlaca, List<String> estados) {
    String fechaRegis = null;
    Automotor automotor = automotorService.getByPlaca(nroPlaca);
    List<PostulacionHQEntity> postulaciones =
        postulacionHQRepository.validarPostulacionesHqRegistradas(
            automotor.getNroRegistro(), estados);
    SolicitudPMVCOut solicitudPMVCOut = new SolicitudPMVCOut();
    List<String> estadosPostulaciones = new ArrayList<>();
    for (PostulacionHQEntity p : postulaciones) {
      estadosPostulaciones.add(p.getEstadoPostulacion());
      fechaRegis = FechaUtilidad.convertirDateToStringSlash(p.getFechaPostulacion());
    }
    solicitudPMVCOut.setFechaSolicitud(fechaRegis);
    solicitudPMVCOut.setEstadosPostulaciones(estadosPostulaciones);
    return solicitudPMVCOut;
  }

  /**
   * CUR01221 Validar proceso registro inicial
   *
   * @param nroPlaca numero de placa
   * @param idSolicitud idSolicitud
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   * @throws ElementoNoEncontradoException en caso de no encontrar automotor por placa
   */
  @Override
  public MensajeCargaOUT validarRegInicial(String nroPlaca, Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    Automotor automotor = automotorService.getByPlaca(nroPlaca);

    MensajeCargaOUT mensajeOut = validarRegistroInicial(automotor.getNroRegistro());

    if (mensajeOut.getCodigoRespuesta().equals(CodigoRespuestaEnum.EXITOSO.toString())) {
      registrarLogValidacion(
          false,
          CasoUsoRNAEnum.CUR01221.getCodigo(),
          MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO44.getCodigo(),
          null,
          idSolicitud);
      return new MensajeCargaOUT(
          false, MessageFormat.format(ConstantesValidador.MSJ_PLACA_ASOCIADA, idSolicitud));
    } else {
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01221.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(true, ConstantesValidador.MSJ_REGISTRO_EXITOSO);
    }
  }

  private MensajeCargaOUT validarRegistroInicial(Long nroRegVeh)
      throws ElementoNoEncontradoException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();

    Automotor auto = automotorService.getByIdRegistro(nroRegVeh);
    List<SmRaCercumvehEntity> certificadosCumplimientoReq =
        cercumvehRepository.findByPlaca(auto.getPlaca());
    if (!certificadosCumplimientoReq.isEmpty()) {
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeOut.setExitoso(true);
      mensajeOut.setMensaje("Hay autorizaciones en registro inicial");
    } else {
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      mensajeOut.setMensaje("No hay una autorización en registro inicial");
    }

    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarCapacidadCarga(Long idSolicitud) throws ErrorGeneralException {

    List<String> parametros = new ArrayList<>();
    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);
    mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);

    try {
      // 1 Obtener Solicitud normalizacion por id de la solicitud padre
      SolicitudNormalizacionEntity solicitudNorm =
          solicitudNormalizacionRepository.findBySolicitudCiudadanoId(idSolicitud);
      // 2 retornar mensaje cuando no se encuentra la solicitud
      if (null == solicitudNorm) {
        return msjCargaOutSolPnvNoEncontrada(idSolicitud);
      }
      // esta validacion esta en el grupo de validaciones basicas pero solo es para caucion para los
      // demas seria exitosa
      if (!solicitudNorm
          .getSolicitudCiudadano()
          .getSubTipoProceso()
          .getCodigo()
          .equals("NORMA_CAUCION")) {
        mensaje.setExitoso(Boolean.TRUE);
        mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
        return mensaje;
      }

      // 3 obtener id solcitud cuidadano
      Long solicitudCiu = solicitudNorm.getSolicitudCiudadano().getId();
      // 4 obtener placa
      String placa = solicitudNorm.getSolicitudCiudadano().getPlaca();
      // 5 obtener automotor
      Automotor automotor = automotorService.getByPlaca(placa);
      if (automotor == null) {
        log.info(
            MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA, idSolicitud),
            placa);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_PLACA + placa);
        return mensaje;
      }

      // 6 obtener fecha de registro del vehiculo
      Date fechaRegistroVehiculo =
          FechaUtilidad.convertirStringToDateShort(automotor.getFechaRegistro());

      // 7 obtener fecha de inicio para validar pago caucion por capacidad de carga
      ComConstanteEntity consIni =
          comConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
              ConstantesValidador.FECHAINICIO_VALIDA_CAUCION);
      if (consIni == null) {
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR00340.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO112.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            "La constante "
                + ConstantesValidador.FECHAINICIO_VALIDA_CAUCION
                + " no se encuentra parametrizada en el sistema");
        return mensaje;
      }
      Date rango2005 = FechaUtilidad.convertirStringToDateShort(consIni.getValor());

      // 8 obtener fecha fin para validar pago caucion por capacidad de carga
      ComConstanteEntity consFin =
          comConstanteService.consultarConstante(
              ConstantesValidador.CONSTANTES_GRUPO_NORMALIZACION,
              ConstantesValidador.FECHAFIN_VALIDA_CAUCION);
      if (consFin == null) {
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR00340.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO112.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        mensaje.setDescripcionRespuesta(
            "La constante "
                + ConstantesValidador.FECHAFIN_VALIDA_CAUCION
                + " no se encuentra parametrizada en el sistema");
        return mensaje;
      }
      Date rango2009 = FechaUtilidad.convertirStringToDateShort(consFin.getValor());

      // 9 validar registro en rango de fechas
      boolean exitoso = FechaUtilidad.fechaEnRangos(fechaRegistroVehiculo, rango2005, rango2009);

      // 10 si se encuentra en el rango de fechas se evalua la clase de vehiculo y la configuracion
      if (Boolean.TRUE.booleanValue() == exitoso) {
        return existeCapacidadCarga(automotor, solicitudCiu);
      }
      return mensaje;
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  private MensajeCargaOUT existeCapacidadCarga(Automotor automotor, Long solicitudCiu)
      throws ErrorGeneralException {

    MensajeCargaOUT mensaje = new MensajeCargaOUT();
    mensaje.setExitoso(Boolean.TRUE);
    mensaje.setDescripcionRespuesta(ConstantesValidador.MSJ_VALIDACION_EXITOSA);
    List<String> parametros = new ArrayList<>();

    // Consulta ejes del vehículo
    String ejes = valoresFTHoRNA(automotor.getNroRegistro(), ConstantesValidador.FTH_ITEM_EJES);
    if (ejes == null || ejes.isEmpty()) {
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(ConstantesValidador.PNVC_MJS_ERROR_INFOTEC_EJES);
      return mensaje;
    }

    MensajeCargaOUT configuracion =
        generalService.getConfiguracion(
            Short.parseShort(ejes), automotor.getClaseVehiculo().getId());
    if (!configuracion.isExitoso()) {
      mensaje.setExitoso(Boolean.FALSE);
      mensaje.setDescripcionRespuesta(
          MessageFormat.format(
              ConstantesValidador.PNVC_MJS_ERROR_CLASE_VEHICULO, automotor.getPlaca()));
      return mensaje;
    }

    // 11 si la clase del vehiculo es Camion o volqueta y la configuracion es 2 es obligatorio que
    // tenga
    // configurada la capacidad de carga
    if ((automotor.getClaseVehiculo().getId() == 4 || automotor.getClaseVehiculo().getId() == 42)
        && configuracion.getDescripcionRespuesta().equals("2")) {
      String capacidadCarga =
          valoresFTHoRNA(automotor.getNroRegistro(), ConstantesValidador.FTH_ITEM_CAPACIDAD_CARGA);
      if (capacidadCarga != null && !capacidadCarga.isEmpty()) {
        registrarLogValidacion(true, CasoUsoRNAEnum.CUR00340.getCodigo(), null, null, solicitudCiu);
        return mensaje;
      } else {
        parametros.add(automotor.getPlaca());
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR00340.getCodigo(),
            MotivoRechazoPnvcEnum.PNVC_MOTIVO_RECHAZO112.getCodigo(),
            parametros,
            solicitudCiu);
        mensaje.setExitoso(Boolean.FALSE);
        return mensaje;
      }
    }
    return mensaje;
  }

  public String valoresFTHoRNA(Long idvehiculo, Long item) throws ErrorGeneralException {

    String valor = fthService.getValorItem(idvehiculo, item);

    if (valor == null || valor.isEmpty()) {
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 =
          infoTecnicaAutomService.consultarInfoTecnica(idvehiculo);

      if (item.equals(ConstantesValidador.FTH_ITEM_CAPACIDAD_CARGA)) {
        if (consultarInfoTecnicaOut1.getCapacidadCarga() != null) {
          valor = (String.valueOf(consultarInfoTecnicaOut1.getCapacidadCarga().intValue()));
        }
      } else {
        if (consultarInfoTecnicaOut1.getEjes() != null) {
          valor = (String.valueOf(consultarInfoTecnicaOut1.getEjes().intValue()));
        }
      }
    }
    return valor;
  }
}
