package co.gov.runt.rna.carga.validador.service.implementation;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.jpa.repository.fth.FthRepository;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.rna.carga.automotor.utilities.FechaUtil;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.FthEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudINVCEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.TipoCarroceriaEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.TipoServicioEntity;
import co.gov.runt.rna.carga.utilidades.dto.LogValidacionIn;
import co.gov.runt.rna.carga.utilidades.jpa.repository.TipoServicioRepository;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import co.gov.runt.rna.carga.utilidades.service.ISolicitudINVCService;
import co.gov.runt.rna.carga.validador.enums.CasoUsoRNAEnum;
import co.gov.runt.rna.carga.validador.enums.MotivoRechazoInvcEnum;
import co.gov.runt.rna.carga.validador.enums.TipoCertificadoReposicionEnum;
import co.gov.runt.rna.carga.validador.enums.TipoServicioEnum;
import co.gov.runt.rna.carga.validador.service.IValidacionInvcService;
import co.gov.runt.rna.carga.validador.utilities.ConstantesValidador;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionInvcSevice implements IValidacionInvcService {

  private final IComConstanteService comConstanteService;
  private final ISolicitudINVCService solicitudINVCService;
  private final IAutomotorService automotorService;
  private final TipoServicioRepository tipoServicioRepository;
  private final ILogValidacionService logValidacionService;
  private final FthRepository fthRepository;

  @Override
  public MensajeCargaOUT validarTipoServicioVehiculo(Long idSolicitud, String vin)
      throws ErrorGeneralException {
    List<String> parametros = new ArrayList<>();
    try {
      SolicitudINVCEntity solicitudINVCEntidad =
          solicitudINVCService.consultarSolicitudPorId(idSolicitud);

      if (null == solicitudINVCEntidad) {
        return new MensajeCargaOUT(
            false, ConstantesValidador.MSJ_NO_ENCUENTRA_INVC_SOLICITUD + idSolicitud);
      }
      Long solicitudCiu = solicitudINVCEntidad.getSolinvcSolprociudid().getId();

      Automotor automotor = automotorService.consultarVehiculoPorVin(vin);
      if (automotor == null) {
        log.info(MessageFormat.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_VIN, vin), vin);
        return new MensajeCargaOUT(false, ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_VIN + vin);
      }

      String tipoServicio = "";
      if (automotor.getTipoServicio() != null) {
        tipoServicio = automotor.getTipoServicio().getNombre();
      } else {

        Optional<TipoServicioEntity> tipoSer =
            tipoServicioRepository.findById(
                solicitudINVCEntidad
                    .getDetalleSolicitudINVCEntidadList()
                    .get(0)
                    .getDetinvcTipserv()
                    .intValue());
        tipoServicio = tipoSer.isPresent() ? tipoSer.get().getNombre() : "";
      }
      if (!(TipoServicioEnum.PARTICULAR.getValor().equals(tipoServicio)
          || TipoServicioEnum.PUBLICO.getValor().equals(tipoServicio)
          || TipoServicioEnum.PUBLICO_VALIDADOR.getValor().equals(tipoServicio)
          || TipoServicioEnum.PARTICULAR_VALIDADOR.getValor().equals(tipoServicio))) {
        log.info(ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
        parametros.add(vin);
        registrarLogValidacion(
            false,
            CasoUsoRNAEnum.CUR01246.getCodigo(),
            MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO48.getCodigo(),
            parametros,
            solicitudCiu);
        return new MensajeCargaOUT(false, ConstantesValidador.MSJ_NO_SERVICIO_PUBLICO_O_PARTICULAR);
      }

      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01246.getCodigo(), null, null, solicitudCiu);
      return new MensajeCargaOUT(true, ConstantesValidador.MSJ_VALIDACION_EXITOSA);
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  private MensajeCargaOUT validarPeticion(Long idSolicitud, String vin) {
    MensajeCargaOUT mensajeOut = new MensajeCargaOUT();
    mensajeOut.setFecha(FechaUtil.convertirDateToStringLargoGuion(new Date()));
    mensajeOut.setExitoso(true);
    if (idSolicitud == null || vin == null) {
      mensajeOut.setExitoso(false);
      mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.name());
      mensajeOut.setMensaje(ConstantesValidador.MSJ_ERROR_CAMPOS_OBLIGATORIOS);
    }

    SolicitudINVCEntity solicitudINVCEntidad =
        solicitudINVCService.consultarSolicitudPorId(idSolicitud);

    if (null == solicitudINVCEntidad) {
      return new MensajeCargaOUT(
          false, ConstantesValidador.MSJ_NO_ENCUENTRA_INVC_SOLICITUD + idSolicitud);
    }

    Automotor automotor = automotorService.consultarVehiculoPorVin(vin);
    if (automotor == null) {
      return new MensajeCargaOUT(
          false, String.format(ConstantesValidador.MSJ_NO_ENCUENTRA_VEHICULO_VIN, vin));
    }
    return mensajeOut;
  }

  @Override
  public MensajeCargaOUT validarClasesdeVehCarroceria(Long idSolicitud, String vin)
      throws ErrorGeneralException {
    try {
      MensajeCargaOUT mensajeOut = validarPeticion(idSolicitud, vin);

      if (!mensajeOut.isExitoso()) {
        return mensajeOut;
      }
      mensajeOut.setFecha(FechaUtil.convertirDateToStringLargoGuion(new Date()));
      List<String> parametros = new ArrayList<>();
      parametros.add(vin);

      Automotor automotor = automotorService.consultarVehiculoPorVin(vin);
      MensajeCargaOUT validacionClaseCarga =
          automotorService.validarClaseCarga(automotor.getClaseVehiculo().getId());

      if (!validacionClaseCarga.isExitoso()) {
        List<FthEntity> fths =
            fthRepository.getFTHByAutomotor(automotor.getNroRegistro(), new Date());

        if (validarClasesdeVehCarroceriaSinClase(
            automotor, fths, mensajeOut, parametros, idSolicitud)) {
          return mensajeOut;
        }

        TipoCarroceriaEntity carroceriaFth = fths.get(0).getTipoCarroceria();
        TipoCarroceriaEntity carroceriaRa = new TipoCarroceriaEntity();

        if (automotor.getTipoCarroceria() != null) {
          carroceriaRa.setId(
              Integer.parseInt(String.valueOf(automotor.getTipoCarroceria().getId())));
          carroceriaRa.setNombre(automotor.getTipoCarroceria().getNombre());
        }

        if (getTipoCarroceria(carroceriaFth, carroceriaRa) == null) {
          MensajeCargaOUT respuesta =
              registrarLogValidacion(
                  false,
                  CasoUsoRNAEnum.CUR01250.getCodigo(),
                  MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO46.getCodigo(),
                  parametros,
                  idSolicitud);
          String causal = respuesta.getMensaje();
          mensajeOut.setMensaje(causal);
          mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
          return mensajeOut;
        }
        MensajeCargaOUT validacionCarroceria =
            automotorService.consultarCarroceriaRestringida(
                automotor.getTipoCarroceria().getId(),
                TipoCertificadoReposicionEnum.GENERAL_REP.getCodigo(),
                new Date());
        if (validacionCarroceria.isExitoso()) {
          MensajeCargaOUT respuesta =
              registrarLogValidacion(
                  false,
                  CasoUsoRNAEnum.CUR01250.getCodigo(),
                  MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO46.getCodigo(),
                  parametros,
                  idSolicitud);
          String causal = respuesta.getMensaje();
          mensajeOut.setMensaje(causal);
          mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
          return mensajeOut;
        }
      }

      String constante =
          comConstanteService.consultarConstanteValor(
              ConstantesValidador.CONSTANTES_GRUPO_POSTULACION,
              ConstantesValidador.CONST_NOMB_VALIDAR_BLINDAJE_POSTULACION);
      if ("SI".equals(constante)) {
        MensajeCargaOUT validacionBlindaje = automotorService.tieneRegistrosBlindaje(vin);
        if (validacionBlindaje.isExitoso()) {
          MensajeCargaOUT respuesta =
              registrarLogValidacion(
                  false,
                  CasoUsoRNAEnum.CUR01250.getCodigo(),
                  MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO47.getCodigo(),
                  parametros,
                  idSolicitud);
          String causal = respuesta.getMensaje();
          mensajeOut.setMensaje(causal);
          mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
          return mensajeOut;
        }
      }
      registrarLogValidacion(true, CasoUsoRNAEnum.CUR01250.getCodigo(), null, null, idSolicitud);
      return new MensajeCargaOUT(true, ConstantesValidador.MSJ_VALIDACION_EXITOSA);
    } catch (Exception e) {
      throw new ErrorGeneralException(ConstantesValidador.MSJ_ERROR_GENERAL);
    }
  }

  private MensajeCargaOUT registrarLogValidacion(
      boolean exito,
      final String casoUso,
      final Integer idCausal,
      final List<String> parametros,
      final Long solicitud)
      throws ErrorGeneralException {
    LogValidacionIn logValidacionIn = new LogValidacionIn();
    if (idCausal != null) {
      log.info("idCausal diferente de nula: {}", idCausal);
      logValidacionIn.setCodigoMotivoRechazo(idCausal.toString());
    }
    log.info("registrarLogValidacion Numero Solicitud SOLICITUD {}", solicitud);
    log.info(
        "registrarLogValidacion - ResultadoValidacion {}",
        logValidacionIn.getResultadoValidacion());
    logValidacionIn.setResultadoValidacion(
        exito
            ? ConstantesValidador.CodigoRespuesta.EXITOSO.name()
            : ConstantesValidador.CodigoRespuesta.FALLIDO.name());
    logValidacionIn.setIdSolicitud(solicitud);
    logValidacionIn.setCodigoValidacion(casoUso);
    logValidacionIn.setParametros(parametros);
    return logValidacionService.registrarLogValidador(logValidacionIn);
  }

  private boolean validarClasesdeVehCarroceriaSinClase(
      Automotor automotor,
      List<FthEntity> fth,
      MensajeCargaOUT mensajeOut,
      List<String> parametros,
      Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    if (("SINCLASE").equals(automotor.getClaseVehiculo().getNombre())) {
      if (fth.get(0) != null
          && !fth.get(0)
              .getIdModalidadServicio()
              .equals(
                  Long.parseLong(
                      comConstanteService.consultarConstanteValor(
                          ConstantesValidador.GRUPO_INVC,
                          ConstantesValidador.INVC_CONSTANTE_MODALIDAD_SERVICIO)))) {
        MensajeCargaOUT respuesta =
            registrarLogValidacion(
                false,
                CasoUsoRNAEnum.CUR01250.getCodigo(),
                MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO45.getCodigo(),
                parametros,
                idSolicitud);
        String causal = respuesta.getMensaje();
        mensajeOut.setMensaje(causal);
        mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
        return true;
      }
    } else {
      MensajeCargaOUT respuesta =
          registrarLogValidacion(
              false,
              CasoUsoRNAEnum.CUR01250.getCodigo(),
              MotivoRechazoInvcEnum.INVC_MOTIVO_RECHAZO46.getCodigo(),
              parametros,
              idSolicitud);
      String causal = respuesta.getMensaje();
      mensajeOut.setMensaje(causal);
      mensajeOut.setCodigoRespuesta(ConstantesValidador.CodigoRespuesta.FALLIDO.toString());
      return true;
    }
    return false;
  }

  private TipoCarroceriaEntity getTipoCarroceria(
      TipoCarroceriaEntity tipoFth, TipoCarroceriaEntity tipoRa) {
    if (tipoFth.getId() != null
        && tipoRa.getId() != null
        && tipoFth.getId().equals(tipoRa.getId())) {
      return tipoFth;
    }
    if (tipoFth.getId() != null && tipoRa.getId() == null) {
      return tipoFth;
    }

    if (tipoFth.getId() == null && tipoRa.getId() != null) {
      return tipoRa;
    }
    return null;
  }
}
