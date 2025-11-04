package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHConItemsIn;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHIContemsOut;
import co.gov.runt.rna.carga.automotor.dto.fth.ConsultarFTHOut;
import co.gov.runt.rna.carga.automotor.dto.infotecnica.ConsultarInfoTecnicaOut;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.rna.carga.automotor.service.IFthService;
import co.gov.runt.rna.carga.automotor.service.IInfoTecnicaAutomService;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.utilidades.dto.LogValidacionIn;
import co.gov.runt.rna.carga.utilidades.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.ParametroClaveRepository;
import co.gov.runt.rna.carga.utilidades.service.ICertificadoDesintFisicaService;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudCiudadanoService;
import co.gov.runt.rna.carga.validador.enums.CasoUsoIvaCreiEnum;
import co.gov.runt.rna.carga.validador.enums.ConstantesKeysPmvcEnum;
import co.gov.runt.rna.carga.validador.enums.MotivoRechazoIvaCreiEnum;
import co.gov.runt.rna.carga.validador.enums.ResultadoLogValidaEnum;
import co.gov.runt.rna.carga.validador.jpa.repository.AutomotorNativoRepository;
import co.gov.runt.rna.carga.validador.jpa.repository.ValCargaExceptuadaRepository;
import co.gov.runt.rna.carga.validador.service.IValidacionCargaExceptuadaService;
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
public class ValidacionCargaExceptuadaService implements IValidacionCargaExceptuadaService {

  private final ISolicitudCiudadanoService iSolicitudCiudadanoService;
  private final ValCargaExceptuadaRepository valCargaExceptuadaRepository;
  private final ILogValidacionService iLogValidacionService;
  private final IFthService iFthService;
  private final ParametroClaveRepository parametroSistemaRepository;
  private final IComConstanteService comConstanteService;
  private final IAutomotorService iAutomotorService;
  private final IInfoTecnicaAutomService iInfoTecnicaAutomService;
  private final ICertificadoDesintFisicaService certificadoDesintFisicaService;
  private final AutomotorNativoRepository automotorNativoRepository;

  @Override
  public MensajeCargaOUT validarOtrasSolicitudesCargExc(Long solicitud)
      throws ErrorGeneralException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

    if (solicitudCiudadano != null) {
      String validaOtrasSolic =
          valCargaExceptuadaRepository.validaOtrasSolicitudes(
              solicitudCiudadano.getPlaca(), solicitud);

      LogValidacionIn logValida = obtenerLogValidaIn(solicitud);

      if ("0".equals(validaOtrasSolic)) {
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.EXITOSA.getValor());
        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);

        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.EXITOSO.toString());
        mensajeOut.setExitoso(true);
      } else {
        List<String> parametros = new ArrayList<>();
        parametros.add(solicitudCiudadano.getPlaca());
        logValida.setResultadoValidacion(ResultadoLogValidaEnum.FALLIDA.getValor());
        logValida.setCodigoMotivoRechazo(
            MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_OTRAS_SOLIC.getCodigo());
        logValida.setParametros(parametros);

        MensajeCargaOUT respVal = iLogValidacionService.registrarLogValidador(logValida);

        mensajeOut.setDescripcionRespuesta(respVal.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
      }

    } else {
      String err = MessageFormat.format(ConstantesValidador.ERROR_NO_SOLICITUD, solicitud);
      log.error(err);
      mensajeOut.setDescripcionRespuesta(err);
      mensajeOut.setExitoso(false);
    }

    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarEstadoCargExc(Long solicitud) {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));

    try {
      validarSolicitud(solicitud, mensajeOut);
    } catch (ElementoNoEncontradoException | ErrorGeneralException e) {
      log.error(e.getMessage());
      mensajeOut.setDescripcionRespuesta(e.getMessage());
      mensajeOut.setExitoso(false);
    }

    return mensajeOut;
  }

  private void validarSolicitud(Long solicitud, MensajeCargaOUT mensajeOut)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

    if (solicitudCiudadano == null) {
      String err = MessageFormat.format(ConstantesValidador.ERROR_NO_SOLICITUD, solicitud);
      log.error(err);
      mensajeOut.setDescripcionRespuesta(err);
      mensajeOut.setExitoso(false);
      return;
    }

    if (solicitudCiudadano.getPlaca() == null) {
      String codigoCausal = MotivoRechazoIvaCreiEnum.SOLICITUD_SIN_PLACA.getCodigo();
      List<String> parametros = Collections.singletonList(solicitud.toString());
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    Automotor automotor = iAutomotorService.getByPlaca(solicitudCiudadano.getPlaca());
    ParametroClaveEntity parametroSistema =
        parametroSistemaRepository.findByClave(
            ConstantesValidador.ESTADO_IVA_CREI_CARGA_EXCEPTUADA);

    if (!parametroSistema.getValor().equals(automotor.getEstado())) {
      List<String> parametros = Arrays.asList(solicitudCiudadano.getPlaca(), automotor.getEstado());
      String codigoCausal =
          MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_VEHICULO_ACTIVO_1.getCodigo();
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    String constante =
        comConstanteService.consultarConstanteValor(
            ConstantesValidador.CONSTANTES_GRUPO_MODERNIZACION,
            ConstantesKeysPmvcEnum.MINIMO_PESO_BRUTO_VEHICULAR.toString());
    boolean valido = validarInformacionFTH(automotor.getNroRegistro(), constante);

    if (!valido) {
      List<String> parametros = Arrays.asList(solicitudCiudadano.getPlaca(), automotor.getEstado());
      String codigoCausal =
          MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_VEHICULO_ACTIVO_4.getCodigo();
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    MensajeCargaOUT desintegradora =
        certificadoDesintFisicaService.tieneCertificDesintegFisica(solicitudCiudadano.getPlaca());

    if (desintegradora.isExitoso()) {
      List<String> parametros = Collections.singletonList(solicitudCiudadano.getPlaca());
      String codigoCausal =
          MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_VEHICULO_ACTIVO_3.getCodigo();
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    if ("S".equals(automotor.getEstaRepuesto())) {
      List<String> parametros = Collections.singletonList(solicitudCiudadano.getPlaca());
      String codigoCausal =
          MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_VEHICULO_ACTIVO_2.getCodigo();
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    String validaServicio =
        automotorNativoRepository.validaServicioCargExcepT(solicitudCiudadano.getPlaca());

    if (!"1".equals(validaServicio)) {
      List<String> parametros =
          Arrays.asList(automotor.getTipoServicio().getNombre(), solicitudCiudadano.getPlaca());
      String codigoCausal =
          MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_VEHICULO_ACTIVO_5.getCodigo();
      registrarErrorValidacion(codigoCausal, parametros, solicitud, mensajeOut);
      return;
    }

    mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
    mensajeOut.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
    registrarLogValidacion(true, CasoUsoIvaCreiEnum.CUR01353.getCodigo(), null, null, solicitud);
    mensajeOut.setExitoso(true);
  }

  @Override
  public MensajeCargaOUT validarModalidadCargExc(Long solicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    mensajeOut.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);
    if (solicitudCiudadano != null) {
      if (solicitudCiudadano.getPlaca() == null) {
        String codigoCausal = MotivoRechazoIvaCreiEnum.SOLICITUD_SIN_PLACA.getCodigo();
        List<String> parametros = new ArrayList<>();
        parametros.add(solicitud.toString());
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                false,
                CasoUsoIvaCreiEnum.CUR01354.getCodigo(),
                codigoCausal,
                parametros,
                solicitud);

        mensajeOut.setDescripcionRespuesta(respuesta.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
        return mensajeOut;
      }
      ParametroClaveEntity parametroSistema =
          parametroSistemaRepository.findByClave(
              ConstantesValidador.MODALIDAD_IVA_CREI_CARGA_EXCEPTUADA);
      String validaModalidad =
          automotorNativoRepository.validaModalidad(
              solicitudCiudadano.getPlaca(), parametroSistema.getValor());
      String valida = ConstantesValidador.VAR_VALIDACION_EXITOSA;
      if (valida.equals(validaModalidad)) {
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
        mensajeOut.setCodigoResultado(CodigoRespuestaEnum.EXITOSO.toString());
        registrarLogValidacion(
            true, CasoUsoIvaCreiEnum.CUR01354.getCodigo(), null, null, solicitud);
        mensajeOut.setExitoso(true);
      } else {
        // El vehículo con número de placa <<Nro. placa>> no cumple con la modalidad permitida para
        // el proceso <<Tipo Proceso>>.
        String codigoCausal = MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_MODALIDAD.getCodigo();
        List<String> parametros = new ArrayList<>();
        parametros.add(solicitudCiudadano.getPlaca());
        parametros.add("IVA CREI Exención Carga Exceptuada");
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                false,
                CasoUsoIvaCreiEnum.CUR01354.getCodigo(),
                codigoCausal,
                parametros,
                solicitud);
        mensajeOut.setDescripcionRespuesta(respuesta.getDescripcionRespuesta());
        mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        mensajeOut.setExitoso(false);
      }

    } else {
      String err = MessageFormat.format(ConstantesValidador.ERROR_NO_SOLICITUD, solicitud);
      log.error(err);
      mensajeOut.setDescripcionRespuesta(err);
      mensajeOut.setExitoso(false);
    }
    return mensajeOut;
  }

  public MensajeCargaOUT validarClaseCarroceria(Long solicitud) throws ErrorGeneralException {
    MensajeCargaOUT mensajeCargaOUT = new MensajeCargaOUT();
    mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
    mensajeCargaOUT.setFecha(FechaUtilidad.convertirDateToString(new Date()));
    String causal;
    boolean valido = false;
    String codigoCausal = "";
    String proceso = "IVA CREI Exención Carga Exceptuada";
    List<String> parametros = new ArrayList<>();

    SolicitudProcesoCiudadanoEntity solicitudCiudadano =
        iSolicitudCiudadanoService.getSolicitudCiudadanoPorId(solicitud);

    if (solicitudCiudadano != null) {
      Automotor automotor = iAutomotorService.getByPlaca(solicitudCiudadano.getPlaca());

      String existeCarroceria =
          valCargaExceptuadaRepository.validarCarroceria(
              automotor.getTipoCarroceria().getId().toString());
      String valida = ConstantesValidador.VAR_VALIDACION_EXITOSA;

      if (valida.equals(existeCarroceria)) {
        String claseCarroceria =
            valCargaExceptuadaRepository.extraeClase(
                automotor.getTipoCarroceria().getId().toString());

        if (claseCarroceria != null) {
          if (claseCarroceria.equals(automotor.getClaseVehiculo().getId().toString())) {
            mensajeCargaOUT.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
            registrarLogValidacion(
                true, CasoUsoIvaCreiEnum.CUR01355.getCodigo(), codigoCausal, null, solicitud);
            mensajeCargaOUT.setExitoso(true);
          } else {
            // la clase esta mal
            codigoCausal =
                MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_CLASE_CARROCERIA_2.getCodigo();
            parametros.add(solicitudCiudadano.getPlaca());
            parametros.add(proceso);
            MensajeCargaOUT respuesta =
                registrarLogValidacion(
                    valido,
                    CasoUsoIvaCreiEnum.CUR01355.getCodigo(),
                    codigoCausal,
                    parametros,
                    solicitud);
            causal = respuesta.getMensaje();
            mensajeCargaOUT.setMensaje(causal);
          }
        }
      } else {
        // la carroceria no esta como exceptuada
        codigoCausal = MotivoRechazoIvaCreiEnum.IVACREI_CE_VALIDAR_CLASE_CARROCERIA_1.getCodigo();
        parametros.add(solicitudCiudadano.getPlaca());
        parametros.add(proceso);
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                valido,
                CasoUsoIvaCreiEnum.CUR01355.getCodigo(),
                codigoCausal,
                parametros,
                solicitud);
        causal = respuesta.getMensaje();
        mensajeCargaOUT.setMensaje(causal);
      }

    } else {
      codigoCausal = MotivoRechazoIvaCreiEnum.SOLICITUD_NO_EXISTE.getCodigo();
      MensajeCargaOUT respuesta =
          registrarLogValidacion(
              valido, CasoUsoIvaCreiEnum.CUR01355.getCodigo(), codigoCausal, null, solicitud);
      causal = respuesta.getMensaje();
      mensajeCargaOUT.setMensaje(causal);
    }
    return mensajeCargaOUT;
  }

  /**
   * Metodo para registrar la auditoria de LogValida
   *
   * @param exito exito de la validacion
   * @param casoUso Caso de uso
   * @param idcausal Id del causal
   * @param parametros Parametros
   * @param solicitud Solicitud
   * @return Información sobre el log ejecutado
   */
  private MensajeCargaOUT registrarLogValidacion(
      boolean exito, String casoUso, String idcausal, List<String> parametros, Long solicitud)
      throws ErrorGeneralException {
    LogValidacionIn logValidacionIn = new LogValidacionIn();
    if (idcausal != null) {
      logValidacionIn.setCodigoMotivoRechazo(idcausal);
    }
    logValidacionIn.setResultadoValidacion(
        exito
            ? ResultadoLogValidaEnum.EXITOSA.getValor()
            : ResultadoLogValidaEnum.FALLIDA.getValor());
    logValidacionIn.setIdSolicitud(solicitud);
    logValidacionIn.setCodigoValidacion(casoUso);
    logValidacionIn.setParametros(parametros);
    return iLogValidacionService.registrarLogValidador(logValidacionIn);
  }

  private boolean validarInformacionFTH(Long idvehiculo, String valor)
      throws ErrorGeneralException {

    Integer pesoBrutoVehicular = 0;
    // PesoBrutoVehicular
    boolean valido = false;
    ConsultarFTHOut consultarFTHOut = iFthService.consultarFTHVehiculoXTipoFth(idvehiculo, "1");
    if (consultarFTHOut != null) {
      if (consultarFTHOut.getFichas() != null && !consultarFTHOut.getFichas().isEmpty()) {
        // FB->4Se consulta el PBV item 82
        ConsultarFTHConItemsIn consultarFTHConItemsIn = new ConsultarFTHConItemsIn();
        consultarFTHConItemsIn.setNumero(consultarFTHOut.getFichas().get(0).getNumero());
        consultarFTHConItemsIn.setItemsFTH(Collections.singletonList(82L));
        ConsultarFTHIContemsOut consultarFTHIContemsOut =
            iFthService.consultarFTHConItems(consultarFTHConItemsIn);
        valido = isValidoPBV(idvehiculo, valor, consultarFTHIContemsOut);
      }
    } else {
      // FB->5.2 No tiene fth de chasis, se consulta PBV del RNA
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut =
          iInfoTecnicaAutomService.consultarInfoTecnica(idvehiculo);
      if (consultarInfoTecnicaOut != null && consultarInfoTecnicaOut.getPeso() != null) {
        pesoBrutoVehicular = consultarInfoTecnicaOut.getPeso();
        if (pesoBrutoVehicular > Integer.parseInt(valor)) {
          valido = true;
        }
      }
    }
    return valido;
  }

  /**
   * Metodo para validar PBV
   *
   * @param idvehiculo Identificador del vehiculo
   * @param valor Valor de la constante
   * @param consultarFTHIContemsOut DTO
   * @return resultado de la validacion.
   * @throws ErrorGeneralException
   */
  private boolean isValidoPBV(
      Long idvehiculo, String valor, ConsultarFTHIContemsOut consultarFTHIContemsOut)
      throws ErrorGeneralException {
    boolean valido = false;
    Integer pbv;
    if (consultarFTHIContemsOut != null) {
      if (consultarFTHIContemsOut.getItemsFTH() != null
          && !consultarFTHIContemsOut.getItemsFTH().isEmpty()) {
        pbv = Integer.parseInt(consultarFTHIContemsOut.getItemsFTH().get(0).getValor());
        if (pbv > Integer.parseInt(valor)) {
          valido = true;
        }
      }
    } else {
      ConsultarInfoTecnicaOut consultarInfoTecnicaOut1 =
          iInfoTecnicaAutomService.consultarInfoTecnica(idvehiculo);
      pbv = consultarInfoTecnicaOut1.getPeso();
      if (pbv > Integer.parseInt(valor)) {
        valido = true;
      }
    }
    return valido;
  }

  private LogValidacionIn obtenerLogValidaIn(Long solicitud) {
    LogValidacionIn logValida = new LogValidacionIn();
    logValida.setIdSolicitud(solicitud);
    logValida.setCodigoValidacion(CasoUsoIvaCreiEnum.CUR01362.getCodigo());
    return logValida;
  }

  private void registrarErrorValidacion(
      String codigoCausal, List<String> parametros, Long solicitud, MensajeCargaOUT mensajeOut)
      throws ErrorGeneralException {
    MensajeCargaOUT respuesta =
        registrarLogValidacion(
            false, CasoUsoIvaCreiEnum.CUR01353.getCodigo(), codigoCausal, parametros, solicitud);
    mensajeOut.setDescripcionRespuesta(respuesta.getDescripcionRespuesta());
    mensajeOut.setCodigoResultado(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
    mensajeOut.setExitoso(false);
  }
}
