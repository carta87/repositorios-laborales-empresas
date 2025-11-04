package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.automotor.utilities.FechaUtil;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.LogValidaEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.utilidades.dto.LogValidacionIn;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ParametroClaveRepository;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.IParametroClaveService;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.rna.carga.validador.dto.DatosPersonaIVACREI;
import co.gov.runt.rna.carga.validador.dto.RespuestaValDIANDTO;
import co.gov.runt.rna.carga.validador.enums.CasoUsoIvaCreiEnum;
import co.gov.runt.rna.carga.validador.enums.MensajesComunesIvaCreiEnum;
import co.gov.runt.rna.carga.validador.enums.MotivoRechazoIvaCreiEnum;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.jpa.repository.AutomotorNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.PersonaNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.PostulacionCreiNativoRepository;
import co.gov.runt.rna.carga.validador.service.IValidacionIvacreiService;
import co.gov.runt.rna.carga.validador.service.IValidarPersonaDianService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import java.text.MessageFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Implementación de validaciones IVACREI */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionIvacreiService implements IValidacionIvacreiService {

  private final ISolicitudCiudadanoService iSolicitudCiudadanoService;
  private final AutomotorNativoRepository automotorNativoRepository;
  private final ILogValidacionService iLogValidacionService;
  private final PostulacionCreiNativoRepository postulacionCreiNativoRepository;
  private final ParametroClaveRepository parametroClaveRepository;
  private final IParametroClaveService iParametroClaveService;
  private final PersonaNativoRepository personaNativoRepository;
  private final IValidarPersonaDianService iValidarPersonaDianService;

  @Override
  public MensajeCargaOUT validarPropietarios(Long solicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01308.getCodigo());
    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    if (solicitudCiudadano.getPlaca() == null) {
      parametros.add(solicitud.toString());
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
      logValida.setCodigoMotivoRechazo(MotivoRechazoIvaCreiEnum.SOLICITUD_SIN_PLACA.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01308.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      return mensajeOut;
    }
    String valida = ConstantesValidador.VAR_VALIDACION_EXITOSA;
    String validaExisteProp =
        automotorNativoRepository.validarExisteProp(solicitudCiudadano.getPlaca());
    if (valida.equals(validaExisteProp)) {

      if (solicitudCiudadano.getPersonaCrei() == null) {
        mensajeOut.setExitoso(false);
        return mensajeOut;
      }

      String tipDocum = solicitudCiudadano.getPersonaCrei().getTipoDoc();
      String numDocum = solicitudCiudadano.getPersonaCrei().getNumeroDoc();
      String validaPerteneceProp =
          automotorNativoRepository.validarPerteneceProp(
              solicitudCiudadano.getPlaca(), tipDocum, numDocum);
      if (valida.equals(validaPerteneceProp)) {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
        iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        mensajeOut.setExitoso(true);
      } else {
        parametros.add(tipDocum);
        parametros.add(numDocum);
        parametros.add(solicitudCiudadano.getPlaca());
        logValida.setCodigoMotivoRechazo(
            MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_PERTENECE_PROP.getCodigo());
        logValida.setParametros(parametros);
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
      }
    } else {
      parametros.add(solicitudCiudadano.getPlaca());
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_EXISTE_PROP.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
    }
    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarPostulacionIvacrei(Long solicitud) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    if (solicitudCiudadano != null) {
      if (solicitudCiudadano.getPlaca() == null) {
        mensajeCargaOUT.setExitoso(false);
        mensajeCargaOUT.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeCargaOUT.setDescripcionRespuesta(ConstantesValidador.MSJ_NO_HAY_CREI_EXCLUSION);
        return mensajeCargaOUT;
      }
    } else {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    String postulacionCrei =
        postulacionCreiNativoRepository.consutarPostulacionCrei(solicitudCiudadano.getPlaca());
    if (postulacionCrei != null) {
      mensajeCargaOUT.setExitoso(true);
      mensajeCargaOUT.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
      mensajeCargaOUT.setDescripcionRespuesta(postulacionCrei);
      return mensajeCargaOUT;
    } else {
      mensajeCargaOUT.setExitoso(false);
      mensajeCargaOUT.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeCargaOUT.setDescripcionRespuesta(ConstantesValidador.MSJ_NO_HAY_CREI_EXCLUSION);
      return mensajeCargaOUT;
    }
  }

  @Override
  public MensajeCargaOUT validarEstadoVehiculo(Long solicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01307.getCodigo());
    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01307.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      return mensajeOut;
    }
    String valida = ConstantesValidador.VAR_VALIDACION_EXITOSA;
    String validacion =
        automotorNativoRepository.validarEstadoVehiculo(solicitudCiudadano.getPlaca());
    if (valida.equals(validacion)) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
      logValida.setCodigoValidacion(CasoUsoIvaCreiEnum.CUR01307.getCodigo());
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
      mensajeOut.setExitoso(true);
    } else {
      String estadoVehiculo =
          automotorNativoRepository.obtenerEstadoVehiculo(solicitudCiudadano.getPlaca());
      List<String> parametros = new ArrayList<>();
      parametros.add(solicitudCiudadano.getPlaca());
      parametros.add(estadoVehiculo);
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_VEHICULO_ACTIVO.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
    }
    return mensajeOut;
  }

  /**
   * Metodo para validar la TO del vehículo de la solicitud
   *
   * @param idSolicitud identificador solicitud
   * @return MensajeCargaOUT
   */
  @Override
  public MensajeCargaOUT validarTO(Long idSolicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeCargaOUT.setFecha(FechaUtil.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(idSolicitud, CasoUsoIvaCreiEnum.CUR01315.getCodigo());

    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(idSolicitud);
    }

    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(idSolicitud, CasoUsoIvaCreiEnum.CUR01315.getCodigo());
      mensajeCargaOUT.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeCargaOUT.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeCargaOUT.setExitoso(false);
      return mensajeCargaOUT;
    }

    ParametroClaveEntity parametroSistema =
        parametroClaveRepository.findByClave(
            ConstantesValidador.CANTIDAD_DIAS_ANTERIORES_PARA_VALIDAR_TO);
    String validaTo =
        automotorNativoRepository.consultarTotalTOPorPlaca(
            solicitudCiudadano.getPlaca(), Integer.parseInt(parametroSistema.getValor()));

    if (ConstantesValidador.VAR_VALIDACION_EXITOSA.equals(validaTo)) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
      iLogValidacionService.registrarLogValidador(logValida);
      mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeCargaOUT.setExitoso(true);
    } else {
      parametros.add(solicitudCiudadano.getPlaca());
      mensajeCargaOUT.setExitoso(false);
      if (!validarExisteLogRechazoTO(idSolicitud)) {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_TO.getCodigo());
        logValida.setParametros(parametros);
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeCargaOUT.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeCargaOUT.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      } else {
        mensajeCargaOUT.setMensaje(
            MessageFormat.format(
                ConstantesValidador.MSJ_AUT_SIN_TO, solicitudCiudadano.getPlaca()));
      }
    }
    return mensajeCargaOUT;
  }

  /**
   * Método para validar el tipo de servicio del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @Override
  public MensajeCargaOUT validarTipoServicio(Long idSolicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);

    LogValidacionIn logValida =
        obtenerLogValidaIn(idSolicitud, CasoUsoIvaCreiEnum.CUR01309.getCodigo());

    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(idSolicitud);
    }

    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(idSolicitud, CasoUsoIvaCreiEnum.CUR01309.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      return mensajeOut;
    }

    String validaServicio =
        automotorNativoRepository.validarTipoServicio(solicitudCiudadano.getPlaca());

    if (ConstantesValidador.VAR_VALIDACION_EXITOSA.equals(validaServicio)) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
      iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeOut.setExitoso(true);
    } else {
      parametros.add(solicitudCiudadano.getPlaca());
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_TIPO_SERVICIO.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
    }
    return mensajeOut;
  }

  /**
   * Método para validar la modalidad del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @Override
  public MensajeCargaOUT validarModalidad(Long idSolicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);

    LogValidacionIn logValida =
        obtenerLogValidaIn(idSolicitud, CasoUsoIvaCreiEnum.CUR01310.getCodigo());

    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(idSolicitud);
    }

    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(idSolicitud, CasoUsoIvaCreiEnum.CUR01310.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      return mensajeOut;
    }

    String validaModalidad =
        automotorNativoRepository.validarModalidadServicio(solicitudCiudadano.getPlaca());
    if (ConstantesValidador.VAR_VALIDACION_EXITOSA.equals(validaModalidad)) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
      iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeOut.setExitoso(true);
    } else {

      parametros.add(solicitudCiudadano.getPlaca());
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_MODALIDAD.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
    }

    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarMaxBeneficios(Long solicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();
    boolean error = false;

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01313.getCodigo());

    if (solicitudCiudadano != null) {
      if (solicitudCiudadano.getPlaca() == null) {

        MensajeCargaOUT respVal =
            registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01313.getCodigo());
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        return mensajeOut;
      }

      List<String> propActivos =
          automotorNativoRepository.obtenerPropietariosActivos(solicitudCiudadano.getPlaca());
      ParametroClaveEntity parametrosistema =
          iParametroClaveService.obtenerPorClave(ConstantesValidador.MAX_BENEFICIOS_IVA_CREI);
      StringBuilder documError = new StringBuilder();

      for (String idProp : propActivos) {
        String maxBenefProp = automotorNativoRepository.cantidadMaxBeneficios(idProp);

        if (Integer.parseInt(parametrosistema.getValor()) < Integer.parseInt(maxBenefProp)) {
          DatosPersonaIVACREI datosPersona = personaNativoRepository.consultarPersona(idProp);
          documError.append(datosPersona.getTipoDocumento()).append(", ");
          documError.append(datosPersona.getNumDocumento()).append(", ");
          error = true;
        }
      }
      if (error) {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(
            MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_MAX_BENEF.getCodigo());
        logValida.setParametros(parametros);
        parametros.add(documError.toString());
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);

        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
      } else {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
        mensajeOut = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        mensajeOut.setExitoso(true);
      }
    } else {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    return mensajeOut;
  }

  /**
   * Método para validar la clase y grupo del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @Override
  public MensajeCargaOUT validarClaseGrupo(Long idSolicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(idSolicitud, CasoUsoIvaCreiEnum.CUR01311.getCodigo());

    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(idSolicitud);
    }

    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(idSolicitud, CasoUsoIvaCreiEnum.CUR01311.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      return mensajeOut;
    }

    String validaClaseGrupo =
        automotorNativoRepository.validarClaseGrupo(solicitudCiudadano.getPlaca());

    if (ConstantesValidador.VAR_VALIDACION_EXITOSA.equals(validaClaseGrupo)) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
      iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      mensajeOut.setExitoso(true);
    } else {
      parametros.add(solicitudCiudadano.getPlaca());
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_CLASE_GRUPO.getCodigo());
      logValida.setParametros(parametros);
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
    }

    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarMaxVehiculosCreiPasajerosMatriculaCancelada(Long solicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01338.getCodigo());

    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());

    if (solicitudCiudadano != null) {
      // 1.	El sistema con el nomero de solicitud recibido como dato de entrada, recupera el nomero
      // de placa del vehoculo.
      if (solicitudCiudadano.getPlaca() != null) {

        if (validarMaxVehiculosCrei(solicitudCiudadano, logValida, mensajeOut)) {
          return mensajeOut;
        }
        // 6.	El sistema registra en el log el resultado de la validacion exitosa con los siguientes
        // datos
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
        mensajeOut = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        mensajeOut.setExitoso(true);

      } else {
        MensajeCargaOUT respVal =
            registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01338.getCodigo());
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        return mensajeOut;
      }
    } else {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    return mensajeOut;
  }

  private boolean validarMaxVehiculosCrei(
      SolicitudProcesoCiudadanoEntity solicitudCiudadano,
      LogValidacionIn logValida,
      MensajeCargaOUT mensajeOut)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    List<String> parametros = new ArrayList<>();
    int vehiculoCancelado = 1;
    StringBuilder documError = new StringBuilder();
    ParametroClaveEntity valorMaximo =
        iParametroClaveService.obtenerPorClave(
            ConstantesValidador.MAX_VEHICULOS_PROP_IVA_CREI_PASAJEROS);
    List<String> propActivos =
        automotorNativoRepository.obtenerPropietariosActivos(solicitudCiudadano.getPlaca());

    for (String idProp : propActivos) {
      String maxVehiProp =
          automotorNativoRepository.validarMaxVehiculosCREIPasajerosMatriculaCancelada(idProp);
      int maximoVehiculosPropietario = 0;

      // 4. El sistema para cada uno de los tipos y nomero de documentos suma la cantidad de
      // vehoculos recuperada en el paso anterior.
      if (maxVehiProp != null) {
        maximoVehiculosPropietario = Integer.parseInt(maxVehiProp);
      }
      maximoVehiculosPropietario = maximoVehiculosPropietario + vehiculoCancelado;
      DatosPersonaIVACREI datosPersona = personaNativoRepository.consultarPersona(idProp);
      if (datosPersona != null) {
        documError.append(datosPersona.getTipoDocumento()).append(", ");
        documError.append(datosPersona.getNumDocumento()).append(", ");
      }
      log.error(
          "validarMaxVehiculosCreiPasajerosMatriculaCancelada idProp "
              + idProp
              + " num orig "
              + maxVehiProp
              + " num "
              + maximoVehiculosPropietario);
      if (valorMaximo != null && maximoVehiculosPropietario > Integer.parseInt(valorMaximo.getValor())) {
        // 5-1.	El sistema registra en el log el resultado de la validacion fallida con los
        // siguientes datos:
        //    Nomero de solicitud: Nomero de solicitud recibido como dato de entrada.
        //    Fecha del sistema: Fecha en que se ejecuto la validacion en formato (DDMMAAAA
        // -24HH:MM:SS).
        //    Codigo de la validacion: Identificador del caso de uso.
        //    Resultado de la validacion: Validacion fallida
        //    Codigo de la causal de rechazo: Causal de Rechazo
        //    Descripcion de la causal: El o los propietarios identificados con documento: <<tipo de
        // documento>> <<nro. de documento>>, supera el nomero de vehoculos permitidos para el
        // beneficio IVA CREI Pasajeros.
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(
            MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_MAX_VEHIC_PASAJEROS.getCodigo());
        logValida.setParametros(parametros);
        parametros.add(documError.toString());

        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
        return true;
      }
    }
    return false;
  }

  @Override
  public MensajeCargaOUT validarEstadoVehiculoMatriculaCancelada(Long solicitud)
      throws ErrorGeneralException {
    // 1.	Con el nomero de solicitud recibido como dato de entrada, el sistema recupera el nomero de
    // placa del vehoculo.
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));

    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01339.getCodigo());
    List<String> parametros = new ArrayList<>();
    if (solicitudCiudadano != null) {
      if (solicitudCiudadano.getPlaca() != null) {
        // 2.El sistema con el nomero de placa recuperado en el paso anterior valida que el vehoculo
        // se encuentre en estado CANCELADO
        //  con motivo de cancelacion 'Desintegracion Fosica Total'.
        String validaEstado =
            automotorNativoRepository.validarEstadoVehiculoCancelada(solicitudCiudadano.getPlaca());
        if (Integer.parseInt(validaEstado) > 0) {
          // 3.	El sistema registra en el log el resultado de la validacion exitoso con los
          // siguientes datos:
          logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
          mensajeOut = iLogValidacionService.registrarLogValidador(logValida);
          mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
          mensajeOut.setExitoso(true);
        } else {
          // 1.	El sistema registra en el log el resultado de la validaci1n fallido con los
          // siguientes datos
          // Numero de solicitud: n1mero de solicitud recibido como dato de entrada.
          // Fecha del sistema: fecha en la que se ejecut1 la validaci1n en formato (DDMMAAAA
          // -24HH:MM:SS).
          // C1digo de la validaci1n: Identificador del caso de uso.
          // Resultado de la validaci1n: Validaci1n fallida.
          // C1digo de la causal de rechazo: c1digo de la causal de rechazo.
          // Descripci1n de la causal: El veh1culo con n1mero de placa <<Nro. placa>> no se
          // encuentra en estado CANCELADO o su motivo de cancelaci1n no corresponde con
          // 'Desintegraci1n F1sica Total', por lo cual no es permitido para realizar este proceso.
          // Si tiene alguna inquietud, por favor dirigirse al Organismo de Tr1nsito donde se
          // encuentra matriculado.
          logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
          logValida.setCodigoMotivoRechazo(
              MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_MAX_ESTADO_MATRICULA_CANCELADA.getCodigo());
          parametros.add(solicitudCiudadano.getPlaca());
          logValida.setParametros(parametros);
          MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);

          mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
          mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
          mensajeOut.setMensaje(respVal.getMensaje());
          mensajeOut.setExitoso(false);
        }
      } else {
        MensajeCargaOUT respVal =
            registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01339.getCodigo());
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        return mensajeOut;
      }
    } else {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarMaxVehiculos(Long idSolicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    String causal;
    List<String> parametros = new ArrayList<>();
    Boolean error = false;
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(idSolicitud);
    LogValidacionIn logValida =
        obtenerLogValidaIn(idSolicitud, CasoUsoIvaCreiEnum.CUR01312.getCodigo());
    if (Objects.isNull(solicitudCiudadano)) {
      return msjCargaOutSolicitudNoEncontrada(idSolicitud);
    }
    if (solicitudCiudadano.getPlaca() == null) {
      MensajeCargaOUT respVal =
          registrarSolicitudSinPlaca(idSolicitud, CasoUsoIvaCreiEnum.CUR01312.getCodigo());
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      mensajeOut.setExitoso(false);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      return mensajeOut;
    }
    List<String> propActivos =
        automotorNativoRepository.consultarPropActivos(solicitudCiudadano.getPlaca());
    ParametroClaveEntity parametrosSistema =
        parametroClaveRepository.findByClave(ConstantesValidador.MAX_VEHICULOS_PROP_IVA_CREI);
    StringBuilder documError = new StringBuilder();
    for (String idProp : propActivos) {
      String maxVehiProp = automotorNativoRepository.validaMaxPropiedad(idProp);
      if (Integer.parseInt(parametrosSistema.getValor()) < Integer.parseInt(maxVehiProp)) {
        DatosPersonaIVACREI datosPersona = personaNativoRepository.consultarPersona(idProp);
        documError.append(datosPersona.getTipoDocumento()).append(", ");
        documError.append(datosPersona.getNumDocumento()).append(", ");
        error = true;
      }
    }
    if (Boolean.TRUE.equals(error)) {
      logValida.setCodigoMotivoRechazo(
          MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_MAX_VEHIC.getCodigo());
      parametros.add(documError.toString());
      logValida.setResultadoValidacion(CodigoRespuestaEnum.FALLIDO.toString());
      logValida.setParametros(parametros);
      logValida.setIdSolicitud(idSolicitud);
      MensajeCargaOUT respuesta = iLogValidacionService.registrarLogValidador(logValida);
      causal = respuesta.getMensaje();
      mensajeOut.setExitoso(false);
      mensajeOut.setMensaje(causal);
    } else {
      mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
      logValida.setResultadoValidacion(CodigoRespuestaEnum.EXITOSO.toString());
      logValida.setIdSolicitud(idSolicitud);
      iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setExitoso(true);
    }
    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarOtrasSolicitudes(Long solicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();
    LogValidacionIn logValida =
        obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01283.getCodigo());

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

    if (solicitudCiudadano != null) {
      if (solicitudCiudadano.getPlaca() == null) {
        MensajeCargaOUT respVal =
            registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01283.getCodigo());
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
        return mensajeOut;
      }

      String valida = ConstantesValidador.VAR_VALIDACION_EXITOSA;
      String validaOtrasSolic =
          automotorNativoRepository.validarOtrasSolicitudes(
              solicitudCiudadano.getPlaca(), solicitud.toString());

      if (valida.equals(validaOtrasSolic)) {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSO.getValor());
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        mensajeOut.setExitoso(true);

      } else {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(
            MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_OTRAS_SOLIC.getCodigo());
        logValida.setParametros(parametros);
        parametros.add(solicitudCiudadano.getPlaca());
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
      }

    } else {
      return msjCargaOutSolicitudNoEncontrada(solicitud);
    }
    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarRutDian(Long solicitud) throws ErrorGeneralException, ElementoNoEncontradoException {

    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    List<String> parametros = new ArrayList<>();
    boolean valDian = true;
    boolean valDianNoValido = false;

    ParametroClaveEntity validacionRutDian = iParametroClaveService.obtenerPorClave(ConstantesValidador.VALIDACION_RUT_DIAN);
    LogValidacionIn logValida = obtenerLogValidaIn(solicitud, CasoUsoIvaCreiEnum.CUR01314.getCodigo());

    if (validacionRutDian!= null && validacionRutDian.getValor().equals(ConstantesValidador.VALOR_SI)) {

      SolicitudProcesoCiudadanoEntity solicitudCiudadano = iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

      if (solicitudCiudadano == null) {
        return msjCargaOutSolicitudNoEncontrada(solicitud);
      }

      if (solicitudCiudadano.getPlaca() == null) {
        MensajeCargaOUT respVal = registrarSolicitudSinPlaca(solicitud, CasoUsoIvaCreiEnum.CUR01314.getCodigo());
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
        return mensajeOut;
      }

      List<String> propActivos = automotorNativoRepository.obtenerPropietariosActivos(solicitudCiudadano.getPlaca());
      StringBuilder documError = new StringBuilder();

      for (String idProp : propActivos) {
        DatosPersonaIVACREI datosPersona = personaNativoRepository.consultarPersona(idProp);
        RespuestaValDIANDTO respuestaDian = iValidarPersonaDianService.validarPersonaAnteDian(datosPersona.getTipoDocumento(), datosPersona.getNumDocumento());

        if (ConstantesValidador.NO_EXISTE.equals(respuestaDian.getMensaje())) {
          documError.append(datosPersona.getTipoDocumento()).append(", ");
          documError.append(datosPersona.getNumDocumento()).append(", ");
          valDian = false;
        }

        if (ConstantesValidador.NO_VALIDO.equals(respuestaDian.getMensaje())) {
          valDian = false;
          valDianNoValido = true;
          break;
        }
      }
      return procesarResultadoValidacion(valDian, valDianNoValido, logValida, parametros, documError, mensajeOut);
    }
    return mensajeOut;
  }

  private MensajeCargaOUT procesarResultadoValidacion(boolean valDian, boolean valDianNoValido, LogValidacionIn logValida, List<String> parametros, StringBuilder documError, MensajeCargaOUT mensajeOut) throws ErrorGeneralException, ElementoNoEncontradoException {
    if (valDian) {
      logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSO.getValor());
      MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
      mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
      mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
      mensajeOut.setMensaje(MensajesComunesIvaCreiEnum.VALIDACION_DIAN_OK.getDescripcion());
      mensajeOut.setExitoso(true);
    } else {
      if (valDianNoValido) {
        mensajeOut.setCodigoRespuesta("Errada");
        mensajeOut.setMensaje("Señor usuario en estos momentos su solicitud quedará pendiente por validación en la DIAN.");
      } else {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(MotivoRechazoIvaCreiEnum.IVACREI_VALIDAR_RUT_DIAN_2.getCodigo());
        logValida.setParametros(parametros);
        parametros.add(documError.toString());
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);
        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setMensaje(respVal.getMensaje());
        mensajeOut.setExitoso(false);
      }
    }
    return mensajeOut;
  }

  private MensajeCargaOUT registrarSolicitudSinPlaca(Long solicitud, String casoUso)
      throws ErrorGeneralException {
    List<String> parametros = new ArrayList<>();
    parametros.add(solicitud.toString());
    LogValidacionIn logValida = new LogValidacionIn();
    logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
    logValida.setCodigoValidacion(casoUso);
    logValida.setCodigoMotivoRechazo(MotivoRechazoIvaCreiEnum.SOLICITUD_SIN_PLACA.getCodigo());
    logValida.setParametros(parametros);
    logValida.setIdSolicitud(solicitud);
    return iLogValidacionService.registrarLogValidador(logValida);
  }

  private LogValidacionIn obtenerLogValidaIn(Long solicitud, String codigoValidacion) {
    LogValidacionIn logValida = new LogValidacionIn();
    logValida.setIdSolicitud(solicitud);
    logValida.setCodigoValidacion(codigoValidacion);
    return logValida;
  }

  private MensajeCargaOUT msjCargaOutSolicitudNoEncontrada(Long solicitud) {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    String err = MessageFormat.format(ConstantesValidador.ERROR_NO_SOLICITUD, solicitud);
    log.error(err);
    mensajeCargaOUT.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
    mensajeCargaOUT.setDescripcionRespuesta(err);
    mensajeCargaOUT.setExitoso(false);
    return mensajeCargaOUT;
  }

  private boolean validarExisteLogRechazoTO(Long idSolicitud) {
    List<LogValidaEntity> listaRechazo = iLogValidacionService.obtenerMotivosRechazo(idSolicitud);
    return listaRechazo.stream()
        .anyMatch(logValida -> (logValida.getDescripcion().contains("en la bases de datos RUNT.")));
  }
}
